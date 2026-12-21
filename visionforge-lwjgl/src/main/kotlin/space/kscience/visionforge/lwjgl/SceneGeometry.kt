package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.meta.number
import space.kscience.dataforge.names.Name
import space.kscience.dataforge.names.plus
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.solid.*
import java.util.logging.Logger

// LLM generated code: isolate CPU-side scene traversal and geometry batching from OpenGL.
internal data class LineDrawBatch(val width: Float, val first: Int, val count: Int)
internal data class OpaqueTriangleDrawBatch(val first: Int, val count: Int, val wireframe: Boolean)

internal data class SceneGeometry(
    val opaqueTriangles: MutableList<Float>,
    val opaqueTriangleBatches: List<OpaqueTriangleDrawBatch>,
    val transparentTriangles: MutableList<Float>,
    val opaqueLines: MutableList<Float>,
    val transparentLines: MutableList<Float>,
    val transparentItems: List<TransparentDrawItem>,
    val opaqueLineBatches: List<LineDrawBatch>,
    val pickTriangles: List<PickTriangle>,
    val pickLineSegments: List<PickLineSegment>,
)

private data class FlattenedLines(
    val vertices: MutableList<Float>,
    val batches: List<LineDrawBatch>,
)

internal class SceneGeometryBuilder(
    private val defaultColor: RgbColor,
    private val minLineWidth: Float,
    private val maxLineWidth: Float,
) {
    private val meshCache = TriangleMeshCache()
    private val opaqueTriangles = ArrayList<Float>()
    private val opaqueTriangleBatches = ArrayList<OpaqueTriangleDrawBatch>()
    private val transparentTriangles = ArrayList<Float>()
    private val opaqueLinesByWidth = LinkedHashMap<Float, MutableList<Float>>()
    private val transparentLinesByWidth = LinkedHashMap<Float, MutableList<Float>>()
    private val transparentItems = ArrayList<TransparentDrawItem>()
    private val pickTriangles = ArrayList<PickTriangle>()
    private val pickLineSegments = ArrayList<PickLineSegment>()

    fun build(solid: Solid, selectedLayers: LwjglLayerSelection): SceneGeometry {
        meshCache.clear()
        opaqueTriangles.clear()
        opaqueTriangleBatches.clear()
        transparentTriangles.clear()
        opaqueLinesByWidth.clear()
        transparentLinesByWidth.clear()
        transparentItems.clear()
        pickTriangles.clear()
        pickLineSegments.clear()

        visit(solid, Name.EMPTY, emptyList(), true, false, selectedLayers)
        val opaqueLines = flattenLines(opaqueLinesByWidth)
        val transparentLines = flattenLines(transparentLinesByWidth, transparent = true)
        return SceneGeometry(
            opaqueTriangles = opaqueTriangles,
            opaqueTriangleBatches = opaqueTriangleBatches,
            transparentTriangles = transparentTriangles,
            opaqueLines = opaqueLines.vertices,
            transparentLines = transparentLines.vertices,
            transparentItems = transparentItems,
            opaqueLineBatches = opaqueLines.batches,
            pickTriangles = pickTriangles.toList(),
            pickLineSegments = pickLineSegments.toList(),
        )
    }

    private fun visit(
        node: Solid,
        path: Name,
        parentTransforms: List<SolidTransform>,
        parentVisible: Boolean,
        underHiddenNode: Boolean,
        selectedLayers: LwjglLayerSelection,
    ) {
        val source = try {
            node.renderSource()
        } catch (exception: Exception) {
            logger.warning("Could not resolve ${node::class.simpleName} at $path: ${exception.message}")
            return
        }
        val visible = try {
            node.isEffectivelyVisible(parentVisible)
        } catch (exception: Exception) {
            logger.warning("Could not determine visibility for ${node::class.simpleName} at $path: ${exception.message}")
            return
        }
        if (!visible) return

        val transforms = parentTransforms + SolidTransform.from(node)
        val (color, usedFallback) = node.resolveMaterialColor(defaultColor)
        if (usedFallback) logger.warning("Invalid material color at $path; using the default blue")
        val opacity = node.resolveMaterialOpacity()
        when {
            node is SolidContainer && source is SolidContainer -> node.visions.forEach { [name, child] ->
                val hidden = underHiddenNode || name.body.startsWith("@")
                val childPath = if (hidden) path else path + name
                visit(child, childPath, transforms, true, hidden, selectedLayers)
            }
            source is LightSource -> if (source !== node) {
                logger.warning("Referenced light ${source::class.simpleName} at $path is not rendered as a light")
            }
            source is Composite || source is GeometrySolid -> {
                if (selectedLayers.includesRenderable(node, source)) {
                    try {
                        if (source !== node && node.properties[Solid.GEOMETRY_KEY] != null) {
                            logger.warning("Geometry overrides on ${node::class.simpleName} at $path are ignored")
                        }
                        appendTriangleMesh(
                            meshCache.getOrBuild(source) { it.toRenderableTriangleMesh() },
                            transforms,
                            path,
                            color,
                            opacity,
                            node.resolveMaterialWireframe(),
                        )
                    } catch (exception: Exception) {
                        logger.warning("Could not build ${source::class.simpleName} at $path: ${exception.message}")
                    }
                }
            }
            source is PolyLine && selectedLayers.includesRenderable(node, source) -> {
                val mesh = source.toLineMesh()
                val requestedWidth = node.readProperty(Name.of("thickness"), inherited = false).number
                    ?.toFloat()?.takeIf(Float::isFinite) ?: source.thickness.toFloat()
                val width = requestedWidth.coerceIn(minLineWidth, maxLineWidth)
                val output = (if (opacity < 1f) transparentLinesByWidth else opaqueLinesByWidth)
                    .getOrPut(width) { ArrayList() }
                mesh.vertices.indices.step(3).forEach { index ->
                    val point = transforms.transform(Float32Vector3D(
                        mesh.vertices[index], mesh.vertices[index + 1], mesh.vertices[index + 2],
                    ))
                    output.addVertex(point, color, opacity)
                    if (index % 6 == 0 && index + 5 < mesh.vertices.size) {
                        val second = transforms.transform(Float32Vector3D(
                            mesh.vertices[index + 3], mesh.vertices[index + 4], mesh.vertices[index + 5],
                        ))
                        pickLineSegments.add(PickLineSegment(path, point, second, width))
                    }
                }
            }
            else -> logger.warning("Unsupported solid ${source::class.simpleName} at $path")
        }
    }

    private fun appendTriangleMesh(
        mesh: TriangleMesh,
        transforms: List<SolidTransform>,
        selectedName: Name,
        color: RgbColor,
        opacity: Float,
        wireframe: Boolean,
    ) {
        val output = if (opacity < 1f) transparentTriangles else opaqueTriangles
        val first = output.size / VERTEX_COMPONENTS
        var centerX = 0f
        var centerY = 0f
        var centerZ = 0f
        val transformedVertices = ArrayList<Float32Vector3D>(mesh.vertices.size / 3)
        for (index in mesh.vertices.indices step 3) {
            val point = transforms.transform(
                Float32Vector3D(mesh.vertices[index], mesh.vertices[index + 1], mesh.vertices[index + 2]),
            )
            transformedVertices.add(point)
            output.addVertex(point, color, opacity)
            centerX += point.x
            centerY += point.y
            centerZ += point.z
        }
        val count = mesh.vertices.size / 3
        transformedVertices.indices.step(3).forEach { index ->
            if (index + 2 < transformedVertices.size) {
                pickTriangles.add(
                    PickTriangle(selectedName, transformedVertices[index], transformedVertices[index + 1], transformedVertices[index + 2]),
                )
            }
        }
        if (count > 0) {
            if (opacity < 1f) {
                transparentItems.add(
                    TransparentDrawItem(
                        first = first,
                        count = count,
                        primitive = TransparentPrimitive.TRIANGLES,
                        centerX = centerX / count,
                        centerY = centerY / count,
                        centerZ = centerZ / count,
                        wireframe = wireframe,
                    ),
                )
            } else {
                opaqueTriangleBatches.add(OpaqueTriangleDrawBatch(first, count, wireframe))
            }
        }
    }

    private fun flattenLines(
        linesByWidth: Map<Float, List<Float>>,
        transparent: Boolean = false,
    ): FlattenedLines {
        val vertices = ArrayList<Float>()
        val batches = ArrayList<LineDrawBatch>()
        linesByWidth.forEach { [width, lineVertices] ->
            if (lineVertices.isEmpty()) return@forEach
            val first = vertices.size / VERTEX_COMPONENTS
            vertices.addAll(lineVertices)
            val count = lineVertices.size / VERTEX_COMPONENTS
            if (transparent) {
                var vertex = 0
                while (vertex < count) {
                    transparentItems.add(
                        TransparentDrawItem(
                            first = first + vertex,
                            count = 2,
                            primitive = TransparentPrimitive.LINES,
                            centerX = (lineVertices[vertex * VERTEX_COMPONENTS] +
                                lineVertices[(vertex + 1) * VERTEX_COMPONENTS]) / 2f,
                            centerY = (lineVertices[vertex * VERTEX_COMPONENTS + 1] +
                                lineVertices[(vertex + 1) * VERTEX_COMPONENTS + 1]) / 2f,
                            centerZ = (lineVertices[vertex * VERTEX_COMPONENTS + 2] +
                                lineVertices[(vertex + 1) * VERTEX_COMPONENTS + 2]) / 2f,
                            width = width,
                        ),
                    )
                    vertex += 2
                }
            } else {
                batches.add(LineDrawBatch(width, first, count))
            }
        }
        return FlattenedLines(vertices, batches)
    }

    private fun Solid.toRenderableTriangleMesh(): TriangleMesh = when (this) {
        is Composite -> toTriangleMesh()
        is GeometrySolid -> toTriangleMesh()
        else -> error("${this::class.simpleName} does not provide triangle geometry")
    }

    private fun List<SolidTransform>.transform(point: Float32Vector3D): Float32Vector3D =
        asReversed().fold(point) { current, transform -> transform.apply(current) }

    private fun MutableList<Float>.addVertex(point: Float32Vector3D, color: RgbColor, opacity: Float) {
        add(point.x)
        add(point.y)
        add(point.z)
        add(color.red)
        add(color.green)
        add(color.blue)
        add(opacity)
    }

    private companion object {
        const val VERTEX_COMPONENTS = 7
        val logger: Logger = Logger.getLogger(SceneGeometryBuilder::class.java.name)
    }
}
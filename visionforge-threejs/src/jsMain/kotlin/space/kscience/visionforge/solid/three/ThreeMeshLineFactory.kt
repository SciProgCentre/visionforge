package space.kscience.visionforge.solid.three

import org.khronos.webgl.Float32Array
import space.kscience.visionforge.onPropertyChange
import space.kscience.visionforge.solid.PolyLine
import space.kscience.visionforge.solid.SolidMaterial
import space.kscience.visionforge.solid.color
import space.kscience.visionforge.solid.string
import space.kscience.visionforge.solid.three.ThreeMaterials.DEFAULT_LINE_COLOR
import three.core.BufferGeometry
import three.core.Object3D
import three.math.Color
import three.math.Vector3
import three.meshline.MeshLine
import three.meshline.isMeshLineMaterial
import kotlin.reflect.KClass

// LLM generated code: adapt VisionForge polylines and edge geometry to Makio's batched line API.
public object ThreeMeshLineFactory : ThreeFactory<PolyLine> {
    override val type: KClass<in PolyLine> get() = PolyLine::class

    override suspend fun build(three: ThreePlugin, vision: PolyLine, observe: Boolean): Object3D {
        //create invisible group if
        require(vision.points.size >= 2) { "Polyline must have at least two points" }

        val line = createMeshLine(
            vision.points.map { it.toVector() }.toTypedArray(),
            vision.thickness.toDouble(),
            vision.color.string?.let(::Color) ?: DEFAULT_LINE_COLOR,
        )

        line.updatePosition(vision)
        if (observe) {
            vision.onPropertyChange(three.context) { propertyName, _ ->
                if (propertyName == SolidMaterial.MATERIAL_COLOR_KEY) {
                    line.color(vision.color.string?.let(::Color) ?: DEFAULT_LINE_COLOR)
                } else if (propertyName.toString() == PolyLine::thickness.name) {
                    line.lineWidth(vision.thickness.toDouble())
                } else {
                    line.updateProperty(vision, propertyName)
                }
            }
        }
        return line
    }
}

internal fun createMeshLine(points: Array<Vector3>, width: Double, color: Color): MeshLine =
    MeshLine().lines(points.toFloat32Array()).lineWidth(width).sizeAttenuation(true).color(color).build()

internal fun edgeSegments(geometry: BufferGeometry): Array<Array<Vector3>> {
    val positions = geometry.getAttribute("position") ?: return emptyArray()
    return Array(positions.count / 2) { segmentIndex ->
        Array(2) { pointIndex ->
            val index = segmentIndex * 2 + pointIndex
            Vector3(positions.getX(index), positions.getY(index), positions.getZ(index))
        }
    }
}

internal fun createEdgeMeshLine(geometry: BufferGeometry, width: Double, color: Color): MeshLine? {
    val segments = edgeSegments(geometry)
    return if (segments.isEmpty()) null else MeshLine()
        .lines(segments.map { it.toFloat32Array() }.toTypedArray())
        .lineWidth(width)
        .sizeAttenuation(true)
        .color(color)
        .build()
}

private fun Array<Vector3>.toFloat32Array(): Float32Array {
    val result = Float32Array(size * 3)
    val values = result.asDynamic()
    forEachIndexed { index, point ->
        values[index * 3] = point.x
        values[index * 3 + 1] = point.y
        values[index * 3 + 2] = point.z
    }
    return result
}

internal fun Object3D.resizeMeshLines(width: Int, height: Int) {
    if (this.isMesh()) {
        val mesh = this.takeIfMesh()
        if (mesh != null && mesh.material.isMeshLineMaterial()) {
            asDynamic().resize(width, height)
        }
    }
    children.forEach { it.resizeMeshLines(width, height) }
}
package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.meta.asValue
import space.kscience.dataforge.names.Name
import space.kscience.dataforge.names.parseAsName
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.solid.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// LLM generated code: verify CPU-side scene assembly, transforms, material colors, layer filtering, and wireframe modes.
class SceneGeometryTest {
    @Test
    fun transformsNestedOpaqueAndTransparentTriangles() {
        val scene = SolidGroup().apply {
            x = 10f
            this["opaque"] = Box(1f, 1f, 1f).apply { x = 2f }
            this["transparent"] = Box(1f, 1f, 1f).apply {
                x = 4f
                opacity = 0.5f
            }
        }

        val geometry = SceneGeometryBuilder(RgbColor.BLUE, 1f, 10f).build(scene, LwjglLayerSelection.DEFAULT)
        val opaqueX = geometry.opaqueTriangles.filterIndexed { index, _ -> index % 7 == 0 }
        val transparentOpacity = geometry.transparentTriangles.filterIndexed { index, _ -> index % 7 == 6 }

        assertEquals(36, opaqueX.size)
        assertEquals(11.5f, opaqueX.minOrNull())
        assertEquals(12.5f, opaqueX.maxOrNull())
        assertEquals(36, geometry.transparentTriangles.size / 7)
        assertTrue(transparentOpacity.all { it == 0.5f })
        assertEquals(1, geometry.transparentItems.size)
        assertEquals(14f, geometry.transparentItems.single().centerX)
    }

    @Test
    fun batchesLinesByWidthAndFiltersSolidLayers() {
        val scene = SolidGroup().apply {
            this["firstLine"] = PolyLine(
                listOf(Float32Vector3D(0f, 0f, 0f), Float32Vector3D(1f, 0f, 0f)),
            ).apply { thickness = 2f }
            this["secondLine"] = PolyLine(
                listOf(Float32Vector3D(2f, 0f, 0f), Float32Vector3D(3f, 0f, 0f)),
            ).apply { thickness = 4f }
            this["firstTransparentLine"] = PolyLine(
                listOf(Float32Vector3D(4f, 0f, 0f), Float32Vector3D(6f, 0f, 0f)),
            ).apply {
                thickness = 3f
                opacity = 0.5f
            }
            this["secondTransparentLine"] = PolyLine(
                listOf(Float32Vector3D(8f, 0f, 0f), Float32Vector3D(10f, 0f, 0f)),
            ).apply {
                thickness = 5f
                opacity = 0.5f
            }
            this["selected"] = Box(1f, 1f, 1f).apply {
                layer = 4
                x = 9f
            }
            this["excluded"] = Box(1f, 1f, 1f).apply {
                layer = 5
                x = 20f
            }
        }

        val geometry = SceneGeometryBuilder(RgbColor.BLUE, 1f, 10f).build(
            scene,
            LwjglLayerSelection.from(listOf(0, 4)),
        )
        val solidX = geometry.opaqueTriangles.filterIndexed { index, _ -> index % 7 == 0 }

        assertEquals(36, solidX.size)
        assertEquals(8.5f, solidX.minOrNull())
        assertEquals(9.5f, solidX.maxOrNull())
        assertEquals(4, geometry.opaqueLines.size / 7)
        assertEquals(listOf(LineDrawBatch(2f, 0, 2), LineDrawBatch(4f, 2, 2)), geometry.opaqueLineBatches)
        assertEquals(4, geometry.transparentLines.size / 7)
        assertEquals(
            listOf(
                TransparentDrawItem(0, 2, TransparentPrimitive.LINES, 5f, 0f, 0f, 3f),
                TransparentDrawItem(2, 2, TransparentPrimitive.LINES, 9f, 0f, 0f, 5f),
            ),
            geometry.transparentItems,
        )
    }

    @Test
    fun wireframeIsInheritedAndCanBeOverriddenForOpaqueAndTransparentMeshes() {
        val filledOpaque = Box(1f, 1f, 1f).apply {
            properties.setValue(SolidMaterial.MATERIAL_WIREFRAME_KEY, false.asValue())
        }
        val scene = SolidGroup().apply {
            material { wireframe = true }
            this["wireOpaque"] = Box(1f, 1f, 1f)
            this["filledOpaque"] = filledOpaque
            this["wireTransparent"] = Box(1f, 1f, 1f).apply { opacity = 0.5f }
            this["filledTransparent"] = Box(1f, 1f, 1f).apply {
                opacity = 0.5f
                properties.setValue(SolidMaterial.MATERIAL_WIREFRAME_KEY, false.asValue())
            }
        }

        val geometry = SceneGeometryBuilder(RgbColor.BLUE, 1f, 10f).build(scene, LwjglLayerSelection.DEFAULT)

        assertEquals(
            listOf(OpaqueTriangleDrawBatch(0, 36, true), OpaqueTriangleDrawBatch(36, 36, false)),
            geometry.opaqueTriangleBatches,
        )
        assertEquals(listOf(true, false), geometry.transparentItems.map { it.wireframe })
    }

    @Test
    fun wireframeDefaultsToFilledAndRebuildsAfterMaterialChanges() {
        val solid = Box(1f, 1f, 1f)
        val builder = SceneGeometryBuilder(RgbColor.BLUE, 1f, 10f)

        assertEquals(
            listOf(OpaqueTriangleDrawBatch(0, 36, false)),
            builder.build(solid, LwjglLayerSelection.DEFAULT).opaqueTriangleBatches,
        )

        solid.material { wireframe = true }
        assertEquals(
            listOf(OpaqueTriangleDrawBatch(0, 36, true)),
            builder.build(solid, LwjglLayerSelection.DEFAULT).opaqueTriangleBatches,
        )
    }

    // LLM generated code: verify full geometry builds refresh inherited colors while preserving overrides.
    @Test
    fun fullBuildRefreshesInheritedAndOverriddenColors() {
        val scene = SolidGroup().apply {
            this["inherited"] = Box(1f, 1f, 1f)
            this["overridden"] = Box(1f, 1f, 1f).apply {
                properties.setValue(SolidMaterial.MATERIAL_COLOR_KEY, "green".asValue())
            }
            this["line"] = PolyLine(listOf(Float32Vector3D(0f, 0f, 0f), Float32Vector3D(1f, 0f, 0f)))
        }
        val builder = SceneGeometryBuilder(RgbColor.BLUE, 1f, 10f)
        val initial = builder.build(scene, LwjglLayerSelection.DEFAULT)
        val initialTriangleSize = initial.opaqueTriangles.size
        val initialLineSize = initial.opaqueLines.size

        scene.properties.setValue(SolidMaterial.MATERIAL_COLOR_KEY, "red".asValue())
        val rebuilt = builder.build(scene, LwjglLayerSelection.DEFAULT)

        assertEquals(initialTriangleSize, rebuilt.opaqueTriangles.size)
        assertEquals(initialLineSize, rebuilt.opaqueLines.size)
        assertEquals(
            listOf(1f, 0f, 0f),
            rebuilt.opaqueTriangles.subList(3, 6),
        )
        assertEquals(listOf(0f, 128f / 255f, 0f), rebuilt.opaqueTriangles.subList(36 * 7 + 3, 36 * 7 + 6))
        assertEquals(listOf(1f, 0f, 0f), rebuilt.opaqueLines.subList(3, 6))
    }

    // LLM generated code: verify a new serialized scene build picks up prototype colors for references.
    @Test
    fun fullBuildRefreshesReferenceColorsFromPrototype() {
        val prototype = SolidGroup().apply { this["mesh"] = Box(1f, 1f, 1f) }
        val scene = SolidGroup().apply {
            prototypes { set("model", prototype) }
            ref(Name.parse("model"), "instance")
        }
        val builder = SceneGeometryBuilder(RgbColor.BLUE, 1f, 10f)
        val initialSnapshot = Solids.decodeFromString(Solids.encodeToString(scene))
        val initial = builder.build(initialSnapshot, LwjglLayerSelection.DEFAULT)
        assertEquals(
            listOf(RgbColor.BLUE.red, RgbColor.BLUE.green, RgbColor.BLUE.blue),
            initial.opaqueTriangles.subList(3, 6),
        )

        prototype["mesh"]!!.properties.setValue(SolidMaterial.MATERIAL_COLOR_KEY, "red".asValue())
        val updatedSnapshot = Solids.decodeFromString(Solids.encodeToString(scene))
        val rebuilt = builder.build(updatedSnapshot, LwjglLayerSelection.DEFAULT)

        assertEquals(listOf(1f, 0f, 0f), rebuilt.opaqueTriangles.subList(3, 6))
    }

    @Test
    fun pickingPathsUseNearestNamedAncestorAndRespectVisibilityAndLayers() {
        val scene = SolidGroup().apply {
            this["parent"] = SolidGroup().apply {
                this["@internal"] = SolidGroup().apply { this["hiddenChild"] = Box(1f, 1f, 1f) }
                this["visibleChild"] = Box(1f, 1f, 1f)
                this["invisibleChild"] = Box(1f, 1f, 1f).apply {
                    properties.setValue(Name.of("visible"), false.asValue())
                }
                this["excludedChild"] = Box(1f, 1f, 1f).apply { layer = 5 }
            }
        }

        val geometry = SceneGeometryBuilder(RgbColor.BLUE, 1f, 10f)
            .build(scene, LwjglLayerSelection.from(listOf(0)))

        assertEquals(
            mapOf("parent".parseAsName() to 12, "parent.visibleChild".parseAsName() to 12),
            geometry.pickTriangles.groupingBy { it.selectedName }.eachCount(),
        )
        assertEquals(2, geometry.opaqueTriangleBatches.size)
    }
}
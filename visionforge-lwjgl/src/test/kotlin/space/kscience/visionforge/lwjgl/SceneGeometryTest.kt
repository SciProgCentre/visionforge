package space.kscience.visionforge.lwjgl

import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.solid.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// LLM generated code: verify CPU-side scene assembly, transform propagation, layer filtering, and line batches.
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
}
package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.names.Name
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

// LLM generated code: verify nearest triangle and line picking with clipping and screen-space tolerance.
class ScenePickingTest {
    @Test
    fun picksNearestTriangleAndRespectsClipDistances() {
        val ray = PickingRay(point(0f, 0f, 0f), point(0f, 0f, -1f))
        val triangles = listOf(
            triangle("far", -5f),
            triangle("near", -2f),
        )

        assertEquals(
            ScenePickHit(Name.of("near"), 2f),
            pickScene(ray, triangles, emptyList(), 0.1f, 10f, 0.01f),
        )
        assertEquals(
            ScenePickHit(Name.of("far"), 5f),
            pickScene(ray, triangles, emptyList(), 2.5f, 10f, 0.01f),
        )
        assertNull(pickScene(ray, triangles, emptyList(), 0.1f, 1f, 0.01f))
    }

    @Test
    fun picksVisibleLineWithinPixelToleranceAndNearestPrimitiveWins() {
        val ray = PickingRay(point(0f, 0f, 0f), point(0f, 0f, -1f))
        val line = PickLineSegment(Name.of("line"), point(-1f, 0.02f, -3f), point(1f, 0.02f, -3f), 1f)

        assertEquals(
            ScenePickHit(Name.of("line"), 3f),
            pickScene(ray, emptyList(), listOf(line), 0.1f, 10f, 0.01f),
        )
        assertEquals(
            Name.of("surface"),
            pickScene(ray, listOf(triangle("surface", -2f)), listOf(line), 0.1f, 10f, 0.01f)?.selectedName,
        )
    }

    private fun triangle(name: String, z: Float) = PickTriangle(
        Name.of(name),
        point(-1f, -1f, z),
        point(1f, -1f, z),
        point(0f, 1f, z),
    )

    private fun point(x: Float, y: Float, z: Float) = Float32Vector3D(x, y, z)
}
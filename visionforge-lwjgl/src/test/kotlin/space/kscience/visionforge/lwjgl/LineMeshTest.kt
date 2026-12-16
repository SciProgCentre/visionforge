package space.kscience.visionforge.lwjgl

import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.solid.PolyLine
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

// LLM generated code: verify valid polyline segments and filtering of degenerate points.
class LineMeshTest {
    @Test
    fun convertsConsecutiveFiniteDistinctPointsToSegments() {
        val mesh = PolyLine(
            listOf(
                Float32Vector3D(0f, 0f, 0f),
                Float32Vector3D(1f, 0f, 0f),
                Float32Vector3D(1f, 0f, 0f),
                Float32Vector3D(1f, 1f, 0f),
                Float32Vector3D(Float.NaN, 0f, 0f),
                Float32Vector3D(2f, 2f, 0f),
            ),
        ).toLineMesh()

        assertEquals(4, mesh.vertexCount)
        assertContentEquals(
            floatArrayOf(0f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 1f, 0f),
            mesh.vertices,
        )
    }

    @Test
    fun twoPointLineProducesOneSegment() {
        val mesh = PolyLine(
            listOf(Float32Vector3D(0f, 1f, 2f), Float32Vector3D(3f, 4f, 5f)),
        ).toLineMesh()

        assertEquals(2, mesh.vertexCount)
        assertContentEquals(floatArrayOf(0f, 1f, 2f, 3f, 4f, 5f), mesh.vertices)
    }

    @Test
    fun repeatedPointsProduceNoSegments() {
        val point = Float32Vector3D(1f, 2f, 3f)
        val mesh = PolyLine(listOf(point, point)).toLineMesh()

        assertEquals(0, mesh.vertexCount)
        assertContentEquals(floatArrayOf(), mesh.vertices)
    }
}
package space.kscience.visionforge.lwjgl

import space.kscience.visionforge.solid.Box
import space.kscience.visionforge.solid.Sphere
import space.kscience.visionforge.solid.detail
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// LLM generated code: cover mesh conversion for a box and a curved primitive.
class TriangleMeshTest {
    @Test
    fun boxProducesFlatTrianglesWithUnitNormals() {
        val mesh = Box(2f, 4f, 6f).toTriangleMesh()

        assertEquals(36, mesh.vertexCount)
        assertEquals(mesh.vertices.size, mesh.normals.size)
        assertEquals(-3f, mesh.vertices.minOrNull())
        assertEquals(3f, mesh.vertices.maxOrNull())
        assertTrue(mesh.normals.all { it.isFinite() })
        assertEquals(1f, mesh.normals.take(3).sumOf { it * it.toDouble() }.toFloat(), 0.0001f)
    }

    @Test
    fun sphereProducesFiniteTriangleData() {
        val sphere = Sphere(1f).apply { detail = 8 }
        val mesh = sphere.toTriangleMesh()

        assertTrue(mesh.vertexCount > 0)
        assertEquals(mesh.vertices.size, mesh.normals.size)
        assertTrue(mesh.vertices.all { it.isFinite() })
        assertTrue(mesh.normals.all { it.isFinite() })
    }
}
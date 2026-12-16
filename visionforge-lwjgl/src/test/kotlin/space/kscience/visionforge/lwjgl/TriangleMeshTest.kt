package space.kscience.visionforge.lwjgl

import space.kscience.visionforge.solid.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

// LLM generated code: cover triangle conversion for primitive and CSG composite solids.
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

    @Test
    fun compositeBooleanGeometryHandlesTransformsAndEmptyResults() {
        val union = Composite(
            CompositeType.UNION,
            Box(2f, 2f, 2f).apply { x = -2f },
            Box(2f, 2f, 2f).apply { x = 2f },
        ).toTriangleMesh()
        assertTrue(union.vertexCount > 0)
        assertEquals(-3f, union.vertices.minOrNull()!!, 0.001f)
        assertEquals(3f, union.vertices.maxOrNull()!!, 0.001f)

        val emptyIntersection = Composite(
            CompositeType.INTERSECT,
            Box(2f, 2f, 2f),
            Box(2f, 2f, 2f).apply { x = 5f },
        ).toTriangleMesh()
        assertEquals(0, emptyIntersection.vertexCount)

        val subtraction = Composite(CompositeType.SUBTRACT, Box(2f, 2f, 2f), Box(1f, 1f, 1f))
            .toTriangleMesh()
        assertTrue(subtraction.vertexCount > 0)
    }

    @Test
    fun compositeWithUnsupportedOperandFailsWithDiagnosticMessage() {
        val composite = Composite(CompositeType.UNION, Box(1f, 1f, 1f), SolidGroup())

        val exception = assertFailsWith<IllegalArgumentException> { composite.toTriangleMesh() }
        assertTrue(exception.message.orEmpty().contains("Second solid must be GeometrySolid"))
    }
}
package space.kscience.visionforge.lwjgl

import space.kscience.visionforge.solid.*
import kotlin.test.*

// LLM generated code: cover primitive, CSG composite and referenced-prototype mesh conversion.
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

    @Test
    fun referencesResolvePrototypeAndReuseMeshWithinSceneBuild() {
        val prototype = Box(1f, 2f, 3f)
        val scene = SolidGroup().apply {
            prototypes { set("shared", prototype) }
        }
        val first = scene.ref(space.kscience.dataforge.names.Name.parse("shared"), "first")
        val second = scene.ref(space.kscience.dataforge.names.Name.parse("shared"), "second")
        first.x = -2f
        second.x = 2f
        val cache = TriangleMeshCache()
        var builds = 0

        val firstMesh = cache.getOrBuild(first.renderSource()) {
            builds++
            (it as GeometrySolid).toTriangleMesh()
        }
        val secondMesh = cache.getOrBuild(second.renderSource()) {
            builds++
            (it as GeometrySolid).toTriangleMesh()
        }

        assertSame(prototype, first.renderSource())
        assertSame(firstMesh, secondMesh)
        assertEquals(1, builds)
        assertEquals(-2f, SolidTransform.from(first, prototype).position.x)
        assertEquals(2f, SolidTransform.from(second, prototype).position.x)
    }

    @Test
    fun referenceCanResolveChildPrototypeWithoutRetainingWrapper() {
        val child = Box(1f, 1f, 1f)
        val scene = SolidGroup().apply {
            prototypes {
                solidGroup("model") { set("child", child) }
            }
        }
        val reference = scene.ref(space.kscience.dataforge.names.Name.parse("model"), "instance")
        val childWrapper = reference.getVision(space.kscience.dataforge.names.Name.parse("child"))!!

        assertSame(child, childWrapper.renderSource())
        assertEquals(36, (childWrapper.renderSource() as GeometrySolid).toTriangleMesh().vertexCount)
    }

    @Test
    fun unresolvedReferenceReportsPrototypeFailure() {
        val scene = SolidGroup()
        val reference = scene.ref(space.kscience.dataforge.names.Name.parse("missing"), "missing")

        val exception = assertFailsWith<IllegalStateException> { reference.renderSource() }
        assertTrue(exception.message.orEmpty().contains("Prototype with name"))
    }
}
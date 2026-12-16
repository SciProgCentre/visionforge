package space.kscience.visionforge.lwjgl

import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.Vision
import space.kscience.visionforge.solid.*
import java.util.*
import kotlin.math.sqrt

internal class TriangleMesh(
    val vertices: FloatArray,
    val normals: FloatArray,
) {
    val vertexCount: Int get() = vertices.size / 3
}

// LLM generated code: collect GeometrySolid faces into flat triangle vertex and normal buffers.
internal class TriangleMeshBuilder : GeometryBuilder<TriangleMesh> {
    private val vertices = ArrayList<Float>()
    private val normals = ArrayList<Float>()

    override fun face(
        vertex1: FloatVector3D,
        vertex2: FloatVector3D,
        vertex3: FloatVector3D,
        normal: FloatVector3D?,
        meta: space.kscience.dataforge.meta.Meta,
    ) {
        val faceNormal = normal?.normalizedOrNull() ?: calculateNormal(vertex1, vertex2, vertex3)
        for (vertex in listOf(vertex1, vertex2, vertex3)) {
            vertices.add(vertex.x)
            vertices.add(vertex.y)
            vertices.add(vertex.z)
            normals.add(faceNormal.x)
            normals.add(faceNormal.y)
            normals.add(faceNormal.z)
        }
    }

    override fun build(): TriangleMesh = TriangleMesh(vertices.toFloatArray(), normals.toFloatArray())

    private fun calculateNormal(
        vertex1: FloatVector3D,
        vertex2: FloatVector3D,
        vertex3: FloatVector3D,
    ): FloatVector3D {
        val abX = vertex2.x - vertex1.x
        val abY = vertex2.y - vertex1.y
        val abZ = vertex2.z - vertex1.z
        val acX = vertex3.x - vertex1.x
        val acY = vertex3.y - vertex1.y
        val acZ = vertex3.z - vertex1.z
        return Float32Vector3D(
            abY * acZ - abZ * acY,
            abZ * acX - abX * acZ,
            abX * acY - abY * acX,
        ).normalizedOrNull() ?: Float32Vector3D(0f, 0f, 1f)
    }
}

internal fun GeometrySolid.toTriangleMesh(): TriangleMesh = TriangleMeshBuilder().also(::toGeometry).build()

internal fun Composite.toTriangleMesh(): TriangleMesh = TriangleMeshBuilder().also { it.composite(this) }.build()

internal fun Solid.renderSource(): Solid {
    var current = this
    val visited = IdentityHashMap<Solid, Boolean>()
    while (visited.put(current, true) == null) {
        val next = (current as Vision).prototype
        if (next === current) return current
        current = next
    }
    error("Cyclic solid reference at ${this::class.simpleName}")
}

internal class TriangleMeshCache {
    private val meshes = IdentityHashMap<Solid, TriangleMesh>()

    fun getOrBuild(solid: Solid, build: (Solid) -> TriangleMesh): TriangleMesh =
        meshes[solid] ?: build(solid).also { meshes[solid] = it }

    fun clear() {
        meshes.clear()
    }
}

private fun FloatVector3D.normalizedOrNull(): FloatVector3D? {
    val length = sqrt(x * x + y * y + z * z)
    return if (length > 0f) Float32Vector3D(x / length, y / length, z / length) else null
}
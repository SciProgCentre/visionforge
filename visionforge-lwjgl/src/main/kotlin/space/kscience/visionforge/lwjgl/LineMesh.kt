package space.kscience.visionforge.lwjgl

import space.kscience.visionforge.solid.PolyLine

// LLM generated code: convert finite non-degenerate polyline segments into renderer-neutral vertex data.
internal data class LineMesh(val vertices: FloatArray) {
    val vertexCount: Int get() = vertices.size / 3
}

internal fun PolyLine.toLineMesh(): LineMesh {
    val vertices = ArrayList<Float>()
    for (index in 0 until points.lastIndex) {
        val start = points[index]
        val end = points[index + 1]
        if (!start.x.isFinite() || !start.y.isFinite() || !start.z.isFinite()) continue
        if (!end.x.isFinite() || !end.y.isFinite() || !end.z.isFinite()) continue
        if (start.x == end.x && start.y == end.y && start.z == end.z) continue
        vertices.add(start.x)
        vertices.add(start.y)
        vertices.add(start.z)
        vertices.add(end.x)
        vertices.add(end.y)
        vertices.add(end.z)
    }
    return LineMesh(vertices.toFloatArray())
}
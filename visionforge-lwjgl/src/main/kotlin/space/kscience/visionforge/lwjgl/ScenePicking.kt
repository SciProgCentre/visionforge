package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.names.Name
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import kotlin.math.max
import kotlin.math.sqrt

// LLM generated code: retain rendered primitive ownership and find the nearest vision intersected by a camera ray.
internal data class PickingRay(val origin: Float32Vector3D, val direction: Float32Vector3D)

internal data class PickTriangle(
    val selectedName: Name,
    val first: Float32Vector3D,
    val second: Float32Vector3D,
    val third: Float32Vector3D,
)

internal data class PickLineSegment(
    val selectedName: Name,
    val first: Float32Vector3D,
    val second: Float32Vector3D,
    val width: Float,
)

internal data class ScenePickHit(val selectedName: Name, val distance: Float)

internal fun pickScene(
    ray: PickingRay,
    triangles: List<PickTriangle>,
    lineSegments: List<PickLineSegment>,
    nearClip: Float,
    farClip: Float,
    lineWorldUnitsPerPixel: Float,
    framebufferPixelsPerComponentPixel: Float = 1f,
): ScenePickHit? {
    var closestHit: ScenePickHit? = null
    val framebufferScale = framebufferPixelsPerComponentPixel.takeIf { it.isFinite() && it > 0f } ?: 1f
    triangles.forEach { triangle ->
        val distance = ray.intersect(triangle) ?: return@forEach
        if (distance in nearClip..farClip && (closestHit == null || distance < closestHit.distance)) {
            closestHit = ScenePickHit(triangle.selectedName, distance)
        }
    }
    lineSegments.forEach { segment ->
        val hit = ray.distanceTo(segment) ?: return@forEach
        val lineWidthInComponentPixels = segment.width / framebufferScale
        val tolerance = hit.distance * lineWorldUnitsPerPixel * max(4f, lineWidthInComponentPixels / 2f)
        if (hit.distance in nearClip..farClip && hit.separation <= tolerance &&
            (closestHit == null || hit.distance < closestHit.distance)
        ) {
            closestHit = ScenePickHit(segment.selectedName, hit.distance)
        }
    }
    return closestHit
}

private fun PickingRay.intersect(triangle: PickTriangle): Float? {
    val edge1 = triangle.second - triangle.first
    val edge2 = triangle.third - triangle.first
    val p = direction.cross(edge2)
    val determinant = edge1.dot(p)
    if (kotlin.math.abs(determinant) < 1e-7f) return null
    val inverseDeterminant = 1f / determinant
    val fromFirst = origin - triangle.first
    val u = fromFirst.dot(p) * inverseDeterminant
    if (u !in 0f..1f) return null
    val q = fromFirst.cross(edge1)
    val v = direction.dot(q) * inverseDeterminant
    if (v < 0f || u + v > 1f) return null
    return (edge2.dot(q) * inverseDeterminant).takeIf { it >= 0f && it.isFinite() }
}

private data class LineHit(val distance: Float, val separation: Float)

private fun PickingRay.distanceTo(segment: PickLineSegment): LineHit? {
    val line = segment.second - segment.first
    val fromOrigin = segment.first - origin
    val lineLengthSquared = line.dot(line)
    if (lineLengthSquared <= 1e-12f) {
        val distance = max(0f, direction.dot(fromOrigin))
        return LineHit(distance, (origin + direction * distance - segment.first).length())
    }

    val directionLine = direction.dot(line)
    val originLine = fromOrigin.dot(line)
    val originDirection = fromOrigin.dot(direction)
    val denominator = lineLengthSquared - directionLine * directionLine
    var segmentPosition = if (kotlin.math.abs(denominator) > 1e-12f) {
        ((directionLine * originDirection - originLine) / denominator).coerceIn(0f, 1f)
    } else {
        (originLine / lineLengthSquared).coerceIn(0f, 1f)
    }
    var rayDistance = max(0f, originDirection + directionLine * segmentPosition)
    segmentPosition = ((directionLine * rayDistance - originLine) / lineLengthSquared).coerceIn(0f, 1f)
    rayDistance = max(0f, originDirection + directionLine * segmentPosition)
    val rayPoint = origin + direction * rayDistance
    val linePoint = segment.first + line * segmentPosition
    return LineHit(rayDistance, (rayPoint - linePoint).length())
}

private operator fun Float32Vector3D.plus(other: Float32Vector3D): Float32Vector3D =
    Float32Vector3D(x + other.x, y + other.y, z + other.z)

private operator fun Float32Vector3D.minus(other: Float32Vector3D): Float32Vector3D =
    Float32Vector3D(x - other.x, y - other.y, z - other.z)

private operator fun Float32Vector3D.times(scalar: Float): Float32Vector3D =
    Float32Vector3D(x * scalar, y * scalar, z * scalar)

private fun Float32Vector3D.dot(other: Float32Vector3D): Float = x * other.x + y * other.y + z * other.z

private fun Float32Vector3D.cross(other: Float32Vector3D): Float32Vector3D = Float32Vector3D(
    y * other.z - z * other.y,
    z * other.x - x * other.z,
    x * other.y - y * other.x,
)

private fun Float32Vector3D.length(): Float = sqrt(dot(this))
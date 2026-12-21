package space.kscience.visionforge.lwjgl

import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import kotlin.math.*

// LLM generated code: reusable perspective orbit-camera math for the LWJGL solid preview.
internal class OrbitCamera(
    options: LwjglCameraOptions = LwjglCameraOptions(),
    private val minDistance: Float = 0.001f,
    private val maxDistance: Float = Float.MAX_VALUE,
    private val fieldOfView: Float = Math.toRadians(options.fieldOfViewDegrees.toDouble()).toFloat(),
    private val nearClip: Float = options.nearClip,
    private val farClip: Float = options.farClip,
) {
    var targetX: Float = 0f
        private set
    var targetY: Float = 0f
        private set
    var targetZ: Float = 0f
        private set

    var yaw: Float = options.yawRadians
        private set
    var pitch: Float = options.pitchRadians.coerceIn(-MAX_PITCH, MAX_PITCH)
        private set
    var distance: Float = options.distance
        private set

    init {
        require(minDistance.isFinite() && minDistance > 0f)
        require(maxDistance.isFinite() && maxDistance >= minDistance)
        require(distance.isFinite() && distance > 0f)
        require(fieldOfView.isFinite() && fieldOfView > 0f && fieldOfView < PI.toFloat())
    }

    fun orbit(deltaX: Float, deltaY: Float) {
        if (!deltaX.isFinite() || !deltaY.isFinite()) return
        yaw -= deltaX * ORBIT_SENSITIVITY
        pitch = (pitch + deltaY * ORBIT_SENSITIVITY).coerceIn(-MAX_PITCH, MAX_PITCH)
    }

    fun pan(deltaX: Float, deltaY: Float, viewportHeight: Int) {
        if (viewportHeight <= 0 || !deltaX.isFinite() || !deltaY.isFinite()) return
        (val rightX, val rightY, val rightZ, val upX, val upY, val upZ) = basis()
        val worldUnitsPerPixel = 2f * distance * tan(fieldOfView / 2f) / viewportHeight
        val horizontal = -deltaX * worldUnitsPerPixel
        val vertical = deltaY * worldUnitsPerPixel
        targetX += rightX * horizontal + upX * vertical
        targetY += rightY * horizontal + upY * vertical
        targetZ += rightZ * horizontal + upZ * vertical
    }

    fun zoom(wheelRotation: Float) {
        if (!wheelRotation.isFinite()) return
        distance = (distance * exp(wheelRotation * ZOOM_SENSITIVITY)).coerceIn(minDistance, maxDistance)
    }

    fun depth(x: Float, y: Float, z: Float): Float {
        val basis = basis()
        val eyeX = targetX + basis.offsetX
        val eyeY = targetY + basis.offsetY
        val eyeZ = targetZ + basis.offsetZ
        return (x - eyeX) * basis.forwardX + (y - eyeY) * basis.forwardY + (z - eyeZ) * basis.forwardZ
    }

    fun pickingRay(
        screenX: Int,
        screenY: Int,
        viewportWidth: Int,
        viewportHeight: Int,
        projectionWidth: Int = viewportWidth,
        projectionHeight: Int = viewportHeight,
    ): PickingRay? {
        if (viewportWidth <= 0 || viewportHeight <= 0) return null
        val basis = basis()
        val eyeX = targetX + basis.offsetX
        val eyeY = targetY + basis.offsetY
        val eyeZ = targetZ + basis.offsetZ
        val normalizedX = 2f * screenX / viewportWidth - 1f
        val normalizedY = 1f - 2f * screenY / viewportHeight
        val aspect = if (projectionWidth > 0 && projectionHeight > 0) {
            projectionWidth.toFloat() / projectionHeight
        } else {
            viewportWidth.toFloat() / viewportHeight
        }
        val tanHalfFov = tan(fieldOfView / 2f)
        val directionX = basis.forwardX + basis.rightX * normalizedX * aspect * tanHalfFov +
            basis.upX * normalizedY * tanHalfFov
        val directionY = basis.forwardY + basis.rightY * normalizedX * aspect * tanHalfFov +
            basis.upY * normalizedY * tanHalfFov
        val directionZ = basis.forwardZ + basis.rightZ * normalizedX * aspect * tanHalfFov +
            basis.upZ * normalizedY * tanHalfFov
        val length = sqrt(directionX * directionX + directionY * directionY + directionZ * directionZ)
        if (!length.isFinite() || length <= 0f) return null
        return PickingRay(
            origin = Float32Vector3D(eyeX, eyeY, eyeZ),
            direction = Float32Vector3D(directionX / length, directionY / length, directionZ / length),
        )
    }

    fun lineWorldUnitsPerPixel(viewportHeight: Int): Float =
        if (viewportHeight > 0) 2f * tan(fieldOfView / 2f) / viewportHeight else 0f

    val pickingNearClip: Float get() = nearClip
    val pickingFarClip: Float get() = farClip

    fun viewProjectionMatrix(viewportWidth: Int, viewportHeight: Int): FloatArray {
        val aspect = if (viewportWidth > 0 && viewportHeight > 0) {
            viewportWidth.toFloat() / viewportHeight
        } else {
            1f
        }
        val safeAspect = aspect.takeIf { it.isFinite() && it > 0f } ?: 1f
        val basis = basis()
        val eyeX = targetX + basis.offsetX
        val eyeY = targetY + basis.offsetY
        val eyeZ = targetZ + basis.offsetZ

        val view = floatArrayOf(
            basis.rightX, basis.upX, -basis.forwardX, 0f,
            basis.rightY, basis.upY, -basis.forwardY, 0f,
            basis.rightZ, basis.upZ, -basis.forwardZ, 0f,
            -(basis.rightX * eyeX + basis.rightY * eyeY + basis.rightZ * eyeZ),
            -(basis.upX * eyeX + basis.upY * eyeY + basis.upZ * eyeZ),
            basis.forwardX * eyeX + basis.forwardY * eyeY + basis.forwardZ * eyeZ,
            1f,
        )
        val focalLength = 1f / tan(fieldOfView / 2f)
        val near = nearClip
        val far = farClip
        val projection = floatArrayOf(
            focalLength / safeAspect, 0f, 0f, 0f,
            0f, focalLength, 0f, 0f,
            0f, 0f, (far + near) / (near - far), -1f,
            0f, 0f, 2f * far * near / (near - far), 0f,
        )
        return multiply(projection, view)
    }

    private fun basis(): CameraBasis {
        val cosPitch = cos(pitch)
        val offsetX = distance * cosPitch * sin(yaw)
        val offsetY = distance * sin(pitch)
        val offsetZ = distance * cosPitch * cos(yaw)
        val forwardX = -offsetX / distance
        val forwardY = -offsetY / distance
        val forwardZ = -offsetZ / distance
        val rightX = -forwardZ
        val rightZ = forwardX
        val rightLength = sqrt(rightX * rightX + rightZ * rightZ).coerceAtLeast(1e-6f)
        val normalizedRightX = rightX / rightLength
        val normalizedRightZ = rightZ / rightLength
        val upX = -normalizedRightZ * forwardY
        val upY = normalizedRightZ * forwardX - normalizedRightX * forwardZ
        val upZ = normalizedRightX * forwardY
        return CameraBasis(
            offsetX = offsetX,
            offsetY = offsetY,
            offsetZ = offsetZ,
            forwardX = forwardX,
            forwardY = forwardY,
            forwardZ = forwardZ,
            rightX = normalizedRightX,
            rightY = 0f,
            rightZ = normalizedRightZ,
            upX = upX,
            upY = upY,
            upZ = upZ,
        )
    }

    private fun multiply(left: FloatArray, right: FloatArray): FloatArray = FloatArray(16).also { result ->
        for (column in 0..3) {
            for (row in 0..3) {
                var value = 0f
                for (k in 0..3) value += left[k * 4 + row] * right[column * 4 + k]
                result[column * 4 + row] = value
            }
        }
    }

    private data class CameraBasis(
        val offsetX: Float,
        val offsetY: Float,
        val offsetZ: Float,
        val forwardX: Float,
        val forwardY: Float,
        val forwardZ: Float,
        val rightX: Float,
        val rightY: Float,
        val rightZ: Float,
        val upX: Float,
        val upY: Float,
        val upZ: Float,
    )

    private companion object {
        const val ORBIT_SENSITIVITY = 0.01f
        const val ZOOM_SENSITIVITY = 0.12f
        val MAX_PITCH: Float = (PI / 2.0 - 0.01).toFloat()
    }
}
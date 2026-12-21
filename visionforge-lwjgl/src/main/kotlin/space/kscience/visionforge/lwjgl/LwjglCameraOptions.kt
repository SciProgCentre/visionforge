package space.kscience.visionforge.lwjgl

import space.kscience.visionforge.solid.specifications.CameraScheme
import space.kscience.visionforge.solid.specifications.Canvas3DOptions

/** Initial orbit-camera settings for [LwjglSolidView]. Angles are in radians and field of view is in degrees. */
public data class LwjglCameraOptions(
    public val yawRadians: Float = CameraScheme.INITIAL_AZIMUTH.toFloat(),
    public val pitchRadians: Float = CameraScheme.INITIAL_LATITUDE.toFloat(),
    public val distance: Float = CameraScheme.INITIAL_DISTANCE.toFloat(),
    public val fieldOfViewDegrees: Float = CameraScheme.FIELD_OF_VIEW.toFloat(),
    public val nearClip: Float = CameraScheme.NEAR_CLIP.toFloat(),
    public val farClip: Float = CameraScheme.FAR_CLIP.toFloat(),
) {
    init {
        require(yawRadians.isFinite()) { "Camera yaw must be finite" }
        require(pitchRadians.isFinite()) { "Camera pitch must be finite" }
        require(distance.isFinite() && distance > 0f) {
            "Camera distance must be finite and positive"
        }
        require(fieldOfViewDegrees.isFinite() && fieldOfViewDegrees in MIN_FIELD_OF_VIEW_DEGREES..MAX_FIELD_OF_VIEW_DEGREES) {
            "Camera field of view must be between $MIN_FIELD_OF_VIEW_DEGREES and $MAX_FIELD_OF_VIEW_DEGREES degrees"
        }
        require(nearClip.isFinite() && nearClip > 0f) { "Camera near clipping plane must be finite and positive" }
        require(farClip.isFinite() && farClip > nearClip) { "Camera far clipping plane must be finite and greater than near clipping plane" }
    }

    public companion object {
        public const val MIN_FIELD_OF_VIEW_DEGREES: Float = 1f
        public const val MAX_FIELD_OF_VIEW_DEGREES: Float = 179f

        public fun from(options: Canvas3DOptions): LwjglCameraOptions = options.camera.let { camera ->
            LwjglCameraOptions(
                yawRadians = camera.azimuth.toFloat(),
                pitchRadians = camera.latitude.toFloat(),
                distance = camera.distance.toFloat(),
                fieldOfViewDegrees = camera.fov.toFloat(),
                nearClip = camera.nearClip.toFloat(),
                farClip = camera.farClip.toFloat(),
            )
        }
    }
}
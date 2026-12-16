package space.kscience.visionforge.lwjgl

/** Initial orbit-camera settings for [LwjglSolidView]. Angles are in radians and field of view is in degrees. */
public data class LwjglCameraOptions(
    public val yawRadians: Float = 0.65f,
    public val pitchRadians: Float = 0.45f,
    public val distance: Float = 5f,
    public val fieldOfViewDegrees: Float = 45f,
) {
    init {
        require(yawRadians.isFinite()) { "Camera yaw must be finite" }
        require(pitchRadians.isFinite()) { "Camera pitch must be finite" }
        require(distance.isFinite() && distance in MIN_DISTANCE..MAX_DISTANCE) {
            "Camera distance must be between $MIN_DISTANCE and $MAX_DISTANCE"
        }
        require(fieldOfViewDegrees.isFinite() && fieldOfViewDegrees in MIN_FIELD_OF_VIEW_DEGREES..MAX_FIELD_OF_VIEW_DEGREES) {
            "Camera field of view must be between $MIN_FIELD_OF_VIEW_DEGREES and $MAX_FIELD_OF_VIEW_DEGREES degrees"
        }
    }

    public companion object {
        public const val MIN_DISTANCE: Float = 0.25f
        public const val MAX_DISTANCE: Float = 250f
        public const val MIN_FIELD_OF_VIEW_DEGREES: Float = 1f
        public const val MAX_FIELD_OF_VIEW_DEGREES: Float = 179f
    }
}
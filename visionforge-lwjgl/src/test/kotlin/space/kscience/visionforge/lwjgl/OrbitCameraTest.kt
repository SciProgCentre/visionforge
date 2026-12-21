package space.kscience.visionforge.lwjgl

import space.kscience.visionforge.solid.specifications.CameraScheme
import space.kscience.visionforge.solid.specifications.Canvas3DOptions
import kotlin.test.*

// LLM generated code: validate orbit-camera projection and bounded interactive controls.
class OrbitCameraTest {
    @Test
    fun projectionIsFiniteAndCentersTheTargetEvenForAnEmptyViewport() {
        val camera = OrbitCamera()
        val projection = camera.viewProjectionMatrix(800, 600)
        val emptyViewportProjection = camera.viewProjectionMatrix(0, 0)

        assertEquals(16, projection.size)
        assertTrue(projection.all(Float::isFinite))
        assertTrue(emptyViewportProjection.all(Float::isFinite))
        assertTrue(projection[15] > 0f)
        assertEquals(0f, projection[12] / projection[15], 0.0001f)
        assertEquals(0f, projection[13] / projection[15], 0.0001f)
    }

    @Test
    fun orbitAndPanChangeTheViewProjection() {
        val camera = OrbitCamera()
        val initial = camera.viewProjectionMatrix(800, 600)

        camera.orbit(20f, -10f)
        val orbited = camera.viewProjectionMatrix(800, 600)
        assertNotEquals(initial.toList(), orbited.toList())

        camera.pan(15f, -8f, 600)
        val panned = camera.viewProjectionMatrix(800, 600)
        assertNotEquals(orbited.toList(), panned.toList())
        val targetBeforeInvalidPan = listOf(camera.targetX, camera.targetY, camera.targetZ)
        camera.pan(100f, 100f, 0)
        assertEquals(targetBeforeInvalidPan, listOf(camera.targetX, camera.targetY, camera.targetZ))
    }

    @Test
    fun pickingRayUsesScreenCoordinatesAndCameraClipPlanes() {
        val camera = OrbitCamera(LwjglCameraOptions(yawRadians = 0f, pitchRadians = 0f, distance = 10f))
        val center = camera.pickingRay(400, 300, 800, 600)!!
        val upperRight = camera.pickingRay(600, 150, 800, 600)!!

        assertEquals(0f, center.direction.x, 0.0001f)
        assertEquals(0f, center.direction.y, 0.0001f)
        assertEquals(-1f, center.direction.z, 0.0001f)
        assertTrue(upperRight.direction.x > 0f)
        assertTrue(upperRight.direction.y > 0f)
        assertTrue(camera.pickingNearClip <= 1f && camera.pickingFarClip >= 1f)
        assertNull(camera.pickingRay(0, 0, 0, 600))

        val clipped = OrbitCamera(LwjglCameraOptions(nearClip = 0.5f, farClip = 20f))
        assertEquals(0.5f, clipped.pickingNearClip)
        assertEquals(20f, clipped.pickingFarClip)
    }

    @Test
    fun zoomClampsToConfiguredDistanceBounds() {
        val camera = OrbitCamera(minDistance = 1f, maxDistance = 10f)

        camera.zoom(-1000f)
        assertEquals(1f, camera.distance)

        camera.zoom(1000f)
        assertEquals(10f, camera.distance)
    }

    @Test
    fun cameraOptionsInitializePoseAndProjection() {
        val defaults = OrbitCamera()
        assertEquals(CameraScheme.INITIAL_AZIMUTH.toFloat(), defaults.yaw)
        assertEquals(CameraScheme.INITIAL_LATITUDE.toFloat(), defaults.pitch)
        assertEquals(CameraScheme.INITIAL_DISTANCE.toFloat(), defaults.distance)

        val canvasOptions = Canvas3DOptions {
            camera.azimuth = 1.0
            camera.latitude = 0.7
            camera.distance = 800.0
            camera.fov = 60
            camera.nearClip = 0.5
            camera.farClip = 5000.0
        }
        val options = LwjglCameraOptions.from(canvasOptions)
        val custom = OrbitCamera(options)
        assertEquals(1f, custom.yaw)
        assertEquals(0.7f, custom.pitch)
        assertEquals(800f, custom.distance)
        assertNotEquals(defaults.viewProjectionMatrix(800, 600).toList(), custom.viewProjectionMatrix(800, 600).toList())

        val clippingCamera = OrbitCamera(
            LwjglCameraOptions(yawRadians = 0f, pitchRadians = 0f, distance = 10f, nearClip = 0.5f, farClip = 5000f),
        )
        val projection = clippingCamera.viewProjectionMatrix(800, 600)
        val near = options.nearClip
        val far = options.farClip
        assertEquals((far + near) / (near - far), projection[10], 0.000001f)
        assertEquals(
            2f * far * near / (near - far),
            projection[14] + projection[10] * clippingCamera.distance,
            0.0001f,
        )

        val largeDistance = OrbitCamera(LwjglCameraOptions(distance = 800f))
        assertEquals(800f, largeDistance.distance)

        val widerFieldOfView = OrbitCamera(LwjglCameraOptions(fieldOfViewDegrees = 60f))
        assertNotEquals(defaults.viewProjectionMatrix(800, 600).toList(), widerFieldOfView.viewProjectionMatrix(800, 600).toList())
    }

    @Test
    fun cameraOptionsRejectInvalidAndUnsupportedValues() {
        assertFailsWith<IllegalArgumentException> { LwjglCameraOptions(yawRadians = Float.NaN) }
        assertFailsWith<IllegalArgumentException> { LwjglCameraOptions(pitchRadians = Float.POSITIVE_INFINITY) }
        assertFailsWith<IllegalArgumentException> { LwjglCameraOptions(distance = 0f) }
        assertFailsWith<IllegalArgumentException> { LwjglCameraOptions(fieldOfViewDegrees = 0.5f) }
        assertFailsWith<IllegalArgumentException> { LwjglCameraOptions(fieldOfViewDegrees = 180f) }
        assertFailsWith<IllegalArgumentException> { LwjglCameraOptions(nearClip = 0f) }
        assertFailsWith<IllegalArgumentException> { LwjglCameraOptions(nearClip = Float.NaN) }
        assertFailsWith<IllegalArgumentException> { LwjglCameraOptions(nearClip = 10f, farClip = 10f) }
    }
}
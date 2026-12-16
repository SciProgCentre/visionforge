package space.kscience.visionforge.lwjgl

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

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
    fun zoomClampsToConfiguredDistanceBounds() {
        val camera = OrbitCamera(minDistance = 1f, maxDistance = 10f)

        camera.zoom(-1000f)
        assertEquals(1f, camera.distance)

        camera.zoom(1000f)
        assertEquals(10f, camera.distance)
    }
}
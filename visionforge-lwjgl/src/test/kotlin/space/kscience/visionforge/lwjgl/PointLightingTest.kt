package space.kscience.visionforge.lwjgl

import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.solid.*
import space.kscience.visionforge.visible
import kotlin.test.Test
import kotlin.test.assertEquals

// LLM generated code: verify point-light world transforms, visibility and safe property handling.
class PointLightingTest {
    @Test
    fun appliesNestedGroupAndLightTransforms() {
        val scene = SolidGroup().apply {
            position = Float32Vector3D(2f, 0f, 0f)
            pointLight(0f, 3f, 0f, name = "point")
        }
        val contribution = scene.collectPointLights().single()

        assertEquals(Float32Vector3D(2f, 3f, 0f), contribution.position)
        assertEquals(RgbColor.WHITE, contribution.color)
        assertEquals(1f, contribution.intensity)
    }

    @Test
    fun appliesParentScaleAndRotationToLightPosition() {
        val scene = SolidGroup().apply {
            scale = Float32Vector3D(2f, 2f, 2f)
            rotationZ = (Math.PI / 2.0).toFloat()
            solidGroup("nested") {
                pointLight(1f, 0f, 0f, name = "point")
            }
        }
        val contribution = scene.collectPointLights().single()

        assertEquals(0f, contribution.position.x, absoluteTolerance = 0.0001f)
        assertEquals(2f, contribution.position.y, absoluteTolerance = 0.0001f)
        assertEquals(0f, contribution.position.z, absoluteTolerance = 0.0001f)
    }

    @Test
    fun skipsInvisibleAndInvalidLightsAndCapsTheShaderBatch() {
        val scene = SolidGroup().apply {
            solidGroup("hidden") {
                visible = false
                pointLight(0f, 0f, 0f, name = "hidden")
            }
            solidGroup("ignored") {
                ignore = true
                pointLight(0f, 0f, 0f, name = "ignored")
            }
            pointLight(0f, 0f, 0f, name = "invalid") { intensity = Double.NaN }
            pointLight(Float.NaN, 0f, 0f, name = "nonFinite")
            pointLight(0f, 0f, 0f, name = "valid") { intensity = 100.0 }
        }

        val lights = scene.collectPointLights()
        assertEquals(1, lights.size)
        assertEquals(16f, lights.single().intensity)
        assertEquals(8, MAX_POINT_LIGHTS)
    }
}
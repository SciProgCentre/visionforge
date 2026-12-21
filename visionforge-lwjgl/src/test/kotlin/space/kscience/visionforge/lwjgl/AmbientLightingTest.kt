package space.kscience.visionforge.lwjgl

import space.kscience.visionforge.solid.*
import space.kscience.visionforge.visible
import kotlin.test.Test
import kotlin.test.assertEquals

// LLM generated code: verify ambient light defaults, color/intensity accumulation and safe filtering.
class AmbientLightingTest {
    @Test
    fun noLightsAndDefaultLightHaveExpectedValues() {
        assertEquals(RgbColor(0f, 0f, 0f), resolveAmbientLighting(emptyList()))

        val light = AmbientLightSource()
        val contribution = light.collectAmbientLights().single()
        assertEquals(1.0, contribution.intensity.toDouble())
        assertEquals(RgbColor.WHITE, contribution.color)
        assertEquals(RgbColor(0.25f, 0.25f, 0.25f), resolveAmbientLighting(listOf(contribution)))
    }

    @Test
    fun collectsLightsFromVisibleGroupsAndSkipsHiddenOrIgnoredBranches() {
        val scene = SolidGroup().apply {
            ambientLight { color("red") }
            this["hidden"] = SolidGroup().apply {
                visible = false
                ambientLight { color("green") }
            }
            this["ignored"] = SolidGroup().apply {
                ignore = true
                ambientLight { color("blue") }
            }
        }

        val lights = scene.collectAmbientLights()
        assertEquals(1, lights.size)
        assertEquals(RgbColor(1f, 0f, 0f), lights.single().color)
        assertEquals(RgbColor(0.25f, 0f, 0f), resolveAmbientLighting(lights))
    }

    @Test
    fun multipleLightsAccumulateTheirColorAndIntensity() {
        val lighting = resolveAmbientLighting(
            listOf(
                AmbientLightContribution(RgbColor(1f, 0f, 0f), intensity = 2f),
                AmbientLightContribution(RgbColor(0f, 1f, 0.5f), intensity = 1f),
            ),
        )

        assertEquals(RgbColor(0.5f, 0.25f, 0.125f), lighting)
    }

    @Test
    fun invisibleAndInvalidLightsDoNotContribute() {
        val lighting = resolveAmbientLighting(
            listOf(
                AmbientLightContribution(RgbColor.WHITE, intensity = 4f, visible = false),
                AmbientLightContribution(RgbColor.WHITE, intensity = Float.NaN),
                AmbientLightContribution(RgbColor.WHITE, intensity = -1f),
                AmbientLightContribution(RgbColor(1f, 0f, 0f), intensity = 4f),
            ),
        )

        assertEquals(RgbColor(1f, 0f, 0f), lighting)
    }
}
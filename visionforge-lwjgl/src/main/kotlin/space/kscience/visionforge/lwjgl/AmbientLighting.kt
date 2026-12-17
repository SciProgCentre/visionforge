package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.meta.boolean
import space.kscience.dataforge.names.Name
import space.kscience.visionforge.Vision
import space.kscience.visionforge.solid.AmbientLightSource
import space.kscience.visionforge.solid.Solid
import space.kscience.visionforge.solid.SolidGroup
import space.kscience.visionforge.solid.ignore

// LLM generated code: resolve visible ambient light contributions for the solid preview shader.
internal data class AmbientLightContribution(
    val color: RgbColor,
    val intensity: Float,
    val visible: Boolean = true,
)

internal fun Solid.collectAmbientLights(
    parentVisible: Boolean = true,
    layerSelection: LwjglLayerSelection = LwjglLayerSelection.DEFAULT,
): List<AmbientLightContribution> {
    if (!layerSelection.includesDefaultLayer()) return emptyList()
    if (ignore == true) return emptyList()
    val visible = parentVisible && readProperty(Vision.VISIBLE_KEY, inherited = true).boolean != false
    if (!visible) return emptyList()
    return when (this) {
        is SolidGroup -> visions.values.flatMap { it.collectAmbientLights() }
        is AmbientLightSource -> listOf(
            AmbientLightContribution(
                color = readProperty(Name.of("color"), inherited = false)?.toRgbColor() ?: RgbColor.WHITE,
                intensity = intensity.toFloat(),
            ),
        )
        else -> emptyList()
    }
}

internal fun resolveAmbientLighting(lights: Iterable<AmbientLightContribution>): RgbColor {
    var red = 0f
    var green = 0f
    var blue = 0f
    lights.filter(AmbientLightContribution::visible).forEach { light ->
        val intensity = light.intensity.takeIf(Float::isFinite)?.coerceAtLeast(0f) ?: 0f
        red += light.color.red.safeChannel() * intensity * AMBIENT_INTENSITY_SCALE
        green += light.color.green.safeChannel() * intensity * AMBIENT_INTENSITY_SCALE
        blue += light.color.blue.safeChannel() * intensity * AMBIENT_INTENSITY_SCALE
    }
    return RgbColor(red.coerceIn(0f, 1f), green.coerceIn(0f, 1f), blue.coerceIn(0f, 1f))
}

private fun Float.safeChannel(): Float = takeIf(Float::isFinite)?.coerceIn(0f, 1f) ?: 0f

private const val AMBIENT_INTENSITY_SCALE = 0.25f
package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.meta.boolean
import space.kscience.dataforge.meta.number
import space.kscience.dataforge.names.Name
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.Vision
import space.kscience.visionforge.solid.*

internal const val MAX_POINT_LIGHTS = 8

// LLM generated code: resolve point-light values and solid transforms for the LWJGL shader.
internal data class PointLightContribution(
    val position: Float32Vector3D,
    val color: RgbColor,
    val intensity: Float,
)

internal fun Solid.isEffectivelyVisible(parentVisible: Boolean): Boolean =
    parentVisible && ignore != true && readProperty(Vision.VISIBLE_KEY, inherited = true).boolean != false

internal fun Solid.collectPointLights(
    parentTransforms: List<SolidTransform> = emptyList(),
    parentVisible: Boolean = true,
    layerSelection: LwjglLayerSelection = LwjglLayerSelection.DEFAULT,
): List<PointLightContribution> {
    if (!layerSelection.includesDefaultLayer()) return emptyList()
    val source = try {
        renderSource()
    } catch (_: Exception) {
        return emptyList()
    }
    val visible = try {
        isEffectivelyVisible(parentVisible)
    } catch (_: Exception) {
        false
    }
    if (!visible) return emptyList()
    val transforms = parentTransforms + SolidTransform.from(this, source)
    return when (source) {
        is SolidContainer -> (this as? SolidContainer)?.visions?.values.orEmpty().flatMap { child ->
            child.collectPointLights(transforms, visible, layerSelection)
        }

        is LightSource if source !== this -> emptyList()
        is PointLightSource -> listOfNotNull(
            source.toContribution(transforms)?.let { contribution ->
                contribution.copy(
                    intensity = (readProperty(LightSource.INTENSITY_KEY, inherited = false).number?.toFloat()
                        ?: contribution.intensity).takeIf(Float::isFinite)?.coerceIn(0f, 16f) ?: 0f,
                    color = readProperty(Name.of("color"), inherited = false)?.toRgbColor() ?: contribution.color,
                ).takeIf { it.intensity > 0f }
            },
        )

        else -> emptyList()
    }
}

internal fun PointLightSource.toContribution(transforms: List<SolidTransform>): PointLightContribution? {
    val position = transforms.asReversed().fold(Float32Vector3D(0f, 0f, 0f)) { current, transform ->
        transform.apply(current)
    }
    if (!position.x.isFinite() || !position.y.isFinite() || !position.z.isFinite()) return null
    val intensity = intensity.toFloat().takeIf(Float::isFinite)?.coerceIn(0f, 16f) ?: 0f
    if (intensity <= 0f) return null
    val color = readProperty(Name.of("color"), inherited = false)?.toRgbColor() ?: RgbColor.WHITE
    return PointLightContribution(position, color, intensity)
}
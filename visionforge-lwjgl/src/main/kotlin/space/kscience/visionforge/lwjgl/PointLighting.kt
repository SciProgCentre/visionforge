package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.meta.boolean
import space.kscience.dataforge.meta.number
import space.kscience.dataforge.names.Name
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.Vision
import space.kscience.visionforge.solid.*
import kotlin.math.cos
import kotlin.math.sin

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
): List<PointLightContribution> {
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
    return when {
        source is SolidContainer -> (this as? SolidContainer)?.visions?.values.orEmpty().flatMap { child ->
            child.collectPointLights(transforms, visible)
        }
        source is LightSource && source !== this -> emptyList()
        source is PointLightSource -> listOfNotNull(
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

internal data class SolidTransform(
    val position: Float32Vector3D,
    val rotation: Float32Vector3D,
    val scale: Float32Vector3D,
) {
    fun apply(point: Float32Vector3D): Float32Vector3D {
        var scaledX = point.x * scale.x
        var scaledY = point.y * scale.y
        var scaledZ = point.z * scale.z
        val cosX = cos(rotation.x)
        val sinX = sin(rotation.x)
        val cosY = cos(rotation.y)
        val sinY = sin(rotation.y)
        val cosZ = cos(rotation.z)
        val sinZ = sin(rotation.z)
        val rotatedY = scaledY * cosX - scaledZ * sinX
        val rotatedZ = scaledY * sinX + scaledZ * cosX
        scaledY = rotatedY
        scaledZ = rotatedZ
        val rotatedX = scaledX * cosY + scaledZ * sinY
        val rotatedY2 = -scaledX * sinY + scaledZ * cosY
        scaledX = rotatedX
        scaledZ = rotatedY2
        val rotatedX2 = scaledX * cosZ - scaledY * sinZ
        val rotatedY3 = scaledX * sinZ + scaledY * cosZ
        return Float32Vector3D(
            rotatedX2 + position.x,
            rotatedY3 + position.y,
            scaledZ + position.z,
        )
    }

    companion object {
        fun from(solid: Solid, source: Solid = solid): SolidTransform {
            val position = source.position ?: Float32Vector3D(source.x.toFloat(), source.y.toFloat(), source.z.toFloat())
            val rotation = source.rotation ?: Float32Vector3D(
                source.rotationX.toFloat(),
                source.rotationY.toFloat(),
                source.rotationZ.toFloat(),
            )
            val scale = source.scale ?: Float32Vector3D(
                source.scaleX.toFloat(),
                source.scaleY.toFloat(),
                source.scaleZ.toFloat(),
            )
            if (solid !== source) {
                return SolidTransform(
                    position = Float32Vector3D(
                        solid.readProperty(Solid.X_POSITION_KEY, inherited = false).number?.toFloat() ?: position.x,
                        solid.readProperty(Solid.Y_POSITION_KEY, inherited = false).number?.toFloat() ?: position.y,
                        solid.readProperty(Solid.Z_POSITION_KEY, inherited = false).number?.toFloat() ?: position.z,
                    ),
                    rotation = Float32Vector3D(
                        solid.readProperty(Solid.X_ROTATION_KEY, inherited = false).number?.toFloat() ?: rotation.x,
                        solid.readProperty(Solid.Y_ROTATION_KEY, inherited = false).number?.toFloat() ?: rotation.y,
                        solid.readProperty(Solid.Z_ROTATION_KEY, inherited = false).number?.toFloat() ?: rotation.z,
                    ),
                    scale = Float32Vector3D(
                        solid.readProperty(Solid.X_SCALE_KEY, inherited = false).number?.toFloat() ?: scale.x,
                        solid.readProperty(Solid.Y_SCALE_KEY, inherited = false).number?.toFloat() ?: scale.y,
                        solid.readProperty(Solid.Z_SCALE_KEY, inherited = false).number?.toFloat() ?: scale.z,
                    ),
                )
            }
            return SolidTransform(position, rotation, scale)
        }
    }
}
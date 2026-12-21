package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.meta.boolean
import space.kscience.dataforge.meta.number
import space.kscience.visionforge.solid.Solid
import space.kscience.visionforge.solid.SolidMaterial

// LLM generated code: resolve inherited opacity and sort transparent items back-to-front.
internal fun Solid.resolveMaterialOpacity(): Float {
    val opacity = readProperty(SolidMaterial.MATERIAL_OPACITY_KEY, inherited = true).number?.toFloat() ?: 1f
    return opacity.takeIf(Float::isFinite)?.coerceIn(0f, 1f) ?: 1f
}

internal fun Solid.resolveMaterialWireframe(): Boolean =
    properties.getValue(SolidMaterial.MATERIAL_WIREFRAME_KEY)?.boolean
        ?: readProperty(SolidMaterial.MATERIAL_WIREFRAME_KEY, inherited = true).boolean
        ?: false

internal data class TransparentDrawItem(
    val first: Int,
    val count: Int,
    val primitive: TransparentPrimitive,
    val centerX: Float,
    val centerY: Float,
    val centerZ: Float,
    val width: Float = 1f,
    val wireframe: Boolean = false,
)

internal enum class TransparentPrimitive { TRIANGLES, LINES }

internal fun List<TransparentDrawItem>.backToFront(depth: (TransparentDrawItem) -> Float): List<TransparentDrawItem> =
    sortedByDescending { depth(it).takeIf(Float::isFinite) ?: Float.NEGATIVE_INFINITY }
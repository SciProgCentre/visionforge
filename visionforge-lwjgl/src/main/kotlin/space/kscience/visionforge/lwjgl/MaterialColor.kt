package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.meta.Meta
import space.kscience.dataforge.names.Name
import space.kscience.visionforge.Colors
import space.kscience.visionforge.solid.Solid
import space.kscience.visionforge.solid.SolidMaterial
import space.kscience.visionforge.solid.prototype
import java.lang.reflect.Modifier

// LLM generated code: resolve inherited solid material metadata into opaque RGB vertex colors.
internal data class RgbColor(val red: Float, val green: Float, val blue: Float) {
    companion object {
        val BLUE = RgbColor(0.35f, 0.72f, 0.96f)
        val WHITE = RgbColor(1f, 1f, 1f)

        fun fromRgb(rgb: Int): RgbColor = RgbColor(
            red = ((rgb shr 16) and 0xFF) / 255f,
            green = ((rgb shr 8) and 0xFF) / 255f,
            blue = (rgb and 0xFF) / 255f,
        )
    }
}

internal data class MaterialColorResolution(val color: RgbColor, val usedFallback: Boolean)

internal fun Solid.resolveMaterialColor(
    fallback: RgbColor = RgbColor.BLUE,
    inherited: Boolean = true,
): MaterialColorResolution {
    val meta = materialColorMeta(inherited)
        ?: return MaterialColorResolution(fallback, usedFallback = false)
    if (meta.value == null && !meta.hasColorComponents()) {
        return MaterialColorResolution(fallback, usedFallback = false)
    }
    val color = meta.toRgbColor()
    return MaterialColorResolution(color ?: fallback, usedFallback = color == null)
}

private fun Solid.materialColorMeta(inherited: Boolean): Meta? {
    if (!inherited) {
        return readProperty(SolidMaterial.MATERIAL_COLOR_KEY, inherited = false)
            ?.takeIf { it.value != null || it.hasColorComponents() }
    }

    var current: Solid? = this
    while (current != null) {
        val sceneNode = current
        var prototypeLayer: Solid = sceneNode
        while (true) {
            prototypeLayer.directMaterialColorMeta()?.let { return it }
            val prototype = prototypeLayer.prototype
            if (prototype === prototypeLayer) break
            prototypeLayer = prototype
        }
        current = sceneNode.parent as? Solid
    }
    return null
}

private fun Solid.directMaterialColorMeta(): Meta? = readProperty(
    SolidMaterial.MATERIAL_COLOR_KEY,
    inherited = false,
).takeIf { it?.value != null || it?.hasColorComponents() == true }

internal fun Meta.toRgbColor(): RgbColor? {
    if (value == null && !hasColorComponents()) return null

    val color = try {
        Colors.fromMeta(this).trim()
    } catch (_: IllegalArgumentException) {
        return null
    }
    val rgb = color.toRgbInt() ?: namedColors[color.lowercase()] ?: return null
    return RgbColor(
        red = ((rgb shr 16) and 0xFF) / 255f,
        green = ((rgb shr 8) and 0xFF) / 255f,
        blue = (rgb and 0xFF) / 255f,
    )
}

private fun Meta.hasColorComponents(): Boolean = listOf(Colors.RED_KEY, Colors.GREEN_KEY, Colors.BLUE_KEY)
    .any { this[Name.of(it)] != null }

private fun String.toRgbInt(): Int? {
    val digits = removePrefix("#")
    return when (digits.length) {
        3 -> {
            val red = digits[0].digitToIntOrNull(16) ?: return null
            val green = digits[1].digitToIntOrNull(16) ?: return null
            val blue = digits[2].digitToIntOrNull(16) ?: return null
            (red * 17 shl 16) or (green * 17 shl 8) or (blue * 17)
        }
        6 -> digits.toIntOrNull(16)
        else -> null
    }
}

private val namedColors: Map<String, Int> by lazy {
    Colors::class.java.fields.asSequence()
        .filter { it.type == Int::class.javaPrimitiveType && Modifier.isStatic(it.modifiers) }
        .associate { field -> field.name.lowercase() to field.getInt(null) }
}
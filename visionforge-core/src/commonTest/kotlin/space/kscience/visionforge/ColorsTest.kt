package space.kscience.visionforge

import kotlin.test.Test
import kotlin.test.assertEquals

class ColorsTest {
    @Test
    fun rgbFormattingIgnoresAlpha() {
        listOf(0x000000, 0xFF0000, 0x0000FF, 0x00FFFF, 0xFFFF00, 0xFFFFFF).forEach { rgb ->
            val expected = "#" + rgb.toString(16).padStart(6, '0')
            assertEquals(expected, Colors.rgbToString(rgb))
            assertEquals(expected, Colors.rgbToString(rgb or 0xFF000000.toInt()))
            assertEquals(expected, Colors.rgbToString(rgb or 0x80000000.toInt()))
        }
    }
}
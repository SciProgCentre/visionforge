package space.kscience.visionforge.lwjgl

import space.kscience.visionforge.solid.Box
import space.kscience.visionforge.solid.SolidGroup
import space.kscience.visionforge.solid.opacity
import space.kscience.visionforge.solid.set
import kotlin.test.Test
import kotlin.test.assertEquals

// LLM generated code: verify material opacity resolution and transparent draw ordering.
class MaterialOpacityTest {
    @Test
    fun opacityDefaultsInheritsAndAllowsOverrides() {
        val inherited = Box(1f, 1f, 1f)
        val overridden = Box(1f, 1f, 1f)
        SolidGroup().apply {
            opacity = 0.4f
            this["inherited"] = inherited
            this["overridden"] = overridden
            overridden.opacity = 0.7f
        }

        assertEquals(1f, Box(1f, 1f, 1f).resolveMaterialOpacity())
        assertEquals(0.4f, inherited.resolveMaterialOpacity())
        assertEquals(0.7f, overridden.resolveMaterialOpacity())
    }

    @Test
    fun opacityClampsOutOfRangeAndDefaultsInvalidValues() {
        val box = Box(1f, 1f, 1f)
        box.opacity = 1.5f
        assertEquals(1f, box.resolveMaterialOpacity())
        box.opacity = -0.5f
        assertEquals(0f, box.resolveMaterialOpacity())
        box.opacity = Float.NaN
        assertEquals(1f, box.resolveMaterialOpacity())
    }

    @Test
    fun transparentDrawItemsAreSortedBackToFront() {
        val near = TransparentDrawItem(0, 3, TransparentPrimitive.TRIANGLES, 0f, 0f, 1f)
        val far = TransparentDrawItem(3, 3, TransparentPrimitive.TRIANGLES, 0f, 0f, 4f)
        val middle = TransparentDrawItem(6, 2, TransparentPrimitive.LINES, 0f, 0f, 2f)

        assertEquals(listOf(far, middle, near), listOf(near, far, middle).backToFront { it.centerZ })
    }
}
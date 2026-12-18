package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.names.Name
import space.kscience.visionforge.solid.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// LLM generated code: verify supported solid material color parsing and inheritance.
class MaterialColorTest {
    @Test
    fun inheritedAndOverriddenNamedAndHexColorsResolve() {
        var inherited: Box? = null
        var overridden: Box? = null
        SolidGroup().apply {
            color("red")
            inherited = box(1f, 1f, 1f)
            overridden = box(1f, 1f, 1f) { color("#0f8") }
        }

        assertEquals(RgbColor(1f, 0f, 0f), inherited!!.resolveMaterialColor().color)
        assertEquals(RgbColor(0f, 1f, 136f / 255f), overridden!!.resolveMaterialColor().color)
    }

    @Test
    fun numericColorAndFallbackAreDeterministic() {
        val box = Box(1f, 1f, 1f)
        box.color(0x123456)
        assertEquals(RgbColor(0x12 / 255f, 0x34 / 255f, 0x56 / 255f), box.resolveMaterialColor().color)

        box.color("not-a-color")
        val invalid = box.resolveMaterialColor()
        assertTrue(invalid.usedFallback)
        assertEquals(RgbColor.BLUE, invalid.color)

        val missing = Box(1f, 1f, 1f).resolveMaterialColor()
        assertFalse(missing.usedFallback)
        assertEquals(RgbColor.BLUE, missing.color)
    }

    // LLM generated code: reproduce material color precedence across nested references.
    @Test
    fun nestedReferenceDescendantColorsResolveWithLocalOverrides() {
        val scene = SolidGroup().apply {
            prototypes {
                solidGroup("leaf") {
                    color("red")
                    box(1f, 1f, 1f, "colored") { color("green") }
                    box(1f, 1f, 1f, "inherited")
                }
                solidGroup("model") {
                    color("blue")
                    ref(Name.parse("leaf"), "nested")
                }
            }
        }
        val model = scene.ref(Name.parse("model"), "instance")
        val nested = model.getVision(Name.of("nested")) as SolidContainer
        val colored = nested.getVision(Name.of("colored"))!!
        val inherited = nested.getVision(Name.of("inherited"))!!

        assertEquals(RgbColor(0f, 128f / 255f, 0f), colored.resolveMaterialColor().color)
        assertEquals(RgbColor(1f, 0f, 0f), inherited.resolveMaterialColor().color)
        inherited.color("yellow")
        assertEquals(RgbColor(1f, 1f, 0f), inherited.resolveMaterialColor().color)
    }

    @Test
    fun packedRgbConvertsToNormalizedChannels() {
        assertEquals(RgbColor(0x12 / 255f, 0x34 / 255f, 0x56 / 255f), RgbColor.fromRgb(0x123456))
    }
}
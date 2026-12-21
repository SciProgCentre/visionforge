package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.names.Name
import space.kscience.visionforge.SimpleVisionGroup
import space.kscience.visionforge.compose.ComposeVisionRenderer
import space.kscience.visionforge.solid.Box
import space.kscience.visionforge.solid.SolidGroup
import kotlin.test.Test
import kotlin.test.assertEquals

// LLM generated code: verify LWJGL renderer selection for solids and unrelated visions.
class LwjglRendererPluginTest {
    private val renderer = LwjglRendererPlugin()

    @Test
    fun ratesSolidImplementations() {
        assertEquals(ComposeVisionRenderer.DEFAULT_RATING, renderer.rateVision(Box(1f, 1f, 1f)))
        assertEquals(ComposeVisionRenderer.DEFAULT_RATING, renderer.rateVision(SolidGroup()))
    }

    @Test
    fun declinesNonSolidVisions() {
        assertEquals(ComposeVisionRenderer.ZERO_RATING, renderer.rateVision(SimpleVisionGroup()))
    }

    @Test
    fun publishesRendererUnderComposeRendererContentKey() {
        assertEquals(renderer, renderer.content(ComposeVisionRenderer.TYPE)[Name.of("lwjgl")])
    }
}
package space.kscience.visionforge.lwjgl

import androidx.compose.runtime.Composable
import space.kscience.dataforge.context.AbstractPlugin
import space.kscience.dataforge.context.Context
import space.kscience.dataforge.context.PluginFactory
import space.kscience.dataforge.context.PluginTag
import space.kscience.dataforge.meta.Meta
import space.kscience.dataforge.names.Name
import space.kscience.visionforge.Vision
import space.kscience.visionforge.compose.ComposeVisionRenderer
import space.kscience.visionforge.solid.Solid
import space.kscience.visionforge.solid.Solids
import space.kscience.visionforge.solid.specifications.Canvas3DOptions

// LLM generated code: expose the LWJGL solid view through Compose renderer selection.
public class LwjglRendererPlugin : AbstractPlugin(), ComposeVisionRenderer {
    public val solids: Solids by require(Solids)
    override val tag: PluginTag get() = Companion.tag

    override fun rateVision(vision: Vision): Int =
        if (vision is Solid) ComposeVisionRenderer.DEFAULT_RATING else ComposeVisionRenderer.ZERO_RATING

    @Composable
    override fun render(name: Name, vision: Vision, meta: Meta) {
        require(vision is Solid) { "Expected Solid but found ${vision::class}" }
        LwjglSolidView(vision, options = Canvas3DOptions.read(meta))
    }

    override fun content(target: String): Map<Name, Any> =
        if (target == ComposeVisionRenderer.TYPE) {
            mapOf(Name.of("lwjgl") to this)
        } else {
            super.content(target)
        }

    public companion object : PluginFactory<LwjglRendererPlugin> {
        override val tag: PluginTag = PluginTag(name = "vision.lwjgl", group = PluginTag.DATAFORGE_GROUP)

        override fun build(context: Context, meta: Meta): LwjglRendererPlugin = LwjglRendererPlugin()
    }
}
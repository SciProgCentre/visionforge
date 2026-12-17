package space.kscience.visionforge.examples.lwjgl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import space.kscience.dataforge.context.Context
import space.kscience.dataforge.names.Name
import space.kscience.visionforge.Vision
import space.kscience.visionforge.compose.Vision
import space.kscience.visionforge.lwjgl.LwjglRendererPlugin
import space.kscience.visionforge.solid.SolidGroup
import space.kscience.visionforge.solid.specifications.Canvas3DOptions

fun renderDesktopVision(vision: Vision, canvas3DOptions: Canvas3DOptions = Canvas3DOptions()) = application {
    val context = Context("demo") {
        plugin(LwjglRendererPlugin)
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "VisionForge demo",
    ) {
        MaterialTheme {
            Surface(Modifier.fillMaxSize()) {
                Vision(context, vision, Name.of("root"), meta = canvas3DOptions.toMeta())
            }
        }
    }
}

fun renderDesktopSolid(canvas3DOptions: Canvas3DOptions = Canvas3DOptions(), builder: SolidGroup.() -> Unit) = renderDesktopVision(
    vision = SolidGroup(builder),
    canvas3DOptions = canvas3DOptions
)
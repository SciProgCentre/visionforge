package space.kscience.visionforge.examples.lwjgl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import space.kscience.dataforge.context.Context
import space.kscience.visionforge.Vision
import space.kscience.visionforge.compose.Vision
import space.kscience.visionforge.lwjgl.LwjglRendererPlugin
import space.kscience.visionforge.solid.SolidGroup

fun renderDesktopVision(vision: Vision) =application {
    val context = Context("demo") {
        plugin(LwjglRendererPlugin)
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "VisionForge demo",
    ) {
        MaterialTheme {
            Surface(Modifier.fillMaxSize()) {
                Vision(context, vision)
            }
        }
    }
}

fun renderDesktopSolid(builder : SolidGroup.()->Unit) = renderDesktopVision(
    SolidGroup(builder)
)
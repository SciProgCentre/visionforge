package space.kscience.visionforge.lwjgl

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import space.kscience.visionforge.solid.*

/** Standalone window for manually exercising embedded OpenGL surface creation and disposal. */
public fun main(): Unit = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "VisionForge LWJGL surface smoke test",
    ) {
        MaterialTheme {
            var showSolid by remember { mutableStateOf(false) }
            Column(Modifier.fillMaxSize()) {
                OutlinedButton(
                    onClick = { showSolid = !showSolid },
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(if (showSolid) "Show surface prototype" else "Show solid renderer")
                }
                if (showSolid) {
                    LwjglSolidView(
                        SolidGroup {
                            material = SolidMaterial { color("slateblue") }
                            box(1f, 1f, 1f)
                            sphere(0.55f) {
                                x = 1.15f
                                material = SolidMaterial { color("orange") }
                            }
                        },
                        Modifier.weight(1f).fillMaxSize(),
                    )
                } else {
                    LwjglSurface(Modifier.weight(1f).fillMaxSize())
                }
            }
        }
    }
}
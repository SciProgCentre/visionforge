package space.kscience.visionforge.lwjgl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import space.kscience.visionforge.solid.Solid

/** Displays triangle-backed solids with experimental orbit, pan, and zoom controls in an embedded OpenGL surface. */
@Composable
public fun LwjglSolidView(solid: Solid, modifier: Modifier = Modifier) {
    val canvas = remember(solid) { LwjglSolidCanvas(solid) }

    DisposableEffect(canvas) {
        onDispose { canvas.disposeCanvas() }
    }

    SwingPanel(
        factory = { canvas },
        modifier = modifier,
    )
}
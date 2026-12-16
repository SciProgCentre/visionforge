package space.kscience.visionforge.lwjgl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel

/** Displays the experimental embedded OpenGL surface used to evaluate Compose Desktop interop. */
@Composable
public fun LwjglSurface(modifier: Modifier = Modifier) {
    val canvas = remember { ClearColorCanvas() }

    DisposableEffect(canvas) {
        onDispose { canvas.disposeCanvas() }
    }

    SwingPanel(
        factory = { canvas },
        modifier = modifier,
    )
}
package space.kscience.visionforge.lwjgl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import space.kscience.visionforge.solid.Solid

/**
 * Displays triangle-backed solids with experimental orbit, pan, and zoom controls in an embedded OpenGL surface.
 * Increment [sceneRevision] to rebuild the canvas after mutating [solid] in place; this resets the camera.
 */
@Composable
public fun LwjglSolidView(
    solid: Solid,
    modifier: Modifier = Modifier,
    cameraOptions: LwjglCameraOptions = LwjglCameraOptions(),
    sceneRevision: Long = 0L,
) {
    val canvas = remember(solid, cameraOptions, sceneRevision) { LwjglSolidCanvas(solid, cameraOptions) }

    DisposableEffect(canvas) {
        onDispose { canvas.disposeCanvas() }
    }

    SwingPanel(
        factory = { canvas },
        modifier = modifier,
    )
}
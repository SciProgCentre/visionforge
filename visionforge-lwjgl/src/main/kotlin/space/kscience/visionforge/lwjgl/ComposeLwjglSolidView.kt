package space.kscience.visionforge.lwjgl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import space.kscience.visionforge.solid.Solid
import java.awt.EventQueue

/**
 * Displays triangle-backed solids with experimental orbit, pan, and zoom controls in an embedded OpenGL surface.
 * Changes to observed solid properties and group membership refresh the scene without resetting the camera.
 * Increment [sceneRevision] to explicitly rebuild the canvas after mutations that are not observed; this resets the camera.
 */
@Composable
public fun LwjglSolidView(
    solid: Solid,
    modifier: Modifier = Modifier,
    cameraOptions: LwjglCameraOptions = LwjglCameraOptions(),
    sceneRevision: Long = 0L,
) {
    val canvas = remember(solid, cameraOptions, sceneRevision) { LwjglSolidCanvas(solid, cameraOptions) }
    val scope = rememberCoroutineScope()

    DisposableEffect(canvas, solid) {
        val observer = VisionSceneObserver(solid, scope) {
            EventQueue.invokeLater { canvas.refreshScene() }
        }
        onDispose {
            observer.close()
            canvas.disposeFromCompose()
        }
    }

    SwingPanel(
        factory = { canvas },
        modifier = modifier,
    )
}
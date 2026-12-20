package space.kscience.visionforge.lwjgl

import androidx.compose.foundation.layout.*
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import androidx.compose.ui.unit.dp
import space.kscience.dataforge.names.Name
import space.kscience.visionforge.compose.PropertyEditor
import space.kscience.visionforge.compose.VisionCanvasWithSidebar
import space.kscience.visionforge.compose.VisionSidePanel
import space.kscience.visionforge.solid.Solid
import space.kscience.visionforge.solid.specifications.Canvas3DOptions
import java.awt.EventQueue

/**
 * Displays triangle-backed solids with experimental orbit, pan, and zoom controls in an embedded OpenGL surface.
 * Changes to observed solid properties and group membership refresh the scene without resetting the camera.
 * Increment [sceneRevision] to explicitly rebuild the canvas after mutations that are not observed; this resets the camera.
 * [loadingIndicator] receives `true` while the latest scene is being prepared and `false` after installation or failure.
 */
@Composable
public fun LwjglSolidView(
    solid: Solid,
    modifier: Modifier = Modifier,
    options: Canvas3DOptions = Canvas3DOptions(),
    sceneRevision: Long = 0L,
    loadingIndicator: @Composable (Boolean) -> Unit = { isUpdating ->
        if (isUpdating) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Text("Updating scene…", modifier = Modifier.padding(start = 8.dp))
            }
        }
    },
) {
    if (options.controls.enabled) {
        var selectedName by remember(solid) { mutableStateOf<Name?>(null) }
        VisionCanvasWithSidebar(
            modifier = modifier,
            canvas = { canvasModifier ->
                LwjglSolidCanvasView(solid, canvasModifier, options, sceneRevision, loadingIndicator) {
                    selectedName = it
                }
            },
            sidePanel = {
                VisionSidePanel(
                    root = solid,
                    selectedName = selectedName,
                    onSelect = { selectedName = it },
                    scenePropertiesContent = {
                        Text("Canvas settings")
                        PropertyEditor(
                            properties = options.meta,
                            descriptor = Canvas3DOptions.descriptor,
                            expanded = true,
                        )
                    },
                )
            },
        )
    } else {
        LwjglSolidCanvasView(solid, modifier, options, sceneRevision, loadingIndicator)
    }
}

@Composable
private fun LwjglSolidCanvasView(
    solid: Solid,
    modifier: Modifier,
    options: Canvas3DOptions,
    sceneRevision: Long,
    loadingIndicator: @Composable (Boolean) -> Unit,
    onVisionSelect: (Name?) -> Unit = {},
) {
    val cameraOptions = LwjglCameraOptions.from(options)
    val backgroundColor = RgbColor.fromRgb(options.backgroundColor)
    val canvas = remember(solid, cameraOptions, backgroundColor, sceneRevision) {
        LwjglSolidCanvas(solid, cameraOptions, backgroundColor, LwjglLayerSelection.from(options.layers))
    }
    canvas.onVisionSelect = onVisionSelect
    var isSceneUpdating by remember(canvas) { mutableStateOf(true) }
    canvas.onSceneUpdating = { isSceneUpdating = it }
    val scope = rememberCoroutineScope()

    DisposableEffect(canvas, solid) {
        val observer = VisionSceneObserver(solid, scope) {
            EventQueue.invokeLater { canvas.refreshScene() }
        }
        options.observeLayers(canvas) { selection ->
            EventQueue.invokeLater { canvas.updateLayerSelection(selection) }
        }
        onDispose {
            observer.close()
            canvas.disposeFromCompose()
        }
    }

    Column(modifier = modifier) {
        loadingIndicator(isSceneUpdating)
        key(canvas) {
            SwingPanel(
                factory = { canvas },
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
        }
    }
}
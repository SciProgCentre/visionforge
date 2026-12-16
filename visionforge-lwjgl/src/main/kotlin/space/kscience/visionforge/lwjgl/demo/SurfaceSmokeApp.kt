// LLM generated code: demonstrate live solid geometry and color updates in the desktop smoke app.
package space.kscience.visionforge.lwjgl.demo

import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Slider
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.lwjgl.LwjglSolidView
import space.kscience.visionforge.solid.*

/** Standalone window for exercising the embedded surface and live solid-scene updates. */
public fun main(): Unit = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "VisionForge LWJGL surface smoke test",
    ) {
        MaterialTheme {
            var showSolid by remember { mutableStateOf(false) }
            val scene = remember { LwjglDemoScene() }
            var position by remember { mutableStateOf(1.15f) }
            var colorIndex by remember { mutableStateOf(0) }
            var translucent by remember { mutableStateOf(false) }
            var ambientColorIndex by remember { mutableStateOf(0) }
            var pointLightEnabled by remember { mutableStateOf(true) }
            Column(Modifier.fillMaxSize()) {
                OutlinedButton(
                    onClick = { showSolid = !showSolid },
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(if (showSolid) "Show surface prototype" else "Show dynamic solid demo")
                }
                if (showSolid) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Move the sphere: ${"%.2f".format(position)}")
                        Slider(
                            value = position,
                            onValueChange = {
                                position = it
                                scene.moveSphere(it)
                            },
                            valueRange = -1.5f..1.5f,
                        )
                        OutlinedButton(onClick = { scene.toggleSphere() }) {
                            Text(if (scene.hasSphere) "Remove sphere" else "Add sphere")
                        }
                        OutlinedButton(onClick = {
                            colorIndex = (colorIndex + 1) % demoColors.size
                            scene.setBoxColor(demoColors[colorIndex])
                        }) {
                            Text("Change box color: ${demoColors[colorIndex]}")
                        }
                        OutlinedButton(onClick = {
                            translucent = !translucent
                            scene.setSphereOpacity(if (translucent) 0.35f else 1f)
                        }) {
                            Text(if (translucent) "Make sphere opaque" else "Make sphere translucent")
                        }
                        OutlinedButton(onClick = {
                            ambientColorIndex = (ambientColorIndex + 1) % ambientColors.size
                            scene.setAmbientColor(ambientColors[ambientColorIndex])
                        }) {
                            Text("Change ambient light: ${ambientColors[ambientColorIndex]}")
                        }
                        OutlinedButton(onClick = {
                            pointLightEnabled = !pointLightEnabled
                            scene.setPointLightEnabled(pointLightEnabled)
                        }) {
                            Text(if (pointLightEnabled) "Disable point light" else "Enable point light")
                        }
                    }
                    LwjglSolidView(
                        scene.solid,
                        Modifier.weight(1f).fillMaxSize(),
                    )
                } else {
                    LwjglSurface(Modifier.weight(1f).fillMaxSize())
                }
            }
        }
    }
}

private val demoColors = listOf("slateblue", "orange", "teal")
private val ambientColors = listOf("white", "gold", "deepskyblue")

// LLM generated code: create a mutable demonstration scene for exercising renderer updates.
internal class LwjglDemoScene {
    val solid = SolidGroup()
    private val box = Box(1f, 1f, 1f)
    private val sphere = Sphere(0.55f)
    private val ambient = AmbientLightSource()
    private val point = PointLightSource().apply {
        position = Float32Vector3D(-1.5f, 1.5f, 2f)
        color("gold")
        intensity = 5.0
    }

    var hasSphere: Boolean = true
        private set

    init {
        solid["box"] = box
        solid["sphere"] = sphere
        solid["ambient"] = ambient
        solid["point"] = point
        solid["line"] = PolyLine(
            listOf(
                Float32Vector3D(-1.5f, -0.8f, 0.8f),
                Float32Vector3D(0f, -0.8f, 1.2f),
                Float32Vector3D(1.5f, -0.8f, 0.8f),
            ),
        ).apply {
            thickness = 3
            color("white")
        }
        box.color("slateblue")
        sphere.color("orange")
        sphere.x = 1.15f
    }

    fun moveSphere(x: Float) {
        sphere.x = x
    }

    fun toggleSphere() {
        hasSphere = !hasSphere
        solid["sphere"] = if (hasSphere) sphere else null
    }

    fun setBoxColor(color: String) {
        box.color(color)
    }

    fun setSphereOpacity(opacity: Float) {
        sphere.opacity = opacity
    }

    fun setAmbientColor(color: String) {
        ambient.color(color)
    }

    fun setPointLightEnabled(enabled: Boolean) {
        if (enabled) {
            solid["point"] = point
        } else {
            solid["point"] = null
        }
    }
}
// LLM generated code: showcase LWJGL surface behavior, mutable rendering, and representative solid scenes.
package space.kscience.visionforge.lwjgl.demo

import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Slider
import androidx.compose.material.Text
import androidx.compose.runtime.*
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
            var selectedScene by remember { mutableStateOf(LwjglDemoSceneKind.SURFACE) }
            val scene = remember { LwjglDemoScene() }
            val examples = remember { LwjglExampleScenes() }
            var position by remember { mutableStateOf(1.15f) }
            var colorIndex by remember { mutableStateOf(0) }
            var translucent by remember { mutableStateOf(false) }
            var ambientColorIndex by remember { mutableStateOf(0) }
            var pointLightEnabled by remember { mutableStateOf(true) }
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LwjglDemoSceneKind.entries.forEach { kind ->
                        OutlinedButton(onClick = { selectedScene = kind }) {
                            Text(kind.title)
                        }
                    }
                }
                key(selectedScene) {
                    when (selectedScene) {
                        LwjglDemoSceneKind.SURFACE -> LwjglSurface(Modifier.weight(1f).fillMaxSize())
                        LwjglDemoSceneKind.DYNAMIC -> {
                            Column(Modifier.weight(1f).fillMaxSize()) {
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
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { scene.toggleSphere() }) {
                                            Text(if (scene.hasSphere) "Remove sphere" else "Add sphere")
                                        }
                                        OutlinedButton(onClick = {
                                            colorIndex = (colorIndex + 1) % demoColors.size
                                            scene.setBoxColor(demoColors[colorIndex])
                                        }) {
                                            Text("Change box color: ${demoColors[colorIndex]}")
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                }
                                LwjglSolidView(scene.solid, Modifier.weight(1f).fillMaxSize())
                            }
                        }
                        else -> LwjglSolidView(
                            examples.scene(selectedScene),
                            Modifier.weight(1f).fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

private val demoColors = listOf("slateblue", "orange", "teal")
private val ambientColors = listOf("white", "gold", "deepskyblue")

internal enum class LwjglDemoSceneKind(val title: String) {
    SURFACE("Surface"),
    DYNAMIC("Dynamic"),
    SHAPES("Shapes"),
    TRANSFORMS("Transforms"),
    CSG("CSG"),
}

internal class LwjglExampleScenes {
    private val scenes = mapOf(
        LwjglDemoSceneKind.SHAPES to SolidGroup {
            box(1.2f,1.2f,1.2f){
                x = -1.1f
                color("teal")
            }

            sphere(0.7f){
                x = 1.1f
                color("tomato")
            }

            cylinder(0.55f,1.2f){
                y = -1.5f
                color("gold")
            }

            ambientLight()
        },
        LwjglDemoSceneKind.TRANSFORMS to SolidGroup {
            solidGroup("parent") {
                x = 0.5f
                rotationY = 0.65
                box( 1f,1f,1f,"box"){
                    color("royalblue")
                    rotationZ = 1f
                    rotationY = 0.5f
                }
                sphere(0.45f, "sphere"){
                    color("orange")
                    x = 1.3f
                }
            }
            ambientLight("ambient")
            pointLight(-2f,3f,3f,"white"){
                intensity = 4.0
                color("white")
            }
        },
        LwjglDemoSceneKind.CSG to SolidGroup {

            intersect("intersection"){
                box(1.4f,1.4f,1.4f){
                    z = 0.35f
                }
                sphere(0.9f){
                    detail = 24
                }
                x = -1f
                color("mediumorchid")
            }

            union("union"){
                box(1.2f,1.2f,1.2f){
                    z = 0.35f
                }
                sphere(0.8f){
                    detail = 24
                }
                x = 1f
                color("lightgreen")
            }

            ambientLight()
        },
    )

    fun scene(kind: LwjglDemoSceneKind): Solid = scenes[kind] ?: when (kind) {
        LwjglDemoSceneKind.SURFACE, LwjglDemoSceneKind.DYNAMIC -> error("$kind is not a static example scene")
        else -> error("No scene for $kind")
    }
}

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
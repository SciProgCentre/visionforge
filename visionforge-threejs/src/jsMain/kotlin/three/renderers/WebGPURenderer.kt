@file:JsModule("three/webgpu")

package three.renderers

import org.w3c.dom.Node
import three.cameras.Camera
import three.scenes.Scene
import kotlin.js.Promise

// LLM generated code: expose WebGPURenderer lifecycle and canvas APIs required by ThreeCanvas.
public external class WebGPURenderer(parameters: WebGPURendererParams = definedExternally) {
    public val domElement: Node

    public fun init(): Promise<Unit>
    public fun setSize(width: Int, height: Int, updateStyle: Boolean = definedExternally)
    public fun setClearColor(color: Int, alpha: Number)
    public fun setAnimationLoop(callback: (Double) -> Unit)
    public fun render(scene: Scene, camera: Camera)
    public fun dispose()
}
@file:JsModule("makio-meshline")


package three.meshline

import three.materials.Material
import three.math.Color
import three.objects.Mesh

// LLM generated code: expose the Makio MeshLine facade and node material used by VisionForge.

public external class MeshLine(options: dynamic = definedExternally) : Mesh {
    public fun lines(points: dynamic, closed: dynamic = definedExternally): MeshLine
    public fun color(color: dynamic): MeshLine
    public fun lineWidth(width: Double): MeshLine
    public fun sizeAttenuation(enabled: Boolean): MeshLine
    public fun build(): MeshLine
    public fun resize(width: Int, height: Int)
    public fun dispose()
}

public external class MeshLineNodeMaterial(options: dynamic = definedExternally) : Material {
    public val isMeshLineNodeMaterial: Boolean
    public val color: MeshLineColorUniform
}

public external interface MeshLineColorUniform {
    public val value: Color
}
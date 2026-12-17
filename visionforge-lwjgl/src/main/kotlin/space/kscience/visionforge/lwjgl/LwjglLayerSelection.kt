package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.meta.useProperty
import space.kscience.visionforge.solid.*
import space.kscience.visionforge.solid.specifications.Canvas3DOptions

// LLM generated code: match Three.js layer masks and default-layer behavior in the LWJGL renderer.
internal data class LwjglLayerSelection(private val selectedChannels: Set<Int>) {
    fun includesSolid(layer: Int): Boolean = (layer and 31) in selectedChannels

    fun includesDefaultLayer(): Boolean = 0 in selectedChannels

    fun includesRenderable(instance: Solid, source: Solid): Boolean = when (source) {
        is Composite, is GeometrySolid -> includesSolid(instance.layer)
        is PolyLine, is LightSource -> includesDefaultLayer()
        else -> false
    }

    companion object {
        val DEFAULT: LwjglLayerSelection = LwjglLayerSelection(setOf(0))

        fun from(selectedLayers: Iterable<Number>): LwjglLayerSelection = LwjglLayerSelection(
            selectedLayers.mapNotNull { layer ->
                val value = layer.toDouble()
                if (value.isFinite() && value in 0.0..31.0 && value % 1.0 == 0.0) value.toInt() else null
            }.toSet(),
        )
    }
}

internal fun Canvas3DOptions.observeLayers(owner: Any, callback: (LwjglLayerSelection) -> Unit) {
    useProperty(Canvas3DOptions::layers, owner) { selectedLayers ->
        callback(LwjglLayerSelection.from(selectedLayers))
    }
}
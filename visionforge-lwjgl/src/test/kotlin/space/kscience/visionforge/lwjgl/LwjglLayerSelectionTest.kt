package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.names.Name
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.solid.*
import space.kscience.visionforge.solid.specifications.Canvas3DOptions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// LLM generated code: verify selected solid layers, default-layer renderables, references, and live option updates.
class LwjglLayerSelectionTest {
    @Test
    fun selectsInheritedAndOverriddenSolidLayersWithoutPruningGroups() {
        val inherited = Box(1f, 1f, 1f)
        val overridden = Box(1f, 1f, 1f).apply { layer = 5 }
        val group = SolidGroup().apply {
            layer = 4
            this["inherited"] = inherited
            this["overridden"] = overridden
        }

        assertTrue(LwjglLayerSelection.from(listOf(4)).includesRenderable(inherited, inherited))
        assertFalse(LwjglLayerSelection.from(listOf(5)).includesRenderable(inherited, inherited))
        assertTrue(LwjglLayerSelection.from(listOf(5)).includesRenderable(overridden, overridden))
        assertFalse(LwjglLayerSelection.from(listOf(4)).includesRenderable(overridden, overridden))
    }

    @Test
    fun matchesThreeJsLayerMaskAndKeepsLinesAndLightsOnLayerZero() {
        val line = PolyLine(listOf(Float32Vector3D(0f, 0f, 0f), Float32Vector3D(1f, 0f, 0f))).apply { layer = 7 }
        val pointLight = SolidGroup().apply { pointLight(0f, 0f, 0f, name = "point") }.visions.values.single()
        val ambientLight = AmbientLightSource().apply { layer = 7 }
        val layerZero = LwjglLayerSelection.from(listOf(0))
        val layerSeven = LwjglLayerSelection.from(listOf(7))

        assertTrue(layerZero.includesRenderable(line, line))
        assertFalse(layerSeven.includesRenderable(line, line))
        assertTrue(layerZero.includesRenderable(pointLight, pointLight.renderSource()))
        assertTrue(layerZero.includesRenderable(ambientLight, ambientLight))
        assertFalse(layerSeven.includesRenderable(pointLight, pointLight.renderSource()))
        assertEquals(1, pointLight.collectPointLights(layerSelection = layerZero).size)
        assertTrue(pointLight.collectPointLights(layerSelection = layerSeven).isEmpty())
        assertEquals(1, ambientLight.collectAmbientLights(layerSelection = layerZero).size)
        assertTrue(ambientLight.collectAmbientLights(layerSelection = layerSeven).isEmpty())
        assertTrue(LwjglLayerSelection.from(listOf(3)).includesSolid(35))
        assertTrue(LwjglLayerSelection.from(listOf(31)).includesSolid(-1))
        assertFalse(LwjglLayerSelection.from(listOf(32)).includesSolid(32))
    }

    @Test
    fun appliesLayersToReferencedSolidsAndTheirOverrides() {
        val prototype = Box(1f, 1f, 1f).apply { layer = 2 }
        val scene = SolidGroup().apply { prototypes { set("model", prototype) } }
        val reference = scene.ref(Name.parse("model"), "instance")
        val source = reference.renderSource()

        assertTrue(LwjglLayerSelection.from(listOf(2)).includesRenderable(reference, source))
        reference.layer = 6
        assertFalse(LwjglLayerSelection.from(listOf(2)).includesRenderable(reference, source))
        assertTrue(LwjglLayerSelection.from(listOf(6)).includesRenderable(reference, source))
    }

    @Test
    fun layerOptionChangesAreObservedAsNewSelections() {
        val options = Canvas3DOptions { layers = listOf(1) }
        val observed = mutableListOf<LwjglLayerSelection>()
        options.observeLayers(Any(), observed::add)

        options.layers = listOf(2)

        assertEquals(listOf(LwjglLayerSelection.from(listOf(1)), LwjglLayerSelection.from(listOf(2))), observed)
    }
}
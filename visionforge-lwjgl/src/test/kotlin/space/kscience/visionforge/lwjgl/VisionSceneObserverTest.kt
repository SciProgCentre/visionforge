package space.kscience.visionforge.lwjgl

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import space.kscience.dataforge.meta.asValue
import space.kscience.dataforge.names.Name
import space.kscience.visionforge.solid.*
import kotlin.test.Test
import kotlin.test.assertEquals

// LLM generated code: verify recursive Vision scene observation, child subscription reconciliation, and cancellation.
class VisionSceneObserverTest {
    // LLM generated code: verify material-color and other property events both trigger scene invalidation.
    @Test
    fun materialColorChangesTriggerSceneInvalidation() = runBlocking {
        val solid = SolidGroup()
        var refreshes = 0
        val observer = VisionSceneObserver(solid, this) { refreshes++ }

        solid.properties.setValue(SolidMaterial.MATERIAL_COLOR_KEY, "red".asValue())
        yield()
        assertEquals(1, refreshes)
        solid.properties.setValue(Name.of("visible"), false.asValue())
        yield()

        assertEquals(2, refreshes)
        observer.close()
    }

    @Test
    fun observesPropertiesAndStopsAfterClose() = runBlocking {
        val solid = SolidGroup()
        var changes = 0
        val observer = VisionSceneObserver(solid, this) { changes++ }

        solid.properties.setValue(Name.of("visible"), false.asValue())
        yield()
        assertEquals(1, changes)

        observer.close()
        solid.properties.setValue(Name.of("visible"), true.asValue())
        yield()
        assertEquals(1, changes)
    }

    @Test
    fun observesAddedChildrenAndStopsObservingRemovedChildren() = runBlocking {
        val solid = SolidGroup()
        var changes = 0
        val observer = VisionSceneObserver(solid, this) { changes++ }
        val child = SolidGroup()
        val nestedChild = SolidGroup()
        child["nested"] = nestedChild

        solid["child"] = child
        yield()
        assertEquals(1, changes)

        child.properties.setValue(Name.of("visible"), false.asValue())
        yield()
        assertEquals(2, changes)

        nestedChild.properties.setValue(Name.of("visible"), false.asValue())
        yield()
        assertEquals(3, changes)

        solid["child"] = null
        yield()
        assertEquals(4, changes)
        nestedChild.properties.setValue(Name.of("visible"), true.asValue())
        yield()
        assertEquals(4, changes)

        observer.close()
    }

    @Test
    fun observesReferencePrototypeAndInstanceOverrides() = runBlocking {
        val prototype = Box(1f, 1f, 1f)
        val scene = SolidGroup().apply {
            prototypes { set("model", prototype) }
        }
        val reference = scene.ref(Name.parse("model"), "instance")
        var changes = 0
        val observer = VisionSceneObserver(scene, this) { changes++ }

        prototype.x = 1f
        yield()
        assertEquals(1, changes)

        reference.x = 2f
        yield()
        assertEquals(2, changes)

        observer.close()
    }
}
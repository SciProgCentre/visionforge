package space.kscience.visionforge.lwjgl.demo

import space.kscience.visionforge.solid.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

// LLM generated code: verify the mutable demo and example scene composition.
class LwjglDemoSceneTest {
    @Test
    fun controlsMutateTheStableSceneAndChildren() {
        val scene = LwjglDemoScene()
        val root = scene.solid
        val sphere = root["sphere"] ?: error("Expected demo sphere")
        assertSame(sphere, root["sphere"])
        assertEquals(1.15f, (sphere as Sphere).x.toFloat())

        scene.moveSphere(-0.5f)
        assertEquals(-0.5f, sphere.x.toFloat())

        scene.setBoxColor("teal")
        assertEquals("teal", scene.solid["box"]?.color?.string)

        scene.toggleSphere()
        assertNull(root["sphere"])
        assertEquals(false, scene.hasSphere)

        scene.toggleSphere()
        assertSame(sphere, root["sphere"])
        assertEquals(true, scene.hasSphere)
    }

    @Test
    fun examplesUseSupportedShapesTransformsAndCompositeSolids() {
        val examples = LwjglExampleScenes()
        val shapes = examples.scene(LwjglDemoSceneKind.SHAPES) as SolidGroup
        assertEquals(setOf("box", "sphere", "cylinder", "ambient"), shapes.visions.keys.map { it.body }.toSet())
        assertEquals(-1.1f, (shapes["box"] as Box).x.toFloat())

        val transforms = examples.scene(LwjglDemoSceneKind.TRANSFORMS) as SolidGroup
        val parent = transforms["parent"] as SolidGroup
        assertEquals(2, parent.visions.size)

        val csg = examples.scene(LwjglDemoSceneKind.CSG) as SolidGroup
        assertEquals(2, csg.visions.values.filterIsInstance<Composite>().size)
    }
}
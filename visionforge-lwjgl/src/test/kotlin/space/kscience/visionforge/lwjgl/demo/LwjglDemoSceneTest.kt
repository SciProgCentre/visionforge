package space.kscience.visionforge.lwjgl.demo

import space.kscience.visionforge.solid.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

// LLM generated code: verify demo controls mutate a stable solid scene and its children.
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
}
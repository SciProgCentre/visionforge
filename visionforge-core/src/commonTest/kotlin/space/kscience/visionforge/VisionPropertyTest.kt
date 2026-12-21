package space.kscience.visionforge

import app.cash.turbine.test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import space.kscience.dataforge.context.Context
import space.kscience.dataforge.context.request
import space.kscience.dataforge.meta.*
import space.kscience.dataforge.names.Name
import space.kscience.dataforge.names.NameToken
import space.kscience.dataforge.names.parseAsName
import space.kscience.dataforge.names.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds


private class TestScheme : Scheme() {
    var ddd by int()

    companion object : SchemeSpec<TestScheme>(::TestScheme)
}

internal class VisionPropertyTest {
    companion object {
        private val visionManager = Context {
            plugin(VisionManager)
        }.request(VisionManager)
    }

    @Test
    fun testPropertyWrite() {
        val vision = SimpleVisionGroup()
        vision.properties["fff"] = 2
        vision.properties["fff.ddd"] = false

        assertEquals(2, vision.readProperty("fff")?.int)
        assertEquals(false, vision.readProperty("fff.ddd")?.boolean)
    }

    @Test
    fun testPropertyEdit() {
        val vision = SimpleVisionGroup()
        vision.mutableProperty("fff.ddd".parseAsName()).apply {
            value = 2.asValue()
        }
        assertEquals(2, vision.readProperty("fff.ddd")?.int)
        assertEquals(true, vision.readProperty("fff.ddd")?.boolean)
    }

    @Test
    fun testPropertyUpdate() {
        val vision = SimpleVisionGroup()
        vision.mutableProperty(Name.of("fff")).updateWith(TestScheme) {
            ddd = 2
        }
        assertEquals(2, vision.readProperty("fff.ddd")?.int)
    }

    @Test
    fun testStyleProperty() {
        var child: Vision? = null
        val vision = SimpleVisionGroup().apply {
            updateStyle("testStyle") {
                "test" put 22
            }
            useStyle("testStyle")
            child = group("child") {
                useStyle("testStyle")
            }
        }
        assertEquals(22, vision.readProperty("test")?.int)
        assertEquals(22, child?.readProperty("test")?.int)
    }

    @Test
    fun testChildrenPropertyPropagation() = runTest(timeout = 200.milliseconds) {
        val group = VisionGroup(visionManager) {
            properties {
                "test" put 11
            }
            group("child") {
                properties {
                    "test" put 22
                }
            }
        }

        val child = group.getVision(NameToken("child")) as MutableVision

        val deferred: CompletableDeferred<Value?> = CompletableDeferred()

        var callCounter = 0

        val subscription = child.useProperty("test", inherited = true) {
            deferred.complete(it?.value)
            callCounter++
        }

        assertEquals(22, deferred.await()?.int)
        assertEquals(1, callCounter)

        child.properties.remove("test")

        assertEquals(11, child.readProperty("test", inherited = true).int)
//        assertEquals(11, deferred.await()?.int)
//        assertEquals(2, callCounter)
        subscription.cancel()
    }

    @Test
    fun testParentStyleChangePropagation() = runTest(timeout = 1.seconds) {
        val group = SimpleVisionGroup().apply {
            updateStyle("testStyle") {
                "test" put 22
            }
            group("child") {
                useStyle("testStyle")
                group("child") {
                    useStyle("testStyle")
                }
            }
        }

        val child = group.getVision(NameToken("child")) as VisionGroup<*>
        val grandchild = child.getVision(NameToken("child"))!!

        assertEquals(22, child.readProperty("test").int)

        launch {
            child.flowProperty("test").test {
                assertEquals(22, awaitItem().int)
                assertEquals(33, awaitItem().int)
                assertEquals(null, awaitItem().int)
                assertEquals(null, awaitItem().int)
                cancel()
            }
        }

        launch {
            grandchild.flowProperty("test").test {
                assertEquals(22, awaitItem().int)
                assertEquals(33, awaitItem().int)
                assertEquals(null, awaitItem().int)
                assertEquals(null, awaitItem().int)
                cancel()
            }
        }

        @OptIn(ExperimentalCoroutinesApi::class)
        advanceUntilIdle()

        group.updateStyle("testStyle") {
            "test" put 33
        }

        assertEquals(33, child.readProperty("test").int)


        group.properties.remove(Vision.STYLESHEET_KEY + "testStyle")

        assertEquals(null, child.readProperty("test").int)

    }

}
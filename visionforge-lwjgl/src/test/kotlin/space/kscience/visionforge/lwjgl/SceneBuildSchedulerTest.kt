package space.kscience.visionforge.lwjgl

import kotlinx.coroutines.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

// LLM generated code: verify latest-build delivery and cancellation when the canvas is disposed.
class SceneBuildSchedulerTest {
    @Test
    fun ignoresStaleBuildsWhenRequestsOverlap() = runBlocking {
        val oldStarted = CompletableDeferred<Unit>()
        val releaseOld = CompletableDeferred<Unit>()
        val results = mutableListOf<Int>()
        val scheduler = SceneBuildScheduler<Int, Int>(
            scope = this,
            build = { request ->
                if (request == 1) {
                    oldStarted.complete(Unit)
                    withContext(NonCancellable) { releaseOld.await() }
                }
                request * 2
            },
            onResult = { _, result -> results.add(result) },
            onFailure = { _, error -> throw error },
        )

        scheduler.submit(1)
        oldStarted.await()
        scheduler.submit(2)
        withTimeout(2_000) {
            while (results.isEmpty()) delay(1)
        }
        releaseOld.complete(Unit)
        delay(10)

        assertEquals(listOf(4), results)
        scheduler.close()
    }

    @Test
    fun closeSuppressesPendingResults() = runBlocking {
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        var delivered = false
        val scheduler = SceneBuildScheduler<Unit, Int>(
            scope = this,
            build = {
                started.complete(Unit)
                withContext(NonCancellable) { release.await() }
                1
            },
            onResult = { _, _ -> delivered = true },
            onFailure = { _, error -> throw error },
        )

        scheduler.submit(Unit)
        started.await()
        scheduler.close()
        release.complete(Unit)
        delay(10)

        assertFalse(delivered)
        assertFalse(scheduler.isCurrent(1))
    }

    // LLM generated code: verify a current failed build reports completion so the loading indicator can stop.
    @Test
    fun currentBuildFailureCompletesUpdate() = runBlocking {
        var updating = true
        var failure: Throwable? = null
        val scheduler = SceneBuildScheduler<Unit, Int>(
            scope = this,
            build = { throw IllegalStateException("scene build failed") },
            onResult = { _, _ -> updating = false },
            onFailure = { _, exception ->
                failure = exception
                updating = false
            },
        )

        scheduler.submit(Unit)
        withTimeout(2_000) {
            while (failure == null) delay(1)
        }

        assertEquals("scene build failed", failure?.message)
        assertFalse(updating)
        scheduler.close()
    }
}
package space.kscience.visionforge.lwjgl

import kotlinx.coroutines.*

// LLM generated code: retain only the latest asynchronous scene build and suppress stale results.
internal class SceneBuildScheduler<Input, Output>(
    scope: CoroutineScope,
    private val build: suspend (Input) -> Output,
    private val onResult: (Long, Output) -> Unit,
    private val onFailure: (Long, Throwable) -> Unit,
) : AutoCloseable {
    private val lock = Any()
    private val workerJob = SupervisorJob(scope.coroutineContext[Job])
    private val workerScope = CoroutineScope(scope.coroutineContext + workerJob)
    private var revision = 0L
    private var activeJob: Job? = null
    private var closed = false

    val isBuilding: Boolean
        get() = synchronized(lock) { activeJob?.isActive == true }

    fun submit(input: Input): Long = synchronized(lock) {
        check(!closed) { "Scene build scheduler is closed" }
        val requestRevision = ++revision
        activeJob?.cancel()
        activeJob = workerScope.launch(start = CoroutineStart.LAZY) {
            try {
                val result = build(input)
                coroutineContext.ensureActive()
                synchronized(lock) {
                    if (!closed && requestRevision == revision) onResult(requestRevision, result)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                synchronized(lock) {
                    if (!closed && requestRevision == revision) onFailure(requestRevision, exception)
                }
            } finally {
                synchronized(lock) {
                    if (requestRevision == revision) activeJob = null
                }
            }
        }.also(Job::start)
        requestRevision
    }

    fun isCurrent(requestRevision: Long): Boolean = synchronized(lock) {
        !closed && requestRevision == revision
    }

    override fun close() {
        synchronized(lock) {
            if (closed) return
            closed = true
            revision++
            activeJob?.cancel()
            workerJob.cancel()
        }
    }
}
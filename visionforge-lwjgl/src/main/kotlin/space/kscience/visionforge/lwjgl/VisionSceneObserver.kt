package space.kscience.visionforge.lwjgl

import kotlinx.coroutines.*
import space.kscience.visionforge.Vision
import space.kscience.visionforge.VisionChangedEvent
import space.kscience.visionforge.VisionGroup
import space.kscience.visionforge.VisionGroupCompositionChangedEvent
import space.kscience.visionforge.solid.Solid
import space.kscience.visionforge.solid.SolidReference

// LLM generated code: observe a mutable Vision tree and reconcile subscriptions after group changes.
internal class VisionSceneObserver(
    root: Vision,
    scope: CoroutineScope,
    private val onChange: () -> Unit,
) : AutoCloseable {
    private val lock = Any()
    private val observerJob = SupervisorJob(scope.coroutineContext[Job])
    private val observerScope = CoroutineScope(scope.coroutineContext + observerJob)
    private val observed = mutableMapOf<Vision, Job>()

    init {
        reconcile(root)
    }

    private fun reconcile(root: Vision) {
        val reachable = mutableSetOf<Vision>()
        val visited = mutableSetOf<Vision>()

        fun collect(vision: Vision) {
            if (!visited.add(vision)) return
            if (vision is SolidReference) {
                reachable.add(vision)
                try {
                    collect(vision.prototype)
                } catch (_: Exception) {
                    // An unresolved reference remains observed so model changes can still invalidate the scene.
                }
                return
            }
            if (vision is Solid) {
                val source = try {
                    vision.renderSource()
                } catch (_: Exception) {
                    null
                }
                if (source != null && source !== vision) {
                    collect(source)
                    return
                }
            }
            reachable.add(vision)
            (vision as? VisionGroup<*>)?.visions?.values?.forEach(::collect)
        }

        collect(root)
        synchronized(lock) {
            (observed.keys - reachable).forEach { vision ->
                observed.remove(vision)?.cancel()
            }
            (reachable - observed.keys).forEach { vision ->
                observed[vision] = observerScope.launch(start = CoroutineStart.UNDISPATCHED) {
                    vision.eventFlow.collect { event ->
                        if (event is VisionChangedEvent) {
                            onChange()
                            if (event is VisionGroupCompositionChangedEvent) reconcile(root)
                        }
                    }
                }
            }
        }
    }

    override fun close() {
        synchronized(lock) {
            observed.clear()
            observerJob.cancel()
        }
    }
}
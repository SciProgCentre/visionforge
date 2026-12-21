package space.kscience.plotly.models

// LLM generated code: Funnel and FunnelArea trace models with KDocs for Plotly 4

import space.kscience.dataforge.meta.number
import space.kscience.plotly.Plot

/**
 * Funnel trace for visualizing stage-by-stage conversion pipelines and processes.
 */
public class Funnel : Trace() {
    init {
        type = TraceType.funnel
        orientation = Orientation.h
    }

    public companion object : Factory<Funnel> {
        override fun build(): Funnel = Funnel()
    }
}

/**
 * Adds a [Funnel] trace to the plot.
 */
public inline fun Plot.funnel(block: Funnel.() -> Unit): Funnel {
    val trace = Funnel().apply(block)
    traces(trace)
    return trace
}

/**
 * FunnelArea trace for visualizing conversion pipelines as area proportions.
 */
public class FunnelArea : Trace() {
    init {
        type = TraceType.funnelarea
    }

    /**
     * Sets the label difference step.
     */
    public var dlabel: Number? by number()

    /**
     * Sets the ratio between the height and the width of the funnel area.
     */
    public var aspectratio: Number? by number()

    /**
     * Sets the ratio between bottom and top base widths.
     */
    public var baseratio: Number? by number()

    public companion object : Factory<FunnelArea> {
        override fun build(): FunnelArea = FunnelArea()
    }
}

/**
 * Adds a [FunnelArea] trace to the plot.
 */
public inline fun Plot.funnelArea(block: FunnelArea.() -> Unit): FunnelArea {
    val trace = FunnelArea().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [FunnelArea] trace to the plot (lowercase alias).
 */
public inline fun Plot.funnelarea(block: FunnelArea.() -> Unit): FunnelArea = funnelArea(block)

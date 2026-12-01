package space.kscience.plotly.models

// LLM generated code: Waterfall trace model with KDocs for Plotly 4

import space.kscience.dataforge.meta.Value
import space.kscience.dataforge.meta.asValue
import space.kscience.plotly.Plot
import space.kscience.plotly.listOfValues

/**
 * Waterfall trace for visualizing cumulative positive and negative contributions to a total.
 */
public class Waterfall : Trace() {
    init {
        type = TraceType.waterfall
        orientation = Orientation.v
    }

    /**
     * Array of measure types for each bar ('relative', 'total', 'absolute').
     * 'relative' adds or subtracts from the running total, 'total' resets/displays the subtotal.
     */
    public var measure: List<Value> by listOfValues()

    /**
     * Sets measure types from an iterable of values.
     */
    public fun measure(array: Iterable<Any>) {
        measure = array.map { Value.of(it) }
    }

    /**
     * Sets measure types from a vararg array of strings.
     */
    public fun measure(vararg measures: String) {
        measure = measures.map { it.asValue() }
    }

    public companion object : Factory<Waterfall> {
        override fun build(): Waterfall = Waterfall()
    }
}

/**
 * Adds a [Waterfall] trace to the plot.
 */
public inline fun Plot.waterfall(block: Waterfall.() -> Unit): Waterfall {
    val trace = Waterfall().apply(block)
    traces(trace)
    return trace
}

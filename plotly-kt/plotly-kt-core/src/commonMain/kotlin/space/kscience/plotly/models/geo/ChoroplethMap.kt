package space.kscience.plotly.models.geo

// LLM generated code: ChoroplethMap trace scheme with KDocs for Plotly 4

import space.kscience.plotly.Plot
import space.kscience.plotly.models.TraceType

/**
 * ChoroplethMap trace for geographic boundary / regional polygon maps plotted over MapLibre tiles.
 */
public class ChoroplethMap : GeoTrace() {
    init {
        type = TraceType.choroplethmap
    }

    public companion object
}

/**
 * Adds a [ChoroplethMap] trace to the plot.
 */
public inline fun Plot.choroplethMap(block: ChoroplethMap.() -> Unit): ChoroplethMap {
    val trace = ChoroplethMap().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [ChoroplethMap] trace to the plot (lowercase alias).
 */
public inline fun Plot.choroplethmap(block: ChoroplethMap.() -> Unit): ChoroplethMap = choroplethMap(block)

package space.kscience.plotly.models.geo

// LLM generated code: ScatterMap trace scheme with KDocs for Plotly 4

import space.kscience.plotly.Plot
import space.kscience.plotly.models.TraceType
import space.kscience.plotly.models.TraceValues

/**
 * ScatterMap trace for geographic scatter points, bubbles, and lines plotted over MapLibre tiles.
 */
public class ScatterMap : GeoTrace() {
    init {
        type = TraceType.scattermap
    }

    /**
     * Identification keys for data points.
     */
    public val ids: TraceValues by axis

    /**
     * Latitude coordinates of the points (in degrees).
     */
    public val lat: TraceValues by axis

    /**
     * Longitude coordinates of the points (in degrees).
     */
    public val lon: TraceValues by axis

    public companion object
}

/**
 * Adds a [ScatterMap] trace to the plot.
 */
public inline fun Plot.scatterMap(block: ScatterMap.() -> Unit): ScatterMap {
    val trace = ScatterMap().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [ScatterMap] trace to the plot (lowercase alias).
 */
public inline fun Plot.scattermap(block: ScatterMap.() -> Unit): ScatterMap = scatterMap(block)

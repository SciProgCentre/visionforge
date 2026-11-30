package space.kscience.plotly.models.geo

// LLM generated code: DensityMap trace scheme with KDocs for Plotly 4

import space.kscience.dataforge.meta.string
import space.kscience.plotly.Plot
import space.kscience.plotly.models.TraceType
import space.kscience.plotly.models.TraceValues

/**
 * DensityMap trace for MapLibre-based kernel density heatmaps on geographic tile maps.
 */
public class DensityMap : GeoTrace() {
    init {
        type = TraceType.densitymap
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

    /**
     * Sets the radius of influence of each point (in pixels).
     */
    public val radius: TraceValues by axis

    /**
     * Sets the map layer on which this trace is displayed, e.g. "below".
     */
    public var below: String? by string()

    public companion object
}

/**
 * Adds a [DensityMap] trace to the plot.
 */
public inline fun Plot.densityMap(block: DensityMap.() -> Unit): DensityMap {
    val trace = DensityMap().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [DensityMap] trace to the plot (lowercase alias).
 */
public inline fun Plot.densitymap(block: DensityMap.() -> Unit): DensityMap = densityMap(block)

@Deprecated("Use DensityMap instead in Plotly 4", ReplaceWith("DensityMap", "space.kscience.plotly.models.geo.DensityMap"))
public class DensityMapBox : GeoTrace() {
    init {
        type = TraceType.densitymapbox
    }

    public val ids: TraceValues by axis
    public val lat: TraceValues by axis
    public val lon: TraceValues by axis
    public val radius: TraceValues by axis
    public var below: String? by string()

    public companion object
}

@Deprecated("Use densitymap instead in Plotly 4", ReplaceWith("densitymap(block)"))
public inline fun Plot.densitymapbox(block: DensityMapBox.() -> Unit): DensityMapBox {
    val trace = DensityMapBox().apply(block)
    traces(trace)
    return trace
}

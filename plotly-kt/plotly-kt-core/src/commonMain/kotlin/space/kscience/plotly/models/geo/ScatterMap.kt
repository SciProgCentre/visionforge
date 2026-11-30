package space.kscience.plotly.models.geo

// LLM generated code: ScatterMap trace scheme for Plotly 4

import space.kscience.plotly.Plot
import space.kscience.plotly.models.TraceType
import space.kscience.plotly.models.TraceValues

public class ScatterMap : GeoTrace() {
    init {
        type = TraceType.scattermap
    }

    public val ids: TraceValues by axis
    public val lat: TraceValues by axis
    public val lon: TraceValues by axis

    public companion object
}

public inline fun Plot.scattermap(block: ScatterMap.() -> Unit): ScatterMap {
    val trace = ScatterMap().apply(block)
    traces(trace)
    return trace
}

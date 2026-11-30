package space.kscience.plotly.models.geo

// LLM generated code: ChoroplethMap trace scheme for Plotly 4

import space.kscience.plotly.Plot
import space.kscience.plotly.models.TraceType

public class ChoroplethMap : GeoTrace() {
    init {
        type = TraceType.choroplethmap
    }

    public companion object
}

public inline fun Plot.choroplethmap(block: ChoroplethMap.() -> Unit): ChoroplethMap {
    val trace = ChoroplethMap().apply(block)
    traces(trace)
    return trace
}

package space.kscience.plotly.models.geo

import space.kscience.plotly.Plot
import space.kscience.plotly.models.TraceType

@Deprecated("Use ChoroplethMap instead in Plotly 4", ReplaceWith("ChoroplethMap", "space.kscience.plotly.models.geo.ChoroplethMap"))
public class ChoroplethMapBox : GeoTrace() {
    init {
        type = TraceType.choroplethmapbox
    }

    public companion object
}

@Deprecated("Use choroplethmap instead in Plotly 4", ReplaceWith("choroplethmap(block)"))
public inline fun Plot.choroplethMapBox(block: ChoroplethMapBox.() -> Unit): ChoroplethMapBox {
    val trace = ChoroplethMapBox().apply(block)
    traces(trace)
    return trace
}
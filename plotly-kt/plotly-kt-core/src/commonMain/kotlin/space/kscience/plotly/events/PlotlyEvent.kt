package space.kscience.plotly.events

import kotlinx.serialization.json.JsonElement
import space.kscience.dataforge.meta.Value

public enum class PlotlyEventListenerType(public val eventType: String){
    CLICK("plotly_click"),
    HOVER("plotly_hover"),
    UNHOVER("plotly_unhover"),
    SELECTING("plotly_selecting"),
    SELECTED("plotly_selected"),
    RELAYOUT("plotly_relayout"),
    RESTYLE("plotly_restyle"),
    DOUBLECLICK("plotly_doubleclick"),
    ANIMATING_FRAME("plotly_animatingframe"),
    LEGEND_CLICK("plotly_legendclick"),
    LEGEND_DOUBLE_CLICK("plotly_legenddoubleclick"),
}

public data class PlotlyEventPoint(
    public val curveNumber: Int,
    public val data: JsonElement,
    public val pointNumber: Int? = null,
    public val pointIndex: Int? = null,
    public val x: Value? = null,
    public val y: Value? = null,
    public val z: Value? = null,
    public val lat: Value? = null,
    public val lon: Value? = null,
)


public data class PlotlyEvent(public val points: List<PlotlyEventPoint>)



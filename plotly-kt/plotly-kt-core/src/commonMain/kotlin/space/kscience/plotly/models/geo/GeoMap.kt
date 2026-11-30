package space.kscience.plotly.models.geo

// LLM generated code: MapLibre GeoMap layout scheme for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.plotly.Plot
import space.kscience.plotly.models.Layout

/**
 * MapLibre-based map layout configuration for Plotly 4.
 */
public class GeoMap : Scheme() {
    /**
     * Sets the bearing angle of the map in degrees counter-clockwise from North (map.bearing).
     */
    public var bearing: Number by number(0)

    /**
     * Sets the pitch angle of the map (in degrees, where "0" means perpendicular to the surface of the map) (map.pitch).
     */
    public var pitch: Number by number(0)

    public var center: MapCoordinates by scheme(MapCoordinates)

    /**
     * Defines the map style. Built-in styles include "open-street-map", "carto-positron",
     * "carto-darkmatter", "white-bg", etc.
     */
    public var style: Value? by value()

    /**
     * Sets the zoom level of the map (map.zoom).
     */
    public var zoom: Number by number(1.0)

    public companion object : SchemeSpec<GeoMap>(::GeoMap)
}

public fun GeoMap.useOpenStreetMap() {
    style = "open-street-map".asValue()
}

public fun GeoMap.center(block: MapCoordinates.() -> Unit) {
    center.apply(block)
}

public var Layout.map: GeoMap
    get() = GeoMap.write(meta.getOrCreate("map"))
    set(value) {
        meta["map"] = value.meta
    }

public fun Layout.map(block: GeoMap.() -> Unit) {
    map.apply(block)
}

public fun Plot.map(block: GeoMap.() -> Unit) {
    layout.map(block)
}

public fun Plot.openStreetMap(block: GeoMap.() -> Unit) {
    layout.map {
        useOpenStreetMap()
        block()
    }
}

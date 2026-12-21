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

/**
 * Sets the default OpenStreetMap tile style for the map layout.
 */
public fun GeoMap.useOpenStreetMap() {
    style = "open-street-map".asValue()
}

/**
 * Configures this map to use the built-in Carto Positron style.
 *
 * The Carto Positron style is a light, neutral basemap suitable for displaying
 * data overlays with minimal visual distraction. This function sets the map
 * style identifier to `"carto-positron"`.
 */
public fun GeoMap.useCartoPositronMap() {
    style = "carto-positron".asValue()
}

/**
 * Configures this [GeoMap] to use the Carto Dark Matter basemap style.
 *
 * Sets the map style to the built-in Plotly MapLibre style identifier `carto-darkmatter`,
 * providing a dark-themed background suitable for high-contrast geographic visualizations.
 */
public fun GeoMap.useCartoDarkMatterMap() {
    style = "carto-darkmatter".asValue()
}

/**
 * Configures map center coordinates (latitude and longitude).
 */
public fun GeoMap.center(block: MapCoordinates.() -> Unit) {
    center.apply(block)
}

/**
 * Accesses or configures the primary MapLibre map layout.
 */
public var Layout.map: GeoMap
    get() = GeoMap.write(meta.getOrCreate("map"))
    set(value) {
        meta["map"] = value.meta
    }

/**
 * Configures the primary MapLibre map layout.
 */
public fun Layout.map(block: GeoMap.() -> Unit) {
    map.apply(block)
}

/**
 * Secondary or numbered map subplot. [index] must be 2 or more.
 */
public fun Layout.map(index: Int, block: GeoMap.() -> Unit) {
    require(index >= 2) { "Secondary map index must be 2 or more" }
    val mapSpec = GeoMap.write(meta.getOrCreate("map$index"))
    mapSpec.apply(block)
}

/**
 * Configures map layout on a [Plot].
 */
public fun Plot.map(block: GeoMap.() -> Unit) {
    layout.map(block)
}

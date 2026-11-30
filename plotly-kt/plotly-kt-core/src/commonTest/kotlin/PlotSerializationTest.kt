package space.kscience.plotly

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonObject
import space.kscience.dataforge.meta.ListValue
import space.kscience.dataforge.meta.ObservableMutableMeta
import space.kscience.plotly.models.*
import space.kscience.plotly.models.geo.*
import space.kscience.plotly.models.polar.barpolar
import space.kscience.plotly.models.polar.polar
import space.kscience.plotly.models.polar.scatterpolar
import space.kscience.plotly.models.smith.scattersmith
import space.kscience.plotly.models.smith.smith
import space.kscience.plotly.models.ternary.scatterternary
import space.kscience.plotly.models.ternary.ternary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue


class PlotSerializationTest {
    @Test
    fun deserialization() {
        val meta = ObservableMutableMeta {
            "data" put {
                "x" put ListValue(1, 2, 3)
                "y" put ListValue(5, 6, 7)
                "type" put "scatter"
            }
        }

        val plot = Plot(meta)
        assertEquals(1, plot.data.size)
        assertEquals(TraceType.scatter, plot.data[0].type)
        assertEquals(1.0, plot.data[0].x.doubles[0])
    }

    @Test
    fun shapeSerialization() {
        val plot = Plotly.plot {
            shape {
                type = ShapeType.rect
            }
        }

        val json = plot.toJson()
        println(json.toString())
        val shapes = json["layout"]?.jsonObject?.get("shapes")
        assertTrue { shapes is JsonArray }
    }

    // LLM generated code: tests for Plotly 4 GeoMap, ScatterMap, ChoroplethMap, and legacy Mapbox serialization
    @Test
    fun geoMapSerialization() {
        val plot = Plotly.plot {
            scatterMap {
                lat(45.5, 46.0)
                lon(-73.5, -74.0)
            }
            choroplethMap {
                locations("CAN", "USA")
                z(10.0, 20.0)
            }
            layout {
                map {
                    useOpenStreetMap()
                    center {
                        lat = 45.75
                        lon = -73.75
                    }
                    zoom = 5
                }
            }
        }

        val json = plot.toJson()
        val data = json["data"]
        assertTrue(data is JsonArray)
        assertEquals(2, data.size)
        assertEquals("scattermap", data[0].jsonObject["type"]?.toString()?.trim('"'))
        assertEquals("choroplethmap", data[1].jsonObject["type"]?.toString()?.trim('"'))

        val map = json["layout"]?.jsonObject?.get("map")?.jsonObject
        assertEquals("open-street-map", map?.get("style")?.toString()?.trim('"'))
        assertEquals(5, map?.get("zoom")?.toString()?.toIntOrNull())
    }

    @Suppress("DEPRECATION")
    @Test
    fun legacyMapboxSerialization() {
        val plot = Plotly.plot {
            scattermapbox {
                lat(45.5)
                lon(-73.5)
            }
            layout {
                mapbox {
                    useOpenStreetMap()
                }
            }
        }

        val json = plot.toJson()
        val data = json["data"]
        assertTrue(data is JsonArray)
        assertEquals("scattermapbox", data[0].jsonObject["type"]?.toString()?.trim('"'))
        val mapbox = json["layout"]?.jsonObject?.get("mapbox")?.jsonObject
        assertEquals("open-street-map", mapbox?.get("style")?.toString()?.trim('"'))
    }

    // LLM generated code: serialization tests for Priority 1 models (DensityMap, Sankey, Hierarchical, Indicator, Waterfall, Funnel, and Layout controls)
    @Test
    fun priority1ModelsSerialization() {
        val plot = Plotly.plot {
            densityMap {
                lat(10.0, 20.0)
                lon(30.0, 40.0)
                z(1.0, 2.0)
                radius(15)
            }
            sankey {
                node {
                    label("A", "B", "C")
                    pad = 10
                    thickness = 20
                }
                link {
                    source(0, 1)
                    target(1, 2)
                    value(8, 4)
                }
            }
            treemap {
                labels("Eve", "Cain", "Seth")
                parents("", "Eve", "Eve")
                values(10, 14, 12)
            }
            sunburst {
                labels("Eve", "Cain", "Seth")
                parents("", "Eve", "Eve")
                values(10, 14, 12)
            }
            icicle {
                labels("Eve", "Cain", "Seth")
                parents("", "Eve", "Eve")
                values(10, 14, 12)
            }
            indicator {
                mode = IndicatorMode.`number+delta+gauge`
                value = 450
                delta { reference = 400 }
                gauge { shape = "angular" }
            }
            waterfall {
                measure("relative", "relative", "total")
                x("Sales", "Consulting", "Net")
                y(60, 80, 140)
            }
            funnel {
                x(100, 80, 60)
                y("Website", "Downloads", "Purchases")
            }
            funnelArea {
                values(100, 80, 60)
                labels("Website", "Downloads", "Purchases")
            }
            layout {
                grid {
                    rows = 3
                    columns = 3
                    pattern = GridPattern.independent
                }
                updateMenu {
                    type = UpdateMenuType.buttons
                    button {
                        label = "Play"
                        method = UpdateMenuMethod.animate
                    }
                }
                slider {
                    active = 0
                    step {
                        label = "2020"
                        method = UpdateMenuMethod.animate
                    }
                }
                uniformtext {
                    mode = UniformTextMode.hide
                    minsize = 10
                }
                modebar {
                    orientation = Orientation.v
                }
            }
        }

        val json = plot.toJson()
        val data = json["data"]
        assertTrue(data is JsonArray)
        assertEquals(9, data.size)
        val types = data.map { it.jsonObject["type"]?.toString()?.trim('"') }
        assertEquals(
            listOf("densitymap", "sankey", "treemap", "sunburst", "icicle", "indicator", "waterfall", "funnel", "funnelarea"),
            types
        )

        val layout = json["layout"]?.jsonObject
        assertEquals(3, layout?.get("grid")?.jsonObject?.get("rows")?.toString()?.toIntOrNull())
        assertTrue(layout?.get("updatemenus") is JsonArray)
        assertTrue(layout?.get("sliders") is JsonArray)
        assertEquals("hide", layout?.get("uniformtext")?.jsonObject?.get("mode")?.toString()?.trim('"'))
    }

    // LLM generated code: serialization tests for Priority 2 models (Polar, Ternary, Smith, and Multi-dimensional EDA traces)
    @Test
    fun priority2ModelsSerialization() {
        val plot = Plotly.plot {
            scatterpolar {
                r(1, 2, 3)
                theta(0, 90, 180)
                mode = ScatterMode.lines
            }
            barpolar {
                r(2, 3, 4)
                theta(45, 135, 225)
            }
            scatterternary {
                a(0.1, 0.2)
                b(0.5, 0.4)
                c(0.4, 0.4)
            }
            scattersmith {
                real(0.5, 1.0)
                imag(0.2, -0.4)
            }
            parcoords {
                dimension {
                    label = "A"
                    values(1, 2, 3)
                    range(1, 3)
                }
                dimension {
                    label = "B"
                    values(4, 5, 6)
                }
            }
            parcats {
                dimension {
                    label = "Category"
                    values("CatA", "CatB", "CatA")
                }
            }
            splom {
                dimension {
                    label = "X"
                    values(1, 2, 3)
                }
                dimension {
                    label = "Y"
                    values(4, 5, 6)
                }
            }
            layout {
                polar {
                    sector = listOf(0, 180)
                    radialaxis {
                        visible = true
                    }
                }
                ternary {
                    sum = 100
                    aaxis {
                        title = "Component A"
                    }
                }
                smith {
                    realaxis {
                        visible = true
                    }
                }
            }
        }

        val json = plot.toJson()
        val data = json["data"]
        assertTrue(data is JsonArray)
        assertEquals(7, data.size)
        val types = data.map { it.jsonObject["type"]?.toString()?.trim('"') }
        assertEquals(
            listOf("scatterpolar", "barpolar", "scatterternary", "scattersmith", "parcoords", "parcats", "splom"),
            types
        )

        val layout = json["layout"]?.jsonObject
        assertTrue(layout?.get("polar")?.jsonObject?.get("sector") is JsonArray)
        assertEquals(100, layout?.get("ternary")?.jsonObject?.get("sum")?.toString()?.toIntOrNull())
        assertTrue(layout?.containsKey("smith") == true)
    }
}
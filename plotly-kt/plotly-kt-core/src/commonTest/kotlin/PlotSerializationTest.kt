package space.kscience.plotly

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonObject
import space.kscience.dataforge.meta.ListValue
import space.kscience.dataforge.meta.ObservableMutableMeta
import space.kscience.plotly.models.ShapeType
import space.kscience.plotly.models.TraceType
import space.kscience.plotly.models.geo.*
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
            scattermap {
                lat(45.5, 46.0)
                lon(-73.5, -74.0)
            }
            choroplethmap {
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
}
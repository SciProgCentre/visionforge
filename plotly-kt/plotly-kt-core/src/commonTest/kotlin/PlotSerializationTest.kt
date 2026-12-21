package space.kscience.plotly

import kotlinx.serialization.json.*
import space.kscience.dataforge.meta.*
import space.kscience.plotly.models.*
import space.kscience.plotly.models.geo.*
import space.kscience.plotly.models.plots3d.*
import space.kscience.plotly.models.polar.*
import space.kscience.plotly.models.smith.scatterSmith
import space.kscience.plotly.models.smith.scattersmith
import space.kscience.plotly.models.smith.smith
import space.kscience.plotly.models.ternary.scatterTernary
import space.kscience.plotly.models.ternary.scatterternary
import space.kscience.plotly.models.ternary.ternary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue


class PlotSerializationTest {

    @Test
    fun jsonArrayToMetaConversion() {
        val jsonArray = buildJsonArray {
            addJsonArray {
                add(1); add(2); add(3)
            }
            addJsonArray {
                add(4); add(5); add(6)
            }
            addJsonArray {
                add(7); add(8); add(9)
            }
        }

        assertEquals(jsonArray, jsonArray.toMeta().toJson())


        val jsonWithChild = buildJsonObject {
            put("child", jsonArray)
        }

        assertEquals(jsonWithChild, jsonWithChild.toMeta().toJson())

        val jsonArrayWithArray = buildJsonArray {
            add(jsonArray)
        }

        assertEquals(jsonArrayWithArray, jsonArrayWithArray.toMeta().toJson())
    }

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
        assertTrue(actual = layout?.get("updatemenus") is JsonArray)
        assertTrue(layout["sliders"] is JsonArray)
        assertEquals("hide", layout["uniformtext"]?.jsonObject?.get("mode")?.toString()?.trim('"'))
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
        assertEquals(100, layout["ternary"]?.jsonObject?.get("sum")?.toString()?.toIntOrNull())
        assertTrue(layout.containsKey("smith"))
    }

    // LLM generated code: serialization tests for 3D models (Scatter3D, Surface, Mesh3D, Cone, Streamtube, Volume, Isosurface, and Scene)
    @Test
    fun plots3DModelsSerialization() {
        val plot = Plotly.plot {
            scatter3d {
                x(1, 2, 3)
                y(2, 3, 4)
                z(3, 4, 5)
                mode = ScatterMode.`lines+markers`
                projection {
                    x { show = true }
                    z { show = true }
                }
            }
            surface {
                z.set(listOf(listOf(1, 2), listOf(3, 4)))
                contours {
                    z {
                        show = true
                        project { z = true }
                    }
                }
            }
            mesh3d {
                x(0, 1, 2, 0)
                y(0, 0, 1, 2)
                z(0, 1, 0, 1)
                i(0, 0)
                j(1, 2)
                k(2, 3)
                intensity(0.1, 0.2, 0.3, 0.4)
            }
            cone {
                x(1)
                y(2)
                z(3)
                u(1)
                v(0)
                w(0)
                sizemode = ConeSizeMode.scaled
                anchor = ConeAnchor.tail
            }
            streamtube {
                x(0, 1)
                y(0, 1)
                z(0, 1)
                u(1, 2)
                v(2, 3)
                w(3, 4)
                starts {
                    x.set(listOf(0))
                    y.set(listOf(0))
                    z.set(listOf(0))
                }
            }
            volume {
                x(0, 1)
                y(0, 1)
                z(0, 1)
                values(1, 2, 3, 4, 5, 6, 7, 8)
                isomin = 1.0
                isomax = 8.0
                surface {
                    show = true
                    count = 4
                }
                spaceframe {
                    show = true
                }
            }
            isoSurface {
                x(0, 1)
                y(0, 1)
                z(0, 1)
                values(1, 2, 3, 4, 5, 6, 7, 8)
                isomin = 2.0
                isomax = 6.0
                surface {
                    show = true
                    pattern = "all"
                }
            }
            layout {
                scene {
                    aspectmode = SceneAspectMode.cube
                    camera {
                        eye {
                            set(1.5, 1.5, 1.5)
                        }
                    }
                    xaxis {
                        title = "X Axis"
                        showbackground = true
                    }
                    yaxis {
                        title = "Y Axis"
                    }
                    zaxis {
                        title = "Z Axis"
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
            listOf("scatter3d", "surface", "mesh3d", "cone", "streamtube", "volume", "isosurface"),
            types
        )

        val layout = json["layout"]?.jsonObject
        val scene = layout?.get("scene")?.jsonObject
        assertEquals("cube", scene?.get("aspectmode")?.toString()?.trim('"'))
        assertEquals("1.5", scene?.get("camera")?.jsonObject?.get("eye")?.jsonObject?.get("x")?.toString()?.trim('"'))
        assertEquals("true", scene?.get("xaxis")?.jsonObject?.get("showbackground")?.toString()?.trim('"'))
    }

    @Test
    fun testNamingPolicyDslAliases() {
        val plot = Plotly.plot {
            candleStick {
                open(10, 11)
                high(12, 13)
                low(9, 10)
                close(11, 12)
            }
            histogram2D {
                x(1, 2, 3)
                y(4, 5, 6)
            }
            histogram2DContour {
                x(1, 2, 3)
                y(4, 5, 6)
            }
            treeMap {
                labels("Root", "A", "B")
                parents("", "Root", "Root")
            }
            sunBurst {
                labels("Root", "A", "B")
                parents("", "Root", "Root")
            }
            scatterPolar {
                r(1, 2)
                theta(0, 90)
            }
            scatterPolarGl {
                r(1, 2)
                theta(0, 90)
            }
            barPolar {
                r(1, 2)
                theta(0, 90)
            }
            scatterTernary {
                a(0.1, 0.2)
                b(0.3, 0.4)
                c(0.6, 0.4)
            }
            scatterSmith {
                real(1, 2)
                imag(0.5, -0.5)
            }
            parCoords {
                dimension {
                    label = "A"
                    values(1, 2)
                }
            }
            parCats {
                dimension {
                    label = "B"
                    values("X", "Y")
                }
            }
            funnelarea {
                values(10, 20)
            }
            scattergeo {
                lat(10, 20)
                lon(30, 40)
            }
            scattergl {
                x(1, 2)
                y(3, 4)
            }
            heatmapgl {
                z(listOf(listOf(1, 2), listOf(3, 4)))
            }
            scattermap {
                lat(10, 20)
                lon(30, 40)
            }
            choroplethmap {
                locations("USA", "CAN")
                z(10, 20)
            }
            densitymap {
                lat(10, 20)
                lon(30, 40)
                z(1, 2)
            }
            isosurface {
                x(0, 1)
                y(0, 1)
                z(0, 1)
                value(1, 2, 3, 4, 5, 6, 7, 8)
            }
        }

        val json = plot.toJson()
        val data = json["data"]
        assertTrue(data is JsonArray)
        assertEquals(20, data.size)
        val types = data.map { it.jsonObject["type"]?.toString()?.trim('"') }
        assertEquals(
            listOf(
                "candlestick",
                "histogram2d",
                "histogram2dcontour",
                "treemap",
                "sunburst",
                "scatterpolar",
                "scatterpolargl",
                "barpolar",
                "scatterternary",
                "scattersmith",
                "parcoords",
                "parcats",
                "funnelarea",
                "scattergeo",
                "scattergl",
                "heatmapgl",
                "scattermap",
                "choroplethmap",
                "densitymap",
                "isosurface"
            ),
            types
        )
    }
}
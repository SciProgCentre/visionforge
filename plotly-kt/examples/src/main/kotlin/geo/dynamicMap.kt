package geo

import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.int
import space.kscience.dataforge.meta.invoke
import space.kscience.plotly.Plotly
import space.kscience.plotly.layout
import space.kscience.plotly.models.geo.LocationMode
import space.kscience.plotly.models.geo.choroplethMap
import space.kscience.plotly.models.geo.json.GeoJsonFeatureCollection
import space.kscience.plotly.models.geo.json.combine
import space.kscience.plotly.models.geo.map
import space.kscience.plotly.models.geo.useCartoPositronMap
import space.kscience.plotly.plot
import space.kscience.visionforge.plotly.serveSinglePage
import space.kscience.visionforge.server.openInBrowser
import java.net.URI
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

suspend fun main() {

    //downloading GeoJson
    val geoJsonString =
        URI("https://raw.githubusercontent.com/isellsoap/deutschlandGeoJSON/main/4_kreise/4_niedrig.geo.json").toURL()
            .readText()


    // Filtering GeoJson features and creating new feature set
    val features = GeoJsonFeatureCollection.parse(geoJsonString).filter {
        it.getString("NAME_1") == "Sachsen"
    }.combine()

    val server = Plotly.serveSinglePage {
        plot {
            choroplethMap {
                //Switch to geojson-id mode
                locationmode = LocationMode.`geojson-id`

                //Setup the background map
                map {
                    useCartoPositronMap()
                    center {
                        lat = 51.05
                        lon = 13.73
                    }
                    zoom = 7.0
                }      // Set hover text to region names

                geoJsonFeatures(features)

                text.strings = features.map { it.getString("NAME_3")!! }
                // Set displayed locations
                locations.numbers = features.map { it.id!!.int }
                // Set random values to locations
                z.numbers = features.map { Random.nextDouble(1.0, 10.0) }
                this@serveSinglePage.context.launch {
                    while (isActive) {
                        delay(300.milliseconds)
                        z.numbers = features.map { Random.nextDouble(1.0, 10.0) }
                    }
                }
            }

            layout {
                title = "Geojson demo"
                height = 800
            }
//            embedData = true

        }
    }

    server.openInBrowser()

    println("Press Enter to close server")
    while (readlnOrNull()?.trim() != "exit") {
        //wait
    }

    server.stop()
}
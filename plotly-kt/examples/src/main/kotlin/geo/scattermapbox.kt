package geo

import io.invoke
import org.jetbrains.kotlinx.dataframe.DataFrame
import org.jetbrains.kotlinx.dataframe.io.readCSV
import space.kscience.dataforge.meta.invoke
import space.kscience.plotly.Plotly
import space.kscience.plotly.layout
import space.kscience.plotly.models.DragMode
import space.kscience.plotly.models.geo.map
import space.kscience.plotly.models.geo.scattermap
import space.kscience.plotly.models.geo.useCartoPositronMap
import space.kscience.plotly.openInBrowser

private val df = DataFrame.readCSV(
    "https://raw.githubusercontent.com/plotly/datasets/master/2015_06_30_precipitation.csv"
)

//https://plotly.com/javascript/mapbox-layers/#openstreetmap-tiles-no-token-needed
fun main() {
    val plot = Plotly.plot {
        scattermap {
            text(df["Globvalue"])
            lon(df["Lon"])
            lat(df["Lat"])
            marker {
                color("fuchsia")
                size = 4
            }
        }

        layout {
            title = "Map with markers"
            dragmode = DragMode.zoom
            //margin { r = 0; t= 0; b= 0; l= 0 }
            map {
                useCartoPositronMap()
                center {
                    lat = 38
                    lon = -90
                }
                zoom = 3.0
            }
        }
    }
    plot.openInBrowser()
}
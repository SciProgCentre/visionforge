package plots3d

// LLM generated code: 3D isosurface plot example for plotly-kt examples
import space.kscience.dataforge.meta.Value
import space.kscience.plotly.Plotly
import space.kscience.plotly.layout
import space.kscience.plotly.models.plots3d.isosurface
import space.kscience.plotly.openInBrowser

fun main() {
    val xCoords = mutableListOf<Double>()
    val yCoords = mutableListOf<Double>()
    val zCoords = mutableListOf<Double>()
    val values = mutableListOf<Double>()

    for (i in -3..3) {
        val px = i.toDouble()
        for (j in -3..3) {
            val py = j.toDouble()
            for (k in -3..3) {
                val pz = k.toDouble()
                xCoords.add(px)
                yCoords.add(py)
                zCoords.add(pz)
                // Distance squared from origin (spherical isosurfaces)
                values.add(px * px + py * py + pz * pz)
            }
        }
    }

    val plot = Plotly.plot {
        isosurface {
            x.set(xCoords)
            y.set(yCoords)
            z.set(zCoords)
            value.set(values)

            isomin = 4.0
            isomax = 16.0
            surface {
                show = true
                count = 3
                fill = 0.8
            }
            caps {
                x { show = false }
                y { show = false }
                z { show = false }
            }
            colorscale = Value.of("Viridis")
            showscale = true
        }

        layout {
            title = "3D Isosurface Spheres"
        }
    }
    plot.openInBrowser()
}

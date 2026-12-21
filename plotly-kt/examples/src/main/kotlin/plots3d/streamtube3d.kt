package plots3d

// LLM generated code: 3D streamlines velocity plot example for plotly-kt examples
import space.kscience.dataforge.meta.Value
import space.kscience.plotly.Plotly
import space.kscience.plotly.layout
import space.kscience.plotly.models.plots3d.streamtube
import space.kscience.plotly.openInBrowser

fun main() {
    val xCoords = mutableListOf<Double>()
    val yCoords = mutableListOf<Double>()
    val zCoords = mutableListOf<Double>()
    val uCoords = mutableListOf<Double>()
    val vCoords = mutableListOf<Double>()
    val wCoords = mutableListOf<Double>()

    for (i in 0..4) {
        for (j in 0..4) {
            for (k in 0..4) {
                xCoords.add(i.toDouble())
                yCoords.add(j.toDouble())
                zCoords.add(k.toDouble())
                uCoords.add(j.toDouble() * 0.5)
                vCoords.add(-i.toDouble() * 0.5)
                wCoords.add(k.toDouble() * 0.2)
            }
        }
    }

    val plot = Plotly.plot {
        streamtube {
            x.set(xCoords)
            y.set(yCoords)
            z.set(zCoords)
            u.set(uCoords)
            v.set(vCoords)
            w.set(wCoords)

            starts {
                x.set(listOf(1.0, 2.0, 3.0))
                y.set(listOf(1.0, 2.0, 3.0))
                z.set(listOf(1.0, 1.0, 1.0))
            }

            maxdisplayed = 500
            colorscale = Value.of("Viridis")
            showscale = true
        }

        layout {
            title = "3D Velocity Streamtubes"
        }
    }
    plot.openInBrowser()
}

package plots3d

// LLM generated code: 3D volume density plot example for plotly-kt examples
import space.kscience.dataforge.meta.Value
import space.kscience.plotly.Plotly
import space.kscience.plotly.layout
import space.kscience.plotly.models.plots3d.volume
import space.kscience.plotly.openInBrowser
import kotlin.math.cos
import kotlin.math.sin

fun main() {
    val xCoords = mutableListOf<Double>()
    val yCoords = mutableListOf<Double>()
    val zCoords = mutableListOf<Double>()
    val values = mutableListOf<Double>()

    for (i in 0..6) {
        val px = i * 0.5
        for (j in 0..6) {
            val py = j * 0.5
            for (k in 0..6) {
                val pz = k * 0.5
                xCoords.add(px)
                yCoords.add(py)
                zCoords.add(pz)
                // 3D density function: sin(x) * cos(y) * sin(z)
                values.add(sin(px) * cos(py) * sin(pz))
            }
        }
    }

    val plot = Plotly.plot {
        volume {
            x.set(xCoords)
            y.set(yCoords)
            z.set(zCoords)
            value.set(values)

            isomin = -0.8
            isomax = 0.8
            opacity = 0.2
            surface {
                show = true
                count = 5
            }
            slices {
                z {
                    show = true
                    locations = listOf(1.5)
                }
            }
            colorscale = Value.of("Spectral")
            showscale = true
        }

        layout {
            title = "3D Volumetric Scalar Field"
        }
    }
    plot.openInBrowser()
}

package plots3d

// LLM generated code: 3D vector field cone plot example for plotly-kt examples
import space.kscience.dataforge.meta.Value
import space.kscience.plotly.Plotly
import space.kscience.plotly.layout
import space.kscience.plotly.models.plots3d.ConeAnchor
import space.kscience.plotly.models.plots3d.ConeSizeMode
import space.kscience.plotly.models.plots3d.cone
import space.kscience.plotly.openInBrowser

fun main() {
    val xCoords = mutableListOf<Double>()
    val yCoords = mutableListOf<Double>()
    val zCoords = mutableListOf<Double>()
    val uCoords = mutableListOf<Double>()
    val vCoords = mutableListOf<Double>()
    val wCoords = mutableListOf<Double>()

    // Generate a 3D vector vortex field
    for (i in -2..2 step 2) {
        for (j in -2..2 step 2) {
            for (k in -2..2 step 2) {
                xCoords.add(i.toDouble())
                yCoords.add(j.toDouble())
                zCoords.add(k.toDouble())
                // Vortex field: u = -y, v = x, w = z * 0.5
                uCoords.add(-j.toDouble())
                vCoords.add(i.toDouble())
                wCoords.add(k.toDouble() * 0.5)
            }
        }
    }

    val plot = Plotly.plot {
        cone {
            x.set(xCoords)
            y.set(yCoords)
            z.set(zCoords)
            u.set(uCoords)
            v.set(vCoords)
            w.set(wCoords)

            sizemode = ConeSizeMode.scaled
            sizeref = 1.2
            anchor = ConeAnchor.tail
            colorscale = Value.of("Plasma")
            showscale = true
        }

        layout {
            title = "3D Vector Field (Cone Plot)"
        }
    }
    plot.openInBrowser()
}

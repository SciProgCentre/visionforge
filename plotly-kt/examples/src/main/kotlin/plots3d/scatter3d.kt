package plots3d

// LLM generated code: 3D scatter plot example for plotly-kt examples
import space.kscience.plotly.Plotly
import space.kscience.plotly.layout
import space.kscience.plotly.models.ScatterMode
import space.kscience.plotly.models.plots3d.scatter3d
import space.kscience.plotly.openInBrowser

fun main() {
    val plot = Plotly.plot {
        scatter3d {
            x(1, 2, 3, 4, 5)
            y(5, 6, 2, 3, 7)
            z(1, 4, 2, 5, 3)

            mode = ScatterMode.`lines+markers`
            marker {
                size = 5
                color("crimson")
            }
            line {
                width = 3
                color("royalblue")
            }
        }

        layout {
            title = "Simple 3D Scatter Plot"
        }
    }
    plot.openInBrowser()
}

package plots3d

// LLM generated code: 3D surface plot example for plotly-kt examples
import space.kscience.plotly.Plotly
import space.kscience.plotly.layout
import space.kscience.plotly.models.plots3d.surface
import space.kscience.plotly.openInBrowser

fun main() {
    val plot = Plotly.plot {
        surface {
            z.set(
                listOf(
                    listOf(8.83, 8.89, 8.81, 8.87, 8.9, 8.87),
                    listOf(8.89, 8.94, 8.85, 8.94, 8.96, 8.92),
                    listOf(8.84, 8.9, 8.82, 8.92, 8.93, 8.91),
                    listOf(8.79, 8.85, 8.79, 8.9, 8.94, 8.92),
                    listOf(8.79, 8.88, 8.81, 8.9, 8.95, 8.92),
                    listOf(8.8, 8.82, 8.78, 8.91, 8.94, 8.92),
                    listOf(8.75, 8.78, 8.77, 8.91, 8.95, 8.92),
                    listOf(8.8, 8.8, 8.77, 8.91, 8.95, 8.94),
                    listOf(8.74, 8.81, 8.76, 8.93, 8.98, 8.99),
                    listOf(8.89, 8.99, 8.92, 9.1, 9.13, 9.11),
                    listOf(8.97, 8.97, 8.91, 9.09, 9.11, 9.11),
                    listOf(9.04, 9.08, 9.05, 9.25, 9.28, 9.27),
                    listOf(9, 9.01, 9, 9.2, 9.23, 9.2),
                    listOf(8.99, 8.99, 8.98, 9.18, 9.2, 9.19),
                    listOf(8.93, 8.97, 8.97, 9.18, 9.2, 9.18)
                )
            )

            contours {
                z {
                    show = true
                    project { z = true }
                }
            }

            lighting {
                ambient = 0.8
                diffuse = 0.9
                specular = 0.2
            }
        }

        layout {
            title = "3D Surface with Contours & Lighting"
        }
    }
    plot.openInBrowser()
}

package plots3d

// LLM generated code: 3D mesh plot example for plotly-kt examples
import space.kscience.dataforge.meta.Value
import space.kscience.plotly.Plotly
import space.kscience.plotly.layout
import space.kscience.plotly.models.plots3d.mesh3d
import space.kscience.plotly.openInBrowser

fun main() {
    val plot = Plotly.plot {
        mesh3d {
            // 3D vertices (octahedron)
            x(1, -1, 0, 0, 0, 0)
            y(0, 0, 1, -1, 0, 0)
            z(0, 0, 0, 0, 1, -1)

            // 8 triangular faces connecting vertex indices
            i(0, 0, 0, 0, 1, 1, 1, 1)
            j(2, 3, 4, 5, 2, 3, 4, 5)
            k(4, 4, 3, 2, 5, 5, 2, 3)

            intensity(0.0, 0.2, 0.4, 0.6, 0.8, 1.0)
            colorscale = Value.of("Viridis")
            flatshading = true

            lighting {
                ambient = 0.7
                diffuse = 0.8
                specular = 0.5
                roughness = 0.2
            }
        }

        layout {
            title = "3D Octahedron Mesh"
        }
    }
    plot.openInBrowser()
}

package plots3d

// LLM generated code: 3D scene camera and layout configuration example for plotly-kt examples
import space.kscience.plotly.Plotly
import space.kscience.plotly.layout
import space.kscience.plotly.models.ScatterMode
import space.kscience.plotly.models.plots3d.SceneAspectMode
import space.kscience.plotly.models.plots3d.scatter3d
import space.kscience.plotly.models.plots3d.scene
import space.kscience.plotly.openInBrowser

fun main() {
    val plot = Plotly.plot {
        scatter3d {
            name = "Helix"
            val n = 100
            val t = (0..n).map { it.toDouble() * 0.2 }
            x.set(t.map { kotlin.math.cos(it) })
            y.set(t.map { kotlin.math.sin(it) })
            z.set(t)

            mode = ScatterMode.`lines+markers`
            marker {
                size = 3
                color("crimson")
            }
            line {
                width = 4
                color("royalblue")
            }
            projection {
                z {
                    show = true
                    opacity = 0.5
                }
            }
        }

        layout {
            title = "3D Helix with Scene & Camera Configuration"
            scene {
                aspectmode = SceneAspectMode.cube
                camera {
                    eye {
                        set(1.6, 1.6, 1.2)
                    }
                }
                xaxis {
                    title = "X (cos)"
                    showbackground = true
                }
                yaxis {
                    title = "Y (sin)"
                    showbackground = true
                }
                zaxis {
                    title = "Z (height)"
                    showbackground = true
                }
            }
        }
    }
    plot.openInBrowser()
}

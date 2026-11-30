# 3D Charts & Volumetric Fields in Plotly.kt

`plotly-kt` provides full type-safe Kotlin Multiplatform DSL models for WebGL-accelerated 3D plots, surfaces, meshes, vector fields, volumetric density rendering, and 3D subplot scenes.

---

## 1. 3D Line & Point Clouds (`scatter3d`)

Visualizes 3D trajectories, particle coordinates, and point clouds with coordinate plane projections.

```kotlin
plot {
    scatter3d {
        x(1, 2, 3, 4, 5)
        y(10, 15, 13, 17, 21)
        z(2, 4, 6, 8, 10)
        mode = ScatterMode.`lines+markers`
        marker {
            size = 5
            color("crimson")
        }
        line {
            width = 4
            color("royalblue")
        }
        projection {
            z { show = true }
        }
    }
}
```

---

## 2. 3D Mathematical Surfaces (`surface`)

Renders 3D parametric surfaces and 2D elevation grids with lighting and contour lines.

```kotlin
plot {
    surface {
        z.set(
            listOf(
                listOf(8.83, 8.89, 8.81),
                listOf(8.89, 8.94, 8.85),
                listOf(8.84, 8.90, 8.82)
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
        }
    }
}
```

---

## 3. 3D Triangular Meshes (`mesh3d`)

Visualizes unstructured 3D triangular geometries, convex hulls, and alpha shapes.

```kotlin
plot {
    mesh3d {
        x(0, 1, 2, 0)
        y(0, 0, 1, 2)
        z(0, 1, 0, 1)
        i(0, 0)
        j(1, 2)
        k(2, 3)
        intensity(0.1, 0.2, 0.3, 0.4)
        flatshading = true
    }
}
```

---

## 4. 3D Vector Fields (`cone`)

Visualizes vector directions and magnitudes in 3D physics and fluid simulations.

```kotlin
plot {
    cone {
        x(1, 2, 3)
        y(1, 2, 3)
        z(1, 2, 3)
        u(1, 0, -1)
        v(0, 1, 0)
        w(1, 1, 0)
        sizemode = ConeSizeMode.scaled
        anchor = ConeAnchor.tail
    }
}
```

---

## 5. 3D Velocity Streamtubes (`streamtube`)

Traces velocity field flow lines and trajectories from seed locations.

```kotlin
plot {
    streamtube {
        x(0, 1, 2)
        y(0, 1, 2)
        z(0, 1, 2)
        u(1, 2, 3)
        v(2, 3, 4)
        w(3, 4, 5)
        starts {
            x.set(listOf(0))
            y.set(listOf(0))
            z.set(listOf(0))
        }
    }
}
```

---

## 6. 3D Volume & Isosurface Rendering (`volume`, `isosurface`)

Renders 3D scalar density clouds, slice planes, and extracted iso-surfaces.

```kotlin
plot {
    volume {
        x(0, 1, 0, 1, 0, 1, 0, 1)
        y(0, 0, 1, 1, 0, 0, 1, 1)
        z(0, 0, 0, 0, 1, 1, 1, 1)
        value(1, 2, 3, 4, 5, 6, 7, 8)
        isomin = 1.0
        isomax = 8.0
        surface {
            show = true
            count = 4
        }
        slices {
            z { show = true }
        }
    }
}
```

---

## 7. 3D Scene & Camera Layout (`layout.scene`)

Configures 3D scene coordinate axes, background planes, camera position, and aspect ratios.

```kotlin
plot {
    scatter3d {
        x(1, 2, 3)
        y(2, 3, 4)
        z(3, 4, 5)
    }
    layout {
        scene {
            aspectmode = SceneAspectMode.cube
            camera {
                eye {
                    set(1.5, 1.5, 1.5)
                }
            }
            xaxis {
                title = "X Axis"
                showbackground = true
            }
            yaxis {
                title = "Y Axis"
                showbackground = true
            }
            zaxis {
                title = "Z Axis"
                showbackground = true
            }
        }
    }
}
```

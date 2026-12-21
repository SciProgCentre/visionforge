# Specialized Scientific Coordinates & Multi-Dimensional EDA

`plotly-kt` offers dedicated multiplatform models for specialized domain coordinates (polar, ternary, Smith) and high-dimensional exploratory data analysis (parallel coordinates, parallel categories, scatter plot matrices).

---

## 1. Polar & Radar Charts (`scatterpolar`, `barpolar`)

Used for periodic, directional, angular, and multi-metric radar profiling.

```kotlin
plot {
    scatterpolar {
        r(39, 28, 8, 7, 28, 39)
        theta("A", "B", "C", "D", "E", "A")
        fill = FillType.toself
        name = "Profile 1"
    }
    layout {
        polar {
            radialaxis {
                visible = true
                range = listOf(0, 50)
            }
        }
    }
}
```

---

## 2. Ternary Phase Diagrams (`scatterternary`)

For three-variable mixture compositions where $A + B + C = \text{const}$.

```kotlin
plot {
    scatterternary {
        a(0.1, 0.2, 0.5, 0.3)
        b(0.5, 0.4, 0.2, 0.3)
        c(0.4, 0.4, 0.3, 0.4)
        mode = ScatterMode.markers
        marker {
            size = 10
            color("coral")
        }
    }
    layout {
        ternary {
            sum = 1.0
            aaxis { title("Component A") }
            baxis { title("Component B") }
            caxis { title("Component C") }
        }
    }
}
```

---

## 3. Smith Charts (`scattersmith`)

For radio-frequency (RF), electrical transmission line impedance, and reflection coefficient measurements.

```kotlin
plot {
    scattersmith {
        real(0.5, 1.0, 2.0, 0.2)
        imag(0.2, 0.5, -0.5, 1.2)
        mode = ScatterMode.lines_markers
    }
    layout {
        smith {
            realaxis { title("Resistance") }
            imaginaryaxis { title("Reactance") }
        }
    }
}
```

---

## 4. Parallel Coordinates (`parcoords`)

High-dimensional continuous exploratory visualizer with multi-axis brushing and constraint ranges.

```kotlin
plot {
    parcoords {
        dimension {
            label = "Sepal Length"
            values(5.1, 4.9, 4.7, 7.0, 6.4)
            range(4.0, 8.0)
        }
        dimension {
            label = "Petal Length"
            values(1.4, 1.4, 1.3, 4.7, 4.5)
            range(1.0, 7.0)
        }
        line {
            color(0, 0, 0, 1, 1)
            colorscale = "Viridis".asValue()
        }
    }
}
```

---

## 5. Parallel Categories (`parcats`)

Multi-dimensional categorical transition ribbons.

```kotlin
plot {
    parcats {
        dimension {
            label = "Class"
            values("First", "Second", "Third", "First")
        }
        dimension {
            label = "Survived"
            values("Yes", "No", "No", "Yes")
        }
        bundlecolors = true
    }
}
```

---

## 6. Scatter Plot Matrix (`splom`)

Pairwise grid exploration for multi-variable datasets.

```kotlin
plot {
    splom {
        dimension {
            label = "Dim 1"
            values(1, 2, 3, 4, 5)
        }
        dimension {
            label = "Dim 2"
            values(10, 8, 6, 4, 2)
        }
        dimension {
            label = "Dim 3"
            values(5, 12, 18, 9, 14)
        }
        showupperhalf = false
    }
}
```

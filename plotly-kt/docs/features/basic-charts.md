# Basic & Statistical Charts in Plotly.kt

`plotly-kt` provides type-safe Kotlin Multiplatform DSL builders for standard and statistical 2D chart types.

---

## 1. Line & Scatter Plots (`scatter`)

Used for continuous series, scatter points, lines, and filled areas.

```kotlin
plot {
    scatter {
        x(1, 2, 3, 4, 5)
        y(10, 15, 13, 17, 21)
        mode = ScatterMode.lines_markers
        name = "Measurement Series"
        line {
            color("royalblue")
            width = 3
        }
        marker {
            size = 8
            symbol = SimpleMarkerSymbol.circle
        }
    }
}
```

---

## 2. Bar Charts (`bar`)

Supports grouped, stacked, and relative bar distributions.

```kotlin
plot {
    bar {
        x("Q1", "Q2", "Q3", "Q4")
        y(120, 180, 240, 310)
        name = "Revenue"
        marker {
            color("teal")
        }
    }
    layout {
        barmode = BarMode.group
    }
}
```

---

## 3. Histograms (`histogram`)

Aggregates continuous data into discrete bins.

```kotlin
plot {
    histogram {
        x(2.1, 2.3, 2.7, 3.1, 3.2, 3.4, 3.8, 4.1, 4.5)
        nbinsx = 10
        histnorm = HistNorm.probability
        marker {
            color("indigo")
        }
    }
}
```

---

## 4. Box & Violin Plots (`box`, `violin`)

Statistical distributions showing medians, quartiles, outliers, and kernel density curves.

```kotlin
plot {
    box {
        y(1, 2, 3, 3, 4, 5, 5, 6, 7, 9)
        boxpoints = BoxPoints.all
        jitter = 0.3
        pointpos = -1.8
    }
    violin {
        y(1, 2, 2.5, 3, 3.2, 4, 4.8, 5, 6)
        points = Points.all
        box {
            visible = true
        }
        meanline {
            visible = true
        }
    }
}
```

---

## 5. Pie & Donut Charts (`pie`)

Proportional composition visualizers.

```kotlin
plot {
    pie {
        labels("Category A", "Category B", "Category C")
        values(45, 30, 25)
        hole = 0.4 // Converts to donut chart
        textinfo = "label+percent"
    }
}
```

---

## 6. Heatmaps & Contours (`heatmap`, `contour`)

2D matrix intensity and isoline surfaces.

```kotlin
plot {
    heatmap {
        z(
            listOf(1, 20, 30),
            listOf(20, 1, 60),
            listOf(30, 60, 1)
        )
        colorscale = "Viridis".asValue()
    }
}
```

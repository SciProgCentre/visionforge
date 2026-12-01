# Layout & Interactive Controls in Plotly.kt

`plotly-kt` supports rich layout positioning, multi-row/column subplot grids, UI buttons, dropdown menus, animation sliders, toolbar customization, and styling templates.

---

## 1. Subplot Grid Layout (`layout.grid`)

Organizes multiple traces and subplots into automated row/column grids.

```kotlin
plot {
    scatter {
        x(1, 2, 3); y(4, 5, 6)
        xaxis = "x"; yaxis = "y"
    }
    scatter {
        x(20, 30, 40); y(50, 60, 70)
        xaxis = "x2"; yaxis = "y2"
    }
    layout {
        grid {
            rows = 1
            columns = 2
            pattern = GridPattern.independent
        }
    }
}
```

---

## 2. Interactive Update Menus & Buttons (`layout.updatemenus`)

Adds custom dropdown menus or toggle buttons directly onto the chart canvas.

```kotlin
plot {
    scatter {
        x(1, 2, 3)
        y(10, 20, 30)
    }
    layout {
        updateMenu {
            type = UpdateMenuType.buttons
            direction = UpdateMenuDirection.left
            button {
                label = "Linear"
                method = UpdateMenuMethod.relayout
                args = Meta { "yaxis.type" set "linear" }.asValue()
            }
            button {
                label = "Log"
                method = UpdateMenuMethod.relayout
                args = Meta { "yaxis.type" set "log" }.asValue()
            }
        }
    }
}
```

---

## 3. Timeline & Parameter Sliders (`layout.sliders`)

Allows interactive timeline scrubbing and step filtering.

```kotlin
plot {
    layout {
        slider {
            currentvalue {
                prefix = "Year: "
                visible = true
            }
            step {
                label = "2024"
                method = UpdateMenuMethod.animate
                value = "2024"
            }
            step {
                label = "2025"
                method = UpdateMenuMethod.animate
                value = "2025"
            }
            step {
                label = "2026"
                method = UpdateMenuMethod.animate
                value = "2026"
            }
        }
    }
}
```

---

## 4. Uniform Text Normalization (`layout.uniformtext`)

Ensures consistent font sizes across bar, pie, and treemap labels.

```kotlin
plot {
    layout {
        uniformtext {
            mode = UniformTextMode.hide
            minsize = 10
        }
    }
}
```

---

## 5. ModeBar Toolbar Customization (`layout.modebar`)

Customizes the interactive canvas toolbar.

```kotlin
plot {
    layout {
        modebar {
            orientation = Orientation.v
            bgcolor("rgba(255, 255, 255, 0.8)")
            activecolor("navy")
        }
    }
}
```

---

## 6. Global Themes & Templates (`layout.template`)

Applies plot styling templates (e.g. `"plotly_white"`, `"plotly_dark"`, `"ggplot2"`, `"seaborn"`).

```kotlin
plot {
    layout {
        template("plotly_dark")
    }
}
```

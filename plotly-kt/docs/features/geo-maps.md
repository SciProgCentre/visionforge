# Geospatial & MapLibre Maps in Plotly.kt

In Plotly.js 4, geospatial visualization is powered by open-source **MapLibre GL** (`layout.map`), eliminating external access token requirements.

---

## 1. MapLibre Geo Tile Maps (`layout.map`)

MapLibre layers support built-in open-source tile styles such as `"open-street-map"`, `"carto-positron"`, `"carto-darkmatter"`, and `"white-bg"`.

```kotlin
plot {
    layout {
        map {
            useOpenStreetMap()
            center {
                lat = 48.8566
                lon = 2.3522
            }
            zoom = 10
        }
    }
}
```

---

## 2. Scatter on Map (`scattermap`)

Plots geographical coordinates as points, lines, or bubbles on MapLibre tiles.

```kotlin
plot {
    scatterMap {
        lat(48.8566, 51.5074, 40.7128)
        lon(2.3522, -0.1278, -74.0060)
        mode = ScatterMode.markers
        marker {
            size = 12
            color("crimson")
        }
        text("Paris", "London", "New York")
    }
    openStreetMap {
        zoom = 2
    }
}
```

---

## 3. Choropleth on Map (`choroplethmap`)

Renders GeoJSON polygon boundaries shaded according to statistical values.

```kotlin
plot {
    choroplethMap {
        locations("FRA", "DEU", "ESP", "ITA")
        z(100, 150, 80, 120)
        colorscale = "Blues".asValue()
    }
    map {
        style = "carto-positron".asValue()
        center { lat = 48.0; lon = 5.0 }
        zoom = 3
    }
}
```

---

## 4. Density Map Heatmaps (`densitymap`)

Visualizes point density using 2D kernel density estimation on tiles.

```kotlin
plot {
    densityMap {
        lat(37.7749, 37.7849, 37.7649, 34.0522)
        lon(-122.4194, -122.4094, -122.4294, -118.2437)
        radius = 20
        colorscale = "Inferno".asValue()
    }
    openStreetMap {
        zoom = 5
    }
}
```

---

## 5. Geo Projections (`geo`, `scattergeo`, `choropleth`)

For global orthographic, Robinson, or Mercator projections without raster tiles:

```kotlin
plot {
    scatterGeo {
        lat(0, 30, 60)
        lon(0, 30, 60)
        mode = ScatterMode.lines_markers
    }
    layout {
        geo {
            projection {
                type = GeoProjectionType.orthographic
            }
            showocean = true
            oceancolor("lightblue")
        }
    }
}
```

# Naming Policy for Plotly.kt Models

This document defines the naming conventions and design guidelines for models, properties, DSL extensions, and enums in `plotly-kt`.

The primary design principle is to **maximize developer ergonomics and intuition** by providing standard idiomatic Kotlin declarations while preserving an exact 1:1 match with JavaScript `plotly.js` properties to minimize mental context switching when referring to official Plotly documentation.

---

## 1. Properties and Inner Model Functions

Properties and inner configuration methods in model classes **must match the JavaScript Plotly.js property names exactly** (usually all-lowercase or unseparated compound words):

- **Rule**: Follow the exact JavaScript naming (e.g., `fillcolor`, `showlegend`, `colorscale`, `sizemode`, `showscale`, `xperiodalignment`, `whiskerwidth`, `xaxis`, `yaxis`, `ncontours`, `zsmooth`, `autorange`).
- **Rationale**: Properties in `Scheme` models map directly to underlying DataForge metadata keys. Using identical names ensures exact serialization to Plotly.js JSON and allows developers to translate JavaScript code or documentation directly into Kotlin without guessing property names.

### Example
```kotlin
scatter {
    showlegend = true
    fillcolor("rgba(255, 0, 0, 0.5)")
    hoverinfo = "x+y+text"
}
```

---

## 2. Model and Scheme Classes

Model classes, schemes, and configuration wrappers **must follow standard Kotlin PascalCase (CamelCase) notation**:

- **Rule**: Use PascalCase for all class and interface names (e.g., `CandleStick`, `ScatterMap`, `GeoMap`, `ScatterPolar`, `Mesh3D`, `Isosurface`, `Histogram2D`, `Histogram2DContour`, `SceneAxis`, `Sunburst`, `Treemap`, `Sankey`, `ParCoords`, `ParCats`, `Splom`).
- **Rationale**: Complies with standard Kotlin conventions and multiplatform API design.

---

## 3. Plot Extension Functions (DSL Builders)

Top-level DSL builder extension functions on `Plot` **must follow standard Kotlin camelCase notation**, while also providing **lowercase aliases** where beneficial to maintain compatibility with Plotly.js trace names:

- **Primary Form**: Idiomatic Kotlin camelCase (e.g., `Plot.scatter`, `Plot.candleStick`, `Plot.scatterMap`, `Plot.scatterPolar`, `Plot.scatterTernary`, `Plot.scatterSmith`, `Plot.parCoords`, `Plot.parCats`, `Plot.treeMap`, `Plot.sunBurst`, `Plot.mesh3D`, `Plot.isoSurface`, `Plot.histogram2D`).
- **Compatibility & Ergonomics Aliases**: Duplicate extension functions matching the raw JS lowercase trace names are explicitly permitted and supported (e.g., `Plot.candlestick` alongside `Plot.candleStick`, `Plot.scattermap` alongside `Plot.scatterMap`, `Plot.treemap` alongside `Plot.treeMap`, `Plot.sunburst` alongside `Plot.sunBurst`, `Plot.histogram2d` alongside `Plot.histogram2D`, `Plot.funnelarea` alongside `Plot.funnelArea`).

### Example
```kotlin
val plot = Plotly.plot {
    // Idiomatic Kotlin camelCase
    candleStick {
        open(10, 11)
        close(12, 13)
    }

    // Direct JS-aligned lowercase alias (both compile and work identically)
    candlestick {
        open(10, 11)
        close(12, 13)
    }
}
```

---

## 4. Enums and Fixed Constants

Enum classes and their values represent fixed Plotly JavaScript string constants:

- **Enum Types**: PascalCase (e.g., `TraceType`, `ScatterMode`, `Orientation`, `BarMode`, `XPeriodAlignment`, `ZsmoothType`).
- **Enum Entries**: Match the exact string literal value expected by Plotly.js, using backticks if necessary (e.g., `ScatterMode.`lines+markers``, `Orientation.h`, `Orientation.v`, `TraceType.scatter3d`, `TraceType.scatterpolar`).

---

## Summary Reference Table

| Target | Convention | Examples |
| :--- | :--- | :--- |
| **Classes / Types** | PascalCase | `CandleStick`, `ScatterMap`, `Histogram2D`, `ScatterPolar`, `Mesh3D` |
| **Properties** | JS Exact (lowercase/snake) | `showlegend`, `fillcolor`, `colorscale`, `showscale`, `aspectmode` |
| **Inner Model Builders** | JS Exact | `marker { ... }`, `line { ... }`, `contours { ... }`, `camera { ... }` |
| **Plot DSL Extensions** | camelCase + JS lowercase alias | `Plot.candleStick` / `Plot.candlestick`, `Plot.scatterMap` / `Plot.scattermap` |
| **Enum Classes** | PascalCase | `TraceType`, `ScatterMode`, `SceneAspectMode` |
| **Enum Entries** | JS literal value | `ScatterMode.lines`, `ScatterMode.`lines+markers``, `Orientation.h` |

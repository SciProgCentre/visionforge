# Changelog

All notable changes to this project will be documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Unreleased

### Added

### Changed

### Deprecated

### Removed

### Fixed

### Security

## 0.6.0 - 2026-12-21

### Added

- Support for Plotly.js 4.x runtime and CDN.
- MapLibre-based geo mapping schemes: `GeoMap` (`layout.map`), `ScatterMap` (`scattermap`), `ChoroplethMap` (`choroplethmap`), and `DensityMap` (`densitymap`).
- Hierarchical and flow trace models: `Sankey` (`sankey`), `Treemap` (`treemap`), `Sunburst` (`sunburst`), and `Icicle` (`icicle`).
- Financial and KPI trace models: `Indicator` (`indicator`), `Waterfall` (`waterfall`), `Funnel` (`funnel`), and `FunnelArea` (`funnelarea`).
- Interactive layout controls: `layout.grid`, `layout.updatemenu`, `layout.slider`, `layout.uniformtext`, `layout.modebar`, and `layout.template`.
- Polar and radar plotting schemes: `ScatterPolar` (`scatterpolar`, `scatterpolargl`), `BarPolar` (`barpolar`), and `layout.polar`.
- Ternary phase diagram schemes: `ScatterTernary` (`scatterternary`) and `layout.ternary`.
- Smith RF chart schemes: `ScatterSmith` (`scattersmith`) and `layout.smith`.
- Multi-dimensional exploratory data analysis models: `ParCoords` (`parcoords`), `ParCats` (`parcats`), and `Splom` (`splom`).
- 3D trace models and subplot schemes: `Scatter3D` (`scatter3d`), `Surface` (`surface`), `Mesh3D` (`mesh3d`), `Cone` (`cone`), `Streamtube` (`streamtube`), `Volume` (`volume`), `Isosurface` (`isosurface`), and `Scene` (`layout.scene`).
- Runnable examples for all 3D plots in `plotly-kt/examples/src/main/kotlin/plots3d/` (`scatter3d`, `surface3d`, `mesh3d`, `cone3d`, `streamtube3d`, `volume3d`, `isosurface3d`, `scene3d`).
- Comprehensive in-code KDocs for all new Plotly models and parameters.
- Modular feature documentation guides under `docs/features/` with code examples for basic charts, geo maps, hierarchical/flow diagrams, specialized scientific coordinates, financial/KPI metrics, and layout controls.
- Expanded `PlotlyEventListenerType` and `PlotlyEventPoint` properties.
- Model naming policy and design documentation in `docs/naming-policy.md`.
- Kotlin camelCase DSL builder extensions and raw JS lowercase compatibility aliases across all trace models (`candleStick`/`candlestick`, `scatterMap`/`scattermap`, `treeMap`/`treemap`, `sunBurst`/`sunburst`, `histogram2D`/`histogram2d`, `scatterPolar`/`scatterpolar`, etc.).

### Changed

- Bumped Plotly.js version to 4.0.0 and updated CDN links.
- Updated Jupyter integration and static HTML exporters for Plotly 4.

### Deprecated

- Deprecated `GeoMapBox` (`layout.mapbox`), `ScatterMapBox` (`scattermapbox`), `ChoroplethMapBox` (`choroplethmapbox`), and `DensityMapBox` (`densitymapbox`) in favor of MapLibre equivalents (`layout.map`, `scattermap`, `choroplethmap`, `densitymap`).

## 0.5.1 - 2026-01-10

### Fixed

- Fix legend orientation constants

## 0.5.0 (package and versioning change!)

### Changed

- Package changed to plotly-kt. Now use VisionForge versions.
- Plotly-kt now fully relies on VisionForge classes.

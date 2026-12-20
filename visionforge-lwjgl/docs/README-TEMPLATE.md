# LWJGL renderer implementation

`visionforge-lwjgl` is a prototype desktop renderer for VisionForge `Solid` scenes. It embeds an LWJGL OpenGL canvas in Compose Multiplatform and builds triangle and line geometry from the scene model.

## Use

Render a solid directly with `LwjglSolidView`. The controls panel is enabled by default; disable it for a canvas-only view. The optional `loadingIndicator` callback can replace the default update indicator.

```kotlin
LwjglSolidView(
    solid = model,
    options = Canvas3DOptions {
        controls.enabled = true
    },
    loadingIndicator = { isUpdating ->
        if (isUpdating) Text("Preparing visualization…")
    },
)
```

The renderer plugin also exposes this view for Compose renderer selection under the `lwjgl` renderer name.

## Scene construction and updates

The view hosts an AWT `AWTGLCanvas` inside Compose's `SwingPanel` and requests an OpenGL 3.2 context. Scene data is snapshotted when possible, then CPU-side traversal and geometry construction run on a single background worker. The completed scene is installed on the OpenGL render thread, where vertex buffers are uploaded.

Changes observed in the Vision tree, including group membership changes, schedule an asynchronous **full scene rebuild**. A newer request supersedes stale build results. Ordinary scene refreshes preserve the current camera. If a mutation is not observed, increment `sceneRevision` to recreate the canvas and force a rebuild; this also resets the camera. If snapshot creation fails, the renderer logs a warning and attempts to build from the live model instead.

## Supported scene features

- `Composite` and `GeometrySolid` sources are converted to flat triangle meshes. `PolyLine` sources become line segments.
- Prototype geometry, nested groups, visibility, transforms, and `Canvas3DOptions.layers` are applied during traversal. Meshes use their solid layer; lines and lights use layer 0.
- Material colors are inherited through prototype layers and parent groups. Named colors, hexadecimal colors, and packed RGB values are accepted; missing colors use the renderer's default blue, and invalid colors fall back to blue with a warning.
- Opacity is inherited and clamped to the range 0–1. Transparent draw items are blended back-to-front. `material.wireframe` is inherited, defaults to `false`, and affects triangle meshes.
- Ambient and point lights contribute to triangle shading. At most eight point lights are passed to the shader.
- Triangle meshes and lines can be selected by clicking; the nearest hit maps to its named vision. The optional controls panel provides the vision tree, property inspector, scene settings, and selection feedback.

## Transforms, camera, and interaction

Solid transforms are applied to geometry, lines, and point lights. Euler rotation uses the solid's `rotationOrder` (default `XYZ`); an explicit quaternion takes precedence. Child transforms compose with their parent groups, and a reference root uses its own transform while prototype transforms remain on prototype descendants.

The initial orbit-camera values, clipping planes, and background come from `Canvas3DOptions`. Drag with the left mouse button to orbit, the middle or right button to pan, and the wheel to zoom. A click selects the nearest rendered triangle or line; clicking empty canvas clears selection. The controls panel can be resized, and its tree and property areas can be adjusted independently.

Changing camera or background options recreates the canvas. Layer changes and ordinary scene updates rebuild the scene without resetting the camera.

## Current limitations

- This is a prototype desktop renderer, not a feature-complete replacement for the other VisionForge renderers. It supports triangle-backed `Composite`/`GeometrySolid` geometry and polylines; other solid source types are not rendered.
- Lighting is deliberately simple: the shader uses a fixed directional diffuse term, ambient contribution, and up to eight point lights. Lines are unlit, and source normals, textures, and richer material models are not used by the shader.
- Transparency ordering is approximate: whole draw items are sorted by their centers rather than sorting individual triangles. Intersecting or large transparent objects may therefore blend incorrectly.
- Scene changes rebuild CPU geometry and upload the full buffers; there is no incremental color or geometry patch path. Large scenes can take time to rebuild, although the build is asynchronous and the view exposes a loading callback.
- If a scene cannot be snapshotted, building from the live model may race with concurrent mutations.
- The module configures LWJGL native runtime dependencies for Windows and Linux only. It embeds an AWT/Swing OpenGL canvas and requires a compatible desktop OpenGL environment.

## Benchmark status

There is currently no `benchmarkSceneUpdates` task or benchmark source in this module. The command and timing table formerly documented in `scene-update-benchmark.md` do not describe a runnable benchmark for the current implementation and should not be used as current performance results.
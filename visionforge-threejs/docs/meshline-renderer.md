# MeshLine renderer

Thick `PolyLine` objects and selection outlines use [`makio-meshline`](https://www.npmjs.com/package/makio-meshline) with Three.js `WebGPURenderer`. The renderer initializes asynchronously and uses its WebGL2 fallback when WebGPU is unavailable. Scene clipping is applied through Three.js `ClippingGroup`.

`PolyLine.thickness` is passed to Makio MeshLine's `lineWidth`, whose default size attenuation expresses width in Three.js scene units. The renderer resizes lines with the canvas, and outlines are batched as independent two-point segments so unrelated edges are never joined.

The renderer dependency and Kotlin externals are kept in `build.gradle.kts` and `src/jsMain/kotlin/three/meshline`. `MeshLine` also provides CPU raycasting for the existing canvas picking flow.

After changing npm dependencies, regenerate the consumer bundle with
`.\gradlew.bat :visionforge-threejs:visionforge-threejs-server:jsBrowserProductionWebpack --rerun-tasks`, then run
`npm --prefix visionforge-threejs/docs run test:consumer` to verify its manifest and bundle.
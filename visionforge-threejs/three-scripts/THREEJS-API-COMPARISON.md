# Three.js API index and comparison

The generated [wrapper API index](three-api-index.md) inventories external declarations in `src/jsMain/kotlin/three`, including adjacent dependencies such as `meshline`. The [comparison report](three-api-comparison.md) checks declarations mapped to `three` and `three/...` modules against the configured Three.js runtime and matching `@types/three` package, including addon modules.

## Findings

The wrapper is not up to date with Three.js `0.187.0`: 215 of 443 core runtime exports are represented by name, and 49 wrapped core runtime names are absent from that module. Some APIs were removed, renamed or moved to addons; the old `dat.gui` addon path is unavailable. Project usage is concentrated in rendering, controls, geometries, materials and STL loading; unrelated legacy declarations have not been ported. STL URL loading now uses the loader's default headers rather than passing a Kotlin list as HTTP headers. Cross-origin STL servers must provide the appropriate CORS response headers.

## Reproduce

With Node.js 20 or newer, from this directory install the pinned tooling and regenerate both documents:

```powershell
npm ci
npm test
npm run index
npm run compare
```

The Node.js tests live in ``; `npm test` runs the API tooling, STL loader, and Makio MeshLine checks using the dependencies installed here. `npm run test:consumer` also checks the generated Gradle server bundle and requires that bundle to have been built first.

`index` reads Kotlin sources and the installed Three.js version. `compare` imports each runtime module and reads its matching `@types/three` declaration file where available; unresolved package paths and declarations are listed separately in the report. When a wrapper omits an addon `.js` extension, the comparison also tries the corresponding `.js` package path and records that normalization. The pinned versions are declared in `package.json`; update them together with `visionforge-threejs/build.gradle.kts` when changing the module's Three.js dependency.

The source index uses a lightweight Kotlin syntax scanner, covers files with `@file:JsModule` in the `three` directory, and may require adjustment for unfamiliar syntax. The comparison tests export names and member names, not parameter or return types, overload resolution, nullability, defaults, or runtime behavior. Kotlin external interfaces and type aliases are type-only and are not expected to appear as runtime exports. Only modules declared by the wrapper are included; extensionless addon paths are normalized as described above.
# Module NativeXIcons

NativeXIcons provides the packaged xicons SVG resource bundle and Compose
helpers used by NativeUI demo and applications.

Import the module with:

```kotlin
implementation("xyz.labmem.compose:nativexicons:0.3.0")
```

Gradle metadata resolves the matching platform variant automatically.

Desktop keeps the full packaged SVG registry and painter implementation. Android
and Web/Wasm expose the same registry from the generated common manifest.
Android painters load the bundled SVG asynchronously and rasterize through
AndroidSVG. Web/Wasm painters load the stored zip bundle through Compose
resources and render through Skiko SVGDOM. On Android/Web, a painter can be
briefly `null` during the first asynchronous load.

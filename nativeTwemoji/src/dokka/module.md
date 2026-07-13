# Module NativeTwemoji

NativeTwemoji provides the packaged Twemoji SVG resource bundle and Compose
helpers used by NativeUI illustrations and status artwork.

Import the module with:

```kotlin
implementation("xyz.labmem.compose:nativetwemoji:0.3.0")
```

Gradle metadata resolves the matching platform variant automatically.

Desktop keeps the full packaged Twemoji SVG registry and painter implementation.
Android and Web/Wasm expose the same registry from the generated common
manifest. Android painters load the bundled SVG asynchronously and rasterize
through AndroidSVG. Web/Wasm painters load the stored zip bundle through Compose
resources and render through Skiko SVGDOM. On Android/Web, a painter can be
briefly `null` during the first asynchronous load.

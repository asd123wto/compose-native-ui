# Module NativeXIcons

NativeXIcons provides the packaged xicons SVG resource bundle and Compose
helpers used by NativeUI demo and applications.

Import the module with:

```kotlin
implementation("xyz.labmem.compose:nativexicons:0.4.0")
```

Gradle metadata resolves the matching platform variant automatically.

Desktop keeps the full packaged SVG registry and painter implementation. Android
and Web/Wasm expose the same registry from the generated common manifest.
Android painters load the bundled SVG asynchronously and rasterize through
AndroidSVG. Web/Wasm painters load the stored zip bundle through Compose
resources and render through Skiko SVGDOM. On Android/Web, a painter can be
briefly `null` during the first asynchronous load.

## Bundled icon licenses

The Apache-2.0 project license covers NativeXIcons library code only. Bundled
icons retain their upstream licenses, including CC-BY-4.0 attribution for Font
Awesome Free. Every platform bundle contains `META-INF/THIRD_PARTY_NOTICES.md`;
the Apache-2.0 text is stored at `META-INF/LICENSE-APACHE-2.0.txt`. The Desktop
jar also exposes both files directly at those paths.

# Module NativeUI v0.3 / v4 API

NativeUI is a Compose Multiplatform component library that follows Naive UI's
public semantics while using Compose-native state, slot and controller patterns.

## API Mapping

- Naive UI props map to Kotlin parameters and data classes.
- Naive UI slots map to `@Composable` lambda parameters.
- Naive UI methods map to controller or state holder APIs.
- Browser-only DOM props are either omitted or documented as compatibility
  differences in the demo API table and project docs.
- Component version is exposed by `xyz.labmem.compose.nativeui.core.NativeUiVersion`.

## V4 R7 APIs

- `NativeReorderableList` provides stable-key controlled or internal ordering,
  mouse/stylus drag, touch long-press drag, Ctrl/Alt + arrow keyboard moves,
  optional handles, edge auto-scroll, fixed/disabled items, and lifecycle events.
- `rememberNativeImagePainter` exposes the image backend as explicit
  `NativePainterLoadResult.Loading`, `Success`, or `Error` state. It shares the
  bounded bitmap cache, SVG rasterization, fallback order, and platform loaders
  used by `NativeImage`.
- The minimal inspection protocol includes sampled library-level composition,
  layout, and draw counters. The optional `nativeui-debug` artifact owns the
  observable registry and DevTools UI; the core artifact remains no-op when no
  enabled inspection host is present.

## Author

@author ltty

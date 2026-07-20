# Module NativeUI Debug

Optional NativeUI Inspector and in-app DevTools support for Compose
Multiplatform applications.

The module provides the observable inspection registry, selection state, bounds
overlay, sampled composition/layout/draw statistics, and `NativeDevTools`.
DevTools includes Components, Layout, Compose, and Theme pages and accepts
ordered `NativeDevToolsExtension` pages with unique ids.

Counter recording uses ordinary fields and is published in batches by
`NativeInspectionState.sampleCompositionStats()`. `NativeDevTools` starts its
sampling loop only while visible. The data is NativeUI library instrumentation,
not compiler or Recomposer tracing: it cannot identify State sources, skip
reasons, Slot Table contents, arbitrary internal Composables, or arbitrary
Modifier nodes.

The module depends on the minimal protocol published by `nativeui` and only
discovers registered NativeUI nodes plus explicit `Modifier.nativeInspectable`
or `NativeInspectableNode` content. Inspection properties use the controlled
`NativeInspectionValue` model and must not contain input or arbitrary business
objects.

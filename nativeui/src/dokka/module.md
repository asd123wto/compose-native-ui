# Module NativeUI v0.4 API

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

## V4 R8 APIs

- `NativeDataTable` exposes `onRowActivation` with row/key/index, source column,
  child-consumption state and a semantic pointer event. Child-owned controls do
  not invoke the compatibility `onRowClick`. `NativeDataTablePagination`
  delegates every public Pagination option and slot plus pager layout.
- `showNativeFileDialog` is a standalone suspend API for one/many open, save and
  directory selection. Results explicitly distinguish selected files,
  cancellation and platform errors; the opaque file model exposes metadata and
  never reads content implicitly. NativeUpload's default picker uses this API.
- `NativeUploadCustomRequestOptions.request` provides a token-bound
  `NativeUploadRequestHandle`. Progress, commit, finish, failure and async
  cancellation decisions are terminally guarded. `Committing` remains active
  but is not cancellable, and an accepted cancellation is distinct from file
  removal.

## Licensing

The Apache-2.0 project license covers NativeUI library code. The bundled HTTP
status artwork remains CC-BY-4.0 Twemoji content; attribution is packaged in
`files/licenses/twemoji-result.txt`.

## Author

@author ltty

# Module NativeUI Desktop Window v0.3 API

Desktop-only NativeUI window chrome for Compose Desktop. The artifact provides
an undecorated `NativeWindow`, a reusable `NativeWindowTitleBar`, draggable title
regions, minimize/maximize/restore/close/fullscreen controls, and configurable
resize hit areas.

`NativeWindow` owns the `NativeTheme` wrapper, accepts the caller's
`WindowState`, and applies the configured minimum size. Setting
`resizable = false` also removes the maximize/restore control and disables
double-click maximize. Use
`nativeDesktopWindowCapabilities()` for a non-invasive description of the
current Windows, macOS, X11, Wayland, or unknown platform behavior.

## Platform behavior

- Resize and dragging use Compose Desktop's undecorated window resizer and
  `WindowDraggableArea` implementations.
- Windows and Linux/X11 support the full best-effort control set. Native snap
  layouts and platform shadows remain window-manager responsibilities.
- Wayland compositors can deny global pointer coordinates. Edge resize or
  dragging then degrades without changing application state.
- macOS does not expose per-window dock icons and may apply its own fullscreen
  transition and Spaces behavior. NativeUI controls remain available, but do
  not emulate the system traffic-light menu.

## Author

@author ltty

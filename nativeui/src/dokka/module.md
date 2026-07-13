# Module NativeUI v0.3 API

NativeUI is a Compose Multiplatform component library that follows Naive UI's
public semantics while using Compose-native state, slot and controller patterns.

## API Mapping

- Naive UI props map to Kotlin parameters and data classes.
- Naive UI slots map to `@Composable` lambda parameters.
- Naive UI methods map to controller or state holder APIs.
- Browser-only DOM props are either omitted or documented as compatibility
  differences in the demo API table and project docs.
- Component version is exposed by `xyz.labmem.compose.nativeui.core.NativeUiVersion`.

## Author

@author ltty

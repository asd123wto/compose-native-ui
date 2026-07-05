# NativeUI AI Usage Guide

This document is for AI agents and downstream Compose Desktop projects that
need to use NativeUI accurately without reading the full source first.

Current component version: `v0.1`

## Compatibility Baseline

`v0.1.0` is built and verified with:

| Item | Version |
| --- | --- |
| Kotlin | `2.2.20` |
| Compose Multiplatform | `1.11.0` |
| JVM / JDK | `21` |
| Gradle Wrapper | `9.4.1` |

Downstream Compose Desktop projects should use Kotlin, Compose Multiplatform and
JDK versions no older than the versions above. Kotlin Multiplatform artifacts
carry Kotlin metadata, so older Kotlin compilers may fail to resolve NativeUI.

## Dependency

For downstream projects after the artifact is published to Maven Central, use
the Maven artifact:

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("xyz.labmem.compose:nativeui:0.1.0")
    implementation("xyz.labmem.compose:nativexicons:0.1.0") // optional xicons resources
    implementation("xyz.labmem.compose:nativetwemoji:0.1.0") // optional Twemoji resources
}
```

Inside this repository, demo and component development can still use
`implementation(project(":nativeui"))`.

The public dependency coordinates are the root Kotlin Multiplatform artifacts.
Gradle metadata resolves the Compose Desktop target variants automatically, so
downstream projects normally should not depend on `nativeui-desktop`,
`nativexicons-desktop` or `nativetwemoji-desktop` directly.

The component version is exposed from the library:

```kotlin
import xyz.labmem.compose.nativeui.core.NativeUiVersion

val versionLabel = NativeUiVersion.DISPLAY_VERSION // v0.1
```

## Required Theme Wrapper

Wrap app content with `NativeTheme` or `NativeConfigProvider`.

```kotlin
import xyz.labmem.compose.nativeui.theme.NativeTheme

NativeTheme {
    AppContent()
}
```

Use `NativeConfigProvider` when you need locale, default props or token
overrides.

```kotlin
import xyz.labmem.compose.nativeui.theme.NativeComponentDefaults
import xyz.labmem.compose.nativeui.theme.NativeConfig
import xyz.labmem.compose.nativeui.theme.NativeConfigProvider
import xyz.labmem.compose.nativeui.theme.NativeLocale

NativeConfigProvider(
    config = NativeConfig(
        locale = NativeLocale.enUS(),
        componentDefaults = NativeComponentDefaults(),
    ),
) {
    AppContent()
}
```

## Imports

Most components live in:

```kotlin
import xyz.labmem.compose.nativeui.components.*
```

Common sizes and shared core types live in:

```kotlin
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
```

Theme and config types live in:

```kotlin
import xyz.labmem.compose.nativeui.theme.*
```

## API Mapping Rules

- Naive UI props map to Kotlin parameters.
- Naive UI slots map to `@Composable` lambda parameters.
- Naive UI methods map to controller or state holder APIs.
- Browser-only props such as DOM selectors, HTML tag names and CSS class hooks
  are not reliable in Compose Desktop; use explicit state, `Modifier`, slots and
  NativeUI desktop utilities instead.
- Do not invent stringly typed props. Prefer the enum/data class already exposed
  by the component.
- Check the demo API table first, then generated Dokka if unsure.

## Buttons

```kotlin
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeButtonType
import xyz.labmem.compose.nativeui.core.NativeSize

NativeButton(
    text = "Save",
    type = NativeButtonType.Primary,
    size = NativeSize.Medium,
    onClick = { save() },
)
```

Use `icon = { ... }` for icon content and `content = { ... }` for custom row
content. Compose Desktop ignores HTML-only concepts such as `tagName`.

## Text Input

```kotlin
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import xyz.labmem.compose.nativeui.components.NativeTextField
import xyz.labmem.compose.nativeui.core.NativeStatus

var name by remember { mutableStateOf("") }

NativeTextField(
    value = name,
    onValueChange = { name = it },
    placeholder = "Name",
    clearable = true,
    status = if (name.isBlank()) NativeStatus.Warning else null,
)
```

Use `rememberNativeInputController()` when you need focus, blur or clear as a
method-like API.

## Select

```kotlin
import androidx.compose.runtime.*
import xyz.labmem.compose.nativeui.components.NativeSelect
import xyz.labmem.compose.nativeui.components.NativeSelectOption

var value by remember { mutableStateOf<String?>(null) }
val options = listOf(
    NativeSelectOption(label = "Alpha", value = "alpha"),
    NativeSelectOption(label = "Beta", value = "beta"),
)

NativeSelect(
    options = options,
    value = value,
    onValueChange = { value = it },
    clearable = true,
    filterable = true,
)
```

Use `multiple = true`, `values` and `onValuesChange` for multi-select.

## Data Table

```kotlin
import xyz.labmem.compose.nativeui.components.NativeDataTable
import xyz.labmem.compose.nativeui.components.NativeDataTableColumn

data class UserRow(val id: Int, val name: String, val age: Int)

val rows = listOf(UserRow(1, "Ada", 36), UserRow(2, "Linus", 55))
val columns = listOf(
    NativeDataTableColumn<UserRow>(
        key = "name",
        title = "Name",
        value = { it.name },
    ),
    NativeDataTableColumn<UserRow>(
        key = "age",
        title = "Age",
        value = { it.age },
        sortable = true,
    ),
)

NativeDataTable(
    data = rows,
    columns = columns,
)
```

Do not assume horizontal virtual column clipping is implemented. `virtualScrollX`
and `virtualScrollHeader` are compatibility parameters in v0.1.

## Modal

```kotlin
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeButtonType
import xyz.labmem.compose.nativeui.components.NativeModal

var show by remember { mutableStateOf(false) }

NativeButton(
    text = "Open",
    type = NativeButtonType.Primary,
    onClick = { show = true },
)

NativeModal(
    show = show,
    title = "Confirm",
    positiveText = "OK",
    negativeText = "Cancel",
    onUpdateShow = { show = it },
    onPositiveClick = { true },
) {
    Text("Continue?")
}
```

For click-origin scale animation, wrap the application layer with
`NativeModalPointerTracker`. The demo app already does this.

## Message And Notification

Create and own host state near the screen root.

```kotlin
import xyz.labmem.compose.nativeui.components.NativeMessageHostState
import xyz.labmem.compose.nativeui.components.NativeMessageItem
import xyz.labmem.compose.nativeui.components.NativeMessageType
import xyz.labmem.compose.nativeui.components.NativeMessageViewport

val messages = remember { NativeMessageHostState() }

NativeMessageViewport(
    messages = messages.items,
    onDismiss = messages::destroy,
)

messages.create(
    NativeMessageItem(
        type = NativeMessageType.Success,
        content = "Saved",
    ),
)
```

Use the discrete API helpers when the call site is outside the composable tree.

## Scroll, Anchor, Affix, BackTop

NativeUI uses explicit Compose state instead of browser selectors.

```kotlin
import androidx.compose.foundation.rememberScrollState
import xyz.labmem.compose.nativeui.components.NativeAnchor
import xyz.labmem.compose.nativeui.components.NativeAnchorHost
import xyz.labmem.compose.nativeui.components.NativeAnchorTarget
import xyz.labmem.compose.nativeui.components.rememberNativeAnchorState

val scrollState = rememberScrollState()
val anchorState = rememberNativeAnchorState(scrollState)

NativeAnchorHost(state = anchorState) {
    NativeAnchorTarget("basic") {
        BasicSection()
    }
}

NativeAnchor(state = anchorState) {
    link("Basic", "#basic")
}
```

Use the same `ScrollState` for the scroll container and the component state.
Do not pass browser selector strings.

## External Links

Use NativeUI's desktop link utility instead of direct `Desktop.browse`.

```kotlin
import xyz.labmem.compose.nativeui.core.NativeDesktopLinks

NativeDesktopLinks.openExternalLink("https://anyway.fm/")
```

This is more reliable across Linux desktop handlers and matches the demo.

## Theme Overrides

Use `NativeComponentThemeOverrides` to override token groups.

```kotlin
import xyz.labmem.compose.nativeui.theme.NativeComponentThemeOverrides
import xyz.labmem.compose.nativeui.theme.NativeConfig
import xyz.labmem.compose.nativeui.theme.NativeConfigProvider
import xyz.labmem.compose.nativeui.theme.NativeThemeOverrides

NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                button = { tokens ->
                    tokens.copy(
                        overlayAccentHoverAlpha = 0.20f,
                    )
                },
            ),
        ),
    ),
) {
    AppContent()
}
```

When adding a new component token, update the token data class, merge chain,
`NativeSemanticTokens.applyOverrides()` and `buildSemanticTokens()`.

## AI Checklist

- Read `docs/DEVELOPMENT_BASELINE.md` and `docs/DEVELOPMENT_MEMORY.md` before
  changing this repository.
- Compare local Naive UI source under `/mnt/public/project/github/naive-ui`
  before changing behavior or visuals.
- Update component code, demo examples, API tables and zh-CN/en-US i18n in the
  same change.
- Prefer controller/state holder APIs for methods.
- Prefer slots for custom content.
- Prefer `NativeSize`, `NativeStatus`, enums and data classes over raw strings.
- Do not add fake DOM APIs for browser-only features.
- Run `:nativeui:compileKotlinDesktop`, `:demo:compileKotlinDesktop`,
  `:nativeui:dokkaGenerate`, `desktopTest` and `git diff --check` for release
  acceptance.

## Known v0.1 Differences

- Equation is not implemented.
- DataTable horizontal virtual column clipping is not implemented.
- Config Provider does not implement browser DOM class or detached-node behavior.
- Browser hash, selector and element lookup APIs are replaced by explicit
  Compose state.
- Some Dokka pages may show unresolved Compose external types unless Dokka
  external documentation links/classpath are further tuned.

# NativeUI AI Usage Guide

This guide is for AI agents working inside downstream Compose Multiplatform apps that
only depend on the published NativeUI artifacts. It is intentionally
self-contained: do not assume the downstream project has this repository, demo
source, or generated Dokka available.

Current component version: `v0.4` (`0.4.0` Maven coordinates)

## Dependency

Use the root Kotlin Multiplatform artifacts. Gradle metadata resolves the
matching Desktop, Android, or Web/Wasm variants automatically. A repository
entry is only usable after it actually serves `0.4.0`; a source checkout and
Maven Local verification do not publish anything to Maven Central.

```kotlin
repositories {
    // Required when validating artifacts built from this checkout.
    mavenLocal()
    // Android and Compose Android dependencies resolve here.
    google()
    // Use after the release has been verified in Maven Central.
    mavenCentral()
    // Or add the organization's real release repository here.
    // maven("https://example.invalid/releases")
}

dependencies {
    implementation("xyz.labmem.compose:nativeui:0.4.0")
    implementation("xyz.labmem.compose:nativeui-debug:0.4.0") // optional Inspector and DevTools
    implementation("xyz.labmem.compose:nativexicons:0.4.0") // optional icon resources
    implementation("xyz.labmem.compose:nativetwemoji:0.4.0") // optional direct Twemoji assets
}
```

For a production application, remove `mavenLocal()` and keep only repositories
where the exact version is confirmed to exist. Do not emit a Maven Central-only
configuration merely because this guide contains Maven coordinates. The
repository's release process and [PUBLISHING.md](PUBLISHING.md) define how to
make the coordinates public.

For a Web/Wasm target, keep the dependency declarations above as Maven
coordinates only. The published `nativeui-wasm-js` KLIB carries its required
NPM metadata, including `intl-messageformat`; Kotlin Multiplatform extracts it
and installs it during the consumer's browser distribution build. Do not add a
second `implementation(npm("intl-messageformat", ...))` unless the application
uses that package independently. The consumer must use a compatible Kotlin/Wasm
toolchain and have access to its configured NPM registry or package cache.

Do not depend on `nativeui-desktop`, `nativexicons-desktop`, or
`nativetwemoji-desktop` directly unless you are debugging Gradle metadata.

Minimum verified dependency baseline:

| Item | Minimum verified version |
| --- | --- |
| Kotlin | `2.3.20` |
| Compose Multiplatform | `1.11.0` |
| JVM / JDK toolchain | `21` |
| Gradle Wrapper | `9.4.1` |

Older Kotlin compilers may fail because the artifacts contain Kotlin metadata.

Platform support summary:

| Module | Desktop | Android | Web/Wasm |
| --- | --- | --- | --- |
| `nativeui` | Full reference target for the current NativeUI surface. | Common components compile and the Android demo builds; bitmap/SVG image loading, lightweight image preview and image download work for HTTP/HTTPS, `file:`, `content://` and local paths after installing Android bridges. External links, system notifications, ColorPicker native preview, and Upload file picking use Android bridges. Upload default open supports `content://` and http(s), and default save can write readable `content://`, `file:` and local path sources to Downloads/NativeUI. NativeUI does not expose an Image share action; applications can add one through `renderToolbar` and their own Android share intent. Drawer, Modal, and Popover-family shadows use platform elevation approximations that honor the configured theme shadow color. | Common components compile and the Wasm demo distribution builds; bitmap images load through browser fetch/decode and SVG sources rasterize through Skiko for HTTP/HTTPS, data, same-origin absolute and relative URLs. Image preview uses a lightweight overlay, ColorPicker preview uses the browser color input, Upload can use the browser file input picker, default Upload save triggers a browser download, and default Upload open launches a new tab. Drawer, Modal, and Popover-family overlays use cached multi-layer Skia shadows. Some host integrations are still bridge points. |
| `nativeui-debug` | Optional Inspector registry, bounds overlay, sampled statistics, and Native DevTools. | Same common protocol and DevTools; touch selection uses Compose pointer input. | Same common protocol and DevTools; browser developer tools remain separate. |
| `nativeui-desktop-window` | Desktop-only undecorated `NativeWindow`, title bar, controls, and best-effort edge resize. | Not available. | Not available. |
| `nativexicons` | Packaged SVG registry and painter support. `NativeXIconsBootstrap` is an optional desktopMain cache-extraction optimization; classpath resources work without it. | Packaged SVG registry is available. `rememberNativeXIconPainter()` loads the bundled SVG asynchronously and rasterizes it through AndroidSVG, so it can be `null` during the first composition or when a resource fails to decode. | Packaged SVG registry is available. `rememberNativeXIconPainter()` loads the bundle through Compose resources and renders asynchronously through Skiko SVGDOM. |
| `nativetwemoji` | Optional direct Twemoji asset registry and painter support. `NativeTwemojiBootstrap` is an optional desktopMain cache-extraction optimization; classpath resources work without it. | Packaged Twemoji registry is available. `rememberNativeTwemojiPainter()` loads the bundled SVG asynchronously and rasterizes it through AndroidSVG, so it can be `null` during the first composition or when a resource fails to decode. | Packaged Twemoji registry is available. `rememberNativeTwemojiPainter()` loads the bundle through Compose resources and renders asynchronously through Skiko SVGDOM. `NativeResult` does not require this module. |

## Imports

```kotlin
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.*
import xyz.labmem.compose.nativeui.i18n.*
import xyz.labmem.compose.nativeui.inspection.*
import xyz.labmem.compose.nativeui.theme.*
import xyz.labmem.compose.nativeui.debug.* // only when nativeui-debug is present
```

Desktop source sets may additionally import the optional window artifact:

```kotlin
import xyz.labmem.compose.nativeui.window.*
```

Optional icon and emoji modules:

```kotlin
import xyz.labmem.compose.nativexicons.*
import xyz.labmem.compose.nativetwemoji.*
```

Most examples also need ordinary Compose imports. Add only the imports used by
the specific screen; this compact set covers the examples below:

```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
```

## Minimal Three-Target Host Setup

NativeUI belongs in a shared `commonMain` UI module. Select the targets your
application ships; the following dependency block is valid when the module has
Desktop, Android, and Wasm targets. Keep the optional resource dependencies
only when the application calls their APIs.

```kotlin
// build.gradle.kts of the shared KMP UI module
plugins {
    kotlin("multiplatform") version "2.3.20"
    id("com.android.kotlin.multiplatform.library") version "9.0.0"
    id("org.jetbrains.compose") version "1.11.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.20"
}

kotlin {
    jvm("desktop")
    // Configure the Android target with the Android application or KMP library
    // plugin used by the host project.
    androidLibrary {
        namespace = "example.app.shared"
        compileSdk = 36
        minSdk = 24
        androidResources.enable = true
    }
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "app.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation("xyz.labmem.compose:nativeui:0.4.0")
            // Add only when this module directly renders their resources.
            implementation("xyz.labmem.compose:nativexicons:0.4.0")
            implementation("xyz.labmem.compose:nativetwemoji:0.4.0")
        }
        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation("xyz.labmem.compose:nativeui-desktop-window:0.4.0") // optional window UI
        }
    }
}
```

Use the Android KMP library DSL above for a shared library. A traditional
Android application can instead use its normal `com.android.application` plus
`androidTarget()` setup and depend on the same common UI module. The repository
configuration from the Dependency section must be present in both project and
plugin resolution where the host build needs it.

The Android application module that owns `ComponentActivity` also needs the
Activity Compose bridge used by the host template. With the Compose plugin
applied to that app module, the verified minimum is:

```kotlin
// Android application module build.gradle.kts
dependencies {
    implementation(project(":shared"))
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation(compose.runtime)
    implementation(compose.foundation)
    implementation(compose.material3)
    implementation(compose.ui)
}
```

The host examples below mount the same shared `AppContent`. Replace this small
root with the application screen/router, but keep it in `commonMain` so all
three hosts exercise the same NativeUI composition.

```kotlin
@Composable
fun AppContent() {
    NativeButton(
        text = "NativeUI is ready",
        onClick = {},
    )
}
```

### Desktop Host

The smallest Desktop host is a regular Compose Desktop window. `NativeTheme`
must sit inside `Window`, because its Material/theme locals belong to the
window composition.

```kotlin
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import xyz.labmem.compose.nativeui.theme.NativeTheme

fun main() = application {
    Window(
        title = "My NativeUI App",
        onCloseRequest = ::exitApplication,
    ) {
        NativeTheme {
            AppContent()
        }
    }
}
```

The optional Desktop window artifact wraps the same theme setup and supplies an
undecorated NativeUI title bar. Do not place this JVM-only dependency in
`commonMain`, Android, or Wasm source sets.

```kotlin
import androidx.compose.ui.window.application
import xyz.labmem.compose.nativeui.window.NativeWindow

fun main() = application {
    NativeWindow(
        title = "My NativeUI App",
        onCloseRequest = ::exitApplication,
    ) {
        AppContent()
    }
}
```

`NativeWindow` owns `NativeTheme`, synchronizes the supplied `WindowState`, and
provides minimize, maximize/restore, fullscreen, close, draggable-title, and
double-click-title behavior. `NativeWindowDefaults` supplies `TitleBarHeight`,
`ResizerThickness`, `MinimumSize`, and theme-derived `titleBarColors()`.
Use `NativeWindowTitleBarColors` when a title bar needs explicit background,
border, title, control, control-hover, or close-hover colors.

`nativeDesktopWindowCapabilities()` is a non-invasive description, not a
native feature probe. It returns `NativeDesktopWindowCapabilities` with the
resolved `NativeDesktopPlatform`, booleans for draggable regions, edge resize,
fullscreen and native snap layouts, plus an optional `bestEffortReason`.

```kotlin
import xyz.labmem.compose.nativeui.window.NativeDesktopPlatform
import xyz.labmem.compose.nativeui.window.nativeDesktopWindowCapabilities

val windowCapabilities = nativeDesktopWindowCapabilities()
val canOfferFullscreen = windowCapabilities.fullscreen
val platformNote = when (windowCapabilities.platform) {
    NativeDesktopPlatform.Windows -> "Windows manages snap and shadows"
    NativeDesktopPlatform.MacOS -> "macOS manages Spaces and fullscreen transitions"
    NativeDesktopPlatform.LinuxX11 -> "The X11 window manager controls snap and shadows"
    NativeDesktopPlatform.LinuxWayland -> "The compositor may reject global drag coordinates"
    NativeDesktopPlatform.Unknown -> "Use a regular decorated window"
}
```

The platform enum is deliberately coarse. Linux defaults to `LinuxX11` unless
`XDG_SESSION_TYPE` is `wayland`; an unclassified OS is `Unknown`. Reported
draggable-region, edge-resize, and fullscreen support is `false` for `Unknown`.
`nativeSnapLayouts` is currently always `false`: Native Windows snap-layout
menus, platform shadows, macOS traffic-light menus, and Wayland compositor
decisions are not emulated.

`NativeWindowTitleBar` can instead be embedded in a caller-managed undecorated
`Window`. The caller then owns `NativeTheme`, window state, minimum-size policy,
content layout, and the undecorated resize thickness.

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowDecoration
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import xyz.labmem.compose.nativeui.theme.NativeTheme
import xyz.labmem.compose.nativeui.window.NativeWindowDefaults
import xyz.labmem.compose.nativeui.window.NativeWindowTitleBar

@OptIn(ExperimentalComposeUiApi::class)
fun main() = application {
    val state = rememberWindowState()
    Window(
        title = "My NativeUI App",
        state = state,
        onCloseRequest = ::exitApplication,
        decoration = WindowDecoration.Undecorated(
            resizerThickness = NativeWindowDefaults.ResizerThickness,
        ),
    ) {
        NativeTheme {
            Column(Modifier.fillMaxSize()) {
                NativeWindowTitleBar(
                    title = "My NativeUI App",
                    state = state,
                    onCloseRequest = ::exitApplication,
                    colors = NativeWindowDefaults.titleBarColors(),
                )
                AppContent()
            }
        }
    }
}
```

Setting `resizable = false` also removes the maximize/restore control, disables
double-click-title maximize, and disables edge resize. Do not add a separate
maximize affordance unless the caller intentionally owns that window-state
policy.

### Android Host And Bridges

Install Android bridges from an active `ComponentActivity` in `onCreate`, not
from a composable. Reinstalling during a newly created Activity replaces any
stale Activity reference after configuration change or process recreation.
The returned handles provide `uninstall()` for an intentional application
teardown only; never install/uninstall them on every recomposition.

```kotlin
package example.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import xyz.labmem.compose.nativeui.components.NativeAndroidColorPickerBridge
import xyz.labmem.compose.nativeui.components.NativeAndroidImageBridge
import xyz.labmem.compose.nativeui.components.NativeAndroidSystemNotificationBridge
import xyz.labmem.compose.nativeui.components.NativeAndroidUploadBridge
import xyz.labmem.compose.nativeui.core.LocalNativeExternalUriHandler
import xyz.labmem.compose.nativeui.core.NativeAndroidExternalUriHandler
import xyz.labmem.compose.nativeui.theme.NativeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Pass the live Activity, rather than applicationContext, for UI work.
        NativeAndroidColorPickerBridge(this)
        NativeAndroidImageBridge(this)
        NativeAndroidSystemNotificationBridge(this)
        NativeAndroidUploadBridge(this)

        setContent {
            CompositionLocalProvider(
                LocalNativeExternalUriHandler provides NativeAndroidExternalUriHandler(this@MainActivity),
            ) {
                NativeTheme {
                    AppContent()
                }
            }
        }
    }
}
```

`NativeAndroidColorPickerBridge` needs a live Activity for its dialog. Prefer a
live Activity for `NativeAndroidSystemNotificationBridge` as well; its Android
13+ permission prompt is hosted by a library-owned transparent Activity.
`NativeAndroidUploadBridge` has a library-owned
transparent picker Activity fallback for an application Context, but installing
it from the live host Activity gives the normal launch path. `NativeAndroidImageBridge`
only needs an application Context for image downloads, so passing the Activity
above is a convenient common setup.

Add permissions only for the features actually used:

```xml
<!-- AndroidManifest.xml -->
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <!-- Required only for remote HTTP/HTTPS images, uploads, or application requests. -->
    <uses-permission android:name="android.permission.INTERNET" />
    <!-- Required for system notifications on Android 13+ (API 33+). -->
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application />
</manifest>
```

The NativeUI AAR contributes its upload picker Activity. Do not add a duplicate
picker Activity declaration to the host manifest. Handle notification denial or
unsupported results from `NativeSystemNotificationManager` in application UI.

Prefer HTTPS for every remote image, upload, and application URL. Android 9+
blocks cleartext `http://` by default, so an intentional development or legacy
HTTP endpoint needs an explicit, narrowly scoped Network Security Config rather
than assuming `INTERNET` permits it:

```xml
<!-- AndroidManifest.xml: reference only the domains that truly need HTTP. -->
<application android:networkSecurityConfig="@xml/network_security_config" />
```

```xml
<!-- res/xml/network_security_config.xml -->
<network-security-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="true">dev.example.test</domain>
    </domain-config>
</network-security-config>
```

### Web/Wasm Host

`ComposeViewport` needs a real container with the supplied id before `main`
runs. The JavaScript filename in `index.html` must match the Webpack output
name configured above.

```kotlin
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import xyz.labmem.compose.nativeui.theme.NativeTheme

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(viewportContainerId = "root") {
        NativeTheme {
            AppContent()
        }
    }
}
```

```html
<!doctype html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>My NativeUI App</title>
  <style>
    html, body, #root { width: 100%; height: 100%; margin: 0; overflow: hidden; }
  </style>
</head>
<body>
  <div id="root"></div>
  <script src="app.js"></script>
</body>
</html>
```

Browser-loaded images, SVGs, and application locale files must be same-origin
or served with suitable CORS headers. An HTTPS page cannot fetch insecure
`http://` assets because browsers block mixed content, so use HTTPS or proxy the
resource through the application's origin. Browser notifications require HTTPS
or `localhost` plus a user gesture for the permission request; treat denied and
unsupported outcomes as normal control flow. Fetch Web locale JSON
asynchronously and call `NativeI18nRegistry.registerJson`; Web/Wasm must never
call the synchronous `NativeI18nRuntime.loadResource`, `loadResources`, or
`loadFile` APIs.

## Required Root Setup

Wrap every application root with `NativeTheme`. Use `NativeConfigProvider` only
inside that root for a subtree override; a root-only provider starts from the
static light fallback and bypasses `NativeTheme`'s system-dark selection.

```kotlin
NativeTheme {
    AppContent()
}
```

Pass root configuration directly to `NativeTheme` when changing locale, defaults,
or theme overrides.

```kotlin
NativeTheme(
    config = NativeConfig(
        locale = NativeLocale.enUS(),
        componentDefaults = NativeComponentDefaults(
            button = NativeButtonDefaults(size = NativeSize.Medium),
            input = NativeInputDefaults(clearable = true),
            autoComplete = NativeAutoCompleteDefaults(clearable = true),
        ),
        themeOverrides = NativeThemeOverrides(
            paletteOverrides = NativePaletteOverrides(primary = Color(0xFF18A058)),
        ),
    ),
) {
    AppContent()
}
```

## Theme, Defaults, And Local Configuration

`NativeTheme` creates the root NativeUI and Material theme. Use it once near the
application root. `NativeConfigProvider` is for a subtree that intentionally
needs a locale, default, or token difference; it is not a replacement for
ordinary per-component parameters.

```kotlin
NativeTheme(
    darkTheme = useDarkTheme,
    config = NativeConfig(
        componentDefaults = NativeComponentDefaults(
            button = NativeButtonDefaults(size = NativeSize.Medium),
            input = NativeInputDefaults(clearable = true),
            descriptions = NativeSizeComponentDefaults(size = NativeSize.Small),
        ),
        themeOverrides = NativeThemeOverrides(
            paletteOverrides = NativePaletteOverrides(
                primary = Color(0xFF0F766E),
                primaryHover = Color(0xFF0D9488),
            ),
            componentThemeOverrides = NativeComponentThemeOverrides(
                button = { tokens ->
                    tokens.copy(
                        defaultSolidBackground = tokens.defaultSolidBackground.copy(
                            hover = Color(0x140F766E),
                        ),
                    )
                },
            ),
        ),
    ),
) {
    AppContent()
}
```

Use `NativeConfigProvider` to scope a purposeful exception. Its merge rules are
important: a non-null `palette`, `metrics`, `motion`, `locale`, or
`codeHighlighter` replaces the parent value. `NativeThemeOverrides` and
`NativeComponentDefaults` merge field by field. Palette/metrics/motion
overrides apply first, semantic component tokens are then rebuilt from the
resolved palette, and each `NativeComponentThemeOverrides` transformer runs
last. Do not manually merge a parent token object in application code.

```kotlin
NativeConfigProvider(
    config = NativeConfig(
        componentDefaults = NativeComponentDefaults(
            input = NativeInputDefaults(bordered = false),
        ),
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                input = { it.copy(focusRing = Color(0x660EA5E9)) },
            ),
        ),
    ),
) {
    SettingsPanel()
}
```

`NativeThemeDefaults` is read-only CompositionLocal state. Read
`NativeThemeDefaults.config`, `palette`, `metrics`, `motion`, `semantic`,
`componentDefaults`, or `locale` only from a `@Composable` function. Never
cache these values in a singleton, ViewModel, or non-composable default
argument; doing so loses theme and locale updates.

```kotlin
@Composable
fun ThemedStatusText() {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    Text(locale.loadingText, color = palette.primary)
}
```

### Theme API And Token Contract

- Root/config: `NativeTheme`, `NativeConfigProvider`, `NativeConfig`,
  `NativeResolvedConfig`, `NativeThemeDefaults`, `NativeLocale`, and
  `NativeDateLocale`.
- Base models: `NativePalette`, `NativeMetrics`, `NativeMotion`,
  `NativeInteractionColors`, `NativeLightPalette`, and `NativeDarkPalette`.
  Supply a complete `NativePalette`, `NativeMetrics`, or `NativeMotion` only
  when creating an application-owned design system. For a small adjustment,
  prefer `NativePaletteOverrides`, `NativeMetricsOverrides`, or
  `NativeMotionOverrides`.
- Override models: `NativeThemeOverrides`, `NativePaletteOverrides`,
  `NativeMetricsOverrides`, `NativeMotionOverrides`, and
  `NativeComponentThemeOverrides`. `NativePaletteOverrides` accepts optional
  body/card/border/text/primary/status/shadow colors; `NativeMetricsOverrides`
  accepts the four radius and four control-height values; `NativeMotionOverrides`
  accepts fast/mid/slow durations in milliseconds.
- Default models: `NativeComponentDefaults`, `NativeButtonDefaults`,
  `NativeInputDefaults`, `NativeAutoCompleteDefaults`, `NativeSelectDefaults`,
  `NativeTagDefaults`, `NativeTabsDefaults`, `NativeDialogDefaults`,
  `NativeMessageDefaults`, `NativeNotificationDefaults`, `NativeMenuDefaults`,
  `NativeTransferDefaults`, `NativeDropdownDefaults`, `NativeFormDefaults`,
  `NativeCardDefaults`, `NativeSkeletonDefaults`, `NativeAvatarDefaults`,
  `NativeSizeComponentDefaults`, and `NativeDynamicInputDefaults`.
  `NativeComponentDefaults` fields are `button`, `input`, `autoComplete`,
  `select`, `tag`, `tabs`, `dialog`, `message`, `notification`, `menu`,
  `transfer`, `dropdown`, `form`, `checkbox`, `radio`, `switch`, `slider`,
  `dynamicInput`, `dynamicTags`, `inputOtp`, `colorPicker`, `rate`,
  `descriptions`, `card`, `skeleton`, and `avatar`.

Every semantic token model is immutable. Do not instantiate a large token type
just to change one field. Use the corresponding transformer and `copy`, as in
the examples above. Token models are advanced style API, not normal component
state; component parameters remain the preferred way to alter one instance.

Token catalog, grouped by target component:

- Foundation: `NativeButtonToneTokens`, `NativeButtonTokens`,
  `NativeInputTokens`, `NativeSelectTokens`, `NativeTagTypeTokens`,
  `NativeTagTokens`, `NativeDropdownTokens`, `NativeMenuTokens`,
  `NativeSwitchTokens`, `NativeSliderTokens`, `NativeCheckboxTokens`,
  `NativeRadioTokens`, `NativeRateTokens`, and `NativeTabsTokens`.
- Feedback and overlays: `NativeMessageTypeTokens`, `NativeMessageTokens`,
  `NativeNotificationTypeTokens`, `NativeNotificationTokens`,
  `NativeDialogTokens`, `NativeModalTokens`, `NativeDrawerTokens`,
  `NativePopoverTokens`, `NativeTooltipTokens`, `NativePopconfirmTokens`,
  `NativeSplitTokens`, `NativeLoadingBarTokens`, and `NativeAlertToneTokens` /
  `NativeAlertTokens`.
- Data, media, and navigation: `NativeTreeTokens`, `NativeTransferTokens`,
  `NativeUploadTokens`, `NativeScrollbarTokens`, `NativeCardTokens`,
  `NativeSkeletonTokens`, `NativeCarouselTokens`, `NativeCodeTokens`,
  `NativeLogTokens`, `NativeQRCodeTokens`, `NativeCalendarTokens`,
  `NativePaginationTokens`, `NativeTableTokens`, `NativeDataTableTokens`,
  `NativeCollapseTokens`, `NativeListTokens`, `NativeBadgeTokens`,
  `NativeResultTokens`, `NativeProgressTokens`, and `NativeHeatmapTokens`.
- Content and navigation presentation: `NativeGradientTextToneTokens`,
  `NativeGradientTextTokens`, `NativeHighlightTokens`,
  `NativePageHeaderTokens`, `NativeWatermarkTokens`, `NativeBackTopTokens`,
  `NativeFloatButtonTokens`, `NativeBreadcrumbTokens`, `NativeAnchorTokens`,
  `NativeAvatarTokens`, `NativeDividerTokens`, `NativeThingTokens`,
  `NativeDescriptionsTokens`, `NativeStatisticTokens`,
  `NativeTimelineToneTokens`, `NativeTimelineTokens`,
  `NativeStepsStatusTokens`, `NativeStepsTokens`, `NativeTypographyTokens`,
  and the aggregate `NativeSemanticTokens`.

`NativeDateLocale.zhCN()`, `NativeDateLocale.enUS()`, and
`NativeDateLocale.fromJson(localeTag, json)` are the date/time projection of an
`NativeI18nBundle`. In normal applications construct `NativeLocale` with
`NativeLocale.zhCN()`, `NativeLocale.enUS()`, `NativeLocale.forLocaleTag(tag)`,
or `NativeLocale.fromJson(tag, json)` and pass it through `NativeConfig`.

## Internationalization And Custom Locale Data

NativeUI's shipped Chinese and English fallbacks work without a startup load.
Use `NativeI18nRegistry` when an application supplies a locale bundle or
overrides messages. JSON objects are flattened to dot keys: the `name` field
sets the locale tag when present, and `{ "orders": { "summary": "..." } }`
becomes `orders.summary`.

```kotlin
private const val EnglishApplicationJson = """
{
  "name": "en-US",
  "orders": {
    "summary": "{count, plural, =0 {No orders} one {# order} other {# orders}}"
  }
}
"""

@Composable
fun LocalizedApp() {
    var locale by remember { mutableStateOf(NativeLocale.zhCN()) }

    LaunchedEffect(Unit) {
        NativeI18nRegistry.registerJson(
            localeTag = "en-US",
            json = EnglishApplicationJson,
            namespace = NativeI18nNamespaces.Application,
        )
        locale = NativeLocale.forLocaleTag("en-US")
    }

    NativeTheme(config = NativeConfig(locale = locale)) {
        OrdersScreen()
    }
}

@Composable
fun OrdersSummary(count: Int) {
    val text = NativeThemeDefaults.locale.t(
        key = "orders.summary",
        args = mapOf("count" to count),
        fallback = "$count orders",
    )
    Text(text)
}
```

`NativeI18nRegistry.register(bundle, replace)`, `registerJson(localeTag, json,
namespace, replace)`, `bundle(localeTag)`, `availableLocaleTags()`, and
`clear()` are global registry operations. Register application data during app
bootstrap or a controlled `LaunchedEffect`, not in every recomposition.
Registration uses `(localeTag, namespace)` identity: `replace = true` replaces
the existing bundle in that namespace; `false` preserves it. Resolution starts
with NativeUI fallback strings, then applies registered default-locale bundles,
then exact-locale bundles. `clear()` is primarily for tests or a full app reset.

Use `NativeI18nBundle.fromJson`, `message(key, args, fallback)`, and
`withMessages(overrides)` for a single bundle. `NativeI18nBundle.localeTag`,
`messages`, and `namespace` are immutable data. `NativeI18n` is a collection of
bundles with `bundle(localeTag)` and `default()`. `NativeI18nBundles.zhCN`,
`enUS`, and `forLocaleTag` expose resolved built-in/registered bundles.
`NativeI18nLoadResult(loaded, errors)` reports synchronous loading and has
`successful` plus `operator plus`; `NativeI18nNamespaces.NativeUi` and
`NativeI18nNamespaces.Application` are the standard namespaces.

Prefer `NativeLocale.t` or `NativeI18nBundle.message` for UI. Use
`NativeMessageFormat.format(pattern, args, localeTag)` directly only for a
non-UI formatter integration. It supports named arguments and ICU-style plural
and select patterns. Keep an `other` branch and a visible fallback because a
malformed pattern intentionally returns the original pattern/fallback rather
than crashing a screen.

```kotlin
val title = NativeMessageFormat.format(
    pattern = "{role, select, admin {Administrator} other {Member}}",
    args = mapOf("role" to role),
    localeTag = "en-US",
)
```

Platform loading rules are not interchangeable:

- Desktop and Android: `NativeI18nRuntime.loadNativeUiDefaults()`,
  `loadResource(path, namespace)`, `loadResources(paths, namespace)`, and
  `loadFile(path, namespace)` synchronously load classpath/file JSON and
  register it. File names such as `en-US.json` determine the tag.
- Web/Wasm: `loadNativeUiDefaults()` returns an empty successful result;
  `loadResource` and `loadFile` throw; `loadResources` returns errors for every
  path. Fetch or otherwise obtain text asynchronously in the Web host, then
  call `NativeI18nRegistry.registerJson`. Do not call synchronous loaders from
  common UI code on Web/Wasm.
- Desktop uses ICU4J, Android uses platform ICU, and Web/Wasm uses the
  transitive `intl-messageformat` package. Android host-test and old-browser
  fallback formatting covers NativeUI's named/plural/select messages but is not
  a full ICU implementation.

## Core Platform, Input, And Advanced State APIs

`NativePlatformFamily`, `NativePlatformCapabilities`, and
`NativePlatformInfo` describe the current platform. Read
`LocalNativePlatformInfo.current` inside composition. `NativePlatformRuntime`
is the platform actual behind that local and should not be replaced in product
code. Capability flags describe platform support, not runtime permission,
network availability, or a user gesture.

```kotlin
@Composable
fun HoverOnlyHint() {
    val platform = LocalNativePlatformInfo.current
    if (platform.capabilities.supportsMouseHover) {
        NativeTooltip(content = "More details") { NativeButton(text = "Info", onClick = {}) }
    }
}
```

Use `LocalNativeExternalUriHandler.current` for external URLs. The Desktop and
Web defaults are usable. Android's default handler deliberately returns
`false` until the Android application installs `NativeAndroidExternalUriHandler`
from its Android source set; keep this platform type out of commonMain.

```kotlin
// androidMain only
@Composable
fun AndroidNativeUiRoot(context: android.content.Context) {
    val externalHandler = remember(context) { NativeAndroidExternalUriHandler(context) }
    CompositionLocalProvider(LocalNativeExternalUriHandler provides externalHandler) {
        NativeTheme { AppContent() }
    }
}
```

`NativeExternalUriHandler` is a suspend functional interface;
`NativeExternalUriRuntime` supplies the platform default. Await the Boolean
result and provide an in-app fallback when it is `false`.

```kotlin
val uriHandler = LocalNativeExternalUriHandler.current
val scope = rememberCoroutineScope()
NativeButton(
    text = "Open receipt",
    onClick = { scope.launch { uriHandler.open("https://example.com/receipt") } },
)
```

Input and interaction helpers:

- `NativeFieldSlots(prefix, suffix, clearIcon, clearIconPlaceholder)` is shared
  by field controls. Use it with `NativeTextField(slots = ...)`; it replaces
  only the requested affordance, not the whole input renderer.
- `countNativeCodePoints(value)` is the default `maxLength`/`showCount` unit.
  `countNativeGraphemes(value)` is the user-perceived-character alternative for
  emoji, combining marks, flags, and complex scripts.
- `NativeDeferredCommit<T>` plus `rememberNativeDeferredCommit(committedValue,
  delayMillis, enabled, onCommit)` keeps a visual value responsive while
  delaying an expensive external commit. It is for a deliberate delay, not a
  generic replacement for controlled state.
- `nativeOnPointerEvent(eventType, pass, onEvent)` is an advanced
  cross-platform `Modifier` bridge. Use normal `clickable`, `hoverable`, and
  gesture modifiers first; use this only when a component truly needs raw
  pointer-event phase control.

```kotlin
var query by remember { mutableStateOf("") }
NativeTextField(
    value = query,
    onValueChange = { query = it },
    maxLength = 48,
    countGraphemes = ::countNativeGraphemes,
    slots = NativeFieldSlots(prefix = { Text("Search") }),
)

var committedDark by remember { mutableStateOf(false) }
val commit = rememberNativeDeferredCommit(
    committedValue = committedDark,
    delayMillis = 180,
    onCommit = { committedDark = it },
)
NativeSwitch(value = commit.visualValue, onValueChange = commit::requestCommit)

val hoverModifier = Modifier.nativeOnPointerEvent(
    eventType = PointerEventType.Enter,
) { /* advanced pointer work */ }
```

`NativeDragSession<T>` is an app-owned state holder for custom drag interaction.
Call `begin(item, position)`, `move(position)`, inspect `active`/`dragInfo()`,
and call `clear()` at completion/cancel. `NativeDragInfo<T>`, `NativeDropInfo<T>`,
`NativeDropPosition`, and `NativeDropPhase` are immutable drag/drop payloads;
they do not install desktop, Android, or browser drag-and-drop behavior by
themselves.

```kotlin
val dragSession = remember { NativeDragSession<String>() }
dragSession.dragInfo()?.let { info ->
    val accepted = NativeDropInfo(
        item = info.item,
        dropPosition = NativeDropPosition.After,
        phase = NativeDropPhase.Drop,
    )
    handleDrop(accepted)
    dragSession.clear()
}
```

### Advanced Component Entrypoints

These APIs are public because application shells sometimes need them. Prefer
the higher-level host/provider APIs in the component sections unless this
specific integration is required.

- `NativeLoadingBarHost` is the `BoxScope` low-level renderer. Normally use
  `NativeLoadingBarProvider` plus `useNativeLoadingBar`; call the host directly
  only when a custom shell owns the `Box` and `NativeLoadingBarState`.
- `NativeDiscreteModalHostState` is exactly the typealias
  `NativeModalHostState`; use the latter in new code unless a discrete API
  signature requires the alias.
- `NativeMessageDefaultDurationMillis` is the default `3000L` used by message
  host/viewport defaults. Override a host's duration deliberately rather than
  changing it globally for one message.
- `nativePaginationSizeOptions(vararg values)` turns page sizes into
  `NativePaginationSizeOption` models.
- `NativeUploadFileDialog` is a synchronous function type from
  `NativeUploadFileDialogOptions` to nullable platform files. Pass it through
  `NativeUpload(fileDialog = ...)` only for a host-owned compatibility picker.
  New application code should call suspend `showNativeFileDialog(options)`;
  NativeUpload uses that same implementation when `fileDialog` is null.
- `LocalNativeRouter` and `LocalNativeButtonContentColor` are advanced
  CompositionLocals. Read them inside their provider tree; do not override
  `LocalNativeButtonContentColor`, because NativeButton manages contrast for
  its content.

```kotlin
val loading = rememberNativeLoadingBarState()
Box {
    NativeLoadingBarHost(state = loading)
    NativeButton(text = "Load", onClick = loading::start)
}

val pageSizes = nativePaginationSizeOptions(10, 20, 50)
val customFileDialog: NativeUploadFileDialog = { options ->
    nativeUploadDefaultFileDialog(options)
}

val selected = showNativeFileDialog(
    NativeFileDialogOptions(mode = NativeFileDialogMode.OpenFiles),
)
```

### Coverage Recipes For Less Common Public Entrypoints

Use the following APIs only when their behavior is required. They are still
fully supported public entry points, and each example keeps application state
outside the component.

```kotlin
val breakpoint = nativeBreakpointForWidth(720.dp)
val treeOptions = remember {
    nativeTreeOptionsFromMaps(
        listOf(
            mapOf(
                "key" to "docs",
                "label" to "Documentation",
                "children" to listOf(mapOf("key" to "api", "label" to "API")),
            ),
        ),
    )
}
NativeTree(data = treeOptions)
Text("Current breakpoint: $breakpoint")
```

`nativeTreeOptionsFromMaps` is a migration helper for map-shaped data. Prefer
explicit `NativeTreeOption` models for new, type-safe application code. Its
field-name parameters exist for data adapters, not for UI localization.

```kotlin
var previewVisible by remember { mutableStateOf(false) }
NativeButton(text = "Preview", onClick = { previewVisible = true })
NativeImagePreview(
    src = "https://example.com/receipt.png",
    show = previewVisible,
    onUpdateShow = { previewVisible = it },
    onClose = { previewVisible = false },
)
```

`NativeImagePreview` is controlled by `show` when it is non-null. Use the list
overload with `srcList` and `current` for gallery navigation; do not create a
separate overlay for every thumbnail.

```kotlin
var selectedPriority by remember { mutableStateOf<Int?>(null) }
NativeTypedPopselect(
    options = listOf(
        NativeTypedSelectOption(label = "Low", value = 1),
        NativeTypedSelectOption(label = "High", value = 2),
    ),
    value = selectedPriority,
    onValueChange = { selectedPriority = it },
    trigger = NativePopoverTrigger.Click,
) {
    NativeButton(text = selectedPriority?.toString() ?: "Choose priority", onClick = {})
}
```

`NativeTypedPopselect<T>` follows the same runtime identity rule as
`NativeTypedSelect<T>`: keep one concrete numeric type through options and
state. `1`, `1L`, `1f`, and `1.0` are distinct values.

```kotlin
var accepted by remember { mutableStateOf(false) }
val checkboxController = rememberNativeCheckboxController()
NativeCheckbox(
    checked = accepted,
    onUpdateChecked = { accepted = it as Boolean },
    controller = checkboxController,
    label = "Accept terms",
)
NativeButton(text = "Focus terms", onClick = checkboxController::focus)

var selectedTime by remember { mutableStateOf<Long?>(null) }
val timePickerController = rememberNativeTimePickerController()
NativeTimePicker(
    value = selectedTime,
    onUpdateValue = { value, _ -> selectedTime = value },
    controller = timePickerController,
)
NativeButton(text = "Open time", onClick = timePickerController::open)
```

`rememberNativeCheckboxController` and `rememberNativeTimePickerController`
must be created in composition and passed to the matching component. They act
on the latest composed instance; do not store them in a ViewModel or share one
controller across unrelated controls.

```kotlin
val discreteApi = remember { createNativeDiscreteApi() }
DisposableEffect(discreteApi) {
    onDispose(discreteApi::unmount)
}
NativeDiscreteHost(api = discreteApi) {
    NativeButton(
        text = "Show message",
        onClick = { discreteApi.message.success("Saved") },
    )
}
```

`createNativeDiscreteApi` is the non-composable factory for dependency
injection, tests, or a manually retained app shell. In ordinary composable UI,
prefer `rememberNativeDiscreteApi`; both APIs require `NativeDiscreteHost` for
their visual layers and should be unmounted when the owning shell is destroyed.

## Core Rules For AI Agents

- Use Kotlin/Compose state. Controlled parameters are named `value`, `show`,
  `page`, `checked`, `expandedKeys`, etc. Update callbacks are usually named
  `onValueChange`, `onUpdateValue`, `onUpdateShow`, or `onUpdateXxx`.
- Vue slots map to `@Composable` lambdas such as `header`, `footer`, `icon`,
  `action`, `content`, `renderLabel`, and `renderOption`.
- Vue instance methods map to `rememberNative...Controller()` or host state.
- Browser DOM props do not exist in Compose targets. Do not invent `class`,
  `style`, `href`, `target`, CSS selectors, teleport targets, or HTML tag
  behavior. Use `Modifier`, explicit state, slots, and platform utilities.
- External links must use `LocalNativeExternalUriHandler.current`.
- Prefer typed enums and data classes over string literals.
- Pointer cursors are supplied by NativeUI. Do not add browser-only CSS cursor
  workarounds around common components: Desktop and Web use native move,
  resize, hand, and disabled cursors; Android exposes matching system cursors
  when a mouse or trackpad is attached. Touch interaction does not depend on a
  hover cursor.
- `NativeSize` values: `Tiny`, `Small`, `Medium`, `Large`.
- `NativeStatus` values: `Default`, `Success`, `Warning`, `Error`.
- `NativeCardSize` values: `Small`, `Medium`, `Large`, `Huge`.
- Library version is available at `NativeUiVersion.DISPLAY_VERSION`.

## Adaptive Layout

NativeUI responsive behavior is based on Compose container constraints.

- `NativeBreakpoint.Compact`: width `< 640.dp`
- `NativeBreakpoint.Medium`: `640.dp <= width < 1024.dp`
- `NativeBreakpoint.Expanded`: `1024.dp <= width < 1280.dp`
- `NativeBreakpoint.Wide`: width `>= 1280.dp`

Use:

```kotlin
val adaptive = LocalNativeAdaptiveInfo.current
if (adaptive.isCompact) { /* compact layout */ }
```

Public adaptive API:

- `NativeBreakpoint`
- `NativeResponsiveMode.Auto`
- `NativeResponsiveMode.Off`
- `NativeAdaptiveInfo(width, breakpoint)`
- `LocalNativeAdaptiveInfo`
- `nativeBreakpointForWidth(width)`

Components with a `responsive` parameter keep explicit user parameters first.
Set `responsive = NativeResponsiveMode.Off` to disable automatic compact
behavior.

## State And Controller Patterns

Use controlled state for business data:

```kotlin
var value by remember { mutableStateOf("") }
NativeTextField(value = value, onValueChange = { value = it })
```

Use controllers only for method-like behavior such as focus, open/close, scroll,
or imperative overlay APIs:

```kotlin
val controller = rememberNativeInputController()
NativeTextField(value = value, onValueChange = { value = it }, controller = controller)
NativeButton(text = "Focus", onClick = { controller.focus() })
```

Common controller factories:

- Input-like: `rememberNativeInputController`, `rememberNativeInputOtpController`,
  `NativeInputNumber` uses `NativeInputController`, `rememberNativeMentionController`,
  `rememberNativeAutoCompleteController`, `rememberNativeSelectController`,
  `rememberNativeTreeSelectController`, `rememberNativeCascaderController`,
  `rememberNativeDatePickerController`, `rememberNativeTimePickerController`,
  `rememberNativeColorPickerController`.
- Navigation/scroll: `rememberNativeAnchorController`, `rememberNativeAnchorState`,
  `rememberNativeMenuController`, `rememberNativeScrollbarState`,
  `rememberNativeVirtualListState`, `rememberNativeLayoutState`,
  `rememberNativeLayoutScrollController`.
- Feedback/overlay: `rememberNativePopoverController`,
  `rememberNativeDropdownController`, `rememberNativeModalState`,
  `rememberNativeNotificationHostState`,
  `rememberNativeLoadingBarState`, `rememberNativeDiscreteApi`.
- Data/media: `rememberNativeDataTableController`, `rememberNativeImageController`,
  `rememberNativeUploadController`, `rememberNativeLogController`,
  `rememberNativeCarouselController`, `rememberNativeCountdownController`,
  `rememberNativeNumberAnimationController`.

## Essential Examples

### Button And External Link

```kotlin
val externalUriHandler = LocalNativeExternalUriHandler.current
val scope = rememberCoroutineScope()

NativeButton(
    text = "Open website",
    type = NativeButtonType.Primary,
    onClick = {
        scope.launch {
            externalUriHandler.open("https://example.com")
        }
    },
)
```

### Select

```kotlin
var selected by remember { mutableStateOf<String?>(null) }

NativeSelect(
    value = selected,
    onValueChange = { selected = it },
    clearable = true,
    filterable = true,
    options = listOf(
        NativeSelectOption(label = "Alpha", value = "alpha"),
        NativeSelectOption(label = "Beta", value = "beta"),
    ),
)
```

For non-String values, use `NativeTypedSelect<T : Any>` with
`NativeTypedSelectOption<T>`.

### Form

```kotlin
val model = mapOf("name" to name, "age" to age)
val rules = mapOf(
    "name" to listOf(NativeFormRule(required = true, message = "Name is required")),
)
val form = rememberNativeFormController()
val scope = rememberCoroutineScope()

NativeForm(model = model, rules = rules, controller = form) {
    NativeFormItem(label = "Name", path = "name", value = name) {
        NativeTextField(value = name, onValueChange = { name = it })
    }
    NativeButton(text = "Validate", onClick = { scope.launch { form.validate() } })
}
```

### Data Table

```kotlin
data class UserRow(val id: Int, val name: String, val age: Int)

NativeDataTable(
    rowKey = { it.id },
    data = rows,
    columns = listOf(
        NativeDataTableColumn<UserRow>(
            key = "name",
            title = "Name",
            value = { it.name },
        ),
        NativeDataTableColumn<UserRow>(
            key = "age",
            title = "Age",
            value = { it.age },
            sorter = compareBy { it.age },
        ),
    ),
)
```

### Modal

```kotlin
var show by remember { mutableStateOf(false) }

NativeButton(text = "Open", onClick = { show = true })
NativeModal(
    show = show,
    preset = NativeModalPreset.Dialog,
    title = "Confirm",
    positiveText = "OK",
    negativeText = "Cancel",
    onUpdateShow = { show = it },
    onPositiveClick = { true },
) {
    Text("Continue?")
}
```

### Discrete Message Host

```kotlin
val api = rememberNativeDiscreteApi()

NativeDiscreteHost(api = api, modifier = Modifier.fillMaxSize()) {
    NativeButton(
        text = "Notify",
        onClick = { api.message.success("Saved") },
    )
}
```

For isolated manual hosting, create `remember { NativeMessageHostState() }` and
render `NativeMessageViewport(messages = state.items, onDismiss = state::destroy)`.

## API Index

The following index lists consumer-facing NativeUI APIs. Parameter names are the
important contract. Use standard Compose `Modifier` and lambdas for layout.

### General Components

#### Customization Foundation

- State/style APIs: `NativePartState` and `NativePartStyle`.
- Semantic event APIs: `NativeInteractions`, `NativePointerEvent`,
  `NativePointerButton`, `NativeKeyModifiers`, `NativeContextMenuAnchor`, and
  `NativeContextMenuBehavior(KeepDefault, SuppressDefault)`.
- A part handler runs before the component root handler. Calling
  `NativePointerEvent.consume()` stops only NativeUI part-to-root propagation;
  it does not cancel an already-run component callback or a browser default.
- `NativePointerEvent.position` is relative to the customized component root.
  `positionInWindow` and `targetBoundsInWindow` use window physical pixels;
  `contextMenuAnchor` combines them for `NativeContextMenu`. Window geometry is
  null for activation without attached pointer coordinates, including keyboard
  activation. Desktop and pointer Web context actions fire on secondary
  release, Android uses the separate long-press callback, and keyboard
  activation uses `Keyboard`.
- Registering `onContextClick` does not implicitly consume the Compose pointer
  event. Set `contextMenuBehavior = SuppressDefault` or consume the event when
  the application owns the context action. Compose Web currently suppresses
  the canvas browser menu globally, so `KeepDefault` cannot restore it.
- In the P1 Button/Card APIs, `onFocusChange` is root-only. Button label/icon
  styles mirror root focus; Card child parts do not expose an independent
  focused state. Child focus callbacks are not dispatched.
- Component style objects only target documented public parts. They do not
  expose or stabilize internal layout wrappers.

`NativeContextMenu(show, anchor, options, modifier, placement, size, value,
animated, keyboard, inverted, flip, maxHeight, menuWidth, minMenuWidth,
maxMenuWidth, scrollable, dismissOnClickOutside, onClickOutside, onShowChange,
onSelect)` wraps Dropdown manual positioning. It accepts physical window
coordinates directly and uses the shared follower algorithm for edge flipping
and viewport clamping.

```kotlin
var eventText by remember { mutableStateOf("-") }

NativeButton(
    text = "Inspect",
    style = NativeButtonStyle(
        root = NativePartStyle { state ->
            Modifier.background(
                if (state.pressed) Color(0xFF115E59) else Color(0xFF0F766E),
                RoundedCornerShape(10.dp),
            )
        },
        label = NativePartStyle { state ->
            Modifier.alpha(if (state.disabled) 0.5f else 1f)
        },
    ),
    interactions = NativeButtonInteractions(
        root = NativeInteractions(
            onContextClick = { event ->
                eventText = "context"
                event.consume()
            },
            onLongPress = { eventText = "long press" },
            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
        ),
    ),
    onClick = { eventText = "click" },
)

NativeButtonBehavior(
    modifier = Modifier
        .background(Color.Black, RoundedCornerShape(6.dp))
        .padding(horizontal = 14.dp, vertical = 9.dp),
    interactions = NativeInteractions(
        onDoubleClick = { eventText = "primitive double click" },
    ),
    onClick = { eventText = "primitive click" },
) { state ->
    Text(if (state.pressed) "Pressed" else "Headless", color = Color.White)
}
```

```kotlin
var menuAnchor by remember { mutableStateOf<NativeContextMenuAnchor?>(null) }
var tabIndex by remember { mutableIntStateOf(-1) }

NativeTabs(
    items = sections,
    selectedIndex = selectedIndex,
    onSelectedChange = { selectedIndex = it },
    interactions = NativeTabsInteractions(
        tab = NativeTabsPartInteractions { scope ->
            NativeInteractions(
                onContextClick = { event ->
                    menuAnchor = event.contextMenuAnchor
                    tabIndex = scope.index
                    event.consume()
                },
                onLongPress = { event ->
                    menuAnchor = event.contextMenuAnchor
                    tabIndex = scope.index
                    event.consume()
                },
                contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
            )
        },
    ),
)

NativeContextMenu(
    show = menuAnchor != null,
    anchor = menuAnchor,
    options = tabActions,
    onShowChange = { if (!it) menuAnchor = null },
    onSelect = { key, _ ->
        runTabAction(tabIndex, key)
        menuAnchor = null
    },
)
```

#### Optional Inspector Foundation

The core artifact defines the controlled protocol only:
`NativeInspectionValue`, `NativeCompositionMetricAccuracy`,
`NativeCompositionStats`, `NativeCompositionSummary`, `NativeInspectionNode`,
`NativeInspectionRegistration`, `NativeInspectionSink`,
`NativeNoOpInspectionSink`, `NativeInspectionContext`,
`LocalNativeInspectionSink`, `LocalNativeInspectionContext`,
`NativeInspectionRoot`, `Modifier.nativeInspectable`, and
`NativeInspectableNode`. The default sink is disabled and does not register
nodes or attach coordinate listeners.

The optional `nativeui-debug` artifact provides `NativeInspectionState`,
`rememberNativeInspectionState`, `NativeInspectionHost`, and
`NativeInspectionOverlay`. Inspector coverage is limited to NativeUI nodes
instrumented with `NativeInspectableNode` and ordinary Compose nodes explicitly
marked with `nativeInspectable`; it is not a replacement for IDE Layout
Inspector and does not discover arbitrary internal Composable or Modifier
nodes. Properties accept only `NativeInspectionValue`; do not collect input
text or call `toString()` on arbitrary application values.

```kotlin
val inspectionState = rememberNativeInspectionState()

Box {
    NativeInspectionHost(
        enabled = debugToolsEnabled,
        state = inspectionState,
        rootId = "main-window",
    ) {
        NativeInspectableNode(
            component = "WorkspaceCard",
            stableKey = "workspace",
            properties = mapOf(
                "mode" to NativeInspectionValue.Choice("edit"),
            ),
        ) { inspectionModifier ->
            NativeCard(modifier = inspectionModifier) {
                Box(
                    Modifier.nativeInspectable(
                        name = "Toolbar",
                        key = "main-toolbar",
                    ),
                )
            }
        }
    }

    NativeInspectionOverlay(
        state = inspectionState,
        rootId = "main-window",
        modifier = Modifier.fillMaxSize(),
    )
}
```

Mount `NativeDevTools` in the same root layer when an in-app component tree,
layout, instrumentation, and theme viewer is needed:

```kotlin
var showDevTools by remember { mutableStateOf(false) }
val inspectionState = rememberNativeInspectionState()

Box {
    NativeInspectionHost(
        enabled = showDevTools,
        state = inspectionState,
        rootId = "main-window",
    ) {
        AppContent()
    }
    NativeInspectionOverlay(
        state = inspectionState,
        rootId = "main-window",
        modifier = Modifier.fillMaxSize(),
    )
    NativeDevTools(
        show = showDevTools,
        onShowChange = { showDevTools = it },
        inspectionState = inspectionState,
        extensions = appDevToolsExtensions,
        modifier = Modifier.align(Alignment.CenterEnd).width(420.dp),
    )
}
```

An extension implements `NativeDevToolsExtension` with a stable unique `id`, a
display `title`, an `order`, and composable `Content()`. Built-in ids
`components`, `layout`, `compose`, and `theme` are reserved. The Theme page
shows the effective `NativePalette`, representative semantic tokens, and names
of enabled component overrides without reflecting or stringifying arbitrary
theme objects.

Set `inspectionState.setSelectionMode(true)` before interactive selection. The
overlay then intercepts pointer presses, updates `hoveredNode`, selects the
deepest registered node under the pointer, and draws hover/selection bounds.
Use `selectedNode`, `nodes`, `rootIds`, `nodesInRoot`, `rootNodes`, `childrenOf`,
`node`, and `hitTest` for an Inspector panel. `select`, `selectAt`, `hoverAt`,
`clearSelection`, `clearHovered`, `clearRoot`, and `clear` control the registry.
Turning selection mode off clears hover but intentionally preserves selection.
Unmounting a selected node clears the stale selection automatically.

`NativeInspectionSink.createRegistration` returns a detached
`NativeInspectionRegistration`; debug implementations publish on `attach`,
replace snapshots on `update`, and remove the node on `unregister`. A root or
window supplies a distinct `NativeInspectionContext.rootId`. For custom popup
or window content, allocate a unique id and start an independent root:

```kotlin
val inspectionSink = LocalNativeInspectionSink.current
val popupRootId = remember(inspectionSink) {
    inspectionSink.allocateRootId(parentRootId = "main-window", kind = "popup")
}

NativeInspectionRoot(rootId = popupRootId) {
    PopupContent()
}
```

NativeUI's shared Popup host performs this allocation automatically, so Select
menus and other library popups do not share window-relative geometry with their
trigger root. Closing the popup disposes its registrations. Give each Compose
window its own `NativeInspectionHost` root id and overlay.

The first automatically instrumented components are Button, Card, Input,
Select, Menu, Transfer, DataTable, Tree, Checkbox, Radio, Switch, and Tabs.
Repeated Menu, Transfer, DataTable, and Tree nodes publish stable keys only when
their application identity is a controlled scalar (`String`, number, Boolean,
Char, or enum). Lazy and virtualized content registers only currently composed
items. Input publishes `NativeInspectionValue.Redacted` for its value even when
the field is not a password field.

Composition statistics are optional library instrumentation. Recording uses
ordinary counters and publishes only when `sampleCompositionStats()` runs;
`NativeDevTools` samples every 500 ms while visible and starts no sampling loop
while hidden. Each snapshot includes mount/dispose, composition, layout, draw,
first/last composition time, a one-second rate, and a five-second average. It
cannot explain state sources, compiler skip reasons, Slot Table contents,
compiler skip decisions, arbitrary internal Composables, or arbitrary Modifier
nodes. Do not describe these estimates as compiler or Recomposer tracing.

P2 adds component-specific anatomy for Input, Select, and Menu. Input uses the
shared `NativePartState`; Select and Menu use keyed component-specific states so
repeated options/items expose stable identity without string part names.

- Input: `NativeInputStyle` and `NativeInputInteractions` expose `root`,
  `input`, `prefix`, `suffix`, `clear`, `passwordToggle`, and `count`. Only the
  real input owns focus. `readonly` blocks edit/clear but keeps focus, selection,
  and context interactions. `loading` is state-only; `disabled` blocks actions.
- Select: `NativeSelectStyle` and `NativeSelectInteractions` expose `trigger`,
  `value`, `clear`, `arrow`, `menu`, `option`, `group`, `header`, and `action`.
  The stable anatomy enum is `NativeSelectPart`, and `NativeSelectNodeType`
  distinguishes fixed nodes, options, created options, and groups.
  `NativeSelectPartStyle` reads `NativeSelectPartState`; option/group event
  resolvers receive `NativeSelectPartScope.key`. Trigger children propagate to
  trigger, while popup children propagate to menu. Built-in clear/select/popup
  behavior runs before semantic handlers.
- Menu: `NativeMenuStyle` and `NativeMenuInteractions` expose `root`, `item`,
  `icon`, `label`, `extra`, `arrow`, `group`, and `divider`.
  The stable anatomy enum is `NativeMenuPart`, while `NativeMenuNodeType`
  distinguishes root, option, group, divider, and responsive overflow nodes.
  `NativeMenuPartStyle` reads `NativeMenuPartState`; event resolvers receive
  `NativeMenuPartScope(nodeKey, nodeType, level)`. Selection/expansion runs
  before part then root handlers. Rows rendered inside Dropdown use Dropdown
  anatomy and are not reported as Menu parts.

```kotlin
NativeTextField(
    value = name,
    onValueChange = { name = it },
    clearable = true,
    style = NativeInputStyle(
        root = NativePartStyle { state ->
            Modifier.border(
                if (state.focused) 2.dp else 1.dp,
                Color(0xFF0F766E),
                RoundedCornerShape(6.dp),
            )
        },
    ),
    interactions = NativeInputInteractions(
        prefix = NativeInteractions(onDoubleClick = { it.consume() }),
        root = NativeInteractions(
            onContextClick = { it.consume() },
            onLongPress = { openInputActions() },
            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
        ),
    ),
)

NativeSelect(
    options = cityOptions,
    value = city,
    onValueChange = { city = it },
    style = NativeSelectStyle(
        trigger = NativeSelectPartStyle { state ->
            Modifier.alpha(if (state.expanded) 1f else 0.9f)
        },
        option = NativeSelectPartStyle { state ->
            Modifier.background(if (state.selected) selectedColor else Color.Transparent)
        },
    ),
    interactions = NativeSelectInteractions(
        option = NativeSelectPartInteractions { scope ->
            NativeInteractions(onContextClick = { openCityActions(scope.key) })
        },
    ),
)

NativeMenu(
    options = navigation,
    value = selectedKey,
    onUpdateValue = { key, _ -> selectedKey = key },
    style = NativeMenuStyle(
        item = NativeMenuPartStyle { state ->
            Modifier.background(if (state.selected) selectedColor else Color.Transparent)
        },
        label = NativeMenuPartStyle { state ->
            Modifier.padding(start = (state.level * 2).dp)
        },
    ),
    interactions = NativeMenuInteractions(
        item = NativeMenuPartInteractions { scope ->
            NativeInteractions(onContextClick = { openMenuActions(scope.nodeKey) })
        },
    ),
)
```

P4 adds typed per-instance customization to Checkbox, Radio, Switch, and Tabs.
All four keep the standard order: built-in behavior, hit part, then root.
`consume()` only stops the final part-to-root step.

- Checkbox: `NativeCheckboxPart(Root, Box, Mark, Label)`,
  `NativeCheckboxPartState`, `NativeCheckboxPartStyle`,
  `NativeCheckboxStyle`, and `NativeCheckboxInteractions`. State includes
  `checked` and `indeterminate`. Disabled items dispatch no operation events;
  focus callbacks are root-only while child styles mirror root focus.
- Radio: `NativeRadioPart(Root, Indicator, Mark, Label)`,
  `NativeRadioPartState`, `NativeRadioPartStyle`, `NativeRadioStyle`, and
  `NativeRadioInteractions`. Selection and RadioGroup updates run before part
  handlers. This P4 anatomy applies to `NativeRadio`; `NativeRadioButton`
  retains its existing API.
- Switch: `NativeSwitchPart(Root, Rail, Thumb, Icon, CheckedContent,
  UncheckedContent)`, `NativeSwitchPartState`, `NativeSwitchPartStyle`,
  `NativeSwitchStyle`, and `NativeSwitchInteractions`. Loading enters part
  state and suppresses operations, just like disabled, but remains focusable.
- Tabs: `NativeTabsPart`, `NativeTabsPartScope`, `NativeTabsPartState`,
  `NativeTabsPartStyle`, `NativeTabsPartInteractions`, `NativeTabsStyle`, and
  `NativeTabsInteractions`. Repeated tab/label/close/indicator parts use
  `index + label` identity. Tab, Close, and Add expose real focus; root reports
  whether any navigation control is focused. `NativeTabsContent` is a separate
  content API and is not part of the navigation anatomy. Scrolling cancels a
  pending click or long press.

```kotlin
NativeCheckbox(
    checked = accepted,
    onCheckedChange = { accepted = it },
    style = NativeCheckboxStyle(
        box = NativeCheckboxPartStyle { state ->
            Modifier.border(if (state.focused) 2.dp else 1.dp, accent)
        },
    ),
    interactions = NativeCheckboxInteractions(
        label = NativeInteractions(onClick = { it.consume() }),
    ),
)

NativeRadio(
    checked = selected,
    onCheckedChange = { selected = it },
    style = NativeRadioStyle(
        indicator = NativeRadioPartStyle { state ->
            Modifier.alpha(if (state.checked) 1f else 0.7f)
        },
    ),
    interactions = NativeRadioInteractions(
        indicator = NativeInteractions(onContextClick = { it.consume() }),
    ),
)

NativeSwitch(
    value = enabled,
    onUpdateValue = { enabled = it as Boolean },
    style = NativeSwitchStyle(
        thumb = NativeSwitchPartStyle { state ->
            Modifier.border(if (state.pressed) 2.dp else 1.dp, accent)
        },
    ),
    interactions = NativeSwitchInteractions(
        thumb = NativeInteractions(onClick = { it.consume() }),
    ),
)

NativeTabs(
    items = sections,
    selectedIndex = selectedIndex,
    onSelectedChange = { selectedIndex = it },
    style = NativeTabsStyle(
        tab = NativeTabsPartStyle { state ->
            Modifier.background(if (state.active) selectedColor else Color.Transparent)
        },
    ),
    interactions = NativeTabsInteractions(
        tab = NativeTabsPartInteractions { scope ->
            NativeInteractions(onClick = {
                println("${scope.index}/${scope.label}")
                it.consume()
            })
        },
    ),
)
```

V4-R3 adds per-instance customization to the Popup and selector family. Every
component keeps the same event order: built-in behavior, hit part, then the
current trigger/input/menu/panel root. Calling `consume()` only stops the last
part-to-root step. Trigger/input content and Popup content use separate
`NativePartInteractionDispatcher` instances and separate Inspector roots, so
window-relative bounds are never mixed across the Popup boundary.

- Tooltip: `NativeTooltipPart`, `NativeTooltipPartState`,
  `NativeTooltipPartStyle`, `NativeTooltipStyle`, and
  `NativeTooltipInteractions`. Anatomy is `trigger/panel/arrow/content`.
- Popover: `NativePopoverPart`, `NativePopoverPartState`,
  `NativePopoverPartStyle`, `NativePopoverStyle`, and
  `NativePopoverInteractions`. Anatomy is
  `trigger/panel/arrow/header/content/footer`.
- Popconfirm: `NativePopconfirmPart`, `NativePopconfirmPartState`,
  `NativePopconfirmPartStyle`, `NativePopconfirmStyle`, and
  `NativePopconfirmInteractions`. Anatomy is
  `trigger/panel/icon/content/action/positiveButton/negativeButton`; the
  positive or negative callback finishes before semantic button events.
- Popselect: `NativePopselectPart`, `NativePopselectNodeType`,
  `NativePopselectPartScope`, `NativePopselectPartState`,
  `NativePopselectPartStyle`, `NativePopselectPartInteractions`,
  `NativePopselectStyle`, and `NativePopselectInteractions`. Anatomy is
  `trigger/panel/menu/option/group/header/action/empty/checkmark`; repeated
  option/checkmark parts use the selected value as identity.
- Dropdown: `NativeDropdownPart`, `NativeDropdownNodeType`,
  `NativeDropdownPartScope`, `NativeDropdownPartState`,
  `NativeDropdownPartStyle`, `NativeDropdownPartInteractions`,
  `NativeDropdownStyle`, and `NativeDropdownInteractions`. Anatomy is
  `trigger/menu/option/group/divider/icon/label/arrow`; repeated nodes expose
  `nodeKey`, `nodeType`, and `level`.
- AutoComplete: `NativeAutoCompletePart`, `NativeAutoCompleteNodeType`,
  `NativeAutoCompletePartScope`, `NativeAutoCompletePartState`,
  `NativeAutoCompletePartStyle`, `NativeAutoCompletePartInteractions`,
  `NativeAutoCompleteStyle`, and `NativeAutoCompleteInteractions`. Anatomy is
  `input/menu/option/group/empty`; option identity is value and group identity
  is key.
- Cascader: `NativeCascaderPart`, `NativeCascaderNodeType`,
  `NativeCascaderPartScope`, `NativeCascaderPartState`,
  `NativeCascaderPartStyle`, `NativeCascaderPartInteractions`,
  `NativeCascaderStyle`, and `NativeCascaderInteractions`. Anatomy is
  `trigger/value/tag/clear/arrow/menu/column/option/checkbox/loading/empty`;
  option and checkbox identity combines the typed value with `level`.
- ColorPicker: `NativeColorPickerPart`, `NativeColorPickerNodeType`,
  `NativeColorPickerActionKey`, `NativeColorPickerPartScope`,
  `NativeColorPickerPartState`, `NativeColorPickerPartStyle`,
  `NativeColorPickerPartInteractions`, `NativeColorPickerStyle`, and
  `NativeColorPickerInteractions`. Anatomy is
  `trigger/preview/value/panel/saturation/hue/alpha/mode/input/swatch/action`;
  swatches use color strings and actions use stable action keys.
- DatePicker: `NativeDatePickerPart`, `NativeDatePickerNodeType`,
  `NativeDatePickerShortcutKey`, `NativeDatePickerNavigationKey`,
  `NativeDatePickerPartScope`, `NativeDatePickerPartState`,
  `NativeDatePickerPartStyle`, `NativeDatePickerPartInteractions`,
  `NativeDatePickerStyle`, and `NativeDatePickerInteractions`. Anatomy is
  `trigger/input/clear/icon/panel/header/navigation/calendar/cell/time/action/shortcut`.
  Calendar cells use timestamps; duplicate cells in dual calendars also use
  occurrence. Fast year/month navigation owns another independent Popup root.
- TimePicker: `NativeTimePickerPart`, `NativeTimePickerUnit`,
  `NativeTimePickerPartScope`, `NativeTimePickerPartState`,
  `NativeTimePickerPartStyle`, `NativeTimePickerPartInteractions`,
  `NativeTimePickerStyle`, and `NativeTimePickerInteractions`. Anatomy is
  `trigger/input/clear/icon/panel/column/option/action`; options use
  `unit + value` identity.
- TreeSelect: `NativeTreeSelectPart`, `NativeTreeSelectNodeType`,
  `NativeTreeSelectPartScope`, `NativeTreeSelectPartState`,
  `NativeTreeSelectPartStyle`, `NativeTreeSelectPartInteractions`,
  `NativeTreeSelectStyle`, and `NativeTreeSelectInteractions`. Anatomy is
  `trigger/value/tag/clear/arrow/menu/tree/header/action/empty`; tag identity
  is the selected key. The `tree` part owns only the TreeSelect wrapper;
  internal nodes remain `NativeTree` anatomy and identity.
- Mention: `NativeMentionPart`, `NativeMentionNodeType`,
  `NativeMentionPartScope`, `NativeMentionPartState`,
  `NativeMentionPartStyle`, `NativeMentionPartInteractions`,
  `NativeMentionStyle`, and `NativeMentionInteractions`. Anatomy is
  `input/menu/option/loading/empty`; option identity is its value and state
  includes `pending` plus `activePrefix`.

Disabled options, tags, or actions keep their real layout and Inspector bounds
but dispatch no built-in or semantic operation event. Input-like inspection
properties remain `NativeInspectionValue.Redacted`.

```kotlin
NativePopover(
    trigger = NativePopoverTrigger.Click,
    style = NativePopoverStyle(
        panel = NativePopoverPartStyle { state ->
            Modifier.border(if (state.expanded) 2.dp else 1.dp, accent)
        },
    ),
    interactions = NativePopoverInteractions(
        header = NativeInteractions(onContextClick = { it.consume() }),
    ),
    header = { Text("Actions") },
    popover = { Text("Popup content") },
) {
    NativeButton(text = "Open") {}
}

NativeTreeSelect(
    options = organizationTree,
    value = null,
    onValueChange = {},
    values = selectedKeys,
    onValuesChange = { selectedKeys = it },
    multiple = true,
    style = NativeTreeSelectStyle(
        tag = NativeTreeSelectPartStyle { state ->
            Modifier.alpha(if (state.selected) 1f else 0.7f)
        },
    ),
    interactions = NativeTreeSelectInteractions(
        tag = NativeTreeSelectPartInteractions { scope ->
            NativeInteractions(onContextClick = { openTagMenu(scope.nodeKey) })
        },
    ),
)
```

V4-R4 input/Form customization adds typed instance-level anatomy to eight more
components. The standard order remains built-in behavior, hit part, then the
component root. Calling `consume()` only stops the final part-to-root step.
Input-like values are omitted from Inspector properties or explicitly
redacted. Upload actions that call suspend business callbacks dispatch their
semantic part/root events only after that asynchronous work finishes.

- DynamicInput: `NativeDynamicInputPart`, `NativeDynamicInputPartScope`,
  `NativeDynamicInputPartState`, `NativeDynamicInputPartStyle`,
  `NativeDynamicInputPartInteractions`, `NativeDynamicInputStyle`, and
  `NativeDynamicInputInteractions`. Anatomy is
  `root/createButton/item/content/action/remove/add/moveUp/moveDown`. Repeated
  row parts expose the internal stable `rowKey` plus the current index; keys
  move with the row during sorting.
- DynamicTags: `NativeDynamicTagsPart`, `NativeDynamicTagsPartScope`,
  `NativeDynamicTagsPartState`, `NativeDynamicTagsPartStyle`,
  `NativeDynamicTagsPartInteractions`, `NativeDynamicTagsStyle`, and
  `NativeDynamicTagsInteractions`. Anatomy is `root/tag/input/trigger`.
  String tags use the string and `NativeDynamicTagsOption` uses `value` as
  `tagKey`; the scope also exposes index.
- Form: `NativeFormPart`, `NativeFormPartScope`, `NativeFormPartState`,
  `NativeFormPartStyle`, `NativeFormPartInteractions`, `NativeFormStyle`, and
  `NativeFormInteractions`. `NativeFormItemIdentity` is the opaque identity
  exposed for anonymous item scopes. Anatomy is
  `root/item/label/content/feedback`. FormItem inherits the outer Form
  style/interactions and merges local overrides by part. Named items expose
  `path`; anonymous items use an internal identity that remains stable for that
  composition lifetime.
- InputNumber: `NativeInputNumberPart`, `NativeInputNumberPartState`,
  `NativeInputNumberPartStyle`, `NativeInputNumberStyle`, and
  `NativeInputNumberInteractions`. Anatomy is
  `root/input/prefix/suffix/clear/add/minus`. The input parts retain live
  hover, pressed, focused, readonly, loading, invalid and step-availability
  state from the shared input foundation.
- InputOtp: `NativeInputOtpPart`, `NativeInputOtpPartScope`,
  `NativeInputOtpPartState`, `NativeInputOtpPartStyle`,
  `NativeInputOtpPartInteractions`, `NativeInputOtpStyle`, and
  `NativeInputOtpInteractions`. Anatomy is `root/cell`; cells use index
  identity and expose filled, masked, status and real focus. Readonly cells
  remain focusable and selectable while editing stays disabled.
- Rate: `NativeRatePart`, `NativeRatePartScope`, `NativeRatePartState`,
  `NativeRatePartStyle`, `NativeRatePartInteractions`, `NativeRateStyle`, and
  `NativeRateInteractions`. Anatomy is `root/item/icon`; the item hit region
  and actual icon layout register separately with the same index identity.
- Slider: `NativeSliderPart`, `NativeSliderPartScope`,
  `NativeSliderPartState`, `NativeSliderPartStyle`,
  `NativeSliderPartInteractions`, `NativeSliderStyle`, and
  `NativeSliderInteractions`. Anatomy is
  `root/rail/fill/thumb/mark/markLabel/tooltip`. Thumbs expose index and value;
  mark, label and tooltip identity use value.
- Upload: `NativeUploadPart`, `NativeUploadAction`, `NativeUploadPartScope`,
  `NativeUploadPartState`, `NativeUploadPartStyle`,
  `NativeUploadPartInteractions`, `NativeUploadStyle`, and
  `NativeUploadInteractions`. Anatomy is
  `root/trigger/dragger/fileList/file/name/action/progress`. File parts expose
  `fileId`; action parts also expose the typed Preview/Remove/Retry/Download/
  OpenFolder/Cancel action.

```kotlin
NativeForm(
    style = NativeFormStyle(
        item = NativeFormPartStyle { state ->
            Modifier.alpha(if (state.disabled) 0.5f else 1f)
        },
    ),
    interactions = NativeFormInteractions(
        label = NativeFormPartInteractions { scope ->
            NativeInteractions(onContextClick = { openFieldMenu(scope.path) })
        },
    ),
) {
    NativeFormItem(label = "Email", path = "profile.email") { field ->
        NativeTextField(
            value = email,
            onValueChange = { email = it },
            status = field.inputStatus,
        )
    }
}

NativeUpload(
    defaultFileList = files,
    style = NativeUploadStyle(
        progress = NativeUploadPartStyle { Modifier.padding(horizontal = 4.dp) },
    ),
    interactions = NativeUploadInteractions(
        action = NativeUploadPartInteractions { scope ->
            NativeInteractions(onClick = { log(scope.fileId, scope.action) })
        },
    ),
)
```

The V4-R4 feedback/host batch adds typed anatomy to Alert, Dialog, Drawer,
Message, Modal, Notification, LoadingBar, and Spin. Built-in behavior still
runs first, followed by the hit part and the component root. Message, Modal,
and Notification use resolver-based interactions because a host can render
multiple command-created instances; their scopes expose stable `messageId`,
`modalId`, or `notificationId`.

- Alert anatomy is `root/icon/header/content/close` through
  `NativeAlertStyle` and `NativeAlertInteractions`.
- Dialog anatomy is
  `root/mask/panel/icon/header/content/action/positiveButton/negativeButton/close`
  through `NativeDialogStyle` and `NativeDialogInteractions`. Popup modes own
  independent Inspector roots.
- Drawer anatomy is
  `root/mask/panel/header/content/footer/close/resizer` through
  `NativeDrawerStyle` and `NativeDrawerInteractions`. The resizer state exposes
  both `resizable` and live `dragging`; every Window-mounted Drawer owns a
  separate Inspector root.
- Message anatomy is `root/icon/header/content/timestamp/close` through
  `NativeMessageStyle`, `NativeMessagePartInteractions`, and
  `NativeMessageInteractions`. `NativeMessageOptions` and
  `NativeMessageItem` carry the customization to host-created instances. A
  direct message can opt into stable identity with `inspectionKey`; a host
  supplies its allocated id automatically. Popup viewports allocate one
  Inspector root per placement.
- Modal anatomy is
  `root/mask/panel/header/content/footer/action/close/positiveButton/negativeButton`
  through `NativeModalStyle`, `NativeModalPartInteractions`, and
  `NativeModalInteractions`. `NativeModalOptions` and `NativeModalItem` retain
  customization and stable `modalId`. Card/Dialog presets retain NativeModal
  ownership: their internal NativeCard or NativeDialog layout does not publish
  a second component tree.
- Notification anatomy is
  `root/avatar/header/description/content/meta/action/close` through
  `NativeNotificationStyle`, `NativeNotificationPartInteractions`, and
  `NativeNotificationInteractions`. Host-created items retain stable
  `notificationId` through updates and leave animation.
- LoadingBar anatomy is `root/bar`. `NativeLoadingBarStyle` keeps its token
  color/height fields and adds part styles; `NativeLoadingBarInteractions`
  binds events. The host publishes Inspector nodes only while the bar is
  visible or leaving.
- Spin anatomy is `root/content/overlay/indicator/description` through
  `NativeSpinStyle` and `NativeSpinInteractions`. Part state exposes real
  `loading`, whether content exists, and whether display is still delayed.

Use the component-specific part types instead of a generic enum or untyped
string. Fixed anatomy uses `Part + PartState + PartStyle`; command-created
instances add a `PartScope` carrying the host identity:

| Component | Typed part API |
| --- | --- |
| Alert | `NativeAlertPart`, `NativeAlertPartState`, `NativeAlertPartStyle` |
| Dialog | `NativeDialogPart`, `NativeDialogPartState`, `NativeDialogPartStyle` |
| Drawer | `NativeDrawerPart`, `NativeDrawerPartState`, `NativeDrawerPartStyle` |
| Message | `NativeMessagePart`, `NativeMessagePartScope`, `NativeMessagePartState`, `NativeMessagePartStyle` |
| Modal | `NativeModalPart`, `NativeModalPartScope`, `NativeModalPartState`, `NativeModalPartStyle` |
| Notification | `NativeNotificationPart`, `NativeNotificationPartScope`, `NativeNotificationPartState`, `NativeNotificationPartStyle` |
| LoadingBar | `NativeLoadingBarPart`, `NativeLoadingBarPartState`, `NativeLoadingBarPartStyle` |
| Spin | `NativeSpinPart`, `NativeSpinPartState`, `NativeSpinPartStyle` |

Message and Notification Inspector properties deliberately omit title,
description, content, and other user text. Popup registrations and visible host
items unregister when their composition is removed.

```kotlin
val modal = rememberNativeModalState()

modal.create(
    NativeModalOptions(
        preset = NativeModalPreset.Card,
        title = "Review release",
        style = NativeModalStyle(
            panel = NativeModalPartStyle { state ->
                Modifier.alpha(if (state.expanded) 1f else 0.6f)
            },
        ),
        interactions = NativeModalInteractions(
            close = NativeModalPartInteractions { scope ->
                NativeInteractions(onClick = { logModalClosed(scope.modalId) })
            },
        ),
    ),
)

NativeSpin(
    show = loading,
    style = NativeSpinStyle(
        indicator = NativeSpinPartStyle { state ->
            Modifier.alpha(if (state.loading) 1f else 0.4f)
        },
    ),
    interactions = NativeSpinInteractions(
        overlay = NativeInteractions(onContextClick = { openLoadingDetails() }),
    ),
) {
    AccountPanel()
}
```

The V4-R5 navigation/display batch extends the same instance-level contract to
24 components. `Style` resolves a `Modifier` from the component-specific
`PartState`; `Interactions` binds semantic events. Repeated nodes use a typed
`PartScope` and a component-specific `PartInteractions` resolver. Built-in
selection, navigation, scrolling, drag, preview, or close behavior runs before
the hit part and root event. `consume()` only stops part-to-root propagation.

| Component | Typed customization API | Public anatomy |
| --- | --- | --- |
| Avatar | `NativeAvatarPart`, `NativeAvatarPartState`, `NativeAvatarPartStyle`, `NativeAvatarStyle`, `NativeAvatarInteractions` | root/image/content |
| AvatarGroup | `NativeAvatarGroupPart`, `NativeAvatarGroupPartScope`, `NativeAvatarGroupPartState`, `NativeAvatarGroupPartStyle`, `NativeAvatarGroupPartInteractions`, `NativeAvatarGroupStyle`, `NativeAvatarGroupInteractions` | root/avatar/rest; option key + index |
| Carousel | `NativeCarouselPart`, `NativeCarouselPartScope`, `NativeCarouselPartState`, `NativeCarouselPartStyle`, `NativeCarouselPartInteractions`, `NativeCarouselStyle`, `NativeCarouselInteractions` | root/slides/slide/dots/dot/arrows/previous/next; slide key + index |
| Collapse | `NativeCollapsePart`, `NativeCollapsePartScope`, `NativeCollapsePartState`, `NativeCollapsePartStyle`, `NativeCollapsePartInteractions`, `NativeCollapseStyle`, `NativeCollapseInteractions` | root/item/header/arrow/headerExtra/content; item name |
| PageHeader | `NativePageHeaderPart`, `NativePageHeaderPartState`, `NativePageHeaderPartStyle`, `NativePageHeaderStyle`, `NativePageHeaderInteractions` | root/header/main/back/avatar/title/subtitle/extra/content/footer |
| Tag | `NativeTagPart`, `NativeTagPartState`, `NativeTagPartStyle`, `NativeTagStyle`, `NativeTagInteractions` | root/leading/content/close |
| FloatButton | `NativeFloatButtonPart`, `NativeFloatButtonPartState`, `NativeFloatButtonPartStyle`, `NativeFloatButtonStyle`, `NativeFloatButtonInteractions` | root/body/icon/description/close/menu |
| Affix | `NativeAffixPart`, `NativeAffixPartState`, `NativeAffixPartStyle`, `NativeAffixStyle`, `NativeAffixInteractions` | root |
| Anchor | `NativeAnchorPart`, `NativeAnchorPartScope`, `NativeAnchorPartState`, `NativeAnchorPartStyle`, `NativeAnchorPartInteractions`, `NativeAnchorStyle`, `NativeAnchorInteractions` | root/rail/indicator/background/link; normalized href |
| BackTop | `NativeBackTopPart`, `NativeBackTopPartState`, `NativeBackTopPartStyle`, `NativeBackTopStyle`, `NativeBackTopInteractions` | root/button/content |
| Breadcrumb | `NativeBreadcrumbPart`, `NativeBreadcrumbPartScope`, `NativeBreadcrumbPartState`, `NativeBreadcrumbPartStyle`, `NativeBreadcrumbPartInteractions`, `NativeBreadcrumbStyle`, `NativeBreadcrumbInteractions` | root/item/link/separator; item index |
| Pagination | `NativePaginationPart`, `NativePaginationPartScope`, `NativePaginationPartState`, `NativePaginationPartStyle`, `NativePaginationPartInteractions`, `NativePaginationStyle`, `NativePaginationInteractions` | root/prefix/item/sizePicker/quickJumper/suffix; item type + page |
| Steps | `NativeStepsPart`, `NativeStepsPartScope`, `NativeStepsPartState`, `NativeStepsPartStyle`, `NativeStepsPartInteractions`, `NativeStepsStyle`, `NativeStepsInteractions` | root/item/indicator/title/description/separator; step index |

| Component | Typed customization API | Public anatomy |
| --- | --- | --- |
| Calendar | `NativeCalendarPart`, `NativeCalendarPartScope`, `NativeCalendarPartState`, `NativeCalendarPartStyle`, `NativeCalendarPartInteractions`, `NativeCalendarStyle`, `NativeCalendarInteractions` | root/header/grid/dateHeader/cell; timestamp + index |
| Image | `NativeImagePart`, `NativeImagePartScope`, `NativeImagePartState`, `NativeImagePartStyle`, `NativeImagePartInteractions`, `NativeImageStyle`, `NativeImageInteractions` | root/image/placeholder/error/preview/toolbar/action; toolbar action |
| List | `NativeListPart`, `NativeListPartScope`, `NativeListPartState`, `NativeListPartStyle`, `NativeListPartInteractions`, `NativeListStyle`, `NativeListInteractions` | root/header/item/prefix/main/suffix/footer; item key + index |
| Table | `NativeTablePart`, `NativeTablePartScope`, `NativeTablePartState`, `NativeTablePartStyle`, `NativeTablePartInteractions`, `NativeTableStyle`, `NativeTableInteractions` | root/head/body/row/headerCell/dataCell; row/column index |
| Descriptions | `NativeDescriptionsPart`, `NativeDescriptionsPartScope`, `NativeDescriptionsPartState`, `NativeDescriptionsPartStyle`, `NativeDescriptionsPartInteractions`, `NativeDescriptionsStyle`, `NativeDescriptionsInteractions` | root/header/title/table/row/label/content; row/item index |
| Timeline | `NativeTimelinePart`, `NativeTimelinePartScope`, `NativeTimelinePartState`, `NativeTimelinePartStyle`, `NativeTimelinePartInteractions`, `NativeTimelineStyle`, `NativeTimelineInteractions` | root/item/axis/line/marker/title/content/meta; item key + index |
| InfiniteScroll | `NativeInfiniteScrollPart`, `NativeInfiniteScrollPartState`, `NativeInfiniteScrollPartStyle`, `NativeInfiniteScrollStyle`, `NativeInfiniteScrollInteractions` | root/content |
| Heatmap | `NativeHeatmapPart`, `NativeHeatmapPartScope`, `NativeHeatmapPartState`, `NativeHeatmapPartStyle`, `NativeHeatmapPartInteractions`, `NativeHeatmapStyle`, `NativeHeatmapInteractions` | root/content/table/labels/cell/footer/indicator; timestamp + index |
| Scrollbar | `NativeScrollbarPart`, `NativeScrollbarPartState`, `NativeScrollbarPartStyle`, `NativeScrollbarStyle`, `NativeScrollbarInteractions` | root/viewport/content/verticalTrack/verticalThumb/horizontalTrack/horizontalThumb |
| VirtualList | `NativeVirtualListPart`, `NativeVirtualListPartScope`, `NativeVirtualListPartState`, `NativeVirtualListPartStyle`, `NativeVirtualListPartInteractions`, `NativeVirtualListStyle`, `NativeVirtualListInteractions` | root/viewport/item; composed item key + index |
| Split | `NativeSplitPart`, `NativeSplitPartState`, `NativeSplitPartStyle`, `NativeSplitStyle`, `NativeSplitInteractions` | root/pane1/pane2/trigger |
| Watermark | `NativeWatermarkPart`, `NativeWatermarkPartState`, `NativeWatermarkPartStyle`, `NativeWatermarkStyle`, `NativeWatermarkInteractions` | root/content/overlay |

Image preview uses an independent Inspector root. VirtualList only publishes
currently composed items. InfiniteScroll and VirtualList keep single ownership
of their internal scrollbar instead of publishing a second Scrollbar tree.
Watermark inspection properties expose only configuration metadata; watermark
text and arbitrary business content are not converted to stable keys. Empty
`style` and `interactions` install no extra pointer modifier, so overlays and
inactive surfaces retain their default pointer behavior.

```kotlin
NativeBreadcrumb(
    items = routes,
    style = NativeBreadcrumbStyle(
        link = NativeBreadcrumbPartStyle { state ->
            Modifier.alpha(if (state.routeActive) 1f else 0.7f)
        },
    ),
    interactions = NativeBreadcrumbInteractions(
        link = NativeBreadcrumbPartInteractions { scope ->
            NativeInteractions(onContextClick = { openRouteMenu(scope.index) })
        },
    ),
)

NativeVirtualList(
    items = records,
    key = { it.id },
    itemSize = 44.dp,
    style = NativeVirtualListStyle(
        item = NativeVirtualListPartStyle { state ->
            Modifier.alpha(if (state.scrolling) 0.92f else 1f)
        },
    ),
    interactions = NativeVirtualListInteractions(
        item = NativeVirtualListPartInteractions { scope ->
            NativeInteractions(onClick = { selectRecord(scope.key) })
        },
    ),
) { record, _ ->
    Text(record.title)
}
```

The V4-R6 display/layout batch closes the component customization matrix with
25 components. It intentionally uses two typed patterns:

- Root-only components use the generic `NativeRootPartStyle` resolver and a
  component-specific `Part`, `PartState`, `PartStyle`, `Style`, and
  `Interactions`. Internal Text, Canvas, repeated marquee copies, and layout
  measurement wrappers are not public anatomy.
- Structured components use `NativeStructuredPartStyle`. Repeated or
  shape-dependent parts additionally use `NativeStructuredPartInteractions`
  with a typed scope, so an interaction can resolve from the real item index
  without converting business content to a key.

| Root-only component | Typed customization API |
| --- | --- |
| Ellipsis | `NativeEllipsisPart`, `NativeEllipsisPartState`, `NativeEllipsisPartStyle`, `NativeEllipsisStyle`, `NativeEllipsisInteractions` |
| GradientText | `NativeGradientTextPart`, `NativeGradientTextPartState`, `NativeGradientTextPartStyle`, `NativeGradientTextStyle`, `NativeGradientTextInteractions` |
| Icon | `NativeIconPart`, `NativeIconPartState`, `NativeIconPartStyle`, `NativeIconStyle`, `NativeIconInteractions` |
| Typography | `NativeTypographyPart`, `NativeTypographyKind`, `NativeTypographyPartState`, `NativeTypographyPartStyle`, `NativeTypographyStyle`, `NativeTypographyInteractions` |
| Countdown | `NativeCountdownPart`, `NativeCountdownPartState`, `NativeCountdownPartStyle`, `NativeCountdownStyle`, `NativeCountdownInteractions` |
| Code | `NativeCodePart`, `NativeCodePartState`, `NativeCodePartStyle`, `NativeCodeStyle`, `NativeCodeInteractions` |
| NumberAnimation | `NativeNumberAnimationPart`, `NativeNumberAnimationPartState`, `NativeNumberAnimationPartStyle`, `NativeNumberAnimationStyle`, `NativeNumberAnimationInteractions` |
| Time | `NativeTimePart`, `NativeTimePartState`, `NativeTimePartStyle`, `NativeTimeStyle`, `NativeTimeInteractions` |
| Highlight | `NativeHighlightPart`, `NativeHighlightPartState`, `NativeHighlightPartStyle`, `NativeHighlightStyle`, `NativeHighlightInteractions` |
| Marquee | `NativeMarqueePart`, `NativeMarqueePartState`, `NativeMarqueePartStyle`, `NativeMarqueeStyle`, `NativeMarqueeInteractions` |
| Flex | `NativeFlexPart`, `NativeFlexPartState`, `NativeFlexPartStyle`, `NativeFlexStyle`, `NativeFlexInteractions` |
| Grid | `NativeGridPart`, `NativeGridPartState`, `NativeGridPartStyle`, `NativeGridStyle`, `NativeGridInteractions` |
| Space | `NativeSpacePart`, `NativeSpacePartState`, `NativeSpacePartStyle`, `NativeSpaceStyle`, `NativeSpaceInteractions` |
| Element | `NativeElementPart`, `NativeElementPartState`, `NativeElementPartStyle`, `NativeElementStyle`, `NativeElementInteractions` |

| Structured component | Typed customization API | Public anatomy |
| --- | --- | --- |
| Divider | `NativeDividerPart`, `NativeDividerPartState`, `NativeDividerPartStyle`, `NativeDividerStyle`, `NativeDividerInteractions` | root/leftLine/title/rightLine |
| Empty | `NativeEmptyPart`, `NativeEmptyPartState`, `NativeEmptyPartStyle`, `NativeEmptyStyle`, `NativeEmptyInteractions` | root/icon/description/extra |
| Log | `NativeLogPart`, `NativeLogPartState`, `NativeLogPartStyle`, `NativeLogStyle`, `NativeLogInteractions` | root/viewport/content/loader |
| QRCode | `NativeQRCodePart`, `NativeQRCodePartState`, `NativeQRCodePartStyle`, `NativeQRCodeStyle`, `NativeQRCodeInteractions` | root/code/icon |
| Statistic | `NativeStatisticPart`, `NativeStatisticPartState`, `NativeStatisticPartStyle`, `NativeStatisticStyle`, `NativeStatisticInteractions` | root/label/value/prefix/content/suffix |
| Thing | `NativeThingPart`, `NativeThingPartState`, `NativeThingPartStyle`, `NativeThingStyle`, `NativeThingInteractions` | root/avatar/main/header/title/headerExtra/description/content/footer/action |
| Badge | `NativeBadgePart`, `NativeBadgePartState`, `NativeBadgePartStyle`, `NativeBadgeStyle`, `NativeBadgeInteractions` | root/content/badge |
| Progress | `NativeProgressPart`, `NativeProgressPartScope`, `NativeProgressPartState`, `NativeProgressPartStyle`, `NativeProgressPartInteractions`, `NativeProgressStyle`, `NativeProgressInteractions` | root/rail/fill/indicator; fill is a real node only for line progress |
| Result | `NativeResultPart`, `NativeResultPartState`, `NativeResultPartStyle`, `NativeResultStyle`, `NativeResultInteractions` | root/icon/header/title/description/content/footer |
| Skeleton | `NativeSkeletonPart`, `NativeSkeletonPartScope`, `NativeSkeletonPartState`, `NativeSkeletonPartStyle`, `NativeSkeletonPartInteractions`, `NativeSkeletonStyle`, `NativeSkeletonInteractions` | root/item; item carries repeat index |
| Layout | `NativeLayoutPart`, `NativeLayoutPartState`, `NativeLayoutPartStyle`, `NativeLayoutStyle`, `NativeLayoutInteractions` | root/header/footer/content/sider/resizeHandle/trigger |

Empty style and interaction objects do not add pointer input modifiers. Inspector
properties contain only controlled configuration metadata: Ellipsis/Code/Time/
Highlight text, Log content, QRCode value, Statistic value, Thing business text,
and Result text stay out of the inspection model. Built-in behavior runs before
the hit part and root interaction; `consume()` stops only part-to-root
propagation.

```kotlin
NativeEllipsis(
    text = account.privateSummary,
    lineClamp = 2,
    partStyle = NativeEllipsisStyle(
        root = NativeEllipsisPartStyle { state ->
            Modifier.alpha(if (state.overflowed) 0.82f else 1f)
        },
    ),
    interactions = NativeEllipsisInteractions(
        root = NativeInteractions(onContextClick = ::openSummaryActions),
    ),
)

NativeSkeleton(
    repeat = 3,
    text = true,
    style = NativeSkeletonStyle(
        item = NativeSkeletonPartStyle { state ->
            Modifier.alpha(if (state.index == 0) 1f else 0.72f)
        },
    ),
    interactions = NativeSkeletonInteractions(
        item = NativeSkeletonPartInteractions { scope ->
            NativeInteractions(onClick = { inspectPlaceholder(scope.index) })
        },
    ),
)

NativeLayout(
    style = NativeLayoutStyle(
        sider = NativeLayoutPartStyle { state ->
            Modifier.alpha(if (state.collapsed) 0.86f else 1f)
        },
    ),
    interactions = NativeLayoutInteractions(
        trigger = NativeInteractions(onClick = ::recordSiderToggle),
    ),
) {
    NativeLayoutContent { Workspace() }
}
```

#### Button

- `NativeButton(text, modifier, type, tone, level, secondary, tertiary, quaternary, ghost, textMode, color, textColor, size, bordered, strong, dashed, block, round, circle, disabled, enabled, focusable, keyboard, loading, attrType, tagName, iconPlacement, icon, spinProps, pressRepeat, waveOverflowPadding, tag, tagOnHover, previewState, style, interactions, leading, trailing, content, onClick)`
- `NativeButtonGroup(modifier, vertical, size, waveOverflowPadding, content)`
- `NativeButtonBehavior(modifier, enabled, loading, focusable, keyboard, interactions, onClick, content)`
- Enums/models: `NativeButtonType`, `NativeButtonTone`, `NativeButtonLevel`,
  `NativeButtonAttrType`, `NativeButtonIconPlacement`, `NativeButtonSpinProps`,
  `NativeButtonPressRepeat`, `NativeButtonPreviewState`, `NativeButtonStyle`,
  `NativeButtonInteractions`.
- Prefer `tone = NativeButtonTone.*` plus `level = NativeButtonLevel.*` for new
  code. `type` preserves the familiar Naive shorthand, while `secondary`,
  `tertiary`, `quaternary`, `ghost`, and `textMode` are compatibility shortcuts
  for `level`.
- `loading` suppresses click and repeat input. `pressRepeat` calls `onClick` for
  a short tap; after the hold threshold it calls `onRepeat` at the configured
  interval and does not add a release click.
- `disabled` suppresses action events and active hover/focus. `loading` keeps
  hover/focus state but suppresses click, double-click, context-click, and
  long-press actions. A primary action calls the
  existing `onClick` first, then the hit part and root interaction handlers.
  `consume()` on the part prevents only the root interaction handler.
- `onFocusChange` currently fires only on `interactions.root`; label and icon
  styles receive the root's mirrored focus state.
- `NativeButtonPreviewState` forces a visual Hover or Pressed state for docs and
  screenshot fixtures. It is not business state and must not drive behavior.
- `attrType` and `tagName` are compatibility metadata only; they do not create
  DOM form submission or HTML tag behavior on any Compose target.

```kotlin
var saving by remember { mutableStateOf(false) }
var quantity by remember { mutableIntStateOf(1) }
val saveIcon = NativeXIcons["ionicons5:SaveOutline"]

LaunchedEffect(saving) {
    if (saving) {
        delay(500)
        saving = false
    }
}

NativeButtonGroup(size = NativeSize.Small) {
    NativeButton(
        text = "Save",
        tone = NativeButtonTone.Primary,
        level = NativeButtonLevel.Solid,
        loading = saving,
        icon = {
            saveIcon?.let { NativeXIcon(icon = it, size = 18.dp) }
        },
        onClick = { saving = true },
    )
    NativeButton(
        text = "Add",
        level = NativeButtonLevel.Secondary,
        iconPlacement = NativeButtonIconPlacement.Right,
        onClick = { quantity += 1 },
    )
    NativeButton(
        text = "+",
        level = NativeButtonLevel.Text,
        circle = true,
        pressRepeat = NativeButtonPressRepeat(
            thresholdMillis = 500,
            intervalMillis = 80,
            onRepeat = { quantity += 1 },
        ),
        onClick = { quantity += 1 },
    )
}
```

#### Icon

- `NativeIcon(modifier, size, color, depth, component, contentDescription, content)`
- `NativeIconWrapper(modifier, size, borderRadius, color, iconColor, content)`
- Optional xicons: `NativeXIcons.all`, `NativeXIcons.packs`,
  `NativeXIcons["ionicons5:Add"]`, `NativeXIcon(icon, size, tint)`.
- Use `component` for a Compose `DrawableResource`, or use `content` for an
  xicon or custom composable. A custom `content` slot owns its own accessibility
  semantics; `contentDescription` is applied to the `component` path.
- `depth` provides Naive-style muted icon levels and is clamped to `1..5`.
  An explicit `color` supplies the base color before depth alpha is applied.
- `NativeIconWrapper` is a colored icon tile, not a button. Wrap it in a real
  clickable control when it triggers an action.

```kotlin
val addIcon = NativeXIcons["ionicons5:Add"]

NativeSpace(align = NativeSpaceAlign.Center) {
    NativeIcon(size = 20.dp, color = Color(0xFF18A058)) {
        addIcon?.let { NativeXIcon(icon = it, size = 20.dp) }
    }
    NativeIcon(size = 20.dp, depth = 3) {
        addIcon?.let { NativeXIcon(icon = it, size = 20.dp) }
    }
    NativeIconWrapper(
        size = 32.dp,
        borderRadius = 6.dp,
        color = Color(0xFF2080F0),
    ) {
        addIcon?.let { NativeXIcon(icon = it, size = 18.dp) }
    }
}
```

#### Typography

- `NativeText(text/content, type, strong, italic, underline, delete, code, depth, tag)`
- `NativeA(text/content, onClick)`
- `NativeP`, `NativeH1`, `NativeH2`, `NativeH3`, `NativeH4`, `NativeH5`,
  `NativeH6`, `NativeH(level)`, `NativeBlockquote`, `NativeUl`, `NativeOl`,
  `NativeLi`, `NativeHr`
- Enums: `NativeTypographyType(Default, Primary, Info, Success, Warning, Error)`,
  `NativeTypographyDepth(One, Two, Three)`,
  `NativeTypographyHeadingPrefix(Bar)`.
- `NativeText` combines semantic tone, emphasis, decoration, inline-code style,
  and depth. `tag` is Naive compatibility metadata only; it does not create an
  HTML element.
- `NativeA` supplies link color and pointer affordance but has no `href`. Put
  route changes in `onClick`, or call `LocalNativeExternalUriHandler.current`
  from a coroutine for an external URL.
- `NativeH1` through `NativeH6` are convenience overloads. `NativeH(level)`
  clamps a dynamic level to `1..6`. `prefix = Bar` draws the heading marker;
  `alignText = true` moves that marker into the leading margin.
- `NativeOl(start)` owns numbering for nested `NativeLi` calls. `NativeLi`
  outside an ordered list uses the unordered bullet marker. `alignText` on
  headings, lists, and blockquotes removes their default leading indentation.

```kotlin
val externalUriHandler = LocalNativeExternalUriHandler.current
val scope = rememberCoroutineScope()

NativeText("Primary text", type = NativeTypographyType.Primary, strong = true)
NativeText("val answer = 42", code = true)
NativeText("Muted metadata", depth = NativeTypographyDepth.Three)
NativeA(
    text = "Open documentation",
    onClick = {
        scope.launch { externalUriHandler.open("https://example.com/docs") }
    },
)

NativeP("Paragraph text uses the typography paragraph spacing and line height.")
NativeH1("Heading 1", prefix = NativeTypographyHeadingPrefix.Bar)
NativeH2("Heading 2")
NativeH3("Heading 3")
NativeH4("Heading 4")
NativeH5("Heading 5")
NativeH6("Heading 6")
NativeH(level = dynamicHeadingLevel, type = NativeTypographyType.Info) {
    Text("Dynamic heading")
}

NativeBlockquote("Make state ownership explicit.")
NativeUl {
    NativeLi("Desktop")
    NativeLi("Android")
    NativeLi("Web/Wasm")
}
NativeOl(start = 3) {
    NativeLi("Validate")
    NativeLi("Release")
}
NativeHr()
```

#### Card

- `NativeCard(modifier, title, size, bordered, embedded, segmented, hoverable, closable, contentScrollable, contentHeight, headerModifier, onClose, cover, header, headerExtra, footer, action, targeted, headerScoped, style, interactions, content)`
- Models: `NativeCardSegmented`, `NativeCardSegment`, `NativeCardSize`,
  `NativeCardStyle`, `NativeCardInteractions`, and `NativeCardHeaderScope`.
- `cover`, `header`, `headerExtra`, `footer`, `action`, and the trailing content
  lambda are independent Compose slots. If `header` is provided, it replaces
  the text rendered from `title`.
- `NativeCardSegmented.content` and `.footer` accept `None`, `Line`, or `Soft`;
  `.action` controls the action-area separator. `NativeCardSegmented.All` uses
  line separators for every area.
- When `contentScrollable = true`, `contentHeight` is the maximum content
  viewport height. Short content keeps its intrinsic height; overflowing content
  scrolls inside that bound. The fallback maximum is `220.dp`.
- `closable` only renders the close control. The application owns visibility
  state and removes the card from composition in `onClose`.
- `style` and `interactions` target `root`, `header`, `content`, `footer`, and
  `action`. The hit part runs first, then root unless the part calls `consume()`.
  Card has no disabled/loading state; controls placed inside it own those states.
- Card focus callbacks are currently root-only. Desktop and pointer Web context
  actions fire on secondary release, while Android/touch uses `onLongPress`.
  Compose Web suppresses the canvas browser menu globally, so `KeepDefault`
  cannot restore it.
- `headerScoped` takes priority over `header`. Apply its `modifier` to the
  custom header root so the `NativePartStyle` remains attached, and read
  `state` for part-local hover/pressed visuals; Card root owns focus.

```kotlin
var cardEvent by remember { mutableStateOf("-") }

NativeCard(
    headerScoped = {
        Row(
            modifier = modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Custom header")
            Text(if (state.hovered) "Hover" else "Rest")
        }
    },
    footer = { Text("Footer") },
    action = { Text("Action") },
    style = NativeCardStyle(
        root = NativePartStyle { state ->
            Modifier.border(
                2.dp,
                if (state.hovered) Color(0xFF0891B2) else Color(0xFF64748B),
                RoundedCornerShape(8.dp),
            )
        },
        header = NativePartStyle { state ->
            Modifier.background(
                if (state.hovered) Color(0xFFECFEFF) else Color(0xFFF8FAFC),
            )
        },
        content = NativePartStyle { Modifier.background(Color.White) },
        footer = NativePartStyle { Modifier.background(Color(0xFFF1F5F9)) },
        action = NativePartStyle { Modifier.background(Color(0xFFFFF7ED)) },
    ),
    interactions = NativeCardInteractions(
        root = NativeInteractions(
            onContextClick = {
                cardEvent = "card context"
                it.consume()
            },
            onLongPress = { cardEvent = "card long press" },
            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
        ),
        header = NativeInteractions(
            onDoubleClick = {
                cardEvent = "header double click"
                it.consume()
            },
        ),
    ),
) {
    Text("Event: $cardEvent")
}
```

```kotlin
var cardVisible by remember { mutableStateOf(true) }

if (cardVisible) {
    NativeCard(
        title = "Release notes",
        size = NativeCardSize.Medium,
        closable = true,
        onClose = { cardVisible = false },
        hoverable = true,
        contentScrollable = true,
        contentHeight = 160.dp,
        segmented = NativeCardSegmented(
            content = NativeCardSegment.Line,
            footer = NativeCardSegment.Soft,
            action = true,
        ),
        headerExtra = {
            NativeTag(type = NativeTagType.Success) {
                NativeTagText("Stable")
            }
        },
        cover = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(Color(0xFF18A058)),
            )
        },
        footer = { NativeText("Published today", depth = NativeTypographyDepth.Three) },
        action = {
            NativeButton(
                text = "Open",
                level = NativeButtonLevel.Secondary,
                onClick = { /* navigate */ },
            )
        },
    ) {
        repeat(12) { index -> NativeText("Change ${index + 1}") }
    }
}
```

#### Divider

- `NativeDivider(text, modifier, titlePlacement, dashed)`
- `NativeDivider(modifier, titlePlacement, dashed, vertical, content)`
- Enum: `NativeDividerTitlePlacement(Left, Center, Right)`.
- The text overload is horizontal. Use the slot overload for custom title
  content or `vertical = true`.
- A vertical divider needs a bounded parent height, normally a `Row` whose
  children establish height. `titlePlacement`, `dashed`, and `content` apply to
  horizontal dividers; the vertical path renders a solid line only.

```kotlin
NativeDivider(
    text = "Overview",
    titlePlacement = NativeDividerTitlePlacement.Left,
    dashed = true,
)

Row(
    modifier = Modifier.height(IntrinsicSize.Min),
    verticalAlignment = Alignment.CenterVertically,
) {
    NativeText("Draft")
    NativeDivider(
        modifier = Modifier.fillMaxHeight().padding(horizontal = 12.dp),
        vertical = true,
    )
    NativeText("Published")
}
```

#### Tag

- `NativeTag(modifier, type, size, color, round, bordered, closable, disabled, strong, checkable, checked, defaultChecked, triggerClickOnClose, icon, avatar, onClick, onClose, onUpdateChecked, onCheckedChange, content)`
- `NativeTagText(text, modifier)`
- Models: `NativeTagType(Default, Primary, Success, Info, Warning, Error)`,
  `NativeTagColor`.
- Prefer controlled state for checkable business filters: pass `checked` and
  write the new value back from `onUpdateChecked`. Use `defaultChecked` only
  for intentionally uncontrolled UI.
- Checking and closing are separate modes. A checkable tag does not render its
  close control. For a closable tag, remove the item from application state in
  `onClose`.
- `triggerClickOnClose = false` keeps the close action separate from the root
  `onClick`; set it to `true` only when both callbacks are intentionally needed.
- Use `NativeTagText` for normal tag labels so text sizing and inherited tag
  colors remain correct. The `icon` and `avatar` slots are mutually prioritized,
  with `icon` rendered first when both are supplied.

```kotlin
var selected by remember { mutableStateOf(false) }
var visible by remember { mutableStateOf(true) }

NativeTag(
    checkable = true,
    checked = selected,
    onUpdateChecked = { selected = it },
) {
    NativeTagText("Selected")
}

if (visible) {
    NativeTag(
        type = NativeTagType.Info,
        closable = true,
        triggerClickOnClose = false,
        onClose = { visible = false },
    ) {
        NativeTagText("Compose")
    }
}
```

#### Badge

- `NativeBadge(value, modifier, max, dot, type, show, showZero, processing, color, offset, valueContent, content)`
- Enum: `NativeBadgeType(Default, Success, Error, Warning, Info)`.
- Numeric values above `max` render as `"max+"`. Zero is hidden unless
  `showZero = true`; nonnumeric strings are displayed as-is.
- `dot` renders a status dot instead of the value. `processing` adds the status
  wave animation. `show` controls visibility without removing the marked
  content.
- `valueContent` replaces the rendered value and makes the badge visible even
  when `value` is null. `offset` is relative to the marked content's top-right
  badge position.

```kotlin
var unread by remember { mutableIntStateOf(3) }

NativeBadge(
    value = unread,
    max = 99,
    showZero = false,
) {
    NativeButton(text = "Inbox", onClick = { unread = 0 })
}

NativeBadge(
    dot = true,
    type = NativeBadgeType.Success,
    processing = true,
)

NativeBadge(
    valueContent = { NativeText("NEW", strong = true) },
) {
    NativeAvatar(text = "A", round = true)
}
```

#### Avatar

- `NativeAvatar(text, size, customSize, round, circle, bordered, color, textColor)`
- `NativeAvatar(src, fallbackSrc, objectFit, lazy, round, circle, bordered, color, textColor, onLoad, onError, placeholder, fallback, content)`
- `NativeAvatarText(text)`
- `NativeAvatarGroup(options, max, size, customSize, vertical, expandOnHover, avatar, rest)`
- `NativeAvatarGroup(content)`
- Models: `NativeAvatarObjectFit`, `NativeAvatarGroupOption`,
  `NativeAvatarGroupAvatarScope`, `NativeAvatarGroupRestScope`.
- The text overload delegates to `NativeAvatarText`, which scales a long label
  down to fit one line. Use the slot/image overload for an icon, a custom label,
  or an image with `placeholder` and `fallback` content.
- In the option-based `NativeAvatarGroup`, `max` reserves the last visible
  position for the rest avatar when options overflow. Customize individual
  avatars with `avatar(scope)` and the overflow item with `rest(scope)`.
- The slot-based group is useful when the child avatars are already composed.
  Group context supplies a shared size, round shape, border, and overlap.
- `expandOnHover` expands overlap on pointer devices. Touch layouts remain
  collapsed because they do not have a persistent hover state; use application
  state and a different composition when tap-to-expand is required.

```kotlin
NativeSpace(align = NativeSpaceAlign.Center) {
    NativeAvatar(text = "AB", round = true, size = NativeSize.Medium)
    NativeAvatar(
        src = avatarUrl,
        fallbackSrc = fallbackAvatarUrl,
        objectFit = NativeAvatarObjectFit.Cover,
        round = true,
        placeholder = { NativeSkeleton(modifier = Modifier.fillMaxSize()) },
        fallback = { NativeAvatarText("?") },
    )
    NativeAvatar(round = true) {
        NativeAvatarText("UI")
    }
}

val people = listOf(
    NativeAvatarGroupOption(src = aliceUrl, label = "Alice", key = "alice"),
    NativeAvatarGroupOption(src = bobUrl, label = "Bob", key = "bob"),
    NativeAvatarGroupOption(label = "Chen", key = "chen"),
    NativeAvatarGroupOption(label = "Dina", key = "dina"),
)

NativeAvatarGroup(
    options = people,
    max = 3,
    customSize = 40.dp,
    expandOnHover = true,
    avatar = { scope ->
        NativeAvatar(
            src = scope.option.src,
            fallback = { NativeAvatarText(scope.option.label?.take(1) ?: "?") },
            content = { NativeAvatarText(scope.option.label?.take(1) ?: "?") },
        )
    },
    rest = { scope -> NativeAvatar(text = "+${scope.rest}") },
)

NativeAvatarGroup(size = NativeSize.Small) {
    NativeAvatar(text = "A")
    NativeAvatar(text = "B")
    NativeAvatar(text = "C")
}
```

- Platform support follows `NativeImage`: text/icon/avatar layout works in
  common code. Image avatars load on Desktop and Android, including SVG
  rasterization on both targets. Web/Wasm image avatars can load ordinary
  bitmap sources through browser fetch/decode and SVG sources through Skiko
  rasterization; keep text/fallback content for `file:` URI or cross-origin
  sources without CORS.

#### Empty And Result

- `NativeEmpty(text, modifier, iconColor, textColor, verticalPadding, size, showIcon, showDescription, icon, extra)`
- `NativeEmptyIcon(color, modifier)`
- `NativeResult(modifier, status, size, title, description, icon, footer, content)`
- Enums: `NativeEmptySize(Tiny, Small, Medium, Large, Huge)`,
  `NativeResultStatus(Info, Success, Warning, Error, Status403, Status404, Status418, Status500)`,
  `NativeResultSize(Small, Medium, Large, Huge)`.
- `NativeEmpty` uses the active NativeUI locale for its default description.
  The custom `icon` slot receives the resolved color and icon size; `extra` is
  rendered below the description. `showIcon` and `showDescription` are
  independent.
- `NativeEmptyIcon` renders the built-in empty illustration. Call it directly
  only when recreating or composing the default icon behavior.
- `NativeResult` provides built-in status icons for Info/Success/Warning/Error
  and bundled status illustrations for 403/404/418/500. `icon` replaces the
  default graphic, `content` adds detail below the description, and `footer`
  is the action area.

```kotlin
NativeEmpty(
    text = "No projects",
    size = NativeEmptySize.Large,
    icon = { color, size ->
        NativeEmptyIcon(color = color, modifier = Modifier.size(size))
    },
    extra = {
        NativeButton(
            text = "Create project",
            tone = NativeButtonTone.Primary,
            onClick = { /* create */ },
        )
    },
)

NativeResult(
    status = NativeResultStatus.Success,
    size = NativeResultSize.Medium,
    title = "Deployment complete",
    description = "The new version is available.",
    content = { NativeText("Version 2.4.0", depth = NativeTypographyDepth.Three) },
    footer = {
        NativeButton(
            text = "Open release",
            level = NativeButtonLevel.Secondary,
            onClick = { /* navigate */ },
        )
    },
)
```

#### Gradient Text

- `NativeGradientText(text, modifier, type, size, fontSize, gradient, color)`
- `NativeGradientText(modifier, type, size, fontSize, gradient, color, content)`
- Models: `NativeGradientTextType(Primary, Info, Success, Warning, Error, Danger)`,
  `NativeGradientTextGradient`.
- Prefer `gradient`. `color` is a compatibility alias and takes precedence when
  both are supplied. `Danger` resolves to the same theme tone as `Error`.
- `size` takes precedence over `fontSize`. The string overload renders one
  non-wrapping line; the slot overload applies a gradient `LocalTextStyle`, so
  child text should inherit that style instead of overriding its brush.
- `NativeGradientTextGradient.Linear` uses CSS angle semantics: `0` degrees
  points up and `90` points right. Use `Custom(brush)` for more than two stops
  or a non-linear Compose brush.

```kotlin
NativeGradientText(
    text = "NativeUI",
    size = 32.sp,
    gradient = NativeGradientTextGradient.Linear(
        from = Color(0xFF18A058),
        to = Color(0xFF2080F0),
        degrees = 90f,
    ),
)

NativeGradientText(
    gradient = NativeGradientTextGradient.Custom(
        Brush.linearGradient(
            listOf(Color(0xFFD03050), Color(0xFFF0A020), Color(0xFF18A058)),
        ),
    ),
) {
    Text("Custom brush")
}
```

#### Highlight

- `NativeHighlight(text, patterns, modifier, caseSensitive, autoEscape, highlightStyle, highlightTag, highlightClass, selectable, style, softWrap, overflow, maxLines)`
- Model: `NativeHighlightSegment`.
- Matching is case-insensitive by default. With `autoEscape = true`, every
  pattern is literal text; set it to `false` only when patterns are trusted
  regular expressions. Empty patterns are ignored, and an invalid combined
  regex leaves the original text unhighlighted.
- `highlightStyle` controls the mark background and text span style. The
  component draws background ranges itself so matched spaces remain continuous
  across a line. `highlightTag` and `highlightClass` are DOM compatibility
  metadata and have no visual effect in Compose.
- `selectable = true` is the default. Use the standard `style`, `softWrap`,
  `overflow`, and `maxLines` parameters for the surrounding text layout.

```kotlin
var query by remember { mutableStateOf("compose web") }
val patterns = query.split(' ').filter { it.isNotBlank() }

NativeTextField(value = query, onValueChange = { query = it })
NativeHighlight(
    text = "Compose Multiplatform targets Desktop, Android, and Web.",
    patterns = patterns,
    caseSensitive = false,
    autoEscape = true,
    highlightStyle = SpanStyle(
        background = Color(0xFFFFE58F),
        fontWeight = FontWeight.SemiBold,
    ),
    maxLines = 2,
)
```

#### Ellipsis

- `NativeEllipsis(text, modifier, lineClamp, expandTrigger, tooltip, tooltipPlacement, tooltipContent, color, fontSize, fontWeight, lineHeight, style)`
- `NativePerformantEllipsis(...)`
- Enum: `NativeEllipsisExpandTrigger.Click`.
- With no `lineClamp`, the collapsed form uses one line. Tooltip content is
  shown only after text layout reports actual overflow and is hidden while the
  text is expanded.
- Click expansion requires both `lineClamp` and
  `expandTrigger = NativeEllipsisExpandTrigger.Click`; clicking toggles between
  the clamped and full text. On touch-only targets, the default tooltip's Hover
  trigger resolves to Click through NativeUI's platform capability fallback.
- `tooltipContent` replaces the full-text tooltip body. Set `tooltip = false`
  when the surrounding UI already exposes the complete value.
- `NativePerformantEllipsis` keeps the same API but avoids overflow measurement,
  tooltip state, and expansion state during initial rendering on Desktop and
  hover-capable Web. It upgrades to the full renderer after the first pointer
  hover. Android and touch-only Web use the full renderer immediately so tap
  tooltip and click expansion remain available.
- Use the performant form for large tables, virtual lists, or menus. The
  one-time renderer upgrade can restart transient pointer/layout state, so use
  regular `NativeEllipsis` when the individual item is already highly stateful.

```kotlin
NativeEllipsis(
    text = longDescription,
    modifier = Modifier.width(280.dp),
    lineClamp = 2,
    expandTrigger = NativeEllipsisExpandTrigger.Click,
    tooltipContent = { NativeText("Click the text to expand") },
)

NativePerformantEllipsis(
    text = tableRow.description,
    modifier = Modifier.width(180.dp),
    tooltipPlacement = NativeTooltipPlacement.Right,
)
```

#### Code

- `NativeCode(code, modifier, language, trim, highlighter, hljs, uri, inline, wordWrap, showLineNumbers, internalFontSize, internalNoHighlight, color, fontSize, fontWeight, style)`
- Models: `NativeCodeHighlighter`, `NativeCodeHighlightColors`.

#### QR Code

- `NativeQRCode(value, modifier, color, backgroundColor, iconSrc, iconSize, iconBackgroundColor, iconBorderRadius, size, padding, errorCorrectionLevel, type)`
- Enums: `NativeQRCodeErrorCorrectionLevel(L, M, Q, H)`,
  `NativeQRCodeType(Canvas, Svg)`.
- The QR matrix is generated in common code, so the component itself works on
  Desktop, Android and Web/Wasm.
- Desktop-only helpers: `nativeQRCodeToPngBytes(...)` and
  `nativeQRCodeToBufferedImage(...)`. Do not call them from common,
  Android or Web code; use a platform download/share bridge instead.
- `iconSrc` is rendered through `NativeImageRasterized` on Desktop, Android and
  Web/Wasm. Web/Wasm supports ordinary bitmap sources and SVG sources. The QR
  code remains scannable without the center icon if the icon source fails.

#### Image

- `NativeImage(src, modifier, alt, width, height, previewSrc, fallbackSrc, objectFit, previewDisabled, lazy, previewModifier, showToolbar, showToolbarTooltip, toolbarStyle, controller, onLoad, onError, placeholder, error, renderToolbar)`
- `NativeImageGroup(srcList, modifier, show, defaultShow, current, defaultCurrent, showToolbar, showToolbarTooltip, toolbarStyle, onUpdateShow, onUpdateCurrent, onPreviewPrev, onPreviewNext, renderToolbar, content)`
- `NativeImagePreview(src, show, defaultShow, showToolbar, showToolbarTooltip, previewModifier, toolbarStyle, onUpdateShow, onClose, renderToolbar)`
- `NativeImagePreview(srcList, current, show, defaultShow, showToolbar, showToolbarTooltip, previewModifier, toolbarStyle, onUpdateShow, onUpdateCurrent, onClose, onPreviewPrev, onPreviewNext, renderToolbar)`
- Controller: `rememberNativeImageController()`.
- Models: `NativeImageObjectFit`, `NativeImageToolbarAction`,
  `NativeImageToolbarScope`, `NativeImageToolbarStyle`, `NativeImageLoadResult`,
  and `NativePainterLoadResult`.
- Use a controller only for method-like preview opening. Keep load state in the
  component callbacks:

```kotlin
val imageController = rememberNativeImageController()

NativeImage(
    src = photoUrl,
    fallbackSrc = fallbackPhotoUrl,
    width = 160.dp,
    height = 120.dp,
    objectFit = NativeImageObjectFit.Cover,
    controller = imageController,
    placeholder = { NativeSkeleton(modifier = Modifier.fillMaxSize()) },
    error = { NativeResult(status = NativeResultStatus.Error, title = "Image failed") },
)

NativeButton(
    text = "Preview",
    onClick = { imageController.showPreview() },
)
```

Use `rememberNativeImagePainter` when a standard Compose `Image` or another
Painter consumer should use NativeUI's loader. It shares the same bounded
bitmap cache, source/fallback order, SVG rasterization, and Desktop/Android/Wasm
backend as `NativeImage`; `rasterSize` is part of the cache key. When neither
source can be decoded, `NativePainterLoadResult.Error.cause` retains the actual
final failure when the platform backend supplies one.

```kotlin
when (val result = rememberNativeImagePainter(
    src = photoUrl,
    fallbackSrc = fallbackPhotoUrl,
    rasterSize = IntSize(256, 256),
)) {
    NativePainterLoadResult.Loading -> NativeSkeleton(Modifier.size(128.dp))
    is NativePainterLoadResult.Success -> Image(
        painter = result.painter,
        contentDescription = "Profile photo",
        modifier = Modifier.size(128.dp),
    )
    is NativePainterLoadResult.Error -> NativeResult(
        status = NativeResultStatus.Error,
        title = result.cause?.message ?: "Image failed",
    )
}
```

Treat `NativePainterLoadResult` as explicit asynchronous state. Do not retain a
Painter by source string yourself or add a second image cache around this API.
An invalid/non-positive raster size is treated as unspecified. The fallback is
attempted only after the primary source fails; a successful fallback produces
`Success`. Use `clearNativeImageMemoryCache()` only at an application-owned
boundary such as account teardown or explicit memory-pressure handling. It
clears decoded bitmaps retained by the process-wide NativeImage cache; later
loads repopulate it. Do not clear it during recomposition or after every image.

```kotlin
import xyz.labmem.compose.nativeui.components.clearNativeImageMemoryCache

fun releaseAccountScopedImages() {
    clearNativeImageMemoryCache()
}
```

- For a business-owned gallery, control both visibility and current index.
  `NativeImageGroup` automatically collects child image sources when `srcList`
  is omitted:

```kotlin
var previewVisible by remember { mutableStateOf(false) }
var currentImage by remember { mutableIntStateOf(0) }

NativeImageGroup(
    show = previewVisible,
    current = currentImage,
    onUpdateShow = { previewVisible = it },
    onUpdateCurrent = { currentImage = it },
) {
    NativeSpace {
        imageUrls.forEach { source ->
            NativeImage(
                src = source,
                width = 96.dp,
                height = 72.dp,
                objectFit = NativeImageObjectFit.Cover,
            )
        }
    }
}
```

- Do not pass `show` or `current` without applying `onUpdateShow` and
  `onUpdateCurrent`; doing so creates a read-only preview that cannot close or
  move to another image.
- Platform support: Desktop keeps the full Naive-style preview overlay,
  toolbar, drag/zoom/rotate and download behavior, including HTTP/HTTPS,
  `file:` URI, local file path and SVG rasterization.
- Android supports bitmap and SVG rasterization for HTTP/HTTPS, `file:` URI,
  `content://` URI and local paths. `content://` loading depends on an
  installed Android bridge such as `NativeAndroidUploadBridge(context)`.
  Preview opens a lightweight full-screen overlay with mask, close,
  previous/next, rotate, original-size and zoom toolbar actions. Install
  `NativeAndroidImageBridge(context)` to enable toolbar download; Android 10+
  saves to `Downloads/NativeUI`, while older Android versions use the app's
  external downloads directory to avoid storage permission. Network images
  require the app host to declare Android `INTERNET` permission. Prefer HTTPS:
  Android 9+ blocks cleartext `http://` unless the host deliberately configures
  a scoped Network Security Config as shown in [Android Host And Bridges](#android-host-and-bridges).
- Web/Wasm loads ordinary bitmap images through browser `fetch` + Compose image
  decode and rasterizes SVG sources through Skiko for HTTP/HTTPS, `data:` URLs,
  same-origin absolute paths and relative paths. Download triggers a browser
  anchor download. Preview opens the same lightweight overlay as Android.
  `file:` URI access, drag-to-pan, keyboard shortcuts and thumbnail-origin
  animation are not implemented on Android/Web; keep a placeholder/error slot
  for failed loads.

#### Alert

- `NativeAlert(text, modifier, title, type, bordered, closable, showIcon, onClose, onAfterLeave, icon)`
- `NativeAlert(modifier, title, type, bordered, closable, showIcon, onClose, onAfterLeave, icon, header, content)`
- Enum: `NativeAlertType(Default, Info, Success, Warning, Error)`.

### Layout And Scrolling

#### Space And Flex

- `NativeSpace(modifier, vertical, size, horizontalSize, verticalSize, preset, wrap, inline, reverse, rtl, align, justify, stretchCrossAxis, content)`
- `NativeFlex(modifier, align, inline, justify, size, vertical, reverse, wrap, content)`
- Enums: `NativeSpacePreset(Small, Medium, Large)`,
  `NativeSpaceAlign(Start, Center, End, Baseline, Stretch)`,
  `NativeSpaceJustify(Start, Center, End, SpaceBetween, SpaceAround, SpaceEvenly)`.

Use `NativeSpace` when its typed axis enums describe the layout. `NativeFlex`
accepts Naive-compatible axis words such as `"center"` and `"space-between"`;
unknown values resolve to the start edge rather than becoming CSS.

```kotlin
NativeSpace(
    size = 12.dp,
    align = NativeSpaceAlign.Center,
    justify = NativeSpaceJustify.SpaceBetween,
) {
    NativeButton(text = "Cancel", onClick = ::dismiss)
    NativeButton(text = "Save", type = NativeButtonType.Primary, onClick = ::save)
}

NativeFlex(align = "center", justify = "space-between", wrap = true) {
    Text("Actions")
    NativeButton(text = "Run", onClick = ::run)
}
```

#### Grid

- `NativeGrid(modifier, cols, colsResponsive, xGap, yGap, xGapResponsive, yGapResponsive, responsive, itemResponsive, collapsed, collapsedRows, layoutShiftDisabled, itemModifier, content)`
- `NativeGridItem(modifier, span, offset, suffix, spanResponsive, offsetResponsive, content)`
- Models: `NativeResponsiveInt`, `NativeResponsiveDp`,
  `NativeGridResponsiveMode(Self, Screen)`.

#### Layout

- `NativeLayout(modifier, hasSider, siderPlacement, embedded, inverted, position, bordered, rounded, scrollable, scrollbarMode, onScroll, controller, state, stateKey, content)`
- `NativeLayoutHeader(modifier, height, paddingHorizontal, paddingVertical, inverted, bordered, position, content)`
- `NativeLayoutFooter(...)`
- `NativeLayoutContent(modifier, padded, padding, embedded, inverted, position, scrollable, scrollbarMode, onScroll, controller, state, stateKey, content)`
- `NativeLayoutSider(modifier, width, minWidth, maxWidth, collapsedWidth, collapsed, defaultCollapsed, breakpointWidth, resizable, embedded, inverted, bordered, position, layoutPosition, collapseMode, animationDurationMs, animationEasing, showCollapsedContent, showTrigger, triggerContent, onUpdateCollapsed, onAfterEnter, onAfterLeave, onUpdateWidth, scrollable, scrollbarMode, onScroll, controller, state, stateKey, content)`
- Controllers/state: `rememberNativeLayoutState()`,
  `rememberNativeLayoutScrollController()`.
- Enums: `NativeLayoutSiderPosition`, `NativeLayoutPosition`,
  `NativeLayoutSiderCollapseMode`, `NativeLayoutSiderTrigger`,
  `NativeLayoutScrollbarMode`.

#### Scrollbar

- `rememberNativeScrollbarState(verticalScrollState, horizontalScrollState)`
- `NativeScrollbar(modifier, state, xScrollable, size, trigger, xPlacement, yPlacement, contentPadding, inverted, onScroll, content)`
- `NativeLazyScrollbar(modifier, state, trigger, size, yPlacement, itemSize, estimatedItemSize, estimatedItemSizeForContentType, itemContentType, liveScrollOnThumbDrag, inverted, contentPadding, verticalArrangement, horizontalAlignment, content)`
- `NativeLazyVerticalScrollbar(...)`
- `NativeScrollStateVerticalScrollbar(...)`
- `NativeScrollStateHorizontalScrollbar(...)`
- Enums: `NativeScrollbarTrigger(Hover, None)`,
  `NativeScrollbarXPlacement(Top, Bottom)`,
  `NativeScrollbarYPlacement(Left, Right)`.
- `NativeScrollbarState` owns vertical and horizontal `ScrollState`. Its
  `scrollTo`, `scrollBy`, `scrollToTop`, and `scrollToBottom` methods are
  suspend functions and use physical `Int` pixels.
- `Hover` means contextual visibility, not mouse-only visibility: regular and
  lazy scrollbars appear on pointer hover, while content is actively scrolling
  on Android or touch Web, and while the thumb is being dragged. `None` keeps
  the rail visible whenever content actually overflows.
- `NativeScrollbar` composes all content and is appropriate for documents or
  moderately sized text. Use `NativeLazyScrollbar` or `NativeVirtualList` for
  large item collections. Lazy scrollbar estimates are most stable when fixed
  `itemSize` describes a uniform row. For variable rows, provide a stable
  `estimatedItemSize`; `estimatedItemSizeForContentType` together with
  `itemContentType` can refine that baseline for heterogeneous rows. The
  content-type callback is sampled at at most 64 evenly distributed positions,
  rather than scanned across every item, and visible measurements
  then progressively correct the scrollbar estimate. Keep both callbacks pure
  and O(1). A thumb target for rows that have never been measured is necessarily
  an estimate; use exact `itemSize` when precise large-list positioning matters.

#### Virtual List

- `rememberNativeVirtualListState(lazyListState)` creates the state owner. Keep
  one state per logical list when the list can be hidden and shown again.
- `NativeVirtualList(items, itemSize, modifier, state, defaultScrollIndex, defaultScrollKey, paddingTop, paddingBottom, itemResizable, ignoreItemResize, scrollbarTrigger, key, contentType, onScroll, itemContent)`
- `itemSize` is a `Dp` fixed height when `itemResizable = false`. With
  `itemResizable = true`, it becomes the minimum and estimated height, while
  each item may measure taller. `ignoreItemResize = true` deliberately restores
  fixed-height behavior for the cheaper Naive-style performance tradeoff.
- Always provide `key` when items can be inserted, removed, reordered, or
  addressed through `defaultScrollKey`. For a heterogeneous list, provide
  `contentType`; items whose composable structure is compatible should return
  the same type so Compose can reuse compositions efficiently.
- `defaultScrollIndex` and `defaultScrollKey` are initial defaults, not
  controlled scroll positions. The state consumes the first resolvable target
  once. An initially empty asynchronous list waits for data, while later item
  refreshes do not pull the user back to the default. Any explicit state scroll
  cancels a still-pending default target.
- `onScroll` reports `(firstVisibleIndex, firstVisibleOffsetPx)` only when the
  pair changes. The offset and all state `scrollOffset` / `top` arguments are
  physical `Int` pixels because they map to `LazyListState`; `itemSize` and
  paddings remain density-independent `Dp`.
- `NativeVirtualListState` methods:
  - `scrollTo(left, top)` and `animateScrollTo(left, top)` scroll to an absolute
    vertical pixel distance. `left` is a compatibility no-op because the list
    is vertical.
  - `scrollToIndex` / `animateScrollToIndex` address an item index.
  - `scrollToKey` / `animateScrollToKey` search the supplied item list and
    return `false` without moving when the key is absent.
  - `scrollToTop`, `scrollToBottom`, and `animateScrollToBottom` cover the list
    edges; an empty list is a no-op.
  - `scrollTo(options, items, keyOf)` accepts
    `NativeVirtualListScrollToOptions(top, index, key, position, scrollOffset, animated)`.
    Item targets are clamped to the current list and unresolved targets return
    `false`. `NativeVirtualListScrollPosition` is `Top` or `Bottom`.
- `scrollbarTrigger = Hover` shows the rail on pointer hover. It also appears
  while content is actively scrolling on Android and touch Web, and remains
  visible during thumb dragging. `None` means the scrollbar is always visible.
- All three targets use Compose `LazyColumn`, so virtualization, state, keys,
  and dynamic measurement are shared. Naive's DOM-only `items-style`,
  `visible-items-tag`, `visible-items-props`, `on-wheel`, and ResizeObserver
  callback are not mirrored; use `Modifier`, item content, pointer input, and
  `onSizeChanged` / `onGloballyPositioned` in the caller.

```kotlin
sealed interface FeedItem {
    val id: String
}

data class FeedHeader(
    override val id: String,
    val title: String,
) : FeedItem

data class FeedMessage(
    override val id: String,
    val author: String,
    val body: String,
) : FeedItem

@Composable
fun ActivityFeed(items: List<FeedItem>) {
    val state = rememberNativeVirtualListState()
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeSpace {
            NativeButton(
                text = "Unread",
                onClick = {
                    scope.launch {
                        state.scrollTo(
                            options = NativeVirtualListScrollToOptions(
                                key = "message-200",
                                animated = true,
                            ),
                            items = items,
                            keyOf = FeedItem::id,
                        )
                    }
                },
            )
            NativeButton(
                text = "Latest",
                onClick = {
                    scope.launch {
                        state.animateScrollToBottom(items.size)
                    }
                },
            )
        }

        NativeVirtualList(
            items = items,
            itemSize = 44.dp,
            state = state,
            defaultScrollKey = "message-200",
            itemResizable = true,
            key = FeedItem::id,
            contentType = { item ->
                when (item) {
                    is FeedHeader -> "header"
                    is FeedMessage -> "message"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp),
        ) { item, _ ->
            when (item) {
                is FeedHeader -> Text(
                    text = item.title,
                    modifier = Modifier.padding(12.dp),
                    fontWeight = FontWeight.Bold,
                )
                is FeedMessage -> Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(item.author, fontWeight = FontWeight.Medium)
                    Text(item.body)
                }
            }
        }
    }
}
```

#### Split

- `NativeSplit(modifier, direction, size, defaultSize, min, max, disabled, resizeTriggerSize, keyboardStep, watchProps, doubleClickToReset, snapPoints, snapThreshold, pane1Modifier, pane2Modifier, resizeTrigger, onUpdateSize, onResetByDoubleClick, onDragStart, onDragMove, onDragEnd, first, second)`
- Value model: `NativeSplitValue.Ratio(Float)` stores a `0f..1f` pane ratio;
  `NativeSplitValue.Px(Dp)` stores a fixed logical pixel size. Keep `size`,
  `min`, `max`, `defaultSize`, and `snapPoints` in the same value kind.
- Enums: `NativeSplitDirection(Horizontal, Vertical)`,
  `NativeSplitWatchProp(DefaultSize)`.
- Put Split in a container with bounded width and height. The component cannot
  derive useful pane sizes from an unbounded lazy-list measurement.
- Prefer controlled state for application layouts:

```kotlin
var splitSize by remember {
    mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.35f))
}

NativeSplit(
    modifier = Modifier.fillMaxWidth().height(320.dp),
    size = splitSize,
    onUpdateSize = { splitSize = it },
    min = NativeSplitValue.Ratio(0.2f),
    max = NativeSplitValue.Ratio(0.8f),
    keyboardStep = 8.dp,
    doubleClickToReset = true,
    first = { NavigationPane() },
    second = { EditorPane() },
)
```

- Mouse and touch drag the divider. Once focused, the divider also responds to
  left/right or up/down keys by `keyboardStep`. Desktop/Web show `ew-resize`
  or `ns-resize`; Android shows the corresponding system cursor for an
  attached pointer. Touch-only devices keep the same drag behavior without a
  hover cursor.

#### Affix And BackTop

- `NativeAffix(scrollState, modifier, top, bottom, triggerTop, triggerBottom, position, content)`
- `NativeBackTop(scrollState, modifier, right, bottom, visibilityHeight, show, onUpdateShow, onClick, position, accessibilityLabel, content)`
- `NativeBackTop(lazyListState, ...)`
- Enums: `NativeAffixPosition(Fixed, Absolute)`,
  `NativeBackTopPosition(Relative, Fixed)`.

Pass the same state that drives the scroll container. Let `NativeBackTop`
derive visibility unless the caller intentionally owns `show`.

```kotlin
val articleScroll = rememberScrollState()
Box(Modifier.fillMaxSize()) {
    Column(Modifier.verticalScroll(articleScroll)) {
        NativeAffix(scrollState = articleScroll, top = 12.dp) {
            NativeButton(text = "Pinned action", onClick = ::save)
        }
        ArticleBody()
    }
    NativeBackTop(scrollState = articleScroll)
}
```

#### Watermark

- `rememberNativeWatermarkOverlayHostState()`
- `NativeWatermarkOverlayHost(modifier, state, content)`
- `NativeWatermark(modifier, content, image, cross, debug, fullscreen, width, height, zIndex, xGap, yGap, xOffset, yOffset, rotate, globalRotate, textAlign, selectable, fontSize, fontFamily, fontStyle, fontWeight, fontColor, lineHeight, imageWidth, imageHeight, imageOpacity, contentSlot)`
- Enums: `NativeWatermarkTextAlign(Left, Center, Right)`,
  `NativeWatermarkFontStyle(Normal, Italic, Oblique)`.
- Text watermarks are cross-platform. Image watermarks load image/SVG sources on
  Desktop and Android. Web/Wasm image watermarks load ordinary bitmap sources
  through browser fetch/decode and SVG sources through Skiko rasterization.
- Compose note: for page-local watermarks, wrap the target area instead of using
  fullscreen.

### Navigation

#### Router

- `NativeRoute(path, name, children, content)`
- `rememberNativeRouter(routes, initialRoute)`
- `NativeRouterProvider(router, content)`
- `NativeRouterOutlet(fallback)`
- `NativeRouteLink(to, enabled, replace, content)`
- Router methods: `navigate`, `replace`, `back`, `forward`, `isActive`.
- Models: `NativeRouteTarget`, `NativeRouteLocation`, `NativeRouter`.
- Compose note: use this router for app navigation. Do not emulate browser
  history or `window.location`.

#### Menu

- `NativeMenu(options, modifier, mode, value, defaultValue, expandedKeys, defaultExpandedKeys, defaultExpandAll, disabled, show, collapsed, collapsedWidth, iconSize, collapsedIconSize, accordion, inverted, responsive, indent, rootIndent, dropdownPlacement, dropdownSize, verticalScrollState, onVerticalOptionPositioned, renderLabel, renderIcon, renderExtra, expandIcon, controller, onUpdateValue, onSelect, onUpdateExpandedKeys, watchProps)`
- Models: `NativeMenuOption`, `NativeMenuGroupOption`,
  `NativeMenuDividerOption`.
- Enums: `NativeMenuMode(Vertical, Horizontal)`,
  `NativeMenuWatchProp(DefaultValue, DefaultExpandedKeys)`.
- Controller: `rememberNativeMenuController()`.

#### Tabs

- `NativeTabs(panes, value, onValueChange, modifier, type, size, position, fullWidth, justifyContent, trigger, beforeChange, indicatorVersion, addable, addableDisabled, onAdd, closable, onClose, autoScrollToSelected, autoScrollToEndOnAdd, barWidth, tabMinWidth, tabsPadding, tabModifier, addTabModifier, prefix, suffix, style, interactions)`
- `NativeTabs(items, selectedIndex, onSelectedChange, disabledIndices, closableIndices, tabContent, style, interactions, ...)`
- `NativeTabsContent(panes/items, value/selectedIndex, animated, placement, displayDirective, panePadding, content)`
- Models: `NativeTabPane`.
- Customization: `NativeTabsPart`, `NativeTabsPartScope`,
  `NativeTabsPartState`, `NativeTabsPartStyle`,
  `NativeTabsPartInteractions`, `NativeTabsStyle`, `NativeTabsInteractions`.
- Enums: `NativeTabsType(Bar, Line, Segment, Card)`,
  `NativeTabsSize(Small, Medium, Large)`,
  `NativeTabsTrigger(Click, Hover)`,
  `NativeTabsPosition(Top, Bottom, Left, Right)`,
  `NativeTabsDisplayDirective(If, Show, ShowLazy)`,
  `NativeTabsJustifyContent`.

#### Breadcrumb

- `NativeBreadcrumb(modifier, separator, content)`
- `NativeBreadcrumb(items, modifier, separator)`
- Model: `NativeBreadcrumbItemSpec`.
- Use `NativeRouteLink` or `onClick` handlers for Compose routing.

#### Page Header

- `NativePageHeader(modifier, title, subtitle, extra, onBack, header, avatar, titleContent, subtitleContent, extraContent, back, footer, content)`
- Put `NativeBreadcrumb` in `header` or above the page header when route
  context is important.

#### Pagination

- `NativePagination(modifier, simple, page, defaultPage, itemCount, pageCount, defaultPageCount, showSizePicker, pageSize, defaultPageSize, pageSizes, showQuickJumper, size, disabled, pageSlot, responsive, displayOrder, showQuickJumpDropdown, onUpdatePage, onUpdatePageSize, prefix, suffix, prev, next, goto, label)`
- Models: `NativePaginationSizeOption`, `NativePaginationInfo`,
  `NativePaginationLabelInfo`, `NativePaginationPageItem`,
  `NativePaginationPageItemsInfo`.
- Enums: `NativePaginationDisplaySection(Pages, SizePicker, QuickJumper)`,
  `NativePaginationItemType`.
- Responsive: set `responsive = NativeResponsiveMode.Off` to prevent compact
  pagination.

#### Steps

- `NativeSteps(modifier, current, status, size, vertical, responsive, contentPlacement, onUpdateCurrent, finishIcon, errorIcon, steps)`
- `NativeSteps(..., content)` with DSL scope.
- Models: `NativeStepSpec`.
- Enums: `NativeStepStatus(Process, Finish, Error, Wait)`,
  `NativeStepsContentPlacement(Right, Bottom)`.
- Responsive: `Auto` switches to vertical in compact widths unless `vertical`
  is explicitly set.

#### Anchor

`NativeAnchor` is a table of contents connected to an explicit Compose scroll
container. It does not inspect DOM ids or change a browser URL hash. The caller
owns the scroll state, registers every target with `NativeAnchorTarget`, and
passes the same `NativeAnchorState` to the visible anchor.

**State ownership**

- `rememberNativeAnchorState(scrollState)` creates `NativeAnchorState`. The
  supplied `ScrollState` must be the exact instance used by the document's
  `NativeScrollbar` or `NativeAnchorViewport`.
- `NativeAnchorState.activeHref` is the normalized href selected from the
  current scroll position. It changes during user scrolling, link clicks and
  controller scrolling.
- `NativeAnchorState.targetedHref` records only the latest visible Anchor link
  click. It is useful when an application wants a Compose equivalent of CSS
  `:target`. Plain scrolling and `NativeAnchorController.scrollTo` do not change
  it.
- `rememberNativeAnchorController()` creates `NativeAnchorController` with
  `scrollTo(href)`. Bind one controller to one visible Anchor at a time. Rapid
  consecutive calls are last-command-wins, so an older animation cannot restore
  an obsolete active href when it finishes.
- `ScrollState.value`, `ScrollState.maxValue` and registered target coordinates
  are physical pixels. `bound` remains a `Dp` API and is converted internally.

**Public API**

- `NativeAnchor(state, modifier, type, showRail, showBackground, bound,
  ignoreGap, internalScrollable, maxHeight, affix, top, bottom, triggerTop,
  triggerBottom, position, controller, links)` is the data-driven overload.
- `NativeAnchor(..., content: NativeAnchorScope.() -> Unit)` is the DSL overload.
  `NativeAnchorScope.link(title, href, key, children)` creates text links;
  `link(href, key, titleContent, children)` supplies a composable title slot.
- `NativeAnchor(activeHref, onNavigate, ..., links)` and its DSL overload are
  controlled entries for `LazyListState`, paged containers, or other external
  positioning models. `activeHref` owns the visible selection and `onNavigate`
  receives a normalized `#id`; this mode does not require `NativeAnchorTarget`.
- `NativeAnchorLinkSpec(key, title, href, titleContent, children)` is the
  data model. Supply a stable `key` when links can be inserted, removed or
  reordered. Without one, a unique normalized href is used; duplicate hrefs
  fall back to positional identity.
- `NativeAnchorHost(state, modifier, additionalStates, content)` registers
  targets inside an already-owned scroll container. `additionalStates` lets two
  or more Anchor configurations observe the same document, for example an
  `ignoreGap = true` comparison.
- `NativeAnchorViewport(state, modifier, xScrollable, trigger, contentPadding,
  content)` is the convenient owned viewport. It creates the internal
  `NativeScrollbar` around its content.
- `NativeAnchorTarget(id, modifier, content)` registers one destination and
  renders its content. Target ids should be unique in a shared host.
- `NativeAnchorType.Rail` matches Naive UI's default rail and moving marker.
  `NativeAnchorType.Block` uses an active block background and ignores
  `showRail`.

Href and target ids accept either `section` or `#section` and normalize both to
`#section`. Blank strings, `#` alone, and strings containing a second `#` are
invalid and are ignored. There is no implicit target discovery: every valid
link that must scroll needs a matching `NativeAnchorTarget`.
The controlled overload is the exception because the caller maps each href to
its own external destination.

**Existing scrollbar and data-driven links**

Use `NativeAnchorHost` when the application already owns a `NativeScrollbar`.
The scroll state is deliberately created once and shared by all three objects:

```kotlin
val documentScrollState = rememberScrollState()
val anchorState = rememberNativeAnchorState(documentScrollState)
val scrollbarState = rememberNativeScrollbarState(
    verticalScrollState = documentScrollState,
)
val links = remember {
    listOf(
        NativeAnchorLinkSpec(
            key = "guide",
            title = "Guide",
            href = "#guide",
            children = listOf(
                NativeAnchorLinkSpec(
                    key = "install",
                    title = "Install",
                    href = "#install",
                ),
                NativeAnchorLinkSpec(
                    key = "usage",
                    title = "Usage",
                    href = "#usage",
                ),
            ),
        ),
        NativeAnchorLinkSpec(key = "api", title = "API", href = "#api"),
    )
}

Row(
    modifier = Modifier.fillMaxWidth().height(420.dp),
    horizontalArrangement = Arrangement.spacedBy(20.dp),
) {
    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
        NativeScrollbar(state = scrollbarState) {
            NativeAnchorHost(
                state = anchorState,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(32.dp),
                ) {
                    NativeAnchorTarget("guide") { Text("Guide") }
                    NativeAnchorTarget("install") { InstallSection() }
                    NativeAnchorTarget("usage") { UsageSection() }
                    NativeAnchorTarget("api") { ApiSection() }
                    Spacer(Modifier.height(260.dp))
                }
            }
        }
    }

    NativeAnchor(
        state = anchorState,
        links = links,
        modifier = Modifier.width(180.dp),
    )
}
```

Do not create one `ScrollState` for `rememberNativeAnchorState` and a different
one for `rememberNativeScrollbarState`. That makes active resolution observe a
different scroll position from the viewport.

**Owned viewport, DSL and controller**

Use `NativeAnchorViewport` when Anchor may own the document viewport itself:

```kotlin
val anchorState = rememberNativeAnchorState()
val anchorController = rememberNativeAnchorController()

Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
        modifier = Modifier.fillMaxWidth().height(360.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        NativeAnchorViewport(
            state = anchorState,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            trigger = NativeScrollbarTrigger.None,
            contentPadding = 12.dp,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(28.dp)) {
                NativeAnchorTarget("overview") { OverviewSection() }
                NativeAnchorTarget("examples") { ExamplesSection() }
                NativeAnchorTarget("api") { ApiSection() }
                Spacer(Modifier.height(220.dp))
            }
        }

        NativeAnchor(
            state = anchorState,
            controller = anchorController,
            modifier = Modifier.width(180.dp),
        ) {
            link("Overview", "#overview", key = "overview")
            link("Examples", "#examples", key = "examples")
            link(href = "#api", key = "api", titleContent = {
                NativeText(type = NativeTypographyType.Success, text = "API")
            })
        }
    }

    NativeSpace {
        NativeButton(text = "Overview") {
            anchorController.scrollTo("overview")
        }
        NativeButton(text = "API") {
            anchorController.scrollTo("#api")
        }
    }
}
```

`scrollTo` clamps through the underlying `ScrollState`. Near the document end,
the target may not physically reach `bound`; Anchor keeps the commanded href
active until the user performs a real subsequent scroll.

**Configuration guidance**

- `bound = 12.dp` activates a target when its top reaches that viewport offset.
- `ignoreGap = false` clears active state in a blank gap after the previous
  target has completely left the viewport. Set `true` to keep the last passed
  target active through gaps.
- `showBackground` affects Rail only. `showRail = false` hides the rail while
  retaining the links and active text styling.
- `internalScrollable = true` wraps the link list in `NativeScrollbar`; combine
  it with `maxHeight` for long tables of contents. This scrolls the Anchor list,
  not the target document.
- `affix = true` delegates to `NativeAffix`. `top`, `bottom`, `triggerTop`,
  `triggerBottom` and `position` have the same meaning as on `NativeAffix`, and
  the affix listens to `state.scrollState`.
- Override visual tokens through
  `NativeComponentThemeOverrides.anchor`. Do not hardcode rail and active colors
  around the component when a theme override can express the same requirement.

```kotlin
NativeAnchor(
    state = anchorState,
    type = NativeAnchorType.Block,
    internalScrollable = true,
    maxHeight = 220.dp,
) {
    link("Overview", "#overview")
    link("Examples", "#examples")
    link("API", "#api")
}
```

**Platform and performance behavior**

| Platform | Behavior |
| --- | --- |
| Desktop | Mouse hover/press colors, clickable pointer icon, wheel/trackpad document scrolling and keyboard activation from Compose clickable semantics are available. |
| Android | Uses the same target geometry and active resolver. Touch has press/click feedback; hover collection and mouse pointer work are skipped on touch-only devices. External mouse behavior follows reported platform capabilities. |
| Web/Wasm | Uses Compose Canvas targets, not DOM anchors. Browser hashes, back/forward history and native `scrollIntoView()` are not synchronized. Mouse Web supports hover; touch Web uses press/click. |

Targets write their absolute content position only when layout coordinates
change. Scrolling observes the shared `ScrollState` with `snapshotFlow` and runs
one linear active-target pass; it does not remeasure and rewrite every target on
every scroll frame. Rail/background size and color animations read animated
state during layout or draw so the entire Anchor subtree does not recompose per
animation frame. For very large dynamic tables of contents, keep title slots
lightweight, provide explicit stable keys, avoid duplicate target ids, and split
thousands of links into smaller navigation groups because active resolution is
O(number of registered links) per scroll update.

### Input Components

#### Text Field

- `rememberNativeInputController()`
- `NativeTextField(value, onValueChange, modifier, placeholder, type, password, size, status, disabled, readOnly, round, bordered, clearable, loading, showCount, maxLength, countGraphemes, allowInput, countFormatter, textDecoration, textAlign, contentHorizontalPadding, singleLine, rows, autosize, resizable, minRows, maxRows, onEnter, onFocus, onBlur, onChange, onClear, onKeyDown, onFocusChange, previewState, slots, showPasswordToggle, showPasswordOn, passwordVisibleIcon, passwordInvisibleIcon, controller, passivelyActivated, onKeyUp, loadingBeforeSuffix)`
- `NativeTextArea(value, onValueChange, ...)`
- `NativePairInput(startValue, endValue, onStartValueChange, onEndValueChange, modifier, separator, placeholderStart, placeholderEnd, size, status, disabled, readOnly, round, bordered, clearable, loading, allowInput, suffix, onValueChange, onChange, onEnter, onFocus, onBlur, onClear, onKeyDown, onFocusChange, passivelyActivated, onKeyUp)`
- `NativeInputGroup(modifier, content)`
- `NativeInputGroupLabel(text/content, modifier, size, bordered)`
- `countNativeGraphemes(value)` counts Unicode extended grapheme clusters.
- Models/enums: `NativeFieldSlots`, `NativeInputType`, `NativePasswordShowOn`,
  `NativeInputPreviewState`, `NativePairInputSource`, `NativePairInputMeta`.
- `maxLength` and `showCount` use Unicode code points by default. Pass
  `countGraphemes = ::countNativeGraphemes` when emoji, combining marks,
  regional-indicator flags, or complex scripts must count as one
  user-perceived character. Desktop uses ICU4J, Android uses platform ICU, and
  Web/Wasm uses a cached `Intl.Segmenter`; Web falls back to a lightweight
  segmenter only when the browser has no `Intl.Segmenter` support.

```kotlin
var biography by remember { mutableStateOf("") }

NativeTextArea(
    value = biography,
    onValueChange = { biography = it },
    showCount = true,
    maxLength = 12,
    countGraphemes = ::countNativeGraphemes,
)
```

#### Input Number

- `NativeInputNumber(value, onValueChange, modifier, autofocus, placeholder, size, status, disabled, readOnly, bordered, clearable, loading, round, min, max, step, precision, showButton, buttonPlacement, keyboard, updateValueOnInput, parse, format, validator, onFocus, onBlur, onClear, controller, prefix, suffix, addIcon, minusIcon)`
- Models: `NativeInputNumberKeyboard`.
- Enum: `NativeInputNumberButtonPlacement(Right, Both)`.
- `precision` is clamped to `0..100`, fixes the displayed decimal places, and
  disables `updateValueOnInput`. Desktop, Android, and Web/Wasm use the same
  decimal `HALF_UP` implementation, so `1.005` with `precision = 2` becomes
  `1.01` on every target.
- Set `parse` and `format` together for units, currency, or grouped digits. Any
  custom parser or formatter also disables immediate updates while typing; the
  value is committed when the input is validated, stepped, or blurred.

```kotlin
var amount by remember { mutableStateOf<Double?>(1.005) }

NativeInputNumber(
    value = amount,
    onValueChange = { amount = it },
    min = 0.0,
    step = 0.01,
    precision = 2,
    clearable = true,
    prefix = { Text("$") },
)
```

#### Input OTP

- `rememberNativeInputOtpController()`
- `NativeInputOtp(value, defaultValue, onUpdateValue, modifier, length, block, size, disabled, mask, readOnly, status, gap, placeholder, allowInput, onFocus, onBlur, onFinish, controller, content)`
- Models: `NativeInputOtpUpdateMeta`, `NativeInputOtpDefaultSlotScope`.
- Enum: `NativeInputOtpUpdateSource(Input, Delete, Paste)`.

#### Auto Complete

`NativeAutoComplete` is a controlled text field plus a lazy suggestion popup. It
does not own a `defaultValue`: the caller must store every value emitted by
`onValueChange`. Use `null` when a clear action must remain distinguishable from
an empty string; the rendered input displays both as empty.

```kotlin
fun NativeAutoComplete(
    value: String?,
    onValueChange: (String?) -> Unit,
    options: List<NativeAutoCompleteEntry> = emptyList(),
    modifier: Modifier = Modifier,
    append: Boolean = false,
    blurAfterSelect: Boolean = false,
    clearAfterSelect: Boolean = false,
    bordered: Boolean? = null,
    clearable: Boolean? = null,
    disabled: Boolean? = null,
    loading: Boolean? = null,
    placeholder: String? = null,
    placement: NativeAutoCompletePlacement = NativeAutoCompletePlacement.BottomStart,
    getShow: ((String) -> Boolean)? = null,
    showEmpty: Boolean = false,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    zIndex: Float = 0f,
    menuMaxHeight: Dp = 320.dp,
    onSelect: ((String) -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    renderLabel: (@Composable (NativeAutoCompleteOption, Boolean) -> Unit)? = null,
    renderOption: (@Composable (NativeAutoCompleteOption, Boolean, () -> Unit) -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    input: (@Composable (NativeAutoCompleteInputScope) -> Unit)? = null,
    style: NativeAutoCompleteStyle = NativeAutoCompleteStyle(),
    interactions: NativeAutoCompleteInteractions = NativeAutoCompleteInteractions(),
    controller: NativeAutoCompleteController? = null,
)
```

**Options and selection**

- `NativeAutoCompleteEntry` is the sealed parent of
  `NativeAutoCompleteOption` and `NativeAutoCompleteGroupOption`.
- `NativeAutoCompleteOption(label, value = label, disabled = false)` uses
  `label` as visible text and as the text written to the input. `value` is the
  stable identity sent to `onSelect`. A disabled option is visible but is
  skipped by pointer and keyboard selection.
- `NativeAutoCompleteGroupOption(key, label, children)` inserts a nonselectable
  group header followed by its children. Keep every group `key` unique.
- Keep every option `value` unique across the full flattened menu. Values and
  group keys back Lazy row identity and keyboard pending identity; duplicates
  are ambiguous and may also violate Compose Lazy key requirements.
- Selection calls `onSelect(option.value)` first. It then calls
  `onValueChange`: `null` when `clearAfterSelect=true`, current text plus
  `option.label` when `append=true`, otherwise `option.label`.
  `clearAfterSelect` takes precedence over `append`.
- Selecting or clearing triggers Form `Input` and `Change` validation. Normal
  typing triggers `Input`; focus and blur trigger their corresponding Form
  events.

**Popup, field, and slots**

- `getShow` receives the displayed string, including `""` for `value=null`.
  Without it, a focused field shows suggestions only for nonempty text.
  Returning true is still subject to focus, enabled state, activation, and
  option availability.
- `showEmpty=true` permits an empty popup. `empty` replaces its default
  `NativeEmpty`; with `showEmpty=false`, no popup is mounted for zero options.
- `placement` supports `TopStart`, `Top`, `TopEnd`, `RightStart`, `Right`,
  `RightEnd`, `BottomStart`, `Bottom`, `BottomEnd`, `LeftStart`, `Left`, and
  `LeftEnd`. It is the preferred placement; the follower flips at window edges.
- `menuMaxHeight` is clamped to at least `0.dp` and is also capped by the theme's
  medium option height, vertical padding, and `menuMaxOptionCount`. The popup
  matches the measured trigger width. `zIndex` controls its overlay order.
- `bordered`, `clearable`, `disabled`, `size`, and `status` use an explicit
  argument first, then AutoComplete component defaults or FormItem context.
  An outer disabled FormItem cannot be re-enabled by `disabled=false`.
- `loading=null` does not reserve the loading suffix. Passing either `true` or
  `false` reserves that suffix position; only true animates it. Loading does not
  disable existing suggestions, so disable the field or clear options if a
  request must block selection.
- `placeholder=null` uses `NativeLocale.inputPlaceholder`. `prefix` and `suffix`
  are forwarded only to the built-in `NativeTextField`; a custom `input` must
  render its own adornments.
- `renderLabel(option, selected)` replaces label content.
  `renderOption(option, selected, select)` replaces content inside the managed
  option row. AutoComplete has no selected-row state, so `selected` is always
  false; pending, disabled, pressed, click handling, padding, and row identity
  remain owned by the component.

**Custom input and controller**

`NativeAutoCompleteInputScope` contains `value`, `handleInput`, `handleFocus`,
`handleBlur`, `handleKeyDown`, resolved `size`, `status`, `disabled`, and
`inputController`. A custom input must forward all applicable values and
handlers. In particular, pass `inputController` to `NativeTextField`,
`NativeTextArea`, or another compatible field; otherwise the outer
`NativeAutoCompleteController.focus()` and `blur()` cannot reach the rendered
input.

Create the outer controller with `rememberNativeAutoCompleteController()`.
`focus()` is a no-op while disabled and `blur()` always attempts to clear input
focus. One controller belongs to one active AutoComplete. Its stable binding
reads current disabled/input state, and owner-aware cleanup prevents a disposed
old owner from clearing a newer owner's actions.

```kotlin
var value by remember { mutableStateOf("") }
var selectedId by remember { mutableStateOf<String?>(null) }
val controller = rememberNativeAutoCompleteController()
val options = remember(value) {
    val local = value.substringBefore('@')
    listOf("gmail.com", "example.com").map { domain ->
        val email = "$local@$domain"
        NativeAutoCompleteOption(label = email, value = email)
    }
}

NativeAutoComplete(
    value = value,
    onValueChange = { value = it.orEmpty() },
    options = options,
    clearable = true,
    placeholder = "Email",
    controller = controller,
    onSelect = { stableValue -> selectedId = stableValue },
)
```

For a multiline custom trigger, forward the complete contract:

```kotlin
var value by remember { mutableStateOf("") }
val controller = rememberNativeAutoCompleteController()

NativeAutoComplete(
    value = value,
    onValueChange = { value = it.orEmpty() },
    options = listOf(
        NativeAutoCompleteGroupOption(
            key = "commands",
            label = "Commands",
            children = listOf(
                NativeAutoCompleteOption(label = "/assign", value = "assign"),
                NativeAutoCompleteOption(label = "/close", value = "close"),
            ),
        ),
    ),
    getShow = { it.startsWith('/') },
    controller = controller,
    input = { scope ->
        NativeTextArea(
            value = scope.value.orEmpty(),
            onValueChange = scope.handleInput,
            size = scope.size,
            status = scope.status,
            disabled = scope.disabled,
            onFocus = scope.handleFocus,
            onBlur = scope.handleBlur,
            onKeyDown = scope.handleKeyDown,
            controller = scope.inputController,
            autosize = true,
            minRows = 2,
            maxRows = 4,
        )
    },
)
```

**Keyboard, platforms, and performance**

- Up/Down move through enabled options and wrap at the ends. Enter selects the
  pending option. Escape closes the popup without changing the value. Pending
  navigation scrolls only when the target is outside the visible viewport, so
  moving among visible rows does not repeatedly pin each row to the top.
- Desktop and Web hardware keyboards use the same key contract. Android soft
  IME actions are not a substitute for option navigation; touch an option or
  use an attached keyboard. A custom text field must continue to let Compose
  own IME composition and should only forward the provided key callback.
- Mouse-capable Desktop/Web receive hover and pointer cursors. Android and
  touch Web receive pressed option feedback, and the lazy scrollbar remains
  visible during active touch scrolling even without hover.
- The menu uses `LazyColumn`, so only visible option rows compose. Flattening
  options and building enabled-target maps are linear when `options` changes;
  keyboard movement is constant-time. Use immutable/stable option lists and do
  not rebuild unchanged custom slot lambdas on every frame.
- AutoComplete does not debounce, cancel, or order remote requests. Keep query,
  loading, options, request generation, and errors in application state; use a
  `LaunchedEffect(query)`/Flow debounce and discard stale responses. Avoid
  shipping thousands of unfiltered suggestions even though row composition is
  lazy.
- Desktop, Android, and Web/Wasm share value, selection, grouping, Form, popup,
  and lazy-menu behavior. Naive UI's `inputProps`, `menuProps`,
  `scrollbarProps`, `to`, and DOM/Teleport events are intentionally not primary
  Compose APIs; use `modifier`, slots, theme defaults, and the popup placement
  API instead.

#### Mention

`NativeMention` edits an inline token at the current caret and anchors a lazy
suggestion popup to that caret. It supports both single-line and multiline
state-based Compose text fields. Use the string-prefix overload for one trigger
or the list-prefix overload for several triggers; all other parameters and
behavior are the same.

```kotlin
fun NativeMention(
    options: List<NativeMentionOption> = emptyList(),
    modifier: Modifier = Modifier,
    autosize: NativeMentionAutosize? = null,
    type: NativeMentionType = NativeMentionType.Text,
    separator: String = " ",
    bordered: Boolean? = null,
    disabled: Boolean? = null,
    value: String? = null,
    defaultValue: String = "",
    controlled: Boolean = false,
    loading: Boolean = false,
    prefix: String = "@", // overload: prefix: List<String>
    placeholder: String = "",
    placement: NativeMentionPlacement = NativeMentionPlacement.BottomStart,
    menuMaxHeight: Dp = 224.dp,
    menuScrollConfig: NativeMentionMenuScrollConfig = NativeMentionMenuScrollConfig(),
    size: NativeSize? = null,
    renderLabel: (@Composable (NativeMentionRenderState) -> Unit)? = null,
    status: NativeStatus? = null,
    filter: (String, NativeMentionOption) -> Boolean = defaultStartsWithFilter,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onUpdateValue: ((String) -> Unit)? = null,
    onSearch: ((pattern: String, prefix: String) -> Unit)? = null,
    onSelect: ((NativeMentionOption, prefix: String) -> Unit)? = null,
    onFocus: ((NativeMentionFocusEvent) -> Unit)? = null,
    onBlur: ((NativeMentionFocusEvent) -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    style: NativeMentionStyle = NativeMentionStyle(),
    interactions: NativeMentionInteractions = NativeMentionInteractions(),
    controller: NativeMentionController? = null,
)
```

**Value ownership**

- `value != null` automatically selects controlled mode. The caller must commit
  each `onUpdateValue` result.
- `controlled=true, value=null` is an explicitly controlled empty field. This is
  different from omitting `value`; it never falls back to `defaultValue`.
- With `controlled=false, value=null`, `defaultValue` initializes internal state
  once. Later `defaultValue` changes do not reset user input.
- The component mirrors the latest controlled value internally. If a controlled
  owner rejects an edit, the state-based text field is restored to the supplied
  value while preserving a valid caret offset.
- Typing and selecting call `onUpdateValue` and trigger Form `Input` plus
  `Change`. Focus and blur trigger their Form events. Initial composition while
  unfocused does not emit a synthetic blur.

```kotlin
var text by remember { mutableStateOf<String?>(null) }

NativeMention(
    value = text,
    controlled = true,
    onUpdateValue = { text = it },
    options = listOf(
        NativeMentionOption(value = "alice", label = "Alice"),
        NativeMentionOption(value = "bob", label = "Bob"),
    ),
    defaultValue = "@ignored",
    placeholder = "Write a message",
)
```

**Token parsing and insertion**

- `prefix` accepts one string or a list. Empty entries are removed; an empty
  resulting list falls back to `"@"`. Compose Mention supports multi-character
  and emoji prefixes instead of truncating them to one UTF-16 code unit.
- Parsing examines only text before a collapsed caret and stops after the latest
  `separator`, newline, or carriage return. For overlapping prefixes such as
  `":"` and `"::"`, it chooses the match whose end is nearest the caret, then
  the longest match at that end.
- `onSearch(pattern, prefix)` fires once for each distinct prefix/pattern pair
  while the menu is active. Closing and reopening permits the same search again.
- The default `filter` is case-sensitive `startsWith` against `option.label` or
  `option.value`. The `filter` function itself participates in memoization keys,
  so changing it immediately recomputes visible options. Remember expensive
  custom filters when their behavior is unchanged.
- Selection preserves the typed prefix, replaces only the pattern after it with
  `option.value`, and appends `separator` unless the following text already
  starts with that separator. Multi-character separators are supported; an
  empty separator argument falls back to one space.
- The caret is placed after the inserted value and after an already-existing
  separator. `onUpdateValue` and Form validation run before
  `onSelect(option, prefix)`.
- Every `NativeMentionOption.value` must be unique because it is also the Lazy
  row key. `label` is display/filter text; `value` is inserted. `disabled=true`
  keeps the row visible but excludes it from pointer and keyboard selection.

**Field, popup, and rendering**

- `NativeMentionType.Text` is single-line. `Textarea` is multiline.
  `autosize=null` gives Textarea a three-row manual resize handle.
  `NativeMentionAutosize(minRows, maxRows)` enables automatic growth and removes
  that handle. Row counts are clamped to at least one and `maxRows` cannot be
  below `minRows`.
- Text line height is defined in sp and converted through current density and
  font scale before the dp container is calculated. Android large-text settings
  therefore grow fixed and autosized fields instead of clipping lines.
- `bordered`, `disabled`, `size`, and `status` resolve from explicit arguments,
  FormItem context, and Input component defaults. An outer disabled FormItem
  cannot be overridden by `disabled=false`.
- `loading=true` keeps the popup open but replaces options/empty content with a
  loading spinner. `empty` replaces the default `NativeEmpty` only when loading
  is false and the filtered list is empty.
- `placement` supports all twelve `Top*`, `Right*`, `Bottom*`, and `Left*`
  variants and flips at window edges. The anchor is the visible caret, not the
  whole field. Single-line horizontal scroll and Textarea vertical scroll are
  subtracted in physical pixels whenever the text scroll position changes.
- `menuMaxHeight` is clamped to at least `0.dp` and to the theme's medium option
  height, vertical padding, and `menuMaxOptionCount` cap.
- `NativeMentionMenuScrollConfig(enabled=true, width=4.dp)` controls the lazy
  scrollbar. Negative width becomes zero. It appears while a mouse is hovering
  or while touch scrolling is active.
- Menu width is bounded to `146..260.dp`. Plain label measurements are cached
  for the current options/text style, so each pattern change only selects cached
  widths instead of measuring every label again.
- Global `renderLabel` has priority over `NativeMentionOption.render`; both
  receive `NativeMentionRenderState(option, highlighted, onSelect)`.
  `highlighted` means keyboard/hover pending, not a committed selected value.
  The outer row still owns disabled, pressed, hover, click, padding, and Lazy key
  behavior. Call `state.onSelect()` from an inner command only when explicit
  selection is intended.

**Controller and keyboard**

Create `NativeMentionController` with `rememberNativeMentionController()`.
`focus()` is disabled while the field is disabled. `blur()` closes the menu and
clears focus. One controller belongs to one active Mention. Stable delegates
read current state, and identity-aware cleanup prevents an old owner from
clearing actions installed by a newer owner.

- Up/Down skip disabled options and wrap. Enter selects pending. Escape closes
  without changing text.
- Pending movement uses constant-time enabled-index maps and scrolls only when
  the target leaves the current viewport; visible rows are not repeatedly
  pinned to the top.
- Desktop and Web hardware keyboards share this behavior. Android soft IME
  actions are not arrow-key menu navigation. Compose's state-based field owns
  IME composition; do not implement a second text buffer around Mention.

```kotlin
val controller = rememberNativeMentionController()
var text by remember { mutableStateOf("Assign to ::") }

NativeMention(
    value = text,
    onUpdateValue = { text = it },
    controlled = true,
    prefix = listOf("@", "::", "😀"),
    separator = " ",
    options = listOf(
        NativeMentionOption(value = "alice", label = "Alice"),
        NativeMentionOption(value = "bob", label = "Bob", disabled = true),
    ),
    controller = controller,
    renderLabel = { state ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(state.option.label)
            if (state.highlighted) Text(" pending")
        }
    },
)
```

**Remote search and platforms**

Mention does not debounce, cancel, or order remote work. Own the active `Job`,
loading flag, result list, and errors in application state. Cancel the prior job
or use Flow `collectLatest`; otherwise an older response may replace a newer
query.

```kotlin
val scope = rememberCoroutineScope()
var requestJob by remember { mutableStateOf<Job?>(null) }
var loading by remember { mutableStateOf(false) }
var options by remember { mutableStateOf(emptyList<NativeMentionOption>()) }

NativeMention(
    type = NativeMentionType.Textarea,
    options = options,
    loading = loading,
    prefix = listOf("@", "#"),
    autosize = NativeMentionAutosize(minRows = 2, maxRows = 6),
    onSearch = { pattern, activePrefix ->
        requestJob?.cancel()
        requestJob = scope.launch {
            loading = true
            try {
                delay(250)
                options = listOf(
                    NativeMentionOption(
                        value = "$activePrefix$pattern-result",
                        label = "$pattern result",
                    ),
                )
            } finally {
                loading = false
            }
        }
    },
)
```

- Desktop and mouse Web add hover pending and pointer cursors. Android and touch
  Web use pressed option feedback and keep the scrollbar visible during active
  touch scrolling.
- Desktop, Android, and Web/Wasm share controlled state, prefix parsing,
  insertion, Form integration, caret anchoring, placement, lazy options, and
  render priority. Naive UI's DOM `to`, `scrollbarProps`, and `internalDebug`
  are represented by Compose popup behavior, `menuScrollConfig`, and tests
  rather than copied as DOM APIs.
- `onUpdateShow` is a visibility notification, not a controlled `show` input.
  Use it for analytics or adjacent state, not to force the popup open without a
  valid focused caret context.

#### Select And Popselect

- `rememberNativeSelectController()`
- `NativeSelect(options, value, onValueChange, modifier, values, onValuesChange, multiple, placeholder, disabled, clearable, filterable, remote, tag, loading, size, menuSize, status, bordered, showArrow, showCheckmark, keyboard, consistentMenuWidth, menuMaxHeight, virtualScroll, maxTagCount, clearFilterAfterSelect, clearCreatedOptionsOnClear, showOnFocus, show, placement, fallbackOption, onCreate, filter, onSearch, onScroll, onClear, onFocus, onBlur, onShowChange, onValueChangeWithOption, onValuesChangeWithOptions, renderLabel, renderOption, renderTag, header, action, empty, arrow, controller)`
- `NativeTypedSelect(options, value, onValueChange, modifier, values, onValuesChange, multiple, ... )`
- `NativePopselect(options, value, onValueChange, modifier, values, onValuesChange, multiple, cancelable, disabled, show, defaultShow, trigger, placement, size, scrollable, virtualScroll, showCheckmark, delayMillis, durationMillis, keepAliveOnHover, flip, animated, controller, onUpdateShow, onClickOutside, onValueChangeWithOption, onValuesChangeWithOptions, renderLabel, nodeProps, header, action, empty, content)`
- `NativeTypedPopselect(...)`
- Models: `NativeSelectOption`, `NativeSelectGroupOption`,
  `NativeTypedSelectOption<T>`, `NativeTypedSelectGroupOption<T>`,
  `NativePopselectNodeProps`.
- Enum: `NativeSelectPlacement(BottomStart, BottomEnd, TopStart, TopEnd)`.
- Popselect defaults to `NativePopoverTrigger.Hover` for Naive UI parity, but
  resolves it to `Click` on Android and touch-only Web.

Use the typed form when application state is numeric or otherwise not a
`String`. Typed Select keys retain the Kotlin runtime numeric type: `1`, `1L`,
`1f`, and `1.0` are distinct option identities. Keep the state and every
option at one intentional numeric type; do not mix them as interchangeable
values.

```kotlin
var selectedProjectId by remember { mutableStateOf<Long?>(null) }
NativeTypedSelect(
    options = listOf(
        NativeTypedSelectOption(label = "Project one", value = 1L),
        NativeTypedSelectOption(label = "Project two", value = 2L),
    ),
    value = selectedProjectId,
    onValueChange = { selectedProjectId = it },
    clearable = true,
)

var selectedAction by remember { mutableStateOf<String?>(null) }
NativePopselect(
    options = listOf(NativeSelectOption("Archive", "archive")),
    value = selectedAction,
    onValueChange = { selectedAction = it },
    trigger = NativePopoverTrigger.Click,
) {
    NativeButton(text = "More", onClick = {})
}
```

#### Cascader

Use `NativeCascader` when the selectable value belongs to a hierarchical path
and users should navigate one tree level at a time. Values should have stable
`equals`/`hashCode`; use unique `String` or numeric values unless the app owns a
well-defined immutable key type.

Public API:

```kotlin
@Composable
fun NativeCascader(
    options: List<NativeCascaderOption>,
    value: Any?,
    onValueChange: (Any?) -> Unit,
    modifier: Modifier = Modifier,
    defaultValue: Any? = null,
    controlled: Boolean = false,
    allowCheckingNotLoaded: Boolean = false,
    values: List<Any>? = null,
    defaultValues: List<Any> = emptyList(),
    onValuesChange: ((List<Any>) -> Unit)? = null,
    multiple: Boolean = false,
    bordered: Boolean = true,
    cascade: Boolean = true,
    checkStrategy: NativeCascaderCheckStrategy = NativeCascaderCheckStrategy.All,
    clearable: Boolean = false,
    clearFilterAfterSelect: Boolean = true,
    disabled: Boolean? = null,
    expandTrigger: NativeCascaderExpandTrigger = NativeCascaderExpandTrigger.Click,
    filterable: Boolean = false,
    filter: ((String, NativeCascaderOption, List<NativeCascaderOption>) -> Boolean)? = null,
    loading: Boolean = false,
    remote: Boolean = false,
    menuMaxHeight: Dp = 224.dp,
    maxTagCount: Int? = null,
    placeholder: String? = null,
    placement: NativeSelectPlacement = NativeSelectPlacement.BottomStart,
    separator: String = " / ",
    show: Boolean? = null,
    showPath: Boolean = true,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    virtualScroll: Boolean = true,
    maxTagCountResponsive: Boolean = false,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onLoad: (suspend (List<NativeCascaderOption>, NativeCascaderOption) -> Unit)? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    renderPrefix: (@Composable (NativeCascaderOption, Boolean) -> Unit)? = null,
    renderLabel: (@Composable (NativeCascaderOption, Boolean) -> Unit)? = null,
    renderSuffix: (@Composable (NativeCascaderOption, Boolean) -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    arrow: (@Composable (Boolean) -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    notFound: (@Composable () -> Unit)? = null,
    style: NativeCascaderStyle = NativeCascaderStyle(),
    interactions: NativeCascaderInteractions = NativeCascaderInteractions(),
    controller: NativeCascaderController? = null,
)
```

Models and helpers:

- `NativeCascaderOption(label, value, disabled, children, isLeaf)`.
- `NativeCascaderCheckedData(keys, options)`.
- `NativeCascaderExpandTrigger.Click` and `.Hover`.
- `NativeCascaderCheckStrategy.All`, `.Parent`, and `.Child`.
- `rememberNativeCascaderController()` creates the stable controller.
- `nativeCascaderOptionsFromMaps(...)` adapts backend maps with custom field
  names. Prefer constructing typed options in normal application code.

##### State Ownership

- Single controlled: a non-null `value` is controlled automatically.
- Single controlled empty: pass `controlled = true, value = null`.
- Single uncontrolled: pass `value = null` and initialize `defaultValue`.
- Multiple controlled: pass `multiple = true` and a non-null `values`, including
  `emptyList()` for a controlled empty selection.
- Multiple controlled empty through an optional owner: pass
  `multiple = true, controlled = true, values = null`.
- Multiple uncontrolled: omit `values` and initialize `defaultValues`.
- Defaults initialize once. Changing a default later does not reset user input.
- `show` controls popup visibility independently. `onShowChange` requests a
  visibility change; a controlled parent may accept or reject it.

```kotlin
var destination by remember { mutableStateOf<Any?>(null) }

NativeCascader(
    options = regionOptions,
    value = destination,
    controlled = true,
    onValueChange = { destination = it },
    checkStrategy = NativeCascaderCheckStrategy.Child,
    clearable = true,
)
```

```kotlin
NativeCascader(
    options = permissionOptions,
    value = null,
    onValueChange = {},
    multiple = true,
    defaultValues = listOf("reports.read"),
    cascade = true,
    checkStrategy = NativeCascaderCheckStrategy.Parent,
)
```

##### Selection And Display

- In single mode, `Child` only permits leaf selection. `All` and `Parent`
  permit branch values through the checkbox/keyboard selection path; clicking
  a branch row still navigates into its children.
- In multiple mode, `cascade = true` checks selectable descendant leaves.
  `All` emits all checked nodes, `Parent` compresses fully checked subtrees to
  parents, and `Child` emits leaves. With `cascade = false`, values are toggled
  independently.
- `allowCheckingNotLoaded = true` permits a node with `isLeaf = false` and no
  current children to participate in selection. Its value can be incomplete
  until the application finishes loading that subtree.
- `showPath` and `separator` only change trigger/tag labels, not stored values.
- `maxTagCount` uses a fixed tag count. `maxTagCountResponsive` estimates the
  count from available width and is more expensive during resize.

##### Filtering, Remote Data, And Lazy Loading

- `filterable = true` searches complete paths locally. The default matcher is
  case-insensitive label containment; `filter` receives the pattern, terminal
  option, and full path.
- `remote = true` disables local filtering and hover expansion. The application
  owns remote option replacement. `remote` is not required for lazy children.
- Lazy nodes use `children = null, isLeaf = false`. Expanding one invokes
  `onLoad` once while that value is loading. Update the outer immutable
  `options` tree in the callback; returning from `onLoad` alone cannot mutate a
  `NativeCascaderOption`.

```kotlin
var options by remember { mutableStateOf(initialDepartmentRoots()) }

NativeCascader(
    options = options,
    value = selectedDepartment,
    onValueChange = { selectedDepartment = it },
    onLoad = { path, option ->
        val children = departmentApi.children(option.value)
        options = options.replaceChildren(option.value, children)
    },
)
```

##### Controller, Form, And Interaction

- Controller methods: `focus`, `blur`, `open`, `close`, `clear`,
  `getCheckedData`, and `getIndeterminateData`. Disabled components ignore
  `focus`, `open`, and `clear`; `blur` and `close` still release state.
- A stable binding reads the latest disabled/value/options state. Do not create
  a controller per recomposition.
- Value commits trigger Form `input` and `change`; real focus transitions
  trigger Form `focus` and `blur`.
- Desktop and keyboard Web support Up/Down within a column, Right/Left across
  levels, Enter/Space selection, and Escape close. Pending items scroll into
  view in virtual columns.
- `Hover` automatically resolves to `Click` on Android, touch-only Web, and in
  remote mode. Touch targets keep clear/remove actions visible and skip hover
  listeners and pointer cursors.

```kotlin
val controller = rememberNativeCascaderController()
val options = remember(rawRegionMaps) {
    nativeCascaderOptionsFromMaps(
        rawOptions = rawRegionMaps,
        labelField = "name",
        valueField = "id",
        childrenField = "districts",
    )
}

NativeButton(text = "Open", onClick = controller::open)
NativeCascader(
    options = options,
    value = selectedRegion,
    onValueChange = { selectedRegion = it },
    controller = controller,
)
```

##### Platform And Performance Notes

- Desktop, Android, and Web/Wasm share value ownership, cascade/check strategy,
  filtering, lazy loading, keyboard logic, Form integration, and slots.
- `virtualScroll = true` uses `LazyColumn` for menu columns and search results.
  Keep option values unique and keep `filter`, render slots, and `options`
  references stable for large trees.
- The component builds one remembered tree index per `options` snapshot for
  value lookup and selectable-leaf caches. Replacing `options` rebuilds it;
  mutate neither an option nor its children in place.
- Compose has no DOM `to`, HTML menu props, CSS column style, or Popover props.
  Use `placement`, `menuMaxHeight`, `Modifier`, slots, and the shared popup and
  scrollbar behavior instead.

#### Tree Select

Use `NativeTreeSelect` when a Select trigger should expose a complete tree in
one popup. Use Cascader instead when users should navigate level-by-level.
`NativeTreeSelectOption` is a typealias of `NativeTreeOption`, so Tree node
rendering, loading, checking, and click policies are shared.

Public API:

```kotlin
@Composable
fun NativeTreeSelect(
    options: List<NativeTreeSelectOption>,
    value: Any?,
    onValueChange: (Any?) -> Unit,
    modifier: Modifier = Modifier,
    defaultValue: Any? = null,
    controlled: Boolean = false,
    values: List<Any>? = null,
    defaultValues: List<Any> = emptyList(),
    onValuesChange: ((List<Any>) -> Unit)? = null,
    multiple: Boolean = false,
    checkable: Boolean = false,
    cascade: Boolean = false,
    allowCheckingNotLoaded: Boolean = false,
    checkStrategy: NativeTreeCheckStrategy = NativeTreeCheckStrategy.All,
    clearable: Boolean = false,
    clearFilterAfterSelect: Boolean = true,
    consistentMenuWidth: Boolean = true,
    defaultShow: Boolean = false,
    disabled: Boolean? = null,
    filterable: Boolean = false,
    loading: Boolean = false,
    bordered: Boolean = true,
    maxTagCount: Int? = null,
    menuMaxHeight: Dp = 320.dp,
    placeholder: String? = null,
    placement: NativeSelectPlacement = NativeSelectPlacement.BottomStart,
    indent: Dp = 24.dp,
    separator: String = " / ",
    show: Boolean? = null,
    showLine: Boolean = false,
    showPath: Boolean = false,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    virtualScroll: Boolean = true,
    defaultExpandAll: Boolean = false,
    defaultExpandedKeys: List<Any> = emptyList(),
    expandedKeys: List<Any>? = null,
    indeterminateKeys: List<Any>? = null,
    watchProps: Set<NativeTreeWatchProp> = emptySet(),
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onLoad: (suspend (NativeTreeSelectOption) -> Boolean?)? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    onUpdateExpandedKeys: ((List<Any>, List<NativeTreeSelectOption?>, NativeTreeExpandMeta) -> Unit)? = null,
    onUpdateIndeterminateKeys: ((List<Any>, List<NativeTreeSelectOption?>) -> Unit)? = null,
    onUpdateValue: ((Any?, NativeTreeSelectOption?, NativeTreeSelectUpdateMeta) -> Unit)? = null,
    onUpdateValues: ((List<Any>, List<NativeTreeSelectOption?>, NativeTreeSelectUpdateMeta) -> Unit)? = null,
    filter: ((String, NativeTreeSelectOption) -> Boolean)? = null,
    renderLabel: (@Composable (NativeTreeRenderState) -> Unit)? = null,
    renderPrefix: (@Composable (NativeTreeRenderState) -> Unit)? = null,
    renderSuffix: (@Composable (NativeTreeRenderState) -> Unit)? = null,
    renderSwitcherIcon: (@Composable (Boolean, Boolean, NativeTreeSelectOption) -> Unit)? = null,
    renderTag: (@Composable (NativeTreeSelectOption, () -> Unit) -> Unit)? = null,
    nodeProps: ((NativeTreeSelectOption) -> NativeTreeNodeProps)? = null,
    overrideDefaultNodeClickBehavior: ((NativeTreeSelectOption) -> NativeTreeClickBehavior)? = null,
    header: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    arrow: (@Composable (Boolean) -> Unit)? = null,
    style: NativeTreeSelectStyle = NativeTreeSelectStyle(),
    interactions: NativeTreeSelectInteractions = NativeTreeSelectInteractions(),
    controller: NativeTreeSelectController? = null,
)
```

Additional API:

- `NativeTreeSelectUpdateMeta(option, action)` and
  `NativeTreeSelectUpdateAction.Select/Unselect/Delete/Clear` describe why a
  value changed.
- `NativeTreeSelectDataSnapshot(keys, options)` is returned by controller data
  methods.
- `nativeTreeSelectOptionsFromMaps(...)` adapts custom backend field names.
- `rememberNativeTreeSelectController()` creates the stable controller.

##### State Ownership

Single and multiple ownership follows Cascader exactly: non-null `value` or
`values` is automatically controlled, `controlled = true` represents a
controlled null/empty state, and `defaultValue`/`defaultValues` initialize
uncontrolled state once.

```kotlin
var assignee by remember { mutableStateOf<Any?>(null) }

NativeTreeSelect(
    options = organizationTree,
    value = assignee,
    controlled = true,
    onValueChange = { assignee = it },
    filterable = true,
    clearable = true,
)
```

```kotlin
NativeTreeSelect(
    options = permissionTree,
    value = null,
    onValueChange = {},
    multiple = true,
    checkable = true,
    cascade = true,
    defaultValues = listOf("dashboard.read"),
    checkStrategy = NativeTreeCheckStrategy.Parent,
)
```

##### Selection, Checking, And Expansion

- `checkable = false` uses Tree selection. `multiple` controls one versus many
  selected keys.
- `checkable = true` uses Tree checking. `cascade` only becomes effective with
  `multiple && checkable`; check strategy and `allowCheckingNotLoaded` follow
  NativeTree semantics.
- `onValueChange`/`onValuesChange` are simple value callbacks.
  `onUpdateValue`/`onUpdateValues` additionally receive the option and action.
- `showPath` and `separator` affect trigger/tag labels only.
- `defaultExpandAll` and `defaultExpandedKeys` initialize once.
  `expandedKeys` is controlled. Add `DefaultExpandedKeys` to `watchProps` only
  when later default-key changes should intentionally reset uncontrolled
  expansion.
- `onUpdateExpandedKeys` owns controlled expansion. `indeterminateKeys` can
  control half-check state; otherwise TreeSelect derives it.

##### Filtering, Loading, And Custom Tree Behavior

- `filterable` keeps the input in the trigger and passes `query` to NativeTree.
  The default matcher searches labels; `filter` overrides it.
- Lazy nodes use `children = null, isLeaf = false`. `onLoad` updates the outer
  immutable option tree and returns `false` only when the attempted expansion
  must be rejected.
- `nodeProps` adds Compose node modifiers and click callbacks.
  `overrideDefaultNodeClickBehavior` is the correct way to implement a file
  picker that expands folders but selects leaves.
- `renderLabel`, `renderPrefix`, `renderSuffix`, and `renderSwitcherIcon`
  customize tree rows; `renderTag` customizes selected tags. `header`, `action`,
  `empty`, and `arrow` customize popup chrome.

##### Controller, Form, And Platforms

- Controller methods: `focus`, `blur`, `focusInput`, `blurInput`, `open`,
  `close`, `clear`, `getCheckedData`, and `getIndeterminateData`.
- Stable controller binding reads the latest disabled/value/tree state and
  prevents a disposed old owner from clearing a newer owner.
- NativeTree owns keyboard navigation, async loading, checking, and semantics.
  The trigger handles open/close, Escape, and Backspace tag removal.
- Android and touch-only Web keep clear actions visible and skip hover listeners
  and pointer cursors. Desktop and mouse Web keep hover outlines and cursors.
- Value changes trigger Form input/change; actual focus changes trigger
  focus/blur validation.

```kotlin
val controller = rememberNativeTreeSelectController()
val options = remember(rawNodes) {
    nativeTreeSelectOptionsFromMaps(
        rawOptions = rawNodes,
        keyField = "id",
        labelField = "name",
        childrenField = "items",
    )
}

NativeTreeSelect(
    options = options,
    value = selectedNode,
    onValueChange = { selectedNode = it },
    filterable = true,
    controller = controller,
)
```

##### Performance Notes

- `virtualScroll = true` is used whenever `consistentMenuWidth = true`; the tree
  no longer waits for an arbitrary node-count threshold. Variable-width menus
  disable virtualization because custom row width cannot be predicted safely.
- Keep keys unique, keep the options list immutable, and stabilize render/filter
  lambdas for large trees. Updating one lazy subtree should replace only the
  affected path where practical.
- `maxTagCount` is a fixed count. Unlike Cascader, TreeSelect currently does not
  expose responsive tag-count measurement.

#### Checkbox

Use `NativeCheckbox` for an independent binary/custom-valued field and
`NativeCheckboxGroup` when multiple options share one selected-value list.

Public API:

```kotlin
@Composable
fun NativeCheckbox(
    checked: Any? = null,
    defaultChecked: Any = false,
    checkedValue: Any = true,
    uncheckedValue: Any = false,
    value: Any? = null,
    modifier: Modifier = Modifier,
    disabled: Boolean? = null,
    focusable: Boolean = true,
    indeterminate: Boolean = false,
    label: String? = null,
    size: NativeSize? = null,
    onUpdateChecked: ((Any) -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    controller: NativeCheckboxController? = null,
    style: NativeCheckboxStyle = NativeCheckboxStyle(),
    interactions: NativeCheckboxInteractions = NativeCheckboxInteractions(),
    content: (@Composable () -> Unit)? = null,
)

@Composable
fun NativeCheckboxGroup(
    value: List<Any>? = null,
    defaultValue: List<Any> = emptyList(),
    controlled: Boolean = false,
    disabled: Boolean? = null,
    min: Int? = null,
    max: Int? = null,
    size: NativeSize? = null,
    modifier: Modifier = Modifier,
    onUpdateValue: ((List<Any>, NativeCheckboxGroupMeta) -> Unit)? = null,
    content: @Composable () -> Unit,
)
```

Additional API:

- `rememberNativeCheckboxController()`
- `NativeCheckboxController.focus()` / `blur()`
- `NativeCheckboxGroupMeta(actionType, value)`
- `NativeCheckboxGroupActionType.Check` / `Uncheck`

##### Standalone State Ownership

`checked` uses null as the uncontrolled sentinel:

| Mode | Parameters | Rule |
| --- | --- | --- |
| Controlled | non-null `checked` | Render only the supplied value; owner writes callbacks back. |
| Uncontrolled | omit `checked`, optionally set `defaultChecked` | Default is read once, then the Checkbox owns its shadow value. |

The visual Boolean state is `mergedChecked == checkedValue`. A toggle emits
`uncheckedValue` when currently checked and `checkedValue` otherwise.
`onUpdateChecked` receives that business value; `onCheckedChange` receives the
derived Boolean convenience value.

```kotlin
var accepted by remember { mutableStateOf(false) }

NativeCheckbox(
    checked = accepted,
    label = "Accept terms",
    onCheckedChange = { accepted = it },
)
```

For non-Boolean models, use `onUpdateChecked`:

```kotlin
var supportMode by remember { mutableStateOf<Any>("weekday") }

NativeCheckbox(
    checked = supportMode,
    checkedValue = "weekend",
    uncheckedValue = "weekday",
    onUpdateChecked = { supportMode = it },
) {
    Text("Weekend support")
}
```

`content` takes priority over `label`. `value` is not the standalone checked
state; it is the option identity used only when the Checkbox is inside a Group.
When `value` is null inside a Group, the Checkbox behaves as a standalone item.

##### Group State Ownership And Callbacks

| Mode | Parameters | Rule |
| --- | --- | --- |
| Controlled list | non-null `value` | Owner writes `onUpdateValue` back. |
| Controlled empty | `controlled = true`, `value = null` | Empty group controlled by the owner. |
| Uncontrolled | omit `value`, optionally set `defaultValue` | Default is read once; Group owns later updates. |

```kotlin
var selected by remember { mutableStateOf<List<Any>?>(null) }

NativeCheckboxGroup(
    value = selected,
    controlled = true,
    min = 1,
    max = 2,
    onUpdateValue = { next, meta ->
        selected = next
        audit("${meta.actionType}: ${meta.value}")
    },
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        NativeCheckbox(value = "email", label = "Email")
        NativeCheckbox(value = "sms", label = "SMS")
        NativeCheckbox(value = "push", label = "Push")
    }
}
```

Inside a Group, an item toggle dispatches only `Group.onUpdateValue`. Item
`onUpdateChecked` and `onCheckedChange` are not called, matching Naive UI. The
metadata reports the attempted option identity and whether it was checked or
unchecked. The Group keeps list order; membership lookup uses a Set, so option
values need stable `equals`/`hashCode`. String and numeric identities are the
most portable choice and match Naive UI's documented value range.

##### Min, Max, Disabled, And Form

- Negative `min`/`max` normalize to 0.
- At `min`, selected items are disabled because unchecking would violate the
  lower bound. At `max`, unselected items are disabled.
- The limit is checked again inside Group toggle logic, not only in visuals.
- A non-null item `disabled` overrides Group/FormItem disabled inheritance.
  Group min/max limits still apply after that override.
- Null item size inherits Group size, then FormItem/global Checkbox defaults,
  finally `NativeSize.Medium`. `Tiny` is a Compose extension beyond Naive UI's
  small/medium/large sizes.
- Standalone and Group updates trigger Form input/change validation. Group
  children do not each trigger a second Form event.

##### Indeterminate, Keyboard, And Semantics

`indeterminate` is external state. NativeCheckbox does not derive it from
children or automatically clear it after a click. The host controls both
`checked` and `indeterminate`:

```kotlin
NativeCheckbox(
    checked = allSelected,
    indeterminate = selectedCount in 1 until totalCount,
    label = "Select all",
    onCheckedChange = { selectAll ->
        selectedCount = if (selectAll) totalCount else 0
    },
)
```

The semantics state is `ToggleableState.Indeterminate`, `On`, or `Off`, with
`Role.Checkbox`. When enabled and `focusable = true`, Space and Enter toggle on
key-up; Space key-down is consumed so the containing page does not scroll.
Disabled or min/max-limited items are removed from keyboard interaction.

##### Controller And Ownership

`focus()` only acts when the current Checkbox is focusable and interactive.
`blur()` clears focus. One controller should be bound to one active Checkbox;
if it is rebound, the latest owner wins and stale disposal cannot remove the
new binding. CheckboxGroup has no controller because focus belongs to its
individual options.

##### Platform And Performance Notes

| Target | Behavior |
| --- | --- |
| Desktop | Mouse hover/cursor, press animation, Space/Enter keyboard interaction, and tri-state semantics. |
| Android | Press animation and accessibility toggle state. Touch-only mode skips hover collection and pointer cursors. |
| Web/Wasm | Mouse Web behaves like Desktop; touch-only Web skips hover/cursor while keeping press and semantics. |

- RTL uses Compose Row layout direction to mirror the box/label order. The
  check-mark path itself is symmetric enough that it is not manually mirrored.
- Group membership is O(1) through a remembered Set; list order is retained for
  callback output.
- For large groups, place options in `LazyColumn`/lazy grids and provide stable
  item keys. The Group slot can wrap any layout.
- Keep option identities and the controlled value list stable when unchanged.
  Rebuilding large lists every frame rebuilds the membership Set and Group
  state.
- Hover and press/color/mark animations stay local to each Checkbox. Touch-only
  targets avoid hover-state collection entirely.

#### Radio

Use Radio for one choice from a mutually exclusive set. Use
`NativeRadioGroup` for actual grouping. Standalone radios with the same `name`
do not become mutually exclusive because Compose Canvas does not create native
HTML or Android radio inputs.

Public API:

```kotlin
@Composable
fun NativeRadioGroup(
    value: Any? = null,
    defaultValue: Any? = null,
    controlled: Boolean = false,
    name: String? = null,
    size: NativeSize? = null,
    disabled: Boolean? = null,
    modifier: Modifier = Modifier,
    onUpdateValue: ((Any) -> Unit)? = null,
    content: @Composable () -> Unit,
)

@Composable
fun NativeRadio(
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    label: String? = null,
    name: String? = null,
    size: NativeSize? = null,
    value: Any = "on",
    focusable: Boolean = true,
    controller: NativeRadioController? = null,
    modifier: Modifier = Modifier,
    onUpdateChecked: ((Boolean) -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    style: NativeRadioStyle = NativeRadioStyle(),
    interactions: NativeRadioInteractions = NativeRadioInteractions(),
    content: (@Composable () -> Unit)? = null,
)

@Composable
fun NativeRadioButton(
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    label: String? = null,
    name: String? = null,
    size: NativeSize? = null,
    value: Any = "on",
    focusable: Boolean = true,
    controller: NativeRadioController? = null,
    modifier: Modifier = Modifier,
    onUpdateChecked: ((Boolean) -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
)

@Composable
fun rememberNativeRadioController(): NativeRadioController

class NativeRadioController {
    fun focus()
    fun blur()
}
```

State ownership:

| Form | Ownership |
| --- | --- |
| `NativeRadioGroup(value = nonNull)` | Controlled automatically. |
| `NativeRadioGroup(value = null, controlled = true)` | Controlled empty selection. Required when external state may reject an update. |
| `NativeRadioGroup(defaultValue = x)` | Uncontrolled. `defaultValue` is consumed once and later changes do not reset selection. |
| `NativeRadio(checked = true/false)` | Controlled standalone radio. Both Boolean values are non-null and therefore explicit. |
| `NativeRadio(defaultChecked = true)` | Uncontrolled standalone radio initialized once. |

`onUpdateValue` does not make a group controlled by itself. In uncontrolled
mode the group updates internal state first and also calls the callback. In
controlled mode the callback proposes a value and the caller must write it
back. Selecting the already selected value is a no-op.

Inside a group, `group.value == radio.value` takes priority over a child's
`checked` or `defaultChecked`. A standalone Radio can only transition from
unchecked to checked; it does not uncheck itself when selected again.
`onUpdateChecked` and `onCheckedChange` receive `true` only for a new
selection.

Recommended controlled nullable group:

```kotlin
@Composable
fun NotificationFrequencySetting() {
    var frequency by remember { mutableStateOf<String?>(null) }

    NativeRadioGroup(
        value = frequency,
        controlled = true,
        onUpdateValue = { frequency = it as String },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NativeRadio(value = "instant", label = "Instant")
            NativeRadio(value = "daily", label = "Daily digest")
            NativeRadio(value = "never", label = "Never")
        }
    }
}
```

Use `NativeRadioButton` for a segmented button appearance. Put adjacent
buttons in a layout with zero spacing so the component can draw continuous
borders. `disabled`, `size`, focus, selection, and keyboard behavior still
come from the group.

```kotlin
@Composable
fun DensitySelector() {
    var density by remember { mutableStateOf("comfortable") }

    NativeRadioGroup(
        value = density,
        onUpdateValue = { density = it as String },
        size = NativeSize.Medium,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            NativeRadioButton(value = "compact", label = "Compact")
            NativeRadioButton(value = "comfortable", label = "Comfortable")
            NativeRadioButton(value = "spacious", label = "Spacious")
        }
    }
}
```

Parameters and inheritance:

- `disabled` is OR-merged with `NativeRadioGroup` and FormItem state. A child
  cannot pass `false` to override an outer disabled state.
- `size` resolves from the item, then RadioGroup, FormItem, Radio component
  defaults, and finally `NativeSize.Medium`. `NativeSize.Tiny` is a Compose
  extension; Naive UI officially exposes small, medium, and large.
- Prefer stable `String`, numeric, Boolean, enum, or immutable value objects
  for `value`. Equality uses Kotlin `==`.
- `content` takes priority over `label`. Keep nested content lightweight;
  clicking anywhere in the complete content area selects the radio.
- `modifier` applies to the complete interactive Radio row or RadioButton.
- `name` is retained for Naive API compatibility and inheritance, but it is
  not a native-input grouping mechanism on any Canvas target.

Keyboard and accessibility:

- The group exposes `selectableGroup` semantics and each item exposes
  RadioButton role plus selected state.
- Right/Down moves to the next enabled and focusable item. Left/Up moves to
  the previous item. Navigation wraps and skips `disabled` or
  `focusable=false` items.
- Space and Enter select the focused item.
- Moving focus between children remains inside the group for Form focus/blur
  triggers; the group does not report an intermediate blur.
- `focusable=false` removes an item from hardware-keyboard navigation but
  does not disable pointer or touch selection.

Controller ownership:

```kotlin
@Composable
fun FocusableRadioExample() {
    val controller = rememberNativeRadioController()
    var selected by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeRadio(
            checked = selected,
            value = "advanced",
            controller = controller,
            onUpdateChecked = { selected = it },
        ) {
            Text("Advanced mode")
        }
        NativeButton(text = "Focus option", onClick = controller::focus)
    }
}
```

`focus()` is a no-op while the owner is disabled or not focusable. `blur()`
clears the current Compose focus. One controller should belong to one active
Radio or RadioButton. The binding reads current state, and disposal of an old
owner cannot clear a newer owner's actions.

Form behavior:

- A group triggers Form input/change after a different value is selected.
- A standalone Radio triggers input/change after it becomes selected.
- Group focus/blur is emitted at the group boundary, not on every child-to-
  child focus move.
- Outer FormItem disabled state cannot be overridden by a child.

Platform differences:

| Target | Behavior |
| --- | --- |
| Desktop | Mouse hover, pressed feedback, focus ring, controller, arrow navigation, and selectable semantics. |
| Android | Touch pressed feedback and accessibility semantics; hardware keyboard and external pointer behavior use the same common paths. Touch-only devices skip hover collection. |
| Web/Wasm | Compose Canvas semantics and keyboard handling, not native HTML radio inputs. Mouse-capable browsers receive hover; touch-only browsers skip it. |

RTL uses `LayoutDirection`: Radio content order follows Compose direction and
adjacent RadioButton start/end corners, outer borders, and separators mirror
physically. Arrow keys retain logical group order: Right/Down is next and
Left/Up is previous.

Performance guidance:

- InteractionSource, focus requester, controller binding, and group keyboard
  registration are stable per composed item.
- Touch-only targets do not collect hover state.
- Radio is intended for small or medium choice sets. For hundreds of options,
  use a Select, virtualized list, or another searchable control instead of
  composing the entire group.
- Keep option order and values stable while the user is navigating with a
  hardware keyboard.

#### Switch

Use `NativeSwitch` for a binary choice or for two application values that map
to checked and unchecked. It is common Compose code, not an Android native
switch or an HTML checkbox.

```kotlin
@Composable
fun NativeSwitch(
    value: Any? = null,
    onValueChange: ((Any) -> Unit)? = null,
    modifier: Modifier = Modifier,
    defaultValue: Any = false,
    controlled: Boolean = false,
    checkedValue: Any = true,
    uncheckedValue: Any = false,
    disabled: Boolean? = null,
    loading: Boolean = false,
    size: NativeSwitchSize? = null,
    round: Boolean = true,
    rubberBand: Boolean = true,
    railStyle: ((NativeSwitchRailInfo) -> NativeSwitchRailStyle)? = null,
    spinProps: NativeSwitchSpinProps = NativeSwitchSpinProps(),
    checkedContent: (@Composable () -> Unit)? = null,
    uncheckedContent: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    checkedIcon: (@Composable () -> Unit)? = null,
    uncheckedIcon: (@Composable () -> Unit)? = null,
    onUpdateValue: ((Any) -> Unit)? = null,
    style: NativeSwitchStyle = NativeSwitchStyle(),
    interactions: NativeSwitchInteractions = NativeSwitchInteractions(),
)
```

State ownership:

- A non-null `value` automatically selects controlled mode.
- Use `controlled = true, value = null` when null must be an explicit
  controlled unchecked value. Without `controlled`, null means that `value`
  was omitted and `defaultValue` initializes local state once.
- Every interaction updates the internal uncontrolled shadow, but controlled
  rendering always follows `value`. A parent may reject a proposed update
  without leaving an optimistic checked state behind.
- A no-op value does not call either update callback and does not trigger Form
  input/change.

`checked` is determined by equality with `checkedValue`; every other value,
including controlled null, is unchecked. Use domain values directly:

```kotlin
var availability by remember { mutableStateOf<Any?>(null) }

NativeSwitch(
    value = availability,
    controlled = true,
    checkedValue = "available",
    uncheckedValue = "unavailable",
    onUpdateValue = { availability = it },
)
```

`loading` blocks pointer, keyboard, semantics, and callbacks, while leaving the
control focusable. `disabled` also blocks focus and is inherited from FormItem
when null. Space shows pressed feedback on key-down and commits on key-up.
Semantics expose `Role.Switch`, `ToggleableState`, disabled state, and an
accessible click action.

`railStyle` is evaluated with both checked states so color animation has stable
endpoints. `NativeSwitchRailInfo` contains `focused` and `checked`;
`NativeSwitchRailStyle` can override background, border, focus ring, and the two
content colors. `icon` is the shared knob icon, while checked/unchecked icons
override it for their state. Slot content should read `LocalContentColor`.

| Target | Behavior |
| --- | --- |
| Desktop | Mouse cursor, focus ring, keyboard, pressed rubber-band animation, and switch semantics. |
| Android | Touch press and accessibility semantics; hardware keyboard follows the common Space path. No hover cursor on touch-only devices. |
| Web/Wasm | Compose Canvas semantics rather than an HTML input. Mouse browsers show a cursor; touch-only browsers skip it. |

For large settings screens, keep callbacks and slot lambdas stable and compose
the rows in a lazy list. Each switch owns several animated states, so hundreds
of off-screen switches should not remain eagerly composed.

#### Slider

Use Slider to choose one or more numeric values from a bounded interval. The
component is implemented in common Compose code and is intended for Desktop,
Android, and Web/Wasm. It does not wrap an Android `SeekBar` or an HTML
`input[type=range]`.

Public API:

```kotlin
@Composable
fun NativeSlider(
    value: NativeSliderValue? = null,
    onValueChange: ((NativeSliderValue) -> Unit)? = null,
    modifier: Modifier = Modifier,
    defaultValue: NativeSliderValue = NativeSliderSingleValue(0f),
    controlled: Boolean = false,
    marks: Map<Float, NativeSliderMark> = emptyMap(),
    disabled: Boolean? = null,
    formatTooltip: ((Float) -> String)? = null,
    keyboard: Boolean = true,
    min: Float = 0f,
    max: Float = 100f,
    step: NativeSliderStep = NativeSliderStep.Fixed(1f),
    range: Boolean = false,
    vertical: Boolean = false,
    reverse: Boolean = false,
    tooltip: Boolean = true,
    placement: NativeSliderTooltipPlacement? = null,
    showTooltip: Boolean = false,
    size: NativeSize? = null,
    onUpdateValue: ((NativeSliderValue) -> Unit)? = null,
    onDragStart: (() -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null,
    thumb: (@Composable (active: Boolean) -> Unit)? = null,
)

sealed interface NativeSliderValue
data class NativeSliderSingleValue(val value: Float) : NativeSliderValue
data class NativeSliderRangeValue(val start: Float, val end: Float) : NativeSliderValue
data class NativeSliderMultiValue(val values: List<Float>) : NativeSliderValue

sealed interface NativeSliderStep {
    data class Fixed(val value: Float) : NativeSliderStep
    data object Mark : NativeSliderStep
}

data class NativeSliderMark(
    val label: String? = null,
    val content: (@Composable () -> Unit)? = null,
) {
    companion object {
        fun text(label: String): NativeSliderMark
        fun custom(content: @Composable () -> Unit): NativeSliderMark
    }
}

enum class NativeSliderTooltipPlacement { Top, Right, Bottom, Left }
```

State ownership:

| Form | Ownership and displayed value |
| --- | --- |
| `value = nonNull` | Controlled automatically. The caller must write callback values back. |
| `value = null, controlled = true` | Controlled empty. A single Slider displays `min`; a range Slider displays `min`/`min`. |
| `value = null, controlled = false` | Uncontrolled. `defaultValue` initializes internal state once. |

Changing `defaultValue` later does not reset an uncontrolled Slider. Changing
`range`, bounds, step, or marks normalizes the current internal value instead
of replaying the default. `onValueChange` alone does not make the component
controlled.

Recommended nullable controlled Slider:

```kotlin
@Composable
fun VolumeSetting() {
    var volume by remember { mutableStateOf<NativeSliderValue?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeSlider(
            value = volume,
            controlled = true,
            min = 0f,
            max = 100f,
            step = NativeSliderStep.Fixed(5f),
            formatTooltip = { "${it.toInt()}%" },
            onValueChange = { volume = it },
        )
        NativeButton(text = "Reset", onClick = { volume = null })
    }
}
```

Value models:

- With `range=false`, use `NativeSliderSingleValue`. A supplied RangeValue or
  MultiValue is reduced to its first value.
- With `range=true`, a SingleValue becomes two handles at the same value,
  RangeValue creates two handles, and MultiValue preserves three or more
  handles. An empty MultiValue falls back to `min`.
- Handles may cross. Range callbacks preserve handle identity/order while the
  filled rail uses the numeric minimum and maximum.
- More than two handles intentionally have no single filled interval, matching
  Naive UI behavior.

Controlled range with marks:

```kotlin
@Composable
fun TemperatureRange() {
    var range by remember { mutableStateOf(NativeSliderRangeValue(20f, 70f)) }
    var dragging by remember { mutableStateOf(false) }
    val marks = remember {
        mapOf(
            0f to NativeSliderMark.text("0 C"),
            20f to NativeSliderMark.text("20 C"),
            37f to NativeSliderMark.text("Body"),
            100f to NativeSliderMark.text("100 C"),
        )
    }

    NativeSlider(
        value = range,
        range = true,
        marks = marks,
        step = NativeSliderStep.Fixed(10f),
        onValueChange = { range = it as NativeSliderRangeValue },
        onDragStart = { dragging = true },
        onDragEnd = { dragging = false },
        formatTooltip = { value -> "${value.toInt()} C" },
    )
}
```

Bounds, steps, and marks:

- `min` and `max` must be finite. Non-finite values fall back to `0f` and
  `100f`. If `min > max`, NativeUI sorts the two finite bounds into ascending
  order so `coerceIn` and accessibility ranges remain valid.
- Non-finite values and marks are rejected. Marks outside the resolved bounds
  are ignored.
- `NativeSliderStep.Fixed(x)` requires a finite positive step. Invalid steps
  keep the current value. Decimal precision supports scientific notation such
  as `1e-7f` and uses the shared decimal HALF_UP rounding path.
- Fixed stepping first computes the nearest step value, then compares it with
  valid marks and selects the closest candidate. Arrow movement prefers the
  next candidate in the requested direction.
- `NativeSliderStep.Mark` permits only valid mark values. With no usable marks,
  the handle stays at its current value.
- Sanitizing to the current value is a no-op: neither update callback nor Form
  input/change triggers run again.

Tooltip and slots:

- `tooltip=false` removes Tooltip rendering.
- `showTooltip=true` keeps a single-handle Tooltip visible. It intentionally
  does not force all range Tooltips open.
- Hover, keyboard focus, and active dragging show the corresponding handle's
  Tooltip. Default placement is `Top` horizontally and `Right` vertically.
- `formatTooltip` formats both visible Tooltip text and the accessibility state
  description.
- `thumb(active)` replaces the default handle. `active` is true for the current
  focused, pressed, dragged, or accessibility-adjusted handle. Keep custom
  content lightweight and give it stable dimensions.
- `NativeSliderMark.text` creates a text mark. `NativeSliderMark.custom` accepts
  composable content; avoid expensive subtrees because every mark is composed.

Vertical and multi-handle example:

```kotlin
@Composable
fun VerticalThresholds() {
    var thresholds by remember {
        mutableStateOf(NativeSliderMultiValue(listOf(20f, 50f, 80f)))
    }

    Box(Modifier.height(280.dp)) {
        NativeSlider(
            value = thresholds,
            range = true,
            vertical = true,
            placement = NativeSliderTooltipPlacement.Left,
            onValueChange = { thresholds = it as NativeSliderMultiValue },
            thumb = { active ->
                NativeIconWrapper(size = 22.dp, borderRadius = 11.dp) {
                    Text(if (active) "A" else "T")
                }
            },
        )
    }
}
```

Interaction and callbacks:

- Clicking the rail selects the nearest handle, focuses it, updates it, and
  emits one `onDragStart`/`onDragEnd` pair. Axis-locked dragging emits the same
  pair around the gesture.
- Horizontal dragging waits for horizontal touch slop and vertical dragging
  waits for vertical touch slop. This reduces accidental capture of a parent
  scroll gesture on Android and touch Web.
- `onValueChange` and `onUpdateValue` are aliases modeled after Compose and
  Naive UI. If both are supplied, both run after an actual value change.
- FormItem `disabled` is OR-merged with the component parameter. A child cannot
  pass `false` to override a disabled FormItem.

Keyboard and accessibility:

- Each handle is independently focusable and exposes `ProgressBarRangeInfo`,
  `setProgress`, disabled state, orientation metadata, and state description.
- All four arrow keys work. Up/Right normally increase and Down/Left decrease;
  orientation, `reverse`, and horizontal RTL adjust physical directions.
- Accessibility `setProgress` passes through the same step/mark sanitizer and
  callback gate as pointer and keyboard updates.
- `keyboard=false` disables arrow-key updates but does not remove pointer,
  touch, or accessibility range semantics.

RTL behavior:

Horizontal Slider treats `min` as the logical start. In LTR it appears on the
left; in RTL it appears on the physical right. `reverse=true` flips that result
again. Thumb position, fill, marks, mark labels, Tooltip anchors, pointer
conversion, and Left/Right keyboard directions all use the same physical model.
Vertical direction is independent of layout direction.

Platform differences:

| Target | Behavior |
| --- | --- |
| Desktop | Mouse hover, pointer cursor, focus Tooltip, arrow keys, drag callbacks, and range semantics. |
| Android | Touch and stylus use axis-locked drag handling; hardware keyboard and external mouse use the same common paths. Touch-only devices skip hover collection. |
| Web/Wasm | Compose Canvas pointer, keyboard, and semantics behavior; it is not a native HTML range input. Mouse-capable browsers hover, while touch-only browsers skip hover state. |

Performance guidance:

- Rail color animation reads animated state inside the rail subtree, so color
  frames do not recompose every mark, handle, and Tooltip.
- Focus requesters and pointer callback delegates are stable for the current
  handle count.
- Prefer a small number of handles. MultiValue is supported for specialized
  controls, but each handle and each mark adds focus, semantics, layout, and
  Tooltip work.
- Keep the marks map and custom mark/thumbnail lambdas stable when possible.
  For dense tick-only scales, draw ticks in one custom Canvas outside Slider
  instead of composing hundreds of mark nodes.

#### Rate

`NativeRate` is a discrete rating input. It supports whole or half values,
controlled and uncontrolled ownership, clear-to-null behavior, custom icons,
keyboard input, RTL, progress semantics, Form integration, and the same common
implementation on Desktop, Android, and Web/Wasm.

Public API:

- `NativeRate(modifier, allowHalf, count, value, controlled, defaultValue, readonly, size, clearable, color, onClear, onUpdateValue, icon)`
- `NativeRateSize.Small`
- `NativeRateSize.Medium`
- `NativeRateSize.Large`
- `NativeRateSize.Custom(size: Dp)`

There is no Rate controller. Business state is owned through `value` and
`onUpdateValue`.

##### State Ownership

Use exactly one of these state models:

| Intent | Parameters | Owner |
| --- | --- | --- |
| Local uncontrolled rating | omit `value`, optionally set `defaultValue` | `NativeRate` |
| Controlled non-null rating | pass non-null `value` and write back `onUpdateValue` | caller |
| Controlled empty rating | pass `controlled = true`, `value = null`, and write back `onUpdateValue` | caller |

A non-null `value` automatically enables controlled mode. `controlled = true`
is only required when `null` is a real controlled value. `defaultValue` is
read once when the uncontrolled state is created; changing `defaultValue`
later does not reset a user selection.

Recommended controlled example:

```kotlin
var rating by remember { mutableStateOf<Float?>(null) }

NativeRate(
    value = rating,
    controlled = true,
    allowHalf = true,
    clearable = true,
    onClear = { analytics.track("rating_cleared") },
    onUpdateValue = { proposed ->
        rating = proposed
    },
)
```

In controlled mode, a click is a proposal. If the owner rejects it by not
changing `value`, the component immediately continues to display the external
value. It does not keep an optimistic committed value internally.

For local state, omit both `value` and `controlled`:

```kotlin
NativeRate(
    defaultValue = 3f,
    count = 5,
    clearable = true,
    onUpdateValue = { latest -> logRating(latest) },
)
```

##### Values, Count, And Half Ratings

- `count` is both the icon count and maximum value. Negative counts become
  zero. A very large count is accepted but still creates one composed item per
  icon.
- Non-finite `value` and `defaultValue` values are treated as empty. Finite
  values clamp to `0f..count.toFloat()`.
- With `allowHalf = false`, the visual result is the whole increment at or
  below the clamped value. With `allowHalf = true`, it is the half increment at
  or below the value. For example, `2.9f` displays as `2f` or `2.5f`.
- Pointer, keyboard, and accessibility updates always emit selectable values:
  whole numbers normally and multiples of `0.5f` when `allowHalf = true`.
- `null` and `0f` both display no active icon, but they are different business
  values. Only `clearable` emits `null`.

`clearable` follows Naive UI event ordering. Clicking the icon or half-icon
that exactly matches the current merged value calls `onClear`, then calls
`onUpdateValue(null)`. A normal click always calls `onUpdateValue`, including a
same-value click when `clearable` is false. Clearing compares with the current
external/uncontrolled merged value, not with the last proposed value.

##### Size, Color, And Custom Icons

When `size = null`, Rate inherits the current FormItem size, then the global
Rate component default, then `NativeRateSize.Medium`. `Custom` must contain a
finite positive `Dp`; invalid, zero, and negative sizes fall back to the Medium
theme token.

`color` changes the active icon color. The inactive color and the default
active color come from `NativeThemeDefaults.semantic.rate`. Prefer a theme
override when every Rate in a subtree should share the same visual style.

The `icon` slot is called with a zero-based index. Read
`LocalContentColor.current` so active/inactive animation remains available:

```kotlin
val cashIcon = remember {
    requireNotNull(NativeXIcons["ionicons5:CashOutline"])
}

NativeRate(
    defaultValue = 2.5f,
    allowHalf = true,
    size = NativeRateSize.Custom(28.dp),
    icon = { _ ->
        NativeXIcon(
            icon = cashIcon,
            size = 24.dp,
            tint = LocalContentColor.current,
        )
    },
)
```

Keep expensive custom icon objects stable with `remember`. A full active or
inactive item composes one icon. A half-active item needs a base icon plus one
clipped active overlay, so an expensive custom slot is invoked twice for that
item.

##### Pointer, Keyboard, And RTL

Mouse-capable platforms preview the derived value while hovering. Touch input
shows a pressed preview and returns to the real merged value immediately after
commit, which is important when a controlled owner rejects the proposal.
Touch-only platforms do not install hover listeners.

The focused Rate row supports:

| Key | Result |
| --- | --- |
| `ArrowUp` | increase by `1f` or `0.5f` |
| `ArrowDown` | decrease by `1f` or `0.5f` |
| `ArrowRight` | increase in LTR, decrease in RTL |
| `ArrowLeft` | decrease in LTR, increase in RTL |
| `Home` | set `0f` |
| `End` | set `count.toFloat()` |

`readonly = true` keeps the value visible and focusable for inspection, but it
rejects pointer, keyboard, and accessibility update actions.

In RTL, Compose places index 0 at the physical right side. NativeRate also
moves the half-active portion to the logical start of each icon, which is the
physical right half, and uses the same model for hit testing and Left/Right
keys. Do not manually reverse the icon list.

```kotlin
CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    NativeRate(
        value = rating,
        allowHalf = true,
        onUpdateValue = { rating = it },
    )
}
```

##### Accessibility And Form Integration

The Rate root exposes `ProgressBarRangeInfo` over `0f..count`, a state
description such as `"3.5 / 5"`, and `setProgress` while editable. The
semantics step count is `count - 1` for whole ratings and `count * 2 - 1` for
half ratings. A readonly Rate exposes the current progress but no update
action.

Inside `NativeFormItem`, Rate inherits size when no explicit/global Rate size
is configured. Every normal selection and clear request triggers both Form
change and input hooks, matching Naive UI's update path.

##### Platform And Performance Notes

| Target | Behavior |
| --- | --- |
| Desktop | Mouse hover preview and hand cursor, keyboard focus, progress semantics, and click/half-click selection. |
| Android | Touch press preview and tap selection; hardware keyboard uses the common key path. Android reports no mouse hover by default, so hover listeners are skipped. |
| Web/Wasm | Compose Canvas input and semantics rather than native HTML radio/range elements. Mouse-capable browsers hover; touch-only browsers use the Android-like press path. |

Performance guidance:

- Color, half-overlay alpha, and scale animations live inside each Rate item,
  so animation frames do not recompose the whole row.
- Full stars use one icon composition; only a half-active star uses two.
- Pointer detectors keep current callbacks through stable delegates and do not
  restart when only the rating value changes.
- Keep `count` appropriate for a rating control. Composition and layout cost
  are linear in the icon count; use Slider or a virtualized chooser for large
  numeric domains.
- Keep the `icon` lambda and any painter/xicon data stable. Avoid per-item file,
  network, or manifest lookups inside the slot.

Naive UI does not provide Rate keyboard/ARIA behavior. NativeRate intentionally
adds common Compose keyboard and progress semantics so the same component is
usable with Desktop keyboards, Android accessibility services, and Web/Wasm
semantics consumers.

#### Date Picker

`NativeDatePicker` is a cross-platform trigger and calendar/time panel for
single dates, date-time values, ranges, months, years, quarters, and weeks. Its
public `Any?` value type exists for Naive UI compatibility and Desktop JVM date
interop; portable application code should use the concrete models described
below.

Public API:

- `rememberNativeDatePickerController()`
- `NativeDatePicker(value, modifier, defaultValue, formattedValue, defaultFormattedValue, controlled, onUpdateValue, onUpdateFormattedValue, type, show, defaultShow, clearable, disabled, placement, size, status, bordered, placeholder, startPlaceholder, endPlaceholder, separator, format, valueFormat, dateFormat, timePickerFormat, calendarDayFormat, calendarHeaderYearFormat, calendarHeaderMonthFormat, calendarHeaderMonthBeforeYear, calendarHeaderMonthYearSeparator, monthFormat, yearFormat, quarterFormat, actions, shortcuts, panel, closeOnSelect, updateValueOnClose, fastYearSelect, fastMonthSelect, firstDayOfWeek, inputReadonly, yearRange, defaultCalendarStartTime, defaultCalendarEndTime, bindCalendarMonths, defaultTime, rangeDefaultTime, defaultTimeResolver, isDateDisabled, isRangeDateDisabled, isTimeDisabled, isRangeTimeDisabled, footer, dateIcon, separatorContent, prevYearIcon, prevMonthIcon, nextMonthIcon, nextYearIcon, onClear, onConfirm, onFocus, onBlur, onUpdateShow, onNextMonth, onPrevMonth, onNextYear, onPrevYear, style, interactions, controller)`
- `NativeDatePickerController.focus()`
- `NativeDatePickerController.blur()`
- `NativeDatePickerController.open()`
- `NativeDatePickerController.close()`
- `NativeDatePickerDisabledTime(isHourDisabled, isMinuteDisabled, isSecondDisabled)`
- `NativeDateRangeValue`, a typealias for `Pair<Long, Long>`
- `NativeDatePickerType`
- `NativeDatePickerAction`
- `NativeDatePickerPlacement`
- `NativeDateRangePosition`

##### Portable Value Models

Use these values from `commonMain`:

| Picker type | Recommended raw value |
| --- | --- |
| `Date`, `Datetime`, `Month`, `Year`, `Quarter`, `Week` | `Long?` timestamp |
| `Daterange`, `Datetimerange`, `Monthrange`, `Yearrange`, `Quarterrange` | `NativeDateRangeValue?` or `Pair<Long, Long>?` |
| Formatted single value | `String?` through `formattedValue` |
| Formatted range | `Pair<String, String>?` or two-element `List<String>` through `formattedValue` |

Desktop additionally coerces JVM `java.time.LocalDate`,
`java.time.LocalDateTime`, and compatible date values. Android and Web/Wasm
common code must not import or persist JVM date classes.

The picker types are:

- `Date`: one calendar date, normalized to local start of day.
- `Datetime`: date plus hour, minute, and second.
- `Daterange` and `Datetimerange`: ordered start/end pairs.
- `Month` / `Monthrange`: timestamps normalized to the first day of a month.
- `Year` / `Yearrange`: timestamps normalized to January 1.
- `Quarter` / `Quarterrange`: timestamps normalized to the first month of a
  quarter.
- `Week`: timestamp for the configured first day of the selected week.

##### State Ownership

There are two representations, raw timestamp state and formatted string state.
Do not make both independently mutable.

| Intent | Parameters |
| --- | --- |
| Uncontrolled raw value | `defaultValue` |
| Controlled raw value | non-null `value` plus `onUpdateValue` |
| Controlled raw empty value | `controlled = true`, `value = null` |
| Uncontrolled formatted value | `defaultFormattedValue` |
| Controlled formatted value | non-null `formattedValue` plus `onUpdateFormattedValue` |
| Controlled formatted empty value | `controlled = true`, `formattedValue = null` |

A non-null `value` or `formattedValue` automatically enables controlled mode.
Use `controlled = true` only when both are null and that empty value is owned
by the caller. Defaults initialize internal state once and are not replayed
when `type`, `format`, locale, or other configuration changes.

Controlled raw example:

```kotlin
var selectedDate by remember { mutableStateOf<Long?>(null) }

NativeDatePicker(
    value = selectedDate,
    controlled = true,
    type = NativeDatePickerType.Date,
    clearable = true,
    onUpdateValue = { raw, formatted ->
        selectedDate = raw as? Long
        audit("date=$formatted")
    },
)
```

`onUpdateValue(raw, formatted)` emits raw timestamp/range first and formatted
value second. `onUpdateFormattedValue(formatted, raw)` emits the same update in
the opposite order. A controlled owner must write back the representation it
owns.

When both `formattedValue` and `value` are non-null, `formattedValue` controls,
matching Naive UI. The same priority applies to `defaultFormattedValue` over
`defaultValue`. Invalid controlled formatted text resolves to empty; it does
not silently fall back to the raw value.

Formatted range example:

```kotlin
var range by remember {
    mutableStateOf<Any?>("2026-07-01" to "2026-07-12")
}

NativeDatePicker(
    formattedValue = range,
    controlled = true,
    type = NativeDatePickerType.Daterange,
    valueFormat = "yyyy-MM-dd",
    onUpdateFormattedValue = { formatted, _ -> range = formatted },
)
```

##### Formats And Validation

- `format` controls trigger text.
- `valueFormat` controls `formattedValue`, formatted defaults, and formatted
  callback values. It defaults to `format`.
- `dateFormat` and `timePickerFormat` control the inline date and time editors
  used by datetime panels.
- `calendarDayFormat`, `calendarHeaderYearFormat`, and
  `calendarHeaderMonthFormat` control weekday and header text.
- `monthFormat`, `yearFormat`, and `quarterFormat` control the corresponding
  month/year/quarter grids and columns.

For portable editable input, prefer numeric tokens such as `yyyy-MM-dd`,
`yyyy-MM-dd HH:mm:ss`, `yyyy-MM`, `yyyy`, `yyyy-'Q'Q`, and `yyyy-'W'ww`.
Desktop uses `java.time` formatting. Android and Web/Wasm use the common
formatter/parser; they format localized `MMM`/`MMMM` names, but portable text
parsing should remain numeric.

Parsing rejects invalid months, days, leap dates, hours, minutes, seconds,
quarters, and weeks. It does not clamp `2024-13-01` to December or roll
`2024-02-30` into March.

DatePicker currently has no `timeZone` parameter. Timestamp/date-field
conversion uses the current platform system timezone on all three targets:
Desktop uses `java.time`, Android uses `Calendar`/`TimeZone`, and Web/Wasm uses
browser `Intl`. Persist instants as timestamps and treat displayed calendar
fields as system-zone values.

##### Popup, Draft, And Commit Timing

`show: Boolean?` controls popup visibility when non-null. With `show = null`,
`defaultShow` initializes internal visibility. Write back `onUpdateShow` for a
controlled popup.

The panel edits a draft value. Commit timing depends on these options:

- Without a Confirm action, basic date/year/week selection commits immediately
  and may close automatically.
- Types with Confirm keep draft state until confirmation.
- `updateValueOnClose = true` delays eligible updates until the panel closes.
- `closeOnSelect = true` closes a `Daterange` only after the end date is
  selected. It does not close after the first range endpoint.
- `panel = true` renders the panel body directly and has no trigger popup.
- `fastYearSelect` and `fastMonthSelect` shorten the quick-jump path.

`onConfirm(raw, formatted)` runs for explicit confirmation. `onClear` runs when
the value is cleared. `onFocus` / `onBlur` follow the picker interaction/open
cycle, while `onPrevMonth`, `onNextMonth`, `onPrevYear`, and `onNextYear`
observe calendar navigation.

##### Actions, Shortcuts, And Default Time

`actions = null` selects type-specific defaults. `Clear` is included in the
default list only when `clearable = true`. Pass `emptyList()` to hide the
action footer.

`shortcuts` maps visible labels to either a raw value or a zero-argument lambda
that returns a raw value. Range shortcuts use a `Pair`, two-element `List`, or
`LongArray`. Mouse hover previews shortcuts; touch selects them by click without
installing hover listeners.

`defaultTime` applies to a newly selected datetime date.
`rangeDefaultTime` supplies separate start/end times.
`defaultTimeResolver(timestamp, position, currentRange)` overrides those static
defaults for a candidate date.

##### Disabled Dates And Times

Use `isDateDisabled(timestamp)` for single pickers and
`isRangeDateDisabled(timestamp, position, currentRange)` for ranges.

Time rules return `NativeDatePickerDisabledTime`:

```kotlin
NativeDatePicker(
    type = NativeDatePickerType.Datetime,
    isDateDisabled = { timestamp -> isBeforeBookingWindow(timestamp) },
    isTimeDisabled = {
        NativeDatePickerDisabledTime(
            isHourDisabled = { hour -> hour !in 9..17 },
            isMinuteDisabled = { minute, _ -> minute % 15 != 0 },
        )
    },
)
```

For ranges, use `isRangeTimeDisabled(timestamp, position, currentRange)` so the
start and end rules can differ. Keep these callbacks stable with `remember`
when they capture large rule sets.

##### Layout, Slots, Form, And Accessibility

- `placement` supports all twelve popup sides/alignments.
- `bindCalendarMonths` keeps dual range calendars adjacent.
- `defaultCalendarStartTime` and `defaultCalendarEndTime` choose initial panel
  months without selecting a value.
- `firstDayOfWeek` follows Naive UI: `0` is Monday and `6` is Sunday. Null uses
  `NativeDateLocale`.
- Reversed `yearRange` values are normalized to ascending order.
- `inputReadonly = true` prevents trigger text editing while retaining panel
  selection.
- `dateIcon`, `separatorContent`, `prevYearIcon`, `prevMonthIcon`,
  `nextMonthIcon`, `nextYearIcon`, and `footer` are composable slots.

Custom navigation icons do not remove accessibility names: the navigation
buttons expose localized Previous Year, Previous Month, Next Month, and Next
Year descriptions. Text inputs retain BasicTextField semantics and clickable
calendar cells retain selection/click semantics.

Inside `NativeFormItem`, `disabled`, `size`, and `status` inherit when their
explicit parameter is null. Value commits trigger Form change/input; opening
and closing request Focus/Blur validation.

Controller example:

```kotlin
val controller = rememberNativeDatePickerController()

NativeDatePicker(
    controller = controller,
    type = NativeDatePickerType.Month,
)

NativeButton(text = "Open", onClick = controller::open)
NativeButton(text = "Close", onClick = controller::close)
```

##### Platform And Performance Notes

| Target | Behavior |
| --- | --- |
| Desktop | System-zone `java.time` conversion, JVM date coercion, mouse shortcut/range previews, keyboard-editable trigger, and popup panel. |
| Android | System-zone `Calendar` conversion, touch panel and hardware text input. Touch-only capability skips calendar, column, and action hover listeners. |
| Web/Wasm | Browser `Intl` system-zone conversion and Compose Canvas popup/input. Mouse browsers preview hover; touch-only browsers skip hover state. |

Performance guidance:

- A date grid always composes 42 day cells. Range mode composes two grids.
- Year and time selectors use lazy picker columns; do not replace them with
  eager lists in custom content.
- Touch-only platforms skip hover listeners for day cells, week rows,
  month/year columns, time columns, and action buttons.
- Keep `shortcuts`, disabled callbacks, format strings, and icon/footer lambdas
  stable when possible.
- Avoid expensive work inside `isDateDisabled` and `isRangeDateDisabled`; they
  run for every visible cell during composition.
- For network-backed availability, precompute a local immutable set/range and
  pass a cheap membership callback. Do not perform I/O from disabled callbacks.

#### Time Picker

`NativeTimePicker` edits a time-of-day while exposing a `Long` timestamp and/or
a formatted string. The date part of a raw timestamp is retained when the user
changes the time.

Public API:

- `rememberNativeTimePickerController()`
- `NativeTimePicker(value, onUpdateValue, modifier, defaultValue, formattedValue, onUpdateFormattedValue, defaultFormattedValue, controlled, clearable, disabled, placement, size, status, bordered, placeholder, format, valueFormat, actions, isHourDisabled, isMinuteDisabled, isSecondDisabled, inputReadonly, show, onUpdateShow, onClear, onConfirm, onFocus, onBlur, timeZone, showIcon, icon, hours, minutes, seconds, use12Hours, style, interactions, controller)`
- `NativeTimePickerController.focus()` / `blur()` / `open()` / `close()`
- `NativeTimePickerUnitSpec.Step(value)`
- `NativeTimePickerUnitSpec.Values(values)`
- `NativeTimePickerAction.Clear`, `Now`, `Confirm`
- `NativeTimePickerPlacement` with the same twelve follower placements used by
  DatePicker.
- `NativeTimePickerDisabledTime` is an alias of
  `NativeDatePickerDisabledTime` for shared disabled-time rules.

##### State Ownership

| Mode | Parameters | Rule |
| --- | --- | --- |
| Raw controlled | non-null `value` | Render `value`; owner writes `onUpdateValue` back. |
| Formatted controlled | non-null `formattedValue` | Parse `formattedValue` with `valueFormat ?: format`; it wins over `value`. |
| Controlled empty | `controlled = true`, both values null | Render empty; callbacks do not commit unless the owner writes them back. |
| Uncontrolled raw | `defaultValue` | Read once, then owned internally. |
| Uncontrolled formatted | `defaultFormattedValue` | Read once and takes priority over `defaultValue`. |

An invalid controlling formatted string resolves to empty. It never falls back
to the raw `value`. Default parameters are initialization only; changing
`format`, `valueFormat`, `timeZone`, or either default later does not replay the
default over user state.

Controlled timestamp example:

```kotlin
var time by remember { mutableStateOf<Long?>(null) }

NativeTimePicker(
    value = time,
    controlled = true,
    clearable = true,
    onUpdateValue = { nextTimestamp, formatted ->
        time = nextTimestamp
        audit("time=$formatted")
    },
)
```

Formatted ownership is useful when a DTO stores a time string:

```kotlin
var cutoff by remember { mutableStateOf<String?>("16:30") }

NativeTimePicker(
    formattedValue = cutoff,
    valueFormat = "HH:mm",
    format = "HH:mm",
    controlled = true,
    onUpdateFormattedValue = { next, _ -> cutoff = next },
)
```

##### Formats, Parsing, And Time Zones

- `format` controls visible input text and strict user-input parsing.
- `valueFormat` controls `formattedValue`, `defaultFormattedValue`, and the
  formatted values supplied to callbacks. It follows `format` when null.
- Common portable tokens are `H`, `HH`, `h`, `hh`, `m`, `mm`, `s`, `ss`, and
  `a`. For example, use `h:mm a` for `4:30 PM`.
- Parsing rejects out-of-range hours/minutes/seconds, invalid AM/PM input, and
  trailing text. Clearing the input produces null.
- A formatted string has no date component, so it is parsed against the
  current date in `timeZone`. A raw timestamp keeps its existing date when the
  time changes.
- `timeZone` accepts an IANA ID such as `Asia/Shanghai`, `UTC`, or
  `America/New_York`. Null and invalid IDs use the platform system zone.

Use a stable zone when persisted timestamps must display consistently:

```kotlin
NativeTimePicker(
    value = meetingTimestamp,
    timeZone = "UTC",
    format = "HH:mm:ss",
    onUpdateValue = { next, _ -> meetingTimestamp = next },
)
```

##### Panel, Input, And Commit Timing

- Selecting an hour, minute, second, AM/PM, or `Now` updates the value
  immediately. `Confirm` does not introduce a separate draft model; it invokes
  `onConfirm(currentTimestamp, formattedValue)` and closes the panel.
- If the current value violates unit specs or disabled callbacks, it is shown
  with a strike-through and Confirm is disabled. Closing restores the value
  memorized when the panel opened.
- `actions = null` or `emptyList()` hides the action row. The default is Now +
  Confirm; Clear only appears when explicitly included.
- Non-null `show` controls popup visibility. The owner must process
  `onUpdateShow`; null uses internal visibility state.
- `inputReadonly = true` prevents text editing while retaining panel
  selection. It is useful on Android/touch Web when the soft keyboard is not
  wanted.
- `clearable` controls the input clear affordance. `onClear` runs after the
  value update callbacks.

##### Candidate Units And Disabled Time

`Step` is the Compose representation of Naive UI's numeric increment;
`Values` represents the numeric array form:

```kotlin
NativeTimePicker(
    hours = NativeTimePickerUnitSpec.Values(listOf(8, 12, 18)),
    minutes = NativeTimePickerUnitSpec.Step(15),
    seconds = NativeTimePickerUnitSpec.Values(listOf(0)),
    isHourDisabled = { hour -> hour == 12 },
    isMinuteDisabled = { minute, hour -> hour == 8 && minute < 30 },
    isSecondDisabled = { second, minute, hour ->
        hour == 18 && minute == 45 && second > 0
    },
)
```

- Non-positive Step values normalize to 1.
- Values are deduplicated, sorted, and filtered to `0..23` for hours or
  `0..59` for minutes/seconds.
- Disabled callbacks receive the current higher units. They may receive null
  when no value is selected.
- Keep these callbacks cheap and stable. They run for visible candidate items
  during composition.

`use12Hours = true` adds an AM/PM column. Midnight and noon display as 12; the
stored timestamp still uses 24-hour values. Choose a matching visible format,
usually `h:mm:ss a`, when the input should also be 12-hour text.

##### Form, Icon, And Controller

- Inside `NativeFormItem`, null `size`, `disabled`, and `status` inherit the
  FormItem state. Updates trigger both input and change validation.
- `placeholder` defaults to the current `NativeLocale` TimePicker placeholder.
- `showIcon = false` removes the clock glyph. `icon` replaces it; with
  `clearable = true`, it also supplies the idle placeholder for the clear slot.
- `focus()` and `open()` do nothing while disabled. `blur()` and `close()` may
  still release focus/popup state.
- One controller should own one active TimePicker. If a controller is rebound,
  the latest owner wins and stale disposal cannot clear that binding.

##### Platform And Performance Notes

| Target | Behavior |
| --- | --- |
| Desktop | `java.time` formatting/parsing and IANA `ZoneId`; editable keyboard input, mouse hover/cursor, and popup panel. |
| Android | Common strict formatter with Android date-field/timezone actuals; touch panel and optional soft keyboard. Time columns skip hover/cursor work. |
| Web/Wasm | Common strict formatter with browser date/timezone actuals. Mouse Web keeps hover; touch-only Web skips it. |

Performance guidance:

- Hour/minute/second and AM/PM columns use lazy lists. Candidate counts are at
  most 24, 60, 60, and 2.
- Keep `hours`, `minutes`, `seconds`, disabled callbacks, and `icon` stable to
  avoid rebuilding candidate lists or restarting item animation state.
- Touch-only targets do not install Enter/Exit listeners or pointer cursors on
  time items.
- Prefer `inputReadonly = true` for panel-only mobile workflows; it avoids an
  unnecessary IME while preserving direct selection.
- Do not perform I/O from disabled callbacks. Precompute availability into an
  immutable set and use constant-time membership checks.

#### Color Picker

Use ColorPicker to edit CSS-style RGB, Hex, HSL, or HSV strings. NativeUI keeps
two overloads so ownership is unambiguous:

```kotlin
@Composable
fun NativeColorPicker(
    value: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    onUpdateValue: ((String?) -> Unit)? = null,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    modes: List<NativeColorPickerMode> = listOf(Rgb, Hex, Hsl),
    placement: NativeColorPickerPlacement = BottomStart,
    showAlpha: Boolean = true,
    showPreview: Boolean = false,
    swatches: List<String>? = null,
    disabled: Boolean? = null,
    actions: List<NativeColorPickerAction>? = null,
    internalActions: List<NativeColorPickerInternalAction>? = null,
    size: NativeSize? = null,
    renderLabel: (@Composable (String?) -> Unit)? = null,
    label: (@Composable (String?) -> Unit)? = null,
    action: (@Composable ColumnScope.() -> Unit)? = null,
    trigger: (@Composable (String?, (() -> Unit)?) -> Unit)? = null,
    onComplete: ((String) -> Unit)? = null,
    onConfirm: ((String?) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    controller: NativeColorPickerController? = null,
    style: NativeColorPickerStyle = NativeColorPickerStyle(),
    interactions: NativeColorPickerInteractions = NativeColorPickerInteractions(),
)

@Composable
fun NativeColorPicker(
    modifier: Modifier = Modifier,
    defaultValue: String? = null,
    // the remaining presentation, event, slot, and controller parameters match
    // the controlled overload; onUpdateValue observes local updates
)
```

The first overload is always controlled, including `value = null`. The second
owns its color locally. If `defaultValue` is null, it derives black from the
initial first mode and initial `showAlpha` exactly once. Later changes to modes
or alpha visibility do not reset a color that the user already edited.

The output string follows the displayed mode after an edit:

```kotlin
var color by remember { mutableStateOf<String?>("#18A058FF") }
val colorController = rememberNativeColorPickerController()

NativeColorPicker(
    value = color,
    onValueChange = { color = it },
    modes = listOf(NativeColorPickerMode.Hex, NativeColorPickerMode.Rgb),
    showAlpha = true,
    showPreview = true,
    swatches = listOf("#18A058", "#2080F0", "rgba(208, 48, 80, 1)"),
    actions = listOf(NativeColorPickerAction.Confirm, NativeColorPickerAction.Clear),
    controller = colorController,
    onConfirm = { confirmed -> saveThemeColor(confirmed) },
)
```

`onValueChange` is the primary controlled callback; `onUpdateValue` is also
called for Naive naming compatibility. Dragging the palette or sliders updates
the value continuously, and `onComplete` runs at gesture completion. `Confirm`
passes the current merged value. Clear emits null, calls `onClear`, and closes
the panel. Opening the panel resets Undo/Redo history.

Public supporting APIs:

- `NativeColorPickerMode(Rgb, Hex, Hsl, Hsv)` controls parsing/display format.
- `NativeColorPickerAction(Confirm, Clear)` controls standard footer actions.
- `NativeColorPickerInternalAction(Undo, Redo)` enables the Compose undo stack.
- `NativeColorPickerPlacement` provides top/right/bottom/left start, center, and
  end placements.
- `rememberNativeColorPickerController()` returns a controller with `focus`,
  `blur`, `open`, `close`, and `clear`.

`focus`, `open`, and `clear` honor the latest disabled state. `blur` clears
focus and closes the panel; `close` remains available while disabled. Bind one
controller to one active picker. If it is rebound, the latest owner wins and a
stale composable disposal cannot erase the current actions.

Slots:

- `label` takes precedence over the deprecated-compatible `renderLabel` name.
- `trigger(value, onClick)` replaces the whole trigger. `onClick` is null while
  disabled; custom content must preserve that disabled affordance.
- `action` replaces the internal action footer and receives `ColumnScope`.
- Swatches accept supported color strings and are reformatted into the active
  mode. Invalid or unsupported values fall back to black.

`showPreview = true` adds a platform-native RGB chooser:

| Target | Native chooser and input behavior |
| --- | --- |
| Desktop | Swing `JColorChooser`; JVM named-color parsing; mouse hover and pointer cursors. |
| Android | Common panel plus native RGB dialog after the host installs `NativeAndroidColorPickerBridge(activity)`. Without a live bridge the request cancels. Touch-only devices skip hover/cursor work. |
| Web/Wasm | Hidden browser `input[type=color]`; mouse Web keeps hover while touch-only Web skips it. |

All native choosers select RGB only. NativeUI preserves the current alpha and
formats the result in the displayed mode. Keep `modes`, `swatches`, and slot
lambdas stable; parsing is cached by value, but rebuilding large swatch lists or
all panel slots on every parent recomposition still adds work.

#### Dynamic Input And Dynamic Tags

These components both edit lists, but their ownership and rendering contracts
are different. DynamicInput renders one editable row per item. DynamicTags
renders compact tags and temporarily opens an input for creation.

##### Dynamic Input

```kotlin
@Composable
fun NativeDynamicInput(
    value: List<Any?>? = null,
    defaultValue: List<Any?> = emptyList(),
    controlled: Boolean = false,
    modifier: Modifier = Modifier,
    preset: NativeDynamicInputPreset = NativeDynamicInputPreset.Input,
    min: Int = 0,
    max: Int? = null,
    keyField: ((Any?, Int) -> Any?)? = null,
    itemModifier: Modifier = Modifier,
    itemSpacing: Dp = 10.dp,
    placeholder: String = "",
    keyPlaceholder: String = "",
    valuePlaceholder: String = "",
    disabled: Boolean? = null,
    buttonSize: NativeSize? = null,
    showSortButton: Boolean = false,
    createButtonProps: NativeDynamicInputCreateButtonProps = NativeDynamicInputCreateButtonProps(),
    onCreate: ((Int) -> Any?)? = null,
    onRemove: ((Int) -> Unit)? = null,
    onUpdateValue: ((List<Any?>) -> Unit)? = null,
    onInput: ((List<Any?>) -> Unit)? = null,
    createButtonDefault: (@Composable () -> Unit)? = null,
    createButtonIcon: (@Composable () -> Unit)? = null,
    action: (@Composable (NativeDynamicInputActionSlotScope) -> Unit)? = null,
    content: (@Composable RowScope.(NativeDynamicInputDefaultSlotScope) -> Unit)? = null,
)
```

A non-null `value` is controlled. Use `controlled = true, value = null` for a
controlled empty list; otherwise `defaultValue` initializes once. Interactions
always maintain the uncontrolled shadow, but controlled display stays tied to
the parent value. Equal list updates emit no callbacks or Form events.

Bounds are normalized before use: negative `min` becomes 0, and `max < min`
becomes `min`. `max` blocks insertion only; `min` blocks removal only.
`onCreate(index)` receives the actual insertion index and may return null as a
valid row value. `onRemove(index)` is a notification and does not veto removal.
`onInput` is the deprecated-compatible event; prefer `onUpdateValue`.

Preset data:

- `Input` expects string-like rows and renders one text field.
- `Pair` expects `NativeDynamicInputPair(key, value)` and renders two fields.
- Custom `content` receives `NativeDynamicInputDefaultSlotScope(value, index,
  update)`. Custom action content receives create/remove/move functions.
- `NativeDynamicInputMove.Up/Down` at a boundary is a complete no-op: it does
  not emit update, input, remove, or Form callbacks.

Primitive and null rows use position-based keys by default. Object rows keep a
stable identity key while the same instances remain active. Supply `keyField`
when objects are reconstructed from immutable state and row-local focus/input
state must survive insertion and sorting.

```kotlin
data class HeaderRow(val id: String, val name: String)
var rows by remember { mutableStateOf<List<Any?>>(listOf(HeaderRow("x-id", "Trace ID"))) }
var nextId by remember { mutableIntStateOf(1) }

NativeDynamicInput(
    value = rows,
    onUpdateValue = { rows = it },
    keyField = { item, _ -> (item as? HeaderRow)?.id },
    showSortButton = true,
    min = 1,
    max = 20,
    onCreate = { HeaderRow(id = "header-${nextId++}", name = "") },
    content = { scope ->
        val row = scope.value as HeaderRow
        NativeTextField(
            value = row.name,
            onValueChange = { scope.update(row.copy(name = it)) },
            modifier = Modifier.weight(1f),
        )
    },
)
```

##### Dynamic Tags

```kotlin
@Composable
fun NativeDynamicTags(
    value: List<Any>? = null,
    defaultValue: List<Any> = emptyList(),
    controlled: Boolean = false,
    modifier: Modifier = Modifier,
    type: NativeTagType = NativeTagType.Default,
    size: NativeSize? = null,
    color: NativeTagColor? = null,
    round: Boolean = false,
    closable: Boolean = true,
    disabled: Boolean? = null,
    max: Int? = null,
    inputModifier: Modifier = Modifier,
    tagModifier: Modifier = Modifier,
    onCreate: (String) -> Any = { it },
    onUpdateValue: ((List<Any>) -> Unit)? = null,
    onChange: ((List<Any>) -> Unit)? = null,
    renderTag: (@Composable (Any, Int) -> Unit)? = null,
    input: (@Composable (NativeDynamicTagsInputScope) -> Unit)? = null,
    trigger: (@Composable (NativeDynamicTagsTriggerScope) -> Unit)? = null,
    controller: NativeDynamicTagsController? = null,
)
```

DynamicTags uses the same controlled rule, including controlled null as an
empty list. `defaultValue` initializes only once. `onCreate(text)` converts user
input into the stored value; return `NativeDynamicTagsOption(label, value)` for
separate display and business values. `onChange` is retained for compatibility
and fires with `onUpdateValue`; new code should use `onUpdateValue`.

Negative `max` is normalized to zero. Reaching max blocks input activation and
new values, but it never blocks closing an input or removing existing tags.
The controller from `rememberNativeDynamicTagsController()` exposes
`activate()` and `deactivate()`. Activate follows the latest disabled/max state;
deactivate remains available. One active component should own one controller,
and stale disposal cannot clear a newer binding.

Custom slots:

- `renderTag(value, index)` completely owns tag rendering and removal behavior.
- `input` receives `NativeDynamicTagsInputScope(value, update, submit,
  deactivate, size, height)`. Call `submit(text)` to run `onCreate` and append.
- `trigger` receives `NativeDynamicTagsTriggerScope(activate, disabled, size,
  height)`. Apply `disabled`, `size`, and `height` to the custom control.
- `inputModifier` and `tagModifier` are Compose replacements for DOM style
  injection.

```kotlin
var recipients by remember { mutableStateOf<List<Any>?>(null) }
val tagsController = rememberNativeDynamicTagsController()

NativeDynamicTags(
    value = recipients,
    controlled = true,
    max = 8,
    onCreate = { email -> NativeDynamicTagsOption(label = email, value = email.lowercase()) },
    onUpdateValue = { recipients = it },
    controller = tagsController,
)
```

Desktop, Android, and Web/Wasm share state and list mutation behavior. Default
actions are explicit buttons and do not depend on hover. For large DynamicInput
forms, use stable keys and avoid expensive work in row slots. For very large tag
sets, paginate, collapse, or virtualize at the business UI level because
FlowRow eagerly measures every visible tag.

#### Transfer

Use `NativeTransfer` to move unique options between a source list and a target
list. `value` is the ordered target-key list. Do not model it as two independent
lists in application state.

Public API:

```kotlin
@Composable
fun NativeTransfer(
    value: List<Any>? = null,
    onUpdateValue: ((List<Any>) -> Unit)? = null,
    onChange: ((List<Any>) -> Unit)? = null,
    defaultValue: List<Any>? = null,
    controlled: Boolean = false,
    options: List<NativeTransferOption> = emptyList(),
    modifier: Modifier = Modifier,
    disabled: Boolean? = null,
    size: NativeSize? = null,
    virtualScroll: Boolean = false,
    sourceTitleText: String? = null,
    sourceTitle: (@Composable () -> Unit)? = null,
    targetTitleText: String? = null,
    targetTitle: (@Composable () -> Unit)? = null,
    selectAllText: String? = null,
    clearText: String? = null,
    filterable: Boolean? = null,
    sourceFilterable: Boolean = false,
    targetFilterable: Boolean = false,
    showSelected: Boolean = true,
    responsive: NativeResponsiveMode = NativeResponsiveMode.Auto,
    sourceFilterPlaceholder: String? = null,
    targetFilterPlaceholder: String? = null,
    filter: (String, NativeTransferOption, NativeTransferListSide) -> Boolean = ::nativeTransferDefaultFilter,
    renderSourceLabel: (@Composable (NativeTransferRenderLabelState) -> Unit)? = null,
    renderTargetLabel: (@Composable (NativeTransferRenderLabelState) -> Unit)? = null,
    renderSourceList: (@Composable (NativeTransferRenderListState) -> Unit)? = null,
    renderTargetList: (@Composable (NativeTransferRenderListState) -> Unit)? = null,
    style: NativeTransferStyle = NativeTransferStyle(),
    interactions: NativeTransferInteractions = NativeTransferInteractions(),
)
```

Models:

- `NativeTransferOption(label, value, disabled)`. Values must be unique.
- `NativeTransferListSide.Source` and `.Target` identify filter/render context.
- `NativeTransferRenderLabelState(option, side, checked, disabled)` is passed
  to row label slots.
- `NativeTransferRenderListState(pattern, checkedOptions, options, onCheck)` is
  passed to full-list slots. `onCheck(newTargetValues)` commits the new target
  value list.
- `NativeTransferPart` exposes the stable anatomy: `Root`, `SourcePanel`,
  `TargetPanel`, `Header`, `Filter`, `List`, `Item`, `Checkbox`, `Label`,
  `Close`, and `Empty`.
- `NativeTransferPartScope(part, side, optionValue)` identifies fixed panel
  parts by side and repeated option parts by `side + optionValue`.
- `NativeTransferPartState(scope, state, checked)` extends `NativePartState`
  with Transfer identity and checked/selected state.
- `NativeTransferStyle` assigns a `NativeTransferPartStyle` to each public
  part. `NativeTransferInteractions` uses `NativeInteractions` for root and
  `NativeTransferPartInteractions` resolvers for all side/keyed parts.

##### State Ownership And Updates

- Non-null `value`, including `emptyList()`, is automatically controlled.
- `controlled = true, value = null` represents a controlled empty list when the
  external owner itself is optional.
- Omit `value` and use `defaultValue` for uncontrolled state. The default is
  read once and is normalized to ordered unique values.
- Every user update maintains the uncontrolled shadow, then calls
  `onUpdateValue` and deprecated `onChange` once when the proposed value really
  differs from the rendered value. A controlled parent may reject it.
- Unknown target values remain in the value list but have no rendered target
  option. Prefer validating backend values before passing them.

```kotlin
var members by remember { mutableStateOf<List<Any>>(emptyList()) }

NativeTransfer(
    value = members,
    controlled = true,
    onUpdateValue = { members = it },
    options = userOptions,
    sourceTitleText = "Available",
    targetTitleText = "Assigned",
    sourceFilterable = true,
    targetFilterable = true,
    virtualScroll = true,
)
```

```kotlin
NativeTransfer(
    defaultValue = listOf("viewer"),
    options = roleOptions,
    onUpdateValue = { auditRoleChange(it) },
)
```

##### Per-Instance Styles And Part Interactions

Use theme overrides for design-system defaults and `NativeTransferStyle` for
one instance. Styles resolve only for the documented anatomy; internal
wrappers are not a compatibility surface.

```kotlin
var assigned by remember { mutableStateOf<List<Any>>(listOf("design")) }

NativeTransfer(
    value = assigned,
    onUpdateValue = { assigned = it },
    options = teamOptions,
    style = NativeTransferStyle(
        sourcePanel = NativeTransferPartStyle {
            Modifier.background(Color(0x0F0891B2))
        },
        targetPanel = NativeTransferPartStyle {
            Modifier.background(Color(0x0FE11D48))
        },
        item = NativeTransferPartStyle { state ->
            Modifier.background(
                if (state.checked) Color(0x220891B2) else Color.Transparent,
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativeTransferInteractions(
        item = NativeTransferPartInteractions { scope ->
            NativeInteractions(onDoubleClick = {
                audit("${scope.side}:${scope.optionValue}")
                it.consume()
            })
        },
        close = NativeTransferPartInteractions { scope ->
            NativeInteractions(onClick = {
                // Built-in removal has already updated assigned.
                audit("removed=${scope.optionValue !in assigned}")
                it.consume()
            })
        },
        root = NativeInteractions(
            onContextClick = { openTransferMenu() },
            onLongPress = { openTransferTouchActions() },
            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
        ),
    ),
)
```

Built-in selection, unselection, clear, and close removal always run before
the hit part and root callbacks. `NativePointerEvent.consume()` only stops the
current NativeUI part-to-root propagation; it never rolls back the value or
Form input/change callbacks. A disabled Transfer or disabled option does not
dispatch operation events. Filter inputs and header actions report focus
through their owning `Filter` or `Header` scope.

##### Filtering, Lists, And Rendering

- `sourceFilterable` and `targetFilterable` control each search box.
  `filterable` is the deprecated source-side compatibility flag.
- `filter(pattern, option, side)` runs separately for each side. Keep it stable
  and cheap because it runs across the visible option source on query changes.
- `showSelected = false` removes target items from the source list.
- Source select-all and unselect-all affect only the filtered, non-disabled
  options. Target clear affects only filtered, non-disabled target options.
- `renderSourceLabel`/`renderTargetLabel` preserve the built-in list behavior.
  Full `renderSourceList`/`renderTargetList` slots own list rendering and must
  call `state.onCheck(...)` to update selection.

```kotlin
NativeTransfer(
    value = selectedFiles,
    onUpdateValue = { selectedFiles = it },
    options = flattenedFiles,
    renderSourceList = { state ->
        NativeTree(
            data = fileTree,
            checkable = true,
            selectable = false,
            checkedKeys = state.checkedOptions.map { it.value },
            pattern = state.pattern,
            onUpdateCheckedKeys = { keys, _, _ -> state.onCheck(keys) },
        )
    },
)
```

##### Layout, Platforms, And Performance

- `NativeResponsiveMode.Auto` stacks the panels below 640.dp. `.Off` preserves
  two columns. Each panel has a stable 300.dp working height in the built-in
  layout.
- `virtualScroll = true` uses `NativeVirtualList` and should be enabled for large
  option sets. It requires unique stable values. Custom full-list renderers own
  their own virtualization.
- Desktop and mouse Web show target remove buttons on hover. Android and
  touch-only Web keep each target remove button visible so per-item removal is
  reachable without hover, and skip hover listeners/cursors.
- Desktop and mouse Web fire `onContextClick` on secondary-button release.
  Android/touch uses the separate `onLongPress` callback; context click and
  long press never synthesize each other. Compose Web cannot restore the
  canvas browser menu when `KeepDefault` is used.
- Disabled state and size inherit Form/ConfigProvider defaults. Value updates
  trigger Form input/change.
- Keep `options`, filter lambdas, and render lambdas stable. The component
  remembers the option map, target set, and filtered lists; replacing them on
  every recomposition discards those caches.

#### Upload

- `rememberNativeUploadController()`
- `NativeUpload(modifier, fileList, defaultFileList, onUpdateFileList, size, action, name, method, data, headers, withCredentials, responseType, accept, multiple, directory, directoryDnd, fileDialog, max, maxFileSize, duplicatePolicy, disabled, defaultUpload, showFileList, showTrigger, showCancelButton, showRemoveButton, showDownloadButton, showOpenFolderButton, showRetryButton, showPreviewButton, listType, shouldUseThumbnailSource, createThumbnailSource, downloadMode, triggerText, dragger, abstract, controller, customRequest, onBeforeUpload, onChange, onFinish, onError, onRemove, onRetry, onDownload, onDownloadRequest, onOpenContainingFolder, onRejected, onPreview, renderIcon, trigger, draggerContent)`
- `NativeUploadDragger(modifier, disabled, onClick, onFilesDropped, content)`
- Models: `NativeUploadFileInfo`, `NativeUploadChange`,
  `NativeUploadBeforeUpload`, `NativeUploadRemove`, `NativeUploadFinish`,
  `NativeUploadError`, `NativeUploadRetry`, `NativeUploadTransferProgress`,
  `NativeUploadRejectedFile`, `NativeUploadCustomRequestOptions`,
  `NativeUploadRequestToken`, `NativeUploadRequestHandle`,
  `NativeUploadCancelDecision`, `NativeUploadDownloadRequest`,
  `NativeUploadFileDialogOptions`,
  `NativeUploadPlatformFile`.
- Enums: `NativeUploadFileStatus`, `NativeUploadListType`,
  `NativeUploadDuplicatePolicy`, `NativeUploadDownloadMode`,
  `NativeUploadRejectReason`.
- Cross-platform note: `NativeUploadFileInfo.file` is
  `NativeUploadPlatformFile?`, not `java.io.File?` in common code. Desktop
  actual typealiases it to `java.io.File`, so desktop-only demos may still use
  `absolutePath`, `exists()` and other JVM APIs. Android/Web code should not
  import `java.io.File`; use `name`, `size`, `lastModified`, `type`, `url`,
  `thumbnailUrl`, and `customRequest`, or inject `fileDialog` / drag-drop
  results from the host platform.
- `nativeUploadDefaultFileDialog()` is synchronous and opens the system picker
  on Desktop. On Android, install `NativeAndroidUploadBridge(context)` in the
  host Activity/Application and use `NativeUpload`'s normal trigger; the
  component will launch Android's document picker asynchronously and return
  `content://`-backed `NativeUploadPlatformFile` items. Do not call the
  synchronous helper directly for Android picking.
- `showNativeFileDialog(NativeFileDialogOptions)` is the standalone suspend
  API. Modes are `OpenFile`, `OpenFiles`, `SaveFile(suggestedFileName)` and
  `SelectDirectory`; results are explicit `Selected`, `Cancelled` or `Error`.
  Configure filters with `NativeFileDialogFilter`; the explicit result model is
  `NativeFileDialogResult`, selected metadata is exposed as
  `NativeFileDialogFile`, and failures use `NativeFileDialogError` with a
  `NativeFileDialogErrorCode`. Selected values expose metadata without reading
  file contents. Desktop supports an AWT window owner and recent/initial
  directories; Android accepts `NativeFileDialogOwner(Context)` or the
  installed bridge; Wasm uses file input and the File System Access API for
  save when the browser provides it.
- Android directory selection uses `ACTION_OPEN_DOCUMENT_TREE` and returns the
  selected tree Uri as one platform file. It does not recursively enumerate
  directory contents like Desktop directory mode.
- Android default Upload open uses `ACTION_VIEW` for `content://` and http(s)
  URLs. Default save writes readable `content://`, `file:` and local path
  sources to `Downloads/NativeUI` on Android 10+, or to the app external
  downloads directory on older Android versions. Remote http(s) save and
  containing-folder actions remain app-side concerns; handle them with
  `onDownloadRequest` when needed.
- Web/Wasm uses a hidden browser `input[type=file]` for `NativeUpload`'s
  default trigger. It supports `multiple`, `accept`, and directory picking via
  browser `webkitdirectory` when available. Selected items are
  `NativeUploadPlatformFile` values backed by browser `File` objects; Web/Wasm
  platform code may access the actual `browserFile` property.
- Web/Wasm image previews use page-scoped object URLs generated from browser
  `File` objects. Real upload bytes still belong in app code, usually through
  `customRequest` and the platform `browserFile` handle. Default save triggers
  a browser anchor download from `file.url` or the selected browser `File`
  object URL; default open launches that URL in a new tab. Browser save dialogs,
  destination paths, containing-folder actions, and drag-drop directory reads
  are still app/platform concerns.
- `NativeUploadDownloadRequest.chooseSaveFile`, `saveLocalFileAs`,
  `openFile`, and `openContainingFolder` are platform hooks. Desktop implements
  them with AWT/`Desktop`; Web/Wasm maps save/open to browser anchor/window
  primitives; Android maps open/save through the installed upload bridge where
  the source is locally readable.
- In `customRequest`, prefer `options.request` over the compatibility callbacks.
  Each submit/retry receives a new monotonic token. `progress`, `finish`, and
  `fail` return false after a terminal transition or when an old request calls
  back. `beginCommit()` changes the file to `Committing`, keeps the handle
  active for progress/finish/fail, and rejects cancellation. Register a suspend
  cancellation decision with `request.registerCancel`; `Rejected` preserves
  the file and its Uploading state. Accepted cancellation is distinct from
  removal and leaves the file in Error with the cancellation message.

#### Form

`NativeForm` coordinates layout, model lookup, rules and imperative validation.
The application still owns every field value. It should rebuild an immutable
`Map`/`List` model from current state and pass matching `path` values to
`NativeFormItem`; Form never mutates the model.

**Public types**

- `NativeFormRules` is `Map<String, Any?>`. A key can be a flat path such as
  `"user.name"`, or rules can be nested in `Map`, `List` and object-array nodes.
  Paths support dot names and numeric brackets such as `users[0].email`.
- `NativeFormTrigger` defines the standard string constants `Input`, `Change`,
  `Blur` and `Focus`. A custom string is also valid and can be passed to
  `NativeFormItemController.validate(trigger = ...)`.
- `NativeFormLabelPlacement` is `Left` or `Top`.
  `NativeFormLabelAlign` is `Left`, `Center` or `Right`; `Center` is a Compose
  extension, while Naive UI exposes left/right only.
- `NativeFormLabelWidth.Auto` measures all participating labels and uses the
  largest width. `NativeFormLabelWidth.Fixed(width: Dp)` uses a fixed Compose
  width. Call `invalidateLabelWidth()` after dynamic label content changes.
- `NativeFormRequireMarkPlacement` is `Left`, `Right` or `RightHanging`.
  `NativeFormValidationStatus` is `Error`, `Warning` or `Success`.
  `NativeFormRuleLevel` is `Error` or `Warning`.
- `NativeFormValidateMessages(required, type, min, max, len, pattern, enum,
  whitespace, validationFailed)` supplies fallback text. `%s` is replaced by
  label, then path, and `%d` by the constraint.
- `NativeFormValidationError(path, label, message, level, ruleKey)` is one
  issue. `NativeFormValidationResult(errors, warnings)` aggregates issues;
  `valid` is true when `errors` is empty, so warning-only results are valid.

`NativeFormRule` parameters are:

- `key`: stable rule identity used by partial-validation filters.
- `required`, `type`, `min`, `max`, `len`, `pattern`, `allowedValues`,
  `whitespace` and `transform`: built-in constraints. Supported type names are
  `string`, `number`, `array` and `boolean`. For `Number`, min/max/len are
  numeric; for string/collection/array they use length or size.
- `level`: error by default. Warning rules run only when error rules pass.
- `message` or `renderMessage`: fixed or dynamically calculated text.
- `trigger`: standard or custom trigger strings. An automatic trigger applies
  only rules that explicitly contain it. A manual `validate()` without a
  trigger applies all rules regardless of their trigger list.
- `validator` and `asyncValidator`: custom synchronous/suspending checks.
  `true`, `null` or `Unit` passes; `false` uses the fallback message; `String`,
  `Throwable` or `NativeFormValidationError` returns an issue. A rule with a
  failing built-in constraint does not also run its custom validator.

With `NativeFormItem(first = false)`, rules in the error group run concurrently
and keep declaration order in the returned list; warnings then do the same if
there were no errors. With `first = true`, rules run in order and stop at the
first issue. A form controller validates different FormItems concurrently and
aggregates them in current registration order. This behavior is shared by
Desktop, Android and Web/Wasm.

**Form and item API**

- `NativeForm(modifier, inline, labelWidth, labelAlign, labelPlacement, model,
  rules, validateMessages, showFeedback, showLabel, showRequireMark,
  requireMarkPlacement, disabled, size, controller, content)` supplies defaults
  and registers child items. `inline=true` uses a wrapping `FlowRow`; otherwise
  items form a vertical column.
- `NativeFormItem(modifier, label, path, value, rule, rulePath, required,
  feedback, first, ignorePathChange, labelWidth, labelPlacement, labelAlign,
  size, disabled, showFeedback, showLabel, showRequireMark,
  requireMarkPlacement, validationStatus, feedbackTextAlign, labelContent,
  renderFeedback, labelModifier, contentModifier, feedbackModifier, controller,
  content)` has overloads for one rule and a rule list.
- `NativeFormItemGi(...)` accepts all FormItem parameters plus `span`, `offset`,
  `suffix`, `spanResponsive` and `offsetResponsive`. Use it inside `NativeGrid`.
  It also has single-rule and rule-list overloads.
- `rulePath` changes only where rules are read. `path` remains the model lookup,
  registration and error path. Item-local rules run before Form rules.
- `value` is primarily for a standalone FormItem. A non-null value overrides
  model lookup; when `path` is non-null and `value` is null, model lookup is
  used. Represent a controlled null inside the model itself.
- `required=true` only controls the required mark. Validation requires a
  `NativeFormRule(required = true)`.
- `feedback` and `validationStatus` override runtime rule feedback.
  `labelContent` and `renderFeedback` are Compose slot equivalents. CSS class,
  style and label attributes map to the three Modifier parameters and slots.
- Changing `path` clears runtime feedback unless `ignorePathChange=true`.
  `showLabel`, `showFeedback`, mark placement and size inherit from Form unless
  explicitly set. Disabled state uses OR semantics: an item can disable itself,
  but `disabled=false` cannot re-enable it inside a disabled Form.

**Controlled form example**

```kotlin
var name by remember { mutableStateOf("") }
var email by remember { mutableStateOf("") }
var saving by remember { mutableStateOf(false) }
val formController = rememberNativeFormController()
val scope = rememberCoroutineScope()

val model = mapOf(
    "profile" to mapOf(
        "name" to name,
        "email" to email,
    ),
)
val rules: NativeFormRules = mapOf(
    "profile" to mapOf(
        "name" to NativeFormRule(
            required = true,
            min = 2,
            trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur),
            message = "Enter at least two characters",
        ),
        "email" to listOf(
            NativeFormRule(
                required = true,
                trigger = setOf(NativeFormTrigger.Blur),
                message = "Email is required",
            ),
            NativeFormRule(
                pattern = Regex("[^@]+@[^@]+"),
                trigger = setOf(NativeFormTrigger.Blur),
                message = "Email is invalid",
            ),
        ),
    ),
)

NativeForm(
    model = model,
    rules = rules,
    controller = formController,
    labelPlacement = NativeFormLabelPlacement.Left,
    labelWidth = NativeFormLabelWidth.Auto,
    disabled = saving,
) {
    NativeFormItem(label = "Name", path = "profile.name") {
        NativeTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    NativeFormItem(label = "Email", path = "profile.email") {
        NativeTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    NativeFormItem(showLabel = false) {
        NativeButton(
            text = "Save",
            loading = saving,
            onClick = {
                scope.launch {
                    val result: NativeFormValidationResult = formController.validate()
                    if (result.valid) {
                        saving = true
                        try {
                            saveProfile(name, email)
                        } finally {
                            saving = false
                        }
                    }
                }
            },
        )
    }
}
```

NativeUI input components call the matching FormItem triggers through
`LocalNativeFormItemState`; the example does not need to manually call
`triggerInput` or `triggerBlur`. Automatic validation waits for the next UI
frame so the latest model snapshot is visible. Repeated automatic requests
cancel the previous job. If async validations overlap, every explicit
controller call still returns its own result, but only the last-started request
may update visible item feedback. `restoreValidation()` also invalidates any
unfinished result so old feedback cannot reappear.

**Controllers and partial validation**

- `rememberNativeFormController()` returns `NativeFormController`.
  `validate(shouldRuleBeApplied)` is suspend and validates all registered items
  with non-null paths. `restoreValidation()` clears all feedback;
  `invalidateLabelWidth()` remeasures Auto labels.
- `rememberNativeFormItemController()` returns `NativeFormItemController`.
  `validate(trigger, shouldRuleBeApplied)` targets one item. Trigger filtering
  happens before `shouldRuleBeApplied`. It also exposes the two restore/measure
  methods.
- Bind one controller to one active Form or FormItem. If ownership moves during
  composition, disposing the old owner clears only callbacks that owner
  installed; simultaneous owners are still ambiguous and unsupported.

```kotlin
val form = rememberNativeFormController()
val confirmationItem = rememberNativeFormItemController()
val scope = rememberCoroutineScope()

NativeForm(model = model, rules = rules, controller = form) {
    NativeFormItem(path = "password", label = "Password") {
        NativeTextField(value = password, onValueChange = { password = it })
    }
    NativeFormItem(
        path = "confirmation",
        label = "Confirm",
        controller = confirmationItem,
    ) {
        NativeTextField(
            value = confirmation,
            onValueChange = {
                confirmation = it
                scope.launch {
                    confirmationItem.validate(trigger = "password-input")
                }
            },
        )
    }
}

NativeButton(
    text = "Validate account rules",
    onClick = {
        scope.launch {
            val accountRules = form.validate { rule ->
                rule.key == null || rule.key?.startsWith("account-") == true
            }
            if (accountRules.valid) submitAccount()
        }
    },
)
```

**Grid layout**

```kotlin
NativeForm(model = model, rules = rules) {
    NativeGrid(cols = 2, xGap = 16.dp) {
        NativeFormItemGi(span = 1, label = "First name", path = "firstName") {
            NativeTextField(value = firstName, onValueChange = { firstName = it })
        }
        NativeFormItemGi(span = 1, label = "Last name", path = "lastName") {
            NativeTextField(value = lastName, onValueChange = { lastName = it })
        }
    }
}
```

Choose `NativeFormItemGi` only when the item is a direct `NativeGrid` child.
For compact Android widths, use responsive spans or a one-column grid rather
than fixed desktop widths.

**Custom input integration**

`NativeFormItemState(path, inputStatus, validationStatus, feedback, disabled,
requestValidation, clearValidation, size)` is passed to the item content and
provided through `LocalNativeFormItemState`. Its `triggerInput`,
`triggerChange`, `triggerBlur` and `triggerFocus` methods request standard
validation.

Reusable input components should call
`rememberNativeFormFieldState(size, disabled, status, defaultSize)`. It returns
`NativeFormFieldState(size, disabled, status, formItemState)` and exposes the
same trigger methods plus `clearValidation()`. Explicit component size,
disabled and status take priority over FormItem values at this helper boundary.

```kotlin
@Composable
fun NativePriorityEditor(
    value: Int,
    onValueChange: (Int) -> Unit,
    size: NativeSize? = null,
    disabled: Boolean? = null,
    status: NativeStatus? = null,
) {
    val field = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
    )

    NativeButton(
        text = "Priority $value",
        size = field.size,
        disabled = field.disabled,
        type = if (field.status == NativeStatus.Error) {
            NativeButtonType.Error
        } else {
            NativeButtonType.Default
        },
        onClick = {
            onValueChange((value + 1).coerceAtMost(5))
            field.triggerInput()
            field.triggerChange()
        },
    )
}

NativeFormItem(label = "Priority", path = "priority") {
    NativePriorityEditor(value = priority, onValueChange = { priority = it })
}
```

Wrap popup menus, preview layers and unrelated nested controls in
`NativeFormIsolatedContent { ... }`. It clears `LocalNativeFormItemState` for
that subtree so an overlay does not accidentally inherit field disabled,
status, size or trigger behavior.

```kotlin
NativeFormItem(label = "Assignee", path = "assignee") {
    AssigneePicker(value = assignee, onValueChange = { assignee = it })

    NativeFormIsolatedContent {
        NativeButton(
            text = "Open assignee help",
            onClick = { showAssigneeHelp = true },
        )
    }
}
```

**Platform and performance notes**

- Form validation and rule ordering are common coroutine code, so Desktop,
  Android and Web/Wasm share the same semantics. There is no DOM `<form>` or
  submit event on any target; invoke a suspend controller method from a
  coroutine on button click or keyboard submit handling.
- Use immutable model/rule snapshots or Compose state-backed collections.
  Mutating an ordinary Map/List in place does not notify Compose, so automatic
  validation may continue to see the old composition snapshot.
- A FormItem composes its content normally; Form is not virtualized. Split very
  large multi-step forms into pages or conditionally composed sections. Async
  fields and same-level rules run concurrently, but application validators
  should still be cancellable and avoid blocking the UI dispatcher.
- Auto label width stores measured physical pixels internally and exposes Dp.
  Dynamic localization or font changes should be followed by
  `invalidateLabelWidth()` when the label subtree does not naturally remeasure.

### Data Display

#### Table

- `NativeSimpleTable(headerRows, bodyRows, modifier, size, bordered, bottomBordered, singleLine, singleColumn, striped)`
- `NativeTable(modifier, size, bordered, bottomBordered, singleLine, singleColumn, striped, content)`
- `NativeTable(headerRows, bodyRows, ...)`
- DSL models: `NativeTableCell`, `NativeTableRow`, `NativeTableScope`,
  `NativeTableSectionScope`, `NativeTableRowScope`.
- Enum: `NativeTableAlign(Left, Center, Right)`.

#### Data Table

`NativeDataTable<T>` owns table UI state and data transformation, but it never
mutates row objects. The caller supplies stable row/column models and owns every
controlled value. Choose local mode for in-memory data and `remote=true` when a
server owns sorting, filtering or pagination.

**Main API**

`NativeDataTable(columns, data, modifier, rowKey, size, bordered,
bottomBordered, singleLine, singleColumn, striped, remote, loading, minHeight,
maxHeight, scrollX, virtualScroll, virtualScrollX, virtualScrollHeader,
headerHeight, minRowHeight, heightForRow, pagination, paginateSinglePage,
paginationBehaviorOnFilter, children, indent, cascade,
allowCheckingNotLoaded, checkedRowKeys, defaultCheckedRowKeys, selectionMode,
expandedRowKeys, defaultExpandedRowKeys, defaultExpandAll, stickyExpandedRows,
controller, summary, summaryPlacement, empty, loadingContent, renderCell,
renderExpandIcon, rowProps, rowModifier, getCsvCell, getCsvHeader, onLoad,
onScroll, onUnstableColumnResize, onUpdateSorter, onUpdateSorters,
onUpdateFilters, onUpdateCheckedRowKeys, onUpdateCheckedRowKeysWithMeta,
onUpdateExpandedRowKeys, onRowClick, onRowActivation, style, interactions)` is
the only table composable.

Layout and appearance parameters:

- `rowKey: (T) -> Any` must be unique and stable. The fallback uses the row
  object itself and is suitable only for immutable objects with stable equality.
- `size` is `NativeSize.Tiny`, `Small`, `Medium` or `Large`; Tiny is a
  NativeUI extension. `bordered`, `bottomBordered`, `singleLine`,
  `singleColumn` and `striped` control borders and zebra rows.
- `minHeight` and `maxHeight` constrain the body. A bounded `maxHeight` is
  required for useful vertical virtualization. `scrollX` is the complete
  horizontal content width and should be set for fixed or many columns.
- `loading` overlays the table. Selection, selection-menu and expand actions
  are ignored while loading. `loadingContent` replaces the default spinner.
- `empty` replaces `NativeEmpty`. `summary(currentPageRows)` returns
  `NativeDataTableSummaryCell` values and is placed at `Top` or `Bottom` by
  `NativeDataTableSummaryPlacement`.
- `NativeDataTableCellStyle(backgroundColor, textColor, fontWeight)`,
  column `cellModifier`, table `rowModifier`, and `NativeDataTableRowProps`
  replace DOM class/style/cell-props/row-props.

State and events:

- Local mode applies filters, then sorters, then tree expansion, then local
  pagination. `summary`, default CSV export and visible rows use the resulting
  current page.
- `remote=true` skips local filter/sort/pagination slicing. Pass the server's
  current page as `data`, expose total count/page count through pagination, and
  fetch again from update callbacks.
- `onUpdateSorter` receives the first active sorter; `onUpdateSorters` receives
  the complete priority-ordered list. `onUpdateFilters` receives all active
  known filters.
- `checkedRowKeys` and `expandedRowKeys` are controlled when non-null.
  `defaultCheckedRowKeys`, `defaultExpandedRowKeys` and `defaultExpandAll` seed
  uncontrolled state. Update controlled values from their callbacks.
- Checked/expanded callback row lists include matching descendants even when
  those tree nodes are currently collapsed, as long as the rows exist in the
  currently supplied input tree. `NativeDataTableCheckMeta<T>` adds `row` and
  `NativeDataTableCheckAction(Check, Uncheck, CheckAll, UncheckAll)`.
- `onScroll(horizontal, vertical)` reports physical pixel offsets. In virtual
  mode vertical position is reconstructed from actual row heights.
- `onUnstableColumnResize(column, width)` fires when a resize drag finishes.
  `onRowClick(row)` is the table-level fallback; a row-specific callback in
  `rowProps` takes priority.
- `onRowActivation(NativeDataTableRowActivation<T>)` observes both ordinary row
  activation and a child-owned primary release. It provides row/key/index,
  `sourceColumnKey`, `consumedByChild`, and the semantic pointer event. Child
  controls never invoke `onRowClick`.

**v4 anatomy and interactions**

`NativeDataTablePart` exposes `Root`, `Table`, `Header`, `HeaderCell`, `Body`,
`Row`, `Cell`, `Selection`, `Expand`, `ExpandedRow`, `Summary`, `Loading`,
`Empty` and `Pagination`. `NativeDataTableStyle` accepts one
`NativeDataTablePartStyle` resolver for each part. Repeated parts receive
`NativeDataTablePartState`, whose `scope` is a stable
`NativeDataTablePartScope(part, rowKey, columnKey, rowIndex)`.

- `Row` identity is `rowKey`; `Cell`, `Selection` and `Expand` identity is
  `rowKey + columnKey`. Virtual rows/columns, fixed columns, merged cells and
  tree indentation do not change these identities.
- State includes common enabled/loading/hovered/pressed/focused/selected/
  expanded fields plus `checked`, `sorting`, `filtered`, `striped`, `fixed`
  and `columnType`.
- `NativeDataTableInteractions` uses `NativeDataTablePartInteractions` for
  fixed and repeated parts. Built-in selection/expand/sort/filter runs first,
  then compatible `rowProps`/`onRowClick`, then the hit part and root.
  `NativePointerEvent.consume()` stops only part-to-root propagation.
- Selection and expand controls own their clicks and do not additionally fire
  the row callback. While `loading=true`, operation interactions and built-in
  updates are disabled; the overlay remains addressable as the `Loading` part.
- Secondary click is `onContextClick`; touch long press is independently
  `onLongPress`. Existing `NativeDataTableRowProps.onContextMenu` runs before
  v4 context handlers and keeps window-relative physical-pixel coordinates.

```kotlin
NativeDataTable(
    columns = columns,
    data = rows,
    rowKey = { it.id },
    style = NativeDataTableStyle(
        row = NativeDataTablePartStyle { state ->
            Modifier.background(
                if (state.selected) Color(0x2414B8A6) else Color.Transparent,
            )
        },
        cell = NativeDataTablePartStyle { state ->
            Modifier.border(
                width = if (state.columnKey == "status") 1.dp else 0.dp,
                color = Color(0xFF0F766E),
            )
        },
    ),
    interactions = NativeDataTableInteractions(
        cell = NativeDataTablePartInteractions { scope ->
            NativeInteractions(onClick = { event ->
                println("${scope.rowKey}/${scope.columnKey}")
                event.consume()
            })
        },
    ),
)
```

**Columns**

`NativeDataTableColumn<T>` has these parameters:

- Identity/content: `key`, `title`, `type`, `value`, `children`.
  `NativeDataTableColumnType` is `Default`, `Selection` or `Expand`. Group
  columns use `children`; leaf columns render body cells.
- Layout: `width`, `minWidth`, `maxWidth`, `fixed`, `resizable`, `align`,
  `titleAlign`, `titleColSpan`, `colSpan`, `rowSpan`, `tree`.
  `NativeDataTableAlign` is `Left`, `Center`, `Right`; fixed is
  `NativeDataTableFixed.Left` or `Right`.
- Export/display: `allowExport`, `ellipsis`, `ellipsisTooltip`, `cellModifier`,
  `cellStyle`.
- Sorting: `sortable`, `sorter`, `sorterPriority`, `customNextSortOrder`,
  `sortOrder`, `sortOrderControlled`, `defaultSortOrder`.
- Filtering: `filterOptions`, `filter`, `filterMode`, `filterMultiple`,
  `filterValues`, `defaultFilterValues`. `NativeDataTableFilterMode.Or` accepts
  any selected value in one column; `And` requires all. Different columns are
  always combined with AND.
- Selection/expand: `disabled`, `selectionOptions`, `expandable`.
- Slots: `renderHeader`, `renderFilterIcon`, `renderFilterMenu`,
  `renderSorterIcon`, `render`, `renderExpand`.

Sorting rules:

- A local column needs a `Comparator<T>` in `sorter`. `sortable=true` without a
  comparator displays/updates sort state for remote or application-managed
  sorting.
- `defaultSortOrder` seeds uncontrolled state. A column is controlled when
  `sortOrderControlled=true` or `sortOrder` is non-null. If any controlled sort
  column exists, active sorter state comes from controlled columns; write
  `onUpdateSorters` back into those columns.
- `NativeDataTableSortOrder` is `Ascend` or `Descend`.
  `NativeDataTableSortState(columnKey, order, priority)` is callback/controller
  state. Positive `sorterPriority` values participate in multi-column sorting;
  higher priority compares first.
- `customNextSortOrder(current)` replaces the normal null -> Ascend -> Descend
  -> null header-click cycle.

Filtering rules:

- `NativeDataTableFilterOption(label, value)` defines a menu option.
- If `filter` is null, local matching compares `column.value(row)` with the
  selected option. Supply `filter(optionValue, row)` for domain matching.
- `filterValues` controls a column even when it is an empty list.
  `defaultFilterValues` seeds uncontrolled state. `filterMultiple=false`
  restricts the menu to one selected value.
- `NativeDataTablePaginationBehaviorOnFilter` is `Current` or `First`. Current
  preserves the page and clamps it to the new last page; First returns to page
  1.

**Render scopes**

- `NativeDataTableHeaderScope<T>(column, sortOrder, filterValues)` is the
  receiver of `renderHeader`.
- `NativeDataTableFilterIconScope<T>(column, active, show)` is the receiver of
  `renderFilterIcon`; `show` indicates that the menu is open.
- `NativeDataTableFilterMenuScope<T>(column, values, setValues, hide)` is the
  receiver of `renderFilterMenu`. Call `setValues` to update the filter and
  `hide` when a custom menu has committed.
- `NativeDataTableSorterIconScope<T>(column, order)` is the receiver of
  `renderSorterIcon`.
- `NativeDataTableCellScope<T>(row, rowIndex, column, value)` is the receiver of
  column `render` and table `renderCell`; column render wins.
- `NativeDataTableExpandScope<T>(row, rowIndex)` renders expanded content.
  `NativeDataTableExpandIconScope<T>(row, rowIndex, expanded)` renders the
  expand trigger icon.

```kotlin
val statusColumn = NativeDataTableColumn<JobRow>(
    key = "status",
    title = "Status",
    value = { it.status },
    filterOptions = listOf(
        NativeDataTableFilterOption("Queued", "queued"),
        NativeDataTableFilterOption("Running", "running"),
    ),
    renderHeader = {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(column.title)
            if (filterValues.isNotEmpty()) Text("(${filterValues.size})")
        }
    },
    renderFilterIcon = {
        Text(if (active) "F*" else "F")
    },
    renderFilterMenu = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NativeButton(
                text = "Running only",
                onClick = {
                    setValues(listOf("running"))
                    hide()
                },
            )
            NativeButton(
                text = "Clear",
                onClick = {
                    setValues(emptyList())
                    hide()
                },
            )
        }
    },
)
```

**Pagination**

`NativeDataTablePagination` delegates the full `NativePagination` public API:
simple/page/pageSize/count state, `NativePaginationSizeOption`, quick jumper,
size, disabled, pageSlot, responsive mode, display order, quick-jump dropdown,
all prefix/suffix/prev/next/goto/label slots, style and interactions. It adds
pagination-bar `alignment`, `spacing`, `marginTop`, and `fillMaxWidth` layout.

- Non-null `page`/`pageSize` are controlled. Defaults seed internal state.
- In local mode page count is derived from transformed row count and page size.
- In remote mode `itemCount` takes priority; otherwise explicit `pageCount` is
  used. The caller supplies already-paged data.
- `paginateSinglePage=false` hides the pagination bar when there is one page.
- `spacing` maps to Pagination item spacing. Size-picker entries preserve their
  custom labels and disabled state and are never clearable.

**Selection and tree data**

- Add one `Selection` column. `NativeDataTableSelectionMode.Multiple` uses
  checkboxes; `Single` uses radio behavior.
- Column `disabled(row)` excludes a row from selection and select-all.
- `NativeDataTableSelectionOption<T>(label, key, action, onSelect)` adds a
  header menu item. `NativeDataTableSelectionAction` is `Custom`, `All` or
  `None`. In local mode All and None apply to all filtered tree rows, including
  collapsed descendants. Remote mode can act only on the rows supplied for the
  current response. Custom receives current-page selectable rows and returns
  the complete desired key set.
- `children(row)` supplies tree children. Set `tree=true` on the content column
  that should display indentation/expand controls. `indent` is Dp per depth.
- `cascade=true` checks/unchecks loaded descendants with a parent.
  `allowCheckingNotLoaded` preserves Naive's async-tree API shape, but Compose
  has no hidden unloaded-node marker; the caller must reconcile server children
  when they arrive.
- `onLoad(row)` is called when an expandable row without loaded children opens.
  It is not suspend; launch application work and write new children plus
  controlled expanded keys back through state.
- Add an `Expand` column with `renderExpand` for a separate expanded detail row.
  `stickyExpandedRows` keeps that content as an independent horizontal layer.

**Row props and pointer behavior**

`NativeDataTableRowProps<T>(modifier, onClick, onContextMenu,
backgroundColor)` customizes one row.

- Touch, Stylus and Eraser clicks do not depend on mouse button flags. Mouse
  rows accept primary click only. Clicks canceled by child controls or scrolling
  do not fire the row callback.
- Child controls emit one row activation observation with
  `consumedByChild=true` on release; drags beyond touch slop emit no activation.
- Touch-only Android/Web skip hover observation and show the same row feedback
  during press. Desktop and hover-capable Web keep hover feedback.
- `onContextMenu(NativeDataTableContextMenuScope<T>)` is secondary-click only.
  `NativeDataTableContextMenuScope(row, rowIndex, x, y)` uses window-relative
  physical pixels, suitable for a manually positioned `NativeDropdown`.
  Android touch long-press is not implicitly mapped to context menu; provide an
  action column or normal-click menu for touch users. An external Android mouse
  can use secondary click.

```kotlin
var menuRow by remember { mutableStateOf<JobRow?>(null) }
var menuPosition by remember { mutableStateOf(IntOffset.Zero) }

NativeDataTable(
    columns = columns,
    data = rows,
    rowKey = { it.id },
    rowProps = { row, _ ->
        NativeDataTableRowProps(
            onClick = { openJob(it.id) },
            onContextMenu = { event: NativeDataTableContextMenuScope<JobRow> ->
                menuRow = event.row
                menuPosition = IntOffset(event.x, event.y)
            },
        )
    },
)
```

**Controller and CSV**

Create `NativeDataTableController` with
`rememberNativeDataTableController()`. Bind one controller to one active table.
Table state changes update stable delegates instead of reinstalling actions;
disposing an old owner clears only callbacks it installed.

- Read `filters`, `sorter`, `sorters`, and `page`. Detached controllers return
  empty/null/page 1.
- `clearFilters()` and `filters(mapOrNull)` update known uncontrolled columns
  and emit callbacks. Controlled `filterValues` remain authoritative.
- `clearSorter()` clears sorter state. `sort(columnKey, order = Ascend)` accepts
  only Default columns with `sortable=true` or a comparator. Unknown,
  Selection, Expand and non-sortable columns are no-ops. Pass null to clear that
  sortable column.
- `page(page)` clamps to the available page range.
- `scrollTo(left, top)` is suspend. Both coordinates are physical pixels; null
  preserves that axis and negative values clamp to zero. In virtual mode `top`
  is mapped through real variable row heights to `LazyListState` index/offset,
  so the same absolute-pixel contract works in ordinary and virtual bodies.
- `downloadCsv(NativeDataTableCsvOptions)` returns CSV text on Desktop, Android
  and Web/Wasm. It never creates or downloads a file.

`NativeDataTableCsvOptions(fileName = "data.csv", keepOriginalData = false)`:

- `keepOriginalData=false` exports the current filtered/sorted/expanded page.
  `true` exports the original top-level `data` supplied to the table before
  filtering, sorting and pagination.
- `fileName` is Naive-compatible metadata. Because NativeUI returns text, it
  does not alter output; use it in application save/share/upload code.
- Only Default leaf columns with `allowExport=true` are exported.
  `getCsvHeader(column)` and `getCsvCell(value, row, column)` override text.
- NativeUI uses standard double-quote CSV escaping for commas, quotes and line
  breaks. This is more interoperable than Naive's browser helper, which escapes
  commas with backslashes.

```kotlin
val tableController = rememberNativeDataTableController()
val scope = rememberCoroutineScope()

Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    NativeButton(
        text = "Sort duration",
        onClick = { tableController.sort("duration", NativeDataTableSortOrder.Descend) },
    )
    NativeButton(
        text = "Scroll to 1200px",
        onClick = { scope.launch { tableController.scrollTo(top = 1_200) } },
    )
    NativeButton(
        text = "Export current page",
        onClick = {
            val options = NativeDataTableCsvOptions(fileName = "jobs.csv")
            val csv = tableController.downloadCsv(options)
            saveCsvText(options.fileName, csv)
        },
    )
}

NativeDataTable(
    columns = columns,
    data = rows,
    rowKey = { it.id },
    controller = tableController,
    maxHeight = 360.dp,
)
```

**Controlled local example**

```kotlin
data class JobRow(
    val id: Long,
    val name: String,
    val status: String,
    val duration: Int,
)

var page by remember { mutableIntStateOf(1) }
var pageSize by remember { mutableIntStateOf(20) }
var statusFilters by remember { mutableStateOf<List<Any>>(emptyList()) }
var durationOrder by remember { mutableStateOf<NativeDataTableSortOrder?>(null) }

val columns = remember(statusFilters, durationOrder) {
    listOf(
        NativeDataTableColumn<JobRow>(
            key = "name",
            title = "Name",
            minWidth = 180.dp,
            value = { it.name },
        ),
        NativeDataTableColumn<JobRow>(
            key = "status",
            title = "Status",
            width = 120.dp,
            value = { it.status },
            filterOptions = listOf(
                NativeDataTableFilterOption("Queued", "queued"),
                NativeDataTableFilterOption("Running", "running"),
            ),
            filterValues = statusFilters,
        ),
        NativeDataTableColumn<JobRow>(
            key = "duration",
            title = "Duration",
            width = 110.dp,
            value = { it.duration },
            sorter = compareBy { it.duration },
            sortOrder = durationOrder,
            sortOrderControlled = true,
        ),
    )
}

NativeDataTable(
    columns = columns,
    data = jobs,
    rowKey = { it.id },
    pagination = NativeDataTablePagination(
        page = page,
        pageSize = pageSize,
        showSizePicker = true,
        onUpdatePage = { page = it },
        onUpdatePageSize = {
            pageSize = it
            page = 1
        },
    ),
    onUpdateFilters = { filters ->
        statusFilters = filters["status"].orEmpty()
    },
    onUpdateSorter = { sorter ->
        durationOrder = sorter?.takeIf { it.columnKey == "duration" }?.order
    },
)
```

**Remote example**

```kotlin
NativeDataTable(
    columns = remoteColumns,
    data = response.rows,
    rowKey = { it.id },
    remote = true,
    loading = loading,
    pagination = NativeDataTablePagination(
        page = query.page,
        pageSize = query.pageSize,
        itemCount = response.total,
        onUpdatePage = { query = query.copy(page = it) },
        onUpdatePageSize = { query = query.copy(page = 1, pageSize = it) },
    ),
    onUpdateFilters = { query = query.copy(page = 1, filters = it) },
    onUpdateSorters = { query = query.copy(page = 1, sorters = it) },
)
```

**Virtual rows and columns**

- `virtualScroll=true` uses `LazyColumn` and requires a bounded body. It disables
  body `rowSpan`. `minRowHeight` is the estimate/minimum; `heightForRow(row,
  rowIndex)` supplies real Dp height for variable rows.
- `virtualScrollX=true` composes ordinary columns intersecting the horizontal
  viewport plus half a viewport of overscan. Left/right fixed columns always
  remain composed, while layout keeps the complete `scrollX` width.
- Give every leaf column a stable explicit `width`, set `scrollX`, enable
  `virtualScroll`, and provide row heights. `colSpan` is clipped to available
  virtual columns and `rowSpan` is disabled.
- `virtualScrollHeader=false` keeps the full grouped header. Enable it to
  virtualize the header as one leaf row; grouped header colSpan/rowSpan no
  longer apply. Before viewport measurement all columns render to avoid a blank
  first frame.

```kotlin
data class WideRow(val id: Int)

val wideColumns = remember {
    List(1_000) { index ->
        NativeDataTableColumn<WideRow>(
            key = "column-$index",
            title = "Column $index",
            width = 100.dp,
            fixed = when (index) {
                0, 1 -> NativeDataTableFixed.Left
                998, 999 -> NativeDataTableFixed.Right
                else -> null
            },
            value = { row -> "$index-${row.id}" },
        )
    }
}

NativeDataTable(
    columns = wideColumns,
    data = rows,
    rowKey = { it.id },
    maxHeight = 320.dp,
    scrollX = 100_000.dp,
    virtualScroll = true,
    virtualScrollX = true,
    virtualScrollHeader = true,
    minRowHeight = 48.dp,
    heightForRow = { _, _ -> 48.dp },
    headerHeight = 48.dp,
)
```

**Platform and performance notes**

- Core table transformation, selection, CSV, virtual-window and controller
  logic is common code on Desktop, Android and Web/Wasm.
- DataTable cells with `ellipsis=true` use `NativePerformantEllipsis`.
  Desktop/hover Web defer full overflow measurement until first hover; Android
  and touch Web retain immediate tooltip/tap behavior.
- Keep `columns`, comparators, filters, `rowKey`, `children`, `heightForRow` and
  render lambdas stable. Rebuilding thousands of columns or changing function
  identity every frame invalidates remembered transformation/layout work.
- Vertical virtualization limits row composition; horizontal virtualization
  limits ordinary cell composition. Without `virtualScrollX`, every leaf column
  in each visible row is composed even when horizontally offscreen.
- Fixed columns remain composed and layered by design. Limit the number of
  fixed columns and avoid expensive content in every fixed cell.
- Editable cells own their editor state in the application row model. Use
  stable row keys so virtualization reuses the correct composition.
- Theme with `NativeComponentThemeOverrides.dataTable`; tokens cover headers,
  cells, borders, typography, padding, row hover/press, sorting, filter menus,
  loading overlay, fixed shadows, resizing and pagination spacing.

#### Descriptions

`NativeDescriptions` displays key/value metadata. Use it for a small, stable set
of facts such as account details, build metadata, or an order summary. It is
not a virtualized data grid; use `NativeDataTable` for many rows.

Choose one construction style. Do not mix them for the same component:

- Data driven: `NativeDescriptions(items = List<NativeDescriptionItem>, ...)`.
  Prefer this when data comes from a view model or can be reordered.
- DSL: `NativeDescriptions(...) { item(...) }`. Prefer this for a small static
  description block. The receiver is `NativeDescriptionsScope`.

Parent API:

- `modifier: Modifier = Modifier` is applied to the outer column.
- `title: String? = null` renders the textual header. A nonempty `title` wins
  over `header`; `title = ""` permits the header slot to render.
- `columns: Int = 3` is the preferred Kotlin name for the total number of
  logical columns. It is clamped to at least one.
- `column: Int? = null` is the Naive compatibility alias. When non-null it
  takes precedence over `columns`.
- `labelPlacement: NativeDescriptionsLabelPlacement = Top` is `Top` or `Left`.
  With `Top`, label and content are separate visual rows. With `Left`, the
  label is inline in an unbordered table and a separate header cell in a
  bordered table.
- `labelAlign: NativeDescriptionsLabelAlign = Left` applies to header cells:
  `Left`, `Center`, or `Right`.
- `separator: String = ":"` is only rendered for unbordered `Left` placement.
- `size: NativeSize? = null` resolves as explicit `size`, then
  `NativeConfigProvider`'s `componentDefaults.descriptions?.size`, then
  `NativeSize.Medium`. `Tiny` intentionally uses the Small tokens because
  Naive exposes only small, medium, and large Descriptions sizes.
- `bordered: Boolean = false` draws a table border and separated label/content
  cells.
- `labelModifier` and `contentModifier` apply to all respective cells. They
  are the Compose replacement for Naive's label/content class and style props.
- `header: @Composable BoxScope.() -> Unit` is custom header content when
  `title` is null or empty.

`NativeDescriptionItem` and `NativeDescriptionsScope.item(...)` accept:

- `label: String? = null`, `span: Int = 1`, `labelModifier`, and
  `contentModifier`.
- `labelContent: @Composable BoxScope.() -> Unit` is used only when `label`
  is null. A non-null `label`, including `""`, has priority.
- `content: @Composable BoxScope.() -> Unit` is required item content.
- `span` is clamped to `1..columns`; an item that would overflow the current
  row starts a new row. The last item in a row grows through remaining cells,
  matching Naive table behavior.

```kotlin
NativeDescriptions(
    title = "Deployment",
    columns = 3,
    bordered = true,
    labelPlacement = NativeDescriptionsLabelPlacement.Left,
    size = NativeSize.Small,
) {
    item(label = "Region") { Text("ap-southeast-1") }
    item(label = "Version") { Text(build.version) }
    item(label = "Owner") { Text(build.owner) }
    item(label = "Notes", span = 3) {
        Text(build.notes)
    }
}
```

For data-driven state, give the model list a stable identity and preserve
per-item composition identity in caller-owned content where needed:

```kotlin
val items = remember(revision) {
    deployment.fields.map { field ->
        NativeDescriptionItem(label = field.label, span = field.span) {
            Text(field.value)
        }
    }
}
NativeDescriptions(items = items, columns = 2)
```

**Platform and performance notes**

- The grid, sizing precedence, span packing, theme tokens, and slot behavior
  are common Compose code on Desktop, Android, and Web/Wasm.
- Bounded layouts distribute widths by cumulative pixel boundaries, so small
  widths cannot leave one-pixel gaps between cells. In an unbounded parent such
  as `horizontalScroll`, the component measures a natural row width first
  rather than attempting to use an infinite layout width.
- In a truly unbounded parent each row can have its own natural width. Wrap the
  whole component in a bounded container when a table-wide fixed width is
  required.
- This component composes every item. Keep `items` and item lambdas stable;
  use `NativeDataTable` or a `LazyColumn` for a large changing dataset.
- Theme with `NativeComponentThemeOverrides.descriptions`. Desktop, Android,
  and Web share its colors, borders, typography, padding, and radius tokens.

#### List And Thing

- `NativeList(items, modifier, size, bordered, clickable, hoverable, showDivider, header, footer)`
- `NativeList(modifier, size, bordered, clickable, hoverable, showDivider, header, footer, content)`
- Model: `NativeListItem`.
- `NativeThing(modifier, title, titleExtra, description, content, contentIndented, descriptionModifier, contentModifier, avatar, header, headerExtra, descriptionContent, footer, action, defaultContent)`

Use `clickable = true` when a list item's `onClick` should be interactive.
`NativeThing` is presentational; put its explicit action in the `action` slot.

```kotlin
NativeList(bordered = true, clickable = true) {
    item(key = "build-42", onClick = ::openBuild) {
        Text("Build 42")
        Text("Completed")
    }
}

NativeThing(
    title = "Release v0.4",
    description = "Ready to publish",
    avatar = { NativeAvatar(text = "R") },
    action = { NativeButton(text = "Open", onClick = ::openRelease) },
)
```

Use `NativeReorderableList` for a vertically scrolling, stable-key order editor.
It supports mouse/stylus drag after pointer slop, touch long-press drag,
Ctrl/Alt + Up/Down keyboard moves, optional drag handles, insertion markers,
item movement animation, and edge auto-scroll.

```kotlin
var rows by remember { mutableStateOf(initialRows) }

NativeReorderableList(
    items = rows,
    key = { it.id },
    dragHandleOnly = true,
    isItemEnabled = { !it.disabled },
    isItemFixed = { it.fixed },
    onMove = { from, to ->
        rows = rows.toMutableList().apply {
            add(to, removeAt(from))
        }
    },
    onOrderChange = ::persistOrder,
) { row, dragHandle ->
    Row(verticalAlignment = Alignment.CenterVertically) {
        dragHandle()
        Text(row.label, Modifier.weight(1f))
    }
}
```

Keys must be unique and stable. Supplying `onMove` selects controlled mode: the
component reports the final indices and then renders the order in `items`, so
the callback must apply the move. Without `onMove`, it retains the reordered
list internally and reports snapshots through `onOrderChange`. A disabled item
cannot initiate pointer or keyboard movement but may exchange positions with a
regular item. A fixed item cannot move and no item may cross it.

`onDragStart`, `onDragMove`, `onDragCancel`, and `onDragEnd` receive
`NativeReorderEvent<T>` with the original/final indices and
`NativeReorderTrigger.Pointer` or `Keyboard`. Keyboard moves emit the same
start/move/end lifecycle synchronously. Pointer cancellation restores the order
from drag start. `edgeAutoScrollThreshold` controls the top/bottom edge zone;
pass a caller-owned `LazyListState` when the screen also needs scroll control.

#### Statistic

`NativeStatistic` presents one emphasized value, optionally with a label,
prefix, and suffix. It is a layout/typography component and does not format a
number itself. Combine it with `NativeNumberAnimation`, `NativeCountdown`, or
an application formatter when the value needs specialized formatting.

API: `NativeStatistic(modifier, label, value, tabularNums, labelContent,
prefix, suffix, content)`.

- `label: String? = null`: A non-null label, including an empty string, wins
  over `labelContent`. If both are null, no label area is emitted.
- `value: Any? = null`: Renders `value.toString()`. A non-null value wins over
  `content`; use `String` or a Kotlin numeric type in application code.
- `tabularNums: Boolean = false`: Enables the OpenType `tnum` feature for the
  value row, avoiding horizontal jitter in counters.
- `labelContent` and `content` are `@Composable BoxScope.() -> Unit` slots.
  `labelContent` is used only when `label == null`; `content` only when
  `value == null`.
- `prefix` and `suffix` are `@Composable RowScope.() -> Unit` slots and are
  vertically centered with the value. They are appropriate for an icon, unit,
  or a short status marker.
- `modifier` is applied to the outer column.

```kotlin
NativeStatistic(
    label = "Completion",
    value = 83.6,
    tabularNums = true,
    prefix = { Text("OK") },
    suffix = { Text("%") },
)

NativeStatistic(label = "Remaining") {
    NativeCountdown(duration = 5 * 60_000L)
}
```

**Platform and performance notes**

- The component is common Compose code on all three targets. `Row` follows the
  active `LayoutDirection`, so prefix/value/suffix order follows RTL layout.
- `tnum` depends on the selected font exposing tabular figures. It is a
  best-effort font feature, not a width measurement fallback.
- Theme with `NativeComponentThemeOverrides.statistic`; tokens control label,
  value, prefix/suffix colors, font sizes, weights, and spacing. There are no
  events or controller methods.

#### Time

`NativeTime` formats a single instant or a strict relative distance. It does
not update itself as wall-clock time changes. When `time` is null, the current
time is captured once when this composable enters composition, matching Naive's
composition/render-time default and avoiding recomposition-driven flicker.

API: `NativeTime(modifier, time, to, type, unix, format, timeZone, text,
localeTag, style)`.

- `time: Long? = null` is a millisecond epoch timestamp unless `unix = true`.
- `to: Long? = null` is the comparison target for `Relative`; it uses the same
  unit and default behavior as `time`.
- `type: NativeTimeType = Datetime` is `Date`, `Datetime`, or `Relative`.
  A nonblank `format` overrides the type and formats `time` directly.
- `unix: Boolean = false` treats `time` and `to` as seconds. Conversion is
  saturating, so an extreme timestamp cannot overflow into an unrelated date.
- `format: String? = null` accepts the portable subset
  `yyyy`, `yy`, `MMM`, `MM`, `M`, `dd`, `d`, `HH`, `H`, `hh`, `h`, `mm`, `m`,
  `ss`, `s`, and `a`. Single quotes introduce literal text and doubled quotes
  emit one quote. `HH/H` are 24-hour fields; `hh/h` are 12-hour fields.
- `timeZone: String? = null` accepts an IANA zone such as `UTC`,
  `Asia/Shanghai`, or `America/New_York`; null or an invalid ID uses the
  platform system zone.
- `localeTag: String? = null` controls month names, AM/PM, and relative copy;
  it defaults to `NativeTheme` locale.
- `text: Boolean = false` is a Naive DOM compatibility no-op because Compose
  has no `<time>` element. `style` and `modifier` control the emitted `Text`.

Use `formatNativeTime(time, to, type, unix, format, timeZone, now, localeTag,
dateFormat, dateTimeFormat)` outside composition or in unit tests. It returns
the same text without creating UI.

```kotlin
NativeTime(
    time = releaseMillis,
    type = NativeTimeType.Datetime,
    format = "yyyy-MM-dd hh:mm a",
    timeZone = "Asia/Shanghai",
    localeTag = "en-US",
)

val relative = formatNativeTime(
    time = order.createdAtMillis,
    to = clockMillis,
    type = NativeTimeType.Relative,
    localeTag = "zh-CN",
)
```

**Platform and performance notes**

- Desktop uses `java.time` and Android reads the requested zone through
  `Calendar`. Web/Wasm uses `Intl.DateTimeFormat.formatToParts`. All targets
  support the documented portable token subset and IANA zone behavior.
- Do not depend on arbitrary `date-fns` tokens from the Vue API: advanced
  week/era/localized tokens are not a cross-platform contract. Keep portable
  formats in shared UI code.
- Relative text is common code with strict year/month/day/hour/minute/second
  buckets. It deliberately does not start an interval. Recompose with a new
  explicit `to` when a live relative clock is required.
- Time has no dedicated visual tokens, events, or controller. It inherits the
  current `TextStyle` and `LocalContentColor`.

#### Countdown

`NativeCountdown` is a monotonic, pausable duration countdown. Unlike the
Naive documentation's non-reactive duration wording, Compose treats a changed
`duration` as a new countdown and resets to the new value.

API: `NativeCountdown(modifier, duration, active, precision, controller,
tabularNums, onFinish, render, content)`.

- `duration: Long = 0L` is milliseconds and is clamped to nonnegative.
- `active: Boolean = true` starts or resumes the timer. Setting it false pauses
  at the current elapsed time; setting it true resumes from that point.
- `precision: Int = 0` is clamped to `0..3`. The visible value rounds upward at
  the selected display unit, as Naive does: `0` whole seconds, `1` tenths,
  `2` hundredths, `3` milliseconds.
- `controller: NativeCountdownController = rememberNativeCountdownController()`
  exposes `reset()`. Create the controller with `remember...` at the caller
  and bind it to one current Countdown instance.
- `tabularNums: Boolean = true` enables `tnum` for default text.
- `onFinish: (() -> Unit)?` fires once per run after reaching zero; `reset()`
  permits it to fire again.
- `render: ((NativeCountdownTimeInfo) -> String)?` customizes the default text.
- `content: (@Composable (NativeCountdownTimeInfo) -> Unit)?` is the Compose
  slot alternative. When non-null it has priority over `render` and default
  text.

`NativeCountdownTimeInfo` contains `hours`, `minutes`, `seconds`,
`milliseconds`, and `totalMilliseconds`; `hours` is total hours, not modulo
days. Helpers `getNativeCountdownTimeInfo(distance)` and
`formatNativeCountdown(info, precision)` are available for a non-UI formatter.

```kotlin
val countdown = rememberNativeCountdownController()
var running by remember { mutableStateOf(true) }

NativeSpace(size = 12.dp, align = NativeSpaceAlign.Center) {
    NativeCountdown(
        duration = 90_000L,
        active = running,
        precision = 1,
        controller = countdown,
        content = { info ->
            Text("${info.minutes}:${info.seconds.toString().padStart(2, '0')}")
        },
        onFinish = { running = false },
    )
    NativeButton(text = "Reset", onClick = countdown::reset)
}
```

**Platform and performance notes**

- It uses `TimeSource.Monotonic` and coroutine delay scheduling in common code;
  it does not depend on Android wall-clock time, Desktop AWT timers, or browser
  DOM timers for elapsed duration math.
- Precision `0`, `1`, and `2` schedule to the next second, 100ms, and 10ms
  boundary. Precision `2` and `3` cap refreshes to about 30fps. Use precision
  `0` for lists, dashboards with many counters, and battery-sensitive Android
  screens.
- Controller installation is identity safe. Disposal of an old composable that
  shared the controller cannot clear a later active owner. A controller is
  nevertheless intentionally a single-instance command handle, not a broadcast
  controller.
- There are no dedicated Countdown color tokens. Compose it inside
  `NativeStatistic` when it needs label/prefix/suffix semantics.

#### Number Animation

`NativeNumberAnimation` tweens a `Double` from `from` to `to` with an ease-out
curve and formats every displayed frame. Use it for a small number of visible
metrics, not a scrolling table of hundreds of values.

API: `NativeNumberAnimation(modifier, from, to, active, duration, precision,
showSeparator, locale, controller, tabularNums, onFinish)`.

- `from: Double = 0.0` and `to: Double = 0.0` are the start and target.
- `active: Boolean = true` starts a new automatic animation when `from`, `to`,
  or `duration` changes. When false, prop changes do not create a new automatic
  run; `controller.play()` can still run the current values manually.
- `duration: Int = 2_000` is milliseconds and is clamped to nonnegative. Zero
  duration and equal endpoints complete synchronously in the animation effect.
- `precision: Int = 0` is clamped to `0..100` and uses the shared decimal
  HALF_UP formatter.
- `showSeparator: Boolean = false` adds locale grouping separators.
- `locale: String? = null` selects formatting symbols. Null uses system locale.
- `controller: NativeNumberAnimationController =
  rememberNativeNumberAnimationController()` exposes `play()`.
- `tabularNums: Boolean = true` requests fixed-width digits while values change.
- `onFinish: (() -> Unit)?` runs after a completed animation. `modifier` is
  applied to the output `Text`.

`formatNativeNumberAnimation(value, precision, showSeparator, locale)` exposes
the same plain-decimal, rounding, grouping, and decimal-separator rules without
animation.

```kotlin
val animation = rememberNativeNumberAnimationController()

NativeStatistic(label = "Processed", tabularNums = true) {
    NativeNumberAnimation(
        from = 0.0,
        to = report.processed.toDouble(),
        duration = 700,
        showSeparator = true,
        locale = "en-US",
        controller = animation,
        onFinish = { analytics.metricVisible("processed") },
    )
}

NativeButton(text = "Replay", onClick = animation::play)
```

**Platform and performance notes**

- Animation is frame-driven Compose common code on Desktop, Android, and
  Web/Wasm. Multiple `play()` calls while an instance is already animating are
  ignored, preventing concurrent frame loops.
- Controller ownership is identity safe across recomposition/disposal, but a
  controller intentionally targets only its latest composed animation. Create
  one controller per independently replayable number.
- Desktop and Android obtain decimal/group symbols from platform
  `DecimalFormatSymbols`; Web/Wasm uses `Intl.NumberFormat.formatToParts`.
  Explicit locales such as `en-US`, `de-DE`, and `ru-RU` are portable, although
  locale-data versions may choose different Unicode whitespace for grouping.
- Stable `from`, `to`, `duration`, and formatter inputs avoid restarting the
  animation. Avoid high precision, separators, and expensive parent
  recomposition for large grids of simultaneously animated values.
- Number Animation has no visual component tokens; use `NativeStatistic` and
  its theme tokens for surrounding metric typography.

#### Timeline

`NativeTimeline` is a display component for ordered events. It has no selected
state, event callbacks or controller. Interactions placed inside custom slots
belong to the caller.

Choose one construction style:

- `NativeTimeline(items = specs)` is the data-driven API. Prefer it when events
  come from state, a database or a network response. Build a stable list with
  `remember(events)` when the source has not changed.
- `NativeTimeline { item(...) }` is the DSL API. It mirrors Naive's
  Timeline/TimelineItem parent-child structure and is convenient for small,
  mostly static flows.
- Both overloads expose `modifier`, `horizontal`, `itemPlacement`, `size` and
  `iconSize` and produce the same layout.

Parent parameters:

- `NativeTimelineItemPlacement` has `Left` and `Right`.
- `NativeTimelineLineType` has `Default` and `Dashed`.
- `NativeTimelineItemType` has `Default`, `Success`, `Error`, `Warning` and
  `Info`.
- `NativeTimelineScope` is the DSL receiver; its `item(...)` parameters mirror
  `NativeTimelineItemSpec`.
- `horizontal=false` renders a full-width vertical timeline. `horizontal=true`
  keeps every item at its intrinsic width and lays them in a row; it does not
  shrink items to the viewport.
- `itemPlacement` is used only in vertical mode. `Left` and `Right` are physical
  positions, matching Naive CSS. They do not swap under RTL.
- `size` maps Naive's `medium` and `large` sizes. `NativeSize.Large` uses large
  tokens; `Tiny`, `Small` and `Medium` use medium tokens.
- `iconSize` overrides the size-specific marker dimension. Custom icon content
  should visually fit this box.

`NativeTimelineItemSpec` and `NativeTimelineScope.item(...)` accept:

- `title`, `content` and `time`. `time` is `Any?` for Compose convenience and is
  rendered with `toString()` when no footer slot is supplied.
- `type`: `Default`, `Success`, `Error`, `Warning` or `Info`. It selects the
  marker circle/icon tone.
- `color` overrides only the marker border or custom icon content color. The
  connector still uses the shared `lineColor` theme token.
- `lineType`: `Default` or `Dashed`. It controls the outgoing line from this
  item to the next item. The final item never draws a connector.
- `header`, `defaultContent`, `footer` and `icon` composable slots. `header`
  overrides `title`, `defaultContent` overrides `content`, `footer` overrides
  `time`, and `icon` replaces the default hollow circle.
- `key` is an optional stable unique identity. Supply it for dynamic lists that
  can insert, remove or reorder items, especially when a custom slot contains
  `remember` state. Without a key, composition identity remains positional.

Data-driven example:

```kotlin
data class AuditEvent(
    val id: String,
    val title: String,
    val detail: String,
    val time: String,
    val failed: Boolean,
)

@Composable
fun AuditTimeline(events: List<AuditEvent>) {
    val timelineItems = remember(events) {
        events.map { event ->
            NativeTimelineItemSpec(
                key = event.id,
                title = event.title,
                content = event.detail,
                time = event.time,
                type = if (event.failed) {
                    NativeTimelineItemType.Error
                } else {
                    NativeTimelineItemType.Success
                },
                lineType = NativeTimelineLineType.Default,
            )
        }
    }

    NativeTimeline(
        modifier = Modifier.fillMaxWidth(),
        items = timelineItems,
    )
}
```

DSL and custom-slot example:

```kotlin
NativeTimeline(size = NativeSize.Large) {
    item(
        key = "queued",
        title = "Queued",
        content = "Waiting for a runner",
        time = "09:30",
        type = NativeTimelineItemType.Info,
    )
    item(
        key = "running",
        lineType = NativeTimelineLineType.Dashed,
        type = NativeTimelineItemType.Warning,
        header = { Text("Running", fontWeight = FontWeight.SemiBold) },
        icon = { NativeSpin(size = 16.dp) },
        defaultContent = { Text("Build and tests are in progress") },
        footer = { NativeTag(type = NativeTagType.Warning) { Text("10:15") } },
    )
    item(
        key = "done",
        title = "Published",
        content = "Release is available",
        type = NativeTimelineItemType.Success,
    )
}
```

Horizontal layout:

```kotlin
NativeScrollbar(
    modifier = Modifier.height(160.dp),
    xScrollable = true,
    trigger = NativeScrollbarTrigger.None,
) {
    NativeTimeline(horizontal = true, items = timelineItems)
}
```

Layout, RTL and font scale:

- Vertical markers align to the center of the title's Naive-compatible `1.25`
  line height. The `TextUnit` is converted with current density/fontScale, so
  Android large-text settings do not leave the marker above the title.
- Vertical `Left`/`Right` use physical padding and alignment on Desktop,
  Android and Web, including RTL locales.
- Horizontal item order follows Compose layout direction. In RTL the marker is
  placed at the right/start side and the connector is drawn toward the next
  item on the left.
- Horizontal content should be wrapped in `NativeScrollbar(xScrollable=true)`
  or `horizontalScroll`. Clipping it with a fixed width loses later events.

Performance and ownership:

- Timeline composes every item and is not virtualized. The usual process,
  release or order timeline is small and fits this model.
- Use stable `NativeTimelineItemSpec` lists and unique `key` values for
  frequently refreshed data. For hundreds or thousands of historical events,
  paginate/group the data or build rows with `NativeVirtualList` instead of
  placing one enormous Timeline in a scroll container.
- The DSL is re-evaluated when its caller recomposes. Keep expensive data
  transformation outside the DSL.
- Nested timelines are supported by putting another `NativeTimeline` in
  `defaultContent`, but deep nesting increases composition and indentation.

Platform behavior is otherwise shared Compose drawing: there is no
pointer-only or Android-only interaction path. Custom clickable content uses
the semantics and input behavior of the components placed in the slot.

Theme with `NativeComponentThemeOverrides.timeline`. `NativeTimelineTokens`
covers per-status `NativeTimelineToneTokens`, title/content/meta colors and
fonts, line width/color/dash interval, marker sizes, title margins, item gaps
and horizontal spacing.

#### Calendar

`NativeCalendar` is a full month grid, not a date-picker popup. It renders the
month header plus 4, 5 or 6 calendar rows and has a Naive-compatible default
height of `720.dp`. The caller owns the selected date; the currently displayed
panel month is internal UI state.

State modes:

- Uncontrolled: omit `value` and `controlled`, and optionally provide
  `defaultValue`. Selecting a cell updates the component's internal value.
- Controlled non-null: pass a non-null `value`. This automatically enables
  controlled mode. Update `value` from `onUpdateValue`.
- Controlled empty: pass `controlled=true` with `value=null`. Without the
  explicit flag, `null` means uncontrolled, because Kotlin cannot distinguish
  an omitted nullable argument from a deliberately controlled null.
- `defaultValue` has first priority when choosing the initial displayed month.
  Otherwise the initial non-null `value` is used, then today. Later `value`
  changes update selection but do not force the user away from the panel month
  they are currently viewing.
- `onPanelChange(NativeCalendarPanelInfo)` fires for previous, next, Today and
  clicking an adjacent-month cell, but only when the panel month actually
  changes. `month` is `1..12`.
- `onUpdateValue(timestamp, NativeCalendarDateInfo)` fires after a selectable
  date is clicked. The timestamp is that date's start of day in `timeZone`;
  `info.month` is also `1..12`.

Date and timezone rules:

- `value`, `defaultValue`, `isDateDisabled` and `onUpdateValue` use epoch
  milliseconds.
- `timeZone` is an optional IANA id such as `"Asia/Shanghai"`. `null` uses the
  platform system timezone. Invalid ids also fall back to the system timezone.
- The same explicit IANA id produces the same calendar date and day boundary on
  Desktop, Android and Web. Use it when server-side business dates must not move
  because a device is in another zone.
- `isDateDisabled(timestamp)` is evaluated for every visible cell, including
  adjacent-month cells. Normalize any blocked-date set with the same timezone
  before comparing timestamps.
- Calendar timestamps respect local daylight-saving boundaries. Do not add a
  fixed `86_400_000` milliseconds to move between displayed dates; calculate
  business dates in the same zone instead.

Layout and cells:

- `NativeLocale.date.firstDayOfWeek` controls the first column. Month titles,
  weekday labels and the Today button also come from `NativeLocale.date`.
- The grid strips unused weeks like Naive: it contains 28, 35 or 42 cells.
- Adjacent-month cells remain clickable. Selecting one updates both selection
  and the displayed panel.
- `modifier` is applied outside the default `fillMaxWidth + 720.dp` layout. Use
  `Modifier.height(...)` or `heightIn(...)` to constrain a phone landscape or
  another short viewport. A custom height can also come from
  `NativeComponentThemeOverrides.calendar`.
- Keep custom cell content compact. Every visible cell composes it, so a month
  can create up to 42 copies.

Slots and scopes:

- `content` is the final parameter and therefore the trailing lambda/default
  slot: `NativeCalendar(...) { ... }`.
- `NativeCalendarCellScope` exposes `year`, `month`, `date`, `timestamp`,
  `inCurrentMonth`, `current`, `selected` and `disabled`.
- `header` must be passed by name. `NativeCalendarHeaderScope` exposes the
  displayed `year` and one-based `month`. Supplying it replaces only the title;
  previous, Today and next buttons remain.
- `NativeCalendarDateInfo(year, month, date)` is selection callback metadata.
  `NativeCalendarPanelInfo(year, month)` is panel callback metadata.

```kotlin
@Composable
fun BookingCalendar(
    selectedDay: Long?,
    disabledDays: Set<Long>,
    onSelectedDayChange: (Long) -> Unit,
) {
    NativeCalendar(
        modifier = Modifier.heightIn(min = 480.dp, max = 720.dp),
        value = selectedDay,
        controlled = true,
        timeZone = "Asia/Shanghai",
        isDateDisabled = { timestamp -> timestamp in disabledDays },
        onPanelChange = { panel ->
            println("Showing ${panel.year}-${panel.month}")
        },
        onUpdateValue = { timestamp, info ->
            onSelectedDayChange(timestamp)
            println("Selected ${info.year}-${info.month}-${info.date}")
        },
        header = {
            Text("Bookings · $year/${month.toString().padStart(2, '0')}")
        },
    ) {
        if (inCurrentMonth) {
            Text("$month/$date")
        }
    }
}
```

For a simple uncontrolled calendar:

```kotlin
NativeCalendar(defaultValue = initialDayStartMillis) {
    Text(date.toString())
}
```

Interaction and platform differences:

- Desktop and hover-capable Web animate `cellColorHover` on pointer hover.
- Android and touch Web skip hover observation and use the same background as
  pressed feedback. Disabled cells do not react.
- Desktop date conversion uses `java.time`; Android uses `Calendar`/`TimeZone`;
  Web uses `Intl.DateTimeFormat`. The public timestamp and IANA-zone contract is
  the same on all three targets.
- The default 720dp height intentionally follows Naive's 720px component. It is
  not an Android full-screen or system-bar calculation; constrain it in the
  caller when the available content area is shorter.
- Calendar has no panel controller or imperative methods. If external code must
  open a specific month later, recreate the logical Calendar state with a new
  `key(...)` and suitable `defaultValue`, or keep navigation user-driven through
  the built-in buttons.
- Theme with `NativeComponentThemeOverrides.calendar`; tokens cover text,
  border, radius, current date, hover/press, selected bar, height, padding and
  typography.

#### Heatmap

`NativeHeatmap` renders a calendar contribution grid. It is stateless: the
caller owns `data`, `loadingData`, `loading`, colors, label visibility and the
selected time range. The component owns only derived calendar cells and the
transient visibility state of each enabled `NativeTooltip`.

Main API:

- `data: List<NativeHeatmapDataItem>` is the normal data source.
  `NativeHeatmapDataItem(timestamp, value)` uses an epoch-millisecond timestamp.
  The timestamp is converted to a calendar date in `zoneId`.
- `loading` selects loading behavior. If `loadingData` is non-empty, it defines
  the cells shown while loading. If it is empty, the component renders a fixed
  7 by 53 skeleton grid. Loading cells do not open tooltips.
- `activeColors`, `colorTheme` and `minimumColor` control color levels.
  `minimumColor` and `activeColors` override their corresponding theme values;
  `activeColors` also takes priority over `colorTheme`. If neither is supplied,
  the `NativeHeatmapTokens` GitHub-style colors are used.
- `fillCalendarLeading` controls cells before the first input day in its week.
  `false` leaves them as invisible `null` placeholders; `true` fills them as
  zero-value days. Missing days inside the first-to-last data range become zero.
- `firstDayOfWeek` follows Naive UI, not Java: `0` is Monday and `6` is Sunday.
  Values outside `0..6` are clamped.
- `showWeekLabels`, `showMonthLabels` and `showColorIndicator` independently
  control the three label areas. `size` is `Small`, `Medium` or `Large`.
- `tooltip=false` avoids tooltip composition. With `tooltip=true`, configure
  `tooltipPlacement`, `tooltipDelayMillis` and `tooltipContent`.
- `xGap` and `yGap` override the size-specific gap tokens. Keep them
  non-negative. `textStyle` is merged into month, weekday and default indicator
  text, and defaults to `LocalTextStyle.current`.
- `zoneId` defaults to the system zone. Create an explicit cross-platform IANA
  zone with `nativeHeatmapZoneId("Asia/Shanghai")` when the same timestamp must
  land on the same date on every device.
- `modifier` affects the intrinsic-width outer column. A year is wider than a
  phone viewport, so put the Heatmap in `horizontalScroll` or an x-scrollable
  `NativeScrollbar`; do not force it into a narrow width.

Calendar and color semantics:

- Input is sorted by date. If multiple entries resolve to the same day in
  `zoneId`, the last item for that day wins.
- `value=null` reserves the calendar position without drawing a colored cell.
  Zero and negative values use the minimum color. Positive values are assigned
  with Naive's `ceil(value / maxValue * levelCount)` bucket rule.
- Prefer finite, non-negative values. Keep the list stable until data actually
  changes; normalization, sorting and matrix construction are remembered by
  `data`, week start, fill mode and zone.
- Work and cell count grow with the first-to-last date span. A one-year grid is
  about 371 cells and is the intended direct-rendering case. Split multi-year
  history or let the user switch years instead of rendering decades at once.
- Loading uses one shared animation and reads its fraction in the cell drawing
  phase. It does not recompose the full calendar matrix on every animation
  frame. `NativeHeatmapZoneId` also has value equality, so recreating the same
  IANA id does not invalidate the remembered matrix; still `remember` a fixed
  application zone as normal Compose practice.

Slots:

- `footer` renders at the bottom left.
- `indicator` replaces the entire right-side indicator and takes precedence
  over `showColorIndicator`.
- `indicatorLeadingText` and `indicatorTrailingText` replace only the default
  localized Less/More labels around the built-in color swatches.
- `tooltipContent(NativeHeatmapTooltipScope)` receives `timestamp`, `value` and
  `date`. Use `timestamp` for platform-independent domain logic. Calling
  `date.toString()` is safe for a simple ISO-like label.

```kotlin
@Composable
fun ActivityHeatmap(
    activity: List<NativeHeatmapDataItem>,
    loading: Boolean,
) {
    val zone = remember { nativeHeatmapZoneId("Asia/Shanghai") }
    val horizontalState = rememberScrollState()

    Box(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(horizontalState)
            .padding(bottom = 8.dp),
    ) {
        NativeHeatmap(
            data = activity,
            loadingData = activity,
            loading = loading,
            zoneId = zone,
            fillCalendarLeading = true,
            firstDayOfWeek = 0,
            colorTheme = NativeHeatmapColorTheme.Green,
            tooltip = true,
            tooltipPlacement = NativeTooltipPlacement.Top,
            tooltipContent = { cell ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(cell.date.toString())
                    Text("${cell.value ?: 0.0} contributions")
                }
            },
            footer = { Text("Last 12 months") },
        )
    }
}
```

Types and platform differences:

- `NativeHeatmapSize` has `Small`, `Medium`, `Large`.
- `NativeHeatmapColorTheme` has `Green`, `Blue`, `Orange`, `Purple`, `Red`.
- `NativeHeatmapDataItem(timestamp, value)` and
  `NativeHeatmapTooltipScope(timestamp, value, date)` are immutable models.
- `NativeHeatmapDate` and `NativeHeatmapZoneId` are expect/actual types.
  Common code must not assume JVM date methods.
- Desktop actuals use `java.time.LocalDate` and `java.time.ZoneId`. Desktop-only
  code may also call `nativeHeatmapZoneId(zoneId: java.time.ZoneId)`.
- Android uses `Calendar`/`TimeZone`; Web uses browser `Intl.DateTimeFormat`.
  An invalid IANA id falls back to the platform system zone, so validate ids at
  the application boundary when the selected zone is user input.
- Desktop and mouse-hover Web show cell tooltips on hover. Android and touch Web
  inherit `NativeTooltip`'s `Hover -> Click` capability fallback.
- Heatmap has no event callbacks, selected-cell state, controller or imperative
  methods. Add an explicit clickable overlay or a separate selected-date model
  in the caller if cells must perform actions.
- Theme through `NativeComponentThemeOverrides.heatmap`; it covers colors,
  loading colors, fonts, cell sizes, radii, gaps, labels and footer/indicator
  spacing.

#### Tree

- `NativeTree(data, modifier, blockLine, blockNode, showLine, ellipsis, animated, virtualScroll, keyboard, selectable, multiple, cancelable, checkable, cascade, draggable, defaultExpandAll, expandOnClick, expandOnDragenter, allowCheckingNotLoaded, showIrrelevantNodes, disabled, accordion, checkboxPlacement, checkStrategy, indent, pattern, expandedKeys, defaultExpandedKeys, checkedKeys, defaultCheckedKeys, indeterminateKeys, selectedKeys, defaultSelectedKeys, checkOnClick, checkOnClickByOption, allowDrop, filter, onLoad, controller, renderLabel, renderPrefix, renderSuffix, renderSwitcherIcon, spinProps, nodeProps, overrideDefaultNodeClickBehavior, onUpdateExpandedKeys, onUpdateCheckedKeys, onUpdateIndeterminateKeys, onUpdateSelectedKeys, onDragStart, onDragEnter, onDragLeave, onDragOver, onDragEnd, onDrop, watchProps, empty, style, interactions)`
- `NativeTreeOption(key, label, checkboxDisabled, disabled, isLeaf, children, prefix, suffix)`
  is the immutable node model. Keys must be unique. `nativeTreeOptionsFromMaps`
  converts map-backed data and accepts custom key, label, children, disabled,
  checkbox-disabled, and leaf field names.
- Selection APIs are `NativeTreeSelectMeta(option, action)` and
  `NativeTreeSelectAction(Select, Unselect)`. Checking APIs are
  `NativeTreeCheckMeta(option, action)` and
  `NativeTreeCheckAction(Check, Uncheck)`. Expansion APIs are
  `NativeTreeExpandMeta(option, action)` and
  `NativeTreeExpandAction(Expand, Collapse, Filter)`. Filtering currently
  expands matching ancestors as derived view state and does not emit a
  `Filter` update event; clearing `pattern` restores the preceding expansion
  state.
- `NativeTreeCheckStrategy(All, Parent, Child)` controls the keys emitted after
  cascade checking. `All` reports every fully checked node, `Parent` compacts
  a fully checked branch to its highest parent, and `Child` reports leaves.
  `NativeTreeCheckboxPlacement(Left, Right)` places the checkbox.
- `NativeTreeClickBehavior(ToggleSelect, ToggleExpand, ToggleCheck, Default, None)`
  is returned by `overrideDefaultNodeClickBehavior` for per-node click policy.
  `checkOnClickByOption` similarly overrides the global `checkOnClick` value.
- `NativeTreeWatchProp(DefaultCheckedKeys, DefaultSelectedKeys, DefaultExpandedKeys)`
  opts an uncontrolled state into following later default-value changes. A
  default value is otherwise initial state only. Prefer controlled keys when
  application data can be replaced, reloaded, or reconciled with a backend.
- `NativeTreeSpinProps(strokeWidth, color, scale)` configures the async-loading
  switcher. `NativeTreeRenderState(option, checked, selected)` is supplied to
  `renderLabel`, `renderPrefix`, and `renderSuffix`.
- `NativeTreeNodeProps(modifier, onClick, onDoubleClick, onSecondaryClick)`
  adds row behavior. `onSecondaryClick` receives an `Offset` in root
  coordinates, which is useful for a context menu. Per-option `prefix` and
  `suffix` are used when the corresponding batch render slot is absent.
- v4 public anatomy is `NativeTreePart(Root, Node, Switcher, Checkbox, Prefix,
  Label, Suffix, DropIndicator, Empty)`. `NativeTreeStyle` assigns a
  `NativeTreePartStyle` to those parts; `NativeTreeInteractions` assigns
  `NativeTreePartInteractions` resolvers. Repeated parts receive
  `NativeTreePartScope(part, nodeKey, level)`.
- `NativeTreePartState` contains common enabled/disabled/loading/hovered/
  pressed/focused/selected/expanded state plus `checked`, `indeterminate`,
  `highlighted`, `pending`, `isLeaf`, `checkboxDisabled`, `dragging`, and
  `dropPosition`. The checkbox part is disabled by either node disablement or
  `checkboxDisabled`; other node parts remain active when only the checkbox is
  disabled.
- Primary node, switcher and checkbox operations run in this order: built-in
  selection/check/expand, the compatible `NativeTreeNodeProps` callback when
  applicable, the hit part, then the Tree root. `consume()` only stops the last
  part-to-root step. Switcher and checkbox clicks never also run node click.
  Drag movement cancels the pending semantic gesture, so drag release does not
  dispatch an accidental click.
- Desktop and pointer Web map `onContextClick` to secondary release; Android
  and touch Web use the independent `onLongPress`. Existing
  `nodeProps.onSecondaryClick` remains compatible and runs before v4 part/root
  context handlers. Registering a v4 context callback does not change the
  browser menu policy unless `contextMenuBehavior = SuppressDefault` is set.
- Drag data uses `NativeTreeDropEvent(option, dragOption, dropPosition)` and
  `NativeDropPosition(Before, Inside, After)`. `allowDrop` receives
  `NativeDropInfo<NativeTreeOption>` twice: `NativeDropPhase.Drag` while
  hovering and `NativeDropPhase.Drop` before the final callback.
- `rememberNativeTreeController()` creates a `NativeTreeController`. Its
  methods are `focus`, `blur`, `scrollTo(key)`, `scrollToIndex(index)`,
  `scrollToTop(top)`, `scrollTo(NativeTreeScrollPosition.Top/Bottom)`,
  `getCheckedData`, and `getIndeterminateData`. Snapshot methods return
  `NativeTreeDataSnapshot(keys, options)`. `NativeTreeScrollRequest` is the
  public request model used internally by the controller dispatch.

State ownership follows the standard controlled/uncontrolled Compose pattern:

- Supplying `expandedKeys`, `checkedKeys`, or `selectedKeys` makes that domain
  controlled. Update the same state from `onUpdateExpandedKeys`,
  `onUpdateCheckedKeys`, or `onUpdateSelectedKeys`; the component does not
  mutate a controlled list for the caller.
- `defaultExpandedKeys`, `defaultCheckedKeys`, and `defaultSelectedKeys` seed
  local state only. Add the matching `NativeTreeWatchProp` when a changing
  default should replace that local state. Setting `defaultExpandAll` to true
  refreshes all expanded keys while expansion remains uncontrolled; include
  `DefaultExpandedKeys` when later false/default transitions must also sync.
- With `cascade = true`, checked descendants derive fully checked and
  indeterminate ancestors. Leave `indeterminateKeys = null` for this derived
  state, or supply it to control the half-checked set independently. Disabled
  nodes and checkbox-disabled nodes do not participate in cascade targets.
- With `cascade = false`, nodes are checked independently. In `Child` strategy,
  non-leaf checkboxes are not interactive. `allowCheckingNotLoaded = true`
  lets an unloaded async branch act as a cascade target, so backend and client
  cascade rules must agree.

For async branches, use `children = null` together with `isLeaf = false`.
`onLoad` must update the application-owned `data`; returning `false` keeps the
node collapsed, while `true` or `null` expands it after loading. The loading
spinner is shown until the suspend callback completes. An empty children list
is loaded data and does not trigger `onLoad`.

Filtering is enabled by a nonblank `pattern`. The default matcher is a
case-insensitive label substring check; `filter` can replace it. Matching
ancestors are expanded automatically. `showIrrelevantNodes = false` removes
unrelated branches, while `true` keeps the complete visible tree and only
highlights matches.

Keyboard handling is enabled by default. After the Tree has focus, Up and Down
move the pending row while skipping disabled nodes, Right expands a branch or
moves to its first visible child, Left collapses a branch or moves to its
parent, and Enter/Space runs the node's normal click action. In virtual mode,
the pending row is scrolled only when it is partially or completely outside
the viewport. Controller scroll commands are independent and do not change the
pending keyboard row.

`virtualScroll = true` requires a bounded height such as `Modifier.height` or a
bounded parent. Without one, Tree deliberately falls back to the nonvirtual
column and controller scroll requests are ignored. Virtual expansion motion
composes only about one viewport of descendant rows, matching Naive UI's
large-tree strategy; the full node set replaces that temporary motion window
when animation completes. The shared lazy scrollbar appears during active
scrolling on Android and touch Web, on hover with a fine pointer, and while its
thumb is dragged.

Tree controller scrolling is virtual-only and animated. Indices are clamped.
A missing key, a key hidden under a collapsed branch or filter, and an empty
tree are no-ops. Despite its compatibility name, `scrollToTop(top)` accepts an
absolute vertical distance in physical `Int` pixels, not `Dp` and not a row
index. `NativeTreeScrollPosition` addresses the top or bottom edge.

```kotlin
private fun replaceTreeChildren(
    nodes: List<NativeTreeOption>,
    parentKey: Any,
    children: List<NativeTreeOption>,
): List<NativeTreeOption> = nodes.map { node ->
    when {
        node.key == parentKey -> node.copy(children = children)
        node.children != null -> node.copy(
            children = replaceTreeChildren(node.children, parentKey, children),
        )
        else -> node
    }
}

@Composable
fun ControlledProjectTree(
    initialData: List<NativeTreeOption>,
    loadChildren: suspend (Any) -> List<NativeTreeOption>,
    onOpenContextMenu: (NativeTreeOption, Offset) -> Unit,
) {
    var data by remember(initialData) { mutableStateOf(initialData) }
    var expandedKeys by remember { mutableStateOf<List<Any>>(listOf("src")) }
    var checkedKeys by remember { mutableStateOf<List<Any>>(emptyList()) }
    var indeterminateKeys by remember { mutableStateOf<List<Any>>(emptyList()) }
    var selectedKeys by remember { mutableStateOf<List<Any>>(emptyList()) }
    val controller = rememberNativeTreeController()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeSpace {
            NativeButton(
                text = "README",
                onClick = { controller.scrollTo("README.md") },
            )
            NativeButton(
                text = "Bottom",
                onClick = { controller.scrollTo(NativeTreeScrollPosition.Bottom) },
            )
        }

        NativeTree(
            data = data,
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp),
            controller = controller,
            blockLine = true,
            virtualScroll = true,
            checkable = true,
            cascade = true,
            checkStrategy = NativeTreeCheckStrategy.Child,
            expandedKeys = expandedKeys,
            checkedKeys = checkedKeys,
            indeterminateKeys = indeterminateKeys,
            selectedKeys = selectedKeys,
            onUpdateExpandedKeys = { keys, _, _ -> expandedKeys = keys },
            onUpdateCheckedKeys = { keys, _, _ -> checkedKeys = keys },
            onUpdateIndeterminateKeys = { keys, _ -> indeterminateKeys = keys },
            onUpdateSelectedKeys = { keys, _, _ -> selectedKeys = keys },
            onLoad = { option ->
                val children = loadChildren(option.key)
                data = replaceTreeChildren(data, option.key, children)
                true
            },
            nodeProps = { option ->
                NativeTreeNodeProps(
                    onSecondaryClick = { rootOffset ->
                        onOpenContextMenu(option, rootOffset)
                    },
                )
            },
            style = NativeTreeStyle(
                node = NativeTreePartStyle { state ->
                    Modifier.background(
                        if (state.selected) Color(0x2214B8A6) else Color.Transparent,
                        RoundedCornerShape(4.dp),
                    )
                },
            ),
            interactions = NativeTreeInteractions(
                node = NativeTreePartInteractions { part ->
                    NativeInteractions(
                        onContextClick = {
                            println("context ${'$'}{part.nodeKey} level=${'$'}{part.level}")
                        },
                    )
                },
            ),
        )
    }
}
```

Desktop and mouse-capable Web expose hover feedback, a clickable pointer, and
secondary-click context coordinates. Android and touch-only Web use tap and
touch drag without relying on hover; secondary-click needs an attached mouse
or similar pointer, and keyboard navigation needs a hardware keyboard/focus.
Drag/drop is a Compose in-component gesture on all targets, not browser HTML5
drag events and not cross-window or operating-system file drag/drop.

#### Log

- `NativeLog(modifier, log, lines, loading, trim, language, rows, fontSize, lineHeight, offsetTop, offsetBottom, highlighter, hljs, spinProps, controller, onReachTop, onReachBottom, onRequireMore, onScroll)`
- `log: String?` and `lines: List<String>` are caller-owned, stateless inputs.
  A nonempty `log` takes precedence and is split on newline; `null` or an empty
  string falls back to `lines`. `trim = true` trims each line independently,
  so blank rows and line boundaries remain intact.
- `rows` is clamped to at least 1, `fontSize` to at least 1 sp, and `lineHeight`
  to at least `0.1`. Viewport height is calculated from the actual sp-to-pixel
  conversion, so Android large-text accessibility settings and Desktop/Web
  font scale enlarge both the text and the requested row viewport together.
- With `language = null`, the complete plain log is rendered through one
  `NativeCode`/`Text` composition instead of one composable per line. This is
  the preferred path for long operational logs. It still lays out the retained
  text as one scroll document; for extremely large or unbounded streams, cap
  retained history or use `NativeVirtualList` with a line renderer.
- A nonnull `language` preserves Naive UI's per-line highlighting semantics.
  Highlighter precedence is `highlighter`, then the `hljs` compatibility alias,
  then `NativeConfig.codeHighlighter`, then NativeCode's lightweight built-in
  profiles. `hljs` is a `NativeCodeHighlighter`, not a JavaScript highlight.js
  object. Per-line highlighting creates more compositions and runs the
  highlighter for each changed line, so keep custom regex/token work bounded.
- `NativeLogSpinProps(stroke, strokeWidth, scale, radius)` customizes the
  localized loading pill shown in the top-right corner.
- `rememberNativeLogController()` creates the required `NativeLogController`.
  Call `scrollTo(NativeLogScrollOptions)`, `scrollTo(top, silent)`, or
  `scrollTo(NativeLogScrollPosition, silent)`. `NativeLogScrollPosition` is
  `Top` or `Bottom`; an absolute `top` is a physical `Int` pixel offset and is
  clamped to the current range.
- Controller requests wait until the next Compose frame before reading the
  maximum scroll range. This makes `Bottom` reliable immediately after log
  content changes. Consecutive requests are last-command-wins. `silent = true`
  suppresses `onScroll`, reach callbacks, and require-more callbacks caused by
  that imperative movement.
- `onScroll(top, maxValue)` fires when the actual scroll position changes and
  reports physical pixels. Use `maxValue - top` to decide whether a streaming
  viewer should keep following the tail.
- `onReachTop` and `onReachBottom` fire when a movement enters the configured
  `offsetTop` or `offsetBottom` threshold. `onRequireMore(position)` fires at
  those thresholds and when a wheel continues toward an already reached exact
  boundary; boundary wheel requests are throttled to 300 ms. Guard network or
  disk loading with caller-owned in-flight state because repeated user input
  can request more again.

```kotlin
@Composable
fun StreamingBuildLog(
    lines: List<String>,
    loadingOlder: Boolean,
    onLoadOlder: () -> Unit,
) {
    val controller = rememberNativeLogController()
    var followTail by remember { mutableStateOf(true) }

    LaunchedEffect(lines.size, followTail) {
        if (followTail) {
            controller.scrollTo(NativeLogScrollPosition.Bottom, silent = true)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeButton(
            text = if (followTail) "Following latest" else "Follow latest",
            disabled = followTail,
            onClick = {
                followTail = true
                controller.scrollTo(NativeLogScrollPosition.Bottom, silent = true)
            },
        )

        NativeLog(
            lines = lines,
            loading = loadingOlder,
            trim = false,
            rows = 18,
            controller = controller,
            offsetTop = 24,
            onScroll = { top, maxValue ->
                followTail = maxValue - top <= 24
            },
            onRequireMore = { from ->
                if (from == NativeLogScrollPosition.Top && !loadingOlder) {
                    onLoadOlder()
                }
            },
        )
    }
}
```

Desktop, Android, and Web/Wasm share the same Compose text, controller, and
boundary logic. Desktop and mouse-capable Web also reveal the scrollbar on
hover. Android and touch Web reveal it while the log is actively scrolling;
thumb dragging keeps it visible on every target. Wheel-only boundary requests
require a wheel or trackpad, while touch scrolling still invokes the normal
reach and require-more callbacks when the position reaches a threshold. Log
does not expose DOM nodes, HTML scroll events, CSS classes, or a JavaScript
highlight.js instance.

#### Infinite Scroll

- `NativeInfiniteScroll(modifier, state, distance, trigger, scrollbarSize, yPlacement, contentPadding, inverted, onLoad, hasMore, xScrollable, xPlacement, content)`
- `NativeInfiniteScrollTrigger(scrollState, distance, onLoad, hasMore)`
- `NativeInfiniteScrollTrigger(lazyListState, distance, onLoad, hasMore)`
- Use the wrapper when Infinite Scroll should own its vertical scroll viewport.
  Give it a bounded height and put ordinary Compose content in `content`. It
  uses `NativeScrollbarState`, so the same state can call suspend `scrollTo`,
  `scrollBy`, `scrollToTop`, or `scrollToBottom` methods.
- Use a `NativeInfiniteScrollTrigger` overload when a `verticalScroll` or
  `LazyColumn`/`NativeLazyScrollbar` already owns scrolling. A trigger renders
  no container and only observes the supplied state; do not wrap an existing
  Lazy list in another `NativeInfiniteScroll`.
- Wrapper and `ScrollState` distance values are `Dp`, converted with the current
  density and clamped to at least zero. The `LazyListState` overload uses an
  `Int` count of items remaining after the last visible item. These units are
  intentionally different.
- Items, loading UI, error UI, page cursors, and `hasMore` are caller-owned.
  Infinite Scroll keeps only an internal in-flight gate. It swallows ordinary
  `onLoad` exceptions like Naive UI, so catch errors inside the callback when
  the application must expose retry state. Cancellation still propagates when
  the component leaves composition.
- The wrapper and both standalone triggers require an observed real or
  imperative scroll before the first load. They do not auto-load merely because
  initial content is shorter than the viewport. This matches Naive's
  scroll/wheel-driven behavior and prevents an accidental initial request loop.
- Trigger effects only submit load requests. The actual suspend `onLoad` runs
  in a separate gate, so inserting a loading item, changing total item count,
  or updating `ScrollState.maxValue` during loading does not cancel the active
  callback. Further requests are ignored until it completes.
- With the wrapper, `hasMore = true` and a nonnull `onLoad` keep leftover
  downward input inside the inner viewport at the bottom. This includes mouse
  wheels, trackpads, and Compose touch nested scroll. It also lets a touch-only
  Android viewport whose content is shorter than one screen request more data.
  Set `hasMore = false` promptly when exhausted; only then does bottom input
  pass naturally to an outer document scroller.
- Standalone triggers do not own pointer or nested-scroll propagation. They
  only react to state changes, so choose the wrapper when inner/outer boundary
  ownership is part of the interaction contract.

```kotlin
data class Page<T>(
    val items: List<T>,
    val hasMore: Boolean,
)

@Composable
fun PagedCards(loadPage: suspend () -> Page<String>) {
    var items by remember { mutableStateOf(emptyList<String>()) }
    var loading by remember { mutableStateOf(false) }
    var hasMore by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    NativeInfiniteScroll(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp),
        distance = 24.dp,
        hasMore = hasMore,
        onLoad = {
            if (!loading && hasMore) {
                loading = true
                error = null
                try {
                    val page = loadPage()
                    items = items + page.items
                    hasMore = page.hasMore
                } catch (cause: CancellationException) {
                    throw cause
                } catch (cause: Exception) {
                    error = cause.message ?: "Load failed"
                } finally {
                    loading = false
                }
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { item -> NativeCard { Text(item) } }
            if (loading) NativeSpin(modifier = Modifier.align(Alignment.CenterHorizontally))
            error?.let { message -> NativeAlert(text = message, type = NativeAlertType.Error) }
        }
    }
}
```

For large collections, keep the viewport lazy and attach only the trigger:

```kotlin
@Composable
fun VirtualPagedFeed(
    items: List<FeedItem>,
    loading: Boolean,
    hasMore: Boolean,
    loadNextPage: suspend () -> Unit,
) {
    val listState = rememberLazyListState()

    Box {
        NativeLazyScrollbar(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp),
            estimatedItemSize = 56.dp,
            itemContentType = { "feed-row" },
        ) {
            items(
                count = items.size + if (loading) 1 else 0,
                key = { index -> if (index < items.size) items[index].id else "loading" },
                contentType = { index -> if (index < items.size) "feed-row" else "loading" },
            ) { index ->
                if (index < items.size) FeedRow(items[index]) else NativeSpin()
            }
        }

        NativeInfiniteScrollTrigger(
            lazyListState = listState,
            distance = 3,
            hasMore = hasMore,
            onLoad = {
                if (!loading && hasMore) loadNextPage()
            },
        )
    }
}
```

Desktop, Android, and Web/Wasm share the load gate and threshold logic. The
wrapper's scrollbar follows the shared visibility rule: pointer hover on
Desktop/mouse Web, active scrolling on touch platforms, and persistent
visibility while dragging the thumb. Wheel-at-boundary checks are specific to
wheel/trackpad input; Android and touch Web reach the same load path through
scroll position changes and nested scroll. There are no DOM IntersectionObserver,
HTML event, CSS class, or arbitrary `scrollbarProps` objects in common code.

### Feedback And Overlays

Drawer and Modal map Naive UI `boxShadow3` to cached three-layer Skia blur on
Desktop and Web/Wasm. Popover, Tooltip, Popconfirm, Popselect, and Dropdown use
the lighter `boxShadow2` mapping through the shared Popover layer. Android uses
platform elevation as an approximation and passes the theme shadow token to
both ambient and spot shadow colors. Modal reserves a `56.dp` shadow inset and
Popover reserves `42.dp`; Drawer is edge-attached and intentionally keeps a
`0.dp` inset.

#### Tooltip

Use `NativeTooltip` for a short, non-interactive explanation. For a panel with
actions, scrolling, a header, or a footer, use `NativePopover` instead.

API: `NativeTooltip(modifier, disabled, show, defaultShow, trigger, placement,
arrow, maxWidth, delayMillis, durationMillis, keepAliveOnHover, flip, animated,
x, y, controller, onShowChange, onClickOutside, style, interactions, tooltip,
content)`. The string
overload is `NativeTooltip(text, ...)`; the lambda overload accepts `tooltip`
for the panel and `content` for the trigger.

- `show: Boolean?` is controlled when non-null. Otherwise `defaultShow`
  initializes local visibility once. In controlled mode, always write
  `onShowChange` back to the owner.
- `trigger` is `Hover`, `Click`, `Focus`, or `Manual`; `placement` has the
  twelve top/right/bottom/left start, center, and end positions. `Click` closes
  on an outside click. `Hover`, `Focus`, and `Manual` call `onClickOutside`
  without changing visibility. `Manual` renders no automatic trigger handler.
- `arrow`, `maxWidth`, `delayMillis`, `durationMillis`, and
  `keepAliveOnHover` control panel geometry and hover timing. `flip` controls
  viewport direction changes; `animated = false` removes the transition. `x`
  and `y` together use window-relative physical pixels for a manual position.
  Negative timing values are treated as zero. `disabled` prevents interaction
  and hides the panel.
- `controller: NativePopoverController?` shares Popover's `setShow` and
  `syncPosition` methods. It belongs to one current Tooltip, and `setShow`
  only changes uncontrolled internal visibility. Use controlled `show` for
  business state.

```kotlin
@Composable
fun FieldLabel() {
    var visible by remember { mutableStateOf(false) }

    NativeTooltip(
        show = visible,
        trigger = NativeTooltipTrigger.Focus,
        placement = NativeTooltipPlacement.Top,
        onShowChange = { visible = it },
        tooltip = { NativeText("Used only for invoice exports.") },
    ) {
        NativeButton(text = "Export") {}
    }
}
```

`Hover` is the Naive-compatible default on Desktop and mouse-capable Web. On
Android or touch-only Web, requested `Hover` becomes `Click`, so the same
Tooltip remains reachable by tap. Explicit `Click`, `Focus`, and `Manual` stay
unchanged. Avoid a Tooltip for essential information on touch-only workflows:
the user must still discover the trigger.

#### Popover

Use `NativePopover` for interactive or structured floating content. It has a
string shortcut and a full overload:

- `NativePopover(text, modifier, disabled, show, defaultShow, trigger,
  placement, showArrow, raw, overlap, arrowPointToCenter, delayMillis,
  durationMillis, keepAliveOnHover, flip, animated, width, widthMode, minWidth,
  maxWidth, maxHeight, contentPadding, headerPadding, footerPadding, scrollable,
  x, y, controller, onUpdateShow, onClickOutside, style, interactions, content)`
- `NativePopover(modifier, ..., style, interactions, header, footer, popover, content)`

`show` makes visibility controlled; otherwise `defaultShow` initializes local
state once. `onUpdateShow` is the event path for controlled callers. The
`content` lambda is the trigger, `popover` is the body, and optional `header`
and `footer` receive normal panel padding and separators.

`NativePopoverTrigger` is `Hover`, `Click`, `Focus`, or `Manual`.
`NativePopoverPlacement` contains the twelve placements; `NativePopoverWidthMode`
is `Content` or `Trigger`. `width` wins over `widthMode`; `minWidth`,
`maxWidth`, and `maxHeight` constrain the panel. `scrollable = true` wraps a
long body in the native scrollbar and uses a default maximum height when one is
not supplied. `raw = true` removes NativeUI panel background, typography,
padding, and shape. `overlap = true` covers the trigger, hides the arrow, and
intentionally disables flip. `x` and `y` together create a manually positioned
popup in window-relative physical pixels, normally with `trigger = Manual`.

`rememberNativePopoverController()` exposes `setShow(Boolean)` and
`syncPosition()`. A controller belongs to one active Popover, Popconfirm, or
Popselect. `setShow` intentionally changes only uncontrolled internal state and
does not invoke `onUpdateShow`, matching Naive's instance method. A controlled
owner must update its own `show` value. `syncPosition` is useful after the body
changes size outside normal composition.

```kotlin
@Composable
fun AccountActions() {
    var showActions by remember { mutableStateOf(false) }
    val controller = rememberNativePopoverController()

    NativePopover(
        show = showActions,
        trigger = NativePopoverTrigger.Click,
        placement = NativePopoverPlacement.BottomEnd,
        widthMode = NativePopoverWidthMode.Trigger,
        controller = controller,
        onUpdateShow = { showActions = it },
        header = { NativeText("Account") },
        popover = {
            NativeButton(text = "Refresh") {
                showActions = false
            }
        },
    ) {
        NativeButton(text = "Actions") {}
    }
}
```

Popover shares Tooltip's Hover-to-Click fallback on Android and touch-only Web.
The panel uses the shared `boxShadow2` mapping: cached Skia shadows on Desktop
and Web/Wasm, and themed platform elevation on Android. Compose has no DOM
teleport, CSS class, arbitrary style object, or browser `clientX/clientY`
equivalent; use `Modifier`, typed `Dp` arguments, and window pixel coordinates.

#### Dropdown

`NativeDropdown(options, modifier, disabled, trigger, placement, size, value,
show, onShowChange, animated, keyboard, inverted, arrow, x, y, xOffset,
yOffset, maxHeight, menuWidth, minMenuWidth, maxMenuWidth, scrollable,
optionTextSizeOverride, optionIconSizeOverride, renderIcon, renderLabel,
renderOption, nodeProps, menuProps, style, interactions, controller, dismissOnClickOutside,
onClickOutside, onSelect, content)` is an action menu, not a value input.

The `options` tree consists of `NativeDropdownNode` variants:
`NativeDropdownOption` for an action (with optional `children`),
`NativeDropdownGroupOption`, `NativeDropdownDividerOption`, and
`NativeDropdownRenderOption`. Give every actionable option a stable `key`.
`NativeDropdownNodeProps` adds per-option modifier/press/click/secondary-click
behavior; `NativeDropdownMenuProps` configures an individual menu level;
`NativeDropdownRenderScope` lets `renderOption` wrap the default node.

- `show` is controlled when non-null; omit it for local state and handle
  `onShowChange` when the caller owns visibility. `value` marks the active key
  path; it does not replace `onSelect` as the action event.
- `trigger` is `Hover`, `Click`, or `Manual`; `placement` has the same twelve
  placements as Popover. `size` is `Small`, `Medium`, `Large`, or `Huge`.
  `keyboard = false` disables Popup focus, Escape, and keyboard menu handling.
- `x` and `y` are window-relative physical pixels for a manual menu. `xOffset`
  and `yOffset` are typed `Dp` offsets for anchored menus. `menuWidth`,
  `minMenuWidth`, `maxMenuWidth`, `maxHeight`, and `scrollable` constrain large
  menus. `arrow`, `animated`, `inverted`, and option text/icon overrides are
  presentation controls.
- `onSelect(key, option)` fires before the menu closes. `dismissOnClickOutside`
  controls outside dismissal; `onClickOutside` observes it.

`rememberNativeDropdownController()` provides `open()`, `close()`, and
`toggle()`. It always targets the latest active Dropdown; stale composition
cleanup cannot detach a newer owner. `open` and `toggle` are no-ops while
disabled, while `close` remains available for cleanup.

```kotlin
@Composable
fun FileMenu() {
    var visible by remember { mutableStateOf(false) }
    val controller = rememberNativeDropdownController()
    val options = remember {
        listOf(
            NativeDropdownOption(key = "rename", label = "Rename"),
            NativeDropdownDividerOption(key = "divider"),
            NativeDropdownOption(key = "delete", label = "Delete"),
        )
    }

    NativeDropdown(
        options = options,
        show = visible,
        trigger = NativeDropdownTrigger.Click,
        controller = controller,
        onShowChange = { visible = it },
        onSelect = { key, _ ->
            when (key) {
                "rename" -> renameFile()
                "delete" -> deleteFile()
            }
        },
    ) {
        NativeButton(text = "File") {}
    }
}
```

On Android and touch-only Web, requested `Hover` becomes `Click`; nested
Dropdown nodes also open on click there. Use an explicit action column rather
than a desktop-style context menu for primary touch workflows. For large trees,
prefer a bounded, scrollable menu and stable option lists so option measurement
and nested hover state are not recreated every recomposition.

#### Popconfirm

`NativePopconfirm(text, modifier, disabled, show, defaultShow, trigger,
placement, positiveText, negativeText, showIcon, positiveButtonProps,
negativeButtonProps, showArrow, overlap, arrowPointToCenter, delayMillis,
durationMillis, keepAliveOnHover, flip, animated, width, widthMode, minWidth,
maxWidth, maxHeight, contentPadding, scrollable, x, y, controller,
onUpdateShow, onClickOutside, onPositiveClick, onNegativeClick,
onPositiveClickAsync, onNegativeClickAsync, icon, action, style, interactions,
content)` is a
Popover with positive and negative actions. The slot overload replaces the
string body with `popconfirm`; `content` is still the trigger.

Visibility, trigger, placement, timing, geometry, manual coordinates, and
`NativePopoverController` follow Popover exactly. `positiveText` and
`negativeText` are nullable: `null` hides that default button, while an empty
string requests the localized default label. `NativePopconfirmButtonProps`
maps common Button fields (`type`, `tone`, `level`, state, border, and weight).
Supply `action` to replace the complete action row, or `icon` to replace the
warning icon.

Both synchronous callbacks return `Any?`; only the literal `false` prevents
closing. `onPositiveClickAsync` and `onNegativeClickAsync` are the suspend
equivalents and take precedence over the corresponding synchronous callback.
This lets a caller keep the panel open after a rejected operation without
inventing a separate loading protocol.

```kotlin
@Composable
fun DeleteProject(id: String) {
    var showConfirm by remember { mutableStateOf(false) }

    NativePopconfirm(
        text = "Delete this project?",
        show = showConfirm,
        trigger = NativePopoverTrigger.Click,
        onUpdateShow = { showConfirm = it },
        onPositiveClickAsync = {
            val deleted = deleteProject(id)
            if (!deleted) false else Unit
        },
    ) {
        NativeButton(text = "Delete", type = NativeButtonType.Error) {}
    }
}
```

Use Click for destructive actions on every platform. Hover remains available on
Desktop and mouse Web but is converted to Click on Android and touch-only Web.
Do not use browser Promise, DOM style, `to`, or z-index props; suspend callbacks,
typed `Modifier`, and the Popup layer are the Compose equivalents.

#### Popselect

`NativePopselect(options, value, onValueChange, modifier, values,
onValuesChange, multiple, cancelable, disabled, show, defaultShow, trigger,
placement, size, scrollable, virtualScroll, showCheckmark, delayMillis,
durationMillis, keepAliveOnHover, flip, animated, controller, onUpdateShow,
onClickOutside, onValueChangeWithOption, onValuesChangeWithOptions,
renderLabel, nodeProps, header, action, empty, style, interactions, content)` combines a Popover
with a small Select menu. `NativeTypedPopselect<T>` has the same options and
events but accepts `NativeTypedSelectEntry<T>` and returns typed values.

Use `NativeSelectEntry` (`NativeSelectOption` or `NativeSelectGroupOption`) for
the ordinary string API. `value`/`onValueChange` own single selection;
`values`/`onValuesChange` own multiple selection. There is no default selection:
the caller owns selection state. In single mode, `cancelable = true` clears a
reselected option and keeps the panel open. The `WithOption` callbacks carry
the resolved option objects alongside the values.

`scrollable`, `virtualScroll`, `size`, `showCheckmark`, `renderLabel`, and
`nodeProps` configure the menu. `header`, `action`, and `empty` are panel
sections. Visibility and the shared `NativePopoverController` retain Popover
semantics; a controller `setShow` affects only uncontrolled visibility, while
the application controls a non-null `show` through `onUpdateShow`.

```kotlin
@Composable
fun AssigneePicker() {
    var assignee by remember { mutableStateOf<String?>(null) }
    val options = remember {
        listOf(
            NativeSelectOption(label = "Ada", value = "ada"),
            NativeSelectOption(label = "Lin", value = "lin"),
        )
    }

    NativePopselect(
        options = options,
        value = assignee,
        onValueChange = { assignee = it },
        trigger = NativePopoverTrigger.Click,
        placement = NativePopoverPlacement.BottomStart,
    ) {
        NativeButton(text = assignee ?: "Assign") {}
    }
}
```

Use stable, unique typed values for `NativeTypedPopselect<T>`; NativeUI maps
them to internal string keys to share the cross-platform menu engine. Hover
falls back to Click on Android and touch-only Web. For a large option set, use
`virtualScroll = true`, bound the visible menu, and keep `options` stable; a
custom label renderer may require additional content measurement.

#### Modal

- `rememberNativeModalPointerState()`
- `NativeModalPointerTracker(modifier, state, content)`
- `rememberNativeModalState()`
- `NativeModalProvider(modifier, state, content)`
- `NativeModalHost(state)`
- `NativeModal(show, modifier, modalId, preset, mountTarget, displayDirective, showMask, maskClosable, closeOnEsc, transformOrigin, width, position, autoFocus, trapFocus, blockScroll, zIndex, closable, draggable, dragBounds, title, text, positiveText, negativeText, dialogType, showIcon, cardSize, bordered, segmented, contentScrollable, contentHeight, onUpdateShow, onAfterEnter, onBeforeLeave, onAfterLeave, onClose, onPositiveClick, onNegativeClick, onMaskClick, onEsc, style, interactions, header, headerExtra, footer, action, body)`
- Host models: `NativeModalOptions`, `NativeModalItem`,
  `NativeModalReactive`, `NativeModalHostState`, `NativeModalPosition`,
  `NativeModalStyle`, `NativeModalInteractions`.
- Enums: `NativeModalPreset(None, Card, Dialog, Confirm)`,
  `NativeModalMountTarget(Window, Parent)`,
  `NativeModalDisplayDirective(If, Show)`,
  `NativeModalTransformOrigin(Mouse, Center)`,
  `NativeModalDragBounds(Window, None)`.
- The outer Modal layer owns the `boxShadow3` mapping and its reserved shadow
  inset; Card and Dialog presets keep their own inner border/theme behavior.
- Draggable headers use a move cursor on Desktop/Web and the Android system
  all-scroll cursor when an external pointer is present. Touch drag is the same
  on all targets.
- Popup content owns an independent Inspector root. A Card/Dialog preset is
  still one `NativeModal` inspection component, not an additional Card/Dialog
  component tree.

#### Dialog

- `NativeDialog(show, modifier, mode, mountTarget, type, title, content, positiveText, negativeText, confirmText, cancelText, closable, closeOnEsc, closeOnClickOutside, maskClosable, loading, bordered, showIcon, iconPlacement, onPositiveClick, onNegativeClick, onClose, onMaskClick, onEsc, onConfirm, onCancel, onDismissRequest, style, interactions, header, icon, close, action, body)`
- `NativeDialogCard(modifier, type, title, content, positiveText, negativeText, confirmText, cancelText, closable, closeFocusable, loading, bordered, elevated, showIcon, iconPlacement, headerModifier, onPositiveClick, onNegativeClick, onClose, style, interactions, mode, visible, header, icon, close, action, body)`
- Enums: `NativeDialogType(Default, Info, Success, Warning, Error)`,
  `NativeDialogMode(InWindow, ComposeNative, ScreenCentered)`,
  `NativeDialogMountTarget(Window, Parent)`,
  `NativeDialogIconPlacement(Left, Top)`.
- Models: `NativeDialogStyle`, `NativeDialogInteractions`.

#### Drawer

- `NativeDrawer(show, modifier, placement, width, height, defaultWidth, defaultHeight, minWidth, maxWidth, minHeight, maxHeight, resizable, maskClosable, showMask, displayDirective, nativeScrollbar, mount, closeOnEsc, autoFocus, trapFocus, blockScroll, zIndex, style, interactions, onUpdateShow, onUpdateWidth, onUpdateHeight, onMaskClick, onEsc, onAfterEnter, onAfterLeave, content)`
- `NativeDrawerContent(modifier, title, closable, nativeScrollbar, header, footer, content)`
- Enums: `NativeDrawerPlacement(Top, Right, Bottom, Left)`,
  `NativeDrawerMask(Visible, Transparent, Hidden)`,
  `NativeDrawerDisplayDirective(If, Show)`,
  `NativeDrawerMount(Window, Parent)`.
- Models: `NativeDrawerStyle`, `NativeDrawerInteractions`.
- Drawer uses the `boxShadow3` platform mapping but stays edge-attached, so it
  does not add the Modal-style shadow inset.
- A resizable Drawer uses horizontal or vertical resize cursors on Desktop,
  Web, and Android pointer devices. Touch-only Android still resizes by dragging
  the inner-edge trigger.

#### Message

- `NativeMessage(content, modifier, title, type, closable, durationMillis, visible, showIcon, keepAliveOnHover, timestampText, multiline, maxLines, style, interactions, inspectionKey, icon, spinProps, renderContent, renderMessage, placement, animateVisibility, onClose, onRequestClose, onLeave, onAfterLeave)`
- `NativeMessageViewport(messages, onDismiss, modifier, width, maxVisible, placement, edgePadding, defaultDurationMillis, popupLayer)`
- Manual host state: `remember { NativeMessageHostState() }`.
- Models: `NativeMessageOptions`, `NativeMessageItem`,
  `NativeMessageSpinProps`, `NativeMessageRenderProps`, `NativeMessageStyle`,
  `NativeMessageInteractions`.
- Enums: `NativeMessageType(Default, Info, Success, Warning, Error, Loading)`,
  `NativeMessagePlacement(Top, TopLeft, TopRight, Bottom, BottomLeft, BottomRight)`.
- Host items use their allocated id as stable Inspector and interaction
  identity. Message text is never added to Inspector properties.

#### Notification

- `rememberNativeNotificationHostState()`
- `NativeNotification(item, modifier, visible, placement, animateVisibility, onClose, onAfterEnter, onAfterLeave, style, interactions)`
- `NativeNotificationViewport(items, onDismiss, modifier, width, max, scrollable, placement, edgePadding, maxHeight)`
- Models: `NativeNotificationItem`, `NativeNotificationReactive`,
  `NativeNotificationHostState`, `NativeNotificationStyle`,
  `NativeNotificationInteractions`.
- Enums: `NativeNotificationType(Default, Info, Success, Warning, Error, Loading)`,
  `NativeNotificationPlacement(Top, TopLeft, TopRight, Bottom, BottomLeft, BottomRight)`.
- Host ids remain stable through updates and leave animation. Notification text
  is never added to Inspector properties.

#### System Notification

- `NativeSystemNotificationManager.permission()`
- `NativeSystemNotificationManager.requestPermission()`
- `NativeSystemNotificationManager.notify(title, content, type)`
- Enums: `NativeSystemNotificationType(None, Info, Warning, Error)`,
  `NativeSystemNotificationPermission(Unsupported, Default, Granted, Denied)`.
- Desktop supports Windows, macOS and Linux. Linux tries `notify-send` before
  AWT `TrayIcon`; macOS tries `osascript` before AWT; Windows uses AWT. The
  call returns `false` when no backend is available. Web/Wasm uses the browser
  Notification API and `notify` returns `false` unless permission is already
  `Granted`; browser permission requires HTTPS or `localhost`, and
  `requestPermission()` must run from a user gesture. Treat `Denied` and
  `Unsupported` as expected outcomes before sending.
  Android returns `Unsupported` until the app host calls
  `NativeAndroidSystemNotificationBridge(context, channelId, channelName,
  channelDescription, smallIconResId)`.
- Android hosts using target SDK 33+ must declare
  `android.permission.POST_NOTIFICATIONS`. `requestPermission()` can trigger
  the runtime permission prompt and suspends until the system reports
  `Granted` or `Denied`. During an unanswered first prompt, `permission()`
  continues to report `Default`.

```kotlin
@Composable
fun NotificationAction() {
    val scope = rememberCoroutineScope()

    NativeButton(
        text = "Notify",
        onClick = {
            // This click is a valid browser permission gesture on Web/Wasm.
            scope.launch {
                val permission = NativeSystemNotificationManager.requestPermission()
                if (permission == NativeSystemNotificationPermission.Granted) {
                    NativeSystemNotificationManager.notify(
                        title = "Build complete",
                        content = "The release is ready for review.",
                    )
                }
            }
        },
    )
}
```

Install the Android bridge and external-URI provider with the complete
`ComponentActivity` template in [Android Host And Bridges](#android-host-and-bridges).

#### Discrete API

- `rememberNativeDiscreteApi(includes)`
- `NativeDiscreteHost(api, modifier, config, messagePlacement, notificationPlacement, loadingBarModifier, loadingBarStyle, content)`
- API object fields: `message`, `notification`, `dialog`, `loadingBar`,
  `modal`.
- Enum: `NativeDiscreteApiType(Message, Dialog, Notification, LoadingBar, Modal)`.

#### Loading Bar

- `rememberNativeLoadingBarState()`
- `NativeLoadingBarProvider(modifier, state, containerModifier, loadingBarModifier, loadingBarStyle, interactions, content)`
- State methods include `start`, `update`, `finish`, `error`.
- Models: `NativeLoadingBarStyle`, `NativeLoadingBarInteractions`,
  `NativeLoadingBarState`.
- Enum: `NativeLoadingBarStatus(Idle, Starting, Finishing, Error)`.

#### Loading, Spin, Skeleton, Progress

- `NativeLoadingSpinner(modifier, size, color, strokeWidth, sweepAngle, durationMillis, scale, trackAlpha)`
- `NativeSpin(modifier, spinning, show, description, size, color, stroke, delayMillis, rotateIcon, strokeWidth, radius, scale, style, interactions, icon, descriptionContent, contentModifier, content)`
- `NativeSkeleton(modifier, text, round, circle, height, width, size, repeat, animated, sharp)`
- `NativeProgress(percentage, percentages, modifier, type, status, processing, showIndicator, indicatorPlacement, indicatorTextColor, unit, color, colors, gradient, gradients, railColor, railColors, height, borderRadius, fillBorderRadius, borderShape, fillShape, strokeWidth, viewBoxWidth, offsetDegree, gapDegree, gapOffsetDegree, circleGap, indicator)`
- Models: `NativeSpinStyle`, `NativeSpinInteractions`,
  `NativeProgressGradient`.
- Enums: `NativeProgressType(Line, Circle, MultipleCircle, Dashboard)`,
  `NativeProgressStatus(Default, Success, Error, Warning, Info)`,
  `NativeProgressIndicatorPlacement(Outside, Inside)`.

Use `NativeSpin` as a controlled overlay around content, `NativeSkeleton` for
unknown layout, and `NativeProgress` only for a known percentage.

```kotlin
NativeSpin(spinning = loading, description = "Loading account") {
    NativeSkeleton(text = true, repeat = 3)
}

NativeProgress(
    percentage = uploadPercent,
    status = if (uploadFailed) NativeProgressStatus.Error else NativeProgressStatus.Default,
)
```

#### Collapse And Collapse Transition

- `NativeCollapse(items, modifier, expandedNames, defaultExpandedNames, accordion, arrowPlacement, displayDirective, triggerAreas, arrow, header, headerExtra, onItemHeaderClick, onUpdateExpandedNames)`
- `NativeCollapse(modifier, expandedNames, defaultExpandedNames, accordion, arrowPlacement, displayDirective, triggerAreas, arrow, header, headerExtra, onItemHeaderClick, onUpdateExpandedNames, content)`
- `NativeCollapseTransition(show, collapsed, modifier, appear, durationMillis, keepMounted, content)`
- Models: `NativeCollapseItem`, `NativeCollapseHeaderClickInfo`,
  `NativeCollapseItemScope`, `NativeCollapseScope`.
- Enums: `NativeCollapseArrowPlacement(Left, Right)`,
  `NativeCollapseDisplayDirective(If, Show)`,
  `NativeCollapseTriggerArea(Main, Extra, Arrow)`.

Use `expandedNames` with `onUpdateExpandedNames` for business-controlled
sections. `NativeCollapseTransition` is the lower-level animation when there
is no collapse header or item model.

```kotlin
var expandedSections by remember { mutableStateOf(listOf<Any>("advanced")) }
NativeCollapse(
    expandedNames = expandedSections,
    onUpdateExpandedNames = { expandedSections = it },
) {
    item(name = "advanced", title = "Advanced options") { AdvancedOptions() }
}

NativeCollapseTransition(show = showDetails, keepMounted = true) {
    DetailPanel()
}
```

#### Carousel

`NativeCarousel` presents a bounded sequence of visual or interactive slides.
It is not a lazy pager: all slides are composed, while placement, alpha and
layer transforms decide which content is visible.

Choose one construction style:

- `NativeCarousel(content = slides)` accepts `List<NativeCarouselSlide>` and is
  the preferred data-driven API for records coming from application state.
- `NativeCarousel { item(...) }` uses `NativeCarouselDslScope` and is concise
  for a small static or locally assembled sequence.
- Both overloads expose the same parameters and slots. Do not nest the DSL in
  an extra list builder; transform expensive data before entering composition.

State ownership:

- `defaultIndex` seeds the internal index once. Later changes to a default
  value are not a state update mechanism.
- `currentIndex=null` selects uncontrolled mode. User input, autoplay and the
  controller update internal state.
- A non-null `currentIndex` selects controlled mode. Every
  `onUpdateCurrentIndex(next, previous)` must be written back by the caller;
  otherwise the visible page remains unchanged and later requests can repeat.
- Avoid switching between controlled and uncontrolled mode after composition.
- Empty content resolves the current index to `0` and does not call the update
  callback.

The complete parent API is:

- `modifier`: outer clipped viewport. Give Carousel a bounded width and height;
  an unbounded main axis cannot calculate slide geometry.
- `defaultIndex`, `currentIndex`, `onUpdateCurrentIndex`: state contract above.
- `showArrow`, `showDots`: built-in navigation visibility. Custom `arrow` or
  `dots` slots replace the corresponding built-in renderer.
- `dotType`: `NativeCarouselDotType.Dot` or `Line`.
- `dotPlacement`: `NativeCarouselDotPlacement.Top`, `Bottom`, `Left` or
  `Right`. Start/end placement follows Compose layout direction.
- `slidesPerView`: finite `Float?`. `1f` is the normal one-page layout;
  fractional values are supported; finite values below `1f` are treated as
  `1f`; `null` means automatic per-item main-axis sizing.
- `spaceBetween`: gap between adjacent slides.
- `centeredSlides`: centers the active item in the viewport. It is commonly
  paired with automatic item fractions and `loop=false`.
- `direction`: `NativeCarouselDirection.Horizontal` or `Vertical`.
- `autoplay`, `intervalMillis`: autoplay configuration. Autoplay pauses while
  a hover-capable pointer is inside the viewport and while a drag is active. It
  also stops scheduling no-op ticks at the end of a non-looping sequence. The
  effective delay is at least `16ms` and at least
  `transitionDurationMillis`, preventing overlapping transitions or a zero
  interval busy loop.
- `loop`: continuous wrapping is effective only for `Slide`,
  `slidesPerView == 1f`, `centeredSlides=false` and at least two pages. This
  matches Naive's duplicated-slide restriction. Fade, Card, Custom,
  multi-slide and centered layouts behave as non-looping even when `loop=true`.
- `effect`: `NativeCarouselEffect.Slide`, `Fade`, `Card` or `Custom`. `Slide`
  moves the track; `Fade` cross-fades the active slide; `Card` renders
  prev/current/next layers; `Custom` is a Compose approximation that fades and
  scales while item content can react to `NativeCarouselItemScope`.
- `transitionDurationMillis`: non-negative transition duration. Naive CSS
  `transition-style` maps to this value and the component easing. Vue
  `transition-props` has no direct Compose equivalent.
- `trigger`: `NativeCarouselTrigger.Click` or `Hover` for built-in dots. Hover
  resolves to Click on Android and touch-only Web so dots remain operable.
- `touchable`: enables Touch, Stylus and Eraser drag. It defaults to `true` and
  is the normal Android/touch-Web path.
- `draggable`: independently enables Mouse drag. Keep it `false` when desktop
  mouse selection or nested mouse interactions should win.
- `mousewheel`: consumes wheel input inside the Carousel and changes one page
  after a platform-adjusted threshold/cooldown. Do not enable it inside a
  scroll-heavy surface unless taking the wheel is intentional.
- `keyboard`: lets focused built-in dots navigate. Matching Naive, horizontal
  uses Left/PageDown for previous and Right/PageUp for next; vertical uses
  Down/PageDown for previous and Up/PageUp for next. Cross-axis arrows are not
  consumed. Enter and Space select the focused dot regardless of this flag.
- `prevSlideScale`, `nextSlideScale`: adjacent scale values for `Card`. They are
  the Compose replacement for Naive's prev/next slide CSS style hooks.
- `controller`: `NativeCarouselController`, normally created with
  `rememberNativeCarouselController()`.
- `arrow`: `@Composable BoxScope.(NativeCarouselState) -> Unit`.
- `dots`: `@Composable BoxScope.(NativeCarouselState) -> Unit`.

Slide models and scopes:

- `NativeCarouselSlide(key, widthFraction, heightFraction, content)` is the
  data-list model. `key` is required and is used as Compose slot identity.
- `NativeCarouselDslScope.item(key, widthFraction, heightFraction, content)`
  creates the same model. The default key is positional and is suitable only
  for static lists. Dynamic insertion/reorder requires a stable unique key to
  preserve `remember` state inside slide content.
- `widthFraction` is the automatic-size fraction for horizontal layout;
  `heightFraction` is used for vertical layout. Missing, non-finite or
  non-positive fractions fall back to `1f`.
- Slide content receives `NativeCarouselItemScope(index, isPrev, isNext,
  isActive)`. Use it to vary semantics or visuals. Do not use `isActive` as a
  reason to launch uncancelled work; key effects to the active state.
- `NativeCarouselState(total, currentIndex, canPrev, canNext, ...)` is passed to
  the `arrow` and `dots` slots. Its `to`, `prev` and `next` methods follow the
  same rules as the controller.

Controller behavior:

- `NativeCarouselController.getCurrentIndex()` returns the merged visible
  index, or `0` while the controller is detached.
- `to(index)` clamps to `0..total-1`, matching Naive `CarouselInst.to`. A loop
  does not turn `to(-1)` into the last page.
- `prev()` and `next()` wrap only when the effective one-slide Slide loop is
  active. Otherwise they are no-ops at their disabled boundary.
- The controller is an action surface, not state ownership. In controlled mode
  callbacks still must update `currentIndex`.

Controlled data-driven example:

```kotlin
data class ReleaseSlide(
    val id: String,
    val title: String,
    val summary: String,
)

@Composable
fun ReleaseCarousel(records: List<ReleaseSlide>) {
    val controller = rememberNativeCarouselController()
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    val slides = remember(records) {
        records.map { record ->
            NativeCarouselSlide(key = record.id) { itemScope ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(record.title, style = MaterialTheme.typography.titleLarge)
                    Text(record.summary)
                    if (itemScope.isActive) {
                        NativeTag(type = NativeTagType.Success) { Text("Current") }
                    }
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NativeButton(text = "Previous", onClick = controller::prev)
            NativeButton(text = "Next", onClick = controller::next)
            NativeButton(text = "First", onClick = { controller.to(0) })
        }
        NativeCarousel(
            modifier = Modifier.fillMaxWidth().height(240.dp),
            currentIndex = currentIndex,
            onUpdateCurrentIndex = { next, _ -> currentIndex = next },
            controller = controller,
            loop = false,
            showArrow = true,
            content = slides,
        )
    }
}
```

Automatic-size DSL with touch and optional mouse drag:

```kotlin
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(220.dp),
    slidesPerView = null,
    spaceBetween = 16.dp,
    loop = false,
    touchable = true,
    draggable = true,
) {
    products.forEach { product ->
        item(
            key = product.id,
            widthFraction = 0.72f,
        ) {
            ProductPreview(product, modifier = Modifier.fillMaxSize())
        }
    }
}
```

Custom navigation slots:

```kotlin
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    showArrow = true,
    arrow = { state ->
        Row(
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NativeButton(text = "Previous", enabled = state.canPrev, onClick = state::prev)
            NativeButton(text = "Next", enabled = state.canNext, onClick = state::next)
        }
    },
    dots = { state ->
        Text(
            text = "${state.currentIndex + 1} / ${state.total}",
            modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp),
        )
    },
) {
    slides.forEach { slide -> item(key = slide.id) { SlideContent(slide) } }
}
```

Gesture, RTL and platform behavior:

- Drag starts only after main-axis touch slop. If the perpendicular axis wins,
  Carousel leaves the gesture unconsumed so a vertical document can continue
  scrolling around a horizontal Carousel and vice versa.
- Multi-slide and automatic-size drag uses actual slide translates to settle
  on the nearest valid page; it is not limited to one item per gesture.
- Horizontal placement uses logical start/end coordinates. RTL reverses the
  physical drag delta and built-in horizontal arrow glyphs so content follows
  the pointer while index semantics remain stable.
- Desktop normally uses Mouse hover, wheel, keyboard and optional
  `draggable=true`. Android normally uses `touchable=true`; hover dots fall back
  to Click. Web detects hover capability at runtime, so touch-only Web follows
  Android while mouse-capable Web follows Desktop.
- Built-in dots and arrows expose localized accessibility descriptions;
  selected dots use selected semantics. Custom slots own their own semantics.

Performance:

- Transition index is read during layout and per-slide alpha/scale/card offset
  is read in `graphicsLayer`. Animation frames invalidate layout/layers instead
  of recomposing the full slide subtree.
- Pointer dragging still updates layout at input frequency, as required for
  direct manipulation. Keep slide content stable and avoid rebuilding bitmaps
  or network loaders from the drag offset.
- Carousel composes every slide, including hidden Fade/Card/Custom slides. For
  dozens of heavy pages, reduce the dataset, page it outside Carousel or defer
  expensive resources inside each keyed slide. Carousel is not a replacement
  for `NativeVirtualList`.
- The DSL is re-evaluated when the caller recomposes. Use stable keys and move
  sorting/filtering/mapping outside the DSL when it is expensive.

Theme with `NativeComponentThemeOverrides.carousel`. `NativeCarouselTokens`
covers dot colors/sizes, active line-dot width, arrow color/background/hover,
arrow size/icon size and border radius. Slide content backgrounds, shapes and
typography belong to the caller.

#### Float Button

- `NativeFloatButton(modifier, width, height, left, right, top, bottom, shape, position, type, menuTrigger, showMenu, onUpdateShowMenu, onClick, description, descriptionContent, menu, content)`
- `NativeFloatButtonGroup(modifier, left, right, top, bottom, shape, position, content)`
- Models: `NativeFloatButtonPlacement`.
- Enums: `NativeFloatButtonShape(Circle, Square)`,
  `NativeFloatButtonType(Default, Primary)`,
  `NativeFloatButtonPosition(Relative, Absolute, Fixed)`,
  `NativeFloatButtonMenuTrigger(Hover, Click)`.

#### Marquee

- `NativeMarquee(text, modifier, autoFill, speed)`
- `NativeMarquee(modifier, autoFill, speed, content)`

### Utility Components

- `NativeElement(modifier, tag, content)`: lightweight element wrapper. `tag` is
  semantic metadata, not a DOM node.
- `NativeGlobalStyle(modifier, content)`: app-level style/content wrapper.
- `NativeSurface(modifier, padded, content)` and `NativeSection(title, subtitle, modifier, content)`: small NativeUI-styled surface helpers.

### Optional Resource Modules

#### nativexicons

- `NativeXIconRef(pack, name, resourcePath)` with `key = "$pack:$name"`.
- `NativeXIcons.all`, `NativeXIcons.packs`, `NativeXIcons[key]`.
- `rememberNativeXIconPainter(resourcePath, tint)`.
- `NativeXIcon(icon, modifier, size, tint, contentDescription)`.
- Desktop normally resolves packaged classpath resources directly. Android and
  Web/Wasm resolve the same registry from a generated common manifest and load
  SVG bytes from a stored zip bundle. Painters are async on Android/Web, so a
  composable should tolerate `null` until the first load completes.

```kotlin
@Composable
fun SearchIcon() {
    val icon = NativeXIcons["ionicons5:Search"]
    if (icon == null) {
        Text("Search")
    } else {
        NativeXIcon(
            icon = icon,
            size = 20.dp,
            contentDescription = "Search",
        )
    }
}
```

`NativeXIconsBootstrap.ensureInstalled()` is a `desktopMain`-only suspend
cache-extraction optimization for very large desktop bundles. It is optional:
normal Desktop classpath lookup works without it. Call it once during Desktop
application startup only when persistent extraction and progress reporting are
useful.

```kotlin
import kotlinx.coroutines.runBlocking

// desktopMain only. Invoke this before application { ... } when a cache is wanted.
fun prepareDesktopIconCache() = runBlocking {
    NativeXIconsBootstrap.ensureInstalled(appName = "My App")
}
```

#### nativetwemoji

- `NativeTwemojiRef(pack, name, resourcePath)` with `key = "$pack:$name"`.
- `NativeTwemoji.all`, `NativeTwemoji.packs`, `NativeTwemoji[key]`.
- `NativeTwemoji.codepoint(codepoint)`.
- `NativeTwemoji.resultStatus(code)` for `403`, `404`, `418`, `500`.
- `rememberNativeTwemojiPainter(resourcePath)`.
- `NativeTwemojiImage(twemoji, modifier, size, contentDescription)`.
- Desktop normally resolves packaged classpath resources directly. Android and
  Web/Wasm resolve the same registry from a generated common manifest and load
  SVG bytes from a stored zip bundle. Painters are async on Android/Web, so a
  composable should tolerate `null` until the first load completes.

```kotlin
@Composable
fun MissingIllustration() {
    val twemoji = NativeTwemoji.resultStatus(404)
    if (twemoji == null) {
        Text("Not found")
    } else {
        NativeTwemojiImage(
            twemoji = twemoji,
            size = 64.dp,
            contentDescription = "Not found",
        )
    }
}
```

`NativeTwemojiBootstrap.ensureInstalled()` is the corresponding optional
`desktopMain` suspend cache-extraction optimization. Desktop classpath lookup
works without it; call it once during startup only when the cache is desirable.
`NativeResult` has its own NativeUI result illustrations and does not require
the `nativetwemoji` artifact.

```kotlin
import kotlinx.coroutines.runBlocking

// desktopMain only. Invoke this before application { ... } when a cache is wanted.
fun prepareDesktopTwemojiCache() = runBlocking {
    NativeTwemojiBootstrap.ensureInstalled(appName = "My App")
}
```

## Complete API Recipes

The earlier sections describe the primary APIs in detail. This section closes
the remaining public Compose entry points with focused, copyable recipes. A
recipe can use application state such as `selectedTab`, `files`, or `router`
that a real screen owns; it deliberately does not hide ownership behind a
component-local mutable value.

### Layout, Lists, And Scrolling

`NativeSurface` and `NativeSection` are small framed surfaces, appropriate for
an individual tool or repeated item rather than a whole application page.
`NativeElement` and `NativeGlobalStyle` are Compose metadata/content wrappers:
their `tag` values do not create DOM nodes or CSS selectors on any target.

```kotlin
NativeGlobalStyle {
    NativeSection(
        title = "Account",
        subtitle = "Common layout helpers",
        modifier = Modifier.fillMaxWidth(),
    ) {
        NativeElement(tag = "account-summary") {
            NativeSurface(padded = true) {
                Text("Visible account content")
            }
        }
    }
}
```

`NativeFlex` delegates its flow, reverse, RTL, cross-axis alignment and gap
behavior to `NativeSpace`. Use `NativeFlexSize.Small`, `Medium`, `Large`,
`NativeFlexSize.Number(12.dp)`, or `NativeFlexSize.Pair(horizontal, vertical)`
instead of inventing a CSS gap string.

```kotlin
NativeFlex(
    justify = "space-between",
    align = "center",
    size = NativeFlexSize.Pair(horizontal = 12.dp, vertical = 8.dp),
    wrap = true,
) {
    NativeButton(text = "Cancel", onClick = ::dismiss)
    NativeButton(text = "Save", tone = NativeButtonTone.Primary, onClick = ::save)
}
```

`NativeGridItemScope.overflow` is a read-only signal for the item currently
hidden by `collapsed`, `collapsedRows`, or a responsive grid result. It is a
layout signal, not a reason to delete business state.

```kotlin
NativeGrid(
    cols = 12,
    xGap = 12.dp,
    yGap = 12.dp,
    colsResponsive = NativeResponsiveInt(xs = 1, m = 6, l = 12),
    itemResponsive = true,
) {
    NativeGridItem(span = 6, spanResponsive = NativeResponsiveInt(xs = 1, m = 3)) {
        Text(if (overflow) "Deferred field" else "Visible field")
    }
    NativeGridItem(span = 6) { NativeButton(text = "Submit", onClick = ::submit) }
}
```

`NativeList` supports either a stable data model or a DSL. `NativeListScope`
is the DSL receiver and its `item(key, onClick, prefix, suffix, content)` call
is where each row gets stable Compose identity. Use a stable domain id for
dynamic lists.

```kotlin
NativeList(
    bordered = true,
    hoverable = true,
    clickable = true,
    header = { Text("Recent activity") },
    footer = { Text("End of activity") },
) {
    events.forEach { event ->
        item(key = event.id, onClick = { openEvent(event.id) }) {
            Text(event.title)
            Text(event.time, color = NativeThemeDefaults.palette.textMuted)
        }
    }
}
```

Use `NativeScrollbar` when the component owns a normal `ScrollState`. For
lazy lists, use `NativeLazyVerticalScrollbar` alongside the same
`LazyListState`; it is a visual scrollbar and does not replace `LazyColumn`.
The `NativeScrollStateVerticalScrollbar` and
`NativeScrollStateHorizontalScrollbar` helpers attach a rail to a state you
already render with `verticalScroll` or `horizontalScroll`.

```kotlin
val ownedScrollbar = rememberNativeScrollbarState()
val rows = rememberLazyListState()

// NativeScrollbar owns the scroll modifiers for its content and its rails.
Box(Modifier.height(240.dp)) {
    NativeScrollbar(state = ownedScrollbar) { LongReport() }
}

// Use the rail helpers only when another composable already owns the states.
val vertical = rememberScrollState()
val horizontal = rememberScrollState()
Box(Modifier.height(240.dp)) {
    Column(
        Modifier
            .verticalScroll(vertical)
            .horizontalScroll(horizontal),
    ) { WideLongReport() }
    NativeScrollStateVerticalScrollbar(state = vertical)
    NativeScrollStateHorizontalScrollbar(state = horizontal)
}

Box(Modifier.height(240.dp)) {
    LazyColumn(state = rows) { items(feed, key = { it.id }) { FeedRow(it) } }
    NativeLazyVerticalScrollbar(state = rows)
}
```

`NativeLayoutState` stores keyed collapsed and scroll values for Layout parts.
`NativeLayoutScrollController` is an imperative action surface: its `scrollTo`
argument is a non-negative physical pixel offset, while `scrollToTop` and
`scrollToBottom` target the current bound scroll range. Give each independently
remembered Layout part a distinct `stateKey`.

```kotlin
val layoutState = rememberNativeLayoutState()
val contentScroller = rememberNativeLayoutScrollController()

NativeLayout(state = layoutState, hasSider = true) {
    NativeLayoutHeader(height = 56.dp, bordered = true) { AppToolbar() }
    NativeLayoutSider(
        state = layoutState,
        stateKey = "main-nav",
        scrollable = true,
        showTrigger = NativeLayoutSiderTrigger.Bar,
    ) { AppNavigation() }
    NativeLayoutContent(
        state = layoutState,
        stateKey = "article",
        scrollable = true,
        controller = contentScroller,
    ) { ArticleBody() }
    NativeLayoutFooter(bordered = true) { Text("Copyright") }
}

NativeButton(text = "Top", onClick = contentScroller::scrollToTop)
```

`NativeAffix` and `NativeBackTop` need the exact `ScrollState` or
`LazyListState` used by the surrounding scroll container. Compose has no
reliable DOM ancestor lookup. `Fixed` uses a window-level popup approximation;
choose `Absolute` when the item must remain inside the scroll viewport.

```kotlin
val scrollState = rememberScrollState()
val scrollbarState = rememberNativeScrollbarState(verticalScrollState = scrollState)
Box(Modifier.fillMaxSize()) {
    NativeScrollbar(state = scrollbarState) {
        Column {
            NativeAffix(
                scrollState = scrollState,
                top = 12.dp,
                position = NativeAffixPosition.Absolute,
            ) { NativeButton(text = "Pinned", onClick = {}) }
            LongArticle()
        }
    }
    NativeBackTop(scrollState = scrollState, position = NativeBackTopPosition.Fixed)
}
```

### Navigation, Tabs, And Tables

`NativeBreadcrumbScope` is a non-composable DSL receiver. Read theme, locale
or state outside the DSL, then use `item` with `to` for a `NativeRouter` route
and `href` only for an external URL. `onClick` runs before route or URL work.

```kotlin
NativeBreadcrumb(separator = "/") {
    item(text = "Workspace", to = NativeRouteTarget.Path("/workspace"))
    item(text = "Projects", to = NativeRouteTarget.Path("/projects"))
    item(text = project.name, clickable = false)
}
```

`NativeMenuNode` is the shared sealed model for `NativeMenuOption`,
`NativeMenuGroupOption`, and `NativeMenuDividerOption`. Keep option keys
stable. `NativeMenuController.showOption(key)` expands the containing path and
reveals the option; `deriveResponsiveState()` recomputes the responsive menu
layout after an externally controlled container change.

```kotlin
val menuController = rememberNativeMenuController()
val menuOptions: List<NativeMenuNode> = listOf(
    NativeMenuOption(key = "home", label = "Home"),
    NativeMenuOption(
        key = "settings",
        label = "Settings",
        children = listOf(NativeMenuOption(key = "profile", label = "Profile")),
    ),
)

NativeMenu(
    options = menuOptions,
    value = selectedMenuKey,
    onUpdateValue = { selectedMenuKey = it },
    controller = menuController,
)
NativeButton(text = "Show profile", onClick = { menuController.showOption("profile") })
```

Use the pane overload of `NativeTabs` when business state is keyed by names.
`NativeTabsContent` renders the content side with matching `value`; its
`displayDirective` controls whether hidden panes are disposed or retained.

```kotlin
val panes = listOf(
    NativeTabPane(name = "overview", tab = "Overview"),
    NativeTabPane(name = "activity", tab = "Activity"),
)

NativeTabs(
    panes = panes,
    value = selectedTab,
    onValueChange = { selectedTab = it },
    closable = false,
)
NativeTabsContent(panes = panes, value = selectedTab, animated = true) { pane ->
    when (pane.name) {
        "overview" -> OverviewPanel()
        else -> ActivityPanel()
    }
}
```

`NativePageHeader` is a composition surface, not a route implementation. Wire
`onBack` to your router or navigator. String arguments win over their matching
slot; set a string to `null` when using `titleContent`, `extraContent`, or
another custom slot.

```kotlin
NativePageHeader(
    title = project.name,
    subtitle = "Project settings",
    onBack = { router.back() },
    extraContent = { NativeButton(text = "Save", onClick = ::save) },
    footer = { NativeBreadcrumb(items = projectTrail) },
) { SettingsForm() }
```

`NativePagination` is controlled when `page` and/or `pageSize` are supplied;
write `onUpdatePage` and `onUpdatePageSize` back to the owner. `itemCount`
lets the component derive page count; use `pageCount` only when the backend
already supplies it.

```kotlin
NativePagination(
    page = page,
    pageSize = pageSize,
    itemCount = totalItems,
    showSizePicker = true,
    pageSizes = listOf(
        NativePaginationSizeOption(value = 20),
        NativePaginationSizeOption(value = 50),
    ),
    showQuickJumper = true,
    onUpdatePage = { page = it },
    onUpdatePageSize = { size -> pageSize = size; page = 1 },
)
```

`NativeTable` has a DSL for header/body rows, while `NativeSimpleTable` takes
already-built cells. `NativeTable` is a semantic table layout, not a lazy or
virtualized data grid; use `NativeDataTable` for sorting, selection, virtual
rows, or remote data.

```kotlin
NativeTable(bordered = true, striped = true) {
    thead { tr { th("Name"); th("Status") } }
    tbody {
        users.forEach { user -> tr { td(user.name); td(user.status) } }
    }
}

NativeSimpleTable(
    header = listOf(NativeTableCell(text = "Metric"), NativeTableCell(text = "Value")),
    rows = listOf(listOf(NativeTableCell(text = "Build"), NativeTableCell(text = "Passing"))),
)
```

### Input, Media, Upload, And Watermark

`NativeInputGroup` only controls the shared field frame. Put actual
`NativeTextField`, `NativeInputNumber`, or `NativeSelect` children inside it;
use `NativeInputGroupLabel` for a static prefix/suffix. `NativePairInput`
owns two text values and is useful for a compact range or host/port pair.

```kotlin
NativeInputGroup {
    NativeInputGroupLabel(text = "https://")
    NativeTextField(value = hostname, onValueChange = { hostname = it })
    NativeInputGroupLabel(text = ".example.com")
}

NativePairInput(
    startValue = start,
    endValue = end,
    onStartValueChange = { start = it },
    onEndValueChange = { end = it },
    separator = "to",
)
```

`NativeInputOtpController` is intentionally narrow: create it with
`rememberNativeInputOtpController()` and use `focusOnChar(index)` to direct the
next input cell. The OTP value is a list of individual character strings;
write `onUpdateValue` back to the owner and inspect `NativeInputOtpUpdateMeta`
when input, paste, and delete need different analytics or validation.

```kotlin
val otpController = rememberNativeInputOtpController()
NativeInputOtp(
    value = otp,
    length = 6,
    controller = otpController,
    onUpdateValue = { next, meta ->
        otp = next
        if (meta.source == NativeInputOtpUpdateSource.Paste) auditPaste(meta.index)
    },
    onFinish = ::verifyOtp,
)
NativeButton(text = "Edit first digit", onClick = { otpController.focusOnChar(0) })
```

`NativeSelectController` provides `focus`, `blur`, `open`, `close`, and
`clear`. It never owns `value`; maintain single selection with `value` /
`onValueChange` and multi-selection with `values` / `onValuesChange`. The
placement belongs to `NativeSelectPlacement`; do not pass a Dropdown placement
to Select.

```kotlin
val selectController = rememberNativeSelectController()
NativeSelect(
    options = listOf(
        NativeSelectOption(label = "Development", value = "dev"),
        NativeSelectOption(label = "Production", value = "prod"),
    ),
    value = environment,
    onValueChange = { environment = it },
    placeholder = "Choose an environment",
    clearable = true,
    placement = NativeSelectPlacement.BottomStart,
    controller = selectController,
)
NativeButton(text = "Open selector", onClick = selectController::open)
```

`NativeImageController.showPreview()` and `click()` invoke the image's normal
preview action. It is attached to one `NativeImage`, whereas `NativeImageGroup`
coordinates a set of child images. On Android install `NativeAndroidImageBridge`
in Android host code before relying on default download/open behavior; Web uses
browser-native download/open mechanisms; Desktop uses the local platform path.

```kotlin
val imageController = rememberNativeImageController()
NativeImage(
    src = imageUrl,
    controller = imageController,
    lazy = true,
    placeholder = { NativeLoadingSpinner(color = NativeThemeDefaults.palette.primary) },
    error = { NativeResult(status = NativeResultStatus.Error, title = "Image unavailable") },
)
NativeButton(text = "Preview", onClick = imageController::showPreview)
```

`NativeQRCode` creates a real QR matrix. `size` is the matrix size and
`padding` is outside it, so the visible box is `size + padding * 2`. Keep a
high-contrast foreground/background pair for scan reliability. `Canvas` draws
the icon on a rounded background; `Svg` uses the alternate Naive-compatible
icon treatment.

```kotlin
NativeQRCode(
    value = "https://example.com/invite/$inviteToken",
    size = 160.dp,
    padding = 12.dp,
    errorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.H,
    type = NativeQRCodeType.Canvas,
)
```

`NativeUpload` is a file-list and transfer state machine, not an HTTP client.
Pass a stable controlled `fileList` for business-owned data, implement
`customRequest` to start a real upload, and call the provided success/error/
progress callbacks from that request. `NativeUploadController.submit(fileId)`
and `cancel(fileId)` operate on the current mounted component. `NativeUploadDragger`
is a lower-level trigger when a custom list/UI owns file acceptance.

```kotlin
val uploadController = rememberNativeUploadController()
NativeUpload(
    fileList = files,
    onUpdateFileList = { files = it },
    controller = uploadController,
    accept = "image/png,image/jpeg",
    multiple = true,
    max = 8,
    maxFileSize = 10L * 1024L * 1024L,
    customRequest = { request ->
        uploadFile(
            file = request.file,
            onProgress = request.onProgress,
            onFinish = request.onFinish,
            onError = request.onError,
        )
    },
    onRejected = { rejected -> showRejectedFiles(rejected) },
)
NativeButton(text = "Upload pending", onClick = { uploadController.submit() })

NativeUploadDragger(
    onClick = { openCustomPicker() },
    onFilesDropped = ::enqueueDroppedFiles,
) { Text("Drop files here") }
```

Platform note for Upload: Desktop supports its default system picker and
file/folder actions. Android's default trigger needs
`NativeAndroidUploadBridge(context)` installed in Android app code; its picker
is asynchronous and files are `content://` handles. Web/Wasm uses a hidden
browser file input and browser download/new-tab actions. Android and Web do
not provide native desktop directory-opening semantics; keep a custom action
for that product workflow.

`NativeWatermark` paints in its own bounds. For a screen-level overlay, mount
one `NativeWatermarkOverlayHost` around the app root and compose
`NativeWatermark(fullscreen = true)` within it. A
`NativeWatermarkOverlayHostState`, normally created with
`rememberNativeWatermarkOverlayHostState()`, is an internal registration host:
visibility remains ordinary Compose state. Do not add a second Popup around it.

```kotlin
val watermarkHost = rememberNativeWatermarkOverlayHostState()
NativeWatermarkOverlayHost(state = watermarkHost) {
    ReportScreen()
    if (showWatermark) {
        NativeWatermark(
            content = "Confidential",
            fullscreen = true,
            rotate = -20f,
        )
    }
}
```

### Feedback, Overlays, And Motion

Use `NativeDialog` for one controlled modal prompt and `NativeDialogCard` for
an inline card-shaped dialog surface. `onPositiveClick`, `onNegativeClick`, and
`onClose` may return `false` to veto closing; the simple `onConfirm` /
`onCancel` callbacks are notification hooks after the close decision.
`mountTarget = Window` creates an independent Popup over the Compose window.
Use `mountTarget = Parent` as the last child of the same bounded `Box` as the
page content when the mask must stay inside that page; this path remains in the
current inspection root instead of creating a Popup root.

```kotlin
NativeDialog(
    show = confirmDelete,
    type = NativeDialogType.Warning,
    title = "Delete project?",
    content = "This cannot be undone.",
    positiveText = "Delete",
    negativeText = "Cancel",
    onConfirm = { deleteProject(); confirmDelete = false },
    onCancel = { confirmDelete = false },
    onDismissRequest = { confirmDelete = false },
)

Box(Modifier.fillMaxSize()) {
    PageContent()
    NativeDialog(
        show = pageConfirmOpen,
        mountTarget = NativeDialogMountTarget.Parent,
        title = "Confirm change",
        content = "The mask only covers this page.",
        onDismissRequest = { pageConfirmOpen = false },
    )
}

NativeDialogCard(
    title = "Inline confirmation",
    content = "This card is already in the page layout.",
    positiveText = "Continue",
    onPositiveClick = ::continueOperation,
)
```

`NativeDrawer` owns one controlled `show` value. Use `NativeDrawerContent` for
the standard header/body/footer layout. `mount = Window` is the normal overlay;
`mount = Parent` is for a bounded host. Desktop and mouse-capable Web expose
resize and hover affordances; touch targets keep the same actions without
depending on hover.

```kotlin
NativeDrawer(
    show = drawerOpen,
    placement = NativeDrawerPlacement.Right,
    resizable = true,
    onUpdateShow = { drawerOpen = it },
) {
    NativeDrawerContent(
        title = "Details",
        closable = true,
        footer = { NativeButton(text = "Close", onClick = { drawerOpen = false }) },
    ) { DetailForm() }
}
```

For an app-wide modal service, mount `NativeModalProvider` once. Its
`NativeModalHostState` is available through `useNativeModal()` inside the
provider and can open `NativeModalOptions`. `NativeModalHost` is only needed
when you intentionally render a state yourself. `NativeModalPointerTracker`
supplies the recent pointer location used by
`NativeModalTransformOrigin.Mouse`; its state type is `NativeModalPointerState`
and it should wrap the same interactive root. `NativeModalScope` is the
receiver passed to a Modal body slot and exposes `draggableModifier` for the
drag handle, not durable business state or close actions.

```kotlin
NativeModalProvider {
    Column {
        AppContent()
        DeleteAction()
    }
}

@Composable
fun DeleteAction() {
    val modal = useNativeModal()
    NativeButton(text = "Delete", onClick = {
        modal.create(
            NativeModalOptions(
                preset = NativeModalPreset.Dialog,
                title = "Delete project?",
                content = "This cannot be undone.",
            ),
        )
    })
}

val modalState = rememberNativeModalState()
val pointerState: NativeModalPointerState = rememberNativeModalPointerState()
NativeModalPointerTracker(state = pointerState) {
    NativeModalHost(state = modalState)
}
```

`NativeMessage` and `NativeNotification` render individual controlled visuals.
For queued application feedback, own `NativeMessageHostState` or
`NativeNotificationHostState` and mount the corresponding viewport once.
`NativeMessageReactive` is returned by `host.info/success/warning/error/loading`;
mutate its supported properties or call `destroy()` rather than searching for
the item by id.

```kotlin
val messages = remember { NativeMessageHostState() }
val notifications = rememberNativeNotificationHostState()
Box(Modifier.fillMaxSize()) {
    ScreenContent()
    NativeMessageViewport(messages = messages.items, onDismiss = messages::destroy)
    NativeNotificationViewport(items = notifications.items, onDismiss = notifications::destroy)
}

val pending: NativeMessageReactive = messages.loading("Saving")
saveAsync(
    onSuccess = { pending.destroy(); messages.success("Saved") },
    onFailure = { pending.type = NativeMessageType.Error; pending.content = "Save failed" },
)
```

`NativeLoadingBarProvider` makes `useNativeLoadingBar()` available to children.
Its state controls start/finish/error commands. `NativeLoadingSpinner` is the
primitive animated ring for a custom compact loading surface; supply an
explicit color. `NativeProgress` is determinate presentation only, so update
`percentage` from the owner and use `percentages` for a multi-segment line.

```kotlin
NativeLoadingBarProvider {
    val loadingBar = useNativeLoadingBar()
    NativeButton(text = "Refresh", onClick = {
        loadingBar.start()
        refresh(onDone = loadingBar::finish, onError = loadingBar::error)
    })
}

NativeLoadingSpinner(color = NativeThemeDefaults.palette.primary, size = 20.dp)
NativeProgress(percentage = uploadPercent, status = NativeProgressStatus.Success)
```

`NativeDiscreteApi` packages message, notification, dialog, loading-bar, and
modal hosts for code that cannot conveniently read a CompositionLocal.
`NativeDiscreteApiType` selects the included host families;
`NativeDiscreteApp.unmount()` and `NativeDiscreteApi.unmount()` clear all
currently mounted feedback. `NativeDialogHostState` owns
`NativeDiscreteDialogItem` records specifically for the discrete dialog path;
both the item and `open(...)` accept `NativeDialogMountTarget`.

```kotlin
val discrete: NativeDiscreteApi = rememberNativeDiscreteApi(
    includes = setOf(NativeDiscreteApiType.Message, NativeDiscreteApiType.Dialog),
)
NativeDiscreteHost(api = discrete) {
    NativeButton(text = "Notify", onClick = { discrete.message.success("Done") })
    NativeButton(text = "Ask", onClick = {
        discrete.dialog.open(title = "Continue?", content = "The task will start now.")
    })
}
```

`NativeCollapse` uses an `expandedNames` list for controlled state or
`defaultExpandedNames` once for local state. `NativeCollapseTransition` is the
low-level height/opacity primitive. Use `keepMounted = true` only when hidden
content must preserve internal Compose state and can safely remain composed.

```kotlin
NativeCollapse(
    expandedNames = expandedSections,
    onUpdateExpandedNames = { expandedSections = it },
    accordion = true,
) {
    item(name = "advanced", header = "Advanced options") { AdvancedOptions() }
}

NativeCollapseTransition(show = detailsVisible, keepMounted = true) {
    DetailPanel()
}
```

`NativeCode` is a readable code surface, not an editor. Use `language` for the
built-in lightweight highlighter, inject a `NativeCodeHighlighter` only when
you need a production syntax engine, and use `uri = true` only for a value
that is URI-component encoded rather than ordinary source code.

```kotlin
NativeCode(
    code = """
        fun greeting(name: String) = "Hello, ${'$'}name"
    """.trimIndent(),
    language = "kotlin",
    showLineNumbers = true,
    wordWrap = true,
)
```

`NativeFloatButton` is one positioned action. `NativeFloatButtonGroup` owns a
shared position and shape for several actions; children inherit the group
shape. Give a hover menu an explicit `showMenu` / `onUpdateShowMenu` pair when
business state must own visibility. On Android and touch-only Web, Hover menu
triggers resolve to Click.

```kotlin
NativeFloatButtonGroup(
    right = 24.dp,
    bottom = 24.dp,
    shape = NativeFloatButtonShape.Circle,
) {
    NativeFloatButton(
        description = "Create",
        onClick = ::createProject,
    ) { Text("+") }
    NativeFloatButton(
        description = "Actions",
        menuTrigger = NativeFloatButtonMenuTrigger.Click,
        showMenu = actionsOpen,
        onUpdateShowMenu = { actionsOpen = it },
        menu = {
            NativeButton(text = "Export", onClick = ::exportProject)
            NativeButton(text = "Archive", onClick = ::archiveProject)
        },
    ) { Text("...") }
}
```

`NativeMarquee` is a continuous one-dimensional track. The string overload is
the preferred text path; use the content overload for images or rich content.
`speed` is pixels per second. `autoFill = true` repeats short content to keep
the track visually continuous.

```kotlin
NativeMarquee(
    text = "Scheduled maintenance begins at 02:00 UTC.",
    autoFill = true,
    speed = 42f,
)
```

`NativeMessage` and `NativeNotification` can also render a single controlled
item without a host. This is useful for an inline/local overlay; use the host
and viewport recipe above for a queue. `visible = false` starts the leave path,
so clear the owning item in `onAfterLeave` when it is no longer needed.

```kotlin
NativeMessage(
    content = "Draft saved",
    type = NativeMessageType.Success,
    visible = inlineMessageVisible,
    closable = true,
    onRequestClose = { inlineMessageVisible = false },
)

NativeNotification(
    item = NativeNotificationItem(
        id = 1L,
        title = "Build complete",
        description = "Artifacts are ready to download.",
        type = NativeNotificationType.Success,
    ),
    visible = notificationVisible,
    onClose = { notificationVisible = false },
)
```

`NativeRouterProvider` installs a `NativeRouter` for its subtree.
`NativeRouteLink` is the in-app link surface and receives whether its target is
active; it is not an external URL anchor. `NativeRouterOutlet` renders the
deepest matched route and can render a fallback for an unmatched path.

```kotlin
val router = rememberNativeRouter(
    routes = listOf(
        NativeRoute(path = "/", name = "home") { HomeScreen() },
        NativeRoute(path = "/settings", name = "settings") { SettingsScreen() },
    ),
    initialRoute = NativeRouteTarget.Path("/"),
)

NativeRouterProvider(router = router) {
    Row {
        NativeRouteLink(to = NativeRouteTarget.Name("home")) { active ->
            Text("Home${if (active) " (current)" else ""}")
        }
        NativeRouteLink(to = NativeRouteTarget.Path("/settings")) { active ->
            Text("Settings${if (active) " (current)" else ""}")
        }
    }
    NativeRouterOutlet { location -> Text("No route for ${'$'}{location.path}") }
}
```

`NativeStepsScope` is the non-composable DSL receiver. The `step` declarations
form `NativeStepSpec` values; `current` is zero-based in Compose and should be
written back through `onUpdateCurrent` when the caller owns it.

```kotlin
NativeSteps(
    current = currentStep,
    onUpdateCurrent = { currentStep = it },
    responsive = NativeResponsiveMode.Auto,
) {
    step(title = "Draft", description = "Create content")
    step(title = "Review", description = "Request approval")
    step(title = "Publish", status = NativeStepStatus.Wait)
}
```

`NativeThing` is an information layout rather than a clickable card. Use
`contentIndented = true` when the avatar should sit beside the whole content
stack. The `avatar`, `headerExtra`, `footer`, and `action` slots keep their
normal Compose scope and do not create browser slots.

```kotlin
NativeThing(
    title = project.name,
    titleExtra = project.visibility,
    description = project.summary,
    contentIndented = true,
    avatar = { NativeAvatar(text = project.ownerName) },
    footer = { Text("Updated ${'$'}{project.updatedAt}") },
    action = { NativeButton(text = "Open", onClick = { openProject(project.id) }) },
)
```

`NativeDropdownController` has `open`, `close`, and `toggle` actions only; it
does not own the controlled `show` state. `NativeDropdownPlacement` supports
the twelve start/center/end positions around an anchor, and
`NativeDropdownSize` is `Small`, `Medium`, `Large`, or `Huge`. Hover triggers
become Click on Android and touch-only Web.

```kotlin
val dropdownController = rememberNativeDropdownController()
NativeDropdown(
    options = listOf(
        NativeDropdownOption(key = "rename", label = "Rename"),
        NativeDropdownOption(key = "archive", label = "Archive"),
    ),
    show = menuOpen,
    onShowChange = { menuOpen = it },
    placement = NativeDropdownPlacement.BottomEnd,
    size = NativeDropdownSize.Small,
    trigger = NativeDropdownTrigger.Click,
    controller = dropdownController,
    onSelect = { key, _ -> handleMenuAction(key) },
) {
    NativeButton(text = "More", onClick = dropdownController::toggle)
}
```

## Known Compose Differences

- NativeUI is a Compose Multiplatform library, not a DOM component runtime.
- NativeUI common components are not a DOM component runtime. Platform actuals
  may still use native/browser bridges where that is the correct platform
  primitive, such as Web/Wasm Upload's hidden file input or browser download
  anchors. Do not expect CSS classes, CSS variables, HTML forms, teleport
  targets, or browser history integration from component APIs.
- Use Compose `Modifier` for sizing, padding, scrolling, and layout.
- Use `LocalNativeExternalUriHandler` for URLs. Android hosts should provide
  `NativeAndroidExternalUriHandler(context)` with `CompositionLocalProvider`;
  Desktop and Web have default handlers.
- Android hosts can install optional platform bridges from Android source sets:
  `NativeAndroidUploadBridge(context)` for Upload document picking and
  default local save/open actions, `NativeAndroidImageBridge(context)` for
  Image/ImagePreview download actions,
  `NativeAndroidColorPickerBridge(activity)` for the ColorPicker native preview,
  and
  `NativeAndroidSystemNotificationBridge(context, ...)` for system
  notifications. Keep these calls in Android app code, not common code.
- Use `NativeRouter` for in-app route display and navigation.
- Use popup/overlay components through their `show` state or controller/host
  state. Do not expect global DOM click handling.
- `Equation` is intentionally not part of v0.4.

## AI Checklist Before Emitting Code

1. Add `NativeTheme` at the root; use `NativeConfigProvider` only for a subtree override.
2. Import `components.*`, `core.*`, and `theme.*`.
3. Use the exact component name from this guide.
4. Use controlled state for business values.
5. Use controllers only when method-like behavior is needed.
6. Use enum values instead of strings.
7. Use slots as `@Composable` lambdas.
8. For external URLs, use `LocalNativeExternalUriHandler.current`.
9. For narrow windows, keep explicit layouts responsive and use
   `NativeResponsiveMode.Off` only when fixed behavior is intentional.
10. Do not ask the user to download NativeUI source just to call the API.

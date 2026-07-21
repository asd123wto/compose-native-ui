# NativeUI Compose Multiplatform

NativeUI is a Compose Multiplatform component library that follows Naive UI's
component semantics, visual language and documentation style. The current
source and Maven Local-verified version is `v0.4`; it has not yet been
published to Maven Central.

[中文 README](README.md)

This repository contains:

- `nativeui`: component library, theme tokens, i18n defaults and multiplatform foundation.
- `nativeui-debug`: optional Inspector, component tree, layout/composition statistics, theme viewer, and DevTools panel.
- `nativeui-desktop-window`: Desktop-only undecorated windows, NativeUI title bars, and window controls.
- `nativeXIcons`: xicons resource bundle used by the demo and component examples.
- `nativeTwemoji`: emoji resource bundle.
- `demoShared`: complete documentation pages, routes, examples, API tables, i18n and platform bridges shared by all hosts.
- `desktopDemo`: Desktop host with startup UI, system tray and native window integration.
- `androidDemo`: Android host for the same complete component documentation used on Desktop.
- `webDemo`: Web/Wasm host for the same complete component documentation used on Desktop.

## Status

`v0.4` is the current Compose Multiplatform artifact version. Its implementation
is complete and it is verified as a release candidate, but it has not yet been
published to Maven Central. Desktop remains the full visual and interaction reference
target, while the three hosts share component implementations and complete
demo documentation.

The v3 multiplatform branch has completed its baseline cross-platform build
verification: `nativeui` component implementations and the complete demo
documentation have been migrated into common source sets and verified through
Desktop, Android and Web/Wasm build paths. All three hosts use the real pages
and routes from `demoShared`; there is no separate reduced Web/Android
documentation framework. Host-dependent capabilities still use documented
platform fallbacks, including Android native color picking, Android
open-containing-folder actions, and some date/time formatting.

The Desktop demo supports system notifications and tray integration on Windows,
macOS and Linux. Linux tray setup falls back from AppIndicator to Dorkbox and
AWT; Windows/macOS use Dorkbox then AWT. Notifications prefer `notify-send` on
Linux and `osascript` on macOS, use AWT on Windows, and retain the AWT fallback.
Final availability still depends on the desktop environment.

The intentionally excluded Naive entries are:

- `Equation`: skipped for now because KaTeX DOM/HTML selection and copy semantics
  do not map cleanly to Compose Desktop.
- `config-consumer`: covered by Config Provider and local config APIs.
- `legacy-grid` and `legacy-transfer`: legacy Naive compatibility entries, not
  part of the Compose v0.4 modern surface.

Use the demo component pages and Dokka API docs as the reference for usage,
APIs and Compose compatibility notes.

## Release Notes

- `v0.4` (v4): all 89 visible components expose customization and Inspector support according to their real structure. R7 adds Native DevTools, library-level composition/layout/draw statistics, `NativeReorderableList`, the shared-cache `rememberNativeImagePainter` API, and the separate `nativeui-desktop-window` artifact. The release process includes the automated three-target gate, Maven Local publication, and an independent consumer; retain evidence for cross-platform pixels, touch, IME, window-manager behavior, and accessibility with the [v4 manual visual acceptance guide](docs/V4_MANUAL_VISUAL_ACCEPTANCE.md).
- `v0.3`: upgraded to Compose Multiplatform with shared components and complete demos across all three targets. API: the three root coordinates now resolve Desktop, Android and Web/Wasm variants; system notifications add `permission()` / `requestPermission()` and platform bridges while existing Desktop calls remain compatible.
- `v0.2`: added adaptive layout support and Desktop system notifications. API: added `NativeBreakpoint`, `NativeResponsiveMode`, `NativeAdaptiveInfo`, `LocalNativeAdaptiveInfo` and `nativeBreakpointForWidth`; the `notify` signature is unchanged.
- `v0.1`: first Compose Desktop release with components, theming, i18n, resource bundles and interactive documentation. API: initial public surface.

## Requirements

The current source branch is built and verified with:

| Item | Version |
| --- | --- |
| Kotlin | `2.3.20` |
| Compose Multiplatform | `1.11.0` |
| JVM / JDK | `21` |
| Gradle Wrapper | `9.4.1` |

Downstream Compose Multiplatform projects should use Kotlin, Compose Multiplatform and
JDK versions no older than the versions above. Since Kotlin Multiplatform
artifacts carry Kotlin metadata, older Kotlin compilers may fail to resolve the
dependency.

## Quick Start

After the artifact is published to Maven Central, add the repository and
component dependency to your Gradle project:

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("xyz.labmem.compose:nativeui:0.4.0")
    implementation("xyz.labmem.compose:nativeui-debug:0.4.0") // optional Inspector and DevTools
    implementation("xyz.labmem.compose:nativexicons:0.4.0") // optional xicons resources
    implementation("xyz.labmem.compose:nativetwemoji:0.4.0") // optional emoji/result resources
}
```

Add the optional NativeUI window artifact only to a Desktop source set:

```kotlin
kotlin {
    sourceSets.desktopMain.dependencies {
        implementation("xyz.labmem.compose:nativeui-desktop-window:0.4.0")
    }
}
```

Inside this repository, demo and component development can still use
`implementation(project(":nativeui"))`.

`nativeui`, `nativeui-debug`, `nativexicons` and `nativetwemoji` are configured
as separate Kotlin Multiplatform publication coordinates and have been verified
through Maven Local. Compose Desktop, Android and Web/Wasm consumers
should depend on the root coordinates; Gradle selects the matching platform
variants automatically. Do not depend on `*-desktop` variants in ordinary apps.
`nativeui-desktop-window` is a separate JVM/Desktop artifact and belongs only in
a Desktop source set.

Resource package platform notes:

| Module | Desktop | Android | Web/Wasm |
| --- | --- | --- | --- |
| `nativeui` | Full reference target. | Common components compile and the Android demo packages; image loading, lightweight preview and image download can be wired through Android bridges, as can external links, system notifications and Upload file picking. Upload default open supports `content://` and http(s), and default save can write readable `content://`, `file:` and local path sources to Downloads/NativeUI. Native color picking, image sharing and fine-grained shadows still use fallbacks. | Common components compile and the Wasm demo distribution builds; bitmap images load through browser fetch/decode, SVG sources rasterize through Skiko, and lightweight image preview works. ColorPicker preview can use the browser native color input, and Upload can use the browser file input picker. Default save triggers a browser download, and default open launches a new tab. |
| `nativeui-debug` | Inspector, bounds overlay, and DevTools are available. | Same common protocol and DevTools; touch selection uses Compose pointer input. | Same common protocol and DevTools; it does not replace browser developer tools. |
| `nativeui-desktop-window` | Undecorated windows, title bars, controls, and edge resize. Native snap, shadows, and Wayland behavior remain window-manager responsibilities. | Not applicable. | Not applicable. |
| `nativexicons` | Full packaged SVG registry and painter support. | Packaged SVG registry is available; painters rasterize asynchronously through AndroidSVG and may be briefly `null` during first composition. | Packaged SVG registry is available; painters load the resource bundle through Compose resources and render asynchronously through Skiko SVGDOM. |
| `nativetwemoji` | Full packaged Twemoji SVG registry and painter support. | Packaged Twemoji registry is available; painters rasterize asynchronously through AndroidSVG and may be briefly `null` during first composition. | Packaged Twemoji registry is available; painters load the resource bundle through Compose resources and render asynchronously through Skiko SVGDOM. |

Wrap application content with `NativeTheme` or `NativeConfigProvider`:

```kotlin
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeButtonType
import xyz.labmem.compose.nativeui.theme.NativeTheme

NativeTheme {
    NativeButton(
        text = "Save",
        type = NativeButtonType.Primary,
        onClick = { /* save */ },
    )
}
```

The current library version is available at:

```kotlin
import xyz.labmem.compose.nativeui.core.NativeUiVersion

println(NativeUiVersion.DISPLAY_VERSION) // v0.4
```

## Documentation

Run the Desktop demo:

```bash
bash ./gradlew :desktopDemo:run --console plain
```

Run the Web demo:

```bash
bash ./gradlew :webDemo:wasmJsBrowserDevelopmentRun --console plain --no-configuration-cache
```

Build or install the Android demo:

```bash
bash ./gradlew :androidDemo:assembleDebug --console plain
bash ./gradlew :androidDemo:installDebug --console plain
```

The Android debug APK is written to
`androidDemo/build/outputs/apk/debug/androidDemo-debug.apk`.

Build the Desktop demo installer for the current OS:

```bash
bash ./gradlew :desktopDemo:packageDistributionForCurrentOS --console plain
```

Compose Desktop native installers must be built on the matching OS: Linux
produces `.deb`, Windows produces `.msi`, and macOS produces `.dmg`. Linux
environments with RPM-capable `jpackage` can pass
`-PnativeuiDemoEnableRpm=true` to also build `.rpm`.

Generate Dokka API docs for `nativeui` in both HTML and GitHub Flavored
Markdown formats:

```bash
bash ./gradlew :nativeui:dokkaGenerate --console plain
```

To generate only the Markdown documentation that can be browsed directly in a
GitHub repository:

```bash
bash ./gradlew :nativeui:dokkaGeneratePublicationGfm --console plain
```

The outputs are written to:

```text
nativeui/build/dokka/html/index.html
nativeui/build/dokka/gfm/index.md
```

Publish or commit the complete `nativeui/build/dokka/gfm/` directory because
the generated pages use relative links; uploading only `index.md` is not
sufficient.

## AI Usage

For AI agents or downstream projects that need reliable component usage rules,
read `docs/AI_USAGE_GUIDE.md` first. It summarizes imports, theming, state
patterns, controller APIs, popup/scroll/router rules and known Compose
differences.

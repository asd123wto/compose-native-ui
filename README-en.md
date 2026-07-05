# NativeUI Compose Desktop

NativeUI is a Compose Desktop component library that follows Naive UI's component
semantics, visual language and documentation style. The current component
library version is `v0.1`.

[中文 README](README.md)

This repository contains:

- `nativeui`: component library, theme tokens, i18n defaults and shared desktop utilities.
- `nativeXIcons`: xicons resource bundle used by the demo and component examples.
- `nativeTwemoji`: emoji resource bundle.
- `demo`: interactive documentation app with component demos, API tables and i18n copy.

## Status

`v0.1` is feature-complete for the current Compose Desktop scope. The demo menu
covers the modern Naive UI component set used by this project. The intentionally
excluded Naive entries are:

- `Equation`: skipped for now because KaTeX DOM/HTML selection and copy semantics
  do not map cleanly to Compose Desktop.
- `config-consumer`: covered by Config Provider and local config APIs.
- `legacy-grid` and `legacy-transfer`: legacy Naive compatibility entries, not
  part of the Compose v0.1 modern surface.

Use the demo component pages and Dokka API docs as the reference for usage,
APIs and Compose compatibility notes.

## Requirements

`v0.1.0` is built and verified with:

| Item | Version |
| --- | --- |
| Kotlin | `2.2.20` |
| Compose Multiplatform | `1.11.0` |
| JVM / JDK | `21` |
| Gradle Wrapper | `9.4.1` |

Downstream Compose Desktop projects should use Kotlin, Compose Multiplatform and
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
    implementation("xyz.labmem.compose:nativeui:0.1.0")
    implementation("xyz.labmem.compose:nativexicons:0.1.0") // optional xicons resources
    implementation("xyz.labmem.compose:nativetwemoji:0.1.0") // optional Twemoji resources
}
```

Inside this repository, demo and component development can still use
`implementation(project(":nativeui"))`.

`nativeui`, `nativexicons` and `nativetwemoji` are published as separate Kotlin
Multiplatform coordinates. Compose Desktop consumers should depend on the root
coordinates; Gradle selects the matching `*-desktop` variants automatically.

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

println(NativeUiVersion.DISPLAY_VERSION) // v0.1
```

## Documentation

Run the demo app:

```bash
bash ./gradlew :demo:run --console plain
```

Build the demo installer for the current OS:

```bash
bash ./gradlew :demo:packageDistributionForCurrentOS --console plain
```

Compose Desktop native installers must be built on the matching OS: Linux
produces `.deb`, Windows produces `.msi`, and macOS produces `.dmg`. Linux
environments with RPM-capable `jpackage` can pass
`-PnativeuiDemoEnableRpm=true` to also build `.rpm`.

Generate Dokka API docs for `nativeui`:

```bash
bash ./gradlew :nativeui:dokkaGenerate --console plain
```

The HTML output is written to:

```text
nativeui/build/dokka/html/index.html
```

Dokka currently requires running Gradle with JDK 21 in this workspace. The
project compiles with the configured Kotlin JVM toolchain, but Dokka's Kotlin
analysis does not parse the installed JDK 25 version string.

## AI Usage

For AI agents or downstream projects that need reliable component usage rules,
read `docs/AI_USAGE_GUIDE.md` first. It summarizes imports, theming, state
patterns, controller APIs, popup/scroll/router rules and known Compose
differences.

# NativeUI Publishing Guide

This document records the publication evidence for NativeUI and the Maven
Central release process.

## Current v0.4.0 Status

`0.4.0` passed the final release gate on `2026-07-24`. It was published to
Maven Local, uploaded as Central Portal deployment
`4d0ba446-87da-4a53-827c-3bbc023aeace`, and published successfully. All five
root POMs are publicly reachable, and the remote-only consumer verification
also succeeds. Immediately before the upload, all five remote `0.4.0` POM URLs
returned 404, so the version was not occupied.

The earlier `0.3.0` release is publicly reachable for `nativeui`,
`nativexicons`, and `nativetwemoji`. The optional `nativeui-debug` and
Desktop-only `nativeui-desktop-window` artifacts were added for v4 and are
released together with the other three modules at `0.4.0`.

## Coordinates

```text
groupId: xyz.labmem.compose
artifactId: nativeui
version: 0.4.0
```

Gradle dependency:

```kotlin
dependencies {
    implementation("xyz.labmem.compose:nativeui:0.4.0")
    implementation("xyz.labmem.compose:nativeui-debug:0.4.0") // optional Inspector
    // Declare in desktopMain only:
    implementation("xyz.labmem.compose:nativeui-desktop-window:0.4.0")
}
```

Resource modules are published as separate dependencies:

```kotlin
dependencies {
    implementation("xyz.labmem.compose:nativexicons:0.4.0")
    implementation("xyz.labmem.compose:nativetwemoji:0.4.0")
}
```

`nativeui`, `nativeui-debug`, `nativexicons`, and `nativetwemoji` are Kotlin
Multiplatform roots. v0.4 publishes their applicable Desktop JVM, Android, and
Web/Wasm variants, and consumers should depend on the root coordinates so
Gradle metadata can select variants such as `nativeui-desktop`,
`nativeui-android`, or `nativeui-wasm-js`. `nativeui-desktop-window` is a
JVM/Desktop-only artifact and must be declared from a Desktop source set.

The Apache-2.0 project license covers library code, not every bundled graphic.
`nativexicons` preserves each icon pack's upstream license and attribution in
`META-INF/THIRD_PARTY_NOTICES.md`; the source notice is
`nativeXIcons/THIRD_PARTY_NOTICES.md`. `nativetwemoji` bundles CC-BY-4.0 Twemoji
graphics. Its Desktop JAR contains `META-INF/THIRD_PARTY_NOTICES.md`, and every
platform resource bundle retains `twemoji/NOTICE.txt`. Release inspection must
confirm these notices remain in every applicable platform artifact.

The `nativeui` and `nativeui-debug` Android AARs store Apache-2.0 under distinct
module paths below `META-INF/licenses/xyz.labmem.compose/`. This prevents a
consumer that uses both modules from failing Android Java-resource merging.
Other JAR/KLIB archives retain the standard
`META-INF/LICENSE-APACHE-2.0.txt` path.

## Local Verification

Publish to the local Maven repository:

```bash
bash ./gradlew :nativeui:publishToMavenLocal --console plain --no-configuration-cache --max-workers=1
bash ./gradlew :nativeui-debug:publishToMavenLocal --console plain --no-configuration-cache --max-workers=1
bash ./gradlew :nativeui-desktop-window:publishToMavenLocal --console plain --no-configuration-cache --max-workers=1
bash ./gradlew :nativeXIcons:publishToMavenLocal :nativeTwemoji:publishToMavenLocal --console plain --no-configuration-cache --max-workers=1
```

Then create or use a separate Kotlin Multiplatform consumer. For the current
local verification it must declare `mavenLocal()` and must not use
`project(...)` dependencies or copy any source/resources from this repository.
Configure Desktop, Android, and Web/Wasm targets, then declare only the root
Maven coordinates:

```kotlin
repositories {
    mavenLocal()
    google()
    mavenCentral()
}
```

```kotlin
kotlin {
    jvm("desktop")
    androidLibrary {
        namespace = "example.nativeui.consumer"
        compileSdk = 36
        minSdk = 24
        androidResources.enable = true
    }
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation("xyz.labmem.compose:nativeui:0.4.0")
            implementation("xyz.labmem.compose:nativeui-debug:0.4.0")
            implementation("xyz.labmem.compose:nativexicons:0.4.0")
            implementation("xyz.labmem.compose:nativetwemoji:0.4.0")
        }
        desktopMain.dependencies {
            implementation("xyz.labmem.compose:nativeui-desktop-window:0.4.0")
        }
    }
}
```

A minimal common source file should import and compile APIs from all four KMP
modules:

```kotlin
import androidx.compose.runtime.Composable
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.core.NativeUiVersion
import xyz.labmem.compose.nativeui.debug.rememberNativeInspectionState
import xyz.labmem.compose.nativeui.theme.NativeTheme
import xyz.labmem.compose.nativetwemoji.NativeTwemoji
import xyz.labmem.compose.nativexicons.NativeXIcons

@Composable
fun NativeUiSmoke() {
    rememberNativeInspectionState()
    NativeTheme {
        NativeButton(text = NativeUiVersion.DISPLAY_VERSION, onClick = {})
        NativeXIcons.all.firstOrNull()
        NativeTwemoji.resultStatus(404)
    }
}
```

The verified local-release gate is all three compilers plus a real Wasm browser
distribution:

```bash
bash ./gradlew :compileKotlinDesktop :compileAndroidMain :compileKotlinWasmJs --console plain
bash ./gradlew :wasmJsBrowserDistribution --console plain
```

`nativeui-wasm-js` stores its NPM transitive dependencies in the published KLIB
`package.json`, not in the Maven POM or Gradle module metadata. A valid consumer
does not redeclare `intl-messageformat`; its Wasm distribution must install it
automatically. Verify `build/wasm/node_modules/intl-messageformat/package.json`
exists after the distribution task. The consumer needs a compatible Kotlin/Wasm
toolchain and an accessible NPM registry or cache.

The `2026-07-24` final local release was verified in a clean sibling KMP
consumer with no source copied from this repository and no `project(...)`
dependencies. The clean offline gate ran 79 tasks and compiled Desktop,
Android and Wasm, generated the production Wasm browser distribution, and
assembled an Android APK. Gradle selected the `0.4.0` Android variants for all
four KMP roots; the Desktop source set also compiled against
`nativeui-desktop-window:0.4.0`. The browser bundle installed and linked
`intl-messageformat:11.2.10` without a consumer declaration. The APK SHA-256
was `3be7777e5fb5f86f829514bc3186491ba1d37a75ba09cbbf94f838ab519e1509`
and contained both of these resources without a merge conflict:

```text
META-INF/licenses/xyz.labmem.compose/nativeui/LICENSE-APACHE-2.0.txt
META-INF/licenses/xyz.labmem.compose/nativeui-debug/LICENSE-APACHE-2.0.txt
```

After publication, the sibling consumer removed `mavenLocal()` and resolved
only from `google()` and `mavenCentral()`. A clean 79-task build passed
Desktop, Android, Wasm, Wasm production distribution and Android APK. The
Wasm bundle linked the transitive `intl-messageformat:11.2.10` dependency
without a consumer declaration.

## Maven Central Release Prerequisites

The Gradle publication configuration does not mean that a version is already
on Maven Central. Before attempting a remote `0.4.0` release, confirm all of
the following:

- A Maven Central Portal account can publish the verified `xyz.labmem.compose`
  namespace.
- A valid Central Portal user token and an in-memory GPG signing key are
  available to the release environment.
- The public POM URL, SCM URL, license and developer metadata are final and
  correct for a permanent public release.
- The version is not already occupied remotely, and the five root artifacts
  (`nativeui`, `nativeui-debug`, `nativeui-desktop-window`, `nativexicons`, and `nativetwemoji`) will be
  released together.
- A clean, independent consumer is ready to resolve only from the remote
  repository after publication; it must not retain `mavenLocal()` or any local
  project dependency.

The Gradle configuration uses the Vanniktech Maven Publish plugin, which
integrates with Maven Central Portal and configures sources, Dokka javadoc,
POM metadata and signing.

Recommended environment variables:

```bash
export ORG_GRADLE_PROJECT_mavenCentralUsername="<central-portal-token-username>"
export ORG_GRADLE_PROJECT_mavenCentralPassword="<central-portal-token-password>"
export ORG_GRADLE_PROJECT_signingInMemoryKey="$(cat private-key.asc)"
export ORG_GRADLE_PROJECT_signingInMemoryKeyPassword="<gpg-key-password>"
```

Upload all five modules to one user-managed Maven Central Portal deployment.
Keep the tasks in one Gradle invocation: the plugin's shared deployment service
can only aggregate projects that participate in the same build.

```bash
bash ./gradlew \
  :nativeui:publishToMavenCentral \
  :nativeui-debug:publishToMavenCentral \
  :nativeui-desktop-window:publishToMavenCentral \
  :nativeXIcons:publishToMavenCentral \
  :nativeTwemoji:publishToMavenCentral \
  --console plain --no-configuration-cache --max-workers=1
```

Use the Central Portal UI to inspect the complete deployment, then publish or
drop it according to the repository release policy. Do not split the modules
across several `publishAndReleaseToMavenCentral` invocations: that task requests
automatic release, so an earlier partial deployment cannot be rolled back if a
later module fails. If automatic release is explicitly required after all local
checks, invoke the five modules' `publishAndReleaseToMavenCentral` tasks together
in one Gradle command.

## Remote Consumer Verification

Only after Central Portal reports the deployment published, verify that each
root coordinate is publicly reachable. For example:

```bash
for artifact in nativeui nativeui-debug nativeui-desktop-window nativexicons nativetwemoji; do
  curl --fail --silent --show-error --output /dev/null \
    "https://repo.maven.apache.org/maven2/xyz/labmem/compose/${artifact}/0.4.0/${artifact}-0.4.0.pom"
done
```

The `2026-07-24` remote check returned HTTP 200 for all five roots:
`nativeui`, `nativeui-debug`, `nativeui-desktop-window`, `nativexicons` and
`nativetwemoji`.

Next, use a fresh external Kotlin Multiplatform consumer with repository
configuration such as the following. Do not include `mavenLocal()` for this
check, because it can hide a missing or malformed remote artifact.

```kotlin
repositories {
    google()
    mavenCentral()
}
```

Reuse the three-target source-set declaration and smoke composable from the
local verification section, then run the three target compilers and
`wasmJsBrowserDistribution`. This proves that remote Gradle metadata selects
the correct Desktop, Android and Wasm variants and that the published Wasm
KLIB propagates its NPM dependencies to a real browser bundle.

## Demo App Packaging

Build the demo app image and native installer for the current OS:

```bash
bash ./gradlew :desktopDemo:createDistributable --console plain --no-configuration-cache --max-workers=1
bash ./gradlew :desktopDemo:packageDistributionForCurrentOS --console plain --no-configuration-cache --max-workers=1
```

On the `2026-07-24` Linux final release run, both tasks passed. The app image
contains all five `0.4.0` library JARs, and `jpackage` produced:

```text
desktopDemo/build/compose/binaries/main/deb/nativeui-demo_0.4.0-1_amd64.deb
Package: nativeui-demo
Version: 0.4.0-1
Architecture: amd64
SHA-256: d86fd0101f74328a6f53574b1a5dcb4b882769b0ea57f8d5fdd46ab6b2cca6df
```

The shared demo packaging configuration declares `.dmg`, `.msi` and `.deb`.
Compose Desktop and `jpackage` still require native installers to be built on
their matching OS. Linux environments with RPM-capable `jpackage` can opt in to
RPM output:

```bash
bash ./gradlew :desktopDemo:packageRpm -PnativeuiDemoEnableRpm=true --console plain --no-configuration-cache --max-workers=1
```

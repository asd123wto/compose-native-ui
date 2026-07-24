# NativeUI v0.1 Release Checklist

Date: 2026-07-04
Component version: `v0.1` (`0.1.0`)

## Release Readiness

The component set is basically complete for the current Compose Desktop v0.1
scope. The demo menu no longer contains unfinished component placeholders.
Equation, config-consumer, legacy-grid and legacy-transfer are documented
scope decisions rather than unimplemented v0.1 work.

## Completed For v0.1

- `nativeui` exposes `NativeUiVersion.VERSION = "0.1.0"` and `DISPLAY_VERSION = "v0.1"`.
- `nativeui` Gradle metadata sets `group = "xyz.labmem.compose"` and `version = "0.1.0"`.
- Maven publishing is configured for `xyz.labmem.compose:nativeui:0.1.0` with Apache-2.0 POM metadata.
- The demo sidebar and overview page display the current component version from `NativeUiVersion`.
- Dokka is configured for the `nativeui` module with Dokka Gradle plugin V2.
- Public top-level NativeUI class-like API declarations have Dokka `@author ltty` tags.
- `README.md` is the Chinese default project overview, and `README-en.md` keeps the English overview.
- `docs/AI_USAGE_GUIDE.md` gives downstream AI agents direct usage rules and examples.
- `docs/COMPONENT_AUDIT_2026-07-04.md` records the full component semantic audit.

## Required Before Publishing Outside This Repo

- Verify and claim the `xyz.labmem.compose` namespace in Maven Central Portal.
- Create Maven Central Portal token credentials for CI or local release.
- Generate and publish a GPG signing key, then provide it to Gradle as in-memory signing properties.
- Confirm the public POM URL, SCM URL and developer metadata before the first public release.
- Add a `CHANGELOG.md` entry for `0.1.0`.
- Tag the release after verification, for example `nativeui-v0.1.0`.
- Decide whether generated Dokka HTML should be published as a site artifact or only generated locally.
- Add automated screenshot or visual regression coverage for high-risk visual components.
- Expand tests for early foundational components such as Button, Input, Menu, Tabs, Scrollbar, Tooltip and Popover.
- Review Dokka output for unresolved Compose types shown as `<Error class: unknown class>` and add external documentation links or Dokka classpath tuning if needed.

## Verification Commands

Run sequentially to avoid Kotlin/Gradle cache locks:

```bash
bash ./gradlew :nativeui:compileKotlinDesktop --console plain
bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain
bash ./gradlew :nativeui:dokkaGenerate --console plain
bash ./gradlew :nativeui:publishToMavenLocal --console plain
bash ./gradlew desktopTest --console plain
git diff --check
```

`dokkaGenerate` currently needs Gradle to run on JDK 21. The component modules
compile with Kotlin's configured JVM toolchain, but Dokka 2.0's descriptor
analysis fails on this machine's JDK 25 version string.

## Known v0.1 Deviations

- Equation is intentionally not implemented until a Compose-native formula
  renderer can preserve selection/copy behavior acceptably.
- DataTable keeps `virtualScrollX` / `virtualScrollHeader` as compatibility
  parameters, but horizontal virtual column clipping is not implemented.
- Config Provider does not expose DOM class and detached-node semantics that
  only make sense in browsers.
- Anchor, Affix, BackTop and Infinite Scroll use explicit Compose scroll state
  instead of DOM selectors or browser hash lookup.
- External links use `NativeDesktopLinks` instead of browser anchors.

## Acceptance Notes

- Treat demo API tables as the first human-readable API reference.
- Treat Dokka output as the generated signature reference.
- Treat `docs/AI_USAGE_GUIDE.md` as the recommended machine-readable usage guide
  for AI-assisted downstream development.

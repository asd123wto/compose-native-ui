# NativeUI Compose Desktop

NativeUI 是一个面向 Compose Desktop 的组件库，目标是在桌面端复刻 Naive UI 的组件语义、视觉语言和文档体验。当前组件库版本为 `v0.1`。

[English README](README-en.md)

## Demo预览

![NativeUI 浅色主题预览](/rmimg/compose-nativeui-light.png)

![NativeUI 深色主题预览](rmimg/compose-nativeui-black.png)

## 模块

- `nativeui`：组件库主体，包含组件实现、主题 token、默认 i18n 和桌面通用工具。
- `nativeXIcons`：xicons 资源包，供 demo 与组件示例使用。
- `nativeTwemoji`：Twemoji 资源包。
- `demo`：交互式文档应用，包含组件示例、API 表和中英文文案。

## 当前状态

`v0.1` 在当前 Compose Desktop 范围内已经基本完成。demo 菜单覆盖了本项目选择接入的现代 Naive UI 组件集合。

当前没有独立接入的 Naive 入口：

- `Equation`：暂不实现。KaTeX DOM/HTML 的选择、复制和 CSS 兼容语义难以在 Compose Desktop 中等价还原。
- `config-consumer`：语义并入 Config Provider 与本地配置 API。
- `legacy-grid`、`legacy-transfer`：属于 Naive 旧兼容入口，不纳入 v0.1 现代组件面。

组件用法、API 和 Compose 差异说明以 demo 组件页与 Dokka API 文档为准。

## 环境要求

`v0.1.0` 发布物使用以下环境构建并验证：

| 项目 | 版本 |
| --- | --- |
| Kotlin | `2.2.20` |
| Compose Multiplatform | `1.11.0` |
| JVM / JDK | `21` |
| Gradle Wrapper | `9.4.1` |

建议下游 Compose Desktop 项目使用不低于上述版本的 Kotlin、Compose Multiplatform 和 JDK。由于 Kotlin Multiplatform artifact 带有 Kotlin metadata，过低的 Kotlin 编译器版本可能无法解析依赖。

## 快速开始

发布到 Maven Central 后，在 Gradle 项目中添加仓库和组件依赖：

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("xyz.labmem.compose:nativeui:0.1.0")
    implementation("xyz.labmem.compose:nativexicons:0.1.0") // 可选：xicons 资源
    implementation("xyz.labmem.compose:nativetwemoji:0.1.0") // 可选：Twemoji 资源
}
```

在本仓库内开发 demo 或组件时，也可以继续使用 `implementation(project(":nativeui"))`。

`nativeui`、`nativexicons` 和 `nativetwemoji` 都是独立发布的 Kotlin Multiplatform 坐标。Compose Desktop 项目依赖根坐标即可，Gradle 会自动选择对应的 `*-desktop` 变体。

应用入口建议包一层 `NativeTheme` 或 `NativeConfigProvider`：

```kotlin
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeButtonType
import xyz.labmem.compose.nativeui.theme.NativeTheme

NativeTheme {
    NativeButton(
        text = "保存",
        type = NativeButtonType.Primary,
        onClick = { /* save */ },
    )
}
```

读取当前组件版本：

```kotlin
import xyz.labmem.compose.nativeui.core.NativeUiVersion

println(NativeUiVersion.DISPLAY_VERSION) // v0.1
```

## 文档

启动 demo：

```bash
bash ./gradlew :demo:run --console plain
```

打包 demo 安装包：

```bash
bash ./gradlew :demo:packageDistributionForCurrentOS --console plain
```

Compose Desktop 原生安装包需要在对应系统上构建：Linux 生成 `.deb`，Windows 生成 `.msi`，macOS 生成 `.dmg`。支持 RPM 的 Linux 环境可以额外传入 `-PnativeuiDemoEnableRpm=true` 生成 `.rpm`。

生成 `nativeui` 的 Dokka API 文档：

```bash
bash ./gradlew :nativeui:dokkaGenerate --console plain
```

HTML 输出位置：

```text
nativeui/build/dokka/html/index.html
```

本机生成 Dokka 需要使用 JDK 21。项目编译使用 Gradle/Kotlin 配置的 JVM toolchain，但 Dokka 当前的 Kotlin 分析流程不能解析本机 JDK 25 的版本字符串。

## 给 AI 使用的文档

下游项目如果希望让 AI 准确使用 NativeUI，请优先把 [docs/AI_USAGE_GUIDE.md](docs/AI_USAGE_GUIDE.md) 提供给 AI。它是机器可读的上手指南，集中说明了导入方式、主题、状态模式、controller API、弹层/滚动/路由规则和 Compose 与浏览器语义差异。

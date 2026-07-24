# NativeUI Compose Development Baseline

本文件是本项目的开发基准。每次开始组件开发、修复或文档补齐前，先阅读本文件，再阅读 `docs/DEVELOPMENT_MEMORY.md`。

## 项目定位

本项目目标是做 Compose Multiplatform 版的 Naive UI 风格工具组件库，而不是简单翻译 Vue 代码。v3 开始以 Desktop、Android、Web/Wasm 全平台适配为方向，Desktop 仍是最完整的基线目标。

- `nativeXIcons`: 图标库，负责 xicons 资源、运行时加载与打包。
- `nativeui`: UI 组件库，负责组件实现、主题 token、i18n、通用底座。
- `desktopDemo`: 原 demo 模块重命名后的桌面演示文档应用，负责桌面端组件文档、示例、API 表和中英文文案。
- 后续 v3 适配完成后新增 `androidDemo` 与 `webDemo`，不要把桌面打包、托盘、AWT 能力放入这两个 demo。
- Naive UI 本地参考项目优先使用 `/mnt/public/project/github/naive-ui`；当前开发机实际可用路径为 `/mnt/code/project/github/naive-ui`，如果前者不存在则使用后者。

## 开发前流程

1. 先检查当前工作区状态，确认是否存在用户未提交改动；不得覆盖、回退、格式化无关改动。
2. 先读本文件和 `docs/DEVELOPMENT_MEMORY.md`，确认本次组件涉及的已有约定。
3. 先细读 Naive UI 本地源码与文档，再设计 Compose 实现：
   - `src/<component>/src/**`: 组件逻辑、props、事件、slots、context。
   - `src/<component>/styles/**`: light、dark、common token。
   - `src/<component>/src/styles/**`: CSSR 结构、状态选择器、动画。
   - `src/<component>/demos/zhCN/**` 与 `src/<component>/demos/enUS/**`: 官方示例顺序与用法。
   - `src/<component>/demos/*/index.demo-entry.md`: API、Slots、Methods、注意事项。
   - `src/<component>/tests/**`: 关键行为边界。
4. 再读本项目对应实现：
   - `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/Native<Component>.kt`
   - `nativeui/src/commonMain/kotlin/xyz/labmem/nativeui/theme/**`
   - `nativeui/src/commonMain/composeResources/files/i18n/*.json`
   - `desktopDemo/src/desktopMain/kotlin/xyz/labmem/compose/nativeui/demo/<Component>DocPage.kt`
   - `demoShared/src/commonMain/composeResources/files/demo/i18n/*.json`
5. 开始落码前先明确差异：Naive 行为、Compose 可实现方式、不可等价点、是否需要补底层组件。

## 实现原则

- 严禁敷衍式交付：不得用“最小可用版”“先占位”“大概像”替代完整对齐。本项目目标是完整、功能齐全、风格统一的 Compose 版 Naive UI 组件库和文档系统；任何组件、demo、API、i18n、测试和说明都必须按统一基准认真完成。任务很大或一次做不完时，可以拆分批次，但每一批都必须有清晰边界、完整验收和真实完成度；不以节省上下文、时间或调用成本为理由降低质量。
- 样式、动画、交互、默认行为以本地 Naive UI 为准；Compose 做不到完全等价时，保留最小偏差，并在最终说明和必要文档中写清楚。
- 组件功能优先按Naive UI语义复刻，若Compose无法复刻web浏览器特性，思考一下Compose能否做出行为一致或差不多的新思路并提出
- 优先复用已完成底层能力，如主题 token、`NativeSize`、`NativeStatus`、输入底座、弹层、滚动条、过渡、按钮、表单、消息等。
- 如果底层组件不足，先修补底层，再替换业务组件内部实现。
- 只有在同类组件完成足够 Naive 对比，并出现真实复用收益后，才抽象复杂底座。抽象必须保持最小 API 面，并补回编译验证。
- 组件内部颜色、尺寸、动效优先来自 `NativeThemeDefaults.palette`、`semantic`、`motion`、`metrics`、component tokens 和 component defaults，避免散落魔法值。
- 状态优先级统一按 `disabled > focused > status > hover > default` 思考；可点击控件需要覆盖 hover、press、release、disabled。
- 输入类和弹层类组件优先提供受控 API；需要命令式能力时使用 controller，例如 focus、blur、clear、open、close。
- Vue props 映射为 Kotlin 参数；Vue slots 映射为 `@Composable` lambda；Vue methods 映射为 controller 或 state holder；DOM 专属参数只能作为兼容 no-op，并在 API 文档说明。
- 注释只写必要信息：Compose 偏差、Naive 兼容 no-op、复杂算法或非显然状态机。不要写解释语法的空注释。

## Demo 与文档原则

- demo 页面以 Naive UI 官方示例顺序为主，除非 Compose 限制要求调整。
- 每个用法独立 `DocDemoCardSpec`，包含中文说明、可交互示例、可查看示例代码。
- 示例代码必须能代表真实 API，不得展示已经废弃或临时兼容参数作为首选用法。
- 每个组件页至少包含：
  - 页面标题和 subtitle。
  - `组件示例` 区。
  - Props/API 表。
  - 事件、Methods、Slots 或 controller 能力表；没有时明确不需要。
  - 至少一个跨组件协同示例，优先复用已完成组件。
- 文档内容与组件签名必须同次更新，禁止 API 表和真实参数漂移。
- demo 文案要补 i18n。组件默认文案放在 `nativeui` 语言包；demo、导航、示例和 API 文案放在 `demo` 语言包。

## 验收基线

组件改动完成时按六项验收：

1. UI 组件完成度：默认值、尺寸、状态、主题、动效、键盘/鼠标交互与 Naive 对齐。
2. demo 文档页和 Naive UI 对齐度：官方示例顺序、覆盖面、说明、注意事项对齐。
3. 示例代码完整度：每个示例有可查看代码，代码能体现推荐 API。
4. 代码注释：必要偏差与复杂逻辑有注释，无无效注释。
5. API 完整度：Props、Events、Slots、Methods/controller、类型默认值覆盖；Web 专属能力说明偏差。
6. i18n 补齐：组件默认文案与 demo 文案都有 zh-CN / en-US。

## 验证要求

- 组件逻辑改动至少运行相关模块编译。常用命令：
  - `./gradlew.bat :nativeui:compileKotlinDesktop --console plain`
  - `./gradlew.bat :desktopDemo:compileKotlinDesktop --console plain`
  - `./gradlew.bat compileKotlinDesktop --rerun-tasks --console plain`
- 有测试覆盖的 shared 行为需要运行对应测试或补测试。
- demo 或前端可视行为有明显改动时，启动 demo 做人工核对；无法运行时在最终说明原因。

## 交付说明

最终回复必须说明：

- 本次改动范围。
- Naive UI 对照来源。
- 已验证命令。
- 已知偏差或未完成项。

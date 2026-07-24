# NativeUI Compose Development Memory

本文件记录项目事实、已知约定和后续开发记忆。每次完成组件级开发后，如发现新的底层规律、Naive 偏差、API 取舍或验证结论，应更新本文件。

## 2026-07-17 Card 可滚动内容自适应高度修复

- 对照 Naive UI 2.44.1 `card-content { flex: 1 }` 与 Scrollbar `max-height` 语义，`contentHeight` 必须作为内容视口上限：短内容按固有高度收缩，只有内容溢出时才占满上限并滚动。
- Compose 侧根因是 `NativeScrollbar` 内部滚动视口使用 `fillMaxSize()`，它会把外部 `heightIn(max=...)` 的最大约束反向变成固定高度。视口改为只 `fillMaxWidth()`；调用方显式固定高度或父级给出精确高度时仍会占满，最大高度场景则可以按内容收缩。
- `NativeModalTest.scrollableCardWrapsShortContentBelowMaximumHeight` 覆盖短内容不被拉满；原有低高度长内容测试继续覆盖溢出滚动和 Footer 固定。

## 2026-07-17 Card 部件 Modifier 链与 Parent Modal 回归修复

- 根因不是 Modal 调用参数，而是 `NativeCard.cardPartTarget()` 在追加 0.4 部件检查与交互能力时，把部件 bounds/hover 节点放在调用方布局和手势 Modifier 之前；隐式 extension receiver 又让 inspection Modifier 携带了原链，导致组合顺序不透明且真实 Modal 路径中的 Header 拖拽和 Content 权重没有生效。
- 该缺陷会同时影响 Modal Card Header 上的 `nativeModalDraggable` 和滚动 Content 上的 `weight(1f)`；因此表现为标题栏无法拖动，低高度时内容按期望高度占满后把 Footer 挤出 Panel 裁切区。
- `cardPartTarget()` 现在显式创建纯 inspection Modifier，并固定按“调用方 Modifier -> 部件 bounds/hover -> inspection”追加；即使部件未启用交互追踪，也会保留原 Modifier 后再追加 inspection，且不会重复布局或手势节点。
- 新增完整 `NativeModal(preset=Card, mountTarget=Parent)` Desktop 回归：在 280dp 有界父容器中传入 520dp 内容视口和长内容，断言 Header/Footer 可见、内容收缩、Footer 位于 Panel 内，并模拟标题栏鼠标拖拽断言 Panel 坐标移动。
- 原有孤立 Card 低高度测试继续保留，分别覆盖底层布局和真实 Modal 调用链。`:nativeui:desktopTest` 全量通过，Android/Desktop/Wasm `publishToMavenLocal` 通过。

## 2026-07-17 Card 可滚动内容低高度约束修复

- 对照 Naive UI `card-content { flex: 1 }` 的布局语义，修复 `NativeCard(contentScrollable = true)` 在父级高度受限时仍强制占用 `contentHeight`、把 Footer 裁出卡片边界的问题。
- 可滚动内容现在作为 Card Column 的可收缩权重区域，`contentHeight` 表示期望的最大视口高度；Header 和 Footer 先保留自身高度，只有内容区吸收剩余空间并滚动。
- 新增 `NativeModalTest.scrollableCardKeepsFooterInsideShortHeightConstraint`，在 248dp 高度约束、420dp 期望内容高度和 500dp 长内容下验证滚动视口收缩且 Footer 保持可见。
- `:nativeui:desktopTest` 全量通过；修复只调整 NativeCard 公共布局，不在 Modal 或业务调用方重复计算窗口高度。

## 2026-05-21 初始项目分析

### 本地参考

- Naive UI 参考路径：`/run/media/ltty/public/project/github/naive-ui`。
- `package.json` 显示参考版本为 `naive-ui@2.44.1`。
- 组件参考结构通常为：
  - `src/<component>/src/*.tsx`: 组件主逻辑、props、事件、slots、context。
  - `src/<component>/styles/*.ts`: light、dark、common token。
  - `src/<component>/src/styles/*.cssr.ts`: CSSR、状态选择器、过渡细节。
  - `src/<component>/demos/zhCN/*.demo.vue` 与 `src/<component>/demos/enUS/*.demo.vue`: 官方示例。
  - `src/<component>/demos/*/index.demo-entry.md`: 示例顺序、API、Slots、Methods、注意事项。
  - `src/<component>/tests/**`: 行为边界与快照。

### 当前模块

- Gradle 模块：
  - `:nativeXIcons`
  - `:nativeTwemoji`
  - `:nativeui`
  - `:demoShared`
  - `:desktopDemo`
  - `:androidDemo`
  - `:webDemo`
- 技术栈：
  - Kotlin `2.3.20`（v3 Web/Wasm target 需要；v0.2 发布记忆仍保留在后文历史记录）
  - Compose Plugin `1.11.0`
  - Compose Multiplatform Desktop / Android / Web(Wasm) 方向，当前组件实现仍以 Desktop 为基线逐步迁移
  - Coroutines `1.11.0`
  - JVM toolchain `21`
- 当前工作区已在非 NTFS 盘上，Gradle 编译、测试和发布验证应直接在仓库根目录执行。后文 `/tmp/nativeui-v3-work` 记录只是历史上规避 NTFS 清理卡顿的方案，不再作为当前默认流程。

### nativeui 现状

- 组件公共实现已经迁入 `nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/components/`，Desktop / Android / Wasm 差异通过 `desktopMain`、`androidMain`、`wasmJsMain` 的 expect/actual runtime 承接。
- 主题入口是 `NativeTheme` / `NativeConfigProvider`。
- 主题模型在 `nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/theme/`：
  - `NativeThemeModels.kt`: palette、metrics、motion、component tokens。
  - `NativeThemeTokenBuilders.kt`: 各组件 token 构建。
  - `NativeConfig.kt`: overrides、component defaults、locale。
- 通用类型在 `nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/core/NativeCommon.kt`：
  - `NativeSize`: `Tiny / Small / Medium / Large`
  - `NativeCardSize`
  - `NativeStatus`: `Default / Success / Warning / Error`
  - `NativeFieldSlots`
  - `rememberNativeDeferredCommit`
- 平台能力统一走 core/runtime 底座，例如外链、指针事件、图片解码、上传文件、系统通知和平台阴影；不要在 common 组件内直接导入 JVM/AWT、Android Context 或浏览器 DOM API。
- 组件默认文案在 `nativeui/src/commonMain/composeResources/files/i18n/zh-CN.json` 和 `en-US.json`。

### demo 现状

- `desktopDemo` 仍承载完整文档页、示例代码、API 表和 demo i18n；`demoShared` 当前只提供 Android/Web 可复用的轻量跨端演示壳 `CrossPlatformDemoApp`，用于验证 common 组件在非 Desktop target 的基础渲染。
- 桌面 demo 入口主要在 `desktopDemo/src/desktopMain/kotlin/xyz/labmem/compose/nativeui/demo/RebuiltApp.kt`。
- 文档公共组件在 `desktopDemo/src/desktopMain/kotlin/xyz/labmem/compose/nativeui/demo/DocPageCommon.kt`，常用结构：
  - `DocLazyPage`
  - `DocPageHeader`
  - `DocSection`
  - `DocCardGrid` / `DocCardColumn`
  - `DocDemoCardSpec`
  - `DocApiSection`
- demo 文案机制在 `DemoL10n.kt`：
  - `demoText` 用源文案生成 key，并根据当前 locale fallback。
  - `demoMessage` 读取显式 key。
  - `ProvideDemoPageKey` 给页面标题和 subtitle 提供页面 key。
- demo 语言包在 `demoShared/src/commonMain/composeResources/files/demo/i18n/zh-CN.json` 和 `en-US.json`。
- 侧边栏已经按 Naive UI 组件分类预留大量组件，未实现项通过 `available = false` 标记。

### nativeXIcons 现状

- 图标资源在 `nativeXIcons/src/desktopMain/resources/xicons/`。
- `nativeXIcons/build.gradle.kts` 会将完整 xicons 资源打为 `xicons-bundle.zip`，并生成 metadata。
- `NativeXIconsBootstrap.kt` 和 `NativeXIcons.kt` 负责运行时接入。

### nativeTwemoji 现状

- Twemoji 风格插画资源在 `nativeTwemoji/src/desktopMain/resources/twemoji/svg/`，来自本地 `/run/media/ltty/public/project/github/twemoji-master/assets/svg` 全量 SVG；manifest key 格式为 `twemoji:<codepoint>`。
- `nativeTwemoji/build.gradle.kts` 会将资源打为 `twemoji-bundle.zip`，并生成 metadata，结构和 `nativeXIcons` 对齐。
- `NativeTwemojiBootstrap.kt` 和 `NativeTwemoji.kt` 负责运行时接入；`NativeTwemoji.codepoint(codepoint)` 可按 codepoint 取任意 twemoji，`NativeTwemoji.resultStatus(code)` 可按 HTTP 状态码取 Result 插画别名。

### 已实现或已接入组件快照

demo 当前已接入大量页面，包含 Button、Card、Dropdown、Icon、Input、Input Number、Input OTP、Auto Complete、Cascader、Color Picker、Date Picker、Dynamic Input、Dynamic Tags、Form、Mention、Radio、Rate、Select、Slider、Switch、Time Picker、Transfer、Tree Select、Upload、Image、Tree、Tabs、Menu、Message、Notification、Dialog、Skeleton、Spin、Flex、Grid、Layout、Space、Split、Config Provider、Element、Global Style、Collapse Transition、Discrete API、Scrollbar、Virtual List 等。

### 工作区注意事项

- 初始检查时 `git status --short` 曾报告以下文件有改动：
  - `demo/src/desktopMain/kotlin/xyz/labmem/nativeui/demo/FormDocPage.kt`
  - `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeForm.kt`
  - `nativeui/src/desktopTest/kotlin/xyz/labmem/nativeui/components/NativeFormValidationTest.kt`
- 随后复核 `git diff --name-only` 为空，说明这些文件当前没有实际 diff；后续开发仍然必须先检查工作区，不得覆盖用户改动。
- 当前 PowerShell 输出中部分中文文件显示为乱码，包括 README、部分 i18n JSON 和 `NativeStandards.kt`。不要在无关任务中批量修复编码；涉及 i18n 时应验证文件实际编码和 JSON 有效性，再做最小修改。
- 根目录 README 内容看起来与当前三模块事实不完全同步，后续如做项目介绍类任务可单独修订。

## Compose 映射记忆

- Vue `props` 对应 Kotlin composable 参数；Naive kebab-case 在 Compose API 中用 lowerCamelCase。
- Vue `slots` 对应 `@Composable` lambda。
- Vue render prop 优先映射为 `@Composable` lambda，而不是保留 render 命名。
- Vue methods 优先映射为 controller 或 host state，例如 input controller、message host state。
- DOM/浏览器专属能力，例如 `tag`、`attr-type`、teleport、CSS class/style，Compose Desktop 中只能保留兼容参数或替代能力，必须文档化 no-op 或偏差。
- 弹层、菜单、tooltip、select 类组件优先复用现有 popup layer、scrollbar、transition，不应每个组件各自实现一套浮层定位。
- 输入类组件优先复用输入底座、field slots、size/status/defaults、form item 协作。

## 组件开发调查清单

每做一个组件先记录以下信息：

- Naive UI props、events、slots、methods、默认值。
- Naive UI 示例顺序和官方描述。
- light/dark token 与 CSSR 状态选择器。
- 与 Form、Config Provider、Locale、Theme、Size 的集成点。
- 本项目是否已有可复用底座。
- Compose 不可等价点和替代实现。
- 本次需要补齐的 demo API 表和 i18n key。

## 后续更新规则

- 如果引入新的公共底座，在本文件新增“底座记忆”，说明适用组件、API 面和不要滥用的边界。
- 如果发现 Naive UI 与 Compose 的系统性差异，在本文件新增“偏差记忆”。
- 如果修复编码、i18n、主题 token 或 demo 结构类问题，在本文件记录验证方式。

## 2026-05-21 基准修复记录

- 已新增 `demo/src/desktopTest/kotlin/xyz/labmem/nativeui/demo/DemoI18nParityTest.kt`，扫描 demo Kotlin 源码中的字面量 `demoText` / `demoStaticText`，按运行时 FNV-1a 规则生成 `demo.text.*` key，并校验 `zh-CN.json` 与 `en-US.json` 都包含对应条目。
- 新增 demo 文案时必须同步补齐两份 demo 语言包；否则 `./gradlew.bat :demo:desktopTest --console plain` 会失败。
- Empty、Ellipsis、Tooltip 已从侧边栏未开放状态提升为可访问文档页；页面文件为 `EmptyEllipsisTooltipDocPages.kt`，示例区必须按对应 Naive UI 官方 demo 顺序对齐，并保留 API 表。
- 本轮未修改组件样式动画；只修复 demo 文档接入、示例 API、i18n 和测试基线。

## 2026-05-21 Ellipsis / Tooltip 纠偏记录

- 仅把已有组件接入侧边栏并补最小 demo 页不满足基准；即使组件实现已存在，也必须先按 `D:\project\mine\naive-ui-ref\src\<component>\demos\zhCN\index.demo-entry.md` 的官方 demo 列表逐项对齐。
- Ellipsis 官方 demo 顺序为 basic、line-clamp、expand-trigger、custom-tooltip、performant-ellipsis；Compose 侧已补 `lineClamp`、`NativeEllipsisExpandTrigger.Click`、`tooltipContent`、`NativePerformantEllipsis` 兼容入口。
- Tooltip 官方 demo 顺序为 basic、trigger、event、placement、body-style、arrow；文档示例区只放这 6 个非 debug 示例，不额外加入自定义内容、禁用或跨组件协同示例；按钮使用默认 `NativeButton` 形态。Compose 侧已补 `NativeTooltipTrigger` 和 12 个 `NativeTooltipPlacement` 枚举项，body-style 官方示例对应 `maxWidth`。
- `NativePerformantEllipsis` 在 Compose 侧复用 `NativeEllipsis`，不是 Vue 版的延迟挂载优化；这是 Compose 实现差异，必须在 API 文档中说明。

## 2026-05-22 Ellipsis / Tooltip 底座修复记录

- `NativeEllipsis` 多行省略主路径改为 Compose `TextOverflow.Ellipsis`，不再手动截断和拼接 `...`；展开状态只切换 `maxLines`，更接近 Naive UI 由布局引擎负责省略的策略。
- `expandTrigger = Click` 且设置 `lineClamp` 时，Compose 侧保持手型鼠标与点击能力；tooltip 仍只在实际溢出且未展开时显示。
- `NativePopupLayer` 新增 `hiddenScale` 参数和实际 placement 回调；`NativeFollowerPositionProvider` 翻转后会回传最终方向，供 tooltip 箭头方向与 transform-origin 使用。
- `NativeTooltip` 对齐 Popover/Tooltip 关键行为：新增 `Focus` trigger，hover 默认 `delayMillis = 100`、`durationMillis = 100`、`keepAliveOnHover = true`，click 改为 release 后切换，进出场按 Naive 近似使用 `.85 -> 1` scale + fade、150ms。
- `NativeTooltip` 字符串重载改用主题 tooltip 文本色，面板背景和边框使用现有 slider tooltip semantic token；这仍是当前主题模型下的复用方案，后续若抽象 Popover token，应再迁移。

## 2026-05-25 Time Picker hover 修复记录

- Naive UI Time Picker 列项 hover / active 背景使用 `itemColorHover`，来自 common `hoverColor`；Compose 侧应复用当前下拉语义的 `NativeThemeDefaults.semantic.select.optionHover`。
- Compose `animateColorAsState` 从 `Color.Transparent` 动画到浅色 hover 背景时，会从透明黑插值，可能在鼠标 hover 初期出现偏深灰闪烁。需要用目标 hover 色的 `copy(alpha = 0f)` 作为静止态，保持 RGB 一致，只动画 alpha。
- Time Picker 第一列为对齐 Naive 保留额外 4dp 宽度与左内缩；Compose 侧文字需要跟 hover 背景盒使用同一个 `Alignment.Center`，否则分、秒列因右侧内缩会比小时列显得偏右。
- 本次判断该问题是 `NativeTimePicker` 列项背景动画的局部问题，不是 `NativeInternalSelectMenu`、`NativeSelect` 或 `NativePickerColumnFrame` 的统一下拉底座问题。
- 横向排查时确认 `Dropdown` / `Menu` 已使用 hover 色的 `alpha = 0f` 作为静止态；`Select` / `Cascader` / `InternalSelectMenu` 为直接切换 `optionHover`，没有透明黑插值问题。
- `NativeDatePicker` 面板滚动项和日期单元之前使用 `palette.cardAlt` 作为 hover 背景，偏离 Naive Date Picker 的 `itemColorHover = hoverColor`；已改为 `NativeThemeDefaults.semantic.select.optionHover`，与 Time Picker / Select 系下拉项保持一致。

## 2026-05-26 DatePicker / Select / Upload 对齐记录

- Naive UI DatePicker `input-readonly` 默认值为 `false`。Compose Desktop 有实体键盘输入语义，不能把该参数长期作为 no-op；`NativeDatePicker` 默认应保持 `false`，触发器在非只读时允许输入展示格式文本，并通过 Enter 或失焦提交。
- Naive UI Select `keyboard` 默认值为 `true`。Compose 侧已有键盘处理时，必须暴露同名开关；关闭后不响应方向键、Enter、Space、Esc，也不把非过滤触发器设为可键盘 focus。
- `NativeSemanticTokens` 中已有的组件 token 必须在 `NativeComponentThemeOverrides`、override merge 和 semantic applyOverrides 三处同时接入；本轮补齐了 Upload token override。
- Select 的 `virtualScroll` 实际还会因 `renderLabel` / `renderOption` 自定义渲染关闭，这是 Compose 无法稳定预估自定义 Composable 行高的限制，demo API 文档必须写清楚。
- Select 保留原 `NativeSelect` 的 `String` API 以免破坏既有调用；Naive UI 的 `string | number` value 语义通过 `NativeTypedSelect<T : Any>` 补齐，内部把 String / Number 映射为稳定 key 后复用 `NativeSelect` 渲染与交互，不把回调整体退化为 `Any?`。typed value 必须是 String 或 Number，符合 Naive SelectOption value 的范围。

## 2026-06-08 Form 对齐记录

- Naive UI `n-form` 与 `n-form-item` 都暴露 `invalidateLabelWidth()`。Compose 侧 `NativeFormController.invalidateLabelWidth()` 不能只清空缓存，还需要让已注册 FormItem 重新上报当前 label 宽度，否则 `labelWidth = Auto` 会短暂归零且无法在内容未变时恢复。
- `NativeFormItemController` 也应暴露 `invalidateLabelWidth()`，用于单项动态 label 场景，对齐 Naive FormItem / FormItemGi methods。
- `NativeFormItem.required` 对照 Naive 源码是 merged required mark 的兼容能力，不应单独生成校验规则；校验仍应来自 `rule` / `rules`。
- Naive `Form` 的 `onSubmit` 来自 HTML `<form>` submit 事件，Compose Desktop 没有 DOM submit 语义；当前不暴露同名假参数，demo/API 应明确推荐通过按钮或快捷键调用 `NativeFormController.validate()`。
- Form demo 的“查看代码”应展示 `model` / `rules` / `controller` / `NativeFormItem` 的真实组合方式，不能只截取一个 rule 或单个 item，否则不符合项目“示例代码代表真实 API”的基准。
- Naive Form 左置官方 demo 对 `n-form` 设置 `maxWidth: '640px'`，Compose demo 侧应给左置表单稳定宽度，并让输入类 demo helper 在 FormItem blank 区域 `fillMaxWidth()`；否则在文档卡片的测量约束下内容区可能被压成极窄列，出现文字逐字换行。
- `labelWidth = Auto` + `requireMarkPlacement = RightHanging` 测量 label 时，未拿到最终 label 宽度前不能让星号前的文本盒 `weight(1f)` 撑满整行；否则 auto label 宽度会被误报成 Form 总宽，右侧 blank 区域被挤成极窄列。只有已解析固定/自动宽度或需要填满 label 宽度时才使用 weight。
- Naive Transfer 通过 `useFormItem` 在 value 更新后触发 `nTriggerFormInput()` / `nTriggerFormChange()`；Compose `NativeTransfer` 已通过 `rememberNativeFormFieldState` 触发 input/change。Transfer required 校验依赖 Form 规则 `type = "array"` + `required = true`，空列表应失败、非空列表通过。
- Naive FormItem 不会把 `path` 自动渲染成 label；`path` 只负责 model/rules 定位。Compose 侧也不能从 `path` / `rulePath` 推导 label，否则 nested FormItemGi 会显示 `path1` / `path2` 并把左置表单布局挤乱。无 label 的 top FormItem 在 `showLabel = true` 时仍保留 label 行占位，用来对齐 inline 表单里的按钮项。
- Naive Button 的 wave 是视觉绘制效果，不参与按钮盒模型；Compose `NativeButton` 不能用外层 padding 预留 wave 空间，否则按钮在 Form inline、InputGroup、普通横排里都会比 Input 高，造成“输入框和按钮不平齐”。需要在绘制阶段控制 wave spread，而不是改变测量高度。
- Naive Form left + `require-mark-placement="right-hanging"` 在非必填项会渲染不可见 asterisk placeholder，占位但不可见；Compose 侧不能画一个 0 宽的红色 Text，否则 Switch、Slider、Nested Path 等无 required 规则的 label 会出现红星掉到下一行的错觉。label 文本行高按 CSSR `line-height: 1.25` 收紧。
- `NativeButton` 放入 `NativeFormItem` 时必须继承 FormItem 的 disabled；否则 Upload 自定义 trigger、inline 表单按钮等会在 Form disabled 时仍保留 hover、press 和手型指针。显式 `disabled = true` 与 Form disabled 都应进入同一个 `enabledNow` 判定。
- Naive Upload 的 trigger 外层统一处理 disabled/maxReached；Compose `NativeUpload(trigger = { open -> ... })` 由于把 open 回调交给 slot，需要额外把 Upload 的 disabled/maxReached 通过 `LocalNativeFormItemState` 透给自定义 trigger 内容，让 slot 内的 `NativeButton` 等控件自然禁用。
- Naive FormItem 的 `rulePath` 只用于从外层 `rules` 取规则；它不会替代 `path` 成为 model 读取路径，也不会让没有 `path` 的 FormItem 参与整表 `Form.validate()`。Compose 侧也应保持 `path` 负责 model/注册，`rulePath ?: path` 只负责规则解析。
- Form demo 文档需要按 Naive 官方 15 个示例顺序提供可参考的完整 Compose 组合代码，并补齐 Form Props、FormItem Props、FormItemRule、FormValidateMessages、Methods、Slots、FormItemGi、录入组件协作和 Compose 差异说明；代码片段不能只展示孤立 rule 或单个 item。
- Naive `FormItemGi` 是 GridItem props 与 FormItem props 的合并，Compose 侧 `NativeFormItemGi` 也应保持和 `NativeFormItem` 一致的 `rule = NativeFormRule(...)` 单规则便利用法，不能只支持 `List<NativeFormRule>`。
- Form 这种 API 行较多的 demo 页不应依赖 `demoText(row.description)` 的动态 hash 回退；描述、示例标题/说明和 API 小节标题应使用显式 `demo.form.*` key，避免英文页遗漏翻译且测试无法扫描到动态字符串。

## 2026-06-08 Demo 文档滚动条记录

- demo 文档内容页需要显式使用 NativeUI 滚动条，而不是只依赖 Compose 原生滚动；Naive UI demo 工具和列表型组件普遍通过 `NScrollbar` / `NxScrollbar` 提供可见滚动轨道。
- demo 文档页 item 高度差异很大，`NativeLazyScrollbar` 不能只用可见项平均高度估算总高度。重型页面应通过 `estimatedItemSizeForContentType` 与 `itemContentType` 给 header、demo card、API section 等类型提供稳定高度估算，再用已测量 item 尺寸逐步收敛。
- DataTable 这类大量 demo 卡片页面适合使用 `DocLazyPage` + `NativeLazyScrollbar`，并给 LazyLayout cache window 设置有限 ahead/behind，避免 `ScrollState` 一次性组合全部卡片导致滚动卡顿。拖拽滚动条时应合并 `requestScrollToItem`，拖到顶部/底部要用真实 `scrollToItem` 硬落点；重型文档页应关闭 `liveScrollOnThumbDrag`，拖动时只更新拇指位置，释放时再精确滚动内容。
- 2026-06-24 复核：当前最适合复用这套优化的页面是 DataTable（已迁移）和 Form（15 个 demo、9 个 API section）。Button、Input、Layout、ConfigUtility、Menu、Message、Notification 等 demo 数量较多，是观察候选；如果出现滚动或拖拽卡顿，再迁移到 `DocLazyPage`。短页面、真实列表/表格组件内部滚动和需要内容实时跟随拇指的轻量 Lazy 列表，不应默认关闭 `liveScrollOnThumbDrag`。
- `RebuiltApp` 中少数普通 `verticalScroll` 文档页仍应绑定同一个 `ScrollState` 渲染 `NativeScrollStateVerticalScrollbar`，避免逐页复制滚动条逻辑。

## 2026-06-08 录入组件复核记录

- 录入组件问题修复前必须先区分“已确认 bug”和“测试缺口/潜在风险”。`NativeRate` 没有 `disabled` 不是 bug；Naive Rate 使用 `readonly` 阻止交互，并通过 `useFormItem` 继承 size/input/change，Compose 侧也应保持 `readonly` 语义。
- Naive Switch 在 `loading` 或 disabled 时 click / key handlers 会直接 return；Compose `NativeSwitch` 的 `interactive = !resolvedDisabled && !loading` 与之对齐，loading 下不切换不是 bug。
- Naive Mention 的 `prefix` 文档要求长度为 1；Compose 侧对多字符 prefix 做 `take(1)` 属于兼容取舍，不应作为组件 bug 修复。
- Naive Slider 通过 `useFormItem` 继承 FormItem size；Compose `NativeSlider` 必须把显式 `size` 交给 `rememberNativeFormFieldState`，再以 `formFieldState.size` 解析最终尺寸，否则 Form 内的 Slider 不会跟随表单尺寸。
- Naive Upload trigger 会同时受 disabled 和 `maxReached` 限制；Compose 自定义 trigger 已通过 `LocalNativeFormItemState` 透传禁用态，controller 的 `openOpenFileDialog()` 也必须在 disabled 或达到 `max` 时 no-op，避免绕过默认触发器。
- Naive Upload 暴露的 `clear()` 是命令式清空文件列表，不检查 disabled；Compose `NativeUploadController.clear()` 不应为了“禁用态不交互”而改成 disabled 下 no-op。
- `NativeColorPickerController` 是 Compose 扩展，Naive ColorPicker 没有同名 exposed methods；它应跟 Input/Select/Cascader 等 Compose controller 语义一致，`focus()`、`open()`、`clear()` 在 disabled 下不生效，避免禁用态被命令式入口改值。
- Naive DynamicTags 主要通过 `triggerDisabled` 阻止 disabled/maxReached 下打开输入；Compose 侧额外暴露 input slot scope 与 controller，因此 `submit()` / `deactivate()` 的确认入口也要在 disabled 或达到 `max` 时只关闭输入、不新增标签，避免外部命令式调用绕过触发器。

## 2026-06-09 Typography 接入记录

- Naive Typography 不是单一组件，而是一组基础文本语义：Text、A、P、H1-H6、Ul、Ol、Li、Blockquote、Hr；Compose 侧文件为 `NativeTypography.kt`，保留字符串便利用法和 composable slot 两种入口，便于嵌套 `NativeText`。
- Typography token 已接入 `NativeSemanticTokens` 和 `NativeComponentThemeOverrides.typography`，不要把标题字号、段落行高、代码背景、引用线色等散落到组件或 demo 魔法值里。
- Naive Text 的 `tag`、A 的 `href/target` 是 DOM 语义；Compose 侧 `NativeText.tag` 仅作为兼容语义记录，`NativeA` 使用 `onClick` 与路由/外链能力组合，demo/API 必须说明这个偏差。
- `NativeOl` 通过局部 counter 给 `NativeLi` 自动编号；在 `NativeUl` 中 `NativeLi` 使用圆点标记。后续做 List/Descriptions/Thing 时优先复用 Typography 文本 token，而不是重新定义一套正文颜色和行高。
- Naive Header `prefix="bar"` 默认通过 `padding-left: prefixWidth` 给文字让位；`align-text` 会取消文字缩进，并把 `::before` left 移到 `-prefixWidth`。Compose 侧应在 Row 背景绘制竖条并按同一规则处理 padding/offset，不要用固定高度条块，否则标题行高或 demo 内容变化时会偏。
- Naive Blockquote 默认是 `border-left: 4px` + `padding-left: 12px`，`align-text` 通过 `margin-left: -16px` 让文本对齐普通段落。Compose 侧不能依赖负坐标绘制，因为 demo 卡片/父布局可能裁剪；当前做法是默认引用块额外保留 16dp 外缩进，`alignText` 取消这层外缩进，内部仍保留 16dp 内容内缩，让默认与 alignText 在卡片内有稳定可见差异。
- Typography demo 这种 API 较多的基础组件页应使用显式 `demo.typography.*` i18n key 覆盖示例标题、描述、API 小节、API 行说明和示例文本；不要再依赖动态 hash key 承载主要文案。

## 2026-06-09 Tag 文档对齐记录

- Naive Tag 官方示例顺序为 basic、bordered、closable、disabled、size、checkable、shape、color、avatar、icon；`rtl-debug` 只作为调试示例，不进入常规 demo 文档。
- Tag 的 `checkable` 会使用独立 checkable / checked 视觉状态；开启后 Naive 不渲染 close 和 border，`type` 也不影响视觉。Compose `NativeTag` 文档必须说明这一点，避免用户以为 `type` 与 `checkable` 可叠加。
- Naive Tag 根节点 CSS `line-height: 1`，tiny closable 高度只有 16px；Compose `NativeTagText` 必须显式设置 `lineHeight = fontSize`，否则默认字体行高会让 tiny 标签文本和关闭按钮显得拥挤或被裁。
- Tag demo 的 `n-space` 官方示例在禁用场景使用 `align="center"`；Compose demo helper 也应让不同尺寸 Tag、Switch、头像和图标垂直居中，避免示例看起来像组件本体错位。
- Naive `setTextContent()` 是 DOM public method；Compose 侧不暴露同名命令式方法，推荐用状态驱动 `content` / `NativeTagText`。这类 DOM methods 应写进 API 差异，而不是伪造 controller。
- Tag demo/API 文案改用显式 `demo.tag.*` i18n key，覆盖示例标题、说明、API sections、Props、Events、Slots、theme/defaults/methods 差异和示例文本。基础组件页不要依赖 `demoText` hash key 承载主要说明。
- `NativeSelect`、`NativeTreeSelect`、`NativeCascader`、`NativeDynamicTags` 已复用 `NativeTag` 渲染多选/动态标签；`NativeButton` 的 inline `tag` 小标记也应使用 `NativeTag(size = Tiny, round = true, color = NativeTagColor(...))`，不要再手写胶囊背景、边框和文本样式。不是所有圆角胶囊都应复用 Tag，例如 Slider 轨道、Radio 圆点、Cascader 清空按钮仍是各自控件语义。

## 2026-06-09 Divider 接入记录

- Naive Divider 官方示例顺序为 basic、content、vertical；Compose demo 侧保持这三个示例顺序，并额外提供主题覆盖示例来说明 `NativeComponentThemeOverrides.divider` 的使用。
- Divider props 语义很窄：`dashed`、`titlePlacement`、`vertical` 与默认标题 slot。Compose 侧提供 `NativeDivider(text = ...)` 字符串便利用法和 `content` slot；垂直模式对齐 Naive，不渲染标题内容。
- Naive CSSR 关键数值应沉到 `NativeDividerTokens`：水平上下 margin 24dp、标题左右 margin 12dp、左/右标题短线 28dp、垂直分隔 1dp 宽 / 16dp 高 / 水平 margin 8dp、标题字号 16sp 和 fontWeight 600。
- Divider 没有交互事件、controller 或 Form 协作；不要为了 API 表完整度伪造 methods。DOM 的 role/class/style 不作为 Compose 参数暴露，主题和 modifier 已覆盖可用场景。
- `NativeComponentThemeOverrides` 新增 component token 时必须同时更新 data class、merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`；本轮顺手补齐了先前 Typography token 在 merge 链路中的遗漏。
- Divider 完成后复核既有组件：`NativeHr` 与 Divider 同属横向线条绘制，已复用 `internal NativeDividerLine`，但仍保留 Typography 的 `hrColor` 和 12dp 上下间距。Menu/Dropdown divider、DatePicker/TimePicker/ColorPicker/Transfer 内部分隔线是各自组件结构语义，绑定 collapsed/inverted/面板 token/布局约束，不应直接替换成通用 `NativeDivider`。

## 2026-06-09 Avatar 接入记录

- Naive Avatar 官方常规示例包括 size、shape、color、badge、icon、name-size、fallback、group、lazy；debug / rtl / v-show 示例不进入常规 demo。Compose 侧 Avatar 页面按该顺序提供示例，Badge 尚未实现时只用局部 Box 小标记展示组合方式，并在 API 差异说明。
- Avatar 图片加载复用 `NativeImage`，因此 `src` 支持 http、https、file URI 和本地文件路径，也复用 `fallbackSrc`、`lazy`、`objectFit`、placeholder/error slot。Naive 的 `imgProps`、HTML `loading`、`intersectionObserverOptions` 是浏览器 DOM 语义，Compose 侧不伪造同名参数。
- Avatar size 对齐 Naive 的 small / medium / large / number：Compose API 使用 `NativeSize?` 加 `customSize: Dp?`，其中 Tiny 按 Small 处理。默认 medium，AvatarGroup 可通过 group context 给子 Avatar 提供统一 size。
- Naive Avatar 在 AvatarGroup 内默认 round 和 bordered；Compose `NativeAvatarGroup` 通过局部 context 实现组内圆形与统一尺寸，`max` 逻辑保持超过 max 时显示 `max - 1` 个头像和一个 `+N` rest 头像。`expandOnHover` 通过 hover 时把重叠 gap 从 -12dp 展开为 0dp。
- Naive Avatar 会从 Tag 注入 round；Compose 侧新增 `LocalNativeAvatarTagRound`，`NativeTag` 的 avatar slot 会提供该上下文。后续 Tag demo 和其他 Tag avatar 用法应优先使用 `NativeAvatar`，不要继续手写圆形图片。
- Avatar token 已接入 `NativeAvatarTokens`、`NativeComponentThemeOverrides.avatar`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`；新增 component token 时仍需按这条链路完整接入。
- Avatar 复核时确认：Naive 文本头像不是按字符数猜字号，而是测量内容后以 `radix = 0.9` 对整段文本做 transform scale；Compose `NativeAvatarText` 应使用 `TextMeasurer` 计算比例并整体缩放，避免长文本裁切/偏移或显示成一串拥挤小字。
- Avatar 图片复用 `NativeImage` 时，SVG 如果先按原始/默认尺寸栅格化再被头像放大会明显锯齿；Avatar 内部应通过 `NativeImageRasterized` 按头像实际像素尺寸的 2x 目标渲染 SVG。这个入口是内部优化，不作为 `NativeImage` 公共 API 暴露。
- AvatarGroup 对齐 Naive 不能用普通 `Arrangement.spacedBy(-12.dp)` 代替；需要按子项实际尺寸自定义布局，后一个头像以负 gap 覆盖前一个并拥有更高 zIndex，`expandOnHover` 时把 gap 动画到 0。组内 Avatar 必须默认 `round = true` 且 `bordered = true`，显式 `bordered` 才能覆盖。
- Avatar lazy demo 必须放在真实 `NativeScrollbar` 视口之外再滚入，否则“lazy=true”虽然语义正确，截图/体验上会像全部立即加载。后续懒加载示例都应给出足够 offscreen 空间来验证视口判断。
- `NativeScrollbar` 使用 Compose `verticalScroll` 时，子项的 `onGloballyPositioned` 不一定会在滚动偏移变化时重新触发；`NativeImage` 懒加载不能只依赖初次 bounds。滚动容器需要通过 `LocalNativeLazyScrollSignal` 传递 scroll value，lazy 图片在 signal 变化时用保存的 `LayoutCoordinates.boundsInWindow()` 重新判断是否进入 `LocalNativeLazyViewportBounds`。

## 2026-06-09 Badge 接入记录

- Naive Badge 官方常规示例顺序为 basic、type、processing、show-zero、overflow、manual、custom-content、color、raw、offset；`rtl-debug` 是调试示例，不进入常规 demo。
- Badge 默认色来自 error，`type` 支持 Default / Error / Info / Success / Warning；普通徽标高 18dp、圆角 9dp、水平 padding 6dp，dot 为 8dp。相关数值已沉到 `NativeBadgeTokens`，并接入 `NativeComponentThemeOverrides.badge`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。
- Naive Badge 有子内容时用绝对定位把徽标中心压在子内容右上角；无 default slot 时 `as-is` 静态展示徽标。Compose 侧 `NativeBadgeLayout` 用自定义 `Layout` 测量徽标自身宽度后定位，避免简单 `Alignment.TopEnd` 无法处理 `translateX(-50%)` 和 `offset`。
- Naive `value` 支持 string / number，`show-zero=false` 时数值 0 不显示，`max` 只对可解析数值生效；Compose 侧 `value: Any?` 接受 Number / String，并用 `String.toDoubleOrNull()` 近似 Naive `Number(value)` 判断。
- Naive `color` 是 CSS 字符串，Compose 侧用 `Color?`；Naive `offset` 是 `[string | number, string | number]`，Compose 侧用 `DpOffset?`。DOM 的 title/class/style 不作为 Badge 参数暴露，API 文档必须说明差异。
- Badge 没有 controller 或命令式方法；`show`、`value`、`showZero`、`valueContent` 是主要受控入口。`processing` 复刻为 Compose 无限扩散波纹，视觉近似 Naive `NBaseWave`。
- Badge 的显示/隐藏必须有 fade + scale 动画，对齐 Naive `fade-in-scale-up-transition`；数字变化不能整串 fade/scale，Naive 使用 `NBaseSlotMachine` 按每一位数字做上下滚动：数值增加时新位从下往上进、旧位向上出，数值减少时方向相反。Compose 侧用逐字符 `AnimatedContent` 模拟，并按右侧位索引稳定 key。
- Badge 官方 demo 的加减按钮使用 icon slot 的普通 `n-button` 放在 `n-button-group` 中；Compose demo 应使用 `NativeButton(text = "", icon = { DemoXIcon("ionicons5:Add/Remove") })`，不要用 `+` / `-` 文本按钮或 circle 按钮替代。
- Avatar 官方 badge 示例应直接用 `NativeBadge` 包裹 `NativeAvatar`，不要再手写红色胶囊角标。横向检查时不能把控件内部状态点误判为 Badge：Radio 选中点、Slider 轨道/刻度、ColorPicker 手柄、Select 选项勾选等属于各自组件语义，不能为了复用而替换。
- Badge 的 `valueContent` 对应 Naive value slot，自定义图标或内容必须由组件内部提供稳定居中行高，不应要求 demo 调用方自己包布局；只固定高度，不固定宽度，否则图标 slot 会变成 `18dp 内容盒 + 左右 padding`，比 Naive 的“内容自身宽度 + 左右 padding”更宽，视觉上像没居中。
- Badge 的普通文本不能把每个非数字字符固定为 6dp 宽；中文 `新` / `火` 会被压窄且看起来偏。数字可保留 7dp 的 tabular slot，非数字字符必须按文本自身宽度测量；修掉宽度后不要再做垂直 offset 补偿，否则会从偏上变成偏下。
- 组件代码注释和 demo 示例代码注释统一使用中文；涉及 Naive/Compose 差异时用中文说明，不再混用英文注释。

## 2026-06-25 Popselect 接入记录

- Naive Popselect 本质是 `NPopover` + `NInternalSelectMenu`：Popover 内置 padding 覆盖为 0，默认 `placement = bottom`、`trigger = hover`，面板 props 来自 Select menu，包括 `multiple`、`value`、`cancelable`、`options`、`size`、`scrollable`、`renderLabel`、`showCheckmark`、`nodeProps`、`virtualScroll` 和 `on-update:value`。Slots 为 `header`、`action`、`empty`，实例方法与 Popover 一致，即 `setShow()` 和 `syncPosition()`。
- Compose 侧 `NativePopselect` 复用 `NativePopover` 处理触发、箭头、定位、翻转和动画，菜单行复用 `NativeInternalSelectOptionRow` / `NativeInternalSelectGroupHeader`，选项模型复用 `NativeSelectOption` / `NativeSelectGroupOption`。命令式控制直接使用 `NativePopoverController`，因为 Naive 的 `PopselectInst` 也是 `PopoverInst`。

## 2026-06-30 Breadcrumb 路由纠偏记录

- Breadcrumb demo 应按 Naive 官方 basic、custom、separator、separator-per-item 的短示例形态使用两列 `DocCardGrid`，不要用单列 `DocCardColumn` 拉长页面；额外 Compose 示例放在官方四项之后。
- Breadcrumb 在 Compose Desktop 中不应把页面路径建模成浏览器 `href` / `location`。本项目已有 `NativeRouter` / `NativeRouteTarget` / `LocalNativeRouter` 内存路由底座；`NativeBreadcrumbItemSpec.to` 是页面路径和跳转主入口，`href` 仅保留外链兼容并使用 `NativeDesktopLinks.openExternalLink()`。
- `NativeBreadcrumb` 有 `to` 时通过 `NativeRouter.isActive()` 给当前路由项 active 样式；没有 `NativeRouterProvider` 时点击路由项不跳转。最后一项仍按 Naive active 视觉处理，替代浏览器 `aria-current`。
- demo 主应用 `RebuiltApp` 的页面状态已接入 `NativeRouterProvider`，sidebar、搜索和 Breadcrumb route item 共享同一套内存路由；`renderedKey` 仍保留用于页面切换 loading 过渡。
- PageHeader 中的 Breadcrumb 只展示应用内部路径，外部站点（如 Anyway.FM）应继续通过可点击标题或按钮调用 `NativeDesktopLinks`，不要混入“页面路径”面包屑。
- Breadcrumb 收尾时补齐了公共 KDoc、复制即用示例和 API 差异说明。Router 示例必须包含 `rememberNativeRouter` + `NativeRouterProvider`，否则用户复制后 `to` 项不会跳转；外链示例单独展示 `href`，并明确点击优先级是 `onClick -> to -> href`。
- PageHeader 的 `header` slot 推荐放 `NativeBreadcrumb` 展示应用内部路径；PageHeader 自身不持有路由，仍由 Breadcrumb 的 `to` 或外层业务路由控制跳转。PageHeader demo 的 basic/theme 示例都应保留这个组合，避免用户把 header slot 当成普通说明文字区域。
- Popselect 菜单宽度要按内容自然测量，不能让内部行的 `fillMaxWidth()` 撑到 Popover 默认 `maxWidth`。普通菜单使用 `width(IntrinsicSize.Max)`；虚拟滚动菜单不能走 IntrinsicSize，因为 LazyColumn 不支持 intrinsic measurement，因此默认标签渲染下用 `TextMeasurer` 估算菜单宽度，自定义 `renderLabel` 或 header/action/empty slot 时自动退回普通滚动。
- Compose 侧 `NativePopselect` 保留 String value 便利用法，与现有 `NativeSelect` 一致；同时提供 `NativeTypedPopselect<T>`，按 `NativeTypedSelect` 的 key 映射方式支持 Naive `string | number` 原始 value 语义。
- Naive `InternalSelectMenu` 的固定高度 `height = calc(option-height * 7.6)` 只作用在 `NScrollbar` 和 `VirtualList` 上；普通 `scrollable=false` 且 `virtualScroll=false` 的 Popselect 菜单按内容自然高度展开。Compose 侧也应保持：`scrollable=true` 才启用高度限制和 NativeUI 滚动条，`virtualScroll=true` 走固定高度 LazyColumn；未开启时不要套 `verticalScroll`。
- Popselect demo 按 Naive 官方顺序提供 basic、size、scrollable、multiple、slot，并额外补 `cancelable` 示例，因为源码中存在该 demo 且 API 暴露 `cancelable`；另补 typed/custom render 示例覆盖 `NativeTypedPopselect`、`renderLabel` 和 `nodeProps`。页面文案、API 表、Slots/Methods/Differences 和中英文 i18n 同步补齐。

## 2026-07-15 V4-R3 Popup / 选择器族定制记录

- Popup 族的主内容与浮层内容必须使用独立 `NativePartInteractionDispatcher` 和 Inspector root。事件顺序固定为内置行为、命中 part、当前 trigger/input/menu/panel root；`consume()` 只阻止 part 到当前 root，不撤销内置回调、Form 更新或兼容事件。
- Tooltip、Popover、Popconfirm、Popselect、Dropdown、AutoComplete、Cascader、ColorPicker、DatePicker、TimePicker、TreeSelect、Mention 已接入组件专属 anatomy、style、interactions 和 Inspector。未传 v4 参数时必须保持 v3 视觉与行为。
- Popup 中的禁用 option、tag 或 action 仍登记真实布局与 Inspector bounds，但不执行内置操作，也不派发操作事件。键盘 Enter 与指针点击必须进入同一 dispatcher 顺序。
- Dropdown 重复节点使用 `nodeKey + nodeType + level`；AutoComplete option 使用 value、group 使用 key；Cascader option/checkbox 使用 typed value + level；ColorPicker swatch 使用颜色字符串，action 使用稳定 action key。
- DatePicker 日历单元使用时间戳 identity；双日历中同一日期通过 occurrence 区分渲染节点。快速年/月跳转是第三个独立 Popup/dispatcher，不能和主日期面板混用坐标或 root。
- TimePicker option identity 固定为 `unit + value`。禁用 option/action 不执行候选值更新或确认/清除，也不派发 part/root 操作事件。
- TreeSelect 的 `tree` part 只拥有包裹 `NativeTree` 的区域。不得把 `NativeTreeSelectStyle` / `NativeTreeSelectInteractions` 下传给 `NativeTree`，也不得复制树节点 identity；内部节点继续登记为 NativeTree anatomy。多选 tag 使用 selected key 作为 identity。
- Mention option 使用 option value 作为 identity；`NativeMentionPartState` 额外公开 `pending` 与 `activePrefix`。输入与菜单分别登记，检查属性中的编辑值必须使用 `NativeInspectionRedacted`。
- Customization 注册表扩为 24 个组件。R3 卡片、组件 API 行、AI Guide、zh-CN/en-US i18n 和测试必须与组件代码同批更新；注册表源码守卫不能再假设 Popup 组件只有一个 `NativeComponentInspection` 调用点。
- 本批按约定在 12 个 R3 组件和配套文档/测试全部静态收口后才统一运行 Gradle，避免逐组件反复编译。最终集中验证命令为 `bash ./gradlew :nativeui:desktopTest :demoShared:desktopTest :nativeui:compileAndroidMain :nativeui:compileKotlinWasmJs :nativeui-debug:desktopTest :nativeui-debug:compileAndroidMain :nativeui-debug:compileKotlinWasmJs :desktopDemo:compileKotlinDesktop :androidDemo:assembleDebug :webDemo:wasmJsBrowserDistribution --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process --console plain`；268 个任务全部成功，V4-R3 可标记为已完成。
- `DocDemoCardSpec` 的本地化卡片帮助函数必须传递 `titleKey` / `descriptionKey`，不能只在帮助函数内调用 `demoMessage` 后把解析结果作为普通 title/description 传入。否则卡片渲染层会再次走 `demoText`，`DemoI18nParityTest` 的间接文案技术债守卫也会把 fallback 字面量识别为新增缺失项。
- R3 最终验证保留既有非阻塞警告：Android SDK XML 版本、Gradle 配置期 Wasm 依赖解析、expect/actual Beta、Android 通知弃用 API、`NativeTextField` 多余安全调用/恒真条件，以及 Web production bundle size。上述警告未由 R3 引入，不在本批扩大范围修复。

## 2026-07-11 Android Demo 系统栏与 Anchor 状态恢复记录

- Android demo 当前使用 `enableEdgeToEdge()`，同时由宿主给共享文档应用应用 `WindowInsets.safeDrawing`。因此状态栏和手势导航栏保持可见，内容避让系统栏；这不是文档高度不足，也不是沉浸式全屏。文档类 demo 默认保留系统栏，只有产品明确要求沉浸式体验时才隐藏系统栏。
- 移动端菜单的主题和语言是实际受控状态，分别更新 `ThemeMode` 与 `DemoLanguage`；`demo.theme.*` / `demo.language.*` 是内部 i18n key，不应直接显示。Compose Resources 中英文语言包必须随 Android APK 一起打包，`demoMessage` 在 key 缺失时必须返回可读 fallback。
- Anchor 目标信息只保存内容坐标系中的绝对 `scrollTop` 与高度。滚动时由 active resolver 使用 `scrollTop - currentScrollTop` 计算瞬时 top，避免每个目标在每一帧滚动中重新测量和写入状态。
- Anchor href 只接受 `id` 或单一 `#id`，空白、单独 `#` 和包含多个 `#` 的值视为无效；动态 link 列表优先使用显式 `key`，否则按规范化 href 和位置回退保持 Compose identity。

## 2026-06-09 Alert 接入记录

- Naive Alert 官方常规示例顺序为 basic、bordered、closable、icon、no-icon、marquee；rtl-debug 和 empty-debug 不进入常规 demo。
- Alert 默认值对齐 Naive：`showIcon = true`、`bordered = true`、`closable = false`、`type = Default`。`Default` 类型默认图标为空，但仍按 showIcon 预留图标空间；自定义 icon slot 可用于 Default 示例。
- Naive `onClose` 可返回 false 或 Promise false 阻止关闭；Compose 侧使用同步 `onClose: () -> Boolean`，返回 false 阻止关闭。`onAfterLeave` 在折叠动画结束后触发。Naive 已废弃的 `on-after-hide` 不保留。
- Alert token 已接入 `NativeAlertTokens`、`NativeComponentThemeOverrides.alert`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。背景、边框、标题/内容文字色、图标色、关闭按钮 hover/pressed、padding、图标尺寸和 close 尺寸都应来自 token。
- Alert demo 的 marquee 示例应使用 `NativeAlert` 默认 slot + `NativeMarquee` 组合；Alert 本身不内建跑马灯语义。
- Alert marquee 官方示例内容只有一句“测试环境又挂了。”，重复滚动应交给 `NativeMarquee` 轨道处理；demo i18n 文案不要手动重复多段，否则在 Marquee 自身复制副本后会显得内容过密。
- Alert 自定义 icon slot 需要使用能响应 `currentColor` / `LocalContentColor` 的图标资源；部分旧 `ionicons4` SVG 没有显式 `currentColor`，会在深色主题下保持黑色，demo 中应优先选 `ionicons5` 或其他可着色资源。
- `NativeSpace(vertical = true, stretchCrossAxis = true)` 会把所有子项按父宽测量，适合多个内容面板拉满，不适合 Switch 这类应保持自然宽度的控件。混排时应使用 `Column` 或只给需要拉满的子组件显式 `fillMaxWidth()`。

## 2026-06-10 Marquee 接入记录

- Naive Marquee 官方示例顺序为 basic、image、auto-fill；Compose demo 侧保持这个顺序，并在 Alert demo 中复用 `NativeMarquee` 展示组合用法。

## 2026-06-18 DataTable 复核记录

- DataTable 需要和 Naive UI 一样明确区分 `singleLine` 与 `singleColumn`：`singleLine=true` 隐藏列分隔线，`singleColumn=true` 隐藏数据行分隔线；无边框 demo 应同时展示无外框、有/无列线、有/无行线三种状态。
- Compose `Row` 会按子项顺序紧挨放置，不能直接承载 DataTable 的 `colSpan` / `rowSpan`；表体行需要按列索引计算 x 坐标，跳过被上方 rowSpan 覆盖的单元格，否则合并单元格后后续单元格会左移。
- DataTable 横向内容溢出时必须渲染 NativeUI 横向滚动条；`maxHeight` 或虚拟滚动表体也需要可见纵向滚动条。横向滚动条应固定在视口底部，纵向滚动条在横向滚动时应跟随当前视口右边，而不是宽表最右端。
- Naive DataTable 的固定列依赖 `scrollX` 和固定列宽；Compose 侧用横向滚动值反向 offset 模拟 sticky 时，右固定列只应在内容宽度大于视口时贴右侧，否则会在普通表格中漂移。
- 选择列和展开列不应再套普通单元格左右 padding；header 全选框和行复选框都按列宽居中，避免 48dp 选择列里 header/body 对不齐。
- Naive 的 DataTable methods 包含 `scrollTo`；Compose `NativeDataTableController.scrollTo(left, top)` 可驱动普通横向/纵向 `ScrollState`。当前虚拟列表的垂直位置仍由 LazyListState 管理，后续若暴露虚拟滚动命令式控制应单独接入。

## 2026-06-17 Data Table 第一批接入记录

- Naive DataTable 是大型组件，官方 demo 覆盖排序、筛选、选择、展开、分页、summary、固定列、虚拟滚动、拖拽列、CSV、树形、合并单元格等大量能力。Compose 侧第一批完成开箱核心：列定义、文本/自定义单元格、排序、筛选、选择、展开、分页、loading/empty、尺寸、边框、单线/单列、斑马纹、summary、主题 token、controller 和 demo/API/i18n。
- `NativeDataTableColumn<T>` 支持 `type = Default / Selection / Expand`，`value` 用于默认文本与等值筛选，`render` / `renderHeader` / `renderExpand` 对应 Naive 的 render slot。分组列目前只在逻辑层 flatten 到叶子列，不渲染多层表头；后续要补 group header 时不能破坏现有 leaf column 行为。
- 本批内置的是 DataTable 局部轻量分页条，因为项目尚未实现独立 Pagination 组件；完整 Pagination 的插槽、布局和更多交互应在 Pagination 组件完成后再回迁复用。文档必须明确这个差异。
- `remote = true` 时 DataTable 不执行本地排序、筛选和分页切片，只保留状态更新和回调，方便业务自行请求数据；这与 Naive remote 语义一致。
- `rowKey` 默认使用 row 对象本身，仅适合不可变稳定对象；真实业务和 demo 都应显式提供稳定 id，避免选择/展开状态随对象重建丢失。
- 未实现并已文档化的能力：固定列、虚拟滚动、列拖拽、合并单元格、CSV 下载、树形数据、多层表头视觉、浏览器 DOM props。后续应作为 Data Table 第二批或补底层组件处理，不要在 API 里伪造可用参数。
- Data Table 新增 `NativeDataTableTokens`，已接入 `NativeComponentThemeOverrides.dataTable`、override merge、semantic applyOverrides 和 token builder。表头、单元格、hover、striped、sorting、边框、padding、loading、pagination margin 都必须从 token 取值，避免深色主题和 Config Provider 覆盖遗漏。

## 2026-06-16 ButtonGroup / RadioButtonGroup 深色边框记录

- Naive Button 与 RadioButton 的组边框不是单层变色：静态 `border` / splitter 保持基础边框，hover / pressed / focus 通过独立 `state-border` 覆盖。Compose 侧不能把静态边框和状态边框合并成一个动画颜色，否则深色主题下相邻按钮会出现发硬、叠色或不该亮起的边线。
- `NativeButtonGroup` 对齐 Naive `button-group` CSS：同类型相邻按钮应折叠后一个按钮的静态 leading 边；交互态 state border 再向 leading 侧覆盖 1dp，避免 hover/pressed 时边框缺口。
- `NativeRadioButton` 的 button 模式对齐 Naive `radio-group__splitor` 与 `radio-button__state-border`：checked / disabled splitter 仍按 `!disabled checked > disabled checked > !disabled !checked > disabled !checked` 优先级取色，深色 hover/focus 只画 state border 覆盖层，不改静态边框本色。
- Naive dark Radio button 普通边框来自 common `borderColor = rgba(255, 255, 255, 0.24)`，但当前 NativeUI 深色文档卡片背景下该强度会显得像表格线；Compose 侧 button mode 静态边框降为 `rgba(255,255,255,0.10)`，hover / focus / checked 仍用主色边框。Compose state border 需要允许在水平两侧外扩 1dp，否则 hover 项盖不住左右相邻 splitter，看起来会“没变化”。

## 2026-06-16 QR Code 接入记录

- Naive QR Code 官方演示顺序为 basic、icon、size、color、error-correction、download、type；Compose demo 侧已按这个顺序补齐，并额外加了主题覆盖示例，页头通过 `ProvideDemoPageKey("qr-code")` 走统一页面文案。
- Naive 组件把根盒子尺寸写成 `width/height = size`、再叠加 `padding`；Compose 侧应按 `size + padding * 2` 计算外框，再在内部测量真正的二维码本体，避免把 padding 误当成内部内容区。
- QR Code 的 `type = Svg` 在 Naive 里不是“真正的 DOM SVG 交互”，而是另一套绘制策略：不额外绘制 icon 背景与圆角，icon 直接按填充方式放中间。Compose 侧已按这个差异保留 Canvas / Svg 两条路径。
- Compose 侧 QR Code 当前采用跨平台 byte-mode 编码器生成真实可扫矩阵，实现参考 Naive UI 同源的 Nayuki 生成器；桌面导出能力通过 `nativeQRCodeToPngBytes` / `nativeQRCodeToBufferedImage` 提供，适合保存和二次处理。
- QR Code 主题 token 只保留外框 `borderRadius`，默认黑白配色不做主题自适应，优先保证可扫性。
- Naive Marquee props 只有 `autoFill` 和 `speed = 48`。Compose 侧 `NativeMarquee` 保持相同语义，使用 `speed: Float = 48f` 表示像素每秒，`autoFill` 根据首个内容项宽度重复内容以铺满容器。
- Naive 通过 CSS 两个 group 从 `translateX(0)` 动画到 `translateX(-100%)`；Compose 如果机械复刻两个整屏 group，图片等短内容容易出现重叠、同时出现、同时消失等不自然问题。当前 Compose 侧用“无限轨道”模型实现同等视觉语义：先以无界宽度测量 slot 的自然内容宽度，再计算步距 `stride`。非 `autoFill` 时 `stride = max(contentWidth, containerWidth)`，短图片保持一屏一个节奏并从右侧进入；`autoFill` 时 `stride = contentWidth`，内容连续铺满。轨道不要用 `Row` + `Spacer` 排版，应使用自定义 `Layout` 按绝对坐标放置副本，坐标为 `index * stride - offset`，轨道按 `speed` 匀速左移并对 `stride` 取模。文字场景优先用 `NativeMarquee(text = ...)`，内部保持单行不换行。
- `NativeMarquee` 默认应像 Naive 的块级 `n-marquee` 一样填满父宽；demo 代码不应要求用户额外写 `Modifier.fillMaxWidth()` 才能得到可用视口。需要限制宽度时再通过 modifier 约束。
- Marquee 本身没有颜色、字号或交互 token；内容样式由 slot 内组件控制，不需要接入 `NativeComponentThemeOverrides`。DOM 的 class/style 和 CSS animation events 不作为 Compose API 暴露。
- Marquee 图片 demo 对齐 Naive `n-image` 默认行为，应保留点击预览能力，不要为了“只是滚动内容”加 `previewDisabled = true`。
- 横向复用时需要先看 Naive 语义：Alert 的 marquee 官方 demo 是 `n-alert` 内组合 `n-marquee`，Message 的 customize-message 官方 demo 是用 `NAlert` 作为自定义 Message render，因此 demo 侧应直接复用 `NativeAlert` / `NativeMarquee`。但 `Message`、`Notification`、`Dialog` 自身都有独立 provider、生命周期、placement、token 和默认结构，不应为了视觉相似把组件内部替换成 Alert；`Ellipsis`、`Tabs`、`Menu`、`Layout`、`Scrollbar` 等滚动/溢出能力也不是 Marquee 的连续轨道语义。
- Naive Message 自定义 `render` 仍会包在 `message-wrapper` 里，由 message container / wrapper 负责 placement 横向对齐。Compose 侧需要区分渲染模式：非 popup 内嵌模式可以让 wrapper 填满 placement 列宽；`popupLayer = true` 时 Popup 内容必须按消息实际宽度包裹，只靠 `PopupPositionProvider` 做 Top/Left/Right/Bottom 定位，避免透明列宽挡住页面点击。
- Naive Message common token 为 `minWidth: 420px`、`maxWidth: 720px`、`padding: 10px 20px`；Compose 侧当前保留默认消息内容自适应、最大 720dp 的桌面体验，不强制短消息撑到 420dp。Viewport 的 `width` 表示 placement 列宽，不等同于每条消息强制宽度。HostState 快捷方法应接受 String / Number，Number 转文本后渲染；复杂内容仍通过 `renderContent` 或 `renderMessage` 表达。
- Message demo 页必须把使用前提讲清楚：先 `remember { NativeMessageHostState() }`，再挂 `NativeMessageViewport(messages = host.items, onDismiss = host::destroy)`，业务代码调用 host 的类型方法创建消息。示例代码注释使用中文，示例标题/说明/API 小节使用显式 `demo.pages.message.*` i18n key，避免英文页依赖 hash fallback。
- `NativeMessageViewport(popupLayer = true)` 的定位仍应尊重挂载 composable 的 `anchorBounds`，不能直接按整个 window 居中；组件语义是“挂在哪里，就相对哪里定位”。应用级 Provider 需要全窗口定位时，应挂在应用根层；局部页面 Provider 才挂在页面内容区。
- `popupLayer = true` 分支也必须实际渲染一个使用 `modifier` 的锚点容器，不能只创建 `Popup`；Compose Popup 的 `anchorBounds` 来自调用处的布局节点，没有锚点容器时会退回不可靠的根窗口参照。Message 每条消息还需要独立 wrapper：wrapper `fillMaxWidth()` 负责 placement 对齐，默认 Message 本体自然测量，自定义 `renderMessage` 才撑满列宽给 slot 居中。
- `NativeAlert` 通过 `NativeCollapseTransition` 做关闭动画；如果 CollapseTransition 在 bounded constraints 下总是报告父级最大宽度，`NativeAlert(modifier = Modifier.width(480.dp))` 这类自定义 Message 会变成“透明整宽动画盒居中，但可见 Alert 贴在盒子左侧”。CollapseTransition 应按实际 placeable 宽度报告尺寸，让显式宽度内容可以被 Message wrapper 正确居中。
- demo 全局 Message Provider 应挂在根 `Box`，位置相对整个应用窗口；但 `NativeMessageViewport(popupLayer = true)` 的空锚点容器不能放在业务内容之后，否则即使 Popup 自身不吃事件，锚点 `Box(fillMaxSize())` 也会参与命中测试并挡住下方按钮。根层挂载时应放在主内容之前，Popup 仍会浮在上层。
- `popupLayer = true` 的 Popup 内容也不能保留 720dp 透明 placement 列，否则可见 Message 旁边的透明区域会挡住页面按钮点击。Popup 模式下 placement column 应按内容实际宽度包裹，只用 `PopupPositionProvider` 控制 Top/Left/Right/Bottom 位置；非 popup 内嵌模式才需要填满 placement 列宽。

## 2026-06-12 Menu / Demo 搜索跳转记录

- Naive Menu 的 `showOption(key)` 文案语义是“展开菜单并确保目标 option 被显示”；源码核心会展开目标路径。Compose 侧仍保持 `NativeMenuController.showOption()` 负责展开目标路径，不把 demo 专用滚动策略硬塞进 controller。
- demo 顶部组件搜索选择结果时，左侧 `NativeMenu` 需要传入外部 `verticalScrollState`，并通过 `onVerticalOptionPositioned` 记录每个竖向 option 的真实 top/bottom；搜索命中后用真实位置滚动到目标组件。不要用固定行高估算，侧边栏存在分组标题、padding 和未来子菜单展开时会明显偏。

## 2026-06-12 Collapse 接入记录

- Naive Collapse 官方常规示例顺序为 basic、arrow-placement、accordion、nested、display-directive、item-header-click、customize-icon、default-expanded、header-extra、disabled、trigger-areas；`rtl-debug` 不进入常规 demo。
- Collapse 默认值对齐 Naive：`accordion = false`、`arrowPlacement = Left`、`displayDirective = If`、`triggerAreas = main / extra / arrow`。Compose 侧用 `expandedNames: List<Any>?` 表示受控展开项，`defaultExpandedNames` 表示非受控初始值；accordion 模式下由组件保证最多一个 name。
- Naive 的 `display-directive="show"` 会保留内容 DOM；Compose 侧通过 `NativeCollapseTransition(keepMounted = true)` 保留 Composable 内容实例，默认 `If` 折叠后卸载内容。修改 CollapseTransition 时必须保证 Alert/Message 等既有折叠动画不被 show 语义影响。
- Collapse token 已接入 `NativeCollapseTokens`、`NativeComponentThemeOverrides.collapse`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。标题、内容、自定义箭头和 header-extra slot 应通过 `LocalContentColor` / `ProvideTextStyle` 继承当前 token 色值，避免深色主题或 disabled 状态下 slot 文本掉色。
- Naive 的 DOM MouseEvent、class/style 不映射为 Compose API；`onItemHeaderClick` 只保留 `name` 与切换后的 `expanded`。Collapse 没有 methods/controller，不要伪造命令式 API。

## 2026-06-12 List 接入记录

- Naive List 官方常规示例顺序为 basic、hoverable、border；`rtl-debug` 不进入常规 demo。`index.demo-entry.md` 带 `<!--single-column-->`，Compose demo 侧应使用 `DocCardColumn`，不能用双列卡片挤压 List 的横向展示。
- List 默认值对齐 Naive：`size = Medium`、`bordered = false`、`clickable = false`、`hoverable = false`、`showDivider = true`。`hoverable` 与 `bordered` 任一开启时，列表项和 header/footer 都应有 20dp 水平 padding；普通无边框列表保持 0 水平 padding。
- Naive 官方 List demo 依赖 Thing；`NativeThing` 接入后，List demo 应直接使用正式组件，不再保留局部 `ListThing` 临时 helper。title-extra 应在主内容行右侧对齐，避免与 title 挤在一起。
- 深色主题 hover 色不能直接用带 alpha 的白色作为 `animateColorAsState` 目标，否则从不透明底色插值到半透明白色时会先亮后灰。List token 的 `colorHover` 应预先 composite 到 `color` 上，保持动画两端都是不透明颜色。
- List 没有命令式 methods；`clickable` 只提供全局可点击指针样式，不应制造空点击事件，业务动作应放在 `NativeListItem.onClick`。DOM 的 `ul/li`、class/style 不作为 Compose 参数暴露。
- List 分割线跟随 Naive CSS 的 `:not(:last-child)` 语义判断整个列表子节点顺序；如果存在 footer，最后一个 list item 与 footer 之间仍应显示分割线，只有真正的最后一个子节点不显示。

## 2026-06-15 Thing 接入记录

- Naive Thing 官方常规示例顺序为 basic、indent；`rtl-debug` 不进入常规 demo。官方 demo entry 没有 `<!--single-column-->`，Compose demo 应使用两列 `DocCardGrid`，并额外提供主题覆盖示例说明 `NativeComponentThemeOverrides.thing`。
- Thing 是信息排版组件，不是交互组件；没有 controller 或命令式 methods。`title`、`titleExtra`、`description`、`content` 是字符串便利用法，header、headerExtra、descriptionContent、defaultContent、footer、action、avatar 是 slot 用法。
- Naive `contentIndented=false` 时 avatar 与 header/description 同行包在 avatar-header-wrapper 中，content/footer/action 在下方；`contentIndented=true` 时 avatar 位于根 Row 左侧，header、description、content、footer、action 整体缩进到右侧。Compose 侧 `NativeThing` 必须保持这两种结构差异。
- Thing header 使用 flex + `justify-content: space-between`。只有 `header-extra` / `titleExtra` 而没有 title/header 时，extra 应停留在主内容起点，不应被推到整行最右；只有 title 与 extra 同时存在时才表现为左右分布。
- Thing CSS 关键间距：avatar 右 12px、上 2px；header 底部 4px；content/footer/action 在前面已有内容时顶部 12px；description 与 content 相邻时 Web margin 会折叠，Compose 侧不要叠加成 16dp 的视觉间距。
- Thing token 已接入 `NativeThingTokens`、`NativeComponentThemeOverrides.thing`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。标题色/正文色/字号/标题字重/区域间距应来自 token，不要散落魔法值。
- Naive 的 `content-class`、`content-style`、`description-class`、`description-style` 是 DOM class/style 能力；Compose 侧不暴露同名参数，使用 `contentModifier`、`descriptionModifier`、slot 和主题 token 表达差异。

## 2026-06-15 Descriptions 接入记录

- Naive Descriptions 官方常规示例顺序为 basic、columns、span、placement、bordered、size；zhCN 的 `single-line-debug` 不进入常规 demo。官方 demo entry 带 `<!--single-column-->`，Compose demo 侧应使用 `DocCardColumn`。
- Descriptions 的核心不是普通 Grid，而是 table / colspan 语义：`labelPlacement=top` 时 label 行和 content 行成对出现，每个 item 默认占 `span * 2` 个基础单位；`labelPlacement=left && bordered=true` 时 label 固定占 1 个单位，content 占 `span * 2 - 1`；最后一个 item 要补齐当前行剩余 colspan。Compose 侧使用自定义 `Layout` 按 `columns * 2` 单位测量，不用 Row 平均凑布局。
- Naive 默认值对齐：`columns/column = 3`、`labelPlacement = top`、`labelAlign = left`、`separator = ':'`、`size = medium`、`bordered = false`。Naive 的 `columns` 是兼容 `column` 的旧/新 prop 过渡；Compose 侧提供 `columns` 和 `column`，`column` 非空时优先。
- Descriptions token 已接入 `NativeDescriptionsTokens`、`NativeComponentThemeOverrides.descriptions`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。表头/内容颜色、边框、圆角、字号、标题间距、无边框 content 底部 padding 与有边框 cell padding 都应来自 token。
- Naive 无边框时 `separator` 只在 `labelPlacement=left && bordered=false` 生效；有边框 left 模式 label 和 content 是独立 th/td，不显示 separator。Compose 侧也保持这个差异。
- Descriptions bordered 布局的背景和分割线必须在行级按最终行高绘制；否则 left placement 中多行 content 会把行撑高，但 label cell 灰底和右边框只画到自身内容高度，出现断线和灰块缺失。Compose 同一个 `Measurable` 在一次 measure pass 内不能测两次，不能用二次测量拉伸 cell。
- Naive CSSR 在 bordered 模式会把 `.descriptions-table-header` 的 `font-weight` 改为 400；非 bordered inline label 仍使用 `thFontWeight`。Compose token 侧需要区分 `thFontWeight` 与 `borderedThFontWeight`。
- Naive 的 `label-class`、`label-style`、`content-class`、`content-style` 是 DOM class/style 能力；Compose 侧使用全局/单项 `labelModifier`、`contentModifier`、slot 和主题 token 表达，不暴露同名假参数。
- Descriptions 没有事件、controller 或命令式 methods；demo API 表应明确“不需要 methods”，不要伪造控制器。

## 2026-06-15 Statistic 接入记录

- Naive Statistic 官方常规示例只有 basic；zhCN 的 `rtl-debug` 不进入常规 demo。官方 demo 使用 Row/Col 两列展示一个 `value + prefix + suffix` 和一个 default slot 值。
- Statistic API 很窄：`label`、`value`、`tabularNums`，slots 为 default、label、prefix、suffix。Naive `value` 为 string / number；Compose 参数类型用 `Any?` 兼容 Kotlin 数字类型，但文档和示例应推荐 String 或 Number。`value` 非空时优先渲染 value，不渲染 default slot；Compose 侧也保持这个优先级。
- Statistic token 已接入 `NativeStatisticTokens`、`NativeComponentThemeOverrides.statistic`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。label/value/prefix/suffix 颜色、字号、字重和 prefix/suffix 间距不要散落在组件里。
- Naive `tabular-nums` 通过 CSS `font-variant-numeric: tabular-nums`；Compose 侧用 `TextStyle(fontFeatureSettings = "tnum")` 表达，字体是否有明显等宽数字效果取决于当前字体支持。
- Statistic 没有事件、controller 或命令式 methods；不要为了 API 表完整度伪造方法。它只是纯展示组件，未来 Countdown / Number Animation 不应塞进 Statistic 内部。

## 2026-06-15 Countdown 接入记录

- Naive Countdown 官方常规示例顺序为 basic、precision、render、reset；zhCN 的 `finish-debug` 不进入常规 demo。Compose demo 保持四个官方示例顺序，并额外补一个 onFinish 示例，方便用户开箱使用事件。
- Countdown 没有独立 styles / token，源码只输出字符串或 render prop 的 VNode；Compose 侧 `NativeCountdown` 也不接入 component token，需要 label、prefix、suffix 时组合 `NativeStatistic`。
- Naive 默认值对齐：`duration = 0`、`active = true`、`precision = 0`。`duration` 单位是毫秒，`precision` 只支持 0/1/2/3；Compose 侧用 `Long` 表达 duration，并把 precision 限制到 0..3。
- Naive 显示时不是直接向下取整：precision 0/1/2 会分别给剩余时间加 999/99/9ms 再格式化，避免刚开始显示少一秒或少一个精度单位。Compose `NativeCountdown` 也保持这套补齐逻辑。
- Naive `reset()` 是唯一 exposed method；Compose 侧用 `NativeCountdownController.reset()` 映射。`onFinish` 每次倒计时只触发一次，reset 后允许再次触发。
- Naive `render` 回调收到 `{ hours, minutes, seconds, milliseconds }`，其中 hours 是总小时数，不按天取余。Compose 侧 `NativeCountdownTimeInfo` 额外提供 `totalMilliseconds`，但保持 hours / minutes / seconds / milliseconds 的 Naive 含义。
- Vue render prop 在 Compose 侧除了保留字符串 `render` 便利用法，还应提供 `content: @Composable (NativeCountdownTimeInfo) -> Unit` slot，方便用户渲染图标、颜色和多段内容；自定义内容优先使用 slot。
- Naive 文档写明 `duration` 非响应式；Compose 没有 DOM ref 限制，当前实现把 duration 改变视为重置到新时长，这个差异必须写进 demo API。

## 2026-06-15 Number Animation 接入记录

- Naive Number Animation 官方示例顺序为 basic、precision、separator、intl、finish；没有 debug 示例。Compose demo 保持这五个示例顺序，并在 finish 示例中复用 demo 的 Message host 模拟 `useMessage().success('Finished')`。
- Number Animation 没有独立 styles / token，源码只输出格式化后的数字文本；Compose 侧 `NativeNumberAnimation` 也不接入 component token，需要 label、prefix、suffix 时组合 `NativeStatistic`。
- Naive 源码默认值对齐：`from = 0`、`to = 0`、`active = true`、`duration = 2000`、`precision = 0`、`showSeparator = false`。注意 demo-entry API 表写 duration 默认 3000，但源码和行为是 2000；Compose 侧按源码实现，并在 API 差异说明。
- Naive tween 使用 `1 - (1 - t) ** 5` easeOut 与 `requestAnimationFrame`；Compose 侧用 `withFrameNanos` 按同一公式逐帧更新。`play()` 在动画进行中应 no-op，避免重复点击重启动画。
- Naive 格式化使用浏览器 `Intl.NumberFormat`，分隔符和小数点来自 locale；Compose Desktop 使用 JVM `Locale`、`NumberFormat` 和 `DecimalFormatSymbols`。绝大多数 locale 语义一致，但极少数细节可能跟随 JDK 数据而不是浏览器 Intl。
- Naive 的 `play()` 是唯一 exposed method；Compose 侧用 `NativeNumberAnimationController.play()` 映射。`onFinish` 在动画完成后触发。Number Animation 没有 slots、事件之外的 controller 能力或主题 token，不要伪造。

## 2026-06-15 Time 接入记录

- Naive Time 官方常规示例顺序为 basic、type、format、relative、unix、timezone；zhCN 的 `timezone-debug` 不进入常规 demo。
- Time 没有独立 styles / token，源码只输出格式化后的时间文本，默认包 `<time>`，`text=true` 时输出纯文本。Compose 没有 DOM `<time>` 语义，`text` 保留为兼容 no-op；文本样式继承当前 `TextStyle` / `LocalContentColor`。
- Naive 默认值对齐：`type = datetime`、`unix = false`、`time/to` 缺省时使用 setup 时刻的 `Date.now()`。Time 不会自己定时刷新；需要实时变化应由调用方更新 `time`。
- Naive 使用 `date-fns format` / `formatDistanceStrict` 和 `date-fns-tz formatInTimeZone`。Compose 侧使用 JVM `java.time`，支持官方 demo 常用格式 token，并映射到 `DateTimeFormatter`；复杂 date-fns token 需要按 JVM pattern 调整，这个差异必须写进 API。
- `unix=true` 时 Naive 使用 `fromUnixTime`，number 视为秒级 Unix 时间戳；Compose 侧也把 `time` / `to` 乘 1000 转成毫秒。
- 相对时间 Compose 侧提供年、月、日、小时、分钟、秒的 strict 距离和中英文后缀，覆盖官方 demo 与常见使用；它不是完整 date-fns locale 复刻。

## 2026-06-15 Timeline 接入记录

- Naive Timeline 官方常规示例顺序为 basic、size、item-placement、horizontal、customize-icon；zhCN 的 `nested-debug` 不进入常规 demo。
- Timeline 默认值对齐 Naive：`horizontal = false`、`itemPlacement = left`、`size = medium`、`iconSize = undefined`。Compose 侧 `NativeSize.Tiny/Small` 在 Timeline 中按 Medium 视觉处理，因为 Naive 只提供 medium / large。
- TimelineItem 默认值对齐 Naive：`lineType = default`、`type = default`，支持 `color` 覆盖圆点边框或自定义 icon 颜色，支持 header/icon/defaultContent/footer slots。最后一项隐藏后续连接线。
- Timeline token 已接入 `NativeTimelineTokens`、`NativeComponentThemeOverrides.timeline`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。标题、内容、meta、线条、类型色、字号、间距和图标尺寸应来自 token。
- Naive 通过 CSS 绝对定位让垂直线跟随 item 实际高度；Compose 侧在 item 外层 `drawBehind` 按最终高度绘制连接线，避免内容多行时轴线截断。
- Naive Timeline 垂直 item 本身是 `width: 100%`；`itemPlacement=right` 时 timeline 轴绝对定位到 item 右侧，轴容器宽度是 `iconSize`，内容用 `margin-right: iconSize + 12px` 且 `text-align: right`。Compose 侧 item 外层必须 `fillMaxWidth()`，右置轴线坐标按 item 实际宽度计算，右置内容 `fillMaxWidth().padding(end = iconSize + 12.dp)`，否则轴线会停在内容自然宽度附近或离右侧差 12dp。
- Naive horizontal item 是自然宽度内容加 `padding-right: 40px`，timeline line 宽度跟随当前 item 的含 padding 宽度，不是固定 160dp。Compose 侧 horizontal item 需要按内容自然宽测量，再把 40dp padding 计入轴线宽度和 item 宽度。不要用 `wrapContentWidth(unbounded = true)` 的默认居中对齐复刻 flex row；如果需要 wrapContentWidth，必须 `align = Alignment.Start`，否则固定/宽约束下首项左侧会出现空白。
- Naive Timeline large 标题使用 `titleMarginLarge = -2px 0 6px 0`，且自定义 `iconSize` 大于标题行高时，轴点 top 计算也可能为负。Compose `padding` 不接受负值，不能直接把负 margin / 负 top 映射为 padding；应拆成非负 top padding 与 `Modifier.offset(y = negativeDp)`，保留视觉上移但避免运行时崩溃。
- Naive horizontal demo 外层使用 `overflow: auto`；Compose demo 使用 `NativeScrollbar(xScrollable = true)` 包裹横向 Timeline。
- Naive 的 class/style、CSS 变量和 DOM 结构不作为 Compose API 暴露；使用 `modifier`、slots 和 theme token 表达。Timeline 没有事件、controller 或命令式 methods。
- 本轮补齐了 `NativeComponentThemeOverrides.merge` 中 descriptions/statistic 的 merge 链路遗漏；新增 component token 时必须确认 data class、merge、semantic applyOverrides、buildSemanticTokens 四处同时接入。

## 2026-06-16 Code 接入记录

- Naive Code 官方示例顺序为 basic、inline、softwrap、line-numbers；常规 demo 不展示 debug 示例。Compose demo 侧保持这四个示例顺序，并补一段预备条件说明高亮器不是内置依赖。
- Code 的核心 API 很窄：`code`、`language`、`trim`、`highlighter`、`hljs`、`uri`、`inline`、`wordWrap`、`showLineNumbers`、`internalFontSize`、`internalNoHighlight`。Compose 侧正式 API 是 `NativeCodeHighlighter`，`hljs` 只作为 Naive 风格兼容别名；`NativeConfig.codeHighlighter` 提供全局高亮器，局部参数优先于全局配置。
- Naive 不内置 highlight.js；Compose 侧不能直接复刻 JS 对象注入，但可以保留“局部 / 全局高亮器”语义。当前实现提供轻量默认高亮，默认覆盖 JS/TS、Kotlin/Java、Python、C/C++ 的常见 token，其他语言退回通用词法或纯文本；指定高亮器时优先用用户高亮器。
- `trim` 只应影响高亮输入，不应悄悄改变纯文本 fallback；`showLineNumbers` 在 `inline` 和 `wordWrap` 下不生效。桌面端没有 DOM `<code>` 语义，`text` / `uri` / `inline` 的差异以 Compose 文本与布局方式表达。
- Code 没有事件、controller 或命令式 methods；需要 label、prefix、suffix 时推荐组合 `NativeStatistic`，不要把 Code 做成一套新文本底座。
- Code 的默认轻量高亮不是 highlight.js 复刻，目标是“开箱能读常见代码”。已扩展语言 profile：JS/TS、Kotlin/Java、Python、C/C++、C#、Go、Rust、Swift、Dart、PHP、Ruby、Scala、SQL、Shell、JSON/JSONC、YAML、HTML/XML、CSS、Markdown；未知语言走通用词法，`plaintext` / `text` / `txt` 保持纯文本。后续如需精准语法，应通过 `NativeCodeHighlighter` 或 `NativeConfig.codeHighlighter` 接入外部高亮器，而不是把默认正则无限加重。
- Code 深色主题仍沿用 Naive/Atom One Dark 的主色相，但 Compose 侧普通文本、行号和注释需要比 Naive token 略提亮，避免深色卡片中正文和注释不可读；浅色主题保持 Naive/Atom One Light 色值。

## 2026-06-16 Log 接入记录

- Naive Log 官方示例顺序为 size、event、scroll、highlight、loading、auto-bottom；`debug` 不进入常规 demo。Compose demo 侧按该顺序使用单列文档卡片，并补预备条件说明高亮器不是内置 highlight.js。
- Naive Log 默认值对齐：`loading=false`、`trim=false`、`fontSize=14`、`lineHeight=1.25`、`rows=15`、`offsetTop=0`、`offsetBottom=0`。`rows * lineHeight * fontSize` 决定视口高度，Compose 侧使用同一公式并对异常小值做下限保护。
- Naive `log` 非空时优先于 `lines`，空字符串不优先；Compose `NativeLog` 也使用 `!log.isNullOrEmpty()` 判断，并按 `\n` 拆行。
- Naive `language !== undefined` 才启用高亮，每一行通过 `NLogLine` 和 `hljs` 渲染；Compose 侧按行复用 `NativeCode` / `NativeCodeHighlighter`，`hljs` 只作为 Naive 风格兼容别名，正式推荐 `highlighter` 或 `NativeConfig.codeHighlighter`。
- Naive Log 行样式是 `pre-wrap` + `word-break: break-word`，不是横向代码滚动。Compose `NativeLogLine` 调用 `NativeCode(wordWrap = true)`，让长日志在视口内换行。
- `requireMore` 和 `reachTop/reachBottom` 要区分：滚动位置到达边界时三者按方向触发；已经在边界继续滚轮时只触发 `requireMore`，且 Naive 对 wheel handler 做 300ms throttle。Compose 侧必须走 `NativeScrollbar(onScroll)` 分发位置变化事件，不要用外层 `LaunchedEffect(scrollState.value)` 猜 scroll event，否则 silent 和真实用户滚动容易串扰。
- `scrollTo({ top/position, silent })` 映射为 `NativeLogController.scrollTo(...)`；`silent=true` 只吞掉下一次命令式 scroll/wheel 对应的 reach/require 回调，不能用多帧计数长期抑制，否则后续用户在边界继续滚轮会没有 `requireMore`。Naive 的弃用 `scrollToTop/scrollToBottom` 不在 Compose 侧额外暴露。
- Log 官方 scroll demo 不是单纯 controller 演示，而是用四个按钮验证 `silent=false/true` 对事件的影响，并且接 `requireMore/reachTop/reachBottom`。Compose demo 应通过全局 Message host 展示这些事件；为了避免“触底事件追加日志后底部位置变化”干扰 silent/重复点击验证，scroll demo 不要自动追加日志，加载追加行为留给 event demo。
- Loading UI 是右上角 34dp 高的胶囊，复用 `NativeSpin` 和 `NativeThemeDefaults.locale.loadingText`；Log token 只覆盖 loading 胶囊，正文文字和高亮颜色继续来自 Code token。
- Naive 的 DOM class/style、HTML scroll event 对象不作为 Compose API 暴露；使用 `modifier`、controller、回调、slots/highlighter 与主题 token 表达可组合能力。

## 2026-06-17 Calendar 接入记录

- Naive Calendar 官方常规示例只有 basic，demo entry 带 `<!--single-column-->`；Compose demo 侧使用 `DocCardColumn`，保留 basic 并额外提供 header slot 与主题覆盖示例。
- Calendar 默认值对齐 Naive：`defaultValue = null`、`value = undefined/null`、`height = 720px`、标题字号 22px、表格单元 padding 10px、选中条 3px。`defaultValue` 同时决定初始展示月份，`value` 只控制选中日期。
- Calendar 使用 `dateArray(..., strip = true)` 的月视图语义：根据当月需要生成 4/5/6 行，而不是永远 6 行。单元格首行显示 weekday，非本月日期 muted 但仍可点击；点击外月日期会切换 panel 并触发 `onPanelChange`。
- Naive locale 的 `firstDayOfWeek` 语义需要小心：Calendar 复用 `dateArray(..., strip = true)`，`0` 最终表现为周一开头，`6` 表现为周日开头。strip 模式下 `protectLastMonthDateIsShownFlag = false`，如果当月 1 号已经落在第一列，就不补上一整周的上月日期；例如 2026-06 在 zh-CN 下应从 2026-06-01 开始。
- Calendar token 已接入 `NativeCalendarTokens`、`NativeComponentThemeOverrides.calendar`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。文字、边框、hover、今天、选中条、高度和 padding 都应来自 token。
- Calendar 没有命令式 methods；`default` / `header` slots 映射为 `NativeCalendarCellScope` / `NativeCalendarHeaderScope`。Naive 的 class/style 和 DOM title 不作为 Compose API 暴露。
- Calendar 网格边框不要拆给每个 cell 单独绘制；Compose 中子项背景、1dp 半像素和父层 clip 容易导致边框缺口、重叠或两端显示不全。父级应按最终 7 列和 4/5/6 行统一绘制内部线与外框，选中 3dp 底条也放在同一坐标体系最后绘制，复刻 Naive `bottom: -1px` 覆盖底边线的效果。
- Calendar 日期头要按 Naive CSS 的 `height: 1em` + `padding-bottom: .75em` 理解，不是普通居中 Row。日期圆点尺寸为 `1.8em`，因为 flex 居中会自然上移 `0.4em`，再加 `margin-left: -0.4em`；Compose 侧应使用负 offset 复刻这个位置，否则日期、星期和 slot 内容会显得不在同一套排版节奏里。
- Calendar demo 如果不是专门演示 cell slot 组合能力，不要在单元格里放 `NativeTag` 这类强控件感内容；Tag 的边框和高度会让人误判 Calendar 日期排版。自定义 header 和主题覆盖示例应优先保持格子内容干净，只展示对应 API 的效果。

## 2026-06-17 Table / Pagination 接入记录

- Naive Table 官方常规示例顺序为 basic、bordered、size、single-column、single-line、striped；`rtl-debug` 不进入常规 demo。Compose demo 侧保持该顺序，并使用 `DocCardColumn`，因为 Naive entry 带 `<!--single-column-->`。
- Table 默认值对齐 Naive：`bordered = true`、`bottomBordered = true`、`singleLine = true`、`singleColumn = false`、`striped = false`、`size = Medium`。`Tiny` 作为 NativeUI 尺寸兼容按 Small 视觉处理。
- Table 是静态展示组件，不承担排序、筛选、选择、分页；复杂数据交互必须走 Data Table。Compose 侧提供 DSL 入口 `NativeTable { thead { tr { th(...) } } tbody { tr { td(...) } } }` 映射 Naive 的 n-table/n-thead/n-tbody/n-tr/n-th/n-td 心智模型，数据驱动便利用法命名为 `NativeSimpleTable`，避免 JVM 泛型擦除与 `headerRows/bodyRows` 入口冲突。
- Table 行列归一按所有 header/body 行最大列数补空单元格；列宽取每列第一个显式 `width`，未指定列不能用 Row weight 等宽平分，必须近似 Naive / HTML table auto layout：先按单元格固有内容宽度算列基础宽度，再按固有宽度比例把剩余宽度分配给可伸缩列，避免 `...` 这类短内容列被撑宽。当前 Compose 侧使用自定义 `Layout` 统一解析列宽和行高，边框仍用 drawBehind 画线，避免子项 border 叠线变粗。
- Table 普通文本应该可选中，表格文本样式默认带 `fontFeatureSettings = "tnum"`，对齐 Naive 的 `font-variant-numeric: tabular-nums`；表头仍保持单行不换行语义。
- Table token 已接入 `NativeTableTokens`、`NativeComponentThemeOverrides.table`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。边框、表头/表体背景、斑马纹、文字、字号、行高和 padding 都应来自 token。
- Naive Pagination 官方常规示例顺序为 basic、simple、slot、quick-jumper、size、size-picker、disabled、item-count、prev、prefix、page-size-option、display-order；`rtl-debug` 不进入常规 demo。Compose demo 侧保持该顺序。
- Pagination 默认值对齐 Naive：`simple = false`、`defaultPage = 1`、`defaultPageCount = 1`、`showSizePicker = false`、`pageSizes = [10]`、`showQuickJumper = false`、`pageSlot = 9`、`displayOrder = [Pages, SizePicker, QuickJumper]`、`showQuickJumpDropdown = true`、`size = Medium`。
- Pagination 的 `itemCount` 优先于 `pageCount` 计算总页数；`defaultPageSize` 优先于 `pageSizes.first()`，都没有时使用 10。`onUpdatePage` / `onUpdatePageSize` 同时支持受控和非受控状态，pageSize 变化后当前页越界时收回到最后一页。
- Pagination 页码省略算法按 Naive `createPageItemsInfo` 复刻，并通过测试覆盖 1/2 页、左右 split、fastBackwardTo/fastForwardTo、options 和 `showQuickJumpDropdown=false`。省略项点击仍执行快跳；开启 `showQuickJumpDropdown` 时 hover 省略项会用 Popup + Select option 样式显示 60dp 宽的可跳转页下拉，接近 Naive 的 Popselect。Popup 菜单内如果使用 `fillMaxHeight()` 的滚动条，外层必须给确定高度或 max-height 参与测量，否则 Compose Desktop Popup 会按窗口高度拉伸成整条浮层。
- Pagination 默认上一页/下一页、快退/快进和省略号图标直接对齐 Naive `_internal/icons` 的 SVG path。Compose Canvas 绘制时不能把 SVG path 的 cubic 控制点当折线点连接，否则箭头会变成手绘折线形状；应保留 `cubicTo` 曲线语义，并按原始 viewBox 缩放。
- Pagination token 已接入 `NativePaginationTokens`、`NativeComponentThemeOverrides.pagination`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。文字、边框、活动态、disabled、按钮尺寸、图标尺寸、输入宽度、每页条数选择宽度等都应来自 token。分页 locale 文案在 nativeui JSON 中使用 `pagination.goto` 和 `pagination.selectionSuffix`。
- Pagination 按钮默认/hover/pressed 背景在 Naive 中都是透明，disabled 按钮才使用 `itemColorDisabled`。Compose 侧做按钮 disabled/enabled 动画时，透明端点必须用 `itemColorDisabled.copy(alpha = 0f)`，不能用原始 `Color.Transparent`，否则会从透明黑插值到禁用背景，出现先深后浅的闪烁。
- Data Table 分页条必须复用 `NativePagination`；`NativeDataTablePagination` 只保留 DataTable 数据切片相关的轻量配置。后续做 Data Table 二批时，如果需要完整分页 slots，应优先扩展/组合 `NativePagination`，不要再在 DataTable 内部复制页码按钮逻辑。
- Data Table 不能直接包静态 `NativeTable` 高层组件，因为它需要分组表头、选择/展开列、排序/筛选、loading、empty、summary 和滚动同步等动态结构；但边框绘制和列宽分配这类底层表格规则必须复用 Table helper，避免 Table / Data Table 两套基础行为漂移。DataTable 未指定宽度列走 `nativeTableResolveColumnWidths`，不再手写等分剩余宽度。
- Data Table 本地分页必须以过滤/排序后的本地数据为准，`pagination.pageCount` 只在 `remote = true` 时才作为服务端总页数来源；筛选后默认停留当前页并夹到最后一页，或按 `paginationBehaviorOnFilter = First` 回第一页。这个语义对齐 Naive Data Table 的 `pagination-behavior-on-filter`。
- Data Table 分组表头不能只 flatten 叶子列渲染，父级表头必须按叶子列跨度计算 `colSpan`，叶子列则按最大深度计算 `rowSpan`。Compose 侧的 header 布局需要把每个 header cell 按叶子起始位置放置，否则多层表头会错位。
- Data Table 选择列的 `disabled` 应排除单行选择，并排除当前页全选统计；`renderCell` 是列级 `render` 之前的全局兜底单元格渲染。summary 位置可在 top/bottom 间切换，默认仍在底部。

## 2026-06-17 Data Table 收尾记录

- Data Table 对照 Naive `src/data-table/src/interface.ts`、`DataTable.tsx`、`use-table-data.ts`、`use-group-header.ts`、`use-check.ts`、`styles/index.cssr.ts` 和 zhCN demo entry 补齐文档覆盖：row-props、merge-cell、multiple-sorter、custom-select、fixed-header-column、virtual、tree、editable、context-menu、export-csv 等能力在 Compose demo 中都有对应示例。
- Compose 侧 `NativeDataTable` 复用 `NativePagination` 渲染分页条，复用 `nativeTableResolveColumnWidths` 处理未指定宽度列，避免 Table / Data Table 列宽规则漂移。DataTable 不直接包 `NativeTable`，因为它需要选择、展开、分组表头、筛选/排序、summary、loading、empty、滚动和固定列等动态结构。
- Naive 的 `row-class-name` / `row-props` / `cellProps` / class/style 在 Compose 中映射为 `rowProps`、`rowModifier`、`NativeDataTableRowProps.backgroundColor`、`cellModifier` 和 `NativeDataTableCellStyle`。行背景不能只画在 Row 外层，否则会被单元格背景覆盖；需要作为单元格背景优先级参与绘制。
- 固定列用 `NativeDataTableFixedMetrics` 按列组累计左右 offsets，表头、正文和 summary 共用同一套 fixed 计算。多列 left/right fixed 不能只按单列宽度贴边，否则多个右固定列会重叠。
- `maxHeight` / `minHeight` 是表体高度语义；`onScroll` 必须监听真实表体 `ScrollState`，虚拟滚动时用 LazyList 的首项索引和行高 offsets 近似滚动 top。`heightForRow` 不能低于 `minRowHeight`，否则虚拟滚动位置和行内容高度会不一致。
- `titleColSpan` 对叶子表头也必须影响实际 header cell 宽度；不能只在 header model 中记录跨度。`virtualScroll` 下 `rowSpan` 不生效，这一点和 Naive 一致，普通 body 下保留 `colSpan` / `rowSpan`。
- `controller.downloadCsv()` 在 Compose Desktop 返回 CSV 字符串，不执行浏览器下载；`getCsvCell` / `getCsvHeader` 用于定制文本。真实保存文件应由调用方组合文件选择器或 IO。
- Data Table demo/API/i18n 必须同步更新，不能保留“固定列、虚拟滚动、列拖拽、合并单元格、CSV 未实现”的旧文案。Compose 差异应写成可用替代方案，而不是未完成项。

## 2026-06-18 Data Table 交互纠偏记录

- Data Table 行点击不能使用行级 `Modifier.clickable`，否则会抢占单元格文本选择。Compose 侧使用非消费型 pointer 手势，只在主键短点击且 release 未被子节点消费时触发行点击；拖选文本、复选框、展开按钮和筛选/排序控件应优先处理事件。
- Naive `sortOrder=false` 表示“当前清空但仍处在受控模式”。Compose 的 `NativeDataTableColumn.sortOrder: NativeDataTableSortOrder?` 只能表达 ascend/descend/null，因此用 `sortOrderControlled=true` 映射这个受控空态；受控列存在时内部排序状态不应参与渲染或排序。
- Header 点击清空多列排序时应只移除当前列，`controller.clearSorter()` 才是全清。多列排序状态只保留 `sorterPriority > 0` 的列并按 priority 降序比较；点击普通单列排序会替换掉已有多列排序，对齐 Naive `getUpdatedSorterState`。
- `onUpdateSorter` 应从更新后的 sorter 列表取第一项或 null，而不是直接回传当前点击列的 next state；否则全清或受控排序清空会把外部状态带回旧值。
- 合并单元格不能用“上一行扫描”或按 raw colSpan 盲跳列。普通表体应维护行列坐标占位，rowSpan/colSpan 覆盖到的坐标不再渲染；当前单元格 `colSpan=0` / `rowSpan=0` 只隐藏当前格，不应误跳过后续列。`virtualScroll` 下仍禁用 rowSpan，保持 Naive 行为。
- Data Table 后半段 demo 不应只用一个 controller 示例概括所有高级能力；custom sorter、controlled page/filter、controlled multiple sorter、render header/custom style、CSV 等官方语义要有可直接运行的 Compose 示例，并同步 API/i18n。
- Data Table 默认表头内容与默认正文文本必须在解析后的列宽内 `fillMaxWidth()`，再按 `align` / `titleAlign` 做文本对齐；只靠外层 `Box(contentAlignment)` 放置自然宽文本，会让右对齐列的表头、排序图标和正文视觉上不在同一列线上。
- Data Table 文本选择只能包默认文本渲染，不能包整行或自定义 `render` 内容。行级 `SelectionContainer` 会让按钮、checkbox、右键菜单等交互控件被选择手势抢事件；默认文本使用局部 `SelectionContainer`，自定义按钮/Tag/Input 等 slot 由调用方按控件语义自行决定是否可选。
- 选择列带头部下拉菜单时，checkbox 仍应保持和表体选择框同列居中，下拉箭头作为右侧附加控件，不参与 checkbox 居中计算。Naive 的 `options: ['all', 'none', custom]` 语义中 all/none 作用于整张已过滤表格，自定义项接收当前页数据；Compose 侧用 `NativeDataTableSelectionAction.All/None/Custom` 表达。
- Data Table 列宽拖拽需要拖动中实时更新列宽，松手时才触发 `onUnstableColumnResize`；手柄应有可见 50% 高度竖线、横向 resize 光标和高于表头点击层的 zIndex。固定列表头与表体一样需要先放普通列再放 fixed 列，避免横向滚动时普通列覆盖 fixed header。
- Naive 右键菜单 demo 会先隐藏 Dropdown 再在 `nextTick` 中用新的 `clientX/clientY` 打开；Compose 手动定位 Dropdown 也应先清掉 show 状态、下一帧再显示，并消费表格行的 secondary press，避免旧弹层命中区域或行点击/选择逻辑干扰菜单项点击。
- Data Table 这类包含二十多个重型卡片的文档页不应连续帧快速挂载全部 demo。`DocCardColumn` 可传 `initial/chunkSize/frameDelay`，重页面用更小 chunk 和更大 frame delay 分摊 composition，普通页面保持默认节奏。
- Data Table 默认文本选择只能包实际文本，不应让 `SelectionContainer` 填满单元格；否则空白区域会变成文本光标、行点击被抢，右键还会露出 Compose Desktop 的禁用复制菜单。若 rowProps 提供右键菜单，secondary press 要在 Initial pass 消费，优先于系统文本选择菜单。
- 固定右列的粘滞坐标要使用表体有效可视宽度；当 `scrollX` 造成横向滚动且 `maxHeight` 触发竖向滚动条时，需要扣除竖向滚动条宽度，否则右 fixed 列会贴到滚动条后方，表头/表体横向滚动时看起来有列不动、有列被滚走。列宽拖拽按 Naive `ResizeButton` 语义使用按下时真实单元格宽度 + 鼠标总位移，不按每帧 delta 叠加。
- Naive Data Table 拖拽列宽后会把 `resizedWidth` 同时作为 width/minWidth/maxWidth 写回列样式；Compose 侧解析 `resizedWidths` 时也应先按列的 min/max clamp，再把该列当作固定宽参与剩余宽度分配，避免被 `fillMaxWidth` 二次拉伸或被 `maxWidth` 截断后留下空白。
- Data Table 列宽拖拽时，拖拽列左侧的已解析列宽不能被剩余空间重新分配影响；如果拖窄后需要补齐视口，优先让拖拽列右侧可扩展列吸收剩余空间。否则在 Naive 官方列宽拖拽 demo 中拖 `Length` 会导致左侧 `Title` 跟着变宽/变窄。
- 固定列表头的背景和边框必须在 sticky/offset 修正之后绘制。Compose modifier 顺序如果先 `background()` 再 `offset()`，文字会固定到视口边缘，但背景仍跟随滚动层移动，横向滚动后普通列表头文字会透到 fixed 表头下面，出现类似 `AgeRow1` 的叠字。
- Data Table 固定列不能只在单元格内部用 `Modifier.offset` 模拟 sticky；那会让背景、命中区和普通列绘制顺序仍留在滚动流中，横向滚动时普通列会从 fixed 列下方穿透。Compose 侧应在 header/body/summary 的父 `Layout.placeRelative` 阶段计算 fixed 单元格最终 x 坐标，并按 Naive CSS z-index 保持 left fixed > right fixed > normal。
- Naive Data Table 官方 `fixed-header-column` 和 `virtual` 是两个独立 demo：固定头列 demo 使用 46 行、分页 pageSize 10、`max-height=250`、`scroll-x=1800`；大量数据 demo 使用 5000 行、同一组固定列、无分页并开启 `virtual-scroll`。不要再把二者合成一个“固定头、固定列与大量数据”示例。
- 固定列边界阴影按 Naive active fixed column 语义处理：左侧只在横向滚动后给最后一个 left fixed 列的右侧投影，右侧只在未滚到最右时给第一个 right fixed 列的左侧投影。Naive 使用 `::after/::before` 向固定边界外延 36px、实际 inset shadow 为 12px；Compose 侧应画外延渐变，颜色 token 浅色 alpha `.18`、深色 alpha `.36`。
- 右固定列放置坐标和右固定列阴影激活不能共用同一个 viewport：放置坐标在有竖向滚动条时使用扣除滚动条后的有效宽度，避免右 fixed 列贴到滚动条后方；阴影激活必须使用真实横向滚动视口宽度，才能在实际滚到最右端时和 Naive `deriveActiveRightFixedColumn()` 一样取消右侧阴影。

## 2026-06-23 Data Table demo 对齐收尾记录

- Data Table demo 页应按 Naive zhCN entry 的常规示例顺序展示：basic、empty、border、size、row-props、merge-cell、filter-and-sorter、pagination-behavior-on-filter、multiple-sorter、custom-sorter、column-draggable、select、select-single、custom-select、group-header、controlled-page、controlled-filter、controlled-sorter、controlled-multiple-sorter、fixed-header、fixed-header-column、summary、ellipsis、ellipsis-tooltip、expand、render-header、custom-style、ajax-usage、virtual、virtual-x、custom-filter-menu、tree、flex-height、striped、simple-editable、switchable-editable、context-menu、async-expand、render-cell、export-csv。debug 示例不进入常规 demo。
- `NativeDataTableColumn.ellipsisTooltip`、`renderFilterIcon`、`renderFilterMenu`、`renderSorterIcon` 分别映射 Naive 的 ellipsis tooltip、自定义过滤图标、自定义过滤菜单和自定义排序图标 demo。`renderFilterMenu` 的 scope 必须提供当前 values、`setValues` 和 `hide`，让调用方可以用受控状态同步菜单。
- `virtualScrollX` / `virtualScrollHeader` 在 Compose 侧目前是兼容 API：demo 和 API 表展示完整参数组合，但横向列仍全量渲染，不等价于 Naive 的横向虚拟列裁剪。文档必须明确这个差异，避免误导为千万级单元格能力已经完成。
- Naive `flex-height` 依赖 CSS 高度和 table-layout；Compose 侧不暴露同名 prop，demo 用外层固定高度、`Modifier.weight(1f)` 和 `maxHeight` 表达相同使用场景。API 差异中应写成 Compose 布局替代方案。
- Data Table 默认文本选择不能跨 fixed 列层级包多个 `SelectionContainer`。Compose Desktop selection registrar 会在不同父 Layout 层之间计算 common ancestor，固定列和普通列混合选择可能抛出 `layouts are not part of the same hierarchy`；当前策略是固定列默认文本不包选择容器，普通列默认文本保持可选，自定义 render 内容由调用方决定。
- 列宽拖拽后不要再为了填满 viewport 自动把右侧剩余宽度摊给其他列；拖哪列只稳定改变哪列。否则 Naive 官方 column-draggable demo 中拖动一个手柄会让旁边列看起来跟着变化，交互不可预期。需要铺满时应通过列的 minWidth/width/scrollX 设计，而不是拖拽后隐藏地重新分配。
- Demo 的“查看代码”必须与实际示例 API 一致，但可以省略数据构造和冗长 UI 文案；远程异步、CSV、异步展开这类 demo 要展示真实状态流，不要只放占位调用。
- Data Table 选择列表头下拉的触发器会和 Popup `dismissOnClickOutside` 处在同一次鼠标事件链上；触发器需要在 Initial pass 消费 press/up，并按按下瞬间的 open 状态计算最终值，避免“再次点击箭头关闭后又被 release 打开回来”。
- Naive `switchable-editable` demo 的 ShowOrEdit 语义是点击展示内容进入编辑、下一帧聚焦输入框，并在 `change` 或 `blur` 时提交退出。Compose demo 侧应同时处理 `onBlur`、`onChange` 和 `onEnter`，并用一次性提交 guard 避免 Enter 后 blur 重复写回。
- Naive DataTable `loading` 下会让 `doCheck`、`doUncheck`、`doCheckAll`、`doUncheckAll` 直接 return；Compose 侧不能只画 loading 遮罩，还要禁用表头全选、选择菜单、行选择、展开列和树形展开入口，避免加载中改动选择/展开状态。
- DataTable 高度 API 文档要保持 nullable 默认语义清楚：`headerHeight = null`、`minRowHeight = null` 时都跟随当前 size 的默认行高，`heightForRow` 返回值最终要被 `minRowHeight` 或默认行高兜底，不允许压到更低。
- DataTable 这类重文档页不能只依赖 `DocCardColumn(initial/chunkSize/frameDelay)` 分帧挂载；分帧只缓解首屏 composition，不能减少滚动时已挂载 demo 的测量和绘制。`DocLazyPage` 应使用真正的 `LazyColumn`，重页把每个 demo card 拆成独立 lazy item，让滚出视口的 DataTable 离开组合树。
- `DocLazyPage` 的滚动底座必须放在 `nativeui` 模块内（当前为 `NativeLazyScrollbar`），由组件内部提供 `LocalNativeLazyViewportBounds` / `LocalNativeLazyScrollSignal`，否则 demo 模块无法访问 nativeui 的 internal lazy image locals，Avatar/Image 等懒加载示例也会失去滚动信号。
- 不要在 DataTable 这类动态高度文档页用“滚动中骨架屏/占位”替代真实 demo 内容。占位会改变 Lazy 列表可见项高度，导致滚动条 thumb 长度跳变、拖动映射漂移和停顿感。优化应优先使用真实 `LazyColumn` 拆 item，并让 `NativeLazyScrollbar` 通过 `estimatedItemSize` 与已测高度缓存稳定估算滚动比例。
- `NativeLazyScrollbar` 拖动滚动条 thumb 时不要反复按绝对位置 `scrollToItem()`。重文档页每次绝对定位都会触发大量 Lazy item 重挂载，并且新测量高度会让 thumb 长度/位置在拖动中跳变。拖动期间应冻结本次 thumb 高度和 rail 映射，用 `LazyListState.dispatchRawDelta()` 做像素级增量滚动；点击轨道跳转才使用一次性绝对定位。
- DataTable 这种包含很多重型 demo card 的 `DocLazyPage` 需要用 `LazyLayoutCacheWindow` 提前准备视口外内容，减少滚轮滚到下一张表格时的首帧组合/测量停顿；普通轻页面保持默认 0 cache window，避免无意义占内存。
- 滚动信号不能作为频繁变化的 CompositionLocal 值直接传给文档内容树；应传稳定 holder，再更新 holder 内部 state。否则每次滚动都会让 provider 下的 Lazy 内容被 CompositionLocal 变化牵动，重页面会出现滚轮卡顿。只有 `NativeImage(lazy=true)` 这类真正读取信号的组件应响应变化。
- Lazy 滚动条拖到轨道顶部/底部时必须强制滚到真实首/尾 item，不能只按估算总高度换算；动态高度页面的估算高度永远可能偏差，否则会出现 thumb 到底但页面没到底。

## 2026-06-24 Popover 接入记录

- Naive Popover 官方常规示例顺序为 basic、trigger、delay、no-arrow、event、placement、raw-content、style、trigger-width、manual-position、slots；width/hoist/nested/z-index/center-arrow/rtl 等 debug 示例不进入常规 demo。Compose demo 侧按该顺序接入，并额外提供 theme 覆盖示例。
- Popover 不能继续复用 Slider tooltip token；Compose 侧新增 `NativePopoverTokens`，并完整接入 `NativeSemanticTokens`、`buildPopoverTokens`、`NativeComponentThemeOverrides.popover`、override merge 与 `applyOverrides`。默认数值对齐 Naive `_common.ts`：space 6dp、spaceArrow 10dp、arrowHeight 6dp、padding 8dp x 14dp、borderRadius 3dp、fontSize 14sp。
- `NativePopupLayer` 的 `NativeFollowerPositionProvider` 新增 `flip: Boolean = true`，默认不影响既有 Select/Dropdown/Tooltip 等调用。Popover 的 `flip=false` 语义应只禁用翻转，仍保留 viewport margin clamp，避免弹层完全跑出窗口。
- Popover 与 Tooltip 共享触发状态机心智：Hover/Click/Focus/Manual、hover delay 100ms、duration 100ms、keepAliveOnHover=true、fade + scale `.85 -> 1` 150ms。Popover 独有 header/footer、scrollable、raw、width=trigger、manual x/y 和 controller。
- Naive `setShow(show)` 只更新非受控内部状态，不主动触发 `on-update:show`；Compose `NativePopoverController.setShow()` 按这个语义实现。受控模式推荐通过 `show` + `onUpdateShow` 管理。
- Naive `width="trigger"` 在 Compose 侧用 `NativePopoverWidthMode.Trigger` 表达，通过测量触发器实际宽度设置弹层宽度。手动定位 `x/y` 使用窗口像素坐标，demo 通过 `LayoutCoordinates.positionInWindow()` 加局部 pointer position 转换；它不是浏览器 `clientX/clientY`。
- Naive 的 class/style/to/z-index/displayDirective 等 DOM/teleport 参数不暴露同名假参数；Compose 文档应说明用 `modifier`、尺寸参数、Popup 层和 `NativeConfigProvider` 主题覆盖替代。content/header/footer style 中常见的 padding 调整映射为 `contentPadding`、`headerPadding`、`footerPadding`。
- Popover raw 模式不添加默认背景、圆角、文本样式和 padding，但仍走 Popup 动画和定位。`overlap=true` 会自动隐藏箭头并使用 0 gap；start/end 箭头默认按 10dp 边距近似 Naive，`arrowPointToCenter=true` 时回到居中箭头。
- Naive Popover 箭头不是直接绘制三角形，而是在 `popover-arrow-wrapper` 中裁剪一个旋转 45 度的方块；Compose 侧也应使用“裁剪窗口 + 旋转方块”模型，避免三角边缘或外层面板阴影露出矩形底边。Popover 的 fade/scale 外层只做动画，阴影和圆角应放在 body 上，不能让箭头 sibling 参与整体 shadow 盒模型。
- Popover 的 shadow token 不应直接复用全局 `palette.shadow` 的低 alpha，否则 body-only 阴影在 demo 卡片和深色主题里几乎不可见；应按 Naive `boxShadow2` 的存在感给 Popover 独立 shadow 强度，并继续只挂在 body 上。
- Popover 的 Popup 内容需要给 body-only shadow 预留绘制空间，并在 `NativeFollowerPositionProvider` 中用 `contentInsetPx` 抵消这圈空间；否则 Popup 按内容边界测量后阴影扩散不足或被裁，看起来贴在页面上。`contentInsetPx` 默认 0，不应影响其他弹层调用。
- Naive Popover placement demo 是 `n-switch` 文本、`n-divider`、居中 CSS grid，不带额外说明文本。grid 模板为 5 个 `auto` 轨道、12px gap，按钮实际放在前 3 列，后 2 个空轨道仍贡献 gap；Compose demo 不应用等宽 `NativeGrid` 拉伸按钮，应使用自然测量的专用 demo layout 对齐源码。
- `overlap` 语义来自 `vueuc@0.4.65` 的 `VFollower overlap`：开启后跳过 flip，`top` 让弹层顶部贴触发器顶部，`bottom` 让弹层底部贴触发器底部，`left/right` 同理贴触发器对应边内侧，从而让弹层主体覆盖触发元素；这不是简单把普通弹出间距设为 0。覆盖模式的 transform-origin 也要使用 vueuc 的 overlap origin，而不是普通 Popover origin。

## 2026-06-25 Progress 接入记录

- Naive Progress 官方常规示例顺序为 circle、line、circle-offset、multiple-circle、dashboard、custom-indicator、color、no-indicator、height、processing、gradient；Compose demo 侧保持该顺序，并让“查看代码”覆盖实际示例 API。
- Progress token 已接入 `NativeProgressTokens`、`NativeComponentThemeOverrides.progress`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认数值对齐 Naive：线形轨道 8dp、内部指示标 16dp、圆形 120dp、多环 200dp、圆形字号 28sp、圆形字体粗细 400、圆形图标 36dp、线形图标 18dp，深色主题内部文字为黑色。
- Naive `type` 的 `line / circle / multiple-circle / dashboard` 映射为 `NativeProgressType`；`percentage: number | number[]` 在 Compose 中拆为 `percentage: Float` 与 `percentages: List<Float>`，多环为空时回退到单进度值。圆形和多环默认尺寸来自 token，但使用普通 `Modifier.size(...)`，调用方可以覆盖为 Naive demo 中的 120px 小多环。
- Naive 的 `color`、`rail-color`、`border-radius` 支持 CSS 字符串/数组/对象；Compose 侧分别用 `Color`、`List<Color>`、`NativeProgressGradient`、`Dp` 表达。线形复杂多值圆角通过 `borderShape` / `fillShape` 映射到 Compose `Shape`，普通场景仍优先用 `borderRadius` / `fillBorderRadius`。
- Naive 的 `rail-style` 是 CSS/DOM 样式对象，Compose 不暴露同名假参数；用 `railColor` / `railColors`、主题 token、`modifier` 和 shape 参数替代。`indicator-position` 是 `indicator-placement` 的旧别名，Compose 侧只保留 `indicatorPlacement`。
- Progress 没有命令式 methods/controller；进度由外部状态驱动。`processing` 只作用于 line 类型；circle/dashboard/multiple-circle 使用 Canvas arc 近似 SVG path 与 dasharray 语义，保留 Naive 的圆角线帽、渐变方向和 dashboard 默认 75 度缺口。
- MultipleCircle 在 Naive 根节点上是 `role="none"`，Compose 侧也不伪造单一 progressbar 语义；line/circle/dashboard 则提供 `ProgressBarRangeInfo`。多环中心内容只在 `showIndicator=true` 且提供 `indicator` 时显示。
- Progress 收尾复核时确认：带加减按钮的“查看代码”片段必须内联状态更新函数和 `NativeButtonGroup`，不能引用 demo 页私有 helper；API 表应明确无 events、无 methods、多环语义以及 per-ring `gradients/colors/railColors` 的优先级。

## 2026-06-26 Result 接入记录

- Naive Result 官方英文 entry 顺序为 s-404、s-403、s-500、s-418、info、success、warning、error、size、custom；中文 entry 漏列 error，但源码目录和英文 entry 都包含该示例，Compose demo 侧按完整英文顺序展示。
- `NativeResultStatus` 使用 Info / Success / Warning / Error / Status403 / Status404 / Status418 / Status500 映射 Naive 的 status 字符串；`NativeResultSize` 使用 Small / Medium / Large / Huge，对应 Naive Result 独有尺寸，不复用没有 Huge 的 `NativeSize`。
- Result token 已接入 `NativeResultTokens`、`NativeComponentThemeOverrides.result`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认数值对齐 Naive CSS vars：标题字号 26/32/40/48sp，正文 14/14/15/16sp，图标 64/80/100/125dp，标题上间距 16dp，描述上间距 4dp，content/footer 上间距 24dp，lineHeight 1.6em，title fontWeight 500。
- Naive 的 info/success/warning/error Result 图标使用内部填充 SVG 并按主题状态色 tint；Compose 侧复用 nativeui 已内置的 `message_info/success/warning/error` currentColor SVG 并按 Result token tint。403/404/418/500 是 twemoji 彩色图形，不应跟随主题 tint；`NativeResult` 只把组件需要的 4 个 SVG 复制进 `nativeui/src/commonMain/composeResources/drawable/`，分别为 403 -> `1f91a`、404 -> `1f914`、418 -> `1f375`、500 -> `1f635`，避免组件依赖 `nativeTwemoji` 全量资源包。
- Result slots 映射为 `content`、`footer` 和 `icon`。`icon` 可以放任意 Compose 内容，不限于图标；Result 没有事件、methods 或 controller。Naive 的 class/style/theme-class 等 Web 能力不保留同名参数，使用 `modifier` 与 `NativeComponentThemeOverrides.result` 替代。

## 2026-06-26 Skeleton 收尾记录

- Naive Skeleton 官方常规示例只有 basic、box、size；Compose demo 侧按这三个官方示例展示，并额外保留一个主题覆盖示例说明 `NativeComponentThemeOverrides.skeleton`。Card 页已有 Skeleton 组合加载示例，Skeleton 页不再额外塞组合卡片。
- Skeleton token 已补齐 Naive theme vars：`color`、`colorEnd`、`borderRadius`、`heightSmall`、`heightMedium`、`heightLarge`，并继续接入 `NativeComponentThemeOverrides.skeleton`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。
- Skeleton 默认尺寸对齐 Naive CSS：未设置 size/height 时高度为 1em 近似 16dp，宽度为 100%；`text=true` 按 `vertical-align: -0.125em` 近似上移 2dp；`sharp=true` 默认直角，`sharp=false` 使用 Skeleton token 圆角。
- `circle=true` 只有在设置 `width`、`height` 或 `size` 时才成为对应正方形；否则仍保持 Skeleton 默认 1em 高度和 100% 宽度，只是形状为 CircleShape。这是 Naive `mergedWidth = width ?? height ?? sizeHeight`、`mergedHeight = height ?? sizeHeight` 的映射。
- 单个 `NativeSkeleton` 的调用方 `modifier` 应作为外层约束先参与布局，再应用组件默认宽高；这样 `Modifier.width/height/fillMaxWidth(fraction)` 可以限制默认 100% 宽度。`repeat > 1` 时 modifier 作用于整体 Column，重复项保持同一内部尺寸。Naive 的 CSS string/number 尺寸在 Compose 侧用 `Dp` 和 `modifier` 表达。
- Skeleton 没有 slots、events、methods 或 controller；需要复杂加载布局时直接组合多个 `NativeSkeleton`。

## 2026-06-26 Carousel 接入记录

- Naive Carousel 官方常规示例顺序为 basic、arrow、autoplay、dots、vertical、space-between、slides-per-view、slides-per-view-auto、centered、effect、transition-name、hover、keyboard、mousewheel、simulate-drag、custom-arrow-and-dots、custom-card、custom-dots；Compose demo 侧按该顺序接入，并额外增加 theme 覆盖示例。
- `NativeCarousel` 暴露 `NativeCarouselDotType`、`NativeCarouselDotPlacement`、`NativeCarouselDirection`、`NativeCarouselEffect`、`NativeCarouselTrigger` 和 `NativeCarouselController`。Vue slots 映射为 `arrow`、`dots` 和 DSL `item` 内容；`NativeCarouselItemScope` 提供 index / isPrev / isNext / isActive。
- Carousel token 已接入 `NativeCarouselTokens`、`NativeComponentThemeOverrides.carousel`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认 token 对齐 Naive：dot 8dp、line dot 16/24dp、arrow 28dp、arrow icon 18dp、arrow radius 8dp，白色半透明 dots 和 arrow 背景。
- Naive 的 `transition-props`、`transition-style`、`prev-slide-style`、`next-slide-style` 是 Vue/CSS 语义；Compose 侧用 `effect`、`transitionDurationMillis`、`prevSlideScale`、`nextSlideScale` 和 slide 内容 `modifier` 表达。`slides-per-view="auto"` 映射为 `slidesPerView = null` 加 `item(widthFraction/heightFraction)`。
- 桌面端没有浏览器 TouchEvent；`touchable` 作为 API 兼容参数保留，不默认开启鼠标拖拽。鼠标拖拽切换必须显式设置 `draggable = true`，与 Naive 的 simulate-drag demo 语义一致。
- Carousel demo 使用 demo 模块内置的 Naive 官方图片本地副本 `carousel_1..4.jpeg`，不依赖 Naive 官方远程图片地址，避免桌面文档离线或网络不稳时示例空白。
- 侧边栏旧版栅格 `legacy-grid` 已移除，布局组数量从 6 调整为 5；后续不再为 Legacy Grid 保留未开放导航入口。
- Naive Carousel loop 模式通过 clone 两端 DOM 节点实现无限滑动；Compose 同一个 `Placeable` 在一次 layout pass 中只能放置一次，不能用重复 `placeRelative()` 模拟 DOM 副本。Compose 侧应为每个 slide 计算离当前视觉索引最近的循环相对坐标，并用扩展的视觉索引目标处理最后一页到第一页的连续动画。
- Carousel demo 图片应使用 Naive 官方 `carousel1.jpeg` 到 `carousel4.jpeg` 的本地副本，资源名为 `carousel_1..4.jpeg`，不要继续用 Picsum 占位图。loop 下点击 dots 是显式目标页跳转，视觉目标应按目标页与当前页的方向推进，不使用“最近循环坐标”；mousewheel 必须在 `PointerEventPass.Initial` 消费滚轮事件，避免外层文档页先滚走；card effect 的 prev/next slide 点击应切换到对应页，对齐 Naive `onCarouselItemClick`。
- Carousel `slidesPerView = null` 映射 Naive 的 `slides-per-view="auto"` 时，位移不能按等宽 index 计算；必须按实测 slide 主轴尺寸生成 `slideTranslates`。`centeredSlides` 要给每个 slide 的 translate 加 `(slideSize - viewportSize) / 2`，而不是只在当前项 place 时居中；auto 非 centered 的最后一页要用 `overallSize - viewportSize` 让内容末尾贴视口右/下边，对齐 Naive `getLastViewTranslate()`。
- 2026-06-29 复核：Naive Carousel 的三种内置过渡中，`slide` 是整体 slides track 使用 `transform: translateX/Y(...)` 过渡；`fade` 是每个 slide 绝对定位，只过渡 opacity，并且非 current 不接收 pointer；`card` 是每个 slide 绝对居中，prev/current/next 通过 opacity、transform 与 z-index 过渡，默认横向位置约为 `translateX(-100%/-50%/0%)`，纵向为 `translateY(-100%/-50%/0%)`，并带 `translateZ` 透视感。
- Compose 侧无法用同一个 Placeable 复制 Naive 的 DOM duplicate slide 或真正的 `translateZ` 3D 透视；当前策略是 slide 继续用连续 `displayIndex` 驱动轨道，fade/custom 用独立 alpha/scale 动画，card 把所有 slide 居中放置，再用 alpha、scale 和主轴平移模拟 prev/current/next 的 class transition。card 侧边 slide 的平移应按 slide 自身主轴尺寸的一半计算，而不是按整个 viewport 的一半，否则 60% 宽卡片会比 Naive 偏外。
- Carousel 拖拽阈值对齐 Naive：结束时超过半个视口或速度超过 `0.4px/ms` 才切换；不足阈值时 slide 模式需要把 `dragOffset` 动画回 0，不能瞬间吸回。
- Carousel mousewheel 不能直接照搬 Naive 浏览器端 `responseStep = 10`：浏览器 `WheelEvent.deltaY` 一格常见是几十到上百，而 Compose Desktop `PointerInputChange.scrollDelta` 的普通滚轮一格常见约为 `1f`。Compose 侧应使用约 `1f` 的响应步长，并按过渡时长做短冷却，避免普通滚轮不灵敏或触控板连续跳页。
- 验证时不要并行跑 `:nativeui:compileKotlinDesktop` 和 `:demo:compileKotlinDesktop`；Kotlin/Gradle 9.4.1 的增量缓存可能抢同一份 nativeui cache，留下 stale lock。若必须重跑，先 `bash ./gradlew --stop`，再用 `--no-configuration-cache --max-workers=1` 顺序执行。

## 2026-06-29 Carousel 文档收尾记录

- Carousel 收尾时 demo/API/i18n 要同时覆盖 Naive 官方常规示例、Props、Events、Slots、Methods/controller 和 Compose 差异；示例代码片段不能只引用 demo 私有 helper，至少要把状态变量、slot scope 和主题覆盖外壳写完整。
- `touchable` 在 Compose Desktop 侧只保留浏览器 TouchEvent 兼容语义，不能写成会默认启用鼠标拖拽；桌面拖拽由 `draggable = true` 开启。`mousewheel` 文档要说明 Compose 滚轮 delta 阈值已按桌面端优化。
- Carousel 组件自身的 dots/page 可访问性文案应进入 `nativeui` 语言包；demo 页面标题、示例说明、API 描述和示例内辅助文案进入 `demo` 语言包，避免只依赖硬编码或 demoText 哈希兜底。

## 2026-06-29 Gradient Text 接入记录

- Naive Gradient Text 官方示例顺序为 basic、size、custom；Compose demo 侧保持这三个示例顺序，并额外提供 theme 覆盖示例说明 `NativeComponentThemeOverrides.gradientText`。
- Gradient Text 默认值对齐 Naive：`type = primary`、默认旋转角 `252deg`、强字重 `500`、`danger` 兼容映射到 `error`。Naive 源码中 `color || gradient` 优先级也应保持，Compose 侧 `color` 优先于 `gradient`。
- Gradient Text token 已接入 `NativeGradientTextTokens`、`NativeComponentThemeOverrides.gradientText`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。浅色主题的起始色按状态色 `alpha = 0.6`，深色主题在当前 palette 缺少 info/warning/error suppl 时用状态色叠加 card 近似 Naive suppl 色。
- Naive 的 `gradient` / `color` 支持 CSS 字符串或 `{ from, to, deg }` 对象；Compose 侧用 `NativeGradientTextGradient.Linear(from, to, degrees)` 表达对象写法，用 `NativeGradientTextGradient.Custom(Brush)` 表达任意渐变，不解析 CSS 字符串。
- Naive CSS 使用 `display: inline-block`、`white-space: nowrap`、`background-clip: text` 和透明文字色；Compose 侧通过 `TextStyle(brush = ...)` 注入文字 brush。字符串便利用法默认单行不换行，自定义 content slot 的换行由内部 `Text` 自行控制。
- Gradient Text 没有事件、controller 或命令式 methods；后续文本类组件如果只继承当前文本样式并叠加视觉效果，可以优先采用 LocalTextStyle 注入方式，而不是重建一套文本组件。
- Gradient Text 二次收尾时补了 content slot 示例和 demo samples i18n；这类展示型组件即使示例文字来自 Naive 官方，也应把实际可见样本文字放进 demo 语言包，避免英文模式下只有标题/API 翻译而示例内容仍固定中文。

## 2026-06-29 PageHeader 接入记录

- Naive PageHeader 官方常规示例只有 basic，entry 带 `<!--single-column-->`；`rtl-debug` 是调试示例，不进入常规 demo。Compose demo 侧必须使用 `DocCardColumn`，否则 basic 的头像、标题、副标题和 extra 会在双列卡片中被压成逐字换行。
- PageHeader props 很窄：`title`、`subtitle`、`extra`、`onBack`。Compose slots 映射为 `header`、`avatar`、`titleContent`、`subtitleContent`、`extraContent`、`back`、`content`、`footer`，其中字符串 props 与 Naive 一样优先于对应 slot。
- `back` 区域只在 `onBack != null` 时渲染；默认返回图标由组件内部 Canvas 绘制，不额外依赖 xicons。hover/pressed 颜色按 Naive `.3s cubic-bezier(0.4, 0, 0.2, 1)` 过渡。
- PageHeader token 已接入 `NativePageHeaderTokens`、`NativeComponentThemeOverrides.pageHeader`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认行高比例为 1.5，间距对齐 Naive：header/content/footer 相邻 20dp、back 右距 16dp、avatar 右距 12dp、title 右距 16dp。
- PageHeader 主行要模拟 Naive flex：`extra` 按自然宽度测量并贴右，主区只拿剩余宽度；不能让 extra slot 在有界 Row 中默认填满整行。尤其 `NativeSpace` 默认非 inline 会填满父宽，如果不在组件层处理，官方 basic 示例会把 title/subtitle 压成逐字换行。
- PageHeader 的字符串 props 默认文本应可选；`title`、`subtitle`、`extra` 非空时按 Naive 语义优先于对应 slot。slot 内容由调用方负责选择语义。官方 basic 的 title slot 是继承标题色的 `<a href="https://anyway.fm/">Anyway.FM</a>`，Compose demo 侧应保留可点击跳转，同时让 breadcrumb、统计和 footer 等纯文本区域用 `SelectionContainer` 保持可选择。桌面外链不要只依赖 `Desktop.browse()`；Linux/部分 Compose 运行环境会静默不支持，应使用 nativeui 统一工具 `NativeDesktopLinks.openExternalLink()`，Linux 下先解析默认 `.desktop` 和常见浏览器命令，再兜底 `xdg-open` / `gio open` 等 URL handler，避免 handler 返回 0 但没有打开浏览器时误判；全部失败时用 Message 显示 URL。
- Naive 提供 PageHeader RTL CSS；Compose 侧不暴露组件级 RTL 参数，按应用布局方向和组合内容处理。官方 demo 中的 breadcrumb 暂用轻量 Row 文本模拟，后续 Breadcrumb 组件完成后可替换为正式组件。

## 2026-06-30 Breadcrumb 接入记录

- Naive Breadcrumb 官方示例顺序为 basic、custom、separator、separator-per-item；Compose demo 侧保持这四个示例顺序，并使用两列 `DocCardGrid` 展示短示例，额外提供 router、external、theme 示例说明 `NativeRouteTarget`、`href` 和 `NativeComponentThemeOverrides.breadcrumb`。
- Breadcrumb token 已接入 `NativeBreadcrumbTokens`、`NativeComponentThemeOverrides.breadcrumb`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认 token 对齐 Naive：fontSize 14sp、itemLineHeight 1.25、active fontWeight 400、item padding 4dp、separator 横向 margin 8dp、icon 18dp、borderRadius 3dp、hover/pressed 背景使用 Naive `buttonColor2Hover/Pressed` 的浅深色 alpha。
- Compose 侧 `NativeBreadcrumb` 提供列表式 `items: List<NativeBreadcrumbItemSpec>` 和 DSL `NativeBreadcrumb { item(...) }` 两种入口。由于 DSL scope 只是收集 item，不是 composable scope，demo 或调用方需要先在外层解析 i18n/状态，再把普通值传给 `item(...)`。
- Naive `BreadcrumbItem` 的 `separator` / `separator slot` / `href` / `clickable` / `showSeparator` / `onClick` 映射为 `NativeBreadcrumbItemSpec` 字段；最后一项始终使用 active 文字色和字重，并隐藏 separator，即使 `showSeparator = true`。
- `clickable` 在 Naive 源码中主要控制非最后项的 clickable class、cursor 和 hover/pressed 背景；Compose 侧也让它控制视觉状态。`onClick` 和 `href` 仍作为事件能力存在，`href` 在 Desktop 中通过 `NativeDesktopLinks.openExternalLink()` 打开系统浏览器。
- Naive 在浏览器中可按 `window.location.href` 自动设置 `aria-current="location"`；Compose Desktop 没有浏览器地址栏，当前通过最后一项 active 样式表达当前位置，不伪造同名参数。
- PageHeader 官方 basic 示例中的轻量 Row 面包屑已替换为正式 `NativeBreadcrumb`，后续需要 breadcrumb 的页面应优先复用组件，不要再手写分隔符和 muted 文本。该示例应保持 Naive 的四级路径：Podcast / Best Collection / Ultimate Best Collection / Anyway.FM；只有明确应用内跳转目标的项才设置 `to`，避免中间项和最后项同时 active。
- Breadcrumb 官方示例原本使用 `ionicons4:MdCash`，但该旧资源在 Compose 深色主题下不稳定响应 `LocalContentColor`，会显示成黑块；Compose demo 改用可着色的 `ionicons5:CashOutline`，示例代码也同步展示新资源。

## 2026-06-30 Watermark 接入记录

- Naive Watermark 官方 entry 带 `<!--single-column-->`，demo 顺序为 basic、fullscreen、image、multiline、custom；Compose demo 侧使用 `DocCardColumn` 并保持这五个示例顺序，额外增加 theme 覆盖示例说明 `NativeComponentThemeOverrides.watermark`。
- Watermark 默认值对齐 Naive：`cross=false`、`debug=false`、`fullscreen=false`、`width/height=32dp`、`zIndex=10f`、`xGap/yGap/xOffset/yOffset=0dp`、`rotate/globalRotate=0f`、`textAlign=Left`、`selectable=true`、`fontSize/lineHeight=14dp`、`fontWeight=400`、`imageOpacity=1f`。
- Naive 用 browser canvas 生成 base64 背景图再通过 CSS `background-repeat` 平铺；Compose 侧 `NativeWatermark` 直接在 Canvas 中重复绘制 tile。`cross` 通过第二组 tile 偏移 `width / 2`、`height / 2` 实现；`globalRotate` 会按 Naive `max(284vh, 284vw)` 心智扩大绘制范围再整体旋转，避免边角露空。
- `NativeWatermarkTokens` 已接入 `NativeComponentThemeOverrides.watermark`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。Naive theme 只有 `fontFamily`，Compose 侧同时提供 `fontColor`，默认 `rgba(128,128,128,.3)`，方便深浅主题或业务水印颜色统一覆盖。
- 图片水印支持 http/https、file URI 和本地路径；桌面端直接读取图片字节，不模拟浏览器 canvas 的 CORS taint 行为。SVG 走轻量 128px 栅格化，适合水印 tile，但不是完整浏览器 SVG/CSS 渲染引擎。
- Naive 在 `image` 和 `content` 同时存在时优先绘制图片；Compose 侧也应保持 image 优先，图片加载前不回退绘制文本，避免出现短暂的语义闪烁。fullscreen / image 示例代码需要展示 `NativeWatermarkOverlayHost` 的推荐根部用法，demo 应用根部已经包好一次。
- Naive 的 `font-variant`、`font-stretch` 和 CSS 字符串字体能力不暴露同名 Compose 参数；Compose 使用 `FontFamily?`、`NativeWatermarkFontStyle`、`fontWeight` 表达。`Oblique` 在 Compose 中近似为 `FontStyle.Italic`。
- `fullscreen && contentSlot == null` 不能用 Compose Desktop `Popup` 实现全屏水印，因为 Popup 没有浏览器 `pointer-events: none`，会拦截底层控件点击。Compose 侧提供 `NativeWatermarkOverlayHost`，在同窗口 Canvas 覆盖层绘制全屏水印；没有 host 或传入 `contentSlot` 时退回当前组件区域。`selectable=false` 使用 `DisableSelection` 包住 content slot，对齐 Naive `user-select: none` 的主要语义。

## 2026-06-30 Float Button 接入记录

- Naive Float Button 官方示例顺序为 basic、badge、tooltip、custom、group、menu；entry 没有 `<!--single-column-->`，Compose demo 侧使用两列 `DocCardGrid`，并额外提供 theme 覆盖示例说明 `NativeComponentThemeOverrides.floatButton`。
- Naive 源码中 `width` / `height` 默认都是 40，`shape = circle`、`position = fixed`、`type = default`；中文 API 文档里 `bottom` 写 40，但源码和服务端快照默认未设置。Compose 侧 API 默认保持 `bottom = null`，并在 demo API 差异说明该文档/源码不一致。
- Float Button token 已接入 `NativeFloatButtonTokens`、`NativeComponentThemeOverrides.floatButton`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认尺寸、字号、description 行高、菜单间距、square 圆角和 primary/default 颜色按 Naive theme/CSSR 近似；box-shadow 通过 Compose shadow elevation + shadow color 近似。
- Compose 侧暴露 `NativeFloatButtonShape`、`NativeFloatButtonType`、`NativeFloatButtonPosition`、`NativeFloatButtonMenuTrigger`、`NativeFloatButtonPlacement`、`NativeFloatButton` 和 `NativeFloatButtonGroup`。默认 slot 放内容图标，`descriptionContent` 对应 Naive description slot，`menu` 对应 menu slot；没有命令式 methods，菜单用 `showMenu` / `onUpdateShowMenu` 受控。
- Naive 的 CSS `fixed` / `absolute` 是 viewport 或 DOM 布局语义；Compose Desktop 没有 CSS viewport fixed。Compose 侧 `Absolute` / `Fixed` 在当前有界父容器内定位，放到应用根部有界容器时可获得窗口级悬浮效果；demo 用 `FloatButtonStage` 提供稳定预览区域。
- Naive 的 menu 在按钮内部绝对定位，打开时 body scale/opacity 隐藏、close icon scale/opacity 显示、menu 从 `bottom: calc(100% - 8px)` 过渡到 `bottom: 100%`。Compose 侧用 `Popup` 渲染菜单，避免子按钮超出主按钮 bounds 后被裁剪或无法点击；动画使用同样的 0.75 scale + fade 和上移位移近似。
- Hover 菜单不能只监听主按钮退出事件。Naive 通过 `mousemoveoutside` 监听整个按钮根节点，包含菜单；Compose 侧 Popup 与按钮不在同一布局树，因此需要按钮 hover 与菜单 hover 共享状态，并用 100ms 延迟覆盖穿越间隙，避免从按钮移到菜单时闪关。
- Float Button 菜单动画的 Popup 位置必须保持稳定，只在 Popup 内部对菜单内容做 `menuHiddenOffset` 的小位移和透明度过渡。不要把 `progress` 用进 PopupPositionProvider 让整个 Popup 从按钮区域移动到最终位置，否则鼠标停在菜单移动路径边缘时会触发 hover enter/exit 循环，表现为菜单上下闪烁。菜单到按钮之间的透明 gap 也应属于 hover 命中容器。
- Float Button 不能按普通 Button 的视觉处理。Naive light 阴影是 `0 2px 8px rgba(0,0,0,.16)`，hover/pressed 是 `0 2px 12px rgba(0,0,0,.24)`；Compose 普通 `shadow(elevation)` 在 40dp 小按钮上存在感不足，需用 Float Button 专用多层 soft shadow 绘制。`height` 是 CSS `min-height` 语义，不是固定 40dp，高描述内容应允许按钮纵向增长。
- Float Button 官方 basic/custom demo 容器只有固定高度和 `transform: translate(0)`，没有灰色面板背景。Compose demo 侧需要保留足够内边距给阴影扩散，但不要给示例 stage 加灰底，否则按钮会像普通工具按钮且阴影不明显。
- Float Button 普通按钮 hover/pressed 不应画明显按钮背景变化；实际视觉反馈按 Naive demo 观察主要是 box-shadow 变强。例外是 square FloatButtonGroup：Naive CSSR 会把子按钮 `__fill` 缩进 4px，组内单个按钮 hover/pressed 时可见内缩背景块；Compose 侧只在 square 组内恢复这层 fill，且 primary 子按钮的静止态 fill 必须保留 `colorPrimary`。方形组自身只有静态组阴影，不做整组 hover 阴影增强。
- Float Button 根节点不能简单 `clip(shape)`，否则 `NativeBadge` 这类伸出按钮边界的内容会被圆形按钮裁成“月牙”。背景自己按 shape 绘制即可，slot 内容保持可溢出。Square group 共享背景、静态阴影和分隔线，组内子按钮没有独立阴影。
- Float Button dark 默认背景来自 Naive common `popoverColor`（dark 为 `rgb(72,72,78)`），不是页面 card 背景；否则深色文档中 default 按钮会黑成一团，阴影和图标层级都不明显。
- Naive CSSR 会把 menu slot 内的子 `n-float-button` 强制成 `position: relative !important`。Compose 侧通过内部 menu context 自动让菜单内子 `NativeFloatButton` 使用 Relative 定位，调用方无需额外记忆这个规则。
- FloatButtonGroup 只注入 shape；square 组共享背景、阴影和分隔线，组内子按钮不再单独投影；circle 组保留每个按钮的独立形态并使用 16dp 垂直间距。后续做 BackTop/Affix 这类浮动组件时可复用定位心智，但不要直接复用 Float Button 的 menu 状态机。

## 2026-06-30 Back Top 接入记录

- Naive BackTop 官方 entry 带 `<!--single-column-->`，demo 顺序为 basic、visibility-height、change-position、target-container-selector；Compose demo 侧使用 `DocCardColumn` 保持该顺序，并额外提供 LazyListState 和 theme 覆盖示例。
- BackTop 默认值对齐 Naive：`right = 40`、`bottom = 40`、`visibilityHeight = 180`、尺寸 44dp、高度 44dp、圆角 22dp、图标 26dp，进出场使用 0.9 -> 1 的 fade-in-scale-up 近似。hover/pressed 只增强阴影并切换图标色到 primary hover/pressed，不改变按钮背景。
- BackTop token 已接入 `NativeBackTopTokens`、`NativeComponentThemeOverrides.backTop`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。背景来自 Naive common `popoverColor`（dark 为 `rgb(72,72,78)`），阴影按 `0 2px 8 rgba(0,0,0,.12)` 与 hover/pressed `0 2px 12 rgba(0,0,0,.18)` 用多层 soft shadow 近似。
- Compose Desktop 没有 DOM 滚动祖先查找、selector `listen-to`、Teleport `to` 或 deprecated `target` 语义。Compose 侧提供两个重载：显式传入 `ScrollState` 或 `LazyListState`，组件负责监听阈值并平滑滚动到顶部；文档必须说明 Naive DOM props 的替代方式。
- `show` 是最终可见性的受控入口；`onUpdateShow` 反映滚动阈值触发的自动显示状态变化，不因受控 show 本身重复触发。点击先触发 `onClick`，再调用对应 scroll state 的 `animateScrollTo(0)` / `animateScrollToItem(0)`。
- 组件默认可访问标签进入 nativeui 语言包 `backTop.label`；demo 标题、API、示例文本进入 demo 语言包显式 `demo.backTop.*` key，避免依赖 `demoText` 哈希兜底。
- BackTop 文档页本身也应接页面级 BackTop：`RebuiltApp` 给普通文档外层 `NativeScrollbar` 显式持有 `NativeScrollbarState`，在 `PAGE_BACK_TOP` 时用同一个 `verticalScrollState` 渲染 overlay，模拟 Naive 官方“向下滚动页面查看效果”的整页行为；卡片内示例仍保留局部滚动目标。
- BackTop 显隐动画应按 Naive `fade-in-scale-up-transition` 使用 200ms，进入 `cubic-bezier(0,0,.2,1)`、退出 `cubic-bezier(.4,0,1,1)`；hover/pressed 仍是 300ms `cubic-bezier(.4,0,.2,1)`，只改阴影和默认图标色，不把自定义文字 slot 强行改成 hover 色。主题覆盖示例不要用大块高饱和背景，深色下优先中性 popover 底色 + 主色 hover 强调。
- BackTop 阴影不要用半透明 roundRect 叠影，也不要叠加 Compose `shadow()`，否则缩放退场时容易回到矩形/大投影观感。44dp 圆钮当前用 Skia `MaskFilter.makeBlur` 画真实模糊 RRect，并给按钮外层预留 `shadowBlurHover + 2dp` 的绘制安全区，再在 fixed 定位时抵消该 inset；默认 6dp、hover/pressed 8dp，阴影强度比 Float Button 更轻，但默认态必须肉眼可见且不能出现矩形边。
- BackTop 收尾 API 表需要同时说明 Naive 的 `to` / `listen-to` / deprecated `target` 和 deprecated `on-show` / `on-hide` 在 Compose 中的替代；示例代码中的 theme override 要展示背景、图标色、圆角、shadow blur 和 shadowColor/hover/pressed，避免只写 blur 造成覆盖用法不完整。

## 2026-07-01 Affix 接入记录

- Naive Affix 官方 demo 只有 basic、position，entry 没有 `<!--single-column-->`；Compose demo 侧使用两列 `DocCardGrid`，并保持官方两个示例顺序。Affix 没有 visual theme token、事件、methods 或 controller，不要为了 API 表完整度伪造。
- Naive props 为 `listen-to`、`top`、`bottom`、`trigger-top`、`trigger-bottom`、`position`，并保留 deprecated `offset-top`、`offset-bottom`、`target`。Compose Desktop 没有 DOM selector / HTMLElement / Document / Window 滚动目标，`NativeAffix` 使用显式 `ScrollState` 作为滚动目标，旧 offset 参数不暴露。
- Naive 固钉逻辑中触发距离和固定位置分离：`triggerTop ?? offsetTop ?? top` 负责进入顶部固钉，`top ?? triggerTop ?? offsetTop` 负责固钉后的 CSS top；底部参数同理。Compose 侧保持 `triggerTop/top` 与 `triggerBottom/bottom` 的优先级。
- `NativeAffix` 通过读取最近 `NativeScrollbar` 提供的 `LocalNativeLazyViewportBounds` 计算 `listen-to` 等价滚动视口，并要求调用方显式传入同一个 `verticalScrollState`；不要在组件内部尝试 DOM selector / 滚动祖先查找。
- `NativeAffixPosition.Fixed` 使用窗口级 `Popup` 近似 Naive 的 CSS `position: fixed`，固钉后内容脱离原位置，不保留占位；`Absolute` 在最近的 `NativeScrollbar` 视口内用偏移近似 CSS `position: absolute`，也按 Naive 心智从布局流中脱离。demo/API 必须明确 Fixed/Absolute 不是同一种容器内 sticky 行为。
- Affix 官方 demo 结构非常简洁：200px 灰色滚动容器、150px padding 块、600px content 区和两个默认 Tag。不要为了“可看出在滚动”塞内容行、额外边框或状态色标签，否则会和 Naive 截图偏差很大。
- `NativeScrollbar` 的 `content` 是 `BoxScope`，不像 DOM 普通块流会自动上下排列；复刻 Affix 这类依赖文档流位置计算的官方 demo 时，必须在滚动内容里显式套 `Column`，否则 padding 和 content 会重叠，导致 Affix 初始 `pxToTop` 被算成 0 并立刻触发顶部固钉。
- Affix 收尾复核时确认官方 entry 只有 Props，没有 Events / Slots / Methods 独立表；Compose 文档仍需显式说明默认 content slot、无 events、无 controller、无 theme token，以及 Web `listen-to` / deprecated offset 参数的替代关系。示例代码要展示同一个 `NativeScrollbarState.verticalScrollState` 同时传给滚动容器和 `NativeAffix`。

## 2026-07-01 Anchor 接入记录

- Naive Anchor 官方 entry 带 `<!--single-column-->`，常规 demo 顺序为 basic、ignore-gap、affix、scrollto；中文源码还存在 max-height-debug，但这是 debug 示例。Compose demo 侧使用 `DocCardColumn` 保持官方四项顺序，并额外提供 block/internal scroll 和 theme 覆盖示例。
- Anchor token 已接入 `NativeAnchorTokens`、`NativeComponentThemeOverrides.anchor`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认值对齐 Naive theme/CSSR：railWidth 4dp、linkFontSize 13sp、lineHeight 1.5、linkPaddingStart 16dp、active background radius 10.5dp、linkColor 为 primary 15% alpha。
- Compose 侧提供 `NativeAnchorState`、`rememberNativeAnchorState(scrollState)`、`NativeAnchorViewport` 和 `NativeAnchorTarget(id)`，用显式注册替代浏览器 hash、`document.getElementById`、`offset-target` 和 `listen-to`。示例代码必须展示滚动容器和 Anchor 共享同一个 `ScrollState` / `NativeAnchorState`。
- `NativeAnchor` 同时提供列表式 `links: List<NativeAnchorLinkSpec>` 和 DSL `NativeAnchor { link(...) }` 两种入口；`titleContent` 对应 Naive AnchorLink title slot，`children` 对应默认 slot 嵌套。Rail 模式需要保留 Naive DOM 层级带来的累计缩进：根部先让出 railWidth，嵌套 link 再逐级累加 16dp。
- active href 算法对齐 Naive `BaseAnchor`：按 target top 升序、高度降序排序；位于 bound 内时选择 top 最大的目标；top 相同优先保留当前 active href；`ignoreGap=true` 时空白间隔中保留刚经过的目标。该算法已用 `NativeAnchorTest` 覆盖。
- `affix=true` 时 Anchor 复用 `NativeAffix`，并桥接 `LocalNativeLazyViewportBounds` / `LocalNativeLazyScrollSignal`，仍使用 `state.scrollState` 作为滚动监听目标。Compose 不暴露 DOM `listen-to` 或 `offset-target` 假参数，API 文档必须写清楚替代关系。
- Naive `AnchorInst.scrollTo(href)` 在 Compose 侧映射为 `NativeAnchorController.scrollTo(href)`；滚动目标必须已经通过 `NativeAnchorTarget` 注册。Anchor 没有 events；需要观察当前位置时直接读取 `NativeAnchorState.activeHref` 派生状态。
- 复核时发现 `NativeAffixPosition.Fixed` 的 Popup 内容必须保留固钉前自然宽度；否则像 Anchor 这种内部使用 `fillMaxWidth()` 的内容会在 Popup 无约束环境里撑成整窗透明命中层，并把 x 坐标 clamp 到 0，表现为左上角出现一块导航且页面无法点击。局部 demo 里的 Anchor affix 应使用 `NativeAffixPosition.Absolute`，把固定行为限制在卡片滚动视口内。
- Anchor rail 不能在普通 `Box` 中直接 `fillMaxHeight()`；fixed Popup 会给窗口级高度约束，rail 会把整个 Anchor 测量成整屏高，多个 affix Anchor 叠加后表现为页面被巨型竖线/命中层覆盖。应先测量链接列真实高度，再让 rail 使用这个高度，保持 Naive 中 anchor 容器随链接内容包裹的语义。
- `NativeAnchorTarget` 不能用 `boundsInWindow()` 反推绝对滚动位置；在 `verticalScroll` 修饰符下 window 坐标可能受当前滚动值影响，容易让点击都回到顶部或 active 丢失。Anchor 应在 `NativeAnchorViewport` 内保存滚动内容根 `LayoutCoordinates`，target 保存自己的 `LayoutCoordinates`，用 `content.localPositionOf(target, Offset.Zero).y` 得到内容内绝对 y；active 的 top 再用 `absoluteY - scrollState.value` 派生。
- Anchor active 背景和 rail bar 也不能缓存 title 的 window Rect；外层 demo 页滚动时 root/title 的 window 坐标更新时机不一致，会导致选中背景相对文字漂移。应保存 Anchor root 与 title 的 `LayoutCoordinates`，用 `root.localPositionOf(title, Offset.Zero)` 计算内部局部位置。点击触发 `scrollTo` 动画时应暂时跳过自动 active 解析，避免动画经过中间 target 时背景来回抖动，结束后再恢复解析。
- Naive Anchor 的 affix demo 监听 `.document-scroll-container`，示例本身只是 200px 占位区域；Compose demo 不能把它改成带大空白的局部滚动盒。文档页这类已有外层 `NativeScrollbar` 的场景应使用 `NativeAnchorHost(state)` 把 `NativeAnchorTarget` 接入已有滚动内容，并让 demo 内的 `NativeAnchor(affix = true, triggerTop = 24.dp, top = 88.dp)` 真正监听文档滚动；`NativeAffixPosition.Fixed` 在 Compose 侧用 Popup 脱离原位，这一点正好对应 Naive fixed 滚动时覆盖到后续 demo 上方的行为。
- 复核 Naive Anchor 官方 demo 时确认：basic 直接渲染 Anchor，不带局部滚动文档；ignore-gap 是 200px 高区域内两个 `affix` Anchor（一个 `ignore-gap`、一个普通）；affix 是 200px 高区域内 full-width `affix` Anchor；scrollto 是 200px 高、左侧 200px padding 的 `affix` Anchor，下方按钮左侧 400px padding。不要把这些文档级 anchor demo 改成本地滚动容器。
- 同一个文档页可以同时存在多个 Anchor 实例，每个实例在 Naive 中都有独立 activeHref、bound、ignoreGap 和 controller。Compose 侧 `NativeAnchorHost` 因此支持 `additionalStates`，把同一组 `NativeAnchorTarget` 注册到多个 `NativeAnchorState`；嵌套的 `NativeAnchorViewport` 仍应覆盖为自己的局部 state，避免局部 demo 目标污染文档级 Anchor。
- Naive 文档里的 demo 卡片是 `n-card#demoFileName`，右侧文档 Anchor 生成 `href="#demoFileName"`；点击 AnchorLink 后浏览器 hash 命中 Card CSSR 的 `&:target { border-color: var(--n-color-target) }`，所以卡片外边框会变主色。滚动监听只更新 Anchor 自身的 `activeHrefRef`，不会改 hash，因此滚动不会改变已 target 的卡片边框。Compose Desktop 没有浏览器 `:target`，`NativeCard(targeted = true)` 映射这个状态；Anchor 文档页收集各页面级 `NativeAnchorState.targetedHref` 驱动 demo card 的 target 边框，`activeHref` 只负责锚点条和背景。
- AnchorLink 的 hover / click 命中区应只包裹标题 `<a class="n-anchor-link__title">` 及其 16px padding-right，不要扩展到整行空白；否则会比 Naive 多出整行 hover、点击和手型区域。`NativeAnchorController.scrollTo()` 对齐 Naive `AnchorInst.scrollTo()`，只更新滚动 active，不更新 `targetedHref`，因此不会改变 demo 卡片 target 边框。

## 2026-07-02 Steps 接入记录

- Naive Steps 官方 entry 带 `<!--single-column-->`，常规 demo 顺序为 basic、size、vertical、content-placement、content、custom-icon、click；`vertical-debug` 和 `rtl-debug` 是调试示例，不进入常规文档。Compose demo 侧使用 `DocCardColumn` 保持官方顺序，并额外提供 theme 覆盖示例。
- Steps 状态推导对齐 Naive `Step.tsx`：单个 Step 的 `status` 优先；Naive `current === undefined` 时每一步默认 `process`；`internalIndex < current` 为 `finish`，等于 current 使用 Steps 的 `status`，大于 current 为 `wait`。Compose 侧 `current = null` 映射“未设置/undefined”，仍默认 process；`current = 0` 可复刻官方 basic demo 中 `current` 走到 0/null 后全 wait 灰色的可见状态。该逻辑由 `NativeStepsTest` 覆盖。
- Compose 侧提供 `NativeSteps`、`NativeStepSpec` 和 `NativeStepsScope.step(...)` DSL；`finishIcon` / `errorIcon` 对应 Steps 级 slots，单步 `icon` 只在 `Process` / `Wait` 状态使用，`Finish` / `Error` 和 Naive 一样改用 Steps 级图标。
- Step 指示器内容需要用 icon-switch 语义过渡，Naive `NIconSwitchTransition` 为 300ms、scale 0.75、opacity 0/1、ease-in-out；Compose 侧复用 `NativeIconSwitchTransition(durationMillis = 300)`，并用 index/finish/error/custom icon key 避免数字切勾叉时直接硬替换。过渡内容必须放在固定 icon slot 的居中 Box 中，数字 Text 不要 `fillMaxSize()`，否则 Compose 文本基线会让数字看起来偏离圆心。
- `onUpdateCurrent` 是唯一事件入口；设置后整步可点击，`disabled = true` 的 Step 使用 disabled cursor 且不会触发回调。Steps 没有 methods 或 controller。
- Steps token 已接入 `NativeStepsTokens`、`NativeComponentThemeOverrides.steps`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认尺寸对齐 Naive：small indicator 22dp / icon 14dp / title 14sp，medium indicator 28dp / icon 18dp / title 16sp，连接线 1dp、左右 margin 12dp、内容左间距 9dp。
- Naive 的 `size` 只有 `small` / `medium`；Compose API 使用通用 `NativeSize`，其中 Tiny/Small 映射 small，Medium/Large 映射 medium，API 文档需说明这个取舍。
- Steps 收尾复核时 API 文档需拆成 Steps Props、Steps Slots、Step Props、Step Slots、Events / Theme / Differences，对齐 Naive entry 的 Props / Slots 结构。示例代码不能只给静态 `NativeSteps` 片段，basic、content-placement、custom-icon 等需要展示 ButtonGroup、RadioGroup、DemoXIcon、ConfigProvider 等跨组件组合的真实受控用法。

## 2026-07-02 Loading Bar 接入记录

- Naive Loading Bar 不是普通 inline 组件，而是 `NLoadingBarProvider` + `useLoadingBar()` 的命令式注入 API；官方 demo 顺序只有 basic、container。Compose 侧提供 `NativeLoadingBarProvider`、`rememberNativeLoadingBarState()` 和 `useNativeLoadingBar()`，demo 按官方顺序展示基础用法和局部容器用法，并额外提供 theme 覆盖示例。
- `NativeLoadingBarState` 同时服务 Provider 与 `createNativeDiscreteApi(...).loadingBar`，避免离散 API 和普通 Provider 动画分叉。Methods 对齐 Naive 为 `start()`、`finish()`、`error()`；Compose 额外保留 `update(Float)` 和 `destroy()` 作为状态式扩展，`fail()` 是 `error()` 别名。状态边界由 `NativeLoadingBarTest` 覆盖。
- 动画时序对齐 Naive CSSR/TSX：`start()` 从 0% 到 80% 使用 4s linear；`finish()` / `error()` 200ms 到 100%；进入 fade 300ms、离开 fade 800ms；未 start 直接 error 时显示 100% error 条再淡出。
- Loading Bar token 已接入 `NativeLoadingBarTokens`、`NativeComponentThemeOverrides.loadingBar`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认高度 2dp，loading 色取 primary；暗色主题 error 色按 Naive dark theme 使用字面量 `red`，浅色使用 palette.error。
- Naive 的 `to`、`container-class`、`container-style` 是 DOM Teleport/class/style 能力；Compose 侧不伪造 selector 或 HTMLElement 参数，使用 Provider 的放置位置、`modifier`、`containerModifier` 和 `loadingBarModifier` 表达挂载容器和样式。局部容器 demo 需要通过父容器 `clip`/border/radius 限制加载条范围。
- `NativeLoadingBarStyle` 只做局部颜色/高度覆盖，未设置值回退到主题 token；示例代码应优先展示 Provider + state 的真实组合，而不是只调用 discrete API，避免用户误以为 Loading Bar 是一个普通可见组件。

## 2026-07-02 Modal 接入记录

- Naive Modal 官方常规 demo 顺序为 basic、content-scrollable、reactive、controlled、mask-closable、custom-position、preset-card、preset-confirm、preset-confirm-slot、transform-origin、draggable、mask-visible；entry 没有 `<!--single-column-->`，所以 Compose demo 侧使用两列 `DocCardGrid` 并保持常规顺序，额外提供 theme 覆盖示例。nested/a11y/raw/dark/drawer/mask-click 是 debug 示例，不进入常规文档。
- Naive Modal 是窗口级 `VLazyTeleport` + 遮罩 + `NModalBodyWrapper`，preset 为 `card` 时复用 Card，`dialog/confirm` 时复用 Dialog；Compose 侧提供 `NativeModal`、`NativeModalProvider`、`rememberNativeModalState()`、`useNativeModal()`、`NativeModalHostState.create/open()` 和 `NativeModalReactive.destroy()`，同时让 `createNativeDiscreteApi(...).modal` 复用同一套 host state。
- Modal 动画对齐 Naive CSSR：遮罩 fade 250ms，主体 `fade-in-scale-up-transition` 250ms，enter scale 0.5；主体进入使用 `cubic-bezier(0,0,.2,1)`，退场使用 `cubic-bezier(.4,0,1,1)`。退场期间不能把 `NativeModalDragState` 按 `show` 重建，否则 `panelSize` 会短暂归零，定位按 0 尺寸面板重算后出现关闭动画闪跳。`transformOrigin = Mouse` 通过 `NativeModalPointerTracker` 记录窗口内最近 64ms 的 pointer down 坐标，并按 `mousePosition - panelWindowOffset` 换算 Compose `TransformOrigin`；`NativeModalProvider` 已内置 tracker，直接使用 `NativeModal` 的应用根部需要包一次 tracker，demo 根部已接入。
- Modal token 已接入 `NativeModalTokens`、`NativeComponentThemeOverrides.modal`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认 token 对齐 Naive theme：mask `rgba(0,0,0,.4)`，color 使用 modalColor 近似，textColor 使用 textColor2，boxShadow 复用全局 shadow；Card/Dialog 预设仍读取自身组件 token。
- Modal 的 `boxShadow` 语义属于 Naive `.n-modal` 外层 class，而不是 Card hover 阴影或 Dialog 自身阴影。Compose 侧应在 `NativeModalPanel` 外层统一绘制接近 `boxShadow3` 的三层 Skia blur 阴影，Card/Dialog preset 内部不要再叠 20dp elevation，否则层级和无遮罩悬浮窗边界都会偏。阴影必须作为动画层内部的 body 内容绘制，和 Popover/Dropdown 一样跟随同一个 alpha/scale 进入和退出；同时动画层自身 bounds 要包含 shadow inset。`graphicsLayer(alpha < 1)` 会使用离屏层，bounds 外绘制会被裁掉，等 alpha 到 1 后才突然露出，表现为“动画结束阴影才弹出”。
- `showMask=false` 不能用整窗透明 Popup 承载，否则透明层会拦截底层页面点击，行为类似早期 Watermark 全屏 Popup 问题。Compose 侧无遮罩 Modal 只创建内容大小 Popup，保持底层页面可点击；带遮罩时才创建整窗 overlay 并处理 mask click / Esc。
- `showMask=false` 的内容大小 Popup 不能刚好按面板 bounds 渲染；Compose Desktop Popup 会裁掉 Card/Dialog 的外扩 shadow。需要在 Popup 内容外预留 shadow inset，并让 position provider 抵消 inset，保证视觉位置仍等于 Naive 的 fixed 面板位置。
- `transformOrigin=Mouse` 打开时要等面板第一次测量到非零 `panelSize` 后再启动进入动画；否则第一帧会用中心点，随后切换到点击点，表现为首次点击“变换原点/点击点” demo 时动画卡顿或轴心跳动。等待必须有帧数上限，避免异常内容无法测量时挂住进入流程。
- Naive 的 `display-directive='show'` 能通过 DOM `v-show` 保留节点但不拦截交互；Compose Popup 如果关闭后仍保留透明内容会挡住页面。Compose 侧保留 `NativeModalDisplayDirective` 参数和文档说明，但关闭后仍卸载 Popup，优先保证不会阻塞底层交互。
- `draggable=true` 在 Card/Dialog 预设中绑定标题区域；无预设内容通过 `NativeModalScope.draggableModifier` 暴露给调用方，对齐 Naive default slot 的 `{ draggableClass }` 语义。`NativeCard` 和 `NativeDialogCard` 因此新增可选 `headerModifier`，默认不影响既有调用。`NativeModalDragBounds.None` 对应 Naive `{ bounds: 'none' }`。
- Modal draggable 的标题区会设置 move cursor，但关闭按钮必须保持 Naive `BaseClose` 的 pointer 语义；`NativeCardClose`、`NativeDialogCloseButton` 以及自定义 close slot 包裹层需要显式 `PointerIcon.Hand`，避免父级 draggable header 污染 close 的鼠标样式。
- Naive 的 `to`、class/style、z-index、body scroll lock、focus trap 都依赖浏览器 DOM；Compose 侧用 Provider 放置位置、`modifier`、`NativeModalPosition` 和 Popup 层表达。`autoFocus`、`trapFocus`、`blockScroll` 保留语义参数，但不伪造完整浏览器焦点锁和 body 滚动锁能力；`showMask=false` 时不强制 focusable Popup。
- Modal 收尾复核时确认：阴影绘制要用缓存后的三层 shadow 配置，避免每帧动画重复分配 layer 列表、px 转换和 blur filter；API 文档应拆分 NativeModal Props、Provider/Methods、Slots/Presets、Theme/Differences，明确 Provider、ModalReactive、showMask=false、动画层阴影、DOM/focus 偏差。

## 2026-07-03 Drawer 接入记录

- Naive Drawer 官方常规 demo 顺序为 basic、multiple、closable、target、slot、scroll、resizable；entry 没有 `<!--single-column-->`，Compose demo 侧使用两列 `DocCardGrid`，debug/a11y/dark/rtl/custom-style 示例不进入常规文档。
- Drawer 默认值对齐 Naive：placement 为 right，defaultWidth/defaultHeight 为 251dp，mask 为 `rgba(0,0,0,.3)`，mask fade 200ms，panel slide enter 300ms ease-out、leave 200ms ease-in；header/body/footer padding 为 16/24，title 18sp/strong，close size 22dp/icon 18dp，resize trigger 3dp 且 hover 延迟 300ms。
- Compose 侧新增 `NativeDrawer`、`NativeDrawerContent`、`NativeDrawerPlacement`、`NativeDrawerMask`、`NativeDrawerMount` 和 `NativeDrawerDisplayDirective`。`NativeDrawerContent` 的 close button 通过 Drawer composition local 调用 `onUpdateShow(false)`，对应 Naive `n-drawer-content closable`。
- Drawer token 已接入 `NativeDrawerTokens`、`NativeComponentThemeOverrides.drawer`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。新增 component token 时仍需四处完整接入。
- Drawer 阴影只复用 Modal 的三层 Skia blur 配置，不复用 Modal 的 56dp shadow inset。Drawer 主体是 slide 位移动画，没有 `graphicsLayer(alpha/scale)` 离屏裁剪问题；面板应直接按 placement 贴边，shadow 由面板 `drawWithCache` 外扩绘制。给 Drawer 加 Modal 式安全区会让 top/left/bottom 内容被窗口边缘裁切。
- `showMask = Hidden` 不能使用整窗透明 Popup，否则会像早期 Watermark/Modal 问题一样拦截底层页面。Compose 侧隐藏遮罩时只挂载面板大小 Popup，不提供 Naive clickoutside 的全局捕获；需要可点击关闭时使用 Visible 或 Transparent mask。
- Naive 的 `to` / deprecated `target` 是 DOM selector/HTMLElement。Compose 侧使用 `mount = NativeDrawerMount.Parent`，并把 `NativeDrawer` 放进目标 `Box`，由父容器的尺寸和 `clipToBounds()` 限制显示区域；demo/API 必须说明这个替代关系。
- Resize 不能读取触发条自身的 `size.width/height`，因为触发条只有 3dp。应在拖拽开始时记录当前 panel 宽高，按每帧 drag delta 累积，并用 `nativeDrawerRegulateSize` clamp 后回写；该逻辑已由 `NativeDrawerTest` 覆盖。
- 使用 `NativeDrawerContent` 时 Drawer 外层 `nativeScrollbar` 应保持 true，主体滚动由 DrawerContent 决定；`NativeDrawerContent(nativeScrollbar=false)` 使用 `NativeScrollbar` 复刻官方 scroll demo 的自定义滚动条。
- Drawer 面板不能用 no-op `Modifier.clickable` 阻止后方 mask 命中；那会抢正文文本选择和子控件指针链。应使用不 consume 的 pointer barrier 让 panel 成为 hit target，事件不再落到 sibling mask，同时保留面板内部交互。

## 2026-07-03 Popconfirm 接入记录

- Naive Popconfirm 官方常规 demo 顺序为 basic、custom-action、custom-icon、event、no-icon、actions；entry 没有 `<!--single-column-->`，Compose demo 侧使用两列 `DocCardGrid`，并额外提供 theme 覆盖示例。
- Popconfirm 不是独立定位弹层，应复用 `NativePopover` 的触发、定位、箭头、flip、manual x/y、scrollable、widthMode、fade + scale 动画和 `NativePopoverController`。Popconfirm 自己只负责 panel 结构、默认 warning 图标、action 按钮区和回调关闭语义。
- Naive `positiveText` / `negativeText` 默认来自 Popconfirm locale，传 `null` 时隐藏对应按钮；两者都为 `null` 且没有 action slot 时不渲染 action 区。Compose 侧新增 `popconfirm.positiveText/negativeText` 到 nativeui 语言包。
- Naive `positiveButtonProps` / `negativeButtonProps` 映射为 Compose 的 `NativePopconfirmButtonProps`，默认确定按钮为 small primary，取消按钮为 small default；自定义 `action` slot 会完全替换默认按钮区。
- Naive 点击 positive/negative 时会先调用回调，Promise/返回值为 `false` 时保持打开，其他值关闭并触发 `on-update:show(false)`。Compose 侧同步回调用 `() -> Boolean`，Promise 语义用 `suspend () -> Boolean` 扩展表达，并由 `NativePopconfirmTest` 覆盖返回 false 不关闭的判定。
- Popconfirm token 已接入 `NativePopconfirmTokens`、`NativeComponentThemeOverrides.popconfirm`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。面板 token 只覆盖 Naive CSSR 中的 fontSize、iconSize 22dp、iconColor、icon margin 和 action margin/gap；弹层背景、阴影、圆角和箭头仍由 Popover token 控制。
- Popconfirm 复核截图发现弹层阴影几乎不可见，根因是 Popover 仍使用单层 Compose `Modifier.shadow(12.dp)`，白底小弹层上会被弱化。Popover 已改为按 Naive `boxShadow2` 心智绘制三层 Skia RRect blur，并把 shadow inset 从 14dp 提高到 42dp；`NativePopoverTokens.boxShadow` 默认改为黑色基色，透明度由三层阴影分配，避免二次衰减。这个改动会同时改善 Popover / Popconfirm / Popselect 等复用 Popover 外壳的组件。
- Popconfirm 收尾复核时把回调类型从 `() -> Boolean` 放宽为 `() -> Any?` / `suspend () -> Any?`，更贴近 Naive `boolean | Promise<boolean> | any`：只有 literal `false` 阻止关闭，`Unit` / `null` / `true` 都关闭。示例代码不应再为了关闭而写样板 `true`，只在需要阻止关闭时返回 `false`。`positiveText` / `negativeText` 传空字符串时按 Naive `props.positiveText || locale` 语义回退 locale，传 `null` 才隐藏按钮。
- Popconfirm 文档收尾应包含 Button Props 独立 API 表、Popover 继承 props 的尺寸/padding/hover 保持/onClickOutside/controller 说明、异步确认示例，以及 zh-CN/en-US 的 demo/api/samples key。未覆盖的复杂 Button 能力推荐用 action slot 替换整个操作区。

## 2026-07-03 Highlight 接入记录

- Naive Highlight 官方 demo 顺序为 basic、style、case-sensitive、component；entry 没有 `<!--single-column-->`，Compose demo 侧使用两列 `DocCardGrid` 并保留该顺序，额外补 regex 和 theme 示例覆盖 `autoEscape=false` 与主题 token。
- Naive Highlight 没有独立 theme/styles，默认视觉依赖浏览器 `<mark>`。Compose 没有 DOM mark 默认样式，因此新增 `NativeHighlightTokens(markColor, markTextColor)`，并接入 `NativeComponentThemeOverrides.highlight`、override merge、`NativeSemanticTokens.applyOverrides` 与 `buildSemanticTokens`。默认 mark 保持黄色语义，暗色主题也使用可读文字色。
- `NativeHighlight` 对齐 Naive `splitAndMarkByRegex` 的核心语义：`patterns` 按顺序组成 regex alternation，默认 `autoEscape=true` 做字面量匹配，`caseSensitive=false` 使用忽略大小写匹配，渲染时只给完整 match 应用 `SpanStyle`。
- Compose 侧用单个 `Text(AnnotatedString)` 保留换行、选择和省略；高亮背景不要使用 `SpanStyle.background`，因为 Compose 会按字形/空白 run 绘制，带空格的 `Naive UI` 在深色主题下会出现断层和上下不齐。当前背景由 `TextLayoutResult` 按 match range 在 `drawBehind` 中绘制连续矩形，文字色/字重/下划线等仍走 `SpanStyle`。`SpanStyle` 仍无法等价 Naive 任意 CSS 盒模型，所以 `highlight-style` 中的 padding、border-radius、display 等不能逐字复刻，文档需说明。
- Naive 的 `highlightTag` / `highlightClass` 是 DOM 标签和 class；Compose 侧保留 `highlightTag` / `highlightClass` 作为兼容语义 no-op，视觉定制使用 `highlightStyle` 或 highlight token。
- Compose 文本默认不可像浏览器那样全局选择；文档页可以通过 `SelectionContainer` 统一开启，组件内部也可以显式包。`NativeHighlight` 作为文本展示组件默认 `selectable=true`，并提供 `selectable=false` 给嵌入复杂交互的场景；其他非文本组件不应默认自行开启选择以免抢指针事件。
- 空 pattern 在浏览器 regex 中会产生零宽匹配，视觉上无意义且容易制造大量空片段；Compose 侧忽略空 pattern。`autoEscape=false` 遇到非法 regex 时降级为普通文本，避免渲染期异常把 demo 或应用打断；这属于有意的 Compose 稳定性偏差，API 文档需要写明。

## 2026-07-03 Heatmap 接入记录

- Naive Heatmap 官方 entry 带 `<!--single-column-->`，常规 demo 顺序为 basic、themes、colors、slots；Compose demo 侧使用 `DocCardColumn` 并按该顺序展示，额外提供 theme 覆盖示例说明 `NativeComponentThemeOverrides.heatmap`。
- `NativeHeatmap` 对齐 Naive 的核心 props：`activeColors`、`colorTheme`、`data`、`loadingData`、`fillCalendarLeading`、`firstDayOfWeek`、`loading`、`minimumColor`、`showColorIndicator`、`showWeekLabels`、`showMonthLabels`、`size`、`tooltip`、`xGap`、`yGap`。Slots 映射为 `footer`、`indicator`、`indicatorLeadingText`、`indicatorTrailingText` 和 `tooltipContent`。
- `firstDayOfWeek` 暴露 Naive 公共语义：0 表示周一，6 表示周日；内部用 `((value + 1) % 7)` 转成日历计算顺序。补齐缺失日期、行列定位和 loading matrix 都基于转换后的值，避免把 JS `Date.getDay()` 的 0=Sunday 泄漏到 Compose API。
- Heatmap 数据补洞对齐 Naive `completeDataGaps`：按 timestamp 排序，同一天只保留最后一个数据项；数据区间内缺失日期补 `0`，起始周/结束周用于对齐日历的外部格补 `null`，`fillCalendarLeading=true` 时起始周前导格也补 `0`。
- 颜色分级对齐 Naive `calcColorByValue`：`maxValue == 0`、`value == null` 或 `value <= 0` 使用最低色；否则按 `ceil(value / maxValue * (colors.size - 1))` 取色阶，并限制最大等级。`minimumColor` 与 `activeColors` 优先于 `colorTheme`，`colorTheme` 优先于主题默认色。
- Heatmap token 已接入 `NativeHeatmapTokens`、`NativeComponentThemeOverrides.heatmap`、override merge、`NativeSemanticTokens.applyOverrides` 和 `buildSemanticTokens`。默认色对齐 GitHub-like Naive light/dark activeColors，内置主题色对齐 Naive `green/blue/orange/purple/red` 字面量；尺寸 token 对齐 rect 10/11/12dp、radius 2dp、gap 2/3dp、week label 27dp、footer margin 17/8dp。
- Loading 态在 `loadingData` 为空时渲染 7 x 53 骨架矩阵，颜色在 loadingColorStart/end 之间循环；loading 时不启用 tooltip。Compose 侧使用 Row/Column 渲染固定尺寸单元格而不是 Canvas，以便每个格子可以保留独立 tooltip 命中区。
- Naive 的 `tooltip` 可以是 `boolean | TooltipProps`；Compose 侧拆成 `tooltip: Boolean`、`tooltipPlacement`、`tooltipDelayMillis` 和 `tooltipContent`，不伪造 JS 对象参数。Naive 的 class/style/theme-class 等 DOM 能力不暴露同名参数，使用 `modifier`、slot 和主题覆盖表达。
- Heatmap basic demo 应严格贴近 Naive 官方结构：第一行 switch + 周开始日 select，第二行 size/year radio，success alert 统计信息在 heatmap 上方，默认不打开 tooltip。不要把 activeColors/minimumColor 优先级提示放进 basic；该说明属于 colors/API。Compose demo 不要再用 `NativeScrollbar(xScrollable=true)` 包一年热力图，否则会因为纵向滚动能力和固定高度出现右侧竖滚动条；轻量 `Modifier.horizontalScroll()` 足够表达 Naive `n-scrollbar x-scrollable` 的横向溢出需求。
- Heatmap 性能复核：不要给 basic/themes/colors/theme demo 默认 `tooltip=true`，否则每个一年热力图会生成 365 个 Tooltip 触发器，多个 demo 同页时组合成本很高。组件内部矩阵应一次填充 7 x N 表，不要按每个格子反复扫描 rects；静态格子也不要每格持有 `animateColorAsState`，loading 骨架用共享 loadingColor 动画即可。
- `NativeRadioGroup` 只是状态/轨迹 provider，内部用 `Box` 承载 content，不会自动像 Naive `n-radio-group` 一样横向排列多个 `NativeRadioButton`。在 Heatmap basic 这类控制区里，每个 radio group 必须在 content 内显式包 `Row(horizontalArrangement = Arrangement.spacedBy(0.dp))`，再把多个 group 放进外层 `FlowRow`；否则按钮会叠在同一位置，只露出当前选中项，右侧边框看起来像被裁掉。
- Heatmap 收尾复核时确认：`value = null` 的补齐格和 loadingData 占位格应只占位，不绘制最低色 cell，也不挂 tooltip；`value = 0` 才绘制最低色。loadingData 为空时的 7 x 53 骨架矩阵应共享同一个 timestamp，避免测试和 tooltip scope 出现无意义差异。默认 tooltip 日期应近似浏览器 `toLocaleDateString()`，zh/ja/ko 使用 `yyyy/M/d`，英文使用 `M/d/yyyy`。
- Heatmap demo 的年份 radio 必须真正驱动对应年份数据，不能所有年份复用当前年数据；查看代码应包含可复制的 sample data helper、控制区、横向滚动容器和主题覆盖示例。API 文档应拆分为 Props、Slots、Types / Theme、Events / Methods / Differences，明确 `tooltip` 对象参数在 Compose 中拆分为 `tooltip`、`tooltipPlacement`、`tooltipDelayMillis` 和 `tooltipContent`。

## 2026-07-04 Infinite Scroll 接入记录

- Naive Infinite Scroll 官方 entry 没有 `<!--single-column-->`，常规 demo 只有 basic、chat；Compose demo 侧使用两列 `DocCardGrid` 并保持这两个官方示例顺序，额外提供 LazyList trigger 示例时必须明确标成 Compose 扩展。
- Naive `NInfiniteScroll` 本体是 `NxScrollbar` 包装，props 只有 `distance`、`scrollbar-props`、`on-load`。Compose 侧 `NativeInfiniteScroll` 复用 `NativeScrollbar`，把 `scrollbar-props` 拆成 `state`、`trigger`、`xScrollable`、`scrollbarSize`、`xPlacement`、`yPlacement`、`contentPadding`、`inverted` 等明确参数；组件没有独立主题 token。
- Naive 触发逻辑同时监听 `onScroll` 和向下 `wheel`：`scrollTop + clientHeight >= scrollHeight - distance` 时调用 `onLoad`，内部 `loading` 锁防重入，回调异常会被吞掉。Compose 包装版应保留 onScroll + 向下滚轮检查；首次组合不应因内容不足自动加载，避免偏离 Naive 的事件触发心智。
- Compose demo 页是外层 `NativeScrollbar` 嵌套 Infinite Scroll 卡片；内层滚到底且 `hasMore=true` 时必须继续拦住向下滚轮并触发/等待加载，只有 `hasMore=false` 后才把底部剩余滚轮传给外层页面。实现上需要同时用 `nestedScroll(onPostScroll)` 处理正常剩余量，并在 `PointerEventPass.Initial` 兜底拦截“已到底还有更多”的鼠标滚轮。
- Compose `ScrollState.maxValue` 等价于浏览器 `scrollHeight - clientHeight`，因此包装版和普通 `ScrollState` trigger 用 `scrollTop >= maxValue - distancePx` 判定；公共测试函数仍保留 `scrollTop + clientHeight >= scrollHeight - distance` 形态，方便对照 Naive 源码。
- `NativeInfiniteScrollTrigger(scrollState)` 只负责给已有 `verticalScroll` 挂加载触发器；`NativeInfiniteScrollTrigger(lazyListState)` 是 Compose 扩展，适合 `NativeLazyScrollbar` / `LazyColumn`，其中 `distance` 表示距离末尾剩余 item 数，不是 Dp/px。API 文档必须写清楚这个偏差，避免用户把两种 distance 混用。
- Infinite Scroll 没有默认文案，因此 nativeui 语言包无需新增 key；demo 中的加载中、没有更多和星期文案放在 demo i18n。示例代码应展示可复制的状态更新、异步 loading 锁和 `delay`，不要只写孤立 `onLoad = {}`。

## 2026-07-04 Equation 取舍记录

- Naive Equation 是对 KaTeX 的薄封装，核心 props 为 `value`、`katex`、`katexOptions`，由 ConfigProvider 注入 katex 并调用 `renderToString` 输出 DOM/HTML。
- Compose Desktop 侧如果用原生公式库或截图/位图方式渲染，很难保持浏览器 DOM 中公式片段的选择、复制和 KaTeX CSS 兼容语义；只能稳定复制 LaTeX 源文本，和 Naive 的可交互心智有明显偏差。
- 现阶段决定不实现 Equation，并从 demo 侧边栏移除占位项；数据展示分组计数按当前可访问组件调整为 20。后续若出现 Compose 原生文本级公式渲染与复制方案，再重新评估。

## 2026-07-04 组件清单审计记录

- 对照 `/mnt/public/project/github/naive-ui/src/*/demos` 的文档入口，当前 demo 侧边栏覆盖 94 个页面，额外包含项目概览页；已无 `available = false` 占位项。
- 未作为独立侧边栏页面的 Naive 文档入口为 `equation`、`config-consumer`、`legacy-grid`、`legacy-transfer`。其中 Equation 按本轮取舍移除；Config Consumer 语义并入 Config Provider / use config 相关文档；Legacy Grid 与 Legacy Transfer 属于 Naive 兼容旧 API，不进入当前 Compose 版现代组件菜单。
- 因此后续“下一个组件”不应再从侧边栏占位项中推进，而应转为全量视觉回归、主题/暗色审计、API 表漂移检查和跨组件交互补测。

## 2026-07-04 交互回归审计记录

- 全量 `compileKotlinDesktop` 与 `desktopTest` 通过；demo 启动到 `rebuilt interactive ready`，`timeout` 结束返回 124 属于预期强制退出。
- 侧边栏审计：94 个菜单项都有对应 route 分支，分组声明计数与实际子项一致，无重复菜单项，无 `available = false` 占位项。对照 Naive demo 入口，剩余未独立接入项仍是已记录的 `equation`、`config-consumer`、`legacy-grid`、`legacy-transfer`。
- 文档结构审计：所有 `PageAdvanced` 页面都有 `DocPageHeader`、示例区和 API 区；Image / TimePicker 使用旧版 `imageCard/timePickerCard(title, description, code, content)` 封装，机器扫描不识别 `sampleCode` 名称，但实际仍有查看代码内容。
- 高风险交互抽查：Watermark fullscreen 仍走同窗口 overlay host，不用 Popup；Modal `showMask=false`、Drawer `showMask=Hidden` 仍使用内容/面板大小 Popup，避免透明全屏层拦截底层页面；Infinite Scroll 的 `hasMore` 嵌套滚动边界仍保持“有数据时拦截到底滚轮、无数据时放行”；Anchor 的 `activeHref` 与 `targetedHref` 仍分离，滚动不会改卡片 target 边框；Button/PageHeader/Breadcrumb 外链仍使用 `NativeDesktopLinks`。
- 默认文案抽查：nativeui / demo 双语 JSON 有效，Image 工具栏 tooltip 通过 i18n key 读取，中文仅作为 fallback；Time relative 根据 `localeTag` 在中文/英文单位间切换。

## 2026-07-04 全组件语义审计补充记录

- 本轮新增 `docs/COMPONENT_AUDIT_2026-07-04.md` 作为全组件语义回归矩阵。审计覆盖 `nativeui/components` 下 102 个 `Native*.kt` 文件、demo 侧 94 个菜单页面、Naive UI 97 个 demo entry、主题 override 链路、i18n JSON、外链调用和测试覆盖。
- 菜单与路由复核仍保持 94 个 sidebar item、94 个 route branch、无重复、无 `available=false`；Naive 未独立接入项仍只有 `equation`、`config-consumer`、`legacy-grid`、`legacy-transfer`，均已有取舍记录。
- `NativeComponentThemeOverrides` 当前 58 个 component token 字段在 `merge()` 与 `NativeSemanticTokens.applyOverrides()` 中都有完整链路；新增 token 时仍必须同步 data class、merge、applyOverrides 和 `buildSemanticTokens`。
- `NativeVirtualList` 纠偏：`itemResizable=false` 或 `ignoreItemResize=true` 时 item 按 `itemSize` 固定高度；只有 `itemResizable=true && !ignoreItemResize` 时使用 `heightIn(min = itemSize)` 允许动态高度。这样才真正对齐 Naive 的动态尺寸开关与“忽略尺寸变化换性能”的语义。
- `NativeVirtualListState` 新增 `NativeVirtualListScrollToOptions`、`NativeVirtualListScrollPosition`、`scrollTo(top)`、`animateScrollTo(top)`、`scrollToKey()`、`animateScrollToKey()`、`scrollTo(options)` 和 `animateScrollToBottom()`。其中 `scrollTo(left, top)` 的 `left` 只保留 Naive `(x, y)` 调用形态；Compose 当前 VirtualList 是纵向 LazyColumn，不支持横向滚动。
- `NativeTabs` 纠偏：纵向 Card tabs 现在和横向 Card tabs 一样支持 `closable` / `closableIndices` / `onClose`，并在 `autoScrollToEndOnAdd=true` 且数量增加后滚到新增标签。后续复核 Tabs 时要同时检查 top/bottom/left/right 四种 placement，不能只看横向 demo。
- DataTable 的 `virtualScrollX` / `virtualScrollHeader` 仍是已文档化兼容参数：当前 Compose 版本按完整列集合渲染，不裁剪横向列。若要补齐，应作为 DataTable 专项实现，不要把兼容参数当作已完成横向虚拟滚动。
- 当前组件测试覆盖仍集中在 Anchor、Calendar、DataTable、Drawer、Form、Heatmap、Highlight、InfiniteScroll、LoadingBar、Modal、Pagination、Popconfirm、QRCode、Select、Steps、Table 等高风险组件；早期基础/展示组件仍主要依赖编译、静态审计和人工交互回归。后续优先补 Button/Input/Menu/Tabs/Scrollbar/Tooltip/Popover 行为测试或截图回归。

## 2026-07-04 demo 文档页布局记录

- 对照 Naive UI demo 页，普通组件文档页不应把整个正文包进大号 Surface 卡片；页面应是左侧组件菜单、中央文档正文、右侧页面 Anchor 的三栏结构。`DocSection` / `DocApiSection` 也应作为普通章节标题和内容流展示，只有具体 demo 用例继续使用 `NativeCard`。
- 右侧目录由公共文档层自动收集：`DocCardGrid` / `DocCardColumn` 注册全部 demo 卡片标题，`DocApiSection` 注册 API 小节，并用 `NativeAnchor` 渲染为右侧导航。目录中 demo 项保持原示例顺序；API 小节归入一个 `API` 父级链接，接近 Naive UI 文档右侧导航。
- 页面级 Anchor 点击继续复用 `NativeAnchorState.targetedHref`，只在点击目录项时改变对应 demo card 的 target 边框；滚动只更新 active 高亮，不改变已选 card 边框，保持之前 Anchor 组件对齐 Naive 的语义。
- 右侧目录中的 `API` 只是分组标题，不应复用第一个 API 表的 href；否则点击后续 API 子项时父级/首项会抢占 active 视觉。Naive `AnchorLink` 是 exact href active，子项需要用自己的 href 高亮。
- Anchor 点击滚动期间会设置 `skipScrollHandling` 跳过自动 active 解析；`skipScrollHandling` 本身不能作为 active 解析 `LaunchedEffect` 的 key。否则动画结束从 true 恢复 false 时会立即重算 active，靠近页面底部的子项会因为 scroll max clamp 被回算到前一个目标，表现为点击第 2/3 个子项没有高亮。
- Anchor 点击完成后还需要按当前 `ScrollState.value` 临时锁定点击 href，直到真实滚动值再次变化再恢复自动 active 解析。原因是 Compose target 坐标/targetMap 可能在动画结束后一帧继续回写；如果页面已经滚到底，后续 API 子项无法滚到 bound 内，自动解析会把 active 抢回第一个 API 子项，右侧目录就表现为子项 2、3 点击不高亮。
- `AnchorPageAdvanced` 内部有自己的 `NativeAnchorHost`，因此需要把外层文档目录的 `LocalDocPageAnchorState` 作为 additional state 传入，避免内部 host 覆盖导致右侧文档目录无法注册 target。
- DataTable、Virtual List、Image、Transfer 等 `DocLazyPage` 重型页面仍保留 Lazy 滚动策略；不要为了右侧目录强行改成普通 `ScrollState` 页面。若后续给 Lazy 文档页补右侧目录，需要单独设计 LazyListState 版本的文档 Anchor，不应伪造一个不可滚动的 `ScrollState`。

## 2026-07-04 v0.1 验收收尾记录

- nativeui 模块版本源统一放在 `xyz.labmem.compose.nativeui.core.NativeUiVersion`，当前 `VERSION = "0.1.0"`、`DISPLAY_VERSION = "v0.1"`；demo 侧边栏和概览页只读取该对象展示组件版本，后续升级版本时同步该对象和 `nativeui/build.gradle.kts` 的 `version`。
- Dokka 已接入 `nativeui` 模块，使用 Dokka Gradle plugin 2.0 的 V2 task `:nativeui:dokkaGenerate`，HTML 输出为 `nativeui/build/dokka/html/index.html`；`nativeui/src/dokka/module.md` 使用 `# Module ...` 标题，格式必须符合 Dokka module/package docs 规范。
- Dokka 2.0 在本机 JDK 25.0.3 下会因 Kotlin descriptor analysis 解析 `java.version=25.0.3` 失败；生成 API 文档需要让 Gradle 运行在 JDK 21。当前用 SDKMAN 安装了 `21.0.11-ms` 验证通过。后续若换机器，优先使用 JDK 21 跑 Dokka。
- `docs/AI_USAGE_GUIDE.md` 是给下游项目和 AI agent 直接使用 NativeUI 的机器可读指南；更新公共 API、controller/state 模式、浏览器差异或重要跨组件规则时要同步更新该文档。
- `docs/RELEASE_CHECKLIST_V0_1.md` 记录 v0.1 距离正式发布还缺的 Maven 坐标、publish/signing、CHANGELOG、tag、截图回归和测试补强项；不要把它当作已经发布的证明。
- 公开顶层 NativeUI class / enum / object / interface 已补 Dokka `@author ltty`；后续新增公开 API 时也要补作者标签和必要 KDoc，避免 Dokka 只生成裸签名。

## 2026-07-04 README 与概览文档收口记录

- demo 概览页面向组件使用者，只保留当前版本、底层能力、demo 国际化和已接入组件范围；验收基线与 `NativeComponentStandards` 开发规则不再在概览页展示，相关标准继续保留在 `docs/DEVELOPMENT_BASELINE.md`、`docs/DEVELOPMENT_MEMORY.md` 和发版清单中。
- 根目录 `README.md` 作为中文默认使用者说明，英文说明移到 `README-en.md`；README 不放开发约定、验收命令、内部审计或发版清单入口，给 AI agent 使用的机器可读指南仍是 `docs/AI_USAGE_GUIDE.md`。

## 2026-07-04 Maven 发布配置记录

- `nativeui` Maven 坐标调整为 `xyz.labmem.compose:nativeui:0.1.0`；`NativeUiVersion.VERSION` 仍是运行时版本源，升级时需要同步 Gradle `version` 与该对象。
- 发布插件使用 Vanniktech Maven Publish plugin，接入 Maven Central Portal、Apache-2.0 POM 元数据、Dokka javadoc 与签名流程；本地验证优先跑 `:nativeui:publishToMavenLocal`，再用独立 Compose Desktop consumer 从 `mavenLocal()` 引用坐标编译。
- Maven Central 真正发布前仍需要 Central Portal 账号、`xyz.labmem.compose` namespace 验证、Portal token、GPG signing key，以及确认 POM URL / SCM URL / developer metadata 是否是最终公开信息。操作说明记录在 `docs/PUBLISHING.md`。

## 2026-07-05 发布命名空间迁移记录

- Maven 坐标继续保持 `xyz.labmem.compose:nativeui:0.1.0`；源码包名同步迁移为模块命名空间：`nativeui` 使用 `xyz.labmem.compose.nativeui.*`，demo 使用 `xyz.labmem.compose.nativeui.demo`，`nativeTwemoji` 使用 `xyz.labmem.compose.nativetwemoji`，`nativeXIcons` 使用 `xyz.labmem.compose.nativexicons`。
- `nativeui` 生成资源包迁移为 `xyz.labmem.compose.nativeui.generated.resources`，demo 生成资源包迁移为 `xyz.labmem.compose.nativeui.demo.generated.resources`；Dokka 抑制规则也要跟随新资源包名。
- 这是 v0.1.0 发布前的公共 API 包名定稿。后续文档、示例、AI 使用指南和外部 consumer smoke test 都必须使用 `xyz.labmem.compose.nativeui.components/core/theme/i18n` 下的导入路径。
- v0.1.0 已通过 Vanniktech `publishAndReleaseToMavenCentral` 上传并请求自动发布，Central Portal deployment id 为 `8de7a7bf-c42a-4f30-ab43-dd9a04f7461d`。Maven Central CDN 同步可能延迟，公开验证路径为 `https://repo.maven.apache.org/maven2/xyz/labmem/compose/nativeui/0.1.0/nativeui-0.1.0.pom`。
- 本机 `/mnt/public` 是 NTFS3 挂载，大量迁包后 Gradle stale output cleanup 可能在 build 目录遍历上卡很久。发版验证改用 `/tmp/nativeui-release-work` ext4 临时副本执行，排除 `.git`、`.gradle`、`.kotlin` 和所有 `build` 目录；后续遇到同类清理卡顿可优先用干净 ext4 副本验证。

## 2026-07-05 资源模块 Maven 发布记录

- `nativeXIcons` 与 `nativeTwemoji` 作为独立 KMP 资源模块发布，不打进 `nativeui` 主包；推荐依赖坐标分别是 `xyz.labmem.compose:nativexicons:0.1.0` 和 `xyz.labmem.compose:nativetwemoji:0.1.0`。
- 每个 KMP 模块都会发布根 metadata 坐标和 desktop target 变体。使用者应声明根坐标，例如 `implementation("xyz.labmem.compose:nativeui:0.1.0")`；Gradle 会按 Compose Desktop consumer 自动解析到 `nativeui-desktop`。`nativexicons` / `nativetwemoji` 同理会解析到各自 `-desktop` 变体。
- `nativeXIcons` / `nativeTwemoji` 已接入 Vanniktech Maven Publish、Dokka javadoc、Apache-2.0 POM、签名和 Maven Central credential 校验。desktop 依赖使用 `compose.desktop.common`，避免发布 POM 里带当前操作系统专属依赖。
- `:nativeXIcons:publishAndReleaseToMavenCentral :nativeTwemoji:publishAndReleaseToMavenCentral` 已在 `/tmp/nativeui-release-work` ext4 临时副本执行成功，Central Portal deployment id 为 `658779f2-eb68-46b1-a325-35404bf77f4b`。执行后 Portal 已进入 validating/publishing；Maven Central CDN 同步可能延迟，公开验证路径为 `https://repo.maven.apache.org/maven2/xyz/labmem/compose/nativexicons/0.1.0/nativexicons-0.1.0.pom` 和 `https://repo.maven.apache.org/maven2/xyz/labmem/compose/nativetwemoji/0.1.0/nativetwemoji-0.1.0.pom`。
- README / README-en / AI_USAGE_GUIDE 已记录 v0.1.0 的使用环境口径：Kotlin `2.2.20`、Compose Multiplatform `1.11.0`、JVM/JDK `21`、Gradle Wrapper `9.4.1`。这是“构建并验证环境 / 推荐不低于”的说明，不承诺未测试过的更低版本兼容；后续升级 Gradle 版本目录或 toolchain 时必须同步这些文档。

## 2026-07-05 demo 跨平台打包记录

- demo 模块的 Compose Desktop native distributions 已收口为应用包：`packageName = "NativeUI Demo"`，`packageVersion` 从 `project(":nativeui").version` 读取，确保 demo 安装包版本跟随 nativeui 组件版本；vendor/description/license 元数据和平台设置齐全。默认 target formats 为 `.dmg`、`.msi`、`.deb`；RPM 因本机 JDK `jpackage` 报 `Invalid or unsupported type: [rpm]`，改为 `-PnativeuiDemoEnableRpm=true` 显式启用，避免默认 `packageDistributionForCurrentOS` 在普通 Linux 环境失败。
- Compose Desktop 原生安装包仍需在对应 OS 上构建：macOS 产 `.dmg`，Windows 产 `.msi`，Linux 产 `.deb`；这是 jpackage/系统打包器边界，不是 demo 代码可跨系统交叉编译的问题。
- demo 图片资源不能只依赖源码目录 `demo/src/commonMain/composeResources/drawable`，安装包运行时该目录不存在。新增 `demoDrawableResourceFile()`：开发态优先使用源码文件，安装包态从 classpath `composeResources/xyz.labmem.compose.nativeui.demo.generated.resources/drawable` 复制到临时目录，临时目录版本使用 `NativeUiVersion.VERSION`，供 `NativeImage` / `NativeUpload` 这些需要文件路径或可打开文件的示例使用。
- 验证通过：`:demo:compileKotlinDesktop`、`:demo:desktopTest`、`:demo:createDistributable`、`:demo:packageDeb`、`:demo:packageDistributionForCurrentOS`，并直接运行 app image 到 `rebuilt interactive ready`。产物为 `demo/build/compose/binaries/main/deb/nativeui-demo_0.1.0-1_amd64.deb`。
- `packageReleaseDeb` 默认会启用 Compose Desktop release build type 的 ProGuard。当前组合 Compose `1.11.0` + ProGuard `7.7.0` 处理 `NativeTextField` 这种大型 Composable 时会生成非法 stack map frames，安装后的 release deb 启动会报 `java.lang.VerifyError: Inconsistent stackmap frames`。demo 侧已关闭 `buildTypes.release.proguard.isEnabled`，优先保证 release 安装包可运行；若后续升级 Compose / ProGuard 想重新开启，需要同时验证 `:demo:packageReleaseDeb` 并从解包目录直接运行到 `rebuilt interactive ready`。
- 安装包体积优化：`compose.materialIconsExtended` 在 `nativeui` / `demo` 中没有源码引用，移除后 deb 从约 144MB 降到约 111MB；`nativeui_main_regular.ttf` 是 20MB 的阿里巴巴普惠体，Naive UI 本身使用浏览器/系统字体栈，因此移除内置字体并让 `NativeTheme` 使用 Compose 默认 `Typography()` 后，deb 降到约 98MB。代价是不同系统字体会带来轻微字体观感差异；如后续要求跨平台字形完全一致，应考虑独立可选字体包或子集化字体，而不是把完整 CJK 字体重新塞进主包。

## 2026-07-06 v2 自适应底座记录

- v2 自适应断点以 Compose 容器约束为准，不照搬浏览器像素：`Compact < 640.dp`、`Medium 640..1023.dp`、`Expanded 1024..1279.dp`、`Wide >= 1280.dp`。公共入口为 `NativeBreakpoint`、`NativeAdaptiveInfo`、`LocalNativeAdaptiveInfo` 和 `NativeResponsiveMode(Auto/Off)`。
- demo 文档 shell 对照 Naive UI `demo/pages/Layout.vue` 与 `demo/SiteHeader.vue`：`viewport >= 1200.dp` 显示左侧组件菜单，否则折进右上角 Popover；`viewport >= 900.dp` 且非概览页显示右侧页面 Anchor；Compact 隐藏右侧 Anchor 并收紧正文边距。
- 窄屏右上角组件菜单不能直接复用 `NativePopover` 的默认面板。当前 Popover 为了绘制阴影使用外层 `NativePopoverShadowInset` padding，这块在 Compose `Popup` 中会参与命中测试；贴近 header / trigger 时会盖住 hamburger 按钮，表现为菜单打开后点不到按钮、也不好关闭。demo shell 改用专用 `Popup` + `DocMobileMenuPositionProvider`，让面板本体才吃鼠标事件；全局 Popover 如要修复需专项回归 Tooltip/Popover/Popconfirm/Popselect/Dropdown 类浮层。
- `DocLazyPage`、`DocPageHeader`、`DocSection`、`DocApiSection` 和 `DocDemoCard` 已接入自适应：Compact 下 API 表改为字段式堆叠卡片，示例代码横向滚动，标题字号与 padding 收紧；demo card 双列仍按内容宽度 `>= 960.dp` 判断。
- 新增组件级 Auto/Off 规则时不得破坏既有显式参数：显式布局参数优先，`responsive = Off` 保持旧行为。当前已接入 `NativeSteps`（窄于 520dp 自动竖排）、`NativePagination`（窄宽隐藏 size picker / quick jumper，compact 进入 simple）和 `NativeTransfer`（窄于 640dp 上下堆叠）。
- demo 示例中表达固定推荐宽度时优先用 `Modifier.widthIn(max = ...).fillMaxWidth()`，不要再直接写 `Modifier.width(300.dp/480.dp/620.dp)` 导致窄窗口溢出。需要真实固定尺寸语义时必须在示例说明中写清楚原因。

## 2026-07-06 demo Compose Desktop 应用能力记录

- Compose Desktop 官方 `Tray` 当前不适合作为 demo 托盘完整方案：`ui-desktop` 源码仍有 `add mouse click/double-click/right click listeners` TODO，双击恢复窗口和右键菜单在不同 Linux 桌面环境下会失效或行为不一致。
- demo 应用层改用 `DemoDesktopTrayController`：Linux 优先直接通过 JNA 调用 `libayatana-appindicator3` / `libappindicator3` 接入 AppIndicator / StatusNotifierItem，再回退 `com.dorkbox:SystemTray`；Windows/macOS 从 Dorkbox 开始。全部 Desktop 平台最终都会尝试 JDK AWT `SystemTray` / `TrayIcon` 兜底。
- Linux 下 Dorkbox 仍可能因 AppIndicator 库名探测卡住或回落 AWT。demo 当前由后台线程限时 3500ms 初始化 Dorkbox，超时后会继续尝试 JDK AWT；安装结果而非 OS 判断决定窗口是否可以隐藏到托盘。KDE / Wayland 下裸 JDK AWT 托盘仍可能受桌面环境限制。
- demo 的 AppIndicator 后端会生成临时 PNG 图标，创建 GTK menu，并把显示/隐藏窗口绑定到首个菜单项；`app_indicator_set_secondary_activate_target` 只覆盖 AppIndicator 协议里的中键 secondary activation。Linux SNI/AppIndicator 不保证提供跨桌面一致的双击事件，不能把“双击恢复”作为 Linux 验收硬条件；右键/左键菜单和菜单项恢复窗口才是可靠路径。
- Linux deb jpackage 依赖改为 `libayatana-appindicator3-1`；运行时代码仍按 Ayatana -> 旧 `libappindicator3` 顺序加载，兼容旧系统。jpackage 的 `--linux-package-deps` 不接受 Debian alternative depends 里的 `|`，不能直接写 `libayatana-appindicator3-1 | libappindicator3-1`。
- `NativeSystemNotificationManager` 的 Desktop 后备链为：Linux 优先 `notify-send`、macOS 优先 `osascript`，两者失败后都回退 AWT `TrayIcon.displayMessage`；Windows 直接走 AWT。这样通知能力不会因单个平台工具缺失而完全失效。
- Compose `Window` 必须保持挂载，隐藏到托盘时手动设置底层 AWT `Frame.isVisible=false`；不能改用 `Window(visible = false)`，否则 Compose Desktop 会把最后一个窗口视为消失并结束应用，托盘也会一起释放。窗口尺寸和位置仍由 `rememberWindowState` 保留。
- Compose Desktop `Window` 的 `onCloseRequest` 在当前用法下可能保留窗口创建时的旧闭包；托盘可用状态这类后续异步安装结果要通过 `rememberUpdatedState` 读取最新值，否则关闭按钮会拿到启动早期的 `trayAvailable=false` 并直接退出。
- 窗口隐藏后不要只等待普通重组去刷新托盘菜单；Frame 不可见时 DBusMenu 可能仍显示旧 label。`hideToTray()` / `showMainWindow()` 应在状态变化后立即调用 `DemoDesktopTrayController.update()`，确保菜单第一项在“隐藏到托盘”和“显示窗口”之间同步切换。
- Compose Desktop `application` 会在没有 active composition 时结束；不用官方 `Tray` 时，隐藏最后一个窗口后必须在 root composition 里保留一个只挂起的托盘保活 `LaunchedEffect { awaitCancellation() }`，并且只在托盘安装成功后启用。否则窗口关闭后进程会退出，系统托盘图标也会立即消失。
- 系统托盘属于应用生命周期能力，不应放进 `nativeui` 组件库默认启动逻辑。组件库里已有的 `NativeSystemNotificationManager` 是独立底层工具；demo 托盘桥接只服务 demo 桌面宿主。
- 托盘后端安装失败的平台不能隐藏窗口到托盘，否则用户无法恢复；demo 当前策略是关闭窗口直接退出，并且不向顶栏/移动菜单暴露系统通知按钮。
- 托盘菜单和系统通知文案放在 demo i18n 的 `demo.desktop.*`，窗口标题也读取同一组 key；后续新增应用级桌面能力时同步 zh-CN/en-US。

## 2026-07-06 v0.2 版本切换记录

- 当前发布版本切到 `0.2.0`，展示版本为 `v0.2`。需要同步的位置包括 `nativeui/build.gradle.kts`、`nativeXIcons/build.gradle.kts`、`nativeTwemoji/build.gradle.kts` 和 `NativeUiVersion.VERSION` / `DISPLAY_VERSION`。
- 使用者入口文档同步为 `xyz.labmem.compose:nativeui:0.2.0`、`xyz.labmem.compose:nativexicons:0.2.0`、`xyz.labmem.compose:nativetwemoji:0.2.0`；README、README-en、AI_USAGE_GUIDE、PUBLISHING 和 Dokka module 页需要一起改，避免下游 AI 或用户复制旧坐标。

## 2026-07-07 v3 全平台适配启动记录

- v3 分支目标切到 Compose Multiplatform 全平台适配：Desktop 继续作为完整基线，Android 与 Web/Wasm 逐步补齐。原 `:demo` 模块已重命名为 `:desktopDemo`；后续完成组件与底座适配后，再新增 `androidDemo` 与 `webDemo`，不要把桌面托盘、AWT、jpackage 等宿主能力带进移动端或 Web demo。
- `nativeui`、`nativeXIcons`、`nativeTwemoji` 均已接入 Android KMP library target 与 `wasmJs { browser() }` target。Android 使用官方 `com.android.kotlin.multiplatform.library` 插件，当前公共配置为 `compileSdk = 36`、`minSdk = 24`；Kotlin 版本升级到 `2.3.20`。原因是 Compose/Wasm 依赖树会把 `kotlin-stdlib-wasm-js` 解析到 `2.3.20`，Kotlin `2.2.20` 编译 Wasm 资源生成代码时会出现缺 stdlib/Compose resource 类型的编译器分析崩溃。
- 新增 `NativePlatformRuntime` / `NativePlatformInfo` / `NativePlatformCapabilities` / `LocalNativePlatformInfo`。组件迁移到 `commonMain` 后优先读取这个平台信息判断 hover、pointer icon、外部 URI、本地文件和系统通知等能力；不要在 common 组件里直接引入 AWT、Desktop、FileDialog、ProcessBuilder 或浏览器 DOM 假实现。
- `NativeTheme` / `NativeThemeDefaults` 已从 `desktopMain` 迁到 `commonMain`，作为后续组件迁移的主题入口。第一批实际迁移到 common 的组件为 `NativeDivider`、`NativeSpace`、`NativeFlex`，均已通过 Desktop 与 Wasm 编译。后续迁基础组件时优先选择只依赖 Compose common、主题 token 和纯布局的组件，迁完必须同时跑 `:nativeui:compileKotlinDesktop` 与 `:nativeui:wasmJsMainClasses`。
- 第二批展示组件已迁到 common：`NativeSurface`、`NativeLoading` / `NativeSpin`、`NativeSkeleton`、`NativeEmpty`、`NativeIcon`、`NativeGradientText`、`NativeResult`、`NativeTypography`、`NativeStatistic`、`NativeThing`、`NativeCollapseTransition`、`NativeAlert`。这批验证了 Compose Resources 图标和基础动画在 Wasm target 下可编译。
- `NativeI18nRuntime` 已补 Android 与 Wasm actual。Android actual 使用 Android ICU 与 classloader/file 读取；Wasm actual 保留内置 fallback，明确不支持同步 classpath/file 读取，后续 `webDemo` 应用层需要用 Compose Resources 或 fetch 异步加载后调用 `NativeI18nRegistry.registerJson()`。
- 当前验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop :nativeXIcons:compileKotlinDesktop :nativeXIcons:wasmJsMainClasses :nativeTwemoji:compileKotlinDesktop :nativeTwemoji:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
- 当前机器没有 Android SDK，`bash ./gradlew :nativeui:compileAndroidMain --console plain --no-configuration-cache --max-workers=1` 停在 `SDK location not found`。这不是 Kotlin 代码错误；需要配置 `ANDROID_HOME` 或 `local.properties sdk.dir` 后继续验证 Android target。
- 资源模块目前只有目标骨架通过：`nativeXIcons` / `nativeTwemoji` 的公共 API 和 SVG 渲染仍在 `desktopMain`，Android/Web consumer 暂时拿不到等价 API。后续需要把资源索引、bytes 加载、SVG painter 分成 common API + desktop/android/wasm actual，或改用 Compose Multiplatform Resources。

## 2026-07-07 v3 common 组件迁移批次记录

- `NativeScrollbar`、`NativeLazyScrollbar`、`NativeScrollStateVerticalScrollbar`、`NativeScrollStateHorizontalScrollbar` 已迁到 `commonMain`；`LocalNativeLazyViewportBounds`、`LocalNativeLazyScrollSignal`、`NativeLazyScrollSignalHolder` 从 `NativeImage.kt` 拆成 `NativeLazyViewportLocals.kt`。这些 locals 不再属于 Image 专用能力，Anchor/Affix/Image/Scrollbar/后续移动端懒加载都应复用同一套滚动视口信号。
- 本轮新增/迁移到 common 的展示、布局和导航组件包括：`NativeCard`、`NativeList`、`NativeMarquee`、`NativeTimeline`、`NativeCountdown`、`NativeDescriptions`、`NativeSteps`、`NativeCode`、`NativeHighlight`、`NativeLog`、`NativeVirtualList`、`NativeInfiniteScroll`、`NativeCollapse`、`NativeElement`、`NativeLoadingBar`、`NativeRouter`、`NativeTable`、`NativeCarousel`、`NativeTabs`、`NativePageHeader`、`NativePickerColumn`、`NativeFieldAffordances`、`NativeTree`。
- 本轮新增/迁移到 common 的表单和录入基础包括：`NativeForm`、`NativeGrid`、`NativeTextInputCore`、`NativeCheckbox`、`NativeRadio`、`NativeSwitch`、`NativeSlider`、`NativeRate`、`NativeInputOtp`。这些控件已经保留 Form 协作、controller 和主题 token，不再依赖 desktop source set。
- `NativeGrid` 的 `NativeGridResponsiveMode.Screen` 原本在组件里直接使用 AWT `Toolkit` 读取屏幕宽度。v3 后改为 `nativeGridScreenWidthDp(density)` expect/actual：desktop actual 继续使用 AWT，android actual 使用 `Resources.getSystem().displayMetrics`，wasm actual 返回 `null` 并回落到容器宽度。后续 common 组件遇到“屏幕/窗口/系统能力”时也应抽平台 actual，不要把 JVM API 带入 common。
- `NativeCode(uri = true)` 原本使用 JVM `URLDecoder`；对照 Naive UI 源码实际是 `window.decodeURIComponent(props.code)`。v3 后改为 common `nativeDecodeUriComponent()`，只处理百分号 UTF-8 解码，不把 `+` 当空格，语义更接近 Naive。
- `NativeCarousel` common 化时把 `System.currentTimeMillis()` 替换为 `TimeSource.Monotonic`，用于滚轮节流和拖拽速度计算。后续 common 代码里不要直接用 `System.currentTimeMillis()` / `System.nanoTime()`；需要计时用 Kotlin `TimeSource`。
- 当前 `nativeui/src/commonMain/.../components` 已有 59 个组件/底座文件；剩余 `desktopMain` 组件主要集中在弹层/选择器、图片/上传/二维码/水印、日期时间、数据表、外链与系统能力。后续优先做统一平台底座：Popup/Overlay、外部 URI、文件选择、图片加载、系统通知、日期时间格式化和资源模块 common API。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
  Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 外部 URI 平台底座记录

- 新增 `NativeExternalUriHandler`、`NativeExternalUriRuntime` 与 `LocalNativeExternalUriHandler`。common 组件需要打开外部地址时读取 composition local，不再直接依赖 desktop 的 `NativeDesktopLinks`。
- Desktop actual 的默认 handler 继续复用 `NativeDesktopLinks.openExternalLink()`，并放到 `Dispatchers.IO` 执行，避免阻塞 Compose UI 线程。Web/Wasm actual 使用 `js("window.open(..., '_blank', 'noopener,noreferrer')")`。该 interop 需要文件级 `@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)`。
- Android actual 默认 handler 返回 `false`，因为组件库 common/default 层不能凭空拿到 Android `Context`。Android 宿主或后续 `androidDemo` 应通过 `CompositionLocalProvider(LocalNativeExternalUriHandler provides NativeAndroidExternalUriHandler(context))` 提供 Context 版 handler。
- `NativeBreadcrumb` 已迁到 `commonMain`，`href` 点击顺序保持 `onClick -> to/LocalNativeRouter -> href/LocalNativeExternalUriHandler`；`to` 仍优先用于 Compose 应用内路由，`href` 只作为外链兼容入口。
- `docs/AI_USAGE_GUIDE.md` 已同步外链规则：下游 AI 不应继续默认调用 `NativeDesktopLinks`，除非明确写的是 desktop 宿主工具代码。
- 当前 `nativeui/src/commonMain/.../components` 已有 60 个组件/底座文件。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop :desktopDemo:desktopTest --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :nativeui:desktopTest --console plain --no-configuration-cache --max-workers=1`

## 2026-07-07 v3 布局、按钮与 Tooltip 公共底座迁移记录

- `NativeLayout`、`NativeSplit` 已迁到 `commonMain`。迁移前对照 Naive UI 本地 `src/layout` 与 `src/split`，本轮不改 API/语义，只处理跨平台 source set；两者原来只被 AWT resize cursor 卡住，已统一改用 `NativePointerIcons.HorizontalResize` / `VerticalResize`。
- `NativeButton` 已迁到 `commonMain`。Button 内部的 hover tag 依赖 `NativeTooltip`，因此没有做“无 Tooltip”的缩水版本，而是继续把 Tooltip 相关底座公共化，保持 Naive Button / ButtonGroup 的桌面视觉和 API 语义。
- `NativePopupLayer` 与 `NativeTooltip` 已迁到 `commonMain`，并确认 Compose `androidx.compose.ui.window.Popup` / `PopupPositionProvider` 在当前 Desktop 与 Wasm 目标下可编译。后续 `Select`、`Dropdown`、`Popover`、`Popconfirm`、`Popselect`、`DatePicker`、`TimePicker`、`ColorPicker` 等弹层组件迁移时应优先复用这套公共 Popup/Follower 底座，不要重新引入 desktop-only 弹层。
- `NativeButton` 迁移时顺手清理了本文件内的无效 safe-call / `!!` 警告；其余 common 组件里的 Kotlin 警告属于既有噪音，本轮未扩大清理范围。
- `NativeTransfer`、`NativePagination`、`NativeInternalSelectMenu` 与 `NativeSelect` 已迁到 `commonMain`。`Pagination` 的 size picker 依赖 `NativeTypedSelect`，因此迁移 Pagination 时同步推进 Select 公共化。`NativeSelect` 原本使用 `System.nanoTime()` 做 dismiss guard，已改为 `TimeSource.Monotonic`，后续 common 计时继续遵循这个规则。
- 当前 `nativeui/src/commonMain/.../components` 已有 71 个组件/底座文件，`desktopMain` 同目录剩余 40 个文件。剩余重点仍是弹层/级联选择器、图片/上传/二维码/水印、日期时间、DataTable、系统通知等平台能力密集组件。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 弹层选择器 common 迁移补充记录

- `NativePopover`、`NativePopconfirm`、`NativePopselect`、`NativeDropdown` 已迁到 `commonMain`，继续复用公共 `NativePopupLayer` / `NativeTooltip` / `NativeInternalSelectMenu`。这批迁移说明当前 Compose `Popup`、Follower 定位、箭头、面板阴影和 select menu 在 Desktop 与 Wasm 目标下可编译。
- `NativeDropdown` 原本用 `System.currentTimeMillis()` 做交互计时，迁到 common 后改为 `TimeSource.Monotonic`。后续迁移 common 组件继续避免 `System.currentTimeMillis()` / `System.nanoTime()`。
- `NativePopover` 的 Skia 阴影绘制不能在 common/Wasm 里使用 JVM 风格 `Paint().use {}`；Wasm 编译会把 `use` 解析到不适用的 AutoCloseable 扩展。跨端写法改为显式创建 `Paint` 并在 `finally` 中 `close()`，视觉保持不变。后续如果迁移 `BackTop`、`Modal`、`Drawer` 中类似 Skia 阴影代码，也要按这条规则处理。
- 当前 `nativeui/src/commonMain/.../components` 已有 75 个组件/底座文件，`desktopMain` 同目录剩余 36 个文件。剩余 desktop-only 组件集中在 Affix/Anchor、复杂选择器、图片/上传/二维码/水印、日期时间、DataTable、Modal/Dialog/Drawer/Message/Notification 和系统通知等平台能力密集区域。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 AutoComplete / Ellipsis common 迁移记录

- 对照 Naive UI 本地 `src/auto-complete/src/AutoComplete.tsx` 与 `src/auto-complete/demos/zhCN/index.demo-entry.md`：AutoComplete 语义是 `NInput` + `NInternalSelectMenu` + Follower 弹层，当前 Compose 侧已具备 common `NativeTextField`、`NativePopupLayer`、`NativeFollowerPositionProvider` 和 select menu 底座，因此可直接迁到 `commonMain`，本轮不改公共 API。
- 对照 Naive UI 本地 `src/ellipsis/src/Ellipsis.tsx`：Ellipsis 的 tooltip 和 click 展开继续复用 `NativeTooltip`；迁到 common 后将桌面 `PointerIcon.Hand` 改为项目统一的 `nativeClickablePointerIcon(true)`，由各平台 actual 决定指针表现。
- 本轮扫描后暂缓迁移的录入组件原因：`NativeInputNumber` / `NativeNumberAnimation` 依赖 JVM `java.math` / `java.text`，需要 common 数值格式化方案；`NativeDynamicTags` 依赖 AWT 全局点击监听，需要改成 Compose pointer / popup 范围内的跨端关闭策略；`NativeDynamicInput` 使用 JVM identity set，可后续用 common 状态模型替代。
- 当前 `nativeui/src/commonMain/.../components` 已有 77 个组件/底座文件，`desktopMain` 同目录剩余 34 个文件。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 Cascader / TreeSelect common 迁移记录

- 对照 Naive UI 本地 `src/cascader/src/Cascader.tsx`、`src/tree-select/src/TreeSelect.tsx` 及对应 zhCN demo entry：两者都是 selection trigger + follower popup + cascader/tree menu 的组合，当前 Compose 侧的 `NativePopupLayer`、`NativeFollowerPositionProvider`、`NativeTree`、`NativeTag`、`NativeCheckbox`、`NativeScrollbar` 已经位于 common，因此本轮可整体迁到 `commonMain`。
- `NativeCascader` 与 `NativeTreeSelect` 原本使用 `System.nanoTime()` 做 180ms dismiss guard；迁到 common 后统一改为 `TimeSource.Monotonic` + 毫秒差值，保持和 `NativeSelect` 相同的跨端计时策略。直接 `PointerIcon.Hand` 也替换为 `nativeClickablePointerIcon(true)`。
- 本轮未改 Cascader / TreeSelect 的公共 API、选中策略、懒加载、过滤、tag 展示或 demo 文档；只是 source set 迁移和跨端底座替换。
- 当前 `nativeui/src/commonMain/.../components` 已有 79 个组件/底座文件，`desktopMain` 同目录剩余 32 个文件。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 BackTop common 迁移记录

- 对照 Naive UI 本地 `src/back-top/src/BackTop.tsx` 与 zhCN demo entry：BackTop 的核心语义是监听滚动位置、超过 `visibility-height` 后显示，并点击滚回顶部。Compose 侧已经用显式 `ScrollState` / `LazyListState` 替代浏览器 `listen-to` / DOM scroll parent，因此可迁到 `commonMain`。
- `NativeBackTop` 迁移时将直接 `PointerIcon.Hand` 改为 `nativeClickablePointerIcon(true)`；Skia 阴影绘制继续保留，但和 `NativePopover` 一样不能在 common/Wasm 使用 `Paint().use {}`，已改成 `try/finally paint.close()`。
- 本轮未改 BackTop 公共 API、动画、阴影 token 或 demo 文档，只处理 source set 和跨端编译兼容。
- 当前 `nativeui/src/commonMain/.../components` 已有 80 个组件/底座文件，`desktopMain` 同目录剩余 31 个文件。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 DynamicInput common 迁移记录

- 对照 Naive UI 本地 `src/dynamic-input/src/DynamicInput.tsx` 与 zhCN demo entry：Naive 用 WeakMap 为对象值生成稳定渲染 key。Compose 旧实现用 JVM `IdentityHashMap` 保持对象身份语义，迁到 common 后改为 `NativeDynamicInputIdentityKeyStore`，内部用 `===` 做 referential identity 匹配，避免退化成普通 equality key。
- 本轮未改 DynamicInput 公共 API、preset、按钮行为、排序行为、Form 协作或 demo 文档；只替换 JVM identity map 并迁到 `commonMain`。
- 当前 `nativeui/src/commonMain/.../components` 已有 81 个组件/底座文件，`desktopMain` 同目录剩余 30 个文件。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 Menu common 迁移记录

- 对照 Naive UI 本地 `src/menu/src/Menu.tsx` 与 zhCN demo entry：Menu 的核心语义是 option tree、展开路径、选中路径、横向/纵向布局、分组与 children 渲染；当前 Compose 侧依赖的 `NativeEllipsis`、`NativeCollapseTransition`、`NativeDropdown`、`NativeScrollbar`、`NativeTooltip`、`NativePopupLayer` 均已 common 化，因此 `NativeMenu` 可迁到 `commonMain`。
- 本轮未改 Menu 的公共 API、controller、collapsed / inverted / accordion / horizontal 行为或 demo 文档；只做 source set 迁移并保持现有 Naive 对齐语义。后续继续保留 `NativeMenuController.showOption()` 展开目标路径的职责，不把 demo 侧滚动策略写进组件 controller。
- 当前 `nativeui/src/commonMain/.../components` 已有 82 个组件/底座文件，`desktopMain` 同目录剩余 29 个文件。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 Mention / FloatButton / Affix / Anchor common 迁移记录

- 对照 Naive UI 本地 `src/mention/src/Mention.tsx` 与 zhCN demo entry：Mention 语义是输入框、光标附近 follower 菜单、选项过滤、键盘选择、Form 协作和 focus/blur methods。Compose 侧已具备 common `NativeTextField`、`NativePopupLayer`、`NativeInternalSelectMenu`、`NativeScrollbar`、Form field state 和 resize pointer actual，因此本轮可迁到 `commonMain`。迁移时只移除 desktop-only 的无用 `PointerIcon` import，不改 API 或菜单逻辑。
- 对照 Naive UI 本地 `src/float-button/src/FloatButton.tsx` 与 `src/float-button/demos/zhCN/index.demo-entry.md`：FloatButton 语义是 fixed/absolute/relative 定位、group、description、menu hover/click 展开。Compose 侧 Popup 与自绘阴影已可在 Desktop/Wasm 编译；迁移时把直接 `PointerIcon.Hand` 改为 `nativeClickablePointerIcon(true)`，Android 将自然退回默认指针。
- 对照 Naive UI 本地 `src/affix/src/Affix.tsx`、`src/anchor/src/BaseAnchor.tsx`、`src/anchor/src/AnchorAdapter.tsx` 与 Anchor zhCN demo entry：Naive Anchor 本身是 BaseAnchor + Affix 组合。Compose 侧使用显式 `ScrollState`、`NativeAnchorTarget` 和 `LocalNativeLazyViewportBounds` 替代 DOM `listen-to` / hash / `document.getElementById`，因此 Affix 与 Anchor 需要成对迁到 `commonMain`。本轮只改注释里的 Desktop 表述，并清理 Anchor 中一个已由分支保证非空的 Elvis 警告，不改交互语义。
- 当前 `nativeui/src/commonMain/.../components` 已有 86 个组件/底座文件，`desktopMain` 同目录剩余 25 个文件。剩余集中在图片/上传/二维码/水印、日期时间、数字格式化、DataTable、Modal/Dialog/Drawer/Message/Notification、系统通知和资源/宿主能力。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 Message / Notification / DataTable common 迁移记录

- 对照 Naive UI 本地 `src/message/src/MessageProvider.tsx` 与 Message zhCN demo entry：Message 的核心语义是 provider API、placement 容器、duration、keepAliveOnHover、closable 与 reactive item。Compose 侧使用 `NativeMessageHostState` + `Popup` 替代 Teleport 容器，已无 JVM 依赖；迁移时只把关闭按钮直接 `PointerIcon.Hand` 改为 `nativeClickablePointerIcon(true)`。
- 对照 Naive UI 本地 `src/notification/src/NotificationProvider.tsx` 与 Notification zhCN demo entry：Notification 的核心语义是 provider API、placement、max、scrollable、duration、keepAliveOnHover 和 reactive options。Compose 旧实现用 `System.currentTimeMillis()` 计算 hover 暂停后的剩余时间；迁到 common 后改为 `TimeSource.Monotonic` + `TimeMark.elapsedNow()`，避免 common/Wasm 使用系统墙钟 API。关闭按钮同样改用 `nativeClickablePointerIcon(true)`。
- 对照 Naive UI 本地 `src/data-table/src/DataTable.tsx` 与 DataTable zhCN demo entry：DataTable 涉及筛选、排序、选择、展开、树形、分页、固定列、虚拟滚动和 CSV 字符串生成。Compose 侧依赖的 `NativePagination`、`NativeCheckbox`、`NativeRadio`、`NativeEllipsis`、`NativePopupLayer`、`NativeScrollbar` 等已 common 化，且当前 CSV API 返回字符串而不是浏览器下载，因此可迁到 `commonMain`。本轮只把注释里的 Compose Desktop 限定改为 Compose 通用表述，不改表格行为。
- `NativeDiscrete` 仍暂留 `desktopMain`，因为它还依赖尚未 common 的 `NativeDialog` 与 `NativeModal` host/API 类型；等 Dialog/Modal 迁移后再成组推进。
- 当前 `nativeui/src/commonMain/.../components` 已有 89 个组件/底座文件，`desktopMain` 同目录剩余 22 个文件。剩余重点是日期时间、图片/上传/水印/二维码、InputNumber/NumberAnimation、ColorPicker 原生色盘、Modal/Dialog/Drawer、Discrete、系统通知和资源/宿主能力。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 Modal / Dialog / Drawer / Discrete common 迁移记录

- 对照 Naive UI 本地 `src/modal/src/Modal.tsx`、`src/modal/src/BodyWrapper.tsx`、`src/dialog/src/Dialog.tsx`、`src/drawer/src/Drawer.tsx`、`src/drawer/src/DrawerBodyWrapper.tsx` 与 `src/discrete/src/discrete.ts`：这组组件语义仍是浮层宿主、遮罩、卡片/抽屉面板、拖拽/缩放、离散 API 组合；Compose 侧继续复用当前 `Popup`、自绘阴影和 host state，不重做视觉/API。
- `NativeModal` 迁到 `commonMain` 后，把点击原点的 64ms TTL 从 `System.currentTimeMillis()` 改为 `TimeSource.Monotonic` + `TimeMark.elapsedNow()`；后续 common 代码仍禁止直接使用 JVM/系统墙钟 API。
- `NativeModal` / `NativeDrawer` 的 Skia 阴影绘制不能使用 JVM 风格 `Paint().use {}`，已改为显式 `try/finally paint.close()`。这个规律和此前 Popover/BackTop 一致。
- `NativePointerIcons` 新增 `Move`，desktop actual 使用 AWT move cursor，Android/Wasm actual 返回默认指针。拖拽标题栏、未来拖拽类组件都应复用该底座，不再在 common 组件内直接导入 `java.awt.Cursor`。
- `NativeDialogMode.ComposeNative` / `ScreenCentered` 保留公开枚举与兼容入口，但在 common targets 中使用居中 `Popup` 渲染，不再依赖 Desktop-only `DialogWindow`。这是 Compose 多平台边界：组件库 common 层不承诺创建平台原生窗口；需要真正平台窗口时应由 desktop 宿主封装。
- `NativeDiscrete` 已随 `NativeDialog` / `NativeModal` 迁到 `commonMain`，因为其 host 只组合 Message、Notification、LoadingBar、Dialog、Modal 的 common host state。
- 当前 `nativeui/src/commonMain/.../components` 已有 93 个组件/底座文件，`desktopMain` 同目录剩余 18 个文件。剩余集中在日期时间、图片/上传/水印/二维码、InputNumber/NumberAnimation、ColorPicker 原生色盘、系统通知和资源/宿主能力。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1`
  - `bash ./gradlew :nativeui:desktopTest --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 DynamicTags / NumberAnimation common 迁移记录

- 对照 Naive UI 本地 `src/dynamic-tags/src/DynamicTags.tsx` 与 zhCN demo entry：DynamicTags 的核心语义是 Tag 列表、trigger 打开输入框、Enter/blur 提交、Form input/change 协作、`input` / `trigger` slots。Compose 旧实现用 AWT 全局鼠标监听补强“点组件外提交”；迁到 common 后移除 AWT/Swing 监听，默认输入框继续依赖 `onBlur` 提交，root 内点击仍会清理焦点。后续如要在 Web/Android 上完全复刻外部点击提交，应设计通用 focus/outside-click 底座，不要把桌面全局事件 API 带回 common。
- 对照 Naive UI 本地 `src/number-animation/src/NumberAnimation.tsx` 与 zhCN demo entry：NumberAnimation 的核心语义是 `from/to` tween、`precision`、`showSeparator`、`locale` 和 `play()` method。组件本体迁到 `commonMain`，动画仍使用 `withFrameNanos`。
- NumberAnimation 格式化新增 `nativeFormatNumberAnimationValue` expect/actual：desktop actual 保留原 JVM `BigDecimal` + `NumberFormat` 精确实现；Android/Wasm actual 先复用 common fallback，覆盖常见小数点和千分位分隔符。fallback 对极端大数会回退 `Double.toString()`，这是当前非 Desktop target 的已知近似点。
- 当前 `nativeui/src/commonMain/.../components` 已有 96 个 `Native*.kt` 文件；`desktopMain` 同目录剩余 17 个 `Native*.kt`，其中 `NativeGraphemeCounter.desktop.kt`、`NativeGridScreenWidth.desktop.kt`、`NativePointerIcons.desktop.kt` 和 `NativeNumberAnimationFormat.desktop.kt` 是平台 actual/格式化文件，真正还在 desktop 的组件实现集中在 13 个：Avatar、Calendar、ColorPicker、DatePicker、Heatmap、Image、InputNumber、QRCode、SystemNotification、Time、TimePicker、Upload、Watermark。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:wasmJsMainClasses :desktopDemo:compileKotlinDesktop :nativeui:desktopTest --console plain --no-configuration-cache --max-workers=1`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 Time / Watermark / InputNumber common 迁移记录

- 对照 Naive UI 本地 `src/time/src/Time.ts` 与 Time zhCN demo entry：Time 的核心语义是 `time` / `to` 默认 `Date.now()`、`type`、`unix`、`format`、`time-zone` 和 `text` 兼容。Compose 侧没有 DOM `<time>`，`text` 继续作为兼容 no-op。
- `NativeTime` 已迁到 `commonMain`。格式化入口拆成 `nativeFormatInstant` expect/actual：desktop actual 使用 `java.time.DateTimeFormatter` 保留本地时区和 locale；Android/Wasm actual 先使用 UTC fallback，只覆盖常见 `yyyy/MM/dd/MMM/HH/mm/ss` 模式，`timeZone` 在非 Desktop target 暂不等价。
- `nativeCurrentTimeMillis()` 也拆成 expect/actual。Desktop/Android 使用 `System.currentTimeMillis()`；Wasm actual 暂时返回 `0L`，避免 Kotlin/Wasm 在当前组合下编译 `kotlin.time.Clock.System` 或 JS time interop 时卡住。后续 `webDemo` 若需要默认当前时间，应设计浏览器时间源或宿主注入，不要把不稳定 JS interop 直接塞回 common。
- 对照 Naive UI 本地 `src/watermark/src/Watermark.tsx` 与 Watermark zhCN demo entry：Watermark 的核心语义是 Canvas tile、文本/图片二选一、debug、cross、fullscreen、selectable、font/textAlign、globalRotate。Compose 侧继续用同窗口 overlay host 替代浏览器 fullscreen div / pointer-events。
- `NativeWatermark` 已迁到 `commonMain`，文本水印、全屏 overlay、旋转、debug 与 selectable 逻辑全平台编译通过。图片字节读取拆成 `nativeWatermarkReadBytes` expect/actual：desktop actual 保留 http/https、file URI 和本地文件路径读取；Android/Wasm actual 当前返回 `null`，即图片水印不会默认加载。后续应接统一图片/资源加载底座后再补齐 Android/Web 图片水印。
- 对照 Naive UI 本地 `src/input-number/src/InputNumber.tsx` 与 InputNumber zhCN demo entry：InputNumber 的核心语义是 `value`、`step`、`min/max`、`precision`、`parse/format`、`validator`、键盘上下键、按钮位置、Form 协作和 focus/blur methods。Compose 侧已有 `NativeTextField`、`NativeButton` 与 Form 底座在 common，因此组件本体可迁移。
- `NativeInputNumber` 已迁到 `commonMain`。数值格式化与 rounding 拆成 `nativeFormatInputNumberValue` / `nativeRoundInputNumberValue` expect/actual：desktop actual 保留 JVM `BigDecimal` 精度；Android/Wasm actual 使用 common fallback，覆盖普通小数、固定 precision 和科学计数法转普通字符串。极大数、高 precision 超过 12 位时仍是近似点，后续如引入 KMP decimal 库再统一收紧。
- 本轮确认 `/mnt/public` NTFS3 挂载下 Kotlin 编译任务可能长时间卡在 `AbstractKotlinCompile.cleanOutputsAndLocalState` / `FileUtils.deleteDirectoryContents`，表现为 `compileKotlinWasmJs` 无输出。验证跨端编译优先使用 `/tmp/nativeui-v3-work` ext4 临时副本，排除 `.git`、`.gradle`、`.kotlin` 和所有 `build` 目录；不要把这个清理卡顿误判成 Kotlin/Wasm 源码错误。
- 当前 `nativeui/src/commonMain/.../components` 已有 102 个 `Native*.kt` 文件；`desktopMain` 同目录剩余 17 个 `Native*.kt`，其中 `NativeGraphemeCounter.desktop.kt`、`NativeGridScreenWidth.desktop.kt`、`NativePointerIcons.desktop.kt`、`NativeNumberAnimationFormat.desktop.kt`、`NativeInputNumberFormat.desktop.kt`、`NativeTimeRuntime.desktop.kt`、`NativeWatermarkRuntime.desktop.kt` 是平台 actual/格式化文件，真正还在 desktop 的组件实现集中在 10 个：Avatar、Calendar、ColorPicker、DatePicker、Heatmap、Image、QRCode、SystemNotification、TimePicker、Upload。
- 本轮验证在 `/tmp/nativeui-v3-work` 通过：
  - `timeout 300s bash ./gradlew :nativeui:wasmJsMainClasses :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :nativeui:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 Calendar common 迁移记录

- 对照 Naive UI 本地 `src/calendar/src/Calendar.tsx` 与 Calendar zhCN demo entry：Calendar 的核心语义是受控/非受控 timestamp value、`dateArray(..., strip = true)` 月网格、`isDateDisabled`、`onPanelChange`、`onUpdateValue`、default/header slots。Compose 侧原 API 已是 `Long` timestamp 与 scope info，没有暴露 `java.time` 类型，因此适合迁到 `commonMain`。
- `NativeCalendar` 已迁到 `commonMain`。内部新增 `NativeCalendarRuntime`，用 `NativeCalendarDate` / `NativeCalendarMonth` 承接年月日、月份加减、星期计算、timestamp start-of-day 和标题/星期本地化；组件公共签名、token、网格绘制和 demo 文档都不变。
- Desktop actual 继续使用 `java.time` + 系统时区 + `Locale`，保留 v2 的本地日期语义。Android/Wasm actual 当前使用 UTC fallback 和内置中英文月份/星期名；这意味着非 Desktop target 的 Calendar 对本地时区、复杂 locale 名称和 Wasm 默认当前时间仍有偏差。特别是 Wasm 的 `nativeCurrentTimeMillis()` 仍暂返 `0L`，默认月份会落到 1970；后续应通过稳定的宿主时间源或 webDemo 注入方案统一修正。
- Calendar 原 `desktopTest` 网格语义测试已迁到 `commonTest`，覆盖周一/周日开头、strip 到 4/5/6 行和当前日标记；`desktopTest` 会继续执行这些 common tests。
- 当前 `nativeui/src/commonMain/.../components` 有 105 个 `Native*.kt` 文件；`desktopMain` 同目录剩余 17 个 `Native*.kt`，其中真正还在 desktop 的组件实现集中在 8 个：Avatar、ColorPicker、DatePicker、Heatmap、Image、QRCode、TimePicker、Upload。
- 本轮验证在 `/tmp/nativeui-v3-work` 通过：
  - `timeout 300s bash ./gradlew :nativeui:wasmJsMainClasses :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :desktopDemo:compileKotlinDesktop :nativeui:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 TimePicker common 迁移记录

- 复核 Heatmap 时确认当前 API 暴露 `java.time.ZoneId` 和 tooltip scope 的 `LocalDate`，直接迁到 common 会产生公开 API 破坏；因此 Heatmap 暂不硬迁，后续应先设计 `NativeDate` / `NativeTimeZone` 这类跨端公开类型或 desktop 兼容 wrapper，再推进。
- 对照 Naive UI 本地 `src/time-picker/src/TimePicker.tsx` 与 TimePicker zhCN demo entry：TimePicker 对外核心是 timestamp `Long`、`formattedValue`、`format/valueFormat`、`timeZone: String?`、禁用时分秒、actions、12 小时制、Form 协作和 focus/blur methods，没有公开 JVM 类型，因此可优先迁到 `commonMain`。
- `NativeTimePicker` 已迁到 `commonMain`。`NativeDatePickerDisabledTime` 从 desktop DatePicker 文件抽到 common 的 `NativeDatePickerModels.kt`，DatePicker 和 TimePicker 继续共享该类型；TimePicker 原来的 `NativeTimePickerDisabledTime` typealias 保持不变。
- 新增 `NativeTimePickerRuntime` expect/actual。Desktop actual 继续使用 `java.time`、IANA `timeZone` 和 locale formatter，保留 v2 语义；Android/Wasm actual 使用 common fallback，支持常见 `HH:mm:ss`、`h:mm a`、`H~m~s` 格式和基础 timestamp 写回，但暂不等价支持 IANA 时区、完整 date-fns token 和复杂 locale。
- TimePicker 的直接 `PointerIcon.Hand` 已改为 `nativeClickablePointerIcon(...)`，遵循 v3 common 组件统一指针底座。
- 新增 `NativeTimePickerRuntimeTest` 到 `commonTest`，覆盖 fallback 的 24 小时/12 小时/自定义分隔符格式与保持当前日期写 timestamp 行为。
- 当前 `nativeui/src/commonMain/.../components` 有 108 个 `Native*.kt` 文件；`desktopMain` 同目录剩余 17 个 `Native*.kt`，其中真正还在 desktop 的组件实现集中在 7 个：Avatar、ColorPicker、DatePicker、Heatmap、Image、QRCode、Upload。
- 本轮验证在 `/tmp/nativeui-v3-work` 通过：
  - `timeout 300s bash ./gradlew :nativeui:wasmJsMainClasses :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :desktopDemo:compileKotlinDesktop :nativeui:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 QRCode common 迁移记录

- 对照 Naive UI 本地 `src/qr-code/src/QrCode.tsx`、`src/qr-code/src/qrcodegen.ts` 与 QR Code zhCN demo entry：Naive QRCode 使用 Project Nayuki 的 QR 生成器，支持 `value ?? '-'` fallback、Canvas/SVG 两种绘制策略、icon、size、color、error-correction、download 示例。
- `NativeQRCode` 已迁到 `commonMain`。组件 UI、矩阵绘制和 `NativeQRCodeErrorCorrectionLevel` / `NativeQRCodeType` 公共 API 保持不变；内部 `nativeQRCodeMatrix()` 不再返回 JVM/ZXing `BitMatrix`，改为 common `NativeQRCodeMatrix`。
- 新增 common byte-mode QR 编码器，参考 Naive 同源的 Nayuki MIT 实现，生成真实可扫描矩阵并自动选择 mask。该实现优先覆盖通用 UTF-8 文本，不做 Naive/Nayuki 的 numeric/alphanumeric/kanji 分段压缩；极限容量会比最优分段略低，但 URL、中文和普通业务文本可跨 Desktop/Android/Wasm 使用。
- 桌面专属导出保留在 `NativeQRCode.desktop.kt`：`nativeQRCodeToPngBytes()` 与 `nativeQRCodeToBufferedImage()` 签名不变，并消费新的 common 矩阵。`NativeQRCodeTest` 仍用 ZXing 解码导出的 PNG，验证二维码真实可扫；ZXing 不再用于组件生成。
- QR icon 渲染拆成 `NativeQRCodeIconImage` expect/actual。Desktop 与 Android actual 继续复用 `NativeImageRasterized`，Web/Wasm actual 暂不渲染 `iconSrc`，等待统一图片/资源加载底座接入后补齐；组件本体仍会显示可扫二维码。
- demo QRCode API/i18n 已把生成器说明从 ZXing 改为 cross-platform byte-mode encoder；`docs/AI_USAGE_GUIDE.md` 已说明 PNG/BufferedImage 导出是 Desktop-only helper，Android/Web 下载/分享需宿主平台桥。
- 当前 `nativeui/src/commonMain/.../components` 有 109 个 `Native*.kt` 文件；`desktopMain` 同目录剩余 17 个 `Native*.kt`，其中真正还在 desktop 的组件实现集中在 6 个：Avatar、ColorPicker、DatePicker、Heatmap、Image、Upload。`NativeQRCode.desktop.kt` 现在是桌面导出和 icon actual，不再是组件主体。
- 本轮验证在 `/tmp/nativeui-v3-work` 通过：
  - `timeout 300s bash ./gradlew :nativeui:wasmJsMainClasses :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :desktopDemo:compileKotlinDesktop :nativeui:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。

## 2026-07-07 v3 Image 平台底座收口记录

- 对照 Naive UI 本地 `src/image/src/Image.tsx`、`src/image/src/ImagePreview.tsx`、`src/image/src/ImageGroup.tsx` 与 Image zhCN demo entry：Image 的核心语义是基础图片、fallback、lazy、group preview、受控/非受控 preview、toolbar 和 showPreview method。Compose 侧 v3 需要先保证基础图片 API 进入 common，再按平台提供预览/下载 actual。
- `NativeImage` 组件主体已迁到 `commonMain`。common 文件只保留基础显示、lazy viewport、ImageGroup 注册、controller 与 `NativeImagePreview` expect 调用；桌面完整预览 overlay、toolbar、拖拽、缩放、旋转、下载等重交互留在 `NativeImagePreview.desktop.kt`。这次清掉 common 中机械抽取遗留的动画/拖拽/toolbar imports 后，Wasm 编译从 420s 超时恢复到约 37s。
- `NativeImagePreview` 现在按平台 actual：Desktop 保留 Naive 风格完整预览；Android/Wasm 当前提供轻量 actual，打开时会回调 `onClose` 与 `onUpdateShow(false)`，避免受控或组件内部 show 状态卡住。后续 Android/Web 要补真实平台预览时，应替换 actual，不要把 Desktop 预览实现塞回 common。
- 图片加载拆成 `nativeImageLoadBitmap` expect/actual：Desktop 支持 HTTP/HTTPS、`file:` URI、本地路径和 SVG 栅格化；Android 当前支持 HTTP/HTTPS、`file:` URI、本地路径的 BitmapFactory 解码，暂不支持 SVG 和下载；Wasm 当前返回 `null`，等待浏览器 fetch/decode/download bridge。`nativeImageDownload` 当前只有 Desktop 实现。
- QRCode 的 `iconSrc` 已通过 `NativeImageRasterized` 在 Desktop 与 Android 可用；Wasm 仍因图片加载桥未接入而不显示中心 icon，但二维码矩阵本体可扫描。
- 当前 `nativeui/src/commonMain/.../components` 有 110 个 `Native*.kt` 文件；`desktopMain` 同目录剩余 18 个 `Native*.kt`，其中 `NativeImage.desktop.kt` / `NativeImagePreview.desktop.kt` 已是平台 actual/桌面预览，不再是组件主体。真正还在 desktop 的组件实现集中在 5 个：Avatar、ColorPicker、DatePicker、Heatmap、Upload。
- 本轮验证在 `/tmp/nativeui-v3-work` 通过：
  - `timeout 180s bash ./gradlew :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。后续继续处理 DatePicker/ColorPicker/Upload/Heatmap。

## 2026-07-07 v3 Avatar common 迁移记录

- 对照 Naive UI 本地 `src/avatar/src/Avatar.tsx`、`src/avatar/src/context.ts` 与 Avatar zhCN demo entry：Avatar 的核心语义是 size、shape、color、image fallback/lazy、text autoscale、group overlap、max/rest、expand-on-hover 以及 Tag/AvatarGroup 注入。Compose 侧已有的实现只依赖 Compose common、主题 token、`NativeImageRasterized` 与局部 context，因此可直接迁到 `commonMain`。
- `NativeAvatar.kt` 已从 `desktopMain` 移到 `commonMain`，公共 API 与 demo 不变。文本头像、slot/icon 头像、AvatarGroup 布局和 Tag round 注入全平台编译通过；图片头像跟随 `NativeImage` 平台能力：Desktop/Android 可加载基础位图，Wasm 当前需要 fallback/text 内容，等待浏览器图片 loader。
- Avatar 内部继续用 `TextMeasurer` 按 Naive 的 `radix = 0.9` 思路缩放文本；本轮没有改视觉算法。Wasm 冷编译在 300s 窗口内曾超时，但同一 `/tmp/nativeui-v3-work` 中单独增量 `:nativeui:wasmJsMainClasses` 35s 通过，因此记录为全量冷编译耗时波动，不作为源码错误。
- 当前 `nativeui/src/commonMain/.../components` 有 111 个 `Native*.kt` 文件；`desktopMain` 同目录剩余 17 个 `Native*.kt`，其中真正还在 desktop 的组件主体集中在 4 个：ColorPicker、DatePicker、Heatmap、Upload。其余为 runtime/actual/export 文件。
- 本轮验证在 `/tmp/nativeui-v3-work` 通过：
  - `timeout 180s bash ./gradlew :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。下一步建议优先处理 DatePicker/ColorPicker 的平台 runtime，Upload 需要文件选择桥，Heatmap 需要先设计跨平台日期公开类型。

## 2026-07-07 v3 DatePicker common 迁移记录

- 对照 Naive UI 本地 `src/date-picker/src/DatePicker.tsx`、`src/date-picker/src/utils.ts` 与 DatePicker zhCN demo entry：DatePicker 的核心对外值是 timestamp、formatted-value、范围数组、面板交互、date-fns 格式、禁用日期/时间、actions/shortcuts 和 Form 协作；Compose 公开 API 原本主要是 `Long` / `Pair<Long, Long>` / formatted string，没有必须公开 JVM 日期类型，因此可以迁到 `commonMain`。
- `NativeDatePicker` 主体已迁到 `commonMain`。新增 `NativeDatePickerRuntime` expect/actual，把 timestamp ↔ 年月日时分秒、格式化/解析、星期/月份/季度 label 和 Desktop JVM 日期对象兼容入口隔离到平台层。组件内部用私有 common 日期模型模拟原先 `YearMonth` / `LocalDate` / `LocalDateTime` 的最小能力，避免把 `java.time` 带回 common。
- Desktop actual 继续使用 `java.time`、系统时区和 `Locale`，保留 v2 行为，并额外通过 `nativeDatePickerCoercePlatformTimestamp` 兼容外部传入的 JVM `LocalDate` / `LocalDateTime`。Android/Wasm actual 当前使用 UTC fallback，覆盖常见 `yyyy-MM-dd`、`yyyy-MM-dd HH:mm:ss`、`yyyy-MM`、`yyyy`、`yyyy-'Q'Q`、`yyyy-'W'ww` 和基础面板 label；复杂 date-fns token、完整 locale 与本地时区语义暂不承诺等价。
- `docs/AI_USAGE_GUIDE.md` 已补充 DatePicker 的跨平台值类型建议：下游 AI 在 Android/Web common code 中应使用 timestamp/Pair/List/formatted string，不应构造或依赖 JVM `java.time` 类型。
- 当前 `nativeui/src/commonMain/.../components` 有 113 个 `Native*.kt` 文件；`desktopMain` 同目录剩余 17 个 `Native*.kt`，其中真正还在 desktop 的组件主体集中在 3 个：ColorPicker、Heatmap、Upload。其余为 runtime/actual/export 文件。
- 本轮验证在 `/tmp/nativeui-v3-work` 通过：
  - `timeout 300s bash ./gradlew :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。下一步优先看 ColorPicker；Upload 需要文件选择/上传宿主桥，Heatmap 需要先设计公开跨平台日期类型或兼容 wrapper。

## 2026-07-07 v3 ColorPicker common 迁移记录

- 对照 Naive UI 本地 `src/color-picker/src/ColorPicker.tsx` 与 ColorPicker zhCN demo entry：ColorPicker 的核心语义是 trigger + follower panel、RGB/HEX/HSL/HSV 模式、alpha、preview、swatches、actions、internal undo/redo、Form 协作与 trigger/label/action slots。Compose 侧已有 `NativePopupLayer`、`NativeTextField`、`NativeButton`、Form 和 pointer 底座在 common，因此组件主体可迁到 `commonMain`。
- `NativeColorPicker` 已迁到 `commonMain`。原 desktop-only 的 CSS 命名色解析和原生取色器拆成 `NativeColorPickerRuntime` expect/actual：Desktop actual 继续用 `StyleSheet.stringToColor()` 和 `JColorChooser.showDialog()`；Android/Wasm actual 使用 common 常见 CSS 命名色 fallback，原生取色器当前返回 `null`，不伪造系统弹窗。
- 这意味着 Android/Web 上 ColorPicker 面板、输入、色板、alpha、undo/redo 和格式转换可编译可用，但 preview/native demo 的“打开系统取色器”需要宿主桥后续补齐；下游 common code 不应依赖 Desktop Swing chooser。
- `docs/AI_USAGE_GUIDE.md` 已同步 ColorPicker 平台说明。
- 当前 `nativeui/src/commonMain/.../components` 有 115 个 `Native*.kt` 文件；`desktopMain` 同目录剩余 17 个 `Native*.kt`，其中真正还在 desktop 的组件主体集中在 2 个：Heatmap、Upload。其余为 runtime/actual/export 文件。
- 本轮验证在 `/tmp/nativeui-v3-work` 通过：
  - `timeout 300s bash ./gradlew :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。下一步如果继续迁 Upload，需要先设计文件选择/文件字节/拖放的平台桥；Heatmap 则需要处理公开 `java.time` API 的兼容问题。

## 2026-07-07 v3 Upload common 迁移记录

- 对照 Naive UI 本地 `src/upload/src/Upload.tsx`、`src/upload/src/interface.ts` 与 Upload zhCN demo entry：Naive Upload 在 Web 侧围绕浏览器 `File`、`input[type=file]`、XHR 和拖放事件；Compose v3 不能把这些能力直接等同为 JVM `java.io.File`，必须拆成 common UI/状态机和平台文件句柄。
- `NativeUpload` 主体已迁到 `commonMain`。新增 `NativeUploadPlatformFile` expect class 与 `NativeUploadRuntime` expect/actual，把文件选择、目录展开、拖放文件读取、文件元数据、缩略图源、保存为、打开文件和打开所在目录隔离到平台层。
- Desktop actual 将 `NativeUploadPlatformFile` typealias 到 `java.io.File`，保留原 AWT `FileDialog`、Swing 目录选择、`Desktop.open()`、`browseFileDirectory()`、`Files.copy()`、`Files.probeContentType()` 等行为；因此 `desktopDemo` 中既有 `file.file?.absolutePath`、`exists()` 等桌面示例仍可编译。
- Android/Wasm actual 当前提供轻量 `NativeUploadPlatformFile(name, size, lastModified, type, fullPath, localPath, previewSource)`。Android 后续已补异步系统选择桥；Wasm 后续已补浏览器 input 选择桥。拖放返回空列表，保存/打开为 no-op。Web 真实上传字节、下载/打开仍由宿主通过 `customRequest`、`onDownloadRequest` 和平台文件句柄处理，不在组件库 common 层伪造。
- `NativeUploadFileInfo.file`、`NativeUploadRejectedFile.file`、`NativeUploadFileDialog` 和 `NativeUploadDownloadRequest.chooseSaveFile/saveLocalFileAs` 的类型均切到 `NativeUploadPlatformFile`；Desktop 上因 actual typealias 保持源码兼容，common/Android/Web 代码不应继续引用 `java.io.File`。
- `docs/AI_USAGE_GUIDE.md` 已同步 Upload 平台文件模型与 Android/Web 宿主注入规则。
- 当前 `nativeui/src/commonMain/.../components` 有 117 个 `Native*.kt` 文件；`desktopMain` 同目录剩余 17 个 `Native*.kt`，其中真正还在 desktop 的组件主体只剩 `NativeHeatmap.kt`。其余为 runtime/actual/export 文件。
- 本轮验证在 `/tmp/nativeui-v3-work` 通过：
  - `timeout 300s bash ./gradlew :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。下一步若继续收口 Heatmap，建议用 `NativeHeatmapDate` / `NativeHeatmapZoneId` expect/typealias 方式保留 desktop `LocalDate` / `ZoneId` 兼容，同时给 Android/Wasm UTC fallback。

## 2026-07-07 v3 Heatmap common 迁移记录

- 对照 Naive UI 本地 `src/heatmap/src/Heatmap.tsx` 与 Heatmap zhCN demo entry：Heatmap 的核心语义是 timestamp 数据、补齐日历格、周/月标签、颜色分段、loading 矩阵、tooltip 和 footer/indicator slots。Compose 侧 UI 本体只依赖 Canvas/布局/Tooltip/主题 token，因此可迁到 `commonMain`。
- `NativeHeatmap` 主体已迁到 `commonMain`。新增 `NativeHeatmapDate` / `NativeHeatmapZoneId` expect 类型与 `nativeHeatmapZoneId(id)` 工厂，避免 common API 直接暴露 JVM `LocalDate` / `ZoneId`。Desktop actual 保留 `NativeHeatmapDate = java.time.LocalDate`，`NativeHeatmapZoneId` 包装 `java.time.ZoneId`，并额外提供 desktop 便捷重载 `nativeHeatmapZoneId(zoneId: ZoneId)`。
- Android/Wasm actual 使用轻量日期模型和 UTC fallback；月份/星期 label 用内置中英文 fallback。非 Desktop target 暂不承诺完整 IANA 时区、本地 locale 与 DST 语义等价，tooltip scope 的 `date` 应作为 `NativeHeatmapDate` 处理，不要在 common code 中导入 JVM 日期类型。
- `docs/AI_USAGE_GUIDE.md`、Heatmap demo API/i18n 与 `NativeHeatmapTest` 已同步到跨平台日期/时区类型。测试中需要构造精确 timestamp 时，桌面测试可以继续使用 `java.time`，组件入参通过 `nativeHeatmapZoneId(...)` 转成跨平台类型。
- 当前 `nativeui/src/commonMain/.../components` 有 119 个 `Native*.kt` 文件；`desktopMain` 同目录只剩平台 actual/runtime/export 文件，组件主体已全部迁入 common。
- 本轮验证在 `/tmp/nativeui-v3-work` 通过：
  - `node -e "JSON.parse(require('fs').readFileSync('desktopDemo/src/desktopMain/resources/demo/i18n/zh-CN.json','utf8')); JSON.parse(require('fs').readFileSync('desktopDemo/src/desktopMain/resources/demo/i18n/en-US.json','utf8')); console.log('demo i18n json ok')"`
  - `timeout 420s bash ./gradlew :nativeui:compileKotlinDesktop :desktopDemo:compileKotlinDesktop :nativeui:desktopTest :desktopDemo:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Android 仍未验证：当前机器没有 `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `local.properties sdk.dir`。源码结构已具备 androidMain actual，但还需要接入 Android SDK 后跑 Android 编译与真机/模拟器交互验证。

## 2026-07-07 v3 Android/Web 验证收口记录

- 当前项目已迁到非 NTFS 工作区，Gradle 验证可直接在仓库根目录运行，不再需要同步到 `/tmp/nativeui-v3-work` 规避 NTFS 清理卡顿；旧记录保留为历史问题背景。
- `nativeui` common 组件不应直接导入 `androidx.compose.ui.input.pointer.onPointerEvent`。v3 新增 `core.nativeOnPointerEvent` expect/actual：Desktop/Wasm actual 代理 Compose `onPointerEvent`，Android actual 通过 `pointerInput + awaitPointerEventScope` 过滤 `PointerEventType`，组件侧统一调用该扩展。
- BackTop、Drawer、Modal、Popover 的阴影绘制拆成 `NativePlatformShadows` expect/actual。Desktop actual 保留 Skia 多层阴影，继续服务桌面 Naive 视觉基线；Android/Wasm actual 暂用 Compose `shadow` elevation 降级，后续若要完全对齐需要逐平台补更精细阴影绘制，不要把 `org.jetbrains.skia` API 放回 common。
- Watermark 图片/SVG 解码改为 `nativeWatermarkLoadBitmap` expect/actual。Desktop actual 保留 http/https、file URI、本地路径和 SVG 栅格化；Android/Wasm actual 当前返回 `null`。文本水印全平台可用，图片水印需要后续宿主图片/资源加载桥。
- Android SDK 已通过本机 `local.properties` 的 `sdk.dir=<android-sdk>` 验证，当前 Android 编译与打包链路已通过：
  - `timeout 420s bash ./gradlew :androidDemo:compileDebugKotlin --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- 同轮桌面和 Web/Wasm 验证通过：
  - `timeout 420s bash ./gradlew :nativeui:compileKotlinDesktop :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-07 v3 nativeXIcons / nativeTwemoji KMP 拆分记录

- `nativeXIcons` 与 `nativeTwemoji` 之前 Gradle 已声明 Desktop / Android / Wasm target，但公开 API 和 SVG painter 全在 `desktopMain`，Android/Web 消费者无法在 common code 中引用 `NativeXIcons`、`NativeXIcon`、`NativeTwemoji` 或 `NativeTwemojiImage`。
- 本轮把两个资源包的公共 ref、registry 查询 API、Composable 入口迁到 `commonMain`，把 manifest 读取、安装目录、SVG 字节读取和 Skia painter 拆到平台 actual。Desktop actual 保留原先 `NativeXIconsBootstrap.ensureInstalled()` / `NativeTwemojiBootstrap.ensureInstalled()` 后的完整 registry 和 SVG 渲染能力。
- 这一阶段 Android/Wasm actual 曾先做安全降级：公共 API 可编译，但内置 registry 返回空列表，`rememberNativeXIconPainter()` / `rememberNativeTwemojiPainter()` 返回 `null`。后续已经通过 generated manifest + stored zip bundle + 平台 SVG painter 收口；不要再按空 registry 旧结论设计文档或 demo。
- README、README-en、AI_USAGE_GUIDE、两个 Dokka module 页和 POM 元数据已同步为 Multiplatform 说明；当前 Android/Web 的资源包边界见后续“v3 资源包跨端渲染收口记录”。
- 本轮在当前非 NTFS 工作区验证通过：
  - `timeout 420s bash ./gradlew :nativeXIcons:compileKotlinDesktop :nativeXIcons:compileAndroidMain :nativeXIcons:wasmJsMainClasses :nativeTwemoji:compileKotlinDesktop :nativeTwemoji:compileAndroidMain :nativeTwemoji:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :nativeui:compileKotlinDesktop :desktopDemo:compileKotlinDesktop :androidDemo:assembleDebug :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeXIcons:assemble :nativeTwemoji:assemble --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :nativeXIcons:publishToMavenLocal :nativeTwemoji:publishToMavenLocal --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeui:desktopTest :desktopDemo:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-07 v3 资源包跨端渲染收口记录

- `nativeXIcons` 与 `nativeTwemoji` 现在会生成两类 common 资产：一份 Kotlin manifest 列表用于同步 registry 查询，和一份 STORED zip bundle 用于按需读取 SVG bytes。registry 在 Desktop / Android / Web/Wasm 都不再为空。
- bundle 通过 `compose.resources.customDirectory("commonMain", generatedComposeResourcesDir)` 进入 Compose resources；Android 额外把同一目录加入 `androidMain.resources`，让 AAR `classes.jar` 中包含 `files/xicons/xicons-bundle.zip` 与 `files/twemoji/twemoji-bundle.zip` 作为运行时 fallback。
- Android painter 通过 `LaunchedEffect` 异步加载 bundle，优先 `Res.readBytes("files/.../bundle.zip")`，失败后从 classloader 读取 AAR 内资源；SVG 使用 AndroidSVG 栅格化为 `BitmapPainter`。因此首次组合可能短暂返回 `null`，调用方需要允许占位状态。
- Web/Wasm painter 通过 `Res.readBytes("files/.../bundle.zip")` 异步加载 bundle，SVG 使用 Skiko `SVGDOM` 渲染。Web 分发目录需要带出对应 `composeResources/xyz.labmem.compose.native*.generated.resources/files/.../*-bundle.zip`。
- `generateXiconsManifestSource` / `generateTwemojiManifestSource` 生成的 common Kotlin 源必须通过 task provider 挂到 `commonMain.kotlin.srcDir(...)`，并让 Dokka / `*SourcesJar` 显式 `dependsOn` 对应生成任务。直接把裸目录 provider 传给 source set 会在 Gradle 9.4 发布时触发 implicit dependency 校验失败。
- stored zip reader 只支持未压缩 STORED entry；Gradle `Zip` 任务必须保留 `entryCompression = ZipEntryCompression.STORED`。不要把全量 SVG 展开成 common 源码常量，也不要把 JVM classloader、`java.nio.file`、Android Context 或浏览器 DOM API 放进 common。
- 本轮产物检查确认：`webDemo/build/dist/wasmJs/developmentExecutable` 已包含 xicons / twemoji bundle，`androidDemo-debug.apk` 已包含 `files/xicons/xicons-bundle.zip` 与 `files/twemoji/twemoji-bundle.zip`。
- 本轮在当前非 NTFS 工作区验证通过：
  - `timeout 900s bash ./gradlew :nativeXIcons:publishToMavenLocal :nativeTwemoji:publishToMavenLocal :nativeui:publishToMavenLocal :androidDemo:assembleDebug :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :nativeui:desktopTest :desktopDemo:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `git diff --check`

## 2026-07-07 v3 Android 图片/SVG 加载收口记录

- Android `NativeImage` 之前只用 `BitmapFactory.decodeByteArray()` 处理 HTTP/HTTPS、`file:` URI 和本地位图文件，遇到 SVG 会失败；`NativeWatermark` 的 Android 图片水印 actual 仍直接返回 `null`。
- 本轮为 `nativeui` 的 `androidMain` 增加 Android 专用 SVG 栅格化底座，依赖 `com.caverock:androidsvg:1.4`。`NativeAndroidImageDecoder` 统一处理 HTTP/HTTPS、`file:` URI、本地路径、普通 bitmap 解码和 SVG 栅格化，`NativeImage.android` 与 `NativeWatermarkRuntime.android` 共同复用它。
- Android 现在 `NativeImage`、Avatar 图片、QRCode `iconSrc` 与 Watermark 图片水印都可加载普通位图和 SVG。桌面行为不变；Web/Wasm 后续也已通过浏览器 fetch/decode 与 Skiko SVGDOM 补齐普通图片和 SVG 栅格化。不要把 Android/JVM 解码器放到 common。
- Android 网络图片仍要求宿主 app 声明 `android.permission.INTERNET`；`androidDemo` 已声明。图片下载后续已通过 `NativeAndroidImageBridge(context)` 补齐；图片分享仍属于后续宿主桥任务，不由 `NativeImage` common 层伪造。
- 本轮还把 `nativeui` POM 元数据从 Compose Desktop 改为 Compose Multiplatform，和 v3 发布方向一致。
- 本轮在当前非 NTFS 工作区验证通过：
  - `timeout 420s bash ./gradlew :nativeui:compileAndroidMain :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-07 v3 Web/Wasm 图片/SVG 加载收口记录

- `NativeImage.wasmJs` 不再是空实现：普通位图通过浏览器 `window.fetch()` 读取 Blob / ArrayBuffer，再用 Compose resources 的 `ByteArray.decodeToImageBitmap()` 解码。支持 HTTP/HTTPS、`data:`、同源绝对路径和相对路径；`file:` URI 与跨域无 CORS 仍返回 `null`。
- Web/Wasm SVG 现在复用 Skiko `SVGDOM` + `Surface.makeRasterN32Premul()` 栅格化，尺寸解析规则与 Desktop/Android 保持一致：显式 `rasterSize` 优先，其次解析 `width` / `height` / `viewBox`，兜底 256；Watermark 兜底 128。
- Wasm ArrayBuffer 转 ByteArray 复用 Compose resources 的线性内存拷贝思路。当前 Kotlin/Wasm 的 `Int8Array[index]` 不适合直接用作 ByteArray 构造，容易解析到错误的 `get`，后续不要改回普通下标读取。
- `nativeImageDownload()` 在 Web/Wasm 通过临时 object URL + 隐藏 `<a download>` 触发浏览器下载；这只是浏览器下载桥，不等价于 Desktop 的系统保存文件对话框。
- `NativeWatermarkRuntime.wasmJs` 复用同一图片加载器，因此文本水印全平台可用，Web/Wasm 图片水印支持普通位图与 SVG。
- `NativeQRCode.wasmJs` 已打开 `iconSrc` 渲染，内部复用 `NativeImageRasterized(error = {})`；图片或 SVG 加载失败时静默不显示中心图标，二维码主体保持可扫。
- README、README-en 与 `docs/AI_USAGE_GUIDE.md` 已同步 Web/Wasm 图片/SVG 支持和 host bridge 边界。
- 本轮在当前非 NTFS 工作区验证通过：
  - `timeout 420s bash ./gradlew :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-07 v3 Web/Wasm 系统通知桥记录

- `NativeSystemNotificationManager` 新增兼容 API：`permission()`、`requestPermission()` 和 `NativeSystemNotificationPermission`。既有 `notify(title, content, type)` 签名保持不变。
- Desktop actual 默认返回 `Granted`：Linux 优先 `notify-send`、macOS 优先 `osascript`，失败时回退 AWT `TrayIcon.displayMessage`，Windows 直接使用 AWT。Android actual 现在提供 `NativeAndroidSystemNotificationBridge(context, channelId, channelName, channelDescription, smallIconResId)`，宿主安装 bridge 后 `NativeSystemNotificationManager.notify(...)` 会通过 Android `NotificationManager` 发送系统通知；未安装 bridge 时仍返回 `Unsupported` / `false`。
- Android 13+ 需要宿主 manifest 声明 `android.permission.POST_NOTIFICATIONS`。`requestPermission()` 在 bridge 使用 Activity context 安装时会调用 `Activity.requestPermissions(...)`，但不会接管宿主 Activity 的最终权限回调，因此立即返回 `Default`；调用方后续应重新读 `permission()`。不要为了同步等待结果在组件库里强绑 ActivityResultRegistry。
- Web/Wasm actual 接浏览器 Notification API：`supportsSystemNotification` 只表示浏览器存在 Notification 能力，不代表用户已授权；`notify()` 只有在 permission 为 `granted` 时才创建 `new Notification(...)`，否则返回 `false`。`requestPermission()` 是 suspend API，必须由应用在用户手势中调用。
- Kotlin/Wasm 的 `Promise<T>.await()` 要求 `T : JsAny?`，浏览器 permission promise 需要声明为 `Promise<JsString>` 再转 Kotlin String；不要写成 `Promise<String>`。
- `androidDemo` 已在 `MainActivity` 安装 `NativeAndroidSystemNotificationBridge(this)`，并在 manifest 中声明 `POST_NOTIFICATIONS`；`demoShared` 的 Host integration 卡片现在可同时验证外链、通知权限和通知发送入口。
- 本轮在当前非 NTFS 工作区验证通过：
  - `timeout 420s bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:compileAndroidMain :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeui:compileAndroidMain :demoShared:compileAndroidMain :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-07 v3 当前工作区验证更新

- 用户确认当前项目目录不再位于 NTFS 盘；后续 Gradle 编译、测试、打包和本地发布都直接在仓库根目录执行，不再复制到 `/tmp`。历史 `/tmp/nativeui-v3-work` 记录只说明旧环境的规避方案。
- 本轮直接在当前工作区完成全平台编译与 demo 打包验证：
  - `timeout 900s bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:compileAndroidMain :nativeui:wasmJsMainClasses :desktopDemo:compileKotlinDesktop :androidDemo:assembleDebug :webDemo:wasmJsBrowserDevelopmentExecutableDistribution :nativeXIcons:compileKotlinDesktop :nativeXIcons:compileAndroidMain :nativeXIcons:wasmJsMainClasses :nativeTwemoji:compileKotlinDesktop :nativeTwemoji:compileAndroidMain :nativeTwemoji:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- 本轮直接在当前工作区完成测试与资源校验：
  - `node -e "JSON.parse(require('fs').readFileSync('desktopDemo/src/desktopMain/resources/demo/i18n/zh-CN.json','utf8')); JSON.parse(require('fs').readFileSync('desktopDemo/src/desktopMain/resources/demo/i18n/en-US.json','utf8')); JSON.parse(require('fs').readFileSync('nativeui/src/commonMain/composeResources/files/i18n/zh-CN.json','utf8')); JSON.parse(require('fs').readFileSync('nativeui/src/commonMain/composeResources/files/i18n/en-US.json','utf8')); console.log('i18n json ok')"`
  - `timeout 600s bash ./gradlew :nativeui:desktopTest :desktopDemo:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- 本轮直接在当前工作区完成三包本地发布验证：
  - `timeout 900s bash ./gradlew :nativeui:publishToMavenLocal :nativeXIcons:publishToMavenLocal :nativeTwemoji:publishToMavenLocal --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- `publishToMavenLocal` 期间 Dokka 仍可能输出 Android 官方 `package-list` 下载失败 warning；本轮任务未因此失败。Kotlin 仍有若干既有 unnecessary safe call / non-null assertion 与 expect/actual beta warning，未作为本轮阻塞项处理。

## 2026-07-07 v3 Android Upload 选择桥记录

- `NativeUpload` common 层的默认打开动作改为内部异步 `nativeUploadChooseFilesAsync(...)`，保留公开同步 `NativeUploadFileDialog` / `nativeUploadDefaultFileDialog()` 兼容入口。宿主显式传入 `fileDialog` 时仍优先使用宿主同步选择器；未传时由平台 actual 决定是否拉起系统 picker。
- Android actual 新增 `NativeAndroidUploadBridge(context)`。宿主在 Activity/Application 初始化后，`NativeUpload` 默认触发器会通过库内透明 `NativeUploadPickerActivity` 打开 `ACTION_OPEN_DOCUMENT` 或 `ACTION_OPEN_DOCUMENT_TREE`，并返回 `content://` backed `NativeUploadPlatformFile`。Android 目录选择只返回 tree Uri 本身，不像 Desktop 一样递归枚举文件。
- Android `NativeUploadPlatformFile` 末尾新增默认参数 `uri: String?`，stable key 与 preview source 优先使用该 Uri；文件名、大小和 MIME type 通过 `ContentResolver` / `OpenableColumns` 获取。Android 保存、打开、打开所在目录和拖放仍为 no-op。
- Android `NativeImage` 的 `NativeAndroidImageDecoder` 现在支持通过已安装的 Upload bridge 读取 `content://` Uri，因此 Upload 图片列表、图片卡片和头像/普通图片的 content Uri 预览可复用同一解码路径。没有安装 bridge 时 content Uri 仍无法读取。
- `androidDemo` 已在 `MainActivity` 同时安装 `NativeAndroidSystemNotificationBridge(this)` 与 `NativeAndroidUploadBridge(this)`；`nativeui/src/androidMain/AndroidManifest.xml` 声明了库内透明 picker Activity，AAR 消费者无需手动声明该 Activity。
- Web/Wasm Upload picker 已在后续记录中补齐；相关 DOM API 只放在 `wasmJsMain` actual，不要引入 common。
- 本轮直接在当前项目目录验证通过，不再复制到 `/tmp`：
  - `timeout 420s bash ./gradlew :nativeui:compileAndroidMain :demoShared:compileAndroidMain :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 300s bash ./gradlew :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :nativeui:publishToMavenLocal --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `git diff --check`
  - `unzip -p ~/.m2/repository/xyz/labmem/compose/nativeui-android/0.2.0/nativeui-android-0.2.0.aar AndroidManifest.xml | strings | rg -n "NativeUploadPickerActivity|nativeui.components|manifest|activity"`

## 2026-07-07 v3 Web/Wasm Upload 选择桥记录

- 对照 Naive Upload 的 Web 语义，Wasm actual 现在通过隐藏 `input[type=file]` 实现 `nativeUploadChooseFilesAsync(...)`，支持 `multiple`、`accept` 和浏览器 `webkitdirectory` 目录选择。`nativeUploadDefaultFileDialog()` 仍是同步兼容入口，在 Wasm 返回 `null`；组件默认 trigger 走异步 actual。
- Wasm `NativeUploadPlatformFile` 末尾新增 `browserFile: org.w3c.files.File?`，用于 Web 平台代码在 `customRequest` 中读取真实浏览器 `File`。公共 common 代码仍只能依赖 `name`、`size`、`lastModified`、`type`、`fullPath`、`previewSource` 等抽象元数据。
- Wasm 文件预览通过 `URL.createObjectURL(file)` 生成 page-scoped object URL，并用 WeakMap 保持同一个 `File` 的 URL 稳定；`NativeImage.wasmJs` 已能 fetch/decode blob URL，因此 Upload 图片列表和 image-card 预览可用。
- Wasm 目录选择使用 `file.webkitRelativePath` 作为 `fullPath`；这对齐浏览器 input 的实际能力，但不是所有浏览器都支持。拖放文件/目录、保存为、打开文件和打开所在目录仍为 no-op，后续若补拖放应放在 `wasmJsMain` actual，不能把 DOM DragEvent/FileSystemEntry API 放进 common。
- `demoShared` 的跨端 Host integration 卡片新增 `NativeUpload(defaultUpload = false)`，Android/Web demo 都可直接验证选择文件；能力卡中 Upload picker 分别标为 Android bridge / Browser input。
- 本轮在当前非 NTFS 工作区验证通过：
  - `timeout 420s bash ./gradlew :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeui:compileAndroidMain :demoShared:compileAndroidMain :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-07 v3 Web/Wasm ColorPicker 原生取色桥记录

- 对照 Naive UI `src/color-picker/src/ColorPreview.tsx`：`showPreview` 的预览块内部实际是浏览器 `input[type=color]`，变更事件会把 hex 值转换回当前 ColorPicker mode。Compose v3 common 层原先只有同步 `nativeColorPickerShowNativeChooser(...)`，不适合 Web/Wasm，因为浏览器取色器选择结果是异步回调。
- 本轮保留同步 expect 以维持 Desktop Swing `JColorChooser` 行为，同时新增内部 `nativeColorPickerShowNativeChooserAsync(...)`。`NativeColorPicker` 的预览取色入口改走异步 actual；Desktop actual 立即回调同步结果，Android actual 继续回调 `null`，Wasm actual 创建隐藏 `input[type=color]` 并在 `change` 时回传 `#rrggbb`。
- Web/Wasm 现在 `NativeColorPicker(showPreview = true)` 可调用浏览器原生取色器；返回值会按当前 `displayedMode` 与 `showAlpha` 组合继续格式化。浏览器原生取色器不提供 alpha，Compose 侧沿用当前 alpha 或在 `showAlpha = false` 时使用 `1f`，与 Desktop 取色器一致。
- Android 没有统一系统级颜色选择器标准，本轮不伪造弹窗；Android 仍使用 ColorPicker 自身面板、色板、输入和转换能力。后续如需 Android 原生取色桥，应以宿主 bridge 方式接入，不把 Activity/Fragment 结果 API 放进 common。
- `demoShared` 的 Controls 卡片新增 `NativeColorPicker(showPreview = true, showAlpha = false)`，供 Android/Web demo 直接验证跨端行为。README、README-en 与 `docs/AI_USAGE_GUIDE.md` 已同步 Web/Wasm ColorPicker 原生取色能力与 Android 降级边界。
- 本轮直接在当前非 NTFS 工作区验证通过：
  - `timeout 420s bash ./gradlew :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution :nativeui:compileAndroidMain :demoShared:compileAndroidMain :androidDemo:assembleDebug :nativeui:compileKotlinDesktop :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `node -e "JSON.parse(...)" && timeout 420s bash ./gradlew :desktopDemo:compileKotlinDesktop :desktopDemo:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `node -e` 产物检查确认 `webDemo/build/dist/wasmJs/developmentExecutable/webDemo.js` 包含 `input.type = 'color'`、`input.value = '#' + toHex(red)` 与 `input.oncancel`。
  - `timeout 420s bash ./gradlew :nativeui:compileKotlinDesktop :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :nativeui:publishToMavenLocal --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-07 v3 Android/Web ImagePreview 轻量预览收口记录

- 对照 Naive UI `src/image/src/ImagePreview.tsx`：Naive 预览层包含遮罩、toolbar、上一张/下一张、旋转、原始尺寸、缩放、下载、Esc/方向键、拖拽移动和从缩略图位置同步 transform-origin 的动画。Compose Desktop actual 继续保留完整预览实现，作为桌面视觉和交互基线。
- Android/Wasm actual 原先打开后基本只能关闭，属于跨端能力缺口。本轮新增 common 内部 `NativeImagePreviewBasic`，Android 与 Wasm actual 复用它：全屏 Popup 遮罩、点击遮罩关闭、图片居中适配、淡入缩放动画、toolbar、上一张/下一张、旋转、原始尺寸、缩放、下载和 `renderToolbar` 都可在非 Desktop target 编译使用。
- 轻量预览不承诺 Desktop 的拖拽移动、键盘快捷键、缩略图 origin 动画和精细边界吸附；这些依赖桌面/Web DOM 输入模型或更重的平台交互，后续如要补齐应继续放在平台 actual 中，不把 AWT、Android Context 或浏览器 DOM API 引入 common。
- Android `NativeImagePreviewBasic` 的下载动作仍走 `nativeImageDownload()`；本轮之后 Android 下载由后续记录中的 `NativeAndroidImageBridge(context)` 接管。Web/Wasm 下载沿用浏览器 anchor/object URL 桥。
- `demoShared` 的 Data display 卡片新增可点击 `NativeImage` 和 QRCode 组合，并按 compact/非 compact 自适应排列，供 Android/Web demo 验证普通图片/SVG 加载和轻量预览 overlay。
- README、README-en 与 `docs/AI_USAGE_GUIDE.md` 已同步 Android/Web 图片轻量预览能力和边界。
- 本轮直接在当前项目目录验证通过：
  - `timeout 420s bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:compileAndroidMain :nativeui:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :androidDemo:assembleDebug :webDemo:wasmJsBrowserDevelopmentExecutableDistribution :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-07 v3 Web/Wasm Time 当前时间修复记录

- 静态扫描平台 actual 时发现 `NativeTimeRuntime.wasmJs` 的 `nativeCurrentTimeMillis()` 仍返回 `0L`，这会导致 `NativeTime(time = null)`、相对时间和依赖当前时间的 Heatmap/Time 组合在 Web/Wasm 上落到 1970 或错误相对时间。
- 本轮把 Wasm actual 改为浏览器 `Date.now()`，只在 `wasmJsMain` 放 JS interop，common 组件继续只依赖 `nativeCurrentTimeMillis()` expect。Desktop/Android actual 继续使用 `System.currentTimeMillis()`。
- Web/Wasm 的 `nativeFormatInstant(...)` 仍使用 common UTC fallback，暂不承诺 Desktop `java.time` 的 IANA timezone 与 locale 格式化等价；`docs/AI_USAGE_GUIDE.md` 的 Time 段落已同步这个边界。
- 本轮直接在当前项目目录验证通过：
  - `timeout 420s bash ./gradlew :nativeui:wasmJsMainClasses :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 420s bash ./gradlew :nativeui:compileAndroidMain :nativeui:compileKotlinDesktop :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-07 v3 Android Image 下载桥记录

- 对照 Naive UI `src/image/src/ImagePreview.tsx`：toolbar 的 download 节点会调用浏览器下载工具，属于可触发行为。Compose Android 轻量预览已展示下载按钮，actual 长期返回 `false` 会形成“按钮可点但无效”的平台缺口。
- 本轮新增 Android 平台桥 `NativeAndroidImageBridge(context)` 与 `NativeAndroidImageHandle`。宿主安装 bridge 后，`NativeImage` / `NativeImagePreview` toolbar 的 `nativeImageDownload(src)` 会保存原始图片 bytes：Android 10+ 写入系统 `Downloads/NativeUI`，Android 9 及以下写入应用外部 downloads 目录，避免要求存储写入权限。
- 下载复用 `nativeAndroidReadImageBytes(src)`，支持 HTTP/HTTPS、`file:`、本地路径和 `content://`。`content://` 读取现在可使用 Upload bridge 或 Image bridge 的 `ContentResolver`；没有安装相关 bridge 时仍返回 `false`，不在 common 层伪造成功。
- 文件名优先使用 `content://` display name 或 URI/path 最后一段；缺失扩展名时按 SVG/PNG/JPEG/GIF/WebP 文件头补扩展名。保存时不重新编码图片，避免破坏原始格式。
- `androidDemo` 已安装 `NativeAndroidImageBridge(this)`，`docs/AI_USAGE_GUIDE.md`、README、README-en 与本记忆已同步 Android 图片下载能力和边界。
- 本轮直接在当前项目目录验证通过，不再复制到 `/tmp`：
  - `timeout 600s bash ./gradlew :nativeui:compileAndroidMain :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :nativeui:wasmJsMainClasses :webDemo:wasmJsBrowserDevelopmentExecutableDistribution :nativeui:compileKotlinDesktop :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `node -e "const fs=require('fs'); ['desktopDemo/src/desktopMain/resources/demo/i18n/zh-CN.json','desktopDemo/src/desktopMain/resources/demo/i18n/en-US.json','nativeui/src/commonMain/composeResources/files/i18n/zh-CN.json','nativeui/src/commonMain/composeResources/files/i18n/en-US.json'].forEach((f)=>JSON.parse(fs.readFileSync(f,'utf8'))); console.log('i18n json ok')"`
  - `git diff --check`

## 2026-07-07 v3 Web/Wasm Upload 默认保存/打开记录

- 对照 Naive UI `src/upload/src/UploadFile.tsx`：下载按钮先执行 `onDownload`，未取消时如果没有 `customDownload` 就调用浏览器 `download(file.url, file.name)`。Compose Web/Wasm 之前 Upload picker 已可选文件，但默认保存/打开仍是 no-op，和 Naive Web 语义有缺口。
- 本轮补齐 `NativeUploadRuntime.wasmJs` 的默认保存/打开：`nativeUploadPlatformCanOpen()` 在存在 `file.url`、browser `File` object URL 或 platform preview URL 时返回 true；`Open` 通过 `window.open(..., "_blank")` 新开标签；`SaveAs` 通过隐藏 `<a download>` 触发浏览器下载。
- `nativeUploadChooseSaveFile()` 在 Web/Wasm 只返回带建议文件名的轻量 `NativeUploadPlatformFile`，不表示浏览器提供了真实保存路径；浏览器最终保存位置仍由用户代理决定。包含目录、拖放目录读取和真实 File System Access API 仍未接入，后续若做只能放在 `wasmJsMain` actual 或宿主桥里。
- README、README-en 与 `docs/AI_USAGE_GUIDE.md` 已同步 Web/Wasm Upload 默认下载/打开能力，避免下游 AI 继续把 Web 默认保存写成必须应用侧桥接。
- 本轮直接在当前项目目录验证通过：
  - `timeout 600s bash ./gradlew :nativeui:wasmJsMainClasses :webDemo:wasmJsBrowserDevelopmentExecutableDistribution :nativeui:compileKotlinDesktop :desktopDemo:compileKotlinDesktop :nativeui:compileAndroidMain :demoShared:compileAndroidMain :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `node -e "const fs=require('fs'); ['desktopDemo/src/desktopMain/resources/demo/i18n/zh-CN.json','desktopDemo/src/desktopMain/resources/demo/i18n/en-US.json','nativeui/src/commonMain/composeResources/files/i18n/zh-CN.json','nativeui/src/commonMain/composeResources/files/i18n/en-US.json'].forEach((f)=>JSON.parse(fs.readFileSync(f,'utf8'))); console.log('i18n json ok')"`
  - `rg -n "link\\.download|window\\.open\\(url, '_blank'|nativeWasmUploadDownloadUrl|nativeWasmUploadOpenUrl" nativeui/src/wasmJsMain/kotlin/xyz/labmem/compose/nativeui/components/NativeUploadRuntime.wasmJs.kt webDemo/build/dist/wasmJs/developmentExecutable/webDemo.js`
  - `git diff --check`

## 2026-07-07 v3 Android Upload 默认保存/打开记录

- 对照 Naive UI `src/upload/src/UploadFile.tsx`：下载按钮会先执行 `onDownload`，未取消时使用默认下载或 `customDownload`。Compose Android 之前已有文件选择 bridge，但 Upload 默认打开/保存仍是 no-op，文件名可点和下载按钮在 Android 上缺少真实行为。
- 本轮补齐 `NativeUploadRuntime.android` 的默认打开/保存。安装 `NativeAndroidUploadBridge(context)` 后，默认打开支持 `content://` 与 http(s) URL，内部使用 `ACTION_VIEW` 和 `FLAG_GRANT_READ_URI_PERMISSION`；目录 tree Uri 不作为可打开文件处理。
- 默认保存支持宿主可读的 `content://`、`file:` 与本地路径来源，Android 10+ 写入系统 `Downloads/NativeUI`，Android 9 及以下写入应用外部 downloads 目录。`nativeUploadChooseSaveFile()` 只返回建议文件名句柄，不表示 Android 有桌面式保存路径选择器。
- 远程 http(s) 的“保存为”仍由应用通过 `onDownloadRequest` 接管；组件库不在同步 `saveLocalFileAs` 钩子里做网络下载，避免阻塞 UI 线程和伪造下载管理器行为。打开所在文件夹在 Android 仍为 no-op，因为系统没有稳定通用的 containing-folder 语义。
- README、README-en 与 `docs/AI_USAGE_GUIDE.md` 已同步 Android Upload 默认保存/打开能力和边界。
- 本轮直接在当前项目目录验证通过：
  - `timeout 600s bash ./gradlew :nativeui:compileAndroidMain :demoShared:compileAndroidMain :androidDemo:assembleDebug :nativeui:wasmJsMainClasses :webDemo:wasmJsBrowserDevelopmentExecutableDistribution :nativeui:compileKotlinDesktop :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `node -e "const fs=require('fs'); ['desktopDemo/src/desktopMain/resources/demo/i18n/zh-CN.json','desktopDemo/src/desktopMain/resources/demo/i18n/en-US.json','nativeui/src/commonMain/composeResources/files/i18n/zh-CN.json','nativeui/src/commonMain/composeResources/files/i18n/en-US.json'].forEach((f)=>JSON.parse(fs.readFileSync(f,'utf8'))); console.log('i18n json ok')"`
  - `rg -n "nativeAndroidUploadViewUri|nativeAndroidUploadSaveToMediaStore|Downloads/NativeUI|ACTION_VIEW|NativeAndroidUploadBridge" nativeui/src/androidMain/kotlin/xyz/labmem/compose/nativeui/components/NativeUploadRuntime.android.kt docs/AI_USAGE_GUIDE.md README.md README-en.md docs/DEVELOPMENT_MEMORY.md`
  - `git diff --check`

## 2026-07-08 v3 多端适配收口验证记录

- 当前工作区仍直接在仓库根目录验证，不再复制到 `/tmp`。本轮复核确认 `settings.gradle.kts` 只包含 `nativeui`、`nativeXIcons`、`nativeTwemoji`、`demoShared`、`desktopDemo`、`androidDemo` 和 `webDemo`，没有旧 `:demo` 模块入口。
- `nativeui` common 层未直接引入 AWT、Android Context/Activity、浏览器 DOM 等平台 API；平台能力继续通过 `desktopMain`、`androidMain`、`wasmJsMain` actual 或 core/runtime bridge 承接。
- Android/Wasm 的 `nativeXIconsReadManifestLines()` 和 `nativeTwemojiReadManifestLines()` 返回 `emptyList()` 是预期行为：common registry 会回退到 Gradle 生成的 `Native*GeneratedManifestLines`，真实 SVG bytes 从 Compose resources 中的 stored zip bundle 读取。
- 静态 no-op 复核结论：Upload 拖放读取和打开所在目录仍是平台边界；Android 原生系统取色仍不伪造；Web File System Access API 和目录递归拖放尚未接入。README、README-en 与 `docs/AI_USAGE_GUIDE.md` 已说明这些降级或 bridge 入口。
- Button 与 PageHeader 的组件示例外链已改为 `LocalNativeExternalUriHandler.current.open(...)`，不再向下游使用者示例推荐 desktop-only `NativeDesktopLinks`。`NativeDesktopLinks` 仍只作为 Desktop actual 默认 handler 和桌面宿主工具保留。
- 本轮验证通过：
  - `timeout 900s bash ./gradlew :nativeui:compileKotlinDesktop :nativeui:compileAndroidMain :nativeui:wasmJsMainClasses :desktopDemo:compileKotlinDesktop :androidDemo:assembleDebug :webDemo:wasmJsBrowserDevelopmentExecutableDistribution :nativeXIcons:compileKotlinDesktop :nativeXIcons:compileAndroidMain :nativeXIcons:wasmJsMainClasses :nativeTwemoji:compileKotlinDesktop :nativeTwemoji:compileAndroidMain :nativeTwemoji:wasmJsMainClasses --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :nativeui:desktopTest :desktopDemo:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :desktopDemo:compileKotlinDesktop :desktopDemo:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 900s bash ./gradlew :nativeui:publishToMavenLocal :nativeXIcons:publishToMavenLocal :nativeTwemoji:publishToMavenLocal --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `node -e "const fs=require('fs'); ['desktopDemo/src/desktopMain/resources/demo/i18n/zh-CN.json','desktopDemo/src/desktopMain/resources/demo/i18n/en-US.json','nativeui/src/commonMain/composeResources/files/i18n/zh-CN.json','nativeui/src/commonMain/composeResources/files/i18n/en-US.json'].forEach((f)=>JSON.parse(fs.readFileSync(f,'utf8'))); console.log('i18n json ok')"`
  - `git diff --check`

## 2026-07-08 v3 Android/Web 文档化入口记录

- `demoShared` 不再只承担少量冒烟卡片：`CrossPlatformDemoApp` 已委托给新的 `CrossPlatformDocsApp`，`androidDemo` 与 `webDemo` 继续复用同一个入口签名，不需要分别维护两套文档壳。
- `CrossPlatformDocsApp` 当前用 common catalog 登记 desktop 菜单中的 93 个组件条目，按通用、录入、展示、导航、反馈、布局、工具、配置分组渲染，并为 Android/Web 分别标注 `ready` / `limited` / `unsupported`。组件来自 desktop 文档菜单，不以当前页面示例数量判断支持范围。
- 当前 Android/Web catalog 中没有 desktop 菜单内的 compile-level unsupported 组件；平台 caveat 统一列为 `limited`，例如 Upload 文件系统边界、Image 轻量预览、Date/Time fallback、DataTable/VirtualList 动态尺寸、hover-only 弹层触发、Anchor/Affix 显式 Compose scroll state 等。
- catalog 之外明确列出不随 Android/Web 文档发出的项：`Equation` 仍按项目结论暂不实现；Desktop tray / jpackage / AWT 宿主控制属于 desktop app host 能力，不是 NativeUI 多端组件。
- 新的跨端文档壳模拟 desktop 文档形态：顶部 header、宽屏左侧组件导航、窄屏横向组件导航、概览、支持/限制/不支持清单、组件详情页、示例卡片、API 表和平台说明。当前第一批真实示例覆盖 General/Text/Input/Data/Media/Feedback/Navigation/Layout/Platform 类型；其余组件先有状态页和通用 API，后续需要逐组件补齐到 desktop 文档的完整示例/API/i18n 颗粒度。
- 本轮直接在当前项目目录验证通过：
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-08 v3 Android/Web 文档完整化第二批记录

- 针对“webDemo 组件看起来很少”的疑问，当前结论是：不是 Web 只支持少数组件，而是旧 cross-platform demo 只展示了少量冒烟示例。`CrossPlatformDocsApp` 已把 93 个 desktop-menu 组件全部放入 Web/Android 目录，概览页会按 ready/limited/unsupported 显示支持面，catalog 外不发出的 `Equation` 和 desktop host 能力继续列在 unsupported 说明里。
- 本轮把剩余未细化组件的详情页从“单个 smoke example”提升为三段式文档卡：`Basic cross-platform usage`、`API shape`、`Platform acceptance`。所有组件都有 API 行，不再落回仅说明 `modifier/slots/platform bridge` 的通用占位。
- 新增 `apiRowsForKey(key)` 自动分发 API 表：Carousel、Collapse、Dropdown、Ellipsis、Icon、PageHeader、Watermark、FloatButton、日期/录入组、展示组、导航组、反馈弹层组、布局组、工具/配置组都有组件或类别级参数说明。后续新增 catalog entry 时默认按 key 获取 API，避免忘记补表。
- 本轮真实示例进一步覆盖一批跨端稳定组件：Carousel、Collapse、Dropdown、Ellipsis、Icon、PageHeader、Watermark、FloatButton、AutoComplete、Checkbox、DynamicInput、DynamicTags、Input、InputNumber、InputOtp、Radio、Select、Switch、Code、Descriptions、Image、List、NumberAnimation、QRCode、Statistic、Table、Thing、Time、Timeline、Highlight、Breadcrumb、Menu、Tabs、Marquee、Tooltip、Popover、Popconfirm、Popselect、Flex、Space、Grid、CollapseTransition、Scrollbar、Element、GlobalStyle。
- 仍需后续按 desktop 官方 demo 顺序继续深化的组件包括复杂录入/展示/宿主类页面，例如 Cascader、DatePicker、Form、Mention、Rate、Slider、TimePicker、Transfer、TreeSelect、Upload、Calendar、DataTable、Log、Tree、InfiniteScroll、Affix、Anchor、BackTop、LoadingBar、Dialog、Drawer、Message、Modal、Notification、Layout、Split、VirtualList、ConfigProvider 等；这些当前已有目录、API 和平台说明，但部分 Basic 示例仍复用类别示例。
- 本轮直接在当前项目目录验证通过：
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `git diff --check`

## 2026-07-08 v3 Android/Web 文档完整化第三批记录

- 回答 webDemo 组件少的问题时，应明确区分“demo 展示数量”和“组件库支持范围”：当前 `nativeui/src/commonMain` 已承载 desktop 菜单中的 93 个组件条目，`webDemo`/`androidDemo` 复用 `demoShared` 文档目录，不再只代表早期少量冒烟卡片。
- 本轮继续把剩余 24 个容易误判为“无 Web 示例”的组件接上真实 `CrossDemo` 分支：Cascader、ColorPicker、DatePicker、Form、Mention、Rate、Slider、TimePicker、Transfer、TreeSelect、Upload、Affix、Anchor、BackTop、LoadingBar、Pagination、Steps、Dialog、Drawer、Message、Modal、Notification、Layout、Discrete。
- Anchor 跨端示例必须继续使用 `NativeAnchorState` / `NativeAnchorViewport` / `NativeAnchorTarget`，不要退回浏览器 hash 或 window scroll；卡片 `targeted` 只跟随 `state.targetedHref` 的点击目标，滚动不改变已选卡片边框。
- BackTop 的定位枚举是 `Relative` / `Fixed`，不是 Affix 的 `Absolute`；多端文档示例应按组件自身真实 API 写，避免因为名称相似误用。
- 仍需后续深化的是按 desktop 官方 demo 顺序补全每个组件的多示例、代码片段和 i18n；本轮目标是让 Web/Android 目录不再显得只支持少量组件，并给每个 catalog 条目一个可编译的真实组件示例或平台说明。
- 本轮直接在当前项目目录验证通过：
  - `python3 - <<'PY' ...` 清单检查：`catalog 93`，`missing branches 0`
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-08 v3 Android/Web 文档完整化第四批记录

- 为了靠近 desktop demo 的“示例 + 可查看代码”形态，`CrossDocDemoSpec` 新增 `code` 字段，`CrossDemoCard` 会在示例内容下方渲染可展开的 `NativeCollapse` / `NativeCode`。后续补组件时优先给每个官方 demo card 填精确代码片段，不要再只放可运行 UI。
- 本轮新增 `withResolvedCode(...)`、`crossComponentExampleCodeSnippet(...)` 和 `crossComponentKindCodeSnippet(...)`：已有真实跨端示例的组件优先返回组件级推荐代码；暂未细拆官方示例顺序的条目按 Text/Input/Data/Media/Feedback/Navigation/Layout/Platform 类别生成兜底代码；`API shape` 卡展示前几行 API 摘要；`Platform acceptance` 只保留平台说明，不伪造示例代码。
- 目前这仍不等同于目标完成：所有支持的 Web/Android 组件已经有目录、状态、API、示例和代码入口，但“按 desktop 文档做完整”还需要继续对照 Naive 官方 demo entry，为每个组件拆出官方顺序示例、Events/Methods/Slots 表和更细 i18n 文案。当前代码兜底只是避免页面只有口头说明。
- 本轮验证通过：
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - 静态清单：`catalog 93`、`missing branches 0`、`has demo code field True`、`has code fallback True`
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt docs/DEVELOPMENT_MEMORY.md`

## 2026-07-08 v3 Android/Web 文档完整化第五批记录

- 继续减少跨端文档中的类别级兜底示例。本轮新增真实 `CrossDemo` 分支和对应代码片段：Calendar、Countdown、DataTable、Log、Tree、InfiniteScroll、Heatmap、Split、VirtualList、ConfigProvider。
- 这批示例统一使用有界高度或横向滚动：DataTable/Table/Heatmap 这类宽内容放进 `horizontalScroll`；Log、InfiniteScroll、VirtualList 固定高度；Calendar 限制为 340dp；避免 Web/Android 文档页在嵌套滚动时把外层页面带飞。
- ConfigProvider 跨端示例需要导入 `xyz.labmem.compose.nativeui.theme.NativeConfigProvider`，它不在 `components.*` 包内；后续写 shared docs 示例时要注意 theme/core API 和组件 API 的包边界。
- 本轮仍不声明完成目标：这些组件已有更接近 desktop 文档的真实示例和可展开代码，但还没有逐个按 Naive 官方 demo entry 拆全所有示例，也没有把每个组件的 Events/Methods/Slots 表扩到 desktop 颗粒度。
- 本轮验证通过：
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - 静态清单：`catalog 93`、`missing branches 0`，新增 10 个组件均有 branch 和 code snippet。
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt docs/DEVELOPMENT_MEMORY.md`

## 2026-07-08 v3 Android/Web 文档完整化第六批记录

- 为贴近 desktop 文档验收项“事件、Methods、Slots 或 controller 能力表；没有时明确不需要”，`CrossComponentDocPage` 在 API 后新增 `Events`、`Slots`、`Methods / Controller` 三个文档区。空列表会渲染 Info alert，明确该组件只需 Compose state 或没有命令式能力。
- 新增 `eventRowsForKey(...)`、`slotRowsForKey(...)`、`methodRowsForKey(...)` 与 `CrossContractTable(...)`。当前覆盖输入类、导航类、弹层/反馈类、数据展示类、布局工具类和平台桥类的常用公共契约；例如 Upload lifecycle、Form controller、DataTable controller、Tree callbacks、VirtualList state、LoadingBar state、Discrete API、Anchor controller 等。
- 这批仍属于文档形态和契约覆盖推进，不声明最终完成。后续还要继续对照 desktopDemo 与 Naive UI demo entry，把类别级契约行细化为每个组件完整 Props/Events/Slots/Methods 表，并补官方示例顺序和 i18n 文案。
- 本轮验证通过：
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - 静态清单：`catalog 93`、`missing branches 0`，`Events` / `Slots` / `Methods / Controller` 三个区与 rows 函数均已接入。
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt docs/DEVELOPMENT_MEMORY.md`

## 2026-07-08 v3 Android/Web 文档完整化第一批记录

- `CrossPlatformDocsApp` 的组件详情页已从单个通用示例升级为多 `CrossDocDemoSpec` 卡片结构。后续补组件时应优先给每个组件追加真实 demo card 和专属 API 行，而不是继续扩充单个大示例。
- 第一批从通用占位升级为较完整 desktop-style 文档的组件：Button、Card、Tag、Divider、Gradient Text、Avatar、Badge、Typography。每个组件至少有 2 个真实示例卡片，并替换为组件专属 API 表。
- 当前未完成的重点仍然是剩余 catalog 条目：很多组件已经有 ready/limited 状态页和平台说明，但还需要按 desktop 文档逐步补齐官方 demo 顺序、示例代码、完整 API/events/slots/methods 和 i18n。不要把本批的多 demo 结构误认为全目标完成。
- 本轮直接在当前项目目录验证通过：
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-08 v3 Android/Web 文档完整化第七批记录

- 本轮对照本地 Naive UI `/mnt/code/project/github/naive-ui/src/{carousel,collapse,dropdown,ellipsis,icon,page-header,watermark,float-button}/demos/zhCN/index.demo-entry.md` 与 `desktopDemo` 对应页面，把 Carousel、Collapse、Dropdown、Ellipsis、Icon、PageHeader、Watermark、Float Button 从单张通用 Basic 卡片提升为专属多示例卡片。
- Carousel 现在在 Web/Android 文档中拆出 `Basic and arrows`、`Dots and direction`、`Transition effects`，覆盖箭头、指示点/方向和 slide/fade/card 三种过渡效果；示例使用有界高度，避免在跨端文档页撑开布局。
- Collapse 现在拆出基础 DSL、手风琴 + 右侧箭头、header/headerExtra/disabled slot；Dropdown 拆出 click 基础用法、分组/多级选项、renderIcon/renderLabel。跨端主示例优先使用 click trigger，不把 hover-only 当成 Android 主路径。
- Ellipsis 现在拆出单行省略、多行点击展开、自定义 tooltip + `NativePerformantEllipsis`；Icon 拆出 `NativeIcon` 的 color/depth 和 `NativeIconWrapper`；PageHeader 拆出 Breadcrumb 基础和 avatar/extra/footer slots；Watermark 拆出局部文本水印与多行/selectable 边界；Float Button 拆出基础定位、按钮组形状和 click 菜单。
- 本批仍不是最终完成：剩余组件还需要继续按 desktop 官方 demo 顺序细化多示例、示例代码、Events/Slots/Methods 表和 i18n 文案；当前推进只是进一步减少“看起来只支持少数组件”的泛化页面。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`missing branches []`，Carousel/Collapse/Dropdown/Ellipsis/Icon/PageHeader/Watermark/Float Button 均命中专属 `listOf` 多示例分支。
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt docs/DEVELOPMENT_MEMORY.md`

## 2026-07-08 v3 Android/Web 文档完整化第八批记录

- 本轮继续对照本地 Naive UI `/mnt/code/project/github/naive-ui/src/{checkbox,dynamic-input,dynamic-tags,input,input-number,input-otp,rate,select}/demos/zhCN/index.demo-entry.md` 与 `desktopDemo` 对应页面，把 8 个稳定录入组件从泛化页面提升为专属多示例文档。`CrossPlatformDocsApp` 中专属 `listOf` 多示例覆盖数从 57/93 提升到 65/93。
- Checkbox 现在覆盖基础受控、CheckboxGroup 的 min/max 和 indeterminate/size/disabled；DynamicInput 覆盖 input preset、pair preset 和 default/action slots；DynamicTags 覆盖基础添加、受控 onCreate 以及 renderTag/trigger slots。
- Input 现在覆盖基础 clearable/count、password/textarea、prefix/suffix/status/size；InputNumber 覆盖基础、parse/format/precision、buttonPlacement/prefix/suffix；InputOtp 覆盖基础、mask/status、allowInput/onFinish。
- Rate 现在覆盖受控 half/clearable、count/size/readonly、color/icon slot；Select 覆盖基础、filterable multiple/maxTagCount、group/header/action/renderLabel。Select 等弹层类示例继续使用 common popup 能力，不引入浏览器 DOM 或 Android Activity 逻辑。
- 本批仍不是最终完成：剩余未细拆多示例的组件还有 Cascader、ColorPicker、DatePicker、TimePicker、Transfer、TreeSelect、Upload、Code、Descriptions、List、QRCode、Statistic、Table、Thing、Time、Highlight、Breadcrumb、Drawer、Marquee、Popconfirm、Popover、Tooltip、Flex、Grid、Space、CollapseTransition、ConfigProvider、Element、GlobalStyle 等，需要后续继续按 desktop 官方 demo 顺序推进。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`missing branches 0`，Checkbox/DynamicInput/DynamicTags/Input/InputNumber/InputOtp/Rate/Select 均命中专属 `listOf` 多示例分支。
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt docs/DEVELOPMENT_MEMORY.md`

## 2026-07-08 v3 Android/Web 文档完整化第九批记录

- 针对“webDemo 的组件好少”的后续推进，继续明确：Web 组件支持面不是按当前可见示例数量判断，`CrossPlatformDocsApp` catalog 仍覆盖 desktop 菜单内 93 个组件，`Equation` 与 desktop tray / jpackage / AWT 宿主能力继续作为 catalog 外 unsupported 项说明。
- 本轮对照本地 Naive UI `/mnt/code/project/github/naive-ui/src/{cascader,color-picker,date-picker,time-picker,transfer,tree-select}/demos/zhCN/index.demo-entry.md` 与当前 common 组件签名，把 6 个复杂录入组件提升为专属多示例文档。`CrossPlatformDocsApp` 中专属 `listOf` 多示例覆盖数从 65/93 提升到 71/93，`missing branches` 仍为 0。
- Cascader 现在覆盖基础选择、多选 + `checkStrategy = Child` + `maxTagCount`、filterable + renderPrefix/renderLabel/action；跨端示例继续使用 click 触发和 common popup，不把 hover-only 作为 Android 主路径。
- ColorPicker 现在覆盖基础 preview、swatches + Clear/Confirm actions、mode/showAlpha/custom trigger/renderLabel。Web 的 browser color input preview 仍由平台 bridge 支持，Android 不伪造系统颜色选择器。
- DatePicker 现在覆盖 date、daterange + shortcuts/actions、datetime + format/timePickerFormat/status；TimePicker 覆盖基础、12 小时格式 + Clear/Now/Confirm actions、disabled units + status。Android/Web 日期时间格式仍需按平台 fallback 验收。
- Transfer 现在覆盖基础过滤、隐藏已选项 + 源/目标分别过滤、renderSourceLabel/renderTargetLabel 自定义标签；TreeSelect 覆盖基础 showPath/filterable、多选 checkable/cascade/checkStrategy、header/action/renderLabel/renderTag。示例保持有界高度或紧凑内容，避免移动/Web 文档页横向溢出。
- 本批仍不是最终完成：剩余未细拆多示例的组件还有 Upload、Code、Descriptions、List、QRCode、Statistic、Table、Thing、Time、Highlight、Breadcrumb、Drawer、Marquee、Popconfirm、Popover、Tooltip、Flex、Grid、Space、CollapseTransition、ConfigProvider、Element、GlobalStyle 等，需要继续按 desktop 官方 demo 顺序推进。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`multi spec count 71`、`missing branches 0`，Cascader/ColorPicker/DatePicker/TimePicker/Transfer/TreeSelect 均命中专属 `listOf` 多示例分支。
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-08 v3 Android/Web 文档完整化第十批与第十一批收口记录

- `webDemo` 组件少的问题已经收口到文档完整度而不是支持范围：`CrossPlatformDocsApp` catalog 覆盖 desktop 菜单内全部 93 个组件，静态清单为 `catalog 93`、`multi 93`、`missing branches 0`。`Equation` 与 Desktop tray / jpackage / AWT 宿主控制仍是 catalog 外不发出的 unsupported 项。
- 第十批把 Code、Descriptions、List、QRCode、Statistic、Table、Thing、Time、Highlight、Breadcrumb 从单示例/兜底页提升为专属多示例文档；Breadcrumb 示例继续使用 `rememberNativeRouter` / `NativeRouterProvider`，不退回浏览器历史或 hash 语义。
- 第十一批补齐最后 12 个组件的专属多示例和真实函数实现：Drawer、Marquee、Popconfirm、Popover、Tooltip、Flex、Grid、Space、CollapseTransition、ConfigProvider、Element、GlobalStyle。旧 `*CrossDemo()` 入口保留为 Basic 包装，避免 `CrossComponentExample` 兜底入口与组件详情页分叉。
- 弹层类跨端示例主路径优先使用 click/manual 触发，避免把 hover-only 行为当成 Android 主交互；Drawer 示例覆盖 placement、footer、resizable，布局底座覆盖 wrap/gap/responsive/collapsed，ConfigProvider 示例覆盖 locale、palette override 和 component defaults。
- 这次仍不等于 desktop 文档 100% 颗粒度复刻：Web/Android 已有全部 catalog 条目的目录、平台状态、API/Events/Slots/Methods 区、示例卡和可展开代码入口；后续若继续精修，应逐页对照 Naive demo entry 和 `desktopDemo` 把每个组件的官方示例顺序、完整 API 行、i18n 文案继续细化。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`multi 93`、`missing branches 0`、`remaining multi` 为空。
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt docs/DEVELOPMENT_MEMORY.md`

## 2026-07-08 v3 Android/Web 文档完整化第十二批记录

- 本轮继续把“按 desktop 文档形式做完整”的重点从可见示例推进到 API 契约颗粒度。此前 21 个录入组件共用 `inputApiRows`，页面 Props 表只有泛化的 `value` / `onUpdateValue`，不符合 desktop 文档的可引用程度。
- 新增 `inputApiRowsForKey(key)`，并将 AutoComplete、Cascader、Checkbox、ColorPicker、DatePicker、DynamicInput、DynamicTags、Form、Input、InputNumber、InputOtp、Mention、Radio、Rate、Select、Slider、Switch、TimePicker、Transfer、TreeSelect、Upload 绑定到组件专属 API 表。
- 这些专属表对照本地 Naive UI `/mnt/code/project/github/naive-ui/src/{auto-complete,cascader,checkbox,color-picker,date-picker,dynamic-input,dynamic-tags,form,input,input-number,input-otp,mention,radio,rate,select,slider,switch,time-picker,transfer,tree-select,upload}/demos/zhCN/index.demo-entry.md` 和 common 组件签名，覆盖核心 Props、受控/非受控值、弹层/过滤/格式化/校验/slot/controller 与 Android/Web 平台边界。
- `apiRowsForKey` 中录入类兜底也改为调用 `inputApiRowsForKey(key)`，避免后续新增或改 catalog 时退回泛化表。`inputApiRows` 仍保留为最终 fallback，不再作为这些组件的主要页面 API。
- 本批仍不是目标完成：Web/Android 已有全部 93 个 catalog 组件的目录、多示例、API/Events/Slots/Methods 区和 unsupported outside list；后续还应继续把展示、导航、反馈、布局和配置类的 API/Events/Slots/Methods 表从类别级进一步细化到 desktop 页面颗粒度，并继续补官方 demo entry 顺序差异。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`multi 93`、`missing branches 0`，21 个录入组件均命中 `apiRows = inputApiRowsForKey("<key>")`。
  - `timeout 600s bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `timeout 600s bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt docs/DEVELOPMENT_MEMORY.md`

## 2026-07-08 v3 Android/Web 文档完整化第十三批记录

- 本轮继续把 Web/Android 文档向 desktop 文档颗粒度推进，重点处理非输入组件的 Events / Slots / Methods 表。此前展示、布局、反馈和配置类组件会落到 `onUpdate...`、`onClose / lifecycle`、`controller/state` 等类别级兜底，容易让使用者误以为存在不存在的回调或命令式 API。
- 对照本地 Naive UI `src/{alert,card,progress}/demos/zhCN/index.demo-entry.md` 和 common 组件签名，新增或收紧 Card、Alert、Avatar、Image、Float Button 的真实事件行；纯展示组件如 Divider、Gradient Text、Icon、Typography、Badge、Progress、Result、Empty、Skeleton、Spin、Code、Descriptions、List、QRCode、Statistic、Table、Thing、Time、Timeline、Highlight、Heatmap、Marquee、Flex、Grid、Space、CollapseTransition、ConfigProvider、Element、GlobalStyle 明确返回空事件表。
- `slotRowsForKey` 现在按组件级槽位描述静态展示与布局组件：Divider default、GradientText default、Avatar default/group avatar/group rest、Badge default/valueContent、Typography default/prefix、Descriptions header/label/content、List header/footer/prefix/suffix/content、Table DSL cells、Thing avatar/header/footer/action、Timeline icon、Image placeholder/error/renderToolbar、Heatmap footer/indicator/tooltip、Flex/Space/Grid default、Result/Empty/Spin/Progress/Alert 的真实反馈槽位，以及 ConfigProvider/Element/GlobalStyle 的 default content。
- `methodRowsForKey` 取消大部分无真实 controller 的导航/展示/布局/配置组件兜底；保留真实命令式能力，例如 Carousel、输入弹层、Form、Upload、LoadingBar、Message/Notification/Modal/Dialog、Tree、DataTable、Log、VirtualList、Scrollbar、Anchor、Countdown、NumberAnimation、Layout。ConfigProvider 与 GlobalStyle 不再显示“platform bridge”方法。
- 本批仍不是最终完成：Web/Android 目录、状态、示例、代码、API 和契约表已经覆盖全部 93 个 catalog 组件，但还需要继续对照 desktopDemo/Naive demo entry，把非输入组件 Props 表和示例顺序进一步精修到桌面文档同等颗粒度。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`multi 93`、`missing branches 0`、`remaining multi` 为空。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt docs/DEVELOPMENT_MEMORY.md`

## 2026-07-09 v3 Android/Web 文档完整化第十四批记录

- 本轮继续推进 Props/API 表颗粒度。此前导航、反馈弹层、布局和配置组件仍有类别级 API 行，且 Dialog、Drawer、Message、Modal、Notification、Popconfirm、Popover、Popselect、Tooltip、Discrete 在 catalog 中显式传入旧 `overlayApiRows`，导致新的组件级分支不会生效。
- 对照 Naive UI demo entry 时优先检查 `/mnt/public/project/github/naive-ui`；当前开发机该路径不存在，按 baseline 回退到 `/mnt/code/project/github/naive-ui`。本轮确认 `affix`、`anchor`、`back-top`、`breadcrumb`、`loading-bar`、`menu`、`pagination`、`steps`、`tabs`、`dialog`、`drawer`、`message`、`modal`、`notification`、`popconfirm`、`popover`、`popselect`、`tooltip`、`flex`、`layout`、`grid`、`space`、`split`、`config-provider`、`element`、`global-style`、`discrete` 均存在 `demos/zhCN/index.demo-entry.md`。
- `apiRowsForKey` 新增并接入 `navigationApiRowsForKey`、`feedbackApiRowsForKey`、`layoutApiRowsForKey`、`configApiRowsForKey` 和 `discreteApiRows`。导航类现在按真实 common 参数列出 ScrollState、AnchorState、BackTop visibility、Breadcrumb route/href、LoadingBarState、Menu options/value/expandedKeys、Pagination page/pageSize、Steps responsive/current、Tabs panes/value/beforeChange/addable/closable 等。
- 反馈弹层类现在按组件拆 Props：Dialog 的 `show/mode/type/title/closable/maskClosable/slots`，Drawer 的 `placement/size/resizable/mask/mount/NativeDrawerContent`，Message/Notification 的 host state、placement、duration、render slots，Modal 的 preset、mask、transformOrigin、draggable、slots，Popconfirm/Popover/Popselect/Tooltip 的 trigger、placement、width、controller 和 touch-first caveat。
- 布局/配置类 API 表从泛化的 `content/responsive/gap` 拆为 Flex、Layout、Grid、Space、Split、ConfigProvider、Element、GlobalStyle 和 Discrete 的真实参数说明。Element 明确 `tag` 只是 Compose 语义元数据，GlobalStyle 明确不发浏览器 CSS reset。
- 旧 `overlayApiRows` 已删除，catalog 中 `apiRows = overlayApiRows` 引用清零，避免页面实际仍展示旧兜底表。本批仍不是最终完成：下一步还要继续把展示类组件的 Props 表和官方 demo 顺序与 desktop 文档逐项对齐。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`multi 93`、`missing branches 0`、`remaining multi` 为空、`overlay refs 0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :demoShared:compileAndroidMain :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt docs/DEVELOPMENT_MEMORY.md`

## 2026-07-09 v3 Android/Web 文档完整化第十五批记录

- 针对“webDemo 的组件好少”复核，确认这不是组件支持范围问题，而是窄屏导航入口问题：`webDemo` 与 `androidDemo` 都接入 `demoShared` 的 `CrossPlatformDocsApp`，跨端 catalog 仍覆盖 desktop 菜单内 93 个组件，分类数量为通用 15、数据录入 21、数据展示 20、导航 9、反馈 16、布局 5、工具 4、配置 3。
- 窄屏 `CrossDocsCompactNav` 不再把 93 个组件塞进一条横向滚动按钮列，改为“组件目录”按钮 + `NativeDrawer` 左侧抽屉；抽屉内容复用宽屏侧栏的 `CrossDocsNavContent`，按 Naive/Desktop 分类显示所有组件和 ready/limited/unsupported 标签，选择组件后自动关闭抽屉。
- 当前 Web/Android desktop-menu catalog 内 `unsupported` 为 0；存在 24 个 `limited` 或平台差异组件：Affix、Anchor、Calendar、Carousel、ColorPicker、DataTable、DatePicker、Dropdown、Element、FloatButton、GlobalStyle、Image、InfiniteScroll、Menu、Popconfirm、Popover、Split、Table、Tabs、Time、TimePicker、Tooltip、Upload、VirtualList。catalog 外 unsupported 仍只有 Equation 与 Desktop tray / jpackage / AWT 宿主控制。
- 静态复核保持：`catalog 93`、`multi 93`、`missing branches 0`、`remaining multi` 为空、`overlay refs 0`。这证明所有 catalog 组件都有多示例文档分支和 API/Events/Slots/Methods 入口，但还不能声明目标最终完成，因为尚未逐页证明与 desktopDemo/Naive demo entry 的官方示例顺序、完整 API 行和 i18n 文案 100% 等价。
- 本轮验证通过：
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt docs/DEVELOPMENT_MEMORY.md`

## 2026-07-09 v3 Android/Web 文档完整化第十六批记录

- 本轮继续做跨端文档 API 与 common 源码签名的硬漂移检查。脚本从 `CrossPlatformDocsApp` 提取 `Native*` 类型标识，并对照 `nativeui`、`nativeXIcons`、`nativeTwemoji` 的 common 声明；修正了 Icon API 表中不存在的 `NativeXIconResource?`，真实公共类型是 `NativeXIconRef?`。
- 对 Calendar、Log、Tree、DataTable、Scrollbar、VirtualList 等容易出现 Vue method/slot 误搬的组件做了人工复核：Calendar 的 `onPanelChange`、`onUpdateValue`、`header` 确实已在 common 签名中；Log 的 `onReachTop` / `onReachBottom` / `onRequireMore` 与 Naive、desktopDemo 对齐；Tree/DataTable/Scrollbar/VirtualList 的 controller/state 方法均能在 common 源码中找到。
- 概览统计口径调整为 `Desktop menu`、`Ready`、`Limited`、`Catalog unsupported`、`Not shipped`。这样 Web/Android 页不会再一边显示 unsupported 0，一边列出 Equation 和桌面宿主能力而让使用者困惑；catalog 内 unsupported 仍为 0，catalog 外 not shipped 为 2。
- 统计卡从固定 Row 改为 `NativeSpace(wrap = true)`，避免 5 张统计卡在 Medium 宽度下横向溢出；Compact 仍保持竖向堆叠。
- 本批仍不是最终完成：类型/参数硬漂移已经继续收窄，但 full parity 仍需要逐页证明所有 cross-platform 示例顺序、示例文案、API 行和 i18n 与 desktopDemo/Naive demo entry 达到同等颗粒度。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`multi 93`、`missing branches 0`、`remaining multi` 为空、`overlay refs 0`、`limited 24`、`unsupported 0`。
  - Native 类型硬漂移：`missing Native identifiers 0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档完整化第十九批记录

- 本轮继续按 Naive 官方常规 demo 顺序收口 `Scrollbar`。对照 `/mnt/code/project/github/naive-ui/src/scrollbar/demos/zhCN/index.demo-entry.md` 的 `basic`、`x`、`trigger`、`no-sync`、`custom`、`placement`，排除 `rtl-debug`，`CrossPlatformDocsApp` 现在为 `scrollbar` 提供 6 个专属 `CrossDocDemoSpec`：Basic、Horizontal、Trigger、Margin and content style、Custom theme、Placement and methods。
- 跨端示例复用 common API：`NativeScrollbar`、`rememberNativeScrollbarState()`、`NativeScrollbarTrigger`、`NativeScrollbarXPlacement`、`NativeScrollbarYPlacement`、`onScroll`、`scrollToTop()`、`scrollToBottom()`、`scrollBy(...)`。示例都使用有界高度或固定横向宽度，避免 Web/Android 文档页嵌套滚动外溢。
- Naive 的 `content-class` / `content-style` 属于 DOM 节点透传，本项目不新增同名假实现；跨端文档把它说明为 Compose 的 `Modifier`、`contentPadding` 和普通布局间距替代。Naive 的 `theme-overrides.Scrollbar` 在 Compose 中通过 `NativeThemeOverrides(componentThemeOverrides = NativeComponentThemeOverrides(scrollbar = ...))` 展示。
- `Scrollbar` API 表补齐 `state`、`xScrollable`、`size`、`trigger`、`xPlacement/yPlacement`、`contentPadding/inverted`、`onScroll`、`NativeLazyScrollbar` 和 Lazy sizing props。Slots 表去掉误导性的 `resizeTrigger`，只保留 `default` 与 `NativeLazyScrollbar content`；Methods 表补 `scrollTo(top, left)` 和 `scrollBy(top, left)`。
- 本轮复核时新增更严格 demo branch 统计：`scrollbar demos branch True`，但仍有 32 个组件不是 `crossComponentDemoSpecs` 内的专属 `listOf` 多卡粒度，需要后续继续按 Naive/demoDesktop 收口，不能声明全目标完成。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`missing branches 0`、`scrollbar demos branch True`。
  - Native 类型硬漂移：`missing Native identifiers 0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档完整化第二十批记录

- 本轮继续按 Naive 官方常规 demo 顺序收口 `Timeline`。对照 `/mnt/code/project/github/naive-ui/src/timeline/demos/zhCN/index.demo-entry.md` 的 `basic`、`size`、`item-placement`、`horizontal`、`customize-icon`，排除 `nested-debug`，`CrossPlatformDocsApp` 现在为 `timeline` 提供 5 个专属 `CrossDocDemoSpec`：Basic、Size、Item placement、Horizontal、Custom icon。
- 跨端示例复用 common API：`NativeTimeline`、`NativeTimelineScope.item(...)`、`NativeTimelineItemType`、`NativeTimelineLineType`、`NativeTimelineItemPlacement`、`NativeSize.Large`、`iconSize`、`color` 和 `icon` slot。水平示例用 `NativeScrollbar(xScrollable = true, trigger = None)` 包裹，避免窄屏 Android/Web 把横向时间线压缩到不可读。
- 自定义图标示例使用 `NativeXIcons["ionicons5:CashOutline"]` 与 `NativeXIcon`，并提供空资源降级文本，不在示例代码中推荐 `!!`。Naive 的 `nested-debug` 属于调试 demo，本轮不列入常规文档 parity；需要嵌套时可通过 `defaultContent` slot 放入另一个 `NativeTimeline`。
- `Timeline` API 表补齐父组件和 TimelineItem 两层：`horizontal`、`itemPlacement`、`size/iconSize`、`title/content/time`、`color/type/lineType`、`header/icon/footer/defaultContent`。Slots 表补 `header / footer / defaultContent`；Methods 仍为空，因为 Timeline 没有事件、controller 或命令式方法。
- 本轮更严格 demo branch 统计显示：`timeline demos branch True`，专属 `listOf` 多卡粒度覆盖从 61/93 提升到 62/93，剩余未达该颗粒度的组件为 31 个，不能声明全目标完成。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`demo multi 62`、`missing branches 0`、`timeline demos branch True`、`overlay refs 0`。
  - Native 类型硬漂移：`missing Native identifiers 0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档完整化第二十一批记录

- 针对用户反馈“webdemo 的组件好少”，本轮复核确认：这不是组件库 Web 支持范围只有少数几个，而是跨端文档仍有组件未补到 desktop/Naive 同颗粒度的多示例页。`webDemo` 入口仍通过 `CrossPlatformDemoApp` 复用 `demoShared` 的 `CrossPlatformDocsApp`，catalog 覆盖 desktop 菜单 93 个组件。
- 本轮继续按 Naive 官方常规 demo 顺序收口 `Steps`。对照 `/mnt/code/project/github/naive-ui/src/steps/demos/zhCN/index.demo-entry.md` 的 `basic`、`size`、`vertical`、`content-placement`、`content`、`custom-icon`、`click`，排除 `vertical-debug` 与 `rtl-debug`，`CrossPlatformDocsApp` 现在为 `steps` 提供 7 个专属 `CrossDocDemoSpec`：Basic、Size、Vertical、Content placement、Step content slot、Custom icon、Clickable steps。
- 跨端示例复用 common API：`NativeSteps`、`NativeStepsScope.step(...)`、`NativeStepStatus`、`NativeStepsContentPlacement`、`NativeResponsiveMode.Auto`、`NativeStepSpec.disabled`、`finishIcon`、`errorIcon`、per-step `icon` 与 `content` slot。状态控制保留 Naive 语义中的 `current = 0` 全 wait 灰色状态；点击示例展示 `onUpdateCurrent` 返回 1-based index 且 disabled step 不触发。
- 自定义图标示例使用 `NativeXIcons["ionicons5:HappyOutline/SadOutline/CafeOutline"]` 与 `NativeXIcon`，并提供资源缺失降级文本；示例代码和实际 demo 都不推荐 `!!`。Radio 控制区使用横向滚动容器，避免 Android/Web 窄宽下把四个状态按钮挤出卡片。
- `Steps` API 表补齐 `current`、`status`、`size`、`vertical/responsive`、`contentPlacement`、`onUpdateCurrent`、`finishIcon/errorIcon` 和 `NativeStepSpec` 行；Events/Slots/Methods 继续保持 `onUpdateCurrent`、item content/extra/icon slots 与无 controller 的语义。
- 本轮更严格 demo branch 统计显示：`steps demos branch True`，专属 `listOf` 多卡粒度覆盖从 62/93 提升到 63/93，剩余 30 个还需要继续逐页对照 Naive/demoDesktop 收口：AutoComplete、Form、Mention、Radio、Slider、Switch、Upload、Calendar、Countdown、DataTable、Image、Log、Tree、InfiniteScroll、Heatmap、Affix、Anchor、BackTop、LoadingBar、Menu、Pagination、Tabs、Dialog、Message、Modal、Notification、Popselect、Layout、Split、Discrete。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`demo multi 63`、`steps demos branch True`、`missing Native identifiers 0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档完整化第二十二批记录

- 本轮继续按 Naive 官方常规 demo 顺序收口 `Pagination`。对照 `/mnt/code/project/github/naive-ui/src/pagination/demos/zhCN/index.demo-entry.md` 的 `basic`、`simple`、`slot`、`quick-jumper`、`size`、`size-picker`、`disabled`、`item-count`、`prev`、`prefix`、`page-size-option`、`display-order`，排除 `rtl-debug`，`CrossPlatformDocsApp` 现在为 `pagination` 提供 12 个专属 `CrossDocDemoSpec`：Basic、Simple、Page slot、Quick jumper、Size、Size picker、Disabled、Item count、Custom previous and next、Prefix and suffix、Page size options、Display order。
- 跨端示例复用 common API：`NativePagination`、`page/defaultPage`、`pageCount/itemCount`、`simple`、`pageSlot`、`showQuickJumper`、`goto`、`showSizePicker`、`pageSizes`、`NativePaginationSizeOption`、`disabled`、`prev/next`、`prefix/suffix`、`displayOrder` 和 `onUpdatePage/onUpdatePageSize`。示例使用 `NativeSpace(stretchCrossAxis = true)`，让 Auto responsive 在 Android/Web 窄宽下自然进入 compact/simple 或横向滚动状态。
- `Pagination` API 表补齐 `pageSize/defaultPageSize`、`NativePaginationSizeOption`、`disabled/size`、`displayOrder`、`showQuickJumpDropdown`；Slots 表新增 `goto`、`label`、`prev/next`、`prefix/suffix`，避免落回导航类泛化槽位说明。Naive 的 `select-props`、`scrollbar-props`、`to` 继续作为浏览器/浮层扩展能力，不在 Compose common 中新增假实现。
- 本轮更严格 demo branch 统计显示：`pagination demos branch True`，专属 `listOf` 多卡粒度覆盖从 63/93 提升到 64/93，剩余 29 个还需要继续逐页对照 Naive/demoDesktop 收口：AutoComplete、Form、Mention、Radio、Slider、Switch、Upload、Calendar、Countdown、DataTable、Image、Log、Tree、InfiniteScroll、Heatmap、Affix、Anchor、BackTop、LoadingBar、Menu、Tabs、Dialog、Message、Modal、Notification、Popselect、Layout、Split、Discrete。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`demo multi 64`、`pagination demos branch True`、`missing Native identifiers 0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档完整化第十八批记录

- 本轮继续按 Naive 官方常规 demo 顺序收口一个低风险展示组件：`Number Animation`。对照 `/mnt/code/project/github/naive-ui/src/number-animation/demos/zhCN/index.demo-entry.md` 的 `basic`、`precision`、`separator`、`intl`、`finish`，`CrossPlatformDocsApp` 现在为 `number-animation` 提供 5 个专属 `CrossDocDemoSpec`：Basic、Precision、Separator、Intl、Finish callback。
- 跨端示例复用 common API：`NativeStatistic`、`NativeNumberAnimation`、`rememberNativeNumberAnimationController()`、`controller.play()`、`precision`、`showSeparator`、`locale` 和 `onFinish`。Naive 的 `useMessage` 结束提示不搬桌面/宿主消息系统，Web/Android 文档用 inline `NativeAlert` 展示回调状态。
- `Number Animation` 的 API 表补齐 `active`、`showSeparator / locale`、`tabularNums`、`onFinish`，Methods / Formatting 表补 `formatNativeNumberAnimation()`。`duration` 默认值继续按当前 common 签名记录为 `2000`，不在跨端文档里伪造成 Naive demo-entry 表格的 `3000`。
- 概览示例代码也新增 `number-animation` 专属 snippet，避免落回数据展示类的表格兜底。当前仍不能声明全目标完成：大量复杂组件还需要继续逐页对照 Naive/demoDesktop 的常规示例数量、顺序、API 行和平台差异。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`multi 93`、`missing branches 0`、`remaining multi` 为空。
  - Native 类型硬漂移：`missing Native identifiers 0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档完整化第十七批记录

- 本轮开始把 cross-platform 示例数量与 Naive UI 官方 `demos/zhCN/index.demo-entry.md` 的 `demo` 代码块做对照。解析规则排除 `debug` / `rtl-debug`，只统计常规 demo；脚本暴露出 DataTable、DatePicker、Select、Tree、Input、Button、Carousel、Form、Tabs、Upload、Image、Menu 等大组件仍与 Naive 官方示例数量存在明显差距，后续要继续分批补齐。
- 先选择风险较低、Naive 官方常规示例只有 4 个的 `Virtual List` 收口。对照 `/mnt/code/project/github/naive-ui/src/virtual-list/demos/zhCN/index.demo-entry.md` 的 `basic`、`dynamic-size`、`scroll`、`keep-alive`，`CrossPlatformDocsApp` 现在为 `virtual-list` 提供 4 个专属 `CrossDocDemoSpec`：Basic、Dynamic size、Scroll methods、Keep state。
- `Virtual List` 的跨端示例全部使用 common API：`NativeVirtualList`、`rememberNativeVirtualListState()`、`itemResizable`、`defaultScrollKey`、`scrollToKey`、`scrollToIndex`、`scrollToBottom`。Naive `keep-alive` 的 DOM/Vue 语义在 Compose 中不伪造同名参数，而是通过把 `NativeVirtualListState` remember 在条件内容外来保留滚动位置。
- `Virtual List` API 表补齐 `defaultScrollIndex/defaultScrollKey`、`itemResizable/ignoreItemResize`、`paddingTop/paddingBottom`、`scrollbarTrigger`，与当前 common 签名和 Naive 官方 Props 对齐得更近。`NativeVirtualListState` Methods 表继续保留 scrollToIndex/scrollToKey/scrollToTop/Bottom。
- 本轮遇到并修复了 Web/Wasm 编译问题：新增示例使用 `Modifier.heightIn` 后补了 `heightIn` import；`NativeVirtualListState.scrollToKey` 在泛型签名下改用显式 `keyOf = { it }`，避免 trailing lambda 在 Wasm 编译中被误解析。
- 本批仍不是最终完成：Virtual List 已按 Naive 官方常规示例顺序收口，但大量复杂组件仍需要继续按 demo entry 数量、顺序、API 行和平台差异逐页补齐。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`multi 93`、`missing branches 0`、`remaining multi` 为空、`overlay refs 0`。
  - Native 类型硬漂移：`missing Native identifiers 0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档完整化第二十三批记录

- 本轮继续按 Naive 官方常规 demo 顺序收口导航组件 `Affix`、`Anchor`、`Menu`、`Tabs`。对照路径均使用当前可用的 `/mnt/code/project/github/naive-ui/src/<component>/demos/zhCN/index.demo-entry.md`。
- `Affix` 覆盖官方 `basic`、`position`：跨端示例使用显式 `ScrollState` + `NativeScrollbar` 作为 Compose 的 `listen-to` 替代，展示 `top/bottom/triggerTop/triggerBottom` 与 `NativeAffixPosition.Absolute`，避免在 Web/Android 文档卡片里使用窗口级 fixed 造成越界。
- `Anchor` 覆盖官方 `basic`、`ignore-gap`、`affix`、`scrollto`，排除 `max-height-debug`。示例继续坚持 Compose 语义：`NativeAnchorState` 注册 `NativeAnchorTarget`，`ignoreGap` 精确 active 区间，`affix = true` 复用同一滚动状态，`NativeAnchorController.scrollTo("#api")` 替代浏览器 hash / DOM scroll。
- `Menu` 按常规语义补齐 Horizontal、Select、Render label、Default expanded keys、Indent、Collapse、Inverted、Long label、Accordion、Router link、Customize field、Expand selected option、Show。跨端文档不新增 Vue 字段映射假 API，`children-field/key-field/label-field` 用“把业务数据映射为 `NativeMenuOption`”说明；路由示例使用 `NativeRouter`，`showOption()` 使用 `NativeMenuController`。
- `Tabs` 按官方常规示例补齐 Basic、Segment、Card、Flex label、Prefix、Size、Display directive、Addable、Before leave、No pane、Update bar manually、Bar width、Trigger、Placement。示例覆盖 `NativeTabPane`、`NativeTabsContent`、`NativeTabsDisplayDirective`、`addable/closable`、`beforeChange`、`indicatorVersion`、`barWidth`、`NativeTabsTrigger.Hover` 和四向 placement；文档明确 hover 只适合指针设备，click/tap 仍是移动端安全默认。
- 当前严格专属多卡统计从本轮开始前的 `demo multi 66/93` 提升到 `70/93`，剩余 23 个还未达到 desktop/Naive 同颗粒度：AutoComplete、Form、Mention、Radio、Slider、Switch、Upload、Calendar、Countdown、DataTable、Image、Log、Tree、InfiniteScroll、Heatmap、Dialog、Message、Modal、Notification、Popselect、Layout、Split、Discrete。早期记忆中 `multi 93` 属于泛化分支口径，不能作为最终完成依据。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`demo multi 70`、`missing branches 23`，`affix/anchor/menu/tabs` 均为专属 `listOf` 分支。
  - `git diff --check -- demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/shared/CrossPlatformDocsApp.kt`
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档完整化第二十四批记录

- 本轮继续按 Naive 官方常规 demo 顺序收口反馈和弹出选择组件 `Dialog`、`Message`、`Modal`、`Notification`、`Popselect`。对照路径均使用当前可用的 `/mnt/code/project/github/naive-ui/src/<component>/demos/zhCN/index.demo-entry.md`。
- `Dialog` 覆盖官方 `basic`、`async`、`use-component`、`mask`、`action`、`use-dialog-reactive-list`，排除 debug 示例。跨端示例分别展示受控 `NativeDialog`、异步关闭时 `loading` + `onPositiveClick = false`、内联 `NativeDialogCard`、mask/esc/closable 控制、header/body/action slots，以及 `NativeDiscreteHost` + `NativeDialogHostState` 的 useDialog 风格创建。
- `Message` 覆盖官方 11 个常规示例：Basic、Icon、Timing、Closable、Modify content、Manual close、Theme、Multiple line、Placement、Customize message、No icon。跨端文档采用 `NativeMessageHostState` + `NativeMessageViewport`，并展示 `NativeMessageReactive`、`NativeMessageDefaults`、`renderMessage` 和 bounded viewport；不使用浏览器全局 `$message` 或 DOM provider 假实现。
- `Modal` 覆盖官方 12 个常规示例：Basic、Content scrollable、Reactive、Controlled、Mask closable、Custom position、Preset card、Preset confirm、Confirm slots、Transform origin、Draggable、Mask visible。示例使用受控 `show/onUpdateShow`、`NativeModalHostState`、`NativeModalOptions`、`NativeModalPointerTracker` 和 `NativeModalPosition`；transform-origin 的鼠标来源在 touch-only 目标上按组件实现自然退化为稳定中心。
- `Notification` 覆盖官方 `basic`、`type`、`change-content`、`scrollable`、`closable`、`duration`、`max`、`placement`。跨端文档采用 `rememberNativeNotificationHostState()` + `NativeNotificationViewport`，展示 `NativeNotificationReactive`、`onBeforeClose`、`maxHeight/max` 和六向 placement。
- `Popselect` 覆盖官方 `basic`、`size`、`scrollable`、`multiple`、`slot`。示例复用 `NativeSelectOption` / `NativeSelectGroupOption`，展示 `value/onValueChange`、`values/onValuesChange`、`scrollable`、`header/action/empty` 和 `renderLabel`；多选仍显式传入 `value = null/onValueChange = {}`，符合当前 common 签名。
- 本轮新增 `FeedbackStage`、`MessageDemoStage`、`NotificationDemoStage` 这类仅限 `CrossPlatformDocsApp` 的文档 helper，用于把 Message/Notification/Discrete 的 viewport 限制在 demo 卡片内，避免 Web/Android 文档页默认弹层遮挡整页交互。
- 当前严格专属多卡统计从 `70/93` 提升到 `75/93`，剩余 18 个还未达到 desktop/Naive 同颗粒度：AutoComplete、Form、Mention、Radio、Slider、Switch、Upload、Calendar、Countdown、DataTable、Image、Log、Tree、InfiniteScroll、Heatmap、Layout、Split、Discrete。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`demo multi 75`、`missing branches 18`，`dialog/message/modal/notification/popselect` 均为专属 `listOf` 分支。
  - Native 类型硬漂移：`missing Native identifiers 0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档完整化第二十五批记录

- 本轮继续按 Naive 官方常规 demo 顺序收口布局/底座组件 `Layout`、`Split`、`Discrete`。对照路径均使用当前可用的 `/mnt/code/project/github/naive-ui/src/<component>/demos/zhCN/index.demo-entry.md`。
- `Layout` 覆盖官方 `basic`、`set-padding`、`embedded`、`border`、`absolute`、`scrollbar`、`collapse`、`collapse-right`、`inverted`、`show-sider-content`、`scroll-to`，排除 `keep-alive-debug`。跨端示例使用 `NativeLayout`、`NativeLayoutHeader/Footer/Content/Sider`、`NativeLayoutScrollbarMode.Custom`、`NativeLayoutSiderTrigger`、`NativeLayoutSiderPosition.Right` 和 `NativeLayoutScrollController`；Naive 的 CSS absolute / content-style 语义在 Compose 中说明为 bounded parent / Modifier 与显式 padding。
- `Split` 覆盖官方 `basic`、`vertical`、`nest`、`event`、`slot`、`controlled`、`pixel-value`。跨端示例使用 `NativeSplitDirection.Vertical`、`NativeSplitValue.Ratio/Px`、`resizeTrigger` slot、`onDragStart/onDragMove/onDragEnd`、`size/onUpdateSize` 和固定高度容器；DOM event 参数不搬进 common API，事件回调报告当前 `NativeSplitValue`。
- `Discrete` 覆盖官方 `basic`。跨端示例使用 `rememberNativeDiscreteApi()` + `NativeDiscreteHost`，展示 Message、Dialog、Notification、LoadingBar 和 Compose 扩展 Modal；文档语义保持“host 由应用拥有”，不使用浏览器全局 `$message` 或桌面宿主假能力。
- 本轮新增 `LayoutDemoFrame`、`LayoutCenterText`、`SplitPane`、`splitValueLabel` 作为 `CrossPlatformDocsApp` 内部 demo helper。所有 Layout/Split 示例都固定在有界高度内，避免 Web/Android 文档页在窄屏和嵌套滚动下外溢。
- 当前严格专属多卡统计从 `75/93` 提升到 `78/93`，剩余 15 个还未达到 desktop/Naive 同颗粒度：AutoComplete、Form、Mention、Radio、Slider、Switch、Upload、Calendar、Countdown、DataTable、Image、Log、Tree、InfiniteScroll、Heatmap。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`demo multi 78`、`missing branches 15`，`layout/split/discrete` 均为专属 `listOf` 分支。
  - Native 类型硬漂移：`missing Native identifiers 0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档完整化第二十六批记录

- 本轮收口第 25 批剩余 15 个跨端文档缺口：`Auto Complete`、`Form`、`Mention`、`Radio`、`Slider`、`Switch`、`Upload`、`Calendar`、`Countdown`、`Data Table`、`Image`、`Log`、`Tree`、`Infinite Scroll`、`Heatmap`。`CrossPlatformDocsApp` 的严格专属多卡统计已达到 `catalog 93`、`demo multi 93`、`missing branches 0`，不再存在只落回单卡兜底的桌面菜单组件。
- 对照 Naive 路径使用当前可用的 `/mnt/code/project/github/naive-ui/src/<component>/demos/zhCN/index.demo-entry.md` 与相邻 demo 文件；`Calendar` 官方常规示例只有 `basic`，跨端文档额外补了 header/cell、controlled/disabled 这类 Compose 常用入口。`Countdown` 覆盖 `basic`、`precision`、`render`、`reset`，排除 `finish-debug`。
- 录入组件补齐重点：
  - `AutoComplete` 覆盖 basic、size/status、group/render、append/blur/clear selection behavior。
  - `Form` 覆盖 top、inline、left label、validation/renderFeedback、disabled inheritance。
  - `Mention` 覆盖 basic、textarea/autosize、multi prefix、renderLabel/status/empty。
  - `Radio` 覆盖 basic、group、button group、size/disabled。
  - `Slider` 覆盖 basic、marks/tooltip、range/vertical/reverse、disabled/custom thumb。
  - `Switch` 覆盖 basic、size/content、自定义 value/railStyle、icon/shape/loading。
  - `Upload` 覆盖 basic、default files/status、dragger、image-card、controlled callbacks；真实网络请求、目录递归和下载保存仍按平台 bridge 限制记录，不在 common demo 里伪造。
- 数据展示和媒体组件补齐重点：
  - `DataTable` 覆盖 basic、sort/filter、selection/expand、pagination/virtual scroll、render/summary，所有宽表都包横向滚动，避免 Web/Android 文档卡片外溢。
  - `Image` 覆盖 basic、objectFit/fallback/error、preview group、manual preview/custom toolbar、lazy viewport。
  - `Log` 覆盖 size、event/scroll controller、language highlight、loading、auto-bottom。
  - `Tree` 覆盖 basic、multiple/checkable、filter/render slots、showLine/virtual、async/disabled。
  - `InfiniteScroll` 覆盖 basic 和 chat/lazy trigger，并修正 API 表：common 签名使用 `hasMore`，不是 Naive/早期文档里的 `disabled`。
  - `Heatmap` 覆盖 basic、themes、custom colors、slots/tooltip。
- 当前 Android/Web 支持清单口径：桌面菜单内 93 个组件均有跨端文档页和可编译示例；不支持项只列在 `unsupportedOutsideDesktopMenu`，包括未纳入组件库的 `Equation` 和桌面宿主能力 `Desktop tray / jpackage host controls`。平台差异以 `limited` 形式保留在组件页，例如 Upload、Image、Date/Time、Table/DataTable、InfiniteScroll、VirtualList、Affix/Anchor 等，不隐藏也不冒充完全等价。
- 本轮验证通过：
  - 静态清单：`catalog 93`、`demo multi 93`、`missing branches 0`、`remaining` 为空。
  - Native 类型硬漂移：`missing Native identifiers 0`。
  - 尾随空白：`CrossPlatformDocsApp.kt` 与 `docs/DEVELOPMENT_MEMORY.md` 均为 `0`。
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-09 v3 Android/Web 文档壳对齐与 i18n 记录

- `webDemo` 与 `androidDemo` 入口已从早期轻量冒烟页 `CrossPlatformDemoApp` 切换到完整 `CrossPlatformDocsApp`。以后 Web/Android demo 默认展示 93 个桌面菜单组件的跨端文档，而不是少量能力演示。
- `CrossPlatformDocsApp` 新增轻量 demo locale：默认 `zh-CN`，顶部按钮可切到英文；同时把 `NativeTheme(config = NativeConfig(locale = ...))` 接入对应 `NativeLocale`，让 NativeUI 组件默认文案跟随 demo 语言。跨端文档壳层、菜单、状态标签、章节标题、API 表头、空状态、平台能力和 demo 标题/说明都走该 locale。
- 共享文档壳对齐 desktop demo 的结构：顶部栏包含 logo、概览/组件、搜索占位、语言、浅/深色、Gitee、平台和版本；`>= 1200.dp` 展示左侧 `NativeMenu` 组件目录，窄屏折入 `NativeDrawer`；组件页 `>= 900.dp` 展示右侧 section 导航；正文不再用一张外层大卡包住全部内容，改为 page header + section + demo card/API section。
- demo card 布局对齐桌面文档：内容宽度 `>= 960.dp` 时双列，否则单列；示例代码改为卡片 header extra 的“查看代码/隐藏代码”按钮展开，避免旧版 `NativeCollapse` 行在 Web/Android 文档里显得像额外示例内容。
- Web/Wasm 中文方块问题不是 i18n 字符串缺失，而是 Skiko/Wasm 默认字体没有 CJK fallback。`demoShared` 新增 `composeResources/font/droid_sans_fallback_full.ttf`，`CrossPlatformDocsApp` 在 demo 文档范围内用 Material typography 注入该字体。不要把这套 demo 字体上移到 `nativeui` 库本体，避免组件依赖包被 CJK 字体撑大；也不要在 `webDemo` 静态资源里再放一份重复字体。
- 验证结果：
  - `bash ./gradlew :demoShared:compileKotlinMetadata --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - 使用本地静态服务打开 `webDemo/build/dist/wasmJs/developmentExecutable`：1280 宽下可见顶部栏、左侧 `NativeMenu`、组件页右侧导航和中文文案；603 宽下可见移动式二级栏、目录抽屉、单列组件页，选择组件后抽屉会关闭。

## 2026-07-10 v3 三端完整文档统一记录

- `desktopDemo`、`androidDemo`、`webDemo` 现在统一复用 `demoShared/commonMain` 中的真实 `RebuiltApp`、全部组件文档页、路由、API 表、示例代码和中英文资源。以后修改组件文档只维护这一套页面，不再建立独立的 Web/Android catalog 或缩水文档框架。
- 早期 17,316 行的 `shared/CrossPlatformDocsApp.kt` 与 `shared/CrossPlatformDemoApp.kt` 已删除。三端公共入口为 `NativeUiDemoApp()`；Desktop 宿主继续保留启动页、托盘、窗口控制和同步启动错误展示，Android/Web 只通过平台 bridge 注入外链、通知、文件、日期和图片等宿主能力。
- `DemoI18n` 与 `NativeLocale.demoMessage()` 是 `demoShared` 提供给独立宿主模块的集成 API，不能标记为 `internal`；页面内部的 `demoText`、page key 和 source-key helper 继续保持模块内可见。
- demo i18n 由 Compose Resources 读取 `nativeui` 与 demo 的 zh-CN/en-US JSON，再通过 `NativeI18nRegistry.registerJson()` 注册；不要在 Android/Web 入口复制 JSON 或重新实现 locale catalog。
- 完整 Web 文档进入 Wasm executable 后，2 GiB Gradle 堆可能在最终链接阶段触发 `OutOfMemoryError`。当前 `gradle.properties` 使用 `org.gradle.jvmargs=-Xmx6144M` 与 `kotlin.daemon.jvmargs=-Xmx4096M`，验证时建议 `--max-workers=1`。
- Upload 文档的平台说明必须按真实 bridge 能力维护：Android 安装 `NativeAndroidUploadBridge` 后支持文件选择、打开和保存，Web 支持浏览器文件选择、打开和下载；Android/Web 不支持“打开所在目录”。`nativeUploadDefaultFileDialog()` 只是同步兼容入口，组件默认触发器在异步平台走内置 bridge。
- Upload 的“平台文件选择”demo 不应显式传入 `nativeUploadDefaultFileDialog()`；该同步兼容函数在 Android/Web 返回 `null`，会绕过组件内置异步选择桥。demo 保持 `fileDialog = null` 才能让 Desktop、Android 和 Web 各自走默认平台实现。
- 原 `demo` 模块的 `DemoI18nParityTest` 与 `HeatmapDocPageTest` 已迁到 `demoShared/desktopTest`。i18n parity 测试扫描 `demoShared/commonMain` 的 `demoText` / `demoStaticText` 字面量并校验两份 JSON，后续移动资源或页面时必须同步更新测试路径。
- 本轮构建验证：
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :demoShared:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-10 Web CJK 字体恢复记录

- 三端统一到真实 `RebuiltApp` 后，早期 `CrossPlatformDocsApp` 中仅作用于 Android/Web 文档壳的 CJK Typography 注入被一并删除，导致 Web/Skiko 使用内置有限字形字体，中文显示为缺字方框；JSON/i18n 和字体资源本身均正常。
- Naive UI 的 `_styles/common/_common.ts` 使用 `system-ui` 等系统字体栈，`_styles/global/index.cssr.ts` 把它应用到 body，Input 的 input/textarea 再显式 `font-family: inherit`。Compose 侧应保持“应用提供字体、组件继承”的语义，而不是把 demo CJK 字体硬编码进组件库。
- `demoShared` 的 `DemoTypography` 负责把 `droid_sans_fallback_full.ttf` 注入 Material Typography 和根 `LocalTextStyle`，并只由 `NativeUiDemoApp` 的 Android/Web 宿主使用。字体继续留在 demo 模块，不能上移到 `nativeui` 发布包。
- 组件若显式传入 `TextStyle.Default` 会截断应用字体继承链。`NativeEllipsis.style` 默认值改为 `LocalTextStyle.current`，菜单等复用 Ellipsis 的组件因此继承应用字体；API 文档必须同步该默认值。
- 输入底座 `NativeTextField` 的正文和计数样式基于 `MaterialTheme.typography` merge，确保应用自定义字体能够进入 BasicTextField，同时保留 NativeUI 自己的字号、颜色、行高和对齐。
- Web distribution 中字体资源以 `font/ttf` 正常返回，Wasm 业务产物包含 `DemoTypography`、字体资源标识和资源路径；字体 cmap 覆盖 `4e00-9fa5` CJK Unified Ideographs。
- 本轮验证通过：
  - `bash ./gradlew :nativeui:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :demoShared:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :desktopDemo:compileKotlinDesktop --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Codex 内置浏览器重新加载完整 57 MiB 业务 Wasm 时页面进程崩溃，未能在该浏览器内补截图；这属于本次人工验收限制，不影响构建与资源链验证。用户侧浏览器需要强制刷新以清除旧 Wasm 缓存后复核视觉结果。

## 2026-07-10 Desktop demo i18n 资源迁移修复

- 完整文档迁入 `demoShared` 后，Desktop 启动仍调用旧 `DemoI18n.load()`，按 `demo/i18n/*.json` 的普通 classpath 路径读取；实际资源已迁到 Compose Resources 的 `files/demo/i18n/*.json`，因此 Desktop 编译成功但运行时启动失败。
- Desktop、Android、Web 统一使用 suspend `DemoI18n.loadBundled()`；该入口一次注册 NativeUI 与 demo 的 zh-CN/en-US 四份语言包。旧同步 classpath loader 已删除，避免后续再次绕过 Compose Resources。
- 模块迁移后 `desktopDemo/build/libs/desktopDemo-desktop.jar` 曾残留旧 `DemoI18n.class` 和旧语言包，必须执行 `:desktopDemo:clean` 后重新构建，不能只依赖增量编译判断资源迁移是否完成。
- `DemoBundledI18nTest` 在 Desktop 测试运行时真实读取四份 Compose Resources，并校验 `loaded == 4`，用于捕获“源码路径正确但运行时资源未打包”的回归。
- 旧 `desktopDemo/src/desktopTest` 的 i18n parity 测试副本已经删除；唯一测试保留在 `demoShared/desktopTest`，扫描 `demoShared/commonMain` 页面和新语言包目录。

## 2026-07-10 Android demo 系统栏与移动菜单 i18n 修复

- Android demo 不是沉浸式全屏应用；状态栏和手势导航栏保留属于正常系统 UI。由于 `targetSdk = 36` 的 edge-to-edge 行为，宿主必须显式调用 `enableEdgeToEdge()`，并在 Compose 根布局应用 `WindowInsets.safeDrawing`，否则正文或底部交互可能绘制到系统栏下面。这是 window inset 问题，不是文档页固定高度问题。
- `MainActivity` 通过 `NativeUiDemoApp.onDarkThemeChanged` 同步 `SystemBarStyle`，切换浅色、深色或跟随系统主题时，状态栏和导航栏图标明暗会跟随 demo 主题；系统栏背景保持透明，由安全区内的应用背景自然衔接。
- 主题 body 背景必须先铺满整个 Android window，再只对正文层应用 `WindowInsets.safeDrawing`。若把 inset padding 放在主题背景外层，深色模式下透明系统栏会露出宿主的浅色 `windowBackground`，导致浅色系统栏图标对比度不足；Android 宿主通过 `NativeUiDemoApp(contentModifier = ...)` 注入安全区修饰符。
- 移动端目录弹层中的主题/语言 segmented tabs 不应直接使用无 fallback 的 `NativeLocale.t()`。如果资源尚未刷新或宿主拿到旧 bundle，该入口会把 `demo.theme.*` / `demo.language.*` key 直接显示出来；统一改用 `demoMessage(..., fallback = ...)`，与桌面顶部工具栏保持相同容错语义。
- `DemoBundledI18nTest` 除了校验四份 Compose Resources 加载成功，还必须断言主题与语言关键文案，并用空 bundle 验证五个移动控制标签会返回可读 fallback，避免语言包 key 漂移或资源未刷新时再次泄漏内部 key。
- 本轮验证：
  - `bash ./gradlew :demoShared:desktopTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash ./gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - 在 `SM_S9280` 上覆盖安装并冷启动，`topResumedActivity` 为 Android demo、进程存活且 crash buffer 为空；实机截图确认顶部状态栏与底部手势区均位于安全区外。

## 2026-07-11 AutoComplete i18n 门禁与触屏弹层触发修复

- `DemoI18nParityTest` 不能只扫描直接 `demoText("...")` / `demoStaticText("...")` 调用。`DocDemoCardSpec` 及其页面 helper、`DocPageHeader`、`DocSection`、`DocApiSection`、`DocApiRow` 和 `demoCardsSection` 都会把源文案间接交给 `demoText`；扫描器现在按 Kotlin 括号层级读取这些调用，并先屏蔽三引号示例代码与注释，避免把代码展示里的字符串误判为运行时文案。
- 历史间接文案仍有较多 zh-CN/en-US hash key 债务，暂不能把两份 JSON 的完整 key 集合直接收紧为零缺口。门禁对直接调用继续要求零缺口，对间接缺口记录数量与 SHA-256 指纹；任何新增、删除或替换都会失败并要求人工复核，后续逐页迁移显式 key 时同步更新基线。
- AutoComplete 九个示例按 Naive UI `basic / size / group / custom-input / after-select / show-options-by-value / customized-rendering / status / append` 顺序保留，并迁到 `demo.autoComplete.demos.*` 显式中英文 key。完整 Props/Events/模型/Compose 差异说明迁到 `demo.autoComplete.api.*`，`DemoBundledI18nTest` 校验所有示例与 API key，避免英文页回退中文。
- Naive Tooltip、Popover、Dropdown、Popselect 默认 `hover`；Compose 侧在有鼠标悬浮能力的 Desktop/Web 保持该默认。Android 或 touch-only Web 的 `LocalNativePlatformInfo.capabilities.supportsMouseHover = false` 时，Tooltip/Popover/Dropdown 会把请求的 Hover 解析为 Click，Popselect 和 Menu 弹出子菜单通过复用底座获得相同行为；显式 Click、Focus、Manual 不变。
- Wasm 的 `supportsMouseHover` 不能永久写死为 true；浏览器启动时使用 `matchMedia('(any-hover: hover) and (any-pointer: fine)')` 判断，兼顾触屏设备和带鼠标的混合设备。纯函数测试覆盖三类 trigger fallback，API 文档和 `docs/AI_USAGE_GUIDE.md` 必须说明这项跨端差异。
- 本轮验证通过：
  - `bash gradlew :nativeui:desktopTest --rerun-tasks --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `CHROME_BIN=$HOME/.cache/ms-playwright/chromium-1228/chrome-linux64/chrome bash gradlew :nativeui:wasmJsBrowserTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash gradlew :demoShared:desktopTest --rerun-tasks --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash gradlew :webDemo:wasmJsBrowserDevelopmentExecutableDistribution --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
- Web development distribution 可由 `python3 -m http.server 8765 --directory webDemo/build/dist/wasmJs/developmentExecutable` 提供。Codex 内置浏览器加载完整 57 MiB 业务 Wasm 时仍可能卡在画布初始化；真实 Chromium 的 NativeUI Wasm 浏览器测试和 Webpack distribution 均成功，这一限制不能替代用户浏览器中的最终视觉复核。

## 2026-07-11 Android/Web IANA 时区底座修复

- Naive Time 与 TimePicker 的 `time-zone` 使用 IANA 时区；Compose common API 已有 `timeZone`，但 Android/Wasm 之前仍按 UTC fallback 格式化和换算，属于参数语义未实现。Heatmap 的 `NativeHeatmapZoneId` 也只保存 id 而不影响日期边界，DatePicker 则把时间戳固定按 UTC 拆字段。
- Android 的跨端日期字段转换统一使用 `Calendar` / `TimeZone`，保持 minSdk 24 兼容，不引入仅 API 26 可用的 `java.time` 依赖。`null` 使用设备系统时区，合法 IANA id 使用指定时区，无效 id 与 Desktop 一样退回系统时区。
- Wasm 的日期字段转换统一使用 `Intl.DateTimeFormat('en-US-u-ca-gregory-nu-latn', { timeZone, ... }).formatToParts()`，确保 Gregorian 日历和拉丁数字；本地日期字段转时间戳使用迭代时区偏移算法，正常时间、DST 重复时间和 DST 跳过时间都选择最接近平台 `ZonedDateTime` 的结果。
- `NativeTime` 现在三端都按 `timeZone` 格式化；`NativeTimePicker` 的时间戳到时分秒、时分秒回写时间戳、格式化值和解析值都按该时区；`NativeDatePicker` 在三端按当前平台系统时区处理时间戳；`NativeHeatmap` 在三端按 `zoneId` 计算日期和当地日开始时间。
- 公共 `NativeTimeZoneRuntimeTest` 使用 epoch `0` 验证 `Asia/Shanghai` 为 `1970-01-01 08:00:00`、`America/New_York` 为 `1969-12-31 19:00:00`，并验证 TimePicker 往返和 Heatmap 两个时区的日期/日边界。该测试同时进入 Desktop 与真实 Chromium Wasm 浏览器测试。
- Time、TimePicker、DatePicker、Heatmap demo API 文案与 `docs/AI_USAGE_GUIDE.md` 已撤销旧 UTC fallback 说明；后续不能再把 Android/Web 时区写成 limited，除非发现具体 IANA 数据或 DST 边界差异并有可复现用例。
- 本轮验证通过：
  - `bash gradlew :nativeui:desktopTest --rerun-tasks --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `CHROME_BIN=$HOME/.cache/ms-playwright/chromium-1228/chrome-linux64/chrome bash gradlew :nativeui:wasmJsBrowserTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash gradlew :androidDemo:assembleDebug --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
  - `bash gradlew :demoShared:desktopTest --tests xyz.labmem.compose.nativeui.demo.DemoI18nParityTest --tests xyz.labmem.compose.nativeui.demo.DemoBundledI18nTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`

## 2026-07-11 InputNumber 三端十进制舍入统一

- Naive UI 的 InputNumber 格式化和步进使用 JavaScript `Number.toFixed()`；Compose 侧此前 Desktop 使用 `BigDecimal.valueOf(...).setScale(HALF_UP)`，Android/Web 回退却使用 `kotlin.math.round(value * scale)`，在 `.5` 边界会出现 ties-to-even 与跨端不一致。
- `NativeInputNumberFormat` 现在以公共十进制字符串算法实现固定精度格式化和数值舍入，Desktop、Android、Web/Wasm 的 actual 都复用同一实现。舍入规则为十进制 `HALF_UP`，覆盖负数、跨整数进位、科学计数法、大整数、补零和负零；`1.005` 在 `precision = 2` 时三端均为 `1.01`。
- `precision` 安全限制到 JavaScript `toFixed()` 的有效区间 `0..100`，避免异常精度造成无界字符串分配。未指定精度时继续输出非科学计数法的 plain string 并裁掉尾随零。
- 公共 `NativeInputNumberFormatTest` 同时进入 Desktop 与真实 Chromium Wasm 浏览器测试。InputNumber demo 的精度说明/API 行使用显式中英文 key，`docs/AI_USAGE_GUIDE.md` 补齐原先遗漏的 `parse` / `format` 参数、受控示例和三端舍入差异说明。
- InputNumber 显式 key 迁移后，间接 i18n 债务基线为 zh-CN `475 / 31d965460519bea920ae46fee24c79a8176443ef26ee3b4d1a46c7a09cca523f`；en-US 保持 `355 / ce8f5db7c3fa4c840d12aeb329e15ae4d89a59636dc00c82db90f4f485c99942`。
- 本批验证通过：`:nativeui:desktopTest`、`:nativeui:wasmJsBrowserTest`、`:demoShared:desktopTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。

## 2026-07-11 NumberAnimation 三端格式化统一

- NumberAnimation 此前也有与 InputNumber 相同的分叉：Desktop 使用 `BigDecimal + NumberFormat`，Android/Web fallback 使用 `roundToLong()`、精度最多 15 位，超过 Long 范围的大数退回科学计数法；`locale = null` 在非 Desktop 也没有真正读取系统 locale。
- 固定十进制 `HALF_UP`、科学计数法展开、跨整数进位和 `0..100` 精度限制已抽成内部共享底座，InputNumber 与 NumberAnimation 复用同一实现。NumberAnimation 的三端 actual 只负责取得 locale 分组符与小数符，再由 common 逻辑完成 plain string 和分组，因此 `1.005`、负数、大数和尾零结果一致。
- Desktop/Android 使用 `DecimalFormatSymbols`，Web/Wasm 使用 `Intl.NumberFormat.formatToParts()`；`locale = null` 均使用平台系统 locale，无效 Web locale 会回退浏览器默认。平台 locale 数据版本仍可能让法语/俄语分组空白字符的具体 Unicode 形式不同。
- locale symbols 按解析后的 locale 缓存，避免数字动画每帧重复构造 `DecimalFormatSymbols` / `Intl.NumberFormat`；格式化同时保留 locale 的数字字形与负号，不只替换分组符和小数符。
- 新增公共 `NativeNumberAnimationFormatTest`，覆盖美式/德式分隔符、十进制舍入、负零、`1e20` 大数分组与 100 位精度；demo API/i18n 与 `docs/AI_USAGE_GUIDE.md` 同步真实三端语义。
- 本批验证通过：`:nativeui:desktopTest`、`:nativeui:wasmJsBrowserTest`、`:demoShared:desktopTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。

## 2026-07-11 Input 字素计数三端统一

- `NativeTextField` / `NativeTextArea` 的 `countGraphemes` 会同时影响 `showCount` 与 `maxLength`。默认未传时仍按 code point 计数；推荐需要用户感知字符语义时传 `::countNativeGraphemes`，这与 Naive UI 允许注入 `count-graphemes` 的 API 语义一致，但 Compose 库直接提供跨平台 helper，不要求业务再引入 grapheme-splitter。
- Desktop 原先使用 JDK `Pattern("\\X")`，会按较旧 Unicode 规则把部分 Indic conjunct 拆开；现改为项目已有 ICU4J 的 `BreakIterator`。Android 使用 API 24 起可用的 `android.icu.text.BreakIterator`，两端都用 ThreadLocal 缓存可变 iterator，避免每次输入重新构造。
- Web/Wasm 优先使用缓存的 `Intl.Segmenter(undefined, { granularity: 'grapheme' })`；旧浏览器 fallback 补齐 CRLF、地区旗帜、emoji 肤色修饰、variation selector、emoji tag 与 ZWJ 序列。现代浏览器由原生 Unicode segmenter 处理 Hangul、Indic 和后续 Unicode 规则。
- 新增公共 `NativeGraphemeCounterTest`，覆盖空串/ASCII、组合音标、CRLF、地区旗帜、肤色 emoji、family ZWJ、keycap、Hangul Jamo 与 Devanagari conjunct，并同时进入 Desktop 与真实 Chromium Wasm 测试。
- Input 的 grapheme demo、API 行和说明迁到 `demo.pages.input.*` 显式中英文 key；`docs/AI_USAGE_GUIDE.md` 增加 `countNativeGraphemes` API、三端实现说明与 TextArea 示例。
- 本批验证通过：`:nativeui:desktopTest`、`:nativeui:wasmJsBrowserTest`、`:demoShared:desktopTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`、JSON 校验与 `git diff --check`；Web 最终 bundle 已确认包含 `Intl.Segmenter` 和缓存键。
- 当前 `adb devices -l` 为空，Android ICU 路径已通过 minSdk 24 编译与 APK 打包，但本批未能补 Android 实机输入行为截图；后续有设备时应以旗帜、肤色 emoji、family ZWJ 与 Indic conjunct 做一次真机计数复核。

## 2026-07-11 弹层平台阴影统一

- Naive UI 的 Drawer 与 Modal light theme 使用 common `boxShadow3`，Popover 使用更轻的 `boxShadow2`；Tooltip、Popconfirm、Popselect、Dropdown 等共享 Popover 面板底座，因此跟随 Popover 阴影映射。
- Desktop 原有三层 Skia blur 作为精确度基线。Web/Wasm 的 Drawer、Modal 现改用同一组三层缓存 Skia panel shadow，Popover-family 改用对应的三层轻阴影；`drawWithCache` 缓存几何、颜色与 `MaskFilter`，绘制时复用单个显式关闭的 Skia `Paint`，避免每帧重新构造阴影层。
- Android 仍使用 Compose 平台 elevation 作为近似，因为 Android 的平台 shadow 不提供 Web box-shadow 等价的多层 spread/blur 控制；fallback 现在把组件 token 的 `boxShadow` 同时传给 `ambientColor` 与 `spotColor`，不再忽略主题阴影色。
- Modal Popup 保留 `56.dp` 阴影安全区，Popover 保留 `42.dp`；Drawer 是贴边面板，`NativeDrawerPopupShadowInset` 继续为 `0.dp`，不能为了复用 Modal 布局而给四边增加空隙。
- Popover、Drawer、Modal API 表、zh-CN/en-US demo i18n、`DemoBundledI18nTest` 与 `docs/AI_USAGE_GUIDE.md` 已同步平台差异。间接 i18n 债务指纹保持 zh-CN `475 / 31d965460519bea920ae46fee24c79a8176443ef26ee3b4d1a46c7a09cca523f`、en-US `355 / ce8f5db7c3fa4c840d12aeb329e15ae4d89a59636dc00c82db90f4f485c99942`。
- 本批验证通过：JSON 解析、相关文件 `git diff --check`、`:nativeui:desktopTest`、`:demoShared:desktopTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。
- `http://localhost:8765/` 指向最新 Web development distribution，内置浏览器确认 1280x720 Compose canvas 已创建且无应用 error 日志，但可访问树停在 `Loading NativeUI docs`，GPU 截图接口也超时，因此本批没有页面截图级阴影复核。`adb devices -l` 同样为空，Android 只有编译/APK 证据；后续有正常 Web 画布或 Android 设备时再补视觉比较。

## 2026-07-11 三端指针光标语义统一

- Naive UI 对 disabled 控件使用 `cursor: not-allowed`，Modal 拖拽区使用 `move`，Drawer/Split resize trigger 按方向使用 `ew-resize` / `ns-resize`。NativeUI 的 common 组件已统一通过 `NativePointerIcons` 使用这些语义，但 Android/Web actual 此前四种图标全部返回 `PointerIcon.Default`，导致外接鼠标和 Web 上没有可发现的拖拽/禁用提示。
- Compose Web 1.11 已提供实验性 `PointerIcon.fromKeyword()`，Wasm actual 现在分别使用 `not-allowed`、`move`、`ns-resize`、`ew-resize`。这些值由 Compose pointer icon service 写入浏览器 cursor，不需要下游应用添加 DOM/CSS workaround。
- Android Compose 提供 `PointerIcon(Int)`，minSdk 24 已包含对应系统类型；Android actual 现在使用 `TYPE_NO_DROP`、`TYPE_ALL_SCROLL`、`TYPE_VERTICAL_DOUBLE_ARROW`、`TYPE_HORIZONTAL_DOUBLE_ARROW`。纯触控设备不会出现 hover 光标，但同一 pointer input / draggable 行为保持不变；连接鼠标或触控板时会显示系统指针。
- 新增公共 `NativePointerIconsTest`，保证 move/resize 不再等于默认箭头并固定 clickable helper 的 Hand/Disabled 路由；Wasm 专项 `NativePointerIconsWasmTest` 精确断言四个 CSS keyword。Split、Drawer、Modal demo API 和双语 i18n 已同步，`docs/AI_USAGE_GUIDE.md` 为 Split 补充了受控状态示例、Ratio/Px 选择、有界容器要求、键盘/鼠标/触控行为和三端指针差异。
- 本批验证通过：`:nativeui:desktopTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、Android 专项 `:nativeui:testAndroidHostTest --tests xyz.labmem.compose.nativeui.components.NativePointerIconsTest`、`:demoShared:desktopTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`、JSON 校验。最终业务 Wasm 已确认包含 `not-allowed`、`ns-resize`、`ew-resize` 和文档中的 `all-scroll` 字符串。
- Android host 全量测试当前仍有 5 个既有失败：3 个 `NativeGraphemeCounterTest` 会触发本地 JVM 的 `android.icu` stub 异常，2 个 `NativeConfigTest` 为 host i18n 断言差异。本批专项指针测试单独运行通过；不要把这 5 个历史 host 限制归因到 PointerIcon 改动。

## 2026-07-11 Android ColorPicker 原生选择器桥接

- Naive ColorPicker 的 `show-preview` 会在点击预览色块时调用浏览器原生 color picker。NativeUI Desktop 已使用 `JColorChooser`，Web/Wasm 已使用隐藏的 `input[type=color]`，但 Android actual 之前立即回调 `null`，导致相同 common API 在 Android 上没有任何效果。
- Android 新增 `NativeAndroidColorPickerBridge(context)` 与可卸载的 `NativeAndroidColorPickerHandle`。宿主应传 Activity context；bridge 使用弱引用保存 Activity，Activity 重建后再次安装会替换旧引用，避免长期持有销毁的页面。
- Android chooser 使用平台 `AlertDialog`、三个原生 RGB `SeekBar`、实时颜色预览以及系统本地化的确认/取消按钮，不引入 appcompat 或第三方颜色选择依赖。没有安装 bridge、context 不是 Activity、Activity 已 finishing/destroyed 或创建对话框失败时统一回调 `null`，common ColorPicker 保持原值。
- Desktop `JColorChooser`、Web `<input type=color>` 和 Android dialog 都只返回 RGB。`NativeColorPicker` common 层会保留当前 alpha，再按当前 `NativeColorPickerMode` 重新格式化，因此 `showAlpha=true` 时从原生 chooser 返回不会意外把透明度重置为 1。
- `androidDemo.MainActivity` 已默认安装 ColorPicker bridge。ColorPicker demo API/i18n 新增平台与宿主设置区；`docs/AI_USAGE_GUIDE.md` 增加受控示例、mode 输出规则、`showPreview` 三端行为、alpha 语义和 Android Activity 安装代码，并从平台表撤销“Android native color picker fallback”旧说明。
- 本批验证通过：`:nativeui:desktopTest`、`:demoShared:desktopTest`、`:nativeui:wasmJsBrowserTest`、`:nativeui:compileAndroidMain`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`、JSON 与 i18n 指纹校验。当前 `adb devices -l` 为空，Android 原生对话框只有编译和 APK 打包证据，尚未完成真机 RGB 拖动、确认、取消和 Activity 重建验证。

## 2026-07-11 AI_USAGE_GUIDE 源码覆盖审计基线

- `docs/AI_USAGE_GUIDE.md` 之前只有少量 Essential Examples，大部分 API Index 仍是签名清单，无法量化“所有组件 API、用法、示例”目标还差多少。新增 `AiUsageGuideCoverageTest`，直接扫描 `nativeui/src/commonMain/.../components` 的全部 Kotlin 文件，不再只扫描文件名以 `Native` 开头的文件。
- API 覆盖使用独立标识符匹配，`rememberNativeAnchorController()` 不会被误当成已经解释了 `NativeAnchorController` 类型；当前扫描到 547 个公开顶层 `Native*` class/object/enum/sealed/data class/function，仍有 74 个没有在指南中独立出现。缺口指纹为 `74 / 0e0ed187f31c45c07c4ab7e8091675feb5bc2005c52087824747469ed7d4e36f`。
- 示例覆盖只读取 fenced `kotlin` 代码块，并要求公开 `Native*` 函数以独立调用标识符出现；当前扫描到 153 个公开函数，仍有 137 个没有 Kotlin 示例。缺口指纹为 `137 / 7f69c14f91f9f9085fab5d43c9651cb22fe0be26faaa4973958ae52afa4be73e`。
- Image 章节本批新增单图 controller 示例与受控 `NativeImageGroup` 示例，明确 `show/current` 必须回写、child source 自动收集、placeholder/error slot 和 Android bridge 下载边界。平台表同时撤销不存在的“Image sharing fallback”说法：NativeUI 没有内置 share action，下游需要通过 `renderToolbar` 与自己的平台分享 Intent 扩展，不能把未公开能力写成 fallback。
- 覆盖测试是回归闸门，不是语义正确性证明。后续每批仍需阅读真实组件签名、状态机、Naive 参考和平台 actual；补齐 API 或示例后应审核缺口集合再更新指纹，不能只为了让测试变绿修改数字。
- 本批验证通过：`bash gradlew :demoShared:desktopTest --tests xyz.labmem.compose.nativeui.demo.AiUsageGuideCoverageTest --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`。

## 2026-07-11 AI_USAGE_GUIDE 通用组件示例第一批

- 本批按本地 Naive UI 的 `button`、`icon`、`card`、`tag`、`badge`、`avatar` 英文 demo/API 重新核对 `docs/AI_USAGE_GUIDE.md`，参考路径为 `/mnt/code/project/github/naive-ui/src/<component>/demos/enUS/index.demo-entry.md`。指南不再只列签名，而是补入可直接迁移到下游 Compose Multiplatform 项目的状态模式和 Kotlin 示例。
- Button 章节明确推荐 `NativeButtonTone + NativeButtonLevel`，兼容 level shortcut、`attrType/tagName` no-op、loading 输入抑制、`NativeButtonPressRepeat` 的短按/长按分流，以及只用于文档和截图的 `NativeButtonPreviewState`。示例覆盖 loading、xicon、ButtonGroup 和连续加值。
- Icon/Card 章节分别补齐 `NativeIcon` 的 resource/content 两条路径、depth `1..5` clamp、非交互的 `NativeIconWrapper`，以及 Card 的 cover/header/headerExtra/footer/action slots、三种 segment、受控关闭和有界内容滚动。
- Tag/Badge/Avatar 章节补齐受控 checkable Tag、closable Tag 移除状态、`triggerClickOnClose`、`NativeTagText`，Badge 的 max/showZero/dot/processing/valueContent，以及文字/图片 fallback Avatar、option/slot 两种 AvatarGroup、max overflow 与 pointer-only `expandOnHover`。
- 指南覆盖审计经人工确认后，公开 API symbol 缺口从 `74 / 0e0ed187f31c45c07c4ab7e8091675feb5bc2005c52087824747469ed7d4e36f` 收紧为 `73 / cd8f4b3c69c8d42eb59fa416a7797244738a6156d5c0b65a37e595dba857a96a`，新增覆盖项为 `NativeButtonPreviewState`。公开函数示例缺口从 `137 / 7f69c14f91f9f9085fab5d43c9651cb22fe0be26faaa4973958ae52afa4be73e` 收紧为 `126 / 205c73ca5555e580312f1104676b5ffcaf015f77a8635d458d028eab165e534c`，新增覆盖六个章节的公开函数及示例布局使用的 `NativeSpace`。
- `AiUsageGuideCoverageTest` 会在运行时读取仓库根目录的指南，但 Gradle 原先不知道该外部文档是 `desktopTest` 输入，可能错误复用旧测试缓存。`demoShared/build.gradle.kts` 现为所有 JVM `Test` 任务声明 `docs/AI_USAGE_GUIDE.md` 输入；后续修改指南后，普通 `:demoShared:desktopTest` 也必须自动失效并重新执行覆盖门禁。
- 本批验证通过：`git diff --check -- docs/AI_USAGE_GUIDE.md demoShared/build.gradle.kts demoShared/src/desktopTest/kotlin/xyz/labmem/compose/nativeui/demo/AiUsageGuideCoverageTest.kt docs/DEVELOPMENT_MEMORY.md`、定向 `AiUsageGuideCoverageTest`（不带 `--rerun-tasks`）以及完整 `bash gradlew :demoShared:desktopTest --rerun-tasks --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`。

## 2026-07-11 AI_USAGE_GUIDE 通用组件示例第二批

- 本批继续对照本地 Naive UI 的 `typography`、`divider`、`empty`、`result`、`gradient-text`、`highlight`、`ellipsis` 英文 demo/API，补齐指南中 Typography、Divider、Empty/Result、Gradient Text、Highlight、Ellipsis 六节的真实 Compose 用法。
- Typography 示例覆盖 `NativeText`、`NativeA`、`NativeP`、H1-H6、动态 `NativeH`、Blockquote、Ul/Ol/Li 和 Hr；文档明确 `tag` 不创建 DOM、外链使用 `LocalNativeExternalUriHandler`、动态 heading level clamp 到 `1..6`、Ol 的 `start` 与 Li 编号 context，以及 `alignText` 的缩进语义。
- Divider 文档明确纵向线必须放在有界高度的父布局中，且 title/dashed/content 只影响横向路径。Empty/Result 文档覆盖本地化默认空态、icon 参数 scope、extra、四类状态图标、四类 HTTP 状态插画和 icon/content/footer slots。
- Gradient Text 文档固定 `color` 兼容 alias 优先级、`size > fontSize`、Danger/Error 同 tone、CSS 角度方向与 Custom Brush。Highlight 文档说明 literal/regex、非法 regex fallback、连续空格背景与 selectable；Ellipsis 文档说明实际 overflow 才显示 tooltip、lineClamp + Click 才能展开，以及当前 `NativePerformantEllipsis` 直接复用同一实现，不能承诺独立性能优势。
- 公开 API symbol 缺口保持 `73 / cd8f4b3c69c8d42eb59fa416a7797244738a6156d5c0b65a37e595dba857a96a`。公开函数示例缺口从 `126 / 205c73ca5555e580312f1104676b5ffcaf015f77a8635d458d028eab165e534c` 收紧为 `105 / 59470d5756a72d8d03dc697908dda1f59313f986ab10d7cb985adc569bb639de`；减少 21 项，`NativeResult` 未计入新增项，因为此前 Image error 示例已覆盖。
- 文档输入门禁已实证生效：本批只修改 `AI_USAGE_GUIDE.md` 后，不带 `--rerun-tasks` 的定向 `desktopTest` 仍重新执行并报告新指纹，而不是复用第一批缓存。
- 本批验证通过：`git diff --check -- docs/AI_USAGE_GUIDE.md`、定向 `AiUsageGuideCoverageTest`，以及完整 `bash gradlew :demoShared:desktopTest --rerun-tasks --console plain --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process`。

## 2026-07-11 PerformantEllipsis 三端延迟渲染优化

- Naive UI 的 `NPerformantEllipsis` 在首次 mouseenter 前只渲染轻量 span，进入后才替换为完整 Ellipsis。NativeUI 之前的 `NativePerformantEllipsis` 只是直接调用 `NativeEllipsis`，在 DataTable 这类高密度场景仍为每个单元格创建 overflow、expanded 和 Tooltip 状态，不具备名称对应的性能语义。
- `NativePerformantEllipsis` 现按平台能力分流：Desktop 和 `supportsMouseHover=true` 的 Web/Wasm 首屏只渲染普通 `Text`，不注册 `onTextLayout`，也不创建 overflow/expanded/Tooltip 状态；第一次 pointer Enter 后永久升级为完整 `NativeEllipsis`。Android 和 touch-only Web 从首帧使用完整 renderer，保证 tap tooltip 与 click expansion 可达。
- 当 `tooltip=false` 且没有 `expandTrigger` 时，三端都一直保留轻量 Text，因为不存在需要升级的交互语义。`lineClamp` 统一 clamp 到至少 1，避免业务传入 0 或负数触发 Compose `Text(maxLines)` 参数异常；展开态仍使用 `Int.MAX_VALUE`。
- DataTable 的 `column.ellipsis=true` 单元格改用 `NativePerformantEllipsis`。因此 Desktop/鼠标 Web 的大表首屏不再对每个省略 cell 做完整溢出测量和弹层状态初始化；Android/触屏 Web 行为保持即时完整交互。公开 DataTable 与 Ellipsis API 均未变化。
- 新增 `NativeEllipsisTest`，覆盖 lineClamp 安全边界、hover 平台延迟升级、触屏平台立即完整 renderer，以及无交互配置始终轻量。该 common test 已分别通过 Desktop、Android host 和真实 Chromium Wasm。
- Ellipsis 与 DataTable demo/API、zh-CN/en-US 资源、`DemoBundledI18nTest` 和 `docs/AI_USAGE_GUIDE.md` 已同步新语义。Ellipsis performant 卡片迁到显式 key 后，历史间接 i18n 债务收紧为 zh-CN `474 / a2460f5b7d041e2cbe763f717025c86ed2df72391aba5af90ab4a68aedee7d34`、en-US `354 / 03f39720e2511568d8dc29e8578cfaf79866b70464ad3705f26876334576adfb`。AI 指南覆盖指纹保持 API symbol `73 / cd8f4b3c69c8d42eb59fa416a7797244738a6156d5c0b65a37e595dba857a96a`、函数示例 `105 / 59470d5756a72d8d03dc697908dda1f59313f986ab10d7cb985adc569bb639de`。
- 本批验证通过：JSON 解析与 `git diff --check`、`:nativeui:desktopTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、Android 专项 `:nativeui:testAndroidHostTest --tests xyz.labmem.compose.nativeui.components.NativeEllipsisTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`、完整 `:demoShared:desktopTest`。
- `http://localhost:8765/` 已指向最新 Web development distribution；内置浏览器仍停在既有的 `Loading NativeUI docs` 启动画面，控制台没有应用 error，只有 Electron CSP warning，因此本批没有首次 hover renderer 切换的页面截图证据。真实 Chromium Wasm 测试、编译和 distribution 成功不能替代后续页面级视觉复核。

## 2026-07-11 DataTable 横向虚拟列实现

- 本批对照 Naive UI `src/data-table/src/TableParts/Body.tsx`、`Header.tsx` 与 `demos/enUS/virtual-x.demo.vue`，把 `virtualScrollX` 从仅保留参数的兼容入口改为真实横向列窗口。DataTable body 与 summary 只组合当前 viewport 及前后半屏 overscan 相交的普通列，左右 `fixed` 列始终保留；父布局继续维持完整表格宽度和原始列 x 坐标，因此横向滚动条、固定列定位与阴影判断不因裁剪改变。
- 公共纯函数 `nativeDataTableVirtualColumnIndices` 使用 `Long` 累计列偏移，负宽度、负 scroll 与负 overscan 均按 0 处理。viewport 尚未测量或宽度小于等于 0 时先返回全部列，避免首帧空白；空列集合直接返回空集。
- `virtualScrollHeader=false` 时继续完整渲染 grouped header，保持默认兼容。与 `virtualScrollX` 同时开启 `virtualScrollHeader` 后，表头按可见叶子列和 fixed 列裁剪，并退化为单层 leaf header；group `colSpan/rowSpan` 不再生效。body 的 `rowSpan` 在 `virtualScrollX` 下同样关闭，展开行和 empty state 仍保持完整表格宽度。
- 新增公共 `NativeDataTableVirtualColumnsTest`，覆盖基础 viewport 相交、双侧 overscan、fixed 列强制保留、右边界、未测量 viewport 与空输入。该测试已分别通过 Desktop、Android host 与真实 Chromium Wasm；Android KMP host 正确任务名是 `:nativeui:testAndroidHostTest`，不是不存在的 `testDebugUnitTest`。
- DataTable demo 卡片、Props、差异说明、示例代码、zh-CN/en-US 显式资源、`DemoBundledI18nTest` 与 `docs/AI_USAGE_GUIDE.md` 已撤销“横向列仍全量渲染”的旧说明。AI 指南新增 1000 列用法与 fixed/overscan/header/rowSpan 约束；现有 API symbol 与函数示例覆盖指纹保持不变，间接 i18n 债务基线也未增长。
- 本批验证通过：JSON 解析与 `git diff --check`、`:nativeui:compileKotlinDesktop`、完整 `:nativeui:desktopTest`、完整 `:demoShared:desktopTest`、Android 专项 `:nativeui:testAndroidHostTest --tests xyz.labmem.compose.nativeui.components.NativeDataTableVirtualColumnsTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。APK 已确认包含更新后的主题、语言与 DataTable 双语资源。
- 当前 `adb devices -l` 为空，本批没有新的 Android 实机横向滚动截图。Android 系统栏与移动菜单主题/语言 fallback 仍沿用同日已完成的 `safeDrawing`、`SystemBarStyle` 和 `demoMessage(..., fallback=...)` 修复，没有在本批回退。

## 2026-07-11 VirtualList state 与三端滚动性能修复

- 本批对照 Naive UI `src/virtual-list/src/VirtualList.tsx` 及 basic、dynamic-size、scroll、keep-alive demo，优先修复组件本体。`NativeVirtualList` 不再单独拼装 `LazyColumn + NativeLazyVerticalScrollbar`，而是复用项目统一的 `NativeLazyScrollbar`，从而共享 viewport locals、固定/动态高度估算、滚动中显示、拇指拖动保持可见和滚动条动画。
- 原实现的 `defaultScrollIndex/defaultScrollKey` 以整个 `items` 作为 `LaunchedEffect` key，每次数据刷新都可能把用户拉回默认位置。现在默认定位由 `NativeVirtualListState` 内部 tracker 一次性消费：空异步列表会等待首个可解析目标，后续 items 更新和组件隐藏/恢复不会重置位置；任意显式 `state.scrollTo*` 会取消仍在等待的默认目标。一个 state 应只归属于一个逻辑列表，需要新的默认生命周期时创建新 state。
- `NativeVirtualListState.scrollTo(options, items, keyOf)` 对 index 做当前列表边界 clamp，空列表或无法解析的 index/key/top-bottom item 目标返回 `false`；`scrollToBottom/animateScrollToBottom` 对空列表改为 no-op。`left` 仍仅保留 Naive 的纵横滚动调用形态，实际列表只支持纵向。
- `NativeVirtualList` 新增 Compose 专属 `contentType: ((T) -> Any?)?`，同时传给 `LazyColumn.itemsIndexed` 与 lazy scrollbar 高度估算；异构列表应按可复用 composable 结构返回稳定类型。item wrapper 现在始终填满可用宽度，固定尺寸用 exact `itemSize`，动态尺寸用 `itemSize` 作为 minimum/estimate；`ignoreItemResize=true` 继续恢复固定高度快路径。
- `onScroll` 改用 `snapshotFlow(...).distinctUntilChanged()`，只在 first visible index/offset 实际变化时派发。默认 `scrollbarTrigger=Hover` 在 Desktop/指针 Web 仍按 hover 展示，同时通过共享底座在 Android/触屏 Web 的实际滚动期间显示，并在 thumb drag 时保持可见；`None` 仍表示常显。
- 新增公共 `NativeVirtualListTest`，覆盖 key 优先与一次性消费、异步数据等待、缺失 key 回退并 clamp index、无默认不移动、显式滚动取消 pending default。测试已通过 Desktop、Android host 与真实 Chromium Wasm。
- VirtualList demo API、zh-CN/en-US 显式资源、`DemoBundledI18nTest` 与 `docs/AI_USAGE_GUIDE.md` 已同步。AI 指南完整说明 state ownership、所有 scroll 方法、Options、Dp/px 单位、key/contentType、动态尺寸、滚动条三端差异和 DOM-only prop 替代，并新增异构 activity feed 示例。公开 API symbol 缺口从 `73 / cd8f4b3c69c8d42eb59fa416a7797244738a6156d5c0b65a37e595dba857a96a` 收紧为 `72 / 63bb9a781a5ff803514254f5a6f69cf2359ca0f7e759d142b08962a8e9ff91b9`；函数示例缺口保持 `105 / 59470d5756a72d8d03dc697908dda1f59313f986ab10d7cb985adc569bb639de`。间接 i18n 债务收紧为 zh-CN `473 / dd345b7e703e1229e52cf71c1265b36aaaca55fe01d8415e978005fbcdfd3d5a`、en-US `353 / a5cc77ee4274f307ae6b76d303a767ee3118e6bf7b0508e14ed52fbb24ba2bc2`。
- 本批验证通过：JSON 解析与 `git diff --check`、完整 `:nativeui:desktopTest`、完整 `:demoShared:desktopTest`、Android 专项 `:nativeui:testAndroidHostTest --tests xyz.labmem.compose.nativeui.components.NativeVirtualListTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。APK 已确认包含新的 VirtualList 双语 API 文案。
- 当前 `adb devices -l` 为空，没有 Android 实机滚动中 rail 可见性截图。该视觉行为仍需后续有设备时复核；现有证据为共享 `NativeLazyScrollbar` 已验证的滚动状态路径、Android host 编译测试与 APK 构建。

## 2026-07-11 Tree 虚拟滚动、controller 与完整使用指南

- 本批对照 Naive UI `src/tree/src/Tree.tsx`、`src/tree/src/keyboard.tsx`、`demos/enUS/index.demo-entry.md` 与 `virtual.demo.vue` 收口 Tree。Naive 在虚拟展开/收起时只渲染 `ceil(viewportHeight / nodeHeight) + 1` 个动画子节点；`NativeTreeMotionWrapper` 现在同样只在虚拟模式组合约一个视口的 motion items，动画结束清空 motion 后由完整虚拟节点集替换。非虚拟模式继续渲染全部动画节点。
- Tree 虚拟列表改为复用 `NativeLazyScrollbar`，保留右侧 `8.dp` 内容留白，并提供稳定的 `tree-node` / `tree-motion` content type。固定节点阶段使用精确 item estimate，动画阶段退回估算；Android 与触屏 Web 在实际滚动期间显示滚动条，拖动拇指时保持可见。
- `NativeTreeController` 的滚动命令只在 `virtualScroll=true` 且 Tree 有有界高度时消费。index 会 clamp，绝对 `top` 会按固定节点高度换算为 index/offset，top 单位是物理 `Int` 像素；空树、缺失 key、折叠或过滤后不可见 key 都是 no-op。controller 请求不再修改键盘 `pendingKey`，键盘 pending 行也只在部分或完全离开 viewport 时自动滚动。
- 新增公共 `NativeTreeVirtualizationTest`，覆盖虚拟 motion 窗口、可见/缺失 key、index clamp、绝对 top 映射、top/bottom 边界和空树。Tree demo API 的 animated、virtualScroll、keyboard、controller 行迁到显式 `demo.pages.tree.api.*` 双语 key，`DemoBundledI18nTest` 锁住有界高度、触屏滚动条、viewport 和物理像素语义；历史间接 i18n 债务保持 zh-CN `473 / dd345b7e703e1229e52cf71c1265b36aaaca55fe01d8415e978005fbcdfd3d5a`、en-US `353 / a5cc77ee4274f307ae6b76d303a767ee3118e6bf7b0508e14ed52fbb24ba2bc2`，没有增长。
- `docs/AI_USAGE_GUIDE.md` 的 Tree 章节已从签名清单重写为完整使用说明：覆盖全部公开 Tree 类型、受控/非受控 expanded/checked/indeterminate/selected state、`watchProps`、cascade/check strategy、异步 `children=null + isLeaf=false`、过滤祖先展开、键盘、虚拟滚动、controller 像素单位、render slots/node props、drag/drop phase 与 Desktop/Android/Web 指针差异，并新增可直接迁移的受控异步文件树示例。
- 指南覆盖门禁经人工核对后，公开 API symbol 缺口从 `72 / 63bb9a781a5ff803514254f5a6f69cf2359ca0f7e759d142b08962a8e9ff91b9` 收紧为 `65 / 0b7a57ebde67d14007af9bb9891e6385c4ac4c975759d865e5e430730ea63a0f`；公开函数 Kotlin 示例缺口从 `105 / 59470d5756a72d8d03dc697908dda1f59313f986ab10d7cb985adc569bb639de` 收紧为 `104 / 2b091381787e3556a4276470dfb3a3dfcd7b7056945baf559c7e8bea2ed5bcab`。
- 本批验证通过：JSON 解析与相关文件 `git diff --check`、完整 `:nativeui:desktopTest`、完整 `:demoShared:desktopTest`、Android 专项 `:nativeui:testAndroidHostTest --tests xyz.labmem.compose.nativeui.components.NativeTreeVirtualizationTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。`http://localhost:8765/` 仍由本地静态服务提供最新 Web development distribution。
- 当前 `adb devices -l` 仍为空，本批没有 Android 实机触控拖放、硬件键盘或滚动条可见性截图；Android 证据为 host 测试、common/Android 编译与 APK 打包。整体 `AI_USAGE_GUIDE` 仍有其他组件的 API/示例债务，后续批次继续按覆盖门禁收紧，不能把本批完成视为全指南完成。

## 2026-07-11 Log 纯文本快路径、follow-tail 与普通滚动条触屏可见性

- 本批对照 Naive UI `src/log/src/Log.tsx`、`LogLine.tsx`、`LogLoader.tsx`、`tests/Log.spec.tsx` 与 en-US 六个常规 demo，先修组件本体。`NativeLog` 在 `language=null` 的默认纯文本路径不再为每一行创建独立 `NativeCode`，而是把保留逐行 trim/空行语义的完整文本交给单个 `NativeCode/Text` 组合，显著降低长日志的 composition 数量。启用 language 后继续按行高亮，保持 Naive 语义；极大或无界日志仍应限制保留历史，或改用 `NativeVirtualList`，因为单个 Text 仍会测量完整文本。
- Log 视窗高度不再把 `fontSize` 数字直接当作 dp。现在先将 sp 按当前 density/fontScale 转为物理像素，再乘 `rows × lineHeight`，因此 Android 大字体、Desktop/Web font scale 会同时放大文字与视窗，不再出现行数配置不变但文字被裁切。rows/fontSize/lineHeight 分别 clamp 到 `1 / 1sp / 0.1`。
- `NativeLogController` 的 scroll 请求改为 last-command-wins，并在下一 Compose frame 读取最新 `ScrollState.maxValue`，让日志刚追加后 `Bottom` 定位使用更新后的内容范围。absolute top 继续使用物理 `Int` 像素并 clamp；`silent=true` 抑制本次命令式滚动引发的 onScroll、reach 和 require-more 回调。controller dispose 只清理自己安装的 action，并取消未完成请求。
- `NativeLog` 新增末尾可选参数 `onScroll: ((top: Int, maxValue: Int) -> Unit)?`，只在实际位置变化且非 silent 时派发物理像素。Log 的 auto-bottom demo 现以 `maxValue - top <= 24` 维护 follow-tail：用户上翻即暂停，新日志不再抢走阅读位置，回到底部或点击“追踪最新日志”后恢复。
- 普通 `NativeScrollbar` 现在与 `NativeLazyScrollbar` 共享 `nativeScrollbarTracksVisible` 规则：`Hover` 会在 pointer hover、内容实际滚动和 thumb drag 期间显示，`None` 常显。regular vertical/horizontal thumb 增加 drag active 回传，因此 Android/触屏 Web 的 Scrollbar、Log、Layout 等非 Lazy 使用方不再因缺少 hover 永久看不到 rail，拖动过程中也不会消失。
- 新增公共 `NativeLogTest` 与 `NativeScrollbarVisibilityTest`，覆盖 log/lines 优先级、逐行 trim 与空行、字体物理像素高度及非法值 clamp、controller target clamp/优先级，以及 Hover 在触摸滚动和拇指拖动期间的可见性。测试已通过 Desktop、Android host 和真实 Chromium Wasm。
- Log 与 Scrollbar demo/API、zh-CN/en-US 资源、`DemoBundledI18nTest` 和 `docs/AI_USAGE_GUIDE.md` 已同步。指南完整说明 Log 输入/state ownership、纯文本性能路径、高亮器优先级、font scale、controller/silent/px、边界加载、防重复请求、follow-tail 示例和三端差异；Scrollbar 章节补齐 regular/lazy 选择和触屏可见性。公开 API symbol 缺口从 `65 / 0b7a57ebde67d14007af9bb9891e6385c4ac4c975759d865e5e430730ea63a0f` 收紧为 `63 / dc47e397402e6838b7873597b07ee11880314e1f1e9e4a245c78df2b4058ebfd`，函数示例缺口从 `104 / 2b091381787e3556a4276470dfb3a3dfcd7b7056945baf559c7e8bea2ed5bcab` 收紧为 `103 / 7a7ad176127f07a3c5f5a30364048f95103a79d8ace76b3c6fbb7ea5755c06a5`。中文间接 i18n 债务收紧为 `472 / b2c9dd033a40f71590906d8999794910808fd1eebf0c3fb5664dfe4175e66588`，英文保持 `353 / a5cc77ee4274f307ae6b76d303a767ee3118e6bf7b0508e14ed52fbb24ba2bc2`。
- 本批验证通过：JSON 解析与相关文件 `git diff --check`、完整 `:nativeui:desktopTest`、完整 `:demoShared:desktopTest`、Android 专项 `:nativeui:testAndroidHostTest --tests xyz.labmem.compose.nativeui.components.NativeLogTest --tests xyz.labmem.compose.nativeui.components.NativeScrollbarVisibilityTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。APK 已确认打包两份最新 demo i18n，Web distribution 已确认包含 follow-tail、单 Text 快路径和触屏 Scrollbar 文案。
- `adb devices -l` 仍为空，没有 Android 实机大字体、触控滚动 rail 或 thumb drag 视觉证据。`http://localhost:8765/` 返回最新 distribution，内置浏览器标题为 `NativeUI Web Demo`，但可访问树仍停在 `Loading NativeUI docs`；控制台没有应用 error，只有 Electron CSP warning，因此本批没有页面级 follow-tail 截图。整体 AI 指南与其余组件审计继续保持 active。

## 2026-07-11 InfiniteScroll 加载生命周期与触屏边界修复

- 本批对照 Naive UI `src/infinite-scroll/src/InfiniteScroll.tsx`、en-US `basic.demo.vue`、`chat.demo.vue` 与 `index.demo-entry.md` 收口 InfiniteScroll。原 `ScrollState` / `LazyListState` Trigger 直接在监听布局状态的 `LaunchedEffect` 内执行 suspend `onLoad`；加载中插入 spinner/item、改变总数或 `maxValue` 会重启 effect 并取消正在执行的请求。现在包装版和两个 Trigger 都复用独立 `NativeInfiniteScrollLoadGate`：effect 只提交请求，gate 在单独 job 中执行、去重并随组件 dispose 取消；普通异常按 Naive 语义吞掉，`CancellationException` 继续传播。
- 包装版、`ScrollState` Trigger 与 `LazyListState` Trigger 都不再首次组合自动加载，必须先观察到真实或命令式滚动。`distance` 的负值统一按 0 处理，阈值计算改用 `Long` 并约束非法负尺寸，避免 `Int` 溢出；Lazy Trigger 的 `distance` 仍表示末尾剩余 item 数，不是 Dp。
- 包装版的 nested-scroll 边界现在不仅在底部占用剩余输入，还会通过同一 `requestLoad` 路径发起加载。这样内容不足一屏时，Android 和触屏 Web 在底部继续向下滑动也能触发请求；`hasMore=false` 或 `onLoad=null` 后，剩余输入才交还外层滚动容器。滚轮路径继续对齐 Naive，独立 Trigger 只负责加载判定，不接管内外滚动边界。
- 原 Desktop 专属 `NativeInfiniteScrollTest` 已迁到 `commonTest`，覆盖阈值、负值与溢出、用户发起门禁、lazy item 距离、空布局、nested-scroll 边界、短内容和底部滚轮保持。该测试已通过 Desktop、Android host 与真实 Chromium Wasm。
- InfiniteScroll demo/API、zh-CN/en-US 资源、`DemoBundledI18nTest` 与 `docs/AI_USAGE_GUIDE.md` 已同步包装版和 standalone Trigger 选择、有界 viewport、Dp/item 单位、items/loading/error/hasMore state ownership、首次不自动加载、独立 gate 生命周期、触屏边界和 lazy key/contentType 性能建议。指南函数示例缺口从 `103 / 7a7ad176127f07a3c5f5a30364048f95103a79d8ace76b3c6fbb7ea5755c06a5` 收紧为 `98 / 274a519ab26a3c811a522973eedfcd8499d87904d5343732ddbc3f71d7b90e19`；公开 API symbol 缺口保持 `63 / dc47e397402e6838b7873597b07ee11880314e1f1e9e4a245c78df2b4058ebfd`。间接 i18n 债务保持 zh-CN `472 / b2c9dd033a40f71590906d8999794910808fd1eebf0c3fb5664dfe4175e66588`、en-US `353 / a5cc77ee4274f307ae6b76d303a767ee3118e6bf7b0508e14ed52fbb24ba2bc2`。
- 本批验证通过：focused `:nativeui:desktopTest --tests xyz.labmem.compose.nativeui.components.NativeInfiniteScrollTest`、focused `:demoShared:desktopTest` 的 bundled i18n/parity/AI guide coverage、完整 `:nativeui:desktopTest :demoShared:desktopTest`、Android host 专项 `:nativeui:testAndroidHostTest --tests xyz.labmem.compose.nativeui.components.NativeInfiniteScrollTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、`:androidDemo:assembleDebug` 与 `:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。APK 和 Web distribution 均确认包含最新主题/语言资源及 InfiniteScroll 的首次不自动加载、独立 gate、Android 纯触控和 `maxValue` 文案。
- `adb devices -l` 仍为空，本批无法补 Android 短内容触控加载和系统栏安全区的新实机截图；Android demo 继续使用 `enableEdgeToEdge()`、`WindowInsets.safeDrawing` 与主题同步 `SystemBarStyle`，移动菜单主题/语言标签继续使用 `demoMessage(..., fallback=...)`，不会再泄漏 `demo.theme.*` / `demo.language.*` key。内置浏览器仍停在 `Loading NativeUI docs`，因此页面级视觉复核仍待后续环境恢复；整体 AI 指南和其余组件审计保持 active。

## 2026-07-11 Heatmap loading 重组与跨端时区稳定性修复

- 本批对照 Naive UI `src/heatmap/src/Heatmap.tsx`、`utils.ts`、`public-types.ts` 及 basic/themes/colors/slots demo 审计 Heatmap。公开组件签名保持不变，继续覆盖日期补齐、Naive 颜色分桶、loading/loadingData、标签、五种内置色系、tooltip 配置、footer/indicator slots 和主题 token。
- 原默认 `zoneId = nativeHeatmapSystemZoneId()` 每次重组都会创建新的平台包装对象，而 Desktop、Android、Wasm 的 `NativeHeatmapZoneId` 都没有值相等语义。由于 `zoneId` 是日期补齐、矩阵和 tooltip date 的 `remember` key，loading 动画期间可能每帧让整份年度数据重新排序、补齐并建 7 x N 矩阵。三端 actual 现在都按 IANA id/`ZoneId` 实现 `equals`、`hashCode`、`toString`，common expect 与 actual 同时标记 `@Immutable`；相同 zone 的新实例不会再使缓存失效。
- 原 loading 渐变在 `NativeHeatmap` 根组合读取 animated color，导致整张热力图随动画帧重组。现在只创建一份共享 fraction `State`，根组合不读取其 value；每个可见 loading cell 在 `drawWithCache/onDrawBehind` 绘制阶段读取 fraction 并计算颜色。日期矩阵、月份/星期标签、tooltip 结构和 footer 不再以动画帧频率重组，视觉仍保持 1200ms 往返渐变。
- 原 `NativeHeatmapTest` 依赖 `java.time` 并只位于 `desktopTest`。测试已迁到 `commonTest`，使用 common expect/actual 日期和 zone helper 覆盖颜色等级、星期首日 clamp、日期补齐、同日最后值、矩阵位置、7 x 53 loading grid、tooltip 日期格式，并新增 system/explicit zone 值相等回归。该测试已通过 Desktop、Android host 和真实 Chromium Wasm。
- Heatmap demo/API 与 zh-CN/en-US i18n 新增 loading 绘制阶段、zone 值稳定性、触屏 tooltip fallback 和超长日期范围性能说明，`DemoBundledI18nTest` 锁住对应文案。`docs/AI_USAGE_GUIDE.md` 的 Heatmap 章节已从签名清单重写为完整使用指南：覆盖所有参数、state ownership、日期/同日覆盖/null/0 语义、颜色优先级与 ceil 分桶、loadingData、slot 优先级、横向滚动、IANA 时区、Desktop `ZoneId` overload、Android/Web actual、触屏 Click fallback、年度范围性能和可直接迁移的 Kotlin 示例。
- AI 指南公开 API symbol 缺口保持 `63 / dc47e397402e6838b7873597b07ee11880314e1f1e9e4a245c78df2b4058ebfd`；新增真实 `NativeHeatmap` Kotlin 调用后，函数示例缺口从 `98 / 274a519ab26a3c811a522973eedfcd8499d87904d5343732ddbc3f71d7b90e19` 收紧为 `97 / 549c2f8a99bbdbfbf25d776ce391212c6f2a5a40f7997240a548021dff286c73`。
- 本批验证通过：focused Desktop `:nativeui:desktopTest --tests xyz.labmem.compose.nativeui.components.NativeHeatmapTest`、Android host 同名专项、真实 Chromium `:nativeui:wasmJsBrowserTest`、完整 `:nativeui:desktopTest :demoShared:desktopTest`、`:androidDemo:assembleDebug` 与 `:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。内置浏览器仍停在 `Loading NativeUI docs`，控制台没有应用 error、只有 Electron CSP warning，因此没有 loading 动画页面截图；`adb devices -l` 仍为空，也无法补 Android 触屏 tooltip 实机证据。整体组件与 AI 指南审计继续保持 active。

## 2026-07-13 Heatmap compact controls and theme invalidation

- 对照 Naive UI `src/heatmap/demos/zhCN/basic.demo.vue`，桌面宽度继续使用尺寸与年份的连续 RadioButton 组。Compose 的嵌套 `Row` 不能像 Naive Flex 的直接子项一样在窄卡片内拆开；因此 Compact 断点把年份切换替换成全宽 `NativeSelect`，避免五个年份按钮从卡片右侧溢出。Heatmap 年度矩阵仍保留横向滚动，符合 Naive `max-width: fit-content` 的网格布局。
- `NativeTheme` 的 palette、semantic token、locale 等本来使用 static CompositionLocal；主题 locals 改为动态 `compositionLocalOf`，让 Native token 消费者按实际读取项追踪失效范围。Material3 的颜色桥仍会传播主题变更，因此这只是辅助优化。
- 主题切换会同时改变大量 `animateColorAsState` target，Desktop/Android 会为可见控件启动密集的逐帧补间。`NativeThemeDefaults.isThemeChange` 只在应用新 palette 的那次组合为真；`nativeThemeColorAnimationSpec` 在这次组合使用 `snap()`，普通 hover/press 的颜色变化仍使用原有 tween。当前先用于文档页最密集的 Button、Card 和 Menu，后续新增高频颜色动画应复用此 helper。

## 2026-07-11 Calendar 受控空值、三端时区与触屏反馈修复

- 本批对照 Naive UI `src/calendar/src/Calendar.tsx`、`interface.ts`、`styles/index.cssr.ts`、basic demo 与 `Calendar.spec.tsx` 审计 Calendar。网格继续按 Naive 的 strip 规则渲染 28/35/42 个单元格，默认高度继续对齐 720px/`720.dp`，相邻月份日期可点击并同步切换面板。
- 原 Android/Wasm Calendar timestamp/date 和 start-of-day 直接走 UTC fallback，而 Desktop/Naive 使用系统本地时区；设备位于非 UTC 时，午夜附近的 value、disabled timestamp 和 onUpdateValue 可能落到不同日期。Android 现在复用 `nativeAndroidDateFields/nativeAndroidTimestampFromFields`，Wasm 复用浏览器 `Intl` 日期底座，Desktop 每次读取当前 `ZoneId.systemDefault()`，三端默认都按平台系统时区计算。
- `NativeCalendar` 新增 Compose 扩展 `timeZone: String?`。传入 IANA id 后，初始面板、value 归一化、today、每个 cell timestamp、禁用回调和选中回调都使用同一时区；`null` 或无效 id 回退平台系统时区。common 测试使用 UTC 锁住 `1970-01-01 -> 0L` 和 date/start-of-day round-trip，已在 Desktop、Android host 与真实 Chromium Wasm 通过。
- nullable `value` 原先无法表达“受控但当前为空”，因为 `null` 同时代表未传值。新增 `controlled: Boolean = false`：非空 value 仍自动受控，`controlled=true + value=null` 明确由调用方持有空选择；非受控模式继续由 `defaultValue` 初始化并内部更新。初始面板优先使用 `defaultValue`，其次使用非空 `value`，再回退 today；后续 value 变化不会强行覆盖用户正在查看的面板。
- `content` 已调整为最后一个 lambda 参数，`NativeCalendar(...) { ... }` 现在真正映射日期单元格默认 slot；之前签名中 header 位于最后，指南和常规 Kotlin 直觉下的尾随 lambda会错误渲染到标题位置。`header` 继续命名传入，只替换标题而保留 prev/today/next。
- 单元格交互增加 press 状态：Desktop/鼠标 Web 继续 hover，Android 和触屏 Web 跳过无意义的 hover collector，并以相同背景色提供按压反馈；disabled 优先禁止 hover/press。`nativeCalendarCellShowsFeedback` common 测试锁住 hover、press 和 disabled 优先级。
- Calendar demo/API、zh-CN/en-US i18n 与 `DemoBundledI18nTest` 已同步 controlled、timeZone、初始面板、尾随 content、触屏反馈、默认高度和动态行数。页面 title/subtitle/section 迁到显式 key 后，间接 i18n 债务收紧为 zh-CN `471 / 88efc51211f6de7420c754bf616f4014c82f3c3167081ce85a17696068728d2f`、en-US `352 / 750ac6bd4461633d25ce700243f9f52bbf52835fc51629591be469ace1e68cc3`。
- `docs/AI_USAGE_GUIDE.md` 的 Calendar 章节已从签名清单重写为完整指南：覆盖三种 state ownership、null 受控语义、panel 生命周期、回调顺序和 one-based month、IANA/DST、disabled timestamp、28/35/42 网格、720dp 移动端约束、全部 scope/model、尾随 slot、三端日期 actual、触屏反馈、主题 token、性能边界及受控/非受控 Kotlin 示例。公开 API symbol 缺口保持 `63 / dc47e397402e6838b7873597b07ee11880314e1f1e9e4a245c78df2b4058ebfd`；函数示例缺口从 `97 / 549c2f8a99bbdbfbf25d776ce391212c6f2a5a40f7997240a548021dff286c73` 收紧为 `96 / 7e0e8a6acd4de77e08d770287e82e59f4beb5b39c857488fa78c559ac45da801`。
- 本批验证通过：focused Desktop 和 Android host `NativeCalendarTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、完整 `:nativeui:desktopTest :demoShared:desktopTest`、`:androidDemo:assembleDebug` 与 `:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。`adb devices -l` 仍为空，无法补 Android 实机按压/外接鼠标和非 UTC 系统时区截图；内置浏览器既有 `Loading NativeUI docs` 限制仍未恢复。整体组件与 AI 指南审计继续保持 active。

## 2026-07-11 Timeline 字体缩放、RTL 几何与稳定 item key

- 本批对照 Naive UI `src/timeline/src/Timeline.tsx`、`TimelineItem.tsx`、Timeline styles、tests 及 basic/size/item-placement/horizontal/custom-icon demo 收口 Timeline。marker 垂直位置不再把 `TextUnit.value` 直接当作 dp，而是按当前 `LocalDensity/fontScale` 转成标题物理行高，并使用 Naive 对齐的 `1.25` line height；Android 大字体下 marker 与标题不再逐渐错位。
- 垂直 `Left/Right` 继续保持 Naive CSS 的物理左右语义，改用 `absolutePadding` 与 `AbsoluteAlignment`，RTL 不会把轴线和内容镜像到错误一侧。水平模式的 marker 仍位于逻辑 start，但 connector 会按 `LayoutDirection` 指向下一个 item；窄宽度时几何 helper 会 clamp 线段范围，避免负宽或越界。
- `NativeTimelineItemSpec` 与 DSL `item(...)` 新增可选 `key: Any? = null`，渲染时使用 Compose `key(...)`。动态列表传稳定 key 后，插入或重排不会丢失自定义 slot 内的 `remember` state；省略 key 时保留原有按位置识别行为。水平 Timeline 继续保持 intrinsic width，不主动压缩 item，窄屏应由调用方使用 `NativeScrollbar(xScrollable=true)` 或 `horizontalScroll`。
- 新增 common `NativeTimelineTest`，覆盖 fontScale marker 对齐、LTR/RTL 水平 connector、窄宽 clamp、DSL 顺序/默认值/key 保留；已通过 Desktop、Android host 和真实 Chromium Wasm。Timeline demo/API、zh-CN/en-US i18n 与 `DemoBundledI18nTest` 同步物理 Left/Right、RTL、fontScale、`lineType` outgoing connector、`color` marker-only、`time.toString()`、slot 优先级、稳定 key 和完整组合性能边界。
- `docs/AI_USAGE_GUIDE.md` 的 Timeline 章节已重写为完整指南，覆盖 data-list/DSL 选择、全部父项参数与枚举、state ownership、stable key、slot 优先级、审计记录/自定义 slot/水平滚动示例、主题 token 和三端差异。公开 API symbol 缺口保持 `63 / dc47e397402e6838b7873597b07ee11880314e1f1e9e4a245c78df2b4058ebfd`；函数示例缺口收紧为 `94 / d243b0077d848cb1fe1f0b061cc31316597360f3482699fe518b855477cdb107`。间接 i18n 债务为 zh-CN `470 / 7482a0df382a23c24b587c769f80135b2aa13a2a991e67ce5a34eb08993a6d40`、en-US `352 / 750ac6bd4461633d25ce700243f9f52bbf52835fc51629591be469ace1e68cc3`。
- 本批最终验证通过：focused Timeline Desktop/Android host tests、focused demo i18n/parity/AI guide coverage、真实 Chromium `:nativeui:wasmJsBrowserTest`、完整 `:nativeui:desktopTest :demoShared:desktopTest`、`:androidDemo:assembleDebug` 与 `:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`。APK 与 Web distribution 已确认包含 Timeline 的 Android 大字体、RTL next item、稳定 remember state 和横向不压缩说明。`adb devices -l` 为空，因此没有 Android 大字体或 RTL 实机截图；Android 系统栏仍由 `enableEdgeToEdge()`、`WindowInsets.safeDrawing` 和主题同步 `SystemBarStyle` 处理，最新 APK 也确认包含主题/语言双语资源与可读 fallback。

## 2026-07-11 Carousel 触摸状态机、有效 loop 与动画重组优化

- 本批重新对照 Naive UI `src/carousel/src/Carousel.tsx`、`CarouselDots.tsx`、utils、styles、tests 与 18 个常规 demo 审计 Carousel。原 `touchable=true` 只是保留参数，实际手势 modifier 只在 `draggable=true` 时安装，导致 Android 和触屏 Web 默认无法滑动；现在 common 手势状态机按真实 `PointerType` 分流：Touch/Stylus/Eraser 由 `touchable` 控制，Mouse 由 `draggable` 控制，鼠标右键不会进入拖拽。
- Carousel 手势先等待主轴 touch slop；交叉轴先胜出时不消费事件，让横向 Carousel 外层的垂直文档和纵向 Carousel 外层的水平容器继续滚动。水平拖拽按 `LayoutDirection` 归一化主轴，RTL 下 slide 会跟随手指，内置水平箭头同步镜像。多页与 `slidesPerView=null` 自动尺寸拖拽不再固定只前进一项，而是按与 Layout 相同的 slide translates、last-view translate 和实际 gap 选择最近有效页面。
- `loop` 现在只在 Naive 真正可 duplicate 的 `Slide + slidesPerView=1 + !centeredSlides` 模式生效；Fade/Card/Custom、多页和 centered 即使传 `loop=true` 也按非循环处理，arrow state 与 `NativeCarouselItemScope.isPrev/isNext` 使用相同有效 loop。`NativeCarouselController.to(index)` 改为 clamp 到有效范围，对齐 Naive `CarouselInst.to`；只有 `prev/next` 在有效 loop 中包装边界。非受控 index 在 displayTotal 改变时保留并 clamp，不再重置到 `defaultIndex`。
- `slidesPerView` 的有限值至少按 1 处理并支持小数，display total 使用 `ceil(total - slidesPerView) + 1`；非有限值回退 1。自动 item 的非有限/非正 `widthFraction`、`heightFraction` 回退 1。DSL/data-list slide 渲染现在用 `key(slide.key)` 包裹，动态插入或重排可保留 slot 内 `remember` 状态；默认位置 key 只适合静态序列。
- Autoplay 在 hover-capable pointer 进入、拖拽期间和非循环末页暂停；实际 delay 至少 16ms 且不短于 transition duration，避免零间隔忙循环和过渡重叠。Hover dots 在 Android/纯触屏 Web 自动解析为 Click。键盘只消费当前主轴按键，并保持 Naive 的 PageUp/Up-or-Right 为 next、PageDown/Down-or-Left 为 previous 语义；切换后焦点移动到新的 dot。
- `animatedIndex` 与 drag return animation 改为把 `State<Float>` 传到 Layout，在 layout placement 阶段读取；每个 slide 的 alpha/scale/card offset 改在 `graphicsLayer` lambda 读取。过渡动画帧不再重组整棵 Carousel/slide 内容，只触发布局或 layer invalidation。Carousel 仍会组合全部 slide，不是 lazy pager；重内容集合必须限制数量或在 keyed item 内延迟加载昂贵资源。
- 内置箭头新增 `carousel.previous/next` 双语无障碍文案，dot 改用 selected semantics；自定义 arrow/dots slot 继续由调用方负责 semantics。Carousel demo 保留 Naive 18 个常规示例并新增受控/controller 示例，API/i18n 同步 PointerType、RTL、有效 loop、controller clamp、stable key、autoplay 与动画性能边界。页面 title/subtitle/section 迁到显式 key，中文间接 i18n 债务从 `470 / 7482a0df382a23c24b587c769f80135b2aa13a2a991e67ce5a34eb08993a6d40` 收紧为 `469 / e45e5d937d7592690489810ee0072e20fd2f827a23e7b25bbdacd01b3983cddd`，英文保持 `352 / 750ac6bd4461633d25ce700243f9f52bbf52835fc51629591be469ace1e68cc3`。
- `docs/AI_USAGE_GUIDE.md` 的 Carousel 章节已从签名清单重写为完整指南：覆盖两个构造入口、全部参数/枚举、controlled/uncontrolled ownership、`NativeCarouselController`、`NativeCarouselDslScope`、`NativeCarouselItemScope`、data-list/DSL/custom slot 示例、手势/RTL/三端差异、主题和性能。公开 API symbol 缺口从 `63 / dc47e397402e6838b7873597b07ee11880314e1f1e9e4a245c78df2b4058ebfd` 收紧为 `60 / be20c51eefe39232b75182170edf06f842d884a5a48bc26d9c68b528ab166049`；函数示例缺口从 `94 / d243b0077d848cb1fe1f0b061cc31316597360f3482699fe518b855477cdb107` 收紧为 `93 / eaf3498b1ad61251853c32c7dcb1825d2cf373a52c62f2abc34ac6b7c9e4b4ec`。
- 新增 common `NativeCarouselTest`，覆盖 PointerType 分流、RTL 主轴、Hover fallback、Naive 键盘与交叉轴忽略、direct clamp/loop navigation、fractional display total、多页/auto drag destination、autoplay delay 和 DSL key/fraction。验证通过 focused Desktop、Android host、真实 Chromium Wasm、完整 `:nativeui:desktopTest :demoShared:desktopTest`、`:androidDemo:assembleDebug` 与 `:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`；APK/Web distribution 已核对新 component/demo i18n。`adb devices -l` 为空，无法补 Android 真机触摸、触控笔或 RTL 拖拽截图。`http://localhost:8765/` 返回最新 distribution，但内置浏览器仍停在 `Loading NativeUI docs`，console 无应用 error、只有 Electron CSP warning。

## 2026-07-11 Anchor 绝对几何、稳定身份与 Web 启动修复

- 本批对照 Naive UI `src/anchor/src/Anchor.tsx`、`AnchorLink.tsx`、styles、tests 与 basic/affix/ignore-gap/scroll-to demo 收口 Anchor。target 注册只保存文档内绝对 `scrollTop` 和高度，active 判定时再减当前 scroll；滚动观察改用 `snapshotFlow`，不再每个滚动帧重写所有 target 坐标。rail/background 动画值在 layout/draw 阶段读取，避免动画帧重组整棵 Anchor。
- href 只接受 `id` 或单个 `#id`；空串、`#` 与多个 fragment 均拒绝。controller 的快速连续命令使用 serial，最后命令获胜；绑定释放时只清理自己安装的 callback。`NativeAnchorHost` 会去重共享 state，`additionalStates` 用于同一文档存在多个滚动状态的显式注册。
- `NativeAnchorLinkSpec` 与 DSL `link(...)` 新增可选稳定 `key`。唯一 href 默认按 href 保持身份，重复 href 回退位置身份，显式 key 使用独立命名空间；动态插入、重排或重复 href 场景应传 key。Android/纯触屏 Web 跳过 hover collection；controller top、bound 和 target 坐标均为物理像素，文档和 KDoc 已明确单位与无效目标行为。
- Anchor demo 已移除 `padding(start = 200/400.dp)` 等桌面宽屏假设，ignore-gap、viewport/document 与 TOC 在紧凑宽度下改为响应式排列。API、zh-CN/en-US i18n、`DemoBundledI18nTest` 与 `docs/AI_USAGE_GUIDE.md` 已同步 state/controller ownership、`NativeAnchorHost`/`NativeAnchorViewport`、href、key、像素、last-command-wins、affix、三端差异和大目录性能建议。
- Web demo 不能在 `ComposeViewport` 已挂载后再异步从 bootstrap UI 切换到完整 `RebuiltApp`；该路径在 Wasm 上可能永久停在 `Loading NativeUI docs`。现在 `webDemo` 在创建 viewport 前完成 `DemoI18n.loadBundled()`，并通过 `NativeUiDemoApp(initialI18nResult=...)` 注入。demo 一次性等待 UI 帧统一走 `demoAwaitUiFrame()`：Desktop/Android 使用 `withFrameNanos`，Wasm 使用 `delay(16L)`，避免 Web 首屏等待 Compose frame 时停滞。
- Web host 用不可见的 `data-native-ui-stage="rebuilt interactive ready"` 暴露启动就绪状态。最新 development distribution 已在内置浏览器确认约 10 秒内进入 ready 且标题恢复为 `NativeUI Web Demo`；这明确取代同日早先各条“Web 仍停在 `Loading NativeUI docs`”的环境结论。Canvas GPU 截图接口仍可能超时，不影响 DOM readiness 证据。
- 新增/迁移到 common 的 `NativeAnchorTest` 覆盖绝对 target、当前滚动减法、bound/ignoreGap、相同 top、href 校验、controller 过滤、DSL key 和嵌套。验证通过 focused Desktop/Android host、完整 `:nativeui:desktopTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、完整 `:demoShared:desktopTest`，以及最终 `:desktopDemo:compileKotlinDesktop :androidDemo:assembleDebug :webDemo:wasmJsBrowserDistribution`。Android 完整 host 测试仍有既有 ICU/grapheme 失败，Anchor 专项通过；`adb devices -l` 为空。
- AI 指南公开 API symbol 缺口收紧为 `58 / 31404581deb0486b1ad79f942996cfa40fd98786ad0c57272a1656781b0110af`，公开函数示例缺口收紧为 `89 / 8cad6a0e457c816769633d06442b3e0b807115be605087b83e9c13edd4074853`，`AiUsageGuideCoverageTest` 基线已同步。整体指南仍有其他组件债务，继续按组件批次收紧，不能视为全部完成。

## 2026-07-11 Form 异步并发、反馈竞态与完整使用指南

- 本批对照 Naive UI `src/form/src/Form.tsx`、`FormItem.tsx`、`interface.ts`、`utils.ts`、Form tests、15 个 en-US demo 与 API 文档收口 Form。`NativeFormController.validate()` 不再按表项串行等待，而是并发校验当前所有带 path 的注册项，最终仍按注册顺序聚合 errors/warnings；大型异步表单的提交延迟由各字段耗时最大值主导，不再累加全部字段耗时。
- 单个 FormItem 在 `first=false` 时会并发执行同一 error 组规则，只有 error 全部通过后才并发执行 warning 组；`awaitAll` 保持规则声明顺序。`first=true` 继续按声明顺序串行短路，error 继续优先并抑制 warning，与 Naive async-validator 的 first/level 语义一致。
- 自动 input/change/focus/blur 校验会取消该项上一个自动任务，并在请求时取得 commit serial；异步请求重叠时，每次显式 controller 调用仍返回自己的结果，但只有最后开始的有效校验能更新 UI feedback。`restoreValidation()`、path 变化与 dispose 会使在途旧结果失效，避免清空后旧错误再次出现。
- Form 与 FormItem controller 安装稳定 callback，释放时使用引用身份只清理自己安装的 action；controller ownership 仍是一对一，一个 controller 不应同时绑定两个活动 owner。FormItem 的 disabled 与外层 Form 使用 OR 语义，外层禁用不能由 item 的 `disabled=false` 解除；demo/API 已撤销“显式覆盖外层禁用”的错误说明。
- 新增 Desktop 并发回归：两个 FormItem validator 必须同时启动且结果保持注册顺序，同一项两个 async rules 必须同时启动且结果保持声明顺序。公共 `NativeFormCommitGateTest` 覆盖 latest-request-wins 与 restore invalidation，并已进入 Desktop、Android host 和真实 Chromium Wasm 测试。
- Form demo API、zh-CN/en-US 资源和 `DemoBundledI18nTest` 已同步字段/规则并发、last-started UI commit、restore invalidation、下一 UI 帧读取 model、disabled OR 与 controller ownership。Naive 的 15 个 demo 顺序保持不变；本批没有增加历史间接 i18n 债务。
- `docs/AI_USAGE_GUIDE.md` 的 Form 章节已从签名清单重写为完整指南：覆盖 `NativeFormRules` 路径、全部公开 Form 模型/枚举/结果、built-in 与 custom validator 返回语义、state ownership、null value 边界、Form/FormItem/FormItemGi、partial/custom trigger、自动 trigger、controller、custom input 的 `NativeFormItemState`/`NativeFormFieldState`、`NativeFormIsolatedContent`、三端差异和性能，并加入受控嵌套表单、部分规则、Grid 与自定义输入示例。
- AI 指南公开 API symbol 缺口从 `58 / 31404581deb0486b1ad79f942996cfa40fd98786ad0c57272a1656781b0110af` 收紧为 `50 / 1fe7933dc6e96e95ab1dfd323fc4661120fe6fbe1321eac55bd311c4caf5087a`；公开函数示例缺口从 `89 / 8cad6a0e457c816769633d06442b3e0b807115be605087b83e9c13edd4074853` 收紧为 `86 / 3af407ce0ab1980ff84d4aa3178145e5336e446791b2c57a0850ac2b39dce10b`。
- 最终验证通过：Form focused Desktop、Android host common gate、完整 `:nativeui:desktopTest :demoShared:desktopTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 与 production `:webDemo:wasmJsBrowserDistribution`。APK/Web production 均确认包含最新 Form 双语文案；`adb devices -l` 仍为空，因此没有 Android 真机软键盘 trigger 与异步反馈截图。

## 2026-07-12 DataTable 触控行交互、控制器与完整树状态修复

- 本批继续对照 Naive UI DataTable 的 column、sort/filter、selection、tree、pagination、virtual scroll 与 CSV 行为收口 DataTable。可点击行现在按真实 `PointerType` 分流：Touch/Stylus/Eraser 不再依赖鼠标主键状态，Mouse 仍只接受主键；可点击行增加 pressed 反馈，纯触控目标跳过 hover collector，不可点击行跳过 pressed collector，减少无效状态观察。
- `NativeDataTableController.sort(columnKey, order = Ascend)` 新增默认升序。未知列、Selection/Expand 列和 `sortable=false` 列统一 no-op；`sortable=true` 的远程列与带 comparator 的本地列都可接受，只有合法列的 `order=null` 才清除 sorter。controller 使用稳定 binding delegate，重组不再随 state key 重装 callback；dispose 只清理本表安装的 callback，一个 controller 仍只属于一个活动 DataTable。
- virtual scroll 现在 hoist `LazyListState`，`controller.scrollTo(top=...)` 在 `virtualScroll=true` 时同样有效。物理绝对 top 会按真实可变行高累计映射为 Lazy index/offset，累计使用饱和加法避免超过 `Int.MAX_VALUE`；非虚拟和虚拟模式的 controller top 单位都明确为物理像素。
- 树数据新增完整树 flatten。checked/expanded 回调返回的 row 列表包含折叠后代；本地 selection menu 的 All/None 面向完整过滤树，而不是只操作展开可见行。remote 模式只能操作响应中实际提供的 row。右键菜单继续只由 secondary pointer 触发，`x/y` 是 window-relative physical pixels；Android 触摸不隐式映射长按，触屏业务应使用 action column 或普通点击菜单。
- CSV 三端都返回 RFC 4180 风格文本，不直接创建平台文件。`keepOriginalData=false` 导出当前展示页，`true` 导出原始顶层输入数据；`fileName` 只是兼容元数据。DataTable demo/API、zh-CN/en-US i18n、`DemoBundledI18nTest` 与 `docs/AI_USAGE_GUIDE.md` 已同步全部父参数、column 字段、render scope、state ownership、pagination、tree/selection、controller、CSV、三端差异与性能建议。
- AI 指南公开 API symbol 缺口收紧为 `43 / b26cc2084d662e5f6214f6c94c4880dee4a87a7477ba990ba2cca7fa2b16179f`；公开函数示例缺口保持 `86 / 3af407ce0ab1980ff84d4aa3178145e5336e446791b2c57a0850ac2b39dce10b`。common `NativeDataTableVirtualColumnsTest` 新增 PointerType、hover/press、sort 校验、可变行高绝对滚动和折叠树遍历覆盖，DataTable 完整 Desktop 测试继续通过。
- 最终验证通过：完整 `:nativeui:desktopTest :demoShared:desktopTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 与 production `:webDemo:wasmJsBrowserDistribution`。JSON 与 `git diff --check` 均通过；APK 确认打包组件及 demo 的 zh-CN/en-US 资源。Android 宿主是 `enableEdgeToEdge()` 加 `WindowInsets.safeDrawing`，保留可见系统状态栏/导航栏但内容避让，不是 immersive fullscreen；长截图中手势条出现在拼接位置不属于文档高度。当前启动会等待 i18n 注册后再挂载主界面，移动菜单还使用可读 fallback，不会再显示 `demo.theme.*` / `demo.language.*`。Web production 已确认标题 `NativeUI Web Demo`、stage `rebuilt interactive ready` 且无应用 error；Canvas 截图接口仍超时。`adb devices -l` 为空，因此没有 Android 真机触控与系统栏截图。

## 2026-07-12 AutoComplete 自定义输入控制器、键盘视口与触屏反馈修复

- 本批对照 Naive UI `src/auto-complete/src/AutoComplete.tsx`、interface/utils、tests 与 9 个 en-US demo 收口 AutoComplete。组件继续保持纯受控 `value/onValueChange`，没有引入隐式 `defaultValue`；`null` 与空字符串都显示为空，但 clear/`clearAfterSelect` 仍可通过回调保留 null 语义。
- 原自定义 `input` slot 只能转发值、焦点和键盘事件，外层 `NativeAutoCompleteController` 却控制未渲染的内部 `NativeInputController`，因此 custom input 下 `focus()/blur()` 无效。`NativeAutoCompleteInputScope` 现在新增同一个 `inputController`，自定义 `NativeTextField/NativeTextArea` 转发后，外层 controller 可以控制真实输入。Demo 与 AI 指南示例都已同步这一必需契约。
- controller 改用稳定 `NativeAutoCompleteControllerBinding`，读取最新 input/disabled；安装 action 保持稳定，dispose 以函数身份只清理自己安装的 action。一个 controller 仍只允许一个活动 AutoComplete，旧 owner 晚释放不会误清新 owner。disabled 时 `focus()` no-op，`blur()` 仍会清理焦点。
- 选择语义提成公共测试策略：先以 `option.value` 调用 `onSelect`，再以 `option.label` 更新输入；`clearAfterSelect` 返回 null 并优先于 `append`，append 使用当前文本加 label。option `value` 与 group `key` 必须在各自集合唯一，作为 Lazy row 与 keyboard pending 身份。
- pending target 新增 O(1) key/position map；方向键仍跳过 disabled 并在首尾循环，但只在目标项离开可见 viewport 时滚动，目标已可见时不再每按一次就把它强制顶到菜单顶部。负 `menuMaxHeight` 统一 clamp 为 `0.dp`，最终仍受主题 medium option 高度、vertical padding 与 `menuMaxOptionCount` 上限约束。
- 共享 `NativeInternalSelectOptionRow` 现在读取 pressed interaction，Android/触屏 Web 即使没有 hover 也有选项按压反馈；AutoComplete lazy scrollbar 在 hover 或 `LazyListState.isScrollInProgress` 任一成立时显示，触摸滚动不再完全不可见。Desktop/Web 鼠标 hover 与 pointer cursor 保持不变。
- 新增 common `NativeAutoCompleteTest`，覆盖 label/value/clear/append、pending 首尾环绕、非法菜单高度、触屏 pressed/scrollbar、disabled controller 与 stale-owner cleanup；已通过 Desktop、Android host 和真实 Chromium Wasm。Demo API、zh-CN/en-US i18n 与 `DemoBundledI18nTest` 同步 selection order、唯一身份、键盘视口、controller ownership、平台和性能说明。
- `docs/AI_USAGE_GUIDE.md` 的 AutoComplete 章节已从签名清单重写为完整指南：覆盖全部参数、entry/group/input scope、state ownership、Form 触发、popup/slots、custom input/controller、键盘、软 IME、远程请求责任、三端差异和两个可迁移示例。公开 API symbol 缺口从 `43 / b26cc2084d662e5f6214f6c94c4880dee4a87a7477ba990ba2cca7fa2b16179f` 收紧为 `41 / 2d7e0762eac2099cd10a19ca2b0b97e7e2281a96fe9a6adbb6143f3056c6db53`；公开函数示例缺口从 `86 / 3af407ce0ab1980ff84d4aa3178145e5336e446791b2c57a0850ac2b39dce10b` 收紧为 `85 / 65039d0939bfefcb4787a83054b038c7e2232b3090a23b3eb2fd29560177edb1`。
- 最终验证通过：focused Desktop/Android host/真实 Chromium Wasm、完整 `:nativeui:desktopTest :demoShared:desktopTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 与 production `:webDemo:wasmJsBrowserDistribution`。JSON 与 `git diff --check` 通过；APK/Web production 均直接读取到新增双语文案。Web 重载后标题 `NativeUI Web Demo`、stage `rebuilt interactive ready` 且无 error 日志。`adb devices -l` 仍为空，没有 Android 软键盘、触摸 pending 或外接键盘实机截图。

## 2026-07-12 Mention 受控空值、多前缀与光标弹层修复

- 本批对照 Naive UI `src/mention/src/Mention.tsx`、interfaces、utils、tests 和全部中英文 demo 收口 Mention。两个公开 overload 都新增 `controlled`：`value != null` 自动受控，`controlled=true + value=null` 表示受控空输入，否则 `defaultValue` 只初始化内部状态。输入实现统一迁到 state-based `BasicTextField`，受控回调拒绝变更时可以恢复外部值与 selection。
- prefix 解析支持单值、多值、多字符、重叠前缀和 emoji；空前缀条目会丢弃，空集合回退 `@`，重叠时选择离光标最近且最长的前缀。separator 支持多字符，空值回退空格；选择项时保留用户输入的前缀，只替换当前 pattern，不重复已有 separator，并把 caret 放到完整 separator 之后。早期记忆中“多字符 prefix 只 `take(1)`”的取舍已经失效，后续不能再据此收窄 API。
- 单行与 textarea 分别持有显式横向/纵向 `ScrollState`，caret popup anchor 会扣除当前文本滚动偏移；popup gap/margin 使用 density-aware dp-to-px。Textarea 行高由 `sp` 通过当前平台 `Density` 转成物理 `Dp`，因此会遵循 Android 14+ 的非线性字体缩放曲线，不能在 common test 中假设 `20.sp * fontScale=2` 必然等于 `40.dp`。
- controller 使用稳定 `NativeMentionControllerBinding`，disabled 时 focus no-op，blur 仍关闭菜单并清焦点；安装和释放按函数身份保护，旧 owner 晚释放不会清理新 owner。首次以未聚焦状态组合不再错误触发 `onBlur`。
- 过滤缓存现在包含 `filter` 回调，label 测量按 options/text style 缓存；enabled option position 使用 O(1) map。方向键只在 pending item 离开 viewport 时滚动，触摸滚动期间显示 scrollbar；负 menu height 和 scrollbar width 会 clamp。自定义 render、loading/empty、keyboard、remote request ownership 与三端差异均已同步到 demo/API/i18n 和 `docs/AI_USAGE_GUIDE.md`。
- 新增 common `NativeMentionTest`，覆盖 controlled-null、multi-character/emoji/nearest prefix、多字符 separator、selection/caret、首次 blur、pending wrap、菜单/scrollbar 几何、平台字体缩放、caret scroll offset 与 stale controller owner。AI 指南公开 API symbol 缺口收紧为 `40 / 9625aa8aee6623c71756094c9f0cf76bee50ad7d6dd4d6b0c21e98750cefea32`；公开函数示例缺口收紧为 `84 / 37035376f64a6d02f7dd39f2ce533af1248f8f78f93df4c9dd4d168f0f49e87d`。间接 i18n 债务为 zh-CN `460 / a19d1a5c4be45f3e49330262cc0b32e01aa8041bd6f5dc5e8ac566d78e7e830c`、en-US `344 / 37745f006e8edeeaa4bbddd71055999afa02b82783362703cab6a3390d13f949`。
- 最终验证通过 focused Desktop/Android host/真实 Chromium Wasm、完整 `:nativeui:desktopTest :demoShared:desktopTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 与 production `:webDemo:wasmJsBrowserDistribution`；JSON 和 `git diff --check` 通过，APK/Web production 均确认包含 Mention、主题与语言双语资源。`adb devices -l` 为空，没有 Android 真机输入法、字体缩放或系统栏截图。`http://localhost:8766/` 的 production 标题为 `NativeUI Web Demo`，本次内置浏览器未报告应用 error，但只创建了 Compose host div、未创建 Canvas；真实 Chromium Wasm 测试和 production distribution 均成功，后续仍需浏览器页面级视觉复核。

## 2026-07-12 Radio 受控空值、键盘组与 RTL 边框修复

- 本批对照 Naive UI `src/radio/src/Radio.tsx`、`RadioGroup.tsx`、`use-radio.ts`、styles、tests 和全部官方 demo 收口 Radio。`NativeRadioGroup` 新增 `controlled`：`value != null` 自动受控，`controlled=true + value=null` 表示受控空选择，否则 `defaultValue` 只初始化内部状态。`onUpdateValue` 本身不再错误地把组变成受控；`defaultValue`、Radio/RadioButton 的 `defaultChecked` 后续参数变化也不会重置用户选择。
- 组内新增稳定 keyboard registry。Right/Down 移到下一个 enabled + focusable item，Left/Up 移到上一个，跳过禁用项并首尾循环；Space/Enter 在 key-up 选择当前项。Radio 与 RadioButton 使用 `selectable(selected, Role.RadioButton)`，Group 使用 `selectableGroup + focusGroup`，不再只有 role 而缺少 selected semantics，也不再叠加 `focusable + selectable` 两个焦点节点。
- Form focus/blur 改为监听整个 focus group 的 `hasFocus`，子项之间移动不会先 blur 再 focus。disabled 继续按 item、group、FormItem OR 合并，子项 `false` 不能解除外层禁用。`name` 仍不是 Canvas 平台的原生 input 分组机制，但 item/group 合并值现在写入自定义 Compose semantics metadata；实际互斥必须使用 `NativeRadioGroup`。
- `NativeRadioController` 改为稳定 binding，实时读取 enabled/focusable；旧 owner 释放只按 action 身份清理，不会清掉新 owner。`focus()` 在 disabled 或 `focusable=false` 时 no-op，`blur()` 保留清理 Compose focus。一个 controller 仍只属于一个活动 Radio 或 RadioButton。
- 纯触屏 Android/Web 不再收集 hover state，只保留 pressed feedback；Desktop 和鼠标 Web 保持 hover。连续 RadioButton 的自定义 border path 现在按 `LayoutDirection` 映射 start/end 圆角、外边框与 separator，修复 RTL 下背景圆角已镜像但绘制边框仍停留在 LTR 物理侧的问题。
- 新增 common `NativeRadioTest`，覆盖 controlled-null、uncontrolled default、name inheritance、方向键 offset、跳过禁用与 wrap、registry focus/select 同步、RTL 物理边缘和 stale controller owner。Focused Desktop、Android host 和真实 Chromium Wasm 均通过。
- Radio demo 保留 Naive 官方 basic/group/button-group/size 顺序，并接入仓库已有的 focus/controller、RTL、受控确认和自定义 content 场景，共 8 张显式 i18n 卡片。API 表完整覆盖 Radio、RadioButton、RadioGroup、controller、keyboard、semantics、RTL、name、平台与性能；zh-CN/en-US 资源和 `DemoBundledI18nTest` 同步。历史间接 i18n 债务保持 zh-CN `460 / a19d1a5c4be45f3e49330262cc0b32e01aa8041bd6f5dc5e8ac566d78e7e830c`、en-US `344 / 37745f006e8edeeaa4bbddd71055999afa02b82783362703cab6a3390d13f949`。
- `docs/AI_USAGE_GUIDE.md` 的 Radio 已从签名清单重写为完整章节：包含全部公开 API、受控/非受控表、回调语义、分段按钮、content/label、Form、controller、键盘、semantics、name 的 Canvas 差异、RTL、三端表和性能建议，并加入可迁移的 nullable group、button group 与 controller 示例。公开 API symbol 缺口从 `40 / 9625aa8aee6623c71756094c9f0cf76bee50ad7d6dd4d6b0c21e98750cefea32` 收紧为 `39 / 2776a9ab20779a24cd44605591d6f286946d8bde0effeaff7d964cc69c42a54b`；函数示例缺口从 `84 / 37035376f64a6d02f7dd39f2ce533af1248f8f78f93df4c9dd4d168f0f49e87d` 收紧为 `81 / 47f29af984041ccd308640aee40c7a06a47d50094a0a76663eadd365e279bda8`。
- 最终验证通过完整 `:nativeui:desktopTest :demoShared:desktopTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 与 production `:webDemo:wasmJsBrowserDistribution`；JSON、`git diff --check`、APK/Web 双语资源检查均通过。`http://localhost:8766/` 标题为 `NativeUI Web Demo`、stage 为 `rebuilt interactive ready` 且无应用 error，但内置浏览器仍未创建可截图 Canvas。`adb devices -l` 为空，因此没有 Android 真机触摸、TalkBack、外接键盘或 RTL 截图。

## 2026-07-12 Slider 状态、轴向拖动、RTL 与可调节语义修复

- 本批对照 Naive UI `src/slider/src/Slider.tsx`、utils/interface、tests 与全部中英文 demo 收口 Slider。`NativeSlider` 新增 `controlled`：非 null `value` 自动受控，`controlled=true + value=null` 表示受控空值，单值显示 `min`、range 显示 `min/min`；否则 `defaultValue` 只初始化一次。`range`、边界、step 或 marks 改变时归一化当前非受控值，不再重新播放 defaultValue。
- 边界、value、step 与 marks 现在统一过滤非有限数。非有限 min/max 回退 0/100，`min > max` 按升序交换；非法 Fixed step 保持当前值。科学计数法步长（如 `1e-7f`）可正确计算小数精度，并复用公共十进制 HALF_UP 舍入路径。归一化结果未变化时不再重复派发两个 update 回调或 Form input/change。
- 水平与垂直拖动改用轴向 gesture detector，减少 Android/Web 触屏 Slider 抢占父级交叉轴滚动。轨道点击也产生一对 `onDragStart/onDragEnd`；拖动结束保留真实鼠标 hover，不再让仍停在滑块上的 Tooltip 突然消失。焦点现在显示对应 Tooltip，四个方向键均按 orientation/reverse 工作。
- 水平 Slider 使用统一物理方向模型：RTL 将 min 放在物理右侧，reverse 再次反转；thumb、fill、marks、mark labels、Tooltip、pointer position 与 Left/Right 键全部同步。水平位置改用 absolute alignment/offset，避免 Compose LayoutDirection 二次镜像；垂直方向不受 RTL 影响。
- 每个 handle 新增 `ProgressBarRangeInfo`、`setProgress`、disabled、stateDescription 与方向元数据；辅助功能更新复用相同步进/marks sanitizer。纯触屏平台跳过 hover collector。轨道颜色动画下沉到 rail 子树，颜色帧不再重组全部 marks、handles 与 Tooltips。
- 新增 common `NativeSliderTest`，覆盖受控空值、异常边界/值/step、科学计数法精度、重复更新门禁、RTL/reverse 指针与键盘方向、焦点 Tooltip 和离散 semantics steps；focused Desktop、Android host 与真实 Chromium Wasm 均通过。
- Slider demo 现在包含官方场景加 RTL、受控空值共 16 张显式双语卡片，API 表同步全部参数、事件、值类型、状态所有权、归一化、拖动、键盘、semantics、平台与性能。间接 i18n 债务收紧为 zh-CN `431 / 4b9af28ccea9d0c193ca81aa1dc8a1a080e0bb5892e9e646082f888503741a70`、en-US `323 / d59774a08192f9dab7abb958b838aaba8bf72c58343d27185f0c868614cf81fc`。
- `docs/AI_USAGE_GUIDE.md` 的 Slider 已从签名清单重写为完整章节，覆盖全部公开模型/API、三种 ownership、单值/range/multi、bounds/step/marks、Tooltip/slots、Form、拖动、键盘、semantics、RTL、三端差异、性能与三个可迁移示例。公开 API symbol 缺口收紧为 `37 / 393445f27a6e9abfb1901f88ad6acf15a22d003dc0d6cfa3655103e789b3276a`；函数示例缺口收紧为 `80 / f55e9a9c56ba2d74f7c83321e03c6c11110e0ed32498976d152b6e1a06e103f1`。
- 最终验证通过完整 `:nativeui:desktopTest :demoShared:desktopTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 与 production `:webDemo:wasmJsBrowserDistribution`；JSON、`git diff --check`、APK/Web 双语资源检查均通过。`http://localhost:8766/` 标题为 `NativeUI Web Demo`、stage 为 `rebuilt interactive ready` 且无应用 error，但内置浏览器仍没有 Canvas。`adb devices -l` 为空，因此没有 Android 真机触控、TalkBack、嵌套滚动或 RTL 截图。
## 2026-07-12 Rate 三端状态、RTL、无障碍与性能补齐

- 本批对照本地 Naive UI `src/rate/src/Rate.tsx`、`src/rate/tests/Rate.spec.ts` 以及中英文 7 个官方 demo/API，保留默认、尺寸、颜色、图标、半颗、只读和可清空顺序，并在 Compose 侧补入受控空值、RTL 半颗、键盘和进度 semantics。
- `NativeRate` 不再用本地 `committedValue` 乐观接管受控值。`value != null` 自动受控，`controlled=true + value=null` 表达受控空值；点击仍会更新非受控 shadow 以保持 Naive merged-state 的受控转非受控语义，但显示和 clearable 比较始终使用当前外部/非受控合并值。受控父级拒绝一次选择后，第二次点击不会被误判为清空。
- `cleared` 只抑制清空后的 hover 更新，不再强制渲染 0。受控父级拒绝 `null` 时会立即恢复外部值。触摸提交后清除按压预览，鼠标平台保留正常 hover 预览；`supportsMouseHover=false` 的 Android 和触屏 Web 不安装 Enter/Move/Exit hover 监听。
- `count` 负数按 0，非有限 value/defaultValue 按空值，有限值限制到 `0..count`。显示保持 Naive 的阈值语义，按 1 或 0.5 向下对齐；指针、键盘与 setProgress 只产生可选择的整数/半数。`NativeRateSize.Custom` 的非有限、0、负数 Dp 回退 Medium token。
- 半颗命中与裁剪统一按逻辑起始侧：LTR 为物理左半边，RTL 为物理右半边。Row 自身负责 index 顺序，组件不手工反转列表；Left/Right 键使用同一布局方向模型，Up/Down 始终增减，Home/End 跳到 0/count。
- Rate 根节点现在暴露 `ProgressBarRangeInfo`、`stateDescription` 和可编辑时的 `setProgress`。whole 模式 steps 为 `count - 1`，half 模式为 `count * 2 - 1`；readonly 保留焦点和值语义，但拒绝 pointer、keyboard 与 semantics 更新。
- 每颗 Rate item 被提取为独立组合子树，颜色、半颗 alpha 与缩放动画不再在整行循环顶层读取。完整激活/未激活只组合一份 icon，只有半激活需要底图与裁剪覆盖层；pointerInput 通过 `rememberUpdatedState` 持有最新回调，不因 value 更新重启。
- 新增 `NativeRateTest`，覆盖异常值与显示粒度、受控拒绝后的 clearable 比较、LTR/RTL 半颗命中和裁剪、方向键/Home/End、semantics steps/state description 与 Custom size 回退。专项已通过 Desktop、Android host 和真实 Chromium Wasm。
- Rate demo 改为 10 个显式双语卡片并补齐 Props、Events、尺寸/插槽类型、状态所有权、归一化、clearable、pointer、keyboard、semantics、RTL、Form、平台和性能 API 行。间接 i18n 债务收紧为 zh-CN `427 / 4e723193c4c91bc34ff2dbc041c763bca0139b849cee630231dbe8fe6cd46bf1`、en-US `319 / b7a6f78e25eca9250194a4477a10983b2f5639ec9d13756e7fc3df296000f571`。
- `docs/AI_USAGE_GUIDE.md` 的 Rate 从单行签名重写为完整章节，包含所有公开 API、三种状态所有权、受控/非受控示例、自定义图标、值/尺寸规则、事件顺序、键盘、RTL、semantics、Form、三端差异与性能。覆盖缺口收紧为 API symbol `36 / 8bcfacbd868aae311a41e45fd0c74d4f5dce056d4f48840188150f27a6953392`、函数示例 `79 / 0c5eabbc545ff92a66fe9b31c1e3246ef74038f93eb3fefc2bb58746d6615ce2`。
- 最终验证通过完整 `:nativeui:desktopTest`、完整真实 Chromium `:nativeui:wasmJsBrowserTest`、完整 `:demoShared:desktopTest`、Rate Android host 专项、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 和 production `:webDemo:wasmJsBrowserDistribution`；JSON、`git diff --check`、APK/Web Rate 双语资源检查均通过。`http://127.0.0.1:8766/` 已进入 `rebuilt interactive ready` 且无应用 error，但内置浏览器仍无法输出 Compose/Skia 画布截图。`adb devices -l` 为空，因此没有真机 TalkBack、触摸、外接鼠标与 RTL 视觉证据。

## 2026-07-12 DatePicker 受控空值、严格解析、三端文案与触屏性能补齐

- 本批对照本地 Naive UI `src/date-picker/src/DatePicker.tsx`、`props.ts`、`utils.ts`、panel 实现和中英文 demo/API 收口 DatePicker。当前机器没有基准文档写明的 `/mnt/public/project/github/naive-ui`，实际可用源码位于 `/mnt/code/project/github/naive-ui`。
- `NativeDatePicker` 新增 `controlled`。非 null `value` 或 `formattedValue` 自动受控，`controlled=true + value=null + formattedValue=null` 表示受控空值；默认值只初始化非受控状态一次，type/format/locale 后续变化不再重放 default。受控更新仍维护非受控 shadow，便于受控转非受控，但不会改变当前受控显示。
- 原始值与格式化值同时存在时，按 Naive UI 由 `formattedValue` 优先；无效 formatted input 保持空值，不回退 `value`。defaultFormattedValue/defaultValue 使用同一优先级。解析不再 clamp 或日期滚动，非法月、日、闰日、时分秒、季度和周会被拒绝；反向 `yearRange` 按升序归一化。
- `monthFormat`、`yearFormat`、`quarterFormat` 现在实际作用于对应面板网格。时间标签、Now、Confirm 和上一年/上个月/下个月/下一年不再硬编码中文，统一读取 NativeLocale；导航按钮保留本地化 semantics description。
- 纯触屏平台不再给 trigger、日期格、周行、年月列、时间列、操作按钮和导航按钮安装 hover listener/cursor，保留 pressed/click 路径。日期网格固定 42 格，年份和时间长列表继续使用 LazyColumn/PickerColumn；业务侧应保持 shortcuts、disabled callbacks 和 slot lambda 稳定。
- 新增 common `NativeDatePickerTest`，覆盖 controlled-null、formatted 优先级、无效 formatted 不回退、非法日期/时间/季度/周、闰日、反向 yearRange、可移植月/年/季度标签和格式化范围解析。Focused Desktop、Android host 和真实 Chromium Wasm 均通过。
- DatePicker demo 全部卡片改为显式 `titleKey/descriptionKey`，补受控空值示例、完整 API/状态/校验/平台/性能说明和双语资源断言。间接 i18n 债务从 zh-CN `427 / 4e723193c4c91bc34ff2dbc041c763bca0139b849cee630231dbe8fe6cd46bf1`、en-US `319 / b7a6f78e25eca9250194a4477a10983b2f5639ec9d13756e7fc3df296000f571` 收紧为 zh-CN `404 / 04fc8037a6fef63a392aef81932fbda4f8d3ae1fb504391793ccbe6de60a3747`、en-US `296 / 6f780ae20f3d387b7a50a62d304c14212dfbb887c2e4838519ad5b6810ef68c5`。
- `docs/AI_USAGE_GUIDE.md` 的 DatePicker 已从 DatePicker/TimePicker 合并签名重写为独立完整章节，覆盖全部公开 API/model/controller、portable raw/formatted value、ownership、格式与校验、draft/commit、actions/shortcuts/default time、disabled callbacks、slots、Form、controller、无障碍、三端差异和性能。公开 API symbol 缺口从 `36 / 8bcfacbd868aae311a41e45fd0c74d4f5dce056d4f48840188150f27a6953392` 收紧为 `34 / 4ad5fe5ebc80900d45b1df65c8c09d62b95586a436ec95e2f565e38ab6f6d7d4`；函数示例缺口从 `79 / 0c5eabbc545ff92a66fe9b31c1e3246ef74038f93eb3fefc2bb58746d6615ce2` 收紧为 `78 / 9bd5dca51a1007ab40e1d7b715359cfd971552657be034d7278660e5a93eafd6`。
- 最终验证通过 focused Desktop/Android host DatePicker tests、完整真实 Chromium `:nativeui:wasmJsBrowserTest`、完整 `:nativeui:desktopTest :demoShared:desktopTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 与 production `:webDemo:wasmJsBrowserDistribution`；JSON、`git diff --check`、APK/Web production 的 DatePicker demo 与 NativeLocale 双语资源均通过检查。`http://127.0.0.1:8766/` 返回 `NativeUI Web Demo`；`adb devices -l` 为空，因此没有 Android 真机软键盘、触摸、TalkBack 或外接鼠标证据。

## 2026-07-12 TimePicker 状态优先级、12 小时制、controller 与触屏性能补齐

- 本批对照本地 Naive UI `src/time-picker/src/TimePicker.tsx`、panel 实现和中英文 demo/API 收口 TimePicker。Naive 的 `formattedValue !== undefined` 与 `defaultFormattedValue !== undefined` 都优先于 raw value；Kotlin nullable API 需要额外 `controlled` 才能表达受控 null。
- `NativeTimePicker` 新增 `controlled`：非 null `value` 或 `formattedValue` 自动受控，`controlled=true + 两者均为 null` 表示受控空值。`formattedValue` 优先于 `value`，`defaultFormattedValue` 优先于 `defaultValue`；无效 formatted 字符串保持空值，不回退 raw。默认值只初始化一次，format/valueFormat/timeZone 或 default 参数变化不再重置用户状态。
- formatted 字符串没有日期字段，按当前日期和指定 `timeZone` 解析；raw Long 编辑时间时保留原时间戳的日期部分。受控更新始终维护非受控 shadow，受控显示仍完全由外部值决定。
- 12 小时制小时列修复午夜 `00` 错误：0 点和 12 点都显示 `12`，1..11/13..23 分别显示 `01..11`。存储值仍为 24 小时制；输入显示是否带 AM/PM 由 `format` 决定。
- `NativeTimePickerController` 改为稳定 binding，实时读取最新 disabled、value 和 popup 操作；`focus/open` 在 disabled 下 no-op，`blur/close` 仍可释放状态。新 owner 覆盖旧 owner，旧 owner dispose 只按 action 身份卸载，不会清掉新绑定。
- Android 和触屏 Web 的时间列不再安装 Enter/Exit hover listener 或 pointer cursor；Desktop 和鼠标 Web 保持 hover。候选列继续使用 LazyColumn，最大候选数为 24/60/60/2；业务侧应保持 unit specs、disabled callbacks 与 icon lambda 稳定。
- 新增 common `NativeTimePickerTest`，覆盖 controlled-null、formatted 优先且无效不回退、午夜/中午标签、controller 最新 disabled 状态和 stale owner；现有 runtime test 继续覆盖严格格式解析、12 小时格式与日期保留。Focused Desktop、Android host 和真实 Chromium Wasm 均通过。
- TimePicker demo 现在有 14 张显式双语卡片，新增受控空值示例，并完整覆盖 Props、Events、状态所有权、格式优先级、解析、提交时机、unit spec、触屏、controller ownership、平台与性能。间接 i18n 债务从 zh-CN `404 / 04fc8037a6fef63a392aef81932fbda4f8d3ae1fb504391793ccbe6de60a3747`、en-US `296 / 6f780ae20f3d387b7a50a62d304c14212dfbb887c2e4838519ad5b6810ef68c5` 收紧为 zh-CN `402 / d3dc0a8fa2cd0c7fd785b6e89772c2c43eec3db65cd40c043a11aaf3af2aed54`、en-US `294 / 189ed2ca1bccb6f6d39dda07e49a8bf9a3dca41785ca53ce5ae40bf7b590daac`。
- `docs/AI_USAGE_GUIDE.md` 的 TimePicker 已从签名清单重写为独立完整章节，覆盖全部参数、controller/unit/action/placement/disabled-time 类型、五种 ownership、raw/formatted 示例、格式/解析/时区、即时更新与 Confirm 语义、unit specs、disabled callbacks、12 小时制、Form、icon、controller、三端差异和性能。公开 API symbol 缺口从 `34 / 4ad5fe5ebc80900d45b1df65c8c09d62b95586a436ec95e2f565e38ab6f6d7d4` 收紧为 `32 / 5faf30b4d2013efdc5eab76a688dd51428bea48d2bcb9d97127c534598e8651b`；函数示例缺口从 `78 / 9bd5dca51a1007ab40e1d7b715359cfd971552657be034d7278660e5a93eafd6` 收紧为 `77 / c2d944d3b3854457c965a5fa7f5a0a79c5aa0a991f1e48866ffd67f9e43537ce`。
- 最终验证通过 focused Desktop/Android host TimePicker tests、完整真实 Chromium `:nativeui:wasmJsBrowserTest`、完整 `:nativeui:desktopTest :demoShared:desktopTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 与 production `:webDemo:wasmJsBrowserDistribution`；JSON、`git diff --check` 和 APK/Web production TimePicker 双语资源检查均通过。Web production 仍有既有的大 Wasm bundle 警告；`adb devices -l` 为空，因此没有 Android 真机软键盘、触摸列、TalkBack 或外接鼠标证据。

## 2026-07-12 Checkbox 受控空组、三态 semantics、回调归属与大组性能补齐

- 本批对照本地 Naive UI `src/checkbox/src/Checkbox.tsx`、`CheckboxGroup.tsx`、tests 和中英文官方 demo/API 收口 Checkbox。Naive 的 Group `value=null` 与 prop 未传是不同状态；Kotlin nullable API 需要 `controlled` 才能表达受控空组。
- `NativeCheckboxGroup` 新增 `controlled`：非 null `value` 自动受控，`controlled=true + value=null` 表示受控空组，否则 `defaultValue` 只初始化一次。Group 和独立 Checkbox 的 default 参数后续变化不再重置用户状态；受控更新仍维护非受控 shadow，便于受控转非受控。
- Group 成员判断从每项 `List.any` 改为 remembered Set，组合大量选项时从 O(n) 降为 O(1)。回调仍保留原 List 顺序；删除和 Naive 一样只移除第一个匹配值，新增值不会重复追加。选项 identity 应有稳定 equals/hashCode，推荐 String/Number。
- 组内 Checkbox 点击现在只调用 `NativeCheckboxGroup.onUpdateValue`，不再错误地同时调用 item `onUpdateChecked` / `onCheckedChange`；Group update 统一触发一次 Form input/change。独立 Checkbox 继续同时支持业务值回调和 Boolean 便利回调，并在受控时更新 shadow 而不接管显示。
- `min` / `max` 负值按 0；到达 min 时已选项禁用，到达 max 时未选项禁用，Group.toggle 内再次执行边界门禁。单项显式 disabled 仍优先于 Group/FormItem disabled，但 min/max 门禁不会被显式 false 绕过。
- Checkbox 根节点改用 `triStateToggleable`，暴露 `ToggleableState.Off / On / Indeterminate` 与 `Role.Checkbox`。不再叠加 `focusable + clickable` 两个焦点节点，改用 `focusProperties.canFocus` 控制同一个 toggleable 焦点目标；Space/Enter key-up 切换，Space key-down 防止页面滚动。
- `NativeCheckboxController` 改为稳定 binding，实时读取 focusable/interactive；新 owner 覆盖旧 owner，旧 owner dispose 不会清掉新绑定。纯触屏 Android/Web 不收集 hover 或安装 pointer cursor，仍保留 pressed 动画和整行点击区域；RTL 由 Row 自动镜像 box/label 顺序。
- 新增 common `NativeCheckboxTest`，覆盖 Group 受控空值、列表顺序与单项删除、min/max 方向门禁、三态 semantics 优先级、controller 最新 enabled 和 stale owner。Focused Desktop、Android host 与真实 Chromium Wasm 均通过。
- Checkbox demo 保留 Naive 官方 basic/size/group/grid/indeterminate/controlled/event/custom-value/focus 顺序并保留 RTL 调试卡，共 10 张显式双语卡片；Group 示例改为真实 `controlled=true + value=null`。API 文档完整覆盖 Checkbox、Group、controller/meta/action type、ownership、回调归属、limits、三态、键盘、Form、disabled precedence、触屏、RTL、平台和性能。间接 i18n 债务从 zh-CN `402 / d3dc0a8fa2cd0c7fd785b6e89772c2c43eec3db65cd40c043a11aaf3af2aed54`、en-US `294 / 189ed2ca1bccb6f6d39dda07e49a8bf9a3dca41785ca53ce5ae40bf7b590daac` 收紧为 zh-CN `401 / bec7fe19262305cd9680f248a79f9f80c1bd07b550727e3eb18a1b8afa2c48cf`、en-US `293 / 462f04914a5a3cddc809350ef4382343d3c330d519d4424487f18de2b57e0c02`。
- `docs/AI_USAGE_GUIDE.md` 的 Checkbox 已从三行签名重写为完整章节，覆盖全部公开 API/type、独立与 Group ownership、自定义值、受控空组、Group 回调归属、min/max、Form、indeterminate/keyboard/semantics、controller、三端差异和大组 LazyColumn 性能。公开 API symbol 缺口从 `32 / 5faf30b4d2013efdc5eab76a688dd51428bea48d2bcb9d97127c534598e8651b` 收紧为 `30 / 53c1e88e6b3552756ff111fabd0dde9ee8715f1c23856a243d8e41acc6bcb491`；函数示例缺口从 `77 / c2d944d3b3854457c965a5fa7f5a0a79c5aa0a991f1e48866ffd67f9e43537ce` 收紧为 `75 / 0ab9b9c5dbd0a5c9ca3cda33c8e4d692c0debb85e40d2416e533fddfeee896ef`。
- 最终验证通过 focused Desktop/Android host Checkbox test、完整真实 Chromium `:nativeui:wasmJsBrowserTest`、完整 `:nativeui:desktopTest :demoShared:desktopTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 与 production `:webDemo:wasmJsBrowserDistribution`；JSON、`git diff --check`、APK/Web production Checkbox 双语资源检查均通过。`http://127.0.0.1:8766/` 返回 `NativeUI Web Demo`；`adb devices -l` 为空，因此没有 Android 真机 TalkBack、触摸、外接鼠标或大组滚动证据。

## 2026-07-12 当前目标的批量验证节奏

- 后续组件优先开发任务按 3–5 个组件组成一个验收批次。单个组件阶段完成 Naive UI 对照、实现、common 测试、demo/API/i18n 和 AI 使用指南更新，但不重复启动完整 Gradle 三端编译。
- 每批完成后统一运行 focused/common 测试、Desktop/Android host/Wasm 验证以及必要的 APK/Web production 打包，减少 Gradle daemon、Kotlin 编译和 Wasm 链接的重复开销。
- 修改公共底座、构建脚本、expect/actual 契约或遇到无法通过静态检查判断的高风险跨端问题时，可以在批次中提前做最小 focused 编译；批末仍执行完整验收，不能以批量验证为由降低三端兼容、测试和文档质量。

## 2026-07-12 Cascader、TreeSelect、Transfer 三组件批量收口

- 本批按新的 3–5 组件节奏，对照本地 Naive UI `src/cascader`、`src/tree-select`、`src/transfer` 源码、tests、demo 与 API 后，统一完成组件实现、common 测试、Demo/API/i18n、AI 指南和三端验收；单组件阶段没有重复启动 Gradle。
- `NativeCascader` 新增 `defaultValue`、`defaultValues` 和 `controlled`，`values` 改为 nullable，从而区分省略值、非空受控值、显式受控空值与非受控默认值。默认值只初始化一次，交互始终维护非受控 shadow。`onLoad` 不再错误依赖 `remote=true`；同一 typed value 的并发加载会去重并在成功、失败或取消后清理 loading 状态。`remote` 只关闭本地过滤和 hover 展开。
- Cascader 不再把 `Any` value 转为 String 作为 hover/loading identity，因此数字 `1` 与字符串 `"1"` 不冲突。每个 immutable options 快照建立一次 path、value 和 selectable-leaf 索引，selection/controller/display 不再为每个菜单项重复递归整棵子树。键盘补齐列内 Up/Down、层级 Left/Right、Enter/Space、Escape 与虚拟列表 pending 滚动。
- `NativeCascaderController` 改为稳定 latest-state binding；旧 owner dispose 不会清掉新 owner，disabled 时 focus/open/clear no-op，blur/close 仍可释放状态。Android、触屏 Web 和 remote 模式把 Hover 展开解析为 Click；触屏跳过 hover/cursor，清空按钮保持可达。
- `NativeTreeSelect` 同步新增 single/multiple 的 default 与 controlled-null ownership。`defaultExpandAll` 和 `defaultExpandedKeys` 只初始化一次；只有 `watchProps` 显式包含 `DefaultExpandedKeys` 才重放默认展开 key。`virtualScroll=true + consistentMenuWidth=true` 直接启用 NativeTree 虚拟滚动，不再等待 500 节点阈值。
- `NativeTreeSelectController` 同样使用稳定 binding，实时读取 disabled、选择、半选和 options 快照；焦点/表单 focus/blur 改由真实焦点变化触发。触屏平台跳过 trigger/tree-menu hover 与 cursor，并保持 clear 操作可达。
- `NativeTransfer` 新增 `controlled`，修复 `remember(defaultValue)` 导致 default 参数变化重置用户状态的问题。目标值按原顺序去重，重复无变化提交不再派发 update/change/Form；受控交互仍维护 shadow。Android 与触屏 Web 的目标行删除按钮常显且立即可点击，Desktop/鼠标 Web 继续 hover 显示，并跳过触屏无意义的 hover/cursor 监听。
- 新增 common `NativeCascaderTest`、`NativeTreeSelectTest`、`NativeTransferStateTest`，覆盖受控空值、typed identity、可选叶子缓存、touch hover fallback、目标值归一化、touch 删除可达、controller latest state 与 stale owner。
- `docs/AI_USAGE_GUIDE.md` 的 Cascader、Tree Select、Transfer 已从签名清单重写为完整章节，覆盖全部公开 API/model/helper、状态所有权、级联/勾选策略、filter/remote/lazy load、展开状态、controller、Form、键盘、插槽、三端差异、性能和可迁移示例。公开 API symbol 缺口从 `30 / 53c1e88e6b3552756ff111fabd0dde9ee8715f1c23856a243d8e41acc6bcb491` 收紧为 `28 / 0afab920fd5915f10ee4822b88eb9cb8ffac7abd3258b6157ad345412c0b131f`；函数示例缺口从 `75 / 0ab9b9c5dbd0a5c9ca3cda33c8e4d692c0debb85e40d2416e533fddfeee896ef` 收紧为 `72 / a85e991ebba4762f270909d44e421607ebd6e76f4307f98e4301cc4afb12e536`。
- Demo API 与懒加载示例已同步新语义，Transfer 新说明补齐 zh-CN/en-US。间接 i18n 债务从 zh-CN `401 / bec7fe19262305cd9680f248a79f9f80c1bd07b550727e3eb18a1b8afa2c48cf`、en-US `293 / 462f04914a5a3cddc809350ef4382343d3c330d519d4424487f18de2b57e0c02` 收紧为 zh-CN `397 / d9ad5139be87406434c201b1d3292710d0ea4806ae998462d7505cb7190a8011`、en-US `289 / 8491e3e1f9014018a85ac117f60b5fdad0b1ffd93b7fe966db3b30b3d404cc17`。
- 批量验证通过完整 `:nativeui:desktopTest`、三个组件 Android host focused tests、完整真实 Chromium `:nativeui:wasmJsBrowserTest`、完整 `:demoShared:desktopTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug` 和 production `:webDemo:wasmJsBrowserDistribution`；JSON、`git diff --check`、APK/Web 双语资源检查和 `http://127.0.0.1:8766/` 均通过。完整 Android host suite 仍有 5 个与本批无关的既有失败：3 个 grapheme counter 和 2 个 MessageFormat/动态语言包测试；本批三个 Android host 测试全部通过。Web production 仍有既有大 Wasm bundle 警告，`adb devices -l` 为空。

## 2026-07-12 Switch、ColorPicker、DynamicInput、DynamicTags 状态所有权与三端收口

- 本批按用户要求将四个组件完成后再集中编译。对照 Naive UI 实际路径 `/mnt/code/project/github/naive-ui` 下 Switch、ColorPicker、DynamicInput、DynamicTags 的实现、demo、API 与测试；约定路径 `/mnt/public/project/github/naive-ui` 仍不存在。
- `NativeSwitch` 新增 `controlled`，区分省略 `value` 与 `controlled=true + value=null`。默认值只初始化一次，受控/非受控交互都维护 uncontrolled shadow，无变化不重复派发回调或 Form 事件。根语义补齐 `Role.Switch`、`ToggleableState`、disabled/onClick；Space 在 key-up 提交，loading 阻止切换但保持可聚焦。Android 与纯触屏 Web 不安装 hover cursor，首次 `onFocusChanged(false)` 不再误触 Form blur。
- `NativeColorPicker` 的非受控默认值改为只从首次 `defaultValue/modes/showAlpha` 派生，`displayedMode` 不再因 modes 参数重放初始状态。controller 改为稳定、identity-safe 绑定：focus/open/clear 遵守最新 disabled，blur 清焦并关闭，blur/close 在 disabled 时仍可释放状态，旧 owner 销毁不能清除新 owner。Palette、trigger、Hue/Alpha、preview、mode selector 与 swatches 在触屏平台跳过 pointer cursor，hover 状态也按平台能力关闭；移除无行为的根 Enter listener。
- `NativeDynamicInput` 新增 `controlled`，受控 null 表示空列表；`min` 归一化到至少 0，`max` 归一化到至少 min。默认值只初始化一次，所有操作维护 shadow，无变化不派发；越界 Up/Down 完全 no-op，不触发 `onInput/onUpdateValue/Form`。Primitive 行继续使用位置 key，对象行保持 identity key，重建对象需要 `keyField`。
- `NativeDynamicTags` 新增 `controlled`，受控 null 表示空列表；负 max 归一化为 0。controller 改为稳定最新状态与 identity-safe owner：disabled 或达到 max 时阻止 activate，deactivate 始终可结束输入；旧 owner 不能清除新 owner。最大值只阻止新增，不阻止删除，无变化不重复派发 `onUpdateValue/onChange/Form`。
- 新增 `NativeSwitchTest`、`NativeColorPickerTest`、`NativeDynamicInputTest`、`NativeDynamicTagsTest`，覆盖受控空值、默认派生、边界、无效排序、controller 最新 disabled/max 与 stale owner。四页 Demo/API 新增受控空值/空列表示例、状态/平台/性能说明和显式 zh-CN/en-US key；`DemoBundledI18nTest` 同步锁定关键语义。
- `docs/AI_USAGE_GUIDE.md` 的 Switch、Color Picker、Dynamic Input And Dynamic Tags 已从签名清单重写为完整使用说明，覆盖公开 API、状态所有权、事件顺序、slot/controller 合约、Form、三端差异与性能边界。公开 API symbol 缺口从 `28 / 0afab920fd5915f10ee4822b88eb9cb8ffac7abd3258b6157ad345412c0b131f` 收紧为 `26 / 64b05783679221c752ef0708c3e809a07a534ed681076192139e791e8badd407`；函数示例缺口从 `72 / a85e991ebba4762f270909d44e421607ebd6e76f4307f98e4301cc4afb12e536` 收紧为 `69 / f67adbca16a84a91a9fd1afb0fc4a1b8dfd6dd4af1993704d7ea6d6545baf31a`。间接 i18n 债务收紧为 zh-CN `396 / a1ac5fc30809f6e4e2093a597914214840948cdac6e9747418a29bedc1f78b87`、en-US `288 / 01496d752491ca17c0476a8e1518b637d102e548e17efd8e57bb8885276cf484`。
- 验证通过：JSON 与 `git diff --check`、完整 `:nativeui:desktopTest`、完整 `:demoShared:desktopTest`、完整真实 Chromium `:nativeui:wasmJsBrowserTest`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDistribution`。Android host 实际运行了完整 176 项；本批四类共 12 项全部通过，整套仍只有既有的 3 个 `NativeGraphemeCounterTest` 与 2 个 `NativeConfigTest` MessageFormat/动态 locale 失败。
- APK 已确认包含更新后的 demo 双语 JSON，Web production distribution 也包含新增受控、controller 和触屏说明。`http://127.0.0.1:8766/` 正在提供最新 production 目录；内置浏览器已验证 ColorPicker、DynamicInput、DynamicTags、Switch 页面可进入、关键新增文案可见、控制台无应用 error，DynamicTags/Switch 首屏未见布局重叠。当前 `adb devices -l` 为空，因此本批没有 Android 实机截图；此前已完成的系统栏/全屏修复未回退。

## 2026-07-12 v0.3 发布元数据与 AI 使用指南收尾

- 发布版本统一为 Maven `0.3.0`、展示版本 `v0.3`。修改版本时必须同步 `nativeui`、`nativeXIcons`、`nativeTwemoji` 的 Gradle `version`，`NativeUiVersion.VERSION` / `DISPLAY_VERSION`，Android demo `versionCode`，README、中英文 AI 指南、Publishing、以及三个 Dokka module 页；不要只改依赖示例。
- `AI_USAGE_GUIDE.md` 的公共 `Native*` symbol 覆盖和 Kotlin fence 中的公共 composable 覆盖都由 `AiUsageGuideCoverageTest` 严格锁定为零缺口。合并标题也应保留就地可复制示例或明确交叉引用，避免检索只命中签名清单却丢失状态所有权和用法。
- `NativeTypedSelect<Number>` 以 Kotlin 运行时数值类型作为 option identity。`1`、`1L`、`1f` 和 `1.0` 不可混作同一个选项值；调用方应让 option 与受控 state 使用一个明确的数值类型。AI 指南必须保留该约束。
- `DemoI18nParityTest` 的间接文案债务审批基线为 zh-CN `395 / 431852da0b82c16593a32939c8c158bc2b419f43a23210a0a46b49c48cb9e15b`、en-US `287 / 43f336b99f0bbcabbe34e220fd46bc18b12a615b0bcce90f9ad56563ecc7cf49`。本次下降来自 Cascader 单选受控/非受控默认值说明（`f603d920`）在两份语言包中补齐；以后更新指纹前先核对新增/删除 source 文案及两份 JSON。
- 本次文档守卫验证：`bash ./gradlew :demoShared:desktopTest --tests xyz.labmem.compose.nativeui.demo.DemoI18nParityTest --tests xyz.labmem.compose.nativeui.demo.AiUsageGuideCoverageTest --rerun-tasks --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process --console=plain --quiet`。两项测试均通过，且 `git diff --check` 无输出。

## 2026-07-12 v0.3 跨端底座与发布验证补充

- `NativeLazyScrollbar` 不能为每次新测量结果重新排序全部项。`NativeLazyScrollbarEstimateIndex` 现在使用带子树 correction sum 的 AVL 树：测量更新与任意前缀估算都是 `O(log measuredItems)`，只保存实际测量过的偏差。固定 `itemSize` 仍是精确且最快的契约；变高行应给稳定的 `estimatedItemSize`。若提供 `estimatedItemSizeForContentType + itemContentType`，实现只均匀采样至多 64 个位置作为初始基线，随后由可见项实测值逐步校正，因此两个回调必须纯且 `O(1)`，未测量区域的 thumb 定位仍是估算。
- Android host test 的 `android.icu.text.BreakIterator` 与 `MessageFormat` 是可能抛异常的 stub，不能把它当真机 ICU。Grapheme 计数和 MessageFormat 现在在 ICU/Intl 失败时分别回退到 common 实现；fallback 覆盖 NativeUI 语言包所需的 named argument、plural 和 select 及常见 grapheme cluster。Android 真机继续优先 ICU，Web/Wasm 继续优先 `Intl.Segmenter` 与 `intl-messageformat`。fallback 的 plural category 故意只提供基础规则，不能被扩展成完整 ICU 替代品。
- `nativeXIcons`、`nativeTwemoji` 的 manifest source generator 必须是声明输入/输出的 `@CacheableTask`，不要把 Project 或 task state 捕获在 `doLast` 闭包中。`generateXiconsManifestSource` 和 `generateTwemojiManifestSource` 已能复用 Gradle configuration cache；改动生成器时需连续运行两次 `--configuration-cache` 验证第二次显示 reuse。
- v0.3 最终验证通过：完整 `:nativeui:desktopTest`、完整 `:nativeui:testAndroidHostTest`、设置 `CHROME_BIN=$HOME/.cache/ms-playwright/chromium-1228/chrome-linux64/chrome` 的完整 `:nativeui:wasmJsBrowserTest`、完整 `:demoShared:desktopTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDistribution`，以及两次图标 manifest generator 的 configuration-cache 运行。APK manifest 已确认 `versionCode=3`、`versionName=0.3.0`。`adb devices -l` 仍为空，故无 Android 真机触摸、IME 或辅助功能视觉证据。

## 2026-07-13 v0.3 发布产物独立消费者验证

- `:nativeXIcons:publishToMavenLocal :nativeTwemoji:publishToMavenLocal :nativeui:publishToMavenLocal` 已完整通过。资源模块的 generated manifest 会同时被 sources/Javadoc(Dokka) 归档读取；任务名可能是 `sourcesJar` 或 `dokkaGeneratePublicationHtml`，因此依赖匹配必须同时使用 `endsWith("sourcesJar", ignoreCase = true)` 和 `contains("dokka", ignoreCase = true)`，不能假设首字母大小写。
- Maven Local 已确认有根模块以及 `-desktop` JAR、`-android` AAR、`-wasm-js` KLIB / Compose resource zip。Android AAR 含 NativeUI compose resources；两套资源模块的 Wasm resource zip 都含 stored SVG bundle 和 metadata。
- 使用 `/tmp/nativeui-v3-consumer` 的独立 KMP 工程验证时，只声明 `mavenLocal()`、三个根坐标和 Kotlin `2.3.20` / Compose `1.11.0`，没有 `project(...)` 或显式 NPM dependency；`compileKotlinDesktop`、`compileAndroidMain`、`compileKotlinWasmJs` 和 `wasmJsBrowserDistribution` 均通过。
- NPM 坐标不会写进 Maven POM 或 Gradle `.module`，这是 KGP 的正常发布模型。`nativeui-wasm-js-0.3.0.klib` 根目录的 `package.json` 包含 `intl-messageformat: 11.2.10`；消费者解析 KLIB 后会把它写入自己的 Wasm package.json、yarn.lock 和 node_modules。独立入口直接调用 `NativeMessageFormat` 后，webpack 也实际打入 `intl-messageformat`，而非只有安装记录。发布验收必须跑 browser distribution，而不只跑 Wasm 编译；下游不应重复声明该 NPM 包，除非自身直接使用它。
- Kotlin `2.3.20` 的 Wasm 增量编译在临时消费者修改 source 后曾抛出 `WasmIrFileMetadata` 的内部 `ArrayIndexOutOfBoundsException`；`clean` 后重建通过且产物正确。遇到该堆栈时先清理消费者 build/incremental 输出再重试，不要把它误判为 NativeUI Maven/KLIB 解析失败。

## 2026-07-13 AI 使用指南三端收尾

- `docs/AI_USAGE_GUIDE.md` 现在以发布产物使用者为前提，补齐了 `commonMain` 依赖、Desktop `Window`、Android `ComponentActivity` bridge/manifest、Web/Wasm `ComposeViewport` 与 `index.html` 模板。根入口必须是 `NativeTheme`；`NativeConfigProvider` 只用于其内部的子树配置覆盖。
- Android bridge 文档必须区分生命周期：ColorPicker dialog 与 Android 13+ notification permission 要求 live Activity；Upload 建议从 Activity 安装（application Context 有库内 transparent picker fallback）；Image bridge 只使用 application Context。Activity recreation 后在 `onCreate` 重新安装，`uninstall()` 只用于刻意 teardown，上传 picker Activity 由 NativeUI AAR 自身贡献。拥有 `ComponentActivity` 的 Android app module 还要显式依赖 `androidx.activity:activity-compose`，并提供它实际导入的 Compose runtime/foundation/material3/ui 依赖。Android 9+ 对远程资源应优先 HTTPS；若确实使用 cleartext HTTP，宿主必须用按域名收敛的 Network Security Config 显式开启，`INTERNET` permission 本身不能解除该限制。Web/Wasm 文档必须明确容器、CORS、HTTPS/localhost notification、user gesture 和异步 i18n JSON 注册限制。
- `AiUsageGuideCoverageTest` 现扫描 `components`、`core`、`theme`、`i18n` 的公开 commonMain 顶层类型、值、CompositionLocal、expect/actual 和 factory/helper 函数；private/internal/protected 会排除。当前扫描为 757 个公开 API、213 个需要 Kotlin fence 的 composable/factory 入口，两类缺口均为 0。不要为了通过测试降低最小数量或接受非零基线；新增公共 API 时应先补可用说明和 Kotlin 示例。
- 本次验证通过：`bash gradlew :demoShared:desktopTest --tests xyz.labmem.compose.nativeui.demo.AiUsageGuideCoverageTest --tests xyz.labmem.compose.nativeui.demo.DemoI18nParityTest --rerun-tasks --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process --console=plain`，以及 `git diff --check`。`docs/PUBLISHING.md` 同步明确 `0.3.0` 已完成 Maven Local 独立三端消费者验证，但尚未确认 Maven Central 可用，远程发布后必须执行不含 `mavenLocal()` 的消费者验证。

## 2026-07-13 共享 Demo 示例代码查看与复制

- `DocDemoCard` 是 Desktop、Android、Web/Wasm 共用的示例卡入口。代码查看、复制和代码块渲染应继续集中在 `demoShared`，不要在三个 demo host 中分别实现。
- 卡头右侧固定使用 `ionicons5:CopyOutline` 复制实例代码，并以 `ionicons5:CodeOutline`（`<>`）切换代码区；新增可见文案必须同步 `demo/i18n/zh-CN.json` 和 `en-US.json`，键仍按中文源文案生成。
- 示例代码块统一使用 `NativeCode(code, language = "kotlin", trim = false)`，由组件负责语法着色、选择与横向滚动，外层只负责 demo 卡边框和间距，避免重复包裹 `SelectionContainer` 或手写滚动状态。
- 公共复制实现使用 `LocalClipboardManager.setText(AnnotatedString(code))`，调用必须直接位于点击回调中。Web/Wasm 浏览器剪贴板还要求 HTTPS/localhost 安全上下文与用户手势；失败时不应把异步写入移出原始点击回调。
- 本次验证通过 `:demoShared:desktopTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution` 和 `git diff --check`；已在本地 Web Demo 的 Avatar 页面目视确认复制/`<>` 图标与 `NativeCode` 展开代码区。

## 2026-07-13 Android Demo Launcher 图标

- Android Demo 的 launcher 图标唯一视觉来源是 `nativeui/src/commonMain/composeResources/drawable/logo_nativeui.svg`，即 Desktop `Window` 已使用的 NativeUI Logo；不要为 Android 维护另一份手绘 Logo。
- Android 8+ 通过 `mipmap-anydpi-v26/ic_launcher.xml` 提供自适应图标，使用同源 Logo 的高分辨率 foreground 和 `#F8FBFF` 背景；Android 7.1 及以下保留 mdpi 至 xxxhdpi 的标准 launcher PNG 回退。Manifest 的 `icon` 与 `roundIcon` 都指向 `@mipmap/ic_launcher`。
- 资源变更已通过 `bash gradlew :androidDemo:processDebugResources --no-configuration-cache --max-workers=1 --no-daemon --console=plain`；打包 Manifest 与各 density/adaptive 资源均已确认。后续改 Logo 时须重新栅格化这两组 Android 图标资源并做同样验证。

## 2026-07-13 Web 拉丁字形与 Android Code 崩溃修复

- Web 出现“中文正常、英文和数字为方框”不是编码或 i18n 问题。旧 `droid_sans_fallback_full.ttf` 的 cmap 只有空格和 CJK 等字形；`DemoTypography` 把它作为唯一字体后，Skia canvas 无法像 DOM `system-ui` 一样按缺字继续回退。Compose `FontFamily` 中并列两个相同字重字体也不是逐字形 fallback，不能用追加 Latin 字体修复。
- Demo 字体改为基于 OFL-1.1 `Noto Sans CJK SC Regular` 的当前文档字符子集 `nativeui_demo_regular.otf`，派生字体 family 重命名为 `NativeUI Demo Sans`，许可证随 Compose Resources 打包。字体同时保留 Basic Latin、常用西文/符号和现有中英文文档字形，继续只放 `demoShared`，不要上移到 `nativeui` 发布包。新增或修改可见文案后，若引入新字形，使用 `scripts/generate-demo-font.sh` 重新生成字体子集，并运行 `DemoFontCoverageTest` 与 Web 页面目视检查。
- Wasm 的 Compose Resources 字体必须使用 `preloadFont` 等待异步加载；Android/Desktop 可直接使用 Resource `Font`。加载完成前 `DemoTypography` 不挂载文档内容，避免先用缺字默认字体绘制后再抖动替换。
- Android 点击示例卡的 Code 图标闪退来自 `NativeCode` 默认高亮器的 Shell 变量正则。Android ICU 不接受旧表达式末尾未成对的 `}?`，而语言 profile 顶层急切初始化会让 Kotlin 代码块也触发 `ExceptionInInitializerError`。Shell 变量规则必须显式匹配 `$VAR` 或 `${VAR}` 两个完整分支，并拒绝半边花括号；修改高亮正则后需要 Android 真机首次展开代码块验证，JVM Android host test 不能替代 ICU 正则验证。
- Naive UI 对照来源为本地 `/mnt/code/project/github/naive-ui`：全局字体在 `_styles/common/_common.ts` / `_styles/global/index.cssr.ts` 使用浏览器 `system-ui` fallback；Code 在 `src/code/src/Code.tsx` 依赖注入的 highlight.js，不存在 Compose 轻量默认高亮器的正则初始化问题。
- 验证通过 focused NativeCode Desktop/Android host、完整 `:nativeui:desktopTest :demoShared:desktopTest`、`:desktopDemo:compileKotlinDesktop`、`:androidDemo:assembleDebug`、`:webDemo:wasmJsBrowserDevelopmentExecutableDistribution`、字体覆盖测试、JSON/script/diff 检查。Web 页面已目视确认中英文、数字和半角标点正常；原 Android 崩溃已在 SM-S9280/API 36 抓到 ICU 堆栈，但修复后复测时设备断开，最终 APK 已确认只包含新字体与 OFL 许可证、不再包含旧 Droid 字体。

## 2026-07-13 v4 个性化与交互扩展基线

- 后续 v4 必须以 `docs/V4_CUSTOMIZATION_SPEC.md` 为实施规范。它定义了基于既有 `NativeThemeOverrides` / `NativeComponentThemeOverrides` 的 token 覆盖链、稳定公开 anatomy、part style、part interactions、slot scope 和 primitive/headless API，不得另建平行主题或事件体系。
- v4 首期仅以 Button 与 Card 验证样式/交互/primitive 全链路，随后再扩展到 Input、Select、Menu 与复合数据组件。每次组件迁移仍必须完成 Naive UI 对照、三端 demo/API/i18n、AI guide 和相关测试；未使用 v4 API 时必须保持 v3 行为和视觉兼容。
- v4 demo 固定新增 `自定义样式 Customization` 菜单页。只要一个组件接入 v4 个性化能力，就必须在该页新增真实可运行的专属卡片，并登记到单一支持注册表；页面说明从注册表展示当前支持组件、公开 parts 和能力矩阵，不能展示未实现占位卡或维护多份手写列表。

## 2026-07-14 v4 P2 Input、Select、Menu 个性化契约

- 本批继续对照本地 Naive UI 实际路径 `/mnt/code/project/github/naive-ui` 的 Input、Select、Menu 源码、styles、demo、API 与 tests；约定首选路径 `/mnt/public/project/github/naive-ui` 仍不存在。
- Input 公开 anatomy 固定为 `root/input/prefix/suffix/clear/passwordToggle/count`，通过 `NativeInputStyle` / `NativeInputInteractions` 接入。仅真实文本输入拥有 focus；readonly 阻止编辑和 clear，但允许 focus、selection、context；loading 是可观察状态，不全局禁用；disabled 阻止操作事件。`NativeTextArea` 同步转发，P2 不为既有 `NativeFieldSlots` 伪造 slot scope。
- Select 公开 anatomy 固定为 `trigger/value/clear/arrow/menu/option/group/header/action`。重复项使用 `NativeSelectPartScope(key,nodeType)` 与 `NativeSelectPartState(pending)`；触发器子部位向 trigger 传播，弹层子部位向 menu 传播。clear/select/popup/Form 内置行为先执行，之后才派发 part 与区域 root；`NativeTypedSelect` 必须完整转发 style/interactions。
- Menu 公开 anatomy 固定为 `root/item/icon/label/extra/arrow/group/divider`。重复 part 使用 `NativeMenuPartScope(nodeKey,nodeType,level)` 与 `NativeMenuPartState(childActive)`；选择和展开先执行，再派发 part -> root。横向或压缩 Menu 内由 `NativeDropdown` 渲染的弹层行仍属于 Dropdown anatomy，不得伪造 Menu identity。
- P2 三组件都不新增 primitive。自定义样式注册表现在只收录已完成的 Button、Card、Input、Select、Menu；每个组件一张卡，卡内分别展示 token、part style 和 keyed interaction。P2 common 测试集中在 `NativeP2CustomizationTest`，锁定 readonly/loading/disabled、identity、状态字段、内置行为顺序和消费边界。

## 2026-07-14 v4 P3 Transfer 个性化契约

- 本批对照 `/mnt/code/project/github/naive-ui/src/transfer/src`、styles 与 demo；Naive 稳定结构为双面板、header/filter/list/item 以及 item 的 checkbox/label/close，Compose anatomy 固定为 `root/sourcePanel/targetPanel/header/filter/list/item/checkbox/label/close/empty`。
- `NativeTransferPartScope` 的固定面板身份为 `part + side`，重复选项身份为 `part + side + optionValue`。`NativeTransferPartState` 暴露 `checked` 并镜像到公共 `selected`；disabled Transfer 或 disabled option 不派发操作事件。
- Transfer 保持 built-in -> part -> root：选择、取消选择、全选、清空和 close 移除先提交 value/onUpdateValue/onChange/Form input/change，再派发语义事件；`consume()` 只停止 NativeUI part 到 root 传播，不撤销内置行为。
- Filter 的真实输入焦点映射到 `filter` part，Header 内置按钮焦点映射到对应 side 的 `header` part。自定义全列表 render 只保证外层 `list` anatomy，不伪造其内部节点。
- 默认 hover 行为与 v3 兼容：Desktop/鼠标 Web 继续 hover 展示目标 close，Android/触屏 Web 继续常显。context click 与 long press 独立，不互相合成。
- Transfer 不新增 slot scope 或 primitive。共享自定义样式注册表现在包含 Button、Card、Input、Select、Menu、Transfer；Transfer 一张卡覆盖 token、part style 与 `side + optionValue` interaction。
- 验证通过 `NativeP3CustomizationTest` Desktop/Android host、完整 `:nativeui:desktopTest :demoShared:desktopTest`、真实 Chromium `:nativeui:wasmJsBrowserTest`，以及 Desktop/Android/Web demo 构建。JSON 与 `git diff --check` 通过。

## 2026-07-14 v4 P3 Tree 个性化契约

- 本批对照 `/mnt/code/project/github/naive-ui/src/tree/src/TreeNode.tsx`、`TreeNodeContent.tsx`、`TreeNodeSwitcher.tsx`、`TreeNodeCheckbox.tsx` 与 `dnd.tsx`；Compose anatomy 固定为 `root/node/switcher/checkbox/prefix/label/suffix/dropIndicator/empty`。
- `NativeTreePartScope` 以 `part + nodeKey + level` 标识重复节点；`NativeTreePartState` 除公共状态外暴露 checked、indeterminate、highlighted、pending、isLeaf、checkboxDisabled、dragging 与 dropPosition。checkboxDisabled 只禁用 checkbox，不影响 node/label。
- 节点主操作保持 `built-in -> nodeProps compatibility -> part -> root`。Switcher/checkbox 有独立 owner，不冒泡成 node click；consume 只停止 v4 part 到 root。既有 nodeProps.onSecondaryClick 在 v4 context part/root 前运行。
- 拖拽手势开始/移动会取消待处理 click、double click、context 和 long press；拖拽释放不派发误点击。dropIndicator 的 before/after 命中区收敛到实际 2dp 线，inside 才覆盖节点外框。
- Tree 不新增 slot scope 或 primitive。共享自定义样式注册表新增 Tree 单卡，覆盖 token、keyed part style 和 nodeKey + level interaction；组件页、AI guide、双语 i18n 与 P3 common tests 同步更新。

## 2026-07-14 v4 P3 DataTable 个性化契约

- 本批对照 `/mnt/code/project/github/naive-ui/src/data-table/src/TableParts/Header.tsx`、`Body.tsx`、`Cell.tsx`、`ExpandTrigger.tsx` 与既有 Compose ownership；公开 anatomy 固定为 `root/table/header/headerCell/body/row/cell/selection/expand/expandedRow/summary/loading/empty/pagination`。
- `NativeDataTablePartScope` 的 row identity 是稳定 `rowKey`，cell/selection/expand identity 是 `rowKey + columnKey`，headerCell/summary 使用 columnKey。纵向/横向虚拟化、fixed 列、rowSpan/colSpan 与树形缩进继续使用同一 identity，不以组合位置或可见索引代替 key。
- DataTable 保持 `built-in -> rowProps/onRowClick compatibility -> part -> root`。selection/expand 控件独立拥有 click，不额外派发行点击；`consume()` 不撤销选择、展开、排序、筛选或兼容回调。既有 `rowProps.onContextMenu` 在 v4 context part/root 前执行。
- loading 同时禁止内置选择/展开/排序/筛选和 v4 操作事件；loading overlay 仍是独立可样式化 part。`NativeDataTablePartState` 额外暴露 checked、sorting、filtered、striped、fixed 与 columnType。
- DataTable 不新增 slot scope 或 primitive。共享自定义样式注册表新增 DataTable 单卡，覆盖 token、row/cell 状态样式与 rowKey + columnKey interaction。P4 首版范围收敛为 Checkbox、Radio、Switch、Tabs，避免“其余高频组件”成为无界任务。

## 2026-07-15 DataTable 行点击命中修复记录

- Naive UI 的 `rowProps` 直接挂在 `<tr>`，行点击命中整个数据行。Compose 侧原先自写 `nativeDataTableRowClick` 在 `Final` pass 等待释放，并依赖子节点消费状态；与横向滚动、文本选择和单元格内容组合时会造成命中区域碎片化，只在少量空隙触发。
- 2026-07-15 的第一版修复将数据行主点击改为整行 `Modifier.clickable`，解决了整行命中，但随后确认它会与默认 `SelectionContainer` 争抢手势，使表格文本无法拖选。该实现已由 2026-07-16 的非消费型短点击仲裁替代，不再作为最终方案。
- Desktop 回归使用 `ImageComposeScene` 读取真实行边界，分别点击文本区、单元格中部空白和行尾空白，并单独验证 selection 控件不冒泡。`nativeui` 的 `desktopTest` 为此增加仅测试使用的 `compose.desktop.currentOs`，不会进入发布依赖。
- 集中验证通过 `bash ./gradlew :nativeui:desktopTest :demoShared:desktopTest :nativeui:compileAndroidMain :nativeui:compileKotlinWasmJs --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process --console plain`，共 82 个任务成功；保留仓库既有 SDK XML、expect/actual Beta、Android deprecated API 和 `NativeTextField` 静态警告。

## 2026-07-16 DataTable 行点击与文本选择仲裁记录

- Naive UI 依靠浏览器在 `<tr>` 上绑定 `rowProps`，天然兼容整行 click 与文本选择；Compose 侧不能用整行 `Modifier.clickable` 等价替代，否则会消费 `SelectionContainer` 需要的手势。
- 最终的 `nativeDataTableRowClick` 在 `PointerEventPass.Initial` 旁观整行按下，并在 `Final` 检查子节点消费状态。移动超过 touch slop、文本选择或滚动消费移动、释放被消费时取消行点击；只有未被子控件接管且未形成拖动的释放才执行 `rowProps.onClick ?: onRowClick`。
- 行手势本身不消费 pointer change，默认单元格文本仍可由 `SelectionContainer` 拖选。selection、expand 和树形展开等独占子控件在 down 后消费事件，继续只执行自身操作，不额外派发行点击；v4 顺序仍保持 `built-in -> compatibility -> part -> root`。
- `PressInteraction` 保留触屏按压反馈，每次 press 都以 release 或 cancel 成对结束；手写 `semantics.onClick` 保留辅助功能点击入口。Pointer 类型仍按 Touch/Stylus/Eraser 不依赖鼠标按钮、Mouse 只接受主键处理。
- Desktop 回归覆盖文本区、单元格空白、行尾空白的整行短点击，真实绿色文本选择高亮且拖选不触发行点击，以及 selection/expand 子控件不冒泡；common 测试锁定 pointer 类型和 hover/press 反馈判定。

## 2026-07-15 Steps small 数字视觉居中修复记录

- Naive UI Steps small 指示器使用 22px 圆、14px 图标槽、14px 数字和 14px 行高；Compose token 数值已一致，但 `Text` 居中的是字体行框而不是数字可见字形，small 尺寸下 `1` 至 `4` 会明显偏向圆的下方。
- `NativeStepsSizeSpec` 为 small 数字增加内部 2dp 向上视觉校正，medium 保持既有位置；该校正只作用于默认索引文本，不影响 finish/error/custom icon、公开 API 或主题 token。
- Desktop 回归使用 `ImageComposeScene` 渲染四个 22dp small 指示器并读取 PNG 像素，逐一断言 `1`、`2`、`3`、`4` 的可见字形中心与圆心误差不超过 0.75px。专项 `NativeStepsTest` 通过；按阶段集中构建约定，本次未重复运行 Android/Wasm 和 demo 全量构建。

## 2026-07-14 v4 P4 个性化收口记录

- 本批对照 `/mnt/code/project/github/naive-ui/src/{checkbox,radio,switch,tabs}` 的源码、styles、demo、API 与 tests；首选 `/mnt/public/project/github/naive-ui` 在当前开发机仍不存在。
- P4 anatomy 固定为 Checkbox `root/box/mark/label`、Radio `root/indicator/mark/label`、Switch `root/rail/thumb/icon/checkedContent/uncheckedContent`、Tabs `root/nav/tab/label/close/add/indicator/prefix/suffix`。Radio 只接入 `NativeRadio`，不把同一 anatomy 伪造给 `NativeRadioButton`。
- 四个组件保持 `built-in -> hit part -> root`；`consume()` 只停止 part 到 root。disabled 控件不派发操作事件，Switch loading 阻止操作但保留 focus，Tabs 重复项身份固定为 `index + label`，滚动会取消待处理 click/long press。
- P4 不新增 primitive 或 slot scope。共享“自定义样式”注册表现包含 Button、Card、Input、Select、Menu、Transfer、DataTable、Tree、Checkbox、Radio、Switch、Tabs 共 12 个组件；每个组件一张卡，并同步组件 API、双语 i18n、AI guide 和 common 测试。

## 2026-07-14 Desktop 通知与托盘三平台收口记录

- Desktop 系统通知后端顺序明确为：Linux `notify-send -> AWT TrayIcon`，macOS `osascript -> AWT TrayIcon`，Windows/其他桌面 `AWT TrayIcon`。`NativeSystemNotificationManager.notify` 公共签名不变。
- Desktop demo 托盘后端顺序明确为：Linux `AppIndicator -> Dorkbox -> AWT`，Windows/macOS `Dorkbox -> AWT`。是否可用以真实安装结果为准，不再用恒真的 `isSupported()` 预判；托盘不可用时关闭窗口仍退出应用。
- Dorkbox 初始化超时后会标记取消并关闭迟到创建的 tray，避免后续 AWT fallback 已安装时再出现第二个托盘。系统通知入口不再依赖托盘安装成功，macOS/Linux 的原生命令后端可以独立使用。
- 后端顺序通过纯决策测试覆盖 Windows、macOS、Linux；真实通知展示、托盘图标和安装包仍必须在对应操作系统/桌面环境上验收。

## 2026-07-15 v4 全组件路线与 R1 公共协议

- v4 不再以首批 12 个组件为最终上限。正式路线记录在 `docs/V4_DEVELOPMENT_ROADMAP.md`：所有具有稳定视觉或交互结构的组件按 `full`、`root-only` 或 `inspection-only` 接入，预计约 89 个组件最终具备不同等级支持；Provider、离散服务和纯过渡能力不得伪造 anatomy/style/interactions。
- v3 使用项目提供的建议原文已纳入 `docs/NATIVEUI_0_4_SUPPORT_PROPOSAL.md`。上下文交互、Inspector、选择/高亮、组合统计、DevTools、可重排列表、Painter API 和 Desktop Window 均已进入 V4-R0 至 R7；Inspector 不是 IDE Layout Inspector，组合统计只能标记为库内插桩估算，Desktop Window 必须按 Windows/macOS/Linux X11/Wayland 降级。
- `NativePointerEvent` 在保持原三个构造参数顺序的基础上新增 `positionInWindow`、`targetBoundsInWindow` 和 `contextMenuAnchor`。指针/长按事件使用 Compose 窗口物理像素；没有附着指针坐标的键盘激活保持 null。`NativePartInteractionTracker` 统一从根坐标和命中 part bounds 生成这些字段，后续组件不得再自行换算同一类坐标。
- 新增 `NativeContextMenuAnchor` 和 `NativeContextMenu`。ContextMenu 复用 Dropdown 的 Manual 状态机；手动定位改为复用 `NativeFollowerPositionProvider`，因此 `flip`、窗口边缘翻转、viewport margin 与 placement 回调和普通 follower 一致。对照来源为 Naive UI 2.44.1 的 `src/dropdown/src/Dropdown.tsx`、`DropdownMenu.tsx`、`demos/zhCN/manual-position.demo.vue` 和 Dropdown API。
- Inspector 依赖方向固定为：`nativeui` 提供 `xyz.labmem.compose.nativeui.inspection` 下的受控 value/node/stats 模型、sink/registration、no-op sink、composition locals、`Modifier.nativeInspectable` 和无额外布局节点的 `NativeInspectableNode`；新模块 `nativeui-debug` 提供 `NativeInspectionState`、registry 和 `NativeInspectionHost`。关闭 Host 时供应 no-op sink并清理 root，普通内容不会安装坐标监听。
- `NativeInspectionValue` 不接受任意对象。输入内容等敏感值应省略或使用 `Redacted`；调用方不得为了 Inspector 对任意业务对象执行隐式 `toString()`。Popup 和多窗口后续必须使用独立 `rootId`，虚拟列表只登记当前已组合节点。
- R1 只完成公共协议和 debug registry/Host 骨架，尚未把首批 12 个组件批量接入 Inspector，也未实现选择、高亮和属性面板；这些属于 V4-R2，不能在文档中标记为已支持。
- Tabs 的 Customization 卡已经使用 `scope.index + scope.label + event.contextMenuAnchor` 直接打开 `NativeContextMenu`，Desktop/Web 右键和触屏 long press 共用强类型锚点但仍是独立事件。Web production 实测菜单在 tab 点击位置显示“重命名/关闭”，应用控制台无 error。
- 本批验证通过：`NativeCustomizationTest`、`nativeui-debug:desktopTest`、完整 `demoShared:desktopTest`、`desktopDemo:compileKotlinDesktop`、`nativeui/nativeui-debug` 的 Android 与 Wasm 编译、`androidDemo:assembleDebug`、`webDemo:wasmJsBrowserDistribution`、双语 JSON 解析和 `git diff --check`。保留既有 `NativeTextField` 多余安全调用/恒真条件、expect/actual Beta、Android deprecated API 与 Web bundle size 告警。
- 后续验证节奏按用户要求调整：完成一个完整阶段或组件族后再统一运行三端编译/打包；阶段内部只做静态检查和必要的快速定向测试，避免每个小改动重复触发昂贵构建。

## 2026-07-15 v4 R2 Inspector MVP 静态开发记录

- R2 已将 Button、Card、Input、Select、Menu、Transfer、DataTable、Tree、Checkbox、Radio、Switch、Tabs 接入 Inspector。每个组件使用一个 `NativeComponentInspection` 根；Select 根节点对应公开 `trigger`，避免同边界重复登记。公开子 part 复用现有真实布局节点，虚拟化内容只随当前组合项登记。
- `NativeInspectionState` 已提供 `selectionMode`、selected/hovered node、root/node/children 查询、`hitTest`、`selectAt`、`hoverAt` 和清理 API。命中固定按 parent 深度、较小 bounds、较晚 registration 决胜；registration order 在创建时固化，不能在延迟 attach 时读取全局计数。
- `NativeInspectionOverlay` 选择模式开启时在 Initial pass 拦截 press/release，使用窗口坐标命中并绘制 hover/selected 边界；标签展示 component、part 和物理像素尺寸，不展示 stableKey 或属性值。
- `NativePopupTransitionHost` 在检查开启时通过 sink 分配唯一 popup root，并用 `NativeInspectionRoot` 清空 parent identity。Popup 卸载由节点 registration 的 `unregister` 清理；多窗口同样必须给每个 Compose root 独立 host/rootId/overlay。
- Inspector identity 不允许任意对象 `toString()`。Menu/Tree 单 key 走安全标量转换；Transfer 使用 `side + optionValue`，DataTable 使用 `rowKey + columnKey`，任一非空组合部分不安全时整体不登记 stableKey。Input value 无条件使用 `NativeInspectionValue.Redacted`。
- `nativeui-debug` 使用 `foundation.Canvas`、Box 和 `BasicText` 实现 Overlay，因此 commonMain 必须显式依赖 `compose.foundation`，不能只依赖 runtime/ui。
- `nativeui-debug` 是独立可选发布 artifact，不只是仓库内 demo implementation。模块需要和 `nativeui` 一样接入 Dokka、sources/javadoc、Vanniktech Maven Publish、POM、签名与 Central credential gate；发布/独立消费者验证必须显式覆盖根坐标 `xyz.labmem.compose:nativeui-debug:<version>`。
- Customization 共享页面已新增 Inspector 卡、12 组件 capability 标记和双语文案；状态测试与源码守卫覆盖最深命中、同层小边界、后登记优先、选择/悬停、卸载、no-op sink、Popup root、12 组件单根插桩与 Demo 可达性。
- R2 阶段末统一构建通过：`nativeui-debug:desktopTest`、完整 `nativeui:desktopTest`、完整 `demoShared:desktopTest`、`desktopDemo:compileKotlinDesktop`、`nativeui/nativeui-debug` Android 与 Wasm 编译、`androidDemo:assembleDebug`、`webDemo:wasmJsBrowserDistribution`。Web production 输出的既有 bundle size 警告继续保留。
- `nativeui-debug:publishToMavenLocal` 已通过，根 metadata、Desktop JAR、Android AAR、Wasm KLIB/resources、sources、Dokka javadoc 和 POM 均生成。Dokka 无法下载 developer.android.com package-list 时只记录 warning，不影响本地发布成功；独立消费者解析仍应在正式 0.4 发布阶段补做。
- 首轮集中编译暴露并修复三项跨平台问题：公开 `selectionMode` 属性不能与 `setSelectionMode()` 共享 JVM setter 签名，应使用私有 state + 只读 getter；common/Wasm 不使用 JVM `MutableMap.putIfAbsent`；Compose `RowScope.weight` 不应显式导入内部同名符号。Dokka module 页标题必须使用 `# Module ...` classifier。
- Web production 页面已在内置浏览器挂载 1280×720 Compose Canvas，控制台无 NativeUI 应用 error。浏览器的 `Page.captureScreenshot` 对该 Canvas 持续超时，DOM 只暴露 Canvas/Shadow DOM 宿主，因此自动化未取得选择、高亮、Input Redacted 和 Popup 卸载的目视证据；本地服务保留供人工复核。

## 2026-07-16 DataTable 右固定列与分组表头修复记录

- 本批对照 Naive UI `/mnt/code/project/github/naive-ui/src/data-table/src/use-scroll.ts` 与 `TableParts/Header.tsx`。Naive 的右固定 offset 会递归覆盖分组父列和叶子列；Compose 分组表头不能直接用父列 key 查询只由叶子列生成的 offset，而应以覆盖区间最后一个叶子列作为右固定锚点。左固定分组对应使用第一个叶子锚点；固定阴影边界则分别使用左分组最后一个叶子、右分组第一个叶子。
- 右固定列放置使用扣除纵向滚动条后的有效表体 viewport，但是否取消右侧阴影仍使用真实横向 viewport。纵向滚动条可见性必须读取 `ScrollState.maxValue` 或 `LazyListState.canScrollForward/canScrollBackward` 的真实布局状态，不能再用基础行高和显式 `maxHeight` 估算；否则展开行和 `virtualScroll=true` 的默认 320dp 高度都会漏判。
- `NativeDataTableFixed.Left/Right` 对齐 Naive CSS 的物理 `left/right`，不随 Compose `LayoutDirection` 交换。父布局继续使用 `placeRelative`，固定坐标 helper 同时接收 layout direction、真实滚动 viewport 和有效固定 viewport，在 RTL 中换算 relative x，使表头、表体与 summary 仍分别贴物理左/右。
- 固定列专项测试同时覆盖纯 offset/viewport 规则和实际 `ImageComposeScene` 布局：两个右固定分组表头不重叠且与叶子列对齐、RTL 右固定列保持在物理右侧、未显式 `maxHeight` 的虚拟滚动表格自动避让纵向滚动条。固定列 demo/API/zh-CN/en-US 文案同步明确分组父列与叶子列使用相同 fixed，Left/Right 为物理方向。
- 本批集中验证通过 DataTable 专项 desktopTest（52 个相关测试）、`:demoShared:compileKotlinDesktop`、双语 JSON 解析和 `git diff --check`。保留既有 expect/actual Beta 与 `NativeTextField` 静态警告，本批未新增编译警告。

## 2026-07-16 Popup 退出动画完整性修复记录

- 本批对照 Naive UI `/mnt/code/project/github/naive-ui/src/_styles/transitions/fade-in-scale-up.cssr.ts` 与 `src/popover/src/styles/index.cssr.ts`。标准弹层进入使用 `cubic-bezier(0,0,.2,1)`，退出使用 `cubic-bezier(.4,0,1,1)`，opacity 与 scale 必须使用同一时长同步变化；Popover/Tooltip 的隐藏 scale 为 `.85`，普通选择器菜单通常为 `.9`。
- `nativeOverlayScaleLayer` 之前默认只缩放、不按 transition progress 改 alpha，导致 Select、TreeSelect、Cascader、AutoComplete、Mention、ColorPicker、DatePicker、TimePicker 等面板保持全不透明缩小后突然消失。共享默认现改为整层 fade + scale；确有不淡出需求的内部调用仍可显式传 `fadeSurface = false`。
- `NativePopupTransitionHost` 之前在写入 `targetVisible=false` 的同时开始 delay，动画 composable 可能到下一帧才观察到隐藏目标，因此卸载计时会比实际动画提前一帧；计时结束也可能在最终动画帧提交前直接移除 Popup。现在退出顺序固定为“提交隐藏目标帧 -> 等完整 duration -> 提交最终帧 -> 卸载”，避免缩放进行到中途被截断。
- 共享回归分别锁定默认 surface alpha 跟随 progress、显式非 fade 的兼容行为，以及退出卸载必须等待目标帧、完整时长和最终帧。此修复不改变公开组件 API、触发器状态或定位规则，因此不新增 demo/i18n 文案。
- 本批专项验证通过 `NativeOverlayMotionTest`、`NativePopupTransitionTest` 与 `NativeOverlayTriggerTest`；`:nativeui:desktopTest` 构建成功，`git diff --check` 无格式错误。按阶段集中构建约定，本轮未重复运行 Android、Wasm 和 demo 全量构建，真实桌面窗口的退出动画仍建议在下一次大模块验收时一并目视确认。

## 2026-07-16 Switch 内容视觉居中修复记录

- 本批对照 Naive UI `/mnt/code/project/github/naive-ui/src/switch/src/styles/index.cssr.ts`。Naive 的 checked/unchecked 内容层使用覆盖整个 rail 的绝对定位、`align-items: center` 与 `line-height: 1`；Compose 侧内容 Box 的几何中心原本正确，但 14sp 中文字形在居中的字体行框内仍明显偏下。
- Desktop 像素回归测得修复前 medium Switch 的内容字形中心为 12.5px，而 22px rail 的视觉中心为 10.5px。checked/unchecked 内容层现统一增加 2dp 向上视觉校正；滑块 thumb 与独立 icon/checkedIcon/uncheckedIcon 插槽不受影响，公开 API、测量宽度和交互边界保持不变。
- `NativeSwitchVisualTest` 同时覆盖 checked 与 unchecked 中文内容，专项 `NativeSwitchVisualTest` 和 `NativeSwitchTest` 已通过。按阶段集中构建约定，本轮未重复运行 Android、Wasm 和 demo 全量构建。

## 2026-07-16 V4-R4 输入 / Form 子批定制记录

- 本批继续对照 `/mnt/code/project/github/naive-ui`：DynamicInput 的 `item-style`、DynamicTags 的 `input-style` / `tag-style`、Form 的 `label-style` / `content-style` / `feedback-style`、Upload 的 `file-list-style` / `trigger-style` 都是明确的 Naive 来源。Compose 侧不复制 CSS 对象，而是扩展为强类型 part style/interactions，并覆盖更多真实稳定 anatomy。
- 8 个组件共用 `NativeR4InputCustomization.kt` 定义契约：DynamicInput、DynamicTags、Form、InputNumber、InputOtp、Rate、Slider、Upload 各自拥有专属 Part、PartState、PartStyle、Style 和 Interactions；重复节点再增加强类型 scope resolver。未传 style/interactions 时 dispatcher 不启用，保持 v3 视觉和行为。
- DynamicInput 的业务操作必须通过随行移动的内部 `rowKey` 找回当前 index，不能在事件回调里长期捕获旧 index；新增、删除、排序后再派发 part/root。DynamicTags 的 String 使用自身、`NativeDynamicTagsOption` 使用 value 作为 tagKey，同时保留 index 处理重复或非标准值。
- Form 外层与 FormItem 局部定制使用按 part merge，不应让局部空值清掉外层样式或事件。有 path 时 Inspector/事件 identity 使用 path；匿名表项使用 `remember { NativeFormItemIdentity() }`，并在卸载时清理 Form context 中的局部 interaction、disabled 和 customization 登记。
- InputNumber 不能重新维护一套根交互状态；root/input/prefix/suffix/clear 必须读取 `NativeTextField` 底座回传的 hover/pressed/focused，add/minus 使用真实按钮状态。检查属性中的数值输入固定为 `NativeInspectionRedacted`。
- InputOtp 的 cell 使用 index identity，检查属性只登记 length/filled/masked/status 等受控元数据，不登记验证码字符。readonly 与 disabled 不同：readonly 单元仍允许焦点、选择和语义交互，只有 disabled 才整体阻止事件。
- Rate 的 item 命中区和实际 icon 是两个公开 part，但共享 index；评分选择或 clear 先完成。Slider 的 thumb 使用 index + value，mark/markLabel/tooltip 使用 value，点击、拖拽、键盘与语义更新继续共用原有值归一化逻辑。
- Upload 的 file/name/action/progress 使用 fileId，action 再附带 `NativeUploadAction`。删除、重试、下载、打开目录等 suspend 回调必须完成并确定最终行为后才派发 R4 click；公共 dispatcher 因此新增 `performSuspendingClick`，顺序固定为 suspend built-in -> part -> root。
- Customization 页面扩为 32 个已实现组件。R4 输入/Form 子批同步增加 8 张卡、8 个组件 API 的 style/interactions 行、zh-CN/en-US 文案、`NativeR4InputCustomizationTest` 和注册表/Inspector 源码守卫；InputOtp/DynamicInput/DynamicTags 的 Inspector 测试同时守住敏感值不外泄。
- Rate 与 Slider 原有 icon/thumb 是最后一个 Composable slot，v3 文档和用户代码可以使用 trailing lambda。新增 style/interactions 不能直接放在 slot 后面，否则旧调用会被绑定为 interactions。当前使用三组兼容重载：旧签名保留尾随 slot，interactions-only 重载支持单独事件定制，style 重载支持 style + 可选 interactions，并让 slot 继续保持最后一个参数。后续给带尾随 slot 的组件加 v4 参数时必须沿用这一兼容策略。
- 本批最终集中验证命令为 `bash ./gradlew :nativeui:desktopTest :demoShared:desktopTest :nativeui:compileAndroidMain :nativeui:compileKotlinWasmJs :nativeui-debug:desktopTest :nativeui-debug:compileAndroidMain :nativeui-debug:compileKotlinWasmJs :desktopDemo:compileKotlinDesktop :androidDemo:assembleDebug :webDemo:wasmJsBrowserDistribution --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process --console plain`；268 个任务全部成功。保留既有 Android SDK XML、Wasm 配置期解析、expect/actual Beta、Android 通知弃用 API、NativeTextField 静态检查和 Web bundle size 警告。V4-R4 仍包含 Alert、Dialog、Drawer、Message、Modal、Notification、LoadingBar、Spin 反馈/宿主子批，本记录只表示输入/Form 8 组件完成，不能把整个 R4 标记完成。

## 2026-07-16 Popover 阴影安全区命中修复记录

- 本批对照 Naive UI `/mnt/code/project/github/naive-ui/src/popover/src/Popover.tsx` 的 `handleClickOutside`：Click trigger 在实际 follower 内容外关闭，其他 trigger 只派发回调。Compose `Popup` 会把为三层阴影预留的 `42.dp` 透明 padding 计入窗口命中范围，导致这片视觉上属于外部的区域不会触发 `onDismissRequest`。
- `NativePopoverPanel` 现在在 Initial pass 识别透明阴影安全区的 release，并复用统一的 outside dismiss 路径；实际内容和箭头仍位于 padding 内部，不受影响。该修复同时覆盖复用 Popover 外壳的 Popconfirm、Popselect 等组件，不需要业务应用再实现专用遮罩。
- `NativePopoverTest` 锁定四边阴影安全区与实际面板边界；Popover/Popconfirm API 双语说明同步明确透明阴影安全区属于外部。专项 `NativePopoverTest` 已通过。

## 2026-07-16 Tabs 动态选中自动滚动修复记录

- 本批对照 Naive UI `/mnt/code/project/github/naive-ui/src/tabs/src/Tabs.tsx` 的 `updateCurrentScrollPosition`：选中项变化后使用滚动包装器的 `offsetWidth` 与标签的 `offsetLeft/offsetWidth` 判断左右边界。Compose 侧 Card/Line Tabs 原先把 `onSizeChanged` 放在 `horizontalScroll` 内容侧，内容溢出时可能把完整轨道宽度当成可视宽度，导致 `autoScrollToSelected` 误判目标标签已可见。
- 横向 Card/Line Tabs 现在从滚动容器外层记录真实 viewport，标签轨道完成布局后再计算目标滚动位置；垂直分支复用相同的纯轴向计算。动态新增标签并同步切换选中项时，会把目标标签滚动进当前视口，而不是依赖调用方手动控制 ScrollState。
- 新增 `NativeTabsScrollTest`，覆盖目标在视口右侧、左侧和已经完整可见三种边界。专项 `:nativeui:desktopTest --tests NativeTabsScrollTest` 与 `:nativeui:publishToMavenLocal` 已通过，Android/Desktop/Wasm 0.3.0 产物均重新发布；本次不改变公开 API、示例或双语文案。Dokka 无法下载 Android package-list 的既有网络警告不影响发布。

## 2026-07-17 V4-R4 反馈 / 宿主子批定制记录

- 本批继续对照 `/mnt/code/project/github/naive-ui` 的 Alert、Dialog、Drawer、Message、Modal、Notification、LoadingBar、Spin 源码、styles、demo 与 API。Naive 的反馈组件既有单 surface，也有 Provider/离散命令 host、Teleport 和离场过渡；Compose 侧只为真实可见 anatomy 建立强类型 part，不为 Provider、host state 或 reactive handle 伪造节点。
- 8 个组件共用 `NativeR4FeedbackCustomization.kt` 定义或扩展契约：Alert、Dialog、Drawer、Message、Modal、Notification、LoadingBar、Spin 均有专属 Part、PartState、PartStyle、Style 和 Interactions；Message、Modal、Notification 的重复命令实例通过 PartScope 携带稳定 Long id。统一派发顺序为 built-in -> hit part -> root，`consume()` 只阻止 root 传播。
- Dialog、Drawer、Modal 的每个 Compose Popup 都使用 `NativeIndependentInspectionRoot`。Message 的 popupLayer 可能同时按 placement 建立多个 Popup，因此独立 root 必须位于 placement 循环内部，不能在整个 viewport 外只包一个 root。
- Message、Modal、Notification 的 create/update 保留 host 分配的 id、style 和 interactions；调用方重复指定已占用 id 时重新分配。对应 id 同时用于 Inspector stableKey，在退出动画期间保持不变。Message/Notification 的 title、description、content、timestamp 等业务文本不进入 Inspector properties，只登记 type、placement、closable 等受控元数据。
- Message/Notification 从输入列表消失后先进入 Exiting phase，保持组合与 Inspector registration 直到退出时长结束，再调用 after-leave 并卸载。LoadingBar 的 `NativeComponentInspection` 必须放在 `AnimatedVisibility` 内容内，完全隐藏后不得留下透明检查节点。
- Modal 的 Card/Dialog/Confirm preset 复用 NativeCard/NativeDialogCard 的视觉、布局和交互，但 Inspector ownership 始终属于 NativeModal。内部 `LocalNativeCardInspectionEnabled` / `LocalNativeDialogInspectionEnabled` 只关闭重复组件根和子 part 登记，不得关闭复用组件的样式、事件或布局。
- Customization 页面由 32 项扩为 40 项，新增 8 张真实交互卡；8 个组件页 API、zh-CN/en-US 文案、AI guide 与 V4 规范/路线图同步。AI guide 必须显式覆盖每个反馈组件的 Part、PartState、PartScope 和 PartStyle 类型，只有描述 anatomy 或 Style/Interactions 不足以通过 public commonMain API 覆盖门禁。
- `NativeR4FeedbackCustomizationTest` 覆盖所有 style/interaction resolver、part state、host identity/customization 保留和事件顺序；`CustomizationRegistryTest` 额外守住 Popup root、stableKey、敏感文本边界、退出卸载、LoadingBar visibility ownership 与 Modal preset 单一组件树。
- 本批最终集中验证命令为 `bash ./gradlew :nativeui:desktopTest :demoShared:desktopTest :nativeui:compileAndroidMain :nativeui:compileKotlinWasmJs :nativeui-debug:desktopTest :nativeui-debug:compileAndroidMain :nativeui-debug:compileKotlinWasmJs :desktopDemo:compileKotlinDesktop :androidDemo:assembleDebug :webDemo:wasmJsBrowserDistribution --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process -Pkotlin.incremental=false --console plain`；268 个任务全部成功。保留既有 Android SDK XML、Wasm 配置期解析、expect/actual Beta、Android 通知弃用 API、NativeTextField 静态检查和 Web bundle size 告警。V4-R4 输入/Form 与反馈/宿主共 16 个组件至此完成。

## 2026-07-17 DataTable 固定高度末行边框记录

- `NativeDataTable` 新增 `lastRowBordered: Boolean = false`。默认值保持现有行为；启用后即使存在外边框，也会绘制最后一条数据行的底部分割线，用于固定高度表体中明确数据区结束位置。
- `singleColumn=true` 仍优先隐藏全部横向行分隔线；原 `bottomBordered` 继续只负责无外边框时的底部分割线，两个参数职责不混用。
- DataTable 边框 demo、Props API、zh-CN/en-US 文案与纯逻辑测试同步覆盖默认兼容、显式末行边框、无外框旧行为、`singleColumn` 优先级和普通行分隔线。

## 2026-07-17 Spin 停止态指针穿透修复记录

- 本批对照 Naive UI `/mnt/code/project/github/naive-ui/src/spin/src/Spin.tsx`：有 default slot 时，停止态只保留 `spin-content`，loading icon 由 active 条件控制，不应留下可拦截输入的 loading layer。
- Compose 的顶层兄弟即使透明且 dispatcher `enabled=false`，只要仍安装 `pointerInput` / pointer event modifier，就会参与命中测试并阻断后层兄弟。R4 part 定制必须在 `style` 和 `interactions` 都为空时完全不安装 pointer modifier，不能只禁用 dispatcher。
- Demo 内容区会在页面内容之上常驻一个 `NativeSpin(Modifier.fillMaxSize(), spinning=false) {}`。R4 Spin 根指针插桩此前让该停止态全屏节点遮住页面操作；现在默认空定制恢复 v3 指针穿透，显式 part style/interactions 仍保留交互插桩。
- `NativeSpinTest.stoppedEmptyOverlayDoesNotBlockSiblingPointerInput` 使用 `ImageComposeScene` 复刻“底层 clickable + 顶层停止态全屏 Spin”的真实结构，防止同类回归。

## 2026-07-17 Dialog 父级容器挂载记录

- 对照 Naive UI `DialogProvider.to -> Modal.to` 的容器挂载链路，`NativeDialog` 新增 `NativeDialogMountTarget(Window, Parent)`；默认 `Window` 保持独立 Popup 全窗口遮罩，`Parent` 直接在调用点父级有界 Box 内绘制遮罩和面板。
- Parent 挂载必须和页面内容成为同一 Box 的兄弟项，并放在内容之后；它保留当前 Inspector root。Window Popup 继续建立独立 Inspector root。`NativeDiscreteDialogItem` 与 `NativeDialogHostState.open(...)` 同步透传挂载目标。
- Dialog 文档页新增局部挂载示例和双语 API；`NativeDialogTest` 覆盖父级边界外点击穿透、边界内遮罩拦截和离散宿主参数保留。

## 2026-07-17 V4-R5 导航 / 复杂展示 / 滚动族定制记录

- 本批继续对照 `/mnt/code/project/github/naive-ui` 的 Avatar、Carousel、Collapse、PageHeader、Tag、FloatButton、Affix、Anchor、BackTop、Breadcrumb、Pagination、Steps、Calendar、Image、List、Table、Descriptions、Timeline、InfiniteScroll、Heatmap、Scrollbar、VirtualList、Split、Watermark 源码、styles、demo 与 API。Compose 侧只公开真实可见 anatomy，不照搬 DOM class 或为内部滚动容器伪造 ownership。
- 24 个组件分别在 `NativeR5NavigationCustomization.kt` 与 `NativeR5DisplayCustomization.kt` 定义专属 Part、PartState、PartStyle、Style 和 Interactions。AvatarGroup 另有 keyed scope；重复节点按真实能力携带 key、index、name、href、itemType/page、timestamp、row/column 或强类型 action，不统一伪造 `scope.key`。
- Breadcrumb 与 Steps scope 只有 index；Pagination scope 只有 itemType/page；VirtualList PartState 暴露 dynamicSizing/scrolling 而没有 selected。组件文档和 AI Guide 示例必须直接使用这些公开字段，不能从其他组件类推字段名。
- Image preview 使用独立 Inspector root。VirtualList 只登记当前组合项；InfiniteScroll/VirtualList 内部 Scrollbar 保持单一 ownership，只有主 `NativeScrollbar` 接受 Scrollbar style/interactions。Watermark properties 不记录水印文本和任意业务内容。
- 统一事件顺序为 `built-in -> hit part -> root`，`consume()` 只停止 part 到 root。空 style/interactions 完全不安装额外 pointer modifier；透明顶层兄弟即使 dispatcher disabled，只要安装 pointer modifier 仍可能挡住页面，因此所有后续批次都必须守住这一默认穿透规则。
- Customization 注册表由 40 项扩为 64 项，新增两组共 24 张可运行卡；24 个组件页 API、zh-CN/en-US i18n、AI Guide、`NativeR5NavigationCustomizationTest`、`NativeR5DisplayCustomizationTest` 与注册表/Inspector 源码守卫同步。AI Guide 公共 API 覆盖门禁同时补齐既有 Modal 新类型 `NativeModalMountTarget`，当前恢复为零遗漏。
- 本批最终集中验证命令为 `bash ./gradlew :nativeui:desktopTest :demoShared:desktopTest :nativeui:compileAndroidMain :nativeui:compileKotlinWasmJs :nativeui-debug:desktopTest :nativeui-debug:compileAndroidMain :nativeui-debug:compileKotlinWasmJs :desktopDemo:compileKotlinDesktop :androidDemo:assembleDebug :webDemo:wasmJsBrowserDistribution --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process -Pkotlin.incremental=false --console plain`；268 个任务全部成功。Web production 真实点击验证 Customization 与普通页面导航、Image preview 独立 Popup 开关、R5 Scrollbar 从 top=0 滚到 top=332、VirtualList 从 item-0..4 滚到 item-11..15 并点击 item-13 更新 key/index 状态；应用控制台无 error。保留既有 Android SDK XML、Wasm 配置期解析、expect/actual Beta、Android 通知弃用 API、NativeTextField 静态检查、Web bundle size 和内置 Electron 开发态 CSP 警告。

## 2026-07-17 V4-R6 简单展示 / 布局族定制记录

- 本批继续对照 `/mnt/code/project/github/naive-ui` 的 Divider、Ellipsis、GradientText、Icon、Typography、Countdown、Code、Empty、Log、NumberAnimation、QRCode、Statistic、Thing、Time、Highlight、Badge、Marquee、Progress、Result、Skeleton、Flex、Layout、Grid、Space、Element 源码、styles、demo 与 API。Compose 侧按真实绘制和布局边界建模，不把单一 Text/Canvas、动画复制项、调用方内容或内部测量包装伪造成公开 anatomy。
- 25 个组件分为 14 个 root-only 和 11 个结构化组件。Ellipsis、GradientText、Icon、Typography、Countdown、Code、NumberAnimation、Time、Highlight、Marquee、Flex、Grid、Space、Element 只公开 root；Divider、Empty、Log、QRCode、Statistic、Thing、Badge、Progress、Result、Skeleton、Layout 只登记实际存在的结构节点。
- R6 契约使用三类 resolver：root-only style 使用 `NativeRootPartStyle<S>`，固定结构 style 使用 `NativeStructuredPartStyle<S>`，只有需要重复或形态 identity 的 Progress/Skeleton interactions 使用 `NativeStructuredPartInteractions<P>`。统一事件顺序仍为 `built-in -> hit part -> root`，`consume()` 只停止向 root 传播；空 style/interactions 不安装额外 pointer modifier。
- Progress 在线性形态登记 rail/fill/indicator，圆形单 Canvas 不伪造 fill；多圈 part scope 使用真实 index。Skeleton repeat item 使用稳定 index。Layout 的 Header/Footer/Content/Sider/resizeHandle/trigger 通过 `LocalNativeLayoutCustomization` 继承最近 Layout 根的 dispatcher 与 Inspector ownership，不发布重复组件树。
- Inspector properties 只登记受控枚举、布尔和数值配置，不采集 Ellipsis/Code/Time/Highlight 文本、Log 内容、QRCode value、Statistic value 或 Thing/Result 业务文本。组件关闭定制时仍允许低成本 Inspector 登记，但不追加指针命中层。
- Customization i18n 原有 `demo.customization.empty` 是空注册表提示字符串；新增 Empty 组件需要同路径对象，JSON 不能让同一键同时作为字符串和对象，因此提示键统一迁移为 `demo.customization.emptyState`，组件卡继续使用 `demo.customization.empty.*`。后续扩展组件 key 时必须先检查父路径类型。
- Badge、Icon、Statistic、Thing、Countdown、Result 等既有 API 以 Composable slot 作为尾随参数。R6 沿用旧签名、interactions-only、style + optional interactions 三组重载，保证旧 trailing lambda、仅交互定制和完整定制都能无歧义编译；Ellipsis、Code、Time、Highlight 因已有文字 `style` 参数，part 定制固定命名为 `partStyle`。
- Customization 注册表由 64 项扩为最终 89 项，25 张可运行卡、25 个组件 API、zh-CN/en-US i18n、AI Guide、`NativeR6SimpleCustomizationTest`、`NativeR6StructuredCustomizationTest` 与注册表/Inspector 源码守卫同步完成。
- 本批最终集中验证命令为 `bash ./gradlew :nativeui:desktopTest :demoShared:desktopTest :nativeui:compileAndroidMain :nativeui:compileKotlinWasmJs :nativeui-debug:desktopTest :nativeui-debug:compileAndroidMain :nativeui-debug:compileKotlinWasmJs :desktopDemo:compileKotlinDesktop :androidDemo:assembleDebug :webDemo:wasmJsBrowserDistribution --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process -Pkotlin.incremental=false --console plain`；268 个任务全部成功。Web production 在 `http://127.0.0.1:8768/` 真实验证首屏 Canvas、普通 Button 导航与点击计数 `0 -> 1`、Customization 导航和 89 项清单，并点击 R6 Element 的 `Semantic section` 将状态从 `waiting` 更新为 `element root`；应用控制台无 error。保留既有 Android SDK XML、Wasm 配置期解析、expect/actual Beta、Android 通知弃用 API、NativeTextField 静态检查和 Web bundle size 告警。

## 2026-07-20 DataTable / Customization LazyPage 右侧导航

- `DocLazyPage` 新增可选 `rightNavigation`：保留 `LazyListState` 和 `NativeLazyScrollbar`，从 lazy item 的 `DocLazyPageAnchorSpec` 生成受控 `NativeAnchor`，目录点击按距离选择动画滚动或直接定位，窄屏按既有文档 shell 断点隐藏右侧目录。Lazy 右栏必须和普通 `DocPageRightAnchor` 保持同样的宽度、padding、`showRail = false`、`showBackground = false` 与 `maxHeight = 720.dp`，不要形成第二套目录视觉。
- `DataTablePageAdvanced` 开启右侧导航；所有 demo card 由 `demoCardsSection` 生成稳定 demo anchor，Props 与 Column/Pagination/Methods/Differences 两个 API item 额外登记 API anchor，并把 API 子项收进独立 `API` 父级链接。
- `CustomizationPageAdvanced` 为 Inspector 和 89 个注册组件 section 建立同一套 anchor。定制卡直接复用 section anchor id，避免目录点击后 lazy section 能滚动但内部 `DocDemoCard` 仍使用另一 id、无法显示目标高亮。
- `DocLazyPageNavigationTest` 覆盖 active item 解析、长距离定位策略、DataTable/Customization 开关和定制卡 anchor 绑定。对照 Naive UI 2.44.1 文档页的右侧 Anchor 目录语义；Compose Lazy 页面不伪造浏览器 hash 或 DOM scroll。

## 2026-07-20 Tag Tiny / Small 文字视觉居中

- Naive UI Tag 根节点使用 `display: inline-flex; align-items: center; line-height: 1`，Tiny/Small 分别是 16px/22px 高、12px 字号。Compose 虽然已设置 `lineHeight = fontSize`，Skia 字体 ascent/descent 的视觉中心仍比几何中心低约 1dp。
- `NativeTag` 只将 Tiny/Small 的 content part 上移 1dp，不改变 Tag 高度、边框、leading slot、关闭按钮或 Medium/Large 布局。`NativeTagLayoutTest` 锁定这个尺寸映射。

## 2026-07-20 NativeUI Dokka GFM 输出记录

- `nativeui` 在 Dokka Gradle plugin 2.0 V2 模式下新增 `gfm` publication，使用官方 `gfm-plugin` 生成 GitHub Flavored Markdown，并使用 `gfm-template-processing-plugin` 完成 publication 的聚合和相对链接处理。不要直接把 GFM renderer 加到 HTML publication 的 plugin classpath，两种格式需要独立任务和输出目录。
- `:nativeui:dokkaGenerate` 同时生成 HTML 与 GFM；只生成 Markdown 使用 `:nativeui:dokkaGeneratePublicationGfm`，入口是 `nativeui/build/dokka/gfm/index.md`。GitHub 发布时必须保留整个 GFM 输出目录，否则页面间的相对链接会失效。
- Dokka 2.0 生成仍要求 Gradle 运行在 JDK 21；GFM 格式在官方 Dokka 2.0 中仍标记为 Alpha，升级 Dokka 时需要重新检查自定义 `DokkaGfmPlugin` 的 V2 format registration 是否还有必要。

## 2026-07-20 V4-R7 收口与全量门禁

- R7 延续本地 Naive UI 对照，但 DevTools、Compose 插桩统计、通用 ReorderableList、跨平台 Painter loader/cache 和 Desktop Window 属于 Compose/宿主能力，不照搬 DOM class 或浏览器 DevTools API。`nativeui` 只保留最小 inspection 协议、重排和 Painter 公共能力，`nativeui-debug` 承担 registry/overlay/DevTools，Desktop 窗口独立为 `nativeui-desktop-window`，依赖方向不反转。
- 本轮全量审查修复四个实际缺陷：`NativeWindow(resizable = false)` 仍显示并响应最大化；受控 Reorder 在拖拽中外部 key 变化后仍可能提交旧 index；Inspector 已 clear/unregister 的 registration 可能重新 attach；common test 使用 JVM-only `runBlocking` 导致 Wasm browser test 无法编译。修复后分别增加窗口、重排输入同步、registration 失效和 multiplatform coroutine test 回归覆盖。
- DevTools 测试补齐 Compose 1 秒/5 秒采样窗口过期清理，以及 59 个 component theme override 全量映射；Painter 测试锁定无效 rasterSize 归一化。Reorder 的 fixed/disabled、pointer/keyboard、自动滚动和受控顺序核心逻辑保留公共测试，真实触摸与视觉反馈仍属于人工边界。
- 三端集中门禁通过，Gradle 报告 `BUILD SUCCESSFUL`、276 tasks，覆盖 NativeUI/demo/debug Desktop tests、NativeUI/debug Android 与 Wasm 编译、Desktop demo 编译、Android Debug APK 和 Web production distribution。Android host tests 另行通过 `nativeui` 与 `nativeui-debug`。
- Wasm browser test 使用 `CHROME_BIN=$HOME/.cache/ms-playwright/chromium-1228/chrome-linux64/chrome bash ./gradlew :nativeui:wasmJsBrowserTest :nativeui-debug:wasmJsBrowserTest --no-configuration-cache --max-workers=1 --no-daemon -Dkotlin.compiler.execution.strategy=in-process -Pkotlin.incremental=false --console plain` 通过。common test 禁止再引入 JVM-only coroutine runner；统一使用 `kotlinx-coroutines-test` 的 `runTest`。
- Dokka 与 Maven Local 全量任务通过，Gradle 报告 324 tasks，覆盖 `nativeui`、`nativeui-debug`、`nativeui-desktop-window`、`nativeXIcons`、`nativeTwemoji`。Dokka 仅保留 Android external package-list 警告，输出实际生成。Desktop `createDistributable` 与 Debian package 通过，产物分别位于 `desktopDemo/build/compose/binaries/main/app` 和 `desktopDemo/build/compose/binaries/main/deb/nativeui-demo_0.3.0-1_amd64.deb`。
- Web production 在 Chromium 1280x720 实际检查：Canvas 挂载，Console 无应用 error；Inspector 命中最深 `NativeButton.label` 与 `NativeInput.input`；Native DevTools 的 Components、Layout、Compose、Theme 四页可用；Image 页面和共享 Painter 内容成功加载。内置浏览器对 Compose Canvas 截图仍超时，不能把运行 smoke 写成像素验收。
- Linux/KDE Wayland 已确认 `NativeUI Desktop` 窗口创建，窗口大小 1660x993；最终定向截图时会话被 KDE 锁屏遮挡，因此没有像素证据。Windows/macOS、Linux X11、Android 触摸/IME/TalkBack、Web Firefox、高 DPI 与窄屏也未在本轮人工执行。统一使用 `docs/V4_MANUAL_VISUAL_ACCEPTANCE.md` 记录 PASS/FAIL/BLOCKED 和证据，未验收平台不得宣称通过。
- 路线图状态更新为“实现完成，待发布与人工目视验收”。版本继续保持 `0.3.0`，当前只验证 Maven Local，不据此声称 Maven Central 已发布。

## 2026-07-21 V4 最终文档与许可证复核

- Demo 双语 JSON 即使能被解析，也可能包含连续问号或 Unicode replacement character 这类已损坏但语法合法的文案。`DemoI18nParityTest` 现在同时守住 `???` 与 `U+FFFD`；后续批量生成、复制或恢复语言包时必须保留该内容完整性门禁，不能只运行 JSON parser。
- 项目 Apache-2.0 许可证只覆盖库代码，不覆盖所有随包图形。`nativexicons` 必须在发布产物中保留各图标集的上游 notice；CC-BY-4.0 的 Twemoji 必须在 Desktop JAR 的 `META-INF/THIRD_PARTY_NOTICES.md` 以及各平台资源 bundle 的 `twemoji/NOTICE.txt` 中保留署名。发布检查应核对最终 archive 内容，不能只确认源码仓库存在 notice 文件。
- 许可证 notice 不得包含开发机绝对路径、临时生成目录或只在当前 checkout 成立的来源描述。Gradle 生成资源时应写入可重现的上游来源、版本、许可证和资源相对路径，并由 archive 测试检查发布边界。

## 2026-07-21 V4 Image / Upload 最终生命周期复核

- `rememberNativeImagePainter.rasterSize` 延续既有三端契约，只控制 SVG 的目标栅格尺寸；普通 PNG/JPEG 等 Raster 保持编码源尺寸，再由 Compose `Image` 的 `contentScale` 决定布局绘制。不得把 Raster 强制拉伸到 `rasterSize`，否则会改变纵横比并与 Image API/文档漂移。有效 SVG 请求和 SVG intrinsic 尺寸都限制到单轴 4096px。
- 进程级 Image bitmap LRU 会同时被图片加载和公开清缓存入口访问；Desktop/Android 上不能用无保护的 `MutableMap + ArrayDeque`。当前缓存使用 Kotlin 原子不可变快照串行化 get/put/clear，并同时守住 96 项和 64 MiB 成本上限。
- Upload 的 `operationFileList` 只用于同一异步文件加入批次内串行执行 `beforeUpload`、duplicate 和 max 复核。受控父级拒绝 `onUpdateFileList` 后，批次结束必须清掉乐观列表，后续删除、重试或再次选择继续以外部 `fileList` 为准。
- Web Upload 的 Object URL 按平台文件对象身份追踪 ownership：外部受控列表和仍在执行的加入批次取并集；真正离开并集或组件卸载时 release。相同平台文件对象可同时被多个 Upload 持有，必须引用计数到最后一个 owner 才 revoke；未接纳的懒加载候选没有取得 ownership，也不能扣减其他组件的引用。
- 本批通过 `:nativeui:desktopTest`、`:nativeui:compileAndroidMain`、`:nativeui:compileKotlinWasmJs` 和 Chromium `:nativeui:wasmJsBrowserTest`；验证使用独立 `--project-cache-dir`，避免共享工作区并行 Gradle 的 file hash 锁冲突。

## 2026-07-21 V4 最终交互、权限与资源缓存复核

- `NativePartInteractionDispatcher` 在组件关闭定制、part 被移除或 part 变为 disabled 时必须取消完整按压和长按状态；如果按压期间只是把 `onLongPress` 热更新为 `onClick`，旧长按计时不得吞掉 release，release 应派发给当前点击回调。
- Upload 的 `customRequest.registerCancel` 使用可关闭 registry 管理。替换同一 file id 的句柄先取消旧请求；组件卸载时取消并清空全部句柄；卸载后迟到注册的句柄立即取消，避免外部上传在组合离开后继续运行。
- Android 13+ 通知权限由 AAR 内声明的透明 `NativeSystemNotificationPermissionActivity` 持有系统结果回调。`requestPermission()` 现在挂起到真实 `Granted` / `Denied`；未响应期间 `permission()` 保持 `Default`，只有系统回调完成后才持久化“已请求”，不能在弹窗刚发起时提前报告 `Denied`。
- Desktop XIcons/Twemoji 缓存操作不仅要做字符串 `startsWith` 校验，还要拒绝 cache root 下任一既有祖先 symlink，并在 create/delete/move 前重复验证。macOS/Linux 布局是 `<cacheRoot>/<app>/<module>`，只有 Windows `LOCALAPPDATA` 布局包含中间 `cache` 目录；安全加固不能改变这一兼容路径。
- 本批最新专项结果为 Desktop 交互/Upload 10 tests、Android host 全量 326 tests、XIcons/Twemoji Desktop 各 5 tests，均为 0 failures / 0 errors。资源首次安装仍只有进程内锁；后续若允许多个进程共享同一 app cache，应增加跨进程文件锁并复核 TOCTOU。

## 2026-07-21 v0.4.0 发布候选门禁

- v4 发布候选版本统一为 Maven `0.4.0`、展示版本 `v0.4`；五个发布模块、`NativeUiVersion`、Android demo `versionCode = 4` / `versionName = 0.4.0`、README、AI Guide、Publishing 与 Dokka module 页同步完成。历史 v0.3 发布记录继续保留，不应做全仓机械替换。
- Android 的 `nativeui` 和 `nativeui-debug` AAR 不能共享根级 `META-INF/LICENSE-APACHE-2.0.txt`，否则下游 APK 会在 Java resource merge 阶段失败。两者现在分别使用 `META-INF/licenses/xyz.labmem.compose/nativeui/` 和 `META-INF/licenses/xyz.labmem.compose/nativeui-debug/`；JAR/KLIB 仍保留标准根级许可证路径。根项目 archive verifier 必须按 AAR 与非 AAR 分开断言。
- 最终自动化门禁通过：三端与 demo 296 tasks、Chromium Wasm browser tests 76 tasks、五模块 Dokka/Maven Local publication 与 archive verification 341 tasks。Android consumer APK 同时包含两条模块许可证路径，`output-metadata.json` 为 versionCode 4 / versionName 0.4.0。
- 仓库外独立 KMP 消费者只声明 `mavenLocal()` 中的五个 `0.4.0` 根坐标，没有 `project(...)` 依赖，也没有复制本仓库源码或资源。clean 82-task gate、Android 直接坐标 clean offline 34-task rebuild 和最终配置 74-task offline aggregation 均通过 Desktop、Android、Wasm 编译、Wasm production browser distribution 和 Android APK；Gradle 正确选择四个 Android platform variant，Desktop source set 编译到 `nativeui-desktop-window`。消费者没有声明 NPM 依赖，但 webpack 实际链接并安装 `intl-messageformat 11.2.10`。
- Linux Desktop `createDistributable` 和 `packageDistributionForCurrentOS` 通过 80-task 构建。Debian 包为 `nativeui-demo_0.4.0-1_amd64.deb`，元数据版本 `0.4.0-1`，SHA-256 为 `87e0b8b94a4cbd1ef1cecbfdad306673b71d794a96bc584171f73a43c251e476`；app image classpath 包含五个 `0.4.0` JAR。
- Web production 在内置 Chromium 的 `1280x720` 与 `390x844` 视口均达到 `rebuilt interactive ready`，Compose shadow root Canvas 与视口同尺寸，移动布局的非零可访问节点无横向溢出，Console 无应用 error。Canvas 截图接口仍超时，不能据此声明像素验收；Image demo 的 `/empty.png` 和 `/xxx.png` 404 是预期 fallback 输入。
- `0.4.0` Linux/KDE Wayland 分发版实际创建 `1660x993` 窗口，约 2.9 秒达到 interactive ready，AppIndicator 托盘成功，稳定运行约 114 秒。当前会话无法稳定定向截图 XWayland 窗口，因此窗口交互/像素仍为 BLOCKED。
- 本地代码与制品门禁已达到 release candidate。最终只确认 Gradle 用户配置中存在 Central/签名配置键，没有读取凭据值，也没有执行远程上传；五个 `0.4.0` POM 在 2026-07-21 均返回 404，上传前必须再次检查占位。Windows、macOS、Linux X11、Android 真机触摸/IME/TalkBack、Firefox 和完整像素/高 DPI 矩阵必须继续按 `docs/V4_MANUAL_VISUAL_ACCEPTANCE.md` 记录，不能把本机 smoke 外推为全平台 PASS。

## 2026-07-23 V4-R8 外部建议最终收口

- 本轮继续对照 `/mnt/code/project/github/naive-ui` 的 DataTable `DataTable.tsx`、`use-table-data.ts`、Pagination 公共 props/slots 和相关测试；Compose 新增的是外部项目要求的稳定事件与平台能力，不伪造 DOM 冒泡或浏览器路径语义。
- `NativeDataTable.onRowActivation` 是兼容 `onRowClick` 之上的诊断事件：普通短点击两者各执行一次；selection/expand 等子控件消费时只报告一次 `consumedByChild = true`，不执行行 click；超过 `LocalViewConfiguration.touchSlop` 的拖动不激活。事件携带 row/key/index、来源列、局部/窗口坐标和行 bounds。
- `NativeDataTablePagination` 与 `NativePagination` 的公开配置保持同批演进，包含 slots、responsive、displayOrder、强类型 size option、style/interactions 和分页栏布局；DataTable 只负责把本地/remote 的 page、pageSize、pageCount 与 loading 状态合并后透传，不维护第二套分页 UI。
- 独立 `showNativeFileDialog` 使用 common options/result/metadata model 和三端 actual。Desktop owner 同时支持 AWT `Frame` 与 `Dialog`；Android owner 优先刷新当前 bridge，打开、保存和目录使用 DocumentsContract intent、初始 Uri 与持久权限；Wasm 打开使用隐藏 file input，保存使用 File System Access API，不支持保存时返回 Unsupported。选择结果不会隐式读取文件正文。
- Upload 每次 submit/retry 使用新 `NativeUploadRequestToken`，request handle 以原子 phase 保护 progress/commit/finish/fail/cancel。Rejected cancel 恢复可取消上传状态，Accepted cancel 使 token 失效但保留文件项，Committing active 但不可取消；并发重复取消只允许一个异步 cancel handler 在途。旧兼容回调继续受同一 token registry 和终态检查约束。
- 新增/扩展测试覆盖 DataTable 普通点击与 selection 子消费、Upload finish 后迟到回调、取消后 retry、取消拒绝、commit 后 controller cancel、重复 legacy 注册和并发 async cancel。真实系统文件对话框、固定列/高 DPI 来源列和跨平台视觉/触摸结果仍按 `docs/V4_MANUAL_VISUAL_ACCEPTANCE.md` 留证；编译测试不能替代人工矩阵。
- R8 最终自动化门禁通过：AI Guide/i18n 守卫 67 tasks，三端与 demo 主门禁 274 tasks，Chromium Wasm browser tests 与 Android host tests 98 tasks，五模块 Dokka/Maven Local/归档验证 342 tasks。Dokka 只保留外部 Oracle/Android package-list 下载告警，HTML/GFM 与 Javadoc archives 均实际生成并通过路径检查。
- 仓库外独立消费者仅使用 Maven Local 的五个 `0.4.0` 根坐标；clean offline 79-task 构建通过 Desktop、Android、Wasm 编译、Wasm production distribution 和 Android APK。消费者未声明 NPM 依赖，仍自动安装 `intl-messageformat 11.2.10`；APK 同时包含 `nativeui` 与 `nativeui-debug` 的独立 Apache-2.0 路径。
- Linux Desktop app image 与 Debian 包通过 80-task 构建。新包 `nativeui-demo_0.4.0-1_amd64.deb` 的 SHA-256 为 `17fcfaa1fb4af7edb71eaf68da6a189168a7383b6fab36ab90962eeb4666841e`，app image classpath 包含五个 `0.4.0` JAR；短时启动约 2.0 秒达到 `rebuilt interactive ready` 且 AppIndicator 安装成功，随后由 smoke timeout 终止。
- 2026-07-23 再次只读确认五个 Maven Central `0.4.0` 根 POM 均返回 404，Central/签名配置键存在但未读取值，也未执行远程上传。本地代码与制品达到 release candidate；Windows、macOS、Linux X11、Android 真机、Firefox、真实系统文件对话框以及完整深浅色/高 DPI/像素矩阵仍保持人工验收 `BLOCKED`，不能写成全平台发布完成。

## 2026-07-24 v0.4.0 最终验收与发布归档

- 发布前继续以 `/mnt/public/project/github/naive-ui` 为 Naive UI 行为、API、demo 和测试对照。仓库内 `NATIVEUI_0_4_SUPPORT_PROPOSAL.md` 已补回外部原稿中的 DataTable 行激活、完整 Pagination 委托、跨平台文件选择和 Upload 请求状态一致性四部分；路线图 R8 与实现、demo/API/i18n/Dokka 对应完整。
- 最终主三端门禁 274 tasks 通过；Chromium Wasm browser tests 与 Android host tests 98 tasks 通过；五模块 Maven Local、Dokka、Javadoc archives、代码/许可证/资源 archives 和 API 元数据检查通过。Dokka 只保留 Android 官方 package-list 下载告警，实际输出和 archive 检查均成功。
- 仓库外独立消费者只声明五个 Maven Local `0.4.0` 根坐标，clean offline 79-task 构建通过 Desktop、Android、Wasm、Web production distribution 和 Android APK。消费者自动安装 `intl-messageformat 11.2.10`；APK 同时包含 nativeui/nativeui-debug 的独立许可证路径，SHA-256 为 `3be7777e5fb5f86f829514bc3186491ba1d37a75ba09cbbf94f838ab519e1509`。
- Chromium `1280x720` 实际打开 DataTable 行激活与完整 Pagination、Upload、Image/Painter/preview、Customization、Inspector 和 DevTools 四页；Components/Layout/Compose/Theme 运行数据可见，Console 无应用 error。`390x844` 页面宽度与视口一致，移动头部和组件搜索可用。Compose Canvas 截图接口仍超时，不能声明像素验收 PASS。
- Linux app image 与 Debian 包的 80-task 构建通过，五个 `0.4.0` JAR 均进入 classpath。Debian `nativeui-demo_0.4.0-1_amd64.deb` SHA-256 为 `d86fd0101f74328a6f53574b1a5dcb4b882769b0ea57f8d5fdd46ab6b2cca6df`；分发版约 2.37 秒达到 interactive ready，托盘安装成功。
- Web production 当前 `webDemo.js` 约 563 KiB、应用 Wasm 约 19.7 MiB、Skiko Wasm 约 8.25 MiB。这是发布后的性能优化项，不阻断 0.4.0 功能发布；后续应建立稳定的压缩后体积预算，避免只依赖 webpack warning。
- Windows、macOS、Linux X11、Android 真机、Firefox、真实系统文件对话框和完整深浅色/高 DPI/像素矩阵仍按 `V4_MANUAL_VISUAL_ACCEPTANCE.md` 保持 `BLOCKED`。本机自动/运行门禁足以批准本次版本，但不能把未执行平台写成已验收。

## 2026-07-24 v0.4.0 Maven Central 发布完成

- 五模块在同一次 Gradle `publishToMavenCentral` 调用中上传到 Central Portal deployment `4d0ba446-87da-4a53-827c-3bbc023aeace`；Portal 验证显示 `VALIDATED`、25 个预期 PURL 且无校验错误，随后手动 publish 返回 HTTP 204，最终状态为 `PUBLISHED`。
- 公开仓库核验：`nativeui`、`nativeui-debug`、`nativeui-desktop-window`、`nativexicons`、`nativetwemoji` 的 `0.4.0` 根 POM 全部返回 HTTP 200。Portal 在 `PUBLISHED` 后查询组件清单会返回 `Deployment components info not found`，但不影响已公开 POM 和制品的可解析性。
- 独立消费者已移除 `mavenLocal()`，仅保留 `google()` 与 `mavenCentral()`；clean 79-task 远程构建通过 Desktop、Android、Wasm、Wasm production distribution 和 Android APK。Wasm 自动链接 `intl-messageformat:11.2.10`，未在消费者声明；本次 `--refresh-dependencies` 首轮因 GitHub Yarn 下载超时失败，使用已有工具链缓存重跑后成功，失败原因属于外部网络而非发布制品。
- Gitee `master` 已推进到 `599861db`，annotated `v0.4.0` 已推送；GitHub mirror 的 `master` 是祖先提交，但本机 HTTPS askpass 无凭据，推送被拒绝，未修改 GitHub 远端历史。

# NativeUI v4 个性化与交互扩展规范

状态：已确认，作为 v4 开发基线。
范围：`nativeui` 公共 API、主题系统、组件实现、三端 demo、API 文档、i18n 和测试。
非目标：解析 CSS 文本、模拟浏览器 DOM/CSS cascade，或向用户暴露不稳定的内部 Composable 树。

## 1. 目标

v4 使应用可以把 NativeUI 适配为自己的设计系统，并能为组件及其公开子部位追加语义交互。默认 Naive UI 风格、受控状态、Form 协作、键盘操作、可访问性和三端行为必须保持可用。

“接近 CSS 自由度”在 Compose 中定义为：

- 可在应用、子树、组件类型、单组件和公开子部位五个层级修改视觉。
- 可按 `hover`、`pressed`、`focused`、`disabled`、`loading`、`readonly` 等状态解析样式。
- 可为根部位和公开子部位绑定 click、context click、long press、double click、hover、focus 等语义事件。
- 需要完全自定义结构时，可复用组件行为而不复用默认视觉。

## 2. 既有基础与约束

- `NativeTheme`、`NativeConfigProvider`、`NativeThemeOverrides` 和 `NativeComponentThemeOverrides` 是唯一的主题覆盖链路；v4 只能扩展它们，不能建立平行主题系统。
- 现有 component tokens 已负责组件默认视觉。新 token 必须同时接入定义、merge、`applyOverrides`、token builder、demo API 文档和测试。
- `Modifier` 是单实例布局/绘制扩展点，slot 是结构扩展点；二者都不能取代 token 或语义交互 API。
- common 组件不能导入 AWT、Android `MotionEvent`、浏览器 DOM 事件。公共事件类型必须位于 `commonMain`。
- 每个组件仍须先按本地 Naive UI 源码、demo、API、样式和测试完成基线对照；v4 的扩展 API 不得成为缩减原有行为的理由。

## 3. 总体模型

```text
NativeTheme / NativeConfigProvider
  -> 基础 token 与组件 token
  -> Component Anatomy（稳定公开部位）
  -> Part Style（部位视觉） + Part Interactions（部位语义事件）
  -> Component Primitive（完全自绘时复用行为）
```

每个对外支持深度定制的组件必须声明以下稳定契约：

1. anatomy：哪些部位是公开且长期兼容的。
2. state：每个部位可观察哪些状态。
3. style：哪些部位可接收样式覆盖。
4. interactions：哪些部位可绑定语义事件。
5. slots：替换部位内容时如何保留交互、焦点和语义。
6. primitive：是否提供无默认视觉、但保留行为状态机的组合入口。

内部布局节点、临时 wrapper、动画层和绘制实现不是公开 anatomy，后续重构不得要求用户跟随修改。

## 4. 覆盖层级与优先级

视觉值的优先级固定如下，所有组件一致：

```text
组件内置默认值
< NativeTheme 全局 token
< NativeConfigProvider 子树 token
< NativeComponentThemeOverrides 组件类型 token
< 单组件显式 style
< 单组件 Modifier 的布局/绘制效果
```

规则：

- `Modifier` 只处理调用点可合理拥有的尺寸、布局、裁剪、背景、边框、绘制等；它不能可靠覆盖组件内部子部位。
- 单组件 `style` 只能覆盖该组件公开 part 的视觉，不能改写 value、disabled、loading、Form 或 popup 状态机。
- 组件显式业务参数优先于 defaults；例如 `disabled = true` 永远不能被 style 变为可交互。
- 主题 token 应使用不可变强类型数据类，禁止 `Map<String, Any>`、字符串属性名和 CSS 文本。

## 5. Anatomy 与样式 API

### 5.1 组件专属、强类型的 part

不得用 `"header"`、`"suffix"` 一类字符串标识部位。每个组件提供专属的 style/interactions 容器，使 IDE 能发现支持范围，避免内部重构静默破坏调用方。

```kotlin
data class NativeCardStyle(
    val root: NativePartStyle? = null,
    val header: NativePartStyle? = null,
    val content: NativePartStyle? = null,
    val footer: NativePartStyle? = null,
    val action: NativePartStyle? = null,
)

data class NativeButtonStyle(
    val root: NativePartStyle? = null,
    val label: NativePartStyle? = null,
    val icon: NativePartStyle? = null,
)
```

`NativePartStyle` 的具体形态在 Phase 1 确定。它必须支持按解析状态提供 `Modifier`，而不是把组件颜色、边框、动画等又拆回大量散乱参数。

```kotlin
NativeButton(
    text = "发布",
    style = NativeButtonStyle(
        root = NativePartStyle { state ->
            Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (state.pressed) pressed else normal)
        },
    ),
)
```

### 5.2 统一状态快照

style 和 interaction 读取同一个只读状态模型。最低字段：

```kotlin
@Immutable
data class NativePartState(
    val enabled: Boolean,
    val disabled: Boolean,
    val loading: Boolean,
    val readonly: Boolean,
    val hovered: Boolean,
    val pressed: Boolean,
    val focused: Boolean,
    val selected: Boolean,
    val expanded: Boolean,
)
```

组件可在专属 scope 中增加 `checked`、`invalid`、`dragging`、`active` 等语义字段。状态解析必须遵循既有优先级：`disabled > focused > status > hover > default`；loading 阻止交互的组件还须在 API 文档说明。

### 5.3 slot scope

对外 slot 不得因替换内容而丢失宿主所需的 modifier、语义或交互。支持样式/事件的 slot 应使用专属 scope：

```kotlin
NativeCard(
    headerScoped = {
        MyHeader(
            modifier = modifier,
            title = "项目概览",
            hovered = state.hovered,
        )
    },
)
```

scope 的长期目标是让自定义内容保留宿主所需的 style、interaction 与语义。P1 的 `NativeCardHeaderScope.modifier` 承载 header part style，命中测试与交互仍由 Card 外层 header 保留；调用方必须把该 modifier 挂到自定义 header 根节点，并可在其后追加自己的 modifier。

## 6. 通用交互 API

### 6.1 语义事件而非平台原始事件

公共 API 使用 common 事件对象，禁止暴露 `MouseEvent`、`MotionEvent`、DOM `PointerEvent`。

```kotlin
@Immutable
data class NativePointerEvent(
    val position: Offset,
    val button: NativePointerButton,
    val modifiers: NativeKeyModifiers,
    val positionInWindow: Offset?,
    val targetBoundsInWindow: Rect?,
) {
    fun consume()
}

data class NativeInteractions(
    val onClick: ((NativePointerEvent) -> Unit)? = null,
    val onDoubleClick: ((NativePointerEvent) -> Unit)? = null,
    val onContextClick: ((NativePointerEvent) -> Unit)? = null,
    val onLongPress: ((NativePointerEvent) -> Unit)? = null,
    val onHoverChange: ((Boolean) -> Unit)? = null,
    val onFocusChange: ((Boolean) -> Unit)? = null,
)
```

P0 已采用上述公共形态，V4-R1 增加窗口坐标与目标 part 边界。消费状态由事件对象内部维护，平台原始事件不会进入公共 API；没有附着布局坐标的键盘事件允许窗口字段为 null。`contextMenuAnchor` 将窗口位置和目标边界组合为 `NativeContextMenuAnchor`，可直接传给 `NativeContextMenu`。

### 6.2 部位绑定与传播

组件使用强类型容器把交互绑定到公开 part：

```kotlin
NativeCard(
    interactions = NativeCardInteractions(
        root = NativeInteractions(onContextClick = { openCardMenu(it.position) }),
        header = NativeInteractions(onDoubleClick = { beginRename() }),
        action = NativeInteractions(onClick = { archive() }),
    ),
)
```

- 命中 part 先接收事件，未消费时再传给 root；v4 不实现任意层级的 capture/bubble 模型。
- 内置行为与事件的顺序必须按组件逐项文档化。标准控件优先保持其状态机正确；用户事件是扩展，不得让 clear、select、drag、popup、Form 状态失效。
- `disabled` 和 `loading` 下是否派发事件由组件语义决定，默认控件不派发操作类事件；hover/focus 可观察性必须单独说明。
- Web 的浏览器默认 context menu 只能由显式策略抑制，注册 `onContextClick` 本身不能隐式改变浏览器默认行为。
- Desktop 与鼠标 Web 的 `onContextClick` 对应 secondary pointer release；Android/触屏不伪造右键，应使用独立的 `onLongPress`。
- `consume()` 只停止 NativeUI 的 part -> root 传播，不撤销已经执行的组件回调。Compose Web 运行时当前会全局阻止 canvas 浏览器菜单，因此 `KeepDefault` 不能恢复浏览器原生菜单；该限制必须在组件文档中说明。
- P1 的 Button/Card 仅在 root 派发 `onFocusChange`；Button label/icon style 镜像 root focus，Card 子 part 不提供独立 focused 状态，二者都不派发子 part focus callback。后续组件必须按真实焦点边界逐项声明。
- Button 在 `disabled` 或 `loading` 时不派发 click、double click、context click、long press；hover 仍可观察。Card 本身没有 disabled/loading，内部控件自行管理这些状态。

### 6.3 低层手势边界

v4 首版不向全部组件公开 `onPointerMove`、`onPointerDown`、`onPointerUp`。它们与滚动、选择、拖拽、波纹和 popup 手势容易冲突。需要原始指针流的用户应使用 component primitive 或自己的 Compose 容器。

## 7. Primitive / Headless API

当用户要完全控制结构和绘制时，提供 primitive 复用状态机、可访问性、keyboard、Form 和 interaction，不复用默认皮肤。

```kotlin
NativeButtonBehavior(
    modifier = Modifier
        .background(Color(0xFF111827), RoundedCornerShape(6.dp))
        .padding(horizontal = 16.dp, vertical = 10.dp),
    enabled = enabled,
    loading = loading,
    onClick = onClick,
) { state ->
    Text(
        text = if (state.pressed) "Pressed" else "Headless Button",
        color = Color.White,
    )
}
```

Primitive 仅在已有组件的行为边界稳定、且确有重绘需求时新增。不得把尚未验证的内部逻辑以 public 形式仓促暴露，也不得用 primitive 规避完善默认组件的责任。

## 8. 组件接入顺序

P0-P4 是已经完成的首批验证范围，不再代表 v4 的最终组件上限。v4 的正式目标是：所有具有稳定视觉或交互结构的组件都接入与其真实结构相符的定制和检查能力；不为 Provider、离散服务或纯过渡能力伪造 anatomy、style 或交互事件。

后续按 `V4-R0` 至 `V4-R7` 推进：

| 阶段 | 内容 | 主要范围 | 退出条件 |
| --- | --- | --- | --- |
| V4-R0 | 规范与清单收口 | 全组件分级、外部建议采纳矩阵、模块边界 | 本规范与 `V4_DEVELOPMENT_ROADMAP.md` 成为单一规划基线 |
| V4-R1 | 公共协议 | 窗口坐标、ContextMenu Anchor、`NativeContextMenu`、Inspector 最小协议、`nativeui-debug` 骨架 | 三端编译、坐标/注册生命周期单测通过 |
| V4-R2 | Inspector MVP | 已完成的 12 个组件、选择、命中和边界高亮 | 嵌套节点、Popup root、卸载清理和关闭零登记通过 |
| V4-R3 | Popup / 选择器族 | Dropdown、AutoComplete、Cascader、ColorPicker、DatePicker、TimePicker、TreeSelect、Mention、Popover、Tooltip、Popselect、Popconfirm | 定位、翻转、键盘、触摸和 Form 回归通过 |
| V4-R4 | 输入 / Form / 反馈族 | DynamicInput、DynamicTags、Form、InputNumber、InputOTP、Rate、Slider、Upload、Alert、Dialog、Drawer、Message、Modal、Notification、LoadingBar、Spin | 受控状态、宿主生命周期、弹层与 Form 回归通过 |
| V4-R5 | 导航 / 复杂展示 / 滚动族 | 通用导航、Calendar、Image、List、Table、Descriptions、Timeline、InfiniteScroll、Heatmap、Scrollbar、VirtualList、Split、Watermark | 稳定 key、虚拟化、滚动和跨 root 检查通过 |
| V4-R6 | 简单展示 / 布局收口 | 展示组件、Flex、Layout、Grid、Space、Element 及 root-only 项 | 所有合理组件均完成 full/root-only/inspection-only 分级验收 |
| V4-R7 | 扩展能力 | DevTools、组合统计、ReorderableList、Painter API、`nativeui-desktop-window` | 独立 artifact、性能门禁、三端或平台专属验收通过 |

详细组件批次、外部建议归属和完成状态统一记录在 `docs/V4_DEVELOPMENT_ROADMAP.md`。每个阶段都必须完成其 demo、API 文档、i18n、Naive 对照和测试，不能以“底座已存在”为由跳过。

### 8.1 支持等级

- `full`：稳定 anatomy、状态、part style、part interactions 和 Inspector；只有真实完全自绘需求成立时才增加 primitive。
- `root-only`：简单展示或布局组件只公开真实 root、容器、分隔条、滚动部位，不虚构内部交互。
- `inspection-only`：Provider、离散服务和不可见宿主仅登记真实 host 或可见 item，不增加无意义 style。
- `not-applicable`：没有稳定可见节点的配置或过渡能力只保留原 API，并在路线图说明为什么不接入。

## 9. 每个组件的实施清单

1. 读取 Naive UI 本地源码、styles、demo、API 和 tests，记录原行为及 Compose 不可等价点。
2. 列出最小公开 anatomy，说明每个 part 的稳定性、slot 和可用事件。
3. 明确哪些状态进入 `NativePartState`，哪些只属于组件专属 scope。
4. 接入 token 覆盖链和单实例 style；不得增加同义颜色/尺寸参数。
5. 接入 interactions，明确 disabled/loading/readonly、内置行为顺序、事件消费和三端映射。
6. 需要时提供 primitive，并验证不会绕过 Form、controller、keyboard 或 semantics。
7. 同次更新 desktopDemo/demoShared 的组件示例、API 表、zh-CN/en-US 文案、Dokka 和 `AI_USAGE_GUIDE.md`；若该组件接入 v4，自定义样式页必须新增对应的组件卡和支持注册表项。
8. 补 common 行为测试、Desktop/Android/Web 平台差异测试及 demo 文档守卫。

## 10. 验收与兼容性

### 必须验证

- `nativeui` 的 Desktop、Android、Web/Wasm 编译；涉及平台事件时运行对应 test target。
- 默认视觉和行为在未传 v4 参数时保持 v3 兼容。
- token、局部 Provider、single style、Modifier 的优先级测试。
- part 事件的目标顺序、消费、disabled/loading、keyboard/focus 和 slot modifier 测试。
- 三端 demo 中至少各有一个可操作样例；文档明确 Android long press、Web context menu 与 Desktop secondary click 的差异。
- API 表、Dokka、AI guide、zh-CN/en-US i18n 同次更新；新增 public symbol 通过 AI guide 覆盖测试。

### 已知边界

- 不支持 CSS 文件、任意 CSS selector、浏览器伪元素或浏览器 media query；Compose 分别使用强类型 part、slot、绘制 API 和 `NativeAdaptiveInfo`。
- 自定义 style 不能假定内部节点结构；仅公开 anatomy 有兼容保证。
- 非鼠标平台没有真正右键；`onContextClick` 与 `onLongPress` 是不同事件，不能自动互相触发。
- OS/浏览器原生菜单、辅助功能和 pointer 行为由平台能力决定，不能承诺像素级一致；必须在组件页写明实际降级。

## 11. 版本与迁移策略

- v4 新增 API 应默认可选，未使用时保持 v3 行为与视觉。
- 不废弃现有 `modifier`、slot、theme override 或事件回调；新 API 只提供更精确的扩展点。
- 如果现有参数和 v4 API 语义重叠，先保留旧参数并定义优先级，在至少一个大版本后再评估 deprecation。
- 每个新增 public type/Composable 都必须在 `docs/AI_USAGE_GUIDE.md` 提供可复制 Kotlin 示例。

## 12. P0/P1 已定稿决策

1. `NativePartStyle` 使用 composable state lambda 返回 `Modifier`；组件只在公开 part 解析它。
2. `NativePointerEvent.consume()` 使用内部消费标记，只控制 part -> root 传播，不暴露平台事件。
3. context menu 策略为 `KeepDefault` / `SuppressDefault`；Compose Web 当前全局阻止 canvas 浏览器菜单，`KeepDefault` 不能恢复原生菜单。
4. 首个 primitive 为 `NativeButtonBehavior`，保障按钮语义、焦点、Enter/Space 与指针状态，不绘制默认皮肤。
5. Button anatomy 为 root/label/icon；Card anatomy 为 root/header/content/footer/action，并提供 `headerScoped`。

## 13. 自定义样式 Demo

v4 在三端共享 demo 中新增固定菜单页：`自定义样式 Customization`。页面路由、菜单项、页面文案和示例实现必须位于 `demoShared`；Desktop、Android、Web/Wasm 只提供宿主能力，不得维护不同版本的说明页。

### 13.1 页面职责

该页面是 v4 个性化能力的可运行索引，而不是静态设计稿。页头说明必须明确：

- 当前已支持自定义样式/交互的组件清单。
- 各组件支持的能力：theme token、part style、part interaction、slot scope、primitive。
- 自定义只作用于公开 anatomy，未列出的内部节点没有兼容承诺。
- 三端交互差异：Desktop secondary click、Web context menu、Android long press。

支持组件清单必须从单一的 demo 注册表生成，不能在页面正文、导航和 API 文档中手写多份列表。建议模型：

```kotlin
data class NativeCustomizationDemoSpec(
    val componentKey: String,
    val title: String,
    val supportedParts: List<String>,
    val supportsThemeTokens: Boolean,
    val supportsPartStyle: Boolean,
    val supportsPartInteractions: Boolean,
    val supportsSlotScope: Boolean,
    val supportsPrimitive: Boolean,
    val cardKey: String,
    val demoKeys: List<String>,
    val card: @Composable () -> DocDemoCardSpec,
)
```

注册表只收录已完成、已测试且在当前版本可用的组件。计划中的组件可以在 v4 路线图中列出，但不能出现在“已支持”列表或渲染为空白卡片。

### 13.2 组件卡规则

每当一个组件完成 v4 扩展，必须在 `自定义样式` 页面新增一张专属卡片。卡片使用既有 `DocDemoCardSpec` / `DocDemoCard` 体系，包含真实可交互示例和可查看 Kotlin 代码，不能以截图、伪代码或参数列表代替。

每张卡至少包含：

1. 组件名及已公开 anatomy/part 清单。
2. 一个 theme 或 `NativeConfigProvider` 局部 token 覆盖示例。
3. 一个单实例 `style` 示例，展示至少一个状态差异，例如 hover、pressed、focused、disabled 或 selected。
4. 一个该组件实际支持的 part interaction、slot scope 或 primitive 示例；不支持的能力必须明确标注，而不是伪造 API。
5. 代码、说明、API 关联和 zh-CN/en-US 文案。

Button 专属卡应覆盖 root/label/icon、状态样式、`onContextClick` 和 primitive；Card 专属卡应覆盖 root/header/content/footer/action、header 双击或 root context click，以及自定义 header slot scope。每个组件只能产生一个 `DocDemoCardSpec`，多个能力使用卡内分区展示。后续组件以其自身 anatomy 为准，不能复制 Button 的无意义演示。

### 13.3 接入与验证

- 在 `demoShared` 的页面 key、sidebar options、route builder 和页面 content dispatch 同时接入 `customization` 页面；桌面 demo 不得单独维护该路由。
- 新卡与注册表项必须和组件 public API 同次提交。删改公开 part、事件或 primitive 时，注册表、卡片、组件页 API 表、AI guide 必须同步更新。
- 新增示例文案必须加入两份 demo i18n，并满足 `DemoI18nParityTest`；新增公开 API 仍须满足 `AiUsageGuideCoverageTest`。
- 为注册表添加守卫测试：每个已注册组件都有非空 content、至少一项公开 part、对应组件页和自定义卡可达；不得重复 key。P1 起，Button/Card 两卡均为必测。
- 三端 demo 均需能进入页面并执行卡片的核心操作。涉及 context click 的卡片还须分别验证 Desktop secondary click、Web default-menu 策略和 Android long press 的说明/降级。

## 14. P2 已定稿决策

1. Input anatomy 为 `root/input/prefix/suffix/clear/passwordToggle/count`，API 为 `NativeInputStyle` / `NativeInputInteractions`。仅真实文本输入拥有焦点；readonly 禁止编辑与 clear，但保留 focus、selection、context；loading 只进入状态，不全局禁用。
2. Select anatomy 为 `trigger/value/clear/arrow/menu/option/group/header/action`，API 为 `NativeSelectStyle` / `NativeSelectInteractions`。重复 option/group 使用 `NativeSelectPartScope.key`；触发器子部位传播到 trigger，弹层子部位传播到 menu。
3. Menu anatomy 为 `root/item/icon/label/extra/arrow/group/divider`，API 为 `NativeMenuStyle` / `NativeMenuInteractions`。重复 part 使用 `NativeMenuPartScope(nodeKey, nodeType, level)`；Dropdown 渲染的行不冒充 Menu anatomy。
4. Input、Select、Menu 均保持“内置行为先执行，再命中 part，最后区域 root/root”的顺序。`consume()` 不撤销已经完成的 clear、select、expand 或 Form 回调。
5. P2 不新增 Input/Select/Menu primitive，也不把既有无 scope slot 伪装成 slot scope；完全自绘入口必须等行为边界与真实复用收益稳定后再评估。
6. 自定义样式注册表在 P2 完成后固定包含 Button、Card、Input、Select、Menu；每个组件仍只有一张 `DocDemoCardSpec`，多个能力在卡内分区展示。

## 15. P3 Transfer 已定稿决策

1. Transfer anatomy 为 `root/sourcePanel/targetPanel/header/filter/list/item/checkbox/label/close/empty`，API 为 `NativeTransferStyle` / `NativeTransferInteractions`。
2. 固定面板 part 通过 `NativeTransferPartScope(part, side)` 标识；重复选项 part 通过 `side + optionValue` 提供稳定 identity。`NativeTransferPartState` 在公共状态之外提供 `checked`，并把它镜像为 `selected`。
3. 选择、取消选择、全选、清空与目标侧 close 移除都先执行内置值更新和 Form input/change，再派发命中 part -> root。`consume()` 不能撤销已完成的值更新。
4. disabled Transfer 或 disabled option 不派发操作事件。Filter 的真实输入焦点归属 `filter` part，Header 的内置按钮焦点归属对应 side 的 `header` part。
5. Android/触屏 Web 的目标侧 close 继续常显；Desktop/鼠标 Web 继续 hover 显示。context click 与 long press 仍是独立事件。
6. Transfer 不新增 slot scope 或 primitive。自定义全列表 render 继续拥有自身内部 anatomy，NativeUI 只保证外层 `list` part。
7. 自定义样式注册表在 Transfer 完成后包含 Button、Card、Input、Select、Menu、Transfer；Transfer 仍只有一张卡，卡内覆盖 token、part style 和 keyed interaction。

## 16. P3 Tree 已定稿决策

1. Tree anatomy 为 `root/node/switcher/checkbox/prefix/label/suffix/dropIndicator/empty`，API 为 `NativeTreeStyle` / `NativeTreeInteractions`。
2. 重复节点 part 通过 `NativeTreePartScope(part, nodeKey, level)` 提供稳定 identity。`NativeTreePartState` 在公共状态之外提供 `checked/indeterminate/highlighted/pending/isLeaf/checkboxDisabled/dragging/dropPosition`。
3. 节点、switcher 和 checkbox 操作保持 `built-in -> nodeProps compatibility -> part -> root`。Switcher/checkbox 不触发 node click；`consume()` 不撤销选择、勾选、展开或兼容回调。
4. Tree disabled 或 node disabled 不派发操作事件；`checkboxDisabled` 只禁用 checkbox part，不禁用 node/label。异步 loading switcher 不重复派发展开操作。
5. 拖拽开始和移动会取消待处理点击/长按；拖拽释放不派发误点击。`dropIndicator` 对应实际 inside 外框或 before/after 2dp 标记，不扩大成整行伪命中区。
6. 现有 `nodeProps.onSecondaryClick` 保持兼容并先于 v4 context part/root；新 `onContextClick` 使用次键 release，Android/触屏继续使用独立 long press。
7. Tree 不新增 slot scope 或 primitive。自定义样式注册表在 Tree 完成后包含 Button、Card、Input、Select、Menu、Transfer、Tree；Tree 一张卡覆盖 token、状态样式与 `nodeKey + level` interaction。

## 17. P4 已定稿决策

1. Checkbox anatomy 为 `root/box/mark/label`，API 为 `NativeCheckboxStyle` / `NativeCheckboxInteractions`；状态补充 `checked/indeterminate`。切换先执行，再派发命中 part -> root；disabled 不派发操作事件，focus callback 仅 root。
2. Radio anatomy 为 `root/indicator/mark/label`，API 为 `NativeRadioStyle` / `NativeRadioInteractions`；选择与 RadioGroup 更新先执行。P4 anatomy 只接入 `NativeRadio`，`NativeRadioButton` 保持既有 API。
3. Switch anatomy 为 `root/rail/thumb/icon/checkedContent/uncheckedContent`，API 为 `NativeSwitchStyle` / `NativeSwitchInteractions`。loading 进入 part state 并和 disabled 一样阻止操作事件，但仍保留既有可聚焦语义。
4. Tabs anatomy 为 `root/nav/tab/label/close/add/indicator/prefix/suffix`，重复 part 使用 `NativeTabsPartScope(part, index, label)`。`NativeTabsContent` 是独立内容 API，不属于导航 anatomy。
5. Tabs 的 Tab/Close/Add 暴露真实焦点，root 汇总导航区是否存在焦点；Nav/Label/Indicator/Prefix/Suffix 不伪造焦点。滚轮和滚动开始取消待处理 click/long press，避免滚动后误触发。
6. 四个组件都遵循 `built-in -> part -> root`；`consume()` 只停止 part -> root，不撤销已经完成的切换、选择、新增或关闭。
7. P4 不新增 primitive 或 slot scope。自定义样式注册表最终包含 Button、Card、Input、Select、Menu、Transfer、DataTable、Tree、Checkbox、Radio、Switch、Tabs，每个组件一张卡。

## 18. P3 DataTable 已定稿决策

1. DataTable anatomy 为 `root/table/header/headerCell/body/row/cell/selection/expand/expandedRow/summary/loading/empty/pagination`，API 为 `NativeDataTableStyle` / `NativeDataTableInteractions`。
2. `row` 使用稳定 `rowKey`；`cell/selection/expand` 使用 `rowKey + columnKey`；`headerCell/summary` 使用 `columnKey`。纵向/横向虚拟化、固定列、合并单元格和树形缩进不改变 identity。
3. `NativeDataTablePartState` 在公共状态之外提供 `checked/sorting/filtered/striped/fixed/columnType`。loading 进入所有 part state，并阻止操作类事件和内置更新。
4. 选择、展开、排序、筛选先执行内置状态更新；行操作随后执行 `rowProps.onClick` 或 `onRowClick`；最后派发命中 part -> root。`consume()` 不撤销已经完成的内置或兼容回调。
5. selection/expand 控件拥有独立 part owner，不额外触发 row click。既有 `rowProps.onContextMenu` 先于 v4 context part/root，并继续提供窗口物理像素坐标。
6. DataTable 不新增 slot scope 或 primitive。自定义样式注册表新增 DataTable 单卡，卡内覆盖 token、row/cell 状态样式与 rowKey + columnKey interaction。

## 19. P4 首批收口与后续扩展

P4 已完成 `Checkbox、Radio、Switch、Tabs`，并使首批深度定制组件达到 12 个。这个数字只表示第一轮状态机和 anatomy 验证完成，不是 v4 支持上限。

从 V4-R0 起按“能合理改造的组件尽量全部改造”执行。预计约 89 个组件最终具备不同等级的 v4 支持；`Config Provider、Global Style、Discrete API、Collapse Transition` 等没有独立稳定视觉结构的入口只接入适用的 host/Inspector 协议，不添加虚假的 part style。完整清单和阶段状态见 `docs/V4_DEVELOPMENT_ROADMAP.md`。

## 20. 外部建议报告

来自 v3 使用项目的建议原文已纳入仓库：`docs/NATIVEUI_0_4_SUPPORT_PROPOSAL.md`。报告中的上下文交互、Inspector、组件选择与高亮、组合统计、DevTools、可重排列表、Painter API 和 Desktop 窗口 UI 均进入 v4 路线，具体阶段和验收状态见 `docs/V4_DEVELOPMENT_ROADMAP.md`。

实现必须遵守三个边界：

1. Inspector 只检查 NativeUI 公开节点和显式使用 `nativeInspectable` 登记的普通 Compose 节点，不冒充 IDE Layout Inspector。
2. 组合统计是 NativeUI 库内插桩/估算，不能解释 State 来源、Compose skip 原因、Slot Table 或完整 Modifier Node。
3. Desktop 自定义窗口的 resize、吸附、阴影、全屏和系统按钮行为按 Windows、macOS、Linux X11/Wayland 的真实能力降级，并放在独立 Desktop artifact。

## 21. V4-R2 Inspector MVP 已定稿契约

1. `nativeui` 只承载最小检查协议、no-op sink、`NativeInspectionRoot`、`Modifier.nativeInspectable`、`NativeInspectableNode` 和组件插桩；registry、选择状态和高亮 Overlay 位于可选 `nativeui-debug`，依赖方向不得反转。
2. `NativeInspectionState.hitTest` 只检查指定 `rootId`，命中优先级固定为更深 parent 链、较小 bounds、较晚 registration。节点卸载、`clearRoot` 或 `clear` 必须同步清理失效的 selected/hovered identity。
3. `NativeInspectionOverlay` 仅在 `selectionMode=true` 时拦截指针；hover 和 selected 边界使用窗口坐标换算到 Overlay，本身不参与被检查内容的测量。标签只展示 component、公开 part 和物理像素尺寸。
4. Popup 和多窗口必须使用独立 root。共享 Popup host 自动调用 `allocateRootId(parentRootId, "popup")` 并通过 `NativeInspectionRoot` 清空跨 root parent；Popup 关闭后依赖组合卸载完成零登记。
5. 首批自动插桩范围为 Button、Card、Input、Select、Menu、Transfer、DataTable、Tree、Checkbox、Radio、Switch、Tabs。Select 的组件根就是公开 trigger；虚拟列表只登记实际已组合项。
6. 属性只允许 `NativeInspectionValue`。Input value 始终使用 `Redacted`；任意业务 key 只有在 String、数值、Boolean、Char 或 enum 时才能进入 stableKey，组合 key 任一非空部分不安全时整体省略。
7. R2 属性面板只展示受控公开状态和配置。有效 palette、semantic token、component override 及覆盖来源属于 R7 DevTools；不得在 R2 通过反射、任意对象序列化或字符串化伪造。

## 22. V4-R3 Popup / 选择器族契约

Popup 组件不能伪造跨 Compose root 的单一视觉根。主内容侧以真实 `trigger` 或 `input` 作为组件根，Popup 侧以 `menu` 或 `panel` 作为独立 inspection root；Popup 关闭后，重复 part 的命中边界与 registration 必须随组合卸载清理。

| 组件 | 稳定 anatomy | 重复 identity / 专属状态 |
| --- | --- | --- |
| Dropdown | `trigger/menu/option/group/divider/icon/label/arrow` | option/group/divider 使用 node key，级联 option 额外携带 level；状态包含 active、childActive、pending |
| AutoComplete | `input/menu/option/group/empty` | option 使用 value，group 使用 key；状态包含 pending |
| Cascader | `trigger/value/tag/clear/arrow/menu/column/option/checkbox/loading/empty` | option/checkbox 使用 typed value + level；状态包含 checked、indeterminate、pending、loading、isLeaf |
| ColorPicker | `trigger/preview/value/panel/saturation/hue/alpha/mode/input/swatch/action` | swatch 使用颜色字符串，action 使用 action 枚举；状态包含 activeMode 与 selected |
| DatePicker | `trigger/input/clear/icon/panel/header/navigation/calendar/cell/time/action/shortcut` | cell/shortcut 使用 portable timestamp 或 action key；状态包含 today、included、pending、rangePosition |
| TimePicker | `trigger/input/clear/icon/panel/column/option/action` | option 使用 unit + value；状态包含 active、pending |
| TreeSelect | `trigger/value/tag/clear/arrow/menu/tree/header/action/empty` | tag 使用 selected key；tree 内部继续由 NativeTree 自己登记稳定 node identity |
| Mention | `input/menu/option/loading/empty` | option 使用 value；状态包含 pending 与 active prefix |
| Popover | `trigger/panel/arrow/header/content/footer` | 固定 part；状态包含 expanded 与 resolved placement |
| Tooltip | `trigger/panel/arrow/content` | 固定 part；状态包含 expanded 与 resolved placement |
| Popselect | `trigger/panel/menu/option/group/header/action/empty/checkmark` | option 使用 value，group 使用 key；状态包含 selected、pending |
| Popconfirm | `trigger/panel/icon/content/action/positiveButton/negativeButton` | action button 使用 Positive/Negative；状态包含 activeAction/loading |

统一事件顺序为 `built-in -> hit part -> region root`。主内容侧的 region root 是 `trigger/input`，Popup 侧的 region root 是 `menu/panel`；`consume()` 只停止 hit part 到 region root 的传播，不撤销打开、关闭、选择、清空、确认、Form input/change 或既有兼容回调。disabled option 不派发操作事件；loading 是否阻止操作继续遵循组件原有状态机。Desktop/Web 鼠标使用 secondary release，Android/触屏使用独立 long press，二者不互相合成。

R3 不新增 primitive。Popover/Tooltip 的 trigger slot、AutoComplete 的 input slot、各选择器的 render slot 仍保持既有结构 ownership；只有能够保证宿主 modifier、语义和事件不会丢失时才在后续阶段增加 scoped slot。

## 23. V4-R4 反馈 / 宿主族契约

反馈组件既包含单个可见 surface，也包含命令式 host、Popup 和退出动画。公开 anatomy 必须跟随真实可见节点；Provider、host state 和 reactive handle 本身不登记伪节点。

| 组件 | 稳定 anatomy | identity / 生命周期 |
| --- | --- | --- |
| Alert | `root/icon/header/content/close` | 固定 part；状态包含 type、bordered、closable |
| Dialog | `root/mask/panel/icon/header/content/action/positiveButton/negativeButton/close` | Window Popup 使用独立 Inspector root；Parent 挂载保留当前 root；inline card 保持同一 anatomy |
| Drawer | `root/mask/panel/header/content/footer/close/resizer` | Popup 使用独立 Inspector root；状态包含 placement、resizable、dragging |
| Message | `root/icon/header/content/timestamp/close` | host item 使用稳定 message id；popupLayer 按 placement 为每个 Popup 建立独立 Inspector root |
| Modal | `root/mask/panel/header/content/footer/action/close/positiveButton/negativeButton` | host item 使用稳定 modal id；每个 Popup 独立 root，Card/Dialog preset 不重复登记内部组件树 |
| Notification | `root/avatar/header/description/content/meta/action/close` | host item 使用稳定 notification id，退出动画结束后才卸载 |
| LoadingBar | `root/bar` | 只在可见或退出动画仍组合时登记，完全隐藏后零登记 |
| Spin | `root/content/overlay/indicator/description` | standalone 与 description-only 分支各自只登记一个 `NativeSpin` root |

统一事件顺序为 `built-in -> hit part -> root`。关闭、确认、取消、遮罩关闭、拖拽/resize 和 host dismiss 等内置行为先完成，再派发命中 part 与 root；`consume()` 只阻止 part 向 root 继续传播，不撤销已经完成的行为。disabled/loading 是否阻止事件继续遵循各组件原有状态机。

Message、Modal、Notification 的 command item 在 create/update/退出动画期间必须保留创建时分配的 Long identity，并用该值作为 Inspector stableKey；调用方重复传入已占用 id 时 host 必须重新分配，不能产生重复 identity。style/interactions 随 item update 保留，除非调用方显式替换。

Dialog、Drawer、Modal 创建的每个 Compose `Popup` 都必须包裹独立 `NativeInspectionRoot`；直接挂载到 Parent 的有界层不创建新 root。Message 在 popupLayer 模式下可能同时为多个 placement 创建 Popup，因此独立 root 必须位于 placement 循环内部。Message/Notification 的 title、content、description、timestamp 等业务文本不得进入 Inspector properties；只登记 type、placement、closable 等受控元数据。

Message 与 Notification 从 host 列表移除时先进入 Exiting phase，保持 item、stableKey 和 Inspector 节点直到退出时长结束，再触发 after-leave 并卸载。LoadingBar 的 `NativeComponentInspection` 位于 `AnimatedVisibility` 内容内部，隐藏完成后不能留下透明检查节点。Modal Card/Dialog/Confirm preset 只发布 `NativeModal` 组件树：复用的 `NativeCard` / `NativeDialogCard` 保留视觉、布局和交互实现，但通过内部 composition local 禁止重复 Inspector ownership。

R4 不新增反馈族 primitive 或 slot scope。Customization 注册表在本批完成后包含 40 个组件；八张反馈卡分别展示真实 style 和 interaction，并同步组件 API、双语 i18n、AI guide、common 行为测试及 host/Inspector 源码守卫。

## 24. V4-R5 导航 / 复杂展示 / 滚动族契约

R5 覆盖 24 个可见组件。每个组件按真实节点公开 anatomy，不把 DOM class、内部滚动容器或复用子组件重复登记为第二棵组件树。

| 组件 | 稳定 anatomy | identity / ownership |
| --- | --- | --- |
| Avatar / AvatarGroup | `root/image/content`；Group 为 `root/avatar/rest` | 单 Avatar 为固定 part；Group avatar 使用 option key + index |
| Carousel | `root/slides/slide/dots/dot/arrows/previous/next` | slide 与 dot 使用 slide key + index |
| Collapse | `root/item/header/arrow/headerExtra/content` | 重复节点使用 item name |
| PageHeader | `root/header/main/back/avatar/title/subtitle/extra/content/footer` | 固定 part |
| Tag | `root/leading/content/close` | 固定 part |
| FloatButton | `root/body/icon/description/close/menu` | 固定 part，内置关闭/展开先执行 |
| Affix | `root` | root-only，状态包含 affixed 与 position |
| Anchor | `root/rail/indicator/background/link` | link 使用规范化 href |
| BackTop | `root/button/content` | 固定 part，滚动命令先执行 |
| Breadcrumb | `root/item/link/separator` | 重复节点仅使用 item index，不伪造业务 key |
| Pagination | `root/prefix/item/sizePicker/quickJumper/suffix` | item 使用 itemType + page，不提供 index |
| Steps | `root/item/indicator/title/description/separator` | 重复节点仅使用 step index |
| Calendar | `root/header/grid/dateHeader/cell` | cell 使用 portable timestamp + index |
| Image | `root/image/placeholder/error/preview/toolbar/action` | toolbar action 使用强类型 action；preview 为独立 Inspector root |
| List | `root/header/item/prefix/main/suffix/footer` | item 使用 key + index |
| Table | `root/head/body/row/headerCell/dataCell` | 使用 rowIndex / columnIndex |
| Descriptions | `root/header/title/table/row/label/content` | 使用 rowIndex / itemIndex |
| Timeline | `root/item/axis/line/marker/title/content/meta` | item 使用 key + index |
| InfiniteScroll | `root/content` | 不伪造 loading/finished part；内部滚动条不重复登记 |
| Heatmap | `root/content/table/labels/cell/footer/indicator` | cell 使用 timestamp + rowIndex / columnIndex |
| Scrollbar | `root/viewport/content/verticalTrack/verticalThumb/horizontalTrack/horizontalThumb` | 只有主 `NativeScrollbar` 持有定制入口；状态包含 overflow 与 dragging |
| VirtualList | `root/viewport/item` | item 使用 key + index，只登记当前已组合项；内部滚动条不重复登记 |
| Split | `root/pane1/pane2/trigger` | 固定 part，状态包含 direction 与 dragging |
| Watermark | `root/content/overlay` | 只登记受控配置元数据，不把水印文本或业务内容转换为 stable key |

统一事件顺序为 `built-in -> hit part -> root`。导航、选择、页码更新、滚动、拖拽、图片预览和关闭等内置行为先完成，再派发命中 part 与 root；`consume()` 只阻止 part 向 root 传播，不撤销已经完成的行为。disabled 或不可操作状态继续遵循组件原有状态机。

空 `style` 与 `interactions` 必须完全不安装额外 pointer modifier。Compose 中透明的顶层兄弟只要持有 pointer modifier 就会参与命中并阻断后层内容，因此只把 dispatcher 设为 disabled 不足以保持 v3 行为。显式定制时才安装 part 指针插桩。

R5 不新增 primitive 或 slot scope。Customization 注册表在本批完成后包含 64 个组件；24 张卡、组件 API、双语 i18n、AI guide、common resolver/state/事件顺序测试和注册表/Inspector 源码守卫必须同批更新。

## 25. V4-R6 简单展示 / 布局族契约

R6 覆盖最终 25 个可见组件，并明确区分 root-only 与结构化 anatomy。单一 Text/Canvas/布局根、动画复制项、调用方子内容和内部测量包装不得为了统一接口被伪造成公开 part。

| 分级 | 组件 | 稳定 anatomy / identity |
| --- | --- | --- |
| root-only | Ellipsis、GradientText、Icon、Typography、Countdown、Code、NumberAnimation、Time、Highlight、Marquee、Flex、Grid、Space、Element | 只公开 `root`；PartState 携带受控类型、布局或运行状态，不携带业务文本 |
| structured | Divider | `root/leftLine/title/rightLine`；垂直模式只有 root |
| structured | Empty | `root/icon/description/extra`；仅登记实际可见区域 |
| structured | Log | `root/viewport/content/loader`；日志内容不进入 Inspector |
| structured | QRCode | `root/code/icon`；二维码 value 不进入 Inspector |
| structured | Statistic | `root/label/value/prefix/content/suffix`；value 不被字符串化 |
| structured | Thing | `root/avatar/main/header/title/headerExtra/description/content/footer/action`；按实际 slot/text 可见性登记 |
| structured | Badge | `root/content/badge`；隐藏 badge 不登记 |
| shape-dependent | Progress | `root/rail/fill/indicator`；fill 仅在线性形态是独立节点，多圈 scope 使用真实 index |
| structured | Result | `root/icon/header/title/description/content/footer`；按实际 slot/text 可见性登记 |
| repeated | Skeleton | `root/item`；repeat item 使用稳定 index |
| shared ownership | Layout | `root/header/footer/content/sider/resizeHandle/trigger`；所有子组件继承最近 Layout 根的 customization/Inspector ownership |

root-only style 使用 `NativeRootPartStyle<S>`，结构化 style 使用 `NativeStructuredPartStyle<S>`；只有 Progress 与 Skeleton 的重复/形态节点需要 `NativeStructuredPartInteractions<P>` scope resolver。统一事件顺序仍为 `built-in -> hit part -> root`，`consume()` 只停止向 root 传播。

空 style/interactions 不追加 pointer modifier，但 Inspector 启用时仍登记低成本节点。Inspector properties 只允许受控枚举、布尔和数值配置，Ellipsis/Code/Time/Highlight 文本、Log 内容、QRCode value、Statistic value、Thing/Result 业务文本均不得进入属性模型。

带尾随 Composable slot 的既有 API 必须保持源码兼容。Badge、Icon、Statistic、Thing、Countdown、Result 使用旧签名、interactions-only 和 style + optional interactions 三组重载，让原 slot 继续位于最后。Ellipsis、Code、Time、Highlight 的文字样式参数已占用 `style` 名称，因此组件 part 定制参数固定命名为 `partStyle`。

R6 不新增 primitive 或 slot scope。Customization 注册表在本批完成后包含最终 89 个组件；25 张卡、组件 API、双语 i18n、AI guide、common resolver/state/事件顺序测试和注册表/Inspector 源码守卫必须同批更新。

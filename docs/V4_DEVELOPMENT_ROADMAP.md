# NativeUI v4 开发路线图

状态：`0.4.0` 已发布到 Maven Central；完整跨平台人工矩阵持续跟踪
更新时间：2026-07-24
发布日期：2026-07-24
规范：`docs/V4_CUSTOMIZATION_SPEC.md`
外部输入：`docs/NATIVEUI_0_4_SUPPORT_PROPOSAL.md`
人工验收：`docs/V4_MANUAL_VISUAL_ACCEPTANCE.md`

## 1. 总目标

v4 不停在首批 12 个组件。所有具有稳定视觉或交互结构的组件都应按真实能力接入 `full`、`root-only` 或 `inspection-only` 支持；不得给非视觉 Provider、离散服务或纯过渡能力伪造 anatomy。

当前基线：

- 已完成或已接入深度定制：首批 12 个组件、R3 Popup/选择器族 12 个组件、R4 输入/Form 与反馈/宿主两批共 16 个组件、R5 导航/复杂展示/滚动族 24 个组件，以及 R6 简单展示/布局族 25 个组件，累计 89 个组件。
- 已具备公共底座：`NativePartStyle`、`NativeInteractions`、组件专属 style/interactions、`NativeButtonBehavior`、Card scoped header、共享 Customization 页面和单一注册表。
- 预计新增约 77 个可见组件，最终约 89 个组件具备不同等级的 v4 支持。
- 每个组件仍需同步 Naive UI 对照、demo、API、Dokka、AI Guide、zh-CN/en-US i18n、测试和 `DEVELOPMENT_MEMORY.md`。

## 2. 执行阶段

| 阶段 | 状态 | 工作内容 | 验收重点 |
| --- | --- | --- | --- |
| V4-R0 | 已完成 | 修订规范、全组件分级、采纳建议报告 | 规划在仓库内可恢复、无相互矛盾的固定 12 个上限 |
| V4-R1 | 已完成 | 事件窗口坐标、ContextMenu Anchor、`NativeContextMenu`、Inspector 协议、debug 模块骨架 | Desktop/Android/Wasm 编译，坐标与注册生命周期测试 |
| V4-R2 | 实现完成，待人工目视验收 | 12 个现有组件接入 Inspector；组件选择、最深节点命中、边界高亮 MVP | 三端构建、测试、发布产物和 Web runtime smoke 已通过；Canvas 自动截图受限，交互目视按验收手册复核 |
| V4-R3 | 已完成 | Popup/选择器族 12 个组件完整改造 | anatomy、稳定 identity、独立 Popup root、三端构建与测试 |
| V4-R4 | 已完成 | 输入/Form 与反馈宿主族完整改造 | 受控状态、焦点、弹层宿主和生命周期 |
| V4-R5 | 已完成 | 导航、复杂展示和滚动族完整改造 | 稳定 identity、虚拟化、滚动、跨 root |
| V4-R6 | 已完成 | 简单展示、布局和 root-only 项收口 | 不伪造 anatomy，Customization 页面按需挂载 |
| V4-R7 | 已完成，待人工平台验收 | DevTools、组合统计、ReorderableList、Painter、Desktop Window | 自动化门禁、独立 artifact 和本地发布已通过；真实窗口管理器、触摸与像素观感按验收手册复核 |
| V4-R8 | 已完成，待人工平台验收 | DataTable 行激活/Pagination、文件对话框、Upload 请求状态 | 三端、浏览器、Android host、发布制品和独立消费者门禁通过；真实系统对话框与触摸/像素矩阵按验收手册复核 |

## 3. 组件批次

### V4-R3 Popup / 选择器族（12）

Dropdown、AutoComplete、Cascader、ColorPicker、DatePicker、TimePicker、TreeSelect、Mention、Popover、Tooltip、Popselect、Popconfirm。

### V4-R4 输入 / Form 族（8，已完成）

DynamicInput、DynamicTags、Form、InputNumber、InputOTP、Rate、Slider、Upload。

### V4-R4 反馈 / 宿主族（8，已完成）

Alert、Dialog、Drawer、Message、Modal、Notification、LoadingBar、Spin。

### V4-R5 通用 / 导航族（12，已完成）

Avatar、Carousel、Collapse、PageHeader、Tag、FloatButton、Affix、Anchor、BackTop、Breadcrumb、Pagination、Steps。

### V4-R5 复杂展示 / 滚动族（12，已完成）

Calendar、Image、List、Table、Descriptions、Timeline、InfiniteScroll、Heatmap、Scrollbar、VirtualList、Split、Watermark。

### V4-R6 简单展示 / 布局族（25，已完成）

Divider、Ellipsis、GradientText、Icon、Typography、Countdown、Code、Empty、Log、NumberAnimation、QRCode、Statistic、Thing、Time、Highlight、Badge、Marquee、Progress、Result、Skeleton、Flex、Layout、Grid、Space、Element。

### Inspection-only / Not-applicable

Config Provider、Global Style、Discrete API、Collapse Transition 只接入真实 host、可见 item 或检查协议。若没有稳定可见节点，则标记 `not-applicable`，不添加 style/interactions。

## 4. 外部建议采纳矩阵

| 建议 | 结论 | 阶段 | 模块 |
| --- | --- | --- | --- |
| 右键、长按、双击与窗口坐标 | 采纳 | V4-R1 起 | `nativeui` |
| 强类型 ContextMenu Anchor / `NativeContextMenu` | 采纳 | V4-R1 | `nativeui` |
| Inspector 注册协议 | 采纳 | V4-R1 | `nativeui` 最小协议 + no-op sink |
| 组件树、选择、边界高亮和属性查看 | 采纳 | V4-R2 | `nativeui-debug` |
| 有效 palette、semantic token 与 component override 查看 | 采纳 | V4-R7 | `nativeui-debug` DevTools 属性面板 |
| 组合执行统计 | 采纳，明确为库内估算 | V4-R7 | `nativeui-debug` |
| Native DevTools 面板与扩展页 | 采纳 | V4-R7 | `nativeui-debug` |
| 通用可重排列表与拖拽手柄 | 采纳 | V4-R7 | `nativeui` |
| DataTable 行激活与子控件事件仲裁 | 采纳 | V4-R8 | `nativeui` |
| DataTable 完整委托 Pagination 配置和插槽 | 采纳 | V4-R8 | `nativeui` |
| 独立跨平台文件对话框 | 采纳，按平台能力降级 | V4-R8 | `nativeui` |
| Upload 请求 token、终态保护和异步取消决定 | 采纳 | V4-R8 | `nativeui` |
| 图片 Painter API | 采纳，先重构共享 loader/cache | V4-R7 | `nativeui` |
| Compose Desktop 窗口 UI | 采纳，平台降级 | V4-R7 | `nativeui-desktop-window` |

依赖方向固定为：

```text
nativeui
  -> 最小 inspection 协议、no-op sink、组件插桩

nativeui-debug
  -> registry、InspectionHost、选择、高亮、统计、DevTools

nativeui-desktop-window
  -> Desktop Window、标题栏、拖拽、窗口控制和平台降级
```

不能把 Inspector 协议全部放在 `nativeui-debug`，否则 `nativeui` 组件无法在不反向依赖 debug artifact 的情况下登记节点。

## 5. 明确边界

- Inspector 只覆盖 NativeUI 与显式 `Modifier.nativeInspectable` 节点，不读取任意内部 Composable 树。
- 属性模型使用受控 sealed value，不对任意对象或输入内容调用 `toString()`。
- Debug 默认关闭；关闭时不登记节点、不监听坐标、不采样统计，卸载时必须注销。
- Popup 和多窗口使用独立 `rootId`；虚拟列表只登记当前已组合项。
- 组合统计不解释 State 来源、skip 原因、Slot Table 或完整 Modifier Node。
- Desktop Window 的 resize、吸附、阴影、系统按钮和 Wayland 行为按平台能力降级。

## 5.1 V4-R2 当前实现

- Button、Card、Input、Select、Menu、Transfer、DataTable、Tree、Checkbox、Radio、Switch、Tabs 已自动登记组件根与实际公开 part；Select 的组件根直接对应公开 `trigger`，不重复登记同一边界。
- `NativeInspectionState` 已支持 root/node 查询、最深节点命中、选择、悬停和卸载清理。同一位置按 parent 深度、较小边界、较晚登记依次决定命中结果。
- `NativeInspectionOverlay` 只在选择模式拦截指针，绘制 hover/selected 边界，并显示组件、part 和物理像素尺寸。
- 共享 Popup host 自动使用 `allocateRootId` 和 `NativeInspectionRoot` 创建独立 root；Popup 关闭后随组合卸载注销节点。
- Input value 固定登记为 `Redacted`。Menu/Transfer/DataTable/Tree 的业务 identity 只接受 String、数值、Boolean、Char 或 enum；不对任意对象执行 `toString()`。
- Customization 页面已加入可运行 Inspector 卡和双语文案；测试源码已覆盖命中优先级、选择/悬停、卸载、no-op sink、Popup root、12 组件单根插桩和 Demo 可达性。
- 阶段末统一验证已通过：`nativeui-debug:desktopTest`、`nativeui:desktopTest`、`demoShared:desktopTest`、Desktop Demo 编译、NativeUI/Debug Android 与 Wasm 编译、Android APK、Web production distribution，以及 `nativeui-debug:publishToMavenLocal`。
- Web production 页面已在本地浏览器挂载 1280×720 Compose Canvas，控制台无应用 error。当前内置浏览器对该 Canvas 的 CDP 截图持续超时，因此选择、高亮、Popup 打开/关闭的最终目视证据仍需人工复核。

## 6. Customization 页面扩展

组件数量扩大后，页面改为“单一注册表 + 搜索/分类 + 按需挂载卡片”。每个完成组件仍保留一张可运行卡，但页面不能同时组合全部组件内容；注册表只能展示已完成且已测试的能力。

### V4-R3 完成记录（2026-07-15）

- 12 个组件已完成静态接入：Tooltip、Popover、Popconfirm、Popselect、Dropdown、AutoComplete、Cascader、ColorPicker、DatePicker、TimePicker、TreeSelect、Mention。
- Tooltip、Popover、Popconfirm、Popselect 的 trigger 与 Popup 内容使用独立 dispatcher/Inspector root；弹层子 part 只向当前 panel/menu root 传播。
- Dropdown、AutoComplete、Cascader、ColorPicker 已覆盖稳定 node/value/action identity，并保持既有受控状态、键盘、触摸与 Form 行为。
- DatePicker 已覆盖 `trigger/input/clear/icon/panel/header/navigation/calendar/cell/time/action/shortcut`；日期、月份、季度、年份单元使用时间戳身份，双日历重复日期通过 occurrence 区分渲染节点，快速跳转 Popup 使用独立 dispatcher。
- TimePicker 已覆盖 `trigger/input/clear/icon/panel/column/option/action`；option identity 使用 `unit + value`，禁用 option/action 不进入操作事件派发。
- TreeSelect 已覆盖 `trigger/value/tag/clear/arrow/menu/tree/header/action/empty`；tag 使用选中 key，`tree` 只拥有包裹区域，内部节点继续由 `NativeTree` anatomy 管理。
- Mention 已覆盖 `input/menu/option/loading/empty`；option 使用 value identity，part state 包含 `pending` 与 `activePrefix`，输入检查属性保持脱敏。
- Customization 注册表已扩为 24 个组件，R3 12 张可运行卡、组件 API、AI Guide、双语 i18n、注册表/源码/common 测试和开发记忆已同步完成。
- 遵循“大模块完成后再编译”的约定，12 个组件全部收口后才集中运行 Desktop、Android、Wasm、debug 模块和三个 demo 的完整验证；268 个任务成功，V4-R3 正式完成。

### V4-R4 输入 / Form 子批实现记录（2026-07-16）

- DynamicInput、DynamicTags、Form、InputNumber、InputOTP、Rate、Slider、Upload 已接入组件专属 anatomy、强类型 style/interactions、稳定 part identity 和 Inspector；未传 R4 参数时沿用原有视觉、状态与 Form 行为。
- DynamicInput 行身份使用随新增、删除、排序同步移动的内部 `rowKey`；DynamicTags 的 String/Option 标签分别使用字符串或 option value，并同时保留 index。
- Form 外层 style/interactions 由 FormItem 按 part 合并局部覆盖；有 path 的表项使用 path identity，匿名项使用组合生命周期内稳定的内部 identity。
- InputNumber 复用输入底座的真实 hover/pressed/focused 状态；InputOTP 单元使用 index identity，readonly 仍可聚焦和选择，但不允许编辑。
- Rate 将 item 命中区和真实 icon 分开登记；Slider 覆盖 rail/fill/thumb/mark/markLabel/tooltip，thumb 使用 index/value，刻度相关 part 使用 value。
- Upload 文件 part 使用 fileId，操作 part 额外使用强类型 action；删除、重试、下载和打开目录等 suspend 业务完成后才派发命中 part 与 root。
- Customization 注册表由 24 项扩为 32 项，8 张可运行卡、8 个组件 API、zh-CN/en-US i18n、AI Guide、common resolver/identity/事件顺序测试与注册表源码守卫已同步。
- 集中编译发现 Rate/Slider 将新参数放在原尾随 icon/thumb slot 后会破坏 v3 trailing lambda 源码调用；现通过兼容重载保留旧调用，同时支持仅 style、仅 interactions 或二者组合。输入/Form 子批统一运行 NativeUI/debug Desktop 测试、Android/Wasm 编译和 Desktop/Android/Web demo，268 个任务全部成功。

### V4-R4 反馈 / 宿主子批实现记录（2026-07-17）

- Alert、Dialog、Drawer、Message、Modal、Notification、LoadingBar、Spin 已接入组件专属 anatomy、强类型 style/interactions、part state 和 Inspector；未传 R4 参数时保留原有视觉、回调、计时、动画与 host 行为。
- Dialog、Drawer、Modal 的 Popup 使用独立 Inspector root；Message 的 popupLayer 按 placement 在循环内建立独立 root。Message、Modal、Notification 的命令实例使用 host 分配的稳定 Long identity，并在 update 与退出动画期间保持 stableKey。
- Message/Notification 的业务文本不进入 Inspector properties；Message/Notification 节点在退出动画完成后卸载，LoadingBar 的登记随 `AnimatedVisibility` 完全隐藏而清理。
  - Modal Card/Dialog/Confirm preset 只发布一个 `NativeModal` 组件树；内部复用的 NativeCard/NativeDialogCard 通过 composition local 关闭 Inspector ownership，同时保留原组件视觉、布局和事件实现。
- Customization 注册表由 32 项扩为 40 项，8 张可运行卡、8 个组件 API、zh-CN/en-US i18n、AI Guide、common resolver/identity/事件顺序测试与 host/Inspector 源码守卫已同步。

### V4-R5 实现记录（2026-07-17）

- Avatar、Carousel、Collapse、PageHeader、Tag、FloatButton、Affix、Anchor、BackTop、Breadcrumb、Pagination、Steps，以及 Calendar、Image、List、Table、Descriptions、Timeline、InfiniteScroll、Heatmap、Scrollbar、VirtualList、Split、Watermark 已接入组件专属 anatomy、PartState、Style、Interactions 和 Inspector。
- 重复节点使用各组件真实 identity：AvatarGroup/Carousel/List/Timeline/VirtualList 保留 key 与 index，Collapse 使用 item name，Anchor 使用规范化 href，Breadcrumb/Steps 使用 index，Pagination 使用 itemType/page，Calendar/Heatmap 使用 timestamp 与位置，Table/Descriptions 使用行列位置；不为没有业务 key 的节点伪造 key。
- Image preview 使用独立 Inspector root；VirtualList 只登记当前已组合项；InfiniteScroll 和 VirtualList 的内部滚动条保持单一 ownership。只有主 `NativeScrollbar` 公开 Scrollbar 定制入口，内部复用不会发布第二棵 Scrollbar 组件树。
- Empty style/interactions 不安装额外 pointer modifier，保证停止态 overlay 和透明兄弟节点维持原有穿透行为；显式定制仍按 `built-in -> hit part -> root` 派发，`consume()` 只停止 part 到 root。
- Customization 注册表由 40 项扩为 64 项，新增 24 张真实可运行卡；24 个组件文档 API、zh-CN/en-US i18n、AI Guide、两组 common 契约测试与注册表/Inspector 源码守卫同步完成。
- 集中验证 268 个任务全部成功，覆盖 NativeUI/demoShared Desktop 测试、NativeUI/debug Android 与 Wasm 编译及 Desktop/Android/Web demo。Web production 真实交互已验证 Customization 与普通页面导航、Image preview Popup 开关、Scrollbar 滚动、VirtualList 虚拟项滚动/点击，应用控制台无 error。

### V4-R6 实现记录（2026-07-17）

- Divider、Ellipsis、GradientText、Icon、Typography、Countdown、Code、Empty、Log、NumberAnimation、QRCode、Statistic、Thing、Time、Highlight、Badge、Marquee、Progress、Result、Skeleton、Flex、Layout、Grid、Space、Element 已接入组件专属 Part、PartState、Style、Interactions 和 Inspector。
- Ellipsis、GradientText、Icon、Typography、Countdown、Code、NumberAnimation、Time、Highlight、Marquee、Flex、Grid、Space、Element 按真实实现保持 root-only；其余 11 个组件只公开 Compose 中确有独立布局或绘制边界的结构化 part。
- Progress 仅在线性形态登记独立 fill，圆形单 Canvas 不伪造 fill；Skeleton repeat item 使用稳定 index；Layout Header/Footer/Content/Sider/resizeHandle/trigger 继承 Layout 根的单一 ownership。
- Inspector 只登记受控配置元数据，不采集 Ellipsis/Code/Time/Highlight 文本、Log 内容、QRCode value、Statistic value、Thing/Result 业务文本。空 style/interactions 不追加 pointer modifier。
- Customization 注册表由 64 项扩为最终 89 项，25 张可运行卡、25 个组件 API、zh-CN/en-US i18n、AI Guide、两组 common 契约测试和注册表/Inspector 源码守卫同步完成。
- R6 root-only/结构化 style 与 scoped interactions 三类 resolver、`empty -> emptyState` i18n 路径迁移、带尾随 Composable slot 的三重兼容重载均已由规范、公共 API 与测试锁定。
- 集中验证 268 个任务全部成功，覆盖 NativeUI/demoShared Desktop 测试、NativeUI/debug Android 与 Wasm 编译及 Desktop/Android/Web demo。Web production 真实交互已验证首屏 Canvas、普通 Button 导航与点击计数、Customization 导航和 89 项清单，以及 Element `Semantic section` 点击后状态更新为 `element root`；应用控制台无 error。

### V4-R7 完成记录（2026-07-20）

- `nativeui-debug` 已提供 Components、Layout、Compose、Theme 四个内置 DevTools 页面和扩展页协议；组合、布局与绘制统计明确是 NativeUI 插桩估算，1 秒/5 秒采样窗口会清除过期样本，不伪装成 IDE Layout Inspector 或完整 Compose profiler。
- `NativeInspectionState` 的注册生命周期已补齐失效保护：清理、注销或 host 关闭后的 registration 不得重新 attach，包括尚未挂载就被清理的 registration。Input 等敏感属性保持 `Redacted`，Popup 继续使用独立 root。
- `NativeReorderableList` 已覆盖 Pointer、触摸长按、键盘移动、drag handle、fixed/disabled、边缘自动滚动和受控/非受控顺序；拖拽中外部 key 集合变化时会取消当前会话并同步新输入，避免用旧 index 提交。
- `rememberNativeImagePainter` 与 `NativeImage` 共用平台 loader 和有界缓存，支持 fallback、显式 Loading/Success/Error 以及 rasterSize cache key；无效 rasterSize 统一按未指定处理。
- 新增独立 JVM/Desktop artifact `nativeui-desktop-window`，提供 `NativeWindow`、标题栏、窗口控制、拖拽和 best-effort resize。`resizable = false` 同时隐藏最大化/还原按钮并禁用双击最大化；snap、阴影、macOS traffic-light 菜单和 Wayland 坐标能力按窗口管理器降级。
- R7 demo、API、Dokka、AI Guide、双语 i18n、发布说明与回归测试已同步。最终三端 296-task gate、Chromium Wasm browser test 76 tasks、五模块 Dokka/Maven Local publication 341 tasks，以及仓库外独立消费者 clean 82-task gate 与最终配置 74-task offline aggregation 均通过。
- Web production runtime 已实际检查 Inspector 最深节点、DevTools 四页、Compose 统计、Theme token、Image/Painter 页面和普通组件导航；`1280x720` 与 `390x844` Canvas 均进入 interactive ready，窄屏结构化布局没有横向溢出，Console 无应用 error。内置浏览器对 Compose Canvas 截图仍超时；Linux/KDE Wayland 的 `0.4.0` 分发版已创建 `1660x993` 窗口并安装托盘，但窗口级像素截图仍受当前会话限制。
- v4 代码与本地发布候选阶段至此完成，artifact 已统一为 `0.4.0`。当前没有把 Maven Local 结果声明成 Maven Central 已发布，也没有把未执行的 Windows/macOS、Linux X11、Android 真机、Firefox 与完整跨平台像素验收写成完成。

### V4-R8 外部建议收口记录（2026-07-23）

- `NativeDataTable.onRowActivation` 提供 row/key/index、来源列、子控件消费状态和统一指针事件。普通短点击继续执行兼容 `onRowClick`；selection/expand 等子控件只执行自身动作并报告 `consumedByChild = true`；超过公开 touch slop 的拖动不产生行激活。
- `NativeDataTablePagination` 已委托 `NativePagination` 的 simple/defaultPageCount、强类型 size option、quick jumper、responsive、displayOrder、pageSlot、全部公开插槽、style/interactions，以及分页栏对齐、间距、上边距和宽度策略。本地与 remote 分页复用同一渲染路径，loading/disabled 统一禁用。
- 新增 suspend `showNativeFileDialog`，覆盖单文件、多文件、保存目标、目录、过滤器、初始/最近目录、Desktop/Android owner 和明确的 Selected/Cancelled/Error。Desktop 使用 AWT/Swing，Android 使用系统文档选择器并持久化可用 Uri 权限，Wasm 打开使用文件 input、保存使用 File System Access API；不支持能力返回明确错误或按文档降级。
- `NativeUploadCustomRequestOptions.request` 为每次 submit/retry 提供新 token。进度、commit、finish、fail、accepted/rejected cancel 和旧请求迟到回调由同一状态机保护；提交阶段仍 active 但不可取消，取消不再等同删除，重复并发取消只执行一次异步取消处理。
- Upload 保留旧 `onProgress/onFinish/onError/registerCancel` 作为兼容入口，全部委托或受同一 token registry 约束。推荐示例已切到 request handle；DataTable、Pagination、Upload demo/API、双语 i18n、AI Guide 和 Dokka 同步更新。
- 自动化专项已覆盖 DataTable 普通行与 selection 子消费、Upload 终态/重试/取消拒绝/提交阶段/并发取消。完整三端、Dokka、发布制品和独立消费者门禁以本轮最终执行记录为准；真实系统对话框与跨平台像素交互仍必须按人工验收清单留证，不能由编译结果代替。

### v0.4.0 最终发布验收（2026-07-24）

- 发布版本基于 `a5026c95` 后的归档工作树；五个模块、`NativeUiVersion`、Android `versionCode = 4` / `versionName = 0.4.0` 和 Demo 展示版本一致。发布前再次确认五个 Central 根 POM 均为 404，Gitee/GitHub 均无冲突的 `v0.4.0` 或 `0.4.0` 标签。
- 主三端门禁 274 tasks 通过，覆盖 NativeUI/demo/debug Desktop tests、NativeUI/debug Android 与 Wasm 编译、Desktop demo、Android APK 和 Web production distribution；Chromium Wasm browser tests 与 Android host tests 98 tasks 通过。
- 五模块 Maven Local、Dokka、Javadoc archive、代码/许可证/资源 archive 和 API 元数据检查全部通过。仓库外独立消费者仅使用五个 Maven Local 根坐标，clean offline 79-task 构建通过 Desktop、Android、Wasm、Web production distribution 和 Android APK；APK SHA-256 为 `3be7777e5fb5f86f829514bc3186491ba1d37a75ba09cbbf94f838ab519e1509`。
- Web production 在 Chromium `1280x720` 实际打开 DataTable 行激活与完整 Pagination、Upload、Image/Painter/preview、Customization、Inspector 和 DevTools 四页；Components、Layout、Compose、Theme 数据可见，Console 无应用 error。`390x844` 页面宽度与视口一致，移动头部和组件搜索可用。
- Linux 分发版 80-task 构建通过，app image 含五个 `0.4.0` JAR；Debian `nativeui-demo_0.4.0-1_amd64.deb` SHA-256 为 `d86fd0101f74328a6f53574b1a5dcb4b882769b0ea57f8d5fdd46ab6b2cca6df`。分发版约 2.37 秒达到 `rebuilt interactive ready`，托盘安装成功。
- Web production 的 `webDemo.js` 约 563 KiB、应用 Wasm 约 19.7 MiB、Skiko Wasm 约 8.25 MiB，属于已知包体积风险，不阻断本次功能发布。Compose Canvas 截图接口仍超时；Windows、macOS、Linux X11、Android 真机、Firefox、真实系统文件对话框以及完整深浅色/高 DPI/像素矩阵继续保持 `BLOCKED`，不得外推为全平台人工验收通过。
- 五模块已在同一 Central Portal deployment `4d0ba446-87da-4a53-827c-3bbc023aeace` 中完成验证并发布，状态为 `PUBLISHED`；五个根 POM 在 Maven Central 均返回 HTTP 200。独立消费者移除 `mavenLocal()` 后 clean 79-task 远程构建通过。Gitee `master` 与 `v0.4.0` 已推送；GitHub 镜像同步因本机缺少 HTTPS 凭据被拒绝，未改写其远端历史。

## 7. 每批完成定义

每一批必须同时满足：

1. 先对照本地 Naive UI 源码、styles、demo、API 和 tests。
2. anatomy、state、style、interactions 和 identity 有稳定契约。
3. 未使用 v4 参数时保持 v3 默认视觉和行为。
4. demo 卡、组件 API、Dokka、AI Guide 和双语 i18n 同步。
5. common 行为测试及 Desktop、Android、Wasm 相关编译/测试通过。
6. 新知识和平台偏差记录到 `docs/DEVELOPMENT_MEMORY.md`。

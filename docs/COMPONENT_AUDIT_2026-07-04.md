# NativeUI Component Audit - 2026-07-04

本文件记录本轮全组件语义回归与项目总体检查。审计基准来自
`docs/DEVELOPMENT_BASELINE.md`、`docs/DEVELOPMENT_MEMORY.md` 和本地 Naive UI
源码 `/mnt/public/project/github/naive-ui`。

## 检查方法

- 对照 Naive UI `src/<component>/src`、`styles`、`demos/*/index.demo-entry.md` 和测试目录。
- 扫描 Compose 侧 `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components` 的 102 个 `Native*.kt` 文件。
- 扫描 demo 侧 94 个菜单页面、94 个 route 分支、分组计数、文档页结构、i18n JSON 和组件测试覆盖。
- 重点检查暴露但未生效参数、兼容 no-op、弹层遮罩、滚动嵌套、路由、外链、暗色主题、主题 override 链路。

## 本轮修复

| 组件 | 问题 | 处理 |
| --- | --- | --- |
| Virtual List | `itemResizable` / `ignoreItemResize` 暴露后没有实际影响 item 高度策略 | `itemResizable=true && !ignoreItemResize` 时允许动态高度；否则按 `itemSize` 固定高度 |
| Virtual List | controller 比 Naive `scrollTo` 能力窄 | 新增 `NativeVirtualListScrollToOptions`、`NativeVirtualListScrollPosition`、`scrollTo(top)`、`scrollToKey`、`scrollTo(options)`、`animateScrollToBottom` |
| Tabs | 纵向 Card tabs 没有渲染关闭按钮，新增后不按 `autoScrollToEndOnAdd` 滚动 | 纵向分支补齐 `closable` / `closableIndices` / `onClose` 和新增后自动滚动 |
| Demo API | Virtual List / Tabs API 描述落后于真实行为 | 同步补齐 API 表说明 |

## 公共组件矩阵

| 分组 | 组件 | 本轮结论 |
| --- | --- | --- |
| 通用 | Avatar | Naive entry 覆盖；图片/lazy/AvatarGroup/Tag 协作已记录，未发现阻塞偏差 |
| 通用 | Button | Naive entry 覆盖；外链 demo 使用 `NativeDesktopLinks`，未发现阻塞偏差 |
| 通用 | Card | Naive entry 覆盖；Modal draggable header modifier 协作已接入，未发现阻塞偏差 |
| 通用 | Carousel | Naive entry 覆盖；loop/card/fade/mousewheel 偏差已记录，未发现新增阻塞偏差 |
| 通用 | Collapse | Naive entry 覆盖；display directive / trigger area 已文档化，未发现阻塞偏差 |
| 通用 | Divider | Naive entry 覆盖；token 链路完整，未发现阻塞偏差 |
| 通用 | Dropdown | Naive entry 覆盖；弹层阴影/hover 底座复用，未发现阻塞偏差 |
| 通用 | Ellipsis | Naive entry 覆盖；文本选择和 tooltip 差异已记录，未发现阻塞偏差 |
| 通用 | Gradient Text | Naive entry 覆盖；CSS gradient 字符串差异已文档化，未发现阻塞偏差 |
| 通用 | Icon | Naive entry 覆盖；图标资源由 nativeXIcons 负责，未发现阻塞偏差 |
| 通用 | PageHeader | Naive entry 覆盖；Breadcrumb 和外链工具已接入，未发现阻塞偏差 |
| 通用 | Tag | Naive entry 覆盖；Avatar round 注入已记录，未发现阻塞偏差 |
| 通用 | Typography | Naive entry 覆盖；DOM tag/as no-op 已文档化，未发现阻塞偏差 |
| 通用 | Watermark | Naive entry 覆盖；fullscreen 走同窗口 overlay host，未发现阻塞偏差 |
| 通用 | Float Button | Naive entry 覆盖；hover/阴影/暗色主题记忆已记录，未发现阻塞偏差 |
| 录入 | Auto Complete | Naive entry 覆盖；DOM menu/input props 作为 Compose 差异处理，未发现阻塞偏差 |
| 录入 | Cascader | Naive entry 覆盖；远程/多选/级联策略已实现，DOM props 差异已说明 |
| 录入 | Color Picker | Naive entry 覆盖；trigger/action/controller 语义完整，未发现阻塞偏差 |
| 录入 | Checkbox | Naive entry 覆盖；Form 协作和自定义 checked 值存在，未发现阻塞偏差 |
| 录入 | Date Picker | Naive entry 覆盖；input-readonly 与 hover token 纠偏已记录，未发现阻塞偏差 |
| 录入 | Dynamic Input | Naive entry 覆盖；deprecated onInput 兼容已文档化，未发现阻塞偏差 |
| 录入 | Dynamic Tags | Naive entry 覆盖；controller 和兼容 onChange 已文档化，未发现阻塞偏差 |
| 录入 | Form | Naive entry 覆盖；labelWidth、rulePath、FormItemGi 等行为已有测试/记忆 |
| 录入 | Input | Naive entry 覆盖；TextField/TextArea/PairInput 由同一输入底座支撑，未发现阻塞偏差 |
| 录入 | Input Number | Naive entry 覆盖；DOM inputProps 不搬运，未发现阻塞偏差 |
| 录入 | Input OTP | Naive entry 覆盖；controller 和 update source 已实现，未发现阻塞偏差 |
| 录入 | Mention | Naive entry 覆盖；prefix 长度和 DOM to 差异已说明，未发现阻塞偏差 |
| 录入 | Radio | Naive entry 覆盖；button group 深色边框记忆已记录，未发现阻塞偏差 |
| 录入 | Rate | Naive entry 覆盖；readonly 语义对齐，未发现阻塞偏差 |
| 录入 | Select | Naive entry 覆盖；typed value 和 virtualScroll 差异已记录，已有 typed value 测试 |
| 录入 | Slider | Naive entry 覆盖；Form size 协作已记录，未发现阻塞偏差 |
| 录入 | Switch | Naive entry 覆盖；loading 禁交互语义对齐，未发现阻塞偏差 |
| 录入 | Time Picker | Naive entry 覆盖；hover 色和列对齐已纠偏，未发现阻塞偏差 |
| 录入 | Transfer | Naive entry 覆盖；Form 协作和 deprecated onChange 已文档化，未发现阻塞偏差 |
| 录入 | Tree Select | Naive entry 覆盖；allowCheckingNotLoaded 等树选择语义已接入，未发现阻塞偏差 |
| 录入 | Upload | Naive entry 覆盖；本地文件打开使用 Desktop.open，非外链问题；未发现阻塞偏差 |
| 展示 | Calendar | Naive entry 覆盖；已有测试，未发现阻塞偏差 |
| 展示 | Countdown | Naive entry 覆盖；duration 响应式 Compose 差异已文档化，未发现阻塞偏差 |
| 展示 | Code | Naive entry 覆盖；highlighter/hljs 兼容已说明，已有测试入口 |
| 展示 | Data Table | Naive entry 覆盖；`virtualScrollX` / `virtualScrollHeader` 是已文档化兼容参数，已有测试 |
| 展示 | Descriptions | Naive entry 覆盖；DOM class/style 差异已说明，未发现阻塞偏差 |
| 展示 | Empty | Naive entry 覆盖；未发现阻塞偏差 |
| 展示 | Image | Naive entry 覆盖；预览/本地文件打开/toolbar i18n 已记录，旧 helper 有代码片段 |
| 展示 | List | Naive entry 覆盖；未发现阻塞偏差 |
| 展示 | Log | Naive entry 覆盖；高亮器和 DOM 差异已说明，未发现阻塞偏差 |
| 展示 | Number Animation | Naive entry 覆盖；controller 已实现，未发现阻塞偏差 |
| 展示 | QR Code | Naive entry 覆盖；已有测试，DOM canvas/svg 差异已说明 |
| 展示 | Statistic | Naive entry 覆盖；Any? 数字兼容已文档化，未发现阻塞偏差 |
| 展示 | Table | Naive entry 覆盖；已有测试，未发现阻塞偏差 |
| 展示 | Thing | Naive entry 覆盖；DOM class/style 差异已说明，未发现阻塞偏差 |
| 展示 | Time | Naive entry 覆盖；`text` DOM no-op 已文档化，未发现阻塞偏差 |
| 展示 | Timeline | Naive entry 覆盖；DOM class/style 差异已说明，未发现阻塞偏差 |
| 展示 | Tree | Naive entry 覆盖；allowCheckingNotLoaded / async branch 语义存在，未发现阻塞偏差 |
| 展示 | Infinite Scroll | Naive entry 覆盖；滚轮传递边界已测试，未发现阻塞偏差 |
| 展示 | Highlight | Naive entry 覆盖；空格高亮背景已纠偏，已有测试 |
| 展示 | Heatmap | Naive entry 覆盖；性能和数据补洞已测试/记录，未发现阻塞偏差 |
| 导航 | Affix | Naive entry 覆盖；DOM listen-to 差异已文档化，未发现阻塞偏差 |
| 导航 | Anchor | Naive entry 覆盖；active/targeted 分离已有测试，未发现阻塞偏差 |
| 导航 | Back Top | Naive entry 覆盖；阴影/动画/页面级接入已记录，未发现阻塞偏差 |
| 导航 | Breadcrumb | Naive entry 覆盖；Compose Router 与外链工具已接入，未发现阻塞偏差 |
| 导航 | Loading Bar | Naive entry 覆盖；Provider/discrete API 已测试，未发现阻塞偏差 |
| 导航 | Menu | Naive entry 覆盖；collapsed/inverted/accordion 已接入，未发现阻塞偏差 |
| 导航 | Pagination | Naive entry 覆盖；已有测试，未发现阻塞偏差 |
| 导航 | Steps | Naive entry 覆盖；状态推导和 icon switch 已测试，未发现阻塞偏差 |
| 导航 | Tabs | Naive entry 覆盖；本轮补齐纵向 Card close/add scroll |
| 反馈 | Alert | Naive entry 覆盖；onAfterLeave/close 阻止语义已接入，未发现阻塞偏差 |
| 反馈 | Badge | Naive entry 覆盖；slot machine/processing/Avatar 协作已记录，未发现阻塞偏差 |
| 反馈 | Dialog | Naive entry 覆盖；compat confirm/cancel API 已文档化，未发现阻塞偏差 |
| 反馈 | Drawer | Naive entry 覆盖；mask hidden 不拦截和 resize 已测试 |
| 反馈 | Marquee | Naive entry 覆盖；CSS animation event 差异已说明，未发现阻塞偏差 |
| 反馈 | Message | Naive entry 覆盖；Provider/discrete API 与 closable 默认已文档化 |
| 反馈 | Modal | Naive entry 覆盖；无遮罩不拦截、阴影时机和 transform origin 已测试/记录 |
| 反馈 | Notification | Naive entry 覆盖；Provider/discrete API 与 placement 已文档化 |
| 反馈 | Popconfirm | Naive entry 覆盖；异步 false 阻止关闭已有测试 |
| 反馈 | Popover | Naive entry 覆盖；三层阴影和 DOM 差异已文档化 |
| 反馈 | Popselect | Naive entry 覆盖；Popover + select menu 组合语义已记录 |
| 反馈 | Progress | Naive entry 覆盖；railStyle DOM 差异已说明，未发现阻塞偏差 |
| 反馈 | Result | Naive entry 覆盖；状态图标资源和 DOM 差异已说明 |
| 反馈 | Skeleton | Naive entry 覆盖；尺寸/圆角/重复语义已记录 |
| 反馈 | Spin | Naive entry 覆盖；deprecated spinning 已文档化，已有测试入口 |
| 反馈 | Tooltip | Naive entry 覆盖；trigger/placement/arrow 语义已接入，未发现阻塞偏差 |
| 布局 | Flex | Naive entry 覆盖；DOM wrap/item class 差异已说明，未发现阻塞偏差 |
| 布局 | Layout | Naive entry 覆盖；scrollbarProps/hasSider 差异已说明，未发现阻塞偏差 |
| 布局 | Grid | Naive entry 覆盖；legacy-grid 按项目取舍不接入，未发现阻塞偏差 |
| 布局 | Space | Naive entry 覆盖；DOM wrap-item 差异已说明，未发现阻塞偏差 |
| 布局 | Split | Naive entry 覆盖；拖拽事件返回值差异已说明，未发现阻塞偏差 |
| 工具 | Collapse Transition | Naive entry 覆盖；deprecated collapsed 兼容已说明，未发现阻塞偏差 |
| 工具 | Discrete API | Naive entry 覆盖；config 手动同步差异已说明，未发现阻塞偏差 |
| 工具 | Scrollbar | Naive entry 覆盖；LazyScrollbar 估算和文档滚动条策略已记录 |
| 工具 | Virtual List | Naive entry 覆盖；本轮补齐动态尺寸和 controller 能力 |
| 配置 | Config Provider | Naive entry 覆盖；hljs/katex/DOM/styleMount/namespace/rtl 等 Web 能力按 Compose 差异处理 |
| 配置 | Element | Naive entry 覆盖；tag 仅保留语义，不创建 DOM 节点 |
| 配置 | Global Style | Naive entry 覆盖；Compose 用主题背景和 Provider 表达全局样式 |

## 项目级检查结果

- 菜单与路由：94 个 sidebar item、94 个 route branch、无重复、无 `available = false`、分组计数全部匹配。
- Naive entry 覆盖：97 个 Naive demo entry 中，未独立接入项仅为已记录的 `equation`、`config-consumer`、`legacy-grid`、`legacy-transfer`。
- 主题 override：58 个 `NativeComponentThemeOverrides` 字段在 merge 与 `NativeSemanticTokens.applyOverrides` 中均有链路。
- i18n：demo/nativeui 的 zh-CN 与 en-US JSON 可解析；新增默认组件文案仍应优先进入 nativeui 语言包。
- 测试覆盖：当前组件测试覆盖集中在 Anchor、Calendar、DataTable、Drawer、Form、Heatmap、Highlight、InfiniteScroll、LoadingBar、Modal、Pagination、Popconfirm、QRCode、Select、Steps、Table 等高风险组件；早期展示/基础组件仍以编译和人工审计为主。

## 已知偏差与后续优先级

- DataTable 横向虚拟滚动仍是兼容参数，不裁剪列；已文档化，若后续数据列规模很大，应作为 DataTable 专项补齐。
- Config Provider 的 `hljs`、`katex`、`breakpoints`、`namespace`、`rtl`、`styleMountTarget`、`inlineThemeDisabled` 等 Web/DOM 能力不做同名假实现；保持 Compose config/token/locale 替代。
- Virtual List 的 `scrollTo(left, top)` 中 `left` 只保留 Naive 调用形态；Compose 当前组件是纵向 LazyColumn。
- 大量早期组件没有单测，建议后续优先为 Button/Input/Select popup/Menu/Tabs/Scrollbar/Tooltip/Popover 增加行为测试或截图回归。

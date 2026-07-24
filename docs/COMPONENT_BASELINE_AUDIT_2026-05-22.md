# Component Baseline Audit - 2026-05-22

## 审计范围

- 本次审计按 `docs/DEVELOPMENT_BASELINE.md` 与 `docs/DEVELOPMENT_MEMORY.md` 执行。
- Naive UI 对照来源：`D:\project\mine\naive-ui-ref`，本地版本为 `naive-ui@2.44.1`。
- 项目对照范围：
  - `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/`
  - `demo/src/desktopMain/kotlin/xyz/labmem/nativeui/demo/`
  - `demo/src/desktopMain/resources/demo/i18n/`
- 本次只做复查和记录，不修改组件样式、动画或交互实现。
- 旧文件 `docs/COMPONENT_BASELINE_AUDIT_2026-05-21.md` 已删除，本文件为 2026-05-22 新审计记录。

## 总体结论

当前已有组件的基础样式和动画大体可用，但仍存在三类问题：

1. 底座能力和 Naive UI 行为不完全一致，尤其是弹层、Tooltip、Ellipsis、Slider tooltip。
2. 部分组件存在 Compose 侧实现偏差，可能影响交互正确性或极端场景表现。
3. demo 文档仍有不少页面混入 debug / Compose 增强示例，或文案沿用 Vue/Naive UI 语境，需要继续统一。

建议优先处理“功能正确性和底座一致性”问题；涉及已验收视觉观感的字重、阴影、尺寸等项目，先由用户确认后再改。

## P0 / P1 建议优先确认

### 1. Tooltip / Popover 底座能力不足

相关文件：

- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeTooltip.kt`
- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativePopupLayer.kt`
- Naive 对照：`src/popover/src/Popover.tsx`
- Naive 对照：`src/popover/src/styles/index.cssr.ts`

发现：

- `NativeTooltipTrigger` 当前只有 `Hover / Click / Manual`，Naive Popover / Tooltip 支持 `hover / click / focus / manual`。
- Naive Popover 默认有 `delay=100`、`duration=100`、`keepAliveOnHover=true`、`flip`、`animated`、`displayDirective` 等能力；Compose 当前 Tooltip 没有这些行为。
- Click 触发当前使用 `PointerEventType.Press` 切换，和 Naive click release 后触发的语义可能不同。
- Tooltip panel 颜色硬编码为 `Color(0xFF1F2225)`，文字硬编码白色，没有完整接入 Popover / Tooltip token。
- Tooltip 箭头是手绘三角形，Naive 是旋转 45 度的方形箭头，并依赖 CSS 变量控制 arrow offset、shadow 和边距。
- 当前 Tooltip 调用 `NativePopupTransitionHost(visible = true)`，实际没有按 show 状态执行 Naive 的 scale/fade 进出场动画。
- Naive popover transition 为 opacity + scale `.85 -> 1`，时长约 `.15s`；当前弹层底座默认 hiddenScale 为 `0.9f`，Tooltip 又未真正使用 visible 过渡。

建议：

- 先补公共 Popup / Popover 底座，再让 Tooltip、Dropdown、Select、Cascader、TreeSelect、Mention、DatePicker、TimePicker、ColorPicker 等复用。
- 是否修改视觉动画需确认：如果严格追 Naive，应同步调整 Tooltip panel token、arrow 形状和 scale/fade 动画。

### 2. Popup 翻转后实际 placement 没有回传

相关文件：

- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativePopupLayer.kt`
- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeTooltip.kt`

发现：

- `NativeFollowerPositionProvider` 在空间不足时会独立翻转 x/y 坐标。
- 当前 position provider 只返回 `IntOffset`，不返回最终实际 placement。
- Tooltip arrow 和 transform-origin 仍按请求 placement 绘制；如果原始 placement 为 `Top`，但实际被翻到底部，箭头可能仍朝错误方向。
- 该问题不只影响 Tooltip，也影响所有依赖 popup follower 的组件。

建议：

- 增加可观测的最终 placement 或 placement resolver，让面板、箭头和动画 transform-origin 使用实际方向。
- 这是弹层底座问题，建议优先于单个业务组件修复。

### 3. Ellipsis 多行省略是组件问题，不只是 demo 问题

相关文件：

- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeEllipsis.kt`
- Naive 对照：`src/ellipsis/src/Ellipsis.tsx`
- Naive 对照：`src/ellipsis/src/PerformantEllipsis.tsx`

发现：

- 当前 `lineClamp != null` 时使用 `TextOverflow.Clip`，再通过 `onTextLayout` 手动计算 `collapsedText` 并追加 `...`。
- 这种方式容易出现最后一行宽度估算不准、追加省略号后仍被裁切、不同字体/字号下省略号不稳定的问题。
- Naive 使用 CSS line-clamp / text-overflow，让浏览器布局引擎负责最终省略。
- `NativePerformantEllipsis` 当前只是复用 `NativeEllipsis`，不是 Naive 的延迟挂载优化版本，这个差异已记录在开发记忆中。

建议：

- `lineClamp` 主路径优先改用 Compose `TextOverflow.Ellipsis`，展开状态仅切换 `maxLines`。
- `expandTrigger=Click` 要保留手型鼠标和 tooltip 禁用逻辑。
- `NativePerformantEllipsis` 差异需要继续在 API 文档中明确。

## 需要用户确认的样式 / 动画项

以下项目可能影响已验收视觉，需要确认后再改。

### 4. Button 默认字重偏重

相关文件：

- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeButton.kt`
- Naive 对照：`src/_styles/common/_common.ts`
- Naive 对照：`src/button/src/styles/index.cssr.ts`

发现：

- Naive 公共 token：`fontWeight = 400`，`fontWeightStrong = 500`。
- Compose 当前默认按钮文字为 `FontWeight.Medium`，strong 为 `FontWeight.SemiBold`。
- 视觉上会比 Naive 更重，尤其是默认按钮和 strong 按钮。

建议：

- 如果严格追 Naive：默认改为 `FontWeight.Normal`，strong 改为 `FontWeight.Medium`。
- 如果当前按钮视觉已经确认满意：保留现状，并在审计中标记为“有意偏差”。

### 5. Card 标题字重和 hover shadow 可能偏重

相关文件：

- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeCard.kt`
- Naive 对照：`src/card/styles/light.ts`
- Naive 对照：`src/card/src/styles/index.cssr.ts`

发现：

- Naive Card title 使用 `titleFontWeight = fontWeightStrong`，即 500。
- Compose Card title 当前使用 `FontWeight.SemiBold`。
- Naive hover shadow 使用 CSS `box-shadow: var(--n-box-shadow)` 并有 `.3s` transition；Compose 当前用 elevation + ambient/spot color 近似，阴影不可能完全等价。

建议：

- 字重建议确认是否改为 Medium。
- hover shadow 如果当前视觉已验收，可保留；如果追更高还原，需要改为自绘多层阴影或主题 token 化 shadow。

### 6. Slider tooltip、placement 和 size 扩展

相关文件：

- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeSlider.kt`
- Naive 对照：`src/slider/src/Slider.tsx`
- Naive 对照：`src/slider/styles/_common.ts`
- Naive 对照：`src/slider/src/styles/index.cssr.ts`

发现：

- Naive Slider 没有 `size` prop；Compose `NativeSlider` 目前有 `size: NativeSize?`，并派生 Tiny / Small / Medium / Large 的 rail 和 thumb 尺寸。
- Naive Slider common token 中 rail 高度 4px、handle 18px、dot 8px 是固定值；Compose 会随 size 变化。
- Naive Slider tooltip placement 支持 12 个方位；Compose 当前 `NativeSliderTooltipPlacement` 只有 `Top / Right / Bottom / Left`。
- Compose Slider tooltip 是本地 Box，不复用 Popover / Tooltip 底座，因此动画、阴影、箭头、placement 细节都和 Naive 有差距。
- `NativeSliderRail` 在 `fractions.size > 2` 时只画背景不画 fill；Naive 官方 value 只有 number 或 `[number, number]`，多 handle 属于扩展或 debug 场景。

建议：

- 确认是否保留 Slider `size` 扩展。
- tooltip placement 和动画建议等 Popup / Tooltip 底座修完后统一迁移。

### 7. Skeleton 文本高度和 repeat 间距差异

相关文件：

- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeSkeleton.kt`
- Naive 对照：`src/skeleton/src/Skeleton.tsx`
- Naive 对照：`src/skeleton/src/styles/index.cssr.ts`

发现：

- Naive Skeleton 默认 CSS 高度为 `1em`；`text=true` 时是 inline-block 并设置 vertical-align。
- Compose 当前 `text` 默认高度是固定 `16.dp`。
- Naive repeat 是重复节点并插入换行；Compose 当前 repeat 会额外加入 6.dp 或 8.dp 间距。

建议：

- 如果严格追 Naive：文本高度应改为字体相关，repeat 间距也要按 Naive 视觉重新校准。
- 如果当前 Skeleton 视觉已验收，可保留为 Compose 桌面端有意偏差。

## 实现 / API 偏差

### 8. Select virtual scroll 有 Compose 侧额外限制

相关文件：

- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeSelect.kt`
- Naive 对照：`src/select/src/Select.tsx`
- Naive 对照：`src/select/demos/zhCN/index.demo-entry.md`

发现：

- Naive 文档说明：`consistent-menu-width=false` 会使 `virtual-scroll` 失效。
- Compose 当前除了 `consistentMenuWidth` 外，还在 `renderLabel != null` 或 `renderOption != null` 时禁用 virtual scroll。
- 这个限制可以理解，因为自定义 Composable 行高不可稳定预测，但它与 Naive API 行为不完全一致。

建议：

- 短期：在 API 文档中明确这是 Compose 限制。
- 中期：增加可配置 item height 或可测量虚拟列表策略，让自定义渲染也能恢复 virtual scroll。

### 9. Empty API / theme 还不完整

相关文件：

- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeEmpty.kt`
- Naive 对照：`src/empty/src/Empty.tsx`
- Naive 对照：`src/empty/styles/light.ts`

发现：

- Naive Empty 支持 `description`、`renderIcon`、`default / extra / icon` slots，并可从 ConfigProvider 读取 `Empty.renderIcon`。
- Compose 当前主要是 `text`、`icon`、`extra`、`showIcon`、`showDescription`。
- Naive 有 `extraTextColor` token；Compose 当前 extra 内容由调用方自行渲染，没有统一套 extra text color。

建议：

- 若追完整 API，应补 ConfigProvider Empty defaults，至少包含 description 和 renderIcon 等价能力。
- extra 区域是否包一层默认文本色，需要确认是否影响现有 demo 视觉。

### 10. Input / TextField focus ring 是近似实现

相关文件：

- `nativeui/src/desktopMain/kotlin/xyz/labmem/nativeui/components/NativeTextField.kt`
- Naive 对照：`src/input/src/styles/index.cssr.ts`

发现：

- Naive Input focus 使用 border + `box-shadow-focus`。
- Compose 当前通过绘制 `activeBorderColor.copy(alpha = 0.2f)` 近似 focus ring。
- 视觉可能接近，但不是 CSS box-shadow 等价。

建议：

- 当前样式如已验收可不动。
- 如果后续统一 shadow token，可把 input focus ring 一并 token 化。

## Demo / 文档对齐问题

### 11. 官方示例区和增强 / debug 示例混杂

相关文件示例：

- `demo/src/desktopMain/kotlin/xyz/labmem/nativeui/demo/FlexDocPage.kt`
- `demo/src/desktopMain/kotlin/xyz/labmem/nativeui/demo/SpaceDocPage.kt`
- `demo/src/desktopMain/kotlin/xyz/labmem/nativeui/demo/GridDocPage.kt`
- `demo/src/desktopMain/kotlin/xyz/labmem/nativeui/demo/LayoutDocPage.kt`
- `demo/src/desktopMain/kotlin/xyz/labmem/nativeui/demo/SplitDocPage.kt`
- `demo/src/desktopMain/kotlin/xyz/labmem/nativeui/demo/SpinDocPage.kt`
- `demo/src/desktopMain/kotlin/xyz/labmem/nativeui/demo/MenuDocPage.kt`

发现：

- `Flex`、`Space` 中有 `Grid Debug`、`Rtl Debug`、增强示例。
- `Grid` 中有 `Grid Basic Debug（扩展调试）`。
- `Layout` 中官方示例后混入多项 `增强` / `P1` 示例。
- `Split` 中单独有 `Compose 增强` 区，但仍需要确认是否符合文档统一结构。
- `Spin` 中有 `阻塞性方法 Debug`。
- `Menu` 构造了 `Debug` / `Show debug`，虽然最终有 filter，但源代码仍需要确认文档输出是否完全排除。

建议：

- 官方示例区严格按 Naive `index.demo-entry.md` 顺序。
- Debug 示例不进入正式文档。
- Compose 增强可以保留，但必须放在独立 section，并明确不是 Naive 官方示例。

### 12. Demo 文案仍有 Vue / Naive UI 语境

相关范围：

- `demo/src/desktopMain/kotlin/xyz/labmem/nativeui/demo/`
- `demo/src/desktopMain/resources/demo/i18n/zh-CN.json`
- `demo/src/desktopMain/resources/demo/i18n/en-US.json`

发现：

- 部分说明仍使用 `slot`、`render`、`Naive UI` 等 Vue 文档语境。
- 用户已明确要求 Compose 文案应使用 Compose API 说法，例如 `tooltipContent`，而不是 `tooltip slot`。

建议：

- 建立文案替换规则：
  - Vue slot -> `@Composable slot` 或具体参数名，例如 `tooltipContent`。
  - render prop -> `@Composable` 参数或具体 `renderLabel` / `renderOption` 名称。
  - Naive UI 专属能力 -> 若是对照说明可保留，否则示例说明中尽量转换为 Compose 表达。
- 每次修组件页时同步修 zh-CN / en-US i18n。

### 13. Demo 审计脚本需要识别 helper card

发现：

- 部分页面不是直接写多个 `DocDemoCardSpec(...)`，而是通过 helper 包装，例如 `selectCard`、`datePickerCard`、`inputNumberCard`、`dropdownCard`。
- 简单扫描 `DocDemoCardSpec` 数量会误判“页面只有一个示例”。

建议：

- 后续做自动审计时，需要识别常见 helper card 调用。
  - 仍应人工对照 Naive 官方 demo 顺序，不能只靠数量。

## 已复查的官方 demo 数量基准

以下为本次从 Naive `src/<component>/demos/zhCN/index.demo-entry.md` 读取到的非 debug 官方示例数量，后续 demo 对齐可按此检查：

| 组件 | 官方示例数量 | 说明 |
| --- | ---: | --- |
| button | 18 | 不含 rtl-debug / debug |
| card | 13 | 不含 rtl-debug / embedded-debug |
| skeleton | 3 | basic / box / size |
| dropdown | 12 | 不含 group-debug / scrollable-debug |
| icon | 4 | basic / custom-icon / depth / icon-wrapper |
| empty | 3 | basic / icon / size |
| ellipsis | 5 | basic / line-clamp / expand-trigger / custom-tooltip / performant-ellipsis |
| tooltip | 6 | basic / trigger / event / placement / body-style / arrow |
| tag | 10 | 不含 rtl-debug |
| auto-complete | 9 | 需保持官方顺序 |
| cascader | 12 | 不含 default-value-debug |
| checkbox | 9 | 不含 rtl-debug |
| color-picker | 10 | 不含 close-debug |
| date-picker | 25 | 不含 panel-debug / form-debug |
| dynamic-input | 6 | 不含 rtl-debug / create-debug |
| dynamic-tags | 7 | 需保持官方顺序 |
| form | 15 | 需保持官方顺序 |
| input | 19 | 不含 rtl-debug / prefix-debug / modal-debug / textarea-resize-debug |
| input-number | 17 | 不含 debug / rtl-debug / theme-debug / precision-debug |
| input-otp | 8 | 不含 rtl-debug |
| mention | 9 | 需保持官方顺序 |
| radio | 4 | 不含 focus / rtl / uncontrolled / tooltip debug |
| rate | 7 | 需保持官方顺序 |
| select | 25 | 不含 10 个 debug 示例 |
| slider | 12 | 不含 multiple-debug / keyboard-debug |
| switch | 9 | 需保持官方顺序 |
| time-picker | 12 | 不含 timezone-debug |
| transfer | 5 | 不含 async-options-debug / value-debug |
| tree-select | 11 | 不含 5 个 debug 示例 |
| upload | 13 | 不含 debug / rtl-debug |
| image | 13 | 不含 full-debug / component-preview-group-debug |
| tree | 17 | 不含 6 个 debug 示例 |
| tabs | 14 | 不含 9 个 debug 示例 |
| menu | 13 | 不含 debug / show-debug |
| message | 11 | 不含 rtl-debug |
| notification | 8 | 不含 error-debug / rtl-debug |
| dialog | 6 | 不含 focus-debug / rtl-debug |
| spin | 5 | 不含 blocking-debug |
| flex | 6 | 不含 grid-debug / rtl-debug |
| grid | 7 | 不含 grid-basic-debug |
| layout | 11 | 不含 keep-alive-debug |
| space | 7 | 不含 grid-debug / rtl-debug |
| split | 7 | 官方无 debug |
| config-provider | 8 | 需保持官方顺序 |
| element | 1 | basic |
| global-style | 0 | 无常规 demo-entry 示例 |
| collapse-transition | 1 | 不含 rtl-debug |
| discrete | 1 | basic |
| scrollbar | 6 | 不含 rtl-debug |
| virtual-list | 4 | 需保持官方顺序 |

## 建议修复顺序

1. 先修 `NativeEllipsis`：这是明确的功能正确性问题，且用户已反馈最大行数省略显示异常。
2. 再修 Popup / Tooltip 底座：补 delay、duration、keepAliveOnHover、focus trigger、实际 placement、箭头和过渡，避免每个弹层组件重复修。
3. 清理 demo 官方区：把 debug 和 Compose 增强从官方示例区分离，并修正文案为 Compose 语境。
4. 处理 Select virtual scroll 文档限制，短期先写清楚，后续再优化实现。
5. 等用户确认后再处理 Button / Card / Skeleton / Slider 等已验收视觉项。

## 验证记录

- 2026-05-22 第一批按建议顺序开始修复：
  - `NativeEllipsis` 多行省略改用 Compose `TextOverflow.Ellipsis`，展开只切换 `maxLines`，点击展开保留手型鼠标。
  - `NativePopupLayer` 增加实际 placement 回调和 `hiddenScale` 参数。
  - `NativeTooltip` 补 Focus trigger、hover delay/duration、keepAliveOnHover、click release 触发、实际 placement 驱动箭头方向和 `.85 -> 1` scale/fade 过渡。
  - Tooltip demo 仍保持 Naive 官方 6 个非 debug 示例，不额外增加 Focus 示例；API 表补齐 Focus、delayMillis、durationMillis、keepAliveOnHover。
- 已完成验证：
  - `./gradlew.bat :nativeui:compileKotlinDesktop --console plain`
  - `./gradlew.bat :demo:compileKotlinDesktop --console plain`
  - `./gradlew.bat :demo:desktopTest --console plain`

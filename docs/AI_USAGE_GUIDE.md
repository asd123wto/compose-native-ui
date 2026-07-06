# NativeUI AI Usage Guide

This guide is for AI agents working inside downstream Compose Desktop apps that
only depend on the published NativeUI artifacts. It is intentionally
self-contained: do not assume the downstream project has this repository, demo
source, or generated Dokka available.

Current component version: `v0.2.0`

## Dependency

Use the root Kotlin Multiplatform artifacts. Gradle metadata resolves the
desktop variants automatically.

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("xyz.labmem.compose:nativeui:0.2.0")
    implementation("xyz.labmem.compose:nativexicons:0.2.0") // optional icon resources
    implementation("xyz.labmem.compose:nativetwemoji:0.2.0") // optional emoji/result resources
}
```

Do not depend on `nativeui-desktop`, `nativexicons-desktop`, or
`nativetwemoji-desktop` directly unless you are debugging Gradle metadata.

Minimum verified dependency baseline:

| Item | Minimum verified version |
| --- | --- |
| Kotlin | `2.2.20` |
| Compose Multiplatform | `1.11.0` |
| JVM / JDK toolchain | `21` |
| Gradle Wrapper | `9.4.1` |

Older Kotlin compilers may fail because the artifacts contain Kotlin metadata.

## Imports

```kotlin
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.*
import xyz.labmem.compose.nativeui.theme.*
```

Optional icon and emoji modules:

```kotlin
import xyz.labmem.compose.nativexicons.*
import xyz.labmem.compose.nativetwemoji.*
```

## Required Root Setup

Wrap NativeUI content with `NativeTheme` or `NativeConfigProvider`.

```kotlin
NativeTheme {
    AppContent()
}
```

Use `NativeConfigProvider` when changing locale, defaults, or theme overrides.

```kotlin
NativeConfigProvider(
    config = NativeConfig(
        locale = NativeLocale.enUS(),
        componentDefaults = NativeComponentDefaults(
            button = NativeButtonDefaults(size = NativeSize.Medium),
            input = NativeInputDefaults(clearable = true),
        ),
        themeOverrides = NativeThemeOverrides(
            paletteOverrides = NativePaletteOverrides(primary = Color(0xFF18A058)),
        ),
    ),
) {
    AppContent()
}
```

Public theme/config API:

- `NativeTheme(darkTheme, config) { ... }`
- `NativeConfigProvider(config) { ... }`
- `NativeConfig(palette, metrics, motion, themeOverrides, componentDefaults, locale, codeHighlighter)`
- `NativeLocale.zhCN()`, `NativeLocale.enUS()`, `NativeLocale.forLocaleTag(tag)`, `NativeLocale.fromJson(tag, json)`
- `NativeThemeOverrides(paletteOverrides, metricsOverrides, motionOverrides, componentThemeOverrides)`
- `NativePaletteOverrides`, `NativeMetricsOverrides`, `NativeMotionOverrides`
- `NativeComponentThemeOverrides(button, input, select, tag, dropdown, menu, switch, slider, checkbox, radio, rate, tabs, message, notification, dialog, modal, drawer, popover, popconfirm, split, tree, transfer, upload, scrollbar, card, skeleton, carousel, gradientText, highlight, pageHeader, watermark, backTop, floatButton, breadcrumb, anchor, avatar, divider, thing, descriptions, statistic, timeline, steps, loadingBar, code, log, qrCode, calendar, pagination, table, dataTable, collapse, list, badge, result, progress, alert, typography, heatmap)`
- `NativeComponentDefaults(button, input, select, tag, tabs, dialog, message, notification, menu, transfer, dropdown, form, checkbox, radio, switch, slider, dynamicInput, dynamicTags, inputOtp, colorPicker, rate, card, skeleton, avatar)`

## Core Rules For AI Agents

- Use Kotlin/Compose state. Controlled parameters are named `value`, `show`,
  `page`, `checked`, `expandedKeys`, etc. Update callbacks are usually named
  `onValueChange`, `onUpdateValue`, `onUpdateShow`, or `onUpdateXxx`.
- Vue slots map to `@Composable` lambdas such as `header`, `footer`, `icon`,
  `action`, `content`, `renderLabel`, and `renderOption`.
- Vue instance methods map to `rememberNative...Controller()` or host state.
- Browser DOM props do not exist in Compose Desktop. Do not invent `class`,
  `style`, `href`, `target`, CSS selectors, teleport targets, or HTML tag
  behavior. Use `Modifier`, explicit state, slots, and desktop utilities.
- External links must use `NativeDesktopLinks.openExternalLink(url)`.
- Prefer typed enums and data classes over string literals.
- `NativeSize` values: `Tiny`, `Small`, `Medium`, `Large`.
- `NativeStatus` values: `Default`, `Success`, `Warning`, `Error`.
- `NativeCardSize` values: `Small`, `Medium`, `Large`, `Huge`.
- Library version is available at `NativeUiVersion.DISPLAY_VERSION`.

## Adaptive Layout

NativeUI responsive behavior is based on Compose container constraints.

- `NativeBreakpoint.Compact`: width `< 640.dp`
- `NativeBreakpoint.Medium`: `640.dp <= width < 1024.dp`
- `NativeBreakpoint.Expanded`: `1024.dp <= width < 1280.dp`
- `NativeBreakpoint.Wide`: width `>= 1280.dp`

Use:

```kotlin
val adaptive = LocalNativeAdaptiveInfo.current
if (adaptive.isCompact) { /* compact layout */ }
```

Public adaptive API:

- `NativeBreakpoint`
- `NativeResponsiveMode.Auto`
- `NativeResponsiveMode.Off`
- `NativeAdaptiveInfo(width, breakpoint)`
- `LocalNativeAdaptiveInfo`
- `nativeBreakpointForWidth(width)`

Components with a `responsive` parameter keep explicit user parameters first.
Set `responsive = NativeResponsiveMode.Off` to disable automatic compact
behavior.

## State And Controller Patterns

Use controlled state for business data:

```kotlin
var value by remember { mutableStateOf("") }
NativeTextField(value = value, onValueChange = { value = it })
```

Use controllers only for method-like behavior such as focus, open/close, scroll,
or imperative overlay APIs:

```kotlin
val controller = rememberNativeInputController()
NativeTextField(value = value, onValueChange = { value = it }, controller = controller)
NativeButton(text = "Focus", onClick = { controller.focus() })
```

Common controller factories:

- Input-like: `rememberNativeInputController`, `rememberNativeInputOtpController`,
  `NativeInputNumber` uses `NativeInputController`, `rememberNativeMentionController`,
  `rememberNativeAutoCompleteController`, `rememberNativeSelectController`,
  `rememberNativeTreeSelectController`, `rememberNativeCascaderController`,
  `rememberNativeDatePickerController`, `rememberNativeTimePickerController`,
  `rememberNativeColorPickerController`.
- Navigation/scroll: `rememberNativeAnchorController`, `rememberNativeAnchorState`,
  `rememberNativeMenuController`, `rememberNativeScrollbarState`,
  `rememberNativeVirtualListState`, `rememberNativeLayoutState`,
  `rememberNativeLayoutScrollController`.
- Feedback/overlay: `rememberNativePopoverController`,
  `rememberNativeDropdownController`, `rememberNativeModalState`,
  `rememberNativeNotificationHostState`,
  `rememberNativeLoadingBarState`, `rememberNativeDiscreteApi`.
- Data/media: `rememberNativeDataTableController`, `rememberNativeImageController`,
  `rememberNativeUploadController`, `rememberNativeLogController`,
  `rememberNativeCarouselController`, `rememberNativeCountdownController`,
  `rememberNativeNumberAnimationController`.

## Essential Examples

### Button And External Link

```kotlin
NativeButton(
    text = "Open website",
    type = NativeButtonType.Primary,
    onClick = {
        NativeDesktopLinks.openExternalLink("https://example.com")
    },
)
```

### Select

```kotlin
var selected by remember { mutableStateOf<String?>(null) }

NativeSelect(
    value = selected,
    onValueChange = { selected = it },
    clearable = true,
    filterable = true,
    options = listOf(
        NativeSelectOption(label = "Alpha", value = "alpha"),
        NativeSelectOption(label = "Beta", value = "beta"),
    ),
)
```

For non-String values, use `NativeTypedSelect<T : Any>` with
`NativeTypedSelectOption<T>`.

### Form

```kotlin
val model = mapOf("name" to name, "age" to age)
val rules = mapOf(
    "name" to listOf(NativeFormRule(required = true, message = "Name is required")),
)
val form = rememberNativeFormController()
val scope = rememberCoroutineScope()

NativeForm(model = model, rules = rules, controller = form) {
    NativeFormItem(label = "Name", path = "name", value = name) {
        NativeTextField(value = name, onValueChange = { name = it })
    }
    NativeButton(text = "Validate", onClick = { scope.launch { form.validate() } })
}
```

### Data Table

```kotlin
data class UserRow(val id: Int, val name: String, val age: Int)

NativeDataTable(
    rowKey = { it.id },
    data = rows,
    columns = listOf(
        NativeDataTableColumn<UserRow>(
            key = "name",
            title = "Name",
            value = { it.name },
        ),
        NativeDataTableColumn<UserRow>(
            key = "age",
            title = "Age",
            value = { it.age },
            sorter = compareBy { it.age },
        ),
    ),
)
```

### Modal

```kotlin
var show by remember { mutableStateOf(false) }

NativeButton(text = "Open", onClick = { show = true })
NativeModal(
    show = show,
    preset = NativeModalPreset.Dialog,
    title = "Confirm",
    positiveText = "OK",
    negativeText = "Cancel",
    onUpdateShow = { show = it },
    onPositiveClick = { true },
) {
    Text("Continue?")
}
```

### Discrete Message Host

```kotlin
val api = rememberNativeDiscreteApi()

NativeDiscreteHost(api = api, modifier = Modifier.fillMaxSize()) {
    NativeButton(
        text = "Notify",
        onClick = { api.message.success("Saved") },
    )
}
```

For isolated manual hosting, create `remember { NativeMessageHostState() }` and
render `NativeMessageViewport(messages = state.items, onDismiss = state::destroy)`.

## API Index

The following index lists consumer-facing NativeUI APIs. Parameter names are the
important contract. Use standard Compose `Modifier` and lambdas for layout.

### General Components

#### Button

- `NativeButton(text, modifier, type, tone, level, secondary, tertiary, quaternary, ghost, textMode, color, textColor, size, bordered, strong, dashed, block, round, circle, disabled, enabled, focusable, keyboard, loading, attrType, tagName, iconPlacement, icon, spinProps, pressRepeat, waveOverflowPadding, tag, tagOnHover, previewState, leading, trailing, content, onClick)`
- `NativeButtonGroup(modifier, vertical, size, waveOverflowPadding, content)`
- Enums/models: `NativeButtonType`, `NativeButtonTone`, `NativeButtonLevel`,
  `NativeButtonAttrType`, `NativeButtonIconPlacement`, `NativeButtonSpinProps`,
  `NativeButtonPressRepeat`.
- Compose note: `attrType` and `tagName` are compatibility only; they do not
  create DOM form behavior.

#### Icon

- `NativeIcon(modifier, size, color, depth, component, contentDescription, content)`
- `NativeIconWrapper(modifier, size, borderRadius, color, iconColor, content)`
- Optional xicons: `NativeXIcons.all`, `NativeXIcons.packs`,
  `NativeXIcons["ionicons5:Add"]`, `NativeXIcon(icon, size, tint)`.

#### Typography

- `NativeText(text/content, type, strong, italic, underline, delete, code, depth, tag)`
- `NativeA(text/content, onClick)`
- `NativeP`, `NativeH1`, `NativeH2`, `NativeH3`, `NativeH4`, `NativeH5`,
  `NativeH6`, `NativeH(level)`, `NativeBlockquote`, `NativeUl`, `NativeOl`,
  `NativeLi`, `NativeHr`
- Enums: `NativeTypographyType(Default, Primary, Info, Success, Warning, Error)`,
  `NativeTypographyDepth(One, Two, Three)`,
  `NativeTypographyHeadingPrefix(Bar)`.
- Compose note: `NativeA` does not have browser `href`; call
  `NativeDesktopLinks.openExternalLink`.

#### Card

- `NativeCard(modifier, title, size, bordered, embedded, segmented, hoverable, closable, contentScrollable, contentHeight, headerModifier, onClose, cover, header, headerExtra, footer, action, targeted, content)`
- Models: `NativeCardSegmented`, `NativeCardSegment`, `NativeCardSize`.

#### Divider

- `NativeDivider(text, modifier, titlePlacement, dashed)`
- `NativeDivider(modifier, titlePlacement, dashed, vertical, content)`
- Enum: `NativeDividerTitlePlacement(Left, Center, Right)`.

#### Tag

- `NativeTag(modifier, type, size, color, round, bordered, closable, disabled, strong, checkable, checked, defaultChecked, triggerClickOnClose, icon, avatar, onClick, onClose, onUpdateChecked, onCheckedChange, content)`
- `NativeTagText(text, modifier)`
- Models: `NativeTagType(Default, Primary, Success, Info, Warning, Error)`,
  `NativeTagColor`.

#### Badge

- `NativeBadge(value, modifier, max, dot, type, show, showZero, processing, color, offset, valueContent, content)`
- Enum: `NativeBadgeType(Default, Success, Error, Warning, Info)`.

#### Avatar

- `NativeAvatar(text, size, customSize, round, circle, bordered, color, textColor)`
- `NativeAvatar(src, fallbackSrc, objectFit, lazy, round, circle, bordered, color, textColor, onLoad, onError, placeholder, fallback, content)`
- `NativeAvatarText(text)`
- `NativeAvatarGroup(options, max, size, customSize, vertical, expandOnHover, avatar, rest)`
- `NativeAvatarGroup(content)`
- Models: `NativeAvatarObjectFit`, `NativeAvatarGroupOption`,
  `NativeAvatarGroupAvatarScope`, `NativeAvatarGroupRestScope`.

#### Empty And Result

- `NativeEmpty(text, modifier, iconColor, textColor, verticalPadding, size, showIcon, showDescription, icon, extra)`
- `NativeEmptyIcon(color, modifier)`
- `NativeResult(modifier, status, size, title, description, icon, footer, content)`
- Enums: `NativeEmptySize(Tiny, Small, Medium, Large, Huge)`,
  `NativeResultStatus(Info, Success, Warning, Error, Status403, Status404, Status418, Status500)`,
  `NativeResultSize(Small, Medium, Large, Huge)`.

#### Gradient Text

- `NativeGradientText(text, modifier, type, size, fontSize, gradient, color)`
- `NativeGradientText(modifier, type, size, fontSize, gradient, color, content)`
- Models: `NativeGradientTextType(Primary, Info, Success, Warning, Error, Danger)`,
  `NativeGradientTextGradient`.

#### Highlight

- `NativeHighlight(text, patterns, modifier, caseSensitive, autoEscape, highlightStyle, highlightTag, highlightClass, selectable, style, softWrap, overflow, maxLines)`
- Model: `NativeHighlightSegment`.
- Compose note: `highlightTag` and `highlightClass` are compatibility metadata;
  visual styling comes from `highlightStyle`.

#### Ellipsis

- `NativeEllipsis(text, modifier, lineClamp, expandTrigger, tooltip, tooltipPlacement, tooltipContent, color, fontSize, fontWeight, lineHeight, style)`
- `NativePerformantEllipsis(...)`
- Enum: `NativeEllipsisExpandTrigger.Click`.

#### Code

- `NativeCode(code, modifier, language, trim, highlighter, hljs, uri, inline, wordWrap, showLineNumbers, internalFontSize, internalNoHighlight, color, fontSize, fontWeight, style)`
- Models: `NativeCodeHighlighter`, `NativeCodeHighlightColors`.

#### QR Code

- `NativeQRCode(value, modifier, color, backgroundColor, iconSrc, iconSize, iconBackgroundColor, iconBorderRadius, size, padding, errorCorrectionLevel, type)`
- Enums: `NativeQRCodeErrorCorrectionLevel(L, M, Q, H)`,
  `NativeQRCodeType(Canvas, Svg)`.

#### Image

- `NativeImage(src, modifier, alt, width, height, previewSrc, fallbackSrc, objectFit, previewDisabled, lazy, previewModifier, showToolbar, showToolbarTooltip, toolbarStyle, controller, onLoad, onError, placeholder, error, renderToolbar)`
- `NativeImageGroup(srcList, modifier, show, defaultShow, current, defaultCurrent, showToolbar, showToolbarTooltip, toolbarStyle, onUpdateShow, onUpdateCurrent, onPreviewPrev, onPreviewNext, renderToolbar, content)`
- `NativeImagePreview(src, show, defaultShow, showToolbar, showToolbarTooltip, previewModifier, toolbarStyle, onUpdateShow, onClose, renderToolbar)`
- `NativeImagePreview(srcList, current, show, defaultShow, showToolbar, showToolbarTooltip, previewModifier, toolbarStyle, onUpdateShow, onUpdateCurrent, onClose, onPreviewPrev, onPreviewNext, renderToolbar)`
- Controller: `rememberNativeImageController()`.
- Models: `NativeImageObjectFit`, `NativeImageToolbarAction`,
  `NativeImageToolbarScope`, `NativeImageToolbarStyle`, `NativeImageLoadResult`.

#### Alert

- `NativeAlert(text, modifier, title, type, bordered, closable, showIcon, onClose, onAfterLeave, icon)`
- `NativeAlert(modifier, title, type, bordered, closable, showIcon, onClose, onAfterLeave, icon, header, content)`
- Enum: `NativeAlertType(Default, Info, Success, Warning, Error)`.

### Layout And Scrolling

#### Space And Flex

- `NativeSpace(modifier, vertical, size, horizontalSize, verticalSize, preset, wrap, inline, reverse, rtl, align, justify, stretchCrossAxis, content)`
- `NativeFlex(modifier, align, inline, justify, size, vertical, reverse, wrap, content)`
- Enums: `NativeSpacePreset(Small, Medium, Large)`,
  `NativeSpaceAlign(Start, Center, End, Baseline, Stretch)`,
  `NativeSpaceJustify(Start, Center, End, SpaceBetween, SpaceAround, SpaceEvenly)`.

#### Grid

- `NativeGrid(modifier, cols, colsResponsive, xGap, yGap, xGapResponsive, yGapResponsive, responsive, itemResponsive, collapsed, collapsedRows, layoutShiftDisabled, itemModifier, content)`
- `NativeGridItem(modifier, span, offset, suffix, spanResponsive, offsetResponsive, content)`
- Models: `NativeResponsiveInt`, `NativeResponsiveDp`,
  `NativeGridResponsiveMode(Self, Screen)`.

#### Layout

- `NativeLayout(modifier, hasSider, siderPlacement, embedded, inverted, position, bordered, rounded, scrollable, scrollbarMode, onScroll, controller, state, stateKey, content)`
- `NativeLayoutHeader(modifier, height, paddingHorizontal, paddingVertical, inverted, bordered, position, content)`
- `NativeLayoutFooter(...)`
- `NativeLayoutContent(modifier, padded, padding, embedded, inverted, position, scrollable, scrollbarMode, onScroll, controller, state, stateKey, content)`
- `NativeLayoutSider(modifier, width, minWidth, maxWidth, collapsedWidth, collapsed, defaultCollapsed, breakpointWidth, resizable, embedded, inverted, bordered, position, layoutPosition, collapseMode, animationDurationMs, animationEasing, showCollapsedContent, showTrigger, triggerContent, onUpdateCollapsed, onAfterEnter, onAfterLeave, onUpdateWidth, scrollable, scrollbarMode, onScroll, controller, state, stateKey, content)`
- Controllers/state: `rememberNativeLayoutState()`,
  `rememberNativeLayoutScrollController()`.
- Enums: `NativeLayoutSiderPosition`, `NativeLayoutPosition`,
  `NativeLayoutSiderCollapseMode`, `NativeLayoutSiderTrigger`,
  `NativeLayoutScrollbarMode`.

#### Scrollbar

- `rememberNativeScrollbarState(verticalScrollState, horizontalScrollState)`
- `NativeScrollbar(modifier, state, xScrollable, size, trigger, xPlacement, yPlacement, contentPadding, inverted, onScroll, content)`
- `NativeLazyScrollbar(modifier, state, trigger, size, yPlacement, itemSize, estimatedItemSize, estimatedItemSizeForContentType, itemContentType, liveScrollOnThumbDrag, inverted, contentPadding, verticalArrangement, horizontalAlignment, content)`
- `NativeLazyVerticalScrollbar(...)`
- `NativeScrollStateVerticalScrollbar(...)`
- `NativeScrollStateHorizontalScrollbar(...)`
- Enums: `NativeScrollbarTrigger(Hover, None)`,
  `NativeScrollbarXPlacement(Top, Bottom)`,
  `NativeScrollbarYPlacement(Left, Right)`.

#### Virtual List

- `rememberNativeVirtualListState(lazyListState)`
- `NativeVirtualList(items, itemSize, modifier, state, defaultScrollIndex, defaultScrollKey, paddingTop, paddingBottom, itemResizable, ignoreItemResize, scrollbarTrigger, key, onScroll, itemContent)`
- State methods include `scrollTo`, `animateScrollTo`, `scrollToIndex`,
  `animateScrollToIndex`, `scrollToTop`, `scrollToBottom`,
  `animateScrollToBottom`.
- Models: `NativeVirtualListScrollToOptions`,
  `NativeVirtualListScrollPosition(Top, Bottom)`.

#### Split

- `NativeSplit(modifier, direction, size, defaultSize, min, max, disabled, resizeTriggerSize, keyboardStep, watchProps, doubleClickToReset, snapPoints, snapThreshold, pane1Modifier, pane2Modifier, resizeTrigger, onUpdateSize, onResetByDoubleClick, onDragStart, onDragMove, onDragEnd, first, second)`
- Enums: `NativeSplitDirection(Horizontal, Vertical)`,
  `NativeSplitWatchProp(DefaultSize)`.

#### Affix And BackTop

- `NativeAffix(scrollState, modifier, top, bottom, triggerTop, triggerBottom, position, content)`
- `NativeBackTop(scrollState, modifier, right, bottom, visibilityHeight, show, onUpdateShow, onClick, position, accessibilityLabel, content)`
- `NativeBackTop(lazyListState, ...)`
- Enums: `NativeAffixPosition(Fixed, Absolute)`,
  `NativeBackTopPosition(Relative, Fixed)`.

#### Watermark

- `rememberNativeWatermarkOverlayHostState()`
- `NativeWatermarkOverlayHost(modifier, state, content)`
- `NativeWatermark(modifier, content, image, cross, debug, fullscreen, width, height, zIndex, xGap, yGap, xOffset, yOffset, rotate, globalRotate, textAlign, selectable, fontSize, fontFamily, fontStyle, fontWeight, fontColor, lineHeight, imageWidth, imageHeight, imageOpacity, contentSlot)`
- Enums: `NativeWatermarkTextAlign(Left, Center, Right)`,
  `NativeWatermarkFontStyle(Normal, Italic, Oblique)`.
- Compose note: for page-local watermarks, wrap the target area instead of using
  fullscreen.

### Navigation

#### Router

- `NativeRoute(path, name, children, content)`
- `rememberNativeRouter(routes, initialRoute)`
- `NativeRouterProvider(router, content)`
- `NativeRouterOutlet(fallback)`
- `NativeRouteLink(to, enabled, replace, content)`
- Router methods: `navigate`, `replace`, `back`, `forward`, `isActive`.
- Models: `NativeRouteTarget`, `NativeRouteLocation`, `NativeRouter`.
- Compose note: use this router for app navigation. Do not emulate browser
  history or `window.location`.

#### Menu

- `NativeMenu(options, modifier, mode, value, defaultValue, expandedKeys, defaultExpandedKeys, defaultExpandAll, disabled, show, collapsed, collapsedWidth, iconSize, collapsedIconSize, accordion, inverted, responsive, indent, rootIndent, dropdownPlacement, dropdownSize, verticalScrollState, onVerticalOptionPositioned, renderLabel, renderIcon, renderExtra, expandIcon, controller, onUpdateValue, onSelect, onUpdateExpandedKeys, watchProps)`
- Models: `NativeMenuOption`, `NativeMenuGroupOption`,
  `NativeMenuDividerOption`.
- Enums: `NativeMenuMode(Vertical, Horizontal)`,
  `NativeMenuWatchProp(DefaultValue, DefaultExpandedKeys)`.
- Controller: `rememberNativeMenuController()`.

#### Tabs

- `NativeTabs(panes, value, onValueChange, modifier, type, size, position, fullWidth, justifyContent, trigger, beforeChange, indicatorVersion, addable, addableDisabled, onAdd, closable, onClose, autoScrollToSelected, autoScrollToEndOnAdd, barWidth, tabMinWidth, tabsPadding, tabModifier, addTabModifier, prefix, suffix)`
- `NativeTabs(items, selectedIndex, onSelectedChange, disabledIndices, closableIndices, tabContent, ...)`
- `NativeTabsContent(panes/items, value/selectedIndex, animated, placement, displayDirective, panePadding, content)`
- Models: `NativeTabPane`.
- Enums: `NativeTabsType(Bar, Line, Segment, Card)`,
  `NativeTabsSize(Small, Medium, Large)`,
  `NativeTabsTrigger(Click, Hover)`,
  `NativeTabsPosition(Top, Bottom, Left, Right)`,
  `NativeTabsDisplayDirective(If, Show, ShowLazy)`,
  `NativeTabsJustifyContent`.

#### Breadcrumb

- `NativeBreadcrumb(modifier, separator, content)`
- `NativeBreadcrumb(items, modifier, separator)`
- Model: `NativeBreadcrumbItemSpec`.
- Use `NativeRouteLink` or `onClick` handlers for Compose routing.

#### Page Header

- `NativePageHeader(modifier, title, subtitle, extra, onBack, header, avatar, titleContent, subtitleContent, extraContent, back, footer, content)`
- Put `NativeBreadcrumb` in `header` or above the page header when route
  context is important.

#### Pagination

- `NativePagination(modifier, simple, page, defaultPage, itemCount, pageCount, defaultPageCount, showSizePicker, pageSize, defaultPageSize, pageSizes, showQuickJumper, size, disabled, pageSlot, responsive, displayOrder, showQuickJumpDropdown, onUpdatePage, onUpdatePageSize, prefix, suffix, prev, next, goto, label)`
- Models: `NativePaginationSizeOption`, `NativePaginationInfo`,
  `NativePaginationLabelInfo`, `NativePaginationPageItem`,
  `NativePaginationPageItemsInfo`.
- Enums: `NativePaginationDisplaySection(Pages, SizePicker, QuickJumper)`,
  `NativePaginationItemType`.
- Responsive: set `responsive = NativeResponsiveMode.Off` to prevent compact
  pagination.

#### Steps

- `NativeSteps(modifier, current, status, size, vertical, responsive, contentPlacement, onUpdateCurrent, finishIcon, errorIcon, steps)`
- `NativeSteps(..., content)` with DSL scope.
- Models: `NativeStepSpec`.
- Enums: `NativeStepStatus(Process, Finish, Error, Wait)`,
  `NativeStepsContentPlacement(Right, Bottom)`.
- Responsive: `Auto` switches to vertical in compact widths unless `vertical`
  is explicitly set.

#### Anchor

- `rememberNativeAnchorState(scrollState)`
- `rememberNativeAnchorController()`
- `NativeAnchorHost(state, modifier, additionalStates, content)`
- `NativeAnchorViewport(state, modifier, xScrollable, trigger, contentPadding, content)`
- `NativeAnchorTarget(id, modifier, content)`
- `NativeAnchor(state, modifier, type, showRail, showBackground, bound, ignoreGap, internalScrollable, maxHeight, affix, top, bottom, triggerTop, triggerBottom, position, controller, links/content)`
- Models: `NativeAnchorLinkSpec`, `NativeAnchorState`.
- Enum: `NativeAnchorType(Rail, Block)`.

### Input Components

#### Text Field

- `rememberNativeInputController()`
- `NativeTextField(value, onValueChange, modifier, placeholder, type, password, size, status, disabled, readOnly, round, bordered, clearable, loading, showCount, maxLength, countGraphemes, allowInput, countFormatter, textDecoration, textAlign, contentHorizontalPadding, singleLine, rows, autosize, resizable, minRows, maxRows, onEnter, onFocus, onBlur, onChange, onClear, onKeyDown, onFocusChange, previewState, slots, showPasswordToggle, showPasswordOn, passwordVisibleIcon, passwordInvisibleIcon, controller, passivelyActivated, onKeyUp, loadingBeforeSuffix)`
- `NativeTextArea(value, onValueChange, ...)`
- `NativePairInput(startValue, endValue, onStartValueChange, onEndValueChange, modifier, separator, placeholderStart, placeholderEnd, size, status, disabled, readOnly, round, bordered, clearable, loading, allowInput, suffix, onValueChange, onChange, onEnter, onFocus, onBlur, onClear, onKeyDown, onFocusChange, passivelyActivated, onKeyUp)`
- `NativeInputGroup(modifier, content)`
- `NativeInputGroupLabel(text/content, modifier, size, bordered)`
- Models/enums: `NativeFieldSlots`, `NativeInputType`, `NativePasswordShowOn`,
  `NativeInputPreviewState`, `NativePairInputSource`, `NativePairInputMeta`.

#### Input Number

- `NativeInputNumber(value, onValueChange, modifier, autofocus, placeholder, size, status, disabled, readOnly, bordered, clearable, loading, round, min, max, step, precision, showButton, buttonPlacement, keyboard, updateValueOnInput, validator, onFocus, onBlur, onClear, controller, prefix, suffix, addIcon, minusIcon)`
- Models: `NativeInputNumberKeyboard`.
- Enum: `NativeInputNumberButtonPlacement(Right, Both)`.

#### Input OTP

- `rememberNativeInputOtpController()`
- `NativeInputOtp(value, defaultValue, onUpdateValue, modifier, length, block, size, disabled, mask, readOnly, status, gap, placeholder, allowInput, onFocus, onBlur, onFinish, controller, content)`
- Models: `NativeInputOtpUpdateMeta`, `NativeInputOtpDefaultSlotScope`.
- Enum: `NativeInputOtpUpdateSource(Input, Delete, Paste)`.

#### Auto Complete

- `rememberNativeAutoCompleteController()`
- `NativeAutoComplete(value, onValueChange, options, modifier, append, blurAfterSelect, clearAfterSelect, bordered, clearable, disabled, loading, placeholder, placement, getShow, showEmpty, size, status, zIndex, menuMaxHeight, onSelect, onFocus, onBlur, renderLabel, renderOption, empty, prefix, suffix, input, controller)`
- Models: `NativeAutoCompleteOption`, `NativeAutoCompleteGroupOption`,
  `NativeAutoCompleteInputScope`.
- Enum: `NativeAutoCompletePlacement`.

#### Mention

- `rememberNativeMentionController()`
- `NativeMention(options, modifier, autosize, type, separator, bordered, disabled, value, defaultValue, loading, prefix, placeholder, placement, menuMaxHeight, menuScrollConfig, size, renderLabel, status, filter, onUpdateShow, onUpdateValue, onSearch, onSelect, onFocus, onBlur, empty, controller)`
- Models: `NativeMentionOption`, `NativeMentionAutosize`,
  `NativeMentionFocusEvent`, `NativeMentionRenderState`,
  `NativeMentionMenuScrollConfig`.
- Enums: `NativeMentionType(Text, Textarea)`, `NativeMentionPlacement`.

#### Select And Popselect

- `rememberNativeSelectController()`
- `NativeSelect(options, value, onValueChange, modifier, values, onValuesChange, multiple, placeholder, disabled, clearable, filterable, remote, tag, loading, size, menuSize, status, bordered, showArrow, showCheckmark, keyboard, consistentMenuWidth, menuMaxHeight, virtualScroll, maxTagCount, clearFilterAfterSelect, clearCreatedOptionsOnClear, showOnFocus, show, placement, fallbackOption, onCreate, filter, onSearch, onScroll, onClear, onFocus, onBlur, onShowChange, onValueChangeWithOption, onValuesChangeWithOptions, renderLabel, renderOption, renderTag, header, action, empty, arrow, controller)`
- `NativeTypedSelect(options, value, onValueChange, modifier, values, onValuesChange, multiple, ... )`
- `NativePopselect(options, value, onValueChange, modifier, values, onValuesChange, multiple, cancelable, disabled, show, defaultShow, trigger, placement, size, scrollable, virtualScroll, showCheckmark, delayMillis, durationMillis, keepAliveOnHover, flip, animated, controller, onUpdateShow, onClickOutside, onValueChangeWithOption, onValuesChangeWithOptions, renderLabel, nodeProps, header, action, empty, content)`
- `NativeTypedPopselect(...)`
- Models: `NativeSelectOption`, `NativeSelectGroupOption`,
  `NativeTypedSelectOption<T>`, `NativeTypedSelectGroupOption<T>`,
  `NativePopselectNodeProps`.
- Enum: `NativeSelectPlacement(BottomStart, BottomEnd, TopStart, TopEnd)`.

#### Cascader

- `rememberNativeCascaderController()`
- `NativeCascader(options, value, onValueChange, modifier, allowCheckingNotLoaded, values, onValuesChange, multiple, bordered, cascade, checkStrategy, clearable, clearFilterAfterSelect, disabled, expandTrigger, filterable, filter, loading, remote, menuMaxHeight, maxTagCount, placeholder, placement, separator, show, showPath, size, status, virtualScroll, maxTagCountResponsive, onFocus, onBlur, onLoad, onShowChange, renderPrefix, renderLabel, renderSuffix, action, arrow, empty, notFound, controller)`
- Models: `NativeCascaderOption`, `NativeCascaderCheckedData`.
- Enums: `NativeCascaderExpandTrigger(Click, Hover)`,
  `NativeCascaderCheckStrategy(All, Parent, Child)`.

#### Tree Select

- `rememberNativeTreeSelectController()`
- `NativeTreeSelect(options, value, onValueChange, modifier, values, onValuesChange, multiple, checkable, cascade, allowCheckingNotLoaded, checkStrategy, clearable, clearFilterAfterSelect, consistentMenuWidth, defaultShow, disabled, filterable, loading, bordered, maxTagCount, menuMaxHeight, placeholder, placement, indent, separator, show, showLine, showPath, size, status, virtualScroll, defaultExpandAll, defaultExpandedKeys, expandedKeys, indeterminateKeys, watchProps, onFocus, onBlur, onLoad, onShowChange, onUpdateExpandedKeys, onUpdateIndeterminateKeys, onUpdateValue, onUpdateValues, filter, renderLabel, renderPrefix, renderSuffix, renderSwitcherIcon, renderTag, nodeProps, overrideDefaultNodeClickBehavior, header, action, empty, arrow, controller)`
- Models: `NativeTreeSelectOption`, `NativeTreeSelectUpdateMeta`,
  `NativeTreeSelectDataSnapshot`.
- Enum: `NativeTreeSelectUpdateAction(Select, Unselect, Delete, Clear)`.

#### Checkbox And Radio

- `rememberNativeCheckboxController()`
- `NativeCheckbox(checked, defaultChecked, checkedValue, uncheckedValue, value, modifier, disabled, focusable, indeterminate, label, size, onUpdateChecked, onCheckedChange, controller, content)`
- `NativeCheckboxGroup(value, defaultValue, disabled, min, max, size, modifier, onUpdateValue, content)`
- `rememberNativeRadioController()`
- `NativeRadioGroup(value, defaultValue, name, size, disabled, modifier, onUpdateValue, content)`
- `NativeRadio(checked, defaultChecked, disabled, label, name, size, value, focusable, controller, modifier, onUpdateChecked, onCheckedChange, content)`
- `NativeRadioButton(...)`
- Models: `NativeCheckboxGroupMeta`.

#### Switch

- `NativeSwitch(value, onValueChange, modifier, defaultValue, checkedValue, uncheckedValue, disabled, loading, size, round, rubberBand, railStyle, spinProps, checkedContent, uncheckedContent, icon, checkedIcon, uncheckedIcon, onUpdateValue)`
- Models: `NativeSwitchRailInfo`, `NativeSwitchRailStyle`,
  `NativeSwitchSpinProps`.
- Enum: `NativeSwitchSize(Small, Medium, Large)`.

#### Slider And Rate

- `NativeSlider(value, onValueChange, modifier, defaultValue, marks, disabled, formatTooltip, keyboard, min, max, step, range, vertical, reverse, tooltip, placement, showTooltip, size, onUpdateValue, onDragStart, onDragEnd, thumb)`
- Slider value models: `NativeSliderSingleValue`, `NativeSliderRangeValue`,
  `NativeSliderMultiValue`, `NativeSliderMark`.
- Enum: `NativeSliderTooltipPlacement(Top, Right, Bottom, Left)`.
- `NativeRate(modifier, allowHalf, count, value, controlled, defaultValue, readonly, size, clearable, color, onClear, onUpdateValue, icon)`

#### Date Picker And Time Picker

- `rememberNativeDatePickerController()`
- `NativeDatePicker(value, modifier, defaultValue, formattedValue, defaultFormattedValue, onUpdateValue, onUpdateFormattedValue, type, show, defaultShow, clearable, disabled, placement, size, status, bordered, placeholder, startPlaceholder, endPlaceholder, separator, format, valueFormat, dateFormat, timePickerFormat, calendarDayFormat, calendarHeaderYearFormat, calendarHeaderMonthFormat, calendarHeaderMonthBeforeYear, calendarHeaderMonthYearSeparator, monthFormat, yearFormat, quarterFormat, actions, shortcuts, panel, closeOnSelect, updateValueOnClose, fastYearSelect, fastMonthSelect, firstDayOfWeek, inputReadonly, yearRange, defaultCalendarStartTime, defaultCalendarEndTime, bindCalendarMonths, defaultTime, rangeDefaultTime, defaultTimeResolver, isDateDisabled, isRangeDateDisabled, isTimeDisabled, isRangeTimeDisabled, footer, dateIcon, separatorContent, prevYearIcon, prevMonthIcon, nextMonthIcon, nextYearIcon, onClear, onConfirm, onFocus, onBlur, onUpdateShow, onNextMonth, onPrevMonth, onNextYear, onPrevYear, controller)`
- `rememberNativeTimePickerController()`
- `NativeTimePicker(value, onUpdateValue, modifier, defaultValue, formattedValue, onUpdateFormattedValue, defaultFormattedValue, clearable, disabled, placement, size, status, bordered, placeholder, format, valueFormat, actions, isHourDisabled, isMinuteDisabled, isSecondDisabled, inputReadonly, show, onUpdateShow, onClear, onConfirm, onFocus, onBlur, timeZone, showIcon, icon, hours, minutes, seconds, use12Hours, controller)`
- Date enums: `NativeDatePickerType`, `NativeDatePickerAction`,
  `NativeDatePickerPlacement`, `NativeDateRangePosition`.
- Time enums: `NativeTimePickerAction`, `NativeTimePickerPlacement`.

#### Color Picker

- `rememberNativeColorPickerController()`
- `NativeColorPicker(value, onValueChange, modifier, onUpdateValue, show, defaultShow, modes, placement, showAlpha, showPreview, swatches, disabled, actions, internalActions, size, renderLabel, label, action, trigger, onComplete, onConfirm, onClear, onUpdateShow, controller)`
- `NativeColorPicker(defaultValue, ... )`
- Enums: `NativeColorPickerMode(Rgb, Hex, Hsl, Hsv)`,
  `NativeColorPickerAction(Confirm, Clear)`,
  `NativeColorPickerInternalAction(Undo, Redo)`,
  `NativeColorPickerPlacement`.

#### Dynamic Input And Dynamic Tags

- `NativeDynamicInput(value, defaultValue, modifier, preset, min, max, keyField, itemModifier, itemSpacing, placeholder, keyPlaceholder, valuePlaceholder, disabled, buttonSize, showSortButton, createButtonProps, onCreate, onRemove, onUpdateValue, onInput, createButtonDefault, createButtonIcon, action, content)`
- Models: `NativeDynamicInputPair`,
  `NativeDynamicInputCreateButtonProps`,
  `NativeDynamicInputDefaultSlotScope`,
  `NativeDynamicInputActionSlotScope`.
- Enums: `NativeDynamicInputPreset(Input, Pair)`,
  `NativeDynamicInputMove(Up, Down)`.
- `rememberNativeDynamicTagsController()`
- `NativeDynamicTags(value, defaultValue, modifier, type, size, color, round, closable, disabled, max, inputModifier, tagModifier, onCreate, onUpdateValue, onChange, renderTag, input, trigger, controller)`
- Models: `NativeDynamicTagsOption`, `NativeDynamicTagsInputScope`,
  `NativeDynamicTagsTriggerScope`.

#### Transfer

- `NativeTransfer(value, onUpdateValue, onChange, defaultValue, options, modifier, disabled, size, virtualScroll, sourceTitleText, sourceTitle, targetTitleText, targetTitle, selectAllText, clearText, filterable, sourceFilterable, targetFilterable, showSelected, responsive, sourceFilterPlaceholder, targetFilterPlaceholder, filter, renderSourceLabel, renderTargetLabel, renderSourceList, renderTargetList)`
- Models: `NativeTransferOption`, `NativeTransferRenderLabelState`,
  `NativeTransferRenderListState`.
- Enum: `NativeTransferListSide(Source, Target)`.

#### Upload

- `rememberNativeUploadController()`
- `NativeUpload(modifier, fileList, defaultFileList, onUpdateFileList, size, action, name, method, data, headers, withCredentials, responseType, accept, multiple, directory, directoryDnd, fileDialog, max, maxFileSize, duplicatePolicy, disabled, defaultUpload, showFileList, showTrigger, showCancelButton, showRemoveButton, showDownloadButton, showOpenFolderButton, showRetryButton, showPreviewButton, listType, shouldUseThumbnailSource, createThumbnailSource, downloadMode, triggerText, dragger, abstract, controller, customRequest, onBeforeUpload, onChange, onFinish, onError, onRemove, onRetry, onDownload, onDownloadRequest, onOpenContainingFolder, onRejected, onPreview, renderIcon, trigger, draggerContent)`
- `NativeUploadDragger(modifier, disabled, onClick, onFilesDropped, content)`
- Models: `NativeUploadFileInfo`, `NativeUploadChange`,
  `NativeUploadBeforeUpload`, `NativeUploadRemove`, `NativeUploadFinish`,
  `NativeUploadError`, `NativeUploadRetry`, `NativeUploadTransferProgress`,
  `NativeUploadRejectedFile`, `NativeUploadCustomRequestOptions`,
  `NativeUploadDownloadRequest`, `NativeUploadFileDialogOptions`.
- Enums: `NativeUploadFileStatus`, `NativeUploadListType`,
  `NativeUploadDuplicatePolicy`, `NativeUploadDownloadMode`,
  `NativeUploadRejectReason`.

#### Form

- `rememberNativeFormController()`
- `rememberNativeFormItemController()`
- `rememberNativeFormFieldState(size, disabled, status, defaultSize)`
- `NativeForm(modifier, inline, labelWidth, labelAlign, labelPlacement, model, rules, validateMessages, showFeedback, showLabel, showRequireMark, requireMarkPlacement, disabled, size, controller, content)`
- `NativeFormItem(modifier, label, path, value, rule, rulePath, required, feedback, first, ignorePathChange, labelWidth, labelPlacement, labelAlign, size, disabled, showFeedback, showLabel, showRequireMark, requireMarkPlacement, validationStatus, feedbackTextAlign, labelContent, renderFeedback, labelModifier, contentModifier, feedbackModifier, controller, content)`
- `NativeFormItemGi(modifier, span, offset, suffix, spanResponsive, offsetResponsive, label, path, value, rule, rulePath, required, feedback, first, ignorePathChange, labelWidth, labelPlacement, labelAlign, size, disabled, showFeedback, showLabel, showRequireMark, requireMarkPlacement, validationStatus, feedbackTextAlign, labelContent, renderFeedback, labelModifier, contentModifier, feedbackModifier, controller, content)`
- `NativeFormIsolatedContent(content)`
- Models/enums: `NativeFormRule`, `NativeFormValidateMessages`,
  `NativeFormLabelPlacement(Left, Top)`, `NativeFormLabelAlign`,
  `NativeFormRequireMarkPlacement`, `NativeFormValidationStatus`,
  `NativeFormRuleLevel`.
- Controller validation methods are `suspend`; call them from a coroutine.
- Compose note: there is no DOM submit event. Trigger validation from button
  click or keyboard handling by calling the form controller.

### Data Display

#### Table

- `NativeSimpleTable(headerRows, bodyRows, modifier, size, bordered, bottomBordered, singleLine, singleColumn, striped)`
- `NativeTable(modifier, size, bordered, bottomBordered, singleLine, singleColumn, striped, content)`
- `NativeTable(headerRows, bodyRows, ...)`
- DSL models: `NativeTableCell`, `NativeTableRow`, `NativeTableScope`,
  `NativeTableSectionScope`, `NativeTableRowScope`.
- Enum: `NativeTableAlign(Left, Center, Right)`.

#### Data Table

- `rememberNativeDataTableController()`
- `NativeDataTable(columns, data, modifier, rowKey, size, bordered, bottomBordered, singleLine, singleColumn, striped, remote, loading, minHeight, maxHeight, scrollX, virtualScroll, virtualScrollX, virtualScrollHeader, headerHeight, minRowHeight, heightForRow, pagination, paginateSinglePage, paginationBehaviorOnFilter, children, indent, cascade, allowCheckingNotLoaded, checkedRowKeys, defaultCheckedRowKeys, selectionMode, expandedRowKeys, defaultExpandedRowKeys, defaultExpandAll, stickyExpandedRows, controller, summary, summaryPlacement, empty, loadingContent, renderCell, renderExpandIcon, rowProps, rowModifier, getCsvCell, getCsvHeader, onLoad, onScroll, onUnstableColumnResize, onUpdateSorter, onUpdateSorters, onUpdateFilters, onUpdateCheckedRowKeys, onUpdateCheckedRowKeysWithMeta, onUpdateExpandedRowKeys, onRowClick)`
- Important models: `NativeDataTableColumn<T>`,
  `NativeDataTablePagination`, `NativeDataTableSortState`,
  `NativeDataTableFilterOption`, `NativeDataTableSelectionOption<T>`,
  `NativeDataTableCheckMeta<T>`, `NativeDataTableRowProps<T>`,
  `NativeDataTableCellStyle`, `NativeDataTableSummaryCell`,
  `NativeDataTableCellScope<T>`, `NativeDataTableExpandScope<T>`,
  `NativeDataTableExpandIconScope<T>`.
- Enums: `NativeDataTableColumnType`, `NativeDataTableAlign`,
  `NativeDataTableSortOrder`, `NativeDataTableSelectionMode`,
  `NativeDataTableSelectionAction`, `NativeDataTableFilterMode`,
  `NativeDataTablePaginationBehaviorOnFilter`,
  `NativeDataTableSummaryPlacement`, `NativeDataTableFixed`,
  `NativeDataTableCheckAction`.
- Compose note: `virtualScrollX` and `virtualScrollHeader` are compatibility
  parameters in v0.2; do not assume true horizontal virtual column clipping.

#### Descriptions

- `NativeDescriptions(items, modifier, title, columns, column, labelPlacement, labelAlign, separator, size, bordered, labelModifier, contentModifier, header)`
- `NativeDescriptions(modifier, title, columns, column, labelPlacement, labelAlign, separator, size, bordered, labelModifier, contentModifier, header, content)`
- Models: `NativeDescriptionItem`, `NativeDescriptionsScope`.
- Enums: `NativeDescriptionsLabelPlacement(Top, Left)`,
  `NativeDescriptionsLabelAlign(Left, Center, Right)`.

#### List And Thing

- `NativeList(items, modifier, size, bordered, clickable, hoverable, showDivider, header, footer)`
- `NativeList(modifier, size, bordered, clickable, hoverable, showDivider, header, footer, content)`
- Model: `NativeListItem`.
- `NativeThing(modifier, title, titleExtra, description, content, contentIndented, descriptionModifier, contentModifier, avatar, header, headerExtra, descriptionContent, footer, action, defaultContent)`

#### Statistic, Time, Countdown, Number Animation

- `NativeStatistic(modifier, label, value, tabularNums, labelContent, prefix, suffix, content)`
- `NativeTime(modifier, time, to, type, unix, format, timeZone, text, localeTag, style)`
- `NativeCountdown(modifier, duration, active, precision, controller, tabularNums, onFinish, render, content)`
- `rememberNativeCountdownController()`
- `NativeNumberAnimation(modifier, from, to, active, duration, precision, showSeparator, locale, controller, tabularNums, onFinish)`
- `rememberNativeNumberAnimationController()`
- Models: `NativeCountdownTimeInfo`, `NativeCountdownController`,
  `NativeNumberAnimationController`.
- Enum: `NativeTimeType(Relative, Date, Datetime)`.

#### Timeline

- `NativeTimeline(modifier, horizontal, itemPlacement, size, iconSize, items)`
- `NativeTimeline(modifier, horizontal, itemPlacement, size, iconSize, content)`
- Models: `NativeTimelineItemSpec`, `NativeTimelineScope`.
- Enums: `NativeTimelineItemPlacement(Left, Right)`,
  `NativeTimelineLineType(Default, Dashed)`,
  `NativeTimelineItemType(Default, Success, Error, Warning, Info)`.

#### Calendar

- `NativeCalendar(modifier, value, defaultValue, isDateDisabled, onPanelChange, onUpdateValue, content, header)`
- Models: `NativeCalendarPanelInfo`, `NativeCalendarDateInfo`,
  `NativeCalendarCellScope`, `NativeCalendarHeaderScope`.

#### Heatmap

- `NativeHeatmap(modifier, data, loadingData, activeColors, colorTheme, minimumColor, fillCalendarLeading, firstDayOfWeek, loading, showColorIndicator, showWeekLabels, showMonthLabels, size, tooltip, tooltipPlacement, tooltipDelayMillis, xGap, yGap, textStyle, zoneId, footer, indicator, indicatorLeadingText, indicatorTrailingText, tooltipContent)`
- Models: `NativeHeatmapDataItem`, `NativeHeatmapTooltipScope`.
- Enums: `NativeHeatmapSize(Small, Medium, Large)`,
  `NativeHeatmapColorTheme(Green, Blue, Orange, Purple, Red)`.

#### Tree

- `rememberNativeTreeController()`
- `NativeTree(data, modifier, blockLine, blockNode, showLine, ellipsis, animated, virtualScroll, keyboard, selectable, multiple, cancelable, checkable, cascade, draggable, defaultExpandAll, expandOnClick, expandOnDragenter, allowCheckingNotLoaded, showIrrelevantNodes, disabled, accordion, checkboxPlacement, checkStrategy, indent, pattern, expandedKeys, defaultExpandedKeys, checkedKeys, defaultCheckedKeys, indeterminateKeys, selectedKeys, defaultSelectedKeys, checkOnClick, checkOnClickByOption, allowDrop, filter, onLoad, controller, renderLabel, renderPrefix, renderSuffix, renderSwitcherIcon, spinProps, nodeProps, overrideDefaultNodeClickBehavior, onUpdateExpandedKeys, onUpdateCheckedKeys, onUpdateIndeterminateKeys, onUpdateSelectedKeys, onDragStart, onDragEnter, onDragLeave, onDragOver, onDragEnd, onDrop, watchProps, empty)`
- Models: `NativeTreeOption`, `NativeTreeSpinProps`, `NativeTreeNodeProps`,
  `NativeTreeRenderState`, `NativeTreeExpandMeta`, `NativeTreeCheckMeta`,
  `NativeTreeSelectMeta`, `NativeTreeDropEvent`.
- Enums: `NativeTreeCheckStrategy(All, Parent, Child)`,
  `NativeTreeCheckboxPlacement(Left, Right)`, `NativeTreeClickBehavior`,
  `NativeTreeWatchProp`.

#### Log

- `rememberNativeLogController()`
- `NativeLog(modifier, log, lines, loading, trim, language, rows, fontSize, lineHeight, offsetTop, offsetBottom, highlighter, hljs, spinProps, controller, onReachTop, onReachBottom, onRequireMore)`
- Controller methods: scroll to top/bottom or indexed positions.
- Models: `NativeLogScrollOptions`, `NativeLogSpinProps`.
- Enum: `NativeLogScrollPosition(Top, Bottom)`.

#### Infinite Scroll

- `NativeInfiniteScroll(modifier, state, distance, trigger, scrollbarSize, yPlacement, contentPadding, inverted, onLoad, hasMore, xScrollable, xPlacement, content)`
- `NativeInfiniteScrollTrigger(scrollState, distance, onLoad, hasMore)`
- `NativeInfiniteScrollTrigger(lazyListState, distance, onLoad, hasMore)`
- Compose note: pass `hasMore = false` when the inner list is exhausted so
  wheel input can naturally reach outer containers.

### Feedback And Overlays

#### Tooltip

- `NativeTooltip(modifier, disabled, show, trigger, placement, arrow, maxWidth, delayMillis, durationMillis, keepAliveOnHover, onShowChange, tooltip, content)`
- String overload: `NativeTooltip(text, ...)`.
- Enums: `NativeTooltipTrigger(Hover, Click, Focus, Manual)`,
  `NativeTooltipPlacement`.

#### Popover

- `rememberNativePopoverController()`
- `NativePopover(text, modifier, disabled, show, defaultShow, trigger, placement, showArrow, raw, overlap, arrowPointToCenter, delayMillis, durationMillis, keepAliveOnHover, flip, animated, width, widthMode, minWidth, maxWidth, maxHeight, contentPadding, headerPadding, footerPadding, scrollable, x, y, controller, onUpdateShow, onClickOutside, content)`
- `NativePopover(modifier, ..., header, footer, popover, content)`
- Controller methods: `setShow`, `syncPosition`.
- Enums: `NativePopoverTrigger(Hover, Click, Focus, Manual)`,
  `NativePopoverPlacement`, `NativePopoverWidthMode(Content, Trigger)`.

#### Dropdown

- `rememberNativeDropdownController()`
- `NativeDropdown(options, modifier, disabled, trigger, placement, size, value, show, onShowChange, animated, keyboard, inverted, arrow, x, y, xOffset, yOffset, maxHeight, menuWidth, minMenuWidth, maxMenuWidth, scrollable, optionTextSizeOverride, optionIconSizeOverride, renderIcon, renderLabel, renderOption, nodeProps, menuProps, controller, dismissOnClickOutside, onClickOutside, onSelect, content)`
- Models: `NativeDropdownOption`, `NativeDropdownGroupOption`,
  `NativeDropdownDividerOption`, `NativeDropdownRenderOption`,
  `NativeDropdownNodeProps`, `NativeDropdownMenuProps`,
  `NativeDropdownRenderScope`.
- Enums: `NativeDropdownTrigger(Hover, Click, Manual)`,
  `NativeDropdownPlacement`, `NativeDropdownSize(Small, Medium, Large, Huge)`.

#### Popconfirm

- `NativePopconfirm(text, modifier, disabled, show, defaultShow, trigger, placement, positiveText, negativeText, showIcon, positiveButtonProps, negativeButtonProps, showArrow, overlap, arrowPointToCenter, delayMillis, durationMillis, keepAliveOnHover, flip, animated, width, widthMode, minWidth, maxWidth, maxHeight, contentPadding, scrollable, x, y, controller, onUpdateShow, onClickOutside, onPositiveClick, onNegativeClick, onPositiveClickAsync, onNegativeClickAsync, icon, action, content)`
- Slot overload: `NativePopconfirm(modifier, ..., icon, action, popconfirm, content)`
- Model: `NativePopconfirmButtonProps`.

#### Modal

- `rememberNativeModalPointerState()`
- `NativeModalPointerTracker(modifier, state, content)`
- `rememberNativeModalState()`
- `NativeModalProvider(modifier, state, content)`
- `NativeModalHost(state)`
- `NativeModal(show, modifier, preset, displayDirective, showMask, maskClosable, closeOnEsc, transformOrigin, width, position, autoFocus, trapFocus, blockScroll, zIndex, closable, draggable, dragBounds, title, text, positiveText, negativeText, dialogType, showIcon, cardSize, bordered, segmented, contentScrollable, contentHeight, onUpdateShow, onAfterEnter, onBeforeLeave, onAfterLeave, onClose, onPositiveClick, onNegativeClick, onMaskClick, onEsc, header, headerExtra, footer, action, body)`
- Host models: `NativeModalOptions`, `NativeModalItem`,
  `NativeModalReactive`, `NativeModalHostState`, `NativeModalPosition`.
- Enums: `NativeModalPreset(None, Card, Dialog, Confirm)`,
  `NativeModalDisplayDirective(If, Show)`,
  `NativeModalTransformOrigin(Mouse, Center)`,
  `NativeModalDragBounds(Window, None)`.

#### Dialog

- `NativeDialog(show, modifier, mode, type, title, content, positiveText, negativeText, confirmText, cancelText, closable, closeOnEsc, closeOnClickOutside, maskClosable, loading, bordered, showIcon, iconPlacement, onPositiveClick, onNegativeClick, onClose, onMaskClick, onEsc, onConfirm, onCancel, onDismissRequest, header, icon, close, action, body)`
- `NativeDialogCard(modifier, type, title, content, positiveText, negativeText, confirmText, cancelText, closable, closeFocusable, loading, bordered, elevated, showIcon, iconPlacement, headerModifier, onPositiveClick, onNegativeClick, onClose, header, icon, close, action, body)`
- Enums: `NativeDialogType(Default, Info, Success, Warning, Error)`,
  `NativeDialogMode(InWindow, ComposeNative, ScreenCentered)`,
  `NativeDialogIconPlacement(Left, Top)`.

#### Drawer

- `NativeDrawer(show, modifier, placement, width, height, defaultWidth, defaultHeight, minWidth, maxWidth, minHeight, maxHeight, resizable, maskClosable, showMask, displayDirective, nativeScrollbar, mount, closeOnEsc, autoFocus, trapFocus, blockScroll, zIndex, onUpdateShow, onUpdateWidth, onUpdateHeight, onMaskClick, onEsc, onAfterEnter, onAfterLeave, content)`
- `NativeDrawerContent(modifier, title, closable, nativeScrollbar, header, footer, content)`
- Enums: `NativeDrawerPlacement(Top, Right, Bottom, Left)`,
  `NativeDrawerMask(Visible, Transparent, Hidden)`,
  `NativeDrawerDisplayDirective(If, Show)`,
  `NativeDrawerMount(Window, Parent)`.

#### Message

- `NativeMessage(content, modifier, title, type, closable, durationMillis, visible, showIcon, keepAliveOnHover, timestampText, multiline, maxLines, icon, spinProps, renderContent, renderMessage, placement, animateVisibility, onClose, onRequestClose, onLeave, onAfterLeave)`
- `NativeMessageViewport(messages, onDismiss, modifier, width, maxVisible, placement, edgePadding, defaultDurationMillis, popupLayer)`
- Manual host state: `remember { NativeMessageHostState() }`.
- Models: `NativeMessageOptions`, `NativeMessageItem`,
  `NativeMessageSpinProps`, `NativeMessageRenderProps`.
- Enums: `NativeMessageType(Default, Info, Success, Warning, Error, Loading)`,
  `NativeMessagePlacement(Top, TopLeft, TopRight, Bottom, BottomLeft, BottomRight)`.

#### Notification

- `rememberNativeNotificationHostState()`
- `NativeNotification(item, modifier, visible, placement, animateVisibility, onClose, onAfterEnter, onAfterLeave)`
- `NativeNotificationViewport(items, onDismiss, modifier, width, max, scrollable, placement, edgePadding, maxHeight)`
- Models: `NativeNotificationItem`, `NativeNotificationReactive`,
  `NativeNotificationHostState`.
- Enums: `NativeNotificationType(Default, Info, Success, Warning, Error, Loading)`,
  `NativeNotificationPlacement(Top, TopLeft, TopRight, Bottom, BottomLeft, BottomRight)`.

#### Discrete API

- `rememberNativeDiscreteApi(includes)`
- `NativeDiscreteHost(api, modifier, config, messagePlacement, notificationPlacement, loadingBarModifier, loadingBarStyle, content)`
- API object fields: `message`, `notification`, `dialog`, `loadingBar`,
  `modal`.
- Enum: `NativeDiscreteApiType(Message, Dialog, Notification, LoadingBar, Modal)`.

#### Loading Bar

- `rememberNativeLoadingBarState()`
- `NativeLoadingBarProvider(modifier, state, containerModifier, loadingBarModifier, loadingBarStyle, content)`
- State methods include `start`, `update`, `finish`, `error`.
- Models: `NativeLoadingBarStyle`, `NativeLoadingBarState`.
- Enum: `NativeLoadingBarStatus(Idle, Starting, Finishing, Error)`.

#### Loading, Spin, Skeleton, Progress

- `NativeLoadingSpinner(modifier, size, color, strokeWidth, sweepAngle, durationMillis, scale, trackAlpha)`
- `NativeSpin(modifier, spinning, show, description, size, color, stroke, delayMillis, rotateIcon, strokeWidth, radius, scale, icon, descriptionContent, contentModifier, content)`
- `NativeSkeleton(modifier, text, round, circle, height, width, size, repeat, animated, sharp)`
- `NativeProgress(percentage, percentages, modifier, type, status, processing, showIndicator, indicatorPlacement, indicatorTextColor, unit, color, colors, gradient, gradients, railColor, railColors, height, borderRadius, fillBorderRadius, borderShape, fillShape, strokeWidth, viewBoxWidth, offsetDegree, gapDegree, gapOffsetDegree, circleGap, indicator)`
- Models: `NativeProgressGradient`.
- Enums: `NativeProgressType(Line, Circle, MultipleCircle, Dashboard)`,
  `NativeProgressStatus(Default, Success, Error, Warning, Info)`,
  `NativeProgressIndicatorPlacement(Outside, Inside)`.

#### Collapse And Collapse Transition

- `NativeCollapse(items, modifier, expandedNames, defaultExpandedNames, accordion, arrowPlacement, displayDirective, triggerAreas, arrow, header, headerExtra, onItemHeaderClick, onUpdateExpandedNames)`
- `NativeCollapse(modifier, expandedNames, defaultExpandedNames, accordion, arrowPlacement, displayDirective, triggerAreas, arrow, header, headerExtra, onItemHeaderClick, onUpdateExpandedNames, content)`
- `NativeCollapseTransition(show, collapsed, modifier, appear, durationMillis, keepMounted, content)`
- Models: `NativeCollapseItem`, `NativeCollapseHeaderClickInfo`,
  `NativeCollapseItemScope`, `NativeCollapseScope`.
- Enums: `NativeCollapseArrowPlacement(Left, Right)`,
  `NativeCollapseDisplayDirective(If, Show)`,
  `NativeCollapseTriggerArea(Main, Extra, Arrow)`.

#### Carousel

- `rememberNativeCarouselController()`
- `NativeCarousel(modifier, defaultIndex, currentIndex, onUpdateCurrentIndex, showArrow, dotType, dotPlacement, slidesPerView, spaceBetween, centeredSlides, direction, autoplay, intervalMillis, loop, effect, showDots, trigger, transitionDurationMillis, draggable, touchable, mousewheel, keyboard, prevSlideScale, nextSlideScale, controller, arrow, dots, content)`
- Content can be `List<NativeCarouselSlide>` or DSL content.
- Controller methods: `getCurrentIndex`, `to`, `prev`, `next`.
- Models: `NativeCarouselSlide`, `NativeCarouselState`.
- Enums: `NativeCarouselDirection(Horizontal, Vertical)`,
  `NativeCarouselDotType(Dot, Line)`,
  `NativeCarouselDotPlacement(Top, Bottom, Left, Right)`,
  `NativeCarouselEffect(Slide, Fade, Card, Custom)`,
  `NativeCarouselTrigger(Click, Hover)`.

#### Float Button

- `NativeFloatButton(modifier, width, height, left, right, top, bottom, shape, position, type, menuTrigger, showMenu, onUpdateShowMenu, onClick, description, descriptionContent, menu, content)`
- `NativeFloatButtonGroup(modifier, left, right, top, bottom, shape, position, content)`
- Models: `NativeFloatButtonPlacement`.
- Enums: `NativeFloatButtonShape(Circle, Square)`,
  `NativeFloatButtonType(Default, Primary)`,
  `NativeFloatButtonPosition(Relative, Absolute, Fixed)`,
  `NativeFloatButtonMenuTrigger(Hover, Click)`.

#### Marquee

- `NativeMarquee(text, modifier, autoFill, speed)`
- `NativeMarquee(modifier, autoFill, speed, content)`

### Utility Components

- `NativeElement(modifier, tag, content)`: lightweight element wrapper. `tag` is
  semantic metadata, not a DOM node.
- `NativeGlobalStyle(modifier, content)`: app-level style/content wrapper.
- `NativeSurface(modifier, padded, content)` and `NativeSection(title, subtitle, modifier, content)`: small NativeUI-styled surface helpers.

### Optional Resource Modules

#### nativexicons

- `NativeXIconRef(pack, name, resourcePath)` with `key = "$pack:$name"`.
- `NativeXIcons.all`, `NativeXIcons.packs`, `NativeXIcons[key]`.
- `rememberNativeXIconPainter(resourcePath, tint)`.
- `NativeXIcon(icon, modifier, size, tint, contentDescription)`.

#### nativetwemoji

- `NativeTwemojiRef(pack, name, resourcePath)` with `key = "$pack:$name"`.
- `NativeTwemoji.all`, `NativeTwemoji.packs`, `NativeTwemoji[key]`.
- `NativeTwemoji.codepoint(codepoint)`.
- `NativeTwemoji.resultStatus(code)` for `403`, `404`, `418`, `500`.
- `rememberNativeTwemojiPainter(resourcePath)`.
- `NativeTwemojiImage(twemoji, modifier, size, contentDescription)`.

## Known Compose Differences

- NativeUI is a Compose Desktop library, not a browser runtime.
- No component creates DOM nodes, CSS classes, CSS variables, HTML forms,
  anchors, teleport targets, or browser history.
- Use Compose `Modifier` for sizing, padding, scrolling, and layout.
- Use `NativeDesktopLinks.openExternalLink` for URLs.
- Use `NativeRouter` for in-app route display and navigation.
- Use popup/overlay components through their `show` state or controller/host
  state. Do not expect global DOM click handling.
- `Equation` is intentionally not part of v0.2.0.

## AI Checklist Before Emitting Code

1. Add `NativeTheme` or `NativeConfigProvider` at the root.
2. Import `components.*`, `core.*`, and `theme.*`.
3. Use the exact component name from this guide.
4. Use controlled state for business values.
5. Use controllers only when method-like behavior is needed.
6. Use enum values instead of strings.
7. Use slots as `@Composable` lambdas.
8. For external URLs, call `NativeDesktopLinks.openExternalLink`.
9. For narrow windows, keep explicit layouts responsive and use
   `NativeResponsiveMode.Off` only when fixed behavior is intentional.
10. Do not ask the user to download NativeUI source just to call the API.

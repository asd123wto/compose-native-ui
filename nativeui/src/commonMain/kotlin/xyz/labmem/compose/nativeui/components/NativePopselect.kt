@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativePopselectEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativePopselectMinWidth = 120.dp
private val NativePopselectMaxMeasuredWidth = 480.dp
private val NativePopselectOptionIconWidth = 18.dp
private val NativePopselectOptionIconGap = 8.dp
private val NativePopselectCheckmarkWidth = 20.dp

/**
 * @author ltty
 */
@Immutable
data class NativePopselectNodeProps(
    val modifier: Modifier = Modifier,
    val onClick: (() -> Unit)? = null,
    val onSecondaryClick: ((Offset) -> Unit)? = null,
)

private fun <T : Any> NativeTypedSelectOption<T>.toNativePopselectOption(): NativeSelectOption {
    return NativeSelectOption(
        label = label,
        value = nativeTypedSelectKey(value),
        disabled = disabled,
        icon = icon,
        tagColor = tagColor,
    )
}

private fun <T : Any> NativeTypedSelectEntry<T>.toNativePopselectEntry(): NativeSelectEntry {
    return when (this) {
        is NativeTypedSelectOption<T> -> toNativePopselectOption()
        is NativeTypedSelectGroupOption<T> -> NativeSelectGroupOption(
            key = key,
            label = label,
            children = children.map { it.toNativePopselectOption() },
        )
    }
}

private fun <T : Any> typedPopselectOptionMap(
    options: List<NativeTypedSelectEntry<T>>,
): Map<String, NativeTypedSelectOption<T>> {
    return buildMap {
        options.forEach { entry ->
            when (entry) {
                is NativeTypedSelectOption<T> -> put(nativeTypedSelectKey(entry.value), entry)
                is NativeTypedSelectGroupOption<T> -> entry.children.forEach { option ->
                    put(nativeTypedSelectKey(option.value), option)
                }
            }
        }
    }
}

@Composable
fun <T : Any> NativeTypedPopselect(
    options: List<NativeTypedSelectEntry<T>>,
    value: T?,
    onValueChange: ((T?) -> Unit)?,
    modifier: Modifier = Modifier,
    values: List<T> = emptyList(),
    onValuesChange: ((List<T>) -> Unit)? = null,
    multiple: Boolean = false,
    cancelable: Boolean = false,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativePopoverTrigger = NativePopoverTrigger.Hover,
    placement: NativePopoverPlacement = NativePopoverPlacement.Bottom,
    size: NativeSize = NativeSize.Medium,
    scrollable: Boolean = false,
    virtualScroll: Boolean = false,
    showCheckmark: Boolean = true,
    delayMillis: Int = 100,
    durationMillis: Int = 100,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    controller: NativePopoverController? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    onValueChangeWithOption: ((T?, NativeTypedSelectOption<T>?) -> Unit)? = null,
    onValuesChangeWithOptions: ((List<T>, List<NativeTypedSelectOption<T>>) -> Unit)? = null,
    renderLabel: (@Composable (NativeTypedSelectOption<T>, Boolean) -> Unit)? = null,
    nodeProps: ((NativeTypedSelectOption<T>) -> NativePopselectNodeProps)? = null,
    header: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    // Naive Popselect 支持 string / number 原始值；这里映射成稳定字符串 key 后复用普通 Popselect。
    val typedOptionMap = remember(options) { typedPopselectOptionMap(options) }
    val stringOptions = remember(options) { options.map { it.toNativePopselectEntry() } }
    val selectedKey = value?.let(::nativeTypedSelectKey)
    val selectedKeys = remember(values) { values.map(::nativeTypedSelectKey) }

    NativePopselect(
        options = stringOptions,
        value = selectedKey,
        onValueChange = onValueChange?.let { change ->
            { next -> change(next?.let { typedOptionMap[it]?.value }) }
        },
        modifier = modifier,
        values = selectedKeys,
        onValuesChange = onValuesChange?.let { change ->
            { next -> change(next.mapNotNull { typedOptionMap[it]?.value }) }
        },
        multiple = multiple,
        cancelable = cancelable,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        size = size,
        scrollable = scrollable,
        virtualScroll = virtualScroll,
        showCheckmark = showCheckmark,
        delayMillis = delayMillis,
        durationMillis = durationMillis,
        keepAliveOnHover = keepAliveOnHover,
        flip = flip,
        animated = animated,
        controller = controller,
        onUpdateShow = onUpdateShow,
        onClickOutside = onClickOutside,
        onValueChangeWithOption = { next, option ->
            onValueChangeWithOption?.invoke(
                next?.let { typedOptionMap[it]?.value },
                option?.let { typedOptionMap[it.value] },
            )
        },
        onValuesChangeWithOptions = { next, optionList ->
            onValuesChangeWithOptions?.invoke(
                next.mapNotNull { typedOptionMap[it]?.value },
                optionList.mapNotNull { typedOptionMap[it.value] },
            )
        },
        renderLabel = renderLabel?.let { typedRender ->
            { option, selected ->
                typedOptionMap[option.value]?.let { typedRender(it, selected) }
            }
        },
        nodeProps = nodeProps?.let { typedNodeProps ->
            { option ->
                typedOptionMap[option.value]?.let(typedNodeProps) ?: NativePopselectNodeProps()
            }
        },
        header = header,
        action = action,
        empty = empty,
        content = content,
    )
}

@Composable
fun NativePopselect(
    options: List<NativeSelectEntry>,
    value: String?,
    onValueChange: ((String?) -> Unit)?,
    modifier: Modifier = Modifier,
    values: List<String> = emptyList(),
    onValuesChange: ((List<String>) -> Unit)? = null,
    multiple: Boolean = false,
    cancelable: Boolean = false,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativePopoverTrigger = NativePopoverTrigger.Hover,
    placement: NativePopoverPlacement = NativePopoverPlacement.Bottom,
    size: NativeSize = NativeSize.Medium,
    scrollable: Boolean = false,
    virtualScroll: Boolean = false,
    showCheckmark: Boolean = true,
    delayMillis: Int = 100,
    durationMillis: Int = 100,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    controller: NativePopoverController? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    onValueChangeWithOption: ((String?, NativeSelectOption?) -> Unit)? = null,
    onValuesChangeWithOptions: ((List<String>, List<NativeSelectOption>) -> Unit)? = null,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)? = null,
    nodeProps: ((NativeSelectOption) -> NativePopselectNodeProps)? = null,
    header: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val popoverController = controller ?: rememberNativePopoverController()
    var syncSignal by remember { mutableIntStateOf(0) }
    val optionMap = remember(options) { popselectOptionMap(options) }

    fun requestSyncPosition() {
        syncSignal += 1
    }

    fun selectedOptions(nextValues: List<String>): List<NativeSelectOption> {
        return nextValues.mapNotNull { optionMap[it] }
    }

    fun closePopover() {
        onUpdateShow?.invoke(false)
        popoverController.setShow(false)
    }

    fun toggle(option: NativeSelectOption) {
        if (option.disabled) return
        if (multiple) {
            val nextValues = if (option.value in values) {
                values - option.value
            } else {
                values + option.value
            }
            onValuesChange?.invoke(nextValues)
            onValuesChangeWithOptions?.invoke(nextValues, selectedOptions(nextValues))
            requestSyncPosition()
            return
        }

        if (cancelable && value == option.value) {
            onValueChange?.invoke(null)
            onValueChangeWithOption?.invoke(null, null)
            requestSyncPosition()
            return
        }

        onValueChange?.invoke(option.value)
        onValueChangeWithOption?.invoke(option.value, option)
        requestSyncPosition()
        closePopover()
    }

    LaunchedEffect(syncSignal) {
        if (syncSignal == 0) return@LaunchedEffect
        withFrameNanos { }
        popoverController.syncPosition()
    }

    LaunchedEffect(options) {
        withFrameNanos { }
        popoverController.syncPosition()
    }

    NativePopover(
        modifier = modifier,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        delayMillis = delayMillis,
        durationMillis = durationMillis,
        keepAliveOnHover = keepAliveOnHover,
        flip = flip,
        animated = animated,
        contentPadding = PaddingValues(0.dp),
        controller = popoverController,
        onUpdateShow = onUpdateShow,
        onClickOutside = onClickOutside,
        popover = {
            NativePopselectPanel(
                options = options,
                value = value,
                values = values,
                multiple = multiple,
                size = size,
                scrollable = scrollable,
                virtualScroll = virtualScroll,
                showCheckmark = showCheckmark,
                renderLabel = renderLabel,
                nodeProps = nodeProps,
                header = header,
                action = action,
                empty = empty,
                onOptionSelect = ::toggle,
            )
        },
        content = content,
    )
}

private sealed interface NativePopselectMenuNode {
    data class Group(val key: String, val label: String) : NativePopselectMenuNode
    data class Option(val item: NativeSelectOption) : NativePopselectMenuNode
}

private fun popselectMenuNodeKey(node: NativePopselectMenuNode): String {
    return when (node) {
        is NativePopselectMenuNode.Group -> "group-${node.key}"
        is NativePopselectMenuNode.Option -> "option-${node.item.value}"
    }
}

private fun popselectMenuNodes(options: List<NativeSelectEntry>): List<NativePopselectMenuNode> {
    return buildList {
        options.forEach { entry ->
            when (entry) {
                is NativeSelectOption -> add(NativePopselectMenuNode.Option(entry))
                is NativeSelectGroupOption -> {
                    add(NativePopselectMenuNode.Group(entry.key, entry.label))
                    entry.children.forEach { add(NativePopselectMenuNode.Option(it)) }
                }
            }
        }
    }
}

private fun popselectOptionMap(options: List<NativeSelectEntry>): Map<String, NativeSelectOption> {
    return buildMap {
        options.forEach { entry ->
            when (entry) {
                is NativeSelectOption -> put(entry.value, entry)
                is NativeSelectGroupOption -> entry.children.forEach { put(it.value, it) }
            }
        }
    }
}

@Composable
private fun NativePopselectPanel(
    options: List<NativeSelectEntry>,
    value: String?,
    values: List<String>,
    multiple: Boolean,
    size: NativeSize,
    scrollable: Boolean,
    virtualScroll: Boolean,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    nodeProps: ((NativeSelectOption) -> NativePopselectNodeProps)?,
    header: (@Composable () -> Unit)?,
    action: (@Composable () -> Unit)?,
    empty: (@Composable () -> Unit)?,
    onOptionSelect: (NativeSelectOption) -> Unit,
) {
    val nodes = remember(options) { popselectMenuNodes(options) }
    val tokens = NativeThemeDefaults.semantic.select
    val inputTokens = NativeThemeDefaults.semantic.input
    val itemHeight = popselectItemHeight(size)
    val itemFontSize = popselectItemFontSize(size)
    val menuMaxHeight = itemHeight * tokens.menuMaxOptionCount + tokens.menuVerticalPadding * 2
    val selectedValues = if (multiple) values.toSet() else setOfNotNull(value)
    val useVirtualScroll = virtualScroll && renderLabel == null && header == null && action == null && empty == null
    val measuredVirtualWidth = rememberPopselectMenuWidth(
        nodes = nodes,
        itemFontSize = itemFontSize,
        showCheckmark = showCheckmark,
    )
    val panelModifier = if (useVirtualScroll) {
        Modifier
            .width(measuredVirtualWidth)
            .widthIn(min = NativePopselectMinWidth, max = NativePopselectMaxMeasuredWidth)
    } else {
        Modifier
            .width(IntrinsicSize.Max)
            .widthIn(min = NativePopselectMinWidth, max = NativePopselectMaxMeasuredWidth)
    }

    Column(modifier = panelModifier) {
        header?.let {
            NativePopselectSection(dividerAtBottom = true) {
                it()
            }
        }
        if (nodes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = tokens.menuOptionHorizontalPadding,
                        vertical = tokens.loadingPaddingVertical,
                    ),
            ) {
                if (empty != null) {
                    empty()
                } else {
                    NativeEmpty(
                        text = NativeThemeDefaults.locale.emptyDescription,
                        iconColor = tokens.emptyText,
                        textColor = tokens.emptyText,
                        verticalPadding = 4.dp,
                    )
                }
            }
        } else {
            NativePopselectMenu(
                nodes = nodes,
                selectedValues = selectedValues,
                itemHeight = itemHeight,
                itemFontSize = itemFontSize,
                maxHeight = menuMaxHeight,
                scrollable = scrollable,
                virtualScroll = useVirtualScroll,
                showCheckmark = showCheckmark,
                renderLabel = renderLabel,
                nodeProps = nodeProps,
                onOptionSelect = onOptionSelect,
            )
        }
        action?.let {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(inputTokens.border),
            )
            NativePopselectSection {
                it()
            }
        }
    }
}

@Composable
private fun NativePopselectSection(
    dividerAtBottom: Boolean = false,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.select
    val inputTokens = NativeThemeDefaults.semantic.input
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = tokens.headerActionPaddingHorizontal,
                    vertical = tokens.headerActionPaddingVertical,
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            content()
        }
        if (dividerAtBottom) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(inputTokens.border),
            )
        }
    }
}

@Composable
private fun NativePopselectMenu(
    nodes: List<NativePopselectMenuNode>,
    selectedValues: Set<String>,
    itemHeight: Dp,
    itemFontSize: TextUnit,
    maxHeight: Dp,
    scrollable: Boolean,
    virtualScroll: Boolean,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    nodeProps: ((NativeSelectOption) -> NativePopselectNodeProps)?,
    onOptionSelect: (NativeSelectOption) -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.select
    var menuHovered by remember { mutableStateOf(false) }
    if (virtualScroll) {
        val listState = rememberLazyListState()
        val menuHeight = (itemHeight * nodes.size.toFloat() + tokens.menuVerticalPadding * 2)
            .coerceAtMost(maxHeight)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(menuHeight)
                .nativeOnPointerEvent(PointerEventType.Enter) { menuHovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { menuHovered = false },
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().height(menuHeight),
                contentPadding = PaddingValues(
                    top = tokens.menuVerticalPadding,
                    bottom = tokens.menuVerticalPadding,
                ),
            ) {
                items(
                    items = nodes,
                    key = ::popselectMenuNodeKey,
                ) { node ->
                    NativePopselectMenuNode(
                        node = node,
                        selectedValues = selectedValues,
                        itemHeight = itemHeight,
                        itemFontSize = itemFontSize,
                        showCheckmark = showCheckmark,
                        renderLabel = renderLabel,
                        nodeProps = nodeProps,
                        onOptionSelect = onOptionSelect,
                    )
                }
            }
            if (scrollable) {
                NativeLazyVerticalScrollbar(
                    state = listState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight(),
                    visible = menuHovered,
                    itemSize = itemHeight,
                )
            }
        }
    } else {
        val scrollState = rememberScrollState()
        if (!scrollable) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = tokens.menuVerticalPadding),
            ) {
                nodes.forEach { node ->
                    NativePopselectMenuNode(
                        node = node,
                        selectedValues = selectedValues,
                        itemHeight = itemHeight,
                        itemFontSize = itemFontSize,
                        showCheckmark = showCheckmark,
                        renderLabel = renderLabel,
                        nodeProps = nodeProps,
                        onOptionSelect = onOptionSelect,
                    )
                }
            }
            return
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .nativeOnPointerEvent(PointerEventType.Enter) { menuHovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { menuHovered = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxHeight)
                    .padding(vertical = tokens.menuVerticalPadding)
                    .verticalScroll(scrollState),
            ) {
                nodes.forEach { node ->
                    NativePopselectMenuNode(
                        node = node,
                        selectedValues = selectedValues,
                        itemHeight = itemHeight,
                        itemFontSize = itemFontSize,
                        showCheckmark = showCheckmark,
                        renderLabel = renderLabel,
                        nodeProps = nodeProps,
                        onOptionSelect = onOptionSelect,
                    )
                }
            }
            NativeScrollStateVerticalScrollbar(
                state = scrollState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = 2.dp),
                visible = menuHovered,
            )
        }
    }
}

@Composable
private fun NativePopselectMenuNode(
    node: NativePopselectMenuNode,
    selectedValues: Set<String>,
    itemHeight: Dp,
    itemFontSize: TextUnit,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    nodeProps: ((NativeSelectOption) -> NativePopselectNodeProps)?,
    onOptionSelect: (NativeSelectOption) -> Unit,
) {
    when (node) {
        is NativePopselectMenuNode.Group -> {
            NativeInternalSelectGroupHeader(
                label = node.label,
                itemHeight = itemHeight,
                fontSize = itemFontSize,
            )
        }

        is NativePopselectMenuNode.Option -> {
            NativePopselectOptionRow(
                option = node.item,
                selected = node.item.value in selectedValues,
                itemHeight = itemHeight,
                itemFontSize = itemFontSize,
                showCheckmark = showCheckmark,
                renderLabel = renderLabel,
                nodeProps = nodeProps?.invoke(node.item),
                onSelect = { onOptionSelect(node.item) },
            )
        }
    }
}

@Composable
private fun NativePopselectOptionRow(
    option: NativeSelectOption,
    selected: Boolean,
    itemHeight: Dp,
    itemFontSize: TextUnit,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    nodeProps: NativePopselectNodeProps?,
    onSelect: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val disabled = option.disabled
    val textColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.optionDisabledText
            selected -> tokens.optionSelectedText
            else -> palette.text
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativePopselectEasing),
        label = "nativePopselectOptionText",
    )
    val rowModifier = (nodeProps?.modifier ?: Modifier)
        .nativeOnPointerEvent(PointerEventType.Press) { event ->
            if (!disabled && event.buttons.isSecondaryPressed) {
                nodeProps?.onSecondaryClick?.invoke(event.changes.firstOrNull()?.position ?: Offset.Zero)
            }
        }

    NativeInternalSelectOptionRow(
        disabled = disabled,
        pending = false,
        itemHeight = itemHeight,
        modifier = rowModifier,
        contentPaddingEnd = if (showCheckmark) {
            tokens.menuOptionHorizontalPadding + tokens.menuOptionCheckExtraWidth
        } else {
            tokens.menuOptionHorizontalPadding
        },
        onPending = {},
        onClick = {
            nodeProps?.onClick?.invoke()
            onSelect()
        },
    ) {
        if (renderLabel != null) {
            Box(modifier = Modifier.weight(1f)) {
                renderLabel(option, selected)
            }
        } else {
            option.icon?.let { icon ->
                Box(
                    modifier = Modifier
                        .padding(end = NativePopselectOptionIconGap)
                        .size(NativePopselectOptionIconWidth),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
            }
            Text(
                text = option.label,
                color = textColor,
                fontSize = itemFontSize,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (showCheckmark) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .width(NativePopselectCheckmarkWidth),
                contentAlignment = Alignment.CenterEnd,
            ) {
                NativePopselectCheckmarkGlyph(
                    visible = selected,
                    color = if (disabled) tokens.optionDisabledText else tokens.optionSelectedText,
                )
            }
        }
    }
}

@Composable
private fun NativePopselectCheckmarkGlyph(
    visible: Boolean,
    color: Color,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativePopselectEasing),
        label = "nativePopselectCheckAlpha",
    )
    Canvas(modifier = Modifier.size(16.dp)) {
        drawLine(
            color = color.copy(alpha = color.alpha * alpha),
            start = Offset(size.width * 0.18f, size.height * 0.56f),
            end = Offset(size.width * 0.42f, size.height * 0.78f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color.copy(alpha = color.alpha * alpha),
            start = Offset(size.width * 0.42f, size.height * 0.78f),
            end = Offset(size.width * 0.84f, size.height * 0.22f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun rememberPopselectMenuWidth(
    nodes: List<NativePopselectMenuNode>,
    itemFontSize: TextUnit,
    showCheckmark: Boolean,
): Dp {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.select
    val measuredTextWidthPx = remember(nodes, itemFontSize) {
        nodes.maxOfOrNull { node ->
            val text = when (node) {
                is NativePopselectMenuNode.Group -> node.label
                is NativePopselectMenuNode.Option -> node.item.label
            }
            val weight = if (node is NativePopselectMenuNode.Group) FontWeight.Medium else FontWeight.Normal
            textMeasurer.measure(
                text = AnnotatedString(text),
                style = TextStyle(fontSize = itemFontSize, fontWeight = weight),
                maxLines = 1,
            ).size.width
        } ?: 0
    }
    val hasIcon = nodes.any { node -> node is NativePopselectMenuNode.Option && node.item.icon != null }
    val extraWidth = tokens.menuOptionBackgroundInset * 2 +
        tokens.menuOptionHorizontalPadding * 2 +
        if (showCheckmark) {
            tokens.menuOptionCheckExtraWidth + NativePopselectCheckmarkWidth
        } else {
            0.dp
        } +
        if (hasIcon) NativePopselectOptionIconWidth + NativePopselectOptionIconGap else 0.dp
    val measured = with(density) { measuredTextWidthPx.toDp() } + extraWidth
    return measured.coerceIn(NativePopselectMinWidth, NativePopselectMaxMeasuredWidth)
}

@Composable
private fun popselectItemHeight(size: NativeSize): Dp {
    val metrics = NativeThemeDefaults.metrics
    return when (size) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
}

@Composable
private fun popselectItemFontSize(size: NativeSize): TextUnit {
    val tokens = NativeThemeDefaults.semantic.select
    return when (size) {
        NativeSize.Tiny -> tokens.menuFontSizeTiny
        NativeSize.Small -> tokens.menuFontSizeSmall
        NativeSize.Medium -> tokens.menuFontSizeMedium
        NativeSize.Large -> tokens.menuFontSizeLarge
    }
}

package xyz.labmem.nativeui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import xyz.labmem.nativeui.core.NativeFieldSlots
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import kotlin.math.max

private val NativeAutoCompleteEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeAutoCompleteEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)

sealed interface NativeAutoCompleteEntry

data class NativeAutoCompleteOption(
    val label: String,
    val value: String = label,
    val disabled: Boolean = false,
) : NativeAutoCompleteEntry

data class NativeAutoCompleteGroupOption(
    val key: String,
    val label: String,
    val children: List<NativeAutoCompleteOption>,
) : NativeAutoCompleteEntry

enum class NativeAutoCompletePlacement {
    TopStart,
    Top,
    TopEnd,
    RightStart,
    Right,
    RightEnd,
    BottomStart,
    Bottom,
    BottomEnd,
    LeftStart,
    Left,
    LeftEnd,
}

private fun autoCompleteMenuTransformOrigin(placement: NativeAutoCompletePlacement): TransformOrigin {
    return when (placement) {
        NativeAutoCompletePlacement.BottomStart -> TransformOrigin(0f, 0f)
        NativeAutoCompletePlacement.Bottom -> TransformOrigin(0.5f, 0f)
        NativeAutoCompletePlacement.BottomEnd -> TransformOrigin(1f, 0f)
        NativeAutoCompletePlacement.TopStart -> TransformOrigin(0f, 1f)
        NativeAutoCompletePlacement.Top -> TransformOrigin(0.5f, 1f)
        NativeAutoCompletePlacement.TopEnd -> TransformOrigin(1f, 1f)
        NativeAutoCompletePlacement.RightStart -> TransformOrigin(0f, 0f)
        NativeAutoCompletePlacement.Right -> TransformOrigin(0f, 0.5f)
        NativeAutoCompletePlacement.RightEnd -> TransformOrigin(0f, 1f)
        NativeAutoCompletePlacement.LeftStart -> TransformOrigin(1f, 0f)
        NativeAutoCompletePlacement.Left -> TransformOrigin(1f, 0.5f)
        NativeAutoCompletePlacement.LeftEnd -> TransformOrigin(1f, 1f)
    }
}

@Stable
class NativeAutoCompleteController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
}

@Composable
fun rememberNativeAutoCompleteController(): NativeAutoCompleteController = remember { NativeAutoCompleteController() }

data class NativeAutoCompleteInputScope(
    val value: String?,
    val handleInput: (String) -> Unit,
    val handleFocus: () -> Unit,
    val handleBlur: () -> Unit,
    val handleKeyDown: (Key) -> Boolean,
    val size: NativeSize,
    val status: NativeStatus,
    val disabled: Boolean,
)

private sealed interface NativeAutoCompleteMenuNode {
    data class Group(val key: String, val label: String) : NativeAutoCompleteMenuNode
    data class Option(val item: NativeAutoCompleteOption) : NativeAutoCompleteMenuNode
}

private fun nativeAutoCompleteMenuNodeKey(node: NativeAutoCompleteMenuNode): String {
    return when (node) {
        is NativeAutoCompleteMenuNode.Group -> "group-${node.key}"
        is NativeAutoCompleteMenuNode.Option -> "option-${node.item.value}"
    }
}

private data class NativeAutoCompletePendingTarget(
    val key: String,
    val option: NativeAutoCompleteOption,
)

private data class NativeAutoCompletePopupPositionProvider(
    val placement: NativeAutoCompletePlacement,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val preferredHorizontal = when (placement) {
            NativeAutoCompletePlacement.TopStart,
            NativeAutoCompletePlacement.BottomStart -> anchorBounds.left
            NativeAutoCompletePlacement.Top,
            NativeAutoCompletePlacement.Bottom -> anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
            NativeAutoCompletePlacement.TopEnd,
            NativeAutoCompletePlacement.BottomEnd -> anchorBounds.right - popupContentSize.width
            NativeAutoCompletePlacement.RightStart,
            NativeAutoCompletePlacement.Right,
            NativeAutoCompletePlacement.RightEnd -> anchorBounds.right + gapPx
            NativeAutoCompletePlacement.LeftStart,
            NativeAutoCompletePlacement.Left,
            NativeAutoCompletePlacement.LeftEnd -> anchorBounds.left - popupContentSize.width - gapPx
        }
        val preferredVertical = when (placement) {
            NativeAutoCompletePlacement.TopStart,
            NativeAutoCompletePlacement.Top,
            NativeAutoCompletePlacement.TopEnd -> anchorBounds.top - popupContentSize.height - gapPx
            NativeAutoCompletePlacement.BottomStart,
            NativeAutoCompletePlacement.Bottom,
            NativeAutoCompletePlacement.BottomEnd -> anchorBounds.bottom + gapPx
            NativeAutoCompletePlacement.LeftStart,
            NativeAutoCompletePlacement.RightStart -> anchorBounds.top
            NativeAutoCompletePlacement.Left,
            NativeAutoCompletePlacement.Right -> anchorBounds.top + (anchorBounds.height - popupContentSize.height) / 2
            NativeAutoCompletePlacement.LeftEnd,
            NativeAutoCompletePlacement.RightEnd -> anchorBounds.bottom - popupContentSize.height
        }
        val flippedVertical = when (placement) {
            NativeAutoCompletePlacement.TopStart,
            NativeAutoCompletePlacement.Top,
            NativeAutoCompletePlacement.TopEnd -> anchorBounds.bottom + gapPx
            NativeAutoCompletePlacement.BottomStart,
            NativeAutoCompletePlacement.Bottom,
            NativeAutoCompletePlacement.BottomEnd -> anchorBounds.top - popupContentSize.height - gapPx
            else -> preferredVertical
        }
        val flippedHorizontal = when (placement) {
            NativeAutoCompletePlacement.LeftStart,
            NativeAutoCompletePlacement.Left,
            NativeAutoCompletePlacement.LeftEnd -> anchorBounds.right + gapPx
            NativeAutoCompletePlacement.RightStart,
            NativeAutoCompletePlacement.Right,
            NativeAutoCompletePlacement.RightEnd -> anchorBounds.left - popupContentSize.width - gapPx
            else -> preferredHorizontal
        }
        val horizontalFits = preferredHorizontal >= marginPx &&
            preferredHorizontal + popupContentSize.width <= windowSize.width - marginPx
        val verticalFits = preferredVertical >= marginPx &&
            preferredVertical + popupContentSize.height <= windowSize.height - marginPx
        val horizontal = if (horizontalFits) preferredHorizontal else flippedHorizontal
        val vertical = if (verticalFits) preferredVertical else flippedVertical
        val maxX = (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx)
        val maxY = (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx)
        return IntOffset(
            x = horizontal.coerceIn(marginPx, maxX),
            y = vertical.coerceIn(marginPx, maxY),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeAutoComplete(
    value: String?,
    onValueChange: (String?) -> Unit,
    options: List<NativeAutoCompleteEntry>,
    modifier: Modifier = Modifier,
    append: Boolean = false,
    blurAfterSelect: Boolean = false,
    clearAfterSelect: Boolean = false,
    bordered: Boolean? = null,
    clearable: Boolean? = null,
    disabled: Boolean? = null,
    loading: Boolean? = null,
    placeholder: String? = null,
    placement: NativeAutoCompletePlacement = NativeAutoCompletePlacement.BottomStart,
    getShow: ((String) -> Boolean)? = null,
    showEmpty: Boolean = false,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    zIndex: Float = 0f,
    menuMaxHeight: Dp = 320.dp,
    onSelect: ((String) -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    renderLabel: (@Composable (NativeAutoCompleteOption, Boolean) -> Unit)? = null,
    renderOption: (@Composable (NativeAutoCompleteOption, Boolean, () -> Unit) -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    input: (@Composable (NativeAutoCompleteInputScope) -> Unit)? = null,
    controller: NativeAutoCompleteController? = null,
) {
    val inputDefaults = NativeThemeDefaults.componentDefaults.input
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
        defaultSize = inputDefaults?.size ?: NativeSize.Medium,
    )
    val inputController = rememberNativeInputController()
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.select
    val locale = NativeThemeDefaults.locale
    val density = androidx.compose.ui.platform.LocalDensity.current
    var widthPx by remember { mutableStateOf(0) }
    var canBeActivated by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    var menuMounted by remember { mutableStateOf(false) }
    var menuAnimatingIn by remember { mutableStateOf(false) }
    var pendingKey by remember { mutableStateOf<String?>(null) }
    var pendingScrollSignal by remember { mutableLongStateOf(0L) }
    val displayValue = value.orEmpty()
    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = formFieldState.size
    val resolvedStatus = formFieldState.status
    val resolvedBordered = bordered ?: inputDefaults?.bordered ?: true
    val resolvedClearable = clearable ?: inputDefaults?.clearable ?: false

    val nodes = remember(options) {
        buildList {
            options.forEach { entry ->
                when (entry) {
                    is NativeAutoCompleteOption -> add(NativeAutoCompleteMenuNode.Option(entry))
                    is NativeAutoCompleteGroupOption -> {
                        add(NativeAutoCompleteMenuNode.Group(entry.key, entry.label))
                        entry.children.forEach { add(NativeAutoCompleteMenuNode.Option(it)) }
                    }
                }
            }
        }
    }
    val pendingTargets = remember(nodes) {
        nodes.mapNotNull { node ->
            (node as? NativeAutoCompleteMenuNode.Option)
                ?.item
                ?.takeUnless { it.disabled }
                ?.let { NativeAutoCompletePendingTarget("option-${it.value}", it) }
        }
    }
    val shouldShowByValue = getShow?.invoke(displayValue) ?: displayValue.isNotEmpty()
    val expanded = !resolvedDisabled && canBeActivated && focused && shouldShowByValue && (showEmpty || nodes.isNotEmpty())
    val menuPositionProvider = remember(placement) {
        NativeAutoCompletePopupPositionProvider(placement = placement, gapPx = 4, marginPx = 8)
    }
    // Naive UI AutoComplete passes size="medium" to NInternalSelectMenu even when the input size changes.
    val optionHeight = metrics.heightMedium
    val menuFontSize = tokens.menuFontSizeMedium
    val menuMaxHeightResolved = menuMaxHeight.coerceAtMost(optionHeight * tokens.menuMaxOptionCount + tokens.menuVerticalPadding * 2)

    fun defaultPendingKey(): String? = pendingTargets.firstOrNull()?.key

    LaunchedEffect(expanded, nodes) {
        if (expanded) {
            pendingKey = pendingKey?.takeIf { key -> pendingTargets.any { it.key == key } } ?: defaultPendingKey()
            if (pendingKey != null) pendingScrollSignal += 1
        } else {
            pendingKey = null
        }
    }
    LaunchedEffect(expanded) {
        if (expanded) {
            menuMounted = true
            withFrameNanos { }
            menuAnimatingIn = true
        } else {
            menuAnimatingIn = false
            delay(motion.durationFast.toLong())
            if (!expanded) menuMounted = false
        }
    }
    SideEffect {
        controller?.focusAction = { if (!resolvedDisabled) inputController.focus() }
        controller?.blurAction = { inputController.blur() }
    }
    DisposableEffect(controller) {
        onDispose {
            controller?.focusAction = null
            controller?.blurAction = null
        }
    }

    fun handleInput(next: String) {
        canBeActivated = true
        onValueChange(next)
        formFieldState.triggerInput()
    }

    fun handleFocus() {
        focused = true
        canBeActivated = true
        onFocus?.invoke()
        formFieldState.triggerFocus()
    }

    fun handleBlur() {
        focused = false
        canBeActivated = false
        onBlur?.invoke()
        formFieldState.triggerBlur()
    }

    fun select(option: NativeAutoCompleteOption) {
        if (option.disabled) return
        onSelect?.invoke(option.value)
        when {
            clearAfterSelect -> onValueChange(null)
            append -> onValueChange(displayValue + option.label)
            else -> onValueChange(option.label)
        }
        formFieldState.triggerInput()
        formFieldState.triggerChange()
        canBeActivated = false
        if (blurAfterSelect) inputController.blur()
    }

    fun movePending(offset: Int): Boolean {
        if (!expanded || pendingTargets.isEmpty()) return false
        val currentIndex = pendingTargets.indexOfFirst { it.key == pendingKey }
        val nextIndex = if (currentIndex == -1) {
            if (offset >= 0) 0 else pendingTargets.lastIndex
        } else {
            (currentIndex + offset).floorMod(pendingTargets.size)
        }
        pendingKey = pendingTargets[nextIndex].key
        pendingScrollSignal += 1
        return true
    }

    fun selectPending(): Boolean {
        val option = pendingTargets.firstOrNull { it.key == pendingKey }?.option ?: return false
        select(option)
        return true
    }

    fun handleMenuKey(key: Key): Boolean {
        return when (key) {
            Key.DirectionDown -> movePending(1)
            Key.DirectionUp -> movePending(-1)
            Key.Enter, Key.NumPadEnter -> {
                if (expanded) selectPending() else false
            }
            Key.Escape -> {
                if (expanded) {
                    canBeActivated = false
                    true
                } else {
                    false
                }
            }
            else -> false
        }
    }

    Box(
        modifier = modifier.onSizeChanged { widthPx = it.width },
    ) {
        if (input != null) {
            NativeFormIsolatedContent {
                input(
                    NativeAutoCompleteInputScope(
                        value = value,
                        handleInput = ::handleInput,
                        handleFocus = ::handleFocus,
                        handleBlur = ::handleBlur,
                        handleKeyDown = ::handleMenuKey,
                        size = resolvedSize,
                        status = resolvedStatus,
                        disabled = resolvedDisabled,
                    ),
                )
            }
        } else {
            NativeFormIsolatedContent {
                NativeTextField(
                    value = displayValue,
                    onValueChange = ::handleInput,
                    placeholder = placeholder ?: locale.inputPlaceholder,
                    size = resolvedSize,
                    status = resolvedStatus,
                    disabled = resolvedDisabled,
                    bordered = resolvedBordered,
                    clearable = resolvedClearable,
                    loading = loading,
                    onClear = {
                        onValueChange(null)
                        canBeActivated = false
                        formFieldState.triggerInput()
                        formFieldState.triggerChange()
                    },
                    onFocus = ::handleFocus,
                    onBlur = ::handleBlur,
                    onKeyDown = ::handleMenuKey,
                    slots = NativeFieldSlots(prefix = prefix, suffix = suffix),
                    controller = inputController,
                )
            }
        }

        if (menuMounted) {
            val width = with(density) { max(widthPx, 1).toDp() }
            val menuShape = RoundedCornerShape(metrics.radiusSmall)
            val transformOrigin = autoCompleteMenuTransformOrigin(placement)
            val menuProgress by animateFloatAsState(
                targetValue = if (menuAnimatingIn) 1f else 0f,
                animationSpec = tween(motion.durationFast, easing = if (menuAnimatingIn) NativeAutoCompleteEaseOut else NativeAutoCompleteEaseIn),
                label = "nativeAutoCompleteMenuProgress",
            )
            val menuScale = 0.9f + 0.1f * menuProgress
            key(placement) {
                Popup(
                    popupPositionProvider = menuPositionProvider,
                    onDismissRequest = { canBeActivated = false },
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = false,
                        dismissOnClickOutside = true,
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .zIndex(zIndex)
                            .width(width)
                            .graphicsLayer {
                                alpha = menuProgress
                                scaleX = menuScale
                                scaleY = menuScale
                                this.transformOrigin = transformOrigin
                                shape = menuShape
                                clip = false
                                shadowElevation = 8.dp.toPx()
                            },
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(tokens.menuBackground, menuShape)
                                .border(1.dp, tokens.menuBorder, menuShape),
                        ) {
                            if (nodes.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = tokens.menuOptionHorizontalPadding,
                                            vertical = tokens.loadingPaddingVertical,
                                        ),
                                ) {
                                    if (empty != null) empty() else NativeAutoCompleteEmptyState(locale.emptyDescription)
                                }
                            } else {
                                NativeAutoCompleteMenu(
                                    nodes = nodes,
                                    pendingKey = pendingKey,
                                    pendingScrollSignal = pendingScrollSignal,
                                    itemHeight = optionHeight,
                                    itemFontSize = menuFontSize,
                                    maxHeight = menuMaxHeightResolved,
                                    renderLabel = renderLabel,
                                    renderOption = renderOption,
                                    onPendingChange = { pendingKey = it },
                                    onOptionSelect = { select(it) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeAutoCompleteMenu(
    nodes: List<NativeAutoCompleteMenuNode>,
    pendingKey: String?,
    pendingScrollSignal: Long,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    maxHeight: Dp,
    renderLabel: (@Composable (NativeAutoCompleteOption, Boolean) -> Unit)?,
    renderOption: (@Composable (NativeAutoCompleteOption, Boolean, () -> Unit) -> Unit)?,
    onPendingChange: (String) -> Unit,
    onOptionSelect: (NativeAutoCompleteOption) -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.select
    val listState = rememberLazyListState()
    val menuHeight = (itemHeight * nodes.size.toFloat() + tokens.menuVerticalPadding * 2).coerceAtMost(maxHeight)
    LaunchedEffect(nodes, pendingScrollSignal) {
        val targetIndex = nodes.indexOfFirst { nativeAutoCompleteMenuNodeKey(it) == pendingKey }
        if (targetIndex >= 0) listState.scrollToItem(targetIndex)
    }
    var listHovered by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(menuHeight)
            .onPointerEvent(PointerEventType.Enter) { listHovered = true }
            .onPointerEvent(PointerEventType.Exit) { listHovered = false },
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(menuHeight)
                .padding(
                    top = tokens.menuVerticalPadding,
                    bottom = tokens.menuVerticalPadding,
                ),
        ) {
            items(
                items = nodes,
                key = { nativeAutoCompleteMenuNodeKey(it) },
            ) { node ->
                when (node) {
                    is NativeAutoCompleteMenuNode.Group -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = itemHeight)
                                .padding(horizontal = tokens.menuOptionHorizontalPadding),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = node.label,
                                color = tokens.groupText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    is NativeAutoCompleteMenuNode.Option -> {
                        val key = "option-${node.item.value}"
                        NativeAutoCompleteOptionRow(
                            option = node.item,
                            pending = key == pendingKey,
                            itemHeight = itemHeight,
                            itemFontSize = itemFontSize,
                            renderLabel = renderLabel,
                            renderOption = renderOption,
                            onPending = { onPendingChange(key) },
                            onSelect = { onOptionSelect(node.item) },
                        )
                    }
                }
            }
        }
        NativeLazyVerticalScrollbar(
            state = listState,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(),
            visible = listHovered,
            itemSize = itemHeight,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeAutoCompleteOptionRow(
    option: NativeAutoCompleteOption,
    pending: Boolean,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    renderLabel: (@Composable (NativeAutoCompleteOption, Boolean) -> Unit)?,
    renderOption: (@Composable (NativeAutoCompleteOption, Boolean, () -> Unit) -> Unit)?,
    onPending: () -> Unit,
    onSelect: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val interactionSource = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    val background = when {
        option.disabled -> Color.Transparent
        hovered || pending -> tokens.optionHover
        else -> Color.Transparent
    }
    val textColor = when {
        option.disabled -> tokens.optionDisabledText
        else -> palette.text
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = itemHeight)
            .onPointerEvent(PointerEventType.Enter) {
                if (!option.disabled) {
                    hovered = true
                    onPending()
                }
            }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .padding(horizontal = tokens.menuOptionBackgroundInset)
            .background(background, RoundedCornerShape(4.dp))
            .pointerHoverIcon(if (option.disabled) PointerIcon.Default else PointerIcon.Hand)
            .clickable(
                enabled = !option.disabled,
                indication = null,
                interactionSource = interactionSource,
            ) { onSelect() }
            .padding(horizontal = tokens.menuOptionHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            renderOption != null -> Box(modifier = Modifier.weight(1f)) { renderOption(option, false, onSelect) }
            renderLabel != null -> Box(modifier = Modifier.weight(1f)) { renderLabel(option, false) }
            else -> Text(
                text = option.label,
                color = textColor,
                fontSize = itemFontSize,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun NativeAutoCompleteEmptyState(text: String) {
    val tokens = NativeThemeDefaults.semantic.select
    val iconColor = tokens.emptyText
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Canvas(modifier = Modifier.width(38.dp).height(30.dp)) {
            val stroke = 2.dp.toPx()
            val tray = Path().apply {
                moveTo(size.width * 0.18f, size.height * 0.38f)
                lineTo(size.width * 0.34f, size.height * 0.38f)
                cubicTo(
                    size.width * 0.39f,
                    size.height * 0.38f,
                    size.width * 0.42f,
                    size.height * 0.5f,
                    size.width * 0.5f,
                    size.height * 0.5f,
                )
                cubicTo(
                    size.width * 0.58f,
                    size.height * 0.5f,
                    size.width * 0.61f,
                    size.height * 0.38f,
                    size.width * 0.66f,
                    size.height * 0.38f,
                )
                lineTo(size.width * 0.82f, size.height * 0.38f)
                lineTo(size.width * 0.76f, size.height * 0.82f)
                lineTo(size.width * 0.24f, size.height * 0.82f)
                close()
            }
            drawPath(
                path = tray,
                color = iconColor,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawCircle(
                color = iconColor,
                radius = size.minDimension * 0.16f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.2f),
            )
            drawLine(
                color = tokens.menuBackground,
                start = androidx.compose.ui.geometry.Offset(size.width * 0.72f, size.height * 0.14f),
                end = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.26f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tokens.menuBackground,
                start = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.14f),
                end = androidx.compose.ui.geometry.Offset(size.width * 0.72f, size.height * 0.26f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
        Text(text = text, color = tokens.emptyText, fontSize = 14.sp)
    }
}

private fun Int.floorMod(divisor: Int): Int {
    if (divisor <= 0) return 0
    val result = this % divisor
    return if (result < 0) result + divisor else result
}

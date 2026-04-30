package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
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
)

private sealed interface NativeAutoCompleteMenuNode {
    data class Group(val key: String, val label: String) : NativeAutoCompleteMenuNode
    data class Option(val item: NativeAutoCompleteOption) : NativeAutoCompleteMenuNode
}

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
    loading: Boolean = false,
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
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.select
    val locale = NativeThemeDefaults.locale
    val density = androidx.compose.ui.platform.LocalDensity.current
    var widthPx by remember { mutableIntStateOf(0) }
    var canBeActivated by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    var pendingIndex by remember { mutableIntStateOf(0) }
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
    val selectableOptions = remember(nodes) {
        nodes.mapNotNull { node ->
            (node as? NativeAutoCompleteMenuNode.Option)?.item?.takeUnless { it.disabled }
        }
    }
    val shouldShowByValue = getShow?.invoke(displayValue) ?: displayValue.isNotEmpty()
    val expanded = !resolvedDisabled && canBeActivated && focused && shouldShowByValue && (showEmpty || nodes.isNotEmpty())
    val menuPositionProvider = remember(placement) {
        NativeAutoCompletePopupPositionProvider(placement = placement, gapPx = 6, marginPx = 8)
    }

    LaunchedEffect(expanded, selectableOptions) {
        if (expanded) pendingIndex = selectableOptions.indexOfFirst { !it.disabled }.coerceAtLeast(0)
    }
    LaunchedEffect(controller, resolvedDisabled) {
        controller?.focusAction = { if (!resolvedDisabled) inputController.focus() }
        controller?.blurAction = { inputController.blur() }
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
        if (!expanded || selectableOptions.isEmpty()) return false
        pendingIndex = (pendingIndex + offset).floorMod(selectableOptions.size)
        return true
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
                    onKeyDown = { key ->
                        when (key) {
                            Key.DirectionDown -> movePending(1)
                            Key.DirectionUp -> movePending(-1)
                            Key.Enter, Key.NumPadEnter -> {
                                val option = selectableOptions.getOrNull(pendingIndex)
                                if (expanded && option != null) {
                                    select(option)
                                    true
                                } else {
                                    false
                                }
                            }
                            else -> false
                        }
                    },
                    slots = NativeFieldSlots(prefix = prefix, suffix = suffix),
                    controller = inputController,
                )
            }
        }

        if (expanded) {
            val width = with(density) { max(widthPx, 1).toDp() }
            val menuShape = RoundedCornerShape(metrics.radiusMedium)
            val transformOrigin = autoCompleteMenuTransformOrigin(placement)
            key(placement) {
                Popup(
                    popupPositionProvider = menuPositionProvider,
                    onDismissRequest = {
                        canBeActivated = false
                    },
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = false,
                        dismissOnClickOutside = true,
                    ),
                ) {
                    val menuVisibleState = remember { MutableTransitionState(false) }
                    menuVisibleState.targetState = true
                    AnimatedVisibility(
                        visibleState = menuVisibleState,
                        enter = fadeIn(tween(motion.durationFast, easing = NativeAutoCompleteEaseOut)) +
                            scaleIn(
                                animationSpec = tween(motion.durationFast, easing = NativeAutoCompleteEaseOut),
                                initialScale = 0.98f,
                                transformOrigin = transformOrigin,
                            ),
                        exit = fadeOut(tween(motion.durationFast, easing = NativeAutoCompleteEaseIn)) +
                            scaleOut(
                                animationSpec = tween(motion.durationFast, easing = NativeAutoCompleteEaseIn),
                                targetScale = 0.94f,
                                transformOrigin = transformOrigin,
                            ),
                    ) {
                        Box(
                            modifier = Modifier
                                .zIndex(zIndex)
                                .width(width)
                                .shadow(elevation = 7.dp, shape = menuShape, clip = false),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(tokens.menuBackground, menuShape)
                                    .border(1.dp, tokens.menuBorder, menuShape)
                                    .padding(vertical = 6.dp),
                            ) {
                        if (nodes.isEmpty() && !loading) {
                            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp)) {
                            if (empty != null) empty() else Text(locale.emptyDescription, color = tokens.emptyText, fontSize = 12.sp)
                            }
                        } else {
                            val listState = rememberLazyListState()
                            val showScrollbar = listState.canScrollBackward || listState.canScrollForward
                            var listHovered by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = menuMaxHeight)
                                    .onPointerEvent(PointerEventType.Enter) { listHovered = true }
                                    .onPointerEvent(PointerEventType.Exit) { listHovered = false },
                            ) {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = menuMaxHeight)
                                        .padding(end = if (showScrollbar) 8.dp else 0.dp),
                                ) {
                                    items(
                                        items = nodes,
                                        key = { node ->
                                            when (node) {
                                                is NativeAutoCompleteMenuNode.Group -> "group-${node.key}"
                                                is NativeAutoCompleteMenuNode.Option -> "option-${node.item.value}"
                                            }
                                        },
                                    ) { node ->
                                        when (node) {
                                            is NativeAutoCompleteMenuNode.Group -> {
                                                Text(
                                                    text = node.label,
                                                    color = tokens.groupText,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                                )
                                            }
                                            is NativeAutoCompleteMenuNode.Option -> {
                                                val optionIndex = selectableOptions.indexOfFirst { it.value == node.item.value }
                                                NativeAutoCompleteOptionRow(
                                                    option = node.item,
                                                    selected = node.item.value == value,
                                                    pending = optionIndex == pendingIndex,
                                                    renderLabel = renderLabel,
                                                    renderOption = renderOption,
                                                    onSelect = { select(node.item) },
                                                )
                                            }
                                        }
                                    }
                                }
                                if (showScrollbar) {
                                    NativeLazyVerticalScrollbar(
                                        state = listState,
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .fillMaxHeight()
                                            .padding(vertical = 2.dp),
                                        visible = listHovered,
                                    )
                                }
                            }
                        }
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
private fun NativeAutoCompleteOptionRow(
    option: NativeAutoCompleteOption,
    selected: Boolean,
    pending: Boolean,
    renderLabel: (@Composable (NativeAutoCompleteOption, Boolean) -> Unit)?,
    renderOption: (@Composable (NativeAutoCompleteOption, Boolean, () -> Unit) -> Unit)?,
    onSelect: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val interactionSource = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    val background = when {
        option.disabled -> Color.Transparent
        selected -> tokens.optionSelectedBackground
        hovered || pending -> tokens.optionHover
        else -> Color.Transparent
    }
    val textColor = when {
        option.disabled -> tokens.optionDisabledText
        selected -> tokens.optionSelectedText
        else -> palette.text
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .heightIn(min = 34.dp)
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .background(background, RoundedCornerShape(4.dp))
            .pointerHoverIcon(if (option.disabled) PointerIcon.Default else PointerIcon.Hand)
            .clickable(
                enabled = !option.disabled,
                indication = null,
                interactionSource = interactionSource,
            ) { onSelect() }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            renderOption != null -> renderOption(option, selected, onSelect)
            renderLabel != null -> renderLabel(option, selected)
            else -> Text(
                text = option.label,
                color = textColor,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun Int.floorMod(divisor: Int): Int {
    if (divisor <= 0) return 0
    val result = this % divisor
    return if (result < 0) result + divisor else result
}

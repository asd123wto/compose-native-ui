@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.input.TextFieldValue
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
import kotlin.math.max
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeMentionEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeMentionEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeMentionInputEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

data class NativeMentionOption(
    val value: String,
    val label: String = value,
    val disabled: Boolean = false,
    val render: (@Composable (NativeMentionRenderState) -> Unit)? = null,
)

data class NativeMentionAutosize(
    val minRows: Int? = null,
    val maxRows: Int? = null,
)

data class NativeMentionFocusEvent(
    val value: String,
    val type: NativeMentionType,
)

data class NativeMentionRenderState(
    val option: NativeMentionOption,
    val highlighted: Boolean,
    val onSelect: () -> Unit,
)

data class NativeMentionMenuScrollConfig(
    val enabled: Boolean = true,
    val width: Dp = 4.dp,
)

enum class NativeMentionType {
    Text,
    Textarea,
}

enum class NativeMentionPlacement {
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

@Stable
class NativeMentionController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
}

@Composable
fun rememberNativeMentionController(): NativeMentionController = remember { NativeMentionController() }

private data class NativeMentionContext(
    val prefix: String,
    val pattern: String,
    val start: Int,
    val end: Int,
)

private data class NativeMentionPopupPositionProvider(
    val placement: NativeMentionPlacement,
    val anchorRect: IntRect,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val virtualAnchor = IntRect(
            left = anchorBounds.left + anchorRect.left,
            top = anchorBounds.top + anchorRect.top,
            right = anchorBounds.left + max(anchorRect.left + 1, anchorRect.right),
            bottom = anchorBounds.top + max(anchorRect.top + 1, anchorRect.bottom),
        )
        val preferredHorizontal = when (placement) {
            NativeMentionPlacement.TopStart,
            NativeMentionPlacement.BottomStart -> virtualAnchor.left
            NativeMentionPlacement.Top,
            NativeMentionPlacement.Bottom -> virtualAnchor.left + (virtualAnchor.width - popupContentSize.width) / 2
            NativeMentionPlacement.TopEnd,
            NativeMentionPlacement.BottomEnd -> virtualAnchor.right - popupContentSize.width
            NativeMentionPlacement.RightStart,
            NativeMentionPlacement.Right,
            NativeMentionPlacement.RightEnd -> virtualAnchor.right + gapPx
            NativeMentionPlacement.LeftStart,
            NativeMentionPlacement.Left,
            NativeMentionPlacement.LeftEnd -> virtualAnchor.left - popupContentSize.width - gapPx
        }
        val preferredVertical = when (placement) {
            NativeMentionPlacement.TopStart,
            NativeMentionPlacement.Top,
            NativeMentionPlacement.TopEnd -> virtualAnchor.top - popupContentSize.height - gapPx
            NativeMentionPlacement.BottomStart,
            NativeMentionPlacement.Bottom,
            NativeMentionPlacement.BottomEnd -> virtualAnchor.bottom + gapPx
            NativeMentionPlacement.LeftStart,
            NativeMentionPlacement.RightStart -> virtualAnchor.top
            NativeMentionPlacement.Left,
            NativeMentionPlacement.Right -> virtualAnchor.top + (virtualAnchor.height - popupContentSize.height) / 2
            NativeMentionPlacement.LeftEnd,
            NativeMentionPlacement.RightEnd -> virtualAnchor.bottom - popupContentSize.height
        }
        val flippedVertical = when (placement) {
            NativeMentionPlacement.TopStart,
            NativeMentionPlacement.Top,
            NativeMentionPlacement.TopEnd -> virtualAnchor.bottom + gapPx
            NativeMentionPlacement.BottomStart,
            NativeMentionPlacement.Bottom,
            NativeMentionPlacement.BottomEnd -> virtualAnchor.top - popupContentSize.height - gapPx
            else -> preferredVertical
        }
        val flippedHorizontal = when (placement) {
            NativeMentionPlacement.LeftStart,
            NativeMentionPlacement.Left,
            NativeMentionPlacement.LeftEnd -> virtualAnchor.right + gapPx
            NativeMentionPlacement.RightStart,
            NativeMentionPlacement.Right,
            NativeMentionPlacement.RightEnd -> virtualAnchor.left - popupContentSize.width - gapPx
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
        return IntOffset(horizontal.coerceIn(marginPx, maxX), vertical.coerceIn(marginPx, maxY))
    }
}

@Composable
fun NativeMention(
    options: List<NativeMentionOption> = emptyList(),
    modifier: Modifier = Modifier,
    autosize: NativeMentionAutosize? = null,
    type: NativeMentionType = NativeMentionType.Text,
    separator: String = " ",
    bordered: Boolean? = null,
    disabled: Boolean? = null,
    value: String? = null,
    defaultValue: String = "",
    loading: Boolean = false,
    prefix: String = "@",
    placeholder: String = "",
    placement: NativeMentionPlacement = NativeMentionPlacement.BottomStart,
    menuMaxHeight: Dp = 224.dp,
    menuScrollConfig: NativeMentionMenuScrollConfig = NativeMentionMenuScrollConfig(),
    size: NativeSize? = null,
    renderLabel: (@Composable (NativeMentionRenderState) -> Unit)? = null,
    status: NativeStatus? = null,
    filter: (pattern: String, option: NativeMentionOption) -> Boolean = { pattern, option ->
        if (pattern.isEmpty()) true else option.label.startsWith(pattern) || option.value.startsWith(pattern)
    },
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onUpdateValue: ((String) -> Unit)? = null,
    onSearch: ((String, String) -> Unit)? = null,
    onSelect: ((NativeMentionOption, String) -> Unit)? = null,
    onFocus: ((NativeMentionFocusEvent) -> Unit)? = null,
    onBlur: ((NativeMentionFocusEvent) -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    controller: NativeMentionController? = null,
) {
    NativeMentionImpl(
        options = options,
        modifier = modifier,
        autosize = autosize,
        type = type,
        separator = separator,
        bordered = bordered,
        disabled = disabled,
        value = value,
        defaultValue = defaultValue,
        loading = loading,
        prefixes = listOf(prefix),
        placeholder = placeholder,
        placement = placement,
        menuMaxHeight = menuMaxHeight,
        menuScrollConfig = menuScrollConfig,
        size = size,
        renderLabel = renderLabel,
        status = status,
        filter = filter,
        onUpdateShow = onUpdateShow,
        onUpdateValue = onUpdateValue,
        onSearch = onSearch,
        onSelect = onSelect,
        onFocus = onFocus,
        onBlur = onBlur,
        empty = empty,
        controller = controller,
    )
}

@Composable
fun NativeMention(
    options: List<NativeMentionOption> = emptyList(),
    modifier: Modifier = Modifier,
    autosize: NativeMentionAutosize? = null,
    type: NativeMentionType = NativeMentionType.Text,
    separator: String = " ",
    bordered: Boolean? = null,
    disabled: Boolean? = null,
    value: String? = null,
    defaultValue: String = "",
    loading: Boolean = false,
    prefix: List<String>,
    placeholder: String = "",
    placement: NativeMentionPlacement = NativeMentionPlacement.BottomStart,
    menuMaxHeight: Dp = 224.dp,
    menuScrollConfig: NativeMentionMenuScrollConfig = NativeMentionMenuScrollConfig(),
    size: NativeSize? = null,
    renderLabel: (@Composable (NativeMentionRenderState) -> Unit)? = null,
    status: NativeStatus? = null,
    filter: (pattern: String, option: NativeMentionOption) -> Boolean = { pattern, option ->
        if (pattern.isEmpty()) true else option.label.startsWith(pattern) || option.value.startsWith(pattern)
    },
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onUpdateValue: ((String) -> Unit)? = null,
    onSearch: ((String, String) -> Unit)? = null,
    onSelect: ((NativeMentionOption, String) -> Unit)? = null,
    onFocus: ((NativeMentionFocusEvent) -> Unit)? = null,
    onBlur: ((NativeMentionFocusEvent) -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    controller: NativeMentionController? = null,
) {
    NativeMentionImpl(
        options = options,
        modifier = modifier,
        autosize = autosize,
        type = type,
        separator = separator,
        bordered = bordered,
        disabled = disabled,
        value = value,
        defaultValue = defaultValue,
        loading = loading,
        prefixes = prefix,
        placeholder = placeholder,
        placement = placement,
        menuMaxHeight = menuMaxHeight,
        menuScrollConfig = menuScrollConfig,
        size = size,
        renderLabel = renderLabel,
        status = status,
        filter = filter,
        onUpdateShow = onUpdateShow,
        onUpdateValue = onUpdateValue,
        onSearch = onSearch,
        onSelect = onSelect,
        onFocus = onFocus,
        onBlur = onBlur,
        empty = empty,
        controller = controller,
    )
}

@Composable
private fun NativeMentionImpl(
    options: List<NativeMentionOption> = emptyList(),
    modifier: Modifier = Modifier,
    autosize: NativeMentionAutosize? = null,
    type: NativeMentionType = NativeMentionType.Text,
    separator: String = " ",
    bordered: Boolean? = null,
    disabled: Boolean? = null,
    value: String? = null,
    defaultValue: String = "",
    loading: Boolean = false,
    prefixes: List<String> = listOf("@"),
    placeholder: String = "",
    placement: NativeMentionPlacement = NativeMentionPlacement.BottomStart,
    menuMaxHeight: Dp = 224.dp,
    menuScrollConfig: NativeMentionMenuScrollConfig = NativeMentionMenuScrollConfig(),
    size: NativeSize? = null,
    renderLabel: (@Composable (NativeMentionRenderState) -> Unit)? = null,
    status: NativeStatus? = null,
    filter: (pattern: String, option: NativeMentionOption) -> Boolean = { pattern, option ->
        if (pattern.isEmpty()) true else option.label.startsWith(pattern) || option.value.startsWith(pattern)
    },
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onUpdateValue: ((String) -> Unit)? = null,
    onSearch: ((String, String) -> Unit)? = null,
    onSelect: ((NativeMentionOption, String) -> Unit)? = null,
    onFocus: ((NativeMentionFocusEvent) -> Unit)? = null,
    onBlur: ((NativeMentionFocusEvent) -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    controller: NativeMentionController? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val inputTokens = NativeThemeDefaults.semantic.input
    val selectTokens = NativeThemeDefaults.semantic.select
    val inputDefaults = NativeThemeDefaults.componentDefaults.input
    val locale = NativeThemeDefaults.locale
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
        defaultSize = inputDefaults?.size ?: NativeSize.Medium,
    )
    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = formFieldState.size
    val resolvedStatus = formFieldState.status
    val resolvedBordered = bordered ?: inputDefaults?.bordered ?: true
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val textMeasurer = rememberTextMeasurer()
    val interactionSource = remember { MutableInteractionSource() }
    val focusedActual by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    var pointerHovered by remember { mutableStateOf(false) }
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    val mergedValue = value ?: uncontrolledValue
    val multilineState = rememberTextFieldState(initialText = mergedValue)
    var syncingMultilineState by remember { mutableStateOf(false) }
    var fieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = mergedValue,
                selection = TextRange(mergedValue.length),
            ),
        )
    }
    var activeContext by remember { mutableStateOf<NativeMentionContext?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var lastSearchKey by remember { mutableStateOf<String?>(null) }
    var pendingIndex by remember { mutableIntStateOf(-1) }
    var pendingScrollSignal by remember { mutableLongStateOf(0L) }
    var menuMounted by remember { mutableStateOf(false) }
    var menuAnimatingIn by remember { mutableStateOf(false) }
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var anchorRect by remember { mutableStateOf(IntRect.Zero) }
    var wrapperWidthPx by remember { mutableStateOf(0) }
    val sanitizedSeparator = separator.takeIf { it.length == 1 } ?: " "
    val sanitizedPrefixes = prefixes.map { it.take(1) }.ifEmpty { listOf("@") }
    val multiline = type == NativeMentionType.Textarea
    val autosizeEnabled = autosize != null
    val currentText = if (multiline) multilineState.text.toString() else fieldValue.text
    val focused = !resolvedDisabled && focusedActual
    val hovered = !resolvedDisabled && pointerHovered
    val statusColor = when (resolvedStatus) {
        NativeStatus.Default -> inputTokens.border
        NativeStatus.Success -> palette.success
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
    }
    val activeBorderColor = if (resolvedStatus == NativeStatus.Default) palette.primary else statusColor
    val caretColor = if (resolvedStatus == NativeStatus.Default) palette.primary else statusColor
    val borderColor = when {
        resolvedDisabled -> inputTokens.borderDisabled
        focused -> activeBorderColor
        resolvedStatus != NativeStatus.Default -> statusColor
        hovered -> inputTokens.borderHover
        else -> inputTokens.border
    }
    val backgroundColor = when {
        resolvedDisabled -> inputTokens.backgroundDisabled
        hovered && !focused -> inputTokens.backgroundHover
        else -> inputTokens.background
    }
    val focusAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeMentionInputEasing),
        label = "nativeMentionFocusAlpha",
    )
    val hoverAlpha by animateFloatAsState(
        targetValue = if (hovered && !focused && resolvedStatus == NativeStatus.Default) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeMentionInputEasing),
        label = "nativeMentionHoverAlpha",
    )
    val lineHeight = when (resolvedSize) {
        NativeSize.Tiny -> 16.dp
        NativeSize.Small -> 18.dp
        NativeSize.Medium -> 20.dp
        NativeSize.Large -> 22.dp
    }
    val singleMinHeight = when (resolvedSize) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val defaultTextareaRows = 3
    val autosizeMinRows = 1
    val minRowsValue = (autosize?.minRows ?: if (autosizeEnabled) autosizeMinRows else defaultTextareaRows).coerceAtLeast(1)
    val maxRowsValue = autosize?.maxRows?.coerceAtLeast(minRowsValue)
    val fixedInputHeight = lineHeight * defaultTextareaRows
    val minInputHeight = if (autosizeEnabled) lineHeight * minRowsValue else fixedInputHeight
    val maxInputHeight = if (autosizeEnabled) maxRowsValue?.let { lineHeight * it } else fixedInputHeight
    val minHeight = if (multiline) minInputHeight + 20.dp else singleMinHeight
    val horizontalPadding = when (resolvedSize) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 12.dp
        NativeSize.Large -> 14.dp
    }
    val verticalPadding = if (multiline) {
        if (resolvedSize == NativeSize.Tiny) 8.dp else 10.dp
    } else when (resolvedSize) {
        NativeSize.Tiny -> 3.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 9.dp
        NativeSize.Large -> 11.dp
    }
    var resizedHeight by remember(multiline, autosizeEnabled, resolvedSize) { mutableStateOf<Dp?>(null) }
    val currentTextareaHeight = if (multiline && !autosizeEnabled) {
        (resizedHeight ?: minHeight).coerceAtLeast(minHeight)
    } else {
        minHeight
    }
    val latestTextareaHeight = currentTextareaHeight
    val textBodyHeight = if (multiline && !autosizeEnabled) {
        (currentTextareaHeight - verticalPadding * 2).coerceAtLeast(fixedInputHeight)
    } else {
        fixedInputHeight
    }
    val canResizeTextarea = multiline && !autosizeEnabled && !resolvedDisabled
    val textFontSize = when (resolvedSize) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val optionHeight = metrics.heightMedium
    val menuFontSize = selectTokens.menuFontSizeMedium
    val menuTextStyle = TextStyle(
        fontSize = menuFontSize,
        lineHeight = 20.sp,
    )
    val shape = RoundedCornerShape(metrics.radiusSmall)
    val menuShape = RoundedCornerShape(6.dp)
    val menuTransformOrigin = mentionMenuTransformOrigin(placement)
    val menuPositionProvider = remember(placement, anchorRect) {
        NativeMentionPopupPositionProvider(placement, anchorRect, gapPx = 6, marginPx = 8)
    }
    val filteredOptions = remember(options, activeContext?.pattern) {
        val pattern = activeContext?.pattern.orEmpty()
        options.filter { filter(pattern, it) }
    }
    val menuWidth = remember(filteredOptions, renderLabel, density) {
        val longestLabelPx = filteredOptions.maxOfOrNull { option ->
            textMeasurer.measure(option.label, style = menuTextStyle).size.width
        } ?: 0
        val customRenderReservePx = with(density) {
            if (renderLabel != null || filteredOptions.any { it.render != null }) 84.dp.roundToPx() else 0
        }
        with(density) {
            (longestLabelPx + customRenderReservePx + 28.dp.roundToPx())
                .coerceIn(146.dp.roundToPx(), 260.dp.roundToPx())
                .toDp()
        }
    }

    fun setShowMenu(next: Boolean) {
        if (showMenu != next) {
            showMenu = next
            onUpdateShow?.invoke(next)
        }
        if (!next) {
            activeContext = null
            lastSearchKey = null
            pendingIndex = -1
            pendingScrollSignal += 1
        }
    }

    fun doUpdateValue(next: String) {
        if (value == null) uncontrolledValue = next
        onUpdateValue?.invoke(next)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun activeSelection(): TextRange = if (multiline) multilineState.selection else fieldValue.selection

    fun updateAnchor(selectionEnd: Int) {
        val layout = textLayoutResult ?: return
        val offset = selectionEnd.coerceIn(0, currentText.length)
        val rect = runCatching { layout.getCursorRect(offset) }.getOrNull() ?: return
        val horizontalPaddingPx = with(density) { horizontalPadding.toPx() }
        val verticalPaddingPx = with(density) { verticalPadding.toPx() }
        anchorRect = IntRect(
            left = (rect.left + horizontalPaddingPx).toInt(),
            top = (rect.top + verticalPaddingPx).toInt(),
            right = (rect.right + horizontalPaddingPx).toInt(),
            bottom = (rect.bottom + verticalPaddingPx).toInt(),
        )
    }

    fun deriveMenu(text: String = currentText, selection: TextRange = activeSelection()) {
        if (!focusedActual || resolvedDisabled || !selection.collapsed) {
            setShowMenu(false)
            return
        }
        val context = deriveMentionContext(text, selection.end, sanitizedSeparator, sanitizedPrefixes)
        if (context == null) {
            setShowMenu(false)
            return
        }
        activeContext = context
        updateAnchor(context.end)
        setShowMenu(true)
        val searchKey = "${context.prefix}:${context.pattern}"
        if (searchKey != lastSearchKey) {
            lastSearchKey = searchKey
            onSearch?.invoke(context.pattern, context.prefix)
        }
    }

    fun selectOption(option: NativeMentionOption) {
        val context = activeContext ?: return
        if (option.disabled) return
        val baseText = currentText
        val nextEndPart = baseText.substring(context.end)
        val alreadySeparated = nextEndPart.startsWith(sanitizedSeparator)
        val middle = option.value + if (alreadySeparated) "" else sanitizedSeparator
        val nextValue = baseText.substring(0, context.start) + middle + nextEndPart
        val nextSelectionEnd = context.start + middle.length + if (alreadySeparated) 1 else 0
        if (multiline) {
            syncingMultilineState = true
            multilineState.edit {
                replace(0, length, nextValue)
                selection = TextRange(nextSelectionEnd)
            }
        } else {
            fieldValue = TextFieldValue(nextValue, selection = TextRange(nextSelectionEnd))
        }
        doUpdateValue(nextValue)
        onSelect?.invoke(option, context.prefix)
        focusRequester.requestFocus()
        setShowMenu(false)
    }

    fun movePending(offset: Int): Boolean {
        val enabled = filteredOptions.mapIndexedNotNull { index, option -> if (option.disabled) null else index }
        if (!showMenu || enabled.isEmpty()) return false
        val current = enabled.indexOfFirst { it == pendingIndex }.coerceAtLeast(0)
        pendingIndex = enabled[(current + offset).floorMod(enabled.size)]
        pendingScrollSignal += 1
        return true
    }

    LaunchedEffect(mergedValue) {
        if (multiline) {
            if (mergedValue != multilineState.text.toString()) {
                val cursor = multilineState.selection.end.coerceIn(0, mergedValue.length)
                syncingMultilineState = true
                multilineState.edit {
                    replace(0, length, mergedValue)
                    selection = TextRange(cursor)
                }
                deriveMenu(mergedValue, TextRange(cursor))
            }
        } else if (mergedValue != fieldValue.text) {
            val cursor = fieldValue.selection.end.coerceIn(0, mergedValue.length)
            fieldValue = TextFieldValue(mergedValue, selection = TextRange(cursor))
            deriveMenu(fieldValue.text, fieldValue.selection)
        }
    }

    LaunchedEffect(multiline) {
        if (!multiline) return@LaunchedEffect
        snapshotFlow { multilineState.text.toString() to multilineState.selection }.collect { (nextText, nextSelection) ->
            if (syncingMultilineState) {
                syncingMultilineState = false
                return@collect
            }
            if (nextText != mergedValue) {
                doUpdateValue(nextText)
            }
            deriveMenu(nextText, nextSelection)
        }
    }

    LaunchedEffect(showMenu, filteredOptions) {
        if (showMenu) {
            pendingIndex = filteredOptions.indexOfFirst { !it.disabled }.coerceAtLeast(-1)
            pendingScrollSignal += 1
        }
    }

    LaunchedEffect(showMenu) {
        if (showMenu) {
            menuMounted = true
            withFrameNanos { }
            menuAnimatingIn = true
        } else {
            menuAnimatingIn = false
            delay(motion.durationFast.toLong())
            if (!showMenu) menuMounted = false
        }
    }

    LaunchedEffect(controller, resolvedDisabled) {
        controller?.focusAction = { if (!resolvedDisabled) focusRequester.requestFocus() }
        controller?.blurAction = {
            setShowMenu(false)
            focusManager.clearFocus(force = true)
        }
    }

    DisposableEffect(controller) {
        onDispose {
            controller?.focusAction = null
            controller?.blurAction = null
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { wrapperWidthPx = it.width }
            .onPointerEvent(PointerEventType.Enter) { pointerHovered = true }
            .onPointerEvent(PointerEventType.Exit) { pointerHovered = false },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor, shape)
                .border(if (resolvedBordered) 1.dp else 0.dp, borderColor, shape)
                .onPointerEvent(PointerEventType.Release) {
                    if (!resolvedDisabled) {
                        focusRequester.requestFocus()
                        deriveMenu(currentText, activeSelection())
                    }
                }
                .drawWithContent {
                    drawContent()
                    val ringStroke = 2.dp.toPx()
                    val ringColor = when {
                        focusAlpha > 0f -> if (resolvedStatus == NativeStatus.Default) {
                            inputTokens.focusRing.copy(alpha = focusAlpha)
                        } else {
                            activeBorderColor.copy(alpha = 0.24f * focusAlpha)
                        }
                        else -> inputTokens.hoverOutline.copy(alpha = hoverAlpha)
                    }
                    val inset = ringStroke / 2f
                    drawRoundRect(
                        color = ringColor,
                        topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                        size = androidx.compose.ui.geometry.Size(this.size.width - ringStroke, this.size.height - ringStroke),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(metrics.radiusSmall.toPx(), metrics.radiusSmall.toPx()),
                        style = Stroke(width = ringStroke),
                    )
                }
                .defaultMinSize(minHeight = minHeight)
                .then(
                    if (multiline && autosizeEnabled) {
                        Modifier.heightIn(
                            min = minHeight,
                            max = maxInputHeight?.plus(20.dp) ?: Dp.Unspecified,
                        )
                    } else if (multiline) {
                        Modifier.height(currentTextareaHeight)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = horizontalPadding, vertical = verticalPadding)
            ,
            contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart,
        ) {
            if (multiline) {
                androidx.compose.foundation.text.BasicTextField(
                    state = multilineState,
                    enabled = !resolvedDisabled,
                    lineLimits = if (autosizeEnabled) {
                        TextFieldLineLimits.MultiLine(minRowsValue, maxRowsValue ?: Int.MAX_VALUE)
                    } else {
                        TextFieldLineLimits.MultiLine(defaultTextareaRows, defaultTextareaRows)
                    },
                    interactionSource = interactionSource,
                    cursorBrush = SolidColor(caretColor),
                    textStyle = TextStyle(
                        color = if (resolvedDisabled) palette.textDisabled else palette.text,
                        lineHeight = lineHeight.value.sp,
                        fontSize = textFontSize,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (autosizeEnabled) {
                                Modifier.heightIn(
                                    min = minInputHeight,
                                    max = maxInputHeight ?: Dp.Unspecified,
                                )
                            } else {
                                Modifier.height(textBodyHeight)
                            }
                        )
                        .focusRequester(focusRequester)
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            when (event.key) {
                                Key.DirectionUp -> movePending(-1)
                                Key.DirectionDown -> movePending(1)
                                Key.Enter, Key.NumPadEnter -> {
                                    if (showMenu) {
                                        filteredOptions.getOrNull(pendingIndex)?.let(::selectOption) ?: setShowMenu(false)
                                        true
                                    } else {
                                        false
                                    }
                                }
                                Key.Escape -> {
                                    if (showMenu) {
                                        setShowMenu(false)
                                        true
                                    } else {
                                        false
                                    }
                                }
                                else -> false
                            }
                        }
                        .onPointerEvent(PointerEventType.Release) {
                            deriveMenu(multilineState.text.toString(), multilineState.selection)
                        },
                    onTextLayout = {
                        textLayoutResult = it()
                        updateAnchor(multilineState.selection.end)
                    },
                    decorator = { inner ->
                        Box(contentAlignment = Alignment.TopStart) {
                            if (currentText.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = palette.textDisabled,
                                    fontSize = textFontSize,
                                    lineHeight = lineHeight.value.sp,
                                )
                            }
                            inner()
                        }
                    },
                )
            } else {
                BasicTextField(
                    value = fieldValue,
                    onValueChange = { next ->
                        if (resolvedDisabled) return@BasicTextField
                        val previousText = fieldValue.text
                        fieldValue = next
                        if (next.text != previousText) doUpdateValue(next.text)
                        deriveMenu(next.text, next.selection)
                    },
                    enabled = !resolvedDisabled,
                    singleLine = true,
                    minLines = 1,
                    maxLines = 1,
                    interactionSource = interactionSource,
                    cursorBrush = SolidColor(caretColor),
                    textStyle = TextStyle(
                        color = if (resolvedDisabled) palette.textDisabled else palette.text,
                        lineHeight = lineHeight.value.sp,
                        fontSize = textFontSize,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            when (event.key) {
                                Key.DirectionUp -> movePending(-1)
                                Key.DirectionDown -> movePending(1)
                                Key.Enter, Key.NumPadEnter -> {
                                    if (showMenu) {
                                        filteredOptions.getOrNull(pendingIndex)?.let(::selectOption) ?: setShowMenu(false)
                                        true
                                    } else {
                                        false
                                    }
                                }
                                Key.Escape -> {
                                    if (showMenu) {
                                        setShowMenu(false)
                                        true
                                    } else {
                                        false
                                    }
                                }
                                else -> false
                            }
                        }
                        .onPointerEvent(PointerEventType.Release) { deriveMenu(fieldValue.text, fieldValue.selection) },
                    onTextLayout = {
                        textLayoutResult = it
                        updateAnchor(fieldValue.selection.end)
                    },
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (fieldValue.text.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = palette.textDisabled,
                                    fontSize = textFontSize,
                                    lineHeight = lineHeight.value.sp,
                                )
                            }
                            inner()
                        }
                    },
                )
            }
        }

        LaunchedEffect(focusedActual) {
            if (focusedActual) {
                onFocus?.invoke(NativeMentionFocusEvent(currentText, type))
                formFieldState.triggerFocus()
                deriveMenu(currentText, activeSelection())
            } else {
                onBlur?.invoke(NativeMentionFocusEvent(currentText, type))
                formFieldState.triggerBlur()
                setShowMenu(false)
            }
        }

        if (canResizeTextarea) {
            NativeMentionResizeHandle(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 2.dp, bottom = 2.dp)
                    .pointerHoverIcon(NativePointerIcons.VerticalResize)
                    .pointerInput(minHeight) {
                        var startHeightPx = 0f
                        var accumulatedDragY = 0f
                        detectDragGestures(
                            onDragStart = {
                                startHeightPx = with(density) { latestTextareaHeight.toPx() }
                                accumulatedDragY = 0f
                            },
                        ) { change, dragAmount ->
                            change.consume()
                            accumulatedDragY += dragAmount.y
                            resizedHeight = with(density) {
                                (startHeightPx + accumulatedDragY).toDp()
                            }.coerceAtLeast(minHeight)
                        }
                    },
                color = palette.textDisabled,
            )
        }

        if (menuMounted) {
            val menuProgress by animateFloatAsState(
                targetValue = if (menuAnimatingIn) 1f else 0f,
                animationSpec = tween(
                    durationMillis = motion.durationFast,
                    easing = if (menuAnimatingIn) NativeMentionEaseOut else NativeMentionEaseIn,
                ),
                label = "nativeMentionMenuProgress",
            )
            val menuScale = 0.9f + 0.1f * menuProgress
            key(placement) {
                Popup(
                    popupPositionProvider = menuPositionProvider,
                    onDismissRequest = { setShowMenu(false) },
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = false,
                        dismissOnClickOutside = true,
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .zIndex(20f)
                            .width(menuWidth)
                            .graphicsLayer {
                                alpha = menuProgress
                                scaleX = menuScale
                                scaleY = menuScale
                                this.transformOrigin = menuTransformOrigin
                                this.shape = menuShape
                                clip = false
                                shadowElevation = 8.dp.toPx()
                            },
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(selectTokens.menuBackground, menuShape)
                                .border(1.dp, selectTokens.menuBorder, menuShape),
                        ) {
                            when {
                                loading -> {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                horizontal = selectTokens.loadingPaddingHorizontal,
                                                vertical = selectTokens.loadingPaddingVertical,
                                            ),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        NativeLoadingSpinner(size = selectTokens.loadingSize, color = palette.primary)
                                    }
                                }
                                filteredOptions.isEmpty() -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                horizontal = selectTokens.menuOptionHorizontalPadding,
                                                vertical = selectTokens.loadingPaddingVertical,
                                            ),
                                    ) {
                                        if (empty != null) empty() else NativeMentionEmptyState(locale.emptyDescription)
                                    }
                                }
                                else -> {
                                    NativeMentionMenu(
                                        options = filteredOptions,
                                        pendingIndex = pendingIndex,
                                        pendingScrollSignal = pendingScrollSignal,
                                        itemHeight = optionHeight,
                                        itemFontSize = menuFontSize,
                                        maxHeight = menuMaxHeight.coerceAtMost(
                                            optionHeight * selectTokens.menuMaxOptionCount + selectTokens.menuVerticalPadding * 2,
                                        ),
                                        scrollConfig = menuScrollConfig,
                                        renderLabel = renderLabel,
                                        onPendingChange = { pendingIndex = it },
                                        onOptionSelect = { selectOption(it) },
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

@Composable
private fun NativeMentionMenu(
    options: List<NativeMentionOption>,
    pendingIndex: Int,
    pendingScrollSignal: Long,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    maxHeight: Dp,
    scrollConfig: NativeMentionMenuScrollConfig,
    renderLabel: (@Composable (NativeMentionRenderState) -> Unit)?,
    onPendingChange: (Int) -> Unit,
    onOptionSelect: (NativeMentionOption) -> Unit,
) {
    val selectTokens = NativeThemeDefaults.semantic.select
    val listState = rememberLazyListState()
    val menuHeight = (itemHeight * options.size.toFloat() + selectTokens.menuVerticalPadding * 2).coerceAtMost(maxHeight)
    LaunchedEffect(options, pendingScrollSignal) {
        if (pendingIndex >= 0) {
            listState.scrollToItem(pendingIndex.coerceAtMost(options.lastIndex))
        }
    }
    var menuHovered by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(menuHeight)
            .onPointerEvent(PointerEventType.Enter) { menuHovered = true }
            .onPointerEvent(PointerEventType.Exit) { menuHovered = false },
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(menuHeight)
                .padding(
                    top = selectTokens.menuVerticalPadding,
                    bottom = selectTokens.menuVerticalPadding,
                ),
        ) {
            itemsIndexed(options, key = { _, option -> option.value }) { index, option ->
                NativeMentionMenuOption(
                    option = option,
                    pending = index == pendingIndex,
                    itemHeight = itemHeight,
                    itemFontSize = itemFontSize,
                    renderLabel = renderLabel,
                    onPending = { onPendingChange(index) },
                    onClick = { onOptionSelect(option) },
                )
            }
        }
        NativeLazyVerticalScrollbar(
            state = listState,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(),
            size = scrollConfig.width,
            visible = scrollConfig.enabled && menuHovered,
            itemSize = itemHeight,
        )
    }
}

@Composable
private fun NativeMentionMenuOption(
    option: NativeMentionOption,
    pending: Boolean,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    renderLabel: (@Composable (NativeMentionRenderState) -> Unit)?,
    onPending: () -> Unit,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    var hovered by remember { mutableStateOf(false) }
    val textColor = when {
        option.disabled -> tokens.optionDisabledText
        else -> palette.text
    }
    val backgroundColor = when {
        !option.disabled && (hovered || pending) -> tokens.optionHover
        else -> Color.Transparent
    }
    val renderState = remember(option, pending, onClick) {
        NativeMentionRenderState(
            option = option,
            highlighted = pending,
            onSelect = onClick,
        )
    }
    Box(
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
            .background(backgroundColor, RoundedCornerShape(4.dp))
            .alpha(if (option.disabled) 0.5f else 1f)
            .then(
                if (option.disabled) Modifier else Modifier
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
                    .pointerHoverIcon(PointerIcon.Hand)
            )
            .padding(horizontal = tokens.menuOptionHorizontalPadding),
        contentAlignment = Alignment.CenterStart,
    ) {
        when {
            renderLabel != null -> renderLabel(renderState)
            option.render != null -> option.render.invoke(renderState)
            else -> Text(
                option.label,
                color = textColor,
                fontSize = itemFontSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun NativeMentionEmptyState(text: String) {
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
                style = Stroke(width = stroke, cap = StrokeCap.Round),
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

@Composable
private fun NativeMentionResizeHandle(
    modifier: Modifier = Modifier,
    color: Color,
) {
    Canvas(modifier = modifier.width(14.dp).height(14.dp)) {
        val lineColor = color.copy(alpha = 0.72f)
        val stroke = 1.1f
        val right = size.width - 2f
        val bottom = size.height - 2f
        drawLine(
            color = lineColor,
            start = androidx.compose.ui.geometry.Offset(right - 4f, bottom),
            end = androidx.compose.ui.geometry.Offset(right, bottom - 4f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = lineColor,
            start = androidx.compose.ui.geometry.Offset(right - 8f, bottom),
            end = androidx.compose.ui.geometry.Offset(right, bottom - 8f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

private fun deriveMentionContext(text: String, selectionEnd: Int, separator: String, prefixes: List<String>): NativeMentionContext? {
    for (index in (selectionEnd - 1) downTo 0) {
        val char = text[index].toString()
        if (char == separator || char == "\n" || char == "\r") return null
        if (prefixes.contains(char)) {
            return NativeMentionContext(
                prefix = char,
                pattern = text.substring(index + 1, selectionEnd),
                start = index + 1,
                end = selectionEnd,
            )
        }
    }
    return null
}

private fun mentionMenuTransformOrigin(placement: NativeMentionPlacement): TransformOrigin {
    return when (placement) {
        NativeMentionPlacement.BottomStart -> TransformOrigin(0f, 0f)
        NativeMentionPlacement.Bottom -> TransformOrigin(0.5f, 0f)
        NativeMentionPlacement.BottomEnd -> TransformOrigin(1f, 0f)
        NativeMentionPlacement.TopStart -> TransformOrigin(0f, 1f)
        NativeMentionPlacement.Top -> TransformOrigin(0.5f, 1f)
        NativeMentionPlacement.TopEnd -> TransformOrigin(1f, 1f)
        NativeMentionPlacement.RightStart -> TransformOrigin(0f, 0f)
        NativeMentionPlacement.Right -> TransformOrigin(0f, 0.5f)
        NativeMentionPlacement.RightEnd -> TransformOrigin(0f, 1f)
        NativeMentionPlacement.LeftStart -> TransformOrigin(1f, 0f)
        NativeMentionPlacement.Left -> TransformOrigin(1f, 0.5f)
        NativeMentionPlacement.LeftEnd -> TransformOrigin(1f, 1f)
    }
}

private fun Int.floorMod(other: Int): Int = ((this % other) + other) % other

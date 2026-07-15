@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.ranges.coerceAtLeast
import kotlin.ranges.coerceAtMost

private val NativeMentionInputEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
data class NativeMentionOption(
    val value: String,
    val label: String = value,
    val disabled: Boolean = false,
    val render: (@Composable (NativeMentionRenderState) -> Unit)? = null,
)

/**
 * @author ltty
 */
data class NativeMentionAutosize(
    val minRows: Int? = null,
    val maxRows: Int? = null,
)

/**
 * @author ltty
 */
data class NativeMentionFocusEvent(
    val value: String,
    val type: NativeMentionType,
)

/**
 * @author ltty
 */
data class NativeMentionRenderState(
    val option: NativeMentionOption,
    val highlighted: Boolean,
    val onSelect: () -> Unit,
)

/**
 * @author ltty
 */
data class NativeMentionMenuScrollConfig(
    val enabled: Boolean = true,
    val width: Dp = 4.dp,
)

/**
 * @author ltty
 */
enum class NativeMentionType {
    Text,
    Textarea,
}

/**
 * @author ltty
 */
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

/** Stable public anatomy exposed by [NativeMention]. */
enum class NativeMentionPart {
    Input,
    Menu,
    Option,
    Loading,
    Empty,
}

/** Identifies the keyed Mention node associated with a public part. */
enum class NativeMentionNodeType {
    Input,
    Menu,
    Option,
    Loading,
    Empty,
}

/** Stable identity supplied to Mention style and interaction resolvers. */
@Stable
data class NativeMentionPartScope(
    val part: NativeMentionPart,
    val nodeKey: String?,
    val nodeType: NativeMentionNodeType,
)

/** Common part state plus Mention's keyboard pending and active prefix context. */
@Stable
data class NativeMentionPartState(
    val scope: NativeMentionPartScope,
    val state: NativePartState,
    val pending: Boolean = false,
    val activePrefix: String? = null,
) {
    val part: NativeMentionPart get() = scope.part
    val nodeKey: String? get() = scope.nodeKey
    val nodeType: NativeMentionNodeType get() = scope.nodeType
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val loading: Boolean get() = state.loading
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
    val expanded: Boolean get() = state.expanded
}

/** Resolves one Mention part's visual modifier. */
@Stable
fun interface NativeMentionPartStyle {
    @Composable
    fun resolve(state: NativeMentionPartState): Modifier
}

/** Resolves semantic handlers for one keyed Mention part. */
@Stable
fun interface NativeMentionPartInteractions {
    fun resolve(scope: NativeMentionPartScope): NativeInteractions?
}

/** Per-instance visual overrides for Mention's public anatomy. */
@Immutable
data class NativeMentionStyle(
    val input: NativeMentionPartStyle? = null,
    val menu: NativeMentionPartStyle? = null,
    val option: NativeMentionPartStyle? = null,
    val loading: NativeMentionPartStyle? = null,
    val empty: NativeMentionPartStyle? = null,
)

/** Semantic handlers for fixed and keyed Mention parts. */
@Immutable
data class NativeMentionInteractions(
    val input: NativeInteractions? = null,
    val menu: NativeInteractions? = null,
    val option: NativeMentionPartInteractions? = null,
    val loading: NativeInteractions? = null,
    val empty: NativeInteractions? = null,
)

internal val NativeMentionInputScope = NativeMentionPartScope(
    NativeMentionPart.Input,
    null,
    NativeMentionNodeType.Input,
)
internal val NativeMentionMenuScope = NativeMentionPartScope(
    NativeMentionPart.Menu,
    null,
    NativeMentionNodeType.Menu,
)
internal val NativeMentionLoadingScope = NativeMentionPartScope(
    NativeMentionPart.Loading,
    null,
    NativeMentionNodeType.Loading,
)
internal val NativeMentionEmptyScope = NativeMentionPartScope(
    NativeMentionPart.Empty,
    null,
    NativeMentionNodeType.Empty,
)

internal fun NativeMentionStyle.resolve(part: NativeMentionPart): NativeMentionPartStyle? = when (part) {
    NativeMentionPart.Input -> input
    NativeMentionPart.Menu -> menu
    NativeMentionPart.Option -> option
    NativeMentionPart.Loading -> loading
    NativeMentionPart.Empty -> empty
}

internal fun NativeMentionInteractions.resolve(scope: NativeMentionPartScope): NativeInteractions? =
    when (scope.part) {
        NativeMentionPart.Input -> input
        NativeMentionPart.Menu -> menu
        NativeMentionPart.Option -> option?.resolve(scope)
        NativeMentionPart.Loading -> loading
        NativeMentionPart.Empty -> empty
    }

internal fun nativeMentionPartState(
    scope: NativeMentionPartScope,
    disabled: Boolean,
    loading: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    pending: Boolean = false,
    activePrefix: String? = null,
): NativeMentionPartState = NativeMentionPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        loading = loading,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = selected,
        expanded = expanded,
    ),
    pending = pending,
    activePrefix = activePrefix,
)

private fun NativeMentionPlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativeMentionPlacement.TopStart -> NativePopupPlacement.TopStart
    NativeMentionPlacement.Top -> NativePopupPlacement.Top
    NativeMentionPlacement.TopEnd -> NativePopupPlacement.TopEnd
    NativeMentionPlacement.RightStart -> NativePopupPlacement.RightStart
    NativeMentionPlacement.Right -> NativePopupPlacement.Right
    NativeMentionPlacement.RightEnd -> NativePopupPlacement.RightEnd
    NativeMentionPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeMentionPlacement.Bottom -> NativePopupPlacement.Bottom
    NativeMentionPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeMentionPlacement.LeftStart -> NativePopupPlacement.LeftStart
    NativeMentionPlacement.Left -> NativePopupPlacement.Left
    NativeMentionPlacement.LeftEnd -> NativePopupPlacement.LeftEnd
}

/**
 * @author ltty
 */
@Stable
class NativeMentionController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
}

@Composable
fun rememberNativeMentionController(): NativeMentionController = remember { NativeMentionController() }

internal class NativeMentionControllerBinding {
    var disabled: Boolean = false
    var focusTarget: () -> Unit = {}
    var blurTarget: () -> Unit = {}

    fun focus() {
        if (!disabled) focusTarget()
    }

    fun blur() {
        blurTarget()
    }
}

internal data class NativeMentionControllerActions(
    val focus: () -> Unit,
    val blur: () -> Unit,
)

internal fun NativeMentionController.install(actions: NativeMentionControllerActions) {
    focusAction = actions.focus
    blurAction = actions.blur
}

internal fun NativeMentionController.uninstall(actions: NativeMentionControllerActions) {
    if (focusAction === actions.focus) focusAction = null
    if (blurAction === actions.blur) blurAction = null
}

internal data class NativeMentionContext(
    val prefix: String,
    val pattern: String,
    val start: Int,
    val end: Int,
)

internal data class NativeMentionSelectionResult(
    val value: String,
    val selectionEnd: Int,
)

internal enum class NativeMentionFocusTransition {
    None,
    Focus,
    Blur,
}

private data class NativeMentionPopupPositionProvider(
    val placement: NativeMentionPlacement,
    val anchorRect: IntRect,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gapPx,
        marginPx = marginPx,
        anchorRect = anchorRect,
    )

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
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
    controlled: Boolean = false,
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
    style: NativeMentionStyle = NativeMentionStyle(),
    interactions: NativeMentionInteractions = NativeMentionInteractions(),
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
        controlled = controlled,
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
        style = style,
        interactions = interactions,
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
    controlled: Boolean = false,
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
    style: NativeMentionStyle = NativeMentionStyle(),
    interactions: NativeMentionInteractions = NativeMentionInteractions(),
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
        controlled = controlled,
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
        style = style,
        interactions = interactions,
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
    controlled: Boolean = false,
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
    style: NativeMentionStyle = NativeMentionStyle(),
    interactions: NativeMentionInteractions = NativeMentionInteractions(),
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
    val singleLineScrollState = rememberScrollState()
    val multilineScrollState = rememberScrollState()
    val controllerBinding = remember { NativeMentionControllerBinding() }
    var pointerHovered by remember { mutableStateOf(false) }
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    val isControlled = nativeMentionIsControlled(value, controlled)
    val mergedValue = nativeMentionResolvedValue(value, uncontrolledValue, controlled)
    val singleLineState = rememberTextFieldState(initialText = mergedValue)
    val multilineState = rememberTextFieldState(initialText = mergedValue)
    val multiline = type == NativeMentionType.Textarea
    val textState = if (multiline) multilineState else singleLineState
    val textScrollState = if (multiline) multilineScrollState else singleLineScrollState
    var syncingTextState by remember(textState) { mutableStateOf(false) }
    var activeContext by remember { mutableStateOf<NativeMentionContext?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var lastSearchKey by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingIndex by remember { mutableIntStateOf(-1) }
    var pendingScrollSignal by remember { mutableLongStateOf(0L) }
    var menuMounted by remember { mutableStateOf(false) }
    var menuAnimatingIn by remember { mutableStateOf(false) }
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var anchorRect by remember { mutableStateOf(IntRect.Zero) }
    var lastFocusState by remember { mutableStateOf<Boolean?>(null) }
    val sanitizedSeparator = separator.ifEmpty { " " }
    val sanitizedPrefixes = prefixes.filter { it.isNotEmpty() }.distinct().ifEmpty { listOf("@") }
    val autosizeEnabled = autosize != null
    val currentText = textState.text.toString()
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
    val textLineHeight = when (resolvedSize) {
        NativeSize.Tiny -> 16.sp
        NativeSize.Small -> 18.sp
        NativeSize.Medium -> 20.sp
        NativeSize.Large -> 22.sp
    }
    val lineHeightDp = nativeMentionLineHeightDp(textLineHeight, density)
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
    val fixedInputHeight = lineHeightDp * defaultTextareaRows
    val minInputHeight = if (autosizeEnabled) lineHeightDp * minRowsValue else fixedInputHeight
    val maxInputHeight = if (autosizeEnabled) maxRowsValue?.let { lineHeightDp * it } else fixedInputHeight
    val minHeight = if (multiline) {
        minInputHeight + verticalPadding * 2
    } else {
        maxOf(singleMinHeight, lineHeightDp + verticalPadding * 2)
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
    val menuPositionProvider = remember(placement, anchorRect, density) {
        NativeMentionPopupPositionProvider(
            placement = placement,
            anchorRect = anchorRect,
            gapPx = with(density) { 6.dp.roundToPx() },
            marginPx = with(density) { 8.dp.roundToPx() },
        )
    }
    val filteredOptions = remember(options, activeContext?.pattern, filter) {
        val pattern = activeContext?.pattern.orEmpty()
        options.filter { filter(pattern, it) }
    }
    val optionLabelWidths = remember(options, menuTextStyle, textMeasurer) {
        options.associateWith { option -> textMeasurer.measure(option.label, style = menuTextStyle).size.width }
    }
    val menuWidth = remember(filteredOptions, renderLabel, density, optionLabelWidths) {
        val longestLabelPx = filteredOptions.maxOfOrNull { option -> optionLabelWidths[option] ?: 0 } ?: 0
        val customRenderReservePx = with(density) {
            if (renderLabel != null || filteredOptions.any { it.render != null }) 84.dp.roundToPx() else 0
        }
        with(density) {
            (longestLabelPx + customRenderReservePx + 28.dp.roundToPx())
                .coerceIn(146.dp.roundToPx(), 260.dp.roundToPx())
                .toDp()
        }
    }
    val enabledOptionIndices = remember(filteredOptions) {
        filteredOptions.mapIndexedNotNull { index, option -> if (option.disabled) null else index }
    }
    val enabledOptionPositions = remember(enabledOptionIndices) {
        enabledOptionIndices.mapIndexed { position, optionIndex -> optionIndex to position }.toMap()
    }
    val resolvedMenuMaxHeight = nativeMentionResolvedMenuMaxHeight(
        requested = menuMaxHeight,
        themeCap = optionHeight * selectTokens.menuMaxOptionCount + selectTokens.menuVerticalPadding * 2,
    )
    val resolvedScrollbarWidth = menuScrollConfig.width.coerceAtLeast(0.dp)
    val hasInputCustomization = style.input != null || interactions.input != null
    val hasMenuCustomization = style.menu != null || style.option != null || style.loading != null ||
        style.empty != null || interactions.menu != null || interactions.option != null ||
        interactions.loading != null || interactions.empty != null
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    val inputDispatcher = remember { NativePartInteractionDispatcher(NativeMentionInputScope) }
    inputDispatcher.enabled = hasInputCustomization && !resolvedDisabled
    inputDispatcher.resolveInteractions = currentInteractions::resolve
    val filteredOptionByValue = remember(filteredOptions) { filteredOptions.associateBy { it.value } }
    val menuDispatcher = remember { NativePartInteractionDispatcher(NativeMentionMenuScope) }
    menuDispatcher.enabled = hasMenuCustomization && menuAnimatingIn && !resolvedDisabled
    menuDispatcher.resolveInteractions = currentInteractions::resolve
    menuDispatcher.isPartEnabled = { partScope ->
        partScope.nodeType != NativeMentionNodeType.Option ||
            filteredOptionByValue[partScope.nodeKey]?.disabled != true
    }
    var menuRootHovered by remember { mutableStateOf(false) }
    var loadingHovered by remember { mutableStateOf(false) }
    var emptyHovered by remember { mutableStateOf(false) }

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
        if (!isControlled) uncontrolledValue = next
        onUpdateValue?.invoke(next)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun activeSelection(): TextRange = textState.selection

    fun updateAnchor(selectionEnd: Int) {
        val layout = textLayoutResult ?: return
        val offset = selectionEnd.coerceIn(0, currentText.length)
        val rect = runCatching { layout.getCursorRect(offset) }.getOrNull() ?: return
        val horizontalPaddingPx = with(density) { horizontalPadding.toPx() }
        val verticalPaddingPx = with(density) { verticalPadding.toPx() }
        val horizontalScrollPx = if (multiline) 0 else textScrollState.value
        val verticalScrollPx = if (multiline) textScrollState.value else 0
        anchorRect = nativeMentionAnchorRect(
            cursorRect = rect,
            horizontalPaddingPx = horizontalPaddingPx,
            verticalPaddingPx = verticalPaddingPx,
            horizontalScrollPx = horizontalScrollPx,
            verticalScrollPx = verticalScrollPx,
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
        val searchKey = context.prefix to context.pattern
        if (searchKey != lastSearchKey) {
            lastSearchKey = searchKey
            onSearch?.invoke(context.pattern, context.prefix)
        }
    }

    fun selectOption(option: NativeMentionOption) {
        val context = activeContext ?: return
        if (option.disabled) return
        val result = nativeMentionSelectionResult(currentText, context, option.value, sanitizedSeparator)
        syncingTextState = true
        textState.edit {
            replace(0, length, result.value)
            selection = TextRange(result.selectionEnd)
        }
        doUpdateValue(result.value)
        onSelect?.invoke(option, context.prefix)
        focusRequester.requestFocus()
        setShowMenu(false)
    }

    fun activateOption(option: NativeMentionOption) {
        val optionScope = NativeMentionPartScope(
            part = NativeMentionPart.Option,
            nodeKey = option.value,
            nodeType = NativeMentionNodeType.Option,
        )
        val builtIn = { selectOption(option) }
        if (hasMenuCustomization) {
            menuDispatcher.performClick(optionScope, builtIn)
        } else {
            builtIn()
        }
    }

    fun movePending(offset: Int): Boolean {
        if (!showMenu || enabledOptionIndices.isEmpty()) return false
        val currentPosition = enabledOptionPositions[pendingIndex] ?: -1
        val nextPosition = nativeMentionNextPendingPosition(currentPosition, offset, enabledOptionIndices.size)
        pendingIndex = enabledOptionIndices[nextPosition]
        pendingScrollSignal += 1
        return true
    }

    LaunchedEffect(isControlled, mergedValue) {
        if (isControlled) uncontrolledValue = mergedValue
    }

    LaunchedEffect(mergedValue, currentText, textState, isControlled) {
        if (mergedValue != currentText) {
            val cursor = textState.selection.end.coerceIn(0, mergedValue.length)
            syncingTextState = true
            textState.edit {
                replace(0, length, mergedValue)
                selection = TextRange(cursor)
            }
            deriveMenu(mergedValue, TextRange(cursor))
        }
    }

    LaunchedEffect(textState) {
        snapshotFlow { textState.text.toString() to textState.selection }.collect { (nextText, nextSelection) ->
            if (syncingTextState) {
                syncingTextState = false
                return@collect
            }
            if (nextText != mergedValue) {
                doUpdateValue(nextText)
            }
            deriveMenu(nextText, nextSelection)
        }
    }

    LaunchedEffect(showMenu, textScrollState) {
        snapshotFlow { textScrollState.value }.collect {
            if (showMenu) updateAnchor(textState.selection.end)
        }
    }

    LaunchedEffect(showMenu, filteredOptions) {
        if (showMenu) {
            pendingIndex = enabledOptionIndices.firstOrNull() ?: -1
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

    val controllerActions = remember(controller, controllerBinding) {
        NativeMentionControllerActions(
            focus = controllerBinding::focus,
            blur = controllerBinding::blur,
        )
    }
    SideEffect {
        controllerBinding.disabled = resolvedDisabled
        controllerBinding.focusTarget = { focusRequester.requestFocus() }
        controllerBinding.blurTarget = {
            setShowMenu(false)
            focusManager.clearFocus(force = true)
        }
        controller?.install(controllerActions)
    }
    DisposableEffect(controller, controllerActions) {
        onDispose {
            controller?.uninstall(controllerActions)
        }
    }
    val activePrefix = activeContext?.prefix
    val inputState = nativeMentionPartState(
        scope = NativeMentionInputScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = pointerHovered,
        pressed = inputDispatcher.pressedPart != null,
        focused = focused,
        selected = currentText.isNotEmpty(),
        expanded = showMenu,
        pending = loading,
        activePrefix = activePrefix,
    )
    val menuDisabled = resolvedDisabled || !menuAnimatingIn
    val menuState = nativeMentionPartState(
        scope = NativeMentionMenuScope,
        disabled = menuDisabled,
        loading = loading,
        hovered = menuRootHovered,
        pressed = menuDispatcher.pressedPart != null,
        expanded = showMenu,
        pending = loading,
        activePrefix = activePrefix,
    )
    val loadingState = nativeMentionPartState(
        scope = NativeMentionLoadingScope,
        disabled = menuDisabled,
        loading = loading,
        hovered = loadingHovered,
        pressed = menuDispatcher.pressedPart == NativeMentionLoadingScope,
        expanded = showMenu,
        pending = loading,
        activePrefix = activePrefix,
    )
    val emptyState = nativeMentionPartState(
        scope = NativeMentionEmptyScope,
        disabled = menuDisabled,
        loading = loading,
        hovered = emptyHovered,
        pressed = menuDispatcher.pressedPart == NativeMentionEmptyScope,
        expanded = showMenu,
        activePrefix = activePrefix,
    )

    NativeComponentInspection(
        component = "NativeMention",
        modifier = modifier.then(style.input?.resolve(inputState) ?: Modifier),
        part = "input",
        state = inputState.state,
        properties = nativeInspectionProperties(
            "value" to NativeInspectionRedacted,
            "type" to nativeInspectionChoice(type),
            "expanded" to nativeInspectionBoolean(showMenu),
            "loading" to nativeInspectionBoolean(loading),
            "activePrefix" to activePrefix?.let(::nativeInspectionChoice),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .nativeOnPointerEvent(PointerEventType.Enter) {
                pointerHovered = true
                if (hasInputCustomization) currentInteractions.input?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                pointerHovered = false
                if (hasInputCustomization) currentInteractions.input?.onHoverChange?.invoke(false)
            }
            .then(
                if (hasInputCustomization) {
                    Modifier
                        .onGloballyPositioned(inputDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(inputDispatcher, customizationScope, touchSlop)
                } else {
                    Modifier
                },
            )
            .nativeOnPointerEvent(PointerEventType.Release) {
                val builtIn = {
                    if (!resolvedDisabled) {
                        focusRequester.requestFocus()
                        deriveMenu(currentText, activeSelection())
                    }
                }
                if (hasInputCustomization) {
                    inputDispatcher.performPointerClick(NativeMentionInputScope, builtIn)
                } else {
                    builtIn()
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor, shape)
                .border(if (resolvedBordered) 1.dp else 0.dp, borderColor, shape)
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
                            max = maxInputHeight?.plus(verticalPadding * 2) ?: Dp.Unspecified,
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
                    state = textState,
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
                        lineHeight = textLineHeight,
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
                                        filteredOptions.getOrNull(pendingIndex)?.let(::activateOption) ?: setShowMenu(false)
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
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            deriveMenu(textState.text.toString(), textState.selection)
                        },
                    onTextLayout = {
                        textLayoutResult = it()
                        updateAnchor(textState.selection.end)
                    },
                    scrollState = textScrollState,
                    decorator = { inner ->
                        Box(contentAlignment = Alignment.TopStart) {
                            if (currentText.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = palette.textDisabled,
                                    fontSize = textFontSize,
                                    lineHeight = textLineHeight,
                                )
                            }
                            inner()
                        }
                    },
                )
            } else {
                BasicTextField(
                    state = textState,
                    enabled = !resolvedDisabled,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    interactionSource = interactionSource,
                    cursorBrush = SolidColor(caretColor),
                    textStyle = TextStyle(
                        color = if (resolvedDisabled) palette.textDisabled else palette.text,
                        lineHeight = textLineHeight,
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
                                        filteredOptions.getOrNull(pendingIndex)?.let(::activateOption) ?: setShowMenu(false)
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
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            deriveMenu(textState.text.toString(), textState.selection)
                        },
                    onTextLayout = {
                        textLayoutResult = it()
                        updateAnchor(textState.selection.end)
                    },
                    scrollState = textScrollState,
                    decorator = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (currentText.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = palette.textDisabled,
                                    fontSize = textFontSize,
                                    lineHeight = textLineHeight,
                                )
                            }
                            inner()
                        }
                    },
                )
            }
        }

        LaunchedEffect(focusedActual) {
            val previous = lastFocusState
            lastFocusState = focusedActual
            when (nativeMentionFocusTransition(previous, focusedActual)) {
                NativeMentionFocusTransition.None -> return@LaunchedEffect
                NativeMentionFocusTransition.Focus -> {
                    onFocus?.invoke(NativeMentionFocusEvent(currentText, type))
                    formFieldState.triggerFocus()
                    deriveMenu(currentText, activeSelection())
                }
                NativeMentionFocusTransition.Blur -> {
                    onBlur?.invoke(NativeMentionFocusEvent(currentText, type))
                    formFieldState.triggerBlur()
                    setShowMenu(false)
                }
            }
            if (hasInputCustomization) currentInteractions.input?.onFocusChange?.invoke(focusedActual)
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
            key(placement) {
                NativePopupLayer(
                    visible = menuAnimatingIn,
                    popupPositionProvider = menuPositionProvider,
                    exitDurationMillis = motion.durationFast,
                    onDismissRequest = { setShowMenu(false) },
                ) { popupMotion ->
                    NativeComponentInspection(
                        component = "NativeMention",
                        modifier = Modifier
                            .zIndex(20f)
                            .width(menuWidth)
                            .then(style.menu?.resolve(menuState) ?: Modifier),
                        part = "menu",
                        state = menuState.state,
                        properties = nativeInspectionProperties(
                            "placement" to nativeInspectionChoice(placement),
                            "optionCount" to nativeInspectionNumber(filteredOptions.size),
                            "loading" to nativeInspectionBoolean(loading),
                            "activePrefix" to activePrefix?.let(::nativeInspectionChoice),
                        ),
                    ) { inspectedMenuModifier ->
                    Box(
                        modifier = inspectedMenuModifier
                            .nativeOverlayScaleLayer(
                                motion = popupMotion,
                                transformOrigin = menuTransformOrigin,
                                shadowElevation = 8.dp,
                                shape = menuShape,
                            )
                            .nativeOnPointerEvent(PointerEventType.Enter) {
                                menuRootHovered = true
                                if (hasMenuCustomization) currentInteractions.menu?.onHoverChange?.invoke(true)
                            }
                            .nativeOnPointerEvent(PointerEventType.Exit) {
                                menuRootHovered = false
                                if (hasMenuCustomization) currentInteractions.menu?.onHoverChange?.invoke(false)
                            }
                            .then(
                                if (hasMenuCustomization) {
                                    Modifier
                                        .onGloballyPositioned(menuDispatcher.tracker::updateRootCoordinates)
                                        .nativePartInteractionRoot(menuDispatcher, customizationScope, touchSlop)
                                        .nativeOnPointerEvent(PointerEventType.Release) {
                                            menuDispatcher.performPointerClick(NativeMentionMenuScope) {}
                                        }
                                } else {
                                    Modifier
                                },
                            ),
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
                                        modifier = nativeTrackedPartModifier(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    horizontal = selectTokens.loadingPaddingHorizontal,
                                                    vertical = selectTokens.loadingPaddingVertical,
                                                )
                                                .then(style.loading?.resolve(loadingState) ?: Modifier)
                                                .nativePartInspection(
                                                    component = "NativeMention",
                                                    part = "loading",
                                                    state = loadingState.state,
                                                    properties = nativeInspectionProperties(
                                                        "pending" to nativeInspectionBoolean(true),
                                                    ),
                                                ),
                                            dispatcher = menuDispatcher,
                                            part = NativeMentionLoadingScope,
                                            enabled = hasMenuCustomization,
                                            hovered = loadingHovered,
                                            onHoverChange = { loadingHovered = it },
                                        ),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        NativeLoadingSpinner(size = selectTokens.loadingSize, color = palette.primary)
                                    }
                                }
                                filteredOptions.isEmpty() -> {
                                    Box(
                                        modifier = nativeTrackedPartModifier(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    horizontal = selectTokens.menuOptionHorizontalPadding,
                                                    vertical = selectTokens.loadingPaddingVertical,
                                                )
                                                .then(style.empty?.resolve(emptyState) ?: Modifier)
                                                .nativePartInspection(
                                                    component = "NativeMention",
                                                    part = "empty",
                                                    state = emptyState.state,
                                                ),
                                            dispatcher = menuDispatcher,
                                            part = NativeMentionEmptyScope,
                                            enabled = hasMenuCustomization,
                                            hovered = emptyHovered,
                                            onHoverChange = { emptyHovered = it },
                                        ),
                                    ) {
                                        if (empty != null) {
                                            empty()
                                        } else {
                                            NativeEmpty(
                                                text = locale.emptyDescription,
                                                iconColor = selectTokens.emptyText,
                                                textColor = selectTokens.emptyText,
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    NativeMentionMenu(
                                        options = filteredOptions,
                                        pendingIndex = pendingIndex,
                                        pendingScrollSignal = pendingScrollSignal,
                                        itemHeight = optionHeight,
                                        itemFontSize = menuFontSize,
                                        maxHeight = resolvedMenuMaxHeight,
                                        scrollbarEnabled = menuScrollConfig.enabled,
                                        scrollbarWidth = resolvedScrollbarWidth,
                                        renderLabel = renderLabel,
                                        onPendingChange = { pendingIndex = it },
                                        onOptionSelect = { selectOption(it) },
                                        activePrefix = activePrefix,
                                        loading = loading,
                                        style = style,
                                        dispatcher = menuDispatcher,
                                        hasCustomization = hasMenuCustomization,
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

@Composable
private fun NativeMentionMenu(
    options: List<NativeMentionOption>,
    pendingIndex: Int,
    pendingScrollSignal: Long,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    maxHeight: Dp,
    scrollbarEnabled: Boolean,
    scrollbarWidth: Dp,
    renderLabel: (@Composable (NativeMentionRenderState) -> Unit)?,
    onPendingChange: (Int) -> Unit,
    onOptionSelect: (NativeMentionOption) -> Unit,
    activePrefix: String?,
    loading: Boolean,
    style: NativeMentionStyle,
    dispatcher: NativePartInteractionDispatcher<NativeMentionPartScope>,
    hasCustomization: Boolean,
) {
    val selectTokens = NativeThemeDefaults.semantic.select
    val listState = rememberLazyListState()
    val menuHeight = (itemHeight * options.size.toFloat() + selectTokens.menuVerticalPadding * 2).coerceAtMost(maxHeight)
    LaunchedEffect(pendingIndex, pendingScrollSignal) {
        val targetIndex = pendingIndex.takeIf { it in options.indices } ?: return@LaunchedEffect
        val layoutInfo = listState.layoutInfo
        val targetInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == targetIndex }
        when {
            targetInfo == null -> listState.scrollToItem(targetIndex)
            targetInfo.offset < layoutInfo.viewportStartOffset -> {
                listState.scrollBy((targetInfo.offset - layoutInfo.viewportStartOffset).toFloat())
            }
            targetInfo.offset + targetInfo.size > layoutInfo.viewportEndOffset -> {
                listState.scrollBy((targetInfo.offset + targetInfo.size - layoutInfo.viewportEndOffset).toFloat())
            }
        }
    }
    var menuHovered by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(menuHeight)
            .nativeOnPointerEvent(PointerEventType.Enter) { menuHovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { menuHovered = false },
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
                    activePrefix = activePrefix,
                    loading = loading,
                    style = style,
                    dispatcher = dispatcher,
                    hasCustomization = hasCustomization,
                )
            }
        }
        NativeLazyVerticalScrollbar(
            state = listState,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(),
            size = scrollbarWidth,
            visible = nativeMentionScrollbarVisible(
                enabled = scrollbarEnabled,
                hovered = menuHovered,
                scrollInProgress = listState.isScrollInProgress,
            ),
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
    activePrefix: String?,
    loading: Boolean,
    style: NativeMentionStyle,
    dispatcher: NativePartInteractionDispatcher<NativeMentionPartScope>,
    hasCustomization: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val textColor = when {
        option.disabled -> tokens.optionDisabledText
        else -> palette.text
    }
    val optionScope = remember(option.value) {
        NativeMentionPartScope(
            part = NativeMentionPart.Option,
            nodeKey = option.value,
            nodeType = NativeMentionNodeType.Option,
        )
    }
    var optionHovered by remember(option.value) { mutableStateOf(false) }
    val optionState = nativeMentionPartState(
        scope = optionScope,
        disabled = option.disabled,
        loading = loading,
        hovered = optionHovered,
        pressed = dispatcher.pressedPart == optionScope,
        selected = false,
        expanded = true,
        pending = pending,
        activePrefix = activePrefix,
    )
    val activate = {
        val builtIn = { onClick() }
        if (hasCustomization) {
            dispatcher.performClick(optionScope, builtIn)
        } else {
            builtIn()
        }
    }
    val renderState = remember(option, pending, activate) {
        NativeMentionRenderState(
            option = option,
            highlighted = pending,
            onSelect = activate,
        )
    }
    NativeInternalSelectOptionRow(
        disabled = option.disabled,
        pending = pending,
        itemHeight = itemHeight,
        modifier = nativeTrackedPartModifier(
            modifier = (style.option?.resolve(optionState) ?: Modifier).nativePartInspection(
                component = "NativeMention",
                part = "option",
                stableKey = option.value,
                state = optionState.state,
                properties = nativeInspectionProperties(
                    "pending" to nativeInspectionBoolean(pending),
                    "activePrefix" to activePrefix?.let(::nativeInspectionChoice),
                ),
            ),
            dispatcher = dispatcher,
            part = optionScope,
            enabled = hasCustomization,
            hovered = optionHovered,
            onHoverChange = { optionHovered = it },
        ),
        onPending = onPending,
        onClick = activate,
    ) {
        Box(contentAlignment = Alignment.CenterStart) {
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

internal fun deriveMentionContext(
    text: String,
    selectionEnd: Int,
    separator: String,
    prefixes: List<String>,
): NativeMentionContext? {
    val end = selectionEnd.coerceIn(0, text.length)
    if (end == 0) return null
    val separatorIndex = if (separator.isEmpty()) -1 else text.lastIndexOf(separator, startIndex = end - 1)
    val lineBreakIndex = maxOf(
        text.lastIndexOf('\n', startIndex = end - 1),
        text.lastIndexOf('\r', startIndex = end - 1),
    )
    val boundaryEnd = if (separatorIndex >= lineBreakIndex && separatorIndex >= 0) {
        separatorIndex + separator.length
    } else {
        lineBreakIndex + 1
    }
    val candidates = prefixes.filter { it.isNotEmpty() }.distinct().sortedByDescending { it.length }
    var matchedPrefix: String? = null
    var matchedPatternStart = -1
    for (index in (end - 1) downTo boundaryEnd) {
        candidates.forEach { candidate ->
            val patternStart = index + candidate.length
            if (
                patternStart <= end &&
                text.startsWith(candidate, startIndex = index) &&
                (patternStart > matchedPatternStart ||
                    (patternStart == matchedPatternStart && candidate.length > matchedPrefix.orEmpty().length))
            ) {
                matchedPrefix = candidate
                matchedPatternStart = patternStart
            }
        }
    }
    val prefix = matchedPrefix ?: return null
    return NativeMentionContext(
        prefix = prefix,
        pattern = text.substring(matchedPatternStart, end),
        start = matchedPatternStart,
        end = end,
    )
}

internal fun nativeMentionIsControlled(value: String?, controlled: Boolean): Boolean {
    return controlled || value != null
}

internal fun nativeMentionResolvedValue(value: String?, uncontrolledValue: String, controlled: Boolean): String {
    return if (nativeMentionIsControlled(value, controlled)) value.orEmpty() else uncontrolledValue
}

internal fun nativeMentionSelectionResult(
    text: String,
    context: NativeMentionContext,
    optionValue: String,
    separator: String,
): NativeMentionSelectionResult {
    val start = context.start.coerceIn(0, text.length)
    val end = context.end.coerceIn(start, text.length)
    val nextEndPart = text.substring(end)
    val alreadySeparated = separator.isNotEmpty() && nextEndPart.startsWith(separator)
    val middle = optionValue + if (alreadySeparated) "" else separator
    return NativeMentionSelectionResult(
        value = text.substring(0, start) + middle + nextEndPart,
        selectionEnd = start + middle.length + if (alreadySeparated) separator.length else 0,
    )
}

internal fun nativeMentionFocusTransition(
    previous: Boolean?,
    focused: Boolean,
): NativeMentionFocusTransition = when {
    previous == focused -> NativeMentionFocusTransition.None
    previous == null && !focused -> NativeMentionFocusTransition.None
    focused -> NativeMentionFocusTransition.Focus
    else -> NativeMentionFocusTransition.Blur
}

internal fun nativeMentionAnchorRect(
    cursorRect: androidx.compose.ui.geometry.Rect,
    horizontalPaddingPx: Float,
    verticalPaddingPx: Float,
    horizontalScrollPx: Int,
    verticalScrollPx: Int,
): IntRect {
    return IntRect(
        left = (cursorRect.left + horizontalPaddingPx - horizontalScrollPx).toInt(),
        top = (cursorRect.top + verticalPaddingPx - verticalScrollPx).toInt(),
        right = (cursorRect.right + horizontalPaddingPx - horizontalScrollPx).toInt(),
        bottom = (cursorRect.bottom + verticalPaddingPx - verticalScrollPx).toInt(),
    )
}

internal fun nativeMentionNextPendingPosition(currentPosition: Int, offset: Int, targetCount: Int): Int {
    if (targetCount <= 0) return -1
    if (currentPosition !in 0 until targetCount) return if (offset >= 0) 0 else targetCount - 1
    return (currentPosition + offset).floorMod(targetCount)
}

internal fun nativeMentionResolvedMenuMaxHeight(requested: Dp, themeCap: Dp): Dp {
    return requested.coerceAtLeast(0.dp).coerceAtMost(themeCap.coerceAtLeast(0.dp))
}

internal fun nativeMentionScrollbarVisible(enabled: Boolean, hovered: Boolean, scrollInProgress: Boolean): Boolean {
    return enabled && (hovered || scrollInProgress)
}

internal fun nativeMentionLineHeightDp(lineHeight: androidx.compose.ui.unit.TextUnit, density: Density): Dp {
    return with(density) { lineHeight.toDp() }
}

private fun mentionMenuTransformOrigin(placement: NativeMentionPlacement): TransformOrigin {
    return nativePopupTransformOrigin(placement.toNativePopupPlacement())
}

private fun Int.floorMod(other: Int): Int = ((this % other) + other) % other

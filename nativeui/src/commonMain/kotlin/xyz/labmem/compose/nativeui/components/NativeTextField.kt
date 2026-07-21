package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.NativeFieldSlots
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeInputTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NaiveInputEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private const val EyeShowIcon = "drawable/input_eye_show.svg"
private const val EyeShowHoverIcon = "drawable/input_eye_show_d.svg"
private const val EyeHideIcon = "drawable/input_eye_hide.svg"
private const val EyeHideHoverIcon = "drawable/input_eye_hide_d.svg"

private fun nativeInputIsEnterKey(key: Key): Boolean {
    return key == Key.Enter || key == Key.NumPadEnter
}

/**
 * @author ltty
 */
enum class NativeInputPreviewState {
    Hover, Focused
}

/**
 * @author ltty
 */
enum class NativeInputType {
    Text,
    Password,
    Search,
    Number,
    Trim,
    Textarea,
}

/**
 * @author ltty
 */
enum class NativePasswordShowOn {
    Click,
    MouseDown,
}

/** Per-instance visual overrides for Input's stable public anatomy. */
@Immutable
data class NativeInputStyle(
    val root: NativePartStyle? = null,
    val input: NativePartStyle? = null,
    val prefix: NativePartStyle? = null,
    val suffix: NativePartStyle? = null,
    val clear: NativePartStyle? = null,
    val passwordToggle: NativePartStyle? = null,
    val count: NativePartStyle? = null,
)

/**
 * Semantic handlers for Input's stable public anatomy.
 *
 * The real text input is the only child part that owns focus. Other child
 * parts expose pointer interactions without becoming customization focus targets.
 */
@Immutable
data class NativeInputInteractions(
    val root: NativeInteractions? = null,
    val input: NativeInteractions? = null,
    val prefix: NativeInteractions? = null,
    val suffix: NativeInteractions? = null,
    val clear: NativeInteractions? = null,
    val passwordToggle: NativeInteractions? = null,
    val count: NativeInteractions? = null,
)

private enum class NativeInputPartTarget {
    Root,
    Input,
    Prefix,
    Suffix,
    Clear,
    PasswordToggle,
    Count,
}

internal enum class NativeInputOperation {
    Edit,
    Clear,
    Focus,
    Select,
    SemanticInteraction,
}

internal fun nativeInputAllowsOperation(
    operation: NativeInputOperation,
    disabled: Boolean,
    readOnly: Boolean,
    loading: Boolean,
): Boolean {
    // Loading is deliberately state-only for Input; it never disables these operations.
    return when (operation) {
        NativeInputOperation.Edit,
        NativeInputOperation.Clear -> !disabled && !readOnly
        NativeInputOperation.Focus,
        NativeInputOperation.Select,
        NativeInputOperation.SemanticInteraction -> !disabled
    }
}

internal fun nativeInputPartState(
    disabled: Boolean,
    readOnly: Boolean,
    loading: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
): NativePartState {
    return NativePartState(
        enabled = !disabled,
        disabled = disabled,
        loading = loading,
        readonly = readOnly,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
    )
}

internal fun dispatchNativeInputInteraction(
    part: NativeInteractions?,
    root: NativeInteractions?,
    partIsRoot: Boolean = false,
    kind: NativeInteractionKind,
    event: NativePointerEvent,
    builtIn: (() -> Unit)? = null,
) {
    builtIn?.invoke()
    dispatchNativeInteraction(
        part = part,
        root = root,
        partIsRoot = partIsRoot,
        kind = kind,
        event = event,
    )
}

/**
 * @author ltty
 */
enum class NativePairInputSource {
    Start,
    End,
    Clear,
}

/**
 * @author ltty
 */
data class NativePairInputMeta(
    val source: NativePairInputSource,
)

private fun applyNativeInputLimit(
    value: String,
    maxLength: Int?,
    countGraphemes: ((String) -> Int)?,
): String? {
    if (maxLength == null) return value
    return if (countGraphemes != null) {
        if (countGraphemes(value) <= maxLength) value else null
    } else {
        value.takeCodePoints(maxLength)
    }
}

fun countNativeCodePoints(value: String): Int {
    var count = 0
    var index = 0
    while (index < value.length) {
        index += value.nativeCodePointCharCountAt(index)
        count += 1
    }
    return count
}

private fun String.takeCodePoints(maxCodePoints: Int): String {
    if (maxCodePoints <= 0) return ""
    var count = 0
    var index = 0
    while (index < length && count < maxCodePoints) {
        index += nativeCodePointCharCountAt(index)
        count += 1
    }
    return substring(0, index.coerceIn(0, length))
}

private fun String.nativeCodePointCharCountAt(index: Int): Int {
    if (index < 0 || index >= length) return 0
    val first = this[index]
    return if (first.isHighSurrogate() && index + 1 < length && this[index + 1].isLowSurrogate()) {
        2
    } else {
        1
    }
}

/**
 * @author ltty
 */
@Stable
class NativeInputController {
    internal var clearAction: (() -> Unit)? = null
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null
    internal var selectAllAction: (() -> Unit)? = null
    internal var scrollToEndAction: (() -> Unit)? = null
    internal var scrollToTopAction: (() -> Unit)? = null
    internal var scrollToBottomAction: (() -> Unit)? = null

    fun clear() = clearAction?.invoke()
    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
    fun selectAll() = selectAllAction?.invoke()
    fun scrollToEnd() = scrollToEndAction?.invoke()
    fun scrollToTop() = scrollToTopAction?.invoke()
    fun scrollToBottom() = scrollToBottomAction?.invoke()
}

@Composable
fun rememberNativeInputController(): NativeInputController = remember { NativeInputController() }

internal class NativeInputGroupContext {
    private val itemKeys = mutableStateListOf<Any>()

    fun register(key: Any) {
        if (itemKeys.none { it === key }) itemKeys.add(key)
    }

    fun unregister(key: Any) {
        itemKeys.removeAll { it === key }
    }

    fun indexOf(key: Any): Int = itemKeys.indexOfFirst { it === key }

    val count: Int
        get() = itemKeys.size
}

internal val LocalNativeInputGroupContext = staticCompositionLocalOf<NativeInputGroupContext?> { null }

@Composable
fun NativeInputGroup(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val groupContext = remember { NativeInputGroupContext() }
    CompositionLocalProvider(LocalNativeInputGroupContext provides groupContext) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy((-1).dp),
            verticalAlignment = Alignment.CenterVertically,
            content = { content() },
        )
    }
}

@Composable
fun NativeInputGroupLabel(
    text: String,
    modifier: Modifier = Modifier,
    size: NativeSize? = null,
    bordered: Boolean? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val inputDefaults = NativeThemeDefaults.componentDefaults.input
    val resolvedSize = size ?: inputDefaults?.size ?: NativeSize.Medium
    val resolvedBordered = bordered ?: inputDefaults?.bordered ?: true
    val minHeight = when (resolvedSize) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val fontSize = when (resolvedSize) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val groupContext = LocalNativeInputGroupContext.current
    val groupItemKey = remember { Any() }
    DisposableEffect(groupContext, groupItemKey) {
        groupContext?.register(groupItemKey)
        onDispose { groupContext?.unregister(groupItemKey) }
    }
    val groupIndex = groupContext?.indexOf(groupItemKey) ?: -1
    val groupCount = groupContext?.count ?: 0
    val shape = nativeInputGroupShape(
        baseCorner = metrics.radiusSmall,
        inGroup = groupContext != null,
        groupIndex = groupIndex,
        groupCount = groupCount,
    )
    Box(
        modifier = modifier
            .height(minHeight)
            .background(palette.cardAlt, shape)
            .then(if (resolvedBordered) Modifier.border(1.dp, palette.border, shape) else Modifier)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (content != null) {
            content()
        } else {
            Text(text = text, color = palette.text, fontSize = fontSize)
        }
    }
}

internal fun nativeInputGroupShape(
    baseCorner: Dp,
    inGroup: Boolean,
    groupIndex: Int,
    groupCount: Int,
): RoundedCornerShape {
    return when {
        !inGroup || groupCount <= 1 || groupIndex < 0 -> RoundedCornerShape(baseCorner)
        groupIndex == 0 -> RoundedCornerShape(
            topStart = baseCorner,
            bottomStart = baseCorner,
            topEnd = 0.dp,
            bottomEnd = 0.dp,
        )
        groupIndex == groupCount - 1 -> RoundedCornerShape(
            topStart = 0.dp,
            bottomStart = 0.dp,
            topEnd = baseCorner,
            bottomEnd = baseCorner,
        )
        else -> RoundedCornerShape(0.dp)
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    type: NativeInputType = NativeInputType.Text,
    password: Boolean = false,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    disabled: Boolean? = null,
    readOnly: Boolean = false,
    round: Boolean = false,
    bordered: Boolean? = null,
    clearable: Boolean? = null,
    loading: Boolean? = null,
    showCount: Boolean = false,
    maxLength: Int? = null,
    countGraphemes: ((String) -> Int)? = null,
    allowInput: ((String) -> Boolean)? = null,
    countFormatter: ((Int, Int?) -> String)? = null,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign = TextAlign.Start,
    contentHorizontalPadding: Dp? = null,
    singleLine: Boolean = true,
    rows: Int = 3,
    autosize: Boolean = false,
    resizable: Boolean = true,
    minRows: Int = 3,
    maxRows: Int? = null,
    onEnter: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onChange: ((String) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onKeyDown: ((Key) -> Boolean)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null,
    previewState: NativeInputPreviewState? = null,
    slots: NativeFieldSlots = NativeFieldSlots(),
    showPasswordToggle: Boolean = false,
    showPasswordOn: NativePasswordShowOn? = null,
    passwordVisibleIcon: (@Composable () -> Unit)? = null,
    passwordInvisibleIcon: (@Composable () -> Unit)? = null,
    controller: NativeInputController? = null,
    passivelyActivated: Boolean = false,
    onKeyUp: ((Key) -> Boolean)? = null,
    loadingBeforeSuffix: Boolean = true,
    style: NativeInputStyle = NativeInputStyle(),
    interactions: NativeInputInteractions = NativeInputInteractions(),
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val inputTokens = NativeThemeDefaults.semantic.input
    val inputDefaults = NativeThemeDefaults.componentDefaults.input
    val resolvedPlaceholder = placeholder ?: NativeThemeDefaults.locale.inputPlaceholder
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
        defaultSize = inputDefaults?.size ?: NativeSize.Medium,
    )
    val interactionSource = remember { MutableInteractionSource() }
    val wrapperInteractionSource = remember { MutableInteractionSource() }
    val focusedActual by interactionSource.collectIsFocusedAsState()
    var pointerHovered by remember { mutableStateOf(false) }
    val textScrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }
    val wrapperFocusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    var wrapperFocused by remember { mutableStateOf(false) }
    var passivelyActivatedState by remember(passivelyActivated) { mutableStateOf(!passivelyActivated) }
    var pendingInnerFocus by remember(passivelyActivated) { mutableStateOf(false) }
    var inputHovered by remember { mutableStateOf(false) }
    var prefixHovered by remember { mutableStateOf(false) }
    var suffixHovered by remember { mutableStateOf(false) }
    var clearHovered by remember { mutableStateOf(false) }
    var passwordToggleHovered by remember { mutableStateOf(false) }
    var countHovered by remember { mutableStateOf(false) }
    var rootPointerPressed by remember { mutableStateOf(false) }
    var pressedPart by remember { mutableStateOf<NativeInputPartTarget?>(null) }
    val interactionTracker = remember { NativePartInteractionTracker(NativeInputPartTarget.Root) }
    val interactionCoroutineScope = rememberCoroutineScope()
    var longPressJob by remember { mutableStateOf<Job?>(null) }
    var longPressFired by remember { mutableStateOf(false) }
    var pendingPressPosition by remember { mutableStateOf<Offset?>(null) }
    var pendingPrimarySnapshot by remember {
        mutableStateOf<NativePartPointerSnapshot<NativeInputPartTarget>?>(null)
    }
    var pendingContextSnapshot by remember {
        mutableStateOf<NativePartPointerSnapshot<NativeInputPartTarget>?>(null)
    }
    var primaryGestureActive by remember { mutableStateOf(false) }
    var suppressedBuiltInClickPart by remember { mutableStateOf<NativeInputPartTarget?>(null) }
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)

    val resolvedType = when {
        password -> NativeInputType.Password
        else -> type
    }
    val resolvedSize = formFieldState.size
    val resolvedDisabled = formFieldState.disabled
    val resolvedStatus = formFieldState.status
    val resolvedBordered = bordered ?: inputDefaults?.bordered ?: true
    val resolvedClearable = clearable ?: inputDefaults?.clearable ?: false
    val loadingDefined = loading != null
    val loadingActive = loading == true
    val canEdit = nativeInputAllowsOperation(
        operation = NativeInputOperation.Edit,
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
    )
    val canClear = nativeInputAllowsOperation(
        operation = NativeInputOperation.Clear,
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
    )
    val allowsFocus = nativeInputAllowsOperation(
        operation = NativeInputOperation.Focus,
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
    )
    val canSelect = nativeInputAllowsOperation(
        operation = NativeInputOperation.Select,
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
    )
    val canDispatchOperations = nativeInputAllowsOperation(
        operation = NativeInputOperation.SemanticInteraction,
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
    )
    val multiline = resolvedType == NativeInputType.Textarea || !singleLine
    val inputGroupContext = LocalNativeInputGroupContext.current
    val inputGroupItemKey = remember { Any() }
    DisposableEffect(inputGroupContext, inputGroupItemKey) {
        inputGroupContext?.register(inputGroupItemKey)
        onDispose { inputGroupContext?.unregister(inputGroupItemKey) }
    }
    val inputGroupIndex = inputGroupContext?.indexOf(inputGroupItemKey) ?: -1
    val inputGroupCount = inputGroupContext?.count ?: 0

    val inputActivated = !passivelyActivated || passivelyActivatedState
    val focused = !resolvedDisabled && (
        previewState == NativeInputPreviewState.Focused ||
            focusedActual ||
            (passivelyActivated && wrapperFocused)
        )
    val hovered = !resolvedDisabled && when (previewState) {
        NativeInputPreviewState.Hover -> true
        NativeInputPreviewState.Focused -> true
        null -> pointerHovered
    }
    var passwordVisible by remember { mutableStateOf(false) }

    val statusColor = when (resolvedStatus) {
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
        else -> inputTokens.border
    }
    val activeBorderColor = when (resolvedStatus) {
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
        else -> palette.primaryHover
    }
    val caretColor = when (resolvedStatus) {
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
        else -> palette.primary
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> inputTokens.borderDisabled
            focused -> activeBorderColor
            resolvedStatus == NativeStatus.Warning || resolvedStatus == NativeStatus.Error -> statusColor
            hovered -> inputTokens.borderHover
            else -> inputTokens.border
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> inputTokens.backgroundDisabled
            hovered && !focused -> inputTokens.backgroundHover
            else -> inputTokens.background
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputBackground",
    )
    val focusAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputFocusAlpha",
    )
    val lineHeight = when (resolvedSize) {
        NativeSize.Tiny -> 16.dp
        NativeSize.Small -> 18.dp
        NativeSize.Medium -> 20.dp
        NativeSize.Large -> 22.dp
    }
    val fixedRows = rows.coerceAtLeast(1)
    val minRowsValue = minRows.coerceAtLeast(1)
    val maxRowsValue = maxRows?.coerceAtLeast(minRowsValue)

    val baseCorner = if (round && !multiline) 999.dp else metrics.radiusSmall
    val shape = nativeInputGroupShape(
        baseCorner = baseCorner,
        inGroup = inputGroupContext != null,
        groupIndex = inputGroupIndex,
        groupCount = inputGroupCount,
    )
    val singleMinHeight = when (resolvedSize) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val fixedInputHeight = lineHeight * fixedRows
    val minInputHeight = lineHeight * minRowsValue
    val maxInputHeight = maxRowsValue?.let { lineHeight * it }
    val multiMinHeight = if (autosize) minInputHeight else fixedInputHeight
    val multiMaxHeight = if (autosize) maxInputHeight else fixedInputHeight
    val counterReserve = 0.dp
    val minHeight = if (multiline) multiMinHeight + 20.dp + counterReserve else singleMinHeight
    var resizedHeight by remember(multiline, autosize, rows, resolvedSize, showCount) { mutableStateOf<Dp?>(null) }
    val currentTextareaHeight = if (multiline && !autosize) {
        (resizedHeight ?: minHeight).coerceAtLeast(minHeight)
    } else {
        minHeight
    }
    val latestTextareaHeight by rememberUpdatedState(currentTextareaHeight)

    val horizontalPadding = contentHorizontalPadding ?: when (resolvedSize) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 12.dp
        NativeSize.Large -> 14.dp
    }
    val verticalPadding = if (multiline) {
        if (resolvedSize == NativeSize.Tiny) 8.dp else 10.dp
    } else when (resolvedSize) {
        NativeSize.Tiny -> 4.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 7.dp
        NativeSize.Large -> 9.dp
    }
    val textFontSize = when (resolvedSize) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val inputTextStyle = MaterialTheme.typography.bodyMedium.merge(
        TextStyle(
            color = if (resolvedDisabled) palette.textDisabled else palette.text,
            lineHeight = lineHeight.value.sp,
            fontSize = textFontSize,
            textDecoration = textDecoration,
            textAlign = textAlign,
        ),
    )
    val textBoxAlignment = when (textAlign) {
        TextAlign.Center -> Alignment.Center
        TextAlign.End, TextAlign.Right -> Alignment.CenterEnd
        else -> Alignment.CenterStart
    }

    val prefixSlot = when {
        slots.prefix != null -> slots.prefix
        resolvedType == NativeInputType.Search -> ({ NativeInputSearchIcon(color = palette.textMuted) })
        else -> null
    }

    val countValue: (String) -> Int = countGraphemes ?: ::countNativeCodePoints
    val effectiveMaxLength = maxLength
    val displayValue = applyNativeInputLimit(value, effectiveMaxLength, countGraphemes) ?: value
    var fieldValue by remember { mutableStateOf(TextFieldValue(displayValue)) }
    val multilineState = rememberTextFieldState(initialText = displayValue)
    var syncingMultilineState by remember { mutableStateOf(false) }
    var lastAcceptedMultilineText by remember { mutableStateOf(displayValue) }
    var lastFocusState by remember { mutableStateOf<Boolean?>(null) }
    var lastInputFocusState by remember { mutableStateOf<Boolean?>(null) }
    var focusValueSnapshot by remember { mutableStateOf(displayValue) }
    val currentText = if (multiline) multilineState.text.toString() else fieldValue.text
    val showClear = resolvedClearable && currentText.isNotEmpty() && (focused || hovered) && canClear

    fun partInteractions(part: NativeInputPartTarget): NativeInteractions? {
        return when (part) {
            NativeInputPartTarget.Root -> currentInteractions.root
            NativeInputPartTarget.Input -> currentInteractions.input
            NativeInputPartTarget.Prefix -> currentInteractions.prefix
            NativeInputPartTarget.Suffix -> currentInteractions.suffix
            NativeInputPartTarget.Clear -> currentInteractions.clear
            NativeInputPartTarget.PasswordToggle -> currentInteractions.passwordToggle
            NativeInputPartTarget.Count -> currentInteractions.count
        }
    }

    fun dispatchPartInteraction(
        snapshot: NativePartPointerSnapshot<NativeInputPartTarget>,
        kind: NativeInteractionKind,
        builtIn: (() -> Unit)? = null,
    ): NativePointerEvent {
        val event = snapshot.toEvent()
        dispatchNativeInputInteraction(
            part = partInteractions(snapshot.part),
            root = currentInteractions.root,
            partIsRoot = snapshot.part == NativeInputPartTarget.Root,
            kind = kind,
            event = event,
            builtIn = builtIn,
        )
        return event
    }

    fun cancelPendingGesture(resetLongPress: Boolean) {
        longPressJob?.cancel()
        longPressJob = null
        interactionTracker.cancelPending()
        pendingPressPosition = null
        pendingPrimarySnapshot = null
        pendingContextSnapshot = null
        primaryGestureActive = false
        rootPointerPressed = false
        pressedPart = null
        if (resetLongPress) longPressFired = false
    }

    fun performPrimaryInteraction(
        snapshot: NativePartPointerSnapshot<NativeInputPartTarget>,
        builtIn: (() -> Unit)? = null,
    ) {
        dispatchPartInteraction(snapshot, NativeInteractionKind.Click, builtIn)
        if (interactionTracker.isDoubleClick(snapshot)) {
            dispatchPartInteraction(snapshot, NativeInteractionKind.DoubleClick)
        }
    }

    fun performBuiltInPartInteraction(
        part: NativeInputPartTarget,
        builtIn: () -> Unit,
    ) {
        val pending = pendingPrimarySnapshot?.takeIf {
            it.part == part && interactionTracker.isPartTracked(it.part)
        }
        pendingPrimarySnapshot = null
        primaryGestureActive = false
        val suppressClick = longPressFired || suppressedBuiltInClickPart == part
        suppressedBuiltInClickPart = null
        if (!canDispatchOperations || suppressClick) return
        val snapshot = pending ?: NativePartPointerSnapshot(
            part = part,
            position = Offset.Zero,
            button = NativePointerButton.Keyboard,
            modifiers = NativeKeyModifiers(),
        )
        performPrimaryInteraction(snapshot = snapshot, builtIn = builtIn)
    }

    DisposableEffect(Unit) {
        onDispose { cancelPendingGesture(resetLongPress = true) }
    }

    LaunchedEffect(displayValue) {
        if (multiline) {
            lastAcceptedMultilineText = displayValue
            if (multilineState.text.toString() != displayValue) {
                syncingMultilineState = true
                multilineState.edit {
                    replace(0, length, displayValue)
                    selection = TextRange(displayValue.length)
                }
            }
        } else if (fieldValue.text != displayValue) {
            fieldValue = nativeTextFieldValueWithPreservedSelection(fieldValue, displayValue)
        }
    }

    LaunchedEffect(multiline, resolvedType, allowInput, effectiveMaxLength) {
        if (!multiline) return@LaunchedEffect
        snapshotFlow { multilineState.text.toString() }.collect { nextRawValue ->
            if (syncingMultilineState) {
                syncingMultilineState = false
                return@collect
            }

            val transformed = when (resolvedType) {
                NativeInputType.Number -> {
                    if (
                        nextRawValue == "" ||
                        nextRawValue == "-" ||
                        Regex("^-?\\d*(\\.\\d*)?$").matches(nextRawValue)
                    ) {
                        nextRawValue
                    } else {
                        lastAcceptedMultilineText
                    }
                }
                NativeInputType.Trim -> nextRawValue.trim()
                else -> nextRawValue
            }

            val limitedValue = applyNativeInputLimit(transformed, effectiveMaxLength, countGraphemes)
            val allowed = (allowInput?.invoke(transformed) ?: true) && limitedValue != null
            val finalValue = if (allowed) limitedValue else lastAcceptedMultilineText

            if (finalValue != nextRawValue) {
                syncingMultilineState = true
                multilineState.edit {
                    replace(0, length, finalValue)
                    selection = TextRange(finalValue.length)
                }
            }

            if (finalValue != lastAcceptedMultilineText) {
                lastAcceptedMultilineText = finalValue
                onValueChange(finalValue)
                formFieldState.triggerInput()
            }
        }
    }

    LaunchedEffect(focused) {
        val previous = lastFocusState
        lastFocusState = focused
        if (previous == null || previous == focused) return@LaunchedEffect
        onFocusChange?.invoke(focused)
        if (focused) {
            onFocus?.invoke()
            formFieldState.triggerFocus()
        } else {
            if (passivelyActivated) {
                passivelyActivatedState = false
            }
            onBlur?.invoke()
            formFieldState.triggerBlur()
        }
    }

    LaunchedEffect(passivelyActivated, inputActivated, pendingInnerFocus, resolvedDisabled) {
        if (passivelyActivated && inputActivated && pendingInnerFocus && !resolvedDisabled) {
            focusRequester.requestFocus()
            pendingInnerFocus = false
        }
    }

    LaunchedEffect(focusedActual) {
        val previous = lastInputFocusState
        lastInputFocusState = focusedActual
        if (previous == null) return@LaunchedEffect
        if (focusedActual) {
            focusValueSnapshot = if (multiline) multilineState.text.toString() else fieldValue.text
        } else {
            val latestText = if (multiline) multilineState.text.toString() else fieldValue.text
            if (previous && focusValueSnapshot != latestText) {
                onChange?.invoke(latestText)
                formFieldState.triggerChange()
            }
        }
        if (previous != focusedActual) {
            dispatchNativeFocusChange(
                part = currentInteractions.input,
                root = currentInteractions.root,
                partIsRoot = false,
                focused = focusedActual,
            )
        }
    }

    fun performClear() {
        if (!canClear) return
        if (multiline) {
            syncingMultilineState = true
            multilineState.edit {
                replace(0, length, "")
                selection = TextRange.Zero
            }
            lastAcceptedMultilineText = ""
        } else {
            fieldValue = TextFieldValue("")
        }
        onClear?.invoke()
        onValueChange("")
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    LaunchedEffect(controller, resolvedDisabled, readOnly, multiline) {
        controller?.clearAction = {
            performClear()
        }
        controller?.focusAction = {
            if (allowsFocus) {
                if (passivelyActivated) {
                    wrapperFocusRequester.requestFocus()
                } else {
                    focusRequester.requestFocus()
                }
            }
        }
        controller?.blurAction = { focusManager.clearFocus(force = true) }
        controller?.selectAllAction = {
            if (canSelect) {
                if (multiline) {
                    val text = multilineState.text.toString()
                    multilineState.edit { selection = TextRange(0, text.length) }
                } else {
                    val text = fieldValue.text
                    fieldValue = fieldValue.copy(selection = TextRange(0, text.length))
                }
            }
        }
        controller?.scrollToEndAction = {
            if (canSelect) {
                if (multiline) {
                    val end = multilineState.text.length
                    multilineState.edit { selection = TextRange(end) }
                    focusRequester.requestFocus()
                } else {
                    val end = fieldValue.text.length
                    fieldValue = fieldValue.copy(selection = TextRange(end))
                    focusRequester.requestFocus()
                }
            }
        }
        controller?.scrollToTopAction = {
            if (canSelect && multiline) {
                multilineState.edit { selection = TextRange.Zero }
                focusRequester.requestFocus()
            }
        }
        controller?.scrollToBottomAction = {
            if (canSelect && multiline) {
                val end = multilineState.text.length
                multilineState.edit { selection = TextRange(end) }
                focusRequester.requestFocus()
            }
        }
    }
    DisposableEffect(controller) {
        onDispose {
            controller?.clearAction = null
            controller?.focusAction = null
            controller?.blurAction = null
            controller?.selectAllAction = null
            controller?.scrollToEndAction = null
            controller?.scrollToTopAction = null
            controller?.scrollToBottomAction = null
        }
    }

    val textBodyHeight = if (multiline && !autosize) {
        (currentTextareaHeight - verticalPadding * 2 - counterReserve).coerceAtLeast(fixedInputHeight)
    } else {
        fixedInputHeight
    }
    val textBodyModifier = when {
        !multiline -> Modifier.fillMaxWidth()
        autosize && maxInputHeight != null -> Modifier.fillMaxWidth().heightIn(min = minInputHeight, max = maxInputHeight)
        autosize -> Modifier.fillMaxWidth().heightIn(min = minInputHeight)
        else -> Modifier.fillMaxWidth().height(textBodyHeight)
    }
    val textContentScrollable = multiline && (!autosize || maxRowsValue != null)
    val hasTextareaOverflow = textContentScrollable && textScrollState.maxValue > 0
    val showTextareaScrollbar = hasTextareaOverflow && hovered
    val canResizeTextarea = multiline && !autosize && resizable && canEdit
    val countTextStyle = MaterialTheme.typography.bodySmall.merge(
        TextStyle(
            color = if (resolvedDisabled) palette.textDisabled else palette.textMuted,
            fontSize = when (resolvedSize) {
                NativeSize.Tiny -> 10.sp
                NativeSize.Small -> 12.sp
                NativeSize.Medium -> 12.sp
                NativeSize.Large -> 13.sp
            },
            lineHeight = 18.sp,
        ),
    )
    val singleAutosizeWidth = if (!multiline && autosize) {
        val measuredText = displayValue.ifEmpty { " " }
        val measuredWidth = textMeasurer.measure(
            text = measuredText,
            style = inputTextStyle,
            maxLines = 1,
        ).size.width
        with(density) { measuredWidth.toDp() + horizontalPadding * 2 + 2.dp }
            .coerceAtLeast(singleMinHeight)
    } else {
        null
    }
    val rootWidthModifier = if (singleAutosizeWidth != null) {
        Modifier.width(singleAutosizeWidth)
    } else {
        Modifier.fillMaxWidth()
    }
    val passwordToggleOn = (showPasswordOn ?: if (showPasswordToggle) NativePasswordShowOn.Click else null)
        ?.takeIf { resolvedType == NativeInputType.Password && !loadingActive }
    val hasPasswordToggle = passwordToggleOn != null
    val partInteractionValues = listOf(
        interactions.root,
        interactions.input,
        interactions.prefix,
        interactions.suffix,
        interactions.clear,
        interactions.passwordToggle,
        interactions.count,
    )
    val hasPrimaryInteractionCallbacks = partInteractionValues.any {
        it?.onClick != null || it?.onDoubleClick != null
    }
    val hasCustomization = style != NativeInputStyle() || interactions != NativeInputInteractions()
    val activePartTargets = buildSet {
        if (style.input != null || interactions.input != null) add(NativeInputPartTarget.Input)
        if (prefixSlot != null && (style.prefix != null || interactions.prefix != null)) {
            add(NativeInputPartTarget.Prefix)
        }
        if (slots.suffix != null && (style.suffix != null || interactions.suffix != null)) {
            add(NativeInputPartTarget.Suffix)
        }
        if (showClear && (style.clear != null || interactions.clear != null || hasPrimaryInteractionCallbacks)) {
            add(NativeInputPartTarget.Clear)
        }
        if (
            hasPasswordToggle &&
            (style.passwordToggle != null || interactions.passwordToggle != null || hasPrimaryInteractionCallbacks)
        ) {
            add(NativeInputPartTarget.PasswordToggle)
        }
        if (showCount && (style.count != null || interactions.count != null)) {
            add(NativeInputPartTarget.Count)
        }
    }
    val interactionGestureSignature = partInteractionValues.flatMap { value ->
        listOf(
            value?.onClick != null,
            value?.onDoubleClick != null,
            value?.onContextClick != null,
            value?.onLongPress != null,
            value?.contextMenuBehavior,
        )
    }
    SideEffect {
        interactionTracker.retainParts(activePartTargets)
    }
    LaunchedEffect(resolvedDisabled, hasCustomization, activePartTargets, interactionGestureSignature) {
        cancelPendingGesture(resetLongPress = true)
        suppressedBuiltInClickPart = null
        if (NativeInputPartTarget.Input !in activePartTargets) inputHovered = false
        if (NativeInputPartTarget.Prefix !in activePartTargets) prefixHovered = false
        if (NativeInputPartTarget.Suffix !in activePartTargets) suffixHovered = false
        if (NativeInputPartTarget.Clear !in activePartTargets) clearHovered = false
        if (NativeInputPartTarget.PasswordToggle !in activePartTargets) passwordToggleHovered = false
        if (NativeInputPartTarget.Count !in activePartTargets) countHovered = false
    }

    val rootCustomizationHovered = when (previewState) {
        NativeInputPreviewState.Hover,
        NativeInputPreviewState.Focused -> true
        null -> pointerHovered
    }
    val rootPartState = nativeInputPartState(
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
        hovered = rootCustomizationHovered,
        pressed = rootPointerPressed,
        focused = focused,
    )
    val inputPartState = nativeInputPartState(
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
        hovered = inputHovered,
        pressed = pressedPart == NativeInputPartTarget.Input,
        focused = focused,
    )
    val prefixPartState = nativeInputPartState(
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
        hovered = prefixHovered,
        pressed = pressedPart == NativeInputPartTarget.Prefix,
    )
    val suffixPartState = nativeInputPartState(
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
        hovered = suffixHovered,
        pressed = pressedPart == NativeInputPartTarget.Suffix,
    )
    val clearPartState = nativeInputPartState(
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
        hovered = clearHovered,
        pressed = pressedPart == NativeInputPartTarget.Clear,
    )
    val passwordTogglePartState = nativeInputPartState(
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
        hovered = passwordToggleHovered,
        pressed = pressedPart == NativeInputPartTarget.PasswordToggle,
    )
    val countPartState = nativeInputPartState(
        disabled = resolvedDisabled,
        readOnly = readOnly,
        loading = loadingActive,
        hovered = countHovered,
        pressed = pressedPart == NativeInputPartTarget.Count,
    )
    val rootStyleModifier = style.root?.resolve(rootPartState) ?: Modifier
    val inputStyleModifier = style.input?.resolve(inputPartState) ?: Modifier
    val prefixStyleModifier = style.prefix?.resolve(prefixPartState) ?: Modifier
    val suffixStyleModifier = style.suffix?.resolve(suffixPartState) ?: Modifier
    val clearStyleModifier = style.clear?.resolve(clearPartState) ?: Modifier
    val passwordToggleStyleModifier = style.passwordToggle?.resolve(passwordTogglePartState) ?: Modifier
    val countStyleModifier = style.count?.resolve(countPartState) ?: Modifier

    @Composable
    fun Modifier.inputPartTarget(
        part: NativeInputPartTarget,
        onHoverChange: (Boolean) -> Unit,
    ): Modifier {
        val inspected = nativePartInspection(
            component = "NativeInput",
            part = when (part) {
                NativeInputPartTarget.Root -> "root"
                NativeInputPartTarget.Input -> "input"
                NativeInputPartTarget.Prefix -> "prefix"
                NativeInputPartTarget.Suffix -> "suffix"
                NativeInputPartTarget.Clear -> "clear"
                NativeInputPartTarget.PasswordToggle -> "passwordToggle"
                NativeInputPartTarget.Count -> "count"
            },
            state = when (part) {
                NativeInputPartTarget.Root -> rootPartState
                NativeInputPartTarget.Input -> inputPartState
                NativeInputPartTarget.Prefix -> prefixPartState
                NativeInputPartTarget.Suffix -> suffixPartState
                NativeInputPartTarget.Clear -> clearPartState
                NativeInputPartTarget.PasswordToggle -> passwordTogglePartState
                NativeInputPartTarget.Count -> countPartState
            },
        )
        val partHovered = when (part) {
            NativeInputPartTarget.Root -> pointerHovered
            NativeInputPartTarget.Input -> inputHovered
            NativeInputPartTarget.Prefix -> prefixHovered
            NativeInputPartTarget.Suffix -> suffixHovered
            NativeInputPartTarget.Clear -> clearHovered
            NativeInputPartTarget.PasswordToggle -> passwordToggleHovered
            NativeInputPartTarget.Count -> countHovered
        }
        return nativeTrackedInteractionTarget(
            modifier = inspected,
            tracker = interactionTracker,
            part = part,
            enabled = part in activePartTargets,
            hovered = partHovered,
            onHoverChange = onHoverChange,
            resolveInteractions = ::partInteractions,
            onRemovePart = {
                interactionTracker.removePart(it)
                cancelPendingGesture(resetLongPress = true)
            },
        )
    }

    val rootCustomizationModifier = if (hasCustomization) {
        Modifier
            .onGloballyPositioned(interactionTracker::updateRootCoordinates)
            .nativeOnPointerEvent(PointerEventType.Press, pass = PointerEventPass.Initial) { pointerEvent ->
                if (!canDispatchOperations) {
                    cancelPendingGesture(resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || change.isConsumed) {
                    cancelPendingGesture(resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                cancelPendingGesture(resetLongPress = true)
                suppressedBuiltInClickPart = null
                val snapshot = interactionTracker.snapshot(pointerEvent)
                when (snapshot.button) {
                    NativePointerButton.Secondary -> {
                        pendingContextSnapshot = snapshot
                        pendingPressPosition = snapshot.position
                        rootPointerPressed = true
                        pressedPart = snapshot.part
                    }
                    NativePointerButton.Primary,
                    NativePointerButton.Touch -> {
                        pendingPrimarySnapshot = snapshot
                        pendingPressPosition = snapshot.position
                        primaryGestureActive = true
                        rootPointerPressed = true
                        pressedPart = snapshot.part
                        if (
                            partInteractions(snapshot.part)?.onLongPress != null ||
                            currentInteractions.root?.onLongPress != null
                        ) {
                            longPressJob = interactionCoroutineScope.launch {
                                delay(500L)
                                if (
                                    primaryGestureActive &&
                                    interactionTracker.isPartTracked(snapshot.part) &&
                                    canDispatchOperations
                                ) {
                                    longPressFired = true
                                    dispatchPartInteraction(snapshot, NativeInteractionKind.LongPress)
                                }
                            }
                        }
                    }
                    else -> cancelPendingGesture(resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Move, pass = PointerEventPass.Final) { pointerEvent ->
                val origin = pendingPressPosition ?: return@nativeOnPointerEvent
                val change = pointerEvent.changes.firstOrNull()
                if (
                    shouldCancelNativePointerGesture(
                        pressPosition = origin,
                        currentPosition = change?.position,
                        consumed = change?.isConsumed ?: true,
                        touchSlop = touchSlop,
                    )
                ) {
                    cancelPendingGesture(resetLongPress = true)
                    suppressedBuiltInClickPart = null
                }
            }
            .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) { pointerEvent ->
                if (!canDispatchOperations || pointerEvent.changes.firstOrNull() == null) {
                    cancelPendingGesture(resetLongPress = true)
                    suppressedBuiltInClickPart = null
                    return@nativeOnPointerEvent
                }
                longPressJob?.cancel()
                longPressJob = null
                val contextSnapshot = pendingContextSnapshot?.takeIf {
                    interactionTracker.isPartTracked(it.part)
                }
                val primarySnapshot = if (primaryGestureActive) {
                    pendingPrimarySnapshot?.takeIf { interactionTracker.isPartTracked(it.part) }
                } else {
                    null
                }
                val suppressPrimaryClick = longPressFired
                val builtInTarget = primarySnapshot?.part == NativeInputPartTarget.Clear ||
                    primarySnapshot?.part == NativeInputPartTarget.PasswordToggle
                if (suppressPrimaryClick && builtInTarget) {
                    suppressedBuiltInClickPart = primarySnapshot.part
                }
                pendingContextSnapshot = null
                pendingPrimarySnapshot = null
                pendingPressPosition = null
                primaryGestureActive = false
                rootPointerPressed = false
                pressedPart = null
                longPressFired = false

                if (contextSnapshot != null) {
                    val event = dispatchPartInteraction(contextSnapshot, NativeInteractionKind.ContextClick)
                    val suppressDefault = event.isConsumed ||
                        partInteractions(contextSnapshot.part).suppressesDefaultContextMenu() ||
                        currentInteractions.root.suppressesDefaultContextMenu()
                    if (suppressDefault) pointerEvent.changes.forEach { it.consume() }
                } else if (
                    primarySnapshot != null &&
                    !suppressPrimaryClick &&
                    !builtInTarget &&
                    hasPrimaryInteractionCallbacks
                ) {
                    performPrimaryInteraction(primarySnapshot)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                cancelPendingGesture(resetLongPress = true)
                suppressedBuiltInClickPart = null
            }
    } else {
        Modifier
    }

    NativeComponentInspection(
        component = "NativeInput",
        modifier = modifier,
        state = rootPartState,
        properties = nativeInspectionProperties(
            "value" to NativeInspectionRedacted,
            "type" to nativeInspectionChoice(resolvedType),
            "size" to nativeInspectionChoice(resolvedSize),
            "status" to nativeInspectionChoice(resolvedStatus),
            "readOnly" to nativeInspectionBoolean(readOnly),
            "multiline" to nativeInspectionBoolean(multiline),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .then(rootWidthModifier)
            .zIndex(if (focused || hovered) 1f else 0f)
            .focusRequester(wrapperFocusRequester)
            .onFocusChanged { wrapperFocused = it.isFocused }
            .then(
                if (passivelyActivated) {
                    Modifier.focusable(enabled = !resolvedDisabled, interactionSource = wrapperInteractionSource)
                } else {
                    Modifier
                }
            )
            .onPreviewKeyEvent { event ->
                if (!passivelyActivated || inputActivated) return@onPreviewKeyEvent false
                when (event.type) {
                    KeyEventType.KeyDown -> {
                        if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                        when (event.key) {
                            Key.Enter,
                            Key.NumPadEnter -> {
                                pendingInnerFocus = true
                                passivelyActivatedState = true
                                true
                            }
                            Key.Escape -> {
                                pendingInnerFocus = false
                                passivelyActivatedState = false
                                wrapperFocusRequester.requestFocus()
                                true
                            }
                            else -> false
                        }
                    }
                    KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                    else -> false
                }
            }
            .nativeOnPointerEvent(PointerEventType.Enter) {
                if (!pointerHovered) {
                    pointerHovered = true
                    currentInteractions.root?.onHoverChange?.invoke(true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                if (pointerHovered) {
                    pointerHovered = false
                    currentInteractions.root?.onHoverChange?.invoke(false)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Press) {
                if (passivelyActivated && !inputActivated && !resolvedDisabled) {
                    wrapperFocusRequester.requestFocus()
                }
            }
            .then(if (resolvedDisabled) Modifier.pointerHoverIcon(NativePointerIcons.Disabled) else Modifier)
            .background(backgroundColor, shape)
            .border(if (resolvedBordered) 1.dp else 0.dp, borderColor, shape)
            .drawWithContent {
                drawContent()
                val baseRadius = if (round && !multiline) this.size.height / 2f else metrics.radiusSmall.toPx()
                if (focusAlpha > 0f && resolvedBordered) {
                    val ringStroke = 2.dp.toPx()
                    val ringColor = activeBorderColor.copy(alpha = 0.2f * focusAlpha)
                    val inset = -ringStroke / 2f
                    drawRoundRect(
                        color = ringColor,
                        topLeft = Offset(inset, inset),
                        size = Size(this.size.width + ringStroke, this.size.height + ringStroke),
                        cornerRadius = CornerRadius(
                            x = (baseRadius - inset).coerceAtLeast(0f),
                            y = (baseRadius - inset).coerceAtLeast(0f),
                        ),
                        style = Stroke(width = ringStroke),
                    )
                }
            }
            .then(rootStyleModifier)
            .then(rootCustomizationModifier)
            .then(
                when {
                    !multiline -> Modifier.height(singleMinHeight)
                    autosize && multiMaxHeight != null -> Modifier
                        .defaultMinSize(minHeight = minHeight)
                        .heightIn(min = minHeight, max = multiMaxHeight + 20.dp + counterReserve)
                    autosize -> Modifier
                        .defaultMinSize(minHeight = minHeight)
                        .heightIn(min = minHeight)
                    else -> Modifier.height(currentTextareaHeight)
                }
            )
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart,
    ) {
        val currentCount = countValue(currentText)
        val countText = countFormatter?.invoke(currentCount, effectiveMaxLength)
            ?: if (effectiveMaxLength != null) {
                "$currentCount / $effectiveMaxLength"
            } else {
                currentCount.toString()
            }

        if (multiline) {
            Box(modifier = textBodyModifier) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = if (hasTextareaOverflow) 6.dp else 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    prefixSlot?.let {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = prefixStyleModifier
                                .inputPartTarget(NativeInputPartTarget.Prefix) { prefixHovered = it }
                                .padding(top = 2.dp),
                        ) {
                            it()
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(inputStyleModifier)
                            .inputPartTarget(NativeInputPartTarget.Input) { inputHovered = it }
                            .clipToBounds(),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        if (currentText.isEmpty() && resolvedPlaceholder.isNotEmpty()) {
                            Text(
                                text = resolvedPlaceholder,
                                color = palette.textDisabled,
                                fontSize = textFontSize,
                                lineHeight = lineHeight.value.sp,
                            )
                        }
                        androidx.compose.foundation.text.BasicTextField(
                            state = multilineState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .focusProperties { canFocus = inputActivated }
                                .onPreviewKeyEvent { event ->
                                    when (event.type) {
                                        KeyEventType.KeyDown -> {
                                            if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                                            if (passivelyActivated && event.key == Key.Escape) {
                                                pendingInnerFocus = false
                                                passivelyActivatedState = false
                                                wrapperFocusRequester.requestFocus()
                                                return@onPreviewKeyEvent true
                                            }
                                            if (nativeInputIsEnterKey(event.key)) {
                                                onEnter?.invoke()
                                            }
                                            false
                                        }
                                        KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                                        else -> false
                                    }
                                },
                            enabled = !resolvedDisabled,
                            readOnly = readOnly,
                            textStyle = inputTextStyle,
                            lineLimits = if (autosize) {
                                TextFieldLineLimits.MultiLine(minRowsValue, maxRowsValue ?: Int.MAX_VALUE)
                            } else {
                                TextFieldLineLimits.MultiLine(fixedRows, Int.MAX_VALUE)
                            },
                            interactionSource = interactionSource,
                            cursorBrush = SolidColor(caretColor),
                            scrollState = textScrollState,
                        )
                    }

                    if (loadingDefined) {
                        NativeInputSpinnerSlot(active = loadingActive, color = palette.primary)
                    }

                    if (resolvedClearable) {
                        ClearButton(
                            modifier = clearStyleModifier
                                .inputPartTarget(NativeInputPartTarget.Clear) { clearHovered = it },
                            tokens = inputTokens,
                            visible = showClear,
                            icon = slots.clearIcon,
                            placeholder = slots.clearIconPlaceholder,
                        ) {
                            performBuiltInPartInteraction(NativeInputPartTarget.Clear) {
                                performClear()
                            }
                        }
                    }

                    slots.suffix?.let {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = suffixStyleModifier
                                .inputPartTarget(NativeInputPartTarget.Suffix) { suffixHovered = it }
                                .padding(top = 2.dp),
                        ) {
                            it()
                        }
                    }
                }

                if (hasTextareaOverflow) {
                    NativeScrollStateVerticalScrollbar(
                        state = textScrollState,
                        visible = showTextareaScrollbar,
                        size = 4.dp,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight(),
                    )
                }
                if (showCount) {
                    Text(
                        text = countText,
                        style = countTextStyle,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .then(countStyleModifier)
                            .inputPartTarget(NativeInputPartTarget.Count) { countHovered = it }
                            .padding(
                                end = (if (canResizeTextarea) 8.dp else 0.dp) + if (hasTextareaOverflow) 3.dp else 0.dp,
                                bottom = (verticalPadding - 5.dp).coerceAtLeast(0.dp),
                            ),
                    )
                }
            }
        } else {
            BasicTextField(
                value = fieldValue,
                onValueChange = { nextFieldValue ->
                    if (!canEdit) return@BasicTextField

                    val nextRawValue = nextFieldValue.text
                    val transformed = when (resolvedType) {
                        NativeInputType.Number -> {
                            if (nextRawValue == "" || nextRawValue == "-" || Regex("^-?\\d*(\\.\\d*)?$").matches(nextRawValue)) {
                                nextRawValue
                            } else {
                                return@BasicTextField
                            }
                        }
                        NativeInputType.Trim -> nextRawValue.trim()
                        else -> nextRawValue
                    }
                    if (allowInput != null && !allowInput(transformed)) return@BasicTextField

                    val finalValue = applyNativeInputLimit(transformed, effectiveMaxLength, countGraphemes)
                        ?: return@BasicTextField
                    fieldValue = nextFieldValue.copy(
                        text = finalValue,
                        selection = nextFieldValue.selection.coerceIn(0, finalValue.length),
                    )
                    onValueChange(finalValue)
                    formFieldState.triggerInput()
                },
                enabled = !resolvedDisabled,
                readOnly = readOnly,
                singleLine = true,
                minLines = 1,
                maxLines = 1,
                interactionSource = interactionSource,
                cursorBrush = SolidColor(caretColor),
                textStyle = inputTextStyle,
                visualTransformation = if (resolvedType == NativeInputType.Password && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .focusProperties { canFocus = inputActivated }
                    .onPreviewKeyEvent { event ->
                        when (event.type) {
                            KeyEventType.KeyDown -> {
                                if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                                if (passivelyActivated && event.key == Key.Escape) {
                                    pendingInnerFocus = false
                                    passivelyActivatedState = false
                                    wrapperFocusRequester.requestFocus()
                                    return@onPreviewKeyEvent true
                                }
                                if (nativeInputIsEnterKey(event.key)) {
                                    onEnter?.invoke()
                                }
                                false
                            }
                            KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                            else -> false
                        }
                    },
                decorationBox = { inner ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                    ) {
                        Box(
                            modifier = textBodyModifier,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                prefixSlot?.let {
                                    Box(
                                        modifier = prefixStyleModifier
                                            .inputPartTarget(NativeInputPartTarget.Prefix) { prefixHovered = it },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        it()
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(inputStyleModifier)
                                        .inputPartTarget(NativeInputPartTarget.Input) { inputHovered = it },
                                    contentAlignment = textBoxAlignment,
                                ) {
                                    if (fieldValue.text.isEmpty() && resolvedPlaceholder.isNotEmpty()) {
                                        Text(
                                            text = resolvedPlaceholder,
                                            color = palette.textDisabled,
                                            fontSize = textFontSize,
                                            lineHeight = lineHeight.value.sp,
                                            textAlign = textAlign,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                    inner()
                                }

                                if (resolvedClearable) {
                                    ClearButton(
                                        modifier = clearStyleModifier
                                            .inputPartTarget(NativeInputPartTarget.Clear) { clearHovered = it },
                                        tokens = inputTokens,
                                        visible = showClear,
                                        icon = slots.clearIcon,
                                        placeholder = slots.clearIconPlaceholder,
                                    ) {
                                        performBuiltInPartInteraction(NativeInputPartTarget.Clear) {
                                            performClear()
                                        }
                                    }
                                }

                                if (!loadingBeforeSuffix) {
                                    slots.suffix?.let {
                                        Box(
                                            modifier = suffixStyleModifier
                                                .inputPartTarget(NativeInputPartTarget.Suffix) { suffixHovered = it },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            it()
                                        }
                                    }
                                }

                                if (loadingDefined) {
                                    NativeInputSpinnerSlot(active = loadingActive, color = palette.primary)
                                }

                                if (loadingBeforeSuffix) {
                                    slots.suffix?.let {
                                        Box(
                                            modifier = suffixStyleModifier
                                                .inputPartTarget(NativeInputPartTarget.Suffix) { suffixHovered = it },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            it()
                                        }
                                    }
                                }

                                if (showCount) {
                                    Text(
                                        text = countText,
                                        color = palette.textMuted,
                                        fontSize = 12.sp,
                                        modifier = countStyleModifier
                                            .inputPartTarget(NativeInputPartTarget.Count) { countHovered = it },
                                    )
                                }

                                passwordToggleOn?.let { resolvedPasswordToggleOn ->
                                    PasswordToggleButton(
                                        modifier = passwordToggleStyleModifier
                                            .inputPartTarget(NativeInputPartTarget.PasswordToggle) {
                                                passwordToggleHovered = it
                                            },
                                        enabled = canDispatchOperations,
                                        visible = passwordVisible,
                                        showOn = resolvedPasswordToggleOn,
                                        visibleIcon = passwordVisibleIcon,
                                        invisibleIcon = passwordInvisibleIcon,
                                        onClick = {
                                            performBuiltInPartInteraction(NativeInputPartTarget.PasswordToggle) {
                                                if (resolvedPasswordToggleOn == NativePasswordShowOn.Click) {
                                                    passwordVisible = !passwordVisible
                                                }
                                            }
                                        },
                                        onPressChange = { pressed -> passwordVisible = pressed },
                                    )
                                }

                            }
                        }
                    }
                },
            )
        }

        if (canResizeTextarea) {
            TextareaResizeHandle(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = horizontalPadding, y = verticalPadding)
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
    }
    }
}

@Composable
fun NativeTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    disabled: Boolean? = null,
    readOnly: Boolean = false,
    round: Boolean = false,
    bordered: Boolean? = null,
    clearable: Boolean? = null,
    loading: Boolean? = null,
    showCount: Boolean = false,
    maxLength: Int? = null,
    countGraphemes: ((String) -> Int)? = null,
    allowInput: ((String) -> Boolean)? = null,
    countFormatter: ((Int, Int?) -> String)? = null,
    textDecoration: TextDecoration? = null,
    rows: Int = 3,
    autosize: Boolean = false,
    resizable: Boolean = true,
    minRows: Int = 3,
    maxRows: Int? = null,
    onEnter: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onChange: ((String) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onKeyDown: ((Key) -> Boolean)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null,
    previewState: NativeInputPreviewState? = null,
    slots: NativeFieldSlots = NativeFieldSlots(),
    controller: NativeInputController? = null,
    passivelyActivated: Boolean = false,
    onKeyUp: ((Key) -> Boolean)? = null,
    style: NativeInputStyle = NativeInputStyle(),
    interactions: NativeInputInteractions = NativeInputInteractions(),
) {
    NativeTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        type = NativeInputType.Textarea,
        size = size,
        status = status,
        disabled = disabled,
        readOnly = readOnly,
        round = round,
        bordered = bordered,
        clearable = clearable,
        loading = loading,
        showCount = showCount,
        maxLength = maxLength,
        countGraphemes = countGraphemes,
        allowInput = allowInput,
        countFormatter = countFormatter,
        textDecoration = textDecoration,
        singleLine = false,
        rows = rows,
        autosize = autosize,
        resizable = resizable,
        minRows = minRows,
        maxRows = maxRows,
        onEnter = onEnter,
        onFocus = onFocus,
        onBlur = onBlur,
        onChange = onChange,
        onClear = onClear,
        onKeyDown = onKeyDown,
        onFocusChange = onFocusChange,
        previewState = previewState,
        slots = slots,
        showPasswordToggle = false,
        controller = controller,
        passivelyActivated = passivelyActivated,
        onKeyUp = onKeyUp,
        style = style,
        interactions = interactions,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativePairInput(
    startValue: String,
    endValue: String,
    onStartValueChange: (String) -> Unit,
    onEndValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    separator: String = "to",
    placeholderStart: String = "",
    placeholderEnd: String = "",
    size: NativeSize? = null,
    status: NativeStatus? = null,
    disabled: Boolean? = null,
    readOnly: Boolean = false,
    round: Boolean = false,
    bordered: Boolean? = null,
    clearable: Boolean = false,
    loading: Boolean? = null,
    allowInput: ((String) -> Boolean)? = null,
    suffix: (@Composable () -> Unit)? = null,
    onValueChange: ((String, String, NativePairInputMeta) -> Unit)? = null,
    onChange: ((String, String, NativePairInputMeta) -> Unit)? = null,
    onEnter: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onKeyDown: ((Key) -> Boolean)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null,
    passivelyActivated: Boolean = false,
    onKeyUp: ((Key) -> Boolean)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val inputTokens = NativeThemeDefaults.semantic.input
    val inputDefaults = NativeThemeDefaults.componentDefaults.input
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
        defaultSize = inputDefaults?.size ?: NativeSize.Medium,
    )
    val resolvedSize = formFieldState.size
    val resolvedDisabled = formFieldState.disabled
    val resolvedStatus = formFieldState.status
    val resolvedBordered = bordered ?: inputDefaults?.bordered ?: true
    val loadingDefined = loading != null
    val loadingActive = loading == true

    val startInteraction = remember { MutableInteractionSource() }
    val endInteraction = remember { MutableInteractionSource() }
    val wrapperInteractionSource = remember { MutableInteractionSource() }
    val focusedStart by startInteraction.collectIsFocusedAsState()
    val focusedEnd by endInteraction.collectIsFocusedAsState()
    val startFocusRequester = remember { FocusRequester() }
    val endFocusRequester = remember { FocusRequester() }
    val wrapperFocusRequester = remember { FocusRequester() }
    var pointerHovered by remember { mutableStateOf(false) }
    var wrapperFocused by remember { mutableStateOf(false) }
    var pendingStartFocus by remember(passivelyActivated) { mutableStateOf(false) }
    var lastFocusState by remember { mutableStateOf<Boolean?>(null) }
    var lastStartFocusState by remember { mutableStateOf<Boolean?>(null) }
    var lastEndFocusState by remember { mutableStateOf<Boolean?>(null) }
    var startFocusValue by remember { mutableStateOf(startValue) }
    var endFocusValue by remember { mutableStateOf(endValue) }
    var passivelyActivatedState by remember(passivelyActivated) { mutableStateOf(!passivelyActivated) }

    val inputActivated = !passivelyActivated || passivelyActivatedState
    val focused = !resolvedDisabled && (focusedStart || focusedEnd || (passivelyActivated && wrapperFocused))
    val hovered = !resolvedDisabled && pointerHovered

    val statusColor = when (resolvedStatus) {
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
        else -> inputTokens.border
    }
    val activeBorderColor = when (resolvedStatus) {
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
        else -> palette.primaryHover
    }
    val caretColor = when (resolvedStatus) {
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
        else -> palette.primary
    }
    val borderColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> inputTokens.borderDisabled
            focused -> activeBorderColor
            resolvedStatus == NativeStatus.Warning || resolvedStatus == NativeStatus.Error -> statusColor
            hovered -> inputTokens.borderHover
            else -> inputTokens.border
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativePairInputBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> inputTokens.backgroundDisabled
            hovered && !focused -> inputTokens.backgroundHover
            else -> inputTokens.background
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativePairInputBackground",
    )
    val focusAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativePairInputFocusAlpha",
    )
    val lineHeight = when (resolvedSize) {
        NativeSize.Tiny -> 16.dp
        NativeSize.Small -> 18.dp
        NativeSize.Medium -> 20.dp
        NativeSize.Large -> 22.dp
    }
    val minHeight = when (resolvedSize) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val horizontalPadding = when (resolvedSize) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 12.dp
        NativeSize.Large -> 14.dp
    }
    val verticalPadding = when (resolvedSize) {
        NativeSize.Tiny -> 4.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 7.dp
        NativeSize.Large -> 9.dp
    }
    val textFontSize = when (resolvedSize) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }

    val shape = RoundedCornerShape(if (round) 999.dp else metrics.radiusSmall)
    val trailingReserve = when {
        clearable && suffix != null -> 44.dp
        clearable || suffix != null -> 22.dp
        else -> 0.dp
    }
    val showClear = clearable && (startValue.isNotEmpty() || endValue.isNotEmpty()) && (focused || hovered) && !resolvedDisabled && !readOnly

    LaunchedEffect(focused) {
        val previous = lastFocusState
        lastFocusState = focused
        if (previous == null || previous == focused) return@LaunchedEffect

        onFocusChange?.invoke(focused)
        if (focused) {
            onFocus?.invoke()
        } else {
            if (passivelyActivated) {
                passivelyActivatedState = false
            }
            onBlur?.invoke()
        }
    }

    LaunchedEffect(passivelyActivated, inputActivated, pendingStartFocus, resolvedDisabled) {
        if (passivelyActivated && inputActivated && pendingStartFocus && !resolvedDisabled) {
            startFocusRequester.requestFocus()
            pendingStartFocus = false
        }
    }

    LaunchedEffect(focusedStart) {
        val previous = lastStartFocusState
        lastStartFocusState = focusedStart
        if (previous == null) return@LaunchedEffect

        if (focusedStart) {
            startFocusValue = startValue
        } else if (previous && startFocusValue != startValue) {
            onChange?.invoke(startValue, endValue, NativePairInputMeta(NativePairInputSource.Start))
        }
    }

    LaunchedEffect(focusedEnd) {
        val previous = lastEndFocusState
        lastEndFocusState = focusedEnd
        if (previous == null) return@LaunchedEffect

        if (focusedEnd) {
            endFocusValue = endValue
        } else if (previous && endFocusValue != endValue) {
            onChange?.invoke(startValue, endValue, NativePairInputMeta(NativePairInputSource.End))
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(wrapperFocusRequester)
            .onFocusChanged { wrapperFocused = it.isFocused }
            .then(
                if (passivelyActivated) {
                    Modifier.focusable(enabled = !resolvedDisabled, interactionSource = wrapperInteractionSource)
                } else {
                    Modifier
                }
            )
            .onPreviewKeyEvent { event ->
                if (!passivelyActivated || inputActivated) return@onPreviewKeyEvent false
                when (event.type) {
                    KeyEventType.KeyDown -> {
                        if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                        when (event.key) {
                            Key.Enter,
                            Key.NumPadEnter -> {
                                pendingStartFocus = true
                                passivelyActivatedState = true
                                true
                            }
                            Key.Escape -> {
                                pendingStartFocus = false
                                passivelyActivatedState = false
                                wrapperFocusRequester.requestFocus()
                                true
                            }
                            else -> false
                        }
                    }
                    KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                    else -> false
                }
            }
            .nativeOnPointerEvent(PointerEventType.Enter) { pointerHovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { pointerHovered = false }
            .nativeOnPointerEvent(PointerEventType.Press) {
                if (passivelyActivated && !inputActivated && !resolvedDisabled) {
                    wrapperFocusRequester.requestFocus()
                }
            }
            .background(backgroundColor, shape)
            .border(if (resolvedBordered) 1.dp else 0.dp, borderColor, shape)
            .drawWithContent {
                drawContent()
                val baseRadius = if (round) this.size.height / 2f else metrics.radiusSmall.toPx()
                if (focusAlpha > 0f && resolvedBordered) {
                    val ringStroke = 2.dp.toPx()
                    val ringColor = activeBorderColor.copy(alpha = 0.2f * focusAlpha)
                    val inset = -ringStroke / 2f
                    drawRoundRect(
                        color = ringColor,
                        topLeft = Offset(inset, inset),
                        size = Size(this.size.width + ringStroke, this.size.height + ringStroke),
                        cornerRadius = CornerRadius(
                            x = (baseRadius - inset).coerceAtLeast(0f),
                            y = (baseRadius - inset).coerceAtLeast(0f),
                        ),
                        style = Stroke(width = ringStroke),
                    )
                }
            }
            .height(minHeight)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = trailingReserve),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicTextField(
                value = startValue,
                onValueChange = { next ->
                    if (resolvedDisabled || readOnly) return@BasicTextField
                    if (allowInput != null && !allowInput(next)) return@BasicTextField
                    onStartValueChange(next)
                    onValueChange?.invoke(next, endValue, NativePairInputMeta(NativePairInputSource.Start))
                },
                enabled = !resolvedDisabled,
                readOnly = readOnly,
                singleLine = true,
                interactionSource = startInteraction,
                cursorBrush = SolidColor(caretColor),
                textStyle = TextStyle(
                    color = if (resolvedDisabled) palette.textDisabled else palette.text,
                    lineHeight = lineHeight.value.sp,
                    fontSize = textFontSize,
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(startFocusRequester)
                    .focusProperties { canFocus = inputActivated }
                    .onPreviewKeyEvent { event ->
                        when (event.type) {
                            KeyEventType.KeyDown -> {
                                if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                                if (passivelyActivated && event.key == Key.Escape) {
                                    pendingStartFocus = false
                                    passivelyActivatedState = false
                                    wrapperFocusRequester.requestFocus()
                                    return@onPreviewKeyEvent true
                                }
                                if (nativeInputIsEnterKey(event.key)) {
                                    onEnter?.invoke()
                                }
                                false
                            }
                            KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                            else -> false
                        }
                    },
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.Center) {
                        if (startValue.isEmpty() && placeholderStart.isNotEmpty()) {
                            Text(
                                text = placeholderStart,
                                color = palette.textDisabled,
                                fontSize = textFontSize,
                                lineHeight = lineHeight.value.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                        inner()
                    }
                },
            )

            NativePairSeparator(separator = separator, color = palette.textMuted)

            BasicTextField(
                value = endValue,
                onValueChange = { next ->
                    if (resolvedDisabled || readOnly) return@BasicTextField
                    if (allowInput != null && !allowInput(next)) return@BasicTextField
                    onEndValueChange(next)
                    onValueChange?.invoke(startValue, next, NativePairInputMeta(NativePairInputSource.End))
                },
                enabled = !resolvedDisabled,
                readOnly = readOnly,
                singleLine = true,
                interactionSource = endInteraction,
                cursorBrush = SolidColor(caretColor),
                textStyle = TextStyle(
                    color = if (resolvedDisabled) palette.textDisabled else palette.text,
                    lineHeight = lineHeight.value.sp,
                    fontSize = textFontSize,
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(endFocusRequester)
                    .focusProperties { canFocus = inputActivated }
                    .onPreviewKeyEvent { event ->
                        when (event.type) {
                            KeyEventType.KeyDown -> {
                                if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                                if (passivelyActivated && event.key == Key.Escape) {
                                    pendingStartFocus = false
                                    passivelyActivatedState = false
                                    wrapperFocusRequester.requestFocus()
                                    return@onPreviewKeyEvent true
                                }
                                if (nativeInputIsEnterKey(event.key)) {
                                    onEnter?.invoke()
                                }
                                false
                            }
                            KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                            else -> false
                        }
                    },
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.Center) {
                        if (endValue.isEmpty() && placeholderEnd.isNotEmpty()) {
                            Text(
                                text = placeholderEnd,
                                color = palette.textDisabled,
                                fontSize = textFontSize,
                                lineHeight = lineHeight.value.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                        inner()
                    }
                },
            )

        }

        if (clearable || loadingDefined || suffix != null) {
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (clearable) {
                    ClearButton(tokens = inputTokens, visible = showClear) {
                        onStartValueChange("")
                        onEndValueChange("")
                        if (focusedStart) startFocusValue = ""
                        if (focusedEnd) endFocusValue = ""
                        val meta = NativePairInputMeta(NativePairInputSource.Clear)
                        onValueChange?.invoke("", "", meta)
                        onChange?.invoke("", "", meta)
                        onClear?.invoke()
                    }
                }
                if (loadingDefined) {
                    NativeInputSpinnerSlot(active = loadingActive, color = palette.primary)
                }
                suffix?.let {
                    Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                        it()
                    }
                }
            }
        }
    }
}

@Composable
private fun NativePairSeparator(separator: String, color: Color) {
    val text = separator.trim()
    when (text) {
        "-" -> {
            Canvas(modifier = Modifier.width(24.dp).height(12.dp)) {
                val cy = size.height / 2f
                val half = 5f
                val cx = size.width / 2f
                drawLine(
                    color = color,
                    start = Offset(cx - half, cy),
                    end = Offset(cx + half, cy),
                    strokeWidth = 1.7f,
                    cap = StrokeCap.Round,
                )
            }
        }
        ":" -> {
            Canvas(modifier = Modifier.width(24.dp).height(12.dp)) {
                val cx = size.width / 2f
                val top = size.height / 2f - 2.5f
                val bottom = size.height / 2f + 2.5f
                drawCircle(color = color, radius = 1.3f, center = Offset(cx, top))
                drawCircle(color = color, radius = 1.3f, center = Offset(cx, bottom))
            }
        }
        else -> {
            Text(
                text = text,
                color = color,
                fontSize = 12.sp,
                modifier = Modifier.width(24.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun TextareaResizeHandle(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier = modifier.size(14.dp)) {
        val lineColor = color.copy(alpha = 0.72f)
        val stroke = 1.1f
        val right = size.width - 2f
        val bottom = size.height - 2f
        drawLine(
            color = lineColor,
            start = Offset(right - 4f, bottom),
            end = Offset(right, bottom - 4f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = lineColor,
            start = Offset(right - 8f, bottom),
            end = Offset(right, bottom - 8f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ClearButton(
    modifier: Modifier = Modifier,
    tokens: NativeInputTokens,
    visible: Boolean,
    icon: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        NativeFieldClearButton(
            tokens = tokens,
            visible = visible,
            icon = icon,
            placeholder = placeholder,
            onClick = onClick,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun PasswordToggleButton(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    visible: Boolean,
    showOn: NativePasswordShowOn,
    visibleIcon: (@Composable () -> Unit)?,
    invisibleIcon: (@Composable () -> Unit)?,
    onClick: () -> Unit,
    onPressChange: (Boolean) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val iconResource = when {
        visible && hovered -> EyeShowHoverIcon
        visible -> EyeShowIcon
        hovered -> EyeHideHoverIcon
        else -> EyeHideIcon
    }
    val actionModifier = if (!enabled) {
        Modifier
    } else when (showOn) {
        NativePasswordShowOn.Click -> Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        )
        NativePasswordShowOn.MouseDown -> Modifier
            .nativeOnPointerEvent(PointerEventType.Press) { onPressChange(true) }
            .nativeOnPointerEvent(PointerEventType.Release) {
                onPressChange(false)
                onClick()
            }
            .nativeOnPointerEvent(PointerEventType.Exit) { onPressChange(false) }
    }

    Box(
        modifier = modifier
            .size(16.dp)
            .then(actionModifier)
            .then(if (enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        val customIcon = if (visible) visibleIcon else invisibleIcon
        if (customIcon != null) {
            customIcon()
        } else {
            val painter = rememberNativeResourcePainter(iconResource) ?: return@Box
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun NativeInputSearchIcon(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val strokeWidth = 1.6.dp.toPx()
        val radius = 4.6.dp.toPx()
        val center = Offset(size.width * 0.45f, size.height * 0.44f)
        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth),
        )
        drawLine(
            color = color,
            start = Offset(center.x + radius * 0.68f, center.y + radius * 0.68f),
            end = Offset(size.width - 2.8.dp.toPx(), size.height - 2.8.dp.toPx()),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun NativeInputSpinnerSlot(active: Boolean, color: Color) {
    if (active) {
        NativeInputSpinner(color = color)
    } else {
        Spacer(modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun NativeInputSpinner(color: Color) {
    NativeLoadingSpinner(
        size = 14.dp,
        color = color,
        strokeWidth = 2f,
    )
}

@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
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
    val render: (@Composable (NativeMentionOption) -> Unit)? = null,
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
    autosize: Boolean = false,
    minRows: Int = 3,
    maxRows: Int = 6,
    type: NativeMentionType = NativeMentionType.Text,
    separator: String = " ",
    bordered: Boolean = true,
    disabled: Boolean = false,
    value: String? = null,
    defaultValue: String = "",
    loading: Boolean = false,
    prefix: List<String> = listOf("@"),
    placeholder: String = "",
    placement: NativeMentionPlacement = NativeMentionPlacement.BottomStart,
    size: NativeSize = NativeSize.Medium,
    renderLabel: (@Composable (NativeMentionOption) -> Unit)? = null,
    status: NativeStatus = NativeStatus.Default,
    filter: (pattern: String, option: NativeMentionOption) -> Boolean = { pattern, option ->
        if (pattern.isEmpty()) true else option.label.startsWith(pattern) || option.value.startsWith(pattern)
    },
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onUpdateValue: ((String) -> Unit)? = null,
    onSearch: ((String, String) -> Unit)? = null,
    onSelect: ((NativeMentionOption, String) -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    controller: NativeMentionController? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val inputTokens = NativeThemeDefaults.semantic.input
    val selectTokens = NativeThemeDefaults.semantic.select
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val focusedActual by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    var pointerHovered by remember { mutableStateOf(false) }
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    val mergedValue = value ?: uncontrolledValue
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
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var anchorRect by remember { mutableStateOf(IntRect.Zero) }
    var wrapperWidthPx by remember { mutableStateOf(0) }
    val sanitizedSeparator = separator.takeIf { it.length == 1 } ?: " "
    val prefixes = prefix.map { it.take(1) }.ifEmpty { listOf("@") }
    val multiline = type == NativeMentionType.Textarea
    val focused = !disabled && focusedActual
    val hovered = !disabled && pointerHovered
    val statusColor = when (status) {
        NativeStatus.Default -> inputTokens.border
        NativeStatus.Success -> palette.success
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
    }
    val activeBorderColor = if (status == NativeStatus.Default) palette.primary else statusColor
    val caretColor = if (status == NativeStatus.Default) palette.primary else statusColor
    val borderColor = when {
        disabled -> inputTokens.borderDisabled
        focused -> activeBorderColor
        status != NativeStatus.Default -> statusColor
        hovered -> inputTokens.borderHover
        else -> inputTokens.border
    }
    val backgroundColor = when {
        disabled -> inputTokens.backgroundDisabled
        hovered && !focused -> inputTokens.backgroundHover
        else -> inputTokens.background
    }
    val focusAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeMentionInputEasing),
        label = "nativeMentionFocusAlpha",
    )
    val hoverAlpha by animateFloatAsState(
        targetValue = if (hovered && !focused && status == NativeStatus.Default) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeMentionInputEasing),
        label = "nativeMentionHoverAlpha",
    )
    val lineHeight = when (size) {
        NativeSize.Tiny -> 16.dp
        NativeSize.Small -> 18.dp
        NativeSize.Medium -> 20.dp
        NativeSize.Large -> 22.dp
    }
    val singleMinHeight = when (size) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val minRowsValue = minRows.coerceAtLeast(2)
    val maxRowsValue = maxRows.coerceAtLeast(minRowsValue)
    val fixedInputHeight = lineHeight * minRowsValue
    val minInputHeight = if (autosize) lineHeight * minRowsValue else fixedInputHeight
    val maxInputHeight = if (autosize) lineHeight * maxRowsValue else fixedInputHeight
    val minHeight = if (multiline) minInputHeight + 20.dp else singleMinHeight
    val horizontalPadding = when (size) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 12.dp
        NativeSize.Large -> 14.dp
    }
    val verticalPadding = if (multiline) {
        if (size == NativeSize.Tiny) 8.dp else 10.dp
    } else when (size) {
        NativeSize.Tiny -> 3.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 9.dp
        NativeSize.Large -> 11.dp
    }
    val textFontSize = when (size) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val shape = RoundedCornerShape(metrics.radiusSmall)
    val menuShape = RoundedCornerShape(metrics.radiusLarge)
    val menuTransformOrigin = mentionMenuTransformOrigin(placement)
    val menuPositionProvider = remember(placement, anchorRect) {
        NativeMentionPopupPositionProvider(placement, anchorRect, gapPx = 6, marginPx = 8)
    }
    val filteredOptions = remember(options, activeContext?.pattern) {
        val pattern = activeContext?.pattern.orEmpty()
        options.filter { filter(pattern, it) }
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
        }
    }

    fun doUpdateValue(next: String) {
        if (value == null) uncontrolledValue = next
        onUpdateValue?.invoke(next)
    }

    fun updateAnchor(selectionEnd: Int) {
        val layout = textLayoutResult ?: return
        val offset = selectionEnd.coerceIn(0, fieldValue.text.length)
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

    fun deriveMenu(nextFieldValue: TextFieldValue = fieldValue) {
        if (!focusedActual || disabled || !nextFieldValue.selection.collapsed) {
            setShowMenu(false)
            return
        }
        val context = deriveMentionContext(nextFieldValue.text, nextFieldValue.selection.end, sanitizedSeparator, prefixes)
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
        val nextEndPart = fieldValue.text.substring(context.end)
        val alreadySeparated = nextEndPart.startsWith(sanitizedSeparator)
        val middle = option.value + if (alreadySeparated) "" else sanitizedSeparator
        val nextValue = fieldValue.text.substring(0, context.start) + middle + nextEndPart
        val nextSelectionEnd = context.start + middle.length + if (alreadySeparated) 1 else 0
        fieldValue = TextFieldValue(nextValue, selection = TextRange(nextSelectionEnd))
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
        return true
    }

    LaunchedEffect(mergedValue) {
        if (mergedValue != fieldValue.text) {
            val cursor = fieldValue.selection.end.coerceIn(0, mergedValue.length)
            fieldValue = TextFieldValue(mergedValue, selection = TextRange(cursor))
            deriveMenu(fieldValue)
        }
    }

    LaunchedEffect(showMenu, filteredOptions) {
        if (showMenu) {
            pendingIndex = filteredOptions.indexOfFirst { !it.disabled }.coerceAtLeast(-1)
        }
    }

    LaunchedEffect(controller, disabled) {
        controller?.focusAction = { if (!disabled) focusRequester.requestFocus() }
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
                .border(if (bordered) 1.dp else 0.dp, borderColor, shape)
                .onPointerEvent(PointerEventType.Release) {
                    if (!disabled) {
                        focusRequester.requestFocus()
                        deriveMenu(fieldValue)
                    }
                }
                .drawWithContent {
                    drawContent()
                    val ringStroke = 2.dp.toPx()
                    val ringColor = when {
                        focusAlpha > 0f -> if (status == NativeStatus.Default) {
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
                    if (multiline && autosize) {
                        Modifier.heightIn(min = minHeight, max = maxInputHeight + 20.dp)
                    } else if (multiline) {
                        Modifier.heightIn(min = minHeight, max = minHeight)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = horizontalPadding, vertical = verticalPadding)
            ,
            contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart,
        ) {
            BasicTextField(
                value = fieldValue,
                onValueChange = { next ->
                    if (disabled) return@BasicTextField
                    val previousText = fieldValue.text
                    fieldValue = next
                    if (next.text != previousText) doUpdateValue(next.text)
                    deriveMenu(next)
                },
                enabled = !disabled,
                singleLine = !multiline,
                minLines = if (multiline) minRowsValue else 1,
                maxLines = if (multiline) maxRowsValue else 1,
                interactionSource = interactionSource,
                cursorBrush = SolidColor(caretColor),
                textStyle = TextStyle(
                    color = if (disabled) palette.textDisabled else palette.text,
                    lineHeight = lineHeight.value.sp,
                    fontSize = textFontSize,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (multiline) minInputHeight else 0.dp, max = if (multiline) maxInputHeight else Dp.Unspecified)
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
                            else -> false
                        }
                    }
                    .onPointerEvent(PointerEventType.Release) { deriveMenu(fieldValue) },
                onTextLayout = {
                    textLayoutResult = it
                    updateAnchor(fieldValue.selection.end)
                },
                decorationBox = { inner ->
                    Box(contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart) {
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

        LaunchedEffect(focusedActual) {
            if (focusedActual) {
                onFocus?.invoke()
                deriveMenu(fieldValue)
            } else {
                onBlur?.invoke()
                setShowMenu(false)
            }
        }

        if (showMenu) {
            key(placement, anchorRect) {
                Popup(
                    popupPositionProvider = menuPositionProvider,
                    onDismissRequest = { setShowMenu(false) },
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
                        enter = fadeIn(tween(90, easing = NativeMentionEaseOut)) +
                            scaleIn(
                                animationSpec = tween(160, easing = NativeMentionEaseOut),
                                initialScale = 0.98f,
                                transformOrigin = menuTransformOrigin,
                            ),
                        exit = fadeOut(tween(130, easing = NativeMentionEaseIn)) +
                            scaleOut(
                                animationSpec = tween(140, easing = NativeMentionEaseIn),
                                targetScale = 0.94f,
                                transformOrigin = menuTransformOrigin,
                            ),
                    ) {
                        Box(
                            modifier = Modifier
                                .zIndex(20f)
                                .widthIn(min = 160.dp, max = max(220, wrapperWidthPx).dp)
                                .shadow(elevation = 7.dp, shape = menuShape, clip = false),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(selectTokens.menuBackground, menuShape)
                                    .border(1.dp, selectTokens.menuBorder, menuShape)
                                    .padding(vertical = 6.dp),
                            ) {
                                when {
                                    loading -> {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            NativeLoadingSpinner(size = 14.dp, color = palette.primary)
                                            Text("加载中", color = selectTokens.emptyText, fontSize = 12.sp)
                                        }
                                    }
                                    filteredOptions.isEmpty() -> {
                                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                                            if (empty != null) empty() else Text("暂无数据", color = selectTokens.emptyText, fontSize = 12.sp)
                                        }
                                    }
                                    else -> {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxWidth().heightIn(max = 224.dp),
                                        ) {
                                            itemsIndexed(filteredOptions, key = { _, option -> option.value }) { index, option ->
                                                NativeMentionMenuOption(
                                                    option = option,
                                                    pending = index == pendingIndex,
                                                    tokens = selectTokens,
                                                    renderLabel = renderLabel,
                                                    onClick = { selectOption(option) },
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
}

@Composable
private fun NativeMentionMenuOption(
    option: NativeMentionOption,
    pending: Boolean,
    tokens: xyz.labmem.nativeui.theme.NativeSelectTokens,
    renderLabel: (@Composable (NativeMentionOption) -> Unit)?,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    var hovered by remember { mutableStateOf(false) }
    val textColor = when {
        option.disabled -> tokens.optionDisabledText
        pending -> tokens.optionSelectedText
        else -> palette.text
    }
    val backgroundColor = when {
        pending -> tokens.optionSelectedBackground
        hovered && !option.disabled -> tokens.optionHover
        else -> Color.Transparent
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .then(
                if (option.disabled) Modifier else Modifier
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .onPointerEvent(PointerEventType.Enter) { hovered = true }
                    .onPointerEvent(PointerEventType.Exit) { hovered = false }
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        when {
            renderLabel != null -> renderLabel(option)
            option.render != null -> option.render.invoke(option)
            else -> Text(option.label, color = textColor, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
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

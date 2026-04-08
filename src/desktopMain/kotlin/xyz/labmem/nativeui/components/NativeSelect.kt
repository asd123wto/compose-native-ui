package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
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
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import kotlinx.coroutines.delay
import kotlin.math.max

private val NaiveSelectEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NaiveSelectEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NaiveSelectEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeSelectDismissGuardNanos = 180_000_000L

private fun isSelectSubmitKey(event: KeyEvent): Boolean {
    return event.key == Key.Enter || event.key == Key.NumPadEnter
}

sealed interface NativeSelectEntry

data class NativeSelectOption(
    val label: String,
    val value: String,
    val disabled: Boolean = false,
    val icon: (@Composable () -> Unit)? = null,
    val tagColor: Color? = null,
) : NativeSelectEntry

data class NativeSelectGroupOption(
    val key: String,
    val label: String,
    val children: List<NativeSelectOption>,
) : NativeSelectEntry

enum class NativeSelectPlacement {
    BottomStart,
    BottomEnd,
    TopStart,
    TopEnd,
}

private fun selectMenuTransformOrigin(placement: NativeSelectPlacement): TransformOrigin {
    return when (placement) {
        NativeSelectPlacement.BottomStart -> TransformOrigin(0f, 0f)
        NativeSelectPlacement.BottomEnd -> TransformOrigin(1f, 0f)
        NativeSelectPlacement.TopStart -> TransformOrigin(0f, 1f)
        NativeSelectPlacement.TopEnd -> TransformOrigin(1f, 1f)
    }
}

@Stable
class NativeSelectController {
    internal var clearAction: (() -> Unit)? = null
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null
    internal var openAction: (() -> Unit)? = null
    internal var closeAction: (() -> Unit)? = null

    fun clear() = clearAction?.invoke()
    fun focus() = focusAction?.invoke()
    fun focusInput() = focus()
    fun blur() = blurAction?.invoke()
    fun blurInput() = blur()
    fun open() = openAction?.invoke()
    fun close() = closeAction?.invoke()
}

@Composable
fun rememberNativeSelectController(): NativeSelectController = remember { NativeSelectController() }

private sealed interface NativeSelectMenuNode {
    data class Group(val key: String, val label: String) : NativeSelectMenuNode
    data class Option(val item: NativeSelectOption) : NativeSelectMenuNode
    data class Create(val label: String) : NativeSelectMenuNode
}

private data class NativeSelectPopupPositionProvider(
    val placement: NativeSelectPlacement,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val xStart = anchorBounds.left
        val xEnd = anchorBounds.right - popupContentSize.width
        val preferredX = when (placement) {
            NativeSelectPlacement.BottomStart, NativeSelectPlacement.TopStart -> xStart
            NativeSelectPlacement.BottomEnd, NativeSelectPlacement.TopEnd -> xEnd
        }
        val x = preferredX.coerceIn(
            marginPx,
            (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx),
        )
        val bottomY = anchorBounds.bottom + gapPx
        val topY = anchorBounds.top - popupContentSize.height - gapPx
        val preferTop = placement == NativeSelectPlacement.TopStart || placement == NativeSelectPlacement.TopEnd
        val y = if (preferTop) {
            if (topY >= marginPx) topY else bottomY
        } else {
            val bottomMax = (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx)
            if (bottomY <= bottomMax) bottomY else topY.coerceAtLeast(marginPx)
        }
        return IntOffset(x, y)
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeSelect(
    options: List<NativeSelectEntry>,
    value: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    values: List<String> = emptyList(),
    onValuesChange: ((List<String>) -> Unit)? = null,
    multiple: Boolean = false,
    placeholder: String = "璇烽€夋嫨",
    disabled: Boolean = false,
    clearable: Boolean = false,
    filterable: Boolean = false,
    remote: Boolean = false,
    tag: Boolean = false,
    loading: Boolean = false,
    size: NativeSize = NativeSize.Medium,
    status: NativeStatus = NativeStatus.Default,
    showArrow: Boolean = true,
    showCheckmark: Boolean = true,
    consistentMenuWidth: Boolean = true,
    menuMaxHeight: Dp = 320.dp,
    virtualScroll: Boolean = true,
    maxTagCount: Int? = null,
    clearFilterAfterSelect: Boolean = true,
    clearCreatedOptionsOnClear: Boolean = true,
    showOnFocus: Boolean = false,
    show: Boolean? = null,
    placement: NativeSelectPlacement = NativeSelectPlacement.BottomStart,
    fallbackOption: ((String) -> NativeSelectOption)? = { raw -> NativeSelectOption(raw, raw) },
    onCreate: (String) -> NativeSelectOption = { raw -> NativeSelectOption(raw, raw) },
    onSearch: ((String) -> Unit)? = null,
    onScroll: ((Float) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)? = null,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)? = null,
    renderTag: (@Composable (NativeSelectOption, () -> Unit) -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    arrow: (@Composable (Boolean) -> Unit)? = null,
    controller: NativeSelectController? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.select
    val inputTokens = NativeThemeDefaults.semantic.input
    val density = androidx.compose.ui.platform.LocalDensity.current
    val inputFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val multiInputFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val triggerClickInteraction = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    var widthPx by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var innerShow by remember { mutableStateOf(false) }
    var requestInputFocusSignal by remember { mutableStateOf(0) }
    var lastDismissNanos by remember { mutableLongStateOf(0L) }
    var suppressNextToggle by remember { mutableStateOf(false) }
    val expanded = show ?: innerShow
    val created = remember { mutableStateListOf<NativeSelectOption>() }

    fun setExpanded(next: Boolean) {
        if (next == expanded) return
        if (show == null) innerShow = next
        onShowChange?.invoke(next)
        if (next) onFocus?.invoke() else onBlur?.invoke()
    }

    fun clearSelected() {
        if (multiple) onValuesChange?.invoke(emptyList()) else onValueChange(null)
        if (clearCreatedOptionsOnClear) created.clear()
        query = ""
        onClear?.invoke()
    }

    LaunchedEffect(controller, disabled) {
        controller?.clearAction = { if (!disabled) clearSelected() }
        controller?.focusAction = {
            if (!disabled) {
                setExpanded(true)
                if (filterable) requestInputFocusSignal += 1
            }
        }
        controller?.blurAction = {
            setExpanded(false)
        }
        controller?.openAction = {
            if (!disabled) {
                setExpanded(true)
                if (filterable) requestInputFocusSignal += 1
            }
        }
        controller?.closeAction = { setExpanded(false) }
    }

    LaunchedEffect(expanded, filterable, requestInputFocusSignal, multiple) {
        if (expanded && filterable && !disabled) {
            withFrameNanos { }
            val requester = if (multiple) multiInputFocusRequester else inputFocusRequester
            val first = runCatching { requester.requestFocus() }.isSuccess
            if (!first) {
                delay(16)
                runCatching { requester.requestFocus() }
            }
        }
    }

    val merged = remember(options, created) {
        if (created.isEmpty()) options else options + created
    }
    val optionMap = remember(merged) {
        buildMap {
            merged.forEach { entry ->
                when (entry) {
                    is NativeSelectOption -> put(entry.value, entry)
                    is NativeSelectGroupOption -> entry.children.forEach { put(it.value, it) }
                }
            }
        }
    }
    val selectedValues = if (multiple) values else listOfNotNull(value)
    val selectedOptions = selectedValues.mapNotNull { raw -> optionMap[raw] ?: fallbackOption?.invoke(raw) }
    val hasSelection = selectedOptions.isNotEmpty()

    LaunchedEffect(query) {
        if (filterable) onSearch?.invoke(query)
    }

    val menuEntries = remember(merged, filterable, remote, query) {
        val filter = query.trim()
        val source = if (!filterable || remote || filter.isBlank()) {
            merged
        } else {
            merged.mapNotNull { entry ->
                when (entry) {
                    is NativeSelectOption -> if (entry.label.contains(filter, true)) entry else null
                    is NativeSelectGroupOption -> {
                        val children = entry.children.filter { it.label.contains(filter, true) }
                        if (children.isEmpty()) null else entry.copy(children = children)
                    }
                }
            }
        }
        buildList {
            source.forEach { entry ->
                when (entry) {
                    is NativeSelectOption -> add(NativeSelectMenuNode.Option(entry))
                    is NativeSelectGroupOption -> {
                        add(NativeSelectMenuNode.Group(entry.key, entry.label))
                        entry.children.forEach { add(NativeSelectMenuNode.Option(it)) }
                    }
                }
            }
        }
    }
    val createCandidate = query.trim()
    val createEnabled = tag && filterable && createCandidate.isNotBlank()
    val nodes = if (createEnabled) menuEntries + NativeSelectMenuNode.Create(createCandidate) else menuEntries

    val statusColor = when (status) {
        NativeStatus.Default -> inputTokens.border
        NativeStatus.Success -> palette.success
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
    }
    val borderColor by animateColorAsState(
        targetValue = when {
            disabled -> inputTokens.borderDisabled
            expanded -> palette.primary
            status != NativeStatus.Default -> statusColor
            hovered -> inputTokens.borderHover
            else -> inputTokens.border
        },
        animationSpec = tween(motion.durationMid, easing = NaiveSelectEasing),
        label = "nativeSelectBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (disabled) inputTokens.backgroundDisabled else inputTokens.background,
        animationSpec = tween(motion.durationMid, easing = NaiveSelectEasing),
        label = "nativeSelectBackground",
    )
    val minHeight = when (size) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val horizontalPadding = when (size) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 12.dp
        NativeSize.Large -> 14.dp
    }
    val verticalPadding = when (size) {
        NativeSize.Tiny -> 3.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 8.dp
        NativeSize.Large -> 10.dp
    }
    val fontSize = when (size) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 13.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val menuPositionProvider = remember(placement) {
        NativeSelectPopupPositionProvider(placement = placement, gapPx = 6, marginPx = 8)
    }

    fun setSingle(option: NativeSelectOption) {
        onValueChange(option.value)
        if (clearFilterAfterSelect) query = ""
        setExpanded(false)
    }
    fun setMulti(option: NativeSelectOption) {
        val change = onValuesChange ?: return
        val next = if (option.value in selectedValues) {
            selectedValues - option.value
        } else {
            selectedValues + option.value
        }
        change(next)
        if (clearFilterAfterSelect) query = ""
    }
    fun createOrSelect(raw: String) {
        if (!tag || !filterable || disabled) return
        val candidate = raw.trim()
        if (candidate.isBlank()) return
        val existing = optionMap.values.firstOrNull {
            it.label.equals(candidate, true) || it.value.equals(candidate, true)
        }
        val target = existing ?: onCreate(candidate).also { createdOption ->
            if (optionMap[createdOption.value] == null && created.none { it.value == createdOption.value }) {
                created += createdOption
            }
        }
        if (multiple) {
            onValuesChange?.invoke((selectedValues + target.value).distinct())
        } else {
            onValueChange(target.value)
            setExpanded(false)
        }
        if (clearFilterAfterSelect) query = ""
    }

    Box(modifier = modifier) {
        val allowToggleClick = !(expanded && filterable)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx = it.width }
                .onPointerEvent(PointerEventType.Enter) { hovered = true }
                .onPointerEvent(PointerEventType.Exit) { hovered = false }
                .onPointerEvent(PointerEventType.Press) {
                    if (!disabled && expanded && !filterable) {
                        suppressNextToggle = true
                        setExpanded(false)
                    }
                }
                .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                .background(backgroundColor, RoundedCornerShape(metrics.radiusSmall))
                .border(1.dp, borderColor, RoundedCornerShape(metrics.radiusSmall))
                .defaultMinSize(minHeight = minHeight)
                .clickable(
                    enabled = !disabled && allowToggleClick,
                    indication = null,
                    interactionSource = triggerClickInteraction,
                ) {
                    if (suppressNextToggle) {
                        suppressNextToggle = false
                        return@clickable
                    }
                    val now = System.nanoTime()
                    if (!expanded && now - lastDismissNanos < NativeSelectDismissGuardNanos) return@clickable
                    setExpanded(!expanded)
                    if (!expanded && (filterable || showOnFocus)) {
                        requestInputFocusSignal += 1
                    }
                }
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (multiple) {
                    MultiTrigger(
                        selected = selectedOptions,
                        hasSelection = hasSelection,
                        query = query,
                        onQueryChange = { query = it },
                        onCreateSubmit = { createOrSelect(it) },
                        placeholder = placeholder,
                        placeholderColor = tokens.emptyText,
                        textColor = if (disabled) palette.textDisabled else palette.text,
                        fontSize = fontSize,
                        filterable = filterable,
                        editable = expanded,
                        inputFocusRequester = multiInputFocusRequester,
                        disabled = disabled,
                        maxTagCount = maxTagCount,
                        renderTag = renderTag,
                        onRemove = { option ->
                            onValuesChange?.invoke(selectedValues - option.value)
                        },
                    )
                } else {
                    val selected = selectedOptions.firstOrNull()
                    val showInput = filterable && expanded
                    if (showInput) {
                        BasicTextField(
                            value = query,
                            onValueChange = { next ->
                                if (!disabled) {
                                    query = next
                                }
                            },
                            enabled = !disabled,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = if (disabled) palette.textDisabled else palette.text,
                                fontSize = fontSize,
                            ),
                            cursorBrush = SolidColor(palette.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(inputFocusRequester)
                                .onPreviewKeyEvent { event ->
                                    if (
                                        event.type == KeyEventType.KeyDown &&
                                        isSelectSubmitKey(event) &&
                                        query.isNotBlank()
                                    ) {
                                        createOrSelect(query.trim())
                                        true
                                    } else {
                                        false
                                    }
                                },
                            decorationBox = { inner ->
                                if (query.isEmpty() && selected == null) {
                                    Text(
                                        text = placeholder,
                                        color = tokens.emptyText,
                                        fontSize = fontSize,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                inner()
                            },
                        )
                    } else if (selected != null) {
                        if (renderLabel != null) {
                            renderLabel(selected, true)
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                selected.icon?.let { icon ->
                                    Box(modifier = Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                                        icon()
                                    }
                                }
                                Text(
                                    text = selected.label,
                                    color = if (disabled) palette.textDisabled else palette.text,
                                    fontSize = fontSize,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = placeholder,
                            color = tokens.emptyText,
                            fontSize = fontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            AnimatedVisibility(visible = clearable && hasSelection && !disabled) {
                SelectClearButton(
                    tokens = NativeThemeDefaults.semantic.input,
                    onClick = { clearSelected() },
                )
            }
            if (loading) {
                SelectLoadingGlyph(color = palette.primary)
            } else if (showArrow) {
                if (arrow != null) arrow(expanded) else SelectArrowGlyph(expanded, palette.textMuted)
            }
        }

        if (expanded) {
            val width = with(density) { max(widthPx, 1).toDp() }
            val menuShape = RoundedCornerShape(metrics.radiusLarge)
            val transformOrigin = selectMenuTransformOrigin(placement)
            key(placement) {
                Popup(
                    popupPositionProvider = menuPositionProvider,
                    onDismissRequest = {
                        lastDismissNanos = System.nanoTime()
                        setExpanded(false)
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
                        enter = fadeIn(tween(90, easing = NaiveSelectEaseOut)) +
                            scaleIn(
                                animationSpec = tween(160, easing = NaiveSelectEaseOut),
                                initialScale = 0.98f,
                                transformOrigin = transformOrigin,
                            ),
                        exit = fadeOut(tween(130, easing = NaiveSelectEaseIn)) +
                            scaleOut(
                                animationSpec = tween(140, easing = NaiveSelectEaseIn),
                                targetScale = 0.94f,
                                transformOrigin = transformOrigin,
                            ),
                    ) {
                        Box(
                            modifier = Modifier
                                .then(
                                    if (consistentMenuWidth) Modifier.width(width)
                                    else Modifier.widthIn(min = 220.dp, max = 420.dp),
                                )
                                .shadow(elevation = 7.dp, shape = menuShape, clip = false),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                .background(tokens.menuBackground, menuShape)
                                .border(1.dp, tokens.menuBorder, menuShape)
                                .padding(vertical = 6.dp),
                            ) {
                                header?.let {
                                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)) { it() }
                                }
                                if (nodes.isEmpty() && !loading) {
                                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp)) {
                                        if (empty != null) empty() else Text("鏆傛棤鏁版嵁", color = tokens.emptyText, fontSize = 12.sp)
                                    }
                                } else {
                                    SelectMenu(
                                        nodes = nodes,
                                        selectedValues = selectedValues.toSet(),
                                        showCheckmark = showCheckmark,
                                        virtualScroll = virtualScroll,
                                        maxHeight = menuMaxHeight,
                                        onScroll = onScroll,
                                        renderOption = renderOption,
                                        onOptionSelect = { option ->
                                            if (option.disabled) return@SelectMenu
                                            if (multiple) setMulti(option) else setSingle(option)
                                        },
                                        onCreateSelect = { raw -> createOrSelect(raw) },
                                    )
                                }
                                action?.let {
                                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)) { it() }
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
private fun MultiTrigger(
    selected: List<NativeSelectOption>,
    hasSelection: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onCreateSubmit: (String) -> Unit,
    placeholder: String,
    placeholderColor: Color,
    textColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    filterable: Boolean,
    editable: Boolean,
    inputFocusRequester: androidx.compose.ui.focus.FocusRequester,
    disabled: Boolean,
    maxTagCount: Int?,
    renderTag: (@Composable (NativeSelectOption, () -> Unit) -> Unit)?,
    onRemove: (NativeSelectOption) -> Unit,
) {
    val visible = maxTagCount?.coerceAtLeast(0)
    val tags = if (visible == null) selected else selected.take(visible)
    val hidden = if (visible == null) 0 else (selected.size - visible).coerceAtLeast(0)

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tags.forEach { option ->
            if (renderTag != null) {
                renderTag(option) { if (!disabled) onRemove(option) }
            } else {
                SelectTag(
                    option = option,
                    onClose = if (disabled) null else ({ onRemove(option) }),
                )
            }
        }
        if (hidden > 0) {
            SelectTag(option = NativeSelectOption(label = "+$hidden", value = "__hidden__", tagColor = null), onClose = null)
        }
        if (filterable && editable) {
            BasicTextField(
                value = query,
                onValueChange = { if (!disabled) onQueryChange(it) },
                enabled = !disabled,
                singleLine = true,
                textStyle = TextStyle(color = textColor, fontSize = fontSize),
                cursorBrush = SolidColor(textColor),
                modifier = Modifier
                    .widthIn(min = 42.dp, max = 140.dp)
                    .focusRequester(inputFocusRequester)
                    .onPreviewKeyEvent { event ->
                        if (
                            event.type == KeyEventType.KeyDown &&
                            isSelectSubmitKey(event) &&
                            query.isNotBlank()
                        ) {
                            onCreateSubmit(query.trim())
                            true
                        } else {
                            false
                        }
                    },
                decorationBox = { inner ->
                    if (!hasSelection && query.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = placeholderColor,
                            fontSize = fontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                },
            )
        } else if (!hasSelection) {
            Text(text = placeholder, color = placeholderColor, fontSize = fontSize)
        }
    }
}

@Composable
private fun SelectTag(
    option: NativeSelectOption,
    onClose: (() -> Unit)?,
) {
    val tokens = NativeThemeDefaults.semantic.select
    val palette = NativeThemeDefaults.palette
    val tone = option.tagColor
    val background = if (tone == null) {
        tokens.tagBackground
    } else {
        tone.copy(alpha = if (palette.isDark) 0.3f else 0.14f)
    }
    val border = if (tone == null) {
        tokens.tagBorder
    } else {
        tone.copy(alpha = if (palette.isDark) 0.52f else 0.32f)
    }
    val textColor = tone ?: tokens.tagText

    Row(
        modifier = Modifier
            .background(background, RoundedCornerShape(4.dp))
            .border(1.dp, border, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = option.label,
            color = textColor,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (onClose != null) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        onClose()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(9.dp)) {
                    drawLine(
                        color = palette.textMuted,
                        start = androidx.compose.ui.geometry.Offset(1.4f, 1.4f),
                        end = androidx.compose.ui.geometry.Offset(size.width - 1.4f, size.height - 1.4f),
                        strokeWidth = 1.4f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = palette.textMuted,
                        start = androidx.compose.ui.geometry.Offset(size.width - 1.4f, 1.4f),
                        end = androidx.compose.ui.geometry.Offset(1.4f, size.height - 1.4f),
                        strokeWidth = 1.4f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectMenu(
    nodes: List<NativeSelectMenuNode>,
    selectedValues: Set<String>,
    showCheckmark: Boolean,
    virtualScroll: Boolean,
    maxHeight: Dp,
    onScroll: ((Float) -> Unit)?,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)?,
    onOptionSelect: (NativeSelectOption) -> Unit,
    onCreateSelect: (String) -> Unit,
) {
    val menuScrollState = rememberScrollState()
    if (virtualScroll) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .onPointerEvent(PointerEventType.Scroll) { event ->
                    val delta = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                    onScroll?.invoke(delta)
                },
        ) {
            items(
                items = nodes,
                key = { node ->
                    when (node) {
                        is NativeSelectMenuNode.Group -> "group-${node.key}"
                        is NativeSelectMenuNode.Option -> "option-${node.item.value}"
                        is NativeSelectMenuNode.Create -> "create-${node.label}"
                    }
                },
            ) { node ->
                SelectMenuNode(
                    node = node,
                    selectedValues = selectedValues,
                    showCheckmark = showCheckmark,
                    renderOption = renderOption,
                    onOptionSelect = onOptionSelect,
                    onCreateSelect = onCreateSelect,
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .verticalScroll(menuScrollState)
                .onPointerEvent(PointerEventType.Scroll) { event ->
                    val delta = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                    onScroll?.invoke(delta)
                },
        ) {
            nodes.forEach { node ->
                SelectMenuNode(
                    node = node,
                    selectedValues = selectedValues,
                    showCheckmark = showCheckmark,
                    renderOption = renderOption,
                    onOptionSelect = onOptionSelect,
                    onCreateSelect = onCreateSelect,
                )
            }
        }
    }
}

@Composable
private fun SelectMenuNode(
    node: NativeSelectMenuNode,
    selectedValues: Set<String>,
    showCheckmark: Boolean,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)?,
    onOptionSelect: (NativeSelectOption) -> Unit,
    onCreateSelect: (String) -> Unit,
) {
    when (node) {
        is NativeSelectMenuNode.Group -> {
            Text(
                text = node.label,
                color = NativeThemeDefaults.semantic.select.groupText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }

        is NativeSelectMenuNode.Option -> {
            SelectOptionRow(
                option = node.item,
                selected = node.item.value in selectedValues,
                showCheckmark = showCheckmark,
                renderOption = renderOption,
                onSelect = { onOptionSelect(node.item) },
            )
        }

        is NativeSelectMenuNode.Create -> {
            SelectCreateRowFixed(label = node.label, onCreateSelect = onCreateSelect)
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectOptionRow(
    option: NativeSelectOption,
    selected: Boolean,
    showCheckmark: Boolean,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)?,
    onSelect: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val interactionSource = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    val disabled = option.disabled
    val background = when {
        disabled -> Color.Transparent
        selected -> tokens.optionSelectedBackground
        hovered -> tokens.optionHover
        else -> Color.Transparent
    }
    val textColor = when {
        disabled -> tokens.optionDisabledText
        selected -> tokens.optionSelectedText
        else -> palette.text
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .heightIn(min = if (option.icon != null) 40.dp else 34.dp)
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .background(background, RoundedCornerShape(6.dp))
            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
            .clickable(
                enabled = !disabled,
                indication = null,
                interactionSource = interactionSource,
            ) { onSelect() }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (renderOption != null) {
            renderOption(option, selected, onSelect)
        } else {
            option.icon?.let { icon ->
                Box(
                    modifier = Modifier.size(18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
            }
            Text(
                text = option.label,
                color = textColor,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (showCheckmark) {
                SelectCheckmarkGlyph(
                    visible = selected,
                    color = if (disabled) tokens.optionDisabledText else tokens.optionSelectedText,
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectCreateRow(
    label: String,
    onCreateSelect: (String) -> Unit,
) {
    SelectCreateRowFixed(label = label, onCreateSelect = onCreateSelect)
    return
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val interactionSource = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    val background = if (hovered) tokens.optionHover else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .background(background, RoundedCornerShape(6.dp))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(indication = null, interactionSource = interactionSource) {
                onCreateSelect(label)
            }
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Text(
            text = "鍒涘缓閫夐」锛?label",
            color = palette.primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            )
        }
        Text(
            text = "鍒涘缓閫夐」锛?label",
            color = palette.primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectCreateRowFixed(
    label: String,
    onCreateSelect: (String) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val interactionSource = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    val background = if (hovered) tokens.optionHover else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .background(background, RoundedCornerShape(6.dp))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(indication = null, interactionSource = interactionSource) {
                onCreateSelect(label)
            }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "鍒涘缓閫夐」锛?label",
            color = palette.primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SelectCheckmarkGlyph(
    visible: Boolean,
    color: Color,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(160, easing = NaiveSelectEasing),
        label = "nativeSelectCheckAlpha",
    )
    Canvas(modifier = Modifier.size(13.dp).alpha(alpha)) {
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(1.4f, size.height * 0.56f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height - 1.4f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height - 1.4f),
            end = androidx.compose.ui.geometry.Offset(size.width - 1.2f, 2f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectClearButton(
    tokens: xyz.labmem.nativeui.theme.NativeInputTokens,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()

    val background by animateColorAsState(
        targetValue = when {
            pressed -> tokens.clearBackground.pressed
            hovered -> tokens.clearBackground.hover
            else -> tokens.clearBackground.rest
        },
        animationSpec = tween(180, easing = NaiveSelectEasing),
        label = "nativeSelectClearBackground",
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            pressed -> tokens.clearIcon.pressed
            hovered -> tokens.clearIcon.hover
            else -> tokens.clearIcon.rest
        },
        animationSpec = tween(180, easing = NaiveSelectEasing),
        label = "nativeSelectClearIcon",
    )
    Box(
        modifier = Modifier
            .size(16.dp)
            .background(background, RoundedCornerShape(999.dp))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(
                indication = null,
                interactionSource = interactionSource,
            ) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(10.dp)) {
            drawLine(
                color = iconColor,
                start = androidx.compose.ui.geometry.Offset(1.5f, 1.5f),
                end = androidx.compose.ui.geometry.Offset(size.width - 1.5f, size.height - 1.5f),
                strokeWidth = 1.7f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = iconColor,
                start = androidx.compose.ui.geometry.Offset(size.width - 1.5f, 1.5f),
                end = androidx.compose.ui.geometry.Offset(1.5f, size.height - 1.5f),
                strokeWidth = 1.7f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun SelectArrowGlyph(
    expanded: Boolean,
    color: Color,
) {
    val alpha by animateFloatAsState(
        targetValue = if (expanded) 0.95f else 0.84f,
        animationSpec = tween(170, easing = NaiveSelectEasing),
        label = "nativeSelectArrowAlpha",
    )
    Canvas(modifier = Modifier.size(12.dp).alpha(alpha)) {
        val topY = size.height * if (expanded) 0.35f else 0.65f
        val bottomY = size.height * if (expanded) 0.65f else 0.35f
        val cx = size.width / 2f
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(2f, topY),
            end = androidx.compose.ui.geometry.Offset(cx, bottomY),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(cx, bottomY),
            end = androidx.compose.ui.geometry.Offset(size.width - 2f, topY),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun SelectLoadingGlyph(color: Color) {
    NativeLoadingSpinner(
        size = 12.dp,
        color = color,
        strokeWidth = 1.8f,
    )
}


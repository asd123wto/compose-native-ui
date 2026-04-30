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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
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

private data class NativeSelectPendingTarget(
    val key: String,
    val option: NativeSelectOption? = null,
    val createLabel: String? = null,
)

private fun nativeSelectMenuNodeKey(node: NativeSelectMenuNode): String {
    return when (node) {
        is NativeSelectMenuNode.Group -> "group-${node.key}"
        is NativeSelectMenuNode.Option -> "option-${node.item.value}"
        is NativeSelectMenuNode.Create -> "create-${node.label}"
    }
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
    placeholder: String? = null,
    disabled: Boolean? = null,
    clearable: Boolean? = null,
    filterable: Boolean = false,
    remote: Boolean = false,
    tag: Boolean = false,
    loading: Boolean = false,
    size: NativeSize? = null,
    menuSize: NativeSize? = null,
    status: NativeStatus? = null,
    bordered: Boolean? = null,
    showArrow: Boolean = true,
    showCheckmark: Boolean = true,
    consistentMenuWidth: Boolean? = null,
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
    filter: ((String, NativeSelectOption) -> Boolean)? = null,
    onSearch: ((String) -> Unit)? = null,
    onScroll: ((Float) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    onValueChangeWithOption: ((String?, NativeSelectOption?) -> Unit)? = null,
    onValuesChangeWithOptions: ((List<String>, List<NativeSelectOption>) -> Unit)? = null,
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
    val selectDefaults = NativeThemeDefaults.componentDefaults.select
    val locale = NativeThemeDefaults.locale
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
        defaultSize = selectDefaults?.size ?: NativeSize.Medium,
    )
    val density = androidx.compose.ui.platform.LocalDensity.current
    val inputFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val multiInputFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val triggerFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val triggerClickInteraction = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    var triggerFocused by remember { mutableStateOf(false) }
    var widthPx by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var innerShow by remember { mutableStateOf(false) }
    var requestInputFocusSignal by remember { mutableStateOf(0) }
    var lastDismissNanos by remember { mutableLongStateOf(0L) }
    var suppressNextToggle by remember { mutableStateOf(false) }
    var pendingKey by remember { mutableStateOf<String?>(null) }
    val resolvedDisabled = formFieldState.disabled
    val resolvedPlaceholder = placeholder ?: locale.selectPlaceholder
    val resolvedSize = formFieldState.size
    val resolvedMenuSize = menuSize ?: resolvedSize
    val resolvedClearable = clearable ?: selectDefaults?.clearable ?: false
    val resolvedBordered = bordered ?: selectDefaults?.bordered ?: true
    val resolvedConsistentMenuWidth = consistentMenuWidth ?: selectDefaults?.consistentMenuWidth ?: true
    val resolvedStatus = formFieldState.status
    val expanded = show ?: innerShow
    val created = remember { mutableStateListOf<NativeSelectOption>() }

    fun requestFormValidation(trigger: String) {
        formFieldState.formItemState?.requestValidation?.invoke(trigger)
    }

    fun setExpanded(next: Boolean) {
        if (next == expanded) return
        if (show == null) innerShow = next
        onShowChange?.invoke(next)
        if (next) {
            onFocus?.invoke()
            requestFormValidation(NativeFormTrigger.Focus)
        } else {
            onBlur?.invoke()
            requestFormValidation(NativeFormTrigger.Blur)
        }
    }

    fun clearSelected() {
        if (multiple) {
            onValuesChange?.invoke(emptyList())
            onValuesChangeWithOptions?.invoke(emptyList(), emptyList())
        } else {
            onValueChange(null)
            onValueChangeWithOption?.invoke(null, null)
        }
        if (clearCreatedOptionsOnClear) created.clear()
        query = ""
        onClear?.invoke()
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }

    DisposableEffect(controller, resolvedDisabled, filterable) {
        controller?.clearAction = { if (!resolvedDisabled) clearSelected() }
        controller?.focusAction = {
            if (!resolvedDisabled) {
                setExpanded(true)
                if (filterable) requestInputFocusSignal += 1
            }
        }
        controller?.blurAction = {
            setExpanded(false)
        }
        controller?.openAction = {
            if (!resolvedDisabled) {
                setExpanded(true)
                if (filterable) requestInputFocusSignal += 1
            }
        }
        controller?.closeAction = { setExpanded(false) }
        onDispose {
            controller?.clearAction = null
            controller?.focusAction = null
            controller?.blurAction = null
            controller?.openAction = null
            controller?.closeAction = null
        }
    }

    LaunchedEffect(expanded, filterable, requestInputFocusSignal, multiple) {
        if (expanded && filterable && !resolvedDisabled) {
            withFrameNanos { }
            val requester = if (multiple) multiInputFocusRequester else inputFocusRequester
            val first = runCatching { requester.requestFocus() }.isSuccess
            if (!first) {
                delay(16)
                runCatching { requester.requestFocus() }
            }
        }
    }

    val createdOptions = created.toList()
    val merged = remember(options, createdOptions) {
        if (createdOptions.isEmpty()) options else options + createdOptions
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
        val filterText = query.trim()
        val source = if (!filterable || remote || filterText.isBlank()) {
            merged
        } else {
            merged.mapNotNull { entry ->
                when (entry) {
                    is NativeSelectOption -> {
                        val matches = filter?.invoke(filterText, entry) ?: entry.label.contains(filterText, true)
                        if (matches) entry else null
                    }
                    is NativeSelectGroupOption -> {
                        val children = entry.children.filter { option ->
                            filter?.invoke(filterText, option) ?: option.label.contains(filterText, true)
                        }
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
    val pendingTargets = remember(nodes) {
        buildList {
            nodes.forEach { node ->
                when (node) {
                    is NativeSelectMenuNode.Option -> if (!node.item.disabled) {
                        add(
                            NativeSelectPendingTarget(
                                key = nativeSelectMenuNodeKey(node),
                                option = node.item,
                            ),
                        )
                    }
                    is NativeSelectMenuNode.Create -> {
                        add(
                            NativeSelectPendingTarget(
                                key = nativeSelectMenuNodeKey(node),
                                createLabel = node.label,
                            ),
                        )
                    }
                    is NativeSelectMenuNode.Group -> Unit
                }
            }
        }
    }

    val statusColor = when (resolvedStatus) {
        NativeStatus.Default -> inputTokens.border
        NativeStatus.Success -> palette.success
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
    }
    val borderColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> inputTokens.borderDisabled
            expanded -> palette.primary
            resolvedStatus != NativeStatus.Default -> statusColor
            hovered -> inputTokens.borderHover
            else -> inputTokens.border
        },
        animationSpec = tween(motion.durationMid, easing = NaiveSelectEasing),
        label = "nativeSelectBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (resolvedDisabled) inputTokens.backgroundDisabled else inputTokens.background,
        animationSpec = tween(motion.durationMid, easing = NaiveSelectEasing),
        label = "nativeSelectBackground",
    )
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
    val menuFontSize = when (resolvedMenuSize) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 13.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val menuPositionProvider = remember(placement) {
        NativeSelectPopupPositionProvider(placement = placement, gapPx = 4, marginPx = 8)
    }
    val optionHeight = when (resolvedMenuSize) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val menuMaxHeightResolved = menuMaxHeight.coerceAtMost(optionHeight * 7.6f + 8.dp)
    val triggerStartPadding = 12.dp
    val triggerEndPadding = 10.dp
    val singleVerticalPadding = 0.dp
    val multipleVerticalPaddingTop = 3.dp
    val multipleVerticalPaddingBottom = 0.dp
    val suffixReservedWidth = when {
        resolvedClearable || loading || showArrow -> 26.dp
        else -> 0.dp
    }

    fun defaultPendingKey(preferLast: Boolean = false): String? {
        if (pendingTargets.isEmpty()) return null
        val selectedTarget = selectedValues.firstOrNull()?.let { value ->
            pendingTargets.firstOrNull { it.option?.value == value }?.key
        }
        if (selectedTarget != null) return selectedTarget
        return if (preferLast) pendingTargets.last().key else pendingTargets.first().key
    }

    fun ensureExpanded(preferLastPending: Boolean = false) {
        if (!expanded) {
            setExpanded(true)
            pendingKey = defaultPendingKey(preferLastPending)
            if (filterable || showOnFocus) {
                requestInputFocusSignal += 1
            }
        } else if (pendingKey == null) {
            pendingKey = defaultPendingKey(preferLastPending)
        }
    }

    fun movePending(delta: Int): Boolean {
        if (pendingTargets.isEmpty()) return false
        if (!expanded) {
            ensureExpanded(preferLastPending = delta < 0)
            return true
        }
        val currentIndex = pendingTargets.indexOfFirst { it.key == pendingKey }
        val nextIndex = when {
            currentIndex == -1 -> if (delta >= 0) 0 else pendingTargets.lastIndex
            else -> (currentIndex + delta).coerceIn(0, pendingTargets.lastIndex)
        }
        pendingKey = pendingTargets[nextIndex].key
        return true
    }

    fun setSingle(option: NativeSelectOption) {
        onValueChange(option.value)
        onValueChangeWithOption?.invoke(option.value, option)
        if (clearFilterAfterSelect) query = ""
        pendingKey = "option-${option.value}"
        setExpanded(false)
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }
    fun setMulti(option: NativeSelectOption) {
        val change = onValuesChange ?: return
        val next = if (option.value in selectedValues) {
            selectedValues - option.value
        } else {
            selectedValues + option.value
        }
        change(next)
        onValuesChangeWithOptions?.invoke(next, next.mapNotNull { optionMap[it] ?: fallbackOption?.invoke(it) })
        if (clearFilterAfterSelect) query = ""
        pendingKey = "option-${option.value}"
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }
    fun createOrSelect(raw: String) {
        if (!tag || !filterable || resolvedDisabled) return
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
            val next = (selectedValues + target.value).distinct()
            onValuesChange?.invoke(next)
            val callbackOptionMap = optionMap + (target.value to target)
            onValuesChangeWithOptions?.invoke(next, next.mapNotNull { callbackOptionMap[it] ?: fallbackOption?.invoke(it) })
        } else {
            onValueChange(target.value)
            onValueChangeWithOption?.invoke(target.value, target)
            setExpanded(false)
        }
        pendingKey = "option-${target.value}"
        if (clearFilterAfterSelect) query = ""
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }

    fun activatePending(): Boolean {
        val target = pendingTargets.firstOrNull { it.key == pendingKey } ?: return false
        val option = target.option
        return when {
            option != null -> {
                if (multiple) setMulti(option) else setSingle(option)
                true
            }
            target.createLabel != null -> {
                createOrSelect(target.createLabel)
                true
            }
            else -> false
        }
    }

    fun handleTriggerKeyEvent(event: KeyEvent, fromInput: Boolean = false): Boolean {
        if (resolvedDisabled || event.type != KeyEventType.KeyDown) return false
        return when (event.key) {
            Key.DirectionDown -> movePending(1)
            Key.DirectionUp -> movePending(-1)
            Key.Escape -> {
                if (expanded) {
                    setExpanded(false)
                    pendingKey = null
                    true
                } else {
                    false
                }
            }
            Key.Enter, Key.NumPadEnter -> {
                when {
                    fromInput && query.isNotBlank() && createEnabled -> {
                        createOrSelect(query.trim())
                        true
                    }
                    expanded -> activatePending()
                    else -> {
                        ensureExpanded()
                        true
                    }
                }
            }
            Key.Spacebar -> {
                if (fromInput) {
                    false
                } else if (expanded) {
                    activatePending()
                } else {
                    ensureExpanded()
                    true
                }
            }
            else -> false
        }
    }

    LaunchedEffect(expanded, nodes, selectedValues) {
        pendingKey = if (expanded) {
            pendingKey?.takeIf { key -> pendingTargets.any { it.key == key } } ?: defaultPendingKey()
        } else {
            null
        }
    }

    Box(modifier = modifier) {
        val allowToggleClick = !(expanded && filterable)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx = it.width }
                .onPointerEvent(PointerEventType.Enter) { hovered = true }
                .onPointerEvent(PointerEventType.Exit) { hovered = false }
                .onPointerEvent(PointerEventType.Press) {
                    if (!resolvedDisabled && expanded && !filterable) {
                        suppressNextToggle = true
                        setExpanded(false)
                    }
                }
                .pointerHoverIcon(nativeClickablePointerIcon(!resolvedDisabled))
                .background(backgroundColor, RoundedCornerShape(metrics.radiusSmall))
                .then(if (resolvedBordered) Modifier.border(1.dp, borderColor, RoundedCornerShape(metrics.radiusSmall)) else Modifier)
                .defaultMinSize(minHeight = minHeight)
                .focusRequester(triggerFocusRequester)
                .focusable(enabled = !resolvedDisabled && !filterable)
                .onFocusChanged {
                    triggerFocused = it.hasFocus || it.isFocused
                    if (showOnFocus && triggerFocused && !resolvedDisabled) {
                        ensureExpanded()
                    }
                }
                .onPreviewKeyEvent { handleTriggerKeyEvent(it) }
                .drawWithContent {
                    drawContent()
                    val ringAlpha = when {
                        resolvedDisabled -> 0f
                        expanded || triggerFocused -> 1f
                        hovered -> 0.6f
                        else -> 0f
                    }
                    val ringStroke = when {
                        expanded || triggerFocused -> 2f
                        hovered -> 1f
                        else -> 0f
                    }
                    if (ringStroke > 0f && ringAlpha > 0f) {
                        val radius = metrics.radiusSmall.toPx()
                        val inset = ringStroke / 2f
                        val contentSize = this.size
                        val ringColor = when {
                            expanded || triggerFocused -> when (resolvedStatus) {
                                NativeStatus.Default -> inputTokens.focusRing.copy(alpha = ringAlpha)
                                NativeStatus.Success -> palette.success.copy(alpha = 0.24f * ringAlpha)
                                NativeStatus.Warning -> palette.warning.copy(alpha = 0.24f * ringAlpha)
                                NativeStatus.Error -> palette.error.copy(alpha = 0.24f * ringAlpha)
                            }
                            else -> inputTokens.hoverOutline.copy(alpha = ringAlpha)
                        }
                        drawRoundRect(
                            color = ringColor,
                            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                            size = androidx.compose.ui.geometry.Size(
                                contentSize.width - inset * 2f,
                                contentSize.height - inset * 2f,
                            ),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = ringStroke),
                        )
                    }
                }
                .clickable(
                    enabled = !resolvedDisabled && allowToggleClick,
                    indication = null,
                    interactionSource = triggerClickInteraction,
                ) {
                    if (suppressNextToggle) {
                        suppressNextToggle = false
                        return@clickable
                    }
                    val now = System.nanoTime()
                    if (!expanded && now - lastDismissNanos < NativeSelectDismissGuardNanos) return@clickable
                    if (expanded) {
                        setExpanded(false)
                        pendingKey = null
                    } else {
                        ensureExpanded()
                    }
                }
                .padding(
                    start = triggerStartPadding,
                    end = triggerEndPadding,
                    top = if (multiple) multipleVerticalPaddingTop else singleVerticalPadding,
                    bottom = if (multiple) multipleVerticalPaddingBottom else singleVerticalPadding,
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = suffixReservedWidth)
                    .align(Alignment.CenterStart),
            ) {
                if (multiple) {
                    MultiTrigger(
                        selected = selectedOptions,
                        hasSelection = hasSelection,
                        query = query,
                        onQueryChange = { query = it },
                        onCreateSubmit = { createOrSelect(it) },
                        placeholder = resolvedPlaceholder,
                        placeholderColor = tokens.emptyText,
                        textColor = if (resolvedDisabled) palette.textDisabled else palette.text,
                        fontSize = fontSize,
                        filterable = filterable,
                        editable = expanded,
                        inputFocusRequester = multiInputFocusRequester,
                        disabled = resolvedDisabled,
                        maxTagCount = maxTagCount,
                        renderTag = renderTag,
                        tagFontSize = 14.sp,
                        onInputPreviewKeyEvent = { handleTriggerKeyEvent(it, fromInput = true) },
                        onRemove = { option ->
                            onValuesChange?.invoke(selectedValues - option.value)
                            requestFormValidation(NativeFormTrigger.Change)
                            requestFormValidation(NativeFormTrigger.Input)
                        },
                    )
                } else {
                    val selected = selectedOptions.firstOrNull()
                    val showInput = filterable && expanded
                    if (showInput) {
                        BasicTextField(
                            value = query,
                            onValueChange = { next ->
                                if (!resolvedDisabled) {
                                    query = next
                                }
                            },
                            enabled = !resolvedDisabled,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = if (resolvedDisabled) palette.textDisabled else palette.text,
                                fontSize = fontSize,
                            ),
                            cursorBrush = SolidColor(palette.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(inputFocusRequester)
                                .onPreviewKeyEvent { event ->
                                    handleTriggerKeyEvent(event, fromInput = true)
                                },
                            decorationBox = { inner ->
                                if (query.isEmpty() && selected == null) {
                                    Text(
                                        text = resolvedPlaceholder,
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
                                    color = if (resolvedDisabled) palette.textDisabled else palette.text,
                                    fontSize = fontSize,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = resolvedPlaceholder,
                            color = tokens.emptyText,
                            fontSize = fontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            val showClear = resolvedClearable && hasSelection && !resolvedDisabled && (hovered || expanded)
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NativeFieldClearButton(
                    tokens = NativeThemeDefaults.semantic.input,
                    visible = showClear,
                    onClick = { clearSelected() },
                )
                if (!showClear && loading) {
                    SelectLoadingGlyph(color = palette.primary)
                } else if (!showClear && showArrow) {
                    if (arrow != null) arrow(expanded) else SelectArrowGlyph(expanded, palette.textMuted)
                }
            }
        }

        if (expanded) {
            val width = with(density) { max(widthPx, 1).toDp() }
            val menuShape = RoundedCornerShape(metrics.radiusSmall)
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
                        enter = fadeIn(tween(motion.durationFast, easing = NaiveSelectEaseOut)) +
                            scaleIn(
                                animationSpec = tween(motion.durationFast, easing = NaiveSelectEaseOut),
                                initialScale = 0.98f,
                                transformOrigin = transformOrigin,
                            ),
                        exit = fadeOut(tween(motion.durationFast, easing = NaiveSelectEaseIn)) +
                            scaleOut(
                                animationSpec = tween(motion.durationFast, easing = NaiveSelectEaseIn),
                                targetScale = 0.94f,
                                transformOrigin = transformOrigin,
                            ),
                    ) {
                        Box(
                            modifier = Modifier
                                .then(
                                    if (resolvedConsistentMenuWidth) Modifier.width(width)
                                    else Modifier.widthIn(min = 220.dp, max = 420.dp),
                                )
                                .shadow(elevation = 8.dp, shape = menuShape, clip = false),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(tokens.menuBackground, menuShape)
                                    .border(1.dp, tokens.menuBorder, menuShape),
                            ) {
                                header?.let {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                    ) { it() }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 1.dp)
                                            .background(inputTokens.border),
                                    )
                                }
                                when {
                                    loading -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 32.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            SelectLoadingGlyph(color = palette.primary)
                                        }
                                    }
                                    nodes.isEmpty() -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 12.dp),
                                        ) {
                                            if (empty != null) empty() else Text(locale.emptyDescription, color = tokens.emptyText, fontSize = 12.sp)
                                        }
                                    }
                                    else -> {
                                        SelectMenu(
                                            nodes = nodes,
                                            selectedValues = selectedValues.toSet(),
                                            pendingKey = pendingKey,
                                            itemHeight = optionHeight,
                                            itemFontSize = menuFontSize,
                                            showCheckmark = showCheckmark,
                                            virtualScroll = virtualScroll,
                                            maxHeight = menuMaxHeightResolved,
                                            onScroll = onScroll,
                                            renderOption = renderOption,
                                            onPendingChange = { pendingKey = it },
                                            onOptionSelect = { option ->
                                                if (option.disabled) return@SelectMenu
                                                if (multiple) setMulti(option) else setSingle(option)
                                            },
                                            onCreateSelect = { raw -> createOrSelect(raw) },
                                        )
                                    }
                                }
                                action?.let {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 1.dp)
                                            .background(inputTokens.border),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                    ) { it() }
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
    tagFontSize: androidx.compose.ui.unit.TextUnit,
    onInputPreviewKeyEvent: ((KeyEvent) -> Boolean)?,
    onRemove: (NativeSelectOption) -> Unit,
) {
    val visible = maxTagCount?.coerceAtLeast(0)
    val tags = if (visible == null) selected else selected.take(visible)
    val hidden = if (visible == null) 0 else (selected.size - visible).coerceAtLeast(0)

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        tags.forEach { option ->
            Box(modifier = Modifier.padding(end = 7.dp, bottom = 3.dp)) {
                if (renderTag != null) {
                    renderTag(option) { if (!disabled) onRemove(option) }
                } else {
                    SelectTag(
                        option = option,
                        onClose = if (disabled) null else ({ onRemove(option) }),
                        disabled = disabled,
                        fontSize = tagFontSize,
                    )
                }
            }
        }
        if (hidden > 0) {
            Box(modifier = Modifier.padding(end = 7.dp, bottom = 3.dp)) {
                SelectTag(
                    option = NativeSelectOption(label = "+$hidden", value = "__hidden__", tagColor = null),
                    onClose = null,
                    disabled = disabled,
                    fontSize = tagFontSize,
                )
            }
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
                    .padding(bottom = 3.dp)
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
                            onInputPreviewKeyEvent?.invoke(event) == true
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
    disabled: Boolean,
    fontSize: androidx.compose.ui.unit.TextUnit,
) {
    val tokens = NativeThemeDefaults.semantic.select
    val palette = NativeThemeDefaults.palette
    val tone = option.tagColor
    val background = if (tone == null) {
        if (disabled) palette.cardAlt else tokens.tagBackground
    } else {
        tone.copy(alpha = if (palette.isDark) 0.3f else 0.14f)
    }
    val border = if (tone == null) {
        tokens.tagBorder
    } else {
        tone.copy(alpha = if (palette.isDark) 0.52f else 0.32f)
    }
    val textColor = if (disabled) palette.textDisabled else (tone ?: tokens.tagText)

    Row(
        modifier = Modifier
            .background(background, RoundedCornerShape(4.dp))
            .border(1.dp, border, RoundedCornerShape(4.dp))
            .defaultMinSize(minHeight = 28.dp)
            .padding(start = 8.dp, end = if (onClose != null) 6.dp else 8.dp, top = 0.dp, bottom = 0.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = option.label,
            color = textColor,
            fontSize = fontSize,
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
    pendingKey: String?,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    showCheckmark: Boolean,
    virtualScroll: Boolean,
    maxHeight: Dp,
    onScroll: ((Float) -> Unit)?,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)?,
    onPendingChange: (String?) -> Unit,
    onOptionSelect: (NativeSelectOption) -> Unit,
    onCreateSelect: (String) -> Unit,
) {
    val menuScrollState = rememberScrollState()
    if (virtualScroll) {
        val listState = rememberLazyListState()
        LaunchedEffect(nodes, pendingKey) {
            val targetIndex = nodes.indexOfFirst { nativeSelectMenuNodeKey(it) == pendingKey }
            if (targetIndex >= 0) {
                listState.scrollToItem(targetIndex)
            }
        }
        var listHovered by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .onPointerEvent(PointerEventType.Enter) { listHovered = true }
                .onPointerEvent(PointerEventType.Exit) { listHovered = false },
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxHeight)
                    .padding(end = 8.dp, top = 4.dp, bottom = 4.dp)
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
                        pending = nativeSelectMenuNodeKey(node) == pendingKey,
                        itemHeight = itemHeight,
                        itemFontSize = itemFontSize,
                        showCheckmark = showCheckmark,
                        renderOption = renderOption,
                        onPending = { onPendingChange(nativeSelectMenuNodeKey(node)) },
                        onOptionSelect = onOptionSelect,
                        onCreateSelect = onCreateSelect,
                    )
                }
            }
            NativeLazyVerticalScrollbar(
                state = listState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                visible = listHovered,
            )
        }
    } else {
        val showScrollbar = menuScrollState.maxValue > 0
        var menuHovered by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .onPointerEvent(PointerEventType.Enter) { menuHovered = true }
                .onPointerEvent(PointerEventType.Exit) { menuHovered = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxHeight)
                    .padding(vertical = 4.dp)
                    .padding(end = if (showScrollbar) 8.dp else 0.dp)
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
                        pending = nativeSelectMenuNodeKey(node) == pendingKey,
                        itemHeight = itemHeight,
                        itemFontSize = itemFontSize,
                        showCheckmark = showCheckmark,
                        renderOption = renderOption,
                        onPending = { onPendingChange(nativeSelectMenuNodeKey(node)) },
                        onOptionSelect = onOptionSelect,
                        onCreateSelect = onCreateSelect,
                    )
                }
            }
            if (showScrollbar) {
                NativeScrollStateVerticalScrollbar(
                    state = menuScrollState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(vertical = 2.dp),
                    visible = menuHovered,
                )
            }
        }
    }
}

@Composable
private fun SelectMenuNode(
    node: NativeSelectMenuNode,
    selectedValues: Set<String>,
    pending: Boolean,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    showCheckmark: Boolean,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)?,
    onPending: () -> Unit,
    onOptionSelect: (NativeSelectOption) -> Unit,
    onCreateSelect: (String) -> Unit,
) {
    when (node) {
        is NativeSelectMenuNode.Group -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = itemHeight)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                text = node.label,
                color = NativeThemeDefaults.semantic.select.groupText,
                fontSize = itemFontSize,
                fontWeight = FontWeight.Medium,
            )
        }
        }

        is NativeSelectMenuNode.Option -> {
            SelectOptionRow(
                option = node.item,
                selected = node.item.value in selectedValues,
                pending = pending,
                itemHeight = itemHeight,
                itemFontSize = itemFontSize,
                showCheckmark = showCheckmark,
                renderOption = renderOption,
                onPending = onPending,
                onSelect = { onOptionSelect(node.item) },
            )
        }

        is NativeSelectMenuNode.Create -> {
            SelectCreateRowFixed(
                label = node.label,
                pending = pending,
                itemHeight = itemHeight,
                itemFontSize = itemFontSize,
                onPending = onPending,
                onCreateSelect = onCreateSelect,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectOptionRow(
    option: NativeSelectOption,
    selected: Boolean,
    pending: Boolean,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    showCheckmark: Boolean,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)?,
    onPending: () -> Unit,
    onSelect: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val interactionSource = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    val disabled = option.disabled
    val background = when {
        disabled -> Color.Transparent
        pending || hovered -> tokens.optionHover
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
            .heightIn(min = itemHeight)
            .onPointerEvent(PointerEventType.Enter) {
                hovered = true
                onPending()
            }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .padding(horizontal = 4.dp)
            .background(background, RoundedCornerShape(4.dp))
            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
            .clickable(
                enabled = !disabled,
                indication = null,
                interactionSource = interactionSource,
            ) { onSelect() }
            .padding(start = 12.dp, end = if (showCheckmark) 28.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (renderOption != null) {
            renderOption(option, selected, onSelect)
        } else {
            option.icon?.let { icon ->
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .padding(end = 8.dp),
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
                    .width(20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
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
    SelectCreateRowFixed(
        label = label,
        pending = false,
        itemHeight = NativeThemeDefaults.metrics.heightMedium,
        itemFontSize = 14.sp,
        onPending = {},
        onCreateSelect = onCreateSelect,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectCreateRowFixed(
    label: String,
    pending: Boolean,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    onPending: () -> Unit,
    onCreateSelect: (String) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val interactionSource = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    val background = if (pending || hovered) tokens.optionHover else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = itemHeight)
            .onPointerEvent(PointerEventType.Enter) {
                hovered = true
                onPending()
            }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .padding(horizontal = 4.dp)
            .background(background, RoundedCornerShape(4.dp))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(indication = null, interactionSource = interactionSource) {
                onCreateSelect(label)
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = NativeThemeDefaults.locale.createOptionLabel(label),
            color = palette.primary,
            fontSize = itemFontSize,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SelectCheckmarkGlyph(
    visible: Boolean,
    color: Color,
) {
    val motion = NativeThemeDefaults.motion
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NaiveSelectEasing),
        label = "nativeSelectCheckAlpha",
    )
    Canvas(modifier = Modifier.size(16.dp).alpha(alpha)) {
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.56f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.78f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.78f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.22f),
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
    NativeFieldClearButton(tokens = tokens, visible = true, onClick = onClick)
}

@Composable
private fun SelectArrowGlyph(
    expanded: Boolean,
    color: Color,
) {
    val motion = NativeThemeDefaults.motion
    val alpha by animateFloatAsState(
        targetValue = if (expanded) 0.95f else 0.84f,
        animationSpec = tween(motion.durationFast, easing = NaiveSelectEasing),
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


package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.style.TextOverflow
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
import xyz.labmem.compose.nativeui.core.NativeFieldSlots
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.max
import kotlin.ranges.coerceAtLeast
import kotlin.ranges.coerceAtMost

private val NativeAutoCompleteEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeAutoCompleteEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)

/**
 * @author ltty
 */
sealed interface NativeAutoCompleteEntry

/**
 * @author ltty
 */
data class NativeAutoCompleteOption(
    val label: String,
    val value: String = label,
    val disabled: Boolean = false,
) : NativeAutoCompleteEntry

/**
 * @author ltty
 */
data class NativeAutoCompleteGroupOption(
    val key: String,
    val label: String,
    val children: List<NativeAutoCompleteOption>,
) : NativeAutoCompleteEntry

/** Stable public anatomy exposed by [NativeAutoComplete]. */
enum class NativeAutoCompletePart {
    Input,
    Menu,
    Option,
    Group,
    Empty,
}

/** Identifies the keyed AutoComplete node associated with a public part. */
enum class NativeAutoCompleteNodeType {
    Input,
    Menu,
    Option,
    Group,
    Empty,
}

/** Stable identity supplied to AutoComplete style and interaction resolvers. */
@Stable
data class NativeAutoCompletePartScope(
    val part: NativeAutoCompletePart,
    val key: String?,
    val nodeType: NativeAutoCompleteNodeType,
)

/** Common part state plus AutoComplete pending context. */
@Stable
data class NativeAutoCompletePartState(
    val scope: NativeAutoCompletePartScope,
    val state: NativePartState,
    val pending: Boolean = false,
) {
    val part: NativeAutoCompletePart get() = scope.part
    val key: String? get() = scope.key
    val nodeType: NativeAutoCompleteNodeType get() = scope.nodeType
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val loading: Boolean get() = state.loading
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
    val expanded: Boolean get() = state.expanded
}

/** Resolves one AutoComplete part's visual modifier. */
@Stable
fun interface NativeAutoCompletePartStyle {
    @Composable
    fun resolve(state: NativeAutoCompletePartState): Modifier
}

/** Resolves semantic handlers for one keyed AutoComplete part. */
@Stable
fun interface NativeAutoCompletePartInteractions {
    fun resolve(scope: NativeAutoCompletePartScope): NativeInteractions?
}

/** Per-instance visual overrides for AutoComplete's public anatomy. */
@Immutable
data class NativeAutoCompleteStyle(
    val input: NativeAutoCompletePartStyle? = null,
    val menu: NativeAutoCompletePartStyle? = null,
    val option: NativeAutoCompletePartStyle? = null,
    val group: NativeAutoCompletePartStyle? = null,
    val empty: NativeAutoCompletePartStyle? = null,
)

/** Semantic handlers for fixed and keyed AutoComplete parts. */
@Immutable
data class NativeAutoCompleteInteractions(
    val input: NativeInteractions? = null,
    val menu: NativeInteractions? = null,
    val option: NativeAutoCompletePartInteractions? = null,
    val group: NativeAutoCompletePartInteractions? = null,
    val empty: NativeInteractions? = null,
)

internal val NativeAutoCompleteInputPartScope = NativeAutoCompletePartScope(
    part = NativeAutoCompletePart.Input,
    key = null,
    nodeType = NativeAutoCompleteNodeType.Input,
)
internal val NativeAutoCompleteMenuPartScope = NativeAutoCompletePartScope(
    part = NativeAutoCompletePart.Menu,
    key = null,
    nodeType = NativeAutoCompleteNodeType.Menu,
)
internal val NativeAutoCompleteEmptyPartScope = NativeAutoCompletePartScope(
    part = NativeAutoCompletePart.Empty,
    key = null,
    nodeType = NativeAutoCompleteNodeType.Empty,
)

internal fun NativeAutoCompleteStyle.resolve(part: NativeAutoCompletePart): NativeAutoCompletePartStyle? = when (part) {
    NativeAutoCompletePart.Input -> input
    NativeAutoCompletePart.Menu -> menu
    NativeAutoCompletePart.Option -> option
    NativeAutoCompletePart.Group -> group
    NativeAutoCompletePart.Empty -> empty
}

internal fun NativeAutoCompleteInteractions.resolve(
    scope: NativeAutoCompletePartScope,
): NativeInteractions? = when (scope.part) {
    NativeAutoCompletePart.Input -> input
    NativeAutoCompletePart.Menu -> menu
    NativeAutoCompletePart.Option -> option?.resolve(scope)
    NativeAutoCompletePart.Group -> group?.resolve(scope)
    NativeAutoCompletePart.Empty -> empty
}

internal fun nativeAutoCompletePartState(
    scope: NativeAutoCompletePartScope,
    disabled: Boolean,
    loading: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    pending: Boolean = false,
): NativeAutoCompletePartState = NativeAutoCompletePartState(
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
)

/**
 * @author ltty
 */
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
    return nativePopupTransformOrigin(placement.toNativePopupPlacement())
}

private fun NativeAutoCompletePlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativeAutoCompletePlacement.TopStart -> NativePopupPlacement.TopStart
    NativeAutoCompletePlacement.Top -> NativePopupPlacement.Top
    NativeAutoCompletePlacement.TopEnd -> NativePopupPlacement.TopEnd
    NativeAutoCompletePlacement.RightStart -> NativePopupPlacement.RightStart
    NativeAutoCompletePlacement.Right -> NativePopupPlacement.Right
    NativeAutoCompletePlacement.RightEnd -> NativePopupPlacement.RightEnd
    NativeAutoCompletePlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeAutoCompletePlacement.Bottom -> NativePopupPlacement.Bottom
    NativeAutoCompletePlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeAutoCompletePlacement.LeftStart -> NativePopupPlacement.LeftStart
    NativeAutoCompletePlacement.Left -> NativePopupPlacement.Left
    NativeAutoCompletePlacement.LeftEnd -> NativePopupPlacement.LeftEnd
}

/**
 * @author ltty
 */
@Stable
class NativeAutoCompleteController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
}

@Composable
fun rememberNativeAutoCompleteController(): NativeAutoCompleteController = remember { NativeAutoCompleteController() }

internal class NativeAutoCompleteControllerBinding {
    var inputController: NativeInputController? = null
    var disabled: Boolean = false

    fun focus() {
        if (!disabled) inputController?.focus()
    }

    fun blur() {
        inputController?.blur()
    }
}

internal data class NativeAutoCompleteControllerActions(
    val focus: () -> Unit,
    val blur: () -> Unit,
)

internal fun NativeAutoCompleteController.install(actions: NativeAutoCompleteControllerActions) {
    focusAction = actions.focus
    blurAction = actions.blur
}

internal fun NativeAutoCompleteController.uninstall(actions: NativeAutoCompleteControllerActions) {
    if (focusAction === actions.focus) focusAction = null
    if (blurAction === actions.blur) blurAction = null
}

/**
 * @author ltty
 */
data class NativeAutoCompleteInputScope(
    val value: String?,
    val handleInput: (String) -> Unit,
    val handleFocus: () -> Unit,
    val handleBlur: () -> Unit,
    val handleKeyDown: (Key) -> Boolean,
    val size: NativeSize,
    val status: NativeStatus,
    val disabled: Boolean,
    val inputController: NativeInputController = NativeInputController(),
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
    val nodeIndex: Int,
)

internal fun nativeAutoCompleteSelectionValue(
    currentValue: String,
    option: NativeAutoCompleteOption,
    append: Boolean,
    clearAfterSelect: Boolean,
): String? = when {
    clearAfterSelect -> null
    append -> currentValue + option.label
    else -> option.label
}

internal fun nativeAutoCompleteNextPendingIndex(
    currentIndex: Int,
    offset: Int,
    targetCount: Int,
): Int {
    if (targetCount <= 0) return -1
    if (currentIndex !in 0 until targetCount) return if (offset >= 0) 0 else targetCount - 1
    return (currentIndex + offset).floorMod(targetCount)
}

internal fun nativeAutoCompleteResolvedMenuMaxHeight(requested: Dp, themeCap: Dp): Dp {
    return requested.coerceAtLeast(0.dp).coerceAtMost(themeCap.coerceAtLeast(0.dp))
}

internal fun nativeAutoCompleteScrollbarVisible(hovered: Boolean, scrollInProgress: Boolean): Boolean {
    return hovered || scrollInProgress
}

private data class NativeAutoCompletePopupPositionProvider(
    val placement: NativeAutoCompletePlacement,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gapPx,
        marginPx = marginPx,
    )

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeAutoComplete(
    value: String?,
    onValueChange: (String?) -> Unit,
    options: List<NativeAutoCompleteEntry> = emptyList(),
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
    style: NativeAutoCompleteStyle = NativeAutoCompleteStyle(),
    interactions: NativeAutoCompleteInteractions = NativeAutoCompleteInteractions(),
    controller: NativeAutoCompleteController? = null,
) {
    val autoCompleteDefaults = NativeThemeDefaults.componentDefaults.autoComplete
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
        defaultSize = autoCompleteDefaults?.size ?: NativeSize.Medium,
    )
    val inputController = rememberNativeInputController()
    val controllerBinding = remember { NativeAutoCompleteControllerBinding() }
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
    val resolvedBordered = bordered ?: autoCompleteDefaults?.bordered ?: true
    val resolvedClearable = clearable ?: autoCompleteDefaults?.clearable ?: false
    val resolvedLoading = loading == true
    val hasInputCustomization = style.input != null || interactions.input != null
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    val inputDispatcher = remember { NativePartInteractionDispatcher(NativeAutoCompleteInputPartScope) }
    inputDispatcher.enabled = hasInputCustomization && !resolvedDisabled
    inputDispatcher.resolveInteractions = currentInteractions::resolve
    var inputHovered by remember { mutableStateOf(false) }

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
        nodes.mapIndexedNotNull { index, node ->
            (node as? NativeAutoCompleteMenuNode.Option)
                ?.item
                ?.takeUnless { it.disabled }
                ?.let { NativeAutoCompletePendingTarget("option-${it.value}", it, index) }
        }
    }
    val pendingTargetsByKey = remember(pendingTargets) { pendingTargets.associateBy { it.key } }
    val pendingTargetPositionsByKey = remember(pendingTargets) {
        pendingTargets.mapIndexed { index, target -> target.key to index }.toMap()
    }
    val shouldShowByValue = getShow?.invoke(displayValue) ?: displayValue.isNotEmpty()
    val expanded = !resolvedDisabled && canBeActivated && focused && shouldShowByValue && (showEmpty || nodes.isNotEmpty())
    val menuPositionProvider = remember(placement, density) {
        NativeAutoCompletePopupPositionProvider(
            placement = placement,
            gapPx = with(density) { 4.dp.roundToPx() },
            marginPx = with(density) { 8.dp.roundToPx() },
        )
    }
    // Naive UI AutoComplete passes size="medium" to NInternalSelectMenu even when the input size changes.
    val optionHeight = metrics.heightMedium
    val menuFontSize = tokens.menuFontSizeMedium
    val menuMaxHeightResolved = nativeAutoCompleteResolvedMenuMaxHeight(
        requested = menuMaxHeight,
        themeCap = optionHeight * tokens.menuMaxOptionCount + tokens.menuVerticalPadding * 2,
    )

    fun defaultPendingKey(): String? = pendingTargets.firstOrNull()?.key

    LaunchedEffect(expanded, nodes) {
        if (expanded) {
            pendingKey = pendingKey?.takeIf { it in pendingTargetsByKey } ?: defaultPendingKey()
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
    val controllerActions = remember(controller, controllerBinding) {
        NativeAutoCompleteControllerActions(
            focus = controllerBinding::focus,
            blur = controllerBinding::blur,
        )
    }
    SideEffect {
        controllerBinding.inputController = inputController
        controllerBinding.disabled = resolvedDisabled
        controller?.install(controllerActions)
    }
    DisposableEffect(controller, controllerActions) {
        onDispose {
            controller?.uninstall(controllerActions)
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
        if (hasInputCustomization) currentInteractions.input?.onFocusChange?.invoke(true)
    }

    fun handleBlur() {
        focused = false
        canBeActivated = false
        onBlur?.invoke()
        formFieldState.triggerBlur()
        if (hasInputCustomization) currentInteractions.input?.onFocusChange?.invoke(false)
    }

    fun selectBuiltIn(option: NativeAutoCompleteOption) {
        if (option.disabled) return
        onSelect?.invoke(option.value)
        onValueChange(nativeAutoCompleteSelectionValue(displayValue, option, append, clearAfterSelect))
        formFieldState.triggerInput()
        formFieldState.triggerChange()
        canBeActivated = false
        if (blurAfterSelect) inputController.blur()
    }

    fun movePending(offset: Int): Boolean {
        if (!expanded || pendingTargets.isEmpty()) return false
        val currentIndex = pendingKey?.let { pendingTargetPositionsByKey[it] } ?: -1
        val nextIndex = nativeAutoCompleteNextPendingIndex(currentIndex, offset, pendingTargets.size)
        pendingKey = pendingTargets[nextIndex].key
        pendingScrollSignal += 1
        return true
    }

    fun selectPending(): Boolean {
        val option = pendingKey?.let { pendingTargetsByKey[it] }?.option ?: return false
        selectBuiltIn(option)
        val optionScope = NativeAutoCompletePartScope(
            part = NativeAutoCompletePart.Option,
            key = option.value,
            nodeType = NativeAutoCompleteNodeType.Option,
        )
        dispatchNativeInteraction(
            part = currentInteractions.resolve(optionScope),
            root = currentInteractions.menu,
            partIsRoot = false,
            kind = NativeInteractionKind.Click,
            event = NativePointerEvent(
                position = androidx.compose.ui.geometry.Offset.Zero,
                button = NativePointerButton.Keyboard,
                modifiers = NativeKeyModifiers(),
            ),
        )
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

    val inputState = nativeAutoCompletePartState(
        scope = NativeAutoCompleteInputPartScope,
        disabled = resolvedDisabled,
        loading = resolvedLoading,
        hovered = inputHovered,
        pressed = inputDispatcher.pressedPart != null,
        focused = focused,
        selected = displayValue.isNotEmpty(),
        expanded = expanded,
    )
    val hasMenuCustomization = style.menu != null || style.option != null || style.group != null ||
        style.empty != null || interactions.menu != null || interactions.option != null ||
        interactions.group != null || interactions.empty != null
    val optionByValue = remember(options) {
        buildMap {
            options.forEach { entry ->
                when (entry) {
                    is NativeAutoCompleteOption -> put(entry.value, entry)
                    is NativeAutoCompleteGroupOption -> entry.children.forEach { put(it.value, it) }
                }
            }
        }
    }
    val menuDispatcher = remember { NativePartInteractionDispatcher(NativeAutoCompleteMenuPartScope) }
    menuDispatcher.enabled = hasMenuCustomization && menuAnimatingIn && !resolvedDisabled
    menuDispatcher.resolveInteractions = currentInteractions::resolve
    menuDispatcher.isPartEnabled = { scope ->
        scope.nodeType != NativeAutoCompleteNodeType.Option || optionByValue[scope.key]?.disabled != true
    }
    var menuHovered by remember { mutableStateOf(false) }
    var emptyHovered by remember { mutableStateOf(false) }
    val menuState = nativeAutoCompletePartState(
        scope = NativeAutoCompleteMenuPartScope,
        disabled = resolvedDisabled || !menuAnimatingIn,
        loading = resolvedLoading,
        hovered = menuHovered,
        pressed = menuDispatcher.pressedPart != null,
        selected = displayValue.isNotEmpty(),
        expanded = expanded,
    )
    val emptyState = nativeAutoCompletePartState(
        scope = NativeAutoCompleteEmptyPartScope,
        disabled = resolvedDisabled || !menuAnimatingIn,
        loading = resolvedLoading,
        hovered = emptyHovered,
        pressed = menuDispatcher.pressedPart == NativeAutoCompleteEmptyPartScope,
        expanded = expanded,
    )

    NativeComponentInspection(
        component = "NativeAutoComplete",
        modifier = modifier.then(style.input?.resolve(inputState) ?: Modifier),
        part = "input",
        state = inputState.state,
        properties = nativeInspectionProperties(
            "size" to nativeInspectionChoice(resolvedSize),
            "status" to nativeInspectionChoice(resolvedStatus),
            "placement" to nativeInspectionChoice(placement),
            "expanded" to nativeInspectionBoolean(expanded),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .onSizeChanged { widthPx = it.width }
            .nativeOnPointerEvent(PointerEventType.Enter) {
                inputHovered = true
                if (hasInputCustomization) currentInteractions.input?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                inputHovered = false
                if (hasInputCustomization) currentInteractions.input?.onHoverChange?.invoke(false)
            }
            .then(
                if (hasInputCustomization) {
                    Modifier
                        .onGloballyPositioned(inputDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(inputDispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            inputDispatcher.performPointerClick(NativeAutoCompleteInputPartScope) {}
                        }
                } else {
                    Modifier
                },
            ),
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
                        inputController = inputController,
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
            key(placement) {
                NativePopupLayer(
                    visible = menuAnimatingIn,
                    popupPositionProvider = menuPositionProvider,
                    exitDurationMillis = motion.durationFast,
                    onDismissRequest = { canBeActivated = false },
                ) { popupMotion ->
                    Box(
                        modifier = Modifier
                            .zIndex(zIndex)
                            .width(width)
                            .nativeOverlayScaleLayer(
                                motion = popupMotion,
                                transformOrigin = transformOrigin,
                                shadowElevation = 8.dp,
                                shape = menuShape,
                            ),
                    ) {
                        NativeComponentInspection(
                            component = "NativeAutoComplete",
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(style.menu?.resolve(menuState) ?: Modifier),
                            part = "menu",
                            state = menuState.state,
                            properties = nativeInspectionProperties(
                                "placement" to nativeInspectionChoice(placement),
                                "expanded" to nativeInspectionBoolean(expanded),
                                "pending" to nativeInspectionBoolean(pendingKey != null),
                            ),
                        ) { inspectedMenuModifier ->
                        Column(
                            modifier = inspectedMenuModifier
                                .background(tokens.menuBackground, menuShape)
                                .border(1.dp, tokens.menuBorder, menuShape)
                                .nativeOnPointerEvent(PointerEventType.Enter) {
                                    menuHovered = true
                                    if (hasMenuCustomization) currentInteractions.menu?.onHoverChange?.invoke(true)
                                }
                                .nativeOnPointerEvent(PointerEventType.Exit) {
                                    menuHovered = false
                                    if (hasMenuCustomization) currentInteractions.menu?.onHoverChange?.invoke(false)
                                }
                                .then(
                                    if (hasMenuCustomization) {
                                        Modifier
                                            .onGloballyPositioned(menuDispatcher.tracker::updateRootCoordinates)
                                            .nativePartInteractionRoot(
                                                menuDispatcher,
                                                customizationScope,
                                                touchSlop,
                                            )
                                            .nativeOnPointerEvent(PointerEventType.Release) {
                                                menuDispatcher.performPointerClick(NativeAutoCompleteMenuPartScope) {}
                                            }
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            if (nodes.isEmpty()) {
                                Box(
                                    modifier = nativeTrackedPartModifier(
                                        modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = tokens.menuOptionHorizontalPadding,
                                            vertical = tokens.loadingPaddingVertical,
                                        )
                                        .then(style.empty?.resolve(emptyState) ?: Modifier)
                                        .nativePartInspection(
                                            component = "NativeAutoComplete",
                                            part = "empty",
                                            state = emptyState.state,
                                        ),
                                        dispatcher = menuDispatcher,
                                        part = NativeAutoCompleteEmptyPartScope,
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
                                            iconColor = tokens.emptyText,
                                            textColor = tokens.emptyText,
                                        )
                                    }
                                }
                            } else {
                                NativeAutoCompleteMenu(
                                    nodes = nodes,
                                    pendingKey = pendingKey,
                                    pendingTargetIndex = pendingKey?.let { pendingTargetsByKey[it] }?.nodeIndex,
                                    pendingScrollSignal = pendingScrollSignal,
                                    itemHeight = optionHeight,
                                    itemFontSize = menuFontSize,
                                    maxHeight = menuMaxHeightResolved,
                                    renderLabel = renderLabel,
                                    renderOption = renderOption,
                                    onPendingChange = { pendingKey = it },
                                    expanded = expanded,
                                    disabled = resolvedDisabled,
                                    loading = resolvedLoading,
                                    style = style,
                                    dispatcher = menuDispatcher,
                                    hasCustomization = hasMenuCustomization,
                                    onOptionSelect = { selectBuiltIn(it) },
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

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeAutoCompleteMenu(
    nodes: List<NativeAutoCompleteMenuNode>,
    pendingKey: String?,
    pendingTargetIndex: Int?,
    pendingScrollSignal: Long,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    maxHeight: Dp,
    renderLabel: (@Composable (NativeAutoCompleteOption, Boolean) -> Unit)?,
    renderOption: (@Composable (NativeAutoCompleteOption, Boolean, () -> Unit) -> Unit)?,
    onPendingChange: (String) -> Unit,
    expanded: Boolean,
    disabled: Boolean,
    loading: Boolean,
    style: NativeAutoCompleteStyle,
    dispatcher: NativePartInteractionDispatcher<NativeAutoCompletePartScope>,
    hasCustomization: Boolean,
    onOptionSelect: (NativeAutoCompleteOption) -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.select
    val listState = rememberLazyListState()
    val menuHeight = (itemHeight * nodes.size.toFloat() + tokens.menuVerticalPadding * 2).coerceAtMost(maxHeight)
    LaunchedEffect(pendingTargetIndex, pendingScrollSignal) {
        val targetIndex = pendingTargetIndex ?: return@LaunchedEffect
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
    var listHovered by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(menuHeight)
            .nativeOnPointerEvent(PointerEventType.Enter) { listHovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { listHovered = false },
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
                        val scope = remember(node.key) {
                            NativeAutoCompletePartScope(
                                part = NativeAutoCompletePart.Group,
                                key = node.key,
                                nodeType = NativeAutoCompleteNodeType.Group,
                            )
                        }
                        var hovered by remember(node.key) { mutableStateOf(false) }
                        val state = nativeAutoCompletePartState(
                            scope = scope,
                            disabled = disabled,
                            loading = loading,
                            hovered = hovered,
                            pressed = dispatcher.pressedPart == scope,
                            expanded = expanded,
                        )
                        NativeInternalSelectGroupHeader(
                            label = node.label,
                            itemHeight = itemHeight,
                            modifier = nativeTrackedPartModifier(
                                modifier = (style.group?.resolve(state) ?: Modifier).nativePartInspection(
                                    component = "NativeAutoComplete",
                                    part = "group",
                                    stableKey = node.key,
                                    state = state.state,
                                ),
                                dispatcher = dispatcher,
                                part = scope,
                                enabled = hasCustomization,
                                hovered = hovered,
                                onHoverChange = { hovered = it },
                            ),
                            fontSize = 12.sp,
                        )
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
                            expanded = expanded,
                            disabledByParent = disabled,
                            loading = loading,
                            style = style,
                            dispatcher = dispatcher,
                            hasCustomization = hasCustomization,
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
            visible = nativeAutoCompleteScrollbarVisible(listHovered, listState.isScrollInProgress),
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
    expanded: Boolean,
    disabledByParent: Boolean,
    loading: Boolean,
    style: NativeAutoCompleteStyle,
    dispatcher: NativePartInteractionDispatcher<NativeAutoCompletePartScope>,
    hasCustomization: Boolean,
    onSelect: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val disabled = disabledByParent || option.disabled
    val scope = remember(option.value) {
        NativeAutoCompletePartScope(
            part = NativeAutoCompletePart.Option,
            key = option.value,
            nodeType = NativeAutoCompleteNodeType.Option,
        )
    }
    var hovered by remember(option.value) { mutableStateOf(false) }
    val state = nativeAutoCompletePartState(
        scope = scope,
        disabled = disabled,
        loading = loading,
        hovered = hovered,
        pressed = dispatcher.pressedPart == scope,
        expanded = expanded,
        pending = pending,
    )
    val textColor = when {
        disabled -> tokens.optionDisabledText
        else -> palette.text
    }
    val performSelect = {
        val builtIn = { onSelect() }
        if (hasCustomization) {
            dispatcher.performClick(scope, builtIn)
        } else {
            builtIn()
        }
    }
    NativeInternalSelectOptionRow(
        disabled = disabled,
        pending = pending,
        itemHeight = itemHeight,
        modifier = nativeTrackedPartModifier(
            modifier = (style.option?.resolve(state) ?: Modifier).nativePartInspection(
                component = "NativeAutoComplete",
                part = "option",
                stableKey = option.value,
                state = state.state,
                properties = nativeInspectionProperties(
                    "pending" to nativeInspectionBoolean(pending),
                ),
            ),
            dispatcher = dispatcher,
            part = scope,
            enabled = hasCustomization,
            hovered = hovered,
            onHoverChange = { hovered = it },
        ),
        disabledAlpha = 1f,
        onPending = onPending,
        onClick = performSelect,
    ) {
        when {
            renderOption != null -> Box(modifier = Modifier.weight(1f)) {
                renderOption(option, false, performSelect)
            }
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

private fun Int.floorMod(divisor: Int): Int {
    if (divisor <= 0) return 0
    val result = this % divisor
    return if (result < 0) result + divisor else result
}

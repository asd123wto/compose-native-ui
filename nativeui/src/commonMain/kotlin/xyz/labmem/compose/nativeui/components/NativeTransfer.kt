package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativeui.theme.NativeTransferTokens

/**
 * Transfer 的单个选项，`value` 需要在同一个 Transfer 内保持唯一。
 *
 * @author ltty
 */
@Immutable
data class NativeTransferOption(
    val label: String,
    val value: Any,
    val disabled: Boolean = false,
)

/**
 * 标识 render 回调当前来自左侧源列表还是右侧目标列表。
 *
 * @author ltty
 */
enum class NativeTransferListSide {
    Source,
    Target,
}

/** Stable public anatomy exposed by [NativeTransfer]. */
enum class NativeTransferPart {
    Root,
    SourcePanel,
    TargetPanel,
    Header,
    Filter,
    List,
    Item,
    Checkbox,
    Label,
    Close,
    Empty,
}

/** Stable identity for fixed panel parts and repeated Transfer option parts. */
@Stable
data class NativeTransferPartScope(
    val part: NativeTransferPart,
    val side: NativeTransferListSide? = null,
    val optionValue: Any? = null,
)

/** Common part state plus Transfer-specific side, option identity, and checked state. */
@Stable
data class NativeTransferPartState(
    val scope: NativeTransferPartScope,
    val state: NativePartState,
    val checked: Boolean = false,
) {
    val part: NativeTransferPart get() = scope.part
    val side: NativeTransferListSide? get() = scope.side
    val optionValue: Any? get() = scope.optionValue
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
}

/** Resolves a Transfer part modifier from stable identity and state. */
@Stable
fun interface NativeTransferPartStyle {
    @Composable
    fun resolve(state: NativeTransferPartState): Modifier
}

/** Resolves handlers for a fixed-side or repeated Transfer part. */
@Stable
fun interface NativeTransferPartInteractions {
    fun resolve(scope: NativeTransferPartScope): NativeInteractions?
}

/** Per-instance visual overrides for Transfer's public anatomy. */
@Immutable
data class NativeTransferStyle(
    val root: NativeTransferPartStyle? = null,
    val sourcePanel: NativeTransferPartStyle? = null,
    val targetPanel: NativeTransferPartStyle? = null,
    val header: NativeTransferPartStyle? = null,
    val filter: NativeTransferPartStyle? = null,
    val list: NativeTransferPartStyle? = null,
    val item: NativeTransferPartStyle? = null,
    val checkbox: NativeTransferPartStyle? = null,
    val label: NativeTransferPartStyle? = null,
    val close: NativeTransferPartStyle? = null,
    val empty: NativeTransferPartStyle? = null,
)

/** Semantic handlers for Transfer's fixed and repeated public parts. */
@Immutable
data class NativeTransferInteractions(
    val root: NativeInteractions? = null,
    val sourcePanel: NativeTransferPartInteractions? = null,
    val targetPanel: NativeTransferPartInteractions? = null,
    val header: NativeTransferPartInteractions? = null,
    val filter: NativeTransferPartInteractions? = null,
    val list: NativeTransferPartInteractions? = null,
    val item: NativeTransferPartInteractions? = null,
    val checkbox: NativeTransferPartInteractions? = null,
    val label: NativeTransferPartInteractions? = null,
    val close: NativeTransferPartInteractions? = null,
    val empty: NativeTransferPartInteractions? = null,
)

internal fun NativeTransferStyle.resolve(part: NativeTransferPart): NativeTransferPartStyle? = when (part) {
    NativeTransferPart.Root -> root
    NativeTransferPart.SourcePanel -> sourcePanel
    NativeTransferPart.TargetPanel -> targetPanel
    NativeTransferPart.Header -> header
    NativeTransferPart.Filter -> filter
    NativeTransferPart.List -> list
    NativeTransferPart.Item -> item
    NativeTransferPart.Checkbox -> checkbox
    NativeTransferPart.Label -> label
    NativeTransferPart.Close -> close
    NativeTransferPart.Empty -> empty
}

internal fun NativeTransferInteractions.resolve(scope: NativeTransferPartScope): NativeInteractions? = when (scope.part) {
    NativeTransferPart.Root -> root
    NativeTransferPart.SourcePanel -> sourcePanel?.resolve(scope)
    NativeTransferPart.TargetPanel -> targetPanel?.resolve(scope)
    NativeTransferPart.Header -> header?.resolve(scope)
    NativeTransferPart.Filter -> filter?.resolve(scope)
    NativeTransferPart.List -> list?.resolve(scope)
    NativeTransferPart.Item -> item?.resolve(scope)
    NativeTransferPart.Checkbox -> checkbox?.resolve(scope)
    NativeTransferPart.Label -> label?.resolve(scope)
    NativeTransferPart.Close -> close?.resolve(scope)
    NativeTransferPart.Empty -> empty?.resolve(scope)
}

internal fun nativeTransferPartState(
    scope: NativeTransferPartScope,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    checked: Boolean = false,
): NativeTransferPartState = NativeTransferPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = checked,
    ),
    checked = checked,
)

internal fun dispatchNativeTransferOperation(
    enabled: Boolean,
    builtIn: (() -> Unit)? = null,
    part: NativeInteractions?,
    root: NativeInteractions?,
    partIsRoot: Boolean = false,
    kind: NativeInteractionKind,
    event: NativePointerEvent,
): Boolean {
    if (!enabled) return false
    builtIn?.invoke()
    dispatchNativeInteraction(part, root, partIsRoot, kind, event)
    return true
}

private val NativeTransferRootScope = NativeTransferPartScope(NativeTransferPart.Root)

private fun nativeTransferScope(
    part: NativeTransferPart,
    side: NativeTransferListSide,
    optionValue: Any? = null,
): NativeTransferPartScope = NativeTransferPartScope(part, side, optionValue)

private class NativeTransferCustomizationRuntime {
    val tracker = NativePartInteractionTracker(NativeTransferRootScope)
    val focusedScopes = mutableStateMapOf<NativeTransferPartScope, Unit>()
    private val mountedScopes = linkedSetOf<NativeTransferPartScope>()
    private val clickableScopes = linkedSetOf<NativeTransferPartScope>()

    fun mount(scope: NativeTransferPartScope) {
        mountedScopes += scope
    }

    fun unmount(scope: NativeTransferPartScope) {
        mountedScopes -= scope
        clickableScopes -= scope
        focusedScopes.remove(scope)
        tracker.retainParts(mountedScopes)
    }

    fun setClickable(scope: NativeTransferPartScope, clickable: Boolean) {
        if (clickable) clickableScopes += scope else clickableScopes -= scope
    }

    fun setFocused(scope: NativeTransferPartScope, focused: Boolean) {
        if (focused) focusedScopes[scope] = Unit else focusedScopes.remove(scope)
    }

    fun ownerScope(scope: NativeTransferPartScope): NativeTransferPartScope = when (scope.part) {
        NativeTransferPart.Checkbox,
        NativeTransferPart.Label,
        NativeTransferPart.Close -> scope.copy(part = NativeTransferPart.Item)
        else -> scope
    }

    fun isHandledByClickable(scope: NativeTransferPartScope): Boolean {
        return scope in clickableScopes || ownerScope(scope) in clickableScopes
    }
}

private class NativeTransferGestureState {
    var pressedScope by mutableStateOf<NativeTransferPartScope?>(null)
    var pendingPrimaryScope by mutableStateOf<NativeTransferPartScope?>(null)
    var pendingPressPosition by mutableStateOf<Offset?>(null)
    var primaryGestureActive by mutableStateOf(false)
    var longPressJob by mutableStateOf<Job?>(null)
    var longPressFired by mutableStateOf(false)
}

private class NativeTransferCustomizationContext(
    val style: NativeTransferStyle,
    val interactions: NativeTransferInteractions,
    val runtime: NativeTransferCustomizationRuntime,
    val enabled: Boolean,
    val pressedScope: NativeTransferPartScope?,
    val onActivate: (NativeTransferPartScope, () -> Unit) -> Unit,
    val onFocusChange: (NativeTransferPartScope, Boolean) -> Unit,
) {
    fun isFocused(scope: NativeTransferPartScope): Boolean = scope in runtime.focusedScopes
}

@Composable
private fun nativeTransferPartTargetModifier(
    modifier: Modifier,
    runtime: NativeTransferCustomizationRuntime,
    scope: NativeTransferPartScope,
    inspectionState: NativePartState? = null,
    enabled: Boolean,
    hovered: Boolean,
    interactions: NativeTransferInteractions,
    onHoverChange: (Boolean) -> Unit,
): Modifier {
    val inspected = if (inspectionState != null) {
        modifier.nativePartInspection(
            component = "NativeTransfer",
            part = nativeInspectionPartName(scope.part),
            stableKey = nativeInspectionCompositeKey(scope.side, scope.optionValue),
            state = inspectionState,
            properties = nativeInspectionProperties(
                "side" to scope.side?.let { nativeInspectionChoice(it) },
            ),
        )
    } else {
        modifier
    }
    if (!enabled) return inspected
    val currentHovered by rememberUpdatedState(hovered)
    val currentInteractions by rememberUpdatedState(interactions)
    DisposableEffect(runtime, scope) {
        runtime.mount(scope)
        onDispose {
            if (currentHovered) currentInteractions.resolve(scope)?.onHoverChange?.invoke(false)
            runtime.unmount(scope)
        }
    }
    return Modifier
        .onGloballyPositioned { runtime.tracker.updatePartBounds(scope, it) }
        .nativeOnPointerEvent(PointerEventType.Enter) {
            onHoverChange(true)
            currentInteractions.resolve(scope)?.onHoverChange?.invoke(true)
        }
        .nativeOnPointerEvent(PointerEventType.Exit) {
            onHoverChange(false)
            currentInteractions.resolve(scope)?.onHoverChange?.invoke(false)
        }
        .then(inspected)
}

@Composable
private fun nativeTransferCustomizedModifier(
    modifier: Modifier,
    customization: NativeTransferCustomizationContext,
    scope: NativeTransferPartScope,
    disabled: Boolean,
    hovered: Boolean,
    checked: Boolean = false,
    pressed: Boolean = customization.pressedScope == scope,
    focused: Boolean = customization.isFocused(scope),
    onHoverChange: (Boolean) -> Unit,
): Modifier {
    val state = nativeTransferPartState(
        scope = scope,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        checked = checked,
    )
    val styleModifier = customization.style.resolve(scope.part)?.resolve(state) ?: Modifier
    return nativeTransferPartTargetModifier(
        modifier = modifier.then(styleModifier),
        runtime = customization.runtime,
        scope = scope,
        inspectionState = state.state,
        enabled = customization.enabled &&
            (customization.style.resolve(scope.part) != null || customization.interactions.resolve(scope) != null),
        hovered = hovered,
        interactions = customization.interactions,
        onHoverChange = onHoverChange,
    )
}

/**
 * 自定义选项标签渲染时传入的状态。
 *
 * @author ltty
 */
data class NativeTransferRenderLabelState(
    val option: NativeTransferOption,
    val side: NativeTransferListSide,
    val checked: Boolean,
    val disabled: Boolean,
)

/**
 * 自定义列表整体渲染时传入的状态，通过 `onCheck` 提交新的目标值列表。
 *
 * @author ltty
 */
data class NativeTransferRenderListState(
    val pattern: String,
    val checkedOptions: List<NativeTransferOption>,
    val options: List<NativeTransferOption>,
    val onCheck: (List<Any>) -> Unit,
)

private data class NativeTransferSizeSpec(
    val itemHeight: Dp,
    val headerHeight: Dp,
    val fontSize: androidx.compose.ui.unit.TextUnit,
    val titleFontSize: androidx.compose.ui.unit.TextUnit,
    val extraFontSize: androidx.compose.ui.unit.TextUnit,
    val buttonSize: NativeSize,
)

private val NativeTransferStackedMaxWidth = 640.dp

private val NativeTransferEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

internal fun nativeTransferIsControlled(value: List<Any>?, controlled: Boolean): Boolean {
    return controlled || value != null
}

internal fun nativeTransferNormalizeValue(value: List<Any>): List<Any> = value.distinct()

internal fun nativeTransferShowsItemClose(
    side: NativeTransferListSide,
    disabled: Boolean,
    hovered: Boolean,
    supportsMouseHover: Boolean,
): Boolean {
    return side == NativeTransferListSide.Target && !disabled && (hovered || !supportsMouseHover)
}

private fun nativeTransferSizeSpec(size: NativeSize): NativeTransferSizeSpec {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> NativeTransferSizeSpec(
            itemHeight = 34.dp,
            headerHeight = 44.dp,
            fontSize = 14.sp,
            titleFontSize = 14.sp,
            extraFontSize = 12.sp,
            buttonSize = NativeSize.Tiny,
        )

        NativeSize.Medium -> NativeTransferSizeSpec(
            itemHeight = 34.dp,
            headerHeight = 44.dp,
            fontSize = 14.sp,
            titleFontSize = 16.sp,
            extraFontSize = 12.sp,
            buttonSize = NativeSize.Tiny,
        )

        NativeSize.Large -> NativeTransferSizeSpec(
            itemHeight = 40.dp,
            headerHeight = 50.dp,
            fontSize = 15.sp,
            titleFontSize = 16.sp,
            extraFontSize = 14.sp,
            buttonSize = NativeSize.Small,
        )
    }
}

/**
 * 穿梭框组件。`value` 表示右侧目标列表的值，左侧源列表根据 `showSelected`
 * 决定是否继续展示已选项；过滤、全选和清除行为按 Naive UI Transfer 语义处理。
 */
@Composable
fun NativeTransfer(
    value: List<Any>? = null,
    onUpdateValue: ((List<Any>) -> Unit)? = null,
    onChange: ((List<Any>) -> Unit)? = null,
    defaultValue: List<Any>? = null,
    controlled: Boolean = false,
    options: List<NativeTransferOption> = emptyList(),
    modifier: Modifier = Modifier,
    disabled: Boolean? = null,
    size: NativeSize? = null,
    virtualScroll: Boolean = false,
    sourceTitleText: String? = null,
    sourceTitle: (@Composable () -> Unit)? = null,
    targetTitleText: String? = null,
    targetTitle: (@Composable () -> Unit)? = null,
    selectAllText: String? = null,
    clearText: String? = null,
    filterable: Boolean? = null,
    sourceFilterable: Boolean = false,
    targetFilterable: Boolean = false,
    showSelected: Boolean = true,
    responsive: NativeResponsiveMode = NativeResponsiveMode.Auto,
    sourceFilterPlaceholder: String? = null,
    targetFilterPlaceholder: String? = null,
    filter: (pattern: String, option: NativeTransferOption, side: NativeTransferListSide) -> Boolean = ::nativeTransferDefaultFilter,
    renderSourceLabel: (@Composable (NativeTransferRenderLabelState) -> Unit)? = null,
    renderTargetLabel: (@Composable (NativeTransferRenderLabelState) -> Unit)? = null,
    renderSourceList: (@Composable (NativeTransferRenderListState) -> Unit)? = null,
    renderTargetList: (@Composable (NativeTransferRenderListState) -> Unit)? = null,
    style: NativeTransferStyle = NativeTransferStyle(),
    interactions: NativeTransferInteractions = NativeTransferInteractions(),
) {
    val transferDefaults = NativeThemeDefaults.componentDefaults.transfer
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = transferDefaults?.size ?: NativeSize.Medium,
    )
    val resolvedSize = formFieldState.size
    val resolvedDisabled = formFieldState.disabled
    val spec = nativeTransferSizeSpec(resolvedSize)
    val tokens = NativeThemeDefaults.semantic.transfer
    val locale = NativeThemeDefaults.locale
    val hasCustomization = style != NativeTransferStyle() || interactions != NativeTransferInteractions()
    val customizationRuntime = remember { NativeTransferCustomizationRuntime() }
    val gestureState = remember { NativeTransferGestureState() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    var rootHovered by remember { mutableStateOf(false) }

    var uncontrolledValue by remember { mutableStateOf(nativeTransferNormalizeValue(defaultValue.orEmpty())) }
    val controlledMode = nativeTransferIsControlled(value, controlled)
    val mergedValue = if (controlledMode) value.orEmpty() else uncontrolledValue
    val optionMap = remember(options) { options.associateBy { it.value } }
    val targetOptions = remember(mergedValue, optionMap) {
        mergedValue.mapNotNull { optionMap[it] }
    }
    val targetValueSet = remember(mergedValue) { mergedValue.toSet() }
    var sourcePattern by remember { mutableStateOf("") }
    var targetPattern by remember { mutableStateOf("") }
    val mergedSourceFilterable = sourceFilterable || filterable == true
    val filteredSourceOptions = remember(
        options,
        targetValueSet,
        showSelected,
        mergedSourceFilterable,
        sourcePattern,
        filter,
    ) {
        options.filter { option ->
            val selectedAllowed = showSelected || option.value !in targetValueSet
            val filterAllowed = !mergedSourceFilterable || filter(sourcePattern, option, NativeTransferListSide.Source)
            selectedAllowed && filterAllowed
        }
    }
    val filteredTargetOptions = remember(targetOptions, targetFilterable, targetPattern, filter) {
        if (!targetFilterable) {
            targetOptions
        } else {
            targetOptions.filter { filter(targetPattern, it, NativeTransferListSide.Target) }
        }
    }
    val allChecked = filteredSourceOptions.isNotEmpty() &&
        filteredSourceOptions.all { it.disabled || it.value in targetValueSet }
    val canNotSelectAnything = filteredSourceOptions.all { it.disabled }
    val canBeCleared = filteredTargetOptions.any { !it.disabled }

    fun commit(next: List<Any>) {
        val normalized = nativeTransferNormalizeValue(next)
        uncontrolledValue = normalized
        if (normalized == mergedValue) return
        onUpdateValue?.invoke(normalized)
        onChange?.invoke(normalized)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun checkAllSource() {
        val next = LinkedHashSet<Any>()
        next.addAll(mergedValue)
        filteredSourceOptions.forEach { option ->
            if (!option.disabled) next.add(option.value)
        }
        commit(next.toList())
    }

    fun uncheckAllSource() {
        val next = LinkedHashSet<Any>()
        next.addAll(mergedValue)
        filteredSourceOptions.forEach { option ->
            if (!option.disabled) next.remove(option.value)
        }
        commit(next.toList())
    }

    fun clearTarget() {
        val next = LinkedHashSet<Any>()
        next.addAll(mergedValue)
        filteredTargetOptions.forEach { option ->
            if (!option.disabled) next.remove(option.value)
        }
        commit(next.toList())
    }

    fun checkItem(option: NativeTransferOption, checked: Boolean) {
        if (resolvedDisabled || option.disabled) return
        if (checked) {
            if (option.value !in mergedValue) commit(mergedValue + option.value)
        } else {
            commit(mergedValue.filterNot { it == option.value })
        }
    }

    fun checkList(next: List<Any>) {
        if (resolvedDisabled) return
        commit(next)
    }

    fun scopeDisabled(scope: NativeTransferPartScope): Boolean {
        if (resolvedDisabled) return true
        return scope.optionValue?.let { optionMap[it]?.disabled } == true
    }

    fun dispatchPartInteraction(
        snapshot: NativePartPointerSnapshot<NativeTransferPartScope>,
        kind: NativeInteractionKind,
        builtIn: (() -> Unit)? = null,
    ): NativePointerEvent {
        val event = snapshot.toEvent()
        dispatchNativeTransferOperation(
            enabled = !scopeDisabled(snapshot.part),
            builtIn = builtIn,
            part = currentInteractions.resolve(snapshot.part),
            root = currentInteractions.root,
            partIsRoot = snapshot.part == NativeTransferRootScope,
            kind = kind,
            event = event,
        )
        return event
    }

    fun cancelPendingGesture(resetLongPress: Boolean) {
        gestureState.longPressJob?.cancel()
        gestureState.longPressJob = null
        customizationRuntime.tracker.cancelPending()
        gestureState.pressedScope = null
        gestureState.pendingPrimaryScope = null
        gestureState.pendingPressPosition = null
        gestureState.primaryGestureActive = false
        if (resetLongPress) gestureState.longPressFired = false
    }

    fun performPrimaryClick(
        ownerScope: NativeTransferPartScope,
        builtIn: () -> Unit,
    ) {
        if (!hasCustomization) {
            builtIn()
            return
        }
        val captured = customizationRuntime.tracker.takePrimaryOrKeyboard()
        val snapshot = if (
            captured.button == NativePointerButton.Keyboard &&
            captured.part == NativeTransferRootScope
        ) {
            captured.copy(part = ownerScope)
        } else {
            captured
        }
        gestureState.pendingPrimaryScope = null
        gestureState.pendingPressPosition = null
        gestureState.primaryGestureActive = false
        gestureState.pressedScope = null
        if (gestureState.longPressFired) {
            gestureState.longPressFired = false
            return
        }
        dispatchPartInteraction(snapshot, NativeInteractionKind.Click, builtIn)
        if (!scopeDisabled(snapshot.part) && customizationRuntime.tracker.isDoubleClick(snapshot)) {
            dispatchPartInteraction(snapshot, NativeInteractionKind.DoubleClick)
        }
    }

    fun updateFocusedScope(scope: NativeTransferPartScope, focused: Boolean) {
        if (!hasCustomization) return
        val rootWasFocused = customizationRuntime.focusedScopes.isNotEmpty()
        val changed = (scope in customizationRuntime.focusedScopes) != focused
        if (!changed) return
        customizationRuntime.setFocused(scope, focused)
        currentInteractions.resolve(scope)?.onFocusChange?.invoke(focused)
        val rootIsFocused = customizationRuntime.focusedScopes.isNotEmpty()
        if (rootWasFocused != rootIsFocused) {
            currentInteractions.root?.onFocusChange?.invoke(rootIsFocused)
        }
    }

    LaunchedEffect(hasCustomization, resolvedDisabled, options, interactions) {
        cancelPendingGesture(resetLongPress = true)
        if (!hasCustomization) {
            rootHovered = false
            customizationRuntime.focusedScopes.clear()
        }
    }

    DisposableEffect(Unit) {
        onDispose { cancelPendingGesture(resetLongPress = true) }
    }

    val rootGestureModifier = if (hasCustomization) {
        Modifier
            .onGloballyPositioned(customizationRuntime.tracker::updateRootCoordinates)
            .nativeOnPointerEvent(PointerEventType.Press, pass = PointerEventPass.Initial) { pointerEvent ->
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || change.isConsumed) {
                    cancelPendingGesture(resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                cancelPendingGesture(resetLongPress = true)
                val snapshot = customizationRuntime.tracker.snapshot(pointerEvent)
                if (scopeDisabled(snapshot.part)) return@nativeOnPointerEvent
                when (snapshot.button) {
                    NativePointerButton.Secondary -> {
                        customizationRuntime.tracker.rememberContext(snapshot)
                        gestureState.pressedScope = snapshot.part
                        gestureState.pendingPressPosition = snapshot.position
                    }
                    NativePointerButton.Primary,
                    NativePointerButton.Touch -> {
                        customizationRuntime.tracker.rememberPrimary(snapshot)
                        gestureState.pressedScope = snapshot.part
                        gestureState.pendingPrimaryScope = snapshot.part
                        gestureState.pendingPressPosition = snapshot.position
                        gestureState.primaryGestureActive = true
                        if (
                            currentInteractions.resolve(snapshot.part)?.onLongPress != null ||
                            currentInteractions.root?.onLongPress != null
                        ) {
                            gestureState.longPressJob = customizationScope.launch {
                                delay(500L)
                                if (
                                    gestureState.primaryGestureActive &&
                                    customizationRuntime.tracker.isPartTracked(snapshot.part) &&
                                    !scopeDisabled(snapshot.part)
                                ) {
                                    gestureState.longPressFired = true
                                    dispatchPartInteraction(snapshot, NativeInteractionKind.LongPress)
                                }
                            }
                        }
                    }
                    else -> cancelPendingGesture(resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Move, pass = PointerEventPass.Final) { pointerEvent ->
                val origin = gestureState.pendingPressPosition ?: return@nativeOnPointerEvent
                val change = pointerEvent.changes.firstOrNull()
                val currentScope = gestureState.pendingPrimaryScope ?: gestureState.pressedScope
                if (
                    currentScope?.let(::scopeDisabled) == true ||
                    shouldCancelNativePointerGesture(
                        pressPosition = origin,
                        currentPosition = change?.position,
                        consumed = change?.isConsumed ?: true,
                        touchSlop = touchSlop,
                    )
                ) {
                    cancelPendingGesture(resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) { pointerEvent ->
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || change.isConsumed) {
                    cancelPendingGesture(resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                gestureState.longPressJob?.cancel()
                gestureState.longPressJob = null
                val contextSnapshot = customizationRuntime.tracker.takeContext()
                if (contextSnapshot != null) {
                    val event = dispatchPartInteraction(contextSnapshot, NativeInteractionKind.ContextClick)
                    val suppressDefault = event.isConsumed ||
                        currentInteractions.resolve(contextSnapshot.part).suppressesDefaultContextMenu() ||
                        currentInteractions.root.suppressesDefaultContextMenu()
                    if (suppressDefault) pointerEvent.changes.forEach { it.consume() }
                    customizationRuntime.tracker.cancelPrimary()
                    gestureState.pendingPrimaryScope = null
                    gestureState.longPressFired = false
                } else {
                    val primaryScope = gestureState.pendingPrimaryScope
                    if (primaryScope != null && !customizationRuntime.isHandledByClickable(primaryScope)) {
                        val snapshot = customizationRuntime.tracker.takePrimary()
                        if (snapshot != null && !gestureState.longPressFired) {
                            dispatchPartInteraction(snapshot, NativeInteractionKind.Click)
                            if (!scopeDisabled(snapshot.part) && customizationRuntime.tracker.isDoubleClick(snapshot)) {
                                dispatchPartInteraction(snapshot, NativeInteractionKind.DoubleClick)
                            }
                        }
                        gestureState.pendingPrimaryScope = null
                        gestureState.longPressFired = false
                    }
                }
                gestureState.pressedScope = null
                gestureState.pendingPressPosition = null
                gestureState.primaryGestureActive = false
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                cancelPendingGesture(resetLongPress = true)
            }
    } else {
        Modifier
    }

    val rootState = nativeTransferPartState(
        scope = NativeTransferRootScope,
        disabled = resolvedDisabled,
        hovered = rootHovered,
        pressed = gestureState.pressedScope != null,
        focused = customizationRuntime.focusedScopes.isNotEmpty(),
        checked = mergedValue.isNotEmpty(),
    )
    val rootStyleModifier = style.root?.resolve(rootState) ?: Modifier
    val rootTargetModifier = nativeTransferPartTargetModifier(
        modifier = Modifier,
        runtime = customizationRuntime,
        scope = NativeTransferRootScope,
        enabled = hasCustomization && (style.root != null || interactions.root != null),
        hovered = rootHovered,
        interactions = interactions,
        onHoverChange = { rootHovered = it },
    )
    val customization = NativeTransferCustomizationContext(
        style = style,
        interactions = interactions,
        runtime = customizationRuntime,
        enabled = hasCustomization,
        pressedScope = gestureState.pressedScope,
        onActivate = ::performPrimaryClick,
        onFocusChange = ::updateFocusedScope,
    )

    NativeComponentInspection(
        component = "NativeTransfer",
        modifier = modifier,
        state = rootState.state,
        properties = nativeInspectionProperties(
            "size" to nativeInspectionChoice(resolvedSize),
            "optionCount" to nativeInspectionNumber(options.size),
            "targetCount" to nativeInspectionNumber(mergedValue.size),
            "virtualScroll" to nativeInspectionBoolean(virtualScroll),
            "responsive" to nativeInspectionChoice(responsive),
        ),
    ) { inspectedModifier ->
    BoxWithConstraints(
        modifier = inspectedModifier
            .fillMaxWidth()
            .then(rootGestureModifier)
            .then(rootTargetModifier)
            .then(rootStyleModifier),
    ) {
        val stacked = nativeTransferResolveStacked(responsive = responsive, width = maxWidth)
        if (stacked) {
            Column(modifier = Modifier.fillMaxWidth()) {
                NativeTransferPanel(
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    stacked = true,
                    side = NativeTransferListSide.Source,
                    titleText = sourceTitleText,
                    title = sourceTitle,
                    options = filteredSourceOptions,
                    allOptionsCount = options.size,
                    targetOptions = targetOptions,
                    checkedOptionsForRender = filteredTargetOptions,
                    targetValueSet = targetValueSet,
                    showSelected = showSelected,
                    disabled = resolvedDisabled,
                    filterable = mergedSourceFilterable,
                    filterValue = sourcePattern,
                    filterPlaceholder = sourceFilterPlaceholder,
                    onFilterChange = { sourcePattern = it },
                    allChecked = allChecked,
                    canNotSelectAnything = canNotSelectAnything,
                    canBeCleared = canBeCleared,
                    selectAllText = selectAllText ?: locale.transferSelectAllText,
                    unselectAllText = clearText ?: locale.transferUnselectAllText,
                    clearAllText = locale.transferClearAllText,
                    spec = spec,
                    tokens = tokens,
                    customization = customization,
                    virtualScroll = virtualScroll,
                    renderLabel = renderSourceLabel,
                    renderList = renderSourceList,
                    onCheckAll = ::checkAllSource,
                    onUncheckAll = ::uncheckAllSource,
                    onClearAll = ::clearTarget,
                    onItemChecked = ::checkItem,
                    onCheckList = ::checkList,
                )
                NativeTransferPanel(
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    stacked = true,
                    side = NativeTransferListSide.Target,
                    titleText = targetTitleText,
                    title = targetTitle,
                    options = filteredTargetOptions,
                    allOptionsCount = options.size,
                    targetOptions = targetOptions,
                    checkedOptionsForRender = filteredTargetOptions,
                    targetValueSet = targetValueSet,
                    showSelected = showSelected,
                    disabled = resolvedDisabled,
                    filterable = targetFilterable,
                    filterValue = targetPattern,
                    filterPlaceholder = targetFilterPlaceholder,
                    onFilterChange = { targetPattern = it },
                    allChecked = allChecked,
                    canNotSelectAnything = canNotSelectAnything,
                    canBeCleared = canBeCleared,
                    selectAllText = selectAllText ?: locale.transferSelectAllText,
                    unselectAllText = clearText ?: locale.transferUnselectAllText,
                    clearAllText = locale.transferClearAllText,
                    spec = spec,
                    tokens = tokens,
                    customization = customization,
                    virtualScroll = virtualScroll,
                    renderLabel = renderTargetLabel,
                    renderList = renderTargetList,
                    onCheckAll = ::checkAllSource,
                    onUncheckAll = ::uncheckAllSource,
                    onClearAll = ::clearTarget,
                    onItemChecked = ::checkItem,
                    onCheckList = ::checkList,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
            ) {
                NativeTransferPanel(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    stacked = false,
                    side = NativeTransferListSide.Source,
                    titleText = sourceTitleText,
                    title = sourceTitle,
                    options = filteredSourceOptions,
                    allOptionsCount = options.size,
                    targetOptions = targetOptions,
                    checkedOptionsForRender = filteredTargetOptions,
                    targetValueSet = targetValueSet,
                    showSelected = showSelected,
                    disabled = resolvedDisabled,
                    filterable = mergedSourceFilterable,
                    filterValue = sourcePattern,
                    filterPlaceholder = sourceFilterPlaceholder,
                    onFilterChange = { sourcePattern = it },
                    allChecked = allChecked,
                    canNotSelectAnything = canNotSelectAnything,
                    canBeCleared = canBeCleared,
                    selectAllText = selectAllText ?: locale.transferSelectAllText,
                    unselectAllText = clearText ?: locale.transferUnselectAllText,
                    clearAllText = locale.transferClearAllText,
                    spec = spec,
                    tokens = tokens,
                    customization = customization,
                    virtualScroll = virtualScroll,
                    renderLabel = renderSourceLabel,
                    renderList = renderSourceList,
                    onCheckAll = ::checkAllSource,
                    onUncheckAll = ::uncheckAllSource,
                    onClearAll = ::clearTarget,
                    onItemChecked = ::checkItem,
                    onCheckList = ::checkList,
                )
                NativeTransferPanel(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    stacked = false,
                    side = NativeTransferListSide.Target,
                    titleText = targetTitleText,
                    title = targetTitle,
                    options = filteredTargetOptions,
                    allOptionsCount = options.size,
                    targetOptions = targetOptions,
                    checkedOptionsForRender = filteredTargetOptions,
                    targetValueSet = targetValueSet,
                    showSelected = showSelected,
                    disabled = resolvedDisabled,
                    filterable = targetFilterable,
                    filterValue = targetPattern,
                    filterPlaceholder = targetFilterPlaceholder,
                    onFilterChange = { targetPattern = it },
                    allChecked = allChecked,
                    canNotSelectAnything = canNotSelectAnything,
                    canBeCleared = canBeCleared,
                    selectAllText = selectAllText ?: locale.transferSelectAllText,
                    unselectAllText = clearText ?: locale.transferUnselectAllText,
                    clearAllText = locale.transferClearAllText,
                    spec = spec,
                    tokens = tokens,
                    customization = customization,
                    virtualScroll = virtualScroll,
                    renderLabel = renderTargetLabel,
                    renderList = renderTargetList,
                    onCheckAll = ::checkAllSource,
                    onUncheckAll = ::uncheckAllSource,
                    onClearAll = ::clearTarget,
                    onItemChecked = ::checkItem,
                    onCheckList = ::checkList,
                )
            }
        }
    }
    }
}

internal fun nativeTransferResolveStacked(responsive: NativeResponsiveMode, width: Dp): Boolean {
    return responsive == NativeResponsiveMode.Auto && width < NativeTransferStackedMaxWidth
}

private fun nativeTransferDefaultFilter(
    pattern: String,
    option: NativeTransferOption,
    side: NativeTransferListSide,
): Boolean {
    if (pattern.isEmpty()) return true
    return option.label.contains(pattern, ignoreCase = true)
}

@Composable
private fun NativeTransferPanel(
    modifier: Modifier,
    stacked: Boolean,
    side: NativeTransferListSide,
    titleText: String?,
    title: (@Composable () -> Unit)?,
    options: List<NativeTransferOption>,
    allOptionsCount: Int,
    targetOptions: List<NativeTransferOption>,
    checkedOptionsForRender: List<NativeTransferOption>,
    targetValueSet: Set<Any>,
    showSelected: Boolean,
    disabled: Boolean,
    filterable: Boolean,
    filterValue: String,
    filterPlaceholder: String?,
    onFilterChange: (String) -> Unit,
    allChecked: Boolean,
    canNotSelectAnything: Boolean,
    canBeCleared: Boolean,
    selectAllText: String,
    unselectAllText: String,
    clearAllText: String,
    spec: NativeTransferSizeSpec,
    tokens: NativeTransferTokens,
    customization: NativeTransferCustomizationContext,
    virtualScroll: Boolean,
    renderLabel: (@Composable (NativeTransferRenderLabelState) -> Unit)?,
    renderList: (@Composable (NativeTransferRenderListState) -> Unit)?,
    onCheckAll: () -> Unit,
    onUncheckAll: () -> Unit,
    onClearAll: () -> Unit,
    onItemChecked: (NativeTransferOption, Boolean) -> Unit,
    onCheckList: (List<Any>) -> Unit,
) {
    val metrics = NativeThemeDefaults.metrics
    val radius = metrics.radiusSmall
    val panelScope = remember(side) {
        nativeTransferScope(
            part = if (side == NativeTransferListSide.Source) {
                NativeTransferPart.SourcePanel
            } else {
                NativeTransferPart.TargetPanel
            },
            side = side,
        )
    }
    val listScope = remember(side) { nativeTransferScope(NativeTransferPart.List, side) }
    var panelHovered by remember { mutableStateOf(false) }
    var listHovered by remember { mutableStateOf(false) }
    val shape = when {
        stacked && side == NativeTransferListSide.Source -> RoundedCornerShape(
            topStart = radius,
            topEnd = radius,
            bottomStart = 0.dp,
            bottomEnd = 0.dp,
        )

        stacked -> RoundedCornerShape(
            topStart = 0.dp,
            topEnd = 0.dp,
            bottomStart = radius,
            bottomEnd = radius,
        )

        side == NativeTransferListSide.Source -> RoundedCornerShape(
            topStart = radius,
            bottomStart = radius,
            topEnd = 0.dp,
            bottomEnd = 0.dp,
        )

        else -> RoundedCornerShape(
            topStart = 0.dp,
            bottomStart = 0.dp,
            topEnd = radius,
            bottomEnd = radius,
        )
    }

    Column(
        modifier = nativeTransferCustomizedModifier(
            modifier = modifier
                .clip(shape)
                .background(tokens.listBackground)
                .nativeTransferPanelBorder(side, stacked, tokens, radius),
            customization = customization,
            scope = panelScope,
            disabled = disabled,
            hovered = panelHovered,
            checked = targetValueSet.isNotEmpty(),
            onHoverChange = { panelHovered = it },
        ),
    ) {
        NativeTransferHeader(
            side = side,
            titleText = titleText,
            title = title,
            allOptionsCount = allOptionsCount,
            selectedCount = targetOptions.size,
            disabled = disabled,
            allChecked = allChecked,
            canNotSelectAnything = canNotSelectAnything,
            canBeCleared = canBeCleared,
            selectAllText = selectAllText,
            unselectAllText = unselectAllText,
            clearAllText = clearAllText,
            spec = spec,
            tokens = tokens,
            customization = customization,
            onCheckAll = onCheckAll,
            onUncheckAll = onUncheckAll,
            onClearAll = onClearAll,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            if (filterable) {
                NativeTransferFilter(
                    side = side,
                    value = filterValue,
                    placeholder = filterPlaceholder,
                    disabled = disabled,
                    customization = customization,
                    onValueChange = onFilterChange,
                )
            }
            Box(
                modifier = nativeTransferCustomizedModifier(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    customization = customization,
                    scope = listScope,
                    disabled = disabled,
                    hovered = listHovered,
                    checked = targetValueSet.isNotEmpty(),
                    onHoverChange = { listHovered = it },
                ),
            ) {
                if (renderList != null) {
                    val state = NativeTransferRenderListState(
                        pattern = filterValue,
                        checkedOptions = checkedOptionsForRender,
                        options = options,
                        onCheck = onCheckList,
                    )
                    NativeScrollbar(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            renderList(state)
                        }
                    }
                } else {
                    NativeTransferList(
                        side = side,
                        options = options,
                        targetValueSet = targetValueSet,
                        showSelected = showSelected,
                        disabled = disabled,
                        spec = spec,
                        tokens = tokens,
                        customization = customization,
                        virtualScroll = virtualScroll,
                        renderLabel = renderLabel,
                        onItemChecked = onItemChecked,
                    )
                }
            }
        }
    }
}

private fun Modifier.nativeTransferPanelBorder(
    side: NativeTransferListSide,
    stacked: Boolean,
    tokens: NativeTransferTokens,
    radius: Dp,
): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    val half = stroke / 2f
    val radiusPx = radius.toPx()
    val borderColor = tokens.border
    if (borderColor.alpha > 0f) {
        when {
            stacked -> {
                drawRoundRect(
                    color = borderColor,
                    topLeft = androidx.compose.ui.geometry.Offset(half, half),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                )
            }

            side == NativeTransferListSide.Source -> {
                drawRoundRect(
                    color = borderColor,
                    topLeft = androidx.compose.ui.geometry.Offset(half, half),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                )
            }

            else -> {
                drawLine(borderColor, androidx.compose.ui.geometry.Offset(0f, half), androidx.compose.ui.geometry.Offset(size.width - half, half), stroke)
                drawLine(borderColor, androidx.compose.ui.geometry.Offset(size.width - half, half), androidx.compose.ui.geometry.Offset(size.width - half, size.height - half), stroke)
                drawLine(borderColor, androidx.compose.ui.geometry.Offset(0f, size.height - half), androidx.compose.ui.geometry.Offset(size.width - half, size.height - half), stroke)
            }
        }
    }
    when {
        stacked && side == NativeTransferListSide.Source -> {
            drawLine(
                color = tokens.divider,
                start = androidx.compose.ui.geometry.Offset(0f, size.height - half),
                end = androidx.compose.ui.geometry.Offset(size.width, size.height - half),
                strokeWidth = stroke,
            )
        }

        !stacked && side == NativeTransferListSide.Source -> {
            drawLine(
                color = tokens.divider,
                start = androidx.compose.ui.geometry.Offset(size.width - half, 0f),
                end = androidx.compose.ui.geometry.Offset(size.width - half, size.height),
                strokeWidth = stroke,
            )
        }
    }
}

@Composable
private fun NativeTransferHeader(
    side: NativeTransferListSide,
    titleText: String?,
    title: (@Composable () -> Unit)?,
    allOptionsCount: Int,
    selectedCount: Int,
    disabled: Boolean,
    allChecked: Boolean,
    canNotSelectAnything: Boolean,
    canBeCleared: Boolean,
    selectAllText: String,
    unselectAllText: String,
    clearAllText: String,
    spec: NativeTransferSizeSpec,
    tokens: NativeTransferTokens,
    customization: NativeTransferCustomizationContext,
    onCheckAll: () -> Unit,
    onUncheckAll: () -> Unit,
    onClearAll: () -> Unit,
) {
    val locale = NativeThemeDefaults.locale
    val titleColor = if (disabled) tokens.headerTextDisabled else tokens.headerText
    val extraColor = if (disabled) tokens.headerExtraTextDisabled else tokens.headerExtraText
    val scope = remember(side) { nativeTransferScope(NativeTransferPart.Header, side) }
    var hovered by remember { mutableStateOf(false) }
    val buttonInteractions = if (customization.enabled) {
        NativeButtonInteractions(
            root = NativeInteractions(
                onFocusChange = { focused -> customization.onFocusChange(scope, focused) },
            ),
        )
    } else {
        NativeButtonInteractions()
    }
    Row(
        modifier = nativeTransferCustomizedModifier(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = spec.headerHeight)
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
            customization = customization,
            scope = scope,
            disabled = disabled,
            hovered = hovered,
            checked = if (side == NativeTransferListSide.Source) allChecked else selectedCount > 0,
            onHoverChange = { hovered = it },
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (title != null || titleText != null) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (title != null) {
                    title()
                } else {
                    Text(
                        text = titleText.orEmpty(),
                        color = titleColor,
                        fontSize = spec.titleFontSize,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        when (side) {
            NativeTransferListSide.Source -> {
                NativeButton(
                    text = if (allChecked) unselectAllText else selectAllText,
                    size = spec.buttonSize,
                    tertiary = true,
                    disabled = disabled || canNotSelectAnything,
                    onClick = {
                        customization.onActivate(scope) {
                            if (allChecked) onUncheckAll() else onCheckAll()
                        }
                    },
                    interactions = buttonInteractions,
                )
            }
            NativeTransferListSide.Target -> {
                if (canBeCleared) {
                    NativeButton(
                        text = clearAllText,
                        size = spec.buttonSize,
                        tertiary = true,
                        disabled = disabled,
                        onClick = { customization.onActivate(scope, onClearAll) },
                        interactions = buttonInteractions,
                    )
                }
            }
        }
        Text(
            text = if (side == NativeTransferListSide.Source) {
                locale.transferTotalText(allOptionsCount)
            } else {
                locale.transferSelectedText(selectedCount)
            },
            color = extraColor,
            fontSize = spec.extraFontSize,
            maxLines = 1,
        )
    }
}

@Composable
private fun NativeTransferFilter(
    side: NativeTransferListSide,
    value: String,
    placeholder: String?,
    disabled: Boolean,
    customization: NativeTransferCustomizationContext,
    onValueChange: (String) -> Unit,
) {
    val scope = remember(side) { nativeTransferScope(NativeTransferPart.Filter, side) }
    var hovered by remember { mutableStateOf(false) }
    Box(
        modifier = nativeTransferCustomizedModifier(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 8.dp),
            customization = customization,
            scope = scope,
            disabled = disabled,
            hovered = hovered,
            onHoverChange = { hovered = it },
        ),
    ) {
        NativeTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder,
            size = NativeSize.Small,
            disabled = disabled,
            clearable = true,
            interactions = if (customization.enabled) {
                NativeInputInteractions(
                    input = NativeInteractions(
                        onFocusChange = { focused -> customization.onFocusChange(scope, focused) },
                    ),
                )
            } else {
                NativeInputInteractions()
            },
            slots = NativeFieldSlots(
                clearIconPlaceholder = {
                    NativeTransferSearchIcon(
                        color = NativeThemeDefaults.palette.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                },
            ),
        )
    }
}

@Composable
private fun NativeTransferList(
    side: NativeTransferListSide,
    options: List<NativeTransferOption>,
    targetValueSet: Set<Any>,
    showSelected: Boolean,
    disabled: Boolean,
    spec: NativeTransferSizeSpec,
    tokens: NativeTransferTokens,
    customization: NativeTransferCustomizationContext,
    virtualScroll: Boolean,
    renderLabel: (@Composable (NativeTransferRenderLabelState) -> Unit)?,
    onItemChecked: (NativeTransferOption, Boolean) -> Unit,
) {
    if (options.isEmpty()) {
        val scope = remember(side) { nativeTransferScope(NativeTransferPart.Empty, side) }
        var hovered by remember { mutableStateOf(false) }
        Box(
            modifier = nativeTransferCustomizedModifier(
                modifier = Modifier.fillMaxSize(),
                customization = customization,
                scope = scope,
                disabled = disabled,
                hovered = hovered,
                onHoverChange = { hovered = it },
            ),
            contentAlignment = Alignment.Center,
        ) {
            NativeEmpty(
                modifier = Modifier.fillMaxWidth(),
            )
        }
        return
    }

    if (virtualScroll) {
        NativeVirtualList(
            items = options,
            itemSize = spec.itemHeight,
            modifier = Modifier.fillMaxSize(),
            key = { it.value },
        ) { option, _ ->
            NativeTransferListItem(
                option = option,
                side = side,
                checked = option.value in targetValueSet,
                showSelected = showSelected,
                disabled = disabled || option.disabled,
                spec = spec,
                tokens = tokens,
                customization = customization,
                renderLabel = renderLabel,
                onItemChecked = onItemChecked,
            )
        }
    } else {
        NativeScrollbar(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                options.forEach { option ->
                    NativeTransferListItem(
                        option = option,
                        side = side,
                        checked = option.value in targetValueSet,
                        showSelected = showSelected,
                        disabled = disabled || option.disabled,
                        spec = spec,
                        tokens = tokens,
                        customization = customization,
                        renderLabel = renderLabel,
                        onItemChecked = onItemChecked,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeTransferListItem(
    option: NativeTransferOption,
    side: NativeTransferListSide,
    checked: Boolean,
    showSelected: Boolean,
    disabled: Boolean,
    spec: NativeTransferSizeSpec,
    tokens: NativeTransferTokens,
    customization: NativeTransferCustomizationContext,
    renderLabel: (@Composable (NativeTransferRenderLabelState) -> Unit)?,
    onItemChecked: (NativeTransferOption, Boolean) -> Unit,
) {
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val itemScope = remember(side, option.value) {
        nativeTransferScope(NativeTransferPart.Item, side, option.value)
    }
    val checkboxScope = remember(side, option.value) {
        nativeTransferScope(NativeTransferPart.Checkbox, side, option.value)
    }
    val labelScope = remember(side, option.value) {
        nativeTransferScope(NativeTransferPart.Label, side, option.value)
    }
    val closeScope = remember(side, option.value) {
        nativeTransferScope(NativeTransferPart.Close, side, option.value)
    }
    var hovered by remember { mutableStateOf(false) }
    var checkboxHovered by remember { mutableStateOf(false) }
    var labelHovered by remember { mutableStateOf(false) }
    val motion = NativeThemeDefaults.motion
    val hoverOverlayAlpha by animateFloatAsState(
        targetValue = if (hovered && !disabled) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeTransferEasing),
    )
    val textColor by animateColorAsState(
        targetValue = if (disabled) tokens.itemTextDisabled else tokens.itemText,
        animationSpec = tween(motion.durationMid, easing = NativeTransferEasing),
    )
    val closeAlpha by animateFloatAsState(
        targetValue = if (nativeTransferShowsItemClose(side, disabled, hovered, supportsMouseHover)) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeTransferEasing),
    )
    val interactive = !disabled
    DisposableEffect(customization.runtime, itemScope, checkboxScope, closeScope, customization.enabled, side, showSelected, interactive) {
        customization.runtime.setClickable(
            itemScope,
            customization.enabled && side == NativeTransferListSide.Source && interactive,
        )
        customization.runtime.setClickable(
            checkboxScope,
            customization.enabled && side == NativeTransferListSide.Source && showSelected && interactive,
        )
        customization.runtime.setClickable(
            closeScope,
            customization.enabled && side == NativeTransferListSide.Target && interactive,
        )
        onDispose {
            customization.runtime.setClickable(itemScope, false)
            customization.runtime.setClickable(checkboxScope, false)
            customization.runtime.setClickable(closeScope, false)
        }
    }
    val clickableModifier = if (side == NativeTransferListSide.Source) {
        Modifier.clickable(
            enabled = interactive,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                customization.onActivate(itemScope) { onItemChecked(option, !checked) }
            },
        )
    } else {
        Modifier
    }
    val itemRadius = NativeThemeDefaults.metrics.radiusSmall

    Row(
        modifier = nativeTransferCustomizedModifier(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = spec.itemHeight)
                .then(
                    if (supportsMouseHover) {
                        Modifier
                            .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                            .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
                            .pointerHoverIcon(
                                if (side == NativeTransferListSide.Source) {
                                    nativeClickablePointerIcon(interactive)
                                } else {
                                    PointerIcon.Default
                                },
                            )
                    } else Modifier,
                )
                .then(clickableModifier)
                .padding(horizontal = 4.dp),
            customization = customization,
            scope = itemScope,
            disabled = disabled,
            hovered = hovered,
            checked = checked,
            onHoverChange = { hovered = it },
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (hoverOverlayAlpha > 0f) {
                        val radiusPx = itemRadius.toPx()
                        drawRoundRect(
                            color = tokens.itemHover.copy(alpha = tokens.itemHover.alpha * hoverOverlayAlpha),
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                        )
                    }
                }
                .padding(horizontal = 8.dp)
                .heightIn(min = spec.itemHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (side == NativeTransferListSide.Source && showSelected) {
                NativeCheckbox(
                    checked = checked,
                    disabled = disabled,
                    focusable = false,
                    onUpdateChecked = {
                        customization.onActivate(checkboxScope) {
                            onItemChecked(option, it as Boolean)
                        }
                    },
                    modifier = nativeTransferCustomizedModifier(
                        modifier = Modifier.padding(end = 8.dp),
                        customization = customization,
                        scope = checkboxScope,
                        disabled = disabled,
                        hovered = checkboxHovered,
                        checked = checked,
                        onHoverChange = { checkboxHovered = it },
                    ),
                )
            }
            Box(
                modifier = nativeTransferCustomizedModifier(
                    modifier = Modifier.weight(1f),
                    customization = customization,
                    scope = labelScope,
                    disabled = disabled,
                    hovered = labelHovered,
                    checked = checked,
                    onHoverChange = { labelHovered = it },
                ),
                contentAlignment = Alignment.CenterStart,
            ) {
                val labelState = NativeTransferRenderLabelState(
                    option = option,
                    side = side,
                    checked = checked,
                    disabled = disabled,
                )
                if (renderLabel != null) {
                    CompositionLocalProvider(LocalContentColor provides textColor) {
                        renderLabel(labelState)
                    }
                } else {
                    Text(
                        text = option.label,
                        color = textColor,
                        fontSize = spec.fontSize,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (side == NativeTransferListSide.Target && !disabled) {
                NativeTransferCloseButton(
                    modifier = Modifier.alpha(closeAlpha),
                    enabled = !supportsMouseHover || closeAlpha > 0.01f,
                    supportsMouseHover = supportsMouseHover,
                    tokens = tokens,
                    customization = customization,
                    scope = closeScope,
                    disabled = disabled,
                    checked = checked,
                    onClick = {
                        customization.onActivate(closeScope) { onItemChecked(option, false) }
                    },
                )
            } else if (side == NativeTransferListSide.Target) {
                Spacer(modifier = Modifier.width(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeTransferCloseButton(
    modifier: Modifier,
    enabled: Boolean,
    supportsMouseHover: Boolean,
    tokens: NativeTransferTokens,
    customization: NativeTransferCustomizationContext,
    scope: NativeTransferPartScope,
    disabled: Boolean,
    checked: Boolean,
    onClick: () -> Unit,
) {
    var hovered by remember { mutableStateOf(false) }
    var pressed by remember { mutableStateOf(false) }
    val motion = NativeThemeDefaults.motion
    val background by animateColorAsState(
        targetValue = when {
            pressed -> tokens.closeBackgroundPressed
            hovered -> tokens.closeBackgroundHover
            else -> Color.Transparent
        },
        animationSpec = tween(motion.durationMid, easing = NativeTransferEasing),
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            pressed -> tokens.closeIconPressed
            hovered -> tokens.closeIconHover
            else -> tokens.closeIcon
        },
        animationSpec = tween(motion.durationMid, easing = NativeTransferEasing),
    )
    Box(
        modifier = nativeTransferCustomizedModifier(
            modifier = modifier
                .size(20.dp)
                .background(background, RoundedCornerShape(10.dp))
                .then(
                    if (supportsMouseHover) {
                        Modifier
                            .nativeOnPointerEvent(PointerEventType.Enter) { if (enabled) hovered = true }
                            .nativeOnPointerEvent(PointerEventType.Exit) {
                                hovered = false
                                pressed = false
                            }
                            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
                    } else Modifier,
                )
                .nativeOnPointerEvent(PointerEventType.Press) { if (enabled) pressed = true }
                .nativeOnPointerEvent(PointerEventType.Release) { pressed = false }
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
            customization = customization,
            scope = scope,
            disabled = disabled,
            hovered = hovered,
            pressed = pressed || customization.pressedScope == scope,
            checked = checked,
            onHoverChange = {
                hovered = it
                if (!it) pressed = false
            },
        ),
        contentAlignment = Alignment.Center,
    ) {
        NativeTransferCloseIcon(color = iconColor, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun NativeTransferCloseIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = 1.6.dp.toPx()
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.32f, size.height * 0.32f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.68f, size.height * 0.68f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.68f, size.height * 0.32f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.32f, size.height * 0.68f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun NativeTransferSearchIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = 1.5.dp.toPx()
        val radius = size.minDimension * 0.26f
        val center = androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.42f)
        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.62f, size.height * 0.62f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.78f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeRadioEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/** Stable public anatomy exposed by [NativeRadio]. */
enum class NativeRadioPart {
    Root,
    Indicator,
    Mark,
    Label,
}

/** Radio-specific part state. */
@Stable
data class NativeRadioPartState(
    val part: NativeRadioPart,
    val state: NativePartState,
    val checked: Boolean,
) {
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
}

/** Resolves a Radio part modifier from the current state. */
@Stable
fun interface NativeRadioPartStyle {
    @Composable
    fun resolve(state: NativeRadioPartState): Modifier
}

/** Per-instance visual overrides for Radio's public anatomy. */
@Immutable
data class NativeRadioStyle(
    val root: NativeRadioPartStyle? = null,
    val indicator: NativeRadioPartStyle? = null,
    val mark: NativeRadioPartStyle? = null,
    val label: NativeRadioPartStyle? = null,
)

/** Semantic handlers for Radio's public anatomy. */
@Immutable
data class NativeRadioInteractions(
    val root: NativeInteractions? = null,
    val indicator: NativeInteractions? = null,
    val mark: NativeInteractions? = null,
    val label: NativeInteractions? = null,
)

internal fun NativeRadioStyle.resolve(part: NativeRadioPart): NativeRadioPartStyle? = when (part) {
    NativeRadioPart.Root -> root
    NativeRadioPart.Indicator -> indicator
    NativeRadioPart.Mark -> mark
    NativeRadioPart.Label -> label
}

internal fun NativeRadioInteractions.resolve(part: NativeRadioPart): NativeInteractions? = when (part) {
    NativeRadioPart.Root -> root
    NativeRadioPart.Indicator -> indicator
    NativeRadioPart.Mark -> mark
    NativeRadioPart.Label -> label
}

internal fun nativeRadioPartState(
    part: NativeRadioPart,
    disabled: Boolean,
    hovered: Boolean,
    pressed: Boolean,
    focused: Boolean,
    checked: Boolean,
): NativeRadioPartState = NativeRadioPartState(
    part = part,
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

internal fun dispatchNativeRadioOperation(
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

internal val NativeRadioNameSemanticsKey = SemanticsPropertyKey<String>("NativeRadioName")
internal var SemanticsPropertyReceiver.nativeRadioName by NativeRadioNameSemanticsKey

private data class NativeRadioSpec(
    val dotSize: Dp,
    val innerDotSize: Dp,
    val textSizeSp: Int,
    val buttonHeight: Dp,
    val buttonHorizontalPadding: Dp,
    val buttonRadius: Dp,
)

private fun nativeRadioSpec(size: NativeSize): NativeRadioSpec {
    return when (size) {
        NativeSize.Tiny -> NativeRadioSpec(
            dotSize = 14.dp,
            innerDotSize = 6.dp,
            textSizeSp = 12,
            buttonHeight = 24.dp,
            buttonHorizontalPadding = 14.dp,
            buttonRadius = 2.dp,
        )

        NativeSize.Small -> NativeRadioSpec(
            dotSize = 14.dp,
            innerDotSize = 6.dp,
            textSizeSp = 14,
            buttonHeight = 28.dp,
            buttonHorizontalPadding = 14.dp,
            buttonRadius = 3.dp,
        )

        NativeSize.Medium -> NativeRadioSpec(
            dotSize = 16.dp,
            innerDotSize = 8.dp,
            textSizeSp = 14,
            buttonHeight = 34.dp,
            buttonHorizontalPadding = 14.dp,
            buttonRadius = 3.dp,
        )

        NativeSize.Large -> NativeRadioSpec(
            dotSize = 18.dp,
            innerDotSize = 10.dp,
            textSizeSp = 15,
            buttonHeight = 40.dp,
            buttonHorizontalPadding = 14.dp,
            buttonRadius = 4.dp,
        )
    }
}

private data class NativeRadioGroupState(
    val value: Any?,
    val disabled: Boolean,
    val size: NativeSize,
    val name: String?,
    val update: (Any) -> Unit,
    val keyboardRegistry: NativeRadioKeyboardRegistry,
)

internal class NativeRadioKeyboardItemBinding(
    val key: Any,
) {
    var enabled: Boolean = false
    var focusAction: () -> Unit = {}
    var selectAction: () -> Unit = {}
}

internal class NativeRadioKeyboardRegistry {
    private val items = mutableListOf<NativeRadioKeyboardItemBinding>()

    fun register(item: NativeRadioKeyboardItemBinding) {
        if (items.none { it.key == item.key }) items += item
    }

    fun unregister(key: Any) {
        items.removeAll { it.key == key }
    }

    fun moveFrom(key: Any, offset: Int): Boolean {
        val currentPosition = items.indexOfFirst { it.key == key }
        if (currentPosition < 0) return false
        val targetPosition = nativeRadioNextEnabledPosition(
            currentPosition = currentPosition,
            offset = offset,
            enabled = items.map { it.enabled },
        )
        if (targetPosition < 0) return false
        val target = items[targetPosition]
        target.focusAction()
        target.selectAction()
        return true
    }
}

private class NativeRadioButtonTrackContext {
    private val items = mutableStateListOf<NativeRadioButtonTrackItem>()

    fun register(item: NativeRadioButtonTrackItem) {
        if (items.none { it.key == item.key }) {
            items.add(item)
        }
    }

    fun unregister(key: Any) {
        items.removeAll { it.key == key }
    }

    fun update(item: NativeRadioButtonTrackItem) {
        val index = items.indexOfFirst { it.key == item.key }
        if (index >= 0) {
            items[index] = item
        }
    }

    fun indexOf(key: Any): Int = items.indexOfFirst { it.key == key }
    fun itemAt(index: Int): NativeRadioButtonTrackItem? = items.getOrNull(index)

    val count: Int
        get() = items.size
}

private data class NativeRadioButtonTrackItem(
    val key: Any,
    val checked: Boolean,
    val disabled: Boolean,
)

private val LocalNativeRadioGroup = staticCompositionLocalOf<NativeRadioGroupState?> { null }
private val LocalNativeRadioButtonTrack = staticCompositionLocalOf<NativeRadioButtonTrackContext?> { null }

/**
 * @author ltty
 */
class NativeRadioController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
}

internal class NativeRadioControllerBinding {
    var enabled: Boolean = false
    var focusTarget: () -> Unit = {}
    var blurTarget: () -> Unit = {}

    fun focus() {
        if (enabled) focusTarget()
    }

    fun blur() {
        blurTarget()
    }
}

internal data class NativeRadioControllerActions(
    val focus: () -> Unit,
    val blur: () -> Unit,
)

internal fun NativeRadioController.install(actions: NativeRadioControllerActions) {
    focusAction = actions.focus
    blurAction = actions.blur
}

internal fun NativeRadioController.uninstall(actions: NativeRadioControllerActions) {
    if (focusAction === actions.focus) focusAction = null
    if (blurAction === actions.blur) blurAction = null
}

@Composable
fun rememberNativeRadioController(): NativeRadioController = remember { NativeRadioController() }

@Composable
private fun bindNativeRadioController(
    controller: NativeRadioController?,
    enabled: Boolean,
    focusRequester: FocusRequester,
    focusManager: androidx.compose.ui.focus.FocusManager,
) {
    val binding = remember { NativeRadioControllerBinding() }
    SideEffect {
        binding.enabled = enabled
        binding.focusTarget = focusRequester::requestFocus
        binding.blurTarget = { focusManager.clearFocus(force = true) }
    }
    val actions = remember(binding) {
        NativeRadioControllerActions(
            focus = binding::focus,
            blur = binding::blur,
        )
    }
    DisposableEffect(controller, actions) {
        controller?.install(actions)
        onDispose {
            controller?.uninstall(actions)
        }
    }
}

@Composable
private fun bindNativeRadioKeyboardItem(
    group: NativeRadioGroupState?,
    key: Any,
    enabled: Boolean,
    focusAction: () -> Unit,
    selectAction: () -> Unit,
) {
    val registry = group?.keyboardRegistry
    val binding = remember(registry, key) { NativeRadioKeyboardItemBinding(key) }
    SideEffect {
        binding.enabled = enabled
        binding.focusAction = focusAction
        binding.selectAction = selectAction
    }
    DisposableEffect(registry, binding) {
        registry?.register(binding)
        onDispose {
            registry?.unregister(binding.key)
        }
    }
}

@Composable
fun NativeRadioGroup(
    value: Any? = null,
    defaultValue: Any? = null,
    controlled: Boolean = false,
    name: String? = null,
    size: NativeSize? = null,
    disabled: Boolean? = null,
    modifier: Modifier = Modifier,
    onUpdateValue: ((Any) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    val isControlled = nativeRadioGroupIsControlled(value, controlled)
    val mergedValue = nativeRadioGroupResolvedValue(value, uncontrolledValue, controlled)
    val buttonTrack = remember { NativeRadioButtonTrackContext() }
    val keyboardRegistry = remember { NativeRadioKeyboardRegistry() }
    val radioDefaults = NativeThemeDefaults.componentDefaults.radio
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = radioDefaults?.size ?: NativeSize.Medium,
    )
    var groupHasFocus by remember { mutableStateOf(false) }

    val groupState = remember(mergedValue, isControlled, formFieldState, name, onUpdateValue, keyboardRegistry) {
        NativeRadioGroupState(
            value = mergedValue,
            disabled = formFieldState.disabled,
            size = formFieldState.size,
            name = name,
            update = { next ->
                if (mergedValue == next) return@NativeRadioGroupState
                if (!isControlled) uncontrolledValue = next
                onUpdateValue?.invoke(next)
                formFieldState.triggerChange()
                formFieldState.triggerInput()
            },
            keyboardRegistry = keyboardRegistry,
        )
    }

    CompositionLocalProvider(
        LocalNativeRadioGroup provides groupState,
        LocalNativeRadioButtonTrack provides buttonTrack,
    ) {
        Box(
            modifier = modifier
                .selectableGroup()
                .onFocusChanged { state ->
                    if (groupHasFocus == state.hasFocus) return@onFocusChanged
                    groupHasFocus = state.hasFocus
                    if (state.hasFocus) formFieldState.triggerFocus() else formFieldState.triggerBlur()
                }
                .focusGroup(),
        ) {
            content()
        }
    }
}

@Composable
fun NativeRadio(
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    label: String? = null,
    name: String? = null,
    size: NativeSize? = null,
    value: Any = "on",
    focusable: Boolean = true,
    controller: NativeRadioController? = null,
    modifier: Modifier = Modifier,
    onUpdateChecked: ((Boolean) -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    style: NativeRadioStyle = NativeRadioStyle(),
    interactions: NativeRadioInteractions = NativeRadioInteractions(),
    content: (@Composable () -> Unit)? = null,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.radio
    val group = LocalNativeRadioGroup.current
    val radioDefaults = NativeThemeDefaults.componentDefaults.radio
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = radioDefaults?.size ?: NativeSize.Medium,
    )
    val resolvedSize = size ?: group?.size ?: formFieldState.size
    val spec = nativeRadioSpec(resolvedSize)
    val interactionSource = remember { MutableInteractionSource() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val hovered = if (supportsMouseHover) interactionSource.collectIsHoveredAsState().value else false
    val pressed by interactionSource.collectIsPressedAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    var indicatorHovered by remember { mutableStateOf(false) }
    var markHovered by remember { mutableStateOf(false) }
    var labelHovered by remember { mutableStateOf(false) }
    val customizationDispatcher = remember {
        NativePartInteractionDispatcher(NativeRadioPart.Root)
    }
    var uncontrolledChecked by remember { mutableStateOf(defaultChecked) }

    val mergedDisabled = (disabled == true) || (group?.disabled == true) || formFieldState.disabled
    val interactive = !mergedDisabled
    val checkedState = when {
        group != null -> group.value == value
        checked != null -> checked
        else -> uncontrolledChecked
    }
    val hasCustomization = style != NativeRadioStyle() || interactions != NativeRadioInteractions()
    customizationDispatcher.enabled = hasCustomization && interactive
    customizationDispatcher.resolveInteractions = interactions::resolve
    val pressedPart = customizationDispatcher.pressedPart

    fun partState(part: NativeRadioPart, partHovered: Boolean): NativeRadioPartState {
        return nativeRadioPartState(
            part = part,
            disabled = mergedDisabled,
            hovered = partHovered,
            pressed = if (part == NativeRadioPart.Root) pressed else pressedPart == part,
            focused = focused,
            checked = checkedState,
        )
    }

    @Composable
    fun Modifier.radioPart(
        part: NativeRadioPart,
        hovered: Boolean,
        onHoverChange: (Boolean) -> Unit,
    ): Modifier {
        val state = partState(part, hovered)
        val styleModifier = style.resolve(part)?.resolve(state) ?: Modifier
        val targetEnabled = style.resolve(part) != null || interactions.resolve(part) != null
        val inspected = if (part == NativeRadioPart.Root) this else {
            nativePartInspection(
                component = "NativeRadio",
                part = nativeInspectionPartName(part),
                state = state.state,
            )
        }
        return nativeTrackedPartModifier(
            modifier = styleModifier.then(inspected),
            dispatcher = customizationDispatcher,
            part = part,
            enabled = hasCustomization && targetEnabled,
            hovered = hovered,
            onHoverChange = onHoverChange,
        )
    }
    val mergedName = nativeRadioResolvedName(name, group?.name)
    val itemKey = remember { Any() }

    fun select() {
        if (!interactive || checkedState) return
        if (group != null) {
            group.update(value)
        } else if (checked == null) {
            uncontrolledChecked = true
        }
        onUpdateChecked?.invoke(true)
        onCheckedChange?.invoke(true)
        if (group == null) {
            formFieldState.triggerInput()
            formFieldState.triggerChange()
        }
    }

    fun activate() {
        if (hasCustomization) {
            customizationDispatcher.performClick(NativeRadioPart.Root, ::select)
        } else {
            select()
        }
    }

    bindNativeRadioController(
        controller = controller,
        enabled = focusable && interactive,
        focusRequester = focusRequester,
        focusManager = focusManager,
    )
    bindNativeRadioKeyboardItem(
        group = group,
        key = itemKey,
        enabled = focusable && interactive,
        focusAction = focusRequester::requestFocus,
        selectAction = ::activate,
    )

    val dotBackground by animateColorAsState(
        targetValue = when {
            mergedDisabled -> tokens.dotBackgroundDisabled
            checkedState && pressed -> tokens.dotBackgroundChecked.pressed
            checkedState && hovered -> tokens.dotBackgroundChecked.hover
            checkedState -> tokens.dotBackgroundChecked.rest
            pressed -> tokens.dotBackground.pressed
            hovered -> tokens.dotBackground.hover
            else -> tokens.dotBackground.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioDotBackground",
    )
    val dotBorder by animateColorAsState(
        targetValue = when {
            mergedDisabled -> tokens.dotBorderDisabled
            checkedState && pressed -> tokens.dotBorderChecked.pressed
            checkedState && hovered -> tokens.dotBorderChecked.hover
            checkedState -> tokens.dotBorderChecked.rest
            pressed -> tokens.dotBorder.pressed
            focused -> tokens.dotBorderChecked.rest
            hovered -> tokens.dotBorder.hover
            else -> tokens.dotBorder.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioDotBorder",
    )
    val labelColor by animateColorAsState(
        targetValue = if (mergedDisabled) tokens.labelDisabled else tokens.label,
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioLabelColor",
    )
    val focusRingAlpha by animateFloatAsState(
        targetValue = if (focused && interactive && !pressed) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeRadioEasing),
        label = "nativeRadioFocusRingAlpha",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (checkedState) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioDotScale",
    )

    NativeComponentInspection(
        component = "NativeRadio",
        modifier = modifier,
        state = partState(NativeRadioPart.Root, hovered).state,
        properties = nativeInspectionProperties(
            "checked" to nativeInspectionBoolean(checkedState),
            "size" to nativeInspectionChoice(resolvedSize),
            "grouped" to nativeInspectionBoolean(group != null),
        ),
    ) { inspectedModifier ->
    Row(
        modifier = inspectedModifier
            .radioPart(NativeRadioPart.Root, hovered) {}
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(customizationDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(customizationDispatcher, customizationScope, touchSlop)
                } else {
                    Modifier
                },
            )
            .pointerHoverIcon(nativeClickablePointerIcon(interactive))
            .onFocusChanged {
                val nextFocused = it.hasFocus
                if (focused != nextFocused) {
                    focused = nextFocused
                    interactions.root?.onFocusChange?.invoke(nextFocused)
                }
            }
            .onPreviewKeyEvent { event ->
                nativeRadioHandleKeyEvent(
                    event = event,
                    group = group,
                    itemKey = itemKey,
                    interactive = interactive,
                    focusable = focusable,
                    select = ::activate,
                )
            }
            .focusRequester(focusRequester)
            .focusProperties { canFocus = focusable && interactive }
            .then(if (supportsMouseHover) Modifier.hoverable(interactionSource) else Modifier)
            .semantics {
                if (mergedName != null) nativeRadioName = mergedName
            }
            .selectable(
                selected = checkedState,
                enabled = interactive,
                role = Role.RadioButton,
                indication = null,
                interactionSource = interactionSource,
                onClick = ::activate,
            )
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(spec.dotSize)
                .radioPart(NativeRadioPart.Indicator, indicatorHovered) { indicatorHovered = it },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(dotBackground, RoundedCornerShape(999.dp))
                    .border(1.dp, dotBorder, RoundedCornerShape(999.dp)),
            )
            if (focusRingAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .size(spec.dotSize + 4.dp)
                        .border(
                            width = 2.dp,
                            color = tokens.focusRing.copy(alpha = tokens.focusRing.alpha * focusRingAlpha),
                            shape = RoundedCornerShape(999.dp),
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .size(spec.innerDotSize)
                    .radioPart(NativeRadioPart.Mark, markHovered) { markHovered = it }
                    .graphicsLayer(
                        scaleX = 0.8f + dotScale * 0.2f,
                        scaleY = 0.8f + dotScale * 0.2f,
                        alpha = dotScale,
                    )
                    .background(
                        if (mergedDisabled) tokens.dotInnerDisabled else tokens.dotInner,
                        RoundedCornerShape(999.dp),
                    ),
            )
        }

        if (label != null || content != null) {
            Box(
                modifier = Modifier
                    .widthIn(min = 1.dp)
                    .radioPart(NativeRadioPart.Label, labelHovered) { labelHovered = it },
                contentAlignment = Alignment.CenterStart,
            ) {
                if (content != null) {
                    CompositionLocalProvider(LocalContentColor provides labelColor) {
                        ProvideTextStyle(LocalTextStyle.current.copy(color = labelColor)) {
                            content()
                        }
                    }
                } else if (label != null) {
                    Text(
                        text = label,
                        color = labelColor,
                        fontSize = spec.textSizeSp.sp,
                    )
                }
            }
        }
    }
    }
}

@Composable
fun NativeRadioButton(
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    label: String? = null,
    name: String? = null,
    size: NativeSize? = null,
    value: Any = "on",
    focusable: Boolean = true,
    controller: NativeRadioController? = null,
    modifier: Modifier = Modifier,
    onUpdateChecked: ((Boolean) -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.radio
    val group = LocalNativeRadioGroup.current
    val track = LocalNativeRadioButtonTrack.current
    val radioDefaults = NativeThemeDefaults.componentDefaults.radio
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = radioDefaults?.size ?: NativeSize.Medium,
    )
    val spec = nativeRadioSpec(size ?: group?.size ?: formFieldState.size)
    val disabledOpacity = if (NativeThemeDefaults.palette.isDark) 0.38f else 0.5f
    val interactionSource = remember { MutableInteractionSource() }
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val hovered = if (supportsMouseHover) interactionSource.collectIsHoveredAsState().value else false
    val pressed by interactionSource.collectIsPressedAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    var uncontrolledChecked by remember { mutableStateOf(defaultChecked) }

    val mergedDisabled = (disabled == true) || (group?.disabled == true) || formFieldState.disabled
    val interactive = !mergedDisabled
    val checkedState = when {
        group != null -> group.value == value
        checked != null -> checked
        else -> uncontrolledChecked
    }
    val mergedName = nativeRadioResolvedName(name, group?.name)

    val itemKey = remember { Any() }
    val trackItem = NativeRadioButtonTrackItem(itemKey, checkedState, mergedDisabled)
    DisposableEffect(track, itemKey) {
        track?.register(trackItem)
        onDispose {
            track?.unregister(itemKey)
        }
    }
    DisposableEffect(track, trackItem) {
        track?.update(trackItem)
        onDispose { }
    }

    val groupIndex = track?.indexOf(itemKey) ?: -1
    val groupCount = track?.count ?: 0
    val inTrack = track != null && groupCount > 1 && groupIndex >= 0
    val isFirst = inTrack && groupIndex == 0
    val isLast = inTrack && groupIndex == groupCount - 1
    val previousItem = if (inTrack) track.itemAt(groupIndex - 1) else null
    val separatorColor = previousItem?.let { previous ->
        nativeRadioButtonSeparatorColor(
            previous = previous,
            current = trackItem,
            tokens = tokens,
            disabledOpacity = disabledOpacity,
        )
    }
    val topStartRadius: Dp
    val topEndRadius: Dp
    val bottomEndRadius: Dp
    val bottomStartRadius: Dp
    when {
        !inTrack -> {
            topStartRadius = spec.buttonRadius
            topEndRadius = spec.buttonRadius
            bottomEndRadius = spec.buttonRadius
            bottomStartRadius = spec.buttonRadius
        }

        isFirst -> {
            topStartRadius = spec.buttonRadius
            topEndRadius = 0.dp
            bottomEndRadius = 0.dp
            bottomStartRadius = spec.buttonRadius
        }

        isLast -> {
            topStartRadius = 0.dp
            topEndRadius = spec.buttonRadius
            bottomEndRadius = spec.buttonRadius
            bottomStartRadius = 0.dp
        }

        else -> {
            topStartRadius = 0.dp
            topEndRadius = 0.dp
            bottomEndRadius = 0.dp
            bottomStartRadius = 0.dp
        }
    }

    val shape = RoundedCornerShape(
        topStart = topStartRadius,
        topEnd = topEndRadius,
        bottomEnd = bottomEndRadius,
        bottomStart = bottomStartRadius,
    )
    val zIndex = when {
        focused || pressed -> 4f
        hovered -> 3f
        checkedState -> 2f
        else -> 1f
    }

    fun select() {
        if (!interactive || checkedState) return
        if (group != null) {
            group.update(value)
        } else if (checked == null) {
            uncontrolledChecked = true
        }
        onUpdateChecked?.invoke(true)
        onCheckedChange?.invoke(true)
        if (group == null) {
            formFieldState.triggerInput()
            formFieldState.triggerChange()
        }
    }

    bindNativeRadioController(
        controller = controller,
        enabled = focusable && interactive,
        focusRequester = focusRequester,
        focusManager = focusManager,
    )
    bindNativeRadioKeyboardItem(
        group = group,
        key = itemKey,
        enabled = focusable && interactive,
        focusAction = focusRequester::requestFocus,
        selectAction = ::select,
    )

    val background by animateColorAsState(
        targetValue = when {
            mergedDisabled && checkedState -> tokens.buttonBackgroundChecked.rest
            mergedDisabled -> tokens.buttonBackground.rest
            checkedState && pressed -> tokens.buttonBackgroundChecked.pressed
            checkedState && hovered -> tokens.buttonBackgroundChecked.hover
            checkedState -> tokens.buttonBackgroundChecked.rest
            pressed -> tokens.buttonBackground.pressed
            hovered -> tokens.buttonBackground.hover
            else -> tokens.buttonBackground.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioButtonBackground",
    )
    val staticBorderColor by animateColorAsState(
        targetValue = when {
            mergedDisabled && checkedState -> tokens.buttonBorderChecked.rest.copy(alpha = disabledOpacity)
            mergedDisabled -> tokens.buttonBorder.rest.copy(alpha = disabledOpacity)
            checkedState -> tokens.buttonBorderChecked.rest
            else -> tokens.buttonBorder.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioButtonStaticBorder",
    )
    val stateBorderColor by animateColorAsState(
        targetValue = when {
            !interactive -> Color.Transparent
            focused -> tokens.buttonBorderChecked.rest
            NativeThemeDefaults.palette.isDark && (hovered || pressed) -> tokens.buttonBorder.hover
            else -> Color.Transparent
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioButtonStateBorder",
    )
    val buttonFocusRingAlpha by animateFloatAsState(
        targetValue = if (focused && interactive && !pressed) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeRadioEasing),
        label = "nativeRadioButtonFocusRing",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            mergedDisabled && checkedState -> tokens.buttonTextChecked.rest.copy(alpha = disabledOpacity)
            mergedDisabled -> tokens.buttonText.rest.copy(alpha = disabledOpacity)
            checkedState && pressed -> tokens.buttonTextChecked.pressed
            checkedState && hovered -> tokens.buttonTextChecked.hover
            checkedState -> tokens.buttonTextChecked.rest
            pressed -> tokens.buttonText.pressed
            hovered -> tokens.buttonText.hover
            else -> tokens.buttonText.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioButtonText",
    )

    Box(
        modifier = modifier
            .zIndex(zIndex)
            .wrapContentWidth(Alignment.Start)
            .pointerHoverIcon(nativeClickablePointerIcon(interactive))
            .onFocusChanged {
                focused = it.hasFocus
            }
            .onPreviewKeyEvent { event ->
                nativeRadioHandleKeyEvent(
                    event = event,
                    group = group,
                    itemKey = itemKey,
                    interactive = interactive,
                    focusable = focusable,
                    select = ::select,
                )
            }
            .focusRequester(focusRequester)
            .focusProperties { canFocus = focusable && interactive }
            .then(if (supportsMouseHover) Modifier.hoverable(interactionSource) else Modifier)
            .semantics {
                if (mergedName != null) nativeRadioName = mergedName
            }
            .selectable(
                selected = checkedState,
                enabled = interactive,
                role = Role.RadioButton,
                indication = null,
                interactionSource = interactionSource,
                onClick = ::select,
            )
            .defaultMinSize(minHeight = spec.buttonHeight)
            .background(background, shape)
            .then(
                nativeRadioButtonBorderModifier(
                    inTrack = inTrack,
                    isFirst = isFirst,
                    isLast = isLast,
                    staticBorderColor = staticBorderColor,
                    stateBorderColor = stateBorderColor,
                    focusRingColor = tokens.focusRing,
                    focusRingAlpha = buttonFocusRingAlpha,
                    separatorColor = separatorColor,
                    topStartRadius = topStartRadius,
                    topEndRadius = topEndRadius,
                    bottomEndRadius = bottomEndRadius,
                    bottomStartRadius = bottomStartRadius,
                ),
            )
            .padding(horizontal = spec.buttonHorizontalPadding, vertical = 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (label != null || content != null) {
            if (content != null) {
                CompositionLocalProvider(LocalContentColor provides textColor) {
                    ProvideTextStyle(LocalTextStyle.current.copy(color = textColor)) {
                        content()
                    }
                }
            } else if (label != null) {
                Text(
                    text = label,
                    color = textColor,
                    fontSize = spec.textSizeSp.sp,
                    fontWeight = FontWeight.Normal,
                )
            }
        }
    }
}

private fun nativeRadioHandleKeyEvent(
    event: KeyEvent,
    group: NativeRadioGroupState?,
    itemKey: Any,
    interactive: Boolean,
    focusable: Boolean,
    select: () -> Unit,
): Boolean {
    if (!interactive || !focusable) return false
    if (event.type == KeyEventType.KeyDown) {
        nativeRadioKeyboardOffset(event.key)?.let { offset ->
            return group?.keyboardRegistry?.moveFrom(itemKey, offset) == true
        }
        if (event.key == Key.Spacebar || event.key == Key.Enter) return true
    }
    if (
        event.type == KeyEventType.KeyUp &&
        (event.key == Key.Spacebar || event.key == Key.Enter)
    ) {
        select()
        return true
    }
    return false
}

internal fun nativeRadioGroupIsControlled(value: Any?, controlled: Boolean): Boolean {
    return controlled || value != null
}

internal fun nativeRadioGroupResolvedValue(value: Any?, uncontrolledValue: Any?, controlled: Boolean): Any? {
    return if (nativeRadioGroupIsControlled(value, controlled)) value else uncontrolledValue
}

internal fun nativeRadioResolvedName(name: String?, groupName: String?): String? = name ?: groupName

internal fun nativeRadioKeyboardOffset(key: Key): Int? = when (key) {
    Key.DirectionRight, Key.DirectionDown -> 1
    Key.DirectionLeft, Key.DirectionUp -> -1
    else -> null
}

internal fun nativeRadioNextEnabledPosition(
    currentPosition: Int,
    offset: Int,
    enabled: List<Boolean>,
): Int {
    if (enabled.isEmpty() || enabled.none { it }) return -1
    val direction = if (offset >= 0) 1 else -1
    var position = if (currentPosition in enabled.indices) {
        currentPosition
    } else if (direction > 0) {
        -1
    } else {
        0
    }
    repeat(enabled.size) {
        position = (position + direction).floorMod(enabled.size)
        if (enabled[position]) return position
    }
    return -1
}

internal fun nativeRadioButtonEdgeX(
    width: Float,
    layoutDirection: LayoutDirection,
    start: Boolean,
    inset: Float,
): Float {
    val useLeft = (layoutDirection == LayoutDirection.Ltr) == start
    return if (useLeft) inset else width - inset
}

private fun nativeRadioButtonBorderModifier(
    inTrack: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    staticBorderColor: Color,
    stateBorderColor: Color,
    focusRingColor: Color,
    focusRingAlpha: Float,
    separatorColor: Color?,
    topStartRadius: Dp,
    topEndRadius: Dp,
    bottomEndRadius: Dp,
    bottomStartRadius: Dp,
): Modifier {
    return Modifier.drawBehind {
        val stroke = 1.dp.toPx()
        val halfStroke = stroke / 2f
        val minDimension = kotlin.math.min(size.width, size.height)
        val topLeftRadius = if (layoutDirection == LayoutDirection.Ltr) topStartRadius else topEndRadius
        val topRightRadius = if (layoutDirection == LayoutDirection.Ltr) topEndRadius else topStartRadius
        val bottomRightRadius = if (layoutDirection == LayoutDirection.Ltr) bottomEndRadius else bottomStartRadius
        val bottomLeftRadius = if (layoutDirection == LayoutDirection.Ltr) bottomStartRadius else bottomEndRadius

        fun cornerRadius(radius: Dp, inset: Float, spread: Float): Float {
            return (radius.toPx().coerceAtMost(minDimension / 2f) - inset + spread).coerceAtLeast(0f)
        }

        fun roundRectPath(
            inset: Float,
            horizontalSpread: Float = 0f,
        ): Path {
            return Path().apply {
                addRoundRect(
                    RoundRect(
                        left = inset - horizontalSpread,
                        top = inset,
                        right = size.width - inset + horizontalSpread,
                        bottom = size.height - inset,
                        topLeftCornerRadius = CornerRadius(cornerRadius(topLeftRadius, inset, horizontalSpread)),
                        topRightCornerRadius = CornerRadius(cornerRadius(topRightRadius, inset, horizontalSpread)),
                        bottomRightCornerRadius = CornerRadius(cornerRadius(bottomRightRadius, inset, horizontalSpread)),
                        bottomLeftCornerRadius = CornerRadius(cornerRadius(bottomLeftRadius, inset, horizontalSpread)),
                    ),
                )
            }
        }

        fun drawFullBorder(
            color: Color,
            width: Float = stroke,
            horizontalSpread: Float = 0f,
        ) {
            if (color.alpha <= 0f) return
            drawPath(
                path = roundRectPath(width / 2f, horizontalSpread),
                color = color,
                style = Stroke(width = width),
            )
        }

        if (!inTrack) {
            drawFullBorder(staticBorderColor)
        } else {
            drawLine(
                color = staticBorderColor,
                start = Offset(0f, halfStroke),
                end = Offset(size.width, halfStroke),
                strokeWidth = stroke,
            )
            drawLine(
                color = staticBorderColor,
                start = Offset(0f, size.height - halfStroke),
                end = Offset(size.width, size.height - halfStroke),
                strokeWidth = stroke,
            )
            if (isFirst) {
                val x = nativeRadioButtonEdgeX(
                    width = size.width,
                    layoutDirection = layoutDirection,
                    start = true,
                    inset = halfStroke,
                )
                drawLine(
                    color = staticBorderColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = stroke,
                )
            }
            if (isLast) {
                val x = nativeRadioButtonEdgeX(
                    width = size.width,
                    layoutDirection = layoutDirection,
                    start = false,
                    inset = halfStroke,
                )
                drawLine(
                    color = staticBorderColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = stroke,
                )
            }
            if (separatorColor != null) {
                val x = nativeRadioButtonEdgeX(
                    width = size.width,
                    layoutDirection = layoutDirection,
                    start = true,
                    inset = halfStroke,
                )
                drawLine(
                    color = separatorColor,
                    start = Offset(x, halfStroke),
                    end = Offset(x, size.height - halfStroke),
                    strokeWidth = stroke,
                )
            }
        }

        val stateSpread = if (inTrack) stroke else 0f
        if (focusRingAlpha > 0f) {
            clipRect(
                left = -stateSpread,
                top = -3.dp.toPx(),
                right = size.width + stateSpread,
                bottom = size.height + 3.dp.toPx(),
            ) {
                drawFullBorder(
                    color = focusRingColor.copy(alpha = focusRingColor.alpha * focusRingAlpha),
                    width = 3.dp.toPx(),
                    horizontalSpread = stateSpread,
                )
            }
        }
        drawFullBorder(stateBorderColor, horizontalSpread = stateSpread)
    }
}

private fun nativeRadioButtonSeparatorColor(
    previous: NativeRadioButtonTrackItem,
    current: NativeRadioButtonTrackItem,
    tokens: xyz.labmem.compose.nativeui.theme.NativeRadioTokens,
    disabledOpacity: Float,
): Color {
    fun priority(item: NativeRadioButtonTrackItem): Int {
        return (if (item.checked) 2 else 0) + (if (!item.disabled) 1 else 0)
    }
    val source = if (priority(previous) < priority(current)) current else previous
    return if (source.checked) {
        tokens.buttonBorderChecked.rest.copy(alpha = if (source.disabled) disabledOpacity else 1f)
    } else {
        tokens.buttonBorder.rest.copy(alpha = if (source.disabled) disabledOpacity else 1f)
    }
}

private fun Int.floorMod(other: Int): Int = ((this % other) + other) % other

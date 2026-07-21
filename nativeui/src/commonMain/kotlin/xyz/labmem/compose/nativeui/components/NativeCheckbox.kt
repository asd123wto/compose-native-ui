package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeCheckboxEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/** Stable public anatomy exposed by [NativeCheckbox]. */
enum class NativeCheckboxPart {
    Root,
    Box,
    Mark,
    Label,
}

/** Checkbox-specific part state. */
@Stable
data class NativeCheckboxPartState(
    val part: NativeCheckboxPart,
    val state: NativePartState,
    val checked: Boolean,
    val indeterminate: Boolean,
) {
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
}

/** Resolves a Checkbox part modifier from the current state. */
@Stable
fun interface NativeCheckboxPartStyle {
    @Composable
    fun resolve(state: NativeCheckboxPartState): Modifier
}

/** Per-instance visual overrides for Checkbox's public anatomy. */
@Immutable
data class NativeCheckboxStyle(
    val root: NativeCheckboxPartStyle? = null,
    val box: NativeCheckboxPartStyle? = null,
    val mark: NativeCheckboxPartStyle? = null,
    val label: NativeCheckboxPartStyle? = null,
)

/** Semantic handlers for Checkbox's public anatomy. */
@Immutable
data class NativeCheckboxInteractions(
    val root: NativeInteractions? = null,
    val box: NativeInteractions? = null,
    val mark: NativeInteractions? = null,
    val label: NativeInteractions? = null,
)

internal fun NativeCheckboxStyle.resolve(part: NativeCheckboxPart): NativeCheckboxPartStyle? = when (part) {
    NativeCheckboxPart.Root -> root
    NativeCheckboxPart.Box -> box
    NativeCheckboxPart.Mark -> mark
    NativeCheckboxPart.Label -> label
}

internal fun NativeCheckboxInteractions.resolve(part: NativeCheckboxPart): NativeInteractions? = when (part) {
    NativeCheckboxPart.Root -> root
    NativeCheckboxPart.Box -> box
    NativeCheckboxPart.Mark -> mark
    NativeCheckboxPart.Label -> label
}

internal fun nativeCheckboxPartState(
    part: NativeCheckboxPart,
    disabled: Boolean,
    hovered: Boolean,
    pressed: Boolean,
    focused: Boolean,
    checked: Boolean,
    indeterminate: Boolean,
): NativeCheckboxPartState = NativeCheckboxPartState(
    part = part,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = checked || indeterminate,
    ),
    checked = checked,
    indeterminate = indeterminate,
)

internal fun dispatchNativeCheckboxOperation(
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

private data class NativeCheckboxSpec(
    val boxSize: Dp,
    val iconStroke: Float,
    val labelSizeSp: Int,
)

private fun nativeCheckboxSpec(size: NativeSize): NativeCheckboxSpec {
    return when (size) {
        NativeSize.Tiny -> NativeCheckboxSpec(
            boxSize = 14.dp,
            iconStroke = 1.65f,
            labelSizeSp = 12,
        )

        NativeSize.Small -> NativeCheckboxSpec(
            boxSize = 14.dp,
            iconStroke = 1.65f,
            labelSizeSp = 14,
        )

        NativeSize.Medium -> NativeCheckboxSpec(
            boxSize = 16.dp,
            iconStroke = 1.9f,
            labelSizeSp = 14,
        )

        NativeSize.Large -> NativeCheckboxSpec(
            boxSize = 18.dp,
            iconStroke = 2.05f,
            labelSizeSp = 15,
        )
    }
}

/**
 * @author ltty
 */
enum class NativeCheckboxGroupActionType {
    Check,
    Uncheck,
}

/**
 * @author ltty
 */
data class NativeCheckboxGroupMeta(
    val actionType: NativeCheckboxGroupActionType,
    val value: Any,
)

/**
 * @author ltty
 */
@Stable
class NativeCheckboxController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
}

@Composable
fun rememberNativeCheckboxController(): NativeCheckboxController = remember { NativeCheckboxController() }

internal data class NativeCheckboxControllerActions(
    val focus: () -> Unit,
    val blur: () -> Unit,
)

internal class NativeCheckboxControllerBinding {
    var enabled: Boolean = false
    var focusTarget: () -> Unit = {}
    var blurTarget: () -> Unit = {}

    fun focus() {
        if (enabled) focusTarget()
    }

    fun blur() = blurTarget()
}

internal fun NativeCheckboxController.install(actions: NativeCheckboxControllerActions) {
    focusAction = actions.focus
    blurAction = actions.blur
}

internal fun NativeCheckboxController.uninstall(actions: NativeCheckboxControllerActions) {
    if (focusAction === actions.focus) focusAction = null
    if (blurAction === actions.blur) blurAction = null
}

internal fun nativeCheckboxGroupIsControlled(value: List<Any>?, controlled: Boolean): Boolean {
    return controlled || value != null
}

internal fun nativeCheckboxGroupCanToggle(
    count: Int,
    checked: Boolean,
    min: Int?,
    max: Int?,
): Boolean {
    val minOk = !checked || min == null || count > min
    val maxOk = checked || max == null || count < max
    return minOk && maxOk
}

internal fun nativeCheckboxGroupToggle(
    values: List<Any>,
    value: Any,
    checked: Boolean,
): List<Any> {
    if (!checked) return if (values.any { it == value }) values else values + value
    val index = values.indexOfFirst { it == value }
    return if (index < 0) values else values.toMutableList().also { it.removeAt(index) }
}

internal fun nativeCheckboxToggleableState(checked: Boolean, indeterminate: Boolean): ToggleableState {
    return when {
        indeterminate -> ToggleableState.Indeterminate
        checked -> ToggleableState.On
        else -> ToggleableState.Off
    }
}

private data class NativeCheckboxGroupState(
    val values: List<Any>,
    val valueSet: Set<Any>,
    val disabled: Boolean,
    val size: NativeSize,
    val min: Int?,
    val max: Int?,
    val update: (List<Any>, NativeCheckboxGroupMeta) -> Unit,
) {
    fun contains(value: Any): Boolean = value in valueSet

    fun canToggle(checked: Boolean): Boolean {
        return nativeCheckboxGroupCanToggle(values.size, checked, min, max)
    }

    fun toggle(value: Any, checked: Boolean) {
        if (!canToggle(checked)) return
        val next = nativeCheckboxGroupToggle(values, value, checked)
        update(
            next,
            NativeCheckboxGroupMeta(
                actionType = if (checked) NativeCheckboxGroupActionType.Uncheck else NativeCheckboxGroupActionType.Check,
                value = value,
            ),
        )
    }
}

private val LocalNativeCheckboxGroup = staticCompositionLocalOf<NativeCheckboxGroupState?> { null }

@Composable
fun NativeCheckboxGroup(
    value: List<Any>? = null,
    defaultValue: List<Any> = emptyList(),
    controlled: Boolean = false,
    disabled: Boolean? = null,
    min: Int? = null,
    max: Int? = null,
    size: NativeSize? = null,
    modifier: Modifier = Modifier,
    onUpdateValue: ((List<Any>, NativeCheckboxGroupMeta) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var uncontrolledValues by remember { mutableStateOf(defaultValue) }
    val controlledMode = nativeCheckboxGroupIsControlled(value, controlled)
    val mergedValues = if (controlledMode) value.orEmpty() else uncontrolledValues
    val mergedValueSet = remember(mergedValues) { mergedValues.toSet() }
    val safeMin = min?.coerceAtLeast(0)
    val safeMax = max?.coerceAtLeast(0)
    val checkboxDefaults = NativeThemeDefaults.componentDefaults.checkbox
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = checkboxDefaults?.size ?: NativeSize.Medium,
    )

    val groupState = remember(mergedValues, formFieldState, safeMin, safeMax, value, onUpdateValue) {
        NativeCheckboxGroupState(
            values = mergedValues,
            valueSet = mergedValueSet,
            disabled = formFieldState.disabled,
            size = formFieldState.size,
            min = safeMin,
            max = safeMax,
            update = { next, meta ->
                // Keep an uncontrolled shadow without overriding controlled rendering.
                uncontrolledValues = next
                onUpdateValue?.invoke(next, meta)
                formFieldState.triggerInput()
                formFieldState.triggerChange()
            },
        )
    }

    Box(modifier = modifier) {
        CompositionLocalProvider(LocalNativeCheckboxGroup provides groupState) {
            content()
        }
    }
}

@Composable
fun NativeCheckbox(
    checked: Any? = null,
    defaultChecked: Any = false,
    checkedValue: Any = true,
    uncheckedValue: Any = false,
    value: Any? = null,
    modifier: Modifier = Modifier,
    disabled: Boolean? = null,
    focusable: Boolean = true,
    indeterminate: Boolean = false,
    label: String? = null,
    size: NativeSize? = null,
    onUpdateChecked: ((Any) -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    controller: NativeCheckboxController? = null,
    style: NativeCheckboxStyle = NativeCheckboxStyle(),
    interactions: NativeCheckboxInteractions = NativeCheckboxInteractions(),
    content: (@Composable () -> Unit)? = null,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.checkbox
    val checkboxDefaults = NativeThemeDefaults.componentDefaults.checkbox
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = checkboxDefaults?.size ?: NativeSize.Medium,
    )
    val interactionSource = remember { MutableInteractionSource() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val hovered = if (supportsMouseHover) interactionSource.collectIsHoveredAsState().value else false
    val pressed by interactionSource.collectIsPressedAsState()
    var focused by remember { mutableStateOf(false) }
    var boxHovered by remember { mutableStateOf(false) }
    var markHovered by remember { mutableStateOf(false) }
    var labelHovered by remember { mutableStateOf(false) }
    val customizationDispatcher = remember {
        NativePartInteractionDispatcher(NativeCheckboxPart.Root)
    }
    val focusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    val groupState = LocalNativeCheckboxGroup.current
    val resolvedSize = groupState?.size ?: formFieldState.size
    val spec = nativeCheckboxSpec(resolvedSize)
    val inGroup = groupState != null && value != null
    val checkedByGroup = if (inGroup) groupState.contains(value) else false
    var uncontrolledChecked by remember { mutableStateOf(defaultChecked) }

    val mergedCheckedValue = if (inGroup) {
        if (checkedByGroup) checkedValue else uncheckedValue
    } else {
        checked ?: uncontrolledChecked
    }
    val checkedState = mergedCheckedValue == checkedValue
    val activeMark = checkedState || indeterminate

    val limitedByGroup = inGroup && !groupState.canToggle(checkedState)
    val effectiveDisabled = (disabled ?: groupState?.disabled ?: formFieldState.disabled) || limitedByGroup
    val interactive = !effectiveDisabled
    val hasCustomization = style != NativeCheckboxStyle() || interactions != NativeCheckboxInteractions()
    customizationDispatcher.enabled = hasCustomization && interactive
    customizationDispatcher.resolveInteractions = interactions::resolve
    val pressedPart = customizationDispatcher.pressedPart

    fun partState(part: NativeCheckboxPart, partHovered: Boolean): NativeCheckboxPartState {
        return nativeCheckboxPartState(
            part = part,
            disabled = effectiveDisabled,
            hovered = partHovered,
            pressed = if (part == NativeCheckboxPart.Root) pressed else pressedPart == part,
            focused = focused,
            checked = checkedState,
            indeterminate = indeterminate,
        )
    }

    @Composable
    fun Modifier.checkboxPart(
        part: NativeCheckboxPart,
        hovered: Boolean,
        onHoverChange: (Boolean) -> Unit,
    ): Modifier {
        val state = partState(part, hovered)
        val styleModifier = style.resolve(part)?.resolve(state) ?: Modifier
        val targetEnabled = style.resolve(part) != null || interactions.resolve(part) != null
        val inspected = if (part == NativeCheckboxPart.Root) this else {
            nativePartInspection(
                component = "NativeCheckbox",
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

    val controllerBinding = remember { NativeCheckboxControllerBinding() }
    controllerBinding.enabled = focusable && interactive
    controllerBinding.focusTarget = focusRequester::requestFocus
    controllerBinding.blurTarget = { focusManager.clearFocus(force = true) }
    val controllerActions = remember(controllerBinding) {
        NativeCheckboxControllerActions(
            focus = controllerBinding::focus,
            blur = controllerBinding::blur,
        )
    }
    DisposableEffect(controller, controllerActions) {
        controller?.install(controllerActions)
        onDispose {
            controller?.uninstall(controllerActions)
        }
    }

    fun toggle() {
        if (!interactive) return
        if (inGroup) {
            groupState.toggle(value, checkedState)
            return
        }
        val next = if (checkedState) uncheckedValue else checkedValue
        // Naive UI keeps the uncontrolled shadow current even while controlled.
        uncontrolledChecked = next
        onUpdateChecked?.invoke(next)
        onCheckedChange?.invoke(next == checkedValue)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    val boxBackground by animateColorAsState(
        targetValue = when {
            effectiveDisabled -> tokens.boxDisabled
            activeMark -> when {
                pressed -> tokens.boxChecked.pressed
                hovered -> tokens.boxChecked.hover
                else -> tokens.boxChecked.rest
            }
            else -> when {
                pressed -> tokens.box.pressed
                hovered -> tokens.box.hover
                else -> tokens.box.rest
            }
        },
        animationSpec = tween(motion.durationMid, easing = NativeCheckboxEasing),
        label = "nativeCheckboxBoxBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            effectiveDisabled -> tokens.borderDisabled
            activeMark -> when {
                pressed -> tokens.borderChecked.pressed
                hovered -> tokens.borderChecked.hover
                else -> tokens.borderChecked.rest
            }
            else -> when {
                pressed -> tokens.border.pressed
                focused -> tokens.borderChecked.rest
                hovered -> tokens.border.hover
                else -> tokens.border.rest
            }
        },
        animationSpec = tween(motion.durationMid, easing = NativeCheckboxEasing),
        label = "nativeCheckboxBorder",
    )
    val markColor by animateColorAsState(
        targetValue = if (effectiveDisabled) tokens.markDisabled else tokens.mark,
        animationSpec = tween(motion.durationMid, easing = NativeCheckboxEasing),
        label = "nativeCheckboxMark",
    )
    val labelColor by animateColorAsState(
        targetValue = if (effectiveDisabled) tokens.labelDisabled else tokens.label,
        animationSpec = tween(motion.durationMid, easing = NativeCheckboxEasing),
        label = "nativeCheckboxLabel",
    )
    val focusRingAlpha by animateFloatAsState(
        targetValue = if (focused && interactive && !pressed) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeCheckboxEasing),
        label = "nativeCheckboxFocusRingAlpha",
    )
    val markProgress by animateFloatAsState(
        targetValue = if (activeMark) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeCheckboxEasing),
        label = "nativeCheckboxMarkProgress",
    )

    NativeComponentInspection(
        component = "NativeCheckbox",
        modifier = modifier,
        state = partState(NativeCheckboxPart.Root, hovered).state,
        properties = nativeInspectionProperties(
            "checked" to nativeInspectionBoolean(checkedState),
            "indeterminate" to nativeInspectionBoolean(indeterminate),
            "size" to nativeInspectionChoice(resolvedSize),
        ),
    ) { inspectedModifier ->
    Row(
        modifier = inspectedModifier
            .checkboxPart(NativeCheckboxPart.Root, hovered) {}
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(customizationDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(customizationDispatcher, customizationScope, touchSlop)
                } else {
                    Modifier
                },
            )
            .then(
                if (supportsMouseHover) {
                    Modifier.pointerHoverIcon(nativeClickablePointerIcon(interactive))
                } else {
                    Modifier
                },
            )
            .onFocusChanged {
                val nextFocused = it.hasFocus
                if (focused != nextFocused) {
                    focused = nextFocused
                    interactions.root?.onFocusChange?.invoke(nextFocused)
                }
            }
            .onPreviewKeyEvent { event ->
                if (!interactive || !focusable) return@onPreviewKeyEvent false
                when {
                    event.type == KeyEventType.KeyDown && event.key == Key.Spacebar -> true
                    event.type == KeyEventType.KeyUp && (event.key == Key.Spacebar || event.key == Key.Enter) -> {
                        if (hasCustomization) {
                            customizationDispatcher.performClick(NativeCheckboxPart.Root, ::toggle)
                        } else {
                            toggle()
                        }
                        true
                    }
                    else -> false
                }
            }
            .focusRequester(focusRequester)
            .focusProperties { canFocus = focusable && interactive }
            .triStateToggleable(
                state = nativeCheckboxToggleableState(checkedState, indeterminate),
                enabled = interactive,
                role = Role.Checkbox,
                indication = null,
                interactionSource = interactionSource,
                onClick = {
                    if (hasCustomization) {
                        customizationDispatcher.performClick(NativeCheckboxPart.Root, ::toggle)
                    } else {
                        toggle()
                    }
                },
            )
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(spec.boxSize)
                .checkboxPart(NativeCheckboxPart.Box, boxHovered) { boxHovered = it },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(spec.boxSize)
                    .background(boxBackground, RoundedCornerShape(3.dp))
                    .border(1.dp, borderColor, RoundedCornerShape(3.dp)),
            )
            if (focusRingAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .size(spec.boxSize + 5.dp)
                        .border(
                            width = 2.dp,
                            color = tokens.focusRing.copy(alpha = tokens.focusRing.alpha * focusRingAlpha),
                            shape = RoundedCornerShape(4.dp),
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .size(spec.boxSize - 3.dp)
                    .checkboxPart(NativeCheckboxPart.Mark, markHovered) { markHovered = it }
                    .drawWithCache {
                        val cacheSize = this.size
                        val checkPath = Path().apply {
                            moveTo(cacheSize.width * 0.2f, cacheSize.height * 0.54f)
                            lineTo(cacheSize.width * 0.44f, cacheSize.height * 0.74f)
                            lineTo(cacheSize.width * 0.8f, cacheSize.height * 0.3f)
                        }
                        val checkSegment = Path()
                        val checkMeasure = PathMeasure().apply {
                            setPath(checkPath, false)
                        }
                        val lineStart = Offset(cacheSize.width * 0.24f, cacheSize.height / 2f)
                        val lineEnd = Offset(cacheSize.width * 0.76f, cacheSize.height / 2f)
                        val markStroke = Stroke(
                            width = spec.iconStroke,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        )

                        onDrawBehind {
                            if (markProgress <= 0f) return@onDrawBehind
                            if (indeterminate) {
                                drawLine(
                                    color = markColor,
                                    start = lineStart,
                                    end = lineEnd,
                                    strokeWidth = spec.iconStroke,
                                    cap = StrokeCap.Round,
                                    alpha = markProgress,
                                )
                                return@onDrawBehind
                            }

                            checkSegment.reset()
                            checkMeasure.getSegment(
                                startDistance = 0f,
                                stopDistance = checkMeasure.length * markProgress.coerceIn(0f, 1f),
                                destination = checkSegment,
                                startWithMoveTo = true,
                            )
                            drawPath(
                                path = checkSegment,
                                color = markColor,
                                style = markStroke,
                                alpha = markProgress,
                            )
                        }
                    },
            )
        }

        if (label != null || content != null) {
            Box(
                modifier = Modifier
                    .widthIn(min = 1.dp)
                    .checkboxPart(NativeCheckboxPart.Label, labelHovered) { labelHovered = it },
                contentAlignment = Alignment.CenterStart,
            ) {
                if (content != null) {
                    content()
                } else if (label != null) {
                    Text(
                        text = label,
                        color = labelColor,
                        fontSize = spec.labelSizeSp.sp,
                        fontWeight = FontWeight.Normal,
                    )
                }
            }
        }
    }
    }
}

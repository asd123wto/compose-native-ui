package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.*
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.max

private val NativeSwitchEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeSwitchContentVerticalOffset = (-2).dp

/** Stable public anatomy exposed by [NativeSwitch]. */
enum class NativeSwitchPart {
    Root,
    Rail,
    Thumb,
    Icon,
    CheckedContent,
    UncheckedContent,
}

/** Switch-specific part state. */
@Stable
data class NativeSwitchPartState(
    val part: NativeSwitchPart,
    val state: NativePartState,
    val checked: Boolean,
) {
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val loading: Boolean get() = state.loading
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
}

/** Resolves a Switch part modifier from the current state. */
@Stable
fun interface NativeSwitchPartStyle {
    @Composable
    fun resolve(state: NativeSwitchPartState): Modifier
}

/** Per-instance visual overrides for Switch's public anatomy. */
@Immutable
data class NativeSwitchStyle(
    val root: NativeSwitchPartStyle? = null,
    val rail: NativeSwitchPartStyle? = null,
    val thumb: NativeSwitchPartStyle? = null,
    val icon: NativeSwitchPartStyle? = null,
    val checkedContent: NativeSwitchPartStyle? = null,
    val uncheckedContent: NativeSwitchPartStyle? = null,
)

/** Semantic handlers for Switch's public anatomy. */
@Immutable
data class NativeSwitchInteractions(
    val root: NativeInteractions? = null,
    val rail: NativeInteractions? = null,
    val thumb: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
    val checkedContent: NativeInteractions? = null,
    val uncheckedContent: NativeInteractions? = null,
)

internal fun NativeSwitchStyle.resolve(part: NativeSwitchPart): NativeSwitchPartStyle? = when (part) {
    NativeSwitchPart.Root -> root
    NativeSwitchPart.Rail -> rail
    NativeSwitchPart.Thumb -> thumb
    NativeSwitchPart.Icon -> icon
    NativeSwitchPart.CheckedContent -> checkedContent
    NativeSwitchPart.UncheckedContent -> uncheckedContent
}

internal fun NativeSwitchInteractions.resolve(part: NativeSwitchPart): NativeInteractions? = when (part) {
    NativeSwitchPart.Root -> root
    NativeSwitchPart.Rail -> rail
    NativeSwitchPart.Thumb -> thumb
    NativeSwitchPart.Icon -> icon
    NativeSwitchPart.CheckedContent -> checkedContent
    NativeSwitchPart.UncheckedContent -> uncheckedContent
}

internal fun nativeSwitchPartState(
    part: NativeSwitchPart,
    disabled: Boolean,
    loading: Boolean,
    hovered: Boolean,
    pressed: Boolean,
    focused: Boolean,
    checked: Boolean,
): NativeSwitchPartState = NativeSwitchPartState(
    part = part,
    state = NativePartState(
        enabled = !disabled && !loading,
        disabled = disabled,
        loading = loading,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = checked,
    ),
    checked = checked,
)

internal fun dispatchNativeSwitchOperation(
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

internal fun nativeSwitchIsControlled(value: Any?, controlled: Boolean): Boolean {
    return controlled || value != null
}

internal fun nativeSwitchNextValue(
    checked: Boolean,
    checkedValue: Any,
    uncheckedValue: Any,
): Any = if (checked) uncheckedValue else checkedValue

/**
 * @author ltty
 */
enum class NativeSwitchSize {
    Small,
    Medium,
    Large,
}

/**
 * @author ltty
 */
data class NativeSwitchRailInfo(
    val focused: Boolean,
    val checked: Boolean,
)

/**
 * @author ltty
 */
data class NativeSwitchRailStyle(
    val background: Color? = null,
    val border: Color? = null,
    val focusRing: Color? = null,
    val checkedTextColor: Color? = null,
    val uncheckedTextColor: Color? = null,
)

/**
 * @author ltty
 */
data class NativeSwitchSpinProps(
    val strokeWidth: Float = 1.8f,
    val color: Color? = null,
    val scale: Float = 1f,
    val radius: Dp = 5.5.dp,
)

private data class NativeSwitchSpec(
    val width: Dp,
    val height: Dp,
    val knobSize: Dp,
    val knobPressedWidth: Dp,
    val inset: Dp,
    val textSizeSp: Int,
)

private fun nativeSwitchSpec(size: NativeSwitchSize): NativeSwitchSpec {
    return when (size) {
        NativeSwitchSize.Small -> NativeSwitchSpec(
            width = 32.dp,
            height = 18.dp,
            knobSize = 14.dp,
            knobPressedWidth = 20.dp,
            inset = 2.dp,
            textSizeSp = 14,
        )

        NativeSwitchSize.Medium -> NativeSwitchSpec(
            width = 40.dp,
            height = 22.dp,
            knobSize = 18.dp,
            knobPressedWidth = 24.dp,
            inset = 2.dp,
            textSizeSp = 14,
        )

        NativeSwitchSize.Large -> NativeSwitchSpec(
            width = 48.dp,
            height = 26.dp,
            knobSize = 22.dp,
            knobPressedWidth = 28.dp,
            inset = 3.dp,
            textSizeSp = 14,
        )
    }
}

private fun nativeSwitchSizeFromNativeSize(size: NativeSize): NativeSwitchSize {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> NativeSwitchSize.Small
        NativeSize.Medium -> NativeSwitchSize.Medium
        NativeSize.Large -> NativeSwitchSize.Large
    }
}

@Composable
fun NativeSwitch(
    value: Any? = null,
    onValueChange: ((Any) -> Unit)? = null,
    modifier: Modifier = Modifier,
    defaultValue: Any = false,
    controlled: Boolean = false,
    checkedValue: Any = true,
    uncheckedValue: Any = false,
    disabled: Boolean? = null,
    loading: Boolean = false,
    size: NativeSwitchSize? = null,
    round: Boolean = true,
    rubberBand: Boolean = true,
    railStyle: ((NativeSwitchRailInfo) -> NativeSwitchRailStyle)? = null,
    spinProps: NativeSwitchSpinProps = NativeSwitchSpinProps(),
    checkedContent: (@Composable () -> Unit)? = null,
    uncheckedContent: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    checkedIcon: (@Composable () -> Unit)? = null,
    uncheckedIcon: (@Composable () -> Unit)? = null,
    onUpdateValue: ((Any) -> Unit)? = null,
    style: NativeSwitchStyle = NativeSwitchStyle(),
    interactions: NativeSwitchInteractions = NativeSwitchInteractions(),
) {
    val density = LocalDensity.current
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val motion = NativeThemeDefaults.motion
    val metrics = NativeThemeDefaults.metrics
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val tokens = NativeThemeDefaults.semantic.switch
    val switchDefaults = NativeThemeDefaults.componentDefaults.switch
    val formFieldState = rememberNativeFormFieldState(
        size = null,
        disabled = disabled,
        status = null,
        defaultSize = switchDefaults?.size ?: NativeSize.Medium,
    )
    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = size ?: nativeSwitchSizeFromNativeSize(formFieldState.size)
    val spec = nativeSwitchSpec(resolvedSize)
    var pressedByMouse by remember { mutableStateOf(false) }
    var pressedByKey by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    var rootHovered by remember { mutableStateOf(false) }
    var railHovered by remember { mutableStateOf(false) }
    var thumbHovered by remember { mutableStateOf(false) }
    var iconHovered by remember { mutableStateOf(false) }
    var checkedContentHovered by remember { mutableStateOf(false) }
    var uncheckedContentHovered by remember { mutableStateOf(false) }
    val customizationDispatcher = remember {
        NativePartInteractionDispatcher(NativeSwitchPart.Root)
    }
    var focusInitialized by remember { mutableStateOf(false) }
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }

    val controlledMode = nativeSwitchIsControlled(value, controlled)
    val mergedValue = if (controlledMode) value else uncontrolledValue
    val checked = mergedValue == checkedValue
    val interactive = !resolvedDisabled && !loading
    val pressed = interactive && (pressedByMouse || pressedByKey)
    val hasCustomization = style != NativeSwitchStyle() || interactions != NativeSwitchInteractions()
    customizationDispatcher.enabled = hasCustomization && interactive
    customizationDispatcher.resolveInteractions = interactions::resolve
    val pressedPart = customizationDispatcher.pressedPart

    fun partState(part: NativeSwitchPart, hovered: Boolean): NativeSwitchPartState {
        return nativeSwitchPartState(
            part = part,
            disabled = resolvedDisabled,
            loading = loading,
            hovered = hovered,
            pressed = if (part == NativeSwitchPart.Root) pressed else pressedPart == part,
            focused = focused,
            checked = checked,
        )
    }

    @Composable
    fun Modifier.switchPart(
        part: NativeSwitchPart,
        hovered: Boolean,
        onHoverChange: (Boolean) -> Unit,
    ): Modifier {
        val state = partState(part, hovered)
        val styleModifier = style.resolve(part)?.resolve(state) ?: Modifier
        val targetEnabled = style.resolve(part) != null || interactions.resolve(part) != null
        val inspected = if (part == NativeSwitchPart.Root) this else {
            nativePartInspection(
                component = "NativeSwitch",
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
    val railStyleUnchecked = railStyle?.invoke(NativeSwitchRailInfo(focused = focused, checked = false))
    val railStyleChecked = railStyle?.invoke(NativeSwitchRailInfo(focused = focused, checked = true))

    fun updateValue(next: Any) {
        uncontrolledValue = next
        if (next == mergedValue) return
        onValueChange?.invoke(next)
        onUpdateValue?.invoke(next)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun toggle() {
        updateValue(nativeSwitchNextValue(checked, checkedValue, uncheckedValue))
    }

    fun activate() {
        if (hasCustomization) {
            customizationDispatcher.performClick(NativeSwitchPart.Root, ::toggle)
        } else {
            toggle()
        }
    }

    val railBackground by animateColorAsState(
        targetValue = if (checked) {
            railStyleChecked?.background ?: tokens.railActive.rest
        } else {
            railStyleUnchecked?.background ?: tokens.rail.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
        label = "nativeSwitchRailBackground",
    )
    val railBorder by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> tokens.railBorderDisabled
            checked -> railStyleChecked?.border ?: tokens.railBorderActive
            else -> railStyleUnchecked?.border ?: tokens.railBorder
        },
        animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
        label = "nativeSwitchRailBorder",
    )
    val focusRingAlpha by animateFloatAsState(
        targetValue = if (focused && !resolvedDisabled) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeSwitchEasing),
        label = "nativeSwitchFocusAlpha",
    )

    val checkedTextColor = when {
        resolvedDisabled -> tokens.textDisabled
        railStyleChecked?.checkedTextColor != null -> railStyleChecked.checkedTextColor
        else -> tokens.textActive
    }
    val uncheckedTextColor = when {
        resolvedDisabled -> tokens.textDisabled
        railStyleUnchecked?.uncheckedTextColor != null -> railStyleUnchecked.uncheckedTextColor
        else -> tokens.text
    }
    val trackShape = RoundedCornerShape(if (round) 999.dp else metrics.radiusSmall)
    val knobShape = RoundedCornerShape(if (round) 999.dp else metrics.radiusSmall)
    val focusBaseColor = (if (checked) railStyleChecked?.focusRing else railStyleUnchecked?.focusRing)
        ?: tokens.focusRing
    val focusColor = focusBaseColor.copy(alpha = focusBaseColor.alpha * focusRingAlpha)
    val railOpacity = if (resolvedDisabled) 0.5f else 1f
    val buttonColor = tokens.button
    val buttonIconColor = if (resolvedDisabled) tokens.textDisabled else tokens.buttonIcon
    val spinnerColor = spinProps.color ?: if (resolvedDisabled) tokens.textDisabled else tokens.loading

    val defaultRailWidthPx = with(density) { spec.width.roundToPx() }
    val fixedRailHeightPx = with(density) { spec.height.roundToPx() }
    val iconSize = spec.knobSize - 4.dp
    val iconTextSize = iconSize.value.coerceAtLeast(10f).sp

    NativeComponentInspection(
        component = "NativeSwitch",
        modifier = modifier,
        state = partState(NativeSwitchPart.Root, rootHovered).state,
        properties = nativeInspectionProperties(
            "checked" to nativeInspectionBoolean(checked),
            "loading" to nativeInspectionBoolean(loading),
            "controlled" to nativeInspectionBoolean(controlledMode),
            "size" to nativeInspectionChoice(resolvedSize),
        ),
    ) { inspectedModifier ->
    SubcomposeLayout(
        modifier = inspectedModifier
            .switchPart(NativeSwitchPart.Root, rootHovered) { rootHovered = it }
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(customizationDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(customizationDispatcher, customizationScope, touchSlop)
                } else {
                    Modifier
                },
            )
            .height(spec.height)
            .then(
                if (supportsMouseHover) Modifier.pointerHoverIcon(nativeClickablePointerIcon(interactive))
                else Modifier,
            )
            .semantics {
                role = Role.Switch
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                if (!interactive) disabled()
                onClick {
                    if (!interactive) return@onClick false
                    activate()
                    true
                }
            }
            .onFocusChanged {
                val nextFocused = it.hasFocus
                if (focused == nextFocused) return@onFocusChanged
                focused = nextFocused
                if (!nextFocused) {
                    pressedByMouse = false
                    pressedByKey = false
                }
                if (focusInitialized) {
                    if (nextFocused) formFieldState.triggerFocus() else formFieldState.triggerBlur()
                } else {
                    focusInitialized = true
                }
                interactions.root?.onFocusChange?.invoke(nextFocused)
            }
            .onPreviewKeyEvent { event ->
                if (!interactive) return@onPreviewKeyEvent false
                when {
                    event.type == KeyEventType.KeyDown && event.key == Key.Spacebar -> {
                        pressedByKey = true
                        true
                    }

                    event.type == KeyEventType.KeyUp && event.key == Key.Spacebar -> {
                        activate()
                        pressedByKey = false
                        true
                    }

                    else -> false
                }
            }
            .focusable(enabled = !resolvedDisabled)
            .then(
                if (interactive) {
                    Modifier.pointerInput(checked, checkedValue, uncheckedValue) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            pressedByMouse = true
                            val up = waitForUpOrCancellation()
                            if (up != null) {
                                activate()
                            }
                            pressedByMouse = false
                        }
                    }
                } else {
                    Modifier
                }
            ),
    ) { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val sidePlaceholderWidth = spec.height * 1.75f
        val baseKnobSizePx = with(density) { spec.knobSize.roundToPx() }
        val knobDrivenMinTrackPx = with(density) { (spec.inset * 2f).roundToPx() } + baseKnobSizePx
        val contentPadding = spec.height * 1.25f - spec.inset
        val checkedMeasureWidth = if (checkedContent != null) {
            subcompose("switch-measure-checked") {
                ProvideTextStyle(TextStyle(fontSize = spec.textSizeSp.sp, lineHeight = spec.textSizeSp.sp)) {
                    Row {
                        Box(modifier = Modifier.width(sidePlaceholderWidth))
                        checkedContent()
                    }
                }
            }.maxOfOrNull { it.measure(loose).width } ?: 0
        } else {
            0
        }
        val uncheckedMeasureWidth = if (uncheckedContent != null) {
            subcompose("switch-measure-unchecked") {
                ProvideTextStyle(TextStyle(fontSize = spec.textSizeSp.sp, lineHeight = spec.textSizeSp.sp)) {
                    Row {
                        Box(modifier = Modifier.width(sidePlaceholderWidth))
                        uncheckedContent()
                    }
                }
            }.maxOfOrNull { it.measure(loose).width } ?: 0
        } else {
            0
        }
        val knobBaseWidthPx = baseKnobSizePx

        val contentRailWidthPx = max(checkedMeasureWidth, uncheckedMeasureWidth)
        val resolvedTrackWidthPx = max(defaultRailWidthPx, max(contentRailWidthPx, knobDrivenMinTrackPx))
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val resolvedTrackHeightPx = fixedRailHeightPx.coerceIn(constraints.minHeight, constraints.maxHeight)

        val placeables = subcompose("switch-main") {
            val resolvedTrackWidthDp = with(density) { resolvedTrackWidthPx.toDp() }
            val knobBaseWidthDp = with(density) { knobBaseWidthPx.toDp() }
            val knobPressedActive =
                pressed &&
                    rubberBand &&
                    icon == null &&
                    checkedIcon == null &&
                    uncheckedIcon == null
            val knobPressedWidthDp = spec.knobPressedWidth.coerceAtLeast(knobBaseWidthDp)
            val knobTargetWidth = if (knobPressedActive) knobPressedWidthDp else knobBaseWidthDp
            val knobTargetLeft = when {
                checked && knobPressedActive -> {
                    (resolvedTrackWidthDp - spec.inset - knobPressedWidthDp).coerceAtLeast(spec.inset)
                }

                checked -> {
                    (resolvedTrackWidthDp - spec.inset - knobBaseWidthDp).coerceAtLeast(spec.inset)
                }

                else -> spec.inset
            }
            val knobWidth by animateDpAsState(
                targetValue = knobTargetWidth,
                animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
                label = "nativeSwitchKnobWidth",
            )
            val knobOffset by animateDpAsState(
                targetValue = knobTargetLeft,
                animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
                label = "nativeSwitchKnobOffset",
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(railOpacity)
                    .clip(trackShape)
                    .switchPart(NativeSwitchPart.Rail, railHovered) { railHovered = it },
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(railBackground),
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(1.dp, railBorder, trackShape),
                )

                if (focusRingAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(1.dp, focusColor, trackShape),
                    )
                }

                if (checkedContent != null || uncheckedContent != null) {
                    if (uncheckedContent != null) {
                        CompositionLocalProvider(LocalContentColor provides uncheckedTextColor) {
                            ProvideTextStyle(
                                TextStyle(
                                    color = uncheckedTextColor,
                                    fontSize = spec.textSizeSp.sp,
                                    lineHeight = spec.textSizeSp.sp,
                                ),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = knobOffset, y = NativeSwitchContentVerticalOffset)
                                        .width(resolvedTrackWidthDp)
                                        .height(spec.knobSize)
                                        .padding(start = contentPadding)
                                        .switchPart(
                                            NativeSwitchPart.UncheckedContent,
                                            uncheckedContentHovered,
                                        ) { uncheckedContentHovered = it },
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    uncheckedContent()
                                }
                            }
                        }
                    }
                    if (checkedContent != null) {
                        val checkedContentOffset = knobOffset + knobWidth - resolvedTrackWidthDp
                        CompositionLocalProvider(LocalContentColor provides checkedTextColor) {
                            ProvideTextStyle(
                                TextStyle(
                                    color = checkedTextColor,
                                    fontSize = spec.textSizeSp.sp,
                                    lineHeight = spec.textSizeSp.sp,
                                ),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = checkedContentOffset, y = NativeSwitchContentVerticalOffset)
                                        .width(resolvedTrackWidthDp)
                                        .height(spec.knobSize)
                                        .padding(end = contentPadding)
                                        .switchPart(
                                            NativeSwitchPart.CheckedContent,
                                            checkedContentHovered,
                                        ) { checkedContentHovered = it },
                                    contentAlignment = Alignment.CenterEnd,
                                ) {
                                    checkedContent()
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .offset(x = knobOffset)
                        .width(knobWidth)
                        .height(spec.knobSize)
                        .shadow(1.dp, knobShape, clip = false)
                        .background(buttonColor, knobShape)
                        .switchPart(NativeSwitchPart.Thumb, thumbHovered) { thumbHovered = it },
                    contentAlignment = Alignment.Center,
                ) {
                    if (loading) {
                        NativeSwitchSpinner(
                            color = spinnerColor,
                            strokeWidth = spinProps.strokeWidth,
                            scale = spinProps.scale,
                            radius = spinProps.radius,
                            defaultSize = spec.knobSize - 4.dp,
                            defaultStrokeWidth = iconSize.value * 0.10f,
                        )
                    } else {
                        val iconSlot = when {
                            checked && checkedIcon != null -> checkedIcon
                            !checked && uncheckedIcon != null -> uncheckedIcon
                            else -> icon
                        }
                        if (iconSlot != null) {
                            CompositionLocalProvider(LocalContentColor provides buttonIconColor) {
                                ProvideTextStyle(
                                    TextStyle(
                                        fontSize = iconTextSize,
                                        lineHeight = spec.knobSize.value.sp,
                                    ),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .switchPart(NativeSwitchPart.Icon, iconHovered) { iconHovered = it },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        iconSlot()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }.map {
            it.measure(
                androidx.compose.ui.unit.Constraints.fixed(
                    resolvedTrackWidthPx,
                    resolvedTrackHeightPx,
                ),
            )
        }

        layout(resolvedTrackWidthPx, resolvedTrackHeightPx) {
            placeables.forEach { it.place(0, 0) }
        }
    }
    }
}

@Composable
private fun NativeSwitchSpinner(
    color: Color,
    strokeWidth: Float,
    scale: Float,
    radius: Dp,
    defaultSize: Dp,
    defaultStrokeWidth: Float,
) {
    val motion = NativeThemeDefaults.motion
    val defaultSpinProps = NativeSwitchSpinProps()
    val usesDefaultRadius = radius == defaultSpinProps.radius
    val usesDefaultStrokeWidth = strokeWidth == defaultSpinProps.strokeWidth
    NativeLoadingSpinner(
        size = if (usesDefaultRadius) defaultSize else (radius * 2f).coerceAtLeast(8.dp),
        color = color,
        strokeWidth = if (usesDefaultStrokeWidth) defaultStrokeWidth else strokeWidth,
        scale = scale,
        sweepAngle = 300f,
        durationMillis = motion.durationSlow,
        trackAlpha = 0f,
    )
}

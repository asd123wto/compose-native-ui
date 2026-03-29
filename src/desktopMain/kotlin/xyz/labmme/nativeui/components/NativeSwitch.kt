package xyz.labmme.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlin.math.max
import xyz.labmme.nativeui.theme.NativeThemeDefaults

private val NativeSwitchEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private fun autoContrastTextColor(background: Color): Color {
    return if (background.luminance() >= 0.54f) Color(0xFF1F2225) else Color.White
}

enum class NativeSwitchSize {
    Small,
    Medium,
    Large,
}

data class NativeSwitchRailInfo(
    val focused: Boolean,
    val checked: Boolean,
)

data class NativeSwitchRailStyle(
    val background: Color? = null,
    val border: Color? = null,
    val focusRing: Color? = null,
    val checkedTextColor: Color? = null,
    val uncheckedTextColor: Color? = null,
)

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
    val inset: Dp,
    val contentPadding: Dp,
    val textSizeSp: Int,
    val rubberBandExtra: Dp,
)

private fun nativeSwitchSpec(size: NativeSwitchSize): NativeSwitchSpec {
    return when (size) {
        NativeSwitchSize.Small -> NativeSwitchSpec(
            width = 40.dp,
            height = 22.dp,
            knobSize = 18.dp,
            inset = 2.dp,
            contentPadding = 4.dp,
            textSizeSp = 10,
            rubberBandExtra = 3.dp,
        )

        NativeSwitchSize.Medium -> NativeSwitchSpec(
            width = 46.dp,
            height = 24.dp,
            knobSize = 20.dp,
            inset = 2.dp,
            contentPadding = 5.dp,
            textSizeSp = 11,
            rubberBandExtra = 4.dp,
        )

        NativeSwitchSize.Large -> NativeSwitchSpec(
            width = 52.dp,
            height = 28.dp,
            knobSize = 24.dp,
            inset = 3.dp,
            contentPadding = 6.dp,
            textSizeSp = 12,
            rubberBandExtra = 4.dp,
        )
    }
}

@Composable
fun NativeSwitch(
    value: Any? = null,
    onValueChange: ((Any) -> Unit)? = null,
    modifier: Modifier = Modifier,
    defaultValue: Any = false,
    checkedValue: Any = true,
    uncheckedValue: Any = false,
    disabled: Boolean = false,
    loading: Boolean = false,
    size: NativeSwitchSize = NativeSwitchSize.Medium,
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
) {
    val density = LocalDensity.current
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.switch
    val spec = nativeSwitchSpec(size)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressedByMouse by interactionSource.collectIsPressedAsState()
    var pressedByKey by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }

    val mergedValue = value ?: uncontrolledValue
    val checked = mergedValue == checkedValue
    val interactive = !disabled && !loading
    val pressed = interactive && (pressedByMouse || pressedByKey)
    val railStyleUnchecked = railStyle?.invoke(NativeSwitchRailInfo(focused = focused, checked = false))
    val railStyleChecked = railStyle?.invoke(NativeSwitchRailInfo(focused = focused, checked = true))

    fun updateValue(next: Any) {
        if (value == null) uncontrolledValue = next
        onValueChange?.invoke(next)
        onUpdateValue?.invoke(next)
    }

    val railInactiveColor by animateColorAsState(
        targetValue = railStyleUnchecked?.background ?: when {
            disabled -> tokens.railDisabled
            pressed -> tokens.rail.pressed
            hovered -> tokens.rail.hover
            else -> tokens.rail.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
        label = "nativeSwitchRailInactive",
    )
    val railActiveColor by animateColorAsState(
        targetValue = railStyleChecked?.background ?: when {
            disabled -> tokens.railDisabled
            pressed -> tokens.railActive.pressed
            hovered -> tokens.railActive.hover
            else -> tokens.railActive.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
        label = "nativeSwitchRailActive",
    )
    val railBorder by animateColorAsState(
        targetValue = when {
            disabled -> tokens.railBorderDisabled
            checked -> railStyleChecked?.border ?: tokens.railBorderActive
            else -> railStyleUnchecked?.border ?: tokens.railBorder
        },
        animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
        label = "nativeSwitchRailBorder",
    )
    val focusRingAlpha by animateFloatAsState(
        targetValue = if (focused && !disabled) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeSwitchEasing),
        label = "nativeSwitchFocusAlpha",
    )
    val activeRailProgress by animateFloatAsState(
        targetValue = if (checked) 0f else -1f,
        animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
        label = "nativeSwitchRailProgress",
    )
    val checkedTextAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
        label = "nativeSwitchCheckedTextAlpha",
    )
    val uncheckedTextAlpha by animateFloatAsState(
        targetValue = if (checked) 0f else 1f,
        animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
        label = "nativeSwitchUncheckedTextAlpha",
    )

    val checkedTextColor = when {
        disabled -> tokens.textDisabled
        railStyleChecked?.checkedTextColor != null -> railStyleChecked.checkedTextColor
        railStyleChecked?.background != null -> autoContrastTextColor(railStyleChecked.background)
        else -> tokens.textActive
    }
    val uncheckedTextColor = when {
        disabled -> tokens.textDisabled
        railStyleUnchecked?.uncheckedTextColor != null -> railStyleUnchecked.uncheckedTextColor
        railStyleUnchecked?.background != null -> autoContrastTextColor(railStyleUnchecked.background)
        else -> tokens.text
    }
    val trackShape = RoundedCornerShape(if (round) 999.dp else 6.dp)
    val knobShape = RoundedCornerShape(if (round) 999.dp else 5.dp)
    val focusBaseColor = (if (checked) railStyleChecked?.focusRing else railStyleUnchecked?.focusRing)
        ?: tokens.focusRing
    val focusColor = focusBaseColor.copy(alpha = focusRingAlpha)
    val buttonColor = if (disabled) tokens.buttonDisabled else tokens.button
    val buttonIconColor = if (disabled) tokens.textDisabled else tokens.buttonIcon
    val spinnerColor = spinProps.color ?: if (disabled) tokens.textDisabled else tokens.loading

    val defaultRailWidthPx = with(density) { spec.width.roundToPx() }
    val fixedRailHeightPx = with(density) { spec.height.roundToPx() }
    val iconTextSize = (spec.knobSize.value * 0.54f).sp

    SubcomposeLayout(
        modifier = modifier
            .height(spec.height)
            .pointerHoverIcon(if (interactive) PointerIcon.Hand else PointerIcon.Default)
            .semantics { role = Role.Switch }
            .onFocusChanged {
                focused = it.hasFocus
                if (!it.hasFocus) pressedByKey = false
            }
            .onPreviewKeyEvent { event ->
                if (!interactive) return@onPreviewKeyEvent false
                when {
                    event.type == KeyEventType.KeyDown && (event.key == Key.Spacebar || event.key == Key.Enter) -> {
                        pressedByKey = true
                        true
                    }

                    event.type == KeyEventType.KeyUp && (event.key == Key.Spacebar || event.key == Key.Enter) -> {
                        pressedByKey = false
                        updateValue(if (checked) uncheckedValue else checkedValue)
                        true
                    }

                    else -> false
                }
            }
            .focusable(enabled = !disabled)
            .clickable(
                enabled = interactive,
                indication = null,
                interactionSource = interactionSource,
            ) {
                updateValue(if (checked) uncheckedValue else checkedValue)
            },
    ) { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val sidePlaceholderWidth = spec.knobSize + spec.inset + spec.contentPadding
        val iconHorizontalPadding = 6.dp
        val baseKnobSizePx = with(density) { spec.knobSize.roundToPx() }
        val knobDrivenMinTrackPx = with(density) { (spec.inset * 2f).roundToPx() } + baseKnobSizePx
        val checkedMeasureWidth = if (checkedContent != null) {
            subcompose("switch-measure-checked") {
                ProvideTextStyle(TextStyle(fontSize = spec.textSizeSp.sp)) {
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
                ProvideTextStyle(TextStyle(fontSize = spec.textSizeSp.sp)) {
                    Row {
                        Box(modifier = Modifier.width(sidePlaceholderWidth))
                        uncheckedContent()
                    }
                }
            }.maxOfOrNull { it.measure(loose).width } ?: 0
        } else {
            0
        }
        val iconMeasureWidth = if (icon != null || checkedIcon != null || uncheckedIcon != null) {
            subcompose("switch-measure-icons") {
                CompositionLocalProvider(LocalContentColor provides buttonIconColor) {
                    ProvideTextStyle(TextStyle(fontSize = iconTextSize, lineHeight = iconTextSize)) {
                        Column {
                            if (icon != null) Box { icon() }
                            if (checkedIcon != null) Box { checkedIcon() }
                            if (uncheckedIcon != null) Box { uncheckedIcon() }
                        }
                    }
                }
            }.maxOfOrNull { it.measure(loose).width } ?: 0
        } else {
            0
        }
        val knobBaseWidthPx = max(
            baseKnobSizePx,
            iconMeasureWidth + with(density) { iconHorizontalPadding.roundToPx() },
        )

        val contentRailWidthPx = max(checkedMeasureWidth, uncheckedMeasureWidth)
        val resolvedTrackWidthPx = max(defaultRailWidthPx, max(contentRailWidthPx, knobDrivenMinTrackPx))
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val resolvedTrackHeightPx = fixedRailHeightPx.coerceIn(constraints.minHeight, constraints.maxHeight)

        val placeables = subcompose("switch-main") {
            val resolvedTrackWidthDp = with(density) { resolvedTrackWidthPx.toDp() }
            val knobBaseWidthDp = with(density) { knobBaseWidthPx.toDp() }
            val knobWidth by animateDpAsState(
                targetValue = knobBaseWidthDp + if (pressed && rubberBand) spec.rubberBandExtra else 0.dp,
                animationSpec = tween(motion.durationFast, easing = NativeSwitchEasing),
                label = "nativeSwitchKnobWidth",
            )
            val knobOffset by animateDpAsState(
                targetValue = if (checked) {
                    (resolvedTrackWidthDp - spec.inset - knobWidth).coerceAtLeast(spec.inset)
                } else {
                    spec.inset
                },
                animationSpec = tween(motion.durationMid, easing = NativeSwitchEasing),
                label = "nativeSwitchKnobOffset",
            )
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(trackShape)
                        .background(railInactiveColor),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset {
                                IntOffset(
                                    x = (activeRailProgress * resolvedTrackWidthPx).roundToInt(),
                                    y = 0,
                                )
                            }
                            .background(railActiveColor),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(1.dp, railBorder, trackShape),
                )

                if (focusRingAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(2.dp, focusColor, trackShape),
                    )
                }

                if (checkedContent != null || uncheckedContent != null) {
                    val sidePadding = spec.knobSize + spec.inset + spec.contentPadding
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = sidePadding),
                    ) {
                        if (uncheckedContent != null) {
                            CompositionLocalProvider(LocalContentColor provides uncheckedTextColor) {
                                ProvideTextStyle(TextStyle(fontSize = spec.textSizeSp.sp)) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .alpha(uncheckedTextAlpha),
                                    ) {
                                        uncheckedContent()
                                    }
                                }
                            }
                        }
                        if (checkedContent != null) {
                            CompositionLocalProvider(LocalContentColor provides checkedTextColor) {
                                ProvideTextStyle(TextStyle(fontSize = spec.textSizeSp.sp)) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .alpha(checkedTextAlpha),
                                    ) {
                                        checkedContent()
                                    }
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(start = knobOffset)
                        .width(knobWidth)
                        .height(spec.knobSize)
                        .background(buttonColor, knobShape)
                        .border(1.dp, tokens.buttonBorder, knobShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (loading) {
                        NativeSwitchSpinner(
                            color = spinnerColor,
                            strokeWidth = spinProps.strokeWidth,
                            scale = spinProps.scale,
                            radius = spinProps.radius,
                        )
                    } else {
                        val iconSlot = when {
                            checked && checkedIcon != null -> checkedIcon
                            !checked && uncheckedIcon != null -> uncheckedIcon
                            else -> icon
                        }
                        if (iconSlot != null) {
                            CompositionLocalProvider(LocalContentColor provides buttonIconColor) {
                                ProvideTextStyle(TextStyle(fontSize = iconTextSize, lineHeight = iconTextSize)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 2.dp),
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

@Composable
private fun NativeSwitchSpinner(
    color: Color,
    strokeWidth: Float,
    scale: Float,
    radius: Dp,
) {
    val transition = rememberInfiniteTransition(label = "nativeSwitchSpinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
        ),
        label = "nativeSwitchSpinnerAngle",
    )
    val sweep by transition.animateFloat(
        initialValue = 70f,
        targetValue = 280f,
        animationSpec = infiniteRepeatable(
            animation = tween(760, easing = NativeSwitchEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "nativeSwitchSpinnerSweep",
    )
    Canvas(
        modifier = Modifier
            .size((radius * 2f).coerceAtLeast(8.dp))
            .graphicsLayer(
                scaleX = scale.coerceIn(0.6f, 1.4f),
                scaleY = scale.coerceIn(0.6f, 1.4f),
            ),
    ) {
        drawArc(
            color = color.copy(alpha = 0.22f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawArc(
            color = color,
            startAngle = angle,
            sweepAngle = sweep,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}

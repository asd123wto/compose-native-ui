package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeBadgeTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.roundToInt

/**
 * @author ltty
 */
enum class NativeBadgeType {
    Default,
    Success,
    Error,
    Warning,
    Info,
}

@Composable
fun NativeBadge(
    value: Any? = null,
    modifier: Modifier = Modifier,
    max: Int? = null,
    dot: Boolean = false,
    type: NativeBadgeType = NativeBadgeType.Default,
    show: Boolean = true,
    showZero: Boolean = false,
    processing: Boolean = false,
    color: Color? = null,
    offset: DpOffset? = null,
    valueContent: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    NativeBadge(
        value = value,
        modifier = modifier,
        max = max,
        dot = dot,
        type = type,
        show = show,
        showZero = showZero,
        processing = processing,
        color = color,
        offset = offset,
        valueContent = valueContent,
        style = NativeBadgeStyle(),
        interactions = NativeBadgeInteractions(),
        content = content,
    )
}

@Composable
fun NativeBadge(
    value: Any? = null,
    modifier: Modifier = Modifier,
    max: Int? = null,
    dot: Boolean = false,
    type: NativeBadgeType = NativeBadgeType.Default,
    show: Boolean = true,
    showZero: Boolean = false,
    processing: Boolean = false,
    color: Color? = null,
    offset: DpOffset? = null,
    valueContent: (@Composable () -> Unit)? = null,
    interactions: NativeBadgeInteractions,
    content: (@Composable () -> Unit)? = null,
) {
    NativeBadge(
        value = value,
        modifier = modifier,
        max = max,
        dot = dot,
        type = type,
        show = show,
        showZero = showZero,
        processing = processing,
        color = color,
        offset = offset,
        valueContent = valueContent,
        style = NativeBadgeStyle(),
        interactions = interactions,
        content = content,
    )
}

@Composable
fun NativeBadge(
    value: Any? = null,
    modifier: Modifier = Modifier,
    max: Int? = null,
    dot: Boolean = false,
    type: NativeBadgeType = NativeBadgeType.Default,
    show: Boolean = true,
    showZero: Boolean = false,
    processing: Boolean = false,
    color: Color? = null,
    offset: DpOffset? = null,
    valueContent: (@Composable () -> Unit)? = null,
    style: NativeBadgeStyle,
    interactions: NativeBadgeInteractions = NativeBadgeInteractions(),
    content: (@Composable () -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.badge
    val showBadge = nativeBadgeShouldShow(
        show = show,
        dot = dot,
        value = value,
        showZero = showZero,
        hasValueContent = valueContent != null,
    )
    val badgeColor = color ?: nativeBadgeColor(tokens, type)
    val displayValue = nativeBadgeDisplayValue(value, max)
    val numericValue = nativeBadgeNumericValue(value)

    val hasCustomization = style != NativeBadgeStyle() || interactions != NativeBadgeInteractions()
    NativeFixedCustomizationHost(
      component = "NativeBadge",
      rootPart = NativeBadgePart.Root,
      modifier = modifier,
      enabled = hasCustomization,
      resolveInteractions = interactions::resolve,
      stateFactory = { part, hovered, pressed ->
        NativeBadgePartState(
            part = part,
            state = nativeR6PartState(hovered, pressed, selected = showBadge),
            visible = when (part) {
                NativeBadgePart.Root -> true
                NativeBadgePart.Content -> content != null
                NativeBadgePart.Badge -> showBadge
            },
            dot = dot,
            processing = processing,
            type = type,
        )
      },
      commonState = NativeBadgePartState::state,
      resolveStyle = { part, state -> style.resolve(part)?.resolve(state) },
      partName = ::nativeInspectionPartName,
      properties = {
        nativeInspectionProperties(
            "visible" to nativeInspectionBoolean(it.visible),
            "dot" to nativeInspectionBoolean(it.dot),
            "processing" to nativeInspectionBoolean(it.processing),
            "type" to nativeInspectionChoice(it.type),
        )
      },
    ) { rootModifier ->
      NativeBadgeLayout(
        modifier = rootModifier,
        hasContent = content != null,
        dot = dot,
        offset = offset,
        badge = {
            AnimatedVisibility(
                visible = showBadge,
                enter = fadeIn(animationSpec = tween(durationMillis = 200)) + scaleIn(
                    initialScale = 0.9f,
                    animationSpec = tween(durationMillis = 200),
                ),
                exit = fadeOut(animationSpec = tween(durationMillis = 200)) + scaleOut(
                    targetScale = 0.9f,
                    animationSpec = tween(durationMillis = 200),
                ),
            ) {
                NativeBadgeSup(
                    modifier = partModifier(NativeBadgePart.Badge),
                    text = displayValue,
                    dot = dot,
                    processing = processing,
                    color = badgeColor,
                    tokens = tokens,
                    numericValue = numericValue,
                    valueContent = valueContent,
                )
            }
        },
        content = content?.let { contentSlot ->
            { Box(modifier = partModifier(NativeBadgePart.Content)) { contentSlot() } }
        },
      )
    }
}

@Composable
private fun NativeBadgeLayout(
    modifier: Modifier,
    hasContent: Boolean,
    dot: Boolean,
    offset: DpOffset?,
    badge: (@Composable () -> Unit)?,
    content: (@Composable () -> Unit)?,
) {
    val density = LocalDensity.current
    // Naive 通过 left: 100% 和 translateX(-50%) 定位角标；这里需要先测量角标宽度。
    Layout(
        modifier = modifier,
        content = {
            if (hasContent) {
                content?.invoke()
            }
            badge?.invoke()
        },
    ) { measurables, constraints ->
        val contentPlaceable = if (hasContent) measurables.firstOrNull()?.measure(constraints.copy(minWidth = 0, minHeight = 0)) else null
        val badgeMeasurable = if (badge != null) measurables.getOrNull(if (hasContent) 1 else 0) else null
        val badgePlaceable = badgeMeasurable?.measure(constraints.copy(minWidth = 0, minHeight = 0))

        val layoutWidth = contentPlaceable?.width ?: badgePlaceable?.width ?: 0
        val layoutHeight = contentPlaceable?.height ?: badgePlaceable?.height ?: 0
        val offsetX = offset?.x?.let { with(density) { it.roundToPx() } } ?: 0
        val offsetY = offset?.y?.let { with(density) { it.roundToPx() } } ?: 0

        layout(layoutWidth, layoutHeight) {
            contentPlaceable?.place(0, 0)
            badgePlaceable?.let { placeable ->
                if (contentPlaceable == null) {
                    placeable.place(0, 0)
                } else {
                    val x = contentPlaceable.width - placeable.width / 2 + offsetX
                    val y = if (dot) {
                        -placeable.height / 2 + offsetY
                    } else {
                        -placeable.height / 2 + offsetY
                    }
                    placeable.place(x, y)
                }
            }
        }
    }
}

@Composable
private fun NativeBadgeSup(
    modifier: Modifier,
    text: String,
    dot: Boolean,
    processing: Boolean,
    color: Color,
    tokens: NativeBadgeTokens,
    numericValue: Double?,
    valueContent: (@Composable () -> Unit)?,
) {
    val shape = RoundedCornerShape(if (dot) tokens.dotSize / 2 else tokens.borderRadius)
    val waveModifier = if (processing) {
        val transition = rememberInfiniteTransition(label = "native-badge-processing")
        val progress by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, delayMillis = 1000),
                repeatMode = RepeatMode.Restart,
            ),
            label = "native-badge-wave",
        )
        Modifier.drawBehind {
            val spread = tokens.waveSpread.toPx() * progress
            val alpha = (0.6f * (1f - progress)).coerceIn(0f, 0.6f)
            drawRoundRect(
                color = color.copy(alpha = alpha),
                topLeft = Offset(-spread, -spread),
                size = Size(size.width + spread * 2f, size.height + spread * 2f),
                cornerRadius = CornerRadius(
                    x = size.height / 2f + spread,
                    y = size.height / 2f + spread,
                ),
                style = Stroke(width = 1f),
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier.then(waveModifier)
            .then(
                if (dot) {
                    Modifier.requiredSize(tokens.dotSize)
                } else {
                    Modifier
                        .height(tokens.height)
                        .widthIn(min = tokens.height)
                        .animateContentSize(animationSpec = tween(durationMillis = 200))
                },
            )
            .background(color, shape)
            .then(
                if (dot) {
                    Modifier
                } else {
                    Modifier.padding(PaddingValues(horizontal = tokens.paddingHorizontal))
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (!dot) {
            CompositionLocalProvider(LocalContentColor provides tokens.textColor) {
                ProvideTextStyle(
                    LocalTextStyle.current.merge(
                        TextStyle(
                            color = tokens.textColor,
                            fontSize = tokens.fontSize,
                            lineHeight = tokens.fontSize * 1.5f,
                            fontFamily = FontFamily.Default,
                            textAlign = TextAlign.Center,
                        ),
                    ),
                ) {
                    if (valueContent != null) {
                        Box(
                            modifier = Modifier.height(tokens.height),
                            contentAlignment = Alignment.Center,
                        ) {
                            valueContent()
                        }
                    } else {
                        NativeBadgeSlotMachine(text = text, numericValue = numericValue)
                    }
                }
            }
        }
    }
}

private enum class NativeBadgeSlotDirection {
    Up,
    Down,
    Still,
}

@Composable
private fun NativeBadgeSlotMachine(
    text: String,
    numericValue: Double?,
) {
    var previousNumeric by remember { mutableStateOf(numericValue) }
    val oldNumeric = previousNumeric
    // 对齐 Naive 的 NBaseSlotMachine：每一位数字按数值增减方向上下滚动。
    val direction = when {
        numericValue == null || oldNumeric == null -> NativeBadgeSlotDirection.Still
        numericValue > oldNumeric -> NativeBadgeSlotDirection.Up
        numericValue < oldNumeric -> NativeBadgeSlotDirection.Down
        else -> NativeBadgeSlotDirection.Still
    }
    SideEffect {
        previousNumeric = numericValue
    }

    Row {
        text.forEachIndexed { index, char ->
            val keyFromRight = text.lastIndex - index
            NativeBadgeSlotMachineChar(
                key = keyFromRight,
                char = char,
                direction = direction,
            )
        }
    }
}

@Composable
private fun NativeBadgeSlotMachineChar(
    key: Int,
    char: Char,
    direction: NativeBadgeSlotDirection,
) {
    androidx.compose.runtime.key(key) {
        val isNumber = char in '0'..'9'
        Box(
            modifier = Modifier
                .then(if (isNumber) Modifier.width(7.dp) else Modifier)
                .height(18.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = char,
                transitionSpec = {
                    val up = direction != NativeBadgeSlotDirection.Down
                    val enterOffset: (Int) -> Int = { height -> if (up) (height * 0.6f).roundToInt() else -(height * 0.6f).roundToInt() }
                    val exitOffset: (Int) -> Int = { height -> if (up) -(height * 0.6f).roundToInt() else (height * 0.6f).roundToInt() }
                    (fadeIn(animationSpec = tween(durationMillis = 200)) + slideInVertically(
                        animationSpec = tween(durationMillis = 200),
                        initialOffsetY = enterOffset,
                    )) togetherWith (fadeOut(animationSpec = tween(durationMillis = 200)) + slideOutVertically(
                        animationSpec = tween(durationMillis = 200),
                        targetOffsetY = exitOffset,
                    )) using SizeTransform(clip = false)
                },
                label = "NativeBadgeSlotMachineChar",
            ) { animatedChar ->
                Text(animatedChar.toString())
            }
        }
    }
}

private fun nativeBadgeShouldShow(
    show: Boolean,
    dot: Boolean,
    value: Any?,
    showZero: Boolean,
    hasValueContent: Boolean,
): Boolean {
    if (!show) return false
    if (dot || hasValueContent) return true
    if (value == null) return false
    val numericValue = nativeBadgeNumericValue(value)
    return showZero || numericValue == null || numericValue > 0.0
}

private fun nativeBadgeDisplayValue(value: Any?, max: Int?): String {
    if (value == null) return ""
    val numericValue = nativeBadgeNumericValue(value)
    return if (numericValue != null && max != null && numericValue > max) {
        "${max}+"
    } else {
        when (value) {
            is Float, is Double -> {
                val number = (value as Number).toDouble()
                if (number % 1.0 == 0.0) number.roundToInt().toString() else value.toString()
            }

            else -> value.toString()
        }
    }
}

private fun nativeBadgeNumericValue(value: Any?): Double? {
    return when (value) {
        is Number -> value.toDouble()
        is String -> value.toDoubleOrNull()
        else -> null
    }
}

private fun nativeBadgeColor(tokens: NativeBadgeTokens, type: NativeBadgeType): Color {
    return when (type) {
        NativeBadgeType.Default -> tokens.color
        NativeBadgeType.Success -> tokens.colorSuccess
        NativeBadgeType.Error -> tokens.colorError
        NativeBadgeType.Warning -> tokens.colorWarning
        NativeBadgeType.Info -> tokens.colorInfo
    }
}

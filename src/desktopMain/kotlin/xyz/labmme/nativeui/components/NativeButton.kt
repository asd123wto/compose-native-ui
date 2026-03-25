package xyz.labmme.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.hypot
import xyz.labmme.nativeui.core.NativeSize
import xyz.labmme.nativeui.theme.NativeThemeDefaults

private val NaiveEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

enum class NativeButtonTone {
    Default, Primary, Info, Success, Warning, Error
}

enum class NativeButtonLevel {
    Solid, Secondary, Tertiary, Quaternary, Ghost
}

enum class NativeButtonPreviewState {
    Hover, Pressed
}

@Composable
fun NativeButton(
    text: String,
    modifier: Modifier = Modifier,
    tone: NativeButtonTone = NativeButtonTone.Default,
    level: NativeButtonLevel = NativeButtonLevel.Solid,
    color: Color? = null,
    size: NativeSize = NativeSize.Medium,
    strong: Boolean = false,
    dashed: Boolean = false,
    block: Boolean = false,
    round: Boolean = false,
    circle: Boolean = false,
    enabled: Boolean = true,
    loading: Boolean = false,
    previewState: NativeButtonPreviewState? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val semanticTokens = NativeThemeDefaults.semantic.button
    val interactionSource = remember { MutableInteractionSource() }
    val hoveredActual by interactionSource.collectIsHoveredAsState()
    val pressedActual by interactionSource.collectIsPressedAsState()

    val hovered = enabled && when (previewState) {
        NativeButtonPreviewState.Hover, NativeButtonPreviewState.Pressed -> true
        null -> hoveredActual
    }
    val pressed = enabled && when (previewState) {
        NativeButtonPreviewState.Pressed -> true
        null -> pressedActual
        else -> false
    }

    val toneTokens = color?.let { custom ->
        val onSolidColor = if (custom.luminance() >= 0.58f) Color.Black else Color.White
        semanticTokens.primaryTone.copy(
            accent = custom,
            accentHover = custom.copy(alpha = 0.92f),
            accentPressed = custom.copy(alpha = 0.84f),
            onSolid = onSolidColor,
            ripple = onSolidColor,
            shadow = custom.copy(alpha = if (palette.isDark) 0.38f else 0.24f),
        )
    } ?: when (tone) {
        NativeButtonTone.Default -> semanticTokens.defaultTone
        NativeButtonTone.Primary -> semanticTokens.primaryTone
        NativeButtonTone.Info -> semanticTokens.infoTone
        NativeButtonTone.Success -> semanticTokens.successTone
        NativeButtonTone.Warning -> semanticTokens.warningTone
        NativeButtonTone.Error -> semanticTokens.errorTone
    }
    val baseBackground = when (level) {
        NativeButtonLevel.Solid -> if (tone == NativeButtonTone.Default) semanticTokens.defaultSolidBackground.rest else toneTokens.accent
        NativeButtonLevel.Secondary -> if (tone == NativeButtonTone.Default) palette.cardAlt else toneTokens.accent.copy(alpha = if (strong) 0.2f else if (palette.isDark) 0.22f else 0.12f)
        NativeButtonLevel.Tertiary -> if (tone == NativeButtonTone.Default) Color.Transparent else toneTokens.accent.copy(alpha = if (strong) 0.12f else if (palette.isDark) 0.08f else 0.04f)
        NativeButtonLevel.Quaternary -> Color.Transparent
        NativeButtonLevel.Ghost -> Color.Transparent
    }
    val hoverBackground = when (level) {
        NativeButtonLevel.Solid -> if (tone == NativeButtonTone.Default) semanticTokens.defaultSolidBackground.rest else toneTokens.accentHover
        NativeButtonLevel.Secondary -> if (tone == NativeButtonTone.Default) palette.cardPressed else toneTokens.accent.copy(alpha = if (strong) 0.28f else if (palette.isDark) 0.3f else 0.18f)
        NativeButtonLevel.Tertiary -> if (tone == NativeButtonTone.Default) palette.cardPressed.copy(alpha = 0.8f) else toneTokens.accent.copy(alpha = if (strong) 0.18f else if (palette.isDark) 0.14f else 0.08f)
        NativeButtonLevel.Quaternary -> if (tone == NativeButtonTone.Default) palette.cardPressed.copy(alpha = 0.64f) else toneTokens.accent.copy(alpha = if (strong) 0.14f else if (palette.isDark) 0.12f else 0.06f)
        NativeButtonLevel.Ghost -> if (tone == NativeButtonTone.Default) palette.cardPressed.copy(alpha = 0.82f) else toneTokens.accent.copy(alpha = if (palette.isDark) 0.24f else 0.12f)
    }
    val pressedBackground = when (level) {
        NativeButtonLevel.Solid -> if (tone == NativeButtonTone.Default) semanticTokens.defaultSolidBackground.pressed else toneTokens.accentPressed
        NativeButtonLevel.Secondary -> if (tone == NativeButtonTone.Default) palette.cardPressed else toneTokens.accent.copy(alpha = if (strong) 0.34f else if (palette.isDark) 0.36f else 0.26f)
        NativeButtonLevel.Tertiary -> if (tone == NativeButtonTone.Default) palette.cardPressed else toneTokens.accent.copy(alpha = if (strong) 0.24f else if (palette.isDark) 0.2f else 0.12f)
        NativeButtonLevel.Quaternary -> if (tone == NativeButtonTone.Default) palette.cardPressed.copy(alpha = 0.82f) else toneTokens.accent.copy(alpha = if (strong) 0.18f else if (palette.isDark) 0.16f else 0.1f)
        NativeButtonLevel.Ghost -> if (tone == NativeButtonTone.Default) palette.cardPressed else toneTokens.accent.copy(alpha = if (palette.isDark) 0.3f else 0.18f)
    }
    val baseBorder = when (level) {
        NativeButtonLevel.Ghost -> Color.Transparent
        NativeButtonLevel.Quaternary -> Color.Transparent
        NativeButtonLevel.Solid -> if (tone == NativeButtonTone.Default) semanticTokens.defaultSolidBorder.rest else Color.Transparent
        NativeButtonLevel.Secondary -> if (tone == NativeButtonTone.Default) palette.border else toneTokens.accent.copy(alpha = if (strong) 0.34f else if (palette.isDark) 0.42f else 0.24f)
        NativeButtonLevel.Tertiary -> if (tone == NativeButtonTone.Default) palette.border.copy(alpha = 0.74f) else Color.Transparent
    }
    val defaultText = when {
        tone == NativeButtonTone.Default && level == NativeButtonLevel.Solid -> semanticTokens.defaultSolidText.rest
        tone == NativeButtonTone.Default -> palette.text
        level == NativeButtonLevel.Solid -> toneTokens.onSolid
        strong -> toneTokens.accentPressed
        else -> toneTokens.accent
    }
    val hoverText = when {
        tone == NativeButtonTone.Default && level == NativeButtonLevel.Solid -> semanticTokens.defaultSolidText.hover
        tone == NativeButtonTone.Default -> palette.text
        level == NativeButtonLevel.Solid -> toneTokens.onSolid
        strong -> toneTokens.accentPressed
        else -> toneTokens.accentHover
    }

    val background by animateColorAsState(
        targetValue = when {
            !enabled -> if (level == NativeButtonLevel.Solid) semanticTokens.disabledSolidBackground else semanticTokens.disabledSubtleBackground
            pressed -> pressedBackground
            hovered -> hoverBackground
            else -> baseBackground
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonBackground",
    )
    val foreground by animateColorAsState(
        targetValue = when {
            !enabled -> semanticTokens.disabledText
            pressed && tone == NativeButtonTone.Default && level == NativeButtonLevel.Solid -> semanticTokens.defaultSolidText.pressed
            hovered -> hoverText
            else -> defaultText
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonForeground",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> semanticTokens.defaultSolidBorder.rest
            pressed && level == NativeButtonLevel.Secondary && tone != NativeButtonTone.Default -> toneTokens.accentPressed.copy(alpha = if (palette.isDark) 0.54f else 0.36f)
            hovered && level == NativeButtonLevel.Solid && tone == NativeButtonTone.Default -> semanticTokens.defaultSolidBorder.hover
            hovered && level == NativeButtonLevel.Secondary && tone != NativeButtonTone.Default -> toneTokens.accentHover.copy(alpha = if (palette.isDark) 0.52f else 0.28f)
            else -> baseBorder
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonBorder",
    )
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 0.958f else 1f,
        animationSpec = tween(motion.durationFast, easing = NaiveEasing),
        label = "nativeButtonScale",
    )
    val overlayAlpha by animateFloatAsState(
        targetValue = when {
            !enabled -> 0f
            pressed -> if (tone == NativeButtonTone.Default) semanticTokens.overlayDefaultPressedAlpha else semanticTokens.overlayAccentPressedAlpha
            hovered -> if (tone == NativeButtonTone.Default) semanticTokens.overlayDefaultHoverAlpha else semanticTokens.overlayAccentHoverAlpha
            else -> 0f
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonOverlay",
    )
    val shadowElevation by animateFloatAsState(
        targetValue = when {
            !enabled -> 0f
            level == NativeButtonLevel.Solid && tone != NativeButtonTone.Default && pressed -> 2f
            level == NativeButtonLevel.Solid && tone != NativeButtonTone.Default && hovered -> 10f
            level == NativeButtonLevel.Solid && tone != NativeButtonTone.Default -> 4f
            else -> 0f
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonShadow",
    )
    val shadowColor by animateColorAsState(
        targetValue = if (tone == NativeButtonTone.Default) Color.Transparent else toneTokens.shadow,
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonShadowColor",
    )

    val minHeight = when (size) {
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val horizontalPadding = when (size) {
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 14.dp
        NativeSize.Large -> 18.dp
    }
    val verticalPadding = when (size) {
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 8.dp
        NativeSize.Large -> 10.dp
    }
    val shape = RoundedCornerShape(if (circle || round) 999.dp else metrics.radiusSmall)
    val shouldDashedBorder = dashed &&
        level != NativeButtonLevel.Ghost &&
        level != NativeButtonLevel.Quaternary &&
        borderColor.alpha > 0f
    val rippleProgress = remember { Animatable(0f) }
    val rippleAlpha = remember { Animatable(0f) }
    val rippleColor = toneTokens.ripple
    val overlayTint = toneTokens.ripple

    LaunchedEffect(pressed, enabled, loading, previewState) {
        if (!enabled || loading || previewState != null) return@LaunchedEffect
        if (pressed) {
            rippleProgress.snapTo(0f)
            rippleAlpha.snapTo(if (tone == NativeButtonTone.Default) semanticTokens.rippleDefaultStartAlpha else semanticTokens.rippleAccentStartAlpha)
            launch {
                rippleProgress.animateTo(0.82f, tween(220, easing = NaiveEasing))
            }
            launch {
                rippleAlpha.animateTo(if (tone == NativeButtonTone.Default) semanticTokens.rippleDefaultHoldAlpha else semanticTokens.rippleAccentHoldAlpha, tween(240, easing = NaiveEasing))
            }
        } else if (rippleAlpha.value > 0.001f) {
            launch {
                rippleProgress.animateTo(1.22f, tween(motion.durationMid + 40, easing = NaiveEasing))
            }
            launch {
                rippleAlpha.animateTo(0f, tween(motion.durationMid + 80, easing = NaiveEasing))
            }
        }
    }

    Box(
        modifier = modifier
            .then(if (block && !circle) Modifier.fillMaxWidth() else Modifier)
            .then(if (circle) Modifier.size(minHeight) else Modifier)
            .scale(scale)
            .shadow(shadowElevation.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(shape)
            .background(background, shape)
            .then(
                if (shouldDashedBorder) Modifier
                else Modifier.border(1.dp, borderColor, shape)
            )
            .clickable(
                enabled = enabled && !loading,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .then(if (enabled && !loading) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .defaultMinSize(minHeight = minHeight)
            .drawWithContent {
                drawContent()
                if (rippleAlpha.value > 0.001f) {
                    val maxRadius = hypot(this.size.width.toDouble(), this.size.height.toDouble()).toFloat() / 2f
                    drawCircle(
                        color = rippleColor,
                        radius = maxRadius * (0.22f + rippleProgress.value),
                        center = center,
                        alpha = rippleAlpha.value,
                    )
                }
                if (shouldDashedBorder) {
                    val strokeWidth = 1.dp.toPx()
                    val radius = if (circle || round) this.size.height / 2f else metrics.radiusSmall.toPx()
                    drawRoundRect(
                        color = borderColor,
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(
                            width = strokeWidth,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f)),
                        ),
                    )
                }
            }
            .padding(
                horizontal = if (circle) 0.dp else horizontalPadding,
                vertical = if (circle) 0.dp else verticalPadding,
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(overlayTint.copy(alpha = overlayAlpha), shape)
        )

        if (circle) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    loading -> NativeButtonSpinner(color = foreground)
                    leading != null -> leading()
                    text.isNotEmpty() -> Text(
                        text = text,
                        color = foreground,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                    )
                    trailing != null -> trailing()
                }
            }
        } else {
            Row(
                modifier = Modifier.then(if (block) Modifier.fillMaxWidth() else Modifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                if (loading) {
                    NativeButtonSpinner(color = foreground)
                } else {
                    leading?.invoke()
                }
                if (text.isNotEmpty()) {
                    Text(
                        text = text,
                        color = foreground,
                        fontWeight = FontWeight.Medium,
                    )
                }
                if (!loading) {
                    trailing?.invoke()
                }
            }
        }
    }
}

@Composable
private fun NativeButtonSpinner(color: Color) {
    val transition = rememberInfiniteTransition(label = "buttonSpinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(900, easing = LinearEasing)),
        label = "buttonSpinnerAngle",
    )

    Canvas(modifier = Modifier.size(14.dp)) {
        drawArc(
            color = color,
            startAngle = angle,
            sweepAngle = 300f,
            useCenter = false,
            style = Stroke(width = 2f, cap = StrokeCap.Round),
        )
    }
}

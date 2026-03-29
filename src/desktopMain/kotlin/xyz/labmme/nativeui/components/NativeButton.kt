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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.rotate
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.launch
import kotlin.math.hypot
import xyz.labmme.nativeui.core.NativeSize
import xyz.labmme.nativeui.theme.NativeThemeDefaults

private val NaiveEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

enum class NativeButtonTone {
    Default, Primary, Info, Success, Warning, Error
}

enum class NativeButtonLevel {
    Solid, Secondary, Tertiary, Quaternary, Ghost, Text
}

enum class NativeButtonPreviewState {
    Hover, Pressed
}

private data class NativeButtonPopoverPositionProvider(
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val centeredX = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
        val safeX = centeredX.coerceIn(
            marginPx,
            (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx),
        )
        val preferredTopY = anchorBounds.top - popupContentSize.height - gapPx
        val y = if (preferredTopY >= marginPx) {
            preferredTopY
        } else {
            (anchorBounds.bottom + gapPx).coerceAtMost(
                (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx),
            )
        }
        return IntOffset(safeX, y)
    }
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
    tag: String? = null,
    tagOnHover: Boolean = false,
    previewState: NativeButtonPreviewState? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val semanticTokens = NativeThemeDefaults.semantic.button
    val semantic = NativeThemeDefaults.semantic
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
        NativeButtonLevel.Text -> if (tone == NativeButtonTone.Default) {
            palette.cardPressed.copy(alpha = 0f)
        } else {
            toneTokens.accent.copy(alpha = 0f)
        }
    }
    val hoverBackground = when (level) {
        NativeButtonLevel.Solid -> if (tone == NativeButtonTone.Default) {
            if (palette.isDark) palette.cardAlt else palette.cardPressed
        } else {
            toneTokens.accentHover
        }
        NativeButtonLevel.Secondary -> if (tone == NativeButtonTone.Default) {
            if (palette.isDark) palette.cardPressed else palette.cardPressed.copy(alpha = 0.9f)
        } else {
            toneTokens.accent.copy(alpha = if (strong) 0.34f else if (palette.isDark) 0.36f else 0.24f)
        }
        NativeButtonLevel.Tertiary -> if (tone == NativeButtonTone.Default) palette.cardPressed.copy(alpha = 0.9f) else toneTokens.accent.copy(alpha = if (strong) 0.22f else if (palette.isDark) 0.2f else 0.14f)
        NativeButtonLevel.Quaternary -> if (tone == NativeButtonTone.Default) palette.cardPressed.copy(alpha = 0.76f) else toneTokens.accent.copy(alpha = if (strong) 0.18f else if (palette.isDark) 0.16f else 0.1f)
        NativeButtonLevel.Ghost -> if (tone == NativeButtonTone.Default) palette.cardPressed.copy(alpha = 0.9f) else toneTokens.accent.copy(alpha = if (palette.isDark) 0.3f else 0.2f)
        NativeButtonLevel.Text -> if (tone == NativeButtonTone.Default) {
            palette.cardPressed.copy(alpha = if (palette.isDark) 0.96f else 0.9f)
        } else {
            toneTokens.accent.copy(alpha = if (palette.isDark) 0.2f else 0.12f)
        }
    }
    val pressedBackground = when (level) {
        NativeButtonLevel.Solid -> if (tone == NativeButtonTone.Default) semanticTokens.defaultSolidBackground.pressed else toneTokens.accentPressed
        NativeButtonLevel.Secondary -> if (tone == NativeButtonTone.Default) palette.cardPressed else toneTokens.accent.copy(alpha = if (strong) 0.34f else if (palette.isDark) 0.36f else 0.26f)
        NativeButtonLevel.Tertiary -> if (tone == NativeButtonTone.Default) palette.cardPressed else toneTokens.accent.copy(alpha = if (strong) 0.24f else if (palette.isDark) 0.2f else 0.12f)
        NativeButtonLevel.Quaternary -> if (tone == NativeButtonTone.Default) palette.cardPressed.copy(alpha = 0.82f) else toneTokens.accent.copy(alpha = if (strong) 0.18f else if (palette.isDark) 0.16f else 0.1f)
        NativeButtonLevel.Ghost -> if (tone == NativeButtonTone.Default) palette.cardPressed else toneTokens.accent.copy(alpha = if (palette.isDark) 0.3f else 0.18f)
        NativeButtonLevel.Text -> if (tone == NativeButtonTone.Default) {
            palette.cardPressed
        } else {
            toneTokens.accent.copy(alpha = if (palette.isDark) 0.24f else 0.14f)
        }
    }
    val baseBorder = when (level) {
        NativeButtonLevel.Ghost -> Color.Transparent
        NativeButtonLevel.Quaternary -> Color.Transparent
        NativeButtonLevel.Text -> Color.Transparent
        NativeButtonLevel.Solid -> if (tone == NativeButtonTone.Default) semanticTokens.defaultSolidBorder.rest else Color.Transparent
        NativeButtonLevel.Secondary -> if (tone == NativeButtonTone.Default) palette.border else toneTokens.accent.copy(alpha = if (strong) 0.34f else if (palette.isDark) 0.42f else 0.24f)
        NativeButtonLevel.Tertiary -> if (tone == NativeButtonTone.Default) palette.border.copy(alpha = 0.74f) else Color.Transparent
    }
    val defaultText = when {
        tone == NativeButtonTone.Default && level == NativeButtonLevel.Text -> palette.primary
        tone == NativeButtonTone.Default && level == NativeButtonLevel.Solid -> semanticTokens.defaultSolidText.rest
        tone == NativeButtonTone.Default -> palette.text
        level == NativeButtonLevel.Solid -> toneTokens.onSolid
        strong -> toneTokens.accentPressed
        else -> toneTokens.accent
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
            pressed && tone == NativeButtonTone.Default && level == NativeButtonLevel.Text -> palette.primaryPressed
            pressed && tone != NativeButtonTone.Default && level == NativeButtonLevel.Text -> toneTokens.accentPressed
            pressed && tone == NativeButtonTone.Default && level == NativeButtonLevel.Solid -> semanticTokens.defaultSolidText.pressed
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
            hovered && level == NativeButtonLevel.Secondary && tone == NativeButtonTone.Default -> palette.borderHover.copy(alpha = if (palette.isDark) 0.58f else 0.4f)
            hovered && level == NativeButtonLevel.Secondary && tone != NativeButtonTone.Default -> toneTokens.accentHover.copy(alpha = if (palette.isDark) 0.52f else 0.28f)
            else -> baseBorder
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonBorder",
    )
    val dashedStrokeColor by animateColorAsState(
        targetValue = when {
            !enabled -> semanticTokens.disabledText.copy(alpha = 0.45f)
            tone == NativeButtonTone.Default && pressed -> palette.text.copy(alpha = 0.86f)
            tone == NativeButtonTone.Default && hovered -> palette.text.copy(alpha = 0.76f)
            tone == NativeButtonTone.Default -> palette.text.copy(alpha = 0.64f)
            pressed -> toneTokens.accentPressed.copy(alpha = if (palette.isDark) 0.98f else 0.9f)
            hovered -> toneTokens.accentHover.copy(alpha = if (palette.isDark) 0.94f else 0.86f)
            else -> toneTokens.accent.copy(alpha = if (palette.isDark) 0.9f else 0.8f)
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonDashedBorder",
    )
    val scale by animateFloatAsState(
        targetValue = when {
            enabled && pressed -> 0.958f
            enabled && hovered -> if (level == NativeButtonLevel.Text) 1f else 1.012f
            else -> 1f
        },
        animationSpec = tween(motion.durationFast, easing = NaiveEasing),
        label = "nativeButtonScale",
    )
    val overlayAlpha by animateFloatAsState(
        targetValue = when {
            !enabled -> 0f
            level == NativeButtonLevel.Text -> 0f
            pressed -> if (tone == NativeButtonTone.Default) semanticTokens.overlayDefaultPressedAlpha else semanticTokens.overlayAccentPressedAlpha
            else -> 0f
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonOverlay",
    )
    val shadowElevation by animateFloatAsState(
        targetValue = when {
            !enabled -> 0f
            level == NativeButtonLevel.Solid && tone == NativeButtonTone.Default && hovered -> 2f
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
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val horizontalPadding = when (size) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 14.dp
        NativeSize.Large -> 18.dp
    }
    val verticalPadding = when (size) {
        NativeSize.Tiny -> 3.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 8.dp
        NativeSize.Large -> 10.dp
    }
    val contentGap = when (size) {
        NativeSize.Tiny -> 6.dp
        NativeSize.Small -> 7.dp
        NativeSize.Medium -> 8.dp
        NativeSize.Large -> 8.dp
    }
    val labelFontSize = when (size) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 13.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val shape = RoundedCornerShape(if (circle || round) 999.dp else metrics.radiusSmall)
    val showHoverTagPopover = !tag.isNullOrBlank() && tagOnHover && (hovered || pressed)
    val showInlineTag = !tag.isNullOrBlank() && !tagOnHover && !circle
    val shouldDashedBorder = dashed &&
        level != NativeButtonLevel.Ghost &&
        level != NativeButtonLevel.Quaternary &&
        level != NativeButtonLevel.Text &&
        borderColor.alpha > 0f
    val rippleProgress = remember { Animatable(0f) }
    val rippleAlpha = remember { Animatable(0f) }
    val rippleColor = toneTokens.ripple
    val overlayTint = toneTokens.ripple

    LaunchedEffect(pressed, enabled, previewState, level) {
        if (!enabled || previewState != null || level == NativeButtonLevel.Text) return@LaunchedEffect
        if (pressed && !loading) {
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

    val popoverAlpha by animateFloatAsState(
        targetValue = if (showHoverTagPopover) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonPopoverAlpha",
    )
    val popoverScale by animateFloatAsState(
        targetValue = if (showHoverTagPopover) 1f else 0.94f,
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonPopoverScale",
    )

    Box(
        modifier = modifier
            .then(if (block && !circle) Modifier.fillMaxWidth() else Modifier)
            .then(if (circle) Modifier.size(minHeight) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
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
                        val strokeWidth = 1.4.dp.toPx()
                        val radius = if (circle || round) this.size.height / 2f else metrics.radiusSmall.toPx()
                        drawRoundRect(
                            color = dashedStrokeColor,
                            cornerRadius = CornerRadius(radius, radius),
                            style = Stroke(
                                width = strokeWidth,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)),
                            ),
                        )
                    }
                }
                .padding(
                    horizontal = if (circle) 0.dp else horizontalPadding,
                    vertical = if (circle) 0.dp else verticalPadding,
                ),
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
                        fontSize = labelFontSize,
                        textAlign = TextAlign.Center,
                    )
                        trailing != null -> trailing()
                    }
                }
            } else {
                Row(
                    modifier = Modifier.then(if (block) Modifier.fillMaxWidth() else Modifier),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(contentGap, Alignment.CenterHorizontally),
                ) {
                    if (loading) {
                        NativeButtonSpinner(color = foreground)
                    } else {
                        leading?.invoke()
                    }

                    if (showInlineTag) {
                        val isSolidAccent = level == NativeButtonLevel.Solid && tone != NativeButtonTone.Default
                        val preferGreenTag = tone == NativeButtonTone.Default || (isSolidAccent && toneTokens.accent.luminance() > 0.78f)
                        val inlineBg = if (preferGreenTag) {
                            palette.primary.copy(alpha = if (palette.isDark) 0.26f else 0.14f)
                        } else if (isSolidAccent) {
                            Color.White.copy(alpha = if (palette.isDark) 0.26f else 0.22f)
                        } else if (tone == NativeButtonTone.Default) {
                            palette.cardAlt
                        } else {
                            toneTokens.accent.copy(alpha = if (palette.isDark) 0.26f else 0.14f)
                        }
                        val inlineText = if (preferGreenTag) {
                            if (palette.isDark) palette.primarySuppl else palette.primaryPressed
                        } else if (isSolidAccent) {
                            Color.White
                        } else if (tone == NativeButtonTone.Default) {
                            palette.textMuted
                        } else {
                            toneTokens.accent
                        }
                        val inlineBorder = if (preferGreenTag) {
                            palette.primary.copy(alpha = if (palette.isDark) 0.54f else 0.32f)
                        } else if (isSolidAccent) {
                            Color.White.copy(alpha = 0.46f)
                        } else {
                            inlineText.copy(alpha = 0.24f)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(inlineBg, RoundedCornerShape(999.dp))
                                .border(1.dp, inlineBorder, RoundedCornerShape(999.dp))
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = tag!!,
                                color = inlineText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }

                    if (text.isNotEmpty()) {
                        Text(
                            text = text,
                            color = foreground,
                            fontWeight = FontWeight.Medium,
                            fontSize = labelFontSize,
                        )
                    }
                    if (!loading) {
                        trailing?.invoke()
                    }
                }
            }
        }

        if (!tag.isNullOrBlank() && tagOnHover && popoverAlpha > 0.01f) {
            val popoverBackground = if (tone == NativeButtonTone.Default) {
                semantic.notification.default.background
            } else {
                toneTokens.accent
            }
            val popoverForeground = if (tone == NativeButtonTone.Default) {
                palette.text
            } else if (popoverBackground.luminance() > 0.58f) {
                Color.Black
            } else {
                Color.White
            }
            val popoverPositionProvider = remember {
                NativeButtonPopoverPositionProvider(
                    gapPx = 10,
                    marginPx = 8,
                )
            }
            Popup(
                popupPositionProvider = popoverPositionProvider,
                properties = PopupProperties(focusable = false, dismissOnBackPress = false, dismissOnClickOutside = false),
            ) {
                Column(
                    modifier = Modifier.scale(popoverScale),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(popoverBackground.copy(alpha = popoverAlpha), RoundedCornerShape(8.dp))
                            .border(1.dp, palette.border.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = tag!!,
                            color = popoverForeground.copy(alpha = popoverAlpha),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .offset(y = (-1).dp)
                            .size(8.dp)
                            .rotate(45f)
                            .background(popoverBackground.copy(alpha = popoverAlpha)),
                    )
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

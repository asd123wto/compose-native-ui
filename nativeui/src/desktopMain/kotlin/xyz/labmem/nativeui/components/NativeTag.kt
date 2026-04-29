package xyz.labmem.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeTagEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

enum class NativeTagType {
    Default,
    Primary,
    Success,
    Info,
    Warning,
    Error,
}

data class NativeTagColor(
    val color: Color? = null,
    val borderColor: Color? = null,
    val textColor: Color? = null,
)

private data class NativeTagPalette(
    val background: Color,
    val border: Color,
    val text: Color,
    val closeHover: Color,
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeTag(
    modifier: Modifier = Modifier,
    type: NativeTagType = NativeTagType.Default,
    size: NativeSize = NativeSize.Medium,
    color: NativeTagColor? = null,
    round: Boolean = false,
    bordered: Boolean = true,
    closable: Boolean = false,
    disabled: Boolean = false,
    strong: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    avatar: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(if (round) 999.dp else metrics.radiusSmall)
    val tagPalette = remember(type, color, bordered, strong, palette) {
        resolveNativeTagPalette(
            palette = palette,
            type = type,
            customColor = color,
            bordered = bordered,
            strong = strong,
        )
    }
    val disabledTone = color?.color ?: when (type) {
        NativeTagType.Default -> palette.border
        NativeTagType.Primary -> palette.primary
        NativeTagType.Success -> palette.success
        NativeTagType.Info -> palette.info
        NativeTagType.Warning -> palette.warning
        NativeTagType.Error -> palette.error
    }
    val disabledBackground = when (type) {
        NativeTagType.Default -> if (bordered) {
            palette.border.copy(alpha = if (palette.isDark) 0.14f else 0.3f)
        } else {
            palette.border.copy(alpha = if (palette.isDark) 0.1f else 0.18f)
        }
        NativeTagType.Warning -> disabledTone.copy(alpha = if (palette.isDark) 0.14f else 0.1f)
        else -> disabledTone.copy(alpha = if (palette.isDark) 0.12f else 0.08f)
    }
    val disabledBorder = when (type) {
        NativeTagType.Default -> palette.border.copy(alpha = if (palette.isDark) 0.3f else 0.5f)
        NativeTagType.Warning -> disabledTone.copy(alpha = if (palette.isDark) 0.26f else 0.2f)
        else -> disabledTone.copy(alpha = if (palette.isDark) 0.22f else 0.16f)
    }
    val disabledText = when (type) {
        NativeTagType.Default -> palette.textMuted.copy(alpha = if (palette.isDark) 0.52f else 0.66f)
        else -> disabledTone.copy(alpha = if (palette.isDark) 0.5f else 0.42f)
    }
    val background by animateColorAsState(
        targetValue = if (disabled) disabledBackground else tagPalette.background,
        animationSpec = tween(motion.durationFast, easing = NativeTagEasing),
        label = "nativeTagBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = if (disabled) disabledBorder else tagPalette.border,
        animationSpec = tween(motion.durationFast, easing = NativeTagEasing),
        label = "nativeTagBorder",
    )
    val textColor by animateColorAsState(
        targetValue = if (disabled) disabledText else tagPalette.text,
        animationSpec = tween(motion.durationFast, easing = NativeTagEasing),
        label = "nativeTagText",
    )

    val height = when (size) {
        NativeSize.Tiny -> 20.dp
        NativeSize.Small -> metrics.heightTiny
        NativeSize.Medium -> metrics.heightSmall
        NativeSize.Large -> metrics.heightMedium
    }
    val fontSize = when (size) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 12.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 14.sp
    }
    val closeSize = when (size) {
        NativeSize.Tiny, NativeSize.Small -> 16.dp
        NativeSize.Medium, NativeSize.Large -> 18.dp
    }
    val closeStroke = if (size == NativeSize.Large) 1.7.dp else 1.5.dp
    val closeHoverColor = if (disabled) Color.Transparent else tagPalette.closeHover

    Row(
        modifier = modifier
            .clip(shape)
            .background(background, shape)
            .border(1.dp, if (bordered) borderColor else Color.Transparent, shape)
            .then(
                if (onClick != null && !disabled) {
                    Modifier
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                        .pointerHoverIcon(PointerIcon.Hand)
                } else {
                    Modifier
                },
            )
            .height(height)
            .defaultMinSize(minHeight = height)
            .padding(start = 7.dp, end = if (closable) 4.dp else 7.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        avatar?.invoke()
        icon?.invoke()
        ProvideNativeTagText(textColor = textColor, fontSize = fontSize, strong = strong, content = content)
        if (closable) {
            NativeTagClose(
                buttonSize = closeSize,
                strokeWidth = closeStroke,
                iconColor = textColor,
                hoverColor = closeHoverColor,
                disabled = disabled,
                onClick = onClose,
            )
        }
    }
}

@Composable
private fun ProvideNativeTagText(
    textColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    strong: Boolean,
    content: @Composable () -> Unit,
) {
    val weight = if (strong) FontWeight.SemiBold else FontWeight.Medium
    androidx.compose.runtime.CompositionLocalProvider(
        LocalNativeTagTextStyle provides NativeTagTextStyle(
            color = textColor,
            fontSize = fontSize,
            fontWeight = weight,
        ),
    ) {
        content()
    }
}

private data class NativeTagTextStyle(
    val color: Color,
    val fontSize: androidx.compose.ui.unit.TextUnit,
    val fontWeight: FontWeight,
)

private val LocalNativeTagTextStyle = androidx.compose.runtime.staticCompositionLocalOf {
    NativeTagTextStyle(Color.Unspecified, 12.sp, FontWeight.Medium)
}

@Composable
fun NativeTagText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val style = LocalNativeTagTextStyle.current
    Text(
        text = text,
        color = style.color,
        fontSize = style.fontSize,
        fontWeight = style.fontWeight,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeTagClose(
    buttonSize: androidx.compose.ui.unit.Dp,
    strokeWidth: androidx.compose.ui.unit.Dp,
    iconColor: Color,
    hoverColor: Color,
    disabled: Boolean,
    onClick: (() -> Unit)?,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .size(buttonSize)
            .clip(RoundedCornerShape(999.dp))
            .background(if (hovered && !disabled) hoverColor else Color.Transparent)
            .then(
                if (!disabled && onClick != null) {
                    Modifier
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                        .pointerHoverIcon(PointerIcon.Hand)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(buttonSize - 5.dp)) {
            val inset = 2.dp.toPx()
            val side = this.size.minDimension
            drawLine(
                color = iconColor,
                start = Offset(inset, inset),
                end = Offset(side - inset, side - inset),
                strokeWidth = strokeWidth.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = iconColor,
                start = Offset(side - inset, inset),
                end = Offset(inset, side - inset),
                strokeWidth = strokeWidth.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun resolveNativeTagPalette(
    palette: xyz.labmem.nativeui.theme.NativePalette,
    type: NativeTagType,
    customColor: NativeTagColor?,
    bordered: Boolean,
    strong: Boolean,
): NativeTagPalette {
    val tone = when (type) {
        NativeTagType.Default -> palette.textMuted
        NativeTagType.Primary -> palette.primary
        NativeTagType.Success -> palette.success
        NativeTagType.Info -> palette.info
        NativeTagType.Warning -> palette.warning
        NativeTagType.Error -> palette.error
    }
    val baseBackground = when {
        strong -> tone
        type == NativeTagType.Default && bordered -> Color(0xFFFAFAFC)
        type == NativeTagType.Default -> palette.cardAlt
        type == NativeTagType.Warning -> tone.copy(alpha = 0.15f)
        else -> tone.copy(alpha = 0.12f)
    }
    val baseText = when {
        strong -> Color.White
        type == NativeTagType.Default -> palette.textMuted
        else -> tone
    }
    val baseBorder = when {
        !bordered -> Color.Transparent
        strong -> tone
        type == NativeTagType.Default -> palette.border
        type == NativeTagType.Warning -> tone.copy(alpha = 0.35f)
        type == NativeTagType.Error -> tone.copy(alpha = 0.23f)
        else -> tone.copy(alpha = 0.3f)
    }
    val resolvedBackground = customColor?.color ?: baseBackground
    val resolvedBorder = when {
        customColor?.borderColor != null -> customColor.borderColor
        customColor?.color != null && bordered -> customColor.color.copy(alpha = 0.22f)
        else -> baseBorder
    }
    val resolvedText = customColor?.textColor ?: if (customColor?.color != null && strong) Color.White else baseText
    return NativeTagPalette(
        background = resolvedBackground,
        border = resolvedBorder,
        text = resolvedText,
        closeHover = if (strong) Color.White.copy(alpha = 0.18f) else tone.copy(alpha = 0.12f),
    )
}

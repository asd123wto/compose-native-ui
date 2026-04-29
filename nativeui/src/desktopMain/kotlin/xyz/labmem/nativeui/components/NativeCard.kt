package xyz.labmem.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.core.NativeCardSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeCardEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

enum class NativeCardSegment {
    None, Line, Soft
}

data class NativeCardSegmented(
    val content: NativeCardSegment = NativeCardSegment.None,
    val footer: NativeCardSegment = NativeCardSegment.None,
    val action: Boolean = false,
) {
    companion object {
        val All = NativeCardSegmented(
            content = NativeCardSegment.Line,
            footer = NativeCardSegment.Line,
            action = true,
        )
    }
}

@Composable
fun NativeCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    size: NativeCardSize? = null,
    bordered: Boolean? = null,
    embedded: Boolean = false,
    segmented: NativeCardSegmented = NativeCardSegmented(),
    hoverable: Boolean = false,
    closable: Boolean = false,
    contentScrollable: Boolean = false,
    contentHeight: Dp? = null,
    onClose: (() -> Unit)? = null,
    cover: (@Composable BoxScope.() -> Unit)? = null,
    header: (@Composable RowScope.() -> Unit)? = null,
    headerExtra: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable BoxScope.() -> Unit)? = null,
    action: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.card
    val defaults = NativeThemeDefaults.componentDefaults.card
    val resolvedSize = size ?: defaults?.size ?: NativeCardSize.Medium
    val resolvedBordered = bordered ?: defaults?.bordered ?: true
    val shape = RoundedCornerShape(metrics.radiusMedium)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val backgroundColor by animateColorAsState(
        targetValue = if (embedded) tokens.colorEmbedded else tokens.color,
        animationSpec = tween(motion.durationMid, easing = NativeCardEasing),
        label = "nativeCardBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = if (resolvedBordered) tokens.borderColor else Color.Transparent,
        animationSpec = tween(motion.durationMid, easing = NativeCardEasing),
        label = "nativeCardBorder",
    )
    val elevation by animateDpAsState(
        targetValue = if (hoverable && hovered) 9.dp else 0.dp,
        animationSpec = tween(motion.durationMid, easing = NativeCardEasing),
        label = "nativeCardShadow",
    )
    val padding = nativeCardPadding(resolvedSize)
    val hasHeader = title != null || header != null || headerExtra != null || closable

    Column(
        modifier = modifier
            .fillMaxWidth()
            .hoverable(interactionSource = interactionSource, enabled = hoverable)
            .shadow(elevation = elevation, shape = shape, ambientColor = tokens.boxShadow, spotColor = tokens.boxShadow)
            .background(backgroundColor, shape)
            .border(1.dp, borderColor, shape)
            .clip(shape),
    ) {
        if (cover != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = metrics.radiusMedium,
                            topEnd = metrics.radiusMedium,
                            bottomStart = 0.dp,
                            bottomEnd = 0.dp,
                        ),
                    ),
                content = cover,
            )
        }

        if (hasHeader) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = padding.left,
                        top = padding.top,
                        end = padding.left,
                        bottom = padding.bottom,
                    ),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    if (header != null) {
                        header()
                    } else if (title != null) {
                        Text(
                            text = title,
                            color = tokens.titleTextColor,
                            fontSize = nativeCardTitleFontSize(resolvedSize).sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                headerExtra?.invoke(this)
                if (closable) {
                    NativeCardClose(
                        onClick = onClose,
                        iconColor = tokens.closeIconColor,
                        iconHoverColor = tokens.closeIconColorHover,
                        iconPressedColor = tokens.closeIconColorPressed,
                        hoverColor = tokens.closeColorHover,
                        pressedColor = tokens.closeColorPressed,
                    )
                }
            }
        }

        NativeCardContent(
            textColor = tokens.textColor,
            hasHeader = hasHeader,
            segmented = segmented.content,
            padding = padding,
            contentScrollable = contentScrollable,
            contentHeight = contentHeight,
            borderColor = tokens.borderColor,
            content = content,
        )

        if (footer != null) {
            NativeCardArea(
                segmented = segmented.footer,
                padding = padding,
                borderColor = tokens.borderColor,
                hasPrevious = true,
            ) {
                footer()
            }
        }

        if (action != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (segmented.action) {
                            Modifier.border(top = 1.dp, color = tokens.borderColor)
                        } else {
                            Modifier
                        },
                    )
                    .background(tokens.actionColor)
                    .padding(start = padding.left, end = padding.left, top = padding.bottom, bottom = padding.bottom),
                content = action,
            )
        }
    }
}

@Composable
private fun NativeCardContent(
    textColor: Color,
    hasHeader: Boolean,
    segmented: NativeCardSegment,
    padding: NativeCardPadding,
    contentScrollable: Boolean,
    contentHeight: Dp?,
    borderColor: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    val topPadding = when {
        segmented == NativeCardSegment.None && hasHeader -> 0.dp
        else -> padding.bottom
    }
    val areaModifier = Modifier
        .fillMaxWidth()
        .then(if (contentScrollable) Modifier.height(contentHeight ?: 220.dp) else Modifier)
        .then(
            if (segmented != NativeCardSegment.None && hasHeader) {
                Modifier.border(top = 1.dp, color = borderColor)
            } else {
                Modifier
            },
        )

    if (contentScrollable) {
        NativeScrollbar(modifier = areaModifier) {
            NativeCardContentColumn(
                textColor = textColor,
                segmented = segmented,
                padding = padding,
                topPadding = topPadding,
                content = content,
            )
        }
    } else {
        NativeCardContentColumn(
            modifier = areaModifier,
            textColor = textColor,
            segmented = segmented,
            padding = padding,
            topPadding = topPadding,
            content = content,
        )
    }
}

@Composable
private fun NativeCardContentColumn(
    modifier: Modifier = Modifier,
    textColor: Color,
    segmented: NativeCardSegment,
    padding: NativeCardPadding,
    topPadding: Dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val horizontalPadding = if (segmented == NativeCardSegment.Soft) 0.dp else padding.left
    val marginModifier = if (segmented == NativeCardSegment.Soft) {
        Modifier.padding(horizontal = padding.left)
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(marginModifier)
            .padding(
                start = horizontalPadding,
                top = topPadding,
                end = horizontalPadding,
                bottom = padding.bottom,
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProvideNativeTextColor(textColor) {
            content()
        }
    }
}

@Composable
private fun NativeCardArea(
    segmented: NativeCardSegment,
    padding: NativeCardPadding,
    borderColor: Color,
    hasPrevious: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    val horizontalPadding = if (segmented == NativeCardSegment.Soft) 0.dp else padding.left
    val marginModifier = if (segmented == NativeCardSegment.Soft) {
        Modifier.padding(horizontal = padding.left)
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (segmented != NativeCardSegment.None && hasPrevious) {
                    Modifier.border(top = 1.dp, color = borderColor)
                } else {
                    Modifier
                },
            )
            .then(marginModifier)
            .padding(
                start = horizontalPadding,
                top = if (segmented == NativeCardSegment.None) 0.dp else padding.bottom,
                end = horizontalPadding,
                bottom = padding.bottom,
            ),
        content = content,
    )
}

@Composable
private fun NativeCardClose(
    onClick: (() -> Unit)?,
    iconColor: Color,
    iconHoverColor: Color,
    iconPressedColor: Color,
    hoverColor: Color,
    pressedColor: Color,
) {
    val motion = NativeThemeDefaults.motion
    val metrics = NativeThemeDefaults.metrics
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = when {
            pressed -> pressedColor
            hovered -> hoverColor
            else -> Color.Transparent
        },
        animationSpec = tween(motion.durationMid, easing = NativeCardEasing),
        label = "nativeCardCloseBackground",
    )
    val icon by animateColorAsState(
        targetValue = when {
            pressed -> iconPressedColor
            hovered -> iconHoverColor
            else -> iconColor
        },
        animationSpec = tween(motion.durationMid, easing = NativeCardEasing),
        label = "nativeCardCloseIcon",
    )
    Box(
        modifier = Modifier
            .size(22.dp)
            .background(background, RoundedCornerShape(metrics.radiusSmall))
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onClick?.invoke() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val inset = 5.5f
            drawLine(
                color = icon,
                start = Offset(inset, inset),
                end = Offset(size.width - inset, size.height - inset),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = icon,
                start = Offset(size.width - inset, inset),
                end = Offset(inset, size.height - inset),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun ProvideNativeTextColor(
    color: Color,
    content: @Composable () -> Unit,
) {
    androidx.compose.material3.ProvideTextStyle(
        value = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(color = color),
        content = content,
    )
}

private data class NativeCardPadding(
    val top: Dp,
    val left: Dp,
    val bottom: Dp,
)

private fun nativeCardPadding(size: NativeCardSize): NativeCardPadding {
    return when (size) {
        NativeCardSize.Small -> NativeCardPadding(top = 12.dp, left = 16.dp, bottom = 12.dp)
        NativeCardSize.Medium -> NativeCardPadding(top = 19.dp, left = 24.dp, bottom = 20.dp)
        NativeCardSize.Large -> NativeCardPadding(top = 23.dp, left = 32.dp, bottom = 24.dp)
        NativeCardSize.Huge -> NativeCardPadding(top = 27.dp, left = 40.dp, bottom = 28.dp)
    }
}

private fun nativeCardTitleFontSize(size: NativeCardSize): Int {
    return when (size) {
        NativeCardSize.Small -> 16
        NativeCardSize.Medium,
        NativeCardSize.Large,
        NativeCardSize.Huge -> 18
    }
}

private fun Modifier.border(top: Dp, color: Color): Modifier = then(
    Modifier.drawTopBorder(width = top, color = color),
)

private fun Modifier.drawTopBorder(width: Dp, color: Color): Modifier {
    return drawWithContent {
        drawContent()
        val stroke = width.toPx()
        drawLine(
            color = color,
            start = Offset(0f, stroke / 2f),
            end = Offset(size.width, stroke / 2f),
            strokeWidth = stroke,
        )
    }
}

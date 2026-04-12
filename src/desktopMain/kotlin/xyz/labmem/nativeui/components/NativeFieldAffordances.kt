package xyz.labmem.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import xyz.labmem.nativeui.theme.NativeInputTokens

private val NativeFieldClearEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

@Composable
internal fun NativeFieldClearButton(
    tokens: NativeInputTokens,
    visible: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()

    val background by animateColorAsState(
        targetValue = when {
            pressed -> tokens.clearBackground.pressed
            hovered -> tokens.clearBackground.hover
            else -> tokens.clearBackground.rest
        },
        animationSpec = tween(180, easing = NativeFieldClearEasing),
        label = "nativeFieldClearButtonBackground",
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            pressed -> tokens.clearIcon.pressed
            hovered -> tokens.clearIcon.hover
            else -> tokens.clearIcon.rest
        },
        animationSpec = tween(180, easing = NativeFieldClearEasing),
        label = "nativeFieldClearButtonIcon",
    )

    Box(
        modifier = Modifier
            .size(16.dp)
            .then(
                if (visible) {
                    Modifier
                        .background(background, RoundedCornerShape(999.dp))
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
        if (visible) {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawLine(
                    color = iconColor,
                    start = Offset(2f, 2f),
                    end = Offset(size.width - 2f, size.height - 2f),
                    strokeWidth = 1.7f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = iconColor,
                    start = Offset(size.width - 2f, 2f),
                    end = Offset(2f, size.height - 2f),
                    strokeWidth = 1.7f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

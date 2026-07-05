package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.generated.resources.Res
import xyz.labmem.compose.nativeui.generated.resources.input_clear
import xyz.labmem.compose.nativeui.theme.NativeInputTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeFieldClearEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

@Composable
internal fun NativeFieldClearButton(
    tokens: NativeInputTokens,
    visible: Boolean,
    icon: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = NativeThemeDefaults.motion

    val clearColor by animateColorAsState(
        targetValue = when {
            pressed -> tokens.clearBackground.pressed
            hovered -> tokens.clearBackground.hover
            else -> tokens.clearBackground.rest
        },
        animationSpec = tween(motion.durationFast, easing = NativeFieldClearEasing),
        label = "nativeFieldClearButtonColor",
    )

    Box(
        modifier = Modifier
            .size(16.dp)
            .then(
                if (visible) {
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
        if (visible) {
            if (icon != null) {
                Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                    icon()
                }
            } else {
                Image(
                    painter = painterResource(Res.drawable.input_clear),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(clearColor),
                    modifier = Modifier.size(16.dp),
                )
            }
        } else if (placeholder != null) {
            Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                placeholder()
            }
        }
    }
}

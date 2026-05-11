package xyz.labmem.nativeui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeCollapseHeightEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeCollapseOpacityEnterEasing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeCollapseOpacityLeaveEasing = CubicBezierEasing(0f, 0f, 0.2f, 1f)

/**
 * Height/opacity collapse transition aligned with Naive UI `NCollapseTransition`.
 *
 * `collapsed` is kept only for Naive UI's deprecated historical prop semantics:
 * when provided, it takes priority over `show`.
 */
@Composable
fun NativeCollapseTransition(
    show: Boolean = true,
    collapsed: Boolean? = null,
    modifier: Modifier = Modifier,
    appear: Boolean = false,
    durationMillis: Int? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val motion = NativeThemeDefaults.motion
    val mergedShow = collapsed ?: show
    val resolvedDuration = durationMillis ?: motion.durationMid
    val heightProgress = remember { Animatable(if (mergedShow && !appear) 1f else 0f) }
    val opacityProgress = remember { Animatable(if (mergedShow && !appear) 1f else 0f) }
    var renderContent by remember { mutableStateOf(mergedShow) }

    LaunchedEffect(mergedShow, appear, resolvedDuration) {
        if (mergedShow) {
            renderContent = true
            if (appear || heightProgress.value < 1f) {
                heightProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(resolvedDuration, easing = NativeCollapseHeightEasing),
                )
            } else {
                heightProgress.snapTo(1f)
            }
        } else {
            heightProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(resolvedDuration, easing = NativeCollapseHeightEasing),
            )
            renderContent = false
        }
    }

    LaunchedEffect(mergedShow, appear, resolvedDuration) {
        if (mergedShow) {
            if (appear || opacityProgress.value < 1f) {
                opacityProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(resolvedDuration, easing = NativeCollapseOpacityEnterEasing),
                )
            } else {
                opacityProgress.snapTo(1f)
            }
        } else {
            opacityProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(resolvedDuration, easing = NativeCollapseOpacityLeaveEasing),
            )
        }
    }

    if (renderContent || heightProgress.value > 0f) {
        Layout(
            modifier = modifier
                .clipToBounds()
                .graphicsLayer { alpha = opacityProgress.value },
            content = {
                Box(content = content)
            },
        ) { measurables, constraints ->
            val placeable = measurables.firstOrNull()?.measure(constraints)
            val fullWidth = if (constraints.hasBoundedWidth) {
                constraints.maxWidth
            } else {
                placeable?.width ?: constraints.minWidth
            }
            val fullHeight = placeable?.height ?: 0
            val animatedHeight = (fullHeight * heightProgress.value)
                .toInt()
                .coerceIn(0, fullHeight)
            layout(fullWidth, animatedHeight) {
                placeable?.placeRelative(0, 0)
            }
        }
    }
}

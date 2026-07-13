package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
internal fun <T> NativeIconSwitchTransition(
    targetState: T,
    modifier: Modifier = Modifier,
    durationMillis: Int = NativeThemeDefaults.motion.durationFast,
    initialScale: Float = 0.75f,
    targetScale: Float = initialScale,
    contentAlignment: Alignment = Alignment.Center,
    label: String = "nativeIconSwitchTransition",
    content: @Composable (T) -> Unit,
) {
    val animationSpec = tween<Float>(
        durationMillis = durationMillis,
        easing = NativeOverlayEaseInOut,
    )
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            nativeIconSwitchContentTransform(
                animationSpec = animationSpec,
                initialScale = initialScale,
                targetScale = targetScale,
            )
        },
        contentAlignment = contentAlignment,
        label = label,
    ) { state ->
        content(state)
    }
}

private fun nativeIconSwitchContentTransform(
    animationSpec: FiniteAnimationSpec<Float>,
    initialScale: Float,
    targetScale: Float,
): ContentTransform {
    val enter = fadeIn(animationSpec = animationSpec) +
        scaleIn(animationSpec = animationSpec, initialScale = initialScale)
    val exit = fadeOut(animationSpec = animationSpec) +
        scaleOut(animationSpec = animationSpec, targetScale = targetScale)
    return enter togetherWith exit
}

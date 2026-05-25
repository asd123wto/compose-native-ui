package xyz.labmem.nativeui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import xyz.labmem.nativeui.theme.NativeThemeDefaults

internal enum class NativePopupPlacement {
    BottomStart,
    Bottom,
    BottomEnd,
    TopStart,
    Top,
    TopEnd,
    RightStart,
    Right,
    RightEnd,
    LeftStart,
    Left,
    LeftEnd,
}

internal fun nativePopupTransformOrigin(placement: NativePopupPlacement): TransformOrigin {
    return when (placement) {
        NativePopupPlacement.BottomStart -> TransformOrigin(0f, 0f)
        NativePopupPlacement.Bottom -> TransformOrigin(0.5f, 0f)
        NativePopupPlacement.BottomEnd -> TransformOrigin(1f, 0f)
        NativePopupPlacement.TopStart -> TransformOrigin(0f, 1f)
        NativePopupPlacement.Top -> TransformOrigin(0.5f, 1f)
        NativePopupPlacement.TopEnd -> TransformOrigin(1f, 1f)
        NativePopupPlacement.RightStart -> TransformOrigin(0f, 0f)
        NativePopupPlacement.Right -> TransformOrigin(0f, 0.5f)
        NativePopupPlacement.RightEnd -> TransformOrigin(0f, 1f)
        NativePopupPlacement.LeftStart -> TransformOrigin(1f, 0f)
        NativePopupPlacement.Left -> TransformOrigin(1f, 0.5f)
        NativePopupPlacement.LeftEnd -> TransformOrigin(1f, 1f)
    }
}

private fun nativePopupPlacementIsTop(placement: NativePopupPlacement): Boolean {
    return placement == NativePopupPlacement.TopStart ||
        placement == NativePopupPlacement.Top ||
        placement == NativePopupPlacement.TopEnd
}

private fun nativePopupPlacementIsBottom(placement: NativePopupPlacement): Boolean {
    return placement == NativePopupPlacement.BottomStart ||
        placement == NativePopupPlacement.Bottom ||
        placement == NativePopupPlacement.BottomEnd
}

private fun nativePopupPlacementIsLeft(placement: NativePopupPlacement): Boolean {
    return placement == NativePopupPlacement.LeftStart ||
        placement == NativePopupPlacement.Left ||
        placement == NativePopupPlacement.LeftEnd
}

private fun nativePopupPlacementIsRight(placement: NativePopupPlacement): Boolean {
    return placement == NativePopupPlacement.RightStart ||
        placement == NativePopupPlacement.Right ||
        placement == NativePopupPlacement.RightEnd
}

private fun nativePopupPlacementFlippedHorizontally(placement: NativePopupPlacement): NativePopupPlacement {
    return when (placement) {
        NativePopupPlacement.LeftStart -> NativePopupPlacement.RightStart
        NativePopupPlacement.Left -> NativePopupPlacement.Right
        NativePopupPlacement.LeftEnd -> NativePopupPlacement.RightEnd
        NativePopupPlacement.RightStart -> NativePopupPlacement.LeftStart
        NativePopupPlacement.Right -> NativePopupPlacement.Left
        NativePopupPlacement.RightEnd -> NativePopupPlacement.LeftEnd
        else -> placement
    }
}

private fun nativePopupPlacementFlippedVertically(placement: NativePopupPlacement): NativePopupPlacement {
    return when (placement) {
        NativePopupPlacement.TopStart -> NativePopupPlacement.BottomStart
        NativePopupPlacement.Top -> NativePopupPlacement.Bottom
        NativePopupPlacement.TopEnd -> NativePopupPlacement.BottomEnd
        NativePopupPlacement.BottomStart -> NativePopupPlacement.TopStart
        NativePopupPlacement.Bottom -> NativePopupPlacement.Top
        NativePopupPlacement.BottomEnd -> NativePopupPlacement.TopEnd
        else -> placement
    }
}

internal data class NativeFollowerOffset(
    val xPx: Int = 0,
    val yPx: Int = 0,
)

internal class NativeFollowerPositionProvider(
    private val placement: NativePopupPlacement,
    private val gapPx: Int,
    private val marginPx: Int,
    private val offset: NativeFollowerOffset = NativeFollowerOffset(),
    private val anchorRect: IntRect? = null,
    private val absoluteAnchorBounds: IntRect? = null,
    private val visualStartOffsetPx: Int = 0,
    private val onResolvedPlacement: ((NativePopupPlacement) -> Unit)? = null,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val baseAnchor = absoluteAnchorBounds ?: anchorRect?.let { rect ->
            IntRect(
                left = anchorBounds.left + rect.left,
                top = anchorBounds.top + rect.top,
                right = anchorBounds.left + maxOf(rect.left + 1, rect.right),
                bottom = anchorBounds.top + maxOf(rect.top + 1, rect.bottom),
            )
        } ?: anchorBounds

        val preferredX = when (placement) {
            NativePopupPlacement.TopStart,
            NativePopupPlacement.BottomStart -> baseAnchor.left + visualStartOffsetPx
            NativePopupPlacement.Top,
            NativePopupPlacement.Bottom -> baseAnchor.left + (baseAnchor.width - popupContentSize.width) / 2
            NativePopupPlacement.TopEnd,
            NativePopupPlacement.BottomEnd -> baseAnchor.right - popupContentSize.width - visualStartOffsetPx
            NativePopupPlacement.RightStart,
            NativePopupPlacement.Right,
            NativePopupPlacement.RightEnd -> baseAnchor.right + gapPx
            NativePopupPlacement.LeftStart,
            NativePopupPlacement.Left,
            NativePopupPlacement.LeftEnd -> baseAnchor.left - popupContentSize.width - gapPx
        } + offset.xPx

        val preferredY = when (placement) {
            NativePopupPlacement.TopStart,
            NativePopupPlacement.Top,
            NativePopupPlacement.TopEnd -> baseAnchor.top - popupContentSize.height - gapPx
            NativePopupPlacement.BottomStart,
            NativePopupPlacement.Bottom,
            NativePopupPlacement.BottomEnd -> baseAnchor.bottom + gapPx
            NativePopupPlacement.LeftStart,
            NativePopupPlacement.RightStart -> baseAnchor.top
            NativePopupPlacement.Left,
            NativePopupPlacement.Right -> baseAnchor.top + (baseAnchor.height - popupContentSize.height) / 2
            NativePopupPlacement.LeftEnd,
            NativePopupPlacement.RightEnd -> baseAnchor.bottom - popupContentSize.height
        } + offset.yPx

        val flippedX = when {
            nativePopupPlacementIsLeft(placement) -> baseAnchor.right + gapPx + offset.xPx
            nativePopupPlacementIsRight(placement) -> baseAnchor.left - popupContentSize.width - gapPx + offset.xPx
            else -> preferredX
        }
        val flippedY = when {
            nativePopupPlacementIsTop(placement) -> baseAnchor.bottom + gapPx + offset.yPx
            nativePopupPlacementIsBottom(placement) -> baseAnchor.top - popupContentSize.height - gapPx + offset.yPx
            else -> preferredY
        }

        val horizontalFits = preferredX >= marginPx &&
            preferredX + popupContentSize.width <= windowSize.width - marginPx
        val verticalFits = preferredY >= marginPx &&
            preferredY + popupContentSize.height <= windowSize.height - marginPx
        val x = if (horizontalFits) preferredX else flippedX
        val y = if (verticalFits) preferredY else flippedY
        val resolvedPlacement = when {
            (nativePopupPlacementIsLeft(placement) || nativePopupPlacementIsRight(placement)) && !horizontalFits ->
                nativePopupPlacementFlippedHorizontally(placement)
            (nativePopupPlacementIsTop(placement) || nativePopupPlacementIsBottom(placement)) && !verticalFits ->
                nativePopupPlacementFlippedVertically(placement)
            else -> placement
        }
        // PopupPositionProvider only returns an offset; this callback keeps arrow direction and transform-origin in sync after flip.
        onResolvedPlacement?.invoke(resolvedPlacement)

        return IntOffset(
            x = x.coerceIn(
                marginPx,
                (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx),
            ),
            y = y.coerceIn(
                marginPx,
                (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx),
            ),
        )
    }
}

@Composable
internal fun rememberNativePopupMounted(
    visible: Boolean,
    exitDurationMillis: Int? = null,
): Boolean {
    val motion = NativeThemeDefaults.motion
    val resolvedExitDuration = exitDurationMillis ?: motion.durationFast
    var mounted by remember { mutableStateOf(visible) }

    LaunchedEffect(visible, resolvedExitDuration) {
        if (visible) {
            mounted = true
        } else {
            delay(resolvedExitDuration.toLong().coerceAtLeast(0L))
            mounted = false
        }
    }

    return mounted
}

@Composable
internal fun NativePopupLayer(
    visible: Boolean,
    popupPositionProvider: PopupPositionProvider,
    modifier: Modifier = Modifier,
    focusable: Boolean = false,
    dismissOnBackPress: Boolean = false,
    dismissOnClickOutside: Boolean = true,
    clippingEnabled: Boolean = true,
    exitDurationMillis: Int? = null,
    hiddenScale: Float = 0.9f,
    onDismissRequest: (() -> Unit)? = null,
    content: @Composable (NativeOverlayScaleMotion) -> Unit,
) {
    val motion = NativeThemeDefaults.motion
    val resolvedExitDuration = exitDurationMillis ?: motion.durationFast
    NativePopupTransitionHost(
        visible = visible,
        popupPositionProvider = popupPositionProvider,
        modifier = modifier,
        focusable = focusable,
        dismissOnBackPress = dismissOnBackPress,
        dismissOnClickOutside = dismissOnClickOutside,
        clippingEnabled = clippingEnabled,
        exitDurationMillis = resolvedExitDuration,
        onDismissRequest = onDismissRequest,
    ) { targetVisible ->
        val overlayMotion = rememberNativeOverlayScaleMotion(
            visible = targetVisible,
            hiddenScale = hiddenScale,
            durationMillis = resolvedExitDuration,
            label = "nativePopupLayerMotion",
        )
        content(overlayMotion)
    }
}

@Composable
internal fun NativePopupTransitionHost(
    visible: Boolean,
    popupPositionProvider: PopupPositionProvider,
    modifier: Modifier = Modifier,
    focusable: Boolean = false,
    dismissOnBackPress: Boolean = false,
    dismissOnClickOutside: Boolean = true,
    clippingEnabled: Boolean = true,
    exitDurationMillis: Int? = null,
    onDismissRequest: (() -> Unit)? = null,
    content: @Composable (targetVisible: Boolean) -> Unit,
) {
    val motion = NativeThemeDefaults.motion
    val resolvedExitDuration = exitDurationMillis ?: motion.durationFast
    var mounted by remember { mutableStateOf(false) }
    var targetVisible by remember { mutableStateOf(false) }

    LaunchedEffect(visible, resolvedExitDuration) {
        if (visible) {
            mounted = true
            targetVisible = false
            withFrameNanos { }
            targetVisible = true
        } else {
            targetVisible = false
            if (resolvedExitDuration > 0) {
                delay(resolvedExitDuration.toLong())
            }
            mounted = false
        }
    }

    if (!mounted) return

    Popup(
        popupPositionProvider = popupPositionProvider,
        onDismissRequest = { onDismissRequest?.invoke() },
        properties = PopupProperties(
            focusable = focusable,
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside,
            clippingEnabled = clippingEnabled,
        ),
    ) {
        Box(modifier = modifier) {
            content(targetVisible)
        }
    }
}

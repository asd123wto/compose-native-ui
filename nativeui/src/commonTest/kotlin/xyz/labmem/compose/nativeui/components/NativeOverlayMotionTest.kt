package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class NativeOverlayMotionTest {
    @Test
    fun popupSurfaceAlphaFollowsTransitionProgressByDefault() {
        val halfway = NativeOverlayScaleMotion(progress = 0.5f, alpha = 0.5f, scale = 0.925f)
        val hidden = NativeOverlayScaleMotion(progress = 0f, alpha = 0f, scale = 0.85f)

        assertEquals(0.5f, nativeOverlayLayerAlpha(halfway))
        assertEquals(0f, nativeOverlayLayerAlpha(hidden))
    }

    @Test
    fun nonFadingLayerRemainsVisibleUntilTheTransitionEnds() {
        val halfway = NativeOverlayScaleMotion(progress = 0.5f, alpha = 0.5f, scale = 0.925f)
        val hidden = NativeOverlayScaleMotion(progress = 0f, alpha = 0f, scale = 0.85f)

        assertEquals(1f, nativeOverlayLayerAlpha(halfway, fadeSurface = false))
        assertEquals(0f, nativeOverlayLayerAlpha(hidden, fadeSurface = false))
    }
}

package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Regression tests for NativeDrawer placement and visibility state.
 *
 * @author ltty
 */
class NativeDrawerTest {
    @Test
    fun regulateSizeClampsToMinAndMax() {
        assertEquals(180.dp, nativeDrawerRegulateSize(120.dp, minSize = 180.dp, maxSize = 520.dp))
        assertEquals(520.dp, nativeDrawerRegulateSize(640.dp, minSize = 180.dp, maxSize = 520.dp))
        assertEquals(320.dp, nativeDrawerRegulateSize(320.dp, minSize = 180.dp, maxSize = 520.dp))
    }

    @Test
    fun hiddenOffsetStartsOutsidePlacementEdge() {
        val viewport = IntSize(1000, 800)
        val panel = IntSize(250, 300)
        val inset = 56

        assertEquals(
            IntOffset(1000 - inset, -inset),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Right, viewport, panel, progress = 0f, shadowInsetPx = inset),
        )
        assertEquals(
            IntOffset(-250 - inset, -inset),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Left, viewport, panel, progress = 0f, shadowInsetPx = inset),
        )
        assertEquals(
            IntOffset(-inset, -300 - inset),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Top, viewport, panel, progress = 0f, shadowInsetPx = inset),
        )
        assertEquals(
            IntOffset(-inset, 800 - inset),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Bottom, viewport, panel, progress = 0f, shadowInsetPx = inset),
        )
    }

    @Test
    fun visibleOffsetAlignsPanelToPlacementEdgeWithShadowInset() {
        val viewport = IntSize(1000, 800)
        val panel = IntSize(250, 300)
        val inset = 56

        assertEquals(
            IntOffset(750 - inset, -inset),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Right, viewport, panel, progress = 1f, shadowInsetPx = inset),
        )
        assertEquals(
            IntOffset(-inset, -inset),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Left, viewport, panel, progress = 1f, shadowInsetPx = inset),
        )
        assertEquals(
            IntOffset(-inset, -inset),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Top, viewport, panel, progress = 1f, shadowInsetPx = inset),
        )
        assertEquals(
            IntOffset(-inset, 500 - inset),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Bottom, viewport, panel, progress = 1f, shadowInsetPx = inset),
        )
    }

    @Test
    fun visibleOffsetAlignsPanelToPlacementEdgeWithoutShadowInset() {
        val viewport = IntSize(1000, 800)
        val panel = IntSize(250, 300)

        assertEquals(
            IntOffset(750, 0),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Right, viewport, panel, progress = 1f, shadowInsetPx = 0),
        )
        assertEquals(
            IntOffset(0, 0),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Left, viewport, panel, progress = 1f, shadowInsetPx = 0),
        )
        assertEquals(
            IntOffset(0, 0),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Top, viewport, panel, progress = 1f, shadowInsetPx = 0),
        )
        assertEquals(
            IntOffset(0, 500),
            nativeDrawerPlacementOffsetForTest(NativeDrawerPlacement.Bottom, viewport, panel, progress = 1f, shadowInsetPx = 0),
        )
    }
}

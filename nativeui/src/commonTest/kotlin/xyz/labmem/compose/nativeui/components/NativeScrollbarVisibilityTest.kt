package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeScrollbarVisibilityTest {
    @Test
    fun hoverTriggerAlsoShowsTracksDuringTouchScrollAndThumbDrag() {
        assertFalse(
            nativeScrollbarTracksVisible(
                trigger = NativeScrollbarTrigger.Hover,
                hovered = false,
                scrolling = false,
                thumbDragging = false,
            ),
        )
        assertTrue(
            nativeScrollbarTracksVisible(
                trigger = NativeScrollbarTrigger.Hover,
                hovered = true,
                scrolling = false,
                thumbDragging = false,
            ),
        )
        assertTrue(
            nativeScrollbarTracksVisible(
                trigger = NativeScrollbarTrigger.Hover,
                hovered = false,
                scrolling = true,
                thumbDragging = false,
            ),
        )
        assertTrue(
            nativeScrollbarTracksVisible(
                trigger = NativeScrollbarTrigger.Hover,
                hovered = false,
                scrolling = false,
                thumbDragging = true,
            ),
        )
    }

    @Test
    fun noneTriggerIsAlwaysVisible() {
        assertTrue(
            nativeScrollbarTracksVisible(
                trigger = NativeScrollbarTrigger.None,
                hovered = false,
                scrolling = false,
                thumbDragging = false,
            ),
        )
    }
}

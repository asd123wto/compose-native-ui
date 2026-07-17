package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NativeTabsScrollTest {
    @Test
    fun selectedItemAfterViewportScrollsIntoView() {
        assertEquals(
            128f,
            nativeTabsSelectedScrollTarget(
                currentScroll = 0f,
                viewportSize = 320f,
                itemStart = 352f,
                itemSize = 88f,
            ),
        )
    }

    @Test
    fun selectedItemBeforeViewportScrollsBackIntoView() {
        assertEquals(
            112f,
            nativeTabsSelectedScrollTarget(
                currentScroll = 260f,
                viewportSize = 320f,
                itemStart = 120f,
                itemSize = 88f,
            ),
        )
    }

    @Test
    fun visibleSelectedItemKeepsCurrentScroll() {
        assertNull(
            nativeTabsSelectedScrollTarget(
                currentScroll = 100f,
                viewportSize = 320f,
                itemStart = 180f,
                itemSize = 88f,
            ),
        )
    }
}

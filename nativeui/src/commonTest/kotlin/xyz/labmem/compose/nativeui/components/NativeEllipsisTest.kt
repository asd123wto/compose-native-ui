package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeEllipsisTest {
    @Test
    fun lineClampIsAlwaysSafeForComposeText() {
        assertEquals(1, nativeEllipsisMaxLines(lineClamp = null, expanded = false))
        assertEquals(1, nativeEllipsisMaxLines(lineClamp = 0, expanded = false))
        assertEquals(1, nativeEllipsisMaxLines(lineClamp = -2, expanded = false))
        assertEquals(3, nativeEllipsisMaxLines(lineClamp = 3, expanded = false))
        assertEquals(Int.MAX_VALUE, nativeEllipsisMaxLines(lineClamp = 0, expanded = true))
    }

    @Test
    fun performantRendererDefersInteractiveWorkOnHoverPlatforms() {
        assertFalse(
            nativePerformantEllipsisUsesFullRenderer(
                supportsMouseHover = true,
                activated = false,
                tooltip = true,
                expandTrigger = null,
            ),
        )
        assertTrue(
            nativePerformantEllipsisUsesFullRenderer(
                supportsMouseHover = true,
                activated = true,
                tooltip = true,
                expandTrigger = null,
            ),
        )
    }

    @Test
    fun performantRendererKeepsTouchInteractionAvailable() {
        assertTrue(
            nativePerformantEllipsisUsesFullRenderer(
                supportsMouseHover = false,
                activated = false,
                tooltip = true,
                expandTrigger = null,
            ),
        )
        assertTrue(
            nativePerformantEllipsisUsesFullRenderer(
                supportsMouseHover = false,
                activated = false,
                tooltip = false,
                expandTrigger = NativeEllipsisExpandTrigger.Click,
            ),
        )
    }

    @Test
    fun nonInteractivePerformantEllipsisStaysLightweightEverywhere() {
        assertFalse(
            nativePerformantEllipsisUsesFullRenderer(
                supportsMouseHover = false,
                activated = false,
                tooltip = false,
                expandTrigger = null,
            ),
        )
    }
}

package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.test.*

class NativeRateTest {
    @Test
    fun invalidAndOutOfRangeValuesAreNormalizedSafely() {
        assertNull(nativeRateNormalizeValue(Float.NaN, 5))
        assertNull(nativeRateNormalizeValue(Float.POSITIVE_INFINITY, 5))
        assertEquals(0f, nativeRateNormalizeValue(-2f, 5))
        assertEquals(5f, nativeRateNormalizeValue(8f, 5))
        assertEquals(0f, nativeRateNormalizeValue(3f, -1))

        assertEquals(2f, nativeRateVisualValue(2.9f, 5, allowHalf = false))
        assertEquals(2.5f, nativeRateVisualValue(2.9f, 5, allowHalf = true))
        assertEquals(0f, nativeRateVisualValue(null, 5, allowHalf = true))
    }

    @Test
    fun clearableAlwaysComparesAgainstTheCurrentMergedValue() {
        assertFalse(nativeRateShouldClear(clearable = false, derived = 3f, current = 3f))
        assertTrue(nativeRateShouldClear(clearable = true, derived = 3f, current = 3f))
        assertFalse(nativeRateShouldClear(clearable = true, derived = 3f, current = 2f))
        assertFalse(nativeRateShouldClear(clearable = true, derived = 3f, current = null))

        // A controlled parent may reject a requested value of 3. The next click must still compare with 2.
        val rejectedExternalValue = 2f
        assertFalse(nativeRateShouldClear(true, derived = 3f, current = rejectedExternalValue))
    }

    @Test
    fun halfHitTestingAndClippingFollowLogicalStartInRtl() {
        assertEquals(2.5f, nativeRateDerivedValue(2, 4f, 20f, true, LayoutDirection.Ltr))
        assertEquals(3f, nativeRateDerivedValue(2, 16f, 20f, true, LayoutDirection.Ltr))
        assertEquals(3f, nativeRateDerivedValue(2, 4f, 20f, true, LayoutDirection.Rtl))
        assertEquals(2.5f, nativeRateDerivedValue(2, 16f, 20f, true, LayoutDirection.Rtl))
        assertEquals(3f, nativeRateDerivedValue(2, 4f, 20f, false, LayoutDirection.Rtl))

        assertEquals(0f to 10f, nativeRateHalfClipBounds(20f, LayoutDirection.Ltr))
        assertEquals(10f to 20f, nativeRateHalfClipBounds(20f, LayoutDirection.Rtl))
    }

    @Test
    fun keyboardAndAccessibilityUseTheSelectableIncrement() {
        assertEquals(3.5f, nativeRateKeyboardTarget(Key.DirectionRight, 3f, 5, true, LayoutDirection.Ltr))
        assertEquals(2.5f, nativeRateKeyboardTarget(Key.DirectionRight, 3f, 5, true, LayoutDirection.Rtl))
        assertEquals(3.5f, nativeRateKeyboardTarget(Key.DirectionLeft, 3f, 5, true, LayoutDirection.Rtl))
        assertEquals(4f, nativeRateKeyboardTarget(Key.DirectionUp, 3f, 5, false, LayoutDirection.Ltr))
        assertEquals(2f, nativeRateKeyboardTarget(Key.DirectionDown, 3f, 5, false, LayoutDirection.Ltr))
        assertEquals(0f, nativeRateKeyboardTarget(Key.MoveHome, 3f, 5, true, LayoutDirection.Ltr))
        assertEquals(5f, nativeRateKeyboardTarget(Key.MoveEnd, 3f, 5, true, LayoutDirection.Ltr))
        assertNull(nativeRateKeyboardTarget(Key.Enter, 3f, 5, true, LayoutDirection.Ltr))

        assertEquals(3.5f, nativeRateQuantizeProgress(3.26f, 5, allowHalf = true))
        assertEquals(3f, nativeRateQuantizeProgress(3.26f, 5, allowHalf = false))
        assertEquals(4, nativeRateSemanticsSteps(5, allowHalf = false))
        assertEquals(9, nativeRateSemanticsSteps(5, allowHalf = true))
        assertEquals(0, nativeRateSemanticsSteps(0, allowHalf = true))
        assertEquals("3.5 / 5", nativeRateStateDescription(3.5f, 5))
        assertEquals("3 / 5", nativeRateStateDescription(3f, 5))
    }

    @Test
    fun customSizeFallsBackWhenItCannotProduceAVisibleItem() {
        assertEquals(24.dp, nativeRateResolveCustomSize((-1).dp, 24.dp))
        assertEquals(24.dp, nativeRateResolveCustomSize(Float.NaN.dp, 24.dp))
        assertEquals(18.dp, nativeRateResolveCustomSize(18.dp, 24.dp))
    }
}

package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeCarouselTest {
    @Test
    fun pointerTypeSeparatesTouchableFromMouseDraggable() {
        assertTrue(nativeCarouselPointerDragEnabled(PointerType.Touch, draggable = false, touchable = true))
        assertTrue(nativeCarouselPointerDragEnabled(PointerType.Stylus, draggable = false, touchable = true))
        assertFalse(nativeCarouselPointerDragEnabled(PointerType.Mouse, draggable = false, touchable = true))
        assertTrue(nativeCarouselPointerDragEnabled(PointerType.Mouse, draggable = true, touchable = false))
        assertFalse(nativeCarouselPointerDragEnabled(PointerType.Touch, draggable = true, touchable = false))
    }

    @Test
    fun horizontalDragUsesLogicalMainAxisInRtl() {
        val offset = Offset(24f, 9f)
        assertEquals(
            24f,
            nativeCarouselMainAxisDelta(NativeCarouselDirection.Horizontal, LayoutDirection.Ltr, offset),
        )
        assertEquals(
            -24f,
            nativeCarouselMainAxisDelta(NativeCarouselDirection.Horizontal, LayoutDirection.Rtl, offset),
        )
        assertEquals(
            9f,
            nativeCarouselMainAxisDelta(NativeCarouselDirection.Vertical, LayoutDirection.Rtl, offset),
        )
    }

    @Test
    fun hoverDotsFallBackToClickWithoutMouseHover() {
        assertEquals(
            NativeCarouselTrigger.Click,
            nativeCarouselTriggerForCapabilities(NativeCarouselTrigger.Hover, supportsMouseHover = false),
        )
        assertEquals(
            NativeCarouselTrigger.Hover,
            nativeCarouselTriggerForCapabilities(NativeCarouselTrigger.Hover, supportsMouseHover = true),
        )
    }

    @Test
    fun keyboardMappingMatchesNaiveAndIgnoresCrossAxisKeys() {
        assertEquals(
            NativeCarouselKeyboardAction.Previous,
            nativeCarouselKeyboardAction(NativeCarouselDirection.Horizontal, Key.DirectionLeft),
        )
        assertEquals(
            NativeCarouselKeyboardAction.Next,
            nativeCarouselKeyboardAction(NativeCarouselDirection.Horizontal, Key.DirectionRight),
        )
        assertEquals(
            NativeCarouselKeyboardAction.None,
            nativeCarouselKeyboardAction(NativeCarouselDirection.Horizontal, Key.DirectionDown),
        )
        assertEquals(
            NativeCarouselKeyboardAction.Previous,
            nativeCarouselKeyboardAction(NativeCarouselDirection.Vertical, Key.DirectionDown),
        )
        assertEquals(
            NativeCarouselKeyboardAction.Next,
            nativeCarouselKeyboardAction(NativeCarouselDirection.Vertical, Key.DirectionUp),
        )
        assertEquals(
            NativeCarouselKeyboardAction.None,
            nativeCarouselKeyboardAction(NativeCarouselDirection.Vertical, Key.DirectionLeft),
        )
        assertEquals(
            NativeCarouselKeyboardAction.Previous,
            nativeCarouselKeyboardAction(NativeCarouselDirection.Vertical, Key.PageDown),
        )
        assertEquals(
            NativeCarouselKeyboardAction.Next,
            nativeCarouselKeyboardAction(NativeCarouselDirection.Horizontal, Key.PageUp),
        )
        assertEquals(
            NativeCarouselKeyboardAction.Select,
            nativeCarouselKeyboardAction(NativeCarouselDirection.Horizontal, Key.Enter),
        )
    }

    @Test
    fun directTargetsClampWhileLoopNavigationWraps() {
        assertEquals(0, nativeCarouselBoundedIndex(-1, total = 4, loopNavigation = false))
        assertEquals(3, nativeCarouselBoundedIndex(9, total = 4, loopNavigation = false))
        assertEquals(3, nativeCarouselBoundedIndex(-1, total = 4, loopNavigation = true))
        assertEquals(1, nativeCarouselBoundedIndex(5, total = 4, loopNavigation = true))
        assertEquals(0, nativeCarouselBoundedIndex(5, total = 0, loopNavigation = true))
    }

    @Test
    fun displayTotalSupportsFractionalAndAutoSlides() {
        val slides = List(6) { index -> NativeCarouselSlide(key = index) {} }
        assertEquals(
            4,
            nativeCarouselDisplayTotal(
                total = 6,
                slidesPerView = 3f,
                centeredSlides = false,
                effect = NativeCarouselEffect.Slide,
                slides = slides,
                direction = NativeCarouselDirection.Horizontal,
                viewportMainPx = 300,
                spacePx = 0f,
            ),
        )
        assertEquals(
            6,
            nativeCarouselDisplayTotal(
                total = 6,
                slidesPerView = 1.5f,
                centeredSlides = false,
                effect = NativeCarouselEffect.Slide,
                slides = slides,
                direction = NativeCarouselDirection.Horizontal,
                viewportMainPx = 300,
                spacePx = 0f,
            ),
        )
    }

    @Test
    fun dragDestinationUsesMeasuredViewGeometry() {
        val fixedSlides = List(6) { index -> NativeCarouselSlide(key = index) {} }
        assertEquals(
            2,
            nativeCarouselDragDestination(
                currentIndex = 0,
                dragOffsetPx = -220f,
                viewportMainPx = 300,
                displayTotal = 4,
                slides = fixedSlides,
                slidesPerView = 3f,
                centeredSlides = false,
                direction = NativeCarouselDirection.Horizontal,
                spacePx = 0f,
            ),
        )

        val autoSlides = listOf(
            NativeCarouselSlide(key = 0, widthFraction = 0.6f) {},
            NativeCarouselSlide(key = 1, widthFraction = 0.2f) {},
            NativeCarouselSlide(key = 2, widthFraction = 0.4f) {},
            NativeCarouselSlide(key = 3, widthFraction = 0.1f) {},
        )
        assertEquals(
            1,
            nativeCarouselDragDestination(
                currentIndex = 0,
                dragOffsetPx = -25f,
                viewportMainPx = 100,
                displayTotal = 2,
                slides = autoSlides,
                slidesPerView = null,
                centeredSlides = false,
                direction = NativeCarouselDirection.Horizontal,
                spacePx = 0f,
            ),
        )
    }

    @Test
    fun autoplayNeverRunsFasterThanTransitionOrFrameBudget() {
        assertEquals(300L, nativeCarouselAutoplayDelay(intervalMillis = 10L, transitionDurationMillis = 300))
        assertEquals(5_000L, nativeCarouselAutoplayDelay(intervalMillis = 5_000L, transitionDurationMillis = 300))
        assertEquals(16L, nativeCarouselAutoplayDelay(intervalMillis = -1L, transitionDurationMillis = -1))
    }

    @Test
    fun dslKeepsExplicitKeysAndFractions() {
        val scope = NativeCarouselDslScope()
        scope.item(key = "hero", widthFraction = 0.6f) {}
        scope.item(heightFraction = 0.4f) {}

        assertEquals(listOf("hero", 1), scope.items.map { it.key })
        assertEquals(0.6f, scope.items[0].widthFraction)
        assertEquals(0.4f, scope.items[1].heightFraction)
    }
}

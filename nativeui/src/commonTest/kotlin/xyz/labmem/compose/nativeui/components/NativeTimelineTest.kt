package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class NativeTimelineTest {
    @Test
    fun iconTopUsesResolvedFontScaledLineHeight() {
        assertEquals(
            4.dp,
            nativeTimelineIconTop(
                titleMarginTop = 1.dp,
                titleLineHeight = 20.dp,
                iconSize = 14.dp,
            ),
        )
        assertEquals(
            (-3).dp,
            nativeTimelineIconTop(
                titleMarginTop = (-2).dp,
                titleLineHeight = 12.dp,
                iconSize = 14.dp,
            ),
        )
    }

    @Test
    fun horizontalLineFollowsLayoutDirection() {
        assertEquals(
            16f to 100f,
            nativeTimelineHorizontalLineBounds(100f, 16f, LayoutDirection.Ltr),
        )
        assertEquals(
            84f to 0f,
            nativeTimelineHorizontalLineBounds(100f, 16f, LayoutDirection.Rtl),
        )
        assertEquals(
            20f to 20f,
            nativeTimelineHorizontalLineBounds(20f, 30f, LayoutDirection.Ltr),
        )
        assertEquals(
            0f to 0f,
            nativeTimelineHorizontalLineBounds(20f, 30f, LayoutDirection.Rtl),
        )
    }

    @Test
    fun dslPreservesItemOrderAndDefaults() {
        val scope = NativeTimelineScope()
        scope.item(content = "first")
        scope.item(
            title = "second",
            time = 42,
            type = NativeTimelineItemType.Warning,
            lineType = NativeTimelineLineType.Dashed,
            key = "event-2",
        )

        assertEquals(2, scope.items.size)
        assertEquals("first", scope.items[0].content)
        assertEquals("second", scope.items[1].title)
        assertEquals(42, scope.items[1].time)
        assertEquals(NativeTimelineItemType.Warning, scope.items[1].type)
        assertEquals(NativeTimelineLineType.Dashed, scope.items[1].lineType)
        assertEquals("event-2", scope.items[1].key)
    }
}

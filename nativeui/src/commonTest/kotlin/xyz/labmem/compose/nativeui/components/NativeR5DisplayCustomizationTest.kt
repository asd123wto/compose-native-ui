package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import kotlin.test.*

class NativeR5DisplayCustomizationTest {
    @Test
    fun styleResolversCoverDisplayAndScrollingFamilies() {
        val calendar = NativeCalendarPartStyle { Modifier }
        val image = NativeImagePartStyle { Modifier }
        val list = NativeListPartStyle { Modifier }
        val table = NativeTablePartStyle { Modifier }
        val descriptions = NativeDescriptionsPartStyle { Modifier }
        val timeline = NativeTimelinePartStyle { Modifier }
        val infinite = NativeInfiniteScrollPartStyle { Modifier }
        val heatmap = NativeHeatmapPartStyle { Modifier }
        val scrollbar = NativeScrollbarPartStyle { Modifier }
        val virtualList = NativeVirtualListPartStyle { Modifier }
        val split = NativeSplitPartStyle { Modifier }
        val watermark = NativeWatermarkPartStyle { Modifier }

        assertSame(calendar, NativeCalendarStyle(cell = calendar).resolve(NativeCalendarPart.Cell))
        assertSame(image, NativeImageStyle(action = image).resolve(NativeImagePart.Action))
        assertSame(list, NativeListStyle(suffix = list).resolve(NativeListPart.Suffix))
        assertSame(table, NativeTableStyle(dataCell = table).resolve(NativeTablePart.DataCell))
        assertSame(descriptions, NativeDescriptionsStyle(content = descriptions).resolve(NativeDescriptionsPart.Content))
        assertSame(timeline, NativeTimelineStyle(line = timeline).resolve(NativeTimelinePart.Line))
        assertSame(infinite, NativeInfiniteScrollStyle(content = infinite).resolve(NativeInfiniteScrollPart.Content))
        assertSame(heatmap, NativeHeatmapStyle(cell = heatmap).resolve(NativeHeatmapPart.Cell))
        assertSame(scrollbar, NativeScrollbarStyle(verticalThumb = scrollbar).resolve(NativeScrollbarPart.VerticalThumb))
        assertSame(virtualList, NativeVirtualListStyle(item = virtualList).resolve(NativeVirtualListPart.Item))
        assertSame(split, NativeSplitStyle(trigger = split).resolve(NativeSplitPart.Trigger))
        assertSame(watermark, NativeWatermarkStyle(overlay = watermark).resolve(NativeWatermarkPart.Overlay))
    }

    @Test
    fun repeatedResolversReceiveStableKeysAndPositions() {
        val scopes = mutableListOf<Any>()
        val fixed = NativeInteractions(onClick = {})
        val calendar = NativeCalendarPartScope(NativeCalendarPart.Cell, timestamp = 1_720_000_000_000L, index = 9)
        val list = NativeListPartScope(NativeListPart.Item, key = "row-8", index = 7)
        val table = NativeTablePartScope(NativeTablePart.DataCell, rowIndex = 3, columnIndex = 2)
        val descriptions = NativeDescriptionsPartScope(NativeDescriptionsPart.Label, rowIndex = 2, itemIndex = 5)
        val timeline = NativeTimelinePartScope(NativeTimelinePart.Marker, key = "event-4", index = 3)
        val heatmap = NativeHeatmapPartScope(NativeHeatmapPart.Cell, timestamp = 1_720_000_000_000L, rowIndex = 1, columnIndex = 4)
        val virtualList = NativeVirtualListPartScope(NativeVirtualListPart.Item, key = "virtual-12", index = 11)

        assertSame(fixed, NativeCalendarInteractions(cell = NativeCalendarPartInteractions { scopes += it; fixed }).resolve(calendar))
        assertSame(fixed, NativeListInteractions(item = NativeListPartInteractions { scopes += it; fixed }).resolve(list))
        assertSame(fixed, NativeTableInteractions(dataCell = NativeTablePartInteractions { scopes += it; fixed }).resolve(table))
        assertSame(fixed, NativeDescriptionsInteractions(label = NativeDescriptionsPartInteractions { scopes += it; fixed }).resolve(descriptions))
        assertSame(fixed, NativeTimelineInteractions(marker = NativeTimelinePartInteractions { scopes += it; fixed }).resolve(timeline))
        assertSame(fixed, NativeHeatmapInteractions(cell = NativeHeatmapPartInteractions { scopes += it; fixed }).resolve(heatmap))
        assertSame(fixed, NativeVirtualListInteractions(item = NativeVirtualListPartInteractions { scopes += it; fixed }).resolve(virtualList))
        assertEquals(listOf(calendar, list, table, descriptions, timeline, heatmap, virtualList), scopes)
    }

    @Test
    fun statesExposeLoadingScrollingAndDragStatus() {
        val calendar = nativeCalendarPartState(
            scope = NativeCalendarPartScope(NativeCalendarPart.Cell, timestamp = 10L, index = 2),
            panelYear = 2026,
            panelMonth = 7,
            selected = true,
            inCurrentMonth = true,
            current = true,
        )
        val image = nativeImagePartState(
            scope = NativeImagePartScope(NativeImagePart.Preview),
            objectFit = NativeImageObjectFit.Contain,
            loaded = true,
            failed = false,
            previewable = true,
            previewVisible = true,
        )
        val scrollbar = nativeScrollbarPartState(
            part = NativeScrollbarPart.VerticalThumb,
            xScrollable = true,
            verticalOverflow = true,
            horizontalOverflow = true,
            dragging = true,
        )
        val virtualList = nativeVirtualListPartState(
            scope = NativeVirtualListPartScope(NativeVirtualListPart.Item, key = "item", index = 1),
            dynamicSizing = true,
            scrolling = true,
        )
        val split = nativeSplitPartState(
            part = NativeSplitPart.Trigger,
            direction = NativeSplitDirection.Horizontal,
            disabled = false,
            dragging = true,
        )

        assertEquals(2026, calendar.panelYear)
        assertTrue(calendar.selected && calendar.inCurrentMonth && calendar.current)
        assertTrue(image.loaded && image.expanded)
        assertTrue(scrollbar.verticalOverflow && scrollbar.horizontalOverflow && scrollbar.dragging)
        assertTrue(virtualList.dynamicSizing && virtualList.scrolling)
        assertTrue(split.dragging)
    }

    @Test
    fun displayClickRunsBuiltInBeforePartAndRoot() {
        val calls = mutableListOf<String>()
        val root = NativeTimelinePartScope(NativeTimelinePart.Root)
        val marker = NativeTimelinePartScope(NativeTimelinePart.Marker, key = "release", index = 2)
        val dispatcher = NativePartInteractionDispatcher(root).apply {
            resolveInteractions = { scope ->
                when (scope) {
                    marker -> NativeInteractions(onClick = { calls += "marker" })
                    root -> NativeInteractions(onClick = { calls += "root" })
                    else -> null
                }
            }
        }
        dispatcher.tracker.rememberPrimary(pointerSnapshot(marker))
        dispatcher.performClick(marker) { calls += "built-in" }
        assertEquals(listOf("built-in", "marker", "root"), calls)
    }

    @Test
    fun infiniteScrollDoesNotInventLoadingOrFinishedAnatomy() {
        assertEquals(listOf(NativeInfiniteScrollPart.Root, NativeInfiniteScrollPart.Content), NativeInfiniteScrollPart.entries)
        val state = nativeInfiniteScrollPartState(
            part = NativeInfiniteScrollPart.Content,
            loading = true,
            hasMore = false,
            nearBottom = true,
        )
        assertTrue(state.loading && state.nearBottom)
        assertFalse(state.hasMore)
    }

    private fun <P : Any> pointerSnapshot(part: P) = NativePartPointerSnapshot(
        part = part,
        position = Offset.Zero,
        button = NativePointerButton.Primary,
        modifiers = NativeKeyModifiers(),
    )
}

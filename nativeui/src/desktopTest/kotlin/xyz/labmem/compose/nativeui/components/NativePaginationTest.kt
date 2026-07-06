package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeResponsiveMode
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Regression tests for NativePagination item generation.
 *
 * @author ltty
 */
class NativePaginationTest {
    @Test
    fun itemCountTakesPriorityWhenResolvingPageCount() {
        assertEquals(
            5,
            nativePaginationPageCount(
                itemCount = 41,
                pageCount = 2,
                defaultPageCount = 1,
                pageSize = 10,
            ),
        )
    }

    @Test
    fun pageCountNeverDropsBelowOne() {
        assertEquals(1, nativePaginationPageCount(itemCount = 0, pageCount = null, defaultPageCount = 8, pageSize = 10))
        assertEquals(1, nativePaginationPageCount(itemCount = null, pageCount = 0, defaultPageCount = 8, pageSize = 10))
        assertEquals(8, nativePaginationPageCount(itemCount = null, pageCount = null, defaultPageCount = 8, pageSize = 10))
    }

    @Test
    fun defaultPageSizeUsesExplicitThenFirstOptionThenTen() {
        assertEquals(
            20,
            nativePaginationDefaultPageSize(
                defaultPageSize = 20,
                pageSizes = listOf(NativePaginationSizeOption(value = 10)),
            ),
        )
        assertEquals(
            30,
            nativePaginationDefaultPageSize(
                defaultPageSize = null,
                pageSizes = listOf(NativePaginationSizeOption(value = 30)),
            ),
        )
        assertEquals(10, nativePaginationDefaultPageSize(defaultPageSize = null, pageSizes = emptyList()))
    }

    @Test
    fun pageItemsMatchNaiveMiddleSplitShape() {
        val info = nativePaginationCreatePageItemsInfo(
            currentPage = 8,
            pageCount = 20,
            pageSlot = 9,
            showQuickJumpDropdown = true,
        )

        assertEquals(true, info.hasFastBackward)
        assertEquals(true, info.hasFastForward)
        assertEquals(5, info.fastBackwardTo)
        assertEquals(11, info.fastForwardTo)
        assertEquals(
            listOf("1", "fast-backward", "6", "7", "8", "9", "10", "fast-forward", "20"),
            info.items.map { item ->
                when (item.type) {
                    NativePaginationItemType.Page -> item.page.toString()
                    NativePaginationItemType.FastBackward -> "fast-backward"
                    NativePaginationItemType.FastForward -> "fast-forward"
                    NativePaginationItemType.Previous -> "previous"
                    NativePaginationItemType.Next -> "next"
                }
            },
        )
        assertEquals(listOf(2, 3, 4, 5), info.items.first { it.type == NativePaginationItemType.FastBackward }.options)
        assertEquals(listOf(11, 12, 13, 14, 15, 16, 17, 18, 19), info.items.first { it.type == NativePaginationItemType.FastForward }.options)
    }

    @Test
    fun smallPageCountsRenderDirectPages() {
        assertEquals(
            listOf(1),
            nativePaginationCreatePageItemsInfo(1, 1, 9, true).items.mapNotNull { it.page },
        )
        assertEquals(
            listOf(1, 2),
            nativePaginationCreatePageItemsInfo(2, 2, 9, true).items.mapNotNull { it.page },
        )
    }

    @Test
    fun quickJumpDropdownSwitchControlsFastItemOptions() {
        val info = nativePaginationCreatePageItemsInfo(
            currentPage = 8,
            pageCount = 20,
            pageSlot = 9,
            showQuickJumpDropdown = false,
        )

        assertEquals(null, info.items.first { it.type == NativePaginationItemType.FastBackward }.options)
        assertEquals(null, info.items.first { it.type == NativePaginationItemType.FastForward }.options)
    }

    @Test
    fun responsivePaginationCondensesAuxiliaryControls() {
        assertEquals(
            NativePaginationResponsiveState(
                simple = true,
                pageSlot = 5,
                showSizePicker = false,
                showQuickJumper = false,
                scrollable = false,
            ),
            nativePaginationResolveResponsive(
                simple = false,
                showSizePicker = true,
                showQuickJumper = true,
                pageSlot = 9,
                responsive = NativeResponsiveMode.Auto,
                width = 480.dp,
            ),
        )
        assertEquals(
            NativePaginationResponsiveState(
                simple = false,
                pageSlot = 5,
                showSizePicker = false,
                showQuickJumper = false,
                scrollable = true,
            ),
            nativePaginationResolveResponsive(
                simple = false,
                showSizePicker = true,
                showQuickJumper = true,
                pageSlot = 9,
                responsive = NativeResponsiveMode.Auto,
                width = 640.dp,
            ),
        )
        assertEquals(
            NativePaginationResponsiveState(
                simple = false,
                pageSlot = 9,
                showSizePicker = true,
                showQuickJumper = true,
                scrollable = false,
            ),
            nativePaginationResolveResponsive(
                simple = false,
                showSizePicker = true,
                showQuickJumper = true,
                pageSlot = 9,
                responsive = NativeResponsiveMode.Off,
                width = 320.dp,
            ),
        )
    }
}

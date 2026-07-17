package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.input.pointer.PointerType
import kotlin.test.*

class NativeDataTableVirtualColumnsTest {
    private data class Row(val value: Int)

    @Test
    fun rowPressAcceptsTouchAndStylusWithoutMouseButtonState() {
        assertTrue(nativeDataTableAcceptsRowPress(PointerType.Touch, primaryButtonPressed = false))
        assertTrue(nativeDataTableAcceptsRowPress(PointerType.Stylus, primaryButtonPressed = false))
        assertTrue(nativeDataTableAcceptsRowPress(PointerType.Eraser, primaryButtonPressed = false))
        assertTrue(nativeDataTableAcceptsRowPress(PointerType.Mouse, primaryButtonPressed = true))
        assertFalse(nativeDataTableAcceptsRowPress(PointerType.Mouse, primaryButtonPressed = false))
    }

    @Test
    fun rowFeedbackSupportsHoverAndTouchPress() {
        assertTrue(nativeDataTableRowShowsInteractionFeedback(hovered = true, pressed = false))
        assertTrue(nativeDataTableRowShowsInteractionFeedback(hovered = false, pressed = true))
        assertFalse(nativeDataTableRowShowsInteractionFeedback(hovered = false, pressed = false))
    }

    @Test
    fun lastRowBorderFollowsExplicitAndLegacyBorderSettings() {
        assertFalse(
            nativeDataTableShouldDrawRowBottom(
                isLastRow = true,
                singleColumn = false,
                bordered = true,
                bottomBordered = false,
                lastRowBordered = false,
            ),
        )
        assertTrue(
            nativeDataTableShouldDrawRowBottom(
                isLastRow = true,
                singleColumn = false,
                bordered = true,
                bottomBordered = false,
                lastRowBordered = true,
            ),
        )
        assertTrue(
            nativeDataTableShouldDrawRowBottom(
                isLastRow = true,
                singleColumn = false,
                bordered = false,
                bottomBordered = true,
                lastRowBordered = false,
            ),
        )
        assertFalse(
            nativeDataTableShouldDrawRowBottom(
                isLastRow = true,
                singleColumn = true,
                bordered = true,
                bottomBordered = true,
                lastRowBordered = true,
            ),
        )
        assertTrue(
            nativeDataTableShouldDrawRowBottom(
                isLastRow = false,
                singleColumn = false,
                bordered = true,
                bottomBordered = false,
                lastRowBordered = false,
            ),
        )
    }

    @Test
    fun controllerSortRejectsUnknownAndUnsortableColumns() {
        val columns = listOf(
            NativeDataTableColumn<Row>(key = "plain", value = { it.value }),
            NativeDataTableColumn<Row>(key = "remote", sortable = true, value = { it.value }),
            NativeDataTableColumn<Row>(
                key = "local",
                sorter = compareBy { it.value },
                sorterPriority = 4,
                value = { it.value },
            ),
            NativeDataTableColumn<Row>(key = "selection", type = NativeDataTableColumnType.Selection),
        )

        assertNull(nativeDataTableResolveControllerSortCommand(columns, "missing", NativeDataTableSortOrder.Ascend))
        assertNull(nativeDataTableResolveControllerSortCommand(columns, "plain", NativeDataTableSortOrder.Ascend))
        assertNull(nativeDataTableResolveControllerSortCommand(columns, "selection", NativeDataTableSortOrder.Ascend))
        assertEquals(
            NativeDataTableResolvedSortCommand(
                columnKey = "remote",
                state = NativeDataTableSortState("remote", NativeDataTableSortOrder.Ascend),
            ),
            nativeDataTableResolveControllerSortCommand(columns, "remote", NativeDataTableSortOrder.Ascend),
        )
        assertEquals(
            NativeDataTableResolvedSortCommand(
                columnKey = "local",
                state = NativeDataTableSortState("local", NativeDataTableSortOrder.Descend, priority = 4),
            ),
            nativeDataTableResolveControllerSortCommand(columns, "local", NativeDataTableSortOrder.Descend),
        )
        assertEquals(
            NativeDataTableResolvedSortCommand(columnKey = "local", state = null),
            nativeDataTableResolveControllerSortCommand(columns, "local", order = null),
        )
    }

    @Test
    fun virtualScrollTopMapsToVariableHeightRowAndOffset() {
        val offsets = listOf(0, 40, 100, 180)

        assertEquals(
            NativeDataTableVirtualScrollTarget(index = 0, offsetPx = 0),
            nativeDataTableVirtualScrollTarget(offsets, requestedTopPx = -20),
        )
        assertEquals(
            NativeDataTableVirtualScrollTarget(index = 1, offsetPx = 10),
            nativeDataTableVirtualScrollTarget(offsets, requestedTopPx = 50),
        )
        assertEquals(
            NativeDataTableVirtualScrollTarget(index = 2, offsetPx = 80),
            nativeDataTableVirtualScrollTarget(offsets, requestedTopPx = 999),
        )
        assertEquals(
            NativeDataTableVirtualScrollTarget(index = 0, offsetPx = 0),
            nativeDataTableVirtualScrollTarget(emptyList(), requestedTopPx = 50),
        )
    }

    @Test
    fun allRowsIncludesCollapsedTreeDescendantsInStableOrder() {
        data class TreeRow(val id: Int, val children: List<TreeRow> = emptyList())
        val rows = listOf(
            TreeRow(1, children = listOf(TreeRow(2), TreeRow(3, children = listOf(TreeRow(4))))),
            TreeRow(5),
        )

        assertEquals(
            listOf(1, 2, 3, 4, 5),
            nativeDataTableAllRows(rows) { it.children }.map { it.id },
        )
    }

    @Test
    fun includesColumnsIntersectingViewport() {
        assertEquals(
            setOf(1),
            nativeDataTableVirtualColumnIndices(
                columnWidthsPx = listOf(100, 100, 100, 100),
                fixedColumnIndices = emptySet(),
                horizontalScrollPx = 100,
                viewportWidthPx = 100,
                overscanPx = 0,
            ),
        )
    }

    @Test
    fun includesOverscanOnBothSides() {
        assertEquals(
            setOf(0, 1, 2),
            nativeDataTableVirtualColumnIndices(
                columnWidthsPx = listOf(100, 100, 100, 100),
                fixedColumnIndices = emptySet(),
                horizontalScrollPx = 100,
                viewportWidthPx = 100,
                overscanPx = 50,
            ),
        )
    }

    @Test
    fun alwaysIncludesFixedColumns() {
        assertEquals(
            setOf(0, 2, 4),
            nativeDataTableVirtualColumnIndices(
                columnWidthsPx = List(5) { 100 },
                fixedColumnIndices = setOf(0, 4),
                horizontalScrollPx = 200,
                viewportWidthPx = 100,
                overscanPx = 0,
            ),
        )
    }

    @Test
    fun clipsAtRightEdge() {
        assertEquals(
            setOf(3, 4),
            nativeDataTableVirtualColumnIndices(
                columnWidthsPx = List(5) { 100 },
                fixedColumnIndices = emptySet(),
                horizontalScrollPx = 350,
                viewportWidthPx = 100,
                overscanPx = 0,
            ),
        )
    }

    @Test
    fun keepsAllColumnsUntilViewportIsMeasured() {
        assertEquals(
            setOf(0, 1, 2),
            nativeDataTableVirtualColumnIndices(
                columnWidthsPx = listOf(100, 100, 100),
                fixedColumnIndices = emptySet(),
                horizontalScrollPx = 100,
                viewportWidthPx = 0,
            ),
        )
    }

    @Test
    fun emptyWidthsProduceNoColumns() {
        assertEquals(
            emptySet(),
            nativeDataTableVirtualColumnIndices(
                columnWidthsPx = emptyList(),
                fixedColumnIndices = setOf(0),
                horizontalScrollPx = 0,
                viewportWidthPx = 100,
            ),
        )
    }
}

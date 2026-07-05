package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Regression tests for NativeTable sorting and selection helpers.
 *
 * @author ltty
 */
class NativeTableTest {
    @Test
    fun columnCountUsesLargestRowAcrossHeaderAndBody() {
        val headers = listOf(NativeTableRow(listOf(NativeTableCell("A"), NativeTableCell("B"))))
        val body = listOf(NativeTableRow(listOf(NativeTableCell("1"), NativeTableCell("2"), NativeTableCell("3"))))

        assertEquals(3, nativeTableColumnCount(headers, body))
    }

    @Test
    fun normalizeRowsPadsMissingCells() {
        val rows = listOf(NativeTableRow(listOf(NativeTableCell("A"))))
        val normalized = nativeTableNormalizeRows(rows, columnCount = 3)

        assertEquals(3, normalized.single().cells.size)
        assertEquals("A", normalized.single().cells[0].text)
        assertNull(normalized.single().cells[1].text)
        assertNull(normalized.single().cells[2].text)
    }

    @Test
    fun columnWidthsUseFirstDefinedWidthPerColumn() {
        val headers = listOf(
            NativeTableRow(
                listOf(
                    NativeTableCell("A"),
                    NativeTableCell("B", width = 120.dp),
                ),
            ),
        )
        val body = listOf(
            NativeTableRow(
                listOf(
                    NativeTableCell("1", width = 80.dp),
                    NativeTableCell("2", width = 160.dp),
                ),
            ),
        )

        assertEquals(listOf(80.dp, 120.dp), nativeTableColumnWidths(headers, body, columnCount = 2))
    }

    @Test
    fun resolveColumnWidthsKeepsIntrinsicDifferenceWhenExpanding() {
        val widths = nativeTableResolveColumnWidths(
            explicitWidthsPx = listOf(null, null, null),
            intrinsicWidthsPx = listOf(40, 120, 80),
            availableWidthPx = 360,
        )

        assertEquals(360, widths.sum())
        assertTrue(widths[1] > widths[2])
        assertTrue(widths[2] > widths[0])
    }

    @Test
    fun resolveColumnWidthsDoesNotOverExpandShortIntrinsicColumns() {
        val widths = nativeTableResolveColumnWidths(
            explicitWidthsPx = listOf(null, null, null, null, null),
            intrinsicWidthsPx = listOf(72, 84, 80, 20, 140),
            availableWidthPx = 640,
        )

        assertEquals(640, widths.sum())
        assertTrue(widths[3] < widths[0])
        assertTrue(widths[3] < widths[4])
    }

    @Test
    fun resolveColumnWidthsPreservesExplicitWidthAndExpandsFlexibleColumns() {
        val widths = nativeTableResolveColumnWidths(
            explicitWidthsPx = listOf(100, null, null),
            intrinsicWidthsPx = listOf(20, 70, 30),
            availableWidthPx = 260,
        )

        assertEquals(260, widths.sum())
        assertEquals(100, widths[0])
        assertTrue(widths[1] > widths[2])
    }

    @Test
    fun resolveColumnWidthsShrinksFlexibleColumnsWhenSpaceIsTight() {
        val widths = nativeTableResolveColumnWidths(
            explicitWidthsPx = listOf(120, null, null),
            intrinsicWidthsPx = listOf(20, 140, 60),
            availableWidthPx = 240,
        )

        assertEquals(240, widths.sum())
        assertEquals(120, widths[0])
        assertTrue(widths[1] > widths[2])
    }
}

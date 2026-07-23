package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import xyz.labmem.compose.nativeui.theme.NativeTheme
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Regression tests for NativeDataTable sorting, selection, and layout helpers.
 *
 * @author ltty
 */
class NativeDataTableTest {
    private data class Row(
        val id: Int,
        val name: String,
        val status: String,
        val score: Int,
        val children: List<Row> = emptyList(),
    )

    private val rows = listOf(
        Row(1, "Alpha", "open", 10),
        Row(2, "Beta", "closed", 30),
        Row(3, "Gamma", "open", 20),
        Row(4, "Delta", "archived", 40),
    )

    private val columns = listOf(
        NativeDataTableColumn<Row>(
            key = "name",
            title = "Name",
            value = { it.name },
            sorter = compareBy { it.name },
        ),
        NativeDataTableColumn<Row>(
            key = "status",
            title = "Status",
            value = { it.status },
            filterOptions = listOf(
                NativeDataTableFilterOption("Open", "open"),
                NativeDataTableFilterOption("Closed", "closed"),
            ),
            filter = { value, row -> row.status == value },
        ),
        NativeDataTableColumn<Row>(
            key = "score",
            title = "Score",
            value = { it.score },
            sorter = compareBy { it.score },
        ),
    )

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun rowPropsClickCoversTextAndWhitespaceAcrossTheWholeRow() {
        var rowBounds = Rect.Zero
        var clickCount = 0
        val activations = mutableListOf<NativeDataTableRowActivation<Row>>()
        val scene = ImageComposeScene(
            width = 600,
            height = 120,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeDataTable(
                    modifier = Modifier.width(600.dp),
                    columns = listOf(
                        NativeDataTableColumn<Row>(
                            key = "name",
                            title = "Name",
                            width = 200.dp,
                            value = { it.name },
                        ),
                        NativeDataTableColumn(
                            key = "status",
                            title = "Status",
                            width = 200.dp,
                            value = { it.status },
                        ),
                        NativeDataTableColumn(
                            key = "score",
                            title = "Score",
                            width = 200.dp,
                            value = { it.score },
                        ),
                    ),
                    data = rows.take(1),
                    rowKey = { it.id },
                    scrollX = 600.dp,
                    rowProps = { row, _ ->
                        NativeDataTableRowProps(
                            modifier = Modifier.onGloballyPositioned { rowBounds = it.boundsInRoot() },
                            onClick = { clicked ->
                                assertEquals(row.id, clicked.id)
                                clickCount++
                            },
                        )
                    },
                    onRowActivation = activations::add,
                )
            }
        }

        try {
            scene.render()
            assertTrue(rowBounds.width > 500f, "Expected a full-width data row, got $rowBounds")
            val y = rowBounds.center.y

            listOf(
                rowBounds.left + 20f,
                rowBounds.left + 150f,
                rowBounds.right - 20f,
            ).forEach { x ->
                scene.clickAt(Offset(x, y))
            }

            assertEquals(3, clickCount)
            assertEquals(3, activations.size)
            assertTrue(activations.all { !it.consumedByChild && it.sourceColumnKey != null })
            assertEquals(listOf("name", "name", "score"), activations.map { it.sourceColumnKey })
            assertTrue(activations.all { it.pointer.positionInWindow != null })
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun draggingDefaultTextSelectsWithoutFiringRowClick() {
        val selectableRow = rows.first().copy(name = "Alpha Beta Gamma Delta Epsilon")
        var rowBounds = Rect.Zero
        var rowClickCount = 0
        val scene = ImageComposeScene(
            width = 600,
            height = 120,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeDataTable(
                    modifier = Modifier.width(600.dp),
                    columns = listOf(
                        NativeDataTableColumn<Row>(
                            key = "name",
                            title = "Name",
                            width = 600.dp,
                            value = { it.name },
                        ),
                    ),
                    data = listOf(selectableRow),
                    rowKey = { it.id },
                    scrollX = 600.dp,
                    rowProps = { row, _ ->
                        NativeDataTableRowProps(
                            modifier = Modifier.onGloballyPositioned { rowBounds = it.boundsInRoot() },
                            onClick = { clicked ->
                                assertEquals(row.id, clicked.id)
                                rowClickCount++
                            },
                        )
                    },
                )
            }
        }

        try {
            scene.render()
            val start = Offset(rowBounds.left + 16f, rowBounds.center.y)
            val end = Offset(rowBounds.left + 170f, rowBounds.center.y)
            scene.moveTo(start)
            val beforeSelectionPixels = scene.render().nativeSelectionPixelCount(rowBounds)

            scene.dragFromTo(start, end)
            val afterSelectionPixels = scene.render().nativeSelectionPixelCount(rowBounds)

            assertEquals(0, rowClickCount)
            assertTrue(
                afterSelectionPixels > beforeSelectionPixels + 20,
                "Expected a visible text selection highlight, before=$beforeSelectionPixels after=$afterSelectionPixels",
            )
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun selectionControlClickDoesNotAlsoFireRowClick() {
        var rowBounds = Rect.Zero
        var rowClickCount = 0
        var selectionUpdateCount = 0
        val activations = mutableListOf<NativeDataTableRowActivation<Row>>()
        val scene = ImageComposeScene(
            width = 600,
            height = 120,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeDataTable(
                    modifier = Modifier.width(600.dp),
                    columns = listOf(
                        NativeDataTableColumn<Row>(
                            key = "selection",
                            width = 48.dp,
                            type = NativeDataTableColumnType.Selection,
                        ),
                        NativeDataTableColumn(
                            key = "name",
                            title = "Name",
                            width = 552.dp,
                            value = { it.name },
                        ),
                    ),
                    data = rows.take(1),
                    rowKey = { it.id },
                    scrollX = 600.dp,
                    rowProps = { row, _ ->
                        NativeDataTableRowProps(
                            modifier = Modifier.onGloballyPositioned { rowBounds = it.boundsInRoot() },
                            onClick = { clicked ->
                                assertEquals(row.id, clicked.id)
                                rowClickCount++
                            },
                        )
                    },
                    onUpdateCheckedRowKeys = { keys, _ ->
                        if (rows.first().id in keys) selectionUpdateCount++
                    },
                    onRowActivation = activations::add,
                )
            }
        }

        try {
            scene.render()
            scene.clickAt(Offset(rowBounds.left + 24f, rowBounds.center.y))

            assertEquals(1, selectionUpdateCount)
            assertEquals(0, rowClickCount)
            assertEquals(1, activations.size)
            assertTrue(activations.single().consumedByChild)
            assertEquals("selection", activations.single().sourceColumnKey)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun localPaginationSlotsReceiveTheRealItemCount() {
        var info: NativePaginationInfo? = null
        val scene = ImageComposeScene(
            width = 600,
            height = 260,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeDataTable(
                    modifier = Modifier.width(600.dp),
                    columns = columns,
                    data = rows,
                    rowKey = { it.id },
                    pagination = NativeDataTablePagination(
                        defaultPageSize = 3,
                        prefix = { info = it },
                    ),
                )
            }
        }

        try {
            scene.render()
            assertEquals(4, info?.itemCount)
            assertEquals(0, info?.startIndex)
            assertEquals(2, info?.endIndex)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun expandControlClickDoesNotAlsoFireRowClick() {
        var rowBounds = Rect.Zero
        var rowClickCount = 0
        var expansionUpdateCount = 0
        val scene = ImageComposeScene(
            width = 600,
            height = 120,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeDataTable(
                    modifier = Modifier.width(600.dp),
                    columns = listOf(
                        NativeDataTableColumn<Row>(
                            key = "expand",
                            width = 48.dp,
                            type = NativeDataTableColumnType.Expand,
                            renderExpand = {},
                        ),
                        NativeDataTableColumn(
                            key = "name",
                            title = "Name",
                            width = 552.dp,
                            value = { it.name },
                        ),
                    ),
                    data = rows.take(1),
                    rowKey = { it.id },
                    scrollX = 600.dp,
                    rowProps = { row, _ ->
                        NativeDataTableRowProps(
                            modifier = Modifier.onGloballyPositioned { rowBounds = it.boundsInRoot() },
                            onClick = { clicked ->
                                assertEquals(row.id, clicked.id)
                                rowClickCount++
                            },
                        )
                    },
                    onUpdateExpandedRowKeys = { keys, _ ->
                        if (rows.first().id in keys) expansionUpdateCount++
                    },
                )
            }
        }

        try {
            scene.render()
            scene.clickAt(Offset(rowBounds.left + 24f, rowBounds.center.y))

            assertEquals(1, expansionUpdateCount)
            assertEquals(0, rowClickCount)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun ImageComposeScene.clickAt(position: Offset) {
        moveTo(position)
        render()
        sendPointerEvent(
            eventType = PointerEventType.Press,
            position = position,
            buttons = PointerButtons(isPrimaryPressed = true),
            button = PointerButton.Primary,
        )
        sendPointerEvent(
            eventType = PointerEventType.Release,
            position = position,
            buttons = PointerButtons(),
            button = PointerButton.Primary,
        )
        render()
    }

    private fun assertRect(actual: Rect, left: Float, right: Float) {
        assertTrue(kotlin.math.abs(actual.left - left) < 0.5f, "Expected left=$left, got $actual")
        assertTrue(kotlin.math.abs(actual.right - right) < 0.5f, "Expected right=$right, got $actual")
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun ImageComposeScene.moveTo(position: Offset) {
        sendPointerEvent(
            eventType = PointerEventType.Move,
            position = position,
            buttons = PointerButtons(),
        )
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun ImageComposeScene.dragFromTo(start: Offset, end: Offset) {
        sendPointerEvent(
            eventType = PointerEventType.Press,
            position = start,
            buttons = PointerButtons(isPrimaryPressed = true),
            button = PointerButton.Primary,
        )
        repeat(4) { step ->
            val fraction = (step + 1) / 4f
            sendPointerEvent(
                eventType = PointerEventType.Move,
                position = Offset(
                    x = start.x + (end.x - start.x) * fraction,
                    y = start.y + (end.y - start.y) * fraction,
                ),
                buttons = PointerButtons(isPrimaryPressed = true),
            )
            render()
        }
        sendPointerEvent(
            eventType = PointerEventType.Release,
            position = end,
            buttons = PointerButtons(),
            button = PointerButton.Primary,
        )
        render()
    }

    private fun Image.nativeSelectionPixelCount(bounds: Rect): Int {
        val png = encodeToData(EncodedImageFormat.PNG) ?: return 0
        val image = ImageIO.read(ByteArrayInputStream(png.bytes)) ?: return 0
        val left = bounds.left.toInt().coerceIn(0, image.width)
        val top = bounds.top.toInt().coerceIn(0, image.height)
        val right = bounds.right.toInt().coerceIn(left, image.width)
        val bottom = bounds.bottom.toInt().coerceIn(top, image.height)
        var count = 0
        for (y in top until bottom) {
            for (x in left until right) {
                val color = image.getRGB(x, y)
                val alpha = color ushr 24 and 0xff
                val red = color ushr 16 and 0xff
                val green = color ushr 8 and 0xff
                val blue = color and 0xff
                if (alpha > 32 && green - red > 25 && green - blue > 15) count++
            }
        }
        return count
    }

    @Test
    fun filtersRowsWithAnySelectedOptionPerColumn() {
        val filtered = nativeDataTableApplyFilters(
            data = rows,
            columns = columns,
            filters = mapOf("status" to listOf("open", "closed")),
        )

        assertEquals(listOf(1, 2, 3), filtered.map { it.id })
    }

    @Test
    fun filtersAllColumnsTogether() {
        val filtered = nativeDataTableApplyFilters(
            data = rows,
            columns = columns,
            filters = mapOf(
                "status" to listOf("open"),
                "score" to listOf(20),
            ),
        )

        assertEquals(listOf(3), filtered.map { it.id })
    }

    @Test
    fun filtersCanRequireAllSelectedValuesWithinOneColumn() {
        val tagsColumn = NativeDataTableColumn<Row>(
            key = "name",
            title = "Name",
            value = { it.name },
            filterOptions = listOf(
                NativeDataTableFilterOption("a", "a"),
                NativeDataTableFilterOption("m", "m"),
            ),
            filterMode = NativeDataTableFilterMode.And,
        )

        val filtered = nativeDataTableApplyFilters(
            data = rows,
            columns = listOf(tagsColumn),
            filters = mapOf("name" to listOf("a", "m")),
        )

        assertEquals(listOf(3), filtered.map { it.id })
    }

    @Test
    fun sorterUsesColumnComparatorAndOrder() {
        val sorted = nativeDataTableApplySorter(
            data = rows,
            columns = columns,
            sortState = NativeDataTableSortState("score", NativeDataTableSortOrder.Descend),
        )

        assertEquals(listOf(4, 2, 3, 1), sorted.map { it.id })
    }

    @Test
    fun multipleSortersApplyByPriority() {
        val sorted = nativeDataTableApplySorters(
            data = listOf(
                Row(1, "A", "open", 10),
                Row(2, "B", "open", 30),
                Row(3, "C", "closed", 20),
                Row(4, "D", "closed", 40),
            ),
            columns = columns,
            sortStates = listOf(
                NativeDataTableSortState("score", NativeDataTableSortOrder.Ascend, priority = 1),
                NativeDataTableSortState("status", NativeDataTableSortOrder.Descend, priority = 2),
            ),
        )

        assertEquals(listOf(1, 2, 3, 4), sorted.map { it.id })
    }

    @Test
    fun nextSortStatesReplaceSingleSorterAndKeepMultipleSorterPriority() {
        val current = listOf(
            NativeDataTableSortState("score", NativeDataTableSortOrder.Ascend, priority = 1),
            NativeDataTableSortState("status", NativeDataTableSortOrder.Descend, priority = 2),
        )

        assertEquals(
            listOf(NativeDataTableSortState("name", NativeDataTableSortOrder.Ascend)),
            nativeDataTableNextSortStates(current, "name", NativeDataTableSortState("name", NativeDataTableSortOrder.Ascend)),
        )
        assertEquals(
            listOf(
                NativeDataTableSortState("name", NativeDataTableSortOrder.Ascend, priority = 3),
                NativeDataTableSortState("status", NativeDataTableSortOrder.Descend, priority = 2),
                NativeDataTableSortState("score", NativeDataTableSortOrder.Ascend, priority = 1),
            ),
            nativeDataTableNextSortStates(current, "name", NativeDataTableSortState("name", NativeDataTableSortOrder.Ascend, priority = 3)),
        )
        assertEquals(
            listOf(
                NativeDataTableSortState("status", NativeDataTableSortOrder.Descend, priority = 2),
            ),
            nativeDataTableNextSortStates(current, "score", null),
        )
        assertEquals(emptyList(), nativeDataTableNextSortStates(current, null, null))
    }

    @Test
    fun paginationSlicesSafely() {
        assertEquals(listOf(3, 4), nativeDataTablePaginate(rows, page = 2, pageSize = 2).map { it.id })
        assertEquals(emptyList(), nativeDataTablePaginate(rows, page = 4, pageSize = 2))
        assertEquals(listOf(1), nativeDataTablePaginate(rows, page = 0, pageSize = 0).map { it.id })
    }

    @Test
    fun pageCountNeverDropsBelowOne() {
        assertEquals(1, nativeDataTablePageCount(itemCount = 0, pageSize = 10))
        assertEquals(3, nativeDataTablePageCount(itemCount = 21, pageSize = 10))
    }

    @Test
    fun resolvedPageCountUsesLocalDataUnlessRemote() {
        assertEquals(
            1,
            nativeDataTableResolvedPageCount(
                remote = false,
                paginationItemCount = null,
                paginationPageCount = 99,
                localItemCount = 4,
                pageSize = 10,
            ),
        )
        assertEquals(
            99,
            nativeDataTableResolvedPageCount(
                remote = true,
                paginationItemCount = null,
                paginationPageCount = 99,
                localItemCount = 4,
                pageSize = 10,
            ),
        )
        assertEquals(
            5,
            nativeDataTableResolvedPageCount(
                remote = true,
                paginationItemCount = 41,
                paginationPageCount = 99,
                localItemCount = 4,
                pageSize = 10,
            ),
        )
    }

    @Test
    fun nextPageAfterFilterCanReturnFirstOrClampCurrent() {
        assertEquals(
            1,
            nativeDataTablePageAfterFilter(
                currentPage = 3,
                nextItemCount = 12,
                pageSize = 5,
                behavior = NativeDataTablePaginationBehaviorOnFilter.First,
            ),
        )
        assertEquals(
            2,
            nativeDataTablePageAfterFilter(
                currentPage = 3,
                nextItemCount = 8,
                pageSize = 5,
                behavior = NativeDataTablePaginationBehaviorOnFilter.Current,
            ),
        )
        assertEquals(
            2,
            nativeDataTablePageAfterFilter(
                currentPage = 2,
                nextItemCount = 12,
                pageSize = 5,
                behavior = NativeDataTablePaginationBehaviorOnFilter.Current,
            ),
        )
    }

    @Test
    fun leafColumnsFlattenGroupColumns() {
        val grouped = listOf(
            NativeDataTableColumn<Row>(
                key = "group",
                title = "Group",
                children = columns.take(2),
            ),
            columns.last(),
        )

        assertEquals(listOf("name", "status", "score"), nativeDataTableLeafColumns(grouped).map { it.key })
    }

    @Test
    fun headerRowsPreserveGroupColspanAndLeafRowspan() {
        val grouped = listOf(
            columns.first(),
            NativeDataTableColumn<Row>(
                key = "meta",
                title = "Meta",
                children = listOf(
                    NativeDataTableColumn<Row>(
                        key = "state",
                        title = "State",
                        children = columns.drop(1),
                    ),
                ),
            ),
        )

        val rows = nativeDataTableHeaderRows(grouped)

        assertEquals(3, rows.size)
        assertEquals(listOf("name", "meta"), rows[0].map { it.column.key })
        assertEquals(3, rows[0].first { it.column.key == "name" }.rowSpan)
        assertEquals(2, rows[0].first { it.column.key == "meta" }.leafSpan)
        assertEquals(2, rows[1].single().leafSpan)
        assertEquals(listOf("status", "score"), rows[2].map { it.column.key })
    }

    @Test
    fun titleColspanExpandsLeafHeaderCell() {
        val rows = nativeDataTableHeaderRows(
            listOf(
                columns[0].copy(titleColSpan = 2),
                columns[1],
                columns[2],
            ),
        )

        assertEquals(2, rows.single().first().leafSpan)
        assertEquals(listOf("name", "score"), rows.single().map { it.column.key })
    }

    @Test
    fun cellSpansFollowCoordinateCoverageAcrossRowsAndColumns() {
        val spanColumns = listOf(
            NativeDataTableColumn<Row>(
                key = "name",
                title = "Name",
                value = { it.name },
                titleColSpan = 2,
                colSpan = { _, index -> if (index == 0) 2 else 1 },
                rowSpan = { _, index -> if (index == 0) 2 else 1 },
            ),
            NativeDataTableColumn<Row>(
                key = "age",
                title = "Age",
                value = { it.score },
            ),
            NativeDataTableColumn<Row>(
                key = "address",
                title = "Address",
                value = { it.status },
                colSpan = { _, index -> if (index == 2) 2 else 1 },
            ),
            NativeDataTableColumn<Row>(
                key = "tags",
                title = "Tags",
                value = { it.status },
                titleColSpan = 2,
            ),
            NativeDataTableColumn<Row>(
                key = "actions",
                title = "Action",
                value = { it.id },
                rowSpan = { _, index -> if (index == 0) 2 else 1 },
            ),
        ).map { NativeDataTableResolvedColumn(it, 100.dp) }
        val displayRows = nativeDataTableDisplayRows(rows.take(3), rowKey = { it.id }, children = { it.children }, expandedKeys = emptySet())

        assertEquals(
            listOf(
                NativeDataTableCellSpan(columnIndex = 0, colSpan = 2, rowSpan = 2),
                NativeDataTableCellSpan(columnIndex = 2, colSpan = 1, rowSpan = 1),
                NativeDataTableCellSpan(columnIndex = 3, colSpan = 1, rowSpan = 1),
                NativeDataTableCellSpan(columnIndex = 4, colSpan = 1, rowSpan = 2),
            ),
            nativeDataTableCellSpans(spanColumns, displayRows, rowOrdinal = 0, allowRowSpan = true),
        )
        assertEquals(
            listOf(
                NativeDataTableCellSpan(columnIndex = 2, colSpan = 1, rowSpan = 1),
                NativeDataTableCellSpan(columnIndex = 3, colSpan = 1, rowSpan = 1),
            ),
            nativeDataTableCellSpans(spanColumns, displayRows, rowOrdinal = 1, allowRowSpan = true),
        )
        assertEquals(
            listOf(
                NativeDataTableCellSpan(columnIndex = 0, colSpan = 1, rowSpan = 1),
                NativeDataTableCellSpan(columnIndex = 1, colSpan = 1, rowSpan = 1),
                NativeDataTableCellSpan(columnIndex = 2, colSpan = 2, rowSpan = 1),
                NativeDataTableCellSpan(columnIndex = 4, colSpan = 1, rowSpan = 1),
            ),
            nativeDataTableCellSpans(spanColumns, displayRows, rowOrdinal = 2, allowRowSpan = true),
        )
    }

    @Test
    fun columnWidthsUseSharedTableDistributionWithoutForcingEqualWidths() {
        val resolved = nativeDataTableResolveColumns(
            columns = listOf(
                NativeDataTableColumn<Row>(
                    key = "short",
                    title = "Short",
                    minWidth = 60.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "long",
                    title = "Long",
                    minWidth = 180.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "fixed",
                    title = "Fixed",
                    width = 120.dp,
                ),
            ),
            availableWidth = 600.dp,
            density = Density(1f),
        )

        assertEquals(600.dp, resolved.fold(0.dp) { acc, column -> acc + column.width })
        assertEquals(120.dp, resolved.single { it.column.key == "fixed" }.width)
        assertTrue(resolved.single { it.column.key == "long" }.width > resolved.single { it.column.key == "short" }.width)
    }

    @Test
    fun explicitColumnWidthsAreNotRaisedByDefaultMinimumWidth() {
        val resolved = nativeDataTableResolveColumns(
            columns = listOf(
                NativeDataTableColumn<Row>(
                    key = "title",
                    title = "Title",
                    minWidth = 180.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "album",
                    title = "Album",
                    minWidth = 160.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "year",
                    title = "Year",
                    width = 92.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "duration",
                    title = "Duration",
                    width = 96.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "status",
                    title = "Status",
                    width = 118.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "actions",
                    title = "Actions",
                    width = 112.dp,
                ),
            ),
            availableWidth = null,
            minAvailableWidth = 758.dp,
            density = Density(1f),
        )

        assertEquals(758.dp, resolved.fold(0.dp) { acc, column -> acc + column.width })
        assertEquals(92.dp, resolved.single { it.column.key == "year" }.width)
        assertEquals(96.dp, resolved.single { it.column.key == "duration" }.width)
        assertEquals(118.dp, resolved.single { it.column.key == "status" }.width)
        assertEquals(112.dp, resolved.single { it.column.key == "actions" }.width)
    }

    @Test
    fun scrollXBelowViewportStillFillsViewport() {
        val resolved = nativeDataTableResolveColumns(
            columns = listOf(
                NativeDataTableColumn<Row>(
                    key = "name",
                    title = "Name",
                    minWidth = 120.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "status",
                    title = "Status",
                    minWidth = 120.dp,
                ),
            ),
            availableWidth = 240.dp,
            minAvailableWidth = 520.dp,
            density = Density(1f),
        )

        assertEquals(520.dp, resolved.fold(0.dp) { acc, column -> acc + column.width })
    }

    @Test
    fun selectionMenuColumnGetsExtraDefaultWidth() {
        val resolved = nativeDataTableResolveColumns(
            columns = listOf(
                NativeDataTableColumn<Row>(
                    key = "selection",
                    type = NativeDataTableColumnType.Selection,
                    selectionOptions = listOf(
                        NativeDataTableSelectionOption<Row>(
                            label = "Select all table data",
                            key = "all",
                            action = NativeDataTableSelectionAction.All,
                        ),
                    ),
                ),
                NativeDataTableColumn<Row>(
                    key = "name",
                    title = "Name",
                    width = 120.dp,
                ),
            ),
            availableWidth = null,
            density = Density(1f),
        )

        assertEquals(56.dp, resolved.single { it.column.key == "selection" }.width)
    }

    @Test
    fun resizedColumnsRespectMinAndMaxWidth() {
        val resolved = nativeDataTableResolveColumns(
            columns = listOf(
                NativeDataTableColumn<Row>(
                    key = "name",
                    title = "Name",
                    width = 120.dp,
                    minWidth = 80.dp,
                    maxWidth = 180.dp,
                ),
            ),
            availableWidth = 300.dp,
            density = Density(1f),
            resizedWidths = mapOf("name" to 240.dp),
        )

        assertEquals(180.dp, resolved.single().width)
        assertEquals(80.dp, nativeDataTableLimitColumnWidth(20.dp, 80.dp, 180.dp))
    }

    @Test
    fun resizedColumnsOnlyChangeTheDraggedColumnWidth() {
        val resolved = nativeDataTableResolveColumns(
            columns = listOf(
                NativeDataTableColumn<Row>(
                    key = "no",
                    title = "No",
                    width = 50.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "title",
                    title = "Title",
                    minWidth = 120.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "length",
                    title = "Length",
                    minWidth = 100.dp,
                    maxWidth = 180.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "actions",
                    title = "Actions",
                    minWidth = 80.dp,
                ),
            ),
            availableWidth = 520.dp,
            density = Density(1f),
            resizedWidths = mapOf("length" to 100.dp),
        )

        assertEquals(50.dp, resolved.single { it.column.key == "no" }.width)
        assertEquals(188.dp, resolved.single { it.column.key == "title" }.width)
        assertEquals(100.dp, resolved.single { it.column.key == "length" }.width)
        assertEquals(126.dp, resolved.single { it.column.key == "actions" }.width)
        assertEquals(464.dp, resolved.fold(0.dp) { acc, column -> acc + column.width })
    }

    @Test
    fun maxWidthClampedColumnsDoNotLeaveUnusedViewportSpace() {
        val resolved = nativeDataTableResolveColumns(
            columns = listOf(
                NativeDataTableColumn<Row>(
                    key = "title",
                    title = "Title",
                    minWidth = 120.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "album",
                    title = "Album",
                    minWidth = 120.dp,
                    maxWidth = 180.dp,
                ),
                NativeDataTableColumn<Row>(
                    key = "year",
                    title = "Year",
                    width = 80.dp,
                ),
            ),
            availableWidth = null,
            minAvailableWidth = 520.dp,
            density = Density(1f),
        )

        assertEquals(260.dp, resolved.single { it.column.key == "title" }.width)
        assertEquals(180.dp, resolved.single { it.column.key == "album" }.width)
        assertEquals(80.dp, resolved.single { it.column.key == "year" }.width)
        assertEquals(520.dp, resolved.fold(0.dp) { acc, column -> acc + column.width })
    }

    @Test
    fun groupedHeaderFixedAnchorsFollowTheCoveredLeafBoundary() {
        assertEquals(
            2,
            nativeDataTableHeaderFixedAnchorIndex(
                fixed = NativeDataTableFixed.Left,
                leafStart = 2,
                leafSpan = 3,
            ),
        )
        assertEquals(
            4,
            nativeDataTableHeaderFixedBoundaryIndex(
                fixed = NativeDataTableFixed.Left,
                leafStart = 2,
                leafSpan = 3,
            ),
        )
        assertEquals(
            4,
            nativeDataTableHeaderFixedAnchorIndex(
                fixed = NativeDataTableFixed.Right,
                leafStart = 2,
                leafSpan = 3,
            ),
        )
        assertEquals(
            2,
            nativeDataTableHeaderFixedBoundaryIndex(
                fixed = NativeDataTableFixed.Right,
                leafStart = 2,
                leafSpan = 3,
            ),
        )
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun groupedRightFixedHeadersAlignWithTheirBodyColumns() {
        val headerBounds = mutableMapOf<Any, Rect>()
        val bodyBounds = mutableMapOf<Any, Rect>()
        val scene = ImageComposeScene(
            width = 400,
            height = 160,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeDataTable(
                    modifier = Modifier.width(400.dp),
                    columns = listOf(
                        NativeDataTableColumn<Row>(
                            key = "normal",
                            title = "Normal",
                            width = 300.dp,
                            value = { it.name },
                        ),
                        NativeDataTableColumn<Row>(
                            key = "group-a",
                            title = "Group A",
                            fixed = NativeDataTableFixed.Right,
                            children = listOf(
                                NativeDataTableColumn(
                                    key = "a1",
                                    title = "A1",
                                    width = 100.dp,
                                    fixed = NativeDataTableFixed.Right,
                                    value = { it.status },
                                ),
                                NativeDataTableColumn(
                                    key = "a2",
                                    title = "A2",
                                    width = 100.dp,
                                    fixed = NativeDataTableFixed.Right,
                                    value = { it.score },
                                ),
                            ),
                        ),
                        NativeDataTableColumn<Row>(
                            key = "group-b",
                            title = "Group B",
                            fixed = NativeDataTableFixed.Right,
                            children = listOf(
                                NativeDataTableColumn(
                                    key = "b1",
                                    title = "B1",
                                    width = 100.dp,
                                    fixed = NativeDataTableFixed.Right,
                                    value = { it.status },
                                ),
                                NativeDataTableColumn(
                                    key = "b2",
                                    title = "B2",
                                    width = 100.dp,
                                    fixed = NativeDataTableFixed.Right,
                                    value = { it.score },
                                ),
                            ),
                        ),
                    ),
                    data = rows.take(1),
                    rowKey = { it.id },
                    scrollX = 700.dp,
                    style = NativeDataTableStyle(
                        headerCell = NativeDataTablePartStyle { state ->
                            Modifier.onGloballyPositioned { coordinates ->
                                state.columnKey?.let { headerBounds[it] = coordinates.boundsInRoot() }
                            }
                        },
                        cell = NativeDataTablePartStyle { state ->
                            Modifier.onGloballyPositioned { coordinates ->
                                if (state.rowIndex == 0) {
                                    state.columnKey?.let { bodyBounds[it] = coordinates.boundsInRoot() }
                                }
                            }
                        },
                    ),
                )
            }
        }

        try {
            scene.render()

            assertRect(headerBounds.getValue("group-a"), left = 0f, right = 200f)
            assertRect(headerBounds.getValue("group-b"), left = 200f, right = 400f)
            assertEquals(headerBounds.getValue("group-a").left, bodyBounds.getValue("a1").left)
            assertEquals(headerBounds.getValue("group-b").left, bodyBounds.getValue("b1").left)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun rightFixedHeaderAndBodyStayOnThePhysicalRightInRtl() {
        var headerBounds = Rect.Zero
        var bodyBounds = Rect.Zero
        val scene = ImageComposeScene(
            width = 400,
            height = 120,
            density = Density(1f),
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                NativeTheme(darkTheme = false) {
                    NativeDataTable(
                        modifier = Modifier.width(400.dp),
                        columns = listOf(
                            NativeDataTableColumn<Row>(
                                key = "normal",
                                title = "Normal",
                                width = 500.dp,
                                value = { it.name },
                            ),
                            NativeDataTableColumn(
                                key = "fixed",
                                title = "Fixed",
                                width = 100.dp,
                                fixed = NativeDataTableFixed.Right,
                                value = { it.status },
                            ),
                        ),
                        data = rows.take(1),
                        rowKey = { it.id },
                        scrollX = 600.dp,
                        style = NativeDataTableStyle(
                            headerCell = NativeDataTablePartStyle { state ->
                                if (state.columnKey == "fixed") {
                                    Modifier.onGloballyPositioned { headerBounds = it.boundsInRoot() }
                                } else {
                                    Modifier
                                }
                            },
                            cell = NativeDataTablePartStyle { state ->
                                if (state.rowIndex == 0 && state.columnKey == "fixed") {
                                    Modifier.onGloballyPositioned { bodyBounds = it.boundsInRoot() }
                                } else {
                                    Modifier
                                }
                            },
                        ),
                    )
                }
            }
        }

        try {
            scene.render()

            assertRect(headerBounds, left = 300f, right = 400f)
            assertRect(bodyBounds, left = 300f, right = 400f)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun virtualScrollDefaultHeightKeepsRightFixedCellsBeforeTheScrollbar() {
        var headerBounds = Rect.Zero
        var bodyBounds = Rect.Zero
        val scene = ImageComposeScene(
            width = 400,
            height = 400,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeDataTable(
                    modifier = Modifier.width(400.dp),
                    columns = listOf(
                        NativeDataTableColumn<Row>(
                            key = "normal",
                            title = "Normal",
                            width = 500.dp,
                            value = { it.name },
                        ),
                        NativeDataTableColumn(
                            key = "fixed",
                            title = "Fixed",
                            width = 100.dp,
                            fixed = NativeDataTableFixed.Right,
                            value = { it.status },
                        ),
                    ),
                    data = List(20) { index -> rows[index % rows.size].copy(id = index) },
                    rowKey = { it.id },
                    scrollX = 600.dp,
                    virtualScroll = true,
                    style = NativeDataTableStyle(
                        headerCell = NativeDataTablePartStyle { state ->
                            if (state.columnKey == "fixed") {
                                Modifier.onGloballyPositioned { headerBounds = it.boundsInRoot() }
                            } else {
                                Modifier
                            }
                        },
                        cell = NativeDataTablePartStyle { state ->
                            if (state.rowIndex == 0 && state.columnKey == "fixed") {
                                Modifier.onGloballyPositioned { bodyBounds = it.boundsInRoot() }
                            } else {
                                Modifier
                            }
                        },
                    ),
                )
            }
        }

        try {
            repeat(3) { scene.render() }

            assertRect(headerBounds, left = 291f, right = 391f)
            assertRect(bodyBounds, left = 291f, right = 391f)
        } finally {
            scene.close()
        }
    }

    @Test
    fun fixedMetricsAccumulateLeftAndRightOffsets() {
        val resolved = listOf(
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "selection", fixed = NativeDataTableFixed.Left, width = 48.dp),
                width = 48.dp,
            ),
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "name", fixed = NativeDataTableFixed.Left, width = 160.dp),
                width = 160.dp,
            ),
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "status", width = 120.dp),
                width = 120.dp,
            ),
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "score", fixed = NativeDataTableFixed.Right, width = 96.dp),
                width = 96.dp,
            ),
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "actions", fixed = NativeDataTableFixed.Right, width = 112.dp),
                width = 112.dp,
            ),
        )

        val metrics = nativeDataTableFixedMetrics(resolved, Density(1f))

        assertEquals(mapOf<Any, Int>("selection" to 0, "name" to 48), metrics.leftOffsetsPx)
        assertEquals(mapOf<Any, Int>("actions" to 0, "score" to 112), metrics.rightOffsetsPx)
    }

    @Test
    fun fixedPlacementUsesViewportAnchors() {
        val metrics = NativeDataTableFixedMetrics(
            leftOffsetsPx = mapOf("selection" to 0, "name" to 48),
            rightOffsetsPx = mapOf("actions" to 0, "score" to 112),
            contentWidthPx = 536,
        )

        assertEquals(
            120,
            nativeDataTableFixedPlacedX(
                fixed = NativeDataTableFixed.Left,
                columnKey = "selection",
                originalX = 0,
                horizontalScrollPx = 120,
                viewportWidthPx = 360,
                scrollViewportWidthPx = 360,
                widthPx = 48,
                fixedMetrics = metrics,
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            168,
            nativeDataTableFixedPlacedX(
                fixed = NativeDataTableFixed.Left,
                columnKey = "name",
                originalX = 48,
                horizontalScrollPx = 120,
                viewportWidthPx = 360,
                scrollViewportWidthPx = 360,
                widthPx = 160,
                fixedMetrics = metrics,
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            368,
            nativeDataTableFixedPlacedX(
                fixed = NativeDataTableFixed.Right,
                columnKey = "actions",
                originalX = 424,
                horizontalScrollPx = 120,
                viewportWidthPx = 360,
                scrollViewportWidthPx = 360,
                widthPx = 112,
                fixedMetrics = metrics,
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            272,
            nativeDataTableFixedPlacedX(
                fixed = NativeDataTableFixed.Right,
                columnKey = "score",
                originalX = 328,
                horizontalScrollPx = 120,
                viewportWidthPx = 360,
                scrollViewportWidthPx = 360,
                widthPx = 96,
                fixedMetrics = metrics,
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            424,
            nativeDataTableFixedPlacedX(
                fixed = NativeDataTableFixed.Right,
                columnKey = "actions",
                originalX = 424,
                horizontalScrollPx = 0,
                viewportWidthPx = 600,
                scrollViewportWidthPx = 600,
                widthPx = 112,
                fixedMetrics = metrics,
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
    }

    @Test
    fun fixedPlacementPreservesPhysicalSidesInRtl() {
        val metrics = NativeDataTableFixedMetrics(
            leftOffsetsPx = mapOf("left" to 0),
            rightOffsetsPx = mapOf("right" to 0),
            contentWidthPx = 600,
        )

        assertEquals(
            420,
            nativeDataTableFixedPlacedX(
                fixed = NativeDataTableFixed.Left,
                columnKey = "left",
                originalX = 0,
                horizontalScrollPx = 120,
                viewportWidthPx = 388,
                scrollViewportWidthPx = 400,
                widthPx = 100,
                fixedMetrics = metrics,
                layoutDirection = LayoutDirection.Rtl,
            ),
        )
        assertEquals(
            132,
            nativeDataTableFixedPlacedX(
                fixed = NativeDataTableFixed.Right,
                columnKey = "right",
                originalX = 500,
                horizontalScrollPx = 120,
                viewportWidthPx = 388,
                scrollViewportWidthPx = 400,
                widthPx = 100,
                fixedMetrics = metrics,
                layoutDirection = LayoutDirection.Rtl,
            ),
        )
    }

    @Test
    fun fixedZIndexKeepsLeftColumnsAboveRightAndNormalColumns() {
        assertEquals(2f, nativeDataTableFixedZIndex(NativeDataTableFixed.Left))
        assertEquals(1f, nativeDataTableFixedZIndex(NativeDataTableFixed.Right))
        assertEquals(0f, nativeDataTableFixedZIndex(null))
    }

    @Test
    fun fixedShadowOnlyAppearsOnActiveFixedBoundaries() {
        val resolved = listOf(
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "selection", fixed = NativeDataTableFixed.Left, width = 48.dp),
                width = 48.dp,
            ),
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "name", fixed = NativeDataTableFixed.Left, width = 160.dp),
                width = 160.dp,
            ),
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "status", width = 120.dp),
                width = 120.dp,
            ),
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "score", fixed = NativeDataTableFixed.Right, width = 96.dp),
                width = 96.dp,
            ),
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "actions", fixed = NativeDataTableFixed.Right, width = 112.dp),
                width = 112.dp,
            ),
        )
        val metrics = nativeDataTableFixedMetrics(resolved, Density(1f))

        assertEquals(
            null,
            nativeDataTableFixedShadow(
                columns = resolved,
                index = 0,
                horizontalScrollPx = 120,
                viewportWidthPx = 360,
                fixedMetrics = metrics,
            ),
        )
        assertEquals(
            NativeDataTableFixedShadow.LeftEnd,
            nativeDataTableFixedShadow(
                columns = resolved,
                index = 1,
                horizontalScrollPx = 120,
                viewportWidthPx = 360,
                fixedMetrics = metrics,
            ),
        )
        assertEquals(
            null,
            nativeDataTableFixedShadow(
                columns = resolved,
                index = 1,
                horizontalScrollPx = 0,
                viewportWidthPx = 360,
                fixedMetrics = metrics,
            ),
        )
        assertEquals(
            NativeDataTableFixedShadow.RightStart,
            nativeDataTableFixedShadow(
                columns = resolved,
                index = 3,
                horizontalScrollPx = 120,
                viewportWidthPx = 360,
                fixedMetrics = metrics,
            ),
        )
        assertEquals(
            null,
            nativeDataTableFixedShadow(
                columns = resolved,
                index = 4,
                horizontalScrollPx = 120,
                viewportWidthPx = 360,
                fixedMetrics = metrics,
            ),
        )
        assertEquals(
            null,
            nativeDataTableFixedShadow(
                columns = resolved,
                index = 3,
                horizontalScrollPx = 176,
                viewportWidthPx = 360,
                fixedMetrics = metrics,
            ),
        )
    }

    @Test
    fun fixedViewportWidthAccountsForVerticalScrollbarOnlyWhenHorizontallyScrollable() {
        assertEquals(
            348,
            nativeDataTableFixedViewportWidthPx(
                viewportWidthPx = 360,
                contentWidthPx = 536,
                verticalScrollbarVisible = true,
                verticalScrollbarWidthPx = 12,
            ),
        )
        assertEquals(
            360,
            nativeDataTableFixedViewportWidthPx(
                viewportWidthPx = 360,
                contentWidthPx = 360,
                verticalScrollbarVisible = true,
                verticalScrollbarWidthPx = 12,
            ),
        )
        assertEquals(
            360,
            nativeDataTableFixedViewportWidthPx(
                viewportWidthPx = 360,
                contentWidthPx = 536,
                verticalScrollbarVisible = false,
                verticalScrollbarWidthPx = 12,
            ),
        )
    }

    @Test
    fun rightFixedOffsetUsesEffectiveViewportWidth() {
        val metrics = NativeDataTableFixedMetrics(
            rightOffsetsPx = mapOf("actions" to 0),
            contentWidthPx = 536,
        )
        val effectiveViewport = nativeDataTableFixedViewportWidthPx(
            viewportWidthPx = 360,
            contentWidthPx = 536,
            verticalScrollbarVisible = true,
            verticalScrollbarWidthPx = 12,
        )

        assertEquals(
            356,
            nativeDataTableFixedPlacedX(
                fixed = NativeDataTableFixed.Right,
                columnKey = "actions",
                originalX = 424,
                horizontalScrollPx = 120,
                viewportWidthPx = effectiveViewport,
                scrollViewportWidthPx = 360,
                widthPx = 112,
                fixedMetrics = metrics,
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
    }

    @Test
    fun rightFixedShadowUsesScrollViewportInsteadOfEffectiveStickyViewport() {
        val resolved = listOf(
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "name", width = 160.dp),
                width = 160.dp,
            ),
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "status", width = 264.dp),
                width = 264.dp,
            ),
            NativeDataTableResolvedColumn(
                NativeDataTableColumn<Row>(key = "actions", fixed = NativeDataTableFixed.Right, width = 112.dp),
                width = 112.dp,
            ),
        )
        val metrics = nativeDataTableFixedMetrics(resolved, Density(1f))
        val effectiveViewport = nativeDataTableFixedViewportWidthPx(
            viewportWidthPx = 360,
            contentWidthPx = 536,
            verticalScrollbarVisible = true,
            verticalScrollbarWidthPx = 12,
        )

        assertEquals(
            NativeDataTableFixedShadow.RightStart,
            nativeDataTableFixedShadow(
                columns = resolved,
                index = 2,
                horizontalScrollPx = 176,
                viewportWidthPx = effectiveViewport,
                fixedMetrics = metrics,
            ),
        )
        assertEquals(
            null,
            nativeDataTableFixedShadow(
                columns = resolved,
                index = 2,
                horizontalScrollPx = 176,
                viewportWidthPx = 360,
                fixedMetrics = metrics,
            ),
        )
    }

    @Test
    fun rowHeightDoesNotDropBelowMinimum() {
        assertEquals(40.dp, nativeDataTableResolvedRowHeight(requested = null, minimum = 40.dp))
        assertEquals(40.dp, nativeDataTableResolvedRowHeight(requested = 24.dp, minimum = 40.dp))
        assertEquals(56.dp, nativeDataTableResolvedRowHeight(requested = 56.dp, minimum = 40.dp))
    }

    @Test
    fun treeRowsFlattenOnlyExpandedBranches() {
        val tree = listOf(
            Row(
                id = 1,
                name = "Parent",
                status = "open",
                score = 10,
                children = listOf(
                    Row(11, "Child", "open", 11),
                    Row(12, "Child 2", "closed", 12),
                ),
            ),
            Row(2, "Sibling", "closed", 20),
        )

        val collapsed = nativeDataTableDisplayRows(tree, rowKey = { it.id }, children = { it.children }, expandedKeys = emptySet())
        val expanded = nativeDataTableDisplayRows(tree, rowKey = { it.id }, children = { it.children }, expandedKeys = setOf(1))

        assertEquals(listOf(1, 2), collapsed.map { it.key })
        assertEquals(listOf(1, 11, 12, 2), expanded.map { it.key })
        assertEquals(listOf(0, 1, 1, 0), expanded.map { it.depth })
    }

    @Test
    fun selectionToggleCascadesChildrenAndIgnoresLoadingState() {
        val parent = Row(
            id = 1,
            name = "Parent",
            status = "open",
            score = 10,
            children = listOf(
                Row(11, "Child", "open", 11),
                Row(12, "Child 2", "closed", 12),
            ),
        )

        assertEquals(
            setOf(1, 11, 12),
            nativeDataTableSelectionKeysAfterToggle(
                row = parent,
                rowKey = parent.id,
                rowKeyOf = { it.id },
                checkedKeys = emptySet(),
                checked = true,
                selectionMode = NativeDataTableSelectionMode.Multiple,
                children = { it.children },
                cascade = true,
                allowCheckingNotLoaded = false,
            ),
        )
        assertEquals(
            setOf(99),
            nativeDataTableSelectionKeysAfterToggle(
                row = parent,
                rowKey = parent.id,
                rowKeyOf = { it.id },
                checkedKeys = setOf(99),
                checked = true,
                selectionMode = NativeDataTableSelectionMode.Multiple,
                children = { it.children },
                cascade = true,
                allowCheckingNotLoaded = false,
                loading = true,
            ),
        )
    }

    @Test
    fun csvEscapesHeadersAndCells() {
        val csv = nativeDataTableGenerateCsv(
            columns = listOf(
                NativeDataTableColumn<Row>(key = "name", title = "Name, Full", value = { it.name }),
                NativeDataTableColumn<Row>(key = "status", title = "Status", value = { it.status }),
                NativeDataTableColumn<Row>(key = "skip", title = "Skip", allowExport = false, value = { it.score }),
            ),
            data = listOf(Row(1, "A \"quote\"", "open,done", 10)),
        )

        assertEquals("\"Name, Full\",Status\n\"A \"\"quote\"\"\",\"open,done\"", csv)
    }
}

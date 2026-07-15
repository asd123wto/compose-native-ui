package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.geometry.Offset
import xyz.labmem.compose.nativeui.core.NativeDropPosition
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeP3CustomizationTest {
    @Test
    fun transferPartScopeCarriesSideOptionIdentityAndCheckedState() {
        val scope = NativeTransferPartScope(
            part = NativeTransferPart.Label,
            side = NativeTransferListSide.Target,
            optionValue = "member-42",
        )
        val state = nativeTransferPartState(
            scope = scope,
            disabled = false,
            hovered = true,
            pressed = true,
            focused = false,
            checked = true,
        )

        assertEquals(NativeTransferPart.Label, state.part)
        assertEquals(NativeTransferListSide.Target, state.side)
        assertEquals("member-42", state.optionValue)
        assertTrue(state.enabled)
        assertTrue(state.hovered)
        assertTrue(state.pressed)
        assertTrue(state.selected)
        assertTrue(state.checked)
    }

    @Test
    fun transferInteractionResolverReceivesTheExactRepeatedPart() {
        var resolvedScope: NativeTransferPartScope? = null
        val interactions = NativeTransferInteractions(
            close = NativeTransferPartInteractions { scope ->
                resolvedScope = scope
                NativeInteractions(onClick = {})
            },
        )
        val scope = NativeTransferPartScope(
            part = NativeTransferPart.Close,
            side = NativeTransferListSide.Target,
            optionValue = 7,
        )

        assertTrue(interactions.resolve(scope)?.onClick != null)
        assertEquals(scope, resolvedScope)
    }

    @Test
    fun transferOperationRunsBuiltInBeforePartAndRootAndConsumeStopsRoot() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers())

        assertTrue(
            dispatchNativeTransferOperation(
                enabled = true,
                builtIn = { calls += "select" },
                part = NativeInteractions(
                    onClick = {
                        calls += "item"
                        it.consume()
                    },
                ),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertEquals(listOf("select", "item"), calls)
    }

    @Test
    fun disabledTransferOperationRunsNothing() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers())

        assertFalse(
            dispatchNativeTransferOperation(
                enabled = false,
                builtIn = { calls += "remove" },
                part = NativeInteractions(onClick = { calls += "close" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertTrue(calls.isEmpty())
    }

    @Test
    fun treePartScopeCarriesStableNodeIdentityAndTreeState() {
        val scope = NativeTreePartScope(
            part = NativeTreePart.Label,
            nodeKey = "node-42",
            level = 3,
        )
        val state = nativeTreePartState(
            scope = scope,
            disabled = false,
            loading = true,
            hovered = true,
            pressed = true,
            focused = true,
            selected = true,
            expanded = true,
            checked = true,
            indeterminate = true,
            highlighted = true,
            pending = true,
            isLeaf = false,
            checkboxDisabled = true,
            dragging = true,
            dropPosition = NativeDropPosition.Inside,
        )

        assertEquals(NativeTreePart.Label, state.part)
        assertEquals("node-42", state.nodeKey)
        assertEquals(3, state.level)
        assertTrue(state.enabled)
        assertTrue(state.loading)
        assertTrue(state.hovered)
        assertTrue(state.pressed)
        assertTrue(state.focused)
        assertTrue(state.selected)
        assertTrue(state.expanded)
        assertTrue(state.checked)
        assertTrue(state.indeterminate)
        assertTrue(state.highlighted)
        assertTrue(state.pending)
        assertTrue(state.checkboxDisabled)
        assertTrue(state.dragging)
        assertEquals(NativeDropPosition.Inside, state.dropPosition)
    }

    @Test
    fun treeInteractionResolverReceivesTheExactRepeatedPart() {
        var resolvedScope: NativeTreePartScope? = null
        val interactions = NativeTreeInteractions(
            checkbox = NativeTreePartInteractions { scope ->
                resolvedScope = scope
                NativeInteractions(onClick = {})
            },
        )
        val scope = NativeTreePartScope(
            part = NativeTreePart.Checkbox,
            nodeKey = 7,
            level = 2,
        )

        assertTrue(interactions.resolve(scope)?.onClick != null)
        assertEquals(scope, resolvedScope)
    }

    @Test
    fun treeOperationRunsBuiltInThenCompatibilityThenPartAndRoot() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers())

        assertTrue(
            dispatchNativeTreeOperation(
                enabled = true,
                builtIn = { calls += "select" },
                compatibility = { calls += "nodeProps" },
                part = NativeInteractions(onClick = { calls += "node" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertEquals(listOf("select", "nodeProps", "node", "root"), calls)
    }

    @Test
    fun treePartConsumeStopsRootButDoesNotUndoBuiltInOrCompatibility() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers())

        assertTrue(
            dispatchNativeTreeOperation(
                enabled = true,
                builtIn = { calls += "check" },
                compatibility = { calls += "nodeProps" },
                part = NativeInteractions(
                    onClick = {
                        calls += "checkbox"
                        it.consume()
                    },
                ),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertEquals(listOf("check", "nodeProps", "checkbox"), calls)
    }

    @Test
    fun disabledTreeOperationRunsNothing() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers())

        assertFalse(
            dispatchNativeTreeOperation(
                enabled = false,
                builtIn = { calls += "expand" },
                compatibility = { calls += "nodeProps" },
                part = NativeInteractions(onClick = { calls += "switcher" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertTrue(calls.isEmpty())
    }

    @Test
    fun dataTablePartScopeCarriesStableRowAndColumnIdentity() {
        val scope = NativeDataTablePartScope(
            part = NativeDataTablePart.Cell,
            rowKey = "row-42",
            columnKey = "name",
            rowIndex = 7,
        )
        val state = nativeDataTablePartState(
            scope = scope,
            hovered = true,
            pressed = true,
            focused = true,
            selected = true,
            expanded = true,
            checked = true,
            sorting = true,
            filtered = true,
            striped = true,
            fixed = NativeDataTableFixed.Left,
            columnType = NativeDataTableColumnType.Default,
        )

        assertEquals(NativeDataTablePart.Cell, state.part)
        assertEquals("row-42", state.rowKey)
        assertEquals("name", state.columnKey)
        assertEquals(7, state.rowIndex)
        assertTrue(state.enabled)
        assertTrue(state.hovered)
        assertTrue(state.pressed)
        assertTrue(state.focused)
        assertTrue(state.selected)
        assertTrue(state.expanded)
        assertTrue(state.checked)
        assertTrue(state.sorting)
        assertTrue(state.filtered)
        assertTrue(state.striped)
        assertEquals(NativeDataTableFixed.Left, state.fixed)
        assertEquals(NativeDataTableColumnType.Default, state.columnType)
    }

    @Test
    fun dataTableInteractionResolverReceivesTheExactRepeatedCell() {
        var resolvedScope: NativeDataTablePartScope? = null
        val interactions = NativeDataTableInteractions(
            cell = NativeDataTablePartInteractions { scope ->
                resolvedScope = scope
                NativeInteractions(onContextClick = {})
            },
        )
        val scope = NativeDataTablePartScope(
            part = NativeDataTablePart.Cell,
            rowKey = 8,
            columnKey = "status",
            rowIndex = 3,
        )

        assertTrue(interactions.resolve(scope)?.onContextClick != null)
        assertEquals(scope, resolvedScope)
    }

    @Test
    fun dataTableOperationRunsBuiltInThenCompatibilityThenPartAndRoot() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers())

        assertTrue(
            dispatchNativeDataTableOperation(
                enabled = true,
                builtIn = { calls += "selection" },
                compatibility = { calls += "rowProps" },
                part = NativeInteractions(onClick = { calls += "cell" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertEquals(listOf("selection", "rowProps", "cell", "root"), calls)
    }

    @Test
    fun dataTablePartConsumeStopsRootWithoutUndoingBuiltInOrCompatibility() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers())

        assertTrue(
            dispatchNativeDataTableOperation(
                enabled = true,
                builtIn = { calls += "expand" },
                compatibility = { calls += "onRowClick" },
                part = NativeInteractions(
                    onClick = {
                        calls += "expandPart"
                        it.consume()
                    },
                ),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertEquals(listOf("expand", "onRowClick", "expandPart"), calls)
    }

    @Test
    fun loadingDataTableOperationRunsNothing() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers())

        assertFalse(
            dispatchNativeDataTableOperation(
                enabled = false,
                builtIn = { calls += "sort" },
                compatibility = { calls += "rowProps" },
                part = NativeInteractions(onClick = { calls += "headerCell" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertTrue(calls.isEmpty())
    }
}

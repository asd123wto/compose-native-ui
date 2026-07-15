package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeP2CustomizationTest {
    @Test
    fun inputReadonlyKeepsFocusSelectionAndSemanticInteractions() {
        assertFalse(
            nativeInputAllowsOperation(
                NativeInputOperation.Edit,
                disabled = false,
                readOnly = true,
                loading = true,
            ),
        )
        assertFalse(
            nativeInputAllowsOperation(
                NativeInputOperation.Clear,
                disabled = false,
                readOnly = true,
                loading = true,
            ),
        )
        assertTrue(
            nativeInputAllowsOperation(
                NativeInputOperation.Focus,
                disabled = false,
                readOnly = true,
                loading = true,
            ),
        )
        assertTrue(
            nativeInputAllowsOperation(
                NativeInputOperation.Select,
                disabled = false,
                readOnly = true,
                loading = true,
            ),
        )
        assertTrue(
            nativeInputAllowsOperation(
                NativeInputOperation.SemanticInteraction,
                disabled = false,
                readOnly = true,
                loading = true,
            ),
        )
    }

    @Test
    fun inputDisabledBlocksEveryOperationWhileLoadingIsStateOnly() {
        NativeInputOperation.entries.forEach { operation ->
            assertFalse(
                nativeInputAllowsOperation(
                    operation = operation,
                    disabled = true,
                    readOnly = false,
                    loading = false,
                ),
                "disabled should block $operation",
            )
        }

        assertTrue(
            nativeInputAllowsOperation(
                NativeInputOperation.Edit,
                disabled = false,
                readOnly = false,
                loading = true,
            ),
        )
        val state = nativeInputPartState(
            disabled = false,
            readOnly = true,
            loading = true,
            hovered = true,
            focused = true,
        )
        assertTrue(state.enabled)
        assertTrue(state.readonly)
        assertTrue(state.loading)
        assertTrue(state.hovered)
        assertTrue(state.focused)
    }

    @Test
    fun inputBuiltInBehaviorRunsBeforePartAndRoot() {
        val calls = mutableListOf<String>()
        dispatchNativeInputInteraction(
            part = NativeInteractions(
                onClick = {
                    calls += "part"
                    it.consume()
                },
            ),
            root = NativeInteractions(onClick = { calls += "root" }),
            kind = NativeInteractionKind.Click,
            event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers()),
            builtIn = { calls += "built-in" },
        )

        assertEquals(listOf("built-in", "part"), calls)
    }

    @Test
    fun menuPartScopeCarriesStableNodeIdentity() {
        val scope = NativeMenuPartScope(
            part = NativeMenuPart.Label,
            nodeKey = "settings.profile",
            nodeType = NativeMenuNodeType.Option,
            level = 2,
        )
        val state = nativeMenuPartState(
            scope = scope,
            mode = NativeMenuMode.Vertical,
            collapsed = false,
            disabled = false,
            hovered = true,
            selected = true,
            expanded = true,
            childActive = true,
        )

        assertEquals(NativeMenuPart.Label, state.part)
        assertEquals("settings.profile", state.nodeKey)
        assertEquals(NativeMenuNodeType.Option, state.nodeType)
        assertEquals(2, state.level)
        assertTrue(state.hovered)
        assertTrue(state.selected)
        assertTrue(state.expanded)
        assertTrue(state.childActive)
    }

    @Test
    fun menuInteractionResolverReceivesTheExactRepeatedPart() {
        var resolvedScope: NativeMenuPartScope? = null
        val interactions = NativeMenuInteractions(
            label = NativeMenuPartInteractions { scope ->
                resolvedScope = scope
                NativeInteractions(onContextClick = {})
            },
        )
        val scope = NativeMenuPartScope(
            part = NativeMenuPart.Label,
            nodeKey = 42,
            nodeType = NativeMenuNodeType.Option,
            level = 1,
        )

        assertTrue(interactions.resolve(scope)?.onContextClick != null)
        assertEquals(scope, resolvedScope)
    }

    @Test
    fun menuOperationRunsBuiltInBeforePartAndRootAndDisabledRunsNothing() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers())
        assertTrue(
            dispatchNativeMenuOperation(
                enabled = true,
                builtIn = { calls += "built-in" },
                part = NativeInteractions(onClick = { calls += "part" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertEquals(listOf("built-in", "part", "root"), calls)

        calls.clear()
        assertFalse(
            dispatchNativeMenuOperation(
                enabled = false,
                builtIn = { calls += "built-in" },
                part = NativeInteractions(onClick = { calls += "part" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertTrue(calls.isEmpty())
    }

    @Test
    fun selectPartScopeCarriesOptionIdentityAndState() {
        val scope = NativeSelectPartScope(
            part = NativeSelectPart.Option,
            key = "shanghai",
            nodeType = NativeSelectNodeType.Option,
        )
        val state = nativeSelectPartState(
            scope = scope,
            disabled = false,
            loading = true,
            hovered = true,
            pressed = true,
            focused = false,
            selected = true,
            expanded = true,
            pending = true,
        )

        assertEquals(NativeSelectPart.Option, state.part)
        assertEquals("shanghai", state.key)
        assertEquals(NativeSelectNodeType.Option, state.nodeType)
        assertTrue(state.enabled)
        assertTrue(state.loading)
        assertTrue(state.hovered)
        assertTrue(state.pressed)
        assertTrue(state.selected)
        assertTrue(state.expanded)
        assertTrue(state.pending)
    }

    @Test
    fun selectInteractionResolverReceivesTheExactOption() {
        var resolvedScope: NativeSelectPartScope? = null
        val interactions = NativeSelectInteractions(
            option = NativeSelectPartInteractions { scope ->
                resolvedScope = scope
                NativeInteractions(onDoubleClick = {})
            },
        )
        val scope = NativeSelectPartScope(
            part = NativeSelectPart.Option,
            key = "osaka",
            nodeType = NativeSelectNodeType.Option,
        )

        assertTrue(interactions.resolve(scope)?.onDoubleClick != null)
        assertEquals(scope, resolvedScope)
    }

    @Test
    fun selectOperationRunsBuiltInBeforeOptionAndMenu() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers())
        assertTrue(
            dispatchNativeSelectOperation(
                enabled = true,
                builtIn = { calls += "select" },
                part = NativeInteractions(onClick = { calls += "option" }),
                regionRoot = NativeInteractions(onClick = { calls += "menu" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertEquals(listOf("select", "option", "menu"), calls)

        calls.clear()
        assertFalse(
            dispatchNativeSelectOperation(
                enabled = false,
                builtIn = { calls += "select" },
                part = NativeInteractions(onClick = { calls += "option" }),
                regionRoot = NativeInteractions(onClick = { calls += "menu" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertTrue(calls.isEmpty())
    }
}

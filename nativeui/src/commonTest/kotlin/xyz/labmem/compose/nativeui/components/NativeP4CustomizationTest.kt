package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import kotlin.test.*

class NativeP4CustomizationTest {
    @Test
    fun checkboxStateAndResolversExposePublicAnatomy() {
        val boxStyle = NativeCheckboxPartStyle { Modifier }
        val markInteractions = NativeInteractions(onContextClick = {})
        val style = NativeCheckboxStyle(box = boxStyle)
        val interactions = NativeCheckboxInteractions(mark = markInteractions)
        val state = nativeCheckboxPartState(
            part = NativeCheckboxPart.Mark,
            disabled = false,
            hovered = true,
            pressed = true,
            focused = true,
            checked = false,
            indeterminate = true,
        )

        assertSame(boxStyle, style.resolve(NativeCheckboxPart.Box))
        assertSame(markInteractions, interactions.resolve(NativeCheckboxPart.Mark))
        assertEquals(NativeCheckboxPart.Mark, state.part)
        assertTrue(state.enabled)
        assertTrue(state.hovered)
        assertTrue(state.pressed)
        assertTrue(state.focused)
        assertTrue(state.indeterminate)
        assertTrue(state.selected)
        assertFalse(state.checked)
    }

    @Test
    fun checkboxOperationRunsBuiltInThenPartAndRootAndDisabledRunsNothing() {
        val calls = mutableListOf<String>()
        val event = pointerEvent()

        assertTrue(
            dispatchNativeCheckboxOperation(
                enabled = true,
                builtIn = { calls += "toggle" },
                part = NativeInteractions(onClick = { calls += "label" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = event,
            ),
        )
        assertEquals(listOf("toggle", "label", "root"), calls)

        calls.clear()
        assertFalse(
            dispatchNativeCheckboxOperation(
                enabled = false,
                builtIn = { calls += "toggle" },
                part = NativeInteractions(onClick = { calls += "box" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = pointerEvent(),
            ),
        )
        assertTrue(calls.isEmpty())
    }

    @Test
    fun radioStateResolverAndConsumeKeepBuiltInButStopRoot() {
        var resolvedPart: NativeRadioPart? = null
        val interactions = NativeRadioInteractions(
            indicator = NativeInteractions(
                onClick = {
                    resolvedPart = NativeRadioPart.Indicator
                    it.consume()
                },
            ),
        )
        val state = nativeRadioPartState(
            part = NativeRadioPart.Indicator,
            disabled = false,
            hovered = true,
            pressed = false,
            focused = true,
            checked = true,
        )
        val calls = mutableListOf<String>()

        assertTrue(state.enabled)
        assertTrue(state.selected)
        assertTrue(state.checked)
        assertTrue(state.focused)
        assertTrue(
            dispatchNativeRadioOperation(
                enabled = true,
                builtIn = { calls += "select" },
                part = interactions.resolve(NativeRadioPart.Indicator),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = pointerEvent(),
            ),
        )
        assertEquals(listOf("select"), calls)
        assertEquals(NativeRadioPart.Indicator, resolvedPart)
    }

    @Test
    fun disabledRadioOperationRunsNothing() {
        val calls = mutableListOf<String>()

        assertFalse(
            dispatchNativeRadioOperation(
                enabled = false,
                builtIn = { calls += "select" },
                part = NativeInteractions(onClick = { calls += "label" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = pointerEvent(),
            ),
        )
        assertTrue(calls.isEmpty())
    }

    @Test
    fun switchStateAndResolversExposeLoadingAndCheckedParts() {
        val thumbStyle = NativeSwitchPartStyle { Modifier }
        val contentInteractions = NativeInteractions(onLongPress = {})
        val style = NativeSwitchStyle(thumb = thumbStyle)
        val interactions = NativeSwitchInteractions(checkedContent = contentInteractions)
        val state = nativeSwitchPartState(
            part = NativeSwitchPart.CheckedContent,
            disabled = false,
            loading = true,
            hovered = true,
            pressed = true,
            focused = true,
            checked = true,
        )

        assertSame(thumbStyle, style.resolve(NativeSwitchPart.Thumb))
        assertSame(contentInteractions, interactions.resolve(NativeSwitchPart.CheckedContent))
        assertTrue(state.loading)
        assertFalse(state.enabled)
        assertTrue(state.checked)
        assertTrue(state.selected)
        assertTrue(state.hovered)
        assertTrue(state.pressed)
        assertTrue(state.focused)
    }

    @Test
    fun switchOperationUsesStandardOrderAndLoadingRunsNothing() {
        val calls = mutableListOf<String>()

        assertTrue(
            dispatchNativeSwitchOperation(
                enabled = true,
                builtIn = { calls += "toggle" },
                part = NativeInteractions(onClick = { calls += "thumb" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = pointerEvent(),
            ),
        )
        assertEquals(listOf("toggle", "thumb", "root"), calls)

        calls.clear()
        assertFalse(
            dispatchNativeSwitchOperation(
                enabled = false,
                builtIn = { calls += "toggle" },
                part = NativeInteractions(onClick = { calls += "rail" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = pointerEvent(),
            ),
        )
        assertTrue(calls.isEmpty())
    }

    @Test
    fun tabsScopeCarriesStableIndexLabelAndFocusState() {
        val scope = NativeTabsPartScope(
            part = NativeTabsPart.Close,
            index = 4,
            label = "Settings",
        )
        val state = nativeTabsPartState(
            scope = scope,
            disabled = false,
            active = true,
            closable = true,
            type = NativeTabsType.Card,
            position = NativeTabsPosition.Bottom,
            hovered = true,
            pressed = true,
            focused = true,
        )

        assertEquals(NativeTabsPart.Close, state.part)
        assertEquals(4, state.index)
        assertEquals("Settings", state.label)
        assertTrue(state.enabled)
        assertTrue(state.active)
        assertTrue(state.selected)
        assertTrue(state.closable)
        assertTrue(state.hovered)
        assertTrue(state.pressed)
        assertTrue(state.focused)
        assertEquals(NativeTabsType.Card, state.type)
        assertEquals(NativeTabsPosition.Bottom, state.position)
    }

    @Test
    fun tabsInteractionResolverReceivesExactRepeatedIdentity() {
        var resolvedScope: NativeTabsPartScope? = null
        val interactions = NativeTabsInteractions(
            label = NativeTabsPartInteractions { scope ->
                resolvedScope = scope
                NativeInteractions(onDoubleClick = {})
            },
        )
        val scope = NativeTabsPartScope(
            part = NativeTabsPart.Label,
            index = 2,
            label = "Profile",
        )

        assertTrue(interactions.resolve(scope)?.onDoubleClick != null)
        assertEquals(scope, resolvedScope)
    }

    @Test
    fun tabsOperationRunsBuiltInBeforePartAndConsumeStopsRoot() {
        val calls = mutableListOf<String>()

        assertTrue(
            dispatchNativeTabsOperation(
                enabled = true,
                builtIn = { calls += "close" },
                part = NativeInteractions(
                    onClick = {
                        calls += "closePart"
                        it.consume()
                    },
                ),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = pointerEvent(),
            ),
        )
        assertEquals(listOf("close", "closePart"), calls)
    }

    @Test
    fun disabledTabOperationRunsNothing() {
        val calls = mutableListOf<String>()

        assertFalse(
            dispatchNativeTabsOperation(
                enabled = false,
                builtIn = { calls += "select" },
                part = NativeInteractions(onClick = { calls += "tab" }),
                root = NativeInteractions(onClick = { calls += "root" }),
                kind = NativeInteractionKind.Click,
                event = pointerEvent(),
            ),
        )
        assertTrue(calls.isEmpty())
    }

    private fun pointerEvent(): NativePointerEvent = NativePointerEvent(
        position = Offset.Zero,
        button = NativePointerButton.Primary,
        modifiers = NativeKeyModifiers(),
    )
}

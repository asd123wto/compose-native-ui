package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class NativeR6SimpleCustomizationTest {
    @Test
    fun simpleFamiliesExposeRootOnlyContracts() {
        assertEquals(listOf(NativeEllipsisPart.Root), NativeEllipsisPart.entries)
        assertEquals(listOf(NativeGradientTextPart.Root), NativeGradientTextPart.entries)
        assertEquals(listOf(NativeIconPart.Root), NativeIconPart.entries)
        assertEquals(listOf(NativeTypographyPart.Root), NativeTypographyPart.entries)
        assertEquals(listOf(NativeCountdownPart.Root), NativeCountdownPart.entries)
        assertEquals(listOf(NativeCodePart.Root), NativeCodePart.entries)
        assertEquals(listOf(NativeNumberAnimationPart.Root), NativeNumberAnimationPart.entries)
        assertEquals(listOf(NativeTimePart.Root), NativeTimePart.entries)
        assertEquals(listOf(NativeHighlightPart.Root), NativeHighlightPart.entries)
        assertEquals(listOf(NativeMarqueePart.Root), NativeMarqueePart.entries)
        assertEquals(listOf(NativeFlexPart.Root), NativeFlexPart.entries)
        assertEquals(listOf(NativeGridPart.Root), NativeGridPart.entries)
        assertEquals(listOf(NativeSpacePart.Root), NativeSpacePart.entries)
        assertEquals(listOf(NativeElementPart.Root), NativeElementPart.entries)
    }

    @Test
    fun rootStylesReceiveComponentSpecificState() {
        val ellipsis = NativeEllipsisPartStyle { Modifier }
        val code = NativeCodePartStyle { Modifier }
        val layout = NativeFlexPartStyle { Modifier }

        assertSame(ellipsis, NativeEllipsisStyle(root = ellipsis).root)
        assertSame(code, NativeCodeStyle(root = code).root)
        assertSame(layout, NativeFlexStyle(root = layout).root)

        val state = NativeCodePartState(
            state = nativeR6PartState(hovered = true, pressed = true),
            inline = false,
            wordWrap = true,
            showLineNumbers = true,
            highlighted = true,
        )
        assertTrue(state.hovered && state.pressed)
        assertTrue(state.wordWrap && state.showLineNumbers && state.highlighted)
    }

    @Test
    fun typographyUsesOneRootContractForIndependentPublicEntries() {
        assertEquals(
            listOf(
                NativeTypographyKind.Text,
                NativeTypographyKind.Code,
                NativeTypographyKind.Link,
                NativeTypographyKind.Paragraph,
                NativeTypographyKind.Heading,
                NativeTypographyKind.Blockquote,
                NativeTypographyKind.UnorderedList,
                NativeTypographyKind.OrderedList,
                NativeTypographyKind.ListItem,
                NativeTypographyKind.HorizontalRule,
            ),
            NativeTypographyKind.entries,
        )
        val heading = NativeTypographyPartState(
            state = NativePartState(),
            kind = NativeTypographyKind.Heading,
            level = 3,
        )
        assertEquals(3, heading.level)
    }

    @Test
    fun rootOnlyClickRunsBuiltInBeforeRootInteraction() {
        val calls = mutableListOf<String>()
        val rootInteractions = NativeInteractions(onClick = { calls += "root" })
        val dispatcher = NativePartInteractionDispatcher(NativeSingleRootPart.Root).apply {
            resolveInteractions = { rootInteractions }
        }
        dispatcher.tracker.rememberPrimary(pointerSnapshot(NativeSingleRootPart.Root))
        dispatcher.performClick(NativeSingleRootPart.Root) { calls += "built-in" }
        assertEquals(listOf("built-in", "root"), calls)
    }

    private fun <P : Any> pointerSnapshot(part: P) = NativePartPointerSnapshot(
        part = part,
        position = Offset.Zero,
        button = NativePointerButton.Primary,
        modifiers = NativeKeyModifiers(),
    )
}

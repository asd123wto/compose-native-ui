package xyz.labmem.compose.nativeui.components

import kotlin.test.*

class NativeDropdownKeyboardTreeTest {
    private val tree = NativeDropdownKeyboardTree(
        listOf(
            NativeDropdownGroupOption(
                key = "people",
                label = "People",
                children = listOf(
                    NativeDropdownOption(key = "jay", label = "Jay"),
                    NativeDropdownOption(key = "daisy", label = "Daisy", disabled = true),
                ),
            ),
            NativeDropdownDividerOption(key = "divider"),
            NativeDropdownOption(
                key = "others",
                label = "Others",
                children = listOf(NativeDropdownOption(key = "jordan", label = "Jordan")),
            ),
            NativeDropdownOption(key = "hidden", label = "Hidden", show = false),
            NativeDropdownRenderOption(key = "render", render = {}),
        ),
    )

    @Test
    fun traversesTheNaiveKeyboardSequenceAcrossGroupsAndSubmenus() {
        val jay = assertNotNull(tree.firstAvailable())
        assertEquals("jay", jay.key)

        val others = assertNotNull(tree.move(jay.key, NativeDropdownKeyboardDirection.Down))
        assertEquals("others", others.key)

        val jordan = assertNotNull(tree.move(others.key, NativeDropdownKeyboardDirection.Right))
        assertEquals("jordan", jordan.key)
        assertEquals(listOf("others", "jordan"), jordan.path)

        val parent = assertNotNull(tree.move(jordan.key, NativeDropdownKeyboardDirection.Left))
        assertEquals("others", parent.key)

        val previous = assertNotNull(tree.move(parent.key, NativeDropdownKeyboardDirection.Up))
        assertEquals("jay", previous.key)
    }

    @Test
    fun onlyLeavesAreSelectableAndBoundariesDoNotWrap() {
        assertTrue(tree.isLeaf("jay"))
        assertFalse(tree.isLeaf("others"))
        assertNull(tree.move("jay", NativeDropdownKeyboardDirection.Up))
        assertNull(tree.move("others", NativeDropdownKeyboardDirection.Down))
        assertNull(tree.move("jay", NativeDropdownKeyboardDirection.Left))
        assertNull(tree.move("jay", NativeDropdownKeyboardDirection.Right))
    }

    @Test
    fun absentOrHiddenCurrentKeyStartsAtTheFirstAvailableOption() {
        assertEquals("jay", tree.move(null, NativeDropdownKeyboardDirection.Down)?.key)
        assertEquals("jay", tree.move("hidden", NativeDropdownKeyboardDirection.Up)?.key)
        assertNull(tree.targetFor("hidden"))
        assertNull(tree.targetFor("daisy")?.takeIf { !it.option.disabled })
    }

    @Test
    fun arrowDirectionTracksTheFinalFollowerPlacement() {
        assertEquals(NativeDropdownArrowDirection.Up, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.BottomStart))
        assertEquals(NativeDropdownArrowDirection.Up, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.Bottom))
        assertEquals(NativeDropdownArrowDirection.Up, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.BottomEnd))
        assertEquals(NativeDropdownArrowDirection.Down, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.TopStart))
        assertEquals(NativeDropdownArrowDirection.Down, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.Top))
        assertEquals(NativeDropdownArrowDirection.Down, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.TopEnd))
        assertEquals(NativeDropdownArrowDirection.Left, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.RightStart))
        assertEquals(NativeDropdownArrowDirection.Left, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.Right))
        assertEquals(NativeDropdownArrowDirection.Left, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.RightEnd))
        assertEquals(NativeDropdownArrowDirection.Right, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.LeftStart))
        assertEquals(NativeDropdownArrowDirection.Right, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.Left))
        assertEquals(NativeDropdownArrowDirection.Right, nativeDropdownArrowDirectionForPlacement(NativePopupPlacement.LeftEnd))
    }
}

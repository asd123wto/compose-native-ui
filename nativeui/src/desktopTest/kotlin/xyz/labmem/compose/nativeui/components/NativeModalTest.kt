package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Regression tests for NativeModal transform origin and visibility helpers.
 *
 * @author ltty
 */
class NativeModalTest {
    @Test
    fun createReturnsReactiveAndUsesUniqueId() {
        val state = NativeModalHostState()

        val first = state.create(NativeModalOptions(id = 7, title = "First"))
        val second = state.create(NativeModalOptions(id = 7, title = "Second"))

        assertEquals(7, first.id)
        assertTrue(second.id != first.id)
        assertEquals(listOf("First", "Second"), state.items.map { it.title })
    }

    @Test
    fun reactiveUpdatesCurrentModal() {
        val state = NativeModalHostState()
        val reactive = state.create(
            NativeModalOptions(
                preset = NativeModalPreset.Card,
                mountTarget = NativeModalMountTarget.Parent,
                title = "Initial",
                content = "Before",
            ),
        )

        reactive.title = "Updated"
        reactive.content = "After"
        reactive.preset = NativeModalPreset.Dialog

        val item = state.items.single()
        assertEquals("Updated", item.title)
        assertEquals("After", item.content)
        assertEquals(NativeModalPreset.Dialog, item.preset)
        assertEquals(NativeModalMountTarget.Parent, item.mountTarget)
    }

    @Test
    fun destroyRequestsLeaveBeforeRemoval() {
        val state = NativeModalHostState()
        val reactive = state.create(NativeModalOptions(title = "Leaving"))

        reactive.destroy()

        assertEquals(1, state.items.size)
        assertFalse(state.items.single().show)

        state.removeAllHidden()

        assertTrue(state.items.isEmpty())
    }

    @Test
    fun destroyAllMarksAllVisibleItemsHidden() {
        val state = NativeModalHostState()
        state.open(title = "One")
        state.open(title = "Two")

        state.destroyAll()

        assertEquals(2, state.items.size)
        assertTrue(state.items.all { !it.show })
    }

    @Test
    fun updateReturnsFalseForMissingId() {
        val state = NativeModalHostState()

        val updated = state.update(404) { it.copy(title = "Nope") }

        assertFalse(updated)
    }
}

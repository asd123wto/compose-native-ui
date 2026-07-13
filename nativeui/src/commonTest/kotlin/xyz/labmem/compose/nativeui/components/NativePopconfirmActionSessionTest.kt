package xyz.labmem.compose.nativeui.components

import kotlin.test.*

class NativePopconfirmActionSessionTest {
    @Test
    fun onlyOneDefaultActionCanRunInAnOpenSession() {
        val session = NativePopconfirmActionSession()
        session.open()

        val positive = session.begin(NativePopconfirmAction.Positive)
        assertTrue(positive != null)
        assertEquals(NativePopconfirmAction.Positive, session.activeAction)
        assertNull(session.begin(NativePopconfirmAction.Negative))

        session.finish(positive)
        assertNull(session.activeAction)
        assertTrue(session.begin(NativePopconfirmAction.Negative) != null)
    }

    @Test
    fun staleActionCannotAffectReopenedSession() {
        val session = NativePopconfirmActionSession()
        session.open()
        val first = requireNotNull(session.begin(NativePopconfirmAction.Positive))

        session.invalidate()
        session.open()
        val second = requireNotNull(session.begin(NativePopconfirmAction.Negative))

        assertFalse(session.isCurrent(first))
        session.finish(first)
        assertEquals(NativePopconfirmAction.Negative, session.activeAction)
        assertTrue(session.isCurrent(second))
    }

    @Test
    fun finishingFalseResultRestoresTheSameVisibleSession() {
        val session = NativePopconfirmActionSession()
        session.open()
        val token = requireNotNull(session.begin(NativePopconfirmAction.Positive))

        assertFalse(nativePopconfirmShouldClose(false))
        session.finish(token)

        assertNull(session.activeAction)
        assertTrue(session.begin(NativePopconfirmAction.Negative) != null)
    }

    @Test
    fun invalidateRejectsActionsUntilTheNextOpen() {
        val session = NativePopconfirmActionSession()
        assertNull(session.begin(NativePopconfirmAction.Positive))

        session.open()
        val token = requireNotNull(session.begin(NativePopconfirmAction.Positive))
        session.invalidate()

        assertFalse(session.isCurrent(token))
        assertNull(session.activeAction)
        assertNull(session.begin(NativePopconfirmAction.Negative))
    }
}

package xyz.labmem.compose.nativeui.debug

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import xyz.labmem.compose.nativeui.inspection.NativeInspectionNode
import xyz.labmem.compose.nativeui.inspection.NativeInspectionValue
import xyz.labmem.compose.nativeui.inspection.NativeNoOpInspectionSink
import kotlin.test.*

class NativeInspectionStateTest {
    @Test
    fun detachedRegistrationDoesNotPublishNode() {
        val state = NativeInspectionState()
        state.sink.createRegistration(rootId = "window-a", parentId = null)

        assertEquals(emptyList(), state.nodes)
    }

    @Test
    fun registrationNormalizesIdentityUpdatesAndUnregisters() {
        val state = NativeInspectionState()
        val registration = state.sink.createRegistration(rootId = "window-a", parentId = "parent")
        registration.attach(
            node(
                id = "caller-id",
                rootId = "caller-root",
                component = "NativeButton",
            ),
        )

        val registered = state.node(registration.nodeId)
        assertEquals("window-a", registered?.rootId)
        assertEquals("parent", registered?.parentId)
        assertEquals("NativeButton", registered?.component)

        registration.update(
            node(
                id = "ignored",
                rootId = "ignored",
                component = "NativeButton",
                bounds = Rect(10f, 20f, 110f, 64f),
            ),
        )
        assertEquals(Rect(10f, 20f, 110f, 64f), state.node(registration.nodeId)?.boundsInWindow)

        registration.unregister()
        assertNull(state.node(registration.nodeId))
    }

    @Test
    fun clearRootKeepsOtherWindows() {
        val state = NativeInspectionState()
        val first = state.sink.createRegistration(rootId = "window-a", parentId = null)
        val second = state.sink.createRegistration(rootId = "window-b", parentId = null)
        first.attach(node(first.nodeId, "window-a", "NativeCard"))
        second.attach(node(second.nodeId, "window-b", "NativeTabs"))

        state.clearRoot("window-a")

        assertNull(state.node(first.nodeId))
        assertEquals("NativeTabs", state.node(second.nodeId)?.component)
    }

    @Test
    fun clearRootInvalidatesRegistrationsThatHaveNotAttachedYet() {
        val state = NativeInspectionState()
        val pending = state.sink.createRegistration(rootId = "window-a", parentId = null)

        state.clearRoot("window-a")
        pending.attach(node(pending.nodeId, "window-a", "NativeButton"))
        pending.recordComposition(1_000L)

        assertNull(state.node(pending.nodeId))
        assertEquals(0, state.sampleCompositionStats(1_000L).mountedNodes)
    }

    @Test
    fun unregisteredRegistrationCannotAttachAgain() {
        val state = NativeInspectionState()
        val registration = state.attach(
            rootId = "window-a",
            component = "NativeButton",
            bounds = Rect(0f, 0f, 100f, 40f),
        )

        registration.unregister()
        registration.attach(node(registration.nodeId, "window-a", "NativeButton"))

        assertNull(state.node(registration.nodeId))
        assertEquals(1L, state.compositionSummary.disposeCount)
    }

    @Test
    fun hitTestPrefersTheDeepestRegisteredNode() {
        val state = NativeInspectionState()
        val root = state.attach("window-a", component = "NativeCard", bounds = Rect(0f, 0f, 200f, 200f))
        val child = state.attach(
            rootId = "window-a",
            parentId = root.nodeId,
            component = "NativeButton",
            bounds = Rect(20f, 20f, 180f, 100f),
        )
        val label = state.attach(
            rootId = "window-a",
            parentId = child.nodeId,
            component = "NativeButton",
            bounds = Rect(40f, 40f, 120f, 80f),
        )

        assertEquals(label.nodeId, state.hitTest("window-a", Offset(60f, 60f))?.id)
        assertEquals(root.nodeId, state.hitTest("window-a", Offset(10f, 10f))?.id)
        assertNull(state.hitTest("window-a", Offset(240f, 240f)))
    }

    @Test
    fun hitTestPrefersSmallerBoundsThenLaterRegistrationAtTheSameDepth() {
        val state = NativeInspectionState()
        state.attach("window-a", component = "Large", bounds = Rect(0f, 0f, 200f, 200f))
        val small = state.attach("window-a", component = "Small", bounds = Rect(20f, 20f, 80f, 80f))

        assertEquals(small.nodeId, state.hitTest("window-a", Offset(40f, 40f))?.id)

        val latest = state.attach("window-a", component = "Latest", bounds = Rect(20f, 20f, 80f, 80f))
        assertEquals(latest.nodeId, state.hitTest("window-a", Offset(40f, 40f))?.id)
    }

    @Test
    fun selectionHoverAndUnmountStayInSyncWithTheRegistry() {
        val state = NativeInspectionState()
        val registration = state.attach(
            rootId = "window-a",
            component = "NativeButton",
            bounds = Rect(10f, 10f, 110f, 60f),
        )

        state.setSelectionMode(true)
        assertTrue(state.selectionMode)
        assertEquals(registration.nodeId, state.hoverAt("window-a", Offset(20f, 20f))?.id)
        assertEquals(registration.nodeId, state.selectAt("window-a", Offset(20f, 20f))?.id)

        registration.unregister()

        assertNull(state.selectedNode)
        assertNull(state.hoveredNode)
        state.setSelectionMode(false)
        assertFalse(state.selectionMode)
    }

    @Test
    fun popupRootsAreUniqueAndClosingRemovesTheirNodes() {
        val state = NativeInspectionState()
        val firstRoot = state.sink.allocateRootId(parentRootId = "window-a", kind = "popup")
        val secondRoot = state.sink.allocateRootId(parentRootId = "window-a", kind = "popup")
        assertNotEquals(firstRoot, secondRoot)
        assertTrue(firstRoot.startsWith("window-a:popup"))

        val registration = state.attach(
            rootId = firstRoot,
            component = "NativeSelect",
            bounds = Rect(0f, 0f, 120f, 160f),
        )
        assertEquals(listOf(firstRoot), state.rootIds)

        registration.unregister()

        assertTrue(state.nodesInRoot(firstRoot).isEmpty())
        assertTrue(state.rootIds.isEmpty())
    }

    @Test
    fun disabledNoOpSinkNeverPublishesRegistrations() {
        assertFalse(NativeNoOpInspectionSink.enabled)
        val registration = NativeNoOpInspectionSink.createRegistration("window-a", null)
        registration.attach(node("ignored", "window-a", "NativeButton"))
        registration.update(node("ignored", "window-a", "NativeCard"))
        registration.unregister()

        assertEquals("", registration.nodeId)
    }

    @Test
    fun compositionCountersPublishOnlyWhenSampled() {
        val state = NativeInspectionState()
        val registration = state.attach(
            rootId = "window-a",
            component = "NativeButton",
            bounds = Rect(0f, 0f, 100f, 40f),
        )

        registration.recordComposition(1_000L)
        registration.recordComposition(1_250L)
        registration.recordLayout()
        registration.recordDraw()
        registration.recordDraw()
        assertNull(state.node(registration.nodeId)?.composition)

        val sampled = state.sampleCompositionStats(nowMillis = 1_500L)
        val stats = state.node(registration.nodeId)?.composition
        assertEquals(2L, stats?.compositionPasses)
        assertEquals(1L, stats?.estimatedRecompositionPasses)
        assertEquals(2.0, stats?.passesPerSecond)
        assertEquals(0.4, stats?.passesPerSecondFiveSecondAverage)
        assertEquals(1L, stats?.layoutPasses)
        assertEquals(2L, stats?.drawPasses)
        assertEquals(1L, stats?.mountCount)
        assertEquals(1_000L, stats?.firstComposedAtMillis)
        assertEquals(1_250L, stats?.lastComposedAtMillis)
        assertEquals(1, sampled.mountedNodes)
        assertEquals(1L, sampled.mountCount)
        assertEquals(1L, sampled.layoutPasses)
        assertEquals(2L, sampled.drawPasses)

        registration.unregister()
        assertEquals(1L, state.compositionSummary.disposeCount)
        assertEquals(0, state.compositionSummary.mountedNodes)
    }

    @Test
    fun compositionRatesPruneOneAndFiveSecondWindows() {
        val state = NativeInspectionState()
        val registration = state.attach(
            rootId = "window-a",
            component = "NativeButton",
            bounds = Rect(0f, 0f, 100f, 40f),
        )
        listOf(0L, 1_000L, 4_500L, 5_000L).forEach(registration::recordComposition)

        state.sampleCompositionStats(nowMillis = 5_000L)
        assertEquals(2.0, state.node(registration.nodeId)?.composition?.passesPerSecond)
        assertEquals(0.8, state.node(registration.nodeId)?.composition?.passesPerSecondFiveSecondAverage)

        state.sampleCompositionStats(nowMillis = 6_001L)
        assertEquals(0.0, state.node(registration.nodeId)?.composition?.passesPerSecond)
        assertEquals(0.4, state.node(registration.nodeId)?.composition?.passesPerSecondFiveSecondAverage)

        state.sampleCompositionStats(nowMillis = 10_001L)
        assertEquals(0.0, state.node(registration.nodeId)?.composition?.passesPerSecondFiveSecondAverage)
    }

    private fun NativeInspectionState.attach(
        rootId: String,
        parentId: String? = null,
        component: String,
        bounds: Rect,
    ) = sink.createRegistration(rootId = rootId, parentId = parentId).also { registration ->
        registration.attach(
            node(
                id = registration.nodeId,
                rootId = rootId,
                parentId = parentId,
                component = component,
                bounds = bounds,
            ),
        )
    }

    private fun node(
        id: String,
        rootId: String,
        component: String,
        parentId: String? = null,
        bounds: Rect? = null,
    ): NativeInspectionNode = NativeInspectionNode(
        id = id,
        rootId = rootId,
        parentId = parentId,
        component = component,
        boundsInWindow = bounds,
        properties = mapOf("enabled" to NativeInspectionValue.BooleanValue(true)),
    )
}

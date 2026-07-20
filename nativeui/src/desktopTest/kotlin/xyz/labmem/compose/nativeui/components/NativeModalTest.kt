package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeTheme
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
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun parentCardModalKeepsFooterVisibleAndDragsFromHeader() {
        var panelBounds = Rect.Zero
        var headerBounds = Rect.Zero
        var contentBounds = Rect.Zero
        var footerBounds = Rect.Zero
        val scene = ImageComposeScene(
            width = 640,
            height = 360,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                Box(Modifier.size(width = 640.dp, height = 360.dp)) {
                    Box(
                        Modifier
                            .offset(x = 50.dp, y = 40.dp)
                            .size(width = 540.dp, height = 280.dp),
                    ) {
                        NativeModal(
                            show = true,
                            preset = NativeModalPreset.Card,
                            mountTarget = NativeModalMountTarget.Parent,
                            width = 460.dp,
                            closable = true,
                            draggable = true,
                            transformOrigin = NativeModalTransformOrigin.Center,
                            contentScrollable = true,
                            contentHeight = 520.dp,
                            style = NativeModalStyle(
                                panel = NativeModalPartStyle {
                                    Modifier.onGloballyPositioned { panelBounds = it.boundsInRoot() }
                                },
                            ),
                            header = {
                                Box(
                                    Modifier
                                        .height(24.dp)
                                        .fillMaxWidth()
                                        .onGloballyPositioned { headerBounds = it.boundsInRoot() },
                                )
                            },
                            footer = {
                                Box(
                                    Modifier
                                        .height(32.dp)
                                        .fillMaxWidth()
                                        .onGloballyPositioned { footerBounds = it.boundsInRoot() },
                                )
                            },
                        ) {
                            Box(
                                Modifier
                                    .size(width = 400.dp, height = 600.dp)
                                    .onGloballyPositioned { contentBounds = it.boundsInRoot() },
                            )
                        }
                    }
                }
            }
        }

        try {
            repeat(24) { frame ->
                scene.render((frame + 1) * 20_000_000L)
            }

            assertTrue(panelBounds.height > 0f, "Expected modal panel to be measured: panel=$panelBounds, header=$headerBounds, content=$contentBounds, footer=$footerBounds")
            assertTrue(headerBounds.height > 0f, "Expected modal header to be measured: panel=$panelBounds, header=$headerBounds, content=$contentBounds, footer=$footerBounds")
            assertTrue(panelBounds.height <= 248f, "Expected panel inside parent viewport, got $panelBounds")
            assertTrue(contentBounds.height < 520f, "Expected modal content viewport to shrink, got $contentBounds")
            assertTrue(footerBounds.height > 0f, "Expected modal footer to be measured: panel=$panelBounds, header=$headerBounds, content=$contentBounds, footer=$footerBounds")
            assertTrue(footerBounds.top >= contentBounds.bottom, "Expected footer after content: $footerBounds, $contentBounds")
            assertTrue(footerBounds.bottom <= panelBounds.bottom, "Expected footer inside modal panel: $footerBounds, $panelBounds")

            val initialPanelBounds = panelBounds
            scene.dragFromTo(
                start = Offset(headerBounds.left + 48f, headerBounds.center.y),
                end = Offset(headerBounds.left + 72f, headerBounds.center.y),
            )

            assertTrue(
                panelBounds.left >= initialPanelBounds.left + 20f,
                "Expected header drag to move modal panel: before=$initialPanelBounds, after=$panelBounds",
            )
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun scrollableCardKeepsFooterInsideShortHeightConstraint() {
        var contentBounds = Rect.Zero
        var footerBounds = Rect.Zero
        val scene = ImageComposeScene(
            width = 520,
            height = 280,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                Box(Modifier.size(width = 520.dp, height = 280.dp)) {
                    NativeCard(
                        modifier = Modifier
                            .width(420.dp)
                            .heightIn(max = 248.dp),
                        title = "Edit",
                        contentScrollable = true,
                        contentHeight = 420.dp,
                        style = NativeCardStyle(
                            content = NativePartStyle {
                                Modifier.onGloballyPositioned { contentBounds = it.boundsInRoot() }
                            },
                            footer = NativePartStyle {
                                Modifier.onGloballyPositioned { footerBounds = it.boundsInRoot() }
                            },
                        ),
                        footer = {
                            Box(
                                Modifier
                                    .height(32.dp)
                                    .fillMaxWidth(),
                            )
                        },
                    ) {
                        Box(
                            Modifier
                                .size(width = 360.dp, height = 500.dp),
                        )
                    }
                }
            }
        }

        try {
            repeat(3) { scene.render() }

            assertTrue(contentBounds.height < 420f, "Expected content viewport to shrink, got $contentBounds")
            assertTrue(footerBounds.height > 0f, "Expected footer to be measured")
            assertTrue(footerBounds.top >= contentBounds.bottom, "Expected footer after content: $footerBounds, $contentBounds")
            assertTrue(footerBounds.bottom <= 248f, "Expected visible footer inside card, got $footerBounds")
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun scrollableCardWrapsShortContentBelowMaximumHeight() {
        var cardBounds = Rect.Zero
        var contentBounds = Rect.Zero
        var footerBounds = Rect.Zero
        val scene = ImageComposeScene(
            width = 720,
            height = 540,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeCard(
                    modifier = Modifier
                        .width(620.dp)
                        .onGloballyPositioned { cardBounds = it.boundsInRoot() },
                    title = "Edit",
                    contentScrollable = true,
                    contentHeight = 360.dp,
                    style = NativeCardStyle(
                        content = NativePartStyle {
                            Modifier.onGloballyPositioned { contentBounds = it.boundsInRoot() }
                        },
                        footer = NativePartStyle {
                            Modifier.onGloballyPositioned { footerBounds = it.boundsInRoot() }
                        },
                    ),
                    footer = {
                        Box(Modifier.fillMaxWidth().height(32.dp))
                    },
                ) {
                    Box(Modifier.fillMaxWidth().height(96.dp))
                }
            }
        }

        try {
            repeat(3) { scene.render() }

            assertTrue(contentBounds.height < 200f, "Expected short content to wrap below max height, got $contentBounds")
            assertTrue(footerBounds.top >= contentBounds.bottom, "Expected footer after content: $footerBounds, $contentBounds")
            assertTrue(cardBounds.height < 360f, "Expected compact card instead of fixed-height content viewport, got $cardBounds")
        } finally {
            scene.close()
        }
    }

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

    @OptIn(ExperimentalComposeUiApi::class)
    private fun ImageComposeScene.dragFromTo(start: Offset, end: Offset) {
        sendPointerEvent(
            eventType = PointerEventType.Move,
            position = start,
            buttons = PointerButtons(),
        )
        render()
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
}

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeConfig
import xyz.labmem.compose.nativeui.theme.NativeLocale
import xyz.labmem.compose.nativeui.theme.NativeTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NativeReorderableListDesktopTest {
    private data class Item(
        val id: String,
        val enabled: Boolean = true,
        val fixed: Boolean = false,
    )

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun pointerInputCancellationRestoresTheDragLifecycle() {
        var enabled by mutableStateOf(true)
        var startCalls = 0
        var cancelCalls = 0
        var endCalls = 0
        var moveCalls = 0
        val items = listOf(Item("a"), Item("b"), Item("c"))
        val scene = reorderScene(
            items = items,
            enabled = { enabled },
            dragHandleOnly = { false },
            onMove = { _, _ -> moveCalls += 1 },
            onDragStart = { startCalls += 1 },
            onDragCancel = { cancelCalls += 1 },
            onDragEnd = { endCalls += 1 },
        )

        try {
            val start = Offset(120f, 24f)
            scene.render()
            scene.sendPointerEvent(
                eventType = PointerEventType.Move,
                position = start,
                buttons = PointerButtons(),
            )
            scene.sendPointerEvent(
                eventType = PointerEventType.Press,
                position = start,
                buttons = PointerButtons(isPrimaryPressed = true),
                button = PointerButton.Primary,
            )
            scene.render()
            scene.sendPointerEvent(
                eventType = PointerEventType.Move,
                position = Offset(120f, 44f),
                buttons = PointerButtons(isPrimaryPressed = true),
            )
            scene.render()
            scene.sendPointerEvent(
                eventType = PointerEventType.Move,
                position = Offset(120f, 116f),
                buttons = PointerButtons(isPrimaryPressed = true),
            )
            scene.render()
            assertEquals(1, startCalls)

            enabled = false
            scene.render()
            scene.render()

            assertEquals(1, cancelCalls)
            assertEquals(0, endCalls)
            assertEquals(0, moveCalls)

            scene.sendPointerEvent(
                eventType = PointerEventType.Release,
                position = Offset(120f, 116f),
                buttons = PointerButtons(),
                button = PointerButton.Primary,
            )
            scene.render()
            assertEquals(1, cancelCalls)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun accessibilityActionsFollowTheActualGestureOwner() {
        var enabled by mutableStateOf(true)
        var handleOnly by mutableStateOf(true)
        val moves = mutableListOf<Pair<Int, Int>>()
        val lifecycle = mutableListOf<NativeReorderEvent<Item>>()
        val items = listOf(
            Item("a"),
            Item("b"),
            Item("fixed", fixed = true),
            Item("disabled", enabled = false),
        )
        val scene = reorderScene(
            items = items,
            enabled = { enabled },
            dragHandleOnly = { handleOnly },
            onMove = { from, to -> moves += from to to },
            onDragStart = { lifecycle += it },
            onDragMove = { lifecycle += it },
            onDragEnd = { lifecycle += it },
        )

        try {
            scene.render()
            val handleNodes = scene.reorderSemanticsNodes()
            assertEquals(items.size, handleNodes.size)
            handleNodes.forEach { node ->
                assertEquals(Role.Button, node.config.getOrNull(SemanticsProperties.Role))
                assertTrue(node.boundsInRoot.width in 27.5f..28.5f)
            }

            val firstActions = handleNodes[0].config.getOrNull(SemanticsActions.CustomActions).orEmpty()
            assertEquals(listOf("Move down"), firstActions.map { it.label })
            assertEquals(
                listOf("Move up"),
                handleNodes[1].config.getOrNull(SemanticsActions.CustomActions).orEmpty().map { it.label },
            )
            assertTrue(handleNodes[2].config.contains(SemanticsProperties.Disabled))
            assertTrue(handleNodes[3].config.contains(SemanticsProperties.Disabled))
            assertTrue(handleNodes[2].config.getOrNull(SemanticsActions.CustomActions).orEmpty().isEmpty())
            assertTrue(handleNodes[3].config.getOrNull(SemanticsActions.CustomActions).orEmpty().isEmpty())

            assertTrue(firstActions.single().action())
            scene.render()
            assertEquals(listOf(0 to 1), moves)
            assertEquals(3, lifecycle.size)
            assertTrue(lifecycle.all { it.trigger == NativeReorderTrigger.Keyboard })

            handleOnly = false
            scene.render()
            val rowNodes = scene.reorderSemanticsNodes()
            assertEquals(items.size, rowNodes.size)
            assertTrue(rowNodes.all { it.boundsInRoot.width > 200f })

            enabled = false
            scene.render()
            scene.reorderSemanticsNodes().forEach { node ->
                assertTrue(node.config.contains(SemanticsProperties.Disabled))
                assertTrue(node.config.getOrNull(SemanticsActions.CustomActions).orEmpty().isEmpty())
            }
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun reorderScene(
        items: List<Item>,
        enabled: () -> Boolean,
        dragHandleOnly: () -> Boolean,
        onMove: (Int, Int) -> Unit,
        onDragStart: (NativeReorderEvent<Item>) -> Unit,
        onDragMove: (NativeReorderEvent<Item>) -> Unit = {},
        onDragCancel: (NativeReorderEvent<Item>) -> Unit = {},
        onDragEnd: (NativeReorderEvent<Item>) -> Unit,
    ): ImageComposeScene = ImageComposeScene(
        width = 240,
        height = 220,
        density = Density(1f),
    ) {
        NativeTheme(
            darkTheme = false,
            config = NativeConfig(locale = NativeLocale.enUS()),
        ) {
            NativeReorderableList(
                items = items,
                key = Item::id,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled(),
                dragHandleOnly = dragHandleOnly(),
                isItemEnabled = Item::enabled,
                isItemFixed = Item::fixed,
                onMove = onMove,
                onDragStart = onDragStart,
                onDragMove = onDragMove,
                onDragCancel = onDragCancel,
                onDragEnd = onDragEnd,
            ) { item, dragHandle ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    dragHandle()
                    Text(item.id)
                }
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun ImageComposeScene.reorderSemanticsNodes(): List<SemanticsNode> {
        return semanticsOwners
            .flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
            .filter { node ->
                node.config.getOrNull(SemanticsProperties.ContentDescription)
                    ?.contains("Reorder item") == true
            }
            .sortedBy { it.boundsInRoot.top }
    }
}

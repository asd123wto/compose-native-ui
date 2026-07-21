package xyz.labmem.compose.nativeui.demo

import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ListReorderDemoTest {
    @Test
    fun acceptanceDatasetIsLongUniqueAndIncludesBoundaries() {
        val items = reorderDemoInitialItems()

        assertTrue(items.size >= 20)
        assertEquals(items.size, items.map(ReorderDemoItem::id).distinct().size)
        assertTrue(items.any { item -> item.id == "security" && item.fixed })
        assertTrue(items.any { item -> item.id == "archive" && item.disabled })
    }

    @Test
    fun externalRefreshPreservesOrderAndCountWhileChangingKeySet() {
        val items = reorderDemoInitialItems()
        val refreshed = reorderDemoRefreshItems(items, refreshVersion = 1)

        assertEquals(items.size, refreshed.size)
        assertFalse(items.map(ReorderDemoItem::id).toSet() == refreshed.map(ReorderDemoItem::id).toSet())
        assertEquals(
            items.map { item -> item.copy(id = "") },
            refreshed.map { item -> item.copy(id = "") },
        )
    }

    @Test
    fun demoKeepsBusinessOrderAcrossLocaleChangesAndShowsTrigger() {
        val source = locateRepositoryRoot().resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/ListDocPage.kt",
        ).readText()

        assertFalse(source.contains("remember(locale.localeTag)"))
        assertTrue(source.contains("mutableStateOf<NativeReorderEvent<ReorderDemoItem>?>"))
        assertTrue(source.contains("event.trigger"))
        assertTrue(source.contains("onDragCancel ="))
        assertTrue(source.contains("delay(350)"))
    }

    private fun locateRepositoryRoot(): Path {
        var current = Path.of(System.getProperty("user.dir")).toAbsolutePath()
        while (true) {
            if (current.resolve("settings.gradle.kts").exists()) return current
            current = current.parent
                ?: error("Cannot locate repository root from ${System.getProperty("user.dir")}")
        }
    }
}

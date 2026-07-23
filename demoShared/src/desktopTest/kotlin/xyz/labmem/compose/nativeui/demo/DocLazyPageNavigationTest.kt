package xyz.labmem.compose.nativeui.demo

import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DocLazyPageNavigationTest {
    @Test
    fun activeAnchorTracksTheLatestVisibleLazyItem() {
        val entries = listOf(
            navigationEntry(id = "first", itemIndex = 1),
            navigationEntry(id = "second", itemIndex = 4),
            navigationEntry(id = "api", itemIndex = 8, kind = DocPageAnchorKind.Api),
        )

        assertEquals("first", docLazyPageActiveAnchorId(entries, firstVisibleItemIndex = 0))
        assertEquals("first", docLazyPageActiveAnchorId(entries, firstVisibleItemIndex = 3))
        assertEquals("second", docLazyPageActiveAnchorId(entries, firstVisibleItemIndex = 4))
        assertEquals("api", docLazyPageActiveAnchorId(entries, firstVisibleItemIndex = 20))
        assertEquals(null, docLazyPageActiveAnchorId(emptyList(), firstVisibleItemIndex = 0))
    }

    @Test
    fun longLazyNavigationUsesDirectPositioning() {
        assertTrue(docLazyPageShouldAnimateNavigation(firstVisibleItemIndex = 4, targetItemIndex = 8))
        assertTrue(!docLazyPageShouldAnimateNavigation(firstVisibleItemIndex = 4, targetItemIndex = 9))
        assertTrue(!docLazyPageShouldAnimateNavigation(firstVisibleItemIndex = 88, targetItemIndex = 1))
    }

    @Test
    fun dataTableAndCustomizationEnableLazyRightNavigation() {
        val root = locateRepositoryRoot()
        val demoRoot = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo",
        )
        val dataTableSource = demoRoot.resolve("DataTableDocPage.kt").readText()
        val uploadSource = demoRoot.resolve("UploadDocPage.kt").readText()
        val customizationSource = demoRoot.resolve("CustomizationDocPage.kt").readText()
        val commonSource = demoRoot.resolve("DocPageCommon.kt").readText()

        assertTrue(dataTableSource.contains("rightNavigation = true"))
        assertTrue(dataTableSource.contains("kind = DocPageAnchorKind.Api"))
        assertTrue(dataTableSource.contains("dataTableCard(\"rowActivation\""))
        assertTrue(dataTableSource.contains("dataTableCard(\"pagination\""))
        assertTrue(uploadSource.contains("demo.pages.upload.requestState.cardTitle"))
        assertTrue(uploadSource.contains("RequestStateUploadDemo()"))
        assertTrue(uploadSource.contains("RequestStateUploadScenario(onReset = { generation += 1 })"))
        assertTrue(uploadSource.contains("requestStateUploadCode()"))
        assertTrue(uploadSource.contains("controller.submit(fileId = \"accepted\", retry = true)"))
        assertTrue(uploadSource.contains("handle.progress(NativeUploadTransferProgress(percent = 77))"))
        assertTrue(customizationSource.contains("rightNavigation = true"))
        assertTrue(customizationSource.contains("NativeCustomizationDemoRegistry.forEach"))
        assertTrue(customizationSource.contains("anchor = docLazyDemoAnchor("))
        assertTrue(customizationSource.contains("customizationLazyDemoCard("))
        assertTrue(customizationSource.contains("anchorId = specAnchor.id"))
        assertTrue(commonSource.contains("NativeAnchor("))
        assertTrue(commonSource.contains("showRail = false"))
        assertTrue(commonSource.contains("showBackground = false"))
        assertTrue(commonSource.contains("maxHeight = 720.dp"))
        assertTrue(commonSource.contains("activeHref = activeAnchorId"))
        assertTrue(!commonSource.contains("NativeMenuOption(key = entry.id"))
    }

    private fun navigationEntry(
        id: String,
        itemIndex: Int,
        kind: DocPageAnchorKind = DocPageAnchorKind.Demo,
    ) = DocLazyPageNavigationEntry(
        id = id,
        title = id,
        kind = kind,
        itemIndex = itemIndex,
    )

    private fun locateRepositoryRoot(): Path {
        var current = Path.of(System.getProperty("user.dir")).toAbsolutePath()
        while (true) {
            if (current.resolve("settings.gradle.kts").exists()) return current
            current = current.parent
                ?: error("Cannot locate repository root from ${System.getProperty("user.dir")}")
        }
    }
}

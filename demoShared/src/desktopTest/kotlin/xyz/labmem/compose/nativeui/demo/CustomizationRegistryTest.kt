package xyz.labmem.compose.nativeui.demo

import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CustomizationRegistryTest {
    @Test
    fun registryContainsOnlyCompleteUniqueComponents() {
        val specs = NativeCustomizationDemoRegistry
        assertEquals(specs.size, specs.map { it.componentKey }.distinct().size)
        assertEquals(specs.size, specs.map { it.cardKey }.distinct().size)
        assertEquals(
            setOf(
                "button",
                "card",
                "input",
                "select",
                "menu",
                "transfer",
                "data-table",
                "tree",
                "checkbox",
                "radio",
                "switch",
                "tabs",
                "tooltip",
                "popover",
                "popconfirm",
                "popselect",
                "dropdown",
                "auto-complete",
                "cascader",
                "color-picker",
                "date-picker",
                "time-picker",
                "tree-select",
                "mention",
            ),
            specs.mapTo(linkedSetOf()) { it.componentKey },
        )
        specs.forEach { spec ->
            assertTrue(spec.title.isNotBlank(), "${spec.componentKey} needs a title")
            assertTrue(spec.supportedParts.isNotEmpty(), "${spec.componentKey} needs at least one public part")
            assertEquals(spec.supportedParts.size, spec.supportedParts.distinct().size)
            assertTrue(spec.cardKey.isNotBlank(), "${spec.componentKey} needs one reachable card")
            assertTrue(spec.demoKeys.isNotEmpty(), "${spec.componentKey} card needs real sub demos")
            assertEquals(spec.demoKeys.size, spec.demoKeys.distinct().size)
            assertTrue(spec.supportsThemeTokens)
            assertTrue(spec.supportsPartStyle)
            assertTrue(spec.supportsPartInteractions)
            assertTrue(spec.supportsInspector)
        }

        val button = specs.single { it.componentKey == "button" }
        assertEquals(listOf("root", "label", "icon"), button.supportedParts)
        assertEquals(listOf("tokens", "style", "interactions", "primitive"), button.demoKeys)
        assertTrue(button.supportsPrimitive)
        assertFalse(button.supportsSlotScope)

        val card = specs.single { it.componentKey == "card" }
        assertEquals(listOf("root", "header", "content", "footer", "action"), card.supportedParts)
        assertEquals(listOf("tokens", "style", "interactions", "slot"), card.demoKeys)
        assertTrue(card.supportsSlotScope)
        assertFalse(card.supportsPrimitive)

        val input = specs.single { it.componentKey == "input" }
        assertEquals(listOf("root", "input", "prefix", "suffix", "clear", "passwordToggle", "count"), input.supportedParts)
        assertEquals(listOf("tokens", "style", "interactions"), input.demoKeys)
        assertFalse(input.supportsSlotScope)
        assertFalse(input.supportsPrimitive)

        val select = specs.single { it.componentKey == "select" }
        assertEquals(listOf("trigger", "value", "clear", "arrow", "menu", "option", "group", "header", "action"), select.supportedParts)
        assertEquals(listOf("tokens", "style", "interactions"), select.demoKeys)
        assertFalse(select.supportsSlotScope)
        assertFalse(select.supportsPrimitive)

        val menu = specs.single { it.componentKey == "menu" }
        assertEquals(listOf("root", "item", "icon", "label", "extra", "arrow", "group", "divider"), menu.supportedParts)
        assertEquals(listOf("tokens", "style", "interactions"), menu.demoKeys)
        assertFalse(menu.supportsSlotScope)
        assertFalse(menu.supportsPrimitive)

        val transfer = specs.single { it.componentKey == "transfer" }
        assertEquals(
            listOf(
                "root",
                "sourcePanel",
                "targetPanel",
                "header",
                "filter",
                "list",
                "item",
                "checkbox",
                "label",
                "close",
                "empty",
            ),
            transfer.supportedParts,
        )
        assertEquals(listOf("tokens", "style", "interactions"), transfer.demoKeys)
        assertFalse(transfer.supportsSlotScope)
        assertFalse(transfer.supportsPrimitive)

        val dataTable = specs.single { it.componentKey == "data-table" }
        assertEquals(
            listOf(
                "root",
                "table",
                "header",
                "headerCell",
                "body",
                "row",
                "cell",
                "selection",
                "expand",
                "expandedRow",
                "summary",
                "loading",
                "empty",
                "pagination",
            ),
            dataTable.supportedParts,
        )
        assertEquals(listOf("tokens", "style", "interactions"), dataTable.demoKeys)
        assertFalse(dataTable.supportsSlotScope)
        assertFalse(dataTable.supportsPrimitive)

        val tree = specs.single { it.componentKey == "tree" }
        assertEquals(
            listOf(
                "root",
                "node",
                "switcher",
                "checkbox",
                "prefix",
                "label",
                "suffix",
                "dropIndicator",
                "empty",
            ),
            tree.supportedParts,
        )
        assertEquals(listOf("tokens", "style", "interactions"), tree.demoKeys)
        assertFalse(tree.supportsSlotScope)
        assertFalse(tree.supportsPrimitive)

        val checkbox = specs.single { it.componentKey == "checkbox" }
        assertEquals(listOf("root", "box", "mark", "label"), checkbox.supportedParts)
        assertEquals(listOf("tokens", "style", "interactions"), checkbox.demoKeys)

        val radio = specs.single { it.componentKey == "radio" }
        assertEquals(listOf("root", "indicator", "mark", "label"), radio.supportedParts)
        assertEquals(listOf("tokens", "style", "interactions"), radio.demoKeys)

        val switch = specs.single { it.componentKey == "switch" }
        assertEquals(
            listOf("root", "rail", "thumb", "icon", "checkedContent", "uncheckedContent"),
            switch.supportedParts,
        )
        assertEquals(listOf("tokens", "style", "interactions"), switch.demoKeys)

        val tabs = specs.single { it.componentKey == "tabs" }
        assertEquals(
            listOf("root", "nav", "tab", "label", "close", "add", "indicator", "prefix", "suffix"),
            tabs.supportedParts,
        )
        assertEquals(listOf("tokens", "style", "interactions"), tabs.demoKeys)

        val r3Parts = linkedMapOf(
            "tooltip" to listOf("trigger", "panel", "arrow", "content"),
            "popover" to listOf("trigger", "panel", "arrow", "header", "content", "footer"),
            "popconfirm" to listOf("trigger", "panel", "icon", "content", "action", "positiveButton", "negativeButton"),
            "popselect" to listOf("trigger", "panel", "menu", "option", "group", "header", "action", "empty", "checkmark"),
            "dropdown" to listOf("trigger", "menu", "option", "group", "divider", "icon", "label", "arrow"),
            "auto-complete" to listOf("input", "menu", "option", "group", "empty"),
            "cascader" to listOf("trigger", "value", "tag", "clear", "arrow", "menu", "column", "option", "checkbox", "loading", "empty"),
            "color-picker" to listOf("trigger", "preview", "value", "panel", "saturation", "hue", "alpha", "mode", "input", "swatch", "action"),
            "date-picker" to listOf("trigger", "input", "clear", "icon", "panel", "header", "navigation", "calendar", "cell", "time", "action", "shortcut"),
            "time-picker" to listOf("trigger", "input", "clear", "icon", "panel", "column", "option", "action"),
            "tree-select" to listOf("trigger", "value", "tag", "clear", "arrow", "menu", "tree", "header", "action", "empty"),
            "mention" to listOf("input", "menu", "option", "loading", "empty"),
        )
        r3Parts.forEach { (componentKey, expectedParts) ->
            val spec = specs.single { it.componentKey == componentKey }
            assertEquals(expectedParts, spec.supportedParts)
            assertEquals(listOf("style", "interactions"), spec.demoKeys)
            assertFalse(spec.supportsSlotScope)
            assertFalse(spec.supportsPrimitive)
        }
    }

    @Test
    fun customizationRouteAndSingleCardsAreReachableFromTheSharedLazyPage() {
        val root = locateRepositoryRoot()
        val appSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/RebuiltApp.kt",
        ).readText()
        val pageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationDocPage.kt",
        ).readText()

        assertTrue(appSource.contains("private const val PAGE_CUSTOMIZATION = \"customization\""))
        assertTrue(appSource.contains("sidebarMenuItem(PAGE_CUSTOMIZATION"))
        assertTrue(appSource.contains("val demoRoutes = remember { buildDemoRoutes(sidebarMenuOptions) }"))
        assertTrue(appSource.contains("PAGE_CUSTOMIZATION -> CustomizationPageAdvanced()"))
        assertTrue(appSource.contains("PAGE_BUTTON -> ButtonPageAdvanced()"))
        assertTrue(appSource.contains("PAGE_CARD -> CardPageAdvanced()"))

        assertTrue(pageSource.contains("fun CustomizationPageAdvanced()"))
        assertTrue(pageSource.contains("DocLazyPage("))
        assertTrue(pageSource.contains("key = spec.cardKey"))
        assertTrue(pageSource.contains("listOf(spec.card())"))
        assertTrue(pageSource.contains("key = \"customization.inspector\""))
        assertTrue(pageSource.contains("listOf(inspectorCustomizationCard())"))
        assertFalse(pageSource.contains("spec.cards()"))
        assertEquals(1, Regex("private fun buttonCustomizationCard\\(\\): DocDemoCardSpec").findAll(pageSource).count())
        assertEquals(1, Regex("private fun cardCustomizationCard\\(\\): DocDemoCardSpec").findAll(pageSource).count())

        val p2PageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationP2DocCards.kt",
        ).readText()
        assertEquals(1, Regex("internal fun inputCustomizationCard\\(\\): DocDemoCardSpec").findAll(p2PageSource).count())
        assertEquals(1, Regex("internal fun selectCustomizationCard\\(\\): DocDemoCardSpec").findAll(p2PageSource).count())
        assertEquals(1, Regex("internal fun menuCustomizationCard\\(\\): DocDemoCardSpec").findAll(p2PageSource).count())

        val p3PageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationP3DocCards.kt",
        ).readText()
        assertEquals(1, Regex("internal fun transferCustomizationCard\\(\\): DocDemoCardSpec").findAll(p3PageSource).count())
        assertEquals(1, Regex("internal fun treeCustomizationCard\\(\\): DocDemoCardSpec").findAll(p3PageSource).count())
        assertEquals(1, Regex("internal fun dataTableCustomizationCard\\(\\): DocDemoCardSpec").findAll(p3PageSource).count())

        val p4PageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationP4DocCards.kt",
        ).readText()
        assertEquals(1, Regex("internal fun checkboxCustomizationCard\\(\\): DocDemoCardSpec").findAll(p4PageSource).count())
        assertEquals(1, Regex("internal fun radioCustomizationCard\\(\\): DocDemoCardSpec").findAll(p4PageSource).count())
        assertEquals(1, Regex("internal fun switchCustomizationCard\\(\\): DocDemoCardSpec").findAll(p4PageSource).count())
        assertEquals(1, Regex("internal fun tabsCustomizationCard\\(\\): DocDemoCardSpec").findAll(p4PageSource).count())

        val r3PageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationR3DocCards.kt",
        ).readText()
        listOf(
            "tooltip",
            "popover",
            "popconfirm",
            "popselect",
            "dropdown",
            "autoComplete",
            "cascader",
            "colorPicker",
            "datePicker",
            "timePicker",
            "treeSelect",
            "mention",
        ).forEach { functionPrefix ->
            assertEquals(
                1,
                Regex("internal fun ${functionPrefix}CustomizationCard\\(\\): DocDemoCardSpec")
                    .findAll(r3PageSource)
                    .count(),
            )
        }

        val inspectorSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationInspectorDocCard.kt",
        ).readText()
        assertTrue(inspectorSource.contains("internal fun inspectorCustomizationCard()"))
        assertTrue(inspectorSource.contains("NativeInspectionHost("))
        assertTrue(inspectorSource.contains("NativeInspectionOverlay("))
    }

    @Test
    fun inspectorInstrumentationCoversLegacyAndPopupSelectorComponents() {
        val root = locateRepositoryRoot()
        val components = linkedMapOf(
            "NativeButton.kt" to "NativeButton",
            "NativeCard.kt" to "NativeCard",
            "NativeTextField.kt" to "NativeInput",
            "NativeSelect.kt" to "NativeSelect",
            "NativeMenu.kt" to "NativeMenu",
            "NativeTransfer.kt" to "NativeTransfer",
            "NativeDataTable.kt" to "NativeDataTable",
            "NativeTree.kt" to "NativeTree",
            "NativeCheckbox.kt" to "NativeCheckbox",
            "NativeRadio.kt" to "NativeRadio",
            "NativeSwitch.kt" to "NativeSwitch",
            "NativeTabs.kt" to "NativeTabs",
        )
        val sourceRoot = root.resolve(
            "nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/components",
        )

        components.forEach { (fileName, componentName) ->
            val source = sourceRoot.resolve(fileName).readText()
            assertEquals(
                1,
                Regex("NativeComponentInspection\\(").findAll(source).count(),
                "$componentName must expose exactly one Inspector root",
            )
            assertTrue(
                source.contains("component = \"$componentName\""),
                "$componentName must publish its stable component name",
            )
        }

        val r3Components = linkedMapOf(
            "NativeTooltip.kt" to "NativeTooltip",
            "NativePopover.kt" to "NativePopover",
            "NativePopconfirm.kt" to "NativePopconfirm",
            "NativePopselect.kt" to "NativePopselect",
            "NativeDropdown.kt" to "NativeDropdown",
            "NativeAutoComplete.kt" to "NativeAutoComplete",
            "NativeCascader.kt" to "NativeCascader",
            "NativeColorPicker.kt" to "NativeColorPicker",
            "NativeDatePicker.kt" to "NativeDatePicker",
            "NativeTimePicker.kt" to "NativeTimePicker",
            "NativeTreeSelect.kt" to "NativeTreeSelect",
            "NativeMention.kt" to "NativeMention",
        )
        r3Components.forEach { (fileName, componentName) ->
            val source = sourceRoot.resolve(fileName).readText()
            assertTrue(source.contains("enum class ${componentName}Part"))
            assertTrue(source.contains("data class ${componentName}Style"))
            assertTrue(source.contains("data class ${componentName}Interactions"))
            assertTrue(source.contains("\"$componentName\""), "$componentName must publish its stable component name")
            assertTrue(source.contains("NativePartInteractionDispatcher"))
        }

        listOf("NativeColorPicker.kt", "NativeDatePicker.kt", "NativeTimePicker.kt", "NativeMention.kt")
            .forEach { fileName ->
                val source = sourceRoot.resolve(fileName).readText()
                assertTrue(source.contains("NativeInspectionRedacted"), "$fileName must redact editable values")
            }

        val treeSelectSource = sourceRoot.resolve("NativeTreeSelect.kt").readText()
        val nativeTreeCall = treeSelectSource.substringAfter("                            NativeTree(")
            .substringBefore("                                onUpdateExpandedKeys")
        assertFalse(nativeTreeCall.contains("style ="))
        assertFalse(nativeTreeCall.contains("interactions ="))

        val inputSource = sourceRoot.resolve("NativeTextField.kt").readText()
        assertTrue(inputSource.contains("\"value\" to NativeInspectionRedacted"))

        val popupSource = sourceRoot.resolve("NativePopupLayer.kt").readText()
        assertTrue(popupSource.contains("inspectionSink.allocateRootId("))
        assertTrue(popupSource.contains("NativeInspectionRoot(rootId = popupRootId)"))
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

package xyz.labmem.compose.nativeui.demo

import xyz.labmem.compose.nativeui.i18n.NativeI18nBundle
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
                "dynamic-input",
                "dynamic-tags",
                "form",
                "input-number",
                "input-otp",
                "rate",
                "slider",
                "upload",
                "alert",
                "dialog",
                "drawer",
                "message",
                "modal",
                "notification",
                "loading-bar",
                "spin",
                "avatar",
                "carousel",
                "collapse",
                "page-header",
                "tag",
                "float-button",
                "affix",
                "anchor",
                "back-top",
                "breadcrumb",
                "pagination",
                "steps",
                "calendar",
                "image",
                "list",
                "table",
                "descriptions",
                "timeline",
                "infinite-scroll",
                "heatmap",
                "scrollbar",
                "virtual-list",
                "split",
                "watermark",
                "divider",
                "ellipsis",
                "gradient-text",
                "icon",
                "typography",
                "countdown",
                "code",
                "empty",
                "log",
                "number-animation",
                "qr-code",
                "statistic",
                "thing",
                "time",
                "highlight",
                "badge",
                "marquee",
                "progress",
                "result",
                "skeleton",
                "flex",
                "layout",
                "grid",
                "space",
                "element",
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
            assertTrue("tokens" in spec.demoKeys, "${spec.componentKey} needs a real token demo")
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
            assertEquals(listOf("tokens", "style", "interactions"), spec.demoKeys)
            assertFalse(spec.supportsSlotScope)
            assertFalse(spec.supportsPrimitive)
        }

        val r4InputParts = linkedMapOf(
            "dynamic-input" to listOf("root", "createButton", "item", "content", "action", "remove", "add", "moveUp", "moveDown"),
            "dynamic-tags" to listOf("root", "tag", "input", "trigger"),
            "form" to listOf("root", "item", "label", "content", "feedback"),
            "input-number" to listOf("root", "input", "prefix", "suffix", "clear", "add", "minus"),
            "input-otp" to listOf("root", "cell"),
            "rate" to listOf("root", "item", "icon"),
            "slider" to listOf("root", "rail", "fill", "thumb", "mark", "markLabel", "tooltip"),
            "upload" to listOf("root", "trigger", "dragger", "fileList", "file", "name", "action", "progress"),
        )
        r4InputParts.forEach { (componentKey, expectedParts) ->
            val spec = specs.single { it.componentKey == componentKey }
            assertEquals(expectedParts, spec.supportedParts)
            assertEquals(listOf("tokens", "style", "interactions"), spec.demoKeys)
            assertFalse(spec.supportsSlotScope)
            assertFalse(spec.supportsPrimitive)
        }

        val r4FeedbackParts = linkedMapOf(
            "alert" to listOf("root", "icon", "header", "content", "close"),
            "dialog" to listOf("root", "mask", "panel", "icon", "header", "content", "action", "positiveButton", "negativeButton", "close"),
            "drawer" to listOf("root", "mask", "panel", "header", "content", "footer", "close", "resizer"),
            "message" to listOf("root", "icon", "header", "content", "timestamp", "close"),
            "modal" to listOf("root", "mask", "panel", "header", "content", "footer", "action", "close", "positiveButton", "negativeButton"),
            "notification" to listOf("root", "avatar", "header", "description", "content", "meta", "action", "close"),
            "loading-bar" to listOf("root", "bar"),
            "spin" to listOf("root", "content", "overlay", "indicator", "description"),
        )
        r4FeedbackParts.forEach { (componentKey, expectedParts) ->
            val spec = specs.single { it.componentKey == componentKey }
            assertEquals(expectedParts, spec.supportedParts)
            assertEquals(listOf("tokens", "style", "interactions"), spec.demoKeys)
            assertFalse(spec.supportsSlotScope)
            assertFalse(spec.supportsPrimitive)
        }

        val r5Parts = linkedMapOf(
            "avatar" to listOf("root", "image", "content"),
            "carousel" to listOf("root", "slides", "slide", "dots", "dot", "arrows", "previous", "next"),
            "collapse" to listOf("root", "item", "header", "arrow", "headerExtra", "content"),
            "page-header" to listOf("root", "header", "main", "back", "avatar", "title", "subtitle", "extra", "content", "footer"),
            "tag" to listOf("root", "leading", "content", "close"),
            "float-button" to listOf("root", "body", "icon", "description", "close", "menu"),
            "affix" to listOf("root"),
            "anchor" to listOf("root", "rail", "indicator", "background", "link"),
            "back-top" to listOf("root", "button", "content"),
            "breadcrumb" to listOf("root", "item", "link", "separator"),
            "pagination" to listOf("root", "prefix", "item", "sizePicker", "quickJumper", "suffix"),
            "steps" to listOf("root", "item", "indicator", "title", "description", "separator"),
            "calendar" to listOf("root", "header", "grid", "dateHeader", "cell"),
            "image" to listOf("root", "image", "placeholder", "error", "preview", "toolbar", "action"),
            "list" to listOf("root", "header", "item", "prefix", "main", "suffix", "footer"),
            "table" to listOf("root", "head", "body", "row", "headerCell", "dataCell"),
            "descriptions" to listOf("root", "header", "title", "table", "row", "label", "content"),
            "timeline" to listOf("root", "item", "axis", "line", "marker", "title", "content", "meta"),
            "infinite-scroll" to listOf("root", "content"),
            "heatmap" to listOf("root", "content", "table", "labels", "cell", "footer", "indicator"),
            "scrollbar" to listOf("root", "viewport", "content", "verticalTrack", "verticalThumb", "horizontalTrack", "horizontalThumb"),
            "virtual-list" to listOf("root", "viewport", "item"),
            "split" to listOf("root", "pane1", "pane2", "trigger"),
            "watermark" to listOf("root", "content", "overlay"),
        )
        r5Parts.forEach { (componentKey, expectedParts) ->
            val spec = specs.single { it.componentKey == componentKey }
            assertEquals(expectedParts, spec.supportedParts)
            assertEquals(listOf("tokens", "style", "interactions"), spec.demoKeys)
            assertFalse(spec.supportsSlotScope)
            assertFalse(spec.supportsPrimitive)
        }

        val r6Parts = linkedMapOf(
            "divider" to listOf("root", "leftLine", "title", "rightLine"),
            "ellipsis" to listOf("root"),
            "gradient-text" to listOf("root"),
            "icon" to listOf("root"),
            "typography" to listOf("root"),
            "countdown" to listOf("root"),
            "code" to listOf("root"),
            "empty" to listOf("root", "icon", "description", "extra"),
            "log" to listOf("root", "viewport", "content", "loader"),
            "number-animation" to listOf("root"),
            "qr-code" to listOf("root", "code", "icon"),
            "statistic" to listOf("root", "label", "value", "prefix", "content", "suffix"),
            "thing" to listOf(
                "root", "avatar", "main", "header", "title", "headerExtra",
                "description", "content", "footer", "action",
            ),
            "time" to listOf("root"),
            "highlight" to listOf("root"),
            "badge" to listOf("root", "content", "badge"),
            "marquee" to listOf("root"),
            "progress" to listOf("root", "rail", "fill", "indicator"),
            "result" to listOf("root", "icon", "header", "title", "description", "content", "footer"),
            "skeleton" to listOf("root", "item"),
            "flex" to listOf("root"),
            "layout" to listOf("root", "header", "footer", "content", "sider", "resizeHandle", "trigger"),
            "grid" to listOf("root"),
            "space" to listOf("root"),
            "element" to listOf("root"),
        )
        r6Parts.forEach { (componentKey, expectedParts) ->
            val spec = specs.single { it.componentKey == componentKey }
            assertEquals(expectedParts, spec.supportedParts)
            assertEquals(listOf("tokens", "style", "interactions", "inspector"), spec.demoKeys)
            assertFalse(spec.supportsSlotScope)
            assertFalse(spec.supportsPrimitive)
        }
    }

    @Test
    fun registryDrivenCustomizationMessagesExistInBothLanguagePacks() {
        val resourceRoot = locateRepositoryRoot().resolve(
            "demoShared/src/commonMain/composeResources/files/demo/i18n",
        )
        listOf("zh-CN", "en-US").forEach { localeTag ->
            val bundle = NativeI18nBundle.fromJson(
                localeTag = localeTag,
                json = resourceRoot.resolve("$localeTag.json").readText(),
            )
            val requiredKeys = buildList {
                NativeCustomizationDemoRegistry.forEach { spec ->
                    add("demo.customization.components.${spec.componentKey}.summary")
                    add("demo.customization.${spec.componentKey}.card.title")
                    add("demo.customization.${spec.componentKey}.card.description")
                }
                add("demo.customization.api.transfer.parts")
                add("demo.customization.api.transfer.scope")
                add("demo.customization.shared.tokens.title")
                add("demo.customization.shared.tokens.description")
            }

            requiredKeys.forEach { key ->
                assertTrue(
                    bundle.messages[key]?.isNotBlank() == true,
                    "$localeTag customization language pack is missing $key",
                )
            }
        }
    }

    @Test
    fun r3ThroughR6CardsRenderAndDocumentTheSharedScopedTokenProvider() {
        val root = locateRepositoryRoot()
        val wrapperFiles = listOf(
            "CustomizationR3DocCards.kt",
            "CustomizationR4FeedbackDocCards.kt",
            "CustomizationR4InputDocCards.kt",
            "CustomizationR5DisplayDocCards.kt",
            "CustomizationR5NavigationDocCards.kt",
            "CustomizationR6SimpleDocCards.kt",
            "CustomizationR6StructuredDocCards.kt",
        )
        val sourceRoot = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo",
        )
        wrapperFiles.forEach { fileName ->
            val source = sourceRoot.resolve(fileName).readText()
            assertTrue(source.contains("customizationScopedTokenCode(code)"), "$fileName code must show the Provider")
            assertTrue(source.contains("CustomizationScopedTokenDemo"), "$fileName content must run inside the Provider")
        }

        val sharedSource = sourceRoot.resolve("CustomizationSharedTokenDemo.kt").readText()
        assertTrue(sharedSource.contains("NativeConfigProvider("))
        assertTrue(sharedSource.contains("NativePaletteOverrides("))
        assertTrue(sharedSource.contains("primary = Color("))
        assertTrue(sharedSource.contains("borderHover = Color("))
        assertTrue(sharedSource.contains("cardAlt = if (parentPalette.isDark)"))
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
        assertTrue(pageSource.contains("customizationLazyDemoCard("))
        assertTrue(pageSource.contains("anchorId = specAnchor.id"))
        assertTrue(pageSource.contains("key = \"customization.inspector\""))
        assertTrue(pageSource.contains("card = ::inspectorCustomizationCard"))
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

        val r4InputPageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationR4InputDocCards.kt",
        ).readText()
        listOf(
            "dynamicInput",
            "dynamicTags",
            "form",
            "inputNumber",
            "inputOtp",
            "rate",
            "slider",
            "upload",
        ).forEach { functionPrefix ->
            assertEquals(
                1,
                Regex("internal fun ${functionPrefix}CustomizationCard\\(\\): DocDemoCardSpec")
                    .findAll(r4InputPageSource)
                    .count(),
            )
        }
        assertTrue(r4InputPageSource.contains("titleKey = \"demo.customization.\$componentKey.card.title\""))
        assertTrue(r4InputPageSource.contains("descriptionKey = \"demo.customization.\$componentKey.card.description\""))

        val r4FeedbackPageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationR4FeedbackDocCards.kt",
        ).readText()
        listOf(
            "alert",
            "dialog",
            "drawer",
            "message",
            "modal",
            "notification",
            "loadingBar",
            "spin",
        ).forEach { functionPrefix ->
            assertEquals(
                1,
                Regex("internal fun ${functionPrefix}CustomizationCard\\(\\): DocDemoCardSpec")
                    .findAll(r4FeedbackPageSource)
                    .count(),
            )
        }
        assertTrue(r4FeedbackPageSource.contains("titleKey = \"demo.customization.\$componentKey.card.title\""))
        assertTrue(r4FeedbackPageSource.contains("descriptionKey = \"demo.customization.\$componentKey.card.description\""))

        val r5NavigationPageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationR5NavigationDocCards.kt",
        ).readText()
        listOf(
            "avatar",
            "carousel",
            "collapse",
            "pageHeader",
            "tag",
            "floatButton",
            "affix",
            "anchor",
            "backTop",
            "breadcrumb",
            "pagination",
            "steps",
        ).forEach { functionPrefix ->
            assertEquals(
                1,
                Regex("internal fun ${functionPrefix}CustomizationCard\\(\\): DocDemoCardSpec")
                    .findAll(r5NavigationPageSource)
                    .count(),
            )
        }
        assertTrue(r5NavigationPageSource.contains("titleKey = \"demo.customization.\$componentKey.card.title\""))
        assertTrue(r5NavigationPageSource.contains("descriptionKey = \"demo.customization.\$componentKey.card.description\""))

        val r5DisplayPageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationR5DisplayDocCards.kt",
        ).readText()
        listOf(
            "calendar",
            "image",
            "list",
            "table",
            "descriptions",
            "timeline",
            "infiniteScroll",
            "heatmap",
            "scrollbar",
            "virtualList",
            "split",
            "watermark",
        ).forEach { functionPrefix ->
            assertEquals(
                1,
                Regex("internal fun ${functionPrefix}CustomizationCard\\(\\): DocDemoCardSpec")
                    .findAll(r5DisplayPageSource)
                    .count(),
            )
        }
        assertTrue(r5DisplayPageSource.contains("titleKey = \"demo.customization.\$componentKey.card.title\""))
        assertTrue(r5DisplayPageSource.contains("descriptionKey = \"demo.customization.\$componentKey.card.description\""))

        val r6SimplePageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationR6SimpleDocCards.kt",
        ).readText()
        listOf(
            "ellipsis",
            "gradientText",
            "icon",
            "typography",
            "countdown",
            "code",
            "numberAnimation",
            "time",
            "highlight",
            "marquee",
            "flex",
            "grid",
            "space",
            "element",
        ).forEach { functionPrefix ->
            assertEquals(
                1,
                Regex("internal fun ${functionPrefix}CustomizationCard\\(\\): DocDemoCardSpec")
                    .findAll(r6SimplePageSource)
                    .count(),
            )
        }
        assertTrue(r6SimplePageSource.contains("titleKey = \"demo.customization.\$componentKey.card.title\""))
        assertTrue(r6SimplePageSource.contains("descriptionKey = \"demo.customization.\$componentKey.card.description\""))

        val r6StructuredPageSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationR6StructuredDocCards.kt",
        ).readText()
        listOf(
            "divider",
            "empty",
            "log",
            "qrCode",
            "statistic",
            "thing",
            "badge",
            "progress",
            "result",
            "skeleton",
            "layout",
        ).forEach { functionPrefix ->
            assertEquals(
                1,
                Regex("internal fun ${functionPrefix}CustomizationCard\\(\\): DocDemoCardSpec")
                    .findAll(r6StructuredPageSource)
                    .count(),
            )
        }
        assertTrue(r6StructuredPageSource.contains("titleKey = \"demo.customization.\$componentKey.card.title\""))
        assertTrue(r6StructuredPageSource.contains("descriptionKey = \"demo.customization.\$componentKey.card.description\""))

        val inspectorSource = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo/CustomizationInspectorDocCard.kt",
        ).readText()
        assertTrue(inspectorSource.contains("internal fun inspectorCustomizationCard()"))
        assertTrue(inspectorSource.contains("NativeInspectionHost("))
        assertTrue(inspectorSource.contains("NativeInspectionOverlay("))
    }

    @Test
    fun inspectorInstrumentationCoversLegacyPopupAndR4InputComponents() {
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

        val r4ContractSource = sourceRoot.resolve("NativeR4InputCustomization.kt").readText()
        val r4Components = linkedMapOf(
            "NativeDynamicInput.kt" to "NativeDynamicInput",
            "NativeDynamicTags.kt" to "NativeDynamicTags",
            "NativeForm.kt" to "NativeForm",
            "NativeInputNumber.kt" to "NativeInputNumber",
            "NativeInputOtp.kt" to "NativeInputOtp",
            "NativeRate.kt" to "NativeRate",
            "NativeSlider.kt" to "NativeSlider",
            "NativeUpload.kt" to "NativeUpload",
        )
        r4Components.forEach { (fileName, componentName) ->
            val source = sourceRoot.resolve(fileName).readText()
            assertTrue(r4ContractSource.contains("enum class ${componentName}Part"))
            assertTrue(r4ContractSource.contains("data class ${componentName}Style"))
            assertTrue(r4ContractSource.contains("data class ${componentName}Interactions"))
            assertEquals(
                1,
                Regex("NativeComponentInspection\\(").findAll(source).count(),
                "$componentName must expose exactly one Inspector root",
            )
            assertTrue(source.contains("component = \"$componentName\""))
            assertTrue(source.contains("style: ${componentName}Style"))
            assertTrue(source.contains("interactions: ${componentName}Interactions"))
            if (componentName == "NativeInputNumber") {
                assertTrue(source.contains("nativeInputNumberPropagatingInteractions"))
                assertTrue(source.contains("NativeTextField("))
            } else {
                assertTrue(source.contains("NativePartInteractionDispatcher"))
            }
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

        val inputNumberSource = sourceRoot.resolve("NativeInputNumber.kt").readText()
        assertTrue(inputNumberSource.contains("\"value\" to NativeInspectionRedacted"))
        val inputOtpSource = sourceRoot.resolve("NativeInputOtp.kt").readText()
        assertFalse(inputOtpSource.contains("\"value\" to nativeInspection"))
        assertTrue(inputOtpSource.contains("\"masked\" to nativeInspectionBoolean(mask)"))
        val dynamicInputSource = sourceRoot.resolve("NativeDynamicInput.kt").readText()
        val dynamicTagsSource = sourceRoot.resolve("NativeDynamicTags.kt").readText()
        assertFalse(dynamicInputSource.contains("\"value\" to nativeInspection"))
        assertFalse(dynamicTagsSource.contains("\"value\" to nativeInspection"))

        val popupSource = sourceRoot.resolve("NativePopupLayer.kt").readText()
        assertTrue(popupSource.contains("inspectionSink.allocateRootId("))
        assertTrue(popupSource.contains("NativeInspectionRoot(rootId = popupRootId)"))
    }

    @Test
    fun feedbackHostsKeepInspectorIdentityRootsAndUnmountLifecycle() {
        val root = locateRepositoryRoot()
        val sourceRoot = root.resolve(
            "nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/components",
        )
        val contractSource = sourceRoot.resolve("NativeR4FeedbackCustomization.kt").readText()
        val feedbackComponents = linkedMapOf(
            "NativeAlert.kt" to "NativeAlert",
            "NativeDialog.kt" to "NativeDialog",
            "NativeDrawer.kt" to "NativeDrawer",
            "NativeMessage.kt" to "NativeMessage",
            "NativeModal.kt" to "NativeModal",
            "NativeNotification.kt" to "NativeNotification",
            "NativeLoadingBar.kt" to "NativeLoadingBar",
            "NativeLoading.kt" to "NativeSpin",
        )

        feedbackComponents.forEach { (fileName, componentName) ->
            val source = sourceRoot.resolve(fileName).readText()
            val publicSurface = contractSource + source
            assertTrue(publicSurface.contains("enum class ${componentName}Part"))
            assertTrue(publicSurface.contains("data class ${componentName}Style"))
            assertTrue(publicSurface.contains("data class ${componentName}Interactions"))
            assertTrue(source.contains("component = \"$componentName\""))
        }

        listOf(
            Triple("NativeDialog.kt", "dialog", "NativeDialog"),
            Triple("NativeDrawer.kt", "drawer", "NativeDrawer"),
            Triple("NativeModal.kt", "modal", "NativeModal"),
        ).forEach { (fileName, rootKind, componentName) ->
            val source = sourceRoot.resolve(fileName).readText()
            val popupCount = Regex("(?m)^\\s*Popup\\(").findAll(source).count()
            val inspectionRootCount = Regex(
                "NativeIndependentInspectionRoot\\(kind = \"$rootKind\"\\)",
            ).findAll(source).count()
            assertTrue(popupCount > 0, "$componentName must render through Popup")
            assertEquals(
                popupCount,
                inspectionRootCount,
                "$componentName must isolate every Popup in its own Inspector root",
            )
        }

        val messageSource = sourceRoot.resolve("NativeMessage.kt").readText()
        val messagePopupLoop = messageSource
            .substringAfter("NativeMessagePlacementRenderOrder.forEach { groupPlacement ->")
            .substringBefore("    } else {")
        assertTrue(messagePopupLoop.contains("Popup("))
        assertTrue(messagePopupLoop.contains("NativeIndependentInspectionRoot(kind = \"message\")"))
        assertTrue(messagePopupLoop.contains("groupPlacement = groupPlacement"))
        assertTrue(messageSource.contains("stableKey = inspectionKey"))
        assertTrue(messageSource.contains("inspectionKey = node.item.id"))

        val modalSource = sourceRoot.resolve("NativeModal.kt").readText()
        assertTrue(modalSource.contains("stableKey = customization.modalId"))
        assertTrue(modalSource.contains("LocalNativeCardInspectionEnabled provides false"))
        assertTrue(modalSource.contains("LocalNativeDialogInspectionEnabled provides false"))
        val cardSource = sourceRoot.resolve("NativeCard.kt").readText()
        val dialogSource = sourceRoot.resolve("NativeDialog.kt").readText()
        assertTrue(cardSource.contains("LocalNativeCardInspectionEnabled.current"))
        assertTrue(cardSource.contains("if (!inspectionEnabled)"))
        assertTrue(dialogSource.contains("LocalNativeDialogInspectionEnabled.current"))
        assertTrue(dialogSource.contains("if (!inspectionEnabled)"))

        val notificationSource = sourceRoot.resolve("NativeNotification.kt").readText()
        assertTrue(notificationSource.contains("stableKey = notificationId"))
        val sensitiveProperty = Regex(
            "\\\"(?:content|title|description|timestampText|text)\\\"\\s+to\\s+nativeInspection",
        )
        assertFalse(sensitiveProperty.containsMatchIn(messageSource), "Message text must stay out of Inspector properties")
        assertFalse(
            sensitiveProperty.containsMatchIn(notificationSource),
            "Notification text must stay out of Inspector properties",
        )

        val loadingBarSource = sourceRoot.resolve("NativeLoadingBar.kt").readText()
        val loadingAnimationIndex = loadingBarSource.indexOf("AnimatedVisibility(")
        val loadingInspectionIndex = loadingBarSource.indexOf("NativeComponentInspection(", loadingAnimationIndex)
        val loadingTrackIndex = loadingBarSource.indexOf("private fun NativeLoadingBarTrack")
        assertTrue(loadingAnimationIndex >= 0)
        assertTrue(loadingInspectionIndex > loadingAnimationIndex)
        assertTrue(loadingInspectionIndex < loadingTrackIndex, "LoadingBar inspection must unmount with visibility")

        assertTrue(messageSource.contains("node.copy(phase = NativeMessagePhase.Exiting)"))
        assertTrue(messageSource.contains("delay(exitCleanupMillis)"))
        assertTrue(messageSource.contains("onExited(node.item.id)"))
        assertTrue(messageSource.contains("AnimatedVisibility("))
        assertTrue(notificationSource.contains("node.copy(phase = NativeNotificationPhase.Exiting)"))
        assertTrue(notificationSource.contains("delay(exitCleanupMillis)"))
        assertTrue(notificationSource.contains("nodes = nodes.filterNot { it.item.id == node.item.id }"))
        assertTrue(notificationSource.contains("AnimatedVisibility("))
    }

    @Test
    fun r5ComponentsKeepVirtualizationPopupOwnershipAndSensitiveBoundaries() {
        val root = locateRepositoryRoot()
        val sourceRoot = root.resolve(
            "nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/components",
        )
        val navigationContract = sourceRoot.resolve("NativeR5NavigationCustomization.kt").readText()
        val displayContract = sourceRoot.resolve("NativeR5DisplayCustomization.kt").readText()
        val r5Components = linkedMapOf(
            "NativeAvatar.kt" to "NativeAvatar",
            "NativeCarousel.kt" to "NativeCarousel",
            "NativeCollapse.kt" to "NativeCollapse",
            "NativePageHeader.kt" to "NativePageHeader",
            "NativeTag.kt" to "NativeTag",
            "NativeFloatButton.kt" to "NativeFloatButton",
            "NativeAffix.kt" to "NativeAffix",
            "NativeAnchor.kt" to "NativeAnchor",
            "NativeBackTop.kt" to "NativeBackTop",
            "NativeBreadcrumb.kt" to "NativeBreadcrumb",
            "NativePagination.kt" to "NativePagination",
            "NativeSteps.kt" to "NativeSteps",
            "NativeCalendar.kt" to "NativeCalendar",
            "NativeImage.kt" to "NativeImage",
            "NativeList.kt" to "NativeList",
            "NativeTable.kt" to "NativeTable",
            "NativeDescriptions.kt" to "NativeDescriptions",
            "NativeTimeline.kt" to "NativeTimeline",
            "NativeInfiniteScroll.kt" to "NativeInfiniteScroll",
            "NativeHeatmap.kt" to "NativeHeatmap",
            "NativeScrollbar.kt" to "NativeScrollbar",
            "NativeVirtualList.kt" to "NativeVirtualList",
            "NativeSplit.kt" to "NativeSplit",
            "NativeWatermark.kt" to "NativeWatermark",
        )
        r5Components.forEach { (fileName, componentName) ->
            val source = sourceRoot.resolve(fileName).readText()
            val publicSurface = navigationContract + displayContract + source
            assertTrue(publicSurface.contains("enum class ${componentName}Part"), "$componentName needs a public anatomy")
            assertTrue(publicSurface.contains("data class ${componentName}Style"), "$componentName needs public style")
            assertTrue(publicSurface.contains("data class ${componentName}Interactions"), "$componentName needs interactions")
            assertTrue(source.contains("component = \"$componentName\""), "$componentName needs a stable Inspector name")
            assertTrue(source.contains("style: ${componentName}Style"), "$componentName must expose style")
            assertTrue(source.contains("interactions: ${componentName}Interactions"), "$componentName must expose interactions")
        }

        val imageSource = sourceRoot.resolve("NativeImage.kt").readText()
        val imagePreviewSource = sourceRoot.resolve("NativeImagePreviewBasic.kt").readText()
        val imageDesktopSource = root.resolve(
            "nativeui/src/desktopMain/kotlin/xyz/labmem/compose/nativeui/components/NativeImagePreview.desktop.kt",
        ).readText()
        assertTrue(displayContract.contains("NativeIndependentInspectionRoot(kind = \"image-preview\")"))
        assertTrue(imagePreviewSource.contains("NativeImagePopupInspection("))
        assertTrue(imageDesktopSource.contains("NativeImagePopupInspection("))

        val scrollbarSource = sourceRoot.resolve("NativeScrollbar.kt").readText()
        val verticalVisibilityIndex = scrollbarSource.indexOf(
            "visible = showTracks && state.verticalScrollState.maxValue > 0",
        )
        val verticalThumbIndex = scrollbarSource.indexOf("NativeVerticalScrollbarThumb(", verticalVisibilityIndex)
        val horizontalVisibilityIndex = scrollbarSource.indexOf(
            "visible = showTracks && xScrollable && state.horizontalScrollState.maxValue > 0",
        )
        val horizontalThumbIndex = scrollbarSource.indexOf("NativeHorizontalScrollbarThumb(", horizontalVisibilityIndex)
        assertTrue(verticalVisibilityIndex >= 0 && verticalThumbIndex > verticalVisibilityIndex)
        assertTrue(horizontalVisibilityIndex >= 0 && horizontalThumbIndex > horizontalVisibilityIndex)
        assertTrue(scrollbarSource.contains("val trackPart = NativeScrollbarPart.VerticalTrack"))
        assertTrue(scrollbarSource.contains("val thumbPart = NativeScrollbarPart.VerticalThumb"))
        assertTrue(scrollbarSource.contains("val trackPart = NativeScrollbarPart.HorizontalTrack"))
        assertTrue(scrollbarSource.contains("val thumbPart = NativeScrollbarPart.HorizontalThumb"))

        val virtualListSource = sourceRoot.resolve("NativeVirtualList.kt").readText()
        val itemComposition = virtualListSource.substringAfter("itemsIndexed(")
            .substringBefore("private fun nativeVirtualList")
        assertTrue(itemComposition.contains("NativeVirtualListPartScope(NativeVirtualListPart.Item, itemKey, index)"))
        assertTrue(itemComposition.contains("stableKey = itemKey ?: index"))
        assertFalse(virtualListSource.substringBefore("itemsIndexed(").contains("NativeVirtualListPart.Item"))

        val infiniteScrollSource = sourceRoot.resolve("NativeInfiniteScroll.kt").readText()
        assertEquals(
            1,
            Regex("LocalNativeScrollbarInspectionEnabled provides false").findAll(infiniteScrollSource).count(),
        )
        assertEquals(
            1,
            Regex("LocalNativeScrollbarInspectionEnabled provides false").findAll(virtualListSource).count(),
        )
        assertEquals(1, Regex("NativeComponentInspection\\(").findAll(infiniteScrollSource).count())
        assertEquals(1, Regex("NativeComponentInspection\\(").findAll(virtualListSource).count())

        val watermarkSource = sourceRoot.resolve("NativeWatermark.kt").readText()
        assertTrue(watermarkSource.contains("val layerId = remember { nextNativeWatermarkLayerId() }"))
        assertTrue(watermarkSource.contains("id = layerId"))
        assertTrue(watermarkSource.contains("stableKey = spec.id"))
        assertTrue(watermarkSource.contains("stableKey = stableKey"))
        val watermarkInspectionProperties = Regex(
            "\\\"(?:content|text|imageUrl|src)\\\"\\s+to\\s+nativeInspection",
        )
        assertFalse(
            watermarkInspectionProperties.containsMatchIn(watermarkSource),
            "Watermark text and image URL must stay out of Inspector properties",
        )
        assertTrue(watermarkSource.contains("\"image\" to nativeInspectionBoolean"))
        assertTrue(watermarkSource.contains("\"selectable\" to nativeInspectionBoolean"))
    }

    @Test
    fun r6ComponentsKeepRealAnatomyEmptyCustomizationAndSensitiveBoundaries() {
        val root = locateRepositoryRoot()
        val sourceRoot = root.resolve(
            "nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/components",
        )
        val simpleContract = sourceRoot.resolve("NativeR6SimpleCustomization.kt").readText()
        val structuredContract = sourceRoot.resolve("NativeR6StructuredCustomization.kt").readText()
        val components = linkedMapOf(
            "NativeDivider.kt" to "NativeDivider",
            "NativeEllipsis.kt" to "NativeEllipsis",
            "NativeGradientText.kt" to "NativeGradientText",
            "NativeIcon.kt" to "NativeIcon",
            "NativeTypography.kt" to "NativeTypography",
            "NativeCountdown.kt" to "NativeCountdown",
            "NativeCode.kt" to "NativeCode",
            "NativeEmpty.kt" to "NativeEmpty",
            "NativeLog.kt" to "NativeLog",
            "NativeNumberAnimation.kt" to "NativeNumberAnimation",
            "NativeQRCode.kt" to "NativeQRCode",
            "NativeStatistic.kt" to "NativeStatistic",
            "NativeThing.kt" to "NativeThing",
            "NativeTime.kt" to "NativeTime",
            "NativeHighlight.kt" to "NativeHighlight",
            "NativeBadge.kt" to "NativeBadge",
            "NativeMarquee.kt" to "NativeMarquee",
            "NativeProgress.kt" to "NativeProgress",
            "NativeResult.kt" to "NativeResult",
            "NativeSkeleton.kt" to "NativeSkeleton",
            "NativeFlex.kt" to "NativeFlex",
            "NativeLayout.kt" to "NativeLayout",
            "NativeGrid.kt" to "NativeGrid",
            "NativeSpace.kt" to "NativeSpace",
            "NativeElement.kt" to "NativeElement",
        )
        components.forEach { (fileName, componentName) ->
            val source = sourceRoot.resolve(fileName).readText()
            val publicSurface = simpleContract + structuredContract + source
            assertTrue(publicSurface.contains("enum class ${componentName}Part"), "$componentName needs public anatomy")
            assertTrue(publicSurface.contains("data class ${componentName}Style"), "$componentName needs public style")
            assertTrue(publicSurface.contains("data class ${componentName}Interactions"), "$componentName needs interactions")
            assertTrue(source.contains("component = \"$componentName\""), "$componentName needs a stable Inspector name")
            assertTrue(
                source.contains("style: ${componentName}Style") || source.contains("partStyle: ${componentName}Style"),
                "$componentName must expose style",
            )
            assertTrue(source.contains("interactions: ${componentName}Interactions"), "$componentName must expose interactions")
        }

        listOf(
            "NativeEllipsis",
            "NativeGradientText",
            "NativeIcon",
            "NativeTypography",
            "NativeCountdown",
            "NativeCode",
            "NativeNumberAnimation",
            "NativeTime",
            "NativeHighlight",
            "NativeMarquee",
            "NativeFlex",
            "NativeGrid",
            "NativeSpace",
            "NativeElement",
        ).forEach { componentName ->
            assertTrue(
                simpleContract.contains("enum class ${componentName}Part { Root }"),
                "$componentName must remain root-only",
            )
        }

        val runtimeSource = sourceRoot.resolve("NativeR6CustomizationRuntime.kt").readText()
        assertTrue(runtimeSource.contains("dispatcher.enabled = enabled"))
        assertTrue(runtimeSource.contains("if (enabled)"))
        assertTrue(runtimeSource.contains("} else Modifier"))

        val sensitiveProperty = Regex(
            "\\\"(?:value|text|code|content|title|description|label|prefix|suffix)\\\"\\s+to\\s+nativeInspection",
        )
        listOf(
            "NativeEllipsis.kt",
            "NativeCode.kt",
            "NativeTime.kt",
            "NativeHighlight.kt",
            "NativeLog.kt",
            "NativeQRCode.kt",
            "NativeStatistic.kt",
            "NativeThing.kt",
            "NativeResult.kt",
        ).forEach { fileName ->
            val source = sourceRoot.resolve(fileName).readText()
            assertFalse(
                sensitiveProperty.containsMatchIn(source),
                "$fileName must keep rendered or business content out of Inspector properties",
            )
        }

        val progressSource = sourceRoot.resolve("NativeProgress.kt").readText()
        val progressLineSource = progressSource.substringAfter("private fun NativeProgressLine(")
            .substringBefore("private fun NativeProgressLineOutsideIndicator(")
        assertTrue(progressLineSource.contains("nativeProgressPart(NativeProgressPart.Rail)"))
        assertTrue(progressLineSource.contains("nativeProgressPart(NativeProgressPart.Fill)"))
        val progressCircleSource = progressSource.substringAfter("private fun NativeProgressCircle(")
            .substringBefore("private fun NativeProgressCircleIndicator(")
        assertTrue(progressCircleSource.contains("nativeProgressPart(NativeProgressPart.Rail)"))
        assertFalse(progressCircleSource.contains("nativeProgressPart(NativeProgressPart.Fill)"))

        val skeletonSource = sourceRoot.resolve("NativeSkeleton.kt").readText()
        assertTrue(skeletonSource.contains("stableKey = index"))
        assertTrue(skeletonSource.contains("scope = NativeSkeletonPartScope(NativeSkeletonPart.Item, index)"))

        val layoutSource = sourceRoot.resolve("NativeLayout.kt").readText()
        assertTrue(layoutSource.contains("LocalNativeLayoutCustomization"))
        assertTrue(layoutSource.contains("NativeLayoutPart.ResizeHandle"))
        assertTrue(layoutSource.contains("NativeLayoutPart.Trigger"))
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

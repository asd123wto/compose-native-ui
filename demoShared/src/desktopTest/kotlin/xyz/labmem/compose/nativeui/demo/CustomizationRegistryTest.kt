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
            assertEquals(listOf("style", "interactions"), spec.demoKeys)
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

    private fun locateRepositoryRoot(): Path {
        var current = Path.of(System.getProperty("user.dir")).toAbsolutePath()
        while (true) {
            if (current.resolve("settings.gradle.kts").exists()) return current
            current = current.parent
                ?: error("Cannot locate repository root from ${System.getProperty("user.dir")}")
        }
    }
}

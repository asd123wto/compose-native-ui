package xyz.labmem.compose.nativeui.demo

import kotlinx.coroutines.runBlocking
import xyz.labmem.compose.nativeui.i18n.NativeI18nBundle
import xyz.labmem.compose.nativeui.i18n.NativeI18nRegistry
import xyz.labmem.compose.nativeui.theme.NativeLocale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DemoBundledI18nTest {
    @Test
    fun bundledLanguagePacksLoadFromComposeResources() = runBlocking {
        val result = DemoI18n.loadBundled()

        assertTrue(result.successful, result.errors.joinToString("\n"))
        assertEquals(4, result.loaded)

        val zhCN = NativeI18nRegistry.bundle("zh-CN")
        val enUS = NativeI18nRegistry.bundle("en-US")
        assertEquals("浅色", zhCN.message("demo.theme.light"))
        assertEquals("系统", zhCN.message("demo.theme.system"))
        assertEquals("中文", zhCN.message("demo.language.zhCN"))
        assertEquals("Dark", enUS.message("demo.theme.dark"))
        assertEquals("English", enUS.message("demo.language.enUS"))
        assertEquals("上一张轮播图", zhCN.message("carousel.previous"))
        assertEquals("Next carousel page", enUS.message("carousel.next"))
        assertTrue(zhCN.message("demo.carousel.api.props.touchable").contains("触控笔"))
        assertTrue(enUS.message("demo.carousel.api.usage.animationPerformance").contains("graphicsLayer"))
        assertTrue(enUS.message("demo.carousel.api.usage.pointerTypes").contains("Stylus"))
        assertTrue(zhCN.message("demo.carousel.api.usage.controllerTo").contains("clamp"))
        assertEquals("基础用法", zhCN.message("demo.autoComplete.demos.basic.title"))
        assertTrue(enUS.message("demo.autoComplete.api.rows.inputScope").contains("inputController"))
        assertTrue(zhCN.message("demo.autoComplete.api.rows.platform").contains("pressed"))
        assertEquals(
            "Start typing to see how this works.",
            enUS.message("demo.autoComplete.demos.basic.description"),
        )
        assertEquals(
            "Controlled value; null represents an empty value.",
            enUS.message("demo.autoComplete.api.rows.value"),
        )
        assertEquals(
            "触发方式；支持 Hover、Click、Focus、Manual。平台不支持鼠标悬浮时，Hover 自动按 Click 处理。",
            zhCN.message("demo.tooltip.api.trigger"),
        )
        assertTrue(enUS.message("demo.dropdown.api.trigger").contains("mouse hover"))
        assertTrue(enUS.message("demo.dropdown.api.controller").contains("latest disabled/show"))
        assertTrue(zhCN.message("demo.tooltip.api.defaultShow").contains("不会重放"))
        assertTrue(enUS.message("demo.tooltip.api.controller").contains("current Tooltip"))
        assertTrue(zhCN.message("demo.tooltip.api.onClickOutside").contains("仅回调"))
        assertTrue(enUS.message("demo.popover.api.props.trigger").contains("mouse hover"))
        assertTrue(enUS.message("demo.popselect.api.props.trigger").contains("mouse hover"))
        assertTrue(enUS.message("demo.popover.api.usage.shadowPlatform").contains("boxShadow2"))
        assertTrue(enUS.message("demo.drawer.api.theme.shadowPlatform").contains("0.dp"))
        assertTrue(enUS.message("demo.modal.api.usage.shadowPlatform").contains("56.dp"))
        assertTrue(enUS.message("demo.pages.split.api.interaction.pointerCursor").contains("ew-resize"))
        assertTrue(enUS.message("demo.drawer.api.theme.pointerCursor").contains("external mouse"))
        assertTrue(enUS.message("demo.modal.api.usage.dragCursor").contains("all-scroll"))
        assertTrue(zhCN.message("demo.popover.api.usage.shadowPlatform").contains("三层 Skia blur"))
        assertTrue(enUS.message("demo.popover.api.usage.controller").contains("stale owner disposal"))
        assertTrue(zhCN.message("demo.popconfirm.api.usage.controller").contains("旧 owner"))
        assertTrue(enUS.message("demo.popselect.api.usage.controller").contains("stale owner disposal"))
        assertTrue(zhCN.message("demo.drawer.api.theme.shadowPlatform").contains("主题 ambient/spot color"))
        assertTrue(zhCN.message("demo.modal.api.usage.shadowPlatform").contains("boxShadow3"))
        assertTrue(zhCN.message("demo.pages.split.api.interaction.inputModes").contains("keyboardStep"))
        assertTrue(enUS.message("demo.pages.color-picker.api.props.showPreview").contains("Android"))
        assertTrue(enUS.message("demo.pages.color-picker.api.platform.androidBridge").contains("NativeAndroidColorPickerBridge"))
        assertTrue(zhCN.message("demo.pages.color-picker.api.platform.nativeChooser").contains("alpha"))
        assertEquals("Controlled Null", enUS.message("demo.pages.color-picker.demos.controlledNull.title"))
        assertTrue(zhCN.message("demo.pages.color-picker.api.props.defaultValue").contains("不会重放"))
        assertTrue(enUS.message("demo.pages.color-picker.api.usage.controllerOwnership").contains("stale disposal"))
        assertTrue(zhCN.message("demo.pages.color-picker.api.usage.touch").contains("不安装 pointer cursor"))
        assertEquals("Controlled Null", enUS.message("demo.pages.switch.demos.controlledNull.title"))
        assertTrue(zhCN.message("demo.pages.switch.api.props.controlled").contains("value=null"))
        assertTrue(enUS.message("demo.pages.switch.api.usage.keyboard").contains("key-up"))
        assertTrue(zhCN.message("demo.pages.switch.api.usage.platform").contains("纯触屏 Web"))
        assertEquals("Controlled Empty", enUS.message("demo.pages.dynamic-input.demos.controlledEmpty.title"))
        assertTrue(zhCN.message("demo.pages.dynamic-input.api.usage.bounds").contains("max 小于 min"))
        assertTrue(enUS.message("demo.pages.dynamic-input.api.usage.sort").contains("no-op"))
        assertEquals("Controlled Empty", enUS.message("demo.pages.dynamic-tags.demos.controlledEmpty.title"))
        assertTrue(zhCN.message("demo.pages.dynamic-tags.api.usage.max").contains("负 max"))
        assertTrue(enUS.message("demo.pages.dynamic-tags.api.usage.controller").contains("latest"))
        assertTrue(enUS.message("demo.time.api.props.timeZone").contains("all three", ignoreCase = true))
        assertTrue(enUS.message("demo.timePicker.api.timeZone").contains("IANA"))
        assertEquals("Controlled Null", enUS.message("demo.timePicker.demos.controlledNull.title"))
        assertTrue(zhCN.message("demo.timePicker.api.props.controlled").contains("受控空值"))
        assertTrue(enUS.message("demo.timePicker.usage.formattedPriority").contains("does not fall back"))
        assertTrue(zhCN.message("demo.timePicker.usage.touch").contains("不安装"))
        assertTrue(enUS.message("demo.timePicker.usage.controllerOwnership").contains("stale disposal"))
        assertTrue(enUS.message("demo.timePicker.usage.performance").contains("24/60/60"))
        assertEquals("Controlled Null", enUS.message("demo.datePicker.demos.controlledNull.title"))
        assertTrue(zhCN.message("demo.datePicker.api.controlled").contains("受控空值"))
        assertTrue(enUS.message("demo.datePicker.api.formatAndTimeZone").contains("system timezone"))
        assertTrue(enUS.message("demo.datePicker.usage.formattedPriority").contains("does not fall back"))
        assertTrue(zhCN.message("demo.datePicker.usage.touch").contains("不安装"))
        assertTrue(enUS.message("demo.datePicker.usage.performance").contains("42 cells"))
        assertTrue(enUS.message("demo.pages.calendar.api.props.controlled").contains("value=null"))
        assertTrue(zhCN.message("demo.pages.calendar.api.props.timeZone").contains("IANA"))
        assertTrue(enUS.message("demo.pages.calendar.api.usage.trailingContent").contains("last parameter"))
        assertTrue(zhCN.message("demo.pages.calendar.api.usage.touchFeedback").contains("触屏 Web"))
        assertTrue(enUS.message("demo.pages.calendar.api.usage.height").contains("720px"))
        assertEquals("Checkbox Group", enUS.message("demo.checkbox.demos.group.title"))
        assertTrue(zhCN.message("demo.checkbox.api.group.controlled").contains("受控空组"))
        assertTrue(enUS.message("demo.checkbox.usage.groupCallbacks").contains("do not invoke"))
        assertTrue(zhCN.message("demo.checkbox.usage.indeterminate").contains("ToggleableState.Indeterminate"))
        assertTrue(enUS.message("demo.checkbox.usage.touch").contains("do not collect hover"))
        assertTrue(enUS.message("demo.checkbox.usage.performance").contains("LazyColumn"))
        assertTrue(zhCN.message("demo.timeline.api.usage.fontScale").contains("Android 大字体"))
        assertTrue(enUS.message("demo.timeline.api.usage.rtl").contains("next RTL item"))
        assertTrue(zhCN.message("demo.timeline.api.item.lineType").contains("下一个节点"))
        assertTrue(enUS.message("demo.timeline.api.item.key").contains("remember state"))
        assertTrue(enUS.message("demo.timeline.api.usage.horizontalScroll").contains("does not shrink"))
        assertTrue(enUS.message("demo.heatmap.api.props.zoneId").contains("all three"))
        assertTrue(zhCN.message("demo.heatmap.api.differences.loadingPerformance").contains("绘制阶段"))
        assertTrue(enUS.message("demo.heatmap.api.differences.zoneStability").contains("immutable value object"))
        assertTrue(zhCN.message("demo.heatmap.api.differences.touchTooltip").contains("触屏 Web"))
        assertTrue(enUS.message("demo.heatmap.api.differences.rangePerformance").contains("switch by year"))
        assertEquals("精度", zhCN.message("demo.inputNumber.demos.precision.title"))
        assertTrue(enUS.message("demo.inputNumber.demos.precision.description").contains("1.005"))
        assertTrue(enUS.message("demo.inputNumber.api.rows.precision").contains("HALF_UP"))
        assertTrue(enUS.message("demo.numberAnimation.api.props.precision").contains("HALF_UP"))
        assertTrue(enUS.message("demo.numberAnimation.api.props.locale").contains("Intl.NumberFormat"))
        assertEquals("Count Graphemes", enUS.message("demo.pages.input.demos.graphemes.title"))
        assertTrue(enUS.message("demo.pages.input.api.countGraphemes").contains("countNativeGraphemes"))
        assertTrue(enUS.message("demo.pages.ellipsis.demos.performant.description").contains("hover-capable Web"))
        assertTrue(zhCN.message("demo.pages.ellipsis.api.performant").contains("触屏平台"))
        assertTrue(enUS.message("demo.pages.dataTable.demos.ellipsis.description").contains("NativePerformantEllipsis"))
        assertTrue(zhCN.message("demo.pages.dataTable.api.usage.ellipsisTooltip").contains("首次 hover"))
        assertTrue(enUS.message("demo.pages.dataTable.demos.virtualX.description").contains("viewport"))
        assertTrue(zhCN.message("demo.pages.dataTable.api.props.virtualScrollX").contains("fixed"))
        assertTrue(enUS.message("demo.pages.dataTable.api.props.virtualScrollHeader").contains("leaf row"))
        assertTrue(zhCN.message("demo.pages.dataTable.api.usage.virtualXDifference").contains("首帧"))
        assertTrue(zhCN.message("demo.pages.dataTable.api.usage.rowInteraction").contains("Stylus"))
        assertTrue(enUS.message("demo.pages.dataTable.api.usage.contextMenu").contains("physical pixels"))
        assertTrue(zhCN.message("demo.pages.dataTable.demos.rowActivation.description").contains("consumedByChild"))
        assertTrue(enUS.message("demo.pages.dataTable.demos.pagination.description").contains("prefix"))
        val uploadRequestStateKeys = listOf(
            "cardTitle",
            "cardDescription",
            "start",
            "cancelAccepted",
            "cancelRejected",
            "cancelCommit",
            "retry",
            "oldCallback",
            "reset",
            "oldCallbackResult",
            "rejectedMessage",
            "commitMessage",
            "status.pending",
            "status.uploading",
            "status.committing",
            "status.error",
            "status.finished",
            "status.removed",
            "decision.accepted",
            "decision.rejected",
            "decision.committing",
        )
        uploadRequestStateKeys.forEach { suffix ->
            val key = "demo.pages.upload.requestState.$suffix"
            assertTrue(zhCN.message(key) != key, "zh-CN is missing $key")
            assertTrue(enUS.message(key) != key, "en-US is missing $key")
        }
        assertTrue(zhCN.message("demo.pages.upload.requestState.cardDescription").contains("旧回调"))
        assertTrue(enUS.message("demo.pages.upload.requestState.decision.committing").contains("cannot be canceled"))
        val paginationArgs = mapOf<String, Any?>("startIndex" to 1, "itemCount" to 101)
        assertEquals(
            "从第 1 项开始, 共 101 项",
            zhCN.message("demo.pages.pagination.samples.prefix", args = paginationArgs),
        )
        assertEquals(
            "Starts from item 1, total 101",
            enUS.message("demo.pages.pagination.samples.prefix", args = paginationArgs),
        )
        val paginationSuffixArgs = mapOf<String, Any?>("endIndex" to 10)
        assertEquals(
            "从第 10 项结束",
            zhCN.message("demo.pages.pagination.samples.suffix", args = paginationSuffixArgs),
        )
        assertEquals(
            "Ends at item 10",
            enUS.message("demo.pages.pagination.samples.suffix", args = paginationSuffixArgs),
        )
        assertTrue(zhCN.message("demo.pages.dataTable.api.usage.controllerSort").contains("no-op"))
        assertTrue(enUS.message("demo.pages.dataTable.api.usage.controllerOwnership").contains("one active"))
        assertTrue(zhCN.message("demo.pages.dataTable.api.usage.scrollUnits").contains("Lazy index/offset"))
        assertTrue(enUS.message("demo.pages.dataTable.api.usage.treeStateRows").contains("collapsed descendants"))
        assertTrue(zhCN.message("demo.pages.dataTable.api.usage.csvDownload").contains("三端"))
        assertTrue(enUS.message("demo.pages.dataTable.api.usage.csvOptions").contains("metadata"))
        assertTrue(zhCN.message("demo.pages.virtual-list.api.defaultScrollIndex").contains("一次性消费"))
        assertTrue(enUS.message("demo.pages.virtual-list.api.contentType").contains("heterogeneous"))
        assertTrue(zhCN.message("demo.pages.virtual-list.api.scrollbarTrigger").contains("触屏 Web"))
        assertTrue(enUS.message("demo.pages.virtual-list.api.scrollTo").contains("return false"))
        assertTrue(zhCN.message("demo.pages.tree.api.animated").contains("一个视口"))
        assertTrue(enUS.message("demo.pages.tree.api.virtualScroll").contains("bounded height"))
        assertTrue(zhCN.message("demo.pages.tree.api.keyboard").contains("部分或完全离开视口"))
        assertTrue(enUS.message("demo.pages.tree.api.controller").contains("physical pixel"))
        assertTrue(enUS.message("demo.pages.tree.api.controller").contains("pending node"))
        assertTrue(zhCN.message("demo.pages.scrollbar.api.trigger").contains("触屏平台"))
        assertTrue(enUS.message("demo.pages.scrollbar.demos.basic.description").contains("active scrolling"))
        assertTrue(zhCN.message("demo.log.api.props.log").contains("单个 Text 快路径"))
        assertTrue(enUS.message("demo.log.api.props.rows").contains("system font scale"))
        assertTrue(zhCN.message("demo.log.api.props.onScroll").contains("follow-tail"))
        assertTrue(enUS.message("demo.log.api.usage.scrollToPosition").contains("next frame"))
        assertTrue(zhCN.message("demo.log.api.usage.scrollbar").contains("触屏 Web"))
        assertTrue(zhCN.message("demo.infiniteScroll.api.events.onLoad").contains("独立 loading gate"))
        assertTrue(enUS.message("demo.infiniteScroll.api.trigger.onLoad").contains("do not cancel"))
        assertTrue(zhCN.message("demo.infiniteScroll.api.usage.wheel").contains("Android 纯触控"))
        assertTrue(enUS.message("demo.infiniteScroll.api.usage.initial").contains("do not auto-load"))
        assertTrue(zhCN.message("demo.infiniteScroll.api.usage.loadLifetime").contains("maxValue"))
        assertTrue(zhCN.message("demo.anchor.api.linkTarget.key").contains("identity"))
        assertTrue(enUS.message("demo.anchor.api.linkTarget.host").contains("additionalStates"))
        assertTrue(zhCN.message("demo.anchor.api.usage.commandOrdering").contains("最后一次"))
        assertTrue(enUS.message("demo.anchor.api.usage.physicalPixels").contains("physical pixels"))
        assertTrue(zhCN.message("demo.anchor.api.usage.performance").contains("layout/draw"))
        assertTrue(enUS.message("demo.anchor.api.usage.platforms").contains("Web"))
        assertTrue(zhCN.message("demo.form.api.methods.formValidate").contains("并发"))
        assertTrue(enUS.message("demo.form.api.rule.asyncValidator").contains("concurrently"))
        assertTrue(zhCN.message("demo.form.api.methods.formRestore").contains("旧校验"))
        assertTrue(enUS.message("demo.form.api.methods.itemValidate").contains("last-started"))
        assertTrue(zhCN.message("demo.form.api.diff.asyncOrdering").contains("下一 UI 帧"))
        assertTrue(enUS.message("demo.form.api.diff.controllerOwnership").contains("one active"))

        val autoCompleteDemoIds = listOf(
            "basic",
            "size",
            "group",
            "customInput",
            "afterSelect",
            "showMenu",
            "customRendering",
            "status",
            "append",
        )
        val autoCompleteApiRowIds = listOf(
            "value",
            "onValueChange",
            "options",
            "append",
            "blurAfterSelect",
            "clearAfterSelect",
            "bordered",
            "clearable",
            "disabled",
            "loading",
            "placeholder",
            "placement",
            "getShow",
            "showEmpty",
            "size",
            "status",
            "zIndex",
            "menuMaxHeight",
            "renderLabel",
            "renderOption",
            "adornments",
            "input",
            "controller",
            "optionModel",
            "groupModel",
            "inputScope",
            "selectionSemantics",
            "uniqueValues",
            "keyboard",
            "controllerOwnership",
            "platform",
            "performance",
            "domProps",
            "onSelect",
            "focusBlur",
            "controllerFocusBlur",
        )
        val requiredAutoCompleteKeys = buildList {
            autoCompleteDemoIds.forEach { id ->
                add("demo.autoComplete.demos.$id.title")
                add("demo.autoComplete.demos.$id.description")
            }
            add("demo.autoComplete.api.title")
            autoCompleteApiRowIds.forEach { id -> add("demo.autoComplete.api.rows.$id") }
        }
        requiredAutoCompleteKeys.forEach { key ->
            assertTrue(zhCN.message(key) != key, "zh-CN is missing $key")
            assertTrue(enUS.message(key) != key, "en-US is missing $key")
        }

        val mentionDemoIds = listOf(
            "basic",
            "controlled",
            "textarea",
            "async",
            "autosize",
            "form",
            "renderLabel",
            "customPrefix",
            "manual",
            "status",
        )
        val mentionApiRowIds = listOf(
            "stateOwnership",
            "prefix",
            "menuMaxHeight",
            "menuScrollConfig",
            "controllerOwnership",
            "caretAnchor",
            "fontScale",
            "keyboard",
            "performance",
            "platform",
            "onUpdateShow",
        )
        mentionDemoIds.forEach { id ->
            listOf("title", "description").forEach { field ->
                val key = "demo.mention.demos.$id.$field"
                assertTrue(zhCN.message(key) != key, "zh-CN is missing $key")
                assertTrue(enUS.message(key) != key, "en-US is missing $key")
            }
        }
        mentionApiRowIds.forEach { id ->
            val key = "demo.mention.api.rows.$id"
            assertTrue(zhCN.message(key) != key, "zh-CN is missing $key")
            assertTrue(enUS.message(key) != key, "en-US is missing $key")
        }
        assertTrue(enUS.message("demo.mention.api.rows.caretAnchor").contains("visible caret"))
        assertTrue(zhCN.message("demo.mention.api.rows.fontScale").contains("Android 大字体"))
        assertTrue(enUS.message("demo.mention.api.rows.controllerOwnership").contains("one active"))

        val radioDemoIds = listOf(
            "basic",
            "group",
            "buttonGroup",
            "size",
            "focusController",
            "rtl",
            "controlled",
            "customContent",
        )
        val radioApiKeys = listOf(
            "demo.radio.api.radio.checked",
            "demo.radio.api.radio.defaultChecked",
            "demo.radio.api.radio.disabled",
            "demo.radio.api.radio.name",
            "demo.radio.api.radio.controller",
            "demo.radio.api.button.checked",
            "demo.radio.api.button.disabled",
            "demo.radio.api.group.value",
            "demo.radio.api.group.defaultValue",
            "demo.radio.api.group.controlled",
            "demo.radio.api.group.onUpdateValue",
            "demo.radio.api.usage.controller",
            "demo.radio.api.usage.keyboard",
            "demo.radio.api.usage.semantics",
            "demo.radio.api.usage.rtl",
            "demo.radio.api.usage.platform",
            "demo.radio.api.usage.name",
            "demo.radio.api.usage.performance",
        )
        radioDemoIds.forEach { id ->
            listOf("title", "description").forEach { field ->
                val key = "demo.radio.demos.$id.$field"
                assertTrue(zhCN.message(key) != key, "zh-CN is missing $key")
                assertTrue(enUS.message(key) != key, "en-US is missing $key")
            }
        }
        radioApiKeys.forEach { key ->
            assertTrue(zhCN.message(key) != key, "zh-CN is missing $key")
            assertTrue(enUS.message(key) != key, "en-US is missing $key")
        }
        assertTrue(enUS.message("demo.radio.api.group.controlled").contains("value=null"))
        assertTrue(zhCN.message("demo.radio.api.usage.keyboard").contains("首尾循环"))
        assertTrue(enUS.message("demo.radio.api.usage.name").contains("Canvas"))
        assertTrue(zhCN.message("demo.radio.api.usage.platform").contains("纯触屏"))

        val sliderDemoIds = listOf(
            "basic",
            "range",
            "marks",
            "restrict",
            "disabled",
            "disableTooltip",
            "format",
            "reverse",
            "rtl",
            "vertical",
            "showTooltip",
            "multiple",
            "customThumb",
            "customMarks",
            "keyboard",
            "controlled",
        )
        val sliderApiKeys = listOf(
            "demo.pages.slider.api.props.value",
            "demo.pages.slider.api.props.defaultValue",
            "demo.pages.slider.api.props.controlled",
            "demo.pages.slider.api.props.minMax",
            "demo.pages.slider.api.props.step",
            "demo.pages.slider.api.events.onValueChange",
            "demo.pages.slider.api.events.onDragStart",
            "demo.pages.slider.api.events.onDragEnd",
            "demo.pages.slider.api.types.multiValue",
            "demo.pages.slider.api.usage.stateOwnership",
            "demo.pages.slider.api.usage.normalization",
            "demo.pages.slider.api.usage.dragCallbacks",
            "demo.pages.slider.api.usage.keyboard",
            "demo.pages.slider.api.usage.semantics",
            "demo.pages.slider.api.usage.rtl",
            "demo.pages.slider.api.usage.touch",
            "demo.pages.slider.api.usage.platform",
            "demo.pages.slider.api.usage.performance",
        )
        sliderDemoIds.forEach { id ->
            listOf("title", "description").forEach { field ->
                val key = "demo.pages.slider.demos.$id.$field"
                assertTrue(zhCN.message(key) != key, "zh-CN is missing $key")
                assertTrue(enUS.message(key) != key, "en-US is missing $key")
            }
        }
        sliderApiKeys.forEach { key ->
            assertTrue(zhCN.message(key) != key, "zh-CN is missing $key")
            assertTrue(enUS.message(key) != key, "en-US is missing $key")
        }
        assertTrue(enUS.message("demo.pages.slider.api.props.controlled").contains("value=null"))
        assertTrue(zhCN.message("demo.pages.slider.api.usage.rtl").contains("物理右侧"))
        assertTrue(enUS.message("demo.pages.slider.api.usage.touch").contains("Axis-locked"))
        assertTrue(zhCN.message("demo.pages.slider.api.usage.performance").contains("轨道子树"))

        val rateDemoIds = listOf(
            "basic",
            "size",
            "color",
            "icon",
            "allowHalf",
            "readonly",
            "clearable",
            "controlled",
            "rtl",
            "keyboard",
        )
        val rateApiKeys = buildList {
            listOf(
                "allowHalf",
                "count",
                "value",
                "controlled",
                "defaultValue",
                "readonly",
                "size",
                "clearable",
                "color",
                "icon",
                "modifier",
            ).forEach { add("demo.pages.rate.api.props.$it") }
            listOf("onClear", "onUpdateValue").forEach { add("demo.pages.rate.api.events.$it") }
            listOf("size", "customSize", "iconSlot").forEach { add("demo.pages.rate.api.types.$it") }
            listOf(
                "stateOwnership",
                "normalization",
                "clearable",
                "pointer",
                "keyboard",
                "semantics",
                "rtl",
                "form",
                "platform",
                "performance",
            ).forEach { add("demo.pages.rate.api.usage.$it") }
        }
        rateDemoIds.forEach { id ->
            listOf("title", "description").forEach { field ->
                val key = "demo.pages.rate.demos.$id.$field"
                assertTrue(zhCN.message(key) != key, "zh-CN is missing $key")
                assertTrue(enUS.message(key) != key, "en-US is missing $key")
            }
        }
        rateApiKeys.forEach { key ->
            assertTrue(zhCN.message(key) != key, "zh-CN is missing $key")
            assertTrue(enUS.message(key) != key, "en-US is missing $key")
        }
        assertTrue(enUS.message("demo.pages.rate.api.props.controlled").contains("value=null"))
        assertTrue(zhCN.message("demo.pages.rate.api.usage.clearable").contains("受控父级"))
        assertTrue(enUS.message("demo.pages.rate.api.usage.rtl").contains("physical right half"))
        assertTrue(zhCN.message("demo.pages.rate.api.usage.performance").contains("完整激活只组合一份图标"))
    }

    @Test
    fun demoMessageUsesReadableFallbackWhenAKeyIsUnavailable() {
        val locale = NativeLocale(
            NativeI18nBundle(
                localeTag = "zh-CN",
                messages = emptyMap(),
                namespace = "demo-test",
            ),
        )

        assertEquals("浅色", locale.demoMessage("demo.theme.light", fallback = "浅色"))
        assertEquals("深色", locale.demoMessage("demo.theme.dark", fallback = "深色"))
        assertEquals("系统", locale.demoMessage("demo.theme.system", fallback = "系统"))
        assertEquals("中文", locale.demoMessage("demo.language.zhCN", fallback = "中文"))
        assertEquals("English", locale.demoMessage("demo.language.enUS", fallback = "English"))
    }
}

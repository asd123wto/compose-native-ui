package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeCascader
import xyz.labmem.nativeui.components.NativeCascaderCheckStrategy
import xyz.labmem.nativeui.components.NativeCascaderController
import xyz.labmem.nativeui.components.NativeCascaderExpandTrigger
import xyz.labmem.nativeui.components.NativeCascaderOption
import xyz.labmem.nativeui.components.NativeRadioButton
import xyz.labmem.nativeui.components.NativeRadioGroup
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.NativeSwitchSize
import xyz.labmem.nativeui.components.nativeCascaderOptionsFromMaps
import xyz.labmem.nativeui.components.rememberNativeCascaderController
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun CascaderPageAdvanced() {
    DocPageHeader(
        title = "级联选择 Cascader",
        subtitle = "用来在多层级数据中进行选择，文档页按 Naive UI cascader 的 zhCN demo 顺序组织。",
    )
    DocIntroSection(
        summary = "用来选一些树型信息。",
        notes = listOf(
            "单选使用 value / onValueChange，多选使用 values / onValuesChange + multiple。",
            "当前已对齐 showPath、expandTrigger、filterable、onLoad、controller、renderLabel / renderPrefix / renderSuffix 等主线能力。",
            "文档页示例、卡片说明和自定义字段数据都按 Naive UI cascader demo 对齐，Compose 端暂不支持的 DOM 专属参数不单独照搬。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI cascader zhCN demo") {
        DocCardGrid {
            listOf(
                cascaderCard(
                    title = "基础用法",
                    description = "单选。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Any?>(null) }
                        var checkStrategyIsChild by remember { mutableStateOf(true) }
                        var showPath by remember { mutableStateOf(true) }
                        var hoverTrigger by remember { mutableStateOf(false) }
                        var filterable by remember { mutableStateOf(false) }

                        NativeCascader(
                            options = demoOptions(),
                            value = value,
                            onValueChange = { value = it },
                            placeholder = "没啥用的值",
                            expandTrigger = if (hoverTrigger) NativeCascaderExpandTrigger.Hover else NativeCascaderExpandTrigger.Click,
                            checkStrategy = if (checkStrategyIsChild) NativeCascaderCheckStrategy.Child else NativeCascaderCheckStrategy.All,
                            showPath = showPath,
                            filterable = filterable,
                        )
                        """.trimIndent()
                    },
                ) { SingleCascaderDemo() },
                cascaderCard(
                    title = "多项",
                    description = "多项。",
                    code = {
                        """
                        var values by remember { mutableStateOf(listOf<Any>()) }
                        var cascade by remember { mutableStateOf(true) }

                        NativeCascader(
                            options = demoOptions(),
                            values = values,
                            onValuesChange = { values = it },
                            multiple = true,
                            clearable = true,
                            placeholder = "没啥用的值",
                            cascade = cascade,
                            clearFilterAfterSelect = true,
                            maxTagCountResponsive = true,
                        )
                        """.trimIndent()
                    },
                ) { MultipleCascaderDemo() },
                cascaderCard(
                    title = "尺寸",
                    description = "级联选择有 `small`、`medium` 和 `large` 尺寸。",
                    code = {
                        """
                        NativeCascader(
                            options = demoOptions(depth = 2),
                            value = value,
                            onValueChange = { value = it },
                            placeholder = "没啥用的值",
                            checkStrategy = NativeCascaderCheckStrategy.Child,
                            size = NativeSize.Small,
                        )
                        """.trimIndent()
                    },
                ) { CascaderSizeDemo() },
                cascaderCard(
                    title = "单项（异步）",
                    description = "单项（异步）。",
                    code = {
                        """
                        NativeCascader(
                            options = options,
                            value = value,
                            onValueChange = { value = it },
                            placeholder = "没啥用的值",
                            onLoad = { _, option ->
                                delay(1000)
                                options = patchChildren(options, option.value, lazyChildrenOf(option))
                            },
                        )
                        """.trimIndent()
                    },
                ) { SingleLazyDemo() },
                cascaderCard(
                    title = "多项（异步）",
                    description = "多项（异步）。",
                    code = {
                        """
                        NativeCascader(
                            options = options,
                            values = values,
                            onValuesChange = { values = it },
                            multiple = true,
                            placeholder = "没啥用的值",
                            cascade = cascade,
                            checkStrategy = strategy,
                            showPath = showPath,
                            allowCheckingNotLoaded = allowCheckingNotLoaded,
                            onLoad = { _, option ->
                                delay(1000)
                                options = patchChildren(options, option.value, lazyChildrenOf(option))
                            },
                        )
                        """.trimIndent()
                    },
                ) { MultipleLazyDemo() },
                cascaderCard(
                    title = "插槽",
                    description = "有人要在级联菜单里用这些插槽吗？",
                    code = {
                        """
                        NativeCascader(
                            options = demoOptions(depth = 2),
                            value = value,
                            onValueChange = { value = it },
                            placeholder = "没啥用的值",
                            action = {
                                Text("站在能分割世界的桥")
                            },
                            arrow = {
                                DemoXIcon(
                                    key = "ionicons5:Flash",
                                    size = 14.dp,
                                    tint = NativeThemeDefaults.palette.info,
                                )
                            },
                        )
                        """.trimIndent()
                    },
                ) { ActionDemo() },
                cascaderCard(
                    title = "大量数据",
                    description = "下面这个例子有 5000 * 2 * 2 = 20000 条数据。",
                    code = {
                        """
                        NativeCascader(
                            options = virtualOptions(),
                            value = value,
                            onValueChange = { value = it },
                            placeholder = "没啥用的值",
                            cascade = cascade,
                            showPath = showPath,
                            filterable = filterable,
                            virtualScroll = true,
                        )
                        """.trimIndent()
                    },
                ) { VirtualDemo() },
                cascaderCard(
                    title = "指定勾选策略",
                    description = "设置勾选策略来指定显示的勾选节点，all 表示显示全部选中节点，parent 表示只显示父节点，child 表示只显示子节点。",
                    code = {
                        """
                        var strategy by remember { mutableStateOf(NativeCascaderCheckStrategy.All) }

                        NativeCascader(
                            options = strategyOptions(),
                            multiple = true,
                            cascade = true,
                            checkStrategy = strategy,
                            values = listOf("1-1-1-1", "1-1-2-1", "1-1-2-2", "1-1-2-3"),
                            onValuesChange = {},
                        )
                        """.trimIndent()
                    },
                ) { CheckStrategyDemo() },
                cascaderCard(
                    title = "自定义字段",
                    description = "后端会传来各种各样的数据。",
                    code = {
                        """
                        NativeCascader(
                            options = nativeCascaderOptionsFromMaps(
                                rawOptions,
                                labelField = "whateverLabel",
                                valueField = "whateverValue",
                                childrenField = "whateverChildren",
                            ),
                            value = value,
                            onValueChange = { value = it },
                        )
                        """.trimIndent()
                    },
                ) { CustomFieldDemo() },
                cascaderCard(
                    title = "自定义渲染",
                    description = "使用 `render-label` 可以批量控制 cascader 菜单的选项渲染。",
                    code = {
                        """
                        NativeCascader(
                            options = demoOptions(),
                            value = value,
                            onValueChange = { value = it },
                            placeholder = "没啥用的值",
                            filterable = true,
                            renderLabel = { option, _ ->
                                Text("prefix ${'$'}{option.label}")
                            },
                        )
                        """.trimIndent()
                    },
                ) { CustomRenderDemo() },
                cascaderCard(
                    title = "手动 focus & blur",
                    description = "通过组件实例手动触发 focus 和 blur。",
                    code = {
                        """
                        val controller = rememberNativeCascaderController()
                        val scope = rememberCoroutineScope()

                        NativeButton(text = "聚焦，一秒后失效") {
                            scope.launch {
                                delay(16)
                                controller.focus()
                                delay(1000)
                                controller.blur()
                            }
                        }

                        NativeCascader(
                            controller = controller,
                            modifier = Modifier.width(200.dp),
                        )
                        """.trimIndent()
                    },
                ) { FocusDemo() },
                cascaderCard(
                    title = "验证状态",
                    description = "输入的验证状态可以脱离表单使用。",
                    code = {
                        """
                        NativeCascader(status = NativeStatus.Warning, placeholder = "")
                        NativeCascader(status = NativeStatus.Error, placeholder = "")
                        """.trimIndent()
                    },
                ) { StatusDemo() },
                cascaderCard(
                    title = "Default value debug",
                    description = "用于检查默认值、回显路径和多选回显是否正确。",
                    code = {
                        """
                        var singleValue by remember { mutableStateOf<Any?>("v-1-1-11") }
                        var multipleValue by remember { mutableStateOf(listOf<Any>("v-2-1-11", "v-3-1-11")) }

                        NativeCascader(
                            options = demoOptions(),
                            value = singleValue,
                            onValueChange = { singleValue = it },
                            placeholder = "没啥用的值",
                        )

                        NativeCascader(
                            options = demoOptions(),
                            values = multipleValue,
                            onValuesChange = { multipleValue = it },
                            multiple = true,
                            placeholder = "没啥用的值",
                        )
                        """.trimIndent()
                    },
                ) { DefaultValueDemo() },
            )
        }
    }

    DocApiSection(
        title = "NativeCascader API",
        rows = listOf(
            DocApiRow("options", "List<NativeCascaderOption>", "-", "级联数据源"),
            DocApiRow("value", "Any?", "null", "单选受控值"),
            DocApiRow("values", "List<Any>", "emptyList()", "多选受控值"),
            DocApiRow("multiple", "Boolean", "false", "是否开启多选"),
            DocApiRow("cascade", "Boolean", "true", "多选时是否联动父子节点"),
            DocApiRow("checkStrategy", "NativeCascaderCheckStrategy", "All", "勾选回显策略"),
            DocApiRow("showPath", "Boolean", "true", "是否在输入框中显示完整路径"),
            DocApiRow("expandTrigger", "NativeCascaderExpandTrigger", "Click", "子菜单展开方式"),
            DocApiRow("filterable", "Boolean", "false", "是否支持筛选"),
            DocApiRow("allowCheckingNotLoaded", "Boolean", "false", "是否允许勾选未完成加载的节点"),
            DocApiRow("maxTagCountResponsive", "Boolean", "false", "多选时是否按可用宽度折叠标签"),
            DocApiRow("clearFilterAfterSelect", "Boolean", "true", "选中后是否清空筛选词"),
            DocApiRow("onLoad", "suspend (path, option) -> Unit", "null", "懒加载回调"),
            DocApiRow("renderLabel / renderPrefix / renderSuffix", "Composable slot", "null", "选项自定义渲染"),
            DocApiRow("action / arrow / empty / notFound", "Composable slot", "null", "插槽"),
            DocApiRow("controller", "NativeCascaderController?", "null", "focus / blur / open / close / clear"),
        ),
        eventRows = listOf(
            DocApiRow("onValueChange / onValuesChange", "callback", "-", "值变化回调"),
            DocApiRow("onFocus / onBlur", "() -> Unit", "null", "焦点回调"),
            DocApiRow("onShowChange", "(Boolean) -> Unit", "null", "菜单展开状态变化"),
        ),
    )

    DocSummarySection(
        summary = "Cascader 这一页继续按 Naive UI 的 demo 和源码收口，优先保证打开、展开、勾选、异步加载、搜索和回显行为一致。",
        highlights = listOf(
            "文档页卡片顺序、说明文案和示例代码都按 Naive UI cascader zhCN demo 对齐。",
            "自定义字段示例改回 Naive UI demo 的原始 Beatles 数据，字段名和默认值保持一致。",
            "当前还在继续打磨展开细节与交互反馈，但文档结构已经不再缺项。",
        ),
    )
}

private fun cascaderCard(
    title: String,
    description: String,
    code: () -> String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

@Composable
private fun SingleCascaderDemo() {
    var value by remember { mutableStateOf<Any?>(null) }
    var checkStrategyIsChild by remember { mutableStateOf(true) }
    var showPath by remember { mutableStateOf(true) }
    var hoverTrigger by remember { mutableStateOf(false) }
    var filterable by remember { mutableStateOf(false) }

    NativeCascader(
        options = demoOptions(),
        value = value,
        onValueChange = { value = it },
        placeholder = "没啥用的值",
        expandTrigger = if (hoverTrigger) NativeCascaderExpandTrigger.Hover else NativeCascaderExpandTrigger.Click,
        checkStrategy = if (checkStrategyIsChild) NativeCascaderCheckStrategy.Child else NativeCascaderCheckStrategy.All,
        showPath = showPath,
        filterable = filterable,
    )
    DemoToggleRow(
        "Child Check Strategy" to checkStrategyIsChild,
        "Show Path" to showPath,
        "Hover Trigger" to hoverTrigger,
        "Filterable" to filterable,
    ) { label ->
        when (label) {
            "Child Check Strategy" -> checkStrategyIsChild = !checkStrategyIsChild
            "Show Path" -> showPath = !showPath
            "Hover Trigger" -> hoverTrigger = !hoverTrigger
            else -> filterable = !filterable
        }
    }
}

@Composable
private fun MultipleCascaderDemo() {
    var values by remember { mutableStateOf(listOf<Any>()) }
    var checkStrategyIsChild by remember { mutableStateOf(true) }
    var cascade by remember { mutableStateOf(true) }
    var showPath by remember { mutableStateOf(true) }
    var hoverTrigger by remember { mutableStateOf(false) }
    var filterable by remember { mutableStateOf(false) }
    var responsiveMaxTagCount by remember { mutableStateOf(true) }
    var clearFilterAfterSelect by remember { mutableStateOf(true) }

    NativeCascader(
        options = demoOptions(),
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = { values = it },
        multiple = true,
        clearable = true,
        placeholder = "没啥用的值",
        expandTrigger = if (hoverTrigger) NativeCascaderExpandTrigger.Hover else NativeCascaderExpandTrigger.Click,
        cascade = cascade,
        checkStrategy = if (checkStrategyIsChild) NativeCascaderCheckStrategy.Child else NativeCascaderCheckStrategy.All,
        showPath = showPath,
        filterable = filterable,
        clearFilterAfterSelect = clearFilterAfterSelect,
        maxTagCountResponsive = responsiveMaxTagCount,
    )
    DemoToggleRow(
        "Child Check Strategy" to checkStrategyIsChild,
        "Cascade" to cascade,
        "Show Path" to showPath,
        "Hover Trigger" to hoverTrigger,
        "Filterable" to filterable,
        "Responsive MaxTagCount" to responsiveMaxTagCount,
        "clearFilterAfterSelect" to clearFilterAfterSelect,
    ) { label ->
        when (label) {
            "Child Check Strategy" -> checkStrategyIsChild = !checkStrategyIsChild
            "Cascade" -> cascade = !cascade
            "Show Path" -> showPath = !showPath
            "Hover Trigger" -> hoverTrigger = !hoverTrigger
            "Filterable" -> filterable = !filterable
            "Responsive MaxTagCount" -> responsiveMaxTagCount = !responsiveMaxTagCount
            else -> clearFilterAfterSelect = !clearFilterAfterSelect
        }
    }
}

@Composable
private fun CascaderSizeDemo() {
    var value by remember { mutableStateOf<Any?>(null) }

    NativeCascader(
        options = numericDemoOptions(depth = 2),
        value = value,
        onValueChange = { value = it },
        placeholder = "没啥用的值",
        checkStrategy = NativeCascaderCheckStrategy.Child,
        size = NativeSize.Small,
    )
    NativeCascader(
        options = numericDemoOptions(depth = 2),
        value = value,
        onValueChange = { value = it },
        placeholder = "没啥用的值",
        checkStrategy = NativeCascaderCheckStrategy.Child,
        size = NativeSize.Medium,
    )
    NativeCascader(
        options = numericDemoOptions(depth = 2),
        value = value,
        onValueChange = { value = it },
        placeholder = "没啥用的值",
        checkStrategy = NativeCascaderCheckStrategy.Child,
        size = NativeSize.Large,
    )
}

@Composable
private fun SingleLazyDemo() {
    var options by remember { mutableStateOf(lazyDemoRootOptions()) }
    var value by remember { mutableStateOf<Any?>(null) }
    var checkStrategyIsChild by remember { mutableStateOf(true) }
    var showPath by remember { mutableStateOf(true) }

    DemoToggleRow(
        "Child Check Strategy" to checkStrategyIsChild,
        "Show Path" to showPath,
    ) { label ->
        when (label) {
            "Child Check Strategy" -> checkStrategyIsChild = !checkStrategyIsChild
            else -> showPath = !showPath
        }
    }
    NativeCascader(
        options = options,
        value = value,
        onValueChange = { value = it },
        placeholder = "没啥用的值",
        checkStrategy = if (checkStrategyIsChild) NativeCascaderCheckStrategy.Child else NativeCascaderCheckStrategy.All,
        showPath = showPath,
        onLoad = { _, option ->
            delay(1000)
            options = patchChildren(options, option.value, lazyChildrenOf(option))
        },
    )
}

@Composable
private fun MultipleLazyDemo() {
    var options by remember { mutableStateOf(lazyDemoRootOptions()) }
    var values by remember { mutableStateOf(listOf<Any>()) }
    var strategy by remember { mutableStateOf(NativeCascaderCheckStrategy.All) }
    var cascade by remember { mutableStateOf(true) }
    var showPath by remember { mutableStateOf(true) }
    var allowCheckingNotLoaded by remember { mutableStateOf(false) }

    DemoChoiceRow(
        title = "Check Strategy",
        options = listOf("All", "Parent", "Child"),
        current = when (strategy) {
            NativeCascaderCheckStrategy.All -> "All"
            NativeCascaderCheckStrategy.Parent -> "Parent"
            NativeCascaderCheckStrategy.Child -> "Child"
        },
    ) {
        strategy = when (it) {
            "All" -> NativeCascaderCheckStrategy.All
            "Parent" -> NativeCascaderCheckStrategy.Parent
            else -> NativeCascaderCheckStrategy.Child
        }
    }
    DemoToggleRow(
        "Cascade" to cascade,
        "Show Path" to showPath,
        "Allow Checking Not Loaded" to allowCheckingNotLoaded,
    ) { label ->
        when (label) {
            "Cascade" -> cascade = !cascade
            "Show Path" -> showPath = !showPath
            else -> allowCheckingNotLoaded = !allowCheckingNotLoaded
        }
    }
    NativeCascader(
        options = options,
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = { values = it },
        multiple = true,
        placeholder = "没啥用的值",
        cascade = cascade,
        showPath = showPath,
        checkStrategy = strategy,
        allowCheckingNotLoaded = allowCheckingNotLoaded,
        onLoad = { _, option ->
            delay(1000)
            options = patchChildren(options, option.value, lazyChildrenOf(option))
        },
    )
}

@Composable
private fun ActionDemo() {
    var value by remember { mutableStateOf<Any?>(null) }

    NativeCascader(
        options = numericDemoOptions(depth = 2),
        value = value,
        onValueChange = { value = it },
        placeholder = "没啥用的值",
        action = {
            Text(
                text = "站在能分割世界的桥",
                color = NativeThemeDefaults.palette.textMuted,
                fontSize = 12.sp,
            )
        },
        arrow = {
            DemoXIcon(
                key = "ionicons5:Flash",
                size = 16.dp,
                tint = NativeThemeDefaults.palette.info,
            )
        },
    )
}

@Composable
private fun VirtualDemo() {
    var value by remember { mutableStateOf<Any?>(null) }
    var checkStrategyIsChild by remember { mutableStateOf(true) }
    var cascade by remember { mutableStateOf(true) }
    var showPath by remember { mutableStateOf(true) }
    var hoverTrigger by remember { mutableStateOf(false) }
    var filterable by remember { mutableStateOf(false) }

    DemoToggleRow(
        "Child Check Strategy" to checkStrategyIsChild,
        "Cascade" to cascade,
        "Show Path" to showPath,
        "Hover Trigger" to hoverTrigger,
        "Filterable" to filterable,
    ) { label ->
        when (label) {
            "Child Check Strategy" -> checkStrategyIsChild = !checkStrategyIsChild
            "Cascade" -> cascade = !cascade
            "Show Path" -> showPath = !showPath
            "Hover Trigger" -> hoverTrigger = !hoverTrigger
            else -> filterable = !filterable
        }
    }
    NativeCascader(
        options = virtualOptions(),
        value = value,
        onValueChange = { value = it },
        placeholder = "没啥用的值",
        expandTrigger = if (hoverTrigger) NativeCascaderExpandTrigger.Hover else NativeCascaderExpandTrigger.Click,
        cascade = cascade,
        checkStrategy = if (checkStrategyIsChild) NativeCascaderCheckStrategy.Child else NativeCascaderCheckStrategy.All,
        showPath = showPath,
        filterable = filterable,
        virtualScroll = true,
    )
}

@Composable
private fun CheckStrategyDemo() {
    var strategy by remember { mutableStateOf(NativeCascaderCheckStrategy.All) }

    NativeCascader(
        options = strategyOptions(),
        value = null,
        onValueChange = {},
        multiple = true,
        cascade = true,
        checkStrategy = strategy,
        values = listOf("1-1-1-1", "1-1-2-1", "1-1-2-2", "1-1-2-3"),
        onValuesChange = {},
    )
    DemoChoiceRow(
        title = "Check Strategy",
        options = listOf("All", "Parent", "Child"),
        current = when (strategy) {
            NativeCascaderCheckStrategy.All -> "All"
            NativeCascaderCheckStrategy.Parent -> "Parent"
            NativeCascaderCheckStrategy.Child -> "Child"
        },
    ) {
        strategy = when (it) {
            "All" -> NativeCascaderCheckStrategy.All
            "Parent" -> NativeCascaderCheckStrategy.Parent
            else -> NativeCascaderCheckStrategy.Child
        }
    }
}

@Composable
private fun CustomFieldDemo() {
    var value by remember { mutableStateOf<Any?>("Drive My Car") }
    val rawOptions = remember {
        listOf(
            mapOf(
                "whateverLabel" to "Rubber Soul",
                "whateverValue" to "Rubber Soul",
                "whateverChildren" to listOf(
                    mapOf(
                        "whateverLabel" to "Everybody's Got Something to Hide Except Me and My Monkey",
                        "whateverValue" to "Everybody's Got Something to Hide Except Me and My Monkey",
                    ),
                    mapOf("whateverLabel" to "Drive My Car", "whateverValue" to "Drive My Car", "disabled" to true),
                    mapOf("whateverLabel" to "Norwegian Wood", "whateverValue" to "Norwegian Wood"),
                    mapOf("whateverLabel" to "You Won't See", "whateverValue" to "You Won't See", "disabled" to true),
                    mapOf("whateverLabel" to "Nowhere Man", "whateverValue" to "Nowhere Man"),
                    mapOf("whateverLabel" to "Think For Yourself", "whateverValue" to "Think For Yourself"),
                    mapOf("whateverLabel" to "The Word", "whateverValue" to "The Word"),
                    mapOf("whateverLabel" to "Michelle", "whateverValue" to "Michelle", "disabled" to true),
                    mapOf("whateverLabel" to "What goes on", "whateverValue" to "What goes on"),
                    mapOf("whateverLabel" to "Girl", "whateverValue" to "Girl"),
                    mapOf("whateverLabel" to "I'm looking through you", "whateverValue" to "I'm looking through you"),
                    mapOf("whateverLabel" to "In My Life", "whateverValue" to "In My Life"),
                    mapOf("whateverLabel" to "Wait", "whateverValue" to "Wait"),
                ),
            ),
            mapOf(
                "whateverLabel" to "Let It Be",
                "whateverValue" to "Let It Be Album",
                "whateverChildren" to listOf(
                    mapOf("whateverLabel" to "Two Of Us", "whateverValue" to "Two Of Us"),
                    mapOf("whateverLabel" to "Dig A Pony", "whateverValue" to "Dig A Pony"),
                    mapOf("whateverLabel" to "Across The Universe", "whateverValue" to "Across The Universe"),
                    mapOf("whateverLabel" to "I Me Mine", "whateverValue" to "I Me Mine"),
                    mapOf("whateverLabel" to "Dig It", "whateverValue" to "Dig It"),
                    mapOf("whateverLabel" to "Let It Be", "whateverValue" to "Let It Be"),
                    mapOf("whateverLabel" to "Maggie Mae", "whateverValue" to "Maggie Mae"),
                    mapOf("whateverLabel" to "I've Got A Feeling", "whateverValue" to "I've Got A Feeling"),
                    mapOf("whateverLabel" to "One After 909", "whateverValue" to "One After 909"),
                    mapOf("whateverLabel" to "The Long And Winding Road", "whateverValue" to "The Long And Winding Road"),
                    mapOf("whateverLabel" to "For You Blue", "whateverValue" to "For You Blue"),
                    mapOf("whateverLabel" to "Get Back", "whateverValue" to "Get Back"),
                ),
            ),
        )
    }

    NativeCascader(
        options = nativeCascaderOptionsFromMaps(
            rawOptions,
            labelField = "whateverLabel",
            valueField = "whateverValue",
            childrenField = "whateverChildren",
        ),
        value = value,
        onValueChange = { value = it },
    )
}

@Composable
private fun CustomRenderDemo() {
    var value by remember { mutableStateOf<Any?>(null) }

    NativeCascader(
        options = demoOptions(),
        value = value,
        onValueChange = { value = it },
        placeholder = "没啥用的值",
        filterable = true,
        renderLabel = { option, _ ->
            Text("prefix ${option.label}")
        },
    )
}

@Composable
private fun FocusDemo() {
    val controller: NativeCascaderController = rememberNativeCascaderController()
    val scope = rememberCoroutineScope()

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        NativeButton(text = "聚焦，一秒后失效", size = NativeSize.Small) {
            scope.launch {
                delay(16)
                controller.focus()
                delay(1000)
                controller.blur()
            }
        }
        NativeCascader(
            options = demoOptions(),
            value = null,
            onValueChange = {},
            controller = controller,
            modifier = Modifier.width(200.dp),
        )
    }
}

@Composable
private fun StatusDemo() {
    NativeCascader(
        options = demoOptions(),
        value = null,
        onValueChange = {},
        status = NativeStatus.Warning,
        placeholder = "",
    )
    NativeCascader(
        options = demoOptions(),
        value = null,
        onValueChange = {},
        status = NativeStatus.Error,
        placeholder = "",
    )
}

@Composable
private fun DefaultValueDemo() {
    var checkStrategyIsChild by remember { mutableStateOf(true) }
    var showPath by remember { mutableStateOf(true) }
    var hoverTrigger by remember { mutableStateOf(false) }
    var filterable by remember { mutableStateOf(false) }
    var singleValue by remember { mutableStateOf<Any?>("v-1-1-11") }
    var multipleValue by remember { mutableStateOf(listOf<Any>("v-2-1-11", "v-3-1-11")) }

    DemoToggleRow(
        "Child Check Strategy" to checkStrategyIsChild,
        "Show Path" to showPath,
        "Hover Trigger" to hoverTrigger,
        "Filterable" to filterable,
    ) { label ->
        when (label) {
            "Child Check Strategy" -> checkStrategyIsChild = !checkStrategyIsChild
            "Show Path" -> showPath = !showPath
            "Hover Trigger" -> hoverTrigger = !hoverTrigger
            else -> filterable = !filterable
        }
    }
    NativeCascader(
        options = demoOptions(),
        value = singleValue,
        onValueChange = { singleValue = it },
        placeholder = "没啥用的值",
        expandTrigger = if (hoverTrigger) NativeCascaderExpandTrigger.Hover else NativeCascaderExpandTrigger.Click,
        checkStrategy = if (checkStrategyIsChild) NativeCascaderCheckStrategy.Child else NativeCascaderCheckStrategy.All,
        showPath = showPath,
        filterable = filterable,
    )
    NativeCascader(
        options = demoOptions(),
        value = null,
        onValueChange = {},
        values = multipleValue,
        onValuesChange = { multipleValue = it },
        multiple = true,
        placeholder = "没啥用的值",
        expandTrigger = if (hoverTrigger) NativeCascaderExpandTrigger.Hover else NativeCascaderExpandTrigger.Click,
        checkStrategy = if (checkStrategyIsChild) NativeCascaderCheckStrategy.Child else NativeCascaderCheckStrategy.All,
        showPath = showPath,
        filterable = filterable,
    )
}

@Composable
private fun DemoToggleRow(vararg items: Pair<String, Boolean>, onToggle: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { (label, selected) ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NativeSwitch(
                    value = selected,
                    size = NativeSwitchSize.Small,
                    onValueChange = { onToggle(label) },
                )
                Text(label, color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun DemoChoiceRow(title: String, options: List<String>, current: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
        NativeRadioGroup(value = current, onUpdateValue = { onSelect(it.toString()) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                options.forEach { item ->
                    NativeRadioButton(value = item, label = item)
                }
            }
        }
    }
}

private fun demoOptions(
    depth: Int = 3,
    iterator: Int = 1,
    prefix: String = "",
    rootLength: Int = 12,
): List<NativeCascaderOption> {
    val length = if (iterator == 1) rootLength else 12
    return (1..length).map { index ->
        when {
            iterator == 1 -> NativeCascaderOption(
                label = "l-$index",
                value = "v-$index",
                disabled = index % 5 == 0,
                children = demoOptions(depth, iterator + 1, "$index", rootLength),
            )

            iterator == depth -> NativeCascaderOption(
                label = "l-$prefix-$index",
                value = "v-$prefix-$index",
                disabled = index % 5 == 0,
            )

            else -> NativeCascaderOption(
                label = "l-$prefix-$index",
                value = "v-$prefix-$index",
                disabled = index % 5 == 0,
                children = demoOptions(depth, iterator + 1, "$prefix-$index", rootLength),
            )
        }
    }
}

private fun numericDemoOptions(
    depth: Int = 3,
    iterator: Int = 1,
    prefix: String = "",
    rootLength: Int = 12,
): List<NativeCascaderOption> {
    val length = if (iterator == 1) rootLength else 12
    return (1..length).map { index ->
        when {
            iterator == 1 -> NativeCascaderOption(
                label = "$index",
                value = "$index",
                disabled = index % 5 == 0,
                children = numericDemoOptions(depth, iterator + 1, "$index", rootLength),
            )

            iterator == depth -> NativeCascaderOption(
                label = "$prefix-$index",
                value = "$prefix-$index",
                disabled = index % 5 == 0,
            )

            else -> NativeCascaderOption(
                label = "$prefix-$index",
                value = "$prefix-$index",
                disabled = index % 5 == 0,
                children = numericDemoOptions(depth, iterator + 1, "$prefix-$index", rootLength),
            )
        }
    }
}

private fun strategyOptions(): List<NativeCascaderOption> {
    fun build(depth: Int = 4, iterator: Int = 1, prefix: String = ""): List<NativeCascaderOption> {
        val length = 3
        return (1..length).map { index ->
            when {
                iterator == 1 -> NativeCascaderOption(
                    label = "$index",
                    value = "$index",
                    children = build(depth, iterator + 1, "$index"),
                )

                iterator == depth -> NativeCascaderOption(
                    label = "$prefix-$index",
                    value = "$prefix-$index",
                )

                else -> NativeCascaderOption(
                    label = "$prefix-$index",
                    value = "$prefix-$index",
                    children = build(depth, iterator + 1, "$prefix-$index"),
                )
            }
        }
    }

    return build()
}

private fun lazyDemoRootOptions(): List<NativeCascaderOption> = listOf(
    NativeCascaderOption("l-0", "v-0", isLeaf = false),
)

private fun lazyChildrenOf(option: NativeCascaderOption): List<NativeCascaderOption> {
    val depth = option.label.count { it == '-' }
    return (0..depth).map { index ->
        NativeCascaderOption(
            label = "${option.label}-$index",
            value = "${option.label}-$index",
            isLeaf = depth >= 3,
        )
    }
}

private fun patchChildren(
    options: List<NativeCascaderOption>,
    targetValue: Any,
    children: List<NativeCascaderOption>,
): List<NativeCascaderOption> = options.map { option ->
    val nestedChildren = option.children
    when {
        option.value == targetValue -> option.copy(children = children, isLeaf = children.isEmpty())
        !nestedChildren.isNullOrEmpty() -> option.copy(children = patchChildren(nestedChildren, targetValue, children))
        else -> option
    }
}

private fun virtualOptions(): List<NativeCascaderOption> = (1..5000).map { root ->
    NativeCascaderOption(
        label = "l-$root",
        value = "v-$root",
        disabled = root % 5 == 0,
        children = (1..2).map { level2 ->
            NativeCascaderOption(
                label = "l-$root-$level2",
                value = "v-$root-$level2",
                disabled = level2 % 5 == 0,
                children = (1..2).map { level3 ->
                    NativeCascaderOption(
                        label = "l-$root-$level2-$level3",
                        value = "v-$root-$level2-$level3",
                        disabled = level3 % 5 == 0,
                    )
                },
            )
        },
    )
}

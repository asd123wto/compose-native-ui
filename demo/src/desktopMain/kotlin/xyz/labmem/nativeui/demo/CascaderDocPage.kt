package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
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
        subtitle = "用来选一些树型信息。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                cascaderCard(
                    title = "基础用法",
                    description = "单选。",
                    code = {
                        """
                        // 单选使用 value / onValueChange；选中值是 NativeCascaderOption.value。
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
                            // Child 只让叶子节点作为有效选项；All 允许中间节点选中。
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
                        // 多选级联；values/onValuesChange 是多选的受控入口。
                        // value/onValueChange 保持单选占位，不参与多选状态。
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
                        )
                        """.trimIndent()
                    },
                ) { MultipleCascaderDemo() },
                cascaderCard(
                    title = "尺寸",
                    description = "级联选择有 `small`、`medium` 和 `large` 尺寸。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Any?>(null) }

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
                        // remote = true 时才会触发 onLoad；回调返回后由业务侧把 children 写回 options。
                        var options by remember { mutableStateOf(lazyDemoRootOptions()) }
                        var value by remember { mutableStateOf<Any?>(null) }

                        NativeCascader(
                            options = options,
                            value = value,
                            onValueChange = { value = it },
                            placeholder = "没啥用的值",
                            remote = true,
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
                        // allowCheckingNotLoaded 对未完成加载的节点开放勾选。
                        var options by remember { mutableStateOf(lazyDemoRootOptions()) }
                        var values by remember { mutableStateOf(listOf<Any>()) }
                        var strategy by remember { mutableStateOf(NativeCascaderCheckStrategy.All) }
                        var cascade by remember { mutableStateOf(true) }
                        var showPath by remember { mutableStateOf(true) }
                        var allowCheckingNotLoaded by remember { mutableStateOf(false) }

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
                            remote = true,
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
                        // action 和 arrow 分别对应级联菜单底部区域与触发器箭头。
                        var value by remember { mutableStateOf<Any?>(null) }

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
                        // virtualScroll 默认开启，这里显式展示大量节点场景。
                        var value by remember { mutableStateOf<Any?>(null) }
                        var cascade by remember { mutableStateOf(true) }
                        var showPath by remember { mutableStateOf(true) }
                        var filterable by remember { mutableStateOf(false) }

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
                        // checkStrategy 只影响多选回显，不改变底层勾选集合。
                        var strategy by remember { mutableStateOf(NativeCascaderCheckStrategy.All) }
                        var values by remember {
                            mutableStateOf(listOf<Any>("1-1-1-1", "1-1-2-1", "1-1-2-2", "1-1-2-3"))
                        }

                        NativeCascader(
                            options = strategyOptions(),
                            multiple = true,
                            cascade = true,
                            checkStrategy = strategy,
                            values = values,
                            onValuesChange = { values = it },
                        )
                        """.trimIndent()
                    },
                ) { CheckStrategyDemo() },
                cascaderCard(
                    title = "自定义字段",
                    description = "后端会传来各种各样的数据。",
                    code = {
                        """
                        // Compose 主接口使用强类型 NativeCascaderOption。
                        // nativeCascaderOptionsFromMaps 只是接入后端字段时的便捷适配。
                        var value by remember { mutableStateOf<Any?>("Drive My Car") }
                        val rawOptions = listOf(
                            mapOf(
                                "whateverLabel" to "Rubber Soul",
                                "whateverValue" to "Rubber Soul",
                                "whateverChildren" to listOf(
                                    mapOf("whateverLabel" to "Drive My Car", "whateverValue" to "Drive My Car"),
                                ),
                            ),
                        )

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
                        // renderLabel 只控制级联菜单选项；触发器回显与过滤结果仍显示路径文本。
                        var value by remember { mutableStateOf<Any?>(null) }

                        NativeCascader(
                            options = demoOptions(),
                            value = value,
                            onValueChange = { value = it },
                            placeholder = "没啥用的值",
                            filterable = true,
                            renderLabel = { option, _ ->
                                Text(
                                    text = "prefix ${'$'}{option.label}",
                                    color = LocalContentColor.current,
                                )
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
                                // focus 只聚焦触发器，不自动打开菜单；需要展开时调用 controller.open()。
                                controller.focus()
                                delay(1000)
                                controller.blur()
                            }
                        }

                        NativeCascader(
                            options = emptyList(),
                            value = null,
                            onValueChange = {},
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
                        NativeCascader(
                            options = emptyList(),
                            value = null,
                            onValueChange = {},
                            status = NativeStatus.Warning,
                            placeholder = "",
                        )
                        NativeCascader(
                            options = emptyList(),
                            value = null,
                            onValueChange = {},
                            status = NativeStatus.Error,
                            placeholder = "",
                        )
                        """.trimIndent()
                    },
                ) { StatusDemo() },
            )
        }
    }

    DocApiSection(
        title = "NativeCascader API",
        rows = listOf(
            DocApiRow("options", "List<NativeCascaderOption>", "-", "级联数据源"),
            DocApiRow("nativeCascaderOptionsFromMaps", "helper", "-", "字段映射便捷适配；Compose 主接口仍使用强类型 NativeCascaderOption"),
            DocApiRow("value", "Any?", "null", "单选受控值"),
            DocApiRow("values", "List<Any>", "emptyList()", "多选受控值"),
            DocApiRow("multiple", "Boolean", "false", "是否开启多选"),
            DocApiRow("cascade", "Boolean", "true", "多选时是否联动父子节点"),
            DocApiRow("checkStrategy", "NativeCascaderCheckStrategy", "All", "勾选回显策略"),
            DocApiRow("showPath", "Boolean", "true", "是否在输入框中显示完整路径"),
            DocApiRow("expandTrigger", "NativeCascaderExpandTrigger", "Click", "子菜单展开方式"),
            DocApiRow("filterable", "Boolean", "false", "是否支持筛选"),
            DocApiRow("filter", "(pattern, option, path) -> Boolean", "null", "自定义过滤逻辑；null 时按路径 label 包含关系过滤"),
            DocApiRow("remote", "Boolean", "false", "是否远程加载；为 true 时 filterable 与 hover 展开不生效"),
            DocApiRow("loading", "Boolean", "false", "是否显示触发器加载状态"),
            DocApiRow("bordered", "Boolean", "true", "是否显示输入框边框"),
            DocApiRow("placeholder", "String?", "locale.cascaderPlaceholder", "占位文本；默认读取 NativeLocale.Cascader"),
            DocApiRow("clearable", "Boolean", "false", "是否可清空"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem，最终默认 Medium"),
            DocApiRow("status", "NativeStatus?", "null", "显式值优先；null 时继承 FormItem 校验状态，最终默认 Default"),
            DocApiRow("show", "Boolean?", "null", "受控控制菜单展开状态"),
            DocApiRow("placement", "NativeSelectPlacement", "BottomStart", "菜单弹出位置"),
            DocApiRow("menuMaxHeight", "Dp", "224.dp", "菜单最大高度；列菜单默认按 optionHeight * 6.6 收敛"),
            DocApiRow("virtualScroll", "Boolean", "true", "是否使用 LazyColumn 虚拟滚动"),
            DocApiRow("allowCheckingNotLoaded", "Boolean", "false", "是否允许勾选未完成加载的节点"),
            DocApiRow("maxTagCount", "Int?", "null", "多选时最多展示的标签数"),
            DocApiRow("maxTagCountResponsive", "Boolean", "false", "多选时是否按可用宽度折叠标签"),
            DocApiRow("clearFilterAfterSelect", "Boolean", "true", "选中后是否清空筛选词"),
            DocApiRow("separator", "String", "\" / \"", "路径展示分隔符"),
            DocApiRow("onLoad", "suspend (path, option) -> Unit", "null", "懒加载回调；需要 remote = true，由业务侧更新 options"),
            DocApiRow(
                "valueField / labelField / childrenField / disabledField",
                "helper 适配",
                "-",
                "Naive UI 的字符串字段映射不作为 Compose 主接口；使用 NativeCascaderOption 或 nativeCascaderOptionsFromMaps",
            ),
            DocApiRow("leafOnly", "未提供", "-", "Naive UI 已废弃；Compose 侧直接使用 checkStrategy = Child"),
            DocApiRow("getColumnStyle / menuProps / filterMenuProps / scrollbarProps / spinProps / to / ellipsisTagPopoverProps", "平台差异", "-", "DOM/Teleport/HTML props 不作为 Compose 主接口；后续按内部 layout/scrollbar 配置补充"),
            DocApiRow(
                "renderLabel / renderPrefix / renderSuffix",
                "Composable slot",
                "null",
                "级联列菜单选项渲染；触发器回显和过滤结果仍按路径文本展示，对齐 Naive UI 的 CascaderSelectMenu 行为",
            ),
            DocApiRow("action / arrow / empty / notFound", "Composable slot", "null", "插槽"),
            DocApiRow("controller", "NativeCascaderController?", "null", "focus / blur / open / close / clear"),
            DocApiRow("NativeCascaderOption", "data class", "-", "选项模型：label、value、disabled、children、isLeaf"),
            DocApiRow("NativeCascaderCheckedData", "data class", "-", "controller 方法返回模型：keys、options"),
        ),
        eventRows = listOf(
            DocApiRow("onValueChange / onValuesChange", "callback", "-", "值变化回调；Compose 侧只返回值，option/path 信息通过受控 options 或 controller 查询"),
            DocApiRow("onFocus / onBlur", "() -> Unit", "null", "焦点回调"),
            DocApiRow("onShowChange", "(Boolean) -> Unit", "null", "菜单展开状态变化"),
            DocApiRow("controller.getCheckedData", "() -> NativeCascaderCheckedData", "-", "获取当前选中节点 keys 与 options"),
            DocApiRow("controller.getIndeterminateData", "() -> NativeCascaderCheckedData", "-", "获取当前半选节点 keys 与 options"),
            DocApiRow("controller.focus / blur / open / close / clear", "() -> Unit", "-", "命令式聚焦、失焦、展开、关闭和清空"),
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
        placeholder = demoText("没啥用的值"),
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
        placeholder = demoText("没啥用的值"),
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
        placeholder = demoText("没啥用的值"),
        checkStrategy = NativeCascaderCheckStrategy.Child,
        size = NativeSize.Small,
    )
    NativeCascader(
        options = numericDemoOptions(depth = 2),
        value = value,
        onValueChange = { value = it },
        placeholder = demoText("没啥用的值"),
        checkStrategy = NativeCascaderCheckStrategy.Child,
        size = NativeSize.Medium,
    )
    NativeCascader(
        options = numericDemoOptions(depth = 2),
        value = value,
        onValueChange = { value = it },
        placeholder = demoText("没啥用的值"),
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
        placeholder = demoText("没啥用的值"),
        checkStrategy = if (checkStrategyIsChild) NativeCascaderCheckStrategy.Child else NativeCascaderCheckStrategy.All,
        showPath = showPath,
        remote = true,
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
        placeholder = demoText("没啥用的值"),
        cascade = cascade,
        showPath = showPath,
        checkStrategy = strategy,
        allowCheckingNotLoaded = allowCheckingNotLoaded,
        remote = true,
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
        placeholder = demoText("没啥用的值"),
        action = {
            Text(
                text = demoText("站在能分割世界的桥"),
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
        placeholder = demoText("没啥用的值"),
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
    var values by remember {
        mutableStateOf(listOf<Any>("1-1-1-1", "1-1-2-1", "1-1-2-2", "1-1-2-3"))
    }

    NativeCascader(
        options = strategyOptions(),
        value = null,
        onValueChange = {},
        multiple = true,
        cascade = true,
        checkStrategy = strategy,
        values = values,
        onValuesChange = { values = it },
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
        placeholder = demoText("没啥用的值"),
        filterable = true,
        renderLabel = { option, _ ->
            Text(
                text = "prefix ${option.label}",
                color = LocalContentColor.current,
            )
        },
    )
}

@Composable
private fun FocusDemo() {
    val controller: NativeCascaderController = rememberNativeCascaderController()
    val scope = rememberCoroutineScope()

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        NativeButton(text = demoText("聚焦，一秒后失效"), size = NativeSize.Small) {
            scope.launch {
                delay(16)
                controller.focus()
                delay(1000)
                controller.blur()
            }
        }
        NativeCascader(
            options = emptyList(),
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
        options = emptyList(),
        value = null,
        onValueChange = {},
        status = NativeStatus.Warning,
        placeholder = "",
    )
    NativeCascader(
        options = emptyList(),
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
        placeholder = demoText("没啥用的值"),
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
        placeholder = demoText("没啥用的值"),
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
                Text(demoText(label), color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun DemoChoiceRow(title: String, options: List<String>, current: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(demoText(title), color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
        NativeRadioGroup(value = current, onUpdateValue = { onSelect(it.toString()) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                options.forEach { item ->
                    NativeRadioButton(value = item, label = demoText(item))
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

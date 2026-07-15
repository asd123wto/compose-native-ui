package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus

@Composable
fun AutoCompletePageAdvanced() {
    DocPageHeader(
        title = "自动填充 Auto Complete",
        subtitle = "用来当搜索提示或者类似的东西。",
    )

    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                autoCompleteCard(
                    id = "basic",
                    title = "基础用法",
                    description = "最基础的自动补全输入示例。",
                    code = {
                        """
                        var value by remember { mutableStateOf("") }
                        val options = emailOptions(value)

                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = options,
                            placeholder = "邮箱",
                            clearable = true,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        placeholder = demoText("邮箱"),
                        clearable = true,
                    )
                },
                autoCompleteCard(
                    id = "size",
                    title = "尺寸",
                    description = "支持 small、medium 和 large 三种尺寸。",
                    code = {
                        """
                        var value by remember { mutableStateOf("") }

                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            placeholder = "邮箱",
                            size = NativeSize.Small,
                        )
                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            placeholder = "邮箱",
                            size = NativeSize.Medium,
                        )
                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            placeholder = "邮箱",
                            size = NativeSize.Large,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        placeholder = demoText("邮箱"),
                        size = NativeSize.Small,
                    )
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        placeholder = demoText("邮箱"),
                        size = NativeSize.Medium,
                    )
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        placeholder = demoText("邮箱"),
                        size = NativeSize.Large,
                    )
                },
                autoCompleteCard(
                    id = "group",
                    title = "成组",
                    description = "选项可以按提供方分组展示。",
                    code = {
                        """
                        var value by remember { mutableStateOf("") }

                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = groupedEmailOptions(value),
                            placeholder = "邮箱",
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = groupedEmailOptions(value),
                        placeholder = demoText("邮箱"),
                    )
                },
                autoCompleteCard(
                    id = "customInput",
                    title = "自定义输入元素",
                    description = "你可以替换 AutoComplete 默认的输入元素。",
                    code = {
                        """
                        var value by remember { mutableStateOf("") }

                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            input = { scope ->
                                // 自定义输入需要转发 scope 方法，菜单、焦点和键盘选择才会保持一致。
                                NativeTextArea(
                                    value = scope.value.orEmpty(),
                                    onValueChange = scope.handleInput,
                                    placeholder = "邮箱",
                                    autosize = true,
                                    minRows = 2,
                                    maxRows = 3,
                                    onFocus = scope.handleFocus,
                                    onBlur = scope.handleBlur,
                                    onKeyDown = scope.handleKeyDown,
                                    controller = scope.inputController,
                                )
                            },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        input = { scope ->
                            NativeTextArea(
                                value = scope.value.orEmpty(),
                                onValueChange = scope.handleInput,
                                placeholder = demoText("邮箱"),
                                autosize = true,
                                minRows = 2,
                                maxRows = 3,
                                onFocus = scope.handleFocus,
                                onBlur = scope.handleBlur,
                                onKeyDown = scope.handleKeyDown,
                                controller = scope.inputController,
                            )
                        },
                    )
                },
                autoCompleteCard(
                    id = "afterSelect",
                    title = "选择后的动作",
                    description = "在选中选项后清除内容，或者选中后直接 Blur。",
                    code = {
                        """
                        var value by remember { mutableStateOf("") }

                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            clearAfterSelect = true,
                            placeholder = "选择后清空",
                        )
                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            blurAfterSelect = true,
                            placeholder = "选择后 Blur",
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        clearAfterSelect = true,
                        placeholder = demoText("选择后清空"),
                    )
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        blurAfterSelect = true,
                        placeholder = demoText("选择后 Blur"),
                    )
                },
                autoCompleteCard(
                    id = "showMenu",
                    title = "是否显示菜单",
                    description = "你可以根据输入值来决定是否显示菜单。",
                    code = {
                        """
                        var value by remember { mutableStateOf("") }

                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            placeholder = "输入 a 显示菜单",
                            getShow = { it == "a" },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        placeholder = demoText("输入 a 显示菜单"),
                        getShow = { it == "a" },
                    )
                },
                autoCompleteCard(
                    id = "customRendering",
                    title = "自定义渲染",
                    description = "使用 render-label 自定义选项内容。",
                    code = {
                        """
                        var value by remember { mutableStateOf("") }

                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            placeholder = "邮箱",
                            renderLabel = { option, _ ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(option.label)
                                    AutoCompleteEmailTag()
                                }
                            },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        placeholder = demoText("邮箱"),
                        renderLabel = { option, _ ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(option.label, fontSize = 13.sp)
                                AutoCompleteEmailTag()
                            }
                        },
                    )
                },
                autoCompleteCard(
                    id = "status",
                    title = "验证状态",
                    description = "输入的验证状态可以脱离表单使用。",
                    code = {
                        """
                        NativeAutoComplete(
                            value = "",
                            onValueChange = {},
                            options = emptyList(),
                            status = NativeStatus.Warning,
                            placeholder = "",
                        )
                        NativeAutoComplete(
                            value = "",
                            onValueChange = {},
                            options = emptyList(),
                            status = NativeStatus.Error,
                            placeholder = "",
                        )
                        """.trimIndent()
                    },
                ) {
                    NativeAutoComplete(
                        value = "",
                        onValueChange = {},
                        options = emptyList(),
                        status = NativeStatus.Warning,
                        placeholder = "",
                    )
                    NativeAutoComplete(
                        value = "",
                        onValueChange = {},
                        options = emptyList(),
                        status = NativeStatus.Error,
                        placeholder = "",
                    )
                },
                autoCompleteCard(
                    id = "append",
                    title = "追加模式",
                    description = "在选中选项后追加到输入框中，而不是直接覆盖，通常配合 getShow 使用。",
                    code = {
                        """
                        var value by remember { mutableStateOf("") }
                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            append = false,
                            placeholder = "选择后覆盖",
                        )

                        var appendValue by remember { mutableStateOf("") }
                        NativeAutoComplete(
                            value = appendValue,
                            onValueChange = { appendValue = it.orEmpty() },
                            options = domainOptions(),
                            append = true,
                            getShow = { it.endsWith("@") },
                            placeholder = "配合 get-show 选择后追加",
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf("") }
                    var appendValue by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        append = false,
                        placeholder = demoText("选择后覆盖"),
                    )
                    NativeAutoComplete(
                        value = appendValue,
                        onValueChange = { appendValue = it.orEmpty() },
                        options = domainOptions(),
                        append = true,
                        getShow = { it.endsWith("@") },
                        placeholder = demoText("配合 get-show 选择后追加"),
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeAutoComplete API",
        titleKey = "demo.autoComplete.api.title",
        rows = listOf(
            DocApiRow(
                "style",
                "NativeAutoCompleteStyle",
                "NativeAutoCompleteStyle()",
                "为 input/menu/option/group/empty 提供实例级 part 样式，选项和分组保留稳定 identity。",
                descriptionKey = "demo.customization.api.autoComplete.style",
            ),
            DocApiRow(
                "interactions",
                "NativeAutoCompleteInteractions",
                "NativeAutoCompleteInteractions()",
                "为输入区、菜单和 keyed 选项绑定语义事件；选中值写回后再派发 option 与 menu。",
                descriptionKey = "demo.customization.api.autoComplete.interactions",
            ),
            autoCompleteApiRow("value", "value", "String?", "-", "受控值；null 表示空值"),
            autoCompleteApiRow("onValueChange", "onValueChange", "(String?) -> Unit", "-", "输入值变化回调"),
            autoCompleteApiRow("options", "options", "List<NativeAutoCompleteEntry>", "emptyList()", "普通选项或分组选项；字符串数组请先映射为 NativeAutoCompleteOption"),
            autoCompleteApiRow("append", "append", "Boolean", "false", "选中后是否把 option.label 追加到当前输入值后"),
            autoCompleteApiRow("blurAfterSelect", "blurAfterSelect", "Boolean", "false", "选中后是否失焦"),
            autoCompleteApiRow("clearAfterSelect", "clearAfterSelect", "Boolean", "false", "选中后是否清空；优先级高于 append"),
            autoCompleteApiRow("bordered", "bordered", "Boolean?", "null", "显式值优先；null 时读取 AutoComplete 全局默认，最终默认 true"),
            autoCompleteApiRow("clearable", "clearable", "Boolean?", "null", "显式值优先；null 时读取 AutoComplete 全局默认，最终默认 false"),
            autoCompleteApiRow("disabled", "disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false"),
            autoCompleteApiRow("loading", "loading", "Boolean?", "null", "null 不占用 loading 后缀位置；true/false 会预留 loading 位置"),
            autoCompleteApiRow("placeholder", "placeholder", "String?", "locale.inputPlaceholder", "占位文本；默认读取 NativeLocale.Input"),
            autoCompleteApiRow("placement", "placement", "NativeAutoCompletePlacement", "BottomStart", "弹出位置，覆盖 Naive UI 的 12 个 placement"),
            autoCompleteApiRow("getShow", "getShow", "((String) -> Boolean)?", "null", "根据输入值决定聚焦时是否显示菜单；未设置时输入值非空才显示"),
            autoCompleteApiRow("showEmpty", "showEmpty", "Boolean", "false", "无选项时是否显示菜单"),
            autoCompleteApiRow("size", "size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem 或 AutoComplete 全局默认，最终默认 Medium"),
            autoCompleteApiRow("status", "status", "NativeStatus?", "null", "显式值优先；null 时继承 FormItem 校验状态，最终默认 Default"),
            autoCompleteApiRow("zIndex", "zIndex", "Float", "0f", "菜单层级"),
            autoCompleteApiRow("menuMaxHeight", "menuMaxHeight", "Dp", "320.dp", "菜单最大高度；负值按 0.dp，最终仍受主题 menuMaxOptionCount 上限约束"),
            autoCompleteApiRow("renderLabel", "renderLabel", "Composable slot", "null", "自定义选项标签"),
            autoCompleteApiRow("renderOption", "renderOption", "Composable slot", "null", "自定义整组选项行；hover/disabled 外层状态仍由 AutoComplete 管理"),
            autoCompleteApiRow("adornments", "empty / prefix / suffix", "Composable slot", "null", "空状态、前缀、后缀插槽"),
            autoCompleteApiRow("input", "input", "Composable slot", "null", "自定义输入元素；必须转发 scope 的值、事件处理器和 inputController"),
            autoCompleteApiRow("controller", "controller", "NativeAutoCompleteController?", "null", "focus / blur 实例方法；一个 controller 只绑定一个活动 AutoComplete"),
            autoCompleteApiRow("optionModel", "NativeAutoCompleteOption", "data class", "-", "选项模型：label 写入输入框，value 传给 onSelect，disabled 禁止选择"),
            autoCompleteApiRow("groupModel", "NativeAutoCompleteGroupOption", "data class", "-", "分组选项模型：key、label、children"),
            autoCompleteApiRow("inputScope", "NativeAutoCompleteInputScope", "data class", "-", "自定义输入 slot 参数还包含 inputController；转发后外层 controller.focus/blur 才作用于真实输入"),
            autoCompleteApiRow("selectionSemantics", "selection order", "onSelect + onValueChange", "-", "先以 option.value 调用 onSelect，再按 clearAfterSelect / append / label 计算 onValueChange"),
            autoCompleteApiRow("uniqueValues", "option identity", "String", "-", "option.value 与 group.key 必须在各自集合内唯一，用作 Lazy key 和键盘 pending 身份"),
            autoCompleteApiRow("keyboard", "keyboard", "Up / Down / Enter / Escape", "-", "方向键跳过 disabled 并循环；Enter 选择 pending；Escape 关闭；只在目标离开视口时滚动"),
            autoCompleteApiRow("controllerOwnership", "controller ownership", "one active owner", "-", "稳定 binding 读取最新 disabled/input；旧 owner 释放不会清掉新 owner action"),
            autoCompleteApiRow("platform", "Desktop / Android / Web", "behavior", "-", "三端共享受控逻辑；Android/触屏 Web 以 pressed 反馈选择，触摸滚动期间显示 scrollbar"),
            autoCompleteApiRow("performance", "performance", "guidance", "-", "菜单使用 LazyColumn；保持 options/value 稳定，远程搜索自行 debounce，并为 value/key 提供稳定唯一身份"),
            autoCompleteApiRow("domProps", "DOM props", "-", "-", "Naive UI 的 inputProps/menuProps/scrollbarProps/to 属于 DOM/Teleport 能力，Compose 侧不照搬为主 API"),
        ),
        eventRows = listOf(
            autoCompleteApiRow("onSelect", "onSelect", "((String) -> Unit)?", "null", "选中时接收 option.value；输入框最终写入 option.label 或 null"),
            autoCompleteApiRow("focusBlur", "onFocus / onBlur", "(() -> Unit)?", "null", "焦点事件"),
            autoCompleteApiRow("controllerFocusBlur", "controller.focus / blur", "() -> Unit", "-", "命令式聚焦或失焦输入框"),
        ),
    )

}

private fun autoCompleteCard(
    id: String,
    title: String,
    description: String,
    code: () -> String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = code,
    titleKey = "demo.autoComplete.demos.$id.title",
    descriptionKey = "demo.autoComplete.demos.$id.description",
    content = content,
)

private fun autoCompleteApiRow(
    id: String,
    name: String,
    type: String,
    defaultValue: String,
    description: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = description,
    descriptionKey = "demo.autoComplete.api.rows.$id",
)

private fun emailOptions(value: String?): List<NativeAutoCompleteEntry> {
    val prefix = value.orEmpty().substringBefore("@")
    return listOf("@gmail.com", "@163.com", "@qq.com").map { suffix ->
        NativeAutoCompleteOption(label = prefix + suffix, value = prefix + suffix)
    }
}

private fun groupedEmailOptions(value: String?): List<NativeAutoCompleteEntry> {
    val prefix = value.orEmpty().substringBefore("@")
    return listOf(
        NativeAutoCompleteGroupOption(
            key = "google",
            label = demoStaticText("谷歌"),
            children = listOf(NativeAutoCompleteOption(prefix + "@gmail.com")),
        ),
        NativeAutoCompleteGroupOption(
            key = "netease",
            label = demoStaticText("网易"),
            children = listOf(NativeAutoCompleteOption(prefix + "@163.com")),
        ),
        NativeAutoCompleteGroupOption(
            key = "tencent",
            label = demoStaticText("腾讯"),
            children = listOf(NativeAutoCompleteOption(prefix + "@qq.com")),
        ),
    )
}

private fun domainOptions(): List<NativeAutoCompleteEntry> {
    return listOf("gmail.com", "163.com", "qq.com").map { NativeAutoCompleteOption(label = it, value = it) }
}

@Composable
private fun AutoCompleteEmailTag() {
    NativeTag(type = NativeTagType.Info, size = NativeSize.Small) {
        NativeTagText(demoStaticText("Email"))
    }
}

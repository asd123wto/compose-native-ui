package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeAutoComplete
import xyz.labmem.nativeui.components.NativeAutoCompleteEntry
import xyz.labmem.nativeui.components.NativeAutoCompleteGroupOption
import xyz.labmem.nativeui.components.NativeAutoCompleteOption
import xyz.labmem.nativeui.components.NativeTag
import xyz.labmem.nativeui.components.NativeTagText
import xyz.labmem.nativeui.components.NativeTagType
import xyz.labmem.nativeui.components.NativeTextArea
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus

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
                            )
                        },
                    )
                },
                autoCompleteCard(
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
        rows = listOf(
            DocApiRow("value", "String?", "-", "受控值；null 表示空值"),
            DocApiRow("onValueChange", "(String?) -> Unit", "-", "输入值变化回调"),
            DocApiRow("options", "List<NativeAutoCompleteEntry>", "emptyList()", "普通选项或分组选项；字符串数组请先映射为 NativeAutoCompleteOption"),
            DocApiRow("append", "Boolean", "false", "选中后是否把 option.label 追加到当前输入值后"),
            DocApiRow("blurAfterSelect", "Boolean", "false", "选中后是否失焦"),
            DocApiRow("clearAfterSelect", "Boolean", "false", "选中后是否清空；优先级高于 append"),
            DocApiRow("bordered", "Boolean?", "null", "显式值优先；null 时读取 Input 全局默认，最终默认 true"),
            DocApiRow("clearable", "Boolean?", "null", "显式值优先；null 时读取 Input 全局默认，最终默认 false"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false"),
            DocApiRow("loading", "Boolean?", "null", "null 不占用 loading 后缀位置；true/false 会预留 loading 位置"),
            DocApiRow("placeholder", "String?", "locale.inputPlaceholder", "占位文本；默认读取 NativeLocale.Input"),
            DocApiRow("placement", "NativeAutoCompletePlacement", "BottomStart", "弹出位置，覆盖 Naive UI 的 12 个 placement"),
            DocApiRow("getShow", "((String) -> Boolean)?", "null", "根据输入值决定聚焦时是否显示菜单；未设置时输入值非空才显示"),
            DocApiRow("showEmpty", "Boolean", "false", "无选项时是否显示菜单"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem 或 Input 全局默认，最终默认 Medium"),
            DocApiRow("status", "NativeStatus?", "null", "显式值优先；null 时继承 FormItem 校验状态，最终默认 Default"),
            DocApiRow("zIndex", "Float", "0f", "菜单层级"),
            DocApiRow("menuMaxHeight", "Dp", "320.dp", "菜单最大高度"),
            DocApiRow("renderLabel", "Composable slot", "null", "自定义选项标签"),
            DocApiRow("renderOption", "Composable slot", "null", "自定义整组选项行；hover/disabled 外层状态仍由 AutoComplete 管理"),
            DocApiRow("empty / prefix / suffix", "Composable slot", "null", "空状态、前缀、后缀插槽"),
            DocApiRow("input", "Composable slot", "null", "自定义输入元素；需要调用 scope 的 handleInput / handleFocus / handleBlur / handleKeyDown"),
            DocApiRow("controller", "NativeAutoCompleteController?", "null", "focus / blur 实例方法"),
            DocApiRow("NativeAutoCompleteOption", "data class", "-", "选项模型：label、value、disabled"),
            DocApiRow("NativeAutoCompleteGroupOption", "data class", "-", "分组选项模型：key、label、children"),
            DocApiRow("NativeAutoCompleteInputScope", "data class", "-", "自定义输入 slot 参数：value、handleInput、handleFocus、handleBlur、handleKeyDown、size、status、disabled"),
            DocApiRow("DOM props", "-", "-", "Naive UI 的 inputProps/menuProps/scrollbarProps/to 属于 DOM/Teleport 能力，Compose 侧不照搬为主 API"),
        ),
        eventRows = listOf(
            DocApiRow("onSelect", "((String) -> Unit)?", "null", "选中选项时触发"),
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "焦点事件"),
            DocApiRow("controller.focus / blur", "() -> Unit", "-", "命令式聚焦或失焦输入框"),
        ),
    )

}

private fun autoCompleteCard(
    title: String,
    description: String,
    code: () -> String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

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

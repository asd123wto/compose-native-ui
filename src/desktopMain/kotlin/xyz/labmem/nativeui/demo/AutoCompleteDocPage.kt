package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeAutoComplete
import xyz.labmem.nativeui.components.NativeAutoCompleteEntry
import xyz.labmem.nativeui.components.NativeAutoCompleteGroupOption
import xyz.labmem.nativeui.components.NativeAutoCompleteOption
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeTextArea
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun AutoCompletePageAdvanced() {
    DocPageHeader(
        title = "自动填充 Auto Complete",
        subtitle = "用来做搜索提示或者类似的补全输入，文档页按 Naive UI auto-complete 的 zhCN demo 顺序组织。",
    )

    DocIntroSection(
        summary = "NativeAutoComplete 基于输入框和弹出菜单实现，使用受控 value / onValueChange 模式，并支持 Compose slot 形式的自定义输入和选项渲染。",
        notes = listOf(
            "默认显示逻辑与 Naive UI 一致：聚焦后，输入值非空时显示菜单；也可以通过 getShow 自定义显示条件。",
            "options 支持普通选项和分组选项；字符串选项在 Kotlin 中用 NativeAutoCompleteOption(value) 表达。",
            "DOM 相关的 to / inputProps / menuProps / scrollbarProps 没有直接照搬，Compose 里分别由 Popup、Modifier 和 slot 承担。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI auto-complete zhCN demo") {
        DocCardGrid {
            listOf(
                autoCompleteCard(
                    title = "基础用法",
                    description = "最基础的自动补全输入示例。",
                    code = {
                        """
                        var value by remember { mutableStateOf("") }

                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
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
                        placeholder = "邮箱",
                        clearable = true,
                    )
                },
                autoCompleteCard(
                    title = "尺寸",
                    description = "支持 small、medium 和 large 三种尺寸。",
                    code = {
                        """
                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            placeholder = "邮箱",
                            size = NativeSize.Small,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(value = value, onValueChange = { value = it.orEmpty() }, options = emailOptions(value), placeholder = "邮箱", size = NativeSize.Small)
                    NativeAutoComplete(value = value, onValueChange = { value = it.orEmpty() }, options = emailOptions(value), placeholder = "邮箱", size = NativeSize.Medium)
                    NativeAutoComplete(value = value, onValueChange = { value = it.orEmpty() }, options = emailOptions(value), placeholder = "邮箱", size = NativeSize.Large)
                },
                autoCompleteCard(
                    title = "成组",
                    description = "选项可以按提供方分组展示。",
                    code = {
                        """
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
                        placeholder = "邮箱",
                    )
                },
                autoCompleteCard(
                    title = "自定义输入元素",
                    description = "你可以替换 AutoComplete 默认的输入元素。",
                    code = {
                        """
                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            input = { scope ->
                                NativeTextArea(
                                    value = scope.value.orEmpty(),
                                    onValueChange = scope.handleInput,
                                    placeholder = "邮箱",
                                    autosize = true,
                                    minRows = 2,
                                    maxRows = 3,
                                    onFocus = scope.handleFocus,
                                    onBlur = scope.handleBlur,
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
                                placeholder = "邮箱",
                                autosize = true,
                                minRows = 2,
                                maxRows = 3,
                                onFocus = scope.handleFocus,
                                onBlur = scope.handleBlur,
                            )
                        },
                    )
                },
                autoCompleteCard(
                    title = "选择后的动作",
                    description = "在选中选项后清除内容，或者选中后直接 Blur。",
                    code = {
                        """
                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            clearAfterSelect = true,
                            placeholder = "选择后清空",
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
                        placeholder = "选择后清空",
                    )
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        blurAfterSelect = true,
                        placeholder = "选择后 Blur",
                    )
                },
                autoCompleteCard(
                    title = "是否显示菜单",
                    description = "你可以根据输入值来决定是否显示菜单。",
                    code = {
                        """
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
                        placeholder = "输入 a 显示菜单",
                        getShow = { it == "a" },
                    )
                },
                autoCompleteCard(
                    title = "自定义渲染",
                    description = "使用 render-label 自定义选项内容。",
                    code = {
                        """
                        NativeAutoComplete(
                            value = value,
                            onValueChange = { value = it.orEmpty() },
                            options = emailOptions(value),
                            placeholder = "邮箱",
                            renderLabel = { option, _ ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        placeholder = "邮箱",
                        renderLabel = { option, _ ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(option.label, color = NativeThemeDefaults.palette.text, fontSize = 13.sp)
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
                        """.trimIndent()
                    },
                ) {
                    NativeAutoComplete(value = "", onValueChange = {}, options = emptyList(), status = NativeStatus.Warning, placeholder = "")
                    NativeAutoComplete(value = "", onValueChange = {}, options = emptyList(), status = NativeStatus.Error, placeholder = "")
                },
                autoCompleteCard(
                    title = "追加模式",
                    description = "在选中选项后追加到输入框中，而不是直接覆盖，通常配合 getShow 使用。",
                    code = {
                        """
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
                        placeholder = "选择后覆盖",
                    )
                    NativeAutoComplete(
                        value = appendValue,
                        onValueChange = { appendValue = it.orEmpty() },
                        options = domainOptions(),
                        append = true,
                        getShow = { it.endsWith("@") },
                        placeholder = "配合 get-show 选择后追加",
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
            DocApiRow("options", "List<NativeAutoCompleteEntry>", "emptyList()", "普通选项或分组选项"),
            DocApiRow("append", "Boolean", "false", "选中后是否追加到输入框中"),
            DocApiRow("blurAfterSelect", "Boolean", "false", "选中后是否失焦"),
            DocApiRow("clearAfterSelect", "Boolean", "false", "选中后是否清空"),
            DocApiRow("bordered", "Boolean", "true", "是否显示输入框边框"),
            DocApiRow("clearable", "Boolean", "false", "是否支持清除"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用"),
            DocApiRow("loading", "Boolean", "false", "是否显示加载状态"),
            DocApiRow("placeholder", "String", "\"请输入\"", "占位文本"),
            DocApiRow("placement", "NativeAutoCompletePlacement", "BottomStart", "弹出位置，覆盖 Naive UI 的 12 个 placement"),
            DocApiRow("getShow", "((String) -> Boolean)?", "null", "根据输入值决定聚焦时是否显示菜单"),
            DocApiRow("showEmpty", "Boolean", "false", "无选项时是否显示菜单"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸"),
            DocApiRow("status", "NativeStatus", "Default", "验证状态"),
            DocApiRow("menuMaxHeight", "Dp", "320.dp", "菜单最大高度"),
            DocApiRow("renderLabel", "Composable slot", "null", "自定义选项标签"),
            DocApiRow("renderOption", "Composable slot", "null", "自定义整组选项行"),
            DocApiRow("empty / prefix / suffix", "Composable slot", "null", "空状态、前缀、后缀插槽"),
            DocApiRow("input", "Composable slot", "null", "自定义输入元素，对齐 Naive UI 默认插槽"),
            DocApiRow("controller", "NativeAutoCompleteController?", "null", "focus / blur 实例方法"),
        ),
        eventRows = listOf(
            DocApiRow("onSelect", "((String) -> Unit)?", "null", "选中选项时触发"),
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "焦点事件"),
        ),
    )

    DocSummarySection(
        summary = "AutoComplete 已接入数据录入组件线，后续 Form 可以直接复用它补齐邮箱、搜索提示等场景。",
        highlights = listOf(
            "已覆盖 Naive UI 的 9 个 zhCN demo：基础、尺寸、成组、自定义输入、选择后动作、显示条件、自定义渲染、验证状态、追加模式。",
            "这次顺手补齐了所有卡片的说明和示例代码，不再用 demo 文件名占位。",
            "Compose 侧额外保留了 slot 化输入能力，方便接入 TextArea 或其他自定义输入组件。",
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
            label = "谷歌",
            children = listOf(NativeAutoCompleteOption(prefix + "@gmail.com")),
        ),
        NativeAutoCompleteGroupOption(
            key = "netease",
            label = "网易",
            children = listOf(NativeAutoCompleteOption(prefix + "@163.com")),
        ),
        NativeAutoCompleteGroupOption(
            key = "tencent",
            label = "腾讯",
            children = listOf(NativeAutoCompleteOption(prefix + "@qq.com")),
        ),
    )
}

private fun domainOptions(): List<NativeAutoCompleteEntry> {
    return listOf("gmail.com", "163.com", "qq.com").map { NativeAutoCompleteOption(label = it, value = it) }
}

@Composable
private fun AutoCompleteEmailTag() {
    val palette = NativeThemeDefaults.palette
    Text(
        text = "Email",
        color = palette.info,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .background(palette.info.copy(alpha = if (palette.isDark) 0.22f else 0.1f), RoundedCornerShape(4.dp))
            .border(1.dp, palette.info.copy(alpha = 0.28f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

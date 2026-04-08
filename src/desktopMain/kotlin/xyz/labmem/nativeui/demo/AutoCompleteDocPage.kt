package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
        subtitle = "用来当搜索提示或者类似的东西。实现对齐 Naive UI AutoComplete 的输入建议、选项选择和自定义渲染能力。",
    )

    DocIntroSection(
        summary = "NativeAutoComplete 基于 NativeTextField 和弹出菜单实现，使用受控 value / onValueChange 模式，并支持 Compose slot 形式的自定义输入和自定义选项渲染。",
        notes = listOf(
            "默认展示逻辑与 Naive UI 一致：聚焦后，输入值非空才展示菜单；也可以用 getShow 自定义展示条件。",
            "options 支持普通选项和分组选项；字符串选项在 Kotlin 中用 NativeAutoCompleteOption(value) 表达。",
            "DOM 相关的 to / inputProps / menuProps / scrollbarProps 不直接照搬，Compose 中分别由 Popup、Modifier 和组件 slot 承担。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI auto-complete zhCN demo") {
        DocCardGrid {
            listOf(
                autoCompleteCard("基础用法", "basic.demo.vue", "NativeAutoComplete(value = value, options = emailOptions(value), clearable = true)") {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        placeholder = "邮箱",
                        clearable = true,
                    )
                },
                autoCompleteCard("尺寸", "size.demo.vue", "NativeAutoComplete(size = NativeSize.Small / Medium / Large)") {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(value = value, onValueChange = { value = it.orEmpty() }, options = emailOptions(value), placeholder = "邮箱", size = NativeSize.Small)
                    NativeAutoComplete(value = value, onValueChange = { value = it.orEmpty() }, options = emailOptions(value), placeholder = "邮箱", size = NativeSize.Medium)
                    NativeAutoComplete(value = value, onValueChange = { value = it.orEmpty() }, options = emailOptions(value), placeholder = "邮箱", size = NativeSize.Large)
                },
                autoCompleteCard("成组", "group.demo.vue", "NativeAutoComplete(options = groupedEmailOptions(value))") {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = groupedEmailOptions(value),
                        placeholder = "邮箱",
                    )
                },
                autoCompleteCard("自定义输入元素", "custom-input.demo.vue", "NativeAutoComplete(input = { scope -> NativeTextArea(...) })") {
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
                autoCompleteCard("选择后的动作", "after-select.demo.vue", "NativeAutoComplete(clearAfterSelect = true / blurAfterSelect = true)") {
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
                autoCompleteCard("是否显示菜单", "show-options-by-value.demo.vue", "NativeAutoComplete(getShow = { it == \"a\" })") {
                    var value by remember { mutableStateOf("") }
                    NativeAutoComplete(
                        value = value,
                        onValueChange = { value = it.orEmpty() },
                        options = emailOptions(value),
                        placeholder = "输入 a 显示菜单",
                        getShow = { it == "a" },
                    )
                },
                autoCompleteCard("自定义渲染", "customized-rendering.demo.vue", "NativeAutoComplete(renderLabel = { option, _ -> ... })") {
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
                autoCompleteCard("验证状态", "status.demo.vue", "NativeAutoComplete(status = NativeStatus.Warning / Error)") {
                    NativeAutoComplete(value = "", onValueChange = {}, options = emptyList(), status = NativeStatus.Warning, placeholder = "")
                    NativeAutoComplete(value = "", onValueChange = {}, options = emptyList(), status = NativeStatus.Error, placeholder = "")
                },
                autoCompleteCard("追加模式", "append.demo.vue", "NativeAutoComplete(append = true, getShow = { it.endsWith(\"@\") })") {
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
            DocApiRow("loading", "Boolean", "false", "是否展示加载状态"),
            DocApiRow("placeholder", "String", "\"请输入\"", "占位文本"),
            DocApiRow("placement", "NativeAutoCompletePlacement", "BottomStart", "弹出位置，覆盖 Naive UI 的 12 个 placement"),
            DocApiRow("getShow", "((String) -> Boolean)?", "null", "根据输入值决定聚焦时是否展示菜单"),
            DocApiRow("showEmpty", "Boolean", "false", "无选项时是否展示菜单"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸；Tiny 是 Compose 侧扩展"),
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
            "已覆盖 Naive UI 的 9 个 zhCN demo：基础、尺寸、成组、自定义输入、选择后动作、展示条件、自定义渲染、验证状态、追加模式。",
            "Compose 侧额外支持 NativeAutoCompleteController 和 slot 化输入，便于接入 TextArea 或其它自定义输入组件。",
            "DOM 属性类 API 没有照搬，已在说明中标注为使用 Modifier / Popup / slot 替代。",
        ),
    )
}

private fun autoCompleteCard(
    title: String,
    description: String,
    code: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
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

package xyz.labmme.nativeui.demo

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import xyz.labmme.nativeui.components.NativeInputPreviewState
import xyz.labmme.nativeui.components.NativeInputType
import xyz.labmme.nativeui.components.NativeSection
import xyz.labmme.nativeui.components.NativeTextArea
import xyz.labmme.nativeui.components.NativeTextField
import xyz.labmme.nativeui.core.NativeFieldSlots
import xyz.labmme.nativeui.core.NativeSize
import xyz.labmme.nativeui.core.NativeStatus
import xyz.labmme.nativeui.theme.NativeThemeDefaults

@Composable
fun InputPageAdvanced() {
    var text by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var trim by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var limited by remember { mutableStateOf("") }
    var counted by remember { mutableStateOf("") }
    var fixedArea by remember { mutableStateOf("") }
    var autoArea by remember { mutableStateOf("") }
    var successText by remember { mutableStateOf("") }
    var warningText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("18800001111") }
    var loadingText by remember { mutableStateOf("加载中") }
    var enterCount by remember { mutableIntStateOf(0) }

    DocPageHeader(
        title = "输入框 Input",
        subtitle = "输入框用于收集用户输入。",
    )

    DocIntroSection(
        summary = "Input 负责文本类信息录入，覆盖搜索、校验、多行编辑、密码输入等常见场景。",
        notes = listOf(
            "短文本建议使用 Text/Search/Number，长文本建议使用 Textarea。",
            "状态色用于反馈校验结果，视觉优先级遵循 disabled > focused > status > hover > default。",
            "规则限制场景可通过 allowInput、maxLength、countFormatter 组合实现。",
        ),
    )

    NativeSection(title = "演示", subtitle = "每个卡片对应一组典型用法，可在右上角查看代码") {
        DocCardGrid(
            cards = listOf(
                DocDemoCardSpec(
                    title = "基础类型",
                    description = "展示 Text、Search、Number、Trim 四类输入行为。",
                    code = """
                        NativeTextField(
                            value = text,
                            onValueChange = { text = it },
                            type = NativeInputType.Text
                        )
                        NativeTextField(
                            value = search,
                            onValueChange = { search = it },
                            type = NativeInputType.Search
                        )
                        NativeTextField(
                            value = number,
                            onValueChange = { number = it },
                            type = NativeInputType.Number
                        )
                    """.trimIndent(),
                ) {
                    NativeTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = "文本输入",
                        clearable = true,
                    )
                    NativeTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = "搜索输入",
                        type = NativeInputType.Search,
                        clearable = true,
                    )
                    NativeTextField(
                        value = number,
                        onValueChange = { number = it },
                        placeholder = "数字输入",
                        type = NativeInputType.Number,
                        clearable = true,
                    )
                    NativeTextField(
                        value = trim,
                        onValueChange = { trim = it },
                        placeholder = "自动去首尾空格",
                        type = NativeInputType.Trim,
                        clearable = true,
                    )
                },
                DocDemoCardSpec(
                    title = "密码输入",
                    description = "展示密码模式及眼睛开关控制。",
                    code = """
                        NativeTextField(
                            value = password,
                            onValueChange = { password = it },
                            type = NativeInputType.Password,
                            clearable = true
                        )
                        NativeTextField(
                            value = password,
                            onValueChange = { password = it },
                            type = NativeInputType.Password,
                            showPasswordToggle = false
                        )
                    """.trimIndent(),
                ) {
                    NativeTextField(
                        value = password,
                        onValueChange = { password = it },
                        type = NativeInputType.Password,
                        placeholder = "密码输入",
                        clearable = true,
                    )
                    NativeTextField(
                        value = password,
                        onValueChange = { password = it },
                        type = NativeInputType.Password,
                        placeholder = "隐藏眼睛开关",
                        showPasswordToggle = false,
                    )
                },
                DocDemoCardSpec(
                    title = "尺寸与状态",
                    description = "展示 size、status、round 与预览态，方便做文档状态对照。",
                    code = """
                        NativeTextField(
                            value = successText,
                            onValueChange = { successText = it },
                            size = NativeSize.Small,
                            status = NativeStatus.Success,
                            round = true,
                            previewState = NativeInputPreviewState.Hover
                        )
                    """.trimIndent(),
                ) {
                    NativeTextField(
                        value = successText,
                        onValueChange = { successText = it },
                        placeholder = "小尺寸 + 成功",
                        size = NativeSize.Small,
                        status = NativeStatus.Success,
                        round = true,
                        previewState = NativeInputPreviewState.Hover,
                    )
                    NativeTextField(
                        value = warningText,
                        onValueChange = { warningText = it },
                        placeholder = "中尺寸 + 警告",
                        status = NativeStatus.Warning,
                        previewState = NativeInputPreviewState.Hover,
                    )
                    NativeTextField(
                        value = errorText,
                        onValueChange = { errorText = it },
                        placeholder = "大尺寸 + 错误",
                        size = NativeSize.Large,
                        status = NativeStatus.Error,
                        previewState = NativeInputPreviewState.Hover,
                    )
                },
                DocDemoCardSpec(
                    title = "禁用与只读",
                    description = "展示 disabled、readOnly、loading 三种非编辑态行为。",
                    code = """
                        NativeTextField(value = "disabled", onValueChange = {}, disabled = true)
                        NativeTextField(value = "read only", onValueChange = {}, readOnly = true)
                        NativeTextField(
                            value = loadingText,
                            onValueChange = { loadingText = it },
                            loading = true
                        )
                    """.trimIndent(),
                ) {
                    NativeTextField(value = "禁用", onValueChange = {}, disabled = true)
                    NativeTextField(value = "只读", onValueChange = {}, readOnly = true)
                    NativeTextField(value = loadingText, onValueChange = { loadingText = it }, loading = true)
                },
                DocDemoCardSpec(
                    title = "前后插槽",
                    description = "展示 prefix/suffix 插槽和 clearable 的组合用法。",
                    code = """
                        NativeTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            clearable = true,
                            slots = NativeFieldSlots(
                                prefix = { Text("+86") },
                                suffix = { Text("手机号") }
                            )
                        )
                    """.trimIndent(),
                ) {
                    NativeTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        clearable = true,
                        slots = NativeFieldSlots(
                            prefix = { Text("+86", color = NativeThemeDefaults.palette.textMuted) },
                            suffix = { Text("手机号", color = NativeThemeDefaults.palette.textMuted) },
                        ),
                    )
                },
                DocDemoCardSpec(
                    title = "输入约束与回车事件",
                    description = "展示 allowInput 限制规则和 onEnter 回调。",
                    code = """
                        NativeTextField(
                            value = limited,
                            onValueChange = { limited = it },
                            allowInput = { next ->
                                next.all { it.isLetter() || it.isWhitespace() }
                            },
                            onEnter = { enterCount += 1 }
                        )
                    """.trimIndent(),
                ) {
                    NativeTextField(
                        value = limited,
                        onValueChange = { limited = it },
                        placeholder = "仅允许字母和空格",
                        clearable = true,
                        allowInput = { next -> next.all { it.isLetter() || it.isWhitespace() } },
                        onEnter = { enterCount += 1 },
                        slots = NativeFieldSlots(
                            suffix = {
                                Text(
                                    text = "回车：$enterCount",
                                    color = NativeThemeDefaults.palette.textMuted,
                                    fontSize = 12.sp,
                                )
                            },
                        ),
                    )
                },
                DocDemoCardSpec(
                    title = "字数统计",
                    description = "展示 showCount、maxLength 与自定义计数格式。",
                    code = """
                        NativeTextField(
                            value = counted,
                            onValueChange = { counted = it },
                            showCount = true,
                            maxLength = 40,
                            countFormatter = { current, max ->
                                if (max == null) "${'$'}current 字"
                                else "${'$'}current / ${'$'}max 字"
                            }
                        )
                    """.trimIndent(),
                ) {
                    NativeTextField(
                        value = counted,
                        onValueChange = { counted = it },
                        placeholder = "计数格式化",
                        showCount = true,
                        maxLength = 40,
                        clearable = true,
                        countFormatter = { current, max ->
                            if (max == null) "$current 字"
                            else "$current / $max 字"
                        },
                    )
                },
                DocDemoCardSpec(
                    title = "多行输入",
                    description = "展示固定行数与自动高度两种 Textarea 模式。",
                    code = """
                        NativeTextArea(
                            value = fixedArea,
                            onValueChange = { fixedArea = it },
                            rows = 4,
                            showCount = true
                        )
                        NativeTextArea(
                            value = autoArea,
                            onValueChange = { autoArea = it },
                            autosize = true,
                            minRows = 2,
                            maxRows = 6,
                            showCount = true
                        )
                    """.trimIndent(),
                ) {
                    NativeTextArea(
                        value = fixedArea,
                        onValueChange = { fixedArea = it },
                        placeholder = "固定行数（rows = 4）",
                        rows = 4,
                        showCount = true,
                    )
                    NativeTextArea(
                        value = autoArea,
                        onValueChange = { autoArea = it },
                        placeholder = "自适应高度（minRows = 2, maxRows = 6）",
                        autosize = true,
                        minRows = 2,
                        maxRows = 6,
                        showCount = true,
                    )
                },
            ),
        )
    }

    DocApiSection(
        title = "NativeTextField API",
        rows = listOf(
            DocApiRow("value", "String", "-", "输入值"),
            DocApiRow("onValueChange", "(String) -> Unit", "-", "输入变化回调"),
            DocApiRow("placeholder", "String", "\"\"", "占位文本"),
            DocApiRow("type", "NativeInputType", "Text", "输入类型"),
            DocApiRow("password", "Boolean", "false", "兼容旧参数，true 时等同 Password"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸（Small/Medium/Large）"),
            DocApiRow("status", "NativeStatus", "Default", "状态（Success/Warning/Error）"),
            DocApiRow("disabled / readOnly", "Boolean", "false", "禁用与只读"),
            DocApiRow("round", "Boolean", "false", "胶囊圆角"),
            DocApiRow("clearable", "Boolean", "false", "是否显示清空按钮"),
            DocApiRow("loading", "Boolean", "false", "尾部加载动画"),
            DocApiRow("showCount", "Boolean", "false", "显示字数计数"),
            DocApiRow("maxLength", "Int?", "null", "最大输入长度"),
            DocApiRow("allowInput", "((String) -> Boolean)?", "null", "输入前校验"),
            DocApiRow("countFormatter", "((Int, Int?) -> String)?", "null", "计数字符串格式化"),
            DocApiRow("singleLine", "Boolean", "true", "单行模式"),
            DocApiRow("rows", "Int", "3", "多行固定行数"),
            DocApiRow("autosize", "Boolean", "false", "多行自动高度"),
            DocApiRow("minRows / maxRows", "Int", "3 / 6", "自动高度上下界"),
            DocApiRow("previewState", "NativeInputPreviewState?", "null", "文档预览态"),
            DocApiRow("slots", "NativeFieldSlots", "NativeFieldSlots()", "前后插槽"),
            DocApiRow("showPasswordToggle", "Boolean", "true", "密码眼睛开关"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onEnter", "(() -> Unit)?", "null", "按下 Enter 回调"),
        ),
    )

    DocApiSection(
        title = "NativeTextArea API",
        rows = listOf(
            DocApiRow("value", "String", "-", "输入值"),
            DocApiRow("onValueChange", "(String) -> Unit", "-", "输入变化回调"),
            DocApiRow("rows", "Int", "3", "固定行数"),
            DocApiRow("autosize", "Boolean", "false", "自动高度"),
            DocApiRow("minRows / maxRows", "Int", "3 / 6", "自动高度上下界"),
            DocApiRow("showCount", "Boolean", "false", "显示计数"),
            DocApiRow("maxLength", "Int?", "null", "最大长度"),
            DocApiRow("其他参数", "同 NativeTextField", "-", "其余参数行为一致"),
        ),
        eventRows = listOf(
            DocApiRow("onEnter", "(() -> Unit)?", "null", "按下 Enter 回调"),
        ),
    )
}

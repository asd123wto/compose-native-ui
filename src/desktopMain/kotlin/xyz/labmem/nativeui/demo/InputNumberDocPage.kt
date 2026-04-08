package xyz.labmem.nativeui.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.input_number_arrow_down_circle
import try_compose_desktop.generated.resources.input_number_arrow_up_circle
import xyz.labmem.nativeui.components.NativeInputNumber
import xyz.labmem.nativeui.components.NativeInputNumberButtonPlacement
import xyz.labmem.nativeui.components.NativeInputNumberKeyboard
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import java.text.NumberFormat
import java.util.Locale

@Composable
fun InputNumberPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "数字输入 Input Number",
        subtitle = "输入数字就用它，文档页按 Naive UI input-number 的 zhCN demo 顺序组织。",
    )

    DocIntroSection(
        summary = "NativeInputNumber 是独立的数据录入组件，不再作为 Input 页面里的补充示例。它基于受控输入实现，并额外处理数字解析、格式化、步进、边界、精度与键盘交互。",
        notes = listOf(
            "主 API 使用 Double? 对齐 Naive UI 的 number | null，同时保留 Int? 重载兼容现有场景。",
            "parse / format / precision 会像 Naive UI 一样让 updateValueOnInput 在输入过程中失效，直到 blur 或 Enter 再提交。",
            "buttonPlacement 支持 Right 和 Both；prefix / suffix / addIcon / minusIcon 都支持 Compose slot。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI input-number zhCN demo") {
        DocCardGrid {
            listOf(
                inputNumberCard(
                    title = "基础用法",
                    description = "最基础的数字输入示例。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            clearable = true,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, clearable = true)
                },
                inputNumberCard(
                    title = "禁用",
                    description = "可以通过外部开关控制禁用状态。",
                    code = {
                        """
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
                            NativeInputNumber(
                                value = value,
                                onValueChange = { value = it },
                                disabled = disabled,
                            )
                        }
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    var disabled by remember { mutableStateOf(true) }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
                        NativeInputNumber(value = value, onValueChange = { value = it }, disabled = disabled)
                    }
                },
                inputNumberCard(
                    title = "自定义解析",
                    description = "你可以使用 parse 和 format 自定义解析与展示内容，例如增加千位分隔符。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value1,
                            onValueChange = { value1 = it },
                            parse = ::parseCommaNumber,
                            format = ::formatCommaNumber,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value1 by remember { mutableStateOf<Double?>(1075.0) }
                    var value2 by remember { mutableStateOf<Double?>(1075.0) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeInputNumber(value = value1, onValueChange = { value1 = it }, parse = ::parseCommaNumber, format = ::formatCommaNumber)
                        NativeInputNumber(value = value2, onValueChange = { value2 = it }, parse = ::parseCurrencyNumber, format = ::formatCurrencyNumber)
                    }
                },
                inputNumberCard(
                    title = "精度",
                    description = "设置 precision 可以控制数值精度。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            clearable = true,
                            precision = 2,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value1 by remember { mutableStateOf<Double?>(null) }
                    var value2 by remember { mutableStateOf<Double?>(null) }
                    NativeInputNumber(value = value1, onValueChange = { value1 = it }, clearable = true, precision = 2)
                    NativeInputNumber(value = value2, onValueChange = { value2 = it }, clearable = true, precision = 0)
                },
                inputNumberCard(
                    title = "事件",
                    description = "展示 update:value、focus 和 blur 事件。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = {
                                value = it
                                pushInputNumberMessage(onPushMessage, "update:value(${'$'}{formatDemoNumber(it)}")
                            },
                            onFocus = { pushInputNumberMessage(onPushMessage, "focus") },
                            onBlur = { pushInputNumberMessage(onPushMessage, "blur") },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(
                        value = value,
                        onValueChange = {
                            value = it
                            pushInputNumberMessage(onPushMessage, "update:value(${formatDemoNumber(it)})")
                        },
                        onFocus = { pushInputNumberMessage(onPushMessage, "focus") },
                        onBlur = { pushInputNumberMessage(onPushMessage, "blur") },
                    )
                },
                inputNumberCard(
                    title = "前缀 & 后缀",
                    description = "在前缀和后缀区域添加内容。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            prefix = { InputNumberAffix("￥") },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, prefix = { InputNumberAffix("￥") })
                    NativeInputNumber(value = value, onValueChange = { value = it }, suffix = { InputNumberAffix("%") })
                    NativeInputNumber(value = value, onValueChange = { value = it }, showButton = false, suffix = { InputNumberAffix("%") })
                },
                inputNumberCard(
                    title = "按钮位置",
                    description = "按钮可以被放在两侧。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            buttonPlacement = NativeInputNumberButtonPlacement.Both,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, buttonPlacement = NativeInputNumberButtonPlacement.Both)
                    NativeInputNumber(value = value, onValueChange = { value = it }, buttonPlacement = NativeInputNumberButtonPlacement.Both, prefix = { InputNumberAffix("$") })
                    NativeInputNumber(value = value, onValueChange = { value = it }, buttonPlacement = NativeInputNumberButtonPlacement.Both, suffix = { InputNumberAffix("喔") })
                },
                inputNumberCard(
                    title = "加载状态",
                    description = "加载状态可以和开关组合使用。",
                    code = {
                        """
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NativeSwitch(value = loading, onValueChange = { loading = it as Boolean })
                            NativeInputNumber(
                                value = value,
                                onValueChange = { value = it },
                                clearable = true,
                                loading = loading,
                            )
                        }
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(null) }
                    var loading by remember { mutableStateOf(true) }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        NativeSwitch(value = loading, onValueChange = { loading = it as Boolean })
                        NativeInputNumber(value = value, onValueChange = { value = it }, modifier = Modifier.weight(1f), clearable = true, loading = loading)
                    }
                },
                inputNumberCard(
                    title = "最小值 & 最大值",
                    description = "你可以设定最小值和最大值。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            placeholder = "最小值",
                            min = -3.0,
                            max = 5.0,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(null) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = "最小值", min = -3.0, max = 5.0)
                    NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = "最大值", min = -5.0, max = 3.0)
                },
                inputNumberCard(
                    title = "尺寸",
                    description = "支持 tiny、small、medium 和 large 四种尺寸。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            size = NativeSize.Tiny,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Tiny)
                    NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Small)
                    NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Medium)
                    NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Large)
                },
                inputNumberCard(
                    title = "间隔",
                    description = "通过 step 控制每次增减的步长。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            step = 2.0,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, step = 2.0)
                },
                inputNumberCard(
                    title = "自定义验证",
                    description = "你可以通过 validator 自定义数值是否合法。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            validator = { it > 0 },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, validator = { it > 0 })
                    Text("仅允许大于 0 的值，非法时输入内容会进入错误态。", color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
                },
                inputNumberCard(
                    title = "隐藏按钮",
                    description = "使用 showButton 控制是否显示按钮。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            showButton = showButton,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    var showButton by remember { mutableStateOf(true) }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        NativeSwitch(value = showButton, onValueChange = { showButton = it as Boolean })
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            modifier = Modifier.width(if (showButton) 220.dp else 180.dp),
                            showButton = showButton,
                        )
                    }
                },
                inputNumberCard(
                    title = "禁用键盘上下",
                    description = "设定 keyboard 来禁用键盘上下键。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            keyboard = NativeInputNumberKeyboard(arrowUp = false, arrowDown = false),
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(null) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, keyboard = NativeInputNumberKeyboard(arrowUp = false, arrowDown = false))
                },
                inputNumberCard(
                    title = "改变值的时机",
                    description = "把 updateValueOnInput 设为 false，则在输入过程中不会立即改变值。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            updateValueOnInput = false,
                            min = 20.0,
                            max = 50.0,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(35.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, updateValueOnInput = false, placeholder = "", min = 20.0, max = 50.0)
                    NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = "", min = 20.0, max = 50.0)
                    Text(formatDemoNumber(value), color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
                },
                inputNumberCard(
                    title = "验证状态",
                    description = "输入的验证状态可以脱离表单使用。",
                    code = {
                        """
                        NativeInputNumber(
                            value = warning,
                            onValueChange = { warning = it },
                            status = NativeStatus.Warning,
                            placeholder = "",
                        )
                        """.trimIndent()
                    },
                ) {
                    var warning by remember { mutableStateOf<Double?>(null) }
                    var error by remember { mutableStateOf<Double?>(null) }
                    NativeInputNumber(value = warning, onValueChange = { warning = it }, status = NativeStatus.Warning, placeholder = "")
                    NativeInputNumber(value = error, onValueChange = { error = it }, status = NativeStatus.Error, placeholder = "")
                },
                inputNumberCard(
                    title = "自定义图标",
                    description = "使用自定义插槽替换默认加减图标。",
                    code = {
                        """
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            minusIcon = { InputNumberSvgIcon(Res.drawable.input_number_arrow_down_circle) },
                            addIcon = { InputNumberSvgIcon(Res.drawable.input_number_arrow_up_circle) },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(
                        value = value,
                        onValueChange = { value = it },
                        minusIcon = { InputNumberSvgIcon(Res.drawable.input_number_arrow_down_circle) },
                        addIcon = { InputNumberSvgIcon(Res.drawable.input_number_arrow_up_circle) },
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeInputNumber API",
        rows = listOf(
            DocApiRow("value", "Double?", "-", "受控值；null 表示空值"),
            DocApiRow("onValueChange", "(Double?) -> Unit", "-", "值变化回调"),
            DocApiRow("autofocus", "Boolean", "false", "首次挂载后自动聚焦"),
            DocApiRow("placeholder", "String", "\"请输入\"", "占位文本"),
            DocApiRow("bordered", "Boolean", "true", "是否显示边框"),
            DocApiRow("min / max", "Double?", "null", "最小值与最大值"),
            DocApiRow("step", "Double", "1.0", "每次改变步数，可为小数"),
            DocApiRow("precision", "Int?", "null", "保留精度；设定后输入中不立即提交"),
            DocApiRow("parse / format", "函数", "null", "自定义解析和显示；设定后输入中不立即提交"),
            DocApiRow("validator", "((Double) -> Boolean)?", "null", "自定义数值合法性校验"),
            DocApiRow("updateValueOnInput", "Boolean", "true", "输入过程中值合法时是否立即提交"),
            DocApiRow("keyboard", "NativeInputNumberKeyboard", "全部启用", "是否允许方向键上下调整"),
            DocApiRow("showButton", "Boolean", "true", "是否显示加减按钮"),
            DocApiRow("buttonPlacement", "NativeInputNumberButtonPlacement", "Right", "按钮位置：Right / Both"),
            DocApiRow("clearable / loading", "Boolean", "false", "清空按钮和加载态"),
            DocApiRow("disabled / readOnly", "Boolean", "false", "禁用与只读"),
            DocApiRow("round", "Boolean", "false", "圆角输入框"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸：Tiny / Small / Medium / Large"),
            DocApiRow("status", "NativeStatus", "Default", "验证状态"),
            DocApiRow("prefix / suffix", "Composable slot", "null", "前后缀插槽"),
            DocApiRow("addIcon / minusIcon", "Composable slot", "null", "自定义加减图标"),
            DocApiRow("controller", "NativeInputController?", "null", "focus / blur / select 等实例操作"),
            DocApiRow("Int? 重载", "value: Int?", "-", "兼容已有整型输入场景"),
            DocApiRow("未搬运项", "defaultValue / inputProps", "-", "Compose 以受控状态和 Modifier 为主，不照搬 DOM 非受控属性"),
        ),
        eventRows = listOf(
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "焦点事件"),
            DocApiRow("onClear", "(() -> Unit)?", "null", "点击清空按钮回调"),
        ),
    )

    DocSummarySection(
        summary = "InputNumber 已从 Input 的补充示例升级为独立数据录入组件。",
        highlights = listOf(
            "卡片说明和示例代码已全部补齐，不再用 demo 文件名或一行占位代码代替。",
            "主线能力已经覆盖 Naive UI demo：解析格式化、精度、边界、步进、按钮位置、加载、状态、自定义图标等。",
            "后续 Form 页面可以直接复用这个独立组件，不需要再用文本输入临时代替。",
        ),
    )
}

private fun inputNumberCard(
    title: String,
    description: String,
    code: () -> String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

@Composable
private fun InputNumberAffix(text: String) {
    Text(
        text = text,
        color = NativeThemeDefaults.palette.textMuted,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun InputNumberSvgIcon(resource: DrawableResource) {
    Image(
        painter = painterResource(resource),
        contentDescription = null,
        modifier = Modifier.size(16.dp),
    )
}

private fun pushInputNumberMessage(onPushMessage: ((NativeMessageItem) -> Unit)?, content: String) {
    onPushMessage?.invoke(NativeMessageItem(0L, content, type = NativeMessageType.Info))
}

private fun parseCommaNumber(input: String): Double? {
    val nums = input.replace(",", "").trim()
    return when {
        nums.isEmpty() -> null
        Regex("^\\d+(\\.(\\d+)?)?$").matches(nums) -> nums.toDouble()
        else -> Double.NaN
    }
}

private fun formatCommaNumber(value: Double?): String {
    if (value == null) return ""
    return NumberFormat.getNumberInstance(Locale.US).format(value)
}

private fun parseCurrencyNumber(input: String): Double? {
    val nums = input.replace(",", "").replace("楼", "").trim()
    return when {
        nums.isEmpty() -> null
        Regex("^\\d+(\\.(\\d+)?)?$").matches(nums) -> nums.toDouble()
        else -> Double.NaN
    }
}

private fun formatCurrencyNumber(value: Double?): String {
    if (value == null) return ""
    return "${NumberFormat.getNumberInstance(Locale.US).format(value)} 楼"
}

private fun formatDemoNumber(value: Double?): String {
    if (value == null) return "null"
    val longValue = value.toLong()
    return if (value == longValue.toDouble()) longValue.toString() else value.toString()
}

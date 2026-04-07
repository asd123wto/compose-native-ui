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
        subtitle = "输入数字就用它。实现对齐 Naive UI InputNumber 的核心 API、按钮布局、解析格式化和校验行为。",
    )

    DocIntroSection(
        summary = "NativeInputNumber 是独立的数据录入组件，不再作为 Input 页面的补充示例。它基于 NativeTextField 的受控输入能力实现，并额外处理数字解析、格式化、步进、边界、精度与键盘交互。",
        notes = listOf(
            "主 API 使用 Double? 对齐 Naive UI 的 number | null；保留 Int? 重载以兼容已有 Form demo。",
            "parse / format / precision 会和 Naive UI 一样让 updateValueOnInput 在输入过程中失效，直到 blur 或 Enter 再提交。",
            "buttonPlacement 支持 Right 与 Both；prefix / suffix / addIcon / minusIcon 都支持 Compose slot。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI input-number zhCN demo") {
        DocCardGrid {
            listOf(
                inputNumberCard("基础用法", "basic.demo.vue", "NativeInputNumber(value = value, onValueChange = { value = it }, clearable = true)") {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, clearable = true)
                },
                inputNumberCard("禁用", "disabled.demo.vue", "NativeInputNumber(value = value, onValueChange = { value = it }, disabled = disabled)") {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    var disabled by remember { mutableStateOf(true) }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
                        NativeInputNumber(value = value, onValueChange = { value = it }, disabled = disabled)
                    }
                },
                inputNumberCard("自定义解析", "parse.demo.vue", "NativeInputNumber(value = value, onValueChange = { value = it }, parse = ..., format = ...)") {
                    var value1 by remember { mutableStateOf<Double?>(1075.0) }
                    var value2 by remember { mutableStateOf<Double?>(1075.0) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeInputNumber(
                            value = value1,
                            onValueChange = { value1 = it },
                            parse = ::parseCommaNumber,
                            format = ::formatCommaNumber,
                        )
                        NativeInputNumber(
                            value = value2,
                            onValueChange = { value2 = it },
                            parse = ::parseCurrencyNumber,
                            format = ::formatCurrencyNumber,
                        )
                    }
                },
                inputNumberCard("精度", "precision.demo.vue", "NativeInputNumber(value = value, onValueChange = { value = it }, precision = 2)") {
                    var value1 by remember { mutableStateOf<Double?>(null) }
                    var value2 by remember { mutableStateOf<Double?>(null) }
                    NativeInputNumber(value = value1, onValueChange = { value1 = it }, clearable = true, precision = 2)
                    NativeInputNumber(value = value2, onValueChange = { value2 = it }, clearable = true, precision = 0)
                },
                inputNumberCard("事件", "event.demo.vue", "NativeInputNumber(onValueChange = { message.info(\"update:value(\$it)\") })") {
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
                inputNumberCard("前缀 & 后缀", "icon.demo.vue", "NativeInputNumber(prefix = { Text(\"￥\") }, suffix = { Text(\"%\") })") {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, prefix = { InputNumberAffix("￥") })
                    NativeInputNumber(value = value, onValueChange = { value = it }, suffix = { InputNumberAffix("%") })
                    NativeInputNumber(value = value, onValueChange = { value = it }, showButton = false, suffix = { InputNumberAffix("%") })
                },
                inputNumberCard("按钮位置", "button-placement.demo.vue", "NativeInputNumber(buttonPlacement = NativeInputNumberButtonPlacement.Both)") {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, buttonPlacement = NativeInputNumberButtonPlacement.Both)
                    NativeInputNumber(value = value, onValueChange = { value = it }, buttonPlacement = NativeInputNumberButtonPlacement.Both, prefix = { InputNumberAffix("\$") })
                    NativeInputNumber(value = value, onValueChange = { value = it }, buttonPlacement = NativeInputNumberButtonPlacement.Both, suffix = { InputNumberAffix("฿") })
                },
                inputNumberCard("加载状态", "loading.demo.vue", "NativeInputNumber(clearable = true, loading = loading)") {
                    var value by remember { mutableStateOf<Double?>(null) }
                    var loading by remember { mutableStateOf(true) }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        NativeSwitch(value = loading, onValueChange = { loading = it as Boolean })
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            modifier = Modifier.width(220.dp),
                            clearable = true,
                            loading = loading,
                        )
                    }
                },
                inputNumberCard("最小值 & 最大值", "min-max.demo.vue", "NativeInputNumber(min = -3.0, max = 5.0)") {
                    var value by remember { mutableStateOf<Double?>(null) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = "最小值", min = -3.0, max = 5.0)
                    NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = "最大值", min = -5.0, max = 3.0)
                },
                inputNumberCard("尺寸", "size.demo.vue", "NativeInputNumber(size = NativeSize.Tiny / Small / Medium / Large)") {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Tiny)
                    NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Small)
                    NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Medium)
                    NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Large)
                },
                inputNumberCard("间隔", "step.demo.vue", "NativeInputNumber(step = 2.0)") {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, step = 2.0)
                },
                inputNumberCard("自定义验证", "validator.demo.vue", "NativeInputNumber(validator = { it > 0 })") {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, validator = { it > 0 })
                    Text("仅允许大于 0 的值，非法时输入内容会进入错误态。", color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
                },
                inputNumberCard("隐藏按钮", "show-button.demo.vue", "NativeInputNumber(showButton = showButton)") {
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
                inputNumberCard("禁用键盘上下", "disable-keyboard.demo.vue", "NativeInputNumber(keyboard = NativeInputNumberKeyboard(arrowUp = false, arrowDown = false))") {
                    var value by remember { mutableStateOf<Double?>(null) }
                    NativeInputNumber(
                        value = value,
                        onValueChange = { value = it },
                        keyboard = NativeInputNumberKeyboard(arrowUp = false, arrowDown = false),
                    )
                },
                inputNumberCard("改变值的时机", "change-timing.demo.vue", "NativeInputNumber(updateValueOnInput = false, min = 20.0, max = 50.0)") {
                    var value by remember { mutableStateOf<Double?>(35.0) }
                    NativeInputNumber(value = value, onValueChange = { value = it }, updateValueOnInput = false, placeholder = "", min = 20.0, max = 50.0)
                    NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = "", min = 20.0, max = 50.0)
                    Text(formatDemoNumber(value), color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
                },
                inputNumberCard("验证状态", "status.demo.vue", "NativeInputNumber(status = NativeStatus.Warning / Error)") {
                    var warning by remember { mutableStateOf<Double?>(null) }
                    var error by remember { mutableStateOf<Double?>(null) }
                    NativeInputNumber(value = warning, onValueChange = { warning = it }, status = NativeStatus.Warning, placeholder = "")
                    NativeInputNumber(value = error, onValueChange = { error = it }, status = NativeStatus.Error, placeholder = "")
                },
                inputNumberCard("自定义图标", "custom-icon.demo.vue", "NativeInputNumber(minusIcon = { ... }, addIcon = { ... })") {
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
            DocApiRow("status", "NativeStatus", "Default", "验证状态：Success / Warning / Error"),
            DocApiRow("prefix / suffix", "Composable slot", "null", "前后缀插槽"),
            DocApiRow("addIcon / minusIcon", "Composable slot", "null", "自定义加减图标"),
            DocApiRow("controller", "NativeInputController?", "null", "focus / blur / select 等实例操作"),
            DocApiRow("Int? 重载", "value: Int?", "-", "兼容已有整型输入场景"),
            DocApiRow("未搬运项", "defaultValue / inputProps", "-", "Compose 以受控状态和 Modifier 为主，不照搬 DOM 非受控/原生属性"),
        ),
        eventRows = listOf(
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "焦点事件"),
            DocApiRow("onClear", "(() -> Unit)?", "null", "点击清空按钮回调"),
        ),
    )

    DocSummarySection(
        summary = "InputNumber 已从 Input 的补充示例升级为独立数据录入组件。",
        highlights = listOf(
            "核心 API 对齐 Naive UI，并补了 Compose slot 形式的 prefix / suffix / addIcon / minusIcon。",
            "精度、解析格式化、边界与自定义 validator 会共同决定按钮可用性和输入错误态。",
            "Form 页面后续可以直接使用这个独立组件替换占位。",
        ),
    )
}

private fun inputNumberCard(
    title: String,
    description: String,
    code: String,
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
    val nums = input.replace(",", "").replace("¥", "").trim()
    return when {
        nums.isEmpty() -> null
        Regex("^\\d+(\\.(\\d+)?)?$").matches(nums) -> nums.toDouble()
        else -> Double.NaN
    }
}

private fun formatCurrencyNumber(value: Double?): String {
    if (value == null) return ""
    return "${NumberFormat.getNumberInstance(Locale.US).format(value)} ¥"
}

private fun formatDemoNumber(value: Double?): String {
    if (value == null) return "null"
    val longValue = value.toLong()
    return if (value == longValue.toDouble()) longValue.toString() else value.toString()
}

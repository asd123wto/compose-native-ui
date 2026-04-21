package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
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
import java.text.NumberFormat
import java.util.Locale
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

@Composable
fun InputNumberPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "数字输入 Input Number",
        subtitle = "输入数字就用它。",
    )

    DocIntroSection(
        summary = "顺序对照 naive-ui-ref/src/input-number/demos/zhCN，展示基础输入、解析格式化、精度、事件、前后缀、按钮位置、加载、范围、尺寸、步进、校验、键盘控制和状态等能力。",
        notes = listOf(
            "Compose 版本不照搬 Web 的 input-props 与 default-value，公开能力收敛为受控 value、显式参数和 slot。",
            "parse、format、precision 任意一项生效后，会像 naive-ui 一样关闭输入中的即时提交，等 Enter 或 blur 再提交。",
            "buttonPlacement、prefix、suffix、addIcon、minusIcon 都保持 slot 形式，便于对齐项目现有组件模式。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对照 naive-ui-ref/src/input-number/demos/zhCN") {
        DocCardGrid {
            listOf(
                inputNumberCard(
                    title = "基础用法",
                    description = "最基础的数字输入。",
                    code = {
                        """
                        // 受控值；输入框只负责展示和交互。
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
                    NativeInputNumber(
                        value = value,
                        onValueChange = { value = it },
                        clearable = true,
                    )
                },
                inputNumberCard(
                    title = "禁用",
                    description = "通过外部开关控制禁用状态。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }
                        var disabled by remember { mutableStateOf(true) }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeSwitch(
                                value = disabled,
                                onValueChange = { disabled = it as Boolean },
                            )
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            modifier = Modifier.width(220.dp),
                            disabled = disabled,
                        )
                    }
                },
                inputNumberCard(
                    title = "解析与格式化",
                    description = "通过 parse 和 format 自定义展示文本，例如千分位与货币格式。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(1075.0) }

                        // 千分位格式。
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            parse = ::parseCommaNumber,
                            format = ::formatCommaNumber,
                        )

                        // 货币格式。
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            parse = ::parseCurrencyNumber,
                            format = ::formatCurrencyNumber,
                        )
                        """.trimIndent()
                    },
                ) {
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
                inputNumberCard(
                    title = "精度",
                    description = "通过 precision 控制保留的小数位数。",
                    code = {
                        """
                        var value1 by remember { mutableStateOf<Double?>(null) }
                        var value2 by remember { mutableStateOf<Double?>(null) }

                        // 保留两位小数。
                        NativeInputNumber(
                            value = value1,
                            onValueChange = { value1 = it },
                            clearable = true,
                            precision = 2,
                        )

                        // 整数精度。
                        NativeInputNumber(
                            value = value2,
                            onValueChange = { value2 = it },
                            clearable = true,
                            precision = 0,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value1 by remember { mutableStateOf<Double?>(null) }
                    var value2 by remember { mutableStateOf<Double?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeInputNumber(value = value1, onValueChange = { value1 = it }, clearable = true, precision = 2)
                        NativeInputNumber(value = value2, onValueChange = { value2 = it }, clearable = true, precision = 0)
                    }
                },
                inputNumberCard(
                    title = "事件",
                    description = "展示 update:value、focus 和 blur 事件。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }

                        NativeInputNumber(
                            value = value,
                            onValueChange = {
                                value = it
                                pushInputNumberMessage(
                                    onPushMessage,
                                    "update:value(${'$'}{formatDemoNumber(it)})",
                                )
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
                    title = "前缀与后缀",
                    description = "在输入框前后区域添加说明内容。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }

                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            prefix = { InputNumberAffix("$") },
                        )

                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            suffix = { InputNumberAffix("%") },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeInputNumber(value = value, onValueChange = { value = it }, prefix = { InputNumberAffix("$") })
                        NativeInputNumber(value = value, onValueChange = { value = it }, suffix = { InputNumberAffix("%") })
                        NativeInputNumber(value = value, onValueChange = { value = it }, showButton = false, suffix = { InputNumberAffix("%") })
                    }
                },
                inputNumberCard(
                    title = "按钮位置",
                    description = "按钮可以放在两侧。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }

                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            buttonPlacement = NativeInputNumberButtonPlacement.Both,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeInputNumber(value = value, onValueChange = { value = it }, buttonPlacement = NativeInputNumberButtonPlacement.Both)
                        NativeInputNumber(value = value, onValueChange = { value = it }, buttonPlacement = NativeInputNumberButtonPlacement.Both, prefix = { InputNumberAffix("$") })
                        NativeInputNumber(value = value, onValueChange = { value = it }, buttonPlacement = NativeInputNumberButtonPlacement.Both, suffix = { InputNumberAffix("℃") })
                    }
                },
                inputNumberCard(
                    title = "加载状态",
                    description = "加载状态可以和开关组合使用。",
                    code = {
                        """
                        // 开关在左，Input Number 在右，对齐 naive-ui demo。
                        var value by remember { mutableStateOf<Double?>(11111111111.0) }
                        var loading by remember { mutableStateOf(true) }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeSwitch(
                                value = loading,
                                onValueChange = { loading = it as Boolean },
                            )
                            NativeInputNumber(
                                value = value,
                                onValueChange = { value = it },
                                modifier = Modifier.width(236.dp),
                                clearable = true,
                                loading = loading,
                            )
                        }
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(11111111111.0) }
                    var loading by remember { mutableStateOf(true) }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeSwitch(value = loading, onValueChange = { loading = it as Boolean })
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            modifier = Modifier.width(236.dp),
                            clearable = true,
                            loading = loading,
                        )
                    }
                },
                inputNumberCard(
                    title = "最小值与最大值",
                    description = "设置合法范围。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(null) }

                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            placeholder = "最小值 -3，最大值 5",
                            min = -3.0,
                            max = 5.0,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = "最小值 -3，最大值 5", min = -3.0, max = 5.0)
                        NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = "最小值 -5，最大值 3", min = -5.0, max = 3.0)
                    }
                },
                inputNumberCard(
                    title = "尺寸",
                    description = "支持 tiny、small、medium 和 large 四种尺寸。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }

                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            size = NativeSize.Tiny,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Tiny)
                        NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Small)
                        NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Medium)
                        NativeInputNumber(value = value, onValueChange = { value = it }, size = NativeSize.Large)
                    }
                },
                inputNumberCard(
                    title = "步进",
                    description = "通过 step 控制每次增减的步长。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }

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
                    description = "通过 validator 限制输入值是否合法。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }

                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            validator = { it > 0 },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeInputNumber(value = value, onValueChange = { value = it }, validator = { it > 0 })
                        Text("仅允许大于 0 的值。", color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
                    }
                },
                inputNumberCard(
                    title = "隐藏按钮",
                    description = "通过 showButton 控制是否显示加减按钮。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }
                        var showButton by remember { mutableStateOf(true) }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeSwitch(
                                value = showButton,
                                onValueChange = { showButton = it as Boolean },
                            )
                            NativeInputNumber(
                                value = value,
                                onValueChange = { value = it },
                                showButton = showButton,
                            )
                        }
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    var showButton by remember { mutableStateOf(true) }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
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
                    description = "通过 keyboard 禁用方向键调节。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(null) }

                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            keyboard = NativeInputNumberKeyboard(
                                arrowUp = false,
                                arrowDown = false,
                            ),
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(null) }
                    NativeInputNumber(
                        value = value,
                        onValueChange = { value = it },
                        keyboard = NativeInputNumberKeyboard(arrowUp = false, arrowDown = false),
                    )
                },
                inputNumberCard(
                    title = "改变值的时机",
                    description = "把 updateValueOnInput 设为 false，输入中不立即提交。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(35.0) }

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
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeInputNumber(value = value, onValueChange = { value = it }, updateValueOnInput = false, placeholder = "", min = 20.0, max = 50.0)
                        NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = "", min = 20.0, max = 50.0)
                        Text(formatDemoNumber(value), color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
                    }
                },
                inputNumberCard(
                    title = "验证状态",
                    description = "输入框也可以独立展示 success、warning、error 状态。",
                    code = {
                        """
                        var success by remember { mutableStateOf<Double?>(null) }
                        var warning by remember { mutableStateOf<Double?>(null) }
                        var error by remember { mutableStateOf<Double?>(null) }

                        NativeInputNumber(
                            value = success,
                            onValueChange = { success = it },
                            status = NativeStatus.Success,
                            placeholder = "",
                        )
                        NativeInputNumber(
                            value = warning,
                            onValueChange = { warning = it },
                            status = NativeStatus.Warning,
                            placeholder = "",
                        )
                        NativeInputNumber(
                            value = error,
                            onValueChange = { error = it },
                            status = NativeStatus.Error,
                            placeholder = "",
                        )
                        """.trimIndent()
                    },
                ) {
                    var success by remember { mutableStateOf<Double?>(null) }
                    var warning by remember { mutableStateOf<Double?>(null) }
                    var error by remember { mutableStateOf<Double?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeInputNumber(value = success, onValueChange = { success = it }, status = NativeStatus.Success, placeholder = "")
                        NativeInputNumber(value = warning, onValueChange = { warning = it }, status = NativeStatus.Warning, placeholder = "")
                        NativeInputNumber(value = error, onValueChange = { error = it }, status = NativeStatus.Error, placeholder = "")
                    }
                },
                inputNumberCard(
                    title = "自定义图标",
                    description = "通过 slot 覆盖默认加减图标。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }

                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            minusIcon = { InputNumberSvgIcon("tabler:ArrowDownCircle") },
                            addIcon = { InputNumberSvgIcon("tabler:ArrowUpCircle") },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(
                        value = value,
                        onValueChange = { value = it },
                        minusIcon = { InputNumberSvgIcon("tabler:ArrowDownCircle") },
                        addIcon = { InputNumberSvgIcon("tabler:ArrowUpCircle") },
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeInputNumber API",
        rows = listOf(
            DocApiRow("value", "Double?", "-", "受控值；null 表示空值。"),
            DocApiRow("onValueChange", "(Double?) -> Unit", "-", "值变化回调，对齐 on-update:value。"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局、尺寸和外层修饰。"),
            DocApiRow("autofocus", "Boolean", "false", "是否自动获取焦点。"),
            DocApiRow("placeholder", "String", "\"请输入\"", "占位文本。"),
            DocApiRow("size", "NativeSize", "Medium", "输入框尺寸：Tiny / Small / Medium / Large。"),
            DocApiRow("status", "NativeStatus", "Default", "状态色：Default / Success / Warning / Error。"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用。"),
            DocApiRow("readOnly", "Boolean", "false", "是否只读。"),
            DocApiRow("bordered", "Boolean", "true", "是否显示边框。"),
            DocApiRow("round", "Boolean", "false", "是否启用圆角输入框。"),
            DocApiRow("clearable", "Boolean", "false", "是否显示清除按钮。"),
            DocApiRow("loading", "Boolean", "false", "是否显示加载图标。"),
            DocApiRow("min / max", "Double?", "null", "允许输入的最小值和最大值。"),
            DocApiRow("step", "Double", "1.0", "每次增减的步长，可以为小数。"),
            DocApiRow("precision", "Int?", "null", "保留的小数位数；设置后会关闭 updateValueOnInput。"),
            DocApiRow("showButton", "Boolean", "true", "是否显示加减按钮。"),
            DocApiRow("buttonPlacement", "NativeInputNumberButtonPlacement", "Right", "按钮布局：Right / Both。"),
            DocApiRow("keyboard", "NativeInputNumberKeyboard", "ArrowUp / ArrowDown 全启用", "是否允许方向键调节值。"),
            DocApiRow("updateValueOnInput", "Boolean", "true", "输入过程中值合法时是否立即提交。"),
            DocApiRow("parse", "((String) -> Double?)?", "null", "自定义解析方法。"),
            DocApiRow("format", "((Double?) -> String)?", "null", "自定义格式化方法。"),
            DocApiRow("validator", "((Double) -> Boolean)?", "null", "自定义合法性校验。"),
            DocApiRow("controller", "NativeInputController?", "null", "复用通用输入控制器，支持 focus / blur / selectAll。"),
            DocApiRow("prefix / suffix", "Composable slot", "null", "前缀与后缀 slot。"),
            DocApiRow("addIcon / minusIcon", "Composable slot", "null", "覆盖默认加减图标。"),
            DocApiRow("Int? 重载", "value: Int?", "-", "提供 Int 版本重载，适合纯整数场景。"),
            DocApiRow("未搬运项", "defaultValue / inputProps", "-", "Web DOM 专属能力未直接搬运，Compose 统一走受控状态和显式参数。"),
        ),
        eventRows = listOf(
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "焦点进入和离开时触发。"),
            DocApiRow("onClear", "(() -> Unit)?", "null", "点击清除按钮时触发。"),
        ),
    )

    DocSummarySection(
        summary = "Input Number 页现在按当前 Compose 实现补齐了示例代码和 API，示例顺序对齐 naive-ui 主 demo，文案只保留 Compose 侧真实可用能力。",
        highlights = listOf(
            "示例覆盖基础、禁用、解析格式化、精度、事件、前后缀、按钮位置、加载、范围、尺寸、步进、校验、隐藏按钮、键盘控制、提交时机、状态和自定义图标。",
            "API 明确标注了 Compose 侧保留项与未搬运项，避免再把 Web-only 属性展示成公开能力。",
            "代码块补了状态定义和关键注释，能直接对应当前 demo 页面行为。",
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
        modifier = Modifier.offset(y = (-1).dp),
        color = NativeThemeDefaults.palette.textMuted,
        fontSize = 13.sp,
        lineHeight = 13.sp,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun InputNumberSvgIcon(key: String) {
    DemoXIcon(key = key, size = 16.dp)
}

private fun pushInputNumberMessage(onPushMessage: ((NativeMessageItem) -> Unit)?, content: String) {
    onPushMessage?.invoke(
        NativeMessageItem(
            id = 0L,
            content = content,
            type = NativeMessageType.Info,
        ),
    )
}

private fun parseCommaNumber(input: String): Double? {
    val numeric = input.replace(",", "").trim()
    return when {
        numeric.isEmpty() -> null
        Regex("^\\d+(\\.(\\d+)?)?$").matches(numeric) -> numeric.toDouble()
        else -> Double.NaN
    }
}

private fun formatCommaNumber(value: Double?): String {
    if (value == null) return ""
    return NumberFormat.getNumberInstance(Locale.US).format(value)
}

private fun parseCurrencyNumber(input: String): Double? {
    val numeric = input.replace(",", "").replace("元", "").trim()
    return when {
        numeric.isEmpty() -> null
        Regex("^\\d+(\\.(\\d+)?)?$").matches(numeric) -> numeric.toDouble()
        else -> Double.NaN
    }
}

private fun formatCurrencyNumber(value: Double?): String {
    if (value == null) return ""
    return "${NumberFormat.getNumberInstance(Locale.US).format(value)} 元"
}

private fun formatDemoNumber(value: Double?): String {
    if (value == null) return "null"
    val longValue = value.toLong()
    return if (value == longValue.toDouble()) longValue.toString() else value.toString()
}

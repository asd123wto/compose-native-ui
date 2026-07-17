package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun InputNumberPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "数字输入 Input Number",
        subtitle = "输入数字就用它。",
    )


    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                inputNumberCard(
                    title = "基础用法",
                    description = "",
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
                    description = "",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }
                        var disabled by remember { mutableStateOf(true) }

                        NativeSpace(size = 12.dp) {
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
                    NativeSpace(size = 12.dp) {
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
                    title = "自定义解析",
                    description = "你可以使用 `parse` 和 `format` 来自定义解析和展示内容，例如增加千位分隔符。通常这两个要一起设定，尤其是当你使用了自定义的 `validator` 时。使用 `parse` 和 `format` 会使 `update-value-on-input` 失效。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(1075.0) }

                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            parse = ::parseCommaNumber,
                            format = ::formatCommaNumber,
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(1075.0) }
                    NativeInputNumber(
                        value = value,
                        onValueChange = { value = it },
                        parse = ::parseCommaNumber,
                        format = ::formatCommaNumber,
                    )
                },
                DocDemoCardSpec(
                    title = "精度",
                    description = "`precision` 固定显示小数位，取值限制为 0..100，三端统一使用十进制 HALF_UP；例如 1.005 在 precision = 2 时显示 1.01。设置后会关闭 updateValueOnInput。",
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
                    titleKey = "demo.inputNumber.demos.precision.title",
                    descriptionKey = "demo.inputNumber.demos.precision.description",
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
                    description = "",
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
                    title = "前缀 & 后缀",
                    description = "在前缀后缀添加内容",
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
                    description = "",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(11111111111.0) }
                        var loading by remember { mutableStateOf(true) }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeInputNumber(
                                value = value,
                                onValueChange = { value = it },
                                modifier = Modifier.width(236.dp),
                                clearable = true,
                                loading = loading,
                            )
                            NativeSwitch(
                                value = loading,
                                onValueChange = { loading = it as Boolean },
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
                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            modifier = Modifier.width(236.dp),
                            clearable = true,
                            loading = loading,
                        )
                        NativeSwitch(value = loading, onValueChange = { loading = it as Boolean })
                    }
                },
                inputNumberCard(
                    title = "最小值 & 最大值",
                    description = "你可以设定最小值和最大值。",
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
                        NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = demoText("最小值 -3，最大值 5"), min = -3.0, max = 5.0)
                        NativeInputNumber(value = value, onValueChange = { value = it }, placeholder = demoText("最小值 -5，最大值 3"), min = -5.0, max = 3.0)
                    }
                },
                inputNumberCard(
                    title = "尺寸",
                    description = "",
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
                    title = "间隔（step）",
                    description = "",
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
                    description = "",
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
                        Text(demoText("仅允许大于 0 的值。"), color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
                    }
                },
                inputNumberCard(
                    title = "隐藏按钮",
                    description = "使用 `show-button` 属性来控制是否展示按钮。",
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
                    description = "设定 `:keyboard=\"{ ArrowUp: false, ArrowDown: false }\"` 来禁用键盘上下键。",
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
                    description = "将 `update-value-on-input` 设为 `false`，则在输入的过程中不会改变值。",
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
                    description = "输入的验证状态可以脱离表单使用。",
                    code = {
                        """
                        var warning by remember { mutableStateOf<Double?>(null) }
                        var error by remember { mutableStateOf<Double?>(null) }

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
                    var warning by remember { mutableStateOf<Double?>(null) }
                    var error by remember { mutableStateOf<Double?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeInputNumber(value = warning, onValueChange = { warning = it }, status = NativeStatus.Warning, placeholder = "")
                        NativeInputNumber(value = error, onValueChange = { error = it }, status = NativeStatus.Error, placeholder = "")
                    }
                },
                inputNumberCard(
                    title = "自定义图标",
                    description = "自定义加减图标会作为按钮的 icon slot 渲染。使用 LocalNativeButtonContentColor 可以跟随 hover / pressed / disabled 状态色。",
                    code = {
                        """
                        var value by remember { mutableStateOf<Double?>(0.0) }

                        NativeInputNumber(
                            value = value,
                            onValueChange = { value = it },
                            minusIcon = {
                                InputNumberSvgIcon(
                                    key = "tabler:ArrowDownCircle",
                                    color = LocalNativeButtonContentColor.current,
                                )
                            },
                            addIcon = {
                                InputNumberSvgIcon(
                                    key = "tabler:ArrowUpCircle",
                                    color = LocalNativeButtonContentColor.current,
                                )
                            },
                        )
                        """.trimIndent()
                    },
                ) {
                    var value by remember { mutableStateOf<Double?>(0.0) }
                    NativeInputNumber(
                        value = value,
                        onValueChange = { value = it },
                        minusIcon = {
                            InputNumberSvgIcon(
                                key = "tabler:ArrowDownCircle",
                                color = LocalNativeButtonContentColor.current,
                            )
                        },
                        addIcon = {
                            InputNumberSvgIcon(
                                key = "tabler:ArrowUpCircle",
                                color = LocalNativeButtonContentColor.current,
                            )
                        },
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
            DocApiRow("placeholder", "String?", "locale.inputNumberPlaceholder", "占位文本。"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem 或 Input 全局默认，最终默认 Medium。"),
            DocApiRow("status", "NativeStatus?", "null", "显式值优先；null 时继承 FormItem 校验状态，最终默认 Default。"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false。"),
            DocApiRow("readOnly", "Boolean", "false", "是否只读。"),
            DocApiRow("bordered", "Boolean?", "null", "显式值优先；null 时读取 Input 全局默认，最终默认 true。"),
            DocApiRow("round", "Boolean", "false", "是否启用圆角输入框。"),
            DocApiRow("clearable", "Boolean?", "null", "显式值优先；null 时读取 Input 全局默认，最终默认 false。"),
            DocApiRow("loading", "Boolean?", "null", "null 对齐 Naive UI undefined，不占加载位；false / true 会预留加载位。"),
            DocApiRow("min / max", "Double?", "null", "允许输入的最小值和最大值。"),
            DocApiRow("step", "Double", "1.0", "每次增减的步长，可以为小数。"),
            DocApiRow(
                "precision",
                "Int?",
                "null",
                "固定显示的小数位数；限制到 0..100，按十进制 HALF_UP 舍入，三端结果一致；设置后会关闭 updateValueOnInput。",
                descriptionKey = "demo.inputNumber.api.rows.precision",
            ),
            DocApiRow("showButton", "Boolean", "true", "是否显示加减按钮。"),
            DocApiRow("buttonPlacement", "NativeInputNumberButtonPlacement", "Right", "按钮布局：Right / Both。"),
            DocApiRow("keyboard", "NativeInputNumberKeyboard", "ArrowUp / ArrowDown 全启用", "是否允许方向键调节值。"),
            DocApiRow("updateValueOnInput", "Boolean", "true", "输入过程中值合法时是否立即提交。"),
            DocApiRow("parse", "((String) -> Double?)?", "null", "自定义解析方法。"),
            DocApiRow("format", "((Double?) -> String)?", "null", "自定义格式化方法。"),
            DocApiRow("validator", "((Double) -> Boolean)?", "null", "自定义合法性校验。"),
            DocApiRow("controller", "NativeInputController?", "null", "复用通用输入控制器，支持 focus / blur / selectAll。"),
            DocApiRow(
                "style",
                "NativeInputNumberStyle",
                "NativeInputNumberStyle()",
                "为 root/input/prefix/suffix/clear/add/minus 提供实例级样式，并保留输入底座的实时 hover/pressed/focused 状态。",
                descriptionKey = "demo.customization.api.inputNumber.style",
            ),
            DocApiRow(
                "interactions",
                "NativeInputNumberInteractions",
                "NativeInputNumberInteractions()",
                "清除和步进先更新值，再派发命中 part 与 root；disabled/readonly 或不可步进按钮不派发操作事件。",
                descriptionKey = "demo.customization.api.inputNumber.interactions",
            ),
            DocApiRow("prefix / suffix", "Composable slot", "null", "前缀与后缀 slot。"),
            DocApiRow("addIcon / minusIcon", "Composable slot", "null", "覆盖默认加减图标；slot 位于 icon-only text button 内，读取 LocalNativeButtonContentColor 可跟随按钮状态色。"),
            DocApiRow("Int? 重载", "value: Int?", "-", "提供 Int 版本重载，适合纯整数场景。"),
            DocApiRow("未搬运项", "defaultValue / inputProps", "-", "Web DOM 专属能力未直接搬运，Compose 统一走受控状态和显式参数。"),
        ),
        eventRows = listOf(
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "焦点进入和离开时触发。"),
            DocApiRow("onClear", "(() -> Unit)?", "null", "点击清除按钮时触发。"),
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
private fun InputNumberSvgIcon(key: String, color: Color) {
    DemoXIcon(key = key, size = 16.dp, tint = color)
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
    val raw = formatDemoNumber(value)
    val sign = if (raw.startsWith('-')) "-" else ""
    val unsigned = raw.removePrefix("-")
    val integer = unsigned.substringBefore('.')
    val fraction = unsigned.substringAfter('.', missingDelimiterValue = "")
    val grouped = integer.reversed().chunked(3).joinToString(",").reversed()
    return buildString {
        append(sign)
        append(grouped)
        if (fraction.isNotEmpty()) {
            append('.')
            append(fraction)
        }
    }
}

private fun formatDemoNumber(value: Double?): String {
    if (value == null) return "null"
    val longValue = value.toLong()
    return if (value == longValue.toDouble()) longValue.toString() else value.toString()
}

package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeForm
import xyz.labmem.nativeui.components.NativeFormItem
import xyz.labmem.nativeui.components.NativeFormRule
import xyz.labmem.nativeui.components.NativeFormTrigger
import xyz.labmem.nativeui.components.NativeInputOtp
import xyz.labmem.nativeui.components.NativeInputOtpDefaultSlotScope
import xyz.labmem.nativeui.components.NativeInputOtpUpdateMeta
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeSpace
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.rememberNativeFormController
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun InputOtpPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocLazyPage {
        item {
            DocPageHeader(
                title = "验证码 Input OTP",
                subtitle = "输入一次性密码。",
            )
        }
        item {
            DocSection(title = "组件示例") {
                DocCardGrid {
                    listOf(
                        inputOtpCard(
                            title = "基础用法",
                            description = "字符数由 `length` 选项定义，默认情况下设置为 `6`。",
                            code = basicInputOtpCode(),
                        ) {
                            var value by remember { mutableStateOf("654321".toInputOtpValue()) }
                            NativeInputOtp(
                                value = value,
                                onUpdateValue = { next, _ ->
                                    value = next
                                    pushInputOtpMessage(onPushMessage, formatInputOtpValue(next))
                                },
                                onFocus = { pushInputOtpMessage(onPushMessage, "focus") },
                                onBlur = { pushInputOtpMessage(onPushMessage, "blur") },
                                onFinish = { pushInputOtpMessage(onPushMessage, "finish") },
                            )
                        },
                        inputOtpCard(
                            title = "状态",
                            description = "只读状态、禁用状态、警告状态、错误状态。",
                            code = statusInputOtpCode(),
                        ) {
                            NativeSpace(vertical = true) {
                                NativeInputOtp(defaultValue = "123456".toInputOtpValue(), readOnly = true)
                                NativeInputOtp(defaultValue = "123456".toInputOtpValue(), disabled = true)
                                NativeInputOtp(defaultValue = "123456".toInputOtpValue(), status = NativeStatus.Warning)
                                NativeInputOtp(defaultValue = "123456".toInputOtpValue(), status = NativeStatus.Error)
                            }
                        },
                        inputOtpCard(
                            title = "密码模式",
                            description = "指定 `mask = true`，可开启密码模式。",
                            code = maskInputOtpCode(),
                        ) {
                            var value by remember { mutableStateOf("654321".toInputOtpValue()) }
                            NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next }, mask = true)
                        },
                        inputOtpCard(
                            title = "自定义渲染",
                            description = "通过使用 `default` slot，你可以任意的对界面进行调整，以替换默认设计。",
                            code = templateInputOtpCode(),
                        ) {
                            var value by remember { mutableStateOf("654321".toInputOtpValue()) }
                            NativeInputOtp(
                                value = value,
                                onUpdateValue = { next, _ -> value = next },
                                gap = 0.dp,
                                content = { scope -> InputOtpTemplateSlot(scope) },
                            )
                        },
                        inputOtpCard(
                            title = "沾满宽度",
                            description = "设定 `block` 属性使其适合父元素宽度。",
                            code = blockInputOtpCode(),
                        ) {
                            var value by remember { mutableStateOf("654321".toInputOtpValue()) }
                            NativeInputOtp(
                                value = value,
                                onUpdateValue = { next, _ ->
                                    value = next
                                    pushInputOtpMessage(onPushMessage, formatInputOtpValue(next))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                block = true,
                                onFocus = { pushInputOtpMessage(onPushMessage, "focus") },
                                onBlur = { pushInputOtpMessage(onPushMessage, "blur") },
                                onFinish = { pushInputOtpMessage(onPushMessage, "finish") },
                            )
                        },
                        inputOtpCard(
                            title = "尺寸",
                            description = "",
                            code = sizeInputOtpCode(),
                        ) {
                            var value by remember { mutableStateOf("654321".toInputOtpValue()) }
                            NativeSpace(vertical = true) {
                                NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Small)
                                NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next })
                                NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Large)
                            }
                        },
                        inputOtpCard(
                            title = "配合表单使用",
                            description = "配合表单使用实现校验。",
                            code = formInputOtpCode(),
                        ) {
                            InputOtpFormDemo(onPushMessage)
                        },
                        inputOtpCard(
                            title = "只允许输入特定值",
                            description = "使用 `allowInput` 限制输入框输入的内容。",
                            code = patternInputOtpCode(),
                        ) {
                            NativeSpace(vertical = true) {
                                Text(demoText("只允许数字输入"), color = NativeThemeDefaults.palette.text)
                                NativeInputOtp(allowInput = ::inputOtpOnlyNumber)
                                Text(demoText("只允许英文字母输入"), color = NativeThemeDefaults.palette.text)
                                NativeInputOtp(allowInput = ::inputOtpOnlyEnglish)
                            }
                        },
                        inputOtpCard(
                            title = "Rtl Debug",
                            description = "",
                            code = rtlInputOtpCode(),
                        ) {
                            var rtlEnabled by remember { mutableStateOf(false) }
                            var value by remember { mutableStateOf("654321".toInputOtpValue()) }
                            NativeSpace(vertical = true) {
                                NativeSpace {
                                    NativeSwitch(value = rtlEnabled, onValueChange = { rtlEnabled = it as Boolean })
                                    Text("Rtl", color = NativeThemeDefaults.palette.text)
                                }
                                CompositionLocalProvider(
                                    LocalLayoutDirection provides if (rtlEnabled) LayoutDirection.Rtl else LayoutDirection.Ltr,
                                ) {
                                    NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next })
                                }
                            }
                        },
                    )
                }
            }
        }
        item {
            DocApiSection(
                title = "Input OTP API",
                rows = inputOtpApiRows(),
                eventRows = inputOtpEventRows(),
            )
        }
    }
}

private fun inputOtpCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
) = DocDemoCardSpec(title, description, code, content)

@Composable
private fun RowScope.InputOtpTemplateSlot(scope: NativeInputOtpDefaultSlotScope) {
    scope.Input(if (scope.index == 0) Modifier else Modifier.padding(start = 6.dp))
    if (scope.index == 1 || scope.index == 3) {
        Text(
            text = "-",
            color = NativeThemeDefaults.palette.text,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
private fun InputOtpFormDemo(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var value by remember { mutableStateOf<List<String>?>(null) }
    val rules = remember {
        mapOf(
            "passcode" to listOf(
                NativeFormRule(
                    message = "请输入验证码",
                    trigger = setOf(NativeFormTrigger.Blur),
                    validator = { _, raw -> raw.inputOtpFilledCount() >= 6 },
                ),
                NativeFormRule(
                    message = "请输入验证码",
                    trigger = setOf(NativeFormTrigger.Input),
                    validator = { _, raw -> raw.inputOtpFilledCount() >= 1 },
                ),
            ),
        )
    }

    NativeForm(
        inline = true,
        model = mapOf("passcode" to value),
        rules = rules,
        controller = controller,
    ) {
        NativeFormItem(
            path = "passcode",
            label = demoText("验证码"),
            value = value,
        ) {
            NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next })
        }
        NativeFormItem(showLabel = false, showFeedback = false) {
            NativeButton(
                text = demoText("验证"),
                onClick = {
                    scope.launch {
                        val result = controller.validate { rule -> rule.trigger.contains(NativeFormTrigger.Blur) }
                        if (result.valid) {
                            pushInputOtpMessage(onPushMessage, "验证成功", NativeMessageType.Success)
                        } else {
                            pushInputOtpMessage(onPushMessage, "验证失败", NativeMessageType.Error)
                        }
                    }
                },
            )
        }
    }
}

private fun Any?.inputOtpFilledCount(): Int {
    return (this as? List<*>)?.count { it?.toString().orEmpty().isNotEmpty() } ?: 0
}

private fun inputOtpOnlyNumber(value: String, index: Int, currentValue: List<String>): Boolean {
    return value.isEmpty() || Regex("^\\d+$").matches(value)
}

private fun inputOtpOnlyEnglish(value: String, index: Int, currentValue: List<String>): Boolean {
    return value.isEmpty() || Regex("^[a-zA-Z]+$").matches(value)
}

private fun String.toInputOtpValue(): List<String> = map { it.toString() }

private fun formatInputOtpValue(value: List<String>): String {
    return value.joinToString(prefix = "[", postfix = "]") { "\"${it.replace("\"", "\\\"")}\"" }
}

private fun pushInputOtpMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
    type: NativeMessageType = NativeMessageType.Info,
) {
    onPushMessage?.invoke(
        NativeMessageItem(
            id = System.nanoTime(),
            content = content,
            type = type,
            durationMillis = 1400L,
        ),
    )
}

private fun inputOtpApiRows(): List<DocApiRow> = listOf(
    DocApiRow("value", "List<String>?", "null", "验证码输入框的值。null 表示非受控；传入列表后由外部更新。每一项对应一个输入框。"),
    DocApiRow("defaultValue", "List<String>", "emptyList()", "非受控默认值。"),
    DocApiRow("length", "Int", "6", "验证码长度，根据长度渲染对应个数的输入框。"),
    DocApiRow("block", "Boolean", "false", "是否将宽度调整为父元素宽度。"),
    DocApiRow("size", "NativeSize?", "null", "输入框尺寸；null 时读取 Form 或 ConfigProvider，默认 Medium。"),
    DocApiRow("disabled", "Boolean?", "null", "是否禁用；null 时继承 Form。"),
    DocApiRow("mask", "Boolean", "false", "是否是密码模式。"),
    DocApiRow("readOnly", "Boolean", "false", "是否只读。"),
    DocApiRow("status", "NativeStatus?", "null", "验证状态：Default、Success、Warning、Error。"),
    DocApiRow("gap", "Dp?", "null", "不同输入框之间的距离；null 时按尺寸使用 8.dp。"),
    DocApiRow("placeholder", "String", "\"\"", "输入框占位内容。"),
    DocApiRow("allowInput", "(String, Int, List<String>) -> Boolean", "null", "校验当前输入是否合法；返回 false 时忽略本次输入。"),
    DocApiRow("controller", "NativeInputOtpController?", "null", "暴露 focusOnChar(charIndex) 方法。"),
    DocApiRow("content", "RowScope.(NativeInputOtpDefaultSlotScope) -> Unit", "null", "自定义每个输入区域；scope.Input() 会渲染默认输入框。"),
    DocApiRow("NativeInputOtpDefaultSlotScope", "index, value, masked, size, placeholder, disabled, readOnly, status, Input()", "-", "默认 slot 参数。Compose 使用 typed scope 代替 Vue 的 input props 透传。"),
)

private fun inputOtpEventRows(): List<DocApiRow> = listOf(
    DocApiRow("onUpdateValue", "(List<String>, NativeInputOtpUpdateMeta) -> Unit", "null", "输入值变化时触发；meta.source 为 Input、Delete 或 Paste。"),
    DocApiRow("onFocus", "(index: Int) -> Unit", "null", "从没有任何输入框聚焦到某个输入框聚焦时触发。"),
    DocApiRow("onBlur", "(index: Int) -> Unit", "null", "从某个输入框聚焦到整个组件失焦时触发。"),
    DocApiRow("onFinish", "(List<String>) -> Unit", "null", "所有输入框都有值时触发。"),
    DocApiRow("NativeInputOtpUpdateMeta", "diff, index, source", "-", "值变化附加信息。diff 是本次变更内容，index 是变更位置或粘贴结束后的下一个位置。"),
    DocApiRow("NativeInputOtpUpdateSource", "Input / Delete / Paste", "-", "值变化来源，对应 Naive UI 的 input / delete / paste。"),
    DocApiRow("focusOnChar", "(charIndex: Int) -> Unit", "-", "NativeInputOtpController 方法，聚焦到某个输入框。"),
)

private fun basicInputOtpCode(): String = """
var value by remember { mutableStateOf("654321".map { it.toString() }) }

NativeInputOtp(
    value = value,
    onUpdateValue = { next, _ -> value = next },
    onFocus = { /* message.info("focus") */ },
    onBlur = { /* message.info("blur") */ },
    onFinish = { /* message.info("finish") */ },
)
""".trimIndent()

private fun statusInputOtpCode(): String = """
NativeSpace(vertical = true) {
    NativeInputOtp(defaultValue = "123456".map { it.toString() }, readOnly = true)
    NativeInputOtp(defaultValue = "123456".map { it.toString() }, disabled = true)
    NativeInputOtp(defaultValue = "123456".map { it.toString() }, status = NativeStatus.Warning)
    NativeInputOtp(defaultValue = "123456".map { it.toString() }, status = NativeStatus.Error)
}
""".trimIndent()

private fun maskInputOtpCode(): String = """
var value by remember { mutableStateOf("654321".map { it.toString() }) }

NativeInputOtp(
    value = value,
    onUpdateValue = { next, _ -> value = next },
    mask = true,
)
""".trimIndent()

private fun templateInputOtpCode(): String = """
var value by remember { mutableStateOf("654321".map { it.toString() }) }

NativeInputOtp(
    value = value,
    onUpdateValue = { next, _ -> value = next },
    gap = 0.dp,
) { scope ->
    scope.Input(if (scope.index == 0) Modifier else Modifier.padding(start = 6.dp))
    if (scope.index == 1 || scope.index == 3) {
        Text("-", modifier = Modifier.padding(start = 6.dp))
    }
}
""".trimIndent()

private fun blockInputOtpCode(): String = """
var value by remember { mutableStateOf("654321".map { it.toString() }) }

NativeInputOtp(
    value = value,
    onUpdateValue = { next, _ -> value = next },
    modifier = Modifier.fillMaxWidth(),
    block = true,
)
""".trimIndent()

private fun sizeInputOtpCode(): String = """
var value by remember { mutableStateOf("654321".map { it.toString() }) }

NativeSpace(vertical = true) {
    NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Small)
    NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next })
    NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Large)
}
""".trimIndent()

private fun formInputOtpCode(): String = """
val controller = rememberNativeFormController()
var value by remember { mutableStateOf<List<String>?>(null) }
val rules = mapOf(
    "passcode" to listOf(
        NativeFormRule(
            message = "请输入验证码",
            trigger = setOf(NativeFormTrigger.Blur),
            validator = { _, raw -> (raw as? List<*>)?.count { it.toString().isNotEmpty() } >= 6 },
        ),
        NativeFormRule(
            message = "请输入验证码",
            trigger = setOf(NativeFormTrigger.Input),
            validator = { _, raw -> (raw as? List<*>)?.count { it.toString().isNotEmpty() } >= 1 },
        ),
    ),
)

NativeForm(inline = true, model = mapOf("passcode" to value), rules = rules, controller = controller) {
    NativeFormItem(path = "passcode", label = "验证码", value = value) {
        NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next })
    }
    NativeFormItem(showLabel = false, showFeedback = false) {
        NativeButton(text = "验证") {
            scope.launch {
                val result = controller.validate { rule -> rule.trigger.contains(NativeFormTrigger.Blur) }
                if (result.valid) {
                    // message.success("验证成功")
                } else {
                    // message.error("验证失败")
                }
            }
        }
    }
}
""".trimIndent()

private fun patternInputOtpCode(): String = """
fun onlyAllowNumber(value: String, index: Int, currentValue: List<String>): Boolean {
    return value.isEmpty() || Regex("^\\d+$").matches(value)
}

fun onlyAllowEnglish(value: String, index: Int, currentValue: List<String>): Boolean {
    return value.isEmpty() || Regex("^[a-zA-Z]+$").matches(value)
}

NativeSpace(vertical = true) {
    Text("只允许数字输入")
    NativeInputOtp(allowInput = ::onlyAllowNumber)
    Text("只允许英文字母输入")
    NativeInputOtp(allowInput = ::onlyAllowEnglish)
}
""".trimIndent()

private fun rtlInputOtpCode(): String = """
var rtlEnabled by remember { mutableStateOf(false) }
var value by remember { mutableStateOf("654321".map { it.toString() }) }

NativeSpace(vertical = true) {
    NativeSpace {
        NativeSwitch(value = rtlEnabled, onValueChange = { rtlEnabled = it as Boolean })
        Text("Rtl")
    }
    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtlEnabled) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        NativeInputOtp(value = value, onUpdateValue = { next, _ -> value = next })
    }
}
""".trimIndent()

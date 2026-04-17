package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeTimePicker
import xyz.labmem.nativeui.components.NativeTimePickerAction
import xyz.labmem.nativeui.components.NativeTimePickerUnitSpec
import xyz.labmem.nativeui.components.rememberNativeTimePickerController
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private const val demoTimeValue = 1183135260000L

@Composable
fun TimePickerPageAdvanced() {
    DocPageHeader(
        title = "时间选择器 Time Picker",
        subtitle = "按 Naive UI time-picker 的 zhCN demo 顺序组织，保留 Compose Desktop 可直接使用的公开能力。",
    )

    DocIntroSection(
        summary = "NativeTimePicker 对齐了基础时间输入、确认操作、尺寸、禁用时间、步进或指定候选值、格式化、底部 actions、12 小时制、formattedValue、focus/blur、状态与时区示例。",
        notes = listOf(
            "当前严格按 Naive UI 单值时间选择器实现，不扩展 range。",
            "Web / DOM 专属能力如 to 不做 1:1 搬运，文档按 Compose 可用能力说明。",
            "hours / minutes / seconds 在 Kotlin 里用 NativeTimePickerUnitSpec.Step / Values 表达 Naive UI 的 number | number[]。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI time-picker zhCN demo") {
        DocCardGrid {
            listOf(
                timePickerCard("基础用法", "基础时间选择器，分别演示 defaultFormattedValue 与 defaultValue。", basicCode()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeTimePicker(defaultFormattedValue = "00:12:13", modifier = Modifier.weight(1f))
                        NativeTimePicker(defaultValue = demoTimeValue, modifier = Modifier.weight(1f))
                    }
                },
                timePickerCard("确认", "点击面板底部“确定”时回调当前值。", confirmCode()) {
                    var value by remember { mutableStateOf<Long?>(null) }
                    var confirmed by remember { mutableStateOf("未确认") }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeTimePicker(
                            value = value,
                            onUpdateValue = { next, _ -> value = next },
                            onConfirm = { next, formatted ->
                                confirmed = formatted ?: next?.toString() ?: "null"
                            },
                        )
                        Text("confirm: $confirmed", color = NativeThemeDefaults.palette.textMuted)
                    }
                },
                timePickerCard("尺寸", "支持 small / medium / large。", sizeCode()) {
                    var value by remember { mutableStateOf<Long?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeTimePicker(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Small)
                        NativeTimePicker(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Medium)
                        NativeTimePicker(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Large)
                    }
                },
                timePickerCard("禁用某些时间", "按小时、分钟、秒的回调禁用不可选时间。", disabledTimeCode()) {
                    var value by remember { mutableStateOf<Long?>(null) }
                    NativeTimePicker(
                        value = value,
                        onUpdateValue = { next, _ -> value = next },
                        isHourDisabled = { hour -> hour % 2 == 0 },
                        isMinuteDisabled = { minute, selectedHour ->
                            selectedHour != null && selectedHour < 12 && minute < 30
                        },
                        isSecondDisabled = { second, selectedMinute, selectedHour ->
                            selectedHour != null && selectedMinute != null &&
                                selectedHour > 20 && selectedMinute < 30 && second < 40
                        },
                    )
                },
                timePickerCard("展示某些时间", "通过 Step / Values 指定候选时间。", stepCode()) {
                    var value by remember { mutableStateOf<Long?>(demoTimeValue) }
                    NativeTimePicker(
                        value = value,
                        onUpdateValue = { next, _ -> value = next },
                        hours = NativeTimePickerUnitSpec.Values(listOf(8, 18)),
                        minutes = NativeTimePickerUnitSpec.Step(8),
                        seconds = NativeTimePickerUnitSpec.Values(listOf(0)),
                    )
                },
                timePickerCard("格式化", "使用 12 小时格式字符串。", formatCode()) {
                    var value by remember { mutableStateOf<Long?>(null) }
                    NativeTimePicker(
                        value = value,
                        onUpdateValue = { next, _ -> value = next },
                        format = "h:mm a",
                    )
                },
                timePickerCard("操作", "actions 支持定制底部操作区。", actionsCode()) {
                    var first by remember { mutableStateOf<Long?>(null) }
                    var second by remember { mutableStateOf<Long?>(861333934000L) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeTimePicker(
                            value = first,
                            onUpdateValue = { next, _ -> first = next },
                            actions = listOf(NativeTimePickerAction.Now, NativeTimePickerAction.Clear),
                        )
                        NativeTimePicker(
                            value = second,
                            onUpdateValue = { next, _ -> second = next },
                            actions = null,
                        )
                    }
                },
                timePickerCard("12 小时", "支持 use12Hours。", hours12Code()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeTimePicker(use12Hours = true, modifier = Modifier.weight(1f))
                        NativeTimePicker(use12Hours = true, defaultValue = demoTimeValue, modifier = Modifier.weight(1f))
                    }
                },
                timePickerCard("使用格式化后的值", "通过 formattedValue / valueFormat 直接绑定格式化值。", formattedCode()) {
                    var formatted by remember { mutableStateOf("4~1~8") }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(formatted, color = NativeThemeDefaults.palette.textMuted)
                        NativeTimePicker(
                            formattedValue = formatted,
                            onUpdateFormattedValue = { next, _ -> formatted = next ?: "" },
                            valueFormat = "H~m~s",
                        )
                    }
                },
                timePickerCard("手动 focus / blur", "通过 controller 主动 focus，再在 1 秒后 blur。", focusCode()) {
                    val scope = rememberCoroutineScope()
                    val controller = rememberNativeTimePickerController()
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeButton(
                            text = "聚焦后失焦",
                            onClick = {
                                controller.focus()
                                scope.launch {
                                    delay(1000)
                                    controller.blur()
                                }
                            },
                        )
                        NativeTimePicker(controller = controller, modifier = Modifier.width(180.dp))
                    }
                },
                timePickerCard("验证状态", "warning / error 可以脱离表单直接使用。", statusCode()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeTimePicker(status = NativeStatus.Warning, placeholder = "")
                        NativeTimePicker(status = NativeStatus.Error, placeholder = "")
                    }
                },
                timePickerCard("时区", "同一个值在不同时区下显示不同时间。", timezoneCode()) {
                    var value by remember { mutableStateOf(System.currentTimeMillis()) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("上海", color = NativeThemeDefaults.palette.textMuted)
                                NativeTimePicker(
                                    value = value,
                                    onUpdateValue = { next, _ -> if (next != null) value = next },
                                    timeZone = "Asia/Shanghai",
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("纽约", color = NativeThemeDefaults.palette.textMuted)
                                NativeTimePicker(
                                    value = value,
                                    onUpdateValue = { next, _ -> if (next != null) value = next },
                                    timeZone = "America/New_York",
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("UTC", color = NativeThemeDefaults.palette.textMuted)
                            NativeTimePicker(
                                value = value,
                                onUpdateValue = { next, _ -> if (next != null) value = next },
                                timeZone = "UTC",
                            )
                        }
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeTimePicker API",
        rows = listOf(
            DocApiRow("value", "Long?", "null", "受控时间戳值"),
            DocApiRow("defaultValue", "Long?", "null", "非受控模式下的默认时间戳"),
            DocApiRow("formattedValue", "String?", "null", "受控的格式化字符串值"),
            DocApiRow("defaultFormattedValue", "String?", "null", "非受控模式下的默认格式化值"),
            DocApiRow("format", "String", "HH:mm:ss", "输入框显示格式"),
            DocApiRow("valueFormat", "String?", "null", "格式化值回调使用的格式"),
            DocApiRow("actions", "List<NativeTimePickerAction>?", "[Now, Confirm]", "底部操作区；null 表示隐藏"),
            DocApiRow("hours / minutes / seconds", "NativeTimePickerUnitSpec?", "null", "Step(value) 或 Values(list)"),
            DocApiRow("use12Hours", "Boolean", "false", "是否使用 12 小时制面板"),
            DocApiRow("timeZone", "String?", "null", "IANA 时区，如 Asia/Shanghai"),
            DocApiRow("clearable", "Boolean", "false", "是否允许清空"),
            DocApiRow("show", "Boolean?", "null", "受控面板显示状态"),
            DocApiRow("showIcon", "Boolean", "true", "是否显示时钟图标"),
            DocApiRow("inputReadonly", "Boolean", "false", "输入框是否只读"),
            DocApiRow("status", "NativeStatus", "Default", "状态色"),
            DocApiRow("controller", "NativeTimePickerController?", "null", "focus / blur / open / close"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateValue", "((Long?, String?) -> Unit)?", "null", "值变化回调，同时返回格式化值"),
            DocApiRow("onUpdateFormattedValue", "((String?, Long?) -> Unit)?", "null", "格式化值变化回调，同时返回时间戳"),
            DocApiRow("onUpdateShow", "((Boolean) -> Unit)?", "null", "面板开关回调"),
            DocApiRow("onClear", "(() -> Unit)?", "null", "清空回调"),
            DocApiRow("onConfirm", "((Long?, String?) -> Unit)?", "null", "确认回调"),
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "焦点回调"),
        ),
    )

    DocSummarySection(
        summary = "这轮 Time Picker 没有另起一套时间列逻辑，而是把 DatePicker 里原本私有的时间编辑路径统一成共享实现，再暴露成独立的 NativeTimePicker。",
        highlights = listOf(
            "组件层覆盖了 Naive UI time-picker zhCN demo 的核心公开能力，未实现 timezone-debug。",
            "DatePicker 的 datetime 时间编辑区已经回接到这套共享时间输入核心。",
            "Kotlin 下的 union 型 hours / minutes / seconds 配置用 Step / Values 明确表达，避免 API 歧义。",
        ),
    )
}

private fun timePickerCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title, description, code, content)

private fun basicCode(): String = """
    // 非受控：直接给格式化后的默认值。
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeTimePicker(
            defaultFormattedValue = "00:12:13",
            modifier = Modifier.weight(1f),
        )
        // 非受控：直接给时间戳默认值。
        NativeTimePicker(
            defaultValue = 1183135260000L,
            modifier = Modifier.weight(1f),
        )
    }
""".trimIndent()

private fun confirmCode(): String = """
    var value by remember { mutableStateOf<Long?>(null) }
    var confirmed by remember { mutableStateOf("未确认") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeTimePicker(
            value = value,
            onUpdateValue = { next, _ -> value = next },
            // 点击面板底部“确定”时回调。
            onConfirm = { next, formatted ->
                confirmed = formatted ?: next?.toString() ?: "null"
            },
        )
        Text("confirm: ${'$'}confirmed")
    }
""".trimIndent()

private fun sizeCode(): String = """
    var value by remember { mutableStateOf<Long?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // 三个尺寸共用同一份值，方便直接对比。
        NativeTimePicker(
            value = value,
            onUpdateValue = { next, _ -> value = next },
            size = NativeSize.Small,
        )
        NativeTimePicker(
            value = value,
            onUpdateValue = { next, _ -> value = next },
            size = NativeSize.Medium,
        )
        NativeTimePicker(
            value = value,
            onUpdateValue = { next, _ -> value = next },
            size = NativeSize.Large,
        )
    }
""".trimIndent()

private fun disabledTimeCode(): String = """
    var value by remember { mutableStateOf<Long?>(null) }

    NativeTimePicker(
        value = value,
        onUpdateValue = { next, _ -> value = next },
        // 偶数小时禁用。
        isHourDisabled = { hour -> hour % 2 == 0 },
        // 上午 30 分以前禁用。
        isMinuteDisabled = { minute, selectedHour ->
            selectedHour != null && selectedHour < 12 && minute < 30
        },
        // 晚上 20 点以后、且分钟小于 30 时，前 40 秒禁用。
        isSecondDisabled = { second, selectedMinute, selectedHour ->
            selectedHour != null && selectedMinute != null &&
                selectedHour > 20 && selectedMinute < 30 && second < 40
        },
    )
""".trimIndent()

private fun stepCode(): String = """
    var value by remember { mutableStateOf<Long?>(1183135260000L) }

    NativeTimePicker(
        value = value,
        onUpdateValue = { next, _ -> value = next },
        // 小时只展示 08 和 18。
        hours = NativeTimePickerUnitSpec.Values(listOf(8, 18)),
        // 分钟按 8 分钟步进。
        minutes = NativeTimePickerUnitSpec.Step(8),
        // 秒只展示 00。
        seconds = NativeTimePickerUnitSpec.Values(listOf(0)),
    )
""".trimIndent()

private fun formatCode(): String = """
    var value by remember { mutableStateOf<Long?>(null) }

    NativeTimePicker(
        value = value,
        onUpdateValue = { next, _ -> value = next },
        // 输入框按 12 小时格式显示。
        format = "h:mm a",
    )
""".trimIndent()

private fun actionsCode(): String = """
    var first by remember { mutableStateOf<Long?>(null) }
    var second by remember { mutableStateOf<Long?>(861333934000L) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeTimePicker(
            value = first,
            onUpdateValue = { next, _ -> first = next },
            // 仅保留“此刻”和“清除”。
            actions = listOf(
                NativeTimePickerAction.Now,
                NativeTimePickerAction.Clear,
            ),
        )

        NativeTimePicker(
            value = second,
            onUpdateValue = { next, _ -> second = next },
            // 传 null 隐藏底部操作区。
            actions = null,
        )
    }
""".trimIndent()

private fun hours12Code(): String = """
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // 空值时不预选 AM / PM，但小时列按当前时段展示。
        NativeTimePicker(
            use12Hours = true,
            modifier = Modifier.weight(1f),
        )
        // 有默认值时按值本身推导 AM / PM。
        NativeTimePicker(
            use12Hours = true,
            defaultValue = 1183135260000L,
            modifier = Modifier.weight(1f),
        )
    }
""".trimIndent()

private fun formattedCode(): String = """
    var formatted by remember { mutableStateOf("4~1~8") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(formatted)

        NativeTimePicker(
            // 直接控制格式化后的字符串值。
            formattedValue = formatted,
            onUpdateFormattedValue = { next, _ -> formatted = next ?: "" },
            valueFormat = "H~m~s",
        )
    }
""".trimIndent()

private fun focusCode(): String = """
    val scope = rememberCoroutineScope()
    val controller = rememberNativeTimePickerController()

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeButton(
            text = "聚焦后失焦",
            onClick = {
                controller.focus()
                scope.launch {
                    delay(1000)
                    controller.blur()
                }
            },
        )
        NativeTimePicker(controller = controller)
    }
""".trimIndent()

private fun statusCode(): String = """
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeTimePicker(
            status = NativeStatus.Warning,
            placeholder = "",
        )
        NativeTimePicker(
            status = NativeStatus.Error,
            placeholder = "",
        )
    }
""".trimIndent()

private fun timezoneCode(): String = """
    var value by remember { mutableStateOf(System.currentTimeMillis()) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("上海")
                NativeTimePicker(
                    value = value,
                    onUpdateValue = { next, _ -> if (next != null) value = next },
                    timeZone = "Asia/Shanghai",
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("纽约")
                NativeTimePicker(
                    value = value,
                    onUpdateValue = { next, _ -> if (next != null) value = next },
                    timeZone = "America/New_York",
                )
            }
        }
        Column {
            Text("UTC")
            NativeTimePicker(
                value = value,
                onUpdateValue = { next, _ -> if (next != null) value = next },
                timeZone = "UTC",
            )
        }
    }
""".trimIndent()

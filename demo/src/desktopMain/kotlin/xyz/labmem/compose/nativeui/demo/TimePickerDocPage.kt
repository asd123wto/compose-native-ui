package xyz.labmem.compose.nativeui.demo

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
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeFormItem
import xyz.labmem.compose.nativeui.components.NativeGrid
import xyz.labmem.compose.nativeui.components.NativeGridItem
import xyz.labmem.compose.nativeui.components.NativeMessageItem
import xyz.labmem.compose.nativeui.components.NativeMessageType
import xyz.labmem.compose.nativeui.components.NativeTimePicker
import xyz.labmem.compose.nativeui.components.NativeTimePickerAction
import xyz.labmem.compose.nativeui.components.NativeTimePickerUnitSpec
import xyz.labmem.compose.nativeui.components.rememberNativeTimePickerController
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private const val demoTimeValue = 1183135260000L

@Composable
fun TimePickerPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "时间选择器 Time Picker",
        subtitle = "就像一块数码表。",
    )


    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                timePickerCard("基础用法", "", basicCode()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeTimePicker(defaultFormattedValue = "00:12:13", modifier = Modifier.weight(1f))
                        NativeTimePicker(defaultValue = demoTimeValue, modifier = Modifier.weight(1f))
                    }
                },
                timePickerCard("确认", "", confirmCode()) {
                    NativeTimePicker(
                        defaultFormattedValue = "00:12:13",
                        onConfirm = { next, _ ->
                            pushTimePickerMessage(onPushMessage, "确认${next ?: "null"}", NativeMessageType.Success)
                        },
                    )
                },
                timePickerCard("尺寸", "可以是 `small`、`medium` 或 `large` 尺寸。", sizeCode()) {
                    var value by remember { mutableStateOf<Long?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeTimePicker(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Small)
                        NativeTimePicker(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Medium)
                        NativeTimePicker(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Large)
                    }
                },
                timePickerCard("禁用某些时间", "你可以禁用某些时间。", disabledTimeCode()) {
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
                timePickerCard("展示某些时间", "传递单独的数字来定义时间步进或用数组指定你需要显示的内容，输入超出设定范围的值将显示无效样式。", stepCode()) {
                    var value by remember { mutableStateOf<Long?>(demoTimeValue) }
                    NativeTimePicker(
                        value = value,
                        onUpdateValue = { next, _ -> value = next },
                        hours = NativeTimePickerUnitSpec.Values(listOf(8, 18)),
                        minutes = NativeTimePickerUnitSpec.Step(8),
                        seconds = NativeTimePickerUnitSpec.Values(listOf(0)),
                    )
                },
                timePickerCard("格式化", "", formatCode()) {
                    var value by remember { mutableStateOf<Long?>(null) }
                    NativeTimePicker(
                        value = value,
                        onUpdateValue = { next, _ -> value = next },
                        format = "h:mm a",
                    )
                },
                timePickerCard("操作", "", actionsCode()) {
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
                timePickerCard("12 小时", "", hours12Code()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeTimePicker(use12Hours = true, modifier = Modifier.weight(1f))
                        NativeTimePicker(use12Hours = true, defaultValue = demoTimeValue, modifier = Modifier.weight(1f))
                    }
                },
                timePickerCard("图标", "通过 icon slot 替换输入框右侧图标。", iconCode()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeTimePicker(
                            defaultFormattedValue = "00:12:13",
                            icon = { TimePickerSvgIcon("ionicons5:AlarmOutline") },
                        )
                        NativeTimePicker(
                            defaultFormattedValue = "00:12:13",
                            clearable = true,
                            icon = { TimePickerSvgIcon("ionicons5:TimeOutline") },
                        )
                    }
                },
                timePickerCard("使用格式化后的值", "你可以使用 formattedValue 控制格式化后的值。", formattedCode()) {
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
                timePickerCard("手动 focus / blur", "", focusCode()) {
                    val scope = rememberCoroutineScope()
                    val controller = rememberNativeTimePickerController()
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeButton(
                            text = demoText("聚焦，一秒后失效"),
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
                timePickerCard("验证状态", "输入的验证状态可以脱离表单使用。", statusCode()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeTimePicker(status = NativeStatus.Warning, placeholder = "")
                        NativeTimePicker(status = NativeStatus.Error, placeholder = "")
                    }
                },
                timePickerCard("时区", "", timezoneCode()) {
                    var value by remember { mutableStateOf(System.currentTimeMillis()) }
                    NativeGrid(cols = 2, xGap = 12.dp, yGap = 12.dp) {
                        NativeGridItem {
                            NativeFormItem(label = demoStaticText("上海"), showFeedback = false) {
                                NativeTimePicker(
                                    value = value,
                                    onUpdateValue = { next, _ -> if (next != null) value = next },
                                    timeZone = "Asia/Shanghai",
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        NativeGridItem {
                            NativeFormItem(label = demoStaticText("匹兹堡"), showFeedback = false) {
                                NativeTimePicker(
                                    value = value,
                                    onUpdateValue = { next, _ -> if (next != null) value = next },
                                    timeZone = "America/New_York",
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        NativeGridItem {
                            NativeFormItem(label = demoStaticText("UTC"), showFeedback = false) {
                                NativeTimePicker(
                                    value = value,
                                    onUpdateValue = { next, _ -> if (next != null) value = next },
                                    timeZone = "UTC",
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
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
            DocApiRow("actions", "List<NativeTimePickerAction>?", "[Now, Confirm]", "底部操作区；null 或 emptyList() 表示隐藏"),
            DocApiRow("hours / minutes / seconds", "NativeTimePickerUnitSpec?", "null", "Step(value) 或 Values(list)，对齐 Naive UI 的 number / number[] 语义"),
            DocApiRow("isHourDisabled / isMinuteDisabled / isSecondDisabled", "callback", "null", "禁用小时、分钟、秒；被禁用或不在步进内的当前值会显示删除线，并禁用确认"),
            DocApiRow("use12Hours", "Boolean", "false", "是否使用 12 小时制面板"),
            DocApiRow("timeZone", "String?", "null", "IANA 时区，如 Asia/Shanghai"),
            DocApiRow("clearable", "Boolean", "false", "是否允许清空"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false"),
            DocApiRow("bordered", "Boolean", "true", "是否显示输入框边框"),
            DocApiRow("placement", "NativeTimePickerPlacement", "BottomStart", "弹层位置"),
            DocApiRow("show", "Boolean?", "null", "受控面板显示状态"),
            DocApiRow("showIcon", "Boolean", "true", "是否显示时钟图标"),
            DocApiRow("icon", "Composable slot", "null", "自定义右侧图标；clearable=true 时作为清除按钮占位图标"),
            DocApiRow("inputReadonly", "Boolean", "false", "输入框是否只读"),
            DocApiRow("placeholder", "String?", "locale.timePicker.placeholder", "占位文本；默认读取 NativeLocale 的 timePicker 文案"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem，最终默认 Medium"),
            DocApiRow("status", "NativeStatus?", "null", "显式值优先；null 时继承 FormItem 校验状态，最终默认 Default"),
            DocApiRow("controller", "NativeTimePickerController?", "null", "focus / blur 对齐 Naive UI；open / close 是 Compose 扩展"),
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
    // demo 页面通过 onPushMessage 接入全局 Message host。
    NativeTimePicker(
        defaultFormattedValue = "00:12:13",
        onConfirm = { next, _ ->
            pushTimePickerMessage(
                onPushMessage,
                "确认${'$'}{next ?: "null"}",
                NativeMessageType.Success,
            )
        },
    )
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

private fun iconCode(): String = """
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeTimePicker(
            defaultFormattedValue = "00:12:13",
            // 对应 Naive UI 的 icon slot。
            icon = { TimePickerSvgIcon("ionicons5:AlarmOutline") },
        )
        NativeTimePicker(
            defaultFormattedValue = "00:12:13",
            clearable = true,
            // clearable=true 时，自定义图标会作为清除按钮的占位图标。
            icon = { TimePickerSvgIcon("ionicons5:TimeOutline") },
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
            text = "聚焦，一秒后失效",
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

    NativeGrid(cols = 2, xGap = 12.dp, yGap = 12.dp) {
        NativeGridItem {
            NativeFormItem(label = "上海", showFeedback = false) {
                NativeTimePicker(
                    value = value,
                    onUpdateValue = { next, _ -> if (next != null) value = next },
                    timeZone = "Asia/Shanghai",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        NativeGridItem {
            NativeFormItem(label = "匹兹堡", showFeedback = false) {
                NativeTimePicker(
                    value = value,
                    onUpdateValue = { next, _ -> if (next != null) value = next },
                    timeZone = "America/New_York",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        NativeGridItem {
            NativeFormItem(label = "UTC", showFeedback = false) {
                NativeTimePicker(
                    value = value,
                    onUpdateValue = { next, _ -> if (next != null) value = next },
                    timeZone = "UTC",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
""".trimIndent()

@Composable
private fun TimePickerSvgIcon(key: String) {
    DemoXIcon(
        key = key,
        size = 16.dp,
        tint = NativeThemeDefaults.palette.textMuted,
    )
}

private fun pushTimePickerMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
    type: NativeMessageType = NativeMessageType.Info,
) {
    onPushMessage?.invoke(NativeMessageItem(0L, content, type = type))
}

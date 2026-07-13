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
    val locale = NativeThemeDefaults.locale
    DocPageHeader(
        title = locale.demoMessage("demo.pages.time-picker.title", fallback = "时间选择器 Time Picker"),
        subtitle = locale.demoMessage("demo.pages.time-picker.subtitle", fallback = "就像一块数码表。"),
    )


    DocSection(title = locale.demoMessage("demo.timePicker.examples", fallback = "组件示例")) {
        DocCardGrid {
            listOf(
                timePickerCard("basic", "基础用法", "", basicCode()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeTimePicker(defaultFormattedValue = "00:12:13", modifier = Modifier.weight(1f))
                        NativeTimePicker(defaultValue = demoTimeValue, modifier = Modifier.weight(1f))
                    }
                },
                timePickerCard("confirm", "确认", "", confirmCode()) {
                    NativeTimePicker(
                        defaultFormattedValue = "00:12:13",
                        onConfirm = { next, _ ->
                            pushTimePickerMessage(onPushMessage, "确认${next ?: "null"}", NativeMessageType.Success)
                        },
                    )
                },
                timePickerCard("size", "尺寸", "可以是 `small`、`medium` 或 `large` 尺寸。", sizeCode()) {
                    var value by remember { mutableStateOf<Long?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeTimePicker(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Small)
                        NativeTimePicker(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Medium)
                        NativeTimePicker(value = value, onUpdateValue = { next, _ -> value = next }, size = NativeSize.Large)
                    }
                },
                timePickerCard("disabledTime", "禁用某些时间", "你可以禁用某些时间。", disabledTimeCode()) {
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
                timePickerCard("stepTime", "展示某些时间", "传递单独的数字来定义时间步进或用数组指定你需要显示的内容，输入超出设定范围的值将显示无效样式。", stepCode()) {
                    var value by remember { mutableStateOf<Long?>(demoTimeValue) }
                    NativeTimePicker(
                        value = value,
                        onUpdateValue = { next, _ -> value = next },
                        hours = NativeTimePickerUnitSpec.Values(listOf(8, 18)),
                        minutes = NativeTimePickerUnitSpec.Step(8),
                        seconds = NativeTimePickerUnitSpec.Values(listOf(0)),
                    )
                },
                timePickerCard("format", "格式化", "", formatCode()) {
                    var value by remember { mutableStateOf<Long?>(null) }
                    NativeTimePicker(
                        value = value,
                        onUpdateValue = { next, _ -> value = next },
                        format = "h:mm a",
                    )
                },
                timePickerCard("actions", "操作", "", actionsCode()) {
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
                timePickerCard("hours12", "12 小时", "", hours12Code()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeTimePicker(use12Hours = true, modifier = Modifier.weight(1f))
                        NativeTimePicker(use12Hours = true, defaultValue = demoTimeValue, modifier = Modifier.weight(1f))
                    }
                },
                timePickerCard("icon", "图标", "通过 icon slot 替换输入框右侧图标。", iconCode()) {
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
                timePickerCard("formatted", "使用格式化后的值", "你可以使用 formattedValue 控制格式化后的值。", formattedCode()) {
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
                timePickerCard("controlledNull", "受控空值", "controlled=true 可以把 value=null 表达为受控空值，外部必须回写更新。", controlledNullCode()) {
                    var value by remember { mutableStateOf<Long?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeTimePicker(
                            value = value,
                            controlled = true,
                            clearable = true,
                            onUpdateValue = { next, _ -> value = next },
                        )
                        NativeButton(
                            text = locale.demoMessage("demo.timePicker.samples.setDemoTime", fallback = "设为示例时间"),
                            size = NativeSize.Small,
                            onClick = { value = demoTimeValue },
                        )
                    }
                },
                timePickerCard("focus", "手动 focus / blur", "", focusCode()) {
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
                timePickerCard("status", "验证状态", "输入的验证状态可以脱离表单使用。", statusCode()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeTimePicker(status = NativeStatus.Warning, placeholder = "")
                        NativeTimePicker(status = NativeStatus.Error, placeholder = "")
                    }
                },
                timePickerCard("timezone", "时区", "", timezoneCode()) {
                    var value by remember { mutableStateOf(demoCurrentTimeMillis()) }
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
        titleKey = "demo.timePicker.api.title",
        rows = listOf(
            timePickerApiRow(locale, "props", "value", "value", "Long?", "null", "受控时间戳值；非 null 时自动受控。"),
            timePickerApiRow(locale, "props", "defaultValue", "defaultValue", "Long?", "null", "非受控模式的初始时间戳，只读取一次。"),
            timePickerApiRow(locale, "props", "formattedValue", "formattedValue", "String?", "null", "受控格式化字符串；同时传 value 时优先。"),
            timePickerApiRow(locale, "props", "defaultFormattedValue", "defaultFormattedValue", "String?", "null", "非受控初始格式化值；优先于 defaultValue。"),
            timePickerApiRow(locale, "props", "controlled", "controlled", "Boolean", "false", "显式受控模式，用于表达 value=null 且 formattedValue=null 的受控空值。"),
            timePickerApiRow(locale, "props", "format", "format", "String", "HH:mm:ss", "输入框显示和输入解析格式。"),
            timePickerApiRow(locale, "props", "valueFormat", "valueFormat", "String?", "null", "格式化值绑定与回调格式；null 时跟随 format。"),
            timePickerApiRow(locale, "props", "actions", "actions", "List<NativeTimePickerAction>?", "[Now, Confirm]", "底部操作区；null 或 emptyList() 隐藏。"),
            timePickerApiRow(locale, "props", "units", "hours / minutes / seconds", "NativeTimePickerUnitSpec?", "null", "Step(value) 表示步进，Values(list) 表示显式候选值。"),
            timePickerApiRow(locale, "props", "disabledCallbacks", "isHourDisabled / isMinuteDisabled / isSecondDisabled", "callback", "null", "禁用时分秒；无效当前值显示删除线并禁用确认。"),
            timePickerApiRow(locale, "props", "use12Hours", "use12Hours", "Boolean", "false", "使用 AM/PM 面板；午夜和中午都显示 12。"),
            timePickerApiRow(locale, "props", "timeZone", "timeZone", "String?", "null", "三端使用 IANA 时区；null 或无效 ID 回退平台系统时区。"),
            timePickerApiRow(locale, "props", "clearable", "clearable", "Boolean", "false", "是否允许清空。"),
            timePickerApiRow(locale, "props", "disabled", "disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled。"),
            timePickerApiRow(locale, "props", "bordered", "bordered", "Boolean", "true", "是否显示输入框边框。"),
            timePickerApiRow(locale, "props", "placement", "placement", "NativeTimePickerPlacement", "BottomStart", "十二个弹层方向。"),
            timePickerApiRow(locale, "props", "show", "show", "Boolean?", "null", "非 null 时受控面板显示状态；null 使用内部状态。"),
            timePickerApiRow(locale, "props", "showIcon", "showIcon", "Boolean", "true", "是否显示时钟图标。"),
            timePickerApiRow(locale, "props", "icon", "icon", "Composable slot", "null", "自定义右侧图标；clearable 时作为清除按钮占位图标。"),
            timePickerApiRow(locale, "props", "inputReadonly", "inputReadonly", "Boolean", "false", "输入框只读；移动端可用来避免弹出软键盘。"),
            timePickerApiRow(locale, "props", "placeholder", "placeholder", "String?", "locale", "占位文本默认读取 NativeLocale。"),
            timePickerApiRow(locale, "props", "size", "size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem，最终 Medium。"),
            timePickerApiRow(locale, "props", "status", "status", "NativeStatus?", "null", "显式值优先；null 时继承 FormItem 校验状态。"),
            timePickerApiRow(locale, "props", "controller", "controller", "NativeTimePickerController?", "null", "focus/blur；open/close 是 Compose 扩展。"),
        ),
        eventRows = listOf(
            timePickerApiRow(locale, "events", "onUpdateValue", "onUpdateValue", "((Long?, String?) -> Unit)?", "null", "值变化回调，同时返回格式化值。"),
            timePickerApiRow(locale, "events", "onUpdateFormattedValue", "onUpdateFormattedValue", "((String?, Long?) -> Unit)?", "null", "格式化值变化回调，同时返回时间戳。"),
            timePickerApiRow(locale, "events", "onUpdateShow", "onUpdateShow", "((Boolean) -> Unit)?", "null", "面板开关请求回调；受控宿主必须回写。"),
            timePickerApiRow(locale, "events", "onClear", "onClear", "(() -> Unit)?", "null", "清空后触发。"),
            timePickerApiRow(locale, "events", "onConfirm", "onConfirm", "((Long?, String?) -> Unit)?", "null", "点击确认时返回当前时间戳和格式化值。"),
            timePickerApiRow(locale, "events", "focusBlur", "onFocus / onBlur", "(() -> Unit)?", "null", "输入框焦点回调。"),
        ),
    )

    DocApiSection(
        title = "State, Validation, Platforms, And Performance",
        titleKey = "demo.timePicker.usage.title",
        rows = listOf(
            timePickerUsageRow(locale, "ownership"),
            timePickerUsageRow(locale, "formattedPriority"),
            timePickerUsageRow(locale, "parsing"),
            timePickerUsageRow(locale, "commit"),
            timePickerUsageRow(locale, "unitSpec"),
            timePickerUsageRow(locale, "touch"),
            timePickerUsageRow(locale, "controllerOwnership"),
            timePickerUsageRow(locale, "platform"),
            timePickerUsageRow(locale, "performance"),
        ),
    )

}

private fun timePickerApiRow(
    locale: xyz.labmem.compose.nativeui.theme.NativeLocale,
    section: String,
    key: String,
    name: String,
    type: String,
    defaultValue: String,
    fallback: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = locale.demoMessage("demo.timePicker.api.$section.$key", fallback = fallback),
)

private fun timePickerUsageRow(
    locale: xyz.labmem.compose.nativeui.theme.NativeLocale,
    key: String,
): DocApiRow = DocApiRow(
    name = key,
    type = "-",
    defaultValue = "-",
    description = locale.demoMessage("demo.timePicker.usage.$key", fallback = timePickerUsageFallback(key)),
)

private fun timePickerUsageFallback(key: String): String = when (key) {
    "ownership" -> "value 或 formattedValue 非 null 时自动受控；controlled=true + 两者均为 null 是受控空值；默认值只初始化一次。"
    "formattedPriority" -> "formattedValue/defaultFormattedValue 分别优先于 raw value/defaultValue；无效格式化值保持空值，不回退 raw。"
    "parsing" -> "输入使用 format 严格解析，拒绝 24:60:60、错误 AM/PM 和尾随字符；valueFormat 只负责绑定格式。"
    "commit" -> "列选择和 Now 会立即更新值；Confirm 只额外触发 onConfirm 并关闭；关闭无效候选时恢复打开前值。"
    "unitSpec" -> "Step 的非正数按 1；Values 会去重、排序并过滤到小时 0..23 或分秒 0..59。"
    "touch" -> "Android 和触屏 Web 的时间列不安装 hover/cursor；inputReadonly 可避免软键盘，点击面板仍可选择。"
    "controllerOwnership" -> "一个 controller 绑定一个活动 TimePicker；新 owner 覆盖旧 owner，旧 owner 释放不会清掉新绑定。"
    "platform" -> "三端共享状态机与 Long 时间戳；Desktop 使用 java.time，Android/Web 使用各自 actual，并统一接受 IANA timeZone。"
    "performance" -> "时间列使用 LazyColumn，最多 24/60/60 项。保持 disabled callbacks、unit specs 和 icon lambda 稳定。"
    else -> key
}

private fun timePickerCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = "demo.timePicker.demos.$id.title",
    descriptionKey = "demo.timePicker.demos.$id.description",
    content = content,
)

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

private fun controlledNullCode(): String = """
    var value by remember { mutableStateOf<Long?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeTimePicker(
            value = value,
            controlled = true,
            clearable = true,
            onUpdateValue = { next, _ -> value = next },
        )
        NativeButton(
            text = "设为示例时间",
            onClick = { value = 1183135260000L },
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
    var value by remember { mutableStateOf(demoCurrentTimeMillis()) }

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

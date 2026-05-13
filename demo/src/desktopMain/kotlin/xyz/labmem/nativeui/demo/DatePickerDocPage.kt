package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeDatePicker
import xyz.labmem.nativeui.components.NativeDatePickerAction
import xyz.labmem.nativeui.components.NativeDatePickerDisabledTime
import xyz.labmem.nativeui.components.NativeDatePickerType
import xyz.labmem.nativeui.components.NativeDateRangePosition
import xyz.labmem.nativeui.components.NativeForm
import xyz.labmem.nativeui.components.NativeFormItem
import xyz.labmem.nativeui.components.NativeFormRule
import xyz.labmem.nativeui.components.NativeFormTrigger
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.rememberNativeDatePickerController
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import java.time.Instant
import java.time.ZoneId

private const val demoTimestamp = 1183135260000L

@Composable
fun DatePickerPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "日期选择器 Date Picker",
        subtitle = "关于如何设定时间，大家总有很多种想法。",
    )


    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                datePickerCard("日期", "最基础的日期选择器。", {
                    """
                    var timestamp by remember { mutableStateOf<Any?>(1183135260000L) }
                    NativeDatePicker(
                        value = timestamp,
                        onUpdateValue = { raw, _ -> timestamp = raw },
                        type = NativeDatePickerType.Date,
                    )
                    """.trimIndent()
                }) {
                    var timestamp by remember { mutableStateOf<Any?>(demoTimestamp) }
                    NativeDatePicker(
                        value = timestamp,
                        onUpdateValue = { raw, _ -> timestamp = raw },
                        type = NativeDatePickerType.Date,
                    )
                    DateValueText(timestamp)
                },
                datePickerCard("日期时间", "包含时间编辑区的日期时间选择器。", {
                    """
                    var timestamp by remember { mutableStateOf<Any?>(1183135260000L) }
                    NativeDatePicker(
                        value = timestamp,
                        onUpdateValue = { raw, _ -> timestamp = raw },
                        type = NativeDatePickerType.Datetime,
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    var timestamp by remember { mutableStateOf<Any?>(demoTimestamp) }
                    NativeDatePicker(
                        value = timestamp,
                        onUpdateValue = { raw, _ -> timestamp = raw },
                        type = NativeDatePickerType.Datetime,
                        clearable = true,
                    )
                    DateValueText(timestamp)
                },
                datePickerCard("使用格式化的值", "支持直接绑定格式化后的字符串值。", {
                    """
                    var formatted by remember { mutableStateOf<Any?>("2007-06-30 12:01:00") }
                    NativeDatePicker(
                        formattedValue = formatted,
                        onUpdateFormattedValue = { next, _ -> formatted = next },
                        valueFormat = "yyyy-MM-dd HH:mm:ss",
                        type = NativeDatePickerType.Datetime,
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    var formatted by remember { mutableStateOf<Any?>("2007-06-30 12:01:00") }
                    NativeDatePicker(
                        formattedValue = formatted,
                        onUpdateFormattedValue = { next, _ -> formatted = next },
                        valueFormat = "yyyy-MM-dd HH:mm:ss",
                        type = NativeDatePickerType.Datetime,
                        clearable = true,
                    )
                    DateValueText(formatted)
                },
                datePickerCard("日期范围", "范围模式会返回两个时间戳。", {
                    """
                    var range by remember { mutableStateOf<Any?>(1183135260000L to System.currentTimeMillis()) }
                    NativeDatePicker(
                        value = range,
                        onUpdateValue = { raw, _ -> range = raw },
                        type = NativeDatePickerType.Daterange,
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    var range by remember { mutableStateOf<Any?>(demoTimestamp to System.currentTimeMillis()) }
                    NativeDatePicker(
                        value = range,
                        onUpdateValue = { raw, _ -> range = raw },
                        type = NativeDatePickerType.Daterange,
                        clearable = true,
                    )
                    DateValueText(range)
                },
                datePickerCard("日期时间范围", "范围模式和时间编辑器可以一起使用。", {
                    """
                    var range by remember { mutableStateOf<Any?>(1183135260000L to System.currentTimeMillis()) }
                    NativeDatePicker(
                        value = range,
                        onUpdateValue = { raw, _ -> range = raw },
                        type = NativeDatePickerType.Datetimerange,
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    var range by remember { mutableStateOf<Any?>(demoTimestamp to System.currentTimeMillis()) }
                    NativeDatePicker(
                        value = range,
                        onUpdateValue = { raw, _ -> range = raw },
                        type = NativeDatePickerType.Datetimerange,
                        clearable = true,
                    )
                    DateValueText(range)
                },
                datePickerCard("月份", "月份选择器，支持通过 monthFormat 自定义月份列文本。", {
                    """
                    var monthValue by remember { mutableStateOf<Any?>(1183135260000L) }
                    var formattedMonthValue by remember { mutableStateOf<Any?>(1183135260000L) }
                    NativeDatePicker(
                        value = monthValue,
                        onUpdateValue = { raw, _ -> monthValue = raw },
                        type = NativeDatePickerType.Month,
                        clearable = true,
                    )
                    NativeDatePicker(
                        value = formattedMonthValue,
                        onUpdateValue = { raw, _ -> formattedMonthValue = raw },
                        type = NativeDatePickerType.Month,
                        format = "yyyy年 M月",
                        monthFormat = "MM 月",
                        yearFormat = "yyyy年",
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    var monthValue by remember { mutableStateOf<Any?>(demoTimestamp) }
                    var formattedMonthValue by remember { mutableStateOf<Any?>(demoTimestamp) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(
                            value = monthValue,
                            onUpdateValue = { raw, _ -> monthValue = raw },
                            type = NativeDatePickerType.Month,
                            clearable = true,
                        )
                        DateValueText(monthValue)
                        NativeDatePicker(
                            value = formattedMonthValue,
                            onUpdateValue = { raw, _ -> formattedMonthValue = raw },
                            type = NativeDatePickerType.Month,
                            format = "yyyy年 M月",
                            monthFormat = "MM 月",
                            yearFormat = "yyyy年",
                            clearable = true,
                        )
                        DateValueText(formattedMonthValue)
                    }
                },
                datePickerCard("月份范围", "月份范围选择器。", {
                    """
                    var range by remember { mutableStateOf<Any?>(1183135260000L to System.currentTimeMillis()) }
                    NativeDatePicker(
                        value = range,
                        onUpdateValue = { raw, _ -> range = raw },
                        type = NativeDatePickerType.Monthrange,
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    var range by remember { mutableStateOf<Any?>(demoTimestamp to System.currentTimeMillis()) }
                    NativeDatePicker(
                        value = range,
                        onUpdateValue = { raw, _ -> range = raw },
                        type = NativeDatePickerType.Monthrange,
                        clearable = true,
                    )
                    DateValueText(range)
                },
                datePickerCard("年份", "年份选择器，支持通过 yearFormat 自定义年份列文本。", {
                    """
                    var yearValue by remember { mutableStateOf<Any?>(1183135260000L) }
                    var formattedYearValue by remember { mutableStateOf<Any?>(1183135260000L) }
                    NativeDatePicker(
                        value = yearValue,
                        onUpdateValue = { raw, _ -> yearValue = raw },
                        type = NativeDatePickerType.Year,
                        clearable = true,
                    )
                    NativeDatePicker(
                        value = formattedYearValue,
                        onUpdateValue = { raw, _ -> formattedYearValue = raw },
                        type = NativeDatePickerType.Year,
                        format = "yyyy年",
                        yearFormat = "yyyy 年",
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    var yearValue by remember { mutableStateOf<Any?>(demoTimestamp) }
                    var formattedYearValue by remember { mutableStateOf<Any?>(demoTimestamp) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(
                            value = yearValue,
                            onUpdateValue = { raw, _ -> yearValue = raw },
                            type = NativeDatePickerType.Year,
                            clearable = true,
                        )
                        DateValueText(yearValue)
                        NativeDatePicker(
                            value = formattedYearValue,
                            onUpdateValue = { raw, _ -> formattedYearValue = raw },
                            type = NativeDatePickerType.Year,
                            format = "yyyy年",
                            yearFormat = "yyyy 年",
                            clearable = true,
                        )
                        DateValueText(formattedYearValue)
                    }
                },
                datePickerCard("年份范围", "年份范围选择器。", {
                    """
                    val start = Instant.parse("2008-01-01T00:00:00Z").toEpochMilli()
                    val end = Instant.parse("2026-01-01T00:00:00Z").toEpochMilli()
                    var range by remember { mutableStateOf<Any?>(start to end) }
                    NativeDatePicker(
                        value = range,
                        onUpdateValue = { raw, _ -> range = raw },
                        type = NativeDatePickerType.Yearrange,
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    val start = Instant.parse("2008-01-01T00:00:00Z").toEpochMilli()
                    val end = Instant.parse("2026-01-01T00:00:00Z").toEpochMilli()
                    var range by remember { mutableStateOf<Any?>(start to end) }
                    NativeDatePicker(
                        value = range,
                        onUpdateValue = { raw, _ -> range = raw },
                        type = NativeDatePickerType.Yearrange,
                        clearable = true,
                    )
                    DateValueText(range)
                },
                datePickerCard("季度", "季度选择器。", {
                    """
                    var timestamp by remember { mutableStateOf<Any?>(1183135260000L) }
                    NativeDatePicker(
                        value = timestamp,
                        onUpdateValue = { raw, _ -> timestamp = raw },
                        type = NativeDatePickerType.Quarter,
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    var timestamp by remember { mutableStateOf<Any?>(demoTimestamp) }
                    NativeDatePicker(
                        value = timestamp,
                        onUpdateValue = { raw, _ -> timestamp = raw },
                        type = NativeDatePickerType.Quarter,
                        clearable = true,
                    )
                    DateValueText(timestamp)
                },
                datePickerCard("季度范围", "季度范围选择器。", {
                    """
                    var range by remember { mutableStateOf<Any?>(1183135260000L to System.currentTimeMillis()) }
                    NativeDatePicker(
                        value = range,
                        onUpdateValue = { raw, _ -> range = raw },
                        type = NativeDatePickerType.Quarterrange,
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    var range by remember { mutableStateOf<Any?>(demoTimestamp to System.currentTimeMillis()) }
                    NativeDatePicker(
                        value = range,
                        onUpdateValue = { raw, _ -> range = raw },
                        type = NativeDatePickerType.Quarterrange,
                        clearable = true,
                    )
                    DateValueText(range)
                },
                datePickerCard("周", "周选择器返回当前周起始日的时间戳，面板按整周选择。", {
                    """
                    var timestamp by remember { mutableStateOf<Any?>(1183135260000L) }
                    NativeDatePicker(
                        value = timestamp,
                        onUpdateValue = { raw, _ -> timestamp = raw },
                        type = NativeDatePickerType.Week,
                        clearable = true,
                    )
                    """.trimIndent()
                }) {
                    var timestamp by remember { mutableStateOf<Any?>(demoTimestamp) }
                    NativeDatePicker(
                        value = timestamp,
                        onUpdateValue = { raw, _ -> timestamp = raw },
                        type = NativeDatePickerType.Week,
                        clearable = true,
                    )
                    DateValueText(timestamp)
                },
                datePickerCard("尺寸", "支持 small、medium、large 三种尺寸。", {
                    """
                    var value by remember { mutableStateOf<Any?>(null) }
                    NativeDatePicker(value = value, onUpdateValue = { raw, _ -> value = raw }, size = NativeSize.Small, type = NativeDatePickerType.Date)
                    NativeDatePicker(value = value, onUpdateValue = { raw, _ -> value = raw }, size = NativeSize.Medium, type = NativeDatePickerType.Date)
                    NativeDatePicker(value = value, onUpdateValue = { raw, _ -> value = raw }, size = NativeSize.Large, type = NativeDatePickerType.Date)
                    """.trimIndent()
                }) {
                    var value by remember { mutableStateOf<Any?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(value = value, onUpdateValue = { raw, _ -> value = raw }, size = NativeSize.Small, type = NativeDatePickerType.Date)
                        NativeDatePicker(value = value, onUpdateValue = { raw, _ -> value = raw }, size = NativeSize.Medium, type = NativeDatePickerType.Date)
                        NativeDatePicker(value = value, onUpdateValue = { raw, _ -> value = raw }, size = NativeSize.Large, type = NativeDatePickerType.Date)
                    }
                },
                datePickerCard("默认时间", "可以设定选择日期后默认使用的时间。", {
                    """
                    // 固定默认时间：选择日期后补上指定时分秒。
                    NativeDatePicker(
                        type = NativeDatePickerType.Datetime,
                        clearable = true,
                        defaultTime = "13:22:11",
                    )
                    // 动态默认时间：根据选择日期和范围位置返回默认时分秒。
                    NativeDatePicker(
                        type = NativeDatePickerType.Datetime,
                        clearable = true,
                        defaultTimeResolver = { timestamp, _, _ ->
                            if (timestamp < System.currentTimeMillis()) "23:59:59" else "00:00:00"
                        },
                    )
                    NativeDatePicker(
                        type = NativeDatePickerType.Datetimerange,
                        clearable = true,
                        rangeDefaultTime = "13:22:11" to "16:00:00",
                    )
                    """.trimIndent()
                }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(type = NativeDatePickerType.Datetime, clearable = true, defaultTime = "13:22:11")
                        NativeDatePicker(
                            type = NativeDatePickerType.Datetime,
                            clearable = true,
                            defaultTimeResolver = { timestamp, _, _ ->
                                if (timestamp < System.currentTimeMillis()) "23:59:59" else "00:00:00"
                            },
                        )
                        NativeDatePicker(type = NativeDatePickerType.Datetimerange, clearable = true, rangeDefaultTime = "13:22:11" to "16:00:00")
                    }
                },
                datePickerCard("禁用", "禁用状态下不能打开弹层，也不能清空和选择。", {
                    """
                    var disabled by remember { mutableStateOf(true) }
                    NativeDatePicker(type = NativeDatePickerType.Date, disabled = disabled)
                    NativeDatePicker(type = NativeDatePickerType.Datetime, disabled = disabled)
                    NativeDatePicker(type = NativeDatePickerType.Daterange, disabled = disabled)
                    NativeDatePicker(type = NativeDatePickerType.Datetimerange, disabled = disabled)
                    NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
                    """.trimIndent()
                }) {
                    var disabled by remember { mutableStateOf(true) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(type = NativeDatePickerType.Date, disabled = disabled)
                        NativeDatePicker(type = NativeDatePickerType.Datetime, disabled = disabled)
                        NativeDatePicker(type = NativeDatePickerType.Daterange, disabled = disabled)
                        NativeDatePicker(type = NativeDatePickerType.Datetimerange, disabled = disabled)
                        NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
                    }
                },
                datePickerCard("禁用特定时间", "支持分别禁用日期和时间。", {
                    """
                    val zoneId = ZoneId.systemDefault()
                    NativeDatePicker(
                        type = NativeDatePickerType.Date,
                        defaultValue = System.currentTimeMillis(),
                        isDateDisabled = { ts ->
                            Instant.ofEpochMilli(ts).atZone(zoneId).dayOfMonth < 15
                        },
                    )
                    NativeDatePicker(
                        type = NativeDatePickerType.Datetime,
                        defaultValue = System.currentTimeMillis(),
                        isDateDisabled = { ts ->
                            Instant.ofEpochMilli(ts).atZone(zoneId).dayOfMonth < 15
                        },
                        isTimeDisabled = {
                            val day = Instant.ofEpochMilli(it).atZone(zoneId).dayOfMonth
                            NativeDatePickerDisabledTime(
                                isHourDisabled = { hour -> day >= 15 && hour < 12 },
                            )
                        },
                    )
                    NativeDatePicker(
                        type = NativeDatePickerType.Daterange,
                        defaultValue = System.currentTimeMillis() to (System.currentTimeMillis() + 86400000L),
                        isRangeDateDisabled = { ts, position, range ->
                            val day = 24 * 60 * 60 * 1000L
                            range != null && if (position == NativeDateRangePosition.Start) {
                                range.second - ts <= day * 6
                            } else {
                                ts - range.first <= day * 6
                            }
                        },
                    )
                    """.trimIndent()
                }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(
                            type = NativeDatePickerType.Date,
                            defaultValue = System.currentTimeMillis(),
                            isDateDisabled = { ts ->
                                Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()).dayOfMonth < 15
                            },
                        )
                        NativeDatePicker(
                            type = NativeDatePickerType.Datetime,
                            defaultValue = System.currentTimeMillis(),
                            isDateDisabled = { ts ->
                                Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()).dayOfMonth < 15
                            },
                            isTimeDisabled = {
                                val day = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).dayOfMonth
                                NativeDatePickerDisabledTime(
                                    isHourDisabled = { hour -> day >= 15 && hour < 12 },
                                )
                            },
                        )
                        NativeDatePicker(
                            type = NativeDatePickerType.Daterange,
                            defaultValue = System.currentTimeMillis() to (System.currentTimeMillis() + 86400000L),
                            isRangeDateDisabled = { ts, position, range ->
                                val day = 24 * 60 * 60 * 1000L
                                range != null && if (position == NativeDateRangePosition.Start) {
                                    range.second - ts <= day * 6
                                } else {
                                    ts - range.first <= day * 6
                                }
                            },
                        )
                    }
                },
                datePickerCard("操作", "不同类型支持不同的底部操作。", {
                    """
                    NativeDatePicker(type = NativeDatePickerType.Date, actions = listOf(NativeDatePickerAction.Now))
                    NativeDatePicker(type = NativeDatePickerType.Datetime, defaultValue = 1183135260000L, actions = listOf(NativeDatePickerAction.Now))
                    NativeDatePicker(type = NativeDatePickerType.Daterange, updateValueOnClose = true, actions = emptyList())
                    NativeDatePicker(type = NativeDatePickerType.Datetimerange, updateValueOnClose = true, actions = listOf(NativeDatePickerAction.Clear))
                    """.trimIndent()
                }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(type = NativeDatePickerType.Date, actions = listOf(NativeDatePickerAction.Now))
                        NativeDatePicker(type = NativeDatePickerType.Datetime, defaultValue = demoTimestamp, actions = listOf(NativeDatePickerAction.Now))
                        NativeDatePicker(type = NativeDatePickerType.Daterange, updateValueOnClose = true, actions = emptyList())
                        NativeDatePicker(type = NativeDatePickerType.Datetimerange, updateValueOnClose = true, actions = listOf(NativeDatePickerAction.Clear))
                    }
                },
                datePickerCard("快捷选项", "支持自定义快捷按钮。", {
                    """
                    var ts1 by remember { mutableStateOf<Any?>(null) }
                    var ts2 by remember { mutableStateOf<Any?>(1183135260000L) }
                    var range1 by remember { mutableStateOf<Any?>(null) }
                    var range2 by remember { mutableStateOf<Any?>(null) }
                    val shortcuts = mapOf(
                        "亲爱的生日" to 1631203200000L,
                        "派对日" to 1629216000000L,
                        "昨天" to { System.currentTimeMillis() - 24 * 60 * 60 * 1000L },
                    )
                    val rangeShortcuts = mapOf(
                        "快乐假期" to (1629216000000L to 1631203200000L),
                        "近 2 小时" to {
                            val now = System.currentTimeMillis()
                            now - 2 * 60 * 60 * 1000L to now
                        },
                    )
                    // 悬浮快捷按钮会先预览候选值，点击后才提交。
                    NativeDatePicker(value = ts1, onUpdateValue = { raw, _ -> ts1 = raw }, type = NativeDatePickerType.Date, shortcuts = shortcuts)
                    NativeDatePicker(value = ts2, onUpdateValue = { raw, _ -> ts2 = raw }, type = NativeDatePickerType.Datetime, shortcuts = shortcuts)
                    NativeDatePicker(value = range1, onUpdateValue = { raw, _ -> range1 = raw }, type = NativeDatePickerType.Daterange, shortcuts = rangeShortcuts, updateValueOnClose = true)
                    NativeDatePicker(value = range2, onUpdateValue = { raw, _ -> range2 = raw }, type = NativeDatePickerType.Datetimerange, shortcuts = rangeShortcuts)
                    """.trimIndent()
                }) {
                    var ts1 by remember { mutableStateOf<Any?>(null) }
                    var ts2 by remember { mutableStateOf<Any?>(1183135260000L) }
                    var range1 by remember { mutableStateOf<Any?>(null) }
                    var range2 by remember { mutableStateOf<Any?>(null) }
                    val shortcuts = remember {
                        mapOf<String, Any>(
                            "亲爱的生日" to 1631203200000L,
                            "派对日" to 1629216000000L,
                            "昨天" to { System.currentTimeMillis() - 24 * 60 * 60 * 1000L },
                        )
                    }
                    val rangeShortcuts = remember {
                        mapOf<String, Any>(
                            "快乐假期" to (1629216000000L to 1631203200000L),
                            "近 2 小时" to {
                                val now = System.currentTimeMillis()
                                now - 2 * 60 * 60 * 1000L to now
                            },
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(value = ts1, onUpdateValue = { raw, _ -> ts1 = raw }, type = NativeDatePickerType.Date, shortcuts = shortcuts)
                        NativeDatePicker(value = ts2, onUpdateValue = { raw, _ -> ts2 = raw }, type = NativeDatePickerType.Datetime, shortcuts = shortcuts)
                        NativeDatePicker(value = range1, onUpdateValue = { raw, _ -> range1 = raw }, type = NativeDatePickerType.Daterange, shortcuts = rangeShortcuts, updateValueOnClose = true)
                        NativeDatePicker(value = range2, onUpdateValue = { raw, _ -> range2 = raw }, type = NativeDatePickerType.Datetimerange, shortcuts = rangeShortcuts)
                    }
                },
                datePickerCard("事件", "blur、update:value、clear 和 confirm 都会回调。", {
                    """
                    var disabled by remember { mutableStateOf(false) }
                    NativeDatePicker(
                        type = NativeDatePickerType.Datetime,
                        disabled = disabled,
                        onBlur = { pushDatePickerMessage(onPushMessage, "Blur-1") },
                        onUpdateValue = { raw, _ ->
                            pushDatePickerMessage(onPushMessage, "Change-1 ${'$'}raw")
                        },
                    )
                    NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
                    """.trimIndent()
                }) {
                    var disabled by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(type = NativeDatePickerType.Datetime, disabled = disabled, onBlur = { pushDatePickerMessage(onPushMessage, "Blur-1") }, onUpdateValue = { raw, _ -> pushDatePickerMessage(onPushMessage, "Change-1 $raw") })
                        NativeDatePicker(type = NativeDatePickerType.Date, disabled = disabled, onBlur = { pushDatePickerMessage(onPushMessage, "Blur-2") }, onUpdateValue = { raw, _ -> pushDatePickerMessage(onPushMessage, "Change-2 $raw") })
                        NativeDatePicker(type = NativeDatePickerType.Datetimerange, disabled = disabled, onBlur = { pushDatePickerMessage(onPushMessage, "Blur-3") }, onUpdateValue = { raw, _ -> pushDatePickerMessage(onPushMessage, "Change-3 $raw") })
                        NativeDatePicker(type = NativeDatePickerType.Daterange, disabled = disabled, onBlur = { pushDatePickerMessage(onPushMessage, "Blur-4") }, onUpdateValue = { raw, _ -> pushDatePickerMessage(onPushMessage, "Change-4 $raw") })
                        NativeDatePicker(type = NativeDatePickerType.Daterange, disabled = disabled, onClear = { pushDatePickerMessage(onPushMessage, "Clear-5") }, onConfirm = { raw, _ -> pushDatePickerMessage(onPushMessage, "Confirm-5 $raw") })
                        NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
                    }
                },
                datePickerCard("格式化", "用 format 改变输入框文本，也可以调整面板标题和星期文本。", {
                    """
                    var one by remember { mutableStateOf<Any?>(null) }
                    var two by remember { mutableStateOf<Any?>(1183135260000L) }
                    NativeDatePicker(
                        value = one,
                        onUpdateValue = { raw, _ -> one = raw },
                        type = NativeDatePickerType.Datetime,
                        format = "yyyy/MM/dd - HH:mm",
                        clearable = true,
                    )
                    NativeDatePicker(
                        value = two,
                        onUpdateValue = { raw, _ -> two = raw },
                        type = NativeDatePickerType.Datetime,
                        format = "yyyy/MM/dd - HH:mm",
                        clearable = true,
                    )
                    NativeDatePicker(
                        type = NativeDatePickerType.Date,
                        calendarDayFormat = "E",
                        calendarHeaderMonthFormat = "MMM",
                        calendarHeaderYearFormat = "yyyy",
                        calendarHeaderMonthBeforeYear = true,
                    )
                    """.trimIndent()
                }) {
                    var one by remember { mutableStateOf<Any?>(null) }
                    var two by remember { mutableStateOf<Any?>(demoTimestamp) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(value = one, onUpdateValue = { raw, _ -> one = raw }, type = NativeDatePickerType.Datetime, format = "yyyy/MM/dd - HH:mm", clearable = true)
                        NativeDatePicker(value = two, onUpdateValue = { raw, _ -> two = raw }, type = NativeDatePickerType.Datetime, format = "yyyy/MM/dd - HH:mm", clearable = true)
                        NativeDatePicker(
                            type = NativeDatePickerType.Date,
                            calendarDayFormat = "E",
                            calendarHeaderMonthFormat = "MMM",
                            calendarHeaderYearFormat = "yyyy",
                            calendarHeaderMonthBeforeYear = true,
                        )
                    }
                },
                datePickerCard("额外内容", "使用 footer 插槽追加面板底部内容。", {
                    """
                    NativeDatePicker(
                        type = NativeDatePickerType.Date,
                        footer = { Text("extra footer") },
                    )
                    NativeDatePicker(
                        type = NativeDatePickerType.Datetime,
                        footer = { Text("extra footer") },
                    )
                    """.trimIndent()
                }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(type = NativeDatePickerType.Date, footer = { Text("extra footer") })
                        NativeDatePicker(type = NativeDatePickerType.Datetime, footer = { Text("extra footer") })
                        NativeDatePicker(type = NativeDatePickerType.Daterange, footer = { Text("extra footer") })
                        NativeDatePicker(type = NativeDatePickerType.Datetimerange, footer = { Text("extra footer") })
                    }
                },
                datePickerCard("验证状态", "输入状态可以脱离表单使用。", {
                    """
                    NativeDatePicker(type = NativeDatePickerType.Date, status = NativeStatus.Warning)
                    NativeDatePicker(type = NativeDatePickerType.Date, status = NativeStatus.Error)
                    """.trimIndent()
                }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(status = NativeStatus.Warning)
                        NativeDatePicker(status = NativeStatus.Error)
                    }
                },
                datePickerCard("表单校验", "在表单中配合校验规则使用日期选择器。", {
                    """
                    var date by remember { mutableStateOf<Any?>(null) }
                    NativeForm {
                        NativeFormItem(
                            label = "产检时间",
                            path = "date",
                            value = date,
                            rule = NativeFormRule(
                                required = true,
                                type = "number",
                                trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Change),
                                message = "请选择日期",
                            ),
                        ) { state ->
                            NativeDatePicker(
                                value = date,
                                onUpdateValue = { raw, _ -> date = raw },
                                type = NativeDatePickerType.Date,
                                clearable = true,
                                status = state.inputStatus,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    """.trimIndent()
                }) {
                    var date by remember { mutableStateOf<Any?>(null) }
                    NativeForm {
                        NativeFormItem(
                            label = demoStaticText("产检时间"),
                            path = "date",
                            value = date,
                            rule = NativeFormRule(
                                required = true,
                                type = "number",
                                trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Change),
                                message = demoStaticText("请选择日期"),
                            ),
                        ) { state ->
                            NativeDatePicker(
                                value = date,
                                onUpdateValue = { raw, _ -> date = raw },
                                type = NativeDatePickerType.Date,
                                clearable = true,
                                status = state.inputStatus,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    DateValueText(date)
                },
                datePickerCard("图标", "支持输入框图标、范围分隔图标和面板翻页图标。", {
                    """
                    NativeDatePicker(
                        value = null,
                        onUpdateValue = { _, _ -> },
                        type = NativeDatePickerType.Date,
                        dateIcon = { DatePickerSvgIcon("ionicons5:RocketOutline") },
                        prevYearIcon = { DatePickerSvgIcon("ionicons5:ChevronBackCircle") },
                        prevMonthIcon = { DatePickerSvgIcon("ionicons5:ChevronBackCircleOutline") },
                        nextMonthIcon = { DatePickerSvgIcon("ionicons5:ChevronForwardCircleOutline") },
                        nextYearIcon = { DatePickerSvgIcon("ionicons5:ChevronForwardCircle") },
                    )
                    NativeDatePicker(
                        value = null,
                        onUpdateValue = { _, _ -> },
                        type = NativeDatePickerType.Daterange,
                        dateIcon = { DatePickerSvgIcon("ionicons5:RocketOutline") },
                        separator = "to",
                    )
                    NativeDatePicker(
                        value = null,
                        onUpdateValue = { _, _ -> },
                        type = NativeDatePickerType.Daterange,
                        dateIcon = { DatePickerSvgIcon("ionicons5:RocketOutline") },
                        separatorContent = { DatePickerSvgIcon("ionicons5:TrendingUpSharp") },
                    )
                    """.trimIndent()
                }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(
                            type = NativeDatePickerType.Date,
                            dateIcon = { DatePickerSvgIcon("ionicons5:RocketOutline") },
                            prevYearIcon = { DatePickerSvgIcon("ionicons5:ChevronBackCircle") },
                            prevMonthIcon = { DatePickerSvgIcon("ionicons5:ChevronBackCircleOutline") },
                            nextMonthIcon = { DatePickerSvgIcon("ionicons5:ChevronForwardCircleOutline") },
                            nextYearIcon = { DatePickerSvgIcon("ionicons5:ChevronForwardCircle") },
                        )
                        NativeDatePicker(
                            type = NativeDatePickerType.Daterange,
                            dateIcon = { DatePickerSvgIcon("ionicons5:RocketOutline") },
                            separator = "to",
                        )
                        NativeDatePicker(
                            type = NativeDatePickerType.Daterange,
                            dateIcon = { DatePickerSvgIcon("ionicons5:RocketOutline") },
                            separatorContent = { DatePickerSvgIcon("ionicons5:TrendingUpSharp") },
                        )
                    }
                },
                datePickerCard("只使用面板", "panel 模式只渲染面板本体。", {
                    """
                    NativeDatePicker(
                        panel = true,
                        type = NativeDatePickerType.Date,
                    )
                    """.trimIndent()
                }) {
                    NativeDatePicker(panel = true, type = NativeDatePickerType.Date)
                },
                datePickerCard("选完年、月后关闭面板", "fastYearSelect 和 fastMonthSelect 可以缩短选择路径。", {
                    """
                    NativeDatePicker(
                        type = NativeDatePickerType.Date,
                        fastYearSelect = true,
                        fastMonthSelect = true,
                    )
                    NativeDatePicker(
                        type = NativeDatePickerType.Datetime,
                        fastYearSelect = true,
                        fastMonthSelect = true,
                    )
                    """.trimIndent()
                }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(type = NativeDatePickerType.Date, fastYearSelect = true, fastMonthSelect = true)
                        NativeDatePicker(type = NativeDatePickerType.Datetime, fastYearSelect = true, fastMonthSelect = true)
                        NativeDatePicker(type = NativeDatePickerType.Daterange, fastYearSelect = true, fastMonthSelect = true)
                        NativeDatePicker(type = NativeDatePickerType.Datetimerange, fastYearSelect = true, fastMonthSelect = true)
                    }
                },
                datePickerCard("关闭时更新值", "updateValueOnClose 为 true 时，在收起面板时再提交。", {
                    """
                    var updateValueOnClose by remember { mutableStateOf(true) }
                    NativeDatePicker(
                        type = NativeDatePickerType.Datetime,
                        defaultValue = System.currentTimeMillis(),
                        updateValueOnClose = updateValueOnClose,
                    )
                    NativeDatePicker(
                        type = NativeDatePickerType.Daterange,
                        defaultValue = System.currentTimeMillis() to System.currentTimeMillis(),
                        updateValueOnClose = updateValueOnClose,
                    )
                    NativeDatePicker(
                        type = NativeDatePickerType.Datetimerange,
                        defaultValue = System.currentTimeMillis() to System.currentTimeMillis(),
                        updateValueOnClose = updateValueOnClose,
                    )
                    NativeSwitch(value = updateValueOnClose, onValueChange = { updateValueOnClose = it as Boolean })
                    """.trimIndent()
                }) {
                    var updateValueOnClose by remember { mutableStateOf(true) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeDatePicker(type = NativeDatePickerType.Datetime, defaultValue = System.currentTimeMillis(), updateValueOnClose = updateValueOnClose)
                        NativeDatePicker(type = NativeDatePickerType.Daterange, defaultValue = System.currentTimeMillis() to System.currentTimeMillis(), updateValueOnClose = updateValueOnClose)
                        NativeDatePicker(type = NativeDatePickerType.Datetimerange, defaultValue = System.currentTimeMillis() to System.currentTimeMillis(), updateValueOnClose = updateValueOnClose)
                        NativeSwitch(value = updateValueOnClose, onValueChange = { updateValueOnClose = it as Boolean })
                    }
                },
                datePickerCard("手动 focus & blur", "通过控制器聚焦，示例按钮一秒后失效。", {
                    """
                    val controller = rememberNativeDatePickerController()
                    NativeButton(text = "聚焦，一秒后失效", onClick = { controller.focus() })
                    NativeDatePicker(
                        controller = controller,
                        modifier = Modifier.width(200.dp),
                    )
                    """.trimIndent()
                }) {
                    val controller = rememberNativeDatePickerController()
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        NativeButton(
                            text = demoText("聚焦，一秒后失效"),
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { controller.focus() },
                        )
                        NativeDatePicker(controller = controller, modifier = Modifier.width(200.dp))
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeDatePicker API",
        rows = listOf(
            DocApiRow("value / defaultValue", "Any?", "null", "单值使用 Long 时间戳，范围使用 Pair<Long, Long>。"),
            DocApiRow("formattedValue / defaultFormattedValue", "Any?", "null", "格式化值；范围使用 Pair<String, String>。"),
            DocApiRow("type", "NativeDatePickerType", "Date", "date / datetime / daterange / datetimerange / month / monthrange / year / yearrange / quarter / quarterrange / week。"),
            DocApiRow("show / defaultShow", "Boolean", "false", "受控或非受控的弹层显示状态。"),
            DocApiRow("clearable", "Boolean", "false", "是否可清除。"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false。"),
            DocApiRow("bordered", "Boolean", "true", "边框显示状态，对应 Naive UI bordered。"),
            DocApiRow("inputReadonly", "Boolean", "true", "是否把触发器作为只读输入；Compose 当前不做完整文本编辑，参数保留用于和 Naive UI API 对齐。"),
            DocApiRow("placement", "NativeDatePickerPlacement", "BottomStart", "弹层位置。"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem，最终默认 Medium。"),
            DocApiRow("status", "NativeStatus?", "null", "显式值优先；null 时继承 FormItem 校验状态，最终默认 Default。"),
            DocApiRow("placeholder / startPlaceholder / endPlaceholder", "String?", "NativeDateLocale", "占位文本默认读取 NativeLocale.date。"),
            DocApiRow("separator", "String?", "null", "范围输入框中 start 和 end 之间的分隔符；null 时使用内置图标。"),
            DocApiRow("format / valueFormat", "String", "随 type 变化", "展示格式和绑定格式。"),
            DocApiRow("dateFormat / timePickerFormat", "String?", "NativeDateLocale / HH:mm:ss", "面板内日期输入框和时间选择器的显示格式；dateFormat 为空时读取当前 locale 的默认格式，timePickerFormat 为空时使用 HH:mm:ss。"),
            DocApiRow("calendarDayFormat", "String?", "null", "面板星期标题格式，按当前 locale 渲染。"),
            DocApiRow("calendarHeaderYearFormat / calendarHeaderMonthFormat", "String?", "null", "面板标题中的年、月格式。"),
            DocApiRow("calendarHeaderMonthBeforeYear / calendarHeaderMonthYearSeparator", "Boolean? / String", "null / \" \"", "控制面板标题中月与年的顺序和分隔符。"),
            DocApiRow("monthFormat / yearFormat / quarterFormat", "String", "M / y / 'Q'Q", "月份、年份、季度列文本格式。"),
            DocApiRow("yearRange", "Pair<Int, Int>", "1901 to 2100", "年份面板可选范围。"),
            DocApiRow("panel", "Boolean", "false", "只使用面板。"),
            DocApiRow("actions", "List<NativeDatePickerAction>?", "按 type 默认", "clear 只在 clearable=true 的默认 actions 中出现；传 emptyList() 可隐藏底部操作。"),
            DocApiRow("shortcuts", "Map<String, Any>?", "null", "Naive UI 的 ranges 在 Compose 中并入 shortcuts；范围值使用 Pair<Long, Long> 或 lambda，悬浮会预览候选值。"),
            DocApiRow("footer", "Composable slot", "null", "面板底部额外内容。"),
            DocApiRow("dateIcon / separatorContent", "Composable slot", "null", "自定义输入框右侧日期图标和范围分隔图标。"),
            DocApiRow("prevYearIcon / prevMonthIcon / nextMonthIcon / nextYearIcon", "Composable slot", "null", "自定义面板翻页图标。"),
            DocApiRow("closeOnSelect / updateValueOnClose", "Boolean", "false", "daterange 在第二次选择后可自动关闭；updateValueOnClose 为 true 时关闭时再提交。"),
            DocApiRow("fastYearSelect / fastMonthSelect", "Boolean", "false", "快速选择年份和月份。"),
            DocApiRow("defaultCalendarStartTime / defaultCalendarEndTime", "Long?", "null", "面板默认展示月份；范围模式可以分别控制左右日历。"),
            DocApiRow("bindCalendarMonths", "Boolean", "false", "范围面板左右月份是否保持连续。"),
            DocApiRow("firstDayOfWeek", "Int?", "NativeDateLocale", "日历一周开始日，和 Naive UI 一致：0 表示周一，6 表示周日。"),
            DocApiRow("defaultTime / rangeDefaultTime", "String / Pair<String?, String?>", "null", "默认时间。"),
            DocApiRow("defaultTimeResolver", "((Long, NativeDateRangePosition?, NativeDateRangeValue?) -> String?)?", "null", "按当前候选值动态计算默认时间。"),
            DocApiRow("isDateDisabled / isRangeDateDisabled", "callback", "null", "单值和范围日期禁用回调。"),
            DocApiRow("isTimeDisabled / isRangeTimeDisabled", "callback", "null", "单值和范围时间禁用回调。"),
            DocApiRow("controller", "NativeDatePickerController?", "null", "focus / blur / open / close。"),
            DocApiRow("未完全照搬", "to / timePickerProps / DOM slot ref / input editing", "-", "这些浏览器/DOM 或完整文本输入能力当前没有 1:1 实现；Compose 侧使用 placement、slot 和面板选择表达。"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateValue", "((Any?, Any?) -> Unit)?", "null", "回传原始值和格式化值。"),
            DocApiRow("onUpdateFormattedValue", "((Any?, Any?) -> Unit)?", "null", "回传格式化值和原始值。"),
            DocApiRow("onClear / onConfirm", "回调", "null", "清除和确认事件。"),
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "焦点事件。"),
            DocApiRow("onUpdateShow", "((Boolean) -> Unit)?", "null", "弹层显示状态事件。"),
            DocApiRow("onPrevMonth / onNextMonth / onPrevYear / onNextYear", "(() -> Unit)?", "null", "面板翻页事件。"),
        ),
    )

}

private fun datePickerCard(
    title: String,
    description: String,
    code: () -> String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

@Composable
private fun DateValueText(value: Any?) {
    Text(
        text = value.toString(),
        color = NativeThemeDefaults.palette.textMuted,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
    )
}

@Composable
private fun DatePickerSvgIcon(key: String) {
    DemoXIcon(
        key = key,
        size = 16.dp,
        tint = NativeThemeDefaults.palette.textMuted,
    )
}

private fun pushDatePickerMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
) {
    onPushMessage?.invoke(NativeMessageItem(0L, content, type = NativeMessageType.Info))
}

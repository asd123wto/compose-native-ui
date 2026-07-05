package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.NativeCalendar
import xyz.labmem.compose.nativeui.components.NativeMessageItem
import xyz.labmem.compose.nativeui.components.NativeMessageType
import xyz.labmem.compose.nativeui.theme.*
import java.time.LocalDate
import java.time.ZoneId

private val CalendarZone: ZoneId = ZoneId.systemDefault()

private fun calendarDemoTitleKey(id: String): String = "demo.pages.calendar.demos.$id.title"

private fun calendarDemoDescriptionKey(id: String): String = "demo.pages.calendar.demos.$id.description"

private fun calendarApiSectionKey(id: String): String = "demo.pages.calendar.apiSections.$id"

@Composable
@ReadOnlyComposable
private fun calendarMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = "demo.pages.calendar.$key", fallback = fallback)

private fun calendarApiRow(
    section: String,
    key: String,
    name: String,
    type: String,
    defaultValue: String,
    description: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = description,
    descriptionKey = "demo.pages.calendar.api.$section.$key",
)

@Composable
fun CalendarPageAdvanced(onPushMessage: (NativeMessageItem) -> Unit) {
    DocPageHeader(
        title = "日历 Calendar",
        subtitle = "时间过的快。",
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                calendarCard("basic", "基础用法", "一个普通的日历。", calendarBasicCode()) {
                    CalendarBasicDemo(onPushMessage)
                },
                calendarCard("header", "自定义标题", "使用 header slot 自定义年月标题。", calendarHeaderCode()) {
                    CalendarHeaderDemo()
                },
                calendarCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.calendar 覆盖高度、圆角、边框和选中色。", calendarThemeCode()) {
                    CalendarThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Calendar Props",
        titleKey = calendarApiSectionKey("props"),
        rows = listOf(
            calendarApiRow("props", "value", "value", "Long?", "null", "受控选中日期的时间戳，单位为毫秒。"),
            calendarApiRow("props", "defaultValue", "defaultValue", "Long?", "null", "默认选中日期的时间戳，同时决定初始展示月份。"),
            calendarApiRow("props", "isDateDisabled", "isDateDisabled", "(Long) -> Boolean", "null", "日期禁用校验函数；返回 true 时该日期不可点击。"),
            calendarApiRow("props", "onPanelChange", "onPanelChange", "(NativeCalendarPanelInfo) -> Unit", "null", "切换月份面板时触发，month 从 1 开始。"),
            calendarApiRow("props", "onUpdateValue", "onUpdateValue", "(Long, NativeCalendarDateInfo) -> Unit", "null", "选中日期时触发，info.month 从 1 开始。"),
            calendarApiRow("props", "content", "content", "@Composable NativeCalendarCellScope.() -> Unit", "null", "每个日期单元格的默认 slot。"),
            calendarApiRow("props", "header", "header", "@Composable NativeCalendarHeaderScope.() -> Unit", "null", "日历标题 slot。"),
            calendarApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = calendarApiSectionKey("usage"),
        rows = listOf(
            calendarApiRow("usage", "cellScope", "NativeCalendarCellScope", "year/month/date/timestamp/state", "-", "日期单元格 slot scope，包含年月日、时间戳、是否本月、今天、选中和禁用状态。"),
            calendarApiRow("usage", "headerScope", "NativeCalendarHeaderScope", "year/month", "-", "标题 slot scope，month 从 1 开始。"),
            calendarApiRow("usage", "tokens", "NativeComponentThemeOverrides.calendar", "((NativeCalendarTokens) -> NativeCalendarTokens)?", "null", "可覆盖文字、边框、hover、今天、选中条、高度、padding 和字号 token。"),
            calendarApiRow("usage", "locale", "NativeLocale.date", "-", "-", "月份标题、星期标题、Today 文案和首日规则复用 DatePicker locale。"),
            calendarApiRow("usage", "methods", "Methods", "-", "-", "Calendar 没有命令式方法；切换月份和选中日期都通过状态与回调表达。"),
            calendarApiRow("usage", "dom", "DOM props", "-", "-", "Naive 的 class/style 与 DOM title 语义不作为 Compose API 暴露；使用 modifier、slot 和主题 token 表达。"),
        ),
    )
}

private fun calendarCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = calendarDemoTitleKey(id),
    descriptionKey = calendarDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun CalendarBasicDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    var value by remember {
        mutableStateOf(LocalDate.now(CalendarZone).plusDays(1).toStartOfDayTimestamp())
    }
    val selectedPrefix = calendarMessage("samples.selectedPrefix", "已选择")
    NativeCalendar(
        value = value,
        onUpdateValue = { next, info ->
            value = next
            onPushMessage(
                NativeMessageItem(
                    content = "$selectedPrefix ${info.year}-${info.month}-${info.date}",
                    type = NativeMessageType.Success,
                ),
            )
        },
        isDateDisabled = { timestamp ->
            timestamp.toLocalDate() == LocalDate.now(CalendarZone).minusDays(1)
        },
        content = {
            Text("${year}-${month}-${date}")
        },
    )
}

@Composable
private fun CalendarHeaderDemo() {
    NativeCalendar(
        defaultValue = LocalDate.now(CalendarZone).toStartOfDayTimestamp(),
        header = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = calendarMessage("samples.schedule", "排期"),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 22.sp,
                )
                Text(
                    text = "${year} / ${month.toString().padStart(2, '0')}",
                    color = NativeThemeDefaults.palette.textMuted,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                )
            }
        },
    )
}

@Composable
private fun CalendarThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    calendar = { tokens ->
                        tokens.copy(
                            height = 520.dp,
                            borderRadius = 8.dp,
                            borderColor = Color(0xFF9BC9B7),
                            barColor = Color(0xFF0E7A55),
                            dateColorCurrent = Color(0xFF0E7A55),
                            cellColorHover = Color(0xFFEAF6F1),
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeCalendar(
            defaultValue = LocalDate.now(CalendarZone).toStartOfDayTimestamp(),
        )
    }
}

private fun calendarBasicCode(): String = """
    var value by remember {
        mutableStateOf(LocalDate.now().plusDays(1).toStartOfDayTimestamp())
    }

    NativeCalendar(
        value = value,
        onUpdateValue = { next, info ->
            value = next
            message.success("${'$'}{info.year}-${'$'}{info.month}-${'$'}{info.date}")
        },
        isDateDisabled = { timestamp ->
            timestamp.toLocalDate() == LocalDate.now().minusDays(1)
        }
    ) {
        Text("${'$'}year-${'$'}month-${'$'}date")
    }
""".trimIndent()

private fun calendarHeaderCode(): String = """
    NativeCalendar(
        header = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "排期",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 22.sp
                )
                Text(
                    text = "${'$'}year / ${'$'}{month.toString().padStart(2, '0')}",
                    fontSize = 18.sp,
                    lineHeight = 22.sp
                )
            }
        }
    )
""".trimIndent()

private fun calendarThemeCode(): String = """
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    calendar = { tokens ->
                        tokens.copy(
                            height = 520.dp,
                            borderRadius = 8.dp,
                            borderColor = Color(0xFF9BC9B7),
                            barColor = Color(0xFF0E7A55),
                            dateColorCurrent = Color(0xFF0E7A55),
                            cellColorHover = Color(0xFFEAF6F1)
                        )
                    }
                )
            )
        )
    ) {
        NativeCalendar(defaultValue = LocalDate.now().toStartOfDayTimestamp())
    }
""".trimIndent()

private fun LocalDate.toStartOfDayTimestamp(): Long {
    return atStartOfDay(CalendarZone).toInstant().toEpochMilli()
}

private fun Long.toLocalDate(): LocalDate {
    return java.time.Instant.ofEpochMilli(this).atZone(CalendarZone).toLocalDate()
}

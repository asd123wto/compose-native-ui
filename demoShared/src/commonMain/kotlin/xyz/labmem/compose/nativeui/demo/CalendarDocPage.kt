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
        title = calendarMessage("title", "日历 Calendar"),
        subtitle = calendarMessage("subtitle", "时间过的快。"),
    )

    DocSection(title = calendarMessage("section.demos", "演示")) {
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
            calendarApiRow("props", "controlled", "controlled", "Boolean", "false", "显式受控模式；用于 value=null 但仍由调用方持有空选择的场景。"),
            calendarApiRow("props", "timeZone", "timeZone", "String?", "null", "日期和日界线使用的 IANA 时区；null 或无效 id 使用平台系统时区。"),
            calendarApiRow("props", "isDateDisabled", "isDateDisabled", "(Long) -> Boolean", "null", "日期禁用校验函数；返回 true 时该日期不可点击。"),
            calendarApiRow("props", "onPanelChange", "onPanelChange", "(NativeCalendarPanelInfo) -> Unit", "null", "切换月份面板时触发，month 从 1 开始。"),
            calendarApiRow("props", "onUpdateValue", "onUpdateValue", "(Long, NativeCalendarDateInfo) -> Unit", "null", "选中日期时触发，info.month 从 1 开始。"),
            calendarApiRow("props", "content", "content", "@Composable NativeCalendarCellScope.() -> Unit", "null", "每个日期单元格的默认 slot。"),
            calendarApiRow("props", "header", "header", "@Composable NativeCalendarHeaderScope.() -> Unit", "null", "日历标题 slot。"),
            calendarApiRow("props", "style", "style", "NativeCalendarStyle", "NativeCalendarStyle()", "按 root、header、grid、dateHeader、cell 公开 part 和日期状态解析局部 Modifier。"),
            calendarApiRow("props", "interactions", "interactions", "NativeCalendarInteractions", "NativeCalendarInteractions()", "按日期 timestamp/index 为单元格解析语义交互；选中和面板切换先执行。"),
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
            calendarApiRow("usage", "initialPanel", "Initial panel", "-", "-", "defaultValue 优先决定初始月份；没有 defaultValue 时使用非空 value，再回退到今天。后续 value 变化不会强制切换用户正在查看的面板。"),
            calendarApiRow("usage", "trailingContent", "Trailing content", "-", "-", "content 是最后一个参数，可用 NativeCalendar(...) { ... } 作为默认日期单元格 slot；header 必须命名传入。"),
            calendarApiRow("usage", "touchFeedback", "Touch feedback", "-", "-", "Desktop/鼠标 Web 使用 hover；Android 和触屏 Web 使用 press 背景反馈，并跳过无意义的 hover 监听。"),
            calendarApiRow("usage", "height", "Height", "-", "720.dp", "默认高度对齐 Naive 的 720px；窄屏或横屏移动端应通过 Modifier.height/heightIn 或 calendar token 约束。"),
            calendarApiRow("usage", "grid", "Grid", "-", "-", "面板按月份自动使用 4、5 或 6 行，即 28、35 或 42 个单元格；相邻月份日期可点击并切换面板。"),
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
        mutableStateOf(demoToday().plusDays(1).toStartOfDayTimestamp())
    }
    val selectedPrefix = calendarMessage("samples.selectedPrefix", "已选择")
    NativeCalendar(
        value = value,
        controlled = true,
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
            demoDateFromTimestamp(timestamp) == demoToday().minusDays(1)
        },
        content = {
            Text("${year}-${month}-${date}")
        },
    )
}

@Composable
private fun CalendarHeaderDemo() {
    NativeCalendar(
        defaultValue = demoToday().toStartOfDayTimestamp(),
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
            defaultValue = demoToday().toStartOfDayTimestamp(),
        )
    }
}

private fun calendarBasicCode(): String = """
    @Composable
    fun BookingCalendar(
        selectedDay: Long?,
        disabledDays: Set<Long>,
        onSelectedDayChange: (Long) -> Unit
    ) {
        NativeCalendar(
            value = selectedDay,
            controlled = true,
            timeZone = "Asia/Shanghai",
            isDateDisabled = { timestamp -> timestamp in disabledDays },
            onUpdateValue = { timestamp, info ->
                onSelectedDayChange(timestamp)
                message.success("${'$'}{info.year}-${'$'}{info.month}-${'$'}{info.date}")
            }
        ) {
            Text("${'$'}year-${'$'}month-${'$'}date")
        }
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
        NativeCalendar()
    }
""".trimIndent()

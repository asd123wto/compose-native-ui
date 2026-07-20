package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.NativeSpace
import xyz.labmem.compose.nativeui.components.NativeTime
import xyz.labmem.compose.nativeui.components.NativeTimeType
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
@ReadOnlyComposable
private fun timeMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun timeDemoTitleKey(id: String): String = "demo.time.demos.$id.title"

private fun timeDemoDescriptionKey(id: String): String = "demo.time.demos.$id.description"

private fun timeApiSectionKey(id: String): String = "demo.time.apiSections.$id"

private fun timeApiRow(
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
    descriptionKey = "demo.time.api.$section.$key",
)

@Composable
fun TimePageAdvanced() {
    DocPageHeader(
        title = "时间 Time",
        subtitle = "Time 提供一些基本的时间格式化功能。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                timeCard("basic", "基础用法", "传入毫秒时间戳或 Date 对应的毫秒值。", timeBasicCode()) {
                    TimeBasicDemo()
                },
                timeCard("type", "类型", "date、datetime 或 relative。", timeTypeCode()) {
                    TimeTypeDemo()
                },
                timeCard("format", "格式化", "使用格式化字符串控制输出。", timeFormatCode()) {
                    TimeFormatDemo()
                },
                timeCard("relative", "相对时间", "使用 strict 距离格式化相对时间。", timeRelativeCode()) {
                    TimeRelativeDemo()
                },
                timeCard("unix", "Unix 时间戳", "使用 unix=true 时，time 和 to 按秒级 Unix 时间戳解析。", timeUnixCode()) {
                    TimeUnixDemo()
                },
                timeCard("timezone", "时区", "通过 timeZone 使用 IANA 时区格式化当前时间。", timeTimezoneCode()) {
                    TimeTimezoneDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Time Props",
        titleKey = timeApiSectionKey("props"),
        rows = listOf(
            timeApiRow("props", "time", "time", "Long?", "Date.now()", "时间；默认使用组件组合时刻的当前时间。非 unix 模式下单位是毫秒。"),
            timeApiRow("props", "to", "to", "Long?", "Date.now()", "相对时间目标；默认使用组件组合时刻的当前时间。非 unix 模式下单位是毫秒。"),
            timeApiRow("props", "type", "type", "NativeTimeType", "Datetime", "时间类型：Date、Datetime 或 Relative。"),
            timeApiRow("props", "unix", "unix", "Boolean", "false", "是否把 time / to 当成秒级 Unix 时间戳。"),
            timeApiRow("props", "format", "format", "String?", "null", "格式化字符串；非空时直接格式化 time，覆盖 type（包括 Relative）。"),
            timeApiRow("props", "timeZone", "timeZone", "String?", "null", "三端格式化均使用 IANA 时区，例如 Asia/Shanghai、America/New_York、UTC；null 使用平台系统时区。"),
            timeApiRow("props", "text", "text", "Boolean", "false", "Naive 的 DOM 渲染差异参数；Compose 没有 <time> 标签，保留为兼容 no-op。"),
            timeApiRow("props", "localeTag", "localeTag", "String?", "null", "格式化和相对时间文案语言；默认跟随当前 NativeTheme locale。"),
            timeApiRow("props", "style", "style", "TextStyle", "LocalTextStyle.current", "文本样式。"),
            timeApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ) + customizationApiRows("partStyle", "NativeTimeStyle", "NativeTimeInteractions"),
    )

    DocApiSection(
        title = "Formatting / Differences",
        titleKey = timeApiSectionKey("usage"),
        rows = listOf(
            timeApiRow("usage", "formatHelper", "formatNativeTime()", "(...) -> String", "-", "公共格式化函数，便于测试或在非 Composable 组合里复用。"),
            timeApiRow("usage", "dateFns", "format", "-", "-", "Naive UI 使用 date-fns format；三端共同支持 yyyy/yy、MMM/MM/M、dd/d、HH/H、hh/h、mm/m、ss/s、a 和单引号字面量。hh 是 12 小时制，复杂 date-fns token 不保证可移植。"),
            timeApiRow("usage", "relative", "Relative", "-", "-", "Naive 使用 date-fns formatDistanceStrict；Compose 侧提供年、月、日、小时、分钟、秒的 strict 距离和中英文后缀。"),
            timeApiRow("usage", "methods", "Methods", "-", "-", "Time 没有事件、controller 或命令式方法。"),
            timeApiRow("usage", "tokens", "Theme", "-", "-", "Time 没有独立视觉 token，文本样式继承当前 TextStyle / LocalContentColor。"),
        ),
    )
}

private fun timeCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = timeDemoTitleKey(id),
    descriptionKey = timeDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun TimeBasicDemo() {
    NativeSpace(vertical = true, size = 8.dp) {
        NativeTime(time = 0L)
        NativeTime(time = 0L)
    }
}

@Composable
private fun TimeTypeDemo() {
    NativeSpace(vertical = true, size = 8.dp) {
        NativeTime(time = 0L, type = NativeTimeType.Date)
        NativeTime(time = 0L, type = NativeTimeType.Datetime)
    }
}

@Composable
private fun TimeFormatDemo() {
    NativeSpace(vertical = true, size = 8.dp) {
        NativeTime(time = 0L, format = "yyyy-MM-dd")
        NativeTime(time = 0L, format = "yyyy-MM-dd hh:mm")
        NativeTime(time = 0L, format = "yyyy-MM-dd hh:mm:ss")
    }
}

@Composable
private fun TimeRelativeDemo() {
    NativeSpace(vertical = true, size = 8.dp) {
        NativeTime(time = 0L, to = 86_400_000L, type = NativeTimeType.Relative)
        NativeTime(time = 0L, to = 864_000_000L, type = NativeTimeType.Relative)
        NativeTime(time = 0L, to = 8_640_000_000L, type = NativeTimeType.Relative)
    }
}

@Composable
private fun TimeUnixDemo() {
    NativeSpace(vertical = true, size = 8.dp) {
        NativeTime(time = 4_320_000_000L, to = 8_640_000_000L)
        NativeTime(time = 4_320_000L, to = 8_640_000L, unix = true)
        NativeTime(time = 4_320_000_000L, format = "yyyy-MM-dd hh:mm:ss")
        NativeTime(time = 4_320_000L, format = "yyyy-MM-dd hh:mm:ss", unix = true)
    }
}

@Composable
private fun TimeTimezoneDemo() {
    NativeSpace(vertical = true, size = 8.dp) {
        Text(timeMessage("demo.time.samples.shanghai", "上海"))
        NativeTime(timeZone = "Asia/Shanghai")
        Text(timeMessage("demo.time.samples.pittsburgh", "匹兹堡"))
        NativeTime(timeZone = "America/New_York")
        Text("UTC")
        NativeTime(timeZone = "UTC")
    }
}

private fun timeBasicCode(): String = """
    NativeSpace(vertical = true, size = 8.dp) {
        NativeTime(time = 0L)
        NativeTime(time = 0L)
    }
""".trimIndent()

private fun timeTypeCode(): String = """
    NativeSpace(vertical = true, size = 8.dp) {
        NativeTime(time = 0L, type = NativeTimeType.Date)
        NativeTime(time = 0L, type = NativeTimeType.Datetime)
    }
""".trimIndent()

private fun timeFormatCode(): String = """
    NativeSpace(vertical = true, size = 8.dp) {
        NativeTime(time = 0L, format = "yyyy-MM-dd")
        NativeTime(time = 0L, format = "yyyy-MM-dd hh:mm")
        NativeTime(time = 0L, format = "yyyy-MM-dd hh:mm:ss")
    }
""".trimIndent()

private fun timeRelativeCode(): String = """
    NativeSpace(vertical = true, size = 8.dp) {
        NativeTime(time = 0L, to = 86_400_000L, type = NativeTimeType.Relative)
        NativeTime(time = 0L, to = 864_000_000L, type = NativeTimeType.Relative)
        NativeTime(time = 0L, to = 8_640_000_000L, type = NativeTimeType.Relative)
    }
""".trimIndent()

private fun timeUnixCode(): String = """
    NativeSpace(vertical = true, size = 8.dp) {
        NativeTime(time = 4_320_000_000L, to = 8_640_000_000L)
        NativeTime(time = 4_320_000L, to = 8_640_000L, unix = true)
        NativeTime(time = 4_320_000_000L, format = "yyyy-MM-dd hh:mm:ss")
        NativeTime(time = 4_320_000L, format = "yyyy-MM-dd hh:mm:ss", unix = true)
    }
""".trimIndent()

private fun timeTimezoneCode(): String = """
    NativeSpace(vertical = true, size = 8.dp) {
        Text("上海")
        NativeTime(timeZone = "Asia/Shanghai")
        Text("匹兹堡")
        NativeTime(timeZone = "America/New_York")
        Text("UTC")
        NativeTime(timeZone = "UTC")
    }
""".trimIndent()

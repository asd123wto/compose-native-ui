package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.*

@Composable
@ReadOnlyComposable
private fun timelineMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun timelineDemoTitleKey(id: String): String = "demo.timeline.demos.$id.title"

private fun timelineDemoDescriptionKey(id: String): String = "demo.timeline.demos.$id.description"

private fun timelineApiSectionKey(id: String): String = "demo.timeline.apiSections.$id"

private fun timelineApiRow(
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
    descriptionKey = "demo.timeline.api.$section.$key",
)

@Composable
fun TimelinePageAdvanced() {
    DocPageHeader(
        title = timelineMessage("demo.timeline.title", "时间线 Timeline"),
        subtitle = timelineMessage("demo.timeline.subtitle", "这个世界有两个纬度：时间、事件。"),
    )

    DocSection(title = timelineMessage("demo.timeline.section.demos", "演示")) {
        DocCardGrid {
            listOf(
                timelineCard("basic", "基础用法", "展示不同类型、标题、内容、时间和虚线连接。", timelineBasicCode()) {
                    TimelineBasicDemo()
                },
                timelineCard("size", "大小", "Timeline 支持 medium 和 large 两种官方尺寸。", timelineSizeCode()) {
                    TimelineSizeDemo()
                },
                timelineCard("itemPlacement", "方向", "itemPlacement=Right 时，时间轴在右侧，内容右对齐。", timelineItemPlacementCode()) {
                    TimelineItemPlacementDemo()
                },
                timelineCard("horizontal", "水平", "horizontal 会切换为横向时间线，宽内容可配合 Scrollbar。", timelineHorizontalCode()) {
                    TimelineHorizontalDemo()
                },
                timelineCard("customizeIcon", "自定义图标", "通过 icon slot 自定义节点图标，也可以用 color 覆盖节点颜色。", timelineCustomizeIconCode()) {
                    TimelineCustomizeIconDemo()
                },
                timelineCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.timeline 覆盖颜色、间距和尺寸 token。", timelineThemeCode()) {
                    TimelineThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Timeline Props",
        titleKey = timelineApiSectionKey("props"),
        rows = listOf(
            timelineApiRow("props", "horizontal", "horizontal", "Boolean", "false", "是否使用水平时间线；横向内容按固有宽度排列，通常需要横向滚动容器。"),
            timelineApiRow("props", "iconSize", "iconSize", "Dp?", "null", "节点图标尺寸；未设置时跟随 size token。"),
            timelineApiRow("props", "itemPlacement", "itemPlacement", "NativeTimelineItemPlacement", "Left", "垂直时间线的物理节点方向：Left 或 Right；RTL 不反转，水平模式下不生效。"),
            timelineApiRow("props", "size", "size", "NativeSize", "Medium", "时间线尺寸；对齐 Naive 的 medium / large，Tiny 和 Small 按 Medium 视觉处理，标题轴点对齐会跟随系统 fontScale。"),
            timelineApiRow("props", "items", "items", "List<NativeTimelineItemSpec>", "-", "数据驱动入口，适合从列表渲染时间线。"),
            timelineApiRow("props", "style", "style", "NativeTimelineStyle", "NativeTimelineStyle()", "按 root、item、axis、line、marker、title、content、meta 公开 part 和状态解析局部 Modifier。"),
            timelineApiRow("props", "interactions", "interactions", "NativeTimelineInteractions", "NativeTimelineInteractions()", "按 timeline item key/index 为各公开 part 解析语义交互。"),
            timelineApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "TimelineItem Props / Slots",
        titleKey = timelineApiSectionKey("item"),
        rows = listOf(
            timelineApiRow("item", "title", "title", "String?", "null", "节点标题；也可以使用 header slot。"),
            timelineApiRow("item", "content", "content", "String?", "null", "节点内容；也可以使用 defaultContent slot。"),
            timelineApiRow("item", "time", "time", "Any?", "null", "节点时间或元信息，默认通过 toString 渲染；footer slot 优先。"),
            timelineApiRow("item", "color", "color", "Color?", "null", "只覆盖节点圆点边框或 icon 颜色，不改变连接线颜色。"),
            timelineApiRow("item", "lineType", "lineType", "NativeTimelineLineType", "Default", "当前节点通向下一个节点的连接线类型：Default 或 Dashed；最后一项不画线。"),
            timelineApiRow("item", "type", "type", "NativeTimelineItemType", "Default", "节点类型：Default、Success、Error、Warning、Info。"),
            timelineApiRow("item", "header", "header", "@Composable () -> Unit", "null", "自定义标题 slot，优先于 title。"),
            timelineApiRow("item", "icon", "icon", "@Composable () -> Unit", "null", "自定义节点图标 slot。"),
            timelineApiRow("item", "footer", "footer", "@Composable () -> Unit", "null", "自定义底部元信息 slot，优先于 time。"),
            timelineApiRow("item", "defaultContent", "defaultContent", "@Composable () -> Unit", "null", "自定义默认内容 slot，优先于 content。"),
            timelineApiRow("item", "key", "key", "Any?", "null", "动态列表的稳定唯一 key；插入或重排时保留自定义 slot 的 remember 状态。"),
        ),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = timelineApiSectionKey("usage"),
        rows = listOf(
            timelineApiRow("usage", "dsl", "NativeTimeline { item(...) }", "DSL", "-", "接近 Naive 父子结构的 Compose 声明入口。"),
            timelineApiRow("usage", "slotPriority", "Slot priority", "-", "-", "header/defaultContent/footer 分别优先于 title/content/time；icon 替换默认空心圆。"),
            timelineApiRow("usage", "fontScale", "Font scale", "-", "-", "marker 垂直位置使用 TextUnit 按当前 Density/fontScale 转换后的标题行高，Android 大字体不会错位。"),
            timelineApiRow("usage", "rtl", "RTL", "-", "-", "垂直 Left/Right 保持物理方向；横向时间线随布局方向排列，并向下一个 RTL item 正确延伸连接线。"),
            timelineApiRow("usage", "horizontalScroll", "Horizontal scroll", "-", "-", "horizontal 模式不会压缩 item；在窄屏使用 NativeScrollbar(xScrollable=true) 或 horizontalScroll。"),
            timelineApiRow("usage", "performance", "Performance", "-", "-", "Timeline 会组合全部 item；小型静态流程适合 DSL，频繁更新的数据列表应使用稳定的 NativeTimelineItemSpec 列表和唯一 key，超长历史应分页或分组。"),
            timelineApiRow("usage", "tokens", "NativeComponentThemeOverrides.timeline", "((NativeTimelineTokens) -> NativeTimelineTokens)?", "null", "可覆盖标题、内容、meta、线条、类型色、字号、间距和图标尺寸。"),
            timelineApiRow("usage", "nestedDebug", "nested-debug", "-", "-", "Naive 的 nested-debug 属于调试 demo，常规文档不展示；需要嵌套时可在 defaultContent slot 内放另一个 NativeTimeline。"),
            timelineApiRow("usage", "dom", "DOM props", "-", "-", "Naive 的 class/style 和 CSS 变量是 Web 能力，Compose 侧通过 modifier、slot 与主题 token 表达。"),
            timelineApiRow("usage", "methods", "Methods", "-", "-", "Timeline 没有事件、controller 或命令式方法。"),
        ),
    )
}

private fun timelineCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = timelineDemoTitleKey(id),
    descriptionKey = timelineDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun TimelineBasicDemo() {
    val samples = timelineSamples()
    NativeTimeline { demoTimelineItems(samples = samples, includeLast = true) }
}

@Composable
private fun TimelineSizeDemo() {
    val samples = timelineSamples()
    NativeTimeline(size = NativeSize.Large) { demoTimelineItems(samples = samples) }
}

@Composable
private fun TimelineItemPlacementDemo() {
    val samples = timelineSamples()
    NativeTimeline(itemPlacement = NativeTimelineItemPlacement.Right) {
        demoTimelineItems(samples = samples, errorText = samples.failure)
    }
}

@Composable
private fun TimelineHorizontalDemo() {
    NativeScrollbar(
        modifier = Modifier.height(150.dp),
        xScrollable = true,
        trigger = NativeScrollbarTrigger.None,
    ) {
        val samples = timelineSamples()
        NativeTimeline(horizontal = true) {
            demoTimelineItems(samples = samples, errorText = samples.failure)
        }
    }
}

@Composable
private fun TimelineCustomizeIconDemo() {
    val samples = timelineSamples()
    NativeTimeline(iconSize = 20.dp) {
        item(
            color = Color.Gray,
            content = samples.ah,
            icon = { DemoXIcon("ionicons5:CashOutline", size = 20.dp) },
        )
        item(
            type = NativeTimelineItemType.Success,
            title = samples.success,
            content = samples.successWhere,
            time = "2018-04-03 20:46",
            icon = { DemoXIcon("ionicons5:CashOutline", size = 20.dp) },
        )
        item(
            type = NativeTimelineItemType.Error,
            content = samples.errorWhere,
            time = "2018-04-03 20:46",
            icon = { DemoXIcon("ionicons5:CashOutline", size = 20.dp) },
        )
        item(
            type = NativeTimelineItemType.Warning,
            title = samples.warning,
            content = samples.warningWhere,
            time = "2018-04-03 20:46",
            icon = { DemoXIcon("ionicons5:CashOutline", size = 20.dp) },
        )
        item(
            type = NativeTimelineItemType.Info,
            title = samples.info,
            content = samples.yes,
            time = "2018-04-03 20:46",
            icon = { DemoXIcon("ionicons5:CashOutline", size = 20.dp) },
        )
    }
}

@Composable
private fun TimelineThemeDemo() {
    val palette = NativeThemeDefaults.palette
    val shipped = timelineMessage("demo.timeline.samples.shipped", "已发布")
    val shippedContent = timelineMessage("demo.timeline.samples.shippedContent", "版本进入灰度环境。")
    val review = timelineMessage("demo.timeline.samples.review", "复核")
    val reviewContent = timelineMessage("demo.timeline.samples.reviewContent", "设计、交互与 API 文档同步检查。")
    val observe = timelineMessage("demo.timeline.samples.observe", "观察")
    val observeContent = timelineMessage("demo.timeline.samples.observeContent", "继续观察边界场景。")
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    timeline = { tokens ->
                        tokens.copy(
                            titleTextColor = palette.primary,
                            lineColor = palette.primary.copy(alpha = 0.35f),
                            metaTextColor = palette.textMuted,
                            itemMarginBottom = 16.dp,
                            horizontalItemPaddingEnd = 28.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeTimeline {
            item(
                type = NativeTimelineItemType.Success,
                title = shipped,
                content = shippedContent,
                time = "09:30",
            )
            item(
                type = NativeTimelineItemType.Info,
                title = review,
                content = reviewContent,
                time = "10:15",
                lineType = NativeTimelineLineType.Dashed,
            )
            item(
                type = NativeTimelineItemType.Warning,
                title = observe,
                content = observeContent,
                time = "11:00",
            )
        }
    }
}

private fun NativeTimelineScope.demoTimelineItems(
    samples: TimelineSamples,
    includeLast: Boolean = false,
    errorText: String = samples.errorWhere,
) {
    item(content = samples.ah)
    item(
        type = NativeTimelineItemType.Success,
        title = samples.success,
        content = samples.successWhere,
        time = "2018-04-03 20:46",
    )
    item(
        type = NativeTimelineItemType.Error,
        content = errorText,
        time = "2018-04-03 20:46",
    )
    item(
        type = NativeTimelineItemType.Warning,
        title = samples.warning,
        content = samples.warningWhere,
        time = "2018-04-03 20:46",
    )
    item(
        type = NativeTimelineItemType.Info,
        title = samples.info,
        content = samples.yes,
        time = "2018-04-03 20:46",
        lineType = NativeTimelineLineType.Dashed,
    )
    if (includeLast) {
        item(content = samples.ah)
    }
}

@Composable
private fun timelineSamples(): TimelineSamples = TimelineSamples(
    ah = timelineMessage("demo.timeline.samples.ah", "啊"),
    success = timelineMessage("demo.timeline.samples.success", "成功"),
    successWhere = timelineMessage("demo.timeline.samples.successWhere", "哪里成功"),
    errorWhere = timelineMessage("demo.timeline.samples.errorWhere", "哪里错误"),
    failure = timelineMessage("demo.timeline.samples.failure", "哪里失败"),
    warning = timelineMessage("demo.timeline.samples.warning", "警告"),
    warningWhere = timelineMessage("demo.timeline.samples.warningWhere", "哪里警告"),
    info = timelineMessage("demo.timeline.samples.info", "信息"),
    yes = timelineMessage("demo.timeline.samples.yes", "是的"),
)

private data class TimelineSamples(
    val ah: String,
    val success: String,
    val successWhere: String,
    val errorWhere: String,
    val failure: String,
    val warning: String,
    val warningWhere: String,
    val info: String,
    val yes: String,
)

private fun timelineBasicCode(): String = """
    NativeTimeline {
        item(content = "啊")
        item(
            type = NativeTimelineItemType.Success,
            title = "成功",
            content = "哪里成功",
            time = "2018-04-03 20:46",
        )
        item(type = NativeTimelineItemType.Error, content = "哪里错误", time = "2018-04-03 20:46")
        item(
            type = NativeTimelineItemType.Warning,
            title = "警告",
            content = "哪里警告",
            time = "2018-04-03 20:46",
        )
        item(
            type = NativeTimelineItemType.Info,
            title = "信息",
            content = "是的",
            time = "2018-04-03 20:46",
            lineType = NativeTimelineLineType.Dashed,
        )
        item(content = "啊")
    }
""".trimIndent()

private fun timelineSizeCode(): String = """
    NativeTimeline(size = NativeSize.Large) {
        item(content = "啊")
        item(type = NativeTimelineItemType.Success, title = "成功", content = "哪里成功", time = "2018-04-03 20:46")
        item(type = NativeTimelineItemType.Error, content = "哪里错误", time = "2018-04-03 20:46")
        item(type = NativeTimelineItemType.Warning, title = "警告", content = "哪里警告", time = "2018-04-03 20:46")
        item(type = NativeTimelineItemType.Info, title = "信息", content = "是的", time = "2018-04-03 20:46")
    }
""".trimIndent()

private fun timelineItemPlacementCode(): String = """
    NativeTimeline(itemPlacement = NativeTimelineItemPlacement.Right) {
        item(content = "啊")
        item(type = NativeTimelineItemType.Success, title = "成功", content = "哪里成功", time = "2018-04-03 20:46")
        item(type = NativeTimelineItemType.Error, content = "哪里失败", time = "2018-04-03 20:46")
        item(type = NativeTimelineItemType.Warning, title = "警告", content = "哪里警告", time = "2018-04-03 20:46")
        item(type = NativeTimelineItemType.Info, title = "信息", content = "是的", time = "2018-04-03 20:46")
    }
""".trimIndent()

private fun timelineHorizontalCode(): String = """
    NativeScrollbar(
        modifier = Modifier.height(150.dp),
        xScrollable = true,
        trigger = NativeScrollbarTrigger.None,
    ) {
        NativeTimeline(horizontal = true) {
            item(content = "啊")
            item(type = NativeTimelineItemType.Success, title = "成功", content = "哪里成功", time = "2018-04-03 20:46")
            item(type = NativeTimelineItemType.Error, content = "哪里失败", time = "2018-04-03 20:46")
            item(type = NativeTimelineItemType.Warning, title = "警告", content = "哪里警告", time = "2018-04-03 20:46")
            item(type = NativeTimelineItemType.Info, title = "信息", content = "是的", time = "2018-04-03 20:46")
        }
    }
""".trimIndent()

private fun timelineCustomizeIconCode(): String = """
    NativeTimeline(iconSize = 20.dp) {
        item(color = Color.Gray, content = "啊", icon = { DemoXIcon("ionicons5:CashOutline", size = 20.dp) })
        item(
            type = NativeTimelineItemType.Success,
            title = "成功",
            content = "哪里成功",
            time = "2018-04-03 20:46",
            icon = { DemoXIcon("ionicons5:CashOutline", size = 20.dp) },
        )
    }
""".trimIndent()

private fun timelineThemeCode(): String = """
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    timeline = { tokens ->
                        tokens.copy(
                            titleTextColor = NativeThemeDefaults.palette.primary,
                            lineColor = NativeThemeDefaults.palette.primary.copy(alpha = 0.35f),
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeTimeline {
            item(type = NativeTimelineItemType.Success, title = "已发布", content = "版本进入灰度环境。", time = "09:30")
            item(type = NativeTimelineItemType.Info, title = "复核", content = "设计、交互与 API 文档同步检查。", time = "10:15")
            item(type = NativeTimelineItemType.Warning, title = "观察", content = "继续观察边界场景。", time = "11:00")
        }
    }
""".trimIndent()

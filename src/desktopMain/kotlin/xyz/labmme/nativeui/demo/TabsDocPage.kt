package xyz.labmme.nativeui.demo

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.labmme.nativeui.components.NativeSection
import xyz.labmme.nativeui.components.NativeTabs
import xyz.labmme.nativeui.components.NativeTabsContent
import xyz.labmme.nativeui.components.NativeTabsType

@Composable
fun TabsPageAdvanced() {
    var lineIndex by remember { mutableIntStateOf(0) }
    var segmentIndex by remember { mutableIntStateOf(1) }
    var disabledLineIndex by remember { mutableIntStateOf(0) }
    var disabledSegmentIndex by remember { mutableIntStateOf(1) }
    var fullWidthIndex by remember { mutableIntStateOf(2) }
    var linkedIndex by remember { mutableIntStateOf(0) }
    val dayItems = listOf("日", "周", "月", "年")
    val cityItems = listOf("上海", "杭州", "成都", "深圳")

    DocPageHeader(
        title = "标签页 Tabs",
        subtitle = "标签页用于同级内容分组和切换。",
    )

    DocIntroSection(
        summary = "Tabs 适合承载结构相近的并列内容，让用户在同一上下文中快速切换视图。",
        notes = listOf(
            "Line 适合内容分组导航，Segment 适合紧凑场景下的选项切换。",
            "禁用项建议保留展示但不可点击，帮助用户理解能力边界。",
            "当内容差异明显时，建议使用标题与内容联动动画降低跳变感。",
        ),
    )

    NativeSection(title = "演示", subtitle = "每个卡片对应一组典型用法，可在右上角查看代码") {
        DocCardGrid(
            cards = listOf(
                DocDemoCardSpec(
                    title = "Line 类型",
                    description = "基础线型标签页，适合页面主内容分组。",
                    code = """
                        NativeTabs(
                            items = dayItems,
                            selectedIndex = lineIndex,
                            onSelectedChange = { lineIndex = it },
                            type = NativeTabsType.Line
                        )
                    """.trimIndent(),
                ) {
                    NativeTabs(
                        items = dayItems,
                        selectedIndex = lineIndex,
                        onSelectedChange = { lineIndex = it },
                        type = NativeTabsType.Line,
                    )
                    NativeTabsContent(
                        items = dayItems,
                        selectedIndex = lineIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { _, item ->
                        DocTabsPanel(title = "$item 统计", desc = "Line 样式切换")
                    }
                },
                DocDemoCardSpec(
                    title = "Segment 类型",
                    description = "分段式标签页，适合筛选器、快捷切换等紧凑交互。",
                    code = """
                        NativeTabs(
                            items = dayItems,
                            selectedIndex = segmentIndex,
                            onSelectedChange = { segmentIndex = it },
                            type = NativeTabsType.Segment
                        )
                    """.trimIndent(),
                ) {
                    NativeTabs(
                        items = dayItems,
                        selectedIndex = segmentIndex,
                        onSelectedChange = { segmentIndex = it },
                        type = NativeTabsType.Segment,
                    )
                    NativeTabsContent(
                        items = dayItems,
                        selectedIndex = segmentIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { _, item ->
                        DocTabsPanel(title = "$item 面板", desc = "Segment 样式切换")
                    }
                },
                DocDemoCardSpec(
                    title = "Line 禁用项",
                    description = "通过 disabledIndices 禁用第三项，演示不可用状态。",
                    code = """
                        NativeTabs(
                            items = dayItems,
                            selectedIndex = disabledLineIndex,
                            onSelectedChange = { disabledLineIndex = it },
                            type = NativeTabsType.Line,
                            disabledIndices = setOf(2)
                        )
                    """.trimIndent(),
                ) {
                    NativeTabs(
                        items = dayItems,
                        selectedIndex = disabledLineIndex,
                        onSelectedChange = { disabledLineIndex = it },
                        type = NativeTabsType.Line,
                        disabledIndices = setOf(2),
                    )
                    NativeTabsContent(
                        items = dayItems,
                        selectedIndex = disabledLineIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { _, item ->
                        DocTabsPanel(title = "$item 视图", desc = "第三项禁用")
                    }
                },
                DocDemoCardSpec(
                    title = "Segment 禁用项",
                    description = "分段模式禁用末项，验证滑块与文本状态。",
                    code = """
                        NativeTabs(
                            items = dayItems,
                            selectedIndex = disabledSegmentIndex,
                            onSelectedChange = { disabledSegmentIndex = it },
                            type = NativeTabsType.Segment,
                            disabledIndices = setOf(3)
                        )
                    """.trimIndent(),
                ) {
                    NativeTabs(
                        items = dayItems,
                        selectedIndex = disabledSegmentIndex,
                        onSelectedChange = { disabledSegmentIndex = it },
                        type = NativeTabsType.Segment,
                        disabledIndices = setOf(3),
                    )
                    NativeTabsContent(
                        items = dayItems,
                        selectedIndex = disabledSegmentIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { _, item ->
                        DocTabsPanel(title = "$item 趋势", desc = "最后一项禁用")
                    }
                },
                DocDemoCardSpec(
                    title = "Line 等宽铺满",
                    description = "开启 fullWidth 后，标签均分宽度，适合导航条式布局。",
                    code = """
                        NativeTabs(
                            items = cityItems,
                            selectedIndex = fullWidthIndex,
                            onSelectedChange = { fullWidthIndex = it },
                            type = NativeTabsType.Line,
                            fullWidth = true
                        )
                    """.trimIndent(),
                ) {
                    NativeTabs(
                        items = cityItems,
                        selectedIndex = fullWidthIndex,
                        onSelectedChange = { fullWidthIndex = it },
                        type = NativeTabsType.Line,
                        fullWidth = true,
                    )
                    NativeTabsContent(
                        items = cityItems,
                        selectedIndex = fullWidthIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { _, item ->
                        DocTabsPanel(title = item, desc = "等宽铺满导航")
                    }
                },
                DocDemoCardSpec(
                    title = "标题与内容联动",
                    description = "标题切换和内容切换使用同一索引，演示联动动画能力。",
                    code = """
                        NativeTabs(
                            items = cityItems,
                            selectedIndex = linkedIndex,
                            onSelectedChange = { linkedIndex = it },
                            type = NativeTabsType.Line
                        )
                        NativeTabsContent(
                            items = cityItems,
                            selectedIndex = linkedIndex
                        ) { _, item ->
                            DocTabsPanel(title = "${'$'}item 内容", desc = "联动切换")
                        }
                    """.trimIndent(),
                ) {
                    NativeTabs(
                        items = cityItems,
                        selectedIndex = linkedIndex,
                        onSelectedChange = { linkedIndex = it },
                        type = NativeTabsType.Line,
                    )
                    NativeTabsContent(
                        items = cityItems,
                        selectedIndex = linkedIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { _, item ->
                        DocTabsPanel(title = "$item 内容", desc = "仅当前卡片联动，不影响其他卡片")
                    }
                },
            ),
        )
    }

    DocApiSection(
        title = "NativeTabs API",
        rows = listOf(
            DocApiRow("items", "List<String>", "-", "标签项"),
            DocApiRow("selectedIndex", "Int", "-", "当前索引"),
            DocApiRow("type", "NativeTabsType", "Line", "样式类型"),
            DocApiRow("disabledIndices", "Set<Int>", "emptySet()", "禁用索引集合"),
            DocApiRow("fullWidth", "Boolean", "false", "Line 模式下是否等宽铺满"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onSelectedChange", "(Int) -> Unit", "-", "切换回调"),
        ),
    )

    DocApiSection(
        title = "NativeTabsContent API",
        rows = listOf(
            DocApiRow("items", "List<String>", "-", "内容列表"),
            DocApiRow("selectedIndex", "Int", "-", "当前索引"),
            DocApiRow("content", "@Composable (Int, String) -> Unit", "-", "内容渲染函数"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
    )
}

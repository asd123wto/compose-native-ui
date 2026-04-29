package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeGrid
import xyz.labmem.nativeui.components.NativeGridItem
import xyz.labmem.nativeui.components.NativeGridResponsiveMode
import xyz.labmem.nativeui.components.NativeResponsiveDp
import xyz.labmem.nativeui.components.NativeResponsiveInt
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun GridPageAdvanced() {
    var selfResponsiveWidth by remember { mutableIntStateOf(560) }
    var itemResponsiveWidth by remember { mutableIntStateOf(380) }
    var collapseEnabled by remember { mutableStateOf(false) }
    var collapseRows by remember { mutableIntStateOf(1) }
    var collapseItemCount by remember { mutableIntStateOf(8) }
    var showSuffix by remember { mutableStateOf(true) }
    var disableLayoutShift by remember { mutableStateOf(false) }
    var shiftPreviewWidth by remember { mutableIntStateOf(640) }
    var debugCollapsed by remember { mutableStateOf(true) }

    val collapseOverflow = collapseEnabled && collapseItemCount > collapseRows * 5

    DocLazyPage {
        item {
            DocPageHeader(
                title = "栅格 Grid",
                subtitle = "基于 CSS Grid，响应式，远离 IE。",
            )

        }

        item {

        }

        item {
            DocSection(title = "组件示例") {
        DocCardColumn(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法（basic）",
                    description = "最基础的 4 列栅格，`n-grid-item` 在本项目对应 `NativeGridItem`。",
                    code = { """
                        NativeGrid(cols = 4, xGap = 12.dp) {
                            repeat(4) { index ->
                                NativeGridItem { GridBlock("${'$'}{index + 1}", index) }
                            }
                        }
                    """.trimIndent() },
                ) {
                    GridPanel {
                        NativeGrid(cols = 4, xGap = 12.dp) {
                            repeat(4) { index ->
                                NativeGridItem {
                                    GridBlock(label = "${index + 1}", toneIndex = index)
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "间隔（gap）",
                    description = "设置 `xGap` 与 `yGap`，横向和纵向间距独立生效。",
                    code = { """
                        NativeGrid(cols = 4, xGap = 12.dp, yGap = 8.dp) {
                            repeat(8) { index ->
                                NativeGridItem { GridBlock("${'$'}{index + 1}", index) }
                            }
                        }
                    """.trimIndent() },
                ) {
                    GridPanel {
                        NativeGrid(cols = 4, xGap = 12.dp, yGap = 8.dp) {
                            repeat(8) { index ->
                                NativeGridItem {
                                    GridBlock(label = "${index + 1}", toneIndex = index)
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "偏移（offset）",
                    description = "通过 `offset` 留出左侧空列，观察元素对齐位置变化。",
                    code = { """
                        NativeGrid(cols = 4, xGap = 12.dp) {
                            NativeGridItem(offset = 1) { GridBlock("A", 0) }
                            NativeGridItem(offset = 1) { GridBlock("B", 1) }
                        }
                    """.trimIndent() },
                ) {
                    GridPanel {
                        NativeGrid(cols = 4, xGap = 12.dp) {
                            NativeGridItem(offset = 1) {
                                GridBlock(label = demoStaticText("offset=1"), toneIndex = 0)
                            }
                            NativeGridItem(offset = 1) {
                                GridBlock(label = demoStaticText("offset=1"), toneIndex = 1)
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "响应式列数（responsive）",
                    description = "分别展示 `Self` 与 `Screen`：Self 取容器宽度，Screen 取屏幕宽度。",
                    code = { """
                        NativeGrid(
                            cols = 2,
                            colsResponsive = NativeResponsiveInt(xs = 2, s = 3, m = 4, l = 6),
                            responsive = NativeGridResponsiveMode.Self,
                        ) {
                            repeat(12) { index ->
                                NativeGridItem { GridBlock(label = "${'$'}{index + 1}", toneIndex = index, height = 84.dp) }
                            }
                        }

                        NativeGrid(
                            cols = 2,
                            colsResponsive = NativeResponsiveInt(xs = 2, s = 3, m = 4, l = 5, xl = 6, xxl = 7),
                            responsive = NativeGridResponsiveMode.Screen,
                        ) {
                            repeat(7) { index ->
                                NativeGridItem { GridBlock(label = "${'$'}{index + 1}", toneIndex = index, height = 84.dp) }
                            }
                        }
                    """.trimIndent() },
                ) {
                    Text(demoText("Self 响应式"), color = NativeThemeDefaults.palette.text, fontWeight = FontWeight.Medium)
                    DocDemoRow {
                        NativeButton(
                            text = demoText("窄容器"),
                            size = NativeSize.Small,
                            level = if (selfResponsiveWidth == 560) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { selfResponsiveWidth = 560 },
                        )
                        NativeButton(
                            text = demoText("中容器"),
                            size = NativeSize.Small,
                            level = if (selfResponsiveWidth == 760) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { selfResponsiveWidth = 760 },
                        )
                        NativeButton(
                            text = demoText("宽容器"),
                            size = NativeSize.Small,
                            level = if (selfResponsiveWidth == 980) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { selfResponsiveWidth = 980 },
                        )
                        Text(
                            demoText("预览宽度：{width}dp", mapOf("width" to selfResponsiveWidth)),
                            color = NativeThemeDefaults.palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        GridPanel(modifier = Modifier.width(selfResponsiveWidth.dp)) {
                            NativeGrid(
                                cols = 2,
                                colsResponsive = NativeResponsiveInt(xs = 2, s = 3, m = 4, l = 6),
                                xGap = 8.dp,
                                yGap = 8.dp,
                                xGapResponsive = NativeResponsiveDp(xs = 8.dp, m = 12.dp, l = 16.dp),
                                yGapResponsive = NativeResponsiveDp(xs = 8.dp, m = 12.dp, l = 16.dp),
                                responsive = NativeGridResponsiveMode.Self,
                            ) {
                                repeat(12) { index ->
                                    NativeGridItem {
                                        GridBlock(label = "${index + 1}", toneIndex = index, height = 84.dp)
                                    }
                                }
                            }
                        }
                    }
                    Text(demoText("Screen 响应式（按屏幕断点）"), color = NativeThemeDefaults.palette.text, fontWeight = FontWeight.Medium)
                    GridPanel {
                        NativeGrid(
                            cols = 2,
                            colsResponsive = NativeResponsiveInt(xs = 2, s = 3, m = 4, l = 5, xl = 6, xxl = 7),
                            xGap = 8.dp,
                            yGap = 8.dp,
                            responsive = NativeGridResponsiveMode.Screen,
                        ) {
                            repeat(7) { index ->
                                NativeGridItem {
                                    GridBlock(label = "${index + 1}", toneIndex = index, height = 84.dp)
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "响应式栅格项（responsive-item）",
                    description = "启用 `itemResponsive` 后，单个 item 的 `span/offset` 可按断点变化；`span = 0` 会隐藏。",
                    code = { """
                        NativeGrid(cols = 4, itemResponsive = true, responsive = NativeGridResponsiveMode.Self) {
                            NativeGridItem(
                                span = 1,
                                spanResponsive = NativeResponsiveInt(xs = 0, s = 1, m = 2, l = 3),
                            ) {
                                GridInfoBlock(line1 = "xs：隐藏（span=0）", line2 = "s 占 1 列，m 占 2 列，l+ 占 3 列")
                            }
                            NativeGridItem {
                                GridBlock(label = "固定项 2", toneIndex = 1, height = 140.dp)
                            }
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("窄"),
                            size = NativeSize.Small,
                            level = if (itemResponsiveWidth == 380) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { itemResponsiveWidth = 380 },
                        )
                        NativeButton(
                            text = demoText("中"),
                            size = NativeSize.Small,
                            level = if (itemResponsiveWidth == 620) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { itemResponsiveWidth = 620 },
                        )
                        NativeButton(
                            text = demoText("宽"),
                            size = NativeSize.Small,
                            level = if (itemResponsiveWidth == 860) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { itemResponsiveWidth = 860 },
                        )
                        Text(
                            demoText("当前容器：{width}dp", mapOf("width" to itemResponsiveWidth)),
                            color = NativeThemeDefaults.palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                    Text(demoText("Self 响应式项"), color = NativeThemeDefaults.palette.text, fontWeight = FontWeight.Medium)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        GridPanel(modifier = Modifier.width(itemResponsiveWidth.dp)) {
                            NativeGrid(
                                cols = 4,
                                xGap = 10.dp,
                                yGap = 10.dp,
                                itemResponsive = true,
                                responsive = NativeGridResponsiveMode.Self,
                            ) {
                                NativeGridItem(
                                    span = 1,
                                    spanResponsive = NativeResponsiveInt(xs = 0, s = 1, m = 2, l = 3),
                                ) {
                                    GridInfoBlock(
                                        line1 = "xs：隐藏（span=0）",
                                        line2 = "s：占 1 列，m：占 2 列，l+：占 3 列",
                                    )
                                }
                                NativeGridItem {
                                    GridBlock(label = demoStaticText("固定项 2"), toneIndex = 1, height = 140.dp)
                                }
                            }
                        }
                    }
                    Text(demoText("Screen 响应式项"), color = NativeThemeDefaults.palette.text, fontWeight = FontWeight.Medium)
                    GridPanel {
                        NativeGrid(
                            cols = 4,
                            xGap = 10.dp,
                            yGap = 10.dp,
                            itemResponsive = true,
                            responsive = NativeGridResponsiveMode.Screen,
                        ) {
                            NativeGridItem(
                                span = 1,
                                spanResponsive = NativeResponsiveInt(xs = 0, m = 1, l = 2),
                            ) {
                                GridInfoBlock(
                                    line1 = "m 以下：隐藏（span=0）",
                                    line2 = "m-l：占 1 列，l+：占 2 列",
                                )
                            }
                            NativeGridItem {
                                GridBlock(label = demoStaticText("固定项 2"), toneIndex = 1, height = 140.dp)
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "折叠（collapse）",
                    description = "折叠在响应式布局下依然生效，支持动态项数、折叠行数与 suffix 行尾节点。",
                    code = { """
                        NativeGrid(
                            cols = 5,
                            collapsed = collapseEnabled,
                            collapsedRows = collapseRows,
                        ) {
                            repeat(collapseItemCount) { index ->
                                NativeGridItem { GridBlock(label = "项 ${'$'}{index + 1}", toneIndex = index) }
                            }
                            NativeGridItem(suffix = true) { GridInfoBlock(line1 = "suffix", line2 = "尾部操作区") }
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = if (collapseEnabled) "已折叠" else "未折叠",
                            size = NativeSize.Small,
                            level = if (collapseEnabled) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { collapseEnabled = !collapseEnabled },
                        )
                        NativeButton(
                            text = if (showSuffix) "suffix：开" else "suffix：关",
                            size = NativeSize.Small,
                            level = if (showSuffix) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { showSuffix = !showSuffix },
                        )
                        NativeButton(
                            text = demoText("项数 -"),
                            size = NativeSize.Tiny,
                            level = NativeButtonLevel.Secondary,
                            onClick = { collapseItemCount = (collapseItemCount - 1).coerceAtLeast(1) },
                        )
                        NativeButton(
                            text = demoText("项数 +"),
                            size = NativeSize.Tiny,
                            level = NativeButtonLevel.Secondary,
                            onClick = { collapseItemCount = (collapseItemCount + 1).coerceAtMost(40) },
                        )
                        NativeButton(
                            text = demoText("行数 -"),
                            size = NativeSize.Tiny,
                            level = NativeButtonLevel.Secondary,
                            onClick = { collapseRows = (collapseRows - 1).coerceAtLeast(1) },
                        )
                        NativeButton(
                            text = demoText("行数 +"),
                            size = NativeSize.Tiny,
                            level = NativeButtonLevel.Secondary,
                            onClick = { collapseRows = (collapseRows + 1).coerceAtMost(8) },
                        )
                    }
                    Text(
                        text = demoText(
                            "当前：{count} 项，折叠行数 {rows}，{overflow}",
                            mapOf(
                                "count" to collapseItemCount,
                                "rows" to collapseRows,
                                "overflow" to if (collapseOverflow) demoText("存在溢出") else demoText("不存在溢出"),
                            ),
                        ),
                        color = NativeThemeDefaults.palette.textMuted,
                        fontSize = 12.sp,
                    )
                    GridPanel {
                        NativeGrid(
                            cols = 5,
                            xGap = 12.dp,
                            yGap = 8.dp,
                            collapsed = collapseEnabled,
                            collapsedRows = collapseRows,
                        ) {
                            repeat(collapseItemCount) { index ->
                                NativeGridItem {
                                    GridBlock(label = "${index + 1}", toneIndex = index)
                                }
                            }
                            if (showSuffix) {
                                NativeGridItem(suffix = true) {
                                    GridSuffixBlock(
                                        text = if (collapseOverflow) "存在溢出" else "不存在溢出",
                                    )
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "避免 Layout Shift（layout-shift-disabled）",
                    description = "开启后会关闭所有响应式行为，并禁用 `suffix` 与 `offset`，用于稳定布局场景。",
                    code = { """
                        // 关闭响应式位移，避免容器宽度变化时发生跳动。
                        NativeGrid(
                            cols = 4,
                            itemResponsive = true,
                            layoutShiftDisabled = disableLayoutShift,
                        ) {
                            NativeGridItem(span = 1) { GridBlock("A", toneIndex = 0) }
                            NativeGridItem(span = 2, offset = 1) { GridBlock("B", toneIndex = 1) }
                            NativeGridItem(suffix = true) { GridBlock("C", toneIndex = 2) }
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = if (disableLayoutShift) "layout-shift-disabled：开" else "layout-shift-disabled：关",
                            size = NativeSize.Small,
                            level = if (disableLayoutShift) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { disableLayoutShift = !disableLayoutShift },
                        )
                        NativeButton(
                            text = demoText("窄预览"),
                            size = NativeSize.Tiny,
                            level = if (shiftPreviewWidth == 640) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { shiftPreviewWidth = 640 },
                        )
                        NativeButton(
                            text = demoText("宽预览"),
                            size = NativeSize.Tiny,
                            level = if (shiftPreviewWidth == 920) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { shiftPreviewWidth = 920 },
                        )
                    }
                    Text(
                        text = if (disableLayoutShift) {
                            "当前已禁用响应式与 offset/suffix 位移，布局保持静态。"
                        } else {
                            "当前启用响应式与位移能力，容器变化时会重新计算栅格布局。"
                        },
                        color = NativeThemeDefaults.palette.textMuted,
                        fontSize = 12.sp,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        GridPanel(modifier = Modifier.width(shiftPreviewWidth.dp)) {
                            NativeGrid(
                                cols = 4,
                                colsResponsive = NativeResponsiveInt(xs = 2, m = 4, l = 6),
                                xGap = 12.dp,
                                yGap = 12.dp,
                                xGapResponsive = NativeResponsiveDp(xs = 8.dp, m = 12.dp, l = 16.dp),
                                yGapResponsive = NativeResponsiveDp(xs = 8.dp, m = 12.dp, l = 16.dp),
                                responsive = NativeGridResponsiveMode.Self,
                                itemResponsive = true,
                                layoutShiftDisabled = disableLayoutShift,
                            ) {
                                NativeGridItem(
                                    span = 1,
                                    spanResponsive = NativeResponsiveInt(xs = 2, m = 2, l = 1),
                                ) {
                                    GridBlock("A", toneIndex = 0, height = 84.dp)
                                }
                                NativeGridItem(
                                    span = 2,
                                    offset = 1,
                                    spanResponsive = NativeResponsiveInt(xs = 2, m = 2, l = 2),
                                    offsetResponsive = NativeResponsiveInt(xs = 0, m = 1, l = 2),
                                ) {
                                    GridBlock("B（offset）", toneIndex = 1, height = 84.dp)
                                }
                                NativeGridItem(
                                    suffix = true,
                                ) {
                                    GridBlock("C（suffix）", toneIndex = 2, height = 84.dp)
                                }
                                NativeGridItem {
                                    GridBlock("D", toneIndex = 3, height = 84.dp)
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "Grid Basic Debug（扩展调试）",
                    description = "对齐官方 debug 思路：混合 span、offset、span=0 与 suffix 按钮。",
                    code = { """
                        // 混合 span / offset / suffix，观察栅格调试行为。
                        NativeGrid(
                            cols = 3,
                            colsResponsive = NativeResponsiveInt(xs = 3, s = 4, m = 5, l = 6, xl = 7),
                            itemResponsive = true,
                            collapsed = debugCollapsed,
                            collapsedRows = 3,
                        ) {
                            NativeGridItem(span = 2) { GridBlock("主内容", toneIndex = 0) }
                            NativeGridItem(offset = 1) { GridBlock("偏移", toneIndex = 1) }
                            NativeGridItem(suffix = true) { GridBlock("后缀", toneIndex = 2) }
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = if (debugCollapsed) "展开" else "折叠",
                            size = NativeSize.Small,
                            level = if (debugCollapsed) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { debugCollapsed = !debugCollapsed },
                        )
                        Text(demoText("用于调试复杂 span/offset 组合"), color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
                    }
                    GridPanel {
                        NativeGrid(
                            cols = 3,
                            colsResponsive = NativeResponsiveInt(xs = 3, s = 4, m = 5, l = 6, xl = 7),
                            xGap = 12.dp,
                            yGap = 8.dp,
                            collapsed = debugCollapsed,
                            collapsedRows = 3,
                            itemResponsive = true,
                        ) {
                            NativeGridItem(span = 10) {
                                GridBlock("0 / span 10", toneIndex = 0)
                            }
                            NativeGridItem(span = 0) {
                                GridBlock("0.5 / span 0（隐藏）", toneIndex = 1)
                            }
                            NativeGridItem(
                                span = 2,
                                offset = 0,
                                offsetResponsive = NativeResponsiveInt(xs = 0, s = 1, m = 2, l = 3),
                            ) {
                                GridBlock("1 / offset 响应式", toneIndex = 2)
                            }
                            NativeGridItem(span = 0) {
                                GridBlock("1.5 / span 0（隐藏）", toneIndex = 3)
                            }
                            NativeGridItem(span = 2) {
                                GridBlock("2 / span 2", toneIndex = 4)
                            }
                            repeat(9) { index ->
                                NativeGridItem {
                                    GridBlock(
                                        label = "${index + 3}",
                                        toneIndex = index + 5,
                                    )
                                }
                            }
                            NativeGridItem(suffix = true) {
                                NativeButton(
                                    text = if (debugCollapsed) "展开" else "折叠",
                                    size = NativeSize.Small,
                                    level = NativeButtonLevel.Secondary,
                                    onClick = { debugCollapsed = !debugCollapsed },
                                )
                            }
                        }
                    }
                },
            ) },
        )
    }

        }

        item {
            DocApiSection(
        title = "NativeGrid API",
        rows = listOf(
            DocApiRow("cols", "Int", "24", "栅格列数"),
            DocApiRow("colsResponsive", "NativeResponsiveInt?", "null", "列数断点描述"),
            DocApiRow("xGap / yGap", "Dp", "0.dp / 0.dp", "横向与纵向间距"),
            DocApiRow("xGapResponsive / yGapResponsive", "NativeResponsiveDp?", "null", "间距断点描述"),
            DocApiRow("responsive", "NativeGridResponsiveMode", "Self", "响应式模式：Self（容器）/ Screen（屏幕）"),
            DocApiRow("itemResponsive", "Boolean", "false", "是否允许 item 使用响应式 span/offset"),
            DocApiRow("collapsed", "Boolean", "false", "是否折叠"),
            DocApiRow("collapsedRows", "Int", "1", "折叠后展示行数"),
            DocApiRow("layoutShiftDisabled", "Boolean", "false", "禁用所有响应式能力，并关闭 suffix/offset 位移"),
            DocApiRow("content", "@Composable () -> Unit", "-", "栅格内容"),
        ),
    )

        }

        item {
            DocApiSection(
        title = "NativeGridItem API",
        rows = listOf(
            DocApiRow("span", "Int", "1", "占据列数，0 表示隐藏"),
            DocApiRow("offset", "Int", "0", "左侧偏移列数"),
            DocApiRow("suffix", "Boolean", "false", "将项贴到当前行尾"),
            DocApiRow("spanResponsive", "NativeResponsiveInt?", "null", "响应式 span"),
            DocApiRow("offsetResponsive", "NativeResponsiveInt?", "null", "响应式 offset"),
            DocApiRow("content", "@Composable () -> Unit", "-", "栅格节点内容"),
        ),
    )

        }

        item {
            DocApiSection(
        title = "响应式描述类型",
        rows = listOf(
            DocApiRow("NativeResponsiveInt", "data class", "-", "支持 xs/s/m/l/xl/xxl 六个断点"),
            DocApiRow("NativeResponsiveDp", "data class", "-", "支持 xs/s/m/l/xl/xxl 六个断点"),
            DocApiRow("NativeGridResponsiveMode", "enum", "Self", "Self | Screen"),
        ),
    )

        }

        item {
        }
    }
}

@Composable
private fun GridPanel(
    modifier: Modifier = Modifier.fillMaxWidth(),
    content: @Composable () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = modifier
            .background(palette.cardAlt)
            .border(1.dp, palette.border)
            .padding(10.dp),
    ) {
        content()
    }
}

@Composable
private fun GridBlock(
    label: String,
    toneIndex: Int,
    height: Dp = 108.dp,
) {
    val palette = NativeThemeDefaults.palette
    val isEven = toneIndex % 2 == 0
    val fill = if (isEven) palette.primary.copy(alpha = 0.16f) else palette.primary.copy(alpha = 0.28f)
    val border = palette.primary.copy(alpha = 0.36f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(fill)
            .border(1.dp, border),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = palette.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun GridInfoBlock(
    line1: String,
    line2: String,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(palette.primary.copy(alpha = 0.16f))
            .border(1.dp, palette.primary.copy(alpha = 0.36f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(line1, color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(line2, color = palette.textMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun GridSuffixBlock(text: String) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(108.dp)
            .border(1.dp, palette.primary.copy(alpha = 0.45f))
            .background(palette.primary.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = palette.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

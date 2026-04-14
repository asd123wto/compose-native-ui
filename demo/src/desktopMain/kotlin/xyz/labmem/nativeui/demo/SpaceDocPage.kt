package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSpace
import xyz.labmem.nativeui.components.NativeSpaceAlign
import xyz.labmem.nativeui.components.NativeSpaceJustify
import xyz.labmem.nativeui.components.NativeSpacePreset
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun SpacePageAdvanced() {
    var rtlEnabled by remember { mutableStateOf(false) }
    var wrapEnabled by remember { mutableStateOf(true) }
    var preset by remember { mutableStateOf<NativeSpacePreset?>(NativeSpacePreset.Medium) }
    var horizontalSize by remember { mutableIntStateOf(12) }
    var verticalSize by remember { mutableIntStateOf(12) }
    var alignMode by remember { mutableStateOf(NativeSpaceAlign.Center) }

    DocLazyPage {
        item {
            DocPageHeader(
        title = "间距 Space",
        subtitle = "按 Naive UI Space 文档顺序重排，统一为单列演示并强化交互可读性。",
    )

        }

        item {
            DocIntroSection(
        summary = "本页示例顺序与 Naive UI 一致：basic、vertical、from-end、space-between、space-around、center、reverse、grid-debug、rtl-debug。",
        notes = listOf(
            "全部示例使用中文说明，卡片结构与 Layout 页统一。",
            "在官方示例之外增加一个“增强示例”，用于展示 size/wrap/align 的组合控制。",
            "Space 组件已新增 `rtl` 参数，并补充 `align` 的 Baseline/Stretch 枚举语义。",
        ),
    )

        }

        item {
            NativeSection(title = "组件示例", subtitle = "双列展示（与 Naive UI Space 页卡片排版一致）") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法（basic）",
                    description = "默认横向排列，自动换行。",
                    code = { """
                        NativeSpace {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Long! Long! Cross the line!")
                        }
                    """.trimIndent() },
                ) {
                    NativeSpace {
                        SpaceDemoButton("Oops!")
                        SpaceDemoButton("Oops!")
                        SpaceDemoButton("Oops!")
                        SpaceDemoButton("Long! Long! Cross the line!")
                    }
                },
                DocDemoCardSpec(
                    title = "垂直（vertical）",
                    description = "vertical=true 时纵向排列。",
                    code = { """
                        NativeSpace(vertical = true, inline = true) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    NativeSpace(vertical = true, inline = true) {
                        SpaceDemoButton("Oops!")
                        SpaceDemoButton("Oops!")
                        SpaceDemoButton("Oops!")
                    }
                },
                DocDemoCardSpec(
                    title = "从尾部（from-end）",
                    description = "justify = End，内容靠主轴末端对齐。",
                    code = { """
                        NativeSpace(modifier = Modifier.fillMaxWidth(), justify = NativeSpaceJustify.End, wrap = false) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    SpaceLane {
                        NativeSpace(
                            modifier = Modifier.fillMaxWidth(),
                            justify = NativeSpaceJustify.End,
                            wrap = false,
                        ) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "间隙分布（space-between）",
                    description = "justify = SpaceBetween，首尾贴边，中间均分。",
                    code = { """
                        NativeSpace(modifier = Modifier.fillMaxWidth(), justify = NativeSpaceJustify.SpaceBetween, wrap = false) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    SpaceLane {
                        NativeSpace(
                            modifier = Modifier.fillMaxWidth(),
                            justify = NativeSpaceJustify.SpaceBetween,
                            wrap = false,
                        ) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "空间围绕（space-around）",
                    description = "justify = SpaceAround，常配合 large 尺寸使用。",
                    code = { """
                        NativeSpace(modifier = Modifier.fillMaxWidth(), justify = NativeSpaceJustify.SpaceAround, preset = NativeSpacePreset.Large, wrap = false) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    SpaceLane {
                        NativeSpace(
                            modifier = Modifier.fillMaxWidth(),
                            justify = NativeSpaceJustify.SpaceAround,
                            preset = NativeSpacePreset.Large,
                            wrap = false,
                        ) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "从中间（center）",
                    description = "justify = Center，内容整体居中。",
                    code = { """
                        NativeSpace(modifier = Modifier.fillMaxWidth(), justify = NativeSpaceJustify.Center, wrap = false) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    SpaceLane {
                        NativeSpace(
                            modifier = Modifier.fillMaxWidth(),
                            justify = NativeSpaceJustify.Center,
                            wrap = false,
                        ) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "反向（reverse）",
                    description = "reverse = true，子项顺序反转。",
                    code = { """
                        NativeSpace(reverse = true) {
                            SpaceDemoButton("1")
                            SpaceDemoButton("2")
                            SpaceDemoButton("3")
                        }
                    """.trimIndent() },
                ) {
                    NativeSpace(reverse = true) {
                        SpaceDemoButton("1")
                        SpaceDemoButton("2")
                        SpaceDemoButton("3")
                    }
                },
                DocDemoCardSpec(
                    title = "Grid Debug",
                    description = "对齐 Naive UI 的 grid-debug：两行 tomato 色块。",
                    code = { """
                        NativeSpace(vertical = true, size = 20.dp, inline = true) {
                            TomatoGridRow()
                            TomatoGridRow()
                        }
                    """.trimIndent() },
                ) {
                    NativeSpace(vertical = true, size = 20.dp, inline = true) {
                        TomatoGridRow()
                        TomatoGridRow()
                    }
                },
                DocDemoCardSpec(
                    title = "Rtl Debug",
                    description = "通过 rtl 开关验证 RTL 下的排列方向。",
                    code = { """
                        NativeSpace(rtl = rtlEnabled) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Long! Long! Cross the line!")
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = if (rtlEnabled) "RTL：开" else "RTL：关",
                            size = NativeSize.Small,
                            level = if (rtlEnabled) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { rtlEnabled = !rtlEnabled },
                        )
                    }
                    SpaceLane {
                        NativeSpace(rtl = rtlEnabled) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Long! Long! Cross the line!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "增强：换行与尺寸控制",
                    description = "补充官方示例外的可视化控制，用于调试 wrap/size/align。",
                    code = { """
                        NativeSpace(
                            wrap = wrapEnabled,
                            preset = preset,
                            horizontalSize = horizontalSize.dp,
                            verticalSize = verticalSize.dp,
                            align = alignMode,
                        ) {
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Oops!")
                            SpaceDemoButton("Long! Long! Cross the line!")
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = if (wrapEnabled) "换行：开" else "换行：关",
                            size = NativeSize.Small,
                            level = if (wrapEnabled) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { wrapEnabled = !wrapEnabled },
                        )
                        NativeButton(
                            text = "Small",
                            size = NativeSize.Tiny,
                            level = if (preset == NativeSpacePreset.Small) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { preset = NativeSpacePreset.Small },
                        )
                        NativeButton(
                            text = "Medium",
                            size = NativeSize.Tiny,
                            level = if (preset == NativeSpacePreset.Medium) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { preset = NativeSpacePreset.Medium },
                        )
                        NativeButton(
                            text = "Large",
                            size = NativeSize.Tiny,
                            level = if (preset == NativeSpacePreset.Large) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { preset = NativeSpacePreset.Large },
                        )
                        NativeButton(
                            text = "自定义",
                            size = NativeSize.Tiny,
                            level = if (preset == null) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { preset = null },
                        )
                    }
                    DocDemoRow {
                        NativeButton(
                            text = "H-",
                            size = NativeSize.Tiny,
                            level = NativeButtonLevel.Secondary,
                            onClick = { horizontalSize = (horizontalSize - 2).coerceAtLeast(4) },
                        )
                        NativeButton(
                            text = "H+",
                            size = NativeSize.Tiny,
                            level = NativeButtonLevel.Secondary,
                            onClick = { horizontalSize = (horizontalSize + 2).coerceAtMost(40) },
                        )
                        NativeButton(
                            text = "V-",
                            size = NativeSize.Tiny,
                            level = NativeButtonLevel.Secondary,
                            onClick = { verticalSize = (verticalSize - 2).coerceAtLeast(4) },
                        )
                        NativeButton(
                            text = "V+",
                            size = NativeSize.Tiny,
                            level = NativeButtonLevel.Secondary,
                            onClick = { verticalSize = (verticalSize + 2).coerceAtMost(40) },
                        )
                        NativeButton(
                            text = "Align:Start",
                            size = NativeSize.Tiny,
                            level = if (alignMode == NativeSpaceAlign.Start) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { alignMode = NativeSpaceAlign.Start },
                        )
                        NativeButton(
                            text = "Align:Center",
                            size = NativeSize.Tiny,
                            level = if (alignMode == NativeSpaceAlign.Center) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { alignMode = NativeSpaceAlign.Center },
                        )
                        NativeButton(
                            text = "Align:End",
                            size = NativeSize.Tiny,
                            level = if (alignMode == NativeSpaceAlign.End) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { alignMode = NativeSpaceAlign.End },
                        )
                    }
                    SpaceLane(height = 100.dp) {
                        NativeSpace(
                            wrap = wrapEnabled,
                            preset = preset,
                            horizontalSize = horizontalSize.dp,
                            verticalSize = verticalSize.dp,
                            align = alignMode,
                        ) {
                            SpaceDemoButton("A")
                            SpaceDemoButton("B")
                            SpaceDemoButton("C")
                            SpaceDemoButton("Long! Long! Cross the line!")
                        }
                    }
                    Text(
                        text = "当前：H=${horizontalSize}dp / V=${verticalSize}dp / align=$alignMode",
                        color = NativeThemeDefaults.palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
            ) },
        )
    }

        }

        item {
            DocApiSection(
        title = "NativeSpace API",
        rows = listOf(
            DocApiRow("vertical", "Boolean", "false", "是否纵向布局"),
            DocApiRow("size", "Dp", "12.dp", "统一间距"),
            DocApiRow("horizontalSize / verticalSize", "Dp", "size / size", "横纵向独立间距"),
            DocApiRow("preset", "NativeSpacePreset?", "null", "预设尺寸（Small/Medium/Large）"),
            DocApiRow("justify", "NativeSpaceJustify", "Start", "主轴排列方式"),
            DocApiRow("align", "NativeSpaceAlign", "Center", "交叉轴对齐方式"),
            DocApiRow("reverse", "Boolean", "false", "是否反向排列"),
            DocApiRow("rtl", "Boolean", "false", "是否启用 RTL 布局方向"),
            DocApiRow("wrap", "Boolean", "true", "是否超宽换行"),
            DocApiRow("inline", "Boolean", "false", "是否使用行内宽度"),
            DocApiRow("content", "@Composable () -> Unit", "-", "间距内容"),
        ),
    )

        }

        item {
            DocApiSection(
        title = "枚举说明",
        rows = listOf(
            DocApiRow("NativeSpacePreset", "enum", "Medium", "Small / Medium / Large"),
            DocApiRow("NativeSpaceJustify", "enum", "Start", "Start / End / Center / SpaceAround / SpaceBetween / SpaceEvenly"),
            DocApiRow("NativeSpaceAlign", "enum", "Center", "Start / Center / End / Baseline / Stretch"),
        ),
    )

        }

        item {
            DocSummarySection(
        summary = "Space 已按 Layout 页同等级标准完成重构：官方示例顺序、单列文档结构、可交互增强卡片与完整 API 说明。",
        highlights = listOf(
            "官方 9 个核心 demo（含 grid-debug、rtl-debug）全部落地。",
            "新增 `rtl` 参数与更完整 align 枚举，便于国际化与布局调试。",
            "保留增强控制卡片，便于快速调试 wrap/size/align 的组合行为。",
        ),
    )
        }
    }
}

@Composable
private fun SpaceLane(
    height: Dp = 88.dp,
    content: @Composable () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(palette.cardAlt)
            .border(1.dp, palette.border)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        content()
    }
}

@Composable
private fun SpaceDemoButton(text: String) {
    NativeButton(
        text = text,
        size = NativeSize.Small,
        onClick = {},
    )
}

@Composable
private fun TomatoGridRow() {
    NativeSpace(horizontalSize = 20.dp, wrap = true, inline = true) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color(0xFFFF6347)),
            )
        }
    }
}

package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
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
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeButtonLevel
import xyz.labmem.compose.nativeui.components.NativeSpace
import xyz.labmem.compose.nativeui.components.NativeSpaceAlign
import xyz.labmem.compose.nativeui.components.NativeSpaceJustify
import xyz.labmem.compose.nativeui.components.NativeSpacePreset
import xyz.labmem.compose.nativeui.components.NativeSwitch
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun SpacePageAdvanced() {
    var rtlEnabled by remember { mutableStateOf(false) }
    var wrapEnabled by remember { mutableStateOf(true) }
    var preset by remember { mutableStateOf<NativeSpacePreset?>(null) }
    var horizontalSize by remember { mutableIntStateOf(12) }
    var verticalSize by remember { mutableIntStateOf(8) }
    var alignMode by remember { mutableStateOf<NativeSpaceAlign?>(null) }

    DocLazyPage {
        item {
            DocPageHeader(
                title = "间距 Space",
                subtitle = "这是个伟大的发明（不是我发明的）。",
            )
        }

        item {
            DocSection(title = "组件示例") {
                DocCardGrid(
                    cards = { listOf(
                        DocDemoCardSpec(
                            title = "基础用法",
                            description = "",
                            code = { """
                                // Default size follows Naive UI medium: horizontal 12.dp, vertical 8.dp.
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
                            title = "垂直",
                            description = "",
                            code = { """
                                // vertical maps to Naive UI flex-direction: column.
                                NativeSpace(vertical = true) {
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                }
                            """.trimIndent() },
                        ) {
                            NativeSpace(vertical = true) {
                                SpaceDemoButton("Oops!")
                                SpaceDemoButton("Oops!")
                                SpaceDemoButton("Oops!")
                            }
                        },
                        DocDemoCardSpec(
                            title = "从尾部",
                            description = "",
                            code = { """
                                // justify = End maps to CSS justify-content: flex-end.
                                NativeSpace(justify = NativeSpaceJustify.End) {
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                }
                            """.trimIndent() },
                        ) {
                            NativeSpace(justify = NativeSpaceJustify.End) {
                                SpaceDemoButton("Oops!")
                                SpaceDemoButton("Oops!")
                                SpaceDemoButton("Oops!")
                            }
                        },
                        DocDemoCardSpec(
                            title = "间隙",
                            description = "",
                            code = { """
                                // SpaceBetween keeps first and last item at both edges.
                                NativeSpace(justify = NativeSpaceJustify.SpaceBetween) {
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                }
                            """.trimIndent() },
                        ) {
                            NativeSpace(justify = NativeSpaceJustify.SpaceBetween) {
                                SpaceDemoButton("Oops!")
                                SpaceDemoButton("Oops!")
                                SpaceDemoButton("Oops!")
                            }
                        },
                        DocDemoCardSpec(
                            title = "空间围绕",
                            description = "",
                            code = { """
                                // Large preset maps to Naive UI gapLarge: 12px 16px.
                                NativeSpace(
                                    justify = NativeSpaceJustify.SpaceAround,
                                    preset = NativeSpacePreset.Large,
                                ) {
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                }
                            """.trimIndent() },
                        ) {
                            NativeSpace(
                                justify = NativeSpaceJustify.SpaceAround,
                                preset = NativeSpacePreset.Large,
                            ) {
                                SpaceDemoButton("Oops!")
                                SpaceDemoButton("Oops!")
                                SpaceDemoButton("Oops!")
                            }
                        },
                        DocDemoCardSpec(
                            title = "从中间",
                            description = "",
                            code = { """
                                NativeSpace(justify = NativeSpaceJustify.Center) {
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                }
                            """.trimIndent() },
                        ) {
                            NativeSpace(justify = NativeSpaceJustify.Center) {
                                SpaceDemoButton("Oops!")
                                SpaceDemoButton("Oops!")
                                SpaceDemoButton("Oops!")
                            }
                        },
                        DocDemoCardSpec(
                            title = "反向",
                            description = "",
                            code = { """
                                // reverse maps to row-reverse / column-reverse semantics.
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
                            description = "",
                            code = { """
                                NativeSpace(vertical = true) {
                                    TomatoGridRow()
                                    TomatoGridRow()
                                }
                            """.trimIndent() },
                        ) {
                            NativeSpace(vertical = true) {
                                TomatoGridRow()
                                TomatoGridRow()
                            }
                        },
                        DocDemoCardSpec(
                            title = "Rtl Debug",
                            description = "",
                            code = { """
                                NativeSpace(vertical = true) {
                                    NativeSpace {
                                        NativeSwitch(value = rtlEnabled, onValueChange = { rtlEnabled = it as Boolean })
                                        Text("Rtl")
                                    }
                                    // Naive UI receives rtl from ConfigProvider; Compose exposes rtl here.
                                    NativeSpace(rtl = rtlEnabled) {
                                        SpaceDemoButton("Oops!")
                                        SpaceDemoButton("Oops!")
                                        SpaceDemoButton("Long! Long! Cross the line!")
                                    }
                                }
                            """.trimIndent() },
                        ) {
                            NativeSpace(vertical = true) {
                                NativeSpace {
                                    NativeSwitch(
                                        value = rtlEnabled,
                                        onValueChange = { rtlEnabled = it as Boolean },
                                    )
                                    Text(
                                        text = demoStaticText("Rtl"),
                                        color = NativeThemeDefaults.palette.text,
                                        fontSize = 14.sp,
                                    )
                                }
                                NativeSpace(rtl = rtlEnabled) {
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Oops!")
                                    SpaceDemoButton("Long! Long! Cross the line!")
                                }
                            }
                        },
                        DocDemoCardSpec(
                            title = "增强：换行与尺寸控制",
                            description = "补充官方示例外的可视化控制，用于调试 wrap、size 和 align。",
                            code = { """
                                // Custom size is used only when preset is null.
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
                            """.trimIndent() },
                        ) {
                            DocDemoRow {
                                NativeButton(
                                    text = if (wrapEnabled) demoText("换行：开") else demoText("换行：关"),
                                    size = NativeSize.Small,
                                    level = if (wrapEnabled) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                                    onClick = { wrapEnabled = !wrapEnabled },
                                )
                                NativeButton(
                                    text = demoStaticText("Small"),
                                    size = NativeSize.Tiny,
                                    level = if (preset == NativeSpacePreset.Small) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                                    onClick = { preset = NativeSpacePreset.Small },
                                )
                                NativeButton(
                                    text = demoStaticText("Medium"),
                                    size = NativeSize.Tiny,
                                    level = if (preset == NativeSpacePreset.Medium) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                                    onClick = { preset = NativeSpacePreset.Medium },
                                )
                                NativeButton(
                                    text = demoStaticText("Large"),
                                    size = NativeSize.Tiny,
                                    level = if (preset == NativeSpacePreset.Large) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                                    onClick = { preset = NativeSpacePreset.Large },
                                )
                                NativeButton(
                                    text = demoText("自定义"),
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
                                    text = demoStaticText("H+"),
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
                                    text = demoStaticText("V+"),
                                    size = NativeSize.Tiny,
                                    level = NativeButtonLevel.Secondary,
                                    onClick = { verticalSize = (verticalSize + 2).coerceAtMost(40) },
                                )
                                NativeButton(
                                    text = demoStaticText("Align:Start"),
                                    size = NativeSize.Tiny,
                                    level = if (alignMode == NativeSpaceAlign.Start) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                                    onClick = { alignMode = NativeSpaceAlign.Start },
                                )
                                NativeButton(
                                    text = demoStaticText("Align:Center"),
                                    size = NativeSize.Tiny,
                                    level = if (alignMode == NativeSpaceAlign.Center) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                                    onClick = { alignMode = NativeSpaceAlign.Center },
                                )
                                NativeButton(
                                    text = demoStaticText("Align:End"),
                                    size = NativeSize.Tiny,
                                    level = if (alignMode == NativeSpaceAlign.End) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                                    onClick = { alignMode = NativeSpaceAlign.End },
                                )
                            }
                            SpaceLane {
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
                                text = demoText(
                                    "当前：H={horizontal}dp / V={vertical}dp / align={align}",
                                    mapOf("horizontal" to horizontalSize, "vertical" to verticalSize, "align" to (alignMode ?: "undefined")),
                                ),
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
                    DocApiRow("modifier", "Modifier", "Modifier", "根布局修饰符。"),
                    DocApiRow("vertical", "Boolean", "false", "是否垂直布局"),
                    DocApiRow("size", "Dp", "Dp.Unspecified", "统一间距；未指定时使用 medium 的 12.dp / 8.dp。"),
                    DocApiRow("horizontalSize / verticalSize", "Dp", "12.dp / 8.dp", "横纵向独立间距，对齐 Naive UI medium gap。"),
                    DocApiRow("preset", "NativeSpacePreset?", "null", "预设尺寸（Small/Medium/Large），对应 Naive UI size 字符串。"),
                    DocApiRow("justify", "NativeSpaceJustify", "Start", "主轴排列方式"),
                    DocApiRow("align", "NativeSpaceAlign?", "null", "交叉轴对齐方式；null 对应 Naive UI align 未设置。"),
                    DocApiRow("reverse", "Boolean", "false", "是否反向排列内部元素"),
                    DocApiRow("rtl", "Boolean", "false", "Compose 便捷参数；Naive UI 通过 ConfigProvider rtl 注入。"),
                    DocApiRow("wrap", "Boolean", "true", "是否超宽换行；垂直模式下不会换行。"),
                    DocApiRow("inline", "Boolean", "false", "是否按内容宽度布局；false 时填满可用宽度。"),
                    DocApiRow("content", "@Composable () -> Unit", "-", "默认内容插槽。"),
                ),
            )
        }

        item {
            DocApiSection(
                title = "Space Compose API 差异",
                rows = listOf(
                    DocApiRow("wrap-item", "DOM API", "-", "Compose 没有额外 DOM 包裹层；子项直接由 Layout 测量和摆放。"),
                    DocApiRow("item-class / item-style", "DOM API", "-", "Compose 侧通过子项自己的 Modifier 表达样式，不提供 class/style 字符串。"),
                    DocApiRow("internal-use-gap", "Internal DOM API", "-", "浏览器 flex-gap 兼容分支在 Compose 中不需要。"),
                ),
            )
        }

        item {
            DocApiSection(
                title = "枚举说明",
                rows = listOf(
                    DocApiRow("NativeSpacePreset.Small", "enum", "-", "水平 8.dp，垂直 4.dp。"),
                    DocApiRow("NativeSpacePreset.Medium", "enum", "-", "水平 12.dp，垂直 8.dp。"),
                    DocApiRow("NativeSpacePreset.Large", "enum", "-", "水平 16.dp，垂直 12.dp。"),
                    DocApiRow("NativeSpaceJustify", "enum", "Start", "Start / End / Center / SpaceAround / SpaceBetween / SpaceEvenly"),
                    DocApiRow("NativeSpaceAlign", "enum", "null", "Start / Center / End / Baseline / Stretch"),
                ),
            )
        }
    }
}

@Composable
private fun SpaceLane(
    height: Dp = 96.dp,
    content: @Composable () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(palette.cardAlt)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        content()
    }
}

@Composable
private fun SpaceDemoButton(text: String) {
    NativeButton(
        text = text,
        onClick = {},
    )
}

@Composable
private fun TomatoGridRow() {
    NativeSpace(horizontalSize = 20.dp, verticalSize = 20.dp) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color(0xFFFF6347)),
            )
        }
    }
}

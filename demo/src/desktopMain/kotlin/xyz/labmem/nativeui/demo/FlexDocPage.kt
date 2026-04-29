package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeFlex
import xyz.labmem.nativeui.components.NativeFlexSize
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun FlexPageAdvanced() {
    val palette = NativeThemeDefaults.palette
    var rtlEnabled by remember { mutableStateOf(false) }
    var wrapEnabled by remember { mutableStateOf(true) }
    var sizeMode by remember { mutableStateOf<NativeFlexSize>(NativeFlexSize.Medium) }
    var alignMode by remember { mutableStateOf("center") }

    DocLazyPage {
        item {
            DocPageHeader(
                title = "弹性布局 Flex",
                subtitle = "自 `2.37.0` 开始提供。",
            )

        }

        item {

        }

        item {
            DocSection(title = "组件示例") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法（basic）",
                    description = "默认横向排列，支持自动换行。",
                    code = { """
                        NativeFlex {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Long! Long! Cross the line!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Long! Long! Cross the line!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "垂直布局（vertical）",
                    description = "vertical=true 时，主轴改为纵向。",
                    code = { """
                        NativeFlex(vertical = true, inline = true) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex(vertical = true, inline = true) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "末端对齐（from-end）",
                    description = "justify=\"end\"，整体靠主轴末端。",
                    code = { """
                        NativeFlex(
                            modifier = Modifier.fillMaxWidth(),
                            justify = "end",
                            wrap = false,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex(
                            modifier = Modifier.fillMaxWidth(),
                            justify = "end",
                            wrap = false,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "两端分布（space-between）",
                    description = "justify=\"space-between\"，首尾贴边，中间均分。",
                    code = { """
                        NativeFlex(
                            modifier = Modifier.fillMaxWidth(),
                            justify = "space-between",
                            wrap = false,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex(
                            modifier = Modifier.fillMaxWidth(),
                            justify = "space-between",
                            wrap = false,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "环绕分布（space-around）",
                    description = "justify=\"space-around\"，左右留白对称。",
                    code = { """
                        NativeFlex(
                            modifier = Modifier.fillMaxWidth(),
                            justify = "space-around",
                            size = NativeFlexSize.Large,
                            wrap = false,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex(
                            modifier = Modifier.fillMaxWidth(),
                            justify = "space-around",
                            size = NativeFlexSize.Large,
                            wrap = false,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "居中分布（center）",
                    description = "justify=\"center\"，整体居中。",
                    code = { """
                        NativeFlex(
                            modifier = Modifier.fillMaxWidth(),
                            justify = "center",
                            wrap = false,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex(
                            modifier = Modifier.fillMaxWidth(),
                            justify = "center",
                            wrap = false,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "Grid Debug",
                    description = "对齐 Naive UI 的调试示例：两行色块验证间距。",
                    code = { """
                        NativeFlex(vertical = true, size = NativeFlexSize.Number(20.dp), inline = true) {
                            FlexTomatoRow()
                            FlexTomatoRow()
                        }
                    """.trimIndent() },
                ) {
                    NativeFlex(vertical = true, size = NativeFlexSize.Number(20.dp), inline = true) {
                        FlexTomatoRow()
                        FlexTomatoRow()
                    }
                },
                DocDemoCardSpec(
                    title = "Rtl Debug",
                    description = "通过 RTL 环境验证排列方向。",
                    code = { """
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            NativeFlex {
                                FlexDemoChip("Oops!")
                                FlexDemoChip("Oops!")
                                FlexDemoChip("Long! Long! Cross the line!")
                            }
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
                    FlexLane {
                        if (rtlEnabled) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                NativeFlex {
                                    FlexDemoChip("Oops!")
                                    FlexDemoChip("Oops!")
                                    FlexDemoChip("Long! Long! Cross the line!")
                                }
                            }
                        } else {
                            NativeFlex {
                                FlexDemoChip("Oops!")
                                FlexDemoChip("Oops!")
                                FlexDemoChip("Long! Long! Cross the line!")
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "增强：对齐与间距调试",
                    description = "补充官方示例外的交互调试：size、align、wrap 组合。",
                    code = { """
                        NativeFlex(
                            align = alignMode,
                            wrap = wrapEnabled,
                            size = sizeMode,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Long! Long! Cross the line!")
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
                            text = demoStaticText("Small"),
                            size = NativeSize.Tiny,
                            level = if (sizeMode == NativeFlexSize.Small) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { sizeMode = NativeFlexSize.Small },
                        )
                        NativeButton(
                            text = demoStaticText("Medium"),
                            size = NativeSize.Tiny,
                            level = if (sizeMode == NativeFlexSize.Medium) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { sizeMode = NativeFlexSize.Medium },
                        )
                        NativeButton(
                            text = demoStaticText("Large"),
                            size = NativeSize.Tiny,
                            level = if (sizeMode == NativeFlexSize.Large) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { sizeMode = NativeFlexSize.Large },
                        )
                        NativeButton(
                            text = "16/8",
                            size = NativeSize.Tiny,
                            level = if (sizeMode == NativeFlexSize.Pair(horizontal = 16.dp, vertical = 8.dp)) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { sizeMode = NativeFlexSize.Pair(horizontal = 16.dp, vertical = 8.dp) },
                        )
                    }
                    DocDemoRow {
                        NativeButton(
                            text = demoStaticText("Align:Start"),
                            size = NativeSize.Tiny,
                            level = if (alignMode == "start") NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { alignMode = "start" },
                        )
                        NativeButton(
                            text = demoStaticText("Align:Center"),
                            size = NativeSize.Tiny,
                            level = if (alignMode == "center") NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { alignMode = "center" },
                        )
                        NativeButton(
                            text = demoStaticText("Align:End"),
                            size = NativeSize.Tiny,
                            level = if (alignMode == "end") NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { alignMode = "end" },
                        )
                    }
                    FlexLane(height = 108.dp) {
                        NativeFlex(
                            align = alignMode,
                            wrap = wrapEnabled,
                            size = sizeMode,
                        ) {
                            FlexDemoChip("A")
                            FlexDemoChip("B")
                            FlexDemoChip("C")
                            FlexDemoChip("Long! Long! Cross the line!")
                        }
                    }
                    Text(
                        text = demoText(
                            "当前：align={align} / wrap={wrap} / size={size}",
                            mapOf("align" to alignMode, "wrap" to wrapEnabled, "size" to sizeMode),
                        ),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
            ) },
        )
    }

        }

        item {
            DocApiSection(
        title = "NativeFlex API",
        rows = listOf(
            DocApiRow("align", "String?", "null", "交叉轴对齐方式，参考 align-items（start/end/center/stretch 等）"),
            DocApiRow("inline", "Boolean", "false", "是否为行内布局（不自动 fillMaxWidth）"),
            DocApiRow("justify", "String", "\"start\"", "主轴排列方式，参考 justify-content"),
            DocApiRow("size", "NativeFlexSize", "NativeFlexSize.Medium", "间距配置：预设/单值/水平垂直双值"),
            DocApiRow("vertical", "Boolean", "false", "是否垂直布局"),
            DocApiRow("wrap", "Boolean", "true", "是否允许换行（仅横向布局生效）"),
            DocApiRow("content", "@Composable () -> Unit", "-", "Flex 子内容"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
    )

        }

        item {
            DocApiSection(
        title = "NativeFlexSize API",
        rows = listOf(
            DocApiRow("Small", "object", "-", "预设间距：水平 8dp，垂直 4dp"),
            DocApiRow("Medium", "object", "-", "预设间距：水平 12dp，垂直 8dp"),
            DocApiRow("Large", "object", "-", "预设间距：水平 16dp，垂直 12dp"),
            DocApiRow("Number(value)", "data class", "-", "统一水平/垂直间距"),
            DocApiRow("Pair(horizontal, vertical)", "data class", "-", "分别指定水平、垂直间距"),
        ),
    )

        }

        item {
        }
    }
}

@Composable
private fun FlexLane(
    height: androidx.compose.ui.unit.Dp = 90.dp,
    content: @Composable () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .background(palette.cardAlt)
            .border(1.dp, palette.border)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        content()
    }
}

@Composable
private fun FlexDemoChip(text: String) {
    NativeButton(
        text = text,
        size = NativeSize.Small,
        onClick = {},
    )
}

@Composable
private fun FlexTomatoRow() {
    NativeFlex(
        size = NativeFlexSize.Number(20.dp),
        wrap = true,
        inline = true,
    ) {
        repeat(3) { index ->
            FlexColorCell("T${index + 1}")
        }
    }
}

@Composable
private fun FlexColorCell(text: String) {
    val palette = NativeThemeDefaults.palette
    val bg = if (palette.isDark) {
        palette.warning.copy(alpha = 0.72f)
    } else {
        palette.warning.copy(alpha = 0.86f)
    }
    Box(
        modifier = Modifier
            .width(56.dp)
            .height(56.dp)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
    }
}


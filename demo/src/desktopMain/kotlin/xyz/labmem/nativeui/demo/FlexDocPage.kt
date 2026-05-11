package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import xyz.labmem.nativeui.components.NativeSwitch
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
            DocSection(title = "组件示例") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "",
                    code = { """
                        NativeFlex {
                            // Defaults to display:flex with Naive UI medium gap: 8px 12px.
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
                    title = "垂直",
                    description = "",
                    code = { """
                        NativeFlex(vertical = true) {
                            // vertical maps to flex-direction: column; wrap is ignored.
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex(vertical = true) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "从尾部",
                    description = "",
                    code = { """
                        NativeFlex(justify = "end") {
                            // justify accepts CSS flex values such as flex-end/end.
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex(
                            justify = "end",
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "间隔",
                    description = "",
                    code = { """
                        NativeFlex(justify = "space-between") {
                            // space-between distributes free space between items.
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex(
                            justify = "space-between",
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "空间围绕",
                    description = "",
                    code = { """
                        NativeFlex(
                            // Large maps to Naive UI gapLarge: 12px 16px.
                            justify = "space-around",
                            size = NativeFlexSize.Large,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex(
                            justify = "space-around",
                            size = NativeFlexSize.Large,
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "从中间",
                    description = "",
                    code = { """
                        NativeFlex(justify = "center") {
                            // Center aligns the whole flex line on the main axis.
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    """.trimIndent() },
                ) {
                    FlexLane {
                        NativeFlex(
                            justify = "center",
                        ) {
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                            FlexDemoChip("Oops!")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "Grid Debug",
                    description = "",
                    code = { """
                        NativeFlex(vertical = true) {
                            // Child rows use inline flex so they keep their grid width.
                            FlexTomatoRow()
                            FlexTomatoRow()
                        }
                    """.trimIndent() },
                ) {
                    NativeFlex(vertical = true) {
                        FlexTomatoRow()
                        FlexTomatoRow()
                    }
                },
                DocDemoCardSpec(
                    title = "Rtl Debug",
                    description = "",
                    code = { """
                        NativeFlex(vertical = true) {
                            NativeFlex {
                                NativeSwitch(value = rtlEnabled, onValueChange = { rtlEnabled = it as Boolean })
                                Text("Rtl")
                            }
                            // Naive UI gets RTL from ConfigProvider; Compose uses LocalLayoutDirection.
                            if (rtlEnabled) CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                NativeFlex {
                                    FlexDemoChip("Oops!")
                                    FlexDemoChip("Oops!")
                                    FlexDemoChip("Long! Long! Cross the line!")
                                }
                            } else {
                                NativeFlex {
                                    FlexDemoChip("Oops!")
                                    FlexDemoChip("Oops!")
                                    FlexDemoChip("Long! Long! Cross the line!")
                                }
                            }
                        }
                    """.trimIndent() },
                ) {
                    NativeFlex(vertical = true) {
                        NativeFlex {
                            NativeSwitch(
                                value = rtlEnabled,
                                onValueChange = { rtlEnabled = it as Boolean },
                            )
                            Text(text = demoStaticText("Rtl"), color = palette.text, fontSize = 14.sp)
                        }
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
                            // align=null follows CSS normal/stretch; explicit values override it.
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
                            text = if (wrapEnabled) demoStaticText("换行：开") else demoStaticText("换行：关"),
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
                    DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
                    DocApiRow("align", "String?", "null", "交叉轴对齐方式；null/normal 遵循 CSS flex 默认 stretch，支持 start/end/center/stretch/baseline"),
                    DocApiRow("inline", "Boolean", "false", "是否为行内 flex；false 时占满可用宽度，true 时按内容宽度测量"),
                    DocApiRow("justify", "String", "\"start\"", "主轴排列方式；支持 start/end/center/space-between/space-around/space-evenly"),
                    DocApiRow("size", "NativeFlexSize", "NativeFlexSize.Medium", "间距配置：预设、单值或水平/垂直双值，对齐 Naive UI gap token"),
                    DocApiRow("vertical", "Boolean", "false", "是否垂直布局；true 时等价于 flex-direction: column"),
                    DocApiRow("reverse", "Boolean", "false", "是否按 row-reverse / column-reverse 反向排列"),
                    DocApiRow("wrap", "Boolean", "true", "是否允许横向换行；vertical=true 时和 Naive UI 一样强制 nowrap"),
                    DocApiRow("content", "@Composable () -> Unit", "-", "默认内容插槽；Compose 子项直接参与测量，不生成额外 DOM 包裹层"),
                ),
            )
        }

        item {
            DocApiSection(
                title = "Flex Compose API 差异",
                rows = listOf(
                    DocApiRow("size=[x, y]", "NativeFlexSize.Pair", "-", "Naive UI 数组 size 映射为 Pair(horizontal, vertical)"),
                    DocApiRow("rtl", "LocalLayoutDirection", "-", "Naive UI 通过 ConfigProvider rtl 注入；Compose 通过 LocalLayoutDirection 继承"),
                    DocApiRow("theme props", "NativeConfigProvider", "-", "Flex 没有独立视觉表面，主题差异主要体现在 gap token 与全局布局方向"),
                    DocApiRow("role=\"none\"", "平台差异", "-", "Web DOM role 在 Compose Desktop 中没有对应参数"),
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
    }
}

@Composable
private fun FlexLane(
    height: androidx.compose.ui.unit.Dp? = null,
    content: @Composable () -> Unit,
) {
    val laneModifier = if (height == null) {
        Modifier.fillMaxWidth()
    } else {
        Modifier.fillMaxWidth().height(height)
    }
    Box(
        modifier = laneModifier,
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
            .width(100.dp)
            .height(100.dp)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
    }
}


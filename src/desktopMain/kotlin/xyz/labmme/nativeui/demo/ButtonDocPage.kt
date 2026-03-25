package xyz.labmme.nativeui.demo

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import xyz.labmme.nativeui.components.NativeButton
import xyz.labmme.nativeui.components.NativeButtonLevel
import xyz.labmme.nativeui.components.NativeButtonPreviewState
import xyz.labmme.nativeui.components.NativeButtonTone
import xyz.labmme.nativeui.components.NativeSection
import xyz.labmme.nativeui.core.NativeSize
import xyz.labmme.nativeui.theme.NativeThemeDefaults

@Composable
fun ButtonPageAdvanced() {
    var clickCount by remember { mutableIntStateOf(0) }

    DocPageHeader(
        title = "按钮 Button",
        subtitle = "按钮用来触发一些操作。",
    )

    DocIntroSection(
        summary = "Button 是最常用的触发器，支持语义色、层级、形态和状态反馈。",
        notes = listOf(
            "主操作使用 Primary，次要操作使用 Default 或 Secondary，保持视觉主次清晰。",
            "危险行为建议使用 Warning 或 Error，并配合 Dialog 做二次确认。",
            "网络请求或耗时操作建议启用 loading，避免重复点击。",
        ),
    )

    NativeSection(title = "演示", subtitle = "每个卡片对应一组典型用法，可在右上角查看代码") {
        DocCardGrid(
            cards = listOf(
                DocDemoCardSpec(
                    title = "类型与层级",
                    description = "展示 tone 与 level 的组合差异，用于表达按钮语义和优先级。",
                    code = """
                        NativeButton(text = "默认", tone = NativeButtonTone.Default) {}
                        NativeButton(text = "主要", tone = NativeButtonTone.Primary) {}
                        NativeButton(
                            text = "次级",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Secondary
                        ) {}
                        NativeButton(
                            text = "幽灵",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Ghost
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(text = "默认", tone = NativeButtonTone.Default) {}
                        NativeButton(text = "主要", tone = NativeButtonTone.Primary) {}
                        NativeButton(text = "信息", tone = NativeButtonTone.Info) {}
                    }
                    DocDemoRow {
                        NativeButton(
                            text = "次级",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Secondary,
                        ) {}
                        NativeButton(
                            text = "幽灵",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Ghost,
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "尺寸与布局",
                    description = "展示不同尺寸和 block 模式，适合表单提交、卡片尾部操作栏。",
                    code = """
                        NativeButton(text = "小", size = NativeSize.Small) {}
                        NativeButton(text = "中", size = NativeSize.Medium) {}
                        NativeButton(text = "大", size = NativeSize.Large) {}
                        NativeButton(
                            text = "块级强调",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Secondary,
                            strong = true,
                            block = true
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(text = "小", tone = NativeButtonTone.Primary, size = NativeSize.Small) {}
                        NativeButton(text = "中", tone = NativeButtonTone.Primary, size = NativeSize.Medium) {}
                        NativeButton(text = "大", tone = NativeButtonTone.Primary, size = NativeSize.Large) {}
                    }
                    NativeButton(
                        text = "块级强调",
                        tone = NativeButtonTone.Primary,
                        level = NativeButtonLevel.Secondary,
                        strong = true,
                        block = true,
                    ) {}
                },
                DocDemoCardSpec(
                    title = "形状与插槽",
                    description = "展示 round、circle 以及 leading / trailing 插槽，适合图标按钮场景。",
                    code = """
                        NativeButton(text = "圆角", round = true) {}
                        NativeButton(
                            text = "",
                            tone = NativeButtonTone.Primary,
                            circle = true,
                            leading = { MiniPlusGlyph(Color.White) }
                        ) {}
                        NativeButton(
                            text = "前置",
                            leading = { SparkGlyph(Color.White) }
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(text = "圆角", tone = NativeButtonTone.Primary, round = true) {}
                        NativeButton(
                            text = "",
                            tone = NativeButtonTone.Primary,
                            circle = true,
                            leading = { MiniPlusGlyph(Color.White) },
                        ) {}
                    }
                    DocDemoRow {
                        NativeButton(
                            text = "前置",
                            tone = NativeButtonTone.Primary,
                            leading = { SparkGlyph(Color.White) },
                        ) {}
                        NativeButton(
                            text = "后置",
                            trailing = { SparkGlyph(NativeThemeDefaults.palette.textMuted) },
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "状态与交互",
                    description = "展示 loading、disabled 与点击回调，验证按钮行为反馈。",
                    code = """
                        NativeButton(text = "加载中", loading = true) {}
                        NativeButton(text = "禁用", enabled = false) {}
                        NativeButton(text = "点击 +1") { clickCount += 1 }
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(text = "加载中", tone = NativeButtonTone.Primary, loading = true) {}
                        NativeButton(text = "禁用", enabled = false) {}
                    }
                    DocDemoRow {
                        NativeButton(text = "点击 +1", tone = NativeButtonTone.Primary) { clickCount += 1 }
                        Text(
                            text = "点击次数：$clickCount",
                            color = NativeThemeDefaults.palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "自定义颜色与虚线",
                    description = "展示 color 与 dashed 参数，便于定制品牌色或弱强调按钮。",
                    code = """
                        NativeButton(
                            text = "自定义绿",
                            tone = NativeButtonTone.Primary,
                            color = Color(0xFF12B3A7)
                        ) {}
                        NativeButton(
                            text = "虚线",
                            level = NativeButtonLevel.Secondary,
                            dashed = true
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "自定义绿",
                            tone = NativeButtonTone.Primary,
                            color = Color(0xFF12B3A7),
                        ) {}
                        NativeButton(
                            text = "自定义橙",
                            tone = NativeButtonTone.Primary,
                            color = Color(0xFFE8892B),
                        ) {}
                    }
                    DocDemoRow {
                        NativeButton(
                            text = "虚线",
                            level = NativeButtonLevel.Secondary,
                            dashed = true,
                        ) {}
                        NativeButton(
                            text = "彩色虚线",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Secondary,
                            dashed = true,
                            color = Color(0xFF735BF2),
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "文档预览态",
                    description = "用于文档中直接展示 Hover / Pressed 状态，不依赖鼠标操作触发。",
                    code = """
                        NativeButton(
                            text = "悬浮",
                            tone = NativeButtonTone.Primary,
                            previewState = NativeButtonPreviewState.Hover
                        ) {}
                        NativeButton(
                            text = "按下",
                            tone = NativeButtonTone.Primary,
                            previewState = NativeButtonPreviewState.Pressed
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "悬浮",
                            tone = NativeButtonTone.Primary,
                            previewState = NativeButtonPreviewState.Hover,
                        ) {}
                        NativeButton(
                            text = "按下",
                            tone = NativeButtonTone.Primary,
                            previewState = NativeButtonPreviewState.Pressed,
                        ) {}
                    }
                },
            ),
        )
    }

    DocApiSection(
        title = "NativeButton API",
        rows = listOf(
            DocApiRow("text", "String", "-", "按钮文本"),
            DocApiRow("tone", "NativeButtonTone", "Default", "语义色（默认/主色/信息/成功/警告/错误）"),
            DocApiRow("level", "NativeButtonLevel", "Solid", "层级样式（实心/次级/幽灵等）"),
            DocApiRow("color", "Color?", "null", "覆盖主题主色"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸（Small/Medium/Large）"),
            DocApiRow("strong", "Boolean", "false", "强调模式"),
            DocApiRow("dashed", "Boolean", "false", "虚线边框"),
            DocApiRow("block", "Boolean", "false", "块级宽度"),
            DocApiRow("round / circle", "Boolean", "false", "圆角按钮与圆形按钮"),
            DocApiRow("enabled / loading", "Boolean", "true / false", "可用状态与加载状态"),
            DocApiRow("previewState", "NativeButtonPreviewState?", "null", "文档预览态"),
            DocApiRow("leading / trailing", "@Composable (() -> Unit)?", "null", "前后插槽"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onClick", "() -> Unit", "-", "点击回调"),
        ),
    )
}

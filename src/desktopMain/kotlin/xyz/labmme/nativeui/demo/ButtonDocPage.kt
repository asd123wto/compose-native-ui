package xyz.labmme.nativeui.demo

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    var loadingCompleteCount by remember { mutableIntStateOf(0) }
    var callbackLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val palette = NativeThemeDefaults.palette

    DocPageHeader(
        title = "按钮 Button",
        subtitle = "按钮用于触发即时操作，支持语义色、层级、图标、标签与状态反馈。",
    )

    DocIntroSection(
        summary = "Button 提供操作触发的完整表达：语义色、层级、图标、标签、状态与交互动效。",
        notes = listOf(
            "主操作建议使用 Primary，次要操作使用 Default/Secondary/Text，保持层级清晰。",
            "虚线按钮适合弱操作或可选动作；文本按钮适合工具栏和行内操作。",
            "标签按钮可表达 NEW/BETA 等提示，支持常驻标签与悬浮显示标签两种方式。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "代码为当前卡片实现（省略 import）") {
        DocCardGrid(
            cards = listOf(
                DocDemoCardSpec(
                    title = "基础类型",
                    description = "展示语义色与层级的基础组合。",
                    code = """
                        NativeButton(text = "默认") {}
                        NativeButton(text = "主要", tone = NativeButtonTone.Primary) {}
                        NativeButton(
                            text = "次级",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Secondary
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(text = "默认") {}
                        NativeButton(text = "主要", tone = NativeButtonTone.Primary) {}
                        NativeButton(text = "信息", tone = NativeButtonTone.Info) {}
                    }
                    DocDemoRow {
                        NativeButton(text = "成功", tone = NativeButtonTone.Success) {}
                        NativeButton(text = "警告", tone = NativeButtonTone.Warning) {}
                        NativeButton(text = "错误", tone = NativeButtonTone.Error) {}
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
                    title = "虚线按钮",
                    description = "虚线边框已增强对比度，默认和语义色在浅/深色模式都清晰可见。",
                    code = """
                        NativeButton(text = "默认虚线", dashed = true) {}
                        NativeButton(
                            text = "主色虚线",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Secondary,
                            dashed = true
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(text = "默认虚线", level = NativeButtonLevel.Secondary, dashed = true) {}
                        NativeButton(
                            text = "主色虚线",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Secondary,
                            dashed = true,
                        ) {}
                    }
                    DocDemoRow {
                        NativeButton(
                            text = "信息虚线",
                            tone = NativeButtonTone.Info,
                            level = NativeButtonLevel.Secondary,
                            dashed = true,
                        ) {}
                        NativeButton(
                            text = "自定义虚线",
                            tone = NativeButtonTone.Primary,
                            color = Color(0xFF7B5CFF),
                            level = NativeButtonLevel.Secondary,
                            dashed = true,
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "文本按钮",
                    description = "Text 层级适合行内操作、表格工具栏、辅助动作。",
                    code = """
                        NativeButton(
                            text = "文本默认",
                            level = NativeButtonLevel.Text
                        ) {}
                        NativeButton(
                            text = "文本主色",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Text
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(text = "文本默认", level = NativeButtonLevel.Text) {}
                        NativeButton(
                            text = "文本主色",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Text,
                        ) {}
                        NativeButton(
                            text = "文本警告",
                            tone = NativeButtonTone.Warning,
                            level = NativeButtonLevel.Text,
                        ) {}
                    }
                    DocDemoRow {
                        NativeButton(
                            text = "文本禁用",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Text,
                            enabled = false,
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "图标按钮",
                    description = "支持仅图标按钮、前后图标按钮，适合工具栏和快捷操作入口。",
                    code = """
                        NativeButton(
                            text = "",
                            tone = NativeButtonTone.Primary,
                            circle = true,
                            leading = { MiniPlusGlyph(Color.White) }
                        ) {}
                        NativeButton(
                            text = "下载",
                            tone = NativeButtonTone.Primary,
                            leading = { SparkGlyph(Color.White) }
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "",
                            tone = NativeButtonTone.Primary,
                            circle = true,
                            leading = { MiniPlusGlyph(Color.White) },
                        ) {}
                        NativeButton(
                            text = "",
                            tone = NativeButtonTone.Default,
                            circle = true,
                            leading = { SparkGlyph(palette.text) },
                        ) {}
                    }
                    DocDemoRow {
                        NativeButton(
                            text = "前置图标",
                            tone = NativeButtonTone.Primary,
                            leading = { SparkGlyph(Color.White) },
                        ) {}
                        NativeButton(
                            text = "后置图标",
                            trailing = { SparkGlyph(palette.textMuted) },
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "标签与 Popover",
                    description = "支持常驻标签和悬浮 Popover 提示，交互表现更接近 Naive UI 风格。",
                    code = """
                        NativeButton(
                            text = "稳定版",
                            tone = NativeButtonTone.Primary,
                            color = Color(0xFFFFFFFF),
                            tag = "NEW"
                        ) {}
                        NativeButton(
                            text = "实验特性",
                            level = NativeButtonLevel.Secondary,
                            tag = "BETA",
                            tagOnHover = true
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "稳定版",
                            tone = NativeButtonTone.Primary,
                            color = Color(0xFFFFFFFF),
                            tag = "NEW",
                        ) {}
                        NativeButton(
                            text = "实验特性",
                            level = NativeButtonLevel.Secondary,
                            tag = "BETA",
                            tagOnHover = true,
                        ) {}
                    }
                    DocDemoRow {
                        NativeButton(
                            text = "文档中心",
                            level = NativeButtonLevel.Text,
                            tone = NativeButtonTone.Info,
                            tag = "HOT",
                            tagOnHover = true,
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "展示 Tiny/Small/Medium/Large 尺寸和块级按钮布局。",
                    code = """
                        NativeButton(text = "极小", size = NativeSize.Tiny) {}
                        NativeButton(text = "小", size = NativeSize.Small) {}
                        NativeButton(text = "中", size = NativeSize.Medium) {}
                        NativeButton(text = "大", size = NativeSize.Large) {}
                        NativeButton(
                            text = "块级强调按钮",
                            tone = NativeButtonTone.Primary,
                            level = NativeButtonLevel.Secondary,
                            strong = true,
                            block = true
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(text = "极小", tone = NativeButtonTone.Primary, size = NativeSize.Tiny) {}
                        NativeButton(text = "小", tone = NativeButtonTone.Primary, size = NativeSize.Small) {}
                        NativeButton(text = "中", tone = NativeButtonTone.Primary, size = NativeSize.Medium) {}
                        NativeButton(text = "大", tone = NativeButtonTone.Primary, size = NativeSize.Large) {}
                    }
                    NativeButton(
                        text = "块级强调按钮",
                        tone = NativeButtonTone.Primary,
                        level = NativeButtonLevel.Secondary,
                        strong = true,
                        block = true,
                    ) {}
                },
                DocDemoCardSpec(
                    title = "状态",
                    description = "展示 disabled 与 callback 控制 loading（点击后加载 3 秒自动恢复）。",
                    code = """
                        var callbackLoading by remember { mutableStateOf(false) }
                        NativeButton(
                            text = if (callbackLoading) "加载中..." else "点击加载 3 秒",
                            tone = NativeButtonTone.Primary,
                            loading = callbackLoading,
                        ) {
                            if (callbackLoading) return@NativeButton
                            callbackLoading = true
                            scope.launch {
                                delay(3000)
                                callbackLoading = false
                            }
                        }
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = if (callbackLoading) "加载中..." else "点击加载 3 秒",
                            tone = NativeButtonTone.Primary,
                            loading = callbackLoading,
                        ) {
                            if (callbackLoading) return@NativeButton
                            callbackLoading = true
                            scope.launch {
                                delay(3000)
                                callbackLoading = false
                                loadingCompleteCount += 1
                            }
                        }
                        NativeButton(text = "禁用", enabled = false) {}
                        NativeButton(text = "点击 +1", tone = NativeButtonTone.Primary) { clickCount += 1 }
                    }
                    Text(
                        text = "加载完成次数：$loadingCompleteCount，普通点击次数：$clickCount",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "预览态",
                    description = "用于文档中直接展示 Hover / Pressed 视觉状态。",
                    code = """
                        NativeButton(
                            text = "悬浮态",
                            tone = NativeButtonTone.Primary,
                            previewState = NativeButtonPreviewState.Hover
                        ) {}
                        NativeButton(
                            text = "按下态",
                            tone = NativeButtonTone.Primary,
                            previewState = NativeButtonPreviewState.Pressed
                        ) {}
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "悬浮态",
                            tone = NativeButtonTone.Primary,
                            previewState = NativeButtonPreviewState.Hover,
                        ) {}
                        NativeButton(
                            text = "按下态",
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
            DocApiRow("text", "String", "-", "按钮文本；配合 circle 可为空"),
            DocApiRow("tone", "NativeButtonTone", "Default", "语义色（Default/Primary/Info/Success/Warning/Error）"),
            DocApiRow("level", "NativeButtonLevel", "Solid", "层级（Solid/Secondary/Tertiary/Quaternary/Ghost/Text）"),
            DocApiRow("color", "Color?", "null", "覆盖 tone 的自定义主色"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸（Tiny/Small/Medium/Large）"),
            DocApiRow("strong", "Boolean", "false", "强调模式"),
            DocApiRow("dashed", "Boolean", "false", "启用虚线边框"),
            DocApiRow("block", "Boolean", "false", "块级宽度"),
            DocApiRow("round / circle", "Boolean", "false", "圆角按钮 / 圆形按钮"),
            DocApiRow("loading / enabled", "Boolean", "false / true", "加载与禁用状态"),
            DocApiRow("tag", "String?", "null", "按钮角标文案，如 NEW/BETA"),
            DocApiRow("tagOnHover", "Boolean", "false", "true 时仅悬浮显示 tag"),
            DocApiRow("previewState", "NativeButtonPreviewState?", "null", "文档预览态（Hover/Pressed）"),
            DocApiRow("leading / trailing", "@Composable (() -> Unit)?", "null", "前后插槽（图标等）"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onClick", "() -> Unit", "-", "点击回调"),
        ),
    )

    DocSummarySection(
        summary = "Button 页面已覆盖从基础到高级的完整能力，示例代码均可直接复制为受控写法。",
        highlights = listOf(
            "类型、尺寸、状态、预览态分离展示，便于按场景选型。",
            "标签、图标、虚线、文本按钮都提供独立示例和对应 API。",
            "加载示例采用回调控制，演示真实业务中的异步按钮状态流转。",
        ),
    )
}

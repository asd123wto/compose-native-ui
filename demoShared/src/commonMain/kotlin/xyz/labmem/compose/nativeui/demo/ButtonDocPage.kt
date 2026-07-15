package xyz.labmem.compose.nativeui.demo

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.LocalNativeExternalUriHandler
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private const val ButtonExternalLink = "https://www.naiveui.com/zh-CN/os-theme/components/button"

@Composable
fun ButtonPageAdvanced() {
    val palette = NativeThemeDefaults.palette
    val scope = rememberCoroutineScope()
    val externalUriHandler = LocalNativeExternalUriHandler.current

    var clickCount by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var loadDone by remember { mutableIntStateOf(0) }

    DocPageHeader(
        title = "按钮 Button",
        subtitle = "按钮用来触发一些操作。",
    )


    DocSection(title = "组件示例") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础",
                    description = "按钮 type：default / tertiary / primary / info / success / warning / error。",
                    code = { """
                        NativeButton(text = "Default", type = NativeButtonType.Default) {}
                        NativeButton(text = "Tertiary", type = NativeButtonType.Tertiary) {}
                        NativeButton(text = "Primary", type = NativeButtonType.Primary) {}
                        NativeButton(text = "Info", type = NativeButtonType.Info) {}
                        NativeButton(text = "Success", type = NativeButtonType.Success) {}
                        NativeButton(text = "Warning", type = NativeButtonType.Warning) {}
                        NativeButton(text = "Error", type = NativeButtonType.Error) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Default"), type = NativeButtonType.Default) {}
                        NativeButton(text = demoStaticText("Tertiary"), type = NativeButtonType.Tertiary) {}
                        NativeButton(text = demoStaticText("Primary"), type = NativeButtonType.Primary) {}
                    }
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Info"), type = NativeButtonType.Info) {}
                        NativeButton(text = demoStaticText("Success"), type = NativeButtonType.Success) {}
                        NativeButton(text = demoStaticText("Warning"), type = NativeButtonType.Warning) {}
                        NativeButton(text = demoStaticText("Error"), type = NativeButtonType.Error) {}
                    }
                },
                DocDemoCardSpec(
                    title = "次要按钮",
                    description = "secondary + strong，支持多类型。",
                    code = { """
                        NativeButton(text = "Default", secondary = true, strong = true) {}
                        NativeButton(text = "Primary", type = NativeButtonType.Primary, secondary = true, strong = true) {}
                        NativeButton(text = "Info", type = NativeButtonType.Info, secondary = true, strong = true) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Default"), secondary = true, strong = true) {}
                        NativeButton(text = demoStaticText("Primary"), type = NativeButtonType.Primary, secondary = true, strong = true) {}
                        NativeButton(text = demoStaticText("Info"), type = NativeButtonType.Info, secondary = true, strong = true) {}
                    }
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Success"), type = NativeButtonType.Success, secondary = true, strong = true) {}
                        NativeButton(text = demoStaticText("Warning"), type = NativeButtonType.Warning, secondary = true, strong = true) {}
                        NativeButton(text = demoStaticText("Error"), type = NativeButtonType.Error, secondary = true, strong = true) {}
                    }
                },
                DocDemoCardSpec(
                    title = "次次要按钮",
                    description = "tertiary 层级。",
                    code = { """
                        NativeButton(text = "Default", tertiary = true) {}
                        NativeButton(text = "Primary", type = NativeButtonType.Primary, tertiary = true) {}
                        NativeButton(text = "Info", type = NativeButtonType.Info, tertiary = true) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Default"), tertiary = true) {}
                        NativeButton(text = demoStaticText("Primary"), type = NativeButtonType.Primary, tertiary = true) {}
                        NativeButton(text = demoStaticText("Info"), type = NativeButtonType.Info, tertiary = true) {}
                    }
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Success"), type = NativeButtonType.Success, tertiary = true) {}
                        NativeButton(text = demoStaticText("Warning"), type = NativeButtonType.Warning, tertiary = true) {}
                        NativeButton(text = demoStaticText("Error"), type = NativeButtonType.Error, tertiary = true) {}
                    }
                },
                DocDemoCardSpec(
                    title = "次次次要按钮",
                    description = "quaternary 层级。",
                    code = { """
                        NativeButton(text = "Default", quaternary = true) {}
                        NativeButton(text = "Primary", type = NativeButtonType.Primary, quaternary = true) {}
                        NativeButton(text = "Info", type = NativeButtonType.Info, quaternary = true) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Default"), quaternary = true) {}
                        NativeButton(text = demoStaticText("Primary"), type = NativeButtonType.Primary, quaternary = true) {}
                        NativeButton(text = demoStaticText("Info"), type = NativeButtonType.Info, quaternary = true) {}
                    }
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Success"), type = NativeButtonType.Success, quaternary = true) {}
                        NativeButton(text = demoStaticText("Warning"), type = NativeButtonType.Warning, quaternary = true) {}
                        NativeButton(text = demoStaticText("Error"), type = NativeButtonType.Error, quaternary = true) {}
                    }
                },
                DocDemoCardSpec(
                    title = "虚线按钮",
                    description = "使用 dashed 开启虚线边框。",
                    code = { """
                        NativeButton(text = "Default", dashed = true) {}
                        NativeButton(text = "Primary", type = NativeButtonType.Primary, dashed = true) {}
                        NativeButton(text = "Info", type = NativeButtonType.Info, dashed = true) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Default"), dashed = true) {}
                        NativeButton(text = demoStaticText("Primary"), type = NativeButtonType.Primary, dashed = true) {}
                        NativeButton(text = demoStaticText("Info"), type = NativeButtonType.Info, dashed = true) {}
                    }
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Success"), type = NativeButtonType.Success, dashed = true) {}
                        NativeButton(text = demoStaticText("Warning"), type = NativeButtonType.Warning, dashed = true) {}
                        NativeButton(text = demoStaticText("Error"), type = NativeButtonType.Error, dashed = true) {}
                    }
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "tiny / small / medium / large。",
                    code = { """
                        NativeButton(text = "小小", size = NativeSize.Tiny, secondary = true, strong = true) {}
                        NativeButton(text = "小", size = NativeSize.Small, secondary = true, strong = true) {}
                        NativeButton(text = "中", size = NativeSize.Medium, secondary = true, strong = true) {}
                        NativeButton(text = "大", size = NativeSize.Large, secondary = true, strong = true) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("小小"), size = NativeSize.Tiny, secondary = true, strong = true) {}
                        NativeButton(text = demoText("小"), size = NativeSize.Small, secondary = true, strong = true) {}
                        NativeButton(text = demoText("中"), size = NativeSize.Medium, secondary = true, strong = true) {}
                        NativeButton(text = demoText("大"), size = NativeSize.Large, secondary = true, strong = true) {}
                    }
                },
                DocDemoCardSpec(
                    title = "文本按钮",
                    description = "text 模式常用于行内轻操作。",
                    code = { """
                        val externalUriHandler = LocalNativeExternalUriHandler.current
                        val scope = rememberCoroutineScope()

                        NativeButton(
                            text = "那车头依然吐着烟",
                            textMode = true,
                            icon = { SparkGlyph(palette.textMuted) },
                        ) {
                            scope.launch {
                                externalUriHandler.open("$ButtonExternalLink")
                            }
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("那车头依然吐着烟"),
                            textMode = true,
                            icon = { SparkGlyph(palette.textMuted) },
                        ) {
                            scope.launch {
                                externalUriHandler.open(ButtonExternalLink)
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "标签（语义渲染）",
                    description = "桌面端保留 tagName / attrType 参数，便于跨端 API 对齐。",
                    code = { """
                        val externalUriHandler = LocalNativeExternalUriHandler.current
                        val scope = rememberCoroutineScope()

                        NativeButton(
                            text = "打开外链",
                            type = NativeButtonType.Primary,
                            textMode = true,
                            tagName = "a",
                            attrType = NativeButtonAttrType.Button,
                        ) {
                            scope.launch {
                                externalUriHandler.open("$ButtonExternalLink")
                            }
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("打开外链"),
                            type = NativeButtonType.Primary,
                            textMode = true,
                            tagName = "a",
                            attrType = NativeButtonAttrType.Button,
                        ) {
                            scope.launch {
                                externalUriHandler.open(ButtonExternalLink)
                            }
                        }
                        NativeButton(
                            text = demoText("提交"),
                            type = NativeButtonType.Primary,
                            attrType = NativeButtonAttrType.Submit,
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "禁用",
                    description = "disabled=true。",
                    code = { """
                        NativeButton(text = "不许点", disabled = true) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("不许点"), disabled = true) {}
                    }
                },
                DocDemoCardSpec(
                    title = "图标",
                    description = "支持 icon 与 iconPlacement。",
                    code = { """
                        NativeButton(
                            text = "+100 元",
                            secondary = true,
                            strong = true,
                            icon = { SparkGlyph(palette.primary) },
                        ) {}
                        NativeButton(
                            text = "+100 元",
                            secondary = true,
                            strong = true,
                            iconPlacement = NativeButtonIconPlacement.Right,
                            icon = { SparkGlyph(palette.primary) },
                        ) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("+100 元"),
                            secondary = true,
                            strong = true,
                            icon = { SparkGlyph(palette.primary) },
                        ) {}
                        NativeButton(
                            text = demoText("+100 元"),
                            secondary = true,
                            strong = true,
                            iconPlacement = NativeButtonIconPlacement.Right,
                            icon = { SparkGlyph(palette.primary) },
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "事件",
                    description = "点击回调。",
                    code = { """
                        var clickCount by remember { mutableIntStateOf(0) }
                        NativeButton(text = "点它") { clickCount += 1 }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("点它")) { clickCount += 1 }
                        Text(
                            demoText("点击次数：{count}", mapOf("count" to clickCount)),
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "形状",
                    description = "circle / round / 默认。",
                    code = { """
                        NativeButton(text = "", circle = true, icon = { SparkGlyph(palette.text) }) {}
                        NativeButton(text = "圆角", round = true) {}
                        NativeButton(text = "方形") {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = "", circle = true, icon = { SparkGlyph(palette.text) }) {}
                        NativeButton(text = demoText("圆角"), round = true) {}
                        NativeButton(text = demoText("方形")) {}
                    }
                },
                DocDemoCardSpec(
                    title = "透明背景",
                    description = "ghost 模式。",
                    code = { """
                        NativeButton(text = "Default", ghost = true) {}
                        NativeButton(text = "Primary", type = NativeButtonType.Primary, ghost = true) {}
                        NativeButton(text = "Info", type = NativeButtonType.Info, ghost = true) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Default"), ghost = true) {}
                        NativeButton(text = demoStaticText("Primary"), type = NativeButtonType.Primary, ghost = true) {}
                        NativeButton(text = demoStaticText("Info"), type = NativeButtonType.Info, ghost = true) {}
                    }
                    DocDemoRow {
                        NativeButton(text = demoStaticText("Success"), type = NativeButtonType.Success, ghost = true) {}
                        NativeButton(text = demoStaticText("Warning"), type = NativeButtonType.Warning, ghost = true) {}
                        NativeButton(text = demoStaticText("Error"), type = NativeButtonType.Error, ghost = true) {}
                    }
                },
                DocDemoCardSpec(
                    title = "加载中",
                    description = "点击后进入 loading，2 秒恢复。",
                    code = { """
                        var loading by remember { mutableStateOf(false) }
                        NativeButton(text = "点我", loading = loading) {
                            if (loading) return@NativeButton
                            loading = true
                            scope.launch {
                                delay(2000)
                                loading = false
                            }
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("点我"),
                            loading = loading,
                            icon = { SparkGlyph(Color.White) },
                            type = NativeButtonType.Primary,
                        ) {
                            if (loading) return@NativeButton
                            loading = true
                            scope.launch {
                                delay(2000)
                                loading = false
                                loadDone += 1
                            }
                        }
                        NativeButton(
                            text = demoText("文本加载"),
                            loading = loading,
                            textMode = true,
                            icon = { SparkGlyph(palette.primary) },
                        ) {}
                    }
                    Text(
                        demoText("加载完成次数：{count}", mapOf("count" to loadDone)),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "自定义颜色",
                    description = "color + textColor，自定义主色。",
                    code = { """
                        NativeButton(text = "#8a2be2", color = Color(0xFF8A2BE2), icon = { SparkGlyph(Color.White) }) {}
                        NativeButton(text = "#ff69b4", color = Color(0xFFFF69B4), icon = { SparkGlyph(Color.White) }) {}
                        NativeButton(text = "#8a2be2", color = Color(0xFF8A2BE2), ghost = true) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = "#8a2be2", color = Color(0xFF8A2BE2), icon = { SparkGlyph(Color.White) }) {}
                        NativeButton(text = "#ff69b4", color = Color(0xFFFF69B4), icon = { SparkGlyph(Color.White) }) {}
                    }
                    DocDemoRow {
                        NativeButton(text = "#8a2be2", color = Color(0xFF8A2BE2), ghost = true) {}
                        NativeButton(text = "#ff69b4", color = Color(0xFFFF69B4), textMode = true, textColor = Color(0xFFFF69B4)) {}
                    }
                },
                DocDemoCardSpec(
                    title = "按钮组",
                    description = "按钮组合并布局，支持横向和纵向。",
                    code = { """
                        NativeButtonGroup(vertical = true) {
                            NativeButton(text = "活着", round = true, icon = { SparkGlyph(palette.text) }) {}
                            NativeButton(text = "不多", ghost = true, icon = { SparkGlyph(palette.text) }) {}
                            NativeButton(text = "不少", icon = { SparkGlyph(palette.text) }) {}
                        }
                        NativeButtonGroup(vertical = true, size = NativeSize.Large) {
                            NativeButton(text = "幸福", icon = { SparkGlyph(palette.primary) }) {}
                            NativeButton(text = "刚好", icon = { SparkGlyph(palette.primary) }) {}
                            NativeButton(text = "够用", ghost = true, round = true, icon = { SparkGlyph(palette.primary) }) {}
                        }
                        NativeButtonGroup(size = NativeSize.Small) {
                            NativeButton(text = "活着", type = NativeButtonType.Default, round = true, icon = { SparkGlyph(palette.text) }) {}
                            NativeButton(text = "其实", type = NativeButtonType.Default, icon = { SparkGlyph(palette.text) }) {}
                            NativeButton(text = "很好", type = NativeButtonType.Default, icon = { SparkGlyph(palette.text) }) {}
                        }
                        NativeButtonGroup {
                            NativeButton(text = "再吃", ghost = true, icon = { SparkGlyph(palette.primary) }) {}
                            NativeButton(text = "一颗", ghost = true, icon = { SparkGlyph(palette.primary) }) {}
                            NativeButton(text = "苹果", round = true, icon = { SparkGlyph(palette.primary) }) {}
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButtonGroup(vertical = true) {
                            NativeButton(text = demoText("活着"), round = true, icon = { SparkGlyph(palette.text) }) {}
                            NativeButton(text = demoText("不多"), ghost = true, icon = { SparkGlyph(palette.text) }) {}
                            NativeButton(text = demoText("不少"), icon = { SparkGlyph(palette.text) }) {}
                        }
                    }
                    DocDemoRow {
                        NativeButtonGroup(vertical = true, size = NativeSize.Large) {
                            NativeButton(text = demoText("幸福"), icon = { SparkGlyph(palette.primary) }) {}
                            NativeButton(text = demoText("刚好"), icon = { SparkGlyph(palette.primary) }) {}
                            NativeButton(text = demoText("够用"), ghost = true, round = true, icon = { SparkGlyph(palette.primary) }) {}
                        }
                    }
                    DocDemoRow {
                        NativeButtonGroup(size = NativeSize.Small) {
                            NativeButton(text = demoText("活着"), type = NativeButtonType.Default, round = true, icon = { SparkGlyph(palette.text) }) {}
                            NativeButton(text = demoText("其实"), type = NativeButtonType.Default, icon = { SparkGlyph(palette.text) }) {}
                            NativeButton(text = demoText("很好"), type = NativeButtonType.Default, icon = { SparkGlyph(palette.text) }) {}
                        }
                    }
                    DocDemoRow {
                        NativeButtonGroup {
                            NativeButton(text = demoText("再吃"), ghost = true, icon = { SparkGlyph(palette.primary) }) {}
                            NativeButton(text = demoText("一颗"), ghost = true, icon = { SparkGlyph(palette.primary) }) {}
                            NativeButton(text = demoText("苹果"), round = true, icon = { SparkGlyph(palette.primary) }) {}
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "图标作为按钮",
                    description = "只显示图标，常用于工具栏入口。",
                    code = { """
                        NativeButton(
                            text = "",
                            textMode = true,
                            icon = { SparkGlyph(LocalNativeButtonContentColor.current) },
                        ) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "",
                            textMode = true,
                            size = NativeSize.Small,
                            icon = { SparkGlyph(LocalNativeButtonContentColor.current) },
                        ) {}
                        NativeButton(
                            text = "",
                            textMode = true,
                            icon = { SparkGlyph(LocalNativeButtonContentColor.current) },
                        ) {}
                        NativeButton(
                            text = "",
                            textMode = true,
                            size = NativeSize.Large,
                            icon = { SparkGlyph(LocalNativeButtonContentColor.current) },
                        ) {}
                        NativeButton(
                            text = "",
                            textMode = true,
                            disabled = true,
                            icon = { SparkGlyph(LocalNativeButtonContentColor.current) },
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "配合 Popover 的特殊情况",
                    description = "禁用按钮也可展示悬浮提示（桌面端通过 hover 角标模拟）。",
                    code = { """
                        NativeButton(
                            text = "突破",
                            disabled = true,
                            tag = "提示",
                            tagOnHover = true,
                        ) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("突破"),
                            disabled = true,
                            tag = demoStaticText("提示"),
                            tagOnHover = true,
                        ) {}
                        NativeButton(
                            text = demoText("惦记"),
                            disabled = true,
                            tag = demoStaticText("说明"),
                            tagOnHover = true,
                        ) {}
                    }
                },
            ) },
        )
    }

    DocSection(
        title = "Compose 拓展",
        subtitle = "官方能力之上的桌面增强：预览态、角标、加载图标参数",
    ) {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "预览态",
                    description = "文档中可直接展示 hover / pressed。",
                    code = { """
                        NativeButton(
                            text = "悬浮态",
                            type = NativeButtonType.Primary,
                            previewState = NativeButtonPreviewState.Hover,
                        ) {}
                        NativeButton(
                            text = "按下态",
                            type = NativeButtonType.Primary,
                            previewState = NativeButtonPreviewState.Pressed,
                        ) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("悬浮态"),
                            type = NativeButtonType.Primary,
                            previewState = NativeButtonPreviewState.Hover,
                        ) {}
                        NativeButton(
                            text = demoText("按下态"),
                            type = NativeButtonType.Primary,
                            previewState = NativeButtonPreviewState.Pressed,
                        ) {}
                    }
                },
                DocDemoCardSpec(
                    title = "角标",
                    description = "支持常驻角标与 hover 弹出角标。",
                    code = { """
                        NativeButton(text = "稳定版", tag = "NEW") {}
                        NativeButton(text = "实验版", tag = "BETA", tagOnHover = true) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("稳定版"), tag = "NEW") {}
                        NativeButton(text = demoText("实验版"), tag = demoStaticText("BETA"), tagOnHover = true) {}
                    }
                },
                DocDemoCardSpec(
                    title = "加载图标参数",
                    description = "可调加载环线宽与缩放。",
                    code = { """
                        NativeButton(
                            text = "自定义加载",
                            loading = true,
                            spinProps = NativeButtonSpinProps(strokeWidth = 3f, scale = 1.2f),
                        ) {}
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("自定义加载"),
                            loading = true,
                            spinProps = NativeButtonSpinProps(strokeWidth = 3f, scale = 1.2f),
                        ) {}
                    }
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeButton API（官方对齐）",
        rows = listOf(
            DocApiRow("text", "String", "-", "按钮文本，可为空（配合 circle 或图标按钮）"),
            DocApiRow("type", "NativeButtonType?", "null", "按钮类型（default / tertiary / primary / info / success / warning / error）"),
            DocApiRow("secondary", "Boolean", "false", "次要按钮"),
            DocApiRow("tertiary", "Boolean", "false", "次次要按钮"),
            DocApiRow("quaternary", "Boolean", "false", "次次次要按钮"),
            DocApiRow("textMode", "Boolean", "false", "文本按钮（Naive 的 text）"),
            DocApiRow("ghost", "Boolean", "false", "透明背景按钮"),
            DocApiRow("dashed", "Boolean", "false", "虚线边框"),
            DocApiRow("strong", "Boolean?", "null", "文字加粗；null 时读取 Button 全局默认，最终默认 false"),
            DocApiRow("block", "Boolean", "false", "块级按钮"),
            DocApiRow("round / circle", "Boolean", "false", "圆角按钮 / 圆形按钮"),
            DocApiRow("color", "Color?", "null", "按钮颜色"),
            DocApiRow("textColor", "Color?", "null", "文本颜色"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时读取 Button 全局默认，最终默认 Medium"),
            DocApiRow("bordered", "Boolean?", "null", "显式值优先；null 时读取 Button 全局默认，最终默认 true"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用"),
            DocApiRow("focusable", "Boolean", "true", "是否可聚焦"),
            DocApiRow("keyboard", "Boolean", "true", "是否支持 Enter/Space 键盘触发"),
            DocApiRow("loading", "Boolean", "false", "是否加载中"),
            DocApiRow("iconPlacement", "NativeButtonIconPlacement", "Left", "图标位置"),
            DocApiRow("icon", "@Composable (() -> Unit)?", "null", "图标插槽"),
            DocApiRow("content", "@Composable RowScope.() -> Unit", "null", "自定义按钮内容；不传时使用 text"),
            DocApiRow("attrType", "NativeButtonAttrType", "Button", "按钮语义类型（Button / Submit / Reset）"),
            DocApiRow("tagName", "String", "\"button\"", "语义渲染标签（桌面端用于跨端 API 对齐）"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onClick", "() -> Unit", "-", "点击回调"),
        ),
    )

    DocApiSection(
        title = "NativeButton API（Compose 拓展）",
        rows = listOf(
            DocApiRow("previewState", "NativeButtonPreviewState?", "null", "文档预览态（Hover / Pressed）"),
            DocApiRow("tag", "String?", "null", "角标文本"),
            DocApiRow("tagOnHover", "Boolean", "false", "仅悬浮显示角标"),
            DocApiRow("spinProps", "NativeButtonSpinProps", "NativeButtonSpinProps()", "加载图标参数（线宽与缩放）"),
            DocApiRow("pressRepeat", "NativeButtonPressRepeat?", "null", "按住后重复触发；用于 InputNumber 这类 icon-only text button 的连续动作。"),
            DocApiRow("tone / level", "NativeButtonTone / NativeButtonLevel", "Default / Solid", "旧版兼容参数（建议新代码优先使用 type + secondary/tertiary/quaternary 等）"),
            DocApiRow("leading / trailing", "@Composable (() -> Unit)?", "null", "旧版前后插槽兼容"),
            DocApiRow("enabled", "Boolean", "true", "旧版兼容开关，最终状态为 enabled && !disabled"),
            DocApiRow("style", "NativeButtonStyle", "NativeButtonStyle()", "为 root、label、icon 提供读取 NativePartState 的单实例样式。", descriptionKey = "demo.customization.api.button.style"),
            DocApiRow("interactions", "NativeButtonInteractions", "NativeButtonInteractions()", "为 root、label、icon 绑定操作与 hover 事件；focus callback 当前仅 root。", descriptionKey = "demo.customization.api.button.interactions"),
        ),
        eventRows = listOf(
            DocApiRow("onClick / part events", "() -> Unit / NativePointerEvent", "-", "主 onClick 先执行，再按命中 part -> root 派发；consume 只阻止继续到 root。", descriptionKey = "demo.customization.api.button.dispatch"),
            DocApiRow("disabled / loading", "Boolean", "false", "disabled 不派发操作事件且没有活动 hover/focus；loading 保留 hover/focus 但阻止操作事件。", descriptionKey = "demo.customization.api.button.disabledLoading"),
            DocApiRow("focus", "(Boolean) -> Unit", "null", "onFocusChange 当前只在 root 派发；label/icon 可读取镜像的 focused 样式状态。", descriptionKey = "demo.customization.api.button.focus"),
            DocApiRow("context action", "platform semantic", "KeepDefault", "Desktop/鼠标 Web 在次键释放时触发；Android/触屏使用独立长按。Compose Web 的 KeepDefault 无法恢复浏览器菜单。", descriptionKey = "demo.customization.api.button.platform"),
        ),
    )

    DocApiSection(
        title = "NativeButtonBehavior API",
        titleKey = "demo.customization.api.button.behaviorTitle",
        rows = listOf(
            DocApiRow("modifier", "Modifier", "Modifier", "headless 按钮的布局、绘制和语义宿主。", descriptionKey = "demo.customization.api.button.behaviorModifier"),
            DocApiRow("enabled / loading", "Boolean", "true / false", "共同决定是否允许操作事件。", descriptionKey = "demo.customization.api.button.behaviorEnabled"),
            DocApiRow("focusable / keyboard", "Boolean", "true", "控制焦点与 Enter/Space 键盘触发。", descriptionKey = "demo.customization.api.button.behaviorKeyboard"),
            DocApiRow("interactions", "NativeInteractions", "NativeInteractions()", "绑定 primitive root 的跨平台语义事件。", descriptionKey = "demo.customization.api.button.behaviorInteractions"),
            DocApiRow("content", "BoxScope.(NativePartState) -> Unit", "-", "完全由调用方绘制，读取当前 hover、pressed、focused 等状态。", descriptionKey = "demo.customization.api.button.behaviorContent"),
        ),
        eventRows = listOf(
            DocApiRow("onClick", "() -> Unit", "-", "主点击先调用 onClick，再派发 interactions.onClick；右键/长按不会调用它。", descriptionKey = "demo.customization.api.button.behaviorClick"),
        ),
    )

    DocApiSection(
        title = "NativeButtonGroup API",
        rows = listOf(
            DocApiRow("vertical", "Boolean", "false", "按钮组是否纵向排列"),
            DocApiRow("size", "NativeSize?", "null", "统一覆盖组内按钮尺寸"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
            DocApiRow("content", "@Composable () -> Unit", "-", "组内容"),
        ),
    )

}

package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun EmptyPageAdvanced() {
    DocPageHeader(
        title = "空状态 Empty",
        subtitle = "用来展示没有数据的状态。",
    )

    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                DocDemoCardSpec(
                    title = "基础",
                    description = "最基础的空状态展示，默认文案来自当前语言包。",
                    code = {
                        """
                        NativeEmpty()
                        """.trimIndent()
                    },
                ) {
                    NativeEmpty(verticalPadding = 18.dp)
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "提供 Tiny、Small、Medium、Large、Huge 五档尺寸。",
                    code = {
                        """
                        NativeEmpty(size = NativeEmptySize.Tiny)
                        NativeEmpty(size = NativeEmptySize.Small)
                        NativeEmpty(size = NativeEmptySize.Medium)
                        NativeEmpty(size = NativeEmptySize.Large)
                        NativeEmpty(size = NativeEmptySize.Huge)
                        """.trimIndent()
                    },
                ) {
                    DocDemoRow {
                        NativeEmpty(text = demoText("小小"), size = NativeEmptySize.Tiny, modifier = Modifier.width(76.dp))
                        NativeEmpty(text = demoText("小"), size = NativeEmptySize.Small, modifier = Modifier.width(76.dp))
                        NativeEmpty(text = demoText("中"), size = NativeEmptySize.Medium, modifier = Modifier.width(76.dp))
                        NativeEmpty(text = demoText("大"), size = NativeEmptySize.Large, modifier = Modifier.width(76.dp))
                        NativeEmpty(text = demoText("巨大"), size = NativeEmptySize.Huge, modifier = Modifier.width(76.dp))
                    }
                },
                DocDemoCardSpec(
                    title = "自定义图标和额外内容",
                    description = "使用 icon 自定义图标，使用 extra 添加额外操作区域。",
                    code = {
                        """
                        NativeEmpty(
                            text = "暂无筛选结果",
                            iconColor = palette.primary,
                            icon = { color, size -> NativeEmptyIcon(color = color, modifier = Modifier.size(size)) },
                            extra = {
                                NativeButton(text = "重置筛选", size = NativeSize.Small) {}
                            },
                        )
                        """.trimIndent()
                    },
                ) {
                    val palette = NativeThemeDefaults.palette
                    NativeEmpty(
                        text = demoText("暂无筛选结果"),
                        iconColor = palette.primary,
                        verticalPadding = 10.dp,
                        icon = { color, size -> NativeEmptyIcon(color = color, modifier = Modifier.size(size)) },
                        extra = {
                            NativeButton(text = demoText("重置筛选"), size = NativeSize.Small) {}
                        },
                    )
                },
                DocDemoCardSpec(
                    title = "无图标",
                    description = "关闭图标后只保留说明文案，适合小型空区域。",
                    code = {
                        """
                        NativeEmpty(
                            text = "没有可展示的标签",
                            showIcon = false,
                        )
                        """.trimIndent()
                    },
                ) {
                    NativeEmpty(
                        text = demoText("没有可展示的标签"),
                        showIcon = false,
                        verticalPadding = 12.dp,
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeEmpty API",
        rows = listOf(
            DocApiRow("text", "String", "locale.emptyDescription", "空状态说明文案。"),
            DocApiRow("iconColor", "Color", "theme.textDisabled", "图标颜色。"),
            DocApiRow("textColor", "Color", "iconColor", "说明文字颜色。"),
            DocApiRow("verticalPadding", "Dp", "0.dp", "上下内边距，便于放入小容器。"),
            DocApiRow("size", "NativeEmptySize", "Medium", "图标和文字尺寸预设。"),
            DocApiRow("showIcon", "Boolean", "true", "是否显示默认图标。"),
            DocApiRow("showDescription", "Boolean", "true", "是否显示说明文字。"),
            DocApiRow("icon", "(@Composable (Color, Dp) -> Unit)?", "null", "自定义图标内容。"),
            DocApiRow("extra", "(@Composable () -> Unit)?", "null", "额外操作内容。"),
            DocApiRow("modifier", "Modifier", "Modifier", "外层修饰符。"),
        ) + customizationApiRows("style", "NativeEmptyStyle", "NativeEmptyInteractions"),
    )
}

@Composable
fun EllipsisPageAdvanced() {
    DocPageHeader(
        title = "文本省略 Ellipsis",
        subtitle = "复杂度不会消失，只会转移。",
    )

    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                DocDemoCardSpec(
                    title = "基础",
                    description = "带弹出提示基本的单行省略。",
                    code = {
                        """
                        NativeEllipsis(
                            text = "住在我心里孤独的 孤独的海怪 痛苦之王 开始厌倦 深海的光 停滞的海浪",
                            modifier = Modifier.width(240.dp),
                        )
                        """.trimIndent()
                    },
                ) {
                    NativeEllipsis(
                        text = demoText("住在我心里孤独的 孤独的海怪 痛苦之王 开始厌倦 深海的光 停滞的海浪"),
                        modifier = Modifier.width(240.dp),
                        color = NativeThemeDefaults.palette.text,
                    )
                },
                DocDemoCardSpec(
                    title = "最大行数",
                    description = "使用 lineClamp 设置最大行数，内容超出后在末尾显示省略号。",
                    code = {
                        """
                        NativeEllipsis(
                            text = "电灯熄灭 物换星移 泥牛入海\n黑暗好像 一颗巨石 按在胸口\n独脚大盗 百万富翁 摸爬滚打\n黑暗好像 一颗巨石 按在胸口",
                            lineClamp = 2,
                            modifier = Modifier.width(360.dp),
                        )
                        """.trimIndent()
                    },
                ) {
                    NativeEllipsis(
                        text = demoText("电灯熄灭 物换星移 泥牛入海\n黑暗好像 一颗巨石 按在胸口\n独脚大盗 百万富翁 摸爬滚打\n黑暗好像 一颗巨石 按在胸口"),
                        lineClamp = 2,
                        modifier = Modifier.width(360.dp),
                        color = NativeThemeDefaults.palette.text,
                        lineHeight = 22.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "展开方式",
                    description = "使用 expandTrigger = Click 搭配 lineClamp 可以点击缩略文本展开完整文本。",
                    code = {
                        """
                        NativeEllipsis(
                            text = "电灯熄灭 物换星移 泥牛入海\n黑暗好像 一颗巨石 按在胸口\n独脚大盗 百万富翁 摸爬滚打\n黑暗好像 一颗巨石 按在胸口",
                            lineClamp = 2,
                            expandTrigger = NativeEllipsisExpandTrigger.Click,
                            tooltip = false,
                            modifier = Modifier.width(360.dp),
                        )
                        """.trimIndent()
                    },
                ) {
                    NativeEllipsis(
                        text = demoText("电灯熄灭 物换星移 泥牛入海\n黑暗好像 一颗巨石 按在胸口\n独脚大盗 百万富翁 摸爬滚打\n黑暗好像 一颗巨石 按在胸口"),
                        lineClamp = 2,
                        expandTrigger = NativeEllipsisExpandTrigger.Click,
                        tooltip = false,
                        modifier = Modifier.width(360.dp),
                        color = NativeThemeDefaults.palette.text,
                        lineHeight = 22.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "定制 Tooltip 内容",
                    description = "使用 tooltipContent 定制 tooltip 内容。",
                    code = {
                        """
                        NativeEllipsis(
                            text = "住在我心里孤独的 孤独的海怪 痛苦之王 开始厌倦 深海的光 停滞的海浪",
                            modifier = Modifier.width(240.dp),
                            tooltipContent = {
                                Text("《秦皇岛》\n住在我心里孤独的\n孤独的海怪 痛苦之王\n开始厌倦 深海的光 停滞的海浪")
                            },
                        )
                        """.trimIndent()
                    },
                ) {
                    NativeEllipsis(
                        text = demoText("住在我心里孤独的 孤独的海怪 痛苦之王 开始厌倦 深海的光 停滞的海浪"),
                        modifier = Modifier.width(240.dp),
                        color = NativeThemeDefaults.palette.text,
                        tooltipContent = {
                            Text(
                                text = demoText("《秦皇岛》\n住在我心里孤独的\n孤独的海怪 痛苦之王\n开始厌倦 深海的光 停滞的海浪"),
                                color = Color.White,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                textAlign = TextAlign.Center,
                            )
                        },
                    )
                },
                DocDemoCardSpec(
                    title = "延迟启用完整省略逻辑",
                    description = "Desktop 和支持 hover 的 Web 首屏只渲染轻量文本，首次悬浮后再启用溢出测量、Tooltip 与点击展开；Android 和触屏 Web 立即保留完整交互。",
                    code = {
                        """
                        NativePerformantEllipsis(
                            text = "住在我心里孤独的 孤独的海怪 痛苦之王 开始厌倦 深海的光 停滞的海浪",
                            modifier = Modifier.width(240.dp),
                        )
                        """.trimIndent()
                    },
                    titleKey = "demo.pages.ellipsis.demos.performant.title",
                    descriptionKey = "demo.pages.ellipsis.demos.performant.description",
                ) {
                    NativePerformantEllipsis(
                        text = demoText("住在我心里孤独的 孤独的海怪 痛苦之王 开始厌倦 深海的光 停滞的海浪"),
                        modifier = Modifier.width(240.dp),
                        color = NativeThemeDefaults.palette.text,
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeEllipsis API",
        rows = listOf(
            DocApiRow("text", "String", "-", "要展示的文本内容。"),
            DocApiRow("lineClamp", "Int?", "null", "最大行数；null 时为单行省略。"),
            DocApiRow("expandTrigger", "NativeEllipsisExpandTrigger?", "null", "展开触发方式；当前支持 Click。"),
            DocApiRow("tooltip", "Boolean", "true", "溢出时是否显示完整文本 Tooltip。"),
            DocApiRow("tooltipPlacement", "NativeTooltipPlacement", "Top", "Tooltip 弹出位置。"),
            DocApiRow("tooltipContent", "(@Composable () -> Unit)?", "null", "自定义 tooltip 内容。"),
            DocApiRow("color", "Color", "LocalContentColor.current", "文字颜色。"),
            DocApiRow("fontSize", "TextUnit", "14.sp", "文字大小。"),
            DocApiRow("fontWeight", "FontWeight?", "null", "文字字重。"),
            DocApiRow("lineHeight", "TextUnit", "Unspecified", "行高。"),
            DocApiRow("style", "TextStyle", "LocalTextStyle.current", "完整 TextStyle；默认继承外层字体与排印样式。"),
            DocApiRow("modifier", "Modifier", "Modifier", "外层修饰符，通常用于指定宽度。"),
            DocApiRow(
                "NativePerformantEllipsis",
                "Composable",
                "-",
                "参数与 NativeEllipsis 一致；指针平台首次 hover 前使用轻量 Text，触屏平台立即使用完整 renderer。",
                descriptionKey = "demo.pages.ellipsis.api.performant",
            ),
        ) + customizationApiRows("partStyle", "NativeEllipsisStyle", "NativeEllipsisInteractions"),
    )
}

@Composable
fun TooltipPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    var controlledShow by remember { mutableStateOf(false) }
    var manualShow by remember { mutableStateOf(false) }

    DocPageHeader(
        title = "文字提示 Tooltip",
        subtitle = "用于在触发元素附近展示简短提示内容。",
    )

    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "",
                    code = {
                        """
                        NativeTooltip(
                            tooltip = "如果它长得像鸭子，走起来像鸭子，叫起来也像鸭子，那它一定是个鸭子。",
                            trigger = NativeTooltipTrigger.Hover,
                        ) {
                            NativeButton(text = "鸭子") {}
                        }
                        """.trimIndent()
                    },
                ) {
                    NativeTooltip(
                        tooltip = demoText("如果它长得像鸭子，走起来像鸭子，叫起来也像鸭子，那它一定是个鸭子。"),
                        trigger = NativeTooltipTrigger.Hover,
                    ) {
                        NativeButton(text = demoText("鸭子")) {}
                    }
                },
                DocDemoCardSpec(
                    title = "触发方式",
                    description = "支持 Hover、Click、Focus 和 Manual；示例展示常用的悬浮、点击与手动控制。",
                    code = {
                        """
                        NativeTooltip(tooltip = "I wish they all could be California girls") {
                            NativeButton(text = "悬浮") {}
                        }
                        NativeTooltip(
                            tooltip = "I wish they all could be California girls",
                            trigger = NativeTooltipTrigger.Click,
                        ) {
                            NativeButton(text = "点击") {}
                        }
                        NativeTooltip(
                            tooltip = "I wish they all could be California girls",
                            trigger = NativeTooltipTrigger.Manual,
                            show = showPopover,
                        ) {
                            NativeButton(text = "手动") { showPopover = !showPopover }
                        }
                        """.trimIndent()
                    },
                ) {
                    DocDemoRow {
                        NativeTooltip(
                            tooltip = demoText("I wish they all could be California girls"),
                            placement = NativeTooltipPlacement.Bottom,
                        ) {
                            NativeButton(text = demoText("悬浮")) {}
                        }
                        NativeTooltip(
                            tooltip = demoText("I wish they all could be California girls"),
                            trigger = NativeTooltipTrigger.Click,
                            placement = NativeTooltipPlacement.Bottom,
                        ) {
                            NativeButton(text = demoText("点击")) {}
                        }
                        NativeTooltip(
                            tooltip = demoText("I wish they all could be California girls"),
                            trigger = NativeTooltipTrigger.Manual,
                            show = manualShow,
                            placement = NativeTooltipPlacement.Bottom,
                        ) {
                            NativeButton(
                                text = demoText("手动"),
                                onClick = { manualShow = !manualShow },
                            )
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "事件",
                    description = "onShowChange 会在内部触发器改变显示状态时触发；Manual 由外部状态控制。",
                    code = {
                        """
                        NativeTooltip(
                            tooltip = "I wish they all could be California girls",
                            trigger = NativeTooltipTrigger.Hover,
                            onShowChange = { show -> message.success("${'$'}show") },
                        ) {
                            NativeButton(text = "悬浮") {}
                        }
                        """.trimIndent()
                    },
                ) {
                    DocDemoRow {
                        NativeTooltip(
                            tooltip = demoText("I wish they all could be California girls"),
                            trigger = NativeTooltipTrigger.Hover,
                            placement = NativeTooltipPlacement.Bottom,
                            onShowChange = { onPushMessage?.invoke(NativeMessageItem(0L, "$it", type = NativeMessageType.Success)) },
                        ) {
                            NativeButton(text = demoText("悬浮")) {}
                        }
                        NativeTooltip(
                            tooltip = demoText("I wish they all could be California girls"),
                            trigger = NativeTooltipTrigger.Click,
                            placement = NativeTooltipPlacement.Bottom,
                            onShowChange = { onPushMessage?.invoke(NativeMessageItem(0L, "$it", type = NativeMessageType.Success)) },
                        ) {
                            NativeButton(text = demoText("点击")) {}
                        }
                        NativeTooltip(
                            tooltip = demoText("I wish they all could be California girls"),
                            trigger = NativeTooltipTrigger.Manual,
                            show = controlledShow,
                            placement = NativeTooltipPlacement.Bottom,
                        ) {
                            NativeButton(
                                text = demoText("手动（不会有事件发出来）"),
                                onClick = { controlledShow = !controlledShow },
                            )
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "位置",
                    description = "",
                    code = {
                        """
                        NativeTooltip(
                            tooltip = "哇哦，Awesome！",
                            placement = NativeTooltipPlacement.TopStart,
                            trigger = NativeTooltipTrigger.Hover,
                        ) {
                            NativeButton(text = "上边一开始") {}
                        }
                        """.trimIndent()
                    },
                ) {
                    NativeTooltip(
                        tooltip = demoText("哇哦，Awesome！"),
                        placement = NativeTooltipPlacement.TopStart,
                        trigger = NativeTooltipTrigger.Hover,
                    ) {
                        NativeButton(text = demoText("上边一开始")) {}
                    }
                },
                DocDemoCardSpec(
                    title = "主体样式",
                    description = "有时候设定主体样式还是挺有用的。",
                    code = {
                        """
                        NativeTooltip(
                            tooltip = "我希望她们都是加州女孩，我希望她们都是加州女孩，我希望她们都是加州女孩",
                            trigger = NativeTooltipTrigger.Click,
                            maxWidth = 400.dp,
                        ) {
                            NativeButton(text = "加州女孩") {}
                        }
                        NativeTooltip(
                            tooltip = "我希望...",
                            trigger = NativeTooltipTrigger.Click,
                            maxWidth = 400.dp,
                        ) {
                            NativeButton(text = "加州女孩") {}
                        }
                        """.trimIndent()
                    },
                ) {
                    DocDemoRow {
                        NativeTooltip(
                            tooltip = demoText("我希望她们都是加州女孩，我希望她们都是加州女孩，我希望她们都是加州女孩"),
                            trigger = NativeTooltipTrigger.Click,
                            maxWidth = 400.dp,
                        ) {
                            NativeButton(text = demoText("加州女孩")) {}
                        }
                        NativeTooltip(
                            tooltip = demoText("我希望..."),
                            trigger = NativeTooltipTrigger.Click,
                            maxWidth = 400.dp,
                        ) {
                            NativeButton(text = demoText("加州女孩")) {}
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "不要箭头",
                    description = "",
                    code = {
                        """
                        NativeTooltip(
                            tooltip = "和 Popover 一样",
                            arrow = false,
                        ) {
                            NativeButton(text = "默认有箭头") {}
                        }
                        """.trimIndent()
                    },
                ) {
                    NativeTooltip(
                        tooltip = demoText("和 Popover 一样"),
                        arrow = false,
                    ) {
                        NativeButton(text = demoText("默认有箭头")) {}
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeTooltip API",
        rows = listOf(
            DocApiRow("tooltip", "String / @Composable", "-", "提示内容；字符串重载会使用默认文本样式。"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用提示。"),
            DocApiRow(
                "show",
                "Boolean?",
                "null",
                "受控显示状态；null 时组件内部维护临时显示状态。",
                descriptionKey = "demo.tooltip.api.show",
            ),
            DocApiRow(
                "defaultShow",
                "Boolean",
                "false",
                "非受控模式下的初始显示状态；后续参数变化不会重放。",
                descriptionKey = "demo.tooltip.api.defaultShow",
            ),
            DocApiRow(
                "trigger",
                "NativeTooltipTrigger",
                "Hover",
                "触发方式；支持 Hover、Click、Focus、Manual。平台不支持鼠标悬浮时，Hover 自动按 Click 处理。",
                descriptionKey = "demo.tooltip.api.trigger",
            ),
            DocApiRow("placement", "NativeTooltipPlacement", "Top", "提示位置，覆盖 Top/Right/Bottom/Left 及 Start/End 变体。"),
            DocApiRow("arrow", "Boolean", "true", "是否显示箭头。"),
            DocApiRow("maxWidth", "Dp", "480.dp", "提示面板最大宽度。"),
            DocApiRow("delayMillis", "Int", "100", "悬浮触发显示前的延迟，单位毫秒。"),
            DocApiRow("durationMillis", "Int", "100", "悬浮离开后关闭前的延迟，单位毫秒。"),
            DocApiRow("keepAliveOnHover", "Boolean", "true", "Hover 触发时，鼠标移入提示面板后是否保持显示。"),
            DocApiRow(
                "flip / animated",
                "Boolean / Boolean",
                "true / true",
                "空间不足时是否翻转；animated=false 时不播放进出动画。",
                descriptionKey = "demo.tooltip.api.motion",
            ),
            DocApiRow(
                "x / y",
                "Int? / Int?",
                "null",
                "同时设置时使用窗口物理像素手动定位，通常配合 Manual trigger。",
                descriptionKey = "demo.tooltip.api.manualPosition",
            ),
            DocApiRow(
                "style",
                "NativeTooltipStyle",
                "NativeTooltipStyle()",
                "按 trigger/panel/arrow/content 覆盖单实例样式；Popup 面板使用独立 inspection root。",
                descriptionKey = "demo.customization.api.tooltip.style",
            ),
            DocApiRow(
                "interactions",
                "NativeTooltipInteractions",
                "NativeTooltipInteractions()",
                "内置开关先执行，再派发命中 part 与 trigger/panel 区域 root；consume 不撤销显示状态。",
                descriptionKey = "demo.customization.api.tooltip.interactions",
            ),
            DocApiRow(
                "controller",
                "NativePopoverController?",
                "null",
                "一个 controller 只绑定一个当前 Tooltip；setShow 只更新非受控内部状态，syncPosition 请求定位刷新。",
                descriptionKey = "demo.tooltip.api.controller",
            ),
            DocApiRow("onShowChange", "((Boolean) -> Unit)?", "null", "显示状态变化回调。"),
            DocApiRow(
                "onClickOutside",
                "(() -> Unit)?",
                "null",
                "点击外部回调；只有 Click trigger 会关闭，Hover / Focus / Manual 仅回调。",
                descriptionKey = "demo.tooltip.api.onClickOutside",
            ),
            DocApiRow("content", "@Composable () -> Unit", "-", "触发器内容。"),
            DocApiRow("modifier", "Modifier", "Modifier", "外层修饰符。"),
        ),
        eventRows = listOf(
            DocApiRow("onShowChange", "Boolean", "-", "当内部触发器改变显示状态时触发；Manual 由外部 show 控制。"),
        ),
    )
}

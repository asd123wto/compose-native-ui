package xyz.labmem.nativeui.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.demo.generated.resources.Res
import try_compose_desktop.demo.generated.resources.dropdown_render_avatar
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeCard
import xyz.labmem.nativeui.components.NativeCardSegment
import xyz.labmem.nativeui.components.NativeCardSegmented
import xyz.labmem.nativeui.components.NativeSkeleton
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.core.NativeCardSize
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun CardPageAdvanced() {
    DocPageHeader(
        title = "卡片 Card",
        subtitle = "放点东西进去。",
    )

    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "基础卡片",
                    code = """
                        NativeCard(title = "卡片") {
                            Text("卡片内容")
                        }
                    """.trimIndent(),
                ) {
                    NativeCard(modifier = Modifier.width(300.dp), title = demoText("卡片")) {
                        Text(demoText("卡片内容"))
                    }
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "卡片有 small、medium、large、huge 尺寸。",
                    code = """
                        NativeCard(title = "小卡片", size = NativeCardSize.Small) { Text("卡片内容") }
                        NativeCard(title = "中卡片", size = NativeCardSize.Medium) { Text("卡片内容") }
                        NativeCard(title = "大卡片", size = NativeCardSize.Large) { Text("卡片内容") }
                        NativeCard(title = "超大卡片", size = NativeCardSize.Huge) { Text("卡片内容") }
                    """.trimIndent(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeCard(title = demoText("小卡片"), size = NativeCardSize.Small) { Text(demoText("卡片内容")) }
                        NativeCard(title = demoText("中卡片"), size = NativeCardSize.Medium) { Text(demoText("卡片内容")) }
                        NativeCard(title = demoText("大卡片"), size = NativeCardSize.Large) { Text(demoText("卡片内容")) }
                        NativeCard(title = demoText("超大卡片"), size = NativeCardSize.Huge) { Text(demoText("卡片内容")) }
                    }
                },
                DocDemoCardSpec(
                    title = "封面",
                    description = "卡片可以有封面。",
                    code = """
                        NativeCard(
                            title = "带封面的卡片",
                            cover = { Image(...) },
                        ) {
                            Text("卡片内容")
                        }
                    """.trimIndent(),
                ) {
                    NativeCard(
                        modifier = Modifier.width(300.dp),
                        title = demoText("带封面的卡片"),
                        cover = {
                            Image(
                                painter = painterResource(Res.drawable.dropdown_render_avatar),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(160.dp),
                            )
                        },
                    ) {
                        Text(demoText("卡片内容"))
                    }
                },
                DocDemoCardSpec(
                    title = "可悬浮",
                    description = "",
                    code = """
                        NativeCard(title = "卡片", hoverable = true) {
                            Text("卡片内容")
                        }
                    """.trimIndent(),
                ) {
                    NativeCard(modifier = Modifier.width(300.dp), title = demoText("卡片"), hoverable = true) {
                        Text(demoText("卡片内容"))
                    }
                },
                DocDemoCardSpec(
                    title = "插槽",
                    description = "卡片有很多插槽，希望能帮你少写点代码。",
                    code = """
                        NativeCard(
                            title = "卡片插槽示例",
                            headerExtra = { Text("#header-extra") },
                            footer = { Text("#footer") },
                            action = { Text("#action") },
                        ) {
                            Text("卡片内容")
                        }
                    """.trimIndent(),
                ) {
                    NativeCard(
                        title = demoText("卡片插槽示例"),
                        headerExtra = { Text(demoStaticText("#header-extra")) },
                        footer = { Text(demoStaticText("#footer")) },
                        action = { Text(demoStaticText("#action")) },
                    ) {
                        Text(demoText("卡片内容"))
                    }
                },
                DocDemoCardSpec(
                    title = "边框",
                    description = "卡片可以没有边框。",
                    code = """
                        NativeCard(title = "无边框的卡片", bordered = false) {
                            Text("卡片内容")
                        }
                    """.trimIndent(),
                ) {
                    NativeCard(title = demoText("无边框的卡片"), bordered = false) {
                        Text(demoText("卡片内容"))
                    }
                },
                DocDemoCardSpec(
                    title = "分段",
                    description = "content 和 footer 可以被分段或 soft 分段，action 可以被分段。分段分割线会在区域的上方出现。",
                    code = """
                        NativeCard(
                            title = "卡片分段示例",
                            segmented = NativeCardSegmented(
                                content = NativeCardSegment.Line,
                                footer = NativeCardSegment.Soft,
                            ),
                            headerExtra = { Text("#header-extra") },
                            footer = { Text("#footer") },
                            action = { Text("#action") },
                        ) {
                            Text("卡片内容")
                        }
                    """.trimIndent(),
                ) {
                    NativeCard(
                        title = demoText("卡片分段示例"),
                        segmented = NativeCardSegmented(
                            content = NativeCardSegment.Line,
                            footer = NativeCardSegment.Soft,
                            action = true,
                        ),
                        headerExtra = { Text(demoStaticText("#header-extra")) },
                        footer = { Text(demoStaticText("#footer")) },
                        action = { Text(demoStaticText("#action")) },
                    ) {
                        Text(demoText("卡片内容"))
                    }
                },
                DocDemoCardSpec(
                    title = "可关闭",
                    description = "用于 Modal 的时候，你可能需要这个属性。",
                    code = """
                        var show by remember { mutableStateOf(true) }
                        if (show) {
                            NativeCard(title = "卡片", closable = true, onClose = { show = false }) {
                                Text("卡片内容")
                            }
                        }
                    """.trimIndent(),
                ) {
                    var show by remember { mutableStateOf(true) }
                    if (show) {
                        NativeCard(
                            modifier = Modifier.width(300.dp),
                            title = demoText("卡片"),
                            closable = true,
                            onClose = { show = false },
                        ) {
                            Text(demoText("卡片内容"))
                        }
                    } else {
                        NativeButton(
                            text = demoText("恢复"),
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { show = true },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "内容滚动",
                    description = "开启 content-scrollable 后，卡片会把滚动限制在内容区，头部和底部不会跟着滚动。",
                    code = """
                        NativeCard(
                            title = "任务列表",
                            contentScrollable = true,
                            contentHeight = 180.dp,
                            segmented = NativeCardSegmented.All,
                            footer = { Text("固定在底部的操作区") },
                        ) {
                            repeat(20) { Text("第 ${'$'}{it + 1} 条任务：只滚动内容区域。") }
                        }
                    """.trimIndent(),
                ) {
                    NativeCard(
                        title = demoText("任务列表"),
                        contentScrollable = true,
                        contentHeight = 180.dp,
                        segmented = NativeCardSegmented.All,
                        footer = { Text(demoText("固定在底部的操作区")) },
                    ) {
                        repeat(20) {
                            Text(demoText("第 {index} 条任务：只滚动内容区域。", mapOf("index" to it + 1)))
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "加载中",
                    description = "使用 n-skeleton 模拟加载效果。",
                    code = """
                        var loading by remember { mutableStateOf(true) }
                        NativeSwitch(value = loading, onValueChange = { loading = it as Boolean })
                        NativeCard(
                            header = {
                                if (loading) NativeSkeleton(text = true, width = 160.dp)
                                else Text("I'm OK")
                            },
                        ) {
                            if (loading) NativeSkeleton(text = true, repeat = 6)
                            else Text("不要忘了留姓名...")
                        }
                    """.trimIndent(),
                ) {
                    var loading by remember { mutableStateOf(true) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSwitch(value = loading, onValueChange = { loading = it as Boolean })
                        NativeCard(
                            header = {
                                if (loading) {
                                    NativeSkeleton(text = true, width = 160.dp)
                                } else {
                                    Text(demoStaticText("I'm OK"))
                                }
                            },
                        ) {
                            if (loading) {
                                NativeSkeleton(text = true, repeat = 6)
                            } else {
                                Text(
                                    demoText(
                                        "不要忘了留姓名\n电话和其他事情\n不要说的太快免得我没写下你大名\n或许你不再打来\n我却等到头发白\n希望有一天你会打来",
                                    ),
                                )
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "嵌入效果",
                    description = "在亮色模式下，有的时候你希望背景色暗一点，来和纯色背景分割。",
                    code = """
                        NativeCard(title = "如何成功", embedded = true, bordered = false) {
                            Text("如果你年轻的时候不 996...")
                        }
                    """.trimIndent(),
                ) {
                    NativeCard(
                        modifier = Modifier.width(300.dp),
                        title = demoText("如何成功"),
                        embedded = true,
                        bordered = false,
                    ) {
                        Text(demoText("如果你年轻的时候不 996，你什么时候可以 996？你一辈子没有 996，你觉得你就很骄傲了？"))
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "Card API",
        rows = listOf(
            DocApiRow("title", "String?", "null", "卡片的标题"),
            DocApiRow("size", "NativeCardSize?", "Medium", "卡片的尺寸"),
            DocApiRow("bordered", "Boolean?", "true", "是否显示卡片边框"),
            DocApiRow("embedded", "Boolean", "false", "使用更深的背景色展现嵌入效果，只对亮色主题生效"),
            DocApiRow("segmented", "NativeCardSegmented", "None", "卡片的分段区域设置"),
            DocApiRow("hoverable", "Boolean", "false", "卡片是否可悬浮"),
            DocApiRow("closable", "Boolean", "false", "是否允许关闭"),
            DocApiRow("contentScrollable", "Boolean", "false", "是否仅让卡片内容区域可滚动"),
            DocApiRow("contentHeight", "Dp?", "null", "内容滚动区域高度"),
            DocApiRow("cover/header/headerExtra/footer/action", "slot", "null", "卡片各区域内容"),
        ),
        eventRows = listOf(
            DocApiRow("onClose", "() -> Unit", "null", "点击卡片关闭图标时的回调"),
        ),
    )
}

@Composable
fun SkeletonPageAdvanced() {
    DocPageHeader(
        title = "骨架屏 Skeleton",
        subtitle = "可以闪的占位符。",
    )

    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "使用 text 设定文本骨架。",
                    code = """
                        NativeSkeleton(text = true, repeat = 2)
                        NativeSkeleton(text = true, width = 180.dp)
                    """.trimIndent(),
                ) {
                    NativeSkeleton(text = true, repeat = 2)
                    NativeSkeleton(text = true, width = 180.dp)
                },
                DocDemoCardSpec(
                    title = "盒子",
                    description = "把它当成个块用。",
                    code = """
                        NativeSkeleton(height = 40.dp, width = 120.dp)
                        NativeSkeleton(height = 40.dp, width = 220.dp, sharp = false)
                        NativeSkeleton(height = 40.dp, round = true)
                        NativeSkeleton(height = 40.dp, circle = true)
                    """.trimIndent(),
                ) {
                    NativeSkeleton(height = 40.dp, width = 120.dp)
                    NativeSkeleton(height = 40.dp, width = 220.dp, sharp = false)
                    NativeSkeleton(height = 40.dp, round = true)
                    NativeSkeleton(height = 40.dp, circle = true)
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "使用 size 装成其他组件。",
                    code = """
                        var loading by remember { mutableStateOf(true) }
                        NativeSkeleton(width = 146.dp, sharp = false, size = NativeSize.Medium)
                        NativeSkeleton(width = 132.dp, round = true, size = NativeSize.Medium)
                        NativeSkeleton(circle = true, size = NativeSize.Medium)
                    """.trimIndent(),
                ) {
                    var loading by remember { mutableStateOf(true) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeSwitch(value = loading, onValueChange = { loading = it as Boolean })
                            Text(demoText("加载"))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (loading) NativeSkeleton(width = 146.dp, sharp = false, size = NativeSize.Medium) else NativeButton(text = demoStaticText("Won't you fly high")) {}
                            if (loading) NativeSkeleton(width = 132.dp, round = true, size = NativeSize.Medium) else NativeButton(text = demoStaticText("free bird, yeah")) {}
                            if (loading) NativeSkeleton(circle = true, size = NativeSize.Medium) else NativeButton(text = demoStaticText("?")) {}
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "组合",
                    description = "骨架屏常配合卡片构成占位内容。",
                    code = """
                        NativeCard(title = "加载中的卡片") {
                            Row {
                                NativeSkeleton(circle = true, size = NativeSize.Large)
                                Column { NativeSkeleton(text = true); NativeSkeleton(text = true, width = 120.dp) }
                            }
                        }
                    """.trimIndent(),
                ) {
                    NativeCard(title = demoText("加载中的卡片")) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            NativeSkeleton(circle = true, size = NativeSize.Large)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                NativeSkeleton(text = true)
                                NativeSkeleton(text = true, width = 160.dp)
                            }
                        }
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "Skeleton API",
        rows = listOf(
            DocApiRow("text", "Boolean", "false", "文本骨架"),
            DocApiRow("round", "Boolean", "false", "圆角骨架"),
            DocApiRow("circle", "Boolean", "false", "圆形骨架"),
            DocApiRow("height", "Dp?", "null", "骨架高度"),
            DocApiRow("width", "Dp?", "null", "骨架宽度"),
            DocApiRow("size", "NativeSize?", "null", "骨架大小"),
            DocApiRow("repeat", "Int", "1", "重复次数"),
            DocApiRow("animated", "Boolean?", "true", "是否启用动画"),
            DocApiRow("sharp", "Boolean?", "true", "是否显示为直角骨架"),
        ),
    )
}

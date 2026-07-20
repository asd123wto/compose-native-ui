package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeCardSize
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.demo.generated.resources.Res
import xyz.labmem.compose.nativeui.demo.generated.resources.dropdown_render_avatar
import xyz.labmem.compose.nativeui.theme.*

private fun skeletonDemoTitleKey(id: String): String = "demo.skeleton.demos.$id.title"

private fun skeletonDemoDescriptionKey(id: String): String = "demo.skeleton.demos.$id.description"

private fun skeletonApiSectionKey(id: String): String = "demo.skeleton.apiSections.$id"

private fun skeletonSampleKey(id: String): String = "demo.skeleton.samples.$id"

private fun skeletonApiRow(
    section: String,
    key: String,
    name: String,
    type: String,
    defaultValue: String,
    description: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = description,
    descriptionKey = "demo.skeleton.api.$section.$key",
)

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
                    NativeCard(modifier = Modifier.widthIn(max = 300.dp).fillMaxWidth(), title = demoText("卡片")) {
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
                        modifier = Modifier.widthIn(max = 300.dp).fillMaxWidth(),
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
                    NativeCard(modifier = Modifier.widthIn(max = 300.dp).fillMaxWidth(), title = demoText("卡片"), hoverable = true) {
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
                            modifier = Modifier.widthIn(max = 300.dp).fillMaxWidth(),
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
                        modifier = Modifier.widthIn(max = 300.dp).fillMaxWidth(),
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
            DocApiRow(
                name = "targeted",
                type = "Boolean",
                defaultValue = "false",
                description = "是否使用 Naive :target 状态的主色边框；可由路由、hash 或 Anchor 点击目标驱动。",
                descriptionKey = "demo.card.api.targeted",
            ),
            DocApiRow("embedded", "Boolean", "false", "使用更深的背景色展现嵌入效果，只对亮色主题生效"),
            DocApiRow("segmented", "NativeCardSegmented", "None", "卡片的分段区域设置"),
            DocApiRow("hoverable", "Boolean", "false", "卡片是否可悬浮"),
            DocApiRow("closable", "Boolean", "false", "是否允许关闭"),
            DocApiRow("contentScrollable", "Boolean", "false", "是否仅让卡片内容区域可滚动"),
            DocApiRow("contentHeight", "Dp?", "null", "内容滚动区域高度"),
            DocApiRow("cover/header/headerExtra/footer/action", "slot", "null", "卡片各区域内容"),
            DocApiRow("headerScoped", "NativeCardHeaderScope slot", "null", "带 state 与 modifier 的 header slot；用于保留 header part 样式。", descriptionKey = "demo.customization.api.card.headerScoped"),
            DocApiRow("style", "NativeCardStyle", "NativeCardStyle()", "为 root、header、content、footer、action 提供状态样式。", descriptionKey = "demo.customization.api.card.style"),
            DocApiRow("interactions", "NativeCardInteractions", "NativeCardInteractions()", "为公开 part 绑定操作与 hover 事件；focus callback 当前仅 root。", descriptionKey = "demo.customization.api.card.interactions"),
        ),
        eventRows = listOf(
            DocApiRow("onClose", "() -> Unit", "null", "点击卡片关闭图标时的回调"),
            DocApiRow("part interactions", "NativePointerEvent", "-", "先派发命中 part，再到 root；consume 只阻止这次 NativeUI 内部传播。", descriptionKey = "demo.customization.api.card.events"),
            DocApiRow("focus", "(Boolean) -> Unit", "null", "onFocusChange 当前只在 root 派发；子 part 不派发 focus，也没有独立 focused=true 状态。", descriptionKey = "demo.customization.api.card.focus"),
            DocApiRow("disabled / loading", "-", "-", "Card 没有 disabled/loading 状态；内部控件自行管理这些边界。", descriptionKey = "demo.customization.api.card.stateBoundary"),
            DocApiRow("context action", "platform semantic", "KeepDefault", "Desktop/鼠标 Web 在次键释放时触发；Android/触屏使用独立长按。Compose Web 的 KeepDefault 无法恢复浏览器菜单。", descriptionKey = "demo.customization.api.card.platform"),
        ),
    )
}

@Composable
fun SkeletonPageAdvanced() {
    DocPageHeader(
        title = "骨架屏 Skeleton",
        subtitle = "可以闪的占位符。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                skeletonCard("basic", "基础用法", "使用 text 设定文本骨架。", skeletonBasicCode()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        NativeSkeleton(text = true, repeat = 2)
                        NativeSkeleton(text = true, modifier = Modifier.fillMaxWidth(0.6f))
                    }
                },
                skeletonCard("box", "盒子", "把它当成个块用。", skeletonBoxCode()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeSkeleton(height = 40.dp, modifier = Modifier.fillMaxWidth(0.33f))
                        NativeSkeleton(height = 40.dp, sharp = false, modifier = Modifier.fillMaxWidth(0.66f))
                        NativeSkeleton(height = 40.dp, round = true)
                        NativeSkeleton(height = 40.dp, circle = true)
                    }
                },
                skeletonCard("size", "尺寸", "使用 size 装成其他组件。", skeletonSizeCode()) {
                    SkeletonSizeDemo()
                },
                skeletonCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.skeleton 覆盖颜色、圆角和尺寸。", skeletonThemeCode()) {
                    SkeletonThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "NativeSkeleton Props",
        titleKey = skeletonApiSectionKey("props"),
        rows = listOf(
            skeletonApiRow("props", "text", "text", "Boolean", "false", "文本骨架；视觉上按 Naive 的 inline-block / vertical-align 近似处理。"),
            skeletonApiRow("props", "round", "round", "Boolean", "false", "圆角骨架。"),
            skeletonApiRow("props", "circle", "circle", "Boolean", "false", "圆形骨架；设置 width、height 或 size 时会变成对应正方形。"),
            skeletonApiRow("props", "height", "height", "Dp?", "null", "骨架高度；Compose 使用 Dp 而不是 CSS string / number。"),
            skeletonApiRow("props", "width", "width", "Dp?", "null", "骨架宽度；也可以用 modifier 覆盖百分比宽度。"),
            skeletonApiRow("props", "size", "size", "NativeSize?", "null", "骨架大小：Small / Medium / Large；Tiny 按 Small 处理。"),
            skeletonApiRow("props", "repeat", "repeat", "Int", "1", "重复次数；小于 1 时按 1 处理。"),
            skeletonApiRow("props", "animated", "animated", "Boolean?", "true", "是否启用颜色闪烁动画；null 时可继承 NativeSkeletonDefaults。"),
            skeletonApiRow("props", "sharp", "sharp", "Boolean?", "true", "是否显示为直角骨架；false 时使用主题圆角。"),
            skeletonApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符；单个骨架时可以覆盖默认宽高。"),
        ) + customizationApiRows("style", "NativeSkeletonStyle", "NativeSkeletonInteractions"),
    )

    DocApiSection(
        title = "Theme / Differences",
        titleKey = skeletonApiSectionKey("usage"),
        rows = listOf(
            skeletonApiRow("usage", "tokens", "NativeComponentThemeOverrides.skeleton", "((NativeSkeletonTokens) -> NativeSkeletonTokens)?", "null", "可覆盖起止颜色、圆角和 small / medium / large 高度。"),
            skeletonApiRow("usage", "defaults", "NativeSkeletonDefaults", "size / animated / sharp", "null", "可通过 NativeConfig.componentDefaults.skeleton 设置默认 size、animated 和 sharp。"),
            skeletonApiRow("usage", "cssValues", "width / height", "Dp / Modifier", "-", "Naive 支持 CSS 字符串和数字；Compose 侧用 Dp 或 modifier 表达固定/比例尺寸。"),
            skeletonApiRow("usage", "slots", "Slots", "-", "-", "Skeleton 没有 slots；需要复杂加载布局时直接组合多个 NativeSkeleton。"),
            skeletonApiRow("usage", "events", "Events", "-", "-", "Skeleton 没有事件回调。"),
            skeletonApiRow("usage", "methods", "Methods", "-", "-", "Skeleton 没有命令式方法或 controller。"),
        ),
    )
}

@Composable
private fun SkeletonSizeDemo() {
    var loading by remember { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NativeSwitch(value = loading, onValueChange = { loading = it == true })
            Text(
                text = NativeThemeDefaults.locale.demoMessage(skeletonSampleKey("loading"), fallback = "加载"),
                color = NativeThemeDefaults.palette.text,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (loading) {
                NativeSkeleton(width = 146.dp, sharp = false, size = NativeSize.Medium)
            } else {
                NativeButton(text = demoStaticText("Won't you fly high")) {}
            }
            if (loading) {
                NativeSkeleton(width = 132.dp, round = true, size = NativeSize.Medium)
            } else {
                NativeButton(text = demoStaticText("free bird, yeah"), round = true) {}
            }
            if (loading) {
                NativeSkeleton(circle = true, size = NativeSize.Medium)
            } else {
                NativeButton(text = demoStaticText("?"), circle = true) {}
            }
        }
    }
}

@Composable
private fun SkeletonThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    skeleton = { tokens ->
                        tokens.copy(
                            color = Color(0xFFD7EEF8),
                            colorEnd = Color(0xFFB5DAE8),
                            borderRadius = 8.dp,
                            heightMedium = 38.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NativeSkeleton(text = true, repeat = 2)
            NativeSkeleton(sharp = false, modifier = Modifier.fillMaxWidth(0.72f))
            NativeSkeleton(width = 120.dp, round = true, size = NativeSize.Medium, animated = false)
        }
    }
}

private fun skeletonCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = skeletonDemoTitleKey(id),
    descriptionKey = skeletonDemoDescriptionKey(id),
    content = content,
)

private fun skeletonBasicCode(): String = """
Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    NativeSkeleton(text = true, repeat = 2)
    NativeSkeleton(text = true, modifier = Modifier.fillMaxWidth(0.6f))
}
""".trimIndent()

private fun skeletonBoxCode(): String = """
Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    NativeSkeleton(height = 40.dp, modifier = Modifier.fillMaxWidth(0.33f))
    NativeSkeleton(height = 40.dp, sharp = false, modifier = Modifier.fillMaxWidth(0.66f))
    NativeSkeleton(height = 40.dp, round = true)
    NativeSkeleton(height = 40.dp, circle = true)
}
""".trimIndent()

private fun skeletonSizeCode(): String = """
var loading by remember { mutableStateOf(true) }

Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        NativeSwitch(value = loading, onValueChange = { loading = it == true })
        Text("Loading")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (loading) NativeSkeleton(width = 146.dp, sharp = false, size = NativeSize.Medium)
        else NativeButton(text = "Won't you fly high") {}

        if (loading) NativeSkeleton(width = 132.dp, round = true, size = NativeSize.Medium)
        else NativeButton(text = "free bird, yeah", round = true) {}

        if (loading) NativeSkeleton(circle = true, size = NativeSize.Medium)
        else NativeButton(text = "?", circle = true) {}
    }
}
""".trimIndent()

private fun skeletonThemeCode(): String = """
NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                skeleton = { tokens ->
                    tokens.copy(
                        color = Color(0xFFD7EEF8),
                        colorEnd = Color(0xFFB5DAE8),
                        borderRadius = 8.dp,
                        heightMedium = 38.dp
                    )
                }
            )
        )
    )
) {
    NativeSkeleton(text = true, repeat = 2)
    NativeSkeleton(sharp = false, modifier = Modifier.fillMaxWidth(0.72f))
    NativeSkeleton(width = 120.dp, round = true, size = NativeSize.Medium, animated = false)
}
""".trimIndent()

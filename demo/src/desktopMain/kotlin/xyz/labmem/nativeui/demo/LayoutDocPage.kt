package xyz.labmem.nativeui.demo

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeCard
import xyz.labmem.nativeui.components.NativeLayout
import xyz.labmem.nativeui.components.NativeLayoutContent
import xyz.labmem.nativeui.components.NativeLayoutFooter
import xyz.labmem.nativeui.components.NativeLayoutHeader
import xyz.labmem.nativeui.components.NativeLayoutPosition
import xyz.labmem.nativeui.components.NativeLayoutScrollbarMode
import xyz.labmem.nativeui.components.NativeLayoutSider
import xyz.labmem.nativeui.components.NativeLayoutSiderCollapseMode
import xyz.labmem.nativeui.components.NativeLayoutSiderPosition
import xyz.labmem.nativeui.components.NativeLayoutSiderTrigger
import xyz.labmem.nativeui.components.NativeMenu
import xyz.labmem.nativeui.components.NativeMenuDividerOption
import xyz.labmem.nativeui.components.NativeMenuGroupOption
import xyz.labmem.nativeui.components.NativeMenuMode
import xyz.labmem.nativeui.components.NativeMenuNode
import xyz.labmem.nativeui.components.NativeMenuOption
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.rememberNativeLayoutScrollController
import xyz.labmem.nativeui.components.rememberNativeLayoutState
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val LayoutMenuHeightEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

@Composable
fun LayoutPageAdvanced() {
    val palette = NativeThemeDefaults.palette
    var collapsedRightWidth by remember { mutableStateOf(false) }
    var collapsedRightTransform by remember { mutableStateOf(false) }
    var inverted by remember { mutableStateOf(false) }
    var resizableSiderWidth by remember { mutableStateOf(240.dp) }
    var breakpointPreviewWidth by remember { mutableIntStateOf(960) }
    var animationDuration by remember { mutableIntStateOf(220) }
    var scrollbarMode by remember { mutableStateOf(NativeLayoutScrollbarMode.Custom) }
    val scrollSiderController = rememberNativeLayoutScrollController()
    val scrollContentController = rememberNativeLayoutScrollController()
    val unifiedState = rememberNativeLayoutState()
    val menuOptions = layoutNovelMenuOptions()
    var collapseRightMenuExpandedKeys by remember { mutableStateOf(emptyList<Any>()) }
    var invertedMenuExpandedKeys by remember { mutableStateOf(emptyList<Any>()) }
    val collapseRightMenuHeight by animateDpAsState(
        targetValue = layoutMenuMaxHeightDemoHeight(menuOptions, collapseRightMenuExpandedKeys.toSet()),
        animationSpec = tween(durationMillis = 300, easing = LayoutMenuHeightEasing),
        label = "layoutCollapseRightMenuHeight",
    )
    val invertedMenuHeight by animateDpAsState(
        targetValue = layoutMenuMaxHeightDemoHeight(menuOptions, invertedMenuExpandedKeys.toSet()),
        animationSpec = tween(durationMillis = 300, easing = LayoutMenuHeightEasing),
        label = "layoutInvertedMenuHeight",
    )

    DocPageHeader(
        title = "布局 Layout",
        subtitle = "布局是用来布局的。",
    )


    DocSection(title = "组件示例") {
        DocCardColumn(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "我希望这个 demo 就能满足你的需求，这样你的时间还能干点别的。",
                    code = { """
                        NativeLayout {
                            Column {
                                // Layout 本身不设置默认高度，内容会自然撑开。
                                NativeLayoutHeader(paddingHorizontal = 24.dp, paddingVertical = 24.dp) {
                                    Text("颐和园路")
                                }
                                NativeLayoutContent(padded = true, padding = 24.dp) {
                                    Text("平山道")
                                }
                                NativeLayoutFooter(paddingHorizontal = 24.dp, paddingVertical = 24.dp) {
                                    Text("成府路")
                                }
                            }
                        }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        NativeLayout(modifier = Modifier.fillMaxWidth()) {
                            Column {
                                NativeLayoutHeader {
                                    LayoutNaturalBlock("颐和园路", 0.20f)
                                }
                                NativeLayoutContent(padded = false) {
                                    LayoutNaturalBlock("平山道", 0.40f)
                                }
                                NativeLayoutFooter {
                                    LayoutNaturalBlock("成府路", 0.20f)
                                }
                            }
                        }
                        NativeLayout(modifier = Modifier.fillMaxWidth()) {
                            Column {
                                NativeLayoutHeader {
                                    LayoutNaturalBlock("颐和园路", 0.20f)
                                }
                                NativeLayout(hasSider = true) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        NativeLayoutSider {
                                            LayoutNaturalBlock("海淀桥", 0.30f)
                                        }
                                        NativeLayoutContent(modifier = Modifier.weight(1f), padded = false) {
                                            LayoutNaturalBlock("平山道", 0.40f)
                                        }
                                    }
                                }
                                NativeLayoutFooter {
                                    LayoutNaturalBlock("成府路", 0.20f)
                                }
                            }
                        }
                        NativeLayout(
                            modifier = Modifier.fillMaxWidth(),
                            hasSider = true,
                        ) {
                            LayoutBasicSiderRow(
                                modifier = Modifier.fillMaxWidth(),
                                sider = {
                                    NativeLayoutSider {
                                        LayoutStretchBlock("海淀桥", 0.30f)
                                    }
                                },
                            ) {
                                NativeLayout(modifier = Modifier.fillMaxWidth()) {
                                    Column {
                                        NativeLayoutHeader {
                                            LayoutNaturalBlock("颐和园路", 0.20f)
                                        }
                                        NativeLayoutContent(padded = false) {
                                            LayoutNaturalBlock("平山道", 0.40f)
                                        }
                                        NativeLayoutFooter {
                                            LayoutNaturalBlock("成府路", 0.20f)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "关于设定 Padding",
                    description = "NativeUI Compose 不推荐直接在 NativeLayoutSider 和 NativeLayout 外层设定 padding；可以在内容层使用 padded/padding，或在可滚动内容 slot 内处理内边距。",
                    code = { """
                        NativeLayoutSider(
                            modifier = Modifier.padding(24.dp),
                        ) {
                            Text("... 不推荐")
                        }

                        NativeLayoutSider {
                            // 推荐把 padding 放在内容层，避免影响 sider 尺寸和滚动区域。
                            Column(Modifier.padding(24.dp)) {
                                Text("推荐")
                            }
                        }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        NativeLayout(modifier = Modifier.fillMaxWidth().height(240.dp), hasSider = true) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutSider(
                                    modifier = Modifier.padding(24.dp),
                                    scrollable = true,
                                ) {
                                    LayoutDemoSiderColumn("... 不推荐", 8)
                                }
                            }
                        }
                        NativeLayout(modifier = Modifier.fillMaxWidth().height(240.dp), hasSider = true) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutSider(scrollable = true) {
                                    LayoutDemoSiderColumn("推荐", 8)
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "嵌入效果",
                    description = "有的时候你希望背景色暗一点，来突出上面显示的内容（尤其是卡片）。",
                    code = { """
                        NativeLayout(embedded = true) {
                            NativeLayoutContent(padded = true, padding = 24.dp, embedded = true) {
                                NativeCard {
                                    Text("只要是 看到天边云一朵")
                                    Text("逐天拢有好心情")
                                }
                            }
                        }
                    """.trimIndent() },
                ) {
                    NativeLayout(modifier = Modifier.fillMaxWidth(), embedded = true) {
                        NativeLayoutContent(padded = true, padding = 24.dp, embedded = true) {
                            NativeCard {
                                LayoutInlineText("只要是 看到天边云一朵", color = palette.text)
                                LayoutInlineText("逐天拢有好心情", color = palette.text)
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "使用边框",
                    description = "Sider、Footer、Header 可以设定 bordered。",
                    code = { """
                        NativeLayout(hasSider = true) {
                            Row {
                                NativeLayoutSider(bordered = true) { Text("海淀桥") }
                                NativeLayout {
                                    NativeLayoutHeader(bordered = true) { Text("颐和园路") }
                                    NativeLayoutContent(padded = true, padding = 24.dp) { Text("平山道") }
                                    NativeLayoutFooter(bordered = true) { Text("成府路") }
                                }
                            }
                        }
                    """.trimIndent() },
                ) {
                    NativeLayout(modifier = Modifier.fillMaxWidth(), hasSider = true) {
                        LayoutBasicSiderRow(
                            modifier = Modifier.fillMaxWidth(),
                            sider = {
                                NativeLayoutSider(bordered = true) {
                                    LayoutPaddedText("海淀桥")
                                }
                            },
                        ) {
                            NativeLayout(modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    NativeLayoutHeader(
                                        paddingHorizontal = 24.dp,
                                        paddingVertical = 24.dp,
                                        bordered = true,
                                    ) {
                                        LayoutInlineText("颐和园路", color = palette.textMuted)
                                    }
                                    NativeLayoutContent(padded = true, padding = 24.dp) {
                                        LayoutInlineText("平山道")
                                    }
                                    NativeLayoutFooter(
                                        paddingHorizontal = 24.dp,
                                        paddingVertical = 24.dp,
                                        bordered = true,
                                    ) {
                                        LayoutInlineText("成府路", color = palette.textMuted)
                                    }
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "绝对定位模式",
                    description = "所有布局组件可以使用绝对定位。如果你期望内容在固定的区域内滚动，可以使用 absolute 模式。",
                    code = { """
                        Box(Modifier.height(360.dp)) {
                            // Absolute 模式需要外层给出明确尺寸。
                            NativeLayout(position = NativeLayoutPosition.Absolute) {
                                NativeLayoutHeader(height = 64.dp, bordered = true) { Text("颐和园路") }
                                NativeLayout(hasSider = true, modifier = Modifier.padding(top = 64.dp, bottom = 64.dp)) {
                                    NativeLayoutSider(bordered = true) { Text("海淀桥") }
                                    NativeLayoutContent(scrollable = true, padded = true, padding = 24.dp) {
                                        Text("平山道")
                                    }
                                }
                                NativeLayoutFooter(height = 64.dp, bordered = true) { Text("成府路") }
                            }
                        }
                    """.trimIndent() },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp),
                    ) {
                        NativeLayout(
                            modifier = Modifier.fillMaxSize(),
                            position = NativeLayoutPosition.Absolute,
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutHeader(height = 64.dp, bordered = true) { LayoutPaddedText("颐和园路") }
                                Row(modifier = Modifier.weight(1f)) {
                                    NativeLayoutSider(bordered = true, scrollable = true) {
                                        LayoutPaddedText("海淀桥")
                                    }
                                    NativeLayoutContent(scrollable = true, padded = true, padding = 24.dp) {
                                        LayoutHeadingList("平山道", 12)
                                    }
                                }
                                NativeLayoutFooter(height = 64.dp, bordered = true) { LayoutPaddedText("成府路") }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "使用内置滚动条",
                    description = "有时原生滚动条与 NativeUI 的样式不协调。可以在 NativeLayoutSider、NativeLayout 或 NativeLayoutContent 上使用 Custom 滚动条模式。",
                    code = { """
                        NativeLayoutSider(
                            scrollable = true,
                            // Custom 对应 Naive UI native-scrollbar=false。
                            scrollbarMode = NativeLayoutScrollbarMode.Custom,
                        ) {
                            LayoutLongTextColumn("海淀桥", 12)
                        }
                        NativeLayoutContent(
                            scrollable = true,
                            scrollbarMode = NativeLayoutScrollbarMode.Custom,
                        ) {
                            LayoutLongTextColumn("平山道", 12)
                        }
                    """.trimIndent() },
                ) {
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(360.dp)) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutHeader(height = 64.dp, bordered = true) { LayoutPaddedText("颐和园路") }
                            Row(modifier = Modifier.weight(1f)) {
                                NativeLayoutSider(
                                    bordered = true,
                                    scrollable = true,
                                    scrollbarMode = NativeLayoutScrollbarMode.Custom,
                                ) {
                                    LayoutHeadingColumn("海淀桥", 12)
                                }
                                NativeLayoutContent(
                                    scrollable = true,
                                    scrollbarMode = NativeLayoutScrollbarMode.Custom,
                                    padded = true,
                                    padding = 24.dp,
                                ) {
                                    LayoutHeadingList("平山道", 12)
                                }
                            }
                            NativeLayoutFooter(height = 64.dp, bordered = true) { LayoutPaddedText("成府路") }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "折叠侧边栏",
                    description = "使用 collapsedWidth 和 width 设置侧边栏的宽度。",
                    code = { """
                        NativeLayoutSider(
                            // Width 模式会改变侧栏实际占位宽度。
                            collapseMode = NativeLayoutSiderCollapseMode.Width,
                            collapsedWidth = 120.dp,
                            width = 240.dp,
                            showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                        ) {
                            LayoutLongTextColumn("导航项", 5)
                        }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        NativeLayout(modifier = Modifier.fillMaxWidth(), hasSider = true) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                NativeLayoutSider(
                                    width = 240.dp,
                                    collapsedWidth = 120.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Width,
                                    showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                    bordered = true,
                                ) {
                                    LayoutParagraph("海淀桥 海淀桥 海淀桥 海淀桥 海淀桥")
                                }
                                NativeLayoutContent(padded = true, padding = 24.dp) { LayoutInlineText("平山道") }
                            }
                        }
                        NativeLayout(modifier = Modifier.fillMaxWidth(), hasSider = true) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                NativeLayoutSider(
                                    width = 240.dp,
                                    collapsedWidth = 120.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Transform,
                                    showTrigger = NativeLayoutSiderTrigger.Bar,
                                    bordered = true,
                                ) {
                                    LayoutHeadingColumn("海淀桥", 1)
                                }
                                NativeLayoutContent(padded = true, padding = 24.dp) { LayoutInlineText("平山道") }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "折叠侧边栏的位置",
                    description = "有时候你可能想将折叠侧边栏放在右侧。",
                    code = { """
                        // 根 Layout 与 Sider 都需要使用 Right 语义，触发器方向才会一致。
                        NativeLayout(hasSider = true, siderPlacement = NativeLayoutSiderPosition.Right) {
                            NativeLayoutContent { Text("内容") }
                        }
                        NativeLayoutSider(position = NativeLayoutSiderPosition.Right, showTrigger = NativeLayoutSiderTrigger.ArrowCircle) {
                            Text("右侧边栏")
                        }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        NativeLayout(
                            modifier = Modifier.fillMaxWidth(),
                            hasSider = true,
                            siderPlacement = NativeLayoutSiderPosition.Right,
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                NativeLayoutContent(modifier = Modifier.weight(1f), padded = true, padding = 24.dp) {
                                    LayoutInlineText("平山道")
                                }
                                NativeLayoutSider(
                                    position = NativeLayoutSiderPosition.Right,
                                    width = 240.dp,
                                    collapsedWidth = 120.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Width,
                                    showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                    collapsed = collapsedRightWidth,
                                    onUpdateCollapsed = { collapsedRightWidth = it },
                                    bordered = true,
                                ) {
                                    LayoutParagraph("海淀桥 海淀桥 海淀桥 海淀桥 海淀桥")
                                }
                            }
                        }
                        NativeLayout(
                            modifier = Modifier.fillMaxWidth(),
                            hasSider = true,
                            siderPlacement = NativeLayoutSiderPosition.Right,
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                NativeLayoutContent(modifier = Modifier.weight(1f), padded = true, padding = 24.dp) {
                                    LayoutInlineText("平山道")
                                }
                                NativeLayoutSider(
                                    position = NativeLayoutSiderPosition.Right,
                                    width = 240.dp,
                                    collapsedWidth = 120.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Transform,
                                    showTrigger = NativeLayoutSiderTrigger.Bar,
                                    collapsed = collapsedRightTransform,
                                    onUpdateCollapsed = { collapsedRightTransform = it },
                                    bordered = true,
                                ) {
                                    LayoutHeadingColumn("海淀桥", 1)
                                }
                            }
                        }
                        NativeLayout(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(collapseRightMenuHeight),
                            hasSider = true,
                            siderPlacement = NativeLayoutSiderPosition.Right,
                        ) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayout(modifier = Modifier.weight(1f)) {}
                                NativeLayoutSider(
                                    position = NativeLayoutSiderPosition.Right,
                                    width = 240.dp,
                                    collapsedWidth = 64.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Width,
                                    showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                    scrollbarMode = NativeLayoutScrollbarMode.Custom,
                                    scrollable = true,
                                    bordered = true,
                                ) {
                                    NativeMenu(
                                        options = menuOptions,
                                        collapsedWidth = 64.dp,
                                        collapsedIconSize = 22.dp,
                                        onUpdateExpandedKeys = { collapseRightMenuExpandedKeys = it },
                                    )
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "反转",
                    description = "使用 inverted 增加对比度，可以使用在 header、footer 和 sider 上，可以和 menu 搭配使用。",
                    code = { """
                        NativeSwitch(value = inverted, onValueChange = { inverted = it as Boolean })
                        // 反转背景与菜单 inverted 需要一起设置。
                        NativeLayoutHeader(inverted = inverted) { Text("Header") }
                        NativeLayoutSider(inverted = inverted) {
                            NativeMenu(inverted = inverted, options = menuOptions)
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            value = inverted,
                            onValueChange = { inverted = it as Boolean },
                        )
                        LayoutInlineText("inverted", color = palette.textMuted, fontSize = 12.sp)
                    }
                    NativeLayout(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            NativeLayoutHeader(
                                inverted = inverted,
                                bordered = true,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LayoutInlineText("Header Header Header", fontSize = 13.sp)
                                    NativeMenu(
                                        options = menuOptions,
                                        mode = NativeMenuMode.Horizontal,
                                        inverted = inverted,
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(invertedMenuHeight),
                            ) {
                                NativeLayoutSider(
                                    width = 240.dp,
                                    collapsedWidth = 64.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Width,
                                    inverted = inverted,
                                    bordered = true,
                                    showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                    scrollbarMode = NativeLayoutScrollbarMode.Custom,
                                    scrollable = true,
                                ) {
                                    NativeMenu(
                                        options = menuOptions,
                                        collapsedWidth = 64.dp,
                                        collapsedIconSize = 22.dp,
                                        inverted = inverted,
                                        onUpdateExpandedKeys = { invertedMenuExpandedKeys = it },
                                    )
                                }
                                NativeLayoutContent(modifier = Modifier.weight(1f)) {
                                    LayoutCenterText("")
                                }
                            }
                            NativeLayoutFooter(inverted = inverted, bordered = true) {
                                LayoutInlineText("Footer Footer Footer", fontSize = 13.sp)
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "隐藏侧边栏内容",
                    description = "有时候收起边栏后，你不想看到里面有什么，你可以设定 showCollapsedContent 为 false。",
                    code = { """
                        NativeLayoutSider(
                            // 设为 false 时折叠后内容淡出，不参与视觉展示。
                            showCollapsedContent = false,
                            showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                        ) { LayoutLongTextColumn("海淀桥", 5) }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        NativeLayout(modifier = Modifier.fillMaxWidth(), hasSider = true) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                NativeLayoutSider(
                                    width = 240.dp,
                                    collapsedWidth = 120.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Width,
                                    showCollapsedContent = false,
                                    showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                    bordered = true,
                                ) {
                                    LayoutParagraph("海淀桥 海淀桥 海淀桥 海淀桥 海淀桥")
                                }
                                NativeLayoutContent(padded = true, padding = 24.dp) { LayoutInlineText("平山道") }
                            }
                        }
                        NativeLayout(modifier = Modifier.fillMaxWidth(), hasSider = true) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                NativeLayoutSider(
                                    width = 240.dp,
                                    collapsedWidth = 120.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Transform,
                                    showCollapsedContent = true,
                                    showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                    bordered = true,
                                ) {
                                    LayoutHeadingColumn("海淀桥", 1)
                                }
                                NativeLayoutContent(padded = true, padding = 24.dp) { LayoutInlineText("平山道") }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "滚动到",
                    description = "",
                    code = { """
                        val siderController = rememberNativeLayoutScrollController()
                        val contentController = rememberNativeLayoutScrollController()
                        // 当前控制器只负责垂直滚动；smooth=false 可立即跳转。
                        siderController.scrollTo(120)
                        contentController.scrollTo(120)
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("边栏滚到 120px"),
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { scrollSiderController.scrollTo(120) },
                        )
                        NativeButton(
                            text = demoText("内容滚到 120px"),
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { scrollContentController.scrollTo(120) },
                        )
                    }
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(360.dp)) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutHeader(height = 64.dp, bordered = true) { LayoutPaddedText("颐和园路") }
                            Row(modifier = Modifier.weight(1f)) {
                                NativeLayoutSider(
                                    bordered = true,
                                    scrollable = true,
                                    controller = scrollSiderController,
                                ) {
                                    LayoutHeadingColumn("海淀桥", 12)
                                }
                                NativeLayoutContent(
                                    scrollable = true,
                                    scrollbarMode = NativeLayoutScrollbarMode.Custom,
                                    controller = scrollContentController,
                                    padded = true,
                                    padding = 24.dp,
                                ) {
                                    LayoutHeadingList("平山道", 12)
                                }
                            }
                            NativeLayoutFooter(height = 64.dp, bordered = true) { LayoutPaddedText("成府路") }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "增强：可拖拽侧栏",
                    description = "拖动侧栏边缘调整宽度，双击边缘恢复默认宽度。",
                    code = { """
                        NativeLayoutSider(
                            width = resizableSiderWidth,
                            minWidth = 160.dp,
                            maxWidth = 360.dp,
                            resizable = true,
                            // onUpdateWidth 用于受控同步拖拽后的宽度。
                            onUpdateWidth = { resizableSiderWidth = it },
                        ) { LayoutLongTextColumn("可拖拽边栏", 8) }
                    """.trimIndent() },
                ) {
                    SelectionContainer {
                        Text(
                            text = demoText(
                                "当前宽度：{width}dp（拖动侧栏边缘或双击边缘重置）",
                                mapOf("width" to resizableSiderWidth.value.toInt()),
                            ),
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(240.dp), hasSider = true, bordered = true) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutSider(
                                width = resizableSiderWidth,
                                minWidth = 160.dp,
                                maxWidth = 360.dp,
                                resizable = true,
                                bordered = true,
                                onUpdateWidth = { resizableSiderWidth = it },
                                showTrigger = NativeLayoutSiderTrigger.Bar,
                            ) {
                                LayoutLongTextColumn("可拖拽边栏", 8)
                            }
                            NativeLayoutContent {
                                LayoutCenterText(demoText("内容区（观察侧栏宽度变化）"))
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "增强：断点自动折叠",
                    description = "当容器宽度小于断点时自动折叠，大于断点时自动展开。",
                    code = { """
                        NativeLayoutSider(
                            // 根据父布局测得的容器宽度自动折叠或展开。
                            breakpointWidth = 760.dp,
                            defaultCollapsed = false,
                        ) { LayoutBreakpointSiderContent() }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("窄容器"),
                            size = NativeSize.Small,
                            level = if (breakpointPreviewWidth == 640) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { breakpointPreviewWidth = 640 },
                        )
                        NativeButton(
                            text = demoText("宽容器"),
                            size = NativeSize.Small,
                            level = if (breakpointPreviewWidth == 960) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { breakpointPreviewWidth = 960 },
                        )
                        SelectionContainer {
                            Text(
                                text = demoText(
                                    "容器宽度：{width}dp，断点：520dp",
                                    mapOf("width" to breakpointPreviewWidth),
                                ),
                                color = palette.textMuted,
                                fontSize = 12.sp,
                            )
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        NativeLayout(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .padding(horizontal = if (breakpointPreviewWidth == 640) 140.dp else 24.dp),
                            hasSider = true,
                            bordered = true,
                        ) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutSider(
                                    width = 220.dp,
                                    collapsedWidth = 64.dp,
                                    breakpointWidth = 520.dp,
                                    showCollapsedContent = false,
                                    bordered = true,
                                ) {
                                    LayoutBreakpointSiderContent()
                                }
                                NativeLayoutContent {
                                    LayoutCenterText(demoText("当容器变窄时自动折叠"))
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "增强：滚动条模式",
                    description = "支持 Custom / Hidden / Native 三种滚动条策略。",
                    code = { """
                        NativeLayoutContent(
                            scrollable = true,
                            // Native / Custom / Hidden 分别对应原生滚动条、NativeUI 滚动条、隐藏轨道。
                            scrollbarMode = scrollbarMode,
                        ) { LayoutLongTextColumn("内容滚动", 10) }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoStaticText("Custom"),
                            size = NativeSize.Small,
                            level = if (scrollbarMode == NativeLayoutScrollbarMode.Custom) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { scrollbarMode = NativeLayoutScrollbarMode.Custom },
                        )
                        NativeButton(
                            text = demoStaticText("Hidden"),
                            size = NativeSize.Small,
                            level = if (scrollbarMode == NativeLayoutScrollbarMode.Hidden) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { scrollbarMode = NativeLayoutScrollbarMode.Hidden },
                        )
                        NativeButton(
                            text = demoStaticText("Native"),
                            size = NativeSize.Small,
                            level = if (scrollbarMode == NativeLayoutScrollbarMode.Native) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { scrollbarMode = NativeLayoutScrollbarMode.Native },
                        )
                    }
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(260.dp), hasSider = true, bordered = true) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutSider(
                                width = 210.dp,
                                bordered = true,
                                scrollable = true,
                                scrollbarMode = scrollbarMode,
                            ) {
                                LayoutLongTextColumn("边栏滚动", 10)
                            }
                            NativeLayoutContent(
                                scrollable = true,
                                scrollbarMode = scrollbarMode,
                            ) {
                                LayoutLongTextColumn("内容滚动", 10)
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "增强：统一状态管理",
                    description = "通过 NativeLayoutState 统一管理折叠状态与滚动位置。",
                    code = { """
                        val state = rememberNativeLayoutState()
                        // 复用同一个 state，并用 stateKey 区分多个布局区域。
                        NativeLayoutSider(state = state, stateKey = "demo-sider") { LayoutLongTextColumn("状态边栏", 8) }
                        NativeLayoutContent(state = state, stateKey = "demo-content") { LayoutLongTextColumn("状态内容", 12) }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("滚动内容到 140px"),
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = {
                                unifiedState.setScroll("demo-content", 140)
                            },
                        )
                    }
                    SelectionContainer {
                        Text(
                            text = "siderCollapsed=${unifiedState.collapsedOf("demo-sider")} | contentScroll=${unifiedState.scrollOf("demo-content")}",
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(240.dp), hasSider = true, bordered = true) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutSider(
                                width = 220.dp,
                                showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                bordered = true,
                                state = unifiedState,
                                stateKey = "demo-sider",
                                scrollable = true,
                            ) {
                                LayoutLongTextColumn("状态边栏", 8)
                            }
                            NativeLayoutContent(
                                scrollable = true,
                                state = unifiedState,
                                stateKey = "demo-content",
                            ) {
                                LayoutLongTextColumn("状态内容", 12)
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "P1：自定义触发器插槽",
                    description = "支持自定义触发器内容，仍保留内置触发交互语义。",
                    code = { """
                        NativeLayoutSider(
                            showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                            // 自定义 triggerContent 只替换内容，点击和折叠逻辑仍由 Sider 管理。
                            triggerContent = { collapsed -> Text(if (collapsed) "展开" else "收起") },
                        ) { LayoutLongTextColumn("自定义触发器", 6) }
                    """.trimIndent() },
                ) {
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(220.dp), hasSider = true, bordered = true) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutSider(
                                width = 220.dp,
                                collapsedWidth = 72.dp,
                                showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                bordered = true,
                                triggerContent = { collapsed ->
                                    Text(
                                        text = if (collapsed) ">" else "<",
                                        color = NativeThemeDefaults.palette.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                    )
                                },
                            ) {
                                LayoutLongTextColumn("自定义触发器", 6)
                            }
                            NativeLayoutContent {
                                LayoutCenterText(demoText("自定义 trigger 已生效"))
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "P1：折叠动效参数",
                    description = "可外置折叠动画时长，用于匹配整站动效节奏。",
                    code = { """
                        NativeLayoutSider(
                            // 不传时使用全局 motion.durationMid。
                            animationDurationMs = animationDuration,
                        ) { LayoutLongTextColumn("动画侧栏", 6) }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = demoText("更快 120ms"),
                            size = NativeSize.Small,
                            level = if (animationDuration == 120) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { animationDuration = 120 },
                        )
                        NativeButton(
                            text = demoText("默认 220ms"),
                            size = NativeSize.Small,
                            level = if (animationDuration == 220) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { animationDuration = 220 },
                        )
                        NativeButton(
                            text = demoText("更慢 380ms"),
                            size = NativeSize.Small,
                            level = if (animationDuration == 380) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { animationDuration = 380 },
                        )
                    }
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(220.dp), hasSider = true, bordered = true) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutSider(
                                width = 220.dp,
                                collapsedWidth = 72.dp,
                                showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                collapseMode = NativeLayoutSiderCollapseMode.Transform,
                                animationDurationMs = animationDuration,
                                bordered = true,
                            ) {
                                LayoutLongTextColumn("动效参数", 6)
                            }
                            NativeLayoutContent {
                                LayoutCenterText(
                                    demoText(
                                        "当前动画时长：{duration}ms",
                                        mapOf("duration" to animationDuration),
                                    ),
                                )
                            }
                        }
                    }
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeLayout API",
        rows = listOf(
            DocApiRow("modifier", "Modifier", "Modifier", "根布局修饰符。"),
            DocApiRow("hasSider", "Boolean", "false", "保留 Naive UI has-sider 语义；Compose 中横向排列仍由 Row 或业务布局完成。"),
            DocApiRow("siderPlacement", "NativeLayoutSiderPosition", "Left", "侧栏位置（Left/Right）"),
            DocApiRow("position", "NativeLayoutPosition", "Static", "定位模式（Static/Absolute）"),
            DocApiRow("embedded", "Boolean", "false", "嵌入式背景效果"),
            DocApiRow("inverted", "Boolean", "false", "Compose 扩展：根布局反转背景，Naive UI 只在 header/footer/sider 上提供 inverted"),
            DocApiRow("bordered", "Boolean", "false", "Compose 扩展：根容器边框，Naive UI 根 Layout 默认无边框"),
            DocApiRow("rounded", "Dp", "0.dp", "Compose 扩展：根容器圆角"),
            DocApiRow("scrollable", "Boolean", "false", "Compose 中滚动需要显式开启，避免嵌套 LazyColumn 时出现无限高度测量"),
            DocApiRow("scrollbarMode", "NativeLayoutScrollbarMode", "Native", "滚动条模式：Native 对应 native-scrollbar=true，Custom 对应 false，Hidden 隐藏轨道"),
            DocApiRow("controller", "NativeLayoutScrollController?", "null", "滚动控制器"),
            DocApiRow("state", "NativeLayoutState?", "null", "统一状态容器"),
            DocApiRow("stateKey", "String", "\"layout\"", "状态读写键"),
            DocApiRow("onScroll", "((Int) -> Unit)?", "null", "滚动位置回调"),
            DocApiRow("content", "@Composable BoxScope.() -> Unit", "-", "默认内容插槽"),
        ),
    )

    DocApiSection(
        title = "NativeLayoutContent API",
        rows = listOf(
            DocApiRow("modifier", "Modifier", "Modifier", "内容区修饰符。"),
            DocApiRow("padded", "Boolean", "false", "是否给可滚动内容增加统一 padding；Naive UI 通过 content-style 设置"),
            DocApiRow("padding", "Dp", "16.dp", "padded=true 时使用的内容内边距"),
            DocApiRow("embedded", "Boolean", "false", "嵌入式背景效果"),
            DocApiRow("inverted", "Boolean", "false", "Compose 扩展：内容区反转背景"),
            DocApiRow("position", "NativeLayoutPosition", "Static", "定位模式（Static/Absolute）"),
            DocApiRow("scrollable", "Boolean", "false", "是否启用垂直滚动"),
            DocApiRow("scrollbarMode", "NativeLayoutScrollbarMode", "Native", "滚动条模式，语义同 NativeLayout"),
            DocApiRow("controller", "NativeLayoutScrollController?", "null", "滚动控制器"),
            DocApiRow("state", "NativeLayoutState?", "null", "统一状态容器"),
            DocApiRow("stateKey", "String", "\"content\"", "状态读写键"),
            DocApiRow("content", "@Composable BoxScope.() -> Unit", "-", "默认内容插槽"),
        ),
        eventRows = listOf(
            DocApiRow("onScroll", "((Int) -> Unit)?", "null", "滚动位置回调"),
        ),
    )

    DocApiSection(
        title = "NativeLayoutHeader / Footer API",
        rows = listOf(
            DocApiRow("modifier", "Modifier", "Modifier", "Header 或 Footer 根节点修饰符。"),
            DocApiRow("height", "Dp", "Dp.Unspecified", "可选高度；Naive UI 本身不内置高度，通常由样式或内容撑开"),
            DocApiRow("paddingHorizontal", "Dp", "0.dp", "水平内边距，对应 content-style 中的 padding"),
            DocApiRow("paddingVertical", "Dp", "0.dp", "垂直内边距，对应 content-style 中的 padding"),
            DocApiRow("inverted", "Boolean", "false", "使用反转背景色"),
            DocApiRow("bordered", "Boolean", "false", "Header 只绘制底边框，Footer 只绘制顶边框"),
            DocApiRow("position", "NativeLayoutPosition", "Static", "定位模式（Static/Absolute）"),
            DocApiRow("content", "@Composable BoxScope.() -> Unit", "-", "默认内容插槽"),
        ),
    )

    DocApiSection(
        title = "NativeLayoutSider API",
        rows = listOf(
            DocApiRow("modifier", "Modifier", "Modifier", "侧栏根节点修饰符。"),
            DocApiRow("width", "Dp", "272.dp", "展开宽度，对齐 Naive UI width 默认值"),
            DocApiRow("minWidth/maxWidth", "Dp", "140.dp/420.dp", "可拖拽宽度范围"),
            DocApiRow("collapsedWidth", "Dp", "48.dp", "折叠宽度，对齐 Naive UI collapsed-width 默认值"),
            DocApiRow("collapseMode", "NativeLayoutSiderCollapseMode", "Transform", "折叠模式（Transform/Width）"),
            DocApiRow("animationDurationMs", "Int?", "null", "折叠动画时长（毫秒）"),
            DocApiRow("animationEasing", "Easing", "NativeLayoutEasing", "折叠动画缓动函数"),
            DocApiRow("collapsed/defaultCollapsed", "Boolean?/Boolean", "null/false", "受控/非受控折叠"),
            DocApiRow("breakpointWidth", "Dp?", "null", "断点自动折叠阈值"),
            DocApiRow("resizable", "Boolean", "false", "是否允许拖拽调整宽度"),
            DocApiRow("showTrigger", "NativeLayoutSiderTrigger", "None", "触发器样式（None/Bar/ArrowCircle）"),
            DocApiRow("triggerContent", "@Composable BoxScope.(Boolean) -> Unit", "null", "自定义触发器内容插槽"),
            DocApiRow("showCollapsedContent", "Boolean", "true", "折叠后是否保留内容"),
            DocApiRow("embedded", "Boolean", "true", "侧栏嵌入式背景效果；对齐 Naive UI LayoutSider 背景层级。"),
            DocApiRow("bordered", "Boolean", "false", "是否显示侧栏边框。"),
            DocApiRow("position", "NativeLayoutSiderPosition", "Left", "侧栏位置"),
            DocApiRow("layoutPosition", "NativeLayoutPosition", "Static", "定位模式（Static/Absolute）"),
            DocApiRow("inverted", "Boolean", "false", "使用反转背景色"),
            DocApiRow("scrollable", "Boolean", "false", "侧栏可滚动"),
            DocApiRow("scrollbarMode", "NativeLayoutScrollbarMode", "Native", "滚动条模式，语义同 NativeLayout"),
            DocApiRow("controller", "NativeLayoutScrollController?", "null", "侧栏滚动控制器"),
            DocApiRow("state", "NativeLayoutState?", "null", "统一状态容器"),
            DocApiRow("stateKey", "String", "\"sider\"", "状态读写键"),
            DocApiRow("content", "@Composable BoxScope.() -> Unit", "-", "默认内容插槽"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateCollapsed", "((Boolean) -> Unit)?", "null", "折叠状态变化回调"),
            DocApiRow("onUpdateWidth", "((Dp) -> Unit)?", "null", "拖拽宽度变化回调"),
            DocApiRow("onAfterEnter", "(() -> Unit)?", "null", "展开动画结束回调"),
            DocApiRow("onAfterLeave", "(() -> Unit)?", "null", "折叠动画结束回调"),
            DocApiRow("onScroll", "((Int) -> Unit)?", "null", "滚动事件回调"),
        ),
    )

    DocApiSection(
        title = "NativeLayoutScrollController API",
        rows = listOf(
            DocApiRow("scrollTo(y, smooth)", "(Int, Boolean) -> Unit", "smooth=true", "滚动到指定垂直位置；当前 Compose 实现只暴露纵向滚动。"),
            DocApiRow("scrollToTop()", "() -> Unit", "-", "平滑滚动到顶部。"),
            DocApiRow("scrollToBottom()", "() -> Unit", "-", "平滑滚动到底部。"),
            DocApiRow("rememberNativeLayoutScrollController()", "() -> NativeLayoutScrollController", "-", "创建并记忆滚动控制器。"),
        ),
    )

    DocApiSection(
        title = "NativeLayoutState API",
        rows = listOf(
            DocApiRow("collapsedOf(key)", "(String) -> Boolean?", "-", "读取折叠状态"),
            DocApiRow("scrollOf(key)", "(String) -> Int", "-", "读取滚动位置"),
            DocApiRow("setCollapsed(key, value)", "(String, Boolean) -> Unit", "-", "主动更新折叠状态"),
            DocApiRow("setScroll(key, value)", "(String, Int) -> Unit", "-", "主动更新滚动位置"),
            DocApiRow("rememberNativeLayoutState()", "() -> NativeLayoutState", "-", "创建并记忆状态容器"),
        ),
    )

    DocApiSection(
        title = "Layout Compose API 差异",
        rows = listOf(
            DocApiRow("content-class/content-style", "DOM API", "-", "Compose 没有 DOM class；样式通过 Modifier、padded/padding 和 typed 参数表达。"),
            DocApiRow("scrollbar-props", "DOM API", "-", "Compose 侧使用 scrollbarMode、controller、state 和 onScroll 覆盖当前滚动场景。"),
            DocApiRow("trigger-class/trigger-style", "DOM API", "-", "Compose 侧使用 triggerContent 自定义触发器内容，触发器外层交互仍由组件管理。"),
            DocApiRow("hasSider", "Boolean", "false", "Compose 不自动生成 flex DOM；hasSider 用于对齐语义，实际排版请显式使用 Row 或布局 helper。"),
        ),
    )

}


@Composable
private fun LayoutCollapsedSiderContent() {
    val palette = NativeThemeDefaults.palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(palette.primary.copy(alpha = if (index == 0) 0.26f else 0.14f))
                    .border(1.dp, palette.primary.copy(alpha = 0.22f)),
            )
        }
    }
}

@Composable
private fun LayoutBreakpointSiderContent() {
    val palette = NativeThemeDefaults.palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        LayoutInlineText("BP", color = palette.text, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(palette.primary.copy(alpha = 0.18f))
                .border(1.dp, palette.primary.copy(alpha = 0.24f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(palette.primary.copy(alpha = 0.12f))
                .border(1.dp, palette.primary.copy(alpha = 0.2f)),
        )
    }
}

@Composable
private fun LayoutBasicSiderRow(
    modifier: Modifier = Modifier,
    siderWidth: Dp = 272.dp,
    sider: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    SubcomposeLayout(modifier = modifier) { constraints ->
        val boundedWidth = constraints.maxWidth != Constraints.Infinity
        val targetSiderWidth = siderWidth.roundToPx()
            .coerceAtMost(if (boundedWidth) constraints.maxWidth else Int.MAX_VALUE)
            .coerceAtLeast(0)
        val targetContentWidth = if (boundedWidth) {
            (constraints.maxWidth - targetSiderWidth).coerceAtLeast(0)
        } else {
            Constraints.Infinity
        }
        val contentConstraints = if (boundedWidth) {
            Constraints(
                minWidth = targetContentWidth,
                maxWidth = targetContentWidth,
                minHeight = 0,
                maxHeight = constraints.maxHeight,
            )
        } else {
            constraints.copy(minWidth = 0, minHeight = 0)
        }
        val contentPlaceable = subcompose("content", content)
            .first()
            .measure(contentConstraints)
        val height = contentPlaceable.height
            .coerceAtLeast(constraints.minHeight)
            .coerceAtMost(constraints.maxHeight)
        val siderPlaceable = subcompose("sider", sider)
            .first()
            .measure(
                Constraints.fixed(
                    width = targetSiderWidth,
                    height = height,
                ),
            )
        val width = if (boundedWidth) {
            constraints.maxWidth
        } else {
            siderPlaceable.width + contentPlaceable.width
        }
        layout(width, height) {
            siderPlaceable.placeRelative(0, 0)
            contentPlaceable.placeRelative(siderPlaceable.width, 0)
        }
    }
}

@Composable
private fun LayoutDemoSiderColumn(text: String, count: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(layoutDemoBlockColor(0.30f)),
    ) {
        LayoutHeadingColumn(text, count)
    }
}

@Composable
private fun LayoutInlineText(
    text: String,
    color: Color = LocalContentColor.current,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    SelectionContainer {
        Text(
            text = demoText(text),
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            maxLines = maxLines,
            overflow = overflow,
        )
    }
}

@Composable
private fun LayoutPaddedText(text: String, inverted: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        LayoutInlineText(
            text = text,
            color = if (inverted) LocalContentColor.current else NativeThemeDefaults.palette.textMuted,
            fontSize = 14.sp,
        )
    }
}

@Composable
private fun LayoutHeadingColumn(text: String, count: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LayoutHeadingList(text, count)
    }
}

@Composable
private fun LayoutHeadingList(text: String, count: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(count) {
            LayoutInlineText(
                text = text,
                color = NativeThemeDefaults.palette.textMuted,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LayoutParagraph(text: String) {
    Box(modifier = Modifier.padding(24.dp)) {
        SelectionContainer {
            Text(
                text = demoText(text),
                color = NativeThemeDefaults.palette.textMuted,
                fontSize = 14.sp,
                lineHeight = 22.sp,
            )
        }
    }
}

@Composable
private fun LayoutNaturalBlock(text: String, alpha: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(layoutDemoBlockColor(alpha))
            .padding(24.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        LayoutInlineText(text = text, color = NativeThemeDefaults.palette.text, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun LayoutStretchBlock(text: String, alpha: Float) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(layoutDemoBlockColor(alpha))
            .padding(24.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        LayoutInlineText(text = text, color = NativeThemeDefaults.palette.text, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun layoutDemoBlockColor(alpha: Float): Color {
    return Color(0xFF808080).copy(alpha = alpha)
}

@Composable
private fun LayoutCenterText(text: String, inverted: Boolean = false) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        SelectionContainer {
            Text(
                text = text,
                color = if (inverted) palette.text else palette.textMuted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LayoutLongTextColumn(text: String, count: Int, inverted: Boolean = false) {
    val palette = NativeThemeDefaults.palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(count) {
            SelectionContainer {
                Text(
                    text = demoText(text),
                    color = if (inverted) palette.text else palette.textMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun layoutNovelMenuOptions(): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "hear-the-wind-sing",
            label = demoText("且听风吟"),
            icon = { LayoutMenuIconForKey("hear-the-wind-sing") },
        ),
        NativeMenuOption(
            key = "pinball-1973",
            label = demoText("1973年的弹珠玩具"),
            icon = { LayoutMenuIconForKey("pinball-1973") },
            disabled = true,
            children = listOf(
                NativeMenuOption(key = "rat", label = demoText("鼠")),
            ),
        ),
        NativeMenuOption(
            key = "a-wild-sheep-chase",
            label = demoText("寻羊冒险记"),
            icon = { LayoutMenuIconForKey("a-wild-sheep-chase") },
            disabled = true,
        ),
        NativeMenuOption(
            key = "dance-dance-dance",
            label = demoText("舞，舞，舞"),
            icon = { LayoutMenuIconForKey("dance-dance-dance") },
            children = listOf(
                NativeMenuGroupOption(
                    key = "people",
                    label = demoText("人物"),
                    children = listOf(
                        NativeMenuOption(
                            key = "narrator",
                            label = demoText("叙事者"),
                            icon = { LayoutMenuIconForKey("narrator") },
                        ),
                        NativeMenuOption(
                            key = "sheep-man",
                            label = demoText("羊男"),
                            icon = { LayoutMenuIconForKey("sheep-man") },
                        ),
                    ),
                ),
                NativeMenuOption(
                    key = "beverage",
                    label = demoText("饮品"),
                    icon = { LayoutMenuIconForKey("beverage") },
                    children = listOf(
                        NativeMenuOption(key = "whisky", label = demoText("威士忌")),
                    ),
                ),
                NativeMenuOption(
                    key = "food",
                    label = demoText("食物"),
                    children = listOf(
                        NativeMenuOption(key = "sandwich", label = demoText("三明治")),
                    ),
                ),
                NativeMenuOption(
                    key = "the-past-increases-the-future-recedes",
                    label = demoText("过去增多，未来减少"),
                ),
            ),
        ),
    )
}

private fun layoutMenuMaxHeightDemoHeight(
    options: List<NativeMenuNode>,
    expandedKeys: Set<Any>,
): Dp {
    val height = layoutMenuVisibleHeightPx(options, expandedKeys).dp
    return if (height > 320.dp) 320.dp else height
}

private fun layoutMenuVisibleHeightPx(
    options: List<NativeMenuNode>,
    expandedKeys: Set<Any>,
): Int {
    return 6 + options.sumOf { layoutMenuNodeVisibleHeightPx(it, expandedKeys) }
}

private fun layoutMenuNodeVisibleHeightPx(
    node: NativeMenuNode,
    expandedKeys: Set<Any>,
): Int {
    if (!node.show) return 0
    return when (node) {
        is NativeMenuDividerOption -> 13
        is NativeMenuGroupOption -> 36 + node.children.sumOf { layoutMenuNodeVisibleHeightPx(it, expandedKeys) }
        is NativeMenuOption -> {
            48 + if (node.key in expandedKeys) {
                node.children.sumOf { layoutMenuNodeVisibleHeightPx(it, expandedKeys) }
            } else {
                0
            }
        }
    }
}

@Composable
private fun LayoutMenuIconForKey(key: Any) {
    val iconKey = when (key) {
        "beverage", "whisky" -> "ionicons5:WineOutline"
        "narrator", "sheep-man" -> "ionicons5:PersonOutline"
        else -> "ionicons5:BookOutline"
    }
    Box(
        modifier = Modifier.size(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        DemoXIcon(
            key = iconKey,
            size = 16.dp,
            tint = LocalContentColor.current,
        )
    }
}

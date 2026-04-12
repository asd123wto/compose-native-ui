package xyz.labmem.nativeui.demo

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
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
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.rememberNativeLayoutScrollController
import xyz.labmem.nativeui.components.rememberNativeLayoutState
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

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

    DocPageHeader(
        title = "布局 Layout",
        subtitle = "按 Naive UI Layout 文档示例结构重排：单列展示，每个卡片对应一个官方用法。",
    )

    DocIntroSection(
        summary = "本页已按 Naive UI `layout` 组件的 demo 顺序打磨，并保留组件能力差异说明。",
        notes = listOf(
            "示例顺序：basic、set-padding、embedded、border、absolute、scrollbar、collapse、collapse-right、inverted、show-sider-content、scroll-to。",
            "基础用法改为高对比色块（Header/Sider/Content/Footer），优先保证结构一眼可读。",
            "在官方示例语义之外，补充了 Compose 桌面增强：可拖拽侧栏、断点自动折叠、滚动条模式切换、统一状态管理。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "单列展示，和 Naive UI Layout 页面阅读方式一致") {
        DocCardColumn(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法（basic）",
                    description = "三种基础布局组合，完全对应 Naive UI 基础示例结构。",
                    code = { """
                        // 1) Header + Content + Footer
                        // 2) Header + (Sider + Content) + Footer
                        // 3) Sider + (Header + Content + Footer)
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeLayout(modifier = Modifier.fillMaxWidth().height(170.dp), bordered = true) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutHeader(paddingHorizontal = 0.dp) {
                                    LayoutLevelBlock("颐和园路", 0.20f)
                                }
                                NativeLayoutContent(padded = false) {
                                    LayoutLevelBlock("平山道", 0.40f)
                                }
                                NativeLayoutFooter(paddingHorizontal = 0.dp) {
                                    LayoutLevelBlock("成府路", 0.20f)
                                }
                            }
                        }
                        NativeLayout(modifier = Modifier.fillMaxWidth().height(190.dp), bordered = true) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutHeader(paddingHorizontal = 0.dp) {
                                    LayoutLevelBlock("颐和园路", 0.20f)
                                }
                                NativeLayout(hasSider = true, modifier = Modifier.weight(1f)) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        NativeLayoutSider(width = 180.dp) {
                                            LayoutLevelBlock("海淀桥", 0.30f)
                                        }
                                        NativeLayoutContent(padded = false) {
                                            LayoutLevelBlock("平山道", 0.40f)
                                        }
                                    }
                                }
                                NativeLayoutFooter(paddingHorizontal = 0.dp) {
                                    LayoutLevelBlock("成府路", 0.20f)
                                }
                            }
                        }
                        NativeLayout(
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            hasSider = true,
                            bordered = true,
                        ) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutSider(width = 180.dp) {
                                    LayoutLevelBlock("海淀桥", 0.30f)
                                }
                                NativeLayout {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        NativeLayoutHeader(paddingHorizontal = 0.dp) {
                                            LayoutLevelBlock("颐和园路", 0.20f)
                                        }
                                        NativeLayoutContent(padded = false) {
                                            LayoutLevelBlock("平山道", 0.40f)
                                        }
                                        NativeLayoutFooter(paddingHorizontal = 0.dp) {
                                            LayoutLevelBlock("成府路", 0.20f)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "关于设定 Padding（set-padding）",
                    description = "不推荐在 Layout/Sider 外层直接加 padding；推荐在内容层处理内边距。",
                    code = { """
                        // 不推荐：直接给 sider 外层布局做 padding
                        // 推荐：在 content 层使用 padding（可滚动区域保持完整）
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeLayout(modifier = Modifier.fillMaxWidth().height(220.dp), hasSider = true, bordered = true) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutSider(width = 220.dp, scrollable = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        repeat(8) { Text("长文本示例（不推荐）", color = palette.textMuted) }
                                    }
                                }
                                NativeLayoutContent {
                                    LayoutCenterText("直接在外层设 padding（不推荐）")
                                }
                            }
                        }
                        NativeLayout(modifier = Modifier.fillMaxWidth().height(220.dp), hasSider = true, bordered = true) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutSider(width = 220.dp, scrollable = true) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        repeat(8) { Text("推荐", color = palette.text) }
                                    }
                                }
                                NativeLayoutContent {
                                    LayoutCenterText("在内容层处理 padding（推荐）")
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "嵌入效果（embedded）",
                    description = "背景更暗，用来突出内容卡片。",
                    code = { """
                        NativeLayout(embedded = true) {
                            NativeLayoutContent(embedded = true) {
                                Text("在内容层处理 padding（推荐）")
                            }
                        }
                    """.trimIndent() },
                ) {
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(180.dp), embedded = true, bordered = true) {
                        NativeLayoutContent(embedded = true) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(palette.card)
                                    .border(1.dp, palette.border)
                                    .padding(16.dp),
                            ) {
                                Text("只要是看到天边云一朵，逐天拢有好心情", color = palette.text)
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "使用边框（border）",
                    description = "sider、header、footer 均可单独设置 bordered。",
                    code = { """
                        NativeLayoutSider(bordered = true) { Text("海淀桥") }
                        NativeLayoutHeader(bordered = true) { Text("颐和园路") }
                        NativeLayoutFooter(bordered = true) { Text("成府路") }
                    """.trimIndent() },
                ) {
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(220.dp), hasSider = true, bordered = true) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutSider(width = 200.dp, bordered = true) {
                                LayoutCenterText("海淀桥")
                            }
                            NativeLayout {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    NativeLayoutHeader(bordered = true) { LayoutCenterText("颐和园路") }
                                    NativeLayoutContent { LayoutCenterText("平山道") }
                                    NativeLayoutFooter(bordered = true) { LayoutCenterText("成府路") }
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "绝对定位模式（absolute）",
                    description = "Layout 组件支持 absolute，适合固定容器内滚动场景。",
                    code = { """
                        Box(Modifier.height(360.dp)) {
                            NativeLayout(position = NativeLayoutPosition.Absolute) {
                                NativeLayoutHeader { Text("Header") }
                                NativeLayoutContent { Text("Content") }
                            }
                        }
                    """.trimIndent() },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp)
                            .background(palette.cardAlt)
                            .border(1.dp, palette.border)
                            .padding(8.dp),
                    ) {
                        NativeLayout(
                            modifier = Modifier.fillMaxSize(),
                            position = NativeLayoutPosition.Absolute,
                            bordered = true,
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutHeader(height = 64.dp, bordered = true) { LayoutCenterText("颐和园路") }
                                Row(modifier = Modifier.weight(1f)) {
                                    NativeLayoutSider(width = 210.dp, bordered = true, scrollable = true) {
                                        LayoutLongTextColumn("海淀桥", 12)
                                    }
                                    NativeLayoutContent(scrollable = true) {
                                        LayoutLongTextColumn("平山道", 12)
                                    }
                                }
                                NativeLayoutFooter(height = 64.dp, bordered = true) { LayoutCenterText("成府路") }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "使用内置滚动条（scrollbar）",
                    description = "sider 与 content 同时开启滚动，展示内置滚动条行为。",
                    code = { """
                        NativeLayoutSider(scrollable = true) { LayoutLongTextColumn("海淀桥", 12) }
                        NativeLayoutContent(scrollable = true) { LayoutLongTextColumn("平山道", 12) }
                    """.trimIndent() },
                ) {
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(360.dp), bordered = true) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutHeader(height = 64.dp, bordered = true) { LayoutCenterText("颐和园路") }
                            Row(modifier = Modifier.weight(1f)) {
                                NativeLayoutSider(width = 210.dp, bordered = true, scrollable = true) {
                                    LayoutLongTextColumn("海淀桥", 12)
                                }
                                NativeLayoutContent(scrollable = true) {
                                    LayoutLongTextColumn("平山道", 12)
                                }
                            }
                            NativeLayoutFooter(height = 64.dp, bordered = true) { LayoutCenterText("成府路") }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "折叠侧边栏（collapse）",
                    description = "展示 width 与 transform 两种折叠模式。",
                    code = { """
                        // 支持 width 与 transform 两种折叠模式。
                        NativeLayoutSider(
                            collapseMode = NativeLayoutSiderCollapseMode.Width,
                            collapsedWidth = 120.dp,
                            width = 240.dp,
                            showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                        ) {
                            LayoutLongTextColumn("导航项", 5)
                        }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeLayout(modifier = Modifier.fillMaxWidth().height(220.dp), hasSider = true, bordered = true) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutSider(
                                    width = 240.dp,
                                    collapsedWidth = 120.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Width,
                                    showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                    bordered = true,
                                ) {
                                    LayoutLongTextColumn("海淀桥", 5)
                                }
                                NativeLayoutContent { LayoutCenterText("平山道") }
                            }
                        }
                        NativeLayout(modifier = Modifier.fillMaxWidth().height(220.dp), hasSider = true, bordered = true) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutSider(
                                    width = 240.dp,
                                    collapsedWidth = 120.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Transform,
                                    showTrigger = NativeLayoutSiderTrigger.Bar,
                                    bordered = true,
                                ) {
                                    LayoutCenterText("海淀桥")
                                }
                                NativeLayoutContent { LayoutCenterText("平山道") }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "折叠侧边栏的位置（collapse-right）",
                    description = "侧边栏放在右侧，分别演示 width 与 transform 模式。",
                    code = { """
                        NativeLayout(hasSider = true, siderPlacement = NativeLayoutSiderPosition.Right) {
                            NativeLayoutContent { Text("内容") }
                        }
                        NativeLayoutSider(position = NativeLayoutSiderPosition.Right, showTrigger = NativeLayoutSiderTrigger.ArrowCircle) {
                            Text("右侧边栏")
                        }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeLayout(
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            hasSider = true,
                            siderPlacement = NativeLayoutSiderPosition.Right,
                            bordered = true,
                        ) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutContent(modifier = Modifier.weight(1f)) { LayoutCenterText("平山道") }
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
                                    LayoutLongTextColumn("海淀桥", 5)
                                }
                            }
                        }
                        NativeLayout(
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            hasSider = true,
                            siderPlacement = NativeLayoutSiderPosition.Right,
                            bordered = true,
                        ) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutContent(modifier = Modifier.weight(1f)) { LayoutCenterText("平山道") }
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
                                    LayoutCenterText("海淀桥")
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "反转（inverted）",
                    description = "header / sider / footer 可统一反转风格。",
                    code = { """
                        NativeSwitch(value = inverted, onValueChange = { inverted = it as Boolean })
                        NativeLayoutHeader(inverted = inverted) { Text("Header") }
                        NativeLayoutSider(inverted = inverted) { Text("Sider") }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            value = inverted,
                            onValueChange = { inverted = it as Boolean },
                        )
                        Text("inverted", color = palette.textMuted, fontSize = 12.sp)
                    }
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(300.dp), bordered = true) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutHeader(inverted = inverted, bordered = true) {
                                LayoutCenterText("Header Header Header", inverted)
                            }
                            Row(modifier = Modifier.weight(1f)) {
                                NativeLayoutSider(
                                    width = 220.dp,
                                    inverted = inverted,
                                    bordered = true,
                                    showTrigger = NativeLayoutSiderTrigger.Bar,
                                ) {
                                    LayoutLongTextColumn("Menu Item", 7, inverted)
                                }
                                NativeLayoutContent {
                                    LayoutCenterText("Content", inverted = false)
                                }
                            }
                            NativeLayoutFooter(inverted = inverted, bordered = true) {
                                LayoutCenterText("Footer Footer Footer", inverted)
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "隐藏侧边栏内容（show-sider-content）",
                    description = "折叠后可选择是否展示侧栏内容。",
                    code = { """
                        NativeLayoutSider(
                            showCollapsedContent = false,
                            showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                        ) { LayoutLongTextColumn("海淀桥", 5) }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeLayout(modifier = Modifier.fillMaxWidth().height(220.dp), hasSider = true, bordered = true) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutSider(
                                    width = 240.dp,
                                    collapsedWidth = 120.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Width,
                                    showCollapsedContent = false,
                                    showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                    bordered = true,
                                ) {
                                    LayoutLongTextColumn("海淀桥", 5)
                                }
                                NativeLayoutContent { LayoutCenterText("平山道") }
                            }
                        }
                        NativeLayout(modifier = Modifier.fillMaxWidth().height(220.dp), hasSider = true, bordered = true) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NativeLayoutSider(
                                    width = 240.dp,
                                    collapsedWidth = 120.dp,
                                    collapseMode = NativeLayoutSiderCollapseMode.Transform,
                                    showCollapsedContent = true,
                                    showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                                    bordered = true,
                                ) {
                                    LayoutCollapsedSiderContent()
                                }
                                NativeLayoutContent { LayoutCenterText("平山道") }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "滚动到（scroll-to）",
                    description = "按钮触发边栏与内容区滚动到指定位置。",
                    code = { """
                        val siderController = rememberNativeLayoutScrollController()
                        val contentController = rememberNativeLayoutScrollController()
                        siderController.scrollTo(120)
                        contentController.scrollTo(120)
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "边栏滚到 120px",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { scrollSiderController.scrollTo(120) },
                        )
                        NativeButton(
                            text = "内容滚到 120px",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { scrollContentController.scrollTo(120) },
                        )
                    }
                    NativeLayout(modifier = Modifier.fillMaxWidth().height(360.dp), bordered = true) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            NativeLayoutHeader(height = 64.dp, bordered = true) { LayoutCenterText("颐和园路") }
                            Row(modifier = Modifier.weight(1f)) {
                                NativeLayoutSider(
                                    width = 220.dp,
                                    bordered = true,
                                    scrollable = true,
                                    controller = scrollSiderController,
                                ) {
                                    LayoutLongTextColumn("海淀桥", 12)
                                }
                                NativeLayoutContent(
                                    scrollable = true,
                                    controller = scrollContentController,
                                ) {
                                    LayoutLongTextColumn("平山道", 12)
                                }
                            }
                            NativeLayoutFooter(height = 64.dp, bordered = true) { LayoutCenterText("成府路") }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "增强：可拖拽侧栏（resizable）",
                    description = "拖动侧栏边缘调整宽度，双击边缘恢复默认宽度。",
                    code = { """
                        NativeLayoutSider(
                            width = resizableSiderWidth,
                            minWidth = 160.dp,
                            maxWidth = 360.dp,
                            resizable = true,
                            onUpdateWidth = { resizableSiderWidth = it },
                        ) { LayoutLongTextColumn("可拖拽边栏", 8) }
                    """.trimIndent() },
                ) {
                    Text(
                        text = "当前宽度：${resizableSiderWidth.value.toInt()}dp（拖动侧栏边缘或双击边缘重置）",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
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
                                LayoutCenterText("内容区（观察侧栏宽度变化）")
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "增强：断点自动折叠（breakpoint）",
                    description = "当容器宽度小于断点时自动折叠，大于断点时自动展开。",
                    code = { """
                        NativeLayoutSider(
                            breakpointWidth = 760.dp,
                            defaultCollapsed = false,
                        ) { LayoutBreakpointSiderContent() }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "窄容器",
                            size = NativeSize.Small,
                            level = if (breakpointPreviewWidth == 640) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { breakpointPreviewWidth = 640 },
                        )
                        NativeButton(
                            text = "宽容器",
                            size = NativeSize.Small,
                            level = if (breakpointPreviewWidth == 960) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { breakpointPreviewWidth = 960 },
                        )
                        Text(
                            text = "容器宽度：${breakpointPreviewWidth}dp，断点：520dp",
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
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
                                    LayoutCenterText("当容器变窄时自动折叠")
                                }
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "增强：滚动条模式（scrollbar-mode）",
                    description = "支持 Custom / Hidden / Native 三种滚动条策略。",
                    code = { """
                        NativeLayoutContent(
                            scrollable = true,
                            scrollbarMode = scrollbarMode,
                        ) { LayoutLongTextColumn("内容滚动", 10) }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "Custom",
                            size = NativeSize.Small,
                            level = if (scrollbarMode == NativeLayoutScrollbarMode.Custom) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { scrollbarMode = NativeLayoutScrollbarMode.Custom },
                        )
                        NativeButton(
                            text = "Hidden",
                            size = NativeSize.Small,
                            level = if (scrollbarMode == NativeLayoutScrollbarMode.Hidden) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { scrollbarMode = NativeLayoutScrollbarMode.Hidden },
                        )
                        NativeButton(
                            text = "Native",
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
                    title = "增强：统一状态管理（layout-state）",
                    description = "通过 NativeLayoutState 统一管理折叠状态与滚动位置。",
                    code = { """
                        val state = rememberNativeLayoutState()
                        NativeLayoutSider(state = state, stateKey = "demo-sider") { LayoutLongTextColumn("状态边栏", 8) }
                        NativeLayoutContent(state = state, stateKey = "demo-content") { LayoutLongTextColumn("状态内容", 12) }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "滚动内容到 140px",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = {
                                unifiedState.setScroll("demo-content", 140)
                            },
                        )
                    }
                    Text(
                        text = "siderCollapsed=${unifiedState.collapsedOf("demo-sider")} | contentScroll=${unifiedState.scrollOf("demo-content")}",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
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
                    title = "P1：自定义触发器插槽（trigger-slot）",
                    description = "支持自定义触发器内容，仍保留内置触发交互语义。",
                    code = { """
                        NativeLayoutSider(
                            showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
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
                                LayoutCenterText("自定义 trigger 已生效")
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "P1：折叠动效参数（animation）",
                    description = "可外置折叠动画时长，用于匹配整站动效节奏。",
                    code = { """
                        NativeLayoutSider(
                            animationDurationMs = animationDuration,
                        ) { LayoutLongTextColumn("动画侧栏", 6) }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "更快 120ms",
                            size = NativeSize.Small,
                            level = if (animationDuration == 120) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { animationDuration = 120 },
                        )
                        NativeButton(
                            text = "默认 220ms",
                            size = NativeSize.Small,
                            level = if (animationDuration == 220) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { animationDuration = 220 },
                        )
                        NativeButton(
                            text = "更慢 380ms",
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
                                LayoutCenterText("当前动画时长：${animationDuration}ms")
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
            DocApiRow("hasSider", "Boolean", "false", "布局中包含 Sider 时需显式设为 true"),
            DocApiRow("siderPlacement", "NativeLayoutSiderPosition", "Left", "侧栏位置（Left/Right）"),
            DocApiRow("position", "NativeLayoutPosition", "Static", "定位模式（Static/Absolute）"),
            DocApiRow("embedded", "Boolean", "false", "嵌入式背景效果"),
            DocApiRow("inverted", "Boolean", "false", "反转背景"),
            DocApiRow("bordered", "Boolean", "true", "容器边框"),
            DocApiRow("scrollable", "Boolean", "false", "容器可滚动"),
            DocApiRow("scrollbarMode", "NativeLayoutScrollbarMode", "Custom", "滚动条模式（Native/Custom/Hidden）"),
            DocApiRow("controller", "NativeLayoutScrollController?", "null", "滚动控制器"),
            DocApiRow("state", "NativeLayoutState?", "null", "统一状态容器"),
            DocApiRow("stateKey", "String", "\"layout\"", "状态读写键"),
            DocApiRow("onScroll", "((Int) -> Unit)?", "null", "滚动位置回调"),
        ),
    )

    DocApiSection(
        title = "NativeLayoutSider API",
        rows = listOf(
            DocApiRow("width", "Dp", "220.dp", "展开宽度"),
            DocApiRow("minWidth/maxWidth", "Dp", "140.dp/420.dp", "可拖拽宽度范围"),
            DocApiRow("collapsedWidth", "Dp", "64.dp", "折叠宽度"),
            DocApiRow("collapseMode", "NativeLayoutSiderCollapseMode", "Transform", "折叠模式（Transform/Width）"),
            DocApiRow("animationDurationMs", "Int?", "null", "折叠动画时长（毫秒）"),
            DocApiRow("animationEasing", "Easing", "NativeLayoutEasing", "折叠动画缓动函数"),
            DocApiRow("collapsed/defaultCollapsed", "Boolean?/Boolean", "null/false", "受控/非受控折叠"),
            DocApiRow("breakpointWidth", "Dp?", "null", "断点自动折叠阈值"),
            DocApiRow("resizable", "Boolean", "false", "是否允许拖拽调整宽度"),
            DocApiRow("showTrigger", "NativeLayoutSiderTrigger", "None", "触发器样式（None/Bar/ArrowCircle）"),
            DocApiRow("triggerContent", "@Composable BoxScope.(Boolean) -> Unit", "null", "自定义触发器内容插槽"),
            DocApiRow("showCollapsedContent", "Boolean", "true", "折叠后是否保留内容"),
            DocApiRow("position", "NativeLayoutSiderPosition", "Left", "侧栏位置"),
            DocApiRow("scrollable", "Boolean", "false", "侧栏可滚动"),
            DocApiRow("scrollbarMode", "NativeLayoutScrollbarMode", "Custom", "滚动条模式（Native/Custom/Hidden）"),
            DocApiRow("controller", "NativeLayoutScrollController?", "null", "侧栏滚动控制器"),
            DocApiRow("state", "NativeLayoutState?", "null", "统一状态容器"),
            DocApiRow("stateKey", "String", "\"sider\"", "状态读写键"),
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
        title = "NativeLayoutState API",
        rows = listOf(
            DocApiRow("collapsedOf(key)", "(String) -> Boolean?", "-", "读取折叠状态"),
            DocApiRow("scrollOf(key)", "(String) -> Int", "-", "读取滚动位置"),
            DocApiRow("setCollapsed(key, value)", "(String, Boolean) -> Unit", "-", "主动更新折叠状态"),
            DocApiRow("setScroll(key, value)", "(String, Int) -> Unit", "-", "主动更新滚动位置"),
            DocApiRow("rememberNativeLayoutState()", "() -> NativeLayoutState", "-", "创建并记忆状态容器"),
        ),
    )

    DocSummarySection(
        summary = "Layout 页已按 Naive UI 官方示例顺序与语义完成重排，并保留 Compose Desktop 场景下的可操作交互。",
        highlights = listOf(
            "单列示例卡片 + 官方同名用法（11 个示例）已对齐。",
            "新增 Compose 增强能力：可拖拽侧栏、断点自动折叠、滚动条模式切换、统一状态管理。",
            "继续补齐 P1/P2：触发器插槽化、折叠动效参数外置、触发器与拖拽柄键盘可访问。",
            "基础用法改成高对比灰阶结构块，布局关系更清晰。",
            "折叠、反转、滚动到、绝对定位都可直接验证真实行为。",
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
        Text("BP", color = palette.text, fontWeight = FontWeight.Bold)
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
private fun LayoutLevelBlock(text: String, alpha: Float) {
    val palette = NativeThemeDefaults.palette
    val bg = if (palette.isDark) {
        Color.White.copy(alpha = (alpha * 0.42f).coerceIn(0.06f, 0.36f))
    } else {
        palette.textMuted.copy(alpha = alpha)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text = text, color = palette.text, fontWeight = FontWeight.Medium)
    }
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
        Text(
            text = text,
            color = if (inverted) palette.text else palette.textMuted,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
            Text(
                text = text,
                color = if (inverted) palette.text else palette.textMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

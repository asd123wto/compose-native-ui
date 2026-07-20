package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.LocalNativeAdaptiveInfo
import xyz.labmem.compose.nativeui.core.NativeBreakpoint
import xyz.labmem.compose.nativeui.theme.*

private const val AnchorHrefDemos = "Demos"
private const val AnchorHrefBasic = "basic.vue"
private const val AnchorHrefIgnoreGap = "ignore-gap.vue"
private const val AnchorHrefAffix = "affix.vue"
private const val AnchorHrefScrollTo = "scrollto.vue"
private const val AnchorHrefApi = "API"

private fun anchorDemoTitleKey(id: String): String = "demo.anchor.demos.$id.title"

private fun anchorDemoDescriptionKey(id: String): String = "demo.anchor.demos.$id.description"

private fun anchorApiSectionKey(id: String): String = "demo.anchor.apiSections.$id"

@Composable
private fun anchorMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.anchor.$key", fallback = fallback)
}

private fun anchorApiRow(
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
    descriptionKey = "demo.anchor.api.$section.$key",
)

private data class AnchorDemoLabels(
    val demos: String,
    val basic: String,
    val ignoreGap: String,
    val affix: String,
    val scrollTo: String,
    val api: String,
)

@Composable
private fun anchorDemoLabels(): AnchorDemoLabels = AnchorDemoLabels(
    demos = anchorMessage("samples.demos", "演示"),
    basic = anchorMessage("samples.basic", "基础用法"),
    ignoreGap = anchorMessage("samples.ignoreGap", "忽略间隔"),
    affix = anchorMessage("samples.affix", "固定"),
    scrollTo = anchorMessage("samples.scrollTo", "滚动到"),
    api = anchorMessage("samples.api", "API"),
)

@Composable
fun AnchorPageAdvanced(pageScrollState: ScrollState? = null) {
    val fallbackScrollState = rememberScrollState()
    val resolvedPageScrollState = pageScrollState ?: fallbackScrollState
    val basicAnchorState = rememberNativeAnchorState(resolvedPageScrollState)
    val ignoreGapAnchorState = rememberNativeAnchorState(resolvedPageScrollState)
    val gapAnchorState = rememberNativeAnchorState(resolvedPageScrollState)
    val affixAnchorState = rememberNativeAnchorState(resolvedPageScrollState)
    val scrollToAnchorState = rememberNativeAnchorState(resolvedPageScrollState)
    val documentAnchorState = LocalDocPageAnchorState.current
    // Naive 通过浏览器 :target 改变 demo 卡片边框；Compose 用最近一次 AnchorLink 点击目标模拟这个状态。
    var pageTargetedHref by remember { mutableStateOf<String?>(null) }
    AnchorTargetedHrefCollector(basicAnchorState) { pageTargetedHref = it }
    AnchorTargetedHrefCollector(ignoreGapAnchorState) { pageTargetedHref = it }
    AnchorTargetedHrefCollector(gapAnchorState) { pageTargetedHref = it }
    AnchorTargetedHrefCollector(affixAnchorState) { pageTargetedHref = it }
    AnchorTargetedHrefCollector(scrollToAnchorState) { pageTargetedHref = it }

    NativeAnchorHost(
        state = basicAnchorState,
        additionalStates = listOfNotNull(
            ignoreGapAnchorState,
            gapAnchorState,
            affixAnchorState,
            scrollToAnchorState,
            documentAnchorState,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DocPageHeader(
                title = "侧边导航 Anchor",
                subtitle = "你永远的指路明灯。",
            )

            NativeAnchorTarget(AnchorHrefDemos, modifier = Modifier.fillMaxWidth()) {
                DocSection(title = "演示") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        anchorCard("basic", "基础用法", "通过 showRail 和 showBackground 控制轨道与活动背景。", anchorBasicCode()) {
                            AnchorBasicDemo(state = basicAnchorState)
                        }.AnchorTargetCard(AnchorHrefBasic, pageTargetedHref)
                        anchorCard("ignoreGap", "忽略间隔", "ignoreGap 会让锚点在目标区域间隔中仍停留在刚刚经过的 href。", anchorIgnoreGapCode()) {
                            AnchorIgnoreGapDemo(
                                ignoreGapState = ignoreGapAnchorState,
                                normalState = gapAnchorState,
                            )
                        }.AnchorTargetCard(AnchorHrefIgnoreGap, pageTargetedHref)
                        anchorCard("affix", "固定", "在固定模式下，Anchor 也接受和 Affix 一样的 top、triggerTop 等参数。", anchorAffixCode()) {
                            AnchorAffixDemo(state = affixAnchorState)
                        }.AnchorTargetCard(AnchorHrefAffix, pageTargetedHref)
                        anchorCard("scrollTo", "滚动到", "通过 controller.scrollTo(href) 手动触发滚动到指定位置。", anchorScrollToCode()) {
                            AnchorScrollToDemo(state = scrollToAnchorState)
                        }.AnchorTargetCard(AnchorHrefScrollTo, pageTargetedHref)
                        anchorCard("block", "块状与内部滚动", "type = Block 会使用块状活动背景；internalScrollable 适合高度受限的目录。", anchorBlockCode()) {
                            AnchorBlockDemo()
                        }.DocAnchorCard()
                        anchorCard("controlled", "受控导航", "activeHref 和 onNavigate 可以把 Anchor 接到 LazyListState 或其他外部定位容器。", anchorControlledCode()) {
                            AnchorControlledDemo()
                        }.DocAnchorCard()
                        anchorCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.anchor 覆盖轨道、文字和活动背景。", anchorThemeCode()) {
                            AnchorThemeDemo()
                        }.DocAnchorCard()
                    }
                }
            }

            NativeAnchorTarget(AnchorHrefApi, modifier = Modifier.fillMaxWidth()) {
                DocApiSection(
                    title = "Anchor Props",
                    titleKey = anchorApiSectionKey("props"),
                    rows = listOf(
                        anchorApiRow("props", "state", "state", "NativeAnchorState", "-", "锚点状态，持有滚动目标 ScrollState、目标位置、当前 activeHref 和点击目标 targetedHref。"),
                        anchorApiRow("props", "controlledActiveHref", "activeHref", "String?", "null", "受控重载的当前 href；适用于 LazyListState、分页容器或外部拥有定位逻辑的目录。"),
                        anchorApiRow("props", "onNavigate", "onNavigate", "(String) -> Unit", "-", "受控重载的导航回调，接收规范化后的 #id，由调用方完成实际定位。"),
                        anchorApiRow("props", "type", "type", "NativeAnchorType", "Rail", "Anchor 风格：Rail / Block，对应 Naive 的 rail / block。"),
                        anchorApiRow("props", "showRail", "showRail", "Boolean", "true", "是否展示侧边轨道；Block 类型会忽略轨道。"),
                        anchorApiRow("props", "showBackground", "showBackground", "Boolean", "true", "Rail 类型下是否展示 active link 背景。"),
                        anchorApiRow("props", "bound", "bound", "Dp", "12.dp", "滚动时元素开始触发 Anchor active 的偏移距离。"),
                        anchorApiRow("props", "ignoreGap", "ignoreGap", "Boolean", "false", "是否忽略目标之间的空白间隔，停留在刚刚经过的 href。"),
                        anchorApiRow("props", "internalScrollable", "internalScrollable", "Boolean", "false", "是否让 Anchor 自身使用 NativeScrollbar 滚动，配合 maxHeight 使用。"),
                        anchorApiRow("props", "maxHeight", "maxHeight", "Dp?", "null", "Compose 扩展：限制 Anchor 自身最大高度，对应 Naive 常见的 max-height + internal-scrollable 用法。"),
                        anchorApiRow("props", "affix", "affix", "Boolean", "false", "是否按 Affix 固定展示；为 true 时会使用同一个 state.scrollState。"),
                        anchorApiRow("props", "topBottom", "top / bottom", "Dp?", "null", "Affix 固定后的顶部或底部偏移，语义同 NativeAffix。"),
                        anchorApiRow("props", "triggerTopBottom", "triggerTop / triggerBottom", "Dp?", "null", "Affix 触发顶部或底部固定时的距离，语义同 NativeAffix。"),
                        anchorApiRow("props", "position", "position", "NativeAffixPosition", "Fixed", "Affix 定位方式：Fixed / Absolute。"),
                        anchorApiRow("props", "controller", "controller", "NativeAnchorController?", "null", "命令式控制器，提供 scrollTo(href)。"),
                        anchorApiRow("props", "links", "links", "List<NativeAnchorLinkSpec>", "-", "列表式链接数据入口；也可以使用 NativeAnchor { link(...) } DSL。"),
                        anchorApiRow("props", "style", "style", "NativeAnchorStyle", "NativeAnchorStyle()", "按 root、rail、indicator、background、link 公开 part 和 active 状态解析局部 Modifier。"),
                        anchorApiRow("props", "interactions", "interactions", "NativeAnchorInteractions", "NativeAnchorInteractions()", "按规范化 href 为 link 解析语义交互；滚动和 targetedHref 更新先执行。"),
                        anchorApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
                    ),
                )
            }

            DocApiSection(
                title = "AnchorLink / Target",
                titleKey = anchorApiSectionKey("linkTarget"),
                rows = listOf(
                        anchorApiRow("linkTarget", "title", "title", "String?", "null", "锚点标题，对应 Naive AnchorLink title。"),
                        anchorApiRow("linkTarget", "href", "href", "String", "-", "锚点链接，推荐使用 #id；不带 # 时会自动规范化。"),
                        anchorApiRow("linkTarget", "key", "key", "Any?", "null", "动态增删或重排链接时使用的稳定 identity；唯一 href 可自动作为 key，重复 href 会退回位置 identity。"),
                        anchorApiRow("linkTarget", "titleContent", "titleContent", "@Composable () -> Unit", "null", "标题 slot，对应 Naive AnchorLink title slot。"),
                        anchorApiRow("linkTarget", "children", "children", "List<NativeAnchorLinkSpec>", "emptyList()", "嵌套链接，对应 AnchorLink default slot。"),
                        anchorApiRow("linkTarget", "viewport", "NativeAnchorViewport", "@Composable", "-", "推荐滚动容器；内部使用 NativeScrollbar，支持 xScrollable、trigger、contentPadding，并向 NativeAnchorTarget 提供滚动状态。"),
                        anchorApiRow("linkTarget", "host", "NativeAnchorHost", "@Composable", "-", "把 Anchor 接到已有 NativeScrollbar 内容上；additionalStates 可让多个 AnchorState 共享同一批目标。"),
                        anchorApiRow("linkTarget", "target", "NativeAnchorTarget(id)", "@Composable", "-", "目标注册点；id 与 href 对应，用于 active 计算和 scrollTo。"),
                        anchorApiRow("linkTarget", "state", "rememberNativeAnchorState(scrollState)", "NativeAnchorState", "-", "创建 Anchor 状态；scrollState 要与滚动容器一致。"),
                        anchorApiRow("linkTarget", "controller", "rememberNativeAnchorController()", "NativeAnchorController", "-", "创建命令式控制器；一个 controller 同时只应绑定一个 NativeAnchor。"),
                ),
            )

            DocApiSection(
                title = "Methods / Theme / Differences",
                titleKey = anchorApiSectionKey("usage"),
                rows = listOf(
                    anchorApiRow("usage", "scrollTo", "controller.scrollTo(href)", "(String) -> Unit", "-", "手动滚动到指定 href，对应 Naive AnchorInst.scrollTo。"),
                    anchorApiRow("usage", "tokens", "NativeComponentThemeOverrides.anchor", "((NativeAnchorTokens) -> NativeAnchorTokens)?", "null", "可覆盖轨道色、active 背景、文字色、字号、padding、圆角等 token。"),
                    anchorApiRow("usage", "activeHref", "state.activeHref", "String?", "null", "当前滚动选中的 href；滚动会更新它，用于锚点条和 active 背景。"),
                        anchorApiRow("usage", "targetedHref", "state.targetedHref", "String?", "null", "最近一次 AnchorLink 点击目标；用于模拟浏览器 :target，滚动和 controller.scrollTo 不会更新它。"),
                        anchorApiRow("usage", "sharedScrollState", "ScrollState ownership", "ScrollState", "-", "NativeAnchorState 与 NativeScrollbar 必须持有同一个 ScrollState，否则 active 与 scrollTo 会观察不同容器。"),
                        anchorApiRow("usage", "hrefRules", "href / id", "String", "-", "只接受 id 或单一 #id；空白、单独 #、多个 # 会被忽略，目标 id 应保持唯一。"),
                        anchorApiRow("usage", "commandOrdering", "scrollTo ordering", "last command wins", "-", "连续调用 scrollTo 时以最后一次命令为准，旧动画结束不会覆盖新命令的 active lock。"),
                        anchorApiRow("usage", "physicalPixels", "scroll coordinates", "Int / Float px", "-", "ScrollState.value、maxValue 和目标内部坐标使用物理像素；公开 bound 仍使用 Dp。"),
                        anchorApiRow("usage", "performance", "scroll performance", "snapshotFlow + layout/draw", "-", "目标仅在布局变化时登记绝对位置；滚动时线性解析 active，轨道动画在 layout/draw 阶段读取，避免整棵 Anchor 每帧重组。"),
                        anchorApiRow("usage", "platforms", "Desktop / Android / Web", "platform behavior", "-", "三端共享滚动算法；Desktop/Web 鼠标支持 hover，Android 与触屏 Web 只保留按压/点击，Web 不同步浏览器 hash。"),
                        anchorApiRow("usage", "affixProps", "Affix props", "top / triggerTop / position", "-", "affix=true 时复用 NativeAffix 语义；Compose 侧使用 state.scrollState，不接收 DOM listen-to。"),
                    anchorApiRow("usage", "offsetTarget", "offset-target / listen-to", "-", "-", "Naive 的 DOM selector、HTMLElement、Document、Window 在 Compose 中由 NativeAnchorState + NativeAnchorHost / NativeAnchorViewport 替代。"),
                    anchorApiRow("usage", "hash", "browser hash", "-", "-", "Compose Desktop 没有浏览器 hash 与 document.getElementById；必须用 NativeAnchorTarget 显式注册目标。"),
                    anchorApiRow("usage", "events", "Controlled navigation", "activeHref + onNavigate", "-", "ScrollState 模式从 NativeAnchorState 派生 active；受控模式通过 onNavigate 把点击交给外部容器。"),
                ),
            )
        }
    }
}

private fun anchorCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = anchorDemoTitleKey(id),
    descriptionKey = anchorDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun AnchorTargetedHrefCollector(
    state: NativeAnchorState,
    onTargetedHref: (String) -> Unit,
) {
    LaunchedEffect(state) {
        snapshotFlow { state.targetedHref }.collect { href ->
            if (href != null) {
                onTargetedHref(href)
            }
        }
    }
}

@Composable
private fun DocDemoCardSpec.DocAnchorCard() {
    DocDemoCard(this)
}

@Composable
private fun DocDemoCardSpec.AnchorTargetCard(id: String, targetedHref: String?) {
    val targeted = targetedHref == anchorDocNormalizeHref(id)
    NativeAnchorTarget(id, modifier = Modifier.fillMaxWidth()) {
        DocDemoCard(this@AnchorTargetCard, targeted = targeted)
    }
}

private fun anchorDocNormalizeHref(href: String): String {
    val trimmed = href.trim()
    return if (trimmed.startsWith("#")) trimmed else "#$trimmed"
}

@Composable
private fun AnchorBasicDemo(state: NativeAnchorState) {
    val labels = anchorDemoLabels()
    var showRail by remember { mutableStateOf(true) }
    var showBackground by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeSpace(align = NativeSpaceAlign.Center) {
            NativeSwitch(value = showRail, onValueChange = { showRail = it == true })
            Text(anchorMessage("controls.showRail", "展示轨道"))
            NativeSwitch(value = showBackground, onValueChange = { showBackground = it == true })
            Text(anchorMessage("controls.showBackground", "展示背景"))
        }
        NativeAnchor(
            state = state,
            showRail = showRail,
            showBackground = showBackground,
            modifier = Modifier.fillMaxWidth(),
        ) {
            anchorDemoLinks(labels)
        }
    }
}

@Composable
private fun AnchorIgnoreGapDemo(
    ignoreGapState: NativeAnchorState,
    normalState: NativeAnchorState,
) {
    val labels = anchorDemoLabels()
    val compact = LocalNativeAdaptiveInfo.current.breakpoint == NativeBreakpoint.Compact
    if (compact) {
        Row(
            modifier = Modifier.fillMaxWidth().height(200.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AnchorIgnoreGapItem(
                state = ignoreGapState,
                ignoreGap = true,
                label = anchorMessage("samples.ignoreGapOn", "ignoreGap = true"),
                labels = labels,
                modifier = Modifier.weight(1f),
            )
            AnchorIgnoreGapItem(
                state = normalState,
                ignoreGap = false,
                label = anchorMessage("samples.ignoreGapOff", "ignoreGap = false"),
                labels = labels,
                modifier = Modifier.weight(1f),
            )
        }
        return
    }
    NativeGrid(cols = 4, xGap = 12.dp, modifier = Modifier.fillMaxWidth().height(200.dp)) {
        NativeGridItem { Box(Modifier.fillMaxSize()) }
        NativeGridItem { Box(Modifier.fillMaxSize()) }
        NativeGridItem {
            AnchorIgnoreGapItem(
                state = ignoreGapState,
                ignoreGap = true,
                label = anchorMessage("samples.ignoreGapOn", "ignoreGap = true"),
                labels = labels,
                modifier = Modifier.fillMaxSize(),
            )
        }
        NativeGridItem {
            AnchorIgnoreGapItem(
                state = normalState,
                ignoreGap = false,
                label = anchorMessage("samples.ignoreGapOff", "ignoreGap = false"),
                labels = labels,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun AnchorIgnoreGapItem(
    state: NativeAnchorState,
    ignoreGap: Boolean,
    label: String,
    labels: AnchorDemoLabels,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Text(text = label, color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            NativeAnchor(
                state = state,
                affix = true,
                triggerTop = 24.dp,
                top = 88.dp,
                ignoreGap = ignoreGap,
                modifier = Modifier.align(Alignment.TopEnd).widthIn(max = 160.dp).fillMaxWidth(),
            ) {
                link(labels.demos, "#$AnchorHrefDemos") {
                    link(labels.ignoreGap, "#$AnchorHrefIgnoreGap")
                    link(labels.affix, "#$AnchorHrefAffix")
                    link(labels.scrollTo, "#$AnchorHrefScrollTo")
                }
                link(labels.api, "#$AnchorHrefApi")
            }
        }
    }
}

@Composable
private fun AnchorAffixDemo(state: NativeAnchorState) {
    val labels = anchorDemoLabels()
    AnchorAffixStage(state = state, labels = labels)
}

@Composable
private fun AnchorScrollToDemo(state: NativeAnchorState) {
    val labels = anchorDemoLabels()
    val controller = rememberNativeAnchorController()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
        ) {
            NativeAnchor(
                state = state,
                controller = controller,
                affix = true,
                triggerTop = 24.dp,
                top = 88.dp,
                bound = 24.dp,
                modifier = Modifier.align(Alignment.TopEnd).widthIn(max = 200.dp).fillMaxWidth(),
            ) {
                anchorDemoLinks(labels)
            }
        }
        NativeSpace(
            align = NativeSpaceAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            NativeButton(text = labels.basic) { controller.scrollTo("#$AnchorHrefBasic") }
            NativeButton(text = labels.affix) { controller.scrollTo("#$AnchorHrefAffix") }
        }
    }
}

@Composable
private fun AnchorBlockDemo() {
    val labels = anchorDemoLabels()
    val extraOne = anchorMessage("samples.extraOne", "非常长的 TOC")
    val extraTwo = anchorMessage("samples.extraTwo", "长到放不下")
    val extraThree = anchorMessage("samples.extraThree", "更多内容")
    val state = rememberNativeAnchorState(rememberScrollState())
    AnchorScrollStage(
        state = state,
        anchorWidth = 190.dp,
        anchor = {
            NativeAnchor(
                state = state,
                type = NativeAnchorType.Block,
                internalScrollable = true,
                maxHeight = 120.dp,
            ) {
                anchorDemoLinks(labels)
                link(extraOne, "#extra-one")
                link(extraTwo, "#extra-two")
                link(extraThree, "#extra-three")
            }
        },
    ) {
        AnchorDemoDocument(labels)
        NativeAnchorTarget("extra-one") { AnchorTargetBlock(extraOne) }
        NativeAnchorTarget("extra-two") { AnchorTargetBlock(extraTwo) }
        NativeAnchorTarget("extra-three") { AnchorTargetBlock(extraThree) }
    }
}

@Composable
private fun AnchorControlledDemo() {
    val labels = anchorDemoLabels()
    var activeHref by remember { mutableStateOf("#$AnchorHrefDemos") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeAnchor(
            activeHref = activeHref,
            onNavigate = { activeHref = it },
            modifier = Modifier.fillMaxWidth(),
        ) {
            link(labels.demos, "#$AnchorHrefDemos")
            link(labels.basic, "#$AnchorHrefBasic")
            link(labels.api, "#$AnchorHrefApi")
        }
        Text("${anchorMessage("samples.controlledActive", "当前项：")} $activeHref")
    }
}

@Composable
private fun AnchorThemeDemo() {
    val labels = anchorDemoLabels()
    val state = rememberNativeAnchorState(rememberScrollState())
    val palette = NativeThemeDefaults.palette
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    anchor = { tokens ->
                        tokens.copy(
                            railColorActive = palette.success,
                            linkColor = palette.success.copy(alpha = 0.16f),
                            linkTextColorHover = palette.success,
                            linkTextColorPressed = palette.success,
                            linkTextColorActive = palette.success,
                            activeBackgroundRadius = 8.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        AnchorScrollStage(
            state = state,
            anchor = {
                NativeAnchor(state = state) {
                    anchorDemoLinks(labels)
                }
            },
        ) {
            AnchorDemoDocument(labels)
        }
    }
}

private fun NativeAnchorScope.anchorDemoLinks(labels: AnchorDemoLabels) {
    link(labels.demos, "#$AnchorHrefDemos") {
        link(labels.basic, "#$AnchorHrefBasic")
        link(labels.ignoreGap, "#$AnchorHrefIgnoreGap")
        link(labels.affix, "#$AnchorHrefAffix")
        link(labels.scrollTo, "#$AnchorHrefScrollTo")
    }
    link(labels.api, "#$AnchorHrefApi")
}

@Composable
private fun AnchorScrollStage(
    state: NativeAnchorState,
    height: androidx.compose.ui.unit.Dp = 280.dp,
    anchorWidth: androidx.compose.ui.unit.Dp = 170.dp,
    anchor: @Composable BoxScope.() -> Unit,
    document: @Composable ColumnScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(4.dp)
    val compact = LocalNativeAdaptiveInfo.current.breakpoint == NativeBreakpoint.Compact
    if (compact) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.cardAlt, shape)
                .border(1.dp, palette.border, shape)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .background(palette.card, shape)
                    .border(1.dp, palette.border, shape),
            ) {
                NativeAnchorViewport(
                    state = state,
                    modifier = Modifier.matchParentSize(),
                    trigger = NativeScrollbarTrigger.None,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        content = document,
                    )
                }
            }
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                content = anchor,
            )
        }
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(palette.cardAlt, shape)
            .border(1.dp, palette.border, shape)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(palette.card, shape)
                .border(1.dp, palette.border, shape),
        ) {
            NativeAnchorViewport(
                state = state,
                modifier = Modifier.matchParentSize(),
                trigger = NativeScrollbarTrigger.None,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    content = document,
                )
            }
        }
        Box(
            modifier = Modifier
                .width(anchorWidth)
                .fillMaxHeight()
                .padding(top = 4.dp),
            content = anchor,
        )
    }
}

@Composable
private fun AnchorAffixStage(state: NativeAnchorState, labels: AnchorDemoLabels) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
    ) {
        NativeAnchor(
            state = state,
            affix = true,
            triggerTop = 24.dp,
            top = 88.dp,
            bound = 24.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            anchorDemoLinks(labels)
        }
    }
}

@Composable
private fun AnchorDemoDocument(labels: AnchorDemoLabels, compact: Boolean = false) {
    NativeAnchorTarget(AnchorHrefDemos) { AnchorTargetBlock(labels.demos, compact) }
    NativeAnchorTarget(AnchorHrefBasic) { AnchorTargetBlock(labels.basic, compact) }
    NativeAnchorTarget(AnchorHrefIgnoreGap) { AnchorTargetBlock(labels.ignoreGap, compact) }
    NativeAnchorTarget(AnchorHrefAffix) { AnchorTargetBlock(labels.affix, compact) }
    NativeAnchorTarget(AnchorHrefScrollTo) { AnchorTargetBlock(labels.scrollTo, compact) }
    NativeAnchorTarget(AnchorHrefApi) { AnchorTargetBlock(labels.api, compact) }
    Spacer(Modifier.height(if (compact) 160.dp else 220.dp))
}

@Composable
private fun AnchorTargetBlock(title: String, compact: Boolean = false) {
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(4.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 72.dp else 96.dp)
            .background(palette.cardAlt, shape)
            .border(1.dp, palette.border, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(text = title, color = palette.text, fontWeight = FontWeight.Medium)
        Text(
            text = anchorMessage("samples.targetDescription", "滚动容器中的目标区域，Anchor 会根据它的位置计算当前项。"),
            color = palette.textMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
    }
}

private fun anchorBasicCode(): String = """
val pageScrollState = rememberScrollState()
val anchorState = rememberNativeAnchorState(pageScrollState)
var showRail by remember { mutableStateOf(true) }
var showBackground by remember { mutableStateOf(true) }

NativeScrollbar(
    state = rememberNativeScrollbarState(verticalScrollState = pageScrollState)
) {
    NativeAnchorHost(state = anchorState, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            NativeAnchorTarget("Demos") { Text("Demos") }

            NativeSpace {
                NativeSwitch(value = showRail, onValueChange = { showRail = it == true })
                Text("展示轨道")
                NativeSwitch(value = showBackground, onValueChange = { showBackground = it == true })
                Text("展示背景")
            }

            NativeAnchor(
                state = anchorState,
                showRail = showRail,
                showBackground = showBackground,
                modifier = Modifier.fillMaxWidth()
            ) {
                link("Demos", "#Demos") {
                    link("Basic", "#basic.vue")
                    link("Ignore Gap", "#ignore-gap.vue")
                    link("Affix", "#affix.vue")
                    link("Scroll To", "#scrollto.vue")
                }
                link("API", "#API")
            }

            NativeAnchorTarget("basic.vue") { Text("Basic") }
            NativeAnchorTarget("ignore-gap.vue") { Text("Ignore Gap") }
            NativeAnchorTarget("affix.vue") { Text("Affix") }
            NativeAnchorTarget("scrollto.vue") { Text("Scroll To") }
            NativeAnchorTarget("API") { Text("API") }
        }
    }
}
""".trimIndent()

private fun anchorIgnoreGapCode(): String = """
val pageScrollState = rememberScrollState()
val ignoreGapState = rememberNativeAnchorState(pageScrollState)
val normalState = rememberNativeAnchorState(pageScrollState)

NativeScrollbar(
    state = rememberNativeScrollbarState(verticalScrollState = pageScrollState)
) {
    NativeAnchorHost(
        state = ignoreGapState,
        additionalStates = listOf(normalState),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            NativeAnchorTarget("Demos") { Text("Demos") }

            NativeGrid(cols = 4, xGap = 12.dp, modifier = Modifier.fillMaxWidth().height(200.dp)) {
                NativeGridItem { Box(Modifier.fillMaxSize()) }
                NativeGridItem { Box(Modifier.fillMaxSize()) }
                NativeGridItem {
                    Box(Modifier.fillMaxSize()) {
                        NativeAnchor(
                            state = ignoreGapState,
                            affix = true,
                            triggerTop = 24.dp,
                            top = 88.dp,
                            ignoreGap = true,
                            modifier = Modifier.align(Alignment.TopEnd).width(160.dp)
                        ) {
                            link("Demos", "#Demos") {
                                link("Ignore Gap", "#ignore-gap.vue")
                                link("Affix", "#affix.vue")
                                link("Scroll To", "#scrollto.vue")
                            }
                            link("API", "#API")
                        }
                    }
                }
                NativeGridItem {
                    Box(Modifier.fillMaxSize()) {
                        NativeAnchor(
                            state = normalState,
                            affix = true,
                            triggerTop = 24.dp,
                            top = 88.dp,
                            modifier = Modifier.align(Alignment.TopEnd).width(160.dp)
                        ) {
                            link("Demos", "#Demos") {
                                link("Ignore Gap", "#ignore-gap.vue")
                                link("Affix", "#affix.vue")
                                link("Scroll To", "#scrollto.vue")
                            }
                            link("API", "#API")
                        }
                    }
                }
            }

            NativeAnchorTarget("ignore-gap.vue") { Text("Ignore Gap") }
            Spacer(Modifier.height(240.dp))
            NativeAnchorTarget("affix.vue") { Text("Affix") }
            Spacer(Modifier.height(240.dp))
            NativeAnchorTarget("scrollto.vue") { Text("Scroll To") }
            NativeAnchorTarget("API") { Text("API") }
        }
    }
}
""".trimIndent()

private fun anchorAffixCode(): String = """
val pageScrollState = rememberScrollState()
val anchorState = rememberNativeAnchorState(pageScrollState)
val scrollbarState = rememberNativeScrollbarState(
    verticalScrollState = pageScrollState
)

NativeScrollbar(state = scrollbarState) {
    NativeAnchorHost(state = anchorState, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            NativeAnchorTarget("Demos") { Text("Demos") }
            Box(Modifier.fillMaxWidth().height(200.dp)) {
                NativeAnchor(
                    state = anchorState,
                    affix = true,
                    triggerTop = 24.dp,
                    top = 88.dp,
                    bound = 24.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    link("Demos", "#Demos") {
                        link("Affix", "#affix.vue")
                        link("Scroll To", "#scrollto.vue")
                    }
                    link("API", "#API")
                }
            }
            NativeAnchorTarget("API") { Text("API") }
        }
    }
}
""".trimIndent()

private fun anchorScrollToCode(): String = """
val pageScrollState = rememberScrollState()
val anchorState = rememberNativeAnchorState(pageScrollState)
val controller = rememberNativeAnchorController()

NativeScrollbar(
    state = rememberNativeScrollbarState(verticalScrollState = pageScrollState)
) {
    NativeAnchorHost(state = anchorState, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            NativeAnchorTarget("Demos") { Text("Demos") }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                NativeAnchor(
                    state = anchorState,
                    controller = controller,
                    affix = true,
                    triggerTop = 24.dp,
                    top = 88.dp,
                    bound = 24.dp,
                    modifier = Modifier.align(Alignment.TopEnd).widthIn(max = 200.dp).fillMaxWidth()
                ) {
                    link("Demos", "#Demos") {
                        link("Basic", "#basic.vue")
                        link("Affix", "#affix.vue")
                        link("Scroll To", "#scrollto.vue")
                    }
                    link("API", "#API")
                }
            }

            NativeSpace(modifier = Modifier.fillMaxWidth()) {
                NativeButton(text = "Basic") {
                    controller.scrollTo("#basic.vue")
                }
                NativeButton(text = "Affix") {
                    controller.scrollTo("#affix.vue")
                }
            }

            NativeAnchorTarget("basic.vue") { Text("Basic") }
            NativeAnchorTarget("affix.vue") { Text("Affix") }
            NativeAnchorTarget("scrollto.vue") { Text("Scroll To") }
            NativeAnchorTarget("API") { Text("API") }
        }
    }
}
""".trimIndent()

private fun anchorBlockCode(): String = """
val scrollState = rememberScrollState()
val anchorState = rememberNativeAnchorState(scrollState)

Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
    NativeAnchorViewport(
        state = anchorState,
        modifier = Modifier.weight(1f).height(240.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            NativeAnchorTarget("Demos") { Text("Demos") }
            NativeAnchorTarget("basic.vue") { Text("Basic") }
            NativeAnchorTarget("API") { Text("API") }
            Spacer(Modifier.height(160.dp))
        }
    }

    NativeAnchor(
        state = anchorState,
        type = NativeAnchorType.Block,
        internalScrollable = true,
        maxHeight = 120.dp,
        modifier = Modifier.width(160.dp)
    ) {
        link("Demos", "#Demos")
        link("Basic", "#basic.vue")
        link("API", "#API")
    }
}
""".trimIndent()

private fun anchorControlledCode(): String = """
val listState = rememberLazyListState()
val scope = rememberCoroutineScope()
val links = listOf(
    NativeAnchorLinkSpec(title = "Overview", href = "#overview"),
    NativeAnchorLinkSpec(title = "API", href = "#api")
)
val activeHref by remember {
    derivedStateOf { if (listState.firstVisibleItemIndex < 4) "#overview" else "#api" }
}

NativeAnchor(
    activeHref = activeHref,
    onNavigate = { href ->
        scope.launch {
            listState.scrollToItem(if (href == "#api") 4 else 0)
        }
    },
    links = links
)
""".trimIndent()

private fun anchorThemeCode(): String = """
val scrollState = rememberScrollState()
val anchorState = rememberNativeAnchorState(scrollState)

NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                anchor = { tokens ->
                    tokens.copy(
                        railColorActive = Color(0xFF18A058),
                        linkColor = Color(0x2918A058),
                        linkTextColorActive = Color(0xFF18A058)
                    )
                }
            )
        )
    )
) {
    NativeAnchorViewport(
        state = anchorState,
        modifier = Modifier.height(240.dp)
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                NativeAnchorTarget("Demos") { Text("Demos") }
                NativeAnchorTarget("API") { Text("API") }
                Spacer(Modifier.height(160.dp))
            }
            NativeAnchor(state = anchorState, modifier = Modifier.width(160.dp)) {
                link("Demos", "#Demos")
                link("API", "#API")
            }
        }
    }
}
""".trimIndent()

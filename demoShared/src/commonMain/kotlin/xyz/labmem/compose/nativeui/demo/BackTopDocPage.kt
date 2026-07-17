package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.*

private fun backTopDemoTitleKey(id: String): String = "demo.backTop.demos.$id.title"

private fun backTopDemoDescriptionKey(id: String): String = "demo.backTop.demos.$id.description"

private fun backTopApiSectionKey(id: String): String = "demo.backTop.apiSections.$id"

@Composable
private fun backTopMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.backTop.$key", fallback = fallback)
}

private fun backTopApiRow(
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
    descriptionKey = "demo.backTop.api.$section.$key",
)

@Composable
fun BackTopPageAdvanced() {
    DocPageHeader(
        title = "回到顶部 Back Top",
        subtitle = "它可以帮你回到你曾经到过的地方。不过时间是回不去了。",
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                backTopCard("basic", "基础用法", "BackTop 会监听传入的 ScrollState，并在超过可视高度后显示。", backTopBasicCode()) {
                    BackTopBasicDemo()
                },
                backTopCard("visibilityHeight", "可视高度", "可以改变 Back Top 的可视高度。", backTopVisibilityHeightCode()) {
                    BackTopVisibilityHeightDemo()
                },
                backTopCard("changePosition", "改变位置", "例如：right 40px & bottom 160px。", backTopChangePositionCode()) {
                    BackTopChangePositionDemo()
                },
                backTopCard("target", "监听目标", "Compose Desktop 中显式传入要监听的 ScrollState。", backTopTargetCode()) {
                    BackTopTargetDemo()
                },
                backTopCard("lazy", "Lazy 列表", "LazyListState 使用同名重载，点击后平滑回到第一个条目。", backTopLazyCode()) {
                    BackTopLazyDemo()
                },
                backTopCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.backTop 覆盖颜色、图标色、尺寸和阴影。", backTopThemeCode()) {
                    BackTopThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "NativeBackTop Props",
        titleKey = backTopApiSectionKey("props"),
        rows = listOf(
            backTopApiRow("props", "scrollState", "scrollState", "ScrollState", "-", "普通滚动容器的监听与滚动目标；对应 Naive listen-to 找到的滚动元素。"),
            backTopApiRow("props", "lazyListState", "lazyListState", "LazyListState", "-", "Lazy 列表重载的监听与滚动目标。"),
            backTopApiRow("props", "right", "right", "Dp", "40.dp", "BackTop 距离有界父容器右侧的距离。"),
            backTopApiRow("props", "bottom", "bottom", "Dp", "40.dp", "BackTop 距离有界父容器底部的距离。"),
            backTopApiRow("props", "visibilityHeight", "visibilityHeight", "Dp", "180.dp", "滚动超过该高度后自动显示；Naive UI 中单位为像素，Compose 侧使用 Dp。"),
            backTopApiRow("props", "show", "show", "Boolean?", "null", "受控显示状态；为空时由滚动位置自动控制。"),
            backTopApiRow("props", "position", "position", "NativeBackTopPosition", "Fixed", "Relative 按自然位置渲染，Fixed 在当前有界父容器内按 right / bottom 放置。"),
            backTopApiRow("props", "accessibilityLabel", "accessibilityLabel", "String", "NativeLocale.backTopLabelText", "语义化标签，默认读取 nativeui i18n。"),
            backTopApiRow("props", "content", "content", "@Composable BoxScope.() -> Unit", "默认箭头图标", "默认内容 slot；可以替换为文字或自定义图标。"),
            backTopApiRow("props", "style", "style", "NativeBackTopStyle", "NativeBackTopStyle()", "按 root、button、content 公开 part 和显示/滚动状态解析局部 Modifier。"),
            backTopApiRow("props", "interactions", "interactions", "NativeBackTopInteractions", "NativeBackTopInteractions()", "为返回顶部按钮各公开 part 绑定语义交互；onClick 与滚动回顶先执行。"),
            backTopApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
        ),
        eventRows = listOf(
            backTopApiRow("events", "onUpdateShow", "onUpdateShow", "((Boolean) -> Unit)?", "null", "自动显示状态变化时触发；受控 show 只影响最终可见性。"),
            backTopApiRow("events", "onClick", "onClick", "(() -> Unit)?", "null", "点击按钮时触发，然后组件会平滑滚动到顶部。"),
        ),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = backTopApiSectionKey("usage"),
        rows = listOf(
            backTopApiRow("usage", "defaultSlot", "content", "@Composable BoxScope.() -> Unit", "默认箭头图标", "默认内容 slot，对应 Naive BackTop default slot。"),
            backTopApiRow("usage", "tokens", "NativeComponentThemeOverrides.backTop", "((NativeBackTopTokens) -> NativeBackTopTokens)?", "null", "可覆盖背景、文字、图标 hover/pressed 色、尺寸、圆角和阴影。"),
            backTopApiRow("usage", "scrollState", "ScrollState / LazyListState", "-", "-", "Compose 侧不做 DOM 祖先查找，必须显式传入要监听和控制的滚动 state。"),
            backTopApiRow("usage", "position", "Fixed", "-", "-", "Compose Desktop 没有 CSS viewport fixed；Fixed 会在当前有界父容器中定位，放到应用根部容器即可获得窗口级固定效果。"),
            backTopApiRow("usage", "webProps", "to / listen-to / target", "-", "-", "Naive 的 DOM selector、Teleport 容器和 deprecated target 不直接搬运；使用显式 state 与 Compose 布局替代。"),
            backTopApiRow("usage", "deprecatedEvents", "on-show / on-hide", "-", "-", "Naive 已废弃的 on-show / on-hide 不单独暴露；使用 onUpdateShow 统一监听显示状态。"),
            backTopApiRow("usage", "methods", "Methods", "-", "-", "BackTop 没有命令式 methods；需要额外滚动控制时直接调用 ScrollState 或 LazyListState。"),
        ),
    )
}

private fun backTopCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = backTopDemoTitleKey(id),
    descriptionKey = backTopDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun BackTopDemoStage(
    height: androidx.compose.ui.unit.Dp = 220.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(palette.cardAlt, shape)
            .border(1.dp, palette.border, shape),
        content = content,
    )
}

@Composable
private fun rememberBackTopScrollbarState(initialScroll: Int): xyz.labmem.compose.nativeui.components.NativeScrollbarState {
    val verticalState = rememberScrollState(initial = initialScroll)
    return rememberNativeScrollbarState(verticalScrollState = verticalState)
}

@Composable
private fun BackTopBasicDemo() {
    val state = rememberBackTopScrollbarState(initialScroll = 220)
    BackTopDemoStage {
        NativeScrollbar(
            modifier = Modifier.matchParentSize(),
            state = state,
            trigger = NativeScrollbarTrigger.None,
        ) {
            BackTopScrollableContent()
        }
        NativeBackTop(
            modifier = Modifier.matchParentSize(),
            scrollState = state.verticalScrollState,
            right = 100.dp,
        )
    }
}

@Composable
private fun BackTopVisibilityHeightDemo() {
    val state = rememberBackTopScrollbarState(initialScroll = 360)
    BackTopDemoStage(height = 260.dp) {
        NativeScrollbar(
            modifier = Modifier.matchParentSize(),
            state = state,
            trigger = NativeScrollbarTrigger.None,
        ) {
            BackTopScrollableContent(lines = 24)
        }
        NativeBackTop(
            modifier = Modifier.matchParentSize(),
            scrollState = state.verticalScrollState,
            bottom = 100.dp,
            visibilityHeight = 300.dp,
        ) {
            BackTopTextContent(backTopMessage("samples.visibilityHeight", "可视高度：300px"))
        }
    }
}

@Composable
private fun BackTopChangePositionDemo() {
    val state = rememberBackTopScrollbarState(initialScroll = 260)
    BackTopDemoStage(height = 300.dp) {
        NativeScrollbar(
            modifier = Modifier.matchParentSize(),
            state = state,
            trigger = NativeScrollbarTrigger.None,
        ) {
            BackTopScrollableContent(lines = 22)
        }
        NativeBackTop(
            modifier = Modifier.matchParentSize(),
            scrollState = state.verticalScrollState,
            right = 40.dp,
            bottom = 160.dp,
        ) {
            BackTopTextContent(backTopMessage("samples.changePosition", "改变位置"))
        }
    }
}

@Composable
private fun BackTopTargetDemo() {
    val targetState = rememberBackTopScrollbarState(initialScroll = 28)
    BackTopDemoStage(height = 340.dp) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = backTopMessage("samples.targetHint", "下面这个小容器就是监听目标。"),
                color = NativeThemeDefaults.palette.textMuted,
                fontSize = 13.sp,
            )
            NativeScrollbar(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                state = targetState,
                trigger = NativeScrollbarTrigger.None,
            ) {
                BackTopScrollableContent(lines = 8, dense = true)
            }
        }
        NativeBackTop(
            modifier = Modifier.matchParentSize(),
            scrollState = targetState.verticalScrollState,
            bottom = 220.dp,
            visibilityHeight = 10.dp,
        ) {
            BackTopTextContent(backTopMessage("samples.target", "指定目标"))
        }
    }
}

@Composable
private fun BackTopLazyDemo() {
    val state = rememberLazyListState(initialFirstVisibleItemIndex = 10)
    BackTopDemoStage {
        NativeLazyScrollbar(
            modifier = Modifier.matchParentSize(),
            state = state,
            trigger = NativeScrollbarTrigger.None,
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items((1..40).toList()) { index ->
                Text(
                    text = backTopMessage("samples.lazyItem", "列表项 {index}").replace("{index}", index.toString()),
                    color = NativeThemeDefaults.palette.textMuted,
                    fontSize = 13.sp,
                )
            }
        }
        NativeBackTop(
            modifier = Modifier.matchParentSize(),
            lazyListState = state,
            right = 24.dp,
            bottom = 24.dp,
        )
    }
}

@Composable
private fun BackTopThemeDemo() {
    val state = rememberBackTopScrollbarState(initialScroll = 260)
    val isDark = NativeThemeDefaults.palette.isDark
    val themedColor = if (isDark) Color(0xFF3B3B42) else Color(0xFFF7F9FC)
    val themedTextColor = if (isDark) Color(0xFFE5E7EB) else Color(0xFF1F2937)
    val themedAccent = if (isDark) Color(0xFF63E2B7) else Color(0xFF18A058)
    val themedAccentPressed = if (isDark) Color(0xFF5ACEA7) else Color(0xFF0C7A43)
    val themedShadow = if (isDark) Color.Black else Color(0xFF0F172A)
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    backTop = { tokens ->
                        tokens.copy(
                            color = themedColor,
                            textColor = themedTextColor,
                            iconColor = themedTextColor,
                            iconColorHover = themedAccent,
                            iconColorPressed = themedAccentPressed,
                            borderRadius = 10.dp,
                            shadowBlur = 6.dp,
                            shadowBlurHover = 8.dp,
                            shadowColor = themedShadow.copy(alpha = if (isDark) 0.24f else 0.16f),
                            shadowColorHover = themedAccent.copy(alpha = if (isDark) 0.20f else 0.18f),
                            shadowColorPressed = themedAccent.copy(alpha = if (isDark) 0.22f else 0.20f),
                        )
                    },
                ),
            ),
        ),
    ) {
        BackTopDemoStage {
            NativeScrollbar(
                modifier = Modifier.matchParentSize(),
                state = state,
                trigger = NativeScrollbarTrigger.None,
            ) {
                BackTopScrollableContent()
            }
            NativeBackTop(
                modifier = Modifier.matchParentSize(),
                scrollState = state.verticalScrollState,
                right = 40.dp,
                bottom = 32.dp,
            ) {
                BackTopTextContent(backTopMessage("samples.themeText", "UP"), width = 64.dp)
            }
        }
    }
}

@Composable
private fun BackTopScrollableContent(
    lines: Int = 18,
    dense: Boolean = false,
) {
    val lineText = backTopMessage("samples.line", "这块应该写一个有意思的笑话。")
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = if (dense) 8.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(if (dense) 4.dp else 8.dp),
    ) {
        repeat(lines) { index ->
            Text(
                text = "${index + 1}. $lineText",
                color = NativeThemeDefaults.palette.textMuted,
                fontSize = 13.sp,
                lineHeight = if (dense) 18.sp else 21.sp,
            )
        }
    }
}

@Composable
private fun BackTopTextContent(
    text: String,
    width: androidx.compose.ui.unit.Dp = 200.dp,
) {
    Text(
        text = text,
        modifier = Modifier
            .width(width)
            .height(40.dp)
            .wrapContentHeight(Alignment.CenterVertically),
        color = LocalContentColor.current,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

private fun backTopBasicCode(): String = """
val state = rememberNativeScrollbarState(
    verticalScrollState = rememberScrollState(initial = 220)
)

Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
    NativeScrollbar(
        modifier = Modifier.matchParentSize(),
        state = state,
        trigger = NativeScrollbarTrigger.None
    ) {
        Column(Modifier.padding(14.dp)) {
            repeat(18) { Text("这块应该写一个有意思的笑话。") }
        }
    }
    NativeBackTop(
        modifier = Modifier.matchParentSize(),
        scrollState = state.verticalScrollState,
        right = 100.dp
    )
}
""".trimIndent()

private fun backTopVisibilityHeightCode(): String = """
val state = rememberNativeScrollbarState(
    verticalScrollState = rememberScrollState(initial = 360)
)

Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
    NativeScrollbar(
        modifier = Modifier.matchParentSize(),
        state = state,
        trigger = NativeScrollbarTrigger.None
    ) {
        Column(Modifier.padding(14.dp)) {
            repeat(24) { Text("这块应该写一个有意思的笑话。") }
        }
    }
    NativeBackTop(
        modifier = Modifier.matchParentSize(),
        scrollState = state.verticalScrollState,
        bottom = 100.dp,
        visibilityHeight = 300.dp
    ) {
        Text(
            text = "可视高度：300px",
            modifier = Modifier.width(200.dp),
            textAlign = TextAlign.Center
        )
    }
}
""".trimIndent()

private fun backTopChangePositionCode(): String = """
val state = rememberNativeScrollbarState(
    verticalScrollState = rememberScrollState(initial = 260)
)

Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
    NativeScrollbar(
        modifier = Modifier.matchParentSize(),
        state = state,
        trigger = NativeScrollbarTrigger.None
    ) {
        Column(Modifier.padding(14.dp)) {
            repeat(22) { Text("这块应该写一个有意思的笑话。") }
        }
    }
    NativeBackTop(
        modifier = Modifier.matchParentSize(),
        scrollState = state.verticalScrollState,
        right = 40.dp,
        bottom = 160.dp
    ) {
        Text(
            text = "改变位置",
            modifier = Modifier.width(200.dp),
            textAlign = TextAlign.Center
        )
    }
}
""".trimIndent()

private fun backTopTargetCode(): String = """
val targetState = rememberNativeScrollbarState(
    verticalScrollState = rememberScrollState(initial = 28)
)

Box(modifier = Modifier.fillMaxWidth().height(340.dp)) {
    NativeScrollbar(
        modifier = Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth()
            .height(72.dp),
        state = targetState,
        trigger = NativeScrollbarTrigger.None
    ) {
        Column(Modifier.padding(8.dp)) {
            repeat(8) { Text("这块应该写一个有意思的笑话。") }
        }
    }
    NativeBackTop(
        modifier = Modifier.matchParentSize(),
        scrollState = targetState.verticalScrollState,
        bottom = 220.dp,
        visibilityHeight = 10.dp
    ) {
        Text(
            text = "指定目标",
            modifier = Modifier.width(200.dp),
            textAlign = TextAlign.Center
        )
    }
}
""".trimIndent()

private fun backTopLazyCode(): String = """
val state = rememberLazyListState(initialFirstVisibleItemIndex = 10)

Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
    NativeLazyScrollbar(
        modifier = Modifier.matchParentSize(),
        state = state,
        trigger = NativeScrollbarTrigger.None,
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items((1..40).toList()) { index ->
            Text("列表项 ${'$'}index")
        }
    }
    NativeBackTop(
        modifier = Modifier.matchParentSize(),
        lazyListState = state,
        right = 24.dp,
        bottom = 24.dp
    )
}
""".trimIndent()

private fun backTopThemeCode(): String = """
val state = rememberNativeScrollbarState(
    verticalScrollState = rememberScrollState(initial = 260)
)
val isDark = NativeThemeDefaults.palette.isDark
val themedShadow = if (isDark) Color.Black else Color(0xFF0F172A)
val themedAccent = if (isDark) Color(0xFF63E2B7) else Color(0xFF18A058)

NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                backTop = { tokens ->
                    tokens.copy(
                        color = if (isDark) Color(0xFF3B3B42) else Color(0xFFF7F9FC),
                        textColor = if (isDark) Color(0xFFE5E7EB) else Color(0xFF1F2937),
                        iconColor = if (isDark) Color(0xFFE5E7EB) else Color(0xFF1F2937),
                        iconColorHover = themedAccent,
                        iconColorPressed = if (isDark) Color(0xFF5ACEA7) else Color(0xFF0C7A43),
                        borderRadius = 10.dp,
                        shadowBlur = 6.dp,
                        shadowBlurHover = 8.dp,
                        shadowColor = themedShadow.copy(alpha = if (isDark) 0.24f else 0.16f),
                        shadowColorHover = themedAccent.copy(alpha = if (isDark) 0.20f else 0.18f),
                        shadowColorPressed = themedAccent.copy(alpha = if (isDark) 0.22f else 0.20f)
                    )
                }
            )
        )
    )
) {
    Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
        NativeScrollbar(
            modifier = Modifier.matchParentSize(),
            state = state,
            trigger = NativeScrollbarTrigger.None
        ) {
            Column(Modifier.padding(14.dp)) {
                repeat(18) { Text("这块应该写一个有意思的笑话。") }
            }
        }
        NativeBackTop(
            modifier = Modifier.matchParentSize(),
            scrollState = state.verticalScrollState,
            right = 40.dp,
            bottom = 32.dp
        ) {
            Text("UP", modifier = Modifier.width(64.dp), textAlign = TextAlign.Center)
        }
    }
}
""".trimIndent()

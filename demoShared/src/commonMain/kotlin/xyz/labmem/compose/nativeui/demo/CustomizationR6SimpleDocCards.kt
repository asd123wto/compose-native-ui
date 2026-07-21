package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val R6SimpleAccent = Color(0xFF0F766E)

@Composable
private fun r6SimpleCustomizationCard(
    componentKey: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    return DocDemoCardSpec(
        title = title,
        description = description,
        code = { customizationScopedTokenCode(code) },
        titleKey = "demo.customization.$componentKey.card.title",
        descriptionKey = "demo.customization.$componentKey.card.description",
    ) {
        CustomizationDemoBlock(
            title = locale.demoMessage("demo.customization.$componentKey.demo.title", fallback = "Root-only 定制"),
            description = locale.demoMessage(
                "demo.customization.$componentKey.demo.description",
                fallback = "单节点组件只公开真实 root，空定制不安装额外 pointer modifier。",
            ),
            content = { CustomizationScopedTokenDemo(content = content) },
        )
    }
}

private fun r6SimplePartModifier(active: Boolean): Modifier = Modifier
    .background(R6SimpleAccent.copy(alpha = if (active) 0.18f else 0.06f))
    .border(if (active) 2.dp else 1.dp, R6SimpleAccent.copy(alpha = if (active) 0.9f else 0.4f))
    .padding(6.dp)

@Composable
private fun R6SimpleStatus(status: String) {
    Text(
        text = status,
        color = NativeThemeDefaults.palette.textMuted,
        modifier = Modifier.fillMaxWidth().background(NativeThemeDefaults.palette.cardAlt).padding(8.dp),
    )
}

@Composable
internal fun ellipsisCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "ellipsis",
    "Ellipsis 个性化",
    "Ellipsis 与 PerformantEllipsis 都只公开文本根节点，Tooltip 不冒充其 anatomy。",
    "NativeEllipsis(text, partStyle = NativeEllipsisStyle(root = ...), interactions = NativeEllipsisInteractions(root = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeEllipsis(
        text = "This long NativeUI sentence demonstrates a real root-only ellipsis customization contract.",
        modifier = Modifier.width(260.dp),
        lineClamp = 1,
        partStyle = NativeEllipsisStyle(root = NativeEllipsisPartStyle { r6SimplePartModifier(it.expanded) }),
        interactions = NativeEllipsisInteractions(root = NativeInteractions(onClick = { status = "ellipsis root" })),
    )
    R6SimpleStatus(status)
}

@Composable
internal fun gradientTextCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "gradient-text",
    "GradientText 个性化",
    "渐变文本只有真实容器根节点；状态不暴露渲染文本。",
    "NativeGradientText(\"NativeUI\", style = NativeGradientTextStyle(root = ...), interactions = NativeGradientTextInteractions(root = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeGradientText(
        text = "NativeUI R6",
        style = NativeGradientTextStyle(root = NativeGradientTextPartStyle { r6SimplePartModifier(it.hovered) }),
        interactions = NativeGradientTextInteractions(root = NativeInteractions(onClick = { status = "gradient root" })),
    )
    R6SimpleStatus(status)
}

@Composable
internal fun iconCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "icon",
    "Icon 个性化",
    "Icon 公开唯一 root，并仅报告资源/内容模式。",
    "NativeIcon(style = NativeIconStyle(root = ...), interactions = NativeIconInteractions(root = ...)) { Text(\"★\") }",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeIcon(
        size = 38.dp,
        style = NativeIconStyle(root = NativeIconPartStyle { r6SimplePartModifier(it.hovered) }),
        interactions = NativeIconInteractions(root = NativeInteractions(onClick = { status = "icon root" })),
    ) { Text("+") }
    R6SimpleStatus(status)
}

@Composable
internal fun typographyCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "typography",
    "Typography 个性化",
    "每个公开排版入口都是独立 NativeTypography root，不构造共享隐藏容器。",
    "NativeH3(\"Heading\", style = NativeTypographyStyle(root = ...), interactions = NativeTypographyInteractions(root = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeH3(
        text = "Independent typography root",
        style = NativeTypographyStyle(root = NativeTypographyPartStyle { r6SimplePartModifier(it.kind == NativeTypographyKind.Heading) }),
        interactions = NativeTypographyInteractions(root = NativeInteractions(onClick = { status = "typography heading" })),
    )
    R6SimpleStatus(status)
}

@Composable
internal fun countdownCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "countdown",
    "Countdown 个性化",
    "倒计时只公开 active/finished 等状态，不记录渲染值。",
    "NativeCountdown(duration = 60000, style = NativeCountdownStyle(root = ...), interactions = NativeCountdownInteractions(root = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeCountdown(
        duration = 60_000,
        style = NativeCountdownStyle(root = NativeCountdownPartStyle { r6SimplePartModifier(it.active) }),
        interactions = NativeCountdownInteractions(root = NativeInteractions(onClick = { status = "countdown root" })),
    )
    R6SimpleStatus(status)
}

@Composable
internal fun codeCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "code",
    "Code 个性化",
    "Code Inspector 只报告 wrap/line number/highlight 模式，不记录代码内容。",
    "NativeCode(code, partStyle = NativeCodeStyle(root = ...), interactions = NativeCodeInteractions(root = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeCode(
        code = "val release = \"R6\"",
        language = "kotlin",
        wordWrap = true,
        partStyle = NativeCodeStyle(root = NativeCodePartStyle { r6SimplePartModifier(it.highlighted) }),
        interactions = NativeCodeInteractions(root = NativeInteractions(onClick = { status = "code root" })),
    )
    R6SimpleStatus(status)
}

@Composable
internal fun numberAnimationCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "number-animation",
    "NumberAnimation 个性化",
    "数字动画只公开动画模式和格式状态。",
    "NativeNumberAnimation(to = 1280.0, style = NativeNumberAnimationStyle(root = ...), interactions = NativeNumberAnimationInteractions(root = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeNumberAnimation(
        to = 1_280.0,
        showSeparator = true,
        style = NativeNumberAnimationStyle(root = NativeNumberAnimationPartStyle { r6SimplePartModifier(it.active) }),
        interactions = NativeNumberAnimationInteractions(root = NativeInteractions(onClick = { status = "number root" })),
    )
    R6SimpleStatus(status)
}

@Composable
internal fun timeCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "time",
    "Time 个性化",
    "Time 只公开类型、unix 和自定义格式标志，不记录时间文本。",
    "NativeTime(type = NativeTimeType.Date, partStyle = NativeTimeStyle(root = ...), interactions = NativeTimeInteractions(root = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeTime(
        time = 0L,
        type = NativeTimeType.Date,
        partStyle = NativeTimeStyle(root = NativeTimePartStyle { r6SimplePartModifier(it.type == NativeTimeType.Date) }),
        interactions = NativeTimeInteractions(root = NativeInteractions(onClick = { status = "time root" })),
    )
    R6SimpleStatus(status)
}

@Composable
internal fun highlightCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "highlight",
    "Highlight 个性化",
    "Highlight 只公开匹配数量与选择模式，不记录业务文本。",
    "NativeHighlight(text, patterns, partStyle = NativeHighlightStyle(root = ...), interactions = NativeHighlightInteractions(root = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeHighlight(
        text = "R6 keeps NativeUI customization precise.",
        patterns = listOf("R6", "NativeUI"),
        partStyle = NativeHighlightStyle(root = NativeHighlightPartStyle { r6SimplePartModifier(it.matchCount > 0) }),
        interactions = NativeHighlightInteractions(root = NativeInteractions(onClick = { status = "highlight root" })),
    )
    R6SimpleStatus(status)
}

@Composable
internal fun marqueeCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "marquee",
    "Marquee 个性化",
    "重复滚动副本是内部动画实现，只登记一个 Marquee root。",
    "NativeMarquee(text, style = NativeMarqueeStyle(root = ...), interactions = NativeMarqueeInteractions(root = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeMarquee(
        text = "NativeUI R6 root-only marquee   ",
        modifier = Modifier.fillMaxWidth(),
        style = NativeMarqueeStyle(root = NativeMarqueePartStyle { r6SimplePartModifier(it.moving) }),
        interactions = NativeMarqueeInteractions(root = NativeInteractions(onClick = { status = "marquee root" })),
    )
    R6SimpleStatus(status)
}

@Composable
internal fun flexCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "flex",
    "Flex 个性化",
    "Flex 委托 Space 布局但只保留 Flex ownership。",
    "NativeFlex(style = NativeFlexStyle(root = ...), interactions = NativeFlexInteractions(root = ...)) { ... }",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeFlex(
        style = NativeFlexStyle(root = NativeFlexPartStyle { r6SimplePartModifier(it.wrap) }),
        interactions = NativeFlexInteractions(root = NativeInteractions(onClick = { status = "flex root" })),
    ) { repeat(3) { Text("Flex ${it + 1}") } }
    R6SimpleStatus(status)
}

@Composable
internal fun gridCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "grid",
    "Grid 个性化",
    "Grid 只开放真实 Layout root，GridItem 保持普通内容节点。",
    "NativeGrid(cols = 3, style = NativeGridStyle(root = ...), interactions = NativeGridInteractions(root = ...)) { ... }",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeGrid(
        cols = 3,
        xGap = 8.dp,
        style = NativeGridStyle(root = NativeGridPartStyle { r6SimplePartModifier(it.columns == 3) }),
        interactions = NativeGridInteractions(root = NativeInteractions(onClick = { status = "grid root" })),
    ) { repeat(3) { NativeGridItem { Text("G${it + 1}") } } }
    R6SimpleStatus(status)
}

@Composable
internal fun spaceCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "space",
    "Space 个性化",
    "Space 公开唯一 Layout root，不把任意子内容升级为 anatomy。",
    "NativeSpace(style = NativeSpaceStyle(root = ...), interactions = NativeSpaceInteractions(root = ...)) { ... }",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeSpace(
        style = NativeSpaceStyle(root = NativeSpacePartStyle { r6SimplePartModifier(it.wrap) }),
        interactions = NativeSpaceInteractions(root = NativeInteractions(onClick = { status = "space root" })),
    ) { Text("One"); Text("Two"); Text("Three") }
    R6SimpleStatus(status)
}

@Composable
internal fun elementCustomizationCard(): DocDemoCardSpec = r6SimpleCustomizationCard(
    "element",
    "Element 个性化",
    "Element 只登记真实 Box root，tag 作为安全 choice 属性。",
    "NativeElement(tag = \"section\", style = NativeElementStyle(root = ...), interactions = NativeElementInteractions(root = ...)) { ... }",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeElement(
        tag = "section",
        style = NativeElementStyle(root = NativeElementPartStyle { r6SimplePartModifier(it.semanticTag == "section") }),
        interactions = NativeElementInteractions(root = NativeInteractions(onClick = { status = "element root" })),
    ) { Text("Semantic section") }
    R6SimpleStatus(status)
}

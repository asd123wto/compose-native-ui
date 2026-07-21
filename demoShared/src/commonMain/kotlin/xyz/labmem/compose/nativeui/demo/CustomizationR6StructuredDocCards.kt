package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val R6StructuredAccent = Color(0xFFB45309)

@Composable
private fun r6StructuredCustomizationCard(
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
            title = locale.demoMessage("demo.customization.$componentKey.demo.title", fallback = "真实 anatomy 定制"),
            description = locale.demoMessage(
                "demo.customization.$componentKey.demo.description",
                fallback = "只有当前实际组合的稳定结构节点会取得 Inspector ownership。",
            ),
            content = { CustomizationScopedTokenDemo(content = content) },
        )
    }
}

private fun r6StructuredPartModifier(active: Boolean): Modifier = Modifier
    .background(R6StructuredAccent.copy(alpha = if (active) 0.18f else 0.05f))
    .border(if (active) 2.dp else 1.dp, R6StructuredAccent.copy(alpha = if (active) 0.9f else 0.38f))

@Composable
private fun R6StructuredStatus(status: String) {
    Text(
        text = status,
        color = NativeThemeDefaults.palette.textMuted,
        modifier = Modifier.fillMaxWidth().background(NativeThemeDefaults.palette.cardAlt).padding(8.dp),
    )
}

@Composable
internal fun dividerCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "divider",
    "Divider 个性化",
    "水平 Divider 开放左右线与标题；无标题或垂直模式不伪造缺失节点。",
    "NativeDivider(\"Release R6\", style = NativeDividerStyle(title = ...), interactions = NativeDividerInteractions(title = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeDivider(
        text = "Release R6",
        style = NativeDividerStyle(title = NativeDividerPartStyle { r6StructuredPartModifier(it.hovered) }),
        interactions = NativeDividerInteractions(title = NativeInteractions(onClick = { status = "title -> root" })),
    )
    R6StructuredStatus(status)
}

@Composable
internal fun emptyCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "empty",
    "Empty 个性化",
    "icon/description/extra 仅在实际显示时登记。",
    "NativeEmpty(style = NativeEmptyStyle(icon = ..., extra = ...), interactions = NativeEmptyInteractions(extra = ...), extra = { ... })",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeEmpty(
        text = "No R6 issues",
        extra = { Text("Create item") },
        style = NativeEmptyStyle(
            icon = NativeEmptyPartStyle { r6StructuredPartModifier(it.hovered) },
            extra = NativeEmptyPartStyle { r6StructuredPartModifier(it.hovered) },
        ),
        interactions = NativeEmptyInteractions(extra = NativeInteractions(onClick = { status = "extra -> root" })),
    )
    R6StructuredStatus(status)
}

@Composable
internal fun logCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "log",
    "Log 个性化",
    "Log 拥有 root/viewport/content/loader，内部 Scrollbar 与 Code 不重复取得 ownership。",
    "NativeLog(lines = lines, loading = true, style = NativeLogStyle(content = ..., loader = ...), interactions = NativeLogInteractions(content = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeLog(
        lines = listOf("[R6] contracts ready", "[R6] inspector ready", "[R6] demo ready"),
        rows = 4,
        loading = true,
        style = NativeLogStyle(
            content = NativeLogPartStyle { r6StructuredPartModifier(it.hovered) },
            loader = NativeLogPartStyle { r6StructuredPartModifier(it.loading) },
        ),
        interactions = NativeLogInteractions(content = NativeInteractions(onClick = { status = "log content" })),
    )
    R6StructuredStatus(status)
}

@Composable
internal fun qrCodeCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "qr-code",
    "QRCode 个性化",
    "Inspector 报告渲染类型和纠错级别，不记录二维码 value。",
    "NativeQRCode(value = secret, style = NativeQRCodeStyle(code = ...), interactions = NativeQRCodeInteractions(code = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeQRCode(
        value = "nativeui-r6-private-value",
        size = 112.dp,
        style = NativeQRCodeStyle(code = NativeQRCodePartStyle { r6StructuredPartModifier(it.hovered) }),
        interactions = NativeQRCodeInteractions(code = NativeInteractions(onClick = { status = "qr code canvas" })),
    )
    R6StructuredStatus(status)
}

@Composable
internal fun statisticCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "statistic",
    "Statistic 个性化",
    "label/value/prefix/content/suffix 是真实节点，Inspector 不调用业务 value.toString()。",
    "NativeStatistic(label = \"Builds\", value = 89, style = NativeStatisticStyle(content = ...), interactions = NativeStatisticInteractions(content = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeStatistic(
        label = "Customized components",
        value = 89,
        prefix = { Text("#") },
        suffix = { Text(" total") },
        style = NativeStatisticStyle(content = NativeStatisticPartStyle { r6StructuredPartModifier(it.hovered) }),
        interactions = NativeStatisticInteractions(content = NativeInteractions(onClick = { status = "statistic content" })),
    )
    R6StructuredStatus(status)
}

@Composable
internal fun thingCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "thing",
    "Thing 个性化",
    "Thing 只登记当前存在的 avatar/header/title/extra/description/content/footer/action。",
    "NativeThing(title = \"R6\", style = NativeThingStyle(title = ..., action = ...), interactions = NativeThingInteractions(action = ...), action = { ... })",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeThing(
        title = "R6 customization",
        titleExtra = "89 components",
        description = "Stable public anatomy",
        content = "Part styles and semantic interactions share one ownership tree.",
        avatar = { Text("R6") },
        footer = { Text("Desktop / Android / Web") },
        action = { Text("Inspect action") },
        style = NativeThingStyle(
            title = NativeThingPartStyle { r6StructuredPartModifier(it.hovered) },
            action = NativeThingPartStyle { r6StructuredPartModifier(it.hovered) },
        ),
        interactions = NativeThingInteractions(action = NativeInteractions(onClick = { status = "thing action" })),
    )
    R6StructuredStatus(status)
}

@Composable
internal fun badgeCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "badge",
    "Badge 个性化",
    "content 与可见 badge 是真实节点；隐藏 badge 不保留虚假节点。",
    "NativeBadge(value = 8, style = NativeBadgeStyle(badge = ...), interactions = NativeBadgeInteractions(badge = ...)) { ... }",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeBadge(
        value = 8,
        processing = true,
        style = NativeBadgeStyle(badge = NativeBadgePartStyle { r6StructuredPartModifier(it.processing) }),
        interactions = NativeBadgeInteractions(badge = NativeInteractions(onClick = { status = "badge -> root" })),
    ) {
        Box(Modifier.size(72.dp, 36.dp).background(NativeThemeDefaults.palette.cardAlt), contentAlignment = Alignment.Center) {
            Text("Inbox")
        }
    }
    R6StructuredStatus(status)
}

@Composable
internal fun progressCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "progress",
    "Progress 个性化",
    "Line 的 rail/fill/indicator 是独立节点；圆形单 Canvas 不伪造成多个 SVG path。",
    "NativeProgress(percentage = 72f, style = NativeProgressStyle(fill = ..., indicator = ...), interactions = NativeProgressInteractions(fill = { ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeProgress(
        percentage = 72f,
        processing = true,
        style = NativeProgressStyle(
            fill = NativeProgressPartStyle { r6StructuredPartModifier(it.processing) },
            indicator = NativeProgressPartStyle { r6StructuredPartModifier(it.hovered) },
        ),
        interactions = NativeProgressInteractions(
            fill = NativeProgressPartInteractions { NativeInteractions(onClick = { status = "fill -> root" }) },
        ),
    )
    R6StructuredStatus(status)
}

@Composable
internal fun resultCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "result",
    "Result 个性化",
    "icon/header/title/description/content/footer 按当前 slot 可见性登记。",
    "NativeResult(title = \"Ready\", style = NativeResultStyle(title = ..., footer = ...), interactions = NativeResultInteractions(footer = ...), footer = { ... })",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeResult(
        status = NativeResultStatus.Success,
        title = "R6 ready",
        description = "All customization contracts are available.",
        content = { Text("Inspect the public anatomy.") },
        footer = { Text("Continue verification") },
        style = NativeResultStyle(
            title = NativeResultPartStyle { r6StructuredPartModifier(it.hovered) },
            footer = NativeResultPartStyle { r6StructuredPartModifier(it.hovered) },
        ),
        interactions = NativeResultInteractions(footer = NativeInteractions(onClick = { status = "result footer" })),
    )
    R6StructuredStatus(status)
}

@Composable
internal fun skeletonCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "skeleton",
    "Skeleton 个性化",
    "repeat 项使用稳定 index；单项 Skeleton 只登记 root。",
    "NativeSkeleton(repeat = 3, style = NativeSkeletonStyle(item = ...), interactions = NativeSkeletonInteractions(item = { scope -> ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeSkeleton(
        repeat = 3,
        text = true,
        style = NativeSkeletonStyle(item = NativeSkeletonPartStyle { r6StructuredPartModifier(it.index == 1) }),
        interactions = NativeSkeletonInteractions(
            item = NativeSkeletonPartInteractions { scope ->
                NativeInteractions(onClick = { status = "skeleton item=${scope.index}" })
            },
        ),
    )
    R6StructuredStatus(status)
}

@Composable
internal fun layoutCustomizationCard(): DocDemoCardSpec = r6StructuredCustomizationCard(
    "layout",
    "Layout 个性化",
    "Layout 根向 Header/Content/Sider/Trigger 下发单一 ownership；内部 Scrollbar 保持实现细节。",
    "NativeLayout(style = NativeLayoutStyle(sider = ..., trigger = ...), interactions = NativeLayoutInteractions(trigger = ...)) { NativeLayoutSider(...) }",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeLayout(
        modifier = Modifier.fillMaxWidth().height(190.dp),
        hasSider = true,
        bordered = true,
        style = NativeLayoutStyle(
            sider = NativeLayoutPartStyle { r6StructuredPartModifier(it.collapsed) },
            trigger = NativeLayoutPartStyle { r6StructuredPartModifier(it.hovered) },
        ),
        interactions = NativeLayoutInteractions(trigger = NativeInteractions(onClick = { status = "trigger after built-in" })),
    ) {
        Row(Modifier.fillMaxSize()) {
            NativeLayoutSider(
                width = 120.dp,
                collapsedWidth = 48.dp,
                showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Sider") }
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                NativeLayoutHeader(height = 44.dp, bordered = true) { Text("Header", Modifier.padding(12.dp)) }
                NativeLayoutContent(modifier = Modifier.weight(1f), padded = true) { Text("Content") }
                NativeLayoutFooter(height = 36.dp, bordered = true) { Text("Footer", Modifier.padding(8.dp)) }
            }
        }
    }
    R6StructuredStatus(status)
}

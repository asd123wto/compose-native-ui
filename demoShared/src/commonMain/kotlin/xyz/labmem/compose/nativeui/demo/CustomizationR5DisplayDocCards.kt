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

private val R5DisplayAccent = Color(0xFFBE123C)

@Composable
private fun r5DisplayCustomizationCard(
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
            title = locale.demoMessage(
                "demo.customization.$componentKey.demo.title",
                fallback = "展示与滚动部件定制",
            ),
            description = locale.demoMessage(
                "demo.customization.$componentKey.demo.description",
                fallback = "重复、虚拟化和跨 root 节点只在真实组合生命周期内登记。",
            ),
            content = { CustomizationScopedTokenDemo(content = content) },
        )
    }
}

@Composable
private fun R5DisplayStatus(text: String) {
    val palette = NativeThemeDefaults.palette
    Text(
        text = text,
        color = palette.textMuted,
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}

private fun r5DisplayPartModifier(active: Boolean): Modifier = Modifier
    .background(R5DisplayAccent.copy(alpha = if (active) 0.16f else 0.05f))
    .border(
        width = if (active) 2.dp else 1.dp,
        color = R5DisplayAccent.copy(alpha = if (active) 0.9f else 0.32f),
    )

@Composable
internal fun calendarCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "calendar",
    title = "Calendar 个性化",
    description = "每个 cell 使用日期 timestamp，选中、禁用和跨月状态均来自真实 Calendar 状态。",
    code = "NativeCalendar(style = NativeCalendarStyle(cell = ...), interactions = NativeCalendarInteractions(cell = { scope -> ... }))",
) {
    var selected by remember { mutableStateOf<Long?>(demoToday().toStartOfDayTimestamp()) }
    var status by remember { mutableStateOf("waiting") }
    NativeCalendar(
        modifier = Modifier.fillMaxWidth(),
        value = selected,
        controlled = true,
        onUpdateValue = { timestamp, info ->
            selected = timestamp
            status = "built-in ${info.year}-${info.month}-${info.date}"
        },
        style = NativeCalendarStyle(cell = NativeCalendarPartStyle { r5DisplayPartModifier(it.selected) }),
        interactions = NativeCalendarInteractions(
            cell = NativeCalendarPartInteractions { scope ->
                NativeInteractions(onClick = { status = "cell timestamp=${scope.timestamp}" })
            },
        ),
    )
    R5DisplayStatus(status)
}

@Composable
internal fun imageCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "image",
    title = "Image 个性化",
    description = "点击图片打开独立 Inspector root 的预览，toolbar/action 使用动作枚举而非图像地址。",
    code = "NativeImage(src = source, style = NativeImageStyle(image = ..., action = ...), interactions = NativeImageInteractions(action = { scope -> ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeImage(
        src = DemoImageAssets.akioni,
        width = 150.dp,
        height = 110.dp,
        objectFit = NativeImageObjectFit.Cover,
        showToolbarTooltip = true,
        style = NativeImageStyle(
            image = NativeImagePartStyle { r5DisplayPartModifier(it.hovered) },
            action = NativeImagePartStyle { r5DisplayPartModifier(it.hovered) },
        ),
        interactions = NativeImageInteractions(
            image = NativeImagePartInteractions { NativeInteractions(onClick = { status = "image -> preview" }) },
            action = NativeImagePartInteractions { scope ->
                NativeInteractions(onClick = { status = "action=${scope.action}" })
            },
        ),
    )
    R5DisplayStatus(status)
}

@Composable
internal fun listCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "list",
    title = "List 个性化",
    description = "item/prefix/main/suffix 共用稳定 item key，业务 onClick 保持先于 part 事件。",
    code = "NativeList(items = items, style = NativeListStyle(item = ...), interactions = NativeListInteractions(item = { scope -> ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeList(
        bordered = true,
        hoverable = true,
        clickable = true,
        header = { Text("Release checks") },
        footer = { Text("3 checks") },
        items = listOf("contract", "demo", "build").mapIndexed { index, key ->
            NativeListItem(
                key = key,
                onClick = { status = "built-in $key" },
                prefix = { Text("${index + 1}.") },
                suffix = { Text("Ready") },
            ) { Text(key.replaceFirstChar { it.uppercase() }) }
        },
        style = NativeListStyle(item = NativeListPartStyle { r5DisplayPartModifier(it.hovered) }),
        interactions = NativeListInteractions(
            item = NativeListPartInteractions { scope ->
                NativeInteractions(onClick = { status = "item=${scope.key} index=${scope.index}" })
            },
            suffix = NativeListPartInteractions { scope ->
                NativeInteractions(onClick = { status = "suffix=${scope.key}" })
            },
        ),
    )
    R5DisplayStatus(status)
}

@Composable
internal fun tableCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "table",
    title = "Table 个性化",
    description = "row/headerCell/dataCell 使用 header、rowIndex、columnIndex 精确定位。",
    code = "NativeSimpleTable(header = header, rows = rows, style = NativeTableStyle(dataCell = ...), interactions = NativeTableInteractions(dataCell = { scope -> ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeSimpleTable(
        header = listOf(NativeTableCell("Component"), NativeTableCell("Status")),
        rows = listOf(
            listOf(NativeTableCell("Scrollbar"), NativeTableCell("Ready")),
            listOf(NativeTableCell("VirtualList"), NativeTableCell("Ready")),
        ),
        striped = true,
        style = NativeTableStyle(
            headerCell = NativeTablePartStyle { r5DisplayPartModifier(it.hovered) },
            dataCell = NativeTablePartStyle { r5DisplayPartModifier(it.hovered) },
        ),
        interactions = NativeTableInteractions(
            headerCell = NativeTablePartInteractions { scope ->
                NativeInteractions(onClick = { status = "header col=${scope.columnIndex}" })
            },
            dataCell = NativeTablePartInteractions { scope ->
                NativeInteractions(onClick = { status = "cell row=${scope.rowIndex} col=${scope.columnIndex}" })
            },
        ),
    )
    R5DisplayStatus(status)
}

@Composable
internal fun descriptionsCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "descriptions",
    title = "Descriptions 个性化",
    description = "inline 与 bordered 模式的 label/content 都登记到各自真实节点。",
    code = "NativeDescriptions(items = items, style = NativeDescriptionsStyle(label = ...), interactions = NativeDescriptionsInteractions(content = { scope -> ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeDescriptions(
        title = "R5 contract",
        columns = 2,
        labelPlacement = NativeDescriptionsLabelPlacement.Left,
        items = listOf(
            NativeDescriptionItem(label = "Components") { Text("24") },
            NativeDescriptionItem(label = "Registry") { Text("64") },
            NativeDescriptionItem(label = "Targets", span = 2) { Text("Desktop / Android / Wasm") },
        ),
        style = NativeDescriptionsStyle(
            label = NativeDescriptionsPartStyle { r5DisplayPartModifier(it.hovered) },
            content = NativeDescriptionsPartStyle { r5DisplayPartModifier(it.hovered) },
        ),
        interactions = NativeDescriptionsInteractions(
            label = NativeDescriptionsPartInteractions { scope ->
                NativeInteractions(onClick = { status = "label item=${scope.itemIndex}" })
            },
            content = NativeDescriptionsPartInteractions { scope ->
                NativeInteractions(onClick = { status = "content row=${scope.rowIndex} item=${scope.itemIndex}" })
            },
        ),
    )
    R5DisplayStatus(status)
}

@Composable
internal fun timelineCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "timeline",
    title = "Timeline 个性化",
    description = "item/line/marker/title/content/meta 共用稳定业务 key，line 是真实绘制节点。",
    code = "NativeTimeline(items = items, style = NativeTimelineStyle(marker = ...), interactions = NativeTimelineInteractions(content = { scope -> ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeTimeline(
        items = listOf(
            NativeTimelineItemSpec(key = "contract", title = "Contract", content = "Public parts", time = "09:00", type = NativeTimelineItemType.Success),
            NativeTimelineItemSpec(key = "demo", title = "Demo", content = "Interactive cards", time = "11:30", type = NativeTimelineItemType.Info),
            NativeTimelineItemSpec(key = "verify", title = "Verify", content = "Three targets", time = "14:00"),
        ),
        style = NativeTimelineStyle(
            marker = NativeTimelinePartStyle { r5DisplayPartModifier(it.hovered) },
            content = NativeTimelinePartStyle { r5DisplayPartModifier(it.hovered) },
        ),
        interactions = NativeTimelineInteractions(
            marker = NativeTimelinePartInteractions { scope ->
                NativeInteractions(onClick = { status = "marker=${scope.key}" })
            },
            content = NativeTimelinePartInteractions { scope ->
                NativeInteractions(onClick = { status = "content=${scope.key} index=${scope.index}" })
            },
        ),
    )
    R5DisplayStatus(status)
}

@Composable
internal fun infiniteScrollCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "infinite-scroll",
    title = "InfiniteScroll 个性化",
    description = "契约只暴露真实 root/content；内部 Scrollbar 关闭 ownership，避免重复 Inspector 树。",
    code = "NativeInfiniteScroll(style = NativeInfiniteScrollStyle(content = ...), interactions = NativeInfiniteScrollInteractions(content = ...)) { content }",
) {
    var count by remember { mutableIntStateOf(8) }
    var status by remember { mutableStateOf("waiting") }
    NativeInfiniteScroll(
        modifier = Modifier.fillMaxWidth().height(190.dp),
        trigger = NativeScrollbarTrigger.None,
        distance = 8.dp,
        hasMore = count < 12,
        onLoad = { count = (count + 2).coerceAtMost(12) },
        style = NativeInfiniteScrollStyle(content = NativeInfiniteScrollPartStyle { r5DisplayPartModifier(it.nearBottom) }),
        interactions = NativeInfiniteScrollInteractions(
            content = NativeInteractions(onClick = { status = "content count=$count" }),
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(count) { index ->
                Text("Loadable row ${index + 1}", modifier = Modifier.fillMaxWidth().padding(10.dp))
            }
        }
    }
    R5DisplayStatus("$status, items=$count")
}

@Composable
internal fun heatmapCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "heatmap",
    title = "Heatmap 个性化",
    description = "cell scope 使用日期 timestamp 与矩阵 row/column，不把 tooltip 文本当作 identity。",
    code = "NativeHeatmap(data = data, style = NativeHeatmapStyle(cell = ...), interactions = NativeHeatmapInteractions(cell = { scope -> ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    val data = remember {
        val today = demoToday()
        List(28) { index ->
            NativeHeatmapDataItem(
                timestamp = today.minusDays((27 - index).toLong()).toStartOfDayTimestamp(),
                value = (index % 6).toDouble(),
            )
        }
    }
    NativeHeatmap(
        data = data,
        size = NativeHeatmapSize.Small,
        showMonthLabels = false,
        tooltip = true,
        style = NativeHeatmapStyle(cell = NativeHeatmapPartStyle { r5DisplayPartModifier(it.hovered) }),
        interactions = NativeHeatmapInteractions(
            cell = NativeHeatmapPartInteractions { scope ->
                NativeInteractions(onClick = { status = "cell=${scope.timestamp} row=${scope.rowIndex} col=${scope.columnIndex}" })
            },
        ),
    )
    R5DisplayStatus(status)
}

@Composable
internal fun scrollbarCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "scrollbar",
    title = "Scrollbar 个性化",
    description = "viewport/content 和四个 track/thumb 是真实节点；隐藏动画结束后 track 自动注销。",
    code = "NativeScrollbar(xScrollable = true, trigger = None, style = NativeScrollbarStyle(verticalThumb = ...), interactions = NativeScrollbarInteractions(verticalThumb = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    val state = rememberNativeScrollbarState()
    NativeScrollbar(
        modifier = Modifier.fillMaxWidth().height(190.dp),
        state = state,
        xScrollable = true,
        trigger = NativeScrollbarTrigger.None,
        style = NativeScrollbarStyle(
            viewport = NativeScrollbarPartStyle { r5DisplayPartModifier(it.verticalOverflow) },
            verticalThumb = NativeScrollbarPartStyle { r5DisplayPartModifier(it.dragging || it.hovered) },
            horizontalThumb = NativeScrollbarPartStyle { r5DisplayPartModifier(it.dragging || it.hovered) },
        ),
        interactions = NativeScrollbarInteractions(
            content = NativeInteractions(onClick = { status = "content" }),
            verticalThumb = NativeInteractions(onClick = { status = "vertical thumb" }),
            horizontalThumb = NativeInteractions(onClick = { status = "horizontal thumb" }),
        ),
    ) {
        Column(Modifier.width(620.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(12) { index ->
                Text("Scrollable content row ${index + 1}", modifier = Modifier.fillMaxWidth().padding(9.dp))
            }
        }
    }
    R5DisplayStatus("$status, top=${state.verticalScrollState.value}, left=${state.horizontalScrollState.value}")
}

@Composable
internal fun virtualListCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "virtual-list",
    title = "VirtualList 个性化",
    description = "viewport 真实登记，item 仅在当前 itemsIndexed 组合范围内以业务 key 登记。",
    code = "NativeVirtualList(items = items, key = { it.id }, style = NativeVirtualListStyle(item = ...), interactions = NativeVirtualListInteractions(item = { scope -> ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    val items = remember { List(80) { "item-$it" } }
    NativeVirtualList(
        items = items,
        itemSize = 42.dp,
        modifier = Modifier.fillMaxWidth().height(190.dp),
        scrollbarTrigger = NativeScrollbarTrigger.None,
        key = { it },
        style = NativeVirtualListStyle(item = NativeVirtualListPartStyle { r5DisplayPartModifier(it.hovered) }),
        interactions = NativeVirtualListInteractions(
            item = NativeVirtualListPartInteractions { scope ->
                NativeInteractions(onClick = { status = "item=${scope.key} index=${scope.index}" })
            },
        ),
    ) { item, index ->
        Box(Modifier.fillMaxWidth().height(42.dp).padding(horizontal = 10.dp), contentAlignment = Alignment.CenterStart) {
            Text("$index  $item")
        }
    }
    R5DisplayStatus(status)
}

@Composable
internal fun splitCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "split",
    title = "Split 个性化",
    description = "pane1/pane2/trigger 对应真实布局节点，拖动和键盘调整仍由 Split 内置行为处理。",
    code = "NativeSplit(style = NativeSplitStyle(trigger = ...), interactions = NativeSplitInteractions(trigger = ...), first = ..., second = ...)",
) {
    var status by remember { mutableStateOf("waiting") }
    var size by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.45f)) }
    NativeSplit(
        modifier = Modifier.fillMaxWidth().height(180.dp),
        size = size,
        onUpdateSize = { size = it },
        doubleClickToReset = true,
        style = NativeSplitStyle(
            pane1 = NativeSplitPartStyle { r5DisplayPartModifier(it.hovered) },
            trigger = NativeSplitPartStyle { r5DisplayPartModifier(it.dragging || it.hovered) },
        ),
        interactions = NativeSplitInteractions(
            pane1 = NativeInteractions(onClick = { status = "pane1" }),
            pane2 = NativeInteractions(onClick = { status = "pane2" }),
            trigger = NativeInteractions(onClick = { status = "trigger" }),
        ),
        first = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Inspector") } },
        second = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Preview") } },
    )
    R5DisplayStatus(status)
}

@Composable
internal fun watermarkCustomizationCard(): DocDemoCardSpec = r5DisplayCustomizationCard(
    componentKey = "watermark",
    title = "Watermark 个性化",
    description = "root/content/overlay 使用稳定 layer identity；Inspector 不登记水印文本或图片 URL。",
    code = "NativeWatermark(content = \"Internal\", style = NativeWatermarkStyle(overlay = ...), interactions = NativeWatermarkInteractions(overlay = ...)) { content }",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeWatermark(
        modifier = Modifier.fillMaxWidth().height(180.dp),
        content = "NativeUI R5",
        cross = true,
        width = 150.dp,
        height = 90.dp,
        xGap = 12.dp,
        yGap = 12.dp,
        rotate = -16f,
        selectable = true,
        style = NativeWatermarkStyle(
            root = NativeWatermarkPartStyle { r5DisplayPartModifier(it.hovered) },
            overlay = NativeWatermarkPartStyle { r5DisplayPartModifier(it.hovered) },
        ),
        interactions = NativeWatermarkInteractions(
            content = NativeInteractions(onClick = { status = "content" }),
            overlay = NativeInteractions(onClick = { status = "overlay" }),
        ),
    ) {
        Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Release notes")
            Text("Watermark content remains private to rendering.")
            Text("Click the content or overlay to inspect propagation.")
        }
    }
    R5DisplayStatus(status)
}

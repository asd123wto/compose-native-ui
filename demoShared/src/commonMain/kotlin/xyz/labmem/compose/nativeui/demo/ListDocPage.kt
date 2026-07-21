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
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.*

private fun listDemoTitleKey(id: String): String = "demo.list.demos.$id.title"

private fun listDemoDescriptionKey(id: String): String = "demo.list.demos.$id.description"

private fun listApiSectionKey(id: String): String = "demo.list.apiSections.$id"

private fun listApiRow(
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
    descriptionKey = "demo.list.api.$section.$key",
)

@Composable
fun ListPageAdvanced(onPushMessage: (NativeMessageItem) -> Unit) {
    DocPageHeader(
        title = "列表 List",
        subtitle = "想让列表看起来优雅真的挺难的。但是也不能不做这个组件啊。",
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                listCard("basic", "基础用法", "带 header、footer、prefix 和 suffix 的普通列表。", listBasicCode()) {
                    ListBasicDemo()
                },
                listCard("hoverable", "可悬浮", "hoverable 提供悬浮背景，clickable 提供指针样式；业务点击放在 item 的 onClick。", listHoverableCode()) {
                    ListHoverableDemo(onPushMessage)
                },
                listCard("border", "边框", "bordered 会添加外边框，并给列表项与头尾区域增加水平 padding。", listBorderCode()) {
                    ListBorderDemo()
                },
                listCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.list 覆盖颜色、圆角、间距和字号。", listThemeCode()) {
                    ListThemeDemo()
                },
                listCard("reorderable", "可重排列表", "鼠标拖拽、触摸长按或键盘移动；固定项不会被移动或跨越。", listReorderableCode()) {
                    ListReorderableDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "List Props",
        titleKey = listApiSectionKey("props"),
        rows = listOf(
            listApiRow("props", "items", "items", "List<NativeListItem>", "-", "推荐的数据驱动入口，每项描述 prefix、suffix、content 和 onClick。"),
            listApiRow("props", "size", "size", "NativeSize", "Medium", "列表尺寸；Compose 侧额外支持 Tiny，以便和其他 NativeUI 组件尺寸系统一致。"),
            listApiRow("props", "bordered", "bordered", "Boolean", "false", "是否显示外边框。"),
            listApiRow("props", "clickable", "clickable", "Boolean", "false", "列表项是否显示可点击指针样式；不会自动触发点击，业务动作使用 item 的 onClick。"),
            listApiRow("props", "hoverable", "hoverable", "Boolean", "false", "列表项是否有悬浮背景。"),
            listApiRow("props", "showDivider", "showDivider", "Boolean", "true", "是否显示列表项之间的分割线。"),
            listApiRow("props", "header", "header", "@Composable BoxScope.() -> Unit", "null", "列表头部 slot。"),
            listApiRow("props", "footer", "footer", "@Composable BoxScope.() -> Unit", "null", "列表底部 slot。"),
            listApiRow("props", "style", "style", "NativeListStyle", "NativeListStyle()", "按 root、header、item、prefix、main、suffix、footer 公开 part 和列表状态解析局部 Modifier。"),
            listApiRow("props", "interactions", "interactions", "NativeListInteractions", "NativeListInteractions()", "按 item key/index 为列表项各公开 part 解析语义交互；兼容 item 点击先执行。"),
            listApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "ListItem / Slots / Theme",
        titleKey = listApiSectionKey("usage"),
        rows = listOf(
            listApiRow("usage", "itemKey", "NativeListItem.key", "Any?", "null", "列表项稳定 key，主要用于交互状态记忆。"),
            listApiRow("usage", "itemOnClick", "NativeListItem.onClick", "(() -> Unit)?", "null", "列表项点击回调；只有提供 onClick 的条目才会响应点击。"),
            listApiRow("usage", "itemPrefix", "NativeListItem.prefix", "@Composable RowScope.() -> Unit", "null", "列表项首部内容。"),
            listApiRow("usage", "itemSuffix", "NativeListItem.suffix", "@Composable RowScope.() -> Unit", "null", "列表项尾部内容。"),
            listApiRow("usage", "itemContent", "NativeListItem.content", "@Composable ColumnScope.() -> Unit", "-", "列表项主内容。"),
            listApiRow("usage", "dsl", "NativeList { item(...) }", "DSL", "-", "便利用法，适合直接在 Compose 中声明静态列表。"),
            listApiRow("usage", "tokens", "NativeComponentThemeOverrides.list", "((NativeListTokens) -> NativeListTokens)?", "null", "可覆盖文字、背景、悬浮色、边框、圆角、padding 和字号 token。"),
            listApiRow("usage", "thing", "Thing usage", "-", "-", "List 官方示例使用 Thing；Compose 侧可直接用 NativeThing 组合标题、描述、头像、操作和附加信息。"),
            listApiRow("usage", "methods", "Methods", "-", "-", "List 没有命令式方法。"),
        ),
    )

    DocApiSection(
        title = "NativeReorderableList",
        titleKey = listApiSectionKey("reorderable"),
        rows = listOf(
            listApiRow("reorderable", "items", "items / key", "List<T> / (T) -> Any", "-", "数据与唯一稳定 key；重排期间通过 LazyColumn key 保留子项状态。"),
            listApiRow("reorderable", "move", "onMove", "(Int, Int) -> Unit", "null", "受控模式的最终移动回调；未提供时列表保留内部顺序。"),
            listApiRow("reorderable", "order", "onOrderChange", "(List<T>) -> Unit", "null", "最终顺序回调，受控和非受控模式都会触发。"),
            listApiRow("reorderable", "handle", "dragHandleOnly", "Boolean", "false", "为 true 时只有 itemContent 提供的 dragHandle 可开始拖拽；否则整个 item 可拖拽。"),
            listApiRow("reorderable", "disabled", "isItemEnabled", "(T) -> Boolean", "{ true }", "禁用项不能由指针或键盘开始移动，但可被普通项换位。"),
            listApiRow("reorderable", "fixed", "isItemFixed", "(T) -> Boolean", "{ false }", "固定项不能移动，也不能被其他项跨越。"),
            listApiRow("reorderable", "callbacks", "onDragStart / Move / Cancel / End", "(NativeReorderEvent<T>) -> Unit", "null", "统一的拖拽生命周期，事件包含起点、终点和 Pointer/Keyboard 触发来源。"),
            listApiRow("reorderable", "scroll", "edgeAutoScrollThreshold", "Dp", "48.dp", "指针进入垂直视口边缘后自动滚动。"),
            listApiRow("reorderable", "keyboard", "keyboard", "built-in", "Ctrl/Alt + Up/Down", "焦点位于 item 或 handle 时使用 Ctrl/Alt 加方向键移动。"),
        ),
    )
}

private fun listCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = listDemoTitleKey(id),
    descriptionKey = listDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun ListBasicDemo() {
    NativeList(
        header = { Text("hhh") },
        footer = { Text("fff") },
    ) {
        item(
            prefix = { NativeButton(text = "Prefix") {} },
            suffix = { NativeButton(text = "Suffix") {} },
        ) {
            NativeThing(title = "Thing", titleExtra = "extra", description = "description") {
                Text("Biu")
                Text("Biu")
                Text("Biu")
            }
        }
        item {
            NativeThing(title = "Thing", titleExtra = "extra", description = "description")
        }
    }
}

@Composable
private fun ListHoverableDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    NativeList(hoverable = true, clickable = true) {
        item(
            key = "meet",
            onClick = {
                onPushMessage(NativeMessageItem(content = "相见恨晚", type = NativeMessageType.Info))
            },
        ) {
            SongListContent(
                title = "相见恨晚",
                tags = listOf("暑夜", "晚春"),
                lines = listOf("奋勇呀然后休息呀", "完成你伟大的人生"),
            )
        }
        item(
            key = "time",
            onClick = {
                onPushMessage(NativeMessageItem(content = "他在时间门外", type = NativeMessageType.Info))
            },
        ) {
            SongListContent(
                title = "他在时间门外",
                tags = listOf("环形公路", "潜水艇司机"),
                lines = listOf("最新的打印机", "复制着彩色傀儡", "早上好我的罐头先生", "让他带你去被工厂敲击"),
            )
        }
    }
}

@Composable
private fun ListBorderDemo() {
    NativeList(
        bordered = true,
        header = { Text("hhh") },
        footer = { Text("fff") },
    ) {
        item(
            prefix = { NativeButton(text = "Prefix") {} },
            suffix = { NativeButton(text = "Suffix") {} },
        ) {
            NativeThing(title = "Thing", titleExtra = "extra", description = "description") {
                Text("Biu")
                Text("Biu")
                Text("Biu")
            }
        }
        item(
            suffix = { NativeButton(text = "Suffix") {} },
        ) {
            NativeThing(title = "Thing", titleExtra = "extra", description = "description") {
                Text("Biu")
                Text("Biu")
                Text("Biu")
            }
        }
    }
}

@Composable
private fun ListThemeDemo() {
    val palette = NativeThemeDefaults.palette
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    list = { tokens ->
                        tokens.copy(
                            color = if (palette.isDark) Color(0xFF1D1F1F) else Color(0xFFF7FBF8),
                            colorHover = if (palette.isDark) Color(0xFF252929) else Color(0xFFEFF7F1),
                            borderColor = palette.primary.copy(alpha = 0.45f),
                            borderRadius = 6.dp,
                            itemPaddingHorizontal = 16.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeList(
            bordered = true,
            hoverable = true,
            clickable = true,
            size = NativeSize.Small,
        ) {
            item(
                prefix = { NativeAvatar(text = "A", round = true) },
                suffix = {
                    NativeButton(
                        text = "查看",
                        type = NativeButtonType.Primary,
                        level = NativeButtonLevel.Tertiary,
                        size = NativeSize.Small,
                    ) {}
                },
            ) {
                NativeThing(title = "自定义主题", description = "覆盖 list token 后，边框、悬浮色和间距会一起变化。")
            }
            item(
                prefix = { NativeAvatar(text = "B", round = true) },
                suffix = { NativeTag(size = NativeSize.Small, bordered = false) { NativeTagText("Ready") } },
            ) {
                NativeThing(title = "组合内容", description = "ListItem 的 prefix、suffix 和主内容都保持自然布局。")
            }
        }
    }
}

internal data class ReorderDemoItem(
    val id: String,
    val labelKey: String,
    val ordinal: Int? = null,
    val fixed: Boolean = false,
    val disabled: Boolean = false,
)

internal fun reorderDemoInitialItems(): List<ReorderDemoItem> = buildList {
    add(ReorderDemoItem(id = "profile", labelKey = "profile"))
    add(ReorderDemoItem(id = "security", labelKey = "security", fixed = true))
    add(ReorderDemoItem(id = "notifications", labelKey = "notifications"))
    add(ReorderDemoItem(id = "archive", labelKey = "archive", disabled = true))
    add(ReorderDemoItem(id = "integrations", labelKey = "integrations"))
    (6..24).forEach { index ->
        add(
            ReorderDemoItem(
                id = "workspace-$index",
                labelKey = "generated",
                ordinal = index,
            ),
        )
    }
}

internal fun reorderDemoRefreshItems(
    items: List<ReorderDemoItem>,
    refreshVersion: Int,
): List<ReorderDemoItem> {
    require(refreshVersion > 0) { "refreshVersion must be positive" }
    val targetIndex = items.indexOfFirst { item -> !item.fixed && !item.disabled }
    if (targetIndex < 0) return items
    return items.toMutableList().apply {
        this[targetIndex] = this[targetIndex].copy(id = "external-$refreshVersion")
    }
}

private enum class ReorderDemoLifecycle(val messageKey: String) {
    Started("started"),
    Moving("moving"),
    Canceled("canceled"),
    Completed("completed"),
}

private fun ReorderDemoItem.localizedLabel(locale: NativeLocale): String {
    return locale.demoMessage(
        key = "demo.list.reorderableSample.$labelKey",
        args = ordinal?.let { index -> mapOf("index" to index) } ?: emptyMap(),
        fallback = ordinal?.let { index -> "Item $index" } ?: labelKey,
    )
}

@Composable
private fun ListReorderableDemo() {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    var order by remember { mutableStateOf(reorderDemoInitialItems()) }
    var lastEvent by remember { mutableStateOf<NativeReorderEvent<ReorderDemoItem>?>(null) }
    var lastLifecycle by remember { mutableStateOf<ReorderDemoLifecycle?>(null) }
    var refreshVersion by remember { mutableIntStateOf(0) }
    var refreshRequest by remember { mutableIntStateOf(0) }
    var refreshDuringNextPointerDrag by remember { mutableStateOf(false) }

    fun applyExternalRefresh() {
        refreshVersion += 1
        order = reorderDemoRefreshItems(order, refreshVersion)
    }

    LaunchedEffect(refreshRequest) {
        if (refreshRequest == 0) return@LaunchedEffect
        delay(350)
        applyExternalRefresh()
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NativeButton(
                text = locale.demoMessage(
                    "demo.list.reorderableSample.refreshNow",
                    fallback = "立即刷新 key",
                ),
                size = NativeSize.Small,
                onClick = ::applyExternalRefresh,
            )
            NativeSwitch(
                value = refreshDuringNextPointerDrag,
                onUpdateValue = { value -> refreshDuringNextPointerDrag = value == true },
            )
            Text(
                text = locale.demoMessage(
                    "demo.list.reorderableSample.refreshDuringDrag",
                    fallback = "下次 Pointer 拖拽中刷新",
                ),
                color = palette.text,
                modifier = Modifier.weight(1f),
            )
        }
        NativeReorderableList(
            items = order,
            key = ReorderDemoItem::id,
            modifier = Modifier.fillMaxWidth().height(260.dp).border(1.dp, palette.border),
            dragHandleOnly = true,
            isItemEnabled = { !it.disabled },
            isItemFixed = ReorderDemoItem::fixed,
            onMove = { from, to ->
                order = order.toMutableList().apply { add(to, removeAt(from)) }
            },
            onDragStart = { event ->
                lastEvent = event
                lastLifecycle = ReorderDemoLifecycle.Started
                if (
                    refreshDuringNextPointerDrag &&
                    event.trigger == NativeReorderTrigger.Pointer
                ) {
                    refreshDuringNextPointerDrag = false
                    refreshRequest += 1
                }
            },
            onDragMove = { event ->
                lastEvent = event
                lastLifecycle = ReorderDemoLifecycle.Moving
            },
            onDragCancel = { event ->
                lastEvent = event
                lastLifecycle = ReorderDemoLifecycle.Canceled
            },
            onDragEnd = { event ->
                lastEvent = event
                lastLifecycle = ReorderDemoLifecycle.Completed
            },
        ) { item, dragHandle ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .background(palette.card)
                    .border(0.5.dp, palette.border)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                dragHandle()
                Text(
                    text = item.localizedLabel(locale),
                    color = if (item.disabled) palette.textDisabled else palette.text,
                    modifier = Modifier.weight(1f),
                )
                when {
                    item.fixed -> NativeTag(size = NativeSize.Small, bordered = false) {
                        NativeTagText(locale.demoMessage("demo.list.reorderableSample.fixed", fallback = "固定"))
                    }
                    item.disabled -> NativeTag(size = NativeSize.Small) {
                        NativeTagText(locale.demoMessage("demo.list.reorderableSample.disabled", fallback = "禁用"))
                    }
                }
            }
        }
        val status = lastEvent?.let { event ->
            val lifecycle = lastLifecycle?.let { value ->
                locale.demoMessage(
                    "demo.list.reorderableSample.lifecycle.${value.messageKey}",
                    fallback = value.messageKey,
                )
            }.orEmpty()
            val trigger = when (event.trigger) {
                NativeReorderTrigger.Pointer -> locale.demoMessage(
                    "demo.list.reorderableSample.trigger.pointer",
                    fallback = "Pointer",
                )
                NativeReorderTrigger.Keyboard -> locale.demoMessage(
                    "demo.list.reorderableSample.trigger.keyboard",
                    fallback = "Keyboard",
                )
            }
            locale.demoMessage(
                "demo.list.reorderableSample.eventResult",
                args = mapOf(
                    "lifecycle" to lifecycle,
                    "item" to event.item.localizedLabel(locale),
                    "from" to event.fromIndex,
                    "to" to event.toIndex,
                    "trigger" to trigger,
                ),
                fallback = "{lifecycle}: {item}: {from} -> {to}; {trigger}",
            )
        } ?: locale.demoMessage("demo.list.reorderableSample.noMove", fallback = "尚未移动")
        Text(
            locale.demoMessage(
                "demo.list.reorderableSample.status",
                args = mapOf("status" to status),
                fallback = "移动结果：{status}",
            ),
            color = palette.textMuted,
        )
        if (refreshVersion > 0) {
            Text(
                text = locale.demoMessage(
                    "demo.list.reorderableSample.refreshStatus",
                    args = mapOf("version" to refreshVersion),
                    fallback = "外部刷新 #{version}：数量不变，key 集合已更新",
                ),
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun SongListContent(
    title: String,
    tags: List<String>,
    lines: List<String>,
) {
    NativeThing(title = title) {
        NativeSpace(align = NativeSpaceAlign.Center) {
            tags.forEach { tag ->
                NativeTag(type = NativeTagType.Info, size = NativeSize.Small, bordered = false) {
                    NativeTagText(tag)
                }
            }
        }
        lines.forEach { line -> Text(line) }
    }
}

private fun listBasicCode(): String = """
    NativeList(
        header = { Text("hhh") },
        footer = { Text("fff") }
    ) {
        item(
            prefix = { NativeButton(text = "Prefix") {} },
            suffix = { NativeButton(text = "Suffix") {} }
        ) {
            // NativeThing 可直接组合标题、描述和正文。
            NativeThing(title = "Thing", titleExtra = "extra", description = "description") {
                Text("Biu")
                Text("Biu")
                Text("Biu")
            }
        }
        item {
            NativeThing(title = "Thing", titleExtra = "extra", description = "description")
        }
    }
""".trimIndent()

private fun listHoverableCode(): String = """
    NativeList(hoverable = true, clickable = true) {
        item(
            key = "meet",
            onClick = { messageHost.info("相见恨晚") }
        ) {
            SongListContent(
                title = "相见恨晚",
                tags = listOf("暑夜", "晚春"),
                lines = listOf("奋勇呀然后休息呀", "完成你伟大的人生")
            )
        }
        item(
            key = "time",
            onClick = { messageHost.info("他在时间门外") }
        ) {
            SongListContent(
                title = "他在时间门外",
                tags = listOf("环形公路", "潜水艇司机"),
                lines = listOf("最新的打印机", "复制着彩色傀儡", "早上好我的罐头先生", "让他带你去被工厂敲击")
            )
        }
    }
""".trimIndent()

private fun listBorderCode(): String = """
    NativeList(
        bordered = true,
        header = { Text("hhh") },
        footer = { Text("fff") }
    ) {
        item(
            prefix = { NativeButton(text = "Prefix") {} },
            suffix = { NativeButton(text = "Suffix") {} }
        ) {
            NativeThing(title = "Thing", titleExtra = "extra", description = "description") {
                Text("Biu")
                Text("Biu")
                Text("Biu")
            }
        }
        item(suffix = { NativeButton(text = "Suffix") {} }) {
            NativeThing(title = "Thing", titleExtra = "extra", description = "description")
        }
    }
""".trimIndent()

private fun listThemeCode(): String = """
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    list = { tokens ->
                        tokens.copy(
                            color = Color(0xFFF4FBF6),
                            colorHover = Color(0xFFE6F6EC),
                            borderRadius = 6.dp,
                            itemPaddingHorizontal = 16.dp
                        )
                    }
                )
            )
        )
    ) {
        NativeList(
            bordered = true,
            hoverable = true,
            clickable = true,
            size = NativeSize.Small
        ) {
            item(
                prefix = { NativeAvatar(text = "A", round = true) },
                suffix = {
                    NativeButton(
                        text = "查看",
                        type = NativeButtonType.Primary,
                        level = NativeButtonLevel.Tertiary,
                        size = NativeSize.Small
                    ) {}
                }
            ) {
                NativeThing(title = "自定义主题", description = "覆盖 list token 后，边框、悬浮色和间距会一起变化。")
            }
            item(
                prefix = { NativeAvatar(text = "B", round = true) },
                suffix = { NativeTag(size = NativeSize.Small, bordered = false) { NativeTagText("Ready") } }
            ) {
                NativeThing(title = "组合内容", description = "ListItem 的 prefix、suffix 和主内容都保持自然布局。")
            }
        }
    }
""".trimIndent()

private fun listReorderableCode(): String = """
val initialItems = remember {
    List(24) { index ->
        ReorderItem(
            id = "item-${'$'}index",
            label = "Item ${'$'}{index + 1}",
            fixed = index == 1,
            disabled = index == 3,
        )
    }
}
var items by remember { mutableStateOf(initialItems) }
var lastEvent by remember {
    mutableStateOf<NativeReorderEvent<ReorderItem>?>(null)
}

NativeReorderableList(
    items = items,
    key = { it.id },
    dragHandleOnly = true,
    isItemEnabled = { !it.disabled },
    isItemFixed = { it.fixed },
    onMove = { from, to ->
        items = items.toMutableList().apply {
            add(to, removeAt(from))
        }
    },
    onDragCancel = { event -> lastEvent = event },
    onDragEnd = { event -> lastEvent = event },
) { item, dragHandle ->
    NativeList(
        items = listOf(
            NativeListItem(
                key = item.id,
                prefix = { dragHandle() },
                content = { Text(item.label) },
            ),
        ),
    )
}

NativeButton(text = "Refresh external keys") {
    items = refreshKeysWithoutChangingOrder(items)
}
Text(lastEvent?.let { event ->
    "${'$'}{event.trigger}: ${'$'}{event.fromIndex} -> ${'$'}{event.toIndex}"
} ?: "No move yet")
""".trimIndent()

package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.*

private data class CustomizationTableRow(
    val id: Int,
    val name: String,
    val status: String,
)

@Composable
internal fun transferCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val palette = NativeThemeDefaults.palette
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    val options = remember {
        listOf(
            NativeTransferOption("Design", "design"),
            NativeTransferOption("Frontend", "frontend"),
            NativeTransferOption("Backend", "backend"),
            NativeTransferOption("Quality", "quality"),
            NativeTransferOption("Disabled", "disabled", disabled = true),
        )
    }
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.transfer.card.title", fallback = "Transfer 个性化"),
        description = locale.demoMessage(
            "demo.customization.transfer.card.description",
            fallback = "覆盖双面板 anatomy、checked/side 状态与 side + optionValue 交互 identity。",
        ),
        code = { transferCustomizationCode() },
    ) {
        var value by remember { mutableStateOf<List<Any>>(listOf("design")) }
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.transfer.tokens.title", fallback = "局部 Transfer token"),
                description = locale.demoMessage(
                    "demo.customization.transfer.tokens.description",
                    fallback = "只覆盖当前 Provider 子树的边框、列表背景、hover 与关闭按钮颜色。",
                ),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                transfer = { tokens ->
                                    tokens.copy(
                                        border = Color(0xFF0F766E),
                                        divider = Color(0x660F766E),
                                        itemHover = Color(0x1A14B8A6),
                                        closeIconHover = Color(0xFF0F766E),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeTransfer(
                        value = value,
                        onUpdateValue = { value = it },
                        options = options,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.transfer.style.title", fallback = "面板与 keyed item 状态样式"),
                description = locale.demoMessage(
                    "demo.customization.transfer.style.description",
                    fallback = "item/checkbox/label/close 可读取 side、checked、disabled、hovered 与 optionValue。",
                ),
            ) {
                NativeTransfer(
                    value = value,
                    onUpdateValue = { value = it },
                    options = options,
                    modifier = Modifier.fillMaxWidth(),
                    style = NativeTransferStyle(
                        root = NativeTransferPartStyle {
                            Modifier.border(1.dp, Color(0xFF64748B), RoundedCornerShape(7.dp))
                        },
                        sourcePanel = NativeTransferPartStyle { Modifier.background(Color(0x0F0891B2)) },
                        targetPanel = NativeTransferPartStyle { Modifier.background(Color(0x0FE11D48)) },
                        item = NativeTransferPartStyle { state ->
                            Modifier.background(
                                when {
                                    state.disabled -> Color(0x0F64748B)
                                    state.checked && state.side == NativeTransferListSide.Target -> Color(0x22E11D48)
                                    state.checked -> Color(0x220891B2)
                                    state.hovered -> Color(0x140F766E)
                                    else -> Color.Transparent
                                },
                                RoundedCornerShape(5.dp),
                            )
                        },
                        label = NativeTransferPartStyle { state ->
                            Modifier.border(
                                width = if (state.checked) 1.dp else 0.dp,
                                color = if (state.checked) Color(0x660891B2) else Color.Transparent,
                                shape = RoundedCornerShape(4.dp),
                            )
                        },
                        close = NativeTransferPartStyle { state ->
                            Modifier.background(
                                if (state.hovered) Color(0x22E11D48) else Color.Transparent,
                                RoundedCornerShape(10.dp),
                            )
                        },
                    ),
                )
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.transfer.interactions.title", fallback = "side + optionValue 事件"),
                description = locale.demoMessage(
                    "demo.customization.transfer.interactions.description",
                    fallback = "选择或移除先执行，再派发命中 part；consume 只阻止继续传播到 root。",
                ),
            ) {
                NativeTransfer(
                    value = value,
                    onUpdateValue = { value = it },
                    options = options,
                    modifier = Modifier.fillMaxWidth(),
                    interactions = NativeTransferInteractions(
                        root = NativeInteractions(
                            onContextClick = {
                                status = locale.demoMessage(
                                    "demo.customization.transfer.events.root",
                                    fallback = "Transfer root 右键",
                                )
                                it.consume()
                            },
                            onLongPress = {
                                status = locale.demoMessage(
                                    "demo.customization.transfer.events.long",
                                    fallback = "Transfer root 长按",
                                )
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        item = NativeTransferPartInteractions { scope ->
                            NativeInteractions(
                                onClick = {
                                    status = "${scope.side}:${scope.optionValue} selected=${scope.optionValue in value}"
                                    it.consume()
                                },
                            )
                        },
                        close = NativeTransferPartInteractions { scope ->
                            NativeInteractions(
                                onClick = {
                                    status = "close:${scope.optionValue} selected=${scope.optionValue in value}"
                                    it.consume()
                                },
                            )
                        },
                    ),
                )
                Text(
                    text = "${locale.demoMessage("demo.customization.event.label", fallback = "事件")}: $status",
                    color = palette.textMuted,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

private fun transferCustomizationCode(): String = """
var value by remember { mutableStateOf<List<Any>>(listOf("design")) }

NativeTransfer(
    value = value,
    onUpdateValue = { value = it },
    options = options,
    style = NativeTransferStyle(
        item = NativeTransferPartStyle { state ->
            Modifier.background(
                if (state.checked) Color(0x220891B2) else Color.Transparent,
                RoundedCornerShape(5.dp),
            )
        },
    ),
    interactions = NativeTransferInteractions(
        item = NativeTransferPartInteractions { scope ->
            NativeInteractions(onClick = {
                println("${'$'}{scope.side}:${'$'}{scope.optionValue}")
            })
        },
        close = NativeTransferPartInteractions { scope ->
            NativeInteractions(onClick = {
                // The built-in removal has already updated value.
                println("removed=${'$'}{scope.optionValue !in value}")
                it.consume()
            })
        },
    ),
)
""".trimIndent()

@Composable
internal fun treeCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val palette = NativeThemeDefaults.palette
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    val data = remember {
        listOf(
            NativeTreeOption(
                key = "src",
                label = "src",
                children = listOf(
                    NativeTreeOption("commonMain", "commonMain"),
                    NativeTreeOption("desktopMain", "desktopMain"),
                    NativeTreeOption("androidMain", "androidMain"),
                ),
            ),
            NativeTreeOption(
                key = "docs",
                label = "docs",
                children = listOf(
                    NativeTreeOption("spec", "V4_CUSTOMIZATION_SPEC.md"),
                    NativeTreeOption("memory", "DEVELOPMENT_MEMORY.md", checkboxDisabled = true),
                ),
            ),
        )
    }
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.tree.card.title", fallback = "Tree 个性化"),
        description = locale.demoMessage(
            "demo.customization.tree.card.description",
            fallback = "覆盖九个公开 part、nodeKey + level 身份和节点/拖放状态。",
        ),
        code = { treeCustomizationCode() },
    ) {
        var checkedKeys by remember { mutableStateOf<List<Any>>(listOf("commonMain")) }
        var selectedKeys by remember { mutableStateOf<List<Any>>(emptyList()) }
        var expandedKeys by remember { mutableStateOf<List<Any>>(listOf("src", "docs")) }
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.tree.tokens.title", fallback = "局部 Tree token"),
                description = locale.demoMessage(
                    "demo.customization.tree.tokens.description",
                    fallback = "只覆盖当前 Provider 子树的 hover、active、箭头与拖放标记颜色。",
                ),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                tree = { tokens ->
                                    tokens.copy(
                                        nodeHover = Color(0x1614B8A6),
                                        nodeActive = Color(0x2414B8A6),
                                        arrow = Color(0xFF0F766E),
                                        dropMark = Color(0xFFE11D48),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeTree(
                        data = data,
                        blockLine = true,
                        checkable = true,
                        expandedKeys = expandedKeys,
                        checkedKeys = checkedKeys,
                        onUpdateExpandedKeys = { next, _, _ -> expandedKeys = next },
                        onUpdateCheckedKeys = { next, _, _ -> checkedKeys = next },
                    )
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.tree.style.title", fallback = "keyed node 状态样式"),
                description = locale.demoMessage(
                    "demo.customization.tree.style.description",
                    fallback = "node/label/checkbox 可读取 selected、expanded、checked、indeterminate、pending、highlighted 与 level。",
                ),
            ) {
                NativeTree(
                    data = data,
                    blockLine = true,
                    checkable = true,
                    expandedKeys = expandedKeys,
                    checkedKeys = checkedKeys,
                    selectedKeys = selectedKeys,
                    onUpdateExpandedKeys = { next, _, _ -> expandedKeys = next },
                    onUpdateCheckedKeys = { next, _, _ -> checkedKeys = next },
                    onUpdateSelectedKeys = { next, _, _ -> selectedKeys = next },
                    style = NativeTreeStyle(
                        root = NativeTreePartStyle {
                            Modifier.border(1.dp, Color(0xFF64748B), RoundedCornerShape(7.dp))
                        },
                        node = NativeTreePartStyle { state ->
                            Modifier.background(
                                when {
                                    state.disabled -> Color(0x0F64748B)
                                    state.selected -> Color(0x2414B8A6)
                                    state.pending -> Color(0x181D4ED8)
                                    state.hovered -> Color(0x140F766E)
                                    else -> Color.Transparent
                                },
                                RoundedCornerShape(5.dp),
                            )
                        },
                        label = NativeTreePartStyle { state ->
                            Modifier.border(
                                width = if (state.checked) 1.dp else 0.dp,
                                color = if (state.checked) Color(0x880F766E) else Color.Transparent,
                                shape = RoundedCornerShape(4.dp),
                            )
                        },
                        checkbox = NativeTreePartStyle { state ->
                            Modifier.background(
                                if (state.indeterminate) Color(0x221D4ED8) else Color.Transparent,
                                RoundedCornerShape(4.dp),
                            )
                        },
                    ),
                )
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.tree.interactions.title", fallback = "nodeKey + level 事件"),
                description = locale.demoMessage(
                    "demo.customization.tree.interactions.description",
                    fallback = "选择/勾选/展开和 nodeProps 先执行，再派发命中 part；拖拽释放不会误触发点击。",
                ),
            ) {
                NativeTree(
                    data = data,
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                    blockLine = true,
                    checkable = true,
                    draggable = true,
                    virtualScroll = true,
                    expandedKeys = expandedKeys,
                    checkedKeys = checkedKeys,
                    selectedKeys = selectedKeys,
                    onUpdateExpandedKeys = { next, _, _ -> expandedKeys = next },
                    onUpdateCheckedKeys = { next, _, _ -> checkedKeys = next },
                    onUpdateSelectedKeys = { next, _, _ -> selectedKeys = next },
                    interactions = NativeTreeInteractions(
                        root = NativeInteractions(
                            onContextClick = {
                                status = locale.demoMessage(
                                    "demo.customization.tree.events.root",
                                    fallback = "Tree root 右键",
                                )
                                it.consume()
                            },
                            onLongPress = {
                                status = locale.demoMessage(
                                    "demo.customization.tree.events.long",
                                    fallback = "Tree root 长按",
                                )
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        node = NativeTreePartInteractions { scope ->
                            NativeInteractions(
                                onClick = {
                                    status = "node:${scope.nodeKey} level=${scope.level} selected=${scope.nodeKey in selectedKeys}"
                                    it.consume()
                                },
                            )
                        },
                        checkbox = NativeTreePartInteractions { scope ->
                            NativeInteractions(
                                onClick = {
                                    status = "checkbox:${scope.nodeKey} checked=${scope.nodeKey in checkedKeys}"
                                    it.consume()
                                },
                            )
                        },
                    ),
                )
                Text(
                    text = "${locale.demoMessage("demo.customization.event.label", fallback = "事件")}: $status",
                    color = palette.textMuted,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

private fun treeCustomizationCode(): String = """
var selectedKeys by remember { mutableStateOf<List<Any>>(emptyList()) }

NativeTree(
    data = data,
    blockLine = true,
    selectedKeys = selectedKeys,
    onUpdateSelectedKeys = { next, _, _ -> selectedKeys = next },
    style = NativeTreeStyle(
        node = NativeTreePartStyle { state ->
            Modifier.background(
                if (state.selected) Color(0x2414B8A6) else Color.Transparent,
                RoundedCornerShape(5.dp),
            )
        },
    ),
    interactions = NativeTreeInteractions(
        node = NativeTreePartInteractions { scope ->
            NativeInteractions(onClick = {
                // Built-in selection and nodeProps have already run.
                println("${'$'}{scope.nodeKey}:${'$'}{scope.level}")
                it.consume()
            })
        },
    ),
)
""".trimIndent()

@Composable
internal fun dataTableCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val palette = NativeThemeDefaults.palette
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    val rows = remember {
        listOf(
            CustomizationTableRow(1, "Compose", "ready"),
            CustomizationTableRow(2, "Android", "running"),
            CustomizationTableRow(3, "Web/Wasm", "ready"),
        )
    }
    val columns = remember {
        listOf(
            NativeDataTableColumn<CustomizationTableRow>(
                key = "selection",
                type = NativeDataTableColumnType.Selection,
                width = 48.dp,
            ),
            NativeDataTableColumn(
                key = "name",
                title = "Target",
                minWidth = 150.dp,
                value = { it.name },
            ),
            NativeDataTableColumn(
                key = "status",
                title = "Status",
                width = 120.dp,
                value = { it.status },
            ),
        )
    }
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.data-table.card.title", fallback = "DataTable 个性化"),
        description = locale.demoMessage(
            "demo.customization.data-table.card.description",
            fallback = "覆盖 14 个公开 part、rowKey + columnKey 身份，以及选择、行与单元格事件。",
        ),
        code = { dataTableCustomizationCode() },
    ) {
        var checkedKeys by remember { mutableStateOf<Set<Any>>(setOf(1)) }
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.data-table.tokens.title", fallback = "局部 DataTable token"),
                description = locale.demoMessage(
                    "demo.customization.data-table.tokens.description",
                    fallback = "只覆盖当前 Provider 子树的表头、行 hover、斑马纹和边框颜色。",
                ),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                dataTable = { tokens ->
                                    tokens.copy(
                                        borderColor = Color(0xFF0F766E),
                                        thColor = Color(0x1614B8A6),
                                        thColorHover = Color(0x2414B8A6),
                                        tdColorHover = Color(0x161D4ED8),
                                        tdColorStriped = Color(0x0F64748B),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeDataTable(
                        columns = columns,
                        data = rows,
                        rowKey = { it.id },
                        striped = true,
                    )
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.data-table.style.title", fallback = "row/cell 状态样式"),
                description = locale.demoMessage(
                    "demo.customization.data-table.style.description",
                    fallback = "row 使用稳定 rowKey，cell 使用 rowKey + columnKey；虚拟滚动和固定列也保持相同身份。",
                ),
            ) {
                NativeDataTable(
                    columns = columns,
                    data = rows,
                    rowKey = { it.id },
                    checkedRowKeys = checkedKeys,
                    onUpdateCheckedRowKeys = { next, _ -> checkedKeys = next },
                    style = NativeDataTableStyle(
                        root = NativeDataTablePartStyle {
                            Modifier.border(1.dp, Color(0xFF64748B), RoundedCornerShape(7.dp))
                        },
                        row = NativeDataTablePartStyle { state ->
                            Modifier.background(
                                when {
                                    state.selected -> Color(0x2414B8A6)
                                    state.hovered -> Color(0x141D4ED8)
                                    else -> Color.Transparent
                                },
                            )
                        },
                        cell = NativeDataTablePartStyle { state ->
                            Modifier.border(
                                width = if (state.columnKey == "status") 1.dp else 0.dp,
                                color = if (state.columnKey == "status") Color(0x660F766E) else Color.Transparent,
                            )
                        },
                    ),
                )
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.data-table.interactions.title", fallback = "rowKey + columnKey 事件"),
                description = locale.demoMessage(
                    "demo.customization.data-table.interactions.description",
                    fallback = "选择、展开、排序和 rowProps/onRowClick 先执行，再派发命中 part；loading 时不派发操作事件。",
                ),
            ) {
                NativeDataTable(
                    columns = columns,
                    data = rows,
                    rowKey = { it.id },
                    checkedRowKeys = checkedKeys,
                    onUpdateCheckedRowKeys = { next, _ -> checkedKeys = next },
                    onRowClick = { row -> status = "row:${row.id}" },
                    interactions = NativeDataTableInteractions(
                        root = NativeInteractions(
                            onContextClick = {
                                status = locale.demoMessage(
                                    "demo.customization.data-table.events.root",
                                    fallback = "DataTable root 右键",
                                )
                                it.consume()
                            },
                            onLongPress = {
                                status = locale.demoMessage(
                                    "demo.customization.data-table.events.long",
                                    fallback = "DataTable root 长按",
                                )
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        cell = NativeDataTablePartInteractions { scope ->
                            NativeInteractions(onClick = {
                                status = "cell:${scope.rowKey}/${scope.columnKey}"
                                it.consume()
                            })
                        },
                        selection = NativeDataTablePartInteractions { scope ->
                            NativeInteractions(onClick = {
                                status = "selection:${scope.rowKey} checked=${scope.rowKey in checkedKeys}"
                                it.consume()
                            })
                        },
                    ),
                )
                Text(
                    text = "${locale.demoMessage("demo.customization.event.label", fallback = "事件")}: $status",
                    color = palette.textMuted,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

private fun dataTableCustomizationCode(): String = """
NativeDataTable(
    columns = columns,
    data = rows,
    rowKey = { it.id },
    style = NativeDataTableStyle(
        row = NativeDataTablePartStyle { state ->
            Modifier.background(if (state.selected) selectedColor else Color.Transparent)
        },
        cell = NativeDataTablePartStyle { state ->
            Modifier.border(if (state.columnKey == "status") 1.dp else 0.dp, accent)
        },
    ),
    interactions = NativeDataTableInteractions(
        cell = NativeDataTablePartInteractions { scope ->
            NativeInteractions(onClick = {
                // rowProps/onRowClick has already run.
                println("${'$'}{scope.rowKey}/${'$'}{scope.columnKey}")
                it.consume()
            })
        },
    ),
)
""".trimIndent()

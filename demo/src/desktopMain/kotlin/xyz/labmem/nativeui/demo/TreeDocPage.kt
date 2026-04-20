package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeDropdown
import xyz.labmem.nativeui.components.NativeDropdownNode
import xyz.labmem.nativeui.components.NativeDropdownOption
import xyz.labmem.nativeui.components.NativeDropdownPlacement
import xyz.labmem.nativeui.components.NativeDropdownTrigger
import xyz.labmem.nativeui.components.NativeIcon
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.components.NativeTree
import xyz.labmem.nativeui.components.NativeTreeCheckStrategy
import xyz.labmem.nativeui.components.NativeTreeCheckboxPlacement
import xyz.labmem.nativeui.components.NativeTreeClickBehavior
import xyz.labmem.nativeui.components.NativeTreeDropEvent
import xyz.labmem.nativeui.components.NativeTreeNodeProps
import xyz.labmem.nativeui.components.NativeTreeOption
import xyz.labmem.nativeui.components.NativeTreeScrollPosition
import xyz.labmem.nativeui.components.nativeTreeOptionsFromMaps
import xyz.labmem.nativeui.components.rememberNativeTreeController
import xyz.labmem.nativeui.core.NativeDropPosition
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun TreePageAdvanced(
    onPushMessage: (NativeMessageItem) -> Unit,
) {
    DocPageHeader(
        title = "树 Tree",
        subtitle = "按 Naive UI Tree 主 demo 的顺序整理基础、筛选、拖拽、异步、文件树与节点事件。",
    )

    DocIntroSection(
        summary = "NativeTree 当前对齐的是 Compose Desktop 可直接落地的 Tree 能力：展开折叠、选择、多选、勾选、级联、过滤、自定义节点内容、异步加载、拖拽落点与节点事件。",
        notes = listOf(
            "示例顺序对照 naive-ui-ref/src/tree/demos/zhCN 的正式 demo。",
            "node-props 在 Compose 中收敛为 NativeTreeNodeProps，不伪造 HTMLAttributes。",
            "拖拽复用了项目的通用 NativeDropPosition / NativeDropInfo 模型，后续 Transfer 可直接复用。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序与交互对照 Naive UI Tree demo") {
        DocCardGrid {
            listOf(
                treeCard("基础用法", "block-line、expand-on-click 与 checkable 的基础树。", basicTreeCode()) {
                    NativeTree(
                        data = remember { createPhilosophyTree() },
                        blockLine = true,
                        defaultExpandedKeys = listOf("40", "41"),
                        expandOnClick = true,
                        checkable = true,
                    )
                },
                treeCard("自定义字段", "使用字段映射把非标准树数据转换为 TreeOption。", customFieldCode()) {
                    NativeTree(
                        data = remember {
                            nativeTreeOptionsFromMaps(
                                rawOptions = createMappedTreeData(),
                                keyField = "whateverKey",
                                labelField = "whateverLabel",
                                childrenField = "whateverChildren",
                            )
                        },
                        blockLine = true,
                        defaultExpandedKeys = listOf("40", "41"),
                    )
                },
                treeCard("多选节点", "对照 multiple.demo，分别演示非受控与受控多选。", multipleCode()) {
                    val data = remember { createPhilosophyTree() }
                    var selectedKeys by remember { mutableStateOf(listOf<Any>()) }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeTree(data = data, blockLine = true, multiple = true)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(NativeThemeDefaults.palette.border),
                        )
                        NativeTree(
                            data = data,
                            blockLine = true,
                            multiple = true,
                            selectedKeys = selectedKeys,
                            onUpdateSelectedKeys = { next, _, _ -> selectedKeys = next },
                        )
                    }
                },
                treeCard("级联选择", "cascade + checkable，对照 cascade.demo。", cascadeCode()) {
                    NativeTree(
                        data = remember { createPhilosophyTree() },
                        blockLine = true,
                        cascade = true,
                        checkable = true,
                        selectable = false,
                        defaultExpandedKeys = listOf("40", "4030", "403020"),
                        defaultCheckedKeys = listOf("40302010"),
                    )
                },
                treeCard("搜索", "pattern + show-irrelevant-nodes，对照 filter.demo。", filterCode()) {
                    var pattern by remember { mutableStateOf("") }
                    var showIrrelevantNodes by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeTextField(value = pattern, onValueChange = { pattern = it }, placeholder = "搜索")
                        NativeSwitch(
                            value = showIrrelevantNodes,
                            onUpdateValue = { showIrrelevantNodes = it as Boolean },
                            checkedContent = { Text("显示搜索无关的节点") },
                            uncheckedContent = { Text("隐藏搜索无关的节点") },
                        )
                        NativeTree(
                            data = remember { createFilterTree() },
                            blockLine = true,
                            pattern = pattern,
                            showIrrelevantNodes = showIrrelevantNodes,
                        )
                    }
                },
                treeCard("拖拽节点", "draggable + onDrop，对照 drag-drop.demo。", dragDropCode()) {
                    var data by remember { mutableStateOf(createPhilosophyTree()) }
                    var expandedKeys by remember { mutableStateOf(listOf<Any>()) }
                    var checkedKeys by remember { mutableStateOf(listOf<Any>()) }
                    NativeTree(
                        data = data,
                        blockLine = true,
                        checkable = true,
                        draggable = true,
                        expandedKeys = expandedKeys,
                        checkedKeys = checkedKeys,
                        onUpdateExpandedKeys = { next, _, _ -> expandedKeys = next },
                        onUpdateCheckedKeys = { next, _, _ -> checkedKeys = next },
                        onDrop = { event -> data = moveTreeNode(data, event) },
                    )
                },
                treeCard("大量数据", "virtual-scroll 与 scrollTo 控制，对照 virtual.demo。", virtualCode()) {
                    val controller = rememberNativeTreeController()
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NativeButton(text = "滚动", size = NativeSize.Small, onClick = { controller.scrollTo("45362710") })
                            NativeButton(text = "滚动到指定位置", size = NativeSize.Small, onClick = { controller.scrollTo(NativeTreeScrollPosition.Bottom) })
                            NativeButton(text = "滚动到指定 Index", size = NativeSize.Small, onClick = { controller.scrollToIndex(100) })
                            NativeButton(text = "滚动到指定距离", size = NativeSize.Small, onClick = { controller.scrollToTop(400) })
                        }
                        NativeTree(
                            data = remember { createLargeTree() },
                            modifier = Modifier.height(320.dp),
                            controller = controller,
                            blockLine = true,
                            defaultExpandAll = true,
                            virtualScroll = true,
                        )
                    }
                },
                treeCard("异步加载", "on-load、draggable、check-strategy 与 cascade 联动。", asyncCode()) {
                    var data by remember { mutableStateOf(createAsyncTree()) }
                    var expandedKeys by remember { mutableStateOf(listOf<Any>()) }
                    var checkedKeys by remember { mutableStateOf(listOf<Any>()) }
                    var checkStrategy by remember { mutableStateOf(NativeTreeCheckStrategy.All) }
                    var cascade by remember { mutableStateOf(true) }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        checkStrategyButtons(value = checkStrategy, onValueChange = { checkStrategy = it })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            NativeSwitch(value = cascade, onUpdateValue = { cascade = it as Boolean })
                            Text("Cascade", color = NativeThemeDefaults.palette.textMuted)
                        }
                        NativeTree(
                            data = data,
                            blockLine = true,
                            checkable = true,
                            draggable = true,
                            expandedKeys = expandedKeys,
                            checkedKeys = checkedKeys,
                            checkStrategy = checkStrategy,
                            cascade = cascade,
                            allowCheckingNotLoaded = cascade,
                            expandOnClick = true,
                            onLoad = { option ->
                                delay(1000)
                                data = appendAsyncChildren(data, option.key)
                                true
                            },
                            onDrop = { event -> data = moveTreeNode(data, event) },
                            onUpdateExpandedKeys = { next, _, _ -> expandedKeys = next },
                            onUpdateCheckedKeys = { next, _, _ -> checkedKeys = next },
                        )
                        Text(text = checkedKeys.joinToString(prefix = "[", postfix = "]"), color = NativeThemeDefaults.palette.textMuted)
                    }
                },
                treeCard("禁用节点", "disabled 与 checkboxDisabled 节点仍保留开关图标行为。", disabledCode()) {
                    NativeTree(
                        data = remember { createDisabledTree() },
                        blockLine = true,
                        checkable = true,
                        defaultExpandAll = true,
                        cascade = true,
                        defaultCheckedKeys = listOf("1-1"),
                    )
                },
                treeCard("批量渲染", "render-prefix、render-label 与 render-suffix 批量渲染。", batchRenderCode()) {
                    NativeTree(
                        data = remember { createTreeWithLevel() },
                        blockLine = true,
                        selectable = false,
                        defaultExpandedKeys = listOf("40", "41"),
                        renderPrefix = { PrefixSuffixAction("Prefix-${treeDemoLevelFromKey(it.option.key)}") },
                        renderLabel = { state -> Text("${state.option.label} :)", color = NativeThemeDefaults.palette.text) },
                        renderSuffix = { PrefixSuffixAction("Suffix-${treeDemoLevelFromKey(it.option.key)}") },
                    )
                },
                treeCard("省略", "长文本节点使用 ellipsis 收敛，对照 ellipsis.demo。", ellipsisCode()) {
                    NativeTree(
                        data = remember { createEllipsisTree() },
                        ellipsis = true,
                        selectable = false,
                        defaultExpandedKeys = listOf("40", "41"),
                    )
                },
                treeCard("前缀与后缀", "节点前后都支持放操作内容，对照 prefix-and-suffix.demo。", prefixSuffixCode()) {
                    NativeTree(
                        data = remember { createPrefixSuffixTree() },
                        blockLine = true,
                        selectable = false,
                        defaultExpandedKeys = listOf("40", "41"),
                    )
                },
                treeCard("展开开关图标", "render-switcher-icon 支持统一或按展开态自定义。", switcherIconCode()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeTree(
                            data = remember { createPhilosophyTree() },
                            blockLine = true,
                            defaultExpandedKeys = listOf("40", "41"),
                            renderSwitcherIcon = { _, _, _ ->
                                NativeIcon(size = 14.dp) { DemoXIcon("ionicons5:ChevronForward", size = 14.dp) }
                            },
                        )
                        NativeTree(
                            data = remember { createPhilosophyTree() },
                            blockLine = true,
                            defaultExpandedKeys = listOf("40", "41"),
                            renderSwitcherIcon = { expanded, _, _ ->
                                NativeIcon(size = 14.dp) {
                                    DemoXIcon(
                                        key = if (expanded) "ionicons5:SunnyOutline" else "ionicons5:PlanetOutline",
                                        size = 14.dp,
                                    )
                                }
                            },
                        )
                    }
                },
                treeCard("文件树", "展开态切换文件夹图标，点击文件节点给出消息提示。", fileTreeCode()) {
                    var expandedKeys by remember { mutableStateOf(listOf<Any>()) }
                    NativeTree(
                        data = createFileTree(expandedKeys.toSet()),
                        blockLine = true,
                        expandOnClick = true,
                        expandedKeys = expandedKeys,
                        onUpdateExpandedKeys = { next, _, _ -> expandedKeys = next },
                        nodeProps = { option ->
                            NativeTreeNodeProps(
                                onClick = {
                                    if (option.children.isNullOrEmpty() && !option.disabled) {
                                        onPushMessage(NativeMessageItem(nextMessageId(), "[Click] ${option.label}", type = NativeMessageType.Info))
                                    }
                                },
                            )
                        },
                    )
                },
                treeCard("为节点绑定事件", "点击节点弹消息，右键打开手动下拉菜单。", nodePropsCode()) {
                    TreeNodeEventsDemo(onPushMessage = onPushMessage)
                },
                treeCard("连接线", "show-line 与 expand-on-click 联动，对照 show-line.demo。", showLineCode()) {
                    var showLine by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeSwitch(value = showLine, onUpdateValue = { showLine = it as Boolean })
                        NativeTree(
                            data = remember { createPhilosophyTree() },
                            showLine = showLine,
                            checkable = true,
                            expandOnClick = true,
                            selectable = true,
                            defaultExpandedKeys = listOf("40", "4030", "403020"),
                        )
                    }
                },
                treeCard("复选框位置", "checkbox-placement=right 对照 checkbox-placement.demo。", checkboxPlacementCode()) {
                    NativeTree(
                        data = remember { createPhilosophyTree() },
                        checkable = true,
                        blockNode = true,
                        checkboxPlacement = NativeTreeCheckboxPlacement.Right,
                        defaultExpandedKeys = listOf("40", "4030", "403020"),
                        defaultCheckedKeys = listOf("40302010"),
                    )
                },
                treeCard("自定义点击行为", "文件夹点击只展开，叶子节点保留默认选中行为。", overrideClickCode()) {
                    NativeTree(
                        data = remember { createFolderTree() },
                        blockLine = true,
                        overrideDefaultNodeClickBehavior = { option ->
                            if (option.children.isNullOrEmpty()) NativeTreeClickBehavior.Default
                            else NativeTreeClickBehavior.ToggleExpand
                        },
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeTree API",
        rows = listOf(
            DocApiRow("data", "List<NativeTreeOption>", "-", "树数据源。"),
            DocApiRow("blockLine / blockNode", "Boolean", "false", "整行点击与整块节点布局。"),
            DocApiRow("selectable / multiple / cancelable", "Boolean", "true / false / true", "选择行为配置。"),
            DocApiRow("checkable / cascade", "Boolean", "false / false", "勾选与级联勾选。"),
            DocApiRow("expandedKeys / defaultExpandedKeys", "List<Any>?", "emptyList()", "受控 / 非受控展开项。"),
            DocApiRow("checkedKeys / defaultCheckedKeys", "List<Any>?", "emptyList()", "受控 / 非受控勾选项。"),
            DocApiRow("selectedKeys / defaultSelectedKeys", "List<Any>?", "emptyList()", "受控 / 非受控选中项。"),
            DocApiRow("pattern / filter", "String / ((String, NativeTreeOption) -> Boolean)?", "\"\" / null", "搜索与自定义过滤。"),
            DocApiRow("showIrrelevantNodes", "Boolean", "true", "搜索时是否保留无关节点。"),
            DocApiRow("draggable / allowDrop", "Boolean / ((NativeDropInfo<NativeTreeOption>) -> Boolean)?", "false / null", "拖拽与落点校验。"),
            DocApiRow("onLoad", "suspend (NativeTreeOption) -> Boolean?", "null", "异步加载子节点。"),
            DocApiRow("renderLabel / renderPrefix / renderSuffix", "@Composable (NativeTreeRenderState) -> Unit", "null", "批量自定义节点渲染。"),
            DocApiRow("renderSwitcherIcon", "@Composable (expanded, selected, option) -> Unit", "null", "自定义开关图标。"),
            DocApiRow("nodeProps", "(NativeTreeOption) -> NativeTreeNodeProps", "null", "节点点击、双击、右键事件。"),
            DocApiRow("controller", "NativeTreeController?", "null", "focus / blur / scrollTo 控制器。"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateExpandedKeys", "(List<Any>, List<NativeTreeOption?>, NativeTreeExpandMeta) -> Unit", "null", "展开状态变化回调。"),
            DocApiRow("onUpdateCheckedKeys", "(List<Any>, List<NativeTreeOption?>, NativeTreeCheckMeta) -> Unit", "null", "勾选状态变化回调。"),
            DocApiRow("onUpdateSelectedKeys", "(List<Any>, List<NativeTreeOption?>, NativeTreeSelectMeta) -> Unit", "null", "选中状态变化回调。"),
            DocApiRow("onDragStart / onDragEnter / onDragOver / onDragLeave / onDragEnd", "(NativeTreeOption) -> Unit", "null", "拖拽阶段事件。"),
            DocApiRow("onDrop", "(NativeTreeDropEvent) -> Unit", "null", "拖拽落点回调。"),
        ),
    )
}

private fun treeCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

@Composable
private fun checkStrategyButtons(
    value: NativeTreeCheckStrategy,
    onValueChange: (NativeTreeCheckStrategy) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            NativeTreeCheckStrategy.All to "All",
            NativeTreeCheckStrategy.Parent to "Parent",
            NativeTreeCheckStrategy.Child to "Child",
        ).forEach { (strategy, label) ->
            NativeButton(
                text = label,
                size = NativeSize.Small,
                level = if (value == strategy) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                onClick = { onValueChange(strategy) },
            )
        }
    }
}

@Composable
private fun PrefixSuffixAction(text: String) {
    NativeButton(text = text, level = NativeButtonLevel.Text, size = NativeSize.Tiny, onClick = {})
}

@Composable
private fun TreeNodeEventsDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    var showDropdown by remember { mutableStateOf(false) }
    var dropdownOptions by remember { mutableStateOf<List<NativeDropdownNode>>(emptyList()) }
    var dropdownOffset by remember { mutableStateOf(Offset.Zero) }
    var rootBounds by remember { mutableStateOf<Rect?>(null) }
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { rootBounds = it.boundsInRoot() },
    ) {
        NativeTree(
            data = remember { createPhilosophyTree() },
            blockLine = true,
            defaultExpandedKeys = listOf("40", "41"),
            nodeProps = { option ->
                NativeTreeNodeProps(
                    onClick = {
                        onPushMessage(NativeMessageItem(nextMessageId(), "[Click] ${option.label}", type = NativeMessageType.Info))
                    },
                    onSecondaryClick = { absolute ->
                        val bounds = rootBounds ?: return@NativeTreeNodeProps
                        dropdownOffset = Offset(absolute.x - bounds.left, absolute.y - bounds.top)
                        dropdownOptions = listOf(option.toDropdownOption())
                        showDropdown = true
                    },
                )
            },
        )
        NativeDropdown(
            trigger = NativeDropdownTrigger.Manual,
            show = showDropdown,
            options = dropdownOptions,
            placement = NativeDropdownPlacement.BottomStart,
            xOffset = with(density) { dropdownOffset.x.toDp() },
            yOffset = with(density) { dropdownOffset.y.toDp() - 6.dp },
            onSelect = { _, option ->
                showDropdown = false
                onPushMessage(NativeMessageItem(nextMessageId(), "[Menu] ${option.label}", type = NativeMessageType.Info))
            },
            onClickOutside = { showDropdown = false },
        ) {
            Box(modifier = Modifier.align(Alignment.TopStart).size(1.dp))
        }
    }
}

private fun createPhilosophyTree(level: Int = 4, baseKey: String = ""): List<NativeTreeOption> {
    if (level <= 0) return emptyList()
    return List(6 - level) { index ->
        val key = "$baseKey$level$index"
        NativeTreeOption(
            key = key,
            label = philosophyLabel(level),
            children = createPhilosophyTree(level - 1, key).takeIf { it.isNotEmpty() },
        )
    }
}

private fun createTreeWithLevel(level: Int = 4, baseKey: String = ""): List<NativeTreeOption> {
    if (level <= 0) return emptyList()
    return List(6 - level) { index ->
        val key = "$baseKey$level$index"
        NativeTreeOption(
            key = key,
            label = philosophyLabel(level),
            children = createTreeWithLevel(level - 1, key).takeIf { it.isNotEmpty() },
        )
    }
}

private fun philosophyLabel(level: Int): String = when (level) {
    4 -> "道生一"
    3 -> "一生二"
    2 -> "二生三"
    1 -> "三生万物"
    else -> ""
}

private fun createLargeTree(level: Int = 4, baseKey: String = ""): List<NativeTreeOption> {
    if (level <= 0) return emptyList()
    return List(10 - level) { index ->
        val key = "$baseKey$level$index"
        NativeTreeOption(
            key = key,
            label = philosophyLabel(level),
            children = createLargeTree(level - 1, key).takeIf { it.isNotEmpty() },
        )
    }
}

private fun createMappedTreeData(): List<Map<String, Any?>> = createPhilosophyTree().map { it.toMappedTreeNode() }

private fun NativeTreeOption.toMappedTreeNode(): Map<String, Any?> = mapOf(
    "whateverKey" to key,
    "whateverLabel" to label,
    "whateverChildren" to children?.map { it.toMappedTreeNode() },
)

private fun createFilterTree(): List<NativeTreeOption> = listOf(
    NativeTreeOption(
        key = "0",
        label = "0",
        children = listOf(
            NativeTreeOption(
                key = "0-0",
                label = "0-0",
                children = listOf(
                    NativeTreeOption(key = "0-0-0", label = "0-0-0"),
                    NativeTreeOption(key = "0-0-1", label = "0-0-1"),
                ),
            ),
            NativeTreeOption(
                key = "0-1",
                label = "0-1",
                children = listOf(
                    NativeTreeOption(key = "0-1-0", label = "0-1-0"),
                    NativeTreeOption(key = "0-1-1", label = "0-1-1"),
                ),
            ),
        ),
    ),
    NativeTreeOption(
        key = "1",
        label = "1",
        children = listOf(
            NativeTreeOption(
                key = "1-0",
                label = "1-0",
                children = listOf(
                    NativeTreeOption(key = "1-0-0", label = "1-0-0"),
                    NativeTreeOption(key = "1-0-1", label = "1-0-1"),
                ),
            ),
            NativeTreeOption(
                key = "1-1",
                label = "1-1",
                children = listOf(
                    NativeTreeOption(key = "1-1-0", label = "1-1-0"),
                    NativeTreeOption(key = "1-1-1", label = "1-1-1"),
                ),
            ),
        ),
    ),
)

private fun createAsyncTree(): List<NativeTreeOption> = listOf(
    NativeTreeOption(key = 1, label = nextAsyncLabel(), isLeaf = false),
    NativeTreeOption(key = 2, label = nextAsyncLabel(), isLeaf = false),
)

private fun nextAsyncLabel(currentLabel: String? = null): String = when (currentLabel) {
    null -> "Out of Tao, One is born"
    "Out of Tao, One is born" -> "Out of One, Two"
    "Out of One, Two" -> "Out of Two, Three"
    "Out of Two, Three" -> "Out of Three, the created universe"
    else -> "Out of Tao, One is born"
}

private fun appendAsyncChildren(source: List<NativeTreeOption>, targetKey: Any): List<NativeTreeOption> {
    return source.map { option ->
        when {
            option.key == targetKey -> option.copy(
                children = listOf(
                    NativeTreeOption(
                        key = "${option.key}${nextAsyncLabel(option.label)}",
                        label = nextAsyncLabel(option.label),
                        isLeaf = false,
                    ),
                ),
            )
            !option.children.isNullOrEmpty() -> option.copy(children = appendAsyncChildren(option.children.orEmpty(), targetKey))
            else -> option
        }
    }
}

private fun NativeTreeOption.toDropdownOption(): NativeDropdownOption {
    return NativeDropdownOption(
        key = key,
        label = label,
        disabled = disabled,
        children = children.orEmpty().map { it.toDropdownOption() },
    )
}

private fun createDisabledTree(): List<NativeTreeOption> = listOf(
    NativeTreeOption(
        key = "0",
        label = "0",
        children = listOf(
            NativeTreeOption(key = "0-0", label = "0-0"),
            NativeTreeOption(
                key = "0-1",
                label = "0-1",
                disabled = true,
                children = listOf(
                    NativeTreeOption(key = "0-1-0", label = "0-1-0"),
                    NativeTreeOption(key = "0-1-1", label = "0-1-1"),
                ),
            ),
        ),
    ),
    NativeTreeOption(
        key = "1",
        label = "1",
        children = listOf(
            NativeTreeOption(key = "1-0", label = "1-0"),
            NativeTreeOption(
                key = "1-1",
                label = "1-1",
                checkboxDisabled = true,
                children = listOf(
                    NativeTreeOption(key = "1-1-0", label = "1-1-0"),
                    NativeTreeOption(key = "1-1-1", label = "1-1-1"),
                ),
            ),
        ),
    ),
)

private fun createPrefixSuffixTree(): List<NativeTreeOption> {
    fun create(level: Int = 4, baseKey: String = ""): List<NativeTreeOption> {
        if (level <= 0) return emptyList()
        return List(6 - level) { index ->
            val key = "$baseKey$level$index"
            NativeTreeOption(
                key = key,
                label = philosophyLabel(level),
                prefix = { PrefixSuffixAction("Prefix") },
                suffix = { PrefixSuffixAction("Suffix") },
                children = create(level - 1, key).takeIf { it.isNotEmpty() },
            )
        }
    }
    return create()
}

private fun createEllipsisTree(level: Int = 4, baseKey: String = ""): List<NativeTreeOption> {
    if (level <= 0) return emptyList()
    return List(6 - level) { index ->
        val key = "$baseKey$level$index"
        NativeTreeOption(
            key = key,
            label = when (level) {
                4 -> "站在能分割世界的桥 还是看不清 在那些时刻 遮蔽我们 黑暗的心 究竟是什么"
                3 -> "住在我心里孤独的 孤独的海怪 痛苦之王 开始厌倦 深海的光 停滞的海浪 你的心里 有没有一点点想念我"
                2 -> "站在能看到灯火的桥 还是看不清 在那些夜晚 照亮我们 黑暗的心 究竟是什么"
                else -> "于是他默默追逐着 横渡海峡 年轻的人 看着他们 为了彼岸 骄傲地 骄傲地 灭亡"
            },
            children = createEllipsisTree(level - 1, key).takeIf { it.isNotEmpty() },
        )
    }
}

private fun createFileTree(expandedKeys: Set<Any>): List<NativeTreeOption> = listOf(
    NativeTreeOption(
        key = "文件夹",
        label = "文件夹",
        prefix = { FileTreePrefix(isFolder = true, expanded = "文件夹" in expandedKeys) },
        children = listOf(
            NativeTreeOption(
                key = "空的",
                label = "空的",
                disabled = true,
                prefix = { FileTreePrefix(isFolder = true, expanded = "空的" in expandedKeys) },
            ),
            NativeTreeOption(
                key = "我的文件",
                label = "我的文件",
                prefix = { FileTreePrefix(isFolder = true, expanded = "我的文件" in expandedKeys) },
                children = listOf(
                    NativeTreeOption(
                        key = "template.txt",
                        label = "template.txt",
                        prefix = { FileTreePrefix(isFolder = false, expanded = false) },
                    ),
                ),
            ),
        ),
    ),
)

@Composable
private fun FileTreePrefix(isFolder: Boolean, expanded: Boolean) {
    val iconKey = when {
        isFolder && expanded -> "ionicons5:FolderOpenOutline"
        isFolder -> "ionicons5:Folder"
        else -> "ionicons5:FileTrayFullOutline"
    }
    val tint = if (isFolder) Color(0xFFF4B63E) else Color(0xFF4F8CFF)
    NativeIcon(size = 16.dp) { DemoXIcon(key = iconKey, size = 16.dp, tint = tint) }
}

private fun createFolderTree(): List<NativeTreeOption> = listOf(
    NativeTreeOption(
        key = "Folder-1",
        label = "Folder-1",
        children = listOf(
            NativeTreeOption(key = "File-1-1", label = "File-1-1"),
            NativeTreeOption(
                key = "Folder-1-2",
                label = "Folder-1-2",
                children = listOf(
                    NativeTreeOption(key = "File-1-2-1", label = "File-1-2-1"),
                    NativeTreeOption(key = "File-1-2-2", label = "File-1-2-2"),
                ),
            ),
        ),
    ),
    NativeTreeOption(
        key = "Folder-2",
        label = "Folder-2",
        children = listOf(
            NativeTreeOption(key = "File-2-1", label = "File-2-1"),
            NativeTreeOption(key = "File-2-2", label = "File-2-2"),
        ),
    ),
)

private fun moveTreeNode(source: List<NativeTreeOption>, event: NativeTreeDropEvent): List<NativeTreeOption> {
    val dragNode = findTreeNode(source, event.dragOption.key) ?: return source
    val removed = removeTreeNode(source, event.dragOption.key)
    return insertTreeNode(removed, event.option.key, dragNode, event.dropPosition)
}

private fun findTreeNode(source: List<NativeTreeOption>, key: Any): NativeTreeOption? {
    source.forEach { option ->
        if (option.key == key) return option
        findTreeNode(option.children.orEmpty(), key)?.let { return it }
    }
    return null
}

private fun removeTreeNode(source: List<NativeTreeOption>, key: Any): List<NativeTreeOption> {
    return source.mapNotNull { option ->
        when {
            option.key == key -> null
            !option.children.isNullOrEmpty() -> option.copy(children = removeTreeNode(option.children.orEmpty(), key))
            else -> option
        }
    }
}

private fun insertTreeNode(
    source: List<NativeTreeOption>,
    targetKey: Any,
    dragNode: NativeTreeOption,
    position: NativeDropPosition,
): List<NativeTreeOption> {
    val result = mutableListOf<NativeTreeOption>()
    source.forEach { option ->
        if (option.key == targetKey) {
            when (position) {
                NativeDropPosition.Before -> {
                    result += dragNode
                    result += option
                }
                NativeDropPosition.After -> {
                    result += option
                    result += dragNode
                }
                NativeDropPosition.Inside -> {
                    result += option.copy(children = listOf(dragNode) + option.children.orEmpty())
                }
            }
        } else {
            result += if (option.children.isNullOrEmpty()) option
            else option.copy(children = insertTreeNode(option.children.orEmpty(), targetKey, dragNode, position))
        }
    }
    return result
}

private fun nextMessageId(): Long = System.currentTimeMillis()
private fun treeDemoLevelFromKey(key: Any): Int = (5 - key.toString().length / 2).coerceAtLeast(1)

private fun basicTreeCode(): String = """
val data = createPhilosophyTree()

NativeTree(
    data = data,
    blockLine = true,
    defaultExpandedKeys = listOf("40", "41"),
    expandOnClick = true,
    checkable = true,
)
""".trimIndent()

private fun customFieldCode(): String = """
val data = nativeTreeOptionsFromMaps(
    rawOptions = createMappedTreeData(),
    keyField = "whateverKey",
    labelField = "whateverLabel",
    childrenField = "whateverChildren",
)

NativeTree(
    data = data,
    blockLine = true,
    defaultExpandedKeys = listOf("40", "41"),
)
""".trimIndent()

private fun multipleCode(): String = """
val data = createPhilosophyTree()
var selectedKeys by remember { mutableStateOf(listOf<Any>()) }

// 非受控
NativeTree(
    data = data,
    blockLine = true,
    multiple = true,
)

// 受控
NativeTree(
    data = data,
    blockLine = true,
    multiple = true,
    selectedKeys = selectedKeys,
    onUpdateSelectedKeys = { next, _, _ ->
        selectedKeys = next
    },
)
""".trimIndent()

private fun cascadeCode(): String = """
NativeTree(
    data = createPhilosophyTree(),
    blockLine = true,
    cascade = true,
    checkable = true,
    selectable = false,
    defaultExpandedKeys = listOf("40", "4030", "403020"),
    defaultCheckedKeys = listOf("40302010"),
)
""".trimIndent()

private fun filterCode(): String = """
var pattern by remember { mutableStateOf("") }
var showIrrelevantNodes by remember { mutableStateOf(false) }

Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    NativeTextField(
        value = pattern,
        onValueChange = { pattern = it },
        placeholder = "搜索",
    )
    NativeSwitch(
        value = showIrrelevantNodes,
        onUpdateValue = { showIrrelevantNodes = it as Boolean },
    )
    NativeTree(
        data = createFilterTree(),
        blockLine = true,
        pattern = pattern,
        showIrrelevantNodes = showIrrelevantNodes,
    )
}
""".trimIndent()

private fun dragDropCode(): String = """
var data by remember { mutableStateOf(createPhilosophyTree()) }
var expandedKeys by remember { mutableStateOf(listOf<Any>()) }
var checkedKeys by remember { mutableStateOf(listOf<Any>()) }

NativeTree(
    data = data,
    blockLine = true,
    checkable = true,
    draggable = true,
    expandedKeys = expandedKeys,
    checkedKeys = checkedKeys,
    onUpdateExpandedKeys = { next, _, _ -> expandedKeys = next },
    onUpdateCheckedKeys = { next, _, _ -> checkedKeys = next },
    onDrop = { event ->
        data = moveTreeNode(data, event)
    },
)
""".trimIndent()

private fun virtualCode(): String = """
val controller = rememberNativeTreeController()

NativeButton(
    text = "滚动到指定节点",
    size = NativeSize.Small,
    onClick = { controller.scrollTo("45362710") },
)

NativeTree(
    data = createLargeTree(),
    modifier = Modifier.height(320.dp),
    controller = controller,
    blockLine = true,
    defaultExpandAll = true,
    virtualScroll = true,
)
""".trimIndent()

private fun asyncCode(): String = """
var data by remember { mutableStateOf(createAsyncTree()) }
var expandedKeys by remember { mutableStateOf(listOf<Any>()) }
var checkedKeys by remember { mutableStateOf(listOf<Any>()) }
var checkStrategy by remember { mutableStateOf(NativeTreeCheckStrategy.All) }
var cascade by remember { mutableStateOf(true) }

NativeTree(
    data = data,
    blockLine = true,
    checkable = true,
    draggable = true,
    expandedKeys = expandedKeys,
    checkedKeys = checkedKeys,
    checkStrategy = checkStrategy,
    cascade = cascade,
    allowCheckingNotLoaded = cascade,
    expandOnClick = true,
    onLoad = { option ->
        delay(1000)
        data = appendAsyncChildren(data, option.key)
        true
    },
    onDrop = { event ->
        data = moveTreeNode(data, event)
    },
    onUpdateExpandedKeys = { next, _, _ -> expandedKeys = next },
    onUpdateCheckedKeys = { next, _, _ -> checkedKeys = next },
)
""".trimIndent()

private fun disabledCode(): String = """
NativeTree(
    data = createDisabledTree(),
    blockLine = true,
    checkable = true,
    defaultExpandAll = true,
    cascade = true,
    defaultCheckedKeys = listOf("1-1"),
)
""".trimIndent()

private fun batchRenderCode(): String = """
NativeTree(
    data = createTreeWithLevel(),
    blockLine = true,
    selectable = false,
    defaultExpandedKeys = listOf("40", "41"),
    renderPrefix = {
        PrefixSuffixAction("Prefix-${'$'}{treeDemoLevelFromKey(it.option.key)}")
    },
    renderLabel = {
        Text("${'$'}{it.option.label} :)")
    },
    renderSuffix = {
        PrefixSuffixAction("Suffix-${'$'}{treeDemoLevelFromKey(it.option.key)}")
    },
)
""".trimIndent()

private fun ellipsisCode(): String = """
NativeTree(
    data = createEllipsisTree(),
    ellipsis = true,
    selectable = false,
    defaultExpandedKeys = listOf("40", "41"),
)
""".trimIndent()

private fun prefixSuffixCode(): String = """
NativeTree(
    data = createPrefixSuffixTree(),
    blockLine = true,
    selectable = false,
    defaultExpandedKeys = listOf("40", "41"),
)
""".trimIndent()

private fun switcherIconCode(): String = """
NativeTree(
    data = createPhilosophyTree(),
    blockLine = true,
    defaultExpandedKeys = listOf("40", "41"),
    renderSwitcherIcon = { expanded, _, _ ->
        NativeIcon(size = 14.dp) {
            DemoXIcon(
                key = if (expanded) "ionicons5:SunnyOutline" else "ionicons5:PlanetOutline",
                size = 14.dp,
            )
        }
    },
)
""".trimIndent()

private fun fileTreeCode(): String = """
var expandedKeys by remember { mutableStateOf(listOf<Any>()) }

NativeTree(
    data = createFileTree(expandedKeys.toSet()),
    blockLine = true,
    expandOnClick = true,
    expandedKeys = expandedKeys,
    onUpdateExpandedKeys = { next, _, _ ->
        expandedKeys = next
    },
)
""".trimIndent()

private fun nodePropsCode(): String = """
NativeTree(
    data = createPhilosophyTree(),
    blockLine = true,
    nodeProps = { option ->
        NativeTreeNodeProps(
            onClick = {
                // 点击节点
            },
            onSecondaryClick = { absolute ->
                // 右键打开手动菜单
            },
        )
    },
)
""".trimIndent()

private fun showLineCode(): String = """
var showLine by remember { mutableStateOf(false) }

NativeSwitch(
    value = showLine,
    onUpdateValue = { showLine = it as Boolean },
)

NativeTree(
    data = createPhilosophyTree(),
    showLine = showLine,
    checkable = true,
    expandOnClick = true,
    selectable = true,
    defaultExpandedKeys = listOf("40", "4030", "403020"),
)
""".trimIndent()

private fun checkboxPlacementCode(): String = """
NativeTree(
    data = createPhilosophyTree(),
    checkable = true,
    blockNode = true,
    checkboxPlacement = NativeTreeCheckboxPlacement.Right,
    defaultExpandedKeys = listOf("40", "4030", "403020"),
    defaultCheckedKeys = listOf("40302010"),
)
""".trimIndent()

private fun overrideClickCode(): String = """
NativeTree(
    data = createFolderTree(),
    blockLine = true,
    overrideDefaultNodeClickBehavior = { option ->
        if (option.children.isNullOrEmpty()) {
            NativeTreeClickBehavior.Default
        } else {
            NativeTreeClickBehavior.ToggleExpand
        }
    },
)
""".trimIndent()

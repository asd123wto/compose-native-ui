package xyz.labmem.compose.nativeui.demo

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
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeButtonLevel
import xyz.labmem.compose.nativeui.components.NativeDropdown
import xyz.labmem.compose.nativeui.components.NativeDropdownNode
import xyz.labmem.compose.nativeui.components.NativeDropdownOption
import xyz.labmem.compose.nativeui.components.NativeDropdownPlacement
import xyz.labmem.compose.nativeui.components.NativeDropdownTrigger
import xyz.labmem.compose.nativeui.components.NativeIcon
import xyz.labmem.compose.nativeui.components.NativeMessageItem
import xyz.labmem.compose.nativeui.components.NativeMessageType
import xyz.labmem.compose.nativeui.components.NativeSwitch
import xyz.labmem.compose.nativeui.components.NativeTextField
import xyz.labmem.compose.nativeui.components.NativeTree
import xyz.labmem.compose.nativeui.components.NativeTreeCheckStrategy
import xyz.labmem.compose.nativeui.components.NativeTreeCheckboxPlacement
import xyz.labmem.compose.nativeui.components.NativeTreeClickBehavior
import xyz.labmem.compose.nativeui.components.NativeTreeDropEvent
import xyz.labmem.compose.nativeui.components.NativeTreeNodeProps
import xyz.labmem.compose.nativeui.components.NativeTreeOption
import xyz.labmem.compose.nativeui.components.NativeTreeScrollPosition
import xyz.labmem.compose.nativeui.components.nativeTreeOptionsFromMaps
import xyz.labmem.compose.nativeui.components.rememberNativeTreeController
import xyz.labmem.compose.nativeui.core.NativeDropPosition
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun TreePageAdvanced(
    onPushMessage: (NativeMessageItem) -> Unit,
) {
    DocPageHeader(
        title = "树 Tree",
        subtitle = "老实说我生物不好，认不出几种树来。\n\n以及，不光是生物不好，平衡树也是看了就忘。",
    )


    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                treeCard("基础用法", "好在这颗树不是活的，也不平衡。", basicTreeCode()) {
                    NativeTree(
                        data = remember { createPhilosophyTree() },
                        blockLine = true,
                        defaultExpandedKeys = listOf("40", "41"),
                        expandOnClick = true,
                        checkable = true,
                    )
                },
                treeCard("自定义 key 和 label 的字段", "后端会传来各种各样的数据。", customFieldCode()) {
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
                treeCard("多选节点", "设置 `multiple` 来允许多选节点。", multipleCode()) {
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
                treeCard("级联选择", "设定 `cascade` 进行级联选择。", cascadeCode()) {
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
                treeCard("搜索", "树接受 `pattern` 和 `filter` 来完成搜索。", filterCode()) {
                    var pattern by remember { mutableStateOf("") }
                    var showIrrelevantNodes by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeTextField(value = pattern, onValueChange = { pattern = it }, placeholder = demoText("搜索"))
                        NativeSwitch(
                            value = showIrrelevantNodes,
                            onUpdateValue = { showIrrelevantNodes = it as Boolean },
                            checkedContent = { Text(demoText("显示搜索无关的节点")) },
                            uncheckedContent = { Text(demoText("隐藏搜索无关的节点")) },
                        )
                        NativeTree(
                            data = remember { createFilterTree() },
                            blockLine = true,
                            pattern = pattern,
                            showIrrelevantNodes = showIrrelevantNodes,
                        )
                    }
                },
                treeCard("拖放节点", "设定 `draggable` 然后自己写一堆代码来支持节点的拖放。", dragDropCode()) {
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
                treeCard("大量数据", "设定 `virtual-scroll` 使用虚拟滚动，注意要设定好树的高度。", virtualCode()) {
                    val controller = rememberNativeTreeController()
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NativeButton(text = demoText("滚动"), size = NativeSize.Small, onClick = { controller.scrollTo("45362710") })
                            NativeButton(text = demoText("滚动到指定位置"), size = NativeSize.Small, onClick = { controller.scrollTo(NativeTreeScrollPosition.Bottom) })
                            NativeButton(text = demoText("滚动到指定 Index"), size = NativeSize.Small, onClick = { controller.scrollToIndex(100) })
                            NativeButton(text = demoText("滚动到指定距离"), size = NativeSize.Small, onClick = { controller.scrollToTop(400) })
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
                treeCard("异步加载", "使用 `on-load` 回调来加载数据。异步加载时，所有 `isLeaf` 为 `false` 并且 `children` 不为数组的节点会被视为未加载的节点。", asyncCode()) {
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
                treeCard("禁用节点", "", disabledCode()) {
                    NativeTree(
                        data = remember { createDisabledTree() },
                        blockLine = true,
                        checkable = true,
                        defaultExpandAll = true,
                        cascade = true,
                        defaultCheckedKeys = listOf("1-1"),
                    )
                },
                treeCard("前缀与后缀", "放一些操作。", prefixSuffixCode()) {
                    NativeTree(
                        data = remember { createPrefixSuffixTree() },
                        blockLine = true,
                        selectable = false,
                        defaultExpandedKeys = listOf("40", "41"),
                    )
                },
                treeCard("批量渲染", "如你所想，前缀、标签、后缀都可以批量渲染", batchRenderCode()) {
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
                treeCard("展开开关的图标", "使用 `render-switcher-icon` 定制展开开关的图标。", switcherIconCode()) {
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
                treeCard("文件树", "使用 `on-update:expanded-keys` 来更改节点在不同状态下的前缀图标样式。", fileTreeCode()) {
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
                treeCard("为节点绑定事件", "使用 `node-props` 为节点绑定属性，比如点击事件或者右键菜单。", nodePropsCode()) {
                    TreeNodeEventsDemo(onPushMessage = onPushMessage)
                },
                treeCard("连接线", "", showLineCode()) {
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
                treeCard("复选框位置", "", checkboxPlacementCode()) {
                    NativeTree(
                        data = remember { createPhilosophyTree() },
                        checkable = true,
                        blockNode = true,
                        checkboxPlacement = NativeTreeCheckboxPlacement.Right,
                        defaultExpandedKeys = listOf("40", "4030", "403020"),
                        defaultCheckedKeys = listOf("40302010"),
                    )
                },
                treeCard("自定义点击后的行为", "你可以利用 `override-default-node-click-behavior` 属性来覆盖默认的点击行为。\n\n例如下面的例子中，你可以使非叶子节点的点击行为变成展开，来模拟仅允许选中文件、而不允许选中文件夹的行为。", overrideClickCode()) {
                    NativeTree(
                        data = remember { createFolderTree() },
                        blockLine = true,
                        overrideDefaultNodeClickBehavior = { option ->
                            if (option.children.isNullOrEmpty()) NativeTreeClickBehavior.Default
                            else NativeTreeClickBehavior.ToggleExpand
                        },
                    )
                },
                treeCard("省略", "有时候节点的文本会很长，可以使用 `ellipsis` 来省略文本。", ellipsisCode()) {
                    NativeTree(
                        data = remember { createEllipsisTree() },
                        ellipsis = true,
                        selectable = false,
                        defaultExpandedKeys = listOf("40", "41"),
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeTree API",
        rows = listOf(
            DocApiRow("data", "List<NativeTreeOption>", "-", "树数据源。"),
            DocApiRow("modifier", "Modifier", "Modifier", "树容器修饰符；虚拟滚动需要设置明确高度。"),
            DocApiRow("blockLine / blockNode", "Boolean", "false", "节点整行撑开 / 节点名称整行撑开。"),
            DocApiRow("showLine / ellipsis", "Boolean", "false / false", "显示连接线 / 省略超出宽度的文本。"),
            DocApiRow(
                "animated",
                "Boolean",
                "true",
                "是否启用展开收起动画；虚拟模式只组合约一个视口的动画子节点，结束后恢复完整虚拟节点集。",
                descriptionKey = "demo.pages.tree.api.animated",
            ),
            DocApiRow(
                "virtualScroll",
                "Boolean",
                "false",
                "启用虚拟滚动；必须提供有界高度。共享 Lazy 滚动条会在触屏平台滚动期间显示，拖动拇指时保持可见。",
                descriptionKey = "demo.pages.tree.api.virtualScroll",
            ),
            DocApiRow(
                "keyboard",
                "Boolean",
                "true",
                "响应方向键、Enter 与 Space；虚拟模式只在 pending 节点部分或完全离开视口时自动滚动。",
                descriptionKey = "demo.pages.tree.api.keyboard",
            ),
            DocApiRow("selectable / multiple / cancelable", "Boolean", "true / false / true", "选择行为配置。"),
            DocApiRow("checkable / cascade", "Boolean", "false / false", "是否显示复选框 / 是否关联勾选。"),
            DocApiRow("checkStrategy", "NativeTreeCheckStrategy", "All", "勾选回调返回全部节点、父节点或子节点。"),
            DocApiRow("checkboxPlacement", "NativeTreeCheckboxPlacement", "Left", "复选框在节点左侧或右侧。"),
            DocApiRow("defaultExpandAll / accordion", "Boolean", "false / false", "默认展开全部 / 使用手风琴展开模式。"),
            DocApiRow("disabled", "Boolean", "false", "禁用整棵树的交互。"),
            DocApiRow("expandOnClick / expandOnDragenter", "Boolean", "false / true", "点击节点展开 / 拖入节点后展开。"),
            DocApiRow("allowCheckingNotLoaded", "Boolean", "false", "级联勾选时允许还没加载完的异步节点参与勾选。"),
            DocApiRow("showIrrelevantNodes", "Boolean", "true", "搜索时是否保留无关节点。"),
            DocApiRow("indent", "Dp", "24.dp", "每一级缩进宽度。"),
            DocApiRow("expandedKeys / defaultExpandedKeys", "List<Any>?", "emptyList()", "受控 / 非受控展开项。"),
            DocApiRow("checkedKeys / defaultCheckedKeys", "List<Any>?", "emptyList()", "受控 / 非受控勾选项。"),
            DocApiRow("indeterminateKeys", "List<Any>?", "null", "受控半选项。"),
            DocApiRow("selectedKeys / defaultSelectedKeys", "List<Any>?", "emptyList()", "受控 / 非受控选中项。"),
            DocApiRow("watchProps", "Set<NativeTreeWatchProp>", "emptySet()", "监听默认展开、默认勾选或默认选中值变化并同步非受控状态。"),
            DocApiRow("pattern / filter", "String / ((String, NativeTreeOption) -> Boolean)?", "\"\" / null", "搜索与自定义过滤。"),
            DocApiRow("checkOnClick / checkOnClickByOption", "Boolean / ((NativeTreeOption) -> Boolean)?", "false / null", "允许点击节点触发勾选，可按节点决定。"),
            DocApiRow("draggable / allowDrop", "Boolean / ((NativeDropInfo<NativeTreeOption>) -> Boolean)?", "false / null", "拖拽与落点校验；allowDrop 会分别收到 Drag 和 Drop 阶段。"),
            DocApiRow("onLoad", "suspend (NativeTreeOption) -> Boolean?", "null", "异步加载子节点。"),
            DocApiRow("renderLabel / renderPrefix / renderSuffix", "@Composable (NativeTreeRenderState) -> Unit", "null", "批量自定义节点渲染。"),
            DocApiRow("renderSwitcherIcon", "@Composable (expanded, selected, option) -> Unit", "null", "自定义开关图标。"),
            DocApiRow("spinProps", "NativeTreeSpinProps", "NativeTreeSpinProps()", "异步加载开关位置的加载图标参数。"),
            DocApiRow("nodeProps", "(NativeTreeOption) -> NativeTreeNodeProps", "null", "节点点击、双击、右键事件。"),
            DocApiRow("overrideDefaultNodeClickBehavior", "(NativeTreeOption) -> NativeTreeClickBehavior", "null", "覆盖默认节点点击行为。"),
            DocApiRow(
                "controller",
                "NativeTreeController?",
                "null",
                "提供 focus、blur、虚拟滚动和勾选快照；滚动仅在有界虚拟模式生效，索引会夹取，缺失或不可见 key 不移动，top 使用物理像素且不会改变键盘 pending 节点。",
                descriptionKey = "demo.pages.tree.api.controller",
            ),
            DocApiRow("empty", "@Composable (() -> Unit)?", "null", "树无数据或搜索无结果时的空状态 slot。"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateExpandedKeys", "(List<Any>, List<NativeTreeOption?>, NativeTreeExpandMeta) -> Unit", "null", "展开状态变化回调。"),
            DocApiRow("onUpdateCheckedKeys", "(List<Any>, List<NativeTreeOption?>, NativeTreeCheckMeta) -> Unit", "null", "勾选状态变化回调。"),
            DocApiRow("onUpdateIndeterminateKeys", "(List<Any>, List<NativeTreeOption?>) -> Unit", "null", "半选状态变化回调。"),
            DocApiRow("onUpdateSelectedKeys", "(List<Any>, List<NativeTreeOption?>, NativeTreeSelectMeta) -> Unit", "null", "选中状态变化回调。"),
            DocApiRow("onDragStart / onDragEnter / onDragOver / onDragLeave / onDragEnd", "(NativeTreeOption) -> Unit", "null", "拖拽阶段事件。"),
            DocApiRow("onDrop", "(NativeTreeDropEvent) -> Unit", "null", "拖拽落点回调。"),
        ),
    )

    DocApiSection(
        title = "NativeTreeOption / Controller API",
        rows = listOf(
            DocApiRow("NativeTreeOption.key", "Any", "-", "节点 key，需要在同一棵树中唯一。"),
            DocApiRow("NativeTreeOption.label", "String", "-", "节点文本。"),
            DocApiRow("NativeTreeOption.children", "List<NativeTreeOption>?", "null", "子节点；异步未加载节点保持 null 并设置 isLeaf=false。"),
            DocApiRow("NativeTreeOption.disabled", "Boolean", "false", "禁用节点。"),
            DocApiRow("NativeTreeOption.checkboxDisabled", "Boolean", "false", "只禁用节点复选框。"),
            DocApiRow("NativeTreeOption.isLeaf", "Boolean?", "null", "显式声明是否叶子节点，异步加载时常用 false。"),
            DocApiRow("NativeTreeOption.prefix / suffix", "@Composable (() -> Unit)?", "null", "节点前缀 / 后缀 slot。"),
            DocApiRow("nativeTreeOptionsFromMaps", "List<Map<String, Any?>> -> List<NativeTreeOption>", "-", "把自定义字段名的数据转换为 NativeTreeOption，支持 key、label、children、disabled、checkboxDisabled、isLeaf 字段映射。"),
            DocApiRow("NativeTreeRenderState", "option / checked / selected", "-", "renderLabel、renderPrefix、renderSuffix 的渲染状态。"),
            DocApiRow("NativeTreeSpinProps", "strokeWidth / color / scale", "2.dp / null / 1f", "异步加载中图标的线宽、颜色和缩放。"),
            DocApiRow("NativeTreeWatchProp", "DefaultCheckedKeys / DefaultSelectedKeys / DefaultExpandedKeys", "-", "指定非受控默认值变化时需要同步的字段。"),
            DocApiRow("NativeDropInfo.phase", "NativeDropPhase", "Drag / Drop", "拖拽悬浮和最终放下会分别进行 allowDrop 校验。"),
            DocApiRow("NativeTreeController.focus / blur", "() -> Unit", "-", "聚焦或失焦 Tree。"),
            DocApiRow("NativeTreeController.scrollTo", "key / index / top / position", "-", "在虚拟滚动模式中滚动到指定节点、索引、距离或顶部/底部。"),
            DocApiRow("NativeTreeController.getCheckedData", "() -> NativeTreeDataSnapshot?", "-", "获取当前勾选 key 与对应节点。"),
            DocApiRow("NativeTreeController.getIndeterminateData", "() -> NativeTreeDataSnapshot?", "-", "获取当前半选 key 与对应节点。"),
            DocApiRow("NativeTreeDataSnapshot", "keys / options", "-", "控制器返回的 key 列表和对应节点快照。"),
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
        label = demoStaticText("文件夹"),
        prefix = { FileTreePrefix(isFolder = true, expanded = "文件夹" in expandedKeys) },
        children = listOf(
            NativeTreeOption(
                key = "空的",
                label = demoStaticText("空的"),
                disabled = true,
                prefix = { FileTreePrefix(isFolder = true, expanded = "空的" in expandedKeys) },
            ),
            NativeTreeOption(
                key = "我的文件",
                label = demoStaticText("我的文件"),
                prefix = { FileTreePrefix(isFolder = true, expanded = "我的文件" in expandedKeys) },
                children = listOf(
                    NativeTreeOption(
                        key = "template.txt",
                        label = demoStaticText("template.txt"),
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
        label = demoStaticText("Folder-1"),
        children = listOf(
            NativeTreeOption(key = "File-1-1", label = demoStaticText("File-1-1")),
            NativeTreeOption(
                key = "Folder-1-2",
                label = demoStaticText("Folder-1-2"),
                children = listOf(
                    NativeTreeOption(key = "File-1-2-1", label = demoStaticText("File-1-2-1")),
                    NativeTreeOption(key = "File-1-2-2", label = demoStaticText("File-1-2-2")),
                ),
            ),
        ),
    ),
    NativeTreeOption(
        key = "Folder-2",
        label = demoStaticText("Folder-2"),
        children = listOf(
            NativeTreeOption(key = "File-2-1", label = demoStaticText("File-2-1")),
            NativeTreeOption(key = "File-2-2", label = demoStaticText("File-2-2")),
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

private fun nextMessageId(): Long = demoCurrentTimeMillis()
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

Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // 非受控多选。
    NativeTree(
        data = data,
        blockLine = true,
        multiple = true,
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(NativeThemeDefaults.palette.border),
    )

    // 受控多选。
    NativeTree(
        data = data,
        blockLine = true,
        multiple = true,
        selectedKeys = selectedKeys,
        onUpdateSelectedKeys = { next, _, _ ->
            selectedKeys = next
        },
    )
}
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
        checkedContent = { Text("显示搜索无关的节点") },
        uncheckedContent = { Text("隐藏搜索无关的节点") },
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

Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // 根据 key 滚动到对应节点。
        NativeButton(
            text = "滚动",
            size = NativeSize.Small,
            onClick = { controller.scrollTo("45362710") },
        )
        // 滚动到树的底部。
        NativeButton(
            text = "滚动到指定位置",
            size = NativeSize.Small,
            onClick = { controller.scrollTo(NativeTreeScrollPosition.Bottom) },
        )
        // 根据虚拟列表索引滚动。
        NativeButton(
            text = "滚动到指定 Index",
            size = NativeSize.Small,
            onClick = { controller.scrollToIndex(100) },
        )
        // 根据纵向偏移量滚动。
        NativeButton(
            text = "滚动到指定距离",
            size = NativeSize.Small,
            onClick = { controller.scrollToTop(400) },
        )
    }

    NativeTree(
        data = createLargeTree(),
        modifier = Modifier.height(320.dp),
        controller = controller,
        blockLine = true,
        defaultExpandAll = true,
        virtualScroll = true,
    )
}
""".trimIndent()

private fun asyncCode(): String = """
var data by remember { mutableStateOf(createAsyncTree()) }
var expandedKeys by remember { mutableStateOf(listOf<Any>()) }
var checkedKeys by remember { mutableStateOf(listOf<Any>()) }
var checkStrategy by remember { mutableStateOf(NativeTreeCheckStrategy.All) }
var cascade by remember { mutableStateOf(true) }

Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    checkStrategyButtons(
        value = checkStrategy,
        onValueChange = { checkStrategy = it },
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeSwitch(
            value = cascade,
            onUpdateValue = { cascade = it as Boolean },
        )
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
        onDrop = { event ->
            data = moveTreeNode(data, event)
        },
        onUpdateExpandedKeys = { next, _, _ -> expandedKeys = next },
        onUpdateCheckedKeys = { next, _, _ -> checkedKeys = next },
    )

    Text(
        text = checkedKeys.joinToString(prefix = "[", postfix = "]"),
        color = NativeThemeDefaults.palette.textMuted,
    )
}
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
        Text(
            text = "${'$'}{it.option.label} :)",
            color = NativeThemeDefaults.palette.text,
        )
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
// createPrefixSuffixTree() 在每个数据节点上定义 prefix / suffix slot。
NativeTree(
    data = createPrefixSuffixTree(),
    blockLine = true,
    selectable = false,
    defaultExpandedKeys = listOf("40", "41"),
)
""".trimIndent()

private fun switcherIconCode(): String = """
Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    NativeTree(
        data = createPhilosophyTree(),
        blockLine = true,
        defaultExpandedKeys = listOf("40", "41"),
        renderSwitcherIcon = { _, _, _ ->
            NativeIcon(size = 14.dp) {
                DemoXIcon("ionicons5:ChevronForward", size = 14.dp)
            }
        },
    )

    NativeTree(
        data = createPhilosophyTree(),
        blockLine = true,
        defaultExpandedKeys = listOf("40", "41"),
        renderSwitcherIcon = { expanded, _, _ ->
            NativeIcon(size = 14.dp) {
                DemoXIcon(
                    key = if (expanded) {
                        "ionicons5:SunnyOutline"
                    } else {
                        "ionicons5:PlanetOutline"
                    },
                    size = 14.dp,
                )
            }
        },
    )
}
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
    nodeProps = { option ->
        NativeTreeNodeProps(
            onClick = {
                // 叶子节点点击后弹出 Message。
                if (option.children.isNullOrEmpty() && !option.disabled) {
                    onPushMessage(
                        NativeMessageItem(
                            nextMessageId(),
                            "[Click] ${'$'}{option.label}",
                            type = NativeMessageType.Info,
                        ),
                    )
                }
            },
        )
    },
)
""".trimIndent()

private fun nodePropsCode(): String = """
var showDropdown by remember { mutableStateOf(false) }
var dropdownOptions by remember {
    mutableStateOf<List<NativeDropdownNode>>(emptyList())
}
var dropdownOffset by remember { mutableStateOf(Offset.Zero) }
var rootBounds by remember { mutableStateOf<Rect?>(null) }
val density = LocalDensity.current

Box(
    modifier = Modifier
        .fillMaxWidth()
        .onGloballyPositioned { rootBounds = it.boundsInRoot() },
) {
    NativeTree(
        data = createPhilosophyTree(),
        blockLine = true,
        defaultExpandedKeys = listOf("40", "41"),
        nodeProps = { option ->
            NativeTreeNodeProps(
                onClick = {
                    onPushMessage(
                        NativeMessageItem(
                            nextMessageId(),
                            "[Click] ${'$'}{option.label}",
                            type = NativeMessageType.Info,
                        ),
                    )
                },
                onSecondaryClick = { absolute ->
                    // 将屏幕坐标换算成当前卡片内的偏移，作为手动 Dropdown 的锚点。
                    val bounds = rootBounds ?: return@NativeTreeNodeProps
                    dropdownOffset = Offset(
                        absolute.x - bounds.left,
                        absolute.y - bounds.top,
                    )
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
            onPushMessage(
                NativeMessageItem(
                    nextMessageId(),
                    "[Menu] ${'$'}{option.label}",
                    type = NativeMessageType.Info,
                ),
            )
        },
        onClickOutside = { showDropdown = false },
    ) {
        Box(modifier = Modifier.align(Alignment.TopStart).size(1.dp))
    }
}
""".trimIndent()

private fun showLineCode(): String = """
var showLine by remember { mutableStateOf(false) }

Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
}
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
        // 文件夹只展开或收起，文件仍保持默认选择行为。
        if (option.children.isNullOrEmpty()) {
            NativeTreeClickBehavior.Default
        } else {
            NativeTreeClickBehavior.ToggleExpand
        }
    },
)
""".trimIndent()

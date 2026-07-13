package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeIcon
import xyz.labmem.compose.nativeui.components.NativeMessageItem
import xyz.labmem.compose.nativeui.components.NativeMessageType
import xyz.labmem.compose.nativeui.components.NativeRadioButton
import xyz.labmem.compose.nativeui.components.NativeRadioGroup
import xyz.labmem.compose.nativeui.components.NativeSwitch
import xyz.labmem.compose.nativeui.components.NativeTag
import xyz.labmem.compose.nativeui.components.NativeTagText
import xyz.labmem.compose.nativeui.components.NativeTagType
import xyz.labmem.compose.nativeui.components.NativeTreeCheckStrategy
import xyz.labmem.compose.nativeui.components.NativeTreeClickBehavior
import xyz.labmem.compose.nativeui.components.NativeTreeNodeProps
import xyz.labmem.compose.nativeui.components.NativeTreeRenderState
import xyz.labmem.compose.nativeui.components.NativeTreeSelect
import xyz.labmem.compose.nativeui.components.NativeTreeSelectOption
import xyz.labmem.compose.nativeui.components.nativeTreeSelectOptionsFromMaps
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun TreeSelectPageAdvanced(
    onPushMessage: (NativeMessageItem) -> Unit,
) {
    DocLazyPage {
        item {
            DocPageHeader(
                title = "树型选择 Tree Select",
                subtitle = "据说 99% 的人分不清它和 Cascader 的区别。",
            )
        }

        item {
            DocSection(title = "组件示例") {
                DocCardGrid {
                    listOf(
                        treeSelectCard("基础用法", "", basicTreeSelectCode()) {
                            var value by remember { mutableStateOf<Any?>("Drive My Car") }
                            NativeTreeSelect(
                                options = remember { createBeatlesTreeSelectOptions() },
                                value = value,
                                onValueChange = {
                                    value = it
                                    onPushMessage(
                                        NativeMessageItem(
                                            type = NativeMessageType.Info,
                                            content = demoStaticText("当前值：{value}", mapOf("value" to (it ?: "null"))),
                                        ),
                                    )
                                },
                            )
                        },
                        treeSelectCard("自定义字段", "后端会传来各种各样的数据。", customFieldTreeSelectCode()) {
                            var value by remember { mutableStateOf<Any?>("Drive My Car") }
                            NativeTreeSelect(
                                options = remember {
                                    nativeTreeSelectOptionsFromMaps(
                                        rawOptions = createTreeSelectMappedOptions(),
                                        keyField = "whateverKey",
                                        labelField = "whateverLabel",
                                        childrenField = "whateverChildren",
                                    )
                                },
                                value = value,
                                onValueChange = { value = it },
                            )
                        },
                        treeSelectCard("多选", "", multipleTreeSelectCode()) {
                            var values by remember { mutableStateOf(listOf<Any>("Norwegian Wood")) }
                            NativeTreeSelect(
                                options = remember { createBeatlesTreeSelectOptions() },
                                value = null,
                                onValueChange = {},
                                multiple = true,
                                values = values,
                                onValuesChange = { values = it },
                            )
                        },
                        treeSelectCard(
                            "使用 Checkbox 选择",
                            "想达到 demo 的效果，`checkable`、`cascade`、`multiple` 需要同时设定。",
                            checkboxTreeSelectCode(),
                        ) {
                            var values by remember { mutableStateOf(listOf<Any>("Norwegian Wood")) }
                            NativeTreeSelect(
                                options = remember { createBeatlesTreeSelectOptions() },
                                value = null,
                                onValueChange = {},
                                multiple = true,
                                cascade = true,
                                checkable = true,
                                values = values,
                                onValuesChange = { values = it },
                            )
                        },
                        treeSelectCard(
                            "指定勾选策略",
                            "设置勾选策略来指定显示的勾选节点，`all` 表示显示全部选中节点；`parent` 表示只显示父节点；`child` 表示只显示子节点。",
                            checkStrategyTreeSelectCode(),
                        ) {
                            var strategy by remember { mutableStateOf(NativeTreeCheckStrategy.All) }
                            var values by remember { mutableStateOf(listOf<Any>("Dig It", "go")) }
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                TreeSelectCheckStrategyButtons(strategy) { strategy = it }
                                NativeTreeSelect(
                                    options = remember { createCheckStrategyTreeSelectOptions() },
                                    value = null,
                                    onValueChange = {},
                                    multiple = true,
                                    cascade = true,
                                    checkable = true,
                                    checkStrategy = strategy,
                                    values = values,
                                    onValuesChange = { values = it },
                                )
                            }
                        },
                        treeSelectCard("连接线", "使用 `show-line` 属性显示树的连接线。", showLineTreeSelectCode()) {
                            var value by remember { mutableStateOf<Any?>("Drive My Car") }
                            NativeTreeSelect(
                                options = remember { createShowLineTreeSelectOptions() },
                                value = value,
                                onValueChange = { value = it },
                                showLine = true,
                                defaultExpandAll = true,
                            )
                        },
                        treeSelectCard("可过滤", "", filterableTreeSelectCode()) {
                            var value by remember { mutableStateOf<Any?>("Drive My Car") }
                            var values by remember { mutableStateOf(listOf<Any>("Norwegian Wood")) }
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                NativeTreeSelect(
                                    options = remember { createBeatlesTreeSelectOptions() },
                                    value = value,
                                    onValueChange = { value = it },
                                    filterable = true,
                                    clearable = true,
                                )
                                NativeTreeSelect(
                                    options = remember { createBeatlesTreeSelectOptions() },
                                    value = null,
                                    onValueChange = {},
                                    multiple = true,
                                    checkable = true,
                                    filterable = true,
                                    clearFilterAfterSelect = false,
                                    clearable = true,
                                    values = values,
                                    onValuesChange = { values = it },
                                )
                            }
                        },
                        treeSelectCard("操作插槽", "可能你需要在树型选择菜单里用这个插槽。", actionTreeSelectCode()) {
                            var value by remember { mutableStateOf<Any?>("Drive My Car") }
                            NativeTreeSelect(
                                options = remember { createActionTreeSelectOptions() },
                                value = value,
                                onValueChange = { value = it },
                                header = {
                                    Text(demoText("不知道放些什么"), color = NativeThemeDefaults.palette.textMuted)
                                },
                                action = {
                                    Text(demoText("你可以在这里自定义一些操作"), color = NativeThemeDefaults.palette.textMuted)
                                },
                            )
                        },
                        treeSelectCard(
                            "异步加载",
                            "使用 `on-load` 回调来加载数据。异步加载时，所有 `isLeaf` 为 `false` 并且 `children` 不为数组的节点会被视为未加载的节点。",
                            asyncTreeSelectCode(),
                        ) {
                            var data by remember { mutableStateOf(createAsyncTreeSelectOptions()) }
                            var strategy by remember { mutableStateOf(NativeTreeCheckStrategy.All) }
                            var cascade by remember { mutableStateOf(false) }
                            var showPath by remember { mutableStateOf(true) }
                            var values by remember { mutableStateOf(emptyList<Any>()) }
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    TreeSelectCheckStrategyButtons(strategy) { strategy = it }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    NativeSwitch(value = showPath, onUpdateValue = { showPath = it as Boolean })
                                    Text("Show Path", color = NativeThemeDefaults.palette.textMuted)
                                    NativeSwitch(value = cascade, onUpdateValue = { cascade = it as Boolean })
                                    Text("Cascade", color = NativeThemeDefaults.palette.textMuted)
                                }
                                NativeTreeSelect(
                                    options = data,
                                    value = null,
                                    onValueChange = {},
                                    multiple = true,
                                    checkable = true,
                                    cascade = cascade,
                                    checkStrategy = strategy,
                                    showPath = showPath,
                                    allowCheckingNotLoaded = cascade,
                                    values = values,
                                    onValuesChange = { values = it },
                                    onLoad = { option ->
                                        delay(1000)
                                        data = appendAsyncTreeSelectChildren(data, option.key)
                                        true
                                    },
                                )
                            }
                        },
                        treeSelectCard("验证状态", "输入的验证状态可以脱离表单使用。", statusTreeSelectCode()) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                NativeTreeSelect(
                                    options = emptyList(),
                                    value = null,
                                    onValueChange = {},
                                    status = NativeStatus.Warning,
                                    placeholder = "",
                                )
                                NativeTreeSelect(
                                    options = emptyList(),
                                    value = null,
                                    onValueChange = {},
                                    status = NativeStatus.Error,
                                    placeholder = "",
                                )
                            }
                        },
                        treeSelectCard(
                            "文件选择器",
                            "利用 `overrideDefaultNodeClickBehavior` 模拟仅允许选中文件、而不允许选中文件夹的行为。",
                            filePickerTreeSelectCode(),
                        ) {
                            var value by remember { mutableStateOf<Any?>(null) }
                            NativeTreeSelect(
                                options = remember { createFilePickerTreeSelectOptions() },
                                value = value,
                                onValueChange = { value = it },
                                overrideDefaultNodeClickBehavior = { option ->
                                    if (option.children != null) NativeTreeClickBehavior.ToggleExpand else NativeTreeClickBehavior.Default
                                },
                            )
                        },
                        treeSelectCard("自定义渲染", "", renderTreeSelectCode()) {
                            var values by remember { mutableStateOf(listOf<Any>("Drive My Car")) }
                            NativeTreeSelect(
                                options = remember { createBeatlesTreeSelectOptions() },
                                value = null,
                                onValueChange = {},
                                multiple = true,
                                values = values,
                                onValuesChange = { values = it },
                                renderLabel = { state -> RenderTreeSelectLabel(state) },
                                renderPrefix = { state -> RenderTreeSelectPrefix(state) },
                                renderSuffix = { state -> RenderTreeSelectSuffix(state) },
                                renderSwitcherIcon = { _, _, _ ->
                                    NativeIcon(size = 14.dp) {
                                        DemoXIcon(
                                            key = "ionicons5:ChevronForward",
                                            size = 14.dp,
                                            tint = NativeThemeDefaults.palette.textMuted,
                                        )
                                    }
                                },
                                renderTag = { option, close ->
                                    NativeTag(
                                        type = NativeTagType.Error,
                                        closable = !option.disabled,
                                        disabled = option.disabled,
                                        onClose = close,
                                    ) {
                                        NativeTagText(option.label)
                                    }
                                },
                                nodeProps = { option ->
                                    NativeTreeNodeProps(
                                        onClick = {
                                            onPushMessage(
                                                NativeMessageItem(
                                                    type = NativeMessageType.Info,
                                                    content = demoStaticText("点击节点：{value}", mapOf("value" to option.label)),
                                                ),
                                            )
                                        },
                                    )
                                },
                            )
                        },
                    )
                }
            }
        }

        item {
            DocApiSection(
                title = "Tree Select API",
                rows = treeSelectApiRows(),
                eventRows = treeSelectEventRows(),
            )
        }

        item {
            DocApiSection(
                title = "Tree Select Option / Controller API",
                rows = treeSelectOptionControllerRows(),
            )
        }
    }
}

private fun treeSelectCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    return DocDemoCardSpec(title = title, description = description, code = code, content = content)
}

@Composable
private fun TreeSelectCheckStrategyButtons(
    value: NativeTreeCheckStrategy,
    onValueChange: (NativeTreeCheckStrategy) -> Unit,
) {
    NativeRadioGroup(value = value.name, onUpdateValue = { raw ->
        onValueChange(NativeTreeCheckStrategy.valueOf(raw.toString()))
    }) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            NativeRadioButton(value = NativeTreeCheckStrategy.All.name, label = "All")
            NativeRadioButton(value = NativeTreeCheckStrategy.Parent.name, label = "Parent")
            NativeRadioButton(value = NativeTreeCheckStrategy.Child.name, label = "Child")
        }
    }
}

@Composable
private fun RenderTreeSelectLabel(state: NativeTreeRenderState) {
    Text(
        text = state.option.label,
        color = if (state.option.disabled) NativeThemeDefaults.palette.textDisabled else NativeThemeDefaults.palette.text,
        fontSize = 14.sp,
    )
}

@Composable
private fun RenderTreeSelectPrefix(state: NativeTreeRenderState) {
    NativeIcon(size = 14.dp) {
        DemoXIcon(
            key = if (state.selected || state.checked) "ionicons5:MusicalNotes" else "ionicons5:MusicalNoteOutline",
            size = 14.dp,
            tint = if (state.selected || state.checked) NativeThemeDefaults.palette.primary else NativeThemeDefaults.palette.textMuted,
        )
    }
}

@Composable
private fun RenderTreeSelectSuffix(state: NativeTreeRenderState) {
    Text(
        text = if (state.option.children.isNullOrEmpty()) "song" else "album",
        color = NativeThemeDefaults.palette.textMuted,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
    )
}

private fun createBeatlesTreeSelectOptions(): List<NativeTreeSelectOption> {
    return listOf(
        NativeTreeSelectOption(
            label = "Rubber Soul",
            key = "Rubber Soul",
            children = listOf(
                NativeTreeSelectOption("Everybody's Got Something to Hide Except Me and My Monkey", "Everybody's Got Something to Hide Except Me and My Monkey"),
                NativeTreeSelectOption("Drive My Car", "Drive My Car", disabled = true),
                NativeTreeSelectOption("Norwegian Wood", "Norwegian Wood"),
                NativeTreeSelectOption("You Won't See", "You Won't See", disabled = true),
                NativeTreeSelectOption("Nowhere Man", "Nowhere Man"),
                NativeTreeSelectOption("Think For Yourself", "Think For Yourself"),
                NativeTreeSelectOption("The Word", "The Word"),
                NativeTreeSelectOption("Michelle", "Michelle", disabled = true),
                NativeTreeSelectOption("What goes on", "What goes on"),
                NativeTreeSelectOption("Girl", "Girl"),
                NativeTreeSelectOption("I'm looking through you", "I'm looking through you"),
                NativeTreeSelectOption("In My Life", "In My Life"),
                NativeTreeSelectOption("Wait", "Wait"),
            ),
        ),
        NativeTreeSelectOption(
            label = "Let It Be",
            key = "Let It Be Album",
            children = listOf(
                NativeTreeSelectOption("Two Of Us", "Two Of Us"),
                NativeTreeSelectOption("Dig A Pony", "Dig A Pony"),
                NativeTreeSelectOption("Across The Universe", "Across The Universe"),
                NativeTreeSelectOption("I Me Mine", "I Me Mine"),
                NativeTreeSelectOption("Dig It", "Dig It"),
                NativeTreeSelectOption("Let It Be", "Let It Be"),
                NativeTreeSelectOption("Maggie Mae", "Maggie Mae"),
                NativeTreeSelectOption("I've Got A Feeling", "I've Got A Feeling"),
                NativeTreeSelectOption("One After 909", "One After 909"),
                NativeTreeSelectOption("The Long And Winding Road", "The Long And Winding Road"),
                NativeTreeSelectOption("For You Blue", "For You Blue"),
                NativeTreeSelectOption("Get Back", "Get Back"),
            ),
        ),
    )
}

private fun createCheckStrategyTreeSelectOptions(): List<NativeTreeSelectOption> {
    return listOf(
        createBeatlesTreeSelectOptions().first(),
        NativeTreeSelectOption(
            label = "Let It Be",
            key = "Let It Be Album",
            children = listOf(
                NativeTreeSelectOption("Two Of Us", "Two Of Us"),
                NativeTreeSelectOption("Dig A Pony", "Dig A Pony"),
                NativeTreeSelectOption(
                    label = "Across The Universe",
                    key = "Across The Universe",
                    children = listOf(
                        NativeTreeSelectOption("Dig It", "Dig It"),
                        NativeTreeSelectOption("go", "go"),
                    ),
                ),
            ),
        ),
    )
}

private fun createShowLineTreeSelectOptions(): List<NativeTreeSelectOption> {
    return listOf(
        NativeTreeSelectOption(
            label = "Rubber Soul",
            key = "Rubber Soul",
            children = listOf(
                NativeTreeSelectOption("Drive My Car", "Drive My Car"),
                NativeTreeSelectOption("Norwegian Wood", "Norwegian Wood"),
                NativeTreeSelectOption("You Won't See", "You Won't See"),
                NativeTreeSelectOption("Nowhere Man", "Nowhere Man"),
                NativeTreeSelectOption("Think For Yourself", "Think For Yourself"),
            ),
        ),
        NativeTreeSelectOption(
            label = "Let It Be",
            key = "Let It Be Album",
            children = listOf(
                NativeTreeSelectOption("Two Of Us", "Two Of Us"),
                NativeTreeSelectOption("Dig A Pony", "Dig A Pony"),
                NativeTreeSelectOption("Across The Universe", "Across The Universe"),
                NativeTreeSelectOption("Let It Be", "Let It Be"),
                NativeTreeSelectOption("Get Back", "Get Back"),
            ),
        ),
    )
}

private fun createActionTreeSelectOptions(): List<NativeTreeSelectOption> {
    return listOf(createBeatlesTreeSelectOptions().first())
}

private fun createTreeSelectMappedOptions(): List<Map<String, Any?>> {
    return createBeatlesTreeSelectOptions().map { root ->
        mapOf(
            "whateverLabel" to root.label,
            "whateverKey" to root.key,
            "whateverChildren" to root.children.orEmpty().map { child ->
                mapOf(
                    "whateverLabel" to child.label,
                    "whateverKey" to child.key,
                    "disabled" to child.disabled,
                )
            },
        )
    }
}

private fun createAsyncTreeSelectOptions(): List<NativeTreeSelectOption> {
    return listOf(
        NativeTreeSelectOption(
            label = "l-0",
            key = "v-0",
            isLeaf = false,
        ),
    )
}

private fun asyncTreeSelectChildren(option: NativeTreeSelectOption): List<NativeTreeSelectOption> {
    val depth = option.label.count { it == '-' }
    return (0..depth).map { index ->
        NativeTreeSelectOption(
            label = "${option.label}-$index",
            key = "${option.key}-$index",
            isLeaf = depth >= 4,
        )
    }
}

private fun appendAsyncTreeSelectChildren(
    data: List<NativeTreeSelectOption>,
    targetKey: Any,
): List<NativeTreeSelectOption> {
    fun update(option: NativeTreeSelectOption): NativeTreeSelectOption {
        if (option.key == targetKey) {
            return option.copy(children = asyncTreeSelectChildren(option))
        }
        return option.copy(children = option.children?.map(::update))
    }
    return data.map(::update)
}

private fun createFilePickerTreeSelectOptions(): List<NativeTreeSelectOption> {
    return listOf(
        NativeTreeSelectOption(
            label = "Folder-1",
            key = "Folder-1",
            children = listOf(
                NativeTreeSelectOption("File-1-1", "File-1-1"),
                NativeTreeSelectOption(
                    label = "Folder-1-2",
                    key = "Folder-1-2",
                    children = listOf(
                        NativeTreeSelectOption("File-1-2-1", "File-1-2-1"),
                        NativeTreeSelectOption("File-1-2-2", "File-1-2-2"),
                    ),
                ),
            ),
        ),
        NativeTreeSelectOption(
            label = "Folder-2",
            key = "Folder-2",
            children = listOf(
                NativeTreeSelectOption("File-2-1", "File-2-1"),
                NativeTreeSelectOption("File-2-2", "File-2-2"),
            ),
        ),
    )
}

private fun treeSelectApiRows(): List<DocApiRow> {
    return listOf(
        DocApiRow("modifier", "Modifier", "Modifier", "Compose 外层布局修饰。"),
        DocApiRow("options", "List<NativeTreeSelectOption>", "emptyList()", "树型选择选项，结构与 NativeTreeOption 一致。"),
        DocApiRow("nativeTreeSelectOptionsFromMaps", "helper", "-", "把自定义字段名的数据转换为 NativeTreeSelectOption，对应 Naive UI 的 key-field、label-field、children-field、disabled-field、checkboxDisabledField 和 isLeafField。"),
        DocApiRow("value / defaultValue", "Any?", "null", "单选受控值与只初始化一次的非受控默认值；key 需要和选项 key 对应。"),
        DocApiRow("values / defaultValues", "List<Any>? / List<Any>", "null / emptyList()", "多选受控值与只初始化一次的非受控默认值。"),
        DocApiRow("controlled", "Boolean", "false", "显式受控模式，可表达单选 null 或多选 null 的受控空状态。"),
        DocApiRow("multiple", "Boolean", "false", "是否支持多选。"),
        DocApiRow("checkable", "Boolean", "false", "是否使用 Checkbox 进行选择。"),
        DocApiRow("cascade", "Boolean", "false", "配合 multiple 和 checkable 使用时启用级联勾选。"),
        DocApiRow("checkStrategy", "NativeTreeCheckStrategy", "All", "控制多选勾选值的显示策略：All、Parent、Child。"),
        DocApiRow("allowCheckingNotLoaded", "Boolean", "false", "级联勾选时是否允许勾选未加载完成的异步节点。"),
        DocApiRow("filterable", "Boolean", "false", "是否允许输入关键字过滤树节点。"),
        DocApiRow("filter", "(String, NativeTreeSelectOption) -> Boolean", "null", "自定义过滤逻辑；未传时按节点 label 包含关系过滤。"),
        DocApiRow("clearFilterAfterSelect", "Boolean", "true", "可过滤时，选中节点后是否清空当前搜索关键字。"),
        DocApiRow("clearable", "Boolean", "false", "是否显示清除按钮。"),
        DocApiRow("consistentMenuWidth", "Boolean", "true", "弹出菜单宽度是否和触发框一致；开启时可以配合虚拟滚动。"),
        DocApiRow("bordered", "Boolean", "true", "是否显示触发框边框。"),
        DocApiRow("disabled", "Boolean?", "null", "禁用状态；null 时继承 Form / ConfigProvider。"),
        DocApiRow("loading", "Boolean", "false", "是否显示触发框加载状态。"),
        DocApiRow("placeholder", "String?", "locale.selectPlaceholder", "占位文本；未传时读取当前语言包的 Select 占位。"),
        DocApiRow("defaultShow / show", "Boolean / Boolean?", "false / null", "非受控默认展开与受控展开状态。"),
        DocApiRow("placement", "NativeSelectPlacement", "BottomStart", "弹出菜单位置。"),
        DocApiRow("maxTagCount", "Int?", "null", "多选时最多直接显示多少个标签；Compose 侧当前支持数字上限。"),
        DocApiRow("showPath", "Boolean", "false", "是否在已选内容中显示节点完整路径。"),
        DocApiRow("separator", "String", "\" / \"", "showPath 开启时的路径分隔符。"),
        DocApiRow("showLine", "Boolean", "false", "是否显示树节点连接线。"),
        DocApiRow("defaultExpandAll / defaultExpandedKeys / expandedKeys", "Boolean / List<Any>", "false / emptyList()", "默认展开只初始化一次；expandedKeys 非 null 时受控。"),
        DocApiRow("indent", "Dp", "24.dp", "树的每一级缩进宽度。"),
        DocApiRow("indeterminateKeys", "List<Any>?", "null", "受控半选节点；未传时由 TreeSelect 根据勾选状态推导。"),
        DocApiRow("watchProps", "Set<NativeTreeWatchProp>", "emptySet()", "监听 defaultExpandedKeys 变化并同步非受控展开状态；沿用 NativeTree 的 watchProps 枚举。"),
        DocApiRow("menuMaxHeight", "Dp", "320.dp", "弹出菜单最大高度。"),
        DocApiRow("virtualScroll", "Boolean", "true", "菜单宽度一致时直接启用树菜单虚拟滚动，不再等待节点数阈值。"),
        DocApiRow("size", "NativeSize?", "null", "组件尺寸；null 时继承 Form / ConfigProvider。"),
        DocApiRow("status", "NativeStatus?", "null", "验证状态，可脱离表单单独使用。"),
        DocApiRow("nodeProps", "(NativeTreeSelectOption) -> NativeTreeNodeProps", "null", "自定义节点事件和修饰符，对应 Naive UI node-props 的 Compose 表达。"),
        DocApiRow("overrideDefaultNodeClickBehavior", "(NativeTreeSelectOption) -> NativeTreeClickBehavior", "null", "覆盖默认节点点击行为，可用于文件选择器这类只允许选择叶子节点的场景。"),
        DocApiRow("renderLabel / renderPrefix / renderSuffix", "@Composable", "null", "自定义树节点标签、前缀和后缀渲染。"),
        DocApiRow("renderTag", "@Composable", "null", "自定义多选标签渲染。"),
        DocApiRow("renderSwitcherIcon", "@Composable", "null", "自定义树节点展开图标。"),
        DocApiRow("header / action / empty / arrow", "@Composable", "null", "弹出菜单头部、底部操作、空状态和箭头插槽。"),
        DocApiRow("to / menuProps / ellipsisTagPopoverProps", "DOM props", "-", "Web DOM 容器、HTML 属性和 Popover props 不直接搬到 Compose；使用 Modifier、placement、maxTagCount 与公共浮层底座表达。"),
        DocApiRow("controller", "NativeTreeSelectController?", "null", "稳定绑定最新状态，暴露 focus、blur、focusInput、blurInput、open、close、clear 与数据快照方法。"),
        DocApiRow("触屏平台", "Android / touch Web", "-", "跳过 hover/cursor，保持清空操作可见；树交互继续使用 NativeTree 的触摸路径。"),
        DocApiRow("性能", "options / slots", "-", "大树保持唯一 key、不可变 options 和稳定 filter/render lambda；consistentMenuWidth=false 时不启用虚拟滚动。"),
    )
}

private fun treeSelectEventRows(): List<DocApiRow> {
    return listOf(
        DocApiRow("onValueChange", "(Any?) -> Unit", "-", "单选值变化回调。"),
        DocApiRow("onValuesChange", "(List<Any>) -> Unit", "null", "多选值变化回调。"),
        DocApiRow("onUpdateValue / onUpdateValues", "(value, option, meta) -> Unit", "null", "带选项与动作信息的值变化回调。"),
        DocApiRow("onUpdateExpandedKeys", "(keys, options, meta) -> Unit", "null", "树节点展开状态变化回调。"),
        DocApiRow("onUpdateIndeterminateKeys", "(keys, options) -> Unit", "null", "半选节点变化回调。"),
        DocApiRow("onLoad", "suspend (option) -> Boolean?", "null", "异步加载节点数据，返回 false 可阻止本次展开。"),
        DocApiRow("onFocus / onBlur / onShowChange", "callbacks", "null", "聚焦、失焦与弹层显示状态变化回调。"),
    )
}

private fun treeSelectOptionControllerRows(): List<DocApiRow> {
    return listOf(
        DocApiRow("NativeTreeSelectOption.key", "Any", "-", "节点 key，需要在同一棵树中唯一。"),
        DocApiRow("NativeTreeSelectOption.label", "String", "-", "节点显示文本。"),
        DocApiRow("NativeTreeSelectOption.children", "List<NativeTreeSelectOption>?", "null", "子节点；异步未加载节点保持 null 并设置 isLeaf=false。"),
        DocApiRow("NativeTreeSelectOption.disabled", "Boolean", "false", "禁用当前选项。"),
        DocApiRow("NativeTreeSelectOption.checkboxDisabled", "Boolean", "false", "只禁用当前选项的 checkbox。"),
        DocApiRow("NativeTreeSelectOption.isLeaf", "Boolean?", "null", "显式声明是否叶子节点；异步加载时常用 false。"),
        DocApiRow("NativeTreeSelectOption.prefix / suffix", "@Composable (() -> Unit)?", "null", "节点级前缀和后缀插槽，未传 renderPrefix / renderSuffix 时可直接使用。"),
        DocApiRow("NativeTreeRenderState", "option / checked / selected", "-", "renderLabel、renderPrefix、renderSuffix 的渲染状态。"),
        DocApiRow("NativeTreeSelectUpdateMeta", "option / action", "-", "onUpdateValue 与 onUpdateValues 的动作元信息。"),
        DocApiRow("NativeTreeSelectUpdateAction", "Select / Unselect / Delete / Clear", "-", "值变化动作类型。"),
        DocApiRow("NativeTreeSelectDataSnapshot", "keys / options", "-", "控制器返回的 key 列表与对应节点快照。"),
        DocApiRow("NativeTreeWatchProp", "DefaultCheckedKeys / DefaultSelectedKeys / DefaultExpandedKeys", "-", "需要同步的非受控默认值字段；TreeSelect 当前主要使用 DefaultExpandedKeys。"),
        DocApiRow("NativeTreeNodeProps", "modifier / click callbacks", "NativeTreeNodeProps()", "节点修饰符与点击、双击、右键事件。"),
        DocApiRow("NativeTreeSelectController.clear", "() -> Unit", "-", "清空当前选择。"),
        DocApiRow("NativeTreeSelectController.focus / blur", "() -> Unit", "-", "聚焦或失焦 TreeSelect 触发框。"),
        DocApiRow("NativeTreeSelectController.focusInput / blurInput", "() -> Unit", "-", "可过滤模式下聚焦或失焦输入框。"),
        DocApiRow("NativeTreeSelectController.open / close", "() -> Unit", "-", "命令式打开或关闭下拉菜单。"),
        DocApiRow("NativeTreeSelectController.getCheckedData", "() -> NativeTreeSelectDataSnapshot", "-", "获取当前勾选 key 与对应节点。"),
        DocApiRow("NativeTreeSelectController.getIndeterminateData", "() -> NativeTreeSelectDataSnapshot", "-", "获取当前半选 key 与对应节点。"),
    )
}

private fun basicTreeSelectCode() = """
var value by remember { mutableStateOf<Any?>("Drive My Car") }

NativeTreeSelect(
    options = createBeatlesTreeSelectOptions(),
    value = value,
    onValueChange = { value = it },
)
""".trimIndent()

private fun customFieldTreeSelectCode() = """
// Compose 主 API 使用强类型 option；字段名不同的数据先转换。
val options = nativeTreeSelectOptionsFromMaps(
    rawOptions = remoteOptions,
    keyField = "whateverKey",
    labelField = "whateverLabel",
    childrenField = "whateverChildren",
)

NativeTreeSelect(
    options = options,
    value = value,
    onValueChange = { value = it },
)
""".trimIndent()

private fun multipleTreeSelectCode() = """
var values by remember { mutableStateOf(listOf<Any>("Norwegian Wood")) }

NativeTreeSelect(
    options = options,
    value = null,
    onValueChange = {},
    multiple = true,
    values = values,
    onValuesChange = { values = it },
)
""".trimIndent()

private fun checkboxTreeSelectCode() = """
NativeTreeSelect(
    options = options,
    value = null,
    onValueChange = {},
    multiple = true,
    cascade = true,
    checkable = true,
    values = values,
    onValuesChange = { values = it },
)
""".trimIndent()

private fun checkStrategyTreeSelectCode() = """
// All / Parent / Child 与 Naive UI check-strategy 语义一致。
NativeTreeSelect(
    options = options,
    value = null,
    onValueChange = {},
    multiple = true,
    cascade = true,
    checkable = true,
    checkStrategy = strategy,
    values = values,
    onValuesChange = { values = it },
)
""".trimIndent()

private fun showLineTreeSelectCode() = """
NativeTreeSelect(
    options = options,
    value = value,
    onValueChange = { value = it },
    showLine = true,
    defaultExpandAll = true,
)
""".trimIndent()

private fun filterableTreeSelectCode() = """
NativeTreeSelect(
    options = options,
    value = value,
    onValueChange = { value = it },
    filterable = true,
    clearable = true,
)

// clearFilterAfterSelect = false 时，多选后保留当前搜索词。
NativeTreeSelect(
    options = options,
    value = null,
    onValueChange = {},
    multiple = true,
    checkable = true,
    filterable = true,
    clearFilterAfterSelect = false,
    values = values,
    onValuesChange = { values = it },
)
""".trimIndent()

private fun actionTreeSelectCode() = """
NativeTreeSelect(
    options = options,
    value = value,
    onValueChange = { value = it },
    header = { Text("不知道放些什么") },
    action = { Text("你可以在这里自定义一些操作") },
)
""".trimIndent()

private fun asyncTreeSelectCode() = """
// 异步节点保持 children = null 且 isLeaf = false。
// onLoad 完成后更新数据源；返回 false 可以阻止本次展开。
NativeTreeSelect(
    options = data,
    value = null,
    onValueChange = {},
    multiple = true,
    checkable = true,
    cascade = cascade,
    checkStrategy = strategy,
    showPath = showPath,
    allowCheckingNotLoaded = cascade,
    values = values,
    onValuesChange = { values = it },
    onLoad = { option ->
        delay(1000)
        data = appendChildren(data, option.key)
        true
    },
)
""".trimIndent()

private fun statusTreeSelectCode() = """
NativeTreeSelect(options = emptyList(), value = null, onValueChange = {}, status = NativeStatus.Warning, placeholder = "")
NativeTreeSelect(options = emptyList(), value = null, onValueChange = {}, status = NativeStatus.Error, placeholder = "")
""".trimIndent()

private fun filePickerTreeSelectCode() = """
NativeTreeSelect(
    options = options,
    value = value,
    onValueChange = { value = it },
    // 文件夹只展开，不进入选中值；文件保持默认选择行为。
    overrideDefaultNodeClickBehavior = { option ->
        if (option.children != null) NativeTreeClickBehavior.ToggleExpand
        else NativeTreeClickBehavior.Default
    },
)
""".trimIndent()

private fun renderTreeSelectCode() = """
NativeTreeSelect(
    options = options,
    value = null,
    onValueChange = {},
    multiple = true,
    values = values,
    onValuesChange = { values = it },
    renderLabel = { state -> Text(state.option.label) },
    renderPrefix = { state -> IconForNode(state) },
    renderSuffix = { state -> Text(if (state.option.children.isNullOrEmpty()) "song" else "album") },
    // 自定义 switcher icon 会由 Tree 根据展开状态统一旋转。
    renderSwitcherIcon = { _, _, _ ->
        NativeIcon(size = 14.dp) {
            DemoXIcon("ionicons5:ChevronForward", size = 14.dp)
        }
    },
    renderTag = { option, close ->
        NativeTag(type = NativeTagType.Error, closable = !option.disabled, onClose = close) {
            NativeTagText(option.label)
        }
    },
)
""".trimIndent()

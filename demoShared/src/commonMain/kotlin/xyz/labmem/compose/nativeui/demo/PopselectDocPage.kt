package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private fun popselectDemoTitleKey(id: String): String = "demo.popselect.demos.$id.title"

private fun popselectDemoDescriptionKey(id: String): String = "demo.popselect.demos.$id.description"

private fun popselectApiSectionKey(id: String): String = "demo.popselect.apiSections.$id"

@Composable
private fun popselectMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun popselectApiRow(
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
    descriptionKey = "demo.popselect.api.$section.$key",
)

@Composable
fun PopselectPageAdvanced() {
    DocPageHeader(
        title = "弹出选择 Popselect",
        subtitle = "如果你想选择一些数据，还不想看到那个框子，可以使用 Popselect。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                popselectCard("basic", "基础用法", "点击按钮弹出选择菜单。", popselectBasicCode()) {
                    PopselectBasicDemo()
                },
                popselectCard("size", "尺寸", "Popselect 复用 Select 菜单的尺寸。", popselectSizeCode()) {
                    PopselectSizeDemo()
                },
                popselectCard("scrollable", "可滚动", "大量选项时菜单区域会限制高度并显示滚动条。", popselectScrollableCode()) {
                    PopselectScrollableDemo()
                },
                popselectCard("multiple", "多选", "多选时点击选项只切换值，不会关闭弹层。", popselectMultipleCode()) {
                    PopselectMultipleDemo()
                },
                popselectCard("slot", "插槽", "header、empty 与 action 可以定制菜单上下区域和空状态。", popselectSlotCode()) {
                    PopselectSlotDemo()
                },
                popselectCard("cancelable", "可取消", "单值的弹出选择可以取消选中值。", popselectCancelableCode()) {
                    PopselectCancelableDemo()
                },
                popselectCard("typed", "自定义渲染", "使用数字值、自定义标签和行属性。", popselectTypedRenderCode()) {
                    PopselectTypedRenderDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Popselect Props",
        titleKey = popselectApiSectionKey("props"),
        rows = listOf(
            popselectApiRow("props", "options", "options", "List<NativeSelectEntry>", "[]", "选项列表，复用 NativeSelectOption 和 NativeSelectGroupOption。"),
            popselectApiRow("props", "value", "value / onValueChange", "String? / ((String?) -> Unit)?", "-", "单选值与更新回调；对应 Naive 的 value 与 on-update:value。"),
            popselectApiRow("props", "values", "values / onValuesChange", "List<String> / ((List<String>) -> Unit)?", "emptyList() / null", "多选值与更新回调。"),
            popselectApiRow("props", "multiple", "multiple", "Boolean", "false", "是否启用多选。"),
            popselectApiRow("props", "cancelable", "cancelable", "Boolean", "false", "单选时再次点击当前选项会清空值，并保持弹层打开。"),
            popselectApiRow("props", "size", "size", "NativeSize", "Medium", "菜单项尺寸；当前使用 NativeUI 的 Tiny / Small / Medium / Large 尺寸体系。"),
            popselectApiRow("props", "trigger", "trigger", "NativePopoverTrigger", "Hover", "触发方式，复用 Popover 的 Hover / Click / Focus / Manual；无鼠标悬浮能力时 Hover 自动按 Click 处理。"),
            popselectApiRow("props", "placement", "placement", "NativePopoverPlacement", "Bottom", "弹出位置，默认与 Naive Popselect 的 bottom 对齐。"),
            popselectApiRow("props", "show", "show / defaultShow", "Boolean? / Boolean", "null / false", "受控显示状态与非受控初始显示状态。"),
            popselectApiRow("props", "disabled", "disabled", "Boolean", "false", "禁用触发器并隐藏弹层。"),
            popselectApiRow("props", "showCheckmark", "showCheckmark", "Boolean", "true", "是否在菜单右侧显示选中勾选标记。"),
            popselectApiRow("props", "scrollable", "scrollable", "Boolean", "false", "是否启用高度限制和 NativeUI 滚动条；未开启时普通菜单按内容自然展开。"),
            popselectApiRow("props", "virtualScroll", "virtualScroll", "Boolean", "false", "默认标签渲染下可启用虚拟滚动；自定义 label 或插槽时自动退回普通滚动。"),
            popselectApiRow("props", "renderLabel", "renderLabel", "@Composable (NativeSelectOption, Boolean) -> Unit", "null", "自定义选项标签内容。"),
            popselectApiRow("props", "nodeProps", "nodeProps", "(NativeSelectOption) -> NativePopselectNodeProps", "null", "为选项行追加 modifier、点击和右键回调。"),
            popselectApiRow("props", "timing", "delayMillis / durationMillis / keepAliveOnHover / flip / animated", "Popover props", "100 / 100 / true / true / true", "透传 Popover 的 hover 延迟、离开延迟、悬浮保持、翻转和动画开关。"),
        ),
        eventRows = listOf(
            popselectApiRow("events", "onValueChangeWithOption", "onValueChangeWithOption", "((String?, NativeSelectOption?) -> Unit)?", "null", "单选更新时同时返回 option；取消时返回 null。"),
            popselectApiRow("events", "onValuesChangeWithOptions", "onValuesChangeWithOptions", "((List<String>, List<NativeSelectOption>) -> Unit)?", "null", "多选更新时同时返回当前 options。"),
            popselectApiRow("events", "onUpdateShow", "onUpdateShow", "((Boolean) -> Unit)?", "null", "弹层显示状态变化回调。"),
            popselectApiRow("events", "onClickOutside", "onClickOutside", "(() -> Unit)?", "null", "点击弹层外部时触发；只有 Click trigger 会关闭，Hover / Focus / Manual 仅回调。"),
        ),
    )

    DocApiSection(
        title = "Slots / Methods / Differences",
        titleKey = popselectApiSectionKey("usage"),
        rows = listOf(
            popselectApiRow("usage", "trigger", "content", "@Composable () -> Unit", "-", "触发弹出选择的内容，对应 Naive default slot。"),
            popselectApiRow("usage", "header", "header", "@Composable () -> Unit", "null", "菜单头部区域。"),
            popselectApiRow("usage", "action", "action", "@Composable () -> Unit", "null", "菜单底部操作区域。"),
            popselectApiRow("usage", "empty", "empty", "@Composable () -> Unit", "null", "无选项时的空状态区域。"),
            DocApiRow(
                "style",
                "NativePopselectStyle",
                "NativePopselectStyle()",
                "覆盖 trigger/panel/menu/option/group/header/action/empty/checkmark；重复项使用 value 或 group key。",
                descriptionKey = "demo.customization.api.popselect.style",
            ),
            DocApiRow(
                "interactions",
                "NativePopselectInteractions",
                "NativePopselectInteractions()",
                "选择先更新 value，再派发 option/checkmark 与 menu root；disabled option 不派发操作事件。",
                descriptionKey = "demo.customization.api.popselect.interactions",
            ),
            popselectApiRow("usage", "controller", "NativePopoverController", "setShow / syncPosition", "null", "Popselect 的命令式能力等同 Popover；一个 controller 只绑定一个当前浮层，旧 owner 销毁不会清除新绑定；选中后组件也会主动刷新定位。"),
            popselectApiRow("usage", "optionTypes", "NativeSelectOption / NativeSelectGroupOption", "data class", "-", "与 Select 共享选项模型；Compose 侧使用 String value。"),
            popselectApiRow("usage", "typed", "NativeTypedPopselect<T>", "Composable", "-", "需要 Naive 的 string / number 原始值语义时使用 typed 入口。"),
            popselectApiRow("usage", "popoverBase", "Popover props", "-", "-", "Popselect 复用 Popover 定位、触发、延迟、翻转和动画；showArrow 固定按 Popover 默认显示。"),
            popselectApiRow("usage", "dom", "DOM-only props", "-", "-", "Naive 的 class/style/to/z-index/displayDirective/scrollbarProps/on-change 等浏览器或浮层扩展能力不伪造同名参数；使用 modifier、滚动条默认行为和 onValueChangeWithOption 替代。"),
        ),
    )
}

private fun popselectCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = popselectDemoTitleKey(id),
    descriptionKey = popselectDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun PopselectBasicDemo() {
    val options = remember { popselectBeatlesOptions() }
    var value by remember { mutableStateOf<String?>("Drive My Car") }
    NativePopselect(
        options = options,
        value = value,
        onValueChange = { value = it },
        trigger = NativePopoverTrigger.Click,
    ) {
        NativeButton(text = value ?: popselectMessage("demo.popselect.samples.choose", "弹出选择")) {}
    }
}

@Composable
private fun PopselectCancelableDemo() {
    val options = remember { popselectCancelableOptions() }
    val labels = remember(options) { popselectLabelMap(options) }
    var value by remember { mutableStateOf<String?>("song1") }
    NativePopselect(
        options = options,
        value = value,
        onValueChange = { value = it },
        trigger = NativePopoverTrigger.Click,
        cancelable = true,
    ) {
        NativeButton(text = value?.let(labels::get) ?: popselectMessage("demo.popselect.samples.choose", "弹出选择")) {}
    }
}

@Composable
private fun PopselectSizeDemo() {
    val options = remember { popselectCompactOptions() }
    var value by remember { mutableStateOf<String?>("Drive My Car") }
    NativeSpace(size = 10.dp, wrap = true) {
        listOf(NativeSize.Small, NativeSize.Medium, NativeSize.Large).forEach { size ->
            NativePopselect(
                options = options,
                value = value,
                onValueChange = { value = it },
                trigger = NativePopoverTrigger.Click,
                size = size,
            ) {
                NativeButton(
                    text = when (size) {
                        NativeSize.Small -> "Small"
                        NativeSize.Medium -> "Medium"
                        NativeSize.Large -> "Large"
                        NativeSize.Tiny -> "Tiny"
                    },
                    size = size,
                ) {}
            }
        }
    }
}

@Composable
private fun PopselectScrollableDemo() {
    val options = remember { popselectScrollableOptions() }
    val labels = remember(options) { popselectLabelMap(options) }
    var value by remember { mutableStateOf<String?>("song8") }
    NativePopselect(
        options = options,
        value = value,
        onValueChange = { value = it },
        trigger = NativePopoverTrigger.Click,
        scrollable = true,
        placement = NativePopoverPlacement.Bottom,
    ) {
        NativeButton(text = value?.let(labels::get) ?: popselectMessage("demo.popselect.samples.choose", "弹出选择")) {}
    }
}

@Composable
private fun PopselectMultipleDemo() {
    val options = remember { popselectOasisOptions() }
    var values by remember { mutableStateOf(listOf("Wonderwall", "Don't Look Back in Anger")) }
    NativePopselect(
        options = options,
        value = null,
        onValueChange = null,
        values = values,
        onValuesChange = { values = it },
        trigger = NativePopoverTrigger.Click,
        multiple = true,
    ) {
        val text = values.takeIf { it.isNotEmpty() }
            ?.joinToString()
            ?: popselectMessage("demo.popselect.samples.emptySelection", "没了")
        NativeButton(text = text) {}
    }
}

@Composable
private fun PopselectTypedRenderDemo() {
    val options = remember { popselectTypedOptions() }
    val labels = remember(options) {
        options.filterIsInstance<NativeTypedSelectOption<Int>>().associate { it.value to it.label }
    }
    var value by remember { mutableStateOf<Int?>(2) }
    var lastTouched by remember { mutableStateOf("Penny Lane") }
    NativeSpace(size = 10.dp, vertical = true) {
        NativeTypedPopselect(
            options = options,
            value = value,
            onValueChange = { value = it },
            trigger = NativePopoverTrigger.Click,
            renderLabel = { option, selected ->
                Text(
                    text = if (selected) "${option.label} #${option.value}" else option.label,
                    color = if (selected) {
                        NativeThemeDefaults.semantic.select.optionSelectedText
                    } else {
                        NativeThemeDefaults.palette.text
                    },
                )
            },
            nodeProps = { option ->
                NativePopselectNodeProps(onClick = { lastTouched = option.label })
            },
        ) {
            NativeButton(text = value?.let(labels::get) ?: popselectMessage("demo.popselect.samples.choose", "弹出选择")) {}
        }
        NativeText(
            text = popselectMessage("demo.popselect.samples.lastTouched", "最近点击：") + lastTouched,
            depth = NativeTypographyDepth.Three,
        )
    }
}

@Composable
private fun PopselectSlotDemo() {
    val controller = rememberNativePopoverController()
    NativePopselect(
        options = emptyList(),
        value = null,
        onValueChange = null,
        trigger = NativePopoverTrigger.Click,
        controller = controller,
        header = {
            NativeText(popselectMessage("demo.popselect.samples.slotHeader", "歌曲候选"))
        },
        empty = {
            NativeEmpty(
                text = popselectMessage("demo.popselect.samples.slotEmpty", "暂无候选项"),
                showIcon = false,
                verticalPadding = 4.dp,
            )
        },
        action = {
            NativeButton(
                text = popselectMessage("demo.popselect.samples.slotAction", "知道了"),
                size = NativeSize.Small,
                onClick = { controller.setShow(false) },
            )
        },
    ) {
        NativeButton(text = popselectMessage("demo.popselect.samples.openEmpty", "打开空菜单")) {}
    }
}

private fun popselectBeatlesOptions(): List<NativeSelectEntry> = listOf(
    NativeSelectOption("Drive My Car", "Drive My Car"),
    NativeSelectOption("Norwegian Wood", "Norwegian Wood"),
    NativeSelectOption("You Won't See", "You Won't See", disabled = true),
    NativeSelectOption("Nowhere Man", "Nowhere Man"),
    NativeSelectOption("Think For Yourself", "Think For Yourself"),
    NativeSelectOption("The Word", "The Word"),
    NativeSelectOption("Michelle", "Michelle", disabled = true),
    NativeSelectOption("What goes on", "What goes on"),
    NativeSelectOption("Girl", "Girl"),
    NativeSelectOption("I'm looking through you", "I'm looking through you"),
    NativeSelectOption("In My Life", "In My Life"),
    NativeSelectOption("Wait", "Wait"),
)

private fun popselectCancelableOptions(): List<NativeSelectEntry> = listOf(
    NativeSelectOption("Everybody's Got Something to Hide Except Me and My Monkey", "song0", disabled = true),
    NativeSelectOption("Drive My Car", "song1"),
    NativeSelectOption("Norwegian Wood", "song2"),
    NativeSelectOption("You Won't See", "song3", disabled = true),
    NativeSelectOption("Nowhere Man", "song4"),
    NativeSelectOption("Think For Yourself", "song5"),
    NativeSelectOption("The Word", "song6"),
    NativeSelectOption("Michelle", "song7", disabled = true),
    NativeSelectOption("What goes on", "song8"),
    NativeSelectOption("Girl", "song9"),
    NativeSelectOption("I'm looking through you", "song10"),
    NativeSelectOption("In My Life", "song11"),
    NativeSelectOption("Wait", "song12"),
)

private fun popselectCompactOptions(): List<NativeSelectEntry> = listOf(
    NativeSelectOption("Drive My Car", "Drive My Car"),
    NativeSelectOption("Norwegian Wood", "Norwegian Wood"),
    NativeSelectOption("Nowhere Man", "Nowhere Man"),
)

private fun popselectScrollableOptions(): List<NativeSelectEntry> = listOf(
    NativeSelectGroupOption(
        key = "rubber-soul",
        label = "Rubber Soul",
        children = popselectCancelableOptions().filterIsInstance<NativeSelectOption>(),
    ),
    NativeSelectGroupOption(
        key = "revolver",
        label = "Revolver",
        children = listOf(
            NativeSelectOption("Taxman", "revolver1"),
            NativeSelectOption("Eleanor Rigby", "revolver2"),
            NativeSelectOption("I'm Only Sleeping", "revolver3"),
            NativeSelectOption("Love You To", "revolver4"),
            NativeSelectOption("Here, There and Everywhere", "revolver5"),
            NativeSelectOption("Yellow Submarine", "revolver6"),
            NativeSelectOption("She Said She Said", "revolver7"),
        ),
    ),
)

private fun popselectOasisOptions(): List<NativeSelectEntry> = listOf(
    NativeSelectOption("Rock 'n' Roll Star", "Rock 'n' Roll Star"),
    NativeSelectOption("Live Forever", "Live Forever"),
    NativeSelectOption("Supersonic", "Supersonic"),
    NativeSelectOption("Wonderwall", "Wonderwall"),
    NativeSelectOption("Don't Look Back in Anger", "Don't Look Back in Anger"),
    NativeSelectOption("Champagne Supernova", "Champagne Supernova"),
)

private fun popselectTypedOptions(): List<NativeTypedSelectEntry<Int>> = listOf(
    NativeTypedSelectOption("Hey Jude", 1),
    NativeTypedSelectOption("Penny Lane", 2),
    NativeTypedSelectOption("Let It Be", 3),
    NativeTypedSelectOption("Something", 4, disabled = true),
)

private fun popselectLabelMap(options: List<NativeSelectEntry>): Map<String, String> = buildMap {
    options.forEach { entry ->
        when (entry) {
            is NativeSelectOption -> put(entry.value, entry.label)
            is NativeSelectGroupOption -> entry.children.forEach { put(it.value, it.label) }
        }
    }
}

private fun popselectBasicCode(): String = """
var value by remember { mutableStateOf<String?>("Drive My Car") }
val options = listOf(
    NativeSelectOption("Drive My Car", "Drive My Car"),
    NativeSelectOption("Norwegian Wood", "Norwegian Wood"),
    NativeSelectOption("You Won't See", "You Won't See", disabled = true)
)

NativePopselect(
    options = options,
    value = value,
    onValueChange = { value = it },
    trigger = NativePopoverTrigger.Click
) {
    NativeButton(text = value ?: "弹出选择") {}
}
""".trimIndent()

private fun popselectCancelableCode(): String = """
var value by remember { mutableStateOf<String?>("song1") }

NativePopselect(
    options = popselectCancelableOptions(),
    value = value,
    onValueChange = { value = it },
    trigger = NativePopoverTrigger.Click,
    cancelable = true
) {
    NativeButton(text = value ?: "弹出选择") {}
}
""".trimIndent()

private fun popselectSizeCode(): String = """
NativeSpace(size = 10.dp, wrap = true) {
    listOf(NativeSize.Small, NativeSize.Medium, NativeSize.Large).forEach { size ->
        NativePopselect(
            options = options,
            value = value,
            onValueChange = { value = it },
            trigger = NativePopoverTrigger.Click,
            size = size
        ) {
            NativeButton(text = size.name, size = size) {}
        }
    }
}
""".trimIndent()

private fun popselectScrollableCode(): String = """
NativePopselect(
    options = groupedOptions,
    value = value,
    onValueChange = { value = it },
    trigger = NativePopoverTrigger.Click,
    scrollable = true
) {
    NativeButton(text = labelOf(value) ?: "弹出选择") {}
}
""".trimIndent()

private fun popselectMultipleCode(): String = """
var values by remember { mutableStateOf(listOf("Wonderwall", "Don't Look Back in Anger")) }

NativePopselect(
    options = options,
    value = null,
    onValueChange = null,
    values = values,
    onValuesChange = { values = it },
    trigger = NativePopoverTrigger.Click,
    multiple = true
) {
    NativeButton(text = values.ifEmpty { listOf("没了") }.joinToString()) {}
}
""".trimIndent()

private fun popselectTypedRenderCode(): String = """
var value by remember { mutableStateOf<Int?>(2) }
var lastTouched by remember { mutableStateOf("Penny Lane") }

NativeTypedPopselect(
    options = listOf(
        NativeTypedSelectOption("Hey Jude", 1),
        NativeTypedSelectOption("Penny Lane", 2),
        NativeTypedSelectOption("Let It Be", 3)
    ),
    value = value,
    onValueChange = { value = it },
    trigger = NativePopoverTrigger.Click,
    renderLabel = { option, selected ->
        NativeText(if (selected) "${'$'}{option.label} #${'$'}{option.value}" else option.label)
    },
    nodeProps = { option ->
        NativePopselectNodeProps(onClick = { lastTouched = option.label })
    }
) {
    NativeButton(text = value?.toString() ?: "弹出选择") {}
}

NativeText("最近点击：${'$'}lastTouched", depth = NativeTypographyDepth.Three)
""".trimIndent()

private fun popselectSlotCode(): String = """
val controller = rememberNativePopoverController()

NativePopselect(
    options = emptyList(),
    value = null,
    onValueChange = null,
    trigger = NativePopoverTrigger.Click,
    controller = controller,
    header = { NativeText("歌曲候选") },
    empty = {
        NativeEmpty(text = "暂无候选项", showIcon = false, verticalPadding = 4.dp)
    },
    action = {
        NativeButton(text = "知道了", size = NativeSize.Small) {
            controller.setShow(false)
        }
    }
) {
    NativeButton(text = "打开空菜单") {}
}
""".trimIndent()

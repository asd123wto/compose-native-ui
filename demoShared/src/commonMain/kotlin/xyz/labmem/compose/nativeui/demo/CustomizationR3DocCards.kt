package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val R3CustomizationAccent = Color(0xFF0F766E)
private val R3CustomizationAccentSoft = Color(0x1714B8A6)
private val R3CustomizationBorder = Color(0xFF14B8A6)

@Composable
private fun r3CustomizationCard(
    componentKey: String,
    title: String,
    description: String,
    code: String,
    content: @Composable () -> Unit,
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
                fallback = "Part 样式与事件",
            ),
            description = locale.demoMessage(
                "demo.customization.$componentKey.demo.description",
                fallback = "内置行为先执行，再派发命中 part 和当前区域 root。",
            ),
            content = { CustomizationScopedTokenDemo { content() } },
        )
    }
}

@Composable
private fun R3CustomizationStatus(text: String) {
    val palette = NativeThemeDefaults.palette
    Text(
        text = text,
        color = palette.textMuted,
        fontSize = 12.sp,
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}

private fun r3PanelModifier(active: Boolean): Modifier = Modifier
    .border(
        width = if (active) 2.dp else 1.dp,
        color = if (active) R3CustomizationBorder else R3CustomizationAccent.copy(alpha = 0.45f),
        shape = RoundedCornerShape(6.dp),
    )

private fun r3PendingModifier(pending: Boolean): Modifier = Modifier.background(
    color = if (pending) R3CustomizationAccentSoft else Color.Transparent,
    shape = RoundedCornerShape(4.dp),
)

@Composable
internal fun tooltipCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "tooltip",
        title = "Tooltip 个性化",
        description = "trigger 与 Popup panel 使用独立 root，content/arrow 保留真实边界。",
        code = """
NativeTooltip(
    tooltip = "Inspector-ready tooltip",
    trigger = NativeTooltipTrigger.Click,
    style = NativeTooltipStyle(
        panel = NativeTooltipPartStyle { state ->
            Modifier.border(
                if (state.expanded) 2.dp else 1.dp,
                Color(0xFF14B8A6),
                RoundedCornerShape(6.dp),
            )
        },
    ),
    interactions = NativeTooltipInteractions(
        content = NativeInteractions(onClick = { /* content -> panel */ }),
    ),
) { NativeButton(text = "Open") {} }
""".trimIndent(),
    ) {
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeTooltip(
                tooltip = locale.demoMessage("demo.customization.r3.popupContent", fallback = "Popup part content"),
                trigger = NativeTooltipTrigger.Click,
                style = NativeTooltipStyle(
                    trigger = NativeTooltipPartStyle { r3PendingModifier(it.hovered) },
                    panel = NativeTooltipPartStyle { r3PanelModifier(it.expanded) },
                ),
                interactions = NativeTooltipInteractions(
                    trigger = NativeInteractions(onContextClick = { status = "trigger: context" }),
                    content = NativeInteractions(onClick = { status = "content -> panel" }),
                ),
            ) {
                NativeButton(text = locale.demoMessage("demo.customization.r3.open", fallback = "打开")) {}
            }
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun popoverCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "popover",
        title = "Popover 个性化",
        description = "panel/header/content/footer 可独立绘制并在 Popup root 内传播事件。",
        code = """
NativePopover(
    trigger = NativePopoverTrigger.Click,
    style = NativePopoverStyle(
        panel = NativePopoverPartStyle {
            Modifier.border(2.dp, Color(0xFF14B8A6), RoundedCornerShape(6.dp))
        },
    ),
    interactions = NativePopoverInteractions(header = NativeInteractions(onClick = {})),
    header = { Text("Header") },
    footer = { Text("Footer") },
    popover = { Text("Content") },
) { NativeButton(text = "Open") {} }
""".trimIndent(),
    ) {
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativePopover(
                trigger = NativePopoverTrigger.Click,
                style = NativePopoverStyle(
                    panel = NativePopoverPartStyle { r3PanelModifier(it.expanded) },
                    header = NativePopoverPartStyle { r3PendingModifier(it.hovered) },
                    footer = NativePopoverPartStyle { r3PendingModifier(it.hovered) },
                ),
                interactions = NativePopoverInteractions(
                    trigger = NativeInteractions(onContextClick = { status = "trigger: context" }),
                    header = NativeInteractions(onClick = { status = "header -> panel" }),
                    footer = NativeInteractions(onClick = { status = "footer -> panel" }),
                ),
                header = { Text(locale.demoMessage("demo.customization.r3.header", fallback = "头部")) },
                footer = { Text(locale.demoMessage("demo.customization.r3.footer", fallback = "底部")) },
                popover = { Text(locale.demoMessage("demo.customization.r3.popupContent", fallback = "Popup part content")) },
            ) {
                NativeButton(text = locale.demoMessage("demo.customization.r3.open", fallback = "打开")) {}
            }
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun popconfirmCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "popconfirm",
        title = "Popconfirm 个性化",
        description = "默认 action button 保留确认/取消状态，事件在回调完成后派发。",
        code = """
NativePopconfirm(
    text = "Continue?",
    style = NativePopconfirmStyle(
        positiveButton = NativePopconfirmPartStyle { state ->
            Modifier.background(
                if (state.loading) Color(0x1714B8A6) else Color.Transparent,
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativePopconfirmInteractions(
        positiveButton = NativeInteractions(onClick = { /* built-in first */ }),
    ),
) { NativeButton(text = "Delete") {} }
""".trimIndent(),
    ) {
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativePopconfirm(
                text = locale.demoMessage("demo.customization.r3.confirm", fallback = "确认执行此操作？"),
                onPositiveClick = { status = "built-in positive" },
                style = NativePopconfirmStyle(
                    panel = NativePopconfirmPartStyle { r3PanelModifier(it.expanded) },
                    positiveButton = NativePopconfirmPartStyle { r3PendingModifier(it.loading || it.hovered) },
                ),
                interactions = NativePopconfirmInteractions(
                    positiveButton = NativeInteractions(onClick = { status += " -> positiveButton" }),
                    negativeButton = NativeInteractions(onClick = { status = "negativeButton" }),
                ),
            ) {
                NativeButton(text = locale.demoMessage("demo.customization.r3.open", fallback = "打开")) {}
            }
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun popselectCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "popselect",
        title = "Popselect 个性化",
        description = "option/checkmark 使用 value identity，panel 与 trigger 分属两个 root。",
        code = """
NativePopselect(
    options = options,
    value = value,
    onValueChange = { value = it },
    style = NativePopselectStyle(
        option = NativePopselectPartStyle { state ->
            Modifier.background(
                if (state.pending) Color(0x1714B8A6) else Color.Transparent,
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativePopselectInteractions(
        option = NativePopselectPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
) { NativeButton(text = "Choose") {} }
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf<String?>(null) }
        var status by remember { mutableStateOf(waiting) }
        val options = remember {
            listOf(
                NativeSelectOption("Alpha", "alpha"),
                NativeSelectOption("Beta", "beta"),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativePopselect(
                options = options,
                value = value,
                onValueChange = { value = it },
                trigger = NativePopoverTrigger.Click,
                style = NativePopselectStyle(
                    panel = NativePopselectPartStyle { r3PanelModifier(it.expanded) },
                    option = NativePopselectPartStyle { r3PendingModifier(it.pending) },
                ),
                interactions = NativePopselectInteractions(
                    option = NativePopselectPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "option=${scope.key}, value=$value" })
                    },
                ),
            ) {
                NativeButton(text = locale.demoMessage("demo.customization.r3.choose", fallback = "选择")) {}
            }
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun dropdownCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "dropdown",
        title = "Dropdown 个性化",
        description = "option/group/divider 使用 node key，级联项同时携带 level。",
        code = """
NativeDropdown(
    options = options,
    trigger = NativeDropdownTrigger.Click,
    style = NativeDropdownStyle(
        option = NativeDropdownPartStyle { state ->
            Modifier.background(
                if (state.pending) Color(0x1714B8A6) else Color.Transparent,
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativeDropdownInteractions(
        option = NativeDropdownPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
) { NativeButton(text = "Menu") {} }
""".trimIndent(),
    ) {
        var selected by remember { mutableStateOf<Any?>(null) }
        var status by remember { mutableStateOf(waiting) }
        val options = remember {
            listOf(
                NativeDropdownOption("new", "New"),
                NativeDropdownOption("open", "Open"),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeDropdown(
                options = options,
                trigger = NativeDropdownTrigger.Click,
                value = selected,
                onSelect = { key, _ -> selected = key },
                style = NativeDropdownStyle(
                    menu = NativeDropdownPartStyle { r3PanelModifier(it.expanded) },
                    option = NativeDropdownPartStyle { r3PendingModifier(it.pending) },
                ),
                interactions = NativeDropdownInteractions(
                    option = NativeDropdownPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "key=${scope.nodeKey}, level=${scope.level}" })
                    },
                ),
            ) {
                NativeButton(text = locale.demoMessage("demo.customization.r3.open", fallback = "打开")) {}
            }
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun autoCompleteCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "auto-complete",
        title = "AutoComplete 个性化",
        description = "input 与 menu 独立登记，option 使用 value、group 使用 key。",
        code = """
NativeAutoComplete(
    value = value,
    onValueChange = { value = it },
    options = options,
    style = NativeAutoCompleteStyle(
        option = NativeAutoCompletePartStyle { state ->
            Modifier.background(
                if (state.pending) Color(0x1714B8A6) else Color.Transparent,
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativeAutoCompleteInteractions(
        option = NativeAutoCompletePartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf<String?>("") }
        var status by remember { mutableStateOf(waiting) }
        val options = remember {
            listOf(
                NativeAutoCompleteOption("Compose"),
                NativeAutoCompleteOption("Component"),
                NativeAutoCompleteOption("Customization"),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeAutoComplete(
                value = value,
                onValueChange = { value = it },
                options = options,
                placeholder = locale.demoMessage("demo.customization.r3.inputPlaceholder", fallback = "输入内容"),
                showEmpty = true,
                style = NativeAutoCompleteStyle(
                    input = NativeAutoCompletePartStyle { r3PendingModifier(it.focused) },
                    menu = NativeAutoCompletePartStyle { r3PanelModifier(it.expanded) },
                    option = NativeAutoCompletePartStyle { r3PendingModifier(it.pending) },
                ),
                interactions = NativeAutoCompleteInteractions(
                    option = NativeAutoCompletePartInteractions { scope ->
                        NativeInteractions(onClick = { status = "option=${scope.key}, value=$value" })
                    },
                ),
            )
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun cascaderCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "cascader",
        title = "Cascader 个性化",
        description = "option/checkbox 使用 typed value + level，菜单列保留独立 part。",
        code = """
NativeCascader(
    options = options,
    value = value,
    onValueChange = { value = it },
    style = NativeCascaderStyle(
        option = NativeCascaderPartStyle { state ->
            Modifier.background(
                if (state.pending) Color(0x1714B8A6) else Color.Transparent,
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativeCascaderInteractions(
        option = NativeCascaderPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf<Any?>(null) }
        var status by remember { mutableStateOf(waiting) }
        val options = remember {
            listOf(
                NativeCascaderOption(
                    label = "Platform",
                    value = "platform",
                    children = listOf(
                        NativeCascaderOption("Desktop", "desktop"),
                        NativeCascaderOption("Android", "android"),
                    ),
                ),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeCascader(
                options = options,
                value = value,
                onValueChange = { value = it },
                clearable = true,
                style = NativeCascaderStyle(
                    trigger = NativeCascaderPartStyle { r3PendingModifier(it.expanded) },
                    menu = NativeCascaderPartStyle { r3PanelModifier(it.expanded) },
                    option = NativeCascaderPartStyle { r3PendingModifier(it.pending) },
                ),
                interactions = NativeCascaderInteractions(
                    option = NativeCascaderPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "value=${scope.nodeKey}, level=${scope.level}" })
                    },
                ),
            )
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun colorPickerCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "color-picker",
        title = "ColorPicker 个性化",
        description = "swatch 使用颜色字符串，action 使用稳定 action key。",
        code = """
NativeColorPicker(
    value = value,
    onValueChange = { value = it },
    swatches = listOf("#0F766E", "#2563EB"),
    style = NativeColorPickerStyle(
        swatch = NativeColorPickerPartStyle { state ->
            Modifier.border(
                if (state.selected) 2.dp else 1.dp,
                Color(0xFF14B8A6),
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativeColorPickerInteractions(
        swatch = NativeColorPickerPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf<String?>("#0F766E") }
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeColorPicker(
                value = value,
                onValueChange = { value = it },
                swatches = listOf("#0F766E", "#2563EB", "#DC2626"),
                showPreview = true,
                style = NativeColorPickerStyle(
                    trigger = NativeColorPickerPartStyle { r3PendingModifier(it.expanded) },
                    panel = NativeColorPickerPartStyle { r3PanelModifier(it.expanded) },
                    swatch = NativeColorPickerPartStyle { r3PendingModifier(it.selected) },
                ),
                interactions = NativeColorPickerInteractions(
                    swatch = NativeColorPickerPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "swatch=${scope.swatchColor}, value=$value" })
                    },
                ),
            )
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun datePickerCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "date-picker",
        title = "DatePicker 个性化",
        description = "cell 使用时间戳 identity，导航、action 与 shortcut 使用各自稳定 key。",
        code = """
NativeDatePicker(
    value = value,
    controlled = true,
    onUpdateValue = { raw, _ -> value = raw },
    style = NativeDatePickerStyle(
        cell = NativeDatePickerPartStyle { state ->
            Modifier.background(
                if (state.pending) Color(0x1714B8A6) else Color.Transparent,
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativeDatePickerInteractions(
        cell = NativeDatePickerPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf<Any?>(null) }
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeDatePicker(
                value = value,
                controlled = true,
                clearable = true,
                onUpdateValue = { raw, _ -> value = raw },
                style = NativeDatePickerStyle(
                    trigger = NativeDatePickerPartStyle { r3PendingModifier(it.expanded) },
                    panel = NativeDatePickerPartStyle { r3PanelModifier(it.expanded) },
                    cell = NativeDatePickerPartStyle { r3PendingModifier(it.pending || it.today) },
                ),
                interactions = NativeDatePickerInteractions(
                    cell = NativeDatePickerPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "timestamp=${scope.timestamp}, value=$value" })
                    },
                ),
            )
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun timePickerCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "time-picker",
        title = "TimePicker 个性化",
        description = "option identity 固定为 unit + value，禁用 option/action 不派发操作事件。",
        code = """
NativeTimePicker(
    value = value,
    controlled = true,
    onUpdateValue = { next, _ -> value = next },
    style = NativeTimePickerStyle(
        option = NativeTimePickerPartStyle { state ->
            Modifier.background(
                if (state.pending) Color(0x1714B8A6) else Color.Transparent,
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativeTimePickerInteractions(
        option = NativeTimePickerPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf<Long?>(null) }
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeTimePicker(
                value = value,
                controlled = true,
                clearable = true,
                onUpdateValue = { next, _ -> value = next },
                style = NativeTimePickerStyle(
                    trigger = NativeTimePickerPartStyle { r3PendingModifier(it.expanded) },
                    panel = NativeTimePickerPartStyle { r3PanelModifier(it.expanded) },
                    option = NativeTimePickerPartStyle { r3PendingModifier(it.pending || it.active) },
                ),
                interactions = NativeTimePickerInteractions(
                    option = NativeTimePickerPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "${scope.unit}:${scope.value}" })
                    },
                ),
            )
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun treeSelectCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "tree-select",
        title = "TreeSelect 个性化",
        description = "tag 使用 selected key；tree 只登记包裹区域，节点仍由 NativeTree 负责。",
        code = """
NativeTreeSelect(
    options = options,
    value = null,
    onValueChange = {},
    values = values,
    onValuesChange = { values = it },
    multiple = true,
    style = NativeTreeSelectStyle(
        tag = NativeTreeSelectPartStyle { state ->
            Modifier.border(
                if (state.selected) 2.dp else 1.dp,
                Color(0xFF14B8A6),
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativeTreeSelectInteractions(
        tag = NativeTreeSelectPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        var values by remember { mutableStateOf<List<Any>>(listOf("desktop")) }
        var status by remember { mutableStateOf(waiting) }
        val options = remember {
            listOf(
                NativeTreeOption(
                    key = "platform",
                    label = "Platform",
                    children = listOf(
                        NativeTreeOption("desktop", "Desktop"),
                        NativeTreeOption("android", "Android"),
                    ),
                ),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeTreeSelect(
                options = options,
                value = null,
                onValueChange = {},
                values = values,
                onValuesChange = { values = it },
                multiple = true,
                clearable = true,
                style = NativeTreeSelectStyle(
                    trigger = NativeTreeSelectPartStyle { r3PendingModifier(it.expanded) },
                    tag = NativeTreeSelectPartStyle { r3PendingModifier(it.selected) },
                    menu = NativeTreeSelectPartStyle { r3PanelModifier(it.expanded) },
                ),
                interactions = NativeTreeSelectInteractions(
                    tag = NativeTreeSelectPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "tag=${scope.nodeKey}, values=$values" })
                    },
                    tree = NativeInteractions(onContextClick = { status = "tree: context" }),
                ),
            )
            R3CustomizationStatus(status)
        }
    }
}

@Composable
internal fun mentionCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r3CustomizationCard(
        componentKey = "mention",
        title = "Mention 个性化",
        description = "option 使用 value，状态包含 pending 与 activePrefix，输入和菜单独立登记。",
        code = """
NativeMention(
    value = value,
    controlled = true,
    onUpdateValue = { value = it },
    options = options,
    style = NativeMentionStyle(
        option = NativeMentionPartStyle { state ->
            Modifier.background(
                if (state.pending) Color(0x1714B8A6) else Color.Transparent,
                RoundedCornerShape(4.dp),
            )
        },
    ),
    interactions = NativeMentionInteractions(
        option = NativeMentionPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf("@") }
        var status by remember { mutableStateOf(waiting) }
        val options = remember {
            listOf(
                NativeMentionOption("alice", "Alice"),
                NativeMentionOption("bob", "Bob"),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeMention(
                value = value,
                controlled = true,
                onUpdateValue = { value = it },
                options = options,
                placeholder = locale.demoMessage("demo.customization.r3.inputPlaceholder", fallback = "输入内容"),
                style = NativeMentionStyle(
                    input = NativeMentionPartStyle { r3PendingModifier(it.focused) },
                    menu = NativeMentionPartStyle { r3PanelModifier(it.expanded) },
                    option = NativeMentionPartStyle { r3PendingModifier(it.pending) },
                ),
                interactions = NativeMentionInteractions(
                    option = NativeMentionPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "option=${scope.nodeKey}, prefix=${value.take(1)}" })
                    },
                ),
            )
            R3CustomizationStatus(status)
        }
    }
}

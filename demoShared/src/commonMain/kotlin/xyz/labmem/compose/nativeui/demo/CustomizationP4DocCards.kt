package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.*

@Composable
internal fun checkboxCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val palette = NativeThemeDefaults.palette
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.checkbox.card.title", fallback = "Checkbox 个性化"),
        description = locale.demoMessage(
            "demo.customization.checkbox.card.description",
            fallback = "覆盖 root/box/mark/label，包含 checked、indeterminate 与焦点状态。",
        ),
        code = { checkboxCustomizationCode() },
    ) {
        var checked by remember { mutableStateOf(true) }
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.checkbox.tokens.title", fallback = "局部 Checkbox token"),
                description = locale.demoMessage(
                    "demo.customization.checkbox.tokens.description",
                    fallback = "只覆盖当前 Provider 子树的选中框、边框与焦点环。",
                ),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                checkbox = { tokens ->
                                    tokens.copy(
                                        boxChecked = tokens.boxChecked.copy(
                                            rest = Color(0xFF0F766E),
                                            hover = Color(0xFF0D9488),
                                            pressed = Color(0xFF115E59),
                                        ),
                                        borderChecked = tokens.borderChecked.copy(
                                            rest = Color(0xFF0F766E),
                                            hover = Color(0xFF0D9488),
                                            pressed = Color(0xFF115E59),
                                        ),
                                        focusRing = Color(0x5514B8A6),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeCheckbox(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        label = locale.demoMessage("demo.customization.checkbox.labels.brand", fallback = "品牌复选框"),
                    )
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.checkbox.style.title", fallback = "box / mark / label 状态样式"),
                description = locale.demoMessage(
                    "demo.customization.checkbox.style.description",
                    fallback = "样式解析器可以读取 checked、indeterminate、hover、pressed 与 focused。",
                ),
            ) {
                NativeCheckbox(
                    checked = checked,
                    onCheckedChange = { checked = it },
                    label = locale.demoMessage("demo.customization.checkbox.labels.styled", fallback = "检查状态"),
                    style = NativeCheckboxStyle(
                        root = NativeCheckboxPartStyle { state ->
                            Modifier
                                .background(
                                    if (state.hovered) Color(0x1414B8A6) else Color.Transparent,
                                    RoundedCornerShape(6.dp),
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        },
                        box = NativeCheckboxPartStyle { state ->
                            Modifier.border(
                                if (state.focused) 2.dp else 1.dp,
                                if (state.checked || state.indeterminate) Color(0xFF0F766E) else Color(0xFF64748B),
                                RoundedCornerShape(4.dp),
                            )
                        },
                        mark = NativeCheckboxPartStyle { state ->
                            Modifier.padding(if (state.pressed) 1.dp else 0.dp)
                        },
                        label = NativeCheckboxPartStyle { state ->
                            Modifier.background(
                                if (state.selected) Color(0x1614B8A6) else Color.Transparent,
                                RoundedCornerShape(4.dp),
                            )
                        },
                    ),
                )
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.checkbox.interactions.title", fallback = "label / root 事件"),
                description = locale.demoMessage(
                    "demo.customization.checkbox.interactions.description",
                    fallback = "切换先完成，再派发命中 part；label consume 后不再传播到 root。",
                ),
            ) {
                NativeCheckbox(
                    checked = checked,
                    onCheckedChange = { checked = it },
                    label = locale.demoMessage("demo.customization.checkbox.labels.interactive", fallback = "点击 / 右键 / 长按"),
                    interactions = NativeCheckboxInteractions(
                        root = NativeInteractions(
                            onClick = { status = "root: checked=$checked" },
                            onContextClick = {
                                status = locale.demoMessage("demo.customization.checkbox.events.context", fallback = "Checkbox 右键")
                                it.consume()
                            },
                            onLongPress = {
                                status = locale.demoMessage("demo.customization.checkbox.events.long", fallback = "Checkbox 长按")
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        label = NativeInteractions(
                            onClick = {
                                status = "label: checked=$checked"
                                it.consume()
                            },
                        ),
                    ),
                )
                CustomizationEventText(status)
            }
        }
    }
}

@Composable
internal fun radioCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.radio.card.title", fallback = "Radio 个性化"),
        description = locale.demoMessage(
            "demo.customization.radio.card.description",
            fallback = "覆盖 root/indicator/mark/label，并保持 RadioGroup 的选择与键盘语义。",
        ),
        code = { radioCustomizationCode() },
    ) {
        var value by remember { mutableStateOf<Any>("design") }
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.radio.tokens.title", fallback = "局部 Radio token"),
                description = locale.demoMessage(
                    "demo.customization.radio.tokens.description",
                    fallback = "当前 Provider 内使用独立的选中圆点、边框和焦点颜色。",
                ),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                radio = { tokens ->
                                    tokens.copy(
                                        dotBorderChecked = tokens.dotBorderChecked.copy(
                                            rest = Color(0xFFB45309),
                                            hover = Color(0xFFD97706),
                                            pressed = Color(0xFF92400E),
                                        ),
                                        dotInner = Color(0xFFB45309),
                                        focusRing = Color(0x55F59E0B),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeRadioGroup(value = value, onUpdateValue = { value = it }) {
                        DocDemoRow {
                            NativeRadio(value = "design", label = "Design")
                            NativeRadio(value = "code", label = "Code")
                        }
                    }
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.radio.style.title", fallback = "indicator / mark 状态样式"),
                description = locale.demoMessage(
                    "demo.customization.radio.style.description",
                    fallback = "选中、悬浮、按下和焦点状态分别传入四个公开 part。",
                ),
            ) {
                NativeRadioGroup(value = value, onUpdateValue = { value = it }) {
                    DocDemoRow {
                        listOf("design", "code").forEach { option ->
                            NativeRadio(
                                value = option,
                                label = option.replaceFirstChar { it.uppercase() },
                                style = NativeRadioStyle(
                                    root = NativeRadioPartStyle { state ->
                                        Modifier
                                            .background(
                                                if (state.selected) Color(0x17F59E0B) else Color.Transparent,
                                                RoundedCornerShape(6.dp),
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    },
                                    indicator = NativeRadioPartStyle { state ->
                                        Modifier.border(
                                            if (state.focused) 2.dp else 1.dp,
                                            if (state.checked) Color(0xFFB45309) else Color(0xFF64748B),
                                            RoundedCornerShape(50),
                                        )
                                    },
                                    mark = NativeRadioPartStyle { state ->
                                        Modifier.padding(if (state.pressed) 1.dp else 0.dp)
                                    },
                                ),
                            )
                        }
                    }
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.radio.interactions.title", fallback = "indicator / root 事件"),
                description = locale.demoMessage(
                    "demo.customization.radio.interactions.description",
                    fallback = "选择先写入 RadioGroup，再派发 indicator 与 root；禁用项不会派发操作事件。",
                ),
            ) {
                NativeRadioGroup(value = value, onUpdateValue = { value = it }) {
                    NativeRadio(
                        value = "events",
                        label = locale.demoMessage("demo.customization.radio.labels.interactive", fallback = "选择并观察事件"),
                        interactions = NativeRadioInteractions(
                            root = NativeInteractions(
                                onClick = { status = "root: value=$value" },
                                onLongPress = {
                                    status = locale.demoMessage("demo.customization.radio.events.long", fallback = "Radio 长按")
                                },
                            ),
                            indicator = NativeInteractions(
                                onClick = {
                                    status = "indicator: value=$value"
                                    it.consume()
                                },
                            ),
                        ),
                    )
                }
                CustomizationEventText(status)
            }
        }
    }
}

@Composable
internal fun switchCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.switch.card.title", fallback = "Switch 个性化"),
        description = locale.demoMessage(
            "demo.customization.switch.card.description",
            fallback = "覆盖 root/rail/thumb/icon/checkedContent/uncheckedContent，并明确 loading 禁止操作。",
        ),
        code = { switchCustomizationCode() },
    ) {
        var checked by remember { mutableStateOf(true) }
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.switch.tokens.title", fallback = "局部 Switch token"),
                description = locale.demoMessage(
                    "demo.customization.switch.tokens.description",
                    fallback = "当前 Provider 内替换激活 rail、thumb 与焦点颜色。",
                ),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                switch = { tokens ->
                                    tokens.copy(
                                        railActive = tokens.railActive.copy(
                                            rest = Color(0xFF7C3AED),
                                            hover = Color(0xFF8B5CF6),
                                            pressed = Color(0xFF6D28D9),
                                        ),
                                        railBorderActive = Color(0xFF7C3AED),
                                        focusRing = Color(0x557C3AED),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeSwitch(value = checked, onUpdateValue = { checked = it as Boolean })
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.switch.style.title", fallback = "rail / thumb / content 状态样式"),
                description = locale.demoMessage(
                    "demo.customization.switch.style.description",
                    fallback = "checked、loading、hover、pressed 与 focus 可驱动各个公开 part。",
                ),
            ) {
                DocDemoRow {
                    NativeSwitch(
                        value = checked,
                        onUpdateValue = { checked = it as Boolean },
                        checkedContent = { Text("ON") },
                        uncheckedContent = { Text("OFF") },
                        style = NativeSwitchStyle(
                            root = NativeSwitchPartStyle { state ->
                                Modifier.border(
                                    if (state.focused) 2.dp else 0.dp,
                                    if (state.focused) Color(0xFFF59E0B) else Color.Transparent,
                                    RoundedCornerShape(20.dp),
                                )
                            },
                            rail = NativeSwitchPartStyle { state ->
                                Modifier.background(
                                    if (state.checked) Color(0x197C3AED) else Color.Transparent,
                                    RoundedCornerShape(20.dp),
                                )
                            },
                            thumb = NativeSwitchPartStyle { state ->
                                Modifier.border(
                                    if (state.pressed) 2.dp else 1.dp,
                                    if (state.checked) Color(0xFF7C3AED) else Color(0xFF64748B),
                                    RoundedCornerShape(20.dp),
                                )
                            },
                        ),
                    )
                    NativeSwitch(value = checked, loading = true)
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.switch.interactions.title", fallback = "thumb / root 事件"),
                description = locale.demoMessage(
                    "demo.customization.switch.interactions.description",
                    fallback = "值切换先执行，再派发命中 part；loading 与 disabled 都不派发操作事件。",
                ),
            ) {
                NativeSwitch(
                    value = checked,
                    onUpdateValue = { checked = it as Boolean },
                    interactions = NativeSwitchInteractions(
                        root = NativeInteractions(
                            onClick = { status = "root: checked=$checked" },
                            onContextClick = {
                                status = locale.demoMessage("demo.customization.switch.events.context", fallback = "Switch 右键")
                                it.consume()
                            },
                            onLongPress = {
                                status = locale.demoMessage("demo.customization.switch.events.long", fallback = "Switch 长按")
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        thumb = NativeInteractions(
                            onClick = {
                                status = "thumb: checked=$checked"
                                it.consume()
                            },
                        ),
                    ),
                )
                CustomizationEventText(status)
            }
        }
    }
}

@Composable
internal fun tabsCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    val items = remember { listOf("Overview", "Design", "Code") }
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.tabs.card.title", fallback = "Tabs 个性化"),
        description = locale.demoMessage(
            "demo.customization.tabs.card.description",
            fallback = "覆盖导航 anatomy，并通过 index + label 标识重复 tab、label 与 close。",
        ),
        code = { tabsCustomizationCode() },
    ) {
        var selectedIndex by remember { mutableIntStateOf(0) }
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        var contextAnchor by remember { mutableStateOf<NativeContextMenuAnchor?>(null) }
        var contextTabIndex by remember { mutableIntStateOf(-1) }
        var contextTabLabel by remember { mutableStateOf("") }
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.tabs.tokens.title", fallback = "局部 Tabs token"),
                description = locale.demoMessage(
                    "demo.customization.tabs.tokens.description",
                    fallback = "当前 Provider 内替换 indicator 与 Segment 轨道颜色。",
                ),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                tabs = { tokens ->
                                    tokens.copy(
                                        lineHoverIndicator = Color(0xFF0891B2),
                                        lineSelectedIndicator = Color(0xFF0E7490),
                                        segmentTrackBackground = Color(0x140891B2),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeTabs(
                        items = items,
                        selectedIndex = selectedIndex,
                        onSelectedChange = { selectedIndex = it },
                    )
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.tabs.style.title", fallback = "tab / label / indicator 状态样式"),
                description = locale.demoMessage(
                    "demo.customization.tabs.style.description",
                    fallback = "每个重复部位都可读取 index、label、active、closable、hover、pressed 与 focus。",
                ),
            ) {
                NativeTabs(
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelectedChange = { selectedIndex = it },
                    type = NativeTabsType.Segment,
                    style = NativeTabsStyle(
                        root = NativeTabsPartStyle {
                            Modifier.border(1.dp, Color(0xFF64748B), RoundedCornerShape(6.dp))
                        },
                        tab = NativeTabsPartStyle { state ->
                            Modifier.background(
                                when {
                                    state.active -> Color(0x1F0891B2)
                                    state.hovered -> Color(0x120891B2)
                                    else -> Color.Transparent
                                },
                                RoundedCornerShape(5.dp),
                            )
                        },
                        label = NativeTabsPartStyle { state ->
                            Modifier.padding(horizontal = if (state.pressed) 2.dp else 0.dp)
                        },
                        indicator = NativeTabsPartStyle { state ->
                            Modifier.border(
                                if (state.focused) 2.dp else 1.dp,
                                Color(0xFF0E7490),
                                RoundedCornerShape(5.dp),
                            )
                        },
                    ),
                )
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.tabs.interactions.title", fallback = "tab identity 与 close 事件"),
                description = locale.demoMessage(
                    "demo.customization.tabs.interactions.description",
                    fallback = "选择或关闭先执行；右键或长按可直接用窗口锚点打开对应 tab 的菜单。",
                ),
            ) {
                NativeTabs(
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelectedChange = { selectedIndex = it },
                    type = NativeTabsType.Card,
                    closable = true,
                    onClose = { index -> status = "built-in close: $index" },
                    interactions = NativeTabsInteractions(
                        root = NativeInteractions(
                            onContextClick = {
                                status = locale.demoMessage("demo.customization.tabs.events.context", fallback = "Tabs root 右键")
                                it.consume()
                            },
                            onLongPress = {
                                status = locale.demoMessage("demo.customization.tabs.events.long", fallback = "Tabs root 长按")
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        tab = NativeTabsPartInteractions { scope ->
                            NativeInteractions(
                                onClick = {
                                    status = "tab:${scope.index}/${scope.label} selected=$selectedIndex"
                                    it.consume()
                                },
                                onContextClick = { event ->
                                    event.contextMenuAnchor?.let { anchor ->
                                        contextAnchor = anchor
                                        contextTabIndex = scope.index
                                        contextTabLabel = scope.label.orEmpty()
                                        status = "context:${scope.index}/${scope.label}"
                                    }
                                    event.consume()
                                },
                                onLongPress = { event ->
                                    event.contextMenuAnchor?.let { anchor ->
                                        contextAnchor = anchor
                                        contextTabIndex = scope.index
                                        contextTabLabel = scope.label.orEmpty()
                                        status = "long:${scope.index}/${scope.label}"
                                    }
                                    event.consume()
                                },
                            )
                        },
                        close = NativeTabsPartInteractions { scope ->
                            NativeInteractions(onClick = {
                                status = "close:${scope.index}/${scope.label}"
                                it.consume()
                            })
                        },
                    ),
                )
                NativeContextMenu(
                    show = contextAnchor != null,
                    anchor = contextAnchor,
                    options = listOf(
                        NativeDropdownOption(
                            key = "rename",
                            label = locale.demoMessage("demo.customization.tabs.menu.rename", fallback = "重命名"),
                        ),
                        NativeDropdownOption(
                            key = "close",
                            label = locale.demoMessage("demo.customization.tabs.menu.close", fallback = "关闭"),
                        ),
                    ),
                    onShowChange = { if (!it) contextAnchor = null },
                    onSelect = { key, _ ->
                        status = "$key:$contextTabIndex/$contextTabLabel"
                        contextAnchor = null
                    },
                )
                CustomizationEventText(status)
            }
        }
    }
}

@Composable
private fun CustomizationEventText(status: String) {
    val locale = NativeThemeDefaults.locale
    Text(
        text = "${locale.demoMessage("demo.customization.event.label", fallback = "事件")}: $status",
        color = NativeThemeDefaults.palette.textMuted,
        fontSize = 12.sp,
    )
}

private fun checkboxCustomizationCode(): String = """
NativeCheckbox(
    checked = checked,
    onCheckedChange = { checked = it },
    style = NativeCheckboxStyle(
        box = NativeCheckboxPartStyle { state ->
            Modifier.border(if (state.focused) 2.dp else 1.dp, accent)
        },
    ),
    interactions = NativeCheckboxInteractions(
        label = NativeInteractions(onClick = {
            // The checked value has already been updated.
            println(checked)
            it.consume()
        }),
    ),
)
""".trimIndent()

private fun radioCustomizationCode(): String = """
NativeRadio(
    value = "design",
    label = "Design",
    style = NativeRadioStyle(
        indicator = NativeRadioPartStyle { state ->
            Modifier.border(if (state.checked) 2.dp else 1.dp, accent)
        },
    ),
    interactions = NativeRadioInteractions(
        indicator = NativeInteractions(onClick = { it.consume() }),
    ),
)
""".trimIndent()

private fun switchCustomizationCode(): String = """
NativeSwitch(
    value = checked,
    onUpdateValue = { checked = it as Boolean },
    style = NativeSwitchStyle(
        thumb = NativeSwitchPartStyle { state ->
            Modifier.border(if (state.pressed) 2.dp else 1.dp, accent)
        },
    ),
    interactions = NativeSwitchInteractions(
        thumb = NativeInteractions(onClick = {
            // Loading and disabled switches do not dispatch this callback.
            println(checked)
            it.consume()
        }),
    ),
)
""".trimIndent()

private fun tabsCustomizationCode(): String = """
var contextAnchor by remember { mutableStateOf<NativeContextMenuAnchor?>(null) }
var contextTab by remember { mutableIntStateOf(-1) }

NativeTabs(
    items = items,
    selectedIndex = selectedIndex,
    onSelectedChange = { selectedIndex = it },
    style = NativeTabsStyle(
        tab = NativeTabsPartStyle { state ->
            Modifier.background(if (state.active) selectedColor else Color.Transparent)
        },
    ),
    interactions = NativeTabsInteractions(
        tab = NativeTabsPartInteractions { scope ->
            NativeInteractions(
                onContextClick = { event ->
                    contextAnchor = event.contextMenuAnchor
                    contextTab = scope.index
                    event.consume()
                },
                onLongPress = { event ->
                    contextAnchor = event.contextMenuAnchor
                    contextTab = scope.index
                    event.consume()
                },
            )
        },
    ),
)

NativeContextMenu(
    show = contextAnchor != null,
    anchor = contextAnchor,
    options = tabMenuOptions,
    onShowChange = { if (!it) contextAnchor = null },
    onSelect = { key, _ ->
        handleTabAction(contextTab, key)
        contextAnchor = null
    },
)
""".trimIndent()

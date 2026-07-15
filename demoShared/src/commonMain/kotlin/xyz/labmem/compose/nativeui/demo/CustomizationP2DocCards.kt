package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeFieldSlots
import xyz.labmem.compose.nativeui.theme.*

@Composable
internal fun inputCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val palette = NativeThemeDefaults.palette
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.input.card.title", fallback = "Input 个性化"),
        description = locale.demoMessage(
            "demo.customization.input.card.description",
            fallback = "覆盖 Input token、七个公开 part 与 readonly/loading 交互边界。",
        ),
        code = { inputCustomizationCode() },
    ) {
        var value by remember { mutableStateOf("NativeUI") }
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.input.tokens.title", fallback = "局部 Input token"),
                description = locale.demoMessage(
                    "demo.customization.input.tokens.description",
                    fallback = "当前 Provider 子树使用独立边框、背景与焦点环。",
                ),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                input = { tokens ->
                                    tokens.copy(
                                        border = Color(0xFF0F766E),
                                        borderHover = Color(0xFF14B8A6),
                                        focusRing = Color(0x5514B8A6),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeTextField(
                        value = value,
                        onValueChange = { value = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = locale.demoMessage("demo.customization.input.labels.placeholder", fallback = "输入内容"),
                    )
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.input.style.title", fallback = "七个公开 part 的状态样式"),
                description = locale.demoMessage(
                    "demo.customization.input.style.description",
                    fallback = "root/input/prefix/suffix/clear/passwordToggle/count 分别解析状态。",
                ),
            ) {
                NativeTextField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    clearable = true,
                    showCount = true,
                    maxLength = 24,
                    slots = NativeFieldSlots(
                        prefix = { Text("@", color = palette.primary) },
                        suffix = { Text("v4", color = palette.textMuted, fontSize = 12.sp) },
                    ),
                    style = NativeInputStyle(
                        root = NativePartStyle { state ->
                            Modifier.border(
                                width = if (state.focused) 2.dp else 1.dp,
                                color = if (state.focused) Color(0xFFDB2777) else Color(0xFF64748B),
                                shape = RoundedCornerShape(6.dp),
                            )
                        },
                        input = NativePartStyle { state ->
                            Modifier.background(
                                if (state.readonly) Color(0x1A64748B) else Color.Transparent,
                                RoundedCornerShape(4.dp),
                            )
                        },
                        prefix = NativePartStyle { state -> Modifier.padding(horizontal = if (state.hovered) 6.dp else 2.dp) },
                        suffix = NativePartStyle { Modifier.padding(horizontal = 4.dp) },
                        count = NativePartStyle { Modifier.background(Color(0x140F766E), RoundedCornerShape(4.dp)) },
                    ),
                )
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.input.interactions.title", fallback = "Input part 语义事件"),
                description = locale.demoMessage(
                    "demo.customization.input.interactions.description",
                    fallback = "prefix 双击和 root 次键/长按独立派发；readonly 仍可聚焦与选择。",
                ),
            ) {
                NativeTextField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    loading = true,
                    slots = NativeFieldSlots(prefix = { Text("#") }),
                    interactions = NativeInputInteractions(
                        root = NativeInteractions(
                            onContextClick = {
                                status = locale.demoMessage("demo.customization.input.events.context", fallback = "Input root 右键")
                                it.consume()
                            },
                            onLongPress = {
                                status = locale.demoMessage("demo.customization.input.events.long", fallback = "Input root 长按")
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        prefix = NativeInteractions(
                            onDoubleClick = {
                                status = locale.demoMessage("demo.customization.input.events.prefix", fallback = "prefix 双击")
                                it.consume()
                            },
                        ),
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

@Composable
internal fun selectCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val palette = NativeThemeDefaults.palette
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    val entries = remember {
        listOf<NativeSelectEntry>(
            NativeSelectGroupOption(
                key = "asia",
                label = "Asia",
                children = listOf(
                    NativeSelectOption("Shanghai", "shanghai"),
                    NativeSelectOption("Osaka", "osaka"),
                ),
            ),
        )
    }
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.select.card.title", fallback = "Select 个性化"),
        description = locale.demoMessage(
            "demo.customization.select.card.description",
            fallback = "覆盖 trigger/menu、固定子部位与带 value identity 的 option。",
        ),
        code = { selectCustomizationCode() },
    ) {
        var value by remember { mutableStateOf<String?>("shanghai") }
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.select.tokens.title", fallback = "局部 Select token"),
                description = locale.demoMessage("demo.customization.select.tokens.description", fallback = "只覆盖当前 Select 菜单与选项颜色。"),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                select = { tokens ->
                                    tokens.copy(
                                        optionHover = Color(0x1A0891B2),
                                        optionSelectedText = Color(0xFF0891B2),
                                        groupText = Color(0xFF0E7490),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeSelect(entries, value, { value = it }, modifier = Modifier.fillMaxWidth())
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.select.style.title", fallback = "trigger / menu / option 状态样式"),
                description = locale.demoMessage(
                    "demo.customization.select.style.description",
                    fallback = "selected、pending、expanded 与 keyed option state 可独立绘制。",
                ),
            ) {
                NativeSelect(
                    options = entries,
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    clearable = true,
                    header = { Text("Stable anatomy", fontSize = 12.sp) },
                    action = { Text("trigger -> menu", fontSize = 12.sp) },
                    style = NativeSelectStyle(
                        trigger = NativeSelectPartStyle { state ->
                            Modifier.border(
                                2.dp,
                                if (state.expanded) Color(0xFFE11D48) else Color(0xFF64748B),
                                RoundedCornerShape(6.dp),
                            )
                        },
                        menu = NativeSelectPartStyle { Modifier.background(Color(0x080891B2), RoundedCornerShape(6.dp)) },
                        option = NativeSelectPartStyle { state ->
                            Modifier.background(
                                when {
                                    state.selected -> Color(0x240891B2)
                                    state.pending -> Color(0x14E11D48)
                                    else -> Color.Transparent
                                },
                                RoundedCornerShape(4.dp),
                            )
                        },
                        group = NativeSelectPartStyle { Modifier.padding(start = 6.dp) },
                    ),
                )
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.select.interactions.title", fallback = "keyed option 事件"),
                description = locale.demoMessage(
                    "demo.customization.select.interactions.description",
                    fallback = "option 回调读取稳定 value；内置选择先执行，再传播到 menu。",
                ),
            ) {
                NativeSelect(
                    options = entries,
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    interactions = NativeSelectInteractions(
                        trigger = NativeInteractions(
                            onContextClick = {
                                status = locale.demoMessage("demo.customization.select.events.trigger", fallback = "Select trigger 右键")
                                it.consume()
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        option = NativeSelectPartInteractions { scope ->
                            NativeInteractions(
                                onDoubleClick = {
                                    status = "${locale.demoMessage("demo.customization.select.events.option", fallback = "option 双击")}: ${scope.key}"
                                    it.consume()
                                },
                            )
                        },
                        menu = NativeInteractions(
                            onLongPress = {
                                status = locale.demoMessage("demo.customization.select.events.menuLong", fallback = "Select menu 长按")
                            },
                        ),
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

@Composable
internal fun menuCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val palette = NativeThemeDefaults.palette
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    val options = remember {
        listOf<NativeMenuNode>(
            NativeMenuGroupOption(
                key = "workspace",
                label = "Workspace",
                children = listOf(
                    NativeMenuOption("overview", "Overview", extra = { Text("1") }),
                    NativeMenuOption(
                        "settings",
                        "Settings",
                        children = listOf(NativeMenuOption("profile", "Profile")),
                    ),
                ),
            ),
            NativeMenuDividerOption("divider"),
            NativeMenuOption("help", "Help"),
        )
    }
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.menu.card.title", fallback = "Menu 个性化"),
        description = locale.demoMessage(
            "demo.customization.menu.card.description",
            fallback = "覆盖八个公开 part，并让重复 item 事件携带稳定 key/type/level。",
        ),
        code = { menuCustomizationCode() },
    ) {
        var value by remember { mutableStateOf<Any?>("overview") }
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.menu.tokens.title", fallback = "局部 Menu token"),
                description = locale.demoMessage("demo.customization.menu.tokens.description", fallback = "当前 Provider 子树使用独立 active、hover 与 divider 色。"),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                menu = { tokens ->
                                    tokens.copy(
                                        itemHover = Color(0x140F766E),
                                        itemActive = Color(0x220F766E),
                                        itemTextActive = Color(0xFF0F766E),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeMenu(
                        options = options,
                        value = value,
                        onUpdateValue = { key, _ -> value = key },
                        modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
                    )
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.menu.style.title", fallback = "keyed item / label / group 样式"),
                description = locale.demoMessage(
                    "demo.customization.menu.style.description",
                    fallback = "selected、expanded、childActive 与 level 进入专属 part state。",
                ),
            ) {
                NativeMenu(
                    options = options,
                    value = value,
                    onUpdateValue = { key, _ -> value = key },
                    modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
                    defaultExpandedKeys = listOf("settings"),
                    style = NativeMenuStyle(
                        root = NativeMenuPartStyle { Modifier.border(1.dp, Color(0xFF64748B), RoundedCornerShape(6.dp)) },
                        item = NativeMenuPartStyle { state ->
                            Modifier.background(
                                if (state.selected || state.childActive) Color(0x1AE11D48) else Color.Transparent,
                                RoundedCornerShape(5.dp),
                            )
                        },
                        label = NativeMenuPartStyle { state -> Modifier.padding(start = (state.level * 2).dp) },
                        group = NativeMenuPartStyle { Modifier.background(Color(0x0F0891B2)) },
                        divider = NativeMenuPartStyle { Modifier.padding(horizontal = 8.dp) },
                    ),
                )
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.menu.interactions.title", fallback = "稳定 item identity 事件"),
                description = locale.demoMessage(
                    "demo.customization.menu.interactions.description",
                    fallback = "item/label 回调可读取 nodeKey、nodeType 与 level，consume 只停止传播到 root。",
                ),
            ) {
                NativeMenu(
                    options = options,
                    value = value,
                    onUpdateValue = { key, _ -> value = key },
                    modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
                    interactions = NativeMenuInteractions(
                        root = NativeInteractions(
                            onContextClick = {
                                status = locale.demoMessage("demo.customization.menu.events.root", fallback = "Menu root 右键")
                                it.consume()
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        item = NativeMenuPartInteractions { scope ->
                            NativeInteractions(
                                onContextClick = {
                                    status = "item: ${scope.nodeKey} / ${scope.level}"
                                    it.consume()
                                },
                            )
                        },
                        label = NativeMenuPartInteractions { scope ->
                            NativeInteractions(
                                onDoubleClick = {
                                    status = "label: ${scope.nodeKey}"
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

private fun inputCustomizationCode(): String = """
NativeTextField(
    value = value,
    onValueChange = { value = it },
    style = NativeInputStyle(
        root = NativePartStyle { state -> Modifier.border(if (state.focused) 2.dp else 1.dp, accent) },
        prefix = NativePartStyle { state -> Modifier.padding(horizontal = if (state.hovered) 6.dp else 2.dp) },
    ),
    interactions = NativeInputInteractions(
        prefix = NativeInteractions(onDoubleClick = { it.consume() }),
        root = NativeInteractions(onContextClick = { it.consume() }),
    ),
)
""".trimIndent()

private fun selectCustomizationCode(): String = """
NativeSelect(
    options = options,
    value = value,
    onValueChange = { value = it },
    style = NativeSelectStyle(
        trigger = NativeSelectPartStyle { state -> Modifier.border(if (state.expanded) 2.dp else 1.dp, accent) },
        option = NativeSelectPartStyle { state -> Modifier.background(if (state.selected) selected else Color.Transparent) },
    ),
    interactions = NativeSelectInteractions(
        option = NativeSelectPartInteractions { scope ->
            NativeInteractions(onDoubleClick = { println(scope.key) })
        },
    ),
)
""".trimIndent()

private fun menuCustomizationCode(): String = """
NativeMenu(
    options = options,
    style = NativeMenuStyle(
        item = NativeMenuPartStyle { state -> Modifier.background(if (state.selected) selected else Color.Transparent) },
        label = NativeMenuPartStyle { state -> Modifier.padding(start = (state.level * 2).dp) },
    ),
    interactions = NativeMenuInteractions(
        item = NativeMenuPartInteractions { scope ->
            NativeInteractions(onContextClick = { openMenu(scope.nodeKey) })
        },
    ),
)
""".trimIndent()

package xyz.labmem.nativeui.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeDropdown
import xyz.labmem.nativeui.components.NativeDropdownDividerOption
import xyz.labmem.nativeui.components.NativeDropdownGroupOption
import xyz.labmem.nativeui.components.NativeDropdownNode
import xyz.labmem.nativeui.components.NativeDropdownOption
import xyz.labmem.nativeui.components.NativeDropdownPlacement
import xyz.labmem.nativeui.components.NativeDropdownRenderOption
import xyz.labmem.nativeui.components.NativeDropdownSize
import xyz.labmem.nativeui.components.NativeDropdownTrigger
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.rememberNativeDropdownController
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun DropdownPageAdvanced() {
    val palette = NativeThemeDefaults.palette

    val basicOptions = remember {
        listOf<NativeDropdownNode>(
            NativeDropdownOption(key = "song-1", label = "且听风吟"),
            NativeDropdownOption(key = "song-2", label = "1973 年的弹子球"),
            NativeDropdownOption(key = "song-3", label = "寻羊冒险记"),
        )
    }
    val groupedOptions = remember {
        listOf<NativeDropdownNode>(
            NativeDropdownGroupOption(
                key = "group-east",
                label = "华东",
                children = listOf(
                    NativeDropdownOption("shanghai", "上海"),
                    NativeDropdownOption("hangzhou", "杭州"),
                ),
            ),
            NativeDropdownDividerOption(key = "d-1"),
            NativeDropdownGroupOption(
                key = "group-south",
                label = "华南",
                children = listOf(
                    NativeDropdownOption("shenzhen", "深圳"),
                    NativeDropdownOption("guangzhou", "广州"),
                ),
            ),
        )
    }
    val cascadeOptions = remember {
        listOf<NativeDropdownNode>(
            NativeDropdownOption(
                key = "book",
                label = "图书",
                children = listOf(
                    NativeDropdownOption(key = "book-fiction", label = "小说"),
                    NativeDropdownOption(key = "book-history", label = "历史"),
                    NativeDropdownOption(
                        key = "book-tech",
                        label = "技术",
                        children = listOf(
                            NativeDropdownOption("tech-android", "Android"),
                            NativeDropdownOption("tech-web", "Web"),
                            NativeDropdownOption("tech-ai", "AI"),
                        ),
                    ),
                ),
            ),
            NativeDropdownOption(
                key = "music",
                label = "音乐",
                children = listOf(
                    NativeDropdownOption("music-pop", "流行"),
                    NativeDropdownOption("music-jazz", "爵士"),
                ),
            ),
        )
    }

    var selectedLabel by remember { mutableStateOf("未选择") }
    var triggerType by remember { mutableStateOf(NativeDropdownTrigger.Hover) }
    var placement by remember { mutableStateOf(NativeDropdownPlacement.BottomStart) }
    var dropdownSize by remember { mutableStateOf(NativeDropdownSize.Medium) }
    var controlledShow by remember { mutableStateOf(false) }
    var showHiddenOption by remember { mutableStateOf(true) }
    var customOffset by remember { mutableStateOf(0.dp) }
    val controller = rememberNativeDropdownController()

    val showOptions = remember(showHiddenOption) {
        listOf<NativeDropdownNode>(
            NativeDropdownOption("opt-a", "可见项 A"),
            NativeDropdownOption("opt-b", "可见项 B", show = showHiddenOption),
            NativeDropdownOption("opt-c", "可见项 C"),
        )
    }

    DocPageHeader(
        title = "下拉菜单 Dropdown",
        subtitle = "下拉菜单用于承载轻量操作与层级菜单，支持 hover/click/manual、级联、位置、尺寸、插槽渲染。",
    )

    DocIntroSection(
        summary = "本页按 Naive UI Dropdown 官方能力组织示例，并在桌面端补充受控与偏移控制。",
        notes = listOf(
            "核心能力：trigger、placement、size、cascade、group/divider、renderLabel/renderIcon/renderOption。",
            "支持 show/onShowChange 受控显隐与 controller 手动 open/close/toggle。",
            "支持 show 指令，按数据项动态显示/隐藏菜单节点。",
        ),
    )

    NativeSection(title = "组件示例（官方对齐）", subtitle = "每个卡片可切换当前实现代码") {
        DocCardColumn(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "默认 hover 触发，点击菜单项关闭。",
                    code = { """
                        NativeDropdown(
                            options = basicOptions,
                            onSelect = { _, option -> selectedLabel = option.label }
                        ) {
                            NativeButton(text = "悬浮查看菜单")
                        }
                    """.trimIndent() },
                ) {
                    NativeDropdown(
                        options = basicOptions,
                        onSelect = { _, option -> selectedLabel = option.label },
                    ) {
                        NativeButton(text = "悬浮查看菜单", onClick = {})
                    }
                    Text("当前选择：$selectedLabel", color = palette.textMuted, fontSize = 12.sp)
                },
                DocDemoCardSpec(
                    title = "触发方式",
                    description = "支持 Hover / Click / Manual。",
                    code = { """
                        NativeDropdown(
                            options = basicOptions,
                            trigger = NativeDropdownTrigger.Click,
                            controller = controller,
                            onSelect = { _, option -> selectedLabel = option.label },
                        ) {
                            NativeButton(text = "当前触发：Click", onClick = {})
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "Hover",
                            level = if (triggerType == NativeDropdownTrigger.Hover) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { triggerType = NativeDropdownTrigger.Hover },
                        )
                        NativeButton(
                            text = "Click",
                            level = if (triggerType == NativeDropdownTrigger.Click) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { triggerType = NativeDropdownTrigger.Click },
                        )
                        NativeButton(
                            text = "Manual",
                            level = if (triggerType == NativeDropdownTrigger.Manual) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                            onClick = { triggerType = NativeDropdownTrigger.Manual },
                        )
                    }
                    DocDemoRow {
                        NativeButton(text = "Open", level = NativeButtonLevel.Secondary) { controller.open() }
                        NativeButton(text = "Close", level = NativeButtonLevel.Secondary) { controller.close() }
                        NativeButton(text = "Toggle", level = NativeButtonLevel.Secondary) { controller.toggle() }
                    }
                    NativeDropdown(
                        options = basicOptions,
                        trigger = triggerType,
                        controller = controller,
                        onSelect = { _, option -> selectedLabel = option.label },
                    ) {
                        NativeButton(
                            text = "当前触发：${triggerType.name}",
                            onClick = {
                                if (triggerType == NativeDropdownTrigger.Manual) {
                                    controller.toggle()
                                }
                            },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "位置与偏移",
                    description = "placement + xOffset/yOffset。",
                    code = { """
                        // 调整弹层位置与偏移量。
                        var placement by remember { mutableStateOf(NativeDropdownPlacement.TopStart) }
                        var customOffset by remember { mutableStateOf(8.dp) }
                        NativeDropdown(
                            options = basicOptions,
                            placement = placement,
                            xOffset = customOffset,
                            yOffset = customOffset / 2,
                        ) {
                            NativeButton(text = "位置 ${'$'}{placement.name}", onClick = {})
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = "上方", level = NativeButtonLevel.Secondary) {
                            placement = NativeDropdownPlacement.TopStart
                        }
                        NativeButton(text = "右侧", level = NativeButtonLevel.Secondary) {
                            placement = NativeDropdownPlacement.RightStart
                        }
                        NativeButton(text = "下方", level = NativeButtonLevel.Secondary) {
                            placement = NativeDropdownPlacement.BottomStart
                        }
                        NativeButton(text = "左侧", level = NativeButtonLevel.Secondary) {
                            placement = NativeDropdownPlacement.LeftStart
                        }
                    }
                    DocDemoRow {
                        NativeButton(text = "偏移 +4", level = NativeButtonLevel.Secondary) { customOffset += 4.dp }
                        NativeButton(text = "偏移 -4", level = NativeButtonLevel.Secondary) { customOffset -= 4.dp }
                    }
                    NativeDropdown(
                        options = basicOptions,
                        placement = placement,
                        xOffset = customOffset,
                        yOffset = customOffset / 2,
                        onSelect = { _, option -> selectedLabel = option.label },
                    ) {
                        NativeButton(text = "位置：${placement.name}", onClick = {})
                    }
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "Small / Medium / Large / Huge。",
                    code = { """
                        // 通过 size 切换菜单与触发器尺寸。
                        NativeDropdown(
                            options = basicOptions,
                            size = NativeDropdownSize.Large,
                        ) {
                            NativeButton(text = "Large", onClick = {})
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = "S", level = NativeButtonLevel.Secondary) { dropdownSize = NativeDropdownSize.Small }
                        NativeButton(text = "M", level = NativeButtonLevel.Secondary) { dropdownSize = NativeDropdownSize.Medium }
                        NativeButton(text = "L", level = NativeButtonLevel.Secondary) { dropdownSize = NativeDropdownSize.Large }
                        NativeButton(text = "H", level = NativeButtonLevel.Secondary) { dropdownSize = NativeDropdownSize.Huge }
                    }
                    NativeDropdown(
                        options = basicOptions,
                        size = dropdownSize,
                        onSelect = { _, option -> selectedLabel = option.label },
                    ) {
                        NativeButton(text = "尺寸：${dropdownSize.name}", onClick = {})
                    }
                },
                DocDemoCardSpec(
                    title = "级联菜单",
                    description = "多层 children 级联展开。",
                    code = { """
                        NativeDropdown(
                            options = cascadeOptions,
                            onSelect = { _, option -> selectedLabel = option.label },
                        ) {
                            NativeButton(text = "悬浮打开级联菜单", onClick = {})
                        }
                    """.trimIndent() },
                ) {
                    NativeDropdown(
                        options = cascadeOptions,
                        onSelect = { _, option -> selectedLabel = option.label },
                    ) {
                        NativeButton(text = "悬浮打开级联菜单", onClick = {})
                    }
                },
                DocDemoCardSpec(
                    title = "分组 / 分割线 / 自定义节点",
                    description = "group、divider 与 render 节点。",
                    code = { """
                        val options = listOf(
                            NativeDropdownGroupOption(key = "book-group", label = "书籍", children = groupedOptions),
                            NativeDropdownDividerOption(key = "divider-1"),
                            NativeDropdownRenderOption(key = "render-footer") {
                                Text("更多配置…")
                            },
                        )
                    """.trimIndent() },
                ) {
                    val mixedOptions = remember(groupedOptions) {
                        groupedOptions + NativeDropdownRenderOption(
                            key = "render-footer",
                            render = {
                                Text(
                                    text = "更多配置…",
                                    color = palette.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            },
                        )
                    }
                    NativeDropdown(
                        options = mixedOptions,
                        onSelect = { _, option -> selectedLabel = option.label },
                    ) {
                        NativeButton(text = "查看分组菜单", onClick = {})
                    }
                },
                DocDemoCardSpec(
                    title = "箭头与反白",
                    description = "arrow + inverted 视觉。",
                    code = { """
                        // 同时开启箭头与反色风格。
                        NativeDropdown(
                            options = basicOptions,
                            arrow = true,
                            inverted = true,
                        ) {
                            NativeButton(text = "查看反色菜单", onClick = {})
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeDropdown(
                            options = basicOptions,
                            arrow = true,
                            onSelect = { _, option -> selectedLabel = option.label },
                        ) {
                            NativeButton(text = "浅色箭头", onClick = {})
                        }
                        NativeDropdown(
                            options = basicOptions,
                            arrow = true,
                            inverted = true,
                            onSelect = { _, option -> selectedLabel = option.label },
                        ) {
                            NativeButton(text = "反白箭头", onClick = {})
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "渲染插槽",
                    description = "renderIcon / renderLabel / renderOption。",
                    code = { """
                        NativeDropdown(
                            options = basicOptions,
                            renderIcon = { _ -> DropdownTagGlyph(color = palette.primary) },
                            renderLabel = { option -> Text(option.label, fontWeight = FontWeight.Medium) },
                            renderOption = { scope ->
                                Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(scope.option.label)
                                    Text("Enter", fontSize = 11.sp)
                                }
                            },
                        ) {
                            NativeButton(text = "查看自定义渲染", onClick = {})
                        }
                    """.trimIndent() },
                ) {
                    NativeDropdown(
                        options = basicOptions,
                        renderIcon = { _ -> DropdownTagGlyph(color = palette.primary) },
                        renderLabel = { option ->
                            Text(option.label, color = palette.text, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                        },
                        renderOption = { scope ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(scope.option.label, color = palette.text)
                                Text("Enter", color = palette.textMuted, fontSize = 11.sp)
                            }
                        },
                        onSelect = { _, option -> selectedLabel = option.label },
                    ) {
                        NativeButton(text = "查看自定义渲染", onClick = {})
                    }
                },
                DocDemoCardSpec(
                    title = "显隐控制与 show 指令",
                    description = "show/onShowChange 受控 + 节点 show。",
                    code = { """
                        NativeDropdown(
                            options = showOptions,
                            show = controlledShow,
                            onShowChange = { controlledShow = it },
                            onSelect = { _, option -> selectedLabel = option.label },
                        ) {
                            NativeButton(text = "受控显隐菜单", onClick = {})
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = if (controlledShow) "收起" else "展开",
                            level = NativeButtonLevel.Secondary,
                        ) { controlledShow = !controlledShow }
                        NativeButton(
                            text = if (showHiddenOption) "隐藏中间项" else "显示中间项",
                            level = NativeButtonLevel.Secondary,
                        ) { showHiddenOption = !showHiddenOption }
                    }
                    NativeDropdown(
                        options = showOptions,
                        trigger = NativeDropdownTrigger.Click,
                        show = controlledShow,
                        onShowChange = { controlledShow = it },
                        onSelect = { _, option -> selectedLabel = option.label },
                    ) {
                        NativeButton(text = "受控显隐菜单", onClick = {})
                    }
                },
            ) },
        )
    }

    NativeSection(title = "Compose 拓展", subtitle = "在官方能力之上的桌面增强") {
        DocCardColumn(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "菜单宽度与滚动",
                    description = "menuWidth + maxHeight 可用于长列表场景。",
                    code = { """
                        NativeDropdown(
                            options = manyOptions,
                            menuWidth = 260.dp,
                            maxHeight = 220.dp,
                            onSelect = { _, option -> selectedLabel = option.label },
                        ) {
                            NativeButton(text = "查看长列表菜单", onClick = {})
                        }
                    """.trimIndent() },
                ) {
                    val longOptions = remember {
                        (1..24).map { index ->
                            NativeDropdownOption(
                                key = "item-$index",
                                label = "长列表选项 $index",
                            ) as NativeDropdownNode
                        }
                    }
                    NativeDropdown(
                        options = longOptions,
                        menuWidth = 260.dp,
                        maxHeight = 220.dp,
                        onSelect = { _, option -> selectedLabel = option.label },
                    ) {
                        NativeButton(text = "长列表菜单", onClick = {})
                    }
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeDropdown API（官方对齐）",
        rows = listOf(
            DocApiRow("options", "List<NativeDropdownNode>", "-", "菜单节点（Option / Group / Divider / Render）"),
            DocApiRow("trigger", "NativeDropdownTrigger", "Hover", "触发方式（Hover / Click / Manual）"),
            DocApiRow("placement", "NativeDropdownPlacement", "BottomStart", "弹层位置"),
            DocApiRow("size", "NativeDropdownSize", "Medium", "菜单尺寸"),
            DocApiRow("show / onShowChange", "Boolean? / ((Boolean) -> Unit)?", "null / null", "受控显隐"),
            DocApiRow("disabled", "Boolean", "false", "禁用触发"),
            DocApiRow("inverted", "Boolean", "false", "反白样式"),
            DocApiRow("arrow", "Boolean", "false", "显示箭头"),
            DocApiRow("animated", "Boolean", "true", "面板显隐动画"),
            DocApiRow("keyboard", "Boolean", "true", "是否可通过键盘关闭"),
            DocApiRow("xOffset / yOffset", "Dp / Dp", "0.dp / 0.dp", "弹层偏移"),
            DocApiRow("menuWidth", "Dp?", "null", "菜单固定宽度"),
            DocApiRow("maxHeight", "Dp", "320.dp", "菜单最大高度"),
            DocApiRow("renderIcon", "@Composable (NativeDropdownOption) -> Unit", "null", "图标渲染"),
            DocApiRow("renderLabel", "@Composable (NativeDropdownOption) -> Unit", "null", "标签渲染"),
            DocApiRow("renderOption", "@Composable (NativeDropdownRenderScope) -> Unit", "null", "整行渲染"),
            DocApiRow("controller", "NativeDropdownController?", "null", "实例控制器"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onSelect", "((Any, NativeDropdownOption) -> Unit)?", "null", "点击选项回调"),
            DocApiRow("onClickOutside", "(() -> Unit)?", "null", "点击外部回调"),
            DocApiRow("onShowChange", "((Boolean) -> Unit)?", "null", "显隐变化回调"),
        ),
    )

    DocApiSection(
        title = "Node 类型与 Controller",
        rows = listOf(
            DocApiRow("NativeDropdownOption", "key / label / disabled / icon / show / children", "-", "普通菜单项"),
            DocApiRow("NativeDropdownGroupOption", "key / label / icon / show / children", "-", "分组节点"),
            DocApiRow("NativeDropdownDividerOption", "key / show", "-", "分割线节点"),
            DocApiRow("NativeDropdownRenderOption", "key / show / render", "-", "自定义渲染节点"),
            DocApiRow("NativeDropdownController.open()", "() -> Unit", "-", "打开菜单"),
            DocApiRow("NativeDropdownController.close()", "() -> Unit", "-", "关闭菜单"),
            DocApiRow("NativeDropdownController.toggle()", "() -> Unit", "-", "切换菜单"),
        ),
    )

    DocSummarySection(
        summary = "Dropdown 组件已按 Naive UI 官方核心能力完成，并补齐桌面端常用可控能力。",
        highlights = listOf(
            "官方能力：触发方式、位置、尺寸、级联、分组、分割线、显示控制、渲染插槽。",
            "节点体系统一：Option / Group / Divider / Render，支持多层 children。",
            "桌面增强：controller、偏移控制、固定宽高与长列表滚动。",
        ),
    )
}

@Composable
private fun DropdownTagGlyph(color: Color) {
    Box(
        modifier = Modifier
            .size(14.dp)
            .background(color.copy(alpha = 0.16f), RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(8.dp)) {
            drawCircle(color = color, radius = size.minDimension / 2f)
        }
    }
}

package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.*

private fun floatButtonDemoTitleKey(id: String): String = "demo.floatButton.demos.$id.title"

private fun floatButtonDemoDescriptionKey(id: String): String = "demo.floatButton.demos.$id.description"

private fun floatButtonApiSectionKey(id: String): String = "demo.floatButton.apiSections.$id"

@Composable
private fun floatButtonMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.floatButton.$key", fallback = fallback)
}

private fun floatButtonApiRow(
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
    descriptionKey = "demo.floatButton.api.$section.$key",
)

@Composable
fun FloatButtonPageAdvanced() {
    DocPageHeader(
        title = "浮动按钮 Float Button",
        subtitle = "跟 Back Top 很像，多一份颜值，多一份互动。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                floatButtonCard("basic", "基础用法", "", floatButtonBasicCode()) { FloatButtonBasicDemo() },
                floatButtonCard("badge", "徽章", "带有徽章数的悬浮按钮。", floatButtonBadgeCode()) { FloatButtonBadgeDemo() },
                floatButtonCard("tooltip", "气泡提示", "", floatButtonTooltipCode()) { FloatButtonTooltipDemo() },
                floatButtonCard("custom", "描述", "在 NativeFloatButton 上展示描述信息。", floatButtonCustomCode()) { FloatButtonCustomDemo() },
                floatButtonCard("group", "浮动按钮组", "可以任意组合元素，实现更多的功能。", floatButtonGroupCode()) { FloatButtonGroupDemo() },
                floatButtonCard("menu", "菜单显示", "设定 menuTrigger 后，更多的 NativeFloatButton 可被折叠于一个 NativeFloatButton 中。", floatButtonMenuCode()) { FloatButtonMenuDemo() },
                floatButtonCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.floatButton 覆盖颜色、圆角、阴影和菜单间距。", floatButtonThemeCode()) { FloatButtonThemeDemo() },
            )
        }
    }

    DocApiSection(
        title = "NativeFloatButton Props",
        titleKey = floatButtonApiSectionKey("props"),
        rows = listOf(
            floatButtonApiRow("props", "width", "width", "Dp", "40.dp", "按钮宽度。"),
            floatButtonApiRow("props", "height", "height", "Dp", "40.dp", "按钮最小高度；宽高相等时为正方形按钮。"),
            floatButtonApiRow("props", "left", "left", "Dp?", "null", "在有界父容器中的左侧偏移。"),
            floatButtonApiRow("props", "right", "right", "Dp?", "null", "在有界父容器中的右侧偏移。"),
            floatButtonApiRow("props", "top", "top", "Dp?", "null", "在有界父容器中的顶部偏移。"),
            floatButtonApiRow("props", "bottom", "bottom", "Dp?", "null", "在有界父容器中的底部偏移；Naive 文档写 40，但源码默认未设置。"),
            floatButtonApiRow("props", "shape", "shape", "NativeFloatButtonShape", "Circle", "按钮形状：Circle / Square。"),
            floatButtonApiRow("props", "position", "position", "NativeFloatButtonPosition", "Fixed", "定位心智：Relative 按自然位置，Absolute / Fixed 在当前有界父容器中按偏移放置。"),
            floatButtonApiRow("props", "type", "type", "NativeFloatButtonType", "Default", "按钮类型：Default / Primary。"),
            floatButtonApiRow("props", "menuTrigger", "menuTrigger", "NativeFloatButtonMenuTrigger?", "null", "菜单触发方式：Hover / Click。"),
            floatButtonApiRow("props", "showMenu", "showMenu", "Boolean?", "null", "受控菜单显示状态；为空时使用内部状态。"),
            floatButtonApiRow("props", "onUpdateShowMenu", "onUpdateShowMenu", "((Boolean) -> Unit)?", "null", "菜单打开或关闭时触发。"),
            floatButtonApiRow("props", "onClick", "onClick", "(() -> Unit)?", "null", "按钮点击回调。"),
            floatButtonApiRow("props", "description", "description", "String?", "null", "按钮中的描述信息；复杂内容使用 descriptionContent。"),
            floatButtonApiRow("props", "descriptionContent", "descriptionContent", "(@Composable () -> Unit)?", "null", "自定义描述 slot；优先级高于 description。"),
            floatButtonApiRow("props", "menu", "menu", "(@Composable ColumnScope.() -> Unit)?", "null", "菜单内容 slot；设置 menuTrigger 后可折叠多个 NativeFloatButton。"),
            floatButtonApiRow("props", "content", "content", "@Composable BoxScope.() -> Unit", "{}", "默认内容 slot，通常放 NativeIcon。"),
            floatButtonApiRow("props", "style", "style", "NativeFloatButtonStyle", "NativeFloatButtonStyle()", "按 root、body、icon、description、close、menu 公开 part 和菜单状态解析局部 Modifier。"),
            floatButtonApiRow("props", "interactions", "interactions", "NativeFloatButtonInteractions", "NativeFloatButtonInteractions()", "为按钮、关闭图标和菜单等公开 part 绑定语义交互；内置点击/菜单切换先执行。"),
            floatButtonApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "NativeFloatButtonGroup Props",
        titleKey = floatButtonApiSectionKey("groupProps"),
        rows = listOf(
            floatButtonApiRow("groupProps", "left", "left", "Dp?", "null", "按钮组在有界父容器中的左侧偏移。"),
            floatButtonApiRow("groupProps", "right", "right", "Dp?", "null", "按钮组在有界父容器中的右侧偏移。"),
            floatButtonApiRow("groupProps", "top", "top", "Dp?", "null", "按钮组在有界父容器中的顶部偏移。"),
            floatButtonApiRow("groupProps", "bottom", "bottom", "Dp?", "null", "按钮组在有界父容器中的底部偏移。"),
            floatButtonApiRow("groupProps", "shape", "shape", "NativeFloatButtonShape", "Circle", "按钮组形状；会注入给内部 NativeFloatButton。"),
            floatButtonApiRow("groupProps", "position", "position", "NativeFloatButtonPosition", "Fixed", "定位心智同 NativeFloatButton。"),
            floatButtonApiRow("groupProps", "content", "content", "@Composable ColumnScope.() -> Unit", "-", "按钮组默认内容 slot；内部通常放多个 NativeFloatButton。"),
            floatButtonApiRow("groupProps", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = floatButtonApiSectionKey("usage"),
        rows = listOf(
            floatButtonApiRow("usage", "content", "content", "@Composable BoxScope.() -> Unit", "{}", "默认内容 slot，通常放 NativeIcon。"),
            floatButtonApiRow("usage", "descriptionContent", "descriptionContent", "@Composable () -> Unit", "null", "自定义描述 slot，对应 Naive 的 description slot。"),
            floatButtonApiRow("usage", "menu", "menu", "@Composable ColumnScope.() -> Unit", "null", "菜单 slot，对应 Naive 的 menu slot；内部通常放多个 NativeFloatButton。"),
            floatButtonApiRow("usage", "tokens", "NativeComponentThemeOverrides.floatButton", "((NativeFloatButtonTokens) -> NativeFloatButtonTokens)?", "null", "可覆盖颜色、字号、圆角、尺寸、菜单间距和阴影近似参数。"),
            floatButtonApiRow("usage", "themeTokens", "NativeFloatButtonTokens", "-", "-", "包含 default/primary 颜色、方形组背景和分隔线、字号、尺寸、菜单间距、阴影强度与颜色。"),
            floatButtonApiRow("usage", "groupHover", "square group hover", "-", "-", "方形按钮组共享背景和静态阴影；组内按钮 hover 只显示 4dp 内缩背景。"),
            floatButtonApiRow("usage", "positionDiff", "fixed / absolute", "-", "-", "Compose Desktop 没有 CSS viewport fixed；Absolute / Fixed 在当前有界父容器内定位。放到应用根部即可获得窗口级固定效果。"),
            floatButtonApiRow("usage", "shadowDiff", "box-shadow", "-", "-", "Naive 使用 CSS box-shadow；Compose 侧用 shadow elevation 与颜色近似。"),
            floatButtonApiRow("usage", "methods", "Methods", "-", "-", "Float Button 没有命令式方法；菜单由 showMenu / onUpdateShowMenu 受控。"),
        ),
    )
}

private fun floatButtonCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = floatButtonDemoTitleKey(id),
    descriptionKey = floatButtonDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun FloatButtonStage(
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 160.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .padding(20.dp),
        content = content,
    )
}

@Composable
private fun FloatButtonIcon(key: String = "ionicons5:CashOutline") {
    NativeIcon(size = 20.dp) {
        DemoXIcon(key, size = 20.dp, tint = LocalContentColor.current)
    }
}

@Composable
private fun FloatButtonBasicDemo() {
    FloatButtonStage(height = 220.dp) {
        NativeFloatButton(right = 0.dp, bottom = 0.dp, shape = NativeFloatButtonShape.Square, position = NativeFloatButtonPosition.Fixed) {
            FloatButtonIcon()
        }
        NativeFloatButton(left = 0.dp, bottom = 0.dp, shape = NativeFloatButtonShape.Square, type = NativeFloatButtonType.Primary, position = NativeFloatButtonPosition.Fixed) {
            FloatButtonIcon()
        }
        NativeFloatButton(right = 0.dp, top = 0.dp, position = NativeFloatButtonPosition.Fixed) {
            FloatButtonIcon()
        }
        NativeFloatButton(left = 0.dp, top = 0.dp, type = NativeFloatButtonType.Primary, position = NativeFloatButtonPosition.Fixed) {
            FloatButtonIcon()
        }
    }
}

@Composable
private fun FloatButtonBadgeDemo() {
    NativeSpace(size = 16.dp) {
        NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
            NativeBadge(value = 9, offset = DpOffset(6.dp, (-8).dp)) {
                FloatButtonIcon("ionicons5:AlarmOutline")
            }
        }
        NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
            NativeBadge(value = 100, max = 99, offset = DpOffset(6.dp, (-8).dp)) {
                FloatButtonIcon("ionicons5:AlarmOutline")
            }
        }
        NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
            NativeBadge(dot = true, offset = DpOffset(4.dp, (-4).dp)) {
                FloatButtonIcon("ionicons5:AlarmOutline")
            }
        }
        NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
            NativeBadge(dot = true, offset = DpOffset(4.dp, (-4).dp)) {
                FloatButtonIcon("ionicons5:AlarmOutline")
            }
        }
        NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
            NativeBadge(value = floatButtonMessage("samples.new", "新"), offset = DpOffset(6.dp, (-6).dp)) {
                FloatButtonIcon("ionicons5:AlarmOutline")
            }
        }
        NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
            NativeBadge(value = 9, offset = DpOffset(6.dp, (-8).dp)) {
                FloatButtonIcon("ionicons5:AlarmOutline")
            }
        }
    }
}

@Composable
private fun FloatButtonTooltipDemo() {
    NativeTooltip(
        tooltip = floatButtonMessage("samples.tooltip", "这个故事还没有完结"),
        trigger = NativeTooltipTrigger.Hover,
        placement = NativeTooltipPlacement.Right,
    ) {
        NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
            FloatButtonIcon()
        }
    }
}

@Composable
private fun FloatButtonCustomDemo() {
    FloatButtonStage(height = 140.dp) {
        NativeFloatButton(shape = NativeFloatButtonShape.Square, position = NativeFloatButtonPosition.Fixed, left = 0.dp, top = 0.dp, description = floatButtonMessage("samples.document", "文档")) {
            FloatButtonIcon("ionicons5:Document")
        }
        NativeFloatButton(shape = NativeFloatButtonShape.Square, position = NativeFloatButtonPosition.Fixed, left = 60.dp, top = 0.dp, description = floatButtonMessage("samples.document", "文档"))
        NativeFloatButton(shape = NativeFloatButtonShape.Square, position = NativeFloatButtonPosition.Fixed, left = 120.dp, top = 0.dp, description = floatButtonMessage("samples.longDocument", "很长很长的文档")) {
            FloatButtonIcon("ionicons5:Document")
        }
    }
}

@Composable
private fun FloatButtonGroupDemo() {
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.Top) {
        NativeFloatButtonGroup(shape = NativeFloatButtonShape.Square, position = NativeFloatButtonPosition.Relative) {
            repeat(4) {
                NativeFloatButton { FloatButtonIcon() }
            }
        }
        NativeFloatButtonGroup(position = NativeFloatButtonPosition.Relative) {
            repeat(4) {
                NativeFloatButton { FloatButtonIcon() }
            }
        }
    }
}

@Composable
private fun FloatButtonMenuDemo() {
    NativeSpace(size = 32.dp) {
        NativeFloatButton(
            position = NativeFloatButtonPosition.Relative,
            type = NativeFloatButtonType.Primary,
            menuTrigger = NativeFloatButtonMenuTrigger.Hover,
            menu = { FloatButtonMenuItems() },
        ) {
            FloatButtonIcon()
        }
        var showMenu by remember { mutableStateOf(false) }
        NativeFloatButton(
            position = NativeFloatButtonPosition.Relative,
            type = NativeFloatButtonType.Primary,
            menuTrigger = NativeFloatButtonMenuTrigger.Click,
            showMenu = showMenu,
            onUpdateShowMenu = { showMenu = it },
            menu = { FloatButtonMenuItems() },
        ) {
            FloatButtonIcon()
        }
    }
}

@Composable
private fun ColumnScope.FloatButtonMenuItems() {
    NativeFloatButton(shape = NativeFloatButtonShape.Square, type = NativeFloatButtonType.Primary, position = NativeFloatButtonPosition.Relative) {
        FloatButtonIcon()
    }
    NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
        FloatButtonIcon()
    }
    NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
        FloatButtonIcon()
    }
}

@Composable
private fun FloatButtonThemeDemo() {
    val ok = floatButtonMessage("samples.ok", "好")
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    floatButton = { tokens ->
                        tokens.copy(
                            colorPrimary = Color(0xFF0F766E),
                            colorPrimaryHover = Color(0xFF14B8A6),
                            colorPrimaryPressed = Color(0xFF0D9488),
                            borderRadiusSquare = 10.dp,
                            menuGap = 12.dp,
                            shadowElevation = 7.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeFloatButtonGroup(shape = NativeFloatButtonShape.Square, position = NativeFloatButtonPosition.Relative) {
            NativeFloatButton(type = NativeFloatButtonType.Primary) { FloatButtonIcon() }
            NativeFloatButton(description = ok) { FloatButtonIcon("ionicons5:CheckmarkCircleOutline") }
            NativeFloatButton { FloatButtonIcon("ionicons5:Document") }
        }
    }
}

private fun floatButtonBasicCode(): String = """
Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
    NativeFloatButton(
        right = 0.dp,
        bottom = 0.dp,
        shape = NativeFloatButtonShape.Square,
    ) {
        NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
    }
    NativeFloatButton(
        left = 0.dp,
        bottom = 0.dp,
        shape = NativeFloatButtonShape.Square,
        type = NativeFloatButtonType.Primary,
    ) {
        NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
    }
    NativeFloatButton(right = 0.dp, top = 0.dp) {
        NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
    }
    NativeFloatButton(left = 0.dp, top = 0.dp, type = NativeFloatButtonType.Primary) {
        NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
    }
}
""".trimIndent()

private fun floatButtonBadgeCode(): String = """
NativeSpace(size = 16.dp) {
    NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
        NativeBadge(value = 9, offset = DpOffset(6.dp, (-8).dp)) {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:AlarmOutline") }
        }
    }
    NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
        NativeBadge(value = 100, max = 99, offset = DpOffset(6.dp, (-8).dp)) {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:AlarmOutline") }
        }
    }
    NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
        NativeBadge(dot = true, offset = DpOffset(4.dp, (-4).dp)) {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:AlarmOutline") }
        }
    }
    NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
        NativeBadge(dot = true, offset = DpOffset(4.dp, (-4).dp)) {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:AlarmOutline") }
        }
    }
    NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
        NativeBadge(value = "新", offset = DpOffset(6.dp, (-6).dp)) {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:AlarmOutline") }
        }
    }
    NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
        NativeBadge(value = 9, offset = DpOffset(6.dp, (-8).dp)) {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:AlarmOutline") }
        }
    }
}
""".trimIndent()

private fun floatButtonTooltipCode(): String = """
NativeTooltip(
    tooltip = "这个故事还没有完结",
    trigger = NativeTooltipTrigger.Hover,
    placement = NativeTooltipPlacement.Right,
) {
    NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
        NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
    }
}
""".trimIndent()

private fun floatButtonCustomCode(): String = """
Box(modifier = Modifier.fillMaxWidth().height(120.dp)) {
    NativeFloatButton(
        position = NativeFloatButtonPosition.Fixed,
        shape = NativeFloatButtonShape.Square,
        left = 0.dp,
        top = 0.dp,
        description = "文档",
    ) {
        NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:Document") }
    }
    NativeFloatButton(
        position = NativeFloatButtonPosition.Fixed,
        shape = NativeFloatButtonShape.Square,
        left = 60.dp,
        top = 0.dp,
        description = "文档",
    )
    NativeFloatButton(
        position = NativeFloatButtonPosition.Fixed,
        shape = NativeFloatButtonShape.Square,
        left = 120.dp,
        top = 0.dp,
        description = "很长很长的文档",
    ) {
        NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:Document") }
    }
}
""".trimIndent()

private fun floatButtonGroupCode(): String = """
Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.Top) {
    NativeFloatButtonGroup(shape = NativeFloatButtonShape.Square, position = NativeFloatButtonPosition.Relative) {
        repeat(4) {
            NativeFloatButton {
                NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
            }
        }
    }
    NativeFloatButtonGroup(position = NativeFloatButtonPosition.Relative) {
        repeat(4) {
            NativeFloatButton {
                NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
            }
        }
    }
}
""".trimIndent()

private fun floatButtonMenuCode(): String = """
var showMenu by remember { mutableStateOf(false) }

NativeFloatButton(
    position = NativeFloatButtonPosition.Relative,
    type = NativeFloatButtonType.Primary,
    menuTrigger = NativeFloatButtonMenuTrigger.Click,
    showMenu = showMenu,
    onUpdateShowMenu = { showMenu = it },
    menu = {
        NativeFloatButton(
            shape = NativeFloatButtonShape.Square,
            type = NativeFloatButtonType.Primary,
            position = NativeFloatButtonPosition.Relative,
        ) {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
        }
        NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
        }
        NativeFloatButton(position = NativeFloatButtonPosition.Relative) {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
        }
    },
) {
    NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
}
""".trimIndent()

private fun floatButtonThemeCode(): String = """
NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                floatButton = { tokens ->
                    tokens.copy(
                        colorPrimary = Color(0xFF0F766E),
                        colorPrimaryHover = Color(0xFF14B8A6),
                        colorPrimaryPressed = Color(0xFF0D9488),
                        borderRadiusSquare = 10.dp,
                        menuGap = 12.dp,
                        shadowElevation = 7.dp,
                    )
                },
            ),
        ),
    ),
) {
    NativeFloatButtonGroup(shape = NativeFloatButtonShape.Square, position = NativeFloatButtonPosition.Relative) {
        NativeFloatButton(type = NativeFloatButtonType.Primary) {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CashOutline") }
        }
        NativeFloatButton(description = "OK") {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:CheckmarkCircleOutline") }
        }
        NativeFloatButton {
            NativeIcon(size = 20.dp) { DemoXIcon("ionicons5:Document") }
        }
    }
}
""".trimIndent()

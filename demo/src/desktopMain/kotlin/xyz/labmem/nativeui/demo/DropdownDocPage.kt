@file:OptIn(ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.demo.generated.resources.Res
import try_compose_desktop.demo.generated.resources.dropdown_render_avatar
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeDropdown
import xyz.labmem.nativeui.components.NativeDropdownDividerOption
import xyz.labmem.nativeui.components.NativeDropdownGroupOption
import xyz.labmem.nativeui.components.NativeDropdownNode
import xyz.labmem.nativeui.components.NativeDropdownNodeProps
import xyz.labmem.nativeui.components.NativeDropdownOption
import xyz.labmem.nativeui.components.NativeDropdownPlacement
import xyz.labmem.nativeui.components.NativeDropdownRenderOption
import xyz.labmem.nativeui.components.NativeDropdownSize
import xyz.labmem.nativeui.components.NativeDropdownTrigger
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeTooltip
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun DropdownPageAdvanced(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val palette = NativeThemeDefaults.palette
    val basicOptions = remember { demoTravelOptions() }
    val iconOptions = remember { demoIconOptions() }
    val cascadeOptions = remember { demoCascadeOptions() }
    val groupOptions = remember { demoGroupOptions() }
    val renderOptions = remember { demoRenderOptions() }
    DocPageHeader(
        title = "下拉菜单 Dropdown",
        subtitle = "当你想触发一些操作的时候。",
    )

    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                dropdownCard("基础用法", "下拉菜单的基础用法。", basicCode()) {
                    NativeDropdown(options = basicOptions, onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) }) { NativeButton(text = demoText("找个地方休息"), onClick = {}) }
                },
                dropdownCard("图标", "", iconCode()) {
                    NativeDropdown(options = iconOptions, onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) }) { NativeButton(text = demoText("用户资料"), onClick = {}) }
                },
                dropdownCard("触发", "下拉菜单不同的触发方式。", triggerCode()) {
                    var manualShow by remember { mutableStateOf(false) }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeDropdown(options = basicOptions, trigger = NativeDropdownTrigger.Hover, onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) }) { NativeButton(text = demoText("悬浮！"), onClick = {}) }
                        NativeDropdown(options = basicOptions, trigger = NativeDropdownTrigger.Click, onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) }) { NativeButton(text = demoText("点击！"), onClick = {}) }
                        NativeDropdown(options = basicOptions, show = manualShow, onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) }) {
                            NativeButton(text = demoText("噢！我要自己手动！"), onClick = { manualShow = !manualShow })
                        }
                    }
                },
                dropdownCard("多级", "下拉菜单可以是多级的。", cascadeCode()) {
                    NativeDropdown(options = cascadeOptions, trigger = NativeDropdownTrigger.Click, placement = NativeDropdownPlacement.BottomStart, onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) }) { NativeButton(text = demoText("人物和食物"), onClick = {}) }
                },
                dropdownCard("显示箭头", "", arrowCode()) {
                    NativeDropdown(options = basicOptions, trigger = NativeDropdownTrigger.Click, arrow = true, onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) }) { NativeButton(text = demoText("找个地方休息"), onClick = {}) }
                },
                dropdownCard("弹出位置", "使用不同的弹出位置。", placementCode()) {
                    NativeDropdown(
                        options = basicOptions,
                        trigger = NativeDropdownTrigger.Hover,
                        placement = NativeDropdownPlacement.BottomStart,
                        onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) },
                    ) { NativeButton(text = demoText("找个地方休息"), onClick = {}) }
                },
                dropdownCard("尺寸", "", sizeCode()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        dropdownSizeDemo("小号", NativeDropdownSize.Small, cascadeOptions, onPushMessage)
                        dropdownSizeDemo("中号", NativeDropdownSize.Medium, cascadeOptions, onPushMessage)
                        dropdownSizeDemo("大号", NativeDropdownSize.Large, cascadeOptions, onPushMessage)
                        dropdownSizeDemo("巨大号", NativeDropdownSize.Huge, cascadeOptions, onPushMessage)
                    }
                },
                dropdownCard("成组", "弄个选项组。", groupCode()) {
                    NativeDropdown(options = groupOptions, trigger = NativeDropdownTrigger.Click, placement = NativeDropdownPlacement.BottomStart, onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) }) { NativeButton(text = demoText("里面有组"), onClick = {}) }
                },
                dropdownCard("批量渲染", "注意：render-label 会对 group 类型的标签生效，可通过节点类型进行设置。", batchRenderCode()) {
                    NativeDropdown(
                        options = groupOptions,
                        trigger = NativeDropdownTrigger.Click,
                        placement = NativeDropdownPlacement.BottomStart,
                        renderIcon = { DemoDropdownIcon("ionicons5:CashOutline", palette.primary) },
                        renderLabel = { node ->
                            when (node) {
                                is NativeDropdownGroupOption -> Text(
                                    node.label,
                                    color = palette.textMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                is NativeDropdownOption -> Text(
                                    node.label,
                                    color = palette.text,
                                    fontWeight = FontWeight.Normal,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                else -> Unit
                            }
                        },
                    ) { NativeButton(text = demoText("我是批量渲染"), onClick = {}) }
                },
                dropdownCard("手动定位", "注意：手动定位时，trigger 必须为 Manual。你需要监听 onShowChange 来更新 show 值，以确保 Esc 键等快捷操作能正常关闭菜单。", manualPositionCode()) {
                    var showDropdown by remember { mutableStateOf(false) }
                    var menuX by remember { mutableIntStateOf(0) }
                    var menuY by remember { mutableIntStateOf(0) }
                    var targetBounds by remember { mutableStateOf(IntRect.Zero) }
                    val scope = rememberCoroutineScope()
                    fun reopenDropdownAt(nextX: Int, nextY: Int) {
                        showDropdown = false
                        scope.launch {
                            withFrameNanos { }
                            showDropdown = true
                            menuX = nextX
                            menuY = nextY
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .background(Color(0x1A18A058), RoundedCornerShape(10.dp))
                            .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                            .onGloballyPositioned { targetBounds = it.boundsInWindow().toIntRect() }
                            .onPointerEvent(androidx.compose.ui.input.pointer.PointerEventType.Press) { event ->
                                if (event.buttons.isSecondaryPressed) {
                                    val position = event.changes.first().position
                                    val nextX = targetBounds.left + position.x.toInt()
                                    val nextY = targetBounds.top + position.y.toInt()
                                    reopenDropdownAt(nextX, nextY)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) { Text(demoText("右击"), color = palette.text) }
                    NativeDropdown(
                        options = cascadeOptions,
                        trigger = NativeDropdownTrigger.Manual,
                        placement = NativeDropdownPlacement.BottomStart,
                        show = showDropdown,
                        x = menuX,
                        y = menuY,
                        onShowChange = { showDropdown = it },
                        onClickOutside = {
                            pushDropdownMessage(onPushMessage, "clickoutside")
                            showDropdown = false
                        },
                        onSelect = { key, _ ->
                            showDropdown = false
                            pushDropdownMessage(onPushMessage, key.toString())
                        },
                    )
                },
                dropdownCard("纯渲染的内容", "你可以单纯的只是想渲染一些内容，和选项数据无关。此时你可以加入 Render 类型的选项。", renderCode()) {
                    NativeDropdown(
                        options = renderOptions,
                        onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) },
                    ) { NativeButton(text = demoText("2021年第36周"), onClick = {}) }
                },
                dropdownCard("自定义选项属性", "爱绑啥绑啥。", optionPropsCode()) {
                    NativeDropdown(
                        options = remember { demoOptionPropsOptions() },
                        trigger = NativeDropdownTrigger.Hover,
                        nodeProps = { option ->
                            if (option.key == "brown's hotel, london") NativeDropdownNodeProps(
                                onClick = { pushDropdownMessage(onPushMessage, "Global nodeProps: ${option.label}") },
                            ) else NativeDropdownNodeProps()
                        },
                        onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) },
                    ) { NativeButton(text = demoText("找个地方休息"), onClick = {}) }
                },
                dropdownCard("为选项增加 Tooltip", "你可以通过 renderOption 为选项增添 Tooltip。", renderOptionCode()) {
                    NativeDropdown(
                        options = basicOptions,
                        renderOption = { scope ->
                            DropdownPreviewTooltip(text = scope.option.key.toString()) { scope.node() }
                        },
                        onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) },
                    ) { NativeButton(text = demoText("找个地方休息"), onClick = {}) }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeDropdown API",
        rows = listOf(
            DocApiRow("modifier", "Modifier", "Modifier", "组件外层修饰符"),
            DocApiRow("options", "List<NativeDropdownNode>", "-", "菜单节点，支持 Option / Group / Divider / Render"),
            DocApiRow("trigger", "NativeDropdownTrigger", "Hover", "触发方式：Hover / Click / Manual"),
            DocApiRow("placement", "NativeDropdownPlacement", "Bottom", "弹出位置"),
            DocApiRow("size", "NativeDropdownSize", "Medium", "菜单尺寸"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用触发器"),
            DocApiRow("inverted", "Boolean?", "null", "显式值优先；null 时读取 Dropdown 全局默认，最终默认 false"),
            DocApiRow("value", "Any?", "null", "当前选中值，用于 active / child-active 样式"),
            DocApiRow("show / onShowChange", "Boolean? / (Boolean) -> Unit", "null", "受控显示状态"),
            DocApiRow("x / y", "Int? / Int?", "null", "manual trigger 下的手动定位坐标"),
            DocApiRow("xOffset / yOffset", "Dp / Dp", "0.dp / 0.dp", "弹层额外偏移"),
            DocApiRow("arrow", "Boolean", "false", "是否显示浮层箭头"),
            DocApiRow("animated", "Boolean", "true", "是否启用展开/收起动画"),
            DocApiRow("keyboard", "Boolean", "true", "是否启用 Esc 等键盘关闭能力"),
            DocApiRow("scrollable", "Boolean", "false", "是否显示滚动菜单"),
            DocApiRow("maxHeight", "Dp", "320.dp", "菜单最大高度"),
            DocApiRow("menuWidth", "Dp?", "null", "直接指定菜单宽度"),
            DocApiRow("minMenuWidth / maxMenuWidth", "Dp? / Dp?", "null", "限制菜单自动宽度范围"),
            DocApiRow("dismissOnClickOutside", "Boolean", "true", "点击外部时是否关闭菜单"),
            DocApiRow("renderIcon", "@Composable (NativeDropdownOption) -> Unit", "null", "批量渲染图标"),
            DocApiRow("renderLabel", "@Composable (NativeDropdownNode) -> Unit", "null", "批量渲染标签，group 也会参与"),
            DocApiRow("renderOption", "@Composable (NativeDropdownRenderScope) -> Unit", "null", "包装默认菜单节点"),
            DocApiRow("nodeProps", "(NativeDropdownOption) -> NativeDropdownNodeProps", "null", "批量处理菜单项事件与 modifier"),
            DocApiRow("menuProps", "(NativeDropdownOption?, List<NativeDropdownNode>) -> NativeDropdownMenuProps", "null", "按层定制菜单宽度、高度与 modifier"),
            DocApiRow("controller", "NativeDropdownController?", "null", "外部控制展开、收起、切换"),
        ),
        eventRows = listOf(
            DocApiRow("onSelect", "(Any, NativeDropdownOption) -> Unit", "null", "选中菜单项时触发"),
            DocApiRow("onClickOutside", "() -> Unit", "null", "点击菜单外部时触发"),
        ),
    )

    DocApiSection(
        title = "NativeDropdownNode API",
        rows = listOf(
            DocApiRow("NativeDropdownOption.key", "Any", "-", "菜单项唯一标识；选中时会作为 onSelect 的 key 返回"),
            DocApiRow("NativeDropdownOption.label", "String", "-", "菜单项显示文本"),
            DocApiRow("NativeDropdownOption.disabled", "Boolean", "false", "是否禁用该菜单项"),
            DocApiRow("NativeDropdownOption.icon", "@Composable (() -> Unit)?", "null", "菜单项图标"),
            DocApiRow("NativeDropdownOption.show", "Boolean", "true", "是否展示该菜单项"),
            DocApiRow("NativeDropdownOption.props", "NativeDropdownNodeProps?", "null", "单个菜单项的 modifier 与鼠标事件"),
            DocApiRow("NativeDropdownOption.children", "List<NativeDropdownNode>", "emptyList()", "子菜单节点"),
            DocApiRow("NativeDropdownGroupOption", "key / label / icon / show / children", "-", "分组选项；children 只接收普通菜单项"),
            DocApiRow("NativeDropdownDividerOption", "key / show", "-", "分割线节点"),
            DocApiRow("NativeDropdownRenderOption", "key / show / render", "-", "纯渲染节点，适合自定义头部或任意内容"),
            DocApiRow("NativeDropdownNodeProps", "modifier / onClick / onPress / onSecondaryClick", "-", "自定义单个菜单项属性和鼠标事件"),
            DocApiRow("NativeDropdownMenuProps", "modifier / width / maxHeight", "-", "自定义当前菜单层的外层属性"),
            DocApiRow("NativeDropdownController", "open / close / toggle", "-", "命令式控制 Dropdown 展开状态"),
        ),
    )
}

@Composable
private fun dropdownSizeDemo(text: String, size: NativeDropdownSize, options: List<NativeDropdownNode>, onPushMessage: ((NativeMessageItem) -> Unit)?) {
    NativeDropdown(options = options, trigger = NativeDropdownTrigger.Click, placement = NativeDropdownPlacement.BottomStart, size = size, onSelect = { key, _ -> pushDropdownMessage(onPushMessage, key.toString()) }) {
        NativeButton(text = text, onClick = {})
    }
}

private fun pushDropdownMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
) {
    onPushMessage?.invoke(NativeMessageItem(0L, content, type = NativeMessageType.Info))
}

private fun dropdownCard(title: String, description: String, code: String, content: @Composable ColumnScope.() -> Unit): DocDemoCardSpec =
    DocDemoCardSpec(title = title, description = description, code = code, content = content)

private fun androidx.compose.ui.geometry.Rect.toIntRect(): IntRect = IntRect(
    left = left.toInt(),
    top = top.toInt(),
    right = right.toInt(),
    bottom = bottom.toInt(),
)

@Composable
private fun DemoDropdownIcon(key: String, color: Color, modifier: Modifier = Modifier) {
    DemoXIcon(key = key, modifier = modifier, size = 16.dp, tint = color)
}
@Composable
private fun DropdownPreviewTooltip(text: String, content: @Composable () -> Unit) {
    NativeTooltip(tooltip = text) {
        content()
    }
}

private fun demoTravelOptions(): List<NativeDropdownNode> = listOf(
    NativeDropdownOption("marina bay sands", demoStaticText("滨海湾金沙，新加坡"), disabled = true),
    NativeDropdownOption("brown's hotel, london", demoStaticText("布朗酒店，伦敦")),
    NativeDropdownOption("atlantis bahamas, nassau", demoStaticText("亚特兰蒂斯巴哈马，拿骚")),
    NativeDropdownOption("the beverly hills hotel, los angeles", demoStaticText("比佛利山庄酒店，洛杉矶")),
)

private fun demoIconOptions(): List<NativeDropdownNode> = listOf(
    NativeDropdownOption("profile", demoStaticText("用户资料"), icon = { DemoDropdownIcon("ionicons5:PersonCircleOutline", Color(0xFF18A058)) }),
    NativeDropdownOption("edit-profile", demoStaticText("编辑用户资料"), icon = { DemoDropdownIcon("ionicons5:Pencil", Color(0xFF2080F0)) }),
    NativeDropdownOption("logout", demoStaticText("退出登录"), icon = { DemoDropdownIcon("ionicons5:LogOutOutline", Color(0xFFD03050)) }),
)

private fun demoCascadeOptions(): List<NativeDropdownNode> = listOf(
    NativeDropdownOption("jay gatsby", demoStaticText("杰·盖茨比")),
    NativeDropdownOption("daisy buchanan", demoStaticText("黛西·布坎南"), icon = { DemoDropdownIcon("ionicons5:CashOutline", Color(0xFF18A058)) }),
    NativeDropdownDividerOption("divider-1"),
    NativeDropdownOption("nick carraway", demoStaticText("尼克·卡拉威")),
    NativeDropdownOption(
        key = "others-1",
        label = demoStaticText("其他"),
        children = listOf(
            NativeDropdownOption("jordan baker", demoStaticText("乔丹·贝克")),
            NativeDropdownOption("tom buchanan", demoStaticText("汤姆·布坎南")),
            NativeDropdownOption(
                key = "others-2",
                label = demoStaticText("其他"),
                disabled = true,
                children = listOf(
                    NativeDropdownOption("chicken", demoStaticText("鸡肉")),
                    NativeDropdownOption("beef", demoStaticText("牛肉")),
                ),
            ),
        ),
    ),
)

private fun demoGroupOptions(): List<NativeDropdownNode> = listOf(
    NativeDropdownGroupOption(
        key = "group-main",
        label = demoStaticText("主角和吃的"),
        children = listOf(
            NativeDropdownOption("jay gatsby", demoStaticText("杰·盖茨比")),
            NativeDropdownOption("daisy buchanan", demoStaticText("黛西·布坎南"), icon = { DemoDropdownIcon("ionicons5:CashOutline", Color(0xFF18A058)) }),
            NativeDropdownOption("nick carraway", demoStaticText("尼克·卡拉威")),
            NativeDropdownOption(
                key = "food",
                label = demoStaticText("吃的"),
                children = listOf(
                    NativeDropdownOption("chicken", demoStaticText("鸡肉")),
                    NativeDropdownOption("beef", demoStaticText("牛肉")),
                ),
            ),
        ),
    ),
    NativeDropdownDividerOption("group-divider"),
    NativeDropdownOption(
        key = "others",
        label = demoStaticText("其他角色"),
        children = listOf(
            NativeDropdownOption("jordan baker", demoStaticText("乔丹·贝克")),
            NativeDropdownOption("tom buchanan", demoStaticText("汤姆·布坎南")),
        ),
    ),
)

private fun demoRenderOptions(): List<NativeDropdownNode> = listOf(
    NativeDropdownRenderOption(
        key = "header",
        render = {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color(0xFFE2D2C4), RoundedCornerShape(999.dp)),
                ) {
                    Image(
                        painter = painterResource(Res.drawable.dropdown_render_avatar),
                        contentDescription = null,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .border(1.dp, Color(0x14000000), RoundedCornerShape(999.dp)),
                    )
                }
                androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(demoText("打工仔"), color = NativeThemeDefaults.palette.text, fontSize = 14.sp)
                    Text(demoText("毫无疑问，你是办公室里最亮的星"), color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
                }
            }
        },
    ),
    NativeDropdownDividerOption("render-divider"),
    NativeDropdownOption("stmt1", demoStaticText("处理群消息 342 条")),
    NativeDropdownOption("stmt2", demoStaticText("被 @ 58 次")),
    NativeDropdownOption("stmt3", demoStaticText("加入群 17 个")),
)

private fun demoOptionPropsOptions(): List<NativeDropdownNode> = listOf(
    NativeDropdownOption("marina bay sands", demoStaticText("滨海湾金沙，新加坡"), props = NativeDropdownNodeProps(onClick = {})),
    NativeDropdownOption(
        key = "brown's hotel, london",
        label = demoStaticText("布朗酒店，伦敦"),
        children = listOf(
            NativeDropdownOption("chicken", demoStaticText("鸡肉"), disabled = true, props = NativeDropdownNodeProps(onClick = {})),
            NativeDropdownOption("beef", demoStaticText("牛肉")),
        ),
    ),
    NativeDropdownOption("atlantis bahamas, nassau", demoStaticText("亚特兰蒂斯巴哈马，拿骚"), props = NativeDropdownNodeProps(onPress = {})),
)

private fun basicCode() = """
    val options = demoTravelOptions()

    NativeDropdown(
        options = options,
        onSelect = { key, option ->
            // key 来自 NativeDropdownOption.key，option 是被选中的菜单项。
            println(key)
        },
    ) {
        NativeButton(
            text = "找个地方休息",
            onClick = {},
        )
    }
""".trimIndent()

private fun iconCode() = """
    val options = demoIconOptions()

    NativeDropdown(
        options = options,
        trigger = NativeDropdownTrigger.Click,
    ) {
        NativeButton(
            text = "用户资料",
            onClick = {},
        )
    }
""".trimIndent()

private fun triggerCode() = """
    val options = demoTravelOptions()
    var manualShow by remember { mutableStateOf(false) }

    NativeDropdown(
        trigger = NativeDropdownTrigger.Hover,
        options = options,
    ) {
        NativeButton(text = "悬浮！", onClick = {})
    }

    NativeDropdown(
        trigger = NativeDropdownTrigger.Click,
        options = options,
    ) {
        NativeButton(text = "点击！", onClick = {})
    }

    NativeDropdown(
        show = manualShow,
        options = options,
    ) {
        NativeButton(
            text = "噢！我要自己手动！",
            onClick = { manualShow = !manualShow },
        )
    }
""".trimIndent()

private fun cascadeCode() = """
    NativeDropdown(
        options = demoCascadeOptions(),
        trigger = NativeDropdownTrigger.Click,
        placement = NativeDropdownPlacement.BottomStart,
    ) {
        NativeButton(
            text = "人物和食物",
            onClick = {},
        )
    }
""".trimIndent()

private fun arrowCode() = """
    NativeDropdown(
        options = demoTravelOptions(),
        trigger = NativeDropdownTrigger.Click,
        arrow = true,
    ) {
        NativeButton(
            text = "找个地方休息",
            onClick = {},
        )
    }
""".trimIndent()

private fun placementCode() = """
    NativeDropdown(
        options = demoTravelOptions(),
        trigger = NativeDropdownTrigger.Hover,
        placement = NativeDropdownPlacement.BottomStart,
    ) {
        NativeButton(
            text = "找个地方休息",
            onClick = {},
        )
    }
""".trimIndent()

private fun sizeCode() = """
    val options = demoTravelOptions()

    NativeDropdown(size = NativeDropdownSize.Small, options = options) {
        NativeButton(text = "小号", onClick = {})
    }
    NativeDropdown(size = NativeDropdownSize.Medium, options = options) {
        NativeButton(text = "中号", onClick = {})
    }
    NativeDropdown(size = NativeDropdownSize.Large, options = options) {
        NativeButton(text = "大号", onClick = {})
    }
    NativeDropdown(size = NativeDropdownSize.Huge, options = options) {
        NativeButton(text = "巨大号", onClick = {})
    }
""".trimIndent()

private fun groupCode() = """
    NativeDropdown(
        options = demoGroupOptions(),
        trigger = NativeDropdownTrigger.Click,
    ) {
        NativeButton(
            text = "里面有组",
            onClick = {},
        )
    }
""".trimIndent()

private fun batchRenderCode() = """
    NativeDropdown(
        options = demoGroupOptions(),
        trigger = NativeDropdownTrigger.Click,
        renderIcon = {
            // 对所有普通 option 批量渲染图标。
            DemoDropdownIcon(
                key = "ionicons5:CashOutline",
                color = Color(0xFF18A058),
            )
        },
        renderLabel = { node ->
            // renderLabel 会作用于 group 和 option。
            when (node) {
                is NativeDropdownGroupOption -> Text(node.label)
                is NativeDropdownOption -> Text(node.label)
                else -> Unit
            }
        },
    ) {
        NativeButton(
            text = "我是批量渲染",
            onClick = {},
        )
    }
""".trimIndent()

private fun manualPositionCode() = """
    var showDropdown by remember { mutableStateOf(false) }
    var x by remember { mutableIntStateOf(0) }
    var y by remember { mutableIntStateOf(0) }

    fun reopenAt(nextX: Int, nextY: Int) {
        // 手动定位时先关闭，再下一帧刷新坐标并重开。
        showDropdown = false
        scope.launch {
            withFrameNanos { }
            showDropdown = true
            x = nextX
            y = nextY
        }
    }

    NativeDropdown(
        trigger = NativeDropdownTrigger.Manual,
        placement = NativeDropdownPlacement.BottomStart,
        show = showDropdown,
        x = x,
        y = y,
        options = demoCascadeOptions(),
        onShowChange = { showDropdown = it },
        onClickOutside = { showDropdown = false },
    )
""".trimIndent()

private fun renderCode() = """
    NativeDropdown(
        options = demoRenderOptions(),
        trigger = NativeDropdownTrigger.Click,
    ) {
        NativeButton(
            text = "2021年第36周",
            onClick = {},
        )
    }
""".trimIndent()

private fun optionPropsCode() = """
    val options = listOf(
        NativeDropdownOption(
            key = "marina bay sands",
            label = "滨海湾金沙，新加坡",
            props = NativeDropdownNodeProps(
                onClick = { println("Good!") },
            ),
        ),
        NativeDropdownOption(
            key = "atlantis bahamas, nassau",
            label = "亚特兰蒂斯巴哈马，拿骚",
            props = NativeDropdownNodeProps(
                onPress = { println("Key down") },
            ),
        ),
    )

    NativeDropdown(
        options = options,
        trigger = NativeDropdownTrigger.Hover,
        nodeProps = { option ->
            // 批量处理菜单项事件；会和单个 option.props 合并。
            NativeDropdownNodeProps(
                onClick = { println(option.label) },
            )
        },
    ) {
        NativeButton(
            text = "找个地方休息",
            onClick = {},
        )
    }
""".trimIndent()

private fun renderOptionCode() = """
    NativeDropdown(
        options = demoTravelOptions(),
        trigger = NativeDropdownTrigger.Hover,
        renderOption = { scope ->
            // 包装默认节点，为每个选项增加 Tooltip。
            DropdownPreviewTooltip(text = scope.option.key.toString()) {
                scope.node()
            }
        },
    ) {
        NativeButton(
            text = "找个地方休息",
            onClick = {},
        )
    }
""".trimIndent()

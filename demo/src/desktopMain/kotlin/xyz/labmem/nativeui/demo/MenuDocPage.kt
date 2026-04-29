package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeLayout
import xyz.labmem.nativeui.components.NativeLayoutContent
import xyz.labmem.nativeui.components.NativeLayoutSider
import xyz.labmem.nativeui.components.NativeLayoutSiderCollapseMode
import xyz.labmem.nativeui.components.NativeLayoutSiderTrigger
import xyz.labmem.nativeui.components.NativeMenu
import xyz.labmem.nativeui.components.NativeMenuDividerOption
import xyz.labmem.nativeui.components.NativeMenuGroupOption
import xyz.labmem.nativeui.components.NativeMenuMode
import xyz.labmem.nativeui.components.NativeMenuNode
import xyz.labmem.nativeui.components.NativeMenuOption
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSelect
import xyz.labmem.nativeui.components.NativeSplit
import xyz.labmem.nativeui.components.NativeSplitValue
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.rememberNativeMenuController
import xyz.labmem.nativeui.theme.NativeConfig
import xyz.labmem.nativeui.theme.NativeConfigProvider
import xyz.labmem.nativeui.theme.NativeLocale
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun MenuPageAdvanced() {
    DocPageHeader(
        title = "菜单 Menu",
        subtitle = "没有吃的。",
    )


    DocSection(title = "组件示例") {
        DocCardColumn(cards = { menuDocCards() })
    }

    DocApiSection(
        title = "Menu Props",
        rows = listOf(
            DocApiRow("options", "List<NativeMenuNode>", "-", "菜单数据源，支持普通项、分组与分割线"),
            DocApiRow("mode", "NativeMenuMode", "Vertical", "菜单布局方向，可选 Vertical / Horizontal"),
            DocApiRow("value", "Any?", "null", "当前选中值，传入后进入受控模式"),
            DocApiRow("defaultValue", "Any?", "null", "非受控模式下的默认选中值"),
            DocApiRow("expandedKeys", "List<Any>?", "null", "当前展开项，传入后进入受控展开模式"),
            DocApiRow("defaultExpandedKeys", "List<Any>", "emptyList()", "默认展开的子菜单 key 列表"),
            DocApiRow("defaultExpandAll", "Boolean", "false", "是否默认展开全部子菜单"),
            DocApiRow("collapsed", "Boolean", "false", "纵向菜单是否处于压缩状态"),
            DocApiRow("collapsedWidth", "Dp", "48.dp", "压缩后的菜单宽度"),
            DocApiRow("iconSize", "Dp", "20.dp", "正常状态图标尺寸"),
            DocApiRow("collapsedIconSize", "Dp", "24.dp", "压缩状态图标尺寸"),
            DocApiRow("accordion", "Boolean", "false", "是否启用手风琴展开模式"),
            DocApiRow("inverted", "Boolean?", "null", "显式值优先；null 时读取 Menu 全局默认，最终默认 false"),
            DocApiRow("responsive", "Boolean", "false", "横向菜单是否在超宽时走响应式处理"),
            DocApiRow("indent", "Dp", "32.dp", "每一级菜单的缩进"),
            DocApiRow("rootIndent", "Dp", "32.dp", "第一层菜单的缩进"),
            DocApiRow("renderLabel", "@Composable (NativeMenuNode) -> Unit", "null", "批量自定义标签渲染"),
            DocApiRow("renderIcon", "@Composable (NativeMenuOption) -> Unit", "null", "批量自定义图标渲染"),
            DocApiRow("renderExtra", "@Composable (NativeMenuOption) -> Unit", "null", "批量自定义额外内容渲染"),
            DocApiRow("expandIcon", "@Composable (NativeMenuOption, Boolean) -> Unit", "null", "批量自定义展开图标"),
            DocApiRow("controller", "NativeMenuController?", "null", "实例控制器，支持 showOption / deriveResponsiveState"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateValue", "((Any, NativeMenuOption) -> Unit)?", "null", "选中项变化回调"),
            DocApiRow("onUpdateExpandedKeys", "((List<Any>) -> Unit)?", "null", "展开项变化回调"),
        ),
    )

    DocApiSection(
        title = "Node 类型与实例方法",
        rows = listOf(
            DocApiRow("NativeMenuOption", "key / label / disabled / icon / extra / show / children", "-", "普通菜单项"),
            DocApiRow("NativeMenuGroupOption", "key / label / icon / show / children", "-", "菜单分组"),
            DocApiRow("NativeMenuDividerOption", "key / show", "-", "菜单分割线"),
            DocApiRow("NativeMenuController.showOption(key)", "(Any?) -> Unit", "-", "展开指定项或当前选中项所在路径"),
            DocApiRow("NativeMenuController.deriveResponsiveState()", "() -> Unit", "-", "重新计算响应式横向菜单状态"),
        ),
    )

}

@Composable
private fun MenuDemoViewport(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val viewportShape = RoundedCornerShape(metrics.radiusLarge)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.cardAlt, viewportShape)
            .border(1.dp, palette.border, viewportShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun MenuSiderScene(
    modifier: Modifier = Modifier,
    height: Dp = 286.dp,
    width: Dp = 240.dp,
    collapsed: Boolean = false,
    collapsedWidth: Dp = 64.dp,
    inverted: Boolean = false,
    contentLabel: String,
    onUpdateCollapsed: ((Boolean) -> Unit)? = null,
    menuContent: @Composable BoxScope.() -> Unit,
) {
    NativeLayout(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        hasSider = true,
        bordered = true,
        rounded = 0.dp,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            NativeLayoutSider(
                width = width,
                collapsed = collapsed,
                collapsedWidth = collapsedWidth,
                collapseMode = NativeLayoutSiderCollapseMode.Width,
                showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                onUpdateCollapsed = onUpdateCollapsed,
                bordered = true,
                inverted = inverted,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    menuContent()
                }
            }
            NativeLayoutContent(
                modifier = Modifier.fillMaxHeight(),
                padded = false,
                embedded = false,
            ) {
                MenuContentPlaceholder(text = contentLabel, inverted = inverted)
            }
        }
    }
}

@Composable
private fun MenuContentPlaceholder(
    text: String,
    inverted: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (inverted) palette.cardAlt else palette.body)
            .padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (inverted) palette.text else palette.textMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun MenuEventText(text: String) {
    val palette = NativeThemeDefaults.palette
    Text(text = text, color = palette.textMuted, fontSize = 12.sp)
}

@Composable
private fun MenuLinkText(text: String) {
    val palette = NativeThemeDefaults.palette
    Text(
        text = text,
        color = palette.primary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        textDecoration = TextDecoration.None,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun MenuExpandGlyph(expanded: Boolean) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .size(18.dp)
            .background(
                color = palette.primary.copy(alpha = if (expanded) 0.18f else 0.1f),
                shape = RoundedCornerShape(6.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (expanded) "收" else "展",
            color = palette.primary,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun MenuIconForKey(key: Any) {
    val iconKey = when (key) {
        "go-back-home" -> "ionicons5:HomeOutline"
        "go-to-work" -> "ionicons5:BriefcaseOutline"
        "fish" -> "ionicons5:FishOutline"
        "bear-paw" -> "ionicons5:PawOutline"
        "both" -> "ionicons5:BagHandleOutline"
        "beverage", "whisky" -> "ionicons5:WineOutline"
        "narrator", "sheep-man", "1" -> "ionicons5:PersonOutline"
        else -> "ionicons5:BookOutline"
    }
    Box(
        modifier = Modifier.size(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        DemoXIcon(
            key = iconKey,
            size = 16.dp,
            tint = LocalContentColor.current,
        )
    }
}

@Composable
private fun MenuExtraTag(text: String) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .background(palette.cardAlt, RoundedCornerShape(6.dp))
            .border(1.dp, palette.border, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = palette.textMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

private fun menuNodeLabel(node: NativeMenuNode): String {
    return when (node) {
        is NativeMenuOption -> node.label
        is NativeMenuGroupOption -> node.label
        is NativeMenuDividerOption -> "divider"
    }
}

@Composable
private fun localizedMenuOptions(options: List<NativeMenuNode>): List<NativeMenuNode> {
    val locale = NativeThemeDefaults.locale
    return remember(options, locale.localeTag) { localizeMenuNodes(options, locale) }
}

private fun localizeMenuNodes(
    options: List<NativeMenuNode>,
    locale: NativeLocale,
): List<NativeMenuNode> {
    return options.map { node ->
        when (node) {
            is NativeMenuOption -> node.copy(
                label = locale.demoText(node.label),
                children = localizeMenuNodes(node.children, locale),
            )

            is NativeMenuGroupOption -> node.copy(
                label = locale.demoText(node.label),
                children = localizeMenuNodes(node.children, locale).filterIsInstance<NativeMenuOption>(),
            )

            else -> node
        }
    }
}

private fun buildNovelMenuOptions(): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "hear-the-wind-sing",
            label = demoStaticText("且听风吟"),
            icon = { MenuIconForKey("hear-the-wind-sing") },
        ),
        NativeMenuOption(
            key = "pinball-1973",
            label = demoStaticText("1973 年的弹珠玩具"),
            icon = { MenuIconForKey("pinball-1973") },
            disabled = true,
            children = listOf(
                NativeMenuOption(key = "rat", label = demoStaticText("鼠")),
            ),
        ),
        NativeMenuOption(
            key = "a-wild-sheep-chase",
            label = demoStaticText("寻羊冒险记"),
            icon = { MenuIconForKey("a-wild-sheep-chase") },
            disabled = true,
        ),
        NativeMenuOption(
            key = "dance-dance-dance",
            label = demoStaticText("舞，舞，舞"),
            icon = { MenuIconForKey("dance-dance-dance") },
            children = listOf(
                NativeMenuGroupOption(
                    key = "people",
                    label = demoStaticText("人物"),
                    children = listOf(
                        NativeMenuOption(
                            key = "narrator",
                            label = demoStaticText("叙事者"),
                            icon = { MenuIconForKey("narrator") },
                        ),
                        NativeMenuOption(
                            key = "sheep-man",
                            label = demoStaticText("羊男"),
                            icon = { MenuIconForKey("sheep-man") },
                        ),
                    ),
                ),
                NativeMenuOption(
                    key = "beverage",
                    label = demoStaticText("饮品"),
                    icon = { MenuIconForKey("beverage") },
                    children = listOf(
                        NativeMenuOption(key = "whisky", label = demoStaticText("威士忌")),
                    ),
                ),
                NativeMenuOption(
                    key = "food",
                    label = demoStaticText("食物"),
                    children = listOf(
                        NativeMenuOption(key = "sandwich", label = demoStaticText("三明治")),
                    ),
                ),
                NativeMenuOption(
                    key = "the-past-increases-the-future-recedes",
                    label = demoStaticText("过去增多，未来减少"),
                ),
            ),
        ),
    )
}

private fun buildSelectMenuOptions(): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "go-back-home",
            label = demoStaticText("回家"),
            icon = { MenuIconForKey("go-back-home") },
        ),
        NativeMenuDividerOption(key = "divider-1"),
    ) + buildNovelMenuOptions()
}

private fun buildLongLabelMenuOptions(): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "1",
            label = demoStaticText("电灯熄灭 物换星移 泥牛入海"),
            icon = { MenuIconForKey("1") },
        ),
        NativeMenuOption(
            key = "2",
            label = demoStaticText("黑暗好像 一颗巨石 按在胸口"),
            icon = { MenuIconForKey("2") },
        ),
    )
}

private fun buildAccordionMenuOptions(): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "fish",
            label = demoStaticText("鱼"),
            icon = { MenuIconForKey("fish") },
            children = listOf(
                NativeMenuOption(
                    key = "braise",
                    label = demoStaticText("红烧"),
                    children = listOf(
                        NativeMenuOption(key = "spicy", label = demoStaticText("加辣")),
                    ),
                ),
                NativeMenuOption(
                    key = "steamed",
                    label = demoStaticText("清蒸"),
                    children = listOf(
                        NativeMenuOption(key = "no-green-onion", label = demoStaticText("不要葱")),
                    ),
                ),
            ),
        ),
        NativeMenuOption(
            key = "bear-paw",
            label = demoStaticText("熊掌"),
            icon = { MenuIconForKey("bear-paw") },
            children = listOf(
                NativeMenuOption(key = "protect-wild-animals", label = demoStaticText("保护野生动物")),
            ),
        ),
        NativeMenuOption(
            key = "both",
            label = demoStaticText("两个都要"),
            icon = { MenuIconForKey("both") },
            children = listOf(
                NativeMenuOption(key = "can-not", label = demoStaticText("鱼和熊掌不可兼得")),
            ),
        ),
    )
}

private fun buildRouterMenuOptions(): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "go-back-home",
            label = demoStaticText("回家"),
            icon = { MenuIconForKey("go-back-home") },
        ),
        NativeMenuOption(
            key = "go-to-work",
            label = demoStaticText("上班"),
            icon = { MenuIconForKey("go-to-work") },
        ),
    )
}

private fun buildExpandSelectedMenuOptions(): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "学五",
            label = demoStaticText("学五"),
            children = listOf(
                NativeMenuOption(key = "难吃", label = demoStaticText("难吃")),
            ),
        ),
        NativeMenuOption(
            key = "学一",
            label = demoStaticText("学一"),
            children = listOf(
                NativeMenuOption(key = "也难吃", label = demoStaticText("也难吃")),
            ),
        ),
        NativeMenuOption(
            key = "燕南",
            label = demoStaticText("燕南"),
            children = listOf(
                NativeMenuOption(key = "依然难吃", label = demoStaticText("依然难吃")),
            ),
        ),
    )
}

private fun buildRoleMenuOptions(showFishingBook: Boolean): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "1",
            label = demoStaticText("提升效率的法宝"),
            icon = { MenuIconForKey("1") },
            children = listOf(
                NativeMenuOption(key = "2", label = demoStaticText("如何提高产出")),
            ),
        ),
        NativeMenuOption(
            key = "3",
            label = demoStaticText("摸鱼宝典"),
            icon = { MenuIconForKey("hear-the-wind-sing") },
            show = showFishingBook,
            children = listOf(
                NativeMenuOption(key = "4", label = demoStaticText("你摸鱼")),
                NativeMenuOption(key = "5", label = demoStaticText("我摸鱼")),
                NativeMenuOption(key = "6", label = demoStaticText("老板宝马变青桔")),
            ),
        ),
    )
}

private fun buildDebugMenuOptions(): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "hear-the-wind-sing",
            label = demoStaticText("Hear the Wind Sing"),
            icon = { MenuIconForKey("hear-the-wind-sing") },
            extra = { MenuExtraTag("debug") },
        ),
        NativeMenuOption(
            key = "pinball-1973",
            label = demoStaticText("Pinball 1973"),
            icon = { MenuIconForKey("pinball-1973") },
            extra = { MenuExtraTag("debug 1937") },
            children = listOf(
                NativeMenuOption(
                    key = "rat",
                    label = "Rat",
                    extra = { MenuExtraTag("24") },
                ),
            ),
        ),
    )
}

private fun buildI18nMenuOptions(locale: NativeLocale): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "config-provider",
            label = locale.t("demo.i18n.menu.configProvider"),
            icon = { MenuIconForKey("go-to-work") },
            children = listOf(
                NativeMenuOption(
                    key = "theme",
                    label = locale.t("demo.i18n.menu.theme"),
                ),
                NativeMenuOption(
                    key = "locale",
                    label = locale.t("demo.i18n.menu.locale"),
                ),
                NativeMenuOption(
                    key = "component-defaults",
                    label = locale.t("demo.i18n.menu.componentDefaults"),
                ),
            ),
        ),
        NativeMenuOption(
            key = "form",
            label = locale.t("demo.i18n.menu.form"),
            icon = { MenuIconForKey("1") },
        ),
    )
}

private fun buildShowDebugMenuOptions(): List<NativeMenuNode> {
    return listOf(
        NativeMenuOption(
            key = "hear-the-wind-sing",
            label = demoStaticText("Hear the Wind Sing"),
            icon = { MenuIconForKey("hear-the-wind-sing") },
        ),
        NativeMenuOption(
            key = "pinball-1973",
            label = demoStaticText("Pinball 1973"),
            icon = { MenuIconForKey("pinball-1973") },
            disabled = true,
            children = listOf(
                NativeMenuOption(key = "rat", label = "Rat"),
            ),
        ),
        NativeMenuOption(
            key = "a-wild-sheep-chase",
            label = demoStaticText("A Wild Sheep Chase"),
            icon = { MenuIconForKey("a-wild-sheep-chase") },
            disabled = true,
        ),
        NativeMenuOption(
            key = "dance-dance-dance",
            label = demoStaticText("Dance Dance Dance"),
            icon = { MenuIconForKey("dance-dance-dance") },
            children = listOf(
                NativeMenuGroupOption(
                    key = "people",
                    label = demoStaticText("People"),
                    children = listOf(
                        NativeMenuOption(
                            key = "narrator",
                            label = demoStaticText("Narrator"),
                            icon = { MenuIconForKey("narrator") },
                            show = false,
                        ),
                        NativeMenuOption(
                            key = "sheep-man",
                            label = demoStaticText("Sheep Man"),
                            icon = { MenuIconForKey("sheep-man") },
                            show = false,
                        ),
                    ),
                ),
                NativeMenuOption(
                    key = "beverage",
                    label = demoStaticText("Beverage"),
                    icon = { MenuIconForKey("beverage") },
                    children = listOf(
                        NativeMenuOption(key = "whisky", label = demoStaticText("Whisky")),
                    ),
                ),
                NativeMenuOption(
                    key = "food",
                    label = demoStaticText("Food"),
                    children = listOf(
                        NativeMenuOption(key = "sandwich", label = demoStaticText("Sandwich")),
                    ),
                ),
                NativeMenuOption(
                    key = "the-past-increases-the-future-recedes",
                    label = demoStaticText("The past increases. The future recedes."),
                ),
            ),
        ),
    )
}

private sealed interface BackendMenuNode {
    val whateverKey: String
}

private data class BackendMenuOption(
    override val whateverKey: String,
    val whateverLabel: String,
    val disabled: Boolean = false,
    val show: Boolean = true,
    val iconKey: String? = null,
    val whateverChildren: List<BackendMenuNode> = emptyList(),
) : BackendMenuNode

private data class BackendMenuGroup(
    override val whateverKey: String,
    val whateverLabel: String,
    val whateverChildren: List<BackendMenuOption>,
) : BackendMenuNode

private fun buildBackendMenuOptions(): List<BackendMenuNode> {
    return listOf(
        BackendMenuOption(
            whateverKey = "hear-the-wind-sing",
            whateverLabel = "且听风吟",
            iconKey = "hear-the-wind-sing",
        ),
        BackendMenuOption(
            whateverKey = "pinball-1973",
            whateverLabel = "1973 年的弹珠玩具",
            iconKey = "pinball-1973",
            disabled = true,
            whateverChildren = listOf(
                BackendMenuOption(
                    whateverKey = "rat",
                    whateverLabel = "鼠",
                ),
            ),
        ),
        BackendMenuOption(
            whateverKey = "a-wild-sheep-chase",
            whateverLabel = "寻羊冒险记",
            iconKey = "a-wild-sheep-chase",
            disabled = true,
        ),
        BackendMenuOption(
            whateverKey = "dance-dance-dance",
            whateverLabel = "舞，舞，舞",
            iconKey = "dance-dance-dance",
            whateverChildren = listOf(
                BackendMenuGroup(
                    whateverKey = "people",
                    whateverLabel = "人物",
                    whateverChildren = listOf(
                        BackendMenuOption(
                            whateverKey = "narrator",
                            whateverLabel = "叙事者",
                            iconKey = "narrator",
                        ),
                        BackendMenuOption(
                            whateverKey = "sheep-man",
                            whateverLabel = "羊男",
                            iconKey = "sheep-man",
                        ),
                    ),
                ),
                BackendMenuOption(
                    whateverKey = "beverage",
                    whateverLabel = "饮品",
                    iconKey = "beverage",
                    whateverChildren = listOf(
                        BackendMenuOption(
                            whateverKey = "whisky",
                            whateverLabel = "威士忌",
                        ),
                    ),
                ),
                BackendMenuOption(
                    whateverKey = "food",
                    whateverLabel = "食物",
                    whateverChildren = listOf(
                        BackendMenuOption(
                            whateverKey = "sandwich",
                            whateverLabel = "三明治",
                        ),
                    ),
                ),
            ),
        ),
    )
}

private fun BackendMenuNode.toNativeMenuNode(): NativeMenuNode {
    return when (this) {
        is BackendMenuGroup -> NativeMenuGroupOption(
            key = whateverKey,
            label = whateverLabel,
            children = whateverChildren.map { it.toNativeMenuNode() as NativeMenuOption },
        )

        is BackendMenuOption -> NativeMenuOption(
            key = whateverKey,
            label = whateverLabel,
            disabled = disabled,
            show = show,
            icon = iconKey?.let { key -> { MenuIconForKey(key) } },
            children = whateverChildren.map { it.toNativeMenuNode() },
        )
    }
}

@Composable
private fun menuDocCards(): List<DocDemoCardSpec> {
    val palette = NativeThemeDefaults.palette
    val pageLocale = NativeThemeDefaults.locale

    return listOf(
        DocDemoCardSpec(
            title = "水平菜单",
            description = "一个横向菜单，保留官方示例里的 Split 包裹关系，用于表现响应式横向导航。",
            code = { """
                val options = localizedMenuOptions(buildNovelMenuOptions())
                var activeKey by remember { mutableStateOf<Any?>("hear-the-wind-sing") }
                
                NativeSplit(
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    defaultSize = NativeSplitValue.Ratio(0.8f),
                    disabled = true,
                    first = {
                        NativeMenu(
                            options = options,
                            mode = NativeMenuMode.Horizontal,
                            value = activeKey,
                            responsive = true,
                            onUpdateValue = { key, _ -> activeKey = key }
                        )
                    },
                    second = {}
                )
            """.trimIndent() },
        ) {
            var activeKey by remember { mutableStateOf<Any?>("hear-the-wind-sing") }
            MenuDemoViewport {
                NativeSplit(
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    defaultSize = NativeSplitValue.Ratio(0.8f),
                    disabled = true,
                    first = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(end = 12.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            NativeMenu(
                                options = localizedMenuOptions(buildNovelMenuOptions()),
                                mode = NativeMenuMode.Horizontal,
                                value = activeKey,
                                responsive = true,
                                onUpdateValue = { key, _ -> activeKey = key },
                            )
                        }
                    },
                    second = {
                        Box(modifier = Modifier.fillMaxSize())
                    },
                )
            }
        },
        DocDemoCardSpec(
            title = pageLocale.t("demo.i18n.title"),
            description = "语言包来自 JSON，文案使用 ICU4J MessageFormat，通过 NativeTheme 或 NativeConfigProvider 注入。",
            code = { """
                NativeConfigProvider(
                    config = NativeConfig(locale = NativeLocale.forLocaleTag("en-US"))
                ) {
                    val locale = NativeThemeDefaults.locale
                    NativeMenu(options = buildI18nMenuOptions(locale))
                    NativeSelect(
                        options = emptyList(),
                        value = null,
                        onValueChange = {},
                        filterable = true,
                        showOnFocus = true
                    )
                }
            """.trimIndent() },
        ) {
            var useEnglish by remember { mutableStateOf(false) }
            val locale = NativeLocale.forLocaleTag(if (useEnglish) "en-US" else "zh-CN")
            NativeConfigProvider(config = NativeConfig(locale = locale)) {
                val currentLocale = NativeThemeDefaults.locale
                val options = buildI18nMenuOptions(currentLocale)
                var activeKey by remember(currentLocale.date.localeTag) { mutableStateOf<Any?>("locale") }
                var selectValue by remember(currentLocale.date.localeTag) { mutableStateOf<String?>(null) }
                MenuDemoViewport {
                    DocDemoRow {
                        NativeSwitch(
                            value = useEnglish,
                            checkedContent = { Text("EN", fontSize = 11.sp) },
                            uncheckedContent = { Text(demoText("中"), fontSize = 11.sp) },
                            onValueChange = { useEnglish = it as Boolean },
                        )
                        Text(
                            text = if (useEnglish) "English" else "中文",
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(modifier = Modifier.width(240.dp)) {
                            NativeMenu(
                                options = options,
                                value = activeKey,
                                defaultExpandedKeys = listOf("config-provider"),
                                onUpdateValue = { key, _ -> activeKey = key },
                            )
                        }
                        Column(
                            modifier = Modifier.width(240.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = currentLocale.t("demo.i18n.selectHint"),
                                color = palette.textMuted,
                                fontSize = 12.sp,
                            )
                            NativeSelect(
                                options = emptyList(),
                                value = selectValue,
                                onValueChange = { selectValue = it },
                                filterable = true,
                                showOnFocus = true,
                            )
                        }
                    }
                }
            }
        },
        DocDemoCardSpec(
            title = "选中和路由",
            description = "通常可以在这里接路由，当前示例保留选中变化和带链接语义的标签渲染。",
            code = { """
                var lastEvent by remember { mutableStateOf("尚未触发事件") }
                
                NativeMenu(
                    options = localizedMenuOptions(buildSelectMenuOptions()),
                    renderLabel = { node ->
                        if (node.key == "go-back-home") {
                            MenuLinkText("回家")
                        } else {
                            Text(menuNodeLabel(node))
                        }
                    },
                    onUpdateValue = { key, item ->
                        lastEvent = "onUpdateValue: ${'$'}key / ${'$'}{item.label}"
                    }
                )
            """.trimIndent() },
        ) {
            var lastEvent by remember { mutableStateOf("尚未触发事件") }
            MenuDemoViewport {
                Box(modifier = Modifier.width(360.dp)) {
                    NativeMenu(
                        options = localizedMenuOptions(buildSelectMenuOptions()),
                        renderLabel = { node ->
                            when (node.key) {
                                "go-back-home" -> MenuLinkText(demoText("回家"))
                                "hear-the-wind-sing" -> MenuLinkText(demoText("且听风吟"))
                                else -> Text(menuNodeLabel(node), color = palette.text, fontSize = 13.sp)
                            }
                        },
                        onUpdateValue = { key, item ->
                            lastEvent = "onUpdateValue: $key / ${item.label}"
                        },
                    )
                }
                MenuEventText(lastEvent)
            }
        },
        DocDemoCardSpec(
            title = "批量处理菜单渲染",
            description = "使用 renderLabel、renderIcon、expandIcon 批量控制菜单标签、图标与展开箭头的渲染。",
            code = { """
                var collapsed by remember { mutableStateOf(true) }
                
                MenuSiderScene(
                    height = 286.dp,
                    width = 240.dp,
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText("内容")
                ) {
                    NativeMenu(
                        options = localizedMenuOptions(buildNovelMenuOptions()),
                        collapsed = collapsed,
                        collapsedWidth = 64.dp,
                        collapsedIconSize = 22.dp,
                        renderLabel = { node -> Text(node.label, fontWeight = FontWeight.Medium) },
                        renderIcon = { option -> option.icon?.invoke() },
                        expandIcon = { _, expanded -> MenuExpandGlyph(expanded) }
                    )
                }
            """.trimIndent() },
        ) {
            var collapsed by remember { mutableStateOf(true) }
            MenuDemoViewport {
                DocDemoRow {
                    NativeSwitch(
                        value = collapsed,
                        onValueChange = { collapsed = it as Boolean },
                    )
                    Text(demoText("切换压缩状态"), color = palette.textMuted, fontSize = 12.sp)
                }
                MenuSiderScene(
                    height = 286.dp,
                    width = 240.dp,
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText(demoText("内容")),
                ) {
                    NativeMenu(
                        options = localizedMenuOptions(buildNovelMenuOptions()),
                        collapsed = collapsed,
                        collapsedWidth = 64.dp,
                        collapsedIconSize = 22.dp,
                        renderLabel = { node ->
                            when (node.key) {
                                "hear-the-wind-sing" -> MenuLinkText(demoText("且听风吟"))
                                "whisky" -> MenuLinkText(demoText("威士忌"))
                                else -> Text(menuNodeLabel(node), color = palette.text, fontSize = 13.sp)
                            }
                        },
                        renderIcon = { option ->
                            when (option.key) {
                                "food" -> Unit
                                else -> MenuIconForKey(option.key)
                            }
                        },
                        expandIcon = { _, expanded -> MenuExpandGlyph(expanded) },
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = "展开子菜单",
            description = "如果不手动控制 expandedKeys，菜单会自动展开当前路径；这里保留默认展开 keys 和事件反馈。",
            code = { """
                var lastEvent by remember { mutableStateOf("尚未触发展开事件") }
                
                NativeMenu(
                    options = localizedMenuOptions(buildNovelMenuOptions()),
                    defaultExpandedKeys = listOf("dance-dance-dance", "food"),
                    onUpdateExpandedKeys = { keys ->
                        lastEvent = "onUpdateExpandedKeys: ${'$'}keys"
                    }
                )
            """.trimIndent() },
        ) {
            var lastEvent by remember { mutableStateOf("尚未触发展开事件") }
            MenuDemoViewport {
                Box(modifier = Modifier.width(240.dp)) {
                    NativeMenu(
                        options = localizedMenuOptions(buildNovelMenuOptions()),
                        defaultExpandedKeys = listOf("dance-dance-dance", "food"),
                        onUpdateExpandedKeys = { keys ->
                            lastEvent = "onUpdateExpandedKeys: $keys"
                        },
                    )
                }
                MenuEventText(lastEvent)
            }
        },
        DocDemoCardSpec(
            title = "缩进",
            description = "可以通过 indent 和 rootIndent 控制层级间距，rootIndent 只影响第一层。",
            code = { """
                NativeMenu(
                    options = localizedMenuOptions(buildNovelMenuOptions()),
                    rootIndent = 36.dp,
                    indent = 12.dp
                )
            """.trimIndent() },
        ) {
            MenuDemoViewport {
                Box(modifier = Modifier.width(240.dp)) {
                    NativeMenu(
                        options = localizedMenuOptions(buildNovelMenuOptions()),
                        rootIndent = 36.dp,
                        indent = 12.dp,
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = "压缩菜单",
            description = "让垂直菜单随着侧栏一起压缩，箭头触发器放在 Sider 上，与官方示例一致。",
            code = { """
                var collapsed by remember { mutableStateOf(true) }
                var activeKey by remember { mutableStateOf<Any?>("hear-the-wind-sing") }
                
                MenuSiderScene(
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText("内容")
                ) {
                    NativeMenu(
                        options = localizedMenuOptions(buildNovelMenuOptions()),
                        value = activeKey,
                        collapsed = collapsed,
                        collapsedWidth = 64.dp,
                        collapsedIconSize = 22.dp,
                        onUpdateValue = { key, _ -> activeKey = key }
                    )
                }
            """.trimIndent() },
        ) {
            var collapsed by remember { mutableStateOf(true) }
            var activeKey by remember { mutableStateOf<Any?>("hear-the-wind-sing") }
            MenuDemoViewport {
                DocDemoRow {
                    NativeSwitch(
                        value = collapsed,
                        onValueChange = { collapsed = it as Boolean },
                    )
                    Text(demoText("压缩"), color = palette.textMuted, fontSize = 12.sp)
                }
                MenuSiderScene(
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText(demoText("内容")),
                ) {
                    NativeMenu(
                        options = localizedMenuOptions(buildNovelMenuOptions()),
                        value = activeKey,
                        collapsed = collapsed,
                        collapsedWidth = 64.dp,
                        collapsedIconSize = 22.dp,
                        onUpdateValue = { key, _ -> activeKey = key },
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = "反转",
            description = "通过 inverted 增加对比，通常和 Layout 一起使用。",
            code = { """
                var inverted by remember { mutableStateOf(false) }
                
                MenuSiderScene(
                    inverted = inverted,
                    contentLabel = demoText("内容")
                ) {
                    NativeMenu(
                        options = localizedMenuOptions(buildNovelMenuOptions()),
                        inverted = inverted,
                        collapsedWidth = 64.dp,
                        collapsedIconSize = 22.dp
                    )
                }
            """.trimIndent() },
        ) {
            var inverted by remember { mutableStateOf(false) }
            MenuDemoViewport {
                DocDemoRow {
                    NativeSwitch(
                        value = inverted,
                        onValueChange = { inverted = it as Boolean },
                    )
                    Text("inverted", color = palette.textMuted, fontSize = 12.sp)
                }
                MenuSiderScene(
                    inverted = inverted,
                    contentLabel = demoText(demoText("内容")),
                ) {
                    NativeMenu(
                        options = localizedMenuOptions(buildNovelMenuOptions()),
                        inverted = inverted,
                        collapsedWidth = 64.dp,
                        collapsedIconSize = 22.dp,
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = "菜单内容很长",
            description = "把标签做得很长时，菜单应保持结构稳定，超出部分按单行省略展示。",
            code = { """
                NativeMenu(
                    modifier = Modifier.width(180.dp),
                    options = localizedMenuOptions(buildLongLabelMenuOptions()),
                    defaultValue = "1"
                )
            """.trimIndent() },
        ) {
            MenuDemoViewport {
                Box(modifier = Modifier.width(180.dp)) {
                    NativeMenu(
                        modifier = Modifier.fillMaxWidth(),
                        options = localizedMenuOptions(buildLongLabelMenuOptions()),
                        defaultValue = "1",
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = "手风琴",
            description = "像手风琴一样，同层只能展开一个父级菜单。",
            code = { """
                NativeMenu(
                    options = localizedMenuOptions(buildAccordionMenuOptions()),
                    defaultExpandedKeys = listOf("fish", "braise"),
                    accordion = true
                )
            """.trimIndent() },
        ) {
            MenuDemoViewport {
                Box(modifier = Modifier.width(240.dp)) {
                    NativeMenu(
                        options = localizedMenuOptions(buildAccordionMenuOptions()),
                        defaultExpandedKeys = listOf("fish", "braise"),
                        accordion = true,
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = "使用 router-link",
            description = "在桌面端用 renderLabel 模拟路由入口的标签样式，保持官方示例的语义和排布。",
            code = { """
                NativeMenu(
                    options = localizedMenuOptions(buildRouterMenuOptions()),
                    renderLabel = { node ->
                        MenuLinkText(menuNodeLabel(node))
                    }
                )
            """.trimIndent() },
        ) {
            MenuDemoViewport {
                Box(modifier = Modifier.width(320.dp)) {
                    NativeMenu(
                        options = localizedMenuOptions(buildRouterMenuOptions()),
                        renderLabel = { node ->
                            MenuLinkText(menuNodeLabel(node))
                        },
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = "自定义字段",
            description = "后端给的字段名不一定是 key / label / children，这里先用数据映射把结构转换成 Menu 所需的数据。",
            code = { """
                val backendOptions = buildBackendMenuOptions()
                val adaptedOptions = backendOptions.map { it.toNativeMenuNode() }
                
                MenuSiderScene(
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText("内容")
                ) {
                    NativeMenu(
                        options = adaptedOptions,
                        collapsed = collapsed,
                        collapsedWidth = 64.dp,
                        collapsedIconSize = 22.dp
                    )
                }
            """.trimIndent() },
        ) {
            var collapsed by remember { mutableStateOf(true) }
            val adaptedOptions = remember { buildBackendMenuOptions().map { it.toNativeMenuNode() } }
            MenuDemoViewport {
                MenuSiderScene(
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText(demoText("内容")),
                ) {
                    NativeMenu(
                        options = adaptedOptions,
                        collapsed = collapsed,
                        collapsedWidth = 64.dp,
                        collapsedIconSize = 22.dp,
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = "展开选中的值",
            description = "当选中值由外部驱动时，可以通过实例方法 showOption 展开对应路径。",
            code = { """
                val controller = rememberNativeMenuController()
                var accordion by remember { mutableStateOf(false) }
                var selectedKey by remember { mutableStateOf<Any?>("难吃") }
                
                NativeButton(text = "选中第一项", onClick = {
                    selectedKey = "难吃"
                    controller.showOption("难吃")
                })
                
                NativeMenu(
                    controller = controller,
                    value = selectedKey,
                    options = localizedMenuOptions(buildExpandSelectedMenuOptions()),
                    accordion = accordion,
                    onUpdateValue = { key, _ -> selectedKey = key }
                )
            """.trimIndent() },
        ) {
            val controller = rememberNativeMenuController()
            var accordion by remember { mutableStateOf(false) }
            var selectedKey by remember { mutableStateOf<Any?>("难吃") }

            fun selectAndExpand(key: Any) {
                selectedKey = key
                controller.showOption(key)
            }

            MenuDemoViewport {
                DocDemoRow {
                    NativeSwitch(
                        value = accordion,
                        onValueChange = { accordion = it as Boolean },
                    )
                    Text(if (accordion) "手风琴" else "普通", color = palette.textMuted, fontSize = 12.sp)
                }
                DocDemoRow {
                    NativeButton(text = demoText("选中第一项"), level = NativeButtonLevel.Secondary, onClick = {
                        selectAndExpand("难吃")
                    })
                    NativeButton(text = demoText("选中第二项"), level = NativeButtonLevel.Secondary, onClick = {
                        selectAndExpand("也难吃")
                    })
                    NativeButton(text = demoText("选中第三项"), level = NativeButtonLevel.Secondary, onClick = {
                        selectAndExpand("依然难吃")
                    })
                }
                Box(modifier = Modifier.width(240.dp)) {
                    NativeMenu(
                        controller = controller,
                        value = selectedKey,
                        options = localizedMenuOptions(buildExpandSelectedMenuOptions()),
                        accordion = accordion,
                        onUpdateValue = { key, _ -> selectedKey = key },
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = "控制选项的显示隐藏",
            description = "不同角色可以看到不同菜单，通过节点的 show 字段控制显示状态。",
            code = { """
                var bossMode by remember { mutableStateOf(false) }
                val options = localizedMenuOptions(buildRoleMenuOptions(showFishingBook = !bossMode))
                
                NativeSwitch(
                    value = bossMode,
                    checkedContent = { Text("老板") },
                    uncheckedContent = { Text("打工人") },
                    onValueChange = { bossMode = it as Boolean }
                )
                
                NativeMenu(options = options)
            """.trimIndent() },
        ) {
            var bossMode by remember { mutableStateOf(false) }
            val options = remember(bossMode) { buildRoleMenuOptions(showFishingBook = !bossMode) }
            MenuDemoViewport {
                DocDemoRow {
                    NativeSwitch(
                        value = bossMode,
                        checkedContent = { Text(demoText("老板"), fontSize = 11.sp) },
                        uncheckedContent = { Text(demoText("打工人"), fontSize = 11.sp) },
                        onValueChange = { bossMode = it as Boolean },
                    )
                    Text(if (bossMode) "老板视角" else "打工人视角", color = palette.textMuted, fontSize = 12.sp)
                }
                Box(modifier = Modifier.width(240.dp)) {
                    NativeMenu(options = options)
                }
            }
        },
        DocDemoCardSpec(
            title = "Debug",
            description = "调试场景下，可以通过 extra 挂载额外内容，快速查看节点附加状态。",
            code = { """
                NativeMenu(
                    options = listOf(
                        NativeMenuOption(
                            key = "hear-the-wind-sing",
                            label = "Hear the Wind Sing",
                            extra = { MenuExtraTag("debug") }
                        ),
                        NativeMenuOption(
                            key = "pinball-1973",
                            label = "Pinball 1973",
                            extra = { MenuExtraTag("1937") }
                        )
                    )
                )
            """.trimIndent() },
        ) {
            MenuDemoViewport {
                Box(modifier = Modifier.width(240.dp)) {
                    NativeMenu(options = localizedMenuOptions(buildDebugMenuOptions()))
                }
            }
        },
        DocDemoCardSpec(
            title = "Show debug",
            description = "当部分节点被隐藏后，菜单仍应维持正确结构，压缩态与普通态都不能出现错位。",
            code = { """
                var collapsed by remember { mutableStateOf(true) }
                
                MenuSiderScene(
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText("内容")
                ) {
                    NativeMenu(
                        options = localizedMenuOptions(buildShowDebugMenuOptions()),
                        collapsed = collapsed,
                        collapsedWidth = 64.dp,
                        collapsedIconSize = 22.dp
                    )
                }
            """.trimIndent() },
        ) {
            var collapsed by remember { mutableStateOf(true) }
            MenuDemoViewport {
                DocDemoRow {
                    NativeSwitch(
                        value = collapsed,
                        onValueChange = { collapsed = it as Boolean },
                    )
                    Text(demoText("压缩"), color = palette.textMuted, fontSize = 12.sp)
                }
                MenuSiderScene(
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText(demoText("内容")),
                ) {
                    NativeMenu(
                        options = localizedMenuOptions(buildShowDebugMenuOptions()),
                        collapsed = collapsed,
                        collapsedWidth = 64.dp,
                        collapsedIconSize = 22.dp,
                    )
                }
            }
        },
    )
}

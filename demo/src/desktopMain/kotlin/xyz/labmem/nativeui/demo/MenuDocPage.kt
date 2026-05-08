package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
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
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeRoute
import xyz.labmem.nativeui.components.NativeRouteLink
import xyz.labmem.nativeui.components.NativeRouteTarget
import xyz.labmem.nativeui.components.NativeRouterOutlet
import xyz.labmem.nativeui.components.NativeRouterProvider
import xyz.labmem.nativeui.components.NativeSplit
import xyz.labmem.nativeui.components.NativeSplitValue
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.rememberNativeRouter
import xyz.labmem.nativeui.components.rememberNativeMenuController
import xyz.labmem.nativeui.theme.NativeLocale
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun MenuPageAdvanced(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    DocPageHeader(
        title = "菜单 Menu",
        subtitle = "没有吃的。",
    )


    DocSection(title = "演示") {
        DocCardColumn(cards = { menuDocCards(onPushMessage) })
    }

    DocApiSection(
        title = "Menu Props",
        rows = listOf(
            DocApiRow("options", "List<NativeMenuNode>", "-", "菜单数据源，支持普通项、分组与分割线"),
            DocApiRow("mode", "NativeMenuMode", "Vertical", "菜单布局方向，可选 Vertical / Horizontal"),
            DocApiRow("value", "Any?", "null", "当前选中值，传入后进入受控模式"),
            DocApiRow("defaultValue", "Any?", "null", "非受控模式下的默认选中值"),
            DocApiRow("watchProps", "Set<NativeMenuWatchProp>", "emptySet()", "监听默认值变化；支持 DefaultValue 与 DefaultExpandedKeys"),
            DocApiRow("expandedKeys", "List<Any>?", "null", "当前展开项，传入后进入受控展开模式"),
            DocApiRow("defaultExpandedKeys", "List<Any>", "emptyList()", "默认展开的子菜单 key 列表"),
            DocApiRow("defaultExpandAll", "Boolean", "false", "是否默认展开全部子菜单"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用菜单"),
            DocApiRow("show", "Boolean", "true", "是否渲染菜单本体"),
            DocApiRow("collapsed", "Boolean?", "null", "纵向菜单是否处于压缩状态；null 时会跟随父级 NativeLayoutSider 的宽度压缩状态"),
            DocApiRow("collapsedWidth", "Dp", "48.dp", "压缩后的菜单宽度"),
            DocApiRow("iconSize", "Dp", "20.dp", "正常状态图标尺寸"),
            DocApiRow("collapsedIconSize", "Dp", "24.dp", "压缩状态图标尺寸"),
            DocApiRow("accordion", "Boolean", "false", "是否使用手风琴模式"),
            DocApiRow("inverted", "Boolean?", "null", "显式值优先；null 时读取 Menu 全局默认，最终默认 false"),
            DocApiRow("responsive", "Boolean", "false", "横向菜单空间不足时是否将溢出项收纳到省略号菜单"),
            DocApiRow("indent", "Dp", "32.dp", "每一级菜单的缩进"),
            DocApiRow("rootIndent", "Dp?", "null", "第一层菜单的缩进；不传时跟随 indent"),
            DocApiRow("dropdownPlacement", "NativeDropdownPlacement", "Bottom", "横向菜单或压缩菜单中 Dropdown 的弹出位置"),
            DocApiRow("dropdownSize", "NativeDropdownSize", "Large", "横向菜单或压缩菜单中 Dropdown 的尺寸"),
            DocApiRow("renderLabel", "@Composable (NativeMenuNode) -> Unit", "null", "批量自定义标签渲染"),
            DocApiRow("renderIcon", "@Composable (NativeMenuOption) -> Unit", "null", "批量自定义图标渲染"),
            DocApiRow("renderExtra", "@Composable (NativeMenuNode) -> Unit", "null", "批量自定义额外内容渲染"),
            DocApiRow("expandIcon", "@Composable (NativeMenuOption, Boolean) -> Unit", "null", "批量自定义展开图标"),
            DocApiRow("controller", "NativeMenuController?", "null", "实例控制器，支持 showOption / deriveResponsiveState"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateValue", "((Any, NativeMenuOption) -> Unit)?", "null", "选中项变化回调"),
            DocApiRow("onSelect", "((Any, NativeMenuOption) -> Unit)?", "null", "兼容 Naive UI 旧事件名，选中项变化时同样触发"),
            DocApiRow("onUpdateExpandedKeys", "((List<Any>) -> Unit)?", "null", "展开项变化回调"),
        ),
    )

    DocApiSection(
        title = "Node 类型与实例方法",
        rows = listOf(
            DocApiRow("NativeMenuOption", "key / label / disabled / icon / extra / show / children", "-", "普通菜单项"),
            DocApiRow("NativeMenuGroupOption", "key / label / disabled / icon / extra / show / children", "-", "菜单分组"),
            DocApiRow("NativeMenuDividerOption", "key / show", "-", "菜单分割线"),
            DocApiRow("NativeMenuWatchProp", "DefaultValue / DefaultExpandedKeys", "-", "Compose 侧的类型安全 watch-props 取舍"),
            DocApiRow("NativeMenuController.showOption(key)", "(Any?) -> Unit", "-", "展开指定项或当前选中项所在路径"),
            DocApiRow("NativeMenuController.deriveResponsiveState()", "() -> Unit", "-", "重新计算响应式横向菜单状态"),
        ),
    )

    DocApiSection(
        title = "Compose Router API",
        rows = listOf(
            DocApiRow("NativeRoute", "path / name / children / content", "-", "内存路由记录，支持嵌套与 :param 路径"),
            DocApiRow("NativeRouteTarget.Path", "path / query", "-", "按路径跳转，可附带 query"),
            DocApiRow("NativeRouteTarget.Name", "name / params / query", "-", "按命名路由跳转，params 会填充到 :param"),
            DocApiRow("NativeRouteLocation", "path / name / params / query / matchedRoutes", "-", "当前路由解析结果"),
            DocApiRow("rememberNativeRouter(routes, initialRoute)", "NativeRouter", "-", "创建内存 history 路由器"),
            DocApiRow("NativeRouterProvider(router)", "@Composable", "-", "向子树提供 LocalNativeRouter"),
            DocApiRow("NativeRouterOutlet(fallback)", "@Composable", "-", "渲染当前命中路由内容；未命中时渲染 fallback"),
            DocApiRow("NativeRouteLink(to, enabled, replace)", "@Composable (active) -> Unit", "-", "路由链接触发器，content 可读取 active 状态"),
            DocApiRow("NativeRouter.navigate / replace / back / forward", "method", "-", "内存 history 导航方法，不绑定系统地址栏"),
        ),
    )

    DocApiSection(
        title = "平台差异与迁移说明",
        rows = listOf(
            DocApiRow(
                "labelField / keyField / childrenField / disabledField",
                "不作为主 API",
                "映射到 NativeMenuNode",
                "Compose 使用类型安全菜单节点；后端字段先在应用层转换为 NativeMenuOption / NativeMenuGroupOption",
            ),
            DocApiRow(
                "nodeProps / dropdownProps / attrs",
                "不直接公开",
                "-",
                "这些是 DOM 属性入口；Compose 侧优先使用 modifier、renderLabel、renderIcon、renderExtra 与事件回调",
            ),
            DocApiRow(
                "items / expandedNames",
                "Naive UI 兼容项",
                "-",
                "不复制已废弃字段；Compose 侧使用 options、value、expandedKeys 与 onUpdateExpandedKeys",
            ),
            DocApiRow(
                "路由接入",
                "组合式",
                "-",
                "Menu 保持路由无关；通过 renderLabel、NativeRouteLink 与 onUpdateValue 组合跳转",
            ),
            DocApiRow(
                "纵向滚动",
                "容器决定",
                "-",
                "普通文档流按内容高度展示；只有外层给出有界高度时才出现菜单滚动",
            ),
            DocApiRow(
                "弹层底座",
                "当前复用 NativeDropdown",
                "-",
                "水平菜单和压缩菜单弹层复用 Dropdown；完整 Popover/Follower 底座留到后续统一",
            ),
        ),
    )

}

@Composable
private fun MenuDemoViewport(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun MenuSiderScene(
    modifier: Modifier = Modifier,
    height: Dp? = 286.dp,
    width: Dp = 240.dp,
    collapsed: Boolean? = null,
    collapsedWidth: Dp = 64.dp,
    inverted: Boolean = false,
    contentLabel: String,
    onUpdateCollapsed: ((Boolean) -> Unit)? = null,
    menuContent: @Composable BoxScope.() -> Unit,
) {
    val layoutModifier = if (height != null) {
        modifier
            .fillMaxWidth()
            .height(height)
    } else {
        modifier.fillMaxWidth()
    }
    val rowModifier = if (height != null) {
        Modifier.fillMaxSize()
    } else {
        Modifier.fillMaxWidth()
    }
    NativeLayout(
        modifier = layoutModifier,
        hasSider = true,
        bordered = false,
        rounded = 0.dp,
    ) {
        Row(modifier = rowModifier) {
            val contentModifier = if (height != null) {
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .zIndex(0f)
            } else {
                Modifier
                    .weight(1f)
                    .zIndex(0f)
            }
            NativeLayoutSider(
                modifier = Modifier.zIndex(1f),
                width = width,
                collapsed = collapsed,
                collapsedWidth = collapsedWidth,
                collapseMode = NativeLayoutSiderCollapseMode.Width,
                showTrigger = NativeLayoutSiderTrigger.ArrowCircle,
                onUpdateCollapsed = onUpdateCollapsed,
                bordered = true,
                embedded = false,
                inverted = inverted,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    menuContent()
                }
            }
            NativeLayoutContent(
                modifier = contentModifier,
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
            .fillMaxSize(),
        contentAlignment = Alignment.TopStart,
    ) {
        Text(
            text = text,
            color = palette.text,
            fontSize = 14.sp,
        )
    }
}

@Composable
private fun MenuEventText(text: String) {
    val palette = NativeThemeDefaults.palette
    Text(text = text, color = palette.textMuted, fontSize = 12.sp)
}

private fun pushMenuMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
) {
    onPushMessage?.invoke(NativeMessageItem(0L, content, type = NativeMessageType.Info))
}

private fun jsonString(value: Any): String {
    return if (value is String) "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\"" else value.toString()
}

private fun menuOptionDebugString(item: NativeMenuOption): String {
    return """{"key":${jsonString(item.key)},"label":${jsonString(item.label)},"disabled":${item.disabled}}"""
}

@Composable
private fun MenuLinkText(text: String) {
    Text(
        text = text,
        color = LocalContentColor.current,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        textDecoration = TextDecoration.None,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun MenuCaretIcon(expanded: Boolean) {
    val color = LocalContentColor.current
    Canvas(modifier = Modifier.size(16.dp)) {
        val top = if (expanded) size.height * 0.62f else size.height * 0.38f
        val bottom = if (expanded) size.height * 0.38f else size.height * 0.62f
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.28f, top),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.5f, bottom),
            strokeWidth = 1.8f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.5f, bottom),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.72f, top),
            strokeWidth = 1.8f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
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

private fun routeTargetForMenuKey(key: Any): NativeRouteTarget {
    return when (key) {
        "go-back-home" -> NativeRouteTarget.Name("menu-home", params = mapOf("lang" to "zh-CN"))
        "go-to-work" -> NativeRouteTarget.Path("/zh-CN/os-theme/components/code")
        else -> NativeRouteTarget.Path("/")
    }
}

private fun routeTargetForSelectMenuKey(key: Any): NativeRouteTarget {
    return when (key) {
        "go-back-home" -> NativeRouteTarget.Name("menu-select-home", params = mapOf("lang" to "zh-CN"))
        "hear-the-wind-sing" -> NativeRouteTarget.Path("/zh-CN/book/hear-the-wind-sing")
        else -> NativeRouteTarget.Path("/")
    }
}

private fun routerMenuKeyForPath(path: String): Any? {
    return when (path) {
        "/zh-CN/home" -> "go-back-home"
        "/zh-CN/os-theme/components/code" -> "go-to-work"
        else -> null
    }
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
private fun menuDocCards(onPushMessage: ((NativeMessageItem) -> Unit)?): List<DocDemoCardSpec> {
    val palette = NativeThemeDefaults.palette

    return listOf(
        DocDemoCardSpec(
            title = "水平菜单",
            description = "一个水平菜单，可以自动折叠。",
            code = { """
                val options = localizedMenuOptions(buildNovelMenuOptions())
                var activeKey by remember { mutableStateOf<Any?>(null) }
                
                // Split 保留拖动线，用来验证窄宽度下的响应式折叠。
                NativeSplit(
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    defaultSize = NativeSplitValue.Ratio(0.8f),
                    first = {
                        NativeMenu(
                            options = options,
                            mode = NativeMenuMode.Horizontal,
                            value = activeKey,
                            // 对齐 Naive UI VOverflow：空间不足时收进省略号菜单。
                            responsive = true,
                            onUpdateValue = { key, _ -> activeKey = key }
                        )
                    },
                    second = {}
                )
            """.trimIndent() },
        ) {
            var activeKey by remember { mutableStateOf<Any?>(null) }
            MenuDemoViewport {
                NativeSplit(
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    defaultSize = NativeSplitValue.Ratio(0.8f),
                    first = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize(),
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
            title = "选中 & 路由",
            description = "通常可以在这里配合路由完成导航，也可以通过将 label 渲染为链接来改变路由。",
            code = { """
                NativeMenu(
                    options = localizedMenuOptions(buildSelectMenuOptions()),
                    // Menu 不直接持有路由字段；需要链接语义时自定义 label。
                    renderLabel = { node ->
                        if (node.key == "go-back-home") {
                            MenuLinkText("回家")
                        } else {
                            Text(menuNodeLabel(node), color = LocalContentColor.current, fontSize = 14.sp)
                        }
                    },
                    // 对齐 Naive UI demo：选中后用 message 展示 key 与 option。
                    onUpdateValue = { key, item ->
                        message.info("[onUpdate:value]: ${'$'}{jsonString(key)}")
                        message.info("[onUpdate:value]: ${'$'}{menuOptionDebugString(item)}")
                    }
                )
            """.trimIndent() },
        ) {
            val routes = remember {
                listOf(
                    NativeRoute("/:lang/home", name = "menu-select-home") { location ->
                        Text(
                            text = "Home: ${location.params["lang"].orEmpty()}",
                            color = palette.text,
                            fontSize = 13.sp,
                        )
                    },
                    NativeRoute("/zh-CN/book/hear-the-wind-sing", name = "menu-select-hear") {
                        Text(
                            text = demoText("且听风吟"),
                            color = palette.text,
                            fontSize = 13.sp,
                        )
                    },
                )
            }
            val router = rememberNativeRouter(routes, NativeRouteTarget.Path("/"))
            MenuDemoViewport {
                NativeRouterProvider(router) {
                    NativeMenu(
                        options = localizedMenuOptions(buildSelectMenuOptions()),
                        renderLabel = { node ->
                            when (node.key) {
                                "go-back-home" -> NativeRouteLink(
                                    to = NativeRouteTarget.Name("menu-select-home", params = mapOf("lang" to "zh-CN")),
                                ) {
                                    MenuLinkText(demoText("回家"))
                                }
                                "hear-the-wind-sing" -> NativeRouteLink(
                                    to = NativeRouteTarget.Path("/zh-CN/book/hear-the-wind-sing"),
                                ) {
                                    MenuLinkText(demoText("且听风吟"))
                                }
                                else -> Text(menuNodeLabel(node), color = LocalContentColor.current, fontSize = 14.sp)
                            }
                        },
                        onUpdateValue = { key, item ->
                            when (key) {
                                "go-back-home", "hear-the-wind-sing" -> router.navigate(routeTargetForSelectMenuKey(key))
                            }
                            pushMenuMessage(onPushMessage, "[onUpdate:value]: ${jsonString(key)}")
                            pushMenuMessage(onPushMessage, "[onUpdate:value]: ${menuOptionDebugString(item)}")
                        },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    ) {
                        NativeRouterOutlet()
                    }
                }
            }
        },
        DocDemoCardSpec(
            title = "批量处理菜单渲染",
            description = "使用 renderLabel、renderIcon、expandIcon 可以批量控制菜单的选项渲染。",
            code = { """
                var collapsed by remember { mutableStateOf(true) }
                
                // Layout/Sider 控制宽度；Menu 的 collapsed 与 Sider 状态保持一致。
                MenuSiderScene(
                    height = null,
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
                        // 三个渲染入口分别控制 label、icon 和展开箭头。
                        renderLabel = { node -> Text(node.label, fontWeight = FontWeight.Medium) },
                        renderIcon = { option -> option.icon?.invoke() },
                        expandIcon = { _, expanded -> MenuCaretIcon(expanded) }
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
                }
                MenuSiderScene(
                    height = null,
                    width = 240.dp,
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText("内容"),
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
                                else -> Text(menuNodeLabel(node), color = LocalContentColor.current, fontSize = 13.sp)
                            }
                        },
                        renderIcon = { option ->
                            when (option.key) {
                                "food" -> Unit
                                else -> MenuIconForKey(option.key)
                            }
                        },
                        expandIcon = { _, expanded -> MenuCaretIcon(expanded) },
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = "展开子菜单",
            description = "如果你不设定 defaultExpandedKeys，菜单会默认展开选中项的全部父级。",
            code = { """
                var lastEvent by remember { mutableStateOf("尚未触发展开事件") }
                
                NativeMenu(
                    options = localizedMenuOptions(buildNovelMenuOptions()),
                    // defaultExpandedKeys 只初始化非受控展开状态。
                    defaultExpandedKeys = listOf("dance-dance-dance", "food"),
                    // 需要外部同步展开状态时使用 onUpdateExpandedKeys。
                    onUpdateExpandedKeys = { keys ->
                        lastEvent = "onUpdateExpandedKeys: ${'$'}keys"
                    }
                )
            """.trimIndent() },
        ) {
            var lastEvent by remember { mutableStateOf("尚未触发展开事件") }
            MenuDemoViewport {
                NativeMenu(
                    options = localizedMenuOptions(buildNovelMenuOptions()),
                    defaultExpandedKeys = listOf("dance-dance-dance", "food"),
                    onUpdateExpandedKeys = { keys ->
                        lastEvent = "onUpdateExpandedKeys: $keys"
                    },
                )
                MenuEventText(lastEvent)
            }
        },
        DocDemoCardSpec(
            title = "缩进",
            description = "你可以设定菜单的 indent 和 rootIndent。rootIndent 只决定第一层项目的缩进。",
            code = { """
                NativeMenu(
                    options = localizedMenuOptions(buildNovelMenuOptions()),
                    // rootIndent 只影响第一层，未设置时跟随 indent。
                    rootIndent = 36.dp,
                    // indent 影响后续层级的缩进。
                    indent = 12.dp
                )
            """.trimIndent() },
        ) {
            MenuDemoViewport {
                NativeMenu(
                    options = localizedMenuOptions(buildNovelMenuOptions()),
                    rootIndent = 36.dp,
                    indent = 12.dp,
                )
            }
        },
        DocDemoCardSpec(
            title = "压缩菜单",
            description = "可以让垂直菜单随着边栏压缩。使用 collapsed 属性控制菜单状态。",
            code = { """
                var collapsed by remember { mutableStateOf(true) }
                var activeKey by remember { mutableStateOf<Any?>("hear-the-wind-sing") }
                
                // 高度设为 null 时，场景高度跟随菜单内容。
                MenuSiderScene(
                    height = null,
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText("内容")
                ) {
                    NativeMenu(
                        options = localizedMenuOptions(buildNovelMenuOptions()),
                        value = activeKey,
                        collapsed = collapsed,
                        // collapsedWidth 需要与 Sider 的压缩宽度保持一致。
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
                }
                MenuSiderScene(
                    height = null,
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText("内容"),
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
            description = "通过 inverted 来增加对比，一般和 Layout 配合使用。",
            code = { """
                var inverted by remember { mutableStateOf(false) }
                
                // Layout/Sider/Menu 使用同一个 inverted 状态，避免颜色层级错位。
                MenuSiderScene(
                    height = null,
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
                    height = null,
                    inverted = inverted,
                    contentLabel = demoText("内容"),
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
            description = "长文本会单行省略，鼠标悬浮时通过 Tooltip 展示完整内容。",
            code = { """
                // 长文本默认单行省略，只有真实溢出时才显示 Tooltip。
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
            description = "像一个手风琴。使用 accordion 属性对一级菜单使用该模式。",
            code = { """
                NativeMenu(
                    options = localizedMenuOptions(buildAccordionMenuOptions()),
                    defaultExpandedKeys = listOf("fish", "braise"),
                    // accordion 只约束同级展开项；默认值是 false。
                    accordion = true
                )
            """.trimIndent() },
        ) {
            MenuDemoViewport {
                NativeMenu(
                    options = localizedMenuOptions(buildAccordionMenuOptions()),
                    defaultExpandedKeys = listOf("fish", "braise"),
                    accordion = true,
                )
            }
        },
        DocDemoCardSpec(
            title = "使用路由",
            description = "Menu 不绑定路由字段；通过 NativeRouteLink 与 onUpdateValue 组合接入 Compose Router。",
            code = { """
                // Compose Router 是内存路由，不绑定浏览器地址栏。
                val router = rememberNativeRouter(
                    routes = listOf(
                        NativeRoute("/:lang/home", name = "menu-home") { Text("Home: ${'$'}{it.params["lang"]}") },
                        NativeRoute("/zh-CN/os-theme/components/code", name = "menu-work") { Text("Work") }
                    ),
                    initialRoute = NativeRouteTarget.Name("menu-home", params = mapOf("lang" to "zh-CN"))
                )

                NativeRouterProvider(router) {
                    NativeMenu(
                        options = localizedMenuOptions(buildRouterMenuOptions()),
                        value = routerMenuKeyForPath(router.currentRoute.path),
                        renderLabel = { node ->
                            // label-as-link 语义对齐 Naive UI 的 router-link 示例。
                            NativeRouteLink(to = routeTargetForMenuKey(node.key)) { active ->
                                MenuLinkText(menuNodeLabel(node))
                            }
                        },
                        onUpdateValue = { key, _ ->
                            // Menu 只负责选中；路由跳转由外部组合处理。
                            router.navigate(routeTargetForMenuKey(key))
                        }
                    )
                    NativeRouterOutlet()
                }
            """.trimIndent() },
        ) {
            val routes = remember {
                listOf(
                    NativeRoute("/:lang/home", name = "menu-home") { location ->
                        Text(
                            text = "Home: ${location.params["lang"].orEmpty()}",
                            color = palette.text,
                            fontSize = 13.sp,
                        )
                    },
                    NativeRoute("/zh-CN/os-theme/components/code", name = "menu-work") {
                        Text(
                            text = demoText("工作台"),
                            color = palette.text,
                            fontSize = 13.sp,
                        )
                    },
                )
            }
            val router = rememberNativeRouter(
                routes = routes,
                initialRoute = NativeRouteTarget.Name("menu-home", params = mapOf("lang" to "zh-CN")),
            )
            MenuDemoViewport {
                NativeRouterProvider(router) {
                    NativeMenu(
                        options = localizedMenuOptions(buildRouterMenuOptions()),
                        value = routerMenuKeyForPath(router.currentRoute.path),
                        renderLabel = { node ->
                            NativeRouteLink(to = routeTargetForMenuKey(node.key)) { _ ->
                                MenuLinkText(menuNodeLabel(node))
                            }
                        },
                        onUpdateValue = { key, _ ->
                            router.navigate(routeTargetForMenuKey(key))
                        },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                    ) {
                        NativeRouterOutlet { location ->
                            Text(
                                text = "404: ${location.path}",
                                color = palette.textMuted,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }
        },
        DocDemoCardSpec(
            title = "自定义字段",
            description = "后端会传来各种各样的数据，你可以自定义 key、label 和 children 的字段。",
            code = { """
                val backendOptions = buildBackendMenuOptions()
                // Compose 侧主 API 是类型安全的 NativeMenuNode。
                // 后端字段在应用层做一次适配，而不是传入字段名字符串。
                val adaptedOptions = backendOptions.map { it.toNativeMenuNode() }
                
                MenuSiderScene(
                    height = null,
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
                    height = null,
                    collapsed = collapsed,
                    onUpdateCollapsed = { collapsed = it },
                    contentLabel = demoText("内容"),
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
            description = "在某些场景下，菜单的值是由外部传入的，组件很难理解用户展开的意图。你可以使用 showOption 方法来让选中的值展开。",
            code = { """
                val controller = rememberNativeMenuController()
                var accordion by remember { mutableStateOf(false) }
                var selectedKey by remember { mutableStateOf<Any?>("难吃") }
                
                NativeButton(text = "选中第一项", onClick = {
                    selectedKey = "难吃"
                    // 外部改 value 后，调用 showOption 展开目标路径。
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
                    Text(
                        if (accordion) demoText("手风琴") else demoText("普通"),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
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
                NativeMenu(
                    controller = controller,
                    value = selectedKey,
                    options = localizedMenuOptions(buildExpandSelectedMenuOptions()),
                    accordion = accordion,
                    onUpdateValue = { key, _ -> selectedKey = key },
                )
            }
        },
        DocDemoCardSpec(
            title = "控制选项的显示隐藏",
            description = "在某种情况下，不同的角色会看到不同的菜单，你可以使用 show 属性来隐藏菜单。",
            code = { """
                var bossMode by remember { mutableStateOf(false) }
                // show=false 的节点不参与菜单渲染。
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
            val rawOptions = remember(bossMode) { buildRoleMenuOptions(showFishingBook = !bossMode) }
            val options = localizedMenuOptions(rawOptions)
            MenuDemoViewport {
                DocDemoRow {
                    NativeSwitch(
                        value = bossMode,
                        checkedContent = { Text(demoText("老板"), fontSize = 11.sp) },
                        uncheckedContent = { Text(demoText("打工人"), fontSize = 11.sp) },
                        onValueChange = { bossMode = it as Boolean },
                    )
                    Text(
                        if (bossMode) demoText("老板") else demoText("打工人"),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                }
                NativeMenu(options = options)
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
                    contentLabel = demoText("内容"),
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
    ).filterNot { spec -> spec.title == "Debug" || spec.title == "Show debug" }
}

package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.*

private fun breadcrumbDemoTitleKey(id: String): String = "demo.breadcrumb.demos.$id.title"

private fun breadcrumbDemoDescriptionKey(id: String): String = "demo.breadcrumb.demos.$id.description"

private fun breadcrumbApiSectionKey(id: String): String = "demo.breadcrumb.apiSections.$id"

@Composable
private fun breadcrumbMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.breadcrumb.$key", fallback = fallback)
}

private fun breadcrumbApiRow(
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
    descriptionKey = "demo.breadcrumb.api.$section.$key",
)

@Composable
fun BreadcrumbPageAdvanced(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    DocPageHeader(
        title = "面包屑 Breadcrumb",
        subtitle = "这东西长得和它名字不怎么像。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                breadcrumbCard("basic", "基础用法", "", breadcrumbBasicCode()) {
                    BreadcrumbBasicDemo(onPushMessage)
                },
                breadcrumbCard("custom", "下拉菜单", "和下拉菜单一起使用。", breadcrumbCustomCode()) {
                    BreadcrumbCustomDemo(onPushMessage)
                },
                breadcrumbCard("separator", "自定义分隔符", "使用 separator prop 自定义分隔符。", breadcrumbSeparatorCode()) {
                    BreadcrumbSeparatorDemo(onPushMessage)
                },
                breadcrumbCard(
                    id = "separatorPerItem",
                    title = "自定义每项分隔符",
                    description = "使用 separator prop 或 separator slot 自定义每一项的分隔符。如果二者均提供，将优先使用 separator slot。",
                    code = breadcrumbSeparatorPerItemCode(),
                ) {
                    BreadcrumbSeparatorPerItemDemo(onPushMessage)
                },
                breadcrumbCard("router", "Compose Router", "Compose Desktop 中使用 NativeRouteTarget 展示和跳转页面路径。", breadcrumbRouterCode()) {
                    BreadcrumbRouterDemo(onPushMessage)
                },
                breadcrumbCard("external", "外部链接", "href 只用于交给平台 URI handler 打开的外部地址，应用内页面路径请使用 to。", breadcrumbExternalCode()) {
                    BreadcrumbExternalDemo(onPushMessage)
                },
                breadcrumbCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.breadcrumb 覆盖文字、分隔符和交互背景。", breadcrumbThemeCode()) {
                    BreadcrumbThemeDemo(onPushMessage)
                },
            )
        }
    }

    DocApiSection(
        title = "Breadcrumb Props",
        titleKey = breadcrumbApiSectionKey("breadcrumbProps"),
        rows = listOf(
            breadcrumbApiRow("breadcrumbProps", "items", "items", "List<NativeBreadcrumbItemSpec>", "-", "列表式数据入口；也可以使用 NativeBreadcrumb { item(...) } DSL。"),
            breadcrumbApiRow("breadcrumbProps", "separator", "separator", "String", "\"/\"", "全局分隔符，对应 Naive Breadcrumb 的 separator。"),
            breadcrumbApiRow("breadcrumbProps", "style", "style", "NativeBreadcrumbStyle", "NativeBreadcrumbStyle()", "按 root、item、link、separator 公开 part 和 active 状态解析局部 Modifier。"),
            breadcrumbApiRow("breadcrumbProps", "interactions", "interactions", "NativeBreadcrumbInteractions", "NativeBreadcrumbInteractions()", "按 item index 为链接和分隔符解析语义交互；路由或外链行为先执行。"),
            breadcrumbApiRow("breadcrumbProps", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
            breadcrumbApiRow("breadcrumbProps", "content", "content", "NativeBreadcrumbScope.() -> Unit", "-", "DSL 默认内容，用 item(...) 添加面包屑项。"),
        ),
    )

    DocApiSection(
        title = "BreadcrumbItem Props",
        titleKey = breadcrumbApiSectionKey("itemProps"),
        rows = listOf(
            breadcrumbApiRow("itemProps", "text", "text", "String?", "null", "字符串内容便利用法；复杂内容使用 content slot。"),
            breadcrumbApiRow("itemProps", "separator", "separator", "String?", "null", "当前项后方分隔符；未设置时使用 Breadcrumb.separator。"),
            breadcrumbApiRow("itemProps", "href", "href", "String?", "null", "外链兼容入口；点击后使用 LocalNativeExternalUriHandler，页面导航优先使用 to。"),
            breadcrumbApiRow("itemProps", "to", "to", "NativeRouteTarget?", "null", "Compose Router 路由目标；点击后调用 LocalNativeRouter 的 navigate / replace，优先级高于 href。"),
            breadcrumbApiRow("itemProps", "replace", "replace", "Boolean", "false", "与 to 一起使用，是否替换当前 history 记录。"),
            breadcrumbApiRow("itemProps", "clickable", "clickable", "Boolean", "true", "是否启用非最后项的手型和 hover/pressed 背景，对齐 Naive clickable。"),
            breadcrumbApiRow("itemProps", "showSeparator", "showSeparator", "Boolean", "true", "是否显示当前项分隔符；最后一项始终隐藏分隔符。"),
            breadcrumbApiRow("itemProps", "onClick", "onClick", "(() -> Unit)?", "null", "点击当前项时触发。"),
            breadcrumbApiRow("itemProps", "icon", "icon", "(@Composable () -> Unit)?", "null", "前置图标 slot，尺寸默认 18dp。"),
            breadcrumbApiRow("itemProps", "content", "content", "@Composable RowScope.() -> Unit", "null", "默认内容 slot；优先级高于 text。"),
            breadcrumbApiRow("itemProps", "separatorContent", "separatorContent", "@Composable () -> Unit", "null", "分隔符 slot；优先级高于 separator。"),
        ),
    )

    DocApiSection(
        title = "Slots / Events / Theme / Differences",
        titleKey = breadcrumbApiSectionKey("usage"),
        rows = listOf(
            breadcrumbApiRow("usage", "defaultSlot", "default", "NativeBreadcrumbScope.() -> Unit", "-", "Breadcrumb 默认 slot 用于声明 BreadcrumbItem。"),
            breadcrumbApiRow("usage", "itemSlot", "content", "@Composable RowScope.() -> Unit", "null", "BreadcrumbItem 默认内容 slot，适合放 Dropdown、RouterLink 或自定义组合。"),
            breadcrumbApiRow("usage", "separatorSlot", "separatorContent", "@Composable () -> Unit", "null", "BreadcrumbItem 分隔符 slot，优先于 separator 字符串。"),
            breadcrumbApiRow("usage", "tokens", "NativeComponentThemeOverrides.breadcrumb", "((NativeBreadcrumbTokens) -> NativeBreadcrumbTokens)?", "null", "可覆盖文字色、分隔符色、字号、active 字重、圆角、padding 和 hover/pressed 背景。"),
            breadcrumbApiRow("usage", "events", "onClick", "(() -> Unit)?", "null", "BreadcrumbItem 的点击事件，会先于 to / href 导航执行。"),
            breadcrumbApiRow("usage", "methods", "Methods", "-", "-", "Breadcrumb 没有命令式方法或 controller。"),
            breadcrumbApiRow("usage", "router", "Compose Router", "LocalNativeRouter", "-", "有 to 时根据 NativeRouter.isActive 设置 active 样式；没有 RouterProvider 时点击路由项不会跳转。"),
            breadcrumbApiRow("usage", "priority", "click priority", "onClick -> to -> href", "-", "点击时先触发 onClick；存在 to 且有 RouterProvider 时执行内部路由，否则才尝试 href 外链。"),
            breadcrumbApiRow("usage", "aria", "aria-current", "-", "-", "Naive 在浏览器里按 location 自动设置 aria-current；Compose Desktop 使用 NativeRouter 当前路由和最后一项样式表达当前位置。"),
        ),
    )
}

private fun breadcrumbCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = breadcrumbDemoTitleKey(id),
    descriptionKey = breadcrumbDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun BreadcrumbBasicDemo(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    val items = demoCrumbItems()
    NativeBreadcrumb {
        items.forEach { item ->
            item(
                text = item,
                icon = { BreadcrumbCashIcon() },
                onClick = { pushBreadcrumbMessage(onPushMessage, item) },
            )
        }
    }
}

@Composable
private fun BreadcrumbCustomDemo(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    val options1 = breadcrumbDropdownOptions(first = true)
    val options2 = breadcrumbDropdownOptions(first = false)
    NativeBreadcrumb {
        item(
            onClick = { pushBreadcrumbMessage(onPushMessage, "I'm ok") },
        ) {
            BreadcrumbDropdownTrigger(options1, onPushMessage)
        }
        item(
            onClick = { pushBreadcrumbMessage(onPushMessage, "I'm ok") },
        ) {
            BreadcrumbDropdownTrigger(options2, onPushMessage)
        }
    }
}

@Composable
private fun BreadcrumbSeparatorDemo(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    val items = demoCrumbItems()
    NativeBreadcrumb(separator = ">") {
        items.forEach { item ->
            item(
                text = item,
                icon = { BreadcrumbCashIcon() },
                onClick = { pushBreadcrumbMessage(onPushMessage, item) },
            )
        }
    }
}

@Composable
private fun BreadcrumbSeparatorPerItemDemo(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    val items = demoCrumbItems()
    NativeBreadcrumb {
        item(
            text = items[0],
            separator = ">",
            icon = { BreadcrumbCashIcon() },
            onClick = { pushBreadcrumbMessage(onPushMessage, items[0]) },
        )
        item(
            text = items[1],
            icon = { BreadcrumbCashIcon() },
            separatorContent = {
                Text("~")
            },
            onClick = { pushBreadcrumbMessage(onPushMessage, items[1]) },
        )
        item(
            text = items[2],
            icon = { BreadcrumbCashIcon() },
            onClick = { pushBreadcrumbMessage(onPushMessage, items[2]) },
        )
    }
}

@Composable
private fun BreadcrumbRouterDemo(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    val router = LocalNativeRouter.current
    val root = breadcrumbMessage("samples.routeRoot", "NativeUI")
    val general = breadcrumbMessage("samples.routeGeneral", "通用组件")
    val button = breadcrumbMessage("samples.routeButton", "按钮")
    val current = breadcrumbMessage("samples.routeCurrent", "面包屑")
    val routeLabel = breadcrumbMessage("samples.currentRoute", "当前路由")
    NativeSpace(horizontalSize = 10.dp, verticalSize = 10.dp) {
        NativeBreadcrumb {
            item(
                text = root,
                to = NativeRouteTarget.Name("overview"),
                icon = { DemoXIcon("ionicons5:HomeOutline", size = 18.dp, tint = LocalContentColor.current) },
                onClick = { pushBreadcrumbMessage(onPushMessage, "overview") },
            )
            item(
                text = general,
                to = NativeRouteTarget.Name("button"),
                icon = { DemoXIcon("ionicons5:AppsOutline", size = 18.dp, tint = LocalContentColor.current) },
                onClick = { pushBreadcrumbMessage(onPushMessage, "button") },
            )
            item(
                text = current,
                to = NativeRouteTarget.Name("breadcrumb"),
                icon = { BreadcrumbCashIcon() },
                onClick = { pushBreadcrumbMessage(onPushMessage, "breadcrumb") },
            )
        }
        Text(
            text = "$routeLabel: ${router?.currentRoute?.path ?: "/"}",
            color = NativeThemeDefaults.palette.textMuted,
        )
        NativeButton(
            text = button,
            size = NativeSize.Small,
            level = NativeButtonLevel.Secondary,
        ) {
            router?.navigate(NativeRouteTarget.Name("button"))
            pushBreadcrumbMessage(onPushMessage, "button")
        }
    }
}

@Composable
private fun BreadcrumbExternalDemo(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    val docs = breadcrumbMessage("samples.externalDocs", "文档")
    val website = breadcrumbMessage("samples.externalWebsite", "Naive UI")
    val current = breadcrumbMessage("samples.externalCurrent", "Breadcrumb")
    NativeBreadcrumb {
        item(
            text = docs,
            to = NativeRouteTarget.Name("overview"),
            icon = { DemoXIcon("ionicons5:BookOutline", size = 18.dp, tint = LocalContentColor.current) },
            onClick = { pushBreadcrumbMessage(onPushMessage, "overview") },
        )
        item(
            text = website,
            href = "https://www.naiveui.com/",
            icon = { DemoXIcon("ionicons5:OpenOutline", size = 18.dp, tint = LocalContentColor.current) },
            onClick = { pushBreadcrumbMessage(onPushMessage, "external") },
        )
        item(
            text = current,
            icon = { BreadcrumbCashIcon() },
        )
    }
}

@Composable
private fun BreadcrumbThemeDemo(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    val palette = NativeThemeDefaults.palette
    val themeHome = breadcrumbMessage("samples.themeHome", "控制台")
    val themeMiddle = breadcrumbMessage("samples.themeMiddle", "工作台")
    val themeCurrent = breadcrumbMessage("samples.themeCurrent", "面包屑")
    val action = breadcrumbMessage("samples.action", "当前页面")
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    breadcrumb = { tokens ->
                        tokens.copy(
                            itemTextColor = Color(0xFF0F766E),
                            itemTextColorHover = Color(0xFF14B8A6),
                            itemTextColorPressed = Color(0xFF0D9488),
                            itemTextColorActive = palette.text,
                            separatorColor = Color(0xFF94A3B8),
                            itemColorHover = Color(0xFFCCFBF1),
                            itemColorPressed = Color(0xFF99F6E4),
                            itemBorderRadius = 6.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeSpace(horizontalSize = 10.dp, verticalSize = 10.dp) {
            NativeBreadcrumb(separator = ">") {
                item(
                    text = themeHome,
                    to = NativeRouteTarget.Name("overview"),
                    icon = { BreadcrumbCashIcon() },
                )
                item(
                    text = themeMiddle,
                    icon = { BreadcrumbCashIcon() },
                    to = NativeRouteTarget.Name("button"),
                    onClick = { pushBreadcrumbMessage(onPushMessage, "theme") },
                )
                item(
                    text = themeCurrent,
                    icon = { BreadcrumbCashIcon() },
                )
            }
            NativeButton(
                text = action,
                size = NativeSize.Small,
                type = NativeButtonType.Primary,
                level = NativeButtonLevel.Secondary,
            ) {}
        }
    }
}

@Composable
private fun RowScope.BreadcrumbDropdownTrigger(
    options: List<NativeDropdownOption>,
    onPushMessage: ((NativeMessageItem) -> Unit)?,
) {
    NativeDropdown(
        options = options,
        trigger = NativeDropdownTrigger.Hover,
        placement = NativeDropdownPlacement.BottomStart,
        onSelect = { key, _ -> pushBreadcrumbMessage(onPushMessage, key.toString()) },
    ) {
        Text(
            text = "I'm ok",
            color = LocalContentColor.current,
        )
    }
}

@Composable
private fun BreadcrumbCashIcon() {
    DemoXIcon("ionicons5:CashOutline", size = 18.dp, tint = LocalContentColor.current)
}

@Composable
private fun demoCrumbItems(): List<String> {
    return listOf(
        breadcrumbMessage("samples.home", "北京总行"),
        breadcrumbMessage("samples.account", "天津分行"),
        breadcrumbMessage("samples.category", "平山道支行"),
    )
}

@Composable
private fun breadcrumbDropdownOptions(first: Boolean): List<NativeDropdownOption> {
    val david = breadcrumbMessage("samples.davidTao", "David Tao")
    val black = breadcrumbMessage("samples.blackTangerine", "黑色柳丁")
    val town = breadcrumbMessage("samples.townGirl", "小镇姑娘")
    val ordinary = breadcrumbMessage("samples.ordinaryFriends", "普通朋友")
    return remember(first, david, black, town, ordinary) {
        if (first) {
            listOf(
                NativeDropdownOption(key = "David Tao", label = david),
                NativeDropdownOption(key = "黑色柳丁", label = black),
            )
        } else {
            listOf(
                NativeDropdownOption(key = "小镇姑娘", label = town),
                NativeDropdownOption(key = "普通朋友", label = ordinary),
            )
        }
    }
}

private fun pushBreadcrumbMessage(onPushMessage: ((NativeMessageItem) -> Unit)?, value: String) {
    onPushMessage?.invoke(NativeMessageItem(content = "[breadcrumb] $value", type = NativeMessageType.Info))
}

private fun breadcrumbBasicCode(): String = """
    NativeBreadcrumb {
        item("北京总行", icon = { DemoXIcon("ionicons5:CashOutline") })
        item("天津分行", icon = { DemoXIcon("ionicons5:CashOutline") })
        item("平山道支行", icon = { DemoXIcon("ionicons5:CashOutline") })
    }
""".trimIndent()

private fun breadcrumbCustomCode(): String = """
    val options1 = listOf(
        NativeDropdownOption("david-tao", "David Tao"),
        NativeDropdownOption("black-tangerine", "黑色柳丁")
    )
    val options2 = listOf(
        NativeDropdownOption("town-girl", "小镇姑娘"),
        NativeDropdownOption("ordinary-friends", "普通朋友")
    )

    NativeBreadcrumb {
        item {
            NativeDropdown(options = options1) {
                Text("I'm ok")
            }
        }
        item {
            NativeDropdown(options = options2) {
                Text("I'm ok")
            }
        }
    }
""".trimIndent()

private fun breadcrumbSeparatorCode(): String = """
    NativeBreadcrumb(separator = ">") {
        item("北京总行", icon = { DemoXIcon("ionicons5:CashOutline") })
        item("天津分行", icon = { DemoXIcon("ionicons5:CashOutline") })
        item("平山道支行", icon = { DemoXIcon("ionicons5:CashOutline") })
    }
""".trimIndent()

private fun breadcrumbSeparatorPerItemCode(): String = """
    NativeBreadcrumb {
        item("北京总行", separator = ">", icon = { DemoXIcon("ionicons5:CashOutline") })
        item(
            text = "天津分行",
            icon = { DemoXIcon("ionicons5:CashOutline") },
            separatorContent = { Text("~") }
        )
        item("平山道支行", icon = { DemoXIcon("ionicons5:CashOutline") })
    }
""".trimIndent()

private fun breadcrumbRouterCode(): String = """
    // 页面路径使用 Compose Router 表达，不依赖浏览器地址栏。
    val routes = remember {
        listOf(
            NativeRoute("/", name = "overview"),
            NativeRoute("/components/button", name = "button"),
            NativeRoute("/components/breadcrumb", name = "breadcrumb")
        )
    }
    val router = rememberNativeRouter(
        routes = routes,
        initialRoute = NativeRouteTarget.Name("breadcrumb")
    )

    NativeRouterProvider(router) {
        NativeBreadcrumb {
            item("NativeUI", to = NativeRouteTarget.Name("overview"))
            item("通用组件", to = NativeRouteTarget.Name("button"))
            item("面包屑", to = NativeRouteTarget.Name("breadcrumb"))
        }

        NativeButton(text = "按钮", size = NativeSize.Small) {
            router.navigate(NativeRouteTarget.Name("button"))
        }
    }
""".trimIndent()

private fun breadcrumbExternalCode(): String = """
    NativeBreadcrumb {
        item("文档", to = NativeRouteTarget.Name("overview"))
        // 外部地址用 href，组件会交给 LocalNativeExternalUriHandler 处理。
        item("Naive UI", href = "https://www.naiveui.com/")
        item("Breadcrumb")
    }
""".trimIndent()

private fun breadcrumbThemeCode(): String = """
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    breadcrumb = { tokens ->
                        tokens.copy(
                            itemTextColor = Color(0xFF0F766E),
                            itemTextColorHover = Color(0xFF14B8A6),
                            separatorColor = Color(0xFF94A3B8),
                            itemBorderRadius = 6.dp
                        )
                    }
                )
            )
        )
    ) {
        NativeBreadcrumb(separator = ">") {
            item("控制台", to = NativeRouteTarget.Name("overview"))
            item("工作台", to = NativeRouteTarget.Name("button"))
            item("面包屑")
        }
    }
""".trimIndent()

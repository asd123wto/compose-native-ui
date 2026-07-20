package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeComponentThemeOverrides
import xyz.labmem.compose.nativeui.theme.NativeConfig
import xyz.labmem.compose.nativeui.theme.NativeConfigProvider
import xyz.labmem.compose.nativeui.theme.NativeThemeOverrides

private fun thingDemoTitleKey(id: String): String = "demo.thing.demos.$id.title"

private fun thingDemoDescriptionKey(id: String): String = "demo.thing.demos.$id.description"

private fun thingApiSectionKey(id: String): String = "demo.thing.apiSections.$id"

private fun thingApiRow(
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
    descriptionKey = "demo.thing.api.$section.$key",
)

@Composable
fun ThingPageAdvanced() {
    DocPageHeader(
        title = "东西 Thing",
        subtitle = "当你想要描述一个东西，使用 Thing。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                thingCard("basic", "基础用法", "Thing 提供了很多 slot 来定制。", thingBasicCode()) {
                    ThingBasicDemo(contentIndented = false)
                },
                thingCard("indent", "内容缩进", "内容可以缩进到头像旁边。", thingIndentCode()) {
                    ThingBasicDemo(contentIndented = true)
                },
                thingCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.thing 覆盖文字、标题和间距。", thingThemeCode()) {
                    ThingThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Thing Props",
        titleKey = thingApiSectionKey("props"),
        rows = listOf(
            thingApiRow("props", "contentIndented", "contentIndented", "Boolean", "false", "是否启用内容缩进；开启后 avatar 位于根布局左侧，header、description、content、footer 和 action 在右侧。"),
            thingApiRow("props", "title", "title", "String?", "null", "标题文本；也可以使用 header slot 自定义。"),
            thingApiRow("props", "titleExtra", "titleExtra", "String?", "null", "标题右侧附加信息；也可以使用 headerExtra slot 自定义。"),
            thingApiRow("props", "description", "description", "String?", "null", "描述文本；也可以使用 descriptionContent slot 自定义。"),
            thingApiRow("props", "content", "content", "String?", "null", "内容文本；也可以使用 defaultContent slot 自定义。"),
            thingApiRow("props", "descriptionModifier", "descriptionModifier", "Modifier", "Modifier", "描述区域修饰符，对应 description-style / description-class 的 Compose 表达。"),
            thingApiRow("props", "contentModifier", "contentModifier", "Modifier", "Modifier", "内容区域修饰符，对应 content-style / content-class 的 Compose 表达。"),
            thingApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ) + customizationApiRows("style", "NativeThingStyle", "NativeThingInteractions"),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = thingApiSectionKey("usage"),
        rows = listOf(
            thingApiRow("usage", "avatar", "avatar", "@Composable BoxScope.() -> Unit", "null", "头像区域 slot，通常放 NativeAvatar 或图标。"),
            thingApiRow("usage", "header", "header", "@Composable BoxScope.() -> Unit", "null", "头部标题 slot；优先级高于 title。"),
            thingApiRow("usage", "headerExtra", "headerExtra", "@Composable BoxScope.() -> Unit", "null", "头部附加区域 slot；优先级高于 titleExtra。"),
            thingApiRow("usage", "descriptionContent", "descriptionContent", "@Composable BoxScope.() -> Unit", "null", "描述区域 slot；优先级高于 description。"),
            thingApiRow("usage", "defaultContent", "defaultContent", "@Composable ColumnScope.() -> Unit", "null", "内容区域 slot；优先级高于 content。"),
            thingApiRow("usage", "footer", "footer", "@Composable ColumnScope.() -> Unit", "null", "尾部区域 slot。"),
            thingApiRow("usage", "action", "action", "@Composable ColumnScope.() -> Unit", "null", "操作区域 slot。"),
            thingApiRow("usage", "tokens", "NativeComponentThemeOverrides.thing", "((NativeThingTokens) -> NativeThingTokens)?", "null", "可覆盖标题色、正文色、字号、标题字重和各区域间距。"),
            thingApiRow("usage", "dom", "contentClass / contentStyle / descriptionClass / descriptionStyle", "-", "-", "这些是 Naive 的 DOM class/style 能力；Compose 侧使用 descriptionModifier、contentModifier、slot 和主题 token 表达。"),
            thingApiRow("usage", "methods", "Methods", "-", "-", "Thing 没有 controller 或命令式方法。"),
        ),
    )
}

private fun thingCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = thingDemoTitleKey(id),
    descriptionKey = thingDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun ThingBasicDemo(contentIndented: Boolean) {
    var showAvatar by remember(contentIndented) { mutableStateOf(true) }
    var showHeader by remember(contentIndented) { mutableStateOf(true) }
    var showHeaderExtra by remember(contentIndented) { mutableStateOf(true) }
    var showDescription by remember(contentIndented) { mutableStateOf(true) }
    var showFooter by remember(contentIndented) { mutableStateOf(true) }
    var showAction by remember(contentIndented) { mutableStateOf(true) }

    ThingToggleGrid(
        avatar = showAvatar,
        onAvatarChange = { showAvatar = it },
        header = showHeader,
        onHeaderChange = { showHeader = it },
        headerExtra = showHeaderExtra,
        onHeaderExtraChange = { showHeaderExtra = it },
        description = showDescription,
        onDescriptionChange = { showDescription = it },
        footer = showFooter,
        onFooterChange = { showFooter = it },
        action = showAction,
        onActionChange = { showAction = it },
    )
    NativeDivider()
    MoneyThing(
        contentIndented = contentIndented,
        showAvatar = showAvatar,
        showHeader = showHeader,
        showHeaderExtra = showHeaderExtra,
        showDescription = showDescription,
        showFooter = showFooter,
        showAction = showAction,
    )
}

@Composable
private fun ThingToggleGrid(
    avatar: Boolean,
    onAvatarChange: (Boolean) -> Unit,
    header: Boolean,
    onHeaderChange: (Boolean) -> Unit,
    headerExtra: Boolean,
    onHeaderExtraChange: (Boolean) -> Unit,
    description: Boolean,
    onDescriptionChange: (Boolean) -> Unit,
    footer: Boolean,
    onFooterChange: (Boolean) -> Unit,
    action: Boolean,
    onActionChange: (Boolean) -> Unit,
) {
    NativeSpace(vertical = true, size = 8.dp, stretchCrossAxis = true) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            NativeCheckbox(modifier = Modifier.weight(1f), checked = avatar, onCheckedChange = onAvatarChange, label = "头像")
            NativeCheckbox(modifier = Modifier.weight(1f), checked = action, onCheckedChange = onActionChange, label = "操作")
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            NativeCheckbox(modifier = Modifier.weight(1f), checked = header, onCheckedChange = onHeaderChange, label = "标题")
            NativeCheckbox(modifier = Modifier.weight(1f), checked = headerExtra, onCheckedChange = onHeaderExtraChange, label = "标题附加信息")
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            NativeCheckbox(modifier = Modifier.weight(1f), checked = description, onCheckedChange = onDescriptionChange, label = "描述")
            NativeCheckbox(modifier = Modifier.weight(1f), checked = footer, onCheckedChange = onFooterChange, label = "底部")
        }
    }
}

@Composable
private fun MoneyThing(
    contentIndented: Boolean,
    showAvatar: Boolean,
    showHeader: Boolean,
    showHeaderExtra: Boolean,
    showDescription: Boolean,
    showFooter: Boolean,
    showAction: Boolean,
) {
    NativeThing(
        contentIndented = contentIndented,
        avatar = if (showAvatar) {
            {
                NativeAvatar(round = true) {
                    DemoXIcon("ionicons5:CashOutline", size = 20.dp)
                }
            }
        } else {
            null
        },
        header = if (showHeader) {
            { Text("货币") }
        } else {
            null
        },
        headerExtra = if (showHeaderExtra) {
            {
                NativeButton(
                    text = "",
                    circle = true,
                    size = NativeSize.Small,
                    icon = { DemoXIcon("ionicons5:CashOutline", size = 18.dp) },
                ) {}
            }
        } else {
            null
        },
        descriptionContent = if (showDescription) {
            { Text("描述") }
        } else {
            null
        },
        footer = if (showFooter) {
            { Text("尾部") }
        } else {
            null
        },
        action = if (showAction) {
            {
                NativeSpace(align = NativeSpaceAlign.Center) {
                    NativeButton(text = "1 块钱", size = NativeSize.Small, icon = { DemoXIcon("ionicons5:CashOutline", size = 16.dp) }) {}
                    NativeButton(text = "10 块钱", size = NativeSize.Small, icon = { DemoXIcon("ionicons5:CashOutline", size = 16.dp) }) {}
                    NativeButton(text = "100 块钱", size = NativeSize.Small, icon = { DemoXIcon("ionicons5:CashOutline", size = 16.dp) }) {}
                }
            }
        } else {
            null
        },
    ) {
        Text("货币是为了提高交易效率而用于交换的中介商品。货币有多种形式，如贝壳粮食等自然物、金属纸张等加工品、银行卡信用卡等磁条卡、移动支付加密货币等 APP。")
    }
}

@Composable
private fun ThingThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    thing = { tokens ->
                        tokens.copy(
                            titleTextColor = Color(0xFF2F9E44),
                            textColor = Color(0xFF5F6B62),
                            titleFontWeight = 700,
                            sectionMarginTop = 10.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeThing(
            title = "可配置的东西",
            titleExtra = "extra",
            description = "通过 token 控制标题、正文和间距。",
            footer = { Text("footer") },
            action = {
                NativeButton(
                    text = "查看",
                    type = NativeButtonType.Primary,
                    level = NativeButtonLevel.Tertiary,
                    size = NativeSize.Small,
                ) {}
            },
        ) {
            Text("Thing 本身只负责信息结构，不绑定具体业务交互。")
        }
    }
}

private fun thingBasicCode(): String = """
    var avatar by remember { mutableStateOf(true) }
    var header by remember { mutableStateOf(true) }
    var headerExtra by remember { mutableStateOf(true) }
    var description by remember { mutableStateOf(true) }
    var footer by remember { mutableStateOf(true) }
    var action by remember { mutableStateOf(true) }

    NativeThing(
        avatar = if (avatar) {
            { NativeAvatar(round = true) { DemoXIcon("ionicons5:CashOutline") } }
        } else null,
        header = if (header) { { Text("货币") } } else null,
        headerExtra = if (headerExtra) {
            { NativeButton(text = "", circle = true, size = NativeSize.Small, icon = { DemoXIcon("ionicons5:CashOutline") }) {} }
        } else null,
        descriptionContent = if (description) { { Text("描述") } } else null,
        footer = if (footer) { { Text("尾部") } } else null,
        action = if (action) {
            {
                NativeSpace {
                    NativeButton(text = "1 块钱", size = NativeSize.Small) {}
                    NativeButton(text = "10 块钱", size = NativeSize.Small) {}
                    NativeButton(text = "100 块钱", size = NativeSize.Small) {}
                }
            }
        } else null
    ) {
        Text("货币是为了提高交易效率而用于交换的中介商品。")
    }
""".trimIndent()

private fun thingIndentCode(): String = """
    NativeThing(
        contentIndented = true,
        avatar = { NativeAvatar(round = true) { DemoXIcon("ionicons5:CashOutline") } },
        header = { Text("货币") },
        headerExtra = {
            NativeButton(text = "", circle = true, size = NativeSize.Small, icon = { DemoXIcon("ionicons5:CashOutline") }) {}
        },
        descriptionContent = { Text("描述") },
        footer = { Text("尾部") },
        action = {
            NativeSpace {
                NativeButton(text = "1 块钱", size = NativeSize.Small) {}
                NativeButton(text = "10 块钱", size = NativeSize.Small) {}
                NativeButton(text = "100 块钱", size = NativeSize.Small) {}
            }
        }
    ) {
        Text("货币是为了提高交易效率而用于交换的中介商品。")
    }
""".trimIndent()

private fun thingThemeCode(): String = """
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    thing = { tokens ->
                        tokens.copy(
                            titleTextColor = Color(0xFF2F9E44),
                            textColor = Color(0xFF5F6B62),
                            titleFontWeight = 700,
                            sectionMarginTop = 10.dp
                        )
                    }
                )
            )
        )
    ) {
        NativeThing(
            title = "可配置的东西",
            titleExtra = "extra",
            description = "通过 token 控制标题、正文和间距。"
        ) {
            Text("Thing 本身只负责信息结构，不绑定具体业务交互。")
        }
    }
""".trimIndent()

package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*

private fun collapseDemoTitleKey(id: String): String = "demo.collapse.demos.$id.title"

private fun collapseDemoDescriptionKey(id: String): String = "demo.collapse.demos.$id.description"

private fun collapseApiSectionKey(id: String): String = "demo.collapse.apiSections.$id"

private fun collapseApiRow(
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
    descriptionKey = "demo.collapse.api.$section.$key",
)

@Composable
fun CollapsePageAdvanced(onPushMessage: (NativeMessageItem) -> Unit) {
    DocPageHeader(
        title = "折叠面板 Collapse",
        subtitle = "可以折叠或展开一组内容区域。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                collapseCard("basic", "基础", "最基础的折叠面板。", collapseBasicCode()) {
                    CollapseBasicDemo()
                },
                collapseCard("arrowPlacement", "箭头位置", "使用 arrowPlacement 调整箭头在标题左侧或右侧。", collapseArrowPlacementCode()) {
                    CollapseArrowPlacementDemo()
                },
                collapseCard("accordion", "手风琴", "accordion 模式同一时间只展开一个面板。", collapseAccordionCode()) {
                    CollapseAccordionDemo()
                },
                collapseCard("nested", "嵌套", "Collapse 可以嵌套使用。", collapseNestedCode()) {
                    CollapseNestedDemo()
                },
                collapseCard("displayDirective", "显示指令", "displayDirective = Show 会保留内容实例，仅切换显示状态。", collapseDisplayDirectiveCode()) {
                    CollapseDisplayDirectiveDemo()
                },
                collapseCard("itemHeaderClick", "点击标题", "点击标题时通过 onItemHeaderClick 获得 name 与 expanded。", collapseItemHeaderClickCode()) {
                    CollapseItemHeaderClickDemo(onPushMessage)
                },
                collapseCard("customizeIcon", "自定义图标", "可以全局或按 item 自定义箭头和头部额外内容。", collapseCustomizeIconCode()) {
                    CollapseCustomizeIconDemo()
                },
                collapseCard("defaultExpanded", "默认展开", "使用 defaultExpandedNames 设置非受控初始展开项。", collapseDefaultExpandedCode()) {
                    CollapseDefaultExpandedDemo()
                },
                collapseCard("headerExtra", "额外信息", "使用 headerExtra 在右侧渲染附加内容。", collapseHeaderExtraCode()) {
                    CollapseHeaderExtraDemo()
                },
                collapseCard("disabled", "禁用", "禁用的 item 不响应展开/收起。", collapseDisabledCode()) {
                    CollapseDisabledDemo()
                },
                collapseCard("triggerAreas", "触发展开的区域", "通过 triggerAreas 控制 main / extra / arrow 哪些区域可触发展开。", collapseTriggerAreasCode()) {
                    CollapseTriggerAreasDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Collapse Props",
        titleKey = collapseApiSectionKey("props"),
        rows = listOf(
            collapseApiRow("props", "items", "items", "List<NativeCollapseItem>", "-", "推荐的数据驱动入口，每个 item 描述标题、内容和 slots。"),
            collapseApiRow("props", "expandedNames", "expandedNames", "List<Any>?", "null", "受控展开项。accordion 模式下通常传入 0 或 1 个 name。"),
            collapseApiRow("props", "defaultExpandedNames", "defaultExpandedNames", "List<Any>", "emptyList()", "非受控模式下的初始展开项。"),
            collapseApiRow("props", "accordion", "accordion", "Boolean", "false", "是否只允许同时展开一个面板。"),
            collapseApiRow("props", "arrowPlacement", "arrowPlacement", "NativeCollapseArrowPlacement", "Left", "箭头位置，Left / Right。"),
            collapseApiRow("props", "displayDirective", "displayDirective", "NativeCollapseDisplayDirective", "If", "If 折叠后卸载内容；Show 保留内容实例。"),
            collapseApiRow("props", "triggerAreas", "triggerAreas", "Set<NativeCollapseTriggerArea>", "Main, Extra, Arrow", "允许触发展开的区域。"),
            collapseApiRow("props", "style", "style", "NativeCollapseStyle", "NativeCollapseStyle()", "按 root、item、header、arrow、headerExtra、content 公开 part 解析局部 Modifier。"),
            collapseApiRow("props", "interactions", "interactions", "NativeCollapseInteractions", "NativeCollapseInteractions()", "按 item name 为折叠项各 part 解析语义交互；展开更新先执行。"),
            collapseApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ),
        eventRows = listOf(
            collapseApiRow("events", "onUpdateExpandedNames", "onUpdateExpandedNames", "(List<Any>) -> Unit", "null", "展开项变化时触发。"),
            collapseApiRow("events", "onItemHeaderClick", "onItemHeaderClick", "(NativeCollapseHeaderClickInfo) -> Unit", "null", "点击可触发区域并切换后触发。"),
        ),
    )

    DocApiSection(
        title = "CollapseItem / Slots / Theme",
        titleKey = collapseApiSectionKey("usage"),
        rows = listOf(
            collapseApiRow("usage", "itemName", "NativeCollapseItem.name", "Any", "-", "面板唯一名称，对应 Naive 的 name。"),
            collapseApiRow("usage", "itemTitle", "NativeCollapseItem.title", "String?", "null", "字符串标题。需要自定义时使用 header slot。"),
            collapseApiRow("usage", "itemDisabled", "NativeCollapseItem.disabled", "Boolean", "false", "是否禁用该面板。"),
            collapseApiRow("usage", "itemDisplayDirective", "NativeCollapseItem.displayDirective", "NativeCollapseDisplayDirective?", "null", "单项覆盖外层 displayDirective。"),
            collapseApiRow("usage", "slots", "header / headerExtra / arrow / content", "@Composable", "null", "支持全局 slot 和 item 局部 slot，局部 slot 优先；slot scope 提供 name、expanded、collapsed 和 disabled。"),
            collapseApiRow("usage", "dsl", "NativeCollapse { item(...) }", "DSL", "-", "便利用法，适合直接在 Compose 中声明面板。"),
            collapseApiRow("usage", "tokens", "NativeComponentThemeOverrides.collapse", "((NativeCollapseTokens) -> NativeCollapseTokens)?", "null", "可覆盖文字、分隔线、箭头、间距和字号 token。"),
            collapseApiRow("usage", "composeDifference", "Compose difference", "-", "-", "Compose 没有 DOM MouseEvent/class/style；事件信息保留 name 与 expanded。"),
        ),
    )
}

private fun collapseCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = collapseDemoTitleKey(id),
    descriptionKey = collapseDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun CollapseBasicDemo() {
    NativeCollapse(items = medalItems())
}

@Composable
private fun CollapseArrowPlacementDemo() {
    NativeCollapse(
        items = medalItems(),
        arrowPlacement = NativeCollapseArrowPlacement.Right,
    )
}

@Composable
private fun CollapseAccordionDemo() {
    NativeCollapse(
        items = listOf(
            collapseTextItem("1", "动态类型", "Python"),
            collapseTextItem("2", "静态类型", "Java"),
        ),
        defaultExpandedNames = listOf("1"),
        accordion = true,
    )
}

@Composable
private fun CollapseNestedDemo() {
    NativeCollapse(
        items = listOf(
            NativeCollapseItem(
                name = "1",
                title = "绿灯",
            ) {
                NativeCollapse(
                    items = listOf(
                        collapseTextItem("1", "常亮", "通过"),
                        collapseTextItem("2", "闪烁", "快速通过"),
                    ),
                )
            },
            collapseTextItem("2", "红灯", "停"),
        ),
    )
}

@Composable
private fun CollapseDisplayDirectiveDemo() {
    NativeCollapse(
        displayDirective = NativeCollapseDisplayDirective.Show,
        items = listOf(
            NativeCollapseItem(
                name = "1",
                title = "绿灯",
            ) {
                NativeCollapse(
                    items = listOf(
                        collapseTextItem("1", "常亮", "通过"),
                        collapseTextItem("2", "闪烁", "快速通过"),
                    ),
                )
            },
            collapseTextItem("2", "红灯", "停"),
        ),
    )
}

@Composable
private fun CollapseItemHeaderClickDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    NativeCollapse(
        onItemHeaderClick = { info ->
            onPushMessage(
                NativeMessageItem(
                    content = "Name: ${info.name}, Expanded: ${info.expanded}",
                    type = NativeMessageType.Info,
                ),
            )
        },
        items = listOf(
            NativeCollapseItem(name = "1", header = { Text("青铜") }) { Text("可以") },
            NativeCollapseItem(name = "2", header = { Text("白银") }) { Text("很好") },
            NativeCollapseItem(name = "3", header = { Text("黄金") }) { Text("真棒") },
        ),
    )
}

@Composable
private fun CollapseCustomizeIconDemo() {
    NativeCollapse(
        arrow = {
            DemoXIcon("ionicons5:CashOutline", size = 18.dp)
        },
        headerExtra = {
            DemoXIcon("ionicons5:CashOutline", size = 18.dp)
        },
        items = medalItems(),
    )
}

@Composable
private fun CollapseDefaultExpandedDemo() {
    NativeCollapse(
        defaultExpandedNames = listOf("2", "3"),
        items = listOf(
            NativeCollapseItem(
                name = "1",
                title = "绿灯",
            ) {
                NativeCollapse(
                    defaultExpandedNames = listOf("2"),
                    items = listOf(
                        collapseTextItem("1", "常亮", "通过"),
                        collapseTextItem("2", "闪烁", "快速通过"),
                    ),
                )
            },
            collapseTextItem("2", "红灯", "停"),
            collapseTextItem("3", "黄灯", "注意"),
        ),
    )
}

@Composable
private fun CollapseHeaderExtraDemo() {
    NativeCollapse(
        items = listOf(
            NativeCollapseItem(
                name = "1",
                title = "张三",
                headerExtra = { Text("本周工作日工作时长：58 小时") },
            ) {
                Text("一周小结：行动是打破平庸最好的回击")
            },
            NativeCollapseItem(
                name = "2",
                title = "李四",
                headerExtra = { Text("本周工作日工作时长：62 小时") },
            ) {
                Text("一周小结：勤奋是获取成功的唯一捷径")
            },
            NativeCollapseItem(
                name = "3",
                header = { NativeText(text = "王五", type = NativeTypographyType.Error) },
                headerExtra = { NativeText(text = "本周工作日工作时长：45 小时", type = NativeTypographyType.Error) },
            ) {
                NativeText(text = "一周小结：生产队的驴都不敢这么休息，建议优化", type = NativeTypographyType.Error)
            },
        ),
    )
}

@Composable
private fun CollapseDisabledDemo() {
    NativeCollapse(
        items = listOf(
            collapseTextItem("1", "青铜", "可以"),
            collapseTextItem("2", "白银", "很好", disabled = true),
            collapseTextItem("3", "黄金", "真棒"),
        ),
    )
}

@Composable
private fun CollapseTriggerAreasDemo() {
    var main by remember { mutableStateOf(true) }
    var extra by remember { mutableStateOf(true) }
    var arrow by remember { mutableStateOf(true) }
    val areas = buildSet {
        if (main) add(NativeCollapseTriggerArea.Main)
        if (extra) add(NativeCollapseTriggerArea.Extra)
        if (arrow) add(NativeCollapseTriggerArea.Arrow)
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        NativeSpace {
            NativeTag(checkable = true, checked = main, onUpdateChecked = { main = it }) { NativeTagText("main") }
            NativeTag(checkable = true, checked = extra, onUpdateChecked = { extra = it }) { NativeTagText("extra") }
            NativeTag(checkable = true, checked = arrow, onUpdateChecked = { arrow = it }) { NativeTagText("arrow") }
        }
        NativeCollapse(
            triggerAreas = areas,
            items = medalItems(headerExtra = true),
        )
    }
}

private fun medalItems(headerExtra: Boolean = false): List<NativeCollapseItem> {
    return listOf(
        collapseTextItem("1", "青铜", "可以", headerExtra = headerExtra),
        collapseTextItem("2", "白银", "很好", headerExtra = headerExtra),
        collapseTextItem("3", "黄金", "真棒", headerExtra = headerExtra),
    )
}

private fun collapseTextItem(
    name: String,
    title: String,
    text: String,
    disabled: Boolean = false,
    headerExtra: Boolean = false,
): NativeCollapseItem = NativeCollapseItem(
    name = name,
    title = title,
    disabled = disabled,
    headerExtra = if (headerExtra) {
        { Text("Extra") }
    } else {
        null
    },
) {
    Text(text)
}

private fun collapseBasicCode(): String = """
    NativeCollapse(
        items = listOf(
            NativeCollapseItem(name = "1", title = "青铜") { Text("可以") },
            NativeCollapseItem(name = "2", title = "白银") { Text("很好") },
            NativeCollapseItem(name = "3", title = "黄金") { Text("真棒") }
        )
    )
""".trimIndent()

private fun collapseArrowPlacementCode(): String = """
    NativeCollapse(
        arrowPlacement = NativeCollapseArrowPlacement.Right,
        items = medalItems()
    )
""".trimIndent()

private fun collapseAccordionCode(): String = """
    NativeCollapse(
        defaultExpandedNames = listOf("1"),
        accordion = true,
        items = listOf(
            NativeCollapseItem(name = "1", title = "动态类型") { Text("Python") },
            NativeCollapseItem(name = "2", title = "静态类型") { Text("Java") }
        )
    )
""".trimIndent()

private fun collapseNestedCode(): String = """
    NativeCollapse(
        items = listOf(
            NativeCollapseItem(name = "1", title = "绿灯") {
                NativeCollapse(items = listOf(
                    NativeCollapseItem(name = "1", title = "常亮") { Text("通过") },
                    NativeCollapseItem(name = "2", title = "闪烁") { Text("快速通过") }
                ))
            },
            NativeCollapseItem(name = "2", title = "红灯") { Text("停") }
        )
    )
""".trimIndent()

private fun collapseDisplayDirectiveCode(): String = """
    NativeCollapse(
        displayDirective = NativeCollapseDisplayDirective.Show,
        items = listOf(
            NativeCollapseItem(name = "1", title = "绿灯") { Text("通过") },
            NativeCollapseItem(name = "2", title = "红灯") { Text("停") }
        )
    )
""".trimIndent()

private fun collapseItemHeaderClickCode(): String = """
    NativeCollapse(
        onItemHeaderClick = { info ->
            messageHost.info("Name: ${'$'}{info.name}, Expanded: ${'$'}{info.expanded}")
        },
        items = listOf(
            NativeCollapseItem(name = "1", header = { Text("青铜") }) { Text("可以") }
        )
    )
""".trimIndent()

private fun collapseCustomizeIconCode(): String = """
    NativeCollapse(
        arrow = { DemoXIcon("ionicons5:CashOutline", size = 18.dp) },
        headerExtra = { DemoXIcon("ionicons5:CashOutline", size = 18.dp) },
        items = medalItems()
    )
""".trimIndent()

private fun collapseDefaultExpandedCode(): String = """
    NativeCollapse(
        defaultExpandedNames = listOf("2", "3"),
        items = listOf(
            NativeCollapseItem(name = "1", title = "绿灯") { Text("通过") },
            NativeCollapseItem(name = "2", title = "红灯") { Text("停") },
            NativeCollapseItem(name = "3", title = "黄灯") { Text("注意") }
        )
    )
""".trimIndent()

private fun collapseHeaderExtraCode(): String = """
    NativeCollapse(
        items = listOf(
            NativeCollapseItem(
                name = "1",
                title = "张三",
                headerExtra = { Text("本周工作日工作时长：58 小时") }
            ) {
                Text("一周小结：行动是打破平庸最好的回击")
            }
        )
    )
""".trimIndent()

private fun collapseDisabledCode(): String = """
    NativeCollapse(
        items = listOf(
            NativeCollapseItem(name = "1", title = "青铜") { Text("可以") },
            NativeCollapseItem(name = "2", title = "白银", disabled = true) { Text("很好") },
            NativeCollapseItem(name = "3", title = "黄金") { Text("真棒") }
        )
    )
""".trimIndent()

private fun collapseTriggerAreasCode(): String = """
    val triggerAreas = setOf(NativeCollapseTriggerArea.Main, NativeCollapseTriggerArea.Arrow)

    NativeCollapse(
        triggerAreas = triggerAreas,
        items = medalItems(headerExtra = true)
    )
""".trimIndent()

package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.NativeTransfer
import xyz.labmem.compose.nativeui.components.NativeTransferOption
import xyz.labmem.compose.nativeui.components.NativeTree
import xyz.labmem.compose.nativeui.components.NativeTreeOption
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun TransferPageAdvanced() {
    DocLazyPage {
        item {
            DocPageHeader(
                title = demoText("穿梭框 Transfer"),
                subtitle = demoText("一个更高效的穿梭框。"),
            )
        }

        item {
            DocSection(title = demoText("组件示例")) {
                DocCardGrid {
                    listOf(
                        transferCard(
                            title = demoText("基础用法"),
                            description = demoText("穿梭框的基础用法。如果你有一大堆数据，看下一个例子。"),
                            code = basicTransferCode(),
                        ) {
                            var value by remember { mutableStateOf<List<Any>>(emptyList()) }
                            NativeTransfer(
                                value = value,
                                onUpdateValue = { value = it },
                                options = remember { createTransferOptions(100) },
                            )
                        },
                        transferCard(
                            title = demoText("一大堆数据"),
                            description = "",
                            code = largeDataTransferCode(),
                        ) {
                            var value by remember { mutableStateOf<List<Any>>(List(50) { it }) }
                            NativeTransfer(
                                value = value,
                                onUpdateValue = { value = it },
                                options = remember { createTransferOptions(42000) },
                                virtualScroll = true,
                            )
                        },
                        transferCard(
                            title = demoText("可过滤"),
                            description = "",
                            code = filterableTransferCode(),
                        ) {
                            val options1 = remember { createTransferOptions(100) }
                            val options2 = remember { createTransferOptions(100) }
                            var value1 by remember { mutableStateOf<List<Any>>(List(50) { it }) }
                            var value2 by remember { mutableStateOf<List<Any>>(List(50) { it }) }
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                NativeTransfer(
                                    value = value1,
                                    onUpdateValue = { value1 = it },
                                    options = options1,
                                    virtualScroll = true,
                                    sourceFilterable = true,
                                )
                                NativeTransfer(
                                    value = value2,
                                    onUpdateValue = { value2 = it },
                                    options = options2,
                                    virtualScroll = true,
                                    targetFilterable = true,
                                )
                            }
                        },
                        transferCard(
                            title = demoText("自定义标签"),
                            description = demoText("可以变成通讯录、菜单等，应用场景挺多。"),
                            code = renderLabelTransferCode(),
                        ) {
                            val options = remember { createUserTransferOptions() }
                            var value by remember { mutableStateOf<List<Any>>(listOf(options.first().value)) }
                            NativeTransfer(
                                value = value,
                                onUpdateValue = { value = it },
                                options = options,
                                renderTargetLabel = { state ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        DemoAvatar(label = state.option.label)
                                        Text(
                                            text = state.option.label,
                                            modifier = Modifier.padding(start = 6.dp),
                                            color = if (state.disabled) {
                                                NativeThemeDefaults.palette.textDisabled
                                            } else {
                                                NativeThemeDefaults.palette.text
                                            },
                                            fontSize = 14.sp,
                                        )
                                    }
                                },
                            )
                        },
                        transferCard(
                            title = demoText("自定义列表"),
                            description = "",
                            code = renderSourceListTransferCode(),
                        ) {
                            val treeData = remember { createTransferTreeData() }
                            val options = remember { flattenTransferTree(treeData) }
                            var value by remember { mutableStateOf<List<Any>>(emptyList()) }
                            NativeTransfer(
                                value = value,
                                onUpdateValue = { value = it },
                                options = options,
                                sourceFilterable = true,
                                renderSourceList = { state ->
                                    NativeTree(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                        data = treeData,
                                        checkable = true,
                                        selectable = false,
                                        blockLine = true,
                                        checkOnClick = true,
                                        pattern = state.pattern,
                                        checkedKeys = state.checkedOptions.map { it.value },
                                        onUpdateCheckedKeys = { keys, _, _ ->
                                            state.onCheck(keys)
                                        },
                                    )
                                },
                            )
                        },
                    )
                }
            }
        }

        item {
            DocApiSection(
                title = demoText("Transfer API"),
                rows = listOf(
                    DocApiRow("value", "List<Any>?", "null", demoText("受控目标值。列表中的值会映射到右侧目标列表。")),
                    DocApiRow("defaultValue", "List<Any>?", "null", demoText("非受控默认目标值。")),
                    DocApiRow("controlled", "Boolean", "false", demoText("显式受控模式；可表达 value=null 的受控空列表。")),
                    DocApiRow("options", "List<NativeTransferOption>", "emptyList()", demoText("穿梭框选项。")),
                    DocApiRow("disabled", "Boolean?", "null", demoText("禁用状态；null 时继承 Form / ConfigProvider。")),
                    DocApiRow("size", "NativeSize?", "null", demoText("组件尺寸；null 时继承 Form / ConfigProvider，最终默认 Medium。")),
                    DocApiRow("virtualScroll", "Boolean", "false", demoText("启用虚拟滚动，适合大量数据。")),
                    DocApiRow("sourceTitleText / targetTitleText", "String?", "null", demoText("左右列表标题，对应 Naive UI source-title / target-title 的字符串用法。")),
                    DocApiRow("sourceTitle / targetTitle", "@Composable (() -> Unit)?", "null", demoText("自定义左右列表标题渲染，对应 Naive UI 2.40.0 后支持的 render 标题。")),
                    DocApiRow("selectAllText", "String?", "null", demoText("自定义左侧全选按钮文案。")),
                    DocApiRow("clearText", "String?", "null", demoText("自定义左侧已全选后取消全选按钮文案；右侧清空按钮使用语言包中的 clearAll。")),
                    DocApiRow("sourceFilterable / targetFilterable", "Boolean", "false", demoText("分别开启源列表、目标列表过滤。")),
                    DocApiRow("sourceFilterPlaceholder / targetFilterPlaceholder", "String?", "null", demoText("左右列表搜索框占位文案。")),
                    DocApiRow("filterable", "Boolean?", "null", demoText("兼容 Naive UI 的旧 source filterable 语义。")),
                    DocApiRow("showSelected", "Boolean", "true", demoText("是否在源列表中继续展示已选项。")),
                    DocApiRow("responsive", "NativeResponsiveMode", "Auto", demoText("自适应模式；Auto 下窄于 640.dp 时左右列表改为上下堆叠，Off 保持左右两栏。")),
                    DocApiRow("filter", "(String, NativeTransferOption, NativeTransferListSide) -> Boolean", demoText("标签包含匹配"), demoText("自定义过滤逻辑。")),
                    DocApiRow("renderSourceLabel / renderTargetLabel", "@Composable", "null", demoText("自定义左右列表选项标签渲染。")),
                    DocApiRow("renderSourceList / renderTargetList", "@Composable", "null", demoText("自定义左右列表整体渲染；通过 onCheck 更新目标值。")),
                    DocApiRow("style", "NativeTransferStyle", "NativeTransferStyle()", NativeThemeDefaults.locale.demoMessage("demo.customization.api.transfer.style", fallback = "v4 单实例样式：root/sourcePanel/targetPanel/header/filter/list/item/checkbox/label/close/empty。")),
                    DocApiRow("interactions", "NativeTransferInteractions", "NativeTransferInteractions()", NativeThemeDefaults.locale.demoMessage("demo.customization.api.transfer.interactions", fallback = "为固定 part 和重复选项 part 绑定跨平台 click、double click、context click、long press、hover 与 focus 事件。")),
                    DocApiRow("modifier", "Modifier", "Modifier", demoText("外层修饰符。默认宽度填满父容器，高度按 Naive UI 固定为 300.dp。")),
                    DocApiRow("NativeTransferOption", "label, value, disabled", "-", demoText("label 为展示文本；value 为唯一值，建议使用 String 或 Number；disabled 禁用该选项。")),
                    DocApiRow("NativeTransferRenderLabelState", "option, side, checked, disabled", "-", demoText("自定义标签渲染状态。")),
                    DocApiRow("NativeTransferRenderListState", "pattern, checkedOptions, options, onCheck", "-", demoText("自定义列表渲染状态；onCheck 接收新的目标值列表。")),
                    DocApiRow("NativeTransferListSide", "Source / Target", "-", demoText("标识当前渲染来自源列表还是目标列表。")),
                    DocApiRow("NativeTransferPart", "11 public anatomy parts", "-", NativeThemeDefaults.locale.demoMessage("demo.customization.api.transfer.parts", fallback = "root、双面板、header/filter/list 与 item/checkbox/label/close/empty；未公开内部节点没有兼容保证。")),
                    DocApiRow("NativeTransferPartScope", "part, side, optionValue", "-", NativeThemeDefaults.locale.demoMessage("demo.customization.api.transfer.scope", fallback = "固定 part 提供 side；重复选项 part 使用 side + optionValue 作为稳定 identity。")),
                    DocApiRow("NativeTransferPartState", "scope, state, checked", "-", NativeThemeDefaults.locale.demoMessage("demo.customization.api.transfer.state", fallback = "在 NativePartState 之外提供 Transfer side、optionValue 与 checked/selected 状态。")),
                    DocApiRow("touch behavior", "Android / touch Web", "-", demoText("触屏平台保持右侧逐项删除按钮可见，并跳过 hover 与鼠标指针监听。")),
                    DocApiRow("performance", "options / filter / slots", "-", demoText("大量选项开启 virtualScroll，并保持 options、filter 与渲染 lambda 稳定。")),
                ),
                eventRows = listOf(
                    DocApiRow("onUpdateValue", "(List<Any>) -> Unit", "null", demoText("目标值变化回调。")),
                    DocApiRow("onChange", "(List<Any>) -> Unit", "null", demoText("兼容 Naive UI 已废弃的 on-change；新代码优先使用 onUpdateValue。")),
                    DocApiRow("part interaction order", "built-in -> part -> root", "-", NativeThemeDefaults.locale.demoMessage("demo.customization.api.transfer.dispatch", fallback = "选择、取消选择或关闭移除先执行；consume 只停止 part 到 root 的 NativeUI 传播，不撤销已提交的值与 Form 回调。")),
                    DocApiRow("context / long press", "Desktop/Web / touch", "-", NativeThemeDefaults.locale.demoMessage("demo.customization.api.transfer.platform", fallback = "鼠标次键释放触发 context click；Android/触屏使用独立 long press。Compose Web KeepDefault 无法恢复 canvas 浏览器菜单。")),
                ),
            )
        }
    }
}

private fun transferCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    return DocDemoCardSpec(title = title, description = description, code = code, content = content)
}

private fun createTransferOptions(
    count: Int,
): List<NativeTransferOption> {
    return List(count) { index ->
        NativeTransferOption(
            label = "Option $index",
            value = index,
            disabled = index % 5 == 0,
        )
    }
}

private fun createUserTransferOptions(): List<NativeTransferOption> {
    return listOf(
        "07akioni",
        "amadeus711",
        "Talljack",
        "JiwenBai",
        "songjianet",
    ).map { name ->
        NativeTransferOption(label = name, value = name)
    }
}

@Composable
private fun DemoAvatar(label: String) {
    val colors = listOf(
        Color(0xFF18A058),
        Color(0xFF2080F0),
        Color(0xFFF0A020),
        Color(0xFFD03050),
        Color(0xFF8A2BE2),
    )
    val background = colors[kotlin.math.abs(label.hashCode()) % colors.size]
    Box(
        modifier = Modifier
            .size(28.dp)
            .background(background, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.firstOrNull()?.uppercase().orEmpty(),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

private fun createTransferTreeData(level: Int = 4, baseKey: String = ""): List<NativeTreeOption> {
    if (level <= 0) return emptyList()
    return List(6 - level) { index ->
        val value = "$baseKey$level$index"
        NativeTreeOption(
            key = value,
            label = transferTreeLabel(level),
            children = createTransferTreeData(level - 1, value).takeIf { it.isNotEmpty() },
        )
    }
}

private fun transferTreeLabel(level: Int): String {
    return when (level) {
        4 -> "道生一"
        3 -> "一生二"
        2 -> "二生三"
        1 -> "三生万物"
        else -> ""
    }
}

private fun flattenTransferTree(nodes: List<NativeTreeOption>): List<NativeTransferOption> {
    val result = mutableListOf<NativeTransferOption>()
    fun walk(items: List<NativeTreeOption>) {
        items.forEach { item ->
            result += NativeTransferOption(label = item.label, value = item.key, disabled = item.disabled)
            walk(item.children.orEmpty())
        }
    }
    walk(nodes)
    return result
}

private fun basicTransferCode(): String = """
fun createOptions(): List<NativeTransferOption> {
    return List(100) { index ->
        NativeTransferOption(
            label = "Option ${'$'}index",
            value = index,
            disabled = index % 5 == 0,
        )
    }
}

var value by remember { mutableStateOf<List<Any>>(emptyList()) }
val options = remember { createOptions() }

NativeTransfer(
    value = value,
    onUpdateValue = { value = it },
    options = options,
)
""".trimIndent()

private fun largeDataTransferCode(): String = """
fun createOptions(): List<NativeTransferOption> {
    return List(42000) { index ->
        NativeTransferOption(
            label = "Option ${'$'}index",
            value = index,
            disabled = index % 5 == 0,
        )
    }
}

var value by remember { mutableStateOf<List<Any>>(List(50) { it }) }
val options = remember { createOptions() }

NativeTransfer(
    value = value,
    onUpdateValue = { value = it },
    options = options,
    virtualScroll = true,
)
""".trimIndent()

private fun filterableTransferCode(): String = """
fun createOptions(): List<NativeTransferOption> {
    return List(100) { index ->
        NativeTransferOption(
            label = "Option ${'$'}index",
            value = index,
            disabled = index % 5 == 0,
        )
    }
}

val options1 = remember { createOptions() }
val options2 = remember { createOptions() }
var value1 by remember { mutableStateOf<List<Any>>(List(50) { it }) }
var value2 by remember { mutableStateOf<List<Any>>(List(50) { it }) }

Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // sourceFilterable 只过滤左侧源列表。
    NativeTransfer(
        value = value1,
        onUpdateValue = { value1 = it },
        options = options1,
        virtualScroll = true,
        sourceFilterable = true,
    )

    // targetFilterable 只过滤右侧目标列表。
    NativeTransfer(
        value = value2,
        onUpdateValue = { value2 = it },
        options = options2,
        virtualScroll = true,
        targetFilterable = true,
    )
}
""".trimIndent()

private fun renderLabelTransferCode(): String = """
val userOptions = remember {
    listOf(
        NativeTransferOption(label = "07akioni", value = "07akioni"),
        NativeTransferOption(label = "amadeus711", value = "amadeus711"),
        NativeTransferOption(label = "Talljack", value = "Talljack"),
    )
}
var value by remember { mutableStateOf<List<Any>>(listOf(userOptions.first().value)) }

NativeTransfer(
    value = value,
    onUpdateValue = { value = it },
    options = userOptions,
    renderTargetLabel = { state ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            DemoAvatar(label = state.option.label)
            Text(
                text = state.option.label,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    },
)
""".trimIndent()

private fun renderSourceListTransferCode(): String = """
val treeData = remember {
    listOf(
        NativeTreeOption(
            key = "0",
            label = "道生一",
            children = listOf(
                NativeTreeOption(key = "0-0", label = "一生二"),
                NativeTreeOption(key = "0-1", label = "二生三"),
            ),
        ),
    )
}
val options = remember(treeData) {
    treeData.flatMap { parent ->
        listOf(parent) + parent.children.orEmpty()
    }.map { option ->
        NativeTransferOption(label = option.label, value = option.key)
    }
}
var value by remember { mutableStateOf<List<Any>>(emptyList()) }

NativeTransfer(
    value = value,
    onUpdateValue = { value = it },
    options = options,
    sourceFilterable = true,
    renderSourceList = { state ->
        NativeTree(
            data = treeData,
            checkable = true,
            selectable = false,
            blockLine = true,
            checkOnClick = true,
            pattern = state.pattern,
            checkedKeys = state.checkedOptions.map { it.value },
            onUpdateCheckedKeys = { keys, _, _ ->
                state.onCheck(keys)
            },
        )
    },
)
""".trimIndent()

package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private data class DynamicInputCustomItem(
    val isCheck: Boolean,
    val num: Double?,
    val string: String,
)

@Composable
fun DynamicInputPageAdvanced() {
    val locale = NativeThemeDefaults.locale
    DocLazyPage {
        item {
            DocPageHeader(
                title = "动态录入 Dynamic Input",
                subtitle = "动态生成一组输入项。",
            )
        }
        item {
            DocSection(title = "组件示例") {
                DocCardColumn {
                    listOf(
                        dynamicInputCard(
                            title = "使用输入预设",
                            description = "默认状况下，`n-dynamic-input` 的预设是 `input`。",
                            code = basicDynamicInputCode(),
                        ) {
                            var value by remember { mutableStateOf<List<Any?>>(listOf("", "", "")) }
                            NativeDynamicInput(
                                value = value,
                                onUpdateValue = { value = it },
                                placeholder = demoText("请输入"),
                                min = 3,
                                max = 6,
                            )
                            DynamicInputJson(value)
                        },
                        dynamicInputCard(
                            title = locale.demoMessage("demo.pages.dynamic-input.demos.controlledEmpty.title", fallback = "受控空列表"),
                            description = locale.demoMessage(
                                "demo.pages.dynamic-input.demos.controlledEmpty.description",
                                fallback = "controlled=true + value=null 表示受控空列表；创建操作只通过回调提议更新。",
                            ),
                            code = controlledEmptyDynamicInputCode(),
                        ) {
                            var value by remember { mutableStateOf<List<Any?>?>(null) }
                            NativeDynamicInput(
                                value = value,
                                controlled = true,
                                onCreate = { "" },
                                onUpdateValue = { value = it },
                                placeholder = demoText("请输入"),
                            )
                            DynamicInputJson(value.orEmpty())
                        },
                        dynamicInputCard(
                            title = "使用键值对预设",
                            description = "",
                            code = pairDynamicInputCode(),
                        ) {
                            var value by remember { mutableStateOf<List<Any?>>(listOf(NativeDynamicInputPair())) }
                            NativeDynamicInput(
                                value = value,
                                onUpdateValue = { value = it },
                                preset = NativeDynamicInputPreset.Pair,
                                keyPlaceholder = demoText("环境变量名"),
                                valuePlaceholder = demoText("环境变量值"),
                            )
                            DynamicInputJson(value)
                        },
                        dynamicInputCard(
                            title = "自定义内容",
                            description = "",
                            code = customDynamicInputCode(),
                        ) {
                            var value by remember {
                                mutableStateOf<List<Any?>>(listOf(DynamicInputCustomItem(true, 1.0, "一个字符串")))
                            }
                            NativeDynamicInput(
                                value = value,
                                onUpdateValue = { value = it },
                                onCreate = { DynamicInputCustomItem(false, 1.0, "一个字符串") },
                                createButtonDefault = { Text(demoText("随便搞点啥")) },
                                content = { scope ->
                                val item = scope.value as? DynamicInputCustomItem ?: DynamicInputCustomItem(false, 1.0, "")
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    NativeCheckbox(
                                        checked = item.isCheck,
                                        modifier = Modifier.padding(end = 12.dp),
                                        onCheckedChange = { scope.update(item.copy(isCheck = it)) },
                                    )
                                    NativeInputNumber(
                                        value = item.num,
                                        onValueChange = { scope.update(item.copy(num = it)) },
                                        modifier = Modifier
                                            .width(160.dp)
                                            .padding(end = 12.dp),
                                    )
                                    NativeTextField(
                                        value = item.string,
                                        onValueChange = { scope.update(item.copy(string = it)) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                },
                            )
                            DynamicInputJson(value)
                        },
                        dynamicInputCard(
                            title = "在表单中使用",
                            description = "NativeDynamicInput 本身不能作为一个单独的表项校验。如果需要校验里面的内容，可以在自定义内容中放入 NativeFormItem。下面是一个完整的例子。",
                            code = formDynamicInputCode(),
                        ) {
                            var value by remember { mutableStateOf<List<Any?>>(listOf(NativeDynamicInputPair())) }
                            val rule = remember {
                                NativeFormRule(
                                    trigger = setOf(NativeFormTrigger.Input),
                                    validator = { _, raw ->
                                        val text = raw as? String ?: ""
                                        if (text.length >= 5) Error("最多输入四个字符") else true
                                    },
                                )
                            }
                            NativeForm {
                                NativeDynamicInput(
                                    value = value,
                                    onUpdateValue = { value = it },
                                    itemSpacing = 0.dp,
                                    onCreate = { NativeDynamicInputPair() },
                                    content = { scope ->
                                    val pair = scope.value as? NativeDynamicInputPair ?: NativeDynamicInputPair()
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        NativeFormItem(
                                            modifier = Modifier.weight(1f),
                                            showLabel = false,
                                            ignorePathChange = true,
                                            path = "dynamicInputValue[${scope.index}].name",
                                            value = pair.key,
                                            rule = rule,
                                        ) {
                                            NativeTextField(
                                                value = pair.key,
                                                onValueChange = { scope.update(pair.copy(key = it)) },
                                                placeholder = "Name",
                                                onKeyDown = ::consumeDynamicInputEnter,
                                            )
                                        }
                                        Text(
                                            text = "=",
                                            color = NativeThemeDefaults.palette.text,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        )
                                        NativeFormItem(
                                            modifier = Modifier.weight(1f),
                                            showLabel = false,
                                            ignorePathChange = true,
                                            path = "dynamicInputValue[${scope.index}].value",
                                            value = pair.value,
                                            rule = rule,
                                        ) {
                                            NativeTextField(
                                                value = pair.value,
                                                onValueChange = { scope.update(pair.copy(value = it)) },
                                                placeholder = "Value",
                                                onKeyDown = ::consumeDynamicInputEnter,
                                            )
                                        }
                                    }
                                    },
                                )
                            }
                            DynamicInputJson(value)
                        },
                        dynamicInputCard(
                            title = "显示排序按钮",
                            description = "",
                            code = moveDynamicInputCode(),
                        ) {
                            var value by remember { mutableStateOf<List<Any?>>(listOf("", "", "")) }
                            NativeDynamicInput(
                                value = value,
                                onUpdateValue = { value = it },
                                showSortButton = true,
                                placeholder = demoText("请输入"),
                            )
                            DynamicInputJson(value)
                        },
                        dynamicInputCard(
                            title = "自定义操作",
                            description = "",
                            code = customActionDynamicInputCode(),
                        ) {
                            var value by remember { mutableStateOf<List<Any?>>(listOf("Vue", "Vue3", "React")) }
                            NativeDynamicInput(
                                value = value,
                                onUpdateValue = { value = it },
                                placeholder = demoText("让知识来的更猛烈些"),
                                min = 3,
                                max = 6,
                                action = { scope -> DynamicInputCustomAction(scope) },
                            )
                            DynamicInputJson(value)
                        },
                        dynamicInputCard(
                            title = "Rtl Debug",
                            description = "",
                            code = rtlDynamicInputCode(),
                        ) {
                            var rtlEnabled by remember { mutableStateOf(false) }
                            var value by remember { mutableStateOf<List<Any?>>(listOf("", "", "")) }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                NativeSwitch(
                                    value = rtlEnabled,
                                    onValueChange = { rtlEnabled = it as Boolean },
                                )
                                Text("Rtl", color = NativeThemeDefaults.palette.text)
                            }
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (rtlEnabled) LayoutDirection.Rtl else LayoutDirection.Ltr,
                            ) {
                                NativeDynamicInput(
                                    value = value,
                                    onUpdateValue = { value = it },
                                    placeholder = demoText("请输入"),
                                    min = 3,
                                    max = 6,
                                )
                            }
                            DynamicInputJson(value)
                        },
                        dynamicInputCard(
                            title = "Create debug",
                            description = "",
                            code = createDebugDynamicInputCode(),
                        ) {
                            var options by remember { mutableStateOf<List<Any?>>(emptyList()) }
                            NativeDynamicInput(
                                value = options,
                                onUpdateValue = { options = it },
                                onCreate = { index -> "insert-at-index: $index" },
                                onRemove = { },
                                content = { scope ->
                                    Text(
                                        text = "index: ${scope.index} - ${scope.value}",
                                        color = NativeThemeDefaults.palette.text,
                                        modifier = Modifier.weight(1f),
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
                title = "Dynamic Input API",
                rows = dynamicInputApiRows(locale),
                eventRows = dynamicInputEventRows(),
            )
        }
        item {
            DocApiSection(
                title = locale.demoMessage("demo.pages.dynamic-input.api.usageTitle", fallback = "状态、边界与性能"),
                rows = listOf(
                    dynamicInputUsageRow(locale, "stateOwnership", "value 非 null 自动受控；controlled=true + value=null 是受控空列表；defaultValue 只初始化一次。"),
                    dynamicInputUsageRow(locale, "bounds", "min 小于 0 按 0；max 小于 min 按 min。达到 max 只阻止新增，达到 min 只阻止删除。"),
                    dynamicInputUsageRow(locale, "sort", "越界的 Up/Down 是 no-op，不触发 onInput、onUpdateValue 或 Form。"),
                    dynamicInputUsageRow(locale, "keys", "原始值默认使用 index key；对象值保持 identity key；跨重建稳定性使用 keyField。"),
                    dynamicInputUsageRow(locale, "platform", "三端共享状态和布局；默认操作使用按钮，不依赖 hover 才能发现。"),
                    dynamicInputUsageRow(locale, "performance", "大型动态表单应使用稳定 keyField，并避免在 content/action slot 中创建昂贵对象。"),
                ),
            )
        }
    }
}

private fun dynamicInputCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
) = DocDemoCardSpec(title, description, code, content)

private fun consumeDynamicInputEnter(key: Key): Boolean {
    return key == Key.Enter || key == Key.NumPadEnter
}

@Composable
private fun DynamicInputCustomAction(scope: NativeDynamicInputActionSlotScope) {
    Row(
        modifier = Modifier.padding(start = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        NativeButton(
            text = "",
            waveOverflowPadding = 0.dp,
            icon = { DemoXIcon("ionicons5:BagAddOutline", size = 18.dp) },
        ) {
            scope.create(scope.index)
        }
        NativeButton(
            text = "",
            disabled = true,
            waveOverflowPadding = 0.dp,
            icon = { DemoXIcon("ionicons5:BagRemoveOutline", size = 18.dp) },
        ) {
            scope.remove(scope.index)
        }
        NativeButton(
            text = "",
            waveOverflowPadding = 0.dp,
            icon = { DemoXIcon("ionicons5:ChevronUpCircleOutline", size = 18.dp) },
        ) {
            scope.move(NativeDynamicInputMove.Up, scope.index)
        }
        NativeButton(
            text = "",
            waveOverflowPadding = 0.dp,
            icon = { DemoXIcon("ionicons5:ChevronDownCircleOutline", size = 18.dp) },
        ) {
            scope.move(NativeDynamicInputMove.Down, scope.index)
        }
    }
}

@Composable
private fun DynamicInputJson(value: List<Any?>) {
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(NativeThemeDefaults.metrics.radiusSmall)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt, shape)
            .border(1.dp, palette.border, shape)
            .padding(10.dp),
    ) {
        Text(
            text = formatDynamicInputValue(value),
            color = palette.text,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 19.sp,
        )
    }
}

private fun formatDynamicInputValue(value: List<Any?>): String {
    if (value.isEmpty()) return "[]"
    return value.joinToString(prefix = "[\n", postfix = "\n]") { item ->
        "  ${formatDynamicInputItem(item)}"
    }
}

private fun formatDynamicInputItem(item: Any?): String {
    return when (item) {
        null -> "null"
        is String -> "\"${item.escapeDynamicInputJson()}\""
        is NativeDynamicInputPair -> "{ \"key\": \"${item.key.escapeDynamicInputJson()}\", \"value\": \"${item.value.escapeDynamicInputJson()}\" }"
        is DynamicInputCustomItem -> "{ \"isCheck\": ${item.isCheck}, \"num\": ${item.num ?: "null"}, \"string\": \"${item.string.escapeDynamicInputJson()}\" }"
        else -> "\"${item.toString().escapeDynamicInputJson()}\""
    }
}

private fun String.escapeDynamicInputJson(): String {
    return replace("\\", "\\\\").replace("\"", "\\\"")
}

private fun dynamicInputApiRows(locale: NativeLocale): List<DocApiRow> = listOf(
    dynamicInputPropRow(locale, "value", "List<Any?>?", "null", "非 null 自动受控；controlled=true 时 null 表示受控空列表。"),
    dynamicInputPropRow(locale, "controlled", "Boolean", "false", "显式受控模式，用于表达 value=null。"),
    dynamicInputPropRow(locale, "defaultValue", "List<Any?>", "emptyList()", "只在首次组合初始化非受控值。"),
    DocApiRow("preset", "NativeDynamicInputPreset", "Input", "预设内容：Input 或 Pair。"),
    DocApiRow("min / max", "Int / Int?", "0 / null", "最小和最大项数；达到 min 时删除按钮禁用，达到 max 时新增按钮禁用。"),
    DocApiRow("placeholder", "String", "\"\"", "Input 预设的占位文案；默认空字符串，对齐 Naive UI。"),
    DocApiRow("keyPlaceholder / valuePlaceholder", "String", "\"\"", "Pair 预设左右输入框的占位文案。"),
    DocApiRow("disabled", "Boolean?", "null", "禁用状态；null 时继承 Form。自定义 content 内部控件需要自行处理禁用。"),
    DocApiRow("buttonSize", "NativeSize?", "null", "操作按钮尺寸；null 时读取 ConfigProvider 的 DynamicInput.buttonSize。"),
    DocApiRow("showSortButton", "Boolean", "false", "是否显示上移和下移按钮。"),
    DocApiRow("createButtonProps", "NativeDynamicInputCreateButtonProps", "ghost dashed block", "空列表时创建按钮的基础样式。"),
    DocApiRow("keyField", "(Any?, Int) -> Any?", "null", "自定义每项稳定 key，对应 Naive UI key-field 的 Compose 写法。"),
    DocApiRow(
        "style",
        "NativeDynamicInputStyle",
        "NativeDynamicInputStyle()",
        "为 root/createButton 与每行 item/content/action/remove/add/moveUp/moveDown 提供实例级状态样式。",
        descriptionKey = "demo.customization.api.dynamicInput.style",
    ),
    DocApiRow(
        "interactions",
        "NativeDynamicInputInteractions",
        "NativeDynamicInputInteractions()",
        "重复 part resolver 读取稳定 rowKey 与 index；新增、删除或移动先完成，再派发命中 part 与 root。",
        descriptionKey = "demo.customization.api.dynamicInput.interactions",
    ),
    DocApiRow("itemModifier / itemSpacing", "Modifier / Dp", "Modifier / 10.dp", "每个输入项的修饰符和项间距；Form demo 可将 itemSpacing 设为 0.dp。"),
    DocApiRow("content", "RowScope.(DefaultSlotScope) -> Unit", "null", "自定义每项内容，对应 default slot；scope 提供 value、index 和 update。"),
    DocApiRow("action", "(ActionSlotScope) -> Unit", "null", "自定义每项操作区，对应 action slot。"),
    DocApiRow("createButtonDefault / createButtonIcon", "@Composable slot", "null", "自定义空列表创建按钮的文字和图标。"),
    DocApiRow("Input preset value", "List<String>", "-", "Input 预设的数据项应为字符串。"),
    DocApiRow("Pair preset value", "List<NativeDynamicInputPair>", "-", "Pair 预设的数据项使用 key/value 结构。"),
    DocApiRow("NativeDynamicInputPair", "key, value", "-", "Pair 预设使用的数据结构。"),
)

private fun dynamicInputPropRow(
    locale: NativeLocale,
    key: String,
    type: String,
    defaultValue: String,
    fallback: String,
): DocApiRow = DocApiRow(
    key,
    type,
    defaultValue,
    locale.demoMessage("demo.pages.dynamic-input.api.props.$key", fallback = fallback),
)

private fun dynamicInputUsageRow(locale: NativeLocale, key: String, fallback: String): DocApiRow = DocApiRow(
    key,
    "behavior",
    "-",
    locale.demoMessage("demo.pages.dynamic-input.api.usage.$key", fallback = fallback),
)

private fun dynamicInputEventRows(): List<DocApiRow> = listOf(
    DocApiRow("onUpdateValue", "(List<Any?>) -> Unit", "null", "值更新回调，对应 on-update:value。"),
    DocApiRow("onInput", "(List<Any?>) -> Unit", "null", "兼容 Naive UI 已废弃的 on-input；新代码优先使用 onUpdateValue。"),
    DocApiRow("onCreate", "(index: Int) -> Any?", "null", "创建新项时调用，index 为新项插入位置；返回值作为新项，null 是有效值。"),
    DocApiRow("onRemove", "(index: Int) -> Unit", "null", "删除前通知回调；行为对齐 Naive UI，回调不会阻止删除。"),
    DocApiRow("ActionSlotScope.create", "(index: Int) -> Unit", "-", "在 index 后新增一项；顶部创建按钮等价于 create(-1)。"),
    DocApiRow("ActionSlotScope.remove", "(index: Int) -> Unit", "-", "删除指定项，受 min 限制。"),
    DocApiRow("ActionSlotScope.move", "(Up / Down, index) -> Unit", "-", "移动指定项，越界时不更新。"),
)

private fun basicDynamicInputCode(): String = """
var value by remember { mutableStateOf<List<Any?>>(listOf("", "", "")) }

NativeDynamicInput(
    value = value,
    onUpdateValue = { value = it },
    placeholder = "请输入",
    min = 3,
    max = 6,
)
""".trimIndent()

private fun pairDynamicInputCode(): String = """
var value by remember { mutableStateOf<List<Any?>>(listOf(NativeDynamicInputPair())) }

NativeDynamicInput(
    value = value,
    onUpdateValue = { value = it },
    preset = NativeDynamicInputPreset.Pair,
    keyPlaceholder = "环境变量名",
    valuePlaceholder = "环境变量值",
)
""".trimIndent()

private fun controlledEmptyDynamicInputCode(): String = """
var value by remember { mutableStateOf<List<Any?>?>(null) }

NativeDynamicInput(
    value = value,
    controlled = true,
    onCreate = { "" },
    onUpdateValue = { value = it },
    placeholder = "请输入",
)
""".trimIndent()

private fun moveDynamicInputCode(): String = """
var value by remember { mutableStateOf<List<Any?>>(listOf("", "", "")) }

NativeDynamicInput(
    value = value,
    onUpdateValue = { value = it },
    showSortButton = true,
    placeholder = "请输入",
)
""".trimIndent()

private fun customDynamicInputCode(): String = """
data class DynamicInputCustomItem(
    val isCheck: Boolean,
    val num: Double?,
    val string: String,
)

var value by remember {
    mutableStateOf<List<Any?>>(listOf(DynamicInputCustomItem(true, 1.0, "一个字符串")))
}

NativeDynamicInput(
    value = value,
    onUpdateValue = { value = it },
    onCreate = { DynamicInputCustomItem(false, 1.0, "一个字符串") },
    createButtonDefault = { Text("随便搞点啥") },
    content = { scope ->
    val item = scope.value as DynamicInputCustomItem
    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        NativeCheckbox(
            checked = item.isCheck,
            onCheckedChange = { scope.update(item.copy(isCheck = it)) },
        )
        NativeInputNumber(
            value = item.num,
            onValueChange = { scope.update(item.copy(num = it)) },
        )
        NativeTextField(
            value = item.string,
            onValueChange = { scope.update(item.copy(string = it)) },
        )
    }
    },
)
""".trimIndent()

private fun customActionDynamicInputCode(): String = """
var value by remember { mutableStateOf<List<Any?>>(listOf("Vue", "Vue3", "React")) }

NativeDynamicInput(
    value = value,
    onUpdateValue = { value = it },
    placeholder = "让知识来的更猛烈些",
    min = 3,
    max = 6,
    action = { scope ->
        Row(
            modifier = Modifier.padding(start = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            NativeButton(
                text = "",
                waveOverflowPadding = 0.dp,
                icon = { DemoXIcon("ionicons5:BagAddOutline", size = 18.dp) },
            ) { scope.create(scope.index) }
            NativeButton(
                text = "",
                disabled = true,
                waveOverflowPadding = 0.dp,
                icon = { DemoXIcon("ionicons5:BagRemoveOutline", size = 18.dp) },
            ) { scope.remove(scope.index) }
            NativeButton(
                text = "",
                waveOverflowPadding = 0.dp,
                icon = { DemoXIcon("ionicons5:ChevronUpCircleOutline", size = 18.dp) },
            ) { scope.move(NativeDynamicInputMove.Up, scope.index) }
            NativeButton(
                text = "",
                waveOverflowPadding = 0.dp,
                icon = { DemoXIcon("ionicons5:ChevronDownCircleOutline", size = 18.dp) },
            ) { scope.move(NativeDynamicInputMove.Down, scope.index) }
        }
    },
)
""".trimIndent()

private fun formDynamicInputCode(): String = """
var value by remember { mutableStateOf<List<Any?>>(listOf(NativeDynamicInputPair())) }
val rule = NativeFormRule(
    trigger = setOf(NativeFormTrigger.Input),
    validator = { _, raw ->
        val text = raw as? String ?: ""
        if (text.length >= 5) Error("最多输入四个字符") else true
    },
)
fun consumeDynamicInputEnter(key: Key): Boolean {
    return key == Key.Enter || key == Key.NumPadEnter
}

NativeForm {
    NativeDynamicInput(
        value = value,
        onUpdateValue = { value = it },
        itemSpacing = 0.dp,
        onCreate = { NativeDynamicInputPair() },
        content = { scope ->
        val pair = scope.value as NativeDynamicInputPair
        Row(Modifier.weight(1f), verticalAlignment = Alignment.Top) {
            // 这里的校验规则不依赖 path，忽略 path 变化可以避免排序/增删后清空反馈。
            NativeFormItem(
                modifier = Modifier.weight(1f),
                showLabel = false,
                ignorePathChange = true,
                path = "dynamicInputValue[${'$'}{scope.index}].name",
                value = pair.key,
                rule = rule,
            ) {
                NativeTextField(
                    value = pair.key,
                    onValueChange = { scope.update(pair.copy(key = it)) },
                    placeholder = "Name",
                    // 回车会触发表单里的按钮点击，这里阻止默认处理。
                    onKeyDown = ::consumeDynamicInputEnter,
                )
            }
            Text("=", modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
            NativeFormItem(
                modifier = Modifier.weight(1f),
                showLabel = false,
                ignorePathChange = true,
                path = "dynamicInputValue[${'$'}{scope.index}].value",
                value = pair.value,
                rule = rule,
            ) {
                NativeTextField(
                    value = pair.value,
                    onValueChange = { scope.update(pair.copy(value = it)) },
                    placeholder = "Value",
                    // 回车会触发表单里的按钮点击，这里阻止默认处理。
                    onKeyDown = ::consumeDynamicInputEnter,
                )
            }
        }
        },
    )
}
""".trimIndent()

private fun rtlDynamicInputCode(): String = """
var rtlEnabled by remember { mutableStateOf(false) }
var value by remember { mutableStateOf<List<Any?>>(listOf("", "", "")) }

NativeSwitch(
    value = rtlEnabled,
    onValueChange = { rtlEnabled = it as Boolean },
)

CompositionLocalProvider(
    LocalLayoutDirection provides if (rtlEnabled) LayoutDirection.Rtl else LayoutDirection.Ltr,
) {
    NativeDynamicInput(
        value = value,
        onUpdateValue = { value = it },
        placeholder = "请输入",
        min = 3,
        max = 6,
    )
}
""".trimIndent()

private fun createDebugDynamicInputCode(): String = """
var options by remember { mutableStateOf<List<Any?>>(emptyList()) }

NativeDynamicInput(
    value = options,
    onUpdateValue = { options = it },
    onCreate = { index -> "insert-at-index: ${'$'}index" },
    onRemove = { index -> println("remove ${'$'}index") },
    content = { scope ->
        Text(
            text = "index: ${'$'}{scope.index} - ${'$'}{scope.value}",
            modifier = Modifier.weight(1f),
        )
    },
)
""".trimIndent()

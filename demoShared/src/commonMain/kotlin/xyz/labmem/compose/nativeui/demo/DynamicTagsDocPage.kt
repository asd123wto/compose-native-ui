package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val DynamicTagsSlotInputWidth = 220.dp

@Composable
fun DynamicTagsPageAdvanced() {
    val locale = NativeThemeDefaults.locale
    DocPageHeader(
        title = "动态标签 Dynamic Tags",
        subtitle = "把标签变得可以输入。",
    )


    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                dynamicTagsCard(
                    title = "基础用法",
                    description = "最基础的动态标签输入。",
                    code = basicCode(),
                ) {
                    var tags by remember { mutableStateOf(dynamicStringTags("教师", "程序员")) }
                    NativeDynamicTags(
                        value = tags,
                        onUpdateValue = { tags = it },
                    )
                },
                dynamicTagsCard(
                    title = locale.demoMessage("demo.pages.dynamic-tags.demos.controlledEmpty.title", fallback = "受控空列表"),
                    description = locale.demoMessage(
                        "demo.pages.dynamic-tags.demos.controlledEmpty.description",
                        fallback = "controlled=true + value=null 表示受控空列表，不会回退 defaultValue。",
                    ),
                    code = controlledEmptyTagsCode(),
                ) {
                    var tags by remember { mutableStateOf<List<Any>?>(null) }
                    NativeDynamicTags(
                        value = tags,
                        controlled = true,
                        onUpdateValue = { tags = it },
                    )
                },
                dynamicTagsCard(
                    title = "最大标签数量",
                    description = "通过 max 限制标签数量，达到上限后禁用触发按钮。",
                    code = maxCode(),
                ) {
                    var tags by remember { mutableStateOf(dynamicStringTags("教师", "程序员")) }
                    NativeDynamicTags(
                        value = tags,
                        onUpdateValue = { tags = it },
                        max = 3,
                    )
                },
                dynamicTagsCard(
                    title = "在表单中使用",
                    description = "配合 Form 与 FormItem 使用，在 change 时触发表单校验。",
                    code = formCode(),
                ) {
                    var tags by remember { mutableStateOf(dynamicStringTags("教师", "程序员")) }
                    NativeForm {
                        NativeFormItem(
                            path = "tags",
                            value = tags,
                            showLabel = false,
                            rule = NativeFormRule(
                                trigger = setOf(NativeFormTrigger.Change),
                                validator = { _, value ->
                                    if ((value as? List<*>)?.size ?: 0 >= 5) {
                                        Error("不得超过四个标签")
                                    } else {
                                        true
                                    }
                                },
                            ),
                        ) {
                            NativeDynamicTags(
                                value = tags,
                                onUpdateValue = { tags = it },
                            )
                        }
                    }
                },
                dynamicTagsCard(
                    title = "自定义输入或触发元素",
                    description = "替换默认输入框或加号按钮，复现 Naive UI 的 slot 用法。",
                    code = slotCode(),
                ) {
                    var tags by remember { mutableStateOf(dynamicStringTags("教师", "程序员")) }
                    var inputValue by remember { mutableStateOf("") }
                    val autoCompleteController = rememberNativeAutoCompleteController()
                    DynamicTagsDescription(
                        prefix = "你可以替换 ",
                        code = "dynamic-tags",
                        suffix = " 的输入或触发元素。",
                    )
                    NativeDynamicTags(
                        value = tags,
                        onUpdateValue = { tags = it },
                        max = 3,
                        input = { scope ->
                            LaunchedEffect(Unit) { autoCompleteController.focus() }
                            NativeAutoComplete(
                                value = inputValue,
                                onValueChange = { inputValue = it.orEmpty() },
                                options = mailOptions(inputValue),
                                modifier = Modifier
                                    .width(DynamicTagsSlotInputWidth)
                                    .height(scope.height),
                                size = scope.size,
                                placeholder = demoText("邮箱"),
                                clearAfterSelect = true,
                                controller = autoCompleteController,
                                onSelect = {
                                    scope.submit(it)
                                    inputValue = ""
                                },
                                onBlur = {
                                    scope.deactivate()
                                    inputValue = ""
                                },
                            )
                        },
                        trigger = { scope ->
                            NativeButton(
                                text = demoText("添加"),
                                modifier = Modifier.height(scope.height),
                                size = scope.size,
                                type = NativeButtonType.Primary,
                                dashed = true,
                                disabled = scope.disabled,
                                waveOverflowPadding = 0.dp,
                                icon = { DynamicTagsDocPlusGlyph() },
                            ) {
                                scope.activate()
                            }
                        },
                    )
                },
                dynamicTagsCard(
                    title = "自定义渲染每一个 tag",
                    description = "通过 renderTag 完全接管每个标签的渲染逻辑。",
                    code = renderTagCode(),
                ) {
                    var tags by remember { mutableStateOf(dynamicStringTags("教师", "程序员")) }
                    NativeDynamicTags(
                        value = tags,
                        onUpdateValue = { tags = it },
                        renderTag = { tag, index ->
                            NativeTag(
                                type = if (index < 3) xyz.labmem.compose.nativeui.components.NativeTagType.Success else xyz.labmem.compose.nativeui.components.NativeTagType.Error,
                                disabled = index > 3,
                                closable = true,
                                onClose = {
                                    val next = tags.toMutableList()
                                    next.removeAt(index)
                                    tags = next
                                },
                            ) {
                                NativeTagText(dynamicTagLabel(tag))
                            }
                        },
                    )
                },
                dynamicTagsCard(
                    title = "使用对象格式的值",
                    description = "通过 onCreate 生成 { label, value } 格式的标签值。",
                    code = optionFormatCode(),
                ) {
                    var tags by remember {
                        mutableStateOf(
                            listOf<Any>(
                                NativeDynamicTagsOption(demoStaticText("你没见过不等于没有"), "hello world 1"),
                                NativeDynamicTagsOption(demoStaticText("不要给自己设限"), "hello world 2"),
                                NativeDynamicTagsOption(demoStaticText("不要说连升两级"), "hello world 3"),
                                NativeDynamicTagsOption(demoStaticText("直接升到 CEO 都是有可能的"), "hello world 4"),
                            ),
                        )
                    }
                    DynamicTagsDescription(
                        prefix = "你可以配置 ",
                        code = "@create",
                        suffix = " 来产生 { label, value } 格式的值，注意不要和 string 类型混用。",
                    )
                    NativeDynamicTags(
                        value = tags,
                        onUpdateValue = { tags = it },
                        onCreate = { label ->
                            NativeDynamicTagsOption(label = label, value = "v$label")
                        },
                    )
                },
                dynamicTagsCard(
                    title = "自定义创建逻辑",
                    description = "使用 onCreate 控制创建标签的逻辑。",
                    code = onCreateCode(),
                ) {
                    val prefixes = listOf("赋能", "打通", "闭环")
                    var seed by remember { mutableStateOf(0) }
                    var tags by remember { mutableStateOf(emptyList<Any>()) }
                    DynamicTagsDescription(
                        prefix = "使用 ",
                        code = "on-create",
                        suffix = " 属性控制创建标签的逻辑。",
                    )
                    NativeDynamicTags(
                        value = tags,
                        onUpdateValue = { tags = it },
                        onCreate = { label ->
                            val next = prefixes[seed % prefixes.size] + label
                            seed += 1
                            next
                        },
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeDynamicTags API",
        rows = listOf(
            dynamicTagsPropRow(locale, "value", "List<Any>?", "null", "非 null 自动受控；controlled=true 时 null 表示受控空列表。"),
            dynamicTagsPropRow(locale, "controlled", "Boolean", "false", "显式受控模式，用于表达 value=null。"),
            dynamicTagsPropRow(locale, "defaultValue", "List<Any>", "emptyList()", "只在首次组合初始化非受控值。"),
            DocApiRow("type", "NativeTagType", "Default", "标签类型：default / primary / success / info / warning / error。"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时读取 DynamicTags 全局默认，最终默认 Medium。"),
            DocApiRow("color", "NativeTagColor?", "null", "自定义标签颜色，设置后 type 不再生效。"),
            DocApiRow("round", "Boolean", "false", "是否圆角。"),
            DocApiRow("closable", "Boolean", "true", "是否显示关闭按钮。"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false。"),
            DocApiRow("max", "Int?", "null", "最大标签数量。"),
            DocApiRow("onCreate", "(String) -> Any", "{ it }", "根据输入值创建标签；返回 String 或 NativeDynamicTagsOption。"),
            DocApiRow("renderTag", "Composable slot", "null", "自定义每一个标签的渲染。"),
            DocApiRow("input / trigger", "Composable slot", "null", "替换默认输入元素或触发元素。"),
            DocApiRow("input scope", "NativeDynamicTagsInputScope", "-", "input slot 参数：submit(value)、deactivate()、size、height；disabled 或达到 max 时不会新增标签。"),
            DocApiRow("trigger scope", "NativeDynamicTagsTriggerScope", "-", "trigger slot 参数：activate()、disabled、size、height；自定义触发按钮建议使用 scope.size 和 scope.height。"),
            DocApiRow("NativeDynamicTagsOption", "data class", "-", "对象格式标签值，包含 label 与 value。"),
            DocApiRow("inputModifier / tagModifier", "Modifier", "Modifier", "Compose 扩展：替代 inputStyle / tagStyle 这类 DOM 样式注入。"),
            DocApiRow(
                "style",
                "NativeDynamicTagsStyle",
                "NativeDynamicTagsStyle()",
                "为 root/tag/input/trigger 提供实例级状态样式；tag 状态包含稳定 tagKey、index 与 active/maxReached。",
                descriptionKey = "demo.customization.api.dynamicTags.style",
            ),
            DocApiRow(
                "interactions",
                "NativeDynamicTagsInteractions",
                "NativeDynamicTagsInteractions()",
                "tag resolver 读取稳定 tagKey 与 index；创建、删除或激活先执行，再派发命中 part 与 root。",
                descriptionKey = "demo.customization.api.dynamicTags.interactions",
            ),
            DocApiRow("controller", "NativeDynamicTagsController?", "null", "activate / deactivate 方法；disabled 或达到 max 时不会新增标签。"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateValue", "((List<Any>) -> Unit)?", "null", "标签值变化时回调。"),
            DocApiRow("onChange", "((List<Any>) -> Unit)?", "null", "兼容旧命名；语义与 onUpdateValue 相同。"),
        ),
    )

    DocApiSection(
        title = locale.demoMessage("demo.pages.dynamic-tags.api.usageTitle", fallback = "状态、Controller 与性能"),
        rows = listOf(
            dynamicTagsUsageRow(locale, "stateOwnership", "受控显示始终由 value 决定；交互同时更新非受控 shadow，切回非受控时可延续最近提议。"),
            dynamicTagsUsageRow(locale, "max", "负 max 按 0；达到上限只阻止新增和 activate，不阻止删除或 deactivate。"),
            dynamicTagsUsageRow(locale, "callbacks", "值未变化时不重复触发 onUpdateValue、onChange 或 Form。onChange 仅作兼容。"),
            dynamicTagsUsageRow(locale, "controller", "controller 的 activate 遵守最新 disabled/max 状态；deactivate 始终可关闭输入。最新绑定拥有所有权。"),
            dynamicTagsUsageRow(locale, "platform", "Desktop、Android、Web/Wasm 共用输入/标签流程；自定义 trigger 必须显式呈现 disabled。"),
            dynamicTagsUsageRow(locale, "performance", "保持 value 元素稳定；大量标签或昂贵 renderTag 应由业务分页、折叠或虚拟化。"),
        ),
    )

}

private fun dynamicTagsPropRow(
    locale: NativeLocale,
    key: String,
    type: String,
    defaultValue: String,
    fallback: String,
): DocApiRow = DocApiRow(
    key,
    type,
    defaultValue,
    locale.demoMessage("demo.pages.dynamic-tags.api.props.$key", fallback = fallback),
)

private fun dynamicTagsUsageRow(locale: NativeLocale, key: String, fallback: String): DocApiRow = DocApiRow(
    key,
    "behavior",
    "-",
    locale.demoMessage("demo.pages.dynamic-tags.api.usage.$key", fallback = fallback),
)

private fun dynamicTagsCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

@Composable
private fun DynamicTagsDescription(
    prefix: String,
    code: String,
    suffix: String,
) {
    val palette = NativeThemeDefaults.palette
    Text(
        text = buildAnnotatedString {
            append(demoText(prefix))
            withStyle(
                SpanStyle(
                    background = palette.cardAlt,
                    color = palette.text,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                ),
            ) {
                append(code)
            }
            append(demoText(suffix))
        },
        color = palette.text,
        fontSize = 14.sp,
        lineHeight = 22.sp,
    )
}

private fun dynamicStringTags(vararg labels: String): List<Any> = labels.map { it as Any }

private fun dynamicTagLabel(tag: Any): String {
    return when (tag) {
        is String -> tag
        is NativeDynamicTagsOption -> tag.label
        else -> tag.toString()
    }
}

private fun mailOptions(value: String): List<NativeAutoCompleteEntry> {
    val prefix = value.substringBefore("@")
    val suffix = value.substringAfter("@", "")
    return if (suffix.isNotEmpty()) {
        listOf(NativeAutoCompleteOption("$prefix@$suffix"))
    } else {
        listOf("@gmail.com", "@163.com", "@qq.com").map { NativeAutoCompleteOption(prefix + it) }
    }
}

@Composable
private fun DynamicTagsDocPlusGlyph() {
    val palette = NativeThemeDefaults.palette
    androidx.compose.foundation.Canvas(modifier = Modifier.size(14.dp)) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val arm = size.minDimension * 0.28f
        drawLine(
            color = palette.primary,
            start = androidx.compose.ui.geometry.Offset(centerX - arm, centerY),
            end = androidx.compose.ui.geometry.Offset(centerX + arm, centerY),
            strokeWidth = 1.8.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        drawLine(
            color = palette.primary,
            start = androidx.compose.ui.geometry.Offset(centerX, centerY - arm),
            end = androidx.compose.ui.geometry.Offset(centerX, centerY + arm),
            strokeWidth = 1.8.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
    }
}

private fun basicCode(): String = """
    // 最基础的动态标签输入。
    var tags by remember { mutableStateOf(listOf<Any>("教师", "程序员")) }
    NativeDynamicTags(
        value = tags,
        onUpdateValue = { tags = it },
    )
""".trimIndent()

private fun maxCode(): String = """
    // 通过 max 限制最大标签数。
    var tags by remember { mutableStateOf(listOf<Any>("教师", "程序员")) }
    NativeDynamicTags(
        value = tags,
        onUpdateValue = { tags = it },
        max = 3,
    )
""".trimIndent()

private fun controlledEmptyTagsCode(): String = """
    var tags by remember { mutableStateOf<List<Any>?>(null) }

    NativeDynamicTags(
        value = tags,
        controlled = true,
        onUpdateValue = { tags = it },
    )
""".trimIndent()

private fun formCode(): String = """
    // 在 FormItem 上对标签数量做 change 校验。
    var tags by remember { mutableStateOf(listOf<Any>("教师", "程序员")) }
    NativeForm {
        NativeFormItem(
            path = "tags",
            value = tags,
            showLabel = false,
            rule = NativeFormRule(
                trigger = setOf(NativeFormTrigger.Change),
                validator = { _, value ->
                    if ((value as? List<*>)?.size ?: 0 >= 5) Error("不得超过四个标签") else true
                },
            ),
        ) {
            NativeDynamicTags(value = tags, onUpdateValue = { tags = it })
        }
    }
""".trimIndent()

private fun slotCode(): String = """
    var tags by remember { mutableStateOf(listOf<Any>("教师", "程序员")) }
    var inputValue by remember { mutableStateOf("") }
    NativeDynamicTags(
        value = tags,
        onUpdateValue = { tags = it },
        max = 3,
        input = { scope ->
            NativeAutoComplete(
                value = inputValue,
                onValueChange = { inputValue = it.orEmpty() },
                options = mailOptions(inputValue),
                modifier = Modifier
                    .width(220.dp)
                    .height(scope.height),
                size = scope.size,
                placeholder = "邮箱",
                clearAfterSelect = true,
                onSelect = {
                    scope.submit(it)
                    inputValue = ""
                },
                onBlur = {
                    scope.deactivate()
                    inputValue = ""
                },
            )
        },
        trigger = { scope ->
            NativeButton(
                text = "添加",
                modifier = Modifier.height(scope.height),
                type = NativeButtonType.Primary,
                size = scope.size,
                dashed = true,
                disabled = scope.disabled,
                waveOverflowPadding = 0.dp,
            ) {
                scope.activate()
            }
        },
    )
""".trimIndent()

private fun renderTagCode(): String = """
    // 完全自定义标签渲染与关闭逻辑。
    var tags by remember { mutableStateOf(listOf<Any>("教师", "程序员")) }
    NativeDynamicTags(
        value = tags,
        onUpdateValue = { tags = it },
        renderTag = { tag, index ->
            NativeTag(
                type = if (index < 3) NativeTagType.Success else NativeTagType.Error,
                disabled = index > 3,
                closable = true,
                onClose = {
                    val next = tags.toMutableList()
                    next.removeAt(index)
                    tags = next
                },
            ) {
                NativeTagText(
                    text = when (tag) {
                        is String -> tag
                        is NativeDynamicTagsOption -> tag.label
                        else -> tag.toString()
                    },
                )
            }
        },
    )
""".trimIndent()

private fun optionFormatCode(): String = """
    // 让 onCreate 产出 { label, value } 格式。
    var tags by remember {
        mutableStateOf(
            listOf<Any>(
                NativeDynamicTagsOption("你没见过不等于没有", "hello world 1"),
                NativeDynamicTagsOption("不要给自己设限", "hello world 2"),
            ),
        )
    }
    NativeDynamicTags(
        value = tags,
        onUpdateValue = { tags = it },
        onCreate = { label -> NativeDynamicTagsOption(label = label, value = "v${'$'}label") },
    )
""".trimIndent()

private fun onCreateCode(): String = """
    // 自定义创建逻辑，为新标签追加业务前缀。
    val prefixes = listOf("赋能", "打通", "闭环")
    var seed by remember { mutableStateOf(0) }
    var tags by remember { mutableStateOf(emptyList<Any>()) }
    NativeDynamicTags(
        value = tags,
        onUpdateValue = { tags = it },
        onCreate = { label ->
            val next = prefixes[seed % prefixes.size] + label
            seed += 1
            next
        },
    )
""".trimIndent()

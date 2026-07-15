package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.demo.generated.resources.Res
import xyz.labmem.compose.nativeui.demo.generated.resources.dropdown_render_avatar
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val mentionBasicOptions = listOf(
    NativeMentionOption(value = "07akioni", label = demoStaticText("07akioni")),
    NativeMentionOption(value = "star-kirby", label = "star-kirby"),
    NativeMentionOption(value = "广东路", label = demoStaticText("广东路")),
    NativeMentionOption(
        value = "颐和园路5号",
        label = demoStaticText("颐和园路5号"),
        render = { state ->
            BasicMentionOptionRow(text = state.option.value)
        },
    ),
)

private val mentionUserOptions = listOf(
    NativeMentionOption(value = "07akioni", label = demoStaticText("07akioni")),
    NativeMentionOption(value = "star-kirby", label = "star-kirby"),
    NativeMentionOption(value = "amadeus711", label = demoStaticText("amadeus711")),
)

private val mentionHashOptions = listOf(
    NativeMentionOption(value = "它烫不了你的舌", label = demoStaticText("它烫不了你的舌")),
    NativeMentionOption(value = "也烧不了你的口", label = demoStaticText("也烧不了你的口")),
    NativeMentionOption(value = "喝醉吧", label = demoStaticText("喝醉吧")),
    NativeMentionOption(value = "不要回头", label = demoStaticText("不要回头")),
)

@Composable
fun MentionPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "提及 Mention",
        subtitle = "一年多之前产品经理问我能不能搞这个东西，当时我让他们用多选凑活一下。",
    )


    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                mentionCard(
                    id = "basic",
                    title = "基本用法",
                    description = "如果 label 是回调函数，输入匹配则会根据 value 进行匹配。",
                    code = basicMentionCode(),
                ) {
                    NativeMention(
                        options = mentionBasicOptions,
                        defaultValue = "@",
                        placeholder = demoText("输入 @ 触发提及"),
                    )
                },
                mentionCard(
                    id = "controlled",
                    title = "受控空值",
                    description = "controlled=true 可以把 value=null 明确表示为空输入，而不是回退到 defaultValue。",
                    code = controlledMentionCode(),
                ) {
                    ControlledMentionDemo()
                },
                mentionCard(
                    id = "textarea",
                    title = "文本区域",
                    description = "将 type 设为 textarea。",
                    code = textareaMentionCode(),
                ) {
                    NativeMention(
                        type = NativeMentionType.Textarea,
                        options = mentionBasicOptions,
                        placeholder = demoText("输入 @ 触发提及"),
                    )
                },
                mentionCard(
                    id = "async",
                    title = "远程加载",
                    description = "异步加载选项。",
                    code = asyncMentionCode(),
                ) {
                    AsyncMentionDemo()
                },
                mentionCard(
                    id = "autosize",
                    title = "自动换行",
                    description = "",
                    code = autosizeMentionCode(),
                ) {
                    NativeMention(
                        type = NativeMentionType.Textarea,
                        options = mentionBasicOptions,
                        autosize = NativeMentionAutosize(),
                        placeholder = demoText("输入 @ 触发提及"),
                    )
                },
                mentionCard(
                    id = "form",
                    title = "配合表单",
                    description = "",
                    code = formMentionCode(),
                ) {
                    MentionFormDemo(onPushMessage = onPushMessage)
                },
                mentionCard(
                    id = "renderLabel",
                    title = "控制菜单渲染",
                    description = "如果选项的 label 不是字符串，默认情况下会使用 value 进行匹配。",
                    code = renderLabelMentionCode(),
                ) {
                    NativeMention(
                        options = mentionUserOptions,
                        placeholder = demoText("输入 @ 触发提及"),
                        renderLabel = { state ->
                            MentionAvatarOptionRow(text = state.option.value)
                        },
                    )
                },
                mentionCard(
                    id = "customPrefix",
                    title = "自定义触发字符",
                    description = "使用 prefix 设定触发字符。",
                    code = customPrefixMentionCode(),
                ) {
                    CustomPrefixMentionDemo()
                },
                mentionCard(
                    id = "manual",
                    title = "手动 Focus 和 Blur",
                    description = "可能你想要手动 focus 和 blur。",
                    code = manualTriggerMentionCode(),
                ) {
                    ManualTriggerMentionDemo()
                },
                mentionCard(
                    id = "status",
                    title = "验证状态",
                    description = "输入的验证状态可以脱离表单使用。",
                    code = statusMentionCode(),
                ) {
                    MentionStatusDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "NativeMention API",
        rows = listOf(
            DocApiRow(
                "style",
                "NativeMentionStyle",
                "NativeMentionStyle()",
                "为 input 与 popup menu/option/loading/empty 提供实例级 part 样式，状态包含 pending 与 activePrefix。",
                descriptionKey = "demo.customization.api.mention.style",
            ),
            DocApiRow(
                "interactions",
                "NativeMentionInteractions",
                "NativeMentionInteractions()",
                "option 使用 value identity；内置插入先执行，再派发 option 与 menu，禁用项不派发操作事件。",
                descriptionKey = "demo.customization.api.mention.interactions",
            ),
            DocApiRow("options", "List<NativeMentionOption>", "emptyList()", "提及选项列表。"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰。"),
            DocApiRow("autosize", "NativeMentionAutosize?", "null", "textarea 自动增高配置；null 表示关闭。"),
            DocApiRow("type", "NativeMentionType", "Text", "输入框类型：Text 或 Textarea。"),
            DocApiRow("separator", "String", "\" \"", "选中提及项后追加的分隔字符，当前按单字符使用。"),
            DocApiRow("bordered", "Boolean?", "null", "显式值优先；null 时读取 Input 全局默认，最终默认 true。"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false。"),
            mentionApiRow("stateOwnership", "value / defaultValue / controlled", "String? / String / Boolean", "null / \"\" / false", "value 非空时自动受控；controlled=true + value=null 表示受控空值；否则由 defaultValue 初始化内部状态。"),
            DocApiRow("loading", "Boolean", "false", "菜单是否显示加载状态。"),
            mentionApiRow("prefix", "prefix", "String / List<String>", "\"@\"", "触发前缀支持单值、多值、多字符和 emoji；重叠前缀以离光标最近且最长者为准。"),
            DocApiRow("placeholder", "String", "\"\"", "占位文本。"),
            DocApiRow("placement", "NativeMentionPlacement", "BottomStart", "菜单弹出位置。"),
            mentionApiRow("menuMaxHeight", "menuMaxHeight", "Dp", "224.dp", "负值按 0.dp，最终仍受主题 menuMaxOptionCount 上限约束。"),
            mentionApiRow("menuScrollConfig", "menuScrollConfig", "NativeMentionMenuScrollConfig", "enabled=true, width=4.dp", "宽度负值按 0.dp；鼠标 hover 或触摸滚动期间显示。"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem 或 Input 全局默认，最终默认 Medium。"),
            DocApiRow("status", "NativeStatus?", "null", "显式值优先；null 时继承 FormItem 校验状态，最终默认 Default。"),
            DocApiRow("renderLabel", "@Composable (NativeMentionRenderState) -> Unit", "null", "自定义菜单项标签渲染。"),
            DocApiRow("filter", "(String, NativeMentionOption) -> Boolean", "内置 startsWith 过滤", "根据 pattern 决定显示哪些选项。"),
            DocApiRow("empty", "@Composable (() -> Unit)?", "null", "菜单无数据时的自定义 slot。"),
            mentionApiRow("controllerOwnership", "controller", "NativeMentionController?", "null", "提供 focus/blur；一个 controller 只绑定一个活动 Mention，旧 owner 释放不会清理新 owner。"),
            mentionApiRow("caretAnchor", "caret popup anchor", "physical pixels", "-", "单行横向滚动与 textarea 纵向滚动都会从光标坐标扣除，弹层跟随可见光标。"),
            mentionApiRow("fontScale", "font scale", "platform density", "-", "行高先按 sp 与系统 fontScale 转为 dp，Android 大字体不会被固定 textarea 高度裁切。"),
            mentionApiRow("keyboard", "keyboard", "Up / Down / Enter / Escape", "-", "跳过 disabled 并循环；pending 只在离开视口时滚动，不会每次强制置顶。"),
            mentionApiRow("performance", "performance", "guidance", "-", "菜单 LazyColumn；filter 改变会立即重算；label 宽度按 options 缓存；远程请求需自行取消旧任务。"),
            mentionApiRow("platform", "Desktop / Android / Web", "behavior", "-", "三端共享解析与插入；触屏以 pressed 反馈选择，滚动期间显示 scrollbar；软 IME 不等同方向键导航。"),
            DocApiRow("scrollbar-props", "-", "-", "已用 menuScrollConfig 表达，不暴露 DOM 滚动条 props。"),
            DocApiRow("to", "-", "-", "Web/DOM 专属容器挂载能力；Compose Desktop 当前不提供 1:1 对应。"),
            DocApiRow("internal-debug", "-", "-", "Naive UI 内部调试属性，Compose 侧不作为公开 API。"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateValue", "((String) -> Unit)?", "null", "输入值变化时触发。"),
            mentionApiRow("onUpdateShow", "onUpdateShow", "((Boolean) -> Unit)?", "null", "菜单显示状态变化时通知；它不是受控 show 参数。"),
            DocApiRow("onSearch", "((String, String) -> Unit)?", "null", "pattern 或 prefix 变化时触发。"),
            DocApiRow("onSelect", "((NativeMentionOption, String) -> Unit)?", "null", "选中菜单项时触发。"),
            DocApiRow("onFocus / onBlur", "((NativeMentionFocusEvent) -> Unit)?", "null", "输入框 focus / blur 时触发；Compose 侧事件携带当前值与输入类型。"),
        ),
    )

    DocApiSection(
        title = "NativeMentionOption API",
        rows = listOf(
            DocApiRow("value", "String", "-", "选项值，同时也是插入输入框的文本。"),
            DocApiRow("label", "String", "value", "默认展示文本。"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用该选项。"),
            DocApiRow("render", "@Composable (NativeMentionRenderState) -> Unit", "null", "对单个选项做自定义渲染。"),
        ),
    )

    DocApiSection(
        title = "NativeMentionRenderState API",
        rows = listOf(
            DocApiRow("option", "NativeMentionOption", "-", "当前渲染的选项。"),
            DocApiRow("highlighted", "Boolean", "-", "当前选项是否处于 pending / hover 高亮状态。"),
            DocApiRow("onSelect", "() -> Unit", "-", "自定义渲染中主动选择当前选项。"),
        ),
    )

    DocApiSection(
        title = "NativeMentionFocusEvent API",
        rows = listOf(
            DocApiRow("value", "String", "-", "focus / blur 触发时输入框中的文本。"),
            DocApiRow("type", "NativeMentionType", "-", "当前输入框类型。"),
        ),
    )

    DocApiSection(
        title = "NativeMentionAutosize API",
        rows = listOf(
            DocApiRow("minRows", "Int?", "null", "自动换行时的最小行数；空值时默认按一行起。"),
            DocApiRow("maxRows", "Int?", "null", "自动换行时的最大行数。"),
        ),
    )

    DocApiSection(
        title = "NativeMentionMenuScrollConfig API",
        rows = listOf(
            DocApiRow("enabled", "Boolean", "true", "菜单内容超出时是否显示滚动条。"),
            DocApiRow("width", "Dp", "4.dp", "滚动条宽度。"),
        ),
    )

    DocApiSection(
        title = "NativeMentionController API",
        rows = listOf(
            DocApiRow("focus", "() -> Unit", "-", "聚焦 Mention 输入框。"),
            DocApiRow("blur", "() -> Unit", "-", "使 Mention 失焦并关闭菜单。"),
        ),
    )

    DocApiSection(
        title = "NativeMentionType",
        rows = listOf(
            DocApiRow("Text", "-", "-", "单行输入。"),
            DocApiRow("Textarea", "-", "-", "多行文本区域。"),
        ),
    )

    DocApiSection(
        title = "NativeMentionPlacement",
        rows = listOf(
            DocApiRow("TopStart / Top / TopEnd", "-", "-", "菜单显示在光标上方。"),
            DocApiRow("BottomStart / Bottom / BottomEnd", "-", "-", "菜单显示在光标下方。"),
            DocApiRow("LeftStart / Left / LeftEnd", "-", "-", "菜单显示在光标左侧。"),
            DocApiRow("RightStart / Right / RightEnd", "-", "-", "菜单显示在光标右侧。"),
        ),
    )

}

@Composable
private fun ControlledMentionDemo() {
    var value by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NativeMention(
            value = value,
            controlled = true,
            onUpdateValue = { value = it },
            options = mentionBasicOptions,
            defaultValue = "@ignored",
            placeholder = NativeThemeDefaults.locale.demoMessage(
                "demo.mention.samples.controlledPlaceholder",
                fallback = "受控空值",
            ),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NativeButton(
                text = NativeThemeDefaults.locale.demoMessage("demo.mention.samples.trigger", fallback = "触发 @"),
                onClick = { value = "@" },
            )
            NativeButton(
                text = NativeThemeDefaults.locale.demoMessage("demo.mention.samples.clear", fallback = "清空"),
                onClick = { value = null },
            )
        }
    }
}

@Composable
private fun AsyncMentionDemo() {
    val scope = rememberCoroutineScope()
    var searchJob by remember { mutableStateOf<Job?>(null) }
    var loading by remember { mutableStateOf(false) }
    var options by remember { mutableStateOf<List<NativeMentionOption>>(emptyList()) }

    NativeMention(
        options = options,
        defaultValue = "@",
        loading = loading,
        placeholder = demoText("输入 @ 触发异步搜索"),
        onSearch = { pattern, _ ->
            searchJob?.cancel()
            loading = true
            searchJob = scope.launch {
                delay(1500)
                options = listOf("它烫不了你的舌", "也烧不了你的口", "喝醉吧", "不要回头").map {
                    NativeMentionOption(
                        value = pattern + it,
                        label = pattern + it,
                    )
                }
                loading = false
            }
        },
    )
}

@Composable
private fun MentionFormDemo(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
) {
    val scope = rememberCoroutineScope()
    val formController = rememberNativeFormController()
    var cool by remember { mutableStateOf("") }
    var veryCool by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeForm(controller = formController) {
            NativeFormItem(
                label = demoStaticText("Cool"),
                path = "cool",
                value = cool,
                rule = NativeFormRule(
                    required = true,
                    message = demoStaticText("Cool is required"),
                    trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur),
                ),
            ) { state ->
                NativeMention(
                    value = cool,
                    onUpdateValue = {
                        cool = it
                        state.requestValidation(NativeFormTrigger.Input)
                    },
                    onBlur = { _ -> state.requestValidation(NativeFormTrigger.Blur) },
                    options = mentionUserOptions,
                    status = state.inputStatus,
                    disabled = state.disabled,
                )
            }

            NativeFormItem(
                label = demoStaticText("Very Cool"),
                path = "veryCool",
                value = veryCool,
                rule = NativeFormRule(
                    trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur),
                    validator = { _, value ->
                        if ((value as? String).orEmpty().contains("@07akioni")) {
                            true
                        } else {
                            Error("07akioni should be very cool!")
                        }
                    },
                ),
            ) { state ->
                NativeMention(
                    value = veryCool,
                    onUpdateValue = {
                        veryCool = it
                        state.requestValidation(NativeFormTrigger.Input)
                    },
                    onBlur = { _ -> state.requestValidation(NativeFormTrigger.Blur) },
                    type = NativeMentionType.Textarea,
                    options = mentionUserOptions,
                    status = state.inputStatus,
                    disabled = state.disabled,
                )
            }
        }

        NativeButton(text = demoText("校验")) {
            scope.launch {
                val result = formController.validate()
                onPushMessage?.invoke(
                    NativeMessageItem(
                        id = 0L,
                        content = if (result.valid) "校验通过" else "校验失败",
                        type = if (result.valid) NativeMessageType.Success else NativeMessageType.Error,
                    ),
                )
            }
        }
    }
}

@Composable
private fun CustomPrefixMentionDemo() {
    var options by remember { mutableStateOf<List<NativeMentionOption>>(emptyList()) }

    NativeMention(
        options = options,
        prefix = listOf("@", "#"),
        placeholder = demoText("输入 @ 或 # 触发提及"),
        onSearch = { _, prefix ->
            options = if (prefix == "@") mentionBasicOptions else mentionHashOptions
        },
    )
}

@Composable
private fun ManualTriggerMentionDemo() {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeMentionController()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeMention(
            controller = controller,
            options = mentionBasicOptions,
            defaultValue = "@",
            modifier = Modifier.weight(1f),
        )

        NativeButton(text = demoText("聚焦后一秒失焦")) {
            controller.focus()
            scope.launch {
                delay(1000)
                controller.blur()
            }
        }
    }
}

@Composable
private fun MentionStatusDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeMention(status = NativeStatus.Warning, placeholder = demoStaticText("Warning"))
        NativeMention(status = NativeStatus.Error, placeholder = demoStaticText("Error"))
    }
}

@Composable
private fun BasicMentionOptionRow(
    text: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DemoXIcon(
            key = "ionicons5:TelescopeOutline",
            size = 18.dp,
            tint = NativeThemeDefaults.palette.text,
        )
        Text(
            text = text,
            color = NativeThemeDefaults.palette.text,
            fontSize = 14.sp,
        )
    }
}

@Composable
private fun MentionAvatarOptionRow(
    text: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(24.dp)) {
            Image(
                painter = painterResource(Res.drawable.dropdown_render_avatar),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape),
            )
        }
        Text(
            text = text,
            color = NativeThemeDefaults.palette.text,
            fontSize = 14.sp,
        )
    }
}

private fun mentionCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = "demo.mention.demos.$id.title",
    descriptionKey = "demo.mention.demos.$id.description",
    content = {
        content()
    },
)

private fun mentionApiRow(
    id: String,
    name: String,
    type: String,
    defaultValue: String,
    description: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = description,
    descriptionKey = "demo.mention.api.rows.$id",
)

private fun basicMentionCode(): String = """
    val options = listOf(
        NativeMentionOption(value = "07akioni", label = "07akioni"),
        NativeMentionOption(value = "star-kirby", label = "star-kirby"),
        NativeMentionOption(value = "广东路", label = "广东路"),
        NativeMentionOption(
            value = "颐和园路5号",
            label = "颐和园路5号",
            // option.render 只影响当前选项；全局 renderLabel 会优先接管菜单渲染。
            render = { state ->
                BasicMentionOptionRow(text = state.option.value)
            },
        ),
    )

    NativeMention(
        options = options,
        defaultValue = "@",
        placeholder = "输入 @ 触发提及",
    )
""".trimIndent()

private fun controlledMentionCode(): String = """
    var value by remember { mutableStateOf<String?>(null) }

    NativeMention(
        value = value,
        controlled = true,
        onUpdateValue = { value = it },
        options = mentionBasicOptions,
        // 即使 defaultValue 非空，受控 null 仍明确显示为空。
        defaultValue = "@ignored",
    )
""".trimIndent()

private fun textareaMentionCode(): String = """
    NativeMention(
        // Naive UI 使用 type="textarea"；Compose 侧使用枚举表达。
        type = NativeMentionType.Textarea,
        options = mentionBasicOptions,
        placeholder = "输入 @ 触发提及",
    )
""".trimIndent()

private fun asyncMentionCode(): String = """
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var options by remember { mutableStateOf<List<NativeMentionOption>>(emptyList()) }

    NativeMention(
        options = options,
        defaultValue = "@",
        loading = loading,
        placeholder = "输入 @ 触发异步搜索",
        // pattern 是 prefix 后的输入内容，prefix 是当前触发字符。
        onSearch = { pattern, _ ->
            scope.launch {
                loading = true
                delay(1500)
                options = listOf("它烫不了你的舌", "也烧不了你的口", "喝醉吧", "不要回头").map {
                    NativeMentionOption(
                        value = pattern + it,
                        label = pattern + it,
                    )
                }
                loading = false
            }
        },
    )
""".trimIndent()

private fun autosizeMentionCode(): String = """
    NativeMention(
        type = NativeMentionType.Textarea,
        options = mentionBasicOptions,
        // null 表示关闭自动增高；NativeMentionAutosize() 对应 Naive UI 的 autosize。
        autosize = NativeMentionAutosize(),
        placeholder = "输入 @ 触发提及",
    )
""".trimIndent()

private fun formMentionCode(): String = """
    val formController = rememberNativeFormController()
    var cool by remember { mutableStateOf("") }

    NativeForm(controller = formController) {
        NativeFormItem(
            label = "Cool",
            path = "cool",
            value = cool,
            rule = NativeFormRule(
                required = true,
                message = "Cool is required",
                trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur),
            ),
        ) { state ->
            NativeMention(
                value = cool,
                onUpdateValue = {
                    cool = it
                    // 和 Naive UI 一样，输入变化会触发表单 input 校验。
                    state.requestValidation(NativeFormTrigger.Input)
                },
                onBlur = { _ -> state.requestValidation(NativeFormTrigger.Blur) },
                options = mentionUserOptions,
                status = state.inputStatus,
                disabled = state.disabled,
            )
        }
    }
""".trimIndent()

private fun renderLabelMentionCode(): String = """
    NativeMention(
        options = mentionUserOptions,
        // renderLabel 作用于整个菜单，适合统一渲染头像、图标等复杂项。
        renderLabel = { state ->
            MentionAvatarOptionRow(text = state.option.value)
        },
    )
""".trimIndent()

private fun customPrefixMentionCode(): String = """
    var options by remember { mutableStateOf<List<NativeMentionOption>>(emptyList()) }

    NativeMention(
        options = options,
        prefix = listOf("@", "#"),
        placeholder = "输入 @ 或 # 触发提及",
        // 根据触发前缀切换选项来源。
        onSearch = { _, prefix ->
            options = if (prefix == "@") mentionBasicOptions else mentionHashOptions
        },
    )
""".trimIndent()

private fun manualTriggerMentionCode(): String = """
    val controller = rememberNativeMentionController()
    val scope = rememberCoroutineScope()

    NativeMention(
        controller = controller,
        options = mentionBasicOptions,
        defaultValue = "@",
    )

    NativeButton(text = "聚焦后一秒失焦") {
        controller.focus()
        scope.launch {
            // 对齐 Naive UI ref.focus() 后延时 blur() 的示例。
            delay(1000)
            controller.blur()
        }
    }
""".trimIndent()

private fun statusMentionCode(): String = """
    NativeMention(
        status = NativeStatus.Warning,
        placeholder = "Warning",
    )

    NativeMention(
        status = NativeStatus.Error,
        placeholder = "Error",
    )
""".trimIndent()

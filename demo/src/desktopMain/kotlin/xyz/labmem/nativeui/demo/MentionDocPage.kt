package xyz.labmem.nativeui.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.demo.generated.resources.Res
import try_compose_desktop.demo.generated.resources.dropdown_render_avatar
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeForm
import xyz.labmem.nativeui.components.NativeFormItem
import xyz.labmem.nativeui.components.NativeFormRule
import xyz.labmem.nativeui.components.NativeFormTrigger
import xyz.labmem.nativeui.components.NativeMention
import xyz.labmem.nativeui.components.NativeMentionAutosize
import xyz.labmem.nativeui.components.NativeMentionMenuScrollConfig
import xyz.labmem.nativeui.components.NativeMentionOption
import xyz.labmem.nativeui.components.NativeMentionType
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.rememberNativeFormController
import xyz.labmem.nativeui.components.rememberNativeMentionController
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val mentionBasicOptions = listOf(
    NativeMentionOption(value = "07akioni", label = "07akioni"),
    NativeMentionOption(value = "star-kirby", label = "star-kirby"),
    NativeMentionOption(value = "广东路", label = "广东路"),
    NativeMentionOption(
        value = "颐和园路 5 号",
        label = "颐和园路 5 号",
        render = { state ->
            BasicMentionOptionRow(text = state.option.value)
        },
    ),
)

private val mentionUserOptions = listOf(
    NativeMentionOption(value = "07akioni", label = "07akioni"),
    NativeMentionOption(value = "star-kirby", label = "star-kirby"),
    NativeMentionOption(value = "amadeus711", label = "amadeus711"),
)

private val mentionHashOptions = listOf(
    NativeMentionOption(value = "今天也要早睡", label = "今天也要早睡"),
    NativeMentionOption(value = "也要按时吃饭", label = "也要按时吃饭"),
    NativeMentionOption(value = "喝醉吧", label = "喝醉吧"),
    NativeMentionOption(value = "不要回头", label = "不要回头"),
)

@Composable
fun MentionPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "提及 Mention",
        subtitle = "在文本中快速插入 @用户 或其他前缀提及。",
    )

    DocIntroSection(
        summary = "本页按 naive-ui Mention 的 zhCN demo 顺序整理：基础、文本区域、异步加载、自动换行、表单、自定义渲染、自定义触发字符、手动 focus/blur 和状态。",
        notes = listOf(
            "Compose 版保留了按光标位置识别前缀、过滤选项、插入提及内容这些核心逻辑。",
            "prefix 在公开 API 中按 Compose 习惯收口为 String 或 List<String>，不做弱类型 DOM 透传。",
            "to 这类 Web/DOM 专属挂载能力不直接照搬；菜单滚动能力改由 menuMaxHeight 和 menuScrollConfig 提供。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对照 naive-ui Mention zhCN demo") {
        DocCardGrid {
            listOf(
                mentionCard(
                    title = "基础用法",
                    description = "最基础的提及输入。最后一项演示了单个 option 的自定义渲染。",
                    code = basicMentionCode(),
                ) {
                    NativeMention(
                        options = mentionBasicOptions,
                        defaultValue = "@",
                        placeholder = "输入 @ 触发提及",
                    )
                },
                mentionCard(
                    title = "文本区域",
                    description = "将 type 设为 textarea。普通文本区域保持可拖动，和项目里的 textarea 一致。",
                    code = textareaMentionCode(),
                ) {
                    NativeMention(
                        type = NativeMentionType.Textarea,
                        options = mentionBasicOptions,
                        placeholder = "输入 @ 触发提及",
                    )
                },
                mentionCard(
                    title = "异步加载",
                    description = "通过 onSearch 异步刷新选项，并显示 loading 状态。",
                    code = asyncMentionCode(),
                ) {
                    AsyncMentionDemo()
                },
                mentionCard(
                    title = "自动换行",
                    description = "文本区域可以通过 autosize 自动增高。这个模式默认最小一行，对齐 naive-ui。",
                    code = autosizeMentionCode(),
                ) {
                    NativeMention(
                        type = NativeMentionType.Textarea,
                        options = mentionBasicOptions,
                        autosize = NativeMentionAutosize(),
                        placeholder = "输入 @ 触发提及",
                    )
                },
                mentionCard(
                    title = "配合表单",
                    description = "和 Form 组合使用，校验触发时机沿用项目已有表单能力。",
                    code = formMentionCode(),
                ) {
                    MentionFormDemo(onPushMessage = onPushMessage)
                },
                mentionCard(
                    title = "控制菜单渲染",
                    description = "通过 renderLabel 自定义菜单项渲染。",
                    code = renderLabelMentionCode(),
                ) {
                    NativeMention(
                        options = mentionUserOptions,
                        placeholder = "输入 @ 触发提及",
                        renderLabel = { state ->
                            MentionAvatarOptionRow(text = state.option.value)
                        },
                    )
                },
                mentionCard(
                    title = "自定义触发字符",
                    description = "通过 prefix 指定多个触发字符，并根据前缀切换选项来源。",
                    code = customPrefixMentionCode(),
                ) {
                    CustomPrefixMentionDemo()
                },
                mentionCard(
                    title = "手动 Focus 和 Blur",
                    description = "通过 controller 手动触发 focus 和 blur。",
                    code = manualTriggerMentionCode(),
                ) {
                    ManualTriggerMentionDemo()
                },
                mentionCard(
                    title = "验证状态",
                    description = "Mention 也可以脱离表单单独展示 warning 和 error 状态。",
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
            DocApiRow("options", "List<NativeMentionOption>", "emptyList()", "提及选项列表。"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰。"),
            DocApiRow("autosize", "NativeMentionAutosize?", "null", "textarea 自动增高配置；null 表示关闭。"),
            DocApiRow("type", "NativeMentionType", "Text", "输入框类型：Text 或 Textarea。"),
            DocApiRow("separator", "String", "\" \"", "选中提及项后追加的分隔字符，当前按单字符使用。"),
            DocApiRow("bordered", "Boolean", "true", "是否显示边框。"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用输入。"),
            DocApiRow("value / defaultValue", "String? / String", "null / \"\"", "受控值和非受控默认值。"),
            DocApiRow("loading", "Boolean", "false", "菜单是否显示加载状态。"),
            DocApiRow("prefix", "String / List<String>", "\"@\"", "触发提及的前缀；支持单值和多值。"),
            DocApiRow("placeholder", "String", "\"\"", "占位文本。"),
            DocApiRow("placement", "NativeMentionPlacement", "BottomStart", "菜单弹出位置。"),
            DocApiRow("menuMaxHeight", "Dp", "224.dp", "菜单最大高度。"),
            DocApiRow("menuScrollConfig", "NativeMentionMenuScrollConfig", "enabled=true, width=4.dp", "Compose 化菜单滚动条配置。"),
            DocApiRow("size", "NativeSize", "Medium", "组件尺寸，沿用项目通用尺寸体系。"),
            DocApiRow("status", "NativeStatus", "Default", "状态色，支持 Success / Warning / Error。"),
            DocApiRow("renderLabel", "@Composable (NativeMentionRenderState) -> Unit", "null", "自定义菜单项标签渲染。"),
            DocApiRow("filter", "(String, NativeMentionOption) -> Boolean", "内置 startsWith 过滤", "根据 pattern 决定显示哪些选项。"),
            DocApiRow("empty", "@Composable (() -> Unit)?", "null", "菜单无数据时的自定义内容。"),
            DocApiRow("controller", "NativeMentionController?", "null", "提供 focus() / blur()。"),
            DocApiRow("to", "-", "-", "Web/DOM 专属容器挂载能力；Compose Desktop 当前不提供 1:1 对应。"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateValue", "((String) -> Unit)?", "null", "输入值变化时触发。"),
            DocApiRow("onUpdateShow", "((Boolean) -> Unit)?", "null", "菜单显示状态变化时触发。"),
            DocApiRow("onSearch", "((String, String) -> Unit)?", "null", "pattern 或 prefix 变化时触发。"),
            DocApiRow("onSelect", "((NativeMentionOption, String) -> Unit)?", "null", "选中菜单项时触发。"),
            DocApiRow("onFocus / onBlur", "((NativeMentionFocusEvent) -> Unit)?", "null", "输入框 focus / blur 时触发。"),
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

    DocSummarySection(
        summary = "Mention demo 页现在只展示 Compose 侧真实可用能力，示例顺序和 naive-ui 一致，差异项集中在 Web 容器挂载与 DOM 专属属性。",
        highlights = listOf(
            "基础提及、文本区域、自动换行、异步搜索、表单联动、自定义渲染、多前缀触发和 controller 都已覆盖。",
            "普通 textarea 版 Mention 支持拖动缩放；autosize 模式改为默认一行起步，对齐 naive-ui。",
            "scrollbarProps 已收敛为 menuMaxHeight 和 menuScrollConfig，不再直接照搬 Web API 名称。",
        ),
    )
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
        placeholder = "输入 @ 触发异步搜索",
        onSearch = { pattern, _ ->
            searchJob?.cancel()
            loading = true
            searchJob = scope.launch {
                delay(1500)
                options = listOf("今天也要早睡", "也要按时吃饭", "喝醉吧", "不要回头").map {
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
                        state.requestValidation(NativeFormTrigger.Input)
                    },
                    onBlur = { _ -> state.requestValidation(NativeFormTrigger.Blur) },
                    options = mentionUserOptions,
                    status = state.inputStatus,
                    disabled = state.disabled,
                )
            }

            NativeFormItem(
                label = "Very Cool",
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

        NativeButton(text = "校验") {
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
        placeholder = "输入 @ 或 # 触发提及",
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

        NativeButton(text = "聚焦后一秒失焦") {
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
        NativeMention(status = NativeStatus.Warning, placeholder = "Warning")
        NativeMention(status = NativeStatus.Error, placeholder = "Error")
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
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = code,
    content = {
        content()
    },
)

private fun basicMentionCode(): String = """
    val options = listOf(
        NativeMentionOption(value = "07akioni", label = "07akioni"),
        NativeMentionOption(value = "star-kirby", label = "star-kirby"),
        NativeMentionOption(value = "广东路", label = "广东路"),
        NativeMentionOption(
            value = "颐和园路 5 号",
            label = "颐和园路 5 号",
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

private fun textareaMentionCode(): String = """
    NativeMention(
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
        onSearch = { pattern, _ ->
            scope.launch {
                loading = true
                delay(1500)
                options = listOf("今天也要早睡", "也要按时吃饭", "喝醉吧", "不要回头").map {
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

package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeForm
import xyz.labmem.nativeui.components.NativeFormItem
import xyz.labmem.nativeui.components.NativeFormRule
import xyz.labmem.nativeui.components.NativeFormTrigger
import xyz.labmem.nativeui.components.NativeMention
import xyz.labmem.nativeui.components.NativeMentionController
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
    NativeMentionOption(label = "07akioni", value = "07akioni"),
    NativeMentionOption(label = "star-kirby", value = "star-kirby"),
    NativeMentionOption(label = "广东路", value = "广东路"),
    NativeMentionOption(
        label = "颐和园路5号",
        value = "颐和园路5号",
        render = { option ->
            MentionOptionRow(
                iconKey = mentionAvatar(option.value),
                text = option.value,
            )
        },
    ),
)

private val mentionUserOptions = listOf(
    NativeMentionOption(label = "07akioni", value = "07akioni"),
    NativeMentionOption(label = "star-kirby", value = "star-kirby"),
    NativeMentionOption(label = "amadeus711", value = "amadeus711"),
)

private val mentionHashOptions = listOf(
    NativeMentionOption(label = "它烫不了你的舌", value = "它烫不了你的舌"),
    NativeMentionOption(label = "也烧不了你的口", value = "也烧不了你的口"),
    NativeMentionOption(label = "喝醉吧", value = "喝醉吧"),
    NativeMentionOption(label = "不要回头", value = "不要回头"),
)

@Composable
fun MentionPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "提及 Mention",
        subtitle = "按 Naive UI mention 的 zhCN demo 顺序实现，覆盖基础提及、文本域、异步加载、自动换行、表单、渲染、自定义触发字符、手动 focus 与状态。",
    )

    DocIntroSection(
        summary = "NativeMention 复用现有输入框样式和下拉面板能力，核心交互按 Naive UI 的提及组件实现：根据光标位置识别前缀、按选项替换提及片段、支持文本域、异步搜索与手动 focus/blur。",
        notes = listOf(
            "触发字符支持单个或多个前缀；Compose 侧当前统一使用 List<String> 传入。",
            "DOM 专属的 to、scrollbarProps 当前没有 1:1 搬运，桌面端分别由 Popup 和内置滚动列表承担。",
            "renderLabel 与每个选项自身的 render 都可用；如果自定义渲染不参与字符串匹配，建议保留 value 作为过滤依据。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI mention zhCN demo") {
        DocCardGrid {
            listOf(
                mentionCard(
                    title = "基础用法",
                    description = "最基础的提及输入。最后一个选项演示自定义选项渲染，同时保留 value 参与过滤。",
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
                    description = "将 type 设为 textarea。",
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
                    description = "文本区域可通过 autosize 自动撑高。",
                    code = autosizeMentionCode(),
                ) {
                    NativeMention(
                        type = NativeMentionType.Textarea,
                        options = mentionBasicOptions,
                        autosize = true,
                        minRows = 3,
                        maxRows = 6,
                        placeholder = "输入 @ 触发提及",
                    )
                },
                mentionCard(
                    title = "配合表单",
                    description = "与 Form 组合使用，规则和触发时机对齐 Naive UI demo。",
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
                        renderLabel = { option ->
                            MentionOptionRow(
                                iconKey = mentionAvatar(option.value),
                                text = option.value,
                            )
                        },
                    )
                },
                mentionCard(
                    title = "自定义触发字符",
                    description = "通过 prefix 指定多个触发字符，并根据不同前缀切换选项源。",
                    code = customPrefixMentionCode(),
                ) {
                    CustomPrefixMentionDemo()
                },
                mentionCard(
                    title = "手动 Focus & Blur",
                    description = "通过 controller 手动 focus 和 blur。",
                    code = manualTriggerMentionCode(),
                ) {
                    ManualTriggerMentionDemo()
                },
                mentionCard(
                    title = "验证状态",
                    description = "Mention 可以脱离表单单独展示 warning 和 error 状态。",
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
            DocApiRow("type", "NativeMentionType", "Text", "输入框类型：Text 或 Textarea。"),
            DocApiRow("autosize", "Boolean", "false", "仅 textarea 模式生效，自动撑高。"),
            DocApiRow("minRows / maxRows", "Int", "3 / 6", "autosize 或多行模式下的最小、最大行数。"),
            DocApiRow("separator", "String", "\" \"", "选中提及项后插入的分隔字符；当前仅支持单字符。"),
            DocApiRow("prefix", "List<String>", "listOf(\"@\")", "触发提及的前缀字符列表。"),
            DocApiRow("loading", "Boolean", "false", "菜单是否展示加载状态。"),
            DocApiRow("renderLabel", "Composable?", "null", "自定义菜单项渲染。"),
            DocApiRow("filter", "(String, NativeMentionOption) -> Boolean", "内置 startsWith 过滤", "根据 pattern 决定展示哪些选项。"),
            DocApiRow("status", "NativeStatus", "Default", "支持 Warning / Error / Success。"),
            DocApiRow("placement", "NativeMentionPlacement", "BottomStart", "菜单弹出位置。"),
            DocApiRow("controller", "NativeMentionController?", "null", "提供 focus() / blur()。"),
            DocApiRow("bordered", "Boolean", "true", "是否显示边框。"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用输入。"),
            DocApiRow("value / defaultValue", "String? / String", "null / \"\"", "受控值与非受控默认值。"),
            DocApiRow("placeholder", "String", "\"\"", "占位文本。"),
            DocApiRow("to / scrollbarProps", "未实现", "-", "浏览器 DOM / Teleport 专属 API，Compose Desktop 当前未提供 1:1 对应。"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateValue", "((String) -> Unit)?", "null", "输入值变化时触发。"),
            DocApiRow("onUpdateShow", "((Boolean) -> Unit)?", "null", "菜单显隐变化时触发。"),
            DocApiRow("onSearch", "((String, String) -> Unit)?", "null", "搜索 pattern 或前缀变化时触发。"),
            DocApiRow("onSelect", "((NativeMentionOption, String) -> Unit)?", "null", "选中菜单项时触发。"),
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "输入框 focus / blur 时触发。"),
        ),
    )

    DocApiSection(
        title = "NativeMentionOption API",
        rows = listOf(
            DocApiRow("value", "String", "-", "选项值，同时也是替换进输入框的文本。"),
            DocApiRow("label", "String", "value", "默认展示文本。"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用此选项。"),
            DocApiRow("render", "Composable?", "null", "对单个选项做自定义渲染。"),
        ),
    )

    DocApiSection(
        title = "NativeMentionController API",
        rows = listOf(
            DocApiRow("focus", "() -> Unit", "-", "聚焦 Mention 输入框。"),
            DocApiRow("blur", "() -> Unit", "-", "使 Mention 输入框失焦并关闭菜单。"),
        ),
    )

    DocSummarySection(
        summary = "Mention 当前已覆盖 Naive UI zhCN demo 的 9 张卡片与主 API。核心差异只剩浏览器专属 DOM 参数，没有额外引入非必要的 Compose 分支。",
        highlights = listOf(
            "基础提及、文本域、自动换行、异步搜索与表单联动都已接通。",
            "controller.focus / blur 与 renderLabel、prefix 多前缀能力已实现。",
            "to、scrollbarProps 这类 DOM 专属能力保留为未实现项并在 API 中说明。",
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
                options = listOf("它烫不了你的舌", "也烧不了你的口", "喝醉吧", "不要回头").map {
                    NativeMentionOption(label = pattern + it, value = pattern + it)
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

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
                    onBlur = { state.requestValidation(NativeFormTrigger.Blur) },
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
                    onBlur = { state.requestValidation(NativeFormTrigger.Blur) },
                    type = NativeMentionType.Textarea,
                    options = mentionUserOptions,
                    status = state.inputStatus,
                    disabled = state.disabled,
                )
            }
        }
        NativeButton(text = "Validate") {
            scope.launch {
                val result = formController.validate()
                onPushMessage?.invoke(
                    NativeMessageItem(
                        id = 0L,
                        content = if (result.valid) "Valid" else "Invalid",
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
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeMention(
            controller = controller,
            options = mentionBasicOptions,
            defaultValue = "@",
            modifier = Modifier.weight(1f),
        )
        NativeButton(text = "点击聚焦，一秒后失去焦点") {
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
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NativeMention(
            status = NativeStatus.Warning,
            placeholder = "Warning",
        )
        NativeMention(
            status = NativeStatus.Error,
            placeholder = "Error",
        )
    }
}

@Composable
private fun MentionOptionRow(
    iconKey: String,
    text: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(NativeThemeDefaults.palette.cardAlt, CircleShape)
                .border(1.dp, NativeThemeDefaults.palette.border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            DemoXIcon(
                key = iconKey,
                size = 14.dp,
                tint = NativeThemeDefaults.palette.textMuted,
            )
        }
        Text(
            text = text,
            color = NativeThemeDefaults.palette.text,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun mentionAvatar(value: String): String {
    return when (value) {
        "07akioni" -> "ionicons5:PersonOutline"
        "star-kirby" -> "ionicons5:BriefcaseOutline"
        else -> "ionicons5:HomeOutline"
    }
}

private fun mentionCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    return DocDemoCardSpec(
        title = title,
        description = description,
        code = code,
        content = {
            content()
        },
    )
}

private fun basicMentionCode(): String = """
    val options = listOf(
        NativeMentionOption("07akioni", "07akioni"),
        NativeMentionOption("star-kirby", "star-kirby"),
        NativeMentionOption("广东路", "广东路"),
        NativeMentionOption(
            value = "颐和园路5号",
            label = "颐和园路5号",
            render = { option -> MentionOptionRow(iconKey = mentionAvatar(option.value), text = option.value) },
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
        onSearch = { pattern, _ ->
            scope.launch {
                loading = true
                delay(1500)
                options = listOf("它烫不了你的舌", "也烧不了你的口", "喝醉吧", "不要回头").map {
                    NativeMentionOption(label = pattern + it, value = pattern + it)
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
        autosize = true,
        minRows = 3,
        maxRows = 6,
        placeholder = "输入 @ 触发提及",
    )
""".trimIndent()

private fun formMentionCode(): String = """
    val formController = rememberNativeFormController()
    var cool by remember { mutableStateOf("") }
    var veryCool by remember { mutableStateOf("") }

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
                onBlur = { state.requestValidation(NativeFormTrigger.Blur) },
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
        renderLabel = { option ->
            MentionOptionRow(
                iconKey = mentionAvatar(option.value),
                text = option.value,
            )
        },
    )
""".trimIndent()

private fun customPrefixMentionCode(): String = """
    var options by remember { mutableStateOf<List<NativeMentionOption>>(emptyList()) }

    NativeMention(
        options = options,
        prefix = listOf("@", "#"),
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

    NativeButton(text = "点击聚焦，一秒后失去焦点") {
        controller.focus()
        scope.launch {
            delay(1000)
            controller.blur()
        }
    }
""".trimIndent()

private fun statusMentionCode(): String = """
    NativeMention(status = NativeStatus.Warning, placeholder = "Warning")
    NativeMention(status = NativeStatus.Error, placeholder = "Error")
""".trimIndent()

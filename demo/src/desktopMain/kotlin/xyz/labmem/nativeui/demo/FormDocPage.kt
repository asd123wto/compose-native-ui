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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeCheckbox
import xyz.labmem.nativeui.components.NativeCheckboxGroup
import xyz.labmem.nativeui.components.NativeForm
import xyz.labmem.nativeui.components.NativeFormItem
import xyz.labmem.nativeui.components.NativeFormItemState
import xyz.labmem.nativeui.components.NativeFormLabelPlacement
import xyz.labmem.nativeui.components.NativeFormLabelWidth
import xyz.labmem.nativeui.components.NativeFormRequireMarkPlacement
import xyz.labmem.nativeui.components.NativeFormRule
import xyz.labmem.nativeui.components.NativeFormRuleLevel
import xyz.labmem.nativeui.components.NativeFormTrigger
import xyz.labmem.nativeui.components.NativeFormValidateMessages
import xyz.labmem.nativeui.components.NativeFormValidationResult
import xyz.labmem.nativeui.components.NativeFormValidationStatus
import xyz.labmem.nativeui.components.NativeGrid
import xyz.labmem.nativeui.components.NativeGridItem
import xyz.labmem.nativeui.components.NativeInputNumber
import xyz.labmem.nativeui.components.NativeInputType
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeRadio
import xyz.labmem.nativeui.components.NativeRadioButton
import xyz.labmem.nativeui.components.NativeRadioGroup
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSelect
import xyz.labmem.nativeui.components.NativeSelectEntry
import xyz.labmem.nativeui.components.NativeSelectOption
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.NativeTextArea
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.components.NativeTransfer
import xyz.labmem.nativeui.components.NativeTransferOption
import xyz.labmem.nativeui.components.rememberNativeFormController
import xyz.labmem.nativeui.components.rememberNativeFormItemController
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val generalOptions: List<NativeSelectEntry> = listOf(
    NativeSelectOption("groode", "groode"),
    NativeSelectOption("veli good", "veli good"),
    NativeSelectOption("emazing", "emazing"),
    NativeSelectOption("lidiculous", "lidiculous"),
)

private val formTransferOptions: List<NativeTransferOption> = List(20) { index ->
    NativeTransferOption(
        label = "Option $index",
        value = index,
        disabled = index % 5 == 0,
    )
}

@Composable
fun FormPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "表单 Form",
        subtitle = "收集、验证信息。",
    )


    DocSection(title = "组件示例") {
        DocCardColumn {
            listOf(
                card("行内表单", "一个行内表单的例子。", inlineCode()) { InlineFormDemo(onPushMessage) },
                card("自定义规则", "有时内置的 trigger 无法满足验证需求，可以设定自定义 trigger 然后手动触发它。", customRuleCode()) { CustomRuleDemo(onPushMessage) },
                card("异常值警告", "对可能异常的值显示警告，但不希望 validate 方法抛出异常时，可以使用 warning 级规则。", abnormalWarningCode()) { AbnormalWarningDemo(onPushMessage) },
                card("自定义验证", "需要自定义验证时机和效果时，可以使用 validationStatus 和 feedback 控制表单项状态。", customValidationCode()) { CustomValidationDemo() },
                card("国际化", "表单规则支持 renderMessage，你可以利用它来完成验证信息的国际化。", i18nCode()) { I18nDemo() },
                card("标签上置", "使用 grid 和 form-item-gi 可以更轻松地编写复杂表单。", topCode()) { TopPlacementDemo(onPushMessage) },
                card("标签左置", "传统的左侧标签布局，适合信息密度更高的表单。", leftCode()) { LeftPlacementDemo(onPushMessage) },
                card("只使用 FormItem", "你可以单独使用 FormItem，而不把它包在 Form 里。", itemOnlyCode()) { ItemOnlyDemo() },
                card("异步验证", "规则可以返回 Promise，用来处理服务端或异步校验。", asyncCode()) { AsyncValidationDemo(onPushMessage) },
                card("表单禁用", "整张表单禁用后，内部录入组件都应该进入禁用态。", disabledCode()) { DisabledDemo() },
                card("显示标签", "如果 FormItem 没有显式设置 showLabel，则会继承 Form 的 showLabel。", showLabelCode()) { ShowLabelDemo() },
                card("部分规则", "在验证过程中，你可以只应用一部分规则，而不是每次都验证整张表单。", partialRulesCode()) { PartialRulesDemo(onPushMessage) },
                card("自定义验证消息", "你可以自定义 async-validator 的默认验证消息。", customMessagesCode()) { CustomMessagesDemo(onPushMessage) },
                card("动态表单", "动态增加和删除表单项。", dynamicCode()) { DynamicFormDemo(onPushMessage) },
                card("反馈样式", "使用 feedbackStyle 可以自定义反馈信息的显示样式。", feedbackStyleCode()) { FeedbackStyleDemo() },
                card("自定义反馈", "通过 renderFeedback 自定义 FormItem 的反馈渲染方式。", renderFeedbackCode()) { RenderFeedbackDemo() },
                card("Compose 扩展", "补充一个不在 Naive UI 原始 demo 中的 Compose 扩展示例。", composeCode()) { ComposeExtensionDemo(onPushMessage) },
            )
        }
    }

    DocApiSection(
        title = "Form API",
        rows = listOf(
            DocApiRow("inline", "Boolean?", "null", "显式值优先；null 时读取 Form 全局默认，最终默认 false。"),
            DocApiRow("labelWidth", "NativeFormLabelWidth?", "null", "支持 Fixed(80.dp) 这类固定宽度与 Auto。"),
            DocApiRow("labelPlacement", "NativeFormLabelPlacement", "Top", "标签位置：左侧或上方。"),
            DocApiRow("model", "Any?", "null", "path 对应的数据源，推荐 Map / List。"),
            DocApiRow("rules", "NativeFormRules", "emptyMap()", "支持 path 平铺或嵌套 Map。"),
            DocApiRow("validateMessages", "NativeFormValidateMessages", "默认值", "自定义默认校验文案。"),
            DocApiRow("showFeedback", "Boolean?", "null", "显式值优先；null 时读取 Form 全局默认，最终默认 true。"),
            DocApiRow("showLabel", "Boolean?", "null", "显式值优先；null 时读取 Form 全局默认，最终默认 true。"),
            DocApiRow("showRequireMark", "Boolean?", "null", "显式值优先；null 时读取 Form 全局默认；null 时按规则 required 推导。"),
            DocApiRow("requireMarkPlacement", "NativeFormRequireMarkPlacement", "Right", "必填星号位置。"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时读取 Form 全局默认，最终默认 false。"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时读取 Form 全局默认，最终默认 Medium。"),
        ),
    )

    DocApiSection(
        title = "FormItem API",
        rows = listOf(
            DocApiRow("label", "String?", "null", "表单项标签。"),
            DocApiRow("path", "String?", "null", "从 model 读取值并映射 rules。"),
            DocApiRow("rule", "NativeFormRule / List<NativeFormRule>", "emptyList()", "表单项自身规则。"),
            DocApiRow("feedback", "String?", "null", "手动覆盖反馈文案。"),
            DocApiRow("validationStatus", "NativeFormValidationStatus?", "null", "手动覆盖状态。"),
            DocApiRow("size / disabled", "NativeSize? / Boolean?", "null", "size 覆盖 Form；disabled=true 会禁用该项，Form disabled=true 仍会统一禁用子项。"),
            DocApiRow("first", "Boolean", "false", "只保留首条命中的反馈。"),
            DocApiRow("ignorePathChange", "Boolean", "false", "path 变化时是否保留反馈。"),
            DocApiRow("showFeedback", "Boolean?", "null", "覆盖 form 的反馈显示。"),
            DocApiRow("showLabel", "Boolean?", "null", "覆盖 form 的标签显示。"),
            DocApiRow("controller", "NativeFormItemController?", "null", "单项 validate / restoreValidation。"),
            DocApiRow("content state", "NativeFormItemState", "-", "Compose 扩展：暴露 inputStatus / validationStatus / feedback / disabled / size / requestValidation / clearValidation。"),
        ),
    )
}

@Composable
fun LegacyFormPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "表单 Form",
        subtitle = "收集、验证信息。",
    )


    DocSection(title = "组件示例") {
        DocCardColumn {
            listOf(
                card("行内表单", "将多个表单项横向排列，适合紧凑筛选与工具栏输入场景。", inlineCode()) { InlineFormDemo(onPushMessage) },
                card("自定义规则", "在单个 FormItem 上直接编写自定义规则，处理跨字段或特殊校验逻辑。", customRuleCode()) { CustomRuleDemo(onPushMessage) },
                card("异常值警告", "使用 warning 状态提示可疑输入，允许用户继续提交。", abnormalWarningCode()) { AbnormalWarningDemo(onPushMessage) },
                card("自定义验证", "通过 validationStatus 与 feedback 直接控制校验结果展示。", customValidationCode()) { CustomValidationDemo() },
                card("国际化", "根据当前语言动态生成校验文案。", i18nCode()) { I18nDemo() },
                card("标签上置", "将标签放到输入控件上方，适合窄宽度布局。", topCode()) { TopPlacementDemo(onPushMessage) },
                card("标签左置", "将标签放到输入控件左侧，并自动计算标签宽度。", leftCode()) { LeftPlacementDemo(onPushMessage) },
                card("只使用 FormItem", "不包裹 Form 时，也可以单独使用 FormItem 展示校验反馈。", itemOnlyCode()) { ItemOnlyDemo() },
                card("异步验证", "通过 asyncValidator 模拟远程接口或延迟校验。", asyncCode()) { AsyncValidationDemo(onPushMessage) },
                card("表单禁用", "统一禁用整个表单，内部组件状态同步切换。", disabledCode()) { DisabledDemo() },
                card("显示标签", "分别控制表单级与表单项级标签显隐。", showLabelCode()) { ShowLabelDemo() },
                card("部分规则", "仅对满足条件的规则执行 validate，适合分步提交。", partialRulesCode()) { PartialRulesDemo(onPushMessage) },
                card("自定义验证消息", "覆盖默认 required 等验证消息，统一调整提示文案。", customMessagesCode()) { CustomMessagesDemo(onPushMessage) },
                card("动态表单", "动态增删表单项，并按路径维护每一项的校验状态。", dynamicCode()) { DynamicFormDemo(onPushMessage) },
                card("反馈样式", "自定义反馈文本对齐与展示样式。", feedbackStyleCode()) { FeedbackStyleDemo() },
                card("自定义反馈", "通过 renderFeedback 完全接管反馈区渲染。", renderFeedbackCode()) { RenderFeedbackDemo() },
                card("Compose 扩展", "演示手动请求校验与清空反馈等 Compose 扩展能力。", composeCode()) { ComposeExtensionDemo(onPushMessage) },
            )
        }
    }

    DocApiSection(
        title = "Form API",
        rows = listOf(
            DocApiRow("inline", "Boolean?", "null", "显式值优先；null 时读取 Form 全局默认，最终默认 false。"),
            DocApiRow("labelWidth", "NativeFormLabelWidth?", "null", "支持 Fixed(80.dp) 这类固定宽度与 Auto。"),
            DocApiRow("labelPlacement", "NativeFormLabelPlacement", "Top", "标签位置：左侧或上方。"),
            DocApiRow("model", "Any?", "null", "path 对应的数据源，推荐 Map / List。"),
            DocApiRow("rules", "NativeFormRules", "emptyMap()", "支持 path 平铺或嵌套 Map。"),
            DocApiRow("validateMessages", "NativeFormValidateMessages", "默认值", "自定义默认校验文案。"),
            DocApiRow("showFeedback", "Boolean?", "null", "显式值优先；null 时读取 Form 全局默认，最终默认 true。"),
            DocApiRow("showLabel", "Boolean?", "null", "显式值优先；null 时读取 Form 全局默认，最终默认 true。"),
            DocApiRow("showRequireMark", "Boolean?", "null", "显式值优先；null 时读取 Form 全局默认；null 时按规则 required 推导。"),
            DocApiRow("requireMarkPlacement", "NativeFormRequireMarkPlacement", "Right", "必填星号位置。"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时读取 Form 全局默认，最终默认 false。"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时读取 Form 全局默认，最终默认 Medium。"),
        ),
    )

    DocApiSection(
        title = "FormItem API",
        rows = listOf(
            DocApiRow("label", "String?", "null", "表单项标签。"),
            DocApiRow("path", "String?", "null", "从 model 读取值并映射 rules。"),
            DocApiRow("rule", "NativeFormRule / List<NativeFormRule>", "emptyList()", "表单项自身规则。"),
            DocApiRow("feedback", "String?", "null", "手动覆盖反馈文案。"),
            DocApiRow("validationStatus", "NativeFormValidationStatus?", "null", "手动覆盖状态。"),
            DocApiRow("size / disabled", "NativeSize? / Boolean?", "null", "size 覆盖 Form；disabled=true 会禁用该项，Form disabled=true 仍会统一禁用子项。"),
            DocApiRow("first", "Boolean", "false", "只保留首条命中的反馈。"),
            DocApiRow("ignorePathChange", "Boolean", "false", "path 变化时是否保留反馈。"),
            DocApiRow("showFeedback", "Boolean?", "null", "覆盖 form 的反馈显示。"),
            DocApiRow("showLabel", "Boolean?", "null", "覆盖 form 的标签显示。"),
            DocApiRow("controller", "NativeFormItemController?", "null", "单项 validate / restoreValidation。"),
            DocApiRow("content state", "NativeFormItemState", "-", "Compose 扩展：暴露 inputStatus / validationStatus / feedback / disabled / size / requestValidation / clearValidation。"),
        ),
    )
}

private fun card(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

@Composable
private fun InlineFormDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var size by remember { mutableStateOf(NativeSize.Medium) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    val model = remember(name, age, phone) { mapOf("user" to mapOf("name" to name, "age" to age), "phone" to phone) }
    val nameRule = remember { NativeFormRule(required = true, message = demoStaticText("请输入姓名"), trigger = setOf(NativeFormTrigger.Blur)) }
    val ageRule = remember { NativeFormRule(required = true, message = demoStaticText("请输入年龄"), trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur)) }
    val phoneRule = remember { NativeFormRule(required = true, message = demoStaticText("请输入电话号码"), trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur)) }

    FormSizeChooser(size = size, onSizeChange = { size = it })
    NativeForm(inline = true, labelWidth = NativeFormLabelWidth.Fixed(80.dp), model = model, size = size, controller = controller) {
        NativeFormItem(modifier = Modifier.width(220.dp), label = demoStaticText("姓名"), path = "user.name", rule = nameRule) { state ->
            DemoTextField(value = name, onValueChange = { name = it }, state = state, size = size, placeholder = demoText("输入姓名"), onBlurValidate = true)
        }
        NativeFormItem(modifier = Modifier.width(220.dp), label = demoStaticText("年龄"), path = "user.age", rule = ageRule) { state ->
            DemoTextField(value = age, onValueChange = { age = it.filter(Char::isDigit) }, state = state, size = size, placeholder = demoText("输入年龄"), onBlurValidate = true)
        }
        NativeFormItem(modifier = Modifier.width(220.dp), label = demoStaticText("电话号码"), path = "phone", rule = phoneRule) { state ->
            DemoTextField(value = phone, onValueChange = { phone = it.filter(Char::isDigit) }, state = state, size = size, placeholder = demoText("电话号码"), onBlurValidate = true)
        }
        NativeFormItem(showLabel = false, showFeedback = false) {
            NativeButton(
                text = demoText("验证"),
                onClick = {
                    scope.launch {
                        emitValidationMessage(onPushMessage, controller.validate(), successMessage = "Valid", errorMessage = "Invalid")
                    }
                },
            )
        }
    }
    FormCodePreview(prettyPrintValue(model))
}

@Composable
private fun CustomRuleDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    val repeatedController = rememberNativeFormItemController()
    var age by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repeatedPassword by remember { mutableStateOf("") }

    NativeForm(controller = controller) {
        NativeFormItem(
            label = demoStaticText("年龄"),
            path = "age",
            value = age,
            rule = NativeFormRule(
                required = true,
                trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur),
                validator = { _, value ->
                    val text = value?.toString().orEmpty()
                    when {
                        text.isBlank() -> "需要年龄"
                        !text.all(Char::isDigit) -> "年龄应该为整数"
                        text.toInt() < 18 -> "年龄应该超过十八岁"
                        else -> true
                    }
                },
            ),
        ) { state ->
            DemoTextField(value = age, onValueChange = { age = it }, state = state, placeholder = demoText("输入年龄"), onBlurValidate = true)
        }

        NativeFormItem(label = demoStaticText("密码"), path = "password", value = password, rule = NativeFormRule(required = true, message = demoStaticText("请输入密码"))) { state ->
            DemoTextField(
                value = password,
                onValueChange = {
                    password = it
                    if (repeatedPassword.isNotBlank()) scope.launch { repeatedController.validate(trigger = "password-input") }
                },
                state = state,
                type = NativeInputType.Password,
                placeholder = demoText("输入密码"),
            )
        }

        NativeFormItem(
            label = demoStaticText("重复密码"),
            path = "reenteredPassword",
            value = repeatedPassword,
            first = true,
            controller = repeatedController,
            rule = listOf(
                NativeFormRule(required = true, message = demoStaticText("请再次输入密码"), trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur)),
                NativeFormRule(message = demoStaticText("两次密码输入不一致"), trigger = setOf(NativeFormTrigger.Input), validator = { _, value ->
                    val text = value?.toString().orEmpty()
                    password.startsWith(text) && password.length >= text.length
                }),
                NativeFormRule(message = demoStaticText("两次密码输入不一致"), trigger = setOf(NativeFormTrigger.Blur, "password-input"), validator = { _, value -> value?.toString() == password }),
            ),
        ) { state ->
            DemoTextField(value = repeatedPassword, onValueChange = { repeatedPassword = it }, state = state, type = NativeInputType.Password, placeholder = demoText("再次输入密码"), onBlurValidate = true)
        }

        NativeButton(
            text = demoText("验证"),
            round = true,
            onClick = {
                scope.launch {
                    emitValidationMessage(onPushMessage, controller.validate(), successMessage = "验证成功", errorMessage = "验证失败")
                }
            },
        )
    }
    FormCodePreview(prettyPrintValue(mapOf("age" to age, "password" to password, "reenteredPassword" to repeatedPassword)))
}

@Composable
private fun AbnormalWarningDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var count by remember { mutableStateOf<Int?>(null) }

    NativeForm(inline = true, controller = controller) {
        NativeFormItem(
            label = demoStaticText("茴香豆的茴有几种写法？"),
            path = "count",
            value = count,
            rule = listOf(
                NativeFormRule(required = true, type = "number", message = demoStaticText("请作答"), trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur)),
                NativeFormRule(level = NativeFormRuleLevel.Warning, trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur), validator = { _, value ->
                    if ((value as? Number)?.toInt() != 4) "你确定吗？" else true
                }),
            ),
        ) { state ->
            NativeInputNumber(value = count, onValueChange = { count = it }, placeholder = "4", status = state.inputStatus, disabled = state.disabled)
        }
        NativeFormItem(showLabel = false, showFeedback = false) {
            NativeButton(
                text = demoText("作答"),
                onClick = {
                    scope.launch {
                        emitValidationMessage(
                            onPushMessage = onPushMessage,
                            result = controller.validate(),
                            successMessage = "完美",
                            errorMessage = "校验未通过",
                            warningMessage = "校验通过但是留意还有警告",
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun CustomValidationDemo() {
    var inputValue by remember { mutableStateOf("10:29") }
    var numberValue by remember { mutableStateOf(1029) }
    var selectValue by remember { mutableStateOf("10:29") }
    val options = remember { listOf(NativeSelectOption("10:28", "10:28"), NativeSelectOption("10:29", "10:29"), NativeSelectOption("10:30", "10:30")) }

    NativeForm {
        NativeFormItem(label = demoStaticText("飞机场的"), validationStatus = createClockStatus(inputValue), feedback = createClockFeedback(inputValue)) { state ->
            DemoTextField(value = inputValue, onValueChange = { inputValue = it }, state = state, placeholder = demoText("请输入时间"), clearable = true)
        }
        NativeFormItem(
            label = demoStaticText("飞机场的"),
            validationStatus = createClockStatus(formatClockNumber(numberValue)),
            renderFeedback = { _, status -> CustomFeedbackBox(text = createClockFeedback(formatClockNumber(numberValue)), status = status) },
        ) { state ->
            NativeInputNumber(value = numberValue, onValueChange = { numberValue = it ?: 0 }, status = state.inputStatus, disabled = state.disabled)
        }
        NativeFormItem(label = demoStaticText("飞机场的"), validationStatus = createClockStatus(selectValue), feedback = createClockFeedback(selectValue)) { state ->
            DemoSelect(value = selectValue, onValueChange = { selectValue = it.orEmpty() }, state = state, options = options, clearable = true)
        }
    }
}

@Composable
private fun I18nDemo() {
    val controller = rememberNativeFormItemController()
    var locale by remember { mutableStateOf("语言 1") }
    var input by remember { mutableStateOf("") }

    LaunchedEffect(locale) {
        if (input.isBlank()) controller.validate()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeRadioGroup(value = locale, onUpdateValue = { locale = it.toString() }) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NativeRadio(value = "语言 1", label = demoStaticText("语言 1"))
                NativeRadio(value = "语言 2", label = demoStaticText("语言 2"))
            }
        }
        NativeForm {
            NativeFormItem(
                controller = controller,
                label = demoStaticText("输入点什么去接 error"),
                value = input,
                rule = NativeFormRule(
                    required = true,
                    trigger = setOf(NativeFormTrigger.Focus, NativeFormTrigger.Input),
                    renderMessage = { if (locale == "语言 1") "抽离透传归因分析作为抓手为产品赋能" else "方法论是组合拳落到平台化标准" },
                ),
            ) { state ->
                DemoTextField(value = input, onValueChange = { input = it }, state = state, placeholder = demoText("请输入内容"), onFocusValidate = true)
            }
        }
    }
}

@Composable
private fun TopPlacementDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var size by remember { mutableStateOf(NativeSize.Medium) }
    var inputValue by remember { mutableStateOf("") }
    var textareaValue by remember { mutableStateOf("") }
    var selectValue by remember { mutableStateOf<String?>(null) }
    var multipleSelectValue by remember { mutableStateOf(listOf<String>()) }
    var switchValue by remember { mutableStateOf(false) }
    var checkboxGroupValue by remember { mutableStateOf(listOf<String>()) }
    var radioGroupValue by remember { mutableStateOf<String?>(null) }
    var radioButtonValue by remember { mutableStateOf<String?>(null) }
    var transferValue by remember { mutableStateOf<List<Any>>(emptyList()) }

    FormSizeChooser(size = size, onSizeChange = { size = it })
    NativeForm(labelPlacement = NativeFormLabelPlacement.Top, size = size, controller = controller) {
        NativeGrid(cols = 24, xGap = 24.dp, yGap = 14.dp) {
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Input"), value = inputValue, rule = requiredInputRule("请输入 Input")) { state -> DemoTextField(inputValue, { inputValue = it }, state, size, "Input", onBlurValidate = true) } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Textarea"), value = textareaValue, rule = requiredInputRule("请输入 Textarea")) { state -> DemoTextArea(textareaValue, { textareaValue = it }, state, size, "Textarea") } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Select"), value = selectValue, rule = requiredSelectRule("请选择 Select")) { state -> DemoSelect(selectValue, { selectValue = it }, state, generalOptions, size, "Select") } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Multiple Select"), value = multipleSelectValue, rule = NativeFormRule(required = true, type = "array", message = demoStaticText("请选择 Multiple Select"), trigger = setOf(NativeFormTrigger.Change))) { state -> DemoMultiSelect(multipleSelectValue, { multipleSelectValue = it }, state, size) } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Switch"), showFeedback = false) { state -> NativeSwitch(value = switchValue, onValueChange = { switchValue = it as Boolean }, disabled = state.disabled) } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Checkbox Group"), value = checkboxGroupValue, rule = NativeFormRule(required = true, type = "array", message = demoStaticText("请选择 Checkbox Group"), trigger = setOf(NativeFormTrigger.Change))) { DemoCheckboxGroup(checkboxGroupValue) { checkboxGroupValue = it } } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Radio Group"), value = radioGroupValue, rule = requiredChangeRule("请选择 Radio Group")) { DemoRadioGroup(radioGroupValue) { radioGroupValue = it } } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Radio Button Group"), value = radioButtonValue, rule = requiredChangeRule("请选择 Radio Button Group")) { DemoRadioButtonGroup(radioButtonValue) { radioButtonValue = it } } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Datetime"), showFeedback = false) { UnavailableField("DatePicker / Datetime 待实现") } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Input Number"), showFeedback = false) { UnavailableField("InputNumber 已独立实现，Form 对齐会在后续数据录入组件补齐后统一调整") } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Time Picker"), showFeedback = false) { UnavailableField("TimePicker 待实现") } }
            NativeGridItem(span = 12) { NativeFormItem(label = demoStaticText("Slider"), showFeedback = false) { UnavailableField("Slider 待实现") } }
            NativeGridItem(span = 24) {
                NativeFormItem(
                    label = demoStaticText("Transfer"),
                    value = transferValue,
                    rule = NativeFormRule(
                        required = true,
                        type = "array",
                        message = demoStaticText("请选择 Transfer"),
                        trigger = setOf(NativeFormTrigger.Change),
                    ),
                ) {
                    NativeTransfer(
                        value = transferValue,
                        onUpdateValue = { transferValue = it },
                        options = formTransferOptions,
                    )
                }
            }
        }
        NativeButton(
            text = demoText("验证"),
            onClick = {
                scope.launch {
                    emitValidationMessage(onPushMessage, controller.validate(), successMessage = "验证成功", errorMessage = "验证失败")
                }
            },
        )
    }
}

@Composable
private fun LeftPlacementDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var size by remember { mutableStateOf(NativeSize.Medium) }
    var inputValue by remember { mutableStateOf("") }
    var textareaValue by remember { mutableStateOf("") }
    var selectValue by remember { mutableStateOf<String?>(null) }
    var multipleSelectValue by remember { mutableStateOf(listOf<String>()) }
    var switchValue by remember { mutableStateOf(false) }
    var transferValue by remember { mutableStateOf<List<Any>>(emptyList()) }

    FormSizeChooser(size = size, onSizeChange = { size = it })
    NativeForm(
        modifier = Modifier.widthIn(max = 640.dp),
        labelPlacement = NativeFormLabelPlacement.Left,
        labelWidth = NativeFormLabelWidth.Auto,
        requireMarkPlacement = NativeFormRequireMarkPlacement.RightHanging,
        size = size,
        controller = controller,
    ) {
        NativeFormItem(label = demoStaticText("Input"), value = inputValue, rule = requiredInputRule("请输入 Input")) { state -> DemoTextField(inputValue, { inputValue = it }, state, size, "Input", onBlurValidate = true) }
        NativeFormItem(label = demoStaticText("Textarea"), value = textareaValue, rule = requiredInputRule("请输入 Textarea")) { state -> DemoTextArea(textareaValue, { textareaValue = it }, state, size, "Textarea") }
        NativeFormItem(label = demoStaticText("Select"), value = selectValue, rule = requiredSelectRule("请选择 Select")) { state -> DemoSelect(selectValue, { selectValue = it }, state, generalOptions, size, "Select") }
        NativeFormItem(label = demoStaticText("Multiple Select"), value = multipleSelectValue, rule = NativeFormRule(required = true, type = "array", message = demoStaticText("请选择 Multiple Select"), trigger = setOf(NativeFormTrigger.Change))) { state -> DemoMultiSelect(multipleSelectValue, { multipleSelectValue = it }, state, size) }
        NativeFormItem(label = demoStaticText("Datetime"), showFeedback = false) { UnavailableField("DatePicker / Datetime 待实现") }
        NativeFormItem(label = demoStaticText("Switch"), showFeedback = false) { state -> NativeSwitch(value = switchValue, onValueChange = { switchValue = it as Boolean }, disabled = state.disabled) }
        NativeFormItem(label = demoStaticText("Checkbox Group"), showFeedback = false) { UnavailableField("Checkbox / Radio 之外的更多表单组待补齐") }
        NativeFormItem(label = demoStaticText("Input Number"), showFeedback = false) { UnavailableField("InputNumber 已独立实现，Form 对齐会在后续数据录入组件补齐后统一调整") }
        NativeFormItem(label = demoStaticText("Time Picker"), showFeedback = false) { UnavailableField("TimePicker 待实现") }
        NativeFormItem(
            label = demoStaticText("Transfer"),
            value = transferValue,
            rule = NativeFormRule(
                required = true,
                type = "array",
                message = demoStaticText("请选择 Transfer"),
                trigger = setOf(NativeFormTrigger.Change),
            ),
        ) {
            NativeTransfer(
                value = transferValue,
                onUpdateValue = { transferValue = it },
                options = formTransferOptions,
            )
        }
        NativeButton(
            text = demoText("验证"),
            onClick = {
                scope.launch {
                    emitValidationMessage(onPushMessage, controller.validate(), successMessage = "验证成功", errorMessage = "验证失败")
                }
            },
        )
    }
}

@Composable
private fun ItemOnlyDemo() {
    var value by remember { mutableStateOf("它不在 Form 里面") }
    NativeFormItem(
        label = demoStaticText("这是一个 FormItem"),
        value = value,
        rule = NativeFormRule(trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur), validator = { _, current ->
            if (current?.toString() != "它不在 Form 里面") "它不在 Form 里面" else true
        }),
    ) { state ->
        DemoTextField(value = value, onValueChange = { value = it }, state = state, placeholder = demoText("尝试改掉这句话"), onBlurValidate = true)
    }
}

@Composable
private fun AsyncValidationDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var name by remember { mutableStateOf("name") }
    var age by remember { mutableStateOf("15") }
    var phone by remember { mutableStateOf("1251550092") }

    NativeForm(inline = true, labelWidth = NativeFormLabelWidth.Fixed(80.dp), controller = controller) {
        NativeFormItem(modifier = Modifier.width(220.dp), label = demoStaticText("Name"), value = name, rule = NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur), asyncValidator = { _, value -> delay(200); if (value?.toString() != "testName") "非法姓名" else true })) { state ->
            DemoTextField(name, { name = it }, state, placeholder = demoStaticText("Input Name"))
        }
        NativeFormItem(modifier = Modifier.width(220.dp), label = "Age", value = age, rule = NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Input), asyncValidator = { _, value -> delay(500); val number = value?.toString()?.toIntOrNull(); if (number == null || number <= 16) "非法年龄" else true })) { state ->
            DemoTextField(age, { age = it }, state, placeholder = demoStaticText("Input Age"))
        }
        NativeFormItem(modifier = Modifier.width(220.dp), label = demoStaticText("Phone"), value = phone, rule = NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Input), validator = { _, value -> Regex("^1[38]\\d{9}$").matches(value?.toString().orEmpty()) }, message = demoStaticText("手机号格式不正确"))) { state ->
            DemoTextField(phone, { phone = it }, state, placeholder = demoStaticText("Phone Number"))
        }
        NativeFormItem(showLabel = false, showFeedback = false) {
            NativeButton(
                text = demoStaticText("Validate"),
                onClick = {
                    scope.launch {
                        emitMessage(onPushMessage, "Verifying", NativeMessageType.Loading, durationMillis = 700L)
                        emitValidationMessage(onPushMessage, controller.validate(), successMessage = "Valid", errorMessage = "Invalid")
                    }
                },
            )
        }
    }
}

@Composable
private fun DisabledDemo() {
    var disabled by remember { mutableStateOf(false) }
    var inputValue by remember { mutableStateOf("") }
    var selectValue by remember { mutableStateOf<String?>(null) }
    var switchValue by remember { mutableStateOf(false) }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(demoText("整体禁用"), color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
        NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
    }

    NativeForm(disabled = disabled, labelPlacement = NativeFormLabelPlacement.Left, labelWidth = NativeFormLabelWidth.Fixed(160.dp)) {
        NativeFormItem(label = demoStaticText("Input")) { state -> DemoTextField(inputValue, { inputValue = it }, state, placeholder = demoStaticText("Input")) }
        NativeFormItem(label = demoStaticText("Select")) { state -> DemoSelect(selectValue, { selectValue = it }, state, generalOptions, placeholder = demoStaticText("Select")) }
        NativeFormItem(label = demoStaticText("Switch"), showFeedback = false) { state -> NativeSwitch(value = switchValue, onValueChange = { switchValue = it as Boolean }, disabled = state.disabled) }
    }
}

@Composable
private fun ShowLabelDemo() {
    var formShowLabel by remember { mutableStateOf(true) }
    var itemShowLabel by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ToggleLabel("Form", formShowLabel) { formShowLabel = it }
        ToggleLabel("Form Item", itemShowLabel) { itemShowLabel = it }
    }
    NativeForm(showLabel = formShowLabel) {
        NativeFormItem(label = demoStaticText("姓名"), showLabel = itemShowLabel) { state -> DemoTextField(name, { name = it }, state, placeholder = demoText("输入姓名")) }
        NativeFormItem(label = demoStaticText("年龄")) { state -> DemoTextField(age, { age = it }, state, placeholder = demoText("输入年龄")) }
        NativeFormItem(label = demoStaticText("电话号码")) { state -> DemoTextField(phone, { phone = it }, state, placeholder = demoText("电话号码")) }
    }
}

@Composable
private fun PartialRulesDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var fieldA by remember { mutableStateOf("") }
    var fieldB by remember { mutableStateOf("") }

    NativeForm(controller = controller) {
        NativeFormItem(label = demoStaticText("最短长度为 3"), value = fieldA, rule = NativeFormRule(key = "a", required = true, min = 3, message = demoStaticText("最短长度为 3"))) { state ->
            DemoTextField(fieldA, { fieldA = it }, state)
        }
        NativeFormItem(label = demoStaticText("最短长度为 2"), value = fieldB, rule = NativeFormRule(required = true, min = 2, message = demoStaticText("最短长度为 2"))) { state ->
            DemoTextField(fieldB, { fieldB = it }, state)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NativeButton(
            text = demoText("检查第一个字段"),
            onClick = { scope.launch { emitValidationMessage(onPushMessage, controller.validate { rule -> rule.key == "a" }) } },
        )
        NativeButton(
            text = demoText("执行全部规则"),
            level = NativeButtonLevel.Secondary,
            onClick = { scope.launch { emitValidationMessage(onPushMessage, controller.validate()) } },
        )
        NativeButton(
            text = demoText("清空验证"),
            level = NativeButtonLevel.Secondary,
            onClick = {
                controller.restoreValidation()
                emitMessage(onPushMessage, "验证已清空", NativeMessageType.Success)
            },
        )
    }
}

@Composable
private fun CustomMessagesDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var name by remember { mutableStateOf("") }

    NativeForm(validateMessages = NativeFormValidateMessages(required = "我们非常需要 %s"), controller = controller) {
        NativeFormItem(label = demoStaticText("Name"), value = name, rule = NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur))) { state ->
            DemoTextField(name, { name = it }, state, placeholder = demoStaticText("Input Name"), onBlurValidate = true)
        }
        NativeButton(text = demoText("验证"), onClick = { scope.launch { emitValidationMessage(onPushMessage, controller.validate(), successMessage = "好", errorMessage = "不好") } })
    }
}

@Composable
private fun DynamicFormDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var name by remember { mutableStateOf("") }
    val hobbies = remember { mutableStateListOf("") }

    NativeForm(controller = controller) {
        NativeFormItem(label = demoStaticText("姓名"), value = name, rule = NativeFormRule(required = true, message = demoStaticText("请输入姓名"), trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur))) { state ->
            DemoTextField(name, { name = it }, state, placeholder = demoText("输入姓名"))
        }
        hobbies.forEachIndexed { index, hobby ->
            NativeFormItem(
                label = demoText("爱好 {index}", mapOf("index" to index + 1)),
                value = hobby,
                path = "hobbies[$index].hobby",
                rule = NativeFormRule(
                    required = true,
                    message = demoText("请输入爱好 {index}", mapOf("index" to index + 1)),
                    trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur),
                ),
            ) { state ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.width(260.dp)) {
                        DemoTextField(hobby, { hobbies[index] = it }, state, placeholder = demoText("输入爱好"))
                    }
                    NativeButton(text = demoText("删除"), level = NativeButtonLevel.Secondary, onClick = { if (hobbies.size > 1) hobbies.removeAt(index) })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NativeButton(text = demoText("验证"), onClick = { scope.launch { emitValidationMessage(onPushMessage, controller.validate()) } })
            NativeButton(text = demoText("增加"), level = NativeButtonLevel.Secondary, onClick = { hobbies.add("") })
        }
    }
}

@Composable
private fun FeedbackStyleDemo() {
    var value by remember { mutableStateOf("") }
    NativeForm {
        NativeFormItem(label = demoStaticText("Feedback 居中"), value = value, feedbackTextAlign = TextAlign.Center, rule = NativeFormRule(required = true, type = "string", message = demoStaticText("居中的 feedback"), trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur))) { state ->
            DemoTextField(value, { value = it }, state)
        }
    }
}

@Composable
private fun RenderFeedbackDemo() {
    var value by remember { mutableStateOf("它不在 Form 里面") }
    NativeFormItem(
        label = demoStaticText("这是一个 FormItem"),
        value = value,
        rule = NativeFormRule(trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur), validator = { _, current ->
            if (current?.toString() != "它不在 Form 里面") "它不在 Form 里面" else true
        }),
        renderFeedback = { raw, _ -> CustomFeedbackBox(text = raw.orEmpty() + "，而且是绿色的", status = NativeFormValidationStatus.Success) },
    ) { state ->
        DemoTextField(value, { value = it }, state, onBlurValidate = true)
    }
}

@Composable
private fun ComposeExtensionDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormItemController()
    var value by remember { mutableStateOf("") }
    var helperText by remember { mutableStateOf("用按钮手动触发或清空校验") }

    NativeForm(showFeedback = false) {
        NativeFormItem(
            label = demoStaticText("即时校验输入"),
            value = value,
            controller = controller,
            rule = NativeFormRule(required = true, min = 4, message = demoStaticText("至少输入 4 个字符"), trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur)),
        ) { state ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DemoTextField(value, { value = it; helperText = "当前长度：${it.length}" }, state, placeholder = demoText("输入至少 4 个字符"))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NativeButton(
                        text = demoText("手动校验"),
                        size = NativeSize.Small,
                        onClick = { scope.launch { emitValidationMessage(onPushMessage, controller.validate(NativeFormTrigger.Input)) } },
                    )
                    NativeButton(
                        text = demoText("清空反馈"),
                        size = NativeSize.Small,
                        level = NativeButtonLevel.Secondary,
                        onClick = {
                            state.clearValidation()
                            helperText = "反馈已清空"
                            emitMessage(onPushMessage, "反馈已清空", NativeMessageType.Success)
                        },
                    )
                }
                CustomFeedbackBox(text = state.feedback ?: helperText, status = state.validationStatus)
            }
        }
    }
}

@Composable
private fun DemoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    state: NativeFormItemState,
    size: NativeSize = NativeSize.Medium,
    placeholder: String = "",
    type: NativeInputType = NativeInputType.Text,
    clearable: Boolean = false,
    onBlurValidate: Boolean = false,
    onFocusValidate: Boolean = false,
) {
    NativeTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        type = type,
        size = size,
        status = state.inputStatus,
        disabled = state.disabled,
        clearable = clearable,
        onBlur = if (onBlurValidate) ({ state.requestValidation(NativeFormTrigger.Blur) }) else null,
        onFocus = if (onFocusValidate) ({ state.requestValidation(NativeFormTrigger.Focus) }) else null,
    )
}

@Composable
private fun DemoTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    state: NativeFormItemState,
    size: NativeSize = NativeSize.Medium,
    placeholder: String = "",
) {
    NativeTextArea(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        size = size,
        status = state.inputStatus,
        disabled = state.disabled,
        autosize = true,
        minRows = 3,
        maxRows = 5,
    )
}

@Composable
private fun DemoSelect(
    value: String?,
    onValueChange: (String?) -> Unit,
    state: NativeFormItemState,
    options: List<NativeSelectEntry>,
    size: NativeSize = NativeSize.Medium,
    placeholder: String = "请选择",
    clearable: Boolean = false,
) {
    NativeSelect(
        options = options,
        value = value,
        onValueChange = {
            onValueChange(it)
            state.requestValidation(NativeFormTrigger.Change)
        },
        size = size,
        status = state.inputStatus,
        disabled = state.disabled,
        placeholder = placeholder,
        clearable = clearable,
    )
}

@Composable
private fun DemoMultiSelect(
    values: List<String>,
    onValuesChange: (List<String>) -> Unit,
    state: NativeFormItemState,
    size: NativeSize = NativeSize.Medium,
) {
    NativeSelect(
        options = generalOptions,
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = {
            onValuesChange(it)
            state.requestValidation(NativeFormTrigger.Change)
        },
        multiple = true,
        size = size,
        status = state.inputStatus,
        disabled = state.disabled,
        placeholder = demoText("请选择"),
    )
}

@Composable
private fun DemoCheckboxGroup(value: List<String>, onValueChange: (List<String>) -> Unit) {
    NativeCheckboxGroup(value = value, onUpdateValue = { values, _ -> onValueChange(values.map(Any::toString)) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NativeCheckbox(value = "Option 1", label = demoStaticText("Option 1"))
            NativeCheckbox(value = "Option 2", label = demoStaticText("Option 2"))
            NativeCheckbox(value = "Option 3", label = demoStaticText("Option 3"))
        }
    }
}

@Composable
private fun DemoRadioGroup(value: String?, onValueChange: (String?) -> Unit) {
    NativeRadioGroup(value = value, onUpdateValue = { onValueChange(it.toString()) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NativeRadio(value = "Radio 1", label = demoStaticText("Radio 1"))
            NativeRadio(value = "Radio 2", label = demoStaticText("Radio 2"))
            NativeRadio(value = "Radio 3", label = demoStaticText("Radio 3"))
        }
    }
}

@Composable
private fun DemoRadioButtonGroup(value: String?, onValueChange: (String?) -> Unit) {
    NativeRadioGroup(value = value, onUpdateValue = { onValueChange(it.toString()) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NativeRadioButton(value = "Radio 1", label = demoStaticText("Radio 1"))
            NativeRadioButton(value = "Radio 2", label = demoStaticText("Radio 2"))
            NativeRadioButton(value = "Radio 3", label = demoStaticText("Radio 3"))
        }
    }
}

@Composable
private fun UnavailableField(text: String) {
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt, shape)
            .border(1.dp, palette.border, shape)
            .padding(12.dp),
    ) {
        Text(text = text, color = palette.textMuted, fontSize = 12.sp)
    }
}

@Composable
private fun FormSizeChooser(size: NativeSize, onSizeChange: (NativeSize) -> Unit) {
    NativeRadioGroup(value = size.name, onUpdateValue = { raw ->
        onSizeChange(
            when (raw.toString()) {
                NativeSize.Small.name -> NativeSize.Small
                NativeSize.Large.name -> NativeSize.Large
                else -> NativeSize.Medium
            },
        )
    }) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NativeRadioButton(value = NativeSize.Small.name, label = demoStaticText("小"))
            NativeRadioButton(value = NativeSize.Medium.name, label = demoStaticText("中"))
            NativeRadioButton(value = NativeSize.Large.name, label = demoStaticText("大"))
        }
    }
}

@Composable
private fun ToggleLabel(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text = text, color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
        NativeSwitch(value = checked, onValueChange = { onChange(it as Boolean) })
    }
}

@Composable
private fun FormCodePreview(text: String) {
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt, shape)
            .border(1.dp, palette.border, shape)
            .padding(12.dp),
    ) {
        Text(text = text, color = palette.text, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun CustomFeedbackBox(text: String, status: NativeFormValidationStatus?) {
    val palette = NativeThemeDefaults.palette
    val color = when (status) {
        NativeFormValidationStatus.Error -> palette.error
        NativeFormValidationStatus.Warning -> palette.warning
        NativeFormValidationStatus.Success -> palette.success
        null -> palette.textMuted
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
            .padding(12.dp),
    ) {
        Text(text = text, color = color, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

private fun emitMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
    type: NativeMessageType,
    durationMillis: Long? = 2400L,
) {
    onPushMessage?.invoke(NativeMessageItem(0L, content, type = type, durationMillis = durationMillis))
}

private fun emitValidationMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    result: NativeFormValidationResult,
    successMessage: String = "验证通过",
    errorMessage: String? = null,
    warningMessage: String? = null,
) {
    when {
        result.errors.isNotEmpty() -> emitMessage(onPushMessage, errorMessage ?: result.errors.first().message, NativeMessageType.Error)
        result.warnings.isNotEmpty() -> emitMessage(onPushMessage, warningMessage ?: result.warnings.first().message, NativeMessageType.Warning)
        else -> emitMessage(onPushMessage, successMessage, NativeMessageType.Success)
    }
}

private fun requiredInputRule(message: String) = NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Input), message = message)
private fun requiredSelectRule(message: String) = NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Change), message = message)
private fun requiredChangeRule(message: String) = NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Change), message = message)

private fun createClockStatus(value: String): NativeFormValidationStatus? = when (value) {
    "10:30" -> null
    "10:29" -> NativeFormValidationStatus.Warning
    else -> NativeFormValidationStatus.Error
}

private fun createClockFeedback(value: String): String = when (value) {
    "10:30" -> "十点半的飞机已经到了"
    "10:29" -> "虽然差不多了，请把时间调到 10:30"
    else -> "请把时间调到 10:30"
}

private fun formatClockNumber(value: Int): String = "%d:%02d".format(value / 100, value % 100)

private fun prettyPrintValue(value: Any?, indent: String = ""): String {
    return when (value) {
        is Map<*, *> -> value.entries.joinToString(prefix = "{\n", postfix = "\n$indent}") { (key, child) ->
            "$indent  \"$key\": ${prettyPrintValue(child, "$indent  ")}"
        }
        is List<*> -> value.joinToString(prefix = "[\n", postfix = "\n$indent]") { child -> "$indent  ${prettyPrintValue(child, "$indent  ")}" }
        is String -> "\"$value\""
        null -> "null"
        else -> value.toString()
    }
}

private fun inlineCode(): String = """
    NativeForm(inline = true, labelWidth = NativeFormLabelWidth.Fixed(80.dp), model = model, controller = controller) {
        NativeFormItem(label = "姓名", path = "user.name", rule = nameRule) { state ->
            DemoTextField(value = name, onValueChange = { name = it }, state = state, placeholder = "输入姓名")
        }
        NativeFormItem(label = "年龄", path = "user.age", rule = ageRule) { state ->
            DemoTextField(value = age, onValueChange = { age = it }, state = state, placeholder = "输入年龄")
        }
    }
""".trimIndent()
private fun customRuleCode(): String = """
    NativeFormItem(
        label = "重复密码",
        path = "reenteredPassword",
        first = true,
        controller = repeatedController,
        rule = listOf(
            NativeFormRule(required = true, message = "请再次输入密码"),
            NativeFormRule(validator = { _, value -> value == password }, message = "两次输入不一致"),
        ),
    ) { state ->
        DemoTextField(value = repeatedPassword, onValueChange = { repeatedPassword = it }, state = state)
    }
""".trimIndent()
private fun abnormalWarningCode(): String = """
    NativeFormItem(
        label = "茴香豆的茴有几种写法？",
        value = count,
        rule = listOf(
            NativeFormRule(required = true, type = "number", message = "请作答"),
            NativeFormRule(level = NativeFormRuleLevel.Warning, validator = { _, value -> (value as? Int) == 4 }, message = "建议重新检查答案"),
        ),
    ) { state ->
        NativeInputNumber(value = count, onValueChange = { count = it ?: 0 }, status = state.inputStatus)
    }
""".trimIndent()
private fun customValidationCode(): String = """
    NativeFormItem(label = "飞机场的", validationStatus = createClockStatus(inputValue), feedback = createClockFeedback(inputValue)) { state ->
        DemoTextField(value = inputValue, onValueChange = { inputValue = it }, state = state, placeholder = "请输入时间")
    }
""".trimIndent()
private fun i18nCode(): String = """
    // 根据当前语言动态返回校验提示。
    val rule = NativeFormRule(
        required = true,
        renderMessage = {
            if (locale == "语言 1") "请输入用户名" else "Please input username"
        },
    )
""".trimIndent()
private fun topCode(): String = """
    NativeForm(labelPlacement = NativeFormLabelPlacement.Top, size = size, controller = controller) {
        NativeGrid(cols = 24, xGap = 24.dp, yGap = 14.dp) {
            NativeGridItem(span = 12) {
                NativeFormItem(label = "Input", value = inputValue, rule = requiredInputRule("请输入 Input")) { state ->
                    DemoTextField(inputValue, { inputValue = it }, state, size, "Input")
                }
            }
        }
    }
""".trimIndent()
private fun leftCode(): String = """
    NativeForm(labelPlacement = NativeFormLabelPlacement.Left, labelWidth = NativeFormLabelWidth.Auto, size = size, controller = controller) {
        NativeFormItem(label = "Input", value = inputValue, rule = requiredInputRule("请输入 Input")) { state ->
            DemoTextField(inputValue, { inputValue = it }, state, size, "Input")
        }
    }
""".trimIndent()
private fun itemOnlyCode(): String = """
    NativeFormItem(
        label = "年龄",
        path = "age",
        value = age,
        rule = NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur), message = "请输入年龄"),
    ) { state ->
        DemoTextField(value = age, onValueChange = { age = it }, state = state)
    }
""".trimIndent()
private fun asyncCode(): String = """
    NativeFormRule(
        required = true,
        asyncValidator = { _, value -> delay(500); (value as? String)?.length ?: 0 >= 4 },
        message = "至少输入 4 个字符",
    )
""".trimIndent()
private fun disabledCode(): String = """
    NativeForm(disabled = disabled) {
        NativeFormItem(label = "Input", value = inputValue) { state ->
            DemoTextField(inputValue, { inputValue = it }, state, placeholder = "Input")
        }
    }
""".trimIndent()
private fun showLabelCode(): String = """
    NativeForm(showLabel = formShowLabel) {
        NativeFormItem(label = "Input", value = inputValue, showLabel = itemShowLabel) { state ->
            DemoTextField(inputValue, { inputValue = it }, state, placeholder = "Input")
        }
    }
""".trimIndent()
private fun partialRulesCode(): String = """
    controller.validate { rule -> rule.key == "a" }
""".trimIndent()
private fun customMessagesCode(): String = """
    // 统一覆盖默认 required 提示文案。
    NativeForm(
        validateMessages = NativeFormValidateMessages(required = "我们非常需要 %s"),
    ) {
        NativeFormItem(label = "Input", value = inputValue) { state ->
            DemoTextField(inputValue, { inputValue = it }, state, placeholder = "Input")
        }
    }
""".trimIndent()
private fun dynamicCode(): String = """
    hobbies.forEachIndexed { index, hobby ->
        NativeFormItem(
            label = "爱好 ${'$'}{index + 1}",
            path = "hobbies[${'$'}index].hobby",
            value = hobby.hobby,
            rule = NativeFormRule(required = true, message = "请输入爱好"),
        ) { state ->
            DemoTextField(hobby.hobby, { next -> hobbies = hobbies.update(index, hobby.copy(hobby = next)) }, state)
        }
    }
""".trimIndent()
private fun feedbackStyleCode(): String = """
    NativeFormItem(
        label = "飞机场的",
        feedbackTextAlign = TextAlign.Center,
        rule = NativeFormRule(required = true, message = "请输入时间"),
    ) { state ->
        DemoTextField(value = inputValue, onValueChange = { inputValue = it }, state = state)
    }
""".trimIndent()
private fun renderFeedbackCode(): String = """
    NativeFormItem(renderFeedback = { raw, status -> CustomFeedbackBox(text = raw.orEmpty(), status = status) }) { state ->
        DemoTextField(value = inputValue, onValueChange = { inputValue = it }, state = state)
    }
""".trimIndent()
private fun composeCode(): String = """
    state.requestValidation("input")
    state.clearValidation()
""".trimIndent()

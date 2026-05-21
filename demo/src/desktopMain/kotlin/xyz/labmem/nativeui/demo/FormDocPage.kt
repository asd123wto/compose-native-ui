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
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.components.NativeAutoComplete
import xyz.labmem.nativeui.components.NativeAutoCompleteOption
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonType
import xyz.labmem.nativeui.components.NativeCascader
import xyz.labmem.nativeui.components.NativeCascaderCheckStrategy
import xyz.labmem.nativeui.components.NativeCascaderOption
import xyz.labmem.nativeui.components.NativeCheckbox
import xyz.labmem.nativeui.components.NativeCheckboxGroup
import xyz.labmem.nativeui.components.NativeColorPicker
import xyz.labmem.nativeui.components.NativeDatePicker
import xyz.labmem.nativeui.components.NativeDatePickerType
import xyz.labmem.nativeui.components.NativeDynamicTags
import xyz.labmem.nativeui.components.NativeForm
import xyz.labmem.nativeui.components.NativeFormItem
import xyz.labmem.nativeui.components.NativeFormItemGi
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
import xyz.labmem.nativeui.components.NativeSelect
import xyz.labmem.nativeui.components.NativeSelectEntry
import xyz.labmem.nativeui.components.NativeSelectOption
import xyz.labmem.nativeui.components.NativeSlider
import xyz.labmem.nativeui.components.NativeSliderSingleValue
import xyz.labmem.nativeui.components.NativeSliderStep
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.NativeTextArea
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.components.NativeTimePicker
import xyz.labmem.nativeui.components.NativeTransfer
import xyz.labmem.nativeui.components.NativeTransferOption
import xyz.labmem.nativeui.components.NativeTreeOption
import xyz.labmem.nativeui.components.NativeTreeSelect
import xyz.labmem.nativeui.components.NativeUpload
import xyz.labmem.nativeui.components.rememberNativeFormController
import xyz.labmem.nativeui.components.rememberNativeFormItemController
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val generalOptions: List<NativeSelectEntry> = listOf("groode", "veli good", "emazing", "lidiculous")
    .map { NativeSelectOption(label = it, value = it) }

private val formTransferOptions: List<NativeTransferOption> = listOf("groode", "veli good", "emazing", "lidiculous")
    .map { NativeTransferOption(label = it, value = it) }

private val formInputNumberWidth = 252.dp

private val formCascaderOptions = listOf(
    NativeCascaderOption(
        label = "groode",
        value = "groode",
        children = listOf(NativeCascaderOption(label = "veli good", value = "veli good")),
    ),
)

private val formTreeSelectOptions = listOf(
    NativeTreeOption(
        label = "Rubber Soul",
        key = "Rubber Soul",
        children = listOf(
            NativeTreeOption(label = "Drive My Car", key = "Drive My Car"),
            NativeTreeOption(label = "Michelle", key = "Michelle"),
        ),
    ),
)

@Composable
fun FormPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "表单 Form",
        subtitle = "收集、验证信息。",
    )

    FormNumberRuleNotice()

    DocSection(title = "组件示例") {
        DocCardColumn {
            listOf(
                card("行内表单", "一个行内表单的例子。", inlineCode()) { InlineFormDemo(onPushMessage) },
                card("自定义规则", "有时候内置的 trigger 无法满足验证的需要。你可以通过设定自定义的 trigger 然后手动触发它来控制验证。", customRuleCode()) { CustomRuleDemo(onPushMessage) },
                card("异常值警告", "你可能需要对可能异常的值向用户显示警告，但是不希望 validate 方法抛出异常。", abnormalWarningCode()) { AbnormalWarningDemo(onPushMessage) },
                card("自定义验证", "你可能需要自定义验证的时机和效果，使用 validationStatus 和 feedback 来控制表项的验证效果。", customValidationCode()) { CustomValidationDemo() },
                card("国际化", "表单的规则支持 renderMessage，你可以利用它来完成验证信息的国际化。", i18nCode()) { I18nDemo() },
                card("标签上置", "使用 grid 和 form-item-gi（grid item）轻松写表单。", topCode()) { TopPlacementDemo(onPushMessage) },
                card("标签左置", "", leftCode()) { LeftPlacementDemo(onPushMessage) },
                card("只使用 FormItem", "你可以单独使用 FormItem，而不把它包在 Form 里。", itemOnlyCode()) { ItemOnlyDemo() },
                card("异步验证", "", asyncCode()) { AsyncValidationDemo(onPushMessage) },
                card("表单禁用", "", disabledCode()) { DisabledDemo() },
                card("显示/隐藏标签", "若 showLabel 在 FormItem 上未被设定，则会继承 Form 的 showLabel，默认为 true。", showLabelCode()) { ShowLabelDemo() },
                card("只执行部分规则", "在验证的过程中，你可能并不总想验证全部的表单项，你可以使用 form.validate 的第二个参数控制应用的规则。", partialRulesCode()) { PartialRulesDemo(onPushMessage) },
                card("自定义默认验证信息", "你可以自定义 async-validator 的默认验证信息；Compose 侧用 validateMessages 提供等价能力。", customMessagesCode()) { CustomMessagesDemo(onPushMessage) },
                card("动态表单", "动态增加、删除表单项。", dynamicCode()) { DynamicFormDemo(onPushMessage) },
                card("自定义反馈样式", "使用 feedbackModifier 和 feedbackTextAlign 可以自定义反馈信息的样式。", feedbackStyleCode()) { FeedbackStyleDemo() },
            )
        }
    }

    DocApiSection(
        title = "Form API",
        rows = listOf(
            DocApiRow("inline", "Boolean?", "null", "是否展示为行内表单；null 时读取全局默认，最终默认 false。"),
            DocApiRow("labelWidth", "NativeFormLabelWidth?", "null", "标签宽度；Fixed 对应 number/string，Auto 对应 label-width=\"auto\"。"),
            DocApiRow("labelAlign", "NativeFormLabelAlign?", "null", "标签文本对齐；未设置时跟随 Naive UI 默认：左置标签右对齐，上置标签左对齐。"),
            DocApiRow("labelPlacement", "NativeFormLabelPlacement", "Top", "标签显示位置：Left / Top。"),
            DocApiRow("model", "Any?", "null", "表单数据源，推荐 Map / List；path 会从 model 中读取值。"),
            DocApiRow("rules", "NativeFormRules", "emptyMap()", "验证规则，支持平铺 path 或嵌套 Map / List。"),
            DocApiRow("disabled", "Boolean?", "null", "是否禁用；null 时读取全局默认，最终默认 false。"),
            DocApiRow("size", "NativeSize?", "null", "组件尺寸；null 时读取全局默认，最终默认 Medium。"),
            DocApiRow("showRequireMark", "Boolean?", "null", "是否展示必填星号；null 时按 FormItem.required 或规则 required 推导。"),
            DocApiRow("requireMarkPlacement", "NativeFormRequireMarkPlacement", "Right", "必填星号位置：Left / Right / RightHanging。"),
            DocApiRow("showFeedback", "Boolean?", "null", "是否展示校验反馈；null 时读取全局默认，最终默认 true。"),
            DocApiRow("showLabel", "Boolean?", "null", "是否展示标签；null 时读取全局默认，最终默认 true。"),
            DocApiRow("validateMessages", "NativeFormValidateMessages", "默认值", "覆盖默认校验文案，对应 async-validator messages。"),
            DocApiRow("controller", "NativeFormController?", "null", "暴露 validate / restoreValidation / invalidateLabelWidth。"),
        ),
    )

    DocApiSection(
        title = "FormItem API",
        rows = listOf(
            DocApiRow("label", "String?", "null", "标签文本。"),
            DocApiRow("labelContent", "Composable slot", "null", "标签插槽，对应 Naive UI FormItem label slot。"),
            DocApiRow("path", "String?", "null", "从外层 Form.model 中读取值，并用同一路径匹配规则。"),
            DocApiRow("rulePath", "String?", "null", "从外层 Form.rules 读取规则的路径；未设置时使用 path。"),
            DocApiRow("rule", "NativeFormRule / List<NativeFormRule>", "emptyList()", "表项自身规则，会和外层 Form.rules 合并。"),
            DocApiRow("required", "Boolean", "false", "兼容 Naive UI 的 deprecated required 推导能力。"),
            DocApiRow("feedback", "String?", "null", "手动覆盖反馈文案。"),
            DocApiRow("renderFeedback", "Composable slot", "null", "反馈插槽，对应 Naive UI feedback slot。"),
            DocApiRow("validationStatus", "NativeFormValidationStatus?", "null", "手动覆盖验证状态：Error / Warning / Success。"),
            DocApiRow("feedbackTextAlign", "TextAlign", "Start", "Compose 映射：常用于 feedback-style=\"text-align: ...\"。"),
            DocApiRow("labelModifier / contentModifier / feedbackModifier", "Modifier", "Modifier", "Compose 映射：对应 label-style / content-style / feedback-style。"),
            DocApiRow("first", "Boolean", "false", "是否只展示首条命中的反馈。"),
            DocApiRow("ignorePathChange", "Boolean", "false", "path 变化时是否保留反馈。"),
            DocApiRow("showFeedback / showLabel / showRequireMark", "Boolean?", "null", "显式值优先；未设置时继承 Form。"),
            DocApiRow("controller", "NativeFormItemController?", "null", "暴露单项 validate / restoreValidation。"),
            DocApiRow("content state", "NativeFormItemState", "-", "子组件读取 size、disabled、status，并触发 input/change/focus/blur 校验。"),
        ),
    )

    DocApiSection(
        title = "FormItemRule API",
        rows = listOf(
            DocApiRow("required", "Boolean", "false", "是否必填。"),
            DocApiRow("type", "String?", "null", "支持 string / number / array / boolean 的常用校验。"),
            DocApiRow("min / max / len", "Int?", "null", "长度或数值约束。"),
            DocApiRow("pattern", "Regex?", "null", "正则校验。"),
            DocApiRow("allowedValues", "Collection<Any?>?", "null", "枚举值校验。"),
            DocApiRow("whitespace", "Boolean", "false", "非空字符串是否允许全空白。"),
            DocApiRow("transform", "(Any?) -> Any?", "null", "校验前转换值。"),
            DocApiRow("level", "NativeFormRuleLevel", "Error", "Error / Warning；存在 error 时会跳过 warning 规则。"),
            DocApiRow("message / renderMessage", "String? / (() -> String)?", "null", "校验反馈文案或动态文案。"),
            DocApiRow("trigger", "Collection<String>", "emptySet()", "自动触发校验时按 trigger 过滤；手动 validate 不按 trigger 过滤。"),
            DocApiRow("validator", "(rule, value) -> Any?", "null", "同步校验；返回 true/null/Unit 表示通过，String/Throwable/false 表示失败。"),
            DocApiRow("asyncValidator", "suspend (rule, value) -> Any?", "null", "异步校验。"),
            DocApiRow("key", "String?", "null", "规则唯一 key，可用于 validate 的 shouldRuleBeApplied 过滤。"),
        ),
    )

    DocApiSection(
        title = "Form Methods",
        rows = listOf(
            DocApiRow("NativeFormController.validate", "suspend (...) -> NativeFormValidationResult", "-", "校验所有带 path 的表项；Compose 返回结果对象，不使用 Promise reject。"),
            DocApiRow("restoreValidation", "() -> Unit", "-", "还原到未校验状态。"),
            DocApiRow("invalidateLabelWidth", "() -> Unit", "-", "使用 labelWidth = Auto 且标签内容变化时重新计算标签宽度。"),
            DocApiRow("NativeFormItemController.validate", "suspend (trigger?, filter?) -> NativeFormValidationResult", "-", "校验单个表项；trigger 非空时先按 rule.trigger 过滤，再应用 filter。"),
        ),
    )

    DocApiSection(
        title = "FormItemGi API",
        rows = listOf(
            DocApiRow("span / offset / suffix", "Int / Int / Boolean", "1 / 0 / false", "GridItem 参数。"),
            DocApiRow("spanResponsive / offsetResponsive", "NativeResponsiveInt?", "null", "响应式 GridItem 参数。"),
            DocApiRow("FormItem props", "同 NativeFormItem", "-", "接受 FormItem 与 GridItem 的组合参数。"),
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
private fun FormNumberRuleNotice() {
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.warning.copy(alpha = 0.08f), shape)
            .border(1.dp, palette.warning.copy(alpha = 0.22f), shape)
            .padding(12.dp),
    ) {
        Text(
            text = demoText("如果你需要为一个值为 number 类型的表项设定 required，你需要在 rule 对象中设定 type = \"number\"。"),
            color = palette.text,
            fontSize = 13.sp,
            lineHeight = 20.sp,
        )
    }
}

@Composable
private fun InlineFormDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var size by remember { mutableStateOf(NativeSize.Medium) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    val model = remember(name, age, phone) {
        mapOf(
            "user" to mapOf("name" to name, "age" to age),
            "phone" to phone,
        )
    }
    val rules = remember {
        mapOf(
            "user" to mapOf(
                "name" to NativeFormRule(required = true, message = "请输入姓名", trigger = setOf(NativeFormTrigger.Blur)),
                "age" to NativeFormRule(required = true, message = "请输入年龄", trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur)),
            ),
            "phone" to NativeFormRule(required = true, message = "请输入电话号码", trigger = setOf(NativeFormTrigger.Input)),
        )
    }

    FormSizeChooser(size = size, onSizeChange = { size = it })
    NativeForm(
        inline = true,
        labelWidth = NativeFormLabelWidth.Fixed(80.dp),
        model = model,
        rules = rules,
        size = size,
        controller = controller,
    ) {
        NativeFormItem(modifier = Modifier.width(220.dp), label = "姓名", path = "user.name") { state ->
            DemoTextField(name, { name = it }, state, size, "输入姓名")
        }
        NativeFormItem(modifier = Modifier.width(220.dp), label = "年龄", path = "user.age") { state ->
            DemoTextField(age, { age = it }, state, size, "输入年龄")
        }
        NativeFormItem(modifier = Modifier.width(220.dp), label = "电话号码", path = "phone") { state ->
            DemoTextField(phone, { phone = it }, state, size, "电话号码")
        }
        NativeFormItem {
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
    var age by remember { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf<String?>(null) }
    var repeatedPassword by remember { mutableStateOf<String?>(null) }
    val model = remember(age, password, repeatedPassword) {
        mapOf("age" to age, "password" to password, "reenteredPassword" to repeatedPassword)
    }
    val rules = remember(password) {
        mapOf(
            "age" to listOf(
                NativeFormRule(
                    required = true,
                    trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur),
                    validator = { _, value ->
                        val text = value?.toString().orEmpty()
                        when {
                            text.isBlank() -> "需要年龄"
                            !Regex("^\\d*$").matches(text) -> "年龄应该为整数"
                            text.toInt() < 18 -> "年龄应该超过十八岁"
                            else -> true
                        }
                    },
                ),
            ),
            "password" to listOf(NativeFormRule(required = true, message = "请输入密码")),
            "reenteredPassword" to listOf(
                NativeFormRule(required = true, message = "请再次输入密码", trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur)),
                NativeFormRule(
                    message = "两次密码输入不一致",
                    trigger = setOf(NativeFormTrigger.Input),
                    validator = { _, value ->
                        val source = password.orEmpty()
                        val next = value?.toString().orEmpty()
                        source.isNotEmpty() && source.startsWith(next) && source.length >= next.length
                    },
                ),
                NativeFormRule(
                    message = "两次密码输入不一致",
                    trigger = setOf(NativeFormTrigger.Blur, "password-input"),
                    validator = { _, value -> value?.toString() == password },
                ),
            ),
        )
    }

    NativeForm(model = model, rules = rules, controller = controller) {
        NativeFormItem(path = "age", label = "年龄") { state ->
            DemoTextField(age.orEmpty(), { age = it.ifEmpty { null } }, state)
        }
        NativeFormItem(path = "password", label = "密码") { state ->
            DemoTextField(
                value = password.orEmpty(),
                onValueChange = {
                    password = it.ifEmpty { null }
                    if (!repeatedPassword.isNullOrEmpty()) {
                        scope.launch { repeatedController.validate(trigger = "password-input") }
                    }
                },
                state = state,
                type = NativeInputType.Password,
            )
        }
        NativeFormItem(
            path = "reenteredPassword",
            label = "重复密码",
            first = true,
            controller = repeatedController,
        ) { state ->
            DemoTextField(
                value = repeatedPassword.orEmpty(),
                onValueChange = { repeatedPassword = it.ifEmpty { null } },
                state = state,
                type = NativeInputType.Password,
                extraDisabled = password.isNullOrEmpty(),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            NativeButton(
                text = demoText("验证"),
                round = true,
                type = NativeButtonType.Primary,
                disabled = age == null,
                onClick = {
                    scope.launch {
                        emitValidationMessage(onPushMessage, controller.validate(), successMessage = "验证成功", errorMessage = "验证失败")
                    }
                },
            )
        }
    }
    FormCodePreview(prettyPrintValue(model))
}

@Composable
private fun AbnormalWarningDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var count by remember { mutableStateOf<Int?>(null) }
    val model = remember(count) { mapOf("count" to count) }
    val rules = remember {
        mapOf(
            "count" to listOf(
                NativeFormRule(required = true, type = "number", message = "请作答", trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur)),
                NativeFormRule(
                    level = NativeFormRuleLevel.Warning,
                    trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur),
                    validator = { _, value -> if ((value as? Number)?.toInt() != 4) "你确定吗？" else true },
                ),
            ),
        )
    }

    NativeForm(inline = true, model = model, rules = rules, controller = controller) {
        NativeFormItem(label = "茴香豆的回有几种写法？", path = "count") { state ->
            NativeInputNumber(modifier = Modifier.width(formInputNumberWidth), value = count, onValueChange = { count = it }, status = state.inputStatus, disabled = state.disabled)
        }
        NativeFormItem {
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
    val options = remember {
        listOf(
            NativeSelectOption("10:28", "10:28"),
            NativeSelectOption("10:29", "10:29"),
            NativeSelectOption("10:30", "10:30"),
        )
    }

    NativeForm {
        NativeFormItem(label = "飞机场的", validationStatus = createClockStatus(inputValue), feedback = createClockFeedback(inputValue)) { state ->
            DemoTextField(value = inputValue, onValueChange = { inputValue = it }, state = state, placeholder = "", clearable = true)
        }
        NativeFormItem(
            label = "飞机场的",
            validationStatus = createClockStatus(formatClockNumber(numberValue)),
            renderFeedback = { _, status ->
                Text(
                    text = createClockFeedback(formatClockNumber(numberValue)),
                    color = formFeedbackColor(status),
                    fontSize = 14.sp,
                )
            },
        ) { state ->
            NativeInputNumber(modifier = Modifier.width(formInputNumberWidth), value = numberValue, onValueChange = { numberValue = it ?: 0 }, status = state.inputStatus, disabled = state.disabled)
        }
        NativeFormItem(label = "飞机场的", validationStatus = createClockStatus(selectValue), feedback = createClockFeedback(selectValue)) { state ->
            DemoSelect(value = selectValue, onValueChange = { selectValue = it.orEmpty() }, state = state, options = options, clearable = true)
        }
    }
}

@Composable
private fun I18nDemo() {
    val controller = rememberNativeFormItemController()
    var locale by remember { mutableStateOf("语言1") }
    var input by remember { mutableStateOf("") }
    val model = remember(input) { mapOf("input" to input) }
    val rules = remember(locale) {
        mapOf(
            "input" to NativeFormRule(
                required = true,
                trigger = setOf(NativeFormTrigger.Focus, NativeFormTrigger.Input),
                renderMessage = {
                    if (locale == "语言1") {
                        "抽离透传归因分析作为抓手为产品赋能"
                    } else {
                        "方法论是组合拳达到平台化标准"
                    }
                },
            ),
        )
    }

    LaunchedEffect(locale) {
        if (input.isBlank()) controller.validate()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeRadioGroup(value = locale, onUpdateValue = { locale = it.toString() }) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NativeRadio(value = "语言1", label = demoStaticText("语言1"))
                NativeRadio(value = "语言2", label = demoStaticText("语言2"))
            }
        }
        NativeForm(model = model, rules = rules) {
            NativeFormItem(controller = controller, label = "输入点什么去掉 error", path = "input") { state ->
                DemoTextField(value = input, onValueChange = { input = it }, state = state)
            }
        }
    }
}

@Composable
private fun TopPlacementDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    ComplexPlacementDemo(labelPlacement = NativeFormLabelPlacement.Top, onPushMessage = onPushMessage)
}

@Composable
private fun LeftPlacementDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    ComplexPlacementDemo(labelPlacement = NativeFormLabelPlacement.Left, onPushMessage = onPushMessage)
}

@Composable
private fun ComplexPlacementDemo(
    labelPlacement: NativeFormLabelPlacement,
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var size by remember { mutableStateOf(NativeSize.Medium) }
    var inputValue by remember { mutableStateOf("") }
    var textareaValue by remember { mutableStateOf("") }
    var selectValue by remember { mutableStateOf<String?>(null) }
    var multipleSelectValue by remember { mutableStateOf(emptyList<String>()) }
    var datetimeValue by remember { mutableStateOf<Any?>(null) }
    var nestedPath1 by remember { mutableStateOf<Any?>(null) }
    var nestedPath2 by remember { mutableStateOf<String?>(null) }
    var switchValue by remember { mutableStateOf(false) }
    var checkboxGroupValue by remember { mutableStateOf(emptyList<String>()) }
    var radioGroupValue by remember { mutableStateOf<String?>(null) }
    var radioButtonGroupValue by remember { mutableStateOf<String?>(null) }
    var inputNumberValue by remember { mutableStateOf<Int?>(null) }
    var timePickerValue by remember { mutableStateOf<Long?>(null) }
    var sliderValue by remember { mutableStateOf(0f) }
    var transferValue by remember { mutableStateOf<List<Any>>(emptyList()) }
    val model = complexFormModel(
        inputValue = inputValue,
        textareaValue = textareaValue,
        selectValue = selectValue,
        multipleSelectValue = multipleSelectValue,
        datetimeValue = datetimeValue,
        nestedPath1 = nestedPath1,
        nestedPath2 = nestedPath2,
        switchValue = switchValue,
        checkboxGroupValue = checkboxGroupValue,
        radioGroupValue = radioGroupValue,
        radioButtonGroupValue = radioButtonGroupValue,
        inputNumberValue = inputNumberValue,
        timePickerValue = timePickerValue,
        sliderValue = sliderValue,
        transferValue = transferValue,
    )
    val rules = remember { complexFormRules() }
    val isTop = labelPlacement == NativeFormLabelPlacement.Top

    FormSizeChooser(size = size, onSizeChange = { size = it })
    NativeForm(
        modifier = if (isTop) Modifier.fillMaxWidth() else Modifier.widthIn(max = 640.dp).fillMaxWidth(),
        model = model,
        rules = rules,
        labelPlacement = labelPlacement,
        labelWidth = if (isTop) null else NativeFormLabelWidth.Auto,
        requireMarkPlacement = if (isTop) NativeFormRequireMarkPlacement.Right else NativeFormRequireMarkPlacement.RightHanging,
        size = size,
        controller = controller,
    ) {
        if (isTop) {
            NativeGrid(cols = 24, xGap = 24.dp) {
                NativeFormItemGi(span = 12, label = "Input", path = "inputValue") { state -> DemoTextField(inputValue, { inputValue = it }, state, size, "Input") }
                NativeFormItemGi(span = 12, label = "Textarea", path = "textareaValue") { state -> DemoTextArea(textareaValue, { textareaValue = it }, state, size, "Textarea") }
                NativeFormItemGi(span = 12, label = "Select", path = "selectValue") { state -> DemoSelect(selectValue, { selectValue = it }, state, generalOptions, size, "Select") }
                NativeFormItemGi(span = 12, label = "Multiple Select", path = "multipleSelectValue") { state -> DemoMultiSelect(multipleSelectValue, { multipleSelectValue = it }, state, size) }
                NativeFormItemGi(span = 12, label = "Datetime", path = "datetimeValue") { state -> DemoDatePicker(datetimeValue, { datetimeValue = it }, state, size) }
                NativeFormItemGi(span = 12, label = "Switch", path = "switchValue") { state -> NativeSwitch(value = switchValue, onValueChange = { switchValue = it as Boolean }, disabled = state.disabled) }
                NativeFormItemGi(span = 12, label = "Checkbox Group", path = "checkboxGroupValue") { DemoCheckboxGroup(checkboxGroupValue) { checkboxGroupValue = it } }
                NativeFormItemGi(span = 12, label = "Radio Group", path = "radioGroupValue") { DemoRadioGroup(radioGroupValue) { radioGroupValue = it } }
                NativeFormItemGi(span = 12, label = "Radio Button Group", path = "radioButtonGroupValue") { DemoRadioButtonGroup(radioButtonGroupValue) { radioButtonGroupValue = it } }
                NativeFormItemGi(span = 12, label = "Input Number", path = "inputNumberValue") { state -> NativeInputNumber(modifier = Modifier.width(formInputNumberWidth), value = inputNumberValue, onValueChange = { inputNumberValue = it }, size = size, status = state.inputStatus, disabled = state.disabled) }
                NativeFormItemGi(span = 12, label = "Time Picker", path = "timePickerValue") { state -> NativeTimePicker(modifier = Modifier.fillMaxWidth(), value = timePickerValue, onUpdateValue = { next, _ -> timePickerValue = next }, size = size, status = state.inputStatus, disabled = state.disabled) }
                NativeFormItemGi(span = 12, label = "Slider", path = "sliderValue") {
                    NativeSlider(value = NativeSliderSingleValue(sliderValue), onUpdateValue = { next -> sliderValue = (next as NativeSliderSingleValue).value }, step = NativeSliderStep.Fixed(5f), size = size)
                }
                NativeFormItemGi(span = 14, label = "Transfer", path = "transferValue") {
                    NativeTransfer(modifier = Modifier.fillMaxWidth(), value = transferValue, onUpdateValue = { transferValue = it }, options = formTransferOptions, size = size)
                }
                NativeFormItemGi(span = 5, label = "Nested Path", path = "nestedValue.path1") { state ->
                    NativeCascader(modifier = Modifier.fillMaxWidth(), options = formCascaderOptions, value = nestedPath1, onValueChange = { nestedPath1 = it }, placeholder = "Nested Path 1", size = size, status = state.inputStatus, disabled = state.disabled)
                }
                NativeFormItemGi(span = 5, path = "nestedValue.path2") { state ->
                    DemoSelect(nestedPath2, { nestedPath2 = it }, state, generalOptions, size, "Nested Path 2")
                }
                NativeGridItem(span = 24) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        ValidatePrimaryButton(controller, onPushMessage, scope)
                    }
                }
            }
        } else {
            NativeFormItem(label = "Input", path = "inputValue") { state -> DemoTextField(inputValue, { inputValue = it }, state, size, "Input") }
            NativeFormItem(label = "Textarea", path = "textareaValue") { state -> DemoTextArea(textareaValue, { textareaValue = it }, state, size, "Textarea") }
            NativeFormItem(label = "Select", path = "selectValue") { state -> DemoSelect(selectValue, { selectValue = it }, state, generalOptions, size, "Select") }
            NativeFormItem(label = "Multiple Select", path = "multipleSelectValue") { state -> DemoMultiSelect(multipleSelectValue, { multipleSelectValue = it }, state, size) }
            NativeFormItem(label = "Datetime", path = "datetimeValue") { state -> DemoDatePicker(datetimeValue, { datetimeValue = it }, state, size) }
            NativeFormItem(label = "Switch", path = "switchValue") { state -> NativeSwitch(value = switchValue, onValueChange = { switchValue = it as Boolean }, disabled = state.disabled) }
            NativeFormItem(label = "Checkbox Group", path = "checkboxGroupValue") { DemoCheckboxGroup(checkboxGroupValue) { checkboxGroupValue = it } }
            NativeFormItem(label = "Radio Group", path = "radioGroupValue") { DemoRadioGroup(radioGroupValue) { radioGroupValue = it } }
            NativeFormItem(label = "Radio Button Group", path = "radioButtonGroupValue") { DemoRadioButtonGroup(radioButtonGroupValue) { radioButtonGroupValue = it } }
            NativeFormItem(label = "Input Number", path = "inputNumberValue") { state -> NativeInputNumber(modifier = Modifier.width(formInputNumberWidth), value = inputNumberValue, onValueChange = { inputNumberValue = it }, size = size, status = state.inputStatus, disabled = state.disabled) }
            NativeFormItem(label = "Time Picker", path = "timePickerValue") { state -> NativeTimePicker(modifier = Modifier.fillMaxWidth(), value = timePickerValue, onUpdateValue = { next, _ -> timePickerValue = next }, size = size, status = state.inputStatus, disabled = state.disabled) }
            NativeFormItem(label = "Slider", path = "sliderValue") {
                NativeSlider(value = NativeSliderSingleValue(sliderValue), onUpdateValue = { next -> sliderValue = (next as NativeSliderSingleValue).value }, step = NativeSliderStep.Fixed(5f), size = size)
            }
            NativeFormItem(label = "Transfer", path = "transferValue") {
                NativeTransfer(modifier = Modifier.fillMaxWidth(), value = transferValue, onUpdateValue = { transferValue = it }, options = formTransferOptions, size = size)
            }
            NativeFormItem(label = "Nested Path", showFeedback = false) {
                NativeGrid(cols = 2, xGap = 24.dp) {
                    NativeFormItemGi(path = "nestedValue.path1") { state ->
                        DemoTextField(nestedPath1?.toString().orEmpty(), { nestedPath1 = it.ifEmpty { null } }, state, size, "Nested Path 1")
                    }
                    NativeFormItemGi(path = "nestedValue.path2") { state ->
                        DemoSelect(nestedPath2, { nestedPath2 = it }, state, generalOptions, size, "Nested Path 2")
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                ValidatePrimaryButton(controller, onPushMessage, scope)
            }
        }
    }
    FormCodePreview(prettyPrintValue(model))
}

@Composable
private fun ItemOnlyDemo() {
    var value by remember { mutableStateOf("它不在 Form 里面") }
    NativeFormItem(
        label = "这是一个 FormItem",
        value = value,
        rule = NativeFormRule(
            trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur),
            validator = { _, current -> if (current?.toString() != "它不在 Form 里面") "它不在 Form 里面" else true },
        ),
    ) { state ->
        DemoTextField(value = value, onValueChange = { value = it }, state = state, placeholder = "尝试改掉这句话", clearable = true)
    }
}

@Composable
private fun AsyncValidationDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var name by remember { mutableStateOf("name") }
    var age by remember { mutableStateOf("15") }
    var address by remember { mutableStateOf("0") }
    var phone by remember { mutableStateOf("1251550092") }
    val model = remember(name, age, address, phone) {
        mapOf("user" to mapOf("name" to name, "age" to age, "address" to address), "phone" to phone)
    }
    val rules = remember {
        mapOf(
            "user" to mapOf(
                "name" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur), asyncValidator = { _, value ->
                    if (value?.toString() != "testName") "非正确名字" else true
                }),
                "age" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Input), asyncValidator = { _, value ->
                    delay(3000)
                    val number = value?.toString()?.toIntOrNull()
                    if (number == null || number <= 16) "非正确年龄" else true
                }),
            ),
            "phone" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Input), validator = { _, value ->
                Regex("^[1]+[3,8]+\\d{9}$").matches(value?.toString().orEmpty())
            }),
        )
    }

    NativeForm(inline = true, labelWidth = NativeFormLabelWidth.Fixed(80.dp), model = model, rules = rules, controller = controller) {
        NativeFormItem(modifier = Modifier.width(220.dp), label = "Name", path = "user.name") { state ->
            DemoTextField(name, { name = it }, state, placeholder = "Input Name")
        }
        NativeFormItem(modifier = Modifier.width(220.dp), label = "Age", path = "user.age") { state ->
            DemoTextField(age, { age = it }, state, placeholder = "Input Age")
        }
        NativeFormItem(modifier = Modifier.width(220.dp), label = "Adress", path = "user.address") { state ->
            DemoTextField(address, { address = it }, state, placeholder = "Input Address")
        }
        NativeFormItem(modifier = Modifier.width(220.dp), label = "Phone", path = "phone") { state ->
            DemoTextField(phone, { phone = it }, state, placeholder = "Phone Number")
        }
        NativeFormItem {
            NativeButton(
                text = demoStaticText("Validate"),
                onClick = {
                    scope.launch {
                        emitMessage(onPushMessage, "Verifying", NativeMessageType.Loading, durationMillis = 3200L)
                        emitValidationMessage(onPushMessage, controller.validate(), successMessage = "Valid", errorMessage = "Invalid")
                    }
                },
            )
        }
    }
    FormCodePreview(prettyPrintValue(model))
}

@Composable
private fun DisabledDemo() {
    var disabled by remember { mutableStateOf(false) }
    var inputValue by remember { mutableStateOf<String?>(null) }
    var selectValue by remember { mutableStateOf<String?>(null) }
    var autoCompleteValue by remember { mutableStateOf("") }
    var dynamicTagsValue by remember { mutableStateOf<List<Any>>(listOf("teacher", "frontend")) }
    var cascaderValue by remember { mutableStateOf<Any?>(null) }
    var datetimeValue by remember { mutableStateOf<Any?>(null) }
    var switchValue by remember { mutableStateOf(false) }
    var checkboxValue by remember { mutableStateOf(false) }
    var checkboxGroupValue by remember { mutableStateOf(emptyList<String>()) }
    var radioValue by remember { mutableStateOf("Definitely Maybe") }
    var radioGroupValue by remember { mutableStateOf<String?>(null) }
    var radioButtonGroupValue by remember { mutableStateOf<String?>(null) }
    var inputNumberValue by remember { mutableStateOf<Int?>(null) }
    var timePickerValue by remember { mutableStateOf<Long?>(null) }
    var colorValue by remember { mutableStateOf<String?>(null) }
    var sliderValue by remember { mutableStateOf(0f) }
    var transferValue by remember { mutableStateOf<List<Any>>(emptyList()) }
    var treeSelectValue by remember { mutableStateOf<Any?>("Drive My Car") }
    val autoCompleteOptions = remember(autoCompleteValue) {
        val prefix = autoCompleteValue.substringBefore("@")
        listOf("@gmail.com", "@163.com", "@qq.com").map { NativeAutoCompleteOption(label = prefix + it, value = prefix + it) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
        NativeForm(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
            disabled = disabled,
            labelPlacement = NativeFormLabelPlacement.Left,
            labelWidth = NativeFormLabelWidth.Fixed(160.dp),
        ) {
            NativeFormItem(label = "Input", path = "inputValue") { state -> DemoTextField(inputValue.orEmpty(), { inputValue = it.ifEmpty { null } }, state, placeholder = "Input") }
            NativeFormItem(label = "Select", path = "selectValue") { state -> DemoSelect(selectValue, { selectValue = it }, state, generalOptions, placeholder = "Select") }
            NativeFormItem(label = "Upload", path = "uploadValue") {
                NativeUpload(trigger = { open -> NativeButton(text = demoStaticText("Upload file"), onClick = open) })
            }
            NativeFormItem(label = "Auto Complete", path = "autoCompleteValue") { state ->
                NativeAutoComplete(value = autoCompleteValue, onValueChange = { autoCompleteValue = it.orEmpty() }, options = autoCompleteOptions, placeholder = "Email", status = state.inputStatus, disabled = state.disabled)
            }
            NativeFormItem(label = "Dynamic Tags", path = "dynamicTagsValue") {
                NativeDynamicTags(value = dynamicTagsValue, onUpdateValue = { dynamicTagsValue = it })
            }
            NativeFormItem(label = "Tree Select", path = "treeSelectValue") { state ->
                NativeTreeSelect(modifier = Modifier.fillMaxWidth(), options = formTreeSelectOptions, value = treeSelectValue, onValueChange = { treeSelectValue = it }, status = state.inputStatus, disabled = state.disabled)
            }
            NativeFormItem(label = "Cascader", path = "cascaderValue") { state ->
                NativeCascader(modifier = Modifier.fillMaxWidth(), options = disabledCascaderOptions(), value = cascaderValue, onValueChange = { cascaderValue = it }, placeholder = "Cascader", checkStrategy = NativeCascaderCheckStrategy.Child, size = NativeSize.Medium, status = state.inputStatus, disabled = state.disabled)
            }
            NativeFormItem(label = "Datetime", path = "datetimeValue") { state -> DemoDatePicker(datetimeValue, { datetimeValue = it }, state) }
            NativeFormItem(label = "Switch", path = "switchValue") { state -> NativeSwitch(value = switchValue, onValueChange = { switchValue = it as Boolean }, disabled = state.disabled) }
            NativeFormItem(label = "Checkbox", path = "checkboxValue") {
                NativeCheckbox(checked = checkboxValue, label = "Checkbox", onCheckedChange = { checkboxValue = it })
            }
            NativeFormItem(label = "Checkbox Group", path = "checkboxGroupValue") { DemoCheckboxGroup(checkboxGroupValue) { checkboxGroupValue = it } }
            NativeFormItem(label = "Radio", path = "radioValue") {
                NativeRadio(checked = radioValue == "Definitely Maybe", value = "Definitely Maybe", label = "Definitely Maybe", onUpdateChecked = { if (it) radioValue = "Definitely Maybe" })
            }
            NativeFormItem(label = "Radio Group", path = "radioGroupValue") { DemoRadioGroup(radioGroupValue) { radioGroupValue = it } }
            NativeFormItem(label = "Radio Button Group", path = "radioButtonGroupValue") { DemoRadioButtonGroup(radioButtonGroupValue) { radioButtonGroupValue = it } }
            NativeFormItem(label = "Input Number", path = "inputNumberValue") { state -> NativeInputNumber(modifier = Modifier.width(formInputNumberWidth), value = inputNumberValue, onValueChange = { inputNumberValue = it }, status = state.inputStatus, disabled = state.disabled) }
            NativeFormItem(label = "Time Picker", path = "timePickerValue") { state -> NativeTimePicker(modifier = Modifier.fillMaxWidth(), value = timePickerValue, onUpdateValue = { next, _ -> timePickerValue = next }, status = state.inputStatus, disabled = state.disabled) }
            NativeFormItem(label = "Color Picker", path = "colorValue") {
                NativeColorPicker(modifier = Modifier.fillMaxWidth(), value = colorValue, onValueChange = { colorValue = it })
            }
            NativeFormItem(label = "Slider", path = "sliderValue") {
                NativeSlider(value = NativeSliderSingleValue(sliderValue), onUpdateValue = { next -> sliderValue = (next as NativeSliderSingleValue).value }, step = NativeSliderStep.Fixed(5f))
            }
            NativeFormItem(label = "Transfer", path = "transferValue") {
                NativeTransfer(modifier = Modifier.fillMaxWidth(), value = transferValue, onUpdateValue = { transferValue = it }, options = formTransferOptions)
            }
        }
    }
}

@Composable
private fun ShowLabelDemo() {
    var formShowLabel by remember { mutableStateOf(true) }
    var itemShowLabel by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    val model = remember(name, age, phone) { mapOf("user" to mapOf("name" to name, "age" to age), "phone" to phone) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            ToggleLabel("Form:", formShowLabel) { formShowLabel = it }
            ToggleLabel("Form Item:", itemShowLabel) { itemShowLabel = it }
        }
        NativeForm(model = model, showLabel = formShowLabel) {
            NativeFormItem(label = "姓名", path = "user.name", showLabel = itemShowLabel) { state -> DemoTextField(name, { name = it }, state, placeholder = "输入姓名") }
            NativeFormItem(label = "年龄", path = "user.age") { state -> DemoTextField(age, { age = it }, state, placeholder = "输入年龄") }
            NativeFormItem(label = "电话号码", path = "phone") { state -> DemoTextField(phone, { phone = it }, state, placeholder = "电话号码") }
        }
    }
}

@Composable
private fun PartialRulesDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var fieldA by remember { mutableStateOf("") }
    var fieldB by remember { mutableStateOf("") }
    val model = remember(fieldA, fieldB) { mapOf("fieldA" to fieldA, "fieldB" to fieldB) }
    val rules = remember {
        mapOf(
            "fieldA" to NativeFormRule(key = "a", required = true, min = 3, message = "最短长度为 3"),
            "fieldB" to NativeFormRule(required = true, min = 2, message = "最短长度为 2"),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NativeButton(text = demoText("检查第一个字段"), onClick = { scope.launch { emitValidationMessage(onPushMessage, controller.validate { rule -> rule.key == "a" }) } })
            NativeButton(text = demoText("执行全部规则"), onClick = { scope.launch { emitValidationMessage(onPushMessage, controller.validate()) } })
            NativeButton(
                text = demoText("清空验证"),
                onClick = {
                    controller.restoreValidation()
                    emitMessage(onPushMessage, "验证已清空", NativeMessageType.Success)
                },
            )
        }
        NativeForm(model = model, rules = rules, controller = controller) {
            NativeFormItem(label = "最短长度为 3", path = "fieldA") { state -> DemoTextField(fieldA, { fieldA = it }, state) }
            NativeFormItem(label = "最短长度为 2", path = "fieldB") { state -> DemoTextField(fieldB, { fieldB = it }, state) }
        }
    }
}

@Composable
private fun CustomMessagesDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var name by remember { mutableStateOf("") }
    val model = remember(name) { mapOf("user" to mapOf("name" to name)) }
    val rules = remember {
        mapOf("user" to mapOf("name" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur))))
    }

    NativeForm(
        model = model,
        rules = rules,
        validateMessages = NativeFormValidateMessages(required = "我们非常需要 %s"),
        controller = controller,
    ) {
        NativeFormItem(label = "Name", path = "user.name") { state ->
            DemoTextField(name, { name = it }, state, placeholder = "Input Name")
        }
        NativeFormItem {
            NativeButton(text = demoText("验证"), onClick = { scope.launch { emitValidationMessage(onPushMessage, controller.validate(), successMessage = "好", errorMessage = "不好") } })
        }
    }
    FormCodePreview(prettyPrintValue(model))
}

@Composable
private fun DynamicFormDemo(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    val controller = rememberNativeFormController()
    var name by remember { mutableStateOf("") }
    val hobbies = remember { mutableStateListOf("") }
    val model = remember(name, hobbies.toList()) {
        mapOf(
            "name" to name,
            "hobbies" to hobbies.map { mapOf("hobby" to it) },
        )
    }

    NativeForm(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(), model = model, controller = controller) {
        NativeFormItem(
            label = "姓名",
            path = "name",
            rule = NativeFormRule(required = true, message = "请输入姓名", trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur)),
        ) { state ->
            DemoTextField(name, { name = it }, state, clearable = true)
        }
        hobbies.forEachIndexed { index, hobby ->
            NativeFormItem(
                label = "爱好${index + 1}",
                path = "hobbies[$index].hobby",
                rule = NativeFormRule(
                    required = true,
                    message = "请输入爱好${index + 1}",
                    trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur),
                ),
            ) { state ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.width(260.dp)) {
                        DemoTextField(hobby, { hobbies[index] = it }, state, clearable = true)
                    }
                    NativeButton(text = demoText("删除"), onClick = { hobbies.removeAt(index) })
                }
            }
        }
        NativeFormItem {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NativeButton(text = demoText("验证"), onClick = { scope.launch { emitValidationMessage(onPushMessage, controller.validate()) } })
                NativeButton(text = demoText("增加"), onClick = { hobbies.add("") })
            }
        }
    }
}

@Composable
private fun FeedbackStyleDemo() {
    var input by remember { mutableStateOf<String?>(null) }
    val model = remember(input) { mapOf("input" to input) }
    NativeForm(model = model) {
        NativeFormItem(
            label = "Feedback 居中",
            path = "input",
            rule = NativeFormRule(required = true, type = "string", message = "居中的 feedback", trigger = setOf(NativeFormTrigger.Input, NativeFormTrigger.Blur)),
            feedbackTextAlign = TextAlign.Center,
        ) { state ->
            DemoTextField(input.orEmpty(), { input = it.ifEmpty { null } }, state)
        }
    }
}

@Composable
private fun ValidatePrimaryButton(
    controller: xyz.labmem.nativeui.components.NativeFormController,
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    scope: kotlinx.coroutines.CoroutineScope,
) {
    NativeButton(
        text = demoText("验证"),
        type = NativeButtonType.Primary,
        round = true,
        onClick = {
            scope.launch {
                emitValidationMessage(onPushMessage, controller.validate(), successMessage = "验证成功", errorMessage = "验证失败")
            }
        },
    )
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
    extraDisabled: Boolean = false,
) {
    NativeTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        type = type,
        size = size,
        status = state.inputStatus,
        disabled = state.disabled || extraDisabled,
        clearable = clearable,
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
        modifier = Modifier.fillMaxWidth(),
        options = options,
        value = value,
        onValueChange = onValueChange,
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
        modifier = Modifier.fillMaxWidth(),
        options = generalOptions,
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = onValuesChange,
        multiple = true,
        size = size,
        status = state.inputStatus,
        disabled = state.disabled,
        placeholder = "Select",
    )
}

@Composable
private fun DemoDatePicker(
    value: Any?,
    onUpdateValue: (Any?) -> Unit,
    state: NativeFormItemState,
    size: NativeSize = NativeSize.Medium,
) {
    NativeDatePicker(
        modifier = Modifier.fillMaxWidth(),
        value = value,
        onUpdateValue = { next, _ -> onUpdateValue(next) },
        type = NativeDatePickerType.Datetime,
        size = size,
        status = state.inputStatus,
        disabled = state.disabled,
    )
}

@Composable
private fun DemoCheckboxGroup(value: List<String>, onValueChange: (List<String>) -> Unit) {
    NativeCheckboxGroup(value = value, onUpdateValue = { values, _ -> onValueChange(values.map(Any::toString)) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NativeCheckbox(value = "Option 1", label = "Option 1")
            NativeCheckbox(value = "Option 2", label = "Option 2")
            NativeCheckbox(value = "Option 3", label = "Option 3")
        }
    }
}

@Composable
private fun DemoRadioGroup(value: String?, onValueChange: (String?) -> Unit) {
    NativeRadioGroup(value = value, onUpdateValue = { onValueChange(it.toString()) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NativeRadio(value = "Radio 1", label = "Radio 1")
            NativeRadio(value = "Radio 2", label = "Radio 2")
            NativeRadio(value = "Radio 3", label = "Radio 3")
        }
    }
}

@Composable
private fun DemoRadioButtonGroup(value: String?, onValueChange: (String?) -> Unit) {
    NativeRadioGroup(value = value, onUpdateValue = { onValueChange(it.toString()) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            NativeRadioButton(value = "Radio 1", label = "Radio 1")
            NativeRadioButton(value = "Radio 2", label = "Radio 2")
            NativeRadioButton(value = "Radio 3", label = "Radio 3")
        }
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
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp), modifier = Modifier.padding(bottom = 12.dp)) {
            NativeRadioButton(value = NativeSize.Small.name, label = "小")
            NativeRadioButton(value = NativeSize.Medium.name, label = "中")
            NativeRadioButton(value = NativeSize.Large.name, label = "大")
        }
    }
}

@Composable
private fun ToggleLabel(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text = text, color = NativeThemeDefaults.palette.text, fontSize = 14.sp)
        NativeSwitch(value = checked, onValueChange = { onChange(it as Boolean) })
    }
}

@Composable
private fun FormCodePreview(text: String) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
    ) {
        SelectionContainer {
            Text(
                text = text,
                color = palette.text,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}

@Composable
private fun formFeedbackColor(status: NativeFormValidationStatus?) = when (status) {
    NativeFormValidationStatus.Error -> NativeThemeDefaults.palette.error
    NativeFormValidationStatus.Warning -> NativeThemeDefaults.palette.warning
    NativeFormValidationStatus.Success -> NativeThemeDefaults.palette.success
    null -> NativeThemeDefaults.palette.textMuted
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

private fun complexFormModel(
    inputValue: String,
    textareaValue: String,
    selectValue: String?,
    multipleSelectValue: List<String>,
    datetimeValue: Any?,
    nestedPath1: Any?,
    nestedPath2: String?,
    switchValue: Boolean,
    checkboxGroupValue: List<String>,
    radioGroupValue: String?,
    radioButtonGroupValue: String?,
    inputNumberValue: Int?,
    timePickerValue: Long?,
    sliderValue: Float,
    transferValue: List<Any>,
): Map<String, Any?> = mapOf(
    "inputValue" to inputValue,
    "textareaValue" to textareaValue,
    "selectValue" to selectValue,
    "multipleSelectValue" to multipleSelectValue,
    "datetimeValue" to datetimeValue,
    "nestedValue" to mapOf("path1" to nestedPath1, "path2" to nestedPath2),
    "switchValue" to switchValue,
    "checkboxGroupValue" to checkboxGroupValue,
    "radioGroupValue" to radioGroupValue,
    "radioButtonGroupValue" to radioButtonGroupValue,
    "inputNumberValue" to inputNumberValue,
    "timePickerValue" to timePickerValue,
    "sliderValue" to sliderValue,
    "transferValue" to transferValue,
)

private fun complexFormRules(): Map<String, Any?> = mapOf(
    "inputValue" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Input), message = "请输入 inputValue"),
    "textareaValue" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Input), message = "请输入 textareaValue"),
    "selectValue" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Change), message = "请选择 selectValue"),
    "multipleSelectValue" to NativeFormRule(type = "array", required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Change), message = "请选择 multipleSelectValue"),
    "datetimeValue" to NativeFormRule(type = "number", required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Change), message = "请输入 datetimeValue"),
    "nestedValue" to mapOf(
        "path1" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Input), message = "请输入 nestedValue.path1"),
        "path2" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Change), message = "请输入 nestedValue.path2"),
    ),
    "checkboxGroupValue" to NativeFormRule(type = "array", required = true, trigger = setOf(NativeFormTrigger.Change), message = "请选择 checkboxGroupValue"),
    "radioGroupValue" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Change), message = "请选择 radioGroupValue"),
    "radioButtonGroupValue" to NativeFormRule(required = true, trigger = setOf(NativeFormTrigger.Change), message = "请选择 radioButtonGroupValue"),
    "inputNumberValue" to NativeFormRule(type = "number", required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Change), message = "请输入 inputNumberValue"),
    "timePickerValue" to NativeFormRule(type = "number", required = true, trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Change), message = "请输入 timePickerValue"),
    "sliderValue" to NativeFormRule(trigger = setOf(NativeFormTrigger.Blur, NativeFormTrigger.Change), message = "sliderValue 需要大于 50", validator = { _, value -> (value as? Number)?.toFloat()?.let { it > 50f } == true }),
    "transferValue" to NativeFormRule(type = "array", required = true, trigger = setOf(NativeFormTrigger.Change), message = "请输入 transferValue"),
)

private fun disabledCascaderOptions(): List<NativeCascaderOption> {
    fun gen(depth: Int = 2, iterator: Int = 1, prefix: String = ""): List<NativeCascaderOption> {
        return (1..12).map { index ->
            val value = if (iterator == 1) "$index" else "$prefix-$index"
            NativeCascaderOption(
                value = value,
                label = value,
                disabled = index % 5 == 0,
                children = if (iterator < depth) gen(depth, iterator + 1, value) else null,
            )
        }
    }
    return gen()
}

private fun prettyPrintValue(value: Any?, indent: String = ""): String {
    return when (value) {
        is Map<*, *> -> {
            if (value.isEmpty()) {
                "{}"
            } else {
                value.entries.joinToString(separator = ",\n", prefix = "{\n", postfix = "\n$indent}") { (key, child) ->
                    "$indent  \"${escapeJsonString(key.toString())}\": ${prettyPrintValue(child, "$indent  ")}"
                }
            }
        }
        is List<*> -> {
            if (value.isEmpty()) {
                "[]"
            } else {
                value.joinToString(separator = ",\n", prefix = "[\n", postfix = "\n$indent]") { child ->
                    "$indent  ${prettyPrintValue(child, "$indent  ")}"
                }
            }
        }
        is String -> "\"${escapeJsonString(value)}\""
        null -> "null"
        else -> value.toString()
    }
}

private fun escapeJsonString(value: String): String {
    return buildString {
        value.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(char)
            }
        }
    }
}

private fun inlineCode(): String = """
    NativeForm(inline = true, labelWidth = NativeFormLabelWidth.Fixed(80.dp), model = model, rules = rules) {
        NativeFormItem(label = "姓名", path = "user.name") { state ->
            NativeTextField(value = name, onValueChange = { name = it }, status = state.inputStatus)
        }
        NativeFormItem(label = "年龄", path = "user.age") { state ->
            NativeTextField(value = age, onValueChange = { age = it }, status = state.inputStatus)
        }
    }
""".trimIndent()

private fun customRuleCode(): String = """
    NativeFormItem(
        path = "reenteredPassword",
        first = true,
        controller = repeatedController,
    ) { state ->
        NativeTextField(value = repeatedPassword.orEmpty(), onValueChange = { repeatedPassword = it }, type = NativeInputType.Password)
    }
""".trimIndent()

private fun abnormalWarningCode(): String = """
    NativeFormRule(
        level = NativeFormRuleLevel.Warning,
        validator = { _, value -> if ((value as? Number)?.toInt() != 4) "你确定吗？" else true },
    )
""".trimIndent()

private fun customValidationCode(): String = """
    NativeFormItem(
        label = "飞机场的",
        validationStatus = createClockStatus(inputValue),
        feedback = createClockFeedback(inputValue),
    ) { state ->
        NativeTextField(value = inputValue, onValueChange = { inputValue = it }, status = state.inputStatus)
    }
""".trimIndent()

private fun i18nCode(): String = """
    NativeFormRule(
        required = true,
        renderMessage = {
            if (locale == "语言1") "抽离透传归因分析作为抓手为产品赋能"
            else "方法论是组合拳达到平台化标准"
        },
    )
""".trimIndent()

private fun topCode(): String = """
    NativeForm(model = model, rules = rules, labelPlacement = NativeFormLabelPlacement.Top) {
        NativeGrid(cols = 24, xGap = 24.dp) {
            NativeFormItemGi(span = 12, label = "Input", path = "inputValue") { state ->
                NativeTextField(value = inputValue, onValueChange = { inputValue = it }, status = state.inputStatus)
            }
            NativeFormItemGi(span = 14, label = "Transfer", path = "transferValue") {
                NativeTransfer(value = transferValue, onUpdateValue = { transferValue = it }, options = options)
            }
        }
    }
""".trimIndent()

private fun leftCode(): String = """
    NativeForm(
        labelPlacement = NativeFormLabelPlacement.Left,
        labelWidth = NativeFormLabelWidth.Auto,
        requireMarkPlacement = NativeFormRequireMarkPlacement.RightHanging,
    ) {
        NativeFormItem(label = "Input", path = "inputValue") { state ->
            NativeTextField(value = inputValue, onValueChange = { inputValue = it }, status = state.inputStatus)
        }
    }
""".trimIndent()

private fun itemOnlyCode(): String = """
    NativeFormItem(label = "这是一个 FormItem", value = value, rule = rule) { state ->
        NativeTextField(value = value, onValueChange = { value = it }, status = state.inputStatus)
    }
""".trimIndent()

private fun asyncCode(): String = """
    NativeFormRule(
        required = true,
        asyncValidator = { _, value ->
            delay(3000)
            if (value?.toString() == "testName") true else "非正确名字"
        },
    )
""".trimIndent()

private fun disabledCode(): String = """
    NativeForm(disabled = disabled, labelPlacement = NativeFormLabelPlacement.Left, labelWidth = NativeFormLabelWidth.Fixed(160.dp)) {
        NativeFormItem(label = "Input") { state ->
            NativeTextField(value = inputValue, onValueChange = { inputValue = it }, disabled = state.disabled)
        }
    }
""".trimIndent()

private fun showLabelCode(): String = """
    NativeForm(showLabel = formShowLabel) {
        NativeFormItem(label = "姓名", showLabel = formItemShowLabel) { state ->
            NativeTextField(value = name, onValueChange = { name = it }, status = state.inputStatus)
        }
    }
""".trimIndent()

private fun partialRulesCode(): String = """
    controller.validate { rule -> rule.key == "a" }
""".trimIndent()

private fun customMessagesCode(): String = """
    NativeForm(
        validateMessages = NativeFormValidateMessages(required = "我们非常需要 %s"),
        model = model,
        rules = rules,
    ) { ... }
""".trimIndent()

private fun dynamicCode(): String = """
    hobbies.forEachIndexed { index, hobby ->
        NativeFormItem(
            label = "爱好${'$'}{index + 1}",
            path = "hobbies[${'$'}index].hobby",
            rule = NativeFormRule(required = true, message = "请输入爱好${'$'}{index + 1}"),
        ) { state ->
            NativeTextField(value = hobby, onValueChange = { hobbies[index] = it }, status = state.inputStatus)
        }
    }
""".trimIndent()

private fun feedbackStyleCode(): String = """
    NativeFormItem(
        feedbackTextAlign = TextAlign.Center,
        feedbackModifier = Modifier.fillMaxWidth(),
    ) { state -> ... }
""".trimIndent()

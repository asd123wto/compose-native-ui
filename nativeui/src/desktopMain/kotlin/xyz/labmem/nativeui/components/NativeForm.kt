package xyz.labmem.nativeui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

typealias NativeFormRules = Map<String, Any?>

private val NativeFormPathTokenRegex = Regex("([^.\\[\\]]+)|\\[(\\d+)\\]")

object NativeFormTrigger {
    const val Input: String = "input"
    const val Blur: String = "blur"
    const val Change: String = "change"
    const val Focus: String = "focus"
}

enum class NativeFormLabelPlacement {
    Left,
    Top,
}

enum class NativeFormLabelAlign {
    Left,
    Right,
}

enum class NativeFormRuleLevel {
    Error,
    Warning,
}

enum class NativeFormValidationStatus {
    Error,
    Warning,
    Success,
}

enum class NativeFormRequireMarkPlacement {
    Left,
    Right,
    RightHanging,
}

sealed interface NativeFormLabelWidth {
    data object Auto : NativeFormLabelWidth
    data class Fixed(val width: Dp) : NativeFormLabelWidth
}

/*
data class NativeFormValidateMessages(
    val required: String = "%s 为必填项",
    val type: String = "%s 类型不合法",
    val min: String = "%s 的长度或数值至少为 %d",
    val validationFailed: String = "%s 校验失败",
)
*/

data class NativeFormValidateMessages(
    val required: String = "%s 为必填项",
    val type: String = "%s 的类型不正确",
    val min: String = "%s 的长度或数值至少为 %d",
    val validationFailed: String = "%s 校验失败",
)

data class NativeFormRule(
    val key: String? = null,
    val required: Boolean = false,
    val type: String? = null,
    val min: Int? = null,
    val level: NativeFormRuleLevel = NativeFormRuleLevel.Error,
    val message: String? = null,
    val renderMessage: (() -> String)? = null,
    val trigger: Collection<String> = emptySet(),
    val validator: ((NativeFormRule, Any?) -> Any?)? = null,
    val asyncValidator: (suspend (NativeFormRule, Any?) -> Any?)? = null,
)

data class NativeFormValidationError(
    val path: String?,
    val label: String?,
    val message: String,
    val level: NativeFormRuleLevel,
    val ruleKey: String? = null,
)

data class NativeFormValidationResult(
    val errors: List<NativeFormValidationError> = emptyList(),
    val warnings: List<NativeFormValidationError> = emptyList(),
) {
    val valid: Boolean
        get() = errors.isEmpty()
}

data class NativeFormItemState(
    val inputStatus: NativeStatus,
    val validationStatus: NativeFormValidationStatus?,
    val feedback: String?,
    val disabled: Boolean,
    val requestValidation: (String?) -> Unit,
    val clearValidation: () -> Unit,
    val size: NativeSize = NativeSize.Medium,
)

internal val LocalNativeFormItemState = staticCompositionLocalOf<NativeFormItemState?> { null }

@Stable
class NativeFormController {
    internal var validateAction: (suspend (((NativeFormRule) -> Boolean)?) -> NativeFormValidationResult)? = null
    internal var restoreValidationAction: (() -> Unit)? = null
    internal var invalidateLabelWidthAction: (() -> Unit)? = null

    suspend fun validate(
        shouldRuleBeApplied: ((NativeFormRule) -> Boolean)? = null,
    ): NativeFormValidationResult {
        return validateAction?.invoke(shouldRuleBeApplied) ?: NativeFormValidationResult()
    }

    fun restoreValidation() = restoreValidationAction?.invoke()

    fun invalidateLabelWidth() = invalidateLabelWidthAction?.invoke()
}

@Composable
fun rememberNativeFormController(): NativeFormController = remember { NativeFormController() }

@Stable
class NativeFormItemController {
    internal var validateAction: (suspend (String?, ((NativeFormRule) -> Boolean)?) -> NativeFormValidationResult)? = null
    internal var restoreValidationAction: (() -> Unit)? = null

    suspend fun validate(
        trigger: String? = null,
        shouldRuleBeApplied: ((NativeFormRule) -> Boolean)? = null,
    ): NativeFormValidationResult {
        return validateAction?.invoke(trigger, shouldRuleBeApplied) ?: NativeFormValidationResult()
    }

    fun restoreValidation() = restoreValidationAction?.invoke()
}

@Composable
fun rememberNativeFormItemController(): NativeFormItemController = remember { NativeFormItemController() }

@Composable
fun NativeFormItem(
    modifier: Modifier = Modifier,
    label: String? = null,
    path: String? = null,
    value: Any? = null,
    rule: NativeFormRule,
    rulePath: String? = null,
    feedback: String? = null,
    first: Boolean = false,
    ignorePathChange: Boolean = false,
    labelWidth: NativeFormLabelWidth? = null,
    labelPlacement: NativeFormLabelPlacement? = null,
    labelAlign: NativeFormLabelAlign? = null,
    size: NativeSize? = null,
    disabled: Boolean = false,
    showFeedback: Boolean? = null,
    showLabel: Boolean? = null,
    showRequireMark: Boolean? = null,
    requireMarkPlacement: NativeFormRequireMarkPlacement? = null,
    validationStatus: NativeFormValidationStatus? = null,
    feedbackTextAlign: TextAlign = TextAlign.Start,
    renderFeedback: (@Composable (String?, NativeFormValidationStatus?) -> Unit)? = null,
    controller: NativeFormItemController? = null,
    content: @Composable (NativeFormItemState) -> Unit,
) {
    NativeFormItem(
        modifier = modifier,
        label = label,
        path = path,
        value = value,
        rule = listOf(rule),
        rulePath = rulePath,
        feedback = feedback,
        first = first,
        ignorePathChange = ignorePathChange,
        labelWidth = labelWidth,
        labelPlacement = labelPlacement,
        labelAlign = labelAlign,
        size = size,
        disabled = disabled,
        showFeedback = showFeedback,
        showLabel = showLabel,
        showRequireMark = showRequireMark,
        requireMarkPlacement = requireMarkPlacement,
        validationStatus = validationStatus,
        feedbackTextAlign = feedbackTextAlign,
        renderFeedback = renderFeedback,
        controller = controller,
        content = content,
    )
}

private class NativeRegisteredFormItem {
    var validateAction: suspend (((NativeFormRule) -> Boolean)?) -> NativeFormValidationResult = { NativeFormValidationResult() }
    var restoreAction: () -> Unit = {}
}

private data class NativeFormContext(
    val inline: Boolean,
    val labelPlacement: NativeFormLabelPlacement,
    val labelAlign: NativeFormLabelAlign,
    val labelWidth: NativeFormLabelWidth?,
    val size: NativeSize,
    val disabled: Boolean,
    val showFeedback: Boolean,
    val showLabel: Boolean,
    val showRequireMark: Boolean,
    val requireMarkPlacement: NativeFormRequireMarkPlacement,
    val model: Any?,
    val rules: NativeFormRules,
    val validateMessages: NativeFormValidateMessages,
    val registerItem: (NativeRegisteredFormItem) -> Unit,
    val unregisterItem: (NativeRegisteredFormItem) -> Unit,
    val reportLabelWidth: (Any, Int) -> Unit,
    val clearLabelWidths: () -> Unit,
    val resolvedAutoLabelWidth: Dp,
)

private val LocalNativeFormContext = staticCompositionLocalOf<NativeFormContext?> { null }

@Composable
fun NativeForm(
    modifier: Modifier = Modifier,
    inline: Boolean = false,
    labelWidth: NativeFormLabelWidth? = null,
    labelAlign: NativeFormLabelAlign = NativeFormLabelAlign.Left,
    labelPlacement: NativeFormLabelPlacement = NativeFormLabelPlacement.Top,
    model: Any? = null,
    rules: NativeFormRules = emptyMap(),
    validateMessages: NativeFormValidateMessages = NativeFormValidateMessages(),
    showFeedback: Boolean = true,
    showLabel: Boolean = true,
    showRequireMark: Boolean = true,
    requireMarkPlacement: NativeFormRequireMarkPlacement = NativeFormRequireMarkPlacement.Right,
    disabled: Boolean = false,
    size: NativeSize = NativeSize.Medium,
    controller: NativeFormController? = null,
    content: @Composable () -> Unit,
) {
    val registeredItems = remember { mutableStateListOf<NativeRegisteredFormItem>() }
    val labelWidths = remember { mutableStateMapOf<Any, Int>() }
    val density = LocalDensity.current
    val resolvedAutoLabelWidth = with(density) {
        (labelWidths.values.maxOrNull() ?: 0).toDp()
    }

    controller?.validateAction = { shouldRuleBeApplied ->
        val errors = mutableListOf<NativeFormValidationError>()
        val warnings = mutableListOf<NativeFormValidationError>()
        registeredItems.toList().forEach { item ->
            val result = item.validateAction(shouldRuleBeApplied)
            errors += result.errors
            warnings += result.warnings
        }
        NativeFormValidationResult(errors = errors, warnings = warnings)
    }
    controller?.restoreValidationAction = {
        registeredItems.toList().forEach { item -> item.restoreAction() }
    }
    controller?.invalidateLabelWidthAction = {
        labelWidths.clear()
    }

    DisposableEffect(controller) {
        onDispose {
            controller?.validateAction = null
            controller?.restoreValidationAction = null
            controller?.invalidateLabelWidthAction = null
        }
    }

    val context = remember(
        inline,
        labelPlacement,
        labelAlign,
        labelWidth,
        size,
        disabled,
        showFeedback,
        showLabel,
        showRequireMark,
        requireMarkPlacement,
        model,
        rules,
        validateMessages,
        resolvedAutoLabelWidth,
    ) {
        NativeFormContext(
            inline = inline,
            labelPlacement = labelPlacement,
            labelAlign = labelAlign,
            labelWidth = labelWidth,
            size = size,
            disabled = disabled,
            showFeedback = showFeedback,
            showLabel = showLabel,
            showRequireMark = showRequireMark,
            requireMarkPlacement = requireMarkPlacement,
            model = model,
            rules = rules,
            validateMessages = validateMessages,
            registerItem = { item ->
                if (!registeredItems.contains(item)) registeredItems += item
            },
            unregisterItem = { item ->
                registeredItems.remove(item)
            },
            reportLabelWidth = { key, width ->
                labelWidths[key] = width
            },
            clearLabelWidths = {
                labelWidths.clear()
            },
            resolvedAutoLabelWidth = resolvedAutoLabelWidth,
        )
    }

    CompositionLocalProvider(LocalNativeFormContext provides context) {
        if (inline) {
            FlowRow(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                content()
            }
        } else {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                content()
            }
        }
    }
}

@Composable
fun NativeFormItem(
    modifier: Modifier = Modifier,
    label: String? = null,
    path: String? = null,
    value: Any? = null,
    rule: List<NativeFormRule> = emptyList(),
    rulePath: String? = null,
    feedback: String? = null,
    first: Boolean = false,
    ignorePathChange: Boolean = false,
    labelWidth: NativeFormLabelWidth? = null,
    labelPlacement: NativeFormLabelPlacement? = null,
    labelAlign: NativeFormLabelAlign? = null,
    size: NativeSize? = null,
    disabled: Boolean = false,
    showFeedback: Boolean? = null,
    showLabel: Boolean? = null,
    showRequireMark: Boolean? = null,
    requireMarkPlacement: NativeFormRequireMarkPlacement? = null,
    validationStatus: NativeFormValidationStatus? = null,
    feedbackTextAlign: TextAlign = TextAlign.Start,
    renderFeedback: (@Composable (String?, NativeFormValidationStatus?) -> Unit)? = null,
    controller: NativeFormItemController? = null,
    content: @Composable (NativeFormItemState) -> Unit,
) {
    val formContext = LocalNativeFormContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val itemSize = size ?: formContext?.size ?: NativeSize.Medium
    val itemDisabled = disabled || (formContext?.disabled == true)
    val itemShowFeedback = showFeedback ?: formContext?.showFeedback ?: true
    val itemShowLabel = showLabel ?: formContext?.showLabel ?: true
    val itemShowRequireMark = showRequireMark ?: formContext?.showRequireMark ?: true
    val itemRequireMarkPlacement = requireMarkPlacement ?: formContext?.requireMarkPlacement ?: NativeFormRequireMarkPlacement.Right
    val itemLabelPlacement = labelPlacement ?: formContext?.labelPlacement ?: NativeFormLabelPlacement.Top
    val itemLabelAlign = labelAlign ?: formContext?.labelAlign ?: NativeFormLabelAlign.Left
    val itemLabelWidth = labelWidth ?: formContext?.labelWidth
    val labelText = label ?: path?.substringAfterLast('.')?.substringAfterLast(']') ?: rulePath
    val itemPath = path ?: rulePath
    val validateMessages = formContext?.validateMessages ?: NativeFormValidateMessages()
    val resolvedValue = if (value != null || itemPath == null) value else resolvePathValue(formContext?.model, itemPath)
    val formRules = remember(formContext?.rules, path, rulePath) {
        resolveRulesForPath(formContext?.rules, rulePath ?: path)
    }
    val effectiveRules = remember(rule, formRules) { buildList { addAll(rule); addAll(formRules) } }
    val labelMeasureKey = remember { Any() }
    val registeredItem = remember { NativeRegisteredFormItem() }

    var runtimeStatus by remember { mutableStateOf<NativeFormValidationStatus?>(null) }
    var runtimeFeedback by remember { mutableStateOf<String?>(null) }
    var previousPath by remember { mutableStateOf(itemPath) }
    var previousValueKey by remember { mutableStateOf(stableValueKey(resolvedValue)) }
    var initialized by remember { mutableStateOf(false) }

    fun clearValidation() {
        runtimeStatus = null
        runtimeFeedback = null
    }

    suspend fun validateNow(
        trigger: String? = null,
        shouldRuleBeApplied: ((NativeFormRule) -> Boolean)? = null,
    ): NativeFormValidationResult {
        if (validationStatus != null || feedback != null) return NativeFormValidationResult()
        val result = validateFormRules(
            value = resolvedValue,
            path = itemPath,
            label = labelText,
            rules = effectiveRules,
            validateMessages = validateMessages,
            trigger = trigger,
            first = first,
            shouldRuleBeApplied = shouldRuleBeApplied,
        )
        runtimeStatus = when {
            result.errors.isNotEmpty() -> NativeFormValidationStatus.Error
            result.warnings.isNotEmpty() -> NativeFormValidationStatus.Warning
            else -> null
        }
        runtimeFeedback = result.errors.firstOrNull()?.message ?: result.warnings.firstOrNull()?.message
        return result
    }

    fun requestValidation(trigger: String? = null) {
        scope.launch {
            validateNow(trigger = trigger)
        }
    }

    DisposableEffect(formContext, registeredItem) {
        formContext?.registerItem?.invoke(registeredItem)
        onDispose {
            formContext?.unregisterItem?.invoke(registeredItem)
        }
    }

    registeredItem.validateAction = { shouldRuleBeApplied ->
        validateNow(shouldRuleBeApplied = shouldRuleBeApplied)
    }
    registeredItem.restoreAction = ::clearValidation

    controller?.validateAction = { trigger, shouldRuleBeApplied ->
        validateNow(trigger = trigger, shouldRuleBeApplied = shouldRuleBeApplied)
    }
    controller?.restoreValidationAction = ::clearValidation

    DisposableEffect(controller) {
        onDispose {
            controller?.validateAction = null
            controller?.restoreValidationAction = null
        }
    }

    LaunchedEffect(itemPath, ignorePathChange) {
        if (initialized && !ignorePathChange && previousPath != itemPath) {
            clearValidation()
        }
        previousPath = itemPath
    }

    LaunchedEffect(stableValueKey(resolvedValue), effectiveRules) {
        val currentValueKey = stableValueKey(resolvedValue)
        if (!initialized) {
            initialized = true
            previousValueKey = currentValueKey
            return@LaunchedEffect
        }
        if (currentValueKey == previousValueKey) return@LaunchedEffect
        previousValueKey = currentValueKey
        if (effectiveRules.any { NativeFormTrigger.Input in it.trigger || NativeFormTrigger.Change in it.trigger }) {
            validateNow(trigger = "__value_change__")
        }
    }

    val mergedValidationStatus = validationStatus ?: runtimeStatus
    val mergedFeedback = feedback ?: runtimeFeedback
    val inputStatus = when (mergedValidationStatus) {
        NativeFormValidationStatus.Error -> NativeStatus.Error
        NativeFormValidationStatus.Warning -> NativeStatus.Warning
        NativeFormValidationStatus.Success -> NativeStatus.Success
        null -> NativeStatus.Default
    }
    val requireMarkVisible = itemShowRequireMark && effectiveRules.any { it.required }
    val labelFontSize = when (itemSize) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val resolvedLabelWidth = when (val width = itemLabelWidth) {
        is NativeFormLabelWidth.Fixed -> width.width
        NativeFormLabelWidth.Auto -> formContext?.resolvedAutoLabelWidth ?: 0.dp
        null -> 0.dp
    }
    val state = NativeFormItemState(
        inputStatus = inputStatus,
        validationStatus = mergedValidationStatus,
        feedback = mergedFeedback,
        disabled = itemDisabled,
        requestValidation = ::requestValidation,
        clearValidation = ::clearValidation,
        size = itemSize,
    )

    val itemModifier = if (formContext?.inline == true) modifier.widthIn(min = 0.dp) else modifier.fillMaxWidth()

    Column(
        modifier = itemModifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (itemLabelPlacement == NativeFormLabelPlacement.Left) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                if (itemShowLabel && !labelText.isNullOrBlank()) {
                    FormItemLabel(
                        text = labelText,
                        fontSize = labelFontSize,
                        align = itemLabelAlign,
                        width = resolvedLabelWidth,
                        required = requireMarkVisible,
                        requireMarkPlacement = itemRequireMarkPlacement,
                        modifier = Modifier.onSizeChanged { sizePx ->
                            if (itemLabelWidth == NativeFormLabelWidth.Auto) {
                                formContext?.reportLabelWidth?.invoke(labelMeasureKey, sizePx.width)
                            }
                        },
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CompositionLocalProvider(LocalNativeFormItemState provides state) {
                        content(state)
                    }
                    if (itemShowFeedback && !mergedFeedback.isNullOrBlank()) {
                        FormItemFeedback(
                            feedback = mergedFeedback,
                            status = mergedValidationStatus,
                            textAlign = feedbackTextAlign,
                            renderFeedback = renderFeedback,
                        )
                    }
                }
            }
        } else {
            if (itemShowLabel && !labelText.isNullOrBlank()) {
                FormItemLabel(
                    text = labelText,
                    fontSize = labelFontSize,
                    align = itemLabelAlign,
                    width = 0.dp,
                    required = requireMarkVisible,
                    requireMarkPlacement = itemRequireMarkPlacement,
                    modifier = Modifier.onSizeChanged { sizePx ->
                        if (itemLabelWidth == NativeFormLabelWidth.Auto) {
                            formContext?.reportLabelWidth?.invoke(labelMeasureKey, sizePx.width)
                        }
                    },
                )
            }
            CompositionLocalProvider(LocalNativeFormItemState provides state) {
                content(state)
            }
            if (itemShowFeedback && !mergedFeedback.isNullOrBlank()) {
                FormItemFeedback(
                    feedback = mergedFeedback,
                    status = mergedValidationStatus,
                    textAlign = feedbackTextAlign,
                    renderFeedback = renderFeedback,
                )
            }
        }
    }
}

@Composable
private fun FormItemLabel(
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    align: NativeFormLabelAlign,
    width: Dp,
    required: Boolean,
    requireMarkPlacement: NativeFormRequireMarkPlacement,
    modifier: Modifier = Modifier,
) {
    val palette = NativeThemeDefaults.palette
    val contentAlignment = when (align) {
        NativeFormLabelAlign.Left -> Alignment.CenterStart
        NativeFormLabelAlign.Right -> Alignment.CenterEnd
    }
    val textAlign = when (align) {
        NativeFormLabelAlign.Left -> TextAlign.Start
        NativeFormLabelAlign.Right -> TextAlign.End
    }
    val labelModifier = if (width > 0.dp) modifier.width(width) else modifier

    val asteriskStyle = SpanStyle(color = palette.error, fontWeight = FontWeight.Medium)
    val inlineLabelText = buildAnnotatedString {
        if (required && requireMarkPlacement == NativeFormRequireMarkPlacement.Left) {
            withStyle(asteriskStyle) { append("*\u00A0") }
        }
        append(text)
        if (required && requireMarkPlacement == NativeFormRequireMarkPlacement.Right) {
            withStyle(asteriskStyle) { append("\u00A0*") }
        }
    }

    Box(modifier = labelModifier, contentAlignment = contentAlignment) {
        when (requireMarkPlacement) {
            NativeFormRequireMarkPlacement.Left,
            NativeFormRequireMarkPlacement.Right -> {
                Text(
                    text = inlineLabelText,
                    color = palette.text,
                    fontSize = fontSize,
                    textAlign = textAlign,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (width > 0.dp) Modifier.fillMaxWidth() else Modifier,
                )
            }

            NativeFormRequireMarkPlacement.RightHanging -> {
                Box(contentAlignment = contentAlignment) {
                    Text(
                        text = text,
                        color = palette.text,
                        fontSize = fontSize,
                        textAlign = textAlign,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (width > 0.dp) Modifier.fillMaxWidth() else Modifier,
                    )
                    if (required) {
                        Text(
                            text = "*",
                            color = palette.error,
                            fontSize = fontSize,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.align(Alignment.CenterEnd),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormItemFeedback(
    feedback: String?,
    status: NativeFormValidationStatus?,
    textAlign: TextAlign,
    renderFeedback: (@Composable (String?, NativeFormValidationStatus?) -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    if (renderFeedback != null) {
        renderFeedback(feedback, status)
        return
    }
    val color = when (status) {
        NativeFormValidationStatus.Error -> palette.error
        NativeFormValidationStatus.Warning -> palette.warning
        NativeFormValidationStatus.Success -> palette.success
        null -> palette.textMuted
    }
    Text(
        text = feedback.orEmpty(),
        color = color,
        fontSize = 12.sp,
        textAlign = textAlign,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun resolveRulesForPath(
    rules: NativeFormRules?,
    path: String?,
): List<NativeFormRule> {
    if (rules == null || path.isNullOrBlank()) return emptyList()

    val direct = normalizeRulesNode(rules[path])
    if (direct.isNotEmpty()) return direct

    var current: Any? = rules
    NativeFormPathTokenRegex.findAll(path).forEach { match ->
        val nameToken = match.groups[1]?.value
        val indexToken = match.groups[2]?.value
        current = when {
            nameToken != null -> when (current) {
                is Map<*, *> -> current[nameToken]
                else -> null
            }

            indexToken != null -> when (current) {
                is List<*> -> current.getOrNull(indexToken.toIntOrNull() ?: return@forEach)
                is Array<*> -> current.getOrNull(indexToken.toIntOrNull() ?: return@forEach)
                else -> null
            }

            else -> current
        }
    }

    return normalizeRulesNode(current)
}

private fun normalizeRulesNode(node: Any?): List<NativeFormRule> {
    return when (node) {
        null -> emptyList()
        is NativeFormRule -> listOf(node)
        is List<*> -> node.filterIsInstance<NativeFormRule>()
        is Array<*> -> node.filterIsInstance<NativeFormRule>()
        else -> emptyList()
    }
}

private suspend fun validateFormRules(
    value: Any?,
    path: String?,
    label: String?,
    rules: List<NativeFormRule>,
    validateMessages: NativeFormValidateMessages,
    trigger: String?,
    first: Boolean,
    shouldRuleBeApplied: ((NativeFormRule) -> Boolean)?,
): NativeFormValidationResult {
    if (rules.isEmpty()) return NativeFormValidationResult()

    val errors = mutableListOf<NativeFormValidationError>()
    val warnings = mutableListOf<NativeFormValidationError>()
    for (rule in rules) {
        if (shouldRuleBeApplied != null && !shouldRuleBeApplied(rule)) continue
        if (!shouldApplyRule(rule, trigger)) continue
        if (errors.isNotEmpty() && rule.level == NativeFormRuleLevel.Warning) continue

        val issue = when {
            rule.required && isEmptyValue(value, rule.type) -> {
                createValidationError(
                    path = path,
                    label = label,
                    rule = rule,
                    fallbackMessage = formatValidateMessage(validateMessages.required, label ?: path ?: "字段"),
                )
            }

            rule.type != null && !isEmptyValue(value, rule.type) && !matchesDeclaredType(value, rule.type) -> {
                createValidationError(
                    path = path,
                    label = label,
                    rule = rule,
                    fallbackMessage = formatValidateMessage(validateMessages.type, label ?: path ?: "字段"),
                )
            }

            rule.min != null && !isEmptyValue(value, rule.type) && !matchesMinConstraint(value, rule.min) -> {
                createValidationError(
                    path = path,
                    label = label,
                    rule = rule,
                    fallbackMessage = formatValidateMessage(validateMessages.min, label ?: path ?: "字段", rule.min),
                )
            }

            rule.validator != null -> {
                normalizeValidationResult(
                    result = rule.validator.invoke(rule, value),
                    path = path,
                    label = label,
                    rule = rule,
                    fallbackMessage = formatValidateMessage(validateMessages.validationFailed, label ?: path ?: "字段"),
                )
            }

            rule.asyncValidator != null -> {
                normalizeValidationResult(
                    result = rule.asyncValidator.invoke(rule, value),
                    path = path,
                    label = label,
                    rule = rule,
                    fallbackMessage = formatValidateMessage(validateMessages.validationFailed, label ?: path ?: "字段"),
                )
            }

            else -> null
        }

        if (issue != null) {
            when (issue.level) {
                NativeFormRuleLevel.Error -> errors += issue
                NativeFormRuleLevel.Warning -> warnings += issue
            }
        }
        if (first && issue != null) break
    }

    return if (errors.isNotEmpty()) {
        NativeFormValidationResult(errors = errors)
    } else {
        NativeFormValidationResult(warnings = warnings)
    }
}

private fun shouldApplyRule(
    rule: NativeFormRule,
    trigger: String?,
): Boolean {
    if (trigger == null) return true
    if (trigger == "__value_change__") {
        return rule.trigger.any { it == NativeFormTrigger.Input || it == NativeFormTrigger.Change }
    }
    if (rule.trigger.isEmpty()) return true
    return trigger in rule.trigger
}

private fun createValidationError(
    path: String?,
    label: String?,
    rule: NativeFormRule,
    fallbackMessage: String,
): NativeFormValidationError {
    return NativeFormValidationError(
        path = path,
        label = label,
        message = rule.message ?: rule.renderMessage?.invoke() ?: fallbackMessage,
        level = rule.level,
        ruleKey = rule.key,
    )
}

private fun normalizeValidationResult(
    result: Any?,
    path: String?,
    label: String?,
    rule: NativeFormRule,
    fallbackMessage: String,
): NativeFormValidationError? {
    return when (result) {
        null, Unit, true -> null
        false -> createValidationError(path, label, rule, fallbackMessage)
        is String -> NativeFormValidationError(path, label, result, rule.level, rule.key)
        is Throwable -> NativeFormValidationError(path, label, result.message ?: fallbackMessage, rule.level, rule.key)
        is NativeFormValidationError -> result
        else -> null
    }
}

private fun isEmptyValue(
    value: Any?,
    declaredType: String?,
): Boolean {
    return when (value) {
        null -> true
        is String -> value.isBlank()
        is Collection<*> -> value.isEmpty()
        is Array<*> -> value.isEmpty()
        else -> declaredType == "array" && value !is Collection<*> && value !is Array<*>
    }
}

private fun matchesDeclaredType(
    value: Any?,
    declaredType: String,
): Boolean {
    if (value == null) return true
    return when (declaredType.lowercase()) {
        "string" -> value is String
        "number" -> value is Number || (value is String && value.toDoubleOrNull() != null)
        "array" -> value is Collection<*> || value is Array<*>
        "boolean" -> value is Boolean
        else -> true
    }
}

private fun matchesMinConstraint(
    value: Any?,
    min: Int,
): Boolean {
    if (value == null) return false
    return when (value) {
        is String -> value.length >= min
        is Collection<*> -> value.size >= min
        is Array<*> -> value.size >= min
        is Number -> value.toDouble() >= min.toDouble()
        else -> true
    }
}

private fun formatValidateMessage(
    template: String,
    label: String,
    min: Int? = null,
): String {
    return template
        .replace("%s", label)
        .replace("%d", min?.toString() ?: "")
}

private fun stableValueKey(value: Any?): String {
    return when (value) {
        null -> "__null__"
        is Array<*> -> value.joinToString(prefix = "[", postfix = "]") { stableValueKey(it) }
        is Iterable<*> -> value.joinToString(prefix = "[", postfix = "]") { stableValueKey(it) }
        else -> value.toString()
    }
}

private fun resolvePathValue(
    model: Any?,
    path: String,
): Any? {
    var current = model
    NativeFormPathTokenRegex.findAll(path).forEach { match ->
        val nameToken = match.groups[1]?.value
        val indexToken = match.groups[2]?.value
        current = when {
            nameToken != null -> when (current) {
                is Map<*, *> -> current[nameToken]
                else -> null
            }
            indexToken != null -> {
                val index = indexToken.toIntOrNull() ?: return@forEach
                when (current) {
                    is List<*> -> current.getOrNull(index)
                    is Array<*> -> current.getOrNull(index)
                    else -> null
                }
            }
            else -> current
        }
    }
    return current
}

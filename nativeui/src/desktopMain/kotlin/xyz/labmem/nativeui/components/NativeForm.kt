package xyz.labmem.nativeui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
    Center,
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

data class NativeFormValidateMessages(
    val required: String = "%s is required",
    val type: String = "%s type is invalid",
    val min: String = "%s must be at least %d",
    val max: String = "%s must be at most %d",
    val len: String = "%s must be exactly %d",
    val pattern: String = "%s does not match the required pattern",
    val enum: String = "%s must be one of the allowed values",
    val whitespace: String = "%s cannot be blank",
    val validationFailed: String = "%s validation failed",
)

data class NativeFormRule(
    val key: String? = null,
    val required: Boolean = false,
    val type: String? = null,
    val min: Int? = null,
    val max: Int? = null,
    val len: Int? = null,
    val pattern: Regex? = null,
    val allowedValues: Collection<Any?>? = null,
    val whitespace: Boolean = false,
    val transform: ((Any?) -> Any?)? = null,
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
    val path: String?,
    val inputStatus: NativeStatus,
    val validationStatus: NativeFormValidationStatus?,
    val feedback: String?,
    val disabled: Boolean,
    val requestValidation: (String?) -> Unit,
    val clearValidation: () -> Unit,
    val size: NativeSize = NativeSize.Medium,
) {
    fun triggerInput() = requestValidation(NativeFormTrigger.Input)
    fun triggerChange() = requestValidation(NativeFormTrigger.Change)
    fun triggerBlur() = requestValidation(NativeFormTrigger.Blur)
    fun triggerFocus() = requestValidation(NativeFormTrigger.Focus)
}

internal val LocalNativeFormItemState = staticCompositionLocalOf<NativeFormItemState?> { null }

@Composable
internal fun NativeFormIsolatedContent(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNativeFormItemState provides null) {
        content()
    }
}

internal data class NativeFormFieldState(
    val size: NativeSize,
    val disabled: Boolean,
    val status: NativeStatus,
    val formItemState: NativeFormItemState?,
) {
    fun triggerInput() = formItemState?.triggerInput()
    fun triggerChange() = formItemState?.triggerChange()
    fun triggerBlur() = formItemState?.triggerBlur()
    fun triggerFocus() = formItemState?.triggerFocus()
    fun clearValidation() = formItemState?.clearValidation?.invoke()
}

@Composable
internal fun rememberNativeFormFieldState(
    size: NativeSize?,
    disabled: Boolean?,
    status: NativeStatus?,
    defaultSize: NativeSize = NativeSize.Medium,
): NativeFormFieldState {
    val formItemState = LocalNativeFormItemState.current
    return NativeFormFieldState(
        size = size ?: formItemState?.size ?: defaultSize,
        disabled = disabled ?: formItemState?.disabled ?: false,
        status = status ?: formItemState?.inputStatus ?: NativeStatus.Default,
        formItemState = formItemState,
    )
}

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
    required: Boolean = false,
    feedback: String? = null,
    first: Boolean = false,
    ignorePathChange: Boolean = false,
    labelWidth: NativeFormLabelWidth? = null,
    labelPlacement: NativeFormLabelPlacement? = null,
    labelAlign: NativeFormLabelAlign? = null,
    size: NativeSize? = null,
    disabled: Boolean? = null,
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
        required = required,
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
    var path: String? = null
    var validateAction: suspend (((NativeFormRule) -> Boolean)?) -> NativeFormValidationResult = { NativeFormValidationResult() }
    var restoreAction: () -> Unit = {}
}

private data class NativeFormContext(
    val inline: Boolean,
    val labelPlacement: NativeFormLabelPlacement,
    val labelAlign: NativeFormLabelAlign?,
    val labelWidth: NativeFormLabelWidth?,
    val size: NativeSize,
    val disabled: Boolean,
    val showFeedback: Boolean,
    val showLabel: Boolean,
    val showRequireMark: Boolean?,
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
    inline: Boolean? = null,
    labelWidth: NativeFormLabelWidth? = null,
    labelAlign: NativeFormLabelAlign? = null,
    labelPlacement: NativeFormLabelPlacement = NativeFormLabelPlacement.Top,
    model: Any? = null,
    rules: NativeFormRules = emptyMap(),
    validateMessages: NativeFormValidateMessages = NativeFormValidateMessages(),
    showFeedback: Boolean? = null,
    showLabel: Boolean? = null,
    showRequireMark: Boolean? = null,
    requireMarkPlacement: NativeFormRequireMarkPlacement = NativeFormRequireMarkPlacement.Right,
    disabled: Boolean? = null,
    size: NativeSize? = null,
    controller: NativeFormController? = null,
    content: @Composable () -> Unit,
) {
    val formDefaults = NativeThemeDefaults.componentDefaults.form
    val resolvedInline = inline ?: formDefaults?.inline ?: false
    val resolvedSize = size ?: formDefaults?.size ?: NativeSize.Medium
    val resolvedDisabled = disabled ?: formDefaults?.disabled ?: false
    val resolvedShowFeedback = showFeedback ?: formDefaults?.showFeedback ?: true
    val resolvedShowLabel = showLabel ?: formDefaults?.showLabel ?: true
    val resolvedShowRequireMark = showRequireMark ?: formDefaults?.showRequireMark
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
            if (item.path == null) return@forEach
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
        resolvedInline,
        labelPlacement,
        labelAlign,
        labelWidth,
        resolvedSize,
        resolvedDisabled,
        resolvedShowFeedback,
        resolvedShowLabel,
        resolvedShowRequireMark,
        requireMarkPlacement,
        model,
        rules,
        validateMessages,
        resolvedAutoLabelWidth,
    ) {
        NativeFormContext(
            inline = resolvedInline,
            labelPlacement = labelPlacement,
            labelAlign = labelAlign,
            labelWidth = labelWidth,
            size = resolvedSize,
            disabled = resolvedDisabled,
            showFeedback = resolvedShowFeedback,
            showLabel = resolvedShowLabel,
            showRequireMark = resolvedShowRequireMark,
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
        if (resolvedInline) {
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
    required: Boolean = false,
    feedback: String? = null,
    first: Boolean = false,
    ignorePathChange: Boolean = false,
    labelWidth: NativeFormLabelWidth? = null,
    labelPlacement: NativeFormLabelPlacement? = null,
    labelAlign: NativeFormLabelAlign? = null,
    size: NativeSize? = null,
    disabled: Boolean? = null,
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
    val itemDisabled = (disabled == true) || (formContext?.disabled == true)
    val itemShowFeedback = showFeedback ?: formContext?.showFeedback ?: true
    val itemShowLabel = showLabel ?: formContext?.showLabel ?: true
    val itemShowRequireMark = showRequireMark ?: formContext?.showRequireMark
    val itemRequireMarkPlacement = requireMarkPlacement ?: formContext?.requireMarkPlacement ?: NativeFormRequireMarkPlacement.Right
    val itemLabelPlacement = labelPlacement ?: formContext?.labelPlacement ?: NativeFormLabelPlacement.Top
    val itemLabelAlign = labelAlign ?: formContext?.labelAlign ?: when (itemLabelPlacement) {
        NativeFormLabelPlacement.Left -> NativeFormLabelAlign.Right
        NativeFormLabelPlacement.Top -> NativeFormLabelAlign.Left
    }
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
    var initialized by remember { mutableStateOf(false) }

    fun clearValidation() {
        runtimeStatus = null
        runtimeFeedback = null
    }

    suspend fun validateNow(
        trigger: String? = null,
        shouldRuleBeApplied: ((NativeFormRule) -> Boolean)? = null,
    ): NativeFormValidationResult {
        val result = validateNativeFormRules(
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

    registeredItem.path = itemPath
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
        if (!initialized) {
            initialized = true
            previousPath = itemPath
            return@LaunchedEffect
        }
        if (!ignorePathChange && previousPath != itemPath) {
            clearValidation()
        }
        previousPath = itemPath
    }

    val mergedValidationStatus = validationStatus ?: runtimeStatus
    val mergedFeedback = feedback ?: runtimeFeedback
    val inputStatus = when (mergedValidationStatus) {
        NativeFormValidationStatus.Error -> NativeStatus.Error
        NativeFormValidationStatus.Warning -> NativeStatus.Warning
        NativeFormValidationStatus.Success -> NativeStatus.Success
        null -> NativeStatus.Default
    }
    val requireMarkVisible = itemShowRequireMark ?: (required || effectiveRules.any { it.required })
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
        path = itemPath,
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
                    if (itemShowFeedback) {
                        FormItemFeedback(
                            feedback = mergedFeedback,
                            status = mergedValidationStatus,
                            size = itemSize,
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
            if (itemShowFeedback) {
                FormItemFeedback(
                    feedback = mergedFeedback,
                    status = mergedValidationStatus,
                    size = itemSize,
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
        NativeFormLabelAlign.Center -> Alignment.Center
        NativeFormLabelAlign.Right -> Alignment.CenterEnd
    }
    val textAlign = when (align) {
        NativeFormLabelAlign.Left -> TextAlign.Start
        NativeFormLabelAlign.Center -> TextAlign.Center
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
    size: NativeSize,
    textAlign: TextAlign,
    renderFeedback: (@Composable (String?, NativeFormValidationStatus?) -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    val color = when (status) {
        NativeFormValidationStatus.Error -> palette.error
        NativeFormValidationStatus.Warning -> palette.warning
        NativeFormValidationStatus.Success -> palette.success
        null -> palette.textMuted
    }
    val minHeight = when (size) {
        NativeSize.Tiny -> 22.dp
        NativeSize.Small -> 24.dp
        NativeSize.Medium -> 24.dp
        NativeSize.Large -> 26.dp
    }
    val fontSize = when (size) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 13.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 14.sp
    }
    val hasFeedback = !feedback.isNullOrBlank() || renderFeedback != null
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .padding(top = if (hasFeedback) 4.dp else 0.dp, start = if (hasFeedback) 2.dp else 0.dp),
    ) {
        if (renderFeedback != null) {
            renderFeedback(feedback, status)
        } else if (!feedback.isNullOrBlank()) {
            Text(
                text = feedback,
                color = color,
                fontSize = fontSize,
                textAlign = textAlign,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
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

internal suspend fun validateNativeFormRules(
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
        if (!shouldApplyNativeFormRule(rule, trigger)) continue
        if (errors.isNotEmpty() && rule.level == NativeFormRuleLevel.Warning) continue

        val ruleValue = rule.transform?.invoke(value) ?: value
        val fieldLabel = label ?: path ?: "field"
        val issue = when {
            rule.required && isEmptyValue(ruleValue, rule.type) -> {
                createValidationError(path, label, rule, formatValidateMessage(validateMessages.required, fieldLabel))
            }

            rule.whitespace && ruleValue is String && ruleValue.isNotEmpty() && ruleValue.isBlank() -> {
                createValidationError(path, label, rule, formatValidateMessage(validateMessages.whitespace, fieldLabel))
            }

            rule.type != null && !isEmptyValue(ruleValue, rule.type) && !matchesDeclaredType(ruleValue, rule.type) -> {
                createValidationError(path, label, rule, formatValidateMessage(validateMessages.type, fieldLabel))
            }

            rule.allowedValues != null && !isEmptyValue(ruleValue, rule.type) && ruleValue !in rule.allowedValues -> {
                createValidationError(path, label, rule, formatValidateMessage(validateMessages.enum, fieldLabel))
            }

            rule.pattern != null && !isEmptyValue(ruleValue, rule.type) && ruleValue is String && !rule.pattern.matches(ruleValue) -> {
                createValidationError(path, label, rule, formatValidateMessage(validateMessages.pattern, fieldLabel))
            }

            rule.len != null && !isEmptyValue(ruleValue, rule.type) && !matchesNativeFormLengthConstraint(ruleValue, rule.len) -> {
                createValidationError(path, label, rule, formatValidateMessage(validateMessages.len, fieldLabel, rule.len))
            }

            rule.min != null && !isEmptyValue(ruleValue, rule.type) && !matchesMinConstraint(ruleValue, rule.min) -> {
                createValidationError(path, label, rule, formatValidateMessage(validateMessages.min, fieldLabel, rule.min))
            }

            rule.max != null && !isEmptyValue(ruleValue, rule.type) && !matchesNativeFormMaxConstraint(ruleValue, rule.max) -> {
                createValidationError(path, label, rule, formatValidateMessage(validateMessages.max, fieldLabel, rule.max))
            }

            rule.validator != null -> {
                normalizeValidationResult(
                    result = rule.validator.invoke(rule, ruleValue),
                    path = path,
                    label = label,
                    rule = rule,
                    fallbackMessage = formatValidateMessage(validateMessages.validationFailed, fieldLabel),
                )
            }

            rule.asyncValidator != null -> {
                normalizeValidationResult(
                    result = rule.asyncValidator.invoke(rule, ruleValue),
                    path = path,
                    label = label,
                    rule = rule,
                    fallbackMessage = formatValidateMessage(validateMessages.validationFailed, fieldLabel),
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

private fun shouldApplyNativeFormRule(
    rule: NativeFormRule,
    trigger: String?,
): Boolean {
    if (trigger == null) return true
    if (rule.trigger.isEmpty()) return false
    return trigger in rule.trigger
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

private fun matchesNativeFormMaxConstraint(
    value: Any?,
    max: Int,
): Boolean {
    if (value == null) return false
    return when (value) {
        is String -> value.length <= max
        is Collection<*> -> value.size <= max
        is Array<*> -> value.size <= max
        is Number -> value.toDouble() <= max.toDouble()
        else -> true
    }
}

private fun matchesNativeFormLengthConstraint(
    value: Any?,
    len: Int,
): Boolean {
    if (value == null) return false
    return when (value) {
        is String -> value.length == len
        is Collection<*> -> value.size == len
        is Array<*> -> value.size == len
        is Number -> value.toDouble() == len.toDouble()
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

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

/**
 * 表单规则集合。
 *
 * key 可以是平铺的 path（例如 `user.name`），也可以是嵌套 Map / List 结构。
 * 这是 Compose 侧对 Naive UI `FormRules` 的类型安全映射。
 */
typealias NativeFormRules = Map<String, Any?>

private val NativeFormPathTokenRegex = Regex("([^.\\[\\]]+)|\\[(\\d+)\\]")

/**
 * @author ltty
 */
object NativeFormTrigger {
    const val Input: String = "input"
    const val Blur: String = "blur"
    const val Change: String = "change"
    const val Focus: String = "focus"
}

/**
 * @author ltty
 */
enum class NativeFormLabelPlacement {
    Left,
    Top,
}

/**
 * @author ltty
 */
enum class NativeFormLabelAlign {
    Left,
    Center,
    Right,
}

/**
 * @author ltty
 */
enum class NativeFormRuleLevel {
    Error,
    Warning,
}

/**
 * @author ltty
 */
enum class NativeFormValidationStatus {
    Error,
    Warning,
    Success,
}

/**
 * @author ltty
 */
enum class NativeFormRequireMarkPlacement {
    Left,
    Right,
    RightHanging,
}

/**
 * @author ltty
 */
sealed interface NativeFormLabelWidth {
    data object Auto : NativeFormLabelWidth
    data class Fixed(val width: Dp) : NativeFormLabelWidth
}

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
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
    /**
     * Suspend validator. Rules in the same error or warning group run concurrently unless
     * `NativeFormItem.first` is enabled; returned issues keep rule declaration order.
     */
    val asyncValidator: (suspend (NativeFormRule, Any?) -> Any?)? = null,
)

/**
 * @author ltty
 */
data class NativeFormValidationError(
    val path: String?,
    val label: String?,
    val message: String,
    val level: NativeFormRuleLevel,
    val ruleKey: String? = null,
)

/**
 * @author ltty
 */
data class NativeFormValidationResult(
    val errors: List<NativeFormValidationError> = emptyList(),
    val warnings: List<NativeFormValidationError> = emptyList(),
) {
    val valid: Boolean
        get() = errors.isEmpty()
}

/**
 * 当前 FormItem 向内部录入组件暴露的上下文。
 *
 * 数据录入组件应通过 [rememberNativeFormFieldState] 读取尺寸、禁用和校验状态，
 * 并在输入、变更、聚焦、失焦时调用对应 trigger 方法。这样可以保持与 Naive UI
 * `useFormItem` 的触发语义一致。
 * @author ltty
 */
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

/**
 * FormItem 上下文。组件内部通常不直接读取它，而是使用 [rememberNativeFormFieldState]。
 */
val LocalNativeFormItemState = staticCompositionLocalOf<NativeFormItemState?> { null }

/**
 * 隔离 FormItem 上下文。
 *
 * 弹层、下拉菜单、预览层等不属于表单输入主体的内容应包在这里，避免内部按钮或输入控件
 * 误继承外层 FormItem 的 disabled/status/size。
 */
@Composable
fun NativeFormIsolatedContent(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNativeFormItemState provides null) {
        content()
    }
}

/**
 * 录入组件合并后的表单字段状态。
 *
 * 优先级固定为：组件显式参数 > FormItem 上下文 > 组件自身默认值。
 * @author ltty
 */
data class NativeFormFieldState(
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

/**
 * 读取 FormItem 上下文并与组件显式参数合并。
 *
 * 所有可放入 FormItem 的录入组件都应使用这个 helper，避免各组件单独实现 size、
 * disabled、status 优先级。
 */
@Composable
fun rememberNativeFormFieldState(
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

/**
 * @author ltty
 */
@Stable
class NativeFormController {
    internal var validateAction: (suspend (((NativeFormRule) -> Boolean)?) -> NativeFormValidationResult)? = null
    internal var restoreValidationAction: (() -> Unit)? = null
    internal var invalidateLabelWidthAction: (() -> Unit)? = null

    /**
     * 校验当前 Form 中所有带 path 的 FormItem。
     *
     * Naive UI 的 `validate()` 会以 Promise reject 表达错误；Compose 侧返回
     * [NativeFormValidationResult]，调用方通过 `valid/errors/warnings` 判断结果。
     * 手动校验时不按 trigger 过滤规则，只会额外应用 [shouldRuleBeApplied]。
     * 多个 FormItem 会并发校验，结果仍按当前注册顺序聚合。
     */
    suspend fun validate(
        shouldRuleBeApplied: ((NativeFormRule) -> Boolean)? = null,
    ): NativeFormValidationResult {
        return validateAction?.invoke(shouldRuleBeApplied) ?: NativeFormValidationResult()
    }

    /** 清空所有 FormItem 的运行时校验反馈，并阻止尚未完成的旧校验重新写回反馈。 */
    fun restoreValidation() = restoreValidationAction?.invoke()

    /** 重新计算 `labelWidth = Auto` 时缓存的标签宽度。 */
    fun invalidateLabelWidth() = invalidateLabelWidthAction?.invoke()
}

@Composable
fun rememberNativeFormController(): NativeFormController = remember { NativeFormController() }

/**
 * @author ltty
 */
@Stable
class NativeFormItemController {
    internal var validateAction: (suspend (String?, ((NativeFormRule) -> Boolean)?) -> NativeFormValidationResult)? = null
    internal var restoreValidationAction: (() -> Unit)? = null
    internal var invalidateLabelWidthAction: (() -> Unit)? = null

    /**
     * 校验单个 FormItem。
     *
     * [trigger] 为空时应用该项全部规则；非空时仅应用 `rule.trigger` 包含该 trigger
     * 的规则，并在此之后再执行 [shouldRuleBeApplied]，顺序与 Naive UI FormItem 源码一致。
     * 多次校验重叠时，每次调用仍返回自己的结果，但只有最后开始的校验可以更新 UI 反馈。
     */
    suspend fun validate(
        trigger: String? = null,
        shouldRuleBeApplied: ((NativeFormRule) -> Boolean)? = null,
    ): NativeFormValidationResult {
        return validateAction?.invoke(trigger, shouldRuleBeApplied) ?: NativeFormValidationResult()
    }

    /** 清空该 FormItem 的运行时校验反馈，并使尚未完成的旧校验结果失效。 */
    fun restoreValidation() = restoreValidationAction?.invoke()

    /** 重新上报该 FormItem 的标签宽度。 */
    fun invalidateLabelWidth() = invalidateLabelWidthAction?.invoke()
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
    labelContent: (@Composable () -> Unit)? = null,
    renderFeedback: (@Composable (String?, NativeFormValidationStatus?) -> Unit)? = null,
    labelModifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    feedbackModifier: Modifier = Modifier,
    controller: NativeFormItemController? = null,
    style: NativeFormStyle = NativeFormStyle(),
    interactions: NativeFormInteractions = NativeFormInteractions(),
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
        labelContent = labelContent,
        renderFeedback = renderFeedback,
        labelModifier = labelModifier,
        contentModifier = contentModifier,
        feedbackModifier = feedbackModifier,
        controller = controller,
        style = style,
        interactions = interactions,
        content = content,
    )
}

private class NativeRegisteredFormItem {
    var path: String? = null
    var validateAction: suspend (((NativeFormRule) -> Boolean)?) -> NativeFormValidationResult = { NativeFormValidationResult() }
    var validateTriggeredAction: suspend (String?, ((NativeFormRule) -> Boolean)?) -> NativeFormValidationResult = { _, _ ->
        NativeFormValidationResult()
    }
    var restoreAction: () -> Unit = {}
    var invalidateLabelWidthAction: () -> Unit = {}
    var automaticValidationJob: Job? = null
}

internal class NativeFormValidationCommitGate {
    private var serial: Long = 0L

    fun begin(): Long = ++serial

    fun isCurrent(candidate: Long): Boolean = candidate == serial

    fun invalidate() {
        serial++
    }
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
    val style: NativeFormStyle,
    val interactions: NativeFormInteractions,
    val dispatcher: NativePartInteractionDispatcher<NativeFormPartScope>,
    val hasCustomization: Boolean,
    val itemInteractions: MutableMap<NativeFormItemIdentity, NativeFormInteractions>,
    val itemDisabled: MutableMap<NativeFormItemIdentity, Boolean>,
    val itemCustomization: MutableMap<NativeFormItemIdentity, Boolean>,
)

private val LocalNativeFormContext = staticCompositionLocalOf<NativeFormContext?> { null }

private data class NativeFormItemMetrics(
    val blankHeight: Dp,
    val labelHeight: Dp,
    val labelFontSizeTop: TextUnit,
    val labelFontSizeLeft: TextUnit,
    val feedbackHeight: Dp,
    val feedbackFontSize: TextUnit,
)

private fun nativeFormItemMetrics(size: NativeSize): NativeFormItemMetrics {
    return when (size) {
        NativeSize.Tiny -> NativeFormItemMetrics(
            blankHeight = 24.dp,
            labelHeight = 24.dp,
            labelFontSizeTop = 13.sp,
            labelFontSizeLeft = 14.sp,
            feedbackHeight = 24.dp,
            feedbackFontSize = 13.sp,
        )
        NativeSize.Small -> NativeFormItemMetrics(
            blankHeight = 28.dp,
            labelHeight = 24.dp,
            labelFontSizeTop = 13.sp,
            labelFontSizeLeft = 14.sp,
            feedbackHeight = 24.dp,
            feedbackFontSize = 13.sp,
        )
        NativeSize.Medium -> NativeFormItemMetrics(
            blankHeight = 34.dp,
            labelHeight = 26.dp,
            labelFontSizeTop = 14.sp,
            labelFontSizeLeft = 14.sp,
            feedbackHeight = 24.dp,
            feedbackFontSize = 14.sp,
        )
        NativeSize.Large -> NativeFormItemMetrics(
            blankHeight = 40.dp,
            labelHeight = 28.dp,
            labelFontSizeTop = 14.sp,
            labelFontSizeLeft = 15.sp,
            feedbackHeight = 26.dp,
            feedbackFontSize = 14.sp,
        )
    }
}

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
    style: NativeFormStyle = NativeFormStyle(),
    interactions: NativeFormInteractions = NativeFormInteractions(),
    content: @Composable () -> Unit,
) {
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val formDefaults = NativeThemeDefaults.componentDefaults.form
    val resolvedInline = inline ?: formDefaults?.inline ?: false
    val resolvedSize = size ?: formDefaults?.size ?: NativeSize.Medium
    val resolvedDisabled = disabled ?: formDefaults?.disabled ?: false
    val resolvedShowFeedback = showFeedback ?: formDefaults?.showFeedback ?: true
    val resolvedShowLabel = showLabel ?: formDefaults?.showLabel ?: true
    val resolvedShowRequireMark = showRequireMark ?: formDefaults?.showRequireMark
    val rootPart = remember { NativeFormPartScope(NativeFormPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootPart) }
    val itemInteractions = remember { mutableStateMapOf<NativeFormItemIdentity, NativeFormInteractions>() }
    val itemDisabled = remember { mutableStateMapOf<NativeFormItemIdentity, Boolean>() }
    val itemCustomization = remember { mutableStateMapOf<NativeFormItemIdentity, Boolean>() }
    val hasCustomization = style != NativeFormStyle() || interactions != NativeFormInteractions()
    var rootHovered by remember { mutableStateOf(false) }
    dispatcher.enabled = !resolvedDisabled && (hasCustomization || itemCustomization.values.any { it })
    dispatcher.resolveInteractions = { scope ->
        scope.itemIdentity?.let(itemInteractions::get)?.resolve(scope) ?: interactions.resolve(scope)
    }
    dispatcher.isPartEnabled = { scope ->
        !resolvedDisabled && scope.itemIdentity?.let { itemDisabled[it] != true } != false
    }
    val registeredItems = remember { mutableStateListOf<NativeRegisteredFormItem>() }
    val labelWidths = remember { mutableStateMapOf<Any, Int>() }
    val density = LocalDensity.current
    val resolvedAutoLabelWidth = with(density) {
        (labelWidths.values.maxOrNull() ?: 0).toDp()
    }

    val installedValidateAction = remember(controller) {
        suspend { shouldRuleBeApplied: ((NativeFormRule) -> Boolean)? ->
            validateNativeFormItemsConcurrently(
                registeredItems
                    .toList()
                    .filter { item -> item.path != null }
                    .map { item -> suspend { item.validateAction(shouldRuleBeApplied) } },
            )
        }
    }
    val installedRestoreValidationAction = remember(controller) {
        { registeredItems.toList().forEach { item -> item.restoreAction() } }
    }
    val installedInvalidateLabelWidthAction = remember(controller) {
        {
            labelWidths.clear()
            registeredItems.toList().forEach { item -> item.invalidateLabelWidthAction() }
        }
    }
    controller?.validateAction = installedValidateAction
    controller?.restoreValidationAction = installedRestoreValidationAction
    controller?.invalidateLabelWidthAction = installedInvalidateLabelWidthAction

    DisposableEffect(controller) {
        onDispose {
            if (controller?.validateAction === installedValidateAction) {
                controller.validateAction = null
            }
            if (controller?.restoreValidationAction === installedRestoreValidationAction) {
                controller.restoreValidationAction = null
            }
            if (controller?.invalidateLabelWidthAction === installedInvalidateLabelWidthAction) {
                controller.invalidateLabelWidthAction = null
            }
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
        style,
        interactions,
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
            style = style,
            interactions = interactions,
            dispatcher = dispatcher,
            hasCustomization = hasCustomization,
            itemInteractions = itemInteractions,
            itemDisabled = itemDisabled,
            itemCustomization = itemCustomization,
        )
    }

    val rootState = nativeFormPartState(
        scope = rootPart,
        disabled = resolvedDisabled,
        hovered = rootHovered,
        pressed = dispatcher.pressedPart == rootPart,
        size = resolvedSize,
    )
    NativeComponentInspection(
        component = "NativeForm",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "inline" to nativeInspectionBoolean(resolvedInline),
            "size" to nativeInspectionChoice(resolvedSize),
            "disabled" to nativeInspectionBoolean(resolvedDisabled),
            "itemCount" to nativeInspectionNumber(registeredItems.size),
        ),
    ) { inspectedModifier ->
        val rootModifier = inspectedModifier
            .nativeOnPointerEvent(PointerEventType.Enter) {
                rootHovered = true
                if (hasCustomization) interactions.root?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                rootHovered = false
                if (hasCustomization) interactions.root?.onHoverChange?.invoke(false)
            }
            .then(
                if (dispatcher.enabled) {
                    Modifier
                        .onGloballyPositioned(dispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) {
                            dispatcher.performPointerClick(rootPart) {}
                        }
                } else Modifier,
            )
        CompositionLocalProvider(LocalNativeFormContext provides context) {
            if (resolvedInline) {
                FlowRow(
                    modifier = rootModifier,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    content()
                }
            } else {
                Column(
                    modifier = rootModifier,
                    verticalArrangement = Arrangement.Top,
                ) {
                    content()
                }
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
    labelContent: (@Composable () -> Unit)? = null,
    renderFeedback: (@Composable (String?, NativeFormValidationStatus?) -> Unit)? = null,
    labelModifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    feedbackModifier: Modifier = Modifier,
    controller: NativeFormItemController? = null,
    style: NativeFormStyle = NativeFormStyle(),
    interactions: NativeFormInteractions = NativeFormInteractions(),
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
    val labelText = label
    // Naive UI keeps path as the only model/registration path; rulePath only reads rules.
    val itemPath = path
    val itemIdentity = remember { NativeFormItemIdentity() }
    val itemScope = remember(itemPath, itemIdentity) {
        NativeFormPartScope(NativeFormPart.Item, itemPath, itemIdentity)
    }
    val labelScope = remember(itemPath, itemIdentity) {
        NativeFormPartScope(NativeFormPart.Label, itemPath, itemIdentity)
    }
    val contentScope = remember(itemPath, itemIdentity) {
        NativeFormPartScope(NativeFormPart.Content, itemPath, itemIdentity)
    }
    val feedbackScope = remember(itemPath, itemIdentity) {
        NativeFormPartScope(NativeFormPart.Feedback, itemPath, itemIdentity)
    }
    val effectiveStyle = formContext?.style?.merge(style) ?: style
    val effectiveInteractions = formContext?.interactions?.merge(interactions) ?: interactions
    val standaloneDispatcher = remember(itemIdentity) { NativePartInteractionDispatcher(itemScope) }
    val itemDispatcher = formContext?.dispatcher ?: standaloneDispatcher
    val standaloneCustomization = style != NativeFormStyle() || interactions != NativeFormInteractions()
    val itemHasCustomization = formContext?.let { it.hasCustomization || standaloneCustomization }
        ?: standaloneCustomization
    val itemTouchSlop = LocalViewConfiguration.current.touchSlop
    val hoveredParts = remember { mutableStateMapOf<NativeFormPartScope, Boolean>() }
    if (formContext == null) {
        standaloneDispatcher.enabled = itemHasCustomization && !itemDisabled
        standaloneDispatcher.resolveInteractions = effectiveInteractions::resolve
        standaloneDispatcher.isPartEnabled = { !itemDisabled }
    }
    SideEffect {
        formContext?.itemInteractions?.set(itemIdentity, effectiveInteractions)
        formContext?.itemDisabled?.set(itemIdentity, itemDisabled)
        formContext?.itemCustomization?.set(itemIdentity, itemHasCustomization)
    }
    DisposableEffect(formContext, itemIdentity) {
        onDispose {
            formContext?.itemInteractions?.remove(itemIdentity)
            formContext?.itemDisabled?.remove(itemIdentity)
            formContext?.itemCustomization?.remove(itemIdentity)
        }
    }
    val validateMessages = formContext?.validateMessages ?: NativeFormValidateMessages()
    val resolvedValue = if (value != null || itemPath == null) value else resolvePathValue(formContext?.model, itemPath)
    val formRules = remember(formContext?.rules, path, rulePath) {
        resolveRulesForPath(formContext?.rules, rulePath ?: path)
    }
    val effectiveRules = remember(rule, formRules) { buildList { addAll(rule); addAll(formRules) } }
    val labelMeasureKey = remember { Any() }
    val registeredItem = remember { NativeRegisteredFormItem() }
    val validationCommitGate = remember { NativeFormValidationCommitGate() }

    var runtimeStatus by remember { mutableStateOf<NativeFormValidationStatus?>(null) }
    var runtimeFeedback by remember { mutableStateOf<String?>(null) }
    var measuredLabelWidthPx by remember { mutableIntStateOf(0) }
    var previousPath by remember { mutableStateOf(itemPath) }
    var initialized by remember { mutableStateOf(false) }
    val latestResolvedValue = rememberUpdatedState(resolvedValue)
    val latestEffectiveRules = rememberUpdatedState(effectiveRules)
    val latestItemPath = rememberUpdatedState(itemPath)
    val latestLabelText = rememberUpdatedState(labelText)
    val latestValidateMessages = rememberUpdatedState(validateMessages)
    val latestFirst = rememberUpdatedState(first)

    fun clearValidation() {
        registeredItem.automaticValidationJob?.cancel()
        registeredItem.automaticValidationJob = null
        validationCommitGate.invalidate()
        runtimeStatus = null
        runtimeFeedback = null
    }

    fun reportMeasuredLabelWidth(widthPx: Int = measuredLabelWidthPx) {
        if (itemLabelWidth == NativeFormLabelWidth.Auto && widthPx > 0) {
            formContext?.reportLabelWidth?.invoke(labelMeasureKey, widthPx)
        }
    }

    suspend fun validateNow(
        trigger: String? = null,
        shouldRuleBeApplied: ((NativeFormRule) -> Boolean)? = null,
        commitSerial: Long? = null,
    ): NativeFormValidationResult {
        val activeRules = filterActiveNativeFormRules(
            rules = latestEffectiveRules.value,
            trigger = trigger,
            shouldRuleBeApplied = shouldRuleBeApplied,
        )
        if (activeRules.isEmpty()) return NativeFormValidationResult()
        val currentCommitSerial = commitSerial ?: validationCommitGate.begin()

        val result = validateActiveNativeFormRules(
            value = latestResolvedValue.value,
            path = latestItemPath.value,
            label = latestLabelText.value,
            activeRules = activeRules,
            validateMessages = latestValidateMessages.value,
            first = latestFirst.value,
        )
        if (validationCommitGate.isCurrent(currentCommitSerial)) {
            runtimeStatus = when {
                result.errors.isNotEmpty() -> NativeFormValidationStatus.Error
                result.warnings.isNotEmpty() -> NativeFormValidationStatus.Warning
                else -> null
            }
            runtimeFeedback = result.errors.firstOrNull()?.message ?: result.warnings.firstOrNull()?.message
        }
        return result
    }

    fun requestValidation(trigger: String? = null) {
        val hasActiveRules = filterActiveNativeFormRules(
            rules = latestEffectiveRules.value,
            trigger = trigger,
            shouldRuleBeApplied = null,
        ).isNotEmpty()
        if (!hasActiveRules) return

        registeredItem.automaticValidationJob?.cancel()
        val commitSerial = validationCommitGate.begin()
        val job = scope.launch {
            withFrameNanos { }
            validateNow(trigger = trigger, commitSerial = commitSerial)
        }
        registeredItem.automaticValidationJob = job
        job.invokeOnCompletion {
            if (registeredItem.automaticValidationJob === job) {
                registeredItem.automaticValidationJob = null
            }
        }
    }

    DisposableEffect(formContext, registeredItem) {
        formContext?.registerItem?.invoke(registeredItem)
        onDispose {
            registeredItem.automaticValidationJob?.cancel()
            validationCommitGate.invalidate()
            formContext?.unregisterItem?.invoke(registeredItem)
        }
    }

    registeredItem.path = itemPath
    registeredItem.validateAction = { shouldRuleBeApplied ->
        validateNow(shouldRuleBeApplied = shouldRuleBeApplied)
    }
    registeredItem.validateTriggeredAction = { trigger, shouldRuleBeApplied ->
        validateNow(trigger = trigger, shouldRuleBeApplied = shouldRuleBeApplied)
    }
    registeredItem.restoreAction = ::clearValidation
    registeredItem.invalidateLabelWidthAction = ::reportMeasuredLabelWidth

    val installedItemValidateAction = remember(controller, registeredItem) {
        suspend { trigger: String?, shouldRuleBeApplied: ((NativeFormRule) -> Boolean)? ->
            registeredItem.validateTriggeredAction(trigger, shouldRuleBeApplied)
        }
    }
    val installedItemRestoreValidationAction = remember(controller, registeredItem) {
        { registeredItem.restoreAction() }
    }
    val installedItemInvalidateLabelWidthAction = remember(controller, registeredItem) {
        { registeredItem.invalidateLabelWidthAction() }
    }
    controller?.validateAction = installedItemValidateAction
    controller?.restoreValidationAction = installedItemRestoreValidationAction
    controller?.invalidateLabelWidthAction = installedItemInvalidateLabelWidthAction

    DisposableEffect(controller) {
        onDispose {
            if (controller?.validateAction === installedItemValidateAction) {
                controller.validateAction = null
            }
            if (controller?.restoreValidationAction === installedItemRestoreValidationAction) {
                controller.restoreValidationAction = null
            }
            if (controller?.invalidateLabelWidthAction === installedItemInvalidateLabelWidthAction) {
                controller.invalidateLabelWidthAction = null
            }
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
    val metrics = remember(itemSize) { nativeFormItemMetrics(itemSize) }
    val labelFontSize = when (itemLabelPlacement) {
        NativeFormLabelPlacement.Left -> metrics.labelFontSizeLeft
        NativeFormLabelPlacement.Top -> metrics.labelFontSizeTop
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
    @Composable
    fun partModifier(partScope: NativeFormPartScope): Modifier {
        val hovered = hoveredParts[partScope] == true
        val partState = nativeFormPartState(
            scope = partScope,
            disabled = itemDisabled,
            hovered = hovered,
            pressed = itemDispatcher.pressedPart == partScope,
            validationStatus = mergedValidationStatus,
            required = requireMarkVisible,
            size = itemSize,
        )
        return nativeTrackedPartModifier(
            modifier = (effectiveStyle.resolve(partScope.part)?.resolve(partState) ?: Modifier)
                .nativePartInspection(
                    component = "NativeForm",
                    part = nativeInspectionPartName(partScope.part),
                    stableKey = itemPath ?: itemIdentity,
                    state = partState.state,
                    properties = nativeInspectionProperties(
                        "path" to itemPath?.let(::nativeInspectionChoice),
                        "required" to nativeInspectionBoolean(requireMarkVisible),
                        "size" to nativeInspectionChoice(itemSize),
                        "validationStatus" to mergedValidationStatus?.let(::nativeInspectionChoice),
                    ),
                ),
            dispatcher = itemDispatcher,
            part = partScope,
            enabled = itemHasCustomization,
            hovered = hovered,
            onHoverChange = { hoveredParts[partScope] = it },
        )
    }

    val isInlineItem = formContext?.inline == true
    val itemModifier = modifier
        .then(partModifier(itemScope))
        .then(if (isInlineItem) Modifier.widthIn(min = 0.dp) else Modifier.fillMaxWidth())
        .then(
            if (formContext == null && itemHasCustomization) {
                Modifier
                    .onGloballyPositioned(itemDispatcher.tracker::updateRootCoordinates)
                    .nativePartInteractionRoot(itemDispatcher, scope, itemTouchSlop)
                    .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) {
                        itemDispatcher.performPointerClick(itemScope) {}
                    }
            } else Modifier,
        )

    Column(
        modifier = itemModifier,
        verticalArrangement = Arrangement.Top,
    ) {
        if (itemLabelPlacement == NativeFormLabelPlacement.Left) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Top,
            ) {
                if (itemShowLabel && (labelContent != null || !labelText.isNullOrBlank())) {
                    FormItemLabel(
                        text = labelText,
                        labelContent = labelContent,
                        fontSize = labelFontSize,
                        align = itemLabelAlign,
                        width = resolvedLabelWidth,
                        minHeight = metrics.blankHeight,
                        paddingStart = 0.dp,
                        paddingEnd = 12.dp,
                        paddingBottom = 0.dp,
                        required = requireMarkVisible,
                        requireMarkPlacement = itemRequireMarkPlacement,
                        fillWidth = false,
                        modifier = labelModifier.then(partModifier(labelScope)).onSizeChanged { sizePx ->
                            measuredLabelWidthPx = sizePx.width
                            reportMeasuredLabelWidth(sizePx.width)
                        },
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Top,
                ) {
                    Box(
                        modifier = contentModifier
                            .then(partModifier(contentScope))
                            .then(if (isInlineItem) Modifier else Modifier.fillMaxWidth())
                            .heightIn(min = metrics.blankHeight),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        CompositionLocalProvider(LocalNativeFormItemState provides state) {
                            content(state)
                        }
                    }
                    if (itemShowFeedback) {
                        FormItemFeedback(
                            feedback = mergedFeedback,
                            status = mergedValidationStatus,
                            metrics = metrics,
                            textAlign = feedbackTextAlign,
                            modifier = feedbackModifier.then(partModifier(feedbackScope)),
                            fillWidth = !isInlineItem,
                            renderFeedback = renderFeedback,
                        )
                    }
                }
            }
        } else {
            if (itemShowLabel) {
                if (labelContent == null && labelText.isNullOrBlank()) {
                    Box(modifier = partModifier(labelScope).heightIn(min = metrics.labelHeight))
                } else {
                    FormItemLabel(
                        text = labelText,
                        labelContent = labelContent,
                        fontSize = labelFontSize,
                        align = itemLabelAlign,
                        width = 0.dp,
                        minHeight = metrics.labelHeight,
                        paddingStart = 2.dp,
                        paddingEnd = 0.dp,
                        paddingBottom = 6.dp,
                        required = requireMarkVisible,
                        requireMarkPlacement = itemRequireMarkPlacement,
                        fillWidth = !isInlineItem,
                        modifier = labelModifier
                            .then(partModifier(labelScope))
                            .then(if (isInlineItem) Modifier else Modifier.fillMaxWidth())
                            .onSizeChanged { sizePx ->
                                measuredLabelWidthPx = sizePx.width
                                reportMeasuredLabelWidth(sizePx.width)
                            },
                    )
                }
            }
            Box(
                modifier = contentModifier
                    .then(partModifier(contentScope))
                    .then(if (isInlineItem) Modifier else Modifier.fillMaxWidth())
                    .heightIn(min = metrics.blankHeight),
                contentAlignment = Alignment.CenterStart,
            ) {
                CompositionLocalProvider(LocalNativeFormItemState provides state) {
                    content(state)
                }
            }
            if (itemShowFeedback) {
                FormItemFeedback(
                    feedback = mergedFeedback,
                    status = mergedValidationStatus,
                    metrics = metrics,
                    textAlign = feedbackTextAlign,
                    modifier = feedbackModifier.then(partModifier(feedbackScope)),
                    fillWidth = !isInlineItem,
                    renderFeedback = renderFeedback,
                )
            }
        }
    }
}

/**
 * GridItem 与 FormItem 的组合，对齐 Naive UI `n-form-item-gi` / `n-form-item-grid-item`。
 */
@Composable
fun NativeFormItemGi(
    modifier: Modifier = Modifier,
    span: Int = 1,
    offset: Int = 0,
    suffix: Boolean = false,
    spanResponsive: NativeResponsiveInt? = null,
    offsetResponsive: NativeResponsiveInt? = null,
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
    labelContent: (@Composable () -> Unit)? = null,
    renderFeedback: (@Composable (String?, NativeFormValidationStatus?) -> Unit)? = null,
    labelModifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    feedbackModifier: Modifier = Modifier,
    controller: NativeFormItemController? = null,
    style: NativeFormStyle = NativeFormStyle(),
    interactions: NativeFormInteractions = NativeFormInteractions(),
    content: @Composable (NativeFormItemState) -> Unit,
) {
    NativeFormItemGi(
        modifier = modifier,
        span = span,
        offset = offset,
        suffix = suffix,
        spanResponsive = spanResponsive,
        offsetResponsive = offsetResponsive,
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
        labelContent = labelContent,
        renderFeedback = renderFeedback,
        labelModifier = labelModifier,
        contentModifier = contentModifier,
        feedbackModifier = feedbackModifier,
        controller = controller,
        style = style,
        interactions = interactions,
        content = content,
    )
}

@Composable
fun NativeFormItemGi(
    modifier: Modifier = Modifier,
    span: Int = 1,
    offset: Int = 0,
    suffix: Boolean = false,
    spanResponsive: NativeResponsiveInt? = null,
    offsetResponsive: NativeResponsiveInt? = null,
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
    labelContent: (@Composable () -> Unit)? = null,
    renderFeedback: (@Composable (String?, NativeFormValidationStatus?) -> Unit)? = null,
    labelModifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    feedbackModifier: Modifier = Modifier,
    controller: NativeFormItemController? = null,
    style: NativeFormStyle = NativeFormStyle(),
    interactions: NativeFormInteractions = NativeFormInteractions(),
    content: @Composable (NativeFormItemState) -> Unit,
) {
    NativeGridItem(
        modifier = modifier,
        span = span,
        offset = offset,
        suffix = suffix,
        spanResponsive = spanResponsive,
        offsetResponsive = offsetResponsive,
    ) {
        NativeFormItem(
            label = label,
            path = path,
            value = value,
            rule = rule,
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
            labelContent = labelContent,
            renderFeedback = renderFeedback,
            labelModifier = labelModifier,
            contentModifier = contentModifier,
            feedbackModifier = feedbackModifier,
            controller = controller,
            style = style,
            interactions = interactions,
            content = content,
        )
    }
}

@Composable
private fun FormItemLabel(
    text: String?,
    labelContent: (@Composable () -> Unit)?,
    fontSize: TextUnit,
    align: NativeFormLabelAlign,
    width: Dp,
    minHeight: Dp,
    paddingStart: Dp,
    paddingEnd: Dp,
    paddingBottom: Dp,
    required: Boolean,
    requireMarkPlacement: NativeFormRequireMarkPlacement,
    fillWidth: Boolean,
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
    val contentWidthModifier = if (fillWidth || width > 0.dp) Modifier.fillMaxWidth() else Modifier
    val innerModifier = Modifier
        .then(contentWidthModifier)
        .padding(start = paddingStart, end = paddingEnd, bottom = paddingBottom)

    val asteriskStyle = SpanStyle(color = palette.error, fontWeight = FontWeight.Medium)
    val labelLineHeight = (fontSize.value * 1.25f).sp
    val inlineLabelText = buildAnnotatedString {
        if (required && requireMarkPlacement == NativeFormRequireMarkPlacement.Left) {
            withStyle(asteriskStyle) { append("*\u00A0") }
        }
        append(text.orEmpty())
        if (required && requireMarkPlacement == NativeFormRequireMarkPlacement.Right) {
            withStyle(asteriskStyle) { append("\u00A0*") }
        }
    }
    Box(
        modifier = labelModifier.heightIn(min = minHeight),
        contentAlignment = contentAlignment,
    ) {
        when (requireMarkPlacement) {
            NativeFormRequireMarkPlacement.Left,
            NativeFormRequireMarkPlacement.Right -> {
                if (labelContent == null) {
                    Text(
                        text = inlineLabelText,
                        color = palette.text,
                        fontSize = fontSize,
                        lineHeight = labelLineHeight,
                        textAlign = textAlign,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = innerModifier,
                    )
                } else {
                    Row(
                        modifier = innerModifier,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = when (align) {
                            NativeFormLabelAlign.Left -> Arrangement.Start
                            NativeFormLabelAlign.Center -> Arrangement.Center
                            NativeFormLabelAlign.Right -> Arrangement.End
                        },
                    ) {
                        if (required && requireMarkPlacement == NativeFormRequireMarkPlacement.Left) {
                            Text(text = "*\u00A0", color = palette.error, fontSize = fontSize, fontWeight = FontWeight.Medium)
                        }
                        labelContent()
                        if (required && requireMarkPlacement == NativeFormRequireMarkPlacement.Right) {
                            Text(text = "\u00A0*", color = palette.error, fontSize = fontSize, lineHeight = labelLineHeight, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            NativeFormRequireMarkPlacement.RightHanging -> {
                Row(
                    modifier = innerModifier,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val textBoxModifier = if (fillWidth || width > 0.dp) Modifier.weight(1f) else Modifier
                    Box(modifier = textBoxModifier, contentAlignment = contentAlignment) {
                        if (labelContent == null) {
                            Text(
                                text = text.orEmpty(),
                                color = palette.text,
                                fontSize = fontSize,
                                lineHeight = labelLineHeight,
                                textAlign = textAlign,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false,
                                modifier = contentWidthModifier,
                            )
                        } else {
                            labelContent()
                        }
                    }
                    Text(
                        text = "\u00A0*",
                        color = palette.error.copy(alpha = if (required) 1f else 0f),
                        fontSize = fontSize,
                        lineHeight = labelLineHeight,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun FormItemFeedback(
    feedback: String?,
    status: NativeFormValidationStatus?,
    metrics: NativeFormItemMetrics,
    textAlign: TextAlign,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = true,
    renderFeedback: (@Composable (String?, NativeFormValidationStatus?) -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    val color = when (status) {
        NativeFormValidationStatus.Error -> palette.error
        NativeFormValidationStatus.Warning -> palette.warning
        NativeFormValidationStatus.Success -> palette.textMuted
        null -> palette.textMuted
    }
    val hasFeedback = !feedback.isNullOrBlank() || renderFeedback != null
    Box(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = metrics.feedbackHeight),
    ) {
        AnimatedVisibility(
            visible = hasFeedback,
            enter = fadeIn(animationSpec = tween(300)) + slideInVertically(
                animationSpec = tween(300),
                initialOffsetY = { -3 },
            ),
            exit = fadeOut(animationSpec = tween(200)) + slideOutVertically(
                animationSpec = tween(200),
                targetOffsetY = { -3 },
            ),
        ) {
            Box(
                modifier = Modifier
                    .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                    .padding(top = 4.dp, start = 2.dp),
            ) {
                if (renderFeedback != null) {
                    renderFeedback(feedback, status)
                } else if (!feedback.isNullOrBlank()) {
                    Text(
                        text = feedback,
                        color = color,
                        fontSize = metrics.feedbackFontSize,
                        lineHeight = (metrics.feedbackFontSize.value * 1.25f).sp,
                        textAlign = textAlign,
                        modifier = if (fillWidth) Modifier.fillMaxWidth() else Modifier,
                    )
                }
            }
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

    val activeRules = filterActiveNativeFormRules(
        rules = rules,
        trigger = trigger,
        shouldRuleBeApplied = shouldRuleBeApplied,
    )
    if (activeRules.isEmpty()) return NativeFormValidationResult()

    return validateActiveNativeFormRules(
        value = value,
        path = path,
        label = label,
        activeRules = activeRules,
        validateMessages = validateMessages,
        first = first,
    )
}

internal suspend fun validateNativeFormItemsConcurrently(
    validations: List<suspend () -> NativeFormValidationResult>,
): NativeFormValidationResult {
    if (validations.isEmpty()) return NativeFormValidationResult()
    val results = coroutineScope {
        validations.map { validation -> async { validation() } }.awaitAll()
    }
    return NativeFormValidationResult(
        errors = results.flatMap { result -> result.errors },
        warnings = results.flatMap { result -> result.warnings },
    )
}

private fun filterActiveNativeFormRules(
    rules: List<NativeFormRule>,
    trigger: String?,
    shouldRuleBeApplied: ((NativeFormRule) -> Boolean)?,
): List<NativeFormRule> {
    return rules
        .filter { rule -> shouldApplyNativeFormRule(rule, trigger) }
        .filter { rule -> shouldRuleBeApplied?.invoke(rule) ?: true }
}

private suspend fun validateActiveNativeFormRules(
    value: Any?,
    path: String?,
    label: String?,
    activeRules: List<NativeFormRule>,
    validateMessages: NativeFormValidateMessages,
    first: Boolean,
): NativeFormValidationResult {
    val errors = mutableListOf<NativeFormValidationError>()
    val warnings = mutableListOf<NativeFormValidationError>()

    suspend fun validateRule(rule: NativeFormRule): NativeFormValidationError? {
        val ruleValue = rule.transform?.invoke(value) ?: value
        val fieldLabel = label ?: path ?: "field"
        return when {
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
    }

    suspend fun validateRuleGroup(rules: List<NativeFormRule>): List<NativeFormValidationError> {
        if (first) {
            for (rule in rules) {
                val issue = validateRule(rule)
                if (issue != null) return listOf(issue)
            }
            return emptyList()
        }
        return coroutineScope {
            rules.map { rule -> async { validateRule(rule) } }
                .awaitAll()
                .filterNotNull()
        }
    }

    errors += validateRuleGroup(activeRules.filter { it.level != NativeFormRuleLevel.Warning })
    if (errors.isEmpty()) {
        warnings += validateRuleGroup(activeRules.filter { it.level == NativeFormRuleLevel.Warning })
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

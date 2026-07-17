package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

/**
 * @author ltty
 */
data class NativeDynamicTagsOption(
    val label: String,
    val value: String,
)

/**
 * @author ltty
 */
data class NativeDynamicTagsInputScope(
    val submit: (String) -> Unit,
    val deactivate: () -> Unit,
    val size: NativeSize,
    val height: Dp,
)

/**
 * @author ltty
 */
data class NativeDynamicTagsTriggerScope(
    val activate: () -> Unit,
    val disabled: Boolean,
    val size: NativeSize,
    val height: Dp,
)

/**
 * @author ltty
 */
@Stable
class NativeDynamicTagsController {
    internal var activateAction: (() -> Unit)? = null
    internal var deactivateAction: (() -> Unit)? = null

    fun activate() = activateAction?.invoke()
    fun deactivate() = deactivateAction?.invoke()
}

@Composable
fun rememberNativeDynamicTagsController(): NativeDynamicTagsController = remember { NativeDynamicTagsController() }

internal data class NativeDynamicTagsControllerActions(
    val activate: () -> Unit,
    val deactivate: () -> Unit,
)

internal class NativeDynamicTagsControllerBinding {
    var disabled: Boolean = false
    var activateTarget: () -> Unit = {}
    var deactivateTarget: () -> Unit = {}

    fun activate() {
        if (!disabled) activateTarget()
    }

    fun deactivate() = deactivateTarget()
}

internal fun NativeDynamicTagsController.install(actions: NativeDynamicTagsControllerActions) {
    activateAction = actions.activate
    deactivateAction = actions.deactivate
}

internal fun NativeDynamicTagsController.uninstall(actions: NativeDynamicTagsControllerActions) {
    if (activateAction === actions.activate) activateAction = null
    if (deactivateAction === actions.deactivate) deactivateAction = null
}

internal fun nativeDynamicTagsIsControlled(value: List<Any>?, controlled: Boolean): Boolean {
    return controlled || value != null
}

internal fun nativeDynamicTagsMax(max: Int?): Int? = max?.coerceAtLeast(0)

private fun dynamicTagsInputSize(size: NativeSize): NativeSize {
    return when (size) {
        NativeSize.Tiny -> NativeSize.Tiny
        NativeSize.Small -> NativeSize.Tiny
        NativeSize.Medium -> NativeSize.Small
        NativeSize.Large -> NativeSize.Medium
    }
}

private val NativeDynamicTagsInputWidth = 64.dp

private fun dynamicTagLabel(value: Any): String {
    return when (value) {
        is String -> value
        is NativeDynamicTagsOption -> value.label
        else -> value.toString()
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun NativeDynamicTags(
    value: List<Any>? = null,
    defaultValue: List<Any> = emptyList(),
    controlled: Boolean = false,
    modifier: Modifier = Modifier,
    type: NativeTagType = NativeTagType.Default,
    size: NativeSize? = null,
    color: NativeTagColor? = null,
    round: Boolean = false,
    closable: Boolean = true,
    disabled: Boolean? = null,
    max: Int? = null,
    inputModifier: Modifier = Modifier,
    tagModifier: Modifier = Modifier,
    onCreate: (String) -> Any = { it },
    onUpdateValue: ((List<Any>) -> Unit)? = null,
    onChange: ((List<Any>) -> Unit)? = null,
    renderTag: (@Composable (Any, Int) -> Unit)? = null,
    input: (@Composable (NativeDynamicTagsInputScope) -> Unit)? = null,
    trigger: (@Composable (NativeDynamicTagsTriggerScope) -> Unit)? = null,
    controller: NativeDynamicTagsController? = null,
    style: NativeDynamicTagsStyle = NativeDynamicTagsStyle(),
    interactions: NativeDynamicTagsInteractions = NativeDynamicTagsInteractions(),
) {
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    val controlledMode = nativeDynamicTagsIsControlled(value, controlled)
    val mergedValue = if (controlledMode) value.orEmpty() else uncontrolledValue
    var showInput by remember { mutableStateOf(false) }
    var inputValue by remember { mutableStateOf("") }
    val inputController = rememberNativeInputController()
    val focusManager = LocalFocusManager.current
    val dynamicTagsDefaults = NativeThemeDefaults.componentDefaults.dynamicTags
    val formFieldState = rememberNativeFormFieldState(
        size = null,
        disabled = disabled,
        status = null,
    )
    val resolvedSize = size ?: dynamicTagsDefaults?.size ?: NativeSize.Medium
    val resolvedDisabled = formFieldState.disabled
    val safeMax = nativeDynamicTagsMax(max)
    val triggerDisabled = resolvedDisabled || (safeMax != null && mergedValue.size >= safeMax)
    val triggerSize = dynamicTagsInputSize(resolvedSize)
    val inputWidth = NativeDynamicTagsInputWidth
    val tagHeight = dynamicTagsTagHeight(resolvedSize)
    val rootPart = remember { NativeDynamicTagsPartScope(NativeDynamicTagsPart.Root) }
    val inputPart = remember { NativeDynamicTagsPartScope(NativeDynamicTagsPart.Input) }
    val triggerPart = remember { NativeDynamicTagsPartScope(NativeDynamicTagsPart.Trigger) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootPart) }
    val hasCustomization = style != NativeDynamicTagsStyle() || interactions != NativeDynamicTagsInteractions()
    val hoveredParts = remember { mutableStateMapOf<NativeDynamicTagsPartScope, Boolean>() }
    var rootHovered by remember { mutableStateOf(false) }
    dispatcher.enabled = hasCustomization && !resolvedDisabled
    dispatcher.resolveInteractions = interactions::resolve
    dispatcher.isPartEnabled = { scope ->
        when (scope.part) {
            NativeDynamicTagsPart.Trigger -> !triggerDisabled
            else -> !resolvedDisabled
        }
    }

    @Composable
    fun partModifier(scope: NativeDynamicTagsPartScope, disabledNow: Boolean): Modifier {
        val hovered = hoveredParts[scope] == true
        val state = nativeDynamicTagsPartState(
            scope = scope,
            disabled = disabledNow,
            hovered = hovered,
            pressed = dispatcher.pressedPart == scope,
            focused = scope.part == NativeDynamicTagsPart.Input && showInput,
            selected = scope.part == NativeDynamicTagsPart.Tag,
            active = showInput,
            maxReached = safeMax != null && mergedValue.size >= safeMax,
        )
        return nativeTrackedPartModifier(
            modifier = (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativePartInspection(
                component = "NativeDynamicTags",
                part = nativeInspectionPartName(scope.part),
                stableKey = scope.tagKey ?: scope.index,
                state = state.state,
                properties = nativeInspectionProperties(
                    "index" to scope.index?.let(::nativeInspectionNumber),
                    "active" to nativeInspectionBoolean(showInput),
                    "maxReached" to nativeInspectionBoolean(state.maxReached),
                ),
            ),
            dispatcher = dispatcher,
            part = scope,
            enabled = hasCustomization,
            hovered = hovered,
            onHoverChange = { hoveredParts[scope] = it },
        )
    }

    fun doChange(nextValue: List<Any>) {
        uncontrolledValue = nextValue
        if (nextValue == mergedValue) return
        onUpdateValue?.invoke(nextValue)
        onChange?.invoke(nextValue)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun handleInputConfirm(externalValue: String? = null) {
        val nextValue = externalValue ?: inputValue
        if (nextValue.isNotEmpty() && !triggerDisabled) {
            val nextTags = mergedValue.toMutableList()
            nextTags += onCreate(nextValue)
            doChange(nextTags)
        }
        inputValue = ""
        showInput = false
    }

    fun handleDeactivate() {
        handleInputConfirm()
    }

    fun handleActivate() {
        if (!triggerDisabled) {
            showInput = true
        }
    }

    val controllerBinding = remember { NativeDynamicTagsControllerBinding() }
    controllerBinding.disabled = triggerDisabled
    controllerBinding.activateTarget = ::handleActivate
    controllerBinding.deactivateTarget = ::handleDeactivate
    val controllerActions = remember(controllerBinding) {
        NativeDynamicTagsControllerActions(
            activate = controllerBinding::activate,
            deactivate = controllerBinding::deactivate,
        )
    }
    DisposableEffect(controller, controllerActions) {
        controller?.install(controllerActions)
        onDispose { controller?.uninstall(controllerActions) }
    }

    LaunchedEffect(showInput, input) {
        if (showInput && input == null) {
            withFrameNanos { }
            inputController.focus()
        }
    }

    val rootState = nativeDynamicTagsPartState(
        scope = rootPart,
        disabled = resolvedDisabled,
        hovered = rootHovered,
        pressed = dispatcher.pressedPart == rootPart,
        active = showInput,
        maxReached = safeMax != null && mergedValue.size >= safeMax,
    )
    NativeComponentInspection(
        component = "NativeDynamicTags",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "controlled" to nativeInspectionBoolean(controlledMode),
            "size" to nativeInspectionChoice(resolvedSize),
            "itemCount" to nativeInspectionNumber(mergedValue.size),
            "active" to nativeInspectionBoolean(showInput),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .nativeOnPointerEvent(PointerEventType.Enter) {
                rootHovered = true
                if (hasCustomization) interactions.root?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                rootHovered = false
                if (hasCustomization) interactions.root?.onHoverChange?.invoke(false)
            }
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(dispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                } else Modifier,
            )
            .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) { event ->
                if (showInput && event.changes.none { it.isConsumed }) {
                    focusManager.clearFocus(force = true)
                }
                if (hasCustomization) dispatcher.performPointerClick(rootPart) {}
            },
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            mergedValue.forEachIndexed { index, tag ->
                val tagKey = when (tag) {
                    is String -> tag
                    is NativeDynamicTagsOption -> tag.value
                    else -> null
                }
                val tagPart = NativeDynamicTagsPartScope(NativeDynamicTagsPart.Tag, index, tagKey)
                Box(modifier = partModifier(tagPart, resolvedDisabled)) {
                    if (renderTag != null) {
                        renderTag(tag, index)
                    } else {
                        NativeTag(
                            modifier = tagModifier,
                            type = type,
                            size = resolvedSize,
                            color = color,
                            round = round,
                            closable = closable,
                            disabled = resolvedDisabled,
                            onClose = {
                                if (!resolvedDisabled) {
                                    val nextTags = mergedValue.toMutableList()
                                    nextTags.removeAt(index)
                                    doChange(nextTags)
                                }
                            },
                        ) {
                            NativeTagText(dynamicTagLabel(tag))
                        }
                    }
                }
            }

            if (showInput) {
                if (input != null) {
                    Box(
                        modifier = partModifier(inputPart, resolvedDisabled)
                            .height(tagHeight)
                            .clipToBounds(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        NativeFormIsolatedContent {
                            input(
                                NativeDynamicTagsInputScope(
                                    submit = ::handleInputConfirm,
                                    deactivate = ::handleDeactivate,
                                    size = triggerSize,
                                    height = tagHeight,
                                ),
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = partModifier(inputPart, resolvedDisabled)
                            .height(tagHeight)
                            .clipToBounds(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        NativeFormIsolatedContent {
                            NativeTextField(
                                value = inputValue,
                                onValueChange = { inputValue = it },
                                modifier = inputModifier.widthIn(min = inputWidth),
                                placeholder = "",
                                size = triggerSize,
                                autosize = true,
                                controller = inputController,
                                onEnter = { handleInputConfirm() },
                                onBlur = { handleDeactivate() },
                            )
                        }
                    }
                }
            } else {
                if (trigger != null) {
                    Box(
                        modifier = partModifier(triggerPart, triggerDisabled).height(tagHeight),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        trigger(
                            NativeDynamicTagsTriggerScope(
                                activate = ::handleActivate,
                                disabled = triggerDisabled,
                                size = triggerSize,
                                height = tagHeight,
                            ),
                        )
                    }
                } else {
                    Box(
                        modifier = partModifier(triggerPart, triggerDisabled).height(tagHeight),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        NativeButton(
                            text = "",
                            modifier = Modifier
                                .height(tagHeight)
                                .widthIn(min = tagHeight + 8.dp),
                            size = triggerSize,
                            dashed = true,
                            disabled = triggerDisabled,
                            waveOverflowPadding = 0.dp,
                            icon = { DynamicTagsPlusGlyph() },
                            onClick = ::handleActivate,
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun dynamicTagsTagHeight(size: NativeSize) = when (size) {
    NativeSize.Tiny -> NativeThemeDefaults.semantic.tag.heightTiny
    NativeSize.Small -> NativeThemeDefaults.semantic.tag.heightSmall
    NativeSize.Medium -> NativeThemeDefaults.semantic.tag.heightMedium
    NativeSize.Large -> NativeThemeDefaults.semantic.tag.heightLarge
}

@Composable
private fun DynamicTagsPlusGlyph(color: Color = Color.Unspecified) {
    val buttonContentColor = LocalNativeButtonContentColor.current
    val resolvedColor = when {
        color != Color.Unspecified -> color
        buttonContentColor != Color.Unspecified -> buttonContentColor
        else -> LocalContentColor.current
    }
    Canvas(modifier = Modifier.size(16.dp)) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val arm = size.minDimension * 0.28f
        drawLine(
            color = resolvedColor,
            start = androidx.compose.ui.geometry.Offset(centerX - arm, centerY),
            end = androidx.compose.ui.geometry.Offset(centerX + arm, centerY),
            strokeWidth = 1.8.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        drawLine(
            color = resolvedColor,
            start = androidx.compose.ui.geometry.Offset(centerX, centerY - arm),
            end = androidx.compose.ui.geometry.Offset(centerX, centerY + arm),
            strokeWidth = 1.8.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
    }
}

@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativePopselectEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativePopselectMinWidth = 120.dp
private val NativePopselectMaxMeasuredWidth = 480.dp
private val NativePopselectOptionIconWidth = 18.dp
private val NativePopselectOptionIconGap = 8.dp
private val NativePopselectCheckmarkWidth = 20.dp

/**
 * @author ltty
 */
@Immutable
data class NativePopselectNodeProps(
    val modifier: Modifier = Modifier,
    val onClick: (() -> Unit)? = null,
    val onSecondaryClick: ((Offset) -> Unit)? = null,
)

/** Stable public anatomy exposed by [NativePopselect]. */
enum class NativePopselectPart {
    Trigger,
    Panel,
    Menu,
    Option,
    Group,
    Header,
    Action,
    Empty,
    Checkmark,
}

/** Identifies fixed and repeated Popselect nodes. */
enum class NativePopselectNodeType {
    Trigger,
    Panel,
    Menu,
    Option,
    Group,
    Header,
    Action,
    Empty,
    Checkmark,
}

/** Stable identity supplied to Popselect style and interaction resolvers. */
@Stable
data class NativePopselectPartScope(
    val part: NativePopselectPart,
    val key: String? = null,
    val nodeType: NativePopselectNodeType,
)

/** Common part state plus Popselect option selection and pending state. */
@Stable
data class NativePopselectPartState(
    val scope: NativePopselectPartScope,
    val state: NativePartState,
    val pending: Boolean = false,
) {
    val part: NativePopselectPart get() = scope.part
    val key: String? get() = scope.key
    val nodeType: NativePopselectNodeType get() = scope.nodeType
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val selected: Boolean get() = state.selected
    val expanded: Boolean get() = state.expanded
}

/** Resolves one Popselect part's visual modifier. */
@Stable
fun interface NativePopselectPartStyle {
    @Composable
    fun resolve(state: NativePopselectPartState): Modifier
}

/** Resolves semantic handlers for one repeated Popselect part. */
@Stable
fun interface NativePopselectPartInteractions {
    fun resolve(scope: NativePopselectPartScope): NativeInteractions?
}

/** Per-instance visual overrides for Popselect's public anatomy. */
@Immutable
data class NativePopselectStyle(
    val trigger: NativePopselectPartStyle? = null,
    val panel: NativePopselectPartStyle? = null,
    val menu: NativePopselectPartStyle? = null,
    val option: NativePopselectPartStyle? = null,
    val group: NativePopselectPartStyle? = null,
    val header: NativePopselectPartStyle? = null,
    val action: NativePopselectPartStyle? = null,
    val empty: NativePopselectPartStyle? = null,
    val checkmark: NativePopselectPartStyle? = null,
)

/** Semantic handlers for fixed and keyed Popselect parts. */
@Immutable
data class NativePopselectInteractions(
    val trigger: NativeInteractions? = null,
    val panel: NativeInteractions? = null,
    val menu: NativeInteractions? = null,
    val option: NativePopselectPartInteractions? = null,
    val group: NativePopselectPartInteractions? = null,
    val header: NativeInteractions? = null,
    val action: NativeInteractions? = null,
    val empty: NativeInteractions? = null,
    val checkmark: NativePopselectPartInteractions? = null,
)

internal fun NativePopselectStyle.resolve(part: NativePopselectPart): NativePopselectPartStyle? = when (part) {
    NativePopselectPart.Trigger -> trigger
    NativePopselectPart.Panel -> panel
    NativePopselectPart.Menu -> menu
    NativePopselectPart.Option -> option
    NativePopselectPart.Group -> group
    NativePopselectPart.Header -> header
    NativePopselectPart.Action -> action
    NativePopselectPart.Empty -> empty
    NativePopselectPart.Checkmark -> checkmark
}

internal fun NativePopselectInteractions.resolve(scope: NativePopselectPartScope): NativeInteractions? = when (scope.part) {
    NativePopselectPart.Trigger -> trigger
    NativePopselectPart.Panel -> panel
    NativePopselectPart.Menu -> menu
    NativePopselectPart.Option -> option?.resolve(scope)
    NativePopselectPart.Group -> group?.resolve(scope)
    NativePopselectPart.Header -> header
    NativePopselectPart.Action -> action
    NativePopselectPart.Empty -> empty
    NativePopselectPart.Checkmark -> checkmark?.resolve(scope)
}

internal fun nativePopselectPartState(
    scope: NativePopselectPartScope,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    pending: Boolean = false,
): NativePopselectPartState = NativePopselectPartState(
    scope = scope,
    pending = pending,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        selected = selected,
        expanded = expanded,
    ),
)

private val NativePopselectTriggerScope = NativePopselectPartScope(
    NativePopselectPart.Trigger,
    nodeType = NativePopselectNodeType.Trigger,
)
private val NativePopselectPanelScope = NativePopselectPartScope(
    NativePopselectPart.Panel,
    nodeType = NativePopselectNodeType.Panel,
)
private val NativePopselectMenuScope = NativePopselectPartScope(
    NativePopselectPart.Menu,
    nodeType = NativePopselectNodeType.Menu,
)
private val NativePopselectHeaderScope = NativePopselectPartScope(
    NativePopselectPart.Header,
    nodeType = NativePopselectNodeType.Header,
)
private val NativePopselectActionScope = NativePopselectPartScope(
    NativePopselectPart.Action,
    nodeType = NativePopselectNodeType.Action,
)
private val NativePopselectEmptyScope = NativePopselectPartScope(
    NativePopselectPart.Empty,
    nodeType = NativePopselectNodeType.Empty,
)

private fun <T : Any> NativeTypedSelectOption<T>.toNativePopselectOption(): NativeSelectOption {
    return NativeSelectOption(
        label = label,
        value = nativeTypedSelectKey(value),
        disabled = disabled,
        icon = icon,
        tagColor = tagColor,
    )
}

private fun <T : Any> NativeTypedSelectEntry<T>.toNativePopselectEntry(): NativeSelectEntry {
    return when (this) {
        is NativeTypedSelectOption<T> -> toNativePopselectOption()
        is NativeTypedSelectGroupOption<T> -> NativeSelectGroupOption(
            key = key,
            label = label,
            children = children.map { it.toNativePopselectOption() },
        )
    }
}

private fun <T : Any> typedPopselectOptionMap(
    options: List<NativeTypedSelectEntry<T>>,
): Map<String, NativeTypedSelectOption<T>> {
    return buildMap {
        options.forEach { entry ->
            when (entry) {
                is NativeTypedSelectOption<T> -> put(nativeTypedSelectKey(entry.value), entry)
                is NativeTypedSelectGroupOption<T> -> entry.children.forEach { option ->
                    put(nativeTypedSelectKey(option.value), option)
                }
            }
        }
    }
}

@Composable
fun <T : Any> NativeTypedPopselect(
    options: List<NativeTypedSelectEntry<T>>,
    value: T?,
    onValueChange: ((T?) -> Unit)?,
    modifier: Modifier = Modifier,
    values: List<T> = emptyList(),
    onValuesChange: ((List<T>) -> Unit)? = null,
    multiple: Boolean = false,
    cancelable: Boolean = false,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativePopoverTrigger = NativePopoverTrigger.Hover,
    placement: NativePopoverPlacement = NativePopoverPlacement.Bottom,
    size: NativeSize = NativeSize.Medium,
    scrollable: Boolean = false,
    virtualScroll: Boolean = false,
    showCheckmark: Boolean = true,
    delayMillis: Int = 100,
    durationMillis: Int = 100,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    controller: NativePopoverController? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    onValueChangeWithOption: ((T?, NativeTypedSelectOption<T>?) -> Unit)? = null,
    onValuesChangeWithOptions: ((List<T>, List<NativeTypedSelectOption<T>>) -> Unit)? = null,
    renderLabel: (@Composable (NativeTypedSelectOption<T>, Boolean) -> Unit)? = null,
    nodeProps: ((NativeTypedSelectOption<T>) -> NativePopselectNodeProps)? = null,
    header: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    style: NativePopselectStyle = NativePopselectStyle(),
    interactions: NativePopselectInteractions = NativePopselectInteractions(),
    content: @Composable () -> Unit,
) {
    // Naive Popselect 支持 string / number 原始值；这里映射成稳定字符串 key 后复用普通 Popselect。
    val typedOptionMap = remember(options) { typedPopselectOptionMap(options) }
    val stringOptions = remember(options) { options.map { it.toNativePopselectEntry() } }
    val selectedKey = value?.let(::nativeTypedSelectKey)
    val selectedKeys = remember(values) { values.map(::nativeTypedSelectKey) }

    NativePopselect(
        options = stringOptions,
        value = selectedKey,
        onValueChange = onValueChange?.let { change ->
            { next -> change(next?.let { typedOptionMap[it]?.value }) }
        },
        modifier = modifier,
        values = selectedKeys,
        onValuesChange = onValuesChange?.let { change ->
            { next -> change(next.mapNotNull { typedOptionMap[it]?.value }) }
        },
        multiple = multiple,
        cancelable = cancelable,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        size = size,
        scrollable = scrollable,
        virtualScroll = virtualScroll,
        showCheckmark = showCheckmark,
        delayMillis = delayMillis,
        durationMillis = durationMillis,
        keepAliveOnHover = keepAliveOnHover,
        flip = flip,
        animated = animated,
        controller = controller,
        onUpdateShow = onUpdateShow,
        onClickOutside = onClickOutside,
        onValueChangeWithOption = { next, option ->
            onValueChangeWithOption?.invoke(
                next?.let { typedOptionMap[it]?.value },
                option?.let { typedOptionMap[it.value] },
            )
        },
        onValuesChangeWithOptions = { next, optionList ->
            onValuesChangeWithOptions?.invoke(
                next.mapNotNull { typedOptionMap[it]?.value },
                optionList.mapNotNull { typedOptionMap[it.value] },
            )
        },
        renderLabel = renderLabel?.let { typedRender ->
            { option, selected ->
                typedOptionMap[option.value]?.let { typedRender(it, selected) }
            }
        },
        nodeProps = nodeProps?.let { typedNodeProps ->
            { option ->
                typedOptionMap[option.value]?.let(typedNodeProps) ?: NativePopselectNodeProps()
            }
        },
        header = header,
        action = action,
        empty = empty,
        style = style,
        interactions = interactions,
        content = content,
    )
}

@Composable
fun NativePopselect(
    options: List<NativeSelectEntry>,
    value: String?,
    onValueChange: ((String?) -> Unit)?,
    modifier: Modifier = Modifier,
    values: List<String> = emptyList(),
    onValuesChange: ((List<String>) -> Unit)? = null,
    multiple: Boolean = false,
    cancelable: Boolean = false,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativePopoverTrigger = NativePopoverTrigger.Hover,
    placement: NativePopoverPlacement = NativePopoverPlacement.Bottom,
    size: NativeSize = NativeSize.Medium,
    scrollable: Boolean = false,
    virtualScroll: Boolean = false,
    showCheckmark: Boolean = true,
    delayMillis: Int = 100,
    durationMillis: Int = 100,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    controller: NativePopoverController? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    onValueChangeWithOption: ((String?, NativeSelectOption?) -> Unit)? = null,
    onValuesChangeWithOptions: ((List<String>, List<NativeSelectOption>) -> Unit)? = null,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)? = null,
    nodeProps: ((NativeSelectOption) -> NativePopselectNodeProps)? = null,
    header: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    style: NativePopselectStyle = NativePopselectStyle(),
    interactions: NativePopselectInteractions = NativePopselectInteractions(),
    content: @Composable () -> Unit,
) {
    val popoverController = rememberNativePopoverController()
    var observedShow by remember { mutableStateOf(show ?: defaultShow) }
    var syncSignal by remember { mutableIntStateOf(0) }
    val optionMap = remember(options) { popselectOptionMap(options) }
    val selectedCount = if (multiple) values.size else if (value == null) 0 else 1

    val externalControllerActions = remember(popoverController) {
        NativePopoverControllerActions(
            setShow = { next ->
                observedShow = next
                popoverController.setShow(next)
            },
            syncPosition = popoverController::syncPosition,
        )
    }
    DisposableEffect(controller, externalControllerActions) {
        controller?.install(externalControllerActions)
        onDispose { controller?.uninstall(externalControllerActions) }
    }
    LaunchedEffect(show, disabled) {
        if (show != null) observedShow = show && !disabled
        if (disabled) observedShow = false
    }

    fun requestSyncPosition() {
        syncSignal += 1
    }

    fun selectedOptions(nextValues: List<String>): List<NativeSelectOption> {
        return nextValues.mapNotNull { optionMap[it] }
    }

    fun closePopover() {
        observedShow = false
        onUpdateShow?.invoke(false)
        popoverController.setShow(false)
    }

    fun toggle(option: NativeSelectOption) {
        if (option.disabled) return
        if (multiple) {
            val nextValues = if (option.value in values) {
                values - option.value
            } else {
                values + option.value
            }
            onValuesChange?.invoke(nextValues)
            onValuesChangeWithOptions?.invoke(nextValues, selectedOptions(nextValues))
            requestSyncPosition()
            return
        }

        if (cancelable && value == option.value) {
            onValueChange?.invoke(null)
            onValueChangeWithOption?.invoke(null, null)
            requestSyncPosition()
            return
        }

        onValueChange?.invoke(option.value)
        onValueChangeWithOption?.invoke(option.value, option)
        requestSyncPosition()
        closePopover()
    }

    LaunchedEffect(syncSignal) {
        if (syncSignal == 0) return@LaunchedEffect
        withFrameNanos { }
        popoverController.syncPosition()
    }

    LaunchedEffect(options) {
        withFrameNanos { }
        popoverController.syncPosition()
    }

    val popoverOwner = NativePopoverCustomizationOwner(
        component = "NativePopselect",
        resolveStyle = { popoverState ->
            val scope = when (popoverState.part) {
                NativePopoverPart.Trigger -> NativePopselectTriggerScope
                NativePopoverPart.Panel -> NativePopselectPanelScope
                else -> null
            }
            if (scope == null) {
                Modifier
            } else {
                style.resolve(scope.part)?.resolve(
                    NativePopselectPartState(
                        scope = scope,
                        state = popoverState.state.copy(selected = selectedCount > 0),
                    ),
                ) ?: Modifier
            }
        },
        resolveInteractions = { popoverPart ->
            when (popoverPart) {
                NativePopoverPart.Trigger -> interactions.trigger
                else -> null
            }
        },
        inspectionPart = { popoverPart ->
            when (popoverPart) {
                NativePopoverPart.Trigger -> "trigger"
                NativePopoverPart.Panel -> "panel"
                else -> null
            }
        },
        triggerProperties = {
            nativeInspectionProperties(
                "multiple" to nativeInspectionBoolean(multiple),
                "expanded" to nativeInspectionBoolean(observedShow),
                "selectedCount" to nativeInspectionNumber(selectedCount),
                "placement" to nativeInspectionChoice(placement),
            )
        },
    )

    CompositionLocalProvider(LocalNativePopoverCustomizationOwner provides popoverOwner) {
    NativePopover(
        modifier = modifier,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        delayMillis = delayMillis,
        durationMillis = durationMillis,
        keepAliveOnHover = keepAliveOnHover,
        flip = flip,
        animated = animated,
        contentPadding = PaddingValues(0.dp),
        controller = popoverController,
        onUpdateShow = { next ->
            observedShow = next
            onUpdateShow?.invoke(next)
        },
        onClickOutside = onClickOutside,
        popover = {
            NativePopselectPanel(
                options = options,
                value = value,
                values = values,
                multiple = multiple,
                size = size,
                scrollable = scrollable,
                virtualScroll = virtualScroll,
                showCheckmark = showCheckmark,
                renderLabel = renderLabel,
                nodeProps = nodeProps,
                header = header,
                action = action,
                empty = empty,
                expanded = observedShow,
                disabled = disabled,
                style = style,
                interactions = interactions,
                onOptionSelect = ::toggle,
            )
        },
        content = content,
    )
    }
}

private sealed interface NativePopselectMenuNode {
    data class Group(val key: String, val label: String) : NativePopselectMenuNode
    data class Option(val item: NativeSelectOption) : NativePopselectMenuNode
}

private fun popselectMenuNodeKey(node: NativePopselectMenuNode): String {
    return when (node) {
        is NativePopselectMenuNode.Group -> "group-${node.key}"
        is NativePopselectMenuNode.Option -> "option-${node.item.value}"
    }
}

private fun popselectMenuNodes(options: List<NativeSelectEntry>): List<NativePopselectMenuNode> {
    return buildList {
        options.forEach { entry ->
            when (entry) {
                is NativeSelectOption -> add(NativePopselectMenuNode.Option(entry))
                is NativeSelectGroupOption -> {
                    add(NativePopselectMenuNode.Group(entry.key, entry.label))
                    entry.children.forEach { add(NativePopselectMenuNode.Option(it)) }
                }
            }
        }
    }
}

private fun popselectOptionMap(options: List<NativeSelectEntry>): Map<String, NativeSelectOption> {
    return buildMap {
        options.forEach { entry ->
            when (entry) {
                is NativeSelectOption -> put(entry.value, entry)
                is NativeSelectGroupOption -> entry.children.forEach { put(it.value, it) }
            }
        }
    }
}

@Composable
private fun NativePopselectPanel(
    options: List<NativeSelectEntry>,
    value: String?,
    values: List<String>,
    multiple: Boolean,
    size: NativeSize,
    scrollable: Boolean,
    virtualScroll: Boolean,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    nodeProps: ((NativeSelectOption) -> NativePopselectNodeProps)?,
    header: (@Composable () -> Unit)?,
    action: (@Composable () -> Unit)?,
    empty: (@Composable () -> Unit)?,
    expanded: Boolean,
    disabled: Boolean,
    style: NativePopselectStyle,
    interactions: NativePopselectInteractions,
    onOptionSelect: (NativeSelectOption) -> Unit,
) {
    val nodes = remember(options) { popselectMenuNodes(options) }
    val tokens = NativeThemeDefaults.semantic.select
    val inputTokens = NativeThemeDefaults.semantic.input
    val itemHeight = popselectItemHeight(size)
    val itemFontSize = popselectItemFontSize(size)
    val menuMaxHeight = itemHeight * tokens.menuMaxOptionCount + tokens.menuVerticalPadding * 2
    val selectedValues = if (multiple) values.toSet() else setOfNotNull(value)
    val hasSelection = selectedValues.isNotEmpty()
    val nodeOptionMap = remember(nodes) {
        buildMap {
            nodes.forEach { node ->
                if (node is NativePopselectMenuNode.Option) put(node.item.value, node.item)
            }
        }
    }
    val hasCustomization = style != NativePopselectStyle() || interactions != NativePopselectInteractions()
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    val dispatcher = remember { NativePartInteractionDispatcher(NativePopselectPanelScope) }
    dispatcher.enabled = hasCustomization && !disabled
    dispatcher.resolveInteractions = currentInteractions::resolve
    dispatcher.isPartEnabled = { scope ->
        if (scope.part != NativePopselectPart.Option && scope.part != NativePopselectPart.Checkmark) {
            true
        } else {
            scope.key?.let { nodeOptionMap[it]?.disabled } != true
        }
    }
    var panelHovered by remember { mutableStateOf(false) }
    var menuHovered by remember { mutableStateOf(false) }
    var headerHovered by remember { mutableStateOf(false) }
    var actionHovered by remember { mutableStateOf(false) }
    var emptyHovered by remember { mutableStateOf(false) }
    val panelState = nativePopselectPartState(
        scope = NativePopselectPanelScope,
        disabled = disabled,
        hovered = panelHovered,
        pressed = dispatcher.pressedPart != null,
        selected = hasSelection,
        expanded = expanded,
    )
    val menuState = nativePopselectPartState(
        scope = NativePopselectMenuScope,
        disabled = disabled,
        hovered = menuHovered,
        pressed = dispatcher.pressedPart == NativePopselectMenuScope,
        selected = hasSelection,
        expanded = expanded,
    )
    val headerState = nativePopselectPartState(
        scope = NativePopselectHeaderScope,
        disabled = disabled,
        hovered = headerHovered,
        pressed = dispatcher.pressedPart == NativePopselectHeaderScope,
        selected = hasSelection,
        expanded = expanded,
    )
    val actionState = nativePopselectPartState(
        scope = NativePopselectActionScope,
        disabled = disabled,
        hovered = actionHovered,
        pressed = dispatcher.pressedPart == NativePopselectActionScope,
        selected = hasSelection,
        expanded = expanded,
    )
    val emptyState = nativePopselectPartState(
        scope = NativePopselectEmptyScope,
        disabled = disabled,
        hovered = emptyHovered,
        pressed = dispatcher.pressedPart == NativePopselectEmptyScope,
        selected = false,
        expanded = expanded,
    )
    val useVirtualScroll = virtualScroll && renderLabel == null && header == null && action == null && empty == null
    val measuredVirtualWidth = rememberPopselectMenuWidth(
        nodes = nodes,
        itemFontSize = itemFontSize,
        showCheckmark = showCheckmark,
    )
    val panelModifier = if (useVirtualScroll) {
        Modifier
            .width(measuredVirtualWidth)
            .widthIn(min = NativePopselectMinWidth, max = NativePopselectMaxMeasuredWidth)
    } else {
        Modifier
            .width(IntrinsicSize.Max)
            .widthIn(min = NativePopselectMinWidth, max = NativePopselectMaxMeasuredWidth)
    }

    Column(
        modifier = panelModifier
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(dispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClick(NativePopselectPanelScope) {}
                        }
                } else {
                    Modifier
                },
            )
            .nativeOnPointerEvent(PointerEventType.Enter) {
                panelHovered = true
                if (hasCustomization) currentInteractions.panel?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                panelHovered = false
                if (hasCustomization) currentInteractions.panel?.onHoverChange?.invoke(false)
            },
    ) {
        header?.let {
            NativePopselectSection(
                dividerAtBottom = true,
                modifier = nativeTrackedPartModifier(
                    modifier = (style.header?.resolve(headerState) ?: Modifier).nativePartInspection(
                        component = "NativePopselect",
                        part = "header",
                        state = headerState.state,
                    ),
                    dispatcher = dispatcher,
                    part = NativePopselectHeaderScope,
                    enabled = hasCustomization,
                    hovered = headerHovered,
                    onHoverChange = { headerHovered = it },
                ),
            ) {
                it()
            }
        }
        if (nodes.isEmpty()) {
            Box(
                modifier = nativeTrackedPartModifier(
                    modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = tokens.menuOptionHorizontalPadding,
                        vertical = tokens.loadingPaddingVertical,
                    )
                    .then(style.empty?.resolve(emptyState) ?: Modifier)
                    .nativePartInspection(
                        component = "NativePopselect",
                        part = "empty",
                        state = emptyState.state,
                    ),
                    dispatcher = dispatcher,
                    part = NativePopselectEmptyScope,
                    enabled = hasCustomization,
                    hovered = emptyHovered,
                    onHoverChange = { emptyHovered = it },
                ),
            ) {
                if (empty != null) {
                    empty()
                } else {
                    NativeEmpty(
                        text = NativeThemeDefaults.locale.emptyDescription,
                        iconColor = tokens.emptyText,
                        textColor = tokens.emptyText,
                        verticalPadding = 4.dp,
                    )
                }
            }
        } else {
            NativePopselectMenu(
                nodes = nodes,
                selectedValues = selectedValues,
                itemHeight = itemHeight,
                itemFontSize = itemFontSize,
                maxHeight = menuMaxHeight,
                scrollable = scrollable,
                virtualScroll = useVirtualScroll,
                showCheckmark = showCheckmark,
                renderLabel = renderLabel,
                nodeProps = nodeProps,
                expanded = expanded,
                disabled = disabled,
                style = style,
                interactions = interactions,
                dispatcher = dispatcher,
                hasCustomization = hasCustomization,
                menuState = menuState,
                onMenuHoverChange = { menuHovered = it },
                onOptionSelect = onOptionSelect,
            )
        }
        action?.let {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(inputTokens.border),
            )
            NativePopselectSection(
                modifier = nativeTrackedPartModifier(
                    modifier = (style.action?.resolve(actionState) ?: Modifier).nativePartInspection(
                        component = "NativePopselect",
                        part = "action",
                        state = actionState.state,
                    ),
                    dispatcher = dispatcher,
                    part = NativePopselectActionScope,
                    enabled = hasCustomization,
                    hovered = actionHovered,
                    onHoverChange = { actionHovered = it },
                ),
            ) {
                it()
            }
        }
    }
}

@Composable
private fun NativePopselectSection(
    dividerAtBottom: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.select
    val inputTokens = NativeThemeDefaults.semantic.input
    Column {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(
                    horizontal = tokens.headerActionPaddingHorizontal,
                    vertical = tokens.headerActionPaddingVertical,
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            content()
        }
        if (dividerAtBottom) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(inputTokens.border),
            )
        }
    }
}

@Composable
private fun NativePopselectMenu(
    nodes: List<NativePopselectMenuNode>,
    selectedValues: Set<String>,
    itemHeight: Dp,
    itemFontSize: TextUnit,
    maxHeight: Dp,
    scrollable: Boolean,
    virtualScroll: Boolean,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    nodeProps: ((NativeSelectOption) -> NativePopselectNodeProps)?,
    expanded: Boolean,
    disabled: Boolean,
    style: NativePopselectStyle,
    interactions: NativePopselectInteractions,
    dispatcher: NativePartInteractionDispatcher<NativePopselectPartScope>,
    hasCustomization: Boolean,
    menuState: NativePopselectPartState,
    onMenuHoverChange: (Boolean) -> Unit,
    onOptionSelect: (NativeSelectOption) -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.select
    var menuHovered by remember { mutableStateOf(false) }
    val trackedMenuModifier = nativeTrackedPartModifier(
        modifier = (style.menu?.resolve(menuState) ?: Modifier).nativePartInspection(
            component = "NativePopselect",
            part = "menu",
            state = menuState.state,
        ),
        dispatcher = dispatcher,
        part = NativePopselectMenuScope,
        enabled = hasCustomization,
        hovered = menuState.hovered,
        onHoverChange = onMenuHoverChange,
    )
    if (virtualScroll) {
        val listState = rememberLazyListState()
        val menuHeight = (itemHeight * nodes.size.toFloat() + tokens.menuVerticalPadding * 2)
            .coerceAtMost(maxHeight)
        Box(
            modifier = trackedMenuModifier
                .fillMaxWidth()
                .height(menuHeight)
                .nativeOnPointerEvent(PointerEventType.Enter) { menuHovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { menuHovered = false },
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().height(menuHeight),
                contentPadding = PaddingValues(
                    top = tokens.menuVerticalPadding,
                    bottom = tokens.menuVerticalPadding,
                ),
            ) {
                items(
                    items = nodes,
                    key = ::popselectMenuNodeKey,
                ) { node ->
                    NativePopselectMenuNode(
                        node = node,
                        selectedValues = selectedValues,
                        itemHeight = itemHeight,
                        itemFontSize = itemFontSize,
                        showCheckmark = showCheckmark,
                        renderLabel = renderLabel,
                        nodeProps = nodeProps,
                        expanded = expanded,
                        disabled = disabled,
                        style = style,
                        dispatcher = dispatcher,
                        hasCustomization = hasCustomization,
                        onOptionSelect = onOptionSelect,
                    )
                }
            }
            if (scrollable) {
                NativeLazyVerticalScrollbar(
                    state = listState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight(),
                    visible = menuHovered,
                    itemSize = itemHeight,
                )
            }
        }
    } else {
        val scrollState = rememberScrollState()
        if (!scrollable) {
            Column(
                modifier = trackedMenuModifier
                    .fillMaxWidth()
                    .padding(vertical = tokens.menuVerticalPadding),
            ) {
                nodes.forEach { node ->
                    NativePopselectMenuNode(
                        node = node,
                        selectedValues = selectedValues,
                        itemHeight = itemHeight,
                        itemFontSize = itemFontSize,
                        showCheckmark = showCheckmark,
                        renderLabel = renderLabel,
                        nodeProps = nodeProps,
                        expanded = expanded,
                        disabled = disabled,
                        style = style,
                        dispatcher = dispatcher,
                        hasCustomization = hasCustomization,
                        onOptionSelect = onOptionSelect,
                    )
                }
            }
            return
        }
        Box(
            modifier = trackedMenuModifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .nativeOnPointerEvent(PointerEventType.Enter) { menuHovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { menuHovered = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxHeight)
                    .padding(vertical = tokens.menuVerticalPadding)
                    .verticalScroll(scrollState),
            ) {
                nodes.forEach { node ->
                    NativePopselectMenuNode(
                        node = node,
                        selectedValues = selectedValues,
                        itemHeight = itemHeight,
                        itemFontSize = itemFontSize,
                        showCheckmark = showCheckmark,
                        renderLabel = renderLabel,
                        nodeProps = nodeProps,
                        expanded = expanded,
                        disabled = disabled,
                        style = style,
                        dispatcher = dispatcher,
                        hasCustomization = hasCustomization,
                        onOptionSelect = onOptionSelect,
                    )
                }
            }
            NativeScrollStateVerticalScrollbar(
                state = scrollState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = 2.dp),
                visible = menuHovered,
            )
        }
    }
}

@Composable
private fun NativePopselectMenuNode(
    node: NativePopselectMenuNode,
    selectedValues: Set<String>,
    itemHeight: Dp,
    itemFontSize: TextUnit,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    nodeProps: ((NativeSelectOption) -> NativePopselectNodeProps)?,
    expanded: Boolean,
    disabled: Boolean,
    style: NativePopselectStyle,
    dispatcher: NativePartInteractionDispatcher<NativePopselectPartScope>,
    hasCustomization: Boolean,
    onOptionSelect: (NativeSelectOption) -> Unit,
) {
    when (node) {
        is NativePopselectMenuNode.Group -> {
            val scope = remember(node.key) {
                NativePopselectPartScope(
                    part = NativePopselectPart.Group,
                    key = node.key,
                    nodeType = NativePopselectNodeType.Group,
                )
            }
            var hovered by remember { mutableStateOf(false) }
            val state = nativePopselectPartState(
                scope = scope,
                disabled = disabled,
                hovered = hovered,
                pressed = dispatcher.pressedPart == scope,
                expanded = expanded,
            )
            NativeInternalSelectGroupHeader(
                label = node.label,
                itemHeight = itemHeight,
                modifier = nativeTrackedPartModifier(
                    modifier = (style.group?.resolve(state) ?: Modifier).nativePartInspection(
                        component = "NativePopselect",
                        part = "group",
                        stableKey = node.key,
                        state = state.state,
                    ),
                    dispatcher = dispatcher,
                    part = scope,
                    enabled = hasCustomization,
                    hovered = hovered,
                    onHoverChange = { hovered = it },
                ),
                fontSize = itemFontSize,
            )
        }

        is NativePopselectMenuNode.Option -> {
            NativePopselectOptionRow(
                option = node.item,
                selected = node.item.value in selectedValues,
                itemHeight = itemHeight,
                itemFontSize = itemFontSize,
                showCheckmark = showCheckmark,
                renderLabel = renderLabel,
                nodeProps = nodeProps?.invoke(node.item),
                expanded = expanded,
                disabledByParent = disabled,
                style = style,
                dispatcher = dispatcher,
                hasCustomization = hasCustomization,
                onSelect = { onOptionSelect(node.item) },
            )
        }
    }
}

@Composable
private fun NativePopselectOptionRow(
    option: NativeSelectOption,
    selected: Boolean,
    itemHeight: Dp,
    itemFontSize: TextUnit,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    nodeProps: NativePopselectNodeProps?,
    expanded: Boolean,
    disabledByParent: Boolean,
    style: NativePopselectStyle,
    dispatcher: NativePartInteractionDispatcher<NativePopselectPartScope>,
    hasCustomization: Boolean,
    onSelect: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val disabled = disabledByParent || option.disabled
    val optionScope = remember(option.value) {
        NativePopselectPartScope(
            part = NativePopselectPart.Option,
            key = option.value,
            nodeType = NativePopselectNodeType.Option,
        )
    }
    val checkmarkScope = remember(option.value) {
        NativePopselectPartScope(
            part = NativePopselectPart.Checkmark,
            key = option.value,
            nodeType = NativePopselectNodeType.Checkmark,
        )
    }
    var optionHovered by remember { mutableStateOf(false) }
    var checkmarkHovered by remember { mutableStateOf(false) }
    val optionState = nativePopselectPartState(
        scope = optionScope,
        disabled = disabled,
        hovered = optionHovered,
        pressed = dispatcher.pressedPart == optionScope,
        selected = selected,
        expanded = expanded,
    )
    val checkmarkState = nativePopselectPartState(
        scope = checkmarkScope,
        disabled = disabled,
        hovered = checkmarkHovered,
        pressed = dispatcher.pressedPart == checkmarkScope,
        selected = selected,
        expanded = expanded,
    )
    val textColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.optionDisabledText
            selected -> tokens.optionSelectedText
            else -> palette.text
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativePopselectEasing),
        label = "nativePopselectOptionText",
    )
    val rowModifier = nativeTrackedPartModifier(
        modifier = (nodeProps?.modifier ?: Modifier)
        .nativeOnPointerEvent(PointerEventType.Press) { event ->
            if (!disabled && event.buttons.isSecondaryPressed) {
                nodeProps?.onSecondaryClick?.invoke(event.changes.firstOrNull()?.position ?: Offset.Zero)
            }
        }
        .then(style.option?.resolve(optionState) ?: Modifier)
        .nativePartInspection(
            component = "NativePopselect",
            part = "option",
            stableKey = option.value,
            state = optionState.state,
        ),
        dispatcher = dispatcher,
        part = optionScope,
        enabled = hasCustomization,
        hovered = optionHovered,
        onHoverChange = { optionHovered = it },
    )

    NativeInternalSelectOptionRow(
        disabled = disabled,
        pending = false,
        itemHeight = itemHeight,
        modifier = rowModifier,
        contentPaddingEnd = if (showCheckmark) {
            tokens.menuOptionHorizontalPadding + tokens.menuOptionCheckExtraWidth
        } else {
            tokens.menuOptionHorizontalPadding
        },
        onPending = {},
        onClick = {
            val builtIn = {
                nodeProps?.onClick?.invoke()
                onSelect()
            }
            if (hasCustomization) {
                dispatcher.performClick(optionScope, builtIn)
            } else {
                builtIn()
            }
        },
    ) {
        if (renderLabel != null) {
            Box(modifier = Modifier.weight(1f)) {
                renderLabel(option, selected)
            }
        } else {
            option.icon?.let { icon ->
                Box(
                    modifier = Modifier
                        .padding(end = NativePopselectOptionIconGap)
                        .size(NativePopselectOptionIconWidth),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
            }
            Text(
                text = option.label,
                color = textColor,
                fontSize = itemFontSize,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (showCheckmark) {
            Box(
                modifier = nativeTrackedPartModifier(
                    modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .width(NativePopselectCheckmarkWidth)
                    .then(style.checkmark?.resolve(checkmarkState) ?: Modifier)
                    .nativePartInspection(
                        component = "NativePopselect",
                        part = "checkmark",
                        stableKey = option.value,
                        state = checkmarkState.state,
                    ),
                    dispatcher = dispatcher,
                    part = checkmarkScope,
                    enabled = hasCustomization,
                    hovered = checkmarkHovered,
                    onHoverChange = { checkmarkHovered = it },
                ),
                contentAlignment = Alignment.CenterEnd,
            ) {
                NativePopselectCheckmarkGlyph(
                    visible = selected,
                    color = if (disabled) tokens.optionDisabledText else tokens.optionSelectedText,
                )
            }
        }
    }
}

@Composable
private fun NativePopselectCheckmarkGlyph(
    visible: Boolean,
    color: Color,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativePopselectEasing),
        label = "nativePopselectCheckAlpha",
    )
    Canvas(modifier = Modifier.size(16.dp)) {
        drawLine(
            color = color.copy(alpha = color.alpha * alpha),
            start = Offset(size.width * 0.18f, size.height * 0.56f),
            end = Offset(size.width * 0.42f, size.height * 0.78f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color.copy(alpha = color.alpha * alpha),
            start = Offset(size.width * 0.42f, size.height * 0.78f),
            end = Offset(size.width * 0.84f, size.height * 0.22f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun rememberPopselectMenuWidth(
    nodes: List<NativePopselectMenuNode>,
    itemFontSize: TextUnit,
    showCheckmark: Boolean,
): Dp {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.select
    val measuredTextWidthPx = remember(nodes, itemFontSize) {
        nodes.maxOfOrNull { node ->
            val text = when (node) {
                is NativePopselectMenuNode.Group -> node.label
                is NativePopselectMenuNode.Option -> node.item.label
            }
            val weight = if (node is NativePopselectMenuNode.Group) FontWeight.Medium else FontWeight.Normal
            textMeasurer.measure(
                text = AnnotatedString(text),
                style = TextStyle(fontSize = itemFontSize, fontWeight = weight),
                maxLines = 1,
            ).size.width
        } ?: 0
    }
    val hasIcon = nodes.any { node -> node is NativePopselectMenuNode.Option && node.item.icon != null }
    val extraWidth = tokens.menuOptionBackgroundInset * 2 +
        tokens.menuOptionHorizontalPadding * 2 +
        if (showCheckmark) {
            tokens.menuOptionCheckExtraWidth + NativePopselectCheckmarkWidth
        } else {
            0.dp
        } +
        if (hasIcon) NativePopselectOptionIconWidth + NativePopselectOptionIconGap else 0.dp
    val measured = with(density) { measuredTextWidthPx.toDp() } + extraWidth
    return measured.coerceIn(NativePopselectMinWidth, NativePopselectMaxMeasuredWidth)
}

@Composable
private fun popselectItemHeight(size: NativeSize): Dp {
    val metrics = NativeThemeDefaults.metrics
    return when (size) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
}

@Composable
private fun popselectItemFontSize(size: NativeSize): TextUnit {
    val tokens = NativeThemeDefaults.semantic.select
    return when (size) {
        NativeSize.Tiny -> tokens.menuFontSizeTiny
        NativeSize.Small -> tokens.menuFontSizeSmall
        NativeSize.Medium -> tokens.menuFontSizeMedium
        NativeSize.Large -> tokens.menuFontSizeLarge
    }
}

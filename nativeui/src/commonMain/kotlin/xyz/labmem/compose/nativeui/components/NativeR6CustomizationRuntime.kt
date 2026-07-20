package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent

internal enum class NativeSingleRootPart { Root }

@Composable
internal fun <S> Modifier.nativeSingleRootCustomizationModifier(
    component: String,
    enabled: Boolean,
    interactions: NativeInteractions?,
    stateFactory: (hovered: Boolean, pressed: Boolean) -> S,
    commonState: (S) -> NativePartState,
    style: @Composable (S) -> Modifier?,
    properties: (S) -> Map<String, xyz.labmem.compose.nativeui.inspection.NativeInspectionValue> = { emptyMap() },
): Modifier {
    val dispatcher = remember { NativePartInteractionDispatcher(NativeSingleRootPart.Root) }
    var hovered by remember { mutableStateOf(false) }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    SideEffect {
        dispatcher.enabled = enabled
        dispatcher.resolveInteractions = { interactions }
    }
    val state = stateFactory(hovered, dispatcher.pressedPart == NativeSingleRootPart.Root)
    return this
        .then(style(state) ?: Modifier)
        .nativePartInspection(
            component = component,
            part = "root",
            state = commonState(state),
            properties = properties(state),
        )
        .then(
            if (enabled) {
                Modifier
                    .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                    .nativeFixedInteractionTarget(
                        part = NativeSingleRootPart.Root,
                        dispatcher = dispatcher,
                        hovered = hovered,
                        onHoverChange = { hovered = it },
                    )
                    .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                    .nativeOnPointerEvent(PointerEventType.Release) {
                        dispatcher.performPointerClickUnless(emptySet())
                    }
            } else Modifier,
        )
}

@Stable
internal class NativeFixedCustomizationScope<P : Any, S> internal constructor(
    private val component: String,
    private val dispatcher: NativePartInteractionDispatcher<P>,
    private val hoveredParts: MutableMap<P, Boolean>,
    private val enabled: Boolean,
    private val stateFactory: (part: P, hovered: Boolean, pressed: Boolean) -> S,
    private val commonState: (S) -> NativePartState,
    private val resolveStyle: @Composable (part: P, state: S) -> Modifier?,
    private val partName: (P) -> String,
) {
    @Composable
    fun partModifier(
        part: P,
        stableKey: Any? = null,
        properties: Map<String, xyz.labmem.compose.nativeui.inspection.NativeInspectionValue> = emptyMap(),
        transformState: (S) -> S = { it },
    ): Modifier {
        val state = transformState(stateFactory(
            part,
            hoveredParts[part] == true,
            dispatcher.pressedPart == part,
        ))
        return (resolveStyle(part, state) ?: Modifier).nativeFixedPart(
            component = component,
            partName = partName(part),
            part = part,
            dispatcher = dispatcher,
            state = commonState(state),
            hovered = hoveredParts[part] == true,
            onHoverChange = { hoveredParts[part] = it },
            enabled = enabled,
            stableKey = stableKey,
            properties = properties,
        )
    }
}

@Composable
internal fun <P : Any, S> NativeFixedCustomizationHost(
    component: String,
    rootPart: P,
    modifier: Modifier,
    enabled: Boolean,
    resolveInteractions: (P) -> NativeInteractions?,
    stateFactory: (part: P, hovered: Boolean, pressed: Boolean) -> S,
    commonState: (S) -> NativePartState,
    resolveStyle: @Composable (part: P, state: S) -> Modifier?,
    partName: (P) -> String,
    properties: (S) -> Map<String, xyz.labmem.compose.nativeui.inspection.NativeInspectionValue> = { emptyMap() },
    content: @Composable NativeFixedCustomizationScope<P, S>.(Modifier) -> Unit,
) {
    val dispatcher = remember { NativePartInteractionDispatcher(rootPart) }
    val hoveredParts = remember { mutableStateMapOf<P, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    SideEffect {
        dispatcher.enabled = enabled
        dispatcher.resolveInteractions = resolveInteractions
    }
    val rootState = stateFactory(
        rootPart,
        hoveredParts[rootPart] == true,
        dispatcher.pressedPart == rootPart,
    )
    val scope = NativeFixedCustomizationScope(
        component = component,
        dispatcher = dispatcher,
        hoveredParts = hoveredParts,
        enabled = enabled,
        stateFactory = stateFactory,
        commonState = commonState,
        resolveStyle = resolveStyle,
        partName = partName,
    )
    NativeComponentInspection(
        component = component,
        modifier = modifier.then(resolveStyle(rootPart, rootState) ?: Modifier),
        state = commonState(rootState),
        properties = properties(rootState),
    ) { inspectedModifier ->
        scope.content(
            inspectedModifier.then(
                if (enabled) {
                    Modifier
                        .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                        .nativeFixedInteractionTarget(
                            part = rootPart,
                            dispatcher = dispatcher,
                            hovered = hoveredParts[rootPart] == true,
                            onHoverChange = { hoveredParts[rootPart] = it },
                        )
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClickUnless(emptySet())
                        }
                } else Modifier,
            ),
        )
    }
}

@Composable
internal fun <S> NativeSingleRootCustomization(
    component: String,
    modifier: Modifier,
    enabled: Boolean,
    interactions: NativeInteractions?,
    stateFactory: (hovered: Boolean, pressed: Boolean) -> S,
    commonState: (S) -> NativePartState,
    style: @Composable (S) -> Modifier?,
    properties: (S) -> Map<String, xyz.labmem.compose.nativeui.inspection.NativeInspectionValue> = { emptyMap() },
    content: @Composable (Modifier) -> Unit,
) {
    val dispatcher = remember { NativePartInteractionDispatcher(NativeSingleRootPart.Root) }
    var hovered by remember { mutableStateOf(false) }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    SideEffect {
        dispatcher.enabled = enabled
        dispatcher.resolveInteractions = { interactions }
    }
    val state = stateFactory(hovered, dispatcher.pressedPart == NativeSingleRootPart.Root)
    NativeComponentInspection(
        component = component,
        modifier = modifier.then(style(state) ?: Modifier),
        state = commonState(state),
        properties = properties(state),
    ) { inspectedModifier ->
        content(
            inspectedModifier.then(
                if (enabled) {
                    Modifier
                        .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                        .nativeFixedInteractionTarget(
                            part = NativeSingleRootPart.Root,
                            dispatcher = dispatcher,
                            hovered = hovered,
                            onHoverChange = { hovered = it },
                        )
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClickUnless(emptySet())
                        }
                } else {
                    Modifier
                },
            ),
        )
    }
}

package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import xyz.labmem.compose.nativeui.inspection.*

@Composable
internal fun NativeComponentInspection(
    component: String,
    modifier: Modifier,
    part: String = "root",
    stableKey: Any? = null,
    state: NativePartState,
    properties: Map<String, NativeInspectionValue> = emptyMap(),
    content: @Composable (Modifier) -> Unit,
) {
    NativeInspectableNode(
        component = component,
        modifier = modifier,
        part = part,
        stableKey = nativeInspectionStableKey(stableKey),
        state = state,
        properties = properties,
        content = content,
    )
}

internal fun Modifier.nativePartInspection(
    component: String,
    part: String,
    stableKey: Any? = null,
    state: NativePartState? = null,
    properties: Map<String, NativeInspectionValue> = emptyMap(),
): Modifier = nativeInspectable(
    name = component,
    key = nativeInspectionStableKey(stableKey),
    part = part,
    state = state,
    properties = properties,
)

@Composable
internal fun nativeInspectionEnabled(): Boolean = LocalNativeInspectionSink.current.enabled

internal fun nativeInspectionProperties(
    vararg values: Pair<String, NativeInspectionValue?>,
): Map<String, NativeInspectionValue> = buildMap {
    values.forEach { (name, value) ->
        if (value != null) put(name, value)
    }
}

internal fun nativeInspectionBoolean(value: Boolean): NativeInspectionValue =
    NativeInspectionValue.BooleanValue(value)

internal fun nativeInspectionNumber(value: Number, unit: String? = null): NativeInspectionValue =
    NativeInspectionValue.NumberValue(value.toDouble(), unit)

internal fun nativeInspectionChoice(value: Enum<*>): NativeInspectionValue =
    NativeInspectionValue.Choice(value.name)

internal fun nativeInspectionChoice(value: String): NativeInspectionValue =
    NativeInspectionValue.Choice(value)

internal fun nativeInspectionPartName(value: Enum<*>): String =
    value.name.replaceFirstChar { it.lowercase() }

internal fun nativeInspectionCompositeKey(vararg values: Any?): String? {
    val presentValues = values.filterNotNull()
    if (presentValues.isEmpty()) return null
    val safeValues = presentValues.map { value ->
        nativeInspectionStableKey(value) ?: return null
    }
    return safeValues.joinToString(":")
}

internal val NativeInspectionRedacted: NativeInspectionValue = NativeInspectionValue.Redacted

@Composable
internal fun NativeIndependentInspectionRoot(
    kind: String,
    content: @Composable () -> Unit,
) {
    val sink = LocalNativeInspectionSink.current
    val parent = LocalNativeInspectionContext.current
    val rootId = if (sink.enabled && parent != null) {
        remember(sink, parent.rootId, kind) {
            sink.allocateRootId(parentRootId = parent.rootId, kind = kind)
        }
    } else {
        null
    }
    if (rootId == null) {
        content()
    } else {
        NativeInspectionRoot(rootId = rootId, content = content)
    }
}

@Composable
internal fun <P : Any> Modifier.nativeFixedPart(
    component: String,
    partName: String,
    part: P,
    dispatcher: NativePartInteractionDispatcher<P>,
    state: NativePartState,
    hovered: Boolean,
    onHoverChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    stableKey: Any? = null,
    properties: Map<String, NativeInspectionValue> = emptyMap(),
): Modifier = nativeTrackedPartModifier(
    modifier = nativePartInspection(
        component = component,
        part = partName,
        stableKey = stableKey,
        state = state,
        properties = properties,
    ),
    dispatcher = dispatcher,
    part = part,
    enabled = enabled,
    hovered = hovered,
    onHoverChange = onHoverChange,
)

@Composable
internal fun <P : Any> Modifier.nativeFixedInteractionTarget(
    part: P,
    dispatcher: NativePartInteractionDispatcher<P>,
    hovered: Boolean,
    onHoverChange: (Boolean) -> Unit,
): Modifier = nativeTrackedPartModifier(
    modifier = this,
    dispatcher = dispatcher,
    part = part,
    enabled = true,
    hovered = hovered,
    onHoverChange = onHoverChange,
)

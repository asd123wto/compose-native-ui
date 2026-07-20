package xyz.labmem.compose.nativeui.inspection

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import xyz.labmem.compose.nativeui.components.NativePartState
import kotlin.time.Clock

/** Controlled property values accepted by NativeUI inspection nodes. */
@Immutable
sealed interface NativeInspectionValue {
    @Immutable
    data class Text(val value: String) : NativeInspectionValue

    @Immutable
    data class BooleanValue(val value: Boolean) : NativeInspectionValue

    @Immutable
    data class NumberValue(
        val value: Double,
        val unit: String? = null,
    ) : NativeInspectionValue

    @Immutable
    data class Choice(val value: String) : NativeInspectionValue

    /** Explicit marker for values that must not be collected, such as input text. */
    data object Redacted : NativeInspectionValue
}

/** Accuracy label for optional composition statistics supplied by debug tooling. */
enum class NativeCompositionMetricAccuracy {
    LibraryInstrumentation,
}

/**
 * Optional library-level counters. These values cannot explain state sources,
 * compiler skip reasons, slot tables, or arbitrary Compose modifier nodes.
 */
@Immutable
data class NativeCompositionStats(
    val compositionPasses: Long,
    val estimatedRecompositionPasses: Long,
    val passesPerSecond: Double,
    val passesPerSecondFiveSecondAverage: Double,
    val layoutPasses: Long,
    val drawPasses: Long,
    val mountCount: Long,
    val disposeCount: Long,
    val firstComposedAtMillis: Long?,
    val lastComposedAtMillis: Long?,
    val accuracy: NativeCompositionMetricAccuracy = NativeCompositionMetricAccuracy.LibraryInstrumentation,
)

/** Immutable snapshot published to an inspection registry. */
@Immutable
data class NativeInspectionNode(
    val id: String,
    val rootId: String,
    val parentId: String?,
    val component: String,
    val part: String? = null,
    val stableKey: String? = null,
    val boundsInWindow: Rect? = null,
    val state: NativePartState? = null,
    val properties: Map<String, NativeInspectionValue> = emptyMap(),
    val composition: NativeCompositionStats? = null,
)

/** Registration owned by one composed inspection node. */
interface NativeInspectionRegistration {
    val nodeId: String
    val rootId: String
    val parentId: String?

    fun attach(node: NativeInspectionNode)
    fun update(node: NativeInspectionNode)

    /** Records one successfully applied library composition pass without publishing Compose state. */
    fun recordComposition(timestampMillis: Long) = Unit

    /** Records one layout callback without publishing Compose state. */
    fun recordLayout() = Unit

    /** Records one draw pass without publishing Compose state. */
    fun recordDraw() = Unit

    fun unregister()
}

/** Minimal protocol implemented by the optional `nativeui-debug` artifact. */
@Stable
interface NativeInspectionSink {
    val enabled: Boolean

    /** Allocates a unique id for an independent window or popup inspection root. */
    fun allocateRootId(
        parentRootId: String,
        kind: String,
    ): String = "$parentRootId:$kind"

    /** Allocates a detached registration; allocation must not publish a node. */
    fun createRegistration(
        rootId: String,
        parentId: String?,
    ): NativeInspectionRegistration
}

private object NativeNoOpInspectionRegistration : NativeInspectionRegistration {
    override val nodeId: String = ""
    override val rootId: String = ""
    override val parentId: String? = null

    override fun attach(node: NativeInspectionNode) = Unit
    override fun update(node: NativeInspectionNode) = Unit
    override fun unregister() = Unit
}

/** Default sink used when debug inspection is absent or disabled. */
data object NativeNoOpInspectionSink : NativeInspectionSink {
    override val enabled: Boolean = false

    override fun createRegistration(
        rootId: String,
        parentId: String?,
    ): NativeInspectionRegistration = NativeNoOpInspectionRegistration
}

/** Current inspection root and nearest registered parent. */
@Immutable
data class NativeInspectionContext(
    val rootId: String,
    val parentId: String? = null,
)

val LocalNativeInspectionSink = staticCompositionLocalOf<NativeInspectionSink> {
    NativeNoOpInspectionSink
}

val LocalNativeInspectionContext = staticCompositionLocalOf<NativeInspectionContext?> { null }

/**
 * Starts an independent inspection root while retaining the active sink.
 * Windows and popup layers use this to keep window-relative geometry isolated.
 */
@Composable
fun NativeInspectionRoot(
    rootId: String,
    content: @Composable () -> Unit,
) {
    val sink = LocalNativeInspectionSink.current
    if (!sink.enabled) {
        content()
        return
    }
    CompositionLocalProvider(
        LocalNativeInspectionContext provides NativeInspectionContext(rootId = rootId),
        content = content,
    )
}

/** Returns a stable inspection key only for controlled scalar identities. */
internal fun nativeInspectionStableKey(value: Any?): String? = when (value) {
    null -> null
    is String -> value
    is Byte, is Short, is Int, is Long, is Float, is Double, is Boolean, is Char -> value.toString()
    is Enum<*> -> value.name
    else -> null
}

private class NativeInspectionNodeSnapshot(
    var boundsInWindow: Rect? = null,
)

private fun inspectionNode(
    registration: NativeInspectionRegistration,
    component: String,
    part: String?,
    stableKey: String?,
    boundsInWindow: Rect?,
    state: NativePartState?,
    properties: Map<String, NativeInspectionValue>,
    composition: NativeCompositionStats?,
): NativeInspectionNode = NativeInspectionNode(
    id = registration.nodeId,
    rootId = registration.rootId,
    parentId = registration.parentId,
    component = component,
    part = part,
    stableKey = stableKey,
    boundsInWindow = boundsInWindow,
    state = state,
    properties = properties,
    composition = composition,
)

/**
 * Explicitly registers ordinary Compose content with the active NativeUI
 * inspection host. With inspection disabled this returns the receiver unchanged.
 */
fun Modifier.nativeInspectable(
    name: String,
    key: String? = null,
    part: String? = null,
    state: NativePartState? = null,
    properties: Map<String, NativeInspectionValue> = emptyMap(),
    composition: NativeCompositionStats? = null,
): Modifier = composed {
    val sink = LocalNativeInspectionSink.current
    val context = LocalNativeInspectionContext.current
    if (!sink.enabled || context == null) {
        this
    } else {
        val registration = remember(sink, context.rootId, context.parentId) {
            sink.createRegistration(context.rootId, context.parentId)
        }
        val geometry = remember(registration) { NativeInspectionNodeSnapshot() }
        val currentNode = rememberUpdatedState {
            inspectionNode(
                registration = registration,
                component = name,
                part = part,
                stableKey = key,
                boundsInWindow = geometry.boundsInWindow,
                state = state,
                properties = properties,
                composition = composition,
            )
        }
        DisposableEffect(registration) {
            registration.attach(currentNode.value())
            onDispose { registration.unregister() }
        }
        SideEffect {
            registration.recordComposition(Clock.System.now().toEpochMilliseconds())
            registration.update(currentNode.value())
        }
        this
            .onGloballyPositioned { coordinates ->
                registration.recordLayout()
                geometry.boundsInWindow = coordinates.boundsInWindow()
                registration.update(currentNode.value())
            }
            .drawWithContent {
                registration.recordDraw()
                drawContent()
            }
    }
}

/**
 * Registration wrapper for NativeUI components. The supplied modifier must be
 * attached to the component's real root; no extra layout node is introduced.
 */
@Composable
fun NativeInspectableNode(
    component: String,
    modifier: Modifier = Modifier,
    part: String? = null,
    stableKey: String? = null,
    state: NativePartState? = null,
    properties: Map<String, NativeInspectionValue> = emptyMap(),
    composition: NativeCompositionStats? = null,
    content: @Composable (Modifier) -> Unit,
) {
    val sink = LocalNativeInspectionSink.current
    val context = LocalNativeInspectionContext.current
    if (!sink.enabled || context == null) {
        content(modifier)
        return
    }

    val registration = remember(sink, context.rootId, context.parentId) {
        sink.createRegistration(context.rootId, context.parentId)
    }
    val geometry = remember(registration) { NativeInspectionNodeSnapshot() }
    val currentNode = rememberUpdatedState {
        inspectionNode(
            registration = registration,
            component = component,
            part = part,
            stableKey = stableKey,
            boundsInWindow = geometry.boundsInWindow,
            state = state,
            properties = properties,
            composition = composition,
        )
    }
    DisposableEffect(registration) {
        registration.attach(currentNode.value())
        onDispose { registration.unregister() }
    }
    SideEffect {
        registration.recordComposition(Clock.System.now().toEpochMilliseconds())
        registration.update(currentNode.value())
    }

    val inspectionModifier = modifier
        .onGloballyPositioned { coordinates ->
            registration.recordLayout()
            geometry.boundsInWindow = coordinates.boundsInWindow()
            registration.update(currentNode.value())
        }
        .drawWithContent {
            registration.recordDraw()
            drawContent()
        }
    CompositionLocalProvider(
        LocalNativeInspectionContext provides context.copy(parentId = registration.nodeId),
    ) {
        content(inspectionModifier)
    }
}

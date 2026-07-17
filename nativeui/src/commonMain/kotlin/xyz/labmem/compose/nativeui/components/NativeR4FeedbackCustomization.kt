package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

enum class NativeAlertPart { Root, Icon, Header, Content, Close }

@Stable
data class NativeAlertPartState(
    val part: NativeAlertPart,
    val state: NativePartState,
    val type: NativeAlertType,
    val bordered: Boolean,
    val closable: Boolean,
) {
    val enabled get() = state.enabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeAlertPartStyle {
    @Composable fun resolve(state: NativeAlertPartState): Modifier
}

@Immutable
data class NativeAlertStyle(
    val root: NativeAlertPartStyle? = null,
    val icon: NativeAlertPartStyle? = null,
    val header: NativeAlertPartStyle? = null,
    val content: NativeAlertPartStyle? = null,
    val close: NativeAlertPartStyle? = null,
)

@Immutable
data class NativeAlertInteractions(
    val root: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val close: NativeInteractions? = null,
)

internal fun NativeAlertStyle.resolve(part: NativeAlertPart): NativeAlertPartStyle? = when (part) {
    NativeAlertPart.Root -> root
    NativeAlertPart.Icon -> icon
    NativeAlertPart.Header -> header
    NativeAlertPart.Content -> content
    NativeAlertPart.Close -> close
}

internal fun NativeAlertInteractions.resolve(part: NativeAlertPart): NativeInteractions? = when (part) {
    NativeAlertPart.Root -> root
    NativeAlertPart.Icon -> icon
    NativeAlertPart.Header -> header
    NativeAlertPart.Content -> content
    NativeAlertPart.Close -> close
}

internal fun nativeAlertPartState(
    part: NativeAlertPart,
    type: NativeAlertType,
    bordered: Boolean,
    closable: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeAlertPartState = NativeAlertPartState(
    part = part,
    state = NativePartState(hovered = hovered, pressed = pressed),
    type = type,
    bordered = bordered,
    closable = closable,
)

enum class NativeDialogPart {
    Root, Mask, Panel, Icon, Header, Content, Action, PositiveButton, NegativeButton, Close
}

@Stable
data class NativeDialogPartState(
    val part: NativeDialogPart,
    val state: NativePartState,
    val type: NativeDialogType,
    val mode: NativeDialogMode,
    val loading: Boolean,
    val closable: Boolean,
) {
    val enabled get() = state.enabled
    val disabled get() = state.disabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val expanded get() = state.expanded
}

@Stable
fun interface NativeDialogPartStyle {
    @Composable fun resolve(state: NativeDialogPartState): Modifier
}

@Immutable
data class NativeDialogStyle(
    val root: NativeDialogPartStyle? = null,
    val mask: NativeDialogPartStyle? = null,
    val panel: NativeDialogPartStyle? = null,
    val icon: NativeDialogPartStyle? = null,
    val header: NativeDialogPartStyle? = null,
    val content: NativeDialogPartStyle? = null,
    val action: NativeDialogPartStyle? = null,
    val positiveButton: NativeDialogPartStyle? = null,
    val negativeButton: NativeDialogPartStyle? = null,
    val close: NativeDialogPartStyle? = null,
)

@Immutable
data class NativeDialogInteractions(
    val root: NativeInteractions? = null,
    val mask: NativeInteractions? = null,
    val panel: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val action: NativeInteractions? = null,
    val positiveButton: NativeInteractions? = null,
    val negativeButton: NativeInteractions? = null,
    val close: NativeInteractions? = null,
)

internal fun NativeDialogStyle.resolve(part: NativeDialogPart): NativeDialogPartStyle? = when (part) {
    NativeDialogPart.Root -> root
    NativeDialogPart.Mask -> mask
    NativeDialogPart.Panel -> panel
    NativeDialogPart.Icon -> icon
    NativeDialogPart.Header -> header
    NativeDialogPart.Content -> content
    NativeDialogPart.Action -> action
    NativeDialogPart.PositiveButton -> positiveButton
    NativeDialogPart.NegativeButton -> negativeButton
    NativeDialogPart.Close -> close
}

internal fun NativeDialogInteractions.resolve(part: NativeDialogPart): NativeInteractions? = when (part) {
    NativeDialogPart.Root -> root
    NativeDialogPart.Mask -> mask
    NativeDialogPart.Panel -> panel
    NativeDialogPart.Icon -> icon
    NativeDialogPart.Header -> header
    NativeDialogPart.Content -> content
    NativeDialogPart.Action -> action
    NativeDialogPart.PositiveButton -> positiveButton
    NativeDialogPart.NegativeButton -> negativeButton
    NativeDialogPart.Close -> close
}

internal fun nativeDialogPartState(
    part: NativeDialogPart,
    type: NativeDialogType,
    mode: NativeDialogMode,
    loading: Boolean,
    closable: Boolean,
    visible: Boolean,
    disabled: Boolean = false,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeDialogPartState = NativeDialogPartState(
    part = part,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        loading = loading,
        hovered = hovered,
        pressed = pressed,
        expanded = visible,
    ),
    type = type,
    mode = mode,
    loading = loading,
    closable = closable,
)

enum class NativeDrawerPart { Root, Mask, Panel, Header, Content, Footer, Close, Resizer }

@Stable
data class NativeDrawerPartState(
    val part: NativeDrawerPart,
    val state: NativePartState,
    val placement: NativeDrawerPlacement,
    val resizable: Boolean,
    val dragging: Boolean = false,
) {
    val enabled get() = state.enabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val expanded get() = state.expanded
}

@Stable
fun interface NativeDrawerPartStyle {
    @Composable fun resolve(state: NativeDrawerPartState): Modifier
}

@Immutable
data class NativeDrawerStyle(
    val root: NativeDrawerPartStyle? = null,
    val mask: NativeDrawerPartStyle? = null,
    val panel: NativeDrawerPartStyle? = null,
    val header: NativeDrawerPartStyle? = null,
    val content: NativeDrawerPartStyle? = null,
    val footer: NativeDrawerPartStyle? = null,
    val close: NativeDrawerPartStyle? = null,
    val resizer: NativeDrawerPartStyle? = null,
)

@Immutable
data class NativeDrawerInteractions(
    val root: NativeInteractions? = null,
    val mask: NativeInteractions? = null,
    val panel: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val footer: NativeInteractions? = null,
    val close: NativeInteractions? = null,
    val resizer: NativeInteractions? = null,
)

internal fun NativeDrawerStyle.resolve(part: NativeDrawerPart): NativeDrawerPartStyle? = when (part) {
    NativeDrawerPart.Root -> root
    NativeDrawerPart.Mask -> mask
    NativeDrawerPart.Panel -> panel
    NativeDrawerPart.Header -> header
    NativeDrawerPart.Content -> content
    NativeDrawerPart.Footer -> footer
    NativeDrawerPart.Close -> close
    NativeDrawerPart.Resizer -> resizer
}

internal fun NativeDrawerInteractions.resolve(part: NativeDrawerPart): NativeInteractions? = when (part) {
    NativeDrawerPart.Root -> root
    NativeDrawerPart.Mask -> mask
    NativeDrawerPart.Panel -> panel
    NativeDrawerPart.Header -> header
    NativeDrawerPart.Content -> content
    NativeDrawerPart.Footer -> footer
    NativeDrawerPart.Close -> close
    NativeDrawerPart.Resizer -> resizer
}

internal fun nativeDrawerPartState(
    part: NativeDrawerPart,
    placement: NativeDrawerPlacement,
    visible: Boolean,
    resizable: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    dragging: Boolean = false,
): NativeDrawerPartState = NativeDrawerPartState(
    part = part,
    state = NativePartState(hovered = hovered, pressed = pressed, expanded = visible),
    placement = placement,
    resizable = resizable,
    dragging = dragging,
)

enum class NativeMessagePart { Root, Icon, Header, Content, Timestamp, Close }

@Stable
data class NativeMessagePartScope(val part: NativeMessagePart, val messageId: Long? = null)

@Stable
data class NativeMessagePartState(
    val scope: NativeMessagePartScope,
    val state: NativePartState,
    val type: NativeMessageType,
    val placement: NativeMessagePlacement,
    val closable: Boolean,
) {
    val part get() = scope.part
    val messageId get() = scope.messageId
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val expanded get() = state.expanded
}

@Stable
fun interface NativeMessagePartStyle {
    @Composable fun resolve(state: NativeMessagePartState): Modifier
}

@Stable
fun interface NativeMessagePartInteractions {
    fun resolve(scope: NativeMessagePartScope): NativeInteractions?
}

@Immutable
data class NativeMessageStyle(
    val root: NativeMessagePartStyle? = null,
    val icon: NativeMessagePartStyle? = null,
    val header: NativeMessagePartStyle? = null,
    val content: NativeMessagePartStyle? = null,
    val timestamp: NativeMessagePartStyle? = null,
    val close: NativeMessagePartStyle? = null,
)

@Immutable
data class NativeMessageInteractions(
    val root: NativeMessagePartInteractions? = null,
    val icon: NativeMessagePartInteractions? = null,
    val header: NativeMessagePartInteractions? = null,
    val content: NativeMessagePartInteractions? = null,
    val timestamp: NativeMessagePartInteractions? = null,
    val close: NativeMessagePartInteractions? = null,
)

internal fun NativeMessageStyle.resolve(part: NativeMessagePart): NativeMessagePartStyle? = when (part) {
    NativeMessagePart.Root -> root
    NativeMessagePart.Icon -> icon
    NativeMessagePart.Header -> header
    NativeMessagePart.Content -> content
    NativeMessagePart.Timestamp -> timestamp
    NativeMessagePart.Close -> close
}

internal fun NativeMessageInteractions.resolve(scope: NativeMessagePartScope): NativeInteractions? = when (scope.part) {
    NativeMessagePart.Root -> root?.resolve(scope)
    NativeMessagePart.Icon -> icon?.resolve(scope)
    NativeMessagePart.Header -> header?.resolve(scope)
    NativeMessagePart.Content -> content?.resolve(scope)
    NativeMessagePart.Timestamp -> timestamp?.resolve(scope)
    NativeMessagePart.Close -> close?.resolve(scope)
}

internal fun nativeMessagePartState(
    scope: NativeMessagePartScope,
    type: NativeMessageType,
    placement: NativeMessagePlacement,
    closable: Boolean,
    visible: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeMessagePartState = NativeMessagePartState(
    scope = scope,
    state = NativePartState(hovered = hovered, pressed = pressed, expanded = visible),
    type = type,
    placement = placement,
    closable = closable,
)

enum class NativeModalPart { Root, Mask, Panel, Header, Content, Footer, Action, Close, PositiveButton, NegativeButton }

@Stable
data class NativeModalPartScope(val part: NativeModalPart, val modalId: Long? = null)

@Stable
data class NativeModalPartState(
    val scope: NativeModalPartScope,
    val state: NativePartState,
    val preset: NativeModalPreset,
    val draggable: Boolean,
    val closable: Boolean,
) {
    val part get() = scope.part
    val modalId get() = scope.modalId
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val expanded get() = state.expanded
}

@Stable
fun interface NativeModalPartStyle {
    @Composable fun resolve(state: NativeModalPartState): Modifier
}

@Stable
fun interface NativeModalPartInteractions {
    fun resolve(scope: NativeModalPartScope): NativeInteractions?
}

@Immutable
data class NativeModalStyle(
    val root: NativeModalPartStyle? = null,
    val mask: NativeModalPartStyle? = null,
    val panel: NativeModalPartStyle? = null,
    val header: NativeModalPartStyle? = null,
    val content: NativeModalPartStyle? = null,
    val footer: NativeModalPartStyle? = null,
    val action: NativeModalPartStyle? = null,
    val close: NativeModalPartStyle? = null,
    val positiveButton: NativeModalPartStyle? = null,
    val negativeButton: NativeModalPartStyle? = null,
)

@Immutable
data class NativeModalInteractions(
    val root: NativeModalPartInteractions? = null,
    val mask: NativeModalPartInteractions? = null,
    val panel: NativeModalPartInteractions? = null,
    val header: NativeModalPartInteractions? = null,
    val content: NativeModalPartInteractions? = null,
    val footer: NativeModalPartInteractions? = null,
    val action: NativeModalPartInteractions? = null,
    val close: NativeModalPartInteractions? = null,
    val positiveButton: NativeModalPartInteractions? = null,
    val negativeButton: NativeModalPartInteractions? = null,
)

internal fun NativeModalStyle.resolve(part: NativeModalPart): NativeModalPartStyle? = when (part) {
    NativeModalPart.Root -> root
    NativeModalPart.Mask -> mask
    NativeModalPart.Panel -> panel
    NativeModalPart.Header -> header
    NativeModalPart.Content -> content
    NativeModalPart.Footer -> footer
    NativeModalPart.Action -> action
    NativeModalPart.Close -> close
    NativeModalPart.PositiveButton -> positiveButton
    NativeModalPart.NegativeButton -> negativeButton
}

internal fun NativeModalInteractions.resolve(scope: NativeModalPartScope): NativeInteractions? = when (scope.part) {
    NativeModalPart.Root -> root?.resolve(scope)
    NativeModalPart.Mask -> mask?.resolve(scope)
    NativeModalPart.Panel -> panel?.resolve(scope)
    NativeModalPart.Header -> header?.resolve(scope)
    NativeModalPart.Content -> content?.resolve(scope)
    NativeModalPart.Footer -> footer?.resolve(scope)
    NativeModalPart.Action -> action?.resolve(scope)
    NativeModalPart.Close -> close?.resolve(scope)
    NativeModalPart.PositiveButton -> positiveButton?.resolve(scope)
    NativeModalPart.NegativeButton -> negativeButton?.resolve(scope)
}

internal fun nativeModalPartState(
    scope: NativeModalPartScope,
    preset: NativeModalPreset,
    draggable: Boolean,
    closable: Boolean,
    visible: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeModalPartState = NativeModalPartState(
    scope = scope,
    state = NativePartState(hovered = hovered, pressed = pressed, expanded = visible),
    preset = preset,
    draggable = draggable,
    closable = closable,
)

enum class NativeNotificationPart { Root, Avatar, Header, Description, Content, Meta, Action, Close }

@Stable
data class NativeNotificationPartScope(val part: NativeNotificationPart, val notificationId: Long? = null)

@Stable
data class NativeNotificationPartState(
    val scope: NativeNotificationPartScope,
    val state: NativePartState,
    val type: NativeNotificationType,
    val placement: NativeNotificationPlacement,
    val closable: Boolean,
) {
    val part get() = scope.part
    val notificationId get() = scope.notificationId
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val expanded get() = state.expanded
}

@Stable
fun interface NativeNotificationPartStyle {
    @Composable fun resolve(state: NativeNotificationPartState): Modifier
}

@Stable
fun interface NativeNotificationPartInteractions {
    fun resolve(scope: NativeNotificationPartScope): NativeInteractions?
}

@Immutable
data class NativeNotificationStyle(
    val root: NativeNotificationPartStyle? = null,
    val avatar: NativeNotificationPartStyle? = null,
    val header: NativeNotificationPartStyle? = null,
    val description: NativeNotificationPartStyle? = null,
    val content: NativeNotificationPartStyle? = null,
    val meta: NativeNotificationPartStyle? = null,
    val action: NativeNotificationPartStyle? = null,
    val close: NativeNotificationPartStyle? = null,
)

@Immutable
data class NativeNotificationInteractions(
    val root: NativeNotificationPartInteractions? = null,
    val avatar: NativeNotificationPartInteractions? = null,
    val header: NativeNotificationPartInteractions? = null,
    val description: NativeNotificationPartInteractions? = null,
    val content: NativeNotificationPartInteractions? = null,
    val meta: NativeNotificationPartInteractions? = null,
    val action: NativeNotificationPartInteractions? = null,
    val close: NativeNotificationPartInteractions? = null,
)

internal fun NativeNotificationStyle.resolve(part: NativeNotificationPart): NativeNotificationPartStyle? = when (part) {
    NativeNotificationPart.Root -> root
    NativeNotificationPart.Avatar -> avatar
    NativeNotificationPart.Header -> header
    NativeNotificationPart.Description -> description
    NativeNotificationPart.Content -> content
    NativeNotificationPart.Meta -> meta
    NativeNotificationPart.Action -> action
    NativeNotificationPart.Close -> close
}

internal fun NativeNotificationInteractions.resolve(scope: NativeNotificationPartScope): NativeInteractions? = when (scope.part) {
    NativeNotificationPart.Root -> root?.resolve(scope)
    NativeNotificationPart.Avatar -> avatar?.resolve(scope)
    NativeNotificationPart.Header -> header?.resolve(scope)
    NativeNotificationPart.Description -> description?.resolve(scope)
    NativeNotificationPart.Content -> content?.resolve(scope)
    NativeNotificationPart.Meta -> meta?.resolve(scope)
    NativeNotificationPart.Action -> action?.resolve(scope)
    NativeNotificationPart.Close -> close?.resolve(scope)
}

internal fun nativeNotificationPartState(
    scope: NativeNotificationPartScope,
    type: NativeNotificationType,
    placement: NativeNotificationPlacement,
    closable: Boolean,
    visible: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeNotificationPartState = NativeNotificationPartState(
    scope = scope,
    state = NativePartState(hovered = hovered, pressed = pressed, expanded = visible),
    type = type,
    placement = placement,
    closable = closable,
)

enum class NativeLoadingBarPart { Root, Bar }

@Stable
data class NativeLoadingBarPartState(
    val part: NativeLoadingBarPart,
    val state: NativePartState,
    val status: NativeLoadingBarStatus,
    val progress: Float,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val expanded get() = state.expanded
}

@Stable
fun interface NativeLoadingBarPartStyle {
    @Composable fun resolve(state: NativeLoadingBarPartState): Modifier
}

@Immutable
data class NativeLoadingBarInteractions(
    val root: NativeInteractions? = null,
    val bar: NativeInteractions? = null,
)

internal fun NativeLoadingBarInteractions.resolve(part: NativeLoadingBarPart): NativeInteractions? = when (part) {
    NativeLoadingBarPart.Root -> root
    NativeLoadingBarPart.Bar -> bar
}

internal fun nativeLoadingBarPartState(
    part: NativeLoadingBarPart,
    status: NativeLoadingBarStatus,
    progress: Float,
    visible: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeLoadingBarPartState = NativeLoadingBarPartState(
    part = part,
    state = NativePartState(hovered = hovered, pressed = pressed, expanded = visible, loading = visible),
    status = status,
    progress = progress,
)

enum class NativeSpinPart { Root, Content, Overlay, Indicator, Description }

@Stable
data class NativeSpinPartState(
    val part: NativeSpinPart,
    val state: NativePartState,
    val hasContent: Boolean,
    val delayed: Boolean,
) {
    val loading get() = state.loading
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeSpinPartStyle {
    @Composable fun resolve(state: NativeSpinPartState): Modifier
}

@Immutable
data class NativeSpinStyle(
    val root: NativeSpinPartStyle? = null,
    val content: NativeSpinPartStyle? = null,
    val overlay: NativeSpinPartStyle? = null,
    val indicator: NativeSpinPartStyle? = null,
    val description: NativeSpinPartStyle? = null,
)

@Immutable
data class NativeSpinInteractions(
    val root: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val overlay: NativeInteractions? = null,
    val indicator: NativeInteractions? = null,
    val description: NativeInteractions? = null,
)

internal fun NativeSpinStyle.resolve(part: NativeSpinPart): NativeSpinPartStyle? = when (part) {
    NativeSpinPart.Root -> root
    NativeSpinPart.Content -> content
    NativeSpinPart.Overlay -> overlay
    NativeSpinPart.Indicator -> indicator
    NativeSpinPart.Description -> description
}

internal fun NativeSpinInteractions.resolve(part: NativeSpinPart): NativeInteractions? = when (part) {
    NativeSpinPart.Root -> root
    NativeSpinPart.Content -> content
    NativeSpinPart.Overlay -> overlay
    NativeSpinPart.Indicator -> indicator
    NativeSpinPart.Description -> description
}

internal fun nativeSpinPartState(
    part: NativeSpinPart,
    loading: Boolean,
    hasContent: Boolean,
    delayed: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeSpinPartState = NativeSpinPartState(
    part = part,
    state = NativePartState(loading = loading, hovered = hovered, pressed = pressed),
    hasContent = hasContent,
    delayed = delayed,
)

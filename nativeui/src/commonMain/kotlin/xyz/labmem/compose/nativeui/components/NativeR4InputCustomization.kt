package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus

enum class NativeDynamicInputPart { Root, CreateButton, Item, Content, Action, Remove, Add, MoveUp, MoveDown }

@Stable
data class NativeDynamicInputPartScope(
    val part: NativeDynamicInputPart,
    val rowKey: String? = null,
    val index: Int? = null,
)

@Stable
data class NativeDynamicInputPartState(
    val scope: NativeDynamicInputPartScope,
    val state: NativePartState,
    val insertionDisabled: Boolean = false,
    val removeDisabled: Boolean = false,
) {
    val part get() = scope.part
    val rowKey get() = scope.rowKey
    val index get() = scope.index
    val enabled get() = state.enabled
    val disabled get() = state.disabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val focused get() = state.focused
}

@Stable
fun interface NativeDynamicInputPartStyle {
    @Composable fun resolve(state: NativeDynamicInputPartState): Modifier
}

@Stable
fun interface NativeDynamicInputPartInteractions {
    fun resolve(scope: NativeDynamicInputPartScope): NativeInteractions?
}

@Immutable
data class NativeDynamicInputStyle(
    val root: NativeDynamicInputPartStyle? = null,
    val createButton: NativeDynamicInputPartStyle? = null,
    val item: NativeDynamicInputPartStyle? = null,
    val content: NativeDynamicInputPartStyle? = null,
    val action: NativeDynamicInputPartStyle? = null,
    val remove: NativeDynamicInputPartStyle? = null,
    val add: NativeDynamicInputPartStyle? = null,
    val moveUp: NativeDynamicInputPartStyle? = null,
    val moveDown: NativeDynamicInputPartStyle? = null,
)

@Immutable
data class NativeDynamicInputInteractions(
    val root: NativeInteractions? = null,
    val createButton: NativeInteractions? = null,
    val item: NativeDynamicInputPartInteractions? = null,
    val content: NativeDynamicInputPartInteractions? = null,
    val action: NativeDynamicInputPartInteractions? = null,
    val remove: NativeDynamicInputPartInteractions? = null,
    val add: NativeDynamicInputPartInteractions? = null,
    val moveUp: NativeDynamicInputPartInteractions? = null,
    val moveDown: NativeDynamicInputPartInteractions? = null,
)

internal fun NativeDynamicInputStyle.resolve(part: NativeDynamicInputPart): NativeDynamicInputPartStyle? = when (part) {
    NativeDynamicInputPart.Root -> root
    NativeDynamicInputPart.CreateButton -> createButton
    NativeDynamicInputPart.Item -> item
    NativeDynamicInputPart.Content -> content
    NativeDynamicInputPart.Action -> action
    NativeDynamicInputPart.Remove -> remove
    NativeDynamicInputPart.Add -> add
    NativeDynamicInputPart.MoveUp -> moveUp
    NativeDynamicInputPart.MoveDown -> moveDown
}

internal fun NativeDynamicInputInteractions.resolve(scope: NativeDynamicInputPartScope): NativeInteractions? = when (scope.part) {
    NativeDynamicInputPart.Root -> root
    NativeDynamicInputPart.CreateButton -> createButton
    NativeDynamicInputPart.Item -> item?.resolve(scope)
    NativeDynamicInputPart.Content -> content?.resolve(scope)
    NativeDynamicInputPart.Action -> action?.resolve(scope)
    NativeDynamicInputPart.Remove -> remove?.resolve(scope)
    NativeDynamicInputPart.Add -> add?.resolve(scope)
    NativeDynamicInputPart.MoveUp -> moveUp?.resolve(scope)
    NativeDynamicInputPart.MoveDown -> moveDown?.resolve(scope)
}

internal fun nativeDynamicInputPartState(
    scope: NativeDynamicInputPartScope,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    insertionDisabled: Boolean = false,
    removeDisabled: Boolean = false,
): NativeDynamicInputPartState = NativeDynamicInputPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
    ),
    insertionDisabled = insertionDisabled,
    removeDisabled = removeDisabled,
)

enum class NativeDynamicTagsPart { Root, Tag, Input, Trigger }

@Stable
data class NativeDynamicTagsPartScope(
    val part: NativeDynamicTagsPart,
    val index: Int? = null,
    val tagKey: String? = null,
)

@Stable
data class NativeDynamicTagsPartState(
    val scope: NativeDynamicTagsPartScope,
    val state: NativePartState,
    val active: Boolean = false,
    val maxReached: Boolean = false,
) {
    val part get() = scope.part
    val index get() = scope.index
    val tagKey get() = scope.tagKey
    val enabled get() = state.enabled
    val disabled get() = state.disabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val focused get() = state.focused
    val selected get() = state.selected
}

@Stable
fun interface NativeDynamicTagsPartStyle {
    @Composable fun resolve(state: NativeDynamicTagsPartState): Modifier
}

@Stable
fun interface NativeDynamicTagsPartInteractions {
    fun resolve(scope: NativeDynamicTagsPartScope): NativeInteractions?
}

@Immutable
data class NativeDynamicTagsStyle(
    val root: NativeDynamicTagsPartStyle? = null,
    val tag: NativeDynamicTagsPartStyle? = null,
    val input: NativeDynamicTagsPartStyle? = null,
    val trigger: NativeDynamicTagsPartStyle? = null,
)

@Immutable
data class NativeDynamicTagsInteractions(
    val root: NativeInteractions? = null,
    val tag: NativeDynamicTagsPartInteractions? = null,
    val input: NativeInteractions? = null,
    val trigger: NativeInteractions? = null,
)

internal fun NativeDynamicTagsStyle.resolve(part: NativeDynamicTagsPart): NativeDynamicTagsPartStyle? = when (part) {
    NativeDynamicTagsPart.Root -> root
    NativeDynamicTagsPart.Tag -> tag
    NativeDynamicTagsPart.Input -> input
    NativeDynamicTagsPart.Trigger -> trigger
}

internal fun NativeDynamicTagsInteractions.resolve(scope: NativeDynamicTagsPartScope): NativeInteractions? = when (scope.part) {
    NativeDynamicTagsPart.Root -> root
    NativeDynamicTagsPart.Tag -> tag?.resolve(scope)
    NativeDynamicTagsPart.Input -> input
    NativeDynamicTagsPart.Trigger -> trigger
}

internal fun nativeDynamicTagsPartState(
    scope: NativeDynamicTagsPartScope,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    active: Boolean = false,
    maxReached: Boolean = false,
): NativeDynamicTagsPartState = NativeDynamicTagsPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = selected,
    ),
    active = active,
    maxReached = maxReached,
)

enum class NativeFormPart { Root, Item, Label, Content, Feedback }

@Stable
class NativeFormItemIdentity internal constructor()

@Stable
data class NativeFormPartScope(
    val part: NativeFormPart,
    val path: String? = null,
    val itemIdentity: NativeFormItemIdentity? = null,
)

@Stable
data class NativeFormPartState(
    val scope: NativeFormPartScope,
    val state: NativePartState,
    val validationStatus: NativeFormValidationStatus? = null,
    val required: Boolean = false,
    val size: NativeSize = NativeSize.Medium,
) {
    val part get() = scope.part
    val path get() = scope.path
    val enabled get() = state.enabled
    val disabled get() = state.disabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val focused get() = state.focused
}

@Stable
fun interface NativeFormPartStyle {
    @Composable fun resolve(state: NativeFormPartState): Modifier
}

@Stable
fun interface NativeFormPartInteractions {
    fun resolve(scope: NativeFormPartScope): NativeInteractions?
}

@Immutable
data class NativeFormStyle(
    val root: NativeFormPartStyle? = null,
    val item: NativeFormPartStyle? = null,
    val label: NativeFormPartStyle? = null,
    val content: NativeFormPartStyle? = null,
    val feedback: NativeFormPartStyle? = null,
)

@Immutable
data class NativeFormInteractions(
    val root: NativeInteractions? = null,
    val item: NativeFormPartInteractions? = null,
    val label: NativeFormPartInteractions? = null,
    val content: NativeFormPartInteractions? = null,
    val feedback: NativeFormPartInteractions? = null,
)

internal fun NativeFormStyle.resolve(part: NativeFormPart): NativeFormPartStyle? = when (part) {
    NativeFormPart.Root -> root
    NativeFormPart.Item -> item
    NativeFormPart.Label -> label
    NativeFormPart.Content -> content
    NativeFormPart.Feedback -> feedback
}

internal fun NativeFormInteractions.resolve(scope: NativeFormPartScope): NativeInteractions? = when (scope.part) {
    NativeFormPart.Root -> root
    NativeFormPart.Item -> item?.resolve(scope)
    NativeFormPart.Label -> label?.resolve(scope)
    NativeFormPart.Content -> content?.resolve(scope)
    NativeFormPart.Feedback -> feedback?.resolve(scope)
}

internal fun NativeFormStyle.merge(override: NativeFormStyle): NativeFormStyle = NativeFormStyle(
    root = override.root ?: root,
    item = override.item ?: item,
    label = override.label ?: label,
    content = override.content ?: content,
    feedback = override.feedback ?: feedback,
)

internal fun NativeFormInteractions.merge(override: NativeFormInteractions): NativeFormInteractions =
    NativeFormInteractions(
        root = override.root ?: root,
        item = override.item ?: item,
        label = override.label ?: label,
        content = override.content ?: content,
        feedback = override.feedback ?: feedback,
    )

internal fun nativeFormPartState(
    scope: NativeFormPartScope,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    validationStatus: NativeFormValidationStatus? = null,
    required: Boolean = false,
    size: NativeSize = NativeSize.Medium,
): NativeFormPartState = NativeFormPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
    ),
    validationStatus = validationStatus,
    required = required,
    size = size,
)

enum class NativeInputNumberPart { Root, Input, Prefix, Suffix, Clear, Add, Minus }

@Stable
data class NativeInputNumberPartState(
    val part: NativeInputNumberPart,
    val state: NativePartState,
    val invalid: Boolean = false,
    val canStep: Boolean = false,
) {
    val enabled get() = state.enabled
    val disabled get() = state.disabled
    val loading get() = state.loading
    val readonly get() = state.readonly
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val focused get() = state.focused
}

@Stable
fun interface NativeInputNumberPartStyle {
    @Composable fun resolve(state: NativeInputNumberPartState): Modifier
}

@Immutable
data class NativeInputNumberStyle(
    val root: NativeInputNumberPartStyle? = null,
    val input: NativeInputNumberPartStyle? = null,
    val prefix: NativeInputNumberPartStyle? = null,
    val suffix: NativeInputNumberPartStyle? = null,
    val clear: NativeInputNumberPartStyle? = null,
    val add: NativeInputNumberPartStyle? = null,
    val minus: NativeInputNumberPartStyle? = null,
)

@Immutable
data class NativeInputNumberInteractions(
    val root: NativeInteractions? = null,
    val input: NativeInteractions? = null,
    val prefix: NativeInteractions? = null,
    val suffix: NativeInteractions? = null,
    val clear: NativeInteractions? = null,
    val add: NativeInteractions? = null,
    val minus: NativeInteractions? = null,
)

internal fun NativeInputNumberStyle.resolve(part: NativeInputNumberPart): NativeInputNumberPartStyle? = when (part) {
    NativeInputNumberPart.Root -> root
    NativeInputNumberPart.Input -> input
    NativeInputNumberPart.Prefix -> prefix
    NativeInputNumberPart.Suffix -> suffix
    NativeInputNumberPart.Clear -> clear
    NativeInputNumberPart.Add -> add
    NativeInputNumberPart.Minus -> minus
}

internal fun NativeInputNumberInteractions.resolve(part: NativeInputNumberPart): NativeInteractions? = when (part) {
    NativeInputNumberPart.Root -> root
    NativeInputNumberPart.Input -> input
    NativeInputNumberPart.Prefix -> prefix
    NativeInputNumberPart.Suffix -> suffix
    NativeInputNumberPart.Clear -> clear
    NativeInputNumberPart.Add -> add
    NativeInputNumberPart.Minus -> minus
}

internal fun nativeInputNumberPartState(
    part: NativeInputNumberPart,
    disabled: Boolean,
    loading: Boolean = false,
    readonly: Boolean = false,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    invalid: Boolean = false,
    canStep: Boolean = false,
): NativeInputNumberPartState = NativeInputNumberPartState(
    part = part,
    state = NativePartState(
        enabled = !disabled && !loading && !readonly,
        disabled = disabled,
        loading = loading,
        readonly = readonly,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
    ),
    invalid = invalid,
    canStep = canStep,
)

enum class NativeInputOtpPart { Root, Cell }

@Stable
data class NativeInputOtpPartScope(val part: NativeInputOtpPart, val index: Int? = null)

@Stable
data class NativeInputOtpPartState(
    val scope: NativeInputOtpPartScope,
    val state: NativePartState,
    val filled: Boolean = false,
    val masked: Boolean = false,
    val status: NativeStatus = NativeStatus.Default,
) {
    val part get() = scope.part
    val index get() = scope.index
    val enabled get() = state.enabled
    val disabled get() = state.disabled
    val readonly get() = state.readonly
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val focused get() = state.focused
}

@Stable
fun interface NativeInputOtpPartStyle {
    @Composable fun resolve(state: NativeInputOtpPartState): Modifier
}

@Stable
fun interface NativeInputOtpPartInteractions {
    fun resolve(scope: NativeInputOtpPartScope): NativeInteractions?
}

@Immutable
data class NativeInputOtpStyle(
    val root: NativeInputOtpPartStyle? = null,
    val cell: NativeInputOtpPartStyle? = null,
)

@Immutable
data class NativeInputOtpInteractions(
    val root: NativeInteractions? = null,
    val cell: NativeInputOtpPartInteractions? = null,
)

internal fun NativeInputOtpStyle.resolve(part: NativeInputOtpPart): NativeInputOtpPartStyle? = when (part) {
    NativeInputOtpPart.Root -> root
    NativeInputOtpPart.Cell -> cell
}

internal fun NativeInputOtpInteractions.resolve(scope: NativeInputOtpPartScope): NativeInteractions? = when (scope.part) {
    NativeInputOtpPart.Root -> root
    NativeInputOtpPart.Cell -> cell?.resolve(scope)
}

internal fun nativeInputOtpPartState(
    scope: NativeInputOtpPartScope,
    disabled: Boolean,
    readonly: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    filled: Boolean = false,
    masked: Boolean = false,
    status: NativeStatus = NativeStatus.Default,
): NativeInputOtpPartState = NativeInputOtpPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        readonly = readonly,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = filled,
    ),
    filled = filled,
    masked = masked,
    status = status,
)

enum class NativeRatePart { Root, Item, Icon }

@Stable
data class NativeRatePartScope(val part: NativeRatePart, val index: Int? = null)

@Stable
data class NativeRatePartState(
    val scope: NativeRatePartScope,
    val state: NativePartState,
    val value: Float? = null,
    val active: Boolean = false,
    val halfActive: Boolean = false,
) {
    val part get() = scope.part
    val index get() = scope.index
    val enabled get() = state.enabled
    val readonly get() = state.readonly
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val focused get() = state.focused
}

@Stable
fun interface NativeRatePartStyle {
    @Composable fun resolve(state: NativeRatePartState): Modifier
}

@Stable
fun interface NativeRatePartInteractions {
    fun resolve(scope: NativeRatePartScope): NativeInteractions?
}

@Immutable
data class NativeRateStyle(
    val root: NativeRatePartStyle? = null,
    val item: NativeRatePartStyle? = null,
    val icon: NativeRatePartStyle? = null,
)

@Immutable
data class NativeRateInteractions(
    val root: NativeInteractions? = null,
    val item: NativeRatePartInteractions? = null,
    val icon: NativeRatePartInteractions? = null,
)

internal fun NativeRateStyle.resolve(part: NativeRatePart): NativeRatePartStyle? = when (part) {
    NativeRatePart.Root -> root
    NativeRatePart.Item -> item
    NativeRatePart.Icon -> icon
}

internal fun NativeRateInteractions.resolve(scope: NativeRatePartScope): NativeInteractions? = when (scope.part) {
    NativeRatePart.Root -> root
    NativeRatePart.Item -> item?.resolve(scope)
    NativeRatePart.Icon -> icon?.resolve(scope)
}

internal fun nativeRatePartState(
    scope: NativeRatePartScope,
    readonly: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    value: Float? = null,
    active: Boolean = false,
    halfActive: Boolean = false,
): NativeRatePartState = NativeRatePartState(
    scope = scope,
    state = NativePartState(
        enabled = !readonly,
        readonly = readonly,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = active || halfActive,
    ),
    value = value,
    active = active,
    halfActive = halfActive,
)

enum class NativeSliderPart { Root, Rail, Fill, Thumb, Mark, MarkLabel, Tooltip }

@Stable
data class NativeSliderPartScope(
    val part: NativeSliderPart,
    val index: Int? = null,
    val value: Float? = null,
)

@Stable
data class NativeSliderPartState(
    val scope: NativeSliderPartScope,
    val state: NativePartState,
    val dragging: Boolean = false,
    val active: Boolean = false,
    val vertical: Boolean = false,
    val reverse: Boolean = false,
) {
    val part get() = scope.part
    val index get() = scope.index
    val value get() = scope.value
    val enabled get() = state.enabled
    val disabled get() = state.disabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val focused get() = state.focused
    val selected get() = state.selected
}

@Stable
fun interface NativeSliderPartStyle {
    @Composable fun resolve(state: NativeSliderPartState): Modifier
}

@Stable
fun interface NativeSliderPartInteractions {
    fun resolve(scope: NativeSliderPartScope): NativeInteractions?
}

@Immutable
data class NativeSliderStyle(
    val root: NativeSliderPartStyle? = null,
    val rail: NativeSliderPartStyle? = null,
    val fill: NativeSliderPartStyle? = null,
    val thumb: NativeSliderPartStyle? = null,
    val mark: NativeSliderPartStyle? = null,
    val markLabel: NativeSliderPartStyle? = null,
    val tooltip: NativeSliderPartStyle? = null,
)

@Immutable
data class NativeSliderInteractions(
    val root: NativeInteractions? = null,
    val rail: NativeInteractions? = null,
    val fill: NativeInteractions? = null,
    val thumb: NativeSliderPartInteractions? = null,
    val mark: NativeSliderPartInteractions? = null,
    val markLabel: NativeSliderPartInteractions? = null,
    val tooltip: NativeSliderPartInteractions? = null,
)

internal fun NativeSliderStyle.resolve(part: NativeSliderPart): NativeSliderPartStyle? = when (part) {
    NativeSliderPart.Root -> root
    NativeSliderPart.Rail -> rail
    NativeSliderPart.Fill -> fill
    NativeSliderPart.Thumb -> thumb
    NativeSliderPart.Mark -> mark
    NativeSliderPart.MarkLabel -> markLabel
    NativeSliderPart.Tooltip -> tooltip
}

internal fun NativeSliderInteractions.resolve(scope: NativeSliderPartScope): NativeInteractions? = when (scope.part) {
    NativeSliderPart.Root -> root
    NativeSliderPart.Rail -> rail
    NativeSliderPart.Fill -> fill
    NativeSliderPart.Thumb -> thumb?.resolve(scope)
    NativeSliderPart.Mark -> mark?.resolve(scope)
    NativeSliderPart.MarkLabel -> markLabel?.resolve(scope)
    NativeSliderPart.Tooltip -> tooltip?.resolve(scope)
}

internal fun nativeSliderPartState(
    scope: NativeSliderPartScope,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    dragging: Boolean = false,
    active: Boolean = false,
    vertical: Boolean = false,
    reverse: Boolean = false,
): NativeSliderPartState = NativeSliderPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = selected,
    ),
    dragging = dragging,
    active = active,
    vertical = vertical,
    reverse = reverse,
)

enum class NativeUploadPart { Root, Trigger, Dragger, FileList, File, Name, Action, Progress }
enum class NativeUploadAction { Preview, Remove, Retry, Download, OpenFolder, Cancel }

@Stable
data class NativeUploadPartScope(
    val part: NativeUploadPart,
    val fileId: String? = null,
    val action: NativeUploadAction? = null,
)

@Stable
data class NativeUploadPartState(
    val scope: NativeUploadPartScope,
    val state: NativePartState,
    val fileStatus: NativeUploadFileStatus? = null,
    val percentage: Int? = null,
    val dragOver: Boolean = false,
    val maxReached: Boolean = false,
    val listType: NativeUploadListType = NativeUploadListType.Text,
) {
    val part get() = scope.part
    val fileId get() = scope.fileId
    val action get() = scope.action
    val enabled get() = state.enabled
    val disabled get() = state.disabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val selected get() = state.selected
}

@Stable
fun interface NativeUploadPartStyle {
    @Composable fun resolve(state: NativeUploadPartState): Modifier
}

@Stable
fun interface NativeUploadPartInteractions {
    fun resolve(scope: NativeUploadPartScope): NativeInteractions?
}

@Immutable
data class NativeUploadStyle(
    val root: NativeUploadPartStyle? = null,
    val trigger: NativeUploadPartStyle? = null,
    val dragger: NativeUploadPartStyle? = null,
    val fileList: NativeUploadPartStyle? = null,
    val file: NativeUploadPartStyle? = null,
    val name: NativeUploadPartStyle? = null,
    val action: NativeUploadPartStyle? = null,
    val progress: NativeUploadPartStyle? = null,
)

@Immutable
data class NativeUploadInteractions(
    val root: NativeInteractions? = null,
    val trigger: NativeInteractions? = null,
    val dragger: NativeInteractions? = null,
    val fileList: NativeInteractions? = null,
    val file: NativeUploadPartInteractions? = null,
    val name: NativeUploadPartInteractions? = null,
    val action: NativeUploadPartInteractions? = null,
    val progress: NativeUploadPartInteractions? = null,
)

internal fun NativeUploadStyle.resolve(part: NativeUploadPart): NativeUploadPartStyle? = when (part) {
    NativeUploadPart.Root -> root
    NativeUploadPart.Trigger -> trigger
    NativeUploadPart.Dragger -> dragger
    NativeUploadPart.FileList -> fileList
    NativeUploadPart.File -> file
    NativeUploadPart.Name -> name
    NativeUploadPart.Action -> action
    NativeUploadPart.Progress -> progress
}

internal fun NativeUploadInteractions.resolve(scope: NativeUploadPartScope): NativeInteractions? = when (scope.part) {
    NativeUploadPart.Root -> root
    NativeUploadPart.Trigger -> trigger
    NativeUploadPart.Dragger -> dragger
    NativeUploadPart.FileList -> fileList
    NativeUploadPart.File -> file?.resolve(scope)
    NativeUploadPart.Name -> name?.resolve(scope)
    NativeUploadPart.Action -> action?.resolve(scope)
    NativeUploadPart.Progress -> progress?.resolve(scope)
}

internal fun nativeUploadPartState(
    scope: NativeUploadPartScope,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    selected: Boolean = false,
    fileStatus: NativeUploadFileStatus? = null,
    percentage: Int? = null,
    dragOver: Boolean = false,
    maxReached: Boolean = false,
    listType: NativeUploadListType = NativeUploadListType.Text,
): NativeUploadPartState = NativeUploadPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        selected = selected,
        loading = fileStatus == NativeUploadFileStatus.Uploading,
    ),
    fileStatus = fileStatus,
    percentage = percentage,
    dragOver = dragOver,
    maxReached = maxReached,
    listType = listType,
)

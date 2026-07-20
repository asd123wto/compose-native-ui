package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

@Stable
fun interface NativeStructuredPartStyle<S> {
    @Composable fun resolve(state: S): Modifier
}

@Stable
fun interface NativeStructuredPartInteractions<P> {
    fun resolve(scope: P): NativeInteractions?
}

enum class NativeDividerPart { Root, LeftLine, Title, RightLine }

@Stable
data class NativeDividerPartState(
    val part: NativeDividerPart,
    val state: NativePartState,
    val vertical: Boolean,
    val dashed: Boolean,
    val titlePlacement: NativeDividerTitlePlacement,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeDividerPartStyle = NativeStructuredPartStyle<NativeDividerPartState>

@Immutable
data class NativeDividerStyle(
    val root: NativeDividerPartStyle? = null,
    val leftLine: NativeDividerPartStyle? = null,
    val title: NativeDividerPartStyle? = null,
    val rightLine: NativeDividerPartStyle? = null,
)

@Immutable
data class NativeDividerInteractions(
    val root: NativeInteractions? = null,
    val leftLine: NativeInteractions? = null,
    val title: NativeInteractions? = null,
    val rightLine: NativeInteractions? = null,
)

internal fun NativeDividerStyle.resolve(part: NativeDividerPart): NativeDividerPartStyle? = when (part) {
    NativeDividerPart.Root -> root
    NativeDividerPart.LeftLine -> leftLine
    NativeDividerPart.Title -> title
    NativeDividerPart.RightLine -> rightLine
}

internal fun NativeDividerInteractions.resolve(part: NativeDividerPart): NativeInteractions? = when (part) {
    NativeDividerPart.Root -> root
    NativeDividerPart.LeftLine -> leftLine
    NativeDividerPart.Title -> title
    NativeDividerPart.RightLine -> rightLine
}

enum class NativeEmptyPart { Root, Icon, Description, Extra }

@Stable
data class NativeEmptyPartState(
    val part: NativeEmptyPart,
    val state: NativePartState,
    val size: NativeEmptySize,
    val visible: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeEmptyPartStyle = NativeStructuredPartStyle<NativeEmptyPartState>

@Immutable
data class NativeEmptyStyle(
    val root: NativeEmptyPartStyle? = null,
    val icon: NativeEmptyPartStyle? = null,
    val description: NativeEmptyPartStyle? = null,
    val extra: NativeEmptyPartStyle? = null,
)

@Immutable
data class NativeEmptyInteractions(
    val root: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
    val description: NativeInteractions? = null,
    val extra: NativeInteractions? = null,
)

internal fun NativeEmptyStyle.resolve(part: NativeEmptyPart): NativeEmptyPartStyle? = when (part) {
    NativeEmptyPart.Root -> root
    NativeEmptyPart.Icon -> icon
    NativeEmptyPart.Description -> description
    NativeEmptyPart.Extra -> extra
}

internal fun NativeEmptyInteractions.resolve(part: NativeEmptyPart): NativeInteractions? = when (part) {
    NativeEmptyPart.Root -> root
    NativeEmptyPart.Icon -> icon
    NativeEmptyPart.Description -> description
    NativeEmptyPart.Extra -> extra
}

enum class NativeLogPart { Root, Viewport, Content, Loader }

@Stable
data class NativeLogPartState(
    val part: NativeLogPart,
    val state: NativePartState,
    val rows: Int,
    val lineCount: Int,
    val scrollable: Boolean,
) {
    val loading get() = state.loading
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeLogPartStyle = NativeStructuredPartStyle<NativeLogPartState>

@Immutable
data class NativeLogStyle(
    val root: NativeLogPartStyle? = null,
    val viewport: NativeLogPartStyle? = null,
    val content: NativeLogPartStyle? = null,
    val loader: NativeLogPartStyle? = null,
)

@Immutable
data class NativeLogInteractions(
    val root: NativeInteractions? = null,
    val viewport: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val loader: NativeInteractions? = null,
)

internal fun NativeLogStyle.resolve(part: NativeLogPart): NativeLogPartStyle? = when (part) {
    NativeLogPart.Root -> root
    NativeLogPart.Viewport -> viewport
    NativeLogPart.Content -> content
    NativeLogPart.Loader -> loader
}

internal fun NativeLogInteractions.resolve(part: NativeLogPart): NativeInteractions? = when (part) {
    NativeLogPart.Root -> root
    NativeLogPart.Viewport -> viewport
    NativeLogPart.Content -> content
    NativeLogPart.Loader -> loader
}

enum class NativeQRCodePart { Root, Code, Icon }

@Stable
data class NativeQRCodePartState(
    val part: NativeQRCodePart,
    val state: NativePartState,
    val type: NativeQRCodeType,
    val errorCorrectionLevel: NativeQRCodeErrorCorrectionLevel,
    val hasIcon: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeQRCodePartStyle = NativeStructuredPartStyle<NativeQRCodePartState>

@Immutable
data class NativeQRCodeStyle(
    val root: NativeQRCodePartStyle? = null,
    val code: NativeQRCodePartStyle? = null,
    val icon: NativeQRCodePartStyle? = null,
)

@Immutable
data class NativeQRCodeInteractions(
    val root: NativeInteractions? = null,
    val code: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
)

internal fun NativeQRCodeStyle.resolve(part: NativeQRCodePart): NativeQRCodePartStyle? = when (part) {
    NativeQRCodePart.Root -> root
    NativeQRCodePart.Code -> code
    NativeQRCodePart.Icon -> icon
}

internal fun NativeQRCodeInteractions.resolve(part: NativeQRCodePart): NativeInteractions? = when (part) {
    NativeQRCodePart.Root -> root
    NativeQRCodePart.Code -> code
    NativeQRCodePart.Icon -> icon
}

enum class NativeStatisticPart { Root, Label, Value, Prefix, Content, Suffix }

@Stable
data class NativeStatisticPartState(
    val part: NativeStatisticPart,
    val state: NativePartState,
    val visible: Boolean,
    val tabularNums: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeStatisticPartStyle = NativeStructuredPartStyle<NativeStatisticPartState>

@Immutable
data class NativeStatisticStyle(
    val root: NativeStatisticPartStyle? = null,
    val label: NativeStatisticPartStyle? = null,
    val value: NativeStatisticPartStyle? = null,
    val prefix: NativeStatisticPartStyle? = null,
    val content: NativeStatisticPartStyle? = null,
    val suffix: NativeStatisticPartStyle? = null,
)

@Immutable
data class NativeStatisticInteractions(
    val root: NativeInteractions? = null,
    val label: NativeInteractions? = null,
    val value: NativeInteractions? = null,
    val prefix: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val suffix: NativeInteractions? = null,
)

internal fun NativeStatisticStyle.resolve(part: NativeStatisticPart): NativeStatisticPartStyle? = when (part) {
    NativeStatisticPart.Root -> root
    NativeStatisticPart.Label -> label
    NativeStatisticPart.Value -> value
    NativeStatisticPart.Prefix -> prefix
    NativeStatisticPart.Content -> content
    NativeStatisticPart.Suffix -> suffix
}

internal fun NativeStatisticInteractions.resolve(part: NativeStatisticPart): NativeInteractions? = when (part) {
    NativeStatisticPart.Root -> root
    NativeStatisticPart.Label -> label
    NativeStatisticPart.Value -> value
    NativeStatisticPart.Prefix -> prefix
    NativeStatisticPart.Content -> content
    NativeStatisticPart.Suffix -> suffix
}

enum class NativeThingPart { Root, Avatar, Main, Header, Title, HeaderExtra, Description, Content, Footer, Action }

@Stable
data class NativeThingPartState(
    val part: NativeThingPart,
    val state: NativePartState,
    val visible: Boolean,
    val contentIndented: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeThingPartStyle = NativeStructuredPartStyle<NativeThingPartState>

@Immutable
data class NativeThingStyle(
    val root: NativeThingPartStyle? = null,
    val avatar: NativeThingPartStyle? = null,
    val main: NativeThingPartStyle? = null,
    val header: NativeThingPartStyle? = null,
    val title: NativeThingPartStyle? = null,
    val headerExtra: NativeThingPartStyle? = null,
    val description: NativeThingPartStyle? = null,
    val content: NativeThingPartStyle? = null,
    val footer: NativeThingPartStyle? = null,
    val action: NativeThingPartStyle? = null,
)

@Immutable
data class NativeThingInteractions(
    val root: NativeInteractions? = null,
    val avatar: NativeInteractions? = null,
    val main: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val title: NativeInteractions? = null,
    val headerExtra: NativeInteractions? = null,
    val description: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val footer: NativeInteractions? = null,
    val action: NativeInteractions? = null,
)

internal fun NativeThingStyle.resolve(part: NativeThingPart): NativeThingPartStyle? = when (part) {
    NativeThingPart.Root -> root
    NativeThingPart.Avatar -> avatar
    NativeThingPart.Main -> main
    NativeThingPart.Header -> header
    NativeThingPart.Title -> title
    NativeThingPart.HeaderExtra -> headerExtra
    NativeThingPart.Description -> description
    NativeThingPart.Content -> content
    NativeThingPart.Footer -> footer
    NativeThingPart.Action -> action
}

internal fun NativeThingInteractions.resolve(part: NativeThingPart): NativeInteractions? = when (part) {
    NativeThingPart.Root -> root
    NativeThingPart.Avatar -> avatar
    NativeThingPart.Main -> main
    NativeThingPart.Header -> header
    NativeThingPart.Title -> title
    NativeThingPart.HeaderExtra -> headerExtra
    NativeThingPart.Description -> description
    NativeThingPart.Content -> content
    NativeThingPart.Footer -> footer
    NativeThingPart.Action -> action
}

enum class NativeBadgePart { Root, Content, Badge }

@Stable
data class NativeBadgePartState(
    val part: NativeBadgePart,
    val state: NativePartState,
    val visible: Boolean,
    val dot: Boolean,
    val processing: Boolean,
    val type: NativeBadgeType,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeBadgePartStyle = NativeStructuredPartStyle<NativeBadgePartState>

@Immutable
data class NativeBadgeStyle(
    val root: NativeBadgePartStyle? = null,
    val content: NativeBadgePartStyle? = null,
    val badge: NativeBadgePartStyle? = null,
)

@Immutable
data class NativeBadgeInteractions(
    val root: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val badge: NativeInteractions? = null,
)

internal fun NativeBadgeStyle.resolve(part: NativeBadgePart): NativeBadgePartStyle? = when (part) {
    NativeBadgePart.Root -> root
    NativeBadgePart.Content -> content
    NativeBadgePart.Badge -> badge
}

internal fun NativeBadgeInteractions.resolve(part: NativeBadgePart): NativeInteractions? = when (part) {
    NativeBadgePart.Root -> root
    NativeBadgePart.Content -> content
    NativeBadgePart.Badge -> badge
}

enum class NativeProgressPart { Root, Rail, Fill, Indicator }

@Stable
data class NativeProgressPartScope(
    val part: NativeProgressPart,
    val index: Int? = null,
)

@Stable
data class NativeProgressPartState(
    val scope: NativeProgressPartScope,
    val state: NativePartState,
    val type: NativeProgressType,
    val status: NativeProgressStatus,
    val percentage: Float,
    val processing: Boolean,
) {
    val part get() = scope.part
    val index get() = scope.index
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeProgressPartStyle = NativeStructuredPartStyle<NativeProgressPartState>
typealias NativeProgressPartInteractions = NativeStructuredPartInteractions<NativeProgressPartScope>

@Immutable
data class NativeProgressStyle(
    val root: NativeProgressPartStyle? = null,
    val rail: NativeProgressPartStyle? = null,
    val fill: NativeProgressPartStyle? = null,
    val indicator: NativeProgressPartStyle? = null,
)

@Immutable
data class NativeProgressInteractions(
    val root: NativeProgressPartInteractions? = null,
    val rail: NativeProgressPartInteractions? = null,
    val fill: NativeProgressPartInteractions? = null,
    val indicator: NativeProgressPartInteractions? = null,
)

internal fun NativeProgressStyle.resolve(part: NativeProgressPart): NativeProgressPartStyle? = when (part) {
    NativeProgressPart.Root -> root
    NativeProgressPart.Rail -> rail
    NativeProgressPart.Fill -> fill
    NativeProgressPart.Indicator -> indicator
}

internal fun NativeProgressInteractions.resolve(scope: NativeProgressPartScope): NativeInteractions? = when (scope.part) {
    NativeProgressPart.Root -> root
    NativeProgressPart.Rail -> rail
    NativeProgressPart.Fill -> fill
    NativeProgressPart.Indicator -> indicator
}?.resolve(scope)

enum class NativeResultPart { Root, Icon, Header, Title, Description, Content, Footer }

@Stable
data class NativeResultPartState(
    val part: NativeResultPart,
    val state: NativePartState,
    val status: NativeResultStatus,
    val size: NativeResultSize,
    val visible: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeResultPartStyle = NativeStructuredPartStyle<NativeResultPartState>

@Immutable
data class NativeResultStyle(
    val root: NativeResultPartStyle? = null,
    val icon: NativeResultPartStyle? = null,
    val header: NativeResultPartStyle? = null,
    val title: NativeResultPartStyle? = null,
    val description: NativeResultPartStyle? = null,
    val content: NativeResultPartStyle? = null,
    val footer: NativeResultPartStyle? = null,
)

@Immutable
data class NativeResultInteractions(
    val root: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val title: NativeInteractions? = null,
    val description: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val footer: NativeInteractions? = null,
)

internal fun NativeResultStyle.resolve(part: NativeResultPart): NativeResultPartStyle? = when (part) {
    NativeResultPart.Root -> root
    NativeResultPart.Icon -> icon
    NativeResultPart.Header -> header
    NativeResultPart.Title -> title
    NativeResultPart.Description -> description
    NativeResultPart.Content -> content
    NativeResultPart.Footer -> footer
}

internal fun NativeResultInteractions.resolve(part: NativeResultPart): NativeInteractions? = when (part) {
    NativeResultPart.Root -> root
    NativeResultPart.Icon -> icon
    NativeResultPart.Header -> header
    NativeResultPart.Title -> title
    NativeResultPart.Description -> description
    NativeResultPart.Content -> content
    NativeResultPart.Footer -> footer
}

enum class NativeSkeletonPart { Root, Item }

@Stable
data class NativeSkeletonPartScope(
    val part: NativeSkeletonPart,
    val index: Int? = null,
)

@Stable
data class NativeSkeletonPartState(
    val scope: NativeSkeletonPartScope,
    val state: NativePartState,
    val text: Boolean,
    val round: Boolean,
    val circle: Boolean,
    val animated: Boolean,
) {
    val part get() = scope.part
    val index get() = scope.index
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeSkeletonPartStyle = NativeStructuredPartStyle<NativeSkeletonPartState>
typealias NativeSkeletonPartInteractions = NativeStructuredPartInteractions<NativeSkeletonPartScope>

@Immutable
data class NativeSkeletonStyle(
    val root: NativeSkeletonPartStyle? = null,
    val item: NativeSkeletonPartStyle? = null,
)

@Immutable
data class NativeSkeletonInteractions(
    val root: NativeSkeletonPartInteractions? = null,
    val item: NativeSkeletonPartInteractions? = null,
)

internal fun NativeSkeletonStyle.resolve(part: NativeSkeletonPart): NativeSkeletonPartStyle? = when (part) {
    NativeSkeletonPart.Root -> root
    NativeSkeletonPart.Item -> item
}

internal fun NativeSkeletonInteractions.resolve(scope: NativeSkeletonPartScope): NativeInteractions? = when (scope.part) {
    NativeSkeletonPart.Root -> root
    NativeSkeletonPart.Item -> item
}?.resolve(scope)

enum class NativeLayoutPart { Root, Header, Footer, Content, Sider, ResizeHandle, Trigger }

@Stable
data class NativeLayoutPartState(
    val part: NativeLayoutPart,
    val state: NativePartState,
    val position: NativeLayoutPosition,
    val scrollable: Boolean,
    val collapsed: Boolean = false,
    val resizing: Boolean = false,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeLayoutPartStyle = NativeStructuredPartStyle<NativeLayoutPartState>

@Immutable
data class NativeLayoutStyle(
    val root: NativeLayoutPartStyle? = null,
    val header: NativeLayoutPartStyle? = null,
    val footer: NativeLayoutPartStyle? = null,
    val content: NativeLayoutPartStyle? = null,
    val sider: NativeLayoutPartStyle? = null,
    val resizeHandle: NativeLayoutPartStyle? = null,
    val trigger: NativeLayoutPartStyle? = null,
)

@Immutable
data class NativeLayoutInteractions(
    val root: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val footer: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val sider: NativeInteractions? = null,
    val resizeHandle: NativeInteractions? = null,
    val trigger: NativeInteractions? = null,
)

internal fun NativeLayoutStyle.resolve(part: NativeLayoutPart): NativeLayoutPartStyle? = when (part) {
    NativeLayoutPart.Root -> root
    NativeLayoutPart.Header -> header
    NativeLayoutPart.Footer -> footer
    NativeLayoutPart.Content -> content
    NativeLayoutPart.Sider -> sider
    NativeLayoutPart.ResizeHandle -> resizeHandle
    NativeLayoutPart.Trigger -> trigger
}

internal fun NativeLayoutInteractions.resolve(part: NativeLayoutPart): NativeInteractions? = when (part) {
    NativeLayoutPart.Root -> root
    NativeLayoutPart.Header -> header
    NativeLayoutPart.Footer -> footer
    NativeLayoutPart.Content -> content
    NativeLayoutPart.Sider -> sider
    NativeLayoutPart.ResizeHandle -> resizeHandle
    NativeLayoutPart.Trigger -> trigger
}

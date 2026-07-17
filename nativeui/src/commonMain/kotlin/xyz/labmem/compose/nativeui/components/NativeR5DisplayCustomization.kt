package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent

enum class NativeCalendarPart { Root, Header, Grid, DateHeader, Cell }

@Stable
data class NativeCalendarPartScope(
    val part: NativeCalendarPart,
    val timestamp: Long? = null,
    val index: Int? = null,
)

@Stable
data class NativeCalendarPartState(
    val scope: NativeCalendarPartScope,
    val state: NativePartState,
    val panelYear: Int,
    val panelMonth: Int,
    val inCurrentMonth: Boolean = false,
    val current: Boolean = false,
) {
    val part get() = scope.part
    val timestamp get() = scope.timestamp
    val index get() = scope.index
    val disabled get() = state.disabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val selected get() = state.selected
}

@Stable
fun interface NativeCalendarPartStyle {
    @Composable fun resolve(state: NativeCalendarPartState): Modifier
}

@Stable
fun interface NativeCalendarPartInteractions {
    fun resolve(scope: NativeCalendarPartScope): NativeInteractions?
}

@Immutable
data class NativeCalendarStyle(
    val root: NativeCalendarPartStyle? = null,
    val header: NativeCalendarPartStyle? = null,
    val grid: NativeCalendarPartStyle? = null,
    val dateHeader: NativeCalendarPartStyle? = null,
    val cell: NativeCalendarPartStyle? = null,
)

@Immutable
data class NativeCalendarInteractions(
    val root: NativeCalendarPartInteractions? = null,
    val header: NativeCalendarPartInteractions? = null,
    val grid: NativeCalendarPartInteractions? = null,
    val dateHeader: NativeCalendarPartInteractions? = null,
    val cell: NativeCalendarPartInteractions? = null,
)

internal fun NativeCalendarStyle.resolve(part: NativeCalendarPart): NativeCalendarPartStyle? = when (part) {
    NativeCalendarPart.Root -> root
    NativeCalendarPart.Header -> header
    NativeCalendarPart.Grid -> grid
    NativeCalendarPart.DateHeader -> dateHeader
    NativeCalendarPart.Cell -> cell
}

internal fun NativeCalendarInteractions.resolve(scope: NativeCalendarPartScope): NativeInteractions? = when (scope.part) {
    NativeCalendarPart.Root -> root?.resolve(scope)
    NativeCalendarPart.Header -> header?.resolve(scope)
    NativeCalendarPart.Grid -> grid?.resolve(scope)
    NativeCalendarPart.DateHeader -> dateHeader?.resolve(scope)
    NativeCalendarPart.Cell -> cell?.resolve(scope)
}

internal fun nativeCalendarPartState(
    scope: NativeCalendarPartScope,
    panelYear: Int,
    panelMonth: Int,
    disabled: Boolean = false,
    hovered: Boolean = false,
    pressed: Boolean = false,
    selected: Boolean = false,
    inCurrentMonth: Boolean = false,
    current: Boolean = false,
): NativeCalendarPartState = NativeCalendarPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        selected = selected,
    ),
    panelYear = panelYear,
    panelMonth = panelMonth,
    inCurrentMonth = inCurrentMonth,
    current = current,
)

enum class NativeImagePart { Root, Image, Placeholder, Error, Preview, Toolbar, Action }

@Stable
data class NativeImagePartScope(
    val part: NativeImagePart,
    val action: NativeImageToolbarAction? = null,
)

@Stable
data class NativeImagePartState(
    val scope: NativeImagePartScope,
    val state: NativePartState,
    val objectFit: NativeImageObjectFit,
    val loaded: Boolean,
    val failed: Boolean,
    val previewable: Boolean,
) {
    val part get() = scope.part
    val action get() = scope.action
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val expanded get() = state.expanded
}

@Stable
fun interface NativeImagePartStyle {
    @Composable fun resolve(state: NativeImagePartState): Modifier
}

@Stable
fun interface NativeImagePartInteractions {
    fun resolve(scope: NativeImagePartScope): NativeInteractions?
}

@Immutable
data class NativeImageStyle(
    val root: NativeImagePartStyle? = null,
    val image: NativeImagePartStyle? = null,
    val placeholder: NativeImagePartStyle? = null,
    val error: NativeImagePartStyle? = null,
    val preview: NativeImagePartStyle? = null,
    val toolbar: NativeImagePartStyle? = null,
    val action: NativeImagePartStyle? = null,
)

@Immutable
data class NativeImageInteractions(
    val root: NativeImagePartInteractions? = null,
    val image: NativeImagePartInteractions? = null,
    val placeholder: NativeImagePartInteractions? = null,
    val error: NativeImagePartInteractions? = null,
    val preview: NativeImagePartInteractions? = null,
    val toolbar: NativeImagePartInteractions? = null,
    val action: NativeImagePartInteractions? = null,
)

internal fun NativeImageStyle.resolve(part: NativeImagePart): NativeImagePartStyle? = when (part) {
    NativeImagePart.Root -> root
    NativeImagePart.Image -> image
    NativeImagePart.Placeholder -> placeholder
    NativeImagePart.Error -> error
    NativeImagePart.Preview -> preview
    NativeImagePart.Toolbar -> toolbar
    NativeImagePart.Action -> action
}

internal fun NativeImageInteractions.resolve(scope: NativeImagePartScope): NativeInteractions? = when (scope.part) {
    NativeImagePart.Root -> root?.resolve(scope)
    NativeImagePart.Image -> image?.resolve(scope)
    NativeImagePart.Placeholder -> placeholder?.resolve(scope)
    NativeImagePart.Error -> error?.resolve(scope)
    NativeImagePart.Preview -> preview?.resolve(scope)
    NativeImagePart.Toolbar -> toolbar?.resolve(scope)
    NativeImagePart.Action -> action?.resolve(scope)
}

internal fun nativeImagePartState(
    scope: NativeImagePartScope,
    objectFit: NativeImageObjectFit,
    loaded: Boolean,
    failed: Boolean,
    previewable: Boolean,
    previewVisible: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeImagePartState = NativeImagePartState(
    scope = scope,
    state = NativePartState(
        enabled = scope.part != NativeImagePart.Root || previewable,
        disabled = scope.part == NativeImagePart.Root && !previewable,
        loading = !loaded && !failed,
        hovered = hovered,
        pressed = pressed,
        expanded = previewVisible,
    ),
    objectFit = objectFit,
    loaded = loaded,
    failed = failed,
    previewable = previewable,
)

@Composable
internal fun nativeImagePopupPartModifier(
    scope: NativeImagePartScope,
    loaded: Boolean,
    failed: Boolean,
    previewVisible: Boolean,
    style: NativeImageStyle,
    dispatcher: NativePartInteractionDispatcher<NativeImagePartScope>,
    hoveredParts: MutableMap<NativeImagePartScope, Boolean>,
    hasCustomization: Boolean,
): Modifier {
    val state = nativeImagePartState(
        scope = scope,
        objectFit = NativeImageObjectFit.Contain,
        loaded = loaded,
        failed = failed,
        previewable = true,
        previewVisible = previewVisible,
        hovered = hoveredParts[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeImage",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hoveredParts[scope] == true,
        onHoverChange = { hoveredParts[scope] = it },
        enabled = hasCustomization,
        stableKey = scope.action,
        properties = nativeInspectionProperties(
            "action" to scope.action?.let(::nativeInspectionChoice),
            "loaded" to nativeInspectionBoolean(loaded),
            "failed" to nativeInspectionBoolean(failed),
        ),
    )
}

@Composable
internal fun NativeImagePopupInspection(
    loaded: Boolean,
    failed: Boolean,
    visible: Boolean,
    style: NativeImageStyle,
    interactions: NativeImageInteractions,
    modifier: Modifier = Modifier,
    content: @Composable (
        modifier: Modifier,
        dispatcher: NativePartInteractionDispatcher<NativeImagePartScope>,
        hoveredParts: MutableMap<NativeImagePartScope, Boolean>,
        hasCustomization: Boolean,
    ) -> Unit,
) {
    NativeIndependentInspectionRoot(kind = "image-preview") {
        val rootScope = androidx.compose.runtime.remember {
            NativeImagePartScope(NativeImagePart.Preview)
        }
        val dispatcher = androidx.compose.runtime.remember { NativePartInteractionDispatcher(rootScope) }
        val hoveredParts = androidx.compose.runtime.remember {
            androidx.compose.runtime.mutableStateMapOf<NativeImagePartScope, Boolean>()
        }
        val customizationScope = androidx.compose.runtime.rememberCoroutineScope()
        val touchSlop = LocalViewConfiguration.current.touchSlop
        val hasCustomization = style != NativeImageStyle() || interactions != NativeImageInteractions()
        androidx.compose.runtime.SideEffect {
            dispatcher.enabled = hasCustomization
            dispatcher.resolveInteractions = interactions::resolve
        }
        val rootState = nativeImagePartState(
            scope = rootScope,
            objectFit = NativeImageObjectFit.Contain,
            loaded = loaded,
            failed = failed,
            previewable = true,
            previewVisible = visible,
            hovered = hoveredParts[rootScope] == true,
            pressed = dispatcher.pressedPart == rootScope,
        )
        NativeComponentInspection(
            component = "NativeImage",
            part = "preview",
            modifier = modifier.then(style.preview?.resolve(rootState) ?: Modifier),
            state = rootState.state,
            properties = nativeInspectionProperties(
                "loaded" to nativeInspectionBoolean(loaded),
                "failed" to nativeInspectionBoolean(failed),
            ),
        ) { inspectedModifier ->
            content(
                inspectedModifier.then(
                    if (hasCustomization) Modifier
                        .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                        .nativeFixedInteractionTarget(
                            part = rootScope,
                            dispatcher = dispatcher,
                            hovered = hoveredParts[rootScope] == true,
                            onHoverChange = { hoveredParts[rootScope] = it },
                        )
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClickUnless(emptySet())
                        }
                    else Modifier,
                ),
                dispatcher,
                hoveredParts,
                hasCustomization,
            )
        }
    }
}

enum class NativeListPart { Root, Header, Item, Prefix, Main, Suffix, Footer }

@Stable
data class NativeListPartScope(
    val part: NativeListPart,
    val key: Any? = null,
    val index: Int? = null,
)

@Stable
data class NativeListPartState(
    val scope: NativeListPartScope,
    val state: NativePartState,
    val size: NativeSize,
    val bordered: Boolean,
    val clickable: Boolean,
    val hoverable: Boolean,
) {
    val part get() = scope.part
    val key get() = scope.key
    val index get() = scope.index
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeListPartStyle {
    @Composable fun resolve(state: NativeListPartState): Modifier
}

@Stable
fun interface NativeListPartInteractions {
    fun resolve(scope: NativeListPartScope): NativeInteractions?
}

@Immutable
data class NativeListStyle(
    val root: NativeListPartStyle? = null,
    val header: NativeListPartStyle? = null,
    val item: NativeListPartStyle? = null,
    val prefix: NativeListPartStyle? = null,
    val main: NativeListPartStyle? = null,
    val suffix: NativeListPartStyle? = null,
    val footer: NativeListPartStyle? = null,
)

@Immutable
data class NativeListInteractions(
    val root: NativeListPartInteractions? = null,
    val header: NativeListPartInteractions? = null,
    val item: NativeListPartInteractions? = null,
    val prefix: NativeListPartInteractions? = null,
    val main: NativeListPartInteractions? = null,
    val suffix: NativeListPartInteractions? = null,
    val footer: NativeListPartInteractions? = null,
)

internal fun NativeListStyle.resolve(part: NativeListPart): NativeListPartStyle? = when (part) {
    NativeListPart.Root -> root
    NativeListPart.Header -> header
    NativeListPart.Item -> item
    NativeListPart.Prefix -> prefix
    NativeListPart.Main -> main
    NativeListPart.Suffix -> suffix
    NativeListPart.Footer -> footer
}

internal fun NativeListInteractions.resolve(scope: NativeListPartScope): NativeInteractions? = when (scope.part) {
    NativeListPart.Root -> root?.resolve(scope)
    NativeListPart.Header -> header?.resolve(scope)
    NativeListPart.Item -> item?.resolve(scope)
    NativeListPart.Prefix -> prefix?.resolve(scope)
    NativeListPart.Main -> main?.resolve(scope)
    NativeListPart.Suffix -> suffix?.resolve(scope)
    NativeListPart.Footer -> footer?.resolve(scope)
}

internal fun nativeListPartState(
    scope: NativeListPartScope,
    size: NativeSize,
    bordered: Boolean,
    clickable: Boolean,
    hoverable: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeListPartState = NativeListPartState(
    scope = scope,
    state = NativePartState(hovered = hovered, pressed = pressed),
    size = size,
    bordered = bordered,
    clickable = clickable,
    hoverable = hoverable,
)

enum class NativeTablePart { Root, Head, Body, Row, HeaderCell, DataCell }

@Stable
data class NativeTablePartScope(
    val part: NativeTablePart,
    val header: Boolean = false,
    val rowIndex: Int? = null,
    val columnIndex: Int? = null,
)

@Stable
data class NativeTablePartState(
    val scope: NativeTablePartScope,
    val state: NativePartState,
    val size: NativeSize,
    val bordered: Boolean,
    val striped: Boolean,
) {
    val part get() = scope.part
    val header get() = scope.header
    val rowIndex get() = scope.rowIndex
    val columnIndex get() = scope.columnIndex
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeTablePartStyle {
    @Composable fun resolve(state: NativeTablePartState): Modifier
}

@Stable
fun interface NativeTablePartInteractions {
    fun resolve(scope: NativeTablePartScope): NativeInteractions?
}

@Immutable
data class NativeTableStyle(
    val root: NativeTablePartStyle? = null,
    val head: NativeTablePartStyle? = null,
    val body: NativeTablePartStyle? = null,
    val row: NativeTablePartStyle? = null,
    val headerCell: NativeTablePartStyle? = null,
    val dataCell: NativeTablePartStyle? = null,
)

@Immutable
data class NativeTableInteractions(
    val root: NativeTablePartInteractions? = null,
    val head: NativeTablePartInteractions? = null,
    val body: NativeTablePartInteractions? = null,
    val row: NativeTablePartInteractions? = null,
    val headerCell: NativeTablePartInteractions? = null,
    val dataCell: NativeTablePartInteractions? = null,
)

internal fun NativeTableStyle.resolve(part: NativeTablePart): NativeTablePartStyle? = when (part) {
    NativeTablePart.Root -> root
    NativeTablePart.Head -> head
    NativeTablePart.Body -> body
    NativeTablePart.Row -> row
    NativeTablePart.HeaderCell -> headerCell
    NativeTablePart.DataCell -> dataCell
}

internal fun NativeTableInteractions.resolve(scope: NativeTablePartScope): NativeInteractions? = when (scope.part) {
    NativeTablePart.Root -> root?.resolve(scope)
    NativeTablePart.Head -> head?.resolve(scope)
    NativeTablePart.Body -> body?.resolve(scope)
    NativeTablePart.Row -> row?.resolve(scope)
    NativeTablePart.HeaderCell -> headerCell?.resolve(scope)
    NativeTablePart.DataCell -> dataCell?.resolve(scope)
}

internal fun nativeTablePartState(
    scope: NativeTablePartScope,
    size: NativeSize,
    bordered: Boolean,
    striped: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeTablePartState = NativeTablePartState(
    scope = scope,
    state = NativePartState(hovered = hovered, pressed = pressed),
    size = size,
    bordered = bordered,
    striped = striped,
)

enum class NativeDescriptionsPart { Root, Header, Title, Table, Row, Label, Content }

@Stable
data class NativeDescriptionsPartScope(
    val part: NativeDescriptionsPart,
    val rowIndex: Int? = null,
    val itemIndex: Int? = null,
)

@Stable
data class NativeDescriptionsPartState(
    val scope: NativeDescriptionsPartScope,
    val state: NativePartState,
    val labelPlacement: NativeDescriptionsLabelPlacement,
    val bordered: Boolean,
    val span: Int? = null,
) {
    val part get() = scope.part
    val rowIndex get() = scope.rowIndex
    val itemIndex get() = scope.itemIndex
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeDescriptionsPartStyle {
    @Composable fun resolve(state: NativeDescriptionsPartState): Modifier
}

@Stable
fun interface NativeDescriptionsPartInteractions {
    fun resolve(scope: NativeDescriptionsPartScope): NativeInteractions?
}

@Immutable
data class NativeDescriptionsStyle(
    val root: NativeDescriptionsPartStyle? = null,
    val header: NativeDescriptionsPartStyle? = null,
    val title: NativeDescriptionsPartStyle? = null,
    val table: NativeDescriptionsPartStyle? = null,
    val row: NativeDescriptionsPartStyle? = null,
    val label: NativeDescriptionsPartStyle? = null,
    val content: NativeDescriptionsPartStyle? = null,
)

@Immutable
data class NativeDescriptionsInteractions(
    val root: NativeDescriptionsPartInteractions? = null,
    val header: NativeDescriptionsPartInteractions? = null,
    val title: NativeDescriptionsPartInteractions? = null,
    val table: NativeDescriptionsPartInteractions? = null,
    val row: NativeDescriptionsPartInteractions? = null,
    val label: NativeDescriptionsPartInteractions? = null,
    val content: NativeDescriptionsPartInteractions? = null,
)

internal fun NativeDescriptionsStyle.resolve(part: NativeDescriptionsPart): NativeDescriptionsPartStyle? = when (part) {
    NativeDescriptionsPart.Root -> root
    NativeDescriptionsPart.Header -> header
    NativeDescriptionsPart.Title -> title
    NativeDescriptionsPart.Table -> table
    NativeDescriptionsPart.Row -> row
    NativeDescriptionsPart.Label -> label
    NativeDescriptionsPart.Content -> content
}

internal fun NativeDescriptionsInteractions.resolve(scope: NativeDescriptionsPartScope): NativeInteractions? = when (scope.part) {
    NativeDescriptionsPart.Root -> root?.resolve(scope)
    NativeDescriptionsPart.Header -> header?.resolve(scope)
    NativeDescriptionsPart.Title -> title?.resolve(scope)
    NativeDescriptionsPart.Table -> table?.resolve(scope)
    NativeDescriptionsPart.Row -> row?.resolve(scope)
    NativeDescriptionsPart.Label -> label?.resolve(scope)
    NativeDescriptionsPart.Content -> content?.resolve(scope)
}

internal fun nativeDescriptionsPartState(
    scope: NativeDescriptionsPartScope,
    labelPlacement: NativeDescriptionsLabelPlacement,
    bordered: Boolean,
    span: Int? = null,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeDescriptionsPartState = NativeDescriptionsPartState(
    scope = scope,
    state = NativePartState(hovered = hovered, pressed = pressed),
    labelPlacement = labelPlacement,
    bordered = bordered,
    span = span,
)

enum class NativeTimelinePart { Root, Item, Axis, Line, Marker, Title, Content, Meta }

@Stable
data class NativeTimelinePartScope(
    val part: NativeTimelinePart,
    val key: Any? = null,
    val index: Int? = null,
)

@Stable
data class NativeTimelinePartState(
    val scope: NativeTimelinePartScope,
    val state: NativePartState,
    val type: NativeTimelineItemType,
    val horizontal: Boolean,
    val placement: NativeTimelineItemPlacement,
    val last: Boolean,
) {
    val part get() = scope.part
    val key get() = scope.key
    val index get() = scope.index
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeTimelinePartStyle {
    @Composable fun resolve(state: NativeTimelinePartState): Modifier
}

@Stable
fun interface NativeTimelinePartInteractions {
    fun resolve(scope: NativeTimelinePartScope): NativeInteractions?
}

@Immutable
data class NativeTimelineStyle(
    val root: NativeTimelinePartStyle? = null,
    val item: NativeTimelinePartStyle? = null,
    val axis: NativeTimelinePartStyle? = null,
    val line: NativeTimelinePartStyle? = null,
    val marker: NativeTimelinePartStyle? = null,
    val title: NativeTimelinePartStyle? = null,
    val content: NativeTimelinePartStyle? = null,
    val meta: NativeTimelinePartStyle? = null,
)

@Immutable
data class NativeTimelineInteractions(
    val root: NativeTimelinePartInteractions? = null,
    val item: NativeTimelinePartInteractions? = null,
    val axis: NativeTimelinePartInteractions? = null,
    val line: NativeTimelinePartInteractions? = null,
    val marker: NativeTimelinePartInteractions? = null,
    val title: NativeTimelinePartInteractions? = null,
    val content: NativeTimelinePartInteractions? = null,
    val meta: NativeTimelinePartInteractions? = null,
)

internal fun NativeTimelineStyle.resolve(part: NativeTimelinePart): NativeTimelinePartStyle? = when (part) {
    NativeTimelinePart.Root -> root
    NativeTimelinePart.Item -> item
    NativeTimelinePart.Axis -> axis
    NativeTimelinePart.Line -> line
    NativeTimelinePart.Marker -> marker
    NativeTimelinePart.Title -> title
    NativeTimelinePart.Content -> content
    NativeTimelinePart.Meta -> meta
}

internal fun NativeTimelineInteractions.resolve(scope: NativeTimelinePartScope): NativeInteractions? = when (scope.part) {
    NativeTimelinePart.Root -> root?.resolve(scope)
    NativeTimelinePart.Item -> item?.resolve(scope)
    NativeTimelinePart.Axis -> axis?.resolve(scope)
    NativeTimelinePart.Line -> line?.resolve(scope)
    NativeTimelinePart.Marker -> marker?.resolve(scope)
    NativeTimelinePart.Title -> title?.resolve(scope)
    NativeTimelinePart.Content -> content?.resolve(scope)
    NativeTimelinePart.Meta -> meta?.resolve(scope)
}

internal fun nativeTimelinePartState(
    scope: NativeTimelinePartScope,
    type: NativeTimelineItemType,
    horizontal: Boolean,
    placement: NativeTimelineItemPlacement,
    last: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeTimelinePartState = NativeTimelinePartState(
    scope = scope,
    state = NativePartState(hovered = hovered, pressed = pressed),
    type = type,
    horizontal = horizontal,
    placement = placement,
    last = last,
)

enum class NativeInfiniteScrollPart { Root, Content }

@Stable
data class NativeInfiniteScrollPartState(
    val part: NativeInfiniteScrollPart,
    val state: NativePartState,
    val hasMore: Boolean,
    val nearBottom: Boolean,
) {
    val loading get() = state.loading
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeInfiniteScrollPartStyle {
    @Composable fun resolve(state: NativeInfiniteScrollPartState): Modifier
}

@Immutable
data class NativeInfiniteScrollStyle(
    val root: NativeInfiniteScrollPartStyle? = null,
    val content: NativeInfiniteScrollPartStyle? = null,
)

@Immutable
data class NativeInfiniteScrollInteractions(
    val root: NativeInteractions? = null,
    val content: NativeInteractions? = null,
)

internal fun NativeInfiniteScrollStyle.resolve(part: NativeInfiniteScrollPart): NativeInfiniteScrollPartStyle? = when (part) {
    NativeInfiniteScrollPart.Root -> root
    NativeInfiniteScrollPart.Content -> content
}

internal fun NativeInfiniteScrollInteractions.resolve(part: NativeInfiniteScrollPart): NativeInteractions? = when (part) {
    NativeInfiniteScrollPart.Root -> root
    NativeInfiniteScrollPart.Content -> content
}

internal fun nativeInfiniteScrollPartState(
    part: NativeInfiniteScrollPart,
    loading: Boolean,
    hasMore: Boolean,
    nearBottom: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeInfiniteScrollPartState = NativeInfiniteScrollPartState(
    part = part,
    state = NativePartState(loading = loading, hovered = hovered, pressed = pressed),
    hasMore = hasMore,
    nearBottom = nearBottom,
)

enum class NativeHeatmapPart { Root, Content, Table, Labels, Cell, Footer, Indicator }

@Stable
data class NativeHeatmapPartScope(
    val part: NativeHeatmapPart,
    val timestamp: Long? = null,
    val rowIndex: Int? = null,
    val columnIndex: Int? = null,
)

@Stable
data class NativeHeatmapPartState(
    val scope: NativeHeatmapPartScope,
    val state: NativePartState,
    val size: NativeHeatmapSize,
    val hasValue: Boolean,
) {
    val part get() = scope.part
    val timestamp get() = scope.timestamp
    val rowIndex get() = scope.rowIndex
    val columnIndex get() = scope.columnIndex
    val loading get() = state.loading
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeHeatmapPartStyle {
    @Composable fun resolve(state: NativeHeatmapPartState): Modifier
}

@Stable
fun interface NativeHeatmapPartInteractions {
    fun resolve(scope: NativeHeatmapPartScope): NativeInteractions?
}

@Immutable
data class NativeHeatmapStyle(
    val root: NativeHeatmapPartStyle? = null,
    val content: NativeHeatmapPartStyle? = null,
    val table: NativeHeatmapPartStyle? = null,
    val labels: NativeHeatmapPartStyle? = null,
    val cell: NativeHeatmapPartStyle? = null,
    val footer: NativeHeatmapPartStyle? = null,
    val indicator: NativeHeatmapPartStyle? = null,
)

@Immutable
data class NativeHeatmapInteractions(
    val root: NativeHeatmapPartInteractions? = null,
    val content: NativeHeatmapPartInteractions? = null,
    val table: NativeHeatmapPartInteractions? = null,
    val labels: NativeHeatmapPartInteractions? = null,
    val cell: NativeHeatmapPartInteractions? = null,
    val footer: NativeHeatmapPartInteractions? = null,
    val indicator: NativeHeatmapPartInteractions? = null,
)

internal fun NativeHeatmapStyle.resolve(part: NativeHeatmapPart): NativeHeatmapPartStyle? = when (part) {
    NativeHeatmapPart.Root -> root
    NativeHeatmapPart.Content -> content
    NativeHeatmapPart.Table -> table
    NativeHeatmapPart.Labels -> labels
    NativeHeatmapPart.Cell -> cell
    NativeHeatmapPart.Footer -> footer
    NativeHeatmapPart.Indicator -> indicator
}

internal fun NativeHeatmapInteractions.resolve(scope: NativeHeatmapPartScope): NativeInteractions? = when (scope.part) {
    NativeHeatmapPart.Root -> root?.resolve(scope)
    NativeHeatmapPart.Content -> content?.resolve(scope)
    NativeHeatmapPart.Table -> table?.resolve(scope)
    NativeHeatmapPart.Labels -> labels?.resolve(scope)
    NativeHeatmapPart.Cell -> cell?.resolve(scope)
    NativeHeatmapPart.Footer -> footer?.resolve(scope)
    NativeHeatmapPart.Indicator -> indicator?.resolve(scope)
}

internal fun nativeHeatmapPartState(
    scope: NativeHeatmapPartScope,
    size: NativeHeatmapSize,
    loading: Boolean,
    hasValue: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeHeatmapPartState = NativeHeatmapPartState(
    scope = scope,
    state = NativePartState(loading = loading, hovered = hovered, pressed = pressed),
    size = size,
    hasValue = hasValue,
)

enum class NativeScrollbarPart { Root, Viewport, Content, VerticalTrack, VerticalThumb, HorizontalTrack, HorizontalThumb }

@Stable
data class NativeScrollbarPartState(
    val part: NativeScrollbarPart,
    val state: NativePartState,
    val xScrollable: Boolean,
    val verticalOverflow: Boolean,
    val horizontalOverflow: Boolean,
    val dragging: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeScrollbarPartStyle {
    @Composable fun resolve(state: NativeScrollbarPartState): Modifier
}

@Immutable
data class NativeScrollbarStyle(
    val root: NativeScrollbarPartStyle? = null,
    val viewport: NativeScrollbarPartStyle? = null,
    val content: NativeScrollbarPartStyle? = null,
    val verticalTrack: NativeScrollbarPartStyle? = null,
    val verticalThumb: NativeScrollbarPartStyle? = null,
    val horizontalTrack: NativeScrollbarPartStyle? = null,
    val horizontalThumb: NativeScrollbarPartStyle? = null,
)

@Immutable
data class NativeScrollbarInteractions(
    val root: NativeInteractions? = null,
    val viewport: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val verticalTrack: NativeInteractions? = null,
    val verticalThumb: NativeInteractions? = null,
    val horizontalTrack: NativeInteractions? = null,
    val horizontalThumb: NativeInteractions? = null,
)

internal fun NativeScrollbarStyle.resolve(part: NativeScrollbarPart): NativeScrollbarPartStyle? = when (part) {
    NativeScrollbarPart.Root -> root
    NativeScrollbarPart.Viewport -> viewport
    NativeScrollbarPart.Content -> content
    NativeScrollbarPart.VerticalTrack -> verticalTrack
    NativeScrollbarPart.VerticalThumb -> verticalThumb
    NativeScrollbarPart.HorizontalTrack -> horizontalTrack
    NativeScrollbarPart.HorizontalThumb -> horizontalThumb
}

internal fun NativeScrollbarInteractions.resolve(part: NativeScrollbarPart): NativeInteractions? = when (part) {
    NativeScrollbarPart.Root -> root
    NativeScrollbarPart.Viewport -> viewport
    NativeScrollbarPart.Content -> content
    NativeScrollbarPart.VerticalTrack -> verticalTrack
    NativeScrollbarPart.VerticalThumb -> verticalThumb
    NativeScrollbarPart.HorizontalTrack -> horizontalTrack
    NativeScrollbarPart.HorizontalThumb -> horizontalThumb
}

internal fun nativeScrollbarPartState(
    part: NativeScrollbarPart,
    xScrollable: Boolean,
    verticalOverflow: Boolean,
    horizontalOverflow: Boolean,
    dragging: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeScrollbarPartState = NativeScrollbarPartState(
    part = part,
    state = NativePartState(hovered = hovered, pressed = pressed),
    xScrollable = xScrollable,
    verticalOverflow = verticalOverflow,
    horizontalOverflow = horizontalOverflow,
    dragging = dragging,
)

enum class NativeVirtualListPart { Root, Viewport, Item }

@Stable
data class NativeVirtualListPartScope(
    val part: NativeVirtualListPart,
    val key: Any? = null,
    val index: Int? = null,
)

@Stable
data class NativeVirtualListPartState(
    val scope: NativeVirtualListPartScope,
    val state: NativePartState,
    val dynamicSizing: Boolean,
    val scrolling: Boolean,
) {
    val part get() = scope.part
    val key get() = scope.key
    val index get() = scope.index
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeVirtualListPartStyle {
    @Composable fun resolve(state: NativeVirtualListPartState): Modifier
}

@Stable
fun interface NativeVirtualListPartInteractions {
    fun resolve(scope: NativeVirtualListPartScope): NativeInteractions?
}

@Immutable
data class NativeVirtualListStyle(
    val root: NativeVirtualListPartStyle? = null,
    val viewport: NativeVirtualListPartStyle? = null,
    val item: NativeVirtualListPartStyle? = null,
)

@Immutable
data class NativeVirtualListInteractions(
    val root: NativeVirtualListPartInteractions? = null,
    val viewport: NativeVirtualListPartInteractions? = null,
    val item: NativeVirtualListPartInteractions? = null,
)

internal fun NativeVirtualListStyle.resolve(part: NativeVirtualListPart): NativeVirtualListPartStyle? = when (part) {
    NativeVirtualListPart.Root -> root
    NativeVirtualListPart.Viewport -> viewport
    NativeVirtualListPart.Item -> item
}

internal fun NativeVirtualListInteractions.resolve(scope: NativeVirtualListPartScope): NativeInteractions? = when (scope.part) {
    NativeVirtualListPart.Root -> root?.resolve(scope)
    NativeVirtualListPart.Viewport -> viewport?.resolve(scope)
    NativeVirtualListPart.Item -> item?.resolve(scope)
}

internal fun nativeVirtualListPartState(
    scope: NativeVirtualListPartScope,
    dynamicSizing: Boolean,
    scrolling: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeVirtualListPartState = NativeVirtualListPartState(
    scope = scope,
    state = NativePartState(hovered = hovered, pressed = pressed),
    dynamicSizing = dynamicSizing,
    scrolling = scrolling,
)

enum class NativeSplitPart { Root, Pane1, Pane2, Trigger }

@Stable
data class NativeSplitPartState(
    val part: NativeSplitPart,
    val state: NativePartState,
    val direction: NativeSplitDirection,
    val dragging: Boolean,
) {
    val disabled get() = state.disabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeSplitPartStyle {
    @Composable fun resolve(state: NativeSplitPartState): Modifier
}

@Immutable
data class NativeSplitStyle(
    val root: NativeSplitPartStyle? = null,
    val pane1: NativeSplitPartStyle? = null,
    val pane2: NativeSplitPartStyle? = null,
    val trigger: NativeSplitPartStyle? = null,
)

@Immutable
data class NativeSplitInteractions(
    val root: NativeInteractions? = null,
    val pane1: NativeInteractions? = null,
    val pane2: NativeInteractions? = null,
    val trigger: NativeInteractions? = null,
)

internal fun NativeSplitStyle.resolve(part: NativeSplitPart): NativeSplitPartStyle? = when (part) {
    NativeSplitPart.Root -> root
    NativeSplitPart.Pane1 -> pane1
    NativeSplitPart.Pane2 -> pane2
    NativeSplitPart.Trigger -> trigger
}

internal fun NativeSplitInteractions.resolve(part: NativeSplitPart): NativeInteractions? = when (part) {
    NativeSplitPart.Root -> root
    NativeSplitPart.Pane1 -> pane1
    NativeSplitPart.Pane2 -> pane2
    NativeSplitPart.Trigger -> trigger
}

internal fun nativeSplitPartState(
    part: NativeSplitPart,
    direction: NativeSplitDirection,
    disabled: Boolean,
    dragging: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeSplitPartState = NativeSplitPartState(
    part = part,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
    ),
    direction = direction,
    dragging = dragging,
)

enum class NativeWatermarkPart { Root, Content, Overlay }

@Stable
data class NativeWatermarkPartState(
    val part: NativeWatermarkPart,
    val state: NativePartState,
    val fullscreen: Boolean,
    val image: Boolean,
    val selectable: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeWatermarkPartStyle {
    @Composable fun resolve(state: NativeWatermarkPartState): Modifier
}

@Immutable
data class NativeWatermarkStyle(
    val root: NativeWatermarkPartStyle? = null,
    val content: NativeWatermarkPartStyle? = null,
    val overlay: NativeWatermarkPartStyle? = null,
)

@Immutable
data class NativeWatermarkInteractions(
    val root: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val overlay: NativeInteractions? = null,
)

internal fun NativeWatermarkStyle.resolve(part: NativeWatermarkPart): NativeWatermarkPartStyle? = when (part) {
    NativeWatermarkPart.Root -> root
    NativeWatermarkPart.Content -> content
    NativeWatermarkPart.Overlay -> overlay
}

internal fun NativeWatermarkInteractions.resolve(part: NativeWatermarkPart): NativeInteractions? = when (part) {
    NativeWatermarkPart.Root -> root
    NativeWatermarkPart.Content -> content
    NativeWatermarkPart.Overlay -> overlay
}

internal fun nativeWatermarkPartState(
    part: NativeWatermarkPart,
    fullscreen: Boolean,
    image: Boolean,
    selectable: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeWatermarkPartState = NativeWatermarkPartState(
    part = part,
    state = NativePartState(hovered = hovered, pressed = pressed),
    fullscreen = fullscreen,
    image = image,
    selectable = selectable,
)

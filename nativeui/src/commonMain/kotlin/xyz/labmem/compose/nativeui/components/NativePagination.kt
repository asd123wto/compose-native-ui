@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.NativeResponsiveMode
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativePaginationTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.ceil

private val NativePaginationEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativePaginationQuickJumpMenuWidth = 60.dp
private const val NativePaginationQuickJumpHideDelayMillis = 100L
private val NativePaginationCompactMaxWidth = 560.dp
private val NativePaginationCondensedMaxWidth = 760.dp

private data class NativePaginationCustomizationContext(
    val style: NativePaginationStyle,
    val dispatcher: NativePartInteractionDispatcher<NativePaginationPartScope>,
    val hovered: MutableMap<NativePaginationPartScope, Boolean>,
    val simple: Boolean,
    val disabled: Boolean,
    val enabled: Boolean,
)

private val LocalNativePaginationCustomization = staticCompositionLocalOf<NativePaginationCustomizationContext?> { null }

/**
 * @author ltty
 */
enum class NativePaginationDisplaySection {
    Pages,
    SizePicker,
    QuickJumper,
}

/**
 * @author ltty
 */
enum class NativePaginationItemType {
    Page,
    FastBackward,
    FastForward,
    Previous,
    Next,
}

/**
 * @author ltty
 */
@Immutable
data class NativePaginationSizeOption(
    val label: String? = null,
    val value: Int,
    val disabled: Boolean = false,
)

/**
 * @author ltty
 */
@Immutable
data class NativePaginationInfo(
    val page: Int,
    val pageSize: Int,
    val pageCount: Int,
    val startIndex: Int,
    val endIndex: Int,
    val itemCount: Int,
)

/**
 * @author ltty
 */
@Immutable
data class NativePaginationLabelInfo(
    val type: NativePaginationItemType,
    val page: Int?,
    val active: Boolean,
)

/**
 * @author ltty
 */
@Immutable
data class NativePaginationPageItem(
    val type: NativePaginationItemType,
    val page: Int? = null,
    val active: Boolean = false,
    val mayBeFastBackward: Boolean = false,
    val mayBeFastForward: Boolean = false,
    val options: List<Int>? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativePaginationPageItemsInfo(
    val hasFastBackward: Boolean,
    val hasFastForward: Boolean,
    val fastBackwardTo: Int,
    val fastForwardTo: Int,
    val items: List<NativePaginationPageItem>,
)

internal data class NativePaginationResponsiveState(
    val simple: Boolean,
    val pageSlot: Int,
    val showSizePicker: Boolean,
    val showQuickJumper: Boolean,
    val scrollable: Boolean,
)

@Composable
fun NativePagination(
    modifier: Modifier = Modifier,
    simple: Boolean = false,
    page: Int? = null,
    defaultPage: Int = 1,
    itemCount: Int? = null,
    pageCount: Int? = null,
    defaultPageCount: Int = 1,
    showSizePicker: Boolean = false,
    pageSize: Int? = null,
    defaultPageSize: Int? = null,
    pageSizes: List<NativePaginationSizeOption> = listOf(NativePaginationSizeOption(value = 10)),
    showQuickJumper: Boolean = false,
    size: NativeSize = NativeSize.Medium,
    disabled: Boolean = false,
    pageSlot: Int = 9,
    responsive: NativeResponsiveMode = NativeResponsiveMode.Auto,
    displayOrder: List<NativePaginationDisplaySection> = listOf(
        NativePaginationDisplaySection.Pages,
        NativePaginationDisplaySection.SizePicker,
        NativePaginationDisplaySection.QuickJumper,
    ),
    showQuickJumpDropdown: Boolean = true,
    onUpdatePage: ((Int) -> Unit)? = null,
    onUpdatePageSize: ((Int) -> Unit)? = null,
    prefix: (@Composable (NativePaginationInfo) -> Unit)? = null,
    suffix: (@Composable (NativePaginationInfo) -> Unit)? = null,
    prev: (@Composable (NativePaginationInfo) -> Unit)? = null,
    next: (@Composable (NativePaginationInfo) -> Unit)? = null,
    goto: (@Composable () -> Unit)? = null,
    label: (@Composable (NativePaginationLabelInfo) -> Unit)? = null,
    itemSpacing: Dp? = null,
    style: NativePaginationStyle = NativePaginationStyle(),
    interactions: NativePaginationInteractions = NativePaginationInteractions(),
) {
    val safePageSizes = remember(pageSizes) {
        pageSizes
            .filter { it.value > 0 }
            .distinctBy { it.value }
            .ifEmpty { listOf(NativePaginationSizeOption(value = 10)) }
    }
    var innerPage by remember(defaultPage) { mutableIntStateOf(defaultPage.coerceAtLeast(1)) }
    var innerPageSize by remember(defaultPageSize, safePageSizes) {
        mutableIntStateOf(nativePaginationDefaultPageSize(defaultPageSize, safePageSizes))
    }
    val currentPageSize = (pageSize ?: innerPageSize).coerceAtLeast(1)
    val resolvedPageCount = nativePaginationPageCount(
        itemCount = itemCount,
        pageCount = pageCount,
        defaultPageCount = defaultPageCount,
        pageSize = currentPageSize,
    )
    val rawPage = page ?: innerPage
    val currentPage = rawPage.coerceIn(1, resolvedPageCount)
    LaunchedEffect(rawPage, currentPage, page) {
        if (page == null && rawPage != currentPage) {
            innerPage = currentPage
        }
    }
    val resolvedItemCount = itemCount ?: (resolvedPageCount * currentPageSize)
    val startIndex = (currentPage - 1) * currentPageSize
    val endIndex = if (resolvedItemCount <= 0) {
        -1
    } else {
        minOf(currentPage * currentPageSize - 1, resolvedItemCount - 1)
    }
    val info = NativePaginationInfo(
        page = currentPage,
        pageSize = currentPageSize,
        pageCount = resolvedPageCount,
        startIndex = startIndex,
        endIndex = endIndex,
        itemCount = resolvedItemCount,
    )
    var jumperValue by remember { mutableStateOf(currentPage.toString()) }
    LaunchedEffect(currentPage, simple) {
        jumperValue = currentPage.toString()
    }

    fun updatePage(next: Int) {
        if (disabled) return
        val safePage = next.coerceIn(1, resolvedPageCount)
        if (safePage == currentPage) return
        if (page == null) innerPage = safePage
        onUpdatePage?.invoke(safePage)
        if (simple) jumperValue = safePage.toString()
    }

    fun updatePageSize(next: Int) {
        if (disabled) return
        val safeSize = next.coerceAtLeast(1)
        if (safeSize == currentPageSize) return
        if (pageSize == null) innerPageSize = safeSize
        onUpdatePageSize?.invoke(safeSize)
        val nextPageCount = nativePaginationPageCount(
            itemCount = itemCount,
            pageCount = pageCount,
            defaultPageCount = defaultPageCount,
            pageSize = safeSize,
        )
        if (currentPage > nextPageCount) {
            updatePage(nextPageCount)
        }
    }

    fun commitJumper() {
        jumperValue.trim().toIntOrNull()?.let(::updatePage)
        jumperValue = currentPage.toString()
    }
    val rootScope = remember { NativePaginationPartScope(NativePaginationPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativePaginationPartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativePaginationStyle() || interactions != NativePaginationInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization && !disabled
        dispatcher.resolveInteractions = interactions::resolve
        dispatcher.isPartEnabled = { !disabled }
    }
    val rootState = nativePaginationPartState(
        scope = rootScope,
        simple = simple,
        disabled = disabled,
        selected = true,
        hovered = hoveredParts[rootScope] == true,
        pressed = dispatcher.pressedPart == rootScope,
    )

    NativeComponentInspection(
        component = "NativePagination",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "simple" to nativeInspectionBoolean(simple),
            "page" to nativeInspectionNumber(currentPage),
            "pageCount" to nativeInspectionNumber(resolvedPageCount),
        ),
    ) { inspectedModifier ->
    BoxWithConstraints(
        modifier = inspectedModifier.then(
            if (hasCustomization) {
                Modifier
                    .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                    .nativeFixedInteractionTarget(
                        part = rootScope,
                        dispatcher = dispatcher,
                        hovered = hoveredParts[rootScope] == true,
                        onHoverChange = { hoveredParts[rootScope] = it },
                    )
                    .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
            } else {
                Modifier
            },
        ),
    ) {
        val responsiveState = nativePaginationResolveResponsive(
            simple = simple,
            showSizePicker = showSizePicker,
            showQuickJumper = showQuickJumper,
            pageSlot = pageSlot,
            responsive = responsive,
            width = maxWidth,
        )
        val rowScrollState = rememberScrollState()
        val customization = remember(style, dispatcher, responsiveState.simple, disabled, hasCustomization) {
            NativePaginationCustomizationContext(
                style = style,
                dispatcher = dispatcher,
                hovered = hoveredParts,
                simple = responsiveState.simple,
                disabled = disabled,
                enabled = hasCustomization,
            )
        }
        CompositionLocalProvider(LocalNativePaginationCustomization provides customization) {
        Row(
            modifier = if (responsiveState.scrollable) {
                Modifier.fillMaxWidth().horizontalScroll(rowScrollState)
            } else {
                Modifier.wrapContentWidth()
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                itemSpacing ?: NativeThemeDefaults.semantic.pagination.itemMargin,
            ),
        ) {
            if (prefix != null) {
                Box(
                    modifier = nativePaginationPartModifier(
                        NativePaginationPartScope(NativePaginationPart.Prefix),
                        selected = false,
                    ),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    prefix(info)
                }
            }
            displayOrder.forEach { section ->
                when (section) {
                    NativePaginationDisplaySection.Pages -> {
                        NativePaginationPages(
                            currentPage = currentPage,
                            pageCount = resolvedPageCount,
                            simple = responsiveState.simple,
                            disabled = disabled,
                            size = size,
                            pageSlot = responsiveState.pageSlot,
                            showQuickJumpDropdown = showQuickJumpDropdown,
                            jumperValue = jumperValue,
                            onJumperValueChange = { jumperValue = it.filter(Char::isDigit) },
                            onJumperCommit = ::commitJumper,
                            onPage = ::updatePage,
                            info = info,
                            prev = prev,
                            next = next,
                            label = label,
                        )
                    }

                    NativePaginationDisplaySection.SizePicker -> {
                        if (!responsiveState.simple && responsiveState.showSizePicker) {
                            NativePaginationSizePicker(
                                options = safePageSizes,
                                value = currentPageSize,
                                size = size.smallerNativePaginationSize(),
                                disabled = disabled,
                                onUpdate = ::updatePageSize,
                            )
                        }
                    }

                    NativePaginationDisplaySection.QuickJumper -> {
                        if (!responsiveState.simple && responsiveState.showQuickJumper) {
                            NativePaginationQuickJumper(
                                value = jumperValue,
                                size = size.smallerNativePaginationSize(),
                                disabled = disabled,
                                goto = goto,
                                onValueChange = { jumperValue = it.filter(Char::isDigit) },
                                onCommit = ::commitJumper,
                            )
                        }
                    }
                }
            }
            if (suffix != null) {
                Box(
                    modifier = nativePaginationPartModifier(
                        NativePaginationPartScope(NativePaginationPart.Suffix),
                        selected = false,
                    ),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    suffix(info)
                }
            }
        }
        }
    }
    }
}

internal fun nativePaginationResolveResponsive(
    simple: Boolean,
    showSizePicker: Boolean,
    showQuickJumper: Boolean,
    pageSlot: Int,
    responsive: NativeResponsiveMode,
    width: Dp,
): NativePaginationResponsiveState {
    if (responsive == NativeResponsiveMode.Off) {
        return NativePaginationResponsiveState(
            simple = simple,
            pageSlot = pageSlot,
            showSizePicker = showSizePicker,
            showQuickJumper = showQuickJumper,
            scrollable = false,
        )
    }
    val compact = width < NativePaginationCompactMaxWidth
    val condensed = width < NativePaginationCondensedMaxWidth
    return NativePaginationResponsiveState(
        simple = simple || compact,
        pageSlot = if (condensed) pageSlot.coerceAtMost(5) else pageSlot,
        showSizePicker = showSizePicker && !condensed,
        showQuickJumper = showQuickJumper && !condensed,
        scrollable = condensed && !compact,
    )
}

fun nativePaginationSizeOptions(vararg values: Int): List<NativePaginationSizeOption> {
    return values.map { NativePaginationSizeOption(value = it) }
}

@Composable
private fun RowScope.NativePaginationPages(
    currentPage: Int,
    pageCount: Int,
    simple: Boolean,
    disabled: Boolean,
    size: NativeSize,
    pageSlot: Int,
    showQuickJumpDropdown: Boolean,
    jumperValue: String,
    onJumperValueChange: (String) -> Unit,
    onJumperCommit: () -> Unit,
    onPage: (Int) -> Unit,
    info: NativePaginationInfo,
    prev: (@Composable (NativePaginationInfo) -> Unit)?,
    next: (@Composable (NativePaginationInfo) -> Unit)?,
    label: (@Composable (NativePaginationLabelInfo) -> Unit)?,
) {
    NativePaginationItem(
        type = NativePaginationItemType.Previous,
        page = currentPage - 1,
        size = size,
        disabled = disabled || currentPage <= 1 || currentPage > pageCount,
        button = true,
        active = false,
        onClick = { onPage(currentPage - 1) },
        label = label,
    ) { _ ->
        if (prev != null) prev(info) else NativePaginationArrow(forward = false, size = size)
    }
    if (simple) {
        NativePaginationQuickInput(
            value = jumperValue,
            size = size.smallerNativePaginationSize(),
            disabled = disabled,
            onValueChange = onJumperValueChange,
            onCommit = onJumperCommit,
        )
        Text(
            text = "/",
            color = if (disabled) NativeThemeDefaults.semantic.pagination.jumperTextColorDisabled else NativeThemeDefaults.semantic.pagination.jumperTextColor,
            fontSize = NativeThemeDefaults.semantic.pagination.itemFontSize(size),
        )
        Text(
            text = pageCount.toString(),
            color = if (disabled) NativeThemeDefaults.semantic.pagination.jumperTextColorDisabled else NativeThemeDefaults.semantic.pagination.jumperTextColor,
            fontSize = NativeThemeDefaults.semantic.pagination.itemFontSize(size),
        )
    } else {
        val itemsInfo = remember(currentPage, pageCount, pageSlot, showQuickJumpDropdown) {
            nativePaginationCreatePageItemsInfo(currentPage, pageCount, pageSlot, showQuickJumpDropdown)
        }
        itemsInfo.items.forEach { item ->
            val target = when (item.type) {
                NativePaginationItemType.Page -> item.page ?: currentPage
                NativePaginationItemType.FastBackward -> itemsInfo.fastBackwardTo
                NativePaginationItemType.FastForward -> itemsInfo.fastForwardTo
                NativePaginationItemType.Previous,
                NativePaginationItemType.Next -> currentPage
            }
            if (
                !disabled &&
                showQuickJumpDropdown &&
                (item.type == NativePaginationItemType.FastBackward || item.type == NativePaginationItemType.FastForward) &&
                !item.options.isNullOrEmpty()
            ) {
                NativePaginationQuickJumpMenuItem(
                    item = item,
                    target = target,
                    size = size,
                    label = label,
                    onPage = onPage,
                )
            } else {
                NativePaginationItem(
                    type = item.type,
                    page = item.page,
                    size = size,
                    disabled = disabled,
                    button = false,
                    active = item.active,
                    onClick = { onPage(target) },
                    label = label,
                ) { hovered ->
                    when (item.type) {
                        NativePaginationItemType.Page -> Text(item.page?.toString().orEmpty())
                        NativePaginationItemType.FastBackward -> NativePaginationFastIcon(backward = true, size = size, active = hovered)
                        NativePaginationItemType.FastForward -> NativePaginationFastIcon(backward = false, size = size, active = hovered)
                        NativePaginationItemType.Previous,
                        NativePaginationItemType.Next -> Unit
                    }
                }
            }
        }
    }
    NativePaginationItem(
        type = NativePaginationItemType.Next,
        page = currentPage + 1,
        size = size,
        disabled = disabled || currentPage < 1 || currentPage >= pageCount,
        button = true,
        active = false,
        onClick = { onPage(currentPage + 1) },
        label = label,
    ) { _ ->
        if (next != null) next(info) else NativePaginationArrow(forward = true, size = size)
    }
}

@Composable
private fun NativePaginationSizePicker(
    options: List<NativePaginationSizeOption>,
    value: Int,
    size: NativeSize,
    disabled: Boolean,
    onUpdate: (Int) -> Unit,
) {
    val locale = NativeThemeDefaults.locale
    NativeTypedSelect(
        options = options.map {
            NativeTypedSelectOption(
                label = it.label ?: "${it.value} / ${locale.paginationSelectionSuffixText}",
                value = it.value,
                disabled = it.disabled,
            )
        },
        value = value,
        onValueChange = { next -> next?.let(onUpdate) },
        modifier = nativePaginationPartModifier(
            NativePaginationPartScope(NativePaginationPart.SizePicker),
            selected = true,
        ).width(NativeThemeDefaults.semantic.pagination.selectWidth),
        disabled = disabled,
        size = size,
        bordered = true,
        showCheckmark = false,
        consistentMenuWidth = false,
        fallbackOption = { raw ->
            NativeTypedSelectOption(
                label = "$raw / ${locale.paginationSelectionSuffixText}",
                value = raw,
            )
        },
    )
}

@Composable
private fun NativePaginationQuickJumper(
    value: String,
    size: NativeSize,
    disabled: Boolean,
    goto: (@Composable () -> Unit)?,
    onValueChange: (String) -> Unit,
    onCommit: () -> Unit,
) {
    Row(
        modifier = nativePaginationPartModifier(
            NativePaginationPartScope(NativePaginationPart.QuickJumper),
            selected = true,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NativeThemeDefaults.semantic.pagination.itemMargin),
    ) {
        if (goto != null) {
            goto()
        } else {
            Text(
                text = NativeThemeDefaults.locale.paginationGotoText,
                color = if (disabled) NativeThemeDefaults.semantic.pagination.jumperTextColorDisabled else NativeThemeDefaults.semantic.pagination.jumperTextColor,
                fontSize = NativeThemeDefaults.semantic.pagination.itemFontSize(size),
            )
        }
        NativePaginationQuickInput(
            value = value,
            size = size,
            disabled = disabled,
            onValueChange = onValueChange,
            onCommit = onCommit,
        )
    }
}

@Composable
private fun NativePaginationQuickInput(
    value: String,
    size: NativeSize,
    disabled: Boolean,
    onValueChange: (String) -> Unit,
    onCommit: () -> Unit,
) {
    NativeTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.width(NativeThemeDefaults.semantic.pagination.inputWidth),
        placeholder = "",
        size = size,
        disabled = disabled,
        clearable = false,
        showCount = false,
        textAlign = TextAlign.Center,
        contentHorizontalPadding = 6.dp,
        singleLine = true,
        onEnter = onCommit,
        onChange = { onCommit() },
    )
}

@Composable
private fun NativePaginationItem(
    type: NativePaginationItemType,
    page: Int?,
    size: NativeSize,
    disabled: Boolean,
    button: Boolean,
    active: Boolean,
    onClick: () -> Unit,
    label: (@Composable (NativePaginationLabelInfo) -> Unit)?,
    content: @Composable (hovered: Boolean) -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.pagination
    val itemSize = tokens.itemSize(size)
    val shape = RoundedCornerShape(tokens.itemBorderRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val interactive = !disabled
    val isButton = button
    val targetTextColor = when {
        disabled -> tokens.itemTextColorDisabled
        active -> tokens.itemTextColorActive
        pressed -> if (isButton) tokens.buttonIconColorPressed else tokens.itemTextColorPressed
        hovered -> if (isButton) tokens.buttonIconColorHover else tokens.itemTextColorHover
        else -> if (isButton) tokens.buttonIconColor else tokens.itemTextColor
    }
    val targetBorderColor = when {
        disabled && (active || button) -> tokens.itemBorderColorDisabled
        active -> tokens.itemBorderColorActive
        button && pressed -> tokens.buttonBorderColorPressed
        button && hovered -> tokens.buttonBorderColorHover
        button -> tokens.buttonBorderColor
        pressed -> tokens.itemBorderColorPressed
        hovered -> tokens.itemBorderColorHover
        else -> tokens.itemBorderColor
    }
    val disabledBackgroundIdle = tokens.itemColorDisabled.copy(alpha = 0f)
    val targetBackground = when {
        disabled && (active || button) -> tokens.itemColorDisabled
        active && hovered -> tokens.itemColorActiveHover.nativePaginationTransparentEndpoint(disabledBackgroundIdle)
        active -> tokens.itemColorActive.nativePaginationTransparentEndpoint(disabledBackgroundIdle)
        button && pressed -> tokens.buttonColorPressed.nativePaginationTransparentEndpoint(disabledBackgroundIdle)
        button && hovered -> tokens.buttonColorHover.nativePaginationTransparentEndpoint(disabledBackgroundIdle)
        button -> tokens.buttonColor.nativePaginationTransparentEndpoint(disabledBackgroundIdle)
        pressed -> tokens.itemColorPressed
        hovered -> tokens.itemColorHover
        else -> tokens.itemColor
    }
    val textColor by animateColorAsState(
        targetTextColor,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativePaginationEasing),
        label = "nativePaginationTextColor",
    )
    val borderColor by animateColorAsState(
        targetBorderColor,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativePaginationEasing),
        label = "nativePaginationBorderColor",
    )
    val backgroundColor by animateColorAsState(
        targetBackground,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativePaginationEasing),
        label = "nativePaginationBackground",
    )
    val partScope = remember(type, page) {
        NativePaginationPartScope(NativePaginationPart.Item, itemType = type, page = page)
    }
    val customization = LocalNativePaginationCustomization.current
    Box(
        modifier = nativePaginationPartModifier(partScope, selected = active, disabledOverride = disabled)
            .defaultMinSize(minWidth = itemSize, minHeight = itemSize)
            .clip(shape)
            .background(backgroundColor, shape)
            .border(1.dp, borderColor, shape)
            .pointerHoverIcon(nativeClickablePointerIcon(interactive))
            .clickable(
                enabled = interactive,
                indication = null,
                interactionSource = interactionSource,
                onClick = {
                    if (customization != null) {
                        customization.dispatcher.performClick(partScope, onClick)
                    } else {
                        onClick()
                    }
                },
            )
            .padding(horizontal = tokens.itemPaddingHorizontal),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.ProvideTextStyle(
            TextStyle(
                color = textColor,
                fontSize = tokens.itemFontSize(size),
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
            ),
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides textColor,
            ) {
                if (label != null && type != NativePaginationItemType.Previous && type != NativePaginationItemType.Next) {
                    label(NativePaginationLabelInfo(type = type, page = page, active = active))
                } else {
                    content(hovered)
                }
            }
        }
    }
}

@Composable
private fun nativePaginationPartModifier(
    scope: NativePaginationPartScope,
    selected: Boolean,
    disabledOverride: Boolean? = null,
): Modifier {
    val customization = LocalNativePaginationCustomization.current ?: return Modifier
    val disabled = disabledOverride ?: customization.disabled
    val hovered = customization.hovered[scope] == true
    val state = nativePaginationPartState(
        scope = scope,
        simple = customization.simple,
        disabled = disabled,
        selected = selected,
        hovered = hovered,
        pressed = customization.dispatcher.pressedPart == scope,
    )
    return (customization.style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativePagination",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = customization.dispatcher,
        state = state.state,
        hovered = hovered,
        onHoverChange = { customization.hovered[scope] = it },
        enabled = customization.enabled,
        stableKey = nativeInspectionCompositeKey(scope.itemType, scope.page),
        properties = nativeInspectionProperties(
            "itemType" to scope.itemType?.let(::nativeInspectionChoice),
            "page" to scope.page?.let(::nativeInspectionNumber),
            "simple" to nativeInspectionBoolean(customization.simple),
        ),
    )
}

@Composable
private fun NativePaginationQuickJumpMenuItem(
    item: NativePaginationPageItem,
    target: Int,
    size: NativeSize,
    label: (@Composable (NativePaginationLabelInfo) -> Unit)?,
    onPage: (Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = androidx.compose.ui.platform.LocalDensity.current
    var triggerHovered by remember { mutableStateOf(false) }
    var menuHovered by remember { mutableStateOf(false) }
    var menuVisible by remember { mutableStateOf(false) }
    var hideJob by remember { mutableStateOf<Job?>(null) }

    fun cancelHide() {
        hideJob?.cancel()
        hideJob = null
    }

    fun showMenu() {
        cancelHide()
        menuVisible = true
    }

    fun scheduleHide() {
        cancelHide()
        hideJob = scope.launch {
            delay(NativePaginationQuickJumpHideDelayMillis)
            if (!triggerHovered && !menuHovered) {
                menuVisible = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { cancelHide() }
    }

    LaunchedEffect(triggerHovered, menuHovered) {
        if (triggerHovered || menuHovered) {
            showMenu()
        } else {
            scheduleHide()
        }
    }

    val positionProvider: PopupPositionProvider = remember(density) {
        NativeFollowerPositionProvider(
            placement = NativePopupPlacement.Bottom,
            gapPx = with(density) { 4.dp.roundToPx() },
            marginPx = with(density) { 8.dp.roundToPx() },
        )
    }

    Box(
        modifier = Modifier
            .nativeOnPointerEvent(PointerEventType.Enter) { triggerHovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { triggerHovered = false },
    ) {
        NativePaginationItem(
            type = item.type,
            page = item.page,
            size = size,
            disabled = false,
            button = false,
            active = item.active,
            onClick = { onPage(target) },
            label = label,
        ) { hovered ->
            NativePaginationFastIcon(
                backward = item.type == NativePaginationItemType.FastBackward,
                size = size,
                active = hovered || menuVisible,
            )
        }
        NativePopupLayer(
            visible = menuVisible,
            popupPositionProvider = positionProvider,
            hiddenScale = 0.85f,
            focusable = false,
            dismissOnClickOutside = false,
            onDismissRequest = {
                menuVisible = false
                triggerHovered = false
                menuHovered = false
            },
        ) { motion ->
            NativePaginationQuickJumpMenu(
                options = item.options.orEmpty(),
                size = size,
                modifier = Modifier
                    .nativeOnPointerEvent(PointerEventType.Enter) { menuHovered = true }
                    .nativeOnPointerEvent(PointerEventType.Exit) { menuHovered = false }
                    .nativeOverlayScaleLayer(
                        motion = motion,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        shadowElevation = 6.dp,
                        shape = RoundedCornerShape(3.dp),
                        clip = true,
                        fadeSurface = true,
                    ),
                onSelect = { page ->
                    onPage(page)
                    menuVisible = false
                    triggerHovered = false
                    menuHovered = false
                },
            )
        }
    }
}

@Composable
private fun NativePaginationQuickJumpMenu(
    options: List<Int>,
    size: NativeSize,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit,
) {
    val selectTokens = NativeThemeDefaults.semantic.select
    val metrics = NativeThemeDefaults.metrics
    val itemHeight = when (size.smallerNativePaginationSize()) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val maxHeight = itemHeight * 4.6f + selectTokens.menuVerticalPadding * 2
    val menuHeight = minOf(
        itemHeight * options.size.toFloat() + selectTokens.menuVerticalPadding * 2,
        maxHeight,
    )
    val scrollState = rememberScrollState()
    val showScrollbar = scrollState.maxValue > 0
    var hovered by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .width(NativePaginationQuickJumpMenuWidth)
            .height(menuHeight)
            .background(selectTokens.menuBackground)
            .border(1.dp, selectTokens.menuBorder, RoundedCornerShape(3.dp))
            .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(menuHeight)
                .padding(vertical = selectTokens.menuVerticalPadding)
                .verticalScroll(scrollState),
        ) {
            options.forEach { option ->
                NativeInternalSelectOptionRow(
                    disabled = false,
                    pending = false,
                    itemHeight = itemHeight,
                    contentPaddingEnd = selectTokens.menuOptionHorizontalPadding,
                    onPending = {},
                    onClick = { onSelect(option) },
                ) {
                    Text(
                        text = option.toString(),
                        modifier = Modifier.fillMaxWidth(),
                        color = NativeThemeDefaults.palette.text,
                        fontSize = selectTokens.menuFontSizeSmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        if (showScrollbar) {
            NativeScrollStateVerticalScrollbar(
                state = scrollState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = 2.dp),
                visible = hovered,
            )
        }
    }
}

@Composable
private fun NativePaginationArrow(forward: Boolean, size: NativeSize) {
    val color = androidx.compose.material3.LocalContentColor.current
    val iconSize = NativeThemeDefaults.semantic.pagination.buttonIconSize(size)
    Canvas(modifier = Modifier.size(iconSize)) {
        drawPath(
            path = if (forward) nativePaginationForwardIconPath() else nativePaginationBackwardIconPath(),
            color = color,
        )
    }
}

@Composable
private fun NativePaginationFastIcon(backward: Boolean, size: NativeSize, active: Boolean) {
    val color = androidx.compose.material3.LocalContentColor.current
    val iconSize = NativeThemeDefaults.semantic.pagination.buttonIconSize(size)
    Canvas(modifier = Modifier.size(iconSize)) {
        if (active) {
            drawPath(
                path = if (backward) nativePaginationFastBackwardIconPath() else nativePaginationFastForwardIconPath(),
                color = color,
            )
        } else {
            nativePaginationDrawMoreIcon(color)
        }
    }
}

internal fun nativePaginationDefaultPageSize(
    defaultPageSize: Int?,
    pageSizes: List<NativePaginationSizeOption>,
): Int {
    return (defaultPageSize ?: pageSizes.firstOrNull()?.value ?: 10).coerceAtLeast(1)
}

internal fun nativePaginationPageCount(
    itemCount: Int?,
    pageCount: Int?,
    defaultPageCount: Int,
    pageSize: Int,
): Int {
    val safePageSize = pageSize.coerceAtLeast(1)
    return when {
        itemCount != null -> maxOf(1, ceil(itemCount.coerceAtLeast(0).toDouble() / safePageSize).toInt())
        pageCount != null -> maxOf(1, pageCount)
        else -> maxOf(1, defaultPageCount)
    }
}

internal fun nativePaginationCreatePageItemsInfo(
    currentPage: Int,
    pageCount: Int,
    pageSlot: Int,
    showQuickJumpDropdown: Boolean,
): NativePaginationPageItemsInfo {
    val safePageCount = pageCount.coerceAtLeast(1)
    val safeCurrent = currentPage.coerceIn(1, safePageCount)
    val safePageSlot = pageSlot.coerceAtLeast(5)
    var hasFastBackward = false
    var hasFastForward = false
    var fastBackwardTo = 1
    var fastForwardTo = safePageCount
    if (safePageCount == 1) {
        return NativePaginationPageItemsInfo(
            hasFastBackward = false,
            hasFastForward = false,
            fastBackwardTo = fastBackwardTo,
            fastForwardTo = fastForwardTo,
            items = listOf(
                NativePaginationPageItem(
                    type = NativePaginationItemType.Page,
                    page = 1,
                    active = safeCurrent == 1,
                ),
            ),
        )
    }
    if (safePageCount == 2) {
        return NativePaginationPageItemsInfo(
            hasFastBackward = false,
            hasFastForward = false,
            fastBackwardTo = fastBackwardTo,
            fastForwardTo = fastForwardTo,
            items = listOf(
                NativePaginationPageItem(
                    type = NativePaginationItemType.Page,
                    page = 1,
                    active = safeCurrent == 1,
                ),
                NativePaginationPageItem(
                    type = NativePaginationItemType.Page,
                    page = 2,
                    active = safeCurrent == 2,
                    mayBeFastBackward = true,
                ),
            ),
        )
    }
    val firstPage = 1
    val lastPage = safePageCount
    var middleStart = safeCurrent
    var middleEnd = safeCurrent
    val middleDelta = (safePageSlot - 5) / 2.0
    middleEnd += ceil(middleDelta).toInt()
    middleEnd = minOf(maxOf(middleEnd, firstPage + safePageSlot - 3), lastPage - 2)
    middleStart -= kotlin.math.floor(middleDelta).toInt()
    middleStart = maxOf(minOf(middleStart, lastPage - safePageSlot + 3), firstPage + 2)
    val leftSplit = middleStart > firstPage + 2
    val rightSplit = middleEnd < lastPage - 2
    val items = mutableListOf<NativePaginationPageItem>()
    items += NativePaginationPageItem(
        type = NativePaginationItemType.Page,
        page = 1,
        active = safeCurrent == 1,
    )
    if (leftSplit) {
        hasFastBackward = true
        fastBackwardTo = middleStart - 1
        items += NativePaginationPageItem(
            type = NativePaginationItemType.FastBackward,
            options = if (showQuickJumpDropdown) (firstPage + 1 until middleStart).toList() else null,
        )
    } else if (lastPage >= firstPage + 1) {
        items += NativePaginationPageItem(
            type = NativePaginationItemType.Page,
            page = firstPage + 1,
            active = safeCurrent == firstPage + 1,
            mayBeFastBackward = true,
        )
    }
    for (i in middleStart..middleEnd) {
        items += NativePaginationPageItem(
            type = NativePaginationItemType.Page,
            page = i,
            active = safeCurrent == i,
        )
    }
    if (rightSplit) {
        hasFastForward = true
        fastForwardTo = middleEnd + 1
        items += NativePaginationPageItem(
            type = NativePaginationItemType.FastForward,
            options = if (showQuickJumpDropdown) (middleEnd + 1 until lastPage).toList() else null,
        )
    } else if (middleEnd == lastPage - 2 && items.lastOrNull()?.page != lastPage - 1) {
        items += NativePaginationPageItem(
            type = NativePaginationItemType.Page,
            page = lastPage - 1,
            active = safeCurrent == lastPage - 1,
            mayBeFastForward = true,
        )
    }
    if (items.lastOrNull()?.page != lastPage) {
        items += NativePaginationPageItem(
            type = NativePaginationItemType.Page,
            page = lastPage,
            active = safeCurrent == lastPage,
        )
    }
    return NativePaginationPageItemsInfo(
        hasFastBackward = hasFastBackward,
        hasFastForward = hasFastForward,
        fastBackwardTo = fastBackwardTo,
        fastForwardTo = fastForwardTo,
        items = items,
    )
}

private fun NativeSize.smallerNativePaginationSize(): NativeSize {
    return when (this) {
        NativeSize.Large -> NativeSize.Medium
        NativeSize.Medium -> NativeSize.Small
        NativeSize.Small,
        NativeSize.Tiny -> NativeSize.Tiny
    }
}

private fun Color.nativePaginationTransparentEndpoint(endpoint: Color): Color {
    return if (alpha <= 0f) endpoint else this
}

private fun DrawScope.nativePaginationForwardIconPath(): Path = nativePaginationIconPath {
    moveTo(7.73271f, 4.20694f)
    cubicTo(8.03263f, 3.92125f, 8.50737f, 3.93279f, 8.79306f, 4.23271f)
    lineTo(13.7944f, 9.48318f)
    cubicTo(14.0703f, 9.77285f, 14.0703f, 10.2281f, 13.7944f, 10.5178f)
    lineTo(8.79306f, 15.7682f)
    cubicTo(8.50737f, 16.0681f, 8.03263f, 16.0797f, 7.73271f, 15.794f)
    cubicTo(7.43279f, 15.5083f, 7.42125f, 15.0336f, 7.70694f, 14.7336f)
    lineTo(12.2155f, 10.0005f)
    lineTo(7.70694f, 5.26729f)
    cubicTo(7.42125f, 4.96737f, 7.43279f, 4.49264f, 7.73271f, 4.20694f)
    close()
}

private fun DrawScope.nativePaginationBackwardIconPath(): Path = nativePaginationIconPath {
    moveTo(12.2674f, 15.793f)
    cubicTo(11.9675f, 16.0787f, 11.4927f, 16.0672f, 11.2071f, 15.7673f)
    lineTo(6.20572f, 10.5168f)
    cubicTo(5.9298f, 10.2271f, 5.9298f, 9.7719f, 6.20572f, 9.48223f)
    lineTo(11.2071f, 4.23177f)
    cubicTo(11.4927f, 3.93184f, 11.9675f, 3.92031f, 12.2674f, 4.206f)
    cubicTo(12.5673f, 4.49169f, 12.5789f, 4.96642f, 12.2932f, 5.26634f)
    lineTo(7.78458f, 9.99952f)
    lineTo(12.2932f, 14.7327f)
    cubicTo(12.5789f, 15.0326f, 12.5673f, 15.5074f, 12.2674f, 15.793f)
    close()
}

private fun DrawScope.nativePaginationFastBackwardIconPath(): Path = nativePaginationIconPath {
    moveTo(8.73171f, 16.7949f)
    cubicTo(9.03264f, 17.0795f, 9.50733f, 17.0663f, 9.79196f, 16.7654f)
    cubicTo(10.0766f, 16.4644f, 10.0634f, 15.9897f, 9.76243f, 15.7051f)
    lineTo(4.52339f, 10.75f)
    lineTo(17.2471f, 10.75f)
    cubicTo(17.6613f, 10.75f, 17.9971f, 10.4142f, 17.9971f, 10f)
    cubicTo(17.9971f, 9.58579f, 17.6613f, 9.25f, 17.2471f, 9.25f)
    lineTo(4.52112f, 9.25f)
    lineTo(9.76243f, 4.29275f)
    cubicTo(10.0634f, 4.00812f, 10.0766f, 3.53343f, 9.79196f, 3.2325f)
    cubicTo(9.50733f, 2.93156f, 9.03264f, 2.91834f, 8.73171f, 3.20297f)
    lineTo(2.31449f, 9.27241f)
    cubicTo(2.14819f, 9.4297f, 2.04819f, 9.62981f, 2.01448f, 9.8386f)
    cubicTo(2.00308f, 9.89058f, 1.99707f, 9.94459f, 1.99707f, 10f)
    cubicTo(1.99707f, 10.0576f, 2.00356f, 10.1137f, 2.01585f, 10.1675f)
    cubicTo(2.05084f, 10.3733f, 2.15039f, 10.5702f, 2.31449f, 10.7254f)
    lineTo(8.73171f, 16.7949f)
    close()
}

private fun DrawScope.nativePaginationFastForwardIconPath(): Path = nativePaginationIconPath {
    moveTo(11.2654f, 3.20511f)
    cubicTo(10.9644f, 2.92049f, 10.4897f, 2.93371f, 10.2051f, 3.23464f)
    cubicTo(9.92049f, 3.53558f, 9.93371f, 4.01027f, 10.2346f, 4.29489f)
    lineTo(15.4737f, 9.25f)
    lineTo(2.75f, 9.25f)
    cubicTo(2.33579f, 9.25f, 2f, 9.58579f, 2f, 10.000001f)
    cubicTo(2f, 10.4142f, 2.33579f, 10.75f, 2.75f, 10.75f)
    lineTo(15.476f, 10.75f)
    lineTo(10.2346f, 15.7073f)
    cubicTo(9.93371f, 15.9919f, 9.92049f, 16.4666f, 10.2051f, 16.7675f)
    cubicTo(10.4897f, 17.0684f, 10.9644f, 17.0817f, 11.2654f, 16.797f)
    lineTo(17.6826f, 10.7276f)
    cubicTo(17.8489f, 10.5703f, 17.9489f, 10.3702f, 17.9826f, 10.1614f)
    cubicTo(17.994f, 10.1094f, 18f, 10.0554f, 18f, 10.000001f)
    cubicTo(18f, 9.94241f, 17.9935f, 9.88633f, 17.9812f, 9.83246f)
    cubicTo(17.9462f, 9.62667f, 17.8467f, 9.42976f, 17.6826f, 9.27455f)
    lineTo(11.2654f, 3.20511f)
    close()
}

private fun DrawScope.nativePaginationDrawMoreIcon(color: Color) {
    val scaleX = size.width / 16f
    val scaleY = size.height / 16f
    val radius = minOf(scaleX, scaleY)
    listOf(4f, 8f, 12f).forEach { x ->
        drawCircle(
            color = color,
            radius = radius,
            center = Offset(x * scaleX, 8f * scaleY),
        )
    }
}

private fun DrawScope.nativePaginationIconPath(
    viewBoxWidth: Float = 20f,
    viewBoxHeight: Float = 20f,
    build: NativePaginationPathBuilder.() -> Unit,
): Path {
    val path = Path()
    NativePaginationPathBuilder(
        path = path,
        scaleX = size.width / viewBoxWidth,
        scaleY = size.height / viewBoxHeight,
    ).build()
    return path
}

private class NativePaginationPathBuilder(
    private val path: Path,
    private val scaleX: Float,
    private val scaleY: Float,
) {
    fun moveTo(x: Float, y: Float) {
        path.moveTo(x * scaleX, y * scaleY)
    }

    fun lineTo(x: Float, y: Float) {
        path.lineTo(x * scaleX, y * scaleY)
    }

    fun cubicTo(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
        path.cubicTo(x1 * scaleX, y1 * scaleY, x2 * scaleX, y2 * scaleY, x3 * scaleX, y3 * scaleY)
    }

    fun close() {
        path.close()
    }
}

private fun NativePaginationTokens.itemSize(size: NativeSize): Dp {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> itemSizeSmall
        NativeSize.Medium -> itemSizeMedium
        NativeSize.Large -> itemSizeLarge
    }
}

private fun NativePaginationTokens.itemFontSize(size: NativeSize): TextUnit {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> itemFontSizeSmall
        NativeSize.Medium -> itemFontSizeMedium
        NativeSize.Large -> itemFontSizeLarge
    }
}

private fun NativePaginationTokens.buttonIconSize(size: NativeSize): Dp {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> buttonIconSizeSmall
        NativeSize.Medium -> buttonIconSizeMedium
        NativeSize.Large -> buttonIconSizeLarge
    }
}

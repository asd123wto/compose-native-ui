@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeFloatButtonTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.min

private val NativeFloatButtonEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private const val NativeFloatButtonHoverCloseDelayMillis = 100L
private val NativeFloatButtonShadowOffsetY = 2.dp

/**
 * [NativeFloatButton] 和 [NativeFloatButtonGroup] 使用的按钮形状。
 *
 * @author ltty
 */
enum class NativeFloatButtonShape {
    Circle,
    Square,
}

/**
 * 悬浮按钮类型，对齐 Naive UI 的 default / primary。
 *
 * @author ltty
 */
enum class NativeFloatButtonType {
    Default,
    Primary,
}

/**
 * 悬浮按钮定位方式。
 *
 * Compose 没有 CSS viewport 级 fixed 定位。Absolute 和 Fixed 会在最近的
 * 有界父容器内解析；需要窗口级悬浮时，把组件放在应用根部的有界容器里。
 * @author ltty
 */
enum class NativeFloatButtonPosition {
    Relative,
    Absolute,
    Fixed,
}

/**
 * 菜单触发方式；Hover 会在指针从按钮移入菜单时保持菜单打开。
 *
 * @author ltty
 */
enum class NativeFloatButtonMenuTrigger {
    Hover,
    Click,
}

/**
 * [NativeFloatButtonPosition] 为 Absolute 或 Fixed 时使用的边缘偏移。
 *
 * @author ltty
 */
@Stable
data class NativeFloatButtonPlacement(
    val left: Dp? = null,
    val right: Dp? = null,
    val top: Dp? = null,
    val bottom: Dp? = null,
)

private class NativeFloatButtonGroupContext(val shape: NativeFloatButtonShape) {
    private val items = mutableStateListOf<Any>()

    fun register(key: Any) {
        if (items.none { it === key }) items.add(key)
    }

    fun unregister(key: Any) {
        items.removeAll { it === key }
    }

    fun indexOf(key: Any): Int = items.indexOfFirst { it === key }

    val count: Int
        get() = items.size
}

private val LocalNativeFloatButtonGroupContext =
    staticCompositionLocalOf<NativeFloatButtonGroupContext?> { null }
private val LocalNativeFloatButtonMenuContext = staticCompositionLocalOf { false }

/**
 * 对齐 Naive UI `n-float-button` 的悬浮按钮。
 *
 * 默认 slot 通常放图标，[descriptionContent] 对应 Naive UI 的 description slot，
 * [menu] 对应可折叠菜单 slot。菜单使用 Compose [Popup] 渲染，避免子按钮超出
 * 主按钮边界后被裁剪或无法点击。
 */
@Composable
fun NativeFloatButton(
    modifier: Modifier = Modifier,
    width: Dp = NativeThemeDefaults.semantic.floatButton.width,
    height: Dp = NativeThemeDefaults.semantic.floatButton.height,
    left: Dp? = null,
    right: Dp? = null,
    top: Dp? = null,
    bottom: Dp? = null,
    shape: NativeFloatButtonShape = NativeFloatButtonShape.Circle,
    position: NativeFloatButtonPosition = NativeFloatButtonPosition.Fixed,
    type: NativeFloatButtonType = NativeFloatButtonType.Default,
    menuTrigger: NativeFloatButtonMenuTrigger? = null,
    showMenu: Boolean? = null,
    onUpdateShowMenu: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    description: String? = null,
    descriptionContent: (@Composable () -> Unit)? = null,
    menu: (@Composable ColumnScope.() -> Unit)? = null,
    style: NativeFloatButtonStyle = NativeFloatButtonStyle(),
    interactions: NativeFloatButtonInteractions = NativeFloatButtonInteractions(),
    content: @Composable BoxScope.() -> Unit = {},
) {
    val placement = remember(left, right, top, bottom) {
        NativeFloatButtonPlacement(left = left, right = right, top = top, bottom = bottom)
    }
    NativeFloatButtonInternal(
        modifier = modifier,
        width = width,
        height = height,
        placement = placement,
        shape = shape,
        position = position,
        type = type,
        menuTrigger = menuTrigger,
        showMenu = showMenu,
        onUpdateShowMenu = onUpdateShowMenu,
        onClick = onClick,
        description = description,
        descriptionContent = descriptionContent,
        menu = menu,
        style = style,
        interactions = interactions,
        content = content,
    )
}

/**
 * 对齐 Naive UI `n-float-button-group` 的悬浮按钮组。
 *
 * Square 形态共享一层背景、阴影和分隔线；Circle 形态保留按钮之间的垂直间距
 * 和独立阴影。组内按钮会自动继承组的 [shape]。
 */
@Composable
fun NativeFloatButtonGroup(
    modifier: Modifier = Modifier,
    left: Dp? = null,
    right: Dp? = null,
    top: Dp? = null,
    bottom: Dp? = null,
    shape: NativeFloatButtonShape = NativeFloatButtonShape.Circle,
    position: NativeFloatButtonPosition = NativeFloatButtonPosition.Fixed,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.floatButton
    val context = remember(shape) { NativeFloatButtonGroupContext(shape) }
    val placement = remember(left, right, top, bottom) {
        NativeFloatButtonPlacement(left = left, right = right, top = top, bottom = bottom)
    }
    val groupShape = shape.toShape(tokens)
    val baseModifier = modifier.then(
        if (shape == NativeFloatButtonShape.Square) {
            Modifier
                .nativeFloatButtonSoftShadow(
                    blurRadius = tokens.shadowElevation,
                    color = tokens.shadowColor,
                    shape = shape,
                    squareRadius = tokens.borderRadiusSquare,
                )
                .background(tokens.groupColor, groupShape)
        } else {
            Modifier
        },
    )

    CompositionLocalProvider(LocalNativeFloatButtonGroupContext provides context) {
        NativeFloatButtonPositionBox(
            modifier = Modifier,
            position = position,
            placement = placement,
        ) {
            Column(
                modifier = baseModifier,
                verticalArrangement = if (shape == NativeFloatButtonShape.Circle) {
                    Arrangement.spacedBy(tokens.menuGap)
                } else {
                    Arrangement.spacedBy(0.dp)
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content,
            )
        }
    }
}

@Composable
private fun NativeFloatButtonInternal(
    modifier: Modifier,
    width: Dp,
    height: Dp,
    placement: NativeFloatButtonPlacement,
    shape: NativeFloatButtonShape,
    position: NativeFloatButtonPosition,
    type: NativeFloatButtonType,
    menuTrigger: NativeFloatButtonMenuTrigger?,
    showMenu: Boolean?,
    onUpdateShowMenu: ((Boolean) -> Unit)?,
    onClick: (() -> Unit)?,
    description: String?,
    descriptionContent: (@Composable () -> Unit)?,
    menu: (@Composable ColumnScope.() -> Unit)?,
    style: NativeFloatButtonStyle,
    interactions: NativeFloatButtonInteractions,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.floatButton
    val groupContext = LocalNativeFloatButtonGroupContext.current
    val inGroup = groupContext != null
    val inMenu = LocalNativeFloatButtonMenuContext.current
    val effectiveShape = groupContext?.shape ?: shape
    val itemKey = remember { Any() }
    DisposableEffect(groupContext, itemKey) {
        groupContext?.register(itemKey)
        onDispose {
            groupContext?.unregister(itemKey)
        }
    }
    val indexInGroup = groupContext?.indexOf(itemKey) ?: -1
    val groupCount = groupContext?.count ?: 0

    var innerShowMenu by remember { mutableStateOf(false) }
    val mergedShowMenu = showMenu ?: innerShowMenu
    fun updateShowMenu(next: Boolean) {
        if (showMenu == null) innerShowMenu = next
        onUpdateShowMenu?.invoke(next)
    }
    val menuScope = rememberCoroutineScope()
    var buttonHoveredForMenu by remember { mutableStateOf(false) }
    var menuHoveredForMenu by remember { mutableStateOf(false) }
    var hideMenuJob by remember { mutableStateOf<Job?>(null) }
    fun cancelHoverHide() {
        hideMenuJob?.cancel()
        hideMenuJob = null
    }
    fun showMenuFromHover() {
        cancelHoverHide()
        updateShowMenu(true)
    }
    fun scheduleHoverHide() {
        cancelHoverHide()
        hideMenuJob = menuScope.launch {
            delay(NativeFloatButtonHoverCloseDelayMillis)
            if (!buttonHoveredForMenu && !menuHoveredForMenu) {
                updateShowMenu(false)
            }
            hideMenuJob = null
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            hideMenuJob?.cancel()
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val targetElevation = when {
        inGroup && effectiveShape == NativeFloatButtonShape.Square -> 0.dp
        pressed -> tokens.shadowElevationHover
        hovered -> tokens.shadowElevationHover
        else -> tokens.shadowElevation
    }
    val targetShadowColorAlpha = when {
        pressed -> tokens.shadowColorPressed
        hovered -> tokens.shadowColorHover
        else -> tokens.shadowColor
    }.alpha
    val animatedShadowBlur by animateFloatAsState(
        targetValue = targetElevation.value,
        animationSpec = tween(durationMillis = 300, easing = NativeFloatButtonEasing),
        label = "native-float-button-shadow-blur",
    )
    val animatedShadowAlpha by animateFloatAsState(
        targetValue = targetShadowColorAlpha,
        animationSpec = tween(durationMillis = 300, easing = NativeFloatButtonEasing),
        label = "native-float-button-shadow-alpha",
    )
    val shapeObject = effectiveShape.toShape(tokens, inGroup = inGroup, index = indexInGroup, count = groupCount)
    val baseColor = if (inGroup && effectiveShape == NativeFloatButtonShape.Square) {
        Color.Transparent
    } else when (type) {
        NativeFloatButtonType.Default -> tokens.color
        NativeFloatButtonType.Primary -> tokens.colorPrimary
    }
    val contentColor = when (type) {
        NativeFloatButtonType.Default -> tokens.textColor
        NativeFloatButtonType.Primary -> tokens.textColorPrimary
    }
    // Naive square group keeps child buttons transparent and restores a 4px inset fill for per-item hover.
    val squareGroupFillTarget = if (inGroup && effectiveShape == NativeFloatButtonShape.Square) {
        when (type) {
            NativeFloatButtonType.Default -> when {
                pressed -> tokens.colorPressed
                hovered -> tokens.colorHover
                else -> tokens.colorHover.copy(alpha = 0f)
            }
            NativeFloatButtonType.Primary -> when {
                pressed -> tokens.colorPrimaryPressed
                hovered -> tokens.colorPrimaryHover
                else -> tokens.colorPrimary
            }
        }
    } else {
        Color.Transparent
    }
    val squareGroupFillColor by animateColorAsState(
        targetValue = squareGroupFillTarget,
        animationSpec = tween(durationMillis = 300, easing = NativeFloatButtonEasing),
        label = "native-float-button-square-group-fill",
    )
    val menuProgress by animateFloatAsState(
        targetValue = if (mergedShowMenu) 1f else 0f,
        animationSpec = tween(durationMillis = 300, easing = NativeFloatButtonEasing),
        label = "native-float-button-menu",
    )
    val bodyScale = 1f - menuProgress * 0.25f
    val bodyAlpha = 1f - menuProgress
    val closeScale = 0.75f + menuProgress * 0.25f
    val dispatcher = remember { NativePartInteractionDispatcher(NativeFloatButtonPart.Root) }
    val hoveredParts = remember { mutableStateMapOf<NativeFloatButtonPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeFloatButtonStyle() || interactions != NativeFloatButtonInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }

    val hoverModifier = if (menuTrigger == NativeFloatButtonMenuTrigger.Hover) {
        Modifier.nativeOnPointerEvent(PointerEventType.Enter) {
            buttonHoveredForMenu = true
            showMenuFromHover()
        }.nativeOnPointerEvent(PointerEventType.Exit) {
            buttonHoveredForMenu = false
            scheduleHoverHide()
        }
    } else {
        Modifier
    }
    val clickModifier = Modifier.clickable(
        interactionSource = interactionSource,
        indication = null,
    ) {
        dispatcher.performClick(NativeFloatButtonPart.Body) {
            if (menuTrigger == NativeFloatButtonMenuTrigger.Click) {
                updateShowMenu(!mergedShowMenu)
            }
            onClick?.invoke()
        }
    }
    val buttonModifier = Modifier
        .requiredWidth(width)
        .defaultMinSize(minHeight = height)
        .then(
            if (animatedShadowBlur > 0f && animatedShadowAlpha > 0f) {
                Modifier.nativeFloatButtonSoftShadow(
                    blurRadius = animatedShadowBlur.dp,
                    color = Color.Black.copy(alpha = animatedShadowAlpha),
                    shape = effectiveShape,
                    squareRadius = tokens.borderRadiusSquare,
                )
            } else {
                Modifier
            },
        )
        .drawBehind {
            drawRoundRect(
                color = baseColor,
                cornerRadius = shapeObject.toCornerRadius(size, tokens.borderRadiusSquare.toPx()),
            )
            if (squareGroupFillColor.alpha > 0f) {
                val inset = 4.dp.toPx()
                val fillSize = Size(
                    width = (size.width - inset * 2f).coerceAtLeast(0f),
                    height = (size.height - inset * 2f).coerceAtLeast(0f),
                )
                drawRoundRect(
                    color = squareGroupFillColor,
                    topLeft = Offset(inset, inset),
                    size = fillSize,
                    cornerRadius = CornerRadius(tokens.borderRadiusSquare.toPx(), tokens.borderRadiusSquare.toPx()),
                )
            }
        }
        .hoverable(interactionSource)
        .pointerHoverIcon(nativeClickablePointerIcon(true))
        .then(hoverModifier)
        .then(clickModifier)

    NativeFloatButtonPositionBox(
        modifier = modifier,
        position = if (inGroup || inMenu) NativeFloatButtonPosition.Relative else position,
        placement = placement,
    ) {
        val rootState = nativeFloatButtonPartState(
            part = NativeFloatButtonPart.Root,
            type = type,
            shape = effectiveShape,
            menuOpen = mergedShowMenu,
            hovered = hoveredParts[NativeFloatButtonPart.Root] == true,
            pressed = dispatcher.pressedPart == NativeFloatButtonPart.Root,
        )
        NativeComponentInspection(
            component = "NativeFloatButton",
            modifier = style.root?.resolve(rootState) ?: Modifier,
            state = rootState.state,
            properties = nativeInspectionProperties(
                "type" to nativeInspectionChoice(type),
                "shape" to nativeInspectionChoice(effectiveShape),
                "menuOpen" to nativeInspectionBoolean(mergedShowMenu),
            ),
        ) { inspectedModifier ->
        Box(
            modifier = inspectedModifier
                .requiredWidth(width)
                .defaultMinSize(minHeight = height)
                .then(
                    if (hasCustomization) {
                        Modifier
                            .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                            .nativeFixedInteractionTarget(
                                part = NativeFloatButtonPart.Root,
                                dispatcher = dispatcher,
                                hovered = hoveredParts[NativeFloatButtonPart.Root] == true,
                                onHoverChange = { hoveredParts[NativeFloatButtonPart.Root] = it },
                            )
                            .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            if (menuTrigger != null && menu != null) {
                NativeFloatButtonMenuPopup(
                    visible = menuProgress > 0.01f,
                    progress = menuProgress,
                    tokens = tokens,
                    focusable = menuTrigger == NativeFloatButtonMenuTrigger.Click,
                    onDismissRequest = { updateShowMenu(false) },
                    onPointerEnter = if (menuTrigger == NativeFloatButtonMenuTrigger.Hover) {
                        {
                            menuHoveredForMenu = true
                            showMenuFromHover()
                        }
                    } else {
                        null
                    },
                    onPointerExit = if (menuTrigger == NativeFloatButtonMenuTrigger.Hover) {
                        {
                            menuHoveredForMenu = false
                            scheduleHoverHide()
                        }
                    } else {
                        null
                    },
                    menu = menu,
                    type = type,
                    shape = effectiveShape,
                    style = style,
                    interactions = interactions,
                    hasCustomization = hasCustomization,
                )
            }
            Box(
                modifier = nativeFloatButtonPartModifier(
                    part = NativeFloatButtonPart.Body,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hoveredParts,
                    type = type,
                    shape = effectiveShape,
                    menuOpen = mergedShowMenu,
                    enabled = hasCustomization,
                ).then(buttonModifier),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides contentColor) {
                    ProvideTextStyle(
                        LocalTextStyle.current.merge(
                            TextStyle(
                                color = contentColor,
                                fontSize = tokens.fontSize,
                                textAlign = TextAlign.Center,
                            ),
                        ),
                    ) {
                        NativeFloatButtonBody(
                            menuProgress = menuProgress,
                            bodyScale = bodyScale,
                            bodyAlpha = bodyAlpha,
                            closeScale = closeScale,
                            width = width,
                            minHeight = height,
                            menuTrigger = menuTrigger,
                            tokens = tokens,
                            contentColor = contentColor,
                            description = description,
                            descriptionContent = descriptionContent,
                            content = content,
                            style = style,
                            dispatcher = dispatcher,
                            hoveredParts = hoveredParts,
                            type = type,
                            shape = effectiveShape,
                            menuOpen = mergedShowMenu,
                            hasCustomization = hasCustomization,
                        )
                    }
                }
                if (inGroup && effectiveShape == NativeFloatButtonShape.Square && indexInGroup < groupCount - 1) {
                    Spacer(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .height(1.dp)
                            .width(width)
                            .background(tokens.groupButtonBorderColor),
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun NativeFloatButtonMenuPopup(
    visible: Boolean,
    progress: Float,
    tokens: NativeFloatButtonTokens,
    focusable: Boolean,
    onDismissRequest: () -> Unit,
    onPointerEnter: (() -> Unit)?,
    onPointerExit: (() -> Unit)?,
    type: NativeFloatButtonType,
    shape: NativeFloatButtonShape,
    style: NativeFloatButtonStyle,
    interactions: NativeFloatButtonInteractions,
    hasCustomization: Boolean,
    menu: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    Popup(
        popupPositionProvider = NativeFloatButtonMenuPositionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(
            focusable = focusable,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            clippingEnabled = false,
        ),
    ) {
        val dispatcher = remember { NativePartInteractionDispatcher(NativeFloatButtonPart.Menu) }
        var hovered by remember { mutableStateOf(false) }
        val customizationScope = rememberCoroutineScope()
        val touchSlop = LocalViewConfiguration.current.touchSlop
        SideEffect {
            dispatcher.enabled = hasCustomization
            dispatcher.resolveInteractions = interactions::resolve
        }
        val state = nativeFloatButtonPartState(
            part = NativeFloatButtonPart.Menu,
            type = type,
            shape = shape,
            menuOpen = visible,
            hovered = hovered,
            pressed = dispatcher.pressedPart == NativeFloatButtonPart.Menu,
        )
        NativeIndependentInspectionRoot(kind = "NativeFloatButtonMenu") {
        CompositionLocalProvider(LocalNativeFloatButtonMenuContext provides true) {
            Box(
                modifier = (style.menu?.resolve(state) ?: Modifier)
                    .nativeFixedPart(
                        component = "NativeFloatButton",
                        partName = nativeInspectionPartName(NativeFloatButtonPart.Menu),
                        part = NativeFloatButtonPart.Menu,
                        dispatcher = dispatcher,
                        state = state.state,
                        hovered = hovered,
                        onHoverChange = { hovered = it },
                        enabled = hasCustomization,
                        properties = nativeInspectionProperties(
                            "type" to nativeInspectionChoice(type),
                            "shape" to nativeInspectionChoice(shape),
                            "menuOpen" to nativeInspectionBoolean(visible),
                        ),
                    )
                    .then(
                        if (hasCustomization) {
                            Modifier
                                .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                                .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                                .nativeOnPointerEvent(PointerEventType.Release) {
                                    dispatcher.performPointerClickUnless(emptySet())
                                }
                        } else {
                            Modifier
                        },
                    )
                    .then(
                        if (onPointerEnter != null || onPointerExit != null) {
                            Modifier
                                .nativeOnPointerEvent(PointerEventType.Enter) { onPointerEnter?.invoke() }
                                .nativeOnPointerEvent(PointerEventType.Exit) { onPointerExit?.invoke() }
                        } else {
                            Modifier
                        },
                    )
                    .padding(top = tokens.menuHiddenOffset, bottom = tokens.menuGap),
            ) {
                // Naive 只把菜单从最终位置向下移动 8px；Popup 本身保持稳定，避免 hover 命中区域跟着动画抖动。
                Column(
                    modifier = Modifier
                        .offset(y = tokens.menuHiddenOffset * (1f - progress))
                        .alpha(progress),
                    verticalArrangement = Arrangement.spacedBy(tokens.menuGap),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    menu()
                }
            }
        }
        }
    }
}

private object NativeFloatButtonMenuPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: androidx.compose.ui.unit.IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val centerX = anchorBounds.left + anchorBounds.width / 2
        val x = centerX - popupContentSize.width / 2
        return IntOffset(
            x = x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
            y = (anchorBounds.top - popupContentSize.height)
                .coerceAtMost(windowSize.height - popupContentSize.height),
        )
    }
}

@Composable
private fun NativeFloatButtonBody(
    menuProgress: Float,
    bodyScale: Float,
    bodyAlpha: Float,
    closeScale: Float,
    width: Dp,
    minHeight: Dp,
    menuTrigger: NativeFloatButtonMenuTrigger?,
    tokens: NativeFloatButtonTokens,
    contentColor: Color,
    description: String?,
    descriptionContent: (@Composable () -> Unit)?,
    style: NativeFloatButtonStyle,
    dispatcher: NativePartInteractionDispatcher<NativeFloatButtonPart>,
    hoveredParts: MutableMap<NativeFloatButtonPart, Boolean>,
    type: NativeFloatButtonType,
    shape: NativeFloatButtonShape,
    menuOpen: Boolean,
    hasCustomization: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        Modifier
            .requiredWidth(width)
            .defaultMinSize(minHeight = minHeight),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(PaddingValues(horizontal = tokens.bodyPaddingHorizontal, vertical = tokens.bodyPaddingVertical))
                .scale(bodyScale)
                .alpha(bodyAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(tokens.bodyGap),
        ) {
            Box(
                modifier = nativeFloatButtonPartModifier(
                    part = NativeFloatButtonPart.Icon,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hoveredParts,
                    type = type,
                    shape = shape,
                    menuOpen = menuOpen,
                    enabled = hasCustomization,
                ),
                contentAlignment = Alignment.Center,
            ) {
                content()
            }
            NativeFloatButtonDescription(
                description = description,
                descriptionContent = descriptionContent,
                tokens = tokens,
                contentColor = contentColor,
                modifier = nativeFloatButtonPartModifier(
                    part = NativeFloatButtonPart.Description,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hoveredParts,
                    type = type,
                    shape = shape,
                    menuOpen = menuOpen,
                    enabled = hasCustomization,
                ),
            )
        }
        if (menuTrigger != null) {
            NativeFloatButtonCloseIcon(
                modifier = nativeFloatButtonPartModifier(
                    part = NativeFloatButtonPart.Close,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hoveredParts,
                    type = type,
                    shape = shape,
                    menuOpen = menuOpen,
                    enabled = hasCustomization,
                ).matchParentSize()
                    .scale(closeScale)
                    .alpha(menuProgress),
                color = contentColor,
            )
        }
    }
}

@Composable
private fun NativeFloatButtonDescription(
    description: String?,
    descriptionContent: (@Composable () -> Unit)?,
    tokens: NativeFloatButtonTokens,
    contentColor: Color,
    modifier: Modifier,
) {
    if (description == null && descriptionContent == null) return
    Box(modifier = modifier) {
    ProvideTextStyle(
        LocalTextStyle.current.merge(
            TextStyle(
                color = contentColor,
                fontSize = tokens.descriptionFontSize,
                lineHeight = tokens.descriptionLineHeight,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
            ),
        ),
    ) {
        if (descriptionContent != null) {
            descriptionContent()
        } else {
            Text(
                text = description.orEmpty(),
                textAlign = TextAlign.Center,
            )
        }
    }
    }
}

@Composable
private fun nativeFloatButtonPartModifier(
    part: NativeFloatButtonPart,
    style: NativeFloatButtonStyle,
    dispatcher: NativePartInteractionDispatcher<NativeFloatButtonPart>,
    hovered: MutableMap<NativeFloatButtonPart, Boolean>,
    type: NativeFloatButtonType,
    shape: NativeFloatButtonShape,
    menuOpen: Boolean,
    enabled: Boolean,
): Modifier {
    val state = nativeFloatButtonPartState(
        part = part,
        type = type,
        shape = shape,
        menuOpen = menuOpen,
        hovered = hovered[part] == true,
        pressed = dispatcher.pressedPart == part,
    )
    return (style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeFloatButton",
        partName = nativeInspectionPartName(part),
        part = part,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[part] == true,
        onHoverChange = { hovered[part] = it },
        enabled = enabled,
        properties = nativeInspectionProperties(
            "type" to nativeInspectionChoice(type),
            "shape" to nativeInspectionChoice(shape),
            "menuOpen" to nativeInspectionBoolean(menuOpen),
        ),
    )
}

@Composable
private fun NativeFloatButtonCloseIcon(
    modifier: Modifier,
    color: Color,
) {
    androidx.compose.foundation.Canvas(modifier = modifier.padding(13.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(size.width, size.height),
            strokeWidth = strokeWidth,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width, 0f),
            end = androidx.compose.ui.geometry.Offset(0f, size.height),
            strokeWidth = strokeWidth,
        )
    }
}

@Composable
private fun NativeFloatButtonPositionBox(
    modifier: Modifier,
    position: NativeFloatButtonPosition,
    placement: NativeFloatButtonPlacement,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = modifier,
        content = content,
    ) { measurables, constraints ->
        val placeable = measurables.firstOrNull()?.measure(constraints.copy(minWidth = 0, minHeight = 0))
        if (placeable == null) {
            return@Layout layout(0, 0) {}
        }
        if (position == NativeFloatButtonPosition.Relative || !constraints.hasBoundedWidth || !constraints.hasBoundedHeight) {
            return@Layout layout(placeable.width, placeable.height) {
                placeable.place(0, 0)
            }
        }
        val containerSize = IntSize(constraints.maxWidth, constraints.maxHeight)
        val x = when {
            placement.left != null -> placement.left.roundToPx()
            placement.right != null -> containerSize.width - placeable.width - placement.right.roundToPx()
            else -> 0
        }
        val y = when {
            placement.top != null -> placement.top.roundToPx()
            placement.bottom != null -> containerSize.height - placeable.height - placement.bottom.roundToPx()
            else -> 0
        }
        layout(containerSize.width, containerSize.height) {
            placeable.place(x, y)
        }
    }
}

private fun NativeFloatButtonShape.toShape(
    tokens: NativeFloatButtonTokens,
    inGroup: Boolean = false,
    index: Int = -1,
    count: Int = 0,
): Shape {
    if (this == NativeFloatButtonShape.Circle) return CircleShape
    if (!inGroup || count <= 1) return RoundedCornerShape(tokens.borderRadiusSquare)
    return when (index) {
        0 -> RoundedCornerShape(topStart = tokens.borderRadiusSquare, topEnd = tokens.borderRadiusSquare)
        count - 1 -> RoundedCornerShape(bottomStart = tokens.borderRadiusSquare, bottomEnd = tokens.borderRadiusSquare)
        else -> RoundedCornerShape(0.dp)
    }
}

private fun Shape.toCornerRadius(size: Size, squareRadiusPx: Float): CornerRadius {
    return when (this) {
        CircleShape -> {
            val radius = min(size.width, size.height) / 2f
            CornerRadius(radius, radius)
        }
        else -> CornerRadius(squareRadiusPx, squareRadiusPx)
    }
}

private data class NativeFloatButtonShadowLayer(
    val blurFactor: Float,
    val alphaFactor: Float,
)

private fun Modifier.nativeFloatButtonSoftShadow(
    blurRadius: Dp,
    color: Color,
    shape: NativeFloatButtonShape,
    squareRadius: Dp,
): Modifier = drawBehind {
    if (blurRadius <= 0.dp || color.alpha <= 0f || size.width <= 0f || size.height <= 0f) {
        return@drawBehind
    }
    val blurPx = blurRadius.toPx()
    val offsetYPx = NativeFloatButtonShadowOffsetY.toPx()
    val baseRadiusPx = when (shape) {
        NativeFloatButtonShape.Circle -> min(size.width, size.height) / 2f
        NativeFloatButtonShape.Square -> squareRadius.toPx()
    }
    // Compose shadow() is too subtle on 40dp controls, so Float Button draws a Naive-like soft box shadow.
    val layers = listOf(
        NativeFloatButtonShadowLayer(1.00f, 0.22f),
        NativeFloatButtonShadowLayer(0.72f, 0.26f),
        NativeFloatButtonShadowLayer(0.44f, 0.24f),
        NativeFloatButtonShadowLayer(0.20f, 0.18f),
    )
    layers.forEach { layer ->
        val expand = blurPx * layer.blurFactor
        drawRoundRect(
            color = color.copy(alpha = color.alpha * layer.alphaFactor),
            topLeft = Offset(-expand, offsetYPx - expand),
            size = Size(size.width + expand * 2f, size.height + expand * 2f),
            cornerRadius = CornerRadius(baseRadiusPx + expand, baseRadiusPx + expand),
        )
    }
}

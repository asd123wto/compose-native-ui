@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupPositionProvider
import xyz.labmem.nativeui.theme.NativeThemeDefaults

enum class NativeTooltipPlacement {
    TopStart,
    Top,
    TopEnd,
    RightStart,
    Right,
    RightEnd,
    BottomStart,
    Bottom,
    BottomEnd,
    LeftStart,
    Left,
    LeftEnd,
}

enum class NativeTooltipTrigger {
    Hover,
    Click,
    Manual,
}

private fun NativeTooltipPlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativeTooltipPlacement.TopStart -> NativePopupPlacement.TopStart
    NativeTooltipPlacement.Top -> NativePopupPlacement.Top
    NativeTooltipPlacement.TopEnd -> NativePopupPlacement.TopEnd
    NativeTooltipPlacement.RightStart -> NativePopupPlacement.RightStart
    NativeTooltipPlacement.Right -> NativePopupPlacement.Right
    NativeTooltipPlacement.RightEnd -> NativePopupPlacement.RightEnd
    NativeTooltipPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeTooltipPlacement.Bottom -> NativePopupPlacement.Bottom
    NativeTooltipPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeTooltipPlacement.LeftStart -> NativePopupPlacement.LeftStart
    NativeTooltipPlacement.Left -> NativePopupPlacement.Left
    NativeTooltipPlacement.LeftEnd -> NativePopupPlacement.LeftEnd
}

private fun NativeTooltipPlacement.side(): NativeTooltipSide = when (this) {
    NativeTooltipPlacement.TopStart,
    NativeTooltipPlacement.Top,
    NativeTooltipPlacement.TopEnd -> NativeTooltipSide.Top
    NativeTooltipPlacement.RightStart,
    NativeTooltipPlacement.Right,
    NativeTooltipPlacement.RightEnd -> NativeTooltipSide.Right
    NativeTooltipPlacement.BottomStart,
    NativeTooltipPlacement.Bottom,
    NativeTooltipPlacement.BottomEnd -> NativeTooltipSide.Bottom
    NativeTooltipPlacement.LeftStart,
    NativeTooltipPlacement.Left,
    NativeTooltipPlacement.LeftEnd -> NativeTooltipSide.Left
}

private enum class NativeTooltipSide {
    Top,
    Right,
    Bottom,
    Left,
}

@Composable
fun NativeTooltip(
    tooltip: String,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    trigger: NativeTooltipTrigger = NativeTooltipTrigger.Hover,
    placement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    arrow: Boolean = true,
    maxWidth: Dp = 480.dp,
    onShowChange: ((Boolean) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    NativeTooltip(
        modifier = modifier,
        disabled = disabled,
        show = show,
        trigger = trigger,
        placement = placement,
        arrow = arrow,
        maxWidth = maxWidth,
        onShowChange = onShowChange,
        tooltip = {
            Text(
                text = tooltip,
                color = Color.White,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        },
        content = content,
    )
}

@Composable
fun NativeTooltip(
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    trigger: NativeTooltipTrigger = NativeTooltipTrigger.Hover,
    placement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    arrow: Boolean = true,
    maxWidth: Dp = 480.dp,
    onShowChange: ((Boolean) -> Unit)? = null,
    tooltip: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    var innerShow by remember { mutableStateOf(false) }
    val mergedShow = show ?: innerShow

    fun setShow(next: Boolean) {
        if (disabled || next == mergedShow) return
        if (show == null) innerShow = next
        onShowChange?.invoke(next)
    }

    val triggerModifier = when (trigger) {
        NativeTooltipTrigger.Hover -> modifier
            .onPointerEvent(PointerEventType.Enter) { setShow(true) }
            .onPointerEvent(PointerEventType.Exit) { setShow(false) }
        NativeTooltipTrigger.Click -> modifier
            .onPointerEvent(PointerEventType.Press) { setShow(!mergedShow) }
        NativeTooltipTrigger.Manual -> modifier
    }

    Box(
        modifier = triggerModifier,
    ) {
        content()
        if (!disabled && mergedShow) {
            NativePopupTransitionHost(
                visible = true,
                popupPositionProvider = remember(placement, arrow) {
                    NativeTooltipPositionProvider(
                        placement = placement,
                        gap = if (arrow) 8 else 4,
                    )
                },
                focusable = trigger == NativeTooltipTrigger.Click,
                dismissOnBackPress = false,
                dismissOnClickOutside = trigger == NativeTooltipTrigger.Click,
                onDismissRequest = { setShow(false) },
                exitDurationMillis = 0,
            ) {
                NativeTooltipPanel(
                    placement = placement,
                    arrow = arrow,
                    maxWidth = maxWidth,
                    content = tooltip,
                )
            }
        }
    }
}

@Composable
private fun NativeTooltipPanel(
    placement: NativeTooltipPlacement,
    arrow: Boolean,
    maxWidth: Dp,
    content: @Composable () -> Unit,
) {
    val panelColor = Color(0xFF1F2225)
    val shape = RoundedCornerShape(NativeThemeDefaults.metrics.radiusSmall)
    val side = placement.side()
    val body: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .background(panelColor, shape)
                .border(1.dp, Color(0x1A000000), shape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            content()
        }
    }
    val arrowView: @Composable () -> Unit = {
        if (arrow) NativeTooltipArrow(placement = placement, color = panelColor)
    }

    when (side) {
        NativeTooltipSide.Top -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            body()
            arrowView()
        }
        NativeTooltipSide.Bottom -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            arrowView()
            body()
        }
        NativeTooltipSide.Left -> Row(verticalAlignment = Alignment.CenterVertically) {
            body()
            arrowView()
        }
        NativeTooltipSide.Right -> Row(verticalAlignment = Alignment.CenterVertically) {
            arrowView()
            body()
        }
    }
}

@Composable
private fun NativeTooltipArrow(
    placement: NativeTooltipPlacement,
    color: Color,
) {
    val side = placement.side()
    val modifier = when (side) {
        NativeTooltipSide.Top,
        NativeTooltipSide.Bottom -> Modifier.size(10.dp, 5.dp)
        NativeTooltipSide.Left,
        NativeTooltipSide.Right -> Modifier.size(5.dp, 10.dp)
    }
    Canvas(modifier = modifier) {
        val path = Path().apply {
            when (side) {
                NativeTooltipSide.Top -> {
                    moveTo(0f, 0f)
                    lineTo(size.width / 2f, size.height)
                    lineTo(size.width, 0f)
                }
                NativeTooltipSide.Bottom -> {
                    moveTo(0f, size.height)
                    lineTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height)
                }
                NativeTooltipSide.Left -> {
                    moveTo(0f, 0f)
                    lineTo(size.width, size.height / 2f)
                    lineTo(0f, size.height)
                }
                NativeTooltipSide.Right -> {
                    moveTo(size.width, 0f)
                    lineTo(0f, size.height / 2f)
                    lineTo(size.width, size.height)
                }
            }
            close()
        }
        drawPath(path = path, color = color)
    }
}

private data class NativeTooltipPositionProvider(
    val placement: NativeTooltipPlacement,
    val gap: Int,
    val margin: Int = 8,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gap,
        marginPx = margin,
    )

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
}

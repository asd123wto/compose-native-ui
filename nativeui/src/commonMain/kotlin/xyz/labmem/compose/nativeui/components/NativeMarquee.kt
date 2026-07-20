package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import kotlin.math.ceil

@Composable
fun NativeMarquee(
    text: String,
    modifier: Modifier = Modifier,
    autoFill: Boolean = false,
    speed: Float = 48f,
    style: NativeMarqueeStyle = NativeMarqueeStyle(),
    interactions: NativeMarqueeInteractions = NativeMarqueeInteractions(),
) {
    NativeMarquee(
        modifier = modifier,
        autoFill = autoFill,
        speed = speed,
        style = style,
        interactions = interactions,
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible,
        )
    }
}

@Composable
fun NativeMarquee(
    modifier: Modifier = Modifier,
    autoFill: Boolean = false,
    speed: Float = 48f,
    style: NativeMarqueeStyle = NativeMarqueeStyle(),
    interactions: NativeMarqueeInteractions = NativeMarqueeInteractions(),
    content: @Composable () -> Unit,
) {
    var containerWidthPx by remember { mutableIntStateOf(0) }
    var contentWidthPx by remember { mutableIntStateOf(0) }
    var offsetPx by remember { mutableFloatStateOf(0f) }

    val gapPx = remember(autoFill, containerWidthPx, contentWidthPx) {
        if (!autoFill && containerWidthPx > 0 && contentWidthPx > 0) {
            (containerWidthPx - contentWidthPx).coerceAtLeast(0)
        } else {
            0
        }
    }
    val stridePx = remember(contentWidthPx, gapPx) {
        contentWidthPx + gapPx
    }
    val copyCount = remember(containerWidthPx, stridePx) {
        if (containerWidthPx > 0 && stridePx > 0) {
            ceil(containerWidthPx.toFloat() / stridePx.toFloat()).toInt().coerceAtLeast(1) + 2
        } else {
            2
        }
    }

    LaunchedEffect(stridePx, speed) {
        offsetPx = 0f
        if (stridePx <= 0 || speed <= 0f) return@LaunchedEffect

        var lastFrameNanos = withFrameNanos { it }
        while (true) {
            val frameNanos = withFrameNanos { it }
            val elapsedSeconds = (frameNanos - lastFrameNanos) / 1_000_000_000f
            lastFrameNanos = frameNanos
            offsetPx = (offsetPx + speed * elapsedSeconds) % stridePx
        }
    }

    val rootModifier = modifier.nativeSingleRootCustomizationModifier(
        component = "NativeMarquee",
        enabled = style != NativeMarqueeStyle() || interactions != NativeMarqueeInteractions(),
        interactions = interactions.root,
        stateFactory = { hovered, pressed ->
            NativeMarqueePartState(
                state = nativeR6PartState(hovered, pressed, selected = stridePx > 0 && speed > 0f),
                autoFill = autoFill,
                moving = stridePx > 0 && speed > 0f,
            )
        },
        commonState = NativeMarqueePartState::state,
        style = { style.root?.resolve(it) },
        properties = {
            nativeInspectionProperties(
                "autoFill" to nativeInspectionBoolean(it.autoFill),
                "moving" to nativeInspectionBoolean(it.moving),
            )
        },
    )
    Box(
        modifier = rootModifier
            .fillMaxWidth()
            .clipToBounds()
            .onSizeChanged { containerWidthPx = it.width },
    ) {
        NativeMarqueeTrack(
            copyCount = copyCount,
            stridePx = stridePx,
            offsetPx = offsetPx,
            onFirstItemWidthChanged = { width ->
                if (width > 0) contentWidthPx = width
            },
            content = content,
        )
    }
}

@Composable
private fun NativeMarqueeTrack(
    copyCount: Int,
    stridePx: Int,
    offsetPx: Float,
    onFirstItemWidthChanged: (Int) -> Unit,
    content: @Composable () -> Unit,
) {
    Layout(
        content = {
            repeat(copyCount) { index ->
                NativeMarqueeItem(
                    modifier = if (index == 0) {
                        Modifier.onSizeChanged { size ->
                            onFirstItemWidthChanged(size.width)
                        }
                    } else {
                        Modifier
                    },
                    content = content,
                )
            }
        },
    ) { measurables, constraints ->
        // 用绝对坐标放置副本，避免 Row/Spacer 在重测时造成重叠或断档。
        val placeables = measurables.map { measurable ->
            measurable.measure(
                constraints.copy(
                    minWidth = 0,
                    maxWidth = Constraints.Infinity,
                    minHeight = 0,
                ),
            )
        }
        val width = constraints.maxWidth.takeIf { it != Constraints.Infinity } ?: (placeables.maxOfOrNull { it.width } ?: 0)
        val height = placeables.maxOfOrNull { it.height } ?: 0
        val stride = stridePx.coerceAtLeast(1)
        val offset = offsetPx % stride

        layout(width, height) {
            placeables.forEachIndexed { index, placeable ->
                val x = (index * stride - offset).toInt()
                placeable.placeRelative(x, (height - placeable.height) / 2)
            }
        }
    }
}

@Composable
private fun NativeMarqueeItem(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = modifier,
        content = content,
    ) { measurables, constraints ->
        // slot 内容按自然宽度测量，文字和图片都不受容器宽度挤压。
        val placeables = measurables.map { measurable ->
            measurable.measure(
                constraints.copy(
                    minWidth = 0,
                    maxWidth = Constraints.Infinity,
                ),
            )
        }
        val contentWidth = placeables.maxOfOrNull { it.width } ?: 0
        val contentHeight = placeables.maxOfOrNull { it.height } ?: 0

        layout(contentWidth, contentHeight) {
            placeables.forEach { placeable ->
                placeable.placeRelative(0, (contentHeight - placeable.height) / 2)
            }
        }
    }
}

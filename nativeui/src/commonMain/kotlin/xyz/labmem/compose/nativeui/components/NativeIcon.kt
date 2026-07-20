package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeIconDepthAlphaMap = mapOf(
    1 to 0.82f,
    2 to 0.72f,
    3 to 0.38f,
    4 to 0.24f,
    5 to 0.18f,
)

@Composable
fun NativeIcon(
    modifier: Modifier = Modifier,
    size: Dp? = null,
    color: Color? = null,
    depth: Int? = null,
    component: DrawableResource? = null,
    contentDescription: String? = null,
    content: (@Composable () -> Unit)? = null,
) {
    NativeIcon(
        modifier = modifier,
        size = size,
        color = color,
        depth = depth,
        component = component,
        contentDescription = contentDescription,
        style = NativeIconStyle(),
        interactions = NativeIconInteractions(),
        content = content,
    )
}

@Composable
fun NativeIcon(
    modifier: Modifier = Modifier,
    size: Dp? = null,
    color: Color? = null,
    depth: Int? = null,
    component: DrawableResource? = null,
    contentDescription: String? = null,
    interactions: NativeIconInteractions,
    content: (@Composable () -> Unit)? = null,
) {
    NativeIcon(
        modifier = modifier,
        size = size,
        color = color,
        depth = depth,
        component = component,
        contentDescription = contentDescription,
        style = NativeIconStyle(),
        interactions = interactions,
        content = content,
    )
}

@Composable
fun NativeIcon(
    modifier: Modifier = Modifier,
    size: Dp? = null,
    color: Color? = null,
    depth: Int? = null,
    component: DrawableResource? = null,
    contentDescription: String? = null,
    style: NativeIconStyle,
    interactions: NativeIconInteractions = NativeIconInteractions(),
    content: (@Composable () -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val baseColor = when {
        color != null -> color
        depth != null -> if (palette.isDark) Color.White else Color.Black
        else -> LocalContentColor.current
    }
    val resolvedColor = depth
        ?.coerceIn(1, 5)
        ?.let { baseColor.copy(alpha = NativeIconDepthAlphaMap[it] ?: 1f) }
        ?: baseColor

    CompositionLocalProvider(LocalContentColor provides resolvedColor) {
        val rootModifier = modifier.nativeSingleRootCustomizationModifier(
            component = "NativeIcon",
            enabled = style != NativeIconStyle() || interactions != NativeIconInteractions(),
            interactions = interactions.root,
            stateFactory = { hovered, pressed ->
                NativeIconPartState(
                    state = nativeR6PartState(hovered, pressed),
                    depth = depth,
                    hasResource = component != null,
                    hasContent = content != null,
                )
            },
            commonState = NativeIconPartState::state,
            style = { style.root?.resolve(it) },
            properties = {
                nativeInspectionProperties(
                    "depth" to it.depth?.let(::nativeInspectionNumber),
                    "hasResource" to nativeInspectionBoolean(it.hasResource),
                    "hasContent" to nativeInspectionBoolean(it.hasContent),
                )
            },
        )
        Box(
            modifier = rootModifier.then(if (size != null) Modifier.size(size) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            when {
                component != null -> {
                    Icon(
                        painter = painterResource(component),
                        contentDescription = contentDescription,
                        tint = LocalContentColor.current,
                        modifier = if (size != null) Modifier.fillMaxSize() else Modifier,
                    )
                }

                content != null -> content()
            }
        }
    }
}

@Composable
fun NativeIconWrapper(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    borderRadius: Dp = 6.dp,
    color: Color? = null,
    iconColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val backgroundColor = color ?: palette.primary
    val resolvedIconColor = iconColor ?: Color.White

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(borderRadius))
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides resolvedIconColor) {
            content()
        }
    }
}

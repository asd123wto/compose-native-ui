@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.window

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import xyz.labmem.compose.nativeui.theme.NativeConfig
import xyz.labmem.compose.nativeui.theme.NativeTheme
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import java.awt.Dimension
import java.util.*

/** Desktop family used when documenting best-effort window capabilities. */
enum class NativeDesktopPlatform {
    Windows,
    MacOS,
    LinuxX11,
    LinuxWayland,
    Unknown,
}

/** Public, non-invasive capability description for the current desktop session. */
@Immutable
data class NativeDesktopWindowCapabilities(
    val platform: NativeDesktopPlatform,
    val draggableRegions: Boolean,
    val edgeResize: Boolean,
    val fullscreen: Boolean,
    val nativeSnapLayouts: Boolean,
    val bestEffortReason: String? = null,
)

/** Resolves documented capabilities without probing or changing a native window. */
fun nativeDesktopWindowCapabilities(
    osName: String = System.getProperty("os.name").orEmpty(),
    sessionType: String? = System.getenv("XDG_SESSION_TYPE"),
): NativeDesktopWindowCapabilities {
    val normalizedOs = osName.lowercase(Locale.ROOT)
    val platform = when {
        "mac" in normalizedOs || "darwin" in normalizedOs -> NativeDesktopPlatform.MacOS
        "win" in normalizedOs -> NativeDesktopPlatform.Windows
        "linux" in normalizedOs && sessionType.equals("wayland", ignoreCase = true) -> NativeDesktopPlatform.LinuxWayland
        "linux" in normalizedOs -> NativeDesktopPlatform.LinuxX11
        else -> NativeDesktopPlatform.Unknown
    }
    return NativeDesktopWindowCapabilities(
        platform = platform,
        draggableRegions = platform != NativeDesktopPlatform.Unknown,
        edgeResize = platform != NativeDesktopPlatform.Unknown,
        fullscreen = platform != NativeDesktopPlatform.Unknown,
        nativeSnapLayouts = false,
        bestEffortReason = when (platform) {
            NativeDesktopPlatform.LinuxWayland -> "The compositor may deny global pointer coordinates used by drag and resize."
            NativeDesktopPlatform.MacOS -> "Fullscreen transitions and Spaces are controlled by macOS."
            NativeDesktopPlatform.Windows -> "Native snap-layout menus are not emulated by custom title-bar buttons."
            NativeDesktopPlatform.LinuxX11 -> "Shadows and snap behavior are controlled by the window manager."
            NativeDesktopPlatform.Unknown -> "This desktop platform has not been classified."
        },
    )
}

/** Colors used by [NativeWindowTitleBar]. */
@Immutable
data class NativeWindowTitleBarColors(
    val background: Color,
    val border: Color,
    val title: Color,
    val control: Color,
    val controlHover: Color,
    val closeHover: Color,
)

object NativeWindowDefaults {
    val TitleBarHeight: Dp = 40.dp
    val ResizerThickness: Dp = 8.dp
    val MinimumSize: DpSize = DpSize(320.dp, 200.dp)

    @Composable
    fun titleBarColors(): NativeWindowTitleBarColors {
        val palette = NativeThemeDefaults.palette
        return NativeWindowTitleBarColors(
            background = palette.card,
            border = palette.border,
            title = palette.text,
            control = palette.textMuted,
            controlHover = palette.cardPressed,
            closeHover = palette.error,
        )
    }
}

/**
 * Creates an undecorated Compose Desktop window with NativeUI theme and chrome.
 * Resize hit areas are supplied by Compose Desktop and honor [resizerThickness].
 */
@Composable
fun NativeWindow(
    onCloseRequest: () -> Unit,
    state: WindowState = rememberWindowState(),
    visible: Boolean = true,
    title: String = "Untitled",
    icon: Painter? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    config: NativeConfig = NativeConfig(),
    resizable: Boolean = true,
    resizerThickness: Dp = NativeWindowDefaults.ResizerThickness,
    minimumSize: DpSize = NativeWindowDefaults.MinimumSize,
    enabled: Boolean = true,
    focusable: Boolean = true,
    alwaysOnTop: Boolean = false,
    showTitleBar: Boolean = true,
    showFullscreenControl: Boolean = true,
    onPreviewKeyEvent: (KeyEvent) -> Boolean = { false },
    onKeyEvent: (KeyEvent) -> Boolean = { false },
    titleBar: (@Composable FrameWindowScope.() -> Unit)? = null,
    content: @Composable FrameWindowScope.() -> Unit,
) {
    Window(
        onCloseRequest = onCloseRequest,
        state = state,
        visible = visible,
        title = title,
        icon = icon,
        decoration = WindowDecoration.Undecorated(resizerThickness.coerceAtLeast(0.dp)),
        transparent = false,
        resizable = resizable,
        enabled = enabled,
        focusable = focusable,
        alwaysOnTop = alwaysOnTop,
        onPreviewKeyEvent = onPreviewKeyEvent,
        onKeyEvent = onKeyEvent,
    ) windowContent@{
        val windowScope = this
        val density = LocalDensity.current
        DisposableEffect(window, minimumSize, density) {
            val previous = window.minimumSize
            window.minimumSize = Dimension(
                with(density) { minimumSize.width.coerceAtLeast(0.dp).roundToPx() },
                with(density) { minimumSize.height.coerceAtLeast(0.dp).roundToPx() },
            )
            onDispose { window.minimumSize = previous }
        }
        NativeTheme(darkTheme = darkTheme, config = config) {
            val palette = NativeThemeDefaults.palette
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.body)
                    .border(1.dp, palette.border),
            ) {
                if (showTitleBar) {
                    if (titleBar != null) {
                        windowScope.titleBar()
                    } else {
                        windowScope.NativeWindowTitleBar(
                            title = title,
                            state = state,
                            onCloseRequest = onCloseRequest,
                            showMaximize = resizable,
                            showFullscreenControl = showFullscreenControl,
                        )
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    windowScope.content()
                }
            }
        }
    }
}

/** NativeUI title bar that can also be embedded in a caller-managed undecorated [Window]. */
@Composable
fun FrameWindowScope.NativeWindowTitleBar(
    title: String,
    state: WindowState,
    onCloseRequest: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = NativeWindowDefaults.TitleBarHeight,
    colors: NativeWindowTitleBarColors = NativeWindowDefaults.titleBarColors(),
    showMinimize: Boolean = true,
    showMaximize: Boolean = true,
    showFullscreenControl: Boolean = true,
    leading: (@Composable RowScope.() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    var placementBeforeFullscreen by remember {
        mutableStateOf(state.placement.takeUnless { it == WindowPlacement.Fullscreen } ?: WindowPlacement.Floating)
    }
    LaunchedEffect(state.placement) {
        if (state.placement != WindowPlacement.Fullscreen) {
            placementBeforeFullscreen = state.placement
        }
    }
    fun toggleMaximize() {
        state.placement = nativeWindowToggleMaximized(
            placement = state.placement,
            enabled = showMaximize,
        )
    }
    fun toggleFullscreen() {
        if (state.placement == WindowPlacement.Fullscreen) {
            state.placement = placementBeforeFullscreen
        } else {
            placementBeforeFullscreen = state.placement
            state.placement = WindowPlacement.Fullscreen
        }
    }

    val maximizeGestureModifier = if (showMaximize) {
        Modifier.pointerInput(state) {
            detectTapGestures(onDoubleTap = { toggleMaximize() })
        }
    } else {
        Modifier
    }
    WindowDraggableArea(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(colors.background)
            .drawBehind {
                drawLine(
                    color = colors.border,
                    start = androidx.compose.ui.geometry.Offset(0f, size.height),
                    end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .then(maximizeGestureModifier),
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            leading?.invoke(this)
            androidx.compose.foundation.text.BasicText(
                text = title,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                style = TextStyle(color = colors.title, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            trailing?.invoke(this)
            if (showMinimize) {
                NativeWindowControlButton(
                    action = NativeWindowControlAction.Minimize,
                    colors = colors,
                    onClick = { state.isMinimized = true },
                )
            }
            if (showMaximize) {
                NativeWindowControlButton(
                    action = if (state.placement == WindowPlacement.Maximized) {
                        NativeWindowControlAction.Restore
                    } else {
                        NativeWindowControlAction.Maximize
                    },
                    colors = colors,
                    onClick = ::toggleMaximize,
                )
            }
            if (showFullscreenControl) {
                NativeWindowControlButton(
                    action = if (state.placement == WindowPlacement.Fullscreen) {
                        NativeWindowControlAction.ExitFullscreen
                    } else {
                        NativeWindowControlAction.Fullscreen
                    },
                    colors = colors,
                    onClick = ::toggleFullscreen,
                )
            }
            NativeWindowControlButton(
                action = NativeWindowControlAction.Close,
                colors = colors,
                onClick = onCloseRequest,
            )
        }
    }
}

internal enum class NativeWindowControlAction(
    val i18nKey: String,
    val description: String,
) {
    Minimize("window.minimize", "Minimize"),
    Maximize("window.maximize", "Maximize"),
    Restore("window.restore", "Restore"),
    Fullscreen("window.enterFullscreen", "Enter fullscreen"),
    ExitFullscreen("window.exitFullscreen", "Exit fullscreen"),
    Close("window.close", "Close"),
}

@Composable
private fun NativeWindowControlButton(
    action: NativeWindowControlAction,
    colors: NativeWindowTitleBarColors,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val description = NativeThemeDefaults.locale.t(action.i18nKey, fallback = action.description)
    val background = when {
        !hovered -> Color.Transparent
        action == NativeWindowControlAction.Close -> colors.closeHover
        else -> colors.controlHover
    }
    val iconColor = if (hovered && action == NativeWindowControlAction.Close) Color.White else colors.control
    Canvas(
        modifier = Modifier
            .width(44.dp)
            .fillMaxHeight()
            .background(background)
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .semantics {
                contentDescription = description
                role = Role.Button
            }
            .padding(14.dp),
    ) {
        val stroke = 1.35.dp.toPx()
        val left = size.width * 0.18f
        val top = size.height * 0.22f
        val right = size.width * 0.82f
        val bottom = size.height * 0.78f
        when (action) {
            NativeWindowControlAction.Minimize -> drawLine(
                iconColor,
                androidx.compose.ui.geometry.Offset(left, size.height * 0.65f),
                androidx.compose.ui.geometry.Offset(right, size.height * 0.65f),
                stroke,
                cap = StrokeCap.Round,
            )
            NativeWindowControlAction.Maximize -> drawRect(
                iconColor,
                topLeft = androidx.compose.ui.geometry.Offset(left, top),
                size = androidx.compose.ui.geometry.Size(right - left, bottom - top),
                style = Stroke(stroke),
            )
            NativeWindowControlAction.Restore -> {
                drawRect(
                    iconColor,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.30f, top),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.52f, size.height * 0.48f),
                    style = Stroke(stroke),
                )
                drawRect(
                    iconColor,
                    topLeft = androidx.compose.ui.geometry.Offset(left, size.height * 0.34f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.52f, size.height * 0.48f),
                    style = Stroke(stroke),
                )
            }
            NativeWindowControlAction.Fullscreen -> {
                val arm = size.minDimension * 0.22f
                listOf(
                    androidx.compose.ui.geometry.Offset(left, top) to androidx.compose.ui.geometry.Offset(1f, 1f),
                    androidx.compose.ui.geometry.Offset(right, top) to androidx.compose.ui.geometry.Offset(-1f, 1f),
                    androidx.compose.ui.geometry.Offset(left, bottom) to androidx.compose.ui.geometry.Offset(1f, -1f),
                    androidx.compose.ui.geometry.Offset(right, bottom) to androidx.compose.ui.geometry.Offset(-1f, -1f),
                ).forEach { (corner, direction) ->
                    drawLine(iconColor, corner, corner + androidx.compose.ui.geometry.Offset(direction.x * arm, 0f), stroke)
                    drawLine(iconColor, corner, corner + androidx.compose.ui.geometry.Offset(0f, direction.y * arm), stroke)
                }
            }
            NativeWindowControlAction.ExitFullscreen -> {
                val arm = size.minDimension * 0.22f
                listOf(
                    androidx.compose.ui.geometry.Offset(left, top) to androidx.compose.ui.geometry.Offset(1f, 1f),
                    androidx.compose.ui.geometry.Offset(right, top) to androidx.compose.ui.geometry.Offset(-1f, 1f),
                    androidx.compose.ui.geometry.Offset(left, bottom) to androidx.compose.ui.geometry.Offset(1f, -1f),
                    androidx.compose.ui.geometry.Offset(right, bottom) to androidx.compose.ui.geometry.Offset(-1f, -1f),
                ).forEach { (corner, direction) ->
                    val inside = corner + androidx.compose.ui.geometry.Offset(direction.x * arm, direction.y * arm)
                    drawLine(iconColor, inside, inside + androidx.compose.ui.geometry.Offset(-direction.x * arm, 0f), stroke)
                    drawLine(iconColor, inside, inside + androidx.compose.ui.geometry.Offset(0f, -direction.y * arm), stroke)
                }
            }
            NativeWindowControlAction.Close -> {
                drawLine(iconColor, androidx.compose.ui.geometry.Offset(left, top), androidx.compose.ui.geometry.Offset(right, bottom), stroke, cap = StrokeCap.Round)
                drawLine(iconColor, androidx.compose.ui.geometry.Offset(right, top), androidx.compose.ui.geometry.Offset(left, bottom), stroke, cap = StrokeCap.Round)
            }
        }
    }
}

internal fun nativeWindowToggleMaximized(
    placement: WindowPlacement,
    enabled: Boolean = true,
): WindowPlacement {
    if (!enabled) return placement
    return when (placement) {
        WindowPlacement.Floating -> WindowPlacement.Maximized
        WindowPlacement.Maximized -> WindowPlacement.Floating
        WindowPlacement.Fullscreen -> WindowPlacement.Fullscreen
    }
}

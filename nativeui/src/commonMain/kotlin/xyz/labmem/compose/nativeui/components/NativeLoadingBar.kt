package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeLoadingBarTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private const val NativeLoadingBarStartProgress = 0.8f
private const val NativeLoadingBarMaxManualProgress = 0.95f
private const val NativeLoadingBarStartMillis = 4000
private const val NativeLoadingBarCompleteMillis = 200
private const val NativeLoadingBarFadeInMillis = 300
private const val NativeLoadingBarFadeOutMillis = 800

/**
 * 加载条样式覆盖；未设置的值会回退到主题 token。
 *
 * @author ltty
 */
@Immutable
data class NativeLoadingBarStyle(
    val loadingColor: Color? = null,
    val errorColor: Color? = null,
    val height: Dp = Dp.Unspecified,
    val root: NativeLoadingBarPartStyle? = null,
    val bar: NativeLoadingBarPartStyle? = null,
)

/**
 * @author ltty
 */
enum class NativeLoadingBarStatus {
    Idle,
    Starting,
    Finishing,
    Error,
}

internal enum class NativeLoadingBarAction {
    Idle,
    Start,
    Update,
    Finish,
    Error,
}

/**
 * Loading Bar 的命令式状态，对应 Naive UI 的 loadingBar injection methods。
 *
 * Compose 侧允许额外调用 [update]，用于离散 API 或路由进度等需要手动推进的场景。
 * @author ltty
 */
@Stable
class NativeLoadingBarState {
    internal var commandVersion by mutableLongStateOf(0L)
        private set
    internal var visible by mutableStateOf(false)
        private set
    internal var targetProgress by mutableFloatStateOf(0f)
        private set
    internal var action by mutableStateOf(NativeLoadingBarAction.Idle)
        private set

    var active by mutableStateOf(false)
        private set
    var erroring by mutableStateOf(false)
        private set
    var progress by mutableFloatStateOf(0f)
        private set
    var status by mutableStateOf(NativeLoadingBarStatus.Idle)
        private set

    fun start() {
        commandVersion += 1L
        action = NativeLoadingBarAction.Start
        visible = true
        active = true
        erroring = false
        progress = 0f
        targetProgress = NativeLoadingBarStartProgress
        status = NativeLoadingBarStatus.Starting
    }

    fun update(value: Float) {
        commandVersion += 1L
        action = NativeLoadingBarAction.Update
        visible = true
        active = true
        erroring = false
        targetProgress = value.coerceIn(0f, NativeLoadingBarMaxManualProgress)
        status = NativeLoadingBarStatus.Starting
    }

    fun finish() {
        if (!visible && !active && progress == 0f) return
        commandVersion += 1L
        action = NativeLoadingBarAction.Finish
        visible = true
        active = false
        erroring = false
        targetProgress = 1f
        status = NativeLoadingBarStatus.Finishing
    }

    fun error() {
        commandVersion += 1L
        action = NativeLoadingBarAction.Error
        visible = true
        active = false
        erroring = true
        targetProgress = 1f
        status = NativeLoadingBarStatus.Error
    }

    fun fail() {
        error()
    }

    fun destroy() {
        commandVersion += 1L
        action = NativeLoadingBarAction.Idle
        visible = false
        active = false
        erroring = false
        progress = 0f
        targetProgress = 0f
        status = NativeLoadingBarStatus.Idle
    }

    internal fun setProgress(value: Float) {
        progress = value.coerceIn(0f, 1f)
    }

    internal fun hide() {
        visible = false
        active = false
    }

    internal fun resetIfCurrent(version: Long) {
        if (version == commandVersion && !visible && !active) {
            erroring = false
            progress = 0f
            targetProgress = 0f
            status = NativeLoadingBarStatus.Idle
            action = NativeLoadingBarAction.Idle
        }
    }
}

@Composable
fun rememberNativeLoadingBarState(): NativeLoadingBarState = remember { NativeLoadingBarState() }

private val LocalNativeLoadingBarState = staticCompositionLocalOf<NativeLoadingBarState?> { null }

@Composable
fun useNativeLoadingBar(): NativeLoadingBarState {
    return LocalNativeLoadingBarState.current
        ?: error("NativeLoadingBarProvider is required before useNativeLoadingBar().")
}

/**
 * Loading Bar Provider。将需要调用 [useNativeLoadingBar] 的内容包在 Provider 内部。
 *
 * Web 版的 `to` / `container-style` 由 DOM Teleport 实现；Compose 侧通过 Provider 放置位置和
 * [containerModifier] 决定加载条所在容器。
 */
@Composable
fun NativeLoadingBarProvider(
    modifier: Modifier = Modifier,
    state: NativeLoadingBarState = rememberNativeLoadingBarState(),
    containerModifier: Modifier = Modifier,
    loadingBarModifier: Modifier = Modifier,
    loadingBarStyle: NativeLoadingBarStyle = NativeLoadingBarStyle(),
    interactions: NativeLoadingBarInteractions = NativeLoadingBarInteractions(),
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalNativeLoadingBarState provides state) {
        Box(modifier = modifier) {
            content()
            NativeLoadingBarHost(
                state = state,
                modifier = containerModifier,
                loadingBarModifier = loadingBarModifier,
                style = loadingBarStyle,
                interactions = interactions,
            )
        }
    }
}

@Composable
fun BoxScope.NativeLoadingBarHost(
    state: NativeLoadingBarState,
    modifier: Modifier = Modifier,
    loadingBarModifier: Modifier = Modifier,
    style: NativeLoadingBarStyle = NativeLoadingBarStyle(),
    interactions: NativeLoadingBarInteractions = NativeLoadingBarInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.loadingBar
    val progress = remember { Animatable(state.progress.coerceIn(0f, 1f)) }
    val dispatcher = remember { NativePartInteractionDispatcher(NativeLoadingBarPart.Root) }
    val hovered = remember { mutableStateMapOf<NativeLoadingBarPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    SideEffect {
        dispatcher.enabled = state.visible
        dispatcher.resolveInteractions = interactions::resolve
    }
    LaunchedEffect(state.commandVersion) {
        val version = state.commandVersion
        when (state.action) {
            NativeLoadingBarAction.Idle -> Unit
            NativeLoadingBarAction.Start -> {
                progress.snapTo(0f)
                state.setProgress(0f)
                progress.animateTo(
                    targetValue = state.targetProgress,
                    animationSpec = tween(durationMillis = NativeLoadingBarStartMillis, easing = LinearEasing),
                ) {
                    state.setProgress(value)
                }
            }

            NativeLoadingBarAction.Update -> {
                progress.animateTo(
                    targetValue = state.targetProgress,
                    animationSpec = tween(durationMillis = NativeLoadingBarCompleteMillis, easing = LinearEasing),
                ) {
                    state.setProgress(value)
                }
            }

            NativeLoadingBarAction.Finish,
            NativeLoadingBarAction.Error -> {
                if (state.action == NativeLoadingBarAction.Error && progress.value == 0f) {
                    progress.snapTo(1f)
                    state.setProgress(1f)
                } else {
                    progress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = NativeLoadingBarCompleteMillis, easing = LinearEasing),
                    ) {
                        state.setProgress(value)
                    }
                }
                if (version == state.commandVersion) {
                    state.hide()
                    delay(NativeLoadingBarFadeOutMillis.toLong())
                    state.resetIfCurrent(version)
                    progress.snapTo(state.progress)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .align(Alignment.TopStart)
            .fillMaxWidth()
            .then(modifier),
    ) {
        AnimatedVisibility(
            visible = state.visible,
            enter = fadeIn(tween(NativeLoadingBarFadeInMillis)),
            exit = fadeOut(tween(NativeLoadingBarFadeOutMillis)),
            modifier = Modifier.align(Alignment.TopStart),
        ) {
            val rootPartState = nativeLoadingBarPartState(
                part = NativeLoadingBarPart.Root,
                status = state.status,
                progress = progress.value,
                visible = state.visible,
                hovered = hovered[NativeLoadingBarPart.Root] == true,
                pressed = dispatcher.pressedPart == NativeLoadingBarPart.Root,
            )
            NativeComponentInspection(
                component = "NativeLoadingBar",
                modifier = Modifier,
                state = rootPartState.state,
                properties = nativeInspectionProperties(
                    "status" to nativeInspectionChoice(state.status),
                    "progress" to nativeInspectionNumber(progress.value),
                ),
            ) { inspectedModifier ->
                NativeLoadingBarTrack(
                    tokens = tokens,
                    state = state,
                    progress = progress.value,
                    style = style,
                    modifier = inspectedModifier
                        .then(style.root?.resolve(rootPartState) ?: Modifier)
                        .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                        .nativeFixedInteractionTarget(
                            part = NativeLoadingBarPart.Root,
                            dispatcher = dispatcher,
                            hovered = hovered[NativeLoadingBarPart.Root] == true,
                            onHoverChange = { hovered[NativeLoadingBarPart.Root] = it },
                        )
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClick(NativeLoadingBarPart.Root) {}
                        }
                        .then(loadingBarModifier),
                    dispatcher = dispatcher,
                    hovered = hovered,
                )
            }
        }
    }
}

@Composable
private fun NativeLoadingBarTrack(
    tokens: NativeLoadingBarTokens,
    state: NativeLoadingBarState,
    progress: Float,
    style: NativeLoadingBarStyle,
    modifier: Modifier,
    dispatcher: NativePartInteractionDispatcher<NativeLoadingBarPart>,
    hovered: MutableMap<NativeLoadingBarPart, Boolean>,
) {
    val barState = nativeLoadingBarPartState(
        part = NativeLoadingBarPart.Bar,
        status = state.status,
        progress = progress,
        visible = state.visible,
        hovered = hovered[NativeLoadingBarPart.Bar] == true,
        pressed = dispatcher.pressedPart == NativeLoadingBarPart.Bar,
    )
    Box(
        modifier = modifier
            .fillMaxWidth(progress.coerceIn(0f, 1f))
            .height(if (style.height.isSpecified) style.height else tokens.height)
            .background(
                if (state.erroring) {
                    style.errorColor ?: tokens.errorColor
                } else {
                    style.loadingColor ?: tokens.loadingColor
                },
            )
            .then(style.bar?.resolve(barState) ?: Modifier)
            .nativeFixedPart(
                component = "NativeLoadingBar",
                partName = "bar",
                part = NativeLoadingBarPart.Bar,
                dispatcher = dispatcher,
                state = barState.state,
                hovered = hovered[NativeLoadingBarPart.Bar] == true,
                onHoverChange = { hovered[NativeLoadingBarPart.Bar] = it },
                properties = nativeInspectionProperties(
                    "progress" to nativeInspectionNumber(progress),
                    "status" to nativeInspectionChoice(state.status),
                ),
            ),
    )
}

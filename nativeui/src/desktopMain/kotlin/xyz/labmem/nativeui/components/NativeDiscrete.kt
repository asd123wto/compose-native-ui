package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.labmem.nativeui.theme.NativeConfig
import xyz.labmem.nativeui.theme.NativeConfigProvider
import xyz.labmem.nativeui.theme.NativeThemeDefaults

data class NativeDiscreteDialogItem(
    val id: Long,
    val title: String,
    val content: String,
    val confirmText: String? = null,
    val cancelText: String? = null,
    val closable: Boolean? = null,
    val closeOnEsc: Boolean? = null,
    val closeOnClickOutside: Boolean? = null,
    val onConfirm: (() -> Unit)? = null,
    val onCancel: (() -> Unit)? = null,
)

@Stable
class NativeMessageHostState {
    private var idSeed by mutableLongStateOf(0L)
    var items by mutableStateOf(listOf<NativeMessageItem>())
        private set

    private fun nextId(): Long {
        idSeed += 1L
        return idSeed
    }

    fun create(item: NativeMessageItem): Long {
        val id = if (item.id > 0L && items.none { it.id == item.id }) item.id else nextId()
        items = items + item.copy(id = id)
        return id
    }

    fun open(content: String, type: NativeMessageType = NativeMessageType.Info, durationMillis: Long? = 2400L): Long {
        return create(NativeMessageItem(id = 0L, content = content, type = type, durationMillis = durationMillis))
    }

    fun info(content: String): Long = open(content, NativeMessageType.Info)

    fun success(content: String): Long = open(content, NativeMessageType.Success)

    fun warning(content: String): Long = open(content, NativeMessageType.Warning)

    fun error(content: String): Long = open(content, NativeMessageType.Error)

    fun loading(content: String): Long = open(content, NativeMessageType.Loading, durationMillis = null)

    fun destroy(id: Long) {
        items = items.filterNot { it.id == id }
    }

    fun destroyAll() {
        items = emptyList()
    }
}

@Stable
class NativeDialogHostState {
    private var idSeed by mutableLongStateOf(0L)
    var items by mutableStateOf(listOf<NativeDiscreteDialogItem>())
        private set

    fun create(item: NativeDiscreteDialogItem): Long {
        idSeed += 1L
        val id = if (item.id > 0L && items.none { it.id == item.id }) item.id else idSeed
        items = items + item.copy(id = id)
        return id
    }

    fun open(
        title: String,
        content: String,
        confirmText: String? = null,
        cancelText: String? = null,
        onConfirm: (() -> Unit)? = null,
        onCancel: (() -> Unit)? = null,
    ): Long {
        return create(
            NativeDiscreteDialogItem(
                id = 0L,
                title = title,
                content = content,
                confirmText = confirmText,
                cancelText = cancelText,
                onConfirm = onConfirm,
                onCancel = onCancel,
            ),
        )
    }

    fun destroy(id: Long) {
        items = items.filterNot { it.id == id }
    }

    fun destroyAll() {
        items = emptyList()
    }
}

@Stable
class NativeLoadingBarState {
    var active by mutableStateOf(false)
        private set
    var error by mutableStateOf(false)
        private set
    var progress by mutableStateOf(0f)
        private set

    fun start() {
        active = true
        error = false
        progress = 0.18f
    }

    fun update(value: Float) {
        active = true
        progress = value.coerceIn(0f, 0.95f)
    }

    fun finish() {
        active = false
        error = false
        progress = 1f
    }

    fun fail() {
        active = false
        error = true
        progress = 1f
    }
}

@Stable
class NativeDiscreteApi internal constructor(
    val message: NativeMessageHostState,
    val notification: NativeNotificationHostState,
    val dialog: NativeDialogHostState,
    val loadingBar: NativeLoadingBarState,
)

@Composable
fun rememberNativeDiscreteApi(): NativeDiscreteApi {
    val message = remember { NativeMessageHostState() }
    val notification = rememberNativeNotificationHostState()
    val dialog = remember { NativeDialogHostState() }
    val loadingBar = remember { NativeLoadingBarState() }
    return remember(message, notification, dialog, loadingBar) {
        NativeDiscreteApi(
            message = message,
            notification = notification,
            dialog = dialog,
            loadingBar = loadingBar,
        )
    }
}

@Composable
fun NativeDiscreteHost(
    api: NativeDiscreteApi,
    modifier: Modifier = Modifier,
    config: NativeConfig? = null,
    messagePlacement: NativeMessagePlacement = NativeMessagePlacement.Top,
    notificationPlacement: NativeNotificationPlacement = NativeNotificationPlacement.TopRight,
    content: @Composable BoxScope.() -> Unit,
) {
    val hostContent: @Composable () -> Unit = {
        Box(modifier = modifier.fillMaxSize()) {
            content()
            NativeMessageViewport(
                messages = api.message.items,
                onDismiss = api.message::destroy,
                placement = messagePlacement,
            )
            NativeNotificationViewport(
                items = api.notification.items,
                onDismiss = api.notification::destroy,
                placement = notificationPlacement,
            )
            NativeDiscreteLoadingBar(api.loadingBar)
            api.dialog.items.forEach { item ->
                NativeDialog(
                    show = true,
                    title = item.title,
                    content = item.content,
                    confirmText = item.confirmText,
                    cancelText = item.cancelText,
                    closable = item.closable,
                    closeOnEsc = item.closeOnEsc,
                    closeOnClickOutside = item.closeOnClickOutside,
                    onConfirm = {
                        item.onConfirm?.invoke()
                        api.dialog.destroy(item.id)
                    },
                    onCancel = {
                        item.onCancel?.invoke()
                        api.dialog.destroy(item.id)
                    },
                )
            }
        }
    }
    if (config == null) {
        hostContent()
    } else {
        NativeConfigProvider(config = config, content = hostContent)
    }
}

@Composable
private fun BoxScope.NativeDiscreteLoadingBar(state: NativeLoadingBarState) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val widthFraction by animateFloatAsState(
        targetValue = state.progress.coerceIn(0f, 1f),
        animationSpec = tween(motion.durationMid),
        label = "nativeDiscreteLoadingBarProgress",
    )
    AnimatedVisibility(
        visible = state.active || state.progress >= 1f,
        enter = fadeIn(tween(motion.durationFast)),
        exit = fadeOut(tween(motion.durationMid)),
        modifier = Modifier.align(Alignment.TopStart),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(widthFraction)
                .height(2.dp)
                .background(if (state.error) palette.error else palette.primary),
        )
    }
}

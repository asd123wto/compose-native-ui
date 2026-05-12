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
class NativeMessageReactive internal constructor(
    private val host: NativeMessageHostState,
    val id: Long,
) {
    private fun current(): NativeMessageItem? = host.items.firstOrNull { it.id == id }

    var content: String
        get() = current()?.content.orEmpty()
        set(value) {
            host.update(id) { it.copy(content = value) }
        }

    var durationMillis: Long?
        get() = current()?.durationMillis
        set(value) {
            host.update(id) { it.copy(durationMillis = value) }
        }

    var closable: Boolean?
        get() = current()?.closable
        set(value) {
            host.update(id) { it.copy(closable = value) }
        }

    var keepAliveOnHover: Boolean?
        get() = current()?.keepAliveOnHover
        set(value) {
            host.update(id) { it.copy(keepAliveOnHover = value) }
        }

    var showIcon: Boolean
        get() = current()?.showIcon ?: true
        set(value) {
            host.update(id) { it.copy(showIcon = value) }
        }

    var type: NativeMessageType
        get() = current()?.type ?: NativeMessageType.Default
        set(value) {
            host.update(id) { it.copy(type = value) }
        }

    var icon: (@Composable () -> Unit)?
        get() = current()?.icon
        set(value) {
            host.update(id) { it.copy(icon = value) }
        }

    var onClose: (() -> Unit)?
        get() = current()?.onClose
        set(value) {
            host.update(id) { it.copy(onClose = value) }
        }

    fun destroy() {
        host.destroy(id)
    }
}

@Stable
class NativeMessageHostState {
    private var idSeed by mutableLongStateOf(0L)
    var items by mutableStateOf(listOf<NativeMessageItem>())
        private set

    private fun nextId(): Long {
        idSeed += 1L
        return idSeed
    }

    private fun normalizeId(id: Long): Long {
        if (id <= 0L || items.any { it.id == id }) return nextId()
        if (id > idSeed) idSeed = id
        return id
    }

    fun create(item: NativeMessageItem): Long {
        val id = normalizeId(item.id)
        items = items + item.copy(id = id)
        return id
    }

    fun create(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        val id = create(
            options.toNativeMessageItem(
                id = 0L,
                content = content,
                fallbackType = NativeMessageType.Default,
            ),
        )
        return NativeMessageReactive(this, id)
    }

    fun open(
        content: String,
        type: NativeMessageType = NativeMessageType.Default,
        durationMillis: Long? = null,
    ): Long {
        return create(NativeMessageItem(id = 0L, content = content, type = type, durationMillis = durationMillis))
    }

    fun info(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content, options.copy(type = NativeMessageType.Info))
    }

    fun success(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content, options.copy(type = NativeMessageType.Success))
    }

    fun warning(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content, options.copy(type = NativeMessageType.Warning))
    }

    fun error(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content, options.copy(type = NativeMessageType.Error))
    }

    fun loading(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content, options.copy(type = NativeMessageType.Loading))
    }

    fun update(id: Long, transform: (NativeMessageItem) -> NativeMessageItem): Boolean {
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return false
        val updated = items.toMutableList()
        updated[index] = transform(updated[index]).copy(id = id)
        items = updated
        return true
    }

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

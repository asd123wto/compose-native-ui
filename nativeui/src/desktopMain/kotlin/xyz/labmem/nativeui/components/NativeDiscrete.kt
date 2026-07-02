package xyz.labmem.nativeui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import xyz.labmem.nativeui.theme.NativeConfig
import xyz.labmem.nativeui.theme.NativeConfigProvider

enum class NativeDiscreteApiType {
    Message,
    Dialog,
    Notification,
    LoadingBar,
    Modal,

    ;

    companion object {
        val All: Set<NativeDiscreteApiType> = entries.toSet()
    }
}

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

data class NativeDiscreteModalItem(
    val id: Long = 0L,
    val title: String? = null,
    val content: String? = null,
    val closable: Boolean? = null,
    val closeOnEsc: Boolean? = null,
    val maskClosable: Boolean? = null,
    val onClose: (() -> Unit)? = null,
    val body: (@Composable () -> Unit)? = null,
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

    fun create(content: Number, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content.toString(), options)
    }

    fun open(
        content: String,
        type: NativeMessageType = NativeMessageType.Default,
        durationMillis: Long? = null,
    ): Long {
        return create(NativeMessageItem(id = 0L, content = content, type = type, durationMillis = durationMillis))
    }

    fun open(
        content: Number,
        type: NativeMessageType = NativeMessageType.Default,
        durationMillis: Long? = null,
    ): Long {
        return open(content.toString(), type = type, durationMillis = durationMillis)
    }

    fun info(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content, options.copy(type = NativeMessageType.Info))
    }

    fun info(content: Number, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return info(content.toString(), options)
    }

    fun success(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content, options.copy(type = NativeMessageType.Success))
    }

    fun success(content: Number, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return success(content.toString(), options)
    }

    fun warning(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content, options.copy(type = NativeMessageType.Warning))
    }

    fun warning(content: Number, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return warning(content.toString(), options)
    }

    fun error(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content, options.copy(type = NativeMessageType.Error))
    }

    fun error(content: Number, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return error(content.toString(), options)
    }

    fun loading(content: String, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return create(content, options.copy(type = NativeMessageType.Loading))
    }

    fun loading(content: Number, options: NativeMessageOptions = NativeMessageOptions()): NativeMessageReactive {
        return loading(content.toString(), options)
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

    private fun nextId(): Long {
        idSeed += 1L
        return idSeed
    }

    private fun normalizeId(id: Long): Long {
        if (id <= 0L || items.any { it.id == id }) return nextId()
        if (id > idSeed) idSeed = id
        return id
    }

    fun create(item: NativeDiscreteDialogItem): Long {
        val id = normalizeId(item.id)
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
class NativeDiscreteModalHostState {
    private var idSeed by mutableLongStateOf(0L)
    var items by mutableStateOf(listOf<NativeDiscreteModalItem>())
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

    fun create(item: NativeDiscreteModalItem): Long {
        val id = normalizeId(item.id)
        items = items + item.copy(id = id)
        return id
    }

    fun open(
        title: String? = null,
        content: String? = null,
        closable: Boolean? = null,
        closeOnEsc: Boolean? = null,
        maskClosable: Boolean? = null,
        onClose: (() -> Unit)? = null,
        body: (@Composable () -> Unit)? = null,
    ): Long {
        return create(
            NativeDiscreteModalItem(
                title = title,
                content = content,
                closable = closable,
                closeOnEsc = closeOnEsc,
                maskClosable = maskClosable,
                onClose = onClose,
                body = body,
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
class NativeDiscreteApi internal constructor(
    val message: NativeMessageHostState,
    val notification: NativeNotificationHostState,
    val dialog: NativeDialogHostState,
    val loadingBar: NativeLoadingBarState,
    val modal: NativeDiscreteModalHostState,
    val includes: Set<NativeDiscreteApiType>,
) {
    val app: NativeDiscreteApp = NativeDiscreteApp(this)

    fun has(type: NativeDiscreteApiType): Boolean {
        return type in includes
    }

    fun unmount() {
        message.destroyAll()
        notification.destroyAll()
        dialog.destroyAll()
        loadingBar.destroy()
        modal.destroyAll()
    }
}

class NativeDiscreteApp internal constructor(private val api: NativeDiscreteApi) {
    fun unmount() {
        api.unmount()
    }
}

fun createNativeDiscreteApi(
    includes: Set<NativeDiscreteApiType> = NativeDiscreteApiType.All,
): NativeDiscreteApi {
    return NativeDiscreteApi(
        message = NativeMessageHostState(),
        notification = NativeNotificationHostState(),
        dialog = NativeDialogHostState(),
        loadingBar = NativeLoadingBarState(),
        modal = NativeDiscreteModalHostState(),
        includes = includes.toSet(),
    )
}

@Composable
fun rememberNativeDiscreteApi(
    includes: Set<NativeDiscreteApiType> = NativeDiscreteApiType.All,
): NativeDiscreteApi {
    return remember(includes) { createNativeDiscreteApi(includes) }
}

@Composable
fun NativeDiscreteHost(
    api: NativeDiscreteApi,
    modifier: Modifier = Modifier,
    config: NativeConfig? = null,
    messagePlacement: NativeMessagePlacement = NativeMessagePlacement.Top,
    notificationPlacement: NativeNotificationPlacement = NativeNotificationPlacement.TopRight,
    loadingBarModifier: Modifier = Modifier,
    loadingBarStyle: NativeLoadingBarStyle = NativeLoadingBarStyle(),
    content: @Composable BoxScope.() -> Unit,
) {
    val hostContent: @Composable () -> Unit = {
        Box(modifier = modifier.fillMaxSize()) {
            content()
            if (api.has(NativeDiscreteApiType.Message)) {
                NativeMessageViewport(
                    messages = api.message.items,
                    onDismiss = api.message::destroy,
                    placement = messagePlacement,
                )
            }
            if (api.has(NativeDiscreteApiType.Notification)) {
                NativeNotificationViewport(
                    items = api.notification.items,
                    onDismiss = api.notification::destroy,
                    placement = notificationPlacement,
                )
            }
            if (api.has(NativeDiscreteApiType.LoadingBar)) {
                NativeLoadingBarHost(
                    state = api.loadingBar,
                    modifier = loadingBarModifier,
                    style = loadingBarStyle,
                )
            }
            if (api.has(NativeDiscreteApiType.Dialog)) {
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
                        onDismissRequest = {
                            item.onCancel?.invoke()
                            api.dialog.destroy(item.id)
                        },
                    )
                }
            }
            if (api.has(NativeDiscreteApiType.Modal)) {
                api.modal.items.forEach { item ->
                    val closeModal = {
                        item.onClose?.invoke()
                        api.modal.destroy(item.id)
                    }
                    NativeDialog(
                        show = true,
                        title = item.title,
                        content = item.content,
                        showIcon = false,
                        closable = item.closable,
                        closeOnEsc = item.closeOnEsc,
                        maskClosable = item.maskClosable,
                        body = item.body,
                        onClose = {
                            closeModal()
                            false
                        },
                        onDismissRequest = closeModal,
                    )
                }
            }
        }
    }
    if (config == null) {
        hostContent()
    } else {
        NativeConfigProvider(config = config, content = hostContent)
    }
}

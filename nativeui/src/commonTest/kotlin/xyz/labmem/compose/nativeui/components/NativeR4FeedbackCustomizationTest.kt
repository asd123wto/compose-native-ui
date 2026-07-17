package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import kotlin.test.*

class NativeR4FeedbackCustomizationTest {
    @Test
    fun styleResolversCoverEveryFeedbackPart() {
        val alert = NativeAlertPartStyle { Modifier }
        val dialog = NativeDialogPartStyle { Modifier }
        val drawer = NativeDrawerPartStyle { Modifier }
        val message = NativeMessagePartStyle { Modifier }
        val modal = NativeModalPartStyle { Modifier }
        val notification = NativeNotificationPartStyle { Modifier }
        val loadingBar = NativeLoadingBarPartStyle { Modifier }
        val spin = NativeSpinPartStyle { Modifier }

        val alertStyle = NativeAlertStyle(alert, alert, alert, alert, alert)
        NativeAlertPart.entries.forEach { assertSame(alert, alertStyle.resolve(it)) }
        val dialogStyle = NativeDialogStyle(dialog, dialog, dialog, dialog, dialog, dialog, dialog, dialog, dialog, dialog)
        NativeDialogPart.entries.forEach { assertSame(dialog, dialogStyle.resolve(it)) }
        val drawerStyle = NativeDrawerStyle(drawer, drawer, drawer, drawer, drawer, drawer, drawer, drawer)
        NativeDrawerPart.entries.forEach { assertSame(drawer, drawerStyle.resolve(it)) }
        val messageStyle = NativeMessageStyle(message, message, message, message, message, message)
        NativeMessagePart.entries.forEach { assertSame(message, messageStyle.resolve(it)) }
        val modalStyle = NativeModalStyle(modal, modal, modal, modal, modal, modal, modal, modal, modal, modal)
        NativeModalPart.entries.forEach { assertSame(modal, modalStyle.resolve(it)) }
        val notificationStyle = NativeNotificationStyle(
            notification,
            notification,
            notification,
            notification,
            notification,
            notification,
            notification,
            notification,
        )
        NativeNotificationPart.entries.forEach { assertSame(notification, notificationStyle.resolve(it)) }
        val loadingBarStyle = NativeLoadingBarStyle(root = loadingBar, bar = loadingBar)
        NativeLoadingBarPart.entries.forEach {
            assertSame(loadingBar, if (it == NativeLoadingBarPart.Root) loadingBarStyle.root else loadingBarStyle.bar)
        }
        val spinStyle = NativeSpinStyle(spin, spin, spin, spin, spin)
        NativeSpinPart.entries.forEach { assertSame(spin, spinStyle.resolve(it)) }
    }

    @Test
    fun interactionResolversCoverFixedAndStableIdParts() {
        val fixed = NativeInteractions(onClick = {})
        val alert = NativeAlertInteractions(fixed, fixed, fixed, fixed, fixed)
        NativeAlertPart.entries.forEach { assertSame(fixed, alert.resolve(it)) }
        val dialog = NativeDialogInteractions(fixed, fixed, fixed, fixed, fixed, fixed, fixed, fixed, fixed, fixed)
        NativeDialogPart.entries.forEach { assertSame(fixed, dialog.resolve(it)) }
        val drawer = NativeDrawerInteractions(fixed, fixed, fixed, fixed, fixed, fixed, fixed, fixed)
        NativeDrawerPart.entries.forEach { assertSame(fixed, drawer.resolve(it)) }
        val loadingBar = NativeLoadingBarInteractions(fixed, fixed)
        NativeLoadingBarPart.entries.forEach { assertSame(fixed, loadingBar.resolve(it)) }
        val spin = NativeSpinInteractions(fixed, fixed, fixed, fixed, fixed)
        NativeSpinPart.entries.forEach { assertSame(fixed, spin.resolve(it)) }

        val messageScopes = mutableListOf<NativeMessagePartScope>()
        val messageResolver = NativeMessagePartInteractions { scope -> messageScopes += scope; fixed }
        val message = NativeMessageInteractions(
            messageResolver,
            messageResolver,
            messageResolver,
            messageResolver,
            messageResolver,
            messageResolver,
        )
        NativeMessagePart.entries.forEach { part ->
            assertSame(fixed, message.resolve(NativeMessagePartScope(part, messageId = 41L)))
        }
        assertTrue(messageScopes.all { it.messageId == 41L })

        val modalScopes = mutableListOf<NativeModalPartScope>()
        val modalResolver = NativeModalPartInteractions { scope -> modalScopes += scope; fixed }
        val modal = NativeModalInteractions(
            modalResolver,
            modalResolver,
            modalResolver,
            modalResolver,
            modalResolver,
            modalResolver,
            modalResolver,
            modalResolver,
            modalResolver,
            modalResolver,
        )
        NativeModalPart.entries.forEach { part ->
            assertSame(fixed, modal.resolve(NativeModalPartScope(part, modalId = 51L)))
        }
        assertTrue(modalScopes.all { it.modalId == 51L })

        val notificationScopes = mutableListOf<NativeNotificationPartScope>()
        val notificationResolver = NativeNotificationPartInteractions { scope -> notificationScopes += scope; fixed }
        val notification = NativeNotificationInteractions(
            notificationResolver,
            notificationResolver,
            notificationResolver,
            notificationResolver,
            notificationResolver,
            notificationResolver,
            notificationResolver,
            notificationResolver,
        )
        NativeNotificationPart.entries.forEach { part ->
            assertSame(fixed, notification.resolve(NativeNotificationPartScope(part, notificationId = 61L)))
        }
        assertTrue(notificationScopes.all { it.notificationId == 61L })
    }

    @Test
    fun stateBuildersExposeFeedbackStateWithoutInventingIdentity() {
        val alert = nativeAlertPartState(
            part = NativeAlertPart.Close,
            type = NativeAlertType.Warning,
            bordered = false,
            closable = true,
            hovered = true,
            pressed = true,
        )
        assertEquals(NativeAlertType.Warning, alert.type)
        assertFalse(alert.bordered)
        assertTrue(alert.closable)
        assertTrue(alert.hovered && alert.pressed)

        val dialog = nativeDialogPartState(
            part = NativeDialogPart.PositiveButton,
            type = NativeDialogType.Error,
            mode = NativeDialogMode.InWindow,
            loading = true,
            closable = true,
            visible = true,
            disabled = true,
        )
        assertTrue(dialog.loading && dialog.expanded && dialog.disabled)
        assertFalse(dialog.enabled)

        val drawer = nativeDrawerPartState(
            part = NativeDrawerPart.Resizer,
            placement = NativeDrawerPlacement.Left,
            visible = true,
            resizable = true,
            dragging = true,
        )
        assertEquals(NativeDrawerPlacement.Left, drawer.placement)
        assertTrue(drawer.expanded && drawer.resizable && drawer.dragging)

        val message = nativeMessagePartState(
            scope = NativeMessagePartScope(NativeMessagePart.Timestamp, 71L),
            type = NativeMessageType.Success,
            placement = NativeMessagePlacement.BottomRight,
            closable = true,
            visible = true,
        )
        assertEquals(71L, message.messageId)
        assertEquals(NativeMessagePlacement.BottomRight, message.placement)
        assertTrue(message.expanded)

        val modal = nativeModalPartState(
            scope = NativeModalPartScope(NativeModalPart.Panel, 72L),
            preset = NativeModalPreset.Card,
            draggable = true,
            closable = true,
            visible = true,
        )
        assertEquals(72L, modal.modalId)
        assertEquals(NativeModalPreset.Card, modal.preset)
        assertTrue(modal.draggable && modal.expanded)

        val notification = nativeNotificationPartState(
            scope = NativeNotificationPartScope(NativeNotificationPart.Meta, 73L),
            type = NativeNotificationType.Info,
            placement = NativeNotificationPlacement.TopLeft,
            closable = false,
            visible = true,
        )
        assertEquals(73L, notification.notificationId)
        assertEquals(NativeNotificationPlacement.TopLeft, notification.placement)
        assertFalse(notification.closable)

        val loadingBar = nativeLoadingBarPartState(
            part = NativeLoadingBarPart.Bar,
            status = NativeLoadingBarStatus.Starting,
            progress = 0.42f,
            visible = true,
        )
        assertEquals(0.42f, loadingBar.progress)
        assertTrue(loadingBar.state.loading && loadingBar.expanded)

        val spin = nativeSpinPartState(
            part = NativeSpinPart.Overlay,
            loading = false,
            hasContent = true,
            delayed = true,
        )
        assertFalse(spin.loading)
        assertTrue(spin.hasContent && spin.delayed)
    }

    @Test
    fun commandHostsPreserveCustomizationAndStableIds() {
        val messageStyle = NativeMessageStyle(content = NativeMessagePartStyle { Modifier })
        val messageInteractions = NativeMessageInteractions(
            close = NativeMessagePartInteractions { NativeInteractions(onClick = {}) },
        )
        val messageHost = NativeMessageHostState()
        val message = messageHost.create(
            NativeMessageItem(
                id = 41L,
                content = "sensitive",
                style = messageStyle,
                interactions = messageInteractions,
            ),
        )
        assertEquals(41L, message)
        assertTrue(messageHost.update(message) { it.copy(content = "updated") })
        assertEquals(41L, messageHost.items.single().id)
        assertSame(messageStyle, messageHost.items.single().style)
        assertSame(messageInteractions, messageHost.items.single().interactions)
        assertNotEquals(message, messageHost.create(NativeMessageItem(id = 41L, content = "duplicate")))

        val modalStyle = NativeModalStyle(panel = NativeModalPartStyle { Modifier })
        val modalInteractions = NativeModalInteractions(
            close = NativeModalPartInteractions { NativeInteractions(onClick = {}) },
        )
        val modalHost = NativeModalHostState()
        val modal = modalHost.create(
            NativeModalOptions(id = 51L, style = modalStyle, interactions = modalInteractions),
        )
        assertEquals(51L, modal.id)
        assertTrue(modalHost.update(modal.id) { it.copy(title = "updated") })
        assertEquals(51L, modalHost.items.single().id)
        assertSame(modalStyle, modalHost.items.single().style)
        assertSame(modalInteractions, modalHost.items.single().interactions)
        assertNotEquals(modal.id, modalHost.create(NativeModalOptions(id = 51L)).id)

        val notificationStyle = NativeNotificationStyle(content = NativeNotificationPartStyle { Modifier })
        val notificationInteractions = NativeNotificationInteractions(
            close = NativeNotificationPartInteractions { NativeInteractions(onClick = {}) },
        )
        val notificationHost = NativeNotificationHostState()
        val notification = notificationHost.create(
            NativeNotificationItem(
                id = 61L,
                content = "sensitive",
                style = notificationStyle,
                interactions = notificationInteractions,
            ),
        )
        assertTrue(notificationHost.update(notification) { it.copy(content = "updated") })
        assertEquals(61L, notificationHost.items.single().id)
        assertSame(notificationStyle, notificationHost.items.single().style)
        assertSame(notificationInteractions, notificationHost.items.single().interactions)
        assertNotEquals(notification, notificationHost.create(NativeNotificationItem(id = 61L)))
    }

    @Test
    fun builtInRunsBeforeHitPartAndRootAndConsumeStopsOnlyRoot() {
        val calls = mutableListOf<String>()
        val root = NativeModalPartScope(NativeModalPart.Root, modalId = 81L)
        val close = NativeModalPartScope(NativeModalPart.Close, modalId = 81L)
        val dispatcher = NativePartInteractionDispatcher(root).apply {
            resolveInteractions = { scope ->
                when (scope) {
                    close -> NativeInteractions(onClick = { calls += "close" })
                    root -> NativeInteractions(onClick = { calls += "root" })
                    else -> null
                }
            }
        }
        dispatcher.tracker.rememberPrimary(pointerSnapshot(close))
        dispatcher.performClick(ownerPart = close) { calls += "built-in" }
        assertEquals(listOf("built-in", "close", "root"), calls)

        calls.clear()
        dispatcher.resolveInteractions = { scope ->
            when (scope) {
                close -> NativeInteractions(onClick = { calls += "close"; it.consume() })
                root -> NativeInteractions(onClick = { calls += "root" })
                else -> null
            }
        }
        dispatcher.tracker.rememberPrimary(pointerSnapshot(close))
        dispatcher.performClick(ownerPart = close) { calls += "built-in" }
        assertEquals(listOf("built-in", "close"), calls)
    }

    private fun <P : Any> pointerSnapshot(part: P): NativePartPointerSnapshot<P> = NativePartPointerSnapshot(
        part = part,
        position = Offset.Zero,
        button = NativePointerButton.Primary,
        modifiers = NativeKeyModifiers(),
    )
}

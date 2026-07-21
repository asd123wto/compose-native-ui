package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals

class NativeCustomizationDesktopTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun removingCustomizationCancelsPendingLongPress() {
        var customized by mutableStateOf(true)
        val longPressCalls = AtomicInteger()
        val scene = ImageComposeScene(
            width = 240,
            height = 120,
            density = Density(1f),
        ) {
            NativeSpin(
                modifier = Modifier.fillMaxSize(),
                spinning = false,
                style = NativeSpinStyle(),
                interactions = if (customized) {
                    NativeSpinInteractions(
                        root = NativeInteractions(onLongPress = { longPressCalls.incrementAndGet() }),
                    )
                } else {
                    NativeSpinInteractions()
                },
            )
        }

        try {
            val position = Offset(120f, 60f)
            scene.render()
            scene.sendPointerEvent(
                eventType = PointerEventType.Move,
                position = position,
                buttons = PointerButtons(),
            )
            scene.sendPointerEvent(
                eventType = PointerEventType.Press,
                position = position,
                buttons = PointerButtons(isPrimaryPressed = true),
                button = PointerButton.Primary,
            )
            scene.render()

            customized = false
            scene.render()
            Thread.sleep(550L)
            scene.render()

            assertEquals(0, longPressCalls.get())

            scene.sendPointerEvent(
                eventType = PointerEventType.Release,
                position = position,
                buttons = PointerButtons(),
                button = PointerButton.Primary,
            )
            scene.render()
            assertEquals(0, longPressCalls.get())
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun removingLongPressCallbackDoesNotSwallowReleaseClick() {
        var handlesLongPress by mutableStateOf(true)
        val longPressCalls = AtomicInteger()
        val clickCalls = AtomicInteger()
        val scene = ImageComposeScene(
            width = 240,
            height = 120,
            density = Density(1f),
        ) {
            NativeSpin(
                modifier = Modifier.fillMaxSize(),
                spinning = false,
                style = NativeSpinStyle(root = NativeSpinPartStyle { Modifier }),
                interactions = NativeSpinInteractions(
                    root = if (handlesLongPress) {
                        NativeInteractions(onLongPress = { longPressCalls.incrementAndGet() })
                    } else {
                        NativeInteractions(onClick = { clickCalls.incrementAndGet() })
                    },
                ),
            )
        }

        try {
            val position = Offset(120f, 60f)
            scene.render()
            scene.sendPointerEvent(
                eventType = PointerEventType.Move,
                position = position,
                buttons = PointerButtons(),
            )
            scene.sendPointerEvent(
                eventType = PointerEventType.Press,
                position = position,
                buttons = PointerButtons(isPrimaryPressed = true),
                button = PointerButton.Primary,
            )
            scene.render()

            handlesLongPress = false
            scene.render()
            Thread.sleep(550L)
            scene.render()
            scene.sendPointerEvent(
                eventType = PointerEventType.Release,
                position = position,
                buttons = PointerButtons(),
                button = PointerButton.Primary,
            )
            scene.render()

            assertEquals(0, longPressCalls.get())
            assertEquals(1, clickCalls.get())
        } finally {
            scene.close()
        }
    }
}

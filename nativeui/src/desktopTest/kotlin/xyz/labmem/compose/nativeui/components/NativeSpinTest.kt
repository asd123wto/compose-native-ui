package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import kotlin.test.Test
import kotlin.test.assertEquals

class NativeSpinTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun stoppedEmptyOverlayDoesNotBlockSiblingPointerInput() {
        var clickCount = 0
        val scene = ImageComposeScene(
            width = 320,
            height = 180,
            density = Density(1f),
        ) {
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable { clickCount++ },
                )
                NativeSpin(
                    modifier = Modifier.fillMaxSize(),
                    spinning = false,
                ) {}
            }
        }

        try {
            scene.render()
            scene.clickAt(Offset(160f, 90f))

            assertEquals(1, clickCount)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun explicitInteractionsStillReceivePointerInput() {
        var interactionCount = 0
        val scene = ImageComposeScene(
            width = 320,
            height = 180,
            density = Density(1f),
        ) {
            NativeSpin(
                modifier = Modifier.fillMaxSize(),
                spinning = false,
                style = NativeSpinStyle(),
                interactions = NativeSpinInteractions(
                    root = NativeInteractions(onClick = { interactionCount++ }),
                ),
            ) {}
        }

        try {
            scene.render()
            scene.clickAt(Offset(160f, 90f))

            assertEquals(1, interactionCount)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun ImageComposeScene.clickAt(position: Offset) {
        sendPointerEvent(
            eventType = PointerEventType.Move,
            position = position,
            buttons = PointerButtons(),
        )
        render()
        sendPointerEvent(
            eventType = PointerEventType.Press,
            position = position,
            buttons = PointerButtons(isPrimaryPressed = true),
            button = PointerButton.Primary,
        )
        sendPointerEvent(
            eventType = PointerEventType.Release,
            position = position,
            buttons = PointerButtons(),
            button = PointerButton.Primary,
        )
        render()
    }
}

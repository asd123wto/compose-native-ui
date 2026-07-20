package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeTheme
import kotlin.test.Test
import kotlin.test.assertEquals

class NativeAnchorControlledTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun controlledAnchorDelegatesNormalizedHref() {
        var navigatedHref: String? = null
        var secondLinkBounds: Rect? = null
        val scene = ImageComposeScene(
            width = 220,
            height = 100,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeAnchor(
                    activeHref = "#first",
                    onNavigate = { navigatedHref = it },
                    modifier = Modifier.width(200.dp),
                ) {
                    link(title = "First", href = "#first")
                    link(
                        href = "second",
                        titleContent = {
                            Text(
                                text = "Second",
                                modifier = Modifier.onGloballyPositioned {
                                    secondLinkBounds = it.boundsInRoot()
                                },
                            )
                        },
                    )
                }
            }
        }

        try {
            repeat(3) { scene.render() }
            scene.clickAt(requireNotNull(secondLinkBounds).center)

            assertEquals("#second", navigatedHref)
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

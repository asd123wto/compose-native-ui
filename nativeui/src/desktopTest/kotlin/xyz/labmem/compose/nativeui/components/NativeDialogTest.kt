package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * NativeDialog 挂载边界和离散宿主回归测试。
 *
 * @author ltty
 */
class NativeDialogTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun parentMountOnlyInterceptsPointerInsideBoundedParent() {
        var backgroundClicks = 0
        var maskClicks = 0
        var dismissRequests = 0
        val scene = ImageComposeScene(
            width = 400,
            height = 300,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clickable { backgroundClicks++ },
                    )
                    Box(
                        Modifier
                            .offset(x = 50.dp, y = 40.dp)
                            .size(width = 300.dp, height = 200.dp),
                    ) {
                        NativeDialog(
                            show = true,
                            mountTarget = NativeDialogMountTarget.Parent,
                            title = "Confirm",
                            content = "Continue?",
                            maskClosable = true,
                            onMaskClick = { maskClicks++ },
                            onDismissRequest = { dismissRequests++ },
                        )
                    }
                }
            }
        }

        try {
            repeat(3) { scene.render() }

            scene.clickAt(Offset(20f, 20f))
            assertEquals(1, backgroundClicks)

            scene.clickAt(Offset(55f, 45f))
            assertEquals(1, backgroundClicks)
            assertEquals(1, maskClicks)
            assertEquals(1, dismissRequests)
        } finally {
            scene.close()
        }
    }

    @Test
    fun discreteDialogHostPreservesParentMountTarget() {
        val state = NativeDialogHostState()

        state.open(
            title = "Confirm",
            content = "Continue?",
            mountTarget = NativeDialogMountTarget.Parent,
        )

        assertEquals(NativeDialogMountTarget.Parent, state.items.single().mountTarget)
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

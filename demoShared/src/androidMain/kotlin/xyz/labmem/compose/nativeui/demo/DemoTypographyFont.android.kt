package xyz.labmem.compose.nativeui.demo

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import xyz.labmem.compose.nativeui.demo.generated.resources.Res
import xyz.labmem.compose.nativeui.demo.generated.resources.nativeui_demo_regular
import org.jetbrains.compose.resources.Font as ResourceFont

@Composable
internal actual fun rememberDemoFont(): Font? {
    return ResourceFont(Res.font.nativeui_demo_regular)
}

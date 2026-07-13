package xyz.labmem.compose.nativeui.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.font.Font
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont
import xyz.labmem.compose.nativeui.demo.generated.resources.Res
import xyz.labmem.compose.nativeui.demo.generated.resources.nativeui_demo_regular

@OptIn(ExperimentalResourceApi::class)
@Composable
internal actual fun rememberDemoFont(): Font? {
    val demoFont by preloadFont(Res.font.nativeui_demo_regular)
    return demoFont
}

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState
import kotlin.reflect.KClass

/**
 * @Author lty
 * @Date 2021/9/27 17:19
 */
abstract class MyWindowStage {
    var visible: Boolean = true
    var state: @Composable () -> WindowState = { rememberWindowState() }
    var title: String = "Untitled App"
    var icon: @Composable () -> Painter? = { null }
    var undecorated: Boolean = false
    var resizable: Boolean = true
    var enabled: Boolean = true
    var focusable: Boolean = true
    var alwaysOnTop: Boolean = false
    var onPreviewKeyEvent: (KeyEvent) -> Boolean = { false }
    var onKeyEvent: (KeyEvent) -> Boolean = { false }
    abstract var content: @Composable () -> Unit

    open fun close() {
        MyWindowsRouting.windows.remove(stageId)
    }

    fun jump(targetStage: KClass<out MyWindowStage>, callBack: (() -> Unit)?) {
        MyWindowsRouting.openNewWindow(this, targetStage, callBack)
    }

    fun <T : MyWindowStage> getRequestApp(): T? {
        stagePid?.let {
            MyWindowsRouting.windows[stagePid]?.let {
                return it.window as T
            }
        }
        return null
    }

    lateinit var stageId: String

    val stagePid: String? = null
}
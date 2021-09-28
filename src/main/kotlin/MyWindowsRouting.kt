import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.Window
import cn.hutool.core.util.IdUtil
import kotlin.reflect.KClass

/**
 * 窗口路由
 * @Author lty
 * @Date 2021/9/27 17:19
 */
class MyWindowsRouting {

    companion object {
        val windows = mutableStateMapOf<String, MyWindow>()

        fun runMain(mainStage: KClass<out MyWindowStage>, callBack: (() -> Unit)?): Companion {
            openNewWindow(this, mainStage, callBack)
            return this
        }

        fun openNewWindow(stage: Any, targetStage: KClass<out MyWindowStage>, callBack: (() -> Unit)?) {
            val target = targetStage.java
            val id = IdUtil.simpleUUID()
            val window = target.getDeclaredConstructor().newInstance()
            target.superclass.getDeclaredField("stageId").apply {
                isAccessible = true
                set(window, id)
            }
            if (stage is MyWindowStage) {
                target.superclass.getDeclaredField("stagePid").apply {
                    isAccessible = true
                    set(window, stage.stageId)
                }
            }
            windows[id] = MyWindow().apply {
                this.window = window
                this.callBack = callBack
            }
        }

        @Composable
        fun myWindow(myWindow: MyWindow): Unit {
            val window = myWindow.window!!
            fun content(): @Composable (FrameWindowScope.() -> Unit) = {
                myWindow.callBack?.let { it() }
                window.content()
            }
            return Window(
                onCloseRequest = window::close,
                title = window.title,
                state = window.state(),
                content = content(),
                visible = window.visible,
                icon = window.icon(),
                undecorated = window.undecorated,
                resizable = window.resizable,
                enabled = window.enabled,
                focusable = window.focusable,
                alwaysOnTop = window.alwaysOnTop,
                onPreviewKeyEvent = window.onPreviewKeyEvent,
                onKeyEvent = window.onKeyEvent,
            )
        }


        fun exit() {
            windows.clear()
        }
    }

    class MyWindow {
        var window: MyWindowStage? = null
        var callBack: (() -> Unit)? = null
    }

}
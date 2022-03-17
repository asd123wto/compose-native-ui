package core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.Window
import kotlin.reflect.KClass

/**
 * 窗口路由
 * @Author lty
 * @Date 2021/9/27 17:19
 */
class MyWindowsRouting {

    companion object {
        val windows = mutableStateListOf<MyWindow>()

        fun foundWindow(id: String): MyWindow? {
            windows.forEach { v ->
                if (v.classId == id)
                    return v
            }
            return null
        }

        fun runMain(mainStage: KClass<out MyWindowStage>, callBack: (() -> Unit)?): Companion {
            openNewWindow(this, mainStage, callBack)
            return this
        }

        fun openNewWindow(stage: Any, targetStage: KClass<out MyWindowStage>, callBack: (() -> Unit)?) {
            val target = targetStage.java
            val id = target.name
            val win = foundWindow(id)
            if (win != null) {
                win.frame?.let {
                    it.isAlwaysOnTop = true
                    it.isAlwaysOnTop = win.window!!.alwaysOnTop
                }
                return
            }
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
            windows.add(MyWindow().apply {
                this.classId = id
                this.window = window
                this.callBack = callBack
            }
            )
        }

        @Composable
        fun myWindow(myWindow: MyWindow): Unit {
            val window = myWindow.window!!
            fun content(): @Composable (FrameWindowScope.() -> Unit) = {
                myWindow.frame = this.window
                myWindow.frame?.isAlwaysOnTop = window.alwaysOnTop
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
                alwaysOnTop = true,
                onPreviewKeyEvent = window.onPreviewKeyEvent,
                onKeyEvent = window.onKeyEvent,
            )
        }


        fun exit() {
            windows.clear()
        }
    }

    class MyWindow {
        var classId: String? = null
        var window: MyWindowStage? = null
        var callBack: (() -> Unit)? = null
        var frame: ComposeWindow? = null
    }

}
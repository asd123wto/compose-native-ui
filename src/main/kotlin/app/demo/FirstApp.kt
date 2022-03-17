package app.demo

import androidx.compose.desktop.ui.tooling.preview.Preview
import core.MyWindowStage
import core.MyWindowsRouting
import androidx.compose.foundation.layout.Column
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import cn.hutool.core.lang.Console

/**
 * @Author lty
 * @Date 2021/9/27 15:21
 */

class FirstApp : MyWindowStage() {

    init {

        title = "app.demo.FirstApp"
        state = { rememberWindowState(width = 800.dp, height = 640.dp) }
        icon = { painterResource("icon.ico") }
    }

    var btnText: MutableState<String>? = null

    /**
     * 重写关闭方法
     */
    override fun close() {
        //关闭所有窗口
        MyWindowsRouting.exit()
    }

    @Preview
    @Composable
    override fun content(){
        btnText = remember { mutableStateOf("hello First APP!") }
        Column {
            Text(btnText!!.value)
            Button({
                jump(SecondApp::class) {
                    Console.log("打开SecondApp ")
                }
            }) {
                Text("跳到SecondApp ")
            }
        }
    }

}





package app.demo

import androidx.compose.desktop.ui.tooling.preview.Preview
import core.MyWindowStage
import androidx.compose.foundation.layout.Column
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import cn.hutool.core.lang.Console

/**
 * @Author lty
 * @Date 2021/9/28 9:30
 */
class SecondApp : MyWindowStage() {

    init {
        title = "app.demo.SecondApp"
        state = { rememberWindowState(width = 1024.dp, height = 768.dp) }
        icon = { painterResource("icon.ico") }
    }

    @Preview
    @Composable
    override fun content() {
        Column {
            Text("hello app.demo.SecondApp!")
            Button({
                val firstApp = getRequestApp<FirstApp>()
                firstApp?.let {
                    it.btnText!!.value = "Hello World"
                }
                Console.log("修改成功")
            }) {
                Text("修改FirstApp Text")
            }
        }
    }


}
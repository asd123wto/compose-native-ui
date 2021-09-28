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
        title = "SecondApp"
        state = { rememberWindowState(width = 1024.dp, height = 768.dp) }
        icon = { painterResource("icon.ico") }
    }


    override var content: @Composable () -> Unit = {
        Column {
            Text("hello SecondApp!")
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
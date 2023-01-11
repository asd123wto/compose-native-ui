package xyz.labmme.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import xyz.labmme.jbu.api.JBM
import xyz.labmme.jbu.api.JBU
import xyz.labmme.jbu.pojo.TabsData
import xyz.labmme.jbu.tool.toDp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/9/16 12:45
 */
val modal = JBM()

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        undecorated = false,
        title = "Lab App",
        state = WindowState(size = DpSize(1024.dp, 768.dp))
    ) {
        //注册弹出层
        modal.register(this)
        val tabList = remember {
            mutableStateListOf<TabsData>().apply {
                add(TabsData(title = "首页") { Home().show() })
                add(TabsData(title = "按钮") { Button().show() })
                add(TabsData(title = "输入框") { TextInput().show() })
                add(TabsData(title = "弹出层") { Alert().show() })
                add(TabsData(title = "标签") {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "上面就是标签，看看就好懒得写了 🤣",
                            fontSize = 30.sp,
                        )
                    }
                })
                add(TabsData(title = "栅格") { Grid().show() })
            }
        }
        Box(modifier = Modifier.fillMaxSize().padding(10f.toDp())) {
            JBU.Tabs(tabList)
        }
    }
}

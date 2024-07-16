package xyz.labmme.demo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmme.jbu.api.JBU
import xyz.labmme.jbu.module.GridBuild
import xyz.labmme.jbu.tool.toDp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/9/19 13:49
 */
class Grid {
    val borderColor = Color(224, 224, 230)
    val borderSelectColor = Color(24, 160, 88)

    @Composable
    fun show() {
        var width by remember { mutableStateOf(0) }
        var height by remember { mutableStateOf(0) }
        Box(modifier = Modifier.fillMaxSize().onSizeChanged {
            width = it.width
            height = it.height
        }.verticalScroll(rememberScrollState())) {
            Column {
                Row() {
                    GridBuild().push {
                        //基础
                        base()
                    }.build()
                }
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun base() {
        var bc by remember { mutableStateOf(borderColor) }
        Box(
            modifier = Modifier.padding(10.toDp())
                .border(
                    border = BorderStroke(
                        width = 1f.dp,
                        color = bc,
                    ),
                ).onPointerEvent(PointerEventType.Enter) {
                    bc = borderSelectColor
                }.onPointerEvent(PointerEventType.Exit) {
                    bc = borderColor
                },
            contentAlignment = Alignment.TopStart
        ) {
            Column(
                modifier = Modifier.padding(15.toDp())
            ) {
                var value by remember { mutableStateOf("") }
                Text("演示", fontSize = 20.sp)
                Text(
                    "自适应栅格，默认间距4fdp",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.Button(text = "工具按钮1")
                }.push {
                    JBU.Button(text = "工具按钮2")
                }.push {
                    JBU.Button(text = "工具按钮3")
                }.push {
                    JBU.Button(text = "工具按钮4")
                }.push {
                    JBU.Button(text = "工具按钮5")
                }.push {
                    JBU.Button(text = "工具按钮6")
                }.push {
                    JBU.Button(text = "工具按钮7")
                }.push {
                    JBU.Button(text = "工具按钮8")
                }.push {
                    JBU.Button(text = "工具按钮9")
                }.push {
                    JBU.Button(text = "工具按钮10")
                }.build()

                Text(
                    "自适应栅格，间距15fdp",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.Button(text = "工具按钮1")
                }.push {
                    JBU.Button(text = "工具按钮2")
                }.push {
                    JBU.Button(text = "工具按钮3")
                }.push {
                    JBU.Button(text = "工具按钮4")
                }.push {
                    JBU.Button(text = "工具按钮5")
                }.push {
                    JBU.Button(text = "工具按钮6")
                }.push {
                    JBU.Button(text = "工具按钮7")
                }.push {
                    JBU.Button(text = "工具按钮8")
                }.push {
                    JBU.Button(text = "工具按钮9")
                }.push {
                    JBU.Button(text = "工具按钮10")
                }.build(interval = 15f)

                Text(
                    "自定义栅格，一行3个",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.Button(text = "工具按钮1")
                }.push {
                    JBU.Button(text = "工具按钮2")
                }.push {
                    JBU.Button(text = "工具按钮3")
                }.push {
                    JBU.Button(text = "工具按钮4")
                }.push {
                    JBU.Button(text = "工具按钮5")
                }.push {
                    JBU.Button(text = "工具按钮6")
                }.push {
                    JBU.Button(text = "工具按钮7")
                }.push {
                    JBU.Button(text = "工具按钮8")
                }.push {
                    JBU.Button(text = "工具按钮9")
                }.push {
                    JBU.Button(text = "工具按钮10")
                }.build(3, auto = false)
            }
        }
    }
}
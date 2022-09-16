package xyz.labmme.demo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import xyz.labmme.jbu.api.JBU
import xyz.labmme.jbu.enums.BtnEnums
import xyz.labmme.jbu.enums.MessageEnums
import xyz.labmme.jbu.style.BtnStyle
import xyz.labmme.jbu.style.IconStyle
import xyz.labmme.jbu.style.MessageStyle
import xyz.labmme.jbu.tool.toDp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/9/16 14:48
 */
class Button {

    @Composable
    fun show() {
        var width by remember { mutableStateOf(0) }
        var height by remember { mutableStateOf(0) }
        Box(modifier = Modifier.fillMaxSize().onSizeChanged {
            width = it.width
            height = it.height
        }) {
            Column {
                Row {
                    Box(
                        modifier = Modifier
                            .width(width.div(2).toDp())
                            .padding(15.toDp())
                            .border(
                                border = BorderStroke(
                                    width = 1f.dp,
                                    color = Color(224, 224, 230),
                                ),
                            ),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Column(
                            modifier = Modifier.padding(20.toDp())
                        ) {
                            Text("基础", fontSize = 20.sp)
                            Text(
                                "按钮的 type 分别为 default, primary, info, success, warning 和 error。",
                                fontSize = 15.sp,
                                modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                            )
                             {
                                JBU.Button(
                                    text = "Default",
                                    onClickSync = {
                                        modal.addMessage("点击了Default按钮!")
                                    }
                                )
                                JBU.Button(
                                    text = "Primary",
                                    style = BtnStyle {
                                        it.type = BtnEnums.Type.primary
                                    },
                                    onClickSync = {
                                        modal.addMessage("点击了Primary按钮!")
                                    }
                                )
                                JBU.Button(
                                    text = "Info",
                                    style = BtnStyle {
                                        it.type = BtnEnums.Type.info
                                    },
                                    onClickSync = {
                                        modal.addMessage("点击了Info按钮!")
                                    }
                                )
                                JBU.Button(
                                    text = "Success",
                                    style = BtnStyle {
                                        it.type = BtnEnums.Type.success
                                    },
                                    onClickSync = {
                                        modal.addMessage("点击了Success按钮!")
                                    }
                                )
                                JBU.Button(
                                    text = "Warning",
                                    style = BtnStyle {
                                        it.type = BtnEnums.Type.warning
                                    },
                                    onClickSync = {
                                        modal.addMessage("点击了Warning按钮!")
                                    }
                                )
                                JBU.Button(
                                    text = "Error",
                                    style = BtnStyle {
                                        it.type = BtnEnums.Type.error
                                    },
                                    onClickSync = {
                                        modal.addMessage("点击了Error按钮!")
                                    }
                                )
                            }
                        }


                    }
                }
            }

        }

    }

}
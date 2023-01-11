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
import kotlinx.coroutines.*
import xyz.labmme.jbu.api.JBU
import xyz.labmme.jbu.enums.BtnEnums
import xyz.labmme.jbu.enums.InputEnums
import xyz.labmme.jbu.enums.MessageEnums
import xyz.labmme.jbu.module.GridBuild
import xyz.labmme.jbu.style.BtnStyle
import xyz.labmme.jbu.style.InputStyle
import xyz.labmme.jbu.style.MessageStyle
import xyz.labmme.jbu.tool.toDp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2023/1/11 15:01
 */
class Alert {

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
                    }.push {
                        //试用
                        tryDo()
                    }.build(1, auto = false)
                }
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class, DelicateCoroutinesApi::class)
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
                Text("基础用法", fontSize = 20.sp)
                Text(
                    "消息弹窗（默认3秒显示）、加载模态",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    Column {
                        JBU.Button(
                            text = "info消息（普通）",
                            style = BtnStyle { it.type = BtnEnums.Type.info }) { modal.addMessage("info消息") }
                        JBU.Button(
                            text = "info消息（标题）",
                            style = BtnStyle { it.type = BtnEnums.Type.info }) {
                            modal.addMessage(
                                "info消息",
                                label = "弹窗演示"
                            )
                        }
                    }

                }.push {
                    Column {
                        JBU.Button(text = "success消息（普通）", style = BtnStyle { it.type = BtnEnums.Type.success }) {
                            modal.addMessage("success消息", style = MessageStyle {
                                it.type = MessageEnums.Type.success
                            })
                        }
                        JBU.Button(text = "success消息（标题）", style = BtnStyle { it.type = BtnEnums.Type.success }) {
                            modal.addMessage("success消息", label = "弹窗演示", style = MessageStyle {
                                it.type = MessageEnums.Type.success
                            })
                        }
                    }
                }.push {
                    Column {
                        JBU.Button(text = "warning消息（普通）", style = BtnStyle { it.type = BtnEnums.Type.warning }) {
                            modal.addMessage("warning消息", style = MessageStyle {
                                it.type = MessageEnums.Type.warning
                            })
                        }
                        JBU.Button(text = "warning消息（标题）", style = BtnStyle { it.type = BtnEnums.Type.warning }) {
                            modal.addMessage("warning消息", label = "弹窗演示", style = MessageStyle {
                                it.type = MessageEnums.Type.warning
                            })
                        }
                    }
                }.push {
                    Column {
                        JBU.Button(text = "error消息（普通）", style = BtnStyle { it.type = BtnEnums.Type.error }) {
                            modal.addMessage("error消息", style = MessageStyle {
                                it.type = MessageEnums.Type.error
                            })
                        }
                        JBU.Button(text = "error消息（标题）", style = BtnStyle { it.type = BtnEnums.Type.error }) {
                            modal.addMessage("error消息", label = "弹窗演示", style = MessageStyle {
                                it.type = MessageEnums.Type.error
                            })
                        }
                    }
                }.push {
                    Column {
                        JBU.Button(text = "loading消息（普通）", style = BtnStyle { it.type = BtnEnums.Type.primary }) {
                            modal.addMessage("loading消息", style = MessageStyle {
                                it.type = MessageEnums.Type.loading
                            })
                        }
                        JBU.Button(text = "loading消息（标题）", style = BtnStyle { it.type = BtnEnums.Type.primary }) {
                            modal.addMessage("loading消息", label = "弹窗演示", style = MessageStyle {
                                it.type = MessageEnums.Type.loading
                            })
                        }
                    }
                }.push {
                    Column {
                        JBU.Button(text = "loading模态1（5秒）", style = BtnStyle { it.type = BtnEnums.Type.default }) {
                            modal.loading()
                            modal.loadingState.value = true
                            GlobalScope.launch(Dispatchers.Main) {
                                delay(5000)
                                modal.loadingState.value = false
                            }
                        }
                        JBU.Button(text = "loading模态2（5秒）", style = BtnStyle { it.type = BtnEnums.Type.default }) {
                            modal.loading(1)
                            modal.loadingState.value = true
                            GlobalScope.launch(Dispatchers.Main) {
                                delay(5000)
                                modal.loadingState.value = false
                            }
                        }
                    }
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class, DelicateCoroutinesApi::class)
    @Composable
    fun tryDo() {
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
                var value by remember { mutableStateOf("默认消息") }
                var time by remember { mutableStateOf("3000") }
                Text("试用", fontSize = 20.sp)
                GridBuild().push {
                    JBU.TextInput(placeholder = "输入弹窗消息", value = value) {
                        value = it
                    }
                }.push {
                    JBU.TextInput(placeholder = "输入弹窗停留时间(ms)", value = time, style = InputStyle {
                        it.type = InputEnums.Type.num
                    }) {
                        time = it.ifBlank { "0" }
                    }
                }.push {
                    JBU.Button(
                        text = "启动弹窗",
                        style = BtnStyle { it.type = BtnEnums.Type.info }) {
                        modal.addMessage(
                            value,
                            label = "自定义消息测试",
                            style = MessageStyle {
                                it.time = time.toLong()
                            }
                        )
                    }
                }.push {
                    modal.loading(0, value)
                    JBU.Button(
                        text = "启动Loading",
                        style = BtnStyle { it.type = BtnEnums.Type.success }) {
                        modal.loadingState.value = true
                        GlobalScope.launch(Dispatchers.Main) {
                            delay(time.toLong())
                            modal.loadingState.value = false
                        }
                    }
                }.build()
            }
        }
    }

}
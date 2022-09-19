package xyz.labmme.demo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.sharp.AccountBox
import androidx.compose.material.icons.sharp.Place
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
import xyz.labmme.jbu.enums.BtnEnums
import xyz.labmme.jbu.module.GridBuild
import xyz.labmme.jbu.style.BtnStyle
import xyz.labmme.jbu.style.IconStyle
import xyz.labmme.jbu.tool.toDp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/9/16 14:48
 */
class Button {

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
                        //次要
                        secondary()
                    }.push {
                        //次次要
                        third()
                    }.push {
                        //次次次要
                        fourth()
                    }.push {
                        //ghost
                        ghost()
                    }.push {
                     //尺寸
                        size()
                    }.push {
                        //禁用
                        disable()
                    }.push {
                        //图标
                        icon()
                    }.push {
                    }.build(2, auto = false)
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
                Text("基础", fontSize = 20.sp)
                Text(
                    "按钮的 type 分别为 default, primary, info, success, warning 和 error。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.Button(
                        text = "Default",
                        onClickSync = {
                            modal.addMessage("点击了Default按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Primary",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Info",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Success",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Warning",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning按钮!")
                        }
                    )
                }.push {

                    JBU.Button(
                        text = "Error",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error按钮!")
                        }
                    )
                }.build()
            }
        }
    }


    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun secondary() {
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
                Text("次要按钮", fontSize = 20.sp)
                GridBuild().push {
                    JBU.Button(
                        text = "Default",
                        style = BtnStyle {
                            it.level = BtnEnums.Level.two
                        },
                        onClickSync = {
                            modal.addMessage("点击了Default 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Primary",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                            it.level = BtnEnums.Level.two
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Info",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                            it.level = BtnEnums.Level.two
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Success",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                            it.level = BtnEnums.Level.two
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Warning",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                            it.level = BtnEnums.Level.two
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Error",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                            it.level = BtnEnums.Level.two
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Default",
                        style = BtnStyle {
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Default 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Primary",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Info",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Success",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Warning",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Error",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Default 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning 次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                            it.level = BtnEnums.Level.two
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error 次要按钮!")
                        }
                    )
                }.build(modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp()))
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun third() {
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
                Text("次次要按钮", fontSize = 20.sp)
                GridBuild().push {
                    JBU.Button(
                        text = "Default",
                        style = BtnStyle {
                            it.level = BtnEnums.Level.three
                        },
                        onClickSync = {
                            modal.addMessage("点击了Default 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Primary",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                            it.level = BtnEnums.Level.three
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Info",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                            it.level = BtnEnums.Level.three
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Success",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                            it.level = BtnEnums.Level.three
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Warning",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                            it.level = BtnEnums.Level.three
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Error",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                            it.level = BtnEnums.Level.three
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Default",
                        style = BtnStyle {
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Default 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Primary",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Info",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Success",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Warning",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Error",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Default 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning 次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                            it.level = BtnEnums.Level.three
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error 次次要按钮!")
                        }
                    )
                }.build(modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp()))
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun fourth() {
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
                Text("次次次要按钮", fontSize = 20.sp)
                GridBuild().push {
                    JBU.Button(
                        text = "Default",
                        style = BtnStyle {
                            it.level = BtnEnums.Level.four
                        },
                        onClickSync = {
                            modal.addMessage("点击了Default 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Primary",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                            it.level = BtnEnums.Level.four
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Info",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                            it.level = BtnEnums.Level.four
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Success",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                            it.level = BtnEnums.Level.four
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Warning",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                            it.level = BtnEnums.Level.four
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Error",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                            it.level = BtnEnums.Level.four
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Default",
                        style = BtnStyle {
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Default 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Primary",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Info",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Success",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Warning",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Error",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Default 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning 次次次要按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        icon = IconStyle {
                            it.imageVector = Icons.Outlined.Star
                        },
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                            it.level = BtnEnums.Level.four
                            it.shape = BtnEnums.Shape.round
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error 次次次要按钮!")
                        }
                    )
                }.build(modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp()))
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun ghost() {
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
                Text("透明背景", fontSize = 20.sp)
                Text(
                    "Ghost 按钮有透明的背景。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.Button(
                        text = "Default",
                        style = BtnStyle {
                            it.level=BtnEnums.Level.ghost
                        },
                        onClickSync = {
                            modal.addMessage("点击了Default ghost按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Primary",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.primary
                            it.level=BtnEnums.Level.ghost
                        },
                        onClickSync = {
                            modal.addMessage("点击了Primary ghost按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Info",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.info
                            it.level=BtnEnums.Level.ghost
                        },
                        onClickSync = {
                            modal.addMessage("点击了Info ghost按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Success",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.success
                            it.level=BtnEnums.Level.ghost
                        },
                        onClickSync = {
                            modal.addMessage("点击了Success ghost按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "Warning",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.warning
                            it.level=BtnEnums.Level.ghost
                        },
                        onClickSync = {
                            modal.addMessage("点击了Warning ghost按钮!")
                        }
                    )
                }.push {

                    JBU.Button(
                        text = "Error",
                        style = BtnStyle {
                            it.type = BtnEnums.Type.error
                            it.level=BtnEnums.Level.ghost
                        },
                        onClickSync = {
                            modal.addMessage("点击了Error ghost按钮!")
                        }
                    )
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun size() {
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
                Text("尺寸", fontSize = 20.sp)
                Text(
                    "有 tiny、small、medium 和 large 尺寸。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.Button(
                        text = "小小",
                        style = BtnStyle {
                            it.level=BtnEnums.Level.three
                            it.size= BtnEnums.Size.tiny
                        },
                        onClickSync = {
                            modal.addMessage("点击了小小尺寸按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "小",
                        style = BtnStyle {
                            it.level=BtnEnums.Level.three
                            it.size= BtnEnums.Size.small
                        },
                        onClickSync = {
                            modal.addMessage("点击了小尺寸按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "不小",
                        style = BtnStyle {
                            it.level=BtnEnums.Level.three
                            it.size= BtnEnums.Size.medium
                        },
                        onClickSync = {
                            modal.addMessage("点击了不小尺寸按钮!")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "不不小",
                        style = BtnStyle {
                            it.level=BtnEnums.Level.three
                            it.size= BtnEnums.Size.large
                        },
                        onClickSync = {
                            modal.addMessage("点击了不不小尺寸按钮!")
                        }
                    )
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun disable(){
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
                Text("禁用", fontSize = 20.sp)
                Text(
                    "按钮可以被禁用。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.Button(
                        text = "不许点",
                        style = BtnStyle {
                            it.level=BtnEnums.Level.ghost
                        },
                        enabled = false,
                        onClickSync = {
                            modal.addMessage("被禁用了!")
                        }
                    )
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun icon(){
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
                Text("图标", fontSize = 20.sp)
                Text(
                    "在按钮上使用图标。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.Button(
                        text = "+100元",
                        icon=IconStyle{
                               it.imageVector=Icons.Filled.AccountCircle
                        },
                        style = BtnStyle {
                            it.level=BtnEnums.Level.two
                        },
                        onClickSync = {
                            modal.addMessage("+100元")
                        }
                    )
                }.push {
                    JBU.Button(
                        text = "+100元",
                        icon=IconStyle{
                            it.imageVector=Icons.Filled.AccountCircle
                            it.tint=Color(32,128,240)
                        },
                        style = BtnStyle {
                            it.level=BtnEnums.Level.two
                        },
                        onClickSync = {
                            modal.addMessage("+100元")
                        }
                    )
                }.build()
            }
        }
    }

}

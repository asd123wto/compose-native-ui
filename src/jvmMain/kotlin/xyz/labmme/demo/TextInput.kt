package xyz.labmme.demo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key.Companion.R
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmme.jbu.api.JBU
import xyz.labmme.jbu.enums.BtnEnums
import xyz.labmme.jbu.enums.InputEnums
import xyz.labmme.jbu.enums.MessageEnums
import xyz.labmme.jbu.module.GridBuild
import xyz.labmme.jbu.module.TextInputBuilder
import xyz.labmme.jbu.style.BtnStyle
import xyz.labmme.jbu.style.IconStyle
import xyz.labmme.jbu.style.InputStyle
import xyz.labmme.jbu.style.MessageStyle
import xyz.labmme.jbu.tool.toDp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2023/1/9 17:36
 */
class TextInput {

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
                        //尺寸
                        size()
                    }.push {
                        //圆角
                        fillet()
                    }.push {
                        //前缀&后缀
                        prefix()
                    }.push {
                        //字数限制
                        limit()
                    }.push {
                        //特定值
                        given()
                    }.push {
                        //验证状态
                        verify()
                    }.push {
                        //禁用
                        disable()
                    }.push {
                        //密码
                        password()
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
                var value by remember { mutableStateOf("") }
                Text("基础用法", fontSize = 20.sp)
                Text(
                    "文本输入的基础用法。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.TextInput(placeholder = "基本的Input", value = value) {
                        value = it
                        println("监听输入框：$it")
                    }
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
                var value by remember { mutableStateOf("") }
                GridBuild().push {
                    JBU.TextInput(placeholder = "小", value = value, style = InputStyle {
                        it.size = InputEnums.Size.small
                    }) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.push {
                    JBU.TextInput(placeholder = "中", value = value, style = InputStyle {
                        it.size = InputEnums.Size.default
                    }) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.push {
                    JBU.TextInput(placeholder = "大", value = value, style = InputStyle {
                        it.size = InputEnums.Size.large
                    }) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun fillet() {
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
                Text("圆角", fontSize = 20.sp)
                Text(
                    "文本输入可以是圆角的。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                var value by remember { mutableStateOf("") }
                GridBuild().push {
                    JBU.TextInput(placeholder = "小", value = value, roundRect = true, style = InputStyle {
                        it.size = InputEnums.Size.small
                    }) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.push {
                    JBU.TextInput(placeholder = "中", value = value, roundRect = true, style = InputStyle {
                        it.size = InputEnums.Size.default
                    }) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.push {
                    JBU.TextInput(placeholder = "大", value = value, roundRect = true, style = InputStyle {
                        it.size = InputEnums.Size.large
                    }) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun prefix() {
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
                Text("前缀 & 后缀", fontSize = 20.sp)
                Text(
                    "在前缀后缀添加内容。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                var value by remember { mutableStateOf("") }
                GridBuild().push {
                    JBU.TextInput(
                        placeholder = "搜索", value = value, fix =
                        TextInputBuilder.AddFix {
                            it.fix = InputEnums.Fix.prefix
                            it.div = {
                                Icon(
                                    Icons.Outlined.Search,
                                    null, Modifier
                                )
                            }
                        }
                    ) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.push {
                    JBU.TextInput(
                        placeholder = "100,000,000", value = value, roundRect = true, fix =
                        TextInputBuilder.AddFix {
                            it.fix = InputEnums.Fix.suffix
                            it.div = {
                                Text("元")
                            }
                        }
                    ) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.push {
                    JBU.TextInput(
                        placeholder = "搜索", value = value, roundRect = true, fix =
                        TextInputBuilder.AddFix {
                            it.fix = InputEnums.Fix.suffix
                            it.div = {
                                Icon(
                                    Icons.Outlined.Search,
                                    null, Modifier
                                )
                            }
                        }
                    ) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun limit() {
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
                var value by remember { mutableStateOf("请输入") }
                Text("字数限制", fontSize = 20.sp)
                Text(
                    "惜字如金。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.TextInput(placeholder = "请输入", showCount = true, maxCount = 20L, value = value) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.push {
                    JBU.TextInput(placeholder = "请输入", showCount = true, value = value) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun given() {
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
                var value1 by remember { mutableStateOf("") }
                Text("只允许输入特定值", fontSize = 20.sp)
                Text(
                    "可以通过style.type修改为num和trim限制输入框的输入格式，默认为text",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.TextInput(placeholder = "只能输入数数字", style = InputStyle {
                        it.type = InputEnums.Type.num
                    }, value = value) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.push {
                    JBU.TextInput(placeholder = "没有前后空格", style = InputStyle {
                        it.type = InputEnums.Type.trim
                    }, value = value1) {
                        value1 = it
                        println("监听输入框：$it")
                    }
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun password() {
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
                Text("密码", fontSize = 20.sp)
                GridBuild().push {
                    JBU.TextInput(placeholder = "密码", passwd = true, value = value) {
                        value = it
                        println("监听输入框：$it")
                    }
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun disable() {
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
                var value by remember { mutableStateOf("哦天呐，它被只读了！") }
                var value1 by remember { mutableStateOf("") }
                var disable by remember { mutableStateOf(false) }
                Text("禁用&只读", fontSize = 20.sp)
                Text(
                    "文本输入可以被禁用或只读。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.TextInput(
                        placeholder = "哦天呐，它被禁用了！",
                        enabled = disable,
                        roundRect = true,
                        value = value1
                    ) { value1 = it }
                }.push {
                    JBU.TextInput(roundRect = true, readOnly = !disable, value = value) {
                        value = it
                    }
                }.push {
                    JBU.Button(text = "开关", style = BtnStyle {
                        it.type = if (disable) BtnEnums.Type.success else BtnEnums.Type.error
                    }) {
                        disable = !disable
                        if (disable)
                            modal.addMessage("可以输入了!", style = MessageStyle {
                                it.type = MessageEnums.Type.success
                            })
                        else
                            modal.addMessage("不能输入了!", style = MessageStyle {
                                it.type = MessageEnums.Type.error
                            })
                    }
                }.build()
            }
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun verify() {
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
                Text("验证状态", fontSize = 20.sp)
                Text(
                    "输入的验证状态可以脱离表单使用。",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 20.toDp(), bottom = 15.toDp())
                )
                GridBuild().push {
                    JBU.TextInput(
                        placeholder = "warning状态",
                        value = value,
                        style = InputStyle {
                            it.status = InputEnums.Status.warning
                        }
                    ) { value = it }
                }.push {
                    JBU.TextInput(
                        placeholder = "error状态",
                        value = value,
                        style = InputStyle {
                            it.status = InputEnums.Status.error
                        }
                    ) { value = it }
                }.build()
            }
        }
    }

}
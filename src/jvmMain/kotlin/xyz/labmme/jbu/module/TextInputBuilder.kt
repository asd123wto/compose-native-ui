package xyz.labmme.jbu.module

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import xyz.labmme.jbu.api.CommonSVG
import xyz.labmme.jbu.enums.InputEnums
import xyz.labmme.jbu.style.InputStyle
import xyz.labmme.jbu.tool.toDp

/**
 * @description: 输入框
 * @author: liutianyu
 * @date: 2022/7/8 16:28
 */
class TextInputBuilder {

    class AddFix() {
        var fix: InputEnums.Fix = InputEnums.Fix.suffix
        var div: (@Composable () -> Unit)? = null

        constructor(init: (AddFix) -> Unit) : this() {
            init(this)
        }
    }


    @OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
    @Composable
    fun build(
        value: String,
        placeholder: String,
        modifier: Modifier,
        style: InputStyle,
        passwd: Boolean,
        roundRect: Boolean,
        showCount: Boolean,
        maxCount: Long,
        enabled: Boolean,
        readOnly: Boolean,
        fix: AddFix,
        onValueChange: (String) -> Unit
    ) {
        var textValue by remember { mutableStateOf(value) }
        textValue = value
        var lineColor by remember { mutableStateOf(style.status.color()) }
        val radius by remember { mutableStateOf(if (roundRect) style.size.heightIn() else 3f) }
        var boxHeight_b by remember { mutableStateOf(0f) }
        var boxWidth_b by remember { mutableStateOf(0f) }
        var fixWidth by remember { mutableStateOf(0f) }
        var countWidth by remember { mutableStateOf(0f) }
        var width by remember { mutableStateOf(0f) }
        var lineShow by remember { mutableStateOf(false) }
        var cleanBtnShow by remember { mutableStateOf(false) }
        var passBtnWidth by remember { mutableStateOf(0f) }
        var passShow by remember { mutableStateOf(false) }


        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(4.dp)
                .height(style.size.heightIn().dp)
                .border(
                    border = BorderStroke(
                        width = 1f.dp,
                        color = lineColor,
                    ),
                    shape = RoundedCornerShape(radius),
                )
                .drawBehind {
                    makeLine(this, lineColor, radius, boxHeight_b, boxWidth_b, lineShow)
                }
                .onSizeChanged {
                    boxHeight_b = it.height.toFloat()
                    boxWidth_b = it.width.toFloat()
                }
                .onPointerEvent(PointerEventType.Enter) {
                    lineColor = style.status.focusedColor()
                    cleanBtnShow = true
                }
                .onPointerEvent(PointerEventType.Exit) {
                    if (!lineShow)
                        lineColor = style.status.color()
                    if (textValue.isEmpty() || !lineShow)
                        cleanBtnShow = false
                }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        style.size.paddingSizeBE(),
                        style.size.paddingSizeTB(),
                        style.size.paddingSizeBE(),
                        style.size.paddingSizeTB()
                    )
                    .onSizeChanged {
                        width = it.width.toFloat()
                    }
            ) {
                var cacheValue by remember { mutableStateOf("") }
                if (fix.fix == InputEnums.Fix.prefix && fix.div != null) {
                    Box(
                        modifier = Modifier.size(16f.dp)
                            .onSizeChanged {
                                fixWidth = it.width.toFloat()
                            }
                    ) {
                        fix.div!!()
                    }
                }

                BasicTextField(
                    value = textValue,
                    onValueChange = {
                        textValue = it
                        if (style.type == InputEnums.Type.num) {
                            if (Regex("^-?\\d+(\\.\\d+)?$").matches(it) || Regex("^-?\\d+(\\.)?$").matches(it) || it.isBlank() || it == "-") {
                                cacheValue = it
                            }
                            textValue = cacheValue.trim()
                        }
                        if (style.type == InputEnums.Type.trim) {
                            textValue += "_"
                            textValue = it.trim()
                        }
                        if (maxCount > 0) {
                            if (textValue.length <= maxCount) {
                                cacheValue = textValue
                            }
                            textValue = cacheValue
                        }
                        onValueChange(textValue)
                    },
                    textStyle = TextStyle(
                        fontSize = style.size.fontSize(),
                        color = if (enabled) Color.Unspecified else Color(213, 209, 219)
                    ),
                    modifier = Modifier
                        .fillMaxHeight()
                        .width((width - 20 - countWidth - passBtnWidth - fixWidth).toDp())
                        .padding(start = 4.dp, end = 4.dp)
                        .focusable()
                        .onFocusChanged {
                            when {
                                // 我被聚焦了
                                it.isFocused -> {
                                    lineColor = style.status.focusedColor()
                                    lineShow = true
                                }
                                // 是否处于捕获状态
                                !it.isCaptured -> {
                                    lineColor = style.status.color()
                                    lineShow = false
                                    cleanBtnShow = false
                                }
                            }
                        },
                    enabled = enabled,
                    readOnly = readOnly,
                    visualTransformation = if (passwd && !passShow) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions.Default,
                    keyboardActions = KeyboardActions(),
                    singleLine = true,
                    maxLines = Int.MAX_VALUE,
                    interactionSource = remember { MutableInteractionSource() },
                    cursorBrush = SolidColor(lineColor),
                    decorationBox = { innerTextField ->
                        innerTextField()
                        if (textValue.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(style.size.heightIn().dp)
                                    .padding(start = 2f.dp), contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    placeholder, fontSize = 14f.sp,
                                    modifier = Modifier
                                        .fillMaxSize(),
                                    style = TextStyle(
                                        color = Color(206, 194, 206),
                                        fontSize = 14f.sp,
                                    ),
                                )
                            }
                        }
                    },
                )
                cleanBtn((lineShow || cleanBtnShow) && textValue.isNotEmpty() && enabled && !readOnly) {
                    textValue = ""
                    onValueChange("")
                }
                if (fix.fix == InputEnums.Fix.suffix && fix.div != null) {
                    Box(
                        modifier = Modifier.size(16f.dp)
                            .onSizeChanged {
                                fixWidth = it.width.toFloat()
                            }
                    ) {
                        fix.div!!()
                    }
                }
                if (passwd) {
                    var enter by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .size(18f.dp)
                            .onSizeChanged {
                                passBtnWidth = it.width.toFloat()
                            }
                            .onPointerEvent(PointerEventType.Enter) {
                                enter = true
                            }
                            .onPointerEvent(PointerEventType.Exit) {
                                enter = false
                            }
                            .mouseClickable(
                                onClick = {
                                    passShow = !passShow
                                },
                            )
                    ) {
                        if (passShow) {
                            if (enter)
                                Image(
                                    painter = painterResource(CommonSVG.eye_show_deep),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            else
                                Image(
                                    painter = painterResource(CommonSVG.eye_show),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                        } else {
                            if (enter)
                                Image(
                                    painter = painterResource(CommonSVG.eye_hide_deep),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            else
                                Image(
                                    painter = painterResource(CommonSVG.eye_hide),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                        }
                    }
                }
                if (showCount)
                    showCount(textValue.length, maxCount) {
                        countWidth = it
                    }
            }
        }
    }

    private fun makeLine(
        draw: DrawScope,
        color: Color,
        radius: Float,
        height: Float,
        width: Float,
        lineShow: Boolean
    ) {
        draw.drawRoundRect(
            color = color,
            topLeft = Offset(-1f, -1f),
            size = Size(width + 2, height + 2),
            cornerRadius = CornerRadius(radius),
            alpha = if (lineShow) 1f else 0f,
            style = Stroke(
                width = 1f
            )
        )
    }

    @OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
    @Composable
    private fun cleanBtn(show: Boolean, back: () -> Unit) {
        var bc by remember { mutableStateOf(Color(194, 194, 194)) }
        Box(
            modifier = Modifier
                .size(16f.toDp())
        ) {
            if (show)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            color = bc,
                            shape = RoundedCornerShape(16f),
                        )
                        .onPointerEvent(PointerEventType.Enter) {
                            bc = Color(146, 146, 146)
                        }
                        .onPointerEvent(PointerEventType.Exit) {
                            bc = Color(194, 194, 194)
                        }
                        .mouseClickable(
                            onClick = {
                                back()
                            },
                        )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "X",
                            //`颜色`、
                            color = Color.White,
                            //`字体大小`
                            fontSize = 8f.sp,
                            fontFamily = FontFamily.Default,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
        }
    }

    @Composable
    private fun showCount(valueLong: Int, max: Long = 0, changeWidth: (width: Float) -> Unit) {
        Text(
            text = if (max == 0L) valueLong.toString() else "$valueLong / $max",
            color = Color(127, 130, 138),
            fontSize = 0.85f.em,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(start = 3f.toDp())
                .onSizeChanged {
                    changeWidth(it.width.toFloat() + 3)
                }
        )
    }

}
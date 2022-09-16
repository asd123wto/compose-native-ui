package xyz.labmme.jbu.module

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import kotlinx.coroutines.*
import xyz.labmme.jbu.style.BtnStyle
import xyz.labmme.jbu.enums.BtnEnums
import xyz.labmme.jbu.style.IconStyle
import xyz.labmme.jbu.tool.toDp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/5 17:24
 */

class ButtonBuilder {

    data class States(

        var width: MutableState<Float>,

        var height: MutableState<Float>,

        var borderColor: MutableState<Color>,

        var color: MutableState<Color>,

        var fontColor: MutableState<Color>,

        )

    @OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class, DelicateCoroutinesApi::class)
    @Composable
    fun build(
        style: BtnStyle,
        text: String?,
        icon: IconStyle,
        enabled: Boolean,
        modifier: Modifier,
        onClickSync: (suspend () -> Unit)?,
        onClick: (suspend () -> Unit)?,
    ) {
        val states = States(
            color = remember { mutableStateOf(style.color ?: style.type.color(style.level)) },
            borderColor = remember { mutableStateOf(style.type.borderColor(style.level)) },
            fontColor = remember { mutableStateOf(style.fontColor ?: style.type.fontColor(style.level)) },
            width = remember { mutableStateOf(0f) },
            height = remember { mutableStateOf(0f) },
        )
        val focusRequester = remember { FocusRequester() }
        val infiniteTransition = rememberInfiniteTransition()
        var lineA = derivedStateOf { 0f }
        var lineB = derivedStateOf { 0f }
        var enabledState by remember { mutableStateOf(enabled) }
        var syncState by remember { mutableStateOf(false) }
        val rc by remember {
            mutableStateOf(
                if (style.type == BtnEnums.Type.default || style.level == BtnEnums.Level.ghost)
                    states.borderColor.value
                else states.color.value
            )
        }

        var lma by remember { mutableStateOf(0f) }
        val anc by animateColorAsState(rc)
        var ma by remember { mutableStateOf(0f) }
        val anma by animateFloatAsState(ma)
        var ra by remember { mutableStateOf(0.8f) }
        val ana by animateFloatAsState(ra)
        var rw by remember { mutableStateOf(0f) }
        val anw by animateFloatAsState(rw)
        var sw by remember { mutableStateOf(1f) }
        val ans by animateFloatAsState(sw)
        if (syncState) {
            lma = 1f

            lineA = infiniteTransition.animateFloat(
                initialValue = 0F,
                targetValue = 360F,
                animationSpec = infiniteRepeatable(
                    animation = tween(400, easing = LinearEasing)
                )
            )
            lineB = infiniteTransition.animateFloat(
                initialValue = 360F,
                targetValue = -360F,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = LinearEasing)
                )
            )
        } else {
            lma = 0f
        }
        if (enabledState) {
            ma = 0f
        } else {
            ma = 0.2f
        }
        if (anw == 3f) {
            rw = 0f
            sw = 0f
        }
        if (anw == 0f)
            ra = 0.8f
        val shapeR = style.shape.rcs(style.size)
        Box(
            modifier = modifier.padding(3.dp)
                .focusRequester(focusRequester)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(style.size.heightIn())
                    .background(
                        color = states.color.value,
                        shape = RoundedCornerShape(shapeR),
                    )
                    .border(
                        border = style.border ?: BorderStroke(
                            width = style.type.borderWidth(style.level),
                            color = states.borderColor.value,
                        ),
                        shape = RoundedCornerShape(shapeR),
                    )
                    .onPointerEvent(PointerEventType.Enter) {
                        if (enabledState)
                            style.color ?: run {
                                when (style.type) {
                                    BtnEnums.Type.default -> {
                                        if (style.level == BtnEnums.Level.one) {
                                            states.borderColor.value = style.type.hoverColor(style.level)
                                            states.fontColor.value = style.type.hoverColor(style.level)
                                        }
                                    }

                                    else -> {
                                        states.color.value = style.type.hoverColor(style.level)
                                    }
                                }
                            }
                    }
                    .onPointerEvent(PointerEventType.Exit) {
                        if (enabledState)
                            style.color ?: run {
                                when (style.type) {
                                    BtnEnums.Type.default -> {
                                        if (style.level == BtnEnums.Level.one) {
                                            states.borderColor.value = style.type.borderColor(style.level)
                                            states.fontColor.value = style.type.fontColor(style.level)
                                        }
                                    }

                                    else -> {
                                        states.color.value = style.type.color(style.level)
                                    }
                                }
                            }
                    }
                    .onPointerEvent(PointerEventType.Release) {
                        if (enabledState) {
                            ma = 0f
                            GlobalScope.launch(Dispatchers.Main) {
                                delay(100)
                                sw = 2f
                                rw = 3f
                                ra = 0.1f
                                sw = 1f
                            }
                        }
                    }
                    .onPointerEvent(PointerEventType.Press) {
                        if (enabledState) {
                            ma = 0.4f
                            GlobalScope.launch(Dispatchers.Main) {
                                sw = 4f
                                ra = 0.4f
                                rw = 1.5f
                            }
                        }
                    }
                    .mouseClickable(
                        enabledState,
                        onClick = {
                            focusRequester.requestFocus()
                            //优先同步方法
                            if (onClickSync != null) {
                                GlobalScope.launch(Dispatchers.Main) {
                                    enabledState = false
                                    syncState = true
                                    onClickSync()
                                    syncState = false
                                    enabledState = true
                                }
                            } else if (onClick != null) {
                                GlobalScope.launch(Dispatchers.Main) {
                                    onClick()
                                }
                            }
                        },
                    ).onSizeChanged {
                        states.width.value = it.width.toFloat()
                        states.height.value = it.height.toFloat()
                    }
                    .drawWithContent {
                        animateC(this, shapeR.value, states.height.value, states.width.value, anc, ana, anw, ans)
                        drawContent()
                        animateMaskC(this, shapeR.value, states.height.value, states.width.value, anma)
                        this.drawArc( // 画圆
                            size = Size(14f, 14f),
                            color = if (states.color.value == Color.White) Color(78, 166, 93) else Color.White,
//                            color = Color(78, 166, 93),
                            startAngle = lineA.value,
                            sweepAngle = lineB.value,
                            useCenter = false,
                            alpha = lma,
                            style = Stroke(
                                width = 2f
                            ),
                            topLeft = Offset((states.width.value / 2) - 7, (states.height.value / 2) - 7)
                        )
                    },
            ) {
                Row(
                    modifier = Modifier
                        .padding(style.size.padding(), 2.toDp(), style.size.padding(), 2.toDp()),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
//                    if (enabledState) {
                    icon.imageVector?.let {
                        Icon(
                            it,
                            contentDescription = icon.contentDescription,
                            tint = icon.tint ?: states.fontColor.value,
                            modifier = icon.modifier.size(style.size.iconSize())
                        )
                    }
                    text?.let {
                        Text(
                            text = text,
                            //`颜色`、
                            color = states.fontColor.value,
                            //`字体大小`
                            fontSize = style.size.fontSize(),
                            fontFamily = FontFamily.Default,
                            //字体水平间隔
                            letterSpacing = 0.1.em,
                            textAlign = TextAlign.Center,
                        )
                    }
//                    } else {
//                        Image(
//                            painter = painterResource(CommonSVG.disabled),
//                            contentDescription = null,
//                            modifier = Modifier
//                                .size(style.size.iconSize())
//                        )
//                    }
                }
            }
        }
    }

    private fun animateC(
        draw: DrawScope,
        radius: Float,
        height: Float,
        width: Float,
        color: Color,
        alpha: Float,
        rw: Float,
        sw: Float,
    ) {
        draw.drawRoundRect(
            color = color,
            topLeft = Offset(-rw, -rw),
            size = Size(width + (rw * 2), height + (rw * 2)),
            cornerRadius = CornerRadius(radius),
            alpha = alpha,
            style = Stroke(
                width = sw
            )
        )
    }

    private fun animateMaskC(
        draw: DrawScope,
        radius: Float,
        height: Float,
        width: Float,
        alpha: Float
    ) {
        draw.drawRoundRect(
            color = Color.Gray,
            topLeft = Offset(0f, 0f),
            size = Size(width, height),
            cornerRadius = CornerRadius(radius),
            alpha = alpha,
        )
    }
}



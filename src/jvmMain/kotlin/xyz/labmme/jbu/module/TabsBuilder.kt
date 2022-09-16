package xyz.labmme.jbu.module

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmme.jbu.enums.TabsEnums
import xyz.labmme.jbu.pojo.TabsData
import xyz.labmme.jbu.style.TabStyle

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/26 14:58
 */
class TabsBuilder {

    @OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
    @Composable
    fun build(
        data: MutableList<TabsData>,
        style: TabStyle,
        modifier: Modifier,
        onIndexCheck: ((Int) -> Unit)?
    ) {
        var checkIndex by remember { mutableStateOf(0) }
        val gap = 25f
        if (data.size > 0) {
            var pHeight by remember { mutableStateOf(0) }
            var pWidth by remember { mutableStateOf(0) }
            Column(
                modifier = modifier
                    .onSizeChanged {
                        pHeight = it.height
                        pWidth = it.width
                    }
            ) {
                var textHeight by remember { mutableStateOf(0) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((textHeight + 20).dp)
//                .background(color = Color(180, 180, 180))
//                .padding(10.dp)
//                        .border(
//                            border = BorderStroke(
//                                width = 1f.dp,
//                                color = Color.Yellow,
//                            ),
//                        )

                ) {
                    val focusRequester = remember { FocusRequester() }
                    val stateHorizontal = rememberScrollState(0)
                    var bx by remember { mutableStateOf(0) }
                    var ex by remember { mutableStateOf(0) }
                    var readyAlpha by remember { mutableStateOf(0f) }
                    var readyIndex by remember { mutableStateOf(0) }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .focusRequester(focusRequester)
                            .horizontalScroll(stateHorizontal)
//                            .border(
//                                border = BorderStroke(
//                                    width = 1f.dp,
//                                    color = Color.Red,
//                                ),
//                            )
                            .onSizeChanged {
                                ex = it.width
                            }
                            .onPointerEvent(PointerEventType.Exit) {
                                readyAlpha = 0f
                                readyIndex = checkIndex
                            }
                    ) {
                        val offsetMap = HashMap<Int, HashMap<String, Float>>()
                        Row {
                            data.forEachIndexed { index, data ->
                                var textWidth by remember { mutableStateOf(0) }
                                if (index == 0) {
                                    offsetMap[index] = HashMap<String, Float>().apply {
                                        this["b"] = 0f
                                        this["e"] = textWidth.toFloat()
                                    }
                                } else {
                                    val last = offsetMap[index - 1]
                                    offsetMap[index] = HashMap<String, Float>().apply {
                                        this["b"] = last!!["e"]!! + gap
                                        this["e"] = this["b"]!! + textWidth.toFloat()
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .padding(top = 5f.dp, end = gap.dp, bottom = 8f.dp)
                                        .onSizeChanged {
                                            textHeight = it.height
                                            textWidth = it.width
                                        }
                                        .onPointerEvent(PointerEventType.Enter) {
                                            if (style.trigger == TabsEnums.Trigger.hover) {
                                                focusRequester.requestFocus()
                                                checkIndex = index
                                                onIndexCheck?.let { it(index) }
                                            } else {
                                                readyIndex = index
                                                readyAlpha = 1f
                                            }
                                        }
                                        .mouseClickable {
                                            focusRequester.requestFocus()
                                            checkIndex = index
                                            onIndexCheck?.let { it(index) }
                                        }
                                ) {
                                    Text(
                                        text = data.title.value,
                                        fontSize = 18f.sp,
                                        color = if (checkIndex == index) Color(24, 160, 88) else Color.Black
                                    )
                                }
                                if (data.checked.value) {
                                    checkIndex = index
                                    data.checked.value = false
                                }
//                        if (item < 30) {
//                            Spacer(modifier = Modifier.height(5.dp))
//                        }

                            }
                        }
                        val lxb by animateFloatAsState(
                            offsetMap[checkIndex]?.get("b")!!,
                            animationSpec = repeatable(
                                1,
                                animation = tween(200)
                            )
                        )
                        val lxe by animateFloatAsState(
                            offsetMap[checkIndex]?.get("e")!!,
                            animationSpec = repeatable(
                                1,
                                animation = tween(200)
                            )
                        )
                        val wxb by animateFloatAsState(
                            offsetMap[readyIndex]?.get("b")!!,
                            animationSpec = repeatable(
                                1,
                                animation = tween(200)
                            )
                        )
                        val wxe by animateFloatAsState(
                            offsetMap[readyIndex]?.get("e")!!,
                            animationSpec = repeatable(
                                1,
                                animation = tween(200)
                            )
                        )
                        Canvas(modifier = Modifier.fillMaxWidth()) {
                            this.drawLine(
                                // 画圆
                                color = style.stripColor,
                                start = Offset(bx.toFloat(), textHeight + 10f),
                                end = Offset(ex.toFloat(), textHeight + 10f),
                            )
                        }
                        //预选
                        Canvas(modifier = Modifier.fillMaxWidth()) {
                            this.drawLine(
                                // 画圆
                                alpha = readyAlpha,
                                strokeWidth = 2f,
                                color = style.readyColor,
                                start = Offset(wxb, textHeight + 10f),
                                end = Offset(wxe, textHeight + 10f),
                            )
                        }
                        //选中
                        Canvas(modifier = Modifier.fillMaxWidth()) {
                            this.drawLine(
                                // 画圆
                                strokeWidth = 2f,
                                color = style.checkedColor,
                                start = Offset(lxb, textHeight + 10f),
                                end = Offset(lxe, textHeight + 10f),
                            )
                        }
                    }
                    HorizontalScrollbar(
                        modifier = Modifier.align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(end = 12.dp),
                        adapter = rememberScrollbarAdapter(stateHorizontal)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((pHeight - (textHeight + 20)).dp)
//                        .border(
//                            border = BorderStroke(
//                                width = 1f.dp,
//                                color = Color.Red,
//                            ),
//                        )
                ) {

                    data.forEachIndexed() { i, t ->
                        val rm by animateFloatAsState(
                            if (i < checkIndex)
                                -pWidth.toFloat()
                            else if (i > checkIndex)
                                pWidth.toFloat()
                            else
                                0f,
                            animationSpec = repeatable(
                                1,
                                animation = tween(200)
                            )
                        )
                        val apa by animateFloatAsState(
                            if (i == checkIndex)
                                1f
                            else
                                0f,
                            animationSpec = repeatable(
                                1,
                                animation = tween(600)
                            )
                        )

                        Box(
                            modifier = Modifier
                                .offset(x = rm.dp)
                                .alpha(apa)
                                .fillMaxHeight()
                        ) {
                            if (i == checkIndex)
                                t.content.value()
                        }
                    }
                }
            }
        }
    }
}
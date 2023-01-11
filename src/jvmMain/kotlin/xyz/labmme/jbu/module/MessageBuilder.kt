package xyz.labmme.jbu.module

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import xyz.labmme.jbu.style.MessageStyle

/**
 * 消息
 */
class MessageBuilder(
    private val lable: String?,
    private val msg: String,
    private val style: MessageStyle,
) {

    @OptIn(DelicateCoroutinesApi::class)
    @Composable
    fun build(done: () -> Unit) {
        var run by remember { mutableStateOf(true) }
        var y by remember { mutableStateOf(-70f) }
        val yA by animateFloatAsState(y)
        var alpha by remember { mutableStateOf(0f) }
        val alphaA by animateFloatAsState(alpha)
        if (run) {
            GlobalScope.launch(Dispatchers.Main) {
                delay(200)
                y = 0f
                alpha = 1f
                delay(if (style.time < 0) 1800000 else style.time)
                y = -20f
                alpha = 0.1f
                delay(200)
                run = false
                done()
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (lable == null) 45f.dp else 70f.dp)
                    .padding(top = 5f.dp)
                    .alpha(alphaA)
                    .offset(y = yA.dp)
                    .border(
                        border = BorderStroke(
                            width = 1f.dp,
                            color = Color(219, 219, 219),
                        ),
                    ),
                elevation = 20f.dp
            ) {
                Column(
                    modifier = Modifier
                        .padding(start = 10f.dp, end = 10f.dp)
                ) {
                    lable?.let {
                        Row {
                            Box(
                                modifier = Modifier
                                    .padding(top = 10.dp)
                            ) {
                                style.type.getIcon()
                            }
                            Text(
                                text = it,
                                fontWeight = FontWeight.W600,
                                fontSize = 16f.sp,
                                modifier = Modifier
                                    .padding(start = 10.dp, top = 10.dp, end = 10.dp)
                            )
                        }
                    }
                    Row {
                        if (lable == null) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 10.dp, bottom = 10.dp)
                            ) {
                                style.type.getIcon()
                            }
                        }
                        Text(
                            text = msg,
                            fontSize = 14f.sp,
                            modifier = Modifier
                                .padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
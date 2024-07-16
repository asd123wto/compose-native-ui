package xyz.labmme.jbu.api

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/12 15:39
 */
object JBI {

    @Composable
    fun info(size: Float = 20f) {
        universal(size, Color(32, 128, 240), text = "i")
    }

    @Composable
    fun success(size: Float = 20f) {
        universal(size, Color(24, 160, 88), text = "✓")
    }

    @Composable
    fun warning(size: Float = 20f) {
        universal(size, Color(240, 160, 32), text = "!")
    }

    @Composable
    fun error(size: Float = 20f) {
        universal(size, Color(208, 48, 80), text = "X")
    }

    @Composable
    fun universal(
        size: Float,
        color: Color,
        fontColor: Color = Color.White,
        text: String,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size.dp)
                .background(
                    color = color,
                    shape = RoundedCornerShape(size),
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = text,
                    //`颜色`、
                    color = fontColor,
                    //`字体大小`
                    fontSize = (size * 0.7).sp,
                    fontFamily = FontFamily.Default,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.W600
                )
            }
        }
    }

}
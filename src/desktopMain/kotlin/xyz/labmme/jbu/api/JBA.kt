package xyz.labmme.jbu.api

import androidx.compose.foundation.layout.size
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/8 16:34
 */
class JBA {
    @Composable
    fun loadingImg(
        size: Dp = 16f.dp,
        ringWidth: Float = 3f,
        color: Color = Color(78, 166, 93)
    ) = CircularProgressIndicator(
        color = color,
        strokeWidth = ringWidth.dp,
        modifier = Modifier.size(size)
    )

}
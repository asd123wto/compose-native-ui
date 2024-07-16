package xyz.labmme.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/9/16 14:28
 */
class Home {

    @Composable
    fun show() {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Compose by Desktop UI Modules",
                fontSize = 30.sp,
            )
        }
    }

}
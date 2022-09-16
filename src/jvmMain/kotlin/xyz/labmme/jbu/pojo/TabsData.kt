package xyz.labmme.jbu.pojo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/9/7 15:47
 */
class TabsData(
    title: String,
    checked: Boolean = false,
    content: (@Composable () -> Unit),
) {
    var title: MutableState<String> = mutableStateOf(title)
    var checked: MutableState<Boolean> = mutableStateOf(checked)
    val content: MutableState<(@Composable () -> Unit)> = mutableStateOf(content)
}

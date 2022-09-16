package xyz.labmme.jbu.tool

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/6 10:13
 */
@Composable
fun density():Float = LocalDensity.current.density

@Composable
fun Int.toDp(): Dp = (this / density()).dp

@Composable
fun Double.toDp(): Dp = (this / density()).dp

@Composable
fun Float.toDp(): Dp = (this / density()).dp

@Composable
fun Int.toSp(): TextUnit = (this / density()).sp

@Composable
fun Double.toSp(): TextUnit = (this / density()).sp

@Composable
fun Float.toSp(): TextUnit = (this / density()).sp
package xyz.labmme.jbu.module

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp

/**
 * @description:
 * @author: liutianyu
 * @date: 2022/7/11 16:44
 */
@Deprecated("使用画板做的加载动画，若一直显示有可能影响性能所以放弃此组件")
class LoadingAnimation {

    @Composable
    fun build(size: Dp, ringWidth: Float, color: Color) {
        val infiniteTransition = rememberInfiniteTransition()
        val angle by infiniteTransition.animateFloat(
            initialValue = 0F,
            targetValue = 360F,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing)
            )
        )

        val lineA by infiniteTransition.animateFloat(
            initialValue = 0F,
            targetValue = 360F,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing)
            )
        )
        val lineB by infiniteTransition.animateFloat(
            initialValue = 360F,
            targetValue = -360F,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing)
            )
        )
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size)
                .graphicsLayer {
                    rotationZ = angle
                }
            ) {
                this.drawArc( // 画圆
                    color = color,
                    startAngle = lineA,
                    sweepAngle = lineB,
                    useCenter = false,
                    style = Stroke(
                        width = ringWidth
                    )
                )
            }
        }
    }

//    fun draw(draw: ContentDrawScope, offset: Offset, size: Dp, ringWidth: Float, color: Color) {
//        val infiniteTransition = rememberInfiniteTransition()
//        val angle by infiniteTransition.animateFloat(
//            initialValue = 0F,
//            targetValue = 360F,
//            animationSpec = infiniteRepeatable(
//                animation = tween(1500, easing = LinearEasing)
//            )
//        )
//
//        val lineA by infiniteTransition.animateFloat(
//            initialValue = 0F,
//            targetValue = 360F,
//            animationSpec = infiniteRepeatable(
//                animation = tween(1000, easing = LinearEasing)
//            )
//        )
//        val lineB by infiniteTransition.animateFloat(
//            initialValue = 360F,
//            targetValue = -360F,
//            animationSpec = infiniteRepeatable(
//                animation = tween(2000, easing = LinearEasing)
//            )
//        )
//        draw.drawArc( // 画圆
//            color = color,
//            startAngle = lineA,
//            sweepAngle = lineB,
//            useCenter = false,
//            style = Stroke(
//                width = ringWidth
//            ),
//            topLeft = offset
//        )
//    }

}
package xyz.labmme.jbu.enums


import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/5 17:27
 */
class InputEnums {

    enum class Size {
        small, default, large;

        fun heightIn(): Float {
            return when (this) {
                small -> 28f
                default -> 34f
                large -> 40f
            }
        }

        fun fontSize(): TextUnit {
            return when (this) {
                small -> 14f.sp
                default -> 15f.sp
                large -> 16f.sp
            }
        }

        fun paddingSizeBE(): Dp {
            return when (this) {
                small -> 10f.dp
                default -> 12f.dp
                large -> 14f.dp
            }
        }

        fun paddingSizeTB(): Dp {
            return when (this) {
                small -> 6f.dp
                default -> 8f.dp
                large -> 10f.dp
            }
        }

        fun iconSize(): Dp {
            return when (this) {
                small -> 22f.dp
                default -> 24.dp
                large -> 26f.dp
            }
        }
    }

    enum class Status {
        ok, warning, error;

        fun color(): Color {
            return when (this) {
                ok -> Color(224, 224, 230)
                warning -> Color(242, 176, 55)
                error -> Color(203, 73, 101)
            }
        }

        fun focusedColor(): Color {
            return when (this) {
                ok -> Color(85, 174, 102)
                warning -> Color(252,176,64)
                error -> Color(222,87,109)
            }
        }
    }

    enum class Type {
        text, num, trim
    }

    enum class Fix {
        prefix, suffix
    }

}
package xyz.labmme.jbu.enums


import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmme.jbu.enums.BtnEnums.Level.*

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/5 17:27
 */
class BtnEnums {

    enum class Size {
        tiny, small, medium, large;

        fun heightIn(): Dp {
            return when (this) {
                tiny -> 22f.dp
                small -> 28f.dp
                medium -> 34f.dp
                large -> 40f.dp
            }
        }

        fun padding(): Dp {
            return when (this) {
                tiny -> 6f.dp
                small -> 8f.dp
                medium -> 14f.dp
                large -> 14f.dp
            }
        }

        fun fontSize(): TextUnit {
            return when (this) {
                tiny -> 12f.sp
                small -> 14f.sp
                medium -> 16f.sp
                large -> 17f.sp
            }
        }

        fun iconSize(): Dp {
            return when (this) {
                tiny -> 16f.dp
                small -> 22f.dp
                medium -> 24.dp
                large -> 26f.dp
            }
        }
    }

    enum class Type {
        default, primary, info, success, warning, error;

        fun color(level: Level): Color {
            return when (level) {
                one -> when (this) {
                    default -> Color(255, 255, 255)
                    primary -> Color(24, 160, 88)
                    info -> Color(32, 128, 240)
                    success -> Color(24, 160, 88)
                    warning -> Color(240, 160, 32)
                    error -> Color(208, 48, 80)
                }
                tow -> when (this) {
                    default -> Color(244, 245, 245)
                    primary -> Color(204, 234, 218)
                    info -> Color(219, 235, 253)
                    success -> Color(204, 234, 218)
                    warning -> Color(253, 240, 219)
                    error -> Color(247, 222, 227)
                }
                three -> Color(244, 245, 245)
                else -> Color.White
            }
        }

        fun lightColor(): Color {
            return when (this) {
                default -> Color(212, 237, 224)
                primary -> Color(212, 237, 224)
                info -> Color(193, 220, 251)
                success -> Color(212, 237, 224)
                warning -> Color(251, 229, 193)
                error -> Color(248, 223, 228)
            }
        }

        fun hoverColor(level: Level): Color {
            return when (level) {
                one -> when (this) {
                    default -> Color(54, 173, 106)
                    primary -> Color(54, 173, 106)
                    info -> Color(64, 152, 252)
                    success -> Color(54, 173, 106)
                    warning -> Color(252, 176, 64)
                    error -> Color(222, 87, 109)
                }
                tow -> when (this) {
                    default -> Color(236, 237, 237)
                    primary -> Color(204, 234, 218)
                    info -> Color(206, 227, 252)
                    success -> Color(204, 234, 218)
                    warning -> Color(252, 234, 206)
                    error -> Color(245, 210, 217)
                }
                else -> Color(236, 237, 237)
            }
        }

        fun fontColor(level: Level): Color {
            return when (level) {
                one -> when (this) {
                    default -> Color(51, 54, 57)
                    else -> Color(255, 255, 255)
                }
                else -> when (this) {
                    default -> Color(51, 54, 57)
                    primary -> Color(24, 160, 88)
                    info -> Color(32, 128, 240)
                    success -> Color(24, 160, 88)
                    warning -> Color(240, 160, 32)
                    error -> Color(208, 48, 80)
                }
            }
        }

        fun borderColor(level: Level): Color {
            return when (level) {
                ghost -> when (this) {
                    default -> Color(224, 224, 230)
                    primary -> Color(24, 160, 88)
                    info -> Color(32, 128, 240)
                    success -> Color(24, 160, 88)
                    warning -> Color(240, 160, 32)
                    error -> Color(208, 48, 80)
                }
                else -> when (this) {
                    default -> Color(51, 55, 57)
                    else -> Color(255, 255, 255)
                }
            }
        }

        fun borderWidth(level: Level): Dp {
            return when (level) {
                ghost -> 0.8f.dp
                else -> when (this) {
                    default -> 0.5f.dp
                    else -> (-1f).dp
                }
            }
        }

    }

    enum class Level { one, tow, three, four, ghost }

    enum class Shape {
        default, round;

        fun rcs(size: Size): Dp {
            return when (this) {
                default -> 8f.dp
                round -> {
                    size.heightIn()
                }
            }
        }
    }

}
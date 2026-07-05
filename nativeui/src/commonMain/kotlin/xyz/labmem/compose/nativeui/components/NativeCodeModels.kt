package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString

/**
 * @author ltty
 */
@Immutable
data class NativeCodeHighlightColors(
    val text: Color,
    val comment: Color,
    val keyword: Color,
    val section: Color,
    val literal: Color,
    val string: Color,
    val builtIn: Color,
    val number: Color,
    val title: Color,
)

fun interface NativeCodeHighlighter {
    fun highlight(
        code: String,
        language: String?,
        colors: NativeCodeHighlightColors,
    ): AnnotatedString?
}

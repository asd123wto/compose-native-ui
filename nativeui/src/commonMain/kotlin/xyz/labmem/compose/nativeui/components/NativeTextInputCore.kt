package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

internal fun TextRange.coerceIn(minimumValue: Int, maximumValue: Int): TextRange {
    return TextRange(
        start = start.coerceIn(minimumValue, maximumValue),
        end = end.coerceIn(minimumValue, maximumValue),
    )
}

internal fun nativeTextFieldValueWithPreservedSelection(
    current: TextFieldValue,
    text: String,
    preferEndWhenCurrentTextDiffers: Boolean = false,
): TextFieldValue {
    val selection = if (preferEndWhenCurrentTextDiffers && current.text != text) {
        TextRange(text.length)
    } else {
        current.selection.coerceIn(0, text.length)
    }
    return TextFieldValue(text = text, selection = selection)
}

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.focusable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.*

/**
 * Lets a keyboard-activated NativeButton notify the nearest click-trigger
 * overlay without replacing the button's own keyboard click behavior.
 */
internal val LocalNativeClickTriggerActivation = staticCompositionLocalOf<(() -> Unit)?> { null }

internal fun nativeClickTriggerActivates(key: Key): Boolean {
    return key == Key.Enter || key == Key.NumPadEnter || key == Key.Spacebar
}

@Composable
internal fun NativeClickTriggerActivationScope(
    onActivate: () -> Unit,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalNativeClickTriggerActivation provides onActivate) {
        content()
    }
}

/**
 * Gives non-button click triggers a keyboard path. Descendant NativeButtons
 * keep ownership of their own focus and use LocalNativeClickTriggerActivation
 * instead, so a key event never toggles the overlay twice.
 */
@Composable
internal fun rememberNativeClickTriggerModifier(
    enabled: Boolean,
    onActivate: () -> Unit,
): Modifier {
    val latestOnActivate by rememberUpdatedState(onActivate)
    var focused by remember { mutableStateOf(false) }
    var pressedKey by remember { mutableStateOf<Key?>(null) }

    return Modifier
        .focusable(enabled = enabled)
        .onFocusChanged { state ->
            focused = state.isFocused
            if (!focused) pressedKey = null
        }
        .onPreviewKeyEvent { event ->
            if (!enabled || !focused || !nativeClickTriggerActivates(event.key)) {
                return@onPreviewKeyEvent false
            }
            when (event.type) {
                KeyEventType.KeyDown -> {
                    pressedKey = event.key
                    true
                }
                KeyEventType.KeyUp -> {
                    val shouldActivate = pressedKey == event.key
                    pressedKey = null
                    if (shouldActivate) latestOnActivate()
                    true
                }
                else -> false
            }
        }
}

package xyz.labmem.nativeui.core

import androidx.compose.runtime.Composable

enum class NativeSize {
    Tiny, Small, Medium, Large
}

enum class NativeCardSize {
    Small, Medium, Large, Huge
}

enum class NativeStatus {
    Default, Success, Warning, Error
}

data class NativeFieldSlots(
    val prefix: (@Composable () -> Unit)? = null,
    val suffix: (@Composable () -> Unit)? = null,
    val clearIcon: (@Composable () -> Unit)? = null,
    val clearIconPlaceholder: (@Composable () -> Unit)? = null,
)

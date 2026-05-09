package xyz.labmem.nativeui.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay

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

@Stable
data class NativeDeferredCommit<T>(
    /**
     * Local presentation value. Bind controls that need to animate immediately to this value.
     */
    val visualValue: T,
    /**
     * True while [visualValue] differs from the externally committed value and is waiting for commit.
     */
    val isCommitPending: Boolean,
    /**
     * Updates [visualValue] immediately and schedules [onCommit] after the configured delay.
     */
    val requestCommit: (T) -> Unit,
    /**
     * Drops the pending value and restores [visualValue] from the externally committed value.
     */
    val cancelPendingCommit: () -> Unit,
)

private data class NativeDeferredCommitPending<T>(val value: T)

/**
 * Keeps a local visual value responsive while delaying an expensive external commit.
 *
 * This helper is intended for interactions like switching a global NativeConfigProvider theme after
 * the triggering control finishes its own motion. It does not change Compose render priority; it only
 * separates immediate local state from delayed side effects.
 */
@Composable
fun <T> rememberNativeDeferredCommit(
    committedValue: T,
    delayMillis: Int,
    enabled: Boolean = true,
    onCommit: (T) -> Unit,
): NativeDeferredCommit<T> {
    val latestOnCommit by rememberUpdatedState(onCommit)
    var visualValue by remember { mutableStateOf(committedValue) }
    var pending by remember { mutableStateOf<NativeDeferredCommitPending<T>?>(null) }

    LaunchedEffect(committedValue, pending, enabled) {
        if (pending == null || !enabled) {
            visualValue = committedValue
        }
    }

    LaunchedEffect(pending, delayMillis, enabled) {
        val pendingValue = pending?.value ?: return@LaunchedEffect
        if (!enabled) {
            pending = null
            latestOnCommit(pendingValue)
            return@LaunchedEffect
        }

        withFrameNanos { }
        delay(delayMillis.coerceAtLeast(0).toLong())
        latestOnCommit(pendingValue)
        pending = null
    }

    return NativeDeferredCommit(
        visualValue = visualValue,
        isCommitPending = pending != null,
        requestCommit = { value ->
            visualValue = value
            if (!enabled) {
                pending = null
                latestOnCommit(value)
            } else if (value == committedValue) {
                pending = null
            } else {
                pending = NativeDeferredCommitPending(value)
            }
        },
        cancelPendingCommit = {
            pending = null
            visualValue = committedValue
        },
    )
}

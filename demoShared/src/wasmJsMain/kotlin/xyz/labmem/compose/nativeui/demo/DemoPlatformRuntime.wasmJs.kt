@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.demo

import kotlinx.coroutines.delay
internal actual fun demoCurrentTimeMillis(): Long = demoWasmNow().toLong()

internal actual fun demoToday(): DemoDate = demoWasmDateFields(demoWasmNow()).toDemoDate()

internal actual fun demoDateFromTimestamp(timestamp: Long): DemoDate {
    return demoWasmDateFields(timestamp.toDouble()).toDemoDate()
}

internal actual fun demoDateStartOfDayTimestamp(date: DemoDate): Long {
    return demoWasmStartOfDay(date.year, date.month, date.dayOfMonth).toLong()
}

internal actual suspend fun demoCopyImageToClipboard(source: String): Boolean = false

internal actual suspend fun demoSaveQrCodePng(value: String): Boolean = false

internal actual fun demoShowBlockingAlert(message: String): Boolean = false

internal actual suspend fun demoAwaitUiFrame() {
    delay(16L)
}

private fun String.toDemoDate(): DemoDate {
    val parts = split('-')
    return DemoDate(
        year = parts.getOrNull(0)?.toIntOrNull() ?: 1970,
        month = parts.getOrNull(1)?.toIntOrNull() ?: 1,
        dayOfMonth = parts.getOrNull(2)?.toIntOrNull() ?: 1,
    )
}

@JsFun("() => Date.now()")
private external fun demoWasmNow(): Double

@JsFun(
    """
    (timestamp) => {
      const date = new Date(Number(timestamp));
      const year = String(date.getFullYear()).padStart(4, '0');
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return year + '-' + month + '-' + day;
    }
    """,
)
private external fun demoWasmDateFields(timestamp: Double): String

@JsFun("(year, month, day) => new Date(year, month - 1, day, 0, 0, 0, 0).getTime()")
private external fun demoWasmStartOfDay(year: Int, month: Int, day: Int): Double

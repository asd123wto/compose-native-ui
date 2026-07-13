package xyz.labmem.compose.nativeui.demo

import androidx.compose.runtime.withFrameNanos
import java.util.*

internal actual fun demoCurrentTimeMillis(): Long = System.currentTimeMillis()

internal actual fun demoToday(): DemoDate {
    val calendar = Calendar.getInstance()
    return calendar.toDemoDate()
}

internal actual fun demoDateFromTimestamp(timestamp: Long): DemoDate {
    val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
    return calendar.toDemoDate()
}

internal actual fun demoDateStartOfDayTimestamp(date: DemoDate): Long {
    return Calendar.getInstance().apply {
        clear()
        set(date.year, date.month - 1, date.dayOfMonth, 0, 0, 0)
    }.timeInMillis
}

internal actual suspend fun demoCopyImageToClipboard(source: String): Boolean = false

internal actual suspend fun demoSaveQrCodePng(value: String): Boolean = false

internal actual fun demoShowBlockingAlert(message: String): Boolean = false

internal actual suspend fun demoAwaitUiFrame() {
    withFrameNanos { }
}

private fun Calendar.toDemoDate(): DemoDate = DemoDate(
    year = get(Calendar.YEAR),
    month = get(Calendar.MONTH) + 1,
    dayOfMonth = get(Calendar.DAY_OF_MONTH),
)

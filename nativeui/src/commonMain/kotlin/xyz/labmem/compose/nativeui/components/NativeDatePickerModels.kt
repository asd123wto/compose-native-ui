package xyz.labmem.compose.nativeui.components

/**
 * 时间禁用规则同时被 DatePicker 和 TimePicker 复用。
 *
 * @author ltty
 */
data class NativeDatePickerDisabledTime(
    val isHourDisabled: (Int) -> Boolean = { false },
    val isMinuteDisabled: (Int, Int?) -> Boolean = { _, _ -> false },
    val isSecondDisabled: (Int, Int?, Int?) -> Boolean = { _, _, _ -> false },
)

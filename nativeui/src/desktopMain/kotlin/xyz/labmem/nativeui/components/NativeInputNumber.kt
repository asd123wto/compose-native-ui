package xyz.labmem.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.core.NativeFieldSlots
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

enum class NativeInputNumberButtonPlacement {
    Right,
    Both,
}

data class NativeInputNumberKeyboard(
    val arrowUp: Boolean = true,
    val arrowDown: Boolean = true,
)

private enum class NativeInputNumberStepDirection {
    Add,
    Minus,
}

private const val NativeInputNumberHoldingChangeThreshold = 800L
private const val NativeInputNumberHoldingChangeInterval = 100L
private val NativeInputNumberButtonSpacing = 6.dp

@Composable
fun NativeInputNumber(
    value: Double?,
    onValueChange: (Double?) -> Unit,
    modifier: Modifier = Modifier,
    autofocus: Boolean = false,
    placeholder: String? = null,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    disabled: Boolean? = null,
    readOnly: Boolean = false,
    bordered: Boolean? = null,
    clearable: Boolean? = null,
    loading: Boolean = false,
    round: Boolean = false,
    min: Double? = null,
    max: Double? = null,
    step: Double = 1.0,
    precision: Int? = null,
    showButton: Boolean = true,
    buttonPlacement: NativeInputNumberButtonPlacement = NativeInputNumberButtonPlacement.Right,
    keyboard: NativeInputNumberKeyboard = NativeInputNumberKeyboard(),
    updateValueOnInput: Boolean = true,
    parse: ((String) -> Double?)? = null,
    format: ((Double?) -> String)? = null,
    validator: ((Double) -> Boolean)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    controller: NativeInputController? = null,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    addIcon: (@Composable () -> Unit)? = null,
    minusIcon: (@Composable () -> Unit)? = null,
) {
    val inputDefaults = NativeThemeDefaults.componentDefaults.input
    val resolvedPlaceholder = placeholder ?: NativeThemeDefaults.locale.inputNumberPlaceholder
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
        defaultSize = inputDefaults?.size ?: NativeSize.Medium,
    )
    val inputController = controller ?: rememberNativeInputController()
    val resolvedSize = formFieldState.size
    val resolvedDisabled = formFieldState.disabled
    val resolvedStatus = formFieldState.status
    val resolvedBordered = bordered ?: inputDefaults?.bordered ?: true
    val resolvedClearable = clearable ?: inputDefaults?.clearable ?: false
    var displayedValue by remember { mutableStateOf(formatInputNumber(value, precision, format)) }
    var focused by remember { mutableStateOf(false) }
    var editedSinceFocus by remember { mutableStateOf(false) }
    val safeStep = remember(step) { parseInputNumberStep(step) }
    val displayedValueInvalid = isDisplayedInputNumberInvalid(displayedValue, parse, min, max, precision, validator)

    LaunchedEffect(value, precision, format) {
        if (!focused || !editedSinceFocus) {
            displayedValue = formatInputNumber(value, precision, format)
        }
    }
    LaunchedEffect(autofocus, resolvedDisabled) {
        if (autofocus && !resolvedDisabled) {
            inputController.focus()
        }
    }

    fun updateDisplayedFromValue() {
        displayedValue = formatInputNumber(value, precision, format)
    }

    fun updateValue(next: Double?) {
        onValueChange(next)
        displayedValue = formatInputNumber(next, precision, format)
        editedSinceFocus = false
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun deriveDisplayedValue(
        offset: Double,
        doUpdateIfValid: Boolean,
        isInputing: Boolean,
        fixPrecision: Boolean,
    ): Double? {
        if (isInputing && isInputNumberWipValue(displayedValue)) return Double.NaN
        val parsed = (parse ?: ::parseInputNumber)(displayedValue)
        if (parsed == null) {
            if (doUpdateIfValid) {
                onValueChange(null)
            }
            return null
        }
        if (!parsed.isFinite()) return Double.NaN

        val currentPrecision = decimalPrecision(parsed)
        if (precision != null && precision < currentPrecision && !fixPrecision) return Double.NaN

        val nextPrecision = precision ?: maxOf(
            decimalPrecision(min),
            decimalPrecision(max),
            decimalPrecision(safeStep),
            currentPrecision,
        )
        var nextValue = roundInputNumber(parsed + offset, nextPrecision)
        if (!nextValue.isFinite()) return Double.NaN

        if (max != null && nextValue > max) {
            if (!doUpdateIfValid || isInputing) return Double.NaN
            nextValue = max
        }
        if (min != null && nextValue < min) {
            if (!doUpdateIfValid || isInputing) return Double.NaN
            nextValue = min
        }
        if (validator != null && !validator(nextValue)) return Double.NaN

        if (doUpdateIfValid) {
            updateValue(nextValue)
        }
        return nextValue
    }

    fun createValidValue(): Double? {
        if (validator != null) return null
        return when {
            min != null -> maxOf(0.0, min)
            max != null -> minOf(0.0, max)
            else -> 0.0
        }
    }

    fun canStep(direction: NativeInputNumberStepDirection): Boolean {
        if (resolvedDisabled || readOnly) return false
        if (validator != null && value == null) return false
        return !deriveDisplayedValue(
            offset = if (direction == NativeInputNumberStepDirection.Add) safeStep else -safeStep,
            doUpdateIfValid = false,
            isInputing = false,
            fixPrecision = false,
        ).isInvalidInputNumber()
    }

    fun stepBy(direction: NativeInputNumberStepDirection) {
        if (!canStep(direction)) return
        if (value == null) {
            updateValue(createValidValue())
            return
        }
        deriveDisplayedValue(
            offset = if (direction == NativeInputNumberStepDirection.Add) safeStep else -safeStep,
            doUpdateIfValid = true,
            isInputing = false,
            fixPrecision = true,
        )
    }

    fun commitDisplayedValue() {
        val next = deriveDisplayedValue(
            offset = 0.0,
            doUpdateIfValid = true,
            isInputing = false,
            fixPrecision = true,
        )
        if (next.isInvalidInputNumber()) {
            updateDisplayedFromValue()
        }
    }

    val minusButton: @Composable () -> Unit = {
        NativeInputNumberStepButton(
            direction = NativeInputNumberStepDirection.Minus,
            size = resolvedSize,
            disabled = !canStep(NativeInputNumberStepDirection.Minus),
            icon = minusIcon,
        ) { stepBy(NativeInputNumberStepDirection.Minus) }
    }
    val addButton: @Composable () -> Unit = {
        NativeInputNumberStepButton(
            direction = NativeInputNumberStepDirection.Add,
            size = resolvedSize,
            disabled = !canStep(NativeInputNumberStepDirection.Add),
            icon = addIcon,
        ) { stepBy(NativeInputNumberStepDirection.Add) }
    }

    NativeFormIsolatedContent {
        NativeTextField(
            value = displayedValue,
        onValueChange = { next ->
            displayedValue = next
            editedSinceFocus = true
            if (updateValueOnInput && parse == null && format == null && precision == null) {
                deriveDisplayedValue(
                    offset = 0.0,
                    doUpdateIfValid = true,
                    isInputing = true,
                    fixPrecision = false,
                )
            }
        },
        modifier = modifier,
            placeholder = resolvedPlaceholder,
        type = NativeInputType.Text,
        size = resolvedSize,
        status = resolvedStatus,
        disabled = resolvedDisabled,
        readOnly = readOnly,
        bordered = resolvedBordered,
        clearable = resolvedClearable,
        loading = loading,
        round = round,
        textDecoration = if (displayedValueInvalid) TextDecoration.LineThrough else null,
        onEnter = {
            commitDisplayedValue()
            editedSinceFocus = false
            inputController.blur()
        },
            onFocus = {
                focused = true
                editedSinceFocus = false
                onFocus?.invoke()
                formFieldState.triggerFocus()
            },
            onBlur = {
                focused = false
                if (editedSinceFocus) {
                    commitDisplayedValue()
                } else {
                    updateDisplayedFromValue()
                }
                editedSinceFocus = false
                onBlur?.invoke()
                formFieldState.triggerBlur()
            },
        onClear = {
            onClear?.invoke()
            onValueChange(null)
            displayedValue = ""
            editedSinceFocus = false
            formFieldState.triggerInput()
            formFieldState.triggerChange()
        },
        onKeyDown = { key ->
            when {
                key == Key.DirectionUp && keyboard.arrowUp -> {
                    commitDisplayedValue()
                    stepBy(NativeInputNumberStepDirection.Add)
                    true
                }
                key == Key.DirectionDown && keyboard.arrowDown -> {
                    commitDisplayedValue()
                    stepBy(NativeInputNumberStepDirection.Minus)
                    true
                }
                else -> false
            }
        },
        slots = NativeFieldSlots(
            prefix = when {
                buttonPlacement == NativeInputNumberButtonPlacement.Both && showButton -> {
                    {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(NativeInputNumberButtonSpacing),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            minusButton()
                            prefix?.invoke()
                        }
                    }
                }
                else -> prefix
            },
            suffix = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(NativeInputNumberButtonSpacing),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    suffix?.invoke()
                    if (showButton) {
                        if (buttonPlacement == NativeInputNumberButtonPlacement.Right) {
                            minusButton()
                        }
                        addButton()
                    }
                }
            },
        ),
        showPasswordToggle = false,
            controller = inputController,
        )
    }
}

@Composable
fun NativeInputNumber(
    value: Int?,
    onValueChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    autofocus: Boolean = false,
    placeholder: String? = null,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    disabled: Boolean? = null,
    readOnly: Boolean = false,
    bordered: Boolean? = null,
    clearable: Boolean? = null,
    loading: Boolean = false,
    round: Boolean = false,
    min: Int? = null,
    max: Int? = null,
    step: Int = 1,
    precision: Int? = null,
    showButton: Boolean = true,
    buttonPlacement: NativeInputNumberButtonPlacement = NativeInputNumberButtonPlacement.Right,
    keyboard: NativeInputNumberKeyboard = NativeInputNumberKeyboard(),
    updateValueOnInput: Boolean = true,
    validator: ((Int) -> Boolean)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    controller: NativeInputController? = null,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    addIcon: (@Composable () -> Unit)? = null,
    minusIcon: (@Composable () -> Unit)? = null,
) {
    NativeInputNumber(
        value = value?.toDouble(),
        onValueChange = { onValueChange(it?.toInt()) },
        modifier = modifier,
        autofocus = autofocus,
        placeholder = placeholder,
        size = size,
        status = status,
        disabled = disabled,
        readOnly = readOnly,
        bordered = bordered,
        clearable = clearable,
        loading = loading,
        round = round,
        min = min?.toDouble(),
        max = max?.toDouble(),
        step = step.toDouble(),
        precision = precision,
        showButton = showButton,
        buttonPlacement = buttonPlacement,
        keyboard = keyboard,
        updateValueOnInput = updateValueOnInput,
        validator = if (validator == null) null else ({ validator(it.toInt()) }),
        onFocus = onFocus,
        onBlur = onBlur,
        onClear = onClear,
        controller = controller,
        prefix = prefix,
        suffix = suffix,
        addIcon = addIcon,
        minusIcon = minusIcon,
    )
}

@Composable
private fun NativeInputNumberStepButton(
    direction: NativeInputNumberStepDirection,
    size: NativeSize,
    disabled: Boolean,
    icon: (@Composable () -> Unit)?,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val buttonSize = when (size) {
        NativeSize.Tiny -> 14.dp
        NativeSize.Small -> 16.dp
        NativeSize.Medium -> 18.dp
        NativeSize.Large -> 20.dp
    }
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = Modifier
            .size(buttonSize)
            .defaultMinSize(minWidth = buttonSize, minHeight = buttonSize)
            .background(Color.Transparent, shape)
            .border(1.dp, Color.Transparent, shape)
            .pointerInput(disabled) {
                detectTapGestures(
                    onPress = {
                        if (disabled) return@detectTapGestures
                        coroutineScope {
                            var repeated = false
                            val pressJob = launch {
                                delay(NativeInputNumberHoldingChangeThreshold)
                                while (true) {
                                    delay(NativeInputNumberHoldingChangeInterval)
                                    repeated = true
                                    onClick()
                                }
                            }
                            val released = tryAwaitRelease()
                            pressJob.cancel()
                            if (released && !repeated) {
                                onClick()
                            }
                        }
                    },
                )
            }
            .then(if (!disabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            icon()
        } else {
            NativeInputNumberStepIcon(
                direction = direction,
                color = if (disabled) palette.textDisabled else palette.textMuted,
            )
        }
    }
}

@Composable
private fun NativeInputNumberStepIcon(direction: NativeInputNumberStepDirection, color: Color) {
    when (direction) {
        NativeInputNumberStepDirection.Add -> {
            Canvas(modifier = Modifier.size(12.dp)) {
                val center = size.width / 2f
                drawLine(color, Offset(center, 2.5f), Offset(center, size.height - 2.5f), 1.6f, cap = StrokeCap.Round)
                drawLine(color, Offset(2.5f, center), Offset(size.width - 2.5f, center), 1.6f, cap = StrokeCap.Round)
            }
        }
        NativeInputNumberStepDirection.Minus -> {
            Canvas(modifier = Modifier.size(12.dp)) {
                val center = size.height / 2f
                drawLine(color, Offset(2.5f, center), Offset(size.width - 2.5f, center), 1.6f, cap = StrokeCap.Round)
            }
        }
    }
}

private fun parseInputNumber(value: String): Double? {
    if (value.trim().isEmpty()) return null
    return value.trim().toDoubleOrNull() ?: Double.NaN
}

private fun formatInputNumber(
    value: Double?,
    precision: Int?,
    format: ((Double?) -> String)?,
): String {
    if (format != null) return format(value)
    if (value == null) return ""
    if (precision != null) return value.toBigDecimal().setScale(precision, RoundingMode.HALF_UP).toPlainString()
    return value.toPlainString()
}

private fun parseInputNumberStep(step: Double): Double {
    if (!step.isFinite() || step == 0.0) return 1.0
    return abs(step)
}

private fun isInputNumberWipValue(value: String): Boolean {
    return (value.contains('.') && (Regex("^(-)?\\d+.*(\\.|0)$").matches(value) || Regex("^-?\\d*$").matches(value))) ||
        value == "-" ||
        value == "-0"
}

private fun isDisplayedInputNumberInvalid(
    displayedValue: String,
    parse: ((String) -> Double?)?,
    min: Double?,
    max: Double?,
    precision: Int?,
    validator: ((Double) -> Boolean)?,
): Boolean {
    if (displayedValue.isBlank() || isInputNumberWipValue(displayedValue)) return false
    val parsed = (parse ?: ::parseInputNumber)(displayedValue) ?: return false
    if (!parsed.isFinite()) return true
    if (precision != null && decimalPrecision(parsed) > precision) return true
    if (min != null && parsed < min) return true
    if (max != null && parsed > max) return true
    if (validator != null && !validator(parsed)) return true
    return false
}

private fun decimalPrecision(value: Double?): Int {
    if (value == null || !value.isFinite()) return 0
    val plain = value.toPlainString()
    return plain.substringAfter('.', "").trimEnd('0').length
}

private fun roundInputNumber(value: Double, precision: Int): Double {
    return BigDecimal.valueOf(value).setScale(precision.coerceAtLeast(0), RoundingMode.HALF_UP).toDouble()
}

private fun Double?.isInvalidInputNumber(): Boolean {
    return this != null && this.isNaN()
}

private fun Double.toPlainString(): String {
    if (!isFinite()) return toString()
    return BigDecimal.valueOf(this).stripTrailingZeros().toPlainString()
}

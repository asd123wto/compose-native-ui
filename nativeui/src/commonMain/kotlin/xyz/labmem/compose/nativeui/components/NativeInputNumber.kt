package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeFieldSlots
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.abs

/**
 * @author ltty
 */
enum class NativeInputNumberButtonPlacement {
    Right,
    Both,
}

/**
 * @author ltty
 */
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
    loading: Boolean? = null,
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
    style: NativeInputNumberStyle = NativeInputNumberStyle(),
    interactions: NativeInputNumberInteractions = NativeInputNumberInteractions(),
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
    val resolvedLoading = loading == true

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
        if (next == value) {
            displayedValue = formatInputNumber(next, precision, format)
            editedSinceFocus = false
            return
        }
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
                updateValue(null)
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
        val stepEnabled = canStep(NativeInputNumberStepDirection.Minus)
        val partState = nativeInputNumberPartState(
            part = NativeInputNumberPart.Minus,
            disabled = !stepEnabled,
            loading = resolvedLoading,
            readonly = readOnly,
            invalid = displayedValueInvalid,
            canStep = stepEnabled,
        )
        NativeInputNumberStepButton(
            direction = NativeInputNumberStepDirection.Minus,
            size = resolvedSize,
            disabled = !stepEnabled,
            icon = minusIcon,
            modifier = (style.minus?.resolve(partState) ?: Modifier).nativePartInspection(
                component = "NativeInputNumber",
                part = "minus",
                state = partState.state,
                properties = nativeInspectionProperties("canStep" to nativeInspectionBoolean(stepEnabled)),
            ),
            interactions = nativeInputNumberPropagatingInteractions(
                part = interactions.minus,
                root = interactions.root,
            ),
        ) { stepBy(NativeInputNumberStepDirection.Minus) }
    }
    val addButton: @Composable () -> Unit = {
        val stepEnabled = canStep(NativeInputNumberStepDirection.Add)
        val partState = nativeInputNumberPartState(
            part = NativeInputNumberPart.Add,
            disabled = !stepEnabled,
            loading = resolvedLoading,
            readonly = readOnly,
            invalid = displayedValueInvalid,
            canStep = stepEnabled,
        )
        NativeInputNumberStepButton(
            direction = NativeInputNumberStepDirection.Add,
            size = resolvedSize,
            disabled = !stepEnabled,
            icon = addIcon,
            modifier = (style.add?.resolve(partState) ?: Modifier).nativePartInspection(
                component = "NativeInputNumber",
                part = "add",
                state = partState.state,
                properties = nativeInspectionProperties("canStep" to nativeInspectionBoolean(stepEnabled)),
            ),
            interactions = nativeInputNumberPropagatingInteractions(
                part = interactions.add,
                root = interactions.root,
            ),
        ) { stepBy(NativeInputNumberStepDirection.Add) }
    }

    NativeFormIsolatedContent {
        val rootState = nativeInputNumberPartState(
            part = NativeInputNumberPart.Root,
            disabled = resolvedDisabled,
            loading = resolvedLoading,
            readonly = readOnly,
            focused = focused,
            invalid = displayedValueInvalid,
        )
        NativeComponentInspection(
            component = "NativeInputNumber",
            modifier = modifier,
            state = rootState.state,
            properties = nativeInspectionProperties(
                "value" to NativeInspectionRedacted,
                "size" to nativeInspectionChoice(resolvedSize),
                "status" to nativeInspectionChoice(resolvedStatus),
                "placement" to nativeInspectionChoice(buttonPlacement),
                "invalid" to nativeInspectionBoolean(displayedValueInvalid),
            ),
        ) { inspectedModifier ->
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
        modifier = inspectedModifier,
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
            style = NativeInputStyle(
                root = nativeInputNumberInputStyleAdapter(
                    part = NativeInputNumberPart.Root,
                    style = style.root,
                    invalid = displayedValueInvalid,
                ),
                input = nativeInputNumberInputStyleAdapter(
                    part = NativeInputNumberPart.Input,
                    style = style.input,
                    invalid = displayedValueInvalid,
                ),
                prefix = nativeInputNumberInputStyleAdapter(
                    part = NativeInputNumberPart.Prefix,
                    style = style.prefix,
                    invalid = displayedValueInvalid,
                ),
                suffix = nativeInputNumberInputStyleAdapter(
                    part = NativeInputNumberPart.Suffix,
                    style = style.suffix,
                    invalid = displayedValueInvalid,
                ),
                clear = nativeInputNumberInputStyleAdapter(
                    part = NativeInputNumberPart.Clear,
                    style = style.clear,
                    invalid = displayedValueInvalid,
                ),
            ),
            interactions = NativeInputInteractions(
                root = interactions.root,
                input = interactions.input,
                prefix = interactions.prefix,
                suffix = interactions.suffix,
                clear = interactions.clear,
            ),
        )
        }
    }
}

private fun nativeInputNumberInputStyleAdapter(
    part: NativeInputNumberPart,
    style: NativeInputNumberPartStyle?,
    invalid: Boolean,
): NativePartStyle? {
    if (style == null) return null
    return NativePartStyle { state ->
        style.resolve(
            NativeInputNumberPartState(
                part = part,
                state = state,
                invalid = invalid,
            ),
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
    loading: Boolean? = null,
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
    style: NativeInputNumberStyle = NativeInputNumberStyle(),
    interactions: NativeInputNumberInteractions = NativeInputNumberInteractions(),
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
        style = style,
        interactions = interactions,
    )
}

@Composable
private fun NativeInputNumberStepButton(
    direction: NativeInputNumberStepDirection,
    size: NativeSize,
    disabled: Boolean,
    icon: (@Composable () -> Unit)?,
    modifier: Modifier,
    interactions: NativeInteractions?,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val disabledOverride = NativeButtonDisabledContentOverride(
        color = if (palette.isDark) Color.White else Color(0xFFC2C2C2),
        opacity = if (palette.isDark) 0.38f else 1f,
    )
    CompositionLocalProvider(LocalNativeButtonDisabledContentOverride provides disabledOverride) {
        NativeButton(
            text = "",
            modifier = modifier,
            level = NativeButtonLevel.Text,
            size = size,
            disabled = disabled,
            focusable = false,
            keyboard = false,
            pressRepeat = NativeButtonPressRepeat(
                thresholdMillis = NativeInputNumberHoldingChangeThreshold,
                intervalMillis = NativeInputNumberHoldingChangeInterval,
                onRepeat = onClick,
            ),
            icon = {
                val contentColor = LocalNativeButtonContentColor.current
                if (icon != null) {
                    icon()
                } else {
                    NativeInputNumberStepIcon(
                        direction = direction,
                        color = contentColor,
                    )
                }
            },
            onClick = onClick,
            interactions = NativeButtonInteractions(root = interactions),
        )
    }
}

private fun nativeInputNumberPropagatingInteractions(
    part: NativeInteractions?,
    root: NativeInteractions?,
): NativeInteractions? {
    if (part == null && root == null) return null
    return NativeInteractions(
        onClick = if (part?.onClick != null || root?.onClick != null) {
            { event -> dispatchNativeInteraction(part, root, false, NativeInteractionKind.Click, event) }
        } else null,
        onDoubleClick = if (part?.onDoubleClick != null || root?.onDoubleClick != null) {
            { event -> dispatchNativeInteraction(part, root, false, NativeInteractionKind.DoubleClick, event) }
        } else null,
        onContextClick = if (part?.onContextClick != null || root?.onContextClick != null) {
            { event -> dispatchNativeInteraction(part, root, false, NativeInteractionKind.ContextClick, event) }
        } else null,
        onLongPress = if (part?.onLongPress != null || root?.onLongPress != null) {
            { event -> dispatchNativeInteraction(part, root, false, NativeInteractionKind.LongPress, event) }
        } else null,
        onHoverChange = part?.onHoverChange,
        onFocusChange = part?.onFocusChange,
        contextMenuBehavior = part?.contextMenuBehavior ?: root?.contextMenuBehavior
            ?: NativeContextMenuBehavior.KeepDefault,
    )
}

@Composable
private fun NativeInputNumberStepIcon(direction: NativeInputNumberStepDirection, color: Color) {
    when (direction) {
        NativeInputNumberStepDirection.Add -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = size.width / 2f
                val start = size.width * 112f / 512f
                val end = size.width * 400f / 512f
                val strokeWidth = size.width * 32f / 512f
                drawLine(color, Offset(center, start), Offset(center, end), strokeWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(start, center), Offset(end, center), strokeWidth, cap = StrokeCap.Round)
            }
        }
        NativeInputNumberStepDirection.Minus -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = size.height / 2f
                val start = size.width * 112f / 512f
                val end = size.width * 400f / 512f
                val strokeWidth = size.width * 32f / 512f
                drawLine(color, Offset(start, center), Offset(end, center), strokeWidth, cap = StrokeCap.Round)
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
    return nativeFormatInputNumberValue(value, precision)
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
    return nativeRoundInputNumberValue(value, precision.coerceAtLeast(0))
}

private fun Double?.isInvalidInputNumber(): Boolean {
    return this != null && this.isNaN()
}

private fun Double.toPlainString(): String {
    if (!isFinite()) return toString()
    return nativeFormatInputNumberValue(this, precision = null)
}

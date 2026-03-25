package xyz.labmme.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmme.nativeui.core.NativeFieldSlots
import xyz.labmme.nativeui.core.NativeSize
import xyz.labmme.nativeui.core.NativeStatus
import xyz.labmme.nativeui.theme.NativeInputTokens
import xyz.labmme.nativeui.theme.NativeThemeDefaults

private val NaiveInputEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private const val EyeShowSvg = "svg/eye_show.svg"
private const val EyeShowHoverSvg = "svg/eye_show_d.svg"
private const val EyeHideSvg = "svg/eye_hide.svg"
private const val EyeHideHoverSvg = "svg/eye_hide_d.svg"

enum class NativeInputPreviewState {
    Hover, Focused
}

enum class NativeInputType {
    Text,
    Password,
    Search,
    Number,
    Trim,
    Textarea,
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    type: NativeInputType = NativeInputType.Text,
    password: Boolean = false,
    size: NativeSize = NativeSize.Medium,
    status: NativeStatus = NativeStatus.Default,
    disabled: Boolean = false,
    readOnly: Boolean = false,
    round: Boolean = false,
    clearable: Boolean = false,
    loading: Boolean = false,
    showCount: Boolean = false,
    maxLength: Int? = null,
    allowInput: ((String) -> Boolean)? = null,
    countFormatter: ((Int, Int?) -> String)? = null,
    singleLine: Boolean = true,
    rows: Int = 3,
    autosize: Boolean = false,
    minRows: Int = 3,
    maxRows: Int = 6,
    onEnter: (() -> Unit)? = null,
    previewState: NativeInputPreviewState? = null,
    slots: NativeFieldSlots = NativeFieldSlots(),
    showPasswordToggle: Boolean = true,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val inputTokens = NativeThemeDefaults.semantic.input
    val interactionSource = remember { MutableInteractionSource() }
    val focusedActual by interactionSource.collectIsFocusedAsState()
    var pointerHovered by remember { mutableStateOf(false) }

    val resolvedType = when {
        password -> NativeInputType.Password
        else -> type
    }
    val multiline = resolvedType == NativeInputType.Textarea || !singleLine

    val focused = !disabled && (previewState == NativeInputPreviewState.Focused || focusedActual)
    val hovered = !disabled && when (previewState) {
        NativeInputPreviewState.Hover -> true
        NativeInputPreviewState.Focused -> true
        null -> pointerHovered
    }
    var passwordVisible by remember { mutableStateOf(false) }

    val statusColor = when (status) {
        NativeStatus.Default -> palette.border
        NativeStatus.Success -> palette.success
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            disabled -> palette.border
            focused -> palette.primary
            status != NativeStatus.Default -> statusColor
            hovered -> palette.borderHover
            else -> palette.border
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = when {
            disabled -> palette.cardAlt
            hovered && !focused -> palette.cardAlt
            else -> palette.card
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputBackground",
    )
    val focusAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputFocusAlpha",
    )
    val hoverAlpha by animateFloatAsState(
        targetValue = if (hovered && !focused && status == NativeStatus.Default) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputHoverAlpha",
    )

    val lineHeight = when (size) {
        NativeSize.Small -> 18.dp
        NativeSize.Medium -> 20.dp
        NativeSize.Large -> 22.dp
    }
    val fixedRows = rows.coerceAtLeast(2)
    val minRowsValue = minRows.coerceAtLeast(2)
    val maxRowsValue = maxRows.coerceAtLeast(minRowsValue)

    val shape = RoundedCornerShape(if (round) 999.dp else metrics.radiusSmall)
    val singleMinHeight = when (size) {
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val fixedInputHeight = lineHeight * fixedRows
    val minInputHeight = lineHeight * minRowsValue
    val maxInputHeight = lineHeight * maxRowsValue
    val multiMinHeight = if (autosize) minInputHeight else fixedInputHeight
    val multiMaxHeight = if (autosize) maxInputHeight else fixedInputHeight
    val counterReserve = if (multiline && showCount) 28.dp else 0.dp
    val minHeight = if (multiline) multiMinHeight + 20.dp + counterReserve else singleMinHeight

    val horizontalPadding = when (size) {
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 12.dp
        NativeSize.Large -> 14.dp
    }
    val verticalPadding = if (multiline) 10.dp else when (size) {
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 9.dp
        NativeSize.Large -> 11.dp
    }

    val prefixSlot = when {
        slots.prefix != null -> slots.prefix
        resolvedType == NativeInputType.Search -> ({ Text("⌕", color = palette.textMuted, fontWeight = FontWeight.Medium) })
        else -> null
    }

    val autoMaxLength = when {
        !multiline -> null
        autosize -> maxRowsValue * 80
        else -> fixedRows * 80
    }
    val effectiveMaxLength = maxLength ?: autoMaxLength
    val displayValue = if (effectiveMaxLength != null) value.take(effectiveMaxLength) else value
    val textBodyModifier = when {
        !multiline -> Modifier.fillMaxWidth()
        autosize -> Modifier.fillMaxWidth().heightIn(min = minInputHeight, max = maxInputHeight)
        else -> Modifier.fillMaxWidth().height(fixedInputHeight)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onPointerEvent(PointerEventType.Enter) { pointerHovered = true }
            .onPointerEvent(PointerEventType.Exit) { pointerHovered = false }
            .background(backgroundColor, shape)
            .border(1.dp, borderColor, shape)
            .drawWithContent {
                drawContent()
                val baseRadius = if (round) this.size.height / 2f else metrics.radiusSmall.toPx()
                val ringStroke = when {
                    focusAlpha > 0f -> 2f
                    hoverAlpha > 0f -> 1f
                    else -> 0f
                }
                if (ringStroke > 0f) {
                    val ringColor = when {
                        focusAlpha > 0f -> inputTokens.focusRing.copy(alpha = focusAlpha)
                        else -> inputTokens.hoverOutline.copy(alpha = hoverAlpha)
                    }
                    val inset = ringStroke / 2f
                    drawRoundRect(
                        color = ringColor,
                        topLeft = Offset(inset, inset),
                        size = Size(this.size.width - ringStroke, this.size.height - ringStroke),
                        cornerRadius = CornerRadius(
                            x = (baseRadius - inset).coerceAtLeast(0f),
                            y = (baseRadius - inset).coerceAtLeast(0f),
                        ),
                        style = Stroke(width = ringStroke),
                    )
                }
            }
            .defaultMinSize(minHeight = minHeight)
            .then(
                if (multiline && autosize) {
                    Modifier.heightIn(min = minHeight, max = multiMaxHeight + 20.dp + counterReserve)
                } else if (multiline) {
                    Modifier.heightIn(min = minHeight, max = minHeight)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart,
    ) {
        BasicTextField(
            value = displayValue,
            onValueChange = { nextRawValue ->
                if (disabled || readOnly) return@BasicTextField

                val transformed = when (resolvedType) {
                    NativeInputType.Number -> {
                        if (nextRawValue == "" || nextRawValue == "-" || Regex("^-?\\d*(\\.\\d*)?$").matches(nextRawValue)) {
                            nextRawValue
                        } else {
                            return@BasicTextField
                        }
                    }
                    NativeInputType.Trim -> nextRawValue.trim()
                    else -> nextRawValue
                }
                if (allowInput != null && !allowInput(transformed)) return@BasicTextField

                val finalValue = if (effectiveMaxLength != null) transformed.take(effectiveMaxLength) else transformed
                onValueChange(finalValue)
            },
            enabled = !disabled,
            readOnly = readOnly,
            singleLine = !multiline,
            minLines = when {
                !multiline -> 1
                autosize -> minRowsValue
                else -> fixedRows
            },
            maxLines = when {
                !multiline -> 1
                autosize -> maxRowsValue
                else -> fixedRows
            },
            interactionSource = interactionSource,
            cursorBrush = SolidColor(palette.primary),
            textStyle = TextStyle(
                color = if (disabled) palette.textDisabled else palette.text,
                lineHeight = lineHeight.value.sp,
                fontSize = 14.sp,
            ),
            visualTransformation = if (resolvedType == NativeInputType.Password && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            modifier = Modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                        onEnter?.invoke()
                    }
                    false
                },
            decorationBox = { inner ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (multiline && showCount) 6.dp else 0.dp),
                ) {
                    Box(modifier = textBodyModifier) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = if (multiline) Alignment.Top else Alignment.CenterVertically,
                        ) {
                            prefixSlot?.let {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = if (multiline) 2.dp else 0.dp)) {
                                    it()
                                }
                            }

                            Box(modifier = Modifier.weight(1f), contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart) {
                                if (displayValue.isEmpty() && placeholder.isNotEmpty()) {
                                    Text(text = placeholder, color = palette.textDisabled)
                                }
                                inner()
                            }

                            if (loading) {
                                NativeInputSpinner(color = palette.primary)
                            }

                            if (clearable && displayValue.isNotEmpty() && !disabled && !readOnly) {
                                ClearButton(tokens = inputTokens) { onValueChange("") }
                            }

                            if (showPasswordToggle && resolvedType == NativeInputType.Password && !loading) {
                                PasswordToggleButton(
                                    visible = passwordVisible,
                                    onClick = { passwordVisible = !passwordVisible }
                                )
                            }

                            slots.suffix?.let {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = if (multiline) 2.dp else 0.dp)) {
                                    it()
                                }
                            }
                        }
                    }

                    if (showCount) {
                        val countText = countFormatter?.invoke(displayValue.length, effectiveMaxLength)
                            ?: if (effectiveMaxLength != null) {
                                "${displayValue.length} / $effectiveMaxLength"
                            } else {
                                displayValue.length.toString()
                            }
                        Text(
                            text = countText,
                            color = palette.textMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.End),
                        )
                    }
                }
            },
        )
    }
}

@Composable
fun NativeTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    size: NativeSize = NativeSize.Medium,
    status: NativeStatus = NativeStatus.Default,
    disabled: Boolean = false,
    readOnly: Boolean = false,
    round: Boolean = false,
    clearable: Boolean = false,
    loading: Boolean = false,
    showCount: Boolean = false,
    maxLength: Int? = null,
    allowInput: ((String) -> Boolean)? = null,
    countFormatter: ((Int, Int?) -> String)? = null,
    rows: Int = 3,
    autosize: Boolean = false,
    minRows: Int = 3,
    maxRows: Int = 6,
    onEnter: (() -> Unit)? = null,
    previewState: NativeInputPreviewState? = null,
    slots: NativeFieldSlots = NativeFieldSlots(),
) {
    NativeTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        type = NativeInputType.Textarea,
        size = size,
        status = status,
        disabled = disabled,
        readOnly = readOnly,
        round = round,
        clearable = clearable,
        loading = loading,
        showCount = showCount,
        maxLength = maxLength,
        allowInput = allowInput,
        countFormatter = countFormatter,
        singleLine = false,
        rows = rows,
        autosize = autosize,
        minRows = minRows,
        maxRows = maxRows,
        onEnter = onEnter,
        previewState = previewState,
        slots = slots,
        showPasswordToggle = false,
    )
}

@Composable
private fun ClearButton(tokens: NativeInputTokens, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()

    val background by animateColorAsState(
        targetValue = when {
            pressed -> tokens.clearBackground.pressed
            hovered -> tokens.clearBackground.hover
            else -> tokens.clearBackground.rest
        },
        animationSpec = tween(180, easing = NaiveInputEasing),
        label = "clearButtonBackground",
    )

    val iconColor by animateColorAsState(
        targetValue = when {
            pressed -> tokens.clearIcon.pressed
            hovered -> tokens.clearIcon.hover
            else -> tokens.clearIcon.rest
        },
        animationSpec = tween(180, easing = NaiveInputEasing),
        label = "clearButtonIcon",
    )

    Box(
        modifier = Modifier
            .size(16.dp)
            .background(background, RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .pointerHoverIcon(PointerIcon.Hand),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(10.dp)) {
            drawLine(
                color = iconColor,
                start = Offset(2f, 2f),
                end = Offset(size.width - 2f, size.height - 2f),
                strokeWidth = 1.7f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = iconColor,
                start = Offset(size.width - 2f, 2f),
                end = Offset(2f, size.height - 2f),
                strokeWidth = 1.7f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun PasswordToggleButton(visible: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val iconPath = when {
        visible && hovered -> EyeShowHoverSvg
        visible -> EyeShowSvg
        hovered -> EyeHideHoverSvg
        else -> EyeHideSvg
    }

    Box(
        modifier = Modifier
            .size(16.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .pointerHoverIcon(PointerIcon.Hand),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(iconPath),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun NativeInputSpinner(color: Color) {
    val transition = rememberInfiniteTransition(label = "inputSpinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(900, easing = LinearEasing)),
        label = "inputSpinnerAngle",
    )

    Canvas(modifier = Modifier.size(14.dp)) {
        drawArc(
            color = color,
            startAngle = angle,
            sweepAngle = 300f,
            useCenter = false,
            style = Stroke(width = 2f, cap = StrokeCap.Round),
        )
    }
}

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

/**
 * Compose mapping of Naive UI's positive-button-props / negative-button-props.
 * For uncommon Button props, replace the whole action area with the action slot.
 * @author ltty
 */
data class NativePopconfirmButtonProps(
    val type: NativeButtonType? = null,
    val tone: NativeButtonTone = NativeButtonTone.Default,
    val level: NativeButtonLevel = NativeButtonLevel.Solid,
    val secondary: Boolean = false,
    val tertiary: Boolean = false,
    val quaternary: Boolean = false,
    val ghost: Boolean = false,
    val textMode: Boolean = false,
    val disabled: Boolean = false,
    val loading: Boolean = false,
    val bordered: Boolean? = null,
    val strong: Boolean? = null,
)

// Naive UI closes for every callback result except the literal false value.
internal fun nativePopconfirmShouldClose(result: Any?): Boolean = result != false

internal fun nativePopconfirmResolveActionText(value: String?, fallback: String): String? {
    return when (value) {
        null -> null
        "" -> fallback
        else -> value
    }
}

@Composable
fun NativePopconfirm(
    text: String,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativePopoverTrigger = NativePopoverTrigger.Click,
    placement: NativePopoverPlacement = NativePopoverPlacement.Top,
    positiveText: String? = NativeThemeDefaults.locale.t("popconfirm.positiveText", fallback = "确认"),
    negativeText: String? = NativeThemeDefaults.locale.t("popconfirm.negativeText", fallback = "取消"),
    showIcon: Boolean = true,
    positiveButtonProps: NativePopconfirmButtonProps = NativePopconfirmButtonProps(type = NativeButtonType.Primary),
    negativeButtonProps: NativePopconfirmButtonProps = NativePopconfirmButtonProps(),
    showArrow: Boolean = true,
    overlap: Boolean = false,
    arrowPointToCenter: Boolean = false,
    delayMillis: Int = 100,
    durationMillis: Int = 100,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    width: Dp? = null,
    widthMode: NativePopoverWidthMode = NativePopoverWidthMode.Content,
    minWidth: Dp? = null,
    maxWidth: Dp? = 480.dp,
    maxHeight: Dp? = null,
    contentPadding: PaddingValues? = null,
    scrollable: Boolean = false,
    x: Int? = null,
    y: Int? = null,
    controller: NativePopoverController? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    onPositiveClick: (() -> Any?)? = null,
    onNegativeClick: (() -> Any?)? = null,
    onPositiveClickAsync: (suspend () -> Any?)? = null,
    onNegativeClickAsync: (suspend () -> Any?)? = null,
    icon: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    NativePopconfirm(
        modifier = modifier,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        positiveText = positiveText,
        negativeText = negativeText,
        showIcon = showIcon,
        positiveButtonProps = positiveButtonProps,
        negativeButtonProps = negativeButtonProps,
        showArrow = showArrow,
        overlap = overlap,
        arrowPointToCenter = arrowPointToCenter,
        delayMillis = delayMillis,
        durationMillis = durationMillis,
        keepAliveOnHover = keepAliveOnHover,
        flip = flip,
        animated = animated,
        width = width,
        widthMode = widthMode,
        minWidth = minWidth,
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        contentPadding = contentPadding,
        scrollable = scrollable,
        x = x,
        y = y,
        controller = controller,
        onUpdateShow = onUpdateShow,
        onClickOutside = onClickOutside,
        onPositiveClick = onPositiveClick,
        onNegativeClick = onNegativeClick,
        onPositiveClickAsync = onPositiveClickAsync,
        onNegativeClickAsync = onNegativeClickAsync,
        icon = icon,
        action = action,
        popconfirm = { Text(text) },
        content = content,
    )
}

@Composable
fun NativePopconfirm(
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativePopoverTrigger = NativePopoverTrigger.Click,
    placement: NativePopoverPlacement = NativePopoverPlacement.Top,
    positiveText: String? = NativeThemeDefaults.locale.t("popconfirm.positiveText", fallback = "确认"),
    negativeText: String? = NativeThemeDefaults.locale.t("popconfirm.negativeText", fallback = "取消"),
    showIcon: Boolean = true,
    positiveButtonProps: NativePopconfirmButtonProps = NativePopconfirmButtonProps(type = NativeButtonType.Primary),
    negativeButtonProps: NativePopconfirmButtonProps = NativePopconfirmButtonProps(),
    showArrow: Boolean = true,
    overlap: Boolean = false,
    arrowPointToCenter: Boolean = false,
    delayMillis: Int = 100,
    durationMillis: Int = 100,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    width: Dp? = null,
    widthMode: NativePopoverWidthMode = NativePopoverWidthMode.Content,
    minWidth: Dp? = null,
    maxWidth: Dp? = 480.dp,
    maxHeight: Dp? = null,
    contentPadding: PaddingValues? = null,
    scrollable: Boolean = false,
    x: Int? = null,
    y: Int? = null,
    controller: NativePopoverController? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    onPositiveClick: (() -> Any?)? = null,
    onNegativeClick: (() -> Any?)? = null,
    onPositiveClickAsync: (suspend () -> Any?)? = null,
    onNegativeClickAsync: (suspend () -> Any?)? = null,
    icon: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    popconfirm: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val popoverController = controller ?: rememberNativePopoverController()
    val locale = NativeThemeDefaults.locale
    val resolvedPositiveText = nativePopconfirmResolveActionText(
        value = positiveText,
        fallback = locale.t("popconfirm.positiveText", fallback = "确认"),
    )
    val resolvedNegativeText = nativePopconfirmResolveActionText(
        value = negativeText,
        fallback = locale.t("popconfirm.negativeText", fallback = "取消"),
    )

    fun close() {
        popoverController.setShow(false)
        onUpdateShow?.invoke(false)
    }

    fun runPositive() {
        scope.launch {
            val result = when {
                onPositiveClickAsync != null -> onPositiveClickAsync.invoke()
                onPositiveClick != null -> onPositiveClick.invoke()
                else -> true
            }
            if (nativePopconfirmShouldClose(result)) close()
        }
    }

    fun runNegative() {
        scope.launch {
            val result = when {
                onNegativeClickAsync != null -> onNegativeClickAsync.invoke()
                onNegativeClick != null -> onNegativeClick.invoke()
                else -> true
            }
            if (nativePopconfirmShouldClose(result)) close()
        }
    }

    NativePopover(
        modifier = modifier,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        showArrow = showArrow,
        raw = false,
        overlap = overlap,
        arrowPointToCenter = arrowPointToCenter,
        delayMillis = delayMillis,
        durationMillis = durationMillis,
        keepAliveOnHover = keepAliveOnHover,
        flip = flip,
        animated = animated,
        width = width,
        widthMode = widthMode,
        minWidth = minWidth,
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        contentPadding = contentPadding,
        scrollable = scrollable,
        x = x,
        y = y,
        controller = popoverController,
        onUpdateShow = onUpdateShow,
        onClickOutside = onClickOutside,
        popover = {
            NativePopconfirmPanel(
                positiveText = resolvedPositiveText,
                negativeText = resolvedNegativeText,
                showIcon = showIcon,
                positiveButtonProps = positiveButtonProps,
                negativeButtonProps = negativeButtonProps,
                icon = icon,
                action = action,
                onPositiveClick = ::runPositive,
                onNegativeClick = ::runNegative,
                content = popconfirm,
            )
        },
        content = content,
    )
}

@Composable
private fun NativePopconfirmPanel(
    positiveText: String?,
    negativeText: String?,
    showIcon: Boolean,
    positiveButtonProps: NativePopconfirmButtonProps,
    negativeButtonProps: NativePopconfirmButtonProps,
    icon: (@Composable () -> Unit)?,
    action: (@Composable () -> Unit)?,
    onPositiveClick: () -> Unit,
    onNegativeClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.popconfirm
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.wrapContentWidth(),
        ) {
            if (showIcon) {
                Box(
                    modifier = Modifier
                        .padding(end = tokens.iconMarginEnd)
                        .size(tokens.iconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalContentColor provides tokens.iconColor) {
                        icon?.invoke() ?: NativePopconfirmWarningIcon(
                            color = tokens.iconColor,
                            modifier = Modifier.size(tokens.iconSize),
                        )
                    }
                }
            }
            ProvideTextStyle(LocalTextStyle.current.merge(TextStyle(fontSize = tokens.fontSize))) {
                content()
            }
        }
        val hasDefaultAction = negativeText != null || positiveText != null
        if (action != null || hasDefaultAction) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(tokens.actionButtonGap, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = tokens.actionMarginTop)
                    .align(Alignment.End),
            ) {
                if (action != null) {
                    action()
                } else {
                    if (negativeText != null) {
                        NativePopconfirmButton(
                            text = negativeText,
                            props = negativeButtonProps,
                            onClick = onNegativeClick,
                        )
                    }
                    if (positiveText != null) {
                        NativePopconfirmButton(
                            text = positiveText,
                            props = positiveButtonProps,
                            onClick = onPositiveClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativePopconfirmButton(
    text: String,
    props: NativePopconfirmButtonProps,
    onClick: () -> Unit,
) {
    NativeButton(
        text = text,
        type = props.type,
        tone = props.tone,
        level = props.level,
        secondary = props.secondary,
        tertiary = props.tertiary,
        quaternary = props.quaternary,
        ghost = props.ghost,
        textMode = props.textMode,
        disabled = props.disabled,
        loading = props.loading,
        bordered = props.bordered,
        strong = props.strong,
        size = NativeSize.Small,
        onClick = onClick,
    )
}

@Composable
private fun NativePopconfirmWarningIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.09f).coerceAtLeast(1.4f)
        val path = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.1f)
            lineTo(size.width * 0.93f, size.height * 0.86f)
            lineTo(size.width * 0.07f, size.height * 0.86f)
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round))
        drawLine(
            color = color,
            start = Offset(size.width * 0.5f, size.height * 0.36f),
            end = Offset(size.width * 0.5f, size.height * 0.62f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawCircle(color = color, radius = stroke * 0.62f, center = Offset(size.width * 0.5f, size.height * 0.73f))
    }
}

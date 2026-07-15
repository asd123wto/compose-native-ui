package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Context-menu facade over [NativeDropdown] using window-relative pointer
 * geometry from [NativePointerEvent.contextMenuAnchor].
 */
@Composable
fun NativeContextMenu(
    show: Boolean,
    anchor: NativeContextMenuAnchor?,
    options: List<NativeDropdownNode>,
    modifier: Modifier = Modifier,
    placement: NativeDropdownPlacement = NativeDropdownPlacement.BottomStart,
    size: NativeDropdownSize = NativeDropdownSize.Medium,
    value: Any? = null,
    animated: Boolean = true,
    keyboard: Boolean = true,
    inverted: Boolean? = null,
    flip: Boolean = true,
    maxHeight: Dp = 320.dp,
    menuWidth: Dp? = null,
    minMenuWidth: Dp? = null,
    maxMenuWidth: Dp? = null,
    scrollable: Boolean = false,
    dismissOnClickOutside: Boolean = true,
    onClickOutside: (() -> Unit)? = null,
    onShowChange: (Boolean) -> Unit,
    onSelect: ((key: Any, option: NativeDropdownOption) -> Unit)? = null,
) {
    val position = anchor?.positionInWindow?.takeIf { it.x.isFinite() && it.y.isFinite() }
    NativeDropdown(
        options = options,
        modifier = modifier,
        trigger = NativeDropdownTrigger.Manual,
        placement = placement,
        size = size,
        value = value,
        show = show && position != null,
        onShowChange = onShowChange,
        animated = animated,
        keyboard = keyboard,
        inverted = inverted,
        flip = flip,
        x = position?.x?.roundToInt(),
        y = position?.y?.roundToInt(),
        maxHeight = maxHeight,
        menuWidth = menuWidth,
        minMenuWidth = minMenuWidth,
        maxMenuWidth = maxMenuWidth,
        scrollable = scrollable,
        dismissOnClickOutside = dismissOnClickOutside,
        onClickOutside = {
            onClickOutside?.invoke()
            onShowChange(false)
        },
        onSelect = onSelect,
    )
}

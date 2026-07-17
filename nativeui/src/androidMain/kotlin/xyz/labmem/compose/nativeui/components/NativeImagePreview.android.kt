package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun NativeImagePreview(
    src: String?,
    modifier: Modifier,
    show: Boolean?,
    defaultShow: Boolean,
    showToolbar: Boolean,
    showToolbarTooltip: Boolean,
    previewModifier: Modifier,
    toolbarStyle: NativeImageToolbarStyle,
    onUpdateShow: ((Boolean) -> Unit)?,
    onClose: (() -> Unit)?,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)?,
    style: NativeImageStyle,
    interactions: NativeImageInteractions,
) {
    NativeImagePreview(
        srcList = listOfNotNull(src),
        current = 0,
        modifier = modifier,
        show = show,
        defaultShow = defaultShow,
        showToolbar = showToolbar,
        showToolbarTooltip = showToolbarTooltip,
        previewModifier = previewModifier,
        toolbarStyle = toolbarStyle,
        onUpdateShow = onUpdateShow,
        onClose = onClose,
        renderToolbar = renderToolbar,
        style = style,
        interactions = interactions,
    )
}

@Composable
actual fun NativeImagePreview(
    srcList: List<String>,
    current: Int,
    modifier: Modifier,
    show: Boolean?,
    defaultShow: Boolean,
    showToolbar: Boolean,
    showToolbarTooltip: Boolean,
    previewModifier: Modifier,
    toolbarStyle: NativeImageToolbarStyle,
    onUpdateShow: ((Boolean) -> Unit)?,
    onUpdateCurrent: ((Int) -> Unit)?,
    onClose: (() -> Unit)?,
    onPreviewPrev: (() -> Unit)?,
    onPreviewNext: (() -> Unit)?,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)?,
    style: NativeImageStyle,
    interactions: NativeImageInteractions,
) {
    NativeImagePreviewBasic(
        srcList = srcList,
        current = current,
        modifier = modifier,
        show = show,
        defaultShow = defaultShow,
        showToolbar = showToolbar,
        showToolbarTooltip = showToolbarTooltip,
        previewModifier = previewModifier,
        toolbarStyle = toolbarStyle,
        onUpdateShow = onUpdateShow,
        onUpdateCurrent = onUpdateCurrent,
        onClose = onClose,
        onPreviewPrev = onPreviewPrev,
        onPreviewNext = onPreviewNext,
        renderToolbar = renderToolbar,
        style = style,
        interactions = interactions,
    )
}

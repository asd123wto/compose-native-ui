package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun NativeElement(
    modifier: Modifier = Modifier,
    tag: String = "div",
    content: @Composable BoxScope.() -> Unit,
) {
    @Suppress("UNUSED_VARIABLE")
    val semanticTag = tag
    Box(modifier = modifier, content = content)
}

@Composable
fun NativeGlobalStyle(
    modifier: Modifier = Modifier,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    if (content == null) return
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.body),
        content = content,
    )
}

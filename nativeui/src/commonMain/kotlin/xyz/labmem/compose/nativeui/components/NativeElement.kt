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
    style: NativeElementStyle = NativeElementStyle(),
    interactions: NativeElementInteractions = NativeElementInteractions(),
    content: @Composable BoxScope.() -> Unit,
) {
    @Suppress("UNUSED_VARIABLE")
    val semanticTag = tag
    val rootModifier = modifier.nativeSingleRootCustomizationModifier(
        component = "NativeElement",
        enabled = style != NativeElementStyle() || interactions != NativeElementInteractions(),
        interactions = interactions.root,
        stateFactory = { hovered, pressed ->
            NativeElementPartState(
                state = nativeR6PartState(hovered, pressed),
                semanticTag = tag,
            )
        },
        commonState = NativeElementPartState::state,
        style = { style.root?.resolve(it) },
        properties = { nativeInspectionProperties("tag" to nativeInspectionChoice(it.semanticTag)) },
    )
    Box(modifier = rootModifier, content = content)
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

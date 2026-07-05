@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.unit.Dp

@Composable
internal fun NativePickerColumnFrame(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    listModifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    listState: LazyListState = rememberLazyListState(),
    scrollToKey: Any? = null,
    scrollToIndex: Int? = null,
    scrollbarItemSize: Dp? = null,
    content: LazyListScope.() -> Unit,
) {
    var hovered by remember { mutableStateOf(false) }
    LaunchedEffect(scrollToKey, scrollToIndex) {
        val index = scrollToIndex ?: return@LaunchedEffect
        listState.scrollToItem(index.coerceAtLeast(0))
    }
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false },
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .width(width)
                .height(height)
                .then(listModifier),
            verticalArrangement = verticalArrangement,
            content = content,
        )
        NativeLazyVerticalScrollbar(
            state = listState,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(),
            visible = hovered,
            itemSize = scrollbarItemSize ?: Dp.Unspecified,
        )
    }
}

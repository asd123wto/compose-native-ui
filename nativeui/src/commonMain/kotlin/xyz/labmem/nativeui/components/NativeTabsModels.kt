package xyz.labmem.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

enum class NativeTabsType {
    Bar, Line, Segment, Card
}

enum class NativeTabsSize {
    Small, Medium, Large
}

enum class NativeTabsTrigger {
    Click, Hover
}

enum class NativeTabsPosition {
    Top, Bottom, Left, Right
}

enum class NativeTabsDisplayDirective {
    If, Show, ShowLazy
}

enum class NativeTabsJustifyContent {
    SpaceBetween, SpaceAround, SpaceEvenly, Center, Start, End
}

@Immutable
data class NativeTabPane(
    val name: String,
    val tab: String,
    val disabled: Boolean = false,
    val displayDirective: NativeTabsDisplayDirective = NativeTabsDisplayDirective.If,
    val closable: Boolean? = null,
    val tabContent: (@Composable () -> Unit)? = null,
)

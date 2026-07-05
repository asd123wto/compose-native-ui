package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/**
 * @author ltty
 */
enum class NativeTabsType {
    Bar, Line, Segment, Card
}

/**
 * @author ltty
 */
enum class NativeTabsSize {
    Small, Medium, Large
}

/**
 * @author ltty
 */
enum class NativeTabsTrigger {
    Click, Hover
}

/**
 * @author ltty
 */
enum class NativeTabsPosition {
    Top, Bottom, Left, Right
}

/**
 * @author ltty
 */
enum class NativeTabsDisplayDirective {
    If, Show, ShowLazy
}

/**
 * @author ltty
 */
enum class NativeTabsJustifyContent {
    SpaceBetween, SpaceAround, SpaceEvenly, Center, Start, End
}

/**
 * @author ltty
 */
@Immutable
data class NativeTabPane(
    val name: String,
    val tab: String,
    val disabled: Boolean = false,
    val displayDirective: NativeTabsDisplayDirective = NativeTabsDisplayDirective.If,
    val closable: Boolean? = null,
    val tabContent: (@Composable () -> Unit)? = null,
)

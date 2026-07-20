package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

@Stable
fun interface NativeRootPartStyle<S> {
    @Composable fun resolve(state: S): Modifier
}

enum class NativeEllipsisPart { Root }

@Stable
data class NativeEllipsisPartState(
    val part: NativeEllipsisPart = NativeEllipsisPart.Root,
    val state: NativePartState,
    val lineClamp: Int?,
    val overflowed: Boolean,
    val expanded: Boolean,
    val performant: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeEllipsisPartStyle = NativeRootPartStyle<NativeEllipsisPartState>

@Immutable
data class NativeEllipsisStyle(val root: NativeEllipsisPartStyle? = null)

@Immutable
data class NativeEllipsisInteractions(val root: NativeInteractions? = null)

enum class NativeGradientTextPart { Root }

@Stable
data class NativeGradientTextPartState(
    val part: NativeGradientTextPart = NativeGradientTextPart.Root,
    val state: NativePartState,
    val type: NativeGradientTextType,
    val customGradient: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeGradientTextPartStyle = NativeRootPartStyle<NativeGradientTextPartState>

@Immutable
data class NativeGradientTextStyle(val root: NativeGradientTextPartStyle? = null)

@Immutable
data class NativeGradientTextInteractions(val root: NativeInteractions? = null)

enum class NativeIconPart { Root }

@Stable
data class NativeIconPartState(
    val part: NativeIconPart = NativeIconPart.Root,
    val state: NativePartState,
    val depth: Int?,
    val hasResource: Boolean,
    val hasContent: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeIconPartStyle = NativeRootPartStyle<NativeIconPartState>

@Immutable
data class NativeIconStyle(val root: NativeIconPartStyle? = null)

@Immutable
data class NativeIconInteractions(val root: NativeInteractions? = null)

enum class NativeTypographyPart { Root }

enum class NativeTypographyKind {
    Text, Code, Link, Paragraph, Heading, Blockquote, UnorderedList, OrderedList, ListItem, HorizontalRule,
}

@Stable
data class NativeTypographyPartState(
    val part: NativeTypographyPart = NativeTypographyPart.Root,
    val state: NativePartState,
    val kind: NativeTypographyKind,
    val level: Int? = null,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeTypographyPartStyle = NativeRootPartStyle<NativeTypographyPartState>

@Immutable
data class NativeTypographyStyle(val root: NativeTypographyPartStyle? = null)

@Immutable
data class NativeTypographyInteractions(val root: NativeInteractions? = null)

enum class NativeCountdownPart { Root }

@Stable
data class NativeCountdownPartState(
    val part: NativeCountdownPart = NativeCountdownPart.Root,
    val state: NativePartState,
    val active: Boolean,
    val finished: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeCountdownPartStyle = NativeRootPartStyle<NativeCountdownPartState>

@Immutable
data class NativeCountdownStyle(val root: NativeCountdownPartStyle? = null)

@Immutable
data class NativeCountdownInteractions(val root: NativeInteractions? = null)

enum class NativeCodePart { Root }

@Stable
data class NativeCodePartState(
    val part: NativeCodePart = NativeCodePart.Root,
    val state: NativePartState,
    val inline: Boolean,
    val wordWrap: Boolean,
    val showLineNumbers: Boolean,
    val highlighted: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeCodePartStyle = NativeRootPartStyle<NativeCodePartState>

@Immutable
data class NativeCodeStyle(val root: NativeCodePartStyle? = null)

@Immutable
data class NativeCodeInteractions(val root: NativeInteractions? = null)

enum class NativeNumberAnimationPart { Root }

@Stable
data class NativeNumberAnimationPartState(
    val part: NativeNumberAnimationPart = NativeNumberAnimationPart.Root,
    val state: NativePartState,
    val active: Boolean,
    val showSeparator: Boolean,
    val precision: Int,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeNumberAnimationPartStyle = NativeRootPartStyle<NativeNumberAnimationPartState>

@Immutable
data class NativeNumberAnimationStyle(val root: NativeNumberAnimationPartStyle? = null)

@Immutable
data class NativeNumberAnimationInteractions(val root: NativeInteractions? = null)

enum class NativeTimePart { Root }

@Stable
data class NativeTimePartState(
    val part: NativeTimePart = NativeTimePart.Root,
    val state: NativePartState,
    val type: NativeTimeType,
    val unix: Boolean,
    val customFormat: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeTimePartStyle = NativeRootPartStyle<NativeTimePartState>

@Immutable
data class NativeTimeStyle(val root: NativeTimePartStyle? = null)

@Immutable
data class NativeTimeInteractions(val root: NativeInteractions? = null)

enum class NativeHighlightPart { Root }

@Stable
data class NativeHighlightPartState(
    val part: NativeHighlightPart = NativeHighlightPart.Root,
    val state: NativePartState,
    val matchCount: Int,
    val selectable: Boolean,
    val caseSensitive: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeHighlightPartStyle = NativeRootPartStyle<NativeHighlightPartState>

@Immutable
data class NativeHighlightStyle(val root: NativeHighlightPartStyle? = null)

@Immutable
data class NativeHighlightInteractions(val root: NativeInteractions? = null)

enum class NativeMarqueePart { Root }

@Stable
data class NativeMarqueePartState(
    val part: NativeMarqueePart = NativeMarqueePart.Root,
    val state: NativePartState,
    val autoFill: Boolean,
    val moving: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeMarqueePartStyle = NativeRootPartStyle<NativeMarqueePartState>

@Immutable
data class NativeMarqueeStyle(val root: NativeMarqueePartStyle? = null)

@Immutable
data class NativeMarqueeInteractions(val root: NativeInteractions? = null)

enum class NativeFlexPart { Root }

@Stable
data class NativeFlexPartState(
    val part: NativeFlexPart = NativeFlexPart.Root,
    val state: NativePartState,
    val vertical: Boolean,
    val wrap: Boolean,
    val justify: String,
    val align: String?,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeFlexPartStyle = NativeRootPartStyle<NativeFlexPartState>

@Immutable
data class NativeFlexStyle(val root: NativeFlexPartStyle? = null)

@Immutable
data class NativeFlexInteractions(val root: NativeInteractions? = null)

enum class NativeGridPart { Root }

@Stable
data class NativeGridPartState(
    val part: NativeGridPart = NativeGridPart.Root,
    val state: NativePartState,
    val columns: Int,
    val responsive: NativeGridResponsiveMode,
    val itemResponsive: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeGridPartStyle = NativeRootPartStyle<NativeGridPartState>

@Immutable
data class NativeGridStyle(val root: NativeGridPartStyle? = null)

@Immutable
data class NativeGridInteractions(val root: NativeInteractions? = null)

enum class NativeSpacePart { Root }

@Stable
data class NativeSpacePartState(
    val part: NativeSpacePart = NativeSpacePart.Root,
    val state: NativePartState,
    val vertical: Boolean,
    val wrap: Boolean,
    val inline: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeSpacePartStyle = NativeRootPartStyle<NativeSpacePartState>

@Immutable
data class NativeSpaceStyle(val root: NativeSpacePartStyle? = null)

@Immutable
data class NativeSpaceInteractions(val root: NativeInteractions? = null)

enum class NativeElementPart { Root }

@Stable
data class NativeElementPartState(
    val part: NativeElementPart = NativeElementPart.Root,
    val state: NativePartState,
    val semanticTag: String,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

typealias NativeElementPartStyle = NativeRootPartStyle<NativeElementPartState>

@Immutable
data class NativeElementStyle(val root: NativeElementPartStyle? = null)

@Immutable
data class NativeElementInteractions(val root: NativeInteractions? = null)

internal fun nativeR6PartState(
    hovered: Boolean,
    pressed: Boolean,
    enabled: Boolean = true,
    loading: Boolean = false,
    selected: Boolean = false,
): NativePartState = NativePartState(
    enabled = enabled,
    disabled = !enabled,
    loading = loading,
    hovered = hovered,
    pressed = pressed,
    selected = selected,
)

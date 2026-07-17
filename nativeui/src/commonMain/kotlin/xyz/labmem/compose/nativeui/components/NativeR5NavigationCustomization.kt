package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

enum class NativeAvatarPart { Root, Image, Content }

@Stable
data class NativeAvatarPartState(
    val part: NativeAvatarPart,
    val state: NativePartState,
    val hasImage: Boolean,
    val round: Boolean,
    val bordered: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeAvatarPartStyle {
    @Composable fun resolve(state: NativeAvatarPartState): Modifier
}

@Immutable
data class NativeAvatarStyle(
    val root: NativeAvatarPartStyle? = null,
    val image: NativeAvatarPartStyle? = null,
    val content: NativeAvatarPartStyle? = null,
)

@Immutable
data class NativeAvatarInteractions(
    val root: NativeInteractions? = null,
    val image: NativeInteractions? = null,
    val content: NativeInteractions? = null,
)

internal fun NativeAvatarStyle.resolve(part: NativeAvatarPart): NativeAvatarPartStyle? = when (part) {
    NativeAvatarPart.Root -> root
    NativeAvatarPart.Image -> image
    NativeAvatarPart.Content -> content
}

internal fun NativeAvatarInteractions.resolve(part: NativeAvatarPart): NativeInteractions? = when (part) {
    NativeAvatarPart.Root -> root
    NativeAvatarPart.Image -> image
    NativeAvatarPart.Content -> content
}

internal fun nativeAvatarPartState(
    part: NativeAvatarPart,
    hasImage: Boolean,
    round: Boolean,
    bordered: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeAvatarPartState = NativeAvatarPartState(
    part = part,
    state = NativePartState(hovered = hovered, pressed = pressed),
    hasImage = hasImage,
    round = round,
    bordered = bordered,
)

enum class NativeAvatarGroupPart { Root, Avatar, Rest }

@Stable
data class NativeAvatarGroupPartScope(
    val part: NativeAvatarGroupPart,
    val key: Any? = null,
    val index: Int? = null,
)

@Stable
data class NativeAvatarGroupPartState(
    val scope: NativeAvatarGroupPartScope,
    val state: NativePartState,
    val vertical: Boolean,
    val expanded: Boolean,
) {
    val part get() = scope.part
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeAvatarGroupPartStyle {
    @Composable fun resolve(state: NativeAvatarGroupPartState): Modifier
}

@Stable
fun interface NativeAvatarGroupPartInteractions {
    fun resolve(scope: NativeAvatarGroupPartScope): NativeInteractions?
}

@Immutable
data class NativeAvatarGroupStyle(
    val root: NativeAvatarGroupPartStyle? = null,
    val avatar: NativeAvatarGroupPartStyle? = null,
    val rest: NativeAvatarGroupPartStyle? = null,
)

@Immutable
data class NativeAvatarGroupInteractions(
    val root: NativeAvatarGroupPartInteractions? = null,
    val avatar: NativeAvatarGroupPartInteractions? = null,
    val rest: NativeAvatarGroupPartInteractions? = null,
)

internal fun NativeAvatarGroupStyle.resolve(part: NativeAvatarGroupPart): NativeAvatarGroupPartStyle? = when (part) {
    NativeAvatarGroupPart.Root -> root
    NativeAvatarGroupPart.Avatar -> avatar
    NativeAvatarGroupPart.Rest -> rest
}

internal fun NativeAvatarGroupInteractions.resolve(scope: NativeAvatarGroupPartScope): NativeInteractions? = when (scope.part) {
    NativeAvatarGroupPart.Root -> root?.resolve(scope)
    NativeAvatarGroupPart.Avatar -> avatar?.resolve(scope)
    NativeAvatarGroupPart.Rest -> rest?.resolve(scope)
}

internal fun nativeAvatarGroupPartState(
    scope: NativeAvatarGroupPartScope,
    vertical: Boolean,
    expanded: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeAvatarGroupPartState = NativeAvatarGroupPartState(
    scope = scope,
    state = NativePartState(hovered = hovered, pressed = pressed, expanded = expanded),
    vertical = vertical,
    expanded = expanded,
)

enum class NativePageHeaderPart { Root, Header, Main, Back, Avatar, Title, Subtitle, Extra, Content, Footer }

@Stable
data class NativePageHeaderPartState(
    val part: NativePageHeaderPart,
    val state: NativePartState,
    val hasBack: Boolean,
    val hasAvatar: Boolean,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativePageHeaderPartStyle {
    @Composable fun resolve(state: NativePageHeaderPartState): Modifier
}

@Immutable
data class NativePageHeaderStyle(
    val root: NativePageHeaderPartStyle? = null,
    val header: NativePageHeaderPartStyle? = null,
    val main: NativePageHeaderPartStyle? = null,
    val back: NativePageHeaderPartStyle? = null,
    val avatar: NativePageHeaderPartStyle? = null,
    val title: NativePageHeaderPartStyle? = null,
    val subtitle: NativePageHeaderPartStyle? = null,
    val extra: NativePageHeaderPartStyle? = null,
    val content: NativePageHeaderPartStyle? = null,
    val footer: NativePageHeaderPartStyle? = null,
)

@Immutable
data class NativePageHeaderInteractions(
    val root: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val main: NativeInteractions? = null,
    val back: NativeInteractions? = null,
    val avatar: NativeInteractions? = null,
    val title: NativeInteractions? = null,
    val subtitle: NativeInteractions? = null,
    val extra: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val footer: NativeInteractions? = null,
)

internal fun NativePageHeaderStyle.resolve(part: NativePageHeaderPart): NativePageHeaderPartStyle? = when (part) {
    NativePageHeaderPart.Root -> root
    NativePageHeaderPart.Header -> header
    NativePageHeaderPart.Main -> main
    NativePageHeaderPart.Back -> back
    NativePageHeaderPart.Avatar -> avatar
    NativePageHeaderPart.Title -> title
    NativePageHeaderPart.Subtitle -> subtitle
    NativePageHeaderPart.Extra -> extra
    NativePageHeaderPart.Content -> content
    NativePageHeaderPart.Footer -> footer
}

internal fun NativePageHeaderInteractions.resolve(part: NativePageHeaderPart): NativeInteractions? = when (part) {
    NativePageHeaderPart.Root -> root
    NativePageHeaderPart.Header -> header
    NativePageHeaderPart.Main -> main
    NativePageHeaderPart.Back -> back
    NativePageHeaderPart.Avatar -> avatar
    NativePageHeaderPart.Title -> title
    NativePageHeaderPart.Subtitle -> subtitle
    NativePageHeaderPart.Extra -> extra
    NativePageHeaderPart.Content -> content
    NativePageHeaderPart.Footer -> footer
}

internal fun nativePageHeaderPartState(
    part: NativePageHeaderPart,
    hasBack: Boolean,
    hasAvatar: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativePageHeaderPartState = NativePageHeaderPartState(
    part = part,
    state = NativePartState(hovered = hovered, pressed = pressed),
    hasBack = hasBack,
    hasAvatar = hasAvatar,
)

enum class NativeTagPart { Root, Leading, Content, Close }

@Stable
data class NativeTagPartState(
    val part: NativeTagPart,
    val state: NativePartState,
    val type: NativeTagType,
    val checkable: Boolean,
    val checked: Boolean,
    val closable: Boolean,
) {
    val disabled get() = state.disabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val selected get() = state.selected
}

@Stable
fun interface NativeTagPartStyle {
    @Composable fun resolve(state: NativeTagPartState): Modifier
}

@Immutable
data class NativeTagStyle(
    val root: NativeTagPartStyle? = null,
    val leading: NativeTagPartStyle? = null,
    val content: NativeTagPartStyle? = null,
    val close: NativeTagPartStyle? = null,
)

@Immutable
data class NativeTagInteractions(
    val root: NativeInteractions? = null,
    val leading: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val close: NativeInteractions? = null,
)

internal fun NativeTagStyle.resolve(part: NativeTagPart): NativeTagPartStyle? = when (part) {
    NativeTagPart.Root -> root
    NativeTagPart.Leading -> leading
    NativeTagPart.Content -> content
    NativeTagPart.Close -> close
}

internal fun NativeTagInteractions.resolve(part: NativeTagPart): NativeInteractions? = when (part) {
    NativeTagPart.Root -> root
    NativeTagPart.Leading -> leading
    NativeTagPart.Content -> content
    NativeTagPart.Close -> close
}

internal fun nativeTagPartState(
    part: NativeTagPart,
    type: NativeTagType,
    disabled: Boolean,
    checkable: Boolean,
    checked: Boolean,
    closable: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeTagPartState = NativeTagPartState(
    part = part,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        selected = checked,
    ),
    type = type,
    checkable = checkable,
    checked = checked,
    closable = closable,
)

enum class NativeAffixPart { Root }

@Stable
data class NativeAffixPartState(
    val part: NativeAffixPart,
    val state: NativePartState,
    val position: NativeAffixPosition,
    val edge: String?,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val affixed get() = state.selected
}

@Stable
fun interface NativeAffixPartStyle {
    @Composable fun resolve(state: NativeAffixPartState): Modifier
}

@Immutable
data class NativeAffixStyle(val root: NativeAffixPartStyle? = null)

@Immutable
data class NativeAffixInteractions(val root: NativeInteractions? = null)

internal fun nativeAffixPartState(
    position: NativeAffixPosition,
    edge: String?,
    affixed: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeAffixPartState = NativeAffixPartState(
    part = NativeAffixPart.Root,
    state = NativePartState(hovered = hovered, pressed = pressed, selected = affixed),
    position = position,
    edge = edge,
)

enum class NativeCarouselPart { Root, Slides, Slide, Dots, Dot, Arrows, Previous, Next }

@Stable
data class NativeCarouselPartScope(
    val part: NativeCarouselPart,
    val slideKey: Any? = null,
    val index: Int? = null,
)

@Stable
data class NativeCarouselPartState(
    val scope: NativeCarouselPartScope,
    val state: NativePartState,
    val direction: NativeCarouselDirection,
    val effect: NativeCarouselEffect,
    val dragging: Boolean,
) {
    val part get() = scope.part
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val selected get() = state.selected
}

@Stable
fun interface NativeCarouselPartStyle {
    @Composable fun resolve(state: NativeCarouselPartState): Modifier
}

@Stable
fun interface NativeCarouselPartInteractions {
    fun resolve(scope: NativeCarouselPartScope): NativeInteractions?
}

@Immutable
data class NativeCarouselStyle(
    val root: NativeCarouselPartStyle? = null,
    val slides: NativeCarouselPartStyle? = null,
    val slide: NativeCarouselPartStyle? = null,
    val dots: NativeCarouselPartStyle? = null,
    val dot: NativeCarouselPartStyle? = null,
    val arrows: NativeCarouselPartStyle? = null,
    val previous: NativeCarouselPartStyle? = null,
    val next: NativeCarouselPartStyle? = null,
)

@Immutable
data class NativeCarouselInteractions(
    val root: NativeCarouselPartInteractions? = null,
    val slides: NativeCarouselPartInteractions? = null,
    val slide: NativeCarouselPartInteractions? = null,
    val dots: NativeCarouselPartInteractions? = null,
    val dot: NativeCarouselPartInteractions? = null,
    val arrows: NativeCarouselPartInteractions? = null,
    val previous: NativeCarouselPartInteractions? = null,
    val next: NativeCarouselPartInteractions? = null,
)

internal fun NativeCarouselStyle.resolve(part: NativeCarouselPart): NativeCarouselPartStyle? = when (part) {
    NativeCarouselPart.Root -> root
    NativeCarouselPart.Slides -> slides
    NativeCarouselPart.Slide -> slide
    NativeCarouselPart.Dots -> dots
    NativeCarouselPart.Dot -> dot
    NativeCarouselPart.Arrows -> arrows
    NativeCarouselPart.Previous -> previous
    NativeCarouselPart.Next -> next
}

internal fun NativeCarouselInteractions.resolve(scope: NativeCarouselPartScope): NativeInteractions? = when (scope.part) {
    NativeCarouselPart.Root -> root?.resolve(scope)
    NativeCarouselPart.Slides -> slides?.resolve(scope)
    NativeCarouselPart.Slide -> slide?.resolve(scope)
    NativeCarouselPart.Dots -> dots?.resolve(scope)
    NativeCarouselPart.Dot -> dot?.resolve(scope)
    NativeCarouselPart.Arrows -> arrows?.resolve(scope)
    NativeCarouselPart.Previous -> previous?.resolve(scope)
    NativeCarouselPart.Next -> next?.resolve(scope)
}

internal fun nativeCarouselPartState(
    scope: NativeCarouselPartScope,
    direction: NativeCarouselDirection,
    effect: NativeCarouselEffect,
    dragging: Boolean,
    disabled: Boolean = false,
    selected: Boolean = false,
    focused: Boolean = false,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeCarouselPartState = NativeCarouselPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = selected,
    ),
    direction = direction,
    effect = effect,
    dragging = dragging,
)

enum class NativeCollapsePart { Root, Item, Header, Arrow, HeaderExtra, Content }

@Stable
data class NativeCollapsePartScope(val part: NativeCollapsePart, val name: Any? = null)

@Stable
data class NativeCollapsePartState(
    val scope: NativeCollapsePartScope,
    val state: NativePartState,
    val accordion: Boolean,
) {
    val part get() = scope.part
    val disabled get() = state.disabled
    val expanded get() = state.expanded
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeCollapsePartStyle {
    @Composable fun resolve(state: NativeCollapsePartState): Modifier
}

@Stable
fun interface NativeCollapsePartInteractions {
    fun resolve(scope: NativeCollapsePartScope): NativeInteractions?
}

@Immutable
data class NativeCollapseStyle(
    val root: NativeCollapsePartStyle? = null,
    val item: NativeCollapsePartStyle? = null,
    val header: NativeCollapsePartStyle? = null,
    val arrow: NativeCollapsePartStyle? = null,
    val headerExtra: NativeCollapsePartStyle? = null,
    val content: NativeCollapsePartStyle? = null,
)

@Immutable
data class NativeCollapseInteractions(
    val root: NativeCollapsePartInteractions? = null,
    val item: NativeCollapsePartInteractions? = null,
    val header: NativeCollapsePartInteractions? = null,
    val arrow: NativeCollapsePartInteractions? = null,
    val headerExtra: NativeCollapsePartInteractions? = null,
    val content: NativeCollapsePartInteractions? = null,
)

internal fun NativeCollapseStyle.resolve(part: NativeCollapsePart): NativeCollapsePartStyle? = when (part) {
    NativeCollapsePart.Root -> root
    NativeCollapsePart.Item -> item
    NativeCollapsePart.Header -> header
    NativeCollapsePart.Arrow -> arrow
    NativeCollapsePart.HeaderExtra -> headerExtra
    NativeCollapsePart.Content -> content
}

internal fun NativeCollapseInteractions.resolve(scope: NativeCollapsePartScope): NativeInteractions? = when (scope.part) {
    NativeCollapsePart.Root -> root?.resolve(scope)
    NativeCollapsePart.Item -> item?.resolve(scope)
    NativeCollapsePart.Header -> header?.resolve(scope)
    NativeCollapsePart.Arrow -> arrow?.resolve(scope)
    NativeCollapsePart.HeaderExtra -> headerExtra?.resolve(scope)
    NativeCollapsePart.Content -> content?.resolve(scope)
}

internal fun nativeCollapsePartState(
    scope: NativeCollapsePartScope,
    accordion: Boolean,
    disabled: Boolean,
    expanded: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeCollapsePartState = NativeCollapsePartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        expanded = expanded,
        selected = expanded,
    ),
    accordion = accordion,
)

enum class NativeFloatButtonPart { Root, Body, Icon, Description, Close, Menu }

@Stable
data class NativeFloatButtonPartState(
    val part: NativeFloatButtonPart,
    val state: NativePartState,
    val type: NativeFloatButtonType,
    val shape: NativeFloatButtonShape,
    val menuOpen: Boolean,
) {
    val disabled get() = state.disabled
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val expanded get() = state.expanded
}

@Stable
fun interface NativeFloatButtonPartStyle {
    @Composable fun resolve(state: NativeFloatButtonPartState): Modifier
}

@Immutable
data class NativeFloatButtonStyle(
    val root: NativeFloatButtonPartStyle? = null,
    val body: NativeFloatButtonPartStyle? = null,
    val icon: NativeFloatButtonPartStyle? = null,
    val description: NativeFloatButtonPartStyle? = null,
    val close: NativeFloatButtonPartStyle? = null,
    val menu: NativeFloatButtonPartStyle? = null,
)

@Immutable
data class NativeFloatButtonInteractions(
    val root: NativeInteractions? = null,
    val body: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
    val description: NativeInteractions? = null,
    val close: NativeInteractions? = null,
    val menu: NativeInteractions? = null,
)

internal fun NativeFloatButtonStyle.resolve(part: NativeFloatButtonPart): NativeFloatButtonPartStyle? = when (part) {
    NativeFloatButtonPart.Root -> root
    NativeFloatButtonPart.Body -> body
    NativeFloatButtonPart.Icon -> icon
    NativeFloatButtonPart.Description -> description
    NativeFloatButtonPart.Close -> close
    NativeFloatButtonPart.Menu -> menu
}

internal fun NativeFloatButtonInteractions.resolve(part: NativeFloatButtonPart): NativeInteractions? = when (part) {
    NativeFloatButtonPart.Root -> root
    NativeFloatButtonPart.Body -> body
    NativeFloatButtonPart.Icon -> icon
    NativeFloatButtonPart.Description -> description
    NativeFloatButtonPart.Close -> close
    NativeFloatButtonPart.Menu -> menu
}

internal fun nativeFloatButtonPartState(
    part: NativeFloatButtonPart,
    type: NativeFloatButtonType,
    shape: NativeFloatButtonShape,
    menuOpen: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeFloatButtonPartState = NativeFloatButtonPartState(
    part = part,
    state = NativePartState(
        hovered = hovered,
        pressed = pressed,
        expanded = menuOpen,
    ),
    type = type,
    shape = shape,
    menuOpen = menuOpen,
)

enum class NativeAnchorPart { Root, Rail, Indicator, Background, Link }

@Stable
data class NativeAnchorPartScope(
    val part: NativeAnchorPart,
    val key: Any? = null,
    val href: String? = null,
    val level: Int? = null,
)

@Stable
data class NativeAnchorPartState(
    val scope: NativeAnchorPartScope,
    val state: NativePartState,
    val type: NativeAnchorType,
) {
    val part get() = scope.part
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val selected get() = state.selected
}

@Stable
fun interface NativeAnchorPartStyle {
    @Composable fun resolve(state: NativeAnchorPartState): Modifier
}

@Stable
fun interface NativeAnchorPartInteractions {
    fun resolve(scope: NativeAnchorPartScope): NativeInteractions?
}

@Immutable
data class NativeAnchorStyle(
    val root: NativeAnchorPartStyle? = null,
    val rail: NativeAnchorPartStyle? = null,
    val indicator: NativeAnchorPartStyle? = null,
    val background: NativeAnchorPartStyle? = null,
    val link: NativeAnchorPartStyle? = null,
)

@Immutable
data class NativeAnchorInteractions(
    val root: NativeAnchorPartInteractions? = null,
    val rail: NativeAnchorPartInteractions? = null,
    val indicator: NativeAnchorPartInteractions? = null,
    val background: NativeAnchorPartInteractions? = null,
    val link: NativeAnchorPartInteractions? = null,
)

internal fun NativeAnchorStyle.resolve(part: NativeAnchorPart): NativeAnchorPartStyle? = when (part) {
    NativeAnchorPart.Root -> root
    NativeAnchorPart.Rail -> rail
    NativeAnchorPart.Indicator -> indicator
    NativeAnchorPart.Background -> background
    NativeAnchorPart.Link -> link
}

internal fun NativeAnchorInteractions.resolve(scope: NativeAnchorPartScope): NativeInteractions? = when (scope.part) {
    NativeAnchorPart.Root -> root?.resolve(scope)
    NativeAnchorPart.Rail -> rail?.resolve(scope)
    NativeAnchorPart.Indicator -> indicator?.resolve(scope)
    NativeAnchorPart.Background -> background?.resolve(scope)
    NativeAnchorPart.Link -> link?.resolve(scope)
}

internal fun nativeAnchorPartState(
    scope: NativeAnchorPartScope,
    type: NativeAnchorType,
    active: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeAnchorPartState = NativeAnchorPartState(
    scope = scope,
    state = NativePartState(
        hovered = hovered,
        pressed = pressed,
        selected = active,
    ),
    type = type,
)

enum class NativeBackTopPart { Root, Button, Content }

@Stable
data class NativeBackTopPartState(
    val part: NativeBackTopPart,
    val state: NativePartState,
    val position: NativeBackTopPosition,
) {
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val expanded get() = state.expanded
}

@Stable
fun interface NativeBackTopPartStyle {
    @Composable fun resolve(state: NativeBackTopPartState): Modifier
}

@Immutable
data class NativeBackTopStyle(
    val root: NativeBackTopPartStyle? = null,
    val button: NativeBackTopPartStyle? = null,
    val content: NativeBackTopPartStyle? = null,
)

@Immutable
data class NativeBackTopInteractions(
    val root: NativeInteractions? = null,
    val button: NativeInteractions? = null,
    val content: NativeInteractions? = null,
)

internal fun NativeBackTopStyle.resolve(part: NativeBackTopPart): NativeBackTopPartStyle? = when (part) {
    NativeBackTopPart.Root -> root
    NativeBackTopPart.Button -> button
    NativeBackTopPart.Content -> content
}

internal fun NativeBackTopInteractions.resolve(part: NativeBackTopPart): NativeInteractions? = when (part) {
    NativeBackTopPart.Root -> root
    NativeBackTopPart.Button -> button
    NativeBackTopPart.Content -> content
}

internal fun nativeBackTopPartState(
    part: NativeBackTopPart,
    position: NativeBackTopPosition,
    visible: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeBackTopPartState = NativeBackTopPartState(
    part = part,
    state = NativePartState(hovered = hovered, pressed = pressed, expanded = visible),
    position = position,
)

enum class NativeBreadcrumbPart { Root, Item, Link, Separator }

@Stable
data class NativeBreadcrumbPartScope(val part: NativeBreadcrumbPart, val index: Int? = null)

@Stable
data class NativeBreadcrumbPartState(
    val scope: NativeBreadcrumbPartScope,
    val state: NativePartState,
    val last: Boolean,
    val routeActive: Boolean,
) {
    val part get() = scope.part
    val hovered get() = state.hovered
    val pressed get() = state.pressed
    val selected get() = state.selected
}

@Stable
fun interface NativeBreadcrumbPartStyle {
    @Composable fun resolve(state: NativeBreadcrumbPartState): Modifier
}

@Stable
fun interface NativeBreadcrumbPartInteractions {
    fun resolve(scope: NativeBreadcrumbPartScope): NativeInteractions?
}

@Immutable
data class NativeBreadcrumbStyle(
    val root: NativeBreadcrumbPartStyle? = null,
    val item: NativeBreadcrumbPartStyle? = null,
    val link: NativeBreadcrumbPartStyle? = null,
    val separator: NativeBreadcrumbPartStyle? = null,
)

@Immutable
data class NativeBreadcrumbInteractions(
    val root: NativeBreadcrumbPartInteractions? = null,
    val item: NativeBreadcrumbPartInteractions? = null,
    val link: NativeBreadcrumbPartInteractions? = null,
    val separator: NativeBreadcrumbPartInteractions? = null,
)

internal fun NativeBreadcrumbStyle.resolve(part: NativeBreadcrumbPart): NativeBreadcrumbPartStyle? = when (part) {
    NativeBreadcrumbPart.Root -> root
    NativeBreadcrumbPart.Item -> item
    NativeBreadcrumbPart.Link -> link
    NativeBreadcrumbPart.Separator -> separator
}

internal fun NativeBreadcrumbInteractions.resolve(scope: NativeBreadcrumbPartScope): NativeInteractions? = when (scope.part) {
    NativeBreadcrumbPart.Root -> root?.resolve(scope)
    NativeBreadcrumbPart.Item -> item?.resolve(scope)
    NativeBreadcrumbPart.Link -> link?.resolve(scope)
    NativeBreadcrumbPart.Separator -> separator?.resolve(scope)
}

internal fun nativeBreadcrumbPartState(
    scope: NativeBreadcrumbPartScope,
    last: Boolean,
    routeActive: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeBreadcrumbPartState = NativeBreadcrumbPartState(
    scope = scope,
    state = NativePartState(
        hovered = hovered,
        pressed = pressed,
        selected = last || routeActive,
    ),
    last = last,
    routeActive = routeActive,
)

enum class NativePaginationPart { Root, Prefix, Item, SizePicker, QuickJumper, Suffix }

@Stable
data class NativePaginationPartScope(
    val part: NativePaginationPart,
    val itemType: NativePaginationItemType? = null,
    val page: Int? = null,
)

@Stable
data class NativePaginationPartState(
    val scope: NativePaginationPartScope,
    val state: NativePartState,
    val simple: Boolean,
) {
    val part get() = scope.part
    val disabled get() = state.disabled
    val selected get() = state.selected
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativePaginationPartStyle {
    @Composable fun resolve(state: NativePaginationPartState): Modifier
}

@Stable
fun interface NativePaginationPartInteractions {
    fun resolve(scope: NativePaginationPartScope): NativeInteractions?
}

@Immutable
data class NativePaginationStyle(
    val root: NativePaginationPartStyle? = null,
    val prefix: NativePaginationPartStyle? = null,
    val item: NativePaginationPartStyle? = null,
    val sizePicker: NativePaginationPartStyle? = null,
    val quickJumper: NativePaginationPartStyle? = null,
    val suffix: NativePaginationPartStyle? = null,
)

@Immutable
data class NativePaginationInteractions(
    val root: NativePaginationPartInteractions? = null,
    val prefix: NativePaginationPartInteractions? = null,
    val item: NativePaginationPartInteractions? = null,
    val sizePicker: NativePaginationPartInteractions? = null,
    val quickJumper: NativePaginationPartInteractions? = null,
    val suffix: NativePaginationPartInteractions? = null,
)

internal fun NativePaginationStyle.resolve(part: NativePaginationPart): NativePaginationPartStyle? = when (part) {
    NativePaginationPart.Root -> root
    NativePaginationPart.Prefix -> prefix
    NativePaginationPart.Item -> item
    NativePaginationPart.SizePicker -> sizePicker
    NativePaginationPart.QuickJumper -> quickJumper
    NativePaginationPart.Suffix -> suffix
}

internal fun NativePaginationInteractions.resolve(scope: NativePaginationPartScope): NativeInteractions? = when (scope.part) {
    NativePaginationPart.Root -> root?.resolve(scope)
    NativePaginationPart.Prefix -> prefix?.resolve(scope)
    NativePaginationPart.Item -> item?.resolve(scope)
    NativePaginationPart.SizePicker -> sizePicker?.resolve(scope)
    NativePaginationPart.QuickJumper -> quickJumper?.resolve(scope)
    NativePaginationPart.Suffix -> suffix?.resolve(scope)
}

internal fun nativePaginationPartState(
    scope: NativePaginationPartScope,
    simple: Boolean,
    disabled: Boolean,
    selected: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativePaginationPartState = NativePaginationPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        selected = selected,
    ),
    simple = simple,
)

enum class NativeStepsPart { Root, Item, Indicator, Title, Description, Separator }

@Stable
data class NativeStepsPartScope(val part: NativeStepsPart, val index: Int? = null)

@Stable
data class NativeStepsPartState(
    val scope: NativeStepsPartScope,
    val state: NativePartState,
    val status: NativeStepStatus,
    val vertical: Boolean,
) {
    val part get() = scope.part
    val disabled get() = state.disabled
    val selected get() = state.selected
    val hovered get() = state.hovered
    val pressed get() = state.pressed
}

@Stable
fun interface NativeStepsPartStyle {
    @Composable fun resolve(state: NativeStepsPartState): Modifier
}

@Stable
fun interface NativeStepsPartInteractions {
    fun resolve(scope: NativeStepsPartScope): NativeInteractions?
}

@Immutable
data class NativeStepsStyle(
    val root: NativeStepsPartStyle? = null,
    val item: NativeStepsPartStyle? = null,
    val indicator: NativeStepsPartStyle? = null,
    val title: NativeStepsPartStyle? = null,
    val description: NativeStepsPartStyle? = null,
    val separator: NativeStepsPartStyle? = null,
)

@Immutable
data class NativeStepsInteractions(
    val root: NativeStepsPartInteractions? = null,
    val item: NativeStepsPartInteractions? = null,
    val indicator: NativeStepsPartInteractions? = null,
    val title: NativeStepsPartInteractions? = null,
    val description: NativeStepsPartInteractions? = null,
    val separator: NativeStepsPartInteractions? = null,
)

internal fun NativeStepsStyle.resolve(part: NativeStepsPart): NativeStepsPartStyle? = when (part) {
    NativeStepsPart.Root -> root
    NativeStepsPart.Item -> item
    NativeStepsPart.Indicator -> indicator
    NativeStepsPart.Title -> title
    NativeStepsPart.Description -> description
    NativeStepsPart.Separator -> separator
}

internal fun NativeStepsInteractions.resolve(scope: NativeStepsPartScope): NativeInteractions? = when (scope.part) {
    NativeStepsPart.Root -> root?.resolve(scope)
    NativeStepsPart.Item -> item?.resolve(scope)
    NativeStepsPart.Indicator -> indicator?.resolve(scope)
    NativeStepsPart.Title -> title?.resolve(scope)
    NativeStepsPart.Description -> description?.resolve(scope)
    NativeStepsPart.Separator -> separator?.resolve(scope)
}

internal fun nativeStepsPartState(
    scope: NativeStepsPartScope,
    status: NativeStepStatus,
    vertical: Boolean,
    disabled: Boolean,
    selected: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
): NativeStepsPartState = NativeStepsPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        selected = selected,
    ),
    status = status,
    vertical = vertical,
)

package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import kotlin.test.*

class NativeR5NavigationCustomizationTest {
    @Test
    fun styleResolversCoverNavigationFamilies() {
        val avatar = NativeAvatarPartStyle { Modifier }
        val avatarGroup = NativeAvatarGroupPartStyle { Modifier }
        val pageHeader = NativePageHeaderPartStyle { Modifier }
        val tag = NativeTagPartStyle { Modifier }
        val carousel = NativeCarouselPartStyle { Modifier }
        val collapse = NativeCollapsePartStyle { Modifier }
        val floatButton = NativeFloatButtonPartStyle { Modifier }
        val anchor = NativeAnchorPartStyle { Modifier }
        val backTop = NativeBackTopPartStyle { Modifier }
        val breadcrumb = NativeBreadcrumbPartStyle { Modifier }
        val pagination = NativePaginationPartStyle { Modifier }
        val steps = NativeStepsPartStyle { Modifier }

        assertSame(avatar, NativeAvatarStyle(image = avatar).resolve(NativeAvatarPart.Image))
        assertSame(avatarGroup, NativeAvatarGroupStyle(rest = avatarGroup).resolve(NativeAvatarGroupPart.Rest))
        assertSame(pageHeader, NativePageHeaderStyle(footer = pageHeader).resolve(NativePageHeaderPart.Footer))
        assertSame(tag, NativeTagStyle(close = tag).resolve(NativeTagPart.Close))
        assertSame(carousel, NativeCarouselStyle(dot = carousel).resolve(NativeCarouselPart.Dot))
        assertSame(collapse, NativeCollapseStyle(headerExtra = collapse).resolve(NativeCollapsePart.HeaderExtra))
        assertSame(floatButton, NativeFloatButtonStyle(menu = floatButton).resolve(NativeFloatButtonPart.Menu))
        assertSame(anchor, NativeAnchorStyle(link = anchor).resolve(NativeAnchorPart.Link))
        assertSame(backTop, NativeBackTopStyle(content = backTop).resolve(NativeBackTopPart.Content))
        assertSame(breadcrumb, NativeBreadcrumbStyle(separator = breadcrumb).resolve(NativeBreadcrumbPart.Separator))
        assertSame(pagination, NativePaginationStyle(quickJumper = pagination).resolve(NativePaginationPart.QuickJumper))
        assertSame(steps, NativeStepsStyle(separator = steps).resolve(NativeStepsPart.Separator))
        assertNull(NativeAffixStyle().root)
    }

    @Test
    fun repeatedResolversReceiveExactIdentity() {
        val scopes = mutableListOf<Any>()
        val fixed = NativeInteractions(onClick = {})
        val avatar = NativeAvatarGroupPartScope(NativeAvatarGroupPart.Avatar, key = "user-4", index = 3)
        val carousel = NativeCarouselPartScope(NativeCarouselPart.Slide, index = 2)
        val collapse = NativeCollapsePartScope(NativeCollapsePart.Header, name = "advanced")
        val anchor = NativeAnchorPartScope(NativeAnchorPart.Link, key = "api", href = "#api", level = 1)
        val breadcrumb = NativeBreadcrumbPartScope(NativeBreadcrumbPart.Link, index = 2)
        val pagination = NativePaginationPartScope(NativePaginationPart.Item, itemType = NativePaginationItemType.Page, page = 7)
        val steps = NativeStepsPartScope(NativeStepsPart.Item, index = 3)

        assertSame(fixed, NativeAvatarGroupInteractions(avatar = NativeAvatarGroupPartInteractions { scopes += it; fixed }).resolve(avatar))
        assertSame(fixed, NativeCarouselInteractions(slide = NativeCarouselPartInteractions { scopes += it; fixed }).resolve(carousel))
        assertSame(fixed, NativeCollapseInteractions(header = NativeCollapsePartInteractions { scopes += it; fixed }).resolve(collapse))
        assertSame(fixed, NativeAnchorInteractions(link = NativeAnchorPartInteractions { scopes += it; fixed }).resolve(anchor))
        assertSame(fixed, NativeBreadcrumbInteractions(link = NativeBreadcrumbPartInteractions { scopes += it; fixed }).resolve(breadcrumb))
        assertSame(fixed, NativePaginationInteractions(item = NativePaginationPartInteractions { scopes += it; fixed }).resolve(pagination))
        assertSame(fixed, NativeStepsInteractions(item = NativeStepsPartInteractions { scopes += it; fixed }).resolve(steps))
        assertEquals(listOf(avatar, carousel, collapse, anchor, breadcrumb, pagination, steps), scopes)
    }

    @Test
    fun statesExposeNavigationStatusWithoutBusinessText() {
        val carousel = nativeCarouselPartState(
            scope = NativeCarouselPartScope(NativeCarouselPart.Dot, index = 2),
            direction = NativeCarouselDirection.Horizontal,
            effect = NativeCarouselEffect.Slide,
            dragging = false,
            selected = true,
            hovered = true,
            pressed = true,
        )
        val collapse = nativeCollapsePartState(
            scope = NativeCollapsePartScope(NativeCollapsePart.Item, name = "stable"),
            accordion = true,
            expanded = true,
            disabled = false,
        )
        val pagination = nativePaginationPartState(
            scope = NativePaginationPartScope(NativePaginationPart.Item, itemType = NativePaginationItemType.Page, page = 4),
            simple = false,
            disabled = false,
            selected = true,
        )
        val steps = nativeStepsPartState(
            scope = NativeStepsPartScope(NativeStepsPart.Item, index = 2),
            status = NativeStepStatus.Process,
            vertical = true,
            disabled = false,
            selected = true,
        )

        assertEquals(2, carousel.scope.index)
        assertTrue(carousel.selected && carousel.hovered && carousel.pressed)
        assertEquals("stable", collapse.scope.name)
        assertTrue(collapse.expanded)
        assertEquals(4, pagination.scope.page)
        assertTrue(pagination.selected)
        assertEquals(NativeStepStatus.Process, steps.status)
        assertTrue(steps.vertical)
    }

    @Test
    fun navigationClickRunsBuiltInBeforePartAndRoot() {
        val calls = mutableListOf<String>()
        val root = NativePaginationPartScope(NativePaginationPart.Root)
        val item = NativePaginationPartScope(NativePaginationPart.Item, itemType = NativePaginationItemType.Page, page = 3)
        val dispatcher = NativePartInteractionDispatcher(root).apply {
            resolveInteractions = { scope ->
                when (scope) {
                    item -> NativeInteractions(onClick = { calls += "item" })
                    root -> NativeInteractions(onClick = { calls += "root" })
                    else -> null
                }
            }
        }
        dispatcher.tracker.rememberPrimary(pointerSnapshot(item))
        dispatcher.performClick(item) { calls += "page-update" }
        assertEquals(listOf("page-update", "item", "root"), calls)

        calls.clear()
        dispatcher.resolveInteractions = { scope ->
            when (scope) {
                item -> NativeInteractions(onClick = { calls += "item"; it.consume() })
                root -> NativeInteractions(onClick = { calls += "root" })
                else -> null
            }
        }
        dispatcher.tracker.rememberPrimary(pointerSnapshot(item))
        dispatcher.performClick(item) { calls += "page-update" }
        assertEquals(listOf("page-update", "item"), calls)
    }

    private fun <P : Any> pointerSnapshot(part: P) = NativePartPointerSnapshot(
        part = part,
        position = Offset.Zero,
        button = NativePointerButton.Primary,
        modifiers = NativeKeyModifiers(),
    )
}

package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class NativeR6StructuredCustomizationTest {
    @Test
    fun styleResolversCoverStructuredFamilies() {
        val divider = NativeDividerPartStyle { Modifier }
        val empty = NativeEmptyPartStyle { Modifier }
        val log = NativeLogPartStyle { Modifier }
        val qrCode = NativeQRCodePartStyle { Modifier }
        val statistic = NativeStatisticPartStyle { Modifier }
        val thing = NativeThingPartStyle { Modifier }
        val badge = NativeBadgePartStyle { Modifier }
        val progress = NativeProgressPartStyle { Modifier }
        val result = NativeResultPartStyle { Modifier }
        val skeleton = NativeSkeletonPartStyle { Modifier }
        val layout = NativeLayoutPartStyle { Modifier }

        assertSame(divider, NativeDividerStyle(title = divider).resolve(NativeDividerPart.Title))
        assertSame(empty, NativeEmptyStyle(extra = empty).resolve(NativeEmptyPart.Extra))
        assertSame(log, NativeLogStyle(loader = log).resolve(NativeLogPart.Loader))
        assertSame(qrCode, NativeQRCodeStyle(icon = qrCode).resolve(NativeQRCodePart.Icon))
        assertSame(statistic, NativeStatisticStyle(suffix = statistic).resolve(NativeStatisticPart.Suffix))
        assertSame(thing, NativeThingStyle(action = thing).resolve(NativeThingPart.Action))
        assertSame(badge, NativeBadgeStyle(badge = badge).resolve(NativeBadgePart.Badge))
        assertSame(progress, NativeProgressStyle(fill = progress).resolve(NativeProgressPart.Fill))
        assertSame(result, NativeResultStyle(footer = result).resolve(NativeResultPart.Footer))
        assertSame(skeleton, NativeSkeletonStyle(item = skeleton).resolve(NativeSkeletonPart.Item))
        assertSame(layout, NativeLayoutStyle(trigger = layout).resolve(NativeLayoutPart.Trigger))
    }

    @Test
    fun repeatedResolversReceiveStableIndexIdentity() {
        val seen = mutableListOf<Any>()
        val fixed = NativeInteractions(onClick = {})
        val progressScope = NativeProgressPartScope(NativeProgressPart.Rail, index = 2)
        val skeletonScope = NativeSkeletonPartScope(NativeSkeletonPart.Item, index = 4)

        assertSame(
            fixed,
            NativeProgressInteractions(
                rail = NativeProgressPartInteractions { seen += it; fixed },
            ).resolve(progressScope),
        )
        assertSame(
            fixed,
            NativeSkeletonInteractions(
                item = NativeSkeletonPartInteractions { seen += it; fixed },
            ).resolve(skeletonScope),
        )
        assertEquals(listOf(progressScope, skeletonScope), seen)
    }

    @Test
    fun statesExposeStructureWithoutBusinessContent() {
        val qrCode = NativeQRCodePartState(
            part = NativeQRCodePart.Code,
            state = NativePartState(),
            type = NativeQRCodeType.Canvas,
            errorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.H,
            hasIcon = true,
        )
        val log = NativeLogPartState(
            part = NativeLogPart.Content,
            state = NativePartState(loading = true),
            rows = 12,
            lineCount = 40,
            scrollable = true,
        )
        val layout = NativeLayoutPartState(
            part = NativeLayoutPart.Sider,
            state = NativePartState(selected = true),
            position = NativeLayoutPosition.Static,
            scrollable = true,
            collapsed = true,
        )

        assertTrue(qrCode.hasIcon)
        assertEquals(NativeQRCodeErrorCorrectionLevel.H, qrCode.errorCorrectionLevel)
        assertTrue(log.loading && log.scrollable)
        assertEquals(40, log.lineCount)
        assertTrue(layout.collapsed && layout.state.selected)
    }

    @Test
    fun structuredClickRunsBuiltInThenHitPartThenRoot() {
        val calls = mutableListOf<String>()
        val root = NativeLayoutPart.Root
        val trigger = NativeLayoutPart.Trigger
        val dispatcher = NativePartInteractionDispatcher(root).apply {
            resolveInteractions = { part ->
                when (part) {
                    trigger -> NativeInteractions(onClick = { calls += "trigger" })
                    root -> NativeInteractions(onClick = { calls += "root" })
                    else -> null
                }
            }
        }
        dispatcher.tracker.rememberPrimary(pointerSnapshot(trigger))
        dispatcher.performClick(trigger) { calls += "collapse" }
        assertEquals(listOf("collapse", "trigger", "root"), calls)

        calls.clear()
        dispatcher.resolveInteractions = { part ->
            when (part) {
                trigger -> NativeInteractions(onClick = { calls += "trigger"; it.consume() })
                root -> NativeInteractions(onClick = { calls += "root" })
                else -> null
            }
        }
        dispatcher.tracker.rememberPrimary(pointerSnapshot(trigger))
        dispatcher.performClick(trigger) { calls += "collapse" }
        assertEquals(listOf("collapse", "trigger"), calls)
    }

    private fun <P : Any> pointerSnapshot(part: P) = NativePartPointerSnapshot(
        part = part,
        position = Offset.Zero,
        button = NativePointerButton.Primary,
        modifiers = NativeKeyModifiers(),
    )
}

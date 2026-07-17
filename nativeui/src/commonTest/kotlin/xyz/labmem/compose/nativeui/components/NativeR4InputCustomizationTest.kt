package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import kotlin.test.*

class NativeR4InputCustomizationTest {
    @Test
    fun styleResolversCoverAllR4InputFamilies() {
        val dynamicInput = NativeDynamicInputPartStyle { Modifier }
        val dynamicTags = NativeDynamicTagsPartStyle { Modifier }
        val form = NativeFormPartStyle { Modifier }
        val inputNumber = NativeInputNumberPartStyle { Modifier }
        val inputOtp = NativeInputOtpPartStyle { Modifier }
        val rate = NativeRatePartStyle { Modifier }
        val slider = NativeSliderPartStyle { Modifier }
        val upload = NativeUploadPartStyle { Modifier }

        assertSame(dynamicInput, NativeDynamicInputStyle(add = dynamicInput).resolve(NativeDynamicInputPart.Add))
        assertSame(dynamicTags, NativeDynamicTagsStyle(tag = dynamicTags).resolve(NativeDynamicTagsPart.Tag))
        assertSame(form, NativeFormStyle(feedback = form).resolve(NativeFormPart.Feedback))
        assertSame(inputNumber, NativeInputNumberStyle(minus = inputNumber).resolve(NativeInputNumberPart.Minus))
        assertSame(inputOtp, NativeInputOtpStyle(cell = inputOtp).resolve(NativeInputOtpPart.Cell))
        assertSame(rate, NativeRateStyle(icon = rate).resolve(NativeRatePart.Icon))
        assertSame(slider, NativeSliderStyle(markLabel = slider).resolve(NativeSliderPart.MarkLabel))
        assertSame(upload, NativeUploadStyle(progress = upload).resolve(NativeUploadPart.Progress))
    }

    @Test
    fun repeatedResolversReceiveExactStableIdentity() {
        val scopes = mutableListOf<Any>()
        val dynamicInputScope = NativeDynamicInputPartScope(NativeDynamicInputPart.Remove, "row-7", 2)
        val dynamicTagsScope = NativeDynamicTagsPartScope(NativeDynamicTagsPart.Tag, 1, "tag-compose")
        val formIdentity = NativeFormItemIdentity()
        val formScope = NativeFormPartScope(NativeFormPart.Label, "user.name", formIdentity)
        val inputOtpScope = NativeInputOtpPartScope(NativeInputOtpPart.Cell, 3)
        val rateScope = NativeRatePartScope(NativeRatePart.Icon, 4)
        val sliderScope = NativeSliderPartScope(NativeSliderPart.Thumb, 1, 75f)
        val uploadScope = NativeUploadPartScope(NativeUploadPart.Action, "file-42", NativeUploadAction.Retry)
        val inputNumberInteraction = NativeInteractions(onClick = {})

        assertTrue(
            NativeDynamicInputInteractions(
                remove = NativeDynamicInputPartInteractions { scopes += it; NativeInteractions(onClick = {}) },
            ).resolve(dynamicInputScope)?.onClick != null,
        )
        assertTrue(
            NativeDynamicTagsInteractions(
                tag = NativeDynamicTagsPartInteractions { scopes += it; NativeInteractions(onClick = {}) },
            ).resolve(dynamicTagsScope)?.onClick != null,
        )
        assertTrue(
            NativeFormInteractions(
                label = NativeFormPartInteractions { scopes += it; NativeInteractions(onClick = {}) },
            ).resolve(formScope)?.onClick != null,
        )
        assertTrue(
            NativeInputOtpInteractions(
                cell = NativeInputOtpPartInteractions { scopes += it; NativeInteractions(onClick = {}) },
            ).resolve(inputOtpScope)?.onClick != null,
        )
        assertTrue(
            NativeRateInteractions(
                icon = NativeRatePartInteractions { scopes += it; NativeInteractions(onClick = {}) },
            ).resolve(rateScope)?.onClick != null,
        )
        assertTrue(
            NativeSliderInteractions(
                thumb = NativeSliderPartInteractions { scopes += it; NativeInteractions(onClick = {}) },
            ).resolve(sliderScope)?.onClick != null,
        )
        assertTrue(
            NativeUploadInteractions(
                action = NativeUploadPartInteractions { scopes += it; NativeInteractions(onClick = {}) },
            ).resolve(uploadScope)?.onClick != null,
        )

        assertEquals(
            listOf(
                dynamicInputScope,
                dynamicTagsScope,
                formScope,
                inputOtpScope,
                rateScope,
                sliderScope,
                uploadScope,
            ),
            scopes,
        )
        assertSame(inputNumberInteraction, NativeInputNumberInteractions(add = inputNumberInteraction).resolve(NativeInputNumberPart.Add))
    }

    @Test
    fun dynamicInputAndTagsStatesExposeBusinessIdentityAndBounds() {
        val inputState = nativeDynamicInputPartState(
            scope = NativeDynamicInputPartScope(NativeDynamicInputPart.MoveDown, "row-9", 4),
            disabled = false,
            hovered = true,
            pressed = true,
            insertionDisabled = true,
            removeDisabled = false,
        )
        val tagsState = nativeDynamicTagsPartState(
            scope = NativeDynamicTagsPartScope(NativeDynamicTagsPart.Tag, 2, "tag-nativeui"),
            disabled = false,
            focused = true,
            selected = true,
            active = true,
            maxReached = true,
        )

        assertEquals("row-9", inputState.rowKey)
        assertEquals(4, inputState.index)
        assertTrue(inputState.hovered)
        assertTrue(inputState.pressed)
        assertTrue(inputState.insertionDisabled)
        assertFalse(inputState.removeDisabled)
        assertEquals("tag-nativeui", tagsState.tagKey)
        assertEquals(2, tagsState.index)
        assertTrue(tagsState.focused)
        assertTrue(tagsState.selected)
        assertTrue(tagsState.active)
        assertTrue(tagsState.maxReached)
    }

    @Test
    fun formStylesMergeByPartAndAnonymousIdentityRemainsDistinctFromPath() {
        val outerLabel = NativeFormPartStyle { Modifier }
        val outerFeedback = NativeFormPartStyle { Modifier }
        val itemLabel = NativeFormPartStyle { Modifier }
        val outerItemInteraction = NativeFormPartInteractions { NativeInteractions(onClick = {}) }
        val itemFeedbackInteraction = NativeFormPartInteractions { NativeInteractions(onClick = {}) }
        val mergedStyle = NativeFormStyle(label = outerLabel, feedback = outerFeedback)
            .merge(NativeFormStyle(label = itemLabel))
        val mergedInteractions = NativeFormInteractions(item = outerItemInteraction)
            .merge(NativeFormInteractions(feedback = itemFeedbackInteraction))
        val anonymousIdentity = NativeFormItemIdentity()
        val pathScope = NativeFormPartScope(NativeFormPart.Item, path = "profile.email")
        val anonymousScope = NativeFormPartScope(NativeFormPart.Item, itemIdentity = anonymousIdentity)
        val state = nativeFormPartState(
            scope = pathScope,
            disabled = false,
            validationStatus = NativeFormValidationStatus.Warning,
            required = true,
            size = NativeSize.Large,
        )

        assertSame(itemLabel, mergedStyle.resolve(NativeFormPart.Label))
        assertSame(outerFeedback, mergedStyle.resolve(NativeFormPart.Feedback))
        assertTrue(mergedInteractions.resolve(pathScope)?.onClick != null)
        assertTrue(
            mergedInteractions.resolve(
                NativeFormPartScope(NativeFormPart.Feedback, itemIdentity = anonymousIdentity),
            )?.onClick != null,
        )
        assertEquals("profile.email", state.path)
        assertEquals(NativeFormValidationStatus.Warning, state.validationStatus)
        assertTrue(state.required)
        assertEquals(NativeSize.Large, state.size)
        assertEquals(null, pathScope.itemIdentity)
        assertSame(anonymousIdentity, anonymousScope.itemIdentity)
    }

    @Test
    fun inputNumberAndReadonlyOtpKeepRealInteractionState() {
        val inputNumberState = nativeInputNumberPartState(
            part = NativeInputNumberPart.Input,
            disabled = false,
            readonly = true,
            hovered = true,
            pressed = true,
            focused = true,
            invalid = true,
        )
        val otpState = nativeInputOtpPartState(
            scope = NativeInputOtpPartScope(NativeInputOtpPart.Cell, 5),
            disabled = false,
            readonly = true,
            hovered = true,
            focused = true,
            filled = true,
            masked = true,
            status = NativeStatus.Error,
        )

        assertFalse(inputNumberState.enabled)
        assertTrue(inputNumberState.readonly)
        assertTrue(inputNumberState.hovered)
        assertTrue(inputNumberState.pressed)
        assertTrue(inputNumberState.focused)
        assertTrue(inputNumberState.invalid)
        assertTrue(otpState.enabled)
        assertTrue(otpState.readonly)
        assertTrue(otpState.focused)
        assertTrue(otpState.filled)
        assertTrue(otpState.masked)
        assertEquals(NativeStatus.Error, otpState.status)
        assertEquals(5, otpState.index)
    }

    @Test
    fun rateSliderAndUploadStatesExposeIndexValueAndAction() {
        val rateState = nativeRatePartState(
            scope = NativeRatePartScope(NativeRatePart.Icon, 3),
            readonly = false,
            focused = true,
            value = 3.5f,
            halfActive = true,
        )
        val sliderState = nativeSliderPartState(
            scope = NativeSliderPartScope(NativeSliderPart.MarkLabel, index = 2, value = 50f),
            disabled = false,
            focused = true,
            selected = true,
            dragging = true,
            active = true,
            vertical = true,
            reverse = true,
        )
        val uploadState = nativeUploadPartState(
            scope = NativeUploadPartScope(NativeUploadPart.Action, "upload-8", NativeUploadAction.Download),
            disabled = false,
            hovered = true,
            pressed = true,
            selected = true,
            fileStatus = NativeUploadFileStatus.Uploading,
            percentage = 68,
            dragOver = true,
            maxReached = true,
            listType = NativeUploadListType.ImageCard,
        )

        assertEquals(3, rateState.index)
        assertEquals(3.5f, rateState.value)
        assertTrue(rateState.halfActive)
        assertTrue(rateState.focused)
        assertEquals(2, sliderState.index)
        assertEquals(50f, sliderState.value)
        assertTrue(sliderState.selected)
        assertTrue(sliderState.dragging)
        assertTrue(sliderState.vertical)
        assertTrue(sliderState.reverse)
        assertEquals("upload-8", uploadState.fileId)
        assertEquals(NativeUploadAction.Download, uploadState.action)
        assertTrue(uploadState.state.loading)
        assertEquals(68, uploadState.percentage)
        assertTrue(uploadState.dragOver)
        assertTrue(uploadState.maxReached)
        assertEquals(NativeUploadListType.ImageCard, uploadState.listType)
    }

    @Test
    fun consumeKeepsBuiltInButStopsR4PartPropagationAtRoot() {
        val calls = mutableListOf<String>()
        val root = NativeUploadPartScope(NativeUploadPart.Root)
        val action = NativeUploadPartScope(NativeUploadPart.Action, "file-5", NativeUploadAction.Remove)
        val dispatcher = NativePartInteractionDispatcher(root).apply {
            resolveInteractions = { scope ->
                when (scope) {
                    action -> NativeInteractions(
                        onClick = {
                            calls += "action"
                            it.consume()
                        },
                    )
                    root -> NativeInteractions(onClick = { calls += "root" })
                    else -> null
                }
            }
        }
        dispatcher.tracker.rememberPrimary(pointerSnapshot(action))

        dispatcher.performClick(ownerPart = action) { calls += "remove" }

        assertEquals(listOf("remove", "action"), calls)
    }

    @Test
    fun suspendingClickDispatchesOnlyAfterBusinessWorkCompletes() = runBlocking {
        val calls = mutableListOf<String>()
        val root = NativeUploadPartScope(NativeUploadPart.Root)
        val action = NativeUploadPartScope(NativeUploadPart.Action, "file-6", NativeUploadAction.Retry)
        val dispatcher = NativePartInteractionDispatcher(root).apply {
            resolveInteractions = { scope ->
                when (scope) {
                    action -> NativeInteractions(onClick = { calls += "action" })
                    root -> NativeInteractions(onClick = { calls += "root" })
                    else -> null
                }
            }
        }
        dispatcher.tracker.rememberPrimary(pointerSnapshot(action))

        dispatcher.performSuspendingClick(ownerPart = action, scope = this) {
            calls += "business-start"
            yield()
            calls += "business-finish"
        }
        withTimeout(1_000) {
            while (calls.size < 4) yield()
        }

        assertEquals(listOf("business-start", "business-finish", "action", "root"), calls)
    }

    private fun <P : Any> pointerSnapshot(part: P): NativePartPointerSnapshot<P> = NativePartPointerSnapshot(
        part = part,
        position = Offset.Zero,
        button = NativePointerButton.Primary,
        modifiers = NativeKeyModifiers(),
    )
}

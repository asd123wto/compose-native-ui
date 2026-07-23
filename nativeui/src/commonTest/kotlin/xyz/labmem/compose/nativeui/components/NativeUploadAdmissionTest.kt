package xyz.labmem.compose.nativeui.components

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class NativeUploadAdmissionTest {
    private data class ResourceToken(val value: String)

    private val existing = NativeUploadFileInfo(id = "existing", name = "report.pdf")
    private val replacement = NativeUploadFileInfo(id = "replacement", name = "report.pdf")

    @Test
    fun beforeUploadRunsAgainstTheUnmodifiedFileList() = runTest {
        var received: NativeUploadBeforeUpload? = null

        val allowed = nativeUploadBeforeUploadAllowed(replacement, listOf(existing)) {
            received = it
            true
        }

        assertTrue(allowed)
        assertEquals(replacement, received?.file)
        assertEquals(listOf(existing), received?.fileList)
    }

    @Test
    fun falseAndCallbackFailuresRejectTheCandidate() = runTest {
        assertFalse(nativeUploadBeforeUploadAllowed(replacement, listOf(existing)) { false })
        assertFalse(nativeUploadBeforeUploadAllowed(replacement, listOf(existing)) { error("scan failed") })
    }

    @Test
    fun cancellationIsNotConvertedIntoARejectedFile() = runTest {
        var propagated = false
        try {
            nativeUploadBeforeUploadAllowed(replacement, listOf(existing)) {
                throw CancellationException("composition left")
            }
        } catch (_: CancellationException) {
            propagated = true
        }

        assertTrue(propagated)
    }

    @Test
    fun resourceDiffUsesIdentityAndReleasesEachObjectOnce() {
        val retained = ResourceToken("file")
        val equalButDistinct = ResourceToken("file")
        val removed = ResourceToken("removed")

        val result = nativeUploadRemovedByIdentity(
            previous = listOf(retained, retained, removed),
            current = listOf(equalButDistinct, retained),
        )

        assertEquals(1, result.size)
        assertSame(removed, result.single())
    }

    @Test
    fun controlledOperationListOnlySurvivesAnActiveAdditionBatch() {
        assertTrue(nativeUploadShouldClearOperationFileList(controlled = true, activeFileAdditionBatches = 0))
        assertFalse(nativeUploadShouldClearOperationFileList(controlled = true, activeFileAdditionBatches = 1))
        assertFalse(nativeUploadShouldClearOperationFileList(controlled = false, activeFileAdditionBatches = 0))
    }

    @Test
    fun resourceAdditionsUseIdentityAndRetainEachObjectOnce() {
        val retained = ResourceToken("file")
        val equalButDistinct = ResourceToken("file")

        val result = nativeUploadAddedByIdentity(
            previous = listOf(retained),
            current = listOf(retained, equalButDistinct, equalButDistinct),
        )

        assertEquals(1, result.size)
        assertSame(equalButDistinct, result.single())
    }

    @Test
    fun cancelRegistryClosesEveryRequestAndCancelsLateRegistrations() {
        val registry = NativeUploadCancelRegistry()
        val calls = mutableListOf<String>()
        assertTrue(registry.start("first", "request-first"))
        assertTrue(registry.start("failing", "request-failing"))
        assertTrue(registry.start("last", "request-last"))
        registry.register("first", "request-first") { calls += "first" }
        registry.register("failing", "request-failing") {
            calls += "failing"
            error("cancel failed")
        }
        registry.register("last", "request-last") { calls += "last" }

        registry.cancelAllAndClose()
        registry.cancelAllAndClose()
        assertFalse(registry.start("late", "request-late"))
        registry.register("late", "request-late") { calls += "late" }

        assertEquals(listOf("first", "failing", "last", "late"), calls)
        assertTrue(registry.ids().isEmpty())
    }

    @Test
    fun duplicateCancelRegistrationClosesTheAmbiguousRequestBeforeCancelingHandlers() {
        val registry = NativeUploadCancelRegistry()
        val calls = mutableListOf<String>()
        assertTrue(registry.start("file", "request"))
        assertEquals(
            NativeUploadCancelRegistry.RegistrationResult.Registered,
            registry.register("file", "request") { calls += "old" },
        )
        val oldIdentity = assertNotNull(registry.callbackIdentity("file", "request"))
        assertEquals(
            NativeUploadCancelRegistry.RegistrationResult.DuplicateClosed,
            registry.register("file", "request") { calls += "new" },
        )

        assertFalse(registry.isCurrent("file", oldIdentity))
        assertEquals(listOf("old", "new"), calls)
        assertFalse(registry.cancel("file"))
        assertTrue(registry.ids().isEmpty())
    }

    @Test
    fun replacingARequestInvalidatesOldCallbacksAndLateCancelRegistration() {
        val registry = NativeUploadCancelRegistry()
        val calls = mutableListOf<String>()
        assertTrue(registry.start("file", "old-request"))
        registry.register("file", "old-request") { calls += "old-cancel" }

        assertTrue(registry.start("file", "new-request"))
        assertNull(registry.callbackIdentity("file", "old-request"))
        val newIdentity = assertNotNull(registry.callbackIdentity("file", "new-request"))
        assertTrue(registry.isCurrent("file", newIdentity))
        registry.register("file", "old-request") { calls += "late-old-cancel" }

        assertTrue(registry.forget("file", newIdentity))
        assertEquals(listOf("old-cancel", "late-old-cancel"), calls)
        assertTrue(registry.ids().isEmpty())
    }

    @Test
    fun requestWithoutCancelHandlerIsStillTrackedAndCancelable() {
        val registry = NativeUploadCancelRegistry()

        assertTrue(registry.start("file", "request"))
        assertEquals(listOf("file"), registry.ids())
        assertTrue(registry.cancel("file"))
        assertTrue(registry.ids().isEmpty())
    }

    @Test
    fun requestHandleRejectsLateUpdatesAfterFinish() {
        val calls = mutableListOf<String>()
        val handle = NativeUploadRequestHandleImpl(
            token = NativeUploadRequestToken("request-1"),
            onProgress = { calls += "progress:${it.percent}" },
            onBeginCommit = { calls += "commit" },
            onFinish = { calls += "finish" },
            onFail = { calls += "fail:$it" },
            onInvalidated = { calls += "invalidated" },
        )

        assertTrue(handle.progress(NativeUploadTransferProgress(percent = 25)))
        assertTrue(handle.finish())
        assertFalse(handle.active)
        assertFalse(handle.progress(NativeUploadTransferProgress(percent = 75)))
        assertFalse(handle.fail("late"))
        assertFalse(handle.finish())
        assertEquals(listOf("progress:25", "finish"), calls)
    }

    @Test
    fun committingRequestIsActiveButCannotBeCancelled() = runTest {
        val calls = mutableListOf<String>()
        val handle = NativeUploadRequestHandleImpl(
            token = NativeUploadRequestToken("request-2"),
            onProgress = { calls += "progress" },
            onBeginCommit = { calls += "commit" },
            onFinish = { calls += "finish" },
            onFail = { calls += "fail" },
            onInvalidated = { calls += "invalidated" },
        )
        handle.registerCancel {
            calls += "cancel"
            NativeUploadCancelDecision.Accepted
        }

        assertTrue(handle.beginCommit())
        assertTrue(handle.active)
        assertIs<NativeUploadCancelDecision.Rejected>(handle.requestCancel())
        assertTrue(handle.progress(NativeUploadTransferProgress(percent = 100)))
        assertTrue(handle.finish())
        assertEquals(listOf("commit", "progress", "finish"), calls)
    }

    @Test
    fun rejectedCancellationPreservesTheUploadingRequest() = runTest {
        var progressCount = 0
        val handle = NativeUploadRequestHandleImpl(
            token = NativeUploadRequestToken("request-3"),
            onProgress = { progressCount += 1 },
            onBeginCommit = {},
            onFinish = {},
            onFail = {},
            onInvalidated = { fail("Rejected cancellation must not invalidate the request") },
        )
        handle.registerCancel { NativeUploadCancelDecision.Rejected("server is committing") }

        assertIs<NativeUploadCancelDecision.Rejected>(handle.requestCancel())
        assertTrue(handle.active)
        assertTrue(handle.progress(NativeUploadTransferProgress(percent = 50)))
        assertEquals(1, progressCount)
    }

    @Test
    fun concurrentCancellationInvokesTheAsyncHandlerOnlyOnce() = runTest {
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<NativeUploadCancelDecision>()
        var cancelCount = 0
        val handle = NativeUploadRequestHandleImpl(
            token = NativeUploadRequestToken("request-4"),
            onProgress = {},
            onBeginCommit = {},
            onFinish = {},
            onFail = {},
            onInvalidated = { fail("Rejected cancellation must keep the request active") },
        )
        handle.registerCancel {
            cancelCount += 1
            entered.complete(Unit)
            release.await()
        }

        val first = async { handle.requestCancel() }
        entered.await()
        assertIs<NativeUploadCancelDecision.Rejected>(handle.requestCancel())
        release.complete(NativeUploadCancelDecision.Rejected("still uploading"))

        assertIs<NativeUploadCancelDecision.Rejected>(first.await())
        assertEquals(1, cancelCount)
        assertTrue(handle.active)
    }
}

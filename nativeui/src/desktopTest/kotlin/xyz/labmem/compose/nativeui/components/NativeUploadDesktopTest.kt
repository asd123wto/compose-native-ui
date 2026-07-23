package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import kotlinx.coroutines.CancellationException
import kotlin.test.*

class NativeUploadDesktopTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun cancelAllMarksUploadingFilesWithoutRegisteredHandlersAsCanceled() {
        val controller = NativeUploadController()
        val initial = NativeUploadFileInfo(
            id = "uploading",
            name = "report.pdf",
            status = NativeUploadFileStatus.Uploading,
        )
        var latest = listOf(initial)
        val scene = uploadScene {
            NativeUpload(
                modifier = Modifier.fillMaxSize(),
                defaultFileList = listOf(initial),
                showTrigger = false,
                controller = controller,
                onUpdateFileList = { latest = it },
            )
        }

        try {
            scene.render()
            controller.cancel()
            scene.render()

            assertEquals(NativeUploadFileStatus.Error, latest.single().status)
            assertTrue(latest.single().errorMessage?.isNotBlank() == true)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun synchronousCustomRequestFailureMovesFileToError() {
        val controller = NativeUploadController()
        val initial = NativeUploadFileInfo(id = "pending", name = "report.pdf")
        var latest = listOf(initial)
        val scene = uploadScene {
            NativeUpload(
                modifier = Modifier.fillMaxSize(),
                defaultFileList = listOf(initial),
                showTrigger = false,
                controller = controller,
                customRequest = { error("request setup failed") },
                onUpdateFileList = { latest = it },
            )
        }

        try {
            scene.render()
            controller.submit()
            scene.render()

            assertEquals(NativeUploadFileStatus.Error, latest.single().status)
            assertEquals("request setup failed", latest.single().errorMessage)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun customRequestCancellationClosesGenerationBeforePropagating() {
        val controller = NativeUploadController()
        val initial = NativeUploadFileInfo(id = "pending", name = "report.pdf")
        var latest = listOf(initial)
        var shouldCancel = true
        var retried = false
        val scene = uploadScene {
            NativeUpload(
                modifier = Modifier.fillMaxSize(),
                defaultFileList = listOf(initial),
                showTrigger = false,
                controller = controller,
                customRequest = {
                    if (shouldCancel) throw CancellationException("request canceled")
                    retried = true
                },
                onUpdateFileList = { latest = it },
            )
        }

        try {
            scene.render()
            assertFailsWith<CancellationException> { controller.submit() }
            scene.render()
            assertEquals(NativeUploadFileStatus.Error, latest.single().status)

            shouldCancel = false
            controller.submit(fileId = initial.id, retry = true)
            assertTrue(retried)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun callbacksFromCanceledRequestCannotOverwriteRetry() {
        val controller = NativeUploadController()
        val initial = NativeUploadFileInfo(id = "pending", name = "report.pdf")
        val requests = mutableListOf<NativeUploadCustomRequestOptions>()
        var latest = listOf(initial)
        val scene = uploadScene {
            NativeUpload(
                modifier = Modifier.fillMaxSize(),
                defaultFileList = listOf(initial),
                showTrigger = false,
                controller = controller,
                customRequest = { requests += it },
                onUpdateFileList = { latest = it },
            )
        }

        try {
            scene.render()
            controller.submit()
            controller.cancel()
            controller.submit(fileId = initial.id, retry = true)
            assertEquals(2, requests.size)

            requests.first().onProgress(75)
            requests.first().onFinish()
            repeat(2) { scene.render() }
            assertEquals(NativeUploadFileStatus.Uploading, latest.single().status)

            requests.last().onFinish()
            repeat(2) { scene.render() }
            assertEquals(NativeUploadFileStatus.Finished, latest.single().status)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun duplicateCancelRegistrationClosesRequestBeforeEitherHandlerCanSettleIt() {
        val controller = NativeUploadController()
        val initial = NativeUploadFileInfo(id = "pending", name = "report.pdf")
        var latest = listOf(initial)
        var firstCanceled = false
        var duplicateCanceled = false
        val scene = uploadScene {
            NativeUpload(
                modifier = Modifier.fillMaxSize(),
                defaultFileList = listOf(initial),
                showTrigger = false,
                controller = controller,
                customRequest = { options ->
                    options.registerCancel {
                        firstCanceled = true
                        options.onFinish()
                    }
                    options.registerCancel {
                        duplicateCanceled = true
                        options.onError()
                    }
                },
                onUpdateFileList = { latest = it },
            )
        }

        try {
            scene.render()
            controller.submit()
            repeat(2) { scene.render() }
            assertTrue(firstCanceled)
            assertTrue(duplicateCanceled)
            assertEquals(NativeUploadFileStatus.Error, latest.single().status)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun rejectedAsyncCancellationKeepsTheFileUploading() {
        val controller = NativeUploadController()
        val initial = NativeUploadFileInfo(id = "pending", name = "report.pdf")
        lateinit var request: NativeUploadRequestHandle
        var latest = listOf(initial)
        var cancelCount = 0
        val scene = uploadScene {
            NativeUpload(
                modifier = Modifier.fillMaxSize(),
                defaultFileList = listOf(initial),
                showTrigger = false,
                controller = controller,
                customRequest = { options ->
                    request = options.request
                    options.request.registerCancel {
                        cancelCount += 1
                        NativeUploadCancelDecision.Rejected("server is committing")
                    }
                },
                onUpdateFileList = { latest = it },
            )
        }

        try {
            scene.render()
            controller.submit()
            controller.cancel()
            repeat(2) { scene.render() }

            assertEquals(1, cancelCount)
            assertEquals(NativeUploadFileStatus.Uploading, latest.single().status)
            assertTrue(request.active)
            assertTrue(request.progress(NativeUploadTransferProgress(percent = 50)))
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun committingRequestRejectsControllerCancellationAndCanFinish() {
        val controller = NativeUploadController()
        val initial = NativeUploadFileInfo(id = "pending", name = "report.pdf")
        lateinit var request: NativeUploadRequestHandle
        var latest = listOf(initial)
        var cancelCalled = false
        val scene = uploadScene {
            NativeUpload(
                modifier = Modifier.fillMaxSize(),
                defaultFileList = listOf(initial),
                showTrigger = false,
                controller = controller,
                customRequest = { options ->
                    request = options.request
                    request.registerCancel {
                        cancelCalled = true
                        NativeUploadCancelDecision.Accepted
                    }
                },
                onUpdateFileList = { latest = it },
            )
        }

        try {
            scene.render()
            controller.submit()
            assertTrue(request.beginCommit())
            controller.cancel()
            repeat(2) { scene.render() }

            assertFalse(cancelCalled)
            assertEquals(NativeUploadFileStatus.Committing, latest.single().status)
            assertTrue(request.active)

            assertTrue(request.finish())
            repeat(2) { scene.render() }
            assertEquals(NativeUploadFileStatus.Finished, latest.single().status)
        } finally {
            scene.close()
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun uploadScene(content: @androidx.compose.runtime.Composable () -> Unit): ImageComposeScene {
        return ImageComposeScene(
            width = 480,
            height = 240,
            density = Density(1f),
            content = content,
        )
    }
}

@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.components

import org.w3c.files.File
import kotlin.test.*

class NativeUploadObjectUrlWasmTest {
    @Test
    fun browserFileObjectUrlIsLazyReusableAndReleasable() {
        val platformFile = NativeUploadPlatformFile(
            name = "preview.png",
            type = "image/png",
            browserFile = nativeUploadTestBrowserFile(),
        )

        assertNull(platformFile.objectUrl)
        val first = nativeUploadPlatformPreviewSource(platformFile)
        assertNotNull(first)
        assertTrue(first.startsWith("blob:"))
        assertEquals(first, nativeUploadPlatformPreviewSource(platformFile))

        nativeUploadReleasePlatformFile(platformFile)
        assertNull(platformFile.objectUrl)
        assertNotNull(nativeUploadPlatformPreviewSource(platformFile))
        nativeUploadReleasePlatformFile(platformFile)
    }

    @Test
    fun sharedBrowserFileUrlIsRevokedOnlyAfterItsLastOwnerReleasesIt() {
        val platformFile = NativeUploadPlatformFile(
            name = "shared.png",
            type = "image/png",
            browserFile = nativeUploadTestBrowserFile(),
        )
        nativeUploadRetainPlatformFile(platformFile)
        nativeUploadRetainPlatformFile(platformFile)
        val source = nativeUploadPlatformPreviewSource(platformFile)
        assertNotNull(source)

        nativeUploadReleasePlatformFile(platformFile)
        assertEquals(source, platformFile.objectUrl)
        assertEquals(1, platformFile.objectUrlRetainCount)

        nativeUploadReleasePlatformFile(platformFile)
        assertNull(platformFile.objectUrl)
        assertEquals(0, platformFile.objectUrlRetainCount)
    }
}

@JsFun("() => new File(['nativeui'], 'preview.png', { type: 'image/png' })")
private external fun nativeUploadTestBrowserFile(): File

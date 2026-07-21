package xyz.labmem.compose.nativeui.components

import android.Manifest
import android.content.pm.PackageManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NativeSystemNotificationAndroidTest {
    @Test
    fun mapsUnrequestedPermissionToDefault() {
        assertEquals(
            NativeSystemNotificationPermission.Default,
            nativeAndroidNotificationPermission(isGranted = false, wasRequested = false),
        )
    }

    @Test
    fun mapsRequestedPermissionToDeniedUntilGranted() {
        assertEquals(
            NativeSystemNotificationPermission.Denied,
            nativeAndroidNotificationPermission(isGranted = false, wasRequested = true),
        )
        assertEquals(
            NativeSystemNotificationPermission.Granted,
            nativeAndroidNotificationPermission(isGranted = true, wasRequested = true),
        )
    }

    @Test
    fun interruptedPermissionResultDoesNotBecomeDenial() {
        assertNull(nativeAndroidNotificationPermissionGrantResult(emptyArray(), intArrayOf()))
        assertNull(
            nativeAndroidNotificationPermissionGrantResult(
                arrayOf("another.permission"),
                intArrayOf(PackageManager.PERMISSION_DENIED),
            ),
        )
    }

    @Test
    fun mapsMatchingPermissionResult() {
        assertEquals(
            true,
            nativeAndroidNotificationPermissionGrantResult(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                intArrayOf(PackageManager.PERMISSION_GRANTED),
            ),
        )
        assertEquals(
            false,
            nativeAndroidNotificationPermissionGrantResult(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                intArrayOf(PackageManager.PERMISSION_DENIED),
            ),
        )
    }
}

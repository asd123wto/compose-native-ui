package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeCascaderTest {
    @Test
    fun controlledModeDistinguishesOmittedAndExplicitEmptyMultipleValues() {
        assertFalse(nativeCascaderIsControlled(false, null, null, controlled = false))
        assertTrue(nativeCascaderIsControlled(false, "leaf", null, controlled = false))
        assertFalse(nativeCascaderIsControlled(true, null, null, controlled = false))
        assertTrue(nativeCascaderIsControlled(true, null, emptyList(), controlled = false))
        assertTrue(nativeCascaderIsControlled(true, null, null, controlled = true))
    }

    @Test
    fun hoverExpansionFallsBackToClickWithoutMouseOrInRemoteMode() {
        assertEquals(
            NativeCascaderExpandTrigger.Hover,
            nativeCascaderExpandTriggerForCapabilities(
                NativeCascaderExpandTrigger.Hover,
                remote = false,
                supportsMouseHover = true,
            ),
        )
        assertEquals(
            NativeCascaderExpandTrigger.Click,
            nativeCascaderExpandTriggerForCapabilities(
                NativeCascaderExpandTrigger.Hover,
                remote = false,
                supportsMouseHover = false,
            ),
        )
        assertEquals(
            NativeCascaderExpandTrigger.Click,
            nativeCascaderExpandTriggerForCapabilities(
                NativeCascaderExpandTrigger.Hover,
                remote = true,
                supportsMouseHover = true,
            ),
        )
    }

    @Test
    fun treeIndexKeepsTypedValuesAndCachesSelectableLeaves() {
        val options = listOf(
            NativeCascaderOption(
                label = "Numeric root",
                value = 1,
                children = listOf(
                    NativeCascaderOption(label = "Enabled", value = 2),
                    NativeCascaderOption(label = "Disabled", value = 3, disabled = true),
                    NativeCascaderOption(label = "Pending", value = 4, isLeaf = false),
                ),
            ),
            NativeCascaderOption(label = "String root", value = "1"),
        )

        val strict = nativeCascaderBuildTreeIndex(options, allowCheckingNotLoaded = false)
        assertEquals("Numeric root", strict.pathByValue.getValue(1).last.label)
        assertEquals("String root", strict.pathByValue.getValue("1").last.label)
        assertEquals(listOf<Any>(2), strict.selectableLeafPathsByValue.getValue(1).map { it.value })

        val permissive = nativeCascaderBuildTreeIndex(options, allowCheckingNotLoaded = true)
        assertEquals(listOf<Any>(2, 4), permissive.selectableLeafPathsByValue.getValue(1).map { it.value })
    }

    @Test
    fun controllerUsesLatestDisabledAndDataState() {
        val binding = NativeCascaderControllerBinding()
        var opens = 0
        binding.openTarget = { opens += 1 }
        binding.getCheckedDataTarget = { NativeCascaderCheckedData(keys = listOf("first")) }

        binding.disabled = true
        binding.open()
        binding.disabled = false
        binding.open()
        assertEquals(1, opens)
        assertEquals(listOf("first"), binding.getCheckedData().keys)

        binding.getCheckedDataTarget = { NativeCascaderCheckedData(keys = listOf("latest")) }
        assertEquals(listOf("latest"), binding.getCheckedData().keys)
    }

    @Test
    fun staleControllerOwnerCannotClearLatestOwner() {
        val controller = NativeCascaderController()
        var firstOpens = 0
        var secondOpens = 0
        fun actions(open: () -> Unit) = NativeCascaderControllerActions(
            clear = {},
            focus = {},
            blur = {},
            open = open,
            close = {},
            getCheckedData = { NativeCascaderCheckedData() },
            getIndeterminateData = { NativeCascaderCheckedData() },
        )
        val first = actions { firstOpens += 1 }
        val second = actions { secondOpens += 1 }

        controller.install(first)
        controller.install(second)
        controller.uninstall(first)
        controller.open()

        assertEquals(0, firstOpens)
        assertEquals(1, secondOpens)
        controller.uninstall(second)
        controller.open()
        assertEquals(1, secondOpens)
    }
}

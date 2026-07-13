package xyz.labmem.compose.nativeui.demo

import java.awt.Font
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.test.Test
import kotlin.test.assertTrue

class DemoFontCoverageTest {
    @Test
    fun bundledDemoFontCoversLatinAndChineseText() {
        val fontPath = locateRepositoryRoot().resolve(
            "demoShared/src/commonMain/composeResources/font/nativeui_demo_regular.otf",
        )
        val font = Font.createFont(Font.TRUETYPE_FONT, fontPath.toFile())

        listOf('A', 'a', '0', '-', '中', '文').forEach { char ->
            assertTrue(font.canDisplay(char), "Bundled demo font is missing U+${char.code.toString(16).uppercase()}")
        }
    }

    private fun locateRepositoryRoot(): Path {
        var current = Path.of(System.getProperty("user.dir")).toAbsolutePath()
        while (true) {
            if (current.resolve("settings.gradle.kts").exists()) return current
            current = current.parent
                ?: error("Cannot locate repository root from ${System.getProperty("user.dir")}")
        }
    }
}

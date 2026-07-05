package xyz.labmem.compose.nativeui.demo

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.name
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertTrue

class DemoI18nParityTest {
    @Test
    fun demoTextKeysUsedInSourceExistInBothLanguagePacks() {
        val root = locateRepositoryRoot()
        val sourceDir = root.resolve("demo/src/desktopMain/kotlin/xyz/labmem/compose/nativeui/demo")
        val zhBundle = root.resolve("demo/src/desktopMain/resources/demo/i18n/zh-CN.json").readText()
        val enBundle = root.resolve("demo/src/desktopMain/resources/demo/i18n/en-US.json").readText()
        val usedKeys = collectDemoTextSourceKeys(sourceDir)

        assertTrue(usedKeys.isNotEmpty(), "No demoText/demoStaticText source keys were found.")

        val missingZh = usedKeys.filterNot { zhBundle.containsJsonProperty(it) }
        val missingEn = usedKeys.filterNot { enBundle.containsJsonProperty(it) }

        assertTrue(
            missingZh.isEmpty(),
            "zh-CN demo language pack is missing ${missingZh.size} used demo.text keys: ${missingZh.take(20)}",
        )
        assertTrue(
            missingEn.isEmpty(),
            "en-US demo language pack is missing ${missingEn.size} used demo.text keys: ${missingEn.take(20)}",
        )
    }

    private fun locateRepositoryRoot(): Path {
        var current = Path.of(System.getProperty("user.dir")).toAbsolutePath()
        while (true) {
            if (current.resolve("settings.gradle.kts").exists()) return current
            current = current.parent ?: error("Cannot locate repository root from ${System.getProperty("user.dir")}")
        }
    }

    private fun collectDemoTextSourceKeys(sourceDir: Path): Set<String> {
        val literalCall = Regex("\\b(?:demoText|demoStaticText)\\s*\\(\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
        return Files.walk(sourceDir).use { stream ->
            stream
                .filter { path -> path.isDirectory().not() && path.name.endsWith(".kt") }
                .flatMap { path -> literalCall.findAll(path.readText()).map { it.groupValues[1].decodeKotlinStringLiteral() }.asStream() }
                .map { source -> source.fnv1a32Hex() }
                .toList()
                .toSet()
        }
    }

    private fun String.decodeKotlinStringLiteral(): String {
        return replace(Regex("""\\([\\"'nrtb])""")) { match ->
            when (match.groupValues[1]) {
                "n" -> "\n"
                "r" -> "\r"
                "t" -> "\t"
                "b" -> "\b"
                else -> match.groupValues[1]
            }
        }
    }

    private fun String.fnv1a32Hex(): String {
        var hash = 0x811c9dc5.toInt()
        for (char in this) {
            hash = hash xor char.code
            hash *= 0x01000193
        }
        return hash.toUInt().toString(16).padStart(8, '0')
    }

    private fun String.containsJsonProperty(name: String): Boolean {
        return Regex(""""${Regex.escape(name)}"\s*:""").containsMatchIn(this)
    }

    private fun Sequence<String>.asStream(): java.util.stream.Stream<String> {
        return java.util.stream.StreamSupport.stream(asIterable().spliterator(), false)
    }
}

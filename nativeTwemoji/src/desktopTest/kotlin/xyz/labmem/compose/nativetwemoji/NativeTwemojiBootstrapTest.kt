package xyz.labmem.compose.nativetwemoji

import org.junit.Assume.assumeNoException
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class NativeTwemojiBootstrapTest {
    @Test
    fun generatedManifestMatchesTheSourceManifestExactly() {
        val expected = NativeTwemoji::class.java.classLoader
            .getResourceAsStream("twemoji/manifest.tsv")
            ?.bufferedReader(Charsets.UTF_8)
            ?.use { reader -> reader.readText() }
            ?.replace("\r\n", "\n")
            ?.replace("\r", "\n")
            ?.trimStart('\uFEFF')
            ?.trimEnd()
            ?.lineSequence()
            ?.filter(String::isNotBlank)
            ?.toList()
            ?: error("Missing source twemoji manifest")

        assertEquals(expected, NativeTwemojiGeneratedManifestLines)
    }

    @Test
    fun resolvesInstallRootInsideNormalizedCacheRoot() {
        val cacheRoot = Path.of("build", "cache", "..", "cache-root")
        val resolved = nativeTwemojiResolveInstallRoot("My App", cacheRoot)
        val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()

        assertTrue(resolved.startsWith(normalizedCacheRoot))
        assertEquals(
            normalizedCacheRoot.resolve("My App/cache/nativeTwemoji"),
            resolved,
        )
    }

    @Test
    fun preservesUnixAndMacCacheLayoutWithoutIntermediateCacheDirectory() {
        val cacheRoot = Path.of("build", "cache-root")
        val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()

        assertEquals(
            normalizedCacheRoot.resolve("My App/nativeTwemoji"),
            nativeTwemojiResolveInstallRoot(
                appName = "My App",
                cacheRoot = cacheRoot,
                includeCacheDirectory = false,
            ),
        )
    }

    @Test
    fun rejectsAppNamesThatCanEscapeOrChangeTheCacheRoot() {
        listOf("", ".", "..", "../outside", "/tmp/outside", "folder\\outside", "C:\\outside").forEach { name ->
            assertFailsWith<IllegalArgumentException>(name) {
                nativeTwemojiResolveInstallRoot(name, Path.of("build/cache-root"))
            }
        }
    }

    @Test
    fun rejectsSymlinkedCacheAncestorAcrossResolveCreateDeleteAndMove() {
        val testRoot = Files.createTempDirectory("native-twemoji-cache-test-")
        try {
            val cacheRoot = Files.createDirectory(testRoot.resolve("cache-root"))
            val outsideRoot = Files.createDirectory(testRoot.resolve("outside"))
            val outsideInstall = outsideRoot.resolve("cache/nativeTwemoji")
            Files.createDirectories(outsideInstall)
            val outsideMarker = Files.writeString(outsideInstall.resolve("outside-marker.txt"), "keep")
            val linkedApp = cacheRoot.resolve("Linked App")
            createSymbolicLinkOrSkip(linkedApp, outsideRoot)
            val escapedInstall = linkedApp.resolve("cache/nativeTwemoji")

            assertFailsWith<IllegalArgumentException> {
                nativeTwemojiResolveInstallRoot("Linked App", cacheRoot)
            }
            assertFailsWith<IllegalArgumentException> {
                nativeTwemojiCreateCacheDirectories(escapedInstall, cacheRoot)
            }
            assertFailsWith<IllegalArgumentException> {
                nativeTwemojiDeleteRecursively(escapedInstall, cacheRoot)
            }

            val moveSource = nativeTwemojiCreateCacheDirectories(cacheRoot.resolve("move-source"), cacheRoot)
            val sourceMarker = Files.writeString(moveSource.resolve("source-marker.txt"), "keep")
            assertFailsWith<IllegalArgumentException> {
                nativeTwemojiMoveWithinCache(moveSource, escapedInstall, cacheRoot)
            }

            assertTrue(Files.exists(outsideMarker), "cache operations must not delete outside files")
            assertTrue(Files.exists(sourceMarker), "a rejected move must leave its source untouched")
        } finally {
            deleteTestTree(testRoot)
        }
    }

    private fun createSymbolicLinkOrSkip(link: Path, target: Path) {
        try {
            Files.createSymbolicLink(link, target)
        } catch (error: Exception) {
            assumeNoException("Symbolic links are unavailable on this platform", error)
        }
    }

    private fun deleteTestTree(root: Path) {
        if (!Files.exists(root, LinkOption.NOFOLLOW_LINKS)) return
        Files.walk(root).use { walk ->
            walk.sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
        }
    }
}

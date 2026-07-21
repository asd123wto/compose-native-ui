package xyz.labmem.compose.nativexicons

import org.junit.Assume.assumeNoException
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class NativeXIconsBootstrapTest {
    @Test
    fun generatedManifestMatchesTheSourceManifestExactly() {
        val expected = NativeXIcons::class.java.classLoader
            .getResourceAsStream("xicons/manifest.tsv")
            ?.bufferedReader(Charsets.UTF_8)
            ?.use { reader -> reader.readText() }
            ?.replace("\r\n", "\n")
            ?.replace("\r", "\n")
            ?.trimStart('\uFEFF')
            ?.trimEnd()
            ?.lineSequence()
            ?.filter(String::isNotBlank)
            ?.toList()
            ?: error("Missing source xicons manifest")

        assertEquals(expected, NativeXIconsGeneratedManifestLines)
    }

    @Test
    fun resolvesInstallRootInsideNormalizedCacheRoot() {
        val cacheRoot = Path.of("build", "cache", "..", "cache-root")
        val resolved = nativeXIconsResolveInstallRoot("My App", cacheRoot)
        val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()

        assertTrue(resolved.startsWith(normalizedCacheRoot))
        assertEquals(
            normalizedCacheRoot.resolve("My App/cache/nativeXIcons"),
            resolved,
        )
    }

    @Test
    fun preservesUnixAndMacCacheLayoutWithoutIntermediateCacheDirectory() {
        val cacheRoot = Path.of("build", "cache-root")
        val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()

        assertEquals(
            normalizedCacheRoot.resolve("My App/nativeXIcons"),
            nativeXIconsResolveInstallRoot(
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
                nativeXIconsResolveInstallRoot(name, Path.of("build/cache-root"))
            }
        }
    }

    @Test
    fun rejectsSymlinkedCacheAncestorAcrossResolveCreateDeleteAndMove() {
        val testRoot = Files.createTempDirectory("native-xicons-cache-test-")
        try {
            val cacheRoot = Files.createDirectory(testRoot.resolve("cache-root"))
            val outsideRoot = Files.createDirectory(testRoot.resolve("outside"))
            val outsideInstall = outsideRoot.resolve("cache/nativeXIcons")
            Files.createDirectories(outsideInstall)
            val outsideMarker = Files.writeString(outsideInstall.resolve("outside-marker.txt"), "keep")
            val linkedApp = cacheRoot.resolve("Linked App")
            createSymbolicLinkOrSkip(linkedApp, outsideRoot)
            val escapedInstall = linkedApp.resolve("cache/nativeXIcons")

            assertFailsWith<IllegalArgumentException> {
                nativeXIconsResolveInstallRoot("Linked App", cacheRoot)
            }
            assertFailsWith<IllegalArgumentException> {
                nativeXIconsCreateCacheDirectories(escapedInstall, cacheRoot)
            }
            assertFailsWith<IllegalArgumentException> {
                nativeXIconsDeleteRecursively(escapedInstall, cacheRoot)
            }

            val moveSource = nativeXIconsCreateCacheDirectories(cacheRoot.resolve("move-source"), cacheRoot)
            val sourceMarker = Files.writeString(moveSource.resolve("source-marker.txt"), "keep")
            assertFailsWith<IllegalArgumentException> {
                nativeXIconsMoveWithinCache(moveSource, escapedInstall, cacheRoot)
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

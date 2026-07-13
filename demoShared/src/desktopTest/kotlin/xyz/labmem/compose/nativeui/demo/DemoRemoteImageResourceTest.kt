package xyz.labmem.compose.nativeui.demo

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.name
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertTrue

class DemoRemoteImageResourceTest {
    @Test
    fun commonDocumentationDoesNotDependOnKnownRemoteImageHosts() {
        val sourceDir = locateRepositoryRoot().resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo",
        )
        val forbiddenHosts = listOf(
            "07akioni.oss-cn-beijing.aliyuncs.com",
            "avatars.githubusercontent.com",
            "cdnimg103.lizhi.fm",
            "gw.alipayobjects.com",
            "naive-ui.oss-cn-beijing.aliyuncs.com/carousel-img",
            "picsum.photos",
            "q1.qlogo.cn",
            "tva1.sinaimg.cn",
        )
        val references = Files.walk(sourceDir).use { paths ->
            paths
                .filter { path -> path.isDirectory().not() && path.name.endsWith(".kt") }
                .flatMap { path ->
                    val source = path.readText()
                    forbiddenHosts.asSequence()
                        .filter(source::contains)
                        .map { host -> "${sourceDir.relativize(path)}: $host" }
                        .asStream()
                }
                .toList()
        }

        assertTrue(
            references.isEmpty(),
            "Demo documentation must use bundled Compose Resources instead of remote images:\n" +
                references.joinToString("\n"),
        )
    }

    private fun locateRepositoryRoot(): Path {
        var current = Path.of(System.getProperty("user.dir")).toAbsolutePath()
        while (true) {
            if (current.resolve("settings.gradle.kts").exists()) return current
            current = current.parent
                ?: error("Cannot locate repository root from ${System.getProperty("user.dir")}")
        }
    }

    private fun Sequence<String>.asStream(): java.util.stream.Stream<String> {
        return java.util.stream.StreamSupport.stream(asIterable().spliterator(), false)
    }
}

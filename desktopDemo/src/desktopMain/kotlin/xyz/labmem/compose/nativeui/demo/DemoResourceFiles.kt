package xyz.labmem.compose.nativeui.demo

import xyz.labmem.compose.nativeui.core.NativeUiVersion
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap

private const val DemoDrawableClasspathPrefix =
    "composeResources/xyz.labmem.compose.nativeui.demo.generated.resources/drawable"

private val demoDrawableFileCache = ConcurrentHashMap<String, File>()

private object DemoResourceFileMarker

internal fun demoDrawableResourceFile(name: String): File? {
    demoDrawableSourceFile(name)?.let { return it }
    demoDrawableFileCache[name]?.takeIf { it.exists() && it.isFile }?.let { return it }

    return synchronized(demoDrawableFileCache) {
        demoDrawableFileCache[name]?.takeIf { it.exists() && it.isFile }
            ?: copyDemoDrawableResourceToTempFile(name)?.also { demoDrawableFileCache[name] = it }
    }
}

private fun demoDrawableSourceFile(name: String): File? {
    return File("desktopDemo/src/commonMain/composeResources/drawable/$name")
        .takeIf { it.exists() && it.isFile }
        ?.absoluteFile
}

private fun copyDemoDrawableResourceToTempFile(name: String): File? {
    val resourcePath = "$DemoDrawableClasspathPrefix/$name"
    val fallbackClassLoader = DemoResourceFileMarker::class.java.classLoader
    val classLoader = Thread.currentThread().contextClassLoader ?: fallbackClassLoader
    val stream = classLoader.getResourceAsStream(resourcePath)
        ?: fallbackClassLoader.getResourceAsStream(resourcePath)
        ?: return null
    val target = demoDrawableTempRoot()
        .resolve(name.replace(Regex("[^A-Za-z0-9._-]"), "_"))
        .toFile()
    target.parentFile?.mkdirs()
    stream.use { input ->
        target.outputStream().use { output -> input.copyTo(output) }
    }
    target.deleteOnExit()
    return target
}

private fun demoDrawableTempRoot(): Path {
    return Files.createDirectories(
        Path.of(System.getProperty("java.io.tmpdir"))
            .resolve("nativeui-demo")
            .resolve("resources-${NativeUiVersion.VERSION}"),
    )
}

package xyz.labmem.compose.nativeui.demo

import org.jetbrains.skia.Data
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface
import org.jetbrains.skia.svg.*
import xyz.labmem.compose.nativeui.core.NativeUiVersion
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import javax.imageio.ImageIO

private const val DemoDrawableClasspathPrefix =
    "composeResources/xyz.labmem.compose.nativeui.demo.generated.resources/drawable"
private const val NativeUiDrawableClasspathPrefix =
    "composeResources/xyz.labmem.compose.nativeui.generated.resources/drawable"
private const val NativeUiLogoResourcePath = "$NativeUiDrawableClasspathPrefix/logo_nativeui.svg"

private val demoDrawableFileCache = ConcurrentHashMap<String, File>()

private object DemoResourceFileMarker
private object NativeUiResourceMarker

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

/** 为托盘和启动页这类 AWT 集成光栅化打包后的 NativeUI Logo。 */
internal fun nativeUiLogoImage(size: Int): BufferedImage? {
    require(size > 0) { "Logo raster size must be positive." }

    return runCatching {
        val stream = nativeUiResourceStream(NativeUiLogoResourcePath)
            ?: error("Bundled NativeUI logo is unavailable.")
        val svgBytes = stream.use(InputStream::readBytes)
        val dom = SVGDOM(Data.makeFromBytes(svgBytes))
        val surface = Surface.makeRasterN32Premul(size, size)
        dom.root?.apply {
            width = SVGLength(size.toFloat(), SVGLengthUnit.PX)
            height = SVGLength(size.toFloat(), SVGLengthUnit.PX)
            if (viewBox == null) {
                viewBox = Rect.makeXYWH(0f, 0f, size.toFloat(), size.toFloat())
            }
            preserveAspectRatio = SVGPreserveAspectRatio(SVGPreserveAspectRatioAlign.NONE)
        }
        dom.render(surface.canvas)
        val pngBytes = surface.makeImageSnapshot().encodeToData(EncodedImageFormat.PNG)?.bytes
            ?: error("Unable to encode the NativeUI logo.")
        ImageIO.read(ByteArrayInputStream(pngBytes))
            ?: error("Unable to decode the NativeUI logo.")
    }.onFailure { error ->
        StartupTrace.mark("desktop NativeUI logo raster failed=${error.javaClass.simpleName}")
    }.getOrNull()
}

private fun nativeUiResourceStream(resourcePath: String): InputStream? {
    val fallbackClassLoader = NativeUiResourceMarker::class.java.classLoader
    val classLoader = Thread.currentThread().contextClassLoader ?: fallbackClassLoader
    return classLoader.getResourceAsStream(resourcePath)
        ?: fallbackClassLoader.getResourceAsStream(resourcePath)
}

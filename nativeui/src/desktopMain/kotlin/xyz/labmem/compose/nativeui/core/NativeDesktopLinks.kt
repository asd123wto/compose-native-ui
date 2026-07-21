package xyz.labmem.compose.nativeui.core

import java.awt.Desktop
import java.io.File
import java.net.URI
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * Compose Desktop 没有真实 <a href>，外链需要显式交给系统浏览器。
 * Linux URL handler 有时会返回成功但没有打开窗口，所以优先尝试默认 .desktop
 * 入口与常见浏览器命令，最后再兜底 xdg/gio 等通用 handler。
 * @author ltty
 */
object NativeDesktopLinks {
    fun openExternalLink(url: String): Boolean {
        val uri = nativeExternalLinkUri(url) ?: return false
        val externalForm = uri.toASCIIString()
        return openByCommand(externalForm) || openByDesktop(uri)
    }

    private fun openByDesktop(uri: URI): Boolean {
        return runCatching {
            val desktop = if (Desktop.isDesktopSupported()) Desktop.getDesktop() else return false
            if (!desktop.isSupported(Desktop.Action.BROWSE)) return false
            desktop.browse(uri)
            true
        }.getOrDefault(false)
    }

    private fun openByCommand(url: String): Boolean {
        val osName = System.getProperty("os.name").orEmpty()
        val commands = nativeDesktopLinkPlatformCommands(osName, url).ifEmpty { linuxCommands(url) }
        return commands.distinct().any { command ->
            openCommand(command)
        }
    }

    private fun linuxCommands(url: String): List<List<String>> {
        return buildList {
            addAll(defaultDesktopCommands(url))
            addAll(browserEnvironmentCommands(url))
            addAll(
                listOf(
                    listOf("google-chrome-stable", url),
                    listOf("google-chrome", url),
                    listOf("chromium", url),
                    listOf("chromium-browser", url),
                    listOf("microsoft-edge-stable", url),
                    listOf("microsoft-edge", url),
                    listOf("brave-browser", url),
                    listOf("vivaldi", url),
                    listOf("opera", url),
                    listOf("firefox", url),
                ),
            )
            addAll(
                listOf(
                    listOf("sensible-browser", url),
                    listOf("x-www-browser", url),
                    listOf("xdg-open", url),
                    listOf("gio", "open", url),
                    listOf("kde-open5", url),
                    listOf("kde-open", url),
                    listOf("gnome-open", url),
                ),
            )
        }
    }

    private fun defaultDesktopCommands(url: String): List<List<String>> {
        val desktopFileName = readCommand(
            listOf("xdg-settings", "get", "default-web-browser"),
        )?.trim().orEmpty()
        if (!desktopFileName.endsWith(".desktop")) return emptyList()
        val home = System.getProperty("user.home").orEmpty()
        val desktopFiles = listOf(
            "$home/.local/share/applications/$desktopFileName",
            "/usr/local/share/applications/$desktopFileName",
            "/usr/share/applications/$desktopFileName",
            "/var/lib/snapd/desktop/applications/$desktopFileName",
        )
        return desktopFiles
            .asSequence()
            .map(::File)
            .filter { it.isFile }
            .flatMap { file ->
                runCatching { file.readLines() }
                    .getOrDefault(emptyList())
                    .asSequence()
                    .filter { it.startsWith("Exec=") }
                    .mapNotNull { line -> desktopExecCommand(line.removePrefix("Exec="), url) }
            }
            .toList()
    }

    private fun desktopExecCommand(exec: String, url: String): List<String>? {
        val parts = splitCommand(exec)
            .filterNot { part ->
                part in setOf("%f", "%F", "%i", "%c", "%k")
            }
            .map { part ->
                when (part) {
                    "%u", "%U" -> url
                    else -> part
                }
            }
        if (parts.isEmpty()) return null
        return if (parts.any { it == url }) parts else parts + url
    }

    private fun browserEnvironmentCommands(url: String): List<List<String>> {
        val browser = System.getenv("BROWSER").orEmpty()
        if (browser.isBlank()) return emptyList()
        return browser
            .split(':')
            .mapNotNull { entry ->
                val parts = splitCommand(entry.trim())
                when {
                    parts.isEmpty() -> null
                    parts.any { it.contains("%s") } -> parts.map { it.replace("%s", url) }
                    else -> parts + url
                }
            }
    }

    private fun splitCommand(command: String): List<String> {
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        var quote: Char? = null
        var escaped = false
        command.forEach { char ->
            when {
                escaped -> {
                    current.append(char)
                    escaped = false
                }

                char == '\\' -> escaped = true
                quote != null && char == quote -> quote = null
                quote != null -> current.append(char)
                char == '\'' || char == '"' -> quote = char
                char.isWhitespace() -> {
                    if (current.isNotEmpty()) {
                        parts += current.toString()
                        current.clear()
                    }
                }

                else -> current.append(char)
            }
        }
        if (escaped) current.append('\\')
        if (current.isNotEmpty()) parts += current.toString()
        return parts
    }

    private fun readCommand(command: List<String>): String? {
        return runCatching {
            val process = ProcessBuilder(command)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start()
            if (!process.waitFor(700, TimeUnit.MILLISECONDS) || process.exitValue() != 0) {
                process.destroyForcibly()
                return@runCatching null
            }
            val output = process.inputStream.bufferedReader().use { reader ->
                reader.readText()
            }
            output.lines().firstOrNull { it.isNotBlank() }
        }.getOrNull()
    }

    private fun openCommand(command: List<String>): Boolean {
        return runCatching {
            val process = ProcessBuilder(command)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start()
            if (process.waitFor(1500, TimeUnit.MILLISECONDS)) {
                process.exitValue() == 0
            } else {
                true
            }
        }.getOrDefault(false)
    }
}

internal fun nativeExternalLinkUri(url: String): URI? {
    if (url.isBlank() || url.any(Char::isISOControl)) return null
    val uri = runCatching { URI(url) }.getOrNull() ?: return null
    if (!uri.isAbsolute) return null

    return when (uri.scheme?.lowercase(Locale.ROOT)) {
        "http", "https" -> uri.takeIf { !it.host.isNullOrBlank() }
        "mailto", "tel" -> uri.takeIf { !it.rawSchemeSpecificPart.isNullOrBlank() }
        else -> null
    }
}

internal fun nativeDesktopLinkPlatformCommands(osName: String, url: String): List<List<String>> {
    val normalizedOs = osName.lowercase(Locale.ROOT)
    return when {
        normalizedOs.contains("mac") || normalizedOs.contains("darwin") -> listOf(listOf("open", url))
        normalizedOs.contains("win") -> listOf(listOf("rundll32", "url.dll,FileProtocolHandler", url))
        else -> emptyList()
    }
}

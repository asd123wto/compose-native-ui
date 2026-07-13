package xyz.labmem.compose.nativetwemoji

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class NativeTwemojiRef(
    val pack: String,
    val name: String,
    val resourcePath: String,
) {
    val key: String
        get() = "$pack:$name"
}

object NativeTwemoji {
    private const val ManifestPath = "twemoji/manifest.tsv"

    val all: List<NativeTwemojiRef>
        get() = registry().all

    val packs: List<String>
        get() = registry().packs

    operator fun get(key: String): NativeTwemojiRef? {
        return registry().byKey[key]
    }

    fun codepoint(codepoint: String): NativeTwemojiRef? {
        return this["twemoji:$codepoint"]
    }

    fun resultStatus(code: Int): NativeTwemojiRef? {
        return codepoint(
            when (code) {
                403 -> "1f91a"
                404 -> "1f914"
                418 -> "1f375"
                500 -> "1f635"
                else -> return null
            },
        )
    }

    internal fun configureInstallRoot(root: Any?) {
        nativeTwemojiConfigureInstallRoot(root)
        NativeTwemojiRegistryCache.clear()
    }

    private fun registry(): NativeTwemojiRegistry {
        val cacheKey = nativeTwemojiManifestCacheKey(ManifestPath)
        return NativeTwemojiRegistryCache.getOrLoad(cacheKey) {
            val manifestLines = nativeTwemojiReadManifestLines(ManifestPath)
                .ifEmpty { NativeTwemojiGeneratedManifestLines }
            NativeTwemojiRegistry(
                cacheKey = cacheKey,
                all = manifestLines.mapNotNull { line ->
                    val parts = line.trimStart('\uFEFF').split('\t')
                    if (parts.size != 3) {
                        null
                    } else {
                        NativeTwemojiRef(
                            pack = parts[0],
                            name = parts[1],
                            resourcePath = parts[2],
                        )
                    }
                },
            )
        }
    }
}

private data class NativeTwemojiRegistry(
    val cacheKey: String,
    val all: List<NativeTwemojiRef>,
) {
    val byKey: Map<String, NativeTwemojiRef> = all.associateBy { it.key }
    val packs: List<String> = all.map { it.pack }.distinct().sorted()
}

private object NativeTwemojiRegistryCache {
    private var registry: NativeTwemojiRegistry? = null

    fun getOrLoad(cacheKey: String, loader: () -> NativeTwemojiRegistry): NativeTwemojiRegistry {
        registry?.takeIf { it.cacheKey == cacheKey }?.let { return it }
        return loader().also { registry = it }
    }

    fun clear() {
        registry = null
    }
}

@Composable
expect fun rememberNativeTwemojiPainter(resourcePath: String): Painter?

@Composable
fun NativeTwemojiImage(
    twemoji: NativeTwemojiRef,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    contentDescription: String? = null,
) {
    val painter = rememberNativeTwemojiPainter(twemoji.resourcePath)
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        if (painter != null) {
            Image(
                painter = painter,
                contentDescription = contentDescription ?: twemoji.name,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

internal expect fun nativeTwemojiConfigureInstallRoot(root: Any?)

internal expect fun nativeTwemojiManifestCacheKey(path: String): String

internal expect fun nativeTwemojiReadManifestLines(path: String): List<String>

internal class NativeTwemojiStoredZipArchive(
    private val bytes: ByteArray,
) {
    private val entries: Map<String, Entry> = buildEntries()

    fun read(path: String): ByteArray? {
        val normalized = path.trimStart('/')
        val entry = entries[normalized] ?: return null
        return bytes.copyOfRange(entry.offset, entry.offset + entry.size)
    }

    private fun buildEntries(): Map<String, Entry> {
        val result = linkedMapOf<String, Entry>()
        var offset = 0
        while (offset + LocalHeaderSize <= bytes.size) {
            if (readInt(offset) != LocalFileHeaderSignature) break
            val flags = readShort(offset + 6)
            val method = readShort(offset + 8)
            val compressedSize = readInt(offset + 18)
            val nameLength = readShort(offset + 26)
            val extraLength = readShort(offset + 28)
            val nameOffset = offset + LocalHeaderSize
            val dataOffset = nameOffset + nameLength + extraLength
            if (nameOffset > bytes.size || dataOffset > bytes.size || compressedSize < 0) break
            val nextOffset = dataOffset + compressedSize
            if (nextOffset > bytes.size) break
            val name = bytes.decodeToString(nameOffset, nameOffset + nameLength)
            if (!name.endsWith("/") && method == StoredMethod && flags and DataDescriptorFlag == 0) {
                result[name] = Entry(offset = dataOffset, size = compressedSize)
            }
            offset = nextOffset
        }
        return result
    }

    private fun readShort(offset: Int): Int {
        return (bytes[offset].toInt() and 0xff) or
            ((bytes[offset + 1].toInt() and 0xff) shl 8)
    }

    private fun readInt(offset: Int): Int {
        return readShort(offset) or (readShort(offset + 2) shl 16)
    }

    private data class Entry(
        val offset: Int,
        val size: Int,
    )

    private companion object {
        const val LocalFileHeaderSignature = 0x04034b50
        const val LocalHeaderSize = 30
        const val StoredMethod = 0
        const val DataDescriptorFlag = 0x08
    }
}

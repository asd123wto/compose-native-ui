package xyz.labmem.compose.nativexicons

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class NativeXIconRef(
    val pack: String,
    val name: String,
    val resourcePath: String,
) {
    val key: String
        get() = "$pack:$name"
}

object NativeXIcons {
    private const val ManifestPath = "xicons/manifest.tsv"

    val all: List<NativeXIconRef>
        get() = registry().all

    val packs: List<String>
        get() = registry().packs

    operator fun get(key: String): NativeXIconRef? {
        return registry().byKey[key]
    }

    internal fun configureInstallRoot(root: Any?) {
        nativeXIconsConfigureInstallRoot(root)
        NativeXIconsRegistryCache.clear()
    }

    private fun registry(): NativeXIconRegistry {
        val cacheKey = nativeXIconsManifestCacheKey(ManifestPath)
        return NativeXIconsRegistryCache.getOrLoad(cacheKey) {
            val manifestLines = nativeXIconsReadManifestLines(ManifestPath)
                .ifEmpty { NativeXIconsGeneratedManifestLines }
            NativeXIconRegistry(
                cacheKey = cacheKey,
                all = manifestLines.mapNotNull { line ->
                    val parts = line.trimStart('\uFEFF').split('\t')
                    if (parts.size != 3) {
                        null
                    } else {
                        NativeXIconRef(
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

private data class NativeXIconRegistry(
    val cacheKey: String,
    val all: List<NativeXIconRef>,
) {
    val byKey: Map<String, NativeXIconRef> = all.associateBy { it.key }
    val packs: List<String> = all.map { it.pack }.distinct().sorted()
}

private object NativeXIconsRegistryCache {
    private var registry: NativeXIconRegistry? = null

    fun getOrLoad(cacheKey: String, loader: () -> NativeXIconRegistry): NativeXIconRegistry {
        registry?.takeIf { it.cacheKey == cacheKey }?.let { return it }
        return loader().also { registry = it }
    }

    fun clear() {
        registry = null
    }
}

@Composable
expect fun rememberNativeXIconPainter(
    resourcePath: String,
    tint: Color = Color.Black,
): Painter?

@Composable
fun NativeXIcon(
    icon: NativeXIconRef,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = Color.Unspecified,
    contentDescription: String? = null,
) {
    val inheritedTint = LocalContentColor.current
    val effectiveTint = if (tint == Color.Unspecified) inheritedTint else tint
    // Load the SVG shape once and let Compose apply animated content colors without rebuilding it.
    val painter = rememberNativeXIconPainter(icon.resourcePath, Color.White)
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        if (painter != null) {
            Icon(
                painter = painter,
                contentDescription = contentDescription ?: icon.name,
                tint = effectiveTint,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

internal expect fun nativeXIconsConfigureInstallRoot(root: Any?)

internal expect fun nativeXIconsManifestCacheKey(path: String): String

internal expect fun nativeXIconsReadManifestLines(path: String): List<String>

internal class NativeXIconsStoredZipArchive(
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

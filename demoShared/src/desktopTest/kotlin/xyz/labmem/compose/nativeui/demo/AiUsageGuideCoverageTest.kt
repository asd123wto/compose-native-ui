package xyz.labmem.compose.nativeui.demo

import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.name
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AiUsageGuideCoverageTest {
    @Test
    fun publicApiSymbolsMissingFromGuideDoNotGrowWithoutReview() {
        val root = locateRepositoryRoot()
        val guide = root.resolve("docs/AI_USAGE_GUIDE.md").readText()
        val symbols = collectPublicTopLevelApi(root).mapTo(linkedSetOf()) { declaration -> declaration.name }
        val missing = symbols.filterNot { symbol -> guide.containsIdentifier(symbol) }.toSet()

        assertTrue(
            symbols.size >= MINIMUM_PUBLIC_API_SYMBOLS,
            "Public API parser found only ${symbols.size} symbols.",
        )
        assertEquals(
            KNOWN_MISSING_API_SYMBOLS,
            missing.fingerprint(),
            coverageMessage("public API symbols", missing),
        )
    }

    @Test
    fun publicComposableAndFactoryFunctionsNeedKotlinExamples() {
        val root = locateRepositoryRoot()
        val guide = root.resolve("docs/AI_USAGE_GUIDE.md").readText()
        val kotlinExamples = KOTLIN_CODE_BLOCK.findAll(guide)
            .joinToString("\n") { match -> match.groupValues[1] }
        val functions = collectPublicTopLevelApi(root)
            .asSequence()
            .filter { declaration -> declaration.requiresKotlinExample }
            .map { declaration -> declaration.name }
            .toSet()
        val missing = functions.filterNot { function -> kotlinExamples.containsIdentifier(function) }.toSet()

        assertTrue(
            functions.size >= MINIMUM_EXAMPLE_FUNCTIONS,
            "Public composable/factory parser found only ${functions.size} functions.",
        )
        assertEquals(
            KNOWN_MISSING_FUNCTION_EXAMPLES,
            missing.fingerprint(),
            coverageMessage("Kotlin composable/factory examples", missing),
        )
    }

    @Test
    fun imagePainterGuideDocumentsCacheControlAndFailureCause() {
        val guide = locateRepositoryRoot().resolve("docs/AI_USAGE_GUIDE.md").readText()
        val kotlinExamples = KOTLIN_CODE_BLOCK.findAll(guide)
            .joinToString("\n") { match -> match.groupValues[1] }

        assertTrue(
            kotlinExamples.containsIdentifier("clearNativeImageMemoryCache"),
            "AI_USAGE_GUIDE needs a Kotlin example for explicit NativeImage cache cleanup.",
        )
        assertTrue(
            Regex("""NativePainterLoadResult\.Error[\s\S]{0,300}result\.cause""")
                .containsMatchIn(kotlinExamples),
            "AI_USAGE_GUIDE must show callers how to read the actual painter failure cause.",
        )
    }

    @Test
    fun publicTopLevelApiParserExcludesInternalAndPrivateDeclarations() {
        val declarations = collectPublicTopLevelApi(
            """
            private class NativePrivateType
            internal data class NativeInternalType(val value: String)
            @Composable
            private fun NativePrivateComposable() = Unit
            @Composable
            internal fun NativeInternalComposable() = Unit
            class NativePublicType
            expect object NativeRuntime
            fun interface NativeHandler
            typealias NativeAlias = String
            const val NativeConstant = "value"
            public val NativePublicValue = Any()
            val LocalNativeValue = Any()
            fun <T> rememberNativeFactory(value: T): T = value
            fun Modifier.nativePointerBridge(): Modifier = this
            @Composable
            fun NativeComposableEntry() = Unit
            """.trimIndent(),
        )

        assertEquals(
            setOf(
                "NativePublicType",
                "NativeRuntime",
                "NativeHandler",
                "NativeAlias",
                "NativeConstant",
                "NativePublicValue",
                "LocalNativeValue",
                "rememberNativeFactory",
                "nativePointerBridge",
                "NativeComposableEntry",
            ),
            declarations.mapTo(linkedSetOf()) { declaration -> declaration.name },
        )
        assertTrue(
            declarations.first { declaration -> declaration.name == "rememberNativeFactory" }.requiresKotlinExample,
        )
        assertTrue(
            declarations.first { declaration -> declaration.name == "NativeComposableEntry" }.requiresKotlinExample,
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

    private fun collectPublicTopLevelApi(root: Path): Set<PublicApiDeclaration> {
        val declarations = linkedSetOf<PublicApiDeclaration>()
        PUBLIC_API_SOURCE_DIRECTORIES.forEach { relativePath ->
            val sourceDir = root.resolve(relativePath)
            check(sourceDir.exists() && sourceDir.isDirectory()) {
                "NativeUI public API directory is missing: $sourceDir"
            }
            Files.walk(sourceDir).use { stream ->
                stream
                    .filter { path -> path.isDirectory().not() && path.name.endsWith(".kt") }
                    .forEach { path -> declarations += collectPublicTopLevelApi(path.readText()) }
            }
        }
        return declarations
    }

    /**
     * 源码统一以未缩进声明表示顶层成员，避免将公开模型的成员误当成独立指南条目。
     */
    private fun collectPublicTopLevelApi(source: String): Set<PublicApiDeclaration> {
        val declarations = linkedSetOf<PublicApiDeclaration>()
        val pendingAnnotations = mutableListOf<String>()

        source.lineSequence().forEach { rawLine ->
            if (rawLine.isBlank() || rawLine.firstOrNull()?.isWhitespace() == true) return@forEach

            var statement = rawLine.trim()
            if (statement.startsWith("//") || statement.startsWith("/*") || statement.startsWith("*") || statement.startsWith("*/")) {
                return@forEach
            }

            val annotationPrefix = statement.takeLeadingAnnotations()
            pendingAnnotations += annotationPrefix.annotations
            statement = annotationPrefix.remaining
            if (statement.isEmpty()) return@forEach

            parsePublicTopLevelDeclaration(
                statement = statement,
                isComposable = pendingAnnotations.any(COMPOSABLE_ANNOTATION::containsMatchIn),
            )?.let(declarations::add)
            pendingAnnotations.clear()
        }

        return declarations
    }

    private fun parsePublicTopLevelDeclaration(
        statement: String,
        isComposable: Boolean,
    ): PublicApiDeclaration? {
        if (NON_PUBLIC_DECLARATION.containsMatchIn(statement)) return null

        TYPE_DECLARATION.find(statement)?.groupValues?.get(1)?.let { name ->
            return publicApiDeclaration(name = name, kind = PublicApiKind.Type)
        }
        VALUE_DECLARATION.find(statement)?.groupValues?.get(1)?.let { name ->
            return publicApiDeclaration(name = name, kind = PublicApiKind.Value)
        }
        functionName(statement)?.let { name ->
            return publicApiDeclaration(
                name = name,
                kind = PublicApiKind.Function,
                requiresKotlinExample = isComposable || name.isFactoryFunction() || name.startsWith("Native"),
            )
        }
        return null
    }

    private fun functionName(statement: String): String? {
        val prefix = FUNCTION_PREFIX.find(statement) ?: return null
        val declarationHead = statement
            .substring(prefix.range.last + 1)
            .trimStart()
            .dropLeadingTypeParameters()
            .substringBefore('(')
            .trim()
        val name = declarationHead
            .substringAfterLast('.')
            .substringBefore('<')
            .trim()
        return name.takeIf(IDENTIFIER::matches)
    }

    private fun publicApiDeclaration(
        name: String,
        kind: PublicApiKind,
        requiresKotlinExample: Boolean = false,
    ): PublicApiDeclaration? {
        if (!name.isNativeUiPublicApiName()) return null
        return PublicApiDeclaration(name, kind, requiresKotlinExample)
    }

    private fun String.takeLeadingAnnotations(): AnnotationPrefix {
        var remaining = trimStart()
        val annotations = mutableListOf<String>()
        while (remaining.startsWith('@')) {
            val endIndex = remaining.annotationEndIndex()
            annotations += remaining.substring(0, endIndex)
            remaining = remaining.substring(endIndex).trimStart()
        }
        return AnnotationPrefix(annotations = annotations, remaining = remaining)
    }

    private fun String.annotationEndIndex(): Int {
        var index = 1
        while (index < length && (this[index].isLetterOrDigit() || this[index] in "._:")) index += 1
        if (index >= length || this[index] != '(') return index

        var depth = 0
        while (index < length) {
            when (this[index]) {
                '(' -> depth += 1
                ')' -> {
                    depth -= 1
                    if (depth == 0) return index + 1
                }
            }
            index += 1
        }
        return length
    }

    private fun String.dropLeadingTypeParameters(): String {
        if (!startsWith('<')) return this
        var depth = 0
        forEachIndexed { index, character ->
            when (character) {
                '<' -> depth += 1
                '>' -> {
                    depth -= 1
                    if (depth == 0) return substring(index + 1).trimStart()
                }
            }
        }
        return this
    }

    private fun String.isNativeUiPublicApiName(): Boolean {
        return startsWith("Native") ||
            startsWith("rememberNative") ||
            startsWith("createNative") ||
            startsWith("useNative") ||
            startsWith("native") ||
            startsWith("LocalNative") ||
            startsWith("countNative")
    }

    private fun String.isFactoryFunction(): Boolean {
        return startsWith("rememberNative") ||
            startsWith("createNative") ||
            startsWith("useNative") ||
            startsWith("native")
    }

    private fun String.containsIdentifier(identifier: String): Boolean {
        return Regex("\\b${Regex.escape(identifier)}\\b").containsMatchIn(this)
    }

    private fun Set<String>.fingerprint(): CoverageFingerprint {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sorted().joinToString("\n").encodeToByteArray())
            .joinToString("") { byte -> "%02x".format(byte) }
        return CoverageFingerprint(size, digest)
    }

    private fun coverageMessage(label: String, missing: Set<String>): String {
        return buildString {
            appendLine(
                "AI_USAGE_GUIDE $label coverage changed to ${missing.fingerprint()}. " +
                    "Review added APIs and newly documented examples before updating the baseline.",
            )
            append("First missing identifiers: ${missing.sorted().take(30)}")
        }
    }

    private data class AnnotationPrefix(
        val annotations: List<String>,
        val remaining: String,
    )

    private data class PublicApiDeclaration(
        val name: String,
        val kind: PublicApiKind,
        val requiresKotlinExample: Boolean,
    )

    private enum class PublicApiKind {
        Type,
        Value,
        Function,
    }

    private data class CoverageFingerprint(
        val count: Int,
        val sha256: String,
    )

    private companion object {
        val PUBLIC_API_SOURCE_DIRECTORIES = listOf(
            "nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/components",
            "nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/core",
            "nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/theme",
            "nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/i18n",
            "nativeui/src/commonMain/kotlin/xyz/labmem/compose/nativeui/inspection",
            "nativeui-debug/src/commonMain/kotlin/xyz/labmem/compose/nativeui/debug",
            "nativeui-desktop-window/src/main/kotlin/xyz/labmem/compose/nativeui/window",
        )

        val NON_PUBLIC_DECLARATION = Regex("""^(?:private|internal|protected)\b""")
        val TYPE_DECLARATION = Regex(
            """^(?:(?:public|expect|actual|open|abstract|final)\s+)*(?:data\s+(?:class|object)|sealed\s+(?:class|interface)|enum\s+class|annotation\s+class|value\s+class|class|object|fun\s+interface|interface|typealias)\s+([A-Za-z_][A-Za-z0-9_]*)\b""",
        )
        val VALUE_DECLARATION = Regex(
            """^(?:(?:public|expect|actual)\s+)*(?:(?:const)\s+)?(?:val|var)\s+([A-Za-z_][A-Za-z0-9_]*)\b""",
        )
        val FUNCTION_PREFIX = Regex(
            """^(?:(?:public|expect|actual|inline|suspend|operator|infix|tailrec|external)\s+)*fun\s+""",
        )
        val IDENTIFIER = Regex("""[A-Za-z_][A-Za-z0-9_]*""")
        val COMPOSABLE_ANNOTATION = Regex("""@(?:[A-Za-z_][A-Za-z0-9_]*\.)*Composable\b""")
        val KOTLIN_CODE_BLOCK = Regex("""```kotlin\s*\r?\n([\s\S]*?)```""")

        const val MINIMUM_PUBLIC_API_SYMBOLS = 700
        const val MINIMUM_EXAMPLE_FUNCTIONS = 180

        val KNOWN_MISSING_API_SYMBOLS = CoverageFingerprint(
            count = 0,
            sha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
        )
        val KNOWN_MISSING_FUNCTION_EXAMPLES = CoverageFingerprint(
            count = 0,
            sha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
        )
    }
}

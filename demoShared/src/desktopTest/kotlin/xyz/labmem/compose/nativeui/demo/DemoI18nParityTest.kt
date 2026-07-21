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
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DemoI18nParityTest {
    @Test
    fun languagePacksDoNotContainReplacementOrQuestionMarkCorruption() {
        val resourceDir = locateRepositoryRoot().resolve(
            "demoShared/src/commonMain/composeResources/files/demo/i18n",
        )

        listOf("zh-CN", "en-US").forEach { localeTag ->
            val bundle = resourceDir.resolve("$localeTag.json").readText()
            assertFalse(
                '\uFFFD' in bundle || QUESTION_MARK_CORRUPTION.containsMatchIn(bundle),
                "$localeTag demo language pack contains corrupted replacement text.",
            )
        }
    }

    @Test
    fun demoTextKeysUsedInSourceExistInBothLanguagePacks() {
        val root = locateRepositoryRoot()
        val sourceDir = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo",
        )
        val resourceDir = root.resolve(
            "demoShared/src/commonMain/composeResources/files/demo/i18n",
        )
        val zhBundle = resourceDir.resolve("zh-CN.json").readText()
        val enBundle = resourceDir.resolve("en-US.json").readText()
        val usedKeys = collectSourceKeys(sourceDir, ::collectDirectDemoTextSources)

        assertTrue(usedKeys.isNotEmpty(), "No demoText/demoStaticText source keys were found.")

        val missingZh = usedKeys.filterNot { zhBundle.containsJsonProperty(it) }
        val missingEn = usedKeys.filterNot { enBundle.containsJsonProperty(it) }

        assertTrue(missingZh.isEmpty(), missingMessage("zh-CN", missingZh))
        assertTrue(missingEn.isEmpty(), missingMessage("en-US", missingEn))
    }

    @Test
    fun indirectDemoTextDebtDoesNotGrowWithoutReview() {
        val root = locateRepositoryRoot()
        val sourceDir = root.resolve(
            "demoShared/src/commonMain/kotlin/xyz/labmem/compose/nativeui/demo",
        )
        val resourceDir = root.resolve(
            "demoShared/src/commonMain/composeResources/files/demo/i18n",
        )
        val zhBundle = resourceDir.resolve("zh-CN.json").readText()
        val enBundle = resourceDir.resolve("en-US.json").readText()
        val usedKeys = collectSourceKeys(sourceDir, ::collectIndirectDemoTextSources)
        val missingZh = usedKeys.filterNot { zhBundle.containsJsonProperty(it) }.toSet()
        val missingEn = usedKeys.filterNot { enBundle.containsJsonProperty(it) }.toSet()

        assertEquals(
            KNOWN_INDIRECT_MISSING_ZH,
            missingZh.fingerprint(),
            indirectDebtMessage("zh-CN", missingZh),
        )
        assertEquals(
            KNOWN_INDIRECT_MISSING_EN,
            missingEn.fingerprint(),
            indirectDebtMessage("en-US", missingEn),
        )
    }

    @Test
    fun indirectScannerReadsCardAndApiCopyButSkipsExampleCode() {
        val tripleQuote = "\"\"\""
        val source = """
            private fun sampleCard(
                title: String,
                description: String,
                code: () -> String,
            ): DocDemoCardSpec = DocDemoCardSpec(title, description, code = code, content = {})

            val card = sampleCard(
                title = "示例标题",
                description = "示例说明",
                code = {
                    $tripleQuote
                    DocApiRow("fake", "String", "-", "示例代码假文案")
                    $tripleQuote.trimIndent()
                },
            )
            val row = DocApiRow("value", "String", "-", "API 说明")
        """.trimIndent()

        val collected = collectIndirectDemoTextSources(source).toSet()

        assertTrue("示例标题" in collected)
        assertTrue("示例说明" in collected)
        assertTrue("API 说明" in collected)
        assertFalse("示例代码假文案" in collected)
    }

    private fun locateRepositoryRoot(): Path {
        var current = Path.of(System.getProperty("user.dir")).toAbsolutePath()
        while (true) {
            if (current.resolve("settings.gradle.kts").exists()) return current
            current = current.parent
                ?: error("Cannot locate repository root from ${System.getProperty("user.dir")}")
        }
    }

    private fun collectSourceKeys(
        sourceDir: Path,
        collector: (String) -> Sequence<String>,
    ): Set<String> {
        return Files.walk(sourceDir).use { stream ->
            stream
                .filter { path -> path.isDirectory().not() && path.name.endsWith(".kt") }
                .flatMap { path ->
                    collector(path.readText())
                        .asStream()
                }
                .map { source -> source.fnv1a32Hex() }
                .toList()
                .toSet()
        }
    }

    private fun collectDirectDemoTextSources(rawSource: String): Sequence<String> {
        val source = rawSource.maskTripleQuotedStringsAndComments()
        return sequenceOf(
            CallSpec("demoText", listOf(LiteralField("source", 0))),
            CallSpec("demoStaticText", listOf(LiteralField("source", 0))),
        ).flatMap { spec -> collectLiteralArguments(source, spec) }
    }

    private fun collectIndirectDemoTextSources(rawSource: String): Sequence<String> {
        val source = rawSource.maskTripleQuotedStringsAndComments()
        val specs = buildList {
            add(
                CallSpec(
                    "DocPageHeader",
                    listOf(
                        LiteralField("title", 0),
                        LiteralField("subtitle", 1),
                    ),
                ),
            )
            add(
                CallSpec(
                    "DocSection",
                    listOf(
                        LiteralField("title", 0),
                        LiteralField("subtitle", 1),
                    ),
                ),
            )
            add(CallSpec("DocApiSection", listOf(LiteralField("title", 0, "titleKey"))))
            add(CallSpec("DocApiRow", listOf(LiteralField("description", 3, "descriptionKey"))))
            add(
                CallSpec(
                    "DocDemoCardSpec",
                    listOf(
                        LiteralField("title", 0, "titleKey"),
                        LiteralField("description", 1, "descriptionKey"),
                    ),
                ),
            )
            add(
                CallSpec(
                    "demoCardsSection",
                    listOf(
                        LiteralField("title", 1),
                        LiteralField("subtitle", 2),
                    ),
                ),
            )
            addAll(collectDocDemoCardHelperSpecs(source))
        }
        return specs.asSequence().flatMap { spec -> collectLiteralArguments(source, spec) }
    }

    private fun missingMessage(localeTag: String, missing: Collection<String>): String {
        return "$localeTag demo language pack is missing ${missing.size} used demo.text keys: ${missing.take(20)}"
    }

    private fun indirectDebtMessage(localeTag: String, missing: Set<String>): String {
        return buildString {
            appendLine(
                "$localeTag indirect demoText debt changed to ${missing.fingerprint()}. " +
                    "Review whether keys were translated, removed, or newly introduced before updating the baseline.",
            )
            append("First missing keys: ${missing.sorted().take(20)}")
        }
    }

    private fun Set<String>.fingerprint(): MissingKeyFingerprint {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sorted().joinToString("\n").encodeToByteArray())
            .joinToString("") { byte -> "%02x".format(byte) }
        return MissingKeyFingerprint(size, digest)
    }

    private fun collectDocDemoCardHelperSpecs(source: String): List<CallSpec> {
        val declaration = Regex("""\bfun\s+([A-Za-z_][A-Za-z0-9_]*)\s*\(""")
        return declaration.findAll(source).mapNotNull { match ->
            val openParen = source.indexOf('(', match.range.first)
            val closeParen = source.findMatchingDelimiter(openParen, '(', ')') ?: return@mapNotNull null
            val returnTypeStart = source.indexOf(':', closeParen + 1)
            if (returnTypeStart < 0) return@mapNotNull null
            val bodyStart = source.findFunctionBodyStart(returnTypeStart) ?: return@mapNotNull null
            val returnType = source.substring(returnTypeStart + 1, bodyStart).trim()
            if (returnType != "DocDemoCardSpec") return@mapNotNull null

            val parameters = source.substring(openParen + 1, closeParen)
                .splitTopLevelArguments()
                .mapNotNull { parameter ->
                    parameter.substringBefore(':').trim().takeIf { it.matches(KOTLIN_IDENTIFIER) }
                }
            val functionEnd = source.findNextTopLevelFunction(bodyStart)
            val body = source.substring(bodyStart, functionEnd)
            val fields = buildList {
                parameters.indexOf("title").takeIf { it >= 0 }?.let { index ->
                    add(
                        LiteralField(
                            name = "title",
                            position = index,
                            skipKey = if (TITLE_KEY_ARGUMENT.containsMatchIn(body)) ALWAYS_SKIP_KEY else null,
                        ),
                    )
                }
                parameters.indexOf("description").takeIf { it >= 0 }?.let { index ->
                    add(
                        LiteralField(
                            name = "description",
                            position = index,
                            skipKey = if (DESCRIPTION_KEY_ARGUMENT.containsMatchIn(body)) ALWAYS_SKIP_KEY else null,
                        ),
                    )
                }
            }
            fields.takeIf { it.isNotEmpty() }?.let { CallSpec(match.groupValues[1], it) }
        }.toList()
    }

    private fun collectLiteralArguments(source: String, spec: CallSpec): Sequence<String> {
        val call = Regex("""\b${Regex.escape(spec.name)}\s*\(""")
        return call.findAll(source).mapNotNull { match ->
            val openParen = source.indexOf('(', match.range.first)
            val closeParen = source.findMatchingDelimiter(openParen, '(', ')') ?: return@mapNotNull null
            source.substring(openParen + 1, closeParen).parseCallArguments()
        }.flatMap { arguments ->
            spec.fields.asSequence().mapNotNull { field ->
                if (field.skipKey == ALWAYS_SKIP_KEY) return@mapNotNull null
                if (field.skipKey != null && arguments.named[field.skipKey].isMeaningfulKeyExpression()) {
                    return@mapNotNull null
                }
                val expression = arguments.named[field.name] ?: arguments.positional.getOrNull(field.position)
                expression?.decodeRegularKotlinStringLiteral()
            }
        }
    }

    private fun String.parseCallArguments(): ParsedArguments {
        val positional = mutableListOf<String>()
        val named = linkedMapOf<String, String>()
        splitTopLevelArguments().forEach { argument ->
            val assignment = argument.findTopLevelAssignment()
            if (assignment >= 0) {
                val name = argument.substring(0, assignment).trim()
                if (name.matches(KOTLIN_IDENTIFIER)) {
                    named[name] = argument.substring(assignment + 1).trim()
                    return@forEach
                }
            }
            positional += argument.trim()
        }
        return ParsedArguments(positional = positional, named = named)
    }

    private fun String.splitTopLevelArguments(): List<String> {
        val result = mutableListOf<String>()
        var start = 0
        var parentheses = 0
        var brackets = 0
        var braces = 0
        var inString = false
        var inChar = false
        var escaped = false
        forEachIndexed { index, char ->
            if (inString || inChar) {
                if (escaped) {
                    escaped = false
                } else if (char == '\\') {
                    escaped = true
                } else if (inString && char == '"') {
                    inString = false
                } else if (inChar && char == '\'') {
                    inChar = false
                }
                return@forEachIndexed
            }
            when (char) {
                '"' -> inString = true
                '\'' -> inChar = true
                '(' -> parentheses++
                ')' -> parentheses--
                '[' -> brackets++
                ']' -> brackets--
                '{' -> braces++
                '}' -> braces--
                ',' -> if (parentheses == 0 && brackets == 0 && braces == 0) {
                    result += substring(start, index).trim()
                    start = index + 1
                }
            }
        }
        substring(start).trim().takeIf { it.isNotEmpty() }?.let(result::add)
        return result
    }

    private fun String.findTopLevelAssignment(): Int {
        var parentheses = 0
        var brackets = 0
        var braces = 0
        var inString = false
        var inChar = false
        var escaped = false
        forEachIndexed { index, char ->
            if (inString || inChar) {
                if (escaped) {
                    escaped = false
                } else if (char == '\\') {
                    escaped = true
                } else if (inString && char == '"') {
                    inString = false
                } else if (inChar && char == '\'') {
                    inChar = false
                }
                return@forEachIndexed
            }
            when (char) {
                '"' -> inString = true
                '\'' -> inChar = true
                '(' -> parentheses++
                ')' -> parentheses--
                '[' -> brackets++
                ']' -> brackets--
                '{' -> braces++
                '}' -> braces--
                '=' -> if (
                    parentheses == 0 && brackets == 0 && braces == 0 &&
                    getOrNull(index - 1) !in setOf('=', '!', '<', '>') && getOrNull(index + 1) != '='
                ) {
                    return index
                }
            }
        }
        return -1
    }

    private fun String.findMatchingDelimiter(start: Int, open: Char, close: Char): Int? {
        if (getOrNull(start) != open) return null
        var depth = 0
        var inString = false
        var inChar = false
        var escaped = false
        for (index in start until length) {
            val char = this[index]
            if (inString || inChar) {
                if (escaped) {
                    escaped = false
                } else if (char == '\\') {
                    escaped = true
                } else if (inString && char == '"') {
                    inString = false
                } else if (inChar && char == '\'') {
                    inChar = false
                }
                continue
            }
            when (char) {
                '"' -> inString = true
                '\'' -> inChar = true
                open -> depth++
                close -> {
                    depth--
                    if (depth == 0) return index
                }
            }
        }
        return null
    }

    private fun String.findFunctionBodyStart(returnTypeStart: Int): Int? {
        var index = returnTypeStart + 1
        while (index < length) {
            when (this[index]) {
                '=', '{' -> return index
                '\n' -> if (substring(returnTypeStart + 1, index).contains("DocDemoCardSpec")) {
                    var next = index + 1
                    while (next < length && this[next].isWhitespace()) next++
                    if (getOrNull(next) == '=' || getOrNull(next) == '{') return next
                }
            }
            index++
        }
        return null
    }

    private fun String.findNextTopLevelFunction(start: Int): Int {
        return Regex("""(?m)^\s*(?:private\s+|internal\s+|public\s+)?(?:@Composable\s+)?fun\s+""")
            .find(this, start + 1)
            ?.range
            ?.first
            ?: length
    }

    private fun String.maskTripleQuotedStringsAndComments(): String {
        val output = toCharArray()
        var index = 0
        var blockCommentDepth = 0
        while (index < length) {
            when {
                blockCommentDepth > 0 && startsWith("/*", index) -> {
                    output[index] = ' '
                    output[index + 1] = ' '
                    blockCommentDepth++
                    index += 2
                }
                blockCommentDepth > 0 && startsWith("*/", index) -> {
                    output[index] = ' '
                    output[index + 1] = ' '
                    blockCommentDepth--
                    index += 2
                }
                blockCommentDepth > 0 -> {
                    if (output[index] != '\n') output[index] = ' '
                    index++
                }
                startsWith("//", index) -> {
                    while (index < length && this[index] != '\n') {
                        output[index] = ' '
                        index++
                    }
                }
                startsWith("/*", index) -> {
                    output[index] = ' '
                    output[index + 1] = ' '
                    blockCommentDepth = 1
                    index += 2
                }
                startsWith("\"\"\"", index) -> {
                    repeat(3) { offset -> output[index + offset] = ' ' }
                    index += 3
                    while (index < length && !startsWith("\"\"\"", index)) {
                        if (output[index] != '\n') output[index] = ' '
                        index++
                    }
                    if (index < length) {
                        repeat(3) { offset -> output[index + offset] = ' ' }
                        index += 3
                    }
                }
                this[index] == '"' || this[index] == '\'' -> {
                    val quote = this[index]
                    index++
                    var escaped = false
                    while (index < length) {
                        val char = this[index]
                        if (escaped) {
                            escaped = false
                        } else if (char == '\\') {
                            escaped = true
                        } else if (char == quote) {
                            index++
                            break
                        }
                        index++
                    }
                }
                else -> index++
            }
        }
        return output.concatToString()
    }

    private fun String?.isMeaningfulKeyExpression(): Boolean {
        val normalized = this?.trim().orEmpty()
        return normalized.isNotEmpty() && normalized != "null"
    }

    private fun String.decodeRegularKotlinStringLiteral(): String? {
        val match = REGULAR_STRING_LITERAL.matchEntire(trim()) ?: return null
        return match.groupValues[1].decodeKotlinStringLiteral()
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

    private data class LiteralField(
        val name: String,
        val position: Int,
        val skipKey: String? = null,
    )

    private data class CallSpec(
        val name: String,
        val fields: List<LiteralField>,
    )

    private data class ParsedArguments(
        val positional: List<String>,
        val named: Map<String, String>,
    )

    private data class MissingKeyFingerprint(
        val count: Int,
        val sha256: String,
    )

    private companion object {
        const val ALWAYS_SKIP_KEY = "<always-skip>"
        val KNOWN_INDIRECT_MISSING_ZH = MissingKeyFingerprint(
            395,
            "431852da0b82c16593a32939c8c158bc2b419f43a23210a0a46b49c48cb9e15b",
        )
        val KNOWN_INDIRECT_MISSING_EN = MissingKeyFingerprint(
            287,
            "43f336b99f0bbcabbe34e220fd46bc18b12a615b0bcce90f9ad56563ecc7cf49",
        )
        val QUESTION_MARK_CORRUPTION = Regex("\\?{3,}")
        val KOTLIN_IDENTIFIER = Regex("[A-Za-z_][A-Za-z0-9_]*")
        val REGULAR_STRING_LITERAL = Regex("\"((?:\\\\.|[^\"\\\\])*)\"")
        val TITLE_KEY_ARGUMENT = Regex("""\btitleKey\s*=""")
        val DESCRIPTION_KEY_ARGUMENT = Regex("""\bdescriptionKey\s*=""")
    }
}

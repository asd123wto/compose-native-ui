package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

internal val LocalNativeCodeInspectionEnabled = staticCompositionLocalOf { true }

@Composable
fun NativeCode(
    code: String,
    modifier: Modifier = Modifier,
    language: String? = null,
    trim: Boolean = true,
    highlighter: NativeCodeHighlighter? = null,
    hljs: NativeCodeHighlighter? = null,
    uri: Boolean = false,
    inline: Boolean = false,
    wordWrap: Boolean = false,
    showLineNumbers: Boolean = false,
    internalFontSize: Int? = null,
    internalNoHighlight: Boolean = false,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    style: TextStyle = TextStyle.Default,
    partStyle: NativeCodeStyle = NativeCodeStyle(),
    interactions: NativeCodeInteractions = NativeCodeInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.code
    val resolvedColor = color.takeOrElse { tokens.textColor }
    val resolvedFontSize = if (internalFontSize != null) internalFontSize.sp else if (fontSize == TextUnit.Unspecified) tokens.fontSize else fontSize
    val resolvedStyle = LocalTextStyle.current.merge(
        style.copy(
            color = resolvedColor,
            fontSize = resolvedFontSize,
            fontWeight = fontWeight ?: style.fontWeight ?: FontWeight.Normal,
            fontFamily = style.fontFamily ?: FontFamily.Monospace,
        ),
    )
    val resolvedCode = if (uri) {
        runCatching { nativeDecodeUriComponent(code) }.getOrDefault(code)
    } else {
        code
    }
    val resolvedHighlighter = when {
        internalNoHighlight -> null
        highlighter != null -> highlighter
        hljs != null -> hljs
        NativeThemeDefaults.config.codeHighlighter != null -> NativeThemeDefaults.config.codeHighlighter
        else -> defaultNativeCodeHighlighter
    }
    val highlightColors = tokens.toHighlightColors()
    val highlighted = remember(resolvedCode, language, resolvedHighlighter, trim, highlightColors) {
        resolvedHighlighter?.highlight(
            code = if (trim) resolvedCode.trim() else resolvedCode,
            language = language,
            colors = highlightColors,
        )
    }
    val displayText = when {
        highlighted != null -> null
        else -> resolvedCode
    }
    val codeText = highlighted ?: AnnotatedString(displayText.orEmpty())
    val rootModifier = if (!LocalNativeCodeInspectionEnabled.current) modifier else modifier.nativeSingleRootCustomizationModifier(
        component = "NativeCode",
        enabled = partStyle != NativeCodeStyle() || interactions != NativeCodeInteractions(),
        interactions = interactions.root,
        stateFactory = { hovered, pressed ->
            NativeCodePartState(
                state = nativeR6PartState(hovered, pressed),
                inline = inline,
                wordWrap = wordWrap,
                showLineNumbers = showLineNumbers,
                highlighted = highlighted != null,
            )
        },
        commonState = NativeCodePartState::state,
        style = { partStyle.root?.resolve(it) },
        properties = {
            nativeInspectionProperties(
                "inline" to nativeInspectionBoolean(it.inline),
                "wordWrap" to nativeInspectionBoolean(it.wordWrap),
                "showLineNumbers" to nativeInspectionBoolean(it.showLineNumbers),
                "highlighted" to nativeInspectionBoolean(it.highlighted),
            )
        },
    )
    val content: @Composable () -> Unit = {
        Text(
            text = codeText,
            modifier = if (wordWrap) Modifier.fillMaxWidth() else Modifier,
            style = resolvedStyle,
        )
    }

    if (inline) {
        Box(modifier = rootModifier.wrapContentWidth()) {
            CompositionLocalProvider(LocalContentColor provides resolvedColor) {
                ProvideTextStyle(resolvedStyle) { content() }
            }
        }
        return
    }

    val scrollState = if (wordWrap) null else rememberScrollState()
    val containerModifier = if (wordWrap) {
        rootModifier
    } else {
        rootModifier.horizontalScroll(scrollState!!)
    }

    Column(modifier = containerModifier) {
        if (showLineNumbers && !wordWrap) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = makeLineNumbers(displayText ?: codeText.text),
                    modifier = Modifier.padding(end = 12.dp),
                    style = resolvedStyle.copy(
                        color = tokens.lineNumberTextColor,
                        fontWeight = tokens.fontWeightStrong.toFontWeight(),
                    ),
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    CompositionLocalProvider(LocalContentColor provides resolvedColor) {
                        ProvideTextStyle(resolvedStyle) {
                            SelectionContainer { content() }
                        }
                    }
                }
            }
        } else {
            CompositionLocalProvider(LocalContentColor provides resolvedColor) {
                ProvideTextStyle(resolvedStyle) {
                    SelectionContainer { content() }
                }
            }
        }
    }
}

private fun nativeDecodeUriComponent(value: String): String {
    if ('%' !in value) return value
    val builder = StringBuilder(value.length)
    var index = 0
    while (index < value.length) {
        val char = value[index]
        if (char != '%') {
            builder.append(char)
            index += 1
            continue
        }

        val bytes = mutableListOf<Byte>()
        while (index < value.length && value[index] == '%') {
            if (index + 2 >= value.length) error("Incomplete percent escape")
            val high = value[index + 1].digitToIntOrNull(16) ?: error("Invalid percent escape")
            val low = value[index + 2].digitToIntOrNull(16) ?: error("Invalid percent escape")
            bytes += ((high shl 4) + low).toByte()
            index += 3
        }
        builder.append(bytes.toByteArray().decodeToString())
    }
    return builder.toString()
}

private fun makeLineNumbers(text: String): String {
    if (text.isEmpty()) return "1"
    val numbers = mutableListOf<Int>()
    var current = 1
    var lastWasNewline = false
    text.forEach { ch ->
        if (ch == '\n') {
            lastWasNewline = true
            numbers += current
            current += 1
        } else {
            lastWasNewline = false
        }
    }
    if (!lastWasNewline) {
        numbers += current
    }
    return numbers.joinToString("\n")
}

private fun Int.toFontWeight(): FontWeight = FontWeight(this.coerceIn(100, 900))

private val defaultNativeCodeHighlighter = NativeCodeHighlighter { code, language, colors ->
    highlightCode(code, language, colors)
}

private data class NativeCodeRegex(
    val regex: Regex,
    val group: Int = 0,
    val skipProtected: Boolean = true,
)

private data class NativeCodeLanguageProfile(
    val keywords: Set<String>,
    val literals: Set<String> = commonCodeLiterals,
    val builtIns: Set<String> = commonCodeBuiltIns,
    val ignoreCase: Boolean = false,
    val commentPatterns: List<Regex> = cLikeCodeCommentPatterns,
    val sectionPatterns: List<NativeCodeRegex> = emptyList(),
    val titlePatterns: List<NativeCodeRegex> = declarationTitlePatterns,
    val builtInPatterns: List<NativeCodeRegex> = emptyList(),
    val literalPatterns: List<NativeCodeRegex> = emptyList(),
    val plainText: Boolean = false,
)

private fun highlightCode(
    code: String,
    language: String?,
    colors: NativeCodeHighlightColors,
): AnnotatedString? {
    val languageId = normalizeCodeLanguage(language) ?: return null
    if (code.isEmpty()) return AnnotatedString("")
    val profile = nativeCodeLanguageProfiles[languageId] ?: genericCodeLanguageProfile
    if (profile.plainText) return null
    val builder = AnnotatedString.Builder(code)

    val stringRanges = applyStringRanges(builder, code, colors.string)
    val commentRanges = applyCommentRanges(builder, code, profile.commentPatterns, stringRanges, colors.comment)
    val protectedRanges = stringRanges + commentRanges
    val excludedWords = profile.keywords + profile.literals

    applyPatternRanges(builder, code, profile.sectionPatterns, colors.section, protectedRanges)
    applyNumberRanges(builder, code, colors.number, protectedRanges)
    applyKeywordRanges(builder, code, profile.keywords, colors.keyword, protectedRanges, profile.ignoreCase)
    applyKeywordRanges(builder, code, profile.literals, colors.literal, protectedRanges, profile.ignoreCase)
    applyKeywordRanges(builder, code, profile.builtIns, colors.builtIn, protectedRanges, profile.ignoreCase)
    applyPatternRanges(builder, code, profile.literalPatterns, colors.literal, protectedRanges)
    applyPatternRanges(builder, code, profile.builtInPatterns, colors.builtIn, protectedRanges, excludedWords = excludedWords)
    applyPatternRanges(
        builder = builder,
        code = code,
        patterns = profile.titlePatterns,
        color = colors.title,
        protectedRanges = protectedRanges,
        excludedWords = excludedWords,
    )
    return builder.toAnnotatedString()
}

private fun normalizeCodeLanguage(language: String?): String? {
    val normalized = language
        ?.trim()
        ?.lowercase()
        ?.removePrefix("language-")
        ?.replace("_", "-")
        ?.takeIf { it.isNotBlank() }
        ?: return null
    return nativeCodeLanguageAliases[normalized] ?: normalized
}

private fun applyCommentRanges(
    builder: AnnotatedString.Builder,
    code: String,
    patterns: List<Regex>,
    stringRanges: List<IntRange>,
    color: Color,
): List<IntRange> {
    val ranges = collectRanges(code, patterns.map { NativeCodeRegex(it) }) { _, range ->
        !stringRanges.containsIndex(range.first)
    }
    ranges.forEach { range ->
        builder.addStyle(SpanStyle(color = color, fontStyle = FontStyle.Italic), range.first, range.last + 1)
    }
    return ranges
}

private fun applyStringRanges(builder: AnnotatedString.Builder, code: String, color: Color): List<IntRange> {
    val ranges = collectRanges(code, nativeCodeStringPatterns) { _, _ -> true }
    ranges.forEach { range ->
        builder.addStyle(SpanStyle(color = color), range.first, range.last + 1)
    }
    return ranges
}

private fun applyNumberRanges(
    builder: AnnotatedString.Builder,
    code: String,
    color: Color,
    protectedRanges: List<IntRange>,
) {
    numberPattern.findAll(code).forEach {
        if (!protectedRanges.containsIndex(it.range.first)) {
            builder.addStyle(SpanStyle(color = color), it.range.first, it.range.last + 1)
        }
    }
}

private fun applyKeywordRanges(
    builder: AnnotatedString.Builder,
    code: String,
    keywords: Set<String>,
    color: Color,
    protectedRanges: List<IntRange>,
    ignoreCase: Boolean,
) {
    if (keywords.isEmpty()) return
    val options = if (ignoreCase) setOf(RegexOption.IGNORE_CASE) else emptySet()
    val keywordRegex = Regex("""\b(?:${keywords.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }})\b""", options)
    keywordRegex.findAll(code).forEach {
        if (!protectedRanges.containsIndex(it.range.first)) {
            builder.addStyle(SpanStyle(color = color, fontWeight = FontWeight.SemiBold), it.range.first, it.range.last + 1)
        }
    }
}

private fun applyPatternRanges(
    builder: AnnotatedString.Builder,
    code: String,
    patterns: List<NativeCodeRegex>,
    color: Color,
    protectedRanges: List<IntRange>,
    excludedWords: Set<String> = emptySet(),
) {
    val excludedWordsLowercase = excludedWords.mapTo(mutableSetOf()) { it.lowercase() }
    collectRanges(code, patterns) { pattern, range ->
        val text = code.substring(range.first, range.last + 1)
        val normalizedText = text.trim().lowercase()
        val protected = protectedRanges.containsIndex(range.first)
        val excluded = normalizedText in excludedWordsLowercase
        !excluded && (!protected || !pattern.skipProtected)
    }.forEach { range ->
        builder.addStyle(SpanStyle(color = color), range.first, range.last + 1)
    }
}

private fun collectRanges(
    code: String,
    patterns: List<NativeCodeRegex>,
    shouldInclude: (NativeCodeRegex, IntRange) -> Boolean,
): List<IntRange> {
    val ranges = mutableListOf<IntRange>()
    patterns.forEach { pattern ->
        pattern.regex.findAll(code).forEach { match ->
            val range = if (pattern.group == 0) {
                match.range
            } else {
                match.nativeGroupRange(pattern.group) ?: return@forEach
            }
            if (range.first <= range.last && shouldInclude(pattern, range) && ranges.none { it.overlaps(range) }) {
                ranges += range
            }
        }
    }
    return ranges.sortedBy { it.first }
}

private fun MatchResult.nativeGroupRange(group: Int): IntRange? {
    val groupValue = groups[group]?.value ?: return null
    if (groupValue.isEmpty()) return null
    val relativeStart = value.indexOf(groupValue)
    if (relativeStart < 0) return null
    val start = range.first + relativeStart
    return start until start + groupValue.length
}

private fun IntRange.overlaps(other: IntRange): Boolean =
    first <= other.last && other.first <= last

private fun List<IntRange>.containsIndex(index: Int): Boolean = any { index in it }

private val numberPattern = Regex("""\b(?:0[xX][0-9A-Fa-f_]+|\d[\d_]*(?:\.\d[\d_]*)?(?:[eE][+-]?\d+)?)\b""")
private val slashLineCommentPattern = Regex("""(?m)//[^\r\n]*""")
private val slashBlockCommentPattern = Regex("""(?s)/\*.*?\*/""")
private val hashLineCommentPattern = Regex("""(?m)#[^\r\n]*""")
private val sqlLineCommentPattern = Regex("""(?m)--[^\r\n]*""")
private val htmlCommentPattern = Regex("""(?s)<!--.*?-->""")
internal val nativeCodeShellVariablePattern =
    Regex("""\$(?:[A-Za-z_][A-Za-z0-9_]*|\{[A-Za-z_][A-Za-z0-9_]*\})""")
private val cLikeCodeCommentPatterns = listOf(slashLineCommentPattern, slashBlockCommentPattern)
private val hashCodeCommentPatterns = listOf(hashLineCommentPattern)
private val emptyCodeCommentPatterns = emptyList<Regex>()
private val nativeCodeStringPatterns = listOf(
    NativeCodeRegex(Regex("(?s)\"\"\".*?\"\"\"|'''.*?'''")),
    NativeCodeRegex(Regex("(?s)`(?:\\\\.|[^`\\\\])*`")),
    NativeCodeRegex(Regex(""""(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'""")),
)

private val declarationTitlePatterns = listOf(
    NativeCodeRegex(Regex("""\b(?:class|interface|struct|enum|trait|type|record|object|function|def|fun|fn)\s+([A-Za-z_$][A-Za-z0-9_$]*)"""), group = 1),
    NativeCodeRegex(Regex("""\bfunc\s+(?:\([^)]*\)\s*)?([A-Za-z_][A-Za-z0-9_]*)\s*(?=\()"""), group = 1),
    NativeCodeRegex(Regex("""\.\s*([A-Za-z_$][A-Za-z0-9_$]*)\s*(?=\()"""), group = 1),
)

private val commonCodeLiterals = setOf("true", "false", "null", "undefined", "nil", "none")
private val commonCodeBuiltIns = setOf(
    "Array",
    "Boolean",
    "Date",
    "Double",
    "Float",
    "Int",
    "Integer",
    "JSON",
    "List",
    "Map",
    "Math",
    "Number",
    "Promise",
    "Set",
    "String",
    "System",
    "console",
    "print",
    "printf",
    "println",
)
private val genericCodeKeywords = setOf(
    "as",
    "async",
    "await",
    "break",
    "case",
    "catch",
    "class",
    "const",
    "continue",
    "def",
    "do",
    "else",
    "enum",
    "export",
    "extends",
    "finally",
    "for",
    "from",
    "fun",
    "function",
    "if",
    "import",
    "in",
    "interface",
    "let",
    "new",
    "return",
    "static",
    "struct",
    "switch",
    "throw",
    "try",
    "type",
    "val",
    "var",
    "while",
)

private val genericCodeLanguageProfile = NativeCodeLanguageProfile(
    keywords = genericCodeKeywords,
    commentPatterns = cLikeCodeCommentPatterns,
    sectionPatterns = listOf(
        NativeCodeRegex(Regex("""(?m)^(\s*)([A-Za-z_][A-Za-z0-9_.-]*)\s*(?=[:=])"""), group = 2),
    ),
)

private val nativeCodeLanguageAliases = mapOf(
    "c++" to "cpp",
    "cc" to "cpp",
    "cxx" to "cpp",
    "hpp" to "cpp",
    "c#" to "csharp",
    "cs" to "csharp",
    "golang" to "go",
    "kt" to "kotlin",
    "kts" to "kotlin",
    "js" to "javascript",
    "jsx" to "javascript",
    "mjs" to "javascript",
    "cjs" to "javascript",
    "node" to "javascript",
    "nodejs" to "javascript",
    "ts" to "typescript",
    "tsx" to "typescript",
    "py" to "python",
    "rb" to "ruby",
    "rs" to "rust",
    "sh" to "shell",
    "bash" to "shell",
    "zsh" to "shell",
    "fish" to "shell",
    "yml" to "yaml",
    "htm" to "html",
    "xhtml" to "html",
    "vue" to "html",
    "svelte" to "html",
    "scss" to "css",
    "sass" to "css",
    "less" to "css",
    "md" to "markdown",
    "postgres" to "sql",
    "postgresql" to "sql",
    "mysql" to "sql",
    "sqlite" to "sql",
    "text" to "plaintext",
    "txt" to "plaintext",
    "plain" to "plaintext",
)

private val nativeCodeLanguageProfiles: Map<String, NativeCodeLanguageProfile> = mapOf(
    "javascript" to NativeCodeLanguageProfile(
        keywords = genericCodeKeywords + setOf(
            "delete", "get", "implements", "instanceof", "of", "private", "protected", "public", "set", "this", "typeof", "void", "with", "yield",
        ),
        literals = commonCodeLiterals + setOf("NaN", "Infinity"),
        builtIns = commonCodeBuiltIns + setOf("document", "window", "setTimeout", "setInterval", "clearTimeout", "fetch", "require"),
        builtInPatterns = listOf(NativeCodeRegex(Regex("""@\w+"""))),
    ),
    "typescript" to NativeCodeLanguageProfile(
        keywords = genericCodeKeywords + setOf(
            "abstract", "declare", "implements", "infer", "keyof", "module", "namespace", "private", "protected", "public", "readonly", "satisfies", "this", "typeof", "with",
        ),
        literals = commonCodeLiterals + setOf("NaN", "Infinity"),
        builtIns = commonCodeBuiltIns + setOf("Record", "Partial", "Readonly", "Pick", "Omit", "Promise", "unknown", "never", "any"),
        builtInPatterns = listOf(NativeCodeRegex(Regex("""@\w+"""))),
    ),
    "kotlin" to NativeCodeLanguageProfile(
        keywords = genericCodeKeywords + setOf(
            "actual", "annotation", "by", "companion", "constructor", "crossinline", "data", "expect", "field", "file", "get", "init", "inline", "inner", "internal", "is", "lateinit", "noinline", "object", "operator", "out", "override", "package", "param", "private", "property", "protected", "public", "reified", "sealed", "set", "suspend", "tailrec", "this", "value", "vararg", "when", "where",
        ),
        literals = commonCodeLiterals + setOf("Unit"),
        builtIns = commonCodeBuiltIns + setOf("Any", "Composable", "MutableList", "MutableMap", "Result"),
        builtInPatterns = listOf(NativeCodeRegex(Regex("""@\w+"""))),
    ),
    "java" to NativeCodeLanguageProfile(
        keywords = genericCodeKeywords + setOf(
            "abstract", "assert", "boolean", "byte", "char", "double", "final", "float", "implements", "int", "long", "native", "package", "private", "protected", "public", "short", "strictfp", "super", "synchronized", "this", "throws", "transient", "void", "volatile",
        ),
        literals = commonCodeLiterals,
        builtIns = commonCodeBuiltIns + setOf("Exception", "Object", "Optional", "Runnable", "Thread"),
        builtInPatterns = listOf(NativeCodeRegex(Regex("""@\w+"""))),
    ),
    "python" to NativeCodeLanguageProfile(
        keywords = setOf(
            "and", "as", "assert", "async", "await", "break", "class", "continue", "def", "del", "elif", "else", "except", "finally", "for", "from", "global", "if", "import", "in", "is", "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "try", "while", "with", "yield",
        ),
        literals = setOf("True", "False", "None", "Ellipsis"),
        builtIns = commonCodeBuiltIns + setOf("dict", "enumerate", "int", "len", "list", "open", "range", "set", "str", "tuple"),
        commentPatterns = hashCodeCommentPatterns,
        builtInPatterns = listOf(NativeCodeRegex(Regex("""@\w+"""))),
    ),
    "c" to NativeCodeLanguageProfile(
        keywords = setOf(
            "auto", "break", "case", "char", "const", "continue", "default", "do", "double", "else", "enum", "extern", "float", "for", "goto", "if", "inline", "int", "long", "register", "restrict", "return", "short", "signed", "sizeof", "static", "struct", "switch", "typedef", "union", "unsigned", "void", "volatile", "while",
        ),
        literals = commonCodeLiterals + setOf("NULL"),
        builtIns = commonCodeBuiltIns + setOf("FILE", "malloc", "free", "size_t", "std"),
        sectionPatterns = listOf(NativeCodeRegex(Regex("""(?m)^\s*#\s*(include|define|ifdef|ifndef|endif|pragma)\b"""), group = 1)),
    ),
    "cpp" to NativeCodeLanguageProfile(
        keywords = setOf(
            "alignas", "auto", "bool", "break", "case", "catch", "char", "class", "concept", "const", "constexpr", "continue", "decltype", "default", "delete", "do", "double", "else", "enum", "explicit", "export", "extern", "float", "for", "friend", "if", "inline", "int", "long", "mutable", "namespace", "new", "noexcept", "operator", "private", "protected", "public", "return", "short", "signed", "sizeof", "static", "struct", "switch", "template", "this", "throw", "typename", "union", "unsigned", "using", "virtual", "void", "volatile", "while",
        ),
        literals = commonCodeLiterals + setOf("nullptr", "NULL"),
        builtIns = commonCodeBuiltIns + setOf("cin", "cout", "endl", "size_t", "std", "string", "vector"),
        sectionPatterns = listOf(NativeCodeRegex(Regex("""(?m)^\s*#\s*(include|define|ifdef|ifndef|endif|pragma)\b"""), group = 1)),
    ),
    "csharp" to NativeCodeLanguageProfile(
        keywords = genericCodeKeywords + setOf(
            "abstract", "base", "bool", "decimal", "delegate", "event", "explicit", "extern", "fixed", "foreach", "implicit", "internal", "is", "lock", "namespace", "operator", "out", "override", "params", "private", "protected", "public", "readonly", "ref", "sealed", "sizeof", "stackalloc", "this", "typeof", "unchecked", "unsafe", "using", "virtual", "void",
        ),
        literals = commonCodeLiterals,
        builtIns = commonCodeBuiltIns + setOf("Console", "IEnumerable", "Task", "var"),
        builtInPatterns = listOf(NativeCodeRegex(Regex("""\[[A-Za-z_][A-Za-z0-9_]*(?:Attribute)?]"""))),
    ),
    "go" to NativeCodeLanguageProfile(
        keywords = setOf(
            "break", "case", "chan", "const", "continue", "defer", "default", "else", "fallthrough", "for", "func", "go", "goto", "if", "import", "interface", "map", "package", "range", "return", "select", "struct", "switch", "type", "var",
        ),
        literals = commonCodeLiterals + setOf("iota"),
        builtIns = commonCodeBuiltIns + setOf("append", "cap", "close", "complex", "copy", "delete", "fmt", "imag", "len", "make", "new", "panic", "real", "recover"),
    ),
    "rust" to NativeCodeLanguageProfile(
        keywords = setOf(
            "as", "async", "await", "break", "const", "continue", "crate", "dyn", "else", "enum", "extern", "fn", "for", "if", "impl", "in", "let", "loop", "match", "mod", "move", "mut", "pub", "ref", "return", "self", "Self", "static", "struct", "super", "trait", "type", "unsafe", "use", "where", "while",
        ),
        literals = commonCodeLiterals + setOf("Some", "None", "Ok", "Err"),
        builtIns = commonCodeBuiltIns + setOf("Box", "Option", "Result", "String", "Vec", "println"),
        builtInPatterns = listOf(NativeCodeRegex(Regex("""#\[[^\]]+]"""))),
    ),
    "swift" to NativeCodeLanguageProfile(
        keywords = genericCodeKeywords + setOf(
            "actor", "associatedtype", "convenience", "defer", "didSet", "extension", "fileprivate", "guard", "inout", "mutating", "nonmutating", "open", "optional", "private", "protocol", "required", "self", "Self", "subscript", "throws", "where", "willSet",
        ),
        literals = commonCodeLiterals + setOf("nil"),
        builtIns = commonCodeBuiltIns + setOf("Array", "Dictionary", "Double", "Int", "Optional", "String"),
        builtInPatterns = listOf(NativeCodeRegex(Regex("""@\w+"""))),
    ),
    "dart" to NativeCodeLanguageProfile(
        keywords = genericCodeKeywords + setOf(
            "abstract", "base", "covariant", "deferred", "dynamic", "extension", "external", "factory", "final", "implements", "library", "late", "mixin", "on", "operator", "part", "required", "sealed", "typedef", "with",
        ),
        builtIns = commonCodeBuiltIns + setOf("BuildContext", "Future", "List", "Map", "Stream", "Widget"),
        builtInPatterns = listOf(NativeCodeRegex(Regex("""@\w+"""))),
    ),
    "php" to NativeCodeLanguageProfile(
        keywords = genericCodeKeywords + setOf(
            "abstract", "array", "clone", "declare", "echo", "enddeclare", "endfor", "endforeach", "endif", "endswitch", "extends", "final", "foreach", "global", "implements", "include", "include_once", "instanceof", "namespace", "private", "protected", "public", "require", "require_once", "trait", "use",
        ),
        literals = commonCodeLiterals + setOf("TRUE", "FALSE", "NULL"),
        commentPatterns = cLikeCodeCommentPatterns + hashCodeCommentPatterns,
        builtInPatterns = listOf(NativeCodeRegex(Regex("""\$\w+"""))),
    ),
    "ruby" to NativeCodeLanguageProfile(
        keywords = setOf(
            "alias", "and", "begin", "break", "case", "class", "def", "defined", "do", "else", "elsif", "end", "ensure", "for", "if", "in", "module", "next", "not", "or", "redo", "rescue", "retry", "return", "self", "super", "then", "undef", "unless", "until", "when", "while", "yield",
        ),
        literals = setOf("true", "false", "nil"),
        builtIns = commonCodeBuiltIns + setOf("Array", "Hash", "Integer", "String", "puts", "require"),
        commentPatterns = hashCodeCommentPatterns,
        builtInPatterns = listOf(NativeCodeRegex(Regex("""[@$]\w+"""))),
    ),
    "scala" to NativeCodeLanguageProfile(
        keywords = genericCodeKeywords + setOf(
            "abstract", "case", "catch", "extends", "final", "given", "implicit", "lazy", "match", "object", "override", "private", "protected", "sealed", "then", "trait", "using", "with",
        ),
        literals = commonCodeLiterals + setOf("Nil", "None", "Some"),
        builtIns = commonCodeBuiltIns + setOf("Any", "Future", "List", "Map", "Option", "Seq"),
    ),
    "sql" to NativeCodeLanguageProfile(
        keywords = setOf(
            "add", "alter", "and", "as", "asc", "between", "by", "case", "create", "delete", "desc", "distinct", "drop", "else", "end", "exists", "from", "group", "having", "in", "insert", "into", "is", "join", "left", "like", "limit", "not", "null", "on", "or", "order", "outer", "right", "select", "set", "table", "then", "union", "update", "values", "when", "where",
        ),
        literals = setOf("true", "false", "null"),
        builtIns = setOf("avg", "count", "date", "max", "min", "sum", "timestamp"),
        ignoreCase = true,
        commentPatterns = listOf(sqlLineCommentPattern, slashBlockCommentPattern),
    ),
    "shell" to NativeCodeLanguageProfile(
        keywords = setOf(
            "case", "do", "done", "elif", "else", "esac", "export", "fi", "for", "function", "if", "in", "local", "readonly", "return", "select", "then", "until", "while",
        ),
        literals = setOf("true", "false"),
        builtIns = commonCodeBuiltIns + setOf("awk", "cat", "cd", "curl", "echo", "grep", "jq", "mkdir", "printf", "sed", "test"),
        commentPatterns = hashCodeCommentPatterns,
        builtInPatterns = listOf(NativeCodeRegex(nativeCodeShellVariablePattern)),
    ),
    "json" to NativeCodeLanguageProfile(
        keywords = emptySet(),
        literals = commonCodeLiterals,
        builtIns = emptySet(),
        commentPatterns = emptyCodeCommentPatterns,
        sectionPatterns = listOf(
            NativeCodeRegex(Regex(""""(?:\\.|[^"\\])*"\s*:"""), skipProtected = false),
        ),
        titlePatterns = emptyList(),
    ),
    "jsonc" to NativeCodeLanguageProfile(
        keywords = emptySet(),
        literals = commonCodeLiterals,
        builtIns = emptySet(),
        commentPatterns = cLikeCodeCommentPatterns,
        sectionPatterns = listOf(
            NativeCodeRegex(Regex(""""(?:\\.|[^"\\])*"\s*:"""), skipProtected = false),
        ),
        titlePatterns = emptyList(),
    ),
    "yaml" to NativeCodeLanguageProfile(
        keywords = emptySet(),
        literals = commonCodeLiterals + setOf("yes", "no", "on", "off"),
        builtIns = emptySet(),
        commentPatterns = hashCodeCommentPatterns,
        sectionPatterns = listOf(
            NativeCodeRegex(Regex("""(?m)^(\s*)([A-Za-z0-9_.-]+)\s*:"""), group = 2),
        ),
        titlePatterns = listOf(NativeCodeRegex(Regex("""(?m)^---|\.\.\.$"""))),
    ),
    "html" to NativeCodeLanguageProfile(
        keywords = emptySet(),
        literals = emptySet(),
        builtIns = emptySet(),
        commentPatterns = listOf(htmlCommentPattern),
        sectionPatterns = listOf(
            NativeCodeRegex(Regex("""</?\s*([A-Za-z][A-Za-z0-9:.-]*)"""), group = 1),
        ),
        builtInPatterns = listOf(NativeCodeRegex(Regex("""\s([A-Za-z_:][A-Za-z0-9_:.-]*)\s*="""), group = 1)),
        literalPatterns = listOf(NativeCodeRegex(Regex("""&[A-Za-z0-9#]+;"""))),
        titlePatterns = emptyList(),
    ),
    "xml" to NativeCodeLanguageProfile(
        keywords = emptySet(),
        literals = emptySet(),
        builtIns = emptySet(),
        commentPatterns = listOf(htmlCommentPattern),
        sectionPatterns = listOf(
            NativeCodeRegex(Regex("""</?\s*([A-Za-z][A-Za-z0-9:.-]*)"""), group = 1),
        ),
        builtInPatterns = listOf(NativeCodeRegex(Regex("""\s([A-Za-z_:][A-Za-z0-9_:.-]*)\s*="""), group = 1)),
        literalPatterns = listOf(NativeCodeRegex(Regex("""&[A-Za-z0-9#]+;"""))),
        titlePatterns = emptyList(),
    ),
    "css" to NativeCodeLanguageProfile(
        keywords = setOf("and", "from", "important", "not", "only", "or", "screen", "to"),
        literals = setOf("auto", "block", "flex", "grid", "inherit", "inline", "none", "relative", "solid", "transparent"),
        builtIns = setOf("calc", "clamp", "linear-gradient", "max", "min", "rgb", "rgba", "var"),
        commentPatterns = listOf(slashBlockCommentPattern),
        sectionPatterns = listOf(
            NativeCodeRegex(Regex("""(?m)([-A-Za-z_][-\w]*)\s*:"""), group = 1),
        ),
        titlePatterns = listOf(
            NativeCodeRegex(Regex("""(?m)([.#]?[A-Za-z_][^{}\n]*)\s*\{"""), group = 1),
        ),
        literalPatterns = listOf(NativeCodeRegex(Regex("""#[0-9A-Fa-f]{3,8}\b"""))),
    ),
    "markdown" to NativeCodeLanguageProfile(
        keywords = emptySet(),
        literals = emptySet(),
        builtIns = emptySet(),
        commentPatterns = listOf(htmlCommentPattern),
        sectionPatterns = listOf(
            NativeCodeRegex(Regex("""(?m)^#{1,6}\s+.*$""")),
            NativeCodeRegex(Regex("""(?m)^\s*[-*+]\s+""")),
        ),
        literalPatterns = listOf(
            NativeCodeRegex(Regex("""\[[^]]+]\([^)]+\)""")),
        ),
        titlePatterns = emptyList(),
    ),
    "plaintext" to NativeCodeLanguageProfile(
        keywords = emptySet(),
        builtIns = emptySet(),
        commentPatterns = emptyCodeCommentPatterns,
        plainText = true,
    ),
)

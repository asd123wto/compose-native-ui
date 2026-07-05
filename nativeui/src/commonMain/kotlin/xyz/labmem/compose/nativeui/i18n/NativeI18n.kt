package xyz.labmem.compose.nativeui.i18n

import androidx.compose.runtime.Immutable

/**
 * @author ltty
 */
object NativeI18nNamespaces {
    const val NativeUi: String = "nativeui"
    const val Application: String = "application"
}

/**
 * @author ltty
 */
@Immutable
data class NativeI18nBundle(
    val localeTag: String,
    val messages: Map<String, String>,
    val namespace: String = NativeI18nNamespaces.NativeUi,
) {
    fun message(
        key: String,
        args: Map<String, Any?> = emptyMap(),
        fallback: String? = null,
    ): String {
        val pattern = messages[key]?.takeIf { it.isUsableI18nMessage() } ?: return fallback ?: key
        return NativeMessageFormat.format(
            pattern = pattern,
            args = args,
            localeTag = localeTag,
        )
    }

    fun withMessages(overrides: Map<String, String>): NativeI18nBundle {
        return copy(messages = messages + overrides)
    }

    companion object {
        fun fromJson(
            localeTag: String,
            json: String,
            namespace: String = NativeI18nNamespaces.NativeUi,
        ): NativeI18nBundle {
            val root = NativeJsonParser(json).parseObject()
            val resolvedLocaleTag = root["name"] as? String ?: localeTag
            val messages = linkedMapOf<String, String>()

            fun flatten(prefix: String, value: Any?) {
                when (value) {
                    is String -> {
                        if (prefix != "name") messages[prefix] = value
                    }
                    is Map<*, *> -> {
                        value.forEach { (key, child) ->
                            if (key is String) {
                                val nextPrefix = if (prefix.isEmpty()) key else "$prefix.$key"
                                flatten(nextPrefix, child)
                            }
                        }
                    }
                    else -> Unit
                }
            }

            flatten("", root)
            return NativeI18nBundle(
                localeTag = resolvedLocaleTag,
                messages = messages,
                namespace = namespace,
            )
        }
    }
}

private fun String.isUsableI18nMessage(): Boolean {
    val normalized = trim()
    return normalized.isNotEmpty() && !normalized.equals("null", ignoreCase = true)
}

/**
 * @author ltty
 */
@Immutable
data class NativeI18n(
    val bundles: Map<String, NativeI18nBundle>,
    val defaultLocaleTag: String = "zh-CN",
) {
    fun bundle(localeTag: String): NativeI18nBundle {
        return bundles[localeTag]
            ?: bundles[defaultLocaleTag]
            ?: NativeI18nBundles.forLocaleTag(defaultLocaleTag)
    }

    companion object {
        fun default(): NativeI18n = NativeI18n(
            bundles = NativeI18nRegistry.availableLocaleTags().associateWith { localeTag ->
                NativeI18nBundles.forLocaleTag(localeTag)
            },
        )
    }
}

/**
 * @author ltty
 */
object NativeI18nRegistry {
    var defaultLocaleTag: String = "zh-CN"

    private val registeredBundles = linkedMapOf<String, LinkedHashMap<String, NativeI18nBundle>>()

    fun register(
        bundle: NativeI18nBundle,
        replace: Boolean = true,
    ): NativeI18nBundle {
        val localeBundles = registeredBundles.getOrPut(bundle.localeTag) { linkedMapOf() }
        if (replace || bundle.namespace !in localeBundles) {
            localeBundles[bundle.namespace] = bundle
        }
        return bundle
    }

    fun registerJson(
        localeTag: String,
        json: String,
        namespace: String = NativeI18nNamespaces.Application,
        replace: Boolean = true,
    ): NativeI18nBundle {
        return register(
            bundle = NativeI18nBundle.fromJson(
                localeTag = localeTag,
                json = json,
                namespace = namespace,
            ),
            replace = replace,
        )
    }

    fun bundle(localeTag: String): NativeI18nBundle {
        val exact = registeredBundles[localeTag]
        val fallback = if (localeTag == defaultLocaleTag) null else registeredBundles[defaultLocaleTag]
        val resolvedLocaleTag = when {
            exact != null -> localeTag
            fallback != null -> defaultLocaleTag
            else -> localeTag
        }
        val messages = linkedMapOf<String, String>()
        messages.putAll(NativeI18nFallback.forLocaleTag(resolvedLocaleTag).messages)
        fallback?.values?.forEach { messages.putAll(it.messages) }
        exact?.values?.forEach { messages.putAll(it.messages) }
        return NativeI18nBundle(
            localeTag = resolvedLocaleTag,
            messages = messages,
            namespace = "merged",
        )
    }

    fun availableLocaleTags(): Set<String> {
        return linkedSetOf("zh-CN", "en-US") + registeredBundles.keys
    }

    fun clear() {
        registeredBundles.clear()
    }
}

/**
 * @author ltty
 */
object NativeI18nBundles {
    val zhCN: NativeI18nBundle
        get() = NativeI18nRegistry.bundle("zh-CN")

    val enUS: NativeI18nBundle
        get() = NativeI18nRegistry.bundle("en-US")

    fun forLocaleTag(localeTag: String): NativeI18nBundle {
        return NativeI18nRegistry.bundle(localeTag)
    }
}

/**
 * @author ltty
 */
@Immutable
data class NativeI18nLoadResult(
    val loaded: Int,
    val errors: List<String> = emptyList(),
) {
    val successful: Boolean
        get() = errors.isEmpty()

    operator fun plus(other: NativeI18nLoadResult): NativeI18nLoadResult {
        return NativeI18nLoadResult(
            loaded = loaded + other.loaded,
            errors = errors + other.errors,
        )
    }
}

expect object NativeI18nRuntime {
    fun loadNativeUiDefaults(): NativeI18nLoadResult

    fun loadResource(
        path: String,
        namespace: String = NativeI18nNamespaces.Application,
    ): NativeI18nBundle

    fun loadResources(
        paths: List<String>,
        namespace: String = NativeI18nNamespaces.Application,
    ): NativeI18nLoadResult

    fun loadFile(
        path: String,
        namespace: String = NativeI18nNamespaces.Application,
    ): NativeI18nBundle
}

expect object NativeMessageFormat {
    fun format(
        pattern: String,
        args: Map<String, Any?> = emptyMap(),
        localeTag: String = "zh-CN",
    ): String
}

private object NativeI18nFallback {
    private val zhCN = NativeI18nBundle(
        localeTag = "zh-CN",
        namespace = NativeI18nNamespaces.NativeUi,
        messages = mapOf(
            "global.confirm" to "确认",
            "global.cancel" to "取消",
            "global.clear" to "清除",
            "global.undo" to "撤销",
            "global.redo" to "重做",
            "global.loading" to "加载中",
            "empty.description" to "无数据",
            "input.placeholder" to "请输入",
            "inputNumber.placeholder" to "请输入",
            "select.placeholder" to "请选择",
            "select.notFound" to "暂无匹配",
            "select.createOption" to "创建选项：{value}",
            "cascader.placeholder" to "请选择",
            "cascader.notFound" to "暂无匹配",
            "dialog.confirm" to "确认",
            "dialog.cancel" to "取消",
            "colorPicker.confirm" to "确认",
            "colorPicker.clear" to "清除",
            "colorPicker.nativeChooserTitle" to "选择颜色",
            "datePicker.datePlaceholder" to "选择日期",
            "datePicker.datetimePlaceholder" to "选择日期时间",
            "datePicker.dateRangeStartPlaceholder" to "开始日期",
            "datePicker.dateRangeEndPlaceholder" to "结束日期",
            "datePicker.datetimeRangeStartPlaceholder" to "开始日期时间",
            "datePicker.datetimeRangeEndPlaceholder" to "结束日期时间",
            "datePicker.monthPlaceholder" to "选择月份",
            "datePicker.monthRangeStartPlaceholder" to "开始月份",
            "datePicker.monthRangeEndPlaceholder" to "结束月份",
            "datePicker.yearPlaceholder" to "选择年份",
            "datePicker.yearRangeStartPlaceholder" to "开始年份",
            "datePicker.yearRangeEndPlaceholder" to "结束年份",
            "datePicker.quarterPlaceholder" to "选择季度",
            "datePicker.quarterRangeStartPlaceholder" to "开始季度",
            "datePicker.quarterRangeEndPlaceholder" to "结束季度",
            "datePicker.weekPlaceholder" to "选择周",
            "datePicker.timePlaceholder" to "请选择时间",
            "datePicker.clear" to "清除",
            "datePicker.now" to "此刻",
            "datePicker.today" to "今天",
            "datePicker.confirm" to "确认",
            "datePicker.dateFormat" to "yyyy-MM-dd",
            "datePicker.yearFormat" to "yyyy年",
            "datePicker.monthFormat" to "MMM",
            "datePicker.dayFormat" to "eeeeee",
            "datePicker.monthBeforeYear" to "false",
            "datePicker.firstDayOfWeek" to "0",
            "timePicker.placeholder" to "请选择时间",
            "timePicker.clear" to "清除",
            "timePicker.now" to "此刻",
            "timePicker.confirm" to "确认",
            "transfer.selectAll" to "全选",
            "transfer.unselectAll" to "取消全选",
            "transfer.clearAll" to "清除",
            "transfer.total" to "共 {count} 项",
            "transfer.selected" to "已选 {count} 项",
        ),
    )

    private val enUS = NativeI18nBundle(
        localeTag = "en-US",
        namespace = NativeI18nNamespaces.NativeUi,
        messages = mapOf(
            "global.confirm" to "Confirm",
            "global.cancel" to "Cancel",
            "global.clear" to "Clear",
            "global.undo" to "Undo",
            "global.redo" to "Redo",
            "global.loading" to "Loading",
            "empty.description" to "No Data",
            "input.placeholder" to "Please Input",
            "inputNumber.placeholder" to "Please Input",
            "select.placeholder" to "Please Select",
            "select.notFound" to "No Matching Data",
            "select.createOption" to "Create {value}",
            "cascader.placeholder" to "Please Select",
            "cascader.notFound" to "No Matching Data",
            "dialog.confirm" to "Confirm",
            "dialog.cancel" to "Cancel",
            "colorPicker.confirm" to "Confirm",
            "colorPicker.clear" to "Clear",
            "colorPicker.nativeChooserTitle" to "Choose Color",
            "datePicker.datePlaceholder" to "Select Date",
            "datePicker.datetimePlaceholder" to "Select Date and Time",
            "datePicker.dateRangeStartPlaceholder" to "Start Date",
            "datePicker.dateRangeEndPlaceholder" to "End Date",
            "datePicker.datetimeRangeStartPlaceholder" to "Start Date and Time",
            "datePicker.datetimeRangeEndPlaceholder" to "End Date and Time",
            "datePicker.monthPlaceholder" to "Select Month",
            "datePicker.monthRangeStartPlaceholder" to "Start Month",
            "datePicker.monthRangeEndPlaceholder" to "End Month",
            "datePicker.yearPlaceholder" to "Select Year",
            "datePicker.yearRangeStartPlaceholder" to "Start Year",
            "datePicker.yearRangeEndPlaceholder" to "End Year",
            "datePicker.quarterPlaceholder" to "Select Quarter",
            "datePicker.quarterRangeStartPlaceholder" to "Start Quarter",
            "datePicker.quarterRangeEndPlaceholder" to "End Quarter",
            "datePicker.weekPlaceholder" to "Select Week",
            "datePicker.timePlaceholder" to "Select Time",
            "datePicker.clear" to "Clear",
            "datePicker.now" to "Now",
            "datePicker.today" to "Today",
            "datePicker.confirm" to "Confirm",
            "datePicker.dateFormat" to "yyyy-MM-dd",
            "datePicker.yearFormat" to "yyyy",
            "datePicker.monthFormat" to "MMM",
            "datePicker.dayFormat" to "eeeeee",
            "datePicker.monthBeforeYear" to "true",
            "datePicker.firstDayOfWeek" to "6",
            "timePicker.placeholder" to "Select Time",
            "timePicker.clear" to "Clear",
            "timePicker.now" to "Now",
            "timePicker.confirm" to "OK",
            "transfer.selectAll" to "Select all",
            "transfer.unselectAll" to "Unselect all",
            "transfer.clearAll" to "Clear",
            "transfer.total" to "Total {count} items",
            "transfer.selected" to "{count} items selected",
        ),
    )

    fun forLocaleTag(localeTag: String): NativeI18nBundle {
        return when (localeTag) {
            "en-US" -> enUS
            else -> zhCN
        }
    }
}

private class NativeJsonParser(
    private val text: String,
) {
    private var index: Int = 0

    fun parseObject(): Map<String, Any?> {
        val value = parse()
        if (value !is Map<*, *>) error("Expected JSON object")
        val map = linkedMapOf<String, Any?>()
        value.forEach { (key, child) ->
            if (key !is String) error("Expected JSON object key")
            map[key] = child
        }
        return map
    }

    private fun parse(): Any? {
        skipWhitespace()
        val value = parseValue()
        skipWhitespace()
        if (index != text.length) error("Unexpected JSON content at $index")
        return value
    }

    private fun parseValue(): Any? {
        skipWhitespace()
        if (index >= text.length) error("Unexpected end of JSON")
        return when (text[index]) {
            '{' -> parseObjectValue()
            '[' -> parseArrayValue()
            '"' -> parseString()
            't' -> parseLiteral("true", true)
            'f' -> parseLiteral("false", false)
            'n' -> parseLiteral("null", null)
            else -> parseNumber()
        }
    }

    private fun parseObjectValue(): Map<String, Any?> {
        expect('{')
        skipWhitespace()
        val map = linkedMapOf<String, Any?>()
        if (peek('}')) {
            expect('}')
            return map
        }
        while (true) {
            skipWhitespace()
            val key = parseString()
            skipWhitespace()
            expect(':')
            val value = parseValue()
            map[key] = value
            skipWhitespace()
            when {
                peek(',') -> expect(',')
                peek('}') -> {
                    expect('}')
                    return map
                }
                else -> error("Expected ',' or '}' at $index")
            }
        }
    }

    private fun parseArrayValue(): List<Any?> {
        expect('[')
        skipWhitespace()
        val list = mutableListOf<Any?>()
        if (peek(']')) {
            expect(']')
            return list
        }
        while (true) {
            list += parseValue()
            skipWhitespace()
            when {
                peek(',') -> expect(',')
                peek(']') -> {
                    expect(']')
                    return list
                }
                else -> error("Expected ',' or ']' at $index")
            }
        }
    }

    private fun parseString(): String {
        expect('"')
        val output = StringBuilder()
        while (index < text.length) {
            val char = text[index++]
            when (char) {
                '"' -> return output.toString()
                '\\' -> {
                    if (index >= text.length) error("Unexpected end of escape")
                    when (val escaped = text[index++]) {
                        '"', '\\', '/' -> output.append(escaped)
                        'b' -> output.append('\b')
                        'f' -> output.append('\u000C')
                        'n' -> output.append('\n')
                        'r' -> output.append('\r')
                        't' -> output.append('\t')
                        'u' -> {
                            if (index + 4 > text.length) error("Invalid unicode escape")
                            val hex = text.substring(index, index + 4)
                            output.append(hex.toInt(16).toChar())
                            index += 4
                        }
                        else -> error("Invalid escape '$escaped'")
                    }
                }
                else -> output.append(char)
            }
        }
        error("Unterminated JSON string")
    }

    private fun parseNumber(): Number {
        val start = index
        if (peek('-')) index += 1
        while (index < text.length && text[index].isDigit()) index += 1
        if (peek('.')) {
            index += 1
            while (index < text.length && text[index].isDigit()) index += 1
        }
        if (index < text.length && (text[index] == 'e' || text[index] == 'E')) {
            index += 1
            if (index < text.length && (text[index] == '+' || text[index] == '-')) index += 1
            while (index < text.length && text[index].isDigit()) index += 1
        }
        val raw = text.substring(start, index)
        if (raw.isEmpty() || raw == "-") error("Invalid number at $start")
        return if (raw.contains('.') || raw.contains('e', ignoreCase = true)) raw.toDouble() else raw.toLong()
    }

    private fun parseLiteral(
        literal: String,
        value: Any?,
    ): Any? {
        if (!text.startsWith(literal, startIndex = index)) error("Expected $literal at $index")
        index += literal.length
        return value
    }

    private fun expect(char: Char) {
        if (index >= text.length || text[index] != char) error("Expected '$char' at $index")
        index += 1
    }

    private fun peek(char: Char): Boolean {
        return index < text.length && text[index] == char
    }

    private fun skipWhitespace() {
        while (index < text.length && text[index].isWhitespace()) index += 1
    }
}

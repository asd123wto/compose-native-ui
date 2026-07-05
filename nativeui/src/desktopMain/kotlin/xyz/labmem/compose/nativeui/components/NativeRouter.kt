package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/**
 * @author ltty
 */
class NativeRoute(
    val path: String,
    val name: String? = null,
    val children: List<NativeRoute> = emptyList(),
    val content: (@Composable (NativeRouteLocation) -> Unit)? = null,
)

/**
 * @author ltty
 */
sealed class NativeRouteTarget {
    data class Path(
        val path: String,
        val query: Map<String, String> = emptyMap(),
    ) : NativeRouteTarget()

    data class Name(
        val name: String,
        val params: Map<String, String> = emptyMap(),
        val query: Map<String, String> = emptyMap(),
    ) : NativeRouteTarget()
}

/**
 * @author ltty
 */
data class NativeRouteLocation(
    val path: String,
    val name: String?,
    val params: Map<String, String>,
    val query: Map<String, String>,
    val matchedRoutes: List<NativeRoute>,
)

private data class NativeRouteRecord(
    val route: NativeRoute,
    val fullPath: String,
    val chain: List<NativeRoute>,
)

/**
 * @author ltty
 */
@Stable
class NativeRouter internal constructor(
    val routes: List<NativeRoute>,
    initialRoute: NativeRouteTarget,
) {
    private val records = flattenNativeRoutes(routes)
    private val history = mutableStateListOf<NativeRouteLocation>()
    private var historyIndex by mutableIntStateOf(-1)

    var currentRoute by mutableStateOf(resolve(initialRoute) ?: unmatchedLocation("/"))
        private set

    val canGoBack: Boolean
        get() = historyIndex > 0

    val canGoForward: Boolean
        get() = historyIndex >= 0 && historyIndex < history.lastIndex

    init {
        push(currentRoute)
    }

    fun navigate(target: NativeRouteTarget) {
        val next = resolve(target) ?: unmatchedLocation(target.pathString())
        push(next)
    }

    fun replace(target: NativeRouteTarget) {
        val next = resolve(target) ?: unmatchedLocation(target.pathString())
        if (historyIndex >= 0) {
            history[historyIndex] = next
        } else {
            history += next
            historyIndex = 0
        }
        currentRoute = next
    }

    fun back(): Boolean {
        if (!canGoBack) return false
        historyIndex -= 1
        currentRoute = history[historyIndex]
        return true
    }

    fun forward(): Boolean {
        if (!canGoForward) return false
        historyIndex += 1
        currentRoute = history[historyIndex]
        return true
    }

    internal fun isActive(target: NativeRouteTarget): Boolean {
        val resolved = resolve(target) ?: return false
        return normalizePath(resolved.path) == normalizePath(currentRoute.path)
    }

    private fun push(location: NativeRouteLocation) {
        while (history.lastIndex > historyIndex) {
            history.removeAt(history.lastIndex)
        }
        history += location
        historyIndex = history.lastIndex
        currentRoute = location
    }

    private fun resolve(target: NativeRouteTarget): NativeRouteLocation? {
        return when (target) {
            is NativeRouteTarget.Path -> {
                val parsed = parseNativeRoutePath(target.path)
                val mergedQuery = parsed.query + target.query
                matchPath(parsed.path, mergedQuery)
            }

            is NativeRouteTarget.Name -> {
                val record = records.firstOrNull { it.route.name == target.name } ?: return null
                val path = buildNamedPath(record.fullPath, target.params)
                matchPath(path, target.query)
            }
        }
    }

    private fun matchPath(path: String, query: Map<String, String>): NativeRouteLocation? {
        val normalized = normalizePath(path)
        records.forEach { record ->
            val params = matchRouteSegments(record.fullPath, normalized) ?: return@forEach
            return NativeRouteLocation(
                path = normalized,
                name = record.route.name,
                params = params,
                query = query,
                matchedRoutes = record.chain,
            )
        }
        return null
    }

    private fun unmatchedLocation(path: String): NativeRouteLocation {
        val parsed = parseNativeRoutePath(path)
        return NativeRouteLocation(
            path = normalizePath(parsed.path),
            name = null,
            params = emptyMap(),
            query = parsed.query,
            matchedRoutes = emptyList(),
        )
    }
}

val LocalNativeRouter = compositionLocalOf<NativeRouter?> { null }

@Composable
fun rememberNativeRouter(
    routes: List<NativeRoute>,
    initialRoute: NativeRouteTarget = NativeRouteTarget.Path("/"),
): NativeRouter = remember(routes, initialRoute) { NativeRouter(routes, initialRoute) }

@Composable
fun NativeRouterProvider(
    router: NativeRouter,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalNativeRouter provides router) {
        content()
    }
}

@Composable
fun NativeRouterOutlet(
    fallback: (@Composable (NativeRouteLocation) -> Unit)? = null,
) {
    val router = LocalNativeRouter.current
    val location = router?.currentRoute ?: NativeRouteLocation("/", null, emptyMap(), emptyMap(), emptyList())
    val content = location.matchedRoutes.lastOrNull()?.content
    when {
        content != null -> content(location)
        fallback != null -> fallback(location)
    }
}

@Composable
fun NativeRouteLink(
    to: NativeRouteTarget,
    enabled: Boolean = true,
    replace: Boolean = false,
    content: @Composable (active: Boolean) -> Unit,
) {
    val router = LocalNativeRouter.current
    val active = router?.isActive(to) == true
    Box(
        modifier = Modifier.clickable(
            enabled = enabled && router != null,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
        ) {
            if (replace) router?.replace(to) else router?.navigate(to)
        },
    ) {
        content(active)
    }
}

private fun flattenNativeRoutes(routes: List<NativeRoute>): List<NativeRouteRecord> {
    val records = mutableListOf<NativeRouteRecord>()
    fun visit(route: NativeRoute, parentPath: String, chain: List<NativeRoute>) {
        val fullPath = joinRoutePath(parentPath, route.path)
        val nextChain = chain + route
        records += NativeRouteRecord(route = route, fullPath = fullPath, chain = nextChain)
        route.children.forEach { child -> visit(child, fullPath, nextChain) }
    }
    routes.forEach { route -> visit(route, "", emptyList()) }
    return records
}

private data class ParsedNativeRoutePath(
    val path: String,
    val query: Map<String, String>,
)

private fun parseNativeRoutePath(raw: String): ParsedNativeRoutePath {
    val questionIndex = raw.indexOf('?')
    if (questionIndex < 0) return ParsedNativeRoutePath(path = normalizePath(raw), query = emptyMap())
    val path = raw.substring(0, questionIndex)
    val queryString = raw.substring(questionIndex + 1)
    val query = queryString
        .split('&')
        .filter { it.isNotBlank() }
        .associate { part ->
            val equalsIndex = part.indexOf('=')
            if (equalsIndex < 0) {
                part to ""
            } else {
                part.substring(0, equalsIndex) to part.substring(equalsIndex + 1)
            }
        }
    return ParsedNativeRoutePath(path = normalizePath(path), query = query)
}

private fun joinRoutePath(parent: String, child: String): String {
    if (child.startsWith("/")) return normalizePath(child)
    val normalizedParent = normalizePath(parent)
    return normalizePath(
        if (normalizedParent == "/") "/$child" else "$normalizedParent/$child",
    )
}

private fun normalizePath(path: String): String {
    val trimmed = path.trim()
    if (trimmed.isBlank()) return "/"
    val withoutQuery = trimmed.substringBefore('?')
    val prefixed = if (withoutQuery.startsWith("/")) withoutQuery else "/$withoutQuery"
    return prefixed.replace(Regex("/{2,}"), "/").removeSuffix("/").ifBlank { "/" }
}

private fun buildNamedPath(pattern: String, params: Map<String, String>): String {
    return pattern
        .split('/')
        .filter { it.isNotEmpty() }
        .joinToString(prefix = "/", separator = "/") { segment ->
            if (segment.startsWith(":")) params[segment.removePrefix(":")] ?: segment else segment
        }
}

private fun matchRouteSegments(pattern: String, path: String): Map<String, String>? {
    val patternSegments = normalizePath(pattern).split('/').filter { it.isNotEmpty() }
    val pathSegments = normalizePath(path).split('/').filter { it.isNotEmpty() }
    if (patternSegments.size != pathSegments.size) return null
    val params = linkedMapOf<String, String>()
    patternSegments.zip(pathSegments).forEach { (patternSegment, pathSegment) ->
        if (patternSegment.startsWith(":")) {
            params[patternSegment.removePrefix(":")] = pathSegment
        } else if (patternSegment != pathSegment) {
            return null
        }
    }
    return params
}

private fun NativeRouteTarget.pathString(): String {
    return when (this) {
        is NativeRouteTarget.Path -> path
        is NativeRouteTarget.Name -> name
    }
}

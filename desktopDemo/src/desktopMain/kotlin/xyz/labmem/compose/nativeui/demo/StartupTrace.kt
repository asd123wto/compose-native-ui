package xyz.labmem.compose.nativeui.demo

import java.util.concurrent.ConcurrentHashMap

internal object StartupTrace {
    private val startNanos = System.nanoTime()
    private val marks = ConcurrentHashMap<String, Long>()

    fun mark(label: String) {
        val now = System.nanoTime()
        val deltaMs = (now - startNanos) / 1_000_000
        val previous = marks.put(label, now)
        val stepMs = previous?.let { (now - it) / 1_000_000 } ?: deltaMs
        println("[startup] ${deltaMs}ms total | ${stepMs}ms step | $label")
    }
}

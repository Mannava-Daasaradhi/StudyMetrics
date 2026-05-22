package com.studytrack.india.core.debug

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LogRingBuffer @Inject constructor() {
    private val buffer: ArrayDeque<String> = ArrayDeque(MAX_LINES)
    private val lock = Any()

    fun add(line: String) {
        synchronized(lock) {
            if (buffer.size >= MAX_LINES) buffer.removeFirst()
            buffer.addLast(line)
        }
    }

    fun snapshot(): List<String> = synchronized(lock) { buffer.toList() }

    fun clear() {
        synchronized(lock) { buffer.clear() }
    }

    companion object {
        const val MAX_LINES: Int = 500
    }
}

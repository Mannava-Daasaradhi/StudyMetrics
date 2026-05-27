package com.studytrack.india.core.util

import java.io.File
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IntegrityHasher @Inject constructor() {

    fun computeForDataDir(dataDir: File): String {
        val files = dataDir.listFiles { f -> f.isFile && f.extension == "json" }
            ?.sortedBy { it.name }
            ?: emptyList()
        val md = MessageDigest.getInstance("SHA-256")
        files.forEach { f ->
            f.inputStream().use { input ->
                val buf = ByteArray(8 * 1024)
                while (true) {
                    val n = input.read(buf)
                    if (n <= 0) break
                    md.update(buf, 0, n)
                }
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}

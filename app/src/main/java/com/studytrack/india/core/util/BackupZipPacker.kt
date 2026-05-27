package com.studytrack.india.core.util

import com.studytrack.india.core.debug.CrashReporter
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.model.ZipParameters
import net.lingala.zip4j.model.enums.AesKeyStrength
import net.lingala.zip4j.model.enums.CompressionLevel
import net.lingala.zip4j.model.enums.EncryptionMethod
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupZipPacker @Inject constructor(
    private val crashReporter: CrashReporter
) {
    fun pack(outputZip: File, sourceDir: File, password: CharArray) {
        require(password.isNotEmpty()) { "Password must not be empty" }
        if (outputZip.exists()) outputZip.delete()
        val zip = ZipFile(outputZip, password)
        val params = ZipParameters().apply {
            isEncryptFiles = true
            encryptionMethod = EncryptionMethod.AES
            aesKeyStrength = AesKeyStrength.KEY_STRENGTH_256
            compressionLevel = CompressionLevel.NORMAL
        }
        sourceDir.listFiles()?.forEach { entry ->
            if (entry.isDirectory) {
                zip.addFolder(entry, params)
            } else {
                zip.addFile(entry, params)
            }
        }
    }
}

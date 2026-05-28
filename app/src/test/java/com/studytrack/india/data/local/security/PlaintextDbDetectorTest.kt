package com.studytrack.india.data.local.security

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.io.File

class PlaintextDbDetectorTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val ctx: Context = mock()

    @Test
    fun `returns NO_DB when db file is missing`() {
        val missingFile = File(tmp.root, "studytrack.db")
        whenever(ctx.getDatabasePath(PlaintextDbDetector.DB_FILE_NAME)).thenReturn(missingFile)

        assertEquals(PlaintextDbDetector.Status.NO_DB, PlaintextDbDetector(ctx).status())
    }

    @Test
    fun `returns NO_DB when file exists but is empty`() {
        val dbFile = tmp.newFile("studytrack.db")
        whenever(ctx.getDatabasePath(PlaintextDbDetector.DB_FILE_NAME)).thenReturn(dbFile)

        assertEquals(PlaintextDbDetector.Status.NO_DB, PlaintextDbDetector(ctx).status())
    }

    @Test
    fun `returns PLAINTEXT when file starts with SQLite magic bytes`() {
        val dbFile = tmp.newFile("studytrack.db")
        dbFile.writeBytes("SQLite format 3 ".toByteArray(Charsets.US_ASCII))
        whenever(ctx.getDatabasePath(PlaintextDbDetector.DB_FILE_NAME)).thenReturn(dbFile)

        assertEquals(PlaintextDbDetector.Status.PLAINTEXT, PlaintextDbDetector(ctx).status())
    }

    @Test
    fun `returns ALREADY_ENCRYPTED when file does not start with SQLite magic`() {
        val dbFile = tmp.newFile("studytrack.db")
        dbFile.writeBytes(ByteArray(32) { 0xAB.toByte() })
        whenever(ctx.getDatabasePath(PlaintextDbDetector.DB_FILE_NAME)).thenReturn(dbFile)

        assertEquals(PlaintextDbDetector.Status.ALREADY_ENCRYPTED, PlaintextDbDetector(ctx).status())
    }
}

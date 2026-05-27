package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.util.ExportPaths
import com.studytrack.india.core.util.IndianClock
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DeleteExportFileUseCaseTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val clock = IndianClock()
    private lateinit var exportPaths: ExportPaths
    private lateinit var useCase: DeleteExportFileUseCase

    @Before
    fun setup() {
        exportPaths = ExportPaths(tempFolder.root)
        useCase = DeleteExportFileUseCase(
            exportPaths = exportPaths,
            crashReporter = NoOpCrashReporter,
            io = UnconfinedTestDispatcher()
        )
    }

    @Test
    fun `returns false when file is outside exports dir`() = runTest {
        val outsideFile = tempFolder.newFile("outside.csv")
        val result = useCase(outsideFile.absolutePath)
        assertFalse(result)
        assertTrue(outsideFile.exists())
    }

    @Test
    fun `returns true and deletes file inside exports dir`() = runTest {
        val exportsDir = exportPaths.exportsDir
        val target = File(exportsDir, "studytrack-subjects-2026-01-01.csv").also {
            it.writeText("date,code\n2026-01-01,S1")
        }
        assertTrue(target.exists())

        val result = useCase(target.absolutePath)

        assertTrue(result)
        assertFalse(target.exists())
    }

    @Test
    fun `returns false when file does not exist in exports dir`() = runTest {
        val nonExistent = File(exportPaths.exportsDir, "ghost.csv")
        assertFalse(nonExistent.exists())
        val result = useCase(nonExistent.absolutePath)
        assertFalse(result)
    }
}

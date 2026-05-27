package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.model.ExportType
import com.studytrack.india.core.util.ExportPaths
import com.studytrack.india.core.util.IndianClock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ObserveExportFilesUseCaseTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val clock = IndianClock()
    private lateinit var exportPaths: ExportPaths
    private lateinit var useCase: ObserveExportFilesUseCase

    @Before
    fun setup() {
        exportPaths = ExportPaths(tempFolder.root)
        useCase = ObserveExportFilesUseCase(
            exportPaths = exportPaths,
            clock = clock,
            io = UnconfinedTestDispatcher()
        )
    }

    @Test
    fun `returns empty list when exports dir has no files`() = runTest {
        val result = useCase().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun `lists files sorted by lastModified descending`() = runTest {
        val dir = exportPaths.exportsDir
        val older = File(dir, "studytrack-subjects-2026-01-01.csv").also {
            it.writeText("a"); it.setLastModified(1_000L)
        }
        val newer = File(dir, "studytrack-subjects-2026-05-01.csv").also {
            it.writeText("b"); it.setLastModified(2_000L)
        }

        val result = useCase().first()

        assertEquals(2, result.size)
        assertEquals(newer.name, result[0].fileName)
        assertEquals(older.name, result[1].fileName)
    }

    @Test
    fun `infers ATTENDANCE_PDF type from filename`() = runTest {
        File(exportPaths.exportsDir, "studytrack-attendance-summary-2026-01-01.pdf")
            .writeText("pdf-content")
        val result = useCase().first()
        assertEquals(ExportType.ATTENDANCE_PDF, result[0].exportType)
    }

    @Test
    fun `infers ATTENDANCE_CSV type from filename`() = runTest {
        File(exportPaths.exportsDir, "studytrack-attendance-records-2026-01-01_to_2026-05-31.csv")
            .writeText("csv")
        val result = useCase().first()
        assertEquals(ExportType.ATTENDANCE_CSV, result[0].exportType)
    }

    @Test
    fun `infers LOGBOOK_CSV type from filename`() = runTest {
        File(exportPaths.exportsDir, "studytrack-logbook-2026-01-01_to_2026-05-31.csv")
            .writeText("csv")
        val result = useCase().first()
        assertEquals(ExportType.LOGBOOK_CSV, result[0].exportType)
    }

    @Test
    fun `infers null type for unrecognised filename`() = runTest {
        File(exportPaths.exportsDir, "random-file.txt").writeText("x")
        val result = useCase().first()
        assertEquals(null, result[0].exportType)
    }
}

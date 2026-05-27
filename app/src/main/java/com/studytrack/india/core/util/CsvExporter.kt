package com.studytrack.india.core.util

import com.opencsv.CSVWriter
import com.opencsv.ICSVWriter
import com.studytrack.india.core.debug.CrashReporter
import java.io.File
import java.io.FileWriter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OpenCSV facade. Stateless — every call constructs a CSVWriter,
 * writes header + rows, flushes, and closes.
 *
 * Why CRLF: RFC4180 standard. Excel-Windows requires CRLF; Google Sheets
 * auto-detects. CRLF is the safe choice.
 */
@Singleton
class CsvExporter @Inject constructor(
    private val crashReporter: CrashReporter
) {
    fun write(file: File, headers: Array<String>, rows: List<Array<String>>) {
        FileWriter(file).use { fw ->
            CSVWriter(
                fw,
                CSVWriter.DEFAULT_SEPARATOR,
                CSVWriter.DEFAULT_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                ICSVWriter.RFC4180_LINE_END
            ).use { w ->
                w.writeNext(headers, /* applyQuotesToAll */ false)
                rows.forEach { row ->
                    require(row.size == headers.size) {
                        "CSV row length ${row.size} != headers length ${headers.size}"
                    }
                    w.writeNext(row, /* applyQuotesToAll */ false)
                }
                w.flush()
            }
        }
    }
}

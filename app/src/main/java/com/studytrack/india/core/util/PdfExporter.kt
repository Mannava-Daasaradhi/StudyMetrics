package com.studytrack.india.core.util

import android.content.Context
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.events.Event
import com.itextpdf.kernel.events.IEventHandler
import com.itextpdf.kernel.events.PdfDocumentEvent
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.canvas.PdfCanvas
import com.itextpdf.layout.Document
import com.itextpdf.layout.borders.SolidBorder
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.HorizontalAlignment
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.AttendanceCategoryStatus
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AttendancePdfModel
import com.studytrack.india.domain.model.AttendancePdfSubject
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * iText7 facade. Stateless renderer that takes a pre-built
 * [AttendancePdfModel] and produces a PDF file on disk.
 *
 * Licensing — iText 7 Community 7.2.5 is AGPL v3. This project is a
 * private personal-use build, source-controlled in the user's git repo,
 * not Play-distributed. Personal use is covered under AGPL's free-
 * software clause.
 */
@Singleton
class PdfExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val crashReporter: CrashReporter
) {

    fun renderAttendancePdf(model: AttendancePdfModel, file: File) {
        FileOutputStream(file).use { fos ->
            val writer = PdfWriter(fos)
            val pdf = PdfDocument(writer).apply {
                addEventHandler(PdfDocumentEvent.END_PAGE, PageFooterHandler())
            }
            Document(pdf, PageSize.A4).use { doc ->
                doc.setMargins(36f, 36f, 54f, 36f)
                renderTitlePage(doc, model)
                renderSummaryTable(doc, model)
                if (model.studentProfile == StudentProfile.MEDICAL && model.pillarHeld > 0) {
                    renderPillarBlock(doc, model)
                }
                model.subjects.forEach { subj ->
                    renderSubjectDetailPage(doc, subj, model.studentProfile)
                }
                renderSignaturePage(doc)
            }
        }
    }

    private fun renderTitlePage(doc: Document, model: AttendancePdfModel) {
        doc.add(
            Paragraph("StudyTrack India")
                .setBold().setFontSize(24f).setTextAlignment(TextAlignment.CENTER)
        )
        doc.add(
            Paragraph("Attendance Summary")
                .setFontSize(16f).setTextAlignment(TextAlignment.CENTER)
        )
        doc.add(Paragraph(" ").setFontSize(12f))
        doc.add(keyValueLine("Profile", model.studentProfileLabel))
        doc.add(keyValueLine("Period", model.periodName))
        doc.add(keyValueLine("Threshold", "${model.attendanceThreshold}%"))
        doc.add(keyValueLine("Generated", model.generatedAtPretty))
        doc.add(Paragraph(" ").setFontSize(12f))
        doc.add(
            Paragraph(DISCLAIMER)
                .setFontSize(8.5f)
                .setItalic()
                .setFontColor(ColorConstants.GRAY)
        )
    }

    private fun renderSummaryTable(doc: Document, model: AttendancePdfModel) {
        doc.add(
            Paragraph("Subject Summary")
                .setBold().setFontSize(14f).setMarginTop(18f)
        )
        val table = Table(UnitValue.createPercentArray(floatArrayOf(1f, 2.5f, 1f, 1f, 1.2f, 1.2f, 1.2f)))
            .setWidth(UnitValue.createPercentValue(100f))
            .setHorizontalAlignment(HorizontalAlignment.CENTER)

        listOf("Code", "Name", "Held", "Att.", "Curr %", "Max %", "Status").forEach {
            table.addHeaderCell(headerCell(it))
        }
        model.subjects.forEach { s ->
            val statusColor = when (s.categoryStatus) {
                AttendanceCategoryStatus.OK -> ColorConstants.BLACK
                AttendanceCategoryStatus.AT_RISK -> AMBER_RGB
                AttendanceCategoryStatus.DETAINED -> ColorConstants.RED
            }
            table.addCell(bodyCell(s.code))
            table.addCell(bodyCell(s.name))
            table.addCell(bodyCell(s.held.toString()))
            table.addCell(bodyCell(s.attended.toString()))
            table.addCell(bodyCell(formatPercent(s.currentPercent)))
            table.addCell(bodyCell(formatPercent(s.maxAchievablePercent)))
            table.addCell(
                bodyCell(s.categoryStatus.name).also { c ->
                    c.children.filterIsInstance<Paragraph>().forEach {
                        it.setFontColor(statusColor)
                    }
                }
            )
        }
        doc.add(table)
    }

    private fun renderPillarBlock(doc: Document, model: AttendancePdfModel) {
        doc.add(
            Paragraph("Pillar Summary (medical)")
                .setBold().setFontSize(14f).setMarginTop(18f)
        )
        val t = Table(UnitValue.createPercentArray(floatArrayOf(1.5f, 1f, 1f, 1f)))
            .setWidth(UnitValue.createPercentValue(100f))
        listOf("Pillar", "Held", "Attended", "%").forEach { t.addHeaderCell(headerCell(it)) }
        listOf(
            "Theory" to Triple(model.pillarHeldTheory, model.pillarAttendedTheory, model.pillarPercentTheory),
            "Practical" to Triple(model.pillarHeldPractical, model.pillarAttendedPractical, model.pillarPercentPractical),
            "Clinical" to Triple(model.pillarHeldClinical, model.pillarAttendedClinical, model.pillarPercentClinical),
        ).forEach { (label, h_a_p) ->
            t.addCell(bodyCell(label))
            t.addCell(bodyCell(h_a_p.first.toString()))
            t.addCell(bodyCell(h_a_p.second.toString()))
            t.addCell(bodyCell(formatPercent(h_a_p.third)))
        }
        doc.add(t)
    }

    private fun renderSubjectDetailPage(
        doc: Document,
        subject: AttendancePdfSubject,
        profile: StudentProfile
    ) {
        doc.add(
            Paragraph("\n${subject.code} — ${subject.name}")
                .setBold().setFontSize(14f).setMarginTop(24f)
        )
        doc.add(keyValueLine("Held / Attended", "${subject.held} / ${subject.attended}"))
        doc.add(keyValueLine("Current %", formatPercent(subject.currentPercent)))
        doc.add(keyValueLine("Max %", formatPercent(subject.maxAchievablePercent)))
        doc.add(keyValueLine("Status", subject.categoryStatus.name))

        if (profile == StudentProfile.MEDICAL && subject.clinicalPostings.isNotEmpty()) {
            doc.add(
                Paragraph("Clinical Postings")
                    .setBold().setFontSize(11f).setMarginTop(8f)
            )
            subject.clinicalPostings.forEach { p ->
                doc.add(
                    Paragraph(
                        "  • ${p.department}: ${p.hoursDone} / ${p.minHours} hrs " +
                            "(${if (p.hoursShort > 0) "${p.hoursShort} hrs short" else "complete"})"
                    ).setFontSize(10f)
                )
            }
        }

        if (subject.records.isNotEmpty()) {
            doc.add(
                Paragraph("Records")
                    .setBold().setFontSize(11f).setMarginTop(8f)
            )
            val rt = Table(UnitValue.createPercentArray(floatArrayOf(1f, 2f, 1.2f, 1.5f, 2f)))
                .setWidth(UnitValue.createPercentValue(100f))
            listOf("Date", "Slot", "Status", "Source", "Notes").forEach { rt.addHeaderCell(headerCell(it)) }
            subject.records.forEach { r ->
                rt.addCell(bodyCell(r.dateLabel))
                rt.addCell(bodyCell(r.slotLabel))
                rt.addCell(bodyCell(r.statusLabel))
                rt.addCell(bodyCell(r.markedSourceLabel))
                rt.addCell(bodyCell(r.notes ?: ""))
            }
            doc.add(rt)
        } else {
            doc.add(Paragraph("No records yet.").setItalic().setFontSize(9.5f))
        }
    }

    private fun renderSignaturePage(doc: Document) {
        doc.add(Paragraph("\n\n").setFontSize(10f))
        doc.add(Paragraph("_______________________________").setFontSize(10f))
        doc.add(Paragraph("Student signature").setFontSize(9f).setItalic())
        doc.add(Paragraph("\n").setFontSize(10f))
        doc.add(Paragraph("Date: _______________________").setFontSize(10f))
    }

    private fun keyValueLine(key: String, value: String): Paragraph =
        Paragraph().add(
            com.itextpdf.layout.element.Text("$key: ").setBold()
        ).add(value)

    private fun headerCell(text: String): Cell =
        Cell().add(Paragraph(text).setBold().setFontSize(10f))
            .setBackgroundColor(DeviceRgb(230, 230, 230))

    private fun bodyCell(text: String): Cell =
        Cell().add(Paragraph(text).setFontSize(9.5f))
            .setBorder(SolidBorder(ColorConstants.LIGHT_GRAY, 0.5f))

    private fun formatPercent(p: Float): String = "%.1f%%".format(p)

    private class PageFooterHandler : IEventHandler {
        override fun handleEvent(event: Event) {
            val docEvent = event as PdfDocumentEvent
            val pdf = docEvent.document
            val page = docEvent.page
            val canvas = PdfCanvas(page.lastContentStream, page.resources, pdf)
            val pageNumber = pdf.getPageNumber(page)
            canvas.beginText()
                .setFontAndSize(
                    com.itextpdf.kernel.font.PdfFontFactory.createFont(),
                    8f
                )
                .moveText(280.0, 20.0)
                .showText("Page $pageNumber")
                .endText()
            canvas.release()
        }
    }

    companion object {
        private const val DISCLAIMER =
            "Personal study/attendance tool. Not a medical records system. " +
                "Not a substitute for official college records."
        private val AMBER_RGB = DeviceRgb(255, 153, 0)
    }
}

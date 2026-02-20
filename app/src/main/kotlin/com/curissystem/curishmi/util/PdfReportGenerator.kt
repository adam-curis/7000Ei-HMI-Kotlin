package com.curissystem.curishmi.util

import android.content.Context
import com.curissystem.curishmi.model.ServiceEntry
import com.curissystem.curishmi.model.UserEntry
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * Replaces Syncfusion.Pdf job report generation from JobDetailPopupViewModel.
 * Uses iText7 to produce the same basic job detail report.
 */
object PdfReportGenerator {

    fun generate(
        context: Context,
        entry: ServiceEntry,
        user: UserEntry?,
        chamberSN: String,
        useLocalTime: Boolean
    ): ByteArray {
        val outputStream = ByteArrayOutputStream()
        val writer = PdfWriter(outputStream)
        val pdf = PdfDocument(writer)
        val document = Document(pdf)

        val tz = if (useLocalTime) TimeZone.getDefault() else TimeZone.getTimeZone("UTC")
        val tzLabel = if (useLocalTime) "Local" else "UTC"
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).apply { timeZone = tz }
        val parseFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())

        fun parseDate(s: String?): String {
            if (s.isNullOrEmpty()) return "N/A"
            return try { fmt.format(parseFmt.parse(s)!!) } catch (e: Exception) { s }
        }

        // Title
        document.add(
            Paragraph("CURIS 7000EI Decontamination Report")
                .setFontSize(18f)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
        )
        document.add(Paragraph(" "))

        // Chamber info
        document.add(Paragraph("Chamber Serial Number: $chamberSN").setFontSize(12f))
        document.add(Paragraph("Report Generated: ${fmt.format(Date())} ($tzLabel)").setFontSize(10f))
        document.add(Paragraph(" "))

        // Job details table
        val table = Table(UnitValue.createPercentArray(floatArrayOf(1f, 2f))).useAllAvailableWidth()

        fun addRow(label: String, value: String) {
            table.addCell(Cell().add(Paragraph(label).setBold()))
            table.addCell(Cell().add(Paragraph(value)))
        }

        addRow("Enclosure", entry.enclosureName)
        addRow("Recipe", entry.recipeName)
        addRow("User", user?.fullName ?: "Unknown (ID: ${entry.userId})")
        addRow("User Phone", user?.phone ?: "N/A")
        addRow("Start Time ($tzLabel)", parseDate(entry.startUtc))
        addRow("Stop Time ($tzLabel)", parseDate(entry.stopUtc))
        addRow("Completed", if (entry.completed) "Yes" else "No")
        addRow("Aborted", if (entry.aborted) "Yes" else "No")

        document.add(table)
        document.add(Paragraph(" "))

        // Signature line
        document.add(Paragraph("Operator Signature: _______________________________").setFontSize(11f))
        document.add(Paragraph("Date: ________________________").setFontSize(11f))
        document.add(Paragraph(" "))

        // Footer
        document.add(
            Paragraph("CURIS System — Confidential")
                .setFontSize(8f)
                .setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER)
        )

        document.close()
        return outputStream.toByteArray()
    }
}

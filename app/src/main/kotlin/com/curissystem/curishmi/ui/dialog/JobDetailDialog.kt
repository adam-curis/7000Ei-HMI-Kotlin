package com.curissystem.curishmi.ui.dialog

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.curissystem.curishmi.model.ServiceEntry
import java.io.File
import java.io.FileOutputStream

/**
 * Replaces JobDetailPopup.
 * Uses Android PdfRenderer to display PDF pages (replaces SfPdfViewer).
 * PDF generation uses PdfReportGenerator (replaces Syncfusion.Pdf).
 */
@Composable
fun JobDetailDialog(
    entry: ServiceEntry,
    pdfBytes: ByteArray?,
    useLocalTime: Boolean,
    getUserName: (Int) -> String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val pdfBitmaps = remember(pdfBytes) {
        pdfBytes?.let { bytes ->
            try {
                val tmpFile = File(context.cacheDir, "report_${entry.serviceId}.pdf")
                FileOutputStream(tmpFile).use { it.write(bytes) }
                val pfd = ParcelFileDescriptor.open(tmpFile, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(pfd)
                val bitmaps = (0 until renderer.pageCount).map { i ->
                    val page = renderer.openPage(i)
                    val bitmap = android.graphics.Bitmap.createBitmap(
                        page.width * 2, page.height * 2,
                        android.graphics.Bitmap.Config.ARGB_8888
                    )
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    bitmap
                }
                renderer.close()
                pfd.close()
                bitmaps
            } catch (e: Exception) {
                null
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.9f)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Job Detail", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onDismiss) { Text("Close") }
                }

                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                if (pdfBytes == null) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (pdfBitmaps.isNullOrEmpty()) {
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Enclosure: ${entry.enclosureName}")
                        Text("Recipe: ${entry.recipeName}")
                        Text("User: ${getUserName(entry.userId)}")
                        Text("Start: ${entry.startUtc ?: "N/A"}")
                        Text("Stop: ${entry.stopUtc ?: "N/A"}")
                        Text("Completed: ${entry.completed}")
                    }
                } else {
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pdfBitmaps.forEach { bitmap ->
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "PDF page",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

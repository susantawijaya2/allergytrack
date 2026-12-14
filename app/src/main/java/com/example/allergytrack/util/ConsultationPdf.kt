package com.example.allergytrack.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.allergytrack.model.AllergyRecord

/** Writes a local consultation copy using the system document picker; no storage permission is needed. */
fun writeConsultationPdf(context: Context, uri: Uri, records: List<AllergyRecord>, period: String) {
    val document = PdfDocument()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(37, 35, 49); textSize = 12f }
    val pageWidth = 595
    val pageHeight = 842
    val rowsPerPage = 24
    val pageCount = ((records.size + rowsPerPage - 1) / rowsPerPage).coerceAtLeast(1)
    try {
        for (pageNumber in 0 until pageCount) {
            val page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber + 1).create())
            val canvas = page.canvas
            paint.isFakeBoldText = true
            paint.textSize = 22f
            canvas.drawText("AllergyTrack", 40f, 55f, paint)
            paint.isFakeBoldText = false
            paint.textSize = 12f
            canvas.drawText("Diary makanan & keluhan", 40f, 78f, paint)
            canvas.drawText(period, 40f, 98f, paint)
            canvas.drawText(records.size.toString() + " kejadian · Halaman " + (pageNumber + 1) + "/" + pageCount, 40f, 125f, paint)
            paint.color = Color.LTGRAY
            canvas.drawLine(40f, 138f, 555f, 138f, paint)
            paint.color = Color.rgb(37, 35, 49)
            records.drop(pageNumber * rowsPerPage).take(rowsPerPage).forEachIndexed { index, record ->
                val y = 165f + index * 25f
                canvas.drawText(record.tanggalPaparan, 40f, y, paint)
                canvas.drawText(record.namaMakanan.replace("\n", " ").take(31), 150f, y, paint)
                canvas.drawText(record.kategoriKeluhan.take(20), 400f, y, paint)
            }
            paint.textSize = 10f
            canvas.drawText("Ringkasan diary, bukan hasil diagnosis.", 40f, 795f, paint)
            document.finishPage(page)
        }
        context.contentResolver.openOutputStream(uri)?.use(document::writeTo)
            ?: error("Tidak dapat membuka berkas PDF")
    } finally {
        document.close()
    }
}

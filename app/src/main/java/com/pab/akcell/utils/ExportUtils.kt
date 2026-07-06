package com.pab.akcell.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.pab.akcell.data.local.entity.TransactionEntity
import com.pab.akcell.data.local.entity.TopUpEntity
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ExportUtils {

    fun exportToExcel(
        context: Context,
        monthName: String,
        transactions: List<TransactionEntity>,
        topUps: List<TopUpEntity>,
        salesRevenue: Int,
        salesProfit: Int, // Parameter baru untuk keuntungan
        topUpRevenue: Int,
        totalRevenue: Int
    ) {
        try {
            val workbook = XSSFWorkbook()
            val sheet = workbook.createSheet("Laporan $monthName")

            val headerFont = workbook.createFont().apply { 
                bold = true 
            }
            val headerStyle = workbook.createCellStyle().apply { setFont(headerFont) }

            var rowIdx = 0
            val summaryRow = sheet.createRow(rowIdx++)
            summaryRow.createCell(0).apply { setCellValue("Ringkasan Laporan $monthName"); cellStyle = headerStyle }
            
            sheet.createRow(rowIdx++).apply {
                createCell(0).setCellValue("Total Omzet Produk")
                createCell(1).setCellValue(salesRevenue.toDouble())
            }
            sheet.createRow(rowIdx++).apply {
                createCell(0).setCellValue("Total Keuntungan Produk")
                createCell(1).setCellValue(salesProfit.toDouble())
            }
            sheet.createRow(rowIdx++).apply {
                createCell(0).setCellValue("Total Omzet Top Up")
                createCell(1).setCellValue(topUpRevenue.toDouble())
            }
            sheet.createRow(rowIdx++).apply {
                createCell(0).setCellValue("TOTAL PENDAPATAN")
                createCell(1).setCellValue(totalRevenue.toDouble())
            }

            rowIdx++ 

            val transHeader = sheet.createRow(rowIdx++)
            val headers = arrayOf("Tanggal", "Tipe", "Nama Produk / Metode", "Tujuan", "Harga Jual", "Harga Modal", "Keuntungan", "Status")
            headers.forEachIndexed { i, s ->
                transHeader.createCell(i).apply { setCellValue(s); cellStyle = headerStyle }
            }

            // Set lebar kolom
            sheet.setColumnWidth(0, 20 * 256) 
            sheet.setColumnWidth(1, 10 * 256) 
            sheet.setColumnWidth(2, 30 * 256) 
            sheet.setColumnWidth(3, 15 * 256) 
            sheet.setColumnWidth(4, 12 * 256) 
            sheet.setColumnWidth(5, 12 * 256) 
            sheet.setColumnWidth(6, 12 * 256) 
            sheet.setColumnWidth(7, 12 * 256) 

            val dateFormat = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault())

            transactions.forEach { trans ->
                val row = sheet.createRow(rowIdx++)
                row.createCell(0).setCellValue(dateFormat.format(Date(trans.date)))
                row.createCell(1).setCellValue("PRODUK")
                row.createCell(2).setCellValue(trans.productName)
                row.createCell(3).setCellValue(trans.phone)
                row.createCell(4).setCellValue(trans.price.toDouble())
                row.createCell(5).setCellValue(trans.originalPrice.toDouble())
                row.createCell(6).setCellValue((trans.price - trans.originalPrice).toDouble())
                row.createCell(7).setCellValue(trans.status)
            }

            topUps.forEach { topUp ->
                val row = sheet.createRow(rowIdx++)
                row.createCell(0).setCellValue(dateFormat.format(Date(topUp.date)))
                row.createCell(1).setCellValue("TOP UP")
                row.createCell(2).setCellValue(topUp.method)
                row.createCell(3).setCellValue("-")
                row.createCell(4).setCellValue(topUp.amount.toDouble())
                row.createCell(5).setCellValue(0.0)
                row.createCell(6).setCellValue(0.0)
                row.createCell(7).setCellValue(topUp.status)
            }

            val fileName = "Laporan_Akcell_${monthName.replace(" ", "_")}.xlsx"
            val mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            
            val cacheFile = File(context.cacheDir, fileName)
            FileOutputStream(cacheFile).use { workbook.write(it) }
            workbook.close()

            saveFileToDownloads(context, cacheFile, fileName, mimeType)
            shareFile(context, cacheFile, mimeType)
            
        } catch (e: Exception) {
            showToast(context, "Gagal ekspor: ${e.message}")
        }
    }

    fun printPdf(
        context: Context,
        monthName: String,
        transactions: List<TransactionEntity>,
        topUps: List<TopUpEntity>,
        totalRevenue: Int
    ) {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            val titlePaint = Paint().apply {
                textSize = 18f
                isFakeBoldText = true
                color = Color.BLACK
            }
            val textPaint = Paint().apply {
                textSize = 12f
                color = Color.BLACK
            }

            var yPos = 40f
            canvas.drawText("LAPORAN PENJUALAN AKCELL", 40f, yPos, titlePaint)
            yPos += 25f
            canvas.drawText("Bulan: $monthName", 40f, yPos, textPaint)
            yPos += 20f
            canvas.drawText("Total Pendapatan: Rp ${formatPrice(totalRevenue)}", 40f, yPos, textPaint)
            yPos += 30f

            canvas.drawText("Tanggal", 40f, yPos, textPaint)
            canvas.drawText("Produk/Metode", 150f, yPos, textPaint)
            canvas.drawText("Jumlah", 450f, yPos, textPaint)
            yPos += 10f
            canvas.drawLine(40f, yPos, 550f, yPos, textPaint)
            yPos += 20f

            val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
            val allItems = (transactions.map { it.date to "${it.productName} - Rp ${formatPrice(it.price)}" } + 
                            topUps.map { it.date to "Top Up ${it.method} - Rp ${formatPrice(it.amount)}" })
                            .sortedByDescending { it.first }
                            .take(25)

            allItems.forEach { item ->
                if (yPos > 800) return@forEach
                canvas.drawText(dateFormat.format(Date(item.first)), 40f, yPos, textPaint)
                canvas.drawText(item.second, 150f, yPos, textPaint)
                yPos += 20f
            }

            pdfDocument.finishPage(page)

            val fileName = "Laporan_${monthName.replace(" ", "_")}.pdf"
            val mimeType = "application/pdf"
            
            val cacheFile = File(context.cacheDir, fileName)
            FileOutputStream(cacheFile).use { pdfDocument.writeTo(it) }
            pdfDocument.close()

            saveFileToDownloads(context, cacheFile, fileName, mimeType)
            shareFile(context, cacheFile, mimeType)

        } catch (e: Exception) {
            showToast(context, "Gagal membuat PDF: ${e.message}")
        }
    }

    private fun saveFileToDownloads(context: Context, file: File, fileName: String, mimeType: String) {
        val resolver = context.contentResolver
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                uri?.let {
                    resolver.openOutputStream(it).use { output ->
                        file.inputStream().use { input ->
                            input.copyTo(output!!)
                        }
                    }
                    showToast(context, "Berhasil! Laporan disimpan di folder Download")
                }
            } else {
                val targetDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val targetFile = File(targetDir, fileName)
                file.inputStream().use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                showToast(context, "Berhasil! Laporan disimpan di folder Download")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String) {
        Handler(Looper.getMainLooper()).post {
            try {
                val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(intent, "Simpan atau Bagikan Laporan"))
            } catch (e: Exception) {
                showToast(context, "Gagal membagikan file")
            }
        }
    }

    private fun showToast(context: Context, message: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}

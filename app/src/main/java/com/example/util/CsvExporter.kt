package com.example.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.TransferRecord
import java.io.File
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

object CsvExporter {
  private const val UTF8_BOM = "\uFEFF"
  private const val EXPORT_DIR_NAME = "exports"
  private const val CSV_HEADER =
    "ID,Tanggal Catat,Periode Bulan,Nominal Rupiah,Status,Catatan,Dibuat Pada"

  /**
   * Builds RFC-4180 compliant UTF-8 CSV content with BOM for smooth Excel/Sheets import.
   */
  fun buildCsv(records: List<TransferRecord>): String {
    val sb = StringBuilder()
    sb.append(UTF8_BOM)
    sb.append(CSV_HEADER).append("\r\n")
    records.forEach { record ->
      val code = PeriodDateUtil.formatRecordCode(record.id)
      val status = if (record.isReceived) "Sudah diterima" else "Belum diterima"
      val createdAt = PeriodDateUtil.formatDateTimeReadable(record.createdAtMillis)
      sb.append(escapeCsvCell(code)).append(',')
      sb.append(escapeCsvCell(record.recordedDate)).append(',')
      sb.append(escapeCsvCell(record.periodYm)).append(',')
      sb.append(record.amountRupiah).append(',')
      sb.append(escapeCsvCell(status)).append(',')
      sb.append(escapeCsvCell(record.note)).append(',')
      sb.append(escapeCsvCell(createdAt)).append("\r\n")
    }
    return sb.toString()
  }

  fun escapeCsvCell(value: String): String {
    val sanitized = sanitizeFormulaPrefix(value)
    val needsQuoting =
      sanitized.contains(',') ||
        sanitized.contains('"') ||
        sanitized.contains('\n') ||
        sanitized.contains('\r')
    return if (needsQuoting) {
      "\"${sanitized.replace("\"", "\"\"")}\""
    } else {
      sanitized
    }
  }

  // Prevents spreadsheet formula injection when opening user notes in Excel/Sheets
  private fun sanitizeFormulaPrefix(value: String): String {
    if (value.isEmpty()) return value
    val first = value.first()
    return if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t') {
      "'$value"
    } else {
      value
    }
  }

  fun suggestedFileName(scopeLabel: String): String {
    val cleanScope = scopeLabel.replace(Regex("""[^a-zA-Z0-9_-]"""), "_")
    return "money_tracker_${cleanScope}.csv"
  }

  fun writeCsvToUri(context: Context, uri: Uri, records: List<TransferRecord>): Result<Unit> {
    return runCatching {
      val csv = buildCsv(records)
      context.contentResolver.openOutputStream(uri)?.use { stream ->
        OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
          writer.write(csv)
          writer.flush()
        }
      } ?: error("Tidak dapat membuka lokasi penyimpanan")
    }
  }

  fun createShareableCsvUri(
    context: Context,
    fileName: String,
    records: List<TransferRecord>,
  ): Result<Uri> {
    return runCatching {
      val exportDir = File(context.cacheDir, EXPORT_DIR_NAME)
      if (!exportDir.exists()) exportDir.mkdirs()
      val file = File(exportDir, fileName)
      file.writeText(buildCsv(records), StandardCharsets.UTF_8)
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
  }
}

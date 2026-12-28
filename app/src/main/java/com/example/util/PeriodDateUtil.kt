package com.example.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * API-24-safe date and YYYY-MM period helpers backed by java.util.Calendar.
 * Avoids java.time dependencies requiring coreLibraryDesugaring.
 */
object PeriodDateUtil {
  private val indonesianMonths =
    listOf(
      "Januari",
      "Februari",
      "Maret",
      "April",
      "Mei",
      "Juni",
      "Juli",
      "Agustus",
      "September",
      "Oktober",
      "November",
      "Desember",
    )

  private val indonesianMonthsShort =
    listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

  private val periodRegex = Regex("""^(\d{4})-(\d{2})$""")
  private val isoDateRegex = Regex("""^(\d{4})-(\d{2})-(\d{2})$""")

  fun currentDateIso(): String {
    val cal = Calendar.getInstance()
    return formatIsoDate(
      year = cal.get(Calendar.YEAR),
      month = cal.get(Calendar.MONTH) + 1,
      day = cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun currentPeriodYm(): String {
    val cal = Calendar.getInstance()
    return formatPeriodYm(year = cal.get(Calendar.YEAR), month = cal.get(Calendar.MONTH) + 1)
  }

  fun formatPeriodYm(year: Int, month: Int): String {
    val safeMonth = month.coerceIn(1, 12)
    return String.format(Locale.US, "%04d-%02d", year, safeMonth)
  }

  fun formatIsoDate(year: Int, month: Int, day: Int): String {
    val safeMonth = month.coerceIn(1, 12)
    val safeDay = day.coerceIn(1, 31)
    return String.format(Locale.US, "%04d-%02d-%02d", year, safeMonth, safeDay)
  }

  fun parseYearMonth(periodYm: String): Pair<Int, Int>? {
    val match = periodRegex.matchEntire(periodYm) ?: return null
    val year = match.groupValues[1].toIntOrNull() ?: return null
    val month = match.groupValues[2].toIntOrNull() ?: return null
    if (month !in 1..12) return null
    return year to month
  }

  fun shiftPeriod(periodYm: String, deltaMonths: Int): String {
    val (year, month) = parseYearMonth(periodYm) ?: parseYearMonth(currentPeriodYm())!!
    val totalMonths = (year * 12 + (month - 1)) + deltaMonths
    val newYear = Math.floorDiv(totalMonths, 12).coerceIn(2000, 2100)
    val newMonth = Math.floorMod(totalMonths, 12) + 1
    return formatPeriodYm(newYear, newMonth)
  }

  fun formatPeriodLabel(periodYm: String): String {
    val (year, month) = parseYearMonth(periodYm) ?: return periodYm
    return "${indonesianMonths[month - 1]} $year"
  }

  fun monthShortName(month: Int): String {
    return indonesianMonthsShort.getOrElse(month - 1) { month.toString() }
  }

  fun formatIsoDateReadable(isoDate: String): String {
    val match = isoDateRegex.matchEntire(isoDate) ?: return isoDate
    val year = match.groupValues[1].toIntOrNull() ?: return isoDate
    val month = match.groupValues[2].toIntOrNull() ?: return isoDate
    val day = match.groupValues[3].toIntOrNull() ?: return isoDate
    if (month !in 1..12) return isoDate
    return "$day ${indonesianMonthsShort[month - 1]} $year"
  }

  fun formatDateTimeReadable(epochMillis: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    return String.format(Locale.US, "%04d-%02d-%02d %02d:%02d", year, month, day, hour, minute)
  }

  fun periodOfIsoDate(isoDate: String): String? {
    val match = isoDateRegex.matchEntire(isoDate) ?: return null
    val year = match.groupValues[1].toIntOrNull() ?: return null
    val month = match.groupValues[2].toIntOrNull() ?: return null
    if (month !in 1..12) return null
    return formatPeriodYm(year, month)
  }

  fun isoDateToUtcMillis(isoDate: String): Long? {
    val match = isoDateRegex.matchEntire(isoDate) ?: return null
    val year = match.groupValues[1].toIntOrNull() ?: return null
    val month = match.groupValues[2].toIntOrNull() ?: return null
    val day = match.groupValues[3].toIntOrNull() ?: return null
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    cal.clear()
    cal.set(year, month - 1, day, 0, 0, 0)
    return cal.timeInMillis
  }

  fun utcMillisToIsoDate(utcMillis: Long): String {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    cal.timeInMillis = utcMillis
    return formatIsoDate(
      year = cal.get(Calendar.YEAR),
      month = cal.get(Calendar.MONTH) + 1,
      day = cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun formatRecordCode(id: Long): String = String.format(Locale.US, "#TRX-%04d", id)
}

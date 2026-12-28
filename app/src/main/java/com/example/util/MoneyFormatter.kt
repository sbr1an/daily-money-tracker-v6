package com.example.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import kotlin.math.abs

/**
 * Formats integer Rupiah values with Indonesian dot thousand separators (e.g. "Rp1.500.000").
 */
object MoneyFormatter {
  private const val MAX_SUPPORTED_DIGITS = 12
  const val MAX_AMOUNT_RUPIAH: Long = 999_999_999_999L

  fun formatRupiah(amount: Long, includePrefix: Boolean = true): String {
    val isNegative = amount < 0
    val digits = formatDigitsWithDots(abs(amount).toString())
    val sign = if (isNegative) "-" else ""
    return if (includePrefix) "${sign}Rp$digits" else "$sign$digits"
  }

  fun formatDigitsWithDots(rawDigits: String): String {
    if (rawDigits.isEmpty()) return "0"
    val clean = rawDigits.filter { it.isDigit() }.trimStart('0').ifEmpty { "0" }
    val sb = StringBuilder(clean.length + clean.length / 3)
    for (i in clean.indices) {
      if (i > 0 && (clean.length - i) % 3 == 0) {
        sb.append('.')
      }
      sb.append(clean[i])
    }
    return sb.toString()
  }

  fun sanitizeAmountInput(input: String): String {
    val digits = input.filter { it.isDigit() }.trimStart('0')
    return digits.take(MAX_SUPPORTED_DIGITS)
  }

  fun parseAmountOrNull(rawDigits: String): Long? {
    val digits = rawDigits.filter { it.isDigit() }
    if (digits.isEmpty()) return null
    return digits.toLongOrNull()
  }
}

/**
 * Displays raw numeric digits with live Indonesian dot grouping (e.g. "1500000" -> "1.500.000").
 */
class RupiahThousandsVisualTransformation : VisualTransformation {
  override fun filter(text: AnnotatedString): TransformedText {
    val raw = text.text
    if (raw.isEmpty()) {
      return TransformedText(text, OffsetMapping.Identity)
    }
    val formatted = MoneyFormatter.formatDigitsWithDots(raw)

    val offsetMapping =
      object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
          val clamped = offset.coerceIn(0, raw.length)
          var digitsSeen = 0
          for (i in formatted.indices) {
            if (digitsSeen == clamped) return i
            if (formatted[i].isDigit()) digitsSeen++
          }
          return formatted.length
        }

        override fun transformedToOriginal(offset: Int): Int {
          val clamped = offset.coerceIn(0, formatted.length)
          var digitsBefore = 0
          for (i in 0 until clamped) {
            if (formatted[i].isDigit()) digitsBefore++
          }
          return digitsBefore.coerceIn(0, raw.length)
        }
      }

    return TransformedText(AnnotatedString(formatted), offsetMapping)
  }
}

package com.example.ui.state

import com.example.data.local.TransferRecord

const val MONTHLY_TARGET_RUPIAH: Long = 1_500_000L

enum class StatusFilter {
  ALL,
  RECEIVED,
  PENDING,
}

enum class CsvExportScope {
  SELECTED_PERIOD,
  ALL_PERIODS,
}

data class PeriodSummary(
  val periodYm: String,
  val targetRupiah: Long = MONTHLY_TARGET_RUPIAH,
  val totalReceived: Long = 0L,
  val totalRecordedPending: Long = 0L,
  val remainingUnreceived: Long = MONTHLY_TARGET_RUPIAH,
  val surplusRupiah: Long = 0L,
  val receivedProgress: Float = 0f,
  val pendingOverlayProgress: Float = 0f,
  val progressPercent: Int = 0,
  val recordCount: Int = 0,
) {
  val totalRecorded: Long
    get() = totalReceived + totalRecordedPending

  val isTargetMet: Boolean
    get() = totalReceived >= targetRupiah
}

/**
 * Computes isolated monthly target metrics using ONLY records matching [periodYm].
 * Recording an entry in 2027-01 (even if recordedDate is in 2026-12) never alters 2026-12.
 */
fun computePeriodSummary(
  periodYm: String,
  records: List<TransferRecord>,
  targetRupiah: Long = MONTHLY_TARGET_RUPIAH,
): PeriodSummary {
  val periodRecords = records.filter { it.periodYm == periodYm }
  val totalReceived = periodRecords.filter { it.isReceived }.sumOf { it.amountRupiah }
  val totalRecordedPending = periodRecords.filter { !it.isReceived }.sumOf { it.amountRupiah }
  val remainingUnreceived = (targetRupiah - totalReceived).coerceAtLeast(0L)
  val surplus = (totalReceived - targetRupiah).coerceAtLeast(0L)
  val receivedProgress =
    if (targetRupiah <= 0L) 1f else (totalReceived.toDouble() / targetRupiah.toDouble()).toFloat().coerceIn(0f, 1f)
  val combinedProgress =
    if (targetRupiah <= 0L) 1f
    else ((totalReceived + totalRecordedPending).toDouble() / targetRupiah.toDouble()).toFloat().coerceIn(0f, 1f)
  val progressPercent =
    if (targetRupiah <= 0L) 100 else ((totalReceived * 100L) / targetRupiah).toInt().coerceAtLeast(0)

  return PeriodSummary(
    periodYm = periodYm,
    targetRupiah = targetRupiah,
    totalReceived = totalReceived,
    totalRecordedPending = totalRecordedPending,
    remainingUnreceived = remainingUnreceived,
    surplusRupiah = surplus,
    receivedProgress = receivedProgress,
    pendingOverlayProgress = combinedProgress,
    progressPercent = progressPercent,
    recordCount = periodRecords.size,
  )
}

data class MoneyTrackerUiState(
  val selectedPeriodYm: String,
  val statusFilter: StatusFilter = StatusFilter.ALL,
  val isLoading: Boolean = true,
  val periodRecords: List<TransferRecord> = emptyList(),
  val allRecordsCount: Int = 0,
  val recordedPeriods: List<String> = emptyList(),
  val summary: PeriodSummary = PeriodSummary(periodYm = selectedPeriodYm),
  val allRecords: List<TransferRecord> = emptyList(),
) {
  val filteredRecords: List<TransferRecord>
    get() =
      when (statusFilter) {
        StatusFilter.ALL -> periodRecords
        StatusFilter.RECEIVED -> periodRecords.filter { it.isReceived }
        StatusFilter.PENDING -> periodRecords.filter { !it.isReceived }
      }
}

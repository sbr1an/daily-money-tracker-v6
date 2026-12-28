package com.example

import com.example.data.local.TransferRecord
import com.example.ui.state.MONTHLY_TARGET_RUPIAH
import com.example.ui.state.computePeriodSummary
import com.example.util.CsvExporter
import com.example.util.MoneyFormatter
import com.example.util.PeriodDateUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyTrackerLogicTest {

  @Test
  fun crossPeriodEntry_onlyReducesTargetOfSelectedPeriod() {
    val decRecord =
      TransferRecord(
        id = 1L,
        recordedDate = "2026-12-28",
        periodYm = "2026-12",
        amountRupiah = 500_000L,
        isReceived = true,
        note = "Kiriman Desember",
      )
    val janRecordedToday =
      TransferRecord(
        id = 2L,
        recordedDate = "2026-12-28", // Today is Dec 28, 2026
        periodYm = "2027-01", // Assigned to January 2027
        amountRupiah = 700_000L,
        isReceived = true,
        note = "Titipan Januari",
      )
    val allRecords = listOf(decRecord, janRecordedToday)

    val decSummary = computePeriodSummary("2026-12", allRecords)
    val janSummary = computePeriodSummary("2027-01", allRecords)

    assertEquals(MONTHLY_TARGET_RUPIAH, decSummary.targetRupiah)
    assertEquals(500_000L, decSummary.totalReceived)
    assertEquals(1_000_000L, decSummary.remainingUnreceived)
    assertEquals(1, decSummary.recordCount)

    assertEquals(700_000L, janSummary.totalReceived)
    assertEquals(800_000L, janSummary.remainingUnreceived)
    assertEquals(1, janSummary.recordCount)
  }

  @Test
  fun multipleEntriesSameDay_andPendingVsReceivedCalculation() {
    val records =
      listOf(
        TransferRecord(
          id = 1L,
          recordedDate = "2026-12-28",
          periodYm = "2026-12",
          amountRupiah = 400_000L,
          isReceived = true,
        ),
        TransferRecord(
          id = 2L,
          recordedDate = "2026-12-28",
          periodYm = "2026-12",
          amountRupiah = 350_000L,
          isReceived = false,
        ),
        TransferRecord(
          id = 3L,
          recordedDate = "2026-12-28",
          periodYm = "2026-12",
          amountRupiah = 350_000L,
          isReceived = true,
        ),
      )

    val summary = computePeriodSummary("2026-12", records)

    assertEquals(3, summary.recordCount)
    assertEquals(750_000L, summary.totalReceived)
    assertEquals(350_000L, summary.totalRecordedPending)
    assertEquals(750_000L, summary.remainingUnreceived)
    assertEquals(50, summary.progressPercent)
    assertFalse(summary.isTargetMet)
  }

  @Test
  fun surplusCalculatedWhenReceivedExceedsTarget() {
    val records =
      listOf(
        TransferRecord(
          id = 1L,
          recordedDate = "2026-12-28",
          periodYm = "2026-12",
          amountRupiah = 1_800_000L,
          isReceived = true,
        )
      )

    val summary = computePeriodSummary("2026-12", records)

    assertTrue(summary.isTargetMet)
    assertEquals(0L, summary.remainingUnreceived)
    assertEquals(300_000L, summary.surplusRupiah)
    assertEquals(1f, summary.receivedProgress)
    assertEquals(120, summary.progressPercent)
  }

  @Test
  fun rupiahFormatter_formatsAndSanitizesProperly() {
    assertEquals("Rp1.500.000", MoneyFormatter.formatRupiah(1_500_000L))
    assertEquals("Rp0", MoneyFormatter.formatRupiah(0L))
    assertEquals("500000", MoneyFormatter.sanitizeAmountInput("00Rp 500.000"))
    assertEquals(500_000L, MoneyFormatter.parseAmountOrNull("500000"))
  }

  @Test
  fun periodDateUtil_shiftsAcrossYearBoundary() {
    assertEquals("2027-01", PeriodDateUtil.shiftPeriod("2026-12", 1))
    assertEquals("2026-12", PeriodDateUtil.shiftPeriod("2027-01", -1))
    assertEquals("Januari 2027", PeriodDateUtil.formatPeriodLabel("2027-01"))
    assertEquals("28 Des 2026", PeriodDateUtil.formatIsoDateReadable("2026-12-28"))
    assertEquals("2026-12", PeriodDateUtil.periodOfIsoDate("2026-12-28"))
  }

  @Test
  fun csvExporter_escapesQuotesCommasAndFormulaPrefixes() {
    val records =
      listOf(
        TransferRecord(
          id = 7L,
          recordedDate = "2026-12-28",
          periodYm = "2027-01",
          amountRupiah = 250_000L,
          isReceived = false,
          note = "=SUM(A1), \"cicilan\"",
          createdAtMillis = 0L,
        )
      )

    val csv = CsvExporter.buildCsv(records)
    assertTrue(csv.startsWith("\uFEFFID,Tanggal Catat,Periode Bulan,Nominal Rupiah,Status,Catatan,Dibuat Pada"))
    assertTrue(csv.contains("#TRX-0007,2026-12-28,2027-01,250000,Belum diterima"))
    assertTrue(csv.contains("\"'=SUM(A1), \"\"cicilan\"\"\""))
  }
}

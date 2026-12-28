package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local Room entity representing a single money transfer entry.
 * Multiple entries are allowed on the same [recordedDate] and within the same [periodYm].
 */
@Entity(
  tableName = "transfer_records",
  indices = [Index(value = ["period_ym"]), Index(value = ["recorded_date"])],
)
data class TransferRecord(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  @ColumnInfo(name = "recorded_date") val recordedDate: String,
  @ColumnInfo(name = "period_ym") val periodYm: String,
  @ColumnInfo(name = "amount_rupiah") val amountRupiah: Long,
  @ColumnInfo(name = "is_received") val isReceived: Boolean,
  @ColumnInfo(name = "note") val note: String = "",
  @ColumnInfo(name = "created_at_millis") val createdAtMillis: Long = System.currentTimeMillis(),
)

package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransferDao {
  @Query(
    """
    SELECT * FROM transfer_records
    WHERE period_ym = :periodYm
    ORDER BY recorded_date DESC, created_at_millis DESC, id DESC
    """
  )
  fun observeByPeriod(periodYm: String): Flow<List<TransferRecord>>

  @Query(
    """
    SELECT * FROM transfer_records
    ORDER BY period_ym DESC, recorded_date DESC, created_at_millis DESC, id DESC
    """
  )
  fun observeAll(): Flow<List<TransferRecord>>

  @Query("SELECT DISTINCT period_ym FROM transfer_records ORDER BY period_ym DESC")
  fun observeRecordedPeriods(): Flow<List<String>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(record: TransferRecord): Long

  @Update
  suspend fun update(record: TransferRecord)

  @Delete
  suspend fun delete(record: TransferRecord)

  @Query("DELETE FROM transfer_records WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM transfer_records WHERE period_ym = :periodYm")
  suspend fun deleteAllByPeriod(periodYm: String): Int

  @Query("UPDATE transfer_records SET is_received = :isReceived WHERE id = :id")
  suspend fun updateReceivedStatus(id: Long, isReceived: Boolean)
}

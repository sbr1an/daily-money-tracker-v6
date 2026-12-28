package com.example.data.repository

import com.example.data.local.TransferDao
import com.example.data.local.TransferRecord
import kotlinx.coroutines.flow.Flow

interface TransferRepository {
  fun observeByPeriod(periodYm: String): Flow<List<TransferRecord>>

  fun observeAll(): Flow<List<TransferRecord>>

  fun observeRecordedPeriods(): Flow<List<String>>

  suspend fun insert(record: TransferRecord): Long

  suspend fun update(record: TransferRecord)

  suspend fun delete(record: TransferRecord)

  suspend fun deleteById(id: Long)

  suspend fun deleteAllByPeriod(periodYm: String): Int

  suspend fun setReceived(id: Long, isReceived: Boolean)
}

class RoomTransferRepository(private val dao: TransferDao) : TransferRepository {
  override fun observeByPeriod(periodYm: String): Flow<List<TransferRecord>> =
    dao.observeByPeriod(periodYm)

  override fun observeAll(): Flow<List<TransferRecord>> = dao.observeAll()

  override fun observeRecordedPeriods(): Flow<List<String>> = dao.observeRecordedPeriods()

  override suspend fun insert(record: TransferRecord): Long = dao.insert(record)

  override suspend fun update(record: TransferRecord) = dao.update(record)

  override suspend fun delete(record: TransferRecord) = dao.delete(record)

  override suspend fun deleteById(id: Long) = dao.deleteById(id)

  override suspend fun deleteAllByPeriod(periodYm: String): Int = dao.deleteAllByPeriod(periodYm)

  override suspend fun setReceived(id: Long, isReceived: Boolean) =
    dao.updateReceivedStatus(id, isReceived)
}

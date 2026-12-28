package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.TransferRecord
import com.example.data.repository.TransferRepository
import com.example.ui.state.CsvExportScope
import com.example.ui.state.MoneyTrackerUiState
import com.example.ui.state.StatusFilter
import com.example.ui.state.computePeriodSummary
import com.example.util.PeriodDateUtil
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiEvent {
  data class RecordAdded(val periodYm: String) : UiEvent

  data object RecordUpdated : UiEvent

  data object RecordDeleted : UiEvent

  data class StatusToggled(val isReceived: Boolean) : UiEvent

  data class PeriodCleared(val periodYm: String) : UiEvent

  data class DatabaseError(val message: String?) : UiEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class MoneyTrackerViewModel(private val repository: TransferRepository) : ViewModel() {

  private val selectedPeriod = MutableStateFlow(PeriodDateUtil.currentPeriodYm())
  private val statusFilter = MutableStateFlow(StatusFilter.ALL)

  private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 4)
  val events: SharedFlow<UiEvent> = _events.asSharedFlow()

  private val periodRecordsFlow =
    selectedPeriod.flatMapLatest { period -> repository.observeByPeriod(period) }

  val uiState: StateFlow<MoneyTrackerUiState> =
    combine(
        selectedPeriod,
        statusFilter,
        periodRecordsFlow,
        repository.observeAll(),
        repository.observeRecordedPeriods(),
      ) { period, filter, periodRecords, allRecords, recordedPeriods ->
        val summary = computePeriodSummary(periodYm = period, records = periodRecords)
        MoneyTrackerUiState(
          selectedPeriodYm = period,
          statusFilter = filter,
          isLoading = false,
          periodRecords = periodRecords,
          allRecordsCount = allRecords.size,
          recordedPeriods = recordedPeriods,
          summary = summary,
          allRecords = allRecords,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue =
          MoneyTrackerUiState(selectedPeriodYm = selectedPeriod.value, isLoading = true),
      )

  fun selectPeriod(periodYm: String) {
    if (PeriodDateUtil.parseYearMonth(periodYm) != null) {
      selectedPeriod.value = periodYm
    }
  }

  fun shiftPeriod(deltaMonths: Int) {
    selectedPeriod.value = PeriodDateUtil.shiftPeriod(selectedPeriod.value, deltaMonths)
  }

  fun setStatusFilter(filter: StatusFilter) {
    statusFilter.value = filter
  }

  fun addRecord(
    recordedDate: String,
    periodYm: String,
    amountRupiah: Long,
    isReceived: Boolean,
    note: String,
  ) {
    viewModelScope.launch {
      runCatching {
          repository.insert(
            TransferRecord(
              recordedDate = recordedDate,
              periodYm = periodYm,
              amountRupiah = amountRupiah,
              isReceived = isReceived,
              note = note.trim(),
              createdAtMillis = System.currentTimeMillis(),
            )
          )
        }
        .onSuccess { _events.tryEmit(UiEvent.RecordAdded(periodYm)) }
        .onFailure { _events.tryEmit(UiEvent.DatabaseError(it.localizedMessage)) }
    }
  }

  fun updateRecord(
    existing: TransferRecord,
    recordedDate: String,
    periodYm: String,
    amountRupiah: Long,
    isReceived: Boolean,
    note: String,
  ) {
    viewModelScope.launch {
      runCatching {
          repository.update(
            existing.copy(
              recordedDate = recordedDate,
              periodYm = periodYm,
              amountRupiah = amountRupiah,
              isReceived = isReceived,
              note = note.trim(),
            )
          )
        }
        .onSuccess { _events.tryEmit(UiEvent.RecordUpdated) }
        .onFailure { _events.tryEmit(UiEvent.DatabaseError(it.localizedMessage)) }
    }
  }

  fun toggleRecordStatus(record: TransferRecord) {
    viewModelScope.launch {
      val nextStatus = !record.isReceived
      runCatching { repository.setReceived(record.id, nextStatus) }
        .onSuccess { _events.tryEmit(UiEvent.StatusToggled(nextStatus)) }
        .onFailure { _events.tryEmit(UiEvent.DatabaseError(it.localizedMessage)) }
    }
  }

  fun deleteRecord(record: TransferRecord) {
    viewModelScope.launch {
      runCatching { repository.delete(record) }
        .onSuccess { _events.tryEmit(UiEvent.RecordDeleted) }
        .onFailure { _events.tryEmit(UiEvent.DatabaseError(it.localizedMessage)) }
    }
  }

  fun deleteAllInSelectedPeriod() {
    val period = selectedPeriod.value
    viewModelScope.launch {
      runCatching { repository.deleteAllByPeriod(period) }
        .onSuccess { _events.tryEmit(UiEvent.PeriodCleared(period)) }
        .onFailure { _events.tryEmit(UiEvent.DatabaseError(it.localizedMessage)) }
    }
  }

  fun getRecordsForExport(scope: CsvExportScope): List<TransferRecord> {
    val state = uiState.value
    return when (scope) {
      CsvExportScope.SELECTED_PERIOD -> state.periodRecords
      CsvExportScope.ALL_PERIODS -> state.allRecords
    }
  }

  fun getExportFileScopeLabel(scope: CsvExportScope): String {
    return when (scope) {
      CsvExportScope.SELECTED_PERIOD -> selectedPeriod.value
      CsvExportScope.ALL_PERIODS -> "semua_periode"
    }
  }
}

class MoneyTrackerViewModelFactory(private val repository: TransferRepository) :
  ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(MoneyTrackerViewModel::class.java)) {
      return MoneyTrackerViewModel(repository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}

package com.example.ui.screen

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FilterListOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.TransferRecord
import com.example.ui.components.DeleteAllInPeriodDialog
import com.example.ui.components.DeleteRecordDialog
import com.example.ui.components.ExportCsvDialog
import com.example.ui.components.PeriodPickerDialog
import com.example.ui.components.PeriodSelectorBar
import com.example.ui.components.TargetSummaryCard
import com.example.ui.components.TransferFormSheet
import com.example.ui.components.TransferRecordCard
import com.example.ui.state.CsvExportScope
import com.example.ui.state.MoneyTrackerUiState
import com.example.ui.state.StatusFilter
import com.example.ui.viewmodel.MoneyTrackerViewModel
import com.example.ui.viewmodel.UiEvent
import com.example.util.CsvExporter
import com.example.util.PeriodDateUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyTrackerScreen(viewModel: MoneyTrackerViewModel, modifier: Modifier = Modifier) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  // UI dialog / sheet state
  var showFormSheet by remember { mutableStateOf(false) }
  var editingRecord by remember { mutableStateOf<TransferRecord?>(null) }
  var recordToDelete by remember { mutableStateOf<TransferRecord?>(null) }
  var showDeleteAllDialog by remember { mutableStateOf(false) }
  var showPeriodPicker by remember { mutableStateOf(false) }
  var showExportDialog by remember { mutableStateOf(false) }
  var initialExportScope by remember { mutableStateOf(CsvExportScope.SELECTED_PERIOD) }
  var showOverflowMenu by remember { mutableStateOf(false) }
  var pendingSaveExportScope by remember { mutableStateOf<CsvExportScope?>(null) }

  // Resolve string templates outside coroutine callbacks
  val msgAddedTemplate = stringResource(R.string.msg_record_added)
  val msgUpdated = stringResource(R.string.msg_record_updated)
  val msgDeleted = stringResource(R.string.msg_record_deleted)
  val msgStatusTemplate = stringResource(R.string.msg_status_updated)
  val labelReceived = stringResource(R.string.record_status_received)
  val labelPending = stringResource(R.string.record_status_pending)
  val msgClearedTemplate = stringResource(R.string.msg_period_cleared)
  val msgDbError = stringResource(R.string.msg_db_error)
  val msgCsvSaved = stringResource(R.string.msg_csv_saved)
  val msgCsvSaveFailed = stringResource(R.string.msg_csv_save_failed)
  val msgCsvEmpty = stringResource(R.string.msg_csv_empty)
  val msgCsvShareChooser = stringResource(R.string.msg_csv_share_chooser)
  val msgCsvShareFailed = stringResource(R.string.msg_csv_share_failed)

  // Storage Access Framework CSV saver (zero runtime permissions)
  val createDocumentLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
      val exportScope = pendingSaveExportScope
      pendingSaveExportScope = null
      if (uri != null && exportScope != null) {
        val records = viewModel.getRecordsForExport(exportScope)
        scope.launch {
          val result =
            withContext(Dispatchers.IO) { CsvExporter.writeCsvToUri(context, uri, records) }
          snackbarHostState.showSnackbar(
            if (result.isSuccess) msgCsvSaved else msgCsvSaveFailed
          )
        }
      }
    }

  // Observe one-shot ViewModel events
  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      val message =
        when (event) {
          is UiEvent.RecordAdded ->
            String.format(msgAddedTemplate, PeriodDateUtil.formatPeriodLabel(event.periodYm))
          UiEvent.RecordUpdated -> msgUpdated
          UiEvent.RecordDeleted -> msgDeleted
          is UiEvent.StatusToggled ->
            String.format(msgStatusTemplate, if (event.isReceived) labelReceived else labelPending)
          is UiEvent.PeriodCleared ->
            String.format(msgClearedTemplate, PeriodDateUtil.formatPeriodLabel(event.periodYm))
          is UiEvent.DatabaseError -> event.message ?: msgDbError
        }
      snackbarHostState.showSnackbar(message)
    }
  }

  val startSaveCsv: (CsvExportScope) -> Unit = { exportScope ->
    showExportDialog = false
    val records = viewModel.getRecordsForExport(exportScope)
    if (records.isEmpty()) {
      scope.launch { snackbarHostState.showSnackbar(msgCsvEmpty) }
    } else {
      pendingSaveExportScope = exportScope
      val fileName = CsvExporter.suggestedFileName(viewModel.getExportFileScopeLabel(exportScope))
      createDocumentLauncher.launch(fileName)
    }
  }

  val startShareCsv: (CsvExportScope) -> Unit = { exportScope ->
    showExportDialog = false
    val records = viewModel.getRecordsForExport(exportScope)
    if (records.isEmpty()) {
      scope.launch { snackbarHostState.showSnackbar(msgCsvEmpty) }
    } else {
      val fileName = CsvExporter.suggestedFileName(viewModel.getExportFileScopeLabel(exportScope))
      scope.launch {
        val result =
          withContext(Dispatchers.IO) {
            CsvExporter.createShareableCsvUri(context, fileName, records)
          }
        result
          .onSuccess { uri ->
            val shareIntent =
              Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
              }
            context.startActivity(Intent.createChooser(shareIntent, msgCsvShareChooser))
          }
          .onFailure { snackbarHostState.showSnackbar(msgCsvShareFailed) }
      }
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      CenterAlignedTopAppBar(
        title = {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = stringResource(R.string.app_subtitle),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        },
        actions = {
          IconButton(
            onClick = {
              initialExportScope = CsvExportScope.SELECTED_PERIOD
              showExportDialog = true
            },
            modifier = Modifier.testTag("top_export_csv_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.FileDownload,
              contentDescription = stringResource(R.string.action_export_csv),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          Box {
            IconButton(
              onClick = { showOverflowMenu = true },
              modifier = Modifier.testTag("top_more_menu_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.action_more_options),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            DropdownMenu(
              expanded = showOverflowMenu,
              onDismissRequest = { showOverflowMenu = false },
            ) {
              DropdownMenuItem(
                text = { Text(stringResource(R.string.action_export_period_csv)) },
                leadingIcon = { Icon(Icons.Outlined.FileDownload, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  initialExportScope = CsvExportScope.SELECTED_PERIOD
                  showExportDialog = true
                },
                enabled = uiState.periodRecords.isNotEmpty(),
                modifier = Modifier.testTag("menu_export_period_csv"),
              )
              DropdownMenuItem(
                text = { Text(stringResource(R.string.action_export_all_csv)) },
                leadingIcon = { Icon(Icons.Outlined.FileDownload, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  initialExportScope = CsvExportScope.ALL_PERIODS
                  showExportDialog = true
                },
                enabled = uiState.allRecordsCount > 0,
                modifier = Modifier.testTag("menu_export_all_csv"),
              )
              HorizontalDivider()
              DropdownMenuItem(
                text = {
                  Text(
                    text = stringResource(R.string.action_delete_all_period),
                    color =
                      if (uiState.periodRecords.isNotEmpty()) {
                        MaterialTheme.colorScheme.error
                      } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                      },
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = null,
                    tint =
                      if (uiState.periodRecords.isNotEmpty()) {
                        MaterialTheme.colorScheme.error
                      } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                      },
                  )
                },
                onClick = {
                  showOverflowMenu = false
                  showDeleteAllDialog = true
                },
                enabled = uiState.periodRecords.isNotEmpty(),
                modifier = Modifier.testTag("menu_delete_all_period"),
              )
            }
          }
        },
        colors =
          TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          ),
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = {
          editingRecord = null
          showFormSheet = true
        },
        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
        text = { Text(stringResource(R.string.action_add_record)) },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_add_record"),
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      val isWideLayout = maxWidth >= 700.dp

      if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      } else if (isWideLayout) {
        // Two-pane layout for tablets & landscape foldables
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
          Column(
            modifier = Modifier.weight(0.45f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            PeriodSelectorBar(
              selectedPeriodYm = uiState.selectedPeriodYm,
              onPrevMonth = { viewModel.shiftPeriod(-1) },
              onNextMonth = { viewModel.shiftPeriod(1) },
              onOpenPicker = { showPeriodPicker = true },
            )
            TargetSummaryCard(summary = uiState.summary)
            QuickActionsRow(
              hasPeriodRecords = uiState.periodRecords.isNotEmpty(),
              onExportClick = {
                initialExportScope = CsvExportScope.SELECTED_PERIOD
                showExportDialog = true
              },
              onDeleteAllClick = { showDeleteAllDialog = true },
            )
          }

          RecordsPane(
            uiState = uiState,
            onSelectFilter = viewModel::setStatusFilter,
            onToggleStatus = viewModel::toggleRecordStatus,
            onEditRecord = { record ->
              editingRecord = record
              showFormSheet = true
            },
            onDeleteRecord = { record -> recordToDelete = record },
            onAddFirstRecord = {
              editingRecord = null
              showFormSheet = true
            },
            modifier = Modifier.weight(0.55f).fillMaxHeight(),
          )
        }
      } else {
        // Single-column fluid layout for handheld phones
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).fillMaxHeight(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            item(key = "period_selector") {
              PeriodSelectorBar(
                selectedPeriodYm = uiState.selectedPeriodYm,
                onPrevMonth = { viewModel.shiftPeriod(-1) },
                onNextMonth = { viewModel.shiftPeriod(1) },
                onOpenPicker = { showPeriodPicker = true },
              )
            }

            item(key = "summary_card") { TargetSummaryCard(summary = uiState.summary) }

            item(key = "section_header") {
              RecordsHeaderAndFilters(
                uiState = uiState,
                onSelectFilter = viewModel::setStatusFilter,
              )
            }

            if (uiState.periodRecords.isEmpty()) {
              item(key = "empty_period") {
                EmptyPeriodCard(
                  periodYm = uiState.selectedPeriodYm,
                  onAddClick = {
                    editingRecord = null
                    showFormSheet = true
                  },
                )
              }
            } else if (uiState.filteredRecords.isEmpty()) {
              item(key = "empty_filter") {
                EmptyFilterCard(
                  periodYm = uiState.selectedPeriodYm,
                  onResetFilter = { viewModel.setStatusFilter(StatusFilter.ALL) },
                )
              }
            } else {
              items(items = uiState.filteredRecords, key = { it.id }) { record ->
                TransferRecordCard(
                  record = record,
                  onToggleStatus = { viewModel.toggleRecordStatus(record) },
                  onEdit = {
                    editingRecord = record
                    showFormSheet = true
                  },
                  onDelete = { recordToDelete = record },
                  modifier = Modifier.animateItem(),
                )
              }
            }
          }
        }
      }
    }
  }

  // Modals & Dialogs
  if (showFormSheet) {
    TransferFormSheet(
      editingRecord = editingRecord,
      defaultPeriodYm = uiState.selectedPeriodYm,
      recordedPeriods = uiState.recordedPeriods,
      onDismiss = {
        showFormSheet = false
        editingRecord = null
      },
      onSave = { recordedDate, periodYm, amountRupiah, isReceived, note ->
        val existing = editingRecord
        if (existing == null) {
          viewModel.addRecord(recordedDate, periodYm, amountRupiah, isReceived, note)
        } else {
          viewModel.updateRecord(existing, recordedDate, periodYm, amountRupiah, isReceived, note)
        }
        showFormSheet = false
        editingRecord = null
      },
    )
  }

  if (showPeriodPicker) {
    PeriodPickerDialog(
      initialPeriodYm = uiState.selectedPeriodYm,
      recordedPeriods = uiState.recordedPeriods,
      onSelect = viewModel::selectPeriod,
      onDismiss = { showPeriodPicker = false },
    )
  }

  recordToDelete?.let { record ->
    DeleteRecordDialog(
      record = record,
      onConfirm = {
        viewModel.deleteRecord(record)
        recordToDelete = null
      },
      onDismiss = { recordToDelete = null },
    )
  }

  if (showDeleteAllDialog) {
    DeleteAllInPeriodDialog(
      periodYm = uiState.selectedPeriodYm,
      recordCount = uiState.periodRecords.size,
      onConfirm = {
        viewModel.deleteAllInSelectedPeriod()
        showDeleteAllDialog = false
      },
      onDismiss = { showDeleteAllDialog = false },
    )
  }

  if (showExportDialog) {
    ExportCsvDialog(
      selectedPeriodYm = uiState.selectedPeriodYm,
      periodRecordCount = uiState.periodRecords.size,
      allRecordCount = uiState.allRecordsCount,
      initialScope = initialExportScope,
      onSaveToDevice = startSaveCsv,
      onShareFile = startShareCsv,
      onDismiss = { showExportDialog = false },
    )
  }
}

@Composable
private fun QuickActionsRow(
  hasPeriodRecords: Boolean,
  onExportClick: () -> Unit,
  onDeleteAllClick: () -> Unit,
) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    OutlinedButton(
      onClick = onExportClick,
      enabled = hasPeriodRecords,
      modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("side_export_csv_button"),
      shape = RoundedCornerShape(14.dp),
    ) {
      Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = stringResource(R.string.action_export_csv),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    OutlinedButton(
      onClick = onDeleteAllClick,
      enabled = hasPeriodRecords,
      modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("side_delete_all_button"),
      shape = RoundedCornerShape(14.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.DeleteSweep,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = stringResource(R.string.action_delete),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun RecordsPane(
  uiState: MoneyTrackerUiState,
  onSelectFilter: (StatusFilter) -> Unit,
  onToggleStatus: (TransferRecord) -> Unit,
  onEditRecord: (TransferRecord) -> Unit,
  onDeleteRecord: (TransferRecord) -> Unit,
  onAddFirstRecord: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier,
    contentPadding = PaddingValues(bottom = 104.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "pane_header") {
      RecordsHeaderAndFilters(uiState = uiState, onSelectFilter = onSelectFilter)
    }

    if (uiState.periodRecords.isEmpty()) {
      item(key = "pane_empty") {
        EmptyPeriodCard(periodYm = uiState.selectedPeriodYm, onAddClick = onAddFirstRecord)
      }
    } else if (uiState.filteredRecords.isEmpty()) {
      item(key = "pane_empty_filter") {
        EmptyFilterCard(
          periodYm = uiState.selectedPeriodYm,
          onResetFilter = { onSelectFilter(StatusFilter.ALL) },
        )
      }
    } else {
      items(items = uiState.filteredRecords, key = { it.id }) { record ->
        TransferRecordCard(
          record = record,
          onToggleStatus = { onToggleStatus(record) },
          onEdit = { onEditRecord(record) },
          onDelete = { onDeleteRecord(record) },
          modifier = Modifier.animateItem(),
        )
      }
    }
  }
}

@Composable
private fun RecordsHeaderAndFilters(
  uiState: MoneyTrackerUiState,
  onSelectFilter: (StatusFilter) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.records_section_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text =
          stringResource(R.string.summary_entries_count, uiState.filteredRecords.size),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val filters =
        listOf(
          StatusFilter.ALL to stringResource(R.string.filter_all),
          StatusFilter.RECEIVED to stringResource(R.string.filter_received),
          StatusFilter.PENDING to stringResource(R.string.filter_pending),
        )
      filters.forEach { (filter, label) ->
        val selected = uiState.statusFilter == filter
        FilterChip(
          selected = selected,
          onClick = { onSelectFilter(filter) },
          label = { Text(label) },
          leadingIcon =
            if (selected) {
              { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else {
              null
            },
          modifier =
            Modifier.heightIn(min = 48.dp).testTag("filter_chip_${filter.name.lowercase()}"),
        )
      }
    }
  }
}

@Composable
private fun EmptyPeriodCard(periodYm: String, onAddClick: () -> Unit) {
  val previewPainter =
    if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_empty_ledger_1798486223591)
    } else {
      null
    }

  AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
    Surface(
      modifier = Modifier.fillMaxWidth().testTag("empty_period_card"),
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        AsyncImage(
          model = R.drawable.img_empty_ledger_1798486223591,
          contentDescription = stringResource(R.string.cd_empty_ledger_illustration),
          placeholder = previewPainter,
          error = previewPainter,
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.fillMaxWidth(0.72f)
              .widthIn(max = 260.dp)
              .aspectRatio(4f / 3f)
              .clip(RoundedCornerShape(16.dp)),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text =
            stringResource(
              R.string.record_empty_title,
              PeriodDateUtil.formatPeriodLabel(periodYm),
            ),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.record_empty_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(18.dp))
        OutlinedButton(
          onClick = onAddClick,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.heightIn(min = 48.dp).testTag("empty_add_record_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.action_add_record))
        }
      }
    }
  }
}

@Composable
private fun EmptyFilterCard(periodYm: String, onResetFilter: () -> Unit) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("empty_filter_card"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = Icons.Outlined.FilterListOff,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(36.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = stringResource(R.string.record_filter_empty_title),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text =
          stringResource(
            R.string.record_filter_empty_subtitle,
            PeriodDateUtil.formatPeriodLabel(periodYm),
          ),
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))
      OutlinedButton(
        onClick = onResetFilter,
        modifier = Modifier.heightIn(min = 48.dp).testTag("reset_filter_button"),
      ) {
        Text(stringResource(R.string.action_clear_filter))
      }
    }
  }
}

package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransferRecord
import com.example.ui.state.CsvExportScope
import com.example.util.MoneyFormatter
import com.example.util.PeriodDateUtil

@Composable
fun DeleteRecordDialog(
  record: TransferRecord,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.dialog_delete_title)) },
    text = {
      Text(
        text =
          stringResource(
            R.string.dialog_delete_message,
            PeriodDateUtil.formatRecordCode(record.id),
            MoneyFormatter.formatRupiah(record.amountRupiah),
            PeriodDateUtil.formatPeriodLabel(record.periodYm),
          )
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
        modifier = Modifier.testTag("confirm_delete_record_button"),
      ) {
        Text(stringResource(R.string.action_delete))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}

@Composable
fun DeleteAllInPeriodDialog(
  periodYm: String,
  recordCount: Int,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Outlined.DeleteSweep,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
      )
    },
    title = { Text(stringResource(R.string.dialog_delete_all_title)) },
    text = {
      Text(
        text =
          stringResource(
            R.string.dialog_delete_all_message,
            recordCount,
            PeriodDateUtil.formatPeriodLabel(periodYm),
            periodYm,
          )
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
        modifier = Modifier.testTag("confirm_delete_all_button"),
      ) {
        Text(stringResource(R.string.action_delete))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}

@Composable
fun ExportCsvDialog(
  selectedPeriodYm: String,
  periodRecordCount: Int,
  allRecordCount: Int,
  initialScope: CsvExportScope = CsvExportScope.SELECTED_PERIOD,
  onSaveToDevice: (CsvExportScope) -> Unit,
  onShareFile: (CsvExportScope) -> Unit,
  onDismiss: () -> Unit,
) {
  var chosenScope by remember(initialScope) { mutableStateOf(initialScope) }
  val chosenCount =
    if (chosenScope == CsvExportScope.SELECTED_PERIOD) periodRecordCount else allRecordCount

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.dialog_export_title)) },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = stringResource(R.string.dialog_export_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(14.dp))

        ScopeOptionRow(
          selected = chosenScope == CsvExportScope.SELECTED_PERIOD,
          label =
            stringResource(
              R.string.dialog_export_scope_period,
              PeriodDateUtil.formatPeriodLabel(selectedPeriodYm),
              periodRecordCount,
            ),
          onClick = { chosenScope = CsvExportScope.SELECTED_PERIOD },
          testTag = "export_scope_period",
        )
        Spacer(modifier = Modifier.height(8.dp))
        ScopeOptionRow(
          selected = chosenScope == CsvExportScope.ALL_PERIODS,
          label = stringResource(R.string.dialog_export_scope_all, allRecordCount),
          onClick = { chosenScope = CsvExportScope.ALL_PERIODS },
          testTag = "export_scope_all",
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = { onSaveToDevice(chosenScope) },
          enabled = chosenCount > 0,
          modifier =
            Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("export_save_device_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.FileDownload,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.action_save_to_device))
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
          onClick = { onShareFile(chosenScope) },
          enabled = chosenCount > 0,
          modifier =
            Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("export_share_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Share,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.action_share_csv))
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
    },
  )
}

@Composable
private fun ScopeOptionRow(
  selected: Boolean,
  label: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color =
      if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
      } else {
        MaterialTheme.colorScheme.surfaceContainerLow
      },
    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      RadioButton(selected = selected, onClick = onClick)
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

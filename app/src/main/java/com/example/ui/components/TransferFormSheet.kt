package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransferRecord
import com.example.util.MoneyFormatter
import com.example.util.PeriodDateUtil
import com.example.util.RupiahThousandsVisualTransformation

private val quickAmounts =
  listOf(
    "100rb" to 100_000L,
    "250rb" to 250_000L,
    "500rb" to 500_000L,
    "1jt" to 1_000_000L,
    "1,5jt" to 1_500_000L,
  )

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransferFormSheet(
  editingRecord: TransferRecord?,
  defaultPeriodYm: String,
  recordedPeriods: List<String>,
  onDismiss: () -> Unit,
  onSave:
    (
      recordedDate: String,
      periodYm: String,
      amountRupiah: Long,
      isReceived: Boolean,
      note: String,
    ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val isEditing = editingRecord != null

  var amountDigits by remember(editingRecord) {
    mutableStateOf(editingRecord?.amountRupiah?.toString() ?: "")
  }
  var recordedDate by remember(editingRecord) {
    mutableStateOf(editingRecord?.recordedDate ?: PeriodDateUtil.currentDateIso())
  }
  var periodYm by remember(editingRecord, defaultPeriodYm) {
    mutableStateOf(editingRecord?.periodYm ?: defaultPeriodYm)
  }
  var isReceived by remember(editingRecord) { mutableStateOf(editingRecord?.isReceived ?: true) }
  var note by remember(editingRecord) { mutableStateOf(editingRecord?.note ?: "") }
  var amountErrorRes by remember { mutableStateOf<Int?>(null) }

  var showDatePicker by remember { mutableStateOf(false) }
  var showPeriodPicker by remember { mutableStateOf(false) }

  val thousandsTransformation = remember { RupiahThousandsVisualTransformation() }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp)
    ) {
      // Sheet header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text =
              stringResource(
                if (isEditing) R.string.form_title_edit else R.string.form_title_add
              ),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (editingRecord != null) {
            Text(
              text = PeriodDateUtil.formatRecordCode(editingRecord.id),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("form_close_button")) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.action_close),
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Amount input
      OutlinedTextField(
        value = amountDigits,
        onValueChange = { raw ->
          amountDigits = MoneyFormatter.sanitizeAmountInput(raw)
          amountErrorRes = null
        },
        label = { Text(stringResource(R.string.form_label_amount)) },
        placeholder = { Text(stringResource(R.string.form_placeholder_amount)) },
        prefix = {
          Text(
            text = "Rp ",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        },
        visualTransformation = thousandsTransformation,
        isError = amountErrorRes != null,
        supportingText =
          amountErrorRes?.let { errRes -> { Text(text = stringResource(errRes)) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("form_amount_input"),
      )

      Spacer(modifier = Modifier.height(6.dp))

      // Quick nominal chips
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        quickAmounts.forEach { (label, amount) ->
          FilterChip(
            selected = amountDigits == amount.toString(),
            onClick = {
              amountDigits = amount.toString()
              amountErrorRes = null
            },
            label = { Text(text = label, style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("quick_amount_$amount"),
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Recorded Date picker row
      Text(
        text = stringResource(R.string.form_label_date),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          modifier =
            Modifier.weight(1f)
              .heightIn(min = 52.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable { showDatePicker = true }
              .testTag("form_date_picker_button"),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Outlined.Event,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = PeriodDateUtil.formatIsoDateReadable(recordedDate),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = recordedDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        TextButton(
          onClick = { recordedDate = PeriodDateUtil.currentDateIso() },
          modifier = Modifier.heightIn(min = 48.dp).testTag("form_today_button"),
        ) {
          Text(stringResource(R.string.action_today))
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Period YYYY-MM picker row
      Text(
        text = stringResource(R.string.form_label_period),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { showPeriodPicker = true }
            .testTag("form_period_picker_button"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.CalendarMonth,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = PeriodDateUtil.formatPeriodLabel(periodYm),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = periodYm,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Text(
            text = stringResource(R.string.action_edit),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Helper info clarifying target isolation
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text =
              stringResource(
                R.string.form_period_hint,
                PeriodDateUtil.formatPeriodLabel(periodYm),
              ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Status toggle
      Text(
        text = stringResource(R.string.form_label_status),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = isReceived,
          onClick = { isReceived = true },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          icon = {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("form_status_received"),
        ) {
          Text(
            text = stringResource(R.string.record_status_received),
            style = MaterialTheme.typography.labelMedium,
          )
        }
        SegmentedButton(
          selected = !isReceived,
          onClick = { isReceived = false },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          icon = {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("form_status_pending"),
        ) {
          Text(
            text = stringResource(R.string.record_status_pending),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Optional note
      OutlinedTextField(
        value = note,
        onValueChange = { note = it.take(200) },
        label = { Text(stringResource(R.string.form_label_note)) },
        placeholder = { Text(stringResource(R.string.form_placeholder_note)) },
        keyboardOptions =
          KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("form_note_input"),
      )

      Spacer(modifier = Modifier.height(20.dp))

      Button(
        onClick = {
          val parsed = MoneyFormatter.parseAmountOrNull(amountDigits)
          when {
            parsed == null || parsed <= 0L -> amountErrorRes = R.string.form_error_amount_empty
            parsed > MoneyFormatter.MAX_AMOUNT_RUPIAH ->
              amountErrorRes = R.string.form_error_amount_too_large
            else -> onSave(recordedDate, periodYm, parsed, isReceived, note)
          }
        },
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("form_save_button"),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
      ) {
        Text(
          text =
            stringResource(if (isEditing) R.string.action_save_changes else R.string.action_save),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }

  if (showDatePicker) {
    val initialMillis = remember(recordedDate) { PeriodDateUtil.isoDateToUtcMillis(recordedDate) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              recordedDate = PeriodDateUtil.utcMillisToIsoDate(millis)
            }
            showDatePicker = false
          },
          modifier = Modifier.testTag("date_picker_confirm"),
        ) {
          Text(stringResource(R.string.action_save))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showPeriodPicker) {
    PeriodPickerDialog(
      initialPeriodYm = periodYm,
      recordedPeriods = recordedPeriods,
      onSelect = { periodYm = it },
      onDismiss = { showPeriodPicker = false },
    )
  }
}

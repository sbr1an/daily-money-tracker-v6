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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.util.PeriodDateUtil

@Composable
fun PeriodSelectorBar(
  selectedPeriodYm: String,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onOpenPicker: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(onClick = onPrevMonth, modifier = Modifier.testTag("period_prev_button")) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          contentDescription = stringResource(R.string.action_prev_month),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }

      Row(
        modifier =
          Modifier.weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onOpenPicker)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("period_selector_button"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.CalendarMonth,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = PeriodDateUtil.formatPeriodLabel(selectedPeriodYm),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = selectedPeriodYm,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.Rounded.ExpandMore,
          contentDescription = stringResource(R.string.action_select_period),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }

      IconButton(onClick = onNextMonth, modifier = Modifier.testTag("period_next_button")) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = stringResource(R.string.action_next_month),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PeriodPickerDialog(
  initialPeriodYm: String,
  recordedPeriods: List<String>,
  onSelect: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val initialPair = remember(initialPeriodYm) { PeriodDateUtil.parseYearMonth(initialPeriodYm) }
  val currentPair =
    remember { PeriodDateUtil.parseYearMonth(PeriodDateUtil.currentPeriodYm()) ?: (2026 to 12) }
  var displayedYear by remember { mutableIntStateOf(initialPair?.first ?: currentPair.first) }
  val selectedYear = initialPair?.first
  val selectedMonth = initialPair?.second

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(R.string.period_picker_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Year stepper
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = { displayedYear = (displayedYear - 1).coerceAtLeast(2000) },
            modifier = Modifier.testTag("picker_prev_year"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
              contentDescription = stringResource(R.string.period_picker_prev_year),
            )
          }
          Text(
            text = displayedYear.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          IconButton(
            onClick = { displayedYear = (displayedYear + 1).coerceAtMost(2100) },
            modifier = Modifier.testTag("picker_next_year"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = stringResource(R.string.period_picker_next_year),
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4 x 3 month grid with 48dp minimum touch targets
        for (rowIdx in 0 until 4) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            for (colIdx in 0 until 3) {
              val month = rowIdx * 3 + colIdx + 1
              val ym = PeriodDateUtil.formatPeriodYm(displayedYear, month)
              val isSelected = selectedYear == displayedYear && selectedMonth == month
              val hasData = recordedPeriods.contains(ym)

              Surface(
                onClick = {
                  onSelect(ym)
                  onDismiss()
                },
                modifier =
                  Modifier.weight(1f)
                    .heightIn(min = 48.dp)
                    .padding(vertical = 4.dp)
                    .testTag("picker_month_$ym"),
                shape = RoundedCornerShape(12.dp),
                color =
                  when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    hasData -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                  },
                border =
                  if (!isSelected && hasData) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                  } else {
                    null
                  },
              ) {
                Column(
                  modifier = Modifier.padding(vertical = 10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                ) {
                  Text(
                    text = PeriodDateUtil.monthShortName(month),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected || hasData) FontWeight.Bold else FontWeight.Medium,
                    color =
                      when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        hasData -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onSurface
                      },
                  )
                }
              }
            }
          }
        }

        if (recordedPeriods.isNotEmpty()) {
          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = stringResource(R.string.period_picker_saved_months),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            recordedPeriods.take(6).forEach { ym ->
              FilledTonalButton(
                onClick = {
                  onSelect(ym)
                  onDismiss()
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("picker_saved_$ym"),
              ) {
                Text(text = ym, style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = {
          onSelect(PeriodDateUtil.currentPeriodYm())
          onDismiss()
        },
        modifier = Modifier.testTag("picker_this_month_button"),
      ) {
        Text(text = stringResource(R.string.action_today))
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
  )
}

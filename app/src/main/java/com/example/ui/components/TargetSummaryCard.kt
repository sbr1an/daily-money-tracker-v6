package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.state.PeriodSummary
import com.example.ui.theme.HeroAccentGold
import com.example.ui.theme.HeroGradientEnd
import com.example.ui.theme.HeroGradientEndDark
import com.example.ui.theme.HeroGradientStart
import com.example.ui.theme.HeroGradientStartDark
import com.example.ui.theme.HeroPendingSegment
import com.example.ui.theme.HeroTrackTint
import com.example.ui.theme.RupiahHeroStyle
import com.example.ui.theme.RupiahMetricStyle
import com.example.util.MoneyFormatter
import com.example.util.PeriodDateUtil

@Composable
fun TargetSummaryCard(summary: PeriodSummary, modifier: Modifier = Modifier) {
  val isDark = isSystemInDarkTheme()
  val startColor = if (isDark) HeroGradientStartDark else HeroGradientStart
  val endColor = if (isDark) HeroGradientEndDark else HeroGradientEnd

  val animatedReceived by
    animateFloatAsState(
      targetValue = summary.receivedProgress,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
      label = "receivedProgress",
    )
  val animatedPendingOverlay by
    animateFloatAsState(
      targetValue = summary.pendingOverlayProgress,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
      label = "pendingOverlayProgress",
    )

  Surface(
    modifier = modifier.fillMaxWidth().testTag("target_summary_card"),
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 4.dp,
    color = Color.Transparent,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(Brush.linearGradient(colors = listOf(startColor, endColor)))
          .drawBehind {
            drawCircle(
              color = Color.White.copy(alpha = 0.08f),
              radius = size.maxDimension * 0.45f,
              center = Offset(size.width * 0.92f, size.height * 0.08f),
            )
            drawCircle(
              color = HeroAccentGold.copy(alpha = 0.10f),
              radius = size.maxDimension * 0.30f,
              center = Offset(size.width * 0.06f, size.height * 0.95f),
            )
          }
          .padding(20.dp)
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Header row: period target label + entries badge
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.summary_monthly_target),
              style = MaterialTheme.typography.labelMedium,
              color = Color.White.copy(alpha = 0.82f),
            )
            Text(
              text = MoneyFormatter.formatRupiah(summary.targetRupiah),
              style = RupiahMetricStyle,
              color = Color.White,
            )
          }
          Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.18f),
          ) {
            Text(
              text = stringResource(R.string.summary_entries_count, summary.recordCount),
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Main focal metric: Remaining Unreceived OR Target Met
        Text(
          text =
            if (summary.isTargetMet) {
              stringResource(R.string.summary_target_met)
            } else {
              stringResource(R.string.summary_remaining)
            },
          style = MaterialTheme.typography.labelMedium,
          color = if (summary.isTargetMet) HeroAccentGold else Color.White.copy(alpha = 0.85f),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text =
            if (summary.isTargetMet) {
              if (summary.surplusRupiah > 0L) {
                "+${MoneyFormatter.formatRupiah(summary.surplusRupiah)}"
              } else {
                MoneyFormatter.formatRupiah(0L)
              }
            } else {
              MoneyFormatter.formatRupiah(summary.remainingUnreceived)
            },
          style = RupiahHeroStyle,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("summary_remaining_value"),
        )
        if (summary.isTargetMet && summary.surplusRupiah > 0L) {
          Text(
            text = stringResource(R.string.summary_surplus_prefix),
            style = MaterialTheme.typography.labelSmall,
            color = HeroAccentGold,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dual-segment animated progress bar
        Canvas(
          modifier =
            Modifier.fillMaxWidth()
              .height(12.dp)
              .clip(RoundedCornerShape(50))
              .testTag("monthly_progress_bar")
        ) {
          val radius = CornerRadius(size.height / 2f, size.height / 2f)
          // Track
          drawRoundRect(color = HeroTrackTint, size = size, cornerRadius = radius)
          // Pending overlay (amber translucent behind received)
          if (animatedPendingOverlay > animatedReceived) {
            drawRoundRect(
              color = HeroPendingSegment,
              size = Size(width = size.width * animatedPendingOverlay, height = size.height),
              cornerRadius = radius,
            )
          }
          // Received progress (crisp white)
          if (animatedReceived > 0f) {
            drawRoundRect(
              color = Color.White,
              size = Size(width = (size.width * animatedReceived).coerceAtLeast(size.height), height = size.height),
              cornerRadius = radius,
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.summary_progress_label, summary.progressPercent),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
          )
          Text(
            text =
              stringResource(
                R.string.summary_cross_period_note,
                PeriodDateUtil.formatPeriodLabel(summary.periodYm),
              ),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
        Spacer(modifier = Modifier.height(14.dp))

        // Bottom metrics split: Sudah Diterima vs Tercatat Belum Diterima
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SummarySubMetric(
            modifier = Modifier.weight(1f),
            icon = {
              Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(16.dp),
                )
              }
            },
            label = stringResource(R.string.summary_received),
            value = MoneyFormatter.formatRupiah(summary.totalReceived),
            valueTag = "summary_received_value",
          )

          SummarySubMetric(
            modifier = Modifier.weight(1f),
            icon = {
              Box(
                modifier =
                  Modifier.size(28.dp).clip(CircleShape).background(HeroAccentGold.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Schedule,
                  contentDescription = null,
                  tint = HeroAccentGold,
                  modifier = Modifier.size(16.dp),
                )
              }
            },
            label = stringResource(R.string.summary_recorded_pending),
            value = MoneyFormatter.formatRupiah(summary.totalRecordedPending),
            valueTag = "summary_pending_value",
          )
        }
      }
    }
  }
}

@Composable
private fun SummarySubMetric(
  icon: @Composable () -> Unit,
  label: String,
  value: String,
  valueTag: String,
  modifier: Modifier = Modifier,
) {
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    icon()
    Spacer(modifier = Modifier.width(10.dp))
    Column {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.78f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = RupiahMetricStyle,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.testTag(valueTag),
      )
    }
  }
}

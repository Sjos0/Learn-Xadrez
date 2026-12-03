package com.sjos.learnxadrez.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sjos.learnxadrez.R
import com.sjos.learnxadrez.ui.theme.CobaltBlue
import com.sjos.learnxadrez.ui.theme.CoralError
import com.sjos.learnxadrez.ui.theme.CoralSurface
import com.sjos.learnxadrez.ui.theme.IceBlueTint
import com.sjos.learnxadrez.ui.theme.MidnightBlue
import com.sjos.learnxadrez.ui.theme.OceanBlue
import com.sjos.learnxadrez.ui.theme.SoftBlueBorder
import com.sjos.learnxadrez.ui.viewmodel.PositionAnalysisUiState

@Composable
fun PositionAnalysisCard(
  state: PositionAnalysisUiState,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier,
  cardTag: String = "detail_analysis_card",
  cancelTag: String = "detail_cancel_analysis_button",
) {
  if (state is PositionAnalysisUiState.Idle) return

  val isError = state is PositionAnalysisUiState.Error
  val backgroundColor = if (isError) CoralSurface else MaterialTheme.colorScheme.surface
  val borderColor = if (isError) CoralError.copy(alpha = 0.45f) else SoftBlueBorder

  Surface(
    color = backgroundColor,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, borderColor),
    tonalElevation = if (isError) 0.dp else 2.dp,
    modifier = modifier.fillMaxWidth().testTag(cardTag),
  ) {
    when (state) {
      PositionAnalysisUiState.Idle -> Unit
      PositionAnalysisUiState.Loading -> {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              strokeWidth = 2.5.dp,
              color = OceanBlue,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = stringResource(R.string.analysis_loading),
              style = MaterialTheme.typography.bodyMedium,
              color = MidnightBlue,
              fontWeight = FontWeight.Medium,
            )
          }
          TextButton(
            onClick = onCancel,
            modifier = Modifier.minimumInteractiveComponentSize().testTag(cancelTag),
          ) {
            Text(
              text = stringResource(R.string.analysis_cancel),
              color = OceanBlue,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
      is PositionAnalysisUiState.Success -> {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = AppIcons.Psychology,
                contentDescription = null,
                tint = OceanBlue,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = state.evaluationLabel,
                style = MaterialTheme.typography.titleSmall,
                color = MidnightBlue,
                fontWeight = FontWeight.Bold,
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              color = IceBlueTint,
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = state.scoreBadge,
                style = MaterialTheme.typography.labelMedium,
                color = CobaltBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          if (state.bestMoveLabel != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.analysis_best_move, state.bestMoveLabel),
              style = MaterialTheme.typography.bodyMedium,
              color = CobaltBlue,
              fontWeight = FontWeight.SemiBold,
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.analysis_depth_footer, state.depth),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      is PositionAnalysisUiState.Error -> {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = AppIcons.Cancel,
            contentDescription = null,
            tint = CoralError,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = state.message,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF7A1C1C),
            fontWeight = FontWeight.Medium,
          )
        }
      }
    }
  }
}

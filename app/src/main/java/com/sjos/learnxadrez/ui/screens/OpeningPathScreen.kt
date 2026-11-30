package com.sjos.learnxadrez.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sjos.learnxadrez.domain.model.OpeningWithProgress
import com.sjos.learnxadrez.ui.components.BlueHeaderBanner
import com.sjos.learnxadrez.ui.components.BlueProgressBar
import com.sjos.learnxadrez.ui.components.DifficultyBadge
import com.sjos.learnxadrez.ui.components.PlayerColorBadge
import com.sjos.learnxadrez.ui.theme.AppGradients
import com.sjos.learnxadrez.ui.theme.BrightAzure
import com.sjos.learnxadrez.ui.theme.CobaltBlue
import com.sjos.learnxadrez.ui.theme.EmeraldSuccess
import com.sjos.learnxadrez.ui.theme.IceBlueTint
import com.sjos.learnxadrez.ui.theme.MidnightBlue
import com.sjos.learnxadrez.ui.theme.OceanBlue
import com.sjos.learnxadrez.ui.theme.SoftBlueBorder

@Composable
fun OpeningPathScreen(
  openings: List<OpeningWithProgress>,
  onOpenOpeningDetail: (String) -> Unit,
  onStartFlashCards: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize().background(AppGradients.SoftIceWash),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
      contentPadding = PaddingValues(bottom = 28.dp),
    ) {
      item {
        BlueHeaderBanner(
          title = "Caminho de Aberturas",
          subtitle = "Evolua do nível Iniciante ao Avançado com teoria e prática.",
        )
        Spacer(modifier = Modifier.height(16.dp))
      }

      itemsIndexed(openings, key = { _, item -> item.opening.id }) { index, item ->
        val isLast = index == openings.lastIndex
        PathNodeRow(
          stepNumber = index + 1,
          item = item,
          showConnector = !isLast,
          onOpenDetail = { onOpenOpeningDetail(item.opening.id) },
          onOpenCards = { onStartFlashCards(item.opening.id) },
        )
      }
    }
  }
}

@Composable
private fun PathNodeRow(
  stepNumber: Int,
  item: OpeningWithProgress,
  showConnector: Boolean,
  onOpenDetail: () -> Unit,
  onOpenCards: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
    verticalAlignment = Alignment.Top,
  ) {
    // Timeline rail + node
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.width(36.dp),
    ) {
      Spacer(modifier = Modifier.height(14.dp))
      Box(
        modifier =
          Modifier.size(34.dp)
            .clip(CircleShape)
            .background(
              if (item.isMastered) EmeraldSuccess
              else if (item.masteryPercent > 0) BrightAzure
              else CobaltBlue
            ),
        contentAlignment = Alignment.Center,
      ) {
        if (item.isMastered) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Abertura dominada",
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
        } else {
          Text(
            text = stepNumber.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
          )
        }
      }
      if (showConnector) {
        Box(
          modifier =
            Modifier.width(3.dp)
              .height(150.dp)
              .background(IceBlueTint)
        )
      }
    }

    Spacer(modifier = Modifier.width(12.dp))

    // Opening card
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(20.dp),
      border =
        BorderStroke(
          width = if (item.masteryPercent > 0) 1.5.dp else 1.dp,
          color = if (item.isMastered) EmeraldSuccess.copy(alpha = 0.6f) else SoftBlueBorder,
        ),
      tonalElevation = 2.dp,
      modifier =
        Modifier.weight(1f)
          .padding(bottom = 16.dp)
          .clip(RoundedCornerShape(20.dp))
          .clickable(onClick = onOpenDetail)
          .testTag("path_opening_card_${item.opening.id}"),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          DifficultyBadge(difficulty = item.opening.difficulty)
          PlayerColorBadge(color = item.opening.playerColor)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = item.opening.name,
            style = MaterialTheme.typography.titleLarge,
            color = MidnightBlue,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
          )
          Text(
            text = "${item.masteryPercent}%",
            style = MaterialTheme.typography.titleMedium,
            color = if (item.isMastered) EmeraldSuccess else OceanBlue,
            fontWeight = FontWeight.Bold,
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = item.opening.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(12.dp))

        BlueProgressBar(progress = item.masteryPercent / 100f)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color = IceBlueTint.copy(alpha = 0.65f),
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenDetail)
                .testTag("path_theory_btn_${item.opening.id}"),
          ) {
            Row(
              modifier = Modifier.padding(vertical = 10.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.MenuBook,
                contentDescription = null,
                tint = CobaltBlue,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (item.progress.theoryCompleted) "Teoria ✓" else "Teoria",
                style = MaterialTheme.typography.labelLarge,
                color = CobaltBlue,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }

          Surface(
            color = OceanBlue,
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenCards)
                .testTag("path_cards_btn_${item.opening.id}"),
          ) {
            Row(
              modifier = Modifier.padding(vertical = 10.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Style,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Cards (${item.progress.solvedCardIds.size}/${item.opening.flashCards.size})",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }
    }
  }
}

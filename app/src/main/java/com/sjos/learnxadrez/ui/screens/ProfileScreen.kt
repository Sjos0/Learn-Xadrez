package com.sjos.learnxadrez.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sjos.learnxadrez.domain.model.OpeningWithProgress
import com.sjos.learnxadrez.domain.model.UserRank
import com.sjos.learnxadrez.domain.model.UserStats
import com.sjos.learnxadrez.ui.components.BlueHeaderBanner
import com.sjos.learnxadrez.ui.components.BlueProgressBar
import com.sjos.learnxadrez.ui.components.GradientSectionCard
import com.sjos.learnxadrez.ui.components.RankChip
import com.sjos.learnxadrez.ui.theme.AppGradients
import com.sjos.learnxadrez.ui.theme.CobaltBlue
import com.sjos.learnxadrez.ui.theme.EmeraldSuccess
import com.sjos.learnxadrez.ui.theme.IceBlueTint
import com.sjos.learnxadrez.ui.theme.MidnightBlue
import com.sjos.learnxadrez.ui.theme.OceanBlue
import com.sjos.learnxadrez.ui.theme.SkyBlue
import com.sjos.learnxadrez.ui.theme.SoftBlueBorder

@Composable
fun ProfileScreen(
  stats: UserStats?,
  openings: List<OpeningWithProgress>,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize().background(AppGradients.SoftIceWash),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
      contentPadding = PaddingValues(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        BlueHeaderBanner(
          title = "Seu Perfil",
          subtitle = "Acompanhe pontos, evolução de rank e aberturas dominadas.",
        )
      }

      if (stats != null) {
        item {
          Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            GradientSectionCard(
              brush = AppGradients.DeepToSkyHero,
              modifier = Modifier.testTag("profile_rank_card"),
            ) {
              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  RankChip(rank = stats.rank)
                  Text(
                    text = "${stats.totalPoints} pts",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                  )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                  text = stats.rank.badgeDescription,
                  style = MaterialTheme.typography.bodyMedium,
                  color = IceBlueTint.copy(alpha = 0.92f),
                )

                Spacer(modifier = Modifier.height(16.dp))

                BlueProgressBar(
                  progress = stats.rankProgressFraction,
                  trackColor = Color.White.copy(alpha = 0.22f),
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                  text =
                    if (stats.nextRank != null) {
                      "Faltam ${stats.pointsToNextRank} pontos para alcançar ${stats.nextRank.title}"
                    } else {
                      "Rank Avançado conquistado! Próximos títulos em futuras versões: Mestre e Grandmaster."
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = SkyBlue,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }

        // Metrics row
        item {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ProfileMetricTile(
              icon = Icons.Rounded.EmojiEvents,
              value = "${stats.masteredOpeningsCount}/${stats.totalOpeningsCount}",
              label = "Dominadas",
              modifier = Modifier.weight(1f),
            )
            ProfileMetricTile(
              icon = Icons.Rounded.TrackChanges,
              value = "${stats.accuracyPercent}%",
              label = "Acerto",
              modifier = Modifier.weight(1f),
            )
            ProfileMetricTile(
              icon = Icons.Rounded.CheckCircle,
              value = "${stats.totalCorrect}/${stats.totalAttempts}",
              label = "Cards",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Rank Ladder
      item {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
          Text(
            text = "Sistema de Ranks",
            style = MaterialTheme.typography.titleLarge,
            color = MidnightBlue,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, SoftBlueBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              UserRank.entries.forEach { rank ->
                val reached = (stats?.totalPoints ?: 0) >= rank.minPoints
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                      modifier =
                        Modifier.size(28.dp)
                          .clip(CircleShape)
                          .background(if (reached) CobaltBlue else IceBlueTint),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector =
                          if (reached) Icons.Rounded.AutoAwesome else Icons.Rounded.MilitaryTech,
                        contentDescription = null,
                        tint = if (reached) Color.White else CobaltBlue,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      text = rank.title,
                      style = MaterialTheme.typography.titleMedium,
                      color = MidnightBlue,
                      fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
                    )
                  }
                  Text(
                    text = "${rank.minPoints}+ pts",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (reached) OceanBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        }
      }

      // Opening Progress Breakdown
      item {
        Text(
          text = "Progresso por Abertura",
          style = MaterialTheme.typography.titleLarge,
          color = MidnightBlue,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }

      items(openings, key = { it.opening.id }) { item ->
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, SoftBlueBorder),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = item.opening.name,
                style = MaterialTheme.typography.titleMedium,
                color = MidnightBlue,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${item.masteryPercent}%",
                style = MaterialTheme.typography.titleMedium,
                color = if (item.isMastered) EmeraldSuccess else OceanBlue,
                fontWeight = FontWeight.Bold,
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            BlueProgressBar(progress = item.masteryPercent / 100f)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text =
                  if (item.progress.theoryCompleted) "Teoria concluída ✓" else "Teoria pendente",
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (item.progress.theoryCompleted) EmeraldSuccess
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text =
                  "Cards: ${item.progress.solvedCardIds.size}/${item.opening.flashCards.size} • Acertos: ${item.progress.totalCorrect}/${item.progress.totalAttempts}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileMetricTile(
  icon: ImageVector,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, SoftBlueBorder),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = OceanBlue,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        color = MidnightBlue,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

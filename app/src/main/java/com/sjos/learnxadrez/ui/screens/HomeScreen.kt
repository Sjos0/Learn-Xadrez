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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sjos.learnxadrez.domain.model.OpeningWithProgress
import com.sjos.learnxadrez.domain.model.UserStats
import com.sjos.learnxadrez.ui.components.BlueProgressBar
import com.sjos.learnxadrez.ui.components.DifficultyBadge
import com.sjos.learnxadrez.ui.components.GradientSectionCard
import com.sjos.learnxadrez.ui.components.PlayerColorBadge
import com.sjos.learnxadrez.ui.components.RankChip
import com.sjos.learnxadrez.ui.theme.AppGradients
import com.sjos.learnxadrez.ui.theme.BrightAzure
import com.sjos.learnxadrez.ui.theme.CobaltBlue
import com.sjos.learnxadrez.ui.theme.DeepRoyalNavy
import com.sjos.learnxadrez.ui.theme.IceBlueTint
import com.sjos.learnxadrez.ui.theme.MidnightBlue
import com.sjos.learnxadrez.ui.theme.OceanBlue
import com.sjos.learnxadrez.ui.theme.SkyBlue
import com.sjos.learnxadrez.ui.theme.SoftBlueBorder
import com.sjos.learnxadrez.ui.viewmodel.MainAppUiState

@Composable
fun HomeScreen(
  uiState: MainAppUiState,
  onOpenOpeningDetail: (String) -> Unit,
  onStartFlashCards: (String) -> Unit,
  onNavigateToPath: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val stats = uiState.userStats

  Box(
    modifier = modifier.fillMaxSize().background(AppGradients.SoftIceWash),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
      contentPadding = PaddingValues(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      item {
        HomeHeroHeader(stats = stats)
      }

      // Continuar de onde parei (when user has started an opening)
      uiState.continueOpening?.let { continueItem ->
        item {
          Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            SectionTitle(title = "Continuar de onde parei", icon = Icons.Rounded.PlayArrow)
            Spacer(modifier = Modifier.height(10.dp))
            OpeningHighlightCard(
              item = continueItem,
              isHighlighted = true,
              onStudyClick = { onOpenOpeningDetail(continueItem.opening.id) },
              onFlashCardsClick = { onStartFlashCards(continueItem.opening.id) },
              cardTag = "continue_opening_card",
            )
          }
        }
      }

      // Próxima abertura recomendada
      uiState.recommendedOpening?.let { recommended ->
        if (recommended.opening.id != uiState.continueOpening?.opening?.id) {
          item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
              SectionTitle(
                title = "Próxima abertura recomendada",
                icon = Icons.Rounded.AutoAwesome,
              )
              Spacer(modifier = Modifier.height(10.dp))
              OpeningHighlightCard(
                item = recommended,
                isHighlighted = false,
                onStudyClick = { onOpenOpeningDetail(recommended.opening.id) },
                onFlashCardsClick = { onStartFlashCards(recommended.opening.id) },
                cardTag = "recommended_opening_card",
              )
            }
          }
        }
      }

      // Treino Rápido com Flash Cards
      item {
        Column {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            SectionTitle(title = "Treinar Flash Cards", icon = Icons.Rounded.Style)
            Text(
              text = "Ver trilha",
              style = MaterialTheme.typography.labelLarge,
              color = OceanBlue,
              modifier =
                Modifier.clip(RoundedCornerShape(8.dp))
                  .clickable(onClick = onNavigateToPath)
                  .padding(horizontal = 8.dp, vertical = 4.dp)
                  .testTag("home_see_path_link"),
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(uiState.openings, key = { it.opening.id }) { item ->
              QuickFlashCardDeckTile(
                item = item,
                onClick = { onStartFlashCards(item.opening.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HomeHeroHeader(stats: UserStats?) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        .background(AppGradients.DeepToSkyHero)
        .statusBarsPadding()
        .padding(horizontal = 20.dp, vertical = 20.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text = "Learn Xadrez",
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Domine aberturas rumo ao xeque-mate",
          style = MaterialTheme.typography.bodyMedium,
          color = IceBlueTint.copy(alpha = 0.9f),
        )
      }
      if (stats != null) {
        RankChip(rank = stats.rank)
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    Surface(
      color = Color.White.copy(alpha = 0.13f),
      shape = RoundedCornerShape(20.dp),
      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Bolt,
              contentDescription = "Pontuação",
              tint = SkyBlue,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${stats?.totalPoints ?: 0} pontos",
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text =
              "${stats?.masteredOpeningsCount ?: 0}/${stats?.totalOpeningsCount ?: 6} dominadas",
            style = MaterialTheme.typography.labelLarge,
            color = IceBlueTint,
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        BlueProgressBar(
          progress = stats?.rankProgressFraction ?: 0f,
          trackColor = Color.White.copy(alpha = 0.22f),
          brush = AppGradients.AccentAzure,
        )
        Spacer(modifier = Modifier.height(8.dp))
        val rankHint =
          if (stats?.nextRank != null) {
            "Faltam ${stats.pointsToNextRank} pts para o rank ${stats.nextRank.title}"
          } else {
            "Você alcançou o rank máximo do MVP!"
          }
        Text(
          text = rankHint,
          style = MaterialTheme.typography.labelSmall,
          color = IceBlueTint.copy(alpha = 0.9f),
        )
      }
    }
  }
}

@Composable
private fun SectionTitle(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = CobaltBlue,
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun OpeningHighlightCard(
  item: OpeningWithProgress,
  isHighlighted: Boolean,
  onStudyClick: () -> Unit,
  onFlashCardsClick: () -> Unit,
  cardTag: String,
) {
  if (isHighlighted) {
    GradientSectionCard(
      brush = AppGradients.MediumCardBlue,
      modifier = Modifier.testTag(cardTag),
    ) {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          DifficultyBadge(difficulty = item.opening.difficulty)
          PlayerColorBadge(color = item.opening.playerColor)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = item.opening.name,
          style = MaterialTheme.typography.headlineSmall,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = item.opening.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = IceBlueTint.copy(alpha = 0.9f),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Domínio da abertura",
            style = MaterialTheme.typography.labelSmall,
            color = IceBlueTint,
          )
          Text(
            text = "${item.masteryPercent}%",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        BlueProgressBar(
          progress = item.masteryPercent / 100f,
          trackColor = Color.White.copy(alpha = 0.22f),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = onStudyClick,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = DeepRoyalNavy,
              ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("${cardTag}_study_btn"),
          ) {
            Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Teoria", fontWeight = FontWeight.Bold)
          }
          OutlinedButton(
            onClick = onFlashCardsClick,
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("${cardTag}_cards_btn"),
          ) {
            Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Cards", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  } else {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.dp, SoftBlueBorder),
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth().testTag(cardTag),
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          DifficultyBadge(difficulty = item.opening.difficulty)
          PlayerColorBadge(color = item.opening.playerColor)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = item.opening.name,
          style = MaterialTheme.typography.titleLarge,
          color = MidnightBlue,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = item.opening.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        BlueProgressBar(progress = item.masteryPercent / 100f)
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = onStudyClick,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("${cardTag}_study_btn"),
          ) {
            Text("Estudar Abertura", fontWeight = FontWeight.Bold)
          }
          OutlinedButton(
            onClick = onFlashCardsClick,
            border = BorderStroke(1.dp, OceanBlue),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(48.dp).testTag("${cardTag}_cards_btn"),
          ) {
            Text("Cards", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun QuickFlashCardDeckTile(
  item: OpeningWithProgress,
  onClick: () -> Unit,
) {
  val solved = item.progress.solvedCardIds.size
  val total = item.opening.flashCards.size

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, SoftBlueBorder),
    tonalElevation = 2.dp,
    modifier =
      Modifier.width(205.dp)
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .testTag("quick_card_deck_${item.opening.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(color = IceBlueTint, shape = RoundedCornerShape(8.dp)) {
          Text(
            text = item.opening.ecoCode,
            style = MaterialTheme.typography.labelMedium,
            color = CobaltBlue,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = "Iniciar flash cards de ${item.opening.name}",
          tint = BrightAzure,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = item.opening.name,
        style = MaterialTheme.typography.titleMedium,
        color = MidnightBlue,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "$solved/$total cards dominados",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(10.dp))
      BlueProgressBar(progress = if (total == 0) 0f else solved.toFloat() / total)
    }
  }
}

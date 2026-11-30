package com.sjos.learnxadrez.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sjos.learnxadrez.domain.model.OpeningDifficulty
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.UserRank
import com.sjos.learnxadrez.ui.theme.AppGradients
import com.sjos.learnxadrez.ui.theme.BrightAzure
import com.sjos.learnxadrez.ui.theme.CobaltBlue
import com.sjos.learnxadrez.ui.theme.EmeraldSuccess
import com.sjos.learnxadrez.ui.theme.EmeraldSurface
import com.sjos.learnxadrez.ui.theme.IceBlueTint
import com.sjos.learnxadrez.ui.theme.MidnightBlue
import com.sjos.learnxadrez.ui.theme.OceanBlue
import com.sjos.learnxadrez.ui.theme.SkyBlue

@Composable
fun DifficultyBadge(difficulty: OpeningDifficulty, modifier: Modifier = Modifier) {
  val (bgColor, textColor) =
    when (difficulty) {
      OpeningDifficulty.INICIANTE -> EmeraldSurface to EmeraldSuccess
      OpeningDifficulty.INTERMEDIARIO -> IceBlueTint to CobaltBlue
      OpeningDifficulty.AVANCADO -> MidnightBlue to SkyBlue
    }
  Surface(
    color = bgColor,
    shape = RoundedCornerShape(50),
    modifier = modifier,
  ) {
    Text(
      text = difficulty.label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = textColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun PlayerColorBadge(color: PieceColor, modifier: Modifier = Modifier) {
  val isWhite = color == PieceColor.WHITE
  Surface(
    color = if (isWhite) Color.White else MidnightBlue,
    shape = RoundedCornerShape(50),
    border = androidx.compose.foundation.BorderStroke(1.dp, SkyBlue.copy(alpha = 0.5f)),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
      Box(
        modifier =
          Modifier.size(8.dp)
            .clip(CircleShape)
            .background(if (isWhite) Color(0xFFE2E8F0) else Color(0xFF0F172A))
            .border(1.dp, CobaltBlue, CircleShape)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "Joga de ${color.portugueseName}",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = if (isWhite) MidnightBlue else Color.White,
      )
    }
  }
}

@Composable
fun BlueProgressBar(
  progress: Float,
  modifier: Modifier = Modifier,
  trackColor: Color = IceBlueTint,
  brush: Brush = AppGradients.AccentAzure,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = progress.coerceIn(0f, 1f),
      animationSpec = tween(durationMillis = 500),
      label = "progress_bar",
    )
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(10.dp)
        .clip(RoundedCornerShape(50))
        .background(trackColor)
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth(animatedProgress)
          .height(10.dp)
          .clip(RoundedCornerShape(50))
          .background(brush)
    )
  }
}

@Composable
fun RankChip(rank: UserRank, modifier: Modifier = Modifier) {
  val icon =
    when (rank) {
      UserRank.INICIANTE -> Icons.Rounded.Shield
      UserRank.INTERMEDIARIO -> Icons.Rounded.MilitaryTech
      UserRank.AVANCADO -> Icons.Rounded.AutoAwesome
    }
  Surface(
    color = Color.White.copy(alpha = 0.16f),
    shape = RoundedCornerShape(50),
    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = "Ícone do rank ${rank.title}",
        tint = SkyBlue,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = rank.title,
        style = MaterialTheme.typography.labelLarge,
        color = Color.White,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun GradientSectionCard(
  modifier: Modifier = Modifier,
  brush: Brush = AppGradients.DeepToSkyHero,
  content: @Composable () -> Unit,
) {
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(brush)
        .border(
          width = 1.dp,
          color = BrightAzure.copy(alpha = 0.35f),
          shape = RoundedCornerShape(24.dp),
        )
        .padding(20.dp)
  ) {
    content()
  }
}

@Composable
fun BlueHeaderBanner(
  title: String,
  subtitle: String,
  trailingContent: @Composable (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        .background(AppGradients.DeepToSkyHero)
        .statusBarsPadding()
        .padding(horizontal = 20.dp, vertical = 18.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = IceBlueTint.copy(alpha = 0.9f),
        )
      }
      if (trailingContent != null) {
        Spacer(modifier = Modifier.width(12.dp))
        trailingContent()
      }
    }
  }
}

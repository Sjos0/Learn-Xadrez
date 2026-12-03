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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sjos.learnxadrez.R
import com.sjos.learnxadrez.domain.model.TheoryMoveStep
import com.sjos.learnxadrez.ui.components.AppIcons
import com.sjos.learnxadrez.ui.components.DifficultyBadge
import com.sjos.learnxadrez.ui.components.InteractiveChessBoard
import com.sjos.learnxadrez.ui.components.PlayerColorBadge
import com.sjos.learnxadrez.ui.components.PositionAnalysisCard
import com.sjos.learnxadrez.ui.theme.AppGradients
import com.sjos.learnxadrez.ui.theme.CobaltBlue
import com.sjos.learnxadrez.ui.theme.EmeraldSuccess
import com.sjos.learnxadrez.ui.theme.EmeraldSurface
import com.sjos.learnxadrez.ui.theme.IceBlueTint
import com.sjos.learnxadrez.ui.theme.MidnightBlue
import com.sjos.learnxadrez.ui.theme.OceanBlue
import com.sjos.learnxadrez.ui.theme.SoftBlueBorder
import com.sjos.learnxadrez.ui.viewmodel.OpeningDetailUiState
import com.sjos.learnxadrez.ui.viewmodel.PositionAnalysisUiState
import com.sjos.learnxadrez.ui.viewmodel.TheoryLineMode

@Composable
fun OpeningDetailScreen(
  uiState: OpeningDetailUiState,
  onBack: () -> Unit,
  onSelectLineMode: (TheoryLineMode) -> Unit,
  onStepTo: (Int) -> Unit,
  onStepForward: () -> Unit,
  onStepBackward: () -> Unit,
  onBoardMove: (com.sjos.learnxadrez.domain.model.Square, com.sjos.learnxadrez.domain.model.Square) -> Unit,
  onMarkTheoryCompleted: () -> Unit,
  onStartFlashCards: () -> Unit,
  onDismissToast: () -> Unit,
  onAnalyzePosition: () -> Unit = {},
  onCancelAnalysis: () -> Unit = {},
) {
  DisposableEffect(Unit) {
    onDispose { onCancelAnalysis() }
  }

  val openingWithProgress = uiState.openingWithProgress
  val opening = openingWithProgress?.opening
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.showTheoryCompletedToast) {
    if (uiState.showTheoryCompletedToast) {
      snackbarHostState.showSnackbar("Teoria concluída! Continue nos Flash Cards.")
      onDismissToast()
    }
  }

  Scaffold(
    snackbarHost = { SnackbarHost(snackbarHostState) },
    containerColor = Color.Transparent,
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(AppGradients.SoftIceWash)
          .padding(bottom = innerPadding.calculateBottomPadding()),
      contentAlignment = Alignment.TopCenter,
    ) {
      if (opening == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text("Carregando abertura...", style = MaterialTheme.typography.bodyLarge)
        }
        return@Box
      }

      val activeSteps: List<TheoryMoveStep> =
        if (uiState.lineMode == TheoryLineMode.MAIN_LINE) opening.mainLineSteps
        else opening.checkmateLineSteps

      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 620.dp)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
      ) {
        // Top Blue Gradient Header
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
              .background(AppGradients.DeepToSkyHero)
              .statusBarsPadding()
              .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("detail_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Voltar",
                tint = Color.White,
              )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = opening.name,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Código ECO ${opening.ecoCode} • ${opening.flashCards.size} Flash Cards",
                style = MaterialTheme.typography.labelSmall,
                color = IceBlueTint,
              )
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            DifficultyBadge(difficulty = opening.difficulty)
            PlayerColorBadge(color = opening.playerColor)
          }
          Spacer(modifier = Modifier.height(6.dp))
        }

        Column(
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Mode Toggle: Linha Principal vs Ataque & Xeque-Mate
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TheoryLineMode.entries.forEach { mode ->
              val selected = uiState.lineMode == mode
              Surface(
                color = if (selected) OceanBlue else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border =
                  BorderStroke(
                    width = 1.dp,
                    color = if (selected) OceanBlue else SoftBlueBorder,
                  ),
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectLineMode(mode) }
                    .testTag("mode_tab_${mode.name}"),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                ) {
                  Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else MidnightBlue,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }

          // Interactive Chessboard
          val analysisArrow =
            (uiState.analysisState as? PositionAnalysisUiState.Success)?.bestMoveArrow
          val detailArrows =
            remember(uiState.nextMoveArrow, analysisArrow) {
              val next = uiState.nextMoveArrow
              if (
                analysisArrow != null &&
                  next != null &&
                  (analysisArrow.from != next.from || analysisArrow.to != next.to)
              ) {
                listOf(next, analysisArrow)
              } else {
                listOfNotNull(next ?: analysisArrow)
              }
            }
          InteractiveChessBoard(
            boardState = uiState.boardState,
            isFlipped = uiState.isFlipped,
            isInteractive = uiState.nextMoveArrow != null,
            arrows = detailArrows,
            showLegalMoveDots = true,
            onMoveAttempt = onBoardMove,
            modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally),
          )

          // Move Notation Chips
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
          ) {
            item {
              MoveStepChip(
                label = "Início",
                selected = uiState.currentStepIndex == 0,
                onClick = { onStepTo(0) },
              )
            }
            itemsIndexed(activeSteps) { index, step ->
              MoveStepChip(
                label = "${step.moveNumberLabel}${step.san}",
                selected = uiState.currentStepIndex == index + 1,
                onClick = { onStepTo(index + 1) },
              )
            }
          }

          // Step Controls
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            StepControlButton(
              icon = AppIcons.FirstPage,
              description = "Voltar ao início",
              enabled = uiState.currentStepIndex > 0,
              onClick = { onStepTo(0) },
              tag = "step_first_btn",
            )
            StepControlButton(
              icon = AppIcons.KeyboardArrowLeft,
              description = "Lance anterior",
              enabled = uiState.currentStepIndex > 0,
              onClick = onStepBackward,
              tag = "step_prev_btn",
            )
            Text(
              text = "Lance ${uiState.currentStepIndex}/${uiState.totalSteps}",
              style = MaterialTheme.typography.labelLarge,
              color = MidnightBlue,
              fontWeight = FontWeight.Bold,
            )
            StepControlButton(
              icon = AppIcons.KeyboardArrowRight,
              description = "Próximo lance",
              enabled = uiState.currentStepIndex < uiState.totalSteps,
              onClick = onStepForward,
              tag = "step_next_btn",
            )
            StepControlButton(
              icon = AppIcons.LastPage,
              description = "Último lance",
              enabled = uiState.currentStepIndex < uiState.totalSteps,
              onClick = { onStepTo(uiState.totalSteps) },
              tag = "step_last_btn",
            )
          }

          // Stockfish Offline Position Analysis Trigger & Result
          OutlinedButton(
            onClick = {
              if (uiState.analysisState is PositionAnalysisUiState.Loading) {
                onCancelAnalysis()
              } else {
                onAnalyzePosition()
              }
            },
            border = BorderStroke(1.dp, OceanBlue.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth().height(48.dp).testTag("detail_analyze_button"),
          ) {
            Icon(
              imageVector = AppIcons.Psychology,
              contentDescription = null,
              tint = OceanBlue,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.btn_analyze_position),
              color = OceanBlue,
              fontWeight = FontWeight.Bold,
            )
          }

          PositionAnalysisCard(
            state = uiState.analysisState,
            onCancel = onCancelAnalysis,
          )

          // Active Move Explanation Card
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, SoftBlueBorder),
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text =
                  if (uiState.currentStepIndex == 0) "Dica interativa"
                  else {
                    val step = activeSteps[uiState.currentStepIndex - 1]
                    "Lance ${step.moveNumberLabel}${step.san}"
                  },
                style = MaterialTheme.typography.labelLarge,
                color = OceanBlue,
                fontWeight = FontWeight.Bold,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = uiState.activeExplanation,
                style = MaterialTheme.typography.bodyLarge,
                color = MidnightBlue,
              )
            }
          }

          // Theoretical Overview Sections
          TheoryInfoCard(
            title = "Resumo Teórico",
            icon = AppIcons.MenuBook,
            body = opening.theoreticalSummary,
          )
          TheoryInfoCard(
            title = "Objetivo da Abertura",
            icon = AppIcons.Flag,
            body = opening.mainGoal,
          )
          TheoryInfoCard(
            title = "Como Levar até o Xeque-Mate",
            icon = AppIcons.AutoAwesome,
            body = opening.checkmatePathSummary,
          )

          // Action Buttons
          val theoryCompleted = openingWithProgress.progress.theoryCompleted
          if (!theoryCompleted) {
            OutlinedButton(
              onClick = onMarkTheoryCompleted,
              border = BorderStroke(1.5.dp, OceanBlue),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("complete_theory_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = OceanBlue,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Marcar Teoria como Concluída (+20 pts)",
                fontWeight = FontWeight.Bold,
              )
            }
          } else {
            Surface(
              color = EmeraldSurface,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = EmeraldSuccess,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Teoria concluída!",
                  style = MaterialTheme.typography.labelLarge,
                  color = EmeraldSuccess,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          Button(
            onClick = onStartFlashCards,
            colors = ButtonDefaults.buttonColors(containerColor = CobaltBlue),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("detail_start_flashcards_btn"),
          ) {
            Icon(AppIcons.Style, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Praticar Flash Cards (${opening.flashCards.size})",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

@Composable
private fun MoveStepChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    color = if (selected) CobaltBlue else MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, if (selected) CobaltBlue else SoftBlueBorder),
    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) Color.White else MidnightBlue,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
    )
  }
}

@Composable
private fun StepControlButton(
  icon: ImageVector,
  description: String,
  enabled: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  Surface(
    color = if (enabled) IceBlueTint else Color(0xFFEFF4FC),
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier.testTag(tag),
  ) {
    IconButton(
      onClick = onClick,
      enabled = enabled,
      modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = description,
        tint = if (enabled) CobaltBlue else Color(0xFFA2B5D4),
      )
    }
  }
}

@Composable
private fun TheoryInfoCard(
  title: String,
  icon: ImageVector,
  body: String,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, SoftBlueBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = OceanBlue,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MidnightBlue,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

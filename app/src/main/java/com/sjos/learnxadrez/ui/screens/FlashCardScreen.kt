package com.sjos.learnxadrez.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sjos.learnxadrez.R
import com.sjos.learnxadrez.domain.model.Square
import com.sjos.learnxadrez.ui.components.AppIcons
import com.sjos.learnxadrez.ui.components.BlueProgressBar
import com.sjos.learnxadrez.ui.components.GradientSectionCard
import com.sjos.learnxadrez.ui.components.InteractiveChessBoard
import com.sjos.learnxadrez.ui.components.PositionAnalysisCard
import com.sjos.learnxadrez.ui.theme.AppGradients
import com.sjos.learnxadrez.ui.theme.CobaltBlue
import com.sjos.learnxadrez.ui.theme.CoralError
import com.sjos.learnxadrez.ui.theme.CoralSurface
import com.sjos.learnxadrez.ui.theme.DeepRoyalNavy
import com.sjos.learnxadrez.ui.theme.EmeraldSuccess
import com.sjos.learnxadrez.ui.theme.EmeraldSurface
import com.sjos.learnxadrez.ui.theme.IceBlueTint
import com.sjos.learnxadrez.ui.theme.MidnightBlue
import com.sjos.learnxadrez.ui.theme.OceanBlue
import com.sjos.learnxadrez.ui.theme.SkyBlue
import com.sjos.learnxadrez.ui.theme.SoftBlueBorder
import com.sjos.learnxadrez.ui.viewmodel.FlashCardSessionUiState
import com.sjos.learnxadrez.ui.viewmodel.PositionAnalysisUiState

@Composable
fun FlashCardScreen(
  uiState: FlashCardSessionUiState,
  onBack: () -> Unit,
  onMoveAttempt: (Square, Square) -> Unit,
  onNextCard: () -> Unit,
  onRestart: () -> Unit,
  onAnalyzeWrongCard: () -> Unit = {},
  onCancelAnalysis: () -> Unit = {},
) {
  DisposableEffect(Unit) {
    onDispose { onCancelAnalysis() }
  }
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(AppGradients.SoftIceWash)
        .navigationBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 620.dp)
          .verticalScroll(rememberScrollState())
    ) {
      // Top Bar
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
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(
              onClick = onBack,
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("flashcard_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Voltar",
                tint = Color.White,
              )
            }
            Column {
              Text(
                text = uiState.opening?.name ?: "Flash Cards",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
              if (uiState.cards.isNotEmpty() && !uiState.isSessionFinished) {
                Text(
                  text = "Card ${uiState.currentCardIndex + 1} de ${uiState.cards.size}",
                  style = MaterialTheme.typography.labelSmall,
                  color = IceBlueTint,
                )
              }
            }
          }

          Surface(
            color = Color.White.copy(alpha = 0.16f),
            shape = RoundedCornerShape(50),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
              Icon(
                imageVector = AppIcons.Bolt,
                contentDescription = "Pontos da sessão",
                tint = SkyBlue,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "+${uiState.sessionPointsEarned} pts",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        if (uiState.cards.isNotEmpty() && !uiState.isSessionFinished) {
          Spacer(modifier = Modifier.height(10.dp))
          val progress = (uiState.currentCardIndex + 1).toFloat() / uiState.cards.size
          Box(modifier = Modifier.padding(horizontal = 10.dp)) {
            BlueProgressBar(
              progress = progress,
              trackColor = Color.White.copy(alpha = 0.22f),
            )
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
      }

      if (uiState.isSessionFinished) {
        FlashCardSessionSummary(
          openingName = uiState.opening?.name ?: "",
          totalCards = uiState.cards.size,
          correctCount = uiState.sessionCorrectCount,
          pointsEarned = uiState.sessionPointsEarned,
          onRestart = onRestart,
          onBack = onBack,
        )
      } else {
        val card = uiState.currentCard
        if (card != null) {
          Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // Prompt Card
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, SoftBlueBorder),
              tonalElevation = 2.dp,
              modifier = Modifier.fillMaxWidth().testTag("flashcard_prompt_card"),
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "Sua vez (${card.sideToMove.portugueseName})",
                    style = MaterialTheme.typography.labelLarge,
                    color = OceanBlue,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "Vale ${card.points} pts",
                    style = MaterialTheme.typography.labelSmall,
                    color = CobaltBlue,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = card.prompt,
                  style = MaterialTheme.typography.titleMedium,
                  color = MidnightBlue,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }

            // Interactive Board
            InteractiveChessBoard(
              boardState = uiState.boardState,
              isFlipped = uiState.isFlipped,
              isInteractive = uiState.validationResult == null,
              arrows = uiState.arrows,
              feedbackSquare = uiState.feedbackSquare,
              isFeedbackCorrect = uiState.validationResult?.isCorrect,
              showLegalMoveDots = true,
              onMoveAttempt = onMoveAttempt,
              modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally),
            )

            // Input mode hint before answering
            if (uiState.validationResult == null) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = AppIcons.TouchApp,
                  contentDescription = null,
                  tint = OceanBlue,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Arraste a peça ou toque na origem e no destino",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            // Immediate Feedback Banner
            val result = uiState.validationResult
            AnimatedVisibility(
              visible = result != null,
              enter =
                fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                  slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                  ),
            ) {
              if (result != null) {
                val bg = if (result.isCorrect) EmeraldSurface else CoralSurface
                val accent = if (result.isCorrect) EmeraldSuccess else CoralError
                Surface(
                  color = bg,
                  shape = RoundedCornerShape(20.dp),
                  border = BorderStroke(1.5.dp, accent.copy(alpha = 0.5f)),
                  modifier = Modifier.fillMaxWidth().testTag("flashcard_feedback_card"),
                ) {
                  Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                          imageVector =
                            if (result.isCorrect) Icons.Rounded.CheckCircle
                            else AppIcons.Cancel,
                          contentDescription = null,
                          tint = accent,
                          modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                          text =
                            if (result.isCorrect) "Lance Correto! (${result.expectedSan})"
                            else "Quase! O lance era ${result.expectedSan}",
                          style = MaterialTheme.typography.titleMedium,
                          color = accent,
                          fontWeight = FontWeight.Bold,
                        )
                      }
                      if (result.isCorrect) {
                        Surface(
                          color = EmeraldSuccess,
                          shape = RoundedCornerShape(50),
                        ) {
                          Text(
                            text = "+${uiState.lastEarnedPoints} pts",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                          )
                        }
                      }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                      text = result.explanation,
                      style = MaterialTheme.typography.bodyMedium,
                      color = DeepRoyalNavy,
                    )

                    if (!result.isCorrect) {
                      Spacer(modifier = Modifier.height(10.dp))
                      OutlinedButton(
                        onClick = {
                          if (uiState.analysisState is PositionAnalysisUiState.Loading) {
                            onCancelAnalysis()
                          } else {
                            onAnalyzeWrongCard()
                          }
                        },
                        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier =
                          Modifier.fillMaxWidth()
                            .height(48.dp)
                            .testTag("flashcard_analyze_button"),
                      ) {
                        Icon(
                          imageVector = AppIcons.Psychology,
                          contentDescription = null,
                          tint = CoralError,
                          modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                          text = stringResource(R.string.btn_view_evaluation),
                          color = CoralError,
                          fontWeight = FontWeight.Bold,
                        )
                      }
                      if (uiState.analysisState !is PositionAnalysisUiState.Idle) {
                        Spacer(modifier = Modifier.height(8.dp))
                        PositionAnalysisCard(
                          state = uiState.analysisState,
                          onCancel = onCancelAnalysis,
                          cardTag = "flashcard_analysis_card",
                          cancelTag = "flashcard_cancel_analysis_button",
                        )
                      }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val isLast = uiState.currentCardIndex == uiState.cards.lastIndex
                    Button(
                      onClick = onNextCard,
                      colors = ButtonDefaults.buttonColors(containerColor = accent),
                      shape = RoundedCornerShape(14.dp),
                      modifier =
                        Modifier.fillMaxWidth().height(50.dp).testTag("flashcard_next_button"),
                    ) {
                      Text(
                        text = if (isLast) "Ver Resultado" else "Próximo Card",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FlashCardSessionSummary(
  openingName: String,
  totalCards: Int,
  correctCount: Int,
  pointsEarned: Int,
  onRestart: () -> Unit,
  onBack: () -> Unit,
) {
  val accuracy = if (totalCards == 0) 0 else (correctCount * 100) / totalCards

  Column(
    modifier = Modifier.fillMaxWidth().padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    Spacer(modifier = Modifier.height(8.dp))

    GradientSectionCard(brush = AppGradients.DeepToSkyHero) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier =
            Modifier.size(72.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = AppIcons.EmojiEvents,
            contentDescription = "Sessão concluída",
            tint = SkyBlue,
            modifier = Modifier.size(40.dp),
          )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = "Treino Concluído!",
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = openingName,
          style = MaterialTheme.typography.bodyLarge,
          color = IceBlueTint,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          SummaryMetric(label = "Acertos", value = "$correctCount/$totalCards")
          SummaryMetric(label = "Precisão", value = "$accuracy%")
          SummaryMetric(label = "Pontos", value = "+$pointsEarned")
        }
      }
    }

    Button(
      onClick = onRestart,
      colors = ButtonDefaults.buttonColors(containerColor = CobaltBlue),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().height(54.dp).testTag("flashcard_restart_button"),
    ) {
      Icon(Icons.Rounded.Refresh, contentDescription = null)
      Spacer(modifier = Modifier.width(8.dp))
      Text("Refazer Flash Cards", fontWeight = FontWeight.Bold)
    }

    OutlinedButton(
      onClick = onBack,
      border = BorderStroke(1.5.dp, OceanBlue),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("flashcard_finish_back_button"),
    ) {
      Text("Voltar", fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun SummaryMetric(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.headlineSmall,
      color = Color.White,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = IceBlueTint,
    )
  }
}

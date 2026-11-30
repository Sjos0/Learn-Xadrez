package com.sjos.learnxadrez.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.domain.chess.ChessEngine
import com.sjos.learnxadrez.domain.model.ArrowStyle
import com.sjos.learnxadrez.domain.model.BoardArrow
import com.sjos.learnxadrez.domain.model.ChessBoardState
import com.sjos.learnxadrez.domain.model.OpeningWithProgress
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.Square
import com.sjos.learnxadrez.domain.model.TheoryMoveStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TheoryLineMode(val label: String) {
  MAIN_LINE("Linha Principal"),
  CHECKMATE_LINE("Ataque & Xeque-Mate"),
}

data class OpeningDetailUiState(
  val openingWithProgress: OpeningWithProgress? = null,
  val lineMode: TheoryLineMode = TheoryLineMode.MAIN_LINE,
  val currentStepIndex: Int = 0, // 0 = starting position, 1..N = after step N
  val boardState: ChessBoardState = ChessEngine.parseFen(ChessEngine.STARTING_FEN),
  val nextMoveArrow: BoardArrow? = null,
  val activeExplanation: String = "",
  val totalSteps: Int = 0,
  val isFlipped: Boolean = false,
  val showTheoryCompletedToast: Boolean = false,
)

class OpeningDetailViewModel(
  private val openingId: String,
  private val repository: ChessStudyRepository,
) : ViewModel() {

  private val lineModeFlow = MutableStateFlow(TheoryLineMode.MAIN_LINE)
  private val stepIndexFlow = MutableStateFlow(0)
  private val toastFlow = MutableStateFlow(false)

  init {
    viewModelScope.launch { repository.markOpeningStudied(openingId, markTheoryCompleted = false) }
  }

  val uiState: StateFlow<OpeningDetailUiState> =
    combine(
        repository.observeOpeningWithProgress(openingId),
        lineModeFlow,
        stepIndexFlow,
        toastFlow,
      ) { openingWithProgress, mode, stepIndex, showToast ->
        val opening = openingWithProgress?.opening
        if (opening == null) {
          OpeningDetailUiState()
        } else {
          val steps: List<TheoryMoveStep> =
            if (mode == TheoryLineMode.MAIN_LINE) opening.mainLineSteps
            else opening.checkmateLineSteps
          val safeIndex = stepIndex.coerceIn(0, steps.size)
          val currentStep = if (safeIndex > 0) steps[safeIndex - 1] else null
          val nextStep = if (safeIndex < steps.size) steps[safeIndex] else null

          val boardState =
            if (currentStep == null) {
              ChessEngine.parseFen(opening.startingFen)
            } else {
              ChessEngine.parseFen(
                fen = currentStep.fenAfter,
                lastMoveFrom = currentStep.from,
                lastMoveTo = currentStep.to,
              )
            }

          val arrow = nextStep?.let { BoardArrow(it.from, it.to, ArrowStyle.HINT) }
          val explanation =
            currentStep?.explanation
              ?: if (mode == TheoryLineMode.MAIN_LINE) {
                "Posição inicial. Siga a seta dourada ou avance os lances para estudar a ${opening.name}."
              } else {
                "Explore como as ideias desta abertura conduzem a um ataque decisivo ou xeque-mate."
              }

          OpeningDetailUiState(
            openingWithProgress = openingWithProgress,
            lineMode = mode,
            currentStepIndex = safeIndex,
            boardState = boardState,
            nextMoveArrow = arrow,
            activeExplanation = explanation,
            totalSteps = steps.size,
            isFlipped = opening.playerColor == PieceColor.BLACK,
            showTheoryCompletedToast = showToast,
          )
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OpeningDetailUiState(),
      )

  fun setLineMode(mode: TheoryLineMode) {
    lineModeFlow.value = mode
    stepIndexFlow.value = 0
  }

  fun goToStep(index: Int) {
    val maxSteps = uiState.value.totalSteps
    val clamped = index.coerceIn(0, maxSteps)
    stepIndexFlow.value = clamped
    if (clamped == maxSteps && maxSteps > 0) {
      markTheoryCompleted()
    }
  }

  fun stepForward() = goToStep(stepIndexFlow.value + 1)

  fun stepBackward() = goToStep(stepIndexFlow.value - 1)

  fun tryBoardMove(from: Square, to: Square) {
    val state = uiState.value
    val opening = state.openingWithProgress?.opening ?: return
    val steps =
      if (state.lineMode == TheoryLineMode.MAIN_LINE) opening.mainLineSteps
      else opening.checkmateLineSteps
    val nextStep = steps.getOrNull(state.currentStepIndex) ?: return
    if (nextStep.from == from && nextStep.to == to) {
      stepForward()
    }
  }

  fun markTheoryCompleted() {
    viewModelScope.launch {
      repository.markOpeningStudied(openingId, markTheoryCompleted = true)
      toastFlow.value = true
    }
  }

  fun dismissToast() {
    toastFlow.value = false
  }
}

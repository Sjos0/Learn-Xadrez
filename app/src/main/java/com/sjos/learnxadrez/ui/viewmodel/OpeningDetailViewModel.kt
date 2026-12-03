package com.sjos.learnxadrez.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.data.local.LearnXadrezDatabase
import com.sjos.learnxadrez.domain.chess.ChessEngine
import com.sjos.learnxadrez.domain.model.ArrowStyle
import com.sjos.learnxadrez.domain.model.BoardArrow
import com.sjos.learnxadrez.domain.model.ChessBoardState
import com.sjos.learnxadrez.domain.model.OpeningWithProgress
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.Square
import com.sjos.learnxadrez.domain.model.TheoryMoveStep
import com.sjos.learnxadrez.domain.usecase.AnalyzePositionUseCase
import com.sjos.learnxadrez.domain.usecase.EvaluationFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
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
  val analysisState: PositionAnalysisUiState = PositionAnalysisUiState.Idle,
)

class OpeningDetailViewModel(
  private val openingId: String,
  private val repository: ChessStudyRepository,
  private val analyzePositionUseCase: AnalyzePositionUseCase =
    AnalyzePositionUseCase(LearnXadrezDatabase.getPositionAnalyzer()),
) : ViewModel() {

  private val lineModeFlow = MutableStateFlow(TheoryLineMode.MAIN_LINE)
  private val stepIndexFlow = MutableStateFlow(0)
  private val toastFlow = MutableStateFlow(false)
  private val analysisStateFlow =
    MutableStateFlow<PositionAnalysisUiState>(PositionAnalysisUiState.Idle)
  private var analysisJob: Job? = null

  init {
    viewModelScope.launch { repository.markOpeningStudied(openingId, markTheoryCompleted = false) }
  }

  val uiState: StateFlow<OpeningDetailUiState> =
    combine(
        repository.observeOpeningWithProgress(openingId),
        lineModeFlow,
        stepIndexFlow,
        toastFlow,
        analysisStateFlow,
      ) { openingWithProgress, mode, stepIndex, showToast, analysisState ->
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
            analysisState = analysisState,
          )
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OpeningDetailUiState(),
      )

  fun setLineMode(mode: TheoryLineMode) {
    cancelAnalysis()
    lineModeFlow.value = mode
    stepIndexFlow.value = 0
  }

  fun goToStep(index: Int) {
    cancelAnalysis()
    val maxSteps =
      uiState.value.totalSteps.takeIf { it > 0 }
        ?: repository.getOpening(openingId)?.let { opening ->
          if (lineModeFlow.value == TheoryLineMode.MAIN_LINE) opening.mainLineSteps.size
          else opening.checkmateLineSteps.size
        }
        ?: 0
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

  fun analyzeCurrentPosition() {
    val opening =
      uiState.value.openingWithProgress?.opening ?: repository.getOpening(openingId) ?: return
    val mode = lineModeFlow.value
    val steps =
      if (mode == TheoryLineMode.MAIN_LINE) opening.mainLineSteps
      else opening.checkmateLineSteps
    val safeIndex = stepIndexFlow.value.coerceIn(0, steps.size)
    val currentStep = if (safeIndex > 0) steps[safeIndex - 1] else null
    val fen = currentStep?.fenAfter ?: opening.startingFen
    val boardState = ChessEngine.parseFen(fen)

    analysisJob?.cancel()
    analyzePositionUseCase.cancel()
    analysisStateFlow.value = PositionAnalysisUiState.Loading

    analysisJob =
      viewModelScope.launch {
        try {
          val result = analyzePositionUseCase(fen)
          result.fold(
            onSuccess = { analysis ->
              val evalLabel = EvaluationFormatter.formatEvaluationPt(analysis.evaluation)
              val badge = EvaluationFormatter.formatScoreBadge(analysis.evaluation)
              val moveLabel =
                analysis.bestMove?.let { EvaluationFormatter.formatBestMovePt(it, boardState) }
              val arrow =
                analysis.bestMove?.let { BoardArrow(it.from, it.to, ArrowStyle.ANALYSIS) }
              analysisStateFlow.value =
                PositionAnalysisUiState.Success(
                  evaluationLabel = evalLabel,
                  scoreBadge = badge,
                  bestMoveLabel = moveLabel,
                  bestMoveArrow = arrow,
                  depth = analysis.depth,
                )
            },
            onFailure = { error ->
              analysisStateFlow.value =
                PositionAnalysisUiState.Error(
                  error.message ?: "Não foi possível analisar esta posição."
                )
            },
          )
        } catch (ce: CancellationException) {
          throw ce
        }
      }
  }

  fun cancelAnalysis() {
    analysisJob?.cancel()
    analysisJob = null
    analyzePositionUseCase.cancel()
    analysisStateFlow.value = PositionAnalysisUiState.Idle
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

  override fun onCleared() {
    super.onCleared()
    analysisJob?.cancel()
    analyzePositionUseCase.release()
  }
}

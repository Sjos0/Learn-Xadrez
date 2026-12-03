package com.sjos.learnxadrez.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.data.local.LearnXadrezDatabase
import com.sjos.learnxadrez.domain.chess.ChessEngine
import com.sjos.learnxadrez.domain.model.ArrowStyle
import com.sjos.learnxadrez.domain.model.BoardArrow
import com.sjos.learnxadrez.domain.model.ChessBoardState
import com.sjos.learnxadrez.domain.model.FlashCard
import com.sjos.learnxadrez.domain.model.Opening
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.Square
import com.sjos.learnxadrez.domain.usecase.AnalyzePositionUseCase
import com.sjos.learnxadrez.domain.usecase.EvaluationFormatter
import com.sjos.learnxadrez.domain.usecase.FlashCardValidationResult
import com.sjos.learnxadrez.domain.usecase.ValidateFlashCardMoveUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FlashCardSessionUiState(
  val opening: Opening? = null,
  val cards: List<FlashCard> = emptyList(),
  val currentCardIndex: Int = 0,
  val boardState: ChessBoardState = ChessEngine.parseFen(ChessEngine.STARTING_FEN),
  val validationResult: FlashCardValidationResult? = null,
  val lastEarnedPoints: Int = 0,
  val arrows: List<BoardArrow> = emptyList(),
  val feedbackSquare: Square? = null,
  val sessionPointsEarned: Int = 0,
  val sessionCorrectCount: Int = 0,
  val isSessionFinished: Boolean = false,
  val analysisState: PositionAnalysisUiState = PositionAnalysisUiState.Idle,
) {
  val currentCard: FlashCard?
    get() = cards.getOrNull(currentCardIndex)

  val isFlipped: Boolean
    get() = currentCard?.sideToMove == PieceColor.BLACK
}

class FlashCardViewModel(
  private val openingId: String,
  private val repository: ChessStudyRepository,
  private val validateMoveUseCase: ValidateFlashCardMoveUseCase = ValidateFlashCardMoveUseCase(),
  private val analyzePositionUseCase: AnalyzePositionUseCase =
    AnalyzePositionUseCase(LearnXadrezDatabase.getPositionAnalyzer()),
) : ViewModel() {

  private val _uiState = MutableStateFlow(FlashCardSessionUiState())
  val uiState: StateFlow<FlashCardSessionUiState> = _uiState.asStateFlow()
  private var analysisJob: Job? = null

  init {
    loadOpening()
  }

  private fun loadOpening() {
    cancelAnalysis()
    val opening = repository.getOpening(openingId) ?: return
    val cards = opening.flashCards
    val firstCard = cards.firstOrNull()
    _uiState.value =
      FlashCardSessionUiState(
        opening = opening,
        cards = cards,
        currentCardIndex = 0,
        boardState = firstCard?.toBoardState() ?: ChessEngine.parseFen(ChessEngine.STARTING_FEN),
      )
  }

  fun onMoveAttempt(from: Square, to: Square) {
    val state = _uiState.value
    val card = state.currentCard ?: return
    if (state.validationResult != null || state.isSessionFinished) return

    // Only react to valid piece moves (prevents accidental misclicks on empty squares)
    if (!ChessEngine.isPseudoLegalMove(state.boardState, from, to)) return

    val result = validateMoveUseCase(card = card, from = from, to = to)
    val updatedBoard =
      if (result.isCorrect) {
        ChessEngine.applyMove(state.boardState, from, to)
      } else {
        state.boardState
      }

    val arrows =
      if (result.isCorrect) {
        listOf(BoardArrow(card.expectedFrom, card.expectedTo, ArrowStyle.CORRECT))
      } else {
        listOf(BoardArrow(card.expectedFrom, card.expectedTo, ArrowStyle.CORRECTION))
      }

    _uiState.update {
      it.copy(
        boardState = updatedBoard,
        validationResult = result,
        arrows = arrows,
        feedbackSquare = if (result.isCorrect) to else card.expectedTo,
        sessionCorrectCount = it.sessionCorrectCount + if (result.isCorrect) 1 else 0,
        analysisState = PositionAnalysisUiState.Idle,
      )
    }

    viewModelScope.launch {
      val actualPoints =
        repository.recordFlashCardAttempt(
          openingId = card.openingId,
          cardId = card.id,
          isCorrect = result.isCorrect,
          playedMove = result.playedMoveNotation,
          cardPoints = card.points,
        )
      _uiState.update {
        it.copy(
          lastEarnedPoints = actualPoints,
          sessionPointsEarned = it.sessionPointsEarned + actualPoints,
        )
      }
    }
  }

  fun analyzeWrongCardPosition() {
    val state = _uiState.value
    val card = state.currentCard ?: return
    val validation = state.validationResult ?: return
    if (validation.isCorrect) return

    analysisJob?.cancel()
    analyzePositionUseCase.cancel()
    val boardState = card.toBoardState()
    _uiState.update { it.copy(analysisState = PositionAnalysisUiState.Loading) }

    analysisJob =
      viewModelScope.launch {
        try {
          val result = analyzePositionUseCase(card.fen)
          result.fold(
            onSuccess = { analysis ->
              val evalLabel = EvaluationFormatter.formatEvaluationPt(analysis.evaluation)
              val badge = EvaluationFormatter.formatScoreBadge(analysis.evaluation)
              val moveLabel =
                analysis.bestMove?.let { EvaluationFormatter.formatBestMovePt(it, boardState) }
              _uiState.update {
                it.copy(
                  analysisState =
                    PositionAnalysisUiState.Success(
                      evaluationLabel = evalLabel,
                      scoreBadge = badge,
                      bestMoveLabel = moveLabel,
                      bestMoveArrow = null,
                      depth = analysis.depth,
                    )
                )
              }
            },
            onFailure = { error ->
              _uiState.update {
                it.copy(
                  analysisState =
                    PositionAnalysisUiState.Error(
                      error.message ?: "Não foi possível avaliar esta posição."
                    )
                )
              }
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
    _uiState.update { it.copy(analysisState = PositionAnalysisUiState.Idle) }
  }

  fun nextCard() {
    cancelAnalysis()
    val state = _uiState.value
    val nextIndex = state.currentCardIndex + 1
    if (nextIndex >= state.cards.size) {
      _uiState.update { it.copy(isSessionFinished = true) }
    } else {
      val nextCard = state.cards[nextIndex]
      _uiState.update {
        it.copy(
          currentCardIndex = nextIndex,
          boardState = nextCard.toBoardState(),
          validationResult = null,
          lastEarnedPoints = 0,
          arrows = emptyList(),
          feedbackSquare = null,
          analysisState = PositionAnalysisUiState.Idle,
        )
      }
    }
  }

  fun restartSession() {
    loadOpening()
  }

  private fun FlashCard.toBoardState(): ChessBoardState {
    return ChessEngine.parseFen(
      fen = fen,
      lastMoveFrom = previousMoveFrom,
      lastMoveTo = previousMoveTo,
    )
  }

  override fun onCleared() {
    super.onCleared()
    analysisJob?.cancel()
    analyzePositionUseCase.release()
  }
}

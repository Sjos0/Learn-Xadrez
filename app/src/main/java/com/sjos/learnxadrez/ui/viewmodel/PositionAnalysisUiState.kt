package com.sjos.learnxadrez.ui.viewmodel

import com.sjos.learnxadrez.domain.model.BoardArrow

sealed interface PositionAnalysisUiState {
  data object Idle : PositionAnalysisUiState

  data object Loading : PositionAnalysisUiState

  data class Success(
    val evaluationLabel: String,
    val scoreBadge: String,
    val bestMoveLabel: String?,
    val bestMoveArrow: BoardArrow?,
    val depth: Int,
  ) : PositionAnalysisUiState

  data class Error(val message: String) : PositionAnalysisUiState
}

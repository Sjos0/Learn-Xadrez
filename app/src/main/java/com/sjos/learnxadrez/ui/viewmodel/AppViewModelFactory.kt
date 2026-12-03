package com.sjos.learnxadrez.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.data.local.LearnXadrezDatabase
import com.sjos.learnxadrez.domain.engine.ChessPositionAnalyzer
import com.sjos.learnxadrez.domain.usecase.AnalyzePositionUseCase

class AppViewModelFactory(
  private val repository: ChessStudyRepository,
  private val openingId: String? = null,
  private val positionAnalyzer: ChessPositionAnalyzer = LearnXadrezDatabase.getPositionAnalyzer(),
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return when {
      modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repository) as T
      modelClass.isAssignableFrom(OpeningDetailViewModel::class.java) ->
        OpeningDetailViewModel(
          openingId = requireNotNull(openingId) { "openingId é obrigatório" },
          repository = repository,
          analyzePositionUseCase = AnalyzePositionUseCase(positionAnalyzer),
        ) as T
      modelClass.isAssignableFrom(FlashCardViewModel::class.java) ->
        FlashCardViewModel(
          openingId = requireNotNull(openingId) { "openingId é obrigatório" },
          repository = repository,
          analyzePositionUseCase = AnalyzePositionUseCase(positionAnalyzer),
        ) as T
      else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
  }
}

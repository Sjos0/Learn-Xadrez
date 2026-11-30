package com.sjos.learnxadrez.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sjos.learnxadrez.data.local.ChessStudyRepository

class AppViewModelFactory(
  private val repository: ChessStudyRepository,
  private val openingId: String? = null,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return when {
      modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repository) as T
      modelClass.isAssignableFrom(OpeningDetailViewModel::class.java) ->
        OpeningDetailViewModel(
          openingId = requireNotNull(openingId) { "openingId é obrigatório" },
          repository = repository,
        ) as T
      modelClass.isAssignableFrom(FlashCardViewModel::class.java) ->
        FlashCardViewModel(
          openingId = requireNotNull(openingId) { "openingId é obrigatório" },
          repository = repository,
        ) as T
      else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
  }
}

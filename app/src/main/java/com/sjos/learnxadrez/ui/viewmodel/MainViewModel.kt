package com.sjos.learnxadrez.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.domain.model.OpeningWithProgress
import com.sjos.learnxadrez.domain.model.UserStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainAppUiState(
  val isLoading: Boolean = true,
  val userStats: UserStats? = null,
  val openings: List<OpeningWithProgress> = emptyList(),
  val continueOpening: OpeningWithProgress? = null,
  val recommendedOpening: OpeningWithProgress? = null,
)

class MainViewModel(private val repository: ChessStudyRepository) : ViewModel() {

  val uiState: StateFlow<MainAppUiState> =
    combine(repository.observeUserStats(), repository.observeOpeningsWithProgress()) {
        stats,
        openings ->
        val continueItem =
          stats.lastStudiedOpeningId?.let { lastId -> openings.find { it.opening.id == lastId } }
        val recommendedItem =
          openings.firstOrNull { !it.isMastered } ?: openings.firstOrNull()

        MainAppUiState(
          isLoading = false,
          userStats = stats,
          openings = openings,
          continueOpening = continueItem,
          recommendedOpening = recommendedItem,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainAppUiState(isLoading = true),
      )

  fun completeOnboarding() {
    viewModelScope.launch { repository.completeOnboarding() }
  }
}

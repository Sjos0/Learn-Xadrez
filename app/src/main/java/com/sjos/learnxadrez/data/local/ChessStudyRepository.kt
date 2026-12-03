package com.sjos.learnxadrez.data.local

import com.sjos.learnxadrez.data.catalog.OpeningCatalog
import com.sjos.learnxadrez.domain.model.Opening
import com.sjos.learnxadrez.domain.model.OpeningProgress
import com.sjos.learnxadrez.domain.model.OpeningWithProgress
import com.sjos.learnxadrez.domain.model.UserStats
import com.sjos.learnxadrez.domain.usecase.CalculateRankUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ChessStudyRepository(
  private val dao: LearnXadrezDao,
  private val calculateRankUseCase: CalculateRankUseCase = CalculateRankUseCase(),
) {

  companion object {
    const val MAX_ATTEMPT_HISTORY = 50
  }

  fun observeOpeningsWithProgress(): Flow<List<OpeningWithProgress>> {
    return dao.observeAllOpeningProgress().map { progressList ->
      val progressMap = progressList.associateBy { it.openingId }
      OpeningCatalog.openings.map { opening ->
        val entity = progressMap[opening.id]
        val progress = entity?.toDomain() ?: OpeningProgress(openingId = opening.id)
        val mastery = calculateRankUseCase.calculateOpeningMasteryPercent(opening, progress)
        OpeningWithProgress(
          opening = opening,
          progress = progress,
          masteryPercent = mastery,
          isMastered = mastery >= 100,
        )
      }
    }
  }

  fun observeOpeningWithProgress(openingId: String): Flow<OpeningWithProgress?> {
    val opening = OpeningCatalog.getById(openingId) ?: return flowOf(null)
    return dao.observeOpeningProgress(openingId).map { entity ->
      val progress = entity?.toDomain() ?: OpeningProgress(openingId = openingId)
      val mastery = calculateRankUseCase.calculateOpeningMasteryPercent(opening, progress)
      OpeningWithProgress(
        opening = opening,
        progress = progress,
        masteryPercent = mastery,
        isMastered = mastery >= 100,
      )
    }
  }

  fun observeUserStats(): Flow<UserStats> {
    return combine(dao.observeUserProfile(), dao.observeAllOpeningProgress()) { profile, progressList ->
      val safeProfile = profile ?: UserProfileEntity()
      val rankInfo = calculateRankUseCase.evaluateRank(safeProfile.totalPoints)
      val progressMap = progressList.associateBy { it.openingId }
      val masteredCount =
        OpeningCatalog.openings.count { opening ->
          val progress = progressMap[opening.id]?.toDomain() ?: OpeningProgress(opening.id)
          calculateRankUseCase.calculateOpeningMasteryPercent(opening, progress) >= 100
        }
      val totalAttempts = progressList.sumOf { it.totalAttempts }
      val totalCorrect = progressList.sumOf { it.totalCorrect }

      UserStats(
        totalPoints = safeProfile.totalPoints,
        rank = rankInfo.currentRank,
        nextRank = rankInfo.nextRank,
        pointsToNextRank = rankInfo.pointsToNextRank,
        rankProgressFraction = rankInfo.progressFraction,
        masteredOpeningsCount = masteredCount,
        totalOpeningsCount = OpeningCatalog.openings.size,
        totalAttempts = totalAttempts,
        totalCorrect = totalCorrect,
        hasCompletedOnboarding = safeProfile.hasCompletedOnboarding,
        lastStudiedOpeningId = safeProfile.lastStudiedOpeningId,
      )
    }
  }

  fun observeRecentAttempts(openingId: String): Flow<List<FlashCardAttemptEntity>> =
    dao.observeRecentAttemptsForOpening(openingId)

  suspend fun completeOnboarding() {
    val current = dao.getUserProfileOnce() ?: UserProfileEntity()
    dao.upsertUserProfile(current.copy(hasCompletedOnboarding = true))
  }

  suspend fun markOpeningStudied(openingId: String, markTheoryCompleted: Boolean = false) {
    val now = System.currentTimeMillis()
    val currentProfile = dao.getUserProfileOnce() ?: UserProfileEntity()
    val existingProgress =
      dao.getOpeningProgressOnce(openingId) ?: OpeningProgressEntity(openingId = openingId)

    val wasAlreadyCompleted = existingProgress.theoryCompleted
    val newTheoryCompleted = existingProgress.theoryCompleted || markTheoryCompleted
    val bonusPoints = if (!wasAlreadyCompleted && markTheoryCompleted) 20 else 0

    dao.upsertOpeningProgress(
      existingProgress.copy(
        theoryCompleted = newTheoryCompleted,
        lastStudiedAt = now,
      )
    )
    dao.upsertUserProfile(
      currentProfile.copy(
        totalPoints = currentProfile.totalPoints + bonusPoints,
        lastStudiedOpeningId = openingId,
      )
    )
  }

  suspend fun recordFlashCardAttempt(
    openingId: String,
    cardId: String,
    isCorrect: Boolean,
    playedMove: String,
    cardPoints: Int,
  ): Int {
    val now = System.currentTimeMillis()
    dao.insertAttemptBounded(
      attempt =
        FlashCardAttemptEntity(
          openingId = openingId,
          cardId = cardId,
          isCorrect = isCorrect,
          playedMove = playedMove,
          timestamp = now,
        ),
      maxRows = MAX_ATTEMPT_HISTORY,
    )

    val existingProgress =
      dao.getOpeningProgressOnce(openingId) ?: OpeningProgressEntity(openingId = openingId)
    val solvedSet = existingProgress.solvedCardIdsCsv.toIdSet().toMutableSet()
    val isFirstTimeSolve = isCorrect && !solvedSet.contains(cardId)
    if (isCorrect) {
      solvedSet.add(cardId)
    }

    // Full points on first solve; small practice bonus (5 pts) on subsequent correct reviews
    val earnedPoints =
      when {
        isFirstTimeSolve -> cardPoints
        isCorrect -> 5
        else -> 0
      }

    dao.upsertOpeningProgress(
      existingProgress.copy(
        solvedCardIdsCsv = solvedSet.joinToString(","),
        totalAttempts = existingProgress.totalAttempts + 1,
        totalCorrect = existingProgress.totalCorrect + if (isCorrect) 1 else 0,
        lastStudiedAt = now,
      )
    )

    val currentProfile = dao.getUserProfileOnce() ?: UserProfileEntity()
    dao.upsertUserProfile(
      currentProfile.copy(
        totalPoints = currentProfile.totalPoints + earnedPoints,
        lastStudiedOpeningId = openingId,
      )
    )

    return earnedPoints
  }

  fun getOpening(openingId: String): Opening? = OpeningCatalog.getById(openingId)

  private fun OpeningProgressEntity.toDomain(): OpeningProgress {
    return OpeningProgress(
      openingId = openingId,
      theoryCompleted = theoryCompleted,
      solvedCardIds = solvedCardIdsCsv.toIdSet(),
      totalAttempts = totalAttempts,
      totalCorrect = totalCorrect,
      lastStudiedAt = lastStudiedAt,
    )
  }

  private fun String.toIdSet(): Set<String> {
    if (isBlank()) return emptySet()
    val result = HashSet<String>()
    var start = 0
    val len = length
    while (start <= len) {
      val comma = indexOf(',', start)
      val end = if (comma < 0) len else comma
      val item = substring(start, end).trim()
      if (item.isNotEmpty()) {
        result.add(item)
      }
      if (comma < 0) break
      start = comma + 1
    }
    return result
  }
}

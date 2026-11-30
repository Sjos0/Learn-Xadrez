package com.sjos.learnxadrez.domain.usecase

import com.sjos.learnxadrez.domain.model.Opening
import com.sjos.learnxadrez.domain.model.OpeningProgress
import com.sjos.learnxadrez.domain.model.UserRank

data class RankProgressInfo(
  val currentRank: UserRank,
  val nextRank: UserRank?,
  val pointsToNextRank: Int,
  val progressFraction: Float,
)

class CalculateRankUseCase {

  fun evaluateRank(totalPoints: Int): RankProgressInfo {
    val safePoints = totalPoints.coerceAtLeast(0)
    val currentRank =
      when {
        safePoints >= UserRank.AVANCADO.minPoints -> UserRank.AVANCADO
        safePoints >= UserRank.INTERMEDIARIO.minPoints -> UserRank.INTERMEDIARIO
        else -> UserRank.INICIANTE
      }

    val nextRank =
      when (currentRank) {
        UserRank.INICIANTE -> UserRank.INTERMEDIARIO
        UserRank.INTERMEDIARIO -> UserRank.AVANCADO
        UserRank.AVANCADO -> null
      }

    val pointsToNext = nextRank?.let { (it.minPoints - safePoints).coerceAtLeast(0) } ?: 0
    val fraction =
      if (nextRank == null) {
        1f
      } else {
        val span = (nextRank.minPoints - currentRank.minPoints).coerceAtLeast(1)
        ((safePoints - currentRank.minPoints).toFloat() / span).coerceIn(0f, 1f)
      }

    return RankProgressInfo(
      currentRank = currentRank,
      nextRank = nextRank,
      pointsToNextRank = pointsToNext,
      progressFraction = fraction,
    )
  }

  fun calculateOpeningMasteryPercent(opening: Opening, progress: OpeningProgress): Int {
    val totalCards = opening.flashCards.size
    val solvedCount = progress.solvedCardIds.count { id -> opening.flashCards.any { it.id == id } }
    val theoryScore = if (progress.theoryCompleted) 30 else 0
    val cardsScore =
      if (totalCards == 0) {
        70
      } else {
        ((solvedCount.toFloat() / totalCards) * 70f).toInt()
      }
    return (theoryScore + cardsScore).coerceIn(0, 100)
  }
}

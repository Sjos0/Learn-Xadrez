package com.sjos.learnxadrez.domain.usecase

import com.sjos.learnxadrez.domain.model.FlashCard
import com.sjos.learnxadrez.domain.model.Square

data class FlashCardValidationResult(
  val isCorrect: Boolean,
  val pointsEarned: Int,
  val playedMoveNotation: String,
  val expectedFrom: Square,
  val expectedTo: Square,
  val expectedSan: String,
  val explanation: String,
)

class ValidateFlashCardMoveUseCase {

  operator fun invoke(
    card: FlashCard,
    from: Square,
    to: Square,
  ): FlashCardValidationResult {
    val isCorrect = from == card.expectedFrom && to == card.expectedTo
    val pointsEarned = if (isCorrect) card.points else 0
    val playedNotation = "${from.toAlgebraic()}-${to.toAlgebraic()}"
    return FlashCardValidationResult(
      isCorrect = isCorrect,
      pointsEarned = pointsEarned,
      playedMoveNotation = playedNotation,
      expectedFrom = card.expectedFrom,
      expectedTo = card.expectedTo,
      expectedSan = card.expectedSan,
      explanation = card.explanation,
    )
  }
}

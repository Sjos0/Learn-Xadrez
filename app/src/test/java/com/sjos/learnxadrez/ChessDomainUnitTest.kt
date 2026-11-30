package com.sjos.learnxadrez

import com.sjos.learnxadrez.data.catalog.OpeningCatalog
import com.sjos.learnxadrez.domain.chess.ChessEngine
import com.sjos.learnxadrez.domain.model.OpeningProgress
import com.sjos.learnxadrez.domain.model.Square
import com.sjos.learnxadrez.domain.model.UserRank
import com.sjos.learnxadrez.domain.usecase.CalculateRankUseCase
import com.sjos.learnxadrez.domain.usecase.ValidateFlashCardMoveUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessDomainUnitTest {

  private val calculateRankUseCase = CalculateRankUseCase()
  private val validateFlashCardMoveUseCase = ValidateFlashCardMoveUseCase()

  @Test
  fun `catalog has 6 openings and all flash card moves are pseudo-legal`() {
    val openings = OpeningCatalog.openings
    assertEquals(6, openings.size)

    openings.forEach { opening ->
      assertTrue("${opening.id} should have flash cards", opening.flashCards.isNotEmpty())
      opening.flashCards.forEach { card ->
        val state = ChessEngine.parseFen(card.fen)
        assertTrue(
          "Card ${card.id} expected move ${card.expectedSan} should be legal",
          ChessEngine.isPseudoLegalMove(state, card.expectedFrom, card.expectedTo),
        )
      }
    }
  }

  @Test
  fun `rank progression evaluates Iniciante Intermediario and Avancado correctly`() {
    assertEquals(UserRank.INICIANTE, calculateRankUseCase.evaluateRank(0).currentRank)
    assertEquals(UserRank.INICIANTE, calculateRankUseCase.evaluateRank(199).currentRank)
    assertEquals(UserRank.INTERMEDIARIO, calculateRankUseCase.evaluateRank(200).currentRank)
    assertEquals(UserRank.INTERMEDIARIO, calculateRankUseCase.evaluateRank(449).currentRank)
    assertEquals(UserRank.AVANCADO, calculateRankUseCase.evaluateRank(450).currentRank)
  }

  @Test
  fun `opening mastery combines 30 percent theory and 70 percent flash cards`() {
    val italiana = OpeningCatalog.getById("italiana")!!
    val halfCards = italiana.flashCards.take(2).map { it.id }.toSet()
    val progress =
      OpeningProgress(
        openingId = italiana.id,
        theoryCompleted = true,
        solvedCardIds = halfCards,
      )
    val mastery = calculateRankUseCase.calculateOpeningMasteryPercent(italiana, progress)
    assertEquals(65, mastery)
  }

  @Test
  fun `flash card validation awards points on expected move and zero on wrong move`() {
    val italiana = OpeningCatalog.getById("italiana")!!
    val firstCard = italiana.flashCards.first()

    val correctResult =
      validateFlashCardMoveUseCase(
        card = firstCard,
        from = firstCard.expectedFrom,
        to = firstCard.expectedTo,
      )
    assertTrue(correctResult.isCorrect)
    assertEquals(firstCard.points, correctResult.pointsEarned)

    val wrongResult =
      validateFlashCardMoveUseCase(
        card = firstCard,
        from = Square.fromAlgebraic("d2"),
        to = Square.fromAlgebraic("d4"),
      )
    assertFalse(wrongResult.isCorrect)
    assertEquals(0, wrongResult.pointsEarned)
  }
}

package com.sjos.learnxadrez.domain.usecase

import com.sjos.learnxadrez.data.catalog.OpeningCatalog
import com.sjos.learnxadrez.domain.model.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateFlashCardMoveUseCaseTest {

  private val useCase = ValidateFlashCardMoveUseCase()

  @Test
  fun `correct Italiana flash card move returns isCorrect true and full card points`() {
    val italiana = OpeningCatalog.getById("italiana")!!
    val bc4Card = italiana.flashCards.first { it.id == "ita_2" }

    val result =
      useCase(
        card = bc4Card,
        from = Square.fromAlgebraic("f1"),
        to = Square.fromAlgebraic("c4"),
      )

    assertTrue(result.isCorrect)
    assertEquals(bc4Card.points, result.pointsEarned)
    assertEquals("f1-c4", result.playedMoveNotation)
    assertEquals("Bc4", result.expectedSan)
    assertEquals(bc4Card.explanation, result.explanation)
  }

  @Test
  fun `correct Siciliana flash card move returns isCorrect true and awards points`() {
    val siciliana = OpeningCatalog.getById("siciliana")!!
    val c5Card = siciliana.flashCards.first { it.id == "sic_1" }

    val result =
      useCase(
        card = c5Card,
        from = Square.fromAlgebraic("c7"),
        to = Square.fromAlgebraic("c5"),
      )

    assertTrue(result.isCorrect)
    assertEquals(c5Card.points, result.pointsEarned)
    assertEquals("c7-c5", result.playedMoveNotation)
    assertEquals("c5", result.expectedSan)
  }

  @Test
  fun `wrong destination square with correct origin rejects move and awards zero points`() {
    val italiana = OpeningCatalog.getById("italiana")!!
    val bc4Card = italiana.flashCards.first { it.id == "ita_2" }

    // Plays Bb5 (f1->b5) instead of Bc4 (f1->c4)
    val result =
      useCase(
        card = bc4Card,
        from = Square.fromAlgebraic("f1"),
        to = Square.fromAlgebraic("b5"),
      )

    assertFalse(result.isCorrect)
    assertEquals(0, result.pointsEarned)
    assertEquals("f1-b5", result.playedMoveNotation)
    assertEquals(Square.fromAlgebraic("f1"), result.expectedFrom)
    assertEquals(Square.fromAlgebraic("c4"), result.expectedTo)
    assertEquals("Bc4", result.expectedSan)
    assertEquals(bc4Card.explanation, result.explanation)
  }

  @Test
  fun `wrong origin square reaching expected destination rejects move and awards zero points`() {
    val italiana = OpeningCatalog.getById("italiana")!!
    val mateCard = italiana.flashCards.first { it.id == "ita_4" } // expects c3->d5 (Cd5#)

    // Suppose e5 knight tries moving to d5 instead of c3 knight
    val result =
      useCase(
        card = mateCard,
        from = Square.fromAlgebraic("e5"),
        to = Square.fromAlgebraic("d5"),
      )

    assertFalse(result.isCorrect)
    assertEquals(0, result.pointsEarned)
    assertEquals("Cd5#", result.expectedSan)
    assertEquals(Square.fromAlgebraic("c3"), result.expectedFrom)
  }
}

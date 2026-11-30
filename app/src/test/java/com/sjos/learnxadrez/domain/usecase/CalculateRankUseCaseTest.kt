package com.sjos.learnxadrez.domain.usecase

import com.sjos.learnxadrez.data.catalog.OpeningCatalog
import com.sjos.learnxadrez.domain.model.Opening
import com.sjos.learnxadrez.domain.model.OpeningDifficulty
import com.sjos.learnxadrez.domain.model.OpeningProgress
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.UserRank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculateRankUseCaseTest {

  private val useCase = CalculateRankUseCase()

  @Test
  fun `evaluateRank enforces exact thresholds at 0 200 and 450`() {
    // Regression guard: fails immediately if rank thresholds change
    assertEquals(0, UserRank.INICIANTE.minPoints)
    assertEquals(200, UserRank.INTERMEDIARIO.minPoints)
    assertEquals(450, UserRank.AVANCADO.minPoints)

    // Lower bound and negative clamping -> Iniciante
    assertEquals(UserRank.INICIANTE, useCase.evaluateRank(-50).currentRank)
    assertEquals(UserRank.INICIANTE, useCase.evaluateRank(0).currentRank)
    assertEquals(UserRank.INICIANTE, useCase.evaluateRank(199).currentRank)

    // Exact boundary 199 -> 200 promotes to Intermediário
    assertEquals(UserRank.INTERMEDIARIO, useCase.evaluateRank(200).currentRank)
    assertEquals(UserRank.INTERMEDIARIO, useCase.evaluateRank(449).currentRank)

    // Exact boundary 449 -> 450 promotes to Avançado
    assertEquals(UserRank.AVANCADO, useCase.evaluateRank(450).currentRank)
    assertEquals(UserRank.AVANCADO, useCase.evaluateRank(1000).currentRank)
  }

  @Test
  fun `evaluateRank computes nextRank pointsToNextRank and progressFraction accurately`() {
    val atZero = useCase.evaluateRank(0)
    assertEquals(UserRank.INTERMEDIARIO, atZero.nextRank)
    assertEquals(200, atZero.pointsToNextRank)
    assertEquals(0f, atZero.progressFraction, 0.001f)

    val halfwayIniciante = useCase.evaluateRank(100)
    assertEquals(UserRank.INTERMEDIARIO, halfwayIniciante.nextRank)
    assertEquals(100, halfwayIniciante.pointsToNextRank)
    assertEquals(0.5f, halfwayIniciante.progressFraction, 0.001f)

    val atIntermediarioStart = useCase.evaluateRank(200)
    assertEquals(UserRank.AVANCADO, atIntermediarioStart.nextRank)
    assertEquals(250, atIntermediarioStart.pointsToNextRank)
    assertEquals(0f, atIntermediarioStart.progressFraction, 0.001f)

    val atAvancado = useCase.evaluateRank(500)
    assertNull(atAvancado.nextRank)
    assertEquals(0, atAvancado.pointsToNextRank)
    assertEquals(1f, atAvancado.progressFraction, 0.001f)
  }

  @Test
  fun `calculateOpeningMasteryPercent calculates 0 30 partial and 100 percent correctly`() {
    val italiana = OpeningCatalog.getById("italiana")!!

    // Neither theory nor cards solved -> 0%
    val emptyProgress = OpeningProgress(openingId = italiana.id)
    assertEquals(0, useCase.calculateOpeningMasteryPercent(italiana, emptyProgress))

    // Theory only -> 30%
    val theoryOnly = OpeningProgress(openingId = italiana.id, theoryCompleted = true)
    assertEquals(30, useCase.calculateOpeningMasteryPercent(italiana, theoryOnly))

    // 2 out of 4 cards without theory -> 35%
    val halfCardsOnly =
      OpeningProgress(
        openingId = italiana.id,
        theoryCompleted = false,
        solvedCardIds = italiana.flashCards.take(2).map { it.id }.toSet(),
      )
    assertEquals(35, useCase.calculateOpeningMasteryPercent(italiana, halfCardsOnly))

    // Theory + 2 out of 4 cards -> 65%
    val theoryAndHalfCards = halfCardsOnly.copy(theoryCompleted = true)
    assertEquals(65, useCase.calculateOpeningMasteryPercent(italiana, theoryAndHalfCards))

    // Theory + all cards -> 100%
    val allSolved =
      OpeningProgress(
        openingId = italiana.id,
        theoryCompleted = true,
        solvedCardIds = italiana.flashCards.map { it.id }.toSet(),
      )
    assertEquals(100, useCase.calculateOpeningMasteryPercent(italiana, allSolved))
  }

  @Test
  fun `calculateOpeningMasteryPercent ignores card IDs that do not belong to the opening`() {
    val italiana = OpeningCatalog.getById("italiana")!!
    val unrelatedIds = setOf("sic_1", "sic_2", "unknown_card")
    val progress = OpeningProgress(openingId = italiana.id, solvedCardIds = unrelatedIds)

    assertEquals(0, useCase.calculateOpeningMasteryPercent(italiana, progress))
  }

  @Test
  fun `calculateOpeningMasteryPercent handles opening with empty flash cards safely`() {
    val emptyCardsOpening =
      Opening(
        id = "custom",
        order = 99,
        name = "Teste",
        ecoCode = "A00",
        subtitle = "Teste",
        difficulty = OpeningDifficulty.INICIANTE,
        playerColor = PieceColor.WHITE,
        theoreticalSummary = "",
        mainGoal = "",
        checkmatePathSummary = "",
        startingFen = "",
        mainLineSteps = emptyList(),
        checkmateLineSteps = emptyList(),
        flashCards = emptyList(),
      )

    assertEquals(70, useCase.calculateOpeningMasteryPercent(emptyCardsOpening, OpeningProgress("custom")))
    assertEquals(
      100,
      useCase.calculateOpeningMasteryPercent(
        emptyCardsOpening,
        OpeningProgress("custom", theoryCompleted = true),
      ),
    )
  }
}

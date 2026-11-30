package com.sjos.learnxadrez

import com.sjos.learnxadrez.data.catalog.OpeningCatalog
import com.sjos.learnxadrez.domain.chess.ChessEngine
import com.sjos.learnxadrez.domain.model.ChessPiece
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.PieceType
import com.sjos.learnxadrez.domain.model.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessDomainUnitTest {

  @Test
  fun `catalog has 6 openings and all theory main and checkmate lines are valid in ChessEngine`() {
    val openings = OpeningCatalog.openings
    assertEquals(6, openings.size)

    openings.forEach { opening ->
      assertTrue("${opening.id} should have mainLineSteps", opening.mainLineSteps.isNotEmpty())
      assertTrue("${opening.id} should have checkmateLineSteps", opening.checkmateLineSteps.isNotEmpty())
      assertTrue("${opening.id} should have flashCards", opening.flashCards.isNotEmpty())

      verifyLineSequence(opening.startingFen, opening.mainLineSteps)
      verifyLineSequence(opening.startingFen, opening.checkmateLineSteps)

      opening.flashCards.forEach { card ->
        val state = ChessEngine.parseFen(card.fen)
        assertEquals(card.sideToMove, state.sideToMove)
        assertTrue(
          "Card ${card.id} expected move ${card.expectedSan} should be legal",
          ChessEngine.isPseudoLegalMove(state, card.expectedFrom, card.expectedTo),
        )
      }
    }
  }

  @Test
  fun `Legals Mate sequence in Italiana is valid end-to-end and reaches final mate position`() {
    val italiana = OpeningCatalog.getById("italiana")!!
    val mateLine = italiana.checkmateLineSteps

    assertEquals("Cd5#", mateLine.last().san)
    var board = ChessEngine.parseFen(italiana.startingFen)

    mateLine.forEach { step ->
      assertTrue(
        "Move ${step.moveNumberLabel}${step.san} must be legal",
        ChessEngine.isPseudoLegalMove(board, step.from, step.to),
      )
      board = ChessEngine.applyMove(board, step.from, step.to)
      assertEquals(step.fenAfter, ChessEngine.toFen(board))
    }

    // Verify key pieces in final mate position (8. Cd5#)
    assertEquals(ChessPiece(PieceType.KNIGHT, PieceColor.WHITE), board.pieces[Square.fromAlgebraic("d5")])
    assertEquals(ChessPiece(PieceType.KNIGHT, PieceColor.WHITE), board.pieces[Square.fromAlgebraic("e5")])
    assertEquals(ChessPiece(PieceType.BISHOP, PieceColor.WHITE), board.pieces[Square.fromAlgebraic("f7")])
    assertEquals(ChessPiece(PieceType.KING, PieceColor.BLACK), board.pieces[Square.fromAlgebraic("e7")])
    assertEquals(ChessPiece(PieceType.BISHOP, PieceColor.BLACK), board.pieces[Square.fromAlgebraic("d1")])
  }

  private fun verifyLineSequence(
    startingFen: String,
    steps: List<com.sjos.learnxadrez.domain.model.TheoryMoveStep>,
  ) {
    var state = ChessEngine.parseFen(startingFen)
    steps.forEach { step ->
      assertTrue(
        "Step ${step.stepNumber} (${step.san}) should be legal",
        ChessEngine.isPseudoLegalMove(state, step.from, step.to),
      )
      state = ChessEngine.applyMove(state, step.from, step.to)
      assertEquals(step.fenAfter, ChessEngine.toFen(state))
    }
  }
}

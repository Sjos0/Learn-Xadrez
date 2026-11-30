package com.sjos.learnxadrez.domain.chess

import com.sjos.learnxadrez.domain.model.ChessPiece
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.PieceType
import com.sjos.learnxadrez.domain.model.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

  @Test
  fun `parseFen parses starting position with 32 pieces and white to move`() {
    val state = ChessEngine.parseFen(ChessEngine.STARTING_FEN)

    assertEquals(32, state.pieces.size)
    assertEquals(PieceColor.WHITE, state.sideToMove)
    assertEquals(ChessPiece(PieceType.KING, PieceColor.WHITE), state.pieces[Square.fromAlgebraic("e1")])
    assertEquals(ChessPiece(PieceType.QUEEN, PieceColor.BLACK), state.pieces[Square.fromAlgebraic("d8")])
    assertEquals(ChessPiece(PieceType.PAWN, PieceColor.WHITE), state.pieces[Square.fromAlgebraic("e2")])
    assertEquals(ChessPiece(PieceType.PAWN, PieceColor.BLACK), state.pieces[Square.fromAlgebraic("c7")])
    assertNull(state.pieces[Square.fromAlgebraic("e4")])
  }

  @Test
  fun `parseFen parses active side to move and preserves last move squares`() {
    val fenAfterE4 = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1"
    val from = Square.fromAlgebraic("e2")
    val to = Square.fromAlgebraic("e4")

    val state = ChessEngine.parseFen(fenAfterE4, lastMoveFrom = from, lastMoveTo = to)

    assertEquals(PieceColor.BLACK, state.sideToMove)
    assertEquals(from, state.lastMoveFrom)
    assertEquals(to, state.lastMoveTo)
    assertEquals(ChessPiece(PieceType.PAWN, PieceColor.WHITE), state.pieces[to])
    assertNull(state.pieces[from])
  }

  @Test
  fun `toFen serializes board state accurately for round-trip parsing`() {
    val initialState = ChessEngine.parseFen(ChessEngine.STARTING_FEN)
    val afterE4 =
      ChessEngine.applyMove(initialState, Square.fromAlgebraic("e2"), Square.fromAlgebraic("e4"))
    val serialized = ChessEngine.toFen(afterE4)

    assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b - - 0 1", serialized)
    val reparsed = ChessEngine.parseFen(serialized)
    assertEquals(afterE4.pieces, reparsed.pieces)
    assertEquals(afterE4.sideToMove, reparsed.sideToMove)
  }

  @Test
  fun `applyMove updates pieces alternates turn and records last move`() {
    val start = ChessEngine.parseFen(ChessEngine.STARTING_FEN)
    val e2 = Square.fromAlgebraic("e2")
    val e4 = Square.fromAlgebraic("e4")

    val next = ChessEngine.applyMove(start, e2, e4)

    assertNull(next.pieces[e2])
    assertEquals(ChessPiece(PieceType.PAWN, PieceColor.WHITE), next.pieces[e4])
    assertEquals(PieceColor.BLACK, next.sideToMove)
    assertEquals(e2, next.lastMoveFrom)
    assertEquals(e4, next.lastMoveTo)
  }

  @Test
  fun `applyMove handles kingside castling by moving both king and rook`() {
    val castlingReadyFen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4"
    val state = ChessEngine.parseFen(castlingReadyFen)
    val e1 = Square.fromAlgebraic("e1")
    val g1 = Square.fromAlgebraic("g1")

    assertTrue(ChessEngine.isPseudoLegalMove(state, e1, g1))
    val afterCastle = ChessEngine.applyMove(state, e1, g1)

    assertEquals(ChessPiece(PieceType.KING, PieceColor.WHITE), afterCastle.pieces[g1])
    assertEquals(ChessPiece(PieceType.ROOK, PieceColor.WHITE), afterCastle.pieces[Square.fromAlgebraic("f1")])
    assertNull(afterCastle.pieces[e1])
    assertNull(afterCastle.pieces[Square.fromAlgebraic("h1")])
  }

  @Test
  fun `applyMove handles pawn promotion to queen by default or custom piece`() {
    val promotionFen = "4k3/P7/8/8/8/8/8/4K3 w - - 0 1"
    val state = ChessEngine.parseFen(promotionFen)
    val a7 = Square.fromAlgebraic("a7")
    val a8 = Square.fromAlgebraic("a8")

    val promotedQueen = ChessEngine.applyMove(state, a7, a8)
    assertEquals(ChessPiece(PieceType.QUEEN, PieceColor.WHITE), promotedQueen.pieces[a8])

    val promotedKnight = ChessEngine.applyMove(state, a7, a8, promotion = PieceType.KNIGHT)
    assertEquals(ChessPiece(PieceType.KNIGHT, PieceColor.WHITE), promotedKnight.pieces[a8])
  }

  @Test
  fun `applyMove handles en passant capture`() {
    val enPassantFen = "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1"
    val state = ChessEngine.parseFen(enPassantFen)
    val e5 = Square.fromAlgebraic("e5")
    val d6 = Square.fromAlgebraic("d6")

    assertTrue(ChessEngine.isPseudoLegalMove(state, e5, d6))
    val afterCapture = ChessEngine.applyMove(state, e5, d6)

    assertEquals(ChessPiece(PieceType.PAWN, PieceColor.WHITE), afterCapture.pieces[d6])
    assertNull(afterCapture.pieces[Square.fromAlgebraic("d5")])
    assertNull(afterCapture.pieces[e5])
  }

  @Test
  fun `legal moves are accepted in opening position`() {
    val start = ChessEngine.parseFen(ChessEngine.STARTING_FEN)

    // White pawn 1 or 2 squares, and knight jump
    assertTrue(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("e2"), Square.fromAlgebraic("e3")))
    assertTrue(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("e2"), Square.fromAlgebraic("e4")))
    assertTrue(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("g1"), Square.fromAlgebraic("f3")))
    assertTrue(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("b1"), Square.fromAlgebraic("c3")))

    val knightDestinations = ChessEngine.legalDestinationSquares(start, Square.fromAlgebraic("g1"))
    assertEquals(setOf(Square.fromAlgebraic("f3"), Square.fromAlgebraic("h3")), knightDestinations)
  }

  @Test
  fun `illegal moves are rejected across piece rules and turn order`() {
    val start = ChessEngine.parseFen(ChessEngine.STARTING_FEN)

    // Empty origin square
    assertFalse(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("e4"), Square.fromAlgebraic("e5")))
    // Same origin and destination
    assertFalse(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("e2"), Square.fromAlgebraic("e2")))
    // Moving opponent piece out of turn (Black on White's turn)
    assertFalse(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("e7"), Square.fromAlgebraic("e5")))
    // Capturing own piece
    assertFalse(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("d1"), Square.fromAlgebraic("d2")))
    // Bishop/Rook jumping over blocking pawns
    assertFalse(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("f1"), Square.fromAlgebraic("c4")))
    assertFalse(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("a1"), Square.fromAlgebraic("a4")))
    // Illegal knight movement (straight line)
    assertFalse(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("g1"), Square.fromAlgebraic("g3")))
    // Pawn moving 3 squares or backwards
    assertFalse(ChessEngine.isPseudoLegalMove(start, Square.fromAlgebraic("e2"), Square.fromAlgebraic("e5")))

    val afterE4 = ChessEngine.applyMove(start, Square.fromAlgebraic("e2"), Square.fromAlgebraic("e4"))
    val afterE5 = ChessEngine.applyMove(afterE4, Square.fromAlgebraic("e7"), Square.fromAlgebraic("e5"))
    // White pawn on e4 cannot move 2 squares nor move backwards to e3 nor capture straight ahead
    assertFalse(ChessEngine.isPseudoLegalMove(afterE5, Square.fromAlgebraic("e4"), Square.fromAlgebraic("e6")))
    assertFalse(ChessEngine.isPseudoLegalMove(afterE5, Square.fromAlgebraic("e4"), Square.fromAlgebraic("e3")))
    assertFalse(ChessEngine.isPseudoLegalMove(afterE5, Square.fromAlgebraic("e4"), Square.fromAlgebraic("e5")))
  }

  @Test
  fun `castling is rejected when path between king and rook is blocked`() {
    val blockedCastlingFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQK1NR w KQkq - 0 1"
    val state = ChessEngine.parseFen(blockedCastlingFen)

    assertFalse(
      ChessEngine.isPseudoLegalMove(state, Square.fromAlgebraic("e1"), Square.fromAlgebraic("g1"))
    )
  }

  @Test
  fun `known checkmate position in Legals Mate has expected piece placement and legal final move`() {
    // Position right before 8. Cd5# (after 7...Re7)
    val beforeMateFen = "r2q1bnr/ppp1kBpp/2np4/4N3/4P3/2N4P/PPPP1PP1/R1BbK2R w - - 0 1"
    val state = ChessEngine.parseFen(beforeMateFen)
    val c3 = Square.fromAlgebraic("c3")
    val d5 = Square.fromAlgebraic("d5")

    assertTrue(ChessEngine.isPseudoLegalMove(state, c3, d5))
    val mateState = ChessEngine.applyMove(state, c3, d5)

    assertEquals(PieceColor.BLACK, mateState.sideToMove)
    assertEquals(ChessPiece(PieceType.KNIGHT, PieceColor.WHITE), mateState.pieces[d5])
    assertEquals(ChessPiece(PieceType.KNIGHT, PieceColor.WHITE), mateState.pieces[Square.fromAlgebraic("e5")])
    assertEquals(ChessPiece(PieceType.BISHOP, PieceColor.WHITE), mateState.pieces[Square.fromAlgebraic("f7")])
    assertEquals(ChessPiece(PieceType.KING, PieceColor.BLACK), mateState.pieces[Square.fromAlgebraic("e7")])
    assertNull(mateState.pieces[c3])
  }
}

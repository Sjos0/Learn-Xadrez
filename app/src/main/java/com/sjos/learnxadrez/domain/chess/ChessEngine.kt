package com.sjos.learnxadrez.domain.chess

import com.sjos.learnxadrez.domain.model.ChessBoardState
import com.sjos.learnxadrez.domain.model.ChessPiece
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.PieceType
import com.sjos.learnxadrez.domain.model.Square
import kotlin.math.abs

object ChessEngine {

  const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

  fun parseFen(
    fen: String,
    lastMoveFrom: Square? = null,
    lastMoveTo: Square? = null,
  ): ChessBoardState {
    val parts = fen.trim().split(" ")
    val boardPart = parts.getOrElse(0) { "" }
    val activeColor = if (parts.getOrElse(1) { "w" } == "b") PieceColor.BLACK else PieceColor.WHITE

    val pieces = mutableMapOf<Square, ChessPiece>()
    val ranks = boardPart.split("/")
    for ((rankIndexFromTop, rankString) in ranks.withIndex()) {
      val rank = 7 - rankIndexFromTop
      if (rank !in 0..7) continue
      var file = 0
      for (ch in rankString) {
        if (ch.isDigit()) {
          file += ch.digitToInt()
        } else if (file in 0..7) {
          val piece = charToPiece(ch)
          if (piece != null) {
            pieces[Square.of(file, rank)] = piece
          }
          file++
        }
      }
    }

    return ChessBoardState(
      pieces = pieces,
      sideToMove = activeColor,
      lastMoveFrom = lastMoveFrom,
      lastMoveTo = lastMoveTo,
    )
  }

  fun toFen(state: ChessBoardState): String {
    val sb = StringBuilder(64)
    for (rank in 7 downTo 0) {
      var emptyCount = 0
      for (file in 0..7) {
        val piece = state.pieces[Square.of(file, rank)]
        if (piece == null) {
          emptyCount++
        } else {
          if (emptyCount > 0) {
            sb.append(emptyCount)
            emptyCount = 0
          }
          sb.append(pieceToChar(piece))
        }
      }
      if (emptyCount > 0) sb.append(emptyCount)
      if (rank > 0) sb.append('/')
    }
    sb.append(if (state.sideToMove == PieceColor.WHITE) " w - - 0 1" else " b - - 0 1")
    return sb.toString()
  }

  private fun pieceToChar(piece: ChessPiece): Char {
    val c =
      when (piece.type) {
        PieceType.KING -> 'k'
        PieceType.QUEEN -> 'q'
        PieceType.ROOK -> 'r'
        PieceType.BISHOP -> 'b'
        PieceType.KNIGHT -> 'n'
        PieceType.PAWN -> 'p'
      }
    return if (piece.color == PieceColor.WHITE) c.uppercaseChar() else c
  }

  fun applyMove(
    state: ChessBoardState,
    from: Square,
    to: Square,
    promotion: PieceType? = null,
  ): ChessBoardState {
    val movingPiece = state.pieces[from] ?: return state
    val nextPieces = state.pieces.toMutableMap()
    nextPieces.remove(from)

    // Castling rook shift
    if (movingPiece.type == PieceType.KING && abs(to.file - from.file) == 2 && from.rank == to.rank) {
      val rookFromFile = if (to.file > from.file) 7 else 0
      val rookToFile = if (to.file > from.file) 5 else 3
      val rookFrom = Square.of(rookFromFile, from.rank)
      val rookTo = Square.of(rookToFile, from.rank)
      val rook = nextPieces.remove(rookFrom)
      if (rook != null) {
        nextPieces[rookTo] = rook
      }
    }

    // En passant capture support
    if (
      movingPiece.type == PieceType.PAWN &&
        from.file != to.file &&
        state.pieces[to] == null
    ) {
      val capturedPawnSquare = Square.of(to.file, from.rank)
      nextPieces.remove(capturedPawnSquare)
    }

    val finalType =
      if (movingPiece.type == PieceType.PAWN && (to.rank == 7 || to.rank == 0)) {
        promotion ?: PieceType.QUEEN
      } else {
        movingPiece.type
      }

    nextPieces[to] = movingPiece.copy(type = finalType)

    return ChessBoardState(
      pieces = nextPieces,
      sideToMove = movingPiece.color.opposite(),
      lastMoveFrom = from,
      lastMoveTo = to,
    )
  }

  fun isPseudoLegalMove(
    state: ChessBoardState,
    from: Square,
    to: Square,
  ): Boolean {
    if (from == to) return false
    val piece = state.pieces[from] ?: return false
    if (piece.color != state.sideToMove) return false
    val target = state.pieces[to]
    if (target != null && target.color == piece.color) return false

    val df = to.file - from.file
    val dr = to.rank - from.rank
    val absDf = abs(df)
    val absDr = abs(dr)

    return when (piece.type) {
      PieceType.PAWN -> {
        val dir = if (piece.color == PieceColor.WHITE) 1 else -1
        val startRank = if (piece.color == PieceColor.WHITE) 1 else 6
        when {
          df == 0 && dr == dir && target == null -> true
          df == 0 &&
            dr == 2 * dir &&
            from.rank == startRank &&
            target == null &&
            state.pieces[Square.of(from.file, from.rank + dir)] == null -> true
          absDf == 1 && dr == dir && target != null -> true
          absDf == 1 &&
            dr == dir &&
            target == null &&
            state.pieces[Square.of(to.file, from.rank)]?.let {
              it.type == PieceType.PAWN && it.color != piece.color
            } == true -> true
          else -> false
        }
      }
      PieceType.KNIGHT -> (absDf == 1 && absDr == 2) || (absDf == 2 && absDr == 1)
      PieceType.BISHOP -> absDf == absDr && isPathClear(state, from, to)
      PieceType.ROOK -> (df == 0 || dr == 0) && isPathClear(state, from, to)
      PieceType.QUEEN -> (df == 0 || dr == 0 || absDf == absDr) && isPathClear(state, from, to)
      PieceType.KING -> {
        val normalKingMove = absDf <= 1 && absDr <= 1
        val castlingMove =
          dr == 0 &&
            absDf == 2 &&
            isCastlingPathClear(state, from, to)
        normalKingMove || castlingMove
      }
    }
  }

  fun legalDestinationSquares(state: ChessBoardState, from: Square): Set<Square> {
    val piece = state.pieces[from] ?: return emptySet()
    if (piece.color != state.sideToMove) return emptySet()
    val result = mutableSetOf<Square>()
    for (file in 0..7) {
      for (rank in 0..7) {
        val target = Square.of(file, rank)
        if (isPseudoLegalMove(state, from, target)) {
          result.add(target)
        }
      }
    }
    return result
  }

  private fun isPathClear(state: ChessBoardState, from: Square, to: Square): Boolean {
    val stepFile = (to.file - from.file).coerceIn(-1, 1)
    val stepRank = (to.rank - from.rank).coerceIn(-1, 1)
    var curFile = from.file + stepFile
    var curRank = from.rank + stepRank
    while (curFile != to.file || curRank != to.rank) {
      if (state.pieces.containsKey(Square.of(curFile, curRank))) return false
      curFile += stepFile
      curRank += stepRank
    }
    return true
  }

  private fun isCastlingPathClear(state: ChessBoardState, from: Square, to: Square): Boolean {
    val piece = state.pieces[from] ?: return false
    val homeRank = if (piece.color == PieceColor.WHITE) 0 else 7
    if (from.file != 4 || from.rank != homeRank) return false
    val rookFile = if (to.file > from.file) 7 else 0
    val rookSquare = Square.of(rookFile, homeRank)
    val rook = state.pieces[rookSquare] ?: return false
    if (rook.type != PieceType.ROOK || rook.color != piece.color) return false
    return isPathClear(state, from, rookSquare)
  }

  private fun charToPiece(ch: Char): ChessPiece? {
    val color = if (ch.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
    val type =
      when (ch.lowercaseChar()) {
        'k' -> PieceType.KING
        'q' -> PieceType.QUEEN
        'r' -> PieceType.ROOK
        'b' -> PieceType.BISHOP
        'n' -> PieceType.KNIGHT
        'p' -> PieceType.PAWN
        else -> null
      } ?: return null
    return ChessPiece(type = type, color = color)
  }
}

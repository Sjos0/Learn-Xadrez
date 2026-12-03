package com.sjos.learnxadrez.domain.model

enum class PieceType(val portugueseName: String, val sanLetter: String) {
  KING("Rei", "R"),
  QUEEN("Dama", "D"),
  ROOK("Torre", "T"),
  BISHOP("Bispo", "B"),
  KNIGHT("Cavalo", "C"),
  PAWN("Peão", ""),
}

enum class PieceColor(val portugueseName: String) {
  WHITE("Brancas"),
  BLACK("Pretas");

  fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

data class ChessPiece(val type: PieceType, val color: PieceColor)

data class Square(val file: Int, val rank: Int) {
  init {
    require(file in 0..7 && rank in 0..7) { "Invalid square coordinates: ($file, $rank)" }
  }

  fun toAlgebraic(): String = ALGEBRAIC_CACHE[(rank shl 3) or file]

  companion object {
    private val CACHE: Array<Square> =
      Array(64) { index -> Square(file = index and 7, rank = index ushr 3) }

    private val ALGEBRAIC_CACHE: Array<String> =
      Array(64) { index ->
        val fileChar = 'a' + (index and 7)
        val rankChar = '1' + (index ushr 3)
        "$fileChar$rankChar"
      }

    fun of(file: Int, rank: Int): Square {
      require(file in 0..7 && rank in 0..7) { "Invalid square coordinates: ($file, $rank)" }
      return CACHE[(rank shl 3) or file]
    }

    fun fromAlgebraic(notation: String): Square {
      require(notation.length == 2) { "Invalid algebraic square: $notation" }
      val file = notation[0].lowercaseChar() - 'a'
      val rank = notation[1] - '1'
      return of(file, rank)
    }
  }
}

data class BoardArrow(
  val from: Square,
  val to: Square,
  val style: ArrowStyle = ArrowStyle.HINT,
)

enum class ArrowStyle {
  HINT,
  CORRECT,
  CORRECTION,
  ANALYSIS,
}

data class ChessBoardState(
  val pieces: Map<Square, ChessPiece>,
  val sideToMove: PieceColor = PieceColor.WHITE,
  val lastMoveFrom: Square? = null,
  val lastMoveTo: Square? = null,
)

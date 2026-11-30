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

  fun toAlgebraic(): String {
    val fileChar = ('a' + file)
    val rankChar = ('1' + rank)
    return "$fileChar$rankChar"
  }

  companion object {
    fun fromAlgebraic(notation: String): Square {
      require(notation.length == 2) { "Invalid algebraic square: $notation" }
      val file = notation[0].lowercaseChar() - 'a'
      val rank = notation[1] - '1'
      return Square(file, rank)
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
}

data class ChessBoardState(
  val pieces: Map<Square, ChessPiece>,
  val sideToMove: PieceColor = PieceColor.WHITE,
  val lastMoveFrom: Square? = null,
  val lastMoveTo: Square? = null,
)

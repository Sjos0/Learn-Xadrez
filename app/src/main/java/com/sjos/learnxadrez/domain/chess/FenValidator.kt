package com.sjos.learnxadrez.domain.chess

/**
 * Validação estrita de FEN antes de invocar qualquer motor nativo.
 * Garante 8 fileiras válidas, exatamente 1 Rei branco e 1 Rei preto,
 * ausência de peões nas fileiras 1/8 e direitos de roque consistentes.
 */
object FenValidator {

  private val VALID_CASTLING_CHARS = setOf('K', 'Q', 'k', 'q')

  fun validateAndNormalize(rawFen: String): Result<String> {
    val trimmed = rawFen.trim()
    if (trimmed.isEmpty()) {
      return Result.failure(IllegalArgumentException("FEN vazio"))
    }
    val parts = trimmed.split(Regex("\\s+"))
    if (parts.size < 2 || parts.size > 6) {
      return Result.failure(IllegalArgumentException("FEN deve conter entre 2 e 6 campos"))
    }

    val boardPart = parts[0]
    val ranks = boardPart.split('/')
    if (ranks.size != 8) {
      return Result.failure(IllegalArgumentException("FEN deve ter 8 fileiras"))
    }

    var whiteKings = 0
    var blackKings = 0
    val boardChars = CharArray(64) { '.' }

    for (rankIdxFromTop in 0..7) {
      val rankStr = ranks[rankIdxFromTop]
      if (rankStr.isEmpty()) {
        return Result.failure(IllegalArgumentException("Fileira vazia no FEN"))
      }
      val rank = 7 - rankIdxFromTop
      var file = 0
      for (ch in rankStr) {
        if (ch in '1'..'8') {
          file += ch - '0'
        } else {
          if (file > 7) {
            return Result.failure(IllegalArgumentException("Fileira excede 8 colunas"))
          }
          when (ch) {
            'K' -> whiteKings++
            'k' -> blackKings++
            'P', 'p' -> {
              if (rank == 0 || rank == 7) {
                return Result.failure(IllegalArgumentException("Peão inválido na fileira 1 ou 8"))
              }
            }
            'Q', 'q', 'R', 'r', 'B', 'b', 'N', 'n' -> Unit
            else -> return Result.failure(IllegalArgumentException("Caractere de peça inválido: $ch"))
          }
          boardChars[(rank shl 3) or file] = ch
          file++
        }
      }
      if (file != 8) {
        return Result.failure(IllegalArgumentException("Fileira não soma 8 casas"))
      }
    }

    if (whiteKings != 1 || blackKings != 1) {
      return Result.failure(IllegalArgumentException("FEN deve conter exatamente 1 Rei de cada cor"))
    }

    val sideToMove = parts[1]
    if (sideToMove != "w" && sideToMove != "b") {
      return Result.failure(IllegalArgumentException("Turno inválido no FEN: $sideToMove"))
    }

    val rawCastling = parts.getOrElse(2) { "-" }
    val normalizedCastling =
      if (rawCastling == "-") {
        "-"
      } else {
        if (rawCastling.any { it !in VALID_CASTLING_CHARS }) {
          return Result.failure(IllegalArgumentException("Roque inválido no FEN: $rawCastling"))
        }
        // Garante consistência física para evitar loops em engines nativos caso roque esteja desatualizado
        val filtered = buildString {
          if ('K' in rawCastling && boardChars[4] == 'K' && boardChars[7] == 'R') append('K')
          if ('Q' in rawCastling && boardChars[4] == 'K' && boardChars[0] == 'R') append('Q')
          if ('k' in rawCastling && boardChars[60] == 'k' && boardChars[63] == 'r') append('k')
          if ('q' in rawCastling && boardChars[60] == 'k' && boardChars[56] == 'r') append('q')
        }
        filtered.ifEmpty { "-" }
      }

    val enPassant = parts.getOrElse(3) { "-" }
    if (enPassant != "-") {
      if (
        enPassant.length != 2 ||
          enPassant[0] !in 'a'..'h' ||
          (enPassant[1] != '3' && enPassant[1] != '6')
      ) {
        return Result.failure(IllegalArgumentException("Casa en passant inválida: $enPassant"))
      }
    }

    val halfmove = parts.getOrElse(4) { "0" }
    val halfmoveInt = halfmove.toIntOrNull()
    if (halfmoveInt == null || halfmoveInt < 0) {
      return Result.failure(IllegalArgumentException("Halfmove clock inválido: $halfmove"))
    }

    val fullmove = parts.getOrElse(5) { "1" }
    val fullmoveInt = fullmove.toIntOrNull()
    if (fullmoveInt == null || fullmoveInt < 1) {
      return Result.failure(IllegalArgumentException("Fullmove number inválido: $fullmove"))
    }

    return Result.success("$boardPart $sideToMove $normalizedCastling $enPassant $halfmoveInt $fullmoveInt")
  }
}

package com.sjos.learnxadrez.data.engine

import com.sjos.learnxadrez.domain.model.BestMove
import com.sjos.learnxadrez.domain.model.EngineEvaluation
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.PieceType
import com.sjos.learnxadrez.domain.model.PositionAnalysis
import com.sjos.learnxadrez.domain.model.PositionAnalysisException
import com.sjos.learnxadrez.domain.model.Square

object UciParser {

  private val TOKEN_REGEX = Regex("\\s+")

  fun parseAnalysisOutput(
    fen: String,
    rawOutput: String,
  ): Result<PositionAnalysis> {
    if (rawOutput.isBlank()) {
      return Result.failure(
        PositionAnalysisException.EngineUnavailableException("Saída vazia do motor.")
      )
    }

    val trimmed = rawOutput.trim()
    if (trimmed.startsWith("ERROR:")) {
      return Result.failure(
        PositionAnalysisException.EngineUnavailableException("Erro do motor: $trimmed")
      )
    }
    if (trimmed == "CANCELLED") {
      return Result.failure(
        PositionAnalysisException.EngineUnavailableException("Análise cancelada.")
      )
    }

    val sideToMove = extractSideToMove(fen)
    var latestDepth = 0
    var exactEval: EngineEvaluation? = null
    var fallbackEval: EngineEvaluation? = null
    var bestMoveUci: String? = null
    var seenBestMove = false
    var pvFallbackMoveUci: String? = null

    val lines = rawOutput.lineSequence()
    for (line in lines) {
      val clean = line.trim()
      if (clean.isEmpty()) continue

      if (clean.startsWith("info ")) {
        val tokens = clean.split(TOKEN_REGEX)
        var depth = latestDepth
        var cpScore: Int? = null
        var mateScore: Int? = null
        var isBound = false
        var pvMove: String? = null

        var i = 1
        while (i < tokens.size) {
          when (tokens[i]) {
            "depth" -> {
              if (i + 1 < tokens.size) {
                depth = tokens[i + 1].toIntOrNull() ?: depth
                i += 2
              } else {
                i++
              }
            }
            "score" -> {
              if (i + 2 < tokens.size) {
                val kind = tokens[i + 1]
                val value = tokens[i + 2].toIntOrNull()
                if (value != null) {
                  when (kind) {
                    "cp" -> cpScore = normalizeFromWhite(value, sideToMove)
                    "mate" -> mateScore = normalizeFromWhite(value, sideToMove)
                  }
                }
                i += 3
                if (i < tokens.size && (tokens[i] == "lowerbound" || tokens[i] == "upperbound")) {
                  isBound = true
                  i++
                }
              } else {
                i++
              }
            }
            "pv" -> {
              if (i + 1 < tokens.size) {
                pvMove = tokens[i + 1]
              }
              break
            }
            else -> i++
          }
        }

        if (depth > latestDepth) {
          latestDepth = depth
        }
        if (pvMove != null) {
          pvFallbackMoveUci = pvMove
        }
        if (cpScore != null || mateScore != null) {
          val parsed =
            EngineEvaluation(
              centipawns = cpScore,
              mateInMoves = mateScore,
              depth = depth,
            )
          if (isBound) {
            fallbackEval = parsed
          } else {
            exactEval = parsed
          }
        }
      } else if (clean.startsWith("bestmove ")) {
        seenBestMove = true
        val tokens = clean.split(TOKEN_REGEX)
        val rawMove = tokens.getOrNull(1)
        bestMoveUci =
          if (rawMove == null || rawMove == "(none)" || rawMove == "0000") {
            null
          } else {
            rawMove
          }
      }
    }

    val chosenEval = exactEval ?: fallbackEval
    if (!seenBestMove && chosenEval == null) {
      return Result.failure(
        PositionAnalysisException.EngineUnavailableException("Resposta UCI incompleta do motor.")
      )
    }

    val finalEval =
      chosenEval
        ?: if (seenBestMove && bestMoveUci == null) {
          EngineEvaluation(centipawns = 0, mateInMoves = null, depth = latestDepth)
        } else {
          EngineEvaluation(centipawns = 0, mateInMoves = null, depth = latestDepth)
        }

    val moveStr = bestMoveUci ?: pvFallbackMoveUci
    val bestMove = moveStr?.let { parseUciMove(it) }

    return Result.success(
      PositionAnalysis(
        fen = fen,
        evaluation = finalEval,
        bestMove = bestMove,
        depth = maxOf(latestDepth, finalEval.depth),
      )
    )
  }

  fun parseUciMove(uci: String): BestMove? {
    val clean = uci.trim().lowercase()
    if (clean.length != 4 && clean.length != 5) return null
    return try {
      val from = Square.fromAlgebraic(clean.substring(0, 2))
      val to = Square.fromAlgebraic(clean.substring(2, 4))
      val promotion =
        if (clean.length == 5) {
          when (clean[4]) {
            'q' -> PieceType.QUEEN
            'r' -> PieceType.ROOK
            'b' -> PieceType.BISHOP
            'n' -> PieceType.KNIGHT
            else -> return null
          }
        } else {
          null
        }
      BestMove(from = from, to = to, uci = clean, promotion = promotion)
    } catch (_: IllegalArgumentException) {
      null
    }
  }

  private fun extractSideToMove(fen: String): PieceColor {
    val parts = fen.trim().split(TOKEN_REGEX)
    return if (parts.getOrNull(1) == "b") PieceColor.BLACK else PieceColor.WHITE
  }

  private fun normalizeFromWhite(scoreFromSideToMove: Int, sideToMove: PieceColor): Int {
    return if (sideToMove == PieceColor.BLACK) -scoreFromSideToMove else scoreFromSideToMove
  }
}

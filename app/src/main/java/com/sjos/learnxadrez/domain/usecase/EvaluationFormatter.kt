package com.sjos.learnxadrez.domain.usecase

import com.sjos.learnxadrez.domain.model.BestMove
import com.sjos.learnxadrez.domain.model.ChessBoardState
import com.sjos.learnxadrez.domain.model.EngineEvaluation
import com.sjos.learnxadrez.domain.model.PieceType
import kotlin.math.abs

object EvaluationFormatter {

  fun formatEvaluationPt(evaluation: EngineEvaluation): String {
    val mate = evaluation.mateInMoves
    if (mate != null) {
      return when {
        mate == 0 -> "Xeque-mate na posição"
        mate > 0 -> "Mate em $mate para as Brancas"
        else -> "Mate em ${abs(mate)} para as Pretas"
      }
    }

    val cp = evaluation.centipawns ?: 0
    val pawnsTenths = (abs(cp) + 5) / 10
    val whole = pawnsTenths / 10
    val frac = pawnsTenths % 10
    val sign = if (cp > 0) "+" else if (cp < 0) "-" else ""
    val formattedScore = "$sign$whole,$frac"

    return when {
      abs(cp) <= 30 -> "Posição equilibrada ($formattedScore)"
      cp > 30 -> "Vantagem branca ($formattedScore)"
      else -> "Vantagem preta ($formattedScore)"
    }
  }

  fun formatScoreBadge(evaluation: EngineEvaluation): String {
    val mate = evaluation.mateInMoves
    if (mate != null) {
      return when {
        mate == 0 -> "Mate"
        mate > 0 -> "#$mate"
        else -> "-#${abs(mate)}"
      }
    }
    val cp = evaluation.centipawns ?: 0
    val pawnsTenths = (abs(cp) + 5) / 10
    val whole = pawnsTenths / 10
    val frac = pawnsTenths % 10
    val sign = if (cp > 0) "+" else if (cp < 0) "-" else ""
    return "$sign$whole,$frac"
  }

  fun formatBestMovePt(bestMove: BestMove, boardState: ChessBoardState): String {
    val piece = boardState.pieces[bestMove.from]
    val fromAlg = bestMove.from.toAlgebraic()
    val toAlg = bestMove.to.toAlgebraic()
    val promoSuffix =
      when (bestMove.promotion) {
        PieceType.QUEEN -> " (Dama)"
        PieceType.ROOK -> " (Torre)"
        PieceType.BISHOP -> " (Bispo)"
        PieceType.KNIGHT -> " (Cavalo)"
        else -> ""
      }
    val pieceLabel = piece?.type?.portugueseName
    return if (pieceLabel != null) {
      "$pieceLabel: $fromAlg → $toAlg$promoSuffix"
    } else {
      "$fromAlg → $toAlg$promoSuffix"
    }
  }
}

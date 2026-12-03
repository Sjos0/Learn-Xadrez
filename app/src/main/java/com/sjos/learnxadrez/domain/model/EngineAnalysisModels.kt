package com.sjos.learnxadrez.domain.model

data class AnalysisConfig(
  val depth: Int = DEFAULT_DEPTH,
  val timeLimitMs: Long = DEFAULT_TIME_LIMIT_MS,
  val hashMb: Int = DEFAULT_HASH_MB,
) {
  init {
    require(depth in 1..15) { "depth deve estar entre 1 e 15" }
    require(timeLimitMs in 50L..5_000L) { "timeLimitMs deve estar entre 50 e 5000 ms" }
    require(hashMb in 1..32) { "hashMb deve estar entre 1 e 32 MB" }
  }

  companion object {
    const val DEFAULT_DEPTH = 10
    const val DEFAULT_TIME_LIMIT_MS = 600L
    const val DEFAULT_HASH_MB = 8
  }
}

/**
 * Avaliação normalizada da perspectiva das Brancas:
 * - centipawns > 0 ou mateInMoves > 0 -> vantagem das Brancas
 * - centipawns < 0 ou mateInMoves < 0 -> vantagem das Pretas
 */
data class EngineEvaluation(
  val centipawns: Int? = null,
  val mateInMoves: Int? = null,
  val depth: Int = 0,
)

data class BestMove(
  val from: Square,
  val to: Square,
  val uci: String,
  val promotion: PieceType? = null,
)

data class PositionAnalysis(
  val fen: String,
  val evaluation: EngineEvaluation,
  val bestMove: BestMove?,
  val depth: Int,
)

sealed class PositionAnalysisException(message: String, cause: Throwable? = null) :
  Exception(message, cause) {
  class InvalidFenException(val fen: String) :
    PositionAnalysisException("FEN inválido para análise.")

  class EngineUnavailableException(message: String, cause: Throwable? = null) :
    PositionAnalysisException(message, cause)

  class AnalysisTimeoutException(val timeoutMs: Long) :
    PositionAnalysisException("Análise excedeu o limite de tempo (${timeoutMs} ms).")

  class NoLegalMovesException :
    PositionAnalysisException("Posição terminal sem lances legais disponíveis.")
}

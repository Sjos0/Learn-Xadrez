package com.sjos.learnxadrez.domain.usecase

import com.sjos.learnxadrez.domain.chess.FenValidator
import com.sjos.learnxadrez.domain.engine.ChessPositionAnalyzer
import com.sjos.learnxadrez.domain.model.AnalysisConfig
import com.sjos.learnxadrez.domain.model.BestMove
import com.sjos.learnxadrez.domain.model.PositionAnalysisException

class BestMoveUseCase(
  private val analyzer: ChessPositionAnalyzer,
) {
  suspend operator fun invoke(
    fen: String,
    config: AnalysisConfig = AnalysisConfig(),
  ): Result<BestMove> {
    val normalizedFen =
      FenValidator.validateAndNormalize(fen).getOrElse {
        return Result.failure(PositionAnalysisException.InvalidFenException(fen))
      }
    val analysisResult = analyzer.analyze(normalizedFen, config)
    val analysis = analysisResult.getOrElse { return Result.failure(it) }
    val move =
      analysis.bestMove ?: return Result.failure(PositionAnalysisException.NoLegalMovesException())
    return Result.success(move)
  }

  fun cancel() {
    analyzer.cancel()
  }
}

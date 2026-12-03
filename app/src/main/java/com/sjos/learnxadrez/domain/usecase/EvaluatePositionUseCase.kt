package com.sjos.learnxadrez.domain.usecase

import com.sjos.learnxadrez.domain.chess.FenValidator
import com.sjos.learnxadrez.domain.engine.ChessPositionAnalyzer
import com.sjos.learnxadrez.domain.model.AnalysisConfig
import com.sjos.learnxadrez.domain.model.EngineEvaluation
import com.sjos.learnxadrez.domain.model.PositionAnalysisException

class EvaluatePositionUseCase(
  private val analyzer: ChessPositionAnalyzer,
) {
  suspend operator fun invoke(
    fen: String,
    config: AnalysisConfig = AnalysisConfig(),
  ): Result<EngineEvaluation> {
    val normalizedFen =
      FenValidator.validateAndNormalize(fen).getOrElse {
        return Result.failure(PositionAnalysisException.InvalidFenException(fen))
      }
    return analyzer.analyze(normalizedFen, config).map { it.evaluation }
  }

  fun cancel() {
    analyzer.cancel()
  }
}

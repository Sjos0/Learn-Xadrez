package com.sjos.learnxadrez.domain.usecase

import com.sjos.learnxadrez.domain.chess.FenValidator
import com.sjos.learnxadrez.domain.engine.ChessPositionAnalyzer
import com.sjos.learnxadrez.domain.model.AnalysisConfig
import com.sjos.learnxadrez.domain.model.PositionAnalysis
import com.sjos.learnxadrez.domain.model.PositionAnalysisException

class AnalyzePositionUseCase(
  private val analyzer: ChessPositionAnalyzer,
) {
  suspend operator fun invoke(
    fen: String,
    config: AnalysisConfig = AnalysisConfig(),
  ): Result<PositionAnalysis> {
    val normalizedFen =
      FenValidator.validateAndNormalize(fen).getOrElse {
        return Result.failure(PositionAnalysisException.InvalidFenException(fen))
      }
    return analyzer.analyze(normalizedFen, config)
  }

  fun cancel() {
    analyzer.cancel()
  }

  fun release() {
    analyzer.release()
  }
}

package com.sjos.learnxadrez.domain.engine

import com.sjos.learnxadrez.domain.model.AnalysisConfig
import com.sjos.learnxadrez.domain.model.PositionAnalysis

/**
 * Porta de domínio (Clean Architecture) para análise offline de posições de xadrez.
 * Implementações concretas residem na camada Data (ex.: Stockfish JNI).
 */
interface ChessPositionAnalyzer {
  suspend fun analyze(
    fen: String,
    config: AnalysisConfig = AnalysisConfig(),
  ): Result<PositionAnalysis>

  fun cancel()

  fun release()
}

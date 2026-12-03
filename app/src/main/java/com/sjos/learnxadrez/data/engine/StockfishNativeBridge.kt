package com.sjos.learnxadrez.data.engine

import androidx.annotation.Keep
import com.sjos.learnxadrez.domain.model.PositionAnalysisException

internal interface StockfishTransport {
  fun ensureLoaded(hashMb: Int, threads: Int): Result<Unit>

  fun analyze(
    fen: String,
    depth: Int,
    movetimeMs: Int,
    hashMb: Int,
    requestToken: Long,
  ): String

  fun stop(requestToken: Long)

  fun clearMemory(idleHashMb: Int)
}

@Keep
internal object StockfishNativeBridge : StockfishTransport {

  @Volatile private var loadAttempted = false
  @Volatile private var loadFailure: Throwable? = null

  external fun nativeInit(hashMb: Int, threads: Int): Boolean

  external fun nativeAnalyze(
    fen: String,
    depth: Int,
    movetimeMs: Int,
    hashMb: Int,
    requestToken: Long,
  ): String

  external fun nativeStop(requestToken: Long)

  external fun nativeClearMemory(idleHashMb: Int)

  override fun ensureLoaded(hashMb: Int, threads: Int): Result<Unit> {
    loadFailure?.let {
      return Result.failure(
        PositionAnalysisException.EngineUnavailableException(
          "Motor Stockfish indisponível neste dispositivo.",
          it,
        )
      )
    }
    if (!loadAttempted) {
      synchronized(this) {
        if (!loadAttempted) {
          loadAttempted = true
          try {
            System.loadLibrary("stockfish")
            nativeInit(hashMb, threads)
          } catch (t: Throwable) {
            loadFailure = t
          }
        }
      }
    }
    return loadFailure?.let {
      Result.failure(
        PositionAnalysisException.EngineUnavailableException(
          "Falha ao carregar motor Stockfish.",
          it,
        )
      )
    } ?: Result.success(Unit)
  }

  override fun analyze(
    fen: String,
    depth: Int,
    movetimeMs: Int,
    hashMb: Int,
    requestToken: Long,
  ): String {
    return nativeAnalyze(fen, depth, movetimeMs, hashMb, requestToken)
  }

  override fun stop(requestToken: Long) {
    if (loadFailure != null || !loadAttempted) return
    try {
      nativeStop(requestToken)
    } catch (_: Throwable) {
      // Safe no-op if native lib is unavailable
    }
  }

  override fun clearMemory(idleHashMb: Int) {
    if (loadFailure != null || !loadAttempted) return
    try {
      nativeClearMemory(idleHashMb)
    } catch (_: Throwable) {
      // Safe no-op if native lib is unavailable
    }
  }
}

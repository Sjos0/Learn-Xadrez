package com.sjos.learnxadrez.data.engine

import com.sjos.learnxadrez.domain.chess.FenValidator
import com.sjos.learnxadrez.domain.engine.ChessPositionAnalyzer
import com.sjos.learnxadrez.domain.model.AnalysisConfig
import com.sjos.learnxadrez.domain.model.PositionAnalysis
import com.sjos.learnxadrez.domain.model.PositionAnalysisException
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class StockfishPositionAnalyzer internal constructor(
  private val transport: StockfishTransport = StockfishNativeBridge,
  private val engineDispatcher: CoroutineDispatcher = DEFAULT_DISPATCHER,
  private val timeoutSlackMs: Long = DEFAULT_TIMEOUT_SLACK_MS,
) : ChessPositionAnalyzer {

  constructor() : this(
    transport = StockfishNativeBridge,
    engineDispatcher = DEFAULT_DISPATCHER,
    timeoutSlackMs = DEFAULT_TIMEOUT_SLACK_MS,
  )

  private val requestCounter = AtomicLong(0L)
  private val activeToken = AtomicLong(0L)
  private val maintenanceScope = CoroutineScope(SupervisorJob() + engineDispatcher)

  override suspend fun analyze(
    fen: String,
    config: AnalysisConfig,
  ): Result<PositionAnalysis> {
    val normalizedFen =
      FenValidator.validateAndNormalize(fen).getOrElse {
        return Result.failure(PositionAnalysisException.InvalidFenException(fen))
      }

    val token = requestCounter.incrementAndGet()
    activeToken.set(token)

    return coroutineScope {
      val searchJob =
        async(engineDispatcher) {
          val loadResult = transport.ensureLoaded(hashMb = config.hashMb, threads = 1)
          if (loadResult.isFailure) {
            return@async Result.failure<PositionAnalysis>(
              loadResult.exceptionOrNull()
                ?: PositionAnalysisException.EngineUnavailableException("Motor indisponível.")
            )
          }

          val rawOutput =
            try {
              transport.analyze(
                fen = normalizedFen,
                depth = config.depth,
                movetimeMs = config.timeLimitMs.toInt(),
                hashMb = config.hashMb,
                requestToken = token,
              )
            } catch (ce: CancellationException) {
              throw ce
            } catch (t: Throwable) {
              return@async Result.failure(
                PositionAnalysisException.EngineUnavailableException(
                  "Erro ao executar análise offline.",
                  t,
                )
              )
            }

          UciParser.parseAnalysisOutput(normalizedFen, rawOutput)
        }

      try {
        withTimeout(config.timeLimitMs + timeoutSlackMs) {
          searchJob.await()
        }
      } catch (_: TimeoutCancellationException) {
        transport.stop(token)
        searchJob.cancel()
        Result.failure(PositionAnalysisException.AnalysisTimeoutException(config.timeLimitMs))
      } catch (ce: CancellationException) {
        transport.stop(token)
        searchJob.cancel()
        throw ce
      } finally {
        activeToken.compareAndSet(token, 0L)
      }
    }
  }

  override fun cancel() {
    val token = activeToken.get()
    val stopToken = if (token > 0L) token else requestCounter.get()
    if (stopToken > 0L) {
      transport.stop(stopToken)
    }
  }

  override fun release() {
    cancel()
    maintenanceScope.launch {
      transport.clearMemory(IDLE_HASH_MB)
    }
  }

  companion object {
    private const val IDLE_HASH_MB = 1
    private const val DEFAULT_TIMEOUT_SLACK_MS = 1_500L

    private val DEFAULT_DISPATCHER: CoroutineDispatcher by lazy {
      Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "stockfish-analyzer").apply { isDaemon = true }
      }.asCoroutineDispatcher()
    }
  }
}

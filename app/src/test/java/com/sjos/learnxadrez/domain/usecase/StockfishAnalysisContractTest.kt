package com.sjos.learnxadrez.domain.usecase

import com.sjos.learnxadrez.data.catalog.OpeningCatalog
import com.sjos.learnxadrez.data.engine.StockfishPositionAnalyzer
import com.sjos.learnxadrez.data.engine.StockfishTransport
import com.sjos.learnxadrez.data.engine.UciParser
import com.sjos.learnxadrez.domain.chess.ChessEngine
import com.sjos.learnxadrez.domain.chess.FenValidator
import com.sjos.learnxadrez.domain.model.AnalysisConfig
import com.sjos.learnxadrez.domain.model.BestMove
import com.sjos.learnxadrez.domain.model.EngineEvaluation
import com.sjos.learnxadrez.domain.model.PieceType
import com.sjos.learnxadrez.domain.model.PositionAnalysisException
import com.sjos.learnxadrez.domain.model.Square
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StockfishAnalysisContractTest {

  @Test
  fun `fen validator accepts starting position and all catalog openings`() {
    assertTrue(FenValidator.validateAndNormalize(ChessEngine.STARTING_FEN).isSuccess)
    for (opening in OpeningCatalog.openings) {
      assertTrue(
        "Opening ${opening.id} startingFen must validate",
        FenValidator.validateAndNormalize(opening.startingFen).isSuccess,
      )
      for (step in opening.mainLineSteps + opening.checkmateLineSteps) {
        assertTrue(
          "Step ${step.san} fenAfter in ${opening.id} must validate",
          FenValidator.validateAndNormalize(step.fenAfter).isSuccess,
        )
      }
      for (card in opening.flashCards) {
        assertTrue(
          "Card ${card.id} fen must validate",
          FenValidator.validateAndNormalize(card.fen).isSuccess,
        )
      }
    }
  }

  @Test
  fun `fen validator rejects malformed positions and strips impossible castling rights`() {
    assertTrue(FenValidator.validateAndNormalize("").isFailure)
    assertTrue(FenValidator.validateAndNormalize("8/8/8/8/8/8/8/8 w - - 0 1").isFailure)
    assertTrue(FenValidator.validateAndNormalize("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR x - - 0 1").isFailure)
    assertTrue(FenValidator.validateAndNormalize("Pnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w - - 0 1").isFailure)

    // Castling flag K without white rook on h1 gets safely stripped to '-'
    val stripped =
      FenValidator.validateAndNormalize("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBN1 w K - 0 1")
    assertTrue(stripped.isSuccess)
    assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBN1 w - - 0 1", stripped.getOrThrow())
  }

  @Test
  fun `uci parser parses centipawns and normalizes perspective for white and black`() {
    val whiteUci =
      """
      info depth 10 seldepth 14 multipv 1 score cp 42 nodes 1234 nps 50000 pv e2e4 e7e5
      bestmove e2e4 ponder e7e5
      """
        .trimIndent()

    val whiteParsed = UciParser.parseAnalysisOutput(ChessEngine.STARTING_FEN, whiteUci).getOrThrow()
    assertEquals(42, whiteParsed.evaluation.centipawns)
    assertNull(whiteParsed.evaluation.mateInMoves)
    assertEquals(10, whiteParsed.depth)
    assertEquals(Square.fromAlgebraic("e2"), whiteParsed.bestMove?.from)
    assertEquals(Square.fromAlgebraic("e4"), whiteParsed.bestMove?.to)

    // Black to move: engine reports +135 from Black's POV -> -135 from White's POV
    val blackFen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 2"
    val blackUci =
      """
      info depth 8 score cp 135 pv d7d5 e4d5
      bestmove d7d5 ponder e4d5
      """
        .trimIndent()
    val blackParsed = UciParser.parseAnalysisOutput(blackFen, blackUci).getOrThrow()
    assertEquals(-135, blackParsed.evaluation.centipawns)
    assertEquals("d7d5", blackParsed.bestMove?.uci)
  }

  @Test
  fun `uci parser parses mate scores promotion and actual terminal positions`() {
    val blackMateFen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4"
    val mateUci =
      """
      info depth 6 score mate 1 pv h5f7
      bestmove h5f7
      """
        .trimIndent()
    val mateResult = UciParser.parseAnalysisOutput(blackMateFen, mateUci).getOrThrow()
    assertEquals(1, mateResult.evaluation.mateInMoves)
    assertEquals("h5f7", mateResult.bestMove?.uci)

    // A mate score is reported from the side-to-move perspective, then normalized to White.
    val blackToMoveFen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 2"
    val blackMate =
      UciParser.parseAnalysisOutput(
        blackToMoveFen,
        "info depth 7 score mate 2 pv d7d5\nbestmove d7d5",
      ).getOrThrow()
    assertEquals(-2, blackMate.evaluation.mateInMoves)

    val promoMove = UciParser.parseUciMove("e7e8q")
    assertNotNull(promoMove)
    assertEquals(PieceType.QUEEN, promoMove?.promotion)

    // bestmove (none) is meaningful only for a terminal position, not the initial board.
    val checkmateFen = "7k/6Q1/5K2/8/8/8/8/8 b - - 0 1"
    val stalemateFen = "7k/5Q2/6K1/8/8/8/8/8 b - - 0 1"
    for (terminalFen in listOf(checkmateFen, stalemateFen)) {
      assertTrue("Terminal fixture must be a structurally valid FEN", FenValidator.validateAndNormalize(terminalFen).isSuccess)
      val terminal = UciParser.parseAnalysisOutput(terminalFen, "bestmove (none)").getOrThrow()
      assertNull(terminal.bestMove)
      assertEquals(0, terminal.evaluation.centipawns)
    }
  }

  @Test
  fun `uci parser handles bound scores exact scores and incomplete output`() {
    val boundOnly =
      UciParser.parseAnalysisOutput(
        ChessEngine.STARTING_FEN,
        "info depth 9 score cp 45 lowerbound pv e2e4\nbestmove e2e4",
      ).getOrThrow()
    assertEquals(45, boundOnly.evaluation.centipawns)
    assertEquals(9, boundOnly.depth)

    val exactPreferred =
      UciParser.parseAnalysisOutput(
        ChessEngine.STARTING_FEN,
        "info depth 9 score cp 45 lowerbound pv e2e4\n" +
          "info depth 10 score cp 30 pv e2e4\n" +
          "bestmove e2e4",
      ).getOrThrow()
    assertEquals(30, exactPreferred.evaluation.centipawns)
    assertEquals(10, exactPreferred.depth)

    assertTrue(UciParser.parseAnalysisOutput(ChessEngine.STARTING_FEN, "  ").isFailure)
    assertTrue(
      UciParser.parseAnalysisOutput(
        ChessEngine.STARTING_FEN,
        "info depth 8 nodes 1200 pv e2e4",
      ).isFailure,
    )
  }

  @Test
  fun `uci move parser rejects malformed coordinates and promotion suffixes`() {
    assertNull(UciParser.parseUciMove("z9z1"))
    assertNull(UciParser.parseUciMove("e2e4x"))
    assertNull(UciParser.parseUciMove("e7e8k"))
  }

  @Test
  fun `fen validator applies omitted field defaults and rejects malformed counters and en passant`() {
    assertEquals(
      "${ChessEngine.STARTING_FEN.substringBefore(" w ")} w - - 0 1",
      FenValidator.validateAndNormalize("${ChessEngine.STARTING_FEN.substringBefore(" w ")} w").getOrThrow(),
    )
    val boardAndTurn = ChessEngine.STARTING_FEN.substringBefore(" w ") + " w"
    assertTrue(FenValidator.validateAndNormalize("$boardAndTurn - e4 0 1").isFailure)
    assertTrue(FenValidator.validateAndNormalize("$boardAndTurn - - -1 1").isFailure)
    assertTrue(FenValidator.validateAndNormalize("$boardAndTurn - - 0 0").isFailure)
    assertTrue(FenValidator.validateAndNormalize("$boardAndTurn X - 0 1").isFailure)
  }

  @Test
  fun `evaluation formatter produces beginner friendly Portuguese strings`() {
    assertEquals(
      "Posição equilibrada (+0,2)",
      EvaluationFormatter.formatEvaluationPt(EngineEvaluation(centipawns = 20, depth = 10)),
    )
    assertEquals(
      "Vantagem branca (+1,2)",
      EvaluationFormatter.formatEvaluationPt(EngineEvaluation(centipawns = 120, depth = 10)),
    )
    assertEquals(
      "Vantagem preta (-1,5)",
      EvaluationFormatter.formatEvaluationPt(EngineEvaluation(centipawns = -150, depth = 10)),
    )
    assertEquals(
      "Mate em 2 para as Brancas",
      EvaluationFormatter.formatEvaluationPt(EngineEvaluation(mateInMoves = 2, depth = 10)),
    )
    assertEquals(
      "Mate em 3 para as Pretas",
      EvaluationFormatter.formatEvaluationPt(EngineEvaluation(mateInMoves = -3, depth = 10)),
    )
    val board = ChessEngine.parseFen(ChessEngine.STARTING_FEN)
    assertEquals(
      "Peão: e2 → e4",
      EvaluationFormatter.formatBestMovePt(
        BestMove(Square.fromAlgebraic("e2"), Square.fromAlgebraic("e4"), "e2e4"),
        board,
      ),
    )
  }

  @Test
  fun `evaluate and bestMove use cases return success off main thread for valid FEN`() = runBlocking {
    val workerThreadName = AtomicReference<String>()
    val transport =
      object : StockfishTransport {
        override fun ensureLoaded(hashMb: Int, threads: Int) = Result.success(Unit)

        override fun analyze(
          fen: String,
          depth: Int,
          movetimeMs: Int,
          hashMb: Int,
          requestToken: Long,
        ): String {
          workerThreadName.set(Thread.currentThread().name)
          return """
            info depth 10 score cp 35 pv e2e4 e7e5
            bestmove e2e4 ponder e7e5
          """
            .trimIndent()
        }

        override fun stop(requestToken: Long) = Unit

        override fun clearMemory(idleHashMb: Int) = Unit
      }

    val analyzer = StockfishPositionAnalyzer(transport = transport)
    val evalUseCase = EvaluatePositionUseCase(analyzer)
    val bestMoveUseCase = BestMoveUseCase(analyzer)

    val evalResult = evalUseCase(ChessEngine.STARTING_FEN)
    val moveResult = bestMoveUseCase(ChessEngine.STARTING_FEN)

    assertTrue(evalResult.isSuccess)
    assertEquals(35, evalResult.getOrThrow().centipawns)
    assertTrue(moveResult.isSuccess)
    assertEquals("e2e4", moveResult.getOrThrow().uci)
    assertTrue(
      "Must execute on dedicated stockfish worker thread, was ${workerThreadName.get()}",
      workerThreadName.get()?.startsWith("stockfish-analyzer") == true,
    )
  }

  @Test
  fun `invalid FEN fails fast without calling engine`() = runBlocking {
    val transportCalls = AtomicInteger(0)
    val transport =
      object : StockfishTransport {
        override fun ensureLoaded(hashMb: Int, threads: Int): Result<Unit> {
          transportCalls.incrementAndGet()
          return Result.success(Unit)
        }

        override fun analyze(
          fen: String,
          depth: Int,
          movetimeMs: Int,
          hashMb: Int,
          requestToken: Long,
        ): String {
          transportCalls.incrementAndGet()
          return ""
        }

        override fun stop(requestToken: Long) = Unit

        override fun clearMemory(idleHashMb: Int) = Unit
      }

    val useCase = AnalyzePositionUseCase(StockfishPositionAnalyzer(transport = transport))
    val result = useCase("not-a-valid-fen")

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is PositionAnalysisException.InvalidFenException)
    assertEquals(0, transportCalls.get())
  }

  @Test
  fun `transport load failure returns safe failure without crashing`() = runBlocking {
    val failingTransport =
      object : StockfishTransport {
        override fun ensureLoaded(hashMb: Int, threads: Int): Result<Unit> =
          Result.failure(
            PositionAnalysisException.EngineUnavailableException(
              "Motor indisponível.",
              UnsatisfiedLinkError("dlopen failed"),
            )
          )

        override fun analyze(
          fen: String,
          depth: Int,
          movetimeMs: Int,
          hashMb: Int,
          requestToken: Long,
        ): String = ""

        override fun stop(requestToken: Long) = Unit

        override fun clearMemory(idleHashMb: Int) = Unit
      }

    val useCase = EvaluatePositionUseCase(StockfishPositionAnalyzer(transport = failingTransport))
    val result = useCase(ChessEngine.STARTING_FEN)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is PositionAnalysisException.EngineUnavailableException)
  }

  @Test
  fun `cancelling analysis invokes stop and aborts cleanly`() = runBlocking {
    val startedLatch = CountDownLatch(1)
    val stopCalled = AtomicBoolean(false)
    // Keep the transport blocked until coroutine cancellation has been requested.
    // Otherwise stop() can release analyze() and let the job finish before job.cancel().
    val analysisReleaseLatch = CountDownLatch(1)

    val blockingTransport =
      object : StockfishTransport {
        override fun ensureLoaded(hashMb: Int, threads: Int) = Result.success(Unit)

        override fun analyze(
          fen: String,
          depth: Int,
          movetimeMs: Int,
          hashMb: Int,
          requestToken: Long,
        ): String {
          startedLatch.countDown()
          analysisReleaseLatch.await(2, TimeUnit.SECONDS)
          return "CANCELLED"
        }

        override fun stop(requestToken: Long) {
          stopCalled.set(true)
        }

        override fun clearMemory(idleHashMb: Int) = Unit
      }

    val analyzer = StockfishPositionAnalyzer(transport = blockingTransport)
    val useCase = AnalyzePositionUseCase(analyzer)

    val job = async(Dispatchers.Default) { useCase(ChessEngine.STARTING_FEN) }
    assertTrue(startedLatch.await(2, TimeUnit.SECONDS))
    useCase.cancel()
    job.cancel()
    analysisReleaseLatch.countDown()

    var caughtCancel = false
    try {
      job.await()
    } catch (_: CancellationException) {
      caughtCancel = true
    }

    assertTrue(stopCalled.get())
    assertTrue(caughtCancel)
  }

  @Test
  fun `timeout returns AnalysisTimeoutException and calls stop`() = runBlocking {
    val stopCalled = AtomicBoolean(false)
    val stopLatch = CountDownLatch(1)

    val slowTransport =
      object : StockfishTransport {
        override fun ensureLoaded(hashMb: Int, threads: Int) = Result.success(Unit)

        override fun analyze(
          fen: String,
          depth: Int,
          movetimeMs: Int,
          hashMb: Int,
          requestToken: Long,
        ): String {
          stopLatch.await(2, TimeUnit.SECONDS)
          return "CANCELLED"
        }

        override fun stop(requestToken: Long) {
          stopCalled.set(true)
          stopLatch.countDown()
        }

        override fun clearMemory(idleHashMb: Int) = Unit
      }

    val analyzer =
      StockfishPositionAnalyzer(
        transport = slowTransport,
        timeoutSlackMs = 40L,
      )
    val useCase = AnalyzePositionUseCase(analyzer)
    val result =
      useCase(
        fen = ChessEngine.STARTING_FEN,
        config = AnalysisConfig(depth = 6, timeLimitMs = 60L, hashMb = 4),
      )

    delay(20)
    assertFalse(result.isSuccess)
    assertTrue(result.exceptionOrNull() is PositionAnalysisException.AnalysisTimeoutException)
    assertTrue(stopCalled.get())
  }

  @Test
  fun `release clears engine memory with the idle hash budget`() {
    val cleared = CountDownLatch(1)
    val clearedHashMb = AtomicInteger(-1)
    val transport =
      object : StockfishTransport {
        override fun ensureLoaded(hashMb: Int, threads: Int) = Result.success(Unit)
        override fun analyze(fen: String, depth: Int, movetimeMs: Int, hashMb: Int, requestToken: Long) = ""
        override fun stop(requestToken: Long) = Unit
        override fun clearMemory(idleHashMb: Int) {
          clearedHashMb.set(idleHashMb)
          cleared.countDown()
        }
      }

    StockfishPositionAnalyzer(transport = transport).release()

    assertTrue("release should schedule memory cleanup", cleared.await(2, TimeUnit.SECONDS))
    assertEquals(1, clearedHashMb.get())
  }

  @Test
  fun `50 sequential analyses keep JVM heap delta bounded`() = runBlocking {
    val transport =
      object : StockfishTransport {
        override fun ensureLoaded(hashMb: Int, threads: Int) = Result.success(Unit)

        override fun analyze(
          fen: String,
          depth: Int,
          movetimeMs: Int,
          hashMb: Int,
          requestToken: Long,
        ): String = "info depth 10 score cp 25 pv e2e4\nbestmove e2e4"

        override fun stop(requestToken: Long) = Unit

        override fun clearMemory(idleHashMb: Int) = Unit
      }
    val useCase = AnalyzePositionUseCase(StockfishPositionAnalyzer(transport = transport))

    // Warmup
    repeat(5) { useCase(ChessEngine.STARTING_FEN) }
    System.gc()
    val runtime = Runtime.getRuntime()
    val beforeUsedBytes = runtime.totalMemory() - runtime.freeMemory()

    repeat(50) {
      val res = useCase(ChessEngine.STARTING_FEN)
      assertTrue(res.isSuccess)
    }

    System.gc()
    val afterUsedBytes = runtime.totalMemory() - runtime.freeMemory()
    val deltaMb = (afterUsedBytes - beforeUsedBytes) / (1024.0 * 1024.0)
    println("STOCKFISH_JVM_HEAP_DELTA_50_ANALYSES_MB=${String.format(java.util.Locale.US, "%.3f", deltaMb)}")
    assertTrue("Heap growth across 50 analyses should stay under 8 MB, was $deltaMb MB", deltaMb < 8.0)
  }
}

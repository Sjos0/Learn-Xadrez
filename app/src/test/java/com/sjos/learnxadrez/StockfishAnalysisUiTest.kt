package com.sjos.learnxadrez

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.data.local.LearnXadrezDatabase
import com.sjos.learnxadrez.domain.engine.ChessPositionAnalyzer
import com.sjos.learnxadrez.domain.model.AnalysisConfig
import com.sjos.learnxadrez.domain.model.BestMove
import com.sjos.learnxadrez.domain.model.EngineEvaluation
import com.sjos.learnxadrez.domain.model.PositionAnalysis
import com.sjos.learnxadrez.domain.model.PositionAnalysisException
import com.sjos.learnxadrez.domain.model.Square
import com.sjos.learnxadrez.domain.usecase.AnalyzePositionUseCase
import com.sjos.learnxadrez.ui.screens.FlashCardScreen
import com.sjos.learnxadrez.ui.screens.OpeningDetailScreen
import com.sjos.learnxadrez.ui.theme.LearnXadrezTheme
import com.sjos.learnxadrez.ui.viewmodel.AppViewModelFactory
import com.sjos.learnxadrez.ui.viewmodel.FlashCardViewModel
import com.sjos.learnxadrez.ui.viewmodel.OpeningDetailViewModel
import com.sjos.learnxadrez.ui.viewmodel.PositionAnalysisUiState
import java.lang.ref.WeakReference
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class StockfishAnalysisUiTest {

  @get:Rule val composeTestRule = createComposeRule()

  private fun createInMemoryDb(): LearnXadrezDatabase {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directExecutor = Executor { it.run() }
    return Room.inMemoryDatabaseBuilder(context, LearnXadrezDatabase::class.java)
      .allowMainThreadQueries()
      .setQueryExecutor(directExecutor)
      .setTransactionExecutor(directExecutor)
      .build()
  }

  private fun waitForTag(tag: String) {
    composeTestRule.waitUntil(timeoutMillis = 5000) {
      shadowOf(Looper.getMainLooper()).idle()
      composeTestRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    }
  }

  @Test
  fun `opening detail Analisar button displays evaluation and cancels on step change`() {
    val db = createInMemoryDb()
    val cancelled = AtomicBoolean(false)
    val fakeAnalyzer =
      object : ChessPositionAnalyzer {
        override suspend fun analyze(fen: String, config: AnalysisConfig): Result<PositionAnalysis> {
          return Result.success(
            PositionAnalysis(
              fen = fen,
              evaluation = EngineEvaluation(centipawns = 80, depth = 10),
              bestMove =
                BestMove(
                  from = Square.fromAlgebraic("e2"),
                  to = Square.fromAlgebraic("e4"),
                  uci = "e2e4",
                ),
              depth = 10,
            )
          )
        }

        override fun cancel() {
          cancelled.set(true)
        }

        override fun release() = Unit
      }

    try {
      val repo = ChessStudyRepository(db.dao())
      val viewModel =
        OpeningDetailViewModel(
          openingId = "italiana",
          repository = repo,
          analyzePositionUseCase = AnalyzePositionUseCase(fakeAnalyzer),
        )

      composeTestRule.setContent {
        LearnXadrezTheme {
          val state = viewModel.uiState.collectAsStateWithLifecycle().value
          OpeningDetailScreen(
            uiState = state,
            onBack = {},
            onSelectLineMode = viewModel::setLineMode,
            onStepTo = viewModel::goToStep,
            onStepForward = viewModel::stepForward,
            onStepBackward = viewModel::stepBackward,
            onBoardMove = viewModel::tryBoardMove,
            onMarkTheoryCompleted = viewModel::markTheoryCompleted,
            onStartFlashCards = {},
            onDismissToast = viewModel::dismissToast,
            onAnalyzePosition = viewModel::analyzeCurrentPosition,
            onCancelAnalysis = viewModel::cancelAnalysis,
          )
        }
      }

      waitForTag("detail_analyze_button")
      composeTestRule.onNodeWithTag("detail_analyze_button").performScrollTo().performClick()
      waitForTag("detail_analysis_card")

      composeTestRule.onNodeWithText("Vantagem branca (+0,8)").assertIsDisplayed()
      composeTestRule.onNodeWithText("Melhor lance: Peão: e2 → e4").assertIsDisplayed()

      // Stepping forward cancels active/shown analysis cleanly
      composeTestRule.onNodeWithTag("step_next_btn").performScrollTo().performClick()
      composeTestRule.waitForIdle()
      assertTrue(cancelled.get())
      assertTrue(viewModel.uiState.value.analysisState is PositionAnalysisUiState.Idle)
    } finally {
      db.close()
    }
  }

  @Test
  fun `opening detail handles engine unavailability without crashing and cancels loading`() {
    val db = createInMemoryDb()
    val pending = CompletableDeferred<Result<PositionAnalysis>>()
    val cancelCount = AtomicInteger(0)
    val failNext = AtomicBoolean(false)

    val analyzer =
      object : ChessPositionAnalyzer {
        override suspend fun analyze(fen: String, config: AnalysisConfig): Result<PositionAnalysis> {
          return if (failNext.get()) {
            Result.failure(PositionAnalysisException.EngineUnavailableException("Motor offline indisponível."))
          } else {
            pending.await()
          }
        }

        override fun cancel() {
          cancelCount.incrementAndGet()
        }

        override fun release() = Unit
      }

    try {
      val repo = ChessStudyRepository(db.dao())
      val viewModel =
        OpeningDetailViewModel(
          openingId = "italiana",
          repository = repo,
          analyzePositionUseCase = AnalyzePositionUseCase(analyzer),
        )

      composeTestRule.setContent {
        LearnXadrezTheme {
          val state = viewModel.uiState.collectAsStateWithLifecycle().value
          OpeningDetailScreen(
            uiState = state,
            onBack = {},
            onSelectLineMode = viewModel::setLineMode,
            onStepTo = viewModel::goToStep,
            onStepForward = viewModel::stepForward,
            onStepBackward = viewModel::stepBackward,
            onBoardMove = viewModel::tryBoardMove,
            onMarkTheoryCompleted = viewModel::markTheoryCompleted,
            onStartFlashCards = {},
            onDismissToast = viewModel::dismissToast,
            onAnalyzePosition = viewModel::analyzeCurrentPosition,
            onCancelAnalysis = viewModel::cancelAnalysis,
          )
        }
      }

      waitForTag("detail_analyze_button")
      composeTestRule.onNodeWithTag("detail_analyze_button").performScrollTo().performClick()
      waitForTag("detail_cancel_analysis_button")
      composeTestRule.onNodeWithTag("detail_cancel_analysis_button").performClick()
      composeTestRule.waitForIdle()

      assertTrue(cancelCount.get() >= 1)
      assertTrue(viewModel.uiState.value.analysisState is PositionAnalysisUiState.Idle)

      // Trigger failure state and verify safe error banner renders
      failNext.set(true)
      composeTestRule.onNodeWithTag("detail_analyze_button").performScrollTo().performClick()
      waitForTag("detail_analysis_card")
      composeTestRule.onNodeWithText("Motor offline indisponível.").assertIsDisplayed()
    } finally {
      pending.cancel()
      db.close()
    }
  }

  @Test
  fun `flashcard wrong move offers Ver avaliacao and displays evaluation`() {
    val db = createInMemoryDb()
    val fakeAnalyzer =
      object : ChessPositionAnalyzer {
        override suspend fun analyze(fen: String, config: AnalysisConfig): Result<PositionAnalysis> {
          return Result.success(
            PositionAnalysis(
              fen = fen,
              evaluation = EngineEvaluation(centipawns = 45, depth = 9),
              bestMove =
                BestMove(
                  from = Square.fromAlgebraic("f1"),
                  to = Square.fromAlgebraic("c4"),
                  uci = "f1c4",
                ),
              depth = 9,
            )
          )
        }

        override fun cancel() = Unit

        override fun release() = Unit
      }

    try {
      val repo = ChessStudyRepository(db.dao())
      val viewModel =
        FlashCardViewModel(
          openingId = "italiana",
          repository = repo,
          analyzePositionUseCase = AnalyzePositionUseCase(fakeAnalyzer),
        )

      composeTestRule.setContent {
        LearnXadrezTheme {
          val state = viewModel.uiState.collectAsStateWithLifecycle().value
          FlashCardScreen(
            uiState = state,
            onBack = {},
            onMoveAttempt = viewModel::onMoveAttempt,
            onNextCard = viewModel::nextCard,
            onRestart = viewModel::restartSession,
            onAnalyzeWrongCard = viewModel::analyzeWrongCardPosition,
            onCancelAnalysis = viewModel::cancelAnalysis,
          )
        }
      }

      waitForTag("flashcard_prompt_card")
      // Card 1 in Italiana expects e2 -> e4 (1. e4); play wrong legal move e2 -> e3
      viewModel.onMoveAttempt(Square.fromAlgebraic("e2"), Square.fromAlgebraic("e3"))
      waitForTag("flashcard_analyze_button")

      composeTestRule.onNodeWithTag("flashcard_analyze_button").performScrollTo().performClick()
      waitForTag("flashcard_analysis_card")
      composeTestRule.onNodeWithText("Vantagem branca (+0,5)").assertIsDisplayed()

      // Moving to next card resets analysis state
      composeTestRule.onNodeWithTag("flashcard_next_button").performScrollTo().performClick()
      composeTestRule.waitForIdle()
      assertTrue(viewModel.uiState.value.analysisState is PositionAnalysisUiState.Idle)
    } finally {
      db.close()
    }
  }

  @Test
  fun `viewmodels using singleton analyzer are garbage collected after onCleared`() {
    val db = createInMemoryDb()
    val released = AtomicInteger(0)
    val singletonAnalyzer =
      object : ChessPositionAnalyzer {
        override suspend fun analyze(fen: String, config: AnalysisConfig): Result<PositionAnalysis> {
          return Result.failure(PositionAnalysisException.EngineUnavailableException("stub"))
        }

        override fun cancel() = Unit

        override fun release() {
          released.incrementAndGet()
        }
      }

    try {
      val repo = ChessStudyRepository(db.dao())
      fun createAndClear(): Pair<WeakReference<OpeningDetailViewModel>, WeakReference<FlashCardViewModel>> {
        val store = ViewModelStore()
        val provider =
          ViewModelProvider(
            store,
            AppViewModelFactory(
              repository = repo,
              openingId = "italiana",
              positionAnalyzer = singletonAnalyzer,
            ),
          )
        val detailRef = WeakReference(provider[OpeningDetailViewModel::class.java])
        val cardsRef = WeakReference(provider[FlashCardViewModel::class.java])
        shadowOf(Looper.getMainLooper()).idle()
        store.clear()
        shadowOf(Looper.getMainLooper()).idle()
        return detailRef to cardsRef
      }

      val (detailRef, cardsRef) = createAndClear()
      repeat(6) {
        System.gc()
        Thread.sleep(25)
      }
      assertTrue(released.get() >= 2)
      assertNull(detailRef.get())
      assertNull(cardsRef.get())
    } finally {
      db.close()
    }
  }
}

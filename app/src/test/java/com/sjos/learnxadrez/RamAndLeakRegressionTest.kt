package com.sjos.learnxadrez

import android.content.Context
import android.os.Looper
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sjos.learnxadrez.data.catalog.OpeningCatalog
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.data.local.LearnXadrezDatabase
import com.sjos.learnxadrez.domain.chess.ChessEngine
import com.sjos.learnxadrez.domain.model.ChessPiece
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.PieceType
import com.sjos.learnxadrez.domain.model.Square
import com.sjos.learnxadrez.ui.LearnXadrezApp
import com.sjos.learnxadrez.ui.components.ChessPieceDrawCache
import com.sjos.learnxadrez.ui.components.InteractiveChessBoard
import com.sjos.learnxadrez.ui.components.drawChessPiece
import com.sjos.learnxadrez.ui.theme.LearnXadrezTheme
import com.sjos.learnxadrez.ui.viewmodel.AppViewModelFactory
import com.sjos.learnxadrez.ui.viewmodel.FlashCardViewModel
import com.sjos.learnxadrez.ui.viewmodel.OpeningDetailViewModel
import java.lang.ref.WeakReference
import java.util.concurrent.Executor
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class RamAndLeakRegressionTest {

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
  fun `square flyweight and catalog lookup and repository singleton reuse instances`() {
    assertSame(Square.of(4, 1), Square.fromAlgebraic("e2"))
    assertSame(Square.of(4, 3), Square.fromAlgebraic("e4"))
    assertSame(OpeningCatalog.openings.first(), OpeningCatalog.getById("italiana"))

    val context = ApplicationProvider.getApplicationContext<Context>()
    assertSame(
      LearnXadrezDatabase.getRepository(context),
      LearnXadrezDatabase.getRepository(context),
    )
  }

  @Test
  fun `long flashcard history is bounded to MAX_ATTEMPT_HISTORY newest rows`() = runBlocking {
    val db = createInMemoryDb()
    try {
      val repo = ChessStudyRepository(db.dao())
      repeat(80) { idx ->
        repo.recordFlashCardAttempt(
          openingId = "italiana",
          cardId = "card_$idx",
          isCorrect = idx % 2 == 0,
          playedMove = "e2->e4",
          cardPoints = 20,
        )
      }
      val keptCardIds = mutableListOf<String>()
      db.openHelper.readableDatabase
        .query("SELECT cardId FROM flashcard_attempts ORDER BY id ASC")
        .use { cursor ->
          while (cursor.moveToNext()) {
            keptCardIds.add(cursor.getString(0))
          }
        }
      assertEquals(ChessStudyRepository.MAX_ATTEMPT_HISTORY, keptCardIds.size)
      assertEquals("card_30", keptCardIds.first())
      assertEquals("card_79", keptCardIds.last())
    } finally {
      db.close()
    }
  }

  @Test
  fun `progress flows do not re-emit on user_profile only updates`() = runBlocking {
    val db = createInMemoryDb()
    try {
      val repo = ChessStudyRepository(db.dao())
      val listEmissions = mutableListOf<Int>()
      val singleEmissions = mutableListOf<Boolean>()
      val listJob = launch {
        repo.observeOpeningsWithProgress().take(2).collect { listEmissions.add(it.size) }
      }
      val singleJob = launch {
        repo.observeOpeningWithProgress("italiana").take(2).collect {
          singleEmissions.add(it?.progress?.theoryCompleted == true)
        }
      }
      yield()
      shadowOf(Looper.getMainLooper()).idle()
      yield()

      // Profile-only update should not trigger either opening progress Flow
      repo.completeOnboarding()
      yield()
      shadowOf(Looper.getMainLooper()).idle()
      yield()
      assertEquals(1, listEmissions.size)
      assertEquals(1, singleEmissions.size)

      // Actual opening progress update triggers the second emission
      repo.markOpeningStudied("italiana", markTheoryCompleted = true)
      yield()
      shadowOf(Looper.getMainLooper()).idle()
      listJob.join()
      singleJob.join()
      assertEquals(listOf(6, 6), listEmissions)
      assertEquals(listOf(false, true), singleEmissions)
    } finally {
      db.close()
    }
  }

  @Test
  fun `piece draw cache renders all piece types across multiple square sizes via LRU`() {
    val cache = ChessPieceDrawCache()
    val drawScope = androidx.compose.ui.graphics.drawscope.CanvasDrawScope()
    val density = androidx.compose.ui.unit.Density(2f)
    val size = androidx.compose.ui.geometry.Size(512f, 512f)
    val sizes = listOf(128f, 151.04f, 96f, 113.28f, 128f)

    sizes.forEach { sqSize ->
      val canvas = androidx.compose.ui.graphics.Canvas(android.graphics.Canvas())
      drawScope.draw(density, androidx.compose.ui.unit.LayoutDirection.Ltr, canvas, size) {
        PieceColor.entries.forEach { color ->
          PieceType.entries.forEach { type ->
            drawChessPiece(
              piece = ChessPiece(type, color),
              topLeft = Offset.Zero,
              squareSize = sqSize,
              alpha = if (sqSize > 140f) 1f else 0.32f,
              cache = cache,
            )
          }
        }
      }
    }
  }

  private fun createAndClearViewModels(
    repo: ChessStudyRepository
  ): Pair<WeakReference<OpeningDetailViewModel>, WeakReference<FlashCardViewModel>> {
    val store = ViewModelStore()
    val provider =
      ViewModelProvider(store, AppViewModelFactory(repository = repo, openingId = "italiana"))
    val detailRef = WeakReference(provider[OpeningDetailViewModel::class.java])
    val cardsRef = WeakReference(provider[FlashCardViewModel::class.java])
    shadowOf(Looper.getMainLooper()).idle()
    store.clear()
    shadowOf(Looper.getMainLooper()).idle()
    return detailRef to cardsRef
  }

  @Test
  fun `cleared ViewModels are garbage collected without repository retention`() {
    val db = createInMemoryDb()
    try {
      val repo = ChessStudyRepository(db.dao())
      val (detailRef, cardsRef) = createAndClearViewModels(repo)

      repeat(6) {
        System.gc()
        Thread.sleep(25)
      }
      assertNull("OpeningDetailViewModel should be GC'd after store.clear()", detailRef.get())
      assertNull("FlashCardViewModel should be GC'd after store.clear()", cardsRef.get())
    } finally {
      db.close()
    }
  }

  @Test
  fun `10x navigation exit and reentry keeps backstack clean`() {
    val db = createInMemoryDb()
    try {
      val repo = ChessStudyRepository(db.dao())
      composeTestRule.setContent {
        LearnXadrezTheme {
          LearnXadrezApp(repository = repo)
        }
      }
      waitForTag("onboarding_skip_button")
      composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
      waitForTag("recommended_opening_card_study_btn")

      composeTestRule
        .onNodeWithTag("recommended_opening_card_study_btn")
        .performScrollTo()
        .performClick()
      waitForTag("detail_back_button")
      composeTestRule.onNodeWithTag("detail_back_button").performScrollTo().performClick()
      waitForTag("continue_opening_card_study_btn")

      repeat(10) {
        composeTestRule
          .onNodeWithTag("continue_opening_card_study_btn")
          .performScrollTo()
          .performClick()
        waitForTag("detail_start_flashcards_btn")
        composeTestRule
          .onNodeWithTag("detail_start_flashcards_btn")
          .performScrollTo()
          .performClick()
        waitForTag("flashcard_prompt_card")
        composeTestRule.onNodeWithTag("flashcard_back_button").performScrollTo().performClick()
        waitForTag("detail_back_button")
        composeTestRule.onNodeWithTag("detail_back_button").performScrollTo().performClick()
        waitForTag("continue_opening_card_study_btn")
      }
    } finally {
      db.close()
    }
  }

  @Test
  fun `board drag across 30 frames triggers move cleanly`() {
    val startState = ChessEngine.parseFen(ChessEngine.STARTING_FEN)
    var attemptedFrom: Square? = null
    var attemptedTo: Square? = null

    composeTestRule.setContent {
      LearnXadrezTheme {
        InteractiveChessBoard(
          boardState = startState,
          isFlipped = false,
          isInteractive = true,
          onMoveAttempt = { from, to ->
            attemptedFrom = from
            attemptedTo = to
          },
        )
      }
    }
    waitForTag("chess_board")
    composeTestRule.waitForIdle()

    val boardNode = composeTestRule.onNodeWithTag("chess_board")
    val bounds = boardNode.fetchSemanticsNode().boundsInRoot
    val e2Start = Offset(bounds.width * 0.5625f, bounds.height * 0.8125f)
    val totalDy = -(bounds.height * 0.25f)

    composeTestRule.mainClock.autoAdvance = false
    boardNode.performTouchInput { down(e2Start) }
    composeTestRule.mainClock.advanceTimeByFrame()
    shadowOf(Looper.getMainLooper()).idle()

    for (frame in 1..30) {
      val targetY = e2Start.y + (totalDy * frame / 30f)
      boardNode.performTouchInput { moveTo(Offset(e2Start.x, targetY)) }
      composeTestRule.mainClock.advanceTimeByFrame()
      shadowOf(Looper.getMainLooper()).idle()
    }

    boardNode.performTouchInput { up() }
    composeTestRule.mainClock.autoAdvance = true
    composeTestRule.waitForIdle()

    assertTrue(attemptedFrom == Square.of(4, 1))
    assertTrue(attemptedTo == Square.of(4, 3))
  }
}

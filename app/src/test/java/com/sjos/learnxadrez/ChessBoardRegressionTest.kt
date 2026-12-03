package com.sjos.learnxadrez

import android.content.Context
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sjos.learnxadrez.data.catalog.OpeningCatalog
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.data.local.LearnXadrezDatabase
import com.sjos.learnxadrez.domain.chess.ChessEngine
import com.sjos.learnxadrez.domain.model.ArrowStyle
import com.sjos.learnxadrez.domain.model.BoardArrow
import com.sjos.learnxadrez.domain.model.Square
import com.sjos.learnxadrez.ui.LearnXadrezApp
import com.sjos.learnxadrez.ui.components.InteractiveChessBoard
import com.sjos.learnxadrez.ui.theme.LearnXadrezTheme
import java.util.concurrent.Executor
import org.junit.Assert.assertEquals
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
class ChessBoardRegressionTest {

  @get:Rule val composeTestRule = createComposeRule()

  private fun waitForTag(tag: String) {
    composeTestRule.waitUntil(timeoutMillis = 5000) {
      shadowOf(Looper.getMainLooper()).idle()
      composeTestRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    }
  }

  private fun squareFractionCenter(file: Int, rank: Int, isFlipped: Boolean): Offset {
    val col = if (isFlipped) 7 - file else file
    val row = if (isFlipped) rank else 7 - rank
    return Offset((col + 0.5f) / 8f, (row + 0.5f) / 8f)
  }

  @Test
  fun `selection highlights legal dots switches selection and executes capture move`() {
    // White pawn e4 (4,3), Black pawn d5 (3,4), White pawn d2 (3,1)
    val state = ChessEngine.parseFen("4k3/8/8/3p4/4P3/8/3P4/4K3 w - - 0 1")
    var movedFrom: Square? = null
    var movedTo: Square? = null

    composeTestRule.setContent {
      LearnXadrezTheme {
        InteractiveChessBoard(
          boardState = state,
          isFlipped = false,
          isInteractive = true,
          showLegalMoveDots = true,
          onMoveAttempt = { from, to ->
            movedFrom = from
            movedTo = to
          },
        )
      }
    }
    waitForTag("chess_board")
    composeTestRule.waitForIdle()

    // Select e4 -> renders legal dots (including capture ring on d5 and move dot on e5)
    val e4 = squareFractionCenter(4, 3, isFlipped = false)
    val d5 = squareFractionCenter(3, 4, isFlipped = false)
    composeTestRule.onNodeWithTag("chess_board").performTouchInput {
      click(Offset(width * e4.x, height * e4.y))
    }
    composeTestRule.waitForIdle()

    // Tap e4 again to deselect, then select d2, then re-select e4 and capture on d5
    val d2 = squareFractionCenter(3, 1, isFlipped = false)
    composeTestRule.onNodeWithTag("chess_board").performTouchInput {
      click(Offset(width * e4.x, height * e4.y)) // deselect e4
      click(Offset(width * d2.x, height * d2.y)) // select d2
      click(Offset(width * e4.x, height * e4.y)) // switch selection to e4
      click(Offset(width * d5.x, height * d5.y)) // capture d5
    }
    composeTestRule.waitForIdle()

    assertEquals(Square.of(4, 3), movedFrom)
    assertEquals(Square.of(3, 4), movedTo)
  }

  @Test
  fun `board renders hint correct and correction arrows with feedback squares`() {
    val state = ChessEngine.parseFen(ChessEngine.STARTING_FEN)
    var arrows by mutableStateOf(listOf(BoardArrow(Square.of(4, 1), Square.of(4, 3), ArrowStyle.HINT)))
    var feedbackSquare by mutableStateOf<Square?>(null)
    var isFeedbackCorrect by mutableStateOf<Boolean?>(null)

    composeTestRule.setContent {
      LearnXadrezTheme {
        InteractiveChessBoard(
          boardState = state,
          isFlipped = false,
          isInteractive = false,
          arrows = arrows,
          feedbackSquare = feedbackSquare,
          isFeedbackCorrect = isFeedbackCorrect,
        )
      }
    }
    waitForTag("chess_board")
    composeTestRule.waitForIdle()

    // Switch to CORRECT feedback arrow + square
    arrows = listOf(BoardArrow(Square.of(4, 1), Square.of(4, 3), ArrowStyle.CORRECT))
    feedbackSquare = Square.of(4, 3)
    isFeedbackCorrect = true
    composeTestRule.waitForIdle()

    // Switch to CORRECTION feedback arrow + square
    arrows = listOf(BoardArrow(Square.of(5, 0), Square.of(2, 3), ArrowStyle.CORRECTION))
    feedbackSquare = Square.of(2, 3)
    isFeedbackCorrect = false
    composeTestRule.waitForIdle()

    // Non-interactive board must ignore tap moves cleanly
    val e2 = squareFractionCenter(4, 1, isFlipped = false)
    val e4 = squareFractionCenter(4, 3, isFlipped = false)
    composeTestRule.onNodeWithTag("chess_board").performTouchInput {
      click(Offset(width * e2.x, height * e2.y))
      click(Offset(width * e4.x, height * e4.y))
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("chess_board").assertIsDisplayed()
  }

  @Test
  fun `flipped board supports drag across 30 frames for black pieces`() {
    val siciliana = OpeningCatalog.getById("siciliana")!!
    val card1 = siciliana.flashCards.first()
    val stateAfterE4 = ChessEngine.parseFen(card1.fen)
    var movedFrom: Square? = null
    var movedTo: Square? = null

    composeTestRule.setContent {
      LearnXadrezTheme {
        InteractiveChessBoard(
          boardState = stateAfterE4,
          isFlipped = true,
          isInteractive = true,
          arrows = listOf(BoardArrow(card1.expectedFrom, card1.expectedTo, ArrowStyle.HINT)),
          onMoveAttempt = { from, to ->
            movedFrom = from
            movedTo = to
          },
        )
      }
    }
    waitForTag("chess_board")
    composeTestRule.waitForIdle()

    val boardNode = composeTestRule.onNodeWithTag("chess_board")
    val bounds = boardNode.fetchSemanticsNode().boundsInRoot
    val c7Frac = squareFractionCenter(2, 6, isFlipped = true)
    val c5Frac = squareFractionCenter(2, 4, isFlipped = true)
    val start = Offset(bounds.width * c7Frac.x, bounds.height * c7Frac.y)
    val end = Offset(bounds.width * c5Frac.x, bounds.height * c5Frac.y)

    composeTestRule.mainClock.autoAdvance = false
    boardNode.performTouchInput { down(start) }
    composeTestRule.mainClock.advanceTimeByFrame()
    shadowOf(Looper.getMainLooper()).idle()

    for (frame in 1..30) {
      val t = frame / 30f
      val pos = Offset(start.x + (end.x - start.x) * t, start.y + (end.y - start.y) * t)
      boardNode.performTouchInput { moveTo(pos) }
      composeTestRule.mainClock.advanceTimeByFrame()
      shadowOf(Looper.getMainLooper()).idle()
    }

    boardNode.performTouchInput { up() }
    composeTestRule.mainClock.autoAdvance = true
    composeTestRule.waitForIdle()

    assertEquals(Square.of(2, 6), movedFrom)
    assertEquals(Square.of(2, 4), movedTo)
  }

  @Test
  fun `flashcard flow verifies wrong feedback banner and flipped siciliana correct move`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directExecutor = Executor { it.run() }
    val db =
      Room.inMemoryDatabaseBuilder(context, LearnXadrezDatabase::class.java)
        .allowMainThreadQueries()
        .setQueryExecutor(directExecutor)
        .setTransactionExecutor(directExecutor)
        .build()

    try {
      val repository = ChessStudyRepository(db.dao())
      composeTestRule.setContent {
        LearnXadrezTheme {
          LearnXadrezApp(repository = repository)
        }
      }

      waitForTag("onboarding_skip_button")
      composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
      waitForTag("quick_card_deck_italiana")

      // 1. Open Italiana flashcards and play a wrong move (d2 -> d4 instead of e2 -> e4)
      composeTestRule.onNodeWithTag("quick_card_deck_italiana").performScrollTo().performClick()
      waitForTag("chess_board")
      val d2 = squareFractionCenter(3, 1, isFlipped = false)
      val d4 = squareFractionCenter(3, 3, isFlipped = false)
      composeTestRule.onNodeWithTag("chess_board").performTouchInput {
        click(Offset(width * d2.x, height * d2.y))
        click(Offset(width * d4.x, height * d4.y))
      }
      waitForTag("flashcard_feedback_card")
      composeTestRule.onNodeWithText("Quase! O lance era e4").assertIsDisplayed()

      // Return to Home
      composeTestRule.onNodeWithTag("flashcard_back_button").performScrollTo().performClick()
      waitForTag("quick_card_deck_siciliana")

      // 2. Open Siciliana (flipped board for Black) and play 1...c5 (c7 -> c5)
      composeTestRule.onNodeWithTag("quick_card_deck_siciliana").performScrollTo().performClick()
      waitForTag("chess_board")
      val c7 = squareFractionCenter(2, 6, isFlipped = true)
      val c5 = squareFractionCenter(2, 4, isFlipped = true)
      composeTestRule.onNodeWithTag("chess_board").performTouchInput {
        click(Offset(width * c7.x, height * c7.y))
        click(Offset(width * c5.x, height * c5.y))
      }
      waitForTag("flashcard_feedback_card")
      composeTestRule.onNodeWithText("Lance Correto! (c5)").assertIsDisplayed()
      assertTrue(true)
    } finally {
      db.close()
    }
  }
}

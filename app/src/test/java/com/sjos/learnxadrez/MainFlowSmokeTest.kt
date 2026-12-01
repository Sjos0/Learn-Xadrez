package com.sjos.learnxadrez

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.data.local.LearnXadrezDatabase
import com.sjos.learnxadrez.ui.LearnXadrezApp
import com.sjos.learnxadrez.ui.theme.LearnXadrezTheme
import java.util.concurrent.Executor
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class MainFlowSmokeTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `smoke test main flow Home to Teoria to Flash Card`() {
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

      // 1. Onboarding -> Home
      composeTestRule.waitUntil(timeoutMillis = 5000) {
        shadowOf(android.os.Looper.getMainLooper()).idle()
        composeTestRule
          .onAllNodesWithTag("onboarding_skip_button")
          .fetchSemanticsNodes()
          .isNotEmpty()
      }
      composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
      composeTestRule.waitForIdle()

      // 2. Home -> Teoria
      composeTestRule.waitUntil(timeoutMillis = 5000) {
        shadowOf(android.os.Looper.getMainLooper()).idle()
        composeTestRule
          .onAllNodesWithTag("recommended_opening_card_study_btn")
          .fetchSemanticsNodes()
          .isNotEmpty()
      }
      composeTestRule
        .onNodeWithTag("recommended_opening_card_study_btn")
        .performScrollTo()
        .performClick()
      composeTestRule.waitForIdle()

      // 3. Teoria -> Avançar lance -> Praticar Flash Cards
      composeTestRule.waitUntil(timeoutMillis = 5000) {
        shadowOf(android.os.Looper.getMainLooper()).idle()
        composeTestRule.onAllNodesWithTag("step_next_btn").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithTag("step_next_btn").performScrollTo().performClick()
      composeTestRule
        .onNodeWithTag("detail_start_flashcards_btn")
        .performScrollTo()
        .performClick()
      composeTestRule.waitForIdle()

      // 4. Flash Cards -> Tabuleiro e prompt exibidos
      composeTestRule.waitUntil(timeoutMillis = 5000) {
        shadowOf(android.os.Looper.getMainLooper()).idle()
        composeTestRule
          .onAllNodesWithTag("flashcard_prompt_card")
          .fetchSemanticsNodes()
          .isNotEmpty()
      }
      composeTestRule.onNodeWithTag("flashcard_prompt_card").assertIsDisplayed()
      composeTestRule.onNodeWithTag("chess_board").assertIsDisplayed()
    } finally {
      db.close()
    }
  }
}

package com.sjos.learnxadrez

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.data.local.LearnXadrezDatabase
import com.sjos.learnxadrez.ui.LearnXadrezApp
import com.sjos.learnxadrez.ui.theme.LearnXadrezTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
    )
    val database = LearnXadrezDatabase.getInstance(applicationContext)
    val repository = ChessStudyRepository(database.dao())

    setContent {
      LearnXadrezTheme {
        LearnXadrezApp(repository = repository)
      }
    }
  }
}

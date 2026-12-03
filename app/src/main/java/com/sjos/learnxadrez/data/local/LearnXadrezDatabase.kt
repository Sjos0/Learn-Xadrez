package com.sjos.learnxadrez.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sjos.learnxadrez.data.engine.StockfishPositionAnalyzer
import com.sjos.learnxadrez.domain.engine.ChessPositionAnalyzer

@Database(
  entities = [
    UserProfileEntity::class,
    OpeningProgressEntity::class,
    FlashCardAttemptEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class LearnXadrezDatabase : RoomDatabase() {
  abstract fun dao(): LearnXadrezDao

  companion object {
    @Volatile private var INSTANCE: LearnXadrezDatabase? = null
    @Volatile private var REPOSITORY: ChessStudyRepository? = null
    @Volatile private var ANALYZER: ChessPositionAnalyzer? = null

    fun getInstance(context: Context): LearnXadrezDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                LearnXadrezDatabase::class.java,
                "learn_xadrez.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }

    fun getRepository(context: Context): ChessStudyRepository {
      return REPOSITORY
        ?: synchronized(this) {
          REPOSITORY
            ?: ChessStudyRepository(getInstance(context).dao()).also { REPOSITORY = it }
        }
    }

    fun getPositionAnalyzer(): ChessPositionAnalyzer {
      return ANALYZER
        ?: synchronized(this) {
          ANALYZER ?: StockfishPositionAnalyzer().also { ANALYZER = it }
        }
    }
  }
}

package com.sjos.learnxadrez.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
  }
}

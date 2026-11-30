package com.sjos.learnxadrez.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
  @PrimaryKey val id: Int = 1,
  val totalPoints: Int = 0,
  val hasCompletedOnboarding: Boolean = false,
  val lastStudiedOpeningId: String? = null,
)

@Entity(tableName = "opening_progress")
data class OpeningProgressEntity(
  @PrimaryKey val openingId: String,
  val theoryCompleted: Boolean = false,
  val solvedCardIdsCsv: String = "",
  val totalAttempts: Int = 0,
  val totalCorrect: Int = 0,
  val lastStudiedAt: Long = 0L,
)

@Entity(tableName = "flashcard_attempts")
data class FlashCardAttemptEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val openingId: String,
  val cardId: String,
  val isCorrect: Boolean,
  val playedMove: String,
  val timestamp: Long = System.currentTimeMillis(),
)

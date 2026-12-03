package com.sjos.learnxadrez.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface LearnXadrezDao {

  @Query("SELECT * FROM user_profile WHERE id = 1")
  fun observeUserProfile(): Flow<UserProfileEntity?>

  @Query("SELECT * FROM user_profile WHERE id = 1")
  suspend fun getUserProfileOnce(): UserProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUserProfile(profile: UserProfileEntity)

  @Query("SELECT * FROM opening_progress")
  fun observeAllOpeningProgress(): Flow<List<OpeningProgressEntity>>

  @Query("SELECT * FROM opening_progress WHERE openingId = :openingId")
  fun observeOpeningProgress(openingId: String): Flow<OpeningProgressEntity?>

  @Query("SELECT * FROM opening_progress WHERE openingId = :openingId")
  suspend fun getOpeningProgressOnce(openingId: String): OpeningProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertOpeningProgress(progress: OpeningProgressEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAttempt(attempt: FlashCardAttemptEntity)

  @Query(
    "DELETE FROM flashcard_attempts WHERE id NOT IN (SELECT id FROM flashcard_attempts ORDER BY timestamp DESC, id DESC LIMIT :maxRows)"
  )
  suspend fun pruneAttemptsExceeding(maxRows: Int)

  @Transaction
  suspend fun insertAttemptBounded(attempt: FlashCardAttemptEntity, maxRows: Int) {
    insertAttempt(attempt)
    pruneAttemptsExceeding(maxRows)
  }

  @Query("SELECT * FROM flashcard_attempts WHERE openingId = :openingId ORDER BY timestamp DESC LIMIT 20")
  fun observeRecentAttemptsForOpening(openingId: String): Flow<List<FlashCardAttemptEntity>>
}

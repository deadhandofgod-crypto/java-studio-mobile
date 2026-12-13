package com.javastudio.mobile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StudioDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    fun observeLesson(lessonId: String): Flow<LessonProgressEntity?>

    @Upsert
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM challenge_attempts ORDER BY submittedAt DESC")
    fun observeChallengeAttempts(): Flow<List<ChallengeAttemptEntity>>

    @Query("SELECT * FROM challenge_attempts WHERE challengeId = :challengeId ORDER BY submittedAt DESC")
    fun observeChallengeAttempts(challengeId: String): Flow<List<ChallengeAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallengeAttempt(attempt: ChallengeAttemptEntity)

    @Query("SELECT * FROM recent_files ORDER BY openedAt DESC LIMIT 12")
    fun observeRecentFiles(): Flow<List<RecentFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentFile(file: RecentFileEntity)

    @Query("DELETE FROM recent_files WHERE path = :path")
    suspend fun removeRecentFile(path: String)

    @Query("DELETE FROM recent_files")
    suspend fun clearRecentFiles()

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM challenge_attempts")
    suspend fun clearChallengeAttempts()
}

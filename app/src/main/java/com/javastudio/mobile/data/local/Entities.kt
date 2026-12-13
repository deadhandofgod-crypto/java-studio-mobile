package com.javastudio.mobile.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean = false,
    val lastOpenedAt: Long = 0L,
    val completedAt: Long? = null,
)

@Entity(tableName = "challenge_attempts")
data class ChallengeAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val challengeId: String,
    val passed: Boolean,
    val testsPassed: Int,
    val testsTotal: Int,
    val score: Int,
    val source: String,
    val submittedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recent_files")
data class RecentFileEntity(
    @PrimaryKey val path: String,
    val projectId: String,
    val displayName: String,
    val openedAt: Long,
)

package com.javastudio.mobile.data.learning

import com.javastudio.mobile.data.local.ChallengeAttemptEntity
import com.javastudio.mobile.data.local.LessonProgressEntity
import com.javastudio.mobile.data.local.RecentFileEntity
import com.javastudio.mobile.data.local.StudioDao
import com.javastudio.mobile.data.model.ChallengeAttempt
import com.javastudio.mobile.data.model.LessonProgress
import com.javastudio.mobile.data.model.RecentFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LearningRepository(private val dao: StudioDao) {
    val lessonProgress: Flow<List<LessonProgress>> = dao.observeLessonProgress().map { rows ->
        rows.map { it.toModel() }
    }

    fun lessonProgress(lessonId: String): Flow<LessonProgress?> =
        dao.observeLesson(lessonId).map { it?.toModel() }

    val challengeAttempts: Flow<List<ChallengeAttempt>> = dao.observeChallengeAttempts().map { rows ->
        rows.map { it.toModel() }
    }

    fun challengeAttempts(challengeId: String): Flow<List<ChallengeAttempt>> =
        dao.observeChallengeAttempts(challengeId).map { rows -> rows.map { it.toModel() } }

    val recentFiles: Flow<List<RecentFile>> = dao.observeRecentFiles().map { rows ->
        rows.map { it.toModel() }
    }

    suspend fun markLessonOpened(lessonId: String) {
        dao.upsertLessonProgress(LessonProgressEntity(lessonId = lessonId, lastOpenedAt = System.currentTimeMillis()))
    }

    suspend fun setLessonCompleted(lessonId: String, completed: Boolean) {
        dao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                completed = completed,
                lastOpenedAt = System.currentTimeMillis(),
                completedAt = if (completed) System.currentTimeMillis() else null,
            ),
        )
    }

    suspend fun recordAttempt(
        challengeId: String,
        passed: Boolean,
        testsPassed: Int,
        testsTotal: Int,
        score: Int,
        source: String,
    ) {
        dao.insertChallengeAttempt(
            ChallengeAttemptEntity(
                challengeId = challengeId,
                passed = passed,
                testsPassed = testsPassed,
                testsTotal = testsTotal,
                score = score,
                source = source,
            ),
        )
    }

    suspend fun recordRecentFile(projectId: String, path: String, displayName: String) {
        dao.upsertRecentFile(
            RecentFileEntity(
                path = path,
                projectId = projectId,
                displayName = displayName,
                openedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun removeRecentFile(path: String) = dao.removeRecentFile(path)
    suspend fun clearRecentFiles() = dao.clearRecentFiles()
    suspend fun clearLessonProgress() = dao.clearLessonProgress()
    suspend fun clearChallengeAttempts() = dao.clearChallengeAttempts()

    private fun LessonProgressEntity.toModel() = LessonProgress(
        lessonId = lessonId,
        completed = completed,
        lastOpenedAt = lastOpenedAt,
        completedAt = completedAt,
    )

    private fun ChallengeAttemptEntity.toModel() = ChallengeAttempt(
        id = id,
        challengeId = challengeId,
        passed = passed,
        testsPassed = testsPassed,
        testsTotal = testsTotal,
        score = score,
        submittedAt = submittedAt,
    )

    private fun RecentFileEntity.toModel() = RecentFile(
        path = path,
        projectId = projectId,
        displayName = displayName,
        openedAt = openedAt,
    )
}

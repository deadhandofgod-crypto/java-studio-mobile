package com.javastudio.mobile.data.model

enum class LearningTrack(val label: String) {
    Beginner("Beginner"),
    Intermediate("Intermediate"),
    Advanced("Advanced"),
}

enum class Difficulty(val label: String) {
    Beginner("Beginner"),
    Intermediate("Intermediate"),
    Advanced("Advanced"),
    Expert("Expert"),
}

data class QuizOption(val text: String)

data class Lesson(
    val id: String,
    val number: Int,
    val title: String,
    val track: LearningTrack,
    val summary: String,
    val objectives: List<String>,
    val explanation: String,
    val code: String,
    val expectedOutput: String,
    val commonMistakes: List<String>,
    val exercise: String,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctOption: Int,
    val estimatedMinutes: Int = 8,
)

data class LessonProgress(
    val lessonId: String,
    val completed: Boolean,
    val lastOpenedAt: Long,
    val completedAt: Long?,
)

data class ChallengeTestCase(
    val input: String,
    val expectedOutput: String,
)

data class Challenge(
    val id: String,
    val title: String,
    val difficulty: Difficulty,
    val category: String,
    val description: String,
    val exampleInput: String,
    val expectedOutput: String,
    val constraints: List<String>,
    val starterCode: String,
    val hints: List<String>,
    val testCases: List<ChallengeTestCase>,
    val explanation: String,
    val solutionCode: String,
)

data class ChallengeAttempt(
    val id: Long,
    val challengeId: String,
    val passed: Boolean,
    val testsPassed: Int,
    val testsTotal: Int,
    val score: Int,
    val submittedAt: Long,
)

data class RecentFile(
    val path: String,
    val projectId: String,
    val displayName: String,
    val openedAt: Long,
)

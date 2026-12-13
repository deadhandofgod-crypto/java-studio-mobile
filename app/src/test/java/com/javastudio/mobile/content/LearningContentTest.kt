package com.javastudio.mobile.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningContentTest {
    @Test
    fun lessonsHaveUniqueIdsAndValidQuizzes() {
        val lessons = LearningContent.lessons
        assertTrue("At least one lesson must be available", lessons.isNotEmpty())
        assertEquals("Lesson IDs must be unique", lessons.size, lessons.map { it.id }.distinct().size)
        lessons.forEach { lesson ->
            assertTrue("${lesson.id} must have a title", lesson.title.isNotBlank())
            assertTrue("${lesson.id} must include source code", lesson.code.isNotBlank())
            assertTrue("${lesson.id} must include an exercise", lesson.exercise.isNotBlank())
            assertTrue("${lesson.id} must have quiz options", lesson.quizOptions.isNotEmpty())
            assertTrue(
                "${lesson.id} has an invalid correct option",
                lesson.correctOption in lesson.quizOptions.indices,
            )
        }
    }

    @Test
    fun challengesHaveUniqueIdsAndRunnableContent() {
        val challenges = LearningContent.challenges
        assertTrue("At least one challenge must be available", challenges.isNotEmpty())
        assertEquals("Challenge IDs must be unique", challenges.size, challenges.map { it.id }.distinct().size)
        challenges.forEach { challenge ->
            assertTrue("${challenge.id} must have starter code", challenge.starterCode.isNotBlank())
            assertTrue("${challenge.id} must include test cases", challenge.testCases.isNotEmpty())
            assertTrue("${challenge.id} must include a solution", challenge.solutionCode.isNotBlank())
        }
    }

    @Test
    fun examplesHaveUniqueIdsAndContent() {
        val examples = LearningContent.examples
        assertEquals("Example IDs must be unique", examples.size, examples.map { it.id }.distinct().size)
        examples.forEach { example ->
            assertTrue("${example.id} must contain code", example.code.isNotBlank())
            assertTrue("${example.id} must describe an output", example.output.isNotBlank())
        }
    }
}

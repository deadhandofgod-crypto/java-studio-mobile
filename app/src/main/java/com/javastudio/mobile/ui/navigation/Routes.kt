package com.javastudio.mobile.ui.navigation

import android.net.Uri

object Routes {
    const val Home = "home"
    const val Projects = "projects"
    const val Learn = "learn"
    const val Practice = "practice"
    const val Settings = "settings"

    const val ProjectPattern = "project/{projectId}"
    const val EditorPattern = "editor/{projectId}?path={path}"
    const val LessonPattern = "lesson/{lessonId}"
    const val ChallengePattern = "challenge/{challengeId}"
    const val InteractiveLessonPattern = "lesson/{lessonId}/interactive"

    fun project(id: String) = "project/$id"
    fun editor(projectId: String, path: String) = "editor/$projectId?path=${Uri.encode(path)}"
    fun lesson(id: String) = "lesson/$id"
    fun challenge(id: String) = "challenge/$id"
    fun interactiveLesson(id: String) = "lesson/$id/interactive"
}

val MainTabRoutes = setOf(Routes.Home, Routes.Projects, Routes.Learn, Routes.Practice, Routes.Settings)

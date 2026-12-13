package com.javastudio.mobile

import android.app.Application
import com.javastudio.mobile.compiler.JavaBuildService
import com.javastudio.mobile.data.learning.LearningRepository
import com.javastudio.mobile.data.local.StudioDatabase
import com.javastudio.mobile.data.project.ProjectRepository
import com.javastudio.mobile.data.settings.SettingsRepository

class JavaStudioApplication : Application() {
    lateinit var projectRepository: ProjectRepository
        private set
    lateinit var learningRepository: LearningRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var buildService: JavaBuildService
        private set

    override fun onCreate() {
        super.onCreate()
        projectRepository = ProjectRepository(this)
        settingsRepository = SettingsRepository(this)
        learningRepository = LearningRepository(StudioDatabase.get(this).studioDao())
        buildService = JavaBuildService(this, projectRepository)
    }
}

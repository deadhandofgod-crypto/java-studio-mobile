package com.javastudio.mobile.compiler

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.javastudio.mobile.data.project.ProjectRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AndroidCompilerPipelineTest {
    @Test
    fun helloWorldCompilesDexesAndRunsOnAndroid() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val projects = ProjectRepository(context)
        val project = projects.createProject("Android compiler test", "empty")
        val source = """
            public class Main {
                public static void main(String[] args) {
                    System.out.println("Hello, World!");
                }
            }
        """.trimIndent()
        projects.writeFile(project.id, "src/Main.java", source + "\n")

        try {
            val service = JavaBuildService(context, projects)
            val compilation = service.compile(project.id)
            val diagnostics = compilation.diagnostics.joinToString("\n") {
                "${it.file.orEmpty()}:${it.line} ${it.message}"
            }
            assertTrue(
                "The Android ECJ/D8 pipeline rejected Hello World.\n$diagnostics\n${compilation.rawOutput}",
                compilation.success,
            )
            assertNotNull("No main class was found after D8 completed", compilation.mainClass)

            val execution = service.execute(
                projectId = project.id,
                mainClass = requireNotNull(compilation.mainClass),
                input = "",
                timeoutSeconds = 15,
            )
            assertEquals("Hello, World!\n", execution.output)
            assertTrue(execution.errors, execution.errors.isBlank())
            assertTrue(execution.failure.orEmpty(), execution.failure == null)
        } finally {
            runCatching { projects.deleteProject(project.id) }
        }
    }
}

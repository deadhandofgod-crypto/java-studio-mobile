package com.javastudio.mobile.compiler

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.javastudio.mobile.data.project.ProjectRepository
import dalvik.system.DexClassLoader
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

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
            if (compilation.mainClass == null) {
                fail(mainClassFailureDetails(compilation))
            }
            val mainClass = requireNotNull(compilation.mainClass)
            val execution = service.execute(
                projectId = project.id,
                mainClass = mainClass,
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

    private fun mainClassFailureDetails(compilation: CompilationResult): String {
        val classesDir = compilation.classesDirectory
        val dexDir = compilation.dexDirectory
        val classNames = classesDir?.walkTopDown()
            ?.filter { it.isFile && it.extension == "class" }
            ?.map {
                it.relativeTo(classesDir).invariantSeparatorsPath
                    .removeSuffix(".class")
                    .replace('/', '.')
            }
            ?.toList()
            .orEmpty()
        val dexFiles = dexDir?.listFiles()
            ?.filter { it.isFile && it.extension == "dex" }
            ?.sortedBy { it.name }
            .orEmpty()
        val header = "No main class was found after D8 completed. " +
            "Classes=$classNames, DEX=${dexFiles.map { "${it.name}:${it.length()}" }}"
        val directory = dexDir ?: return "$header, dexDirectory=null"
        val dexPath = dexFiles.joinToString(File.pathSeparator) { it.absolutePath }
        val loader = runCatching {
            DexClassLoader(
                dexPath,
                File(directory.parentFile, "optimized").apply { mkdirs() }.absolutePath,
                null,
                javaClass.classLoader,
            )
        }.getOrElse { return "$header\nDexClassLoader failed:\n${it.stackTraceToString()}" }
        val attempts = classNames.joinToString("\n") { name ->
            runCatching {
                val type = loader.loadClass(name)
                val method = type.getMethod("main", Array<String>::class.java)
                "$name loaded; mainStatic=${java.lang.reflect.Modifier.isStatic(method.modifiers)}"
            }.getOrElse { "$name failed:\n${it.stackTraceToString()}" }
        }
        return "$header\n$attempts"
    }
}

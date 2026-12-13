package com.javastudio.mobile.compiler

import android.content.Context
import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.Diagnostic
import com.android.tools.r8.DiagnosticsHandler
import com.android.tools.r8.OutputMode
import com.javastudio.mobile.data.project.ProjectRepository
import dalvik.system.DexClassLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.eclipse.jdt.core.compiler.CompilationProgress
import org.eclipse.jdt.core.compiler.batch.BatchCompiler
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.io.PrintWriter
import java.io.StringWriter
import java.lang.reflect.InvocationTargetException
import java.util.concurrent.TimeUnit

data class CompilerDiagnostic(
    val severity: String,
    val file: String?,
    val line: Int,
    val message: String,
)

data class CompilationResult(
    val success: Boolean,
    val diagnostics: List<CompilerDiagnostic>,
    val rawOutput: String,
    val mainClass: String?,
    val classesDirectory: File?,
    val dexDirectory: File?,
)

data class ExecutionResult(
    val output: String,
    val errors: String,
    val timedOut: Boolean,
    val failure: String?,
    val durationMs: Long,
)

class JavaBuildService(
    private val context: Context,
    private val projects: ProjectRepository,
) {
    private val lock = Any()
    private val buildRoot = File(context.cacheDir, "java-studio-builds").apply { mkdirs() }

    suspend fun compile(projectId: String): CompilationResult = withContext(Dispatchers.IO) {
        val project = projects.getProject(projectId)
            ?: return@withContext failure("Project not found")
        val sources = projects.javaSources(projectId)
        if (sources.isEmpty()) return@withContext failure("No Java source files were found")

        val buildDir = File(buildRoot, safeName(projectId))
        val classesDir = File(buildDir, "classes").apply { deleteRecursively(); mkdirs() }
        val dexDir = File(buildDir, "dex").apply { deleteRecursively(); mkdirs() }
        val androidJar = ensureAsset("toolchain/android.jar")
        val lambdaStubs = ensureAsset("toolchain/core-lambda-stubs.jar")

        val output = StringWriter()
        val errors = StringWriter()
        val args = mutableListOf(
            // ECJ 3.26 supports language levels through 15 only, and Android's
            // boot classpath cannot be used with compliance level 9 or newer.
            "-1.8",
            "-encoding", "UTF-8",
            "-proc:none",
            "-g",
            "-bootclasspath", androidJar.absolutePath,
            "-classpath", lambdaStubs.absolutePath + File.pathSeparator + classesDir.absolutePath,
            "-d", classesDir.absolutePath,
        )
        sources.forEach { args += it.absolutePath }
        val compiled = runCatching {
            BatchCompiler.compile(
                args.toTypedArray(),
                PrintWriter(output),
                PrintWriter(errors),
                object : CompilationProgress() {
                    override fun begin(totalWork: Int) = Unit
                    override fun worked(work: Int, remainingWork: Int) = Unit
                    override fun done() = Unit
                    override fun isCanceled(): Boolean = false
                    override fun setTaskName(name: String?) = Unit
                },
            )
        }.getOrElse { throwable ->
            errors.append(throwable.stackTraceToString())
            false
        }
        val outputText = output.toString()
        val errorText = errors.toString()
        val raw = buildString {
            append(outputText)
            if (errorText.isNotBlank()) {
                if (isNotEmpty()) append('\n')
                append(errorText)
            }
        }.trim()
        val diagnostics = parseDiagnostics(raw, project.directory)
        if (!compiled) {
            return@withContext CompilationResult(
                success = false,
                diagnostics = diagnostics.ifEmpty {
                    listOf(CompilerDiagnostic("error", null, 0, raw.ifBlank { "ECJ could not compile the project" }))
                },
                rawOutput = raw,
                mainClass = null,
                classesDirectory = classesDir,
                dexDirectory = null,
            )
        }

        val d8Messages = mutableListOf<String>()
        val d8Handler = object : DiagnosticsHandler {
            override fun error(diagnostic: Diagnostic) {
                d8Messages += diagnostic.getDiagnosticMessage()
            }

            override fun warning(diagnostic: Diagnostic) = Unit
            override fun info(diagnostic: Diagnostic) = Unit
        }
        val dexed = runCatching {
            val builder = D8Command.builder(d8Handler)
                .addProgramFiles(classesDir.walkTopDown().filter { it.isFile && it.extension == "class" }.toList().map { it.toPath() })
                .addLibraryFiles(androidJar.toPath())
                .setMinApiLevel(26)
                .setMode(CompilationMode.DEBUG)
                .setOutput(dexDir.toPath(), OutputMode.DexIndexed)
            D8.run(builder.build())
            val producedDex = dexFiles(dexDir)
            if (producedDex.isEmpty()) {
                d8Messages += "D8 completed without producing any .dex files"
                false
            } else {
                // Android 14+ requires dynamically loaded DEX/JAR/APK files to
                // be read-only before DexClassLoader opens them.
                val writable = producedDex.filterNot { dex ->
                    runCatching { dex.setReadOnly() }.getOrDefault(false)
                }
                if (writable.isNotEmpty()) {
                    d8Messages += "Could not mark generated DEX files read-only: " +
                        writable.joinToString { it.name }
                    false
                } else {
                    true
                }
            }
        }.getOrElse { throwable ->
            d8Messages += throwable.stackTraceToString()
            false
        }
        if (!dexed) {
            val d8Diagnostics = d8Messages.map { CompilerDiagnostic("error", null, 0, it) }
            return@withContext CompilationResult(
                success = false,
                diagnostics = diagnostics + d8Diagnostics,
                rawOutput = listOf(raw, d8Messages.joinToString("\n")).filter { it.isNotBlank() }.joinToString("\n"),
                mainClass = null,
                classesDirectory = classesDir,
                dexDirectory = null,
            )
        }

        val mainClass = findMainClass(classesDir, dexDir)
        CompilationResult(
            success = true,
            diagnostics = diagnostics,
            rawOutput = raw.ifBlank { "Compilation succeeded" },
            mainClass = mainClass,
            classesDirectory = classesDir,
            dexDirectory = dexDir,
        )
    }

    suspend fun execute(
        projectId: String,
        mainClass: String,
        input: String,
        timeoutSeconds: Int,
    ): ExecutionResult = withContext(Dispatchers.IO) {
        val buildDir = File(buildRoot, safeName(projectId))
        val dexDir = File(buildDir, "dex")
        val dexPath = dexFiles(dexDir).joinToString(File.pathSeparator) { it.absolutePath }
        if (dexPath.isBlank()) {
            return@withContext ExecutionResult("", "", false, "Compile the project before running it.", 0)
        }
        val optimizedDir = File(buildDir, "optimized").apply { mkdirs() }
        val loader = runCatching {
            DexClassLoader(dexPath, optimizedDir.absolutePath, null, context.classLoader)
        }.getOrElse {
            return@withContext ExecutionResult("", "", false, "Could not create the DEX class loader: ${it.message}", 0)
        }
        val target = runCatching { loader.loadClass(mainClass) }.getOrElse {
            return@withContext ExecutionResult("", "", false, "Could not load $mainClass: ${it.message}", 0)
        }
        val main = runCatching { target.getMethod("main", Array<String>::class.java) }.getOrElse {
            return@withContext ExecutionResult("", "", false, "$mainClass does not have a public static main(String[]) method", 0)
        }
        if (!java.lang.reflect.Modifier.isStatic(main.modifiers)) {
            return@withContext ExecutionResult("", "", false, "$mainClass.main must be static", 0)
        }

        val outBytes = ByteArrayOutputStream()
        val errBytes = ByteArrayOutputStream()
        val started = System.nanoTime()
        var timedOut = false
        var failure: String? = null
        synchronized(lock) {
            val previousOut = System.out
            val previousErr = System.err
            val previousIn = System.`in`
            val capturedOut = PrintStream(outBytes, true, Charsets.UTF_8)
            val capturedErr = PrintStream(errBytes, true, Charsets.UTF_8)
            try {
                System.setOut(capturedOut)
                System.setErr(capturedErr)
                System.setIn(ByteArrayInputStream(input.toByteArray(Charsets.UTF_8)))
                val thread = Thread {
                    try {
                        main.invoke(null, arrayOf<String>())
                    } catch (error: InvocationTargetException) {
                        failure = error.targetException.stackTraceToString()
                    } catch (error: Throwable) {
                        failure = error.stackTraceToString()
                    }
                }.apply {
                    name = "JavaStudio-Program"
                    isDaemon = true
                }
                thread.start()
                thread.join(TimeUnit.SECONDS.toMillis(timeoutSeconds.coerceIn(1, 60).toLong()))
                if (thread.isAlive) {
                    timedOut = true
                    thread.interrupt()
                }
            } catch (error: Throwable) {
                failure = error.stackTraceToString()
            } finally {
                capturedOut.flush()
                capturedErr.flush()
                System.setOut(previousOut)
                System.setErr(previousErr)
                System.setIn(previousIn)
            }
        }
        val duration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started)
        val output = outBytes.toString(Charsets.UTF_8)
        val errors = errBytes.toString(Charsets.UTF_8)
        ExecutionResult(
            output = output,
            errors = errors,
            timedOut = timedOut,
            failure = failure,
            durationMs = duration,
        )
    }

    private fun findMainClass(classesDir: File, dexDir: File): String? {
        val classNames = classesDir.walkTopDown()
            .filter { it.isFile && it.extension == "class" && !it.name.contains('$') }
            .map { it.relativeTo(classesDir).invariantSeparatorsPath.removeSuffix(".class").replace('/', '.') }
            .toList()
        val dexPath = dexFiles(dexDir).joinToString(File.pathSeparator) { it.absolutePath }
        if (dexPath.isBlank()) return null
        val loader = runCatching {
            DexClassLoader(dexPath, File(dexDir.parentFile, "optimized").apply { mkdirs() }.absolutePath, null, context.classLoader)
        }.getOrNull() ?: return null
        return classNames.firstOrNull { name ->
            runCatching {
                val type = loader.loadClass(name)
                val method = type.getMethod("main", Array<String>::class.java)
                java.lang.reflect.Modifier.isStatic(method.modifiers)
            }.getOrDefault(false)
        }
    }

    private fun dexFiles(dexDir: File): List<File> =
        dexDir.listFiles()
            ?.filter { it.isFile && it.extension == "dex" }
            ?.sortedBy { it.name }
            .orEmpty()

    private fun parseDiagnostics(raw: String, projectDir: File): List<CompilerDiagnostic> {
        val lines = raw.lines()
        val result = mutableListOf<CompilerDiagnostic>()
        val header = Regex("""^(\d+)\.\s+(ERROR|WARNING) in (.+?)(?:\s+\(at line (\d+)\))?\s*$""")
        var index = 0
        while (index < lines.size) {
            val match = header.find(lines[index].trim())
            if (match != null) {
                val message = lines.drop(index + 1)
                    .takeWhile { it.isNotBlank() && !it.startsWith("----------") && !header.matches(it.trim()) }
                    .joinToString(" ")
                    .trim()
                val path = match.groupValues[3].removePrefix("file:").trim()
                val relative = runCatching {
                    File(path).relativeTo(projectDir).invariantSeparatorsPath
                }.getOrDefault(File(path).name)
                result += CompilerDiagnostic(
                    severity = match.groupValues[2].lowercase(),
                    file = relative,
                    line = match.groupValues[4].toIntOrNull() ?: 0,
                    message = message.ifBlank { lines[index].trim() },
                )
            }
            index++
        }
        return result
    }

    private fun ensureAsset(path: String): File {
        val target = File(context.filesDir, path)
        val assetSize = context.assets.open(path).use { it.available().toLong() }
        if (!target.isFile || target.length() != assetSize) {
            target.parentFile?.mkdirs()
            context.assets.open(path).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
        if (!target.isFile || target.length() == 0L) error("Bundled toolchain asset $path is missing")
        return target
    }

    private fun safeName(value: String): String = value.replace(Regex("[^A-Za-z0-9._-]"), "_")

    private fun failure(message: String) = CompilationResult(
        success = false,
        diagnostics = listOf(CompilerDiagnostic("error", null, 0, message)),
        rawOutput = message,
        mainClass = null,
        classesDirectory = null,
        dexDirectory = null,
    )
}

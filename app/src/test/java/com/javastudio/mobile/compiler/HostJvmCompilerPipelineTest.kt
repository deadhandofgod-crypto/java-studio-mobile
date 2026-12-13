package com.javastudio.mobile.compiler

import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import org.eclipse.jdt.core.compiler.CompilationProgress
import org.eclipse.jdt.core.compiler.batch.BatchCompiler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.util.concurrent.TimeUnit

/**
 * Host-JVM coverage for the same ECJ and D8 stages used by the Android app.
 *
 * This test does not load the generated DEX with Android's DexClassLoader and
 * is not a substitute for running the APK on a device or emulator.
 */
class HostJvmCompilerPipelineTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun scannerProgramCompilesDexesAndRunsWithStandardInput() {
        val root = findProjectRoot()
        val androidJar = File(root, "app/src/main/assets/toolchain/android.jar")
        val lambdaStubs = File(root, "app/src/main/assets/toolchain/core-lambda-stubs.jar")
        assertTrue("Bundled android.jar is missing", androidJar.isFile)
        assertTrue("Bundled lambda stubs are missing", lambdaStubs.isFile)

        val work = temporaryFolder.root
        val sourceDirectory = File(work, "src").apply { mkdirs() }
        val source = File(sourceDirectory, "Main.java").apply {
            writeText(
                """
                import java.util.Scanner;

                public class Main {
                    public static void main(String[] args) {
                        Scanner scanner = new Scanner(System.in);
                        System.out.println("Enter your name:");
                        String name = scanner.hasNextLine() ? scanner.nextLine() : "friend";
                        System.out.println("Welcome, " + name);
                    }
                }
                """.trimIndent(),
            )
        }
        val classesDir = File(work, "classes").apply { mkdirs() }
        val dexDir = File(work, "dex").apply { mkdirs() }

        val compilerOutput = StringWriter()
        val compiled = BatchCompiler.compile(
            arrayOf(
                "-1.8",
                "-encoding", "UTF-8",
                "-proc:none",
                "-g",
                "-bootclasspath", androidJar.absolutePath,
                "-classpath", lambdaStubs.absolutePath,
                "-d", classesDir.absolutePath,
                source.absolutePath,
            ),
            PrintWriter(compilerOutput),
            PrintWriter(compilerOutput),
            object : CompilationProgress() {
                override fun begin(totalWork: Int) = Unit
                override fun worked(work: Int, remainingWork: Int) = Unit
                override fun done() = Unit
                override fun isCanceled(): Boolean = false
                override fun setTaskName(name: String?) = Unit
            },
        )
        assertTrue("ECJ did not compile the Scanner program:\n$compilerOutput", compiled)
        assertTrue("ECJ did not produce Main.class", File(classesDir, "Main.class").isFile)

        D8Command.builder()
            .addProgramFiles(
                classesDir.walkTopDown()
                    .filter { it.isFile && it.extension == "class" }
                    .map { it.toPath() }
                    .toList(),
            )
            .addLibraryFiles(androidJar.toPath())
            .setMinApiLevel(26)
            .setMode(CompilationMode.DEBUG)
            .setOutput(dexDir.toPath(), OutputMode.DexIndexed)
            .build()
            .let(D8::run)
        val dex = File(dexDir, "classes.dex")
        assertTrue("D8 did not produce classes.dex", dex.isFile)
        assertTrue("D8 produced an empty classes.dex", dex.length() > 0L)

        val process = ProcessBuilder(javaExecutable().absolutePath, "-cp", classesDir.absolutePath, "Main")
            .redirectErrorStream(true)
            .start()
        process.outputStream.bufferedWriter().use { it.write("Ada\n") }
        val output = process.inputStream.bufferedReader().use { it.readText() }
            .replace("\r\n", "\n")
        assertTrue("Program did not finish", process.waitFor(20, TimeUnit.SECONDS))
        assertEquals("Unexpected program output", "Enter your name:\nWelcome, Ada\n", output)
        assertEquals("Program exited unsuccessfully", 0, process.exitValue())
    }

    private fun findProjectRoot(): File {
        var directory = File(requireNotNull(System.getProperty("user.dir"))).absoluteFile
        while (true) {
            if (File(directory, "app/src/main/assets/toolchain/android.jar").isFile) return directory
            directory = directory.parentFile ?: error("Could not locate the Java Studio Mobile project root")
        }
    }

    private fun javaExecutable(): File {
        val executable = if (System.getProperty("os.name").orEmpty().startsWith("Windows", ignoreCase = true)) {
            "java.exe"
        } else {
            "java"
        }
        return File(requireNotNull(System.getProperty("java.home")), "bin/$executable")
    }
}

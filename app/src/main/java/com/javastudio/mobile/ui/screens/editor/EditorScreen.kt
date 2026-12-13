package com.javastudio.mobile.ui.screens.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javastudio.mobile.JavaStudioApplication
import com.javastudio.mobile.compiler.CompilationResult
import com.javastudio.mobile.compiler.ExecutionResult
import com.javastudio.mobile.data.settings.AppSettings
import com.javastudio.mobile.ui.components.ErrorState
import com.javastudio.mobile.ui.components.LoadingState
import com.javastudio.mobile.ui.theme.CodeFont
import com.javastudio.mobile.ui.theme.StudioRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private enum class ConsoleTab(val label: String) {
    Output("Output"),
    Errors("Errors"),
    Input("Input"),
    Build("Build"),
}

@Composable
fun EditorScreen(
    application: JavaStudioApplication,
    projectId: String,
    initialPath: String,
    onBack: () -> Unit,
    onOpenInteractiveLesson: (String) -> Unit,
) {
    val settings by application.settingsRepository.settings.collectAsStateWithLifecycle(null)
    val current = settings ?: AppSettings()
    val scope = rememberCoroutineScope()
    var filePath by remember { mutableStateOf(initialPath) }
    var editorValue by remember { mutableStateOf(TextFieldValue("")) }
    var savedText by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var saveMessage by remember { mutableStateOf<String?>(null) }
    var buildResult by remember { mutableStateOf<CompilationResult?>(null) }
    var executionResult by remember { mutableStateOf<ExecutionResult?>(null) }
    var buildLog by remember { mutableStateOf("") }
    var compiling by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(ConsoleTab.Output) }
    val dirty = editorValue.text != savedText

    suspend fun persist(): Boolean {
        val target = filePath
        if (target.isBlank()) return false
        return runCatching {
            application.projectRepository.writeFile(projectId, target, editorValue.text)
            savedText = editorValue.text
            saveMessage = "Saved"
            true
        }.getOrElse {
            saveMessage = it.message ?: "Could not save"
            false
        }
    }

    LaunchedEffect(projectId, initialPath) {
        loading = true
        loadError = null
        runCatching {
            val project = application.projectRepository.getProject(projectId)
                ?: error("Project not found")
            val sources = application.projectRepository.javaSources(projectId)
            val target = when {
                initialPath.isNotBlank() -> initialPath
                sources.isNotEmpty() -> sources.first().relativeTo(project.directory).invariantSeparatorsPath
                else -> error("This project has no Java source files")
            }
            val content = application.projectRepository.readFile(projectId, target)
            filePath = target
            editorValue = TextFieldValue(content, selection = androidx.compose.ui.text.TextRange.Zero)
            savedText = content
            application.learningRepository.recordRecentFile(projectId, target, File(target).name)
        }.onFailure {
            loadError = it.message ?: "Could not open the file"
        }
        loading = false
    }

    LaunchedEffect(editorValue.text, current.autoSave, loading) {
        if (loading || !current.autoSave || editorValue.text == savedText || filePath.isBlank()) return@LaunchedEffect
        delay(1_200)
        if (editorValue.text != savedText) persist()
    }

    BackHandler {
        scope.launch {
            if (dirty && !persist()) return@launch
            onBack()
        }
    }

    fun compileProject(runAfter: Boolean) {
        if (compiling || running) return
        scope.launch {
            compiling = true
            executionResult = null
            buildLog = "Saving source files…\n"
            if (dirty && !persist()) {
                compiling = false
                tab = ConsoleTab.Errors
                return@launch
            }
            buildLog += "Compiling with ECJ…\n"
            val result = application.buildService.compile(projectId)
            buildResult = result
            buildLog += result.rawOutput
            buildLog += "\n\n${if (result.success) "Compile succeeded." else "Compile failed."}"
            compiling = false
            tab = if (result.success) ConsoleTab.Output else ConsoleTab.Errors
            if (!result.success || !runAfter) return@launch

            val mainClass = result.mainClass
            if (mainClass == null) {
                executionResult = ExecutionResult(
                    output = "",
                    errors = "",
                    timedOut = false,
                    failure = "No class with a public static main(String[]) method was found.",
                    durationMs = 0,
                )
                tab = ConsoleTab.Errors
                return@launch
            }
            running = true
            buildLog += "\nRunning $mainClass…"
            val run = application.buildService.execute(
                projectId = projectId,
                mainClass = mainClass,
                input = inputText,
                timeoutSeconds = current.executionTimeoutSeconds,
            )
            executionResult = run
            buildLog += if (run.timedOut) "\nExecution timed out after ${current.executionTimeoutSeconds}s and was interrupted." else "\nExecution finished."
            running = false
            tab = if (run.failure != null || run.errors.isNotBlank()) ConsoleTab.Errors else ConsoleTab.Output
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                if (dirty && !persist()) return@launch
                                onBack()
                            }
                        },
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                filePath.substringAfterLast('/').ifBlank { "Editor" },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (dirty) {
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    Modifier
                                        .size(6.dp)
                                        .background(MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.CircleShape),
                                )
                            }
                        }
                        Text(
                            if (compiling) "Compiling…" else if (running) "Running…" else "Java source",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { scope.launch { persist() } }, enabled = !loading) {
                        Icon(Icons.Outlined.Save, contentDescription = "Save")
                    }
                    IconButton(onClick = { compileProject(false) }, enabled = !loading && !compiling && !running) {
                        Icon(Icons.Outlined.Build, contentDescription = "Compile")
                    }
                    IconButton(onClick = { compileProject(true) }, enabled = !loading && !compiling && !running) {
                        if (running) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = "Compile and run")
                        }
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        when {
            loading -> Box(Modifier.fillMaxSize().padding(padding)) { LoadingState("Opening source file…") }
            loadError != null -> Box(Modifier.fillMaxSize().padding(padding)) {
                ErrorState(message = loadError ?: "Could not open file", onRetry = {
                    loadError = null
                    loading = true
                    filePath = initialPath
                })
            }
            else -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                Box(
                    Modifier
                        .weight(0.56f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    JavaCodeEditor(
                        value = editorValue,
                        onValueChange = {
                            editorValue = it
                            saveMessage = null
                        },
                        modifier = Modifier.fillMaxSize(),
                        fontSize = current.editorFontSize,
                        showLineNumbers = current.lineNumbers,
                        syntaxHighlighting = current.syntaxHighlighting,
                        showToolbar = current.showKeyboardToolbar,
                    )
                    if (compiling || running) {
                        LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter))
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val position = cursorPosition(editorValue)
                    Text(
                        "Ln ${position.first}, Col ${position.second}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.weight(1f))
                    if (saveMessage != null) {
                        Text(
                            saveMessage ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            if (dirty) "Unsaved changes" else "Saved locally",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Divider()
                ConsolePanel(
                    modifier = Modifier.weight(0.44f),
                    selectedTab = tab,
                    onSelectTab = { tab = it },
                    result = buildResult,
                    execution = executionResult,
                    buildLog = buildLog,
                    inputText = inputText,
                    onInputChange = { inputText = it },
                    compiling = compiling,
                    running = running,
                    onCloseOutput = {
                        buildResult = null
                        executionResult = null
                        buildLog = ""
                    },
                )
            }
        }
    }
}

@Composable
private fun ConsolePanel(
    modifier: Modifier,
    selectedTab: ConsoleTab,
    onSelectTab: (ConsoleTab) -> Unit,
    result: CompilationResult?,
    execution: ExecutionResult?,
    buildLog: String,
    inputText: String,
    onInputChange: (String) -> Unit,
    compiling: Boolean,
    running: Boolean,
    onCloseOutput: () -> Unit,
) {
    Column(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.surface,
                divider = {},
            ) {
                ConsoleTab.entries.forEach { item ->
                    Tab(
                        selected = selectedTab == item,
                        onClick = { onSelectTab(item) },
                        text = {
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selectedTab == item) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        },
                    )
                }
            }
            IconButton(onClick = onCloseOutput, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Outlined.Close, contentDescription = "Clear console", modifier = Modifier.size(16.dp))
            }
        }
        Divider()
        when (selectedTab) {
            ConsoleTab.Output -> ConsoleText(
                text = when {
                    compiling -> "Compiling…"
                    running -> "Program is running…"
                    execution?.timedOut == true -> execution.output + "\n\n[Execution timed out after the configured limit.]"
                    execution != null -> execution.output.ifBlank { "[The program produced no standard output.]" }
                    result?.success == true -> "Compilation succeeded. Press Run to execute the program."
                    else -> "No program output yet."
                },
                isError = execution?.timedOut == true,
            )
            ConsoleTab.Errors -> {
                val diagnostics = result?.diagnostics.orEmpty()
                val hasContent = diagnostics.isNotEmpty() || execution?.failure != null || execution?.errors?.isNotBlank() == true
                if (!hasContent) {
                    ConsoleText(text = "No compiler or runtime errors have been reported.", isError = false)
                } else {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
                        diagnostics.forEach { diagnostic ->
                            Row(Modifier.padding(vertical = 4.dp)) {
                                Icon(
                                    Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (diagnostic.severity == "error") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(Modifier.width(7.dp))
                                Column {
                                    Text(
                                        buildString {
                                            if (!diagnostic.file.isNullOrBlank()) append(diagnostic.file)
                                            if (diagnostic.line > 0) append(":").append(diagnostic.line)
                                            if (isNotBlank()) append(" — ")
                                            append(diagnostic.message)
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = CodeFont,
                                        color = if (diagnostic.severity == "error") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                        execution?.failure?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(it, style = MaterialTheme.typography.bodySmall, fontFamily = CodeFont, color = StudioRed)
                        }
                        execution?.errors?.takeIf { it.isNotBlank() }?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(it, style = MaterialTheme.typography.bodySmall, fontFamily = CodeFont)
                        }
                    }
                }
            }
            ConsoleTab.Input -> {
                Column(Modifier.fillMaxSize().padding(10.dp)) {
                    Text(
                        "Standard input",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        modifier = Modifier.fillMaxSize(),
                        placeholder = { Text("Text passed to System.in when the program runs") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFont),
                    )
                }
            }
            ConsoleTab.Build -> ConsoleText(
                text = buildLog.ifBlank { "No build has been run yet." },
                isError = result?.success == false,
            )
        }
    }
}

@Composable
private fun ConsoleText(text: String, isError: Boolean) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = CodeFont,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun cursorPosition(value: TextFieldValue): Pair<Int, Int> {
    val offset = value.selection.start.coerceIn(0, value.text.length)
    val before = value.text.substring(0, offset)
    val line = before.count { it == '\n' } + 1
    val column = offset - before.lastIndexOf('\n')
    return line to column
}

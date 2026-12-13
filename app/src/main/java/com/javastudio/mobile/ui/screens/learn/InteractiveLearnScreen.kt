package com.javastudio.mobile.ui.screens.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.javastudio.mobile.JavaStudioApplication
import com.javastudio.mobile.content.LearningContent
import com.javastudio.mobile.ui.components.CodeBlock
import com.javastudio.mobile.ui.components.EmptyState
import com.javastudio.mobile.ui.components.StatusPill
import com.javastudio.mobile.ui.components.StudioCard
import kotlinx.coroutines.launch

@Composable
fun InteractiveLearnScreen(
    application: JavaStudioApplication,
    lessonId: String,
    onBack: () -> Unit,
    onOpenLab: (projectId: String, path: String) -> Unit,
) {
    val lesson = LearningContent.lessons.firstOrNull { it.id == lessonId }
    val scope = rememberCoroutineScope()
    var creating by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun openLab() {
        val currentLesson = lesson ?: return
        if (creating) return
        scope.launch {
            creating = true
            error = null
            runCatching {
                val labName = "Lesson ${currentLesson.number} Lab"
                val existing = application.projectRepository.projects.value
                    .firstOrNull { it.name == labName }
                val project = existing ?: run {
                    val created = application.projectRepository.createProject(labName, "empty")
                    application.projectRepository.writeFile(
                        created.id,
                        "src/Main.java",
                        currentLesson.code.trimIndent() + "\n",
                    )
                    application.projectRepository.writeFile(
                        created.id,
                        "README.md",
                        "# ${currentLesson.title}\n\n${currentLesson.exercise}\n\nExpected output:\n\n```\n${currentLesson.expectedOutput}\n```\n",
                    )
                    created
                }
                onOpenLab(project.id, "src/Main.java")
            }.onFailure {
                error = it.message ?: "Could not create the lesson lab"
            }
            creating = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lesson?.title ?: "Lesson lab", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        if (lesson == null) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                EmptyState(
                    title = "Lesson not found",
                    message = "This lesson is not part of the offline curriculum.",
                    actionLabel = "Go back",
                    onAction = onBack,
                )
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill("Code lab")
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Lesson ${lesson.number}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Your task", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(lesson.exercise, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Expected output",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(lesson.expectedOutput, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item {
                Text("Starting source", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(7.dp))
                CodeBlock(lesson.code)
            }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("How this lab runs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "The lab opens as a real Java Studio project. Use the editor's compile and run actions to invoke the bundled ECJ and D8 pipeline. Output and diagnostics come from that local build, and this screen never marks the lesson complete on its own.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (error != null) {
                item {
                    Text(
                        error ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            item {
                Button(
                    onClick = { openLab() },
                    enabled = !creating,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (creating) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(if (creating) "Preparing project…" else "Open code lab")
                }
            }
        }
    }
}

package com.javastudio.mobile.ui.screens.home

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javastudio.mobile.JavaStudioApplication
import com.javastudio.mobile.content.LearningContent
import com.javastudio.mobile.data.model.LessonProgress
import com.javastudio.mobile.data.model.ProjectSummary
import com.javastudio.mobile.data.model.RecentFile
import com.javastudio.mobile.ui.components.EmptyState
import com.javastudio.mobile.ui.components.LinkRow
import com.javastudio.mobile.ui.components.MetaLabel
import com.javastudio.mobile.ui.components.NewProjectDialog
import com.javastudio.mobile.ui.components.QuickAction
import com.javastudio.mobile.ui.components.SectionHeader
import com.javastudio.mobile.ui.components.StatusPill
import com.javastudio.mobile.ui.components.StudioCard
import com.javastudio.mobile.ui.theme.CodeFont
import com.javastudio.mobile.ui.theme.StudioGreen
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun HomeScreen(
    application: JavaStudioApplication,
    onOpenProjects: () -> Unit,
    onCreateProject: () -> Unit,
    onOpenProject: (String) -> Unit,
    onOpenFile: (String, String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenChallenge: (String) -> Unit,
) {
    val projects by application.projectRepository.projects.collectAsStateWithLifecycle()
    val progress by application.learningRepository.lessonProgress.collectAsStateWithLifecycle(emptyList())
    val recentFiles by application.learningRepository.recentFiles.collectAsStateWithLifecycle(emptyList())
    val attempts by application.learningRepository.challengeAttempts.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    var showNewProject by remember { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }
    var createError by remember { mutableStateOf<String?>(null) }

    val completed = progress.count { it.completed }
    val continueLesson = remember(progress) { nextLesson(progress) }
    val dailyChallenge = remember { LearningContent.challenges[LocalDate.now().dayOfYear % LearningContent.challenges.size] }
    val solved = attempts.filter { it.passed }.map { it.challengeId }.distinct().size

    if (showNewProject) {
        NewProjectDialog(
            onDismiss = {
                if (!creating) {
                    showNewProject = false
                    createError = null
                }
            },
            creating = creating,
            error = createError,
            onCreate = { name, templateId ->
                scope.launch {
                    creating = true
                    createError = null
                    runCatching { application.projectRepository.createProject(name, templateId) }
                        .onSuccess { project ->
                            creating = false
                            showNewProject = false
                            onOpenProject(project.id)
                        }
                        .onFailure {
                            creating = false
                            createError = it.message ?: "Could not create project"
                        }
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 18.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            HomeHeader(projectCount = projects.size, completedLessons = completed)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction(
                    title = "New project",
                    description = "Start fresh",
                    icon = Icons.Outlined.Add,
                    onClick = { showNewProject = true },
                    modifier = Modifier.weight(1f),
                )
                QuickAction(
                    title = "Open project",
                    description = "Browse local files",
                    icon = Icons.Outlined.FolderOpen,
                    onClick = onOpenProjects,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            SectionHeader(
                title = "Recent projects",
                actionLabel = if (projects.isNotEmpty()) "View all" else null,
                onAction = if (projects.isNotEmpty()) onOpenProjects else null,
            )
        }
        if (projects.isEmpty()) {
            item {
                StudioCard {
                    EmptyState(
                        title = "No projects yet",
                        message = "Create a Java project or start from a template. Your files stay on this device.",
                        icon = Icons.Outlined.FolderOpen,
                        actionLabel = "Create project",
                        onAction = { showNewProject = true },
                    )
                }
            }
        } else {
            items(projects.take(3), key = { it.id }) { project ->
                ProjectRow(project = project, onClick = { onOpenProject(project.id) })
            }
        }
        item {
            SectionHeader(
                title = "Recently opened",
                actionLabel = if (recentFiles.isNotEmpty()) "Projects" else null,
                onAction = if (recentFiles.isNotEmpty()) onOpenProjects else null,
            )
        }
        if (recentFiles.isEmpty()) {
            item {
                StudioCard {
                    EmptyState(
                        title = "No recent files",
                        message = "Files you open in the editor will appear here for quick access.",
                        icon = Icons.Outlined.Description,
                    )
                }
            }
        } else {
            item {
                StudioCard {
                    recentFiles.take(3).forEachIndexed { index, file ->
                        RecentFileRow(file, onClick = { onOpenFile(file.projectId, file.path) })
                        if (index < recentFiles.take(3).lastIndex) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            )
                        }
                    }
                }
            }
        }
        item {
            SectionHeader(title = "Continue learning", actionLabel = "All lessons", onAction = { onOpenLesson("intro-java") })
        }
        item {
            val lesson = continueLesson
            StudioCard(onClick = { if (lesson != null) onOpenLesson(lesson.id) }) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(lesson?.track?.label ?: "Beginner")
                        Spacer(Modifier.weight(1f))
                        Text(
                            if (lesson?.track?.name == "Beginner") "Lesson ${lesson.number}" else "Next lesson",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        lesson?.title ?: "All lessons completed",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        lesson?.summary ?: "Review a topic or practice with a challenge.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { if (LearningContent.lessons.isEmpty()) 0f else completed.toFloat() / LearningContent.lessons.size },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "$completed of ${LearningContent.lessons.size} lessons complete",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = { if (lesson != null) onOpenLesson(lesson.id) },
                        ) {
                            Text(if (completed == 0) "Start" else "Resume")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
        item {
            SectionHeader(title = "Daily Java challenge", actionLabel = "Practice", onAction = { onOpenChallenge(dailyChallenge.id) })
        }
        item {
            StudioCard(onClick = { onOpenChallenge(dailyChallenge.id) }) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(dailyChallenge.difficulty.label, StudioGreen)
                        Spacer(Modifier.weight(1f))
                        Text(dailyChallenge.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(dailyChallenge.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        dailyChallenge.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open challenge", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        item {
            SectionHeader(title = "Learning progress")
        }
        item {
            StudioCard {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProgressStat(completed.toString(), "Lessons complete", Modifier.weight(1f))
                    ProgressStat(solved.toString(), "Challenges solved", Modifier.weight(1f))
                    ProgressStat(projects.size.toString(), "Projects", Modifier.weight(1f))
                }
            }
        }
        item {
            SectionHeader(title = "Java code examples")
        }
        item {
            StudioCard {
                LearningContent.examples.take(3).forEachIndexed { index, example ->
                    LinkRow(
                        title = example.title,
                        subtitle = example.description,
                        icon = Icons.Outlined.Terminal,
                        onClick = {
                            scope.launch {
                                val project = runCatching {
                                    application.projectRepository.createProject("Example ${example.title}", "empty")
                                }.getOrNull() ?: return@launch
                                application.projectRepository.writeFile(project.id, "src/Main.java", example.code + "\n")
                                onOpenFile(project.id, "src/Main.java")
                            }
                        },
                        trailing = example.difficulty,
                    )
                    if (index < 2) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        )
                    }
                }
            }
        }
        item {
            StudioCard {
                LinkRow(
                    title = "Browse the Java learning path",
                    subtitle = "18 guided lessons available offline",
                    icon = Icons.Outlined.School,
                    onClick = { onOpenLesson("intro-java") },
                )
            }
        }
    }
}

@Composable
private fun HomeHeader(projectCount: Int, completedLessons: Int) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "J",
                    fontFamily = CodeFont,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("JAVA STUDIO MOBILE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("Welcome back", style = MaterialTheme.typography.headlineMedium)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            if (projectCount == 0) "A focused offline Java workspace for your phone."
            else "$projectCount local ${if (projectCount == 1) "project" else "projects"} · $completedLessons lessons completed.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ProjectRow(project: ProjectSummary, onClick: () -> Unit) {
    StudioCard(onClick = onClick) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(project.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${project.fileCount} Java ${if (project.fileCount == 1) "file" else "files"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(Icons.Outlined.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun RecentFileRow(file: RecentFile, onClick: () -> Unit) {
    LinkRow(
        title = file.displayName,
        subtitle = file.path,
        icon = Icons.Outlined.Description,
        onClick = onClick,
    )
}

@Composable
private fun ProgressStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

private fun nextLesson(progress: List<LessonProgress>) = LearningContent.lessons
    .firstOrNull { lesson -> progress.none { it.lessonId == lesson.id && it.completed } }
    ?: LearningContent.lessons.lastOrNull()

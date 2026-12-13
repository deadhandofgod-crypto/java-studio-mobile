package com.javastudio.mobile.ui.screens.learn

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javastudio.mobile.JavaStudioApplication
import com.javastudio.mobile.content.LearningContent
import com.javastudio.mobile.ui.components.CodeBlock
import com.javastudio.mobile.ui.components.EmptyState
import com.javastudio.mobile.ui.components.StatusPill
import com.javastudio.mobile.ui.components.StudioCard
import com.javastudio.mobile.ui.theme.StudioGreen
import kotlinx.coroutines.launch

@Composable
fun LessonScreen(
    application: JavaStudioApplication,
    lessonId: String,
    onBack: () -> Unit,
    onOpenInteractive: () -> Unit,
) {
    val lesson = LearningContent.lessons.firstOrNull { it.id == lessonId }
    val progress by application.learningRepository.lessonProgress(lessonId).collectAsStateWithLifecycle(null)
    val scope = rememberCoroutineScope()
    var selectedAnswer by remember { mutableIntStateOf(-1) }
    var submitted by remember { mutableStateOf(false) }

    LaunchedEffect(lessonId) {
        if (lesson != null) application.learningRepository.markLessonOpened(lessonId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lesson?.title ?: "Lesson", maxLines = 1) },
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
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(lesson.track.label)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Lesson ${lesson.number} · ${lesson.estimatedMinutes} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.weight(1f))
                    if (progress?.completed == true) {
                        StatusPill("Completed", StudioGreen)
                    }
                }
            }
            item {
                Text(lesson.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    lesson.summary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Objectives", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        lesson.objectives.forEach { objective ->
                            Row(Modifier.padding(vertical = 3.dp)) {
                                Box(
                                    Modifier
                                        .padding(top = 6.dp)
                                        .size(5.dp)
                                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                                )
                                Spacer(Modifier.width(9.dp))
                                Text(objective, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            item {
                Text("Explanation", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(lesson.explanation, style = MaterialTheme.typography.bodyLarge)
            }
            item {
                Text("Example", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                CodeBlock(lesson.code)
            }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Expected output", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(5.dp))
                        Text(lesson.expectedOutput, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp)) {
                        Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Common mistakes", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            lesson.commonMistakes.forEach { mistake ->
                                Text("• $mistake", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Practice exercise", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(5.dp))
                        Text(lesson.exercise, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onOpenInteractive) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open interactive lab")
                        }
                    }
                }
            }
            item {
                Text("Knowledge check", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(lesson.quizQuestion, style = MaterialTheme.typography.bodyLarge)
            }
            items(lesson.quizOptions.size) { index ->
                val isSelected = selectedAnswer == index
                val correct = submitted && index == lesson.correctOption
                val wrong = submitted && isSelected && index != lesson.correctOption
                androidx.compose.material3.Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        when {
                            correct -> StudioGreen
                            wrong -> MaterialTheme.colorScheme.error
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outline
                        },
                    ),
                    color = when {
                        correct -> StudioGreen.copy(alpha = 0.1f)
                        wrong -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface
                    },
                    onClick = { if (!submitted) selectedAnswer = index },
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${('A'.code + index).toChar()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(lesson.quizOptions[index], Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        if (correct) Icon(Icons.Outlined.Check, contentDescription = null, tint = StudioGreen)
                        if (wrong) Icon(Icons.Outlined.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            submitted = true
                        },
                        enabled = selectedAnswer >= 0 && !submitted,
                    ) { Text("Check answer") }
                    if (submitted && selectedAnswer == lesson.correctOption) {
                        Button(
                            onClick = {
                                scope.launch {
                                    application.learningRepository.setLessonCompleted(lesson.id, true)
                                }
                            },
                        ) { Text(if (progress?.completed == true) "Completed" else "Complete lesson") }
                    }
                }
                if (submitted) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (selectedAnswer == lesson.correctOption) "Correct. You can mark this lesson complete."
                        else "Not quite. Review the explanation and try again.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedAnswer == lesson.correctOption) StudioGreen else MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

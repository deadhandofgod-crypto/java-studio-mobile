package com.javastudio.mobile.ui.screens.practice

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

@Composable
fun ChallengeScreen(
    application: JavaStudioApplication,
    challengeId: String,
    onBack: () -> Unit,
) {
    val challenge = LearningContent.challenges.firstOrNull { it.id == challengeId }
    val attempts by application.learningRepository.challengeAttempts(challengeId)
        .collectAsStateWithLifecycle(emptyList())
    var hintsOpen by remember { mutableStateOf(false) }
    var solutionOpen by remember { mutableStateOf(false) }
    val solved = attempts.any { it.passed }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(challenge?.title ?: "Challenge", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        if (challenge == null) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                EmptyState(
                    title = "Challenge not found",
                    message = "This challenge is not part of the offline practice set.",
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
                    StatusPill(challenge.difficulty.label)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        challenge.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.weight(1f))
                    if (solved) StatusPill("Solved", StudioGreen)
                }
            }
            item {
                Text(challenge.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(6.dp))
                Text(challenge.description, style = MaterialTheme.typography.bodyLarge)
            }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Example", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text("Input", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(challenge.exampleInput, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Text("Output", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(challenge.expectedOutput, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item {
                Text("Constraints", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(5.dp))
                challenge.constraints.forEach { constraint ->
                    Text("• $constraint", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                Text("Starter code", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(7.dp))
                CodeBlock(challenge.starterCode)
            }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text("Hints", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            TextButton(onClick = { hintsOpen = !hintsOpen }) {
                                Icon(
                                    if (hintsOpen) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = null,
                                )
                            }
                        }
                        if (hintsOpen) {
                            challenge.hints.forEachIndexed { index, hint ->
                                Text(
                                    "${index + 1}. $hint",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Test cases", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("${challenge.testCases.size}", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(4.dp))
                challenge.testCases.forEachIndexed { index, test ->
                    StudioCard(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(7.dp))
                                Text("Case ${index + 1}", style = MaterialTheme.typography.labelLarge)
                            }
                            Spacer(Modifier.height(5.dp))
                            Text("Input: ${test.input}", style = MaterialTheme.typography.bodySmall)
                            Text("Expected: ${test.expectedOutput}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Approach", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(challenge.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                TextButton(onClick = { solutionOpen = !solutionOpen }) {
                    Text(if (solutionOpen) "Hide solution" else "Show solution")
                }
                if (solutionOpen) {
                    Spacer(Modifier.height(5.dp))
                    CodeBlock(challenge.solutionCode)
                }
            }
            item {
                if (attempts.isNotEmpty()) {
                    Text("Your attempts", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(5.dp))
                    attempts.take(5).forEach { attempt ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (attempt.passed) "Passed" else "Not passed",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (attempt.passed) StudioGreen else MaterialTheme.colorScheme.error,
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                "${attempt.testsPassed}/${attempt.testsTotal} tests · score ${attempt.score}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Runnable evaluation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Challenge evaluation requires the editor compiler pipeline. Attempts are only recorded after code is compiled and tests run locally; this screen never marks a challenge solved without execution.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

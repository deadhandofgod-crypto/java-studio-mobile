package com.javastudio.mobile.ui.screens.practice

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javastudio.mobile.JavaStudioApplication
import com.javastudio.mobile.content.LearningContent
import com.javastudio.mobile.data.model.Challenge
import com.javastudio.mobile.data.model.Difficulty
import com.javastudio.mobile.ui.components.StatusPill
import com.javastudio.mobile.ui.components.StudioCard
import com.javastudio.mobile.ui.theme.StudioGreen

@Composable
fun PracticeScreen(
    application: JavaStudioApplication,
    onOpenChallenge: (String) -> Unit,
) {
    val attempts by application.learningRepository.challengeAttempts.collectAsStateWithLifecycle(emptyList())
    var filter by remember { mutableStateOf<Difficulty?>(null) }
    val solved = attempts.filter { it.passed }.map { it.challengeId }.distinct().toSet()
    val challenges = LearningContent.challenges.filter { filter == null || it.difficulty == filter }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Practice") }) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(46.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Java challenges", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${solved.size} of ${LearningContent.challenges.size} solved locally",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All") })
                    Difficulty.entries.forEach { difficulty ->
                        FilterChip(
                            selected = filter == difficulty,
                            onClick = { filter = difficulty },
                            label = { Text(difficulty.label) },
                        )
                    }
                }
            }
            items(challenges, key = { it.id }) { challenge ->
                ChallengeCard(
                    challenge = challenge,
                    solved = challenge.id in solved,
                    onClick = { onOpenChallenge(challenge.id) },
                )
            }
        }
    }
}

@Composable
private fun ChallengeCard(challenge: Challenge, solved: Boolean, onClick: () -> Unit) {
    StudioCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(challenge.difficulty.label, if (solved) StudioGreen else MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(7.dp))
                Text(
                    challenge.category,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                if (solved) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = "Solved", tint = StudioGreen, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(9.dp))
            Text(challenge.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                challenge.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Terminal, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(5.dp))
                Text(
                    "${challenge.testCases.size} test cases",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(14.dp))
                Icon(Icons.Outlined.Code, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(5.dp))
                Text("Java", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

package com.javastudio.mobile.ui.screens.projects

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
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javastudio.mobile.JavaStudioApplication
import com.javastudio.mobile.data.model.ProjectSummary
import com.javastudio.mobile.ui.components.EmptyState
import com.javastudio.mobile.ui.components.NewProjectDialog
import com.javastudio.mobile.ui.components.StudioCard
import kotlinx.coroutines.launch

@Composable
fun ProjectsScreen(
    application: JavaStudioApplication,
    onOpenProject: (String) -> Unit,
    onCreateProject: (String) -> Unit,
) {
    val projects by application.projectRepository.projects.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }
    var createError by remember { mutableStateOf<String?>(null) }
    val filtered = projects.filter { it.name.contains(query, ignoreCase = true) }

    if (showCreate) {
        NewProjectDialog(
            onDismiss = {
                if (!creating) {
                    showCreate = false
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
                        .onSuccess {
                            creating = false
                            showCreate = false
                            onCreateProject(it.id)
                        }
                        .onFailure {
                            creating = false
                            createError = it.message ?: "Could not create project"
                        }
                }
            },
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Projects") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreate = true },
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("New project") },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                placeholder = { Text("Search local projects") },
            )
            Spacer(Modifier.height(14.dp))
            if (projects.isEmpty()) {
                StudioCard(Modifier.fillMaxWidth()) {
                    EmptyState(
                        title = "Create your first project",
                        message = "Projects are stored in app-private storage. Nothing is uploaded.",
                        icon = Icons.Outlined.FolderOpen,
                        actionLabel = "New project",
                        onAction = { showCreate = true },
                    )
                }
            } else if (filtered.isEmpty()) {
                StudioCard(Modifier.fillMaxWidth()) {
                    EmptyState(
                        title = "No matching projects",
                        message = "Try a different search term.",
                        icon = Icons.Outlined.Search,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp),
                ) {
                    items(filtered, key = { it.id }) { project ->
                        ProjectListCard(project = project, onClick = { onOpenProject(project.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectListCard(project: ProjectSummary, onClick: () -> Unit) {
    StudioCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.FolderOpen,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    project.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${project.fileCount} Java ${if (project.fileCount == 1) "file" else "files"} · local",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(onClick = onClick) { Text("Open") }
        }
    }
}

package com.javastudio.mobile.ui.screens.projects

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javastudio.mobile.JavaStudioApplication
import com.javastudio.mobile.data.model.ProjectFileKind
import com.javastudio.mobile.data.model.ProjectNode
import com.javastudio.mobile.data.model.ProjectSummary
import com.javastudio.mobile.ui.components.ConfirmDeleteDialog
import com.javastudio.mobile.ui.components.EmptyState
import com.javastudio.mobile.ui.components.ErrorState
import com.javastudio.mobile.ui.components.LoadingState
import com.javastudio.mobile.ui.components.NameDialog
import com.javastudio.mobile.ui.components.StudioCard
import kotlinx.coroutines.launch

private data class EntryTarget(val node: ProjectNode?, val parent: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectScreen(
    application: JavaStudioApplication,
    projectId: String,
    onBack: () -> Unit,
    onOpenFile: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var project by remember { mutableStateOf<ProjectSummary?>(application.projectRepository.getProject(projectId)) }
    var tree by remember { mutableStateOf<List<ProjectNode>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(setOf<String>()) }
    var createFileIn by remember { mutableStateOf<EntryTarget?>(null) }
    var createFolderIn by remember { mutableStateOf<EntryTarget?>(null) }
    var renameTarget by remember { mutableStateOf<ProjectNode?>(null) }
    var deleteTarget by remember { mutableStateOf<ProjectNode?>(null) }
    var deleteProject by remember { mutableStateOf(false) }

    suspend fun reload() {
        loading = true
        error = null
        runCatching {
            project = application.projectRepository.getProject(projectId)
            tree = application.projectRepository.listTree(projectId)
        }.onFailure { error = it.message ?: "Could not load project" }
        loading = false
    }

    LaunchedEffect(projectId) { reload() }

    createFileIn?.let { target ->
        NameDialog(
            title = "New Java file",
            label = "File name",
            initialValue = "NewClass.java",
            confirmLabel = "Create",
            onDismiss = { createFileIn = null },
            onConfirm = { name ->
                createFileIn = null
                scope.launch {
                    runCatching {
                        application.projectRepository.createFile(projectId, target.parent, name)
                    }.onSuccess { onOpenFile(it) }
                        .onFailure { error = it.message }
                }
            },
        )
    }
    createFolderIn?.let { target ->
        NameDialog(
            title = "New folder",
            label = "Folder name",
            initialValue = "package",
            confirmLabel = "Create",
            onDismiss = { createFolderIn = null },
            onConfirm = { name ->
                createFolderIn = null
                scope.launch {
                    runCatching { application.projectRepository.createFolder(projectId, target.parent, name) }
                        .onFailure { error = it.message }
                    reload()
                }
            },
        )
    }
    renameTarget?.let { node ->
        NameDialog(
            title = "Rename ${if (node.isDirectory) "folder" else "file"}",
            label = "New name",
            initialValue = node.name,
            onDismiss = { renameTarget = null },
            onConfirm = { name ->
                renameTarget = null
                scope.launch {
                    runCatching { application.projectRepository.renameEntry(projectId, node.relativePath, name) }
                        .onFailure { error = it.message }
                    reload()
                }
            },
        )
    }
    deleteTarget?.let { node ->
        ConfirmDeleteDialog(
            title = "Delete ${node.name}?",
            message = "This removes the ${if (node.isDirectory) "folder and its contents" else "file"} from local storage.",
            onDismiss = { deleteTarget = null },
            onConfirm = {
                deleteTarget = null
                scope.launch {
                    runCatching { application.projectRepository.deleteEntry(projectId, node.relativePath) }
                        .onFailure { error = it.message }
                    reload()
                }
            },
        )
    }
    if (deleteProject) {
        ConfirmDeleteDialog(
            title = "Delete project?",
            message = "The project and every file in it will be permanently removed from this device.",
            onDismiss = { deleteProject = false },
            onConfirm = {
                deleteProject = false
                scope.launch {
                    runCatching { application.projectRepository.deleteProject(projectId) }
                        .onSuccess { onBack() }
                        .onFailure { error = it.message }
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(project?.name ?: "Project", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "Local project",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { createFileIn = EntryTarget(null, "") }) {
                        Icon(Icons.Outlined.NoteAdd, contentDescription = "New Java file")
                    }
                    IconButton(onClick = { createFolderIn = EntryTarget(null, "") }) {
                        Icon(Icons.Outlined.CreateNewFolder, contentDescription = "New folder")
                    }
                    IconButton(onClick = { deleteProject = true }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete project")
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
        ) {
            when {
                loading -> LoadingState("Reading project files…")
                error != null -> ErrorState(
                    message = error ?: "Unknown error",
                    onRetry = { scope.launch { reload() } },
                )
                tree.isEmpty() -> StudioCard(Modifier.fillMaxWidth()) {
                    EmptyState(
                        title = "This project is empty",
                        message = "Create a Java file or folder to begin.",
                        icon = Icons.Outlined.FolderOpen,
                        actionLabel = "New Java file",
                        onAction = { createFileIn = EntryTarget(null, "") },
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 8.dp, bottom = 32.dp),
                    ) {
                        items(flatten(tree, expanded), key = { it.relativePath }) { node ->
                            ProjectTreeRow(
                                node = node,
                                expanded = node.relativePath in expanded,
                                depth = node.relativePath.count { it == '/' },
                                onClick = {
                                    if (node.isDirectory) {
                                        expanded = if (node.relativePath in expanded) expanded - node.relativePath
                                        else expanded + node.relativePath
                                    } else {
                                        onOpenFile(node.relativePath)
                                    }
                                },
                                onRename = { renameTarget = node },
                                onDelete = { deleteTarget = node },
                                onCreateFile = { createFileIn = EntryTarget(node, node.relativePath) },
                                onCreateFolder = { createFolderIn = EntryTarget(node, node.relativePath) },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun flatten(nodes: List<ProjectNode>, expanded: Set<String>, depth: Int = 0): List<ProjectNode> {
    val result = mutableListOf<ProjectNode>()
    nodes.forEach { node ->
        result += node
        if (node.isDirectory && node.relativePath in expanded) {
            result += flatten(node.children, expanded, depth + 1)
        }
    }
    return result
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ProjectTreeRow(
    node: ProjectNode,
    expanded: Boolean,
    depth: Int,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onCreateFile: () -> Unit,
    onCreateFolder: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = { menu = true })
                .padding(start = (8 + depth * 18).dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = when {
                    node.isDirectory && expanded -> Icons.Outlined.FolderOpen
                    node.isDirectory -> Icons.Outlined.Folder
                    node.kind == ProjectFileKind.Java -> Icons.Outlined.PlayArrow
                    else -> Icons.Outlined.Description
                },
                contentDescription = null,
                tint = if (node.kind == ProjectFileKind.Java) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    node.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (node.kind == ProjectFileKind.Java) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (node.isDirectory) {
                    Text(
                        "${node.children.size} items",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "File actions", modifier = Modifier.size(18.dp))
            }
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            if (node.isDirectory) {
                DropdownMenuItem(
                    text = { Text("New Java file") },
                    leadingIcon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                    onClick = { menu = false; onCreateFile() },
                )
                DropdownMenuItem(
                    text = { Text("New folder") },
                    leadingIcon = { Icon(Icons.Outlined.CreateNewFolder, contentDescription = null) },
                    onClick = { menu = false; onCreateFolder() },
                )
            }
            DropdownMenuItem(
                text = { Text("Rename") },
                leadingIcon = { Icon(Icons.Outlined.DriveFileRenameOutline, contentDescription = null) },
                onClick = { menu = false; onRename() },
            )
            DropdownMenuItem(
                text = { Text("Delete") },
                leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                onClick = { menu = false; onDelete() },
            )
        }
    }
}

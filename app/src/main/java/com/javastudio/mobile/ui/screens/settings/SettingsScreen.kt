package com.javastudio.mobile.ui.screens.settings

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javastudio.mobile.JavaStudioApplication
import com.javastudio.mobile.data.settings.AppSettings
import com.javastudio.mobile.data.settings.ThemeMode
import com.javastudio.mobile.ui.components.ConfirmDeleteDialog
import com.javastudio.mobile.ui.components.StudioCard
import com.javastudio.mobile.ui.theme.AccentChoice
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(application: JavaStudioApplication) {
    val settings by application.settingsRepository.settings.collectAsStateWithLifecycle(null)
    val projects by application.projectRepository.projects.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    var showClearData by remember { mutableStateOf(false) }
    val current = settings ?: AppSettings()

    if (showClearData) {
        ConfirmDeleteDialog(
            title = "Clear learning data?",
            message = "Lesson completion, challenge attempts, and recent files will be removed. Projects and source files will not be deleted.",
            onDismiss = { showClearData = false },
            onConfirm = {
                showClearData = false
                scope.launch {
                    application.learningRepository.clearLessonProgress()
                    application.learningRepository.clearChallengeAttempts()
                    application.learningRepository.clearRecentFiles()
                }
            },
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { SettingsSectionTitle("Appearance", Icons.Outlined.Palette) }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Theme", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = current.themeMode == mode,
                                    onClick = { scope.launch { application.settingsRepository.setTheme(mode) } },
                                    label = { Text(mode.label) },
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Accent", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AccentChoice.entries.forEach { accent ->
                                Box(
                                    Modifier
                                        .size(34.dp)
                                        .background(
                                            if (current.themeMode == ThemeMode.Light) accent.light else accent.dark,
                                            CircleShape,
                                        )
                                        .padding(3.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (current.accent == accent) {
                                        Box(
                                            Modifier
                                                .size(10.dp)
                                                .background(MaterialTheme.colorScheme.surface, CircleShape),
                                        )
                                    }
                                }
                                TextButton(onClick = { scope.launch { application.settingsRepository.setAccent(accent) } }) {
                                    Text(accent.label)
                                }
                            }
                        }
                    }
                }
            }
            item { SettingsSectionTitle("Editor", Icons.Outlined.Code) }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        StepperSetting(
                            title = "Font size",
                            value = "${current.editorFontSize} sp",
                            onDecrease = {
                                scope.launch { application.settingsRepository.setEditorFontSize(current.editorFontSize - 1) }
                            },
                            onIncrease = {
                                scope.launch { application.settingsRepository.setEditorFontSize(current.editorFontSize + 1) }
                            },
                        )
                        SettingSwitch("Line numbers", current.lineNumbers) {
                            scope.launch { application.settingsRepository.setLineNumbers(it) }
                        }
                        SettingSwitch("Syntax highlighting", current.syntaxHighlighting) {
                            scope.launch { application.settingsRepository.setSyntaxHighlighting(it) }
                        }
                        SettingSwitch("Auto save", current.autoSave) {
                            scope.launch { application.settingsRepository.setAutoSave(it) }
                        }
                        SettingSwitch("Auto indent", current.autoIndent) {
                            scope.launch { application.settingsRepository.setAutoIndent(it) }
                        }
                        SettingSwitch("Word wrap", current.wordWrap) {
                            scope.launch { application.settingsRepository.setWordWrap(it) }
                        }
                        SettingSwitch("Programming toolbar", current.showKeyboardToolbar) {
                            scope.launch { application.settingsRepository.setKeyboardToolbar(it) }
                        }
                    }
                }
            }
            item { SettingsSectionTitle("Console and execution", Icons.Outlined.Terminal) }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        StepperSetting(
                            title = "Console font size",
                            value = "${current.consoleFontSize} sp",
                            onDecrease = {
                                scope.launch { application.settingsRepository.setConsoleFontSize(current.consoleFontSize - 1) }
                            },
                            onIncrease = {
                                scope.launch { application.settingsRepository.setConsoleFontSize(current.consoleFontSize + 1) }
                            },
                        )
                        StepperSetting(
                            title = "Execution timeout",
                            value = "${current.executionTimeoutSeconds} s",
                            onDecrease = {
                                scope.launch { application.settingsRepository.setExecutionTimeout(current.executionTimeoutSeconds - 1) }
                            },
                            onIncrease = {
                                scope.launch { application.settingsRepository.setExecutionTimeout(current.executionTimeoutSeconds + 1) }
                            },
                        )
                        Text(
                            "A timeout stops the app from waiting and interrupts the worker thread, but it cannot guarantee that program code stops. Program cancellation is not available in this build, and this is not a security sandbox.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item { SettingsSectionTitle("Storage", Icons.Outlined.Storage) }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Local projects", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${projects.size} ${if (projects.size == 1) "project" else "projects"} · ${projects.sumOf { it.fileCount }} Java files",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(Icons.Outlined.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(10.dp))
                        TextButton(onClick = { showClearData = true }) {
                            Icon(Icons.Outlined.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Clear learning data")
                        }
                    }
                }
            }
            item { SettingsSectionTitle("About and safety", Icons.Outlined.Info) }
            item {
                StudioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Security, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Execution isolation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Java Studio Mobile 1.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Compiled programs run inside this app process. Timeouts stop the app from waiting and interrupt the worker, but cannot forcibly terminate code that ignores interruption. Java code is not treated as a hardened security sandbox. Only run code you trust.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Project files stay in app-private storage. The app has no network permission.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(7.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingSwitch(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun StepperSetting(
    title: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onDecrease) { Text("−") }
        Text(value, Modifier.padding(horizontal = 10.dp), style = MaterialTheme.typography.labelLarge)
        OutlinedButton(onClick = onIncrease) { Text("+") }
    }
}

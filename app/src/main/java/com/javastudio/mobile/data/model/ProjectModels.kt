package com.javastudio.mobile.data.model

import java.io.File

enum class ProjectFileKind { Java, Kotlin, Markdown, Folder, Text, Other }

data class ProjectSummary(
    val id: String,
    val name: String,
    val directory: File,
    val lastModified: Long,
    val fileCount: Int,
    val hasErrors: Boolean = false,
)

data class ProjectNode(
    val name: String,
    val relativePath: String,
    val isDirectory: Boolean,
    val kind: ProjectFileKind,
    val children: List<ProjectNode> = emptyList(),
)

data class ProjectTemplate(
    val id: String,
    val name: String,
    val description: String,
    val files: Map<String, String>,
)

data class ExampleSnippet(
    val id: String,
    val title: String,
    val description: String,
    val difficulty: String,
    val code: String,
    val output: String,
)

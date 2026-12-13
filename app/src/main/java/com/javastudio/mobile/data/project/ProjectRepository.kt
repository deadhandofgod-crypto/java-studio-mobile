package com.javastudio.mobile.data.project

import android.content.Context
import com.javastudio.mobile.data.model.ProjectFileKind
import com.javastudio.mobile.data.model.ProjectNode
import com.javastudio.mobile.data.model.ProjectSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.UUID

class ProjectRepository(private val context: Context) {
    private val projectsRoot = File(context.filesDir, "projects").apply { mkdirs() }
    private val _projects = MutableStateFlow<List<ProjectSummary>>(emptyList())
    val projects: StateFlow<List<ProjectSummary>> = _projects.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _projects.value = scanProjects()
    }

    fun getProject(id: String): ProjectSummary? {
        val dir = safeProjectDir(id) ?: return null
        if (!dir.isDirectory) return null
        return readProject(dir)
    }

    suspend fun createProject(name: String, templateId: String = "empty"): ProjectSummary =
        withContext(Dispatchers.IO) {
            val cleanName = name.trim().ifBlank { "Untitled Project" }
            val id = slug(cleanName) + "-" + UUID.randomUUID().toString().take(6)
            val dir = File(projectsRoot, id)
            if (!dir.mkdirs()) throw IOException("Could not create project directory")
            val template = ProjectTemplates.byId(templateId)
            template.files.forEach { (relative, content) ->
                val target = safeChild(dir, relative)
                target.parentFile?.mkdirs()
                target.writeText(content.trimIndent() + "\n", Charsets.UTF_8)
            }
            writeMetadata(dir, cleanName)
            refresh()
            readProject(dir) ?: error("Project creation failed")
        }

    suspend fun renameProject(id: String, newName: String) = withContext(Dispatchers.IO) {
        val dir = requireProject(id)
        val clean = newName.trim()
        require(clean.isNotBlank()) { "Project name cannot be empty" }
        writeMetadata(dir, clean)
        refresh()
    }

    suspend fun duplicateProject(id: String): ProjectSummary = withContext(Dispatchers.IO) {
        val source = requireProject(id)
        val sourceMeta = readProject(source) ?: error("Project not found")
        val newId = slug(sourceMeta.name + " Copy") + "-" + UUID.randomUUID().toString().take(6)
        val target = File(projectsRoot, newId)
        copyDirectory(source, target)
        writeMetadata(target, sourceMeta.name + " Copy")
        refresh()
        readProject(target) ?: error("Could not duplicate project")
    }

    suspend fun deleteProject(id: String) = withContext(Dispatchers.IO) {
        val dir = requireProject(id)
        if (!deleteRecursively(dir)) throw IOException("Some project files could not be deleted")
        refresh()
    }

    suspend fun listTree(id: String): List<ProjectNode> = withContext(Dispatchers.IO) {
        val dir = requireProject(id)
        val children = dir.listFiles()
            ?.filterNot { it.name == METADATA_DIR }
            ?.sortedWith(compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase() })
            ?.mapNotNull { toNode(dir, it) }
            .orEmpty()
        children
    }

    suspend fun readFile(projectId: String, relativePath: String): String = withContext(Dispatchers.IO) {
        val dir = requireProject(projectId)
        val file = safeChild(dir, relativePath)
        if (!file.isFile) throw IOException("File does not exist")
        file.readText(Charsets.UTF_8)
    }

    suspend fun writeFile(projectId: String, relativePath: String, content: String) =
        withContext(Dispatchers.IO) {
            val dir = requireProject(projectId)
            val file = safeChild(dir, relativePath)
            file.parentFile?.mkdirs()
            file.writeText(content, Charsets.UTF_8)
            touchMetadata(dir)
            refresh()
        }

    suspend fun createFile(projectId: String, parent: String, name: String): String =
        withContext(Dispatchers.IO) {
            val dir = requireProject(projectId)
            val clean = validateEntryName(name)
            val parentDir = if (parent.isBlank()) dir else safeChild(dir, parent)
            parentDir.mkdirs()
            val target = File(parentDir, clean)
            if (target.exists()) throw IOException("A file with that name already exists")
            val content = if (clean.endsWith(".java")) {
                "public class ${clean.removeSuffix(".java")} {\n    \n}\n"
            } else ""
            target.writeText(content, Charsets.UTF_8)
            touchMetadata(dir)
            target.relativeTo(dir).invariantSeparatorsPath
        }

    suspend fun createFolder(projectId: String, parent: String, name: String): String =
        withContext(Dispatchers.IO) {
            val dir = requireProject(projectId)
            val clean = validateEntryName(name)
            val parentDir = if (parent.isBlank()) dir else safeChild(dir, parent)
            val target = File(parentDir, clean)
            if (!target.mkdirs()) throw IOException("A folder with that name already exists")
            touchMetadata(dir)
            target.relativeTo(dir).invariantSeparatorsPath
        }

    suspend fun renameEntry(projectId: String, relativePath: String, newName: String) =
        withContext(Dispatchers.IO) {
            if (relativePath.isBlank()) throw IOException("The project root cannot be renamed here")
            val dir = requireProject(projectId)
            val source = safeChild(dir, relativePath)
            if (!source.exists()) throw IOException("File does not exist")
            val target = File(source.parentFile, validateEntryName(newName))
            if (target.exists()) throw IOException("An item with that name already exists")
            if (!source.renameTo(target)) throw IOException("Could not rename item")
            touchMetadata(dir)
            refresh()
        }

    suspend fun deleteEntry(projectId: String, relativePath: String) = withContext(Dispatchers.IO) {
        if (relativePath.isBlank()) throw IOException("Use Delete Project for the project root")
        val dir = requireProject(projectId)
        val target = safeChild(dir, relativePath)
        if (!deleteRecursively(target)) throw IOException("Some files could not be deleted")
        touchMetadata(dir)
        refresh()
    }

    suspend fun javaSources(projectId: String): List<File> = withContext(Dispatchers.IO) {
        val dir = requireProject(projectId)
        dir.walkTopDown()
            .filter { it.isFile && it.extension == "java" && !it.path.contains("${File.separator}$METADATA_DIR") }
            .toList()
    }

    fun exportableProject(id: String): File = requireProject(id)

    private fun requireProject(id: String): File {
        val dir = safeProjectDir(id)
        require(dir != null && dir.isDirectory) { "Project not found" }
        return dir
    }

    private fun scanProjects(): List<ProjectSummary> = projectsRoot.listFiles()
        ?.filter { it.isDirectory }
        ?.mapNotNull { readProject(it) }
        ?.sortedByDescending { it.lastModified }
        .orEmpty()

    private fun readProject(dir: File): ProjectSummary? {
        if (!dir.isDirectory) return null
        val meta = metadataFile(dir)
        val name = if (meta.isFile && meta.length() > 0) {
            runCatching { JSONObject(meta.readText()).optString("name") }.getOrNull()
        } else null
        val display = name?.takeIf { it.isNotBlank() } ?: dir.name
        val fileCount = dir.walkTopDown()
            .count { it.isFile && it.name != METADATA_FILE_NAME && it.extension == "java" }
        return ProjectSummary(dir.name, display, dir, dir.lastModified(), fileCount)
    }

    private fun writeMetadata(dir: File, name: String) {
        val metaDir = File(dir, METADATA_DIR).apply { mkdirs() }
        File(metaDir, METADATA_FILE_NAME).writeText(
            JSONObject().put("name", name).put("updatedAt", System.currentTimeMillis()).toString(),
            Charsets.UTF_8,
        )
    }

    private fun touchMetadata(dir: File) {
        val existing = readProject(dir)?.name ?: dir.name
        writeMetadata(dir, existing)
    }

    private fun metadataFile(dir: File) = File(File(dir, METADATA_DIR), METADATA_FILE_NAME)

    private fun safeProjectDir(id: String): File? {
        if (id.isBlank() || id.contains('/') || id.contains('\\')) return null
        val candidate = File(projectsRoot, id)
        return candidate.takeIf { it.canonicalFile.parentFile == projectsRoot.canonicalFile }
    }

    private fun safeChild(root: File, relative: String): File {
        require(relative.isNotBlank()) { "Path cannot be blank" }
        val candidate = File(root, relative).canonicalFile
        val canonicalRoot = root.canonicalFile
        require(candidate.path == canonicalRoot.path || candidate.path.startsWith(canonicalRoot.path + File.separator)) {
            "Path escapes the project directory"
        }
        return candidate
    }

    private fun validateEntryName(name: String): String {
        val clean = name.trim()
        require(clean.isNotBlank()) { "Name cannot be empty" }
        require(!clean.contains('/') && !clean.contains('\\')) { "Name cannot contain slashes" }
        require(clean != "." && clean != "..") { "Invalid name" }
        return clean
    }

    private fun slug(value: String): String = value.lowercase()
        .replace(Regex("[^a-z0-9]+"), "-")
        .trim('-')
        .ifBlank { "project" }
        .take(40)

    private fun toNode(root: File, file: File): ProjectNode? {
        if (file.name == METADATA_DIR) return null
        val relative = file.relativeTo(root).invariantSeparatorsPath
        return if (file.isDirectory) {
            ProjectNode(
                name = file.name,
                relativePath = relative,
                isDirectory = true,
                kind = ProjectFileKind.Folder,
                children = file.listFiles()
                    ?.sortedWith(compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase() })
                    ?.mapNotNull { toNode(root, it) }
                    .orEmpty(),
            )
        } else {
            ProjectNode(file.name, relative, false, kindFor(file.extension.lowercase()))
        }
    }

    private fun kindFor(extension: String): ProjectFileKind = when (extension) {
        "java" -> ProjectFileKind.Java
        "kt", "kts" -> ProjectFileKind.Kotlin
        "md" -> ProjectFileKind.Markdown
        else -> ProjectFileKind.Text
    }

    private fun copyDirectory(source: File, target: File) {
        if (!source.isDirectory) throw IOException("Project is not a directory")
        target.mkdirs()
        source.listFiles()?.forEach { child ->
            val destination = File(target, child.name)
            if (child.isDirectory) copyDirectory(child, destination) else child.copyTo(destination, overwrite = true)
        }
    }

    private fun deleteRecursively(file: File): Boolean {
        if (file.isDirectory) {
            file.listFiles()?.forEach { child ->
                if (!deleteRecursively(child)) return false
            }
        }
        return file.delete()
    }

    private companion object {
        const val METADATA_DIR = ".javastudio"
        const val METADATA_FILE_NAME = "project.json"
    }
}

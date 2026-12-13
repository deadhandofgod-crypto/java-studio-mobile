package com.javastudio.mobile.data.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectTemplatesTest {
    @Test
    fun templatesHaveUniqueIdsAndJavaEntryPoints() {
        val templates = ProjectTemplates.all
        assertTrue("Templates must be available", templates.isNotEmpty())
        assertEquals("Template IDs must be unique", templates.size, templates.map { it.id }.distinct().size)
        templates.forEach { template ->
            assertTrue("${template.id} must have a name", template.name.isNotBlank())
            assertTrue("${template.id} must contain files", template.files.isNotEmpty())
            assertTrue(
                "${template.id} must include Main.java",
                template.files.keys.any { it.endsWith("Main.java") },
            )
        }
    }

    @Test
    fun knownTemplateLookupFallsBackToARealTemplate() {
        assertEquals("empty", ProjectTemplates.byId("empty").id)
        assertNotNull(ProjectTemplates.byId("missing-template"))
        assertEquals(ProjectTemplates.all.first().id, ProjectTemplates.byId("missing-template").id)
    }
}

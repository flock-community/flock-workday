package community.flock.eco.workday.application.project.domain.services

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.project.domain.model.ProjectForm
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.assertEquals

class ProjectServiceTest(
    @Autowired val projectService: ProjectService,
) : WorkdayIntegrationTest() {
    @Test
    fun `a project keeps its code when it is updated`() {
        val project = projectService.create(ProjectForm(name = "Before"))

        val updated = projectService.update(project.code, ProjectForm(name = "After"))

        assertEquals(project.copy(name = "After"), updated)
        assertEquals(updated, projectService.findByCode(project.code))
    }
}

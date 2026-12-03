package community.flock.eco.workday.application.assignment.adapters.outbound.project

import community.flock.eco.workday.application.assignment.domain.model.AssignmentProject
import community.flock.eco.workday.application.assignment.domain.ports.ProjectPort
import community.flock.eco.workday.application.project.domain.services.ProjectService
import org.springframework.stereotype.Component

// The assignment slice takes the projects from the domain service of the project slice
@Component
class AssignmentProjectAdapter(
    private val projectService: ProjectService,
) : ProjectPort {
    override fun findByCode(code: String): AssignmentProject? = projectService.findByCode(code)?.toAssignmentProject()

    override fun findAllByInternalIds(ids: Set<Long>): List<AssignmentProject> =
        projectService.findAllByInternalIds(ids).map { it.toAssignmentProject() }
}

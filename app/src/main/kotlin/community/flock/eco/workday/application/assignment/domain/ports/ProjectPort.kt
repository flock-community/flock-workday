package community.flock.eco.workday.application.assignment.domain.ports

import community.flock.eco.workday.application.project.domain.model.Project

/** The projects of the project slice, as the assignment slice uses them. */
interface ProjectPort {
    /** The project with [code], if there is one. */
    fun findByCode(code: String): Project?
}

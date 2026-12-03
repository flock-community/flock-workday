package community.flock.eco.workday.application.assignment.adapters.outbound.project

import community.flock.eco.workday.application.assignment.domain.model.AssignmentProject
import community.flock.eco.workday.application.project.domain.model.Project
import community.flock.kmapper.mapper

/** A project of the project slice as the assignment slice knows it. */
fun Project.toAssignmentProject(): AssignmentProject = mapper()

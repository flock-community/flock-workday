package community.flock.eco.workday.application.assignment.adapters.outbound.job

import community.flock.eco.workday.application.assignment.domain.model.AssignmentJob
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.kmapper.mapper

/** A job of the job slice as the assignment slice knows it. */
fun Job.toAssignmentJob(): AssignmentJob = mapper()

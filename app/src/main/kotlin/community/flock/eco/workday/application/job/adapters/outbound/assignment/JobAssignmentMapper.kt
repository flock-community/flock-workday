package community.flock.eco.workday.application.job.adapters.outbound.assignment

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.job.domain.model.JobAssignment
import community.flock.kmapper.mapper

/** An assignment of the assignment slice as the job slice knows it. */
fun Assignment.toJobAssignment(): JobAssignment =
    mapper {
        clientName = it.client.name
        personName = it.person.getFullName()
    }

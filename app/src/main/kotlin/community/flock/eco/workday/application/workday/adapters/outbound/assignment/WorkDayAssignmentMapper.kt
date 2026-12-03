package community.flock.eco.workday.application.workday.adapters.outbound.assignment

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.model.AssignmentClient
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPerson
import community.flock.eco.workday.application.assignment.domain.model.AssignmentProject
import community.flock.eco.workday.application.workday.domain.model.WorkDayAssignment
import community.flock.eco.workday.application.workday.domain.model.WorkDayClient
import community.flock.eco.workday.application.workday.domain.model.WorkDayPerson
import community.flock.eco.workday.application.workday.domain.model.WorkDayProject
import community.flock.kmapper.mapper

/** An assignment of the assignment slice as the workday slice knows it. */
fun Assignment.toWorkDayAssignment(): WorkDayAssignment =
    mapper {
        client = it.client.toWorkDayClient()
        person = it.person.toWorkDayPerson()
        project = it.project?.toWorkDayProject()
    }

private fun AssignmentClient.toWorkDayClient(): WorkDayClient = mapper()

private fun AssignmentPerson.toWorkDayPerson(): WorkDayPerson = mapper()

private fun AssignmentProject.toWorkDayProject(): WorkDayProject = mapper()

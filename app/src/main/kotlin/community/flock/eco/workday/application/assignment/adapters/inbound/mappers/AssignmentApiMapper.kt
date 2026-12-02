package community.flock.eco.workday.application.assignment.adapters.inbound.mappers

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.model.AssignmentForm
import community.flock.eco.workday.application.client.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.project.adapters.inbound.mappers.produce
import community.flock.kmapper.mapper
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.Assignment as AssignmentApi
import community.flock.eco.workday.api.model.AssignmentForm as AssignmentFormApi
import community.flock.eco.workday.api.model.Person as PersonApi

/**
 * [totalHours] are the hours worked on the assignment so far, when the response has to show
 * them; the costs are those hours at the hourly rate of [this] assignment.
 */
fun Assignment.produce(totalHours: Int? = null): AssignmentApi =
    mapper {
        id = it.internalId
        from = it.from.toString()
        to = it.to?.toString()
        this.totalHours = totalHours
        totalCosts = totalHours?.let { hours -> (BigDecimal(hours) * BigDecimal(it.hourlyRate)).toDouble() }
        client = it.client.produce()
        person = it.person.produceAssignee()
        project = it.project?.produce()
    }

/** The person of an assignment, without address, user and photo. */
private fun Person.produceAssignee(): PersonApi =
    mapper {
        id = it.internalId
        uuid = it.uuid.toString()
        birthdate = it.birthdate?.toString()
        joinDate = it.joinDate?.toString()
        lastActiveAt = it.lastActiveAt?.toString()
        address = null
        user = null
        fullName = it.getFullName()
        photo = null
    }

fun AssignmentFormApi.consume(): AssignmentForm =
    mapper {
        personId = it.personId?.let(UUID::fromString) ?: error("personId is required")
        clientCode = it.clientCode ?: error("clientCode is required")
        hourlyRate = it.hourlyRate ?: 0.0
        hoursPerWeek = it.hoursPerWeek ?: 0
        from = it.from?.let(LocalDate::parse) ?: error("from is required")
        to = it.to?.let(LocalDate::parse)
    }

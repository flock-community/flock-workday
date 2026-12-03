package community.flock.eco.workday.application.aggregation.adapters.outbound.assignment

import community.flock.eco.workday.application.aggregation.domain.model.Assignment
import community.flock.eco.workday.application.aggregation.domain.model.Client
import community.flock.eco.workday.application.aggregation.domain.model.Person
import community.flock.eco.workday.application.aggregation.domain.ports.AssignmentPort
import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.assignment.domain.model.Assignment as AssignmentModel

// The aggregation slice takes the assignments from the domain service of the assignment slice
@Component
class AggregationAssignmentAdapter(
    private val assignmentService: AssignmentService,
) : AssignmentPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Assignment> = assignmentService.findAllActive(from, to).map { it.toSource() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Assignment> = assignmentService.findAllActiveByPerson(from, to, personUuid).map { it.toSource() }

    private fun AssignmentModel.toSource(): Assignment =
        Assignment(
            internalId = internalId,
            code = code,
            role = role,
            from = from,
            to = to,
            hourlyRate = hourlyRate,
            hoursPerWeek = hoursPerWeek,
            client = Client(client.internalId, client.code, client.name),
            person = Person(person.internalId, person.uuid, person.firstname, person.lastname, person.active),
        )
}

package community.flock.eco.workday.application.aggregation.adapters.outbound.assignment

import community.flock.eco.workday.application.aggregation.domain.ports.AssignmentPort
import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The aggregation slice takes the assignments from the domain service of the assignment slice
@Component
class AggregationAssignmentAdapter(
    private val assignmentService: AssignmentService,
) : AssignmentPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Assignment> = assignmentService.findAllActive(from, to)

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Assignment> = assignmentService.findAllActiveByPerson(from, to, personUuid)
}

package community.flock.eco.workday.application.assignment.service

import community.flock.eco.workday.application.assignment.adapters.outbound.database.AssignmentRepository
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment
import community.flock.eco.workday.application.common.util.toNullable
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

/**
 * Looks up the JPA entity of an assignment, for slices whose own entities reference [Assignment]
 * or that work on entities, and that do not have an isolated domain yet. Slices with an isolated
 * domain use the domain AssignmentService.
 */
@Component
class AssignmentEntityFinder(
    private val assignmentRepository: AssignmentRepository,
) {
    fun findByCode(code: String): Assignment? = assignmentRepository.findByCode(code).toNullable()

    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Assignment> = assignmentRepository.findAllActive(from, to)

    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personCode: UUID,
    ): List<Assignment> = assignmentRepository.findAllActiveByPerson(from, to, personCode)
}

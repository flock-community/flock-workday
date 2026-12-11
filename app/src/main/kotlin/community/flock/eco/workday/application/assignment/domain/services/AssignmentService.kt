package community.flock.eco.workday.application.assignment.domain.services

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.model.AssignmentClientNotFoundException
import community.flock.eco.workday.application.assignment.domain.model.AssignmentForm
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPaging
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPersonNotFoundException
import community.flock.eco.workday.application.assignment.domain.ports.AssignmentPersistencePort
import community.flock.eco.workday.application.assignment.domain.ports.ClientPort
import community.flock.eco.workday.application.assignment.domain.ports.PersonPort
import community.flock.eco.workday.application.assignment.domain.ports.ProjectPort
import community.flock.eco.workday.application.common.domain.model.Page
import java.time.LocalDate
import java.util.UUID

class AssignmentService(
    private val assignmentRepository: AssignmentPersistencePort,
    private val clientPort: ClientPort,
    private val personPort: PersonPort,
    private val projectPort: ProjectPort,
) {
    fun findByCode(code: String): Assignment? = assignmentRepository.findByCode(code)

    /** The assignments with one of the internal [ids], in one go; an id without a assignment is left out. */
    fun findAllByInternalIds(ids: Collection<Long>): List<Assignment> = assignmentRepository.findAllByInternalIds(ids.toSet())

    fun findAllByPersonUuid(
        personUuid: UUID,
        paging: AssignmentPaging = AssignmentPaging.Unpaged(),
    ): Page<Assignment> = assignmentRepository.findAllByPersonUuid(personUuid, paging)

    fun findAllByPersonUserCode(
        userCode: String,
        paging: AssignmentPaging = AssignmentPaging.Unpaged(),
    ): Page<Assignment> = assignmentRepository.findAllByPersonUserCode(userCode, paging)

    fun findAllByToAfterOrToNull(
        to: LocalDate,
        paging: AssignmentPaging,
    ): Page<Assignment> = assignmentRepository.findAllByToAfterOrToNull(to, paging)

    fun findByProjectCode(
        projectCode: String,
        paging: AssignmentPaging,
    ): Page<Assignment> = assignmentRepository.findByProjectCode(projectCode, paging)

    fun create(form: AssignmentForm): Assignment = assignmentRepository.save(form.internalize())

    fun update(
        code: String,
        form: AssignmentForm,
    ): Assignment? = findByCode(code)?.let { assignmentRepository.save(form.internalize(it)) }

    fun deleteByCode(code: String) = assignmentRepository.deleteByCode(code)

    /**
     * Builds the assignment to persist. The client has to exist, a project code that is not
     * known leaves the assignment without a project. An assignment stays with its person:
     * the person of the form only counts for a new assignment. Every save gives the
     * assignment a new code, also an update, as it always has.
     */
    private fun AssignmentForm.internalize(existing: Assignment? = null): Assignment =
        Assignment(
            internalId = existing?.internalId ?: 0,
            code = UUID.randomUUID().toString(),
            role = role,
            from = from,
            to = to,
            hourlyRate = hourlyRate,
            hoursPerWeek = hoursPerWeek,
            client = clientPort.findByCode(clientCode) ?: throw AssignmentClientNotFoundException(),
            person =
                existing?.person
                    ?: personPort.findByUuid(personId)
                    ?: throw AssignmentPersonNotFoundException(),
            project = projectCode?.let { projectPort.findByCode(it) },
        )

    /** The assignments that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Assignment> = assignmentRepository.findAllActive(from, to)

    /** The assignments of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Assignment> = assignmentRepository.findAllActiveByPerson(from, to, personUuid)
}

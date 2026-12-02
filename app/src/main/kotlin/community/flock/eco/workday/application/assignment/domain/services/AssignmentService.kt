package community.flock.eco.workday.application.assignment.domain.services

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.model.AssignmentClientNotFoundException
import community.flock.eco.workday.application.assignment.domain.model.AssignmentForm
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPaging
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPersonNotFoundException
import community.flock.eco.workday.application.assignment.domain.ports.AssignmentPersistencePort
import community.flock.eco.workday.application.client.domain.ports.ClientPersistencePort
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort
import community.flock.eco.workday.application.project.domain.ports.ProjectPersistencePort
import java.time.LocalDate
import java.util.UUID

class AssignmentService(
    private val assignmentRepository: AssignmentPersistencePort,
    private val clientRepository: ClientPersistencePort,
    private val personRepository: PersonPersistencePort,
    private val projectRepository: ProjectPersistencePort,
) {
    fun findByCode(code: String): Assignment? = assignmentRepository.findByCode(code)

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
            client = clientRepository.findByCode(clientCode) ?: throw AssignmentClientNotFoundException(),
            person =
                existing?.person
                    ?: personRepository.findByUuid(personId)
                    ?: throw AssignmentPersonNotFoundException(),
            project = projectCode?.let { projectRepository.findByCode(it) },
        )
}

package community.flock.eco.workday.application.assignment.adapters.outbound.database

import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPaging
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPerson
import community.flock.eco.workday.application.assignment.domain.ports.AssignmentPersistencePort
import community.flock.eco.workday.application.assignment.domain.ports.ClientPort
import community.flock.eco.workday.application.assignment.domain.ports.JobPort
import community.flock.eco.workday.application.assignment.domain.ports.PersonPort
import community.flock.eco.workday.application.assignment.domain.ports.ProjectPort
import community.flock.eco.workday.application.common.adapters.outbound.database.UnsortablePropertyException
import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.page
import community.flock.eco.workday.application.common.adapters.outbound.database.refersToOtherSlice
import community.flock.eco.workday.application.common.adapters.outbound.database.sortedBy
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Sort
import jakarta.persistence.EntityManager
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment as AssignmentEntity
import org.springframework.data.domain.Page as SpringPage
import org.springframework.data.domain.Sort as SpringSort

// An assignment refers to its client, person, project and job by id only: they come from their own
// slices, through the ports of the assignment slice, loaded in one go for a list of assignments.
@Component
@Transactional
class AssignmentPersistenceAdapter(
    private val assignmentRepository: AssignmentRepository,
    private val clientPort: ClientPort,
    private val personPort: PersonPort,
    private val projectPort: ProjectPort,
    private val jobPort: JobPort,
    private val entityManager: EntityManager,
) : AssignmentPersistencePort {
    override fun findByCode(code: String): Assignment? =
        assignmentRepository
            .findByCode(code)
            .toNullable()
            ?.let { listOf(it).toDomain().single() }

    override fun findByCodeForUpdate(code: String): Assignment? =
        assignmentRepository
            .findByCode(code)
            .toNullable()
            ?.let(entityManager::locked)
            ?.let { listOf(it).toDomain().single() }

    override fun findAllByInternalIds(ids: Set<Long>): List<Assignment> =
        if (ids.isEmpty()) emptyList() else assignmentRepository.findAllById(ids).toDomain()

    override fun findAllByPersonUuid(
        personUuid: UUID,
        paging: AssignmentPaging,
    ): Page<Assignment> = findAllByPerson(personPort.findByUuid(personUuid), paging)

    override fun findAllByPersonUserCode(
        userCode: String,
        paging: AssignmentPaging,
    ): Page<Assignment> = findAllByPerson(personPort.findByUserCode(userCode), paging)

    private fun findAllByPerson(
        person: AssignmentPerson?,
        paging: AssignmentPaging,
    ): Page<Assignment> =
        if (person == null) {
            Page(totalPages = 0, totalElements = 0, content = emptyList())
        } else {
            findPage(paging, person) { assignmentRepository.findAllByPersonId(person.internalId, it) }
        }

    override fun findAllByToAfterOrToNull(
        to: LocalDate,
        paging: AssignmentPaging,
    ): Page<Assignment> = findPage(paging) { assignmentRepository.findAllByToAfterOrToNull(to, it) }

    override fun findByProjectCode(
        projectCode: String,
        paging: AssignmentPaging,
    ): Page<Assignment> {
        val project = projectPort.findByCode(projectCode) ?: return Page(totalPages = 0, totalElements = 0, content = emptyList())
        return findPage(paging) { assignmentRepository.findAllByProjectId(project.internalId, it) }
    }

    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Assignment> =
        assignmentRepository
            .findAllActive(from, to)
            .toDomain()

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Assignment> {
        val person = personPort.findByUuid(personUuid) ?: return emptyList()
        return assignmentRepository
            .findAllActiveByPerson(from, to, person.internalId)
            .toDomain(person)
    }

    override fun save(assignment: Assignment): Assignment =
        assignmentRepository
            .save(assignment.toEntity())
            .toDomain(assignment.client, assignment.person, assignment.project, assignment.job)

    override fun deleteByCode(code: String) = assignmentRepository.deleteByCode(code)

    /**
     * The domain assignments of [this] entities, with their clients, persons, projects and jobs
     * loaded in one go. When all of them are of one [person] that is known already, the persons are not loaded.
     */
    private fun List<AssignmentEntity>.toDomain(person: AssignmentPerson? = null): List<Assignment> {
        if (isEmpty()) return emptyList()
        val clients = clientPort.findAllByInternalIds(map { it.clientId }.toSet()).associateBy { it.internalId }
        val persons =
            person?.let { mapOf(it.internalId to it) }
                ?: personPort.findAllByInternalIds(map { it.personId }.toSet()).associateBy { it.internalId }
        val projects = projectPort.findAllByInternalIds(mapNotNull { it.projectId }.toSet()).associateBy { it.internalId }
        val jobs = jobPort.findAllByInternalIds(mapNotNull { it.jobId }.toSet()).associateBy { it.internalId }
        return map {
            it.toDomain(
                client = clients.getValue(it.clientId),
                person = persons.getValue(it.personId),
                project = it.projectId?.let(projects::get),
                job = it.jobId?.let(jobs::get),
            )
        }
    }

    /**
     * The page of assignments [load] gives for [paging]. A sort on a property of what another slice
     * holds, such as `person.firstname`, cannot be done by the database: then all assignments are
     * loaded and sorted and paged in memory.
     */
    private fun findPage(
        paging: AssignmentPaging,
        person: AssignmentPerson? = null,
        load: (Pageable) -> SpringPage<AssignmentEntity>,
    ): Page<Assignment> {
        if (!paging.sort.refersToOtherSlice()) return load(paging.toEntity()).toDomainPageOf { it.toDomain(person) }
        val sorted =
            load(Pageable.unpaged()).content.toDomain(person).sortedBy(paging.sort) { assignment, property ->
                when (property) {
                    "person.firstname" -> assignment.person.firstname
                    "person.lastname" -> assignment.person.lastname
                    "client.name" -> assignment.client.name
                    "project.name" -> assignment.project?.name
                    "from" -> assignment.from
                    "to" -> assignment.to
                    "id" -> assignment.internalId
                    "code" -> assignment.code
                    "role" -> assignment.role
                    else -> throw UnsortablePropertyException(property)
                }
            }
        return when (paging) {
            is AssignmentPaging.Paged -> sorted.page(paging.page, paging.size)
            is AssignmentPaging.Unpaged -> sorted.page(0, 0)
        }
    }

    private fun AssignmentPaging.toEntity(): Pageable =
        when (this) {
            is AssignmentPaging.Paged -> PageRequest.of(page, size, sort.toEntity())
            is AssignmentPaging.Unpaged -> Pageable.unpaged(sort.toEntity())
        }

    private fun List<Sort>.toEntity(): SpringSort = SpringSort.by(map { SpringSort.Order(it.direction.toEntity(), it.property) })
}

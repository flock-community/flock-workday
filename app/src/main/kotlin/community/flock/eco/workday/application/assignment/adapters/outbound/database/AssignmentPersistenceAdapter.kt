package community.flock.eco.workday.application.assignment.adapters.outbound.database

import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPaging
import community.flock.eco.workday.application.assignment.domain.ports.AssignmentPersistencePort
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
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
import community.flock.eco.workday.application.client.adapters.outbound.database.model.Client as ClientEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity
import community.flock.eco.workday.application.project.adapters.outbound.database.model.Project as ProjectEntity
import org.springframework.data.domain.Sort as SpringSort

@Component
@Transactional
class AssignmentPersistenceAdapter(
    private val assignmentRepository: AssignmentRepository,
    private val entityManager: EntityManager,
) : AssignmentPersistencePort {
    override fun findByCode(code: String): Assignment? =
        assignmentRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()

    override fun findAllByPersonUuid(
        personUuid: UUID,
        paging: AssignmentPaging,
    ): Page<Assignment> =
        assignmentRepository
            .findAllByPersonUuid(personUuid, paging.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByPersonUserCode(
        userCode: String,
        paging: AssignmentPaging,
    ): Page<Assignment> =
        assignmentRepository
            .findAllByPersonUserCode(userCode, paging.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByToAfterOrToNull(
        to: LocalDate,
        paging: AssignmentPaging,
    ): Page<Assignment> =
        assignmentRepository
            .findAllByToAfterOrToNull(to, paging.toEntity())
            .toDomainPage { toDomain() }

    override fun findByProjectCode(
        projectCode: String,
        paging: AssignmentPaging,
    ): Page<Assignment> =
        assignmentRepository
            .findByProjectCode(projectCode, paging.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Assignment> =
        assignmentRepository
            .findAllActive(from, to)
            .map { it.toDomain() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Assignment> =
        assignmentRepository
            .findAllActiveByPerson(from, to, personUuid)
            .map { it.toDomain() }

    override fun save(assignment: Assignment): Assignment {
        val client = entityManager.getReference(ClientEntity::class.java, assignment.client.internalId)
        val person = entityManager.getReference(PersonEntity::class.java, assignment.person.internalId)
        val project = assignment.project?.let { entityManager.getReference(ProjectEntity::class.java, it.internalId) }
        return assignmentRepository
            .save(assignment.toEntity(client, person, project))
            .toDomain()
    }

    override fun deleteByCode(code: String) = assignmentRepository.deleteByCode(code)

    private fun AssignmentPaging.toEntity(): Pageable =
        when (this) {
            is AssignmentPaging.Paged -> PageRequest.of(page, size, sort.toEntity())
            is AssignmentPaging.Unpaged -> Pageable.unpaged(sort.toEntity())
        }

    private fun List<Sort>.toEntity(): SpringSort = SpringSort.by(map { SpringSort.Order(it.direction.toEntity(), it.property) })
}

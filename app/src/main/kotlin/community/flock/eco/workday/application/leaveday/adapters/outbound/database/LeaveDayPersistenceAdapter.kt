package community.flock.eco.workday.application.leaveday.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

@Component
@Transactional
class LeaveDayPersistenceAdapter(
    private val leaveDayRepository: LeaveDayRepository,
    private val entityManager: EntityManager,
) : LeaveDayPersistencePort {
    override fun findByCode(code: String): LeaveDay? =
        leaveDayRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<LeaveDay> =
        leaveDayRepository
            .findAllByPersonUuid(personUuid, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<LeaveDay> =
        leaveDayRepository
            .findAllByPersonUserCode(userCode, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByStatus(status: ApprovalStatus): List<LeaveDay> =
        leaveDayRepository
            .findAllByStatus(status.toEntity())
            .map { it.toDomain() }

    override fun findAllByStatusInAndType(
        statuses: Collection<ApprovalStatus>,
        type: LeaveDayType,
    ): List<LeaveDay> =
        leaveDayRepository
            .findAllByStatusInAndType(statuses.map { it.toEntity() }, type.toEntity())
            .map { it.toDomain() }

    // The query fetches the days along, which repeats a leave day for each of them
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<LeaveDay> =
        leaveDayRepository
            .findAllActive(from, to)
            .toSet()
            .map { it.toDomain() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<LeaveDay> =
        leaveDayRepository
            .findAllActiveByPerson(from, to, personUuid)
            .toSet()
            .map { it.toDomain() }

    override fun save(leaveDay: LeaveDay): LeaveDay {
        val person = entityManager.getReference(PersonEntity::class.java, leaveDay.person.internalId)
        return leaveDayRepository
            .save(leaveDay.toEntity(person))
            .toDomain()
    }

    override fun deleteByCode(code: String) = leaveDayRepository.deleteByCode(code)
}

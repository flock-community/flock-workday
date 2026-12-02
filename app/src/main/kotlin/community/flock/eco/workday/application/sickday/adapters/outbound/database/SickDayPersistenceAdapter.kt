package community.flock.eco.workday.application.sickday.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.sickday.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.sickday.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

@Component
@Transactional
class SickDayPersistenceAdapter(
    private val sickDayRepository: SickdayRepository,
    private val entityManager: EntityManager,
) : SickDayPersistencePort {
    override fun findAll(pageable: Pageable): Page<SickDay> =
        sickDayRepository
            .findAll(pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findByCode(code: String): SickDay? =
        sickDayRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<SickDay> =
        sickDayRepository
            .findAllByPersonUuid(personUuid, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<SickDay> =
        sickDayRepository
            .findAllByPersonUserCode(userCode, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByStatus(status: ApprovalStatus): List<SickDay> =
        sickDayRepository
            .findAllByStatus(status.toEntity())
            .map { it.toDomain() }

    // The query fetches the days along, which repeats a sick day for each of them
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<SickDay> =
        sickDayRepository
            .findAllActive(from, to)
            .toSet()
            .map { it.toDomain() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<SickDay> =
        sickDayRepository
            .findAllActiveByPerson(from, to, personUuid)
            .toSet()
            .map { it.toDomain() }

    override fun save(sickDay: SickDay): SickDay {
        val person = sickDay.person ?: error("Sick day ${sickDay.code} has no person")
        return sickDayRepository
            .save(sickDay.toEntity(entityManager.getReference(PersonEntity::class.java, person.internalId)))
            .toDomain()
    }

    override fun deleteByCode(code: String) = sickDayRepository.deleteByCode(code)
}

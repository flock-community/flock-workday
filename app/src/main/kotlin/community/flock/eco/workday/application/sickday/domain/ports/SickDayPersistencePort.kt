package community.flock.eco.workday.application.sickday.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import java.time.LocalDate
import java.util.UUID

interface SickDayPersistencePort {
    fun findAll(pageable: Pageable): Page<SickDay>

    fun findByCode(code: String): SickDay?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): SickDay?

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<SickDay>

    /** The sick days of the person behind the user with [userCode]. */
    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<SickDay>

    fun findAllByStatus(status: ApprovalStatus): List<SickDay>

    /** The sick days that have at least one day between [from] and [to]; they may also have days outside of it. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<SickDay>

    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<SickDay>

    /** Saves [sickDay]; a new one has internal id 0. */
    fun save(sickDay: SickDay): SickDay

    fun deleteByCode(code: String)
}

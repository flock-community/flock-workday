package community.flock.eco.workday.application.unassignedday.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay
import java.time.LocalDate
import java.util.UUID

interface UnassignedDayPersistencePort {
    fun findAll(pageable: Pageable): Page<UnassignedDay>

    fun findByCode(code: String): UnassignedDay?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): UnassignedDay?

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<UnassignedDay>

    /** The unassigned days of the person behind the user with [userCode]. */
    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<UnassignedDay>

    fun findAllByStatus(status: ApprovalStatus): List<UnassignedDay>

    /** The unassigned days that have at least one day between [from] and [to]; they may also have days outside of it. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedDay>

    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<UnassignedDay>

    /** Saves [unassignedDay]; new ones have internal id 0. */
    fun save(unassignedDay: UnassignedDay): UnassignedDay

    fun deleteByCode(code: String)
}

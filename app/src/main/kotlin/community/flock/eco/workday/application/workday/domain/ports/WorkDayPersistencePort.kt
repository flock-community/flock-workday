package community.flock.eco.workday.application.workday.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import java.time.LocalDate
import java.util.UUID

interface WorkDayPersistencePort {
    fun findByCode(code: String): WorkDay?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): WorkDay?

    /** The work days on the assignments of the person with [personUuid]. */
    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<WorkDay>

    /** The work days on the assignments of the person behind the user with [userCode]. */
    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<WorkDay>

    fun findAllByStatus(status: ApprovalStatus): List<WorkDay>

    /** The work days that have at least one day between [from] and [to]; they may also have days outside of it. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<WorkDay>

    /** Those of the work days on the assignments of the person with [personUuid]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<WorkDay>

    /** The hours worked on the assignment with internal id [assignmentId], over all its work days. */
    fun getTotalHoursByAssignmentId(assignmentId: Long): Int

    /** Saves [workDay]; a new one has internal id 0. */
    fun save(workDay: WorkDay): WorkDay

    fun deleteByCode(code: String)
}

package community.flock.eco.workday.application.assignment.domain.ports

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPaging
import community.flock.eco.workday.application.common.domain.model.Page
import java.time.LocalDate
import java.util.UUID

interface AssignmentPersistencePort {
    fun findByCode(code: String): Assignment?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): Assignment?

    fun findAllByInternalIds(ids: Set<Long>): List<Assignment>

    fun findAllByPersonUuid(
        personUuid: UUID,
        paging: AssignmentPaging,
    ): Page<Assignment>

    /** The assignments of the person behind the user with [userCode]. */
    fun findAllByPersonUserCode(
        userCode: String,
        paging: AssignmentPaging,
    ): Page<Assignment>

    /** The assignments that end after [to] or do not end at all. */
    fun findAllByToAfterOrToNull(
        to: LocalDate,
        paging: AssignmentPaging,
    ): Page<Assignment>

    fun findByProjectCode(
        projectCode: String,
        paging: AssignmentPaging,
    ): Page<Assignment>

    /** The assignments that run on at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Assignment>

    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Assignment>

    /** Saves [assignment]; a new one has internal id 0. */
    fun save(assignment: Assignment): Assignment

    fun deleteByCode(code: String)
}

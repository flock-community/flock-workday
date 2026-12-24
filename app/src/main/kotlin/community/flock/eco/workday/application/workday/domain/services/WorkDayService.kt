package community.flock.eco.workday.application.workday.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.model.WorkDayAssignmentNotFoundException
import community.flock.eco.workday.application.workday.domain.model.WorkDayForm
import community.flock.eco.workday.application.workday.domain.model.WorkDaySheet
import community.flock.eco.workday.application.workday.domain.ports.AssignmentPort
import community.flock.eco.workday.application.workday.domain.ports.AuditPort
import community.flock.eco.workday.application.workday.domain.ports.WorkDayMailPort
import community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort
import java.time.LocalDate
import java.util.UUID

/**
 * Work days. A new one always starts as requested, whatever the form says. An update of a code
 * that does not exist saves the form as a new work day, as it always has.
 */
class WorkDayService(
    private val workDayRepository: WorkDayPersistencePort,
    private val assignmentPort: AssignmentPort,
    private val workDayMailService: WorkDayMailPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findByCode(code: String): WorkDay? = workDayRepository.findByCode(code)

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<WorkDay> = workDayRepository.findAllByPersonUuid(personUuid, pageable)

    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<WorkDay> = workDayRepository.findAllByPersonUserCode(userCode, pageable)

    // The form is checked before the assignment is looked up, as it always was
    fun create(form: WorkDayForm): WorkDay =
        transaction
            .inTransaction {
                form
                    .copy(status = ApprovalStatus.REQUESTED)
                    .validate()
                    .internalize()
                    .let(workDayRepository::save)
                    .also { audit.record(old = null, new = it) }
            }.also { workDayMailService.sendNotification(it) }

    fun update(
        workDayCode: String,
        form: WorkDayForm,
        isUpdatedByOwner: Boolean,
    ): WorkDay =
        transaction
            .inTransaction {
                val existing = workDayRepository.findByCodeForUpdate(workDayCode)
                form
                    .validate()
                    .internalize(existing)
                    .let(workDayRepository::save)
                    .also { audit.record(old = existing, new = it) }
            }.also {
                if (!isUpdatedByOwner) {
                    workDayMailService.sendUpdate(it)
                }
            }

    fun deleteByCode(code: String) {
        transaction.inTransaction {
            workDayRepository.findByCodeForUpdate(code)?.let { existing ->
                workDayRepository.deleteByCode(code)
                audit.record(old = existing, new = null)
            }
        }
    }

    /** The hours worked on the assignment with internal id [assignmentId], over all its work days. */
    fun getTotalHoursByAssignmentId(assignmentId: Long): Int = workDayRepository.getTotalHoursByAssignmentId(assignmentId)

    private fun WorkDayForm.internalize(existing: WorkDay? = null) =
        WorkDay(
            internalId = existing?.internalId ?: 0,
            code = existing?.code ?: UUID.randomUUID().toString(),
            from = from,
            to = to,
            hours = hours,
            days = days,
            assignment =
                assignmentPort.findByCode(assignmentCode)
                    ?: throw WorkDayAssignmentNotFoundException(assignmentCode),
            status = status,
            sheets = sheets.map { WorkDaySheet(name = it.name, file = it.file) },
        )

    /** The work days that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<WorkDay> = workDayRepository.findAllActive(from, to)

    /** The work days of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<WorkDay> = workDayRepository.findAllActiveByPerson(from, to, personUuid)

    fun findAllByStatus(status: ApprovalStatus): List<WorkDay> = workDayRepository.findAllByStatus(status)
}

package community.flock.eco.workday.application.unassignedday.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayForm
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayPersonNotFoundException
import community.flock.eco.workday.application.unassignedday.domain.ports.AuditPort
import community.flock.eco.workday.application.unassignedday.domain.ports.PersonPort
import community.flock.eco.workday.application.unassignedday.domain.ports.UnassignedDayMailPort
import community.flock.eco.workday.application.unassignedday.domain.ports.UnassignedDayPersistencePort
import java.time.LocalDate
import java.util.UUID

/** Unassigned days. New ones always start as requested, whatever the form says. */
class UnassignedDayService(
    private val unassignedDayRepository: UnassignedDayPersistencePort,
    private val personPort: PersonPort,
    private val unassignedDayMailService: UnassignedDayMailPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findAll(pageable: Pageable): Page<UnassignedDay> = unassignedDayRepository.findAll(pageable)

    fun findByCode(code: String): UnassignedDay? = unassignedDayRepository.findByCode(code)

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<UnassignedDay> = unassignedDayRepository.findAllByPersonUuid(personUuid, pageable)

    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<UnassignedDay> = unassignedDayRepository.findAllByPersonUserCode(userCode, pageable)

    fun findAllByStatus(status: ApprovalStatus): List<UnassignedDay> = unassignedDayRepository.findAllByStatus(status)

    /** The unassigned days that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedDay> = unassignedDayRepository.findAllActive(from, to)

    /** The unassigned days of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<UnassignedDay> = unassignedDayRepository.findAllActiveByPerson(from, to, personUuid)

    fun create(form: UnassignedDayForm): UnassignedDay =
        form
            .copy(status = ApprovalStatus.REQUESTED)
            .save(existing = null)
            .also { unassignedDayMailService.sendNotification(it) }

    /** Replaces the unassigned days with [code] by [form]; null when there are none with that code. Tells the person, unless they did it. */
    fun update(
        code: String,
        form: UnassignedDayForm,
        isUpdatedByOwner: Boolean,
    ): UnassignedDay? =
        transaction
            .inTransaction { unassignedDayRepository.findByCodeForUpdate(code)?.let { form.save(existing = it) } }
            ?.also { if (!isUpdatedByOwner) unassignedDayMailService.sendUpdate(it) }

    fun deleteByCode(code: String) {
        transaction.inTransaction {
            unassignedDayRepository.findByCodeForUpdate(code)?.let { existing ->
                unassignedDayRepository.deleteByCode(code)
                audit.record(old = existing, new = null)
            }
        }
    }

    private fun UnassignedDayForm.save(existing: UnassignedDay?): UnassignedDay {
        validate()
        return transaction.inTransaction {
            unassignedDayRepository
                .save(
                    UnassignedDay(
                        internalId = existing?.internalId ?: 0,
                        code = existing?.code ?: UUID.randomUUID().toString(),
                        from = from,
                        to = to,
                        hours = hours,
                        days = days,
                        description = description,
                        status = status,
                        person = personPort.findByUuid(personId) ?: throw UnassignedDayPersonNotFoundException(personId),
                    ),
                ).also { audit.record(old = existing, new = it) }
        }
    }
}

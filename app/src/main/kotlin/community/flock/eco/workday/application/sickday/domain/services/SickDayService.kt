package community.flock.eco.workday.application.sickday.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.sickday.domain.model.CreateSickDayEvent
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.model.SickDayForm
import community.flock.eco.workday.application.sickday.domain.model.SickDayPersonNotFoundException
import community.flock.eco.workday.application.sickday.domain.model.UpdateSickDayEvent
import community.flock.eco.workday.application.sickday.domain.ports.AuditPort
import community.flock.eco.workday.application.sickday.domain.ports.PersonPort
import community.flock.eco.workday.application.sickday.domain.ports.SickDayMailPort
import community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort
import java.time.LocalDate
import java.util.UUID

/**
 * Sick days. A new one always starts as requested, whatever the form says. An update of a code
 * that does not exist saves the form as a new sick day, as it always has.
 */
class SickDayService(
    private val sickDayRepository: SickDayPersistencePort,
    private val personPort: PersonPort,
    private val sickDayMailService: SickDayMailPort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findAll(pageable: Pageable): Page<SickDay> = sickDayRepository.findAll(pageable)

    fun findByCode(code: String): SickDay? = sickDayRepository.findByCode(code)

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<SickDay> = sickDayRepository.findAllByPersonUuid(personUuid, pageable)

    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<SickDay> = sickDayRepository.findAllByPersonUserCode(userCode, pageable)

    fun create(form: SickDayForm): SickDay =
        transaction
            .inTransaction {
                form
                    .copy(status = ApprovalStatus.REQUESTED)
                    .validate()
                    .internalize()
                    .let(sickDayRepository::save)
                    .also { audit.record(old = null, new = it) }
            }.also {
                applicationEventPublisher.publishEvent(CreateSickDayEvent(it))
                sickDayMailService.sendNotification(it)
            }

    fun update(
        code: String,
        form: SickDayForm,
        isUpdatedByOwner: Boolean,
    ): SickDay =
        transaction
            .inTransaction {
                val existing = sickDayRepository.findByCodeForUpdate(code)
                form
                    .validate()
                    .internalize(existing)
                    .let(sickDayRepository::save)
                    .also { audit.record(old = existing, new = it) }
            }.also {
                applicationEventPublisher.publishEvent(UpdateSickDayEvent(it))
                if (!isUpdatedByOwner) {
                    sickDayMailService.sendUpdate(it)
                }
            }

    fun deleteByCode(code: String) {
        transaction.inTransaction {
            sickDayRepository.findByCodeForUpdate(code)?.let { existing ->
                sickDayRepository.deleteByCode(code)
                audit.record(old = existing, new = null)
            }
        }
    }

    private fun SickDayForm.internalize(existing: SickDay? = null) =
        SickDay(
            internalId = existing?.internalId ?: 0,
            code = existing?.code ?: UUID.randomUUID().toString(),
            from = from,
            to = to,
            hours = hours,
            days = days,
            description = description,
            status = status,
            person = personPort.findByUuid(personId) ?: throw SickDayPersonNotFoundException(personId),
        )

    /** The sick days that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<SickDay> = sickDayRepository.findAllActive(from, to)

    /** The sick days of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<SickDay> = sickDayRepository.findAllActiveByPerson(from, to, personUuid)

    fun findAllByStatus(status: ApprovalStatus): List<SickDay> = sickDayRepository.findAllByStatus(status)
}

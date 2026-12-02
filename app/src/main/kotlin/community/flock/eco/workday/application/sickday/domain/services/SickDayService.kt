package community.flock.eco.workday.application.sickday.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.sickday.domain.model.CreateSickDayEvent
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.model.SickDayForm
import community.flock.eco.workday.application.sickday.domain.model.SickDayPersonNotFoundException
import community.flock.eco.workday.application.sickday.domain.model.UpdateSickDayEvent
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
    private val personService: PersonService,
    private val sickDayMailService: SickDayMailPort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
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
        form
            .copy(status = ApprovalStatus.REQUESTED)
            .validate()
            .internalize()
            .let(sickDayRepository::save)
            .also {
                applicationEventPublisher.publishEvent(CreateSickDayEvent(it))
                sickDayMailService.sendNotification(it)
            }

    fun update(
        code: String,
        form: SickDayForm,
        isUpdatedByOwner: Boolean,
    ): SickDay {
        val existing = sickDayRepository.findByCode(code)
        return form
            .validate()
            .internalize(existing)
            .let(sickDayRepository::save)
            .also {
                applicationEventPublisher.publishEvent(UpdateSickDayEvent(it))
                if (!isUpdatedByOwner) {
                    sickDayMailService.sendUpdate(it)
                }
            }
    }

    fun deleteByCode(code: String) = sickDayRepository.deleteByCode(code)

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
            person = personService.findByUuid(personId) ?: throw SickDayPersonNotFoundException(personId),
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

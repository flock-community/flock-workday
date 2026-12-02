package community.flock.eco.workday.application.leaveday.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.leaveday.domain.model.CreateLeaveDayEvent
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayForm
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayPersonNotFoundException
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.model.UpdateLeaveDayEvent
import community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayMailPort
import community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort
import community.flock.eco.workday.application.person.domain.services.PersonService
import java.time.LocalDate
import java.util.UUID

/**
 * Leave days. A new one always starts as requested, whatever the form says. An update of a code
 * that does not exist saves the form as a new leave day, as it always has.
 */
class LeaveDayService(
    private val leaveDayRepository: LeaveDayPersistencePort,
    private val personService: PersonService,
    private val leaveDayMailService: LeaveDayMailPort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
) {
    fun findByCode(code: String): LeaveDay? = leaveDayRepository.findByCode(code)

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<LeaveDay> = leaveDayRepository.findAllByPersonUuid(personUuid, pageable)

    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<LeaveDay> = leaveDayRepository.findAllByPersonUserCode(userCode, pageable)

    // The person is looked up before the form is checked, as it always was
    fun create(form: LeaveDayForm): LeaveDay =
        form
            .copy(status = ApprovalStatus.REQUESTED)
            .internalize()
            .also { form.validate() }
            .let(leaveDayRepository::save)
            .also {
                applicationEventPublisher.publishEvent(CreateLeaveDayEvent(it))
                leaveDayMailService.sendNotification(it)
            }

    fun update(
        code: String,
        form: LeaveDayForm,
        isUpdatedByOwner: Boolean,
    ): LeaveDay {
        val existing = leaveDayRepository.findByCode(code)
        return form
            .validate()
            .internalize(existing)
            .let(leaveDayRepository::save)
            .also {
                applicationEventPublisher.publishEvent(UpdateLeaveDayEvent(it))
                if (!isUpdatedByOwner) {
                    leaveDayMailService.sendUpdate(it)
                }
            }
    }

    fun deleteByCode(code: String) = leaveDayRepository.deleteByCode(code)

    private fun LeaveDayForm.internalize(existing: LeaveDay? = null) =
        LeaveDay(
            internalId = existing?.internalId ?: 0,
            code = existing?.code ?: UUID.randomUUID().toString(),
            from = from,
            to = to,
            hours = hours,
            days = days,
            description = description,
            type = type,
            status = status,
            person = personService.findByUuid(personId) ?: throw LeaveDayPersonNotFoundException(personId),
        )

    /** The leave days that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<LeaveDay> = leaveDayRepository.findAllActive(from, to)

    /** The leave days of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<LeaveDay> = leaveDayRepository.findAllActiveByPerson(from, to, personUuid)

    fun findAllByStatus(status: ApprovalStatus): List<LeaveDay> = leaveDayRepository.findAllByStatus(status)

    /** The leave days of [type] with one of [statuses]. */
    fun findAllByStatusInAndType(
        statuses: Collection<ApprovalStatus>,
        type: LeaveDayType,
    ): List<LeaveDay> = leaveDayRepository.findAllByStatusInAndType(statuses, type)
}

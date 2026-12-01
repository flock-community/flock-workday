package community.flock.eco.workday.application.leaveday.service

import community.flock.eco.workday.application.common.domain.Status
import community.flock.eco.workday.application.common.model.validate
import community.flock.eco.workday.application.common.util.toNullable
import community.flock.eco.workday.application.event.service.AbsenceChanged
import community.flock.eco.workday.application.leaveday.authority.LeaveDayAuthority
import community.flock.eco.workday.application.leaveday.form.LeaveDayForm
import community.flock.eco.workday.application.leaveday.model.LeaveDay
import community.flock.eco.workday.application.leaveday.repository.LeaveDayRepository
import community.flock.eco.workday.application.person.service.PersonEntityFinder
import community.flock.eco.workday.application.user.model.User
import jakarta.persistence.EntityManager
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID

@Service
@Transactional
class LeaveDayService(
    private val leaveDayRepository: LeaveDayRepository,
    private val personService: PersonEntityFinder,
    private val entityManager: EntityManager,
    private val emailService: LeaveDayMailService,
    private val publisher: ApplicationEventPublisher,
) {
    fun findByCode(code: String) = leaveDayRepository.findByCode(code).toNullable()

    fun findAllByPersonUuid(personCode: UUID) = leaveDayRepository.findAllByPersonUuid(personCode)

    fun findAllByPersonUuid(
        personCode: UUID,
        pageable: Pageable,
    ) = leaveDayRepository.findAllByPersonUuid(personCode, pageable)

    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ) = leaveDayRepository.findAllByPersonUserCode(userCode, pageable)

    fun findAllByStatus(status: Status) = leaveDayRepository.findAllByStatus(status)

    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): Iterable<LeaveDay> {
        val query =
            "SELECT h FROM LeaveDay h LEFT JOIN FETCH h.days WHERE h.from <= :to AND (h.to is null OR h.to >= :from)"
        return entityManager
            .createQuery(query, LeaveDay::class.java)
            .setParameter("from", from)
            .setParameter("to", to)
            .resultList
            .toSet()
    }

    /**
     * Return all leave days that have at least one day in the date range specified by "from" and "to".
     *
     * The result could include leave days that also contain days that do not fall within that range.
     * You can filter these out using [community.flock.eco.workday.application.common.model.Day.hoursPerDayInPeriod].
     */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personCode: UUID,
    ): Iterable<LeaveDay> {
        val query =
            """SELECT h
                |FROM LeaveDay h
                |LEFT JOIN FETCH h.days
                |WHERE h.from <= :to
                |AND (h.to is null OR h.to >= :from)
                |AND h.person.uuid = :personCode
            """.trimMargin()
        return entityManager
            .createQuery(query, LeaveDay::class.java)
            .setParameter("from", from)
            .setParameter("to", to)
            .setParameter("personCode", personCode)
            .resultList
            .toSet()
    }

    fun create(form: LeaveDayForm): LeaveDay =
        form
            .copy(status = Status.REQUESTED)
            .consume()
            .validate()
            .save()
            .also { publisher.publishEvent(AbsenceChanged(it)) }
            .also { emailService.sendNotification(it) }

    fun update(
        code: String,
        form: LeaveDayForm,
        isUpdatedByOwner: Boolean,
    ): LeaveDay {
        val currentLeaveDay = leaveDayRepository.findByCode(code).toNullable()
        return currentLeaveDay
            .run {
                form
                    .validate()
                    .consume(this)
                    .save()
            }.also { publisher.publishEvent(AbsenceChanged(it)) }
            .also {
                if (!isUpdatedByOwner) {
                    emailService.sendUpdate(it)
                }
            }
    }

    @Transactional
    fun deleteByCode(code: String) =
        leaveDayRepository
            .deleteByCode(code)

    private fun LeaveDay.save() = leaveDayRepository.save(this)

    private fun LeaveDayForm.consume(it: LeaveDay? = null): LeaveDay {
        val person =
            personService
                .findByUuid(this.personId)
                ?: error("Cannot find person: ${this.personId}")

        return LeaveDay(
            id = it?.id ?: 0L,
            code = it?.code ?: UUID.randomUUID().toString(),
            description = description,
            status = status,
            from = from,
            to = to,
            person = person,
            hours = hours,
            days = days,
            type = type,
        )
    }
}

fun User.isAdmin(): Boolean =
    this.authorities
        .contains(LeaveDayAuthority.ADMIN.toName())

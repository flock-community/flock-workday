package community.flock.eco.workday.application.event.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort
import community.flock.eco.workday.application.event.domain.model.AbsenceChanged
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventDay
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.eco.workday.application.event.domain.model.HackDayAbsence
import community.flock.eco.workday.application.event.domain.model.HackDayAbsenceReason
import community.flock.eco.workday.application.event.domain.model.hoursPerDay
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

/**
 * Holiday and sickness on hack days: what a missed hack day costs someone's hack budget, and the
 * sign-ups that are cut when someone turns out to be away.
 */
class HackDayAbsenceService(
    private val eventRepository: EventPersistencePort,
    private val contractRepository: ContractPersistencePort,
    private val leaveDayRepository: LeaveDayPersistencePort,
    private val sickDayRepository: SickDayPersistencePort,
) {
    fun findAllByYear(year: Int): List<HackDayAbsence> {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        return hackDayAbsences(
            hackDays = eventRepository.findAllByFromBetween(from, to),
            contracts = contractRepository.findAllActive(from, to).filterIsInstance<InternalContract>(),
            leaveDays = leaveDayRepository.findAllActive(from, to),
            sickDays = sickDayRepository.findAllActive(from, to),
        )
    }

    fun findAllByYearAndPerson(
        year: Int,
        personId: UUID,
    ): List<HackDayAbsence> {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        return hackDayAbsences(
            hackDays = eventRepository.findAllByFromBetween(from, to),
            contracts = contractRepository.findAllActiveByPerson(from, to, personId).filterIsInstance<InternalContract>(),
            leaveDays = leaveDayRepository.findAllActiveByPerson(from, to, personId),
            sickDays = sickDayRepository.findAllActiveByPerson(from, to, personId),
        )
    }

    /** Hack days the person was on holiday or sick on, by event code; their attendance is locked. */
    fun findMissedHackDays(
        year: Int,
        personId: UUID,
    ): Map<String, HackDayAbsenceReason> {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        val leaveDays = leaveDayRepository.findAllActiveByPerson(from, to, personId)
        val sickDays = sickDayRepository.findAllActiveByPerson(from, to, personId)
        return eventRepository
            .findAllByFromBetween(from, to)
            .mapNotNull { event -> event.missedThrough(leaveDays, sickDays)?.let { event.code to it } }
            .toMap()
    }

    fun missedHackDay(
        event: Event,
        personId: UUID,
    ): HackDayAbsenceReason? =
        event.missedThrough(
            leaveDays = leaveDayRepository.findAllActiveByPerson(event.from, event.to, personId),
            sickDays = sickDayRepository.findAllActiveByPerson(event.from, event.to, personId),
        )

    /**
     * Holiday or sickness on a hack day someone signed up for cuts the sign-up to the hours they weren't absent;
     * a day missed entirely drops it. The sign-up must not count hours the person was away as attended.
     * Safe to call again for the same absences.
     */
    fun cutHackSignUps(change: AbsenceChanged) {
        val holidayHours =
            leaveDayRepository
                .findAllActiveByPerson(change.from, change.to, change.personId)
                .filter { it.countsAsHoliday() }
                .map { it.hoursPerDay() }
        val sickHours =
            sickDayRepository
                .findAllActiveByPerson(change.from, change.to, change.personId)
                .filter { it.counts() }
                .map { it.hoursPerDay() }
        val absences = holidayHours + sickHours
        eventRepository
            .findAllAttendedByPerson(change.from, change.to, change.personId)
            .filter { it.type == EventType.FLOCK_HACK_DAY }
            .forEach { event ->
                val present =
                    event.hoursPerDay().mapValues { (date, hours) ->
                        (hours - absences.fold(BigDecimal.ZERO) { acc, absent -> acc + (absent[date] ?: BigDecimal.ZERO) })
                            .max(BigDecimal.ZERO)
                    }
                val cut = event.cutSignUpsOf(change.personId, present)
                if (cut != event) eventRepository.saveEventDays(cut)
            }
    }

    /** This event with the sign-ups of the person cut to the hours in [present], the hours of each date the person was there. */
    private fun Event.cutSignUpsOf(
        personId: UUID,
        present: Map<LocalDate, BigDecimal>,
    ): Event {
        val allowed = present.values.fold(BigDecimal.ZERO, BigDecimal::add).toDouble()
        return eventDays
            .filter { it.person.uuid == personId && it.hours > allowed }
            .fold(this) { event, eventDay ->
                if (allowed <= 0.0) {
                    event.copy(eventDays = event.eventDays.filter { it.internalId != eventDay.internalId }).rebalanceCosts()
                } else {
                    event.copy(
                        eventDays =
                            event.eventDays.map {
                                if (it.internalId ==
                                    eventDay.internalId
                                ) {
                                    it.cutTo(allowed, present)
                                } else {
                                    it
                                }
                            },
                    )
                }
            }
    }

    private fun EventDay.cutTo(
        allowed: Double,
        present: Map<LocalDate, BigDecimal>,
    ): EventDay =
        copy(
            hours = allowed,
            days =
                days
                    ?.takeIf { it.size == present.size }
                    ?.zip(present.values) { day, hours -> minOf(day, hours.toDouble()) }
                    ?: days,
        )

    // Sickness wins over holiday when someone has both on the same hack day.
    private fun Event.missedThrough(
        leaveDays: List<LeaveDay>,
        sickDays: List<SickDay>,
    ): HackDayAbsenceReason? {
        if (type != EventType.FLOCK_HACK_DAY) return null
        val hackDates = hoursPerDay().filterValues { it > BigDecimal.ZERO }.keys

        fun absentOn(days: List<Map<LocalDate, BigDecimal>>) =
            hackDates.any { date ->
                days.any {
                    (it[date] ?: BigDecimal.ZERO) >
                        BigDecimal.ZERO
                }
            }
        return when {
            absentOn(sickDays.filter { it.counts() }.map { it.hoursPerDay() }) -> HackDayAbsenceReason.SICK
            absentOn(leaveDays.filter { it.countsAsHoliday() }.map { it.hoursPerDay() }) -> HackDayAbsenceReason.HOLIDAY
            else -> null
        }
    }

    private fun hackDayAbsences(
        hackDays: List<Event>,
        contracts: List<InternalContract>,
        leaveDays: List<LeaveDay>,
        sickDays: List<SickDay>,
    ): List<HackDayAbsence> {
        val holidayHoursByPerson =
            leaveDays
                .filter { it.countsAsHoliday() }
                .groupBy({ it.person.uuid }, { it.hoursPerDay() })
        val sickHoursByPerson =
            sickDays
                .filter { it.counts() }
                .mapNotNull { sickDay -> sickDay.person?.let { it.uuid to sickDay.hoursPerDay() } }
                .groupBy({ it.first }, { it.second })

        // One absence per person per date, even when several hack day events share that date.
        val hackDayDates =
            hackDays
                .filter { it.type == EventType.FLOCK_HACK_DAY }
                .flatMap { event ->
                    event
                        .hoursPerDay()
                        .filterValues { it > BigDecimal.ZERO }
                        .map { (date, hours) -> Triple(date, event, hours) }
                }.groupBy { it.first }

        return hackDayDates
            .toSortedMap()
            .flatMap { (date, onDate) ->
                val (_, event, hackHours) = onDate.maxBy { it.third }
                // Someone who went home sick halfway attended part of the day; only the rest counts as missed.
                val attendedHours =
                    onDate
                        .flatMap { (_, e, eventHours) ->
                            e.eventDays.map { it.person.uuid to it.hours.toBigDecimal() * eventHours / e.hours.toBigDecimal() }
                        }.groupBy({ it.first }, { it.second })
                        .mapValues { (_, hours) -> hours.fold(BigDecimal.ZERO, BigDecimal::add) }
                contracts
                    .filter { it.hackTimeBudget > 0 && it.covers(date) }
                    .map { it.person.uuid }
                    .distinct()
                    .mapNotNull { personId ->
                        val missable = (hackHours - (attendedHours[personId] ?: BigDecimal.ZERO)).max(BigDecimal.ZERO)
                        val holiday = holidayHoursByPerson.hoursOn(personId, date).min(missable)
                        val sick = sickHoursByPerson.hoursOn(personId, date).min(missable - holiday)
                        HackDayAbsence(event, date, personId, holiday, sick)
                            .takeIf { holiday > BigDecimal.ZERO || sick > BigDecimal.ZERO }
                    }
            }
    }

    private fun LeaveDay.countsAsHoliday() = type == LeaveDayType.HOLIDAY && status != ApprovalStatus.REJECTED

    private fun SickDay.counts() = status != ApprovalStatus.REJECTED

    private fun LeaveDay.hoursPerDay() = hoursPerDay(from, to, hours, days)

    // Every sick day that was saved has a period; one without is on no date at all
    private fun SickDay.hoursPerDay(): Map<LocalDate, BigDecimal> {
        val from = from ?: return emptyMap()
        val to = to ?: return emptyMap()
        return hoursPerDay(from, to, hours, days)
    }

    private fun InternalContract.covers(date: LocalDate) = !from.isAfter(date) && to?.isBefore(date) != true

    private fun Map<UUID, List<Map<LocalDate, BigDecimal>>>.hoursOn(
        personId: UUID,
        date: LocalDate,
    ): BigDecimal = this[personId].orEmpty().fold(BigDecimal.ZERO) { acc, hours -> acc + (hours[date] ?: BigDecimal.ZERO) }
}

package community.flock.eco.workday.application.event.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.hoursPerDay
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.event.domain.model.AbsenceChanged
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventDay
import community.flock.eco.workday.application.event.domain.model.EventLeaveDay
import community.flock.eco.workday.application.event.domain.model.EventSickDay
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.eco.workday.application.event.domain.model.HackDayAbsence
import community.flock.eco.workday.application.event.domain.model.HackDayAbsenceReason
import community.flock.eco.workday.application.event.domain.model.HackTimeContract
import community.flock.eco.workday.application.event.domain.ports.AuditPort
import community.flock.eco.workday.application.event.domain.ports.ContractPort
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.event.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.event.domain.ports.SickDayPort
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

/**
 * Holiday and sickness on hack days: what a missed hack day costs someone's hack budget, and the
 * sign-ups that are cut when someone turns out to be away.
 */
class HackDayAbsenceService(
    private val eventRepository: EventPersistencePort,
    private val contractPort: ContractPort,
    private val leaveDayPort: LeaveDayPort,
    private val sickDayPort: SickDayPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findAllByYear(year: Int): List<HackDayAbsence> {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        return hackDayAbsences(
            hackDays = eventRepository.findAllByFromBetween(from, to),
            contracts = contractPort.findAllActiveInternal(from, to),
            leaveDays = leaveDayPort.findAllActive(from, to),
            sickDays = sickDayPort.findAllActive(from, to),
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
            contracts = contractPort.findAllActiveInternalByPerson(from, to, personId),
            leaveDays = leaveDayPort.findAllActiveByPerson(from, to, personId),
            sickDays = sickDayPort.findAllActiveByPerson(from, to, personId),
        )
    }

    /** Hack days the person was on holiday or sick on, by event code; their attendance is locked. */
    fun findMissedHackDays(
        year: Int,
        personId: UUID,
    ): Map<String, HackDayAbsenceReason> {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        val leaveDays = leaveDayPort.findAllActiveByPerson(from, to, personId)
        val sickDays = sickDayPort.findAllActiveByPerson(from, to, personId)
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
            leaveDays = leaveDayPort.findAllActiveByPerson(event.from, event.to, personId),
            sickDays = sickDayPort.findAllActiveByPerson(event.from, event.to, personId),
        )

    /**
     * Holiday or sickness on a hack day someone signed up for cuts the sign-up to the hours they weren't absent;
     * a day missed entirely drops it. The sign-up must not count hours the person was away as attended.
     * Safe to call again for the same absences.
     */
    fun cutHackSignUps(change: AbsenceChanged) {
        val holidayHours =
            leaveDayPort
                .findAllActiveByPerson(change.from, change.to, change.personId)
                .filter { it.countsAsHoliday() }
                .map { it.hoursPerDay() }
        val sickHours =
            sickDayPort
                .findAllActiveByPerson(change.from, change.to, change.personId)
                .filter { it.counts() }
                .map { it.hoursPerDay() }
        val absences = holidayHours + sickHours
        transaction.inTransaction {
            eventRepository
                .findAllAttendedByPerson(change.from, change.to, change.personId)
                .filter { it.type == EventType.FLOCK_HACK_DAY }
                .mapNotNull { eventRepository.findByCodeForUpdate(it.code) }
                .forEach { event ->
                    val present =
                        event.hoursPerDay().mapValues { (date, hours) ->
                            (hours - absences.fold(BigDecimal.ZERO) { acc, absent -> acc + (absent[date] ?: BigDecimal.ZERO) })
                                .max(BigDecimal.ZERO)
                        }
                    val cut = event.cutSignUpsOf(change.personId, present)
                    if (cut != event) eventRepository.saveEventDays(cut).also { audit.record(old = event, new = it) }
                }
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
        leaveDays: List<EventLeaveDay>,
        sickDays: List<EventSickDay>,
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
        contracts: List<HackTimeContract>,
        leaveDays: List<EventLeaveDay>,
        sickDays: List<EventSickDay>,
    ): List<HackDayAbsence> {
        val holidayHoursByPerson =
            leaveDays
                .filter { it.countsAsHoliday() }
                .groupBy({ it.personUuid }, { it.hoursPerDay() })
        val sickHoursByPerson =
            sickDays
                .filter { it.counts() }
                .mapNotNull { sickDay -> sickDay.personUuid?.let { it to sickDay.hoursPerDay() } }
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
                    .map { it.personUuid }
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

    private fun EventLeaveDay.countsAsHoliday() = holiday && status != ApprovalStatus.REJECTED

    private fun EventSickDay.counts() = status != ApprovalStatus.REJECTED

    private fun EventLeaveDay.hoursPerDay() = hoursPerDay(from, to, hours, days)

    // Every sick day that was saved has a period; one without is on no date at all
    private fun EventSickDay.hoursPerDay(): Map<LocalDate, BigDecimal> {
        val from = from ?: return emptyMap()
        val to = to ?: return emptyMap()
        return hoursPerDay(from, to, hours, days)
    }

    private fun HackTimeContract.covers(date: LocalDate) = !from.isAfter(date) && to?.isBefore(date) != true

    private fun Map<UUID, List<Map<LocalDate, BigDecimal>>>.hoursOn(
        personId: UUID,
        date: LocalDate,
    ): BigDecimal = this[personId].orEmpty().fold(BigDecimal.ZERO) { acc, hours -> acc + (hours[date] ?: BigDecimal.ZERO) }
}

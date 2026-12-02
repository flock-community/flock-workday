package community.flock.eco.workday.application.event.service

import community.flock.eco.workday.application.budget.service.HackDayAbsenceReason
import community.flock.eco.workday.application.common.domain.Status
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractInternal
import community.flock.eco.workday.application.contract.service.ContractEntityFinder
import community.flock.eco.workday.application.event.model.Event
import community.flock.eco.workday.application.event.model.EventType
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDay
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayEvent
import community.flock.eco.workday.application.leaveday.service.LeaveDayEntityFinder
import community.flock.eco.workday.application.sickday.adapters.outbound.database.model.SickDay
import community.flock.eco.workday.application.sickday.domain.model.SickDayEvent
import community.flock.eco.workday.application.sickday.service.SickDayEntityFinder
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

/**
 * A hack day someone missed because of holiday or sickness still costs them hack budget.
 * Per hack day date the absence counts up to the hours of the hack day itself.
 */
data class HackDayAbsence(
    val event: Event,
    val date: LocalDate,
    val personId: UUID,
    val holidayHours: BigDecimal,
    val sickHours: BigDecimal,
)

/** A holiday, sick day or hack day sign-up of this person in this period was created or changed. */
data class AbsenceChanged(
    val personId: UUID,
    val from: LocalDate,
    val to: LocalDate,
)

fun Iterable<HackDayAbsence>.holidayHours(): BigDecimal = fold(BigDecimal.ZERO) { acc, it -> acc + it.holidayHours }

fun Iterable<HackDayAbsence>.sickHours(): BigDecimal = fold(BigDecimal.ZERO) { acc, it -> acc + it.sickHours }

@Service
class HackDayAbsenceService(
    private val eventService: EventService,
    private val contractEntityFinder: ContractEntityFinder,
    private val leaveDayEntityFinder: LeaveDayEntityFinder,
    private val sickDayEntityFinder: SickDayEntityFinder,
) {
    fun findAllByYear(year: Int): List<HackDayAbsence> {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        return hackDayAbsences(
            hackDays = eventService.findAllEventsOf(year),
            contracts = contractEntityFinder.findAllActive(from, to).filterIsInstance<ContractInternal>(),
            leaveDays = leaveDayEntityFinder.findAllActive(from, to),
            sickDays = sickDayEntityFinder.findAllActive(from, to),
        )
    }

    fun findAllByYearAndPerson(
        year: Int,
        personId: UUID,
    ): List<HackDayAbsence> {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        return hackDayAbsences(
            hackDays = eventService.findAllEventsOf(year),
            contracts = contractEntityFinder.findAllActiveByPerson(from, to, personId).filterIsInstance<ContractInternal>(),
            leaveDays = leaveDayEntityFinder.findAllActiveByPerson(from, to, personId),
            sickDays = sickDayEntityFinder.findAllActiveByPerson(from, to, personId),
        )
    }

    /** Hack days the person was on holiday or sick on, by event code; their attendance is locked. */
    fun findMissedHackDays(
        year: Int,
        personId: UUID,
    ): Map<String, HackDayAbsenceReason> {
        val from = LocalDate.of(year, 1, 1)
        val to = LocalDate.of(year, 12, 31)
        val leaveDays = leaveDayEntityFinder.findAllActiveByPerson(from, to, personId)
        val sickDays = sickDayEntityFinder.findAllActiveByPerson(from, to, personId)
        return eventService
            .findAllEventsOf(year)
            .mapNotNull { event -> event.missedThrough(leaveDays, sickDays)?.let { event.code to it } }
            .toMap()
    }

    @EventListener
    fun cutHackSignUps(event: LeaveDayEvent) =
        with(event.leaveDay) {
            cutHackSignUps(AbsenceChanged(person.uuid, from, to))
        }

    @EventListener
    fun cutHackSignUps(event: SickDayEvent) {
        // A sick day that was just saved has a person and a period
        val sickDay = event.sickDay
        cutHackSignUps(AbsenceChanged(sickDay.person?.uuid ?: return, sickDay.from ?: return, sickDay.to ?: return))
    }

    // The sign-up must not count hours the person was away as attended.
    @EventListener
    fun cutHackSignUps(change: AbsenceChanged) {
        val holidayHours =
            leaveDayEntityFinder
                .findAllActiveByPerson(change.from, change.to, change.personId)
                .filter { it.type == LeaveDayType.HOLIDAY && it.status != Status.REJECTED }
                .map { it.hoursPerDay() }
        val sickHours =
            sickDayEntityFinder
                .findAllActiveByPerson(change.from, change.to, change.personId)
                .filter { it.status != Status.REJECTED }
                .map { it.hoursPerDay() }
        val absences = holidayHours + sickHours
        eventService.cutHackSignUpsForAbsence(change.personId, change.from, change.to) { date ->
            absences.fold(BigDecimal.ZERO) { acc, hours -> acc + (hours[date] ?: BigDecimal.ZERO) }
        }
    }

    fun missedHackDay(
        event: Event,
        personId: UUID,
    ): HackDayAbsenceReason? =
        event.missedThrough(
            leaveDays = leaveDayEntityFinder.findAllActiveByPerson(event.from, event.to, personId),
            sickDays = sickDayEntityFinder.findAllActiveByPerson(event.from, event.to, personId),
        )
}

// Sickness wins over holiday when someone has both on the same hack day.
private fun Event.missedThrough(
    leaveDays: Iterable<LeaveDay>,
    sickDays: Iterable<SickDay>,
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
        absentOn(sickDays.filter { it.status != Status.REJECTED }.map { it.hoursPerDay() }) -> HackDayAbsenceReason.SICK
        absentOn(
            leaveDays.filter { it.type == LeaveDayType.HOLIDAY && it.status != Status.REJECTED }.map { it.hoursPerDay() },
        ) -> HackDayAbsenceReason.HOLIDAY
        else -> null
    }
}

internal fun hackDayAbsences(
    hackDays: Iterable<Event>,
    contracts: Iterable<ContractInternal>,
    leaveDays: Iterable<LeaveDay>,
    sickDays: Iterable<SickDay>,
): List<HackDayAbsence> {
    val holidayHoursByPerson =
        leaveDays
            .filter { it.type == LeaveDayType.HOLIDAY && it.status != Status.REJECTED }
            .groupBy({ it.person.uuid }, { it.hoursPerDay() })
    val sickHoursByPerson =
        sickDays
            .filter { it.status != Status.REJECTED }
            .groupBy({ it.person.uuid }, { it.hoursPerDay() })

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
                .map { it.person!!.uuid }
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

private fun ContractInternal.covers(date: LocalDate) = !from.isAfter(date) && (to == null || !to!!.isBefore(date))

private fun Map<UUID, List<Map<LocalDate, BigDecimal>>>.hoursOn(
    personId: UUID,
    date: LocalDate,
): BigDecimal = this[personId].orEmpty().fold(BigDecimal.ZERO) { acc, hours -> acc + (hours[date] ?: BigDecimal.ZERO) }

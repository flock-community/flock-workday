package community.flock.eco.workday.application.calendar.domain.model

import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import java.time.LocalDate
import java.time.Period

/** What the calendar feed shows: one event per holiday. */
data class Calendar(
    val events: List<CalendarEvent>,
)

data class CalendarEvent(
    val uid: String?,
    val summary: String?,
    val startDate: LocalDate?,
    val durationInDays: Int?,
)

fun Iterable<LeaveDay>.toCalendar() = Calendar(map { it.toCalendarEvent() })

private fun LeaveDay.toCalendarEvent() =
    CalendarEvent(
        uid = code,
        startDate = from,
        durationInDays = durationInDays,
        summary = "Vakantie ${person.getFullName()} ($durationInDays dagen)",
    )

// Kept as it was: Period.days is the days part only, so leave of a month or longer shows too few days
private val LeaveDay.durationInDays get() = Period.between(from, to).days + 1

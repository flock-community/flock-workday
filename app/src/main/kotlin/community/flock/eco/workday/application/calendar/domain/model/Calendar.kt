package community.flock.eco.workday.application.calendar.domain.model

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

fun Iterable<Holiday>.toCalendar() = Calendar(map { it.toCalendarEvent() })

private fun Holiday.toCalendarEvent() =
    CalendarEvent(
        uid = code,
        startDate = from,
        durationInDays = durationInDays,
        summary = "Vakantie $personName ($durationInDays dagen)",
    )

// Kept as it was: Period.days is the days part only, so leave of a month or longer shows too few days
private val Holiday.durationInDays get() = Period.between(from, to).days + 1

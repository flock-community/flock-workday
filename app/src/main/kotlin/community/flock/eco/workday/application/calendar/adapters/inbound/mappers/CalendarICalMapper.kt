package community.flock.eco.workday.application.calendar.adapters.inbound.mappers

import biweekly.ICalendar
import biweekly.component.VEvent
import biweekly.component.VTimezone
import biweekly.io.TimezoneAssignment
import biweekly.io.TimezoneInfo
import biweekly.util.Duration
import community.flock.eco.workday.application.calendar.domain.model.Calendar
import community.flock.eco.workday.application.calendar.domain.model.CalendarEvent
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.TimeZone

private const val TIMEZONE_ID = "Europe/Amsterdam"

private val defaultTimezoneInfo =
    TimezoneInfo().apply {
        defaultTimezone =
            TimezoneAssignment(
                TimeZone.getTimeZone(ZoneId.of(TIMEZONE_ID)),
                VTimezone(TIMEZONE_ID),
            )
    }

/** The calendar in the iCalendar format. */
fun Calendar.produce(): String =
    ICalendar()
        .apply {
            setName("Flock. Holidays")
            timezoneInfo = defaultTimezoneInfo
        }.also { iCalendar ->
            events
                .map { it.produce() }
                .forEach { iCalendar.addEvent(it) }
        }.write()

private fun CalendarEvent.produce(): VEvent =
    VEvent()
        .apply {
            setUid(this@produce.uid)
            setSummary(this@produce.summary)
            setDateStart(this@produce.startDate?.toDate())
            setDuration(Duration.builder().days(this@produce.durationInDays).build())
        }

private fun LocalDate.toDate() =
    atStartOfDay(ZoneId.of(TIMEZONE_ID))
        .toInstant()
        .let { Date.from(it) }

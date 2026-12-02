package community.flock.eco.workday.application.google.domain.model

import community.flock.eco.workday.application.workday.domain.model.WorkDay
import java.time.LocalDate
import java.time.temporal.WeekFields

/** The hours worked on [date]. */
data class WorkWeekDay(
    val date: LocalDate,
    val value: Double,
)

/** The days of a work day per ISO week number, in the order of the period; empty when it has no hours per day. */
fun WorkDay.toWorkWeeks(): Map<Int, List<WorkWeekDay>> {
    val workWeeks = mutableMapOf<Int, MutableList<WorkWeekDay>>()
    val days = days
    if (days != null) {
        var currentDay = from
        var index = 0
        while (!currentDay.isAfter(to)) {
            val workWeek = workWeeks.getOrPut(getWeekNumber(currentDay)) { mutableListOf() }
            workWeek.add(WorkWeekDay(currentDay, days[index++]))
            currentDay = currentDay.plusDays(1)
        }
    }
    return workWeeks
}

private fun getWeekNumber(date: LocalDate): Int = date.get(WeekFields.ISO.weekOfYear())

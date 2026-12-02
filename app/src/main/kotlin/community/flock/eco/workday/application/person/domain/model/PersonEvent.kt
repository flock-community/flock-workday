package community.flock.eco.workday.application.person.domain.model

import java.time.LocalDate

data class PersonEvent(
    val person: Person,
    val eventType: EventType,
    val eventDate: LocalDate,
) {
    enum class EventType {
        JOIN_DAY,
        BIRTHDAY,
    }
}

fun LocalDate.isBetweenIgnoreYear(
    start: LocalDate,
    end: LocalDate,
): Boolean {
    var nextDate = this.withYear(start.year)
    if (nextDate.isBefore(start)) nextDate = nextDate.plusYears(1)
    return (nextDate.isAfter(start) || nextDate.isEqual(start)) && nextDate.isBefore(end)
}

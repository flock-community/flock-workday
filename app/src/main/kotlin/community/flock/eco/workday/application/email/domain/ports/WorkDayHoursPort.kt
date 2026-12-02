package community.flock.eco.workday.application.email.domain.ports

import community.flock.eco.workday.application.email.domain.model.PersonWorkDayHours
import java.time.LocalDate

interface WorkDayHoursPort {
    /** The hours of work days per person who has data between [from] and [to], sorted by last name. */
    fun findWorkDayHoursPerPerson(
        from: LocalDate,
        to: LocalDate,
    ): List<PersonWorkDayHours>
}

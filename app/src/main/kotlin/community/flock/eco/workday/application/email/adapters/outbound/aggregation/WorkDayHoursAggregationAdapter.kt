package community.flock.eco.workday.application.email.adapters.outbound.aggregation

import community.flock.eco.workday.application.aggregation.domain.services.AggregationService
import community.flock.eco.workday.application.email.domain.model.PersonWorkDayHours
import community.flock.eco.workday.application.email.domain.ports.WorkDayHoursPort
import org.springframework.stereotype.Component
import java.time.LocalDate

// The reminder takes the hours per person from the totals of the aggregation slice
@Component
class WorkDayHoursAggregationAdapter(
    private val aggregationService: AggregationService,
) : WorkDayHoursPort {
    override fun findWorkDayHoursPerPerson(
        from: LocalDate,
        to: LocalDate,
    ): List<PersonWorkDayHours> =
        aggregationService
            .totalPerPerson(from, to)
            .map { PersonWorkDayHours(personUuid = it.id, workDayHours = it.workDays) }
}

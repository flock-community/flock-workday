package community.flock.eco.workday.application.email.adapters.outbound.aggregation

import community.flock.eco.workday.application.aggregation.service.AggregationService
import community.flock.eco.workday.application.email.domain.model.PersonWorkDayHours
import community.flock.eco.workday.application.email.domain.ports.WorkDayHoursPort
import org.springframework.stereotype.Component
import java.time.LocalDate

// Aggregation is not in the hexagonal layout yet: the reminder takes the totals from its service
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

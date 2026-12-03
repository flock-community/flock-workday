package community.flock.eco.workday.application.aggregation.adapters.outbound.workday

import community.flock.eco.workday.application.aggregation.domain.ports.WorkDayPort
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The aggregation slice takes the work days from the domain service of the workday slice
@Component
class AggregationWorkDayAdapter(
    private val workDayService: WorkDayService,
) : WorkDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<WorkDay> = workDayService.findAllActive(from, to)

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<WorkDay> = workDayService.findAllActiveByPerson(from, to, personUuid)
}

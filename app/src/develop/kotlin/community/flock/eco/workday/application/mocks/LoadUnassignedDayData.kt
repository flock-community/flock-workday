package community.flock.eco.workday.application.mocks

import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayForm
import community.flock.eco.workday.application.unassignedday.domain.services.UnassignedDayService
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Pino was between two jobs for the first full week of last month. */
@Component
@ConditionalOnProperty(prefix = "flock.eco.workday", name = ["develop"])
class LoadUnassignedDayData(
    private val service: UnassignedDayService,
    loadPersonData: LoadPersonData,
    loadData: LoadData,
) {
    init {
        loadData.load {
            val monday =
                LocalDate
                    .now()
                    .minusMonths(1)
                    .with(TemporalAdjusters.firstInMonth(DayOfWeek.MONDAY))
            service.create(
                UnassignedDayForm(
                    description = "Between two jobs",
                    from = monday,
                    to = monday.plusDays(4),
                    hours = 40.0,
                    days = List(5) { 8.0 },
                    personId = loadPersonData.findPersonByUserEmail("pino@sesam.straat").uuid,
                ),
            )
        }
    }
}

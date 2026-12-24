package community.flock.eco.workday.application.unassignedhours.config

import community.flock.eco.workday.application.unassignedhours.adapters.outbound.database.UnassignedHoursPersistenceAdapter
import community.flock.eco.workday.application.unassignedhours.adapters.outbound.person.UnassignedHoursPersonAdapter
import community.flock.eco.workday.application.unassignedhours.domain.services.UnassignedHoursService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UnassignedHoursConfiguration {
    @Bean
    fun unassignedHoursService(
        unassignedHoursPersistenceAdapter: UnassignedHoursPersistenceAdapter,
        unassignedHoursPersonAdapter: UnassignedHoursPersonAdapter,
    ) = UnassignedHoursService(
        unassignedHoursRepository = unassignedHoursPersistenceAdapter,
        personPort = unassignedHoursPersonAdapter,
    )
}

package community.flock.eco.workday.application.calendar.config

import community.flock.eco.workday.application.calendar.domain.services.CalendarService
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class CalendarConfiguration {
    @Bean
    fun calendarService(leaveDayPersistenceAdapter: LeaveDayPersistenceAdapter) =
        CalendarService(leaveDayRepository = leaveDayPersistenceAdapter)
}

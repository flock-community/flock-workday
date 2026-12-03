package community.flock.eco.workday.application.calendar.config

import community.flock.eco.workday.application.calendar.adapters.outbound.leaveday.CalendarLeaveDayAdapter
import community.flock.eco.workday.application.calendar.domain.services.CalendarService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class CalendarConfiguration {
    @Bean
    fun calendarService(calendarLeaveDayAdapter: CalendarLeaveDayAdapter) = CalendarService(leaveDayPort = calendarLeaveDayAdapter)
}

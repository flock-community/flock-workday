package community.flock.eco.workday.application.calendar.config

import community.flock.eco.workday.application.calendar.domain.services.CalendarService
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class CalendarConfiguration {
    @Bean
    fun calendarService(leaveDayService: LeaveDayService) = CalendarService(leaveDayService = leaveDayService)
}

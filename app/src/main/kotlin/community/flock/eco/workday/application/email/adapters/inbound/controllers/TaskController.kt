package community.flock.eco.workday.application.email.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.GetTaskReminder
import community.flock.eco.workday.application.email.domain.services.WorkDayReminderService
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.web.bind.annotation.RestController

@RestController
class TaskController(
    private val workDayReminderService: WorkDayReminderService,
) : GetTaskReminder.Handler {
    override suspend fun getTaskReminder(request: GetTaskReminder.Request): GetTaskReminder.Response<*> {
        // The mail names the month in the locale of the request
        workDayReminderService.sendReminders(LocaleContextHolder.getLocale())
        return GetTaskReminder.Response200
    }
}

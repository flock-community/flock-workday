package community.flock.eco.workday.application.calendar.adapters.inbound.mcp

import community.flock.eco.workday.api.endpoint.GetCalendar
import community.flock.eco.workday.application.calendar.adapters.inbound.controllers.CalendarController
import org.springframework.stereotype.Component
import org.springframework.web.server.ResponseStatusException

/** The tool of the endpoint that [CalendarController] has on a plain Spring mapping. */
@Component
class CalendarTools(
    private val controller: CalendarController,
) : GetCalendar.Handler {
    override suspend fun getCalendar(request: GetCalendar.Request): GetCalendar.Response<*> {
        val calendar = controller.get(request.queries.token)
        return calendar.body?.let { GetCalendar.Response200(it) } ?: throw ResponseStatusException(calendar.statusCode)
    }
}

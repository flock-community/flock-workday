package community.flock.eco.workday.application.google.adapters.inbound.mcp

import community.flock.eco.workday.api.endpoint.ExportWorkDay
import community.flock.eco.workday.api.model.WorkDayExport
import community.flock.eco.workday.application.google.adapters.inbound.controllers.GoogleExportController
import org.springframework.beans.factory.ObjectProvider
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.server.ResponseStatusException

/** The tool of [GoogleExportController], which only exists when the Google integration is enabled. */
@Component
class WorkDayExportTools(
    private val controller: ObjectProvider<GoogleExportController>,
) : ExportWorkDay.Handler {
    override suspend fun exportWorkDay(request: ExportWorkDay.Request): ExportWorkDay.Response<*> {
        val export = controller.ifAvailable ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "The Google integration is switched off")
        val authentication = SecurityContextHolder.getContext().authentication
        return ExportWorkDay.Response200(WorkDayExport(export.exportWorkday(request.path.code, authentication).link))
    }
}

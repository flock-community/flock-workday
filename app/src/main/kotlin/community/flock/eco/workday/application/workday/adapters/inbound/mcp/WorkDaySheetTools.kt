package community.flock.eco.workday.application.workday.adapters.inbound.mcp

import community.flock.eco.workday.api.endpoint.GetWorkDaySheet
import community.flock.eco.workday.api.endpoint.PostWorkDaySheet
import community.flock.eco.workday.application.document.domain.services.DocumentService
import community.flock.eco.workday.application.workday.adapters.inbound.controllers.WorkdayController
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * The tools of the endpoints that [WorkdayController] has on a plain Spring mapping. A tool sends a file as
 * base64 in its JSON, not as the multipart form of the website.
 */
@Component
class WorkDaySheetTools(
    private val controller: WorkdayController,
    private val documentService: DocumentService,
) : GetWorkDaySheet.Handler,
    PostWorkDaySheet.Handler {
    override suspend fun getWorkDaySheet(request: GetWorkDaySheet.Request): GetWorkDaySheet.Response<*> {
        val file = controller.getSheets(UUID.fromString(request.path.file), request.path.name)
        return GetWorkDaySheet.Response200(file.headers.contentType.toString(), file.body!!)
    }

    @PreAuthorize("hasAuthority('WorkDayAuthority.WRITE')")
    override suspend fun postWorkDaySheet(request: PostWorkDaySheet.Request): PostWorkDaySheet.Response<*> =
        PostWorkDaySheet.Response200(documentService.storeDocument(request.body.file).toString())
}

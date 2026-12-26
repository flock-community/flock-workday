package community.flock.eco.workday.application.expense.adapters.inbound.mcp

import community.flock.eco.workday.api.endpoint.ExpenseFilesCreate
import community.flock.eco.workday.api.endpoint.ExpenseGetFiles
import community.flock.eco.workday.application.document.domain.services.DocumentService
import community.flock.eco.workday.application.expense.adapters.inbound.controllers.ExpenseController
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * The tools of the endpoints that [ExpenseController] has on a plain Spring mapping. A tool sends a file as
 * base64 in its JSON, not as the multipart form of the website.
 */
@Component
class ExpenseFileTools(
    private val controller: ExpenseController,
    private val documentService: DocumentService,
) : ExpenseGetFiles.Handler,
    ExpenseFilesCreate.Handler {
    override suspend fun expenseGetFiles(request: ExpenseGetFiles.Request): ExpenseGetFiles.Response<*> {
        val file = controller.getFiles(UUID.fromString(request.path.file), request.path.name)
        return ExpenseGetFiles.Response200(file.headers.contentType.toString(), file.body!!)
    }

    @PreAuthorize("hasAuthority('ExpenseAuthority.WRITE')")
    override suspend fun expenseFilesCreate(request: ExpenseFilesCreate.Request): ExpenseFilesCreate.Response<*> =
        ExpenseFilesCreate.Response200(documentService.storeDocument(request.body.file).toString())
}

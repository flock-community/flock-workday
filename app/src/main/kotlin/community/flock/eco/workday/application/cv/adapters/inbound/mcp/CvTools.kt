package community.flock.eco.workday.application.cv.adapters.inbound.mcp

import community.flock.eco.workday.api.endpoint.GetCvDocx
import community.flock.eco.workday.api.endpoint.GetCvPdf
import community.flock.eco.workday.application.cv.adapters.inbound.controllers.CvController
import org.springframework.stereotype.Component

/** The tools of the endpoints that [CvController] has on a plain Spring mapping. */
@Component
class CvTools(
    private val controller: CvController,
) : GetCvPdf.Handler,
    GetCvDocx.Handler {
    override suspend fun getCvPdf(request: GetCvPdf.Request): GetCvPdf.Response<*> {
        val pdf = controller.getCvPdf(request.path.code, request.queries.version)
        return pdf.body?.let { GetCvPdf.Response200(pdf.headers.contentType.toString(), it) } ?: GetCvPdf.Response404
    }

    override suspend fun getCvDocx(request: GetCvDocx.Request): GetCvDocx.Response<*> {
        val docx = controller.getCvDocx(request.path.code, request.queries.version)
        return docx.body?.let { GetCvDocx.Response200(docx.headers.contentType.toString(), it) } ?: GetCvDocx.Response404
    }
}

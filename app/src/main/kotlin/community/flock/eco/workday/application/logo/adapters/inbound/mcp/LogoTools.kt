package community.flock.eco.workday.application.logo.adapters.inbound.mcp

import community.flock.eco.workday.api.endpoint.GetLogoImage
import community.flock.eco.workday.application.logo.adapters.inbound.controllers.LogoController
import org.springframework.stereotype.Component

/** The tool of the endpoint that [LogoController] has on a plain Spring mapping. */
@Component
class LogoTools(
    private val controller: LogoController,
) : GetLogoImage.Handler {
    override suspend fun getLogoImage(request: GetLogoImage.Request): GetLogoImage.Response<*> {
        val image = controller.getLogoImage(request.path.id)
        return image.body?.let { GetLogoImage.Response200(image.headers.contentType.toString(), it) } ?: GetLogoImage.Response404
    }
}

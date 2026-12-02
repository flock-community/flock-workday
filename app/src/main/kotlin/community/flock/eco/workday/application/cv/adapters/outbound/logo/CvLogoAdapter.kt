package community.flock.eco.workday.application.cv.adapters.outbound.logo

import community.flock.eco.workday.application.cv.domain.ports.LogoPort
import community.flock.eco.workday.application.logo.domain.model.Logo
import community.flock.eco.workday.application.logo.domain.services.LogoService
import org.springframework.stereotype.Component
import java.util.UUID

// The cv slice takes the logos from the domain service of the logo slice
@Component
class CvLogoAdapter(
    private val logoService: LogoService,
) : LogoPort {
    override fun findById(id: UUID): Logo? = logoService.findById(id)

    override fun exists(id: UUID): Boolean = logoService.exists(id)
}

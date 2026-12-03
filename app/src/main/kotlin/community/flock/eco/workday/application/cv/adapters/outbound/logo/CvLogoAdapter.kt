package community.flock.eco.workday.application.cv.adapters.outbound.logo

import community.flock.eco.workday.application.cv.domain.ports.LogoPort
import community.flock.eco.workday.application.logo.domain.services.LogoService
import org.springframework.stereotype.Component
import java.util.UUID

// The cv slice takes the logos from the domain service of the logo slice
@Component
class CvLogoAdapter(
    private val logoService: LogoService,
) : LogoPort {
    override fun findImage(id: UUID): ByteArray? = logoService.findById(id)?.data

    override fun exists(id: UUID): Boolean = logoService.exists(id)
}

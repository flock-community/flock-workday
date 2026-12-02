package community.flock.eco.workday.application.cv.adapters.outbound.pdf

import community.flock.eco.workday.application.cv.domain.model.CvDocumentContent
import community.flock.eco.workday.application.cv.domain.ports.CvPdfPort
import org.springframework.stereotype.Component

/** Draws a CV as PDF with [CvPdf]. */
@Component
class CvPdfAdapter : CvPdfPort {
    override fun render(content: CvDocumentContent): ByteArray = CvPdf.render(content)
}

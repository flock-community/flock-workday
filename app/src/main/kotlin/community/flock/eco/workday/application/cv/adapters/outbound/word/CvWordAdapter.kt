package community.flock.eco.workday.application.cv.adapters.outbound.word

import community.flock.eco.workday.application.cv.domain.model.CvDocumentContent
import community.flock.eco.workday.application.cv.domain.ports.CvWordPort
import org.springframework.stereotype.Component

/** Writes a CV as a Word document with [CvWord]. */
@Component
class CvWordAdapter : CvWordPort {
    override fun render(content: CvDocumentContent): ByteArray = CvWord.render(content)
}

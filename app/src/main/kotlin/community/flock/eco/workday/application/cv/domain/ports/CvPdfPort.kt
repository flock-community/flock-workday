package community.flock.eco.workday.application.cv.domain.ports

import community.flock.eco.workday.application.cv.domain.model.CvDocumentContent

/** Draws a CV in the Flock template as a PDF. */
interface CvPdfPort {
    fun render(content: CvDocumentContent): ByteArray
}

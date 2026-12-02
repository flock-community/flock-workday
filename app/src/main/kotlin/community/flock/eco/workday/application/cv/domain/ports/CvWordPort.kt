package community.flock.eco.workday.application.cv.domain.ports

import community.flock.eco.workday.application.cv.domain.model.CvDocumentContent

/** Writes a CV in the Flock template as a Word document (.docx). */
interface CvWordPort {
    fun render(content: CvDocumentContent): ByteArray
}

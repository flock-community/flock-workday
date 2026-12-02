package community.flock.eco.workday.application.cv.domain.services

import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.cv.domain.model.CvDocumentContent
import community.flock.eco.workday.application.cv.domain.ports.CvImagePort
import community.flock.eco.workday.application.cv.domain.ports.CvPdfPort
import community.flock.eco.workday.application.cv.domain.ports.CvWordPort
import community.flock.eco.workday.application.logo.domain.ports.LogoPersistencePort
import community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort

/** A CV as a document to download: PDF or Word, in the Flock template. */
class CvDocumentService(
    private val logoRepository: LogoPersistencePort,
    private val personRepository: PersonPersistencePort,
    private val images: CvImagePort,
    private val pdf: CvPdfPort,
    private val word: CvWordPort,
) {
    private val disc by lazy { images.disc(DISC_SIZE) }

    fun pdf(cv: Cv): ByteArray = pdf.render(content(cv))

    fun word(cv: Cv): ByteArray = word.render(content(cv))

    /** The CV with its images; a logo deleted since, or an image that cannot be read, is left out. */
    fun content(cv: Cv): CvDocumentContent =
        CvDocumentContent(
            cv = cv,
            photo = personRepository.findPhoto(cv.person.internalId)?.let { images.photo(it.data, PHOTO_SIZE) },
            logos =
                cv.experiences
                    .mapNotNull { it.logoId }
                    .distinct()
                    .mapNotNull { id ->
                        logoRepository.findById(id)?.let { images.logo(it.data, LOGO_WIDTH, LOGO_HEIGHT) }?.let { id to it }
                    }.toMap(),
            disc = disc,
        )

    companion object {
        /** Sizes in points, as in the template. */
        const val PHOTO_SIZE = 91.0
        const val LOGO_WIDTH = 90.0
        const val LOGO_HEIGHT = 48.0
        const val DISC_SIZE = 44.0
    }
}

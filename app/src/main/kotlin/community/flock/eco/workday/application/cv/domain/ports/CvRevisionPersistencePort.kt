package community.flock.eco.workday.application.cv.domain.ports

import community.flock.eco.workday.application.cv.domain.model.CvRevision
import community.flock.eco.workday.application.cv.domain.model.CvRevisionContent
import community.flock.eco.workday.application.cv.domain.model.CvRevisionSummary
import java.util.UUID

interface CvRevisionPersistencePort {
    /** When the earlier versions of the CV with [code] were saved, latest first. */
    fun findAllByCvCode(code: String): List<CvRevisionSummary>

    fun findByIdAndCvCode(
        id: UUID,
        code: String,
    ): CvRevision?

    /** Only what the revision held and when it was saved: the CV and its person are not read. */
    fun findContentByIdAndCvCode(
        id: UUID,
        code: String,
    ): CvRevisionContent?

    fun save(revision: CvRevision)
}

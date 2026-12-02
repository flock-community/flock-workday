package community.flock.eco.workday.application.cv.adapters.outbound.database.model

import community.flock.eco.workday.application.cv.domain.model.CvLanguage
import java.time.Instant
import java.util.UUID

// What a query of the CV repositories reads instead of a whole entity

/** When a revision was saved, without its content: what the list of revisions shows. */
interface CvRevisionSummaryRow {
    val id: UUID
    val savedAt: Instant
}

/** What a revision held (as JSON) and when it was saved, without the CV (and the person and photo) it belongs to. */
interface CvRevisionContentRow {
    val savedAt: Instant
    val content: String
}

/** An assignment on a base CV with the CV and person it belongs to; see `CvRepository.findBaseExperiencesByClient`. */
data class CvClientExperienceRow(
    val cvCode: String,
    val language: CvLanguage,
    val personUuid: UUID,
    val firstname: String,
    val lastname: String,
    val experience: CvExperience,
)

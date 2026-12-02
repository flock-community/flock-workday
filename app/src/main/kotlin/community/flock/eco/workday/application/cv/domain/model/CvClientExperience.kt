package community.flock.eco.workday.application.cv.domain.model

import java.util.UUID

/** An assignment on a base CV with the CV and person it belongs to. */
data class CvClientExperience(
    val cvCode: String,
    val language: CvLanguage,
    val personUuid: UUID,
    val firstname: String,
    val lastname: String,
    val experience: CvExperience,
)

package community.flock.eco.workday.application.cv.domain.model

import java.time.Instant
import java.util.UUID

/**
 * An earlier version of a [Cv]: what it held until it was saved at [savedAt]. The
 * [content] is a snapshot, so a revision keeps its shape even when the CV it belongs
 * to changes.
 */
data class CvRevision(
    val id: UUID = UUID.randomUUID(),
    val cv: Cv,
    val savedAt: Instant,
    val content: CvSnapshot,
)

/** When a revision was saved, without its content: what the list of revisions shows. */
data class CvRevisionSummary(
    val id: UUID,
    val savedAt: Instant,
)

/** What a revision held and when it was saved, without the CV (and the person) it belongs to. */
data class CvRevisionContent(
    val savedAt: Instant,
    val content: CvSnapshot,
)

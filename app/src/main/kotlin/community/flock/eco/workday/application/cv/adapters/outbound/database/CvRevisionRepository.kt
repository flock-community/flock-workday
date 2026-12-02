package community.flock.eco.workday.application.cv.adapters.outbound.database

import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevision
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevisionContentRow
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevisionSummaryRow
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Repository
interface CvRevisionRepository : JpaRepository<CvRevision, UUID> {
    fun findAllByCvCodeOrderBySavedAtDesc(code: String): List<CvRevisionSummaryRow>

    fun findFirstByCvCodeOrderBySavedAtDesc(code: String): CvRevision?

    fun findByIdAndCvCode(
        id: UUID,
        code: String,
    ): CvRevision?

    @Query("select r.savedAt as savedAt, r.content as content from CvRevision r where r.id = :id and r.cv.code = :code")
    fun findContentByIdAndCvCode(
        id: UUID,
        code: String,
    ): CvRevisionContentRow?
}

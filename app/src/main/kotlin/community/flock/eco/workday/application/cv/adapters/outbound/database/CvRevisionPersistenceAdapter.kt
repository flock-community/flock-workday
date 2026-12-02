package community.flock.eco.workday.application.cv.adapters.outbound.database

import community.flock.eco.workday.application.cv.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.cv.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.cv.domain.model.CvRevision
import community.flock.eco.workday.application.cv.domain.model.CvRevisionContent
import community.flock.eco.workday.application.cv.domain.model.CvRevisionSummary
import community.flock.eco.workday.application.cv.domain.ports.CvRevisionPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.Cv as CvEntity

@Component
@Transactional
class CvRevisionPersistenceAdapter(
    private val cvRevisionRepository: CvRevisionRepository,
    private val entityManager: EntityManager,
) : CvRevisionPersistencePort {
    override fun findAllByCvCode(code: String): List<CvRevisionSummary> =
        cvRevisionRepository.findAllByCvCodeOrderBySavedAtDesc(code).map { it.toDomain() }

    override fun findByIdAndCvCode(
        id: UUID,
        code: String,
    ): CvRevision? = cvRevisionRepository.findByIdAndCvCode(id, code)?.toDomain()

    override fun findContentByIdAndCvCode(
        id: UUID,
        code: String,
    ): CvRevisionContent? = cvRevisionRepository.findContentByIdAndCvCode(id, code)?.toDomain()

    override fun save(revision: CvRevision) {
        cvRevisionRepository.save(revision.toEntity(entityManager.getReference(CvEntity::class.java, revision.cv.internalId)))
    }
}

package community.flock.eco.workday.application.cv.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.cv.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.cv.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.cv.domain.model.CvClientExperience
import community.flock.eco.workday.application.cv.domain.model.CvLanguage
import community.flock.eco.workday.application.cv.domain.ports.CvPersistencePort
import community.flock.eco.workday.application.cv.domain.ports.JobPort
import community.flock.eco.workday.application.cv.domain.ports.PersonPort
import jakarta.persistence.EntityManager
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.Cv as CvEntity

// A CV refers to its person and job by id only: they come from their own slices, through the
// ports of the CV slice, loaded in one go for a list of CVs.
@Component
@Transactional
class CvPersistenceAdapter(
    private val cvRepository: CvRepository,
    private val personPort: PersonPort,
    private val jobPort: JobPort,
    private val entityManager: EntityManager,
) : CvPersistencePort {
    override fun findAll(pageable: Pageable): Page<Cv> = cvRepository.findAll(pageable.toEntity()).toDomainPageOf { it.toDomain() }

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Cv> {
        val person = personPort.findByUuid(personUuid) ?: return Page(totalPages = 0, totalElements = 0, content = emptyList())
        return cvRepository.findAllByPersonId(person.internalId, pageable.toEntity()).toDomainPageOf { it.toDomain() }
    }

    override fun findByCode(code: String): Cv? = cvRepository.findByCode(code)?.toDomain()

    override fun findByCodeForUpdate(code: String): Cv? = cvRepository.findByCode(code)?.let(entityManager::locked)?.toDomain()

    override fun findAllByPersonUuidForUpdate(personUuid: UUID): List<Cv> =
        personId(personUuid)
            ?.let(cvRepository::findAllByPersonId)
            .orEmpty()
            .locked()
            .toDomain()

    override fun findByPersonUuidAndNameIgnoreCase(
        personUuid: UUID,
        name: String,
    ): Cv? = personId(personUuid)?.let { cvRepository.findByPersonIdAndNameIgnoreCase(it, name) }?.toDomain()

    override fun findBaseExperiencesByClient(
        client: String,
        max: Int,
    ): List<CvClientExperience> {
        val rows = cvRepository.findBaseExperiencesByClient(client, PageRequest.of(0, max))
        val persons = personPort.findAllByInternalIds(rows.map { it.personId }.toSet()).associateBy { it.internalId }
        return rows.map { it.toDomain(persons.getValue(it.personId)) }
    }

    override fun findBaseByPersonUuidAndLanguage(
        personUuid: UUID,
        language: CvLanguage,
    ): Cv? = personId(personUuid)?.let { cvRepository.findByPersonIdAndLanguageAndBase(it, language, true) }?.toDomain()

    override fun existsByPersonUuidAndLanguage(
        personUuid: UUID,
        language: CvLanguage,
    ): Boolean = personId(personUuid)?.let { cvRepository.existsByPersonIdAndLanguage(it, language) } ?: false

    override fun findAllByPersonUuidAndLanguageForUpdate(
        personUuid: UUID,
        language: CvLanguage,
    ): List<Cv> =
        personId(personUuid)
            ?.let { cvRepository.findAllByPersonIdAndLanguage(it, language) }
            .orEmpty()
            .locked()
            .toDomain()

    override fun existsByBasedOn(base: Cv): Boolean = cvRepository.existsByBasedOn(base.reference())

    override fun findAllByBasedOnForUpdate(base: Cv): List<Cv> = cvRepository.findAllByBasedOn(base.reference()).locked().toDomain()

    override fun save(cv: Cv): Cv = cvRepository.save(cv.toEntity(cv.basedOn?.reference())).toDomain()

    override fun saveAndFlush(cv: Cv): Cv = cvRepository.saveAndFlush(cv.toEntity(cv.basedOn?.reference())).toDomain()

    override fun makeBase(internalId: Long) = cvRepository.makeBase(internalId)

    override fun deleteByCode(code: String) = cvRepository.deleteByCode(code)

    private fun personId(personUuid: UUID): Long? = personPort.findByUuid(personUuid)?.internalId

    private fun List<CvEntity>.locked(): List<CvEntity> = onEach(entityManager::locked)

    private fun Cv.reference(): CvEntity = entityManager.getReference(CvEntity::class.java, internalId)

    private fun CvEntity.toDomain(): Cv = listOf(this).toDomain().single()

    /** The domain CVs of [this] entities, with the persons and jobs of them and of their bases loaded in one go. */
    private fun List<CvEntity>.toDomain(): List<Cv> {
        val personOf = CvPersonLookup(personPort, personIds())
        val jobOf = CvJobLookup(jobPort, jobIds())
        return map { it.toDomain(personOf, jobOf) }
    }
}

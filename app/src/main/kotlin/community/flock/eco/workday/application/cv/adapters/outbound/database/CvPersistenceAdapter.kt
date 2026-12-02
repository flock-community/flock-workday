package community.flock.eco.workday.application.cv.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.cv.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.cv.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.cv.domain.model.CvClientExperience
import community.flock.eco.workday.application.cv.domain.model.CvLanguage
import community.flock.eco.workday.application.cv.domain.ports.CvPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.Cv as CvEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

@Component
@Transactional
class CvPersistenceAdapter(
    private val cvRepository: CvRepository,
    private val entityManager: EntityManager,
) : CvPersistencePort {
    override fun findAll(pageable: Pageable): Page<Cv> = cvRepository.findAll(pageable.toEntity()).toDomainPage { toDomain() }

    override fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Cv> = cvRepository.findAllByPersonUuid(personUuid, pageable.toEntity()).toDomainPage { toDomain() }

    override fun findByCode(code: String): Cv? = cvRepository.findByCode(code)?.toDomain()

    override fun findByPersonUuidAndNameIgnoreCase(
        personUuid: UUID,
        name: String,
    ): Cv? = cvRepository.findByPersonUuidAndNameIgnoreCase(personUuid, name)?.toDomain()

    override fun findBaseExperiencesByClient(
        client: String,
        max: Int,
    ): List<CvClientExperience> = cvRepository.findBaseExperiencesByClient(client, PageRequest.of(0, max)).map { it.toDomain() }

    override fun findBaseByPersonUuidAndLanguage(
        personUuid: UUID,
        language: CvLanguage,
    ): Cv? = cvRepository.findByPersonUuidAndLanguageAndBase(personUuid, language, true)?.toDomain()

    override fun existsByPersonUuidAndLanguage(
        personUuid: UUID,
        language: CvLanguage,
    ): Boolean = cvRepository.existsByPersonUuidAndLanguage(personUuid, language)

    override fun findAllByPersonUuidAndLanguage(
        personUuid: UUID,
        language: CvLanguage,
    ): List<Cv> = cvRepository.findAllByPersonUuidAndLanguage(personUuid, language).map { it.toDomain() }

    override fun existsByBasedOn(base: Cv): Boolean = cvRepository.existsByBasedOn(base.reference())

    override fun findAllByBasedOn(base: Cv): List<Cv> = cvRepository.findAllByBasedOn(base.reference()).map { it.toDomain() }

    override fun save(cv: Cv): Cv = cvRepository.save(cv.toEntity()).toDomain()

    override fun saveAndFlush(cv: Cv): Cv = cvRepository.saveAndFlush(cv.toEntity()).toDomain()

    override fun makeBase(internalId: Long) = cvRepository.makeBase(internalId)

    override fun deleteByCode(code: String) = cvRepository.deleteByCode(code)

    private fun Cv.reference(): CvEntity = entityManager.getReference(CvEntity::class.java, internalId)

    private fun Cv.toEntity(): CvEntity =
        toEntity(
            person = entityManager.getReference(PersonEntity::class.java, person.internalId),
            basedOn = basedOn?.reference(),
        )
}

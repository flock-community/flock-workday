package community.flock.eco.workday.application.cv.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.cv.domain.model.CvClientExperience
import community.flock.eco.workday.application.cv.domain.model.CvLanguage
import java.util.UUID

interface CvPersistencePort {
    fun findAll(pageable: Pageable): Page<Cv>

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Cv>

    fun findByCode(code: String): Cv?

    fun findByPersonUuidAndNameIgnoreCase(
        personUuid: UUID,
        name: String,
    ): Cv?

    /**
     * The assignments on base CVs whose client contains [client], ignoring case, newest
     * first and at most [max] of them.
     */
    fun findBaseExperiencesByClient(
        client: String,
        max: Int,
    ): List<CvClientExperience>

    /** The base CV of the person in [language], when one is picked. */
    fun findBaseByPersonUuidAndLanguage(
        personUuid: UUID,
        language: CvLanguage,
    ): Cv?

    fun existsByPersonUuidAndLanguage(
        personUuid: UUID,
        language: CvLanguage,
    ): Boolean

    fun findAllByPersonUuidAndLanguage(
        personUuid: UUID,
        language: CvLanguage,
    ): List<Cv>

    /** Whether there are copies of [base]. */
    fun existsByBasedOn(base: Cv): Boolean

    /** The copies of [base]. */
    fun findAllByBasedOn(base: Cv): List<Cv>

    /** Saves [cv]; a new one has internal id 0. */
    fun save(cv: Cv): Cv

    /** Saves [cv] and writes it to the database at once, ahead of what follows in the unit of work. */
    fun saveAndFlush(cv: Cv): Cv

    /** Marks the CV with [internalId] as the base, a copy of nothing; what was read before is stale after it. */
    fun makeBase(internalId: Long)

    fun deleteByCode(code: String)
}

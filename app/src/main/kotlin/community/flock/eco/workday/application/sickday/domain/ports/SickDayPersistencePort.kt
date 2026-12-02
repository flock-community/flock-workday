package community.flock.eco.workday.application.sickday.domain.ports

import community.flock.eco.workday.application.common.domain.Page
import community.flock.eco.workday.application.common.domain.Pageable
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import java.util.UUID

interface SickDayPersistencePort {
    fun findAll(pageable: Pageable): Page<SickDay>

    fun findByCode(code: String): SickDay?

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<SickDay>

    /** The sick days of the person behind the user with [userCode]. */
    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<SickDay>

    /** Saves [sickDay]; a new one has internal id 0. */
    fun save(sickDay: SickDay): SickDay

    fun deleteByCode(code: String)
}

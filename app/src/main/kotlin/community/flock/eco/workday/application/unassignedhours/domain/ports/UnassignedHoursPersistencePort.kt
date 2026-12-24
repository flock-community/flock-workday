package community.flock.eco.workday.application.unassignedhours.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHours
import java.time.LocalDate
import java.util.UUID

interface UnassignedHoursPersistencePort {
    fun findAll(pageable: Pageable): Page<UnassignedHours>

    fun findByCode(code: String): UnassignedHours?

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<UnassignedHours>

    /** The unassigned hours of the person behind the user with [userCode]. */
    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<UnassignedHours>

    /** The unassigned hours that have at least one day between [from] and [to]; they may also have days outside of it. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedHours>

    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<UnassignedHours>

    /** Saves [unassignedHours]; new ones have internal id 0. */
    fun save(unassignedHours: UnassignedHours): UnassignedHours

    fun deleteByCode(code: String)
}

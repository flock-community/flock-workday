package community.flock.eco.workday.application.laptop.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.laptop.domain.model.Laptop
import java.util.UUID

interface LaptopPersistencePort {
    fun findAll(pageable: Pageable): Page<Laptop>

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Laptop>

    /** The laptops of the person behind the user with [userCode], sorted by name. */
    fun findAllByUserCode(userCode: String): List<Laptop>

    fun findByCode(code: String): Laptop?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): Laptop?

    fun findBySerialNumberIgnoreCase(serialNumber: String): Laptop?

    /** Saves [laptop]; a new one has internal id 0. */
    fun save(laptop: Laptop): Laptop

    fun deleteByCode(code: String)
}

package community.flock.eco.workday.application.logo.domain.ports

import community.flock.eco.workday.application.logo.domain.model.Logo
import java.util.UUID

interface LogoPersistencePort {
    fun findAll(): List<Logo>

    fun findById(id: UUID): Logo?

    /** As [findById], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByIdForUpdate(id: UUID): Logo?

    fun existsById(id: UUID): Boolean

    fun findByNameIgnoreCase(name: String): Logo?

    fun save(logo: Logo): Logo

    /** Deletes the logo and takes it off the CV assignments that showed it; false when there is no such logo. */
    fun delete(id: UUID): Boolean
}

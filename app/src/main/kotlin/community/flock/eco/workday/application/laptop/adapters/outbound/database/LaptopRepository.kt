package community.flock.eco.workday.application.laptop.adapters.outbound.database

import community.flock.eco.workday.application.laptop.adapters.outbound.database.model.Laptop
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface LaptopRepository : JpaRepository<Laptop, Long> {
    fun findByCode(code: String): Laptop?

    fun findBySerialNumberIgnoreCase(serialNumber: String): Laptop?

    fun findAllByPersonId(
        personId: Long,
        pageable: Pageable,
    ): Page<Laptop>

    fun findAllByPersonIdOrderByNameAsc(personId: Long): List<Laptop>

    fun deleteByCode(code: String)
}

package community.flock.eco.workday.application.person.adapters.outbound.database

import community.flock.eco.workday.application.person.adapters.outbound.database.model.PersonPhoto
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PersonPhotoRepository : JpaRepository<PersonPhoto, Long> {
    fun findAllByPersonIdIn(personIds: Collection<Long>): List<PersonPhoto>
}

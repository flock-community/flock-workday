package community.flock.eco.workday.application.person.repository

import community.flock.eco.workday.application.person.model.PersonPhoto
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PersonPhotoRepository : JpaRepository<PersonPhoto, Long> {
    fun findAllByPersonIdIn(personIds: Collection<Long>): List<PersonPhoto>
}

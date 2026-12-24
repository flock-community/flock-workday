package community.flock.eco.workday.application.person.domain.services

import community.flock.eco.workday.application.common.domain.model.ImageContentType
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.person.domain.model.DeletePersonEvent
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonEvent
import community.flock.eco.workday.application.person.domain.model.PersonForm
import community.flock.eco.workday.application.person.domain.model.PersonName
import community.flock.eco.workday.application.person.domain.model.PersonPhoto
import community.flock.eco.workday.application.person.domain.model.PersonPhotoInvalidException
import community.flock.eco.workday.application.person.domain.model.PersonPhotoUpdate
import community.flock.eco.workday.application.person.domain.model.PhotoChange
import community.flock.eco.workday.application.person.domain.model.isBetweenIgnoreYear
import community.flock.eco.workday.application.person.domain.ports.AuditPort
import community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort
import community.flock.eco.workday.application.person.domain.ports.UserPort
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class PersonService(
    private val personRepository: PersonPersistencePort,
    private val userPort: UserPort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findAll(pageable: Pageable): Page<Person> = personRepository.findAll(pageable)

    fun findAllByActive(
        pageable: Pageable,
        active: Boolean,
    ): Page<Person> = personRepository.findAllByActive(pageable, active)

    fun findByUuid(code: UUID): Person? = personRepository.findByUuid(code)

    fun findByUserCode(userCode: String): Person? = personRepository.findByUserCode(userCode)

    fun findByPersonCodeIdIn(personCodes: List<UUID>): List<Person> = personRepository.findByUuidIn(personCodes)

    /** The persons with one of the internal [ids], in one go; an id without a person is left out. */
    fun findAllByInternalIds(ids: Collection<Long>): List<Person> = personRepository.findAllByInternalIds(ids.toSet())

    /** The names of the active persons. */
    fun findAllActiveNames(): List<PersonName> = personRepository.findAllActiveNames()

    fun findAllByFullName(
        pageable: Pageable,
        search: String,
    ): Page<Person> = personRepository.findAllByFullName(pageable, search)

    fun findAllPersonEvents(
        start: LocalDate,
        end: LocalDate,
    ): List<PersonEvent> =
        with(personRepository.findAllByActive(active = true)) {
            val birthdays =
                this
                    .filter { it.birthdate?.isBetweenIgnoreYear(start, end) ?: false }
                    .map { PersonEvent(it, PersonEvent.EventType.BIRTHDAY, it.birthdate!!) }
            val joinDays =
                this
                    .filter { it.joinDate?.isBetweenIgnoreYear(start, end) ?: false }
                    .map { PersonEvent(it, PersonEvent.EventType.JOIN_DAY, it.joinDate!!) }
            birthdays.plus(joinDays).sortedBy { it.eventDate.withYear(1970) }
        }

    fun create(form: PersonForm): Person =
        Person(
            internalId = 0,
            uuid = UUID.randomUUID(),
            firstname = form.firstname,
            lastname = form.lastname,
            email = form.email,
            position = form.position,
            number = form.number,
            birthdate = form.birthdate,
            joinDate = form.joinDate,
            active = form.active,
            lastActiveAt = if (form.active) null else Instant.now(),
            reminders = form.reminders,
            receiveEmail = form.receiveEmail,
            shoeSize = form.shoeSize,
            shirtSize = form.shirtSize,
            googleDriveId = form.googleDriveId,
            address = form.address,
            user = form.userCode?.let(userPort::findByCode),
        ).save(existing = null, photo = form.photo)

    fun update(
        code: UUID,
        form: PersonForm,
    ): Person? =
        transaction.inTransaction {
            personRepository.findByUuidForUpdate(code)?.let { it.render(form).save(existing = it, photo = form.photo) }
        }

    fun findPhoto(person: Person): PersonPhoto? = findPhotoById(person.internalId)

    /** The photo of the person with internal id [personId], if it has one. */
    fun findPhotoById(personId: Long): PersonPhoto? = personRepository.findPhoto(personId)

    /** The photos of [persons] in one go, by person id; a person without a photo is left out. */
    fun findPhotos(persons: Iterable<Person>): Map<Long, PersonPhoto> =
        personRepository.findPhotos(persons.map { it.internalId }.toSet()).associateBy { it.personId }

    /** Deletes the person, with the photo; other slices delete what goes along with a person on [DeletePersonEvent]. */
    fun deleteByUuid(uuid: UUID) {
        transaction.inTransaction {
            personRepository.findByUuidForUpdate(uuid)?.let { existing ->
                val photo = findPhoto(existing)
                applicationEventPublisher.publishEvent(DeletePersonEvent(existing))
                personRepository.deleteByUuid(uuid)
                audit.recordPhoto(old = photo, new = null)
                audit.record(old = existing, new = null)
            }
        }
    }

    private fun Person.render(form: PersonForm): Person =
        Person(
            internalId = internalId,
            uuid = uuid,
            firstname = form.firstname,
            lastname = form.lastname,
            email = form.email,
            position = form.position,
            number = form.number,
            birthdate = form.birthdate,
            joinDate = form.joinDate,
            active = form.active,
            lastActiveAt = lastActiveAt(form),
            reminders = form.reminders,
            receiveEmail = form.receiveEmail,
            shoeSize = form.shoeSize,
            shirtSize = form.shirtSize,
            googleDriveId = form.googleDriveId,
            address = form.address,
            user = form.userCode?.let(userPort::findByCode),
        )

    private fun Person.save(
        existing: Person?,
        photo: PhotoChange,
    ): Person {
        val photoUpdate = photo.checked()
        return transaction.inTransaction {
            val existingPhoto = existing?.let(::findPhoto)
            personRepository.save(this, photoUpdate).also {
                audit.record(old = existing, new = it)
                audit.recordPhoto(old = existingPhoto, new = findPhoto(it))
            }
        }
    }

    private fun PhotoChange.checked(): PersonPhotoUpdate =
        when (this) {
            PhotoChange.Keep -> PersonPhotoUpdate.Keep
            PhotoChange.Remove -> PersonPhotoUpdate.Remove
            is PhotoChange.Replace -> PersonPhotoUpdate.Replace(photoContentType(data), data)
        }

    /** The photo's content type, after checking it is a real image within [PersonPhoto.MAX_SIZE]. */
    private fun photoContentType(photo: ByteArray): String {
        if (photo.size > PersonPhoto.MAX_SIZE) {
            throw PersonPhotoInvalidException("photo may be at most ${PersonPhoto.MAX_SIZE / 1024} KB")
        }
        return ImageContentType.of(photo)
            ?: throw PersonPhotoInvalidException("photo must be a PNG, JPEG, GIF, WebP or SVG")
    }

    /**
     * Last active at is the point at which the person makes the transition from
     * active to inactive.
     */
    private fun Person.lastActiveAt(form: PersonForm): Instant? =
        when (form.active) {
            // When the person is (made) active, last active at is not relevant
            // If it is set, clear it
            true -> null
            false ->
                when (this.active) {
                    // Form is inactive, but the saved person is active, which means the
                    // person is made inactive in this request
                    true -> Instant.now()
                    // The saved person was already inactive, don't update last active at
                    // Other properties could be updated, but as long as the person stays
                    // inactive, we should keep the last active at
                    false -> this.lastActiveAt
                }
        }
}

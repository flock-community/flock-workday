package community.flock.eco.workday.application.person.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.model.AbstractIdEntity
import jakarta.persistence.Column
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import java.time.Instant
import java.time.LocalDate
import java.util.Objects
import java.util.UUID

@Entity
class Person(
    id: Long = 0,
    @Column(name = "code")
    val uuid: UUID = UUID.randomUUID(),
    val firstname: String,
    val lastname: String,
    val email: String,
    val position: String,
    val number: String?,
    val birthdate: LocalDate? = null,
    val joinDate: LocalDate? = null,
    val active: Boolean = true,
    val lastActiveAt: Instant? = null,
    val reminders: Boolean = false,
    val receiveEmail: Boolean = true,
    val shoeSize: String? = null,
    val shirtSize: String? = null,
    val googleDriveId: String? = null,
    @Embedded
    val address: Address? = null,
    /** The internal id of the person's user in the user slice, when the person has one. */
    @Column(name = "user_id")
    val userId: Long?,
) : AbstractIdEntity(id) {
    fun getFullName(): String = "$firstname $lastname"

    override fun hashCode(): Int = Objects.hashCode(uuid)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null) return false
        if (javaClass != other.javaClass) return false
        val otherPerson = other as Person
        return Objects.equals(uuid, otherPerson.uuid)
    }

    override fun toString(): String = "Person(id=$id, uuid=$uuid, firstname='$firstname', lastname='$lastname', email='$email')"
}

/**
 * Minimal person projection which is typically more than enough to work with
 */
interface PersonProjection {
    fun getUuid(): UUID

    fun getFirstname(): String

    fun getLastname(): String

    fun getEmail(): String
}

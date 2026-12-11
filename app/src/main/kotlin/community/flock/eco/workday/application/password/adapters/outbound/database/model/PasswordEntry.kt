package community.flock.eco.workday.application.password.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.model.AbstractCodeEntity
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import java.time.Instant
import java.util.UUID

/**
 * A login for a website. [password], [otp] and [notes] hold what the cipher of the
 * password slice made of them, never the secret itself. [ownerCode] is the code of the
 * user the entry belongs to. [agents] holds the keys of the agents the owner lets log in
 * with it (table password_entry_agents).
 */
@Entity
class PasswordEntry(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    val name: String,
    @Column(length = 2048)
    val url: String? = null,
    val username: String? = null,
    @Column(length = 4096)
    val password: String,
    @Column(length = 4096)
    val otp: String? = null,
    @Column(length = 32768)
    val notes: String? = null,
    val shared: Boolean = false,
    val ownerCode: String,
    val updatedAt: Instant,
    @ElementCollection(fetch = FetchType.EAGER)
    val agents: MutableSet<String> = mutableSetOf(),
) : AbstractCodeEntity(id, code) {
    override fun toString(): String = "PasswordEntry(id=$id, code=$code, name='$name')"
}

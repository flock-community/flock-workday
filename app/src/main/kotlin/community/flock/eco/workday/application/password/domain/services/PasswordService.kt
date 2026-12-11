package community.flock.eco.workday.application.password.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.password.domain.model.AgentLogin
import community.flock.eco.workday.application.password.domain.model.EncryptedValue
import community.flock.eco.workday.application.password.domain.model.OtpCode
import community.flock.eco.workday.application.password.domain.model.PasswordAccessDeniedException
import community.flock.eco.workday.application.password.domain.model.PasswordActor
import community.flock.eco.workday.application.password.domain.model.PasswordAuditAction
import community.flock.eco.workday.application.password.domain.model.PasswordAuditEvent
import community.flock.eco.workday.application.password.domain.model.PasswordEntry
import community.flock.eco.workday.application.password.domain.model.PasswordEntryForm
import community.flock.eco.workday.application.password.domain.model.PasswordInvalidInputException
import community.flock.eco.workday.application.password.domain.model.PasswordSecret
import community.flock.eco.workday.application.password.domain.model.Totp
import community.flock.eco.workday.application.password.domain.ports.PasswordAuditPort
import community.flock.eco.workday.application.password.domain.ports.PasswordCipherPort
import community.flock.eco.workday.application.password.domain.ports.PasswordPersistencePort
import community.flock.eco.workday.application.password.domain.ports.PasswordTransactionPort
import community.flock.eco.workday.application.password.domain.ports.UserPort
import java.net.URI
import java.time.Clock
import java.util.UUID

/**
 * The password manager: logins for websites, with the one-time passwords of two-factor
 * authentication. Every method takes the [PasswordActor] that asks, a person or an agent
 * acting for a user, and only gives what that actor may see: their own entries and the
 * shared ones. An entry the actor may not see does not exist for them.
 *
 * Lists and single entries never hold an opened secret; [reveal] and [otpCode] are the
 * only ways to one, and they open one entry at a time. There is no way to ask the secrets
 * of several entries at once, and there should not be one.
 *
 * Who created, changed, opened or deleted an entry goes into the audit trail, in the same
 * unit of work: a secret that could not be written down as opened is not given.
 *
 * Agents that work on their own, without a user, only get a login through [loginForAgent]:
 * the one of an entry whose owner granted that agent, for the website the agent is on.
 */
class PasswordService(
    private val passwordRepository: PasswordPersistencePort,
    private val cipher: PasswordCipherPort,
    private val audit: PasswordAuditPort,
    private val transaction: PasswordTransactionPort,
    private val userPort: UserPort,
    private val clock: Clock,
) {
    fun findAll(
        actor: PasswordActor,
        search: String?,
        pageable: Pageable,
    ): Page<PasswordEntry> = passwordRepository.findAllVisibleTo(actor.userCode, search?.trim()?.takeIf { it.isNotEmpty() }, pageable)

    fun findByCode(
        actor: PasswordActor,
        code: String,
    ): PasswordEntry? = passwordRepository.findByCode(code)?.takeIf { it.isVisibleTo(actor) }

    /** The password and the notes of the entry with [code], opened. */
    fun reveal(
        actor: PasswordActor,
        code: String,
    ): PasswordSecret? =
        findByCode(actor, code)?.let {
            PasswordSecret(
                password = cipher.decrypt(it.password, context(it.code, PASSWORD)),
                notes = it.notes?.let { notes -> cipher.decrypt(notes, context(it.code, NOTES)) },
            ).also { _ -> record(actor, it.code, PasswordAuditAction.VIEWED) }
        }

    /**
     * The one-time password of the entry with [code] that is valid right now; null when
     * there is no such entry or it has no two-factor authentication set up.
     */
    fun otpCode(
        actor: PasswordActor,
        code: String,
    ): OtpCode? =
        findByCode(actor, code)
            ?.let { entry ->
                entry.otp
                    ?.let { cipher.decrypt(it, context(entry.code, OTP)) }
                    ?.let { Totp.parse(it).codeAt(clock.instant()) }
                    ?.also { record(actor, entry.code, PasswordAuditAction.OTP_VIEWED) }
            }

    /**
     * The login the agent with key [agent] may use on the website of [url]: that of an entry
     * whose owner granted the agent, for the same host. The password is opened and, when the
     * entry has two-factor authentication set up, the one-time password that is valid now is
     * made. The audit trail notes that the agent used it, for the owner who granted it, before
     * the login is given. Null when no entry grants the agent a login for that website.
     */
    fun loginForAgent(
        agent: String,
        url: String,
    ): AgentLogin? {
        val host = hostOf(url) ?: return null
        val entry =
            passwordRepository
                .findAllGrantedTo(agent)
                .filter { it.grants(agent) && it.url != null && hostOf(it.url) == host }
                .maxByOrNull { it.updatedAt }
                ?: return null
        val login =
            AgentLogin(
                entryCode = entry.code,
                url = checkNotNull(entry.url),
                username = entry.username,
                password = cipher.decrypt(entry.password, context(entry.code, PASSWORD)),
                otp = entry.otp?.let { Totp.parse(cipher.decrypt(it, context(entry.code, OTP))).codeAt(clock.instant()) },
            )
        transaction.inTransaction {
            audit.record(
                PasswordAuditEvent(
                    entryCode = entry.code,
                    action = PasswordAuditAction.AGENT_USED,
                    userCode = entry.ownerCode,
                    at = clock.instant(),
                    agent = agent,
                ),
            )
        }
        return login
    }

    /**
     * The audit trail of the entry with [code], newest first, with the names of the users
     * in it; null when there is no such entry for the actor. Everyone who may see an entry
     * may see who used it.
     */
    fun findAudit(
        actor: PasswordActor,
        code: String,
    ): List<PasswordAuditEvent>? =
        findByCode(actor, code)?.let { entry ->
            val names = mutableMapOf<String, String?>()
            audit
                .findLatestByEntryCode(entry.code)
                .map { it.copy(userName = names.getOrPut(it.userCode) { userPort.findNameByCode(it.userCode) }) }
        }

    fun create(
        actor: PasswordActor,
        form: PasswordEntryForm,
    ): PasswordEntry =
        transaction.inTransaction {
            passwordRepository
                .save(form.internalize(actor, existing = null))
                .also { record(actor, it.code, PasswordAuditAction.CREATED) }
        }

    /**
     * Changes the entry with [code]. The owner may change everything; anyone else may
     * change a shared entry, but not take it out of the shared passwords.
     */
    fun update(
        actor: PasswordActor,
        code: String,
        form: PasswordEntryForm,
    ): PasswordEntry? =
        findByCode(actor, code)?.let { existing ->
            if (!existing.isOwnedBy(actor) && form.shared != existing.shared) {
                throw PasswordAccessDeniedException("Only the owner can stop sharing a password")
            }
            if (!existing.isOwnedBy(actor) && form.agents != null && form.agents != existing.agents) {
                throw PasswordAccessDeniedException("Only the owner can choose the agents that may use a password")
            }
            transaction.inTransaction {
                passwordRepository
                    .save(form.internalize(actor, existing))
                    .also { record(actor, it.code, PasswordAuditAction.UPDATED) }
            }
        }

    /**
     * Deletes the entry with [code]: the owner may, and an admin may delete a shared
     * entry of someone else. False when there is no such entry for the actor.
     */
    fun deleteByCode(
        actor: PasswordActor,
        code: String,
    ): Boolean {
        val existing = findByCode(actor, code) ?: return false
        if (!existing.isOwnedBy(actor) && !actor.admin) {
            throw PasswordAccessDeniedException("Only the owner or an admin can delete a shared password")
        }
        transaction.inTransaction {
            passwordRepository.deleteByCode(existing.code)
            record(actor, existing.code, PasswordAuditAction.DELETED)
        }
        return true
    }

    private fun record(
        actor: PasswordActor,
        code: String,
        action: PasswordAuditAction,
    ) = audit.record(PasswordAuditEvent(entryCode = code, action = action, userCode = actor.userCode, at = clock.instant()))

    private fun PasswordEntryForm.internalize(
        actor: PasswordActor,
        existing: PasswordEntry?,
    ): PasswordEntry {
        val code = existing?.code ?: UUID.randomUUID().toString()
        val name = name.trim()
        val url = url?.trim()?.takeIf { it.isNotEmpty() }
        val username = username?.trim()?.takeIf { it.isNotEmpty() }
        val notes = notes?.takeIf { it.isNotBlank() }
        if (name.isEmpty()) throw PasswordInvalidInputException("name is required")
        if (name.length > MAX_TEXT_LENGTH) throw PasswordInvalidInputException("name may be at most $MAX_TEXT_LENGTH characters")
        if (url != null && url.length > MAX_URL_LENGTH) throw PasswordInvalidInputException("url may be at most $MAX_URL_LENGTH characters")
        if (username != null && username.length > MAX_TEXT_LENGTH) {
            throw PasswordInvalidInputException("username may be at most $MAX_TEXT_LENGTH characters")
        }
        if (password.isEmpty()) throw PasswordInvalidInputException("password is required")
        if (password.length >
            MAX_SECRET_LENGTH
        ) {
            throw PasswordInvalidInputException("password may be at most $MAX_SECRET_LENGTH characters")
        }
        if (notes != null &&
            notes.length > MAX_NOTES_LENGTH
        ) {
            throw PasswordInvalidInputException("notes may be at most $MAX_NOTES_LENGTH characters")
        }
        val agents = agents?.map { it.trim() }?.toSet() ?: existing?.agents.orEmpty()
        if (agents.size > MAX_AGENTS) throw PasswordInvalidInputException("at most $MAX_AGENTS agents may use a password")
        agents.find { !AGENT_KEY.matches(it) }?.let { throw PasswordInvalidInputException("$it is not the key of an agent") }
        if (agents.isNotEmpty() && url == null) throw PasswordInvalidInputException("an agent can only use a password that has a website")
        return PasswordEntry(
            internalId = existing?.internalId ?: 0,
            code = code,
            name = name,
            url = url,
            username = username,
            password = cipher.encrypt(password, context(code, PASSWORD)),
            otp = otpFor(code, existing),
            notes = notes?.let { cipher.encrypt(it, context(code, NOTES)) },
            shared = shared,
            ownerCode = existing?.ownerCode ?: actor.userCode,
            updatedAt = clock.instant(),
            agents = agents,
        )
    }

    /** A new key replaces the one-time passwords, [PasswordEntryForm.removeOtp] takes them off, otherwise they stay as they are. */
    private fun PasswordEntryForm.otpFor(
        code: String,
        existing: PasswordEntry?,
    ): EncryptedValue? {
        val key = otp?.takeIf { it.isNotBlank() }
        return when {
            removeOtp -> null
            key != null -> cipher.encrypt(Totp.parse(key).toUri(), context(code, OTP))
            else -> existing?.otp
        }
    }

    private fun context(
        code: String,
        field: String,
    ) = "$code:$field"

    /** The host of a website, also when it was written without https://, in lower case and without www. */
    private fun hostOf(url: String): String? =
        runCatching { URI(if (url.contains("://")) url.trim() else "https://${url.trim()}").host }
            .getOrNull()
            ?.lowercase()
            ?.removePrefix("www.")
            ?.takeIf { it.isNotEmpty() }

    companion object {
        private const val PASSWORD = "password"
        private const val OTP = "otp"
        private const val NOTES = "notes"
        private const val MAX_TEXT_LENGTH = 255
        private const val MAX_URL_LENGTH = 2048
        private const val MAX_SECRET_LENGTH = 1024
        private const val MAX_NOTES_LENGTH = 10_000
        private const val MAX_AGENTS = 20
        private val AGENT_KEY = Regex("^[a-z0-9][a-z0-9-]{0,63}$")
    }
}

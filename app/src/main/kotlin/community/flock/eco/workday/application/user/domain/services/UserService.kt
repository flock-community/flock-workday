package community.flock.eco.workday.application.user.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserCreateEvent
import community.flock.eco.workday.application.user.domain.model.UserForm
import community.flock.eco.workday.application.user.domain.model.UserUpdateEvent
import community.flock.eco.workday.application.user.domain.ports.AuditPort
import community.flock.eco.workday.application.user.domain.ports.UserGroupPersistencePort
import community.flock.eco.workday.application.user.domain.ports.UserPersistencePort

class UserService(
    private val userRepository: UserPersistencePort,
    private val userGroupRepository: UserGroupPersistencePort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findAll(): List<User> = userRepository.findAll()

    fun findAllByCodeIn(codes: Set<String>): List<User> = userRepository.findAllByCodeIn(codes)

    /** The users with one of the internal [ids], in one go; an id without a user is left out. */
    fun findAllByInternalIds(ids: Collection<Long>): List<User> = userRepository.findAllByInternalIds(ids.toSet())

    fun findByCode(code: String): User? = userRepository.findByCode(code)

    fun create(form: UserForm): User =
        transaction
            .inTransaction { userRepository.create(form).also { audit.record(old = null, new = it) } }
            .also { applicationEventPublisher.publishEvent(UserCreateEvent(it)) }

    fun read(code: String): User? = userRepository.findByCode(code)

    fun update(
        code: String,
        form: UserForm,
    ): User? =
        transaction
            .inTransaction {
                userRepository.findByCodeForUpdate(code)?.let { existing ->
                    userRepository.updateIfExists(code, form).also { audit.record(old = existing, new = it) }
                }
            }?.also { applicationEventPublisher.publishEvent(UserUpdateEvent(it)) }

    /** Deletes the user with its accounts, and takes it out of its groups; null when there is no user with [code]. */
    fun delete(code: String): Unit? =
        transaction.inTransaction {
            userRepository.findByCodeForUpdate(code)?.let { existing ->
                val groups = userGroupRepository.findAllByUserCodeForUpdate(code)
                userRepository.deleteByCode(code)
                groups.forEach { audit.recordGroup(old = it, new = userGroupRepository.findByCode(it.code)) }
                existing.accounts.forEach { audit.recordAccount(old = it, new = null) }
                audit.record(old = existing, new = null)
            }
        }

    fun searchByNameOrEmail(
        name: String,
        email: String,
        pageable: Pageable,
    ): Page<User> = userRepository.findAllByNameOrEmail(name, email, pageable)

    fun findByEmail(email: String): User? = userRepository.findByEmail(email)
}

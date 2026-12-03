package community.flock.eco.workday.application.user.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserCreateEvent
import community.flock.eco.workday.application.user.domain.model.UserForm
import community.flock.eco.workday.application.user.domain.model.UserUpdateEvent
import community.flock.eco.workday.application.user.domain.ports.UserPersistencePort

class UserService(
    private val userRepository: UserPersistencePort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
) {
    fun findAll(): List<User> = userRepository.findAll()

    fun findAllByCodeIn(codes: Set<String>): List<User> = userRepository.findAllByCodeIn(codes)

    /** The users with one of the internal [ids], in one go; an id without a user is left out. */
    fun findAllByInternalIds(ids: Collection<Long>): List<User> = userRepository.findAllByInternalIds(ids.toSet())

    fun findByCode(code: String): User? = userRepository.findByCode(code)

    fun create(form: UserForm): User =
        userRepository
            .create(form)
            .also { applicationEventPublisher.publishEvent(UserCreateEvent(it)) }

    fun read(code: String): User? = userRepository.findByCode(code)

    fun update(
        code: String,
        form: UserForm,
    ): User? =
        userRepository
            .updateIfExists(code, form)
            ?.also { applicationEventPublisher.publishEvent(UserUpdateEvent(it)) }

    fun delete(code: String) = read(code)?.run { userRepository.deleteByCode(code) }

    fun searchByNameOrEmail(
        name: String,
        email: String,
        pageable: Pageable,
    ): Page<User> = userRepository.findAllByNameOrEmail(name, email, pageable)

    fun findByEmail(email: String): User? = userRepository.findByEmail(email)
}

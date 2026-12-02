package community.flock.eco.workday.config

import community.flock.eco.workday.application.config.ApplicationEventPublisherConfiguration
import community.flock.eco.workday.application.user.adapters.inbound.controllers.UserControllerAdvice
import community.flock.eco.workday.application.user.adapters.inbound.security.UserKeyTokenFilter
import community.flock.eco.workday.application.user.adapters.inbound.security.UserLoginConfigurer
import community.flock.eco.workday.application.user.adapters.outbound.authority.ReflectionAuthorityAdapter
import community.flock.eco.workday.application.user.adapters.outbound.database.UserAccountPersistenceAdapter
import community.flock.eco.workday.application.user.adapters.outbound.database.UserGroupPersistenceAdapter
import community.flock.eco.workday.application.user.adapters.outbound.database.UserPersistenceAdapter
import community.flock.eco.workday.application.user.adapters.outbound.database.UserRepository
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User
import community.flock.eco.workday.application.user.adapters.outbound.security.PasswordEncoderHashAdapter
import community.flock.eco.workday.application.user.config.UserConfiguration
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

/**
 * A context holding only the user slice, for tests that do not need the whole application.
 */
@Configuration
@EnableJpaRepositories(basePackageClasses = [UserRepository::class])
@EntityScan(basePackageClasses = [User::class])
@Import(
    UserConfiguration::class,
    ApplicationEventPublisherConfiguration::class,
    UserControllerAdvice::class,
    UserPersistenceAdapter::class,
    UserAccountPersistenceAdapter::class,
    UserGroupPersistenceAdapter::class,
    PasswordEncoderHashAdapter::class,
    ReflectionAuthorityAdapter::class,
    UserLoginConfigurer::class,
    UserKeyTokenFilter::class,
)
class UserTestConfig

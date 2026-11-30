package community.flock.eco.workday.config

import community.flock.eco.workday.application.user.User
import community.flock.eco.workday.application.user.UserAccountService
import community.flock.eco.workday.application.user.UserAuthorityService
import community.flock.eco.workday.application.user.UserConfiguration
import community.flock.eco.workday.application.user.UserControllerAdvice
import community.flock.eco.workday.application.user.UserGroupService
import community.flock.eco.workday.application.user.UserKeyTokenFilter
import community.flock.eco.workday.application.user.UserRepository
import community.flock.eco.workday.application.user.UserSecurityService
import community.flock.eco.workday.application.user.UserService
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
    UserControllerAdvice::class,
    UserGroupService::class,
    UserService::class,
    UserAccountService::class,
    UserAuthorityService::class,
    UserSecurityService::class,
    UserKeyTokenFilter::class,
)
class UserTestConfig

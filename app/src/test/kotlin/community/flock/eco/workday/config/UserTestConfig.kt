package community.flock.eco.workday.config

import community.flock.eco.workday.application.user.config.UserConfiguration
import community.flock.eco.workday.application.user.controller.UserControllerAdvice
import community.flock.eco.workday.application.user.filter.UserKeyTokenFilter
import community.flock.eco.workday.application.user.model.User
import community.flock.eco.workday.application.user.repository.UserRepository
import community.flock.eco.workday.application.user.service.UserAccountService
import community.flock.eco.workday.application.user.service.UserAuthorityService
import community.flock.eco.workday.application.user.service.UserGroupService
import community.flock.eco.workday.application.user.service.UserSecurityService
import community.flock.eco.workday.application.user.service.UserService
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

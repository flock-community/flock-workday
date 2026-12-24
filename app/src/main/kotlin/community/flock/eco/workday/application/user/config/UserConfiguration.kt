package community.flock.eco.workday.application.user.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.user.adapters.outbound.audit.UserAuditAdapter
import community.flock.eco.workday.application.user.adapters.outbound.authority.ReflectionAuthorityAdapter
import community.flock.eco.workday.application.user.adapters.outbound.database.UserAccountPersistenceAdapter
import community.flock.eco.workday.application.user.adapters.outbound.database.UserGroupPersistenceAdapter
import community.flock.eco.workday.application.user.adapters.outbound.database.UserPersistenceAdapter
import community.flock.eco.workday.application.user.adapters.outbound.security.PasswordEncoderHashAdapter
import community.flock.eco.workday.application.user.domain.services.UserAccountService
import community.flock.eco.workday.application.user.domain.services.UserAuthorityService
import community.flock.eco.workday.application.user.domain.services.UserGroupService
import community.flock.eco.workday.application.user.domain.services.UserLoginService
import community.flock.eco.workday.application.user.domain.services.UserService
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

/**
 * Creates the domain services of the user slice, and the password encoder that both the slice and
 * the form login of the security configuration use.
 */
@Configuration
@EnableConfigurationProperties(UserProperties::class)
class UserConfiguration {
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun userService(
        userPersistenceAdapter: UserPersistenceAdapter,
        userGroupPersistenceAdapter: UserGroupPersistenceAdapter,
        applicationEventPublisher: ApplicationEventPublisherPort,
        userAuditAdapter: UserAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = UserService(
        userRepository = userPersistenceAdapter,
        userGroupRepository = userGroupPersistenceAdapter,
        applicationEventPublisher = applicationEventPublisher,
        audit = userAuditAdapter,
        transaction = transactionAdapter,
    )

    @Bean
    fun userAccountService(
        userPersistenceAdapter: UserPersistenceAdapter,
        userAccountPersistenceAdapter: UserAccountPersistenceAdapter,
        passwordEncoderHashAdapter: PasswordEncoderHashAdapter,
        applicationEventPublisher: ApplicationEventPublisherPort,
        userAuditAdapter: UserAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = UserAccountService(
        userRepository = userPersistenceAdapter,
        userAccountRepository = userAccountPersistenceAdapter,
        passwordHashPort = passwordEncoderHashAdapter,
        applicationEventPublisher = applicationEventPublisher,
        audit = userAuditAdapter,
        transaction = transactionAdapter,
    )

    @Bean
    fun userGroupService(
        userGroupPersistenceAdapter: UserGroupPersistenceAdapter,
        userAuditAdapter: UserAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = UserGroupService(
        userGroupRepository = userGroupPersistenceAdapter,
        audit = userAuditAdapter,
        transaction = transactionAdapter,
    )

    @Bean
    fun userLoginService(
        userPersistenceAdapter: UserPersistenceAdapter,
        userAuditAdapter: UserAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = UserLoginService(
        userRepository = userPersistenceAdapter,
        audit = userAuditAdapter,
        transaction = transactionAdapter,
    )

    @Bean
    fun userAuthorityService(reflectionAuthorityAdapter: ReflectionAuthorityAdapter) = UserAuthorityService(reflectionAuthorityAdapter)
}

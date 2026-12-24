package community.flock.eco.workday.config

import community.flock.eco.workday.application.audit.adapters.outbound.database.AuditLinePersistenceAdapter
import community.flock.eco.workday.application.audit.adapters.outbound.database.AuditLogRepository
import community.flock.eco.workday.application.audit.adapters.outbound.database.model.AuditLog
import community.flock.eco.workday.application.audit.adapters.outbound.json.AuditContentAdapter
import community.flock.eco.workday.application.audit.adapters.outbound.request.CurrentRequestAdapter
import community.flock.eco.workday.application.audit.adapters.outbound.user.AuditUserAdapter
import community.flock.eco.workday.application.audit.config.AuditConfiguration
import community.flock.eco.workday.application.common.adapters.outbound.database.TransactionAdapter
import community.flock.eco.workday.application.config.ApplicationEventPublisherConfiguration
import community.flock.eco.workday.application.user.adapters.inbound.controllers.UserControllerAdvice
import community.flock.eco.workday.application.user.adapters.inbound.security.ApiLoginFilter
import community.flock.eco.workday.application.user.adapters.inbound.security.UserKeyTokenFilter
import community.flock.eco.workday.application.user.adapters.inbound.security.UserLoginConfigurer
import community.flock.eco.workday.application.user.adapters.inbound.security.UserLoginListener
import community.flock.eco.workday.application.user.adapters.outbound.audit.UserAuditAdapter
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
 * A context holding only the user slice, and the audit slice it reports its changes to, for tests that do not need the whole application.
 */
@Configuration
@EnableJpaRepositories(basePackageClasses = [UserRepository::class, AuditLogRepository::class])
@EntityScan(basePackageClasses = [User::class, AuditLog::class])
@Import(
    UserConfiguration::class,
    ApplicationEventPublisherConfiguration::class,
    TransactionAdapter::class,
    AuditConfiguration::class,
    AuditLinePersistenceAdapter::class,
    AuditContentAdapter::class,
    CurrentRequestAdapter::class,
    AuditUserAdapter::class,
    UserAuditAdapter::class,
    UserControllerAdvice::class,
    UserPersistenceAdapter::class,
    UserAccountPersistenceAdapter::class,
    UserGroupPersistenceAdapter::class,
    PasswordEncoderHashAdapter::class,
    ReflectionAuthorityAdapter::class,
    UserLoginConfigurer::class,
    UserKeyTokenFilter::class,
    ApiLoginFilter::class,
    UserLoginListener::class,
)
class UserTestConfig

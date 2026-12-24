package community.flock.eco.workday.application.audit.config

import community.flock.eco.workday.application.audit.adapters.outbound.database.AuditLinePersistenceAdapter
import community.flock.eco.workday.application.audit.adapters.outbound.json.AuditContentAdapter
import community.flock.eco.workday.application.audit.adapters.outbound.request.CurrentRequestAdapter
import community.flock.eco.workday.application.audit.adapters.outbound.user.AuditUserAdapter
import community.flock.eco.workday.application.audit.domain.services.AuditService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AuditConfiguration {
    @Bean
    fun auditService(
        auditLinePersistenceAdapter: AuditLinePersistenceAdapter,
        auditContentAdapter: AuditContentAdapter,
        currentRequestAdapter: CurrentRequestAdapter,
        auditUserAdapter: AuditUserAdapter,
    ) = AuditService(
        auditLineRepository = auditLinePersistenceAdapter,
        contentPort = auditContentAdapter,
        currentRequest = currentRequestAdapter,
        userPort = auditUserAdapter,
    )
}

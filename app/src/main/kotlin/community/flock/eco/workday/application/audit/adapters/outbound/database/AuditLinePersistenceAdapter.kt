package community.flock.eco.workday.application.audit.adapters.outbound.database

import community.flock.eco.workday.application.audit.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.audit.domain.model.AuditAction
import community.flock.eco.workday.application.audit.domain.model.AuditLine
import community.flock.eco.workday.application.audit.domain.model.AuditRoute
import community.flock.eco.workday.application.audit.domain.ports.AuditLinePersistencePort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

/** Mandatory: a line outside the transaction of the change could be stored without it, or the other way round. */
@Component
class AuditLinePersistenceAdapter(
    private val auditLogRepository: AuditLogRepository,
) : AuditLinePersistencePort {
    @Transactional(propagation = Propagation.MANDATORY)
    override fun add(line: AuditLine) {
        auditLogRepository.save(line.toEntity())
    }

    override fun existsLogin(
        actorCode: String,
        route: AuditRoute,
        clientId: String?,
        since: Instant,
    ): Boolean =
        auditLogRepository.existsByActorCodeAndActionAndRouteAndClientIdAndOccurredAtGreaterThanEqual(
            actorCode = actorCode,
            action = AuditAction.LOGGED_IN.name,
            route = route.name,
            clientId = clientId,
            occurredAt = since,
        )
}

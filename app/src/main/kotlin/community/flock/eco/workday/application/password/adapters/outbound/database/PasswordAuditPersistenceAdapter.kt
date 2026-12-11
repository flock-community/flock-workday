package community.flock.eco.workday.application.password.adapters.outbound.database

import community.flock.eco.workday.application.password.adapters.outbound.database.model.PasswordAudit
import community.flock.eco.workday.application.password.domain.model.PasswordAuditAction
import community.flock.eco.workday.application.password.domain.model.PasswordAuditEvent
import community.flock.eco.workday.application.password.domain.ports.PasswordAuditPort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional
class PasswordAuditPersistenceAdapter(
    private val passwordAuditRepository: PasswordAuditRepository,
) : PasswordAuditPort {
    override fun record(event: PasswordAuditEvent) {
        passwordAuditRepository.save(
            PasswordAudit(
                entryCode = event.entryCode,
                action = event.action.name,
                userCode = event.userCode,
                occurredAt = event.at,
                agent = event.agent,
            ),
        )
    }

    override fun findLatestByEntryCode(entryCode: String): List<PasswordAuditEvent> =
        passwordAuditRepository
            .findTop200ByEntryCodeOrderByOccurredAtDescIdDesc(entryCode)
            .map {
                PasswordAuditEvent(
                    entryCode = it.entryCode,
                    action = PasswordAuditAction.valueOf(it.action),
                    userCode = it.userCode,
                    at = it.occurredAt,
                    agent = it.agent,
                )
            }
}

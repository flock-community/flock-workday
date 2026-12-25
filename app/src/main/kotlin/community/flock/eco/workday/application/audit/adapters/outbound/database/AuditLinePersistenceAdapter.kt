package community.flock.eco.workday.application.audit.adapters.outbound.database

import community.flock.eco.workday.application.audit.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.audit.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.audit.adapters.outbound.database.model.AuditLog
import community.flock.eco.workday.application.audit.domain.model.AuditAction
import community.flock.eco.workday.application.audit.domain.model.AuditActor
import community.flock.eco.workday.application.audit.domain.model.AuditFilter
import community.flock.eco.workday.application.audit.domain.model.AuditLine
import community.flock.eco.workday.application.audit.domain.model.AuditRoute
import community.flock.eco.workday.application.audit.domain.ports.AuditLinePersistencePort
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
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

    override fun findAll(
        filter: AuditFilter,
        from: Instant?,
        until: Instant?,
        pageable: Pageable,
    ): Page<Pair<Long, AuditLine>> =
        auditLogRepository
            .findAll(
                filter.toSpecification(from, until),
                PageRequest.of(pageable.page, pageable.size, Sort.by(Sort.Direction.DESC, "occurredAt", "id")),
            ).toDomainPage { id to toDomain() }

    override fun findById(id: Long): AuditLine? = auditLogRepository.findById(id).toNullable()?.toDomain()

    override fun findAllActors(): List<AuditActor> = auditLogRepository.findAllActors().map { AuditActor(code = it.code, name = it.name) }

    private fun AuditFilter.toSpecification(
        from: Instant?,
        until: Instant?,
    ) = Specification<AuditLog> { line, _, builder ->
        val type = line.get<String>("itemType")
        val occurredAt = line.get<Instant>("occurredAt")
        val conditions =
            listOfNotNull(
                userCode?.let { builder.equal(line.get<String>("actorCode"), it) },
                itemType?.let { builder.or(builder.equal(type, it), builder.equal(builder.substring(type, 1, it.length + 1), "${it}_")) },
                itemId?.let { builder.equal(line.get<String>("itemId"), it) },
                personUuid?.let { builder.equal(line.get<String>("personUuid"), it.toString()) },
                action?.let { builder.equal(line.get<String>("action"), it.name) },
                route?.let { builder.equal(line.get<String>("route"), it.name) },
                from?.let { builder.greaterThanOrEqualTo(occurredAt, it) },
                until?.let { builder.lessThan(occurredAt, it) },
            )
        builder.and(*conditions.toTypedArray())
    }
}

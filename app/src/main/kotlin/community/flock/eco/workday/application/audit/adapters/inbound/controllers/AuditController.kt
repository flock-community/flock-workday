package community.flock.eco.workday.application.audit.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.GetAuditAll
import community.flock.eco.workday.api.endpoint.GetAuditById
import community.flock.eco.workday.api.endpoint.GetAuditUsers
import community.flock.eco.workday.api.model.Error
import community.flock.eco.workday.application.audit.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.audit.adapters.inbound.mappers.produceDetails
import community.flock.eco.workday.application.audit.domain.model.AuditAction
import community.flock.eco.workday.application.audit.domain.model.AuditFilter
import community.flock.eco.workday.application.audit.domain.model.AuditRoute
import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.common.domain.model.Pageable
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.util.UUID

/** The audit trail over HTTP. It can only be read. */
@RestController
class AuditController(
    private val auditService: AuditService,
) : GetAuditAll.Handler,
    GetAuditUsers.Handler,
    GetAuditById.Handler {
    @PreAuthorize("hasAuthority('AuditAuthority.READ')")
    override suspend fun getAuditAll(request: GetAuditAll.Request): GetAuditAll.Response<*> =
        try {
            val page = auditService.findAll(request.queries.toFilter(), request.queries.toPageable())
            GetAuditAll.Response200(
                body = page.content.map { it.produce() },
                xTotal = page.totalElements.toInt(),
            )
        } catch (e: InvalidQueryException) {
            GetAuditAll.Response400(Error(e.message))
        }

    @PreAuthorize("hasAuthority('AuditAuthority.READ')")
    override suspend fun getAuditUsers(request: GetAuditUsers.Request): GetAuditUsers.Response<*> =
        GetAuditUsers.Response200(auditService.findAllActors().map { it.produce() })

    @PreAuthorize("hasAuthority('AuditAuthority.READ')")
    override suspend fun getAuditById(request: GetAuditById.Request): GetAuditById.Response<*> =
        auditService
            .findById(request.path.id)
            ?.let { GetAuditById.Response200(it.produceDetails()) }
            ?: GetAuditById.Response404(Error("Audit line not found"))

    private fun GetAuditAll.Queries.toFilter() =
        AuditFilter(
            userCode = userCode,
            itemType = itemType,
            itemId = itemId,
            personUuid = personId.parse("personId", "a UUID", UUID::fromString),
            from = from.parse("from", "a date such as 2026-12-31", LocalDate::parse),
            to = to.parse("to", "a date such as 2026-12-31", LocalDate::parse),
            action = action.parse("action", "one of ${AuditAction.entries.joinToString()}", AuditAction::valueOf),
            route = route.parse("route", "one of ${AuditRoute.entries.joinToString()}", AuditRoute::valueOf),
        )

    // Newest first, always. Every line holds a full item, so a page is not without a limit
    private fun GetAuditAll.Queries.toPageable() =
        Pageable(page = (page ?: 0).coerceAtLeast(0), size = (size ?: 20).coerceIn(1, 100), sort = null)

    private fun <T> String?.parse(
        name: String,
        expected: String,
        parser: (String) -> T,
    ): T? =
        this?.let { value ->
            runCatching { parser(value) }.getOrElse { throw InvalidQueryException("$name must be $expected") }
        }

    private class InvalidQueryException(
        override val message: String,
    ) : RuntimeException(message)
}

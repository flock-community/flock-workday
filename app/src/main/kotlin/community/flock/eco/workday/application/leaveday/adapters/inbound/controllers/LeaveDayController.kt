package community.flock.eco.workday.application.leaveday.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteLeaveDay
import community.flock.eco.workday.api.endpoint.GetLeaveDayAll
import community.flock.eco.workday.api.endpoint.GetLeaveDayByCode
import community.flock.eco.workday.api.endpoint.PostLeaveDay
import community.flock.eco.workday.api.endpoint.PutLeaveDay
import community.flock.eco.workday.application.common.adapters.inbound.controllers.applyAllowedToUpdate
import community.flock.eco.workday.application.common.adapters.inbound.controllers.isAssociatedWith
import community.flock.eco.workday.application.common.domain.model.Direction
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.model.Sort
import community.flock.eco.workday.application.leaveday.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.leaveday.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.leaveday.authority.LeaveDayAuthority
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayForm
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatus.FORBIDDEN
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@RestController
class LeaveDayController(
    private val service: LeaveDayService,
    private val personService: PersonService,
) : GetLeaveDayAll.Handler,
    GetLeaveDayByCode.Handler,
    PostLeaveDay.Handler,
    PutLeaveDay.Handler,
    DeleteLeaveDay.Handler {
    private fun authentication(): Authentication =
        SecurityContextHolder.getContext().authentication
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

    @PreAuthorize("hasAuthority('LeaveDayAuthority.READ')")
    override suspend fun getLeaveDayAll(request: GetLeaveDayAll.Request): GetLeaveDayAll.Response<*> {
        val auth = authentication()
        val pageable = request.queries.toPageable()
        val personId =
            request.queries.personId?.let(UUID::fromString)
                ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "personId is required")
        val page =
            when {
                auth.isAdmin() -> service.findAllByPersonUuid(personId, pageable)
                else -> service.findAllByPersonUserCode(auth.name, pageable)
            }
        return GetLeaveDayAll.Response200(
            body = page.content.map { it.produce() },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('LeaveDayAuthority.READ')")
    override suspend fun getLeaveDayByCode(request: GetLeaveDayByCode.Request): GetLeaveDayByCode.Response<*> {
        val leaveDay =
            service
                .findByCode(request.path.code)
                ?.applyAuthentication(authentication())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "LeaveDay not found")
        return GetLeaveDayByCode.Response200(leaveDay.produce())
    }

    @PreAuthorize("hasAuthority('LeaveDayAuthority.WRITE')")
    override suspend fun postLeaveDay(request: PostLeaveDay.Request): PostLeaveDay.Response<*> {
        val auth = authentication()
        val form = request.body.consume().setPersonCode(auth)
        val created = service.create(form)
        return PostLeaveDay.Response200(created.produce())
    }

    @PreAuthorize("hasAuthority('LeaveDayAuthority.WRITE')")
    override suspend fun putLeaveDay(request: PutLeaveDay.Request): PutLeaveDay.Response<*> {
        val auth = authentication()
        val code = request.path.code
        val form = request.body.consume()
        val existing =
            service
                .findByCode(code)
                ?.applyAuthentication(auth)
                ?.applyAllowedToUpdate(form.status, auth.isAdmin())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "LeaveDay not found")
        val updated =
            service.update(
                code = code,
                form = form,
                isUpdatedByOwner = auth.isOwnerOf(existing),
            )
        return PutLeaveDay.Response200(updated.produce())
    }

    @PreAuthorize("hasAuthority('LeaveDayAuthority.WRITE')")
    override suspend fun deleteLeaveDay(request: DeleteLeaveDay.Request): DeleteLeaveDay.Response<*> {
        val auth = authentication()
        service
            .findByCode(request.path.code)
            ?.applyAuthentication(auth)
            ?.run { service.deleteByCode(this.code) }
        return DeleteLeaveDay.Response204
    }

    private fun LeaveDayForm.setPersonCode(authentication: Authentication): LeaveDayForm {
        if (authentication.isAdmin()) {
            return this
        }
        return personService
            .findByUserCode(authentication.name)
            ?.let { this.copy(personId = it.uuid) }
            ?: throw ResponseStatusException(FORBIDDEN, "User is not linked to person")
    }

    private fun GetLeaveDayAll.Queries.toPageable(): Pageable {
        // The React LeaveDayList always requests `from,desc` ordering and
        // relies on it to surface newly-submitted entries on page 1. Hardcode
        // the same sort here so the wire behavior matches the pre-migration
        // controller, which auto-resolved Spring's Pageable from the URL.
        val sort = listOf(Sort("from", Direction.DESC), Sort("id", Direction.ASC))
        return Pageable(page ?: 0, size ?: 20, sort)
    }

    private fun LeaveDay.applyAuthentication(authentication: Authentication) =
        apply {
            if (!(authentication.isAdmin() || authentication.isOwnerOf(this))) {
                throw ResponseStatusException(FORBIDDEN, "User has no access to object")
            }
        }

    private fun Authentication.isAdmin(): Boolean =
        this.authorities
            .map { it.authority }
            .contains(LeaveDayAuthority.ADMIN.toName())

    private fun Authentication.isOwnerOf(leaveDay: LeaveDay) = isAssociatedWith(leaveDay.person.userCode)
}

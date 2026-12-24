package community.flock.eco.workday.application.unassignedhours.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteUnassignedHours
import community.flock.eco.workday.api.endpoint.GetUnassignedHoursAll
import community.flock.eco.workday.api.endpoint.GetUnassignedHoursByCode
import community.flock.eco.workday.api.endpoint.PostUnassignedHours
import community.flock.eco.workday.api.endpoint.PutUnassignedHours
import community.flock.eco.workday.application.common.adapters.inbound.controllers.isAssociatedWith
import community.flock.eco.workday.application.common.domain.model.Direction
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.model.Sort
import community.flock.eco.workday.application.unassignedhours.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.unassignedhours.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.unassignedhours.authority.UnassignedHoursAuthority
import community.flock.eco.workday.application.unassignedhours.domain.services.UnassignedHoursService
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

/** Admins register the unassigned hours of everyone; everybody else only sees their own. */
@RestController
class UnassignedHoursController(
    private val service: UnassignedHoursService,
) : GetUnassignedHoursAll.Handler,
    GetUnassignedHoursByCode.Handler,
    PostUnassignedHours.Handler,
    PutUnassignedHours.Handler,
    DeleteUnassignedHours.Handler {
    @PreAuthorize("hasAnyAuthority('UnassignedHoursAuthority.READ', 'UnassignedHoursAuthority.ADMIN')")
    override suspend fun getUnassignedHoursAll(request: GetUnassignedHoursAll.Request): GetUnassignedHoursAll.Response<*> {
        val auth = authentication()
        val pageable = request.queries.toPageable()
        val personId = request.queries.personId?.let(UUID::fromString)
        val page =
            when {
                !auth.isAdmin() -> service.findAllByPersonUserCode(auth.name, pageable)
                personId != null -> service.findAllByPersonUuid(personId, pageable)
                else -> service.findAll(pageable)
            }
        return GetUnassignedHoursAll.Response200(
            body = page.content.map { it.produce() },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAnyAuthority('UnassignedHoursAuthority.READ', 'UnassignedHoursAuthority.ADMIN')")
    override suspend fun getUnassignedHoursByCode(request: GetUnassignedHoursByCode.Request): GetUnassignedHoursByCode.Response<*> {
        val auth = authentication()
        val unassignedHours = service.findByCode(request.path.code) ?: throw notFound()
        if (!auth.isAdmin() && !auth.isAssociatedWith(unassignedHours.person.userCode)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "User has no access to object")
        }
        return GetUnassignedHoursByCode.Response200(unassignedHours.produce())
    }

    @PreAuthorize("hasAuthority('UnassignedHoursAuthority.ADMIN')")
    override suspend fun postUnassignedHours(request: PostUnassignedHours.Request): PostUnassignedHours.Response<*> =
        PostUnassignedHours.Response200(service.create(request.body.consume()).produce())

    @PreAuthorize("hasAuthority('UnassignedHoursAuthority.ADMIN')")
    override suspend fun putUnassignedHours(request: PutUnassignedHours.Request): PutUnassignedHours.Response<*> {
        val updated = service.update(request.path.code, request.body.consume()) ?: throw notFound()
        return PutUnassignedHours.Response200(updated.produce())
    }

    @PreAuthorize("hasAuthority('UnassignedHoursAuthority.ADMIN')")
    override suspend fun deleteUnassignedHours(request: DeleteUnassignedHours.Request): DeleteUnassignedHours.Response<*> {
        service.deleteByCode(request.path.code)
        return DeleteUnassignedHours.Response204
    }

    private fun authentication(): Authentication =
        SecurityContextHolder.getContext().authentication
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

    private fun notFound() = ResponseStatusException(HttpStatus.NOT_FOUND, "Unassigned hours not found")

    // Always the latest first, like the other lists of days
    private fun GetUnassignedHoursAll.Queries.toPageable() =
        Pageable(page ?: 0, size ?: 20, listOf(Sort("from", Direction.DESC), Sort("id", Direction.ASC)))

    private fun Authentication.isAdmin(): Boolean = authorities.any { it.authority == UnassignedHoursAuthority.ADMIN.toName() }
}

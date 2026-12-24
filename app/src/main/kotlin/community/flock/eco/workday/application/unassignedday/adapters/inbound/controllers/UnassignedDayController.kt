package community.flock.eco.workday.application.unassignedday.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteUnassignedDay
import community.flock.eco.workday.api.endpoint.GetUnassignedDayAll
import community.flock.eco.workday.api.endpoint.GetUnassignedDayByCode
import community.flock.eco.workday.api.endpoint.PostUnassignedDay
import community.flock.eco.workday.api.endpoint.PutUnassignedDay
import community.flock.eco.workday.application.common.adapters.inbound.controllers.applyAllowedToUpdate
import community.flock.eco.workday.application.common.adapters.inbound.controllers.isAssociatedWith
import community.flock.eco.workday.application.common.domain.model.Direction
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.model.Sort
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.unassignedday.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.unassignedday.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.unassignedday.authority.UnassignedDayAuthority
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayForm
import community.flock.eco.workday.application.unassignedday.domain.services.UnassignedDayService
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

/** Everybody registers their own unassigned days; admins approve them, and can register those of everyone. */
@RestController
class UnassignedDayController(
    private val service: UnassignedDayService,
    private val personService: PersonService,
) : GetUnassignedDayAll.Handler,
    GetUnassignedDayByCode.Handler,
    PostUnassignedDay.Handler,
    PutUnassignedDay.Handler,
    DeleteUnassignedDay.Handler {
    @PreAuthorize("hasAuthority('UnassignedDayAuthority.READ')")
    override suspend fun getUnassignedDayAll(request: GetUnassignedDayAll.Request): GetUnassignedDayAll.Response<*> {
        val auth = authentication()
        val pageable = request.queries.toPageable()
        val personId = request.queries.personId?.let(UUID::fromString)
        val page =
            when {
                !auth.isAdmin() -> service.findAllByPersonUserCode(auth.name, pageable)
                personId != null -> service.findAllByPersonUuid(personId, pageable)
                else -> service.findAll(pageable)
            }
        return GetUnassignedDayAll.Response200(
            body = page.content.map { it.produce() },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('UnassignedDayAuthority.READ')")
    override suspend fun getUnassignedDayByCode(request: GetUnassignedDayByCode.Request): GetUnassignedDayByCode.Response<*> =
        GetUnassignedDayByCode.Response200(findAccessible(request.path.code, authentication()).produce())

    @PreAuthorize("hasAuthority('UnassignedDayAuthority.WRITE')")
    override suspend fun postUnassignedDay(request: PostUnassignedDay.Request): PostUnassignedDay.Response<*> {
        val form = request.body.consume().ofOwnPerson(authentication())
        return PostUnassignedDay.Response200(service.create(form).produce())
    }

    @PreAuthorize("hasAuthority('UnassignedDayAuthority.WRITE')")
    override suspend fun putUnassignedDay(request: PutUnassignedDay.Request): PutUnassignedDay.Response<*> {
        val auth = authentication()
        val existing = findAccessible(request.path.code, auth)
        val form = request.body.consume().ofOwnPerson(auth)
        // Without being admin, only what is still requested can be changed, and it stays requested
        existing.applyAllowedToUpdate(existing.status, auth.isAdmin())
        form.applyAllowedToUpdate(form.status, auth.isAdmin())
        val updated =
            service.update(
                code = existing.code,
                form = form,
                isUpdatedByOwner = auth.isAssociatedWith(existing.person.userCode),
            ) ?: throw notFound()
        return PutUnassignedDay.Response200(updated.produce())
    }

    @PreAuthorize("hasAuthority('UnassignedDayAuthority.WRITE')")
    override suspend fun deleteUnassignedDay(request: DeleteUnassignedDay.Request): DeleteUnassignedDay.Response<*> {
        val auth = authentication()
        val existing = findAccessible(request.path.code, auth)
        existing.applyAllowedToUpdate(existing.status, auth.isAdmin())
        service.deleteByCode(existing.code)
        return DeleteUnassignedDay.Response204
    }

    /** The unassigned days with [code], when they are of the person logged in or that is an admin. */
    private fun findAccessible(
        code: String,
        auth: Authentication,
    ): UnassignedDay {
        val unassignedDay = service.findByCode(code) ?: throw notFound()
        if (!auth.isAdmin() && !auth.isAssociatedWith(unassignedDay.person.userCode)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "User has no access to object")
        }
        return unassignedDay
    }

    /** The form as is for an admin; for everybody else it is about themselves, whoever it names. */
    private fun UnassignedDayForm.ofOwnPerson(auth: Authentication): UnassignedDayForm {
        if (auth.isAdmin()) return this
        val person =
            personService.findByUserCode(auth.name)
                ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "User is not linked to person")
        return copy(personId = person.uuid)
    }

    private fun authentication(): Authentication =
        SecurityContextHolder.getContext().authentication
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

    private fun notFound() = ResponseStatusException(HttpStatus.NOT_FOUND, "Unassigned days not found")

    // Always the latest first, like the other lists of days
    private fun GetUnassignedDayAll.Queries.toPageable() =
        Pageable(page ?: 0, size ?: 20, listOf(Sort("from", Direction.DESC), Sort("id", Direction.ASC)))

    private fun Authentication.isAdmin(): Boolean = authorities.any { it.authority == UnassignedDayAuthority.ADMIN.toName() }
}

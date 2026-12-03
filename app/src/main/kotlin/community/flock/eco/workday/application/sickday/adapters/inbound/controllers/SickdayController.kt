package community.flock.eco.workday.application.sickday.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteSickDay
import community.flock.eco.workday.api.endpoint.GetSickDayAll
import community.flock.eco.workday.api.endpoint.GetSickDayByCode
import community.flock.eco.workday.api.endpoint.PostSickDay
import community.flock.eco.workday.api.endpoint.PutSickDay
import community.flock.eco.workday.application.common.adapters.inbound.controllers.applyAllowedToUpdate
import community.flock.eco.workday.application.common.adapters.inbound.controllers.isAssociatedWith
import community.flock.eco.workday.application.common.domain.model.Direction
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.model.Sort
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.sickday.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.sickday.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.sickday.authority.SickdayAuthority
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.model.SickDayForm
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatus.FORBIDDEN
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@RestController
class SickdayController(
    private val service: SickDayService,
    private val personService: PersonService,
) : GetSickDayAll.Handler,
    GetSickDayByCode.Handler,
    PostSickDay.Handler,
    PutSickDay.Handler,
    DeleteSickDay.Handler {
    private fun authentication(): Authentication =
        SecurityContextHolder.getContext().authentication
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

    @PreAuthorize("hasAuthority('SickdayAuthority.READ')")
    override suspend fun getSickDayAll(request: GetSickDayAll.Request): GetSickDayAll.Response<*> {
        val auth = authentication()
        val pageable = request.queries.toPageable()
        val personId = request.queries.personId?.let(UUID::fromString)
        val page =
            when {
                auth.isAdmin() && personId == null -> service.findAll(pageable)
                auth.isAdmin() && personId != null -> service.findAllByPersonUuid(personId, pageable)
                else -> service.findAllByPersonUserCode(auth.name, pageable)
            }
        return GetSickDayAll.Response200(
            body = page.content.map { it.produce() },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('SickdayAuthority.READ')")
    override suspend fun getSickDayByCode(request: GetSickDayByCode.Request): GetSickDayByCode.Response<*> {
        val sickDay =
            service
                .findByCode(request.path.code)
                ?.applyAuthentication(authentication())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "SickDay not found")
        return GetSickDayByCode.Response200(sickDay.produce())
    }

    @PreAuthorize("hasAuthority('SickdayAuthority.WRITE')")
    override suspend fun postSickDay(request: PostSickDay.Request): PostSickDay.Response<*> {
        val auth = authentication()
        val form = request.body.consume().setPersonCode(auth)
        val created = service.create(form)
        return PostSickDay.Response200(created.produce())
    }

    @PreAuthorize("hasAuthority('SickdayAuthority.WRITE')")
    override suspend fun putSickDay(request: PutSickDay.Request): PutSickDay.Response<*> {
        val auth = authentication()
        val code = request.path.code
        val form = request.body.consume()
        val existing =
            service
                .findByCode(code)
                ?.applyAuthentication(auth)
                // The check only looks at the status the form asks for
                ?.also { form.applyAllowedToUpdate(form.status, auth.isAdmin()) }
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "SickDay not found")
        val updated =
            service.update(
                code = code,
                form = form,
                isUpdatedByOwner = auth.isOwnerOf(existing),
            )
        return PutSickDay.Response200(updated.produce())
    }

    @PreAuthorize("hasAuthority('SickdayAuthority.WRITE')")
    override suspend fun deleteSickDay(request: DeleteSickDay.Request): DeleteSickDay.Response<*> {
        val auth = authentication()
        service
            .findByCode(request.path.code)
            ?.applyAuthentication(auth)
            ?.run { service.deleteByCode(this.code) }
        return DeleteSickDay.Response204
    }

    private fun SickDayForm.setPersonCode(authentication: Authentication): SickDayForm {
        if (authentication.isAdmin()) {
            return this
        }
        return personService
            .findByUserCode(authentication.name)
            ?.let { this.copy(personId = it.uuid) }
            ?: throw ResponseStatusException(FORBIDDEN, "User is not linked to person")
    }

    private fun GetSickDayAll.Queries.toPageable(): Pageable {
        // The React SickDayList always requests `from,desc` ordering and
        // relies on it to surface newly-submitted entries on page 1. Hardcode
        // the same sort here so the wire behavior matches the pre-migration
        // controller, which auto-resolved Spring's Pageable from the URL.
        val sort = listOf(Sort("from", Direction.DESC), Sort("id", Direction.ASC))
        return Pageable(page ?: 0, size ?: 20, sort)
    }

    private fun SickDay.applyAuthentication(authentication: Authentication) =
        apply {
            if (!(authentication.isAdmin() || authentication.isOwnerOf(this))) {
                throw ResponseStatusException(FORBIDDEN, "User has no access to object")
            }
        }

    private fun Authentication.isAdmin(): Boolean =
        this.authorities
            .map { it.authority }
            .contains(SickdayAuthority.ADMIN.toName())

    private fun Authentication.isOwnerOf(sickDay: SickDay) = sickDay.person?.let { isAssociatedWith(it.userCode) } ?: false
}

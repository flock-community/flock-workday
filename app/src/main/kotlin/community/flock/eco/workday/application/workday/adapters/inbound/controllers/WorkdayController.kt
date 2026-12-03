package community.flock.eco.workday.application.workday.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteWorkDay
import community.flock.eco.workday.api.endpoint.GetWorkDayAll
import community.flock.eco.workday.api.endpoint.GetWorkDayByCode
import community.flock.eco.workday.api.endpoint.PostWorkDay
import community.flock.eco.workday.api.endpoint.PutWorkDay
import community.flock.eco.workday.application.common.adapters.inbound.controllers.applyAllowedToUpdate
import community.flock.eco.workday.application.common.adapters.inbound.controllers.isAssociatedWith
import community.flock.eco.workday.application.common.adapters.inbound.controllers.toResponse
import community.flock.eco.workday.application.common.domain.model.Direction
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.model.Sort
import community.flock.eco.workday.application.document.domain.services.DocumentService
import community.flock.eco.workday.application.workday.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.workday.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.workday.authority.WorkDayAuthority
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.boot.web.server.MimeMappings
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatus.FORBIDDEN
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.server.ResponseStatusException
import java.io.File
import java.util.UUID

@RestController
class WorkdayController(
    private val service: WorkDayService,
    private val documentStorage: DocumentService,
) : GetWorkDayAll.Handler,
    GetWorkDayByCode.Handler,
    PostWorkDay.Handler,
    PutWorkDay.Handler,
    DeleteWorkDay.Handler {
    private fun authentication(): Authentication =
        SecurityContextHolder.getContext().authentication
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

    @PreAuthorize("hasAuthority('WorkDayAuthority.READ')")
    override suspend fun getWorkDayAll(request: GetWorkDayAll.Request): GetWorkDayAll.Response<*> {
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
        return GetWorkDayAll.Response200(
            body = page.content.map { it.produce() },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('WorkDayAuthority.READ')")
    override suspend fun getWorkDayByCode(request: GetWorkDayByCode.Request): GetWorkDayByCode.Response<*> {
        val workDay =
            service
                .findByCode(request.path.code)
                ?.applyAuthentication(authentication())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "WorkDay not found")
        return GetWorkDayByCode.Response200(workDay.produce())
    }

    @PreAuthorize("hasAuthority('WorkDayAuthority.WRITE')")
    override suspend fun postWorkDay(request: PostWorkDay.Request): PostWorkDay.Response<*> {
        val created = service.create(request.body.consume())
        return PostWorkDay.Response200(created.produce())
    }

    @PreAuthorize("hasAuthority('WorkDayAuthority.WRITE')")
    override suspend fun putWorkDay(request: PutWorkDay.Request): PutWorkDay.Response<*> {
        val auth = authentication()
        val code = request.path.code
        val form = request.body.consume()
        val existing =
            service
                .findByCode(code)
                ?.applyAuthentication(auth)
                ?.applyAllowedToUpdate(form.status, auth.isAdmin())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "WorkDay not found")
        val updated =
            service.update(
                workDayCode = code,
                form = form,
                isUpdatedByOwner = auth.isOwnerOf(existing),
            )
        return PutWorkDay.Response200(updated.produce())
    }

    @PreAuthorize("hasAuthority('WorkDayAuthority.WRITE')")
    override suspend fun deleteWorkDay(request: DeleteWorkDay.Request): DeleteWorkDay.Response<*> {
        val auth = authentication()
        service
            .findByCode(request.path.code)
            ?.applyAuthentication(auth)
            ?.run { service.deleteByCode(this.code) }
        return DeleteWorkDay.Response204
    }

    // The /sheets endpoints stay on plain Spring annotations: Wirespec
    // does not support multipart upload or raw byte responses yet, and the
    // React WorkDayForm hits these URLs directly via a Dropzone field.
    @GetMapping("/api/workdays/sheets/{file}/{name}")
    @PreAuthorize("hasAuthority('WorkDayAuthority.READ')")
    fun getSheets(
        @PathVariable file: UUID,
        @PathVariable name: String,
    ): ResponseEntity<ByteArray> =
        documentStorage
            .readDocument(file)
            .run {
                ResponseEntity
                    .ok()
                    .contentType(getMediaType(name))
                    .body(this)
            }

    @PostMapping("/api/workdays/sheets")
    @PreAuthorize("hasAuthority('WorkDayAuthority.WRITE')")
    fun postSheets(
        @RequestParam("file") file: MultipartFile,
    ): ResponseEntity<UUID> =
        documentStorage
            .storeDocument(file.bytes)
            .toResponse()

    private fun GetWorkDayAll.Queries.toPageable(): Pageable {
        // The previous WorkdayController hardcoded this sort and ignored the
        // sort query parameter, so the React WorkDayList implicitly relied on
        // it. Keep the same behavior to avoid surprising the frontend, which
        // expects newest workdays first.
        val sort = listOf(Sort("from", Direction.DESC), Sort("id", Direction.ASC))
        return Pageable(page ?: 0, size ?: 20, sort)
    }

    private fun getMediaType(name: String): MediaType {
        val extension = File(name).extension.lowercase()
        val mime = MimeMappings.DEFAULT[extension]
        return MediaType.parseMediaType(mime)
    }

    private fun WorkDay.applyAuthentication(authentication: Authentication) =
        apply {
            if (!authentication.isAdmin() && !authentication.isOwnerOf(this)) {
                throw ResponseStatusException(
                    FORBIDDEN,
                    "User has not access to workday: ${this.code}",
                )
            }
        }

    private fun Authentication.isAdmin(): Boolean =
        this.authorities
            .map { it.authority }
            .contains(WorkDayAuthority.ADMIN.toName())

    private fun Authentication.isOwnerOf(workDay: WorkDay) = isAssociatedWith(workDay.assignment.person.userCode)
}

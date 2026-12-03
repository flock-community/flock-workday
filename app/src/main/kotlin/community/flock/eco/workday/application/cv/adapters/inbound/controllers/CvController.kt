package community.flock.eco.workday.application.cv.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteCv
import community.flock.eco.workday.api.endpoint.GetCvAll
import community.flock.eco.workday.api.endpoint.GetCvByCode
import community.flock.eco.workday.api.endpoint.GetCvClientExperiences
import community.flock.eco.workday.api.endpoint.GetCvRevision
import community.flock.eco.workday.api.endpoint.GetCvRevisions
import community.flock.eco.workday.api.endpoint.GetCvSync
import community.flock.eco.workday.api.endpoint.PostCv
import community.flock.eco.workday.api.endpoint.PostCvBase
import community.flock.eco.workday.api.endpoint.PostCvRevisionRestore
import community.flock.eco.workday.api.endpoint.PostCvSync
import community.flock.eco.workday.api.endpoint.PutCv
import community.flock.eco.workday.api.model.Error
import community.flock.eco.workday.application.common.adapters.inbound.controllers.isAssociatedWith
import community.flock.eco.workday.application.common.adapters.inbound.mappers.parseSort
import community.flock.eco.workday.application.common.adapters.inbound.mappers.toDomain
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.cv.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.cv.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.cv.adapters.inbound.mappers.validated
import community.flock.eco.workday.application.cv.authority.CvAuthority
import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.cv.domain.model.CvConflictException
import community.flock.eco.workday.application.cv.domain.model.CvForm
import community.flock.eco.workday.application.cv.domain.model.CvValidationException
import community.flock.eco.workday.application.cv.domain.services.CvDocumentService
import community.flock.eco.workday.application.cv.domain.services.CvService
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.data.domain.PageRequest
import org.springframework.http.CacheControl
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.net.URLEncoder
import java.text.Normalizer
import java.util.UUID
import community.flock.eco.workday.api.model.Cv as CvApi
import community.flock.eco.workday.api.model.CvForm as CvFormApi

/**
 * CVs. [CvAuthority.READ] lets you read your own CVs and [CvAuthority.WRITE] write
 * them; [CvAuthority.ADMIN] reads and writes the CVs of everybody. A CV you may not
 * use is reported as not found, so its existence does not leak. Whoever may write a
 * CV may make it the base in its language.
 */
@RestController
class CvController(
    private val cvService: CvService,
    private val personService: PersonService,
    private val cvDocumentService: CvDocumentService,
) : GetCvAll.Handler,
    GetCvByCode.Handler,
    PostCv.Handler,
    PutCv.Handler,
    DeleteCv.Handler,
    GetCvRevisions.Handler,
    GetCvRevision.Handler,
    PostCvRevisionRestore.Handler,
    PostCvBase.Handler,
    GetCvSync.Handler,
    PostCvSync.Handler,
    GetCvClientExperiences.Handler {
    @PreAuthorize("hasAnyAuthority('CvAuthority.READ', 'CvAuthority.ADMIN')")
    override suspend fun getCvAll(request: GetCvAll.Request): GetCvAll.Response<*> {
        val auth = authentication()
        val q = request.queries
        val pageable = q.toPageable()
        val page =
            when {
                auth.isAdmin() ->
                    when (val personId = q.personId) {
                        null -> cvService.findAll(pageable)
                        else -> cvService.findAllByPersonUuid(personId.toUuidOrBadRequest("personId"), pageable)
                    }
                else -> cvService.findAllByPersonUuid(auth.ownPersonUuid(), pageable)
            }
        return GetCvAll.Response200(
            body = page.content.map { it.produce() },
            xTotal = page.totalElements.toInt(),
        )
    }

    /**
     * The assignments at a client on the base CVs of everybody (see
     * [CvService.findClientExperiences]), as context for tailoring a CV for that client.
     * They come from the CVs of others, so only an admin reads them.
     */
    @PreAuthorize("hasAuthority('CvAuthority.ADMIN')")
    override suspend fun getCvClientExperiences(request: GetCvClientExperiences.Request): GetCvClientExperiences.Response<*> {
        // A blank query parameter reaches the handler as none at all
        val client =
            request.queries.client
                ?.trim()
                .orEmpty()
        if (client.isEmpty()) return GetCvClientExperiences.Response400(Error("client is required"))
        val excluded = request.queries.excludePersonId?.toUuidOrBadRequest("excludePersonId")
        return GetCvClientExperiences.Response200(
            cvService
                .findClientExperiences(client)
                .filter { it.personUuid != excluded }
                .map { it.produce() },
        )
    }

    @PreAuthorize("hasAnyAuthority('CvAuthority.READ', 'CvAuthority.ADMIN')")
    override suspend fun getCvByCode(request: GetCvByCode.Request): GetCvByCode.Response<*> =
        findReadable(request.path.code)
            ?.let { GetCvByCode.Response200(it.produce()) }
            ?: GetCvByCode.Response404(Error("CV not found"))

    @PreAuthorize("hasAnyAuthority('CvAuthority.WRITE', 'CvAuthority.ADMIN')")
    override suspend fun postCv(request: PostCv.Request): PostCv.Response<*> =
        validated(
            onConflict = { PostCv.Response409(it) },
            onBadRequest = { PostCv.Response400(it) },
        ) {
            val created = cvService.create(request.body.consume())
            PostCv.Response200(created.produce())
        }

    @PreAuthorize("hasAnyAuthority('CvAuthority.WRITE', 'CvAuthority.ADMIN')")
    override suspend fun putCv(request: PutCv.Request): PutCv.Response<*> =
        validated(
            onConflict = { PutCv.Response409(it) },
            onBadRequest = { PutCv.Response400(it) },
        ) {
            findWritable(request.path.code)
                ?.let { cvService.update(it.code, request.body.consume()) }
                ?.let { PutCv.Response200(it.produce()) }
                ?: PutCv.Response404(Error("CV not found"))
        }

    @PreAuthorize("hasAnyAuthority('CvAuthority.WRITE', 'CvAuthority.ADMIN')")
    override suspend fun deleteCv(request: DeleteCv.Request): DeleteCv.Response<*> =
        try {
            findWritable(request.path.code)
                ?.let {
                    cvService.deleteByCode(it.code)
                    DeleteCv.Response204
                }
                ?: DeleteCv.Response404(Error("CV not found"))
        } catch (e: CvConflictException) {
            DeleteCv.Response409(Error(e.message))
        }

    /** Whoever may write the CV may make it the base. */
    @PreAuthorize("hasAnyAuthority('CvAuthority.WRITE', 'CvAuthority.ADMIN')")
    override suspend fun postCvBase(request: PostCvBase.Request): PostCvBase.Response<*> =
        findWritable(request.path.code)
            ?.let { cvService.makeBase(it.code) }
            ?.let { PostCvBase.Response200(it.produce()) }
            ?: PostCvBase.Response404(Error("CV not found"))

    @PreAuthorize("hasAnyAuthority('CvAuthority.READ', 'CvAuthority.ADMIN')")
    override suspend fun getCvRevisions(request: GetCvRevisions.Request): GetCvRevisions.Response<*> =
        findReadable(request.path.code)
            ?.let { cv -> GetCvRevisions.Response200(cvService.findRevisions(cv.code).map { it.produce() }) }
            ?: GetCvRevisions.Response404(Error("CV not found"))

    @PreAuthorize("hasAnyAuthority('CvAuthority.READ', 'CvAuthority.ADMIN')")
    override suspend fun getCvRevision(request: GetCvRevision.Request): GetCvRevision.Response<*> =
        findReadable(request.path.code)
            ?.let { cv ->
                request.path.id
                    .toUuidOrNull()
                    ?.let { cvService.findRevision(cv, it) }
            }?.let { GetCvRevision.Response200(it.produce()) }
            ?: GetCvRevision.Response404(Error("Version not found"))

    /** Makes an earlier version the current one; the name it had may be taken by now (409). */
    @PreAuthorize("hasAnyAuthority('CvAuthority.WRITE', 'CvAuthority.ADMIN')")
    override suspend fun postCvRevisionRestore(request: PostCvRevisionRestore.Request): PostCvRevisionRestore.Response<*> =
        try {
            findWritable(request.path.code)
                ?.let { cv ->
                    request.path.id
                        .toUuidOrNull()
                        ?.let { cvService.restore(cv.code, it) }
                }?.let { PostCvRevisionRestore.Response200(it.produce()) }
                ?: PostCvRevisionRestore.Response404(Error("Version not found"))
        } catch (e: CvConflictException) {
            PostCvRevisionRestore.Response409(Error(e.message))
        }

    /** How a copy stands against its base; a CV that is no copy has none (404). */
    @PreAuthorize("hasAnyAuthority('CvAuthority.READ', 'CvAuthority.ADMIN')")
    override suspend fun getCvSync(request: GetCvSync.Request): GetCvSync.Response<*> =
        findReadable(request.path.code)
            ?.let { cv -> cvService.syncStatus(cv)?.produce(cv.basedOn?.code.orEmpty()) }
            ?.let { GetCvSync.Response200(it) }
            ?: GetCvSync.Response404(Error("Not a copy of a base CV"))

    /** Takes the base's version of a field of a copy, keeps the copy's, or puts it in the base. */
    @PreAuthorize("hasAnyAuthority('CvAuthority.WRITE', 'CvAuthority.ADMIN')")
    override suspend fun postCvSync(request: PostCvSync.Request): PostCvSync.Response<*> =
        try {
            findWritable(request.path.code)
                ?.let { cvService.sync(it.code, request.body.address, request.body.action.consume()) }
                ?.let { PostCvSync.Response200(it.produce()) }
                ?: PostCvSync.Response404(Error("CV not found"))
        } catch (e: CvValidationException) {
            PostCvSync.Response400(Error(e.message))
        }

    /** The CV (or an earlier [version] of it) as PDF, to download; wirespec has no binary responses. */
    @GetMapping("/api/cvs/{code}/pdf")
    @PreAuthorize("hasAnyAuthority('CvAuthority.READ', 'CvAuthority.ADMIN')")
    fun getCvPdf(
        @PathVariable code: String,
        @RequestParam(required = false) version: String?,
    ): ResponseEntity<ByteArray> = download(code, version, "pdf", MediaType.APPLICATION_PDF, cvDocumentService::pdf)

    /** The CV (or an earlier [version] of it) as a Word document, to download. */
    @GetMapping("/api/cvs/{code}/docx")
    @PreAuthorize("hasAnyAuthority('CvAuthority.READ', 'CvAuthority.ADMIN')")
    fun getCvDocx(
        @PathVariable code: String,
        @RequestParam(required = false) version: String?,
    ): ResponseEntity<ByteArray> = download(code, version, "docx", DOCX, cvDocumentService::word)

    private fun download(
        code: String,
        version: String?,
        extension: String,
        type: MediaType,
        render: (Cv) -> ByteArray,
    ): ResponseEntity<ByteArray> {
        val current = findReadable(code) ?: return ResponseEntity.notFound().build()
        val cv =
            when (version) {
                null -> current
                else -> version.toUuidOrNull()?.let { cvService.findRevision(current, it) } ?: return ResponseEntity.notFound().build()
            }
        // The name the browser saves it as, like the title of the page showing it
        val fileName = "CV ${cv.person.getFullName()} ${cv.name}".trim() + ".$extension"
        return ResponseEntity
            .ok()
            .contentType(type)
            .cacheControl(CacheControl.noStore())
            .header(HttpHeaders.CONTENT_DISPOSITION, attachment(fileName))
            .body(render(cv))
    }

    /** A download named [fileName]: in plain ASCII for old clients, as it is for the others. */
    private fun attachment(fileName: String): String {
        val ascii =
            Normalizer
                .normalize(fileName, Normalizer.Form.NFD)
                .replace(Regex("\\p{M}"), "")
                .replace(Regex("[^\\x20-\\x7E]|[\"\\\\]"), "_")
        val encoded = URLEncoder.encode(fileName, Charsets.UTF_8).replace("+", "%20")
        return "attachment; filename=\"$ascii\"; filename*=UTF-8''$encoded"
    }

    /** The CV with [code], when the current user may read it: any for an admin, else their own with READ. */
    private fun findReadable(code: String): Cv? {
        val auth = authentication()
        return cvService
            .findByCode(code)
            ?.takeIf { auth.isAdmin() || (auth.has(CvAuthority.READ) && auth.isAssociatedWith(it.person.userCode)) }
    }

    /** The CV with [code], when the current user may write it: any for an admin, else their own with WRITE. */
    private fun findWritable(code: String): Cv? {
        val auth = authentication()
        return cvService
            .findByCode(code)
            ?.takeIf { auth.isAdmin() || (auth.has(CvAuthority.WRITE) && auth.isAssociatedWith(it.person.userCode)) }
    }

    /**
     * Runs [block] and turns the validation failures of the CV service into the typed
     * error responses of the contract: a clash with the other CVs of the person (a name
     * taken, a base with copies) is a 409, anything else wrong with the input is a 400.
     */
    private inline fun <R> validated(
        onConflict: (Error) -> R,
        onBadRequest: (Error) -> R,
        block: () -> R,
    ): R =
        try {
            block()
        } catch (e: CvConflictException) {
            onConflict(Error(e.message))
        } catch (e: CvValidationException) {
            onBadRequest(Error(e.message))
        }

    /** The CV shows name, e-mail and date of birth of the person, and the photo, so those are included. */
    private fun Cv.produce(): CvApi = produce(photo = personService.findPhotoById(person.internalId)?.dataUrl())

    /**
     * An admin may write the CV of any person (their own when no person is given);
     * everybody else always writes their own.
     */
    private fun CvFormApi.consume(): CvForm {
        val auth = authentication()
        val personUuid =
            when {
                auth.isAdmin() -> personId?.validated("personId")?.value?.let(UUID::fromString) ?: auth.ownPersonUuid()
                else -> auth.ownPersonUuid()
            }
        return consume(personUuid)
    }

    /** The person behind the current user; writing or listing your own CVs takes one. */
    private fun Authentication.ownPersonUuid(): UUID =
        personService.findByUserCode(name)?.uuid
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "User is not linked to a person")

    private fun Authentication.has(authority: CvAuthority): Boolean = authorities.any { it.authority == authority.toName() }

    private fun Authentication.isAdmin(): Boolean = has(CvAuthority.ADMIN)

    private fun String.toUuidOrNull(): UUID? = runCatching { UUID.fromString(trim()) }.getOrNull()

    private fun authentication(): Authentication =
        SecurityContextHolder.getContext().authentication
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

    private fun GetCvAll.Queries.toPageable(): Pageable = PageRequest.of(page ?: 0, size ?: 20, parseSort(sort?.split(","))).toDomain()

    private fun String.toUuidOrBadRequest(field: String): UUID =
        runCatching { UUID.fromString(trim()) }
            .getOrElse { throw ResponseStatusException(HttpStatus.BAD_REQUEST, "$field must be a UUID") }

    companion object {
        private val DOCX = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    }
}
